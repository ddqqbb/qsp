package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Caller-supplied normalized observation; this contract performs no valuation. */
public record PositionPeakFact(BigDecimal price, BigDecimal profitRate,
        Instant observedAt, Instant processedAt) {
    public PositionPeakFact {
        Objects.requireNonNull(price, "price");
        Objects.requireNonNull(profitRate, "profitRate");
        Objects.requireNonNull(observedAt, "observedAt");
        Objects.requireNonNull(processedAt, "processedAt");
    }
}
