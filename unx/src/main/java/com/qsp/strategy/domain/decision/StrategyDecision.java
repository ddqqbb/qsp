package com.qsp.strategy.domain.decision;

import java.util.TreeSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Deterministic runtime fact, not a persisted decision or trading command. */
public record StrategyDecision(DecisionType decisionType, UUID targetPositionId,
        ReasonCode primaryReasonCode, List<ReasonCode> reasonCodes, DecisionEvidence evidence) {
    public StrategyDecision {
        Objects.requireNonNull(decisionType, "decisionType");
        Objects.requireNonNull(primaryReasonCode, "primaryReasonCode");
        Objects.requireNonNull(reasonCodes, "reasonCodes");
        Objects.requireNonNull(evidence, "evidence");
        boolean targeted = decisionType == DecisionType.SELL || decisionType == DecisionType.HOLD;
        if (targeted != (targetPositionId != null)) {
            throw new InvalidStrategyResultException(decisionType + " targetPositionId rule violated");
        }
        var normalized = new TreeSet<ReasonCode>(java.util.Comparator.comparing(Enum::name));
        normalized.add(primaryReasonCode);
        for (ReasonCode reason : reasonCodes) {
            normalized.add(Objects.requireNonNull(reason, "reasonCode"));
        }
        reasonCodes = List.copyOf(normalized);
    }
}
