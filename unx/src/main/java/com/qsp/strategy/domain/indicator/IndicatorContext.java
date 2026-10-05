package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketKlineState;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Frozen scope and CLOSED history supplied by application orchestration. */
public record IndicatorContext(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, Duration intervalDuration, List<MarketKlineView> closedKlines) {
    public IndicatorContext {
        if (strategyVersionId == null || symbol == null || symbol.isBlank()
                || interval == null || interval.isBlank() || asOfKlineOpenTime == null
                || intervalDuration == null || intervalDuration.isNegative() || intervalDuration.isZero()
                || closedKlines == null || closedKlines.stream().anyMatch(k -> k == null))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_CONTEXT);
        if (closedKlines.stream().anyMatch(k -> k.state() != MarketKlineState.CLOSED))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
        closedKlines = List.copyOf(closedKlines);
    }
}
