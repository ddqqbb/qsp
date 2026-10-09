package com.qsp.portfolio.application;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.Portfolio;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

/** All operations run on the caller's PostgreSQL transaction/connection. */
public interface FinancialSettlementStore {
    Optional<Portfolio> lockPortfolio(UUID portfolioId);
    Optional<PositionView> lockPosition(UUID positionId);
    boolean currentExitMatches(UUID positionId, UUID tradingIntentId, UUID orderId);
    void completeExit(UUID tradingIntentId, UUID orderId, Instant at);
    PositionView cancelExitVerified(UUID positionId, PositionExitClosure closure, Instant at);
    Optional<CapitalReservation> reservationByIntent(UUID intentId);
    boolean savePortfolio(Portfolio value, long expectedRevision);
    boolean saveReservation(CapitalReservation value, long expectedRevision);
    PositionApplication applyEntry(UUID positionId, UUID fillId, PositionEntryFact fact);
    PositionApplication applyExit(UUID positionId, UUID fillId, PositionExitFact fact);
    void recordSellAllocation(FillSettlementFact fill, Portfolio beforePortfolio,
            Portfolio afterPortfolio, PositionView beforePosition, PositionView afterPosition,
            BigDecimal releasedCostBasis, BigDecimal netSellIncome, BigDecimal realizedPnL,
            BigDecimal realizedProfitRate);
    PositionView cancelEntry(UUID positionId, Instant at);
    PositionView failEntry(UUID positionId, Instant at);
    Optional<GrossBuyTotals> grossBuyTotals(UUID positionId);
    void saveGrossBuyTotals(UUID positionId, GrossBuyTotals previous, GrossBuyTotals next);

    record GrossBuyTotals(BigDecimal grossBase, BigDecimal grossQuote, long fillCount) { }
}
