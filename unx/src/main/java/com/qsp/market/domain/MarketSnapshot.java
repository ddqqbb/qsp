package com.qsp.market.domain;

import java.time.Instant;
import java.util.Objects;

/** Immutable market context at an explicit evaluation market time. */
public record MarketSnapshot(
        MarketSymbol symbol, MarketInterval interval, Instant asOf, MarketKline latestClosedKline) {

    public MarketSnapshot {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(asOf, "asOf");
        Objects.requireNonNull(latestClosedKline, "latestClosedKline");
        if (!symbol.equals(latestClosedKline.symbol()) || interval != latestClosedKline.interval()) {
            throw new IllegalArgumentException("latestClosedKline must match snapshot symbol and interval");
        }
        if (latestClosedKline.state() != KlineState.CLOSED) {
            throw new IllegalArgumentException("latestClosedKline must be CLOSED");
        }
        if (latestClosedKline.closeTime().isAfter(asOf)) {
            throw new IllegalArgumentException("latestClosedKline closes after snapshot asOf");
        }
        if (latestClosedKline.sourceEventTime() != null && latestClosedKline.sourceEventTime().isAfter(asOf)) {
            throw new IllegalArgumentException("latestClosedKline source event occurs after snapshot asOf");
        }
    }
}
