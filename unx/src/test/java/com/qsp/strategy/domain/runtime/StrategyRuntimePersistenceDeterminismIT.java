package com.qsp.strategy.domain.runtime;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.application.*;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import com.qsp.strategy.internal.signal.JooqSignalRepository;
import com.qsp.strategy.internal.version.JooqStrategyVersionRepository;
import com.qsp.strategy.support.StrategyFixture;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.*;

/** Restart-equivalent round trip through migrated PostgreSQL, not a second runtime implementation. */
class StrategyRuntimePersistenceDeterminismIT extends PostgreSqlIntegrationTestSupport {
    private static final UUID STRATEGY = new UUID(0, 101);
    private static final UUID VERSION = new UUID(0, 102);
    private static final UUID CONFIG = new UUID(0, 103);
    private static final Instant T = Instant.parse("2026-01-01T00:15:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final String RUNTIME_REVISION = "m3-w09-persistence-fixture-revision";
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.SYSTEM, "determinism-fixture");

    @Test void persistedFrozenVersionAndSignalReloadToSameLogicalCalculation() {
        var source = postgresDataSource();
        var manager = new DataSourceTransactionManager(source);
        QspClock clock = () -> T.plusSeconds(3600);
        var firstVersions = new JooqStrategyVersionRepository(DSL.using(
                new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        var firstSignals = new JooqSignalRepository(DSL.using(
                new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        var useCase = new StrategyVersionUseCase(firstVersions, versionFactory(), clock, manager);
        useCase.createStrategy(StrategyFixture.active(STRATEGY, "Determinism", T.minus(STEP)));
        var requirement = requirement();
        var definition = definition(requirement);
        useCase.createDraft(STRATEGY, VERSION, CONFIG, List.of(requirement), definition,
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")), new StrategyConfig(),
                Optional.empty(), CREATOR);
        var freeze = useCase.freezeCandidate(VERSION);
        assertTrue(freeze.validation().valid(), () -> freeze.validation().errors().toString());
        var frozen = useCase.resolveFrozen(VERSION);
        assertEquals(StrategyVersionStatus.CANDIDATE, frozen.version().status());
        assertTrue(frozen.version().definitionHash().isPresent());
        assertTrue(frozen.snapshot().configHash().isPresent());

        var scope = SignalStateScope.of(VERSION, "BTCUSDT", "15m", ExecutionMode.LIVE, null);
        var firstEngine = signalEngine();
        var firstSignalUseCase = new SignalEvaluationUseCase(firstEngine, new SignalEdgeDetector(),
                firstSignals, firstSignals, clock);
        var tx = new TransactionTemplate(manager);
        var baseline = tx.execute(status -> firstSignalUseCase.evaluate(
                signalInput(T, frozen.version(), scope), SignalEvaluationUseCase.Mode.FRESH));
        assertEquals(SignalState.RED, baseline.snapshot().signalState().orElseThrow());
        var triggered = tx.execute(status -> firstSignalUseCase.evaluate(
                signalInput(T.plus(STEP), frozen.version(), scope), SignalEvaluationUseCase.Mode.FRESH));
        assertEquals(SignalEdge.BUY_TRIGGER, triggered.snapshot().signalEdge().orElseThrow());
        assertTrue(triggered.freshEdge());
        var current = firstSignals.load(scope).orElseThrow();
        var stored = firstSignals.find(new SignalEvaluationKey(scope, T.plus(STEP))).orElseThrow();
        assertFalse(stored.recovery());
        var expected = projection(frozen, stored.snapshot(), current);

        // New adapters/use cases have no in-memory state from the first calculation.
        var reloadedVersions = new JooqStrategyVersionRepository(DSL.using(
                new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        var reloadedSignals = new JooqSignalRepository(DSL.using(
                new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES));
        var reloadedUseCase = new StrategyVersionUseCase(reloadedVersions, versionFactory(), clock, manager);
        var restored = reloadedUseCase.resolveFrozen(VERSION);
        assertEquals(frozen, restored);
        assertEquals(current, reloadedSignals.load(scope).orElseThrow());
        var restoredStored = reloadedSignals.find(new SignalEvaluationKey(scope, T.plus(STEP))).orElseThrow();
        assertFalse(restoredStored.recovery());
        assertEquals(expected, projection(restored, restoredStored.snapshot(),
                reloadedSignals.load(scope).orElseThrow()));

        var duplicate = tx.execute(status -> new SignalEvaluationUseCase(signalEngine(),
                new SignalEdgeDetector(), reloadedSignals, reloadedSignals, clock).evaluate(
                        signalInput(T.plus(STEP), restored.version(), scope), SignalEvaluationUseCase.Mode.FRESH));
        assertEquals(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF, duplicate.outcome());
        assertFalse(duplicate.freshEdge());
        assertEquals(current, reloadedSignals.load(scope).orElseThrow());
    }

    private static LogicalProjection projection(StrategyVersionUseCase.ResolvedVersion resolved,
            SignalSnapshot durableSignal, SignalStateStore.Current state) {
        var version = resolved.version();
        var candle = candle(T.plus(STEP), "11");
        var market = new MarketSnapshot(candle, MarketReadiness.READY);
        var indicators = new DefaultIndicatorEngine(IndicatorCalculatorRegistry.production()).calculate(
                new IndicatorContext(VERSION, "BTCUSDT", "15m", T.plus(STEP), STEP,
                        List.of(candle(T, "10"), candle)), version.indicatorRequirements());
        var calculated = signalEngine().evaluate(new SignalContext(VERSION, "BTCUSDT", "15m",
                T.plus(STEP), market, indicators), version.signalDefinition());
        assertEquals(calculated.status(), durableSignal.status());
        assertEquals(calculated.signalState(), durableSignal.signalState());
        assertEquals(calculated.signalScore(), durableSignal.signalScore());
        assertEquals(calculated.componentScores(), durableSignal.componentScores());
        assertEquals(calculated.evidence(), durableSignal.evidence());
        assertEquals(SignalEdge.BUY_TRIGGER,
                new SignalEdgeDetector().detect(Optional.of(SignalState.RED),
                        durableSignal.signalState().orElseThrow()));
        var context = new StrategyContext(market, indicators, durableSignal, List.of(),
                new PortfolioContext(BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.ZERO, 0),
                resolved.snapshot(), Optional.empty(), new TimeContext(candle.closeTime(), candle.closeTime()),
                ExecutionMode.LIVE);
        var decisions = new DefaultStrategyRuntime().evaluate(context, version).decisions();
        assertEquals(1, decisions.size());
        assertEquals(DecisionType.BUY, decisions.getFirst().decisionType());
        assertEquals(ReasonCode.BUY_SIGNAL_EDGE, decisions.getFirst().primaryReasonCode());
        assertNull(decisions.getFirst().targetPositionId());
        return new LogicalProjection(RUNTIME_REVISION, version.strategyVersionId(),
                resolved.snapshot().configSnapshotId(), version.definitionHash(), resolved.snapshot().configHash(),
                indicators.status(), indicators.results(), durableSignal.status(), durableSignal.signalState(),
                durableSignal.signalScore(), durableSignal.componentScores(), durableSignal.signalEdge(),
                state.state(), state.lastAsOf(), decisions);
    }

    private static SignalEvaluationUseCase.Input signalInput(Instant at, StrategyVersion version,
            SignalStateScope scope) {
        var candle = candle(at, at.equals(T) ? "10" : "11");
        var history = at.equals(T)
                ? List.of(candle(T.minus(STEP), "9"), candle)
                : List.of(candle(T, "10"), candle);
        var indicators = new DefaultIndicatorEngine(IndicatorCalculatorRegistry.production()).calculate(
                new IndicatorContext(VERSION, "BTCUSDT", "15m", at, STEP, history),
                version.indicatorRequirements());
        assertEquals(IndicatorSnapshotStatus.READY, indicators.status());
        return new SignalEvaluationUseCase.Input(new SignalContext(VERSION, "BTCUSDT", "15m", at,
                new MarketSnapshot(candle, MarketReadiness.READY), indicators), version.signalDefinition(), scope);
    }

    private static StrategyVersionFactory versionFactory() {
        return new StrategyVersionFactory(new StrategyValidator(IndicatorCalculatorRegistry.production(),
                new SignalComponentEvaluatorRegistry(List.of(evaluator()))));
    }

    private static SignalEngine signalEngine() {
        return new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(List.of(evaluator())));
    }

    private static SignalComponentEvaluator evaluator() {
        return new SignalComponentEvaluator() {
            public String evaluatorId() { return "test.determinism.v1"; }
            public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> indicators) {
                assertEquals(1, indicators.size());
                return new SignalScore(context.asOfKlineOpenTime().equals(T)
                        ? new BigDecimal("-0.7") : new BigDecimal("0.7"));
            }
        };
    }

    private static IndicatorRequirement requirement() {
        return new IndicatorRequirement("trend.ema", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(2)), "v1"), true);
    }

    private static SignalDefinition definition(IndicatorRequirement requirement) {
        return new SignalDefinition("v1", List.of(requirement), List.of(new ComponentDefinition(
                new ComponentKey("trend"), "test.determinism.v1", BigDecimal.ONE,
                List.of(requirement.alias()))), new BigDecimal("0.5"), new BigDecimal("-0.5"));
    }

    private static MarketKlineView candle(Instant at, String price) {
        var value = new BigDecimal(price);
        return new MarketKlineView("BTCUSDT", "15m", at, at.plus(STEP), value, value, value,
                value, value, value, 1, value, value, MarketKlineState.CLOSED, at.plus(STEP));
    }

    private record LogicalProjection(String runtimeRevision, UUID versionId, UUID configId,
            Optional<Sha256Hash> definitionHash, Optional<Sha256Hash> configHash,
            IndicatorSnapshotStatus indicatorStatus, Map<IndicatorKey, IndicatorResult> indicators,
            SignalCalculationStatus signalStatus, Optional<SignalState> signalState,
            Optional<SignalScore> signalScore, List<ComponentScore> components, Optional<SignalEdge> edge,
            SignalState durableState, Instant durableAsOf, List<StrategyDecision> decisions) { }
}
