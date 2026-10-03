package com.qsp.market.application;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable B01 recovery outcome; RECONCILING still requires B02 work. */
public record MarketRecoveryResult(MarketSubscription subscription, UUID recoveryRunId,
        Instant startedAt, Instant completedAt, MarketGapReport startingReport,
        MarketGapReport finalReport, MarketRecoveryState state, Outcome outcome,
        MarketHistoryException.Classification historyFailureClassification,
        int pagesRequested, int networkAttempts, int retryCount, int observationsProcessed) {
    public enum Outcome {
        NO_BACKFILL_NEEDED, BACKFILL_COMPLETED, ALREADY_RUNNING,
        GAP_REMAINS, EMPTY_BOOTSTRAP, MAX_PAGES_EXCEEDED, MAX_LOOKBACK_EXCEEDED,
        OVERALL_TIMEOUT, HISTORY_GATEWAY_FAILED, HISTORY_RETRY_EXHAUSTED, INVALID_HISTORY_RESPONSE,
        CLOSED_DATA_CONFLICT, PROCESSING_FAILED, NO_EXPECTED_CLOSED
    }

    public MarketRecoveryResult {
        Objects.requireNonNull(subscription);
        Objects.requireNonNull(recoveryRunId);
        Objects.requireNonNull(startedAt);
        Objects.requireNonNull(completedAt);
        Objects.requireNonNull(state);
        Objects.requireNonNull(outcome);
        if (pagesRequested < 0 || networkAttempts < pagesRequested || retryCount < 0
                || retryCount != networkAttempts - pagesRequested || observationsProcessed < 0) {
            throw new IllegalArgumentException("Negative recovery counts");
        }
    }
}
