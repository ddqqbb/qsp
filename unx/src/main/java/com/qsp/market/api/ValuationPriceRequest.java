package com.qsp.market.api;

import java.time.Instant;
import java.util.Objects;

/** Explicit UTC point-in-time boundary; no implicit clock fallback. */
public record ValuationPriceRequest(String symbol, String interval, Instant valuationAsOf) {
    public ValuationPriceRequest {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(valuationAsOf, "valuationAsOf");
    }
}
