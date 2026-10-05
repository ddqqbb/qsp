package com.qsp.strategy.domain.context;

import java.time.Instant;
import java.util.Objects;

public record SignalEvaluationKey(SignalStateScope scope, Instant asOfKlineOpenTime) {
    public SignalEvaluationKey {
        Objects.requireNonNull(scope, "scope");
        Objects.requireNonNull(asOfKlineOpenTime, "asOfKlineOpenTime");
    }
}
