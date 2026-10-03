package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Internal and trailing missing CLOSED ranges, with freshness kept independent. */
public record MarketGapReport(MarketSymbol symbol, MarketInterval interval,
        List<MissingRange> missingRanges, Instant latestClosedOpenTime,
        Instant expectedLatestClosedOpenTime, FreshnessStatus freshness, Instant generatedAt) {
    public MarketGapReport {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        missingRanges = List.copyOf(Objects.requireNonNull(missingRanges, "missingRanges"));
        Objects.requireNonNull(expectedLatestClosedOpenTime, "expectedLatestClosedOpenTime");
        Objects.requireNonNull(freshness, "freshness");
        Objects.requireNonNull(generatedAt, "generatedAt");
    }

    public boolean stale() {
        return freshness == FreshnessStatus.STALE;
    }
}
