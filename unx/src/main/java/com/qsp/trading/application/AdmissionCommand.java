package com.qsp.trading.application;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/** Trusted application command. IDs are stable proposals; the Intent supplies economic facts. */
public record AdmissionCommand(UUID tradingIntentId, long expectedRevision, UUID executionRequestId,
        UUID reservationId, UUID entryPositionId, String interval, Duration maxMarketAge,
        Duration maxRulesAge) {
    public AdmissionCommand {
        Objects.requireNonNull(tradingIntentId);
        Objects.requireNonNull(executionRequestId);
        Objects.requireNonNull(interval);
        Objects.requireNonNull(maxMarketAge);
        Objects.requireNonNull(maxRulesAge);
        if (expectedRevision < 0 || interval.isBlank() || maxMarketAge.isNegative()
                || maxMarketAge.isZero() || maxRulesAge.isNegative() || maxRulesAge.isZero())
            throw new IllegalArgumentException("invalid Admission context");
    }
}
