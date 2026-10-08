package com.qsp.trading.api;

import java.util.Optional;
import java.util.UUID;

/** Explicit create path; no production Strategy event listener in B01. */
public interface TradingIntents {
    Optional<TradingIntentView> create(TradingIntentCreate request);
    Optional<TradingIntentView> byId(UUID intentId);
    Optional<TradingIntentView> byDecision(UUID decisionId);
    TradingIntentPage byTargetPosition(UUID portfolioId, UUID positionId, int limit, String cursor);
    TradingIntentPage list(TradingIntentQuery query);
}
