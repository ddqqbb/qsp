package com.qsp.trading.application;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.api.FillSettlementFact;
import com.qsp.portfolio.api.PortfolioFillSettlements;
import com.qsp.portfolio.api.PortfolioEntryFinalizations;
import com.qsp.portfolio.api.EntryFinalizationFact;
import com.qsp.portfolio.api.PositionExitClosure;
import java.math.BigDecimal;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** One short transaction claims the durable Fill and commits every economic effect together. */
public final class FillFinancialApplicationUseCase {
    private final FillStore fills;
    private final OrderStore orders;
    private final ExecutionRequestStore requests;
    private final TradingIntentStore intents;
    private final FillFinancialApplicationStore applications;
    private final PortfolioFillSettlements portfolio;
    private final PortfolioEntryFinalizations entryFinalizations;
    private final FinancialSourceAuthority authority;
    private final QspClock clock;
    private final TransactionTemplate transaction;
    private final FillApplicationStageObserver observer;

    public FillFinancialApplicationUseCase(FillStore fills, OrderStore orders,
            ExecutionRequestStore requests, TradingIntentStore intents,
            FillFinancialApplicationStore applications, PortfolioFillSettlements portfolio,
            PortfolioEntryFinalizations entryFinalizations,
            FinancialSourceAuthority authority, QspClock clock,
            PlatformTransactionManager manager, FillApplicationStageObserver observer) {
        this.fills = Objects.requireNonNull(fills);
        this.orders = Objects.requireNonNull(orders);
        this.requests = Objects.requireNonNull(requests);
        this.intents = Objects.requireNonNull(intents);
        this.applications = Objects.requireNonNull(applications);
        this.portfolio = Objects.requireNonNull(portfolio);
        this.entryFinalizations = Objects.requireNonNull(entryFinalizations);
        this.authority = Objects.requireNonNull(authority);
        this.clock = Objects.requireNonNull(clock);
        this.transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        this.observer = Objects.requireNonNull(observer);
    }

    public FillFinancialApplicationResult apply(UUID fillId) {
        Objects.requireNonNull(fillId);
        return transaction.execute(ignored -> applyLocked(fillId));
    }

    private FillFinancialApplicationResult applyLocked(UUID fillId) {
        Fill fill = fills.byId(fillId).orElseThrow(() -> new IllegalArgumentException("unknown persisted Fill"));
        Order order = orders.byId(fill.orderId()).orElseThrow();
        ExecutionRequest request = requests.byId(fill.executionRequestId()).orElseThrow();
        TradingIntent intent = intents.byId(fill.tradingIntentId()).orElseThrow();
        verifyLineage(fill, order, request, intent);
        Instant at = clock.now().truncatedTo(ChronoUnit.MICROS);
        if (at.isBefore(fill.receivedAt())) throw new IllegalStateException("application precedes Fill receipt");
        portfolio.lockCapitalScope(fill.portfolioId());
        var claim = applications.claim(fill, at);
        if ("APPLIED".equals(claim.state()))
            return result(fill, FillFinancialApplicationResult.Status.ALREADY_APPLIED);
        observer.after(FillApplicationStageObserver.Stage.CLAIMED);
        if (fill.side() == ExecutionSide.SELL
                && !portfolio.currentExitMatches(fill.positionId(), fill.tradingIntentId(), fill.orderId())) {
            applications.markPending(fill, "STALE_EXIT_FLOW", at);
            return result(fill, FillFinancialApplicationResult.Status.STALE_EXIT_FLOW);
        }
        String baseAsset = authority.baseAsset(fill).orElse(null);
        if (baseAsset == null || !baseAsset.matches("[A-Z0-9]{2,16}")
                || baseAsset.equals(fill.fee().accountingCurrency())) {
            applications.markPending(fill, "PENDING_AUTHORITY", at);
            return result(fill, FillFinancialApplicationResult.Status.PENDING_AUTHORITY);
        }
        var fee = fill.fee();
        var evidence = applications.evidenceFor(fill.fillId()).orElse(null);
        if (fee.status() == FeeConversionStatus.PENDING || fee.status() == FeeConversionStatus.UNAVAILABLE) {
            if (evidence == null) {
                applications.markPending(fill, "PENDING_FEE_VALUATION", at);
                return result(fill, FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION);
            }
            verifyEvidence(fill, evidence);
            if (!authority.permits(fill, evidence))
                throw new IllegalStateException("persisted fee evidence has no current authority");
        } else if (evidence != null) {
            throw new IllegalStateException("resolved immutable Fill cannot acquire later fee evidence");
        }
        if (fill.side() == ExecutionSide.SELL && fee.asset().equals(baseAsset)) {
            applications.markPending(fill, "PENDING_AUTHORITY", at);
            return result(fill, FillFinancialApplicationResult.Status.PENDING_AUTHORITY);
        }
        var feeQuote = evidence == null ? fee.quoteValue() : evidence.feeQuoteValue();
        if (feeQuote == null) {
            applications.markPending(fill, "PENDING_FEE_VALUATION", at);
            return result(fill, FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION);
        }
        applications.addLocalOrderTotals(fill);
        observer.after(FillApplicationStageObserver.Stage.LOCAL_ORDER_TOTALS);
        portfolio.apply(new FillSettlementFact(fill.fillId(), fill.orderId(),
                fill.tradingIntentId(), fill.portfolioId(), fill.positionId(),
                fill.strategyVersionId(), fill.symbol(), fill.side().name(),
                fill.quantity(), fill.quoteAmount(), fee.amount(), fee.asset(),
                baseAsset, fee.accountingCurrency(), feeQuote,
                evidence == null ? null : evidence.evidenceId(), fill.executedAt(), at));
        observer.after(FillApplicationStageObserver.Stage.PORTFOLIO_SETTLED);
        applications.markApplied(fill, evidence == null ? null : evidence.evidenceId(), at);
        observer.after(FillApplicationStageObserver.Stage.APPLIED);
        return result(fill, FillFinancialApplicationResult.Status.APPLIED);
    }

