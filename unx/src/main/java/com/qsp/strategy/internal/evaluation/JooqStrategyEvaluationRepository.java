package com.qsp.strategy.internal.evaluation;

import com.qsp.strategy.application.DurableStrategyDecision;
import com.qsp.strategy.application.DurableStrategyEvaluation;
import com.qsp.strategy.application.StrategyEvaluationRepository;
import com.qsp.strategy.api.StrategyDecisionFilter;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.decision.StrategyEvaluationKey;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import com.qsp.strategy.domain.decision.StrategyEvaluationFailureCode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;
import tools.jackson.databind.json.JsonMapper;

/** PostgreSQL audit adapter. No generated jOOQ type escapes the internal package. */
public final class JooqStrategyEvaluationRepository implements StrategyEvaluationRepository {
    private static final JsonMapper JSON = new JsonMapper();
    private static final String EVALUATION_SELECT = """
            SELECT e.*, c.config_hash, v.definition_hash
              FROM strategy_evaluation e
              JOIN strategy_config_snapshot c ON c.id = e.config_snapshot_id
              JOIN strategy_version v ON v.id = e.strategy_version_id
            """;
    private final DSLContext dsl;

    public JooqStrategyEvaluationRepository(DSLContext dsl) {
        this.dsl = Objects.requireNonNull(dsl);
    }

    @Override public void lockKey(StrategyEvaluationKey key) {
        // A hash collision only serializes unrelated keys; the six-column unique constraint stays authoritative.
        String identity = key.strategyVersionId() + "|" + key.symbol() + "|" + key.interval() + "|"
                + key.asOfKlineOpenTime() + "|" + key.executionMode() + "|" + key.runScope();
        dsl.fetch("SELECT pg_advisory_xact_lock(hashtextextended(?::text, 0))", identity);
    }

    @Override public void insertStarted(DurableStrategyEvaluation evaluation) {
        if (evaluation.status() != StrategyEvaluationStatus.STARTED)
            throw new IllegalArgumentException("STARTED required");
        var key = evaluation.key();
        dsl.execute("""
                INSERT INTO strategy_evaluation
                (id, strategy_version_id, config_snapshot_id, symbol, interval, as_of_kline_open_time,
                 execution_mode, run_scope, runtime_code_revision, status, started_at, created_at)
                VALUES (?, ?, ?, ?, ?, ?::timestamptz, ?, ?, ?, 'STARTED', ?::timestamptz, ?::timestamptz)
                """, evaluation.evaluationId(), key.strategyVersionId(), evaluation.configSnapshotId(),
                key.symbol(), key.interval(), at(key.asOfKlineOpenTime()), key.executionMode().name(),
                key.runScope(), evaluation.runtimeCodeRevision(), at(evaluation.startedAt()), at(evaluation.createdAt()));
    }

    @Override public void complete(UUID id, StrategyEvaluationStatus status, Instant completedAt,
            List<DurableStrategyDecision> decisions) {
        var started = findById(id).orElseThrow();
        if (started.status() != StrategyEvaluationStatus.STARTED)
            throw new IllegalStateException("evaluation already final");
        var completed = new DurableStrategyEvaluation(id, started.key(), started.configSnapshotId(),
                started.runtimeCodeRevision(), status, started.startedAt(), completedAt, started.createdAt(),
                started.configHash(), started.definitionHash());
        var evidence = validate(completed, decisions);
        insertDecisionRows(decisions, evidence);
        if (dsl.execute("UPDATE strategy_evaluation SET status = ?, completed_at = ?::timestamptz "
                + "WHERE id = ? AND status = 'STARTED'", status.name(), at(completedAt), id) != 1)
            throw new IllegalStateException("evaluation finalization lost");
    }

    @Override public void fail(UUID id, StrategyEvaluationFailureCode code, Instant completedAt) {
        if (dsl.execute("UPDATE strategy_evaluation SET status = 'FAILED', failure_code = ?, "
                + "completed_at = ?::timestamptz WHERE id = ? AND status = 'STARTED'",
                code.name(), at(completedAt), id) != 1)
            throw new IllegalStateException("evaluation failure finalization lost");
    }

    @Override public void insert(DurableStrategyEvaluation evaluation, List<DurableStrategyDecision> decisions) {
        Objects.requireNonNull(evaluation);
        var evidence = validate(evaluation, decisions);
        var key = evaluation.key();
        dsl.execute("""
                INSERT INTO strategy_evaluation
                (id, strategy_version_id, config_snapshot_id, symbol, interval, as_of_kline_open_time,
                 execution_mode, run_scope, runtime_code_revision, status, started_at, completed_at, created_at)
                VALUES (?, ?, ?, ?, ?, ?::timestamptz, ?, ?, ?, ?, ?::timestamptz,
                        ?::timestamptz, ?::timestamptz)
                """, evaluation.evaluationId(), key.strategyVersionId(), evaluation.configSnapshotId(),
                key.symbol(), key.interval(), at(key.asOfKlineOpenTime()), key.executionMode().name(),
                key.runScope(), evaluation.runtimeCodeRevision(), evaluation.status().name(),
                at(evaluation.startedAt()), at(evaluation.completedAt()), at(evaluation.createdAt()));
        insertDecisionRows(decisions, evidence);
    }

