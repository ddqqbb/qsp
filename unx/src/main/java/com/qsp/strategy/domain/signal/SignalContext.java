package com.qsp.strategy.domain.signal;

import com.qsp.market.api.MarketSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorSnapshot;
import java.time.Instant;
import java.util.UUID;

/** Frozen, exactly aligned market and indicator facts. */
public record SignalContext(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, MarketSnapshot marketSnapshot, IndicatorSnapshot indicatorSnapshot) {
    public SignalContext {
        if (strategyVersionId == null || symbol == null || symbol.isBlank()
                || interval == null || interval.isBlank() || asOfKlineOpenTime == null
                || marketSnapshot == null || indicatorSnapshot == null
                || !symbol.equals(marketSnapshot.symbol()) || !symbol.equals(indicatorSnapshot.symbol())
                || !interval.equals(marketSnapshot.interval()) || !interval.equals(indicatorSnapshot.interval())
                || !asOfKlineOpenTime.equals(marketSnapshot.asOfKlineOpenTime())
                || !asOfKlineOpenTime.equals(indicatorSnapshot.asOfKlineOpenTime())
                || !strategyVersionId.equals(indicatorSnapshot.strategyVersionId()))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
    }
}
