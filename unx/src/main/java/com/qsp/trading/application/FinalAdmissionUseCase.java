package com.qsp.trading.application;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.api.*;
import com.qsp.strategy.api.StrategyExitDefinitions;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Short shared PostgreSQL transaction. Lock order: Intent, then Portfolio (OPEN) or
 * Position (CLOSE), then ExecutionRequest insert. The V012 insert trigger relocks
 * the already owned Intent row. No network or exchange operation belongs here.
 */
public final class FinalAdmissionUseCase {
    private final TradingIntentStore intents;
    private final ExecutionRequestStore requests;
    private final TradeEligibilityService eligibility;
    private final CapitalClaims claims;
    private final CapitalReservationQueries reservations;
    private final PositionCommands positions;
    private final StrategyExitDefinitions exitDefinitions;
    private final ExecutionRequestPreparation preparation;
    private final QspClock clock;
    private final TransactionTemplate transaction;
    private final AdmissionStageObserver observer;
    private final AdmissionObservationAuthority observations;
    private final AdmissionFailureClassifier failures;

    public FinalAdmissionUseCase(TradingIntentStore intents, ExecutionRequestStore requests,
            TradeEligibilityService eligibility, CapitalClaims claims,
            CapitalReservationQueries reservations, PositionCommands positions,
            StrategyExitDefinitions exitDefinitions, ExecutionRequestPreparation preparation,
            QspClock clock, PlatformTransactionManager manager, AdmissionStageObserver observer,
            AdmissionObservationAuthority observations, AdmissionFailureClassifier failures) {
        this.intents = Objects.requireNonNull(intents);
        this.requests = Objects.requireNonNull(requests);
        this.eligibility = Objects.requireNonNull(eligibility);
        this.claims = Objects.requireNonNull(claims);
        this.reservations = Objects.requireNonNull(reservations);
        this.positions = Objects.requireNonNull(positions);
        this.exitDefinitions = Objects.requireNonNull(exitDefinitions);
        this.preparation = Objects.requireNonNull(preparation);
        this.clock = Objects.requireNonNull(clock);
        this.transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        this.observer = Objects.requireNonNull(observer);
        this.observations = Objects.requireNonNull(observations);
        this.failures = Objects.requireNonNull(failures);
    }

    public AdmissionResult admit(AdmissionCommand command) {
        Objects.requireNonNull(command);
        try {
            return transaction.execute(ignored -> admitLocked(command));
        } catch (org.springframework.dao.DataAccessException | org.jooq.exception.DataAccessException
                | TransactionException persistenceFailure) {
            // TransactionTemplate has already rolled back all joined writes.
            return failures.isIdentityConflict(persistenceFailure)
                    ? AdmissionResult.conflict(command.tradingIntentId())
                    : AdmissionResult.infrastructureFailure(command.tradingIntentId());
        }
    }

