package com.qsp.portfolio.api;

import java.util.UUID;

/** All supplied filters are conjunctive; newest creation first with a stable ID tie breaker. */
public record PositionQuery(UUID portfolioId, UUID strategyVersionId, String symbol, String state,
        int limit, String cursor) {
    public PositionQuery {
        if (limit < 1 || limit > 200) throw new IllegalArgumentException("limit must be 1..200");
        if (symbol != null && symbol.isBlank() || state != null && state.isBlank()
                || cursor != null && cursor.isBlank()) throw new IllegalArgumentException("blank filter or cursor");
    }
}
