package com.qsp.strategy.internal.signal;

import static com.qsp.infrastructure.jooq.generated.tables.SignalSnapshot.SIGNAL_SNAPSHOT;
import static com.qsp.infrastructure.jooq.generated.tables.SignalState.SIGNAL_STATE;

import com.qsp.strategy.application.SignalSnapshotRepository;
import com.qsp.strategy.application.SignalStateStore;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.signal.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Objects;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.JSONB;
import tools.jackson.databind.json.JsonMapper;

/** PostgreSQL scope row serializes concurrent evaluations across processes. */
public final class JooqSignalRepository implements SignalStateStore, SignalSnapshotRepository {
    private static final JsonMapper JSON = new JsonMapper();
    private final DSLContext dsl;

    public JooqSignalRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    private static OffsetDateTime at(Instant instant) { return instant.atOffset(ZoneOffset.UTC); }

    private static Condition stateScope(SignalStateScope scope) {
        return SIGNAL_STATE.STRATEGY_VERSION_ID.eq(scope.strategyVersionId())
                .and(SIGNAL_STATE.SYMBOL.eq(scope.symbol()))
                .and(SIGNAL_STATE.INTERVAL.eq(scope.interval()))
                .and(SIGNAL_STATE.EXECUTION_MODE.eq(scope.executionMode().name()))
                .and(SIGNAL_STATE.RUN_SCOPE.eq(scope.runScope()));
    }

    private static Condition snapshotKey(SignalEvaluationKey key) {
        var scope = key.scope();
        return SIGNAL_SNAPSHOT.STRATEGY_VERSION_ID.eq(scope.strategyVersionId())
                .and(SIGNAL_SNAPSHOT.SYMBOL.eq(scope.symbol()))
                .and(SIGNAL_SNAPSHOT.INTERVAL.eq(scope.interval()))
                .and(SIGNAL_SNAPSHOT.EXECUTION_MODE.eq(scope.executionMode().name()))
                .and(SIGNAL_SNAPSHOT.RUN_SCOPE.eq(scope.runScope()))
                .and(SIGNAL_SNAPSHOT.AS_OF_KLINE_OPEN_TIME.eq(at(key.asOfKlineOpenTime())));
    }

    @Override public Optional<Current> load(SignalStateScope scope) {
        var row = dsl.selectFrom(SIGNAL_STATE).where(stateScope(scope)).fetchOne();
        return row == null || row.getCurrentState() == null ? Optional.empty()
                : Optional.of(new Current(row.getLastAsOfKlineOpenTime().toInstant(),
                        SignalState.valueOf(row.getCurrentState()), row.getVersion()));
    }

    @Override public Optional<Current> lock(SignalStateScope scope, Instant at) {
        dsl.insertInto(SIGNAL_STATE)
                .set(SIGNAL_STATE.STRATEGY_VERSION_ID, scope.strategyVersionId())
                .set(SIGNAL_STATE.SYMBOL, scope.symbol())
                .set(SIGNAL_STATE.INTERVAL, scope.interval())
                .set(SIGNAL_STATE.EXECUTION_MODE, scope.executionMode().name())
                .set(SIGNAL_STATE.RUN_SCOPE, scope.runScope())
                .set(SIGNAL_STATE.UPDATED_AT, at(at))
                .onConflict(SIGNAL_STATE.STRATEGY_VERSION_ID, SIGNAL_STATE.SYMBOL,
                        SIGNAL_STATE.INTERVAL, SIGNAL_STATE.EXECUTION_MODE, SIGNAL_STATE.RUN_SCOPE)
                .doNothing().execute();
        var row = dsl.selectFrom(SIGNAL_STATE).where(stateScope(scope)).forUpdate().fetchOne();
        if (row == null) throw new IllegalStateException("Signal scope disappeared");
        return row.getCurrentState() == null ? Optional.empty()
                : Optional.of(new Current(row.getLastAsOfKlineOpenTime().toInstant(),
                        SignalState.valueOf(row.getCurrentState()), row.getVersion()));
    }

