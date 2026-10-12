package com.qsp.strategy.application;

import java.util.List;

/** Exact durable result; CREATED alone denotes a newly published logical opportunity. */
public record StrategyEvaluationProcessOutcome(Kind kind, DurableStrategyEvaluation evaluation,
        List<DurableStrategyDecision> decisions) {
    public enum Kind { CREATED, REUSED, CONFLICT, IN_PROGRESS, FAILED }
    public StrategyEvaluationProcessOutcome {
        decisions = List.copyOf(decisions);
    }
}
