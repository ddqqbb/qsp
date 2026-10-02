package com.qsp.market.api;

import java.util.List;
import java.util.Objects;

/** Immutable ASC openTime page; null nextCursor means no further page. */
public record ClosedKlinePage(List<MarketKlineView> items, String nextCursor) {

    public ClosedKlinePage {
        items = List.copyOf(Objects.requireNonNull(items, "items"));
        if (cursorIsBlank(nextCursor)) {
            throw new IllegalArgumentException("nextCursor must be opaque non-blank text");
        }
    }

    private static boolean cursorIsBlank(String cursor) {
        return cursor != null && cursor.isBlank();
    }
}
