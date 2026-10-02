package com.qsp.market.internal.binance.websocket;

import com.qsp.market.application.MarketSubscription;
import com.qsp.market.internal.binance.mapper.BinanceIntervalTranslator;
import com.qsp.market.internal.binance.mapper.BinanceSymbolTranslator;
import java.util.Locale;

/** Provider-specific stream naming in one place. */
final class BinanceKlineTopic {
    private final BinanceSymbolTranslator symbols = new BinanceSymbolTranslator();
    private final BinanceIntervalTranslator intervals = new BinanceIntervalTranslator();

    String forSubscription(MarketSubscription subscription) {
        return symbols.toBinance(subscription.symbol()).toLowerCase(Locale.ROOT)
                + "@kline_" + intervals.toBinance(subscription.interval());
    }
}
