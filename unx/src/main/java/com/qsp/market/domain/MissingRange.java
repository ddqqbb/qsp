package com.qsp.market.domain;

import java.time.Instant;
import java.util.Objects;

/** Half-open range of missing CLOSED candle open times. */
public record MissingRange(Instant fromInclusive, Instant toExclusive) {
    public MissingRange {
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("Missing range must be non-empty");
        }
    }
}
