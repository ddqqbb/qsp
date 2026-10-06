package com.qsp.strategy.api;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import java.time.Instant;
import java.util.UUID;

/** Bounded historical query, ordered by decision creation time and ID. */
public record StrategyDecisionFilter(Instant fromInclusive, Instant toExclusive, int limit, int offset,
        UUID strategyVersionId, String symbol, String interval, UUID targetPositionId,
        ExecutionMode executionMode, DecisionType decisionType, ReasonCode reasonCode) {
    public StrategyDecisionFilter {
        if (fromInclusive == null || toExclusive == null || !fromInclusive.isBefore(toExclusive))
            throw new IllegalArgumentException("bounded time range required");
        if (limit < 1 || limit > 200 || offset < 0)
            throw new IllegalArgumentException("limit must be 1..200 and offset nonnegative");
    }
}
