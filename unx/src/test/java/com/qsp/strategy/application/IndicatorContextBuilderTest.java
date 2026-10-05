package com.qsp.strategy.application;

import com.qsp.market.api.ClosedKlinePage;
import com.qsp.market.api.ClosedKlineQuery;
import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.domain.MarketInterval;
import com.qsp.strategy.domain.indicator.HistoryRequirement;
import com.qsp.strategy.domain.indicator.IndicatorCalculator;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorContext;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorResult;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.indicator.InvalidIndicatorException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndicatorContextBuilderTest {
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Instant T = Instant.parse("2026-01-01T03:00:00Z");

    @Test void requestsBoundedMaximumHistoryWithCorrectHalfOpenRange() {
        var market = new StubMarket();
        market.pages.add(new ClosedKlinePage(List.of(bar(T.minusSeconds(7200)), bar(T.minusSeconds(3600))), "next"));
        market.pages.add(new ClosedKlinePage(List.of(bar(T)), null));
        var builder = new IndicatorContextBuilder(market, new IndicatorCalculatorRegistry(List.of(
                calculator(IndicatorType.EMA, 2, false), calculator(IndicatorType.SMA, 2, true))));
        var context = builder.build(VERSION, "BTCUSDT", "1h", T,
                List.of(req("a", IndicatorType.EMA, 9), req("b", IndicatorType.EMA, 9),
                        req("c", IndicatorType.SMA, 21)));
        assertEquals(3, context.closedKlines().size());
        assertEquals(T, context.closedKlines().getLast().openTime());
        assertEquals(2, market.queries.size());
        for (var query : market.queries) {
            assertEquals(T.minusSeconds(7200), query.fromInclusive());
            assertEquals(T.plusSeconds(3600), query.toExclusive());
            assertEquals(3, query.limit());
        }
        assertNull(market.queries.getFirst().cursor());
        assertEquals("next", market.queries.getLast().cursor());
    }

    @Test void missingHistoryReturnsFrozenPartialContextAndUnsupportedDoesNotQuery() {
        var market = new StubMarket();
        market.pages.add(new ClosedKlinePage(List.of(bar(T)), null));
        var registry = new IndicatorCalculatorRegistry(List.of(calculator(IndicatorType.EMA, 2, false)));
        var builder = new IndicatorContextBuilder(market, registry);
        assertEquals(1, builder.build(VERSION, "BTCUSDT", "1h", T,
                List.of(req("a", IndicatorType.EMA, 9))).closedKlines().size());
        market.queries.clear();
        assertTrue(builder.build(VERSION, "BTCUSDT", "1h", T,
                List.of(req("b", IndicatorType.RSI, 14))).closedKlines().isEmpty());
        assertTrue(market.queries.isEmpty());
    }

    @Test void rejectsNoProgressAndOverflowWithoutUnboundedQuery() {
        var market = new StubMarket();
        market.pages.add(new ClosedKlinePage(List.of(), "stuck"));
        var builder = new IndicatorContextBuilder(market,
                new IndicatorCalculatorRegistry(List.of(calculator(IndicatorType.EMA, 2, false))));
        assertEquals(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT,
                assertThrows(InvalidIndicatorException.class, () -> builder.build(VERSION, "BTCUSDT",
                        "1h", T, List.of(req("a", IndicatorType.EMA, 9)))).reason());
        market.queries.clear();
        assertEquals(InvalidIndicatorException.Reason.INVALID_CONTEXT,
                assertThrows(InvalidIndicatorException.class, () -> builder.build(VERSION, "BTCUSDT",
                        "1h", Instant.MAX, List.of(req("a", IndicatorType.EMA, 9)))).reason());
        assertTrue(market.queries.isEmpty());
    }

    private static IndicatorRequirement req(String alias, IndicatorType type, int period) {
        return new IndicatorRequirement(alias, IndicatorDefinition.of(type,
                Map.of("period", new IndicatorParameterValue.IntegerValue(period)), "v1"), true);
    }
    private static IndicatorCalculator calculator(IndicatorType type, int bars, boolean prior) {
        return new IndicatorCalculator() {
            public IndicatorType type() { return type; }
            public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
                return new HistoryRequirement(bars, prior);
            }
            public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
                throw new AssertionError("builder must not calculate");
            }
        };
    }
    private static MarketKlineView bar(Instant at) {
        var one = BigDecimal.ONE;
        return new MarketKlineView("BTCUSDT", "1h", at, at.plusSeconds(3600), one, one,
                one, one, one, one, 1, one, one, MarketKlineState.CLOSED, at.plusSeconds(3600));
    }
    private static class StubMarket implements MarketQueryService {
        final List<ClosedKlinePage> pages = new ArrayList<>();
        final List<ClosedKlineQuery> queries = new ArrayList<>();
        public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
            throw new AssertionError("latest lookup not permitted");
        }
        public java.time.Duration intervalDuration(String interval) {
            return MarketInterval.fromExternalValue(interval).duration();
        }
        public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
            queries.add(query);
            return pages.get(queries.size() - 1);
        }
    }
}
