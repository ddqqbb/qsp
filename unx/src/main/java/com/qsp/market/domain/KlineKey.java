package com.qsp.market.domain;

import java.time.Instant;
import java.util.Objects;

/** Natural candle identity; storage UUIDs do not participate. */
public record KlineKey(MarketSymbol symbol, MarketInterval interval, Instant openTime) {

    public KlineKey {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(openTime, "openTime");
    }
}
