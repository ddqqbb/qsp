package com.qsp.strategy.internal.evaluation;

import com.qsp.strategy.api.StrategyDecisionAuditView;
import com.qsp.strategy.api.StrategyDecisionFilter;
import com.qsp.strategy.api.StrategyEvaluationQueries;
import com.qsp.strategy.api.StrategyEvaluationView;
import com.qsp.strategy.api.StrategyDecisionView;
import com.qsp.strategy.application.DurableStrategyEvaluation;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Read-only public projection backed by stored facts and hashes. */
public final class StrategyEvaluationQueryAdapter implements StrategyEvaluationQueries {
    private final JooqStrategyEvaluationRepository repository;

    public StrategyEvaluationQueryAdapter(JooqStrategyEvaluationRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override public Optional<StrategyEvaluationView> evaluation(UUID id) {
        return repository.findById(id).map(StrategyEvaluationQueryAdapter::view);
    }

    @Override public Optional<StrategyDecisionAuditView> decision(UUID id) {
        return repository.findDecision(id).map(this::view);
    }

    @Override public List<StrategyDecisionAuditView> decisions(StrategyDecisionFilter filter) {
        return repository.search(filter).stream().map(this::view).toList();
    }

    private StrategyDecisionAuditView view(com.qsp.strategy.application.DurableStrategyDecision decision) {
        var projection = new StrategyDecisionView(decision.decisionId(), decision.evaluationId(),
                decision.decisionType(), decision.targetPositionId(), decision.primaryReasonCode(),
                decision.reasonCodes(), decision.evidence(), decision.strategyVersionId(),
                decision.configSnapshotId(), decision.signalSnapshotKey(), decision.asOfKlineOpenTime(),
                decision.executionMode(), decision.createdAt());
        return new StrategyDecisionAuditView(projection,
                view(repository.findById(decision.evaluationId()).orElseThrow()));
    }

    private static StrategyEvaluationView view(DurableStrategyEvaluation fact) {
        return new StrategyEvaluationView(fact.evaluationId(), fact.key(), fact.configSnapshotId(),
                fact.runtimeCodeRevision(), fact.status(), fact.startedAt(), fact.completedAt(),
                fact.createdAt(), fact.configHash(), fact.definitionHash(), fact.failureCode());
    }
}
