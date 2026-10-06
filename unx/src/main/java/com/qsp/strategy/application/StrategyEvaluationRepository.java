package com.qsp.strategy.application;

import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence port. Save is called within the application transaction. */
public interface StrategyEvaluationRepository {
    void insert(DurableStrategyEvaluation evaluation, List<DurableStrategyDecision> decisions);
    Optional<DurableStrategyEvaluation> findById(UUID id);
    Optional<DurableStrategyEvaluation> findByKey(StrategyEvaluationKey key);
    Optional<DurableStrategyDecision> findDecision(UUID id);
    List<DurableStrategyDecision> decisions(UUID evaluationId);
}
