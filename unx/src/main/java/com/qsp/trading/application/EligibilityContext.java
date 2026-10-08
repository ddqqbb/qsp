package com.qsp.trading.application;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Caller-supplied evaluation clock and explicit Market subscription identity. */
public record EligibilityContext(Instant checkedAt, String interval, Duration maxMarketAge,
        Duration maxRulesAge) {
    public EligibilityContext {
        Objects.requireNonNull(checkedAt); Objects.requireNonNull(interval);
        Objects.requireNonNull(maxMarketAge); Objects.requireNonNull(maxRulesAge);
        if (interval.isBlank() || maxMarketAge.isNegative() || maxMarketAge.isZero()
                || maxRulesAge.isNegative() || maxRulesAge.isZero())
            throw new IllegalArgumentException("invalid eligibility observation bounds");
    }
}
