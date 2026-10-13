package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.api.StrategyDecisionCreatedEvent;
import com.qsp.strategy.api.StrategyEvaluatedEvent;
import com.qsp.strategy.domain.context.InvalidStrategyContextException;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.InvalidStrategyResultException;
import com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode;
import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import com.qsp.strategy.domain.runtime.StrategyCalculationFailureException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Transactional claim/reuse boundary for one logical StrategyEvaluationKey. */
public final class SaveStrategyEvaluationUseCase {
    public record PreparedResult(StrategyEvaluationResult result, Runnable afterCalculation) {
        public PreparedResult {
            Objects.requireNonNull(result);
            Objects.requireNonNull(afterCalculation);
        }
    }
    private static final Logger LOG = LoggerFactory.getLogger(SaveStrategyEvaluationUseCase.class);
    private final StrategyEvaluationRepository repository;
    private final QspClock clock;
    private final RuntimeRevisionSource revision;
    private final TransactionTemplate transactions;
    private final ApplicationEventPublisher events;
    private final StrategyEvaluationObservation observation;

    public SaveStrategyEvaluationUseCase(StrategyEvaluationRepository repository, QspClock clock,
            RuntimeRevisionSource revision, PlatformTransactionManager manager,
            ApplicationEventPublisher events) {
        this(repository, clock, revision, manager, events, new StrategyEvaluationObservation() {
            @Override public void evaluation(com.qsp.strategy.domain.context.ExecutionMode mode,
                    StrategyEvaluationStatus status) { }
            @Override public void decision(com.qsp.strategy.domain.context.ExecutionMode mode,
                    DecisionType type) { }
            @Override public void publication(String eventType, String outcome) { }
        });
    }

    public SaveStrategyEvaluationUseCase(StrategyEvaluationRepository repository, QspClock clock,
            RuntimeRevisionSource revision, PlatformTransactionManager manager,
            ApplicationEventPublisher events, StrategyEvaluationObservation observation) {
        this.repository = Objects.requireNonNull(repository);
        this.clock = Objects.requireNonNull(clock);
        this.revision = Objects.requireNonNull(revision);
        this.transactions = new TransactionTemplate(Objects.requireNonNull(manager));
        this.events = Objects.requireNonNull(events);
        this.observation = Objects.requireNonNull(observation);
    }

    /** Supplied-result compatibility entry; W08 must use process to defer Runtime until after claim. */
    public DurableStrategyEvaluation save(StrategyEvaluationKey key, UUID configSnapshotId,
            Optional<SignalEvaluationKey> signalSnapshotKey, StrategyEvaluationResult result,
            Instant startedAt) {
        Objects.requireNonNull(result);
        Objects.requireNonNull(startedAt);
        return processInternal(key, configSnapshotId, signalSnapshotKey,
                () -> new PreparedResult(result, () -> {}), null, startedAt,
                ignored -> true).evaluation();
    }

    public StrategyEvaluationProcessOutcome process(StrategyEvaluationKey key, UUID configSnapshotId,
            Optional<SignalEvaluationKey> signalSnapshotKey, Supplier<StrategyEvaluationResult> producer,
            UUID correlationId) {
        return processInternal(key, configSnapshotId, signalSnapshotKey,
                () -> new PreparedResult(producer.get(), () -> {}), correlationId, null,
                ignored -> true);
    }

    /** Reuse proof executes under the same advisory claim before exposing prior SELL facts. */
    public StrategyEvaluationProcessOutcome process(StrategyEvaluationKey key, UUID configSnapshotId,
            Optional<SignalEvaluationKey> signalSnapshotKey, Supplier<StrategyEvaluationResult> producer,
            UUID correlationId, Predicate<List<DurableStrategyDecision>> reuseProof) {
        return processInternal(key, configSnapshotId, signalSnapshotKey,
                () -> new PreparedResult(producer.get(), () -> {}), correlationId, null,
                Objects.requireNonNull(reuseProof));
    }

    /** B02 plans the exact Peak under locks, then writes it after pure Runtime succeeds. */
    public StrategyEvaluationProcessOutcome processPrepared(StrategyEvaluationKey key,
            UUID configSnapshotId, Optional<SignalEvaluationKey> signalSnapshotKey,
            Supplier<PreparedResult> producer, UUID correlationId,
            Predicate<List<DurableStrategyDecision>> reuseProof) {
        return processInternal(key, configSnapshotId, signalSnapshotKey, producer, correlationId,
                null, Objects.requireNonNull(reuseProof));
    }

