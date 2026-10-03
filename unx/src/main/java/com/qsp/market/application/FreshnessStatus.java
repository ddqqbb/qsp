package com.qsp.market.application;

/** Freshness of the latest persisted CLOSED candle against the conservative expected boundary. */
public enum FreshnessStatus {
    UNKNOWN, FRESH, STALE
}
