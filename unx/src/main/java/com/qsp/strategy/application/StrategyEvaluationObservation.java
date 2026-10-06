package com.qsp.strategy.application;

import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;

/** Best-effort low-cardinality counters; never controls persistence or delivery. */
public interface StrategyEvaluationObservation {
    void evaluation(ExecutionMode mode, StrategyEvaluationStatus status);
    void decision(ExecutionMode mode, DecisionType type);
    void publication(String eventType, String outcome);
}
