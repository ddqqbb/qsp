package com.qsp.market.api;

import java.time.Instant;
import java.util.Objects;

/** Bounded CLOSED Kline query on openTime in [fromInclusive, toExclusive). */
public record ClosedKlineQuery(
        String symbol, String interval, Instant fromInclusive, Instant toExclusive,
        int limit, String cursor) {

    public static final int MAX_LIMIT = 200;

    public ClosedKlineQuery {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive)) {
            throw new IllegalArgumentException("fromInclusive must precede toExclusive");
        }
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_LIMIT);
        }
        if (cursor != null && cursor.isBlank()) {
            throw new IllegalArgumentException("cursor must be opaque non-blank text");
        }
    }
}
