package com.qsp.market.internal.persistence;

import com.qsp.market.api.MarketReadiness;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.application.MarketSubscriptionCatalog;
import com.qsp.market.application.MarketMetricRecorder;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;

/** Bounded per-subscription gauges evaluate current facts at scrape time. */
final class MarketReadMetrics {
    MarketReadMetrics(MarketSubscriptionCatalog catalog, MarketStatusQueryService statuses, MeterRegistry meters) {
        for (var scope : catalog.scopes()) {
            MarketMetricRecorder.register("market_readiness_state", () -> Gauge.builder("market_readiness_state", statuses, service -> service.status(scope.symbol(),
                    scope.interval()).map(view -> view.readiness() == MarketReadiness.READY ? 1.0 : 0.0)
                    .orElse(0.0))
                    .tags("symbol", scope.symbol(), "interval", scope.interval()).register(meters));
            MarketMetricRecorder.register("market_data_age_seconds", () -> Gauge.builder("market_data_age_seconds", statuses, service -> service.status(scope.symbol(),
                    scope.interval()).map(view -> view.latestClosedKlineCloseTime() == null ? Double.NaN
                    : (double) Math.max(0, Duration.between(view.latestClosedKlineCloseTime(),
                            view.lastCheckedAt()).toSeconds())).orElse(Double.NaN))
                    .tags("symbol", scope.symbol(), "interval", scope.interval()).register(meters));
        }
    }
}
