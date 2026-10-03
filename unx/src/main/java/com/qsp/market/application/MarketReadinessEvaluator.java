package com.qsp.market.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;

/** Side-effect-free derivation from current per-subscription facts and one QspClock snapshot. */
public final class MarketReadinessEvaluator {
    private final QspClock clock;
    private final MarketFreshnessEvaluator freshness;

    public MarketReadinessEvaluator(QspClock clock, MarketFreshnessEvaluator freshness) {
        this.clock = Objects.requireNonNull(clock);
        this.freshness = Objects.requireNonNull(freshness);
    }

    public MarketReadinessAssessment assess(MarketReadinessInput input) {
        Objects.requireNonNull(input);
        Instant asOf = clock.now();
        Instant latest = input.latestClosed() == null ? null : input.latestClosed().openTime();
        MarketFreshnessAssessment fresh = freshness.assess(input.subscription().symbol(),
                input.subscription().interval(), latest, asOf);
        EnumSet<MarketReadinessReasonCode> reasons = EnumSet.noneOf(MarketReadinessReasonCode.class);
        switch (input.connection()) {
            case CONNECTING -> reasons.add(MarketReadinessReasonCode.STREAM_CONNECTING);
            case DISCONNECTED -> reasons.add(MarketReadinessReasonCode.STREAM_DISCONNECTED);
            case RECONNECTING -> reasons.add(MarketReadinessReasonCode.STREAM_RECONNECTING);
            case FAILED -> reasons.add(MarketReadinessReasonCode.STREAM_FAILED);
            case CONNECTED -> { }
        }
        switch (input.recovery()) {
            case STARTING -> reasons.add(MarketReadinessReasonCode.STARTING);
            case CONNECTING, INITIALIZING, RECONNECTING, BACKFILLING, DEGRADED ->
                    reasons.add(MarketReadinessReasonCode.RECOVERY_IN_PROGRESS);
            case RECONCILING -> reasons.add(MarketReadinessReasonCode.RECONCILIATION_IN_PROGRESS);
            case FAILED -> reasons.add(MarketReadinessReasonCode.RECOVERY_FAILED);
            case DISCONNECTED -> reasons.add(MarketReadinessReasonCode.STREAM_DISCONNECTED);
            case READY -> { }
        }
        if (input.stopped()) reasons.add(MarketReadinessReasonCode.STREAM_DISCONNECTED);
        if (latest == null) reasons.add(MarketReadinessReasonCode.NO_CLOSED_DATA);
        if (fresh.status() == FreshnessStatus.STALE) reasons.add(MarketReadinessReasonCode.LATEST_CLOSED_STALE);
        boolean gap = input.gapReport() != null && !input.gapReport().missingRanges().isEmpty();
        if (gap) reasons.add(MarketReadinessReasonCode.GAP_PRESENT);
        if (input.gapReport() == null) reasons.add(MarketReadinessReasonCode.GAP_ASSESSMENT_MISSING);
        var reconciliation = input.reconciliation();
        boolean conflict = reconciliation != null
                && reconciliation.status() == MarketReconciliationResult.Status.CONFLICT;
        if (conflict) reasons.add(MarketReadinessReasonCode.CLOSED_DATA_CONFLICT);
        if (reconciliation == null || reconciliation.status() == MarketReconciliationResult.Status.INCOMPLETE
                || reconciliation.status() == MarketReconciliationResult.Status.FAILED) {
            reasons.add(MarketReadinessReasonCode.RECONCILIATION_INCOMPLETE);
        }
        if (input.liveBoundary() == null) {
            reasons.add(MarketReadinessReasonCode.LIVE_BOUNDARY_NOT_ESTABLISHED);
        } else if (latest == null || input.liveBoundary().openTime().isAfter(latest)) {
            reasons.add(MarketReadinessReasonCode.LIVE_BOUNDARY_INVALID);
        }
        MarketDataQuality quality;
        if (conflict) quality = MarketDataQuality.INCONSISTENT;
        else if (gap) quality = MarketDataQuality.GAP_DETECTED;
        else if (fresh.status() == FreshnessStatus.STALE) quality = MarketDataQuality.STALE;
        else if (input.recovery() != MarketRecoveryState.READY) {
            quality = MarketDataQuality.RECOVERING;
        } else if (latest == null) quality = MarketDataQuality.UNKNOWN;
        else if (reconciliation == null
                || reconciliation.status() != MarketReconciliationResult.Status.CONSISTENT
                || input.gapReport() == null) quality = MarketDataQuality.RECOVERING;
        else quality = MarketDataQuality.HEALTHY;
        boolean ready = reasons.isEmpty() && input.connection() == MarketConnectionState.CONNECTED
                && input.recovery() == MarketRecoveryState.READY && quality == MarketDataQuality.HEALTHY;
        if (ready) reasons.add(MarketReadinessReasonCode.HEALTHY);
        List<MarketReadinessReasonCode> ordered = List.copyOf(reasons);
        return new MarketReadinessAssessment(input.subscription(),
                ready ? MarketReadiness.READY : MarketReadiness.NOT_READY,
                quality, ordered, latest, fresh.expectedLatestClosedOpenTime(), gap, conflict,
                input.liveBoundary(), asOf);
    }
}
