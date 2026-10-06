package com.qsp.strategy.application;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Persisted decision fact, separate from the pure Runtime decision. */
public record DurableStrategyDecision(UUID decisionId, UUID evaluationId, DecisionType decisionType,
        UUID targetPositionId, ReasonCode primaryReasonCode, List<ReasonCode> reasonCodes,
        DecisionEvidence evidence, UUID strategyVersionId, UUID configSnapshotId,
        Optional<SignalEvaluationKey> signalSnapshotKey, Instant asOfKlineOpenTime,
        ExecutionMode executionMode, Instant createdAt) {
    public DurableStrategyDecision {
        Objects.requireNonNull(decisionId);
        Objects.requireNonNull(evaluationId);
        Objects.requireNonNull(decisionType);
        Objects.requireNonNull(primaryReasonCode);
        reasonCodes = List.copyOf(reasonCodes);
        Objects.requireNonNull(evidence);
        Objects.requireNonNull(strategyVersionId);
        Objects.requireNonNull(configSnapshotId);
        Objects.requireNonNull(signalSnapshotKey);
        Objects.requireNonNull(asOfKlineOpenTime);
        Objects.requireNonNull(executionMode);
        Objects.requireNonNull(createdAt);
        boolean targeted = decisionType == DecisionType.SELL || decisionType == DecisionType.HOLD;
        if (targeted != (targetPositionId != null)) throw new IllegalArgumentException("invalid target");
    }
}
