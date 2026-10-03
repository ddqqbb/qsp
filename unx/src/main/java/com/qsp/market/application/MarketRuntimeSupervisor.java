package com.qsp.market.application;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.KlineProcessingPolicy;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketKline;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Gauge;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Stream-first, per-subscription serialized Market recovery and live ingress. */
public final class MarketRuntimeSupervisor implements MarketStreamListener, AutoCloseable {
    private static final Logger LOG = LoggerFactory.getLogger(MarketRuntimeSupervisor.class);
    private final MarketStreamGateway stream;
    private final MarketRecoveryCoordinator recovery;
    private final MarketReconciler reconciler;
    private final MarketKlineRepository repository;
    private final ProcessMarketKlineUseCase processor;
    private final MarketLiveRuntimeState state;
    private final MeterRegistry meters;
    private final List<MarketSubscription> subscriptions;
    private final ThreadPoolExecutor executor;
    private volatile boolean stopped;
    private boolean started;

    public MarketRuntimeSupervisor(MarketStreamGateway stream, MarketRecoveryCoordinator recovery,
            MarketReconciler reconciler, MarketKlineRepository repository,
            ProcessMarketKlineUseCase processor, MarketLiveRuntimeState state,
            MeterRegistry meters, List<MarketSubscription> subscriptions) {
        this.stream = Objects.requireNonNull(stream);
        this.recovery = Objects.requireNonNull(recovery);
        this.reconciler = Objects.requireNonNull(reconciler);
        this.repository = Objects.requireNonNull(repository);
        this.processor = Objects.requireNonNull(processor);
        this.state = Objects.requireNonNull(state);
        this.meters = Objects.requireNonNull(meters);
        this.subscriptions = List.copyOf(subscriptions);
        if (this.subscriptions.isEmpty()) throw new IllegalArgumentException("Market subscriptions required");
        for (MarketSubscription subscription : this.subscriptions) {
            MarketLiveRuntimeState.Slot slot = state.slot(subscription);
            for (MarketConnectionState connection : MarketConnectionState.values()) {
                try {
                    Gauge.builder("qsp.market.ws.connection.state", slot,
                            current -> current.observedConnection() == connection ? 1.0 : 0.0)
                            .tags("symbol", subscription.symbol().value(),
                                    "interval", subscription.interval().externalValue(),
                                    "state", connection.name()).register(meters);
                } catch (RuntimeException ignored) {
                    // A registry failure cannot prevent Market runtime startup.
                }
            }
        }
        int workers = Math.min(4, this.subscriptions.size());
        executor = new ThreadPoolExecutor(workers, workers, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(this.subscriptions.size()),
                runnable -> { Thread thread = new Thread(runnable, "qsp-market-recovery"); thread.setDaemon(true); return thread; },
                new ThreadPoolExecutor.AbortPolicy());
    }

    public synchronized void start() {
        if (started || stopped) return;
        started = true;
        for (MarketSubscription subscription : subscriptions) {
            MarketLiveRuntimeState.Slot slot = state.slot(subscription);
            try {
                stream.subscribe(subscription.symbol(), subscription.interval(), this);
            } catch (RuntimeException failure) {
                synchronized (slot) {
                    slot.boundary = null;
                    slot.state = MarketRecoveryState.FAILED;
                    slot.epoch++;
                }
                LOG.warn("Market stream startup failed subscription={} classification=SUBSCRIBE_FAILURE", subscription);
            }
        }
    }

    @Override
    public void onConnectionState(MarketSubscription subscription, MarketConnectionState connection) {
        MarketLiveRuntimeState.Slot slot = state.slot(subscription);
        synchronized (slot) {
            if (stopped || slot.stopped) return;
            slot.connection = connection;
            slot.boundary = null;
            slot.epoch++;
            if (connection == MarketConnectionState.CONNECTED) slot.reconciliationRestarts = 0;
            if (connection == MarketConnectionState.CONNECTED) slot.reconciliation = null;
            slot.state = switch (connection) {
                case CONNECTING -> MarketRecoveryState.CONNECTING;
                case CONNECTED -> MarketRecoveryState.INITIALIZING;
                case RECONNECTING -> MarketRecoveryState.RECONNECTING;
                case DISCONNECTED -> MarketRecoveryState.DISCONNECTED;
                case FAILED -> MarketRecoveryState.FAILED;
            };
        }
        if (connection == MarketConnectionState.CONNECTED) schedule(subscription, slot);
    }