    /** Controlled append-only valuation; no market data query or Fill UPDATE occurs. */
    public FeeValuationEvidence recordFeeEvidence(FeeValuationEvidence proposed) {
        Objects.requireNonNull(proposed);
        return transaction.execute(ignored -> {
            Fill fill = fills.byId(proposed.fillId()).orElseThrow();
            if (fill.fee().status() != FeeConversionStatus.PENDING
                    && fill.fee().status() != FeeConversionStatus.UNAVAILABLE)
                throw new IllegalStateException("Fill already carries resolved fee authority");
            verifyEvidence(fill, proposed);
            if (!authority.permits(fill, proposed))
                throw new IllegalStateException("untrusted fee evidence issuer");
            Instant at = clock.now().truncatedTo(ChronoUnit.MICROS);
            portfolio.lockCapitalScope(fill.portfolioId());
            var claimed = applications.claim(fill, at);
            var existing = applications.evidenceFor(fill.fillId());
            if ("APPLIED".equals(claimed.state()) && existing.isEmpty())
                throw new IllegalStateException("applied Fill lacks bound fee evidence");
            var saved = applications.appendEvidence(proposed);
            if ("APPLIED".equals(claimed.state())) {
                if (!saved.evidenceId().equals(claimed.evidenceId()))
                    throw new IllegalStateException("later evidence cannot revise applied settlement");
            } else if (!"STALE_EXIT_FLOW".equals(claimed.state())) {
                applications.markPending(fill, "READY_TO_APPLY", at);
            }
            return saved;
        });
    }

    /** A terminal exit Order may restore the Position only after persisted Fill coverage reconciles. */
    public ExitOrderFinalizationResult finalizeExitOrder(UUID orderId) {
        Objects.requireNonNull(orderId);
        return transaction.execute(ignored -> {
            Order initial = orders.byId(orderId).orElseThrow();
            if (initial.side() != ExecutionSide.SELL)
                throw new IllegalArgumentException("only a SELL Order can end an exit flow");
            portfolio.lockCapitalScope(initial.portfolioId());
            if (!portfolio.currentExitMatches(initial.positionId(), initial.tradingIntentId(), orderId))
                return new ExitOrderFinalizationResult(orderId,
                        ExitOrderFinalizationResult.Status.NOT_CURRENT_EXIT);
            applications.lockOrderForFinalization(orderId);
            Order order = orders.byId(orderId).orElseThrow();
            if (order.status() != OrderStatus.CANCELLED && order.status() != OrderStatus.REJECTED
                    && order.status() != OrderStatus.EXPIRED && order.status() != OrderStatus.FAILED)
                return new ExitOrderFinalizationResult(orderId,
                        ExitOrderFinalizationResult.Status.NOT_TERMINAL);
            var facts = applications.persistedOrderTotals(orderId);
            if (facts.quantity().compareTo(order.executedQuantity()) != 0
                    || facts.quote().compareTo(order.cumulativeQuoteAmount()) != 0)
                return new ExitOrderFinalizationResult(orderId,
                        ExitOrderFinalizationResult.Status.LOCAL_FILL_INCOMPLETE);
            Instant at = clock.now().truncatedTo(ChronoUnit.MICROS);
            portfolio.cancelExitVerified(order.positionId(), new PositionExitClosure(
                    order.tradingIntentId(), orderId, order.status().name(),
                    order.executedQuantity(), order.cumulativeQuoteAmount(),
                    facts.quantity(), facts.quote()), at);
            applications.markUnappliedExitStale(orderId, at);
            return new ExitOrderFinalizationResult(orderId, ExitOrderFinalizationResult.Status.CANCELLED);
        });
    }

