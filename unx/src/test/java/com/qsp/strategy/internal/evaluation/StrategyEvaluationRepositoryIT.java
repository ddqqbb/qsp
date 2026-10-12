package com.qsp.strategy.internal.evaluation;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.DurableStrategyDecision;
import com.qsp.strategy.application.DurableStrategyEvaluation;
import com.qsp.strategy.application.SaveStrategyEvaluationUseCase;
import com.qsp.strategy.application.StrategyEvaluationProcessOutcome;
import com.qsp.strategy.api.StrategyDecisionCreatedEvent;
import com.qsp.strategy.api.StrategyEvaluatedEvent;
import com.qsp.strategy.api.StrategyDecisionFilter;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.CopyOnWriteArrayList;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.exception.DataAccessException;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.event.TransactionalEventListener;
import org.testcontainers.containers.PostgreSQLContainer;

class StrategyEvaluationRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant TIME = Instant.parse("2026-10-05T00:00:00Z");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000011");
    private static final UUID SNAPSHOT = UUID.fromString("00000000-0000-0000-0000-000000000012");

    @Configuration
    @EnableTransactionManagement
    static class Transactions { }

    public static final class CommittedEvents {
        final List<StrategyEvaluatedEvent> evaluations = new CopyOnWriteArrayList<>();
        final List<StrategyDecisionCreatedEvent> decisions = new CopyOnWriteArrayList<>();
        final JooqStrategyEvaluationRepository repository;
        CommittedEvents(JooqStrategyEvaluationRepository repository) { this.repository = repository; }
        @TransactionalEventListener public void evaluated(StrategyEvaluatedEvent event) {
            assertTrue(repository.findById(event.evaluationId()).isPresent());
            evaluations.add(event);
        }
        @TransactionalEventListener public void decided(StrategyDecisionCreatedEvent event) {
            assertTrue(repository.findDecision(event.decisionId()).isPresent());
            decisions.add(event);
        }
    }

    @Test void claimReuseFailureConcurrentCommitAndQueryUsePostgres() throws Exception {
        {
            var source = postgresDataSource();
            var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
            fixture(dsl);
            var repository = new JooqStrategyEvaluationRepository(dsl);
            var manager = new DataSourceTransactionManager(source);
            var listener = new CommittedEvents(repository);
            try (var context = new AnnotationConfigApplicationContext()) {
                context.register(Transactions.class);
                context.registerBean("transactionManager", DataSourceTransactionManager.class, () -> manager);
                context.registerBean(CommittedEvents.class, () -> listener);
                context.refresh();
                QspClock clock = () -> TIME.plusSeconds(1);
                var useCase = new SaveStrategyEvaluationUseCase(repository, clock, () -> "revision-1", manager,
                        context);
                var live = key(ExecutionMode.LIVE, null);
                insertSignal(dsl, live);
                var invocations = new AtomicInteger();
                var buy = new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.BUY, null,
                        ReasonCode.BUY_SIGNAL_EDGE, List.of(ReasonCode.BUY_SIGNAL_EDGE), DecisionEvidence.empty())));
                var correlation = UUID.randomUUID();
                var first = useCase.process(live, SNAPSHOT, signal(live), () -> {
                    invocations.incrementAndGet(); return buy;
                }, correlation);
                var reused = useCase.process(live, SNAPSHOT, signal(live), () -> {
                    invocations.incrementAndGet(); throw new AssertionError("duplicate producer ran");
                }, UUID.randomUUID());
                assertEquals(StrategyEvaluationProcessOutcome.Kind.CREATED, first.kind());
                assertEquals(StrategyEvaluationProcessOutcome.Kind.REUSED, reused.kind());
                assertEquals(first.evaluation(), reused.evaluation());
                assertEquals(first.decisions(), reused.decisions());
                assertEquals(1, invocations.get());
                assertEquals(1, listener.decisions.size());
                assertEquals(1, listener.evaluations.size());
                assertEquals(correlation, listener.decisions.getFirst().correlationId());
                assertEquals(TIME.plusSeconds(1), listener.decisions.getFirst().occurredAt());
                assertEquals(first.decisions().getFirst().decisionId(), listener.decisions.getFirst().decisionId());
                var delivered = listener.decisions.getFirst();
                new TransactionTemplate(manager).executeWithoutResult(status -> context.publishEvent(delivered));
                assertEquals(2, listener.decisions.size());
                assertEquals(delivered, listener.decisions.getLast());
                assertEquals(1, repository.decisions(first.evaluation().evaluationId()).size());
                listener.decisions.removeLast();

                var queries = new StrategyEvaluationQueryAdapter(repository);
                assertEquals(first.evaluation().evaluationId(),
                        queries.evaluation(first.evaluation().evaluationId()).orElseThrow().evaluationId());
                var audit = queries.decision(first.decisions().getFirst().decisionId()).orElseThrow();
                assertEquals("a".repeat(64), audit.evaluation().configHash());
                assertEquals("b".repeat(64), audit.evaluation().definitionHash());
                assertEquals("revision-1", audit.evaluation().runtimeCodeRevision());
                assertEquals(1, queries.decisions(new StrategyDecisionFilter(TIME, TIME.plusSeconds(2), 10, 0,
                        VERSION, "BTCUSDT", "15m", null, ExecutionMode.LIVE, DecisionType.BUY,
                        ReasonCode.BUY_SIGNAL_EDGE)).size());
                assertTrue(queries.decisions(new StrategyDecisionFilter(TIME, TIME.plusSeconds(2), 10, 0,
                        null, "ETHUSDT", null, null, null, null, null)).isEmpty());

                var paper = key(ExecutionMode.PAPER, null);
                insertSignal(dsl, paper);
                var soldPosition = UUID.randomUUID();
                var heldPosition = UUID.randomUUID();
                var sellAndHold = useCase.process(paper, SNAPSHOT, signal(paper), () ->
                        new StrategyEvaluationResult(List.of(
                                new StrategyDecision(DecisionType.SELL, soldPosition,
                                        ReasonCode.PROFIT_TARGET_REACHED, List.of(), DecisionEvidence.empty()),
                                new StrategyDecision(DecisionType.HOLD, heldPosition,
                                        ReasonCode.PROFIT_NOT_ELIGIBLE, List.of(), DecisionEvidence.empty()))), null);
                assertEquals(2, sellAndHold.decisions().size());
                assertEquals(2, listener.decisions.size());
                assertEquals(DecisionType.SELL, listener.decisions.getLast().decisionType());
                assertEquals(soldPosition, listener.decisions.getLast().targetPositionId());
                assertEquals(1, queries.decisions(new StrategyDecisionFilter(TIME, TIME.plusSeconds(2), 10, 0,
                        null, null, null, soldPosition, null, null, null)).size());
                var restarted = new SaveStrategyEvaluationUseCase(repository, clock,
                        () -> "revision-2", manager, context);
                var originalDurableFacts = repository.decisions(sellAndHold.evaluation().evaluationId());
                var equivalentSnapshot = restarted.process(paper, SNAPSHOT, signal(paper),
                        () -> { throw new AssertionError("same Edge produced again"); }, null,
                        prior -> prior.equals(originalDurableFacts));
                assertEquals(StrategyEvaluationProcessOutcome.Kind.REUSED, equivalentSnapshot.kind());
                assertEquals(Set.copyOf(sellAndHold.decisions()),
                        Set.copyOf(equivalentSnapshot.decisions()));
                var conflictingSnapshot = restarted.process(paper, SNAPSHOT, signal(paper),
                        () -> { throw new AssertionError("conflicting Edge produced again"); }, null,
                        prior -> false);
                assertEquals(StrategyEvaluationProcessOutcome.Kind.CONFLICT, conflictingSnapshot.kind());
                assertTrue(conflictingSnapshot.decisions().isEmpty());
                assertEquals(Set.copyOf(sellAndHold.decisions()),
                        Set.copyOf(repository.decisions(sellAndHold.evaluation().evaluationId())));
                assertEquals(2, listener.decisions.size(), "a conflicting proof cannot publish a second SELL");

                var noActionKey = key(ExecutionMode.BACKTEST, "no-action");
                insertSignal(dsl, noActionKey);
                var noActionResult = useCase.process(noActionKey, SNAPSHOT, signal(noActionKey),
                        StrategyEvaluationRepositoryIT::noAction, null);
                assertEquals(DecisionType.NO_ACTION, noActionResult.decisions().getFirst().decisionType());
                assertEquals(2, listener.decisions.size());

                var skipKey = key(ExecutionMode.BACKTEST, "skip");
                var skip = useCase.process(skipKey, SNAPSHOT, Optional.empty(),
                        () -> new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.SKIP, null,
                                ReasonCode.MARKET_DATA_NOT_READY, List.of(), DecisionEvidence.empty()))), null);
                assertEquals(StrategyEvaluationStatus.SKIPPED, skip.evaluation().status());
                assertEquals(StrategyEvaluationProcessOutcome.Kind.REUSED,
                        useCase.process(skipKey, SNAPSHOT, Optional.empty(),
                                () -> { throw new AssertionError("SKIP reran"); }, null).kind());
                assertEquals(2, listener.decisions.size());

                var failedKey = key(ExecutionMode.BACKTEST, "failed");
                var failed = useCase.process(failedKey, SNAPSHOT, Optional.empty(),
                        () -> { throw new IllegalStateException("secret detail"); }, null);
                assertEquals(StrategyEvaluationStatus.FAILED, failed.evaluation().status());
                assertEquals(com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode.UNEXPECTED_RUNTIME_FAILURE,
                        failed.evaluation().failureCode());
                assertTrue(failed.decisions().isEmpty());
                assertEquals(failed.evaluation(), useCase.process(failedKey, SNAPSHOT, Optional.empty(),
                        () -> { throw new AssertionError("FAILED reran"); }, null).evaluation());
                assertEquals(2, listener.decisions.size());

                var startedKey = key(ExecutionMode.BACKTEST, "started");
                new TransactionTemplate(manager).executeWithoutResult(status -> repository.insertStarted(
                        new DurableStrategyEvaluation(UUID.randomUUID(), startedKey, SNAPSHOT, "revision-1",
                                StrategyEvaluationStatus.STARTED, TIME, null, TIME, null, null)));
                assertEquals(StrategyEvaluationProcessOutcome.Kind.IN_PROGRESS,
                        useCase.process(startedKey, SNAPSHOT, Optional.empty(),
                                () -> { throw new AssertionError("STARTED reran"); }, null).kind());

                var rollbackKey = key(ExecutionMode.BACKTEST, "event-rollback");
                int publishedBefore = listener.evaluations.size();
                new TransactionTemplate(manager).executeWithoutResult(status -> {
                    useCase.process(rollbackKey, SNAPSHOT, Optional.empty(),
                            () -> new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.SKIP,
                                    null, ReasonCode.MARKET_DATA_NOT_READY, List.of(), DecisionEvidence.empty()))), null);
                    status.setRollbackOnly();
                });
                assertTrue(repository.findByKey(rollbackKey).isEmpty());
                assertEquals(publishedBefore, listener.evaluations.size());

                var invalidEvidenceKey = key(ExecutionMode.BACKTEST, "invalid-evidence");
                insertSignal(dsl, invalidEvidenceKey);
                var tooLarge = new java.util.TreeMap<String, String>();
                for (int i = 0; i < 16; i++) tooLarge.put("k" + i, "界".repeat(250));
                int decisionEventsBefore = listener.decisions.size();
                assertThrows(DecisionEvidenceJson.EvidenceTooLargeException.class,
                        () -> useCase.process(invalidEvidenceKey, SNAPSHOT, signal(invalidEvidenceKey),
                                () -> new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.BUY,
                                        null, ReasonCode.BUY_SIGNAL_EDGE, List.of(),
                                        new DecisionEvidence(tooLarge, Map.of(), Map.of())))), null));
                assertTrue(repository.findByKey(invalidEvidenceKey).isEmpty());
                assertEquals(publishedBefore, listener.evaluations.size());
                assertEquals(decisionEventsBefore, listener.decisions.size());

                var concurrentKey = key(ExecutionMode.BACKTEST, "concurrent");
                insertSignal(dsl, concurrentKey);
                var gate = new CountDownLatch(1);
                var produced = new AtomicInteger();
                try (var executor = Executors.newFixedThreadPool(2)) {
                    var a = executor.submit(() -> { gate.await(); return useCase.process(concurrentKey, SNAPSHOT,
                            signal(concurrentKey), () -> { produced.incrementAndGet(); return buy; }, null); });
                    var b = executor.submit(() -> { gate.await(); return useCase.process(concurrentKey, SNAPSHOT,
                            signal(concurrentKey), () -> { produced.incrementAndGet(); return buy; }, null); });
                    gate.countDown();
                    var ra = a.get(20, TimeUnit.SECONDS);
                    var rb = b.get(20, TimeUnit.SECONDS);
                    assertEquals(ra.evaluation(), rb.evaluation());
                    assertEquals(ra.decisions(), rb.decisions());
                    assertEquals(1, produced.get());
                    assertEquals(1, ra.decisions().size());
                    assertEquals(3, listener.decisions.size());
                }
            }
        }
    }

    @Test void migratedPostgresPersistsImmutableAuditableFactSets() {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            var source = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
            assertEquals(22, Flyway.configure().dataSource(source).locations("classpath:db/migration")
                    .load().migrate().migrationsExecuted);
            var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
            fixture(dsl);
            var repository = new JooqStrategyEvaluationRepository(dsl);
            var manager = new DataSourceTransactionManager(source);
            QspClock clock = () -> TIME.plusSeconds(1);
            var save = new SaveStrategyEvaluationUseCase(repository, clock, () -> "abc123", manager,
                    event -> { });
            var live = key(ExecutionMode.LIVE, null);
            insertSignal(dsl, live);
            var positionA = UUID.randomUUID();
            var positionB = UUID.randomUUID();
            var positionC = UUID.randomUUID();
            var evidence = new DecisionEvidence(Map.of("signal.edge", "SELL_CANDIDATE"),
                    Map.of("profit.rate", new BigDecimal("0.010000000000000000")), Map.of());
            var decisions = new StrategyEvaluationResult(List.of(
                    new StrategyDecision(DecisionType.SELL, positionA, ReasonCode.PROFIT_TARGET_REACHED,
                            List.of(ReasonCode.SELL_SIGNAL_EDGE), evidence),
                    new StrategyDecision(DecisionType.HOLD, positionB, ReasonCode.PROFIT_NOT_ELIGIBLE,
                            List.of(), evidence),
                    new StrategyDecision(DecisionType.HOLD, positionC, ReasonCode.PROFIT_NOT_ELIGIBLE,
                            List.of(), evidence)));
            var saved = save.save(live, SNAPSHOT, signal(live), decisions, TIME);
            assertEquals(saved, repository.findById(saved.evaluationId()).orElseThrow());
            assertEquals(saved, repository.findByKey(live).orElseThrow());
            assertEquals("abc123", saved.runtimeCodeRevision());
            assertEquals("a".repeat(64), saved.configHash());
            assertEquals("b".repeat(64), saved.definitionHash());
            assertEquals(TIME, saved.key().asOfKlineOpenTime());
            var stored = repository.decisions(saved.evaluationId());
            assertEquals(3, stored.size());
            assertEquals(2, stored.stream().filter(d -> d.decisionType() == DecisionType.HOLD).count());
            for (var decision : stored) {
                assertEquals(decision, repository.findDecision(decision.decisionId()).orElseThrow());
                assertEquals(saved.evaluationId(), decision.evaluationId());
                assertEquals(VERSION, decision.strategyVersionId());
                assertEquals(SNAPSHOT, decision.configSnapshotId());
                assertEquals(TIME, decision.asOfKlineOpenTime());
                assertEquals("0.010000000000000000", decision.evidence().decimalFacts()
                        .get("profit.rate").toPlainString());
            }
            assertEquals(saved, save.save(live, SNAPSHOT, signal(live), decisions, TIME));
            assertEquals(1, dsl.fetchCount(DSL.table("strategy_evaluation")));
            assertThrows(DataAccessException.class, () -> dsl.update(DSL.table("strategy_decision"))
                    .set(DSL.field("decision_type"), "BUY").execute());
            assertThrows(DataAccessException.class, () -> dsl.deleteFrom(DSL.table("strategy_evaluation")).execute());
            assertThrows(DataAccessException.class, () -> dsl.execute("""
                    INSERT INTO strategy_decision (id, evaluation_id, decision_type, target_position_id,
                        primary_reason_code, reason_codes_json, evidence_json, evidence_schema_version,
                        strategy_version_id, config_snapshot_id, as_of_kline_open_time, execution_mode, created_at)
                    SELECT ?, evaluation_id, decision_type, target_position_id, primary_reason_code,
                        reason_codes_json, evidence_json, evidence_schema_version, strategy_version_id,
                        config_snapshot_id, as_of_kline_open_time, execution_mode, created_at
                    FROM strategy_decision WHERE id = ?
                    """, UUID.randomUUID(), stored.getFirst().decisionId()));
            assertThrows(DataAccessException.class, () -> dsl.execute("""
                    INSERT INTO strategy_decision (id, evaluation_id, decision_type, target_position_id,
                        primary_reason_code, reason_codes_json, evidence_json, evidence_schema_version,
                        strategy_version_id, config_snapshot_id, as_of_kline_open_time, execution_mode, created_at)
                    SELECT ?, evaluation_id, 'SELL', NULL, primary_reason_code,
                        reason_codes_json, evidence_json, evidence_schema_version, strategy_version_id,
                        config_snapshot_id, as_of_kline_open_time, execution_mode, created_at
                    FROM strategy_decision WHERE id = ?
                    """, UUID.randomUUID(), stored.getFirst().decisionId()));

            for (var mode : new ExecutionMode[] { ExecutionMode.PAPER, ExecutionMode.BACKTEST,
                    ExecutionMode.SHADOW, ExecutionMode.EXPERIMENT }) {
                var first = key(mode, mode == ExecutionMode.PAPER ? null : "run-a");
                insertSignal(dsl, first);
                var signal = signal(first);
                var savedMode = save.save(first, SNAPSHOT, signal, noAction(), TIME);
                if (mode == ExecutionMode.PAPER) {
                    assertEquals(signal, repository.decisions(savedMode.evaluationId()).getFirst().signalSnapshotKey());
                    var globalDecision = repository.decisions(savedMode.evaluationId()).getFirst();
                    assertThrows(DataAccessException.class, () -> dsl.execute("""
                            INSERT INTO strategy_decision (id, evaluation_id, decision_type, target_position_id,
                                primary_reason_code, reason_codes_json, evidence_json, evidence_schema_version,
                                strategy_version_id, config_snapshot_id, as_of_kline_open_time,
                                execution_mode, created_at)
                            SELECT ?, evaluation_id, decision_type, target_position_id, primary_reason_code,
                                reason_codes_json, evidence_json, evidence_schema_version, strategy_version_id,
                                config_snapshot_id, as_of_kline_open_time, execution_mode, created_at
                            FROM strategy_decision WHERE id = ?
                            """, UUID.randomUUID(), globalDecision.decisionId()));
                }
                if (mode != ExecutionMode.PAPER) {
                    var second = key(mode, "run-b");
                    insertSignal(dsl, second);
                    save.save(second, SNAPSHOT, signal(second), noAction(), TIME);
                    assertNotEquals(repository.findByKey(first), repository.findByKey(second));
                }
            }
            assertEquals(8, dsl.fetchCount(DSL.table("strategy_evaluation")));

            var hugeText = new java.util.TreeMap<String, String>();
            for (int i = 0; i < 16; i++) hugeText.put("k" + i, "界".repeat(250));
            var oversizeKey = key(ExecutionMode.BACKTEST, "oversize");
            insertSignal(dsl, oversizeKey);
            var oversize = new StrategyEvaluationResult(List.of(new StrategyDecision(
                    DecisionType.NO_ACTION, null, ReasonCode.NO_SIGNAL_EDGE, List.of(),
                    new DecisionEvidence(hugeText, Map.of(), Map.of()))));
            assertThrows(DecisionEvidenceJson.EvidenceTooLargeException.class,
                    () -> save.save(oversizeKey, SNAPSHOT, signal(oversizeKey), oversize, TIME));
            assertTrue(repository.findByKey(oversizeKey).isEmpty());

            var rollbackKey = key(ExecutionMode.BACKTEST, "rollback");
            var rollbackEvaluation = new DurableStrategyEvaluation(UUID.randomUUID(), rollbackKey, SNAPSHOT,
                    "UNKNOWN", StrategyEvaluationStatus.COMPLETED, TIME, TIME.plusSeconds(1),
                    TIME.plusSeconds(1), null, null);
            var sameDecisionId = UUID.randomUUID();
            var first = new DurableStrategyDecision(sameDecisionId, rollbackEvaluation.evaluationId(),
                    DecisionType.BUY, null, ReasonCode.BUY_SIGNAL_EDGE, List.of(ReasonCode.BUY_SIGNAL_EDGE),
                    DecisionEvidence.empty(), VERSION, SNAPSHOT, Optional.empty(), TIME,
                    ExecutionMode.BACKTEST, TIME.plusSeconds(1));
            var second = new DurableStrategyDecision(sameDecisionId, rollbackEvaluation.evaluationId(),
                    DecisionType.HOLD, positionA, ReasonCode.PROFIT_NOT_ELIGIBLE,
                    List.of(ReasonCode.PROFIT_NOT_ELIGIBLE), DecisionEvidence.empty(), VERSION,
                    SNAPSHOT, Optional.empty(), TIME, ExecutionMode.BACKTEST, TIME.plusSeconds(1));
            var transaction = new TransactionTemplate(manager);
            assertThrows(DataAccessException.class, () -> transaction.executeWithoutResult(
                    ignored -> repository.insert(rollbackEvaluation, List.of(first, second))));
            assertTrue(repository.findByKey(rollbackKey).isEmpty());
        }
    }

    private static StrategyEvaluationKey key(ExecutionMode mode, String run) {
        return StrategyEvaluationKey.of(VERSION, "BTCUSDT", "15m", TIME, mode, run);
    }

    private static StrategyEvaluationResult noAction() {
        return new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.NO_ACTION, null,
                ReasonCode.NO_SIGNAL_EDGE, List.of(), DecisionEvidence.empty())));
    }

    private static Optional<SignalEvaluationKey> signal(StrategyEvaluationKey key) {
        return Optional.of(new SignalEvaluationKey(new SignalStateScope(key.strategyVersionId(),
                key.symbol(), key.interval(), key.executionMode(), key.runScope()), key.asOfKlineOpenTime()));
    }

    private static void insertSignal(org.jooq.DSLContext dsl, StrategyEvaluationKey key) {
        var at = OffsetDateTime.parse("2026-10-05T00:00:00Z");
        dsl.execute("""
                INSERT INTO signal_state (strategy_version_id, symbol, interval, execution_mode,
                    run_scope, updated_at) VALUES (?, ?, ?, ?, ?, ?::timestamptz)
                """, VERSION, key.symbol(), key.interval(), key.executionMode().name(), key.runScope(), at);
        dsl.execute("""
                INSERT INTO signal_snapshot (strategy_version_id, symbol, interval, execution_mode,
                    run_scope, as_of_kline_open_time, status, current_state, score, signal_edge,
                    definition_schema_version, evidence, calculated_at, recovery)
                VALUES (?, ?, ?, ?, ?, ?::timestamptz,
                    'READY', 'NEUTRAL', 0, 'NONE', 'v1', '{}'::jsonb, ?::timestamptz, false)
                """, VERSION, key.symbol(), key.interval(), key.executionMode().name(),
                key.runScope(), at, at);
    }

    private static void fixture(org.jooq.DSLContext dsl) {
        var at = OffsetDateTime.parse("2026-10-05T00:00:00Z");
        dsl.execute("""
                INSERT INTO market_kline (id, symbol, interval, open_time, close_time, open_price,
                    high_price, low_price, close_price, base_volume, quote_volume, trade_count,
                    taker_buy_base_volume, taker_buy_quote_volume, state, source,
                    first_received_at, last_received_at, closed_at, created_at, updated_at)
                VALUES (?, 'BTCUSDT', '15m', ?::timestamptz, ?::timestamptz, 1, 1, 1, 1, 0, 0, 0, 0, 0,
                    'CLOSED', 'TEST', ?::timestamptz, ?::timestamptz, ?::timestamptz,
                    ?::timestamptz, ?::timestamptz)
                """, UUID.randomUUID(), at, at.plusMinutes(15), at, at, at, at, at);
        var strategyId = UUID.randomUUID();
        dsl.execute("INSERT INTO strategy (id, name, description, status, created_at, updated_at) "
                + "VALUES (?, 'fixture', '', 'ACTIVE', ?::timestamptz, ?::timestamptz)", strategyId, at, at);
        dsl.execute("""
                INSERT INTO strategy_version (id, strategy_id, version_number, status, definition_json,
                    draft_snapshot_id, creator_type, creator_id, created_at)
                VALUES (?, ?, 1, 'DRAFT', '{}'::jsonb, ?, 'HUMAN', 'fixture', ?::timestamptz)
                """, VERSION, strategyId, SNAPSHOT, at);
        dsl.execute("""
                INSERT INTO strategy_config_snapshot (id, strategy_version_id, schema_version, config_json,
                    config_hash, created_at, creator_type, creator_id)
                VALUES (?, ?, 'v1', '{}'::jsonb, ?, ?::timestamptz, 'HUMAN', 'fixture')
                """, SNAPSHOT, VERSION, "a".repeat(64), at);
        dsl.execute("""
                UPDATE strategy_version SET status = 'CANDIDATE', definition_hash = ?,
                    config_snapshot_id = ?, frozen_at = ?::timestamptz WHERE id = ?
                """, "b".repeat(64), SNAPSHOT, at, VERSION);
    }
}
