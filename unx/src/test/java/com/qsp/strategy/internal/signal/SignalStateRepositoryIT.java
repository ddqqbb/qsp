package com.qsp.strategy.internal.signal;

import static org.junit.jupiter.api.Assertions.*;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.application.*;
import com.qsp.market.api.*;
import com.qsp.strategy.domain.indicator.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

class SignalStateRepositoryIT {
    private static final PostgreSQLContainer<?> DB = new PostgreSQLContainer<>("postgres:18.6");
    private static final Instant T = Instant.parse("2026-10-05T00:00:00Z");
    private static JooqSignalRepository repo;
    private static TransactionTemplate tx;
    private static final SignalStateScope SCOPE = SignalStateScope.of(
            UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m", ExecutionMode.LIVE, null);

    @BeforeAll static void start() {
        DB.start();
        var source = new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
        assertEquals(4, Flyway.configure().dataSource(source).locations("classpath:db/migration")
                .load().migrate().migrationsExecuted);
        repo = new JooqSignalRepository(DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        tx = new TransactionTemplate(new DataSourceTransactionManager(source));
    }

    @AfterAll static void stop() { DB.stop(); }

    @BeforeEach void clear() {
        var dsl = repoDsl();
        dsl.deleteFrom(com.qsp.infrastructure.jooq.generated.tables.SignalSnapshot.SIGNAL_SNAPSHOT).execute();
        dsl.deleteFrom(com.qsp.infrastructure.jooq.generated.tables.SignalState.SIGNAL_STATE).execute();
    }

    @Test void durableStateAndSnapshotRoundTrip() {
        var key = new SignalEvaluationKey(SCOPE, T);
        var score = new SignalScore(new BigDecimal("0.7"));
        var component = ComponentScore.ready(new ComponentKey("trend"), "fixed", score, BigDecimal.ONE, List.of());
        var evidence = new SignalEvidence(Optional.of(score), new BigDecimal("0.6"),
                new BigDecimal("-0.6"), List.of(component), List.of(), Optional.empty());
        var snapshot = new SignalSnapshot(SCOPE.strategyVersionId(), SCOPE.symbol(), SCOPE.interval(), T,
                "v1", SignalCalculationStatus.READY, Optional.of(SignalState.GREEN), Optional.of(score),
                List.of(component), evidence, Optional.empty(), Optional.of(SignalEdge.NONE),
                Optional.empty(), Optional.of(T));
        tx.executeWithoutResult(status -> {
            assertTrue(repo.lock(SCOPE, T).isEmpty());
            repo.insert(key, snapshot, false);
            repo.advance(SCOPE, T, SignalState.GREEN, T);
        });
        assertEquals(SignalState.GREEN, new JooqSignalRepository(repoDsl()).load(SCOPE).orElseThrow().state());
        assertEquals(snapshot, repo.find(key).orElseThrow().snapshot());
    }

    @Test void firstDuplicateAdvanceStaleAndConflict() {
        var state = new AtomicReference<>(SignalState.GREEN);
        var useCase = useCase(state);
        var first = run(useCase, T, SignalEvaluationUseCase.Mode.FRESH);
        assertEquals(SignalAdvanceResult.Outcome.FIRST_ACCEPTED, first.outcome());
        assertEquals(SignalEdge.NONE, first.snapshot().signalEdge().orElseThrow());
        assertFalse(first.freshEdge());
        assertEquals(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF,
                run(useCase, T, SignalEvaluationUseCase.Mode.FRESH).outcome());
        state.set(SignalState.RED);
        assertThrows(SignalEvaluationConflictException.class,
                () -> run(useCase, T, SignalEvaluationUseCase.Mode.FRESH));
        var next = run(useCase, T.plusSeconds(900), SignalEvaluationUseCase.Mode.FRESH);
        assertEquals(SignalEdge.SELL_CANDIDATE, next.snapshot().signalEdge().orElseThrow());
        assertTrue(next.freshEdge());
        assertEquals(SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION,
                run(useCase, T.minusSeconds(900), SignalEvaluationUseCase.Mode.FRESH).outcome());
        assertEquals(T.plusSeconds(900), repo.load(SCOPE).orElseThrow().lastAsOf());
        assertEquals(2, repo.load(SCOPE).orElseThrow().version());
    }

    @Test void recoverySuppressesHistoricalEdgesAndRestartKeepsBaseline() {
        var state = new AtomicReference<>(SignalState.RED);
        var useCase = useCase(state);
        run(useCase, T, SignalEvaluationUseCase.Mode.RECOVERY);
        state.set(SignalState.GREEN);
        var historical = run(useCase, T.plusSeconds(900), SignalEvaluationUseCase.Mode.RECOVERY);
        assertEquals(SignalEdge.BUY_TRIGGER, historical.snapshot().signalEdge().orElseThrow());
        assertFalse(historical.freshEdge());
        assertTrue(repo.find(new SignalEvaluationKey(SCOPE, T.plusSeconds(900))).orElseThrow().recovery());
        var restarted = useCase(state);
        var repeat = run(restarted, T.plusSeconds(900), SignalEvaluationUseCase.Mode.FRESH);
        assertEquals(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF, repeat.outcome());
        assertFalse(repeat.freshEdge());
        state.set(SignalState.RED);
        var fresh = run(restarted, T.plusSeconds(1800), SignalEvaluationUseCase.Mode.FRESH);
        assertEquals(SignalEdge.SELL_CANDIDATE, fresh.snapshot().signalEdge().orElseThrow());
        assertTrue(fresh.freshEdge());
    }

    @Test void twoWorkersSameKeyCommitOneSnapshotAndAdvance() throws Exception {
        var useCase = useCase(new AtomicReference<>(SignalState.GREEN));
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var tasks = java.util.stream.IntStream.range(0, 2).mapToObj(i -> executor.submit(() -> {
                start.await();
                return run(useCase, T, SignalEvaluationUseCase.Mode.FRESH);
            })).toList();
            start.countDown();
            var outcomes = tasks.stream().map(f -> {
                try { return f.get(20, TimeUnit.SECONDS).outcome(); }
                catch (Exception e) { throw new RuntimeException(e); }
            }).toList();
            assertTrue(outcomes.contains(SignalAdvanceResult.Outcome.FIRST_ACCEPTED));
            assertTrue(outcomes.contains(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF));
        }
        assertEquals(1, repo.load(SCOPE).orElseThrow().version());
        assertEquals(1, repoDsl().fetchCount(com.qsp.infrastructure.jooq.generated.tables.SignalSnapshot.SIGNAL_SNAPSHOT));
    }

    @Test void olderCompetingWorkerCannotUndoNewerCommit() throws Exception {
        var locked = new CountDownLatch(1);
        var olderTrying = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var first = new AtomicBoolean(true);
        SignalStateStore gated = new SignalStateStore() {
            public Optional<Current> load(SignalStateScope scope) { return repo.load(scope); }
            public Optional<Current> lock(SignalStateScope scope, Instant at) {
                if (!first.get()) olderTrying.countDown();
                var current = repo.lock(scope, at);
                if (first.compareAndSet(true, false)) {
                    locked.countDown();
                    try { if (!release.await(20, TimeUnit.SECONDS)) throw new IllegalStateException("barrier timeout"); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IllegalStateException(e); }
                }
                return current;
            }
            public void advance(SignalStateScope scope, Instant asOf, SignalState state, Instant at) {
                repo.advance(scope, asOf, state, at);
            }
        };
        SignalEngine engine = (context, definition) -> calculated(context,
                context.asOfKlineOpenTime().equals(T.plusSeconds(900)) ? SignalState.GREEN : SignalState.RED);
        var useCase = new SignalEvaluationUseCase(engine, new SignalEdgeDetector(), gated, repo, () -> T);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var newer = executor.submit(() -> run(useCase, T.plusSeconds(900), SignalEvaluationUseCase.Mode.FRESH));
            assertTrue(locked.await(20, TimeUnit.SECONDS));
            var older = executor.submit(() -> run(useCase, T, SignalEvaluationUseCase.Mode.FRESH));
            assertTrue(olderTrying.await(20, TimeUnit.SECONDS));
            release.countDown();
            assertEquals(SignalAdvanceResult.Outcome.FIRST_ACCEPTED, newer.get(20, TimeUnit.SECONDS).outcome());
            assertEquals(SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION,
                    older.get(20, TimeUnit.SECONDS).outcome());
        }
        assertEquals(T.plusSeconds(900), repo.load(SCOPE).orElseThrow().lastAsOf());
        assertEquals(SignalState.GREEN, repo.load(SCOPE).orElseThrow().state());
        assertEquals(1, repo.load(SCOPE).orElseThrow().version());
    }

