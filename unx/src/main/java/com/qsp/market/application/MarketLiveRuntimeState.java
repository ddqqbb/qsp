package com.qsp.market.application;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.domain.KlineKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Per-subscription transition lock and production closed-event gate. */
public final class MarketLiveRuntimeState implements LiveClosedEventGate {
    private final Map<MarketSubscription, Slot> slots = new ConcurrentHashMap<>();

    public Slot slot(MarketSubscription subscription) {
        return slots.computeIfAbsent(subscription, ignored -> new Slot());
    }

    @Override
    public boolean allows(MarketKlineEnvelope envelope) {
        Slot slot = slots.get(new MarketSubscription(envelope.kline().symbol(), envelope.kline().interval()));
        if (slot == null) return false;
        synchronized (slot) {
            return slot.connection == MarketConnectionState.CONNECTED
                    && slot.state == MarketRecoveryState.READY && slot.boundary != null
                    && envelope.kline().openTime().isAfter(slot.boundary.openTime());
        }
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

        public synchronized MarketConnectionState connection() { return connection; }
        public synchronized MarketRecoveryState state() { return state; }
        public synchronized MarketReconciliationResult reconciliation() { return reconciliation; }
        public synchronized MarketGapReport report() { return report; }
        public synchronized MarketRuntimeRecoveryResult lastResult() { return lastResult; }
        public synchronized KlineKey boundary() { return boundary; }
    }
}
