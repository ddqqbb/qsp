package com.qsp.market.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.domain.ClosedKlineFacts;
import com.qsp.market.domain.KlineProcessingPolicy;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketKline;
import java.time.Instant;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Compares a bounded REST overlap with durable CLOSED facts, without repairing conflicts. */
public final class MarketReconciler {
    private final MarketHistoryGateway history;
    private final MarketKlineRepository repository;
    private final ProcessMarketKlineUseCase processor;
    private final QspClock clock;
    private final int bars;
    private final MarketRecoverySettings settings;
    private final RecoveryRetryWaiter waiter;

    public MarketReconciler(MarketHistoryGateway history, MarketKlineRepository repository,
            ProcessMarketKlineUseCase processor, QspClock clock, int bars) {
        this(history, repository, processor, clock, bars, null, null);
    }

    public MarketReconciler(MarketHistoryGateway history, MarketKlineRepository repository,
            ProcessMarketKlineUseCase processor, QspClock clock, int bars,
            MarketRecoverySettings settings, RecoveryRetryWaiter waiter) {
        this.history = Objects.requireNonNull(history);
        this.repository = Objects.requireNonNull(repository);
        this.processor = Objects.requireNonNull(processor);
        this.clock = Objects.requireNonNull(clock);
        if (bars < 2 || bars > 20) throw new IllegalArgumentException("reconciliationBars must be 2..20");
        this.bars = bars;
        if ((settings == null) != (waiter == null)) {
            throw new IllegalArgumentException("Recovery retry settings and waiter must be supplied together");
        }
        this.settings = settings;
        this.waiter = waiter;
    }

    public MarketReconciliationResult reconcile(MarketSubscription subscription, Instant toExclusive,
            Instant deadline) {
        Objects.requireNonNull(subscription);
        Objects.requireNonNull(toExclusive);
        Instant from = toExclusive.minus(subscription.interval().duration().multipliedBy(bars));
        try {
            List<MarketKline> rest = fetch(subscription, from, toExclusive, deadline);
            if (rest == null || rest.size() > bars) return result(MarketReconciliationResult.Status.FAILED,
                    from, toExclusive, null, "INVALID_RESPONSE");
            List<MarketKline> ordered = rest.stream().sorted(Comparator.comparing(MarketKline::openTime)).toList();
            Instant prior = null;
            for (MarketKline fact : ordered) {
                if (fact == null || !fact.symbol().equals(subscription.symbol())
                        || fact.interval() != subscription.interval() || fact.state() != KlineState.CLOSED
                        || fact.openTime().isBefore(from) || !fact.openTime().isBefore(toExclusive)
                        || !fact.closeTime().isBefore(toExclusive)
                        || fact.openTime().getNano() != 0
                        || Math.floorMod(fact.openTime().getEpochSecond(),
                                subscription.interval().duration().getSeconds()) != 0
                        || fact.closeTime().isAfter(subscription.interval().nextOpenTime(fact.openTime()))
                        || (prior != null && !fact.openTime().isAfter(prior))) {
                    return result(MarketReconciliationResult.Status.FAILED, from, toExclusive,
                            fact == null ? null : fact.key(), "INVALID_RESPONSE");
                }
                prior = fact.openTime();
            }
            List<MarketKline> local = repository.closedRange(subscription.symbol(), subscription.interval(),
                    from, toExclusive, null, bars);
            for (MarketKline fact : local) {
                if (ordered.stream().noneMatch(row -> row.key().equals(fact.key()))) {
                    return result(MarketReconciliationResult.Status.INCOMPLETE, from, toExclusive,
                            fact.key(), "REST_MISSING_PERSISTED_CLOSED");
                }
            }
            for (MarketKline fact : ordered) {
                MarketKline persisted = repository.findByKey(fact.key()).orElse(null);
                if (persisted == null || persisted.state() != KlineState.CLOSED) {
                    KlineProcessingResult write = processor.process(new MarketKlineEnvelope(fact,
                            MarketDataSource.BINANCE, MarketDataChannel.REST, clock.now(),
                            UUID.randomUUID().toString()), KlineProcessingPolicy.RECOVERY);
                    if (write.reasonCode() == KlineProcessingReasonCode.CLOSED_DATA_CONFLICT) {
                        return result(MarketReconciliationResult.Status.CONFLICT, from, toExclusive,
                                fact.key(), "CLOSED_FACTS_DIFFER");
                    }
                    persisted = repository.findByKey(fact.key()).orElse(null);
                }
                if (persisted == null || persisted.state() != KlineState.CLOSED) {
                    return result(MarketReconciliationResult.Status.INCOMPLETE, from, toExclusive,
                            fact.key(), "PERSISTENCE_NOT_CLOSED");
                }
                if (!ClosedKlineFacts.same(persisted, fact)) {
                    return result(MarketReconciliationResult.Status.CONFLICT, from, toExclusive,
                            fact.key(), "CLOSED_FACTS_DIFFER");
                }
            }
            if (ordered.isEmpty()) return result(MarketReconciliationResult.Status.INCOMPLETE,
                    from, toExclusive, null, "REST_OVERLAP_EMPTY");
            return result(MarketReconciliationResult.Status.CONSISTENT, from, toExclusive, null, "CONSISTENT");
        } catch (RuntimeException failure) {
            return result(MarketReconciliationResult.Status.FAILED, from, toExclusive, null,
                    "RECONCILIATION_FAILED");
        }
    }

    private List<MarketKline> fetch(MarketSubscription subscription, Instant from, Instant to,
            Instant deadline) {
        int attempts = 0;
        while (true) {
            if (!clock.now().isBefore(deadline)) throw new IllegalStateException("Reconciliation deadline exceeded");
            attempts++;
            try {
                List<MarketKline> page = history.queryKlines(subscription.symbol(), subscription.interval(),
                        from, to, bars);
                if (!clock.now().isBefore(deadline)) throw new IllegalStateException("Reconciliation deadline exceeded");
                return page;
            } catch (MarketHistoryException failure) {
                if (settings == null || attempts >= settings.maxAttemptsPerPage()
                        || !retryable(failure.classification())) throw failure;
                Duration delay = settings.retryDelay();
                if (failure.classification() == MarketHistoryException.Classification.RATE_LIMIT
                        && failure.retryAfter() != null && failure.retryAfter().compareTo(delay) > 0) {
                    delay = failure.retryAfter();
                }
                if (delay.compareTo(settings.maxRetryDelay()) > 0) delay = settings.maxRetryDelay();
                if (!clock.now().plus(delay).isBefore(deadline)) {
                    throw new IllegalStateException("Reconciliation deadline exceeded");
                }
                waiter.await(delay);
            }
        }
    }

    private static boolean retryable(MarketHistoryException.Classification classification) {
        return classification == MarketHistoryException.Classification.TIMEOUT
                || classification == MarketHistoryException.Classification.RATE_LIMIT
                || classification == MarketHistoryException.Classification.TEMPORARY_TRANSPORT
                || classification == MarketHistoryException.Classification.SERVER_ERROR;
    }

    private static MarketReconciliationResult result(MarketReconciliationResult.Status status,
            Instant from, Instant to, com.qsp.market.domain.KlineKey key, String reason) {
        return new MarketReconciliationResult(status, from, to, key, reason);
    }
}