    private static List<String> validate(DurableStrategyEvaluation evaluation, List<DurableStrategyDecision> decisions) {
        decisions = List.copyOf(decisions);
        if (evaluation.status() != StrategyEvaluationStatus.COMPLETED
                && evaluation.status() != StrategyEvaluationStatus.SKIPPED)
            throw new IllegalArgumentException("complete fact set required");
        if (decisions.isEmpty()) throw new IllegalArgumentException("decisions required");
        var checked = new StrategyEvaluationResult(decisions.stream().map(d -> new StrategyDecision(
                d.decisionType(), d.targetPositionId(), d.primaryReasonCode(), d.reasonCodes(), d.evidence()))
                .toList());
        if ((checked.decisions().getFirst().decisionType() == DecisionType.SKIP)
                != (evaluation.status() == StrategyEvaluationStatus.SKIPPED))
            throw new IllegalArgumentException("Decision/Evaluation status mismatch");
        for (var decision : decisions) {
            if (!decision.evaluationId().equals(evaluation.evaluationId())
                    || !decision.strategyVersionId().equals(evaluation.key().strategyVersionId())
                    || !decision.configSnapshotId().equals(evaluation.configSnapshotId())
                    || !decision.asOfKlineOpenTime().equals(evaluation.key().asOfKlineOpenTime())
                    || decision.executionMode() != evaluation.key().executionMode())
                throw new IllegalArgumentException("Decision/Evaluation provenance mismatch");
        }
        // Encode everything before the first insert. No oversize payload can leave a partial set.
        return decisions.stream().map(d -> DecisionEvidenceJson.encode(d.evidence())).toList();
    }

    private void insertDecisionRows(List<DurableStrategyDecision> decisions, List<String> evidence) {
        for (int i = 0; i < decisions.size(); i++) {
            var decision = decisions.get(i);
            var signal = decision.signalSnapshotKey().orElse(null);
            var scope = signal == null ? null : signal.scope();
            String reasons = JSON.writeValueAsString(decision.reasonCodes().stream().map(Enum::name).toList());
            dsl.execute("""
                    INSERT INTO strategy_decision
                    (id, evaluation_id, decision_type, target_position_id, primary_reason_code,
                     reason_codes_json, evidence_json, evidence_schema_version,
                     strategy_version_id, config_snapshot_id, signal_strategy_version_id, signal_symbol,
                     signal_interval, signal_execution_mode, signal_run_scope, signal_as_of_kline_open_time,
                     as_of_kline_open_time, execution_mode, created_at)
                    VALUES (?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?, ?, ?, ?, ?, ?, ?, ?,
                            ?::timestamptz, ?::timestamptz, ?, ?::timestamptz)
                    """, decision.decisionId(), decision.evaluationId(), decision.decisionType().name(),
                    decision.targetPositionId(), decision.primaryReasonCode().name(), reasons, evidence.get(i),
                    DecisionEvidenceJson.SCHEMA_VERSION, decision.strategyVersionId(), decision.configSnapshotId(),
                    scope == null ? null : scope.strategyVersionId(), scope == null ? null : scope.symbol(),
                    scope == null ? null : scope.interval(), scope == null ? null : scope.executionMode().name(),
                    scope == null ? null : scope.runScope(), signal == null ? null : at(signal.asOfKlineOpenTime()),
                    at(decision.asOfKlineOpenTime()), decision.executionMode().name(), at(decision.createdAt()));
        }
    }

    @Override public Optional<DurableStrategyEvaluation> findById(UUID id) {
        return Optional.ofNullable(dsl.fetchOne(EVALUATION_SELECT + " WHERE e.id = ?", id))
                .map(JooqStrategyEvaluationRepository::evaluation);
    }

    @Override public Optional<DurableStrategyEvaluation> findByKey(StrategyEvaluationKey key) {
        return Optional.ofNullable(dsl.fetchOne(EVALUATION_SELECT + """
                 WHERE e.strategy_version_id = ? AND e.symbol = ? AND e.interval = ?
                   AND e.as_of_kline_open_time = ?::timestamptz AND e.execution_mode = ? AND e.run_scope = ?
                """, key.strategyVersionId(), key.symbol(), key.interval(), at(key.asOfKlineOpenTime()),
                key.executionMode().name(), key.runScope())).map(JooqStrategyEvaluationRepository::evaluation);
    }

    @Override public Optional<DurableStrategyDecision> findDecision(UUID id) {
        return Optional.ofNullable(dsl.fetchOne("SELECT * FROM strategy_decision WHERE id = ?", id))
                .map(JooqStrategyEvaluationRepository::decision);
    }

