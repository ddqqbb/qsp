package com.qsp.strategy.application;

import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable audit view; the key, not id, is logical identity. */
public record DurableStrategyEvaluation(UUID evaluationId, StrategyEvaluationKey key,
        UUID configSnapshotId, String runtimeCodeRevision, StrategyEvaluationStatus status,
        Instant startedAt, Instant completedAt, Instant createdAt,
        String configHash, String definitionHash, StrategyEvaluationFailureCode failureCode) {
    public DurableStrategyEvaluation(UUID evaluationId, StrategyEvaluationKey key,
            UUID configSnapshotId, String runtimeCodeRevision, StrategyEvaluationStatus status,
            Instant startedAt, Instant completedAt, Instant createdAt,
            String configHash, String definitionHash) {
        this(evaluationId, key, configSnapshotId, runtimeCodeRevision, status,
                startedAt, completedAt, createdAt, configHash, definitionHash, null);
    }
    public DurableStrategyEvaluation {
        Objects.requireNonNull(evaluationId);
        Objects.requireNonNull(key);
        Objects.requireNonNull(configSnapshotId);
        if (runtimeCodeRevision == null || runtimeCodeRevision.isBlank())
            throw new IllegalArgumentException("runtimeCodeRevision required");
        Objects.requireNonNull(status);
        Objects.requireNonNull(startedAt);
        Objects.requireNonNull(createdAt);
        if (status == StrategyEvaluationStatus.STARTED ? completedAt != null
                : completedAt == null || completedAt.isBefore(startedAt))
            throw new IllegalArgumentException("invalid evaluation completion time");
        if ((status == StrategyEvaluationStatus.FAILED) != (failureCode != null))
            throw new IllegalArgumentException("failureCode required exactly for FAILED");
    }
}
