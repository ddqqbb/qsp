package com.qsp.portfolio.application;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.FinancialMathPolicy;
import com.qsp.portfolio.domain.ReturnMathPolicy;
import com.qsp.portfolio.domain.Portfolio;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Portfolio-owned accounting. Trading owns the surrounding Fill claim transaction. */
public final class PortfolioFillSettlementUseCase implements PortfolioFillSettlements {
    private final FinancialSettlementStore store;
    public PortfolioFillSettlementUseCase(FinancialSettlementStore store) {
        this.store = Objects.requireNonNull(store);
    }

    @Override public void lockCapitalScope(UUID portfolioId) {
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("capital scope lock requires shared transaction");
        store.lockPortfolio(Objects.requireNonNull(portfolioId)).orElseThrow();
    }

    @Override public boolean currentExitMatches(UUID positionId, UUID intentId, UUID orderId) {
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("exit authority requires shared transaction");
        store.lockPosition(positionId).orElseThrow();
        return store.currentExitMatches(positionId, intentId, orderId);
    }
    @Override public PositionView cancelExitVerified(UUID positionId, PositionExitClosure closure,
            java.time.Instant at) {
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("exit cancellation requires shared transaction");
        store.lockPosition(positionId).orElseThrow();
        return store.cancelExitVerified(positionId, closure, at);
    }

    @Override public PositionView apply(FillSettlementFact f) {
        Objects.requireNonNull(f);
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("Fill settlement requires the shared PostgreSQL transaction");
        if (f.fillId() == null || f.orderId() == null || f.tradingIntentId() == null
                || f.portfolioId() == null || f.positionId() == null || f.strategyVersionId() == null
                || f.symbol() == null || f.side() == null || f.baseAsset() == null
                || f.feeAsset() == null || f.accountingCurrency() == null
                || f.grossQuantity() == null || f.grossQuantity().signum() <= 0
                || f.grossQuoteAmount() == null || f.grossQuoteAmount().signum() <= 0
                || f.feeAmount() == null || f.feeAmount().signum() < 0
                || f.feeQuoteValue() == null || f.feeQuoteValue().signum() < 0
                || f.executedAt() == null || f.processedAt() == null)
            throw new IllegalArgumentException("incomplete canonical settlement fact");
        Portfolio portfolio = store.lockPortfolio(f.portfolioId()).orElseThrow();
        PositionView position = store.lockPosition(f.positionId()).orElseThrow();
        if (!portfolio.accountingCurrency().code().equals(f.accountingCurrency())
                || !position.portfolioId().equals(f.portfolioId())
                || !position.symbol().equals(f.symbol())
                || !position.strategyVersionId().equals(f.strategyVersionId()))
            throw new IllegalStateException("Fill/Position/Portfolio lineage mismatch");
        return switch (f.side()) {
            case "BUY" -> buy(f, portfolio, position);
            case "SELL" -> sell(f, portfolio, position);
            default -> throw new IllegalArgumentException("unsupported execution side");
        };
    }

    private PositionView buy(FillSettlementFact f, Portfolio portfolio, PositionView position) {
        if (!position.entryTradingIntentId().equals(f.tradingIntentId()))
            throw new IllegalStateException("BUY does not belong to this entry Intent");
        BigDecimal netQuantity = f.grossQuantity();
        if (f.feeAsset().equals(f.baseAsset())) netQuantity = netQuantity.subtract(f.feeAmount());
        if (netQuantity.signum() <= 0) throw new IllegalStateException("base fee exhausts BUY acquisition");
        BigDecimal cost = f.grossQuoteAmount().add(f.feeQuoteValue());
        CapitalReservation reservation = store.reservationByIntent(f.tradingIntentId()).orElseThrow();
        if (!reservation.portfolioId().equals(f.portfolioId())
                || !reservation.positionId().equals(f.positionId())
                || !reservation.strategyVersionId().equals(f.strategyVersionId())
                || !reservation.accountingCurrency().code().equals(f.accountingCurrency()))
            throw new IllegalStateException("reservation lineage mismatch");
        var previous = store.grossBuyTotals(f.positionId()).orElse(null);
        if (previous == null && position.grossBuyQuoteAmount().signum() != 0
                || previous != null && previous.grossQuote().compareTo(position.grossBuyQuoteAmount()) != 0)
            throw new IllegalStateException("gross BUY totals disagree with Position");
        var next = new FinancialSettlementStore.GrossBuyTotals(
                (previous == null ? BigDecimal.ZERO : previous.grossBase()).add(f.grossQuantity()),
                (previous == null ? BigDecimal.ZERO : previous.grossQuote()).add(f.grossQuoteAmount()),
                previous == null ? 1 : Math.addExact(previous.fillCount(), 1));
        BigDecimal average = FinancialMathPolicy.averageEntryPrice(next.grossQuote(), next.grossBase());
        var transition = reservation.consume(portfolio, cost, f.processedAt());
        var applied = store.applyEntry(f.positionId(), f.fillId(), new PositionEntryFact(
                netQuantity, f.grossQuoteAmount(), f.feeQuoteValue(), cost,
                average, f.executedAt(), f.processedAt()));
        if (!applied.applied()) throw new IllegalStateException("Position Fill already applied without Trading claim");
        store.saveGrossBuyTotals(f.positionId(), previous, next);
        if (!store.saveReservation(transition.reservation(), reservation.revision())
                || !store.savePortfolio(transition.portfolio(), portfolio.revision()))
            throw new IllegalStateException("stale BUY settlement revision");
        return applied.position();
    }

    private PositionView sell(FillSettlementFact f, Portfolio portfolio, PositionView position) {
        if (f.feeAsset().equals(f.baseAsset()))
            throw new IllegalStateException("SELL base asset fee requires separate authority");
        if (!"PENDING_EXIT".equals(position.state()))
            throw new IllegalStateException("SELL Position is not pending exit");
        if (!store.currentExitMatches(f.positionId(), f.tradingIntentId(), f.orderId()))
            throw new IllegalStateException("SELL Fill does not belong to current exit flow");
        BigDecimal released = FinancialMathPolicy.releasedCostBasis(position.remainingCostBasis(),
                position.remainingQuantity(), f.grossQuantity());
        BigDecimal netIncome = f.grossQuoteAmount().subtract(f.feeQuoteValue());
        BigDecimal realized = netIncome.subtract(released);
        Portfolio next = portfolio.settleExit(released, netIncome, f.processedAt());
        var applied = store.applyExit(f.positionId(), f.fillId(), new PositionExitFact(
                f.grossQuantity(), released, realized, f.executedAt(), f.processedAt()));
        if (!applied.applied() || !store.savePortfolio(next, portfolio.revision()))
            throw new IllegalStateException("stale SELL settlement revision");
        if ("CLOSED".equals(applied.position().state()))
            store.completeExit(f.tradingIntentId(), f.orderId(), f.processedAt());
        store.recordSellAllocation(f, portfolio, next, position, applied.position(),
                released, netIncome, realized, ReturnMathPolicy.rate(realized, released));
        return applied.position();
    }
}
