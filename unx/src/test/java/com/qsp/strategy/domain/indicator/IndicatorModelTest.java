package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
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

class IndicatorModelTest {
    @Test void canonicalTypesAndStates() {
        assertEquals(List.of("EMA", "SMA", "RSI", "MACD", "VOLUME_MA", "VOLUME_RATIO",
                "TAKER_BUY_RATIO", "ATR", "RECENT_HIGH", "RECENT_LOW", "PRICE_CHANGE"),
                Arrays.stream(IndicatorType.values()).map(Enum::name).toList());
        assertEquals(List.of("READY", "NOT_READY", "FAILED"),
                Arrays.stream(IndicatorStatus.values()).map(Enum::name).toList());
    }

    @Test void keyDefinitionAndRequirementsAreStable() {
        assertEquals(new IndicatorKey("trend.fast"), new IndicatorKey("trend.fast"));
        assertThrows(IllegalArgumentException.class, () -> new IndicatorKey(" "));
        assertThrows(IllegalArgumentException.class, () -> new IndicatorKey(null));
        var source = new HashMap<String, IndicatorParameterValue>();
        source.put("priceField", new IndicatorParameterValue.TokenValue("CLOSE"));
        source.put("period", new IndicatorParameterValue.IntegerValue(9));
        var fast = IndicatorDefinition.of(IndicatorType.EMA, source, "indicator.v1");
        var reversed = Map.<String, IndicatorParameterValue>of("period",
                new IndicatorParameterValue.IntegerValue(9), "priceField",
                new IndicatorParameterValue.TokenValue("CLOSE"));
        assertEquals(fast, IndicatorDefinition.of(IndicatorType.EMA, reversed, "indicator.v1"));
        source.put("period", new IndicatorParameterValue.IntegerValue(21));
        assertEquals(new IndicatorParameterValue.IntegerValue(9), fast.parameters().get("period"));
        assertEquals(List.of("period", "priceField"), new ArrayList<>(fast.parameters().keySet()));
        assertThrows(UnsupportedOperationException.class, () ->
                fast.parameters().put("extra", new IndicatorParameterValue.BooleanValue(true)));
        var slow = IndicatorDefinition.of(IndicatorType.EMA, source, "indicator.v1");
        assertNotEquals(fast.key(), slow.key());
        assertEquals("indicator.v1", fast.schemaVersion());
        assertEquals(IndicatorKey.of(IndicatorType.EMA, reversed), fast.key());
        assertTrue(new IndicatorRequirement("trend.fast", fast, true).required());
        assertFalse(new IndicatorRequirement("trend.slow", slow, false).required());
        assertEquals(fast, new IndicatorRequirement("trend.fast", fast, true).definition());
        assertEquals(new IndicatorRequirement("trend.fast", fast, true).definition().key(),
                new IndicatorRequirement("trend.alternate", fast, false).definition().key());
        assertEquals(new IndicatorParameterValue.DecimalValue(new BigDecimal("1.0")),
                new IndicatorParameterValue.DecimalValue(new BigDecimal("1.00")));
    }

    @Test void resultAndSnapshotRemainTypedAndImmutable() {
        var scalar = IndicatorResult.ready(IndicatorValue.scalar(new BigDecimal("1.25")));
        assertEquals(new BigDecimal("1.25"), scalar.value().components().get("value"));
        var components = new HashMap<String, BigDecimal>();
        components.put("signal", BigDecimal.ONE);
        components.put("macd", BigDecimal.TEN);
        var multi = IndicatorResult.ready(new IndicatorValue(components));
        components.put("macd", BigDecimal.ZERO);
        assertEquals(BigDecimal.TEN, multi.value().components().get("macd"));
        assertEquals(List.of("macd", "signal"), new ArrayList<>(multi.value().components().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> multi.value().components().clear());
        var notReady = IndicatorResult.notReady(IndicatorFailure.INSUFFICIENT_HISTORY, "warm-up");
        var failed = IndicatorResult.failed(IndicatorFailure.CALCULATION_FAILED, "arithmetic");
        assertNotEquals(notReady.status(), failed.status());
        assertNull(notReady.value());
        assertNull(failed.value());
        assertEquals(IndicatorFailure.INSUFFICIENT_HISTORY, notReady.reason());
        assertEquals(IndicatorFailure.CALCULATION_FAILED, failed.reason());
        assertReason(InvalidIndicatorException.Reason.INVALID_RESULT,
                () -> new IndicatorResult(IndicatorStatus.READY, null, null, ""));
        assertReason(InvalidIndicatorException.Reason.INVALID_RESULT,
                () -> IndicatorValue.scalar(null));
        assertReason(InvalidIndicatorException.Reason.INVALID_RESULT,
                () -> new IndicatorResult(IndicatorStatus.NOT_READY, scalar.value(),
                        IndicatorFailure.INSUFFICIENT_HISTORY, ""));
        var fast = IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1");
        var slow = IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(21)), "v1");
        var results = new HashMap<IndicatorKey, IndicatorResult>();
        results.put(slow.key(), multi);
        results.put(fast.key(), scalar);
        var version = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var asOf = Instant.parse("2026-01-01T00:00:00Z");
        var snapshot = new IndicatorSnapshot(version, "BTCUSDT", "15m", asOf,
                IndicatorSnapshotStatus.READY, results);
        results.clear();
        assertEquals(2, snapshot.results().size());
        assertEquals(snapshot, new IndicatorSnapshot(version, "BTCUSDT", "15m", asOf,
                IndicatorSnapshotStatus.READY, Map.of(fast.key(), scalar, slow.key(), multi)));
        assertEquals(List.of(fast.key(), slow.key()).stream().sorted().toList(),
                new ArrayList<>(snapshot.results().keySet()));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.results().clear());
    }

    @Test void historyAndContextAreStructuralClosedInputs() {
        assertEquals(15, new HistoryRequirement(14, true).totalClosedBars());
        assertEquals(14, new HistoryRequirement(14, false).totalClosedBars());
        assertReason(InvalidIndicatorException.Reason.INVALID_DEFINITION,
                () -> new HistoryRequirement(0, false));
        var closed = kline(MarketKlineState.CLOSED);
        var input = new ArrayList<>(List.of(closed));
        var context = new IndicatorContext(UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m", closed.openTime(),
                java.time.Duration.ofMinutes(15), input);
        input.clear();
        assertEquals(List.of(closed), context.closedKlines());
        assertThrows(UnsupportedOperationException.class, () -> context.closedKlines().clear());
        assertReason(InvalidIndicatorException.Reason.INVALID_CONTEXT,
                () -> new IndicatorContext(UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m", closed.openTime(),
                        java.time.Duration.ofMinutes(15), null));
        assertReason(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT,
                () -> new IndicatorContext(UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m", closed.openTime(),
                        java.time.Duration.ofMinutes(15), List.of(kline(MarketKlineState.OPEN))));
    }

    private static MarketKlineView kline(MarketKlineState state) {
        var at = Instant.parse("2026-01-01T00:00:00Z");
        var one = BigDecimal.ONE;
        return new MarketKlineView("BTCUSDT", "15m", at, at.plusSeconds(900),
                one, one, one, one, one, one, 1, one, one, state, at.plusSeconds(900));
    }

    private static void assertReason(InvalidIndicatorException.Reason reason,
            org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(InvalidIndicatorException.class, action).reason());
    }
}
