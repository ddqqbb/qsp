package com.qsp.market.application;

import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.api.MarketStatusView;
import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import java.util.Optional;

/** Current persisted CLOSED fact plus an immutable runtime observation, evaluated on each read. */
public final class CurrentMarketStatusQueryService implements MarketStatusQueryService {
    private final MarketKlineRepository repository;
    private final MarketLiveRuntimeState runtime;
    private final MarketReadinessEvaluator evaluator;
    private final MarketSubscriptionCatalog catalog;

    public CurrentMarketStatusQueryService(MarketKlineRepository repository, MarketLiveRuntimeState runtime,
            MarketReadinessEvaluator evaluator, MarketSubscriptionCatalog catalog) {
        this.repository = repository;
        this.runtime = runtime;
        this.evaluator = evaluator;
        this.catalog = catalog;
    }

    @Override
    public Optional<MarketStatusView> status(String symbol, String interval) {
        MarketSubscription subscription = new MarketSubscription(new MarketSymbol(symbol),
                MarketInterval.fromExternalValue(interval));
        if (!catalog.supports(subscription)) return Optional.empty();
        var latest = repository.latestClosed(subscription.symbol(), subscription.interval()).orElse(null);
        KlineKey latestKey = latest == null ? null : latest.key();
        var snapshot = runtime.snapshot(subscription);
        var report = snapshot.report();
        if (report != null && report.latestClosedOpenTime() != null
                && (latestKey == null || report.latestClosedOpenTime().isAfter(latestKey.openTime()))) {
            report = null;
        }
        var assessment = evaluator.assess(new MarketReadinessInput(subscription, snapshot.connection(),
                snapshot.recovery(), latestKey, report, snapshot.reconciliation(), snapshot.boundary(),
                snapshot.stopped()));
        return Optional.of(new MarketStatusView(subscription.symbol().value(),
                subscription.interval().externalValue(), snapshot.connection(), assessment.dataQuality(),
                assessment.readiness(), assessment.latestClosedOpenTime(),
                latest == null ? null : latest.closeTime(), snapshot.lastMessageReceivedAt(),
                assessment.assessedAt(), snapshot.recovery().name(), assessment.expectedLatestClosedOpenTime(),
                assessment.hasGap(), assessment.conflict(),
                assessment.reasonCodes().stream().map(Enum::name).toList()));
    }
}
