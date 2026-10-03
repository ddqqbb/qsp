package com.qsp.market.internal.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.api.MarketStatusView;
import com.qsp.market.application.MarketSubscriptionCatalog;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MarketReadMetricsTest {
    @Test void gaugesUseCurrentStatusAndBoundedScopeTags() {
        Instant close = Instant.parse("2026-10-03T12:15:00Z");
        var current = new java.util.concurrent.atomic.AtomicReference<>(new MarketStatusView("BTCUSDT", "15m",
                MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY, MarketReadiness.READY,
                close.minusSeconds(900), close, close, close.plusSeconds(10), "READY",
                close.minusSeconds(900), false, false, List.of("HEALTHY")));
        MarketStatusQueryService statuses = (symbol, interval) -> Optional.of(current.get());
        var meters = new SimpleMeterRegistry();
        try {
            new MarketReadMetrics(new MarketSubscriptionCatalog(List.of("BTCUSDT"), List.of("15m")),
                    statuses, meters);
            assertEquals(1.0, meters.get("market_readiness_state").tag("symbol", "BTCUSDT")
                    .tag("interval", "15m").gauge().value());
            assertEquals(10.0, meters.get("market_data_age_seconds").gauge().value());
            current.set(new MarketStatusView("BTCUSDT", "15m", MarketConnectionState.DISCONNECTED,
                    MarketDataQuality.STALE, MarketReadiness.NOT_READY, close.minusSeconds(900), close,
                    close, close.plusSeconds(60), "DISCONNECTED", close, false, false,
                    List.of("STREAM_DISCONNECTED")));
            assertEquals(0.0, meters.get("market_readiness_state").gauge().value());
            assertEquals(60.0, meters.get("market_data_age_seconds").gauge().value());
        } finally {
            meters.close();
        }
    }
}
