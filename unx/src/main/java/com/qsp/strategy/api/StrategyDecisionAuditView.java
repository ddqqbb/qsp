package com.qsp.strategy.api;

/** Immutable stored evidence plus exact Evaluation/Version/Config provenance. */
public record StrategyDecisionAuditView(StrategyDecisionView decision,
        StrategyEvaluationView evaluation) { }
