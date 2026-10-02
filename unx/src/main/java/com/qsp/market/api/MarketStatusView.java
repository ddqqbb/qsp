package com.qsp.market.api;

import java.time.Instant;
import java.util.Objects;

/** Independent transport, data quality and readiness observations. No state is derived here. */
public record MarketStatusView(
        String symbol, String interval, MarketConnectionState connectionState,
        MarketDataQuality dataQuality, MarketReadiness readiness,
        Instant latestClosedKlineOpenTime, Instant latestClosedKlineCloseTime,
        Instant lastMessageReceivedAt, Instant lastCheckedAt) {

    public MarketStatusView {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(connectionState, "connectionState");
        Objects.requireNonNull(dataQuality, "dataQuality");
        Objects.requireNonNull(readiness, "readiness");
    }
}
