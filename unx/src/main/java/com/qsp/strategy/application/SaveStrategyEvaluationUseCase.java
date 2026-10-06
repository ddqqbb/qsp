package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Saves one supplied, completed Runtime fact set atomically. No duplicate claim or events. */
public final class SaveStrategyEvaluationUseCase {
    private final StrategyEvaluationRepository repository;
    private final QspClock clock;
    private final RuntimeRevisionSource revision;
    private final TransactionTemplate transactions;

    public SaveStrategyEvaluationUseCase(StrategyEvaluationRepository repository, QspClock clock,
            RuntimeRevisionSource revision, PlatformTransactionManager manager) {
        this.repository = Objects.requireNonNull(repository);
        this.clock = Objects.requireNonNull(clock);
        this.revision = Objects.requireNonNull(revision);
        this.transactions = new TransactionTemplate(Objects.requireNonNull(manager));
    }

    public DurableStrategyEvaluation save(StrategyEvaluationKey key, UUID configSnapshotId,
            Optional<SignalEvaluationKey> signalSnapshotKey, StrategyEvaluationResult result,
            Instant startedAt) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(configSnapshotId);
        Objects.requireNonNull(signalSnapshotKey);
        Objects.requireNonNull(result);
        Objects.requireNonNull(startedAt);
        signalSnapshotKey.ifPresent(signal -> {
            var scope = signal.scope();
            if (!scope.strategyVersionId().equals(key.strategyVersionId())
                    || !scope.symbol().equals(key.symbol()) || !scope.interval().equals(key.interval())
                    || scope.executionMode() != key.executionMode() || !scope.runScope().equals(key.runScope())
                    || !signal.asOfKlineOpenTime().equals(key.asOfKlineOpenTime()))
                throw new IllegalArgumentException("signal snapshot key does not match evaluation");
        });
        var completedAt = clock.now();
        var status = result.decisions().getFirst().decisionType() == DecisionType.SKIP
                ? StrategyEvaluationStatus.SKIPPED : StrategyEvaluationStatus.COMPLETED;
        if (status == StrategyEvaluationStatus.COMPLETED && signalSnapshotKey.isEmpty())
            throw new IllegalArgumentException("completed Runtime result requires persisted SignalSnapshot key");
        var evaluation = new DurableStrategyEvaluation(UUID.randomUUID(), key, configSnapshotId,
                revision.sourceRevision(), status, startedAt, completedAt, completedAt, null, null);
        var decisions = result.decisions().stream().map(decision -> new DurableStrategyDecision(
                UUID.randomUUID(), evaluation.evaluationId(), decision.decisionType(), decision.targetPositionId(),
                decision.primaryReasonCode(), decision.reasonCodes(), decision.evidence(), key.strategyVersionId(),
                configSnapshotId, signalSnapshotKey, key.asOfKlineOpenTime(), key.executionMode(), completedAt))
                .toList();
        return transactions.execute(ignored -> {
            repository.insert(evaluation, decisions);
            return repository.findById(evaluation.evaluationId()).orElseThrow();
        });
    }
}
