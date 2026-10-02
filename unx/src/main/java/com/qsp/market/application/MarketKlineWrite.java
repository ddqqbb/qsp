package com.qsp.market.application;

import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketKline;
import java.time.Instant;
import java.util.Objects;

/** A normalized observation and its QSP receipt time. */
public record MarketKlineWrite(MarketKline kline, MarketDataSource source, Instant receivedAt) {
    public MarketKlineWrite {
        Objects.requireNonNull(kline, "kline");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(receivedAt, "receivedAt");
    }
}
