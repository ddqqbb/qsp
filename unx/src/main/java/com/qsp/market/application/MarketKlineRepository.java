package com.qsp.market.application;

import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Market-module persistence port. Historical reads are always bounded and CLOSED-only. */
public interface MarketKlineRepository {
    Optional<MarketKline> findByKey(KlineKey key);
    KlineWriteResult write(MarketKlineWrite command);
    Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval);
    List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
            Instant fromInclusive, Instant toExclusive, Instant afterOpenTime, int limit);
}