    private AdmissionResult admitLocked(AdmissionCommand command) {
        var intent = intents.lockById(command.tradingIntentId()).orElse(null);
        if (intent == null) return AdmissionResult.conflict(command.tradingIntentId());
        if (intent.state() == TradingIntentState.RESERVED) return replay(intent, command);
        if (intent.state() != TradingIntentState.CREATED && intent.state() != TradingIntentState.ELIGIBLE)
            return AdmissionResult.conflict(intent.tradingIntentId());
        if (intent.revision() != command.expectedRevision()) return AdmissionResult.conflict(intent.tradingIntentId());
        if (intent.action() == TradingAction.OPEN_POSITION
                && (command.reservationId() == null || command.entryPositionId() == null)
                || intent.action() == TradingAction.CLOSE_POSITION
                    && (command.reservationId() != null || command.entryPositionId() != null))
            return AdmissionResult.conflict(intent.tradingIntentId());
        if (!observations.permits(intent, command.interval(), command.maxMarketAge(), command.maxRulesAge()))
            return AdmissionResult.rejected(intent.tradingIntentId(), EligibilityReason.INVALID_TRADING_INTENT);

        // One QspClock observation supplies every fact in this transaction. PostgreSQL
        // stores microseconds; normalize before any domain transition or request build.
        Instant at = clock.now().truncatedTo(ChronoUnit.MICROS);
        var context = new EligibilityContext(at, command.interval(), command.maxMarketAge(),
                command.maxRulesAge());
        // Evaluating inside this transaction is the final check, independent of any earlier result.
        var current = eligibility.evaluate(intent.tradingIntentId(), context);
        if (!current.eligible()) return reject(intent, current.primaryReasonCode(), at);
        if (current.intentRevision() != intent.revision()) return AdmissionResult.conflict(intent.tradingIntentId());
        var candidate = current.normalizedExecutionCandidate();
        var portfolioCurrency = current.evidence().get("accountingCurrency");
        if (candidate == null || portfolioCurrency == null) return AdmissionResult.conflict(intent.tradingIntentId());

        java.util.UUID positionId;
        java.util.UUID reservationId = null;
        java.math.BigDecimal resolvedQuantity = null;
        if (intent.action() == TradingAction.OPEN_POSITION) {
            var exitReference = exitDefinitions.referenceForFrozenVersion(intent.strategyVersionId()).orElse(null);
            if (exitReference == null) return AdmissionResult.rejected(intent.tradingIntentId(),
                    EligibilityReason.STRATEGY_NOT_EXECUTABLE);
            var claim = claims.claim(new CapitalClaim(command.reservationId(), intent.portfolioId(),
                    intent.tradingIntentId(), command.entryPositionId(), intent.strategyVersionId(),
                    intent.symbol(), exitReference, portfolioCurrency, intent.requestedQuoteAmount(), at));
            if (claim.status() != CapitalClaimResult.Status.RESERVED)
                return switch (claim.status()) {
                    case NO_AVAILABLE_CAPITAL -> reject(intent, EligibilityReason.NO_AVAILABLE_CAPITAL, at);
                    case POSITION_LIMIT_REACHED, UNAVAILABLE -> reject(intent, EligibilityReason.POSITION_LIMIT_REACHED, at);
                    default -> AdmissionResult.conflict(intent.tradingIntentId());
                };
            positionId = claim.positionId();
            reservationId = claim.reservationId();
            observer.after(AdmissionStageObserver.Stage.CAPITAL_CLAIMED);
        } else {
            positionId = intent.targetPositionId();
            var expected = new PositionExitExpectation(intent.portfolioId(), intent.symbol(),
                    intent.strategyVersionId(), Long.parseLong(current.evidence().get("positionRevision")),
                    candidate.quantity(), intent.tradingIntentId());
            try {
                var locked = positions.beginExitVerified(positionId, expected, at);
                // The revision-verified row remains locked until the outer commit. Resolve
                // the default from that authority, preserving the original Intent fields.
                resolvedQuantity = intent.requestedQuantity() == null
                        ? locked.remainingQuantity() : intent.requestedQuantity();
                if (candidate.resolvedQuantity() == null
                        || resolvedQuantity.compareTo(candidate.resolvedQuantity()) != 0)
                    throw new IllegalStateException("locked exit quantity differs from normalized input");
            } catch (PositionExitMismatchException changed) {
                return AdmissionResult.conflict(intent.tradingIntentId());
            }
            observer.after(AdmissionStageObserver.Stage.EXIT_STARTED);
        }

        if (intent.state() == TradingIntentState.CREATED) {
            var eligible = intent.eligible(at);
            if (!intents.saveRevision(eligible, intent.revision())) throw new IllegalStateException("Intent CAS conflict");
            intent = eligible;
        }
        var reserved = intent.reserve(at);
        if (!intents.saveRevision(reserved, intent.revision())) throw new IllegalStateException("Intent CAS conflict");
        observer.after(AdmissionStageObserver.Stage.INTENT_RESERVED);
        var request = ExecutionRequest.prepare(command.executionRequestId(), intent.tradingIntentId(),
                intent.portfolioId(), positionId, intent.symbol(), intent.action(), ExecutionOrderType.MARKET,
                intent.requestedQuantity(), intent.requestedQuoteAmount(), resolvedQuantity, candidate.quantity(),
                null, intent.executionMode(), at);
        var prepared = preparation.persistReserved(request);
        observer.after(AdmissionStageObserver.Stage.REQUEST_PREPARED);
        return new AdmissionResult(AdmissionResult.Status.ADMITTED, intent.tradingIntentId(),
                prepared, reservationId, null);
    }

    private AdmissionResult replay(TradingIntent intent, AdmissionCommand command) {
        var existing = requests.byIntent(intent.tradingIntentId()).orElse(null);
        if (existing == null || !existing.executionRequestId().equals(command.executionRequestId())
                || !existing.portfolioId().equals(intent.portfolioId())
                || !existing.symbol().equals(intent.symbol())
                || existing.executionMode() != intent.executionMode())
            return AdmissionResult.conflict(intent.tradingIntentId());
        java.util.UUID reservationId = null;
        if (intent.action() == TradingAction.OPEN_POSITION) {
            var reservation = reservations.byTradingIntentId(intent.tradingIntentId()).orElse(null);
            if (reservation == null || !reservation.reservationId().equals(command.reservationId())
                    || !reservation.positionId().equals(command.entryPositionId())
                    || !reservation.positionId().equals(existing.positionId()))
                return AdmissionResult.conflict(intent.tradingIntentId());
            reservationId = reservation.reservationId();
        } else if (command.reservationId() != null || command.entryPositionId() != null
                || !existing.positionId().equals(intent.targetPositionId()))
            return AdmissionResult.conflict(intent.tradingIntentId());
        return new AdmissionResult(AdmissionResult.Status.ALREADY_ADMITTED, intent.tradingIntentId(),
                existing, reservationId, null);
    }

    private AdmissionResult reject(TradingIntent intent, EligibilityReason reason, Instant at) {
        // QSP-15G §§54–55: capital and slot denials terminate a BUY Intent so a
        // later balance change cannot revive an old signal as a fresh admission.
        if (intent.action() == TradingAction.OPEN_POSITION
                && (reason == EligibilityReason.NO_AVAILABLE_CAPITAL
                    || reason == EligibilityReason.POSITION_LIMIT_REACHED)) {
            var denied = intent.reject(reason.intentCode(), java.util.List.of(reason.intentCode()), at);
            if (!intents.saveRevision(denied, intent.revision()))
                throw new IllegalStateException("Intent rejection CAS conflict");
        }
        return AdmissionResult.rejected(intent.tradingIntentId(), reason);
    }
}
