package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Internal CLOSED-continuity facts; freshness is evaluated in M2-W06-B02. */
public record GapDetectionResult(MarketSymbol symbol, MarketInterval interval,
        List<MissingRange> missingRanges, Instant latestClosedOpenTime) {
    public GapDetectionResult {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        missingRanges = List.copyOf(Objects.requireNonNull(missingRanges, "missingRanges"));
    }
}