    private StrategyEvaluationProcessOutcome processInternal(StrategyEvaluationKey key, UUID configSnapshotId,
            Optional<SignalEvaluationKey> signalSnapshotKey, Supplier<PreparedResult> producer,
            UUID correlationId, Instant suppliedStartedAt,
            Predicate<List<DurableStrategyDecision>> reuseProof) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(configSnapshotId);
        Objects.requireNonNull(signalSnapshotKey);
        Objects.requireNonNull(producer);
        signalSnapshotKey.ifPresent(signal -> {
            var scope = signal.scope();
            if (!scope.strategyVersionId().equals(key.strategyVersionId())
                    || !scope.symbol().equals(key.symbol()) || !scope.interval().equals(key.interval())
                    || scope.executionMode() != key.executionMode() || !scope.runScope().equals(key.runScope())
                    || !signal.asOfKlineOpenTime().equals(key.asOfKlineOpenTime()))
                throw new IllegalArgumentException("signal snapshot key does not match evaluation");
        });
        return transactions.execute(ignored -> {
            repository.lockKey(key);
            var existing = repository.findByKey(key);
            if (existing.isPresent()) {
                var fact = existing.orElseThrow();
                var kind = switch (fact.status()) {
                    case STARTED -> StrategyEvaluationProcessOutcome.Kind.IN_PROGRESS;
                    case FAILED -> StrategyEvaluationProcessOutcome.Kind.FAILED;
                    case COMPLETED, SKIPPED -> StrategyEvaluationProcessOutcome.Kind.REUSED;
                };
                var prior = repository.decisions(fact.evaluationId());
                if (kind == StrategyEvaluationProcessOutcome.Kind.REUSED && !reuseProof.test(prior))
                    return new StrategyEvaluationProcessOutcome(StrategyEvaluationProcessOutcome.Kind.CONFLICT,
                            fact, List.of());
                return new StrategyEvaluationProcessOutcome(kind, fact, prior);
            }
            Instant startedAt = suppliedStartedAt == null ? clock.now() : suppliedStartedAt;
            var started = new DurableStrategyEvaluation(UUID.randomUUID(), key, configSnapshotId,
                    revision.sourceRevision(), StrategyEvaluationStatus.STARTED, startedAt, null, startedAt,
                    null, null);
            repository.insertStarted(started);
            PreparedResult prepared;
            try {
                prepared = Objects.requireNonNull(producer.get(), "evaluation result");
            } catch (RuntimeException failure) {
                var code = failureCode(failure);
                repository.fail(started.evaluationId(), code, clock.now());
                LOG.error("Strategy evaluation failed evaluationId={} strategyVersionId={} correlationId={} "
                                + "failureCode={} exceptionClass={} stack={}", started.evaluationId(),
                        key.strategyVersionId(), correlationId, code, failure.getClass().getName(),
                        java.util.Arrays.toString(failure.getStackTrace()));
                var fact = repository.findById(started.evaluationId()).orElseThrow();
                publishEvaluation(fact, correlationId);
                afterCommit(() -> observation.evaluation(key.executionMode(), StrategyEvaluationStatus.FAILED));
                return new StrategyEvaluationProcessOutcome(StrategyEvaluationProcessOutcome.Kind.FAILED,
                        fact, List.of());
            }
            // A write/constraint failure here rolls back Signal, Peak, Evaluation and Decision
            // together. Pure calculation failures above retain M3's durable FAILED audit.
            prepared.afterCalculation().run();
            StrategyEvaluationResult result = prepared.result();
            var completedAt = clock.now();
            var status = result.decisions().getFirst().decisionType() == DecisionType.SKIP
                    ? StrategyEvaluationStatus.SKIPPED : StrategyEvaluationStatus.COMPLETED;
            if (status == StrategyEvaluationStatus.COMPLETED && signalSnapshotKey.isEmpty())
                throw new IllegalArgumentException("completed Runtime result requires persisted SignalSnapshot key");
            var decisions = result.decisions().stream().map(decision -> new DurableStrategyDecision(
                    UUID.randomUUID(), started.evaluationId(), decision.decisionType(), decision.targetPositionId(),
                    decision.primaryReasonCode(), decision.reasonCodes(), decision.evidence(), key.strategyVersionId(),
                    configSnapshotId, signalSnapshotKey, key.asOfKlineOpenTime(), key.executionMode(), completedAt))
                    .toList();
            repository.complete(started.evaluationId(), status, completedAt, decisions);
            var fact = repository.findById(started.evaluationId()).orElseThrow();
            publishEvaluation(fact, correlationId);
            afterCommit(() -> observation.evaluation(key.executionMode(), status));
            for (var decision : decisions) {
                afterCommit(() -> observation.decision(key.executionMode(), decision.decisionType()));
                if (decision.decisionType() == DecisionType.BUY || decision.decisionType() == DecisionType.SELL) {
                    publish(new StrategyDecisionCreatedEvent(UUID.randomUUID(), decision.decisionId(),
                            fact.evaluationId(), key.strategyVersionId(), decision.decisionType(),
                            decision.targetPositionId(), key.symbol(), key.interval(), key.asOfKlineOpenTime(),
                            key.executionMode(), clock.now(), correlationId));
                }
            }
            return new StrategyEvaluationProcessOutcome(StrategyEvaluationProcessOutcome.Kind.CREATED,
                    fact, decisions);
        });
    }

    private void publishEvaluation(DurableStrategyEvaluation fact, UUID correlationId) {
        var key = fact.key();
        publish(new StrategyEvaluatedEvent(UUID.randomUUID(), fact.evaluationId(),
                key.strategyVersionId(), key.symbol(), key.interval(), key.asOfKlineOpenTime(),
                key.executionMode(), fact.status(), fact.runtimeCodeRevision(), clock.now(), correlationId));
    }

    private void publish(Object event) {
        String type = event.getClass().getSimpleName();
        try {
            events.publishEvent(event);
            afterCommit(() -> observation.publication(type, "COMMITTED"));
        } catch (RuntimeException failure) {
            observation.publication(type, "REGISTRATION_FAILED");
            throw failure;
        }
    }

    private static void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { action.run(); }
        });
    }

    private static StrategyEvaluationFailureCode failureCode(RuntimeException failure) {
        if (failure instanceof StaleSignalEvaluationException) return StrategyEvaluationFailureCode.INPUT_NOT_READY;
        if (failure instanceof InvalidStrategyContextException) return StrategyEvaluationFailureCode.INVALID_CONTEXT;
        if (failure instanceof StrategyCalculationFailureException) return StrategyEvaluationFailureCode.CALCULATION_FAILED;
        if (failure instanceof InvalidStrategyResultException) return StrategyEvaluationFailureCode.DEFINITION_INVALID;
        return StrategyEvaluationFailureCode.UNEXPECTED_RUNTIME_FAILURE;
    }
}
