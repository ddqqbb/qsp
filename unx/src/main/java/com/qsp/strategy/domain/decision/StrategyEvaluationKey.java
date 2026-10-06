package com.qsp.strategy.domain.decision;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalStateScope;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Stable logical evaluation identity, independent of audit UUIDs and processing time. */
public record StrategyEvaluationKey(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, ExecutionMode executionMode, String runScope) {
    public StrategyEvaluationKey {
        new SignalStateScope(strategyVersionId, symbol, interval, executionMode, runScope);
        Objects.requireNonNull(asOfKlineOpenTime, "asOfKlineOpenTime");
    }

    public static StrategyEvaluationKey of(UUID version, String symbol, String interval,
            Instant asOf, ExecutionMode mode, String runId) {
        var scope = SignalStateScope.of(version, symbol, interval, mode, runId);
        return new StrategyEvaluationKey(version, symbol, interval, asOf, mode, scope.runScope());
    }
}
