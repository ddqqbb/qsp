package com.qsp.strategy.application;

import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence port. Save is called within the application transaction. */
public interface StrategyEvaluationRepository {
    /** Transaction-scoped PostgreSQL lock for the complete logical key. */
    void lockKey(StrategyEvaluationKey key);
    void insertStarted(DurableStrategyEvaluation evaluation);
    void complete(UUID id, com.qsp.strategy.domain.decision.StrategyEvaluationStatus status,
            java.time.Instant completedAt, List<DurableStrategyDecision> decisions);
    void fail(UUID id, com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode code,
            java.time.Instant completedAt);
    void insert(DurableStrategyEvaluation evaluation, List<DurableStrategyDecision> decisions);
    Optional<DurableStrategyEvaluation> findById(UUID id);
    Optional<DurableStrategyEvaluation> findByKey(StrategyEvaluationKey key);
    Optional<DurableStrategyDecision> findDecision(UUID id);
    List<DurableStrategyDecision> decisions(UUID evaluationId);
    List<DurableStrategyDecision> search(com.qsp.strategy.api.StrategyDecisionFilter filter);
}
