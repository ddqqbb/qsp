package com.qsp.portfolio.api;

import java.util.Optional;
import java.util.UUID;

/** Bounded, side-effect-free Position reads for other modules. */
public interface PositionQueries {
    Optional<PositionView> byPositionId(UUID positionId);
    Optional<PositionView> byEntryTradingIntentId(UUID entryTradingIntentId);
    PositionPage list(PositionQuery query);
    PositionPage manageable(UUID portfolioId, UUID strategyVersionId, String symbol, int limit, String cursor);
    long activeCount(UUID portfolioId);
}
