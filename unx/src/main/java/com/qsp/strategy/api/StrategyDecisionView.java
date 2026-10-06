package com.qsp.strategy.api;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Public read-only stored Decision, including exact immutable Evidence. */
public record StrategyDecisionView(UUID decisionId, UUID evaluationId, DecisionType decisionType,
        UUID targetPositionId, ReasonCode primaryReasonCode, List<ReasonCode> reasonCodes,
        DecisionEvidence evidence, UUID strategyVersionId, UUID configSnapshotId,
        Optional<SignalEvaluationKey> signalSnapshotKey, Instant asOfKlineOpenTime,
        ExecutionMode executionMode, Instant createdAt) {
    public StrategyDecisionView { reasonCodes = List.copyOf(reasonCodes); }
}
