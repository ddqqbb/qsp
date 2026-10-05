package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductionPriceCalculatorsTest {
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test void emaSeedAndRecursiveUpdates() {
        var calc = new EmaCalculator();
        var definition = definition(IndicatorType.EMA, "period", 3);
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertNumber("2", calc.calculate(context("1", "2", "3"), definition), "value");
        assertNumber("3", calc.calculate(context("1", "2", "3", "4"), definition), "value");
        assertNumber("4", calc.calculate(context("1", "2", "3", "4", "5"), definition), "value");
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context("1", "2"), definition).reason());
        assertNumber("1.000000000000000000000000000000001", calc.calculate(
                context("1", "1.000000000000000000000000000000002"),
                definition(IndicatorType.EMA, "period", 2)), "value");
    }

    @Test void smaUsesTrailingWindow() {
        var calc = new SmaCalculator();
        var definition = definition(IndicatorType.SMA, "period", 3);
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertNumber("2", calc.calculate(context("1", "2", "3"), definition), "value");
        assertNumber("3", calc.calculate(context("1", "2", "3", "4"), definition), "value");
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context("1", "2"), definition).reason());
    }

    @Test void rsiWilderInitializationSmoothingAndZeroEdges() {
        var calc = new RsiCalculator();
        var definition = definition(IndicatorType.RSI, "period", 3);
        assertEquals(4, calc.historyRequirement(definition).totalClosedBars());
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context("10", "11", "10"), definition).reason());
        assertNumber("75", calc.calculate(context("10", "11", "10", "12"), definition), "value");
        var updated = calc.calculate(context("10", "11", "10", "12", "11"), definition);
        assertNumber("54.54545454545454545454545454545454", updated, "value");
        assertNumber("100", calc.calculate(context("1", "2", "3", "4"), definition), "value");
        assertNumber("0", calc.calculate(context("4", "3", "2", "1"), definition), "value");
        assertNumber("50", calc.calculate(context("2", "2", "2", "2"), definition), "value");
    }

    @Test void macdFirstReadyAndNamedComponents() {
        var calc = new MacdCalculator();
        var definition = IndicatorDefinition.of(IndicatorType.MACD, Map.of(
                "fastPeriod", integer(2), "slowPeriod", integer(3), "signalPeriod", integer(2)), "v1");
        assertEquals(4, calc.historyRequirement(definition).totalClosedBars());
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context("1", "2", "3"), definition).reason());
        var result = calc.calculate(context("1", "2", "3", "4"), definition);
        assertNumber("0.5", result, "macd");
        assertNumber("0.5", result, "signal");
        assertNumber("0", result, "histogram");
        assertEquals(3, result.value().components().size());
        var continued = calc.calculate(context("1", "2", "3", "4", "6"), definition);
        assertEquals(IndicatorStatus.READY, continued.status());
        assertTrue(continued.value().components().get("histogram").signum() > 0);
    }

    @Test void priceChangeIndexAndInvalidBaseline() {
        var calc = new PriceChangeCalculator();
        var definition = definition(IndicatorType.PRICE_CHANGE, "lookback", 2);
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context("100", "110"), definition).reason());
        assertNumber("0.2", calc.calculate(context("100", "110", "120"), definition), "value");
        assertNumber("-0.2", calc.calculate(context("100", "90", "80"), definition), "value");
        assertNumber("0", calc.calculate(context("100", "90", "100"), definition), "value");
        assertEquals(IndicatorFailure.INVALID_MARKET_INPUT,
                calc.calculate(context("0", "1", "2"), definition).reason());
    }

    @Test void commonContractAndProductionRegistryIntegration() {
        var registry = IndicatorCalculatorRegistry.production();
        var definitions = List.of(
                definition(IndicatorType.EMA, "period", 2),
                definition(IndicatorType.SMA, "period", 2),
                definition(IndicatorType.RSI, "period", 2),
                IndicatorDefinition.of(IndicatorType.MACD, Map.of(
                        "fastPeriod", integer(1), "slowPeriod", integer(2), "signalPeriod", integer(2)), "v1"),
                definition(IndicatorType.PRICE_CHANGE, "lookback", 1));
        var requirements = new ArrayList<IndicatorRequirement>();
        for (int i = 0; i < definitions.size(); i++) {
            assertEquals(definitions.get(i).type(), registry.resolve(definitions.get(i).type()).type());
            requirements.add(new IndicatorRequirement("indicator." + "abcde".charAt(i), definitions.get(i), true));
        }
        requirements.add(new IndicatorRequirement("duplicate", definitions.getFirst(), false));
        var context = context("1", "2", "3");
        var before = List.copyOf(context.closedKlines());
        var engine = new DefaultIndicatorEngine(registry);
        var snapshot = engine.calculate(context, requirements);
        assertEquals(IndicatorSnapshotStatus.READY, snapshot.status());
        assertEquals(5, snapshot.results().size());
        assertEquals(snapshot, engine.calculate(context, requirements));
        assertEquals(before, context.closedKlines());
        for (var type : IndicatorType.values()) assertEquals(type, registry.resolve(type).type());
        for (var calculator : List.of(new EmaCalculator(), new SmaCalculator(), new RsiCalculator(),
                new MacdCalculator(), new PriceChangeCalculator())) {
            var wrong = definitions.stream().filter(d -> d.type() != calculator.type()).findFirst().orElseThrow();
            assertEquals(IndicatorFailure.INVALID_PARAMETERS, calculator.calculate(context, wrong).reason());
            assertEquals(IndicatorFailure.INVALID_PARAMETERS,
                    calculator.calculate(context, IndicatorDefinition.of(calculator.type(),
                            Map.of("unsupported", integer(1)), "v1")).reason());
        }
        assertEquals(IndicatorFailure.INVALID_PARAMETERS,
                new EmaCalculator().calculate(context, definition(IndicatorType.EMA, "period", 0)).reason());
        assertEquals(IndicatorFailure.INVALID_PARAMETERS,
                new EmaCalculator().calculate(context, IndicatorDefinition.of(IndicatorType.EMA,
                        Map.of("period", integer(2), "priceField", new IndicatorParameterValue.TokenValue("OPEN")),
                        "v1")).reason());
        var future = new IndicatorContext(VERSION, "BTCUSDT", "15m", START, STEP, context.closedKlines());
        assertEquals(IndicatorFailure.INVALID_MARKET_INPUT,
                new EmaCalculator().calculate(future, definitions.getFirst()).reason());
        assertThrows(InvalidIndicatorException.class, () -> engine.calculate(future, requirements));
        var olderGapBars = new ArrayList<>(context.closedKlines());
        var first = olderGapBars.getFirst();
        olderGapBars.set(0, new MarketKlineView("BTCUSDT", "15m", START.minus(STEP), START,
                first.openPrice(), first.highPrice(), first.lowPrice(), first.closePrice(),
                first.baseVolume(), first.quoteVolume(), first.tradeCount(),
                first.takerBuyBaseVolume(), first.takerBuyQuoteVolume(), MarketKlineState.CLOSED, START));
        var olderGap = new IndicatorContext(VERSION, "BTCUSDT", "15m", context.asOfKlineOpenTime(),
                STEP, olderGapBars);
        assertEquals(IndicatorStatus.READY,
                new SmaCalculator().calculate(olderGap, definitions.get(1)).status());
        assertEquals(IndicatorStatus.READY,
                new PriceChangeCalculator().calculate(olderGap, definitions.get(4)).status());
        assertEquals(IndicatorFailure.INVALID_MARKET_INPUT,
                new EmaCalculator().calculate(olderGap, definitions.getFirst()).reason());
        assertEquals(IndicatorFailure.INVALID_PARAMETERS, new PriceChangeCalculator().calculate(context,
                definition(IndicatorType.PRICE_CHANGE, "lookback", -1)).reason());
        assertEquals(IndicatorFailure.INVALID_PARAMETERS, new RsiCalculator().calculate(context,
                definition(IndicatorType.RSI, "period", 0)).reason());
        assertEquals(IndicatorFailure.INVALID_PARAMETERS, new SmaCalculator().calculate(context,
                definition(IndicatorType.SMA, "period", 0)).reason());
        for (long[] periods : List.of(new long[]{0, 3, 2}, new long[]{2, 2, 2},
                new long[]{3, 2, 2}, new long[]{1, 2, 0})) {
            var invalidMacd = IndicatorDefinition.of(IndicatorType.MACD, Map.of(
                    "fastPeriod", integer(periods[0]), "slowPeriod", integer(periods[1]),
                    "signalPeriod", integer(periods[2])), "v1");
            assertEquals(IndicatorFailure.INVALID_PARAMETERS,
                    new MacdCalculator().calculate(context, invalidMacd).reason());
        }
    }

    private static IndicatorDefinition definition(IndicatorType type, String name, long value) {
        return IndicatorDefinition.of(type, Map.of(name, integer(value)), "v1");
    }
    private static IndicatorParameterValue.IntegerValue integer(long value) {
        return new IndicatorParameterValue.IntegerValue(value);
    }
    private static void assertNumber(String expected, IndicatorResult result, String component) {
        assertEquals(IndicatorStatus.READY, result.status());
        assertEquals(0, new BigDecimal(expected).compareTo(result.value().components().get(component)),
                () -> component + " = " + result.value().components().get(component));
    }
    private static IndicatorContext context(String... closes) {
        var bars = new ArrayList<MarketKlineView>();
        for (int i = 0; i < closes.length; i++) {
            var at = START.plus(STEP.multipliedBy(i));
            var close = new BigDecimal(closes[i]);
            var one = BigDecimal.ONE;
            bars.add(new MarketKlineView("BTCUSDT", "15m", at, at.plus(STEP), close, close, close,
                    close, one, one, 1, one, one, MarketKlineState.CLOSED, at.plus(STEP)));
        }
        return new IndicatorContext(VERSION, "BTCUSDT", "15m",
                START.plus(STEP.multipliedBy(closes.length - 1L)), STEP, bars);
    }
}
