package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import java.time.Instant;
import java.util.List;

/** One page of confirmed historical candles. The caller supplies a confirmed closed-history boundary. */
public interface MarketHistoryGateway {
    List<MarketKline> queryKlines(MarketSymbol symbol, MarketInterval interval,
                                  Instant fromInclusive, Instant toExclusive, int limit);
}
