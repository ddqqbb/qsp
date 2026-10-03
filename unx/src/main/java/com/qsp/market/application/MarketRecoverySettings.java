package com.qsp.market.application;

import java.time.Duration;
import java.util.Objects;

/** Bounds for one recovery run, independent of provider transport limits. */
public record MarketRecoverySettings(int pageSize, int maxPagesPerRun,
        Duration maxLookbackDuration, Duration overallRecoveryTimeout,
        Duration initialHistoryLookback, int maxAttemptsPerPage,
        Duration retryDelay, Duration maxRetryDelay) {
    public MarketRecoverySettings {
        if (pageSize < 1 || pageSize > 20 || maxPagesPerRun < 1) {
            throw new IllegalArgumentException("Invalid recovery page bounds");
        }
        Objects.requireNonNull(maxLookbackDuration);
        Objects.requireNonNull(overallRecoveryTimeout);
        Objects.requireNonNull(initialHistoryLookback);
        Objects.requireNonNull(retryDelay);
        Objects.requireNonNull(maxRetryDelay);
        if (maxLookbackDuration.isNegative() || maxLookbackDuration.isZero()
                || overallRecoveryTimeout.isNegative() || overallRecoveryTimeout.isZero()
                || initialHistoryLookback.isNegative() || initialHistoryLookback.isZero()
                || initialHistoryLookback.compareTo(maxLookbackDuration) > 0
                || maxAttemptsPerPage < 1 || retryDelay.isNegative() || retryDelay.isZero()
                || maxRetryDelay.compareTo(retryDelay) < 0) {
            throw new IllegalArgumentException("Invalid recovery duration bounds");
        }
        try {
            maxRetryDelay.toNanos();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Recovery retry delay is too large", exception);
        }
    }
}
