package com.qsp.strategy.domain.decision;

import java.util.ArrayList;
import java.util.Comparator;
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
        new StrategyEvaluationResultValidator().validate(sorted);
        decisions = List.copyOf(sorted);
    }
}
