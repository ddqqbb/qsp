package com.qsp.strategy.domain.context;

import java.time.Instant;
import java.util.Objects;

/** Both instants are supplied by the caller and remain distinct facts. */
public record TimeContext(Instant marketTime, Instant evaluationTime) {
    public TimeContext {
        Objects.requireNonNull(marketTime, "marketTime");
        Objects.requireNonNull(evaluationTime, "evaluationTime");
    }
}
