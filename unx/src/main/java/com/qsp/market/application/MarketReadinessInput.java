package com.qsp.market.application;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.domain.KlineKey;
import java.util.Objects;

/** Immutable facts from one Market runtime slot; null optional facts mean unavailable evidence. */
public record MarketReadinessInput(MarketSubscription subscription,
        MarketConnectionState connection, MarketRecoveryState recovery,
        KlineKey latestClosed, MarketGapReport gapReport,
        MarketReconciliationResult reconciliation, KlineKey liveBoundary, boolean stopped) {
    public MarketReadinessInput {
        Objects.requireNonNull(subscription, "subscription");
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(recovery, "recovery");
        if (latestClosed != null) requireKey(subscription, latestClosed);
        if (liveBoundary != null) requireKey(subscription, liveBoundary);
        if (gapReport != null) {
            if (!gapReport.symbol().equals(subscription.symbol())
                    || !gapReport.interval().equals(subscription.interval())) {
                throw new IllegalArgumentException("Gap report belongs to another subscription");
            }
            if ((latestClosed == null) != (gapReport.latestClosedOpenTime() == null)) {
                throw new IllegalArgumentException("Gap report and latest CLOSED availability disagree");
            }
            if (latestClosed != null && gapReport.latestClosedOpenTime() != null
                    && gapReport.latestClosedOpenTime().isAfter(latestClosed.openTime())) {
                throw new IllegalArgumentException("Gap report is newer than latest CLOSED");
            }
        }
        if (reconciliation != null && reconciliation.evidenceKey() != null) {
            requireKey(subscription, reconciliation.evidenceKey());
        }
    }

    private static void requireKey(MarketSubscription subscription, KlineKey key) {
        if (!key.symbol().equals(subscription.symbol()) || !key.interval().equals(subscription.interval())) {
            throw new IllegalArgumentException("Kline key belongs to another subscription");
        }
    }
}
