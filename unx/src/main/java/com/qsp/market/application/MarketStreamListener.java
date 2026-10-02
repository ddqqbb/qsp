package com.qsp.market.application;

import com.qsp.market.api.MarketConnectionState;

/** Application handoff. Callbacks must be nonblocking. */
public interface MarketStreamListener {
    void onKline(MarketKlineEnvelope envelope);
    void onConnectionState(MarketSubscription subscription, MarketConnectionState state);
}
