package com.qsp.portfolio.api;

import java.util.Objects;
import java.util.UUID;

/** Bounded newest-first snapshot history for one authoritative Portfolio. */
public record PortfolioSnapshotQuery(UUID portfolioId, int limit, String cursor) {
    public static final int MAX_LIMIT = 200;

    public PortfolioSnapshotQuery {
        Objects.requireNonNull(portfolioId, "portfolioId");
        if (limit < 1 || limit > MAX_LIMIT) throw new IllegalArgumentException("limit must be 1..200");
        if (cursor != null && cursor.isBlank())
            throw new IllegalArgumentException("cursor must be opaque non-blank text");
    }
}