    @Override
    public void onKline(MarketKlineEnvelope envelope) {
        MarketKline fact = envelope.kline();
        MarketSubscription subscription = new MarketSubscription(fact.symbol(), fact.interval());
        MarketLiveRuntimeState.Slot slot = state.slot(subscription);
        boolean recover = false;
        synchronized (slot) {
            if (stopped || slot.stopped) return;
            if (slot.lastMessageReceivedAt == null || envelope.receivedAt().isAfter(slot.lastMessageReceivedAt)) {
                slot.lastMessageReceivedAt = envelope.receivedAt();
            }
            if (fact.state() == KlineState.CLOSED) slot.closedObservations++;
            KlineProcessingPolicy policy = KlineProcessingPolicy.RECOVERY;
            if (slot.connection == MarketConnectionState.CONNECTED
                    && slot.state == MarketRecoveryState.READY && slot.boundary != null
                    && fact.openTime().isAfter(slot.boundary.openTime())) {
                Instant next = subscription.interval().nextOpenTime(slot.boundary.openTime());
                if (fact.state() == KlineState.CLOSED && fact.openTime().isAfter(next)) {
                    try {
                        meters.counter("qsp.market.gap.detected", "symbol", subscription.symbol().value(),
                                "interval", subscription.interval().externalValue()).increment();
                    } catch (RuntimeException ignored) {
                        // Gap handling remains authoritative when telemetry fails.
                    }
                    slot.state = MarketRecoveryState.INITIALIZING;
                    slot.boundary = null;
                    slot.reconciliation = null;
                    slot.epoch++;
                    recover = true;
                } else if (fact.state() == KlineState.CLOSED
                        && fact.openTime().equals(next)
                        && state.assessCandidate(subscription, fact.key()).readiness() != MarketReadiness.READY) {
                    slot.state = MarketRecoveryState.INITIALIZING;
                    slot.boundary = null;
                    slot.epoch++;
                    recover = true;
                } else {
                    policy = KlineProcessingPolicy.LIVE;
                }
            }
            if (policy == KlineProcessingPolicy.RECOVERY && fact.state() == KlineState.CLOSED) {
                meters.counter("qsp.market.live_progression.suppressed", "reason",
                        recover ? "CLOSED_GAP" : "RECOVERY_OR_HISTORY").increment();
            }
            try {
                KlineProcessingResult result = processor.process(envelope, policy);
                if (result.reasonCode() == KlineProcessingReasonCode.CLOSED_DATA_CONFLICT) {
                    slot.state = MarketRecoveryState.DEGRADED;
                    slot.boundary = null;
                    slot.epoch++;
                    slot.reconciliation = new MarketReconciliationResult(
                            MarketReconciliationResult.Status.CONFLICT, fact.openTime(),
                            subscription.interval().nextOpenTime(fact.openTime()), fact.key(), "STREAM_CLOSED_CONFLICT");
                } else if (policy == KlineProcessingPolicy.LIVE && fact.state() == KlineState.CLOSED
                        && result.firstCloseTransition() && result.closedEventCreated()) {
                    slot.boundary = fact.key();
                }
            } catch (RuntimeException failure) {
                slot.state = MarketRecoveryState.FAILED;
                slot.boundary = null;
                slot.epoch++;
                recover = true;
                LOG.warn("Market stream persistence failed subscription={} classification=PROCESSING_FAILURE", subscription);
            }
        }
        if (recover) schedule(subscription, slot);
    }

    private void schedule(MarketSubscription subscription, MarketLiveRuntimeState.Slot slot) {
        long epoch;
        synchronized (slot) {
            if (stopped || slot.stopped || slot.connection != MarketConnectionState.CONNECTED || slot.running
                    || (slot.reconciliation != null
                        && slot.reconciliation.status() == MarketReconciliationResult.Status.CONFLICT)) return;
            slot.running = true;
            epoch = slot.epoch;
        }
        try {
            executor.execute(() -> runRecovery(subscription, slot, epoch));
        } catch (RejectedExecutionException rejected) {
            synchronized (slot) {
                slot.running = false;
                slot.state = MarketRecoveryState.FAILED;
                slot.boundary = null;
            }
            LOG.warn("Market recovery scheduling rejected subscription={}", subscription);
        }
    }

    private void runRecovery(MarketSubscription subscription, MarketLiveRuntimeState.Slot slot, long epoch) {
        try {
            MarketRecoveryResult result = recovery.recover(subscription, backfill -> continueRecovery(
                    subscription, slot, epoch, backfill));
            synchronized (slot) {
                if (slot.epoch == epoch && result.state() != MarketRecoveryState.READY) {
                    slot.state = result.state() == MarketRecoveryState.DEGRADED
                            ? MarketRecoveryState.DEGRADED : MarketRecoveryState.FAILED;
                    slot.boundary = null;
                }
                if (slot.epoch == epoch) {
                    slot.lastResult = new MarketRuntimeRecoveryResult(result, slot.reconciliation, slot.boundary);
                }
            }
        } catch (RuntimeException failure) {
            synchronized (slot) {
                if (slot.epoch == epoch) {
                    slot.state = MarketRecoveryState.FAILED;
                    slot.boundary = null;
                }
            }
            LOG.warn("Market recovery failed subscription={} classification=RUNTIME_FAILURE", subscription);
        } finally {
            synchronized (slot) { slot.running = false; }
            // A connection or gap transition during a running episode needs a new episode.
            synchronized (slot) {
                if (slot.epoch != epoch && slot.connection == MarketConnectionState.CONNECTED && !stopped) {
                    schedule(subscription, slot);
                }
            }
        }
    }

