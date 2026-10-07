package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.UUID;

/** Caller-assigned identity and frozen origin; does not claim TradingIntent authority. */
public record PositionSeed(UUID positionId, UUID portfolioId, String symbol, UUID strategyVersionId,
        UUID entryTradingIntentId, String exitDefinitionReference, Instant createdAt) { }
