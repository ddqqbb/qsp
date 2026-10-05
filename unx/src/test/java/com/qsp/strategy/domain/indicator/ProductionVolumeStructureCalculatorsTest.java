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

class ProductionVolumeStructureCalculatorsTest {
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");
    private static final Duration STEP = Duration.ofMinutes(15);
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test void volumeMaUsesTrailingCurrentInclusiveBaseAndQuote() {
        var calc = new VolumeMaCalculator();
        var base = volumeDefinition(IndicatorType.VOLUME_MA, 2, "BASE_VOLUME");
        var quote = volumeDefinition(IndicatorType.VOLUME_MA, 2, "QUOTE_VOLUME");
        var bars = List.of(bar(0, "10", "10", "10", "1", "10", "0"),
                bar(1, "10", "10", "10", "2", "20", "0"),
                bar(2, "10", "10", "10", "4", "40", "0"));
        assertEquals(2, calc.historyRequirement(base).totalClosedBars());
        assertReason(IndicatorStatus.NOT_READY, IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context(bars.subList(0, 1)), base));
        assertNumber("1.5", calc.calculate(context(bars.subList(0, 2)), base));
        assertNumber("3", calc.calculate(context(bars), base));
        assertNumber("30", calc.calculate(context(bars), quote));
        assertNumber("1.666666666666666666666666666666666",
                calc.calculate(context(List.of(bar(0, "10", "10", "10", "1", "1", "0"),
                        bar(1, "10", "10", "10", "2.333333333333333333333333333333333", "2", "0"))), base));
        assertEquals(calc.calculate(context(bars), base), calc.calculate(context(bars), base));
        assertEquals("1", bars.getFirst().baseVolume().toPlainString());
    }

    @Test void volumeRatioExcludesCurrentAndHandlesZeroBaseline() {
        var calc = new VolumeRatioCalculator();
        var base = volumeDefinition(IndicatorType.VOLUME_RATIO, 2, "BASE_VOLUME");
        var quote = volumeDefinition(IndicatorType.VOLUME_RATIO, 2, "QUOTE_VOLUME");
        var bars = List.of(bar(0, "10", "10", "10", "1", "10", "0"),
                bar(1, "10", "10", "10", "3", "30", "0"),
                bar(2, "10", "10", "10", "8", "80", "0"));
        assertEquals(3, calc.historyRequirement(base).totalClosedBars());
        assertReason(IndicatorStatus.NOT_READY, IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context(bars.subList(0, 2)), base));
        assertNumber("4", calc.calculate(context(bars), base));
        assertNumber("4", calc.calculate(context(bars), quote));
        assertNumber("0.6666666666666666666666666666666667", calc.calculate(context(List.of(
                bar(0, "10", "10", "10", "1", "1", "0"),
                bar(1, "10", "10", "10", "2", "2", "0"),
                bar(2, "10", "10", "10", "1", "1", "0"))), base));
        assertNumber("3", calc.calculate(context(List.of(
                bar(-1, "10", "10", "10", "999", "999", "0"),
                bars.get(0), bars.get(1), bar(2, "10", "10", "10", "6", "60", "0"))), base));
        var zeros = context(List.of(bar(0, "10", "10", "10", "0", "0", "0"),
                bar(1, "10", "10", "10", "0", "0", "0"), bars.get(2)));
        assertReason(IndicatorStatus.FAILED, IndicatorFailure.DIVISION_BY_ZERO,
                calc.calculate(zeros, base));
        assertEquals(calc.calculate(context(bars), base), calc.calculate(context(bars), base));
    }

    @Test void takerBuyRatioUsesCurrentRawBaseFacts() {
        var calc = new TakerBuyRatioCalculator();
        var definition = IndicatorDefinition.of(IndicatorType.TAKER_BUY_RATIO, Map.of(), "v1");
        assertEquals(1, calc.historyRequirement(definition).totalClosedBars());
        assertReason(IndicatorStatus.NOT_READY, IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context(List.of()), definition));
        assertNumber("0.25", calc.calculate(context(List.of(bar(0, "10", "10", "10", "4", "99", "1"))), definition));
        assertNumber("0", calc.calculate(context(List.of(bar(0, "10", "10", "10", "4", "99", "0"))), definition));
        assertNumber("1", calc.calculate(context(List.of(bar(0, "10", "10", "10", "4", "99", "4"))), definition));
        assertNumber("0", calc.calculate(context(List.of(bar(0, "10", "10", "10", "0", "0", "0"))), definition));
        assertNumber("0.3333333333333333333333333333333333",
                calc.calculate(context(List.of(bar(0, "10", "10", "10", "3", "99", "1"))), definition));
        var input = context(List.of(bar(0, "10", "10", "10", "4", "99", "1")));
        assertEquals(calc.calculate(input, definition), calc.calculate(input, definition));
        assertEquals(new BigDecimal("1"), input.closedKlines().getFirst().takerBuyBaseVolume());
    }

    @Test void atrUsesPreviousCloseGapAndWilderRecurrence() {
        var calc = new AtrCalculator();
        var definition = numberDefinition(IndicatorType.ATR, "period", 2);
        var bars = List.of(bar(0, "10", "10", "10", "1", "1", "0"),
                bar(1, "11", "12", "9", "1", "1", "0"),
                bar(2, "19", "20", "18", "1", "1", "0"),
                bar(3, "7", "8", "6", "1", "1", "0"));
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertTrue(calc.historyRequirement(definition).priorCloseRequired());
        assertReason(IndicatorStatus.NOT_READY, IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context(bars.subList(0, 2)), definition));
        assertNumber("6", calc.calculate(context(bars.subList(0, 3)), definition));
        assertNumber("9.5", calc.calculate(context(bars), definition));
        assertNumber("11", calc.calculate(context(bars.subList(1, 4)), definition));
        assertNumber("3", calc.calculate(context(List.of(
                bar(0, "10", "10", "10", "1", "1", "0"),
                bar(1, "10", "12", "8", "1", "1", "0"),
                bar(2, "10", "11", "9", "1", "1", "0"))), definition));
        assertNumber("1.333333333333333333333333333333333",
                calc.calculate(context(List.of(
                        bar(0, "10", "10", "10", "1", "1", "0"),
                        bar(1, "10", "11", "10", "1", "1", "0"),
                        bar(2, "10", "11", "10", "1", "1", "0"),
                        bar(3, "10", "12", "10", "1", "1", "0"))),
                        numberDefinition(IndicatorType.ATR, "period", 3)));
        assertEquals(calc.calculate(context(bars), definition), calc.calculate(context(bars), definition));
    }

    @Test void recentHighUsesOnlyCurrentInclusiveSuffix() {
        var calc = new RecentHighCalculator();
        var definition = numberDefinition(IndicatorType.RECENT_HIGH, "lookback", 3);
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertExtremum(calc, definition, "9.123456789012345678901234567890123",
                "8", "7", "9.123456789012345678901234567890123");
        assertExtremum(calc, definition, "9", "7", "9", "8");
        assertExtremum(calc, definition, "9", "7", "8", "9");
    }

    @Test void recentLowUsesOnlyCurrentInclusiveSuffix() {
        var calc = new RecentLowCalculator();
        var definition = numberDefinition(IndicatorType.RECENT_LOW, "lookback", 3);
        assertEquals(3, calc.historyRequirement(definition).totalClosedBars());
        assertExtremum(calc, definition, "1.123456789012345678901234567890123",
                "1.123456789012345678901234567890123", "2", "3");
        assertExtremum(calc, definition, "1", "3", "1", "2");
        assertExtremum(calc, definition, "1", "3", "2", "1");
    }

    @Test void invalidParametersAndMarketFactsAreTyped() {
        var context = context(List.of(bar(0, "10", "10", "10", "1", "1", "0")));
        for (var calc : List.of(new VolumeMaCalculator(), new VolumeRatioCalculator(),
                new AtrCalculator(), new RecentHighCalculator(), new RecentLowCalculator())) {
            String key = calc.type() == IndicatorType.RECENT_HIGH || calc.type() == IndicatorType.RECENT_LOW
                    ? "lookback" : "period";
            var invalid = numberDefinition(calc.type(), key, 0);
            assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                    calc.calculate(context, invalid));
            assertThrows(InvalidIndicatorException.class, () -> calc.historyRequirement(invalid));
            assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                    calc.calculate(context, numberDefinition(calc.type(), key, -1)));
            assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                    calc.calculate(context, numberDefinition(IndicatorType.SMA, "period", 1)));
        }
        assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                new TakerBuyRatioCalculator().calculate(context,
                        numberDefinition(IndicatorType.SMA, "period", 1)));
        for (var type : List.of(IndicatorType.VOLUME_MA, IndicatorType.VOLUME_RATIO)) {
            assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                    IndicatorCalculatorRegistry.production().resolve(type).calculate(context,
                            volumeDefinition(type, 1, "TRADES")));
        }
        assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_PARAMETERS,
                new TakerBuyRatioCalculator().calculate(context,
                        numberDefinition(IndicatorType.TAKER_BUY_RATIO, "period", 1)));
        assertReason(IndicatorStatus.FAILED, IndicatorFailure.INVALID_MARKET_INPUT,
                new TakerBuyRatioCalculator().calculate(
                        context(List.of(bar(0, "10", "10", "10", "1", "1", "2"))),
                        IndicatorDefinition.of(IndicatorType.TAKER_BUY_RATIO, Map.of(), "v1")));
    }

    @Test void allElevenProductionCalculatorsReachEngineSnapshot() {
        var registry = IndicatorCalculatorRegistry.production();
        var definitions = List.of(
                numberDefinition(IndicatorType.EMA, "period", 1),
                numberDefinition(IndicatorType.SMA, "period", 1),
                numberDefinition(IndicatorType.RSI, "period", 1),
                IndicatorDefinition.of(IndicatorType.MACD, Map.of(
                        "fastPeriod", new IndicatorParameterValue.IntegerValue(1),
                        "slowPeriod", new IndicatorParameterValue.IntegerValue(2),
                        "signalPeriod", new IndicatorParameterValue.IntegerValue(1)), "v1"),
                volumeDefinition(IndicatorType.VOLUME_MA, 1, "BASE_VOLUME"),
                volumeDefinition(IndicatorType.VOLUME_RATIO, 1, "QUOTE_VOLUME"),
                IndicatorDefinition.of(IndicatorType.TAKER_BUY_RATIO, Map.of(), "v1"),
                numberDefinition(IndicatorType.ATR, "period", 1),
                numberDefinition(IndicatorType.RECENT_HIGH, "lookback", 1),
                numberDefinition(IndicatorType.RECENT_LOW, "lookback", 1),
                numberDefinition(IndicatorType.PRICE_CHANGE, "lookback", 1));
        var requirements = new ArrayList<IndicatorRequirement>();
        for (int i = 0; i < definitions.size(); i++) {
            var definition = definitions.get(i);
            assertEquals(definition.type(), registry.resolve(definition.type()).type());
            requirements.add(new IndicatorRequirement("calc." + (char) ('a' + i), definition, true));
        }
        var input = context(List.of(bar(0, "10", "10", "10", "1", "1", "0"),
                bar(1, "11", "11", "11", "2", "2", "1")));
        var original = List.copyOf(input.closedKlines());
        var snapshot = new DefaultIndicatorEngine(registry).calculate(input, requirements);
        assertEquals(11, snapshot.results().size());
        assertEquals(IndicatorSnapshotStatus.READY, snapshot.status());
        assertEquals(original, input.closedKlines());
    }

    private static void assertExtremum(IndicatorCalculator calc, IndicatorDefinition definition,
            String expected, String first, String middle, String current) {
        var bars = List.of(bar(0, "10", "100", "0.5", "1", "1", "0"),
                extremeBar(1, first), extremeBar(2, middle), extremeBar(3, current));
        assertReason(IndicatorStatus.NOT_READY, IndicatorFailure.INSUFFICIENT_HISTORY,
                calc.calculate(context(bars.subList(1, 3)), definition));
        assertNumber(expected, calc.calculate(context(bars.subList(1, 4)), definition));
        assertNumber(expected, calc.calculate(context(bars), definition));
        assertEquals(calc.calculate(context(bars), definition), calc.calculate(context(bars), definition));
        assertEquals("100", bars.getFirst().highPrice().toPlainString());
    }

    private static MarketKlineView extremeBar(int index, String value) {
        return bar(index, value, value, value, "1", "1", "0");
    }

    private static IndicatorDefinition volumeDefinition(IndicatorType type, int period, String field) {
        return IndicatorDefinition.of(type, Map.of("period", new IndicatorParameterValue.IntegerValue(period),
                "volumeField", new IndicatorParameterValue.TokenValue(field)), "v1");
    }

    private static IndicatorDefinition numberDefinition(IndicatorType type, String key, int number) {
        return IndicatorDefinition.of(type, Map.of(key, new IndicatorParameterValue.IntegerValue(number)), "v1");
    }

    private static void assertReason(IndicatorStatus status, IndicatorFailure reason, IndicatorResult result) {
        assertEquals(status, result.status());
        assertEquals(reason, result.reason());
    }

    private static void assertNumber(String expected, IndicatorResult result) {
        assertEquals(IndicatorStatus.READY, result.status());
        assertEquals(0, new BigDecimal(expected).compareTo(result.value().components().get("value")),
                () -> String.valueOf(result.value()));
    }

    private static IndicatorContext context(List<MarketKlineView> bars) {
        return new IndicatorContext(VERSION, "BTCUSDT", "15m",
                bars.isEmpty() ? START : bars.getLast().openTime(), STEP, new ArrayList<>(bars));
    }

    private static MarketKlineView bar(int index, String close, String high, String low,
            String baseVolume, String quoteVolume, String takerBuy) {
        var at = START.plus(STEP.multipliedBy(index));
        return new MarketKlineView("BTCUSDT", "15m", at, at.plus(STEP),
                new BigDecimal(close), new BigDecimal(high), new BigDecimal(low), new BigDecimal(close),
                new BigDecimal(baseVolume), new BigDecimal(quoteVolume), 0,
                new BigDecimal(takerBuy), BigDecimal.ZERO, MarketKlineState.CLOSED, at.plus(STEP));
    }
}
