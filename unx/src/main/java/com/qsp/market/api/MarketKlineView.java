package com.qsp.market.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Exchange-independent, immutable projection of a normalized QSP Kline. */
public record MarketKlineView(
        String symbol, String interval, Instant openTime, Instant closeTime,
        BigDecimal openPrice, BigDecimal highPrice, BigDecimal lowPrice, BigDecimal closePrice,
        BigDecimal baseVolume, BigDecimal quoteVolume, long tradeCount,
        BigDecimal takerBuyBaseVolume, BigDecimal takerBuyQuoteVolume,
        MarketKlineState state, Instant sourceEventTime) {

    public MarketKlineView {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(openTime, "openTime");
        Objects.requireNonNull(closeTime, "closeTime");
        Objects.requireNonNull(openPrice, "openPrice");
        Objects.requireNonNull(highPrice, "highPrice");
        Objects.requireNonNull(lowPrice, "lowPrice");
        Objects.requireNonNull(closePrice, "closePrice");
        Objects.requireNonNull(baseVolume, "baseVolume");
        Objects.requireNonNull(quoteVolume, "quoteVolume");
        Objects.requireNonNull(takerBuyBaseVolume, "takerBuyBaseVolume");
        Objects.requireNonNull(takerBuyQuoteVolume, "takerBuyQuoteVolume");
        Objects.requireNonNull(state, "state");
    }
}
