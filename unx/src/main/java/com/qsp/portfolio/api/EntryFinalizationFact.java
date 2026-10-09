package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Trading has proven a terminal BUY Order and complete local applied Fill coverage. */
public record EntryFinalizationFact(UUID orderId, UUID tradingIntentId, UUID portfolioId,
        UUID positionId, UUID strategyVersionId, String symbol, String terminalStatus,
        BigDecimal localAppliedQuantity, Instant processedAt) { }