    private MarketRecoveryResult continueRecovery(MarketSubscription subscription,
            MarketLiveRuntimeState.Slot slot, long epoch, MarketRecoveryResult backfill) {
        MarketGapReport before = recovery.inspectCurrent(subscription);
        Instant end = before.expectedLatestClosedOpenTime().plus(subscription.interval().duration());
        if (before.latestClosedOpenTime() != null) {
            Instant latestEnd = subscription.interval().nextOpenTime(before.latestClosedOpenTime());
            if (latestEnd.isAfter(end)) end = latestEnd;
        }
        long observationsBefore;
        synchronized (slot) {
            if (slot.epoch != epoch || slot.connection != MarketConnectionState.CONNECTED
                    || (slot.reconciliation != null
                        && slot.reconciliation.status() == MarketReconciliationResult.Status.CONFLICT)) {
                return finish(backfill, MarketRecoveryState.DISCONNECTED, before);
            }
            slot.state = MarketRecoveryState.RECONCILING;
            observationsBefore = slot.closedObservations;
        }
        MarketReconciliationResult comparison = reconciler.reconcile(subscription, end,
                backfill.startedAt().plus(recovery.settings().overallRecoveryTimeout()));
        meters.counter("qsp.market.reconciliation.runs", "status", comparison.status().name()).increment();
        if (comparison.status() == MarketReconciliationResult.Status.CONFLICT) {
            meters.counter("qsp.market.reconciliation.conflicts").increment();
            LOG.warn("Market CLOSED conflict subscription={} key={} reason={}", subscription,
                    comparison.evidenceKey(), comparison.reason());
        }
        synchronized (slot) {
            if (stopped || slot.stopped || slot.epoch != epoch
                    || slot.connection != MarketConnectionState.CONNECTED) {
                return finish(backfill, MarketRecoveryState.DISCONNECTED, backfill.finalReport());
            }
            slot.reconciliation = comparison;
            if (comparison.status() != MarketReconciliationResult.Status.CONSISTENT) {
                return finish(backfill, comparison.status() == MarketReconciliationResult.Status.CONFLICT
                        ? MarketRecoveryState.DEGRADED : MarketRecoveryState.FAILED, backfill.finalReport());
            }
            if (!recovery.withinDeadline(backfill.startedAt())) {
                return finish(backfill, MarketRecoveryState.FAILED, before);
            }
            if (slot.closedObservations != observationsBefore) {
                if (++slot.reconciliationRestarts <= 3) slot.epoch++;
                return finish(backfill, MarketRecoveryState.FAILED, before);
            }
            MarketGapReport finalReport = recovery.inspectCurrent(subscription);
            slot.report = finalReport;
            if (finalReport.latestClosedOpenTime() == null || finalReport.stale()
                    || !finalReport.missingRanges().isEmpty()
                    || !finalReport.latestClosedOpenTime().isBefore(comparison.toExclusive())) {
                return finish(backfill, MarketRecoveryState.FAILED, finalReport);
            }
            MarketKline latest = repository.latestClosed(subscription.symbol(), subscription.interval()).orElse(null);
            if (latest == null || !latest.openTime().equals(finalReport.latestClosedOpenTime())) {
                return finish(backfill, MarketRecoveryState.FAILED, finalReport);
            }
            if (!recovery.withinDeadline(backfill.startedAt())) {
                return finish(backfill, MarketRecoveryState.FAILED, finalReport);
            }
            slot.boundary = latest.key();
            slot.state = MarketRecoveryState.READY;
            meters.counter("qsp.market.live_boundary.established").increment();
            return finish(backfill, MarketRecoveryState.READY, finalReport);
        }
    }

    private static MarketRecoveryResult finish(MarketRecoveryResult previous, MarketRecoveryState state,
            MarketGapReport report) {
        return new MarketRecoveryResult(previous.subscription(), previous.recoveryRunId(),
                previous.startedAt(), previous.completedAt(), previous.startingReport(), report,
                state, previous.outcome(), previous.historyFailureClassification(),
                previous.pagesRequested(), previous.networkAttempts(), previous.retryCount(),
                previous.observationsProcessed());
    }

    @Override
    public synchronized void close() {
        if (stopped) return;
        stopped = true;
        for (MarketSubscription subscription : subscriptions) {
            MarketLiveRuntimeState.Slot slot = state.slot(subscription);
            synchronized (slot) {
                slot.stopped = true;
                slot.boundary = null;
                slot.state = MarketRecoveryState.DISCONNECTED;
                slot.epoch++;
            }
        }
        executor.shutdownNow();
        for (MarketSubscription subscription : subscriptions) {
            stream.unsubscribe(subscription.symbol(), subscription.interval());
        }
        stream.close();
    }
}
