package com.qsp.market.api;

import java.util.Optional;

/** Read-only status for one explicitly requested symbol and interval. */
public interface MarketStatusQueryService {

    Optional<MarketStatusView> status(String symbol, String interval);
}