    @Test void unavailableCalculationsKeepReadyBaselineAndNoEdge() {
        var ready = useCase(new AtomicReference<>(SignalState.GREEN));
        run(ready, T, SignalEvaluationUseCase.Mode.FRESH);
        for (var status : List.of(SignalCalculationStatus.NOT_READY, SignalCalculationStatus.FAILED)) {
            SignalEngine engine = (context, definition) -> unavailable(context, status);
            var unavailableCase = new SignalEvaluationUseCase(engine, new SignalEdgeDetector(), repo, repo, () -> T);
            Instant asOf = status == SignalCalculationStatus.NOT_READY
                    ? T.plusSeconds(900) : T.plusSeconds(1800);
            var result = run(unavailableCase, asOf, SignalEvaluationUseCase.Mode.FRESH);
            assertEquals(SignalAdvanceResult.Outcome.AUDIT_ONLY, result.outcome());
            assertTrue(result.snapshot().signalEdge().isEmpty());
            assertFalse(result.freshEdge());
        }
        assertEquals(T, repo.load(SCOPE).orElseThrow().lastAsOf());
        assertEquals(SignalState.GREEN, repo.load(SCOPE).orElseThrow().state());
        assertEquals(1, repo.load(SCOPE).orElseThrow().version());
    }

    @Test void snapshotInsertRollsBackWhenStateAdvanceFails() {
        SignalStateStore broken = new SignalStateStore() {
            public Optional<Current> load(SignalStateScope scope) { return repo.load(scope); }
            public Optional<Current> lock(SignalStateScope scope, Instant at) { return repo.lock(scope, at); }
            public void advance(SignalStateScope scope, Instant asOf, SignalState state, Instant at) {
                throw new IllegalStateException("injected persistence failure");
            }
        };
        var useCase = new SignalEvaluationUseCase(
                (context, definition) -> calculated(context, SignalState.GREEN),
                new SignalEdgeDetector(), broken, repo, () -> T);
        assertThrows(IllegalStateException.class, () -> run(useCase, T, SignalEvaluationUseCase.Mode.FRESH));
        assertTrue(repo.load(SCOPE).isEmpty());
        assertTrue(repo.find(new SignalEvaluationKey(SCOPE, T)).isEmpty());
    }

