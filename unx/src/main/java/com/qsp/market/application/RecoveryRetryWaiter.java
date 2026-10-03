package com.qsp.market.application;

import java.time.Duration;

/** Waits once between history attempts; tests can advance QspClock without real delay. */
public interface RecoveryRetryWaiter {
    void await(Duration delay);
}
