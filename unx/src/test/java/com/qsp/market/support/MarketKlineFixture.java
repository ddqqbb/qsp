package com.qsp.market.support;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Minimal one-minute BTC candle used by market processing and publication tests. */
public final class MarketKlineFixture {
    private MarketKlineFixture() { }

    public static MarketKline btcOneMinute(UUID id, Instant open, BigDecimal volume, KlineState state) {
        var one = BigDecimal.ONE;
        return new MarketKline(id, new MarketSymbol("BTCUSDT"), MarketInterval.ONE_MINUTE,
                open, open.plusSeconds(60), one, one, one, one, volume, volume, 1,
                volume, volume, state, null);
    }
}
