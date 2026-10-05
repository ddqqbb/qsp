package com.qsp.strategy.domain.decision;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** One pure evaluation result. A successful evaluation without actions emits NO_ACTION. */
public record StrategyEvaluationResult(List<StrategyDecision> decisions) {
    private static final Comparator<StrategyDecision> ORDER = Comparator
            .comparing(StrategyDecision::decisionType)
            .thenComparing(StrategyDecision::targetPositionId,
                    Comparator.nullsFirst(UUID::compareTo));

    public StrategyEvaluationResult {
        Objects.requireNonNull(decisions, "decisions");
        if (decisions.isEmpty()) {
            throw new InvalidStrategyResultException("empty result is ambiguous; use NO_ACTION or SKIP");
        }
        var sorted = new ArrayList<StrategyDecision>();
        for (StrategyDecision decision : decisions) {
            sorted.add(Objects.requireNonNull(decision, "decision"));
        }
        sorted.sort(ORDER);
        var targets = new HashSet<UUID>();
        int buys = 0;
        for (StrategyDecision decision : sorted) {
            switch (decision.decisionType()) {
                case BUY -> buys++;
                case SELL, HOLD -> {
                    if (!targets.add(decision.targetPositionId())) {
                        throw new InvalidStrategyResultException("multiple decisions for one position");
                    }
                }
                case SKIP, NO_ACTION -> {
                    if (sorted.size() != 1) {
                        throw new InvalidStrategyResultException("global decision must be exclusive");
                    }
                }
            }
        }
        if (buys > 1) {
            throw new InvalidStrategyResultException("at most one BUY per evaluation");
        }
        decisions = List.copyOf(sorted);
    }
}