    /** Terminal observation alone never releases frozen capital; local coverage must reconcile. */
    public EntryOrderFinalizationResult finalizeEntryOrder(UUID orderId) {
        Objects.requireNonNull(orderId);
        return transaction.execute(ignored -> {
            Order initial = orders.byId(orderId).orElseThrow();
            portfolio.lockCapitalScope(initial.portfolioId());
            applications.lockOrderForFinalization(orderId);
            Order order = orders.byId(orderId).orElseThrow();
            if (order.side() != ExecutionSide.BUY)
                throw new IllegalArgumentException("only an entry Order can release entry reservation");
            if (applications.entryFinalized(orderId))
                return new EntryOrderFinalizationResult(orderId,
                        EntryOrderFinalizationResult.Status.ALREADY_FINALIZED, BigDecimal.ZERO);
            if (!order.status().terminal())
                return new EntryOrderFinalizationResult(orderId,
                        EntryOrderFinalizationResult.Status.NOT_TERMINAL, BigDecimal.ZERO);
            var local = applications.localOrderTotals(orderId).orElse(
                    new FillFinancialApplicationStore.LocalOrderTotals(BigDecimal.ZERO, BigDecimal.ZERO, 0));
            if (local.quantity().compareTo(order.executedQuantity()) != 0
                    || local.quote().compareTo(order.cumulativeQuoteAmount()) != 0
                    || applications.hasUnappliedFill(orderId))
                return new EntryOrderFinalizationResult(orderId,
                        EntryOrderFinalizationResult.Status.LOCAL_FILL_INCOMPLETE, BigDecimal.ZERO);
            Instant at = clock.now().truncatedTo(ChronoUnit.MICROS);
            BigDecimal released = entryFinalizations.finalizeEntry(new EntryFinalizationFact(
                    order.orderId(), order.tradingIntentId(), order.portfolioId(),
                    order.positionId(), order.strategyVersionId(), order.symbol(),
                    order.status().name(), local.quantity(), at));
            applications.recordEntryFinalization(order, local, released, at);
            return new EntryOrderFinalizationResult(orderId,
                    EntryOrderFinalizationResult.Status.FINALIZED, released);
        });
    }

    private static void verifyEvidence(Fill fill, FeeValuationEvidence evidence) {
        if (!evidence.fillId().equals(fill.fillId())
                || evidence.originalFeeAmount().compareTo(fill.fee().amount()) != 0
                || !evidence.originalFeeAsset().equals(fill.fee().asset())
                || !evidence.accountingCurrency().equals(fill.fee().accountingCurrency())
                || !evidence.authorityType().equals(fill.executionMode().name() + "_FIXTURE"))
            throw new IllegalStateException("fee evidence contradicts canonical Fill");
    }

    private static FillFinancialApplicationResult result(Fill f,
            FillFinancialApplicationResult.Status status) {
        return new FillFinancialApplicationResult(f.fillId(), status);
    }

    private static void verifyLineage(Fill f, Order o, ExecutionRequest r, TradingIntent i) {
        if (!f.orderId().equals(o.orderId())
                || !f.executionRequestId().equals(o.executionRequestId())
                || !f.tradingIntentId().equals(o.tradingIntentId())
                || !f.portfolioId().equals(o.portfolioId())
                || !f.positionId().equals(o.positionId())
                || !f.strategyVersionId().equals(o.strategyVersionId())
                || !f.clientOrderId().equals(o.clientOrderId())
                || !f.symbol().equals(o.symbol()) || f.side() != o.side()
                || f.executionMode() != o.executionMode()
                || !r.executionRequestId().equals(o.executionRequestId())
                || !r.tradingIntentId().equals(i.tradingIntentId())
                || !r.portfolioId().equals(f.portfolioId())
                || !r.positionId().equals(f.positionId())
                || !r.symbol().equals(f.symbol()) || r.side() != f.side()
                || r.executionMode() != f.executionMode()
                || !i.portfolioId().equals(f.portfolioId())
                || !i.strategyVersionId().equals(f.strategyVersionId())
                || !i.symbol().equals(f.symbol())
                || i.executionMode() != f.executionMode()
                || f.side() == ExecutionSide.SELL
                    && (!f.positionId().equals(i.targetPositionId())
                        || i.action() != TradingAction.CLOSE_POSITION)
                || f.side() == ExecutionSide.BUY && i.action() != TradingAction.OPEN_POSITION)
            throw new IllegalStateException("Fill, Order, Request and Intent lineage mismatch");
    }
}
