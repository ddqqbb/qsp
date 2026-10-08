package com.qsp.portfolio.api;

import java.util.List;

public record PositionPage(List<PositionView> items, String nextCursor) {
    public PositionPage { items = List.copyOf(items); }
}
