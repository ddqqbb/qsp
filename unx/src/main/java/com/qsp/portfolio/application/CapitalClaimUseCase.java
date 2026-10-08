package com.qsp.portfolio.application;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.Portfolio;
import java.util.Objects;
import java.util.OptionalInt;

/** Locks Portfolio first; all facts join the caller's enclosing PostgreSQL transaction. */
public final class CapitalClaimUseCase implements CapitalClaims {
    private final CapitalClaimStore store;
    private final PositionCapacityAuthority capacity;

    public CapitalClaimUseCase(CapitalClaimStore store, PositionCapacityAuthority capacity) {
        this.store = Objects.requireNonNull(store);
        this.capacity = Objects.requireNonNull(capacity);
    }

    @Override public CapitalClaimResult claim(CapitalClaim claim) {
        Objects.requireNonNull(claim);
        return store.inTransaction(tx -> claimLocked(tx, claim));
    }

    private CapitalClaimResult claimLocked(CapitalClaimStore tx, CapitalClaim claim) {
        if (claim.portfolioId() == null || claim.tradingIntentId() == null
                || claim.strategyVersionId() == null || claim.reservationId() == null
                || claim.positionId() == null || claim.symbol() == null || claim.symbol().isBlank()
                || claim.exitDefinitionReference() == null || claim.exitDefinitionReference().isBlank()
                || claim.accountingCurrency() == null || claim.amount() == null
                || claim.amount().signum() <= 0 || claim.at() == null)
            return CapitalClaimResult.rejected(CapitalClaimResult.Status.INVALID, claim);
        Portfolio portfolio = tx.lockPortfolio(claim.portfolioId()).orElse(null);
        if (portfolio == null) return CapitalClaimResult.rejected(CapitalClaimResult.Status.UNAVAILABLE, claim);
        var prior = tx.byTradingIntentId(claim.tradingIntentId());
        if (prior.isPresent()) {
            var existing = prior.orElseThrow();
            if (!existing.portfolioId().equals(claim.portfolioId())
                    || !existing.strategyVersionId().equals(claim.strategyVersionId())
                    || !existing.accountingCurrency().equals(claim.accountingCurrency())
                    || existing.requestedAmount().compareTo(claim.amount()) != 0
                    || !tx.positionMatches(existing.positionId(), claim.symbol(), claim.exitDefinitionReference()))
                return CapitalClaimResult.rejected(CapitalClaimResult.Status.INCONSISTENT, claim);
            return new CapitalClaimResult(CapitalClaimResult.Status.ALREADY_RESERVED,
                    existing.reservationId(), existing.positionId(), existing.tradingIntentId(),
                    existing.portfolioId(), existing.requestedAmount());
        }
        if (!portfolio.accountingCurrency().code().equals(claim.accountingCurrency()))
            return CapitalClaimResult.rejected(CapitalClaimResult.Status.INCONSISTENT, claim);
        OptionalInt limit = capacity.maxActivePositions(claim.portfolioId());
        if (limit.isEmpty() || limit.getAsInt() <= 0)
            return CapitalClaimResult.rejected(CapitalClaimResult.Status.UNAVAILABLE, claim);
        if (portfolio.availableCapital().compareTo(claim.amount()) < 0)
            return CapitalClaimResult.rejected(CapitalClaimResult.Status.NO_AVAILABLE_CAPITAL, claim);
        if (tx.activePositions(claim.portfolioId()) >= limit.getAsInt())
            return CapitalClaimResult.rejected(CapitalClaimResult.Status.POSITION_LIMIT_REACHED, claim);
        var transition = CapitalReservation.reserve(portfolio, claim.reservationId(),
                claim.tradingIntentId(), claim.strategyVersionId(), claim.positionId(),
                new AccountingCurrency(claim.accountingCurrency()), claim.amount(), claim.at());
        if (!tx.savePortfolio(transition.portfolio(), portfolio.revision()))
            throw new IllegalStateException("stale Portfolio revision");
        tx.insertPosition(new PositionSeed(claim.positionId(), claim.portfolioId(), claim.symbol(),
                claim.strategyVersionId(), claim.tradingIntentId(), claim.exitDefinitionReference(), claim.at()));
        tx.insertReservation(transition.reservation());
        return new CapitalClaimResult(CapitalClaimResult.Status.RESERVED,
                claim.reservationId(), claim.positionId(), claim.tradingIntentId(),
                claim.portfolioId(), claim.amount());
    }
}
