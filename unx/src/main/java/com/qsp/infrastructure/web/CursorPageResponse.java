package com.qsp.infrastructure.web;

import java.util.List;
import java.util.Objects;

/** Stable transport shape for bounded cursor pages. */
public record CursorPageResponse<T>(List<T> items, String nextCursor, boolean hasMore, int pageSize) {
    public CursorPageResponse {
        items = List.copyOf(Objects.requireNonNull(items));
        if (pageSize < 1 || hasMore != (nextCursor != null)) {
            throw new IllegalArgumentException("Invalid cursor page");
        }
    }
}
