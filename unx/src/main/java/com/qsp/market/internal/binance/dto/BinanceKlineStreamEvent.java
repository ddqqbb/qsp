package com.qsp.market.internal.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Binance Spot raw kline stream envelope. All timestamps are epoch milliseconds. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceKlineStreamEvent(
        @JsonProperty("E") Long eventTime,
        @JsonProperty("s") String symbol,
        @JsonProperty("k") BinanceKlinePayload kline) {
}
