package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineState;
import com.qsp.market.api.MarketKlineView;
import java.util.List;

/** B01 input shape; B02 validates ordering, continuity and evaluation boundary. */
public record IndicatorContext(List<MarketKlineView> closedKlines) {
    public IndicatorContext {
        if (closedKlines == null || closedKlines.stream().anyMatch(kline ->
                kline == null || kline.state() != MarketKlineState.CLOSED))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_CONTEXT);
        closedKlines = List.copyOf(closedKlines);
    }
}
