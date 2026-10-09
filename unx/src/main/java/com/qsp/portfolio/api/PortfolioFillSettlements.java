package com.qsp.portfolio.api;

/** Called only within the short transaction that claims the Trading Fill. */
public interface PortfolioFillSettlements {
    /** First lock in every financial transaction, including evidence and terminal finalization. */
    void lockCapitalScope(java.util.UUID portfolioId);
    PositionView apply(FillSettlementFact fact);
}
