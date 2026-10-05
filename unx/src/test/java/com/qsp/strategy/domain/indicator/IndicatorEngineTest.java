package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndicatorEngineTest {
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant T = Instant.parse("2026-01-01T01:00:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);

    @Test void deduplicatesDefinitionsAndProducesCanonicalSnapshot() {
        var calculator = new Fake(IndicatorType.EMA, 2, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)));
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)));
        var a = req("a", IndicatorType.EMA, 9, true);
        var b = req("b", IndicatorType.EMA, 9, false);
        var c = req("c", IndicatorType.EMA, 21, true);
        var context = context(List.of(bar(T.minus(STEP), MarketKlineState.CLOSED), bar(T, MarketKlineState.CLOSED)));
        var first = engine.calculate(context, List.of(c, b, a));
        assertEquals(2, calculator.calls.get());
        assertEquals(2, first.results().size());
        assertEquals(IndicatorSnapshotStatus.READY, first.status());
        assertEquals(first, engine.calculate(context, List.of(a, c, b)));
        assertEquals(List.of(a.definition().key(), c.definition().key()).stream().sorted().toList(),
                new ArrayList<>(first.results().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> first.results().clear());
        assertReason(InvalidIndicatorException.Reason.INVALID_REQUIREMENTS,
                () -> engine.calculate(context, List.of(a, a)));
        assertReason(InvalidIndicatorException.Reason.INVALID_REQUIREMENTS,
                () -> engine.calculate(context, List.of(a, req("a", IndicatorType.EMA, 21, true))));
    }

    @Test void validatesStructureBeforeAnyCalculatorRuns() {
        var calculator = new Fake(IndicatorType.EMA, 1, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)));
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)));
        var requirement = List.of(req("a", IndicatorType.EMA, 9, true));
        var older = bar(T.minus(STEP), MarketKlineState.CLOSED);
        var current = bar(T, MarketKlineState.CLOSED);
        assertReason(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT,
                () -> context(List.of(bar(T, MarketKlineState.OPEN))));
        for (var invalid : List.of(List.of(current, older), List.of(current, current),
                List.of(bar(T.plus(STEP), MarketKlineState.CLOSED)),
                List.of(bar("ETHUSDT", "15m", T)), List.of(bar("BTCUSDT", "1h", T)))) {
            assertReason(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT,
                    () -> engine.calculate(context(invalid), requirement));
        }
        assertEquals(0, calculator.calls.get());
    }

    @Test void checksOnlyRequiredSuffixAndNeverCalculatesAcrossGap() {
        var calculator = new Fake(IndicatorType.EMA, 2, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)));
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)));
        var requirement = List.of(req("a", IndicatorType.EMA, 9, true));
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                only(engine.calculate(context(List.of(bar(T, MarketKlineState.CLOSED))), requirement)).reason());
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                only(engine.calculate(context(List.of(bar(T.minus(STEP), MarketKlineState.CLOSED))), requirement)).reason());
        var gap = engine.calculate(context(List.of(bar(T.minus(STEP.multipliedBy(2)), MarketKlineState.CLOSED),
                bar(T, MarketKlineState.CLOSED))), requirement);
        assertEquals(IndicatorSnapshotStatus.NOT_READY, gap.status());
        assertEquals(IndicatorFailure.INVALID_MARKET_INPUT, only(gap).reason());
        assertEquals(0, calculator.calls.get());
        var outside = engine.calculate(context(List.of(bar(T.minus(STEP.multipliedBy(4)), MarketKlineState.CLOSED),
                bar(T.minus(STEP), MarketKlineState.CLOSED), bar(T, MarketKlineState.CLOSED))), requirement);
        assertEquals(IndicatorSnapshotStatus.READY, outside.status());
        assertEquals(1, calculator.calls.get());
    }

    @Test void aggregatePrecedenceAndFailureIsolation() {
        var ready = new Fake(IndicatorType.EMA, 1, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)));
        var notReady = new Fake(IndicatorType.SMA, 1,
                IndicatorResult.notReady(IndicatorFailure.INSUFFICIENT_HISTORY, "test"));
        var failed = new Fake(IndicatorType.RSI, 1,
                IndicatorResult.failed(IndicatorFailure.INVALID_PARAMETERS, "test"));
        var thrown = new Fake(IndicatorType.MACD, 1, null);
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(ready, notReady, failed, thrown)));
        var input = context(List.of(bar(T, MarketKlineState.CLOSED)));
        var a = req("a", IndicatorType.EMA, 1, true);
        var b = req("b", IndicatorType.SMA, 1, true);
        var c = req("c", IndicatorType.RSI, 1, true);
        var d = req("d", IndicatorType.MACD, 1, false);
        assertEquals(IndicatorSnapshotStatus.NOT_READY, engine.calculate(input, List.of(a, b)).status());
        assertEquals(IndicatorSnapshotStatus.FAILED, engine.calculate(input, List.of(a, b, c)).status());
        var optional = engine.calculate(input, List.of(a, d));
        assertEquals(IndicatorSnapshotStatus.PARTIALLY_READY, optional.status());
        assertEquals(IndicatorFailure.CALCULATION_FAILED, optional.results().get(d.definition().key()).reason());
        assertEquals(IndicatorSnapshotStatus.READY, engine.calculate(input, List.of(a)).status());
        assertEquals(IndicatorSnapshotStatus.READY, engine.calculate(input, List.of()).status());
        assertTrue(engine.calculate(input, List.of()).results().isEmpty());
        var unsupported = req("e", IndicatorType.ATR, 1, true);
        assertEquals(IndicatorSnapshotStatus.FAILED, engine.calculate(input, List.of(unsupported)).status());
        assertEquals(IndicatorFailure.UNSUPPORTED_INDICATOR,
                only(engine.calculate(input, List.of(unsupported))).reason());
        assertEquals(IndicatorSnapshotStatus.PARTIALLY_READY,
                engine.calculate(input, List.of(a, req("e", IndicatorType.ATR, 1, false))).status());
    }

    @Test void priorCloseIsIncludedAndErrorPropagates() {
        var calculator = new Fake(IndicatorType.EMA, 1, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE))) {
            @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
                return new HistoryRequirement(1, true);
            }
        };
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)));
        var requirement = List.of(req("a", IndicatorType.EMA, 9, true));
        assertEquals(IndicatorSnapshotStatus.NOT_READY,
                engine.calculate(context(List.of(bar(T, MarketKlineState.CLOSED))), requirement).status());
        assertEquals(IndicatorSnapshotStatus.READY, engine.calculate(context(List.of(
                bar(T.minus(STEP), MarketKlineState.CLOSED), bar(T, MarketKlineState.CLOSED))), requirement).status());
        var fatal = new Fake(IndicatorType.SMA, 1, null) {
            @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
                throw new AssertionError("fatal");
            }
        };
        assertThrows(AssertionError.class, () -> new DefaultIndicatorEngine(
                new IndicatorCalculatorRegistry(List.of(fatal))).calculate(
                        context(List.of(bar(T, MarketKlineState.CLOSED))),
                        List.of(req("b", IndicatorType.SMA, 1, true))));
    }

    @Test void precisionPolicyIsStable() {
        assertEquals(new MathContext(34, RoundingMode.HALF_EVEN), IndicatorPrecision.MATH_CONTEXT);
        assertSame(RoundingMode.HALF_EVEN, IndicatorPrecision.ROUNDING_MODE);
    }

    @Test void observerFailureCannotChangeBusinessResult() {
        var calculator = new Fake(IndicatorType.EMA, 1,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)));
        IndicatorObservation broken = (context, definition, result, nanos, cause) -> {
            throw new IllegalStateException("metric unavailable");
        };
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)), broken);
        assertEquals(IndicatorSnapshotStatus.READY, engine.calculate(
                context(List.of(bar(T, MarketKlineState.CLOSED))),
                List.of(req("a", IndicatorType.EMA, 9, true))).status());
    }

    private static IndicatorResult only(IndicatorSnapshot snapshot) { return snapshot.results().values().iterator().next(); }
    private static IndicatorRequirement req(String alias, IndicatorType type, int period, boolean required) {
        return new IndicatorRequirement(alias, IndicatorDefinition.of(type,
                Map.of("period", new IndicatorParameterValue.IntegerValue(period)), "v1"), required);
    }
    private static IndicatorContext context(List<MarketKlineView> bars) {
        return new IndicatorContext(VERSION, "BTCUSDT", "15m", T, STEP, bars);
    }
    private static MarketKlineView bar(Instant at, MarketKlineState state) {
        var one = BigDecimal.ONE;
        return new MarketKlineView("BTCUSDT", "15m", at, at.plus(STEP), one, one, one,
                one, one, one, 1, one, one, state, at.plus(STEP));
    }
    private static MarketKlineView bar(String symbol, String interval, Instant at) {
        var one = BigDecimal.ONE;
        return new MarketKlineView(symbol, interval, at, at.plus(STEP), one, one, one,
                one, one, one, 1, one, one, MarketKlineState.CLOSED, at.plus(STEP));
    }
    private static void assertReason(InvalidIndicatorException.Reason reason,
            org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(InvalidIndicatorException.class, action).reason());
    }

    private static class Fake implements IndicatorCalculator {
        final IndicatorType type;
        final int bars;
        final IndicatorResult response;
        final AtomicInteger calls = new AtomicInteger();
        Fake(IndicatorType type, int bars, IndicatorResult response) {
            this.type = type; this.bars = bars; this.response = response;
        }
        public IndicatorType type() { return type; }
        public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
            return new HistoryRequirement(bars, false);
        }
        public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
            calls.incrementAndGet();
            if (response == null) throw new IllegalStateException("controlled failure");
            return response;
        }
    }
}
