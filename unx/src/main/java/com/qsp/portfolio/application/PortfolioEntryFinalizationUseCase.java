package com.qsp.portfolio.application;

import com.qsp.portfolio.api.EntryFinalizationFact;
import com.qsp.portfolio.api.PortfolioEntryFinalizations;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Release only the proved unused entry reservation after terminal local coverage. */
public final class PortfolioEntryFinalizationUseCase implements PortfolioEntryFinalizations {
    private final FinancialSettlementStore store;
    public PortfolioEntryFinalizationUseCase(FinancialSettlementStore store) {
        this.store = Objects.requireNonNull(store);
    }
    @Override public BigDecimal finalizeEntry(EntryFinalizationFact f) {
        Objects.requireNonNull(f);
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("entry finalization requires shared transaction");
        var portfolio = store.lockPortfolio(f.portfolioId()).orElseThrow();
        var position = store.lockPosition(f.positionId()).orElseThrow();
        var reservation = store.reservationByIntent(f.tradingIntentId()).orElseThrow();
        if (!position.portfolioId().equals(f.portfolioId())
                || !position.entryTradingIntentId().equals(f.tradingIntentId())
                || !position.strategyVersionId().equals(f.strategyVersionId())
                || !position.symbol().equals(f.symbol())
                || !reservation.portfolioId().equals(f.portfolioId())
                || !reservation.positionId().equals(f.positionId())
                || !reservation.strategyVersionId().equals(f.strategyVersionId())
                || !reservation.accountingCurrency().equals(portfolio.accountingCurrency()))
            throw new IllegalStateException("entry finalization lineage mismatch");
        if (f.localAppliedQuantity().signum() == 0) {
            if (!"PENDING_ENTRY".equals(position.state()) || "FILLED".equals(f.terminalStatus()))
                throw new IllegalStateException("zero-Fill entry has inconsistent Position/Order");
            if ("REJECTED".equals(f.terminalStatus()) || "FAILED".equals(f.terminalStatus()))
                store.failEntry(f.positionId(), f.processedAt());
            else if ("CANCELLED".equals(f.terminalStatus()) || "EXPIRED".equals(f.terminalStatus()))
                store.cancelEntry(f.positionId(), f.processedAt());
            else throw new IllegalArgumentException("unsupported entry terminal status");
        } else if (!"OPEN".equals(position.state())) {
            throw new IllegalStateException("partly filled entry must remain OPEN");
        }
        BigDecimal remainder = reservation.remainingReservedAmount();
        if (remainder.signum() > 0) {
            var transition = reservation.release(portfolio, remainder, f.processedAt());
            if (!store.saveReservation(transition.reservation(), reservation.revision())
                    || !store.savePortfolio(transition.portfolio(), portfolio.revision()))
                throw new IllegalStateException("stale entry finalization revision");
        }
        return remainder;
    }
}
