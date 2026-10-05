package com.qsp.strategy.domain.context;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.api.MarketSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorKey;
import com.qsp.strategy.domain.indicator.IndicatorResult;
import com.qsp.strategy.domain.indicator.IndicatorSnapshotStatus;
import com.qsp.strategy.domain.indicator.DefaultIndicatorEngine;
import com.qsp.strategy.domain.indicator.IndicatorCalculator;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorContext;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.indicator.HistoryRequirement;
import com.qsp.strategy.domain.indicator.IndicatorValue;
import com.qsp.strategy.domain.signal.SignalSnapshot;
import com.qsp.strategy.domain.signal.SignalCalculationStatus;
import com.qsp.strategy.domain.signal.SignalEvidence;
import com.qsp.strategy.domain.signal.SignalFailure;
import com.qsp.strategy.domain.version.CreatorIdentity;
import com.qsp.strategy.domain.version.CreatorType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static com.qsp.strategy.domain.context.InvalidStrategyContextException.Reason;
import static org.junit.jupiter.api.Assertions.*;

class StrategyContextTest {
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final Instant OPEN = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant CLOSE = OPEN.plusSeconds(900);

    @Test void exactModesAndFrozenTimes() {
        assertEquals(List.of("LIVE", "PAPER", "BACKTEST", "SHADOW", "EXPERIMENT"),
                Arrays.stream(ExecutionMode.values()).map(Enum::name).toList());
        var time = new TimeContext(CLOSE, CLOSE.plusSeconds(42));
        assertEquals(CLOSE, time.marketTime());
        assertEquals(CLOSE.plusSeconds(42), time.evaluationTime());
        assertNotEquals(time.marketTime(), time.evaluationTime());
        assertThrows(NullPointerException.class, () -> new TimeContext(null, CLOSE));
        assertThrows(NullPointerException.class, () -> new TimeContext(CLOSE, null));
    }

    @Test void marketMustBeClosedAndContextIsCoherent() {
        assertThrows(IllegalArgumentException.class, () -> market("BTCUSDT", "15m", MarketKlineState.OPEN));
        var context = context(market("BTCUSDT", "15m", MarketKlineState.CLOSED),
                indicator("BTCUSDT", "15m", VERSION, OPEN), signal("BTCUSDT", "15m", VERSION, OPEN),
                new ArrayList<>(), new TimeContext(CLOSE, CLOSE.plusSeconds(1)));
        assertEquals(OPEN, context.marketSnapshot().asOfKlineOpenTime());
        assertEquals(MarketReadiness.READY, context.marketSnapshot().readiness());
        assertEquals(ExecutionMode.BACKTEST, context.executionMode());
        assertEquals(VERSION, context.strategyConfigSnapshot().strategyVersionId());
        assertTrue(context.optionalAISnapshot().isEmpty());
    }

