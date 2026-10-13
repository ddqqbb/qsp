package com.qsp.strategy.internal.evaluation;

import static org.junit.jupiter.api.Assertions.*;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyDecision.STRATEGY_DECISION;
import static com.qsp.infrastructure.jooq.generated.tables.StrategyEvaluation.STRATEGY_EVALUATION;
import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.application.*;
import com.qsp.strategy.api.StrategyDecisionCreatedEvent;
import com.qsp.strategy.api.StrategyEvaluatedEvent;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.runtime.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import com.qsp.strategy.internal.signal.JooqSignalRepository;
import com.qsp.strategy.internal.version.JooqStrategyVersionRepository;
import com.qsp.strategy.support.StrategyFixture;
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

class StrategyOrchestrationIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-06T00:00:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final String SYMBOL = "BTCUSDT";
    private static final String INTERVAL = "15m";
    private static final UUID CORRELATION = UUID.fromString("00000000-0000-0000-0000-000000000099");
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.HUMAN, "test");

    @Test void freshChainClaimAndRuntimeFailureKeepStateCoherent() throws Exception {
        {
            var source = postgresDataSource();
            assertEquals(23, postgresMigrationsExecuted());
            var dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
            var manager = new DataSourceTransactionManager(source);
            QspClock clock = () -> T.plusSeconds(10000);
            var originVersion = new java.util.concurrent.atomic.AtomicReference<UUID>();
            var evaluator = new SignalComponentEvaluator() {
                @Override public String evaluatorId() { return "test.orchestration.v1"; }
                @Override public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                        List<IndicatorReference> indicators) {
                    long index = Duration.between(T, context.asOfKlineOpenTime()).dividedBy(STEP);
                    return new SignalScore(index == 2 || (index == 13 || index == 15)
                            && context.strategyVersionId().equals(originVersion.get())
                            ? new BigDecimal("-0.8") : new BigDecimal("0.8"));
                }
            };
            var evaluators = new SignalComponentEvaluatorRegistry(List.of(evaluator));
            var calculators = IndicatorCalculatorRegistry.production();
            var versionRepo = new JooqStrategyVersionRepository(dsl);
            var versionUseCase = new StrategyVersionUseCase(versionRepo,
                    new StrategyVersionFactory(new StrategyValidator(calculators, evaluators)), clock, manager);
            UUID strategyId = UUID.fromString("00000000-0000-0000-0000-0000000000b2");
            versionUseCase.createStrategy(StrategyFixture.active(strategyId, "Test", T));
            var indicator = new IndicatorRequirement("trend", IndicatorDefinition.of(IndicatorType.EMA,
                    Map.of("period", new IndicatorParameterValue.IntegerValue(2),
                            "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
            var signalDefinition = new SignalDefinition("v1", List.of(indicator), List.of(
                    new ComponentDefinition(new ComponentKey("trend"), evaluator.evaluatorId(),
                            BigDecimal.ONE, List.of("trend"))), new BigDecimal("0.5"), new BigDecimal("-0.5"));
            var draft = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                    List.of(indicator), signalDefinition,
                    new ExitDefinition.SignalAndProfit(new BigDecimal("0.01")), new StrategyConfig(),
                    Optional.empty(), CREATOR);
            originVersion.set(draft.strategyVersionId());
            assertTrue(versionUseCase.freezeCandidate(draft.strategyVersionId()).validation().valid());
            versionUseCase.enterShadow(draft.strategyVersionId());
            var signalRepo = new JooqSignalRepository(dsl);
            var signalUseCase = new SignalEvaluationUseCase(new DefaultSignalEngine(evaluators),
                    new SignalEdgeDetector(), signalRepo, signalRepo, clock);
            var evalRepo = new JooqStrategyEvaluationRepository(dsl);
            var published = new CopyOnWriteArrayList<Object>();
            var save = new SaveStrategyEvaluationUseCase(evalRepo, clock, () -> "test-revision", manager,
                    published::add);
            var candles = new ArrayList<MarketKlineView>();
            for (int i = 0; i < 16; i++) candles.add(candle(T.plus(STEP.multipliedBy(i))));
            for (var candle : candles) {
                dsl.execute("""
                        INSERT INTO market_kline
                        (id, symbol, interval, open_time, close_time, open_price, high_price,
                         low_price, close_price, base_volume, quote_volume, trade_count,
                         taker_buy_base_volume, taker_buy_quote_volume, state, source,
                         source_event_time, first_received_at, last_received_at, closed_at,
                         created_at, updated_at)
                        VALUES (?, ?, ?, ?::timestamptz, ?::timestamptz,
                                1, 1, 1, 1, 1, 1, 1, 1, 1, 'CLOSED',
                                'TEST', ?::timestamptz, ?::timestamptz, ?::timestamptz,
                                ?::timestamptz, ?::timestamptz, ?::timestamptz)
                        """, UUID.randomUUID(), SYMBOL, INTERVAL, candle.openTime(), candle.closeTime(),
                        candle.closeTime(), candle.closeTime(), candle.closeTime(), candle.closeTime(),
                        candle.closeTime(), candle.closeTime());
            }
            MarketQueryService market = new MarketQueryService() {
                @Override public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
                    return Optional.of(candles.getLast());
                }
                @Override public Duration intervalDuration(String interval) { return STEP; }
                @Override public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
                    return new ClosedKlinePage(candles.stream().filter(k ->
                            !k.openTime().isBefore(query.fromInclusive())
                            && k.openTime().isBefore(query.toExclusive())).limit(query.limit()).toList(), null);
                }
            };
            MarketStatusQueryService ready = (symbol, interval) -> Optional.of(new MarketStatusView(
                    symbol, interval, MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                    MarketReadiness.READY, null, null, null, T));
            StrategyPortfolioContextProvider portfolio = (version, symbol, asOf, mode, runScope) -> Optional.of(
                    new StrategyPortfolioContextProvider.Context(List.of(), new PortfolioContext(
                            BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                            BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0)));
            var reconstructor = new StrategySignalStateReconstructor(market,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    new DefaultSignalEngine(evaluators), signalUseCase, signalRepo, signalRepo, clock, manager);
            var orchestrator = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(), portfolio, save, clock);
            var scope = SignalStateScope.of(draft.strategyVersionId(), SYMBOL, INTERVAL, ExecutionMode.LIVE, null);

            var invalid = new KlineClosedEvent(UUID.randomUUID(), SYMBOL, INTERVAL, T,
                    T.plusSeconds(1), T.plusSeconds(2), UUID.randomUUID());
            assertEquals(StrategyEvaluationOrchestrator.Kind.INVALID_PROVENANCE,
                    orchestrator.onClosed(invalid).getFirst().kind());
            assertEquals(StrategyEvaluationOrchestrator.Kind.NO_CHAMPION, process(orchestrator, 0).kind());
            versionUseCase.promoteAuthorizedShadow(draft.strategyVersionId(),
                    versionRepo.lockStrategy(strategyId).rowVersion());

            assertEquals(StrategyEvaluationStatus.SKIPPED, process(orchestrator, 0).evaluation().orElseThrow()
                    .evaluation().status()); // one bar: explicit insufficient history
            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, process(orchestrator, 1).kind());
            assertEquals(SignalState.GREEN, signalRepo.load(scope).orElseThrow().state());
            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, process(orchestrator, 2).kind());
            assertEquals(SignalState.RED, signalRepo.load(scope).orElseThrow().state());

            var pool = Executors.newFixedThreadPool(2);
            try {
                var start = new CountDownLatch(1);
                Callable<StrategyEvaluationOrchestrator.Kind> task = () -> {
                    start.await();
                    return process(orchestrator, 3).kind();
                };
                var a = pool.submit(task);
                var b = pool.submit(task);
                start.countDown();
                assertEquals(Set.of(StrategyEvaluationOrchestrator.Kind.CREATED,
                        StrategyEvaluationOrchestrator.Kind.REUSED), Set.of(a.get(), b.get()));
            } finally { pool.shutdownNow(); }
            assertEquals(SignalState.GREEN, signalRepo.load(scope).orElseThrow().state());
            assertEquals(1, dsl.selectCount().from(STRATEGY_DECISION)
                    .where(STRATEGY_DECISION.DECISION_TYPE.eq("BUY")).fetchOne(0, int.class));
            assertEquals(1, published.stream().filter(StrategyDecisionCreatedEvent.class::isInstance).count());
            assertTrue(published.stream().filter(StrategyDecisionCreatedEvent.class::isInstance)
                    .map(StrategyDecisionCreatedEvent.class::cast)
                    .allMatch(event -> CORRELATION.equals(event.correlationId())));
            assertTrue(published.stream().filter(StrategyEvaluatedEvent.class::isInstance)
                    .map(StrategyEvaluatedEvent.class::cast)
                    .allMatch(event -> CORRELATION.equals(event.correlationId())));
            assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, process(orchestrator, 3).kind());
            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, process(orchestrator, 4).kind());
            assertEquals(1, dsl.selectCount().from(STRATEGY_DECISION)
                    .where(STRATEGY_DECISION.DECISION_TYPE.eq("BUY")).fetchOne(0, int.class));

            // A pure Runtime failure is recorded, while the prior GREEN baseline remains authoritative.
            StrategyRuntime broken = (context, version) -> { throw new IllegalStateException("fixture failure"); };
            var failing = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, broken, portfolio, save, clock);
            assertEquals(StrategyEvaluationOrchestrator.Kind.FAILED, process(failing, 5).kind());
            assertEquals(T.plus(STEP.multipliedBy(4)), signalRepo.load(scope).orElseThrow().lastAsOf());
            assertEquals(0, dsl.selectCount().from(STRATEGY_DECISION).join(STRATEGY_EVALUATION)
                    .on(STRATEGY_DECISION.EVALUATION_ID.eq(STRATEGY_EVALUATION.ID))
                    .where(STRATEGY_EVALUATION.AS_OF_KLINE_OPEN_TIME.eq(
                            T.plus(STEP.multipliedBy(5)).atOffset(java.time.ZoneOffset.UTC)))
                    .fetchOne(0, int.class));

            IndicatorEngine failedIndicator = (context, requirements) -> new IndicatorSnapshot(
                    context.strategyVersionId(), context.symbol(), context.interval(),
                    context.asOfKlineOpenTime(), IndicatorSnapshotStatus.FAILED, Map.of(
                    indicator.definition().key(), IndicatorResult.failed(IndicatorFailure.CALCULATION_FAILED,
                            "test calculator failure")));
            var indicatorFailure = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), failedIndicator,
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(), portfolio, save, clock);
            assertEquals(StrategyEvaluationOrchestrator.Kind.FAILED, process(indicatorFailure, 6).kind());
            SignalEngine failedSignal = (context, definition) -> SignalSnapshot.calculated(context, definition,
                    SignalCalculationStatus.FAILED, Optional.empty(), Optional.empty(), List.of(),
                    new SignalEvidence(Optional.empty(), definition.greenThreshold(), definition.redThreshold(),
                            List.of(), List.of(), Optional.of(SignalFailure.EVALUATOR_FAILED)));
            var signalFailure = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    new SignalEvaluationUseCase(failedSignal, new SignalEdgeDetector(), signalRepo, signalRepo, clock),
                    reconstructor, new DefaultStrategyRuntime(), portfolio, save, clock);
            assertEquals(StrategyEvaluationOrchestrator.Kind.FAILED, process(signalFailure, 7).kind());
            // Earlier missed CLOSED candles are reconstructed; the failed fresh candle is not accepted.
            assertEquals(T.plus(STEP.multipliedBy(6)), signalRepo.load(scope).orElseThrow().lastAsOf());

            var unavailable = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(),
                    (version, symbol, asOf, mode, runScope) -> Optional.empty(), save, clock);
            var missingPortfolio = process(unavailable, 8);
            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, missingPortfolio.kind());
            assertEquals(StrategyEvaluationStatus.SKIPPED,
                    missingPortfolio.evaluation().orElseThrow().evaluation().status());
            assertEquals(ReasonCode.INVALID_CONTEXT,
                    missingPortfolio.evaluation().orElseThrow().decisions().getFirst().primaryReasonCode());
            var checks = new java.util.concurrent.atomic.AtomicInteger();
            MarketStatusQueryService changing = (symbol, interval) -> Optional.of(new MarketStatusView(
                    symbol, interval, MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                    checks.incrementAndGet() == 1 ? MarketReadiness.READY : MarketReadiness.NOT_READY,
                    null, null, null, T));
            var racing = new StrategyEvaluationOrchestrator(market, changing, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(), portfolio, save, clock);
            assertEquals(StrategyEvaluationStatus.SKIPPED,
                    process(racing, 9).evaluation().orElseThrow().evaluation().status());
            assertEquals(ReasonCode.MARKET_DATA_NOT_READY,
                    process(racing, 9).evaluation().orElseThrow().decisions().getFirst().primaryReasonCode());
            dsl.update(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY)
                    .set(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY.STATUS, "DISABLED")
                    .where(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY.ID.eq(strategyId)).execute();
            assertEquals(ReasonCode.STRATEGY_DISABLED,
                    process(orchestrator, 10).evaluation().orElseThrow().decisions().getFirst().primaryReasonCode());
            assertEquals(T.plus(STEP.multipliedBy(8)), signalRepo.load(scope).orElseThrow().lastAsOf());

            dsl.update(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY)
                    .set(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY.STATUS, "ACTIVE")
                    .where(com.qsp.infrastructure.jooq.generated.tables.Strategy.STRATEGY.ID.eq(strategyId)).execute();
            var brokenRepository = (StrategyEvaluationRepository) java.lang.reflect.Proxy.newProxyInstance(
                    StrategyEvaluationRepository.class.getClassLoader(),
                    new Class<?>[] {StrategyEvaluationRepository.class}, (proxy, method, arguments) -> {
                        if (method.getName().equals("complete")) throw new IllegalStateException("test DB write failure");
                        try { return method.invoke(evalRepo, arguments); }
                        catch (java.lang.reflect.InvocationTargetException failure) { throw failure.getCause(); }
                    });
            var brokenSave = new SaveStrategyEvaluationUseCase(brokenRepository, clock,
                    () -> "test-revision", manager, event -> { });
            var failingWrite = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(), portfolio, brokenSave, clock);
            assertThrows(IllegalStateException.class, () -> process(failingWrite, 11));
            assertEquals(T.plus(STEP.multipliedBy(10)), signalRepo.load(scope).orElseThrow().lastAsOf());
            assertTrue(signalRepo.find(new SignalEvaluationKey(scope, T.plus(STEP.multipliedBy(11)))).isEmpty());
            assertTrue(evalRepo.findByKey(StrategyEvaluationKey.of(draft.strategyVersionId(), SYMBOL,
                    INTERVAL, T.plus(STEP.multipliedBy(11)), ExecutionMode.LIVE, null)).isEmpty());

            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, process(orchestrator, 12).kind());
            var stale = process(orchestrator, 8);
            assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, stale.kind());
            assertEquals(StrategyEvaluationStatus.SKIPPED,
                    stale.evaluation().orElseThrow().evaluation().status());
            assertEquals(T.plus(STEP.multipliedBy(12)), signalRepo.load(scope).orElseThrow().lastAsOf());
            assertEquals(1, published.stream().filter(StrategyDecisionCreatedEvent.class::isInstance).count());

            // A retained Position continues under its own frozen version after Champion B.
            var successor = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                    List.of(indicator), signalDefinition,
                    new ExitDefinition.SignalAndProfit(new BigDecimal("0.5")),
                    new StrategyConfig(), Optional.empty(), CREATOR);
            assertTrue(versionUseCase.freezeCandidate(successor.strategyVersionId()).validation().valid());
            versionUseCase.enterShadow(successor.strategyVersionId());
            versionUseCase.promoteAuthorizedShadow(successor.strategyVersionId(),
                    versionRepo.lockStrategy(strategyId).rowVersion());
            var held = new java.util.concurrent.atomic.AtomicReference<>(
                    exitPosition(draft.strategyVersionId(), "OPEN", "a".repeat(64), 1, 13));
            StrategyPortfolioContextProvider originPortfolio = new StrategyPortfolioContextProvider() {
                @Override public Optional<Context> load(UUID version, String symbol, Instant asOf,
                        ExecutionMode mode, String runScope) {
                    return Optional.of(new Context(version.equals(draft.strategyVersionId())
                            ? List.of(held.get()) : List.of(), new PortfolioContext(BigDecimal.TEN,
                            BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO,
                            BigDecimal.TEN, BigDecimal.ZERO, 1)));
                }
                @Override public List<UUID> originVersions(String symbol, ExecutionMode mode, String runScope) {
                    return List.of(draft.strategyVersionId());
                }
            };
            var perOrigin = new StrategyEvaluationOrchestrator(market, ready, versionRepo, versionUseCase,
                    new IndicatorContextBuilder(market, calculators), new DefaultIndicatorEngine(calculators),
                    signalUseCase, reconstructor, new DefaultStrategyRuntime(), originPortfolio, save, clock);
            var firstExit = originOutcome(perOrigin, draft.strategyVersionId(), 13);
            assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, firstExit.kind());
            var sold = firstExit.evaluation().orElseThrow().decisions().getFirst();
            assertEquals(DecisionType.SELL, sold.decisionType());
            assertEquals("SELL_CANDIDATE_CONSUMPTION",
                    sold.evidence().textFacts().get("event.purpose"));
            assertEquals(draft.strategyVersionId(), sold.strategyVersionId());
            var championAtSameBar = originOutcome(perOrigin, successor.strategyVersionId(), 13);
            assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, championAtSameBar.kind());
            assertTrue(championAtSameBar.evaluation().orElseThrow().decisions().stream()
                    .noneMatch(decision -> decision.decisionType() == DecisionType.SELL));
            held.set(exitPosition(draft.strategyVersionId(), "OPEN", "a".repeat(64), 1, 13));
            assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED,
                    originOutcome(perOrigin, draft.strategyVersionId(), 13).kind());
            held.set(exitPosition(draft.strategyVersionId(), "OPEN", "b".repeat(64), 2, 13));
            var conflict = originOutcome(perOrigin, draft.strategyVersionId(), 13);
            assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, conflict.kind());
            assertTrue(conflict.evaluation().orElseThrow().decisions().isEmpty());
            assertEquals(1, evalRepo.decisions(firstExit.evaluation().orElseThrow()
                    .evaluation().evaluationId()).size());

            held.set(exitPosition(draft.strategyVersionId(), "PENDING_EXIT", "c".repeat(64), 3, 14));
            var pendingExit = originOutcome(perOrigin, draft.strategyVersionId(), 14);
            assertEquals(DecisionType.HOLD,
                    pendingExit.evaluation().orElseThrow().decisions().getFirst().decisionType());
            held.set(exitPosition(draft.strategyVersionId(), "OPEN", "d".repeat(64), 4, 15));
            var newEdge = originOutcome(perOrigin, draft.strategyVersionId(), 15);
            assertEquals(DecisionType.SELL,
                    newEdge.evaluation().orElseThrow().decisions().getFirst().decisionType());
            assertNotEquals(sold.evidence().textFacts().get("event.semanticKeyHash"),
                    newEdge.evaluation().orElseThrow().decisions().getFirst()
                            .evidence().textFacts().get("event.semanticKeyHash"));
        }
    }

    private static PositionContext exitPosition(UUID version, String state, String hash,
            long revision, int bar) {
        return new PositionContext(new UUID(0, 0xaaa), version, SYMBOL, BigDecimal.ONE,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, T, null, null, null,
                state, "SIGNAL_AND_PROFIT", ExitProfitInput.qualified(BigDecimal.TEN,
                        BigDecimal.ONE, hash, new ExitSourceIdentity(UUID.randomUUID(),
                        new UUID(0, 0xaab), revision, revision, "LIVE", "live", SYMBOL, INTERVAL,
                        T.plus(STEP.multipliedBy(bar + 1)), T.plus(STEP.multipliedBy(bar + 1)),
                        new UUID(0, 0xaac), new UUID(0, 0xaad), new UUID(0, 0xaae),
                        new UUID(0, 0xaaf))));
    }

    private static StrategyEvaluationOrchestrator.Outcome originOutcome(
            StrategyEvaluationOrchestrator orchestrator, UUID version, int index) {
        Instant asOf = T.plus(STEP.multipliedBy(index));
        return orchestrator.onClosed(new KlineClosedEvent(UUID.randomUUID(), SYMBOL, INTERVAL, asOf,
                asOf.plus(STEP), asOf.plusSeconds(1), CORRELATION)).stream()
                .filter(outcome -> outcome.evaluation().isPresent()
                        && outcome.evaluation().orElseThrow().evaluation().key()
                                .strategyVersionId().equals(version))
                .findFirst().orElseThrow();
    }

    private static StrategyEvaluationOrchestrator.Outcome process(StrategyEvaluationOrchestrator orchestrator,
            int index) {
        Instant asOf = T.plus(STEP.multipliedBy(index));
        return orchestrator.onClosed(new KlineClosedEvent(UUID.randomUUID(), SYMBOL, INTERVAL, asOf,
                asOf.plus(STEP), asOf.plusSeconds(1), CORRELATION)).getFirst();
    }

    private static MarketKlineView candle(Instant open) {
        var one = BigDecimal.ONE;
        return new MarketKlineView(SYMBOL, INTERVAL, open, open.plus(STEP), one, one, one,
                one, one, one, 1, one, one, MarketKlineState.CLOSED, open.plus(STEP));
    }
}
