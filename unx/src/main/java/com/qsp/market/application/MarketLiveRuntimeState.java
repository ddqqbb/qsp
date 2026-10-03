package com.qsp.market.application;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.KlineKey;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Per-subscription transition lock and production closed-event gate. */
public final class MarketLiveRuntimeState implements LiveClosedEventGate {
    private final Map<MarketSubscription, Slot> slots = new ConcurrentHashMap<>();
    private final MarketReadinessEvaluator readiness;
    private final MeterRegistry meters;

    public MarketLiveRuntimeState(MarketReadinessEvaluator readiness) {
        this(readiness, null);
    }

    public MarketLiveRuntimeState(MarketReadinessEvaluator readiness, MeterRegistry meters) {
        this.readiness = Objects.requireNonNull(readiness);
        this.meters = meters;
    }

    public Slot slot(MarketSubscription subscription) {
        return slots.computeIfAbsent(subscription, ignored -> new Slot());
    }

    /** A GET can observe a missing slot without creating or changing runtime state. */
    public Snapshot snapshot(MarketSubscription subscription) {
        Slot slot = slots.get(subscription);
        if (slot == null) return new Snapshot(MarketConnectionState.DISCONNECTED,
                MarketRecoveryState.STARTING, null, null, null, false, null);
        synchronized (slot) {
            return new Snapshot(slot.connection, slot.state, slot.report, slot.reconciliation,
                    slot.boundary, slot.stopped, slot.lastMessageReceivedAt);
        }
    }

    public record Snapshot(MarketConnectionState connection, MarketRecoveryState recovery,
            MarketGapReport report, MarketReconciliationResult reconciliation,
            KlineKey boundary, boolean stopped, Instant lastMessageReceivedAt) { }

    @Override
    public boolean allows(MarketKlineEnvelope envelope) {
        MarketSubscription subscription = new MarketSubscription(envelope.kline().symbol(), envelope.kline().interval());
        Slot slot = slots.get(subscription);
        if (slot == null) return false;
        synchronized (slot) {
            return slot.connection == MarketConnectionState.CONNECTED
                    && slot.state == MarketRecoveryState.READY && slot.boundary != null
                    && envelope.kline().openTime().equals(subscription.interval().nextOpenTime(slot.boundary.openTime()))
                    && assess(slot, subscription, envelope.kline().key()).readiness() == MarketReadiness.READY;
        }
    }

    public MarketReadinessAssessment assess(MarketSubscription subscription) {
        Slot slot = slot(subscription);
        synchronized (slot) {
            KlineKey latest = slot.boundary;
            if (slot.report != null && slot.report.latestClosedOpenTime() != null
                    && (latest == null || slot.report.latestClosedOpenTime().isAfter(latest.openTime()))) {
                latest = new KlineKey(subscription.symbol(), subscription.interval(), slot.report.latestClosedOpenTime());
            }
            return assess(slot, subscription, latest);
        }
    }

    public MarketReadinessAssessment assessCandidate(MarketSubscription subscription, KlineKey candidate) {
        Slot slot = slot(subscription);
        synchronized (slot) { return assess(slot, subscription, candidate); }
    }

    private MarketReadinessAssessment assess(Slot slot, MarketSubscription subscription, KlineKey latest) {
        MarketReadinessAssessment result = readiness.assess(new MarketReadinessInput(subscription, slot.connection, slot.state,
                latest, slot.report, slot.reconciliation, slot.boundary, slot.stopped));
        if (meters != null) MarketMetricRecorder.increment(meters, "qsp.market.readiness.assessments", "symbol",
                subscription.symbol().value(), "interval", subscription.interval().externalValue(),
                "readiness", result.readiness().name(), "quality", result.dataQuality().name());
        return result;
    }

    public static final class Slot {
        MarketConnectionState connection = MarketConnectionState.DISCONNECTED;
        MarketRecoveryState state = MarketRecoveryState.STARTING;
        MarketReconciliationResult reconciliation;
        MarketGapReport report;
        MarketRuntimeRecoveryResult lastResult;
        KlineKey boundary;
        long epoch;
        long closedObservations;
        int reconciliationRestarts;
        boolean running;
        boolean stopped;
        Instant lastMessageReceivedAt;

        public synchronized MarketConnectionState connection() { return connection; }
        public synchronized MarketConnectionState observedConnection() {
            return stopped ? MarketConnectionState.DISCONNECTED : connection;
        }
        public synchronized MarketRecoveryState state() { return state; }
        public synchronized MarketReconciliationResult reconciliation() { return reconciliation; }
        public synchronized MarketGapReport report() { return report; }
        public synchronized MarketRuntimeRecoveryResult lastResult() { return lastResult; }
        public synchronized KlineKey boundary() { return boundary; }
    }
}
