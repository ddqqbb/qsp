package com.qsp.strategy.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Cross-module historical read contract; never evaluates a strategy. */
public interface StrategyEvaluationQueries {
    Optional<StrategyEvaluationView> evaluation(UUID id);
    Optional<StrategyDecisionAuditView> decision(UUID id);
    List<StrategyDecisionAuditView> decisions(StrategyDecisionFilter filter);
}
