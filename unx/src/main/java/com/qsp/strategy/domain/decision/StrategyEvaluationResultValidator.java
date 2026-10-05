package com.qsp.strategy.domain.decision;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Pure V1 cross-decision invariant gate; malformed results cannot reach Trading. */
public final class StrategyEvaluationResultValidator {
    public void validate(List<StrategyDecision> decisions) {
        Objects.requireNonNull(decisions, "decisions");
        if (decisions.isEmpty()) throw new InvalidStrategyResultException("empty result");
        int buys = 0;
        var targets = new HashSet<UUID>();
        for (var decision : decisions) {
            if (decision == null) throw new InvalidStrategyResultException("null decision");
            if (decision.primaryReasonCode() == null || decision.evidence() == null)
                throw new InvalidStrategyResultException("reason and evidence required");
            switch (decision.decisionType()) {
                case BUY -> {
                    if (decision.targetPositionId() != null) throw new InvalidStrategyResultException("BUY target");
                    buys++;
                }
                case SELL, HOLD -> {
                    if (decision.targetPositionId() == null || !targets.add(decision.targetPositionId()))
                        throw new InvalidStrategyResultException("duplicate or missing position target");
                }
                case SKIP, NO_ACTION -> {
                    if (decision.targetPositionId() != null || decisions.size() != 1)
                        throw new InvalidStrategyResultException("global decision must be exclusive");
                }
            }
        }
        if (buys > 1) throw new InvalidStrategyResultException("at most one BUY");
    }
}
