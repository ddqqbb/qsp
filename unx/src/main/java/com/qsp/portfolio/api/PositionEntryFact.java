package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;

/** Already normalized entry values; fee/cost formulas remain with later financial authority. */
public record PositionEntryFact(BigDecimal quantity, BigDecimal grossQuote, BigDecimal feeQuote,
        BigDecimal acquisitionCostDelta, BigDecimal resultingAverageEntryPrice,
        Instant executedAt, Instant processedAt) { }
