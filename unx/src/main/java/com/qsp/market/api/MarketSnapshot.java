package com.qsp.market.api;

import java.time.Instant;
import java.util.Objects;

/** Frozen public CLOSED market fact and its independently supplied readiness. */
public record MarketSnapshot(MarketKlineView latestClosedKline, MarketReadiness readiness) {

    public MarketSnapshot {
        Objects.requireNonNull(latestClosedKline, "latestClosedKline");
        Objects.requireNonNull(readiness, "readiness");
        if (latestClosedKline.state() != MarketKlineState.CLOSED) {
            throw new IllegalArgumentException("latestClosedKline must be CLOSED");
        }
        if (!latestClosedKline.closeTime().isAfter(latestClosedKline.openTime())) {
            throw new IllegalArgumentException("latestClosedKline closeTime must follow openTime");
        }
    }

    public String symbol() { return latestClosedKline.symbol(); }
    public String interval() { return latestClosedKline.interval(); }
    public Instant asOfKlineOpenTime() { return latestClosedKline.openTime(); }
    public Instant marketTime() { return latestClosedKline.closeTime(); }
}