    @Test void reconstructionRejectsMixedScopeAndOutOfOrderInput() {
        var useCase = useCase(new AtomicReference<>(SignalState.GREEN));
        var reversed = List.of(input(T.plusSeconds(900)), input(T));
        assertThrows(InvalidSignalException.class, () ->
                tx.execute(status -> useCase.reconstruct(reversed)));
        assertTrue(repo.load(SCOPE).isEmpty());
    }

    @Test void chronologicalReconstructionBuildsFinalBaselineWithoutFreshEdges() {
        SignalEngine history = (context, definition) -> calculated(context,
                context.asOfKlineOpenTime().equals(T) ? SignalState.RED : SignalState.GREEN);
        var useCase = new SignalEvaluationUseCase(history, new SignalEdgeDetector(), repo, repo, () -> T);
        var results = tx.execute(status -> useCase.reconstruct(List.of(input(T), input(T.plusSeconds(900)))));
        assertEquals(List.of(SignalAdvanceResult.Outcome.FIRST_ACCEPTED,
                SignalAdvanceResult.Outcome.ADVANCED), results.stream().map(SignalAdvanceResult::outcome).toList());
        assertTrue(results.stream().noneMatch(SignalAdvanceResult::freshEdge));
        assertEquals(SignalEdge.BUY_TRIGGER, results.getLast().snapshot().signalEdge().orElseThrow());
        assertEquals(SignalState.GREEN, repo.load(SCOPE).orElseThrow().state());
        assertEquals(T.plusSeconds(900), repo.load(SCOPE).orElseThrow().lastAsOf());
    }

