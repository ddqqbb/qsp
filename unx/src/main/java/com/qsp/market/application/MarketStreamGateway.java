package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;

/** Market-owned realtime outbound port. */
public interface MarketStreamGateway extends AutoCloseable {
    void subscribe(MarketSymbol symbol, MarketInterval interval, MarketStreamListener listener);
    void unsubscribe(MarketSymbol symbol, MarketInterval interval);
    @Override void close();
}
