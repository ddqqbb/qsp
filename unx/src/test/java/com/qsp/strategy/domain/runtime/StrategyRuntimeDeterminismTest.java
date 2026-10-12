package com.qsp.strategy.domain.runtime;

import com.qsp.market.api.*;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import static org.junit.jupiter.api.Assertions.*;

/** Logical comparison across the real M3 calculators, engines, edge detector and runtime. */
class StrategyRuntimeDeterminismTest {
    private static final UUID STRATEGY = new UUID(0, 1);
    private static final UUID VERSION = new UUID(0, 2);
    private static final UUID CONFIG = new UUID(0, 3);
    private static final Instant OPEN = Instant.parse("2026-01-01T00:30:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final String RUNTIME_REVISION = "m3-w09-fixture-revision";
    private static final Sha256Hash HASH = new Sha256Hash("a".repeat(64));
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.SYSTEM, "determinism-fixture");

    @Test void repeatedFrozenEvaluationHasOneCompleteLogicalResult() {
        var expected = evaluate(false, false);
        assertEquals(RUNTIME_REVISION, expected.runtimeRevision());
        assertEquals(IndicatorSnapshotStatus.READY, expected.indicatorStatus());
        assertEquals(SignalCalculationStatus.READY, expected.signalStatus());
        assertEquals(SignalState.GREEN, expected.signalState());
        assertEquals(SignalEdge.BUY_TRIGGER, expected.edge());
        assertEquals(List.of(DecisionType.BUY, DecisionType.SELL, DecisionType.HOLD),
                expected.decisions().stream().map(DecisionFact::type).toList());
        for (int run = 0; run < 100; run++) assertEquals(expected, evaluate(false, false), "run " + run);
    }

    @Test void inputInsertionOrderDoesNotChangeProjectionOrObservableOrdering() {
        var expected = evaluate(false, false);
        assertEquals(expected, evaluate(true, false));
        assertEquals(expected.indicators().stream().map(IndicatorFact::key).sorted().toList(),
                expected.indicators().stream().map(IndicatorFact::key).toList());
        assertEquals(List.of("alpha", "zeta"),
                expected.components().stream().map(ComponentFact::key).toList());
        assertEquals(List.of(new UUID(0, 11), new UUID(0, 12)),
                expected.decisions().stream().map(DecisionFact::targetPositionId)
                        .filter(id -> id != null).toList());
        expected.decisions().forEach(decision -> {
            assertEquals(decision.reasons().stream().sorted().toList(), decision.reasons());
            assertEquals(decision.textEvidence().keySet().stream().sorted().toList(),
                    new ArrayList<>(decision.textEvidence().keySet()));
            assertEquals(decision.decimalEvidence().keySet().stream().sorted().toList(),
                    new ArrayList<>(decision.decimalEvidence().keySet()));
        });
    }

    @Test
    @ResourceLock("jvm-default-locale-timezone")
    void localeAndDefaultTimezoneDoNotChangeFrozenCalculation() {
        var originalLocale = Locale.getDefault();
        var originalZone = TimeZone.getDefault();
        try {
            Locale.setDefault(Locale.US);
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            var expected = evaluate(false, false);
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Auckland"));
            assertEquals(expected, evaluate(false, false));
        } finally {
            Locale.setDefault(originalLocale);
            TimeZone.setDefault(originalZone);
        }
    }

    @Test void equivalentDecimalScalesHaveEquivalentLogicalOutcome() {
        assertEquals(evaluate(false, false), evaluate(false, true));
    }