    @Override public List<DurableStrategyDecision> decisions(UUID evaluationId) {
        return dsl.fetch("SELECT * FROM strategy_decision WHERE evaluation_id = ? ORDER BY decision_type, target_position_id",
                evaluationId).map(JooqStrategyEvaluationRepository::decision);
    }

    @Override public List<DurableStrategyDecision> search(StrategyDecisionFilter filter) {
        Objects.requireNonNull(filter);
        var sql = new StringBuilder("SELECT d.* FROM strategy_decision d JOIN strategy_evaluation e "
                + "ON e.id = d.evaluation_id WHERE d.created_at >= ?::timestamptz "
                + "AND d.created_at < ?::timestamptz");
        var args = new ArrayList<Object>();
        args.add(at(filter.fromInclusive()));
        args.add(at(filter.toExclusive()));
        append(sql, args, "d.strategy_version_id", filter.strategyVersionId());
        append(sql, args, "e.symbol", filter.symbol());
        append(sql, args, "e.interval", filter.interval());
        append(sql, args, "d.target_position_id", filter.targetPositionId());
        append(sql, args, "d.execution_mode", filter.executionMode() == null ? null : filter.executionMode().name());
        append(sql, args, "d.decision_type", filter.decisionType() == null ? null : filter.decisionType().name());
        append(sql, args, "d.primary_reason_code", filter.reasonCode() == null ? null : filter.reasonCode().name());
        sql.append(" ORDER BY d.created_at, d.id LIMIT ? OFFSET ?");
        args.add(filter.limit());
        args.add(filter.offset());
        return dsl.fetch(sql.toString(), args.toArray()).map(JooqStrategyEvaluationRepository::decision);
    }

    private static void append(StringBuilder sql, List<Object> args, String column, Object value) {
        if (value != null) {
            sql.append(" AND ").append(column).append(" = ?");
            args.add(value);
        }
    }

    private static DurableStrategyEvaluation evaluation(Record row) {
        var key = new StrategyEvaluationKey(row.get("strategy_version_id", UUID.class),
                row.get("symbol", String.class), row.get("interval", String.class),
                instant(row, "as_of_kline_open_time"), ExecutionMode.valueOf(row.get("execution_mode", String.class)),
                row.get("run_scope", String.class));
        OffsetDateTime completed = row.get("completed_at", OffsetDateTime.class);
        return new DurableStrategyEvaluation(row.get("id", UUID.class), key,
                row.get("config_snapshot_id", UUID.class), row.get("runtime_code_revision", String.class),
                StrategyEvaluationStatus.valueOf(row.get("status", String.class)), instant(row, "started_at"),
                completed == null ? null : completed.toInstant(), instant(row, "created_at"),
                row.get("config_hash", String.class), row.get("definition_hash", String.class),
                row.get("failure_code", String.class) == null ? null
                        : StrategyEvaluationFailureCode.valueOf(row.get("failure_code", String.class)));
    }

    private static DurableStrategyDecision decision(Record row) {
        String[] names = JSON.readValue(row.get("reason_codes_json", org.jooq.JSONB.class).data(), String[].class);
        var reasons = Arrays.stream(names).map(ReasonCode::valueOf).toList();
        UUID signalVersion = row.get("signal_strategy_version_id", UUID.class);
        Optional<SignalEvaluationKey> signal = signalVersion == null ? Optional.empty() : Optional.of(
                new SignalEvaluationKey(new SignalStateScope(signalVersion, row.get("signal_symbol", String.class),
                        row.get("signal_interval", String.class),
                        ExecutionMode.valueOf(row.get("signal_execution_mode", String.class)),
                        row.get("signal_run_scope", String.class)), instant(row, "signal_as_of_kline_open_time")));
        String schema = row.get("evidence_schema_version", String.class);
        if (!DecisionEvidenceJson.SCHEMA_VERSION.equals(schema))
            throw new IllegalArgumentException("unsupported evidence schema version");
        return new DurableStrategyDecision(row.get("id", UUID.class), row.get("evaluation_id", UUID.class),
                DecisionType.valueOf(row.get("decision_type", String.class)), row.get("target_position_id", UUID.class),
                ReasonCode.valueOf(row.get("primary_reason_code", String.class)), reasons,
                DecisionEvidenceJson.decode(row.get("evidence_json", org.jooq.JSONB.class).data()),
                row.get("strategy_version_id", UUID.class), row.get("config_snapshot_id", UUID.class),
                signal, instant(row, "as_of_kline_open_time"),
                ExecutionMode.valueOf(row.get("execution_mode", String.class)), instant(row, "created_at"));
    }

    private static OffsetDateTime at(Instant time) { return time.atOffset(ZoneOffset.UTC); }
    private static Instant instant(Record row, String name) { return row.get(name, OffsetDateTime.class).toInstant(); }
}