    @Override public void advance(SignalStateScope scope, Instant asOf, SignalState state, Instant at) {
        int changed = dsl.update(SIGNAL_STATE)
                .set(SIGNAL_STATE.LAST_AS_OF_KLINE_OPEN_TIME, at(asOf))
                .set(SIGNAL_STATE.CURRENT_STATE, state.name())
                .set(SIGNAL_STATE.VERSION, SIGNAL_STATE.VERSION.plus(1L))
                .set(SIGNAL_STATE.UPDATED_AT, at(at))
                .where(stateScope(scope))
                .and(SIGNAL_STATE.LAST_AS_OF_KLINE_OPEN_TIME.isNull()
                        .or(SIGNAL_STATE.LAST_AS_OF_KLINE_OPEN_TIME.lt(at(asOf))))
                .execute();
        if (changed != 1) throw new IllegalStateException("Signal state lost monotonic advance");
    }

    @Override public Optional<Stored> find(SignalEvaluationKey key) {
        var row = dsl.selectFrom(SIGNAL_SNAPSHOT).where(snapshotKey(key)).fetchOne();
        if (row == null) return Optional.empty();
        SignalEvidence evidence = JSON.readValue(row.getEvidence().data(), SignalEvidence.class);
        SignalCalculationStatus status = SignalCalculationStatus.valueOf(row.getStatus());
        var snapshot = new SignalSnapshot(key.scope().strategyVersionId(), key.scope().symbol(),
                key.scope().interval(), key.asOfKlineOpenTime(), row.getDefinitionSchemaVersion(),
                status, optionalEnum(row.getCurrentState(), SignalState.class),
                Optional.ofNullable(row.getScore()).map(SignalScore::new), evidence.components(),
                evidence, optionalEnum(row.getPreviousState(), SignalState.class),
                optionalEnum(row.getSignalEdge(), SignalEdge.class), Optional.ofNullable(row.getDefinitionHash()),
                Optional.of(row.getCalculatedAt().toInstant()));
        return Optional.of(new Stored(snapshot, row.getRecovery()));
    }

    private static <T extends Enum<T>> Optional<T> optionalEnum(String value, Class<T> type) {
        return value == null ? Optional.empty() : Optional.of(Enum.valueOf(type, value));
    }

    @Override public void insert(SignalEvaluationKey key, SignalSnapshot snapshot, boolean recovery) {
        if (!key.scope().strategyVersionId().equals(snapshot.strategyVersionId())
                || !key.scope().symbol().equals(snapshot.symbol())
                || !key.scope().interval().equals(snapshot.interval())
                || !key.asOfKlineOpenTime().equals(snapshot.asOfKlineOpenTime()))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        String evidenceJson = JSON.writeValueAsString(snapshot.evidence());
        if (evidenceJson.getBytes(StandardCharsets.UTF_8).length > 65_536)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        dsl.insertInto(SIGNAL_SNAPSHOT)
                .set(SIGNAL_SNAPSHOT.STRATEGY_VERSION_ID, key.scope().strategyVersionId())
                .set(SIGNAL_SNAPSHOT.SYMBOL, key.scope().symbol())
                .set(SIGNAL_SNAPSHOT.INTERVAL, key.scope().interval())
                .set(SIGNAL_SNAPSHOT.EXECUTION_MODE, key.scope().executionMode().name())
                .set(SIGNAL_SNAPSHOT.RUN_SCOPE, key.scope().runScope())
                .set(SIGNAL_SNAPSHOT.AS_OF_KLINE_OPEN_TIME, at(key.asOfKlineOpenTime()))
                .set(SIGNAL_SNAPSHOT.STATUS, snapshot.status().name())
                .set(SIGNAL_SNAPSHOT.CURRENT_STATE, snapshot.signalState().map(Enum::name).orElse(null))
                .set(SIGNAL_SNAPSHOT.PREVIOUS_STATE, snapshot.previousSignalState().map(Enum::name).orElse(null))
                .set(SIGNAL_SNAPSHOT.SCORE, snapshot.signalScore().map(SignalScore::value).orElse(null))
                .set(SIGNAL_SNAPSHOT.SIGNAL_EDGE, snapshot.signalEdge().map(Enum::name).orElse(null))
                .set(SIGNAL_SNAPSHOT.DEFINITION_SCHEMA_VERSION, snapshot.definitionSchemaVersion())
                .set(SIGNAL_SNAPSHOT.DEFINITION_HASH, snapshot.definitionHash().orElse(null))
                .set(SIGNAL_SNAPSHOT.EVIDENCE, JSONB.jsonb(evidenceJson))
                .set(SIGNAL_SNAPSHOT.CALCULATED_AT, at(snapshot.calculatedAt().orElseThrow()))
                .set(SIGNAL_SNAPSHOT.RECOVERY, recovery)
                .execute();
    }
}
