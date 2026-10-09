package com.qsp.trading.api;

import java.util.Optional;
import java.util.UUID;

/** One consistent, side-effect-free read of applied PnL and execution readiness. */
public interface PositionFinancialQueries {
    Optional<PositionFinancialReadiness> byPosition(UUID portfolioId, UUID positionId);
}