    private static SignalEvaluationUseCase useCase(AtomicReference<SignalState> state) {
        SignalEngine engine = (context, definition) -> calculated(context, state.get());
        return new SignalEvaluationUseCase(engine, new SignalEdgeDetector(), repo, repo, () -> T);
    }

    private static SignalAdvanceResult run(SignalEvaluationUseCase useCase, Instant time,
            SignalEvaluationUseCase.Mode mode) {
        return tx.execute(status -> useCase.evaluate(input(time), mode));
    }

    private static SignalEvaluationUseCase.Input input(Instant time) {
        var one = BigDecimal.ONE;
        var market = new MarketSnapshot(new MarketKlineView("BTCUSDT", "15m", time,
                time.plusSeconds(900), one, one, one, one, one, one, 1, one, one,
                MarketKlineState.CLOSED, time.plusSeconds(900)), MarketReadiness.READY);
        var indicator = new IndicatorSnapshot(SCOPE.strategyVersionId(), "BTCUSDT", "15m", time,
                IndicatorSnapshotStatus.READY, Map.of());
        var context = new SignalContext(SCOPE.strategyVersionId(), "BTCUSDT", "15m", time, market, indicator);
        var definition = new SignalDefinition("v1", List.of(), List.of(new ComponentDefinition(
                new ComponentKey("trend"), "fixed", one, List.of())),
                new BigDecimal("0.6"), new BigDecimal("-0.6"));
        return new SignalEvaluationUseCase.Input(context, definition, SCOPE);
    }

    private static SignalSnapshot calculated(SignalContext context, SignalState state) {
        var score = new SignalScore(state == SignalState.GREEN ? new BigDecimal("0.7")
                : state == SignalState.RED ? new BigDecimal("-0.7") : BigDecimal.ZERO);
        var component = ComponentScore.ready(new ComponentKey("trend"), "fixed", score,
                BigDecimal.ONE, List.of());
        var evidence = new SignalEvidence(Optional.of(score), new BigDecimal("0.6"),
                new BigDecimal("-0.6"), List.of(component), List.of(), Optional.empty());
        return new SignalSnapshot(context.strategyVersionId(), context.symbol(), context.interval(),
                context.asOfKlineOpenTime(), "v1", SignalCalculationStatus.READY,
                Optional.of(state), Optional.of(score), List.of(component), evidence,
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static SignalSnapshot unavailable(SignalContext context, SignalCalculationStatus status) {
        var failure = status == SignalCalculationStatus.NOT_READY
                ? SignalFailure.MISSING_REQUIRED_INDICATOR : SignalFailure.REQUIRED_INDICATOR_FAILED;
        var evidence = new SignalEvidence(Optional.empty(), new BigDecimal("0.6"),
                new BigDecimal("-0.6"), List.of(), List.of(), Optional.of(failure));
        return new SignalSnapshot(context.strategyVersionId(), context.symbol(), context.interval(),
                context.asOfKlineOpenTime(), "v1", status, Optional.empty(), Optional.empty(),
                List.of(), evidence, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static org.jooq.DSLContext repoDsl() {
        var source = new DriverManagerDataSource(DB.getJdbcUrl(), DB.getUsername(), DB.getPassword());
        return DSL.using(source, SQLDialect.POSTGRES);
    }
}
