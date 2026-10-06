package com.qsp.strategy.api;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.DecisionType;
import java.time.Instant;
import java.util.UUID;

/** BUY/SELL decision fact, carrying IDs rather than mutable evidence. */
public record StrategyDecisionCreatedEvent(UUID eventId, UUID decisionId, UUID evaluationId,
        UUID strategyVersionId, DecisionType decisionType, UUID targetPositionId,
        String symbol, String interval, Instant asOfKlineOpenTime, ExecutionMode executionMode,
        Instant occurredAt, UUID correlationId) { }
