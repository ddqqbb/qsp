package com.qsp.market.internal.binance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Provider field names stay in this transport type. Decimal values stay as strings. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BinanceKlinePayload(
        @JsonProperty("t") Long openTime,
        @JsonProperty("T") Long closeTime,
        @JsonProperty("s") String symbol,
        @JsonProperty("i") String interval,
        @JsonProperty("o") String open,
        @JsonProperty("h") String high,
        @JsonProperty("l") String low,
        @JsonProperty("c") String close,
        @JsonProperty("v") String baseVolume,
        @JsonProperty("q") String quoteVolume,
        @JsonProperty("n") Long tradeCount,
        @JsonProperty("V") String takerBuyBaseVolume,
        @JsonProperty("Q") String takerBuyQuoteVolume,
        @JsonProperty("x") Boolean closed) {
}
