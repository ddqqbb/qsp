package com.qsp.market.api;

import java.util.Optional;
import java.time.Duration;

/** Read-only CLOSED market facts. History is bounded and ordered by openTime ASC. */
public interface MarketQueryService {

    Optional<MarketKlineView> latestClosedKline(String symbol, String interval);

    /** Canonical duration of a supported market interval. */
    Duration intervalDuration(String interval);

    /** Returns only CLOSED Klines whose openTime is in the request's half-open range. */
    ClosedKlinePage closedKlines(ClosedKlineQuery query);
}
