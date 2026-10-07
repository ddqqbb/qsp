package com.qsp.portfolio.api;

import java.util.List;
import java.util.Objects;

/** Immutable keyset page; null nextCursor means history is exhausted. */
public record PortfolioSnapshotPage(List<PortfolioSnapshotView> items, String nextCursor) {
    public PortfolioSnapshotPage {
        items = List.copyOf(Objects.requireNonNull(items, "items"));
        if (nextCursor != null && nextCursor.isBlank())
            throw new IllegalArgumentException("nextCursor must be opaque non-blank text");
    }
}