    @Test void defensiveCopiesAndReturnedCollectionsAreImmutable() {
        var values = new HashMap<IndicatorKey, IndicatorResult>();
        values.put(new IndicatorKey("ema"), IndicatorResult.ready(
                IndicatorValue.scalar(new BigDecimal("1.234567890123456789"))));
        var indicator = new IndicatorSnapshot(VERSION, "BTCUSDT", "15m", OPEN,
                IndicatorSnapshotStatus.READY, values);
        var positions = new ArrayList<PositionContext>();
        positions.add(position(OPEN));
        var context = context(market("BTCUSDT", "15m", MarketKlineState.CLOSED), indicator,
                signal("BTCUSDT", "15m", VERSION, OPEN), positions, new TimeContext(CLOSE, CLOSE));
        values.put(new IndicatorKey("ema"), IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ZERO)));
        positions.clear();
        assertEquals(new BigDecimal("1.234567890123456789"),
                context.indicatorSnapshot().results().get(new IndicatorKey("ema")).value().components().get("value"));
        assertEquals(1, context.positionContexts().size());
        assertThrows(UnsupportedOperationException.class,
                () -> context.indicatorSnapshot().results().put(new IndicatorKey("new"),
                        IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE))));
        assertThrows(UnsupportedOperationException.class, () -> context.positionContexts().clear());
    }

    @Test void rejectsMissingAndInconsistentScope() {
        var market = market("BTCUSDT", "15m", MarketKlineState.CLOSED);
        var indicator = indicator("BTCUSDT", "15m", VERSION, OPEN);
        var signal = signal("BTCUSDT", "15m", VERSION, OPEN);
        assertReason(Reason.MISSING_PART, () -> context(market, null, signal, List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.SYMBOL_MISMATCH, () -> context(market,
                indicator("ETHUSDT", "15m", VERSION, OPEN), signal, List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.INTERVAL_MISMATCH, () -> context(market, indicator,
                signal("BTCUSDT", "1h", VERSION, OPEN), List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.STRATEGY_VERSION_MISMATCH, () -> context(market,
                indicator("BTCUSDT", "15m", OTHER, OPEN), signal, List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.STRATEGY_VERSION_MISMATCH, () -> context(market, indicator,
                signal("BTCUSDT", "15m", OTHER, OPEN), List.of(), new TimeContext(CLOSE, CLOSE)));
    }

    @Test void rejectsLookAheadAndWrongMarketTime() {
        var market = market("BTCUSDT", "15m", MarketKlineState.CLOSED);
        var indicator = indicator("BTCUSDT", "15m", VERSION, OPEN);
        var signal = signal("BTCUSDT", "15m", VERSION, OPEN);
        assertReason(Reason.FUTURE_INDICATOR, () -> context(market,
                indicator("BTCUSDT", "15m", VERSION, OPEN.plusSeconds(1)), signal,
                List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.FUTURE_SIGNAL, () -> context(market, indicator,
                signal("BTCUSDT", "15m", VERSION, OPEN.plusSeconds(1)),
                List.of(), new TimeContext(CLOSE, CLOSE)));
        assertReason(Reason.MARKET_TIME_MISMATCH, () -> context(market, indicator, signal,
                List.of(), new TimeContext(CLOSE.plusSeconds(1), CLOSE)));
        assertReason(Reason.FUTURE_POSITION, () -> context(market, indicator, signal,
                List.of(position(CLOSE.plusSeconds(1))), new TimeContext(CLOSE, CLOSE)));
    }

    @Test void financialAndAiInputsAreReadOnlyValues() {
        var position = position(OPEN);
        var portfolio = portfolio();
        assertEquals(new BigDecimal("1.234567890123456789"), position.remainingQuantity());
        assertEquals(new BigDecimal("1000.000000000000000001"), portfolio.availableCapital());
        assertEquals(0, portfolio.activePositionCount());
        assertEquals("ai-1", new OptionalAISnapshot("ai-1").snapshotId());
        assertThrows(IllegalArgumentException.class, () -> new OptionalAISnapshot(" "));
        assertTrue(PositionContext.class.isRecord());
        assertTrue(PortfolioContext.class.isRecord());
        assertTrue(OptionalAISnapshot.class.isRecord());
    }

    @Test void acceptsEngineProducedSnapshotWithoutFixedIndicatorFields() {
        IndicatorCalculator calculator = new IndicatorCalculator() {
            public IndicatorType type() { return IndicatorType.EMA; }
            public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
                return new HistoryRequirement(1, false);
            }
            public IndicatorResult calculate(IndicatorContext input, IndicatorDefinition definition) {
                return IndicatorResult.ready(IndicatorValue.scalar(new BigDecimal("12.5")));
            }
        };
        var definition = IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1");
        var engine = new DefaultIndicatorEngine(new IndicatorCalculatorRegistry(List.of(calculator)));
        var snapshot = engine.calculate(new IndicatorContext(VERSION, "BTCUSDT", "15m", OPEN,
                java.time.Duration.ofMinutes(15), List.of(market("BTCUSDT", "15m",
                        MarketKlineState.CLOSED).latestClosedKline())),
                List.of(new IndicatorRequirement("trend.fast", definition, true)));
        var strategy = context(market("BTCUSDT", "15m", MarketKlineState.CLOSED), snapshot,
                signal("BTCUSDT", "15m", VERSION, OPEN), List.of(), new TimeContext(CLOSE, CLOSE));
        assertEquals(IndicatorSnapshotStatus.READY, strategy.indicatorSnapshot().status());
        assertEquals(new BigDecimal("12.5"), strategy.indicatorSnapshot().results()
                .get(definition.key()).value().components().get("value"));
    }

    private static void assertReason(Reason expected, org.junit.jupiter.api.function.Executable action) {
        var failure = assertThrows(InvalidStrategyContextException.class, action);
        assertEquals("INVALID_CONTEXT", failure.code());
        assertEquals(expected, failure.reason());
    }

    private static StrategyContext context(MarketSnapshot market, IndicatorSnapshot indicator,
            SignalSnapshot signal, List<PositionContext> positions, TimeContext time) {
        return new StrategyContext(market, indicator, signal, positions, portfolio(),
                new StrategyConfigSnapshot(OTHER, VERSION, "v1", new StrategyConfig(), Optional.empty(),
                        OPEN, new CreatorIdentity(CreatorType.SYSTEM, "test")),
                Optional.empty(), time, ExecutionMode.BACKTEST);
    }

    private static IndicatorSnapshot indicator(String symbol, String interval, UUID version, Instant asOf) {
        return new IndicatorSnapshot(version, symbol, interval, asOf, IndicatorSnapshotStatus.READY,
                Map.of(new IndicatorKey("ema"), IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE))));
    }

    private static SignalSnapshot signal(String symbol, String interval, UUID version, Instant asOf) {
        return new SignalSnapshot(version, symbol, interval, asOf, "v1", SignalCalculationStatus.NOT_READY,
                Optional.empty(), Optional.empty(), List.of(),
                new SignalEvidence(Optional.empty(), BigDecimal.ONE, BigDecimal.ONE.negate(),
                        List.of(), List.of(), Optional.of(SignalFailure.MISSING_REQUIRED_INDICATOR)),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static MarketSnapshot market(String symbol, String interval, MarketKlineState state) {
        var one = BigDecimal.ONE;
        return new MarketSnapshot(new MarketKlineView(symbol, interval, OPEN, CLOSE,
                one, one, one, one, one, one, 1, one, one, state, CLOSE), MarketReadiness.READY);
    }

    private static PositionContext position(Instant openedAt) {
        return new PositionContext(OTHER, VERSION, "BTCUSDT", new BigDecimal("1.234567890123456789"),
                BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, openedAt,
                BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, "OPEN", "FIXED_PROFIT");
    }

    private static PortfolioContext portfolio() {
        return new PortfolioContext(new BigDecimal("1000.000000000000000001"), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO, 0);
    }
}
