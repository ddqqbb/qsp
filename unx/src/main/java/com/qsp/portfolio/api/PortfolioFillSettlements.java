package com.qsp.portfolio.api;

/** Called only within the short transaction that claims the Trading Fill. */
public interface PortfolioFillSettlements {
    /** First lock in every financial transaction, including evidence and terminal finalization. */
    void lockCapitalScope(java.util.UUID portfolioId);
    /** Locks the Position and active exit row in the shared financial transaction. */
    boolean currentExitMatches(java.util.UUID positionId, java.util.UUID tradingIntentId,
            java.util.UUID orderId);
    PositionView cancelExitVerified(java.util.UUID positionId, PositionExitClosure closure,
            java.time.Instant processedAt);
    PositionView apply(FillSettlementFact fact);
}
