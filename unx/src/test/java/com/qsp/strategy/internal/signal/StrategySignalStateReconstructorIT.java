package com.qsp.strategy.internal.signal;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.application.*;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;

class StrategySignalStateReconstructorIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-06T00:00:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final String SYMBOL = "BTCUSDT";
    private static final String INTERVAL = "15m";

    @Test void firstGreenObservationIsOnlyABaselineWithoutDecision() {
        var fixture = fixture();
        fixture.states.put(T, SignalState.GREEN);
        fixture.candles.add(candle(T));
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        var stored = fixture.repo.find(new SignalEvaluationKey(fixture.live, T)).orElseThrow();
        assertEquals(SignalEdge.NONE, stored.snapshot().signalEdge().orElseThrow());
        assertTrue(stored.recovery());
        assertEquals(SignalState.GREEN, fixture.repo.load(fixture.live).orElseThrow().state());
        assertEquals(0, DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(
                com.qsp.infrastructure.jooq.generated.tables.StrategyEvaluation.STRATEGY_EVALUATION,
                com.qsp.infrastructure.jooq.generated.tables.StrategyEvaluation.STRATEGY_EVALUATION
                        .STRATEGY_VERSION_ID.eq(fixture.version.strategyVersionId())));
    }

    @Test void durableFreshSnapshotIsRecheckedWithItsOriginalReadinessContext() {
        var fixture = fixture(null, true);
        fixture.states.put(T, SignalState.GREEN);
        fixture.candles.add(candle(T));
        assertEquals(SignalState.GREEN, fixture.fresh(T).snapshot().signalState().orElseThrow());
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        assertEquals(SignalState.GREEN, fixture.repo.load(fixture.live).orElseThrow().state());
    }

    @Test void historicalBuyIsDurableButNeverFreshAndFreshEdgesResume() {
        var fixture = fixture();
        fixture.states.put(T, SignalState.RED);
        fixture.states.put(T.plus(STEP), SignalState.GREEN);
        fixture.states.put(T.plus(STEP.multipliedBy(2)), SignalState.GREEN);
        fixture.states.put(T.plus(STEP.multipliedBy(3)), SignalState.RED);
        for (int i = 0; i < 4; i++) fixture.candles.add(candle(T.plus(STEP.multipliedBy(i))));

        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP.multipliedBy(2))));
        var first = fixture.repo.find(new SignalEvaluationKey(fixture.live, T)).orElseThrow();
        var historical = fixture.repo.find(new SignalEvaluationKey(fixture.live, T.plus(STEP))).orElseThrow();
        assertEquals(SignalEdge.NONE, first.snapshot().signalEdge().orElseThrow());
        assertEquals(SignalEdge.BUY_TRIGGER, historical.snapshot().signalEdge().orElseThrow());
        assertTrue(historical.recovery());
        assertEquals(SignalState.GREEN, fixture.repo.load(fixture.live).orElseThrow().state());
        assertTrue(fixture.repo.load(SignalStateScope.of(fixture.version.strategyVersionId(), SYMBOL,
                INTERVAL, ExecutionMode.BACKTEST, "A")).isEmpty());

        long version = fixture.repo.load(fixture.live).orElseThrow().version();
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP.multipliedBy(2))));
        assertEquals(version, fixture.repo.load(fixture.live).orElseThrow().version());
        assertEquals(2, fixture.snapshotCount());

        var nextGreen = fixture.fresh(T.plus(STEP.multipliedBy(2)));
        assertEquals(SignalEdge.NONE, nextGreen.snapshot().signalEdge().orElseThrow());
        assertFalse(nextGreen.freshEdge());
        var nextRed = fixture.fresh(T.plus(STEP.multipliedBy(3)));
        assertEquals(SignalEdge.SELL_CANDIDATE, nextRed.snapshot().signalEdge().orElseThrow());
        assertTrue(nextRed.freshEdge());
    }

    @Test void reconstructedHistoryReloadsIntoSameLogicalBaselineWithoutFreshDecision() {
        var fixture = deterministicFixture();
        fixture.states.put(T, SignalState.RED);
        fixture.states.put(T.plus(STEP), SignalState.GREEN);
        fixture.candles.add(candle(T));
        fixture.candles.add(candle(T.plus(STEP)));
        Instant target = T.plus(STEP.multipliedBy(2));
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, target));
        var baseline = fixture.repo.load(fixture.live).orElseThrow();
        var first = fixture.repo.find(new SignalEvaluationKey(fixture.live, T)).orElseThrow();
        var second = fixture.repo.find(new SignalEvaluationKey(fixture.live, T.plus(STEP))).orElseThrow();
        assertEquals(SignalState.GREEN, baseline.state());
        assertEquals(SignalEdge.NONE, first.snapshot().signalEdge().orElseThrow());
        assertEquals(SignalEdge.BUY_TRIGGER, second.snapshot().signalEdge().orElseThrow());
        assertTrue(first.recovery());
        assertTrue(second.recovery());

        var restarted = fixture.restart();
        assertEquals(baseline, restarted.repo.load(restarted.live).orElseThrow());
        assertEquals(first, restarted.repo.find(new SignalEvaluationKey(restarted.live, T)).orElseThrow());
        assertEquals(second, restarted.repo.find(new SignalEvaluationKey(restarted.live, T.plus(STEP))).orElseThrow());
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                restarted.reconstructor.reconstructBefore(restarted.version, restarted.live, target));
        assertEquals(baseline, restarted.repo.load(restarted.live).orElseThrow());
        assertEquals(second, restarted.repo.find(new SignalEvaluationKey(restarted.live, T.plus(STEP))).orElseThrow());
        assertEquals(2, restarted.snapshotCount());
        var duplicate = restarted.fresh(T.plus(STEP));
        assertEquals(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF, duplicate.outcome());
        assertFalse(duplicate.freshEdge());
        assertEquals(SignalEdge.BUY_TRIGGER, duplicate.snapshot().signalEdge().orElseThrow());
        assertEquals(0, DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(
                com.qsp.infrastructure.jooq.generated.tables.StrategyEvaluation.STRATEGY_EVALUATION,
                com.qsp.infrastructure.jooq.generated.tables.StrategyEvaluation.STRATEGY_EVALUATION
                        .STRATEGY_VERSION_ID.eq(fixture.version.strategyVersionId())));
        assertEquals(0, DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(
                com.qsp.infrastructure.jooq.generated.tables.StrategyDecision.STRATEGY_DECISION));
    }

    @Test void missingOrConflictingDurableFactFailsClosedWithoutStateRegression() {
        var fixture = fixture();
        fixture.states.put(T, SignalState.GREEN);
        fixture.candles.add(candle(T));
        fixture.candles.add(candle(T.plus(STEP)));
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        fixture.states.put(T, SignalState.RED);
        assertEquals(StrategySignalStateReconstructor.Outcome.DURABLE_CONFLICT,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        assertEquals(T, fixture.repo.load(fixture.live).orElseThrow().lastAsOf());
        assertEquals(1, fixture.snapshotCount());
        fixture.states.put(T, SignalState.GREEN);
        fixture.candles.removeFirst();
        assertEquals(StrategySignalStateReconstructor.Outcome.HISTORY_GAP,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        assertEquals(T, fixture.repo.load(fixture.live).orElseThrow().lastAsOf());
        assertEquals(1, fixture.snapshotCount());
    }

    @Test void outOfOrderAndOlderInputCannotRegressState() {
        var fixture = fixture();
        fixture.states.put(T, SignalState.RED);
        fixture.states.put(T.plus(STEP), SignalState.GREEN);
        fixture.candles.add(candle(T.plus(STEP)));
        fixture.candles.add(candle(T));
        assertEquals(StrategySignalStateReconstructor.Outcome.HISTORY_GAP,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP.multipliedBy(2))));
        assertTrue(fixture.repo.load(fixture.live).isEmpty());
        fixture.candles.sort(Comparator.comparing(MarketKlineView::openTime));
        assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP.multipliedBy(2))));
        assertEquals(StrategySignalStateReconstructor.Outcome.OLDER_INPUT,
                fixture.reconstructor.reconstructBefore(fixture.version, fixture.live, T.plus(STEP)));
        assertEquals(T.plus(STEP), fixture.repo.load(fixture.live).orElseThrow().lastAsOf());
    }

    @Test void concurrentDuplicateRecoveryHasOneLogicalBaseline() throws Exception {
        var fixture = fixture();
        fixture.states.put(T, SignalState.RED);
        fixture.states.put(T.plus(STEP), SignalState.GREEN);
        fixture.candles.add(candle(T));
        fixture.candles.add(candle(T.plus(STEP)));
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var tasks = java.util.stream.IntStream.range(0, 2).mapToObj(i -> executor.submit(() -> {
                start.await();
                return fixture.reconstructor.reconstructBefore(fixture.version, fixture.live,
                        T.plus(STEP.multipliedBy(2)));
            })).toList();
            start.countDown();
            for (var task : tasks) assertEquals(StrategySignalStateReconstructor.Outcome.ACCEPTED,
                    task.get(20, TimeUnit.SECONDS));
        }
        assertEquals(2, fixture.repo.load(fixture.live).orElseThrow().version());
        assertEquals(2, fixture.snapshotCount());
    }

    @Test void failedPersistenceRollsBackTheWholeReconstruction() {
        var fixture = fixture(T.plus(STEP));
        fixture.states.put(T, SignalState.RED);
        fixture.states.put(T.plus(STEP), SignalState.GREEN);
        fixture.candles.add(candle(T));
        fixture.candles.add(candle(T.plus(STEP)));
        assertThrows(IllegalStateException.class, () -> fixture.reconstructor.reconstructBefore(
                fixture.version, fixture.live, T.plus(STEP.multipliedBy(2))));
        assertTrue(fixture.repo.load(fixture.live).isEmpty());
        assertEquals(0, fixture.snapshotCount());
    }

    private static Fixture fixture() { return fixture(null, false); }

    private static Fixture deterministicFixture() { return fixture(null, false, true); }

    private static Fixture fixture(Instant failingInsert) { return fixture(failingInsert, false); }

    private static Fixture fixture(Instant failingInsert, boolean readinessSensitive) {
        return fixture(failingInsert, readinessSensitive, false);
    }

    private static Fixture fixture(Instant failingInsert, boolean readinessSensitive, boolean fixedIds) {
        var source = postgresDataSource();
        var repo = new JooqSignalRepository(DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        var manager = new DataSourceTransactionManager(source);
        UUID id = fixedIds ? new UUID(0, 201) : UUID.randomUUID();
        var states = new ConcurrentHashMap<Instant, SignalState>();
        var candles = new CopyOnWriteArrayList<MarketKlineView>();
        MarketQueryService market = new MarketQueryService() {
            public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
                return candles.stream().max(Comparator.comparing(MarketKlineView::openTime));
            }
            public Duration intervalDuration(String interval) { return STEP; }
            public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
                return new ClosedKlinePage(candles.stream().filter(k -> !k.openTime().isBefore(query.fromInclusive())
                        && k.openTime().isBefore(query.toExclusive())).limit(query.limit()).toList(), null);
            }
        };
        SignalComponentEvaluator evaluator = new SignalComponentEvaluator() {
            public String evaluatorId() { return "test.reconstruction.v1"; }
            public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> references) {
                SignalState state = states.get(context.asOfKlineOpenTime());
                if (readinessSensitive && context.marketSnapshot().readiness() != MarketReadiness.READY)
                    state = SignalState.RED;
                return new SignalScore(state == SignalState.GREEN ? new BigDecimal("0.8")
                        : state == SignalState.RED ? new BigDecimal("-0.8") : BigDecimal.ZERO);
            }
        };
        var definition = new SignalDefinition("v1", List.of(), List.of(new ComponentDefinition(
                new ComponentKey("trend"), evaluator.evaluatorId(), BigDecimal.ONE, List.of())),
                new BigDecimal("0.5"), new BigDecimal("-0.5"));
        var version = new StrategyVersion(id, fixedIds ? new UUID(0, 202) : UUID.randomUUID(), new VersionNumber(1),
                StrategyVersionStatus.CHAMPION, List.of(), definition,
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                fixedIds ? new UUID(0, 203) : UUID.randomUUID(),
                Optional.empty(), Optional.empty(), new CreatorIdentity(CreatorType.HUMAN, "test"), T);
        var calculators = IndicatorCalculatorRegistry.production();
        var history = new IndicatorContextBuilder(market, calculators);
        var indicators = new DefaultIndicatorEngine(calculators);
        var engine = new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(List.of(evaluator)));
        QspClock clock = () -> T.plusSeconds(10000);
        SignalSnapshotRepository writes = failingInsert == null ? repo : new SignalSnapshotRepository() {
            public Optional<Stored> find(SignalEvaluationKey key) { return repo.find(key); }
            public void insert(SignalEvaluationKey key, SignalSnapshot snapshot, boolean recovery) {
                if (key.asOfKlineOpenTime().equals(failingInsert))
                    throw new IllegalStateException("injected snapshot write failure");
                repo.insert(key, snapshot, recovery);
            }
        };
        var signals = new SignalEvaluationUseCase(engine, new SignalEdgeDetector(), repo, writes, clock);
        var reconstructor = new StrategySignalStateReconstructor(market, history, indicators,
                engine, signals, repo, repo, clock, manager);
        return new Fixture(version, SignalStateScope.of(id, SYMBOL, INTERVAL, ExecutionMode.LIVE, null),
                states, candles, market, history, indicators, engine, clock, repo, signals,
                reconstructor, new TransactionTemplate(manager));
    }

    private static MarketKlineView candle(Instant open) {
        var one = BigDecimal.ONE;
        return new MarketKlineView(SYMBOL, INTERVAL, open, open.plus(STEP), one, one, one, one,
                one, one, 1, one, one, MarketKlineState.CLOSED, open.plus(STEP));
    }

    private record Fixture(StrategyVersion version, SignalStateScope live,
            Map<Instant, SignalState> states, List<MarketKlineView> candles,
            MarketQueryService market, IndicatorContextBuilder history, IndicatorEngine indicators,
            SignalEngine engine, QspClock clock,
            JooqSignalRepository repo, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor, TransactionTemplate transaction) {
        Fixture restart() {
            var source = postgresDataSource();
            var freshRepo = new JooqSignalRepository(
                    DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
            var manager = new DataSourceTransactionManager(source);
            var freshSignals = new SignalEvaluationUseCase(engine, new SignalEdgeDetector(),
                    freshRepo, freshRepo, clock);
            var freshReconstructor = new StrategySignalStateReconstructor(market, history, indicators,
                    engine, freshSignals, freshRepo, freshRepo, clock, manager);
            return new Fixture(version, live, states, candles, market, history, indicators,
                    engine, clock, freshRepo, freshSignals, freshReconstructor,
                    new TransactionTemplate(manager));
        }
        SignalAdvanceResult fresh(Instant at) {
            var candle = candles.stream().filter(k -> k.openTime().equals(at)).findFirst().orElseThrow();
            var indicator = new IndicatorSnapshot(version.strategyVersionId(), SYMBOL, INTERVAL, at,
                    IndicatorSnapshotStatus.READY, Map.of());
            var context = new SignalContext(version.strategyVersionId(), SYMBOL, INTERVAL, at,
                    new MarketSnapshot(candle, MarketReadiness.READY), indicator);
            return transaction.execute(status -> signals.evaluate(
                    new SignalEvaluationUseCase.Input(context, version.signalDefinition(), live),
                    SignalEvaluationUseCase.Mode.FRESH));
        }
        int snapshotCount() {
            return DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(
                    com.qsp.infrastructure.jooq.generated.tables.SignalSnapshot.SIGNAL_SNAPSHOT,
                    com.qsp.infrastructure.jooq.generated.tables.SignalSnapshot.SIGNAL_SNAPSHOT.STRATEGY_VERSION_ID
                            .eq(version.strategyVersionId()));
        }
    }
}
