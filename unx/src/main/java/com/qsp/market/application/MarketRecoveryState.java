package com.qsp.market.application;

/** Runtime recovery phase; readiness is a separate authority. */
public enum MarketRecoveryState {
    STARTING, CONNECTING, INITIALIZING, READY, DISCONNECTED, RECONNECTING,
    BACKFILLING, RECONCILING, DEGRADED, FAILED
}
