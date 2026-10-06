package com.qsp.strategy.api;

import com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode;
import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import java.time.Instant;
import java.util.UUID;

/** Public read-only historical Evaluation with resolved frozen provenance. */
public record StrategyEvaluationView(UUID evaluationId, StrategyEvaluationKey key, UUID configSnapshotId,
        String runtimeCodeRevision, StrategyEvaluationStatus status, Instant startedAt,
        Instant completedAt, Instant createdAt, String configHash, String definitionHash,
        StrategyEvaluationFailureCode failureCode) { }
