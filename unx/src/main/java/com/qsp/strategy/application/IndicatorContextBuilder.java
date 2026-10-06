package com.qsp.strategy.application;

import com.qsp.market.api.ClosedKlineQuery;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketQueryService;
import com.qsp.strategy.domain.indicator.HistoryRequirement;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorContext;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorRequirements;
import com.qsp.strategy.domain.indicator.InvalidIndicatorException;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Bounded I/O preparation; formulas and market persistence stay outside this class. */
public final class IndicatorContextBuilder {
    private final MarketQueryService market;
    private final IndicatorCalculatorRegistry registry;

    public IndicatorContextBuilder(MarketQueryService market, IndicatorCalculatorRegistry registry) {
        this.market = Objects.requireNonNull(market);
        this.registry = Objects.requireNonNull(registry);
    }

    public IndicatorContext build(UUID version, String symbol, String interval, Instant asOf,
            List<IndicatorRequirement> requirements) {
        if (version == null || symbol == null || symbol.isBlank() || interval == null
                || interval.isBlank() || asOf == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_CONTEXT);
        Duration duration = market.intervalDuration(interval);
        if (duration == null || duration.isZero() || duration.isNegative())
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_CONTEXT);
        int bars = requiredClosedBars(requirements);
        if (bars == 0)
            return new IndicatorContext(version, symbol, interval, asOf, duration, List.of());
        Instant from;
        Instant to;
        try {
            from = asOf.minus(duration.multipliedBy(bars - 1L));
            to = asOf.plus(duration);
        } catch (ArithmeticException | DateTimeException exception) {
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_CONTEXT);
        }
        int pageSize = Math.min(bars, ClosedKlineQuery.MAX_LIMIT);
        var loaded = new ArrayList<MarketKlineView>();
        var cursors = new HashSet<String>();
        String cursor = null;
        for (int pageCount = 0; pageCount < bars && loaded.size() < bars; pageCount++) {
            var page = market.closedKlines(new ClosedKlineQuery(symbol, interval,
                    from, to, pageSize, cursor));
            if (page == null || page.items().isEmpty() && page.nextCursor() != null
                    || page.items().size() > pageSize)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            for (var kline : page.items()) {
                if (kline.state() != MarketKlineState.CLOSED || !symbol.equals(kline.symbol())
                        || !interval.equals(kline.interval())
                        || kline.openTime().isBefore(from) || !kline.openTime().isBefore(to))
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            }
            loaded.addAll(page.items());
            if (loaded.size() > bars)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            if (page.nextCursor() == null)
                return new IndicatorContext(version, symbol, interval, asOf, duration, loaded);
            if (!cursors.add(page.nextCursor()))
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            cursor = page.nextCursor();
        }
        if (loaded.size() < bars)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
        return new IndicatorContext(version, symbol, interval, asOf, duration, loaded);
    }

    /** The same frozen indicator window used by fresh evaluation and reconstruction. */
    public int requiredClosedBars(List<IndicatorRequirement> requirements) {
        var definitions = IndicatorRequirements.canonical(requirements);
        int bars = 0;
        for (var entry : definitions.values()) {
            try {
                HistoryRequirement requirement = registry.resolve(entry.definition().type())
                        .historyRequirement(entry.definition());
                if (requirement == null)
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
                bars = Math.max(bars, requirement.totalClosedBars());
            } catch (InvalidIndicatorException exception) {
                if (exception.reason() != InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR)
                    throw exception;
                // Engine retains unsupported definitions as FAILED results.
            }
        }
        return bars;
    }
}
