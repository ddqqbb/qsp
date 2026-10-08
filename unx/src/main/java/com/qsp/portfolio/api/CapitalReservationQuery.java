package com.qsp.portfolio.api;

import java.util.Objects;
import java.util.UUID;

/** Context-bound newest-first keyset history. */
public record CapitalReservationQuery(UUID portfolioId, int limit, String cursor) {
    public CapitalReservationQuery {
        Objects.requireNonNull(portfolioId, "portfolioId");
        if (limit < 1 || limit > 200 || cursor != null && cursor.isBlank())
            throw new IllegalArgumentException("invalid reservation page request");
    }
}
