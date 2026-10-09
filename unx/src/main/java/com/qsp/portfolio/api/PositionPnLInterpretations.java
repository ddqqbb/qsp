package com.qsp.portfolio.api;

import java.math.BigDecimal;

/** Pure interpretation of authoritative, already persisted Portfolio-owned facts. */
public interface PositionPnLInterpretations {
    PositionPnLView interpret(PositionView position, PortfolioView portfolio);
    void requireSettlementConsistency(PositionPnLView position, BigDecimal appliedNetSellIncome);
}
