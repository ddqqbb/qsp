package com.qsp.market.internal.binance.mapper;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.internal.binance.error.BinanceMappingException;
import java.util.Map;

/** One interval mapping for both REST query parameters and WebSocket streams. */
public final class BinanceIntervalTranslator {
    private static final Map<MarketInterval, String> TOKENS = Map.of(
            MarketInterval.ONE_MINUTE, "1m",
            MarketInterval.FIVE_MINUTES, "5m",
            MarketInterval.FIFTEEN_MINUTES, "15m",
            MarketInterval.THIRTY_MINUTES, "30m",
            MarketInterval.ONE_HOUR, "1h",
            MarketInterval.FOUR_HOURS, "4h",
            MarketInterval.ONE_DAY, "1d");

    public String toBinance(MarketInterval interval) {
        String token = TOKENS.get(interval);
        if (token == null) {
            throw new BinanceMappingException("Unsupported Binance interval: " + interval);
        }
        return token;
    }

    public MarketInterval fromBinance(String token) {
        for (var entry : TOKENS.entrySet()) {
            if (entry.getValue().equals(token)) {
                return entry.getKey();
            }
        }
        throw new BinanceMappingException("Unsupported Binance interval: " + token);
    }
}
