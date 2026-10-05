package com.qsp.strategy.domain.signal;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.api.MarketSnapshot;
import com.qsp.strategy.domain.indicator.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignalEngineTest {
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant OPEN = Instant.parse("2026-01-01T00:00:00Z");
    private static final IndicatorDefinition FAST = IndicatorDefinition.of(IndicatorType.EMA,
            Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1");
    private static final IndicatorDefinition SLOW = IndicatorDefinition.of(IndicatorType.EMA,
            Map.of("period", new IndicatorParameterValue.IntegerValue(21)), "v1");

    @Test void exactEnumsAndScores() {
        assertEquals(List.of("GREEN", "RED", "NEUTRAL"), Arrays.stream(SignalState.values()).map(Enum::name).toList());
        assertEquals(List.of("READY", "NOT_READY", "FAILED"),
                Arrays.stream(SignalCalculationStatus.values()).map(Enum::name).toList());
        assertEquals(new SignalScore(new BigDecimal("0.5")), new SignalScore(new BigDecimal("0.50")));
        assertEquals(new SignalScore(BigDecimal.ONE), new SignalScore(new BigDecimal("1.0")));
        assertReason(InvalidSignalException.Reason.INVALID_SCORE, () -> new SignalScore(new BigDecimal("1.4")));
        assertReason(InvalidSignalException.Reason.INVALID_SCORE, () -> new SignalScore(new BigDecimal("-1.2")));
        assertEquals(new ComponentKey("buyPressure"), new ComponentKey("buypressure"));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION, () -> new ComponentKey(" "));
    }

    @Test void definitionValidationAndCanonicalOrdering() {
        var a = component("z", "0.3", "trend.slow");
        var b = component("a", "0.7", "trend.fast");
        var definition = definition(List.of(a, b));
        assertEquals(List.of(new ComponentKey("a"), new ComponentKey("z")),
                definition.components().stream().map(ComponentDefinition::key).toList());
        assertEquals(List.of("trend.fast", "trend.slow"),
                definition.indicatorRequirements().stream().map(IndicatorRequirement::alias).toList());
        assertEquals(definition, definition(List.of(b, a)));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> definition(List.of(component("a", "0.3", "trend.fast"))));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> definition(List.of(a, a, b)));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> component("a", "-0.1", "trend.fast"));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> new SignalDefinition("v1", requirements(), List.of(b, a), BigDecimal.ZERO, BigDecimal.ZERO));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> new SignalDefinition("v1", requirements(), List.of(b, a), new BigDecimal("1.1"), BigDecimal.ZERO));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> new SignalDefinition("v1", requirements(), List.of(b, a), BigDecimal.ZERO, new BigDecimal("-1.1")));
        assertReason(InvalidSignalException.Reason.INVALID_DEFINITION,
                () -> new SignalDefinition("v1", requirements(), List.of(
                        component("a", "1", "missing")), BigDecimal.ZERO, BigDecimal.ONE.negate()));
    }

    @Test void registryAndDeterministicThresholds() {
        var registry = new SignalComponentEvaluatorRegistry(List.of(evaluator("fixed", "0.6")));
        assertReason(InvalidSignalException.Reason.DUPLICATE_EVALUATOR,
                () -> new SignalComponentEvaluatorRegistry(List.of(evaluator("fixed", "0"), evaluator("fixed", "1"))));
        assertReason(InvalidSignalException.Reason.UNSUPPORTED_EVALUATOR, () -> registry.require("missing"));
        var engine = new DefaultSignalEngine(registry);
        var definition = definition(List.of(component("z", "0.3", "trend.slow"),
                component("a", "0.7", "trend.fast")));
        var input = context(results(IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.TEN))));
        var green = engine.evaluate(input, definition);
        assertEquals(SignalCalculationStatus.READY, green.status());
        assertEquals(SignalState.GREEN, green.signalState().orElseThrow());
        assertEquals(new SignalScore(new BigDecimal("0.6")), green.signalScore().orElseThrow());
        assertEquals(new BigDecimal("0.42"), green.componentScores().getFirst().weightedScore());
        assertEquals(List.of("trend.fast", "trend.slow"),
                green.evidence().indicatorReferences().stream().map(IndicatorReference::alias).toList());
        assertEquals(green, engine.evaluate(input, definition(List.of(
                component("a", "0.7", "trend.fast"), component("z", "0.3", "trend.slow")))));
        assertTrue(green.previousSignalState().isEmpty());
        assertTrue(green.signalEdge().isEmpty());
        assertTrue(green.definitionHash().isEmpty());
        assertTrue(green.calculatedAt().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> green.componentScores().clear());
        assertThrows(UnsupportedOperationException.class, () -> green.evidence().indicatorReferences().clear());
        assertEquals(SignalState.RED, new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(
                List.of(evaluator("fixed", "-0.6")))).evaluate(input, definition).signalState().orElseThrow());
        assertEquals(SignalState.NEUTRAL, new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(
                List.of(evaluator("fixed", "0")))).evaluate(input, definition).signalState().orElseThrow());
    }

    @Test void requiredInputStatusAndEvaluatorFailureNeverBecomeNeutral() {
        var definition = definition(List.of(component("a", "1", "trend.fast")));
        var ready = IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE));
        var engine = new DefaultSignalEngine(new SignalComponentEvaluatorRegistry(List.of(evaluator("fixed", "0"))));
        var missing = engine.evaluate(context(Map.of()), definition);
        assertEquals(SignalCalculationStatus.NOT_READY, missing.status());
        assertEquals(SignalFailure.MISSING_REQUIRED_INDICATOR, missing.evidence().failure().orElseThrow());
        assertTrue(missing.signalState().isEmpty());
        assertTrue(missing.signalScore().isEmpty());
        var notReady = engine.evaluate(context(Map.of(FAST.key(), IndicatorResult.notReady(
                IndicatorFailure.INSUFFICIENT_HISTORY, "short"))), definition);
        assertEquals(SignalCalculationStatus.NOT_READY, notReady.status());
        assertEquals(SignalFailure.REQUIRED_INDICATOR_NOT_READY, notReady.evidence().failure().orElseThrow());
        var failed = engine.evaluate(context(Map.of(FAST.key(), IndicatorResult.failed(
                IndicatorFailure.CALCULATION_FAILED, "bad"))), definition);
        assertEquals(SignalCalculationStatus.FAILED, failed.status());
        assertEquals(SignalFailure.REQUIRED_INDICATOR_FAILED, failed.evidence().failure().orElseThrow());
        assertEquals(SignalFailure.UNSUPPORTED_EVALUATOR, new DefaultSignalEngine(
                new SignalComponentEvaluatorRegistry(List.of())).evaluate(context(Map.of(FAST.key(), ready)),
                definition).evidence().failure().orElseThrow());
        assertEquals(SignalFailure.INVALID_COMPONENT_SCORE, new DefaultSignalEngine(
                new SignalComponentEvaluatorRegistry(List.of(evaluator("fixed", "1.4"))))
                .evaluate(context(Map.of(FAST.key(), ready)), definition).evidence().failure().orElseThrow());
        SignalComponentEvaluator broken = new SignalComponentEvaluator() {
            public String evaluatorId() { return "fixed"; }
            public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> indicators) { throw new IllegalStateException("broken"); }
        };
        assertEquals(SignalFailure.EVALUATOR_FAILED, new DefaultSignalEngine(
                new SignalComponentEvaluatorRegistry(List.of(broken)))
                .evaluate(context(Map.of(FAST.key(), ready)), definition).evidence().failure().orElseThrow());
    }

    @Test void contextRequiresExactFrozenScopeAndTime() {
        var input = context(Map.of());
        assertReason(InvalidSignalException.Reason.INVALID_CONTEXT, () -> new SignalContext(VERSION,
                "ETHUSDT", "15m", OPEN, input.marketSnapshot(), input.indicatorSnapshot()));
        assertReason(InvalidSignalException.Reason.INVALID_CONTEXT, () -> new SignalContext(VERSION,
                "BTCUSDT", "15m", OPEN.plusSeconds(1), input.marketSnapshot(), input.indicatorSnapshot()));
        assertReason(InvalidSignalException.Reason.INVALID_CONTEXT, () -> new SignalContext(UUID.randomUUID(),
                "BTCUSDT", "15m", OPEN, input.marketSnapshot(), input.indicatorSnapshot()));
    }

    private static ComponentDefinition component(String key, String weight, String alias) {
        return new ComponentDefinition(new ComponentKey(key), "fixed", new BigDecimal(weight), List.of(alias));
    }

    private static List<IndicatorRequirement> requirements() {
        return List.of(new IndicatorRequirement("trend.slow", SLOW, true),
                new IndicatorRequirement("trend.fast", FAST, true));
    }

    private static SignalDefinition definition(List<ComponentDefinition> components) {
        return new SignalDefinition("v1", requirements(), components,
                new BigDecimal("0.6"), new BigDecimal("-0.6"));
    }

    private static SignalComponentEvaluator evaluator(String id, String score) {
        return new SignalComponentEvaluator() {
            public String evaluatorId() { return id; }
            public SignalScore evaluate(SignalContext context, ComponentDefinition definition,
                    List<IndicatorReference> indicators) { return new SignalScore(new BigDecimal(score)); }
        };
    }

    private static Map<IndicatorKey, IndicatorResult> results(IndicatorResult fast, IndicatorResult slow) {
        var map = new HashMap<IndicatorKey, IndicatorResult>();
        map.put(SLOW.key(), slow);
        map.put(FAST.key(), fast);
        return map;
    }

    private static SignalContext context(Map<IndicatorKey, IndicatorResult> results) {
        var one = BigDecimal.ONE;
        var market = new MarketSnapshot(new MarketKlineView("BTCUSDT", "15m", OPEN,
                OPEN.plusSeconds(900), one, one, one, one, one, one, 1, one, one,
                MarketKlineState.CLOSED, OPEN.plusSeconds(900)), MarketReadiness.READY);
        var indicator = new IndicatorSnapshot(VERSION, "BTCUSDT", "15m", OPEN,
                IndicatorSnapshotStatus.READY, results);
        return new SignalContext(VERSION, "BTCUSDT", "15m", OPEN, market, indicator);
    }

    private static void assertReason(InvalidSignalException.Reason expected,
            org.junit.jupiter.api.function.Executable action) {
        assertEquals(expected, assertThrows(InvalidSignalException.class, action).reason());
    }
}
