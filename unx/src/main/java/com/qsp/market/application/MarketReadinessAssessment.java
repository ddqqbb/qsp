package com.qsp.market.application;

import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.KlineKey;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Derived Market authority for one subscription at one processing-time snapshot. */
public record MarketReadinessAssessment(MarketSubscription subscription, MarketReadiness readiness,
        MarketDataQuality dataQuality, List<MarketReadinessReasonCode> reasonCodes,
        Instant latestClosedOpenTime, Instant expectedLatestClosedOpenTime,
        boolean hasGap, boolean conflict, KlineKey liveBoundary, Instant assessedAt) {
    public MarketReadinessAssessment {
        Objects.requireNonNull(subscription);
        Objects.requireNonNull(readiness);
        Objects.requireNonNull(dataQuality);
        reasonCodes = List.copyOf(Objects.requireNonNull(reasonCodes));
        Objects.requireNonNull(expectedLatestClosedOpenTime);
        Objects.requireNonNull(assessedAt);
        if (reasonCodes.isEmpty() || reasonCodes.stream().distinct().count() != reasonCodes.size()) {
            throw new IllegalArgumentException("Reason codes must be nonempty and unique");
        }
        if (readiness == MarketReadiness.READY && (dataQuality != MarketDataQuality.HEALTHY
                || latestClosedOpenTime == null || hasGap || conflict || liveBoundary == null
                || reasonCodes.size() != 1 || reasonCodes.getFirst() != MarketReadinessReasonCode.HEALTHY)) {
            throw new IllegalArgumentException("READY requires healthy, complete Market facts");
        }
        if (readiness != MarketReadiness.READY && reasonCodes.contains(MarketReadinessReasonCode.HEALTHY)) {
            throw new IllegalArgumentException("Non-ready assessment cannot have HEALTHY reason");
        }
    }
}
