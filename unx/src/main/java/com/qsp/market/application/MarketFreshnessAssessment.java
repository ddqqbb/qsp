package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import java.time.Instant;
import java.util.Objects;

public record MarketFreshnessAssessment(MarketSymbol symbol, MarketInterval interval,
        Instant latestClosedOpenTime, Instant expectedLatestClosedOpenTime,
        FreshnessStatus status, Instant assessedAt) {
    public MarketFreshnessAssessment {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(expectedLatestClosedOpenTime, "expectedLatestClosedOpenTime");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(assessedAt, "assessedAt");
        FreshnessStatus derived = latestClosedOpenTime == null ? FreshnessStatus.UNKNOWN
                : latestClosedOpenTime.isBefore(expectedLatestClosedOpenTime)
                        ? FreshnessStatus.STALE : FreshnessStatus.FRESH;
        if (status != derived) {
            throw new IllegalArgumentException("Freshness status contradicts latest CLOSED and expected boundary");
        }
    }
}
