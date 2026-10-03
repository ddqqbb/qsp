package com.qsp.market.api;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Independent transport, data quality and readiness observations. No state is derived here. */
public record MarketStatusView(
        String symbol, String interval, MarketConnectionState connectionState,
        MarketDataQuality dataQuality, MarketReadiness readiness,
        Instant latestClosedKlineOpenTime, Instant latestClosedKlineCloseTime,
        Instant lastMessageReceivedAt, Instant lastCheckedAt,
        String recoveryState, Instant expectedLatestClosedOpenTime,
        boolean hasGap, boolean conflict, List<String> reasonCodes) {

    public MarketStatusView {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(connectionState, "connectionState");
        Objects.requireNonNull(dataQuality, "dataQuality");
        Objects.requireNonNull(readiness, "readiness");
        reasonCodes = List.copyOf(Objects.requireNonNull(reasonCodes, "reasonCodes"));
    }

    public MarketStatusView(String symbol, String interval, MarketConnectionState connectionState,
            MarketDataQuality dataQuality, MarketReadiness readiness,
            Instant latestClosedKlineOpenTime, Instant latestClosedKlineCloseTime,
            Instant lastMessageReceivedAt, Instant lastCheckedAt) {
        this(symbol, interval, connectionState, dataQuality, readiness,
                latestClosedKlineOpenTime, latestClosedKlineCloseTime, lastMessageReceivedAt,
                lastCheckedAt, null, null, false, false, List.of());
    }

    @JsonProperty("asOf")
    public Instant asOf() {
        return lastCheckedAt;
    }
}
