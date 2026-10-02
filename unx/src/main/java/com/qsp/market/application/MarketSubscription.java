package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import java.util.Objects;

/** Provider-independent logical stream identity. */
public record MarketSubscription(MarketSymbol symbol, MarketInterval interval) {
    public MarketSubscription {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
    }
}
