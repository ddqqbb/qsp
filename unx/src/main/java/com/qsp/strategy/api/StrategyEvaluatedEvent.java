package com.qsp.strategy.api;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import java.time.Instant;
import java.util.UUID;

/** Committed evaluation fact; consumers must use transactional event delivery. */
public record StrategyEvaluatedEvent(UUID eventId, UUID evaluationId, UUID strategyVersionId,
        String symbol, String interval, Instant asOfKlineOpenTime, ExecutionMode executionMode,
        StrategyEvaluationStatus status, String runtimeCodeRevision, Instant occurredAt,
        UUID correlationId) { }