    private static Projection evaluate(boolean reverse, boolean alternateScale) {
        var ema = requirement("trend.ema", IndicatorType.EMA, reverse);
        var sma = requirement("trend.sma", IndicatorType.SMA, reverse);
        var requirements = reverse ? List.of(sma, ema) : List.of(ema, sma);
        var components = List.of(
                new ComponentDefinition(new ComponentKey("zeta"), "fixed.v1", decimal("0.4", alternateScale),
                        List.of(sma.alias())),
                new ComponentDefinition(new ComponentKey("alpha"), "fixed.v1", decimal("0.6", alternateScale),
                        List.of(ema.alias())));
        if (reverse) components = components.reversed();
        var definition = new SignalDefinition("v1", requirements, components,
                decimal("0.5", alternateScale), decimal("-0.5", alternateScale));
        var version = new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, requirements, definition,
                new ExitDefinition.FixedProfit(decimal("0.01", alternateScale)), CONFIG,
                Optional.of(HASH), Optional.empty(), CREATOR, OPEN);
        var candles = List.of(candle(OPEN.minus(STEP.multipliedBy(2)), "9", alternateScale),
                candle(OPEN.minus(STEP), "10", alternateScale), candle(OPEN, "11", alternateScale));
        var indicator = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(
                List.of(new EmaCalculator(), new SmaCalculator()))).calculate(
                        new IndicatorContext(VERSION, "BTCUSDT", "15m", OPEN, STEP, candles), requirements);
        var market = new MarketSnapshot(candles.getLast(), MarketReadiness.READY);
        var signal = new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(List.of(
                new SignalComponentEvaluator() {
                    public String evaluatorId() { return "fixed.v1"; }
                    public SignalScore evaluate(SignalContext context, ComponentDefinition component,
                            List<IndicatorReference> indicators) {
                        assertEquals(1, indicators.size());
                        assertEquals(IndicatorStatus.READY,
                                context.indicatorSnapshot().results().get(indicators.getFirst().key()).status());
                        return new SignalScore(decimal("0.7", alternateScale));
                    }
                }))).evaluate(new SignalContext(VERSION, "BTCUSDT", "15m", OPEN, market, indicator), definition);
        var edge = new SignalEdgeDetector().detect(Optional.of(SignalState.RED), signal.signalState().orElseThrow());
        signal = signal.accepted(Optional.of(SignalState.RED), edge, OPEN.plus(STEP));
        var positions = new ArrayList<>(List.of(position(12, "0.005", alternateScale),
                position(11, "0.02", alternateScale)));
        if (reverse) Collections.reverse(positions);
        var config = new StrategyConfigSnapshot(CONFIG, VERSION, "v1", new StrategyConfig(),
                Optional.of(HASH), OPEN, CREATOR);
        var context = new StrategyContext(market, indicator, signal, positions,
                new PortfolioContext(BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN,
                        BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.ZERO, positions.size()),
                config, Optional.empty(), new TimeContext(OPEN.plus(STEP), OPEN.plus(STEP)), ExecutionMode.BACKTEST);
        var result = new DefaultStrategyRuntime().evaluate(context, version);
        return new Projection(RUNTIME_REVISION, indicator.status(), indicator.results().entrySet().stream()
                .map(entry -> new IndicatorFact(entry.getKey().value(), entry.getValue().status(),
                        normalize(entry.getValue().value().components()))).toList(), signal.status(),
                signal.signalState().orElseThrow(), normalize(signal.signalScore().orElseThrow().value()),
                signal.componentScores().stream().map(component -> new ComponentFact(component.key().value(),
                        normalize(component.score().value()), normalize(component.weight()),
                        normalize(component.weightedScore()))).toList(), edge,
                result.decisions().stream().map(decision -> new DecisionFact(decision.decisionType(),
                        decision.targetPositionId(), decision.reasonCodes(), decision.evidence().textFacts(),
                        normalize(decision.evidence().decimalFacts()), decision.evidence().booleanFacts())).toList());
    }

    private static IndicatorRequirement requirement(String alias, IndicatorType type, boolean reverse) {
        var parameters = new LinkedHashMap<String, IndicatorParameterValue>();
        if (reverse) parameters.put("priceField", new IndicatorParameterValue.TokenValue("CLOSE"));
        parameters.put("period", new IndicatorParameterValue.IntegerValue(2));
        if (!reverse) parameters.put("priceField", new IndicatorParameterValue.TokenValue("CLOSE"));
        return new IndicatorRequirement(alias, IndicatorDefinition.of(type, parameters, "v1"), true);
    }

    private static MarketKlineView candle(Instant at, String price, boolean alternateScale) {
        var value = decimal(price, alternateScale);
        return new MarketKlineView("BTCUSDT", "15m", at, at.plus(STEP), value, value, value,
                value, value, value, 1, value, value, MarketKlineState.CLOSED, at.plus(STEP));
    }

    private static PositionContext position(int id, String profit, boolean alternateScale) {
        var rate = decimal(profit, alternateScale);
        return new PositionContext(new UUID(0, id), VERSION, "BTCUSDT", BigDecimal.ONE,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, OPEN.minus(STEP), BigDecimal.TEN,
                decimal("0.02", alternateScale), rate, "OPEN", "FIXED_PROFIT",
                ExitProfitInput.qualified(BigDecimal.TEN, BigDecimal.TEN.multiply(rate).stripTrailingZeros(),
                        "a".repeat(64), new ExitSourceIdentity(new UUID(0, 100), new UUID(0, 101),
                                1, 2, "BACKTEST", "run:determinism", "BTCUSDT", "15m",
                                OPEN, OPEN.plus(STEP), new UUID(0, 102), new UUID(0, 103),
                                new UUID(0, 104), new UUID(0, 105))));
    }

    private static BigDecimal decimal(String value, boolean alternateScale) {
        return new BigDecimal(alternateScale ? value + (value.contains(".") ? "00" : ".00") : value);
    }

    private static BigDecimal normalize(BigDecimal value) { return value.stripTrailingZeros(); }

    private static Map<String, BigDecimal> normalize(Map<String, BigDecimal> values) {
        var sorted = new LinkedHashMap<String, BigDecimal>();
        values.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> sorted.put(entry.getKey(), normalize(entry.getValue())));
        return Collections.unmodifiableMap(sorted);
    }

    private record IndicatorFact(String key, IndicatorStatus status, Map<String, BigDecimal> values) { }
    private record ComponentFact(String key, BigDecimal score, BigDecimal weight, BigDecimal weighted) { }
    private record DecisionFact(DecisionType type, UUID targetPositionId, List<ReasonCode> reasons,
            Map<String, String> textEvidence, Map<String, BigDecimal> decimalEvidence,
            Map<String, Boolean> booleanEvidence) { }
    private record Projection(String runtimeRevision, IndicatorSnapshotStatus indicatorStatus,
            List<IndicatorFact> indicators, SignalCalculationStatus signalStatus, SignalState signalState,
            BigDecimal signalScore, List<ComponentFact> components, SignalEdge edge,
            List<DecisionFact> decisions) { }
}
