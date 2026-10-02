package com.qsp.market.application;

import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketKline;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Normalized ingress fact; receivedAt is QSP processing time. */
public record MarketKlineEnvelope(MarketKline kline, MarketDataSource source,
                                  MarketDataChannel channel, Instant receivedAt, String correlationId) {
    public MarketKlineEnvelope {
        Objects.requireNonNull(kline, "kline");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(receivedAt, "receivedAt");
        Objects.requireNonNull(correlationId, "correlationId");
        UUID.fromString(correlationId);
    }
}
