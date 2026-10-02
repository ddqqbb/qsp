package com.qsp.market.internal.binance.mapper;

import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.error.BinanceMappingException;
import java.util.Locale;

/** Owns the provider symbol vocabulary; configuration is a separate stream allowlist. */
public final class BinanceSymbolTranslator {
    private static final MarketSymbol BTC_USDT = new MarketSymbol("BTCUSDT");

    public String toBinance(MarketSymbol symbol) {
        if (BTC_USDT.equals(symbol)) {
            return "BTCUSDT";
        }
        throw new BinanceMappingException("Unsupported Binance market symbol: " + symbol);
    }

    public MarketSymbol fromBinance(String value) {
        if (value != null && "BTCUSDT".equals(value.toUpperCase(Locale.ROOT))) {
            return BTC_USDT;
        }
        throw new BinanceMappingException("Unsupported Binance symbol: " + value);
    }
}
