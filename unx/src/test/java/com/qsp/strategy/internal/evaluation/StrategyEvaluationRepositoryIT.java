package com.qsp.strategy.internal.evaluation;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.DurableStrategyDecision;
import com.qsp.strategy.application.DurableStrategyEvaluation;
import com.qsp.strategy.application.SaveStrategyEvaluationUseCase;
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
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.exception.DataAccessException;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

class StrategyEvaluationRepositoryIT {
    private static final Instant TIME = Instant.parse("2026-10-05T00:00:00Z");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000011");
    private static final UUID SNAPSHOT = UUID.fromString("00000000-0000-0000-0000-000000000012");

    @Test void migratedPostgresPersistsImmutableAuditableFactSets() {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            var source = new DriverManagerDataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
            assertEquals(6, Flyway.configure().dataSource(source).locations("classpath:db/migration")
                    .load().migrate().migrationsExecuted);
            var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
            fixture(dsl);
            var repository = new JooqStrategyEvaluationRepository(dsl);
            var manager = new DataSourceTransactionManager(source);
            QspClock clock = () -> TIME.plusSeconds(1);
            var save = new SaveStrategyEvaluationUseCase(repository, clock, () -> "abc123", manager);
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
            assertThrows(DataAccessException.class, () -> save.save(live, SNAPSHOT, signal(live), decisions, TIME));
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
