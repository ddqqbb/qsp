package com.qsp.trading.api;

import java.util.List;

public record TradingIntentPage(List<TradingIntentView> items, String nextCursor) {
    public TradingIntentPage { items = List.copyOf(items); }
}
