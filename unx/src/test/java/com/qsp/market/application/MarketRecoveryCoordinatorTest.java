package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.domain.*;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MarketRecoveryCoordinatorTest {
    private static final Instant BASE = Instant.parse("2026-10-02T11:00:00Z");
    private static final MarketSubscription BTC = new MarketSubscription(new MarketSymbol("BTCUSDT"),
            MarketInterval.FIFTEEN_MINUTES);
    private final MutableTestQspClock clock = new MutableTestQspClock(BASE.plus(Duration.ofMinutes(91)));
    private final MemoryRepository db = new MemoryRepository();
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicInteger events = new AtomicInteger();
    private final SimpleMeterRegistry meters = new SimpleMeterRegistry();
    private MarketRecoverySettings bounds = settings(2, 20, Duration.ofHours(3),
            Duration.ofMinutes(2), Duration.ofHours(1));

    @Test
    void metricFailuresKeepRecoveryOutcomeAndReleaseSingleFlight() {
        for (int i = 0; i < 6; i++) seed(i);
        var success = coordinator((s, i, from, to, limit) -> List.of(),
                new ThrowingMarketMeterRegistry("qsp.market.recovery.run", Failure.INCREMENT));
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED, success.recover(BTC).outcome());
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED, success.recover(BTC).outcome());

        db.rows.clear();
        seed(0);
        var failed = coordinator((s, i, from, to, limit) -> {
            throw new MarketHistoryException(MarketHistoryException.Classification.CLIENT_REQUEST_ERROR,
                    400, null, null);
        }, new ThrowingMarketMeterRegistry("qsp.market.recovery.failure", Failure.INCREMENT));
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED, failed.recover(BTC).outcome());
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED, failed.recover(BTC).outcome());

        var gap = coordinator((s, i, from, to, limit) -> {
            throw new MarketHistoryException(MarketHistoryException.Classification.CLIENT_REQUEST_ERROR,
                    400, null, null);
        }, new ThrowingMarketMeterRegistry("qsp.market.gap.detected", Failure.INCREMENT));
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED, gap.recover(BTC).outcome());
    }

    @Test
    void recentDbNeedsNoRestAndNeverReady() {
        for (int i = 0; i < 6; i++) seed(i);
        var result = coordinator((s, i, from, to, limit) -> { calls.incrementAndGet(); return List.of(); })
                .recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED, result.outcome());
        assertEquals(MarketRecoveryState.RECONCILING, result.state());
        assertEquals(0, calls.get());
        assertEquals(1, count("qsp.market.recovery.run", BTC));
        assertEquals(0, count("qsp.market.recovery.failure", BTC));
        assertEquals(0, count("qsp.market.gap.detected", BTC));
    }

    @Test
    void unsuccessfulContinuationCountsOneTerminalFailureWithoutChangingOutcome() {
        for (int i = 0; i < 6; i++) seed(i);
        var result = coordinator(this::history).recover(BTC, backfill -> new MarketRecoveryResult(
                backfill.subscription(), backfill.recoveryRunId(), backfill.startedAt(), backfill.completedAt(),
                backfill.startingReport(), backfill.finalReport(), MarketRecoveryState.DEGRADED,
                backfill.outcome(), backfill.historyFailureClassification(), backfill.pagesRequested(),
                backfill.networkAttempts(), backfill.retryCount(), backfill.observationsProcessed()));
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED, result.outcome());
        assertEquals(MarketRecoveryState.DEGRADED, result.state());
        assertEquals(1, count("qsp.market.recovery.run", BTC));
        assertEquals(1, count("qsp.market.recovery.failure", BTC));
    }

    @Test
    void emptyDbBootstrapIsBoundedAndRecoverySuppressesEvents() {
        bounds = settings(2, 20, Duration.ofHours(3), Duration.ofMinutes(2),
                Duration.ofMinutes(150));
        var result = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(MarketRecoveryState.RECONCILING, result.state());
        assertEquals(10, db.rows.size());
        assertEquals(0, events.get());
        assertEquals(FreshnessStatus.FRESH, result.finalReport().freshness());
        assertTrue(result.finalReport().missingRanges().isEmpty());
        assertTrue(calls.get() <= bounds.maxPagesPerRun());
    }

    @Test
    void internalAndTrailingGapsUsePagesAndConverge() {
        seed(0); seed(2);
        var result = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(6, db.rows.size());
        assertTrue(result.pagesRequested() >= 2);
        assertEquals(0, events.get());
        assertEquals(1, count("qsp.market.recovery.run", BTC));
        assertEquals(1, count("qsp.market.gap.detected", BTC));
        assertEquals(0, count("qsp.market.recovery.failure", BTC));
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED,
                coordinator(this::history).recover(BTC).outcome());
    }

    @Test
    void partialRunRestartRecomputesFromDurableFacts() {
        seed(0);
        MarketHistoryGateway failing = (s, i, from, to, limit) -> {
            if (calls.incrementAndGet() >= 2) {
                throw new MarketHistoryException(MarketHistoryException.Classification.TIMEOUT, null, null, null);
            }
            return rows(s, i, from, to, limit);
        };
        var first = coordinator(failing).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_RETRY_EXHAUSTED, first.outcome());
        assertTrue(db.rows.size() > 1);
        int before = db.rows.size();
        calls.set(0);
        var second = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, second.outcome());
        assertEquals(6, db.rows.size());
        assertTrue(db.rows.size() > before);
        assertEquals(0, events.get());
    }

    @Test
    void maxPagesAndLookbackFailWithoutUnboundedCalls() {
        seed(0);
        bounds = settings(1, 2, Duration.ofHours(3), Duration.ofMinutes(2),
                Duration.ofHours(1));
        var limited = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.MAX_PAGES_EXCEEDED, limited.outcome());
        assertEquals(2, calls.get());
        assertEquals(MarketRecoveryState.FAILED, limited.state());
        assertEquals(1, count("qsp.market.recovery.failure", BTC));

        calls.set(0);
        bounds = settings(2, 20, Duration.ofMinutes(30), Duration.ofMinutes(2),
                Duration.ofMinutes(30));
        var old = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.MAX_LOOKBACK_EXCEEDED, old.outcome());
        assertEquals(0, calls.get());
    }

    @Test
    void persistedTailJustBeforeInspectionWindowIsRecovered() {
        bounds = settings(2, 20, Duration.ofHours(1), Duration.ofMinutes(2),
                Duration.ofMinutes(30));
        seed(1); // 11:15 is immediately before the 11:30 inspection window.
        var result = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(5, db.rows.size());
        assertEquals(0, events.get());
    }

    @Test
    void largeGapPaginatesByTimeWithinPageBudget() {
        clock.advance(Duration.ofHours(6));
        bounds = settings(2, 20, Duration.ofHours(8), Duration.ofMinutes(2),
                Duration.ofHours(1));
        seed(0);
        var result = coordinator(this::history).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(15, result.pagesRequested());
        assertEquals(30, db.rows.size());
        assertEquals(0, events.get());
        assertEquals(1, count("qsp.market.gap.detected", BTC));
    }

    @Test
    void clockDeadlineStopsAfterGatewayAndEmptyPageCannotSucceed() {
        seed(0);
        var timed = coordinator((s, i, from, to, limit) -> {
            clock.advance(Duration.ofMinutes(3));
            return rows(s, i, from, to, limit);
        }).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, timed.outcome());
        assertEquals(MarketRecoveryState.FAILED, timed.state());
        assertEquals(1, count("qsp.market.recovery.failure", BTC));

        clock.advance(Duration.ofMinutes(-3));
        var empty = coordinator((s, i, from, to, limit) -> List.of()).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.GAP_REMAINS, empty.outcome());
    }

    @Test
    void invalidPageAndPermanentFailureStopWithoutRetry() {
        seed(0);
        var invalid = coordinator((s, i, from, to, limit) -> List.of(kline(s, i, to)))
                .recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.INVALID_HISTORY_RESPONSE, invalid.outcome());
        var failed = coordinator((s, i, from, to, limit) -> {
            calls.incrementAndGet();
            throw new MarketHistoryException(MarketHistoryException.Classification.CLIENT_REQUEST_ERROR,
                    400, null, null);
        }).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED, failed.outcome());
        assertEquals(1, calls.get());
    }

    @Test
    void transientTimeoutRateLimitAndServerFailureExhaustExactAttempts() {
        seed(0);
        int failedRuns = 0;
        for (MarketHistoryException.Classification classification : List.of(
                MarketHistoryException.Classification.TIMEOUT,
                MarketHistoryException.Classification.RATE_LIMIT,
                MarketHistoryException.Classification.SERVER_ERROR,
                MarketHistoryException.Classification.TEMPORARY_TRANSPORT)) {
            calls.set(0);
            var failed = coordinator((s, i, from, to, limit) -> {
                calls.incrementAndGet();
                throw new MarketHistoryException(classification, classification
                        == MarketHistoryException.Classification.RATE_LIMIT ? 429 : null,
                        Duration.ofSeconds(30), null);
            }).recover(BTC);
            assertEquals(MarketRecoveryResult.Outcome.HISTORY_RETRY_EXHAUSTED, failed.outcome());
            assertEquals(MarketRecoveryState.FAILED, failed.state());
            assertEquals(3, calls.get());
            assertEquals(1, failed.pagesRequested());
            assertEquals(3, failed.networkAttempts());
            assertEquals(2, failed.retryCount());
            assertEquals(++failedRuns, count("qsp.market.recovery.failure", BTC));
        }
    }

    @Test
    void timeoutThenSuccessRetriesSameLogicalPageWithoutLiveEvent() {
        seed(0);
        List<Instant> starts = new ArrayList<>();
        List<Duration> waits = new ArrayList<>();
        MarketHistoryGateway gateway = (s, i, from, to, limit) -> {
            starts.add(from);
            if (starts.size() == 1) {
                throw new MarketHistoryException(MarketHistoryException.Classification.TIMEOUT,
                        null, null, null);
            }
            return rows(s, i, from, to, limit);
        };
        var result = coordinator(gateway, delay -> { waits.add(delay); clock.advance(delay); }).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(MarketRecoveryState.RECONCILING, result.state());
        assertEquals(starts.get(0), starts.get(1));
        assertEquals(List.of(Duration.ofSeconds(1)), waits);
        assertEquals(result.pagesRequested() + 1, result.networkAttempts());
        assertEquals(1, result.retryCount());
        assertEquals(6, db.rows.size());
        assertEquals(0, events.get());
        assertEquals(1, count("qsp.market.recovery.run", BTC));
        assertEquals(0, count("qsp.market.recovery.failure", BTC));
    }

    @Test
    void serverAndTransportFailuresRetryAndConverge() {
        for (MarketHistoryException.Classification classification : List.of(
                MarketHistoryException.Classification.SERVER_ERROR,
                MarketHistoryException.Classification.TEMPORARY_TRANSPORT)) {
            db.rows.clear();
            seed(0);
            calls.set(0);
            var result = coordinator((s, i, from, to, limit) -> {
                if (calls.incrementAndGet() == 1) {
                    throw new MarketHistoryException(classification, null, null, null);
                }
                return rows(s, i, from, to, limit);
            }).recover(BTC);
            assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
            assertEquals(1, result.retryCount());
            assertEquals(6, db.rows.size());
            assertEquals(0, events.get());
        }
    }

    @Test
    void rateLimitRespectsCappedRetryAfterOnSamePage() {
        seed(0);
        List<Duration> waits = new ArrayList<>();
        List<Instant> starts = new ArrayList<>();
        var result = coordinator((s, i, from, to, limit) -> {
            starts.add(from);
            if (starts.size() == 1) {
                throw new MarketHistoryException(MarketHistoryException.Classification.RATE_LIMIT,
                        429, Duration.ofMinutes(1), null);
            }
            return rows(s, i, from, to, limit);
        }, delay -> { waits.add(delay); clock.advance(delay); }).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(List.of(Duration.ofSeconds(30)), waits);
        assertEquals(starts.get(0), starts.get(1));
        assertEquals(1, result.retryCount());
    }

    @Test
    void deadlinePreventsRetryBeforeAndAfterWait() {
        seed(0);
        bounds = new MarketRecoverySettings(2, 20, Duration.ofHours(3), Duration.ofSeconds(5),
                Duration.ofHours(1), 3, Duration.ofSeconds(1), Duration.ofSeconds(30));
        List<Duration> waits = new ArrayList<>();
        var before = coordinator((s, i, from, to, limit) -> {
            calls.incrementAndGet();
            throw new MarketHistoryException(MarketHistoryException.Classification.RATE_LIMIT,
                    429, Duration.ofSeconds(30), null);
        }, waits::add).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, before.outcome());
        assertEquals(1, calls.get());
        assertTrue(waits.isEmpty());

        calls.set(0);
        var afterCall = coordinator((s, i, from, to, limit) -> {
            calls.incrementAndGet();
            clock.advance(Duration.ofSeconds(6));
            throw new MarketHistoryException(MarketHistoryException.Classification.TIMEOUT,
                    null, null, null);
        }, waits::add).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, afterCall.outcome());
        assertEquals(1, calls.get());
        assertTrue(waits.isEmpty());

        calls.set(0);
        var afterWait = coordinator((s, i, from, to, limit) -> {
            calls.incrementAndGet();
            throw new MarketHistoryException(MarketHistoryException.Classification.TIMEOUT,
                    null, null, null);
        }, delay -> clock.advance(Duration.ofSeconds(6))).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, afterWait.outcome());
        assertEquals(1, calls.get());
    }

    @Test
    void exhaustedRunReleasesSingleFlightForLaterRecovery() {
        seed(0);
        var failing = new java.util.concurrent.atomic.AtomicBoolean(true);
        var coordinator = coordinator((s, i, from, to, limit) -> {
            if (failing.get()) {
                throw new MarketHistoryException(MarketHistoryException.Classification.SERVER_ERROR,
                        503, null, null);
            }
            return rows(s, i, from, to, limit);
        });
        var first = coordinator.recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_RETRY_EXHAUSTED, first.outcome());
        assertEquals(MarketRecoveryState.FAILED, coordinator.state(BTC));
        failing.set(false);
        var second = coordinator.recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, second.outcome());
        assertEquals(2, count("qsp.market.recovery.run", BTC));
        assertEquals(1, count("qsp.market.recovery.failure", BTC));
        assertEquals(MarketRecoveryState.RECONCILING, coordinator.state(BTC));
        assertEquals(0, events.get());
    }

    @Test
    void protocolAndMappingFailuresDoNotRetry() {
        seed(0);
        for (MarketHistoryException.Classification classification : List.of(
                MarketHistoryException.Classification.PROTOCOL_ERROR,
                MarketHistoryException.Classification.MAPPING_ERROR)) {
            calls.set(0);
            var result = coordinator((s, i, from, to, limit) -> {
                calls.incrementAndGet();
                throw new MarketHistoryException(classification, null, null, null);
            }).recover(BTC);
            assertEquals(MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED, result.outcome());
            assertEquals(classification, result.historyFailureClassification());
            assertEquals(1, calls.get());
            assertEquals(0, result.retryCount());
        }
    }

    @Test
    void sameSubscriptionIsRejectedWhileAnotherSubscriptionCanRun() throws Exception {
        seed(0);
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        MarketHistoryGateway blocked = (s, i, from, to, limit) -> {
            if (s.equals(BTC.symbol())) {
                entered.countDown();
                try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new RuntimeException(e); }
            }
            return rows(s, i, from, to, limit);
        };
        var coordinator = coordinator(blocked);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var first = executor.submit(() -> coordinator.recover(BTC));
            assertTrue(entered.await(5, TimeUnit.SECONDS));
            assertEquals(MarketRecoveryResult.Outcome.ALREADY_RUNNING, coordinator.recover(BTC).outcome());
            assertEquals(1, count("qsp.market.recovery.run", BTC));
            var eth = new MarketSubscription(new MarketSymbol("ETHUSDT"), BTC.interval());
            assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, coordinator.recover(eth).outcome());
            release.countDown();
            assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, first.get().outcome());
            assertEquals(1, count("qsp.market.recovery.run", BTC));
        }
    }

    private void seed(int index) {
        MarketKline kline = kline(BTC.symbol(), BTC.interval(), BASE.plus(BTC.interval().duration()
                .multipliedBy(index)));
        db.write(new MarketKlineWrite(kline, MarketDataSource.BINANCE, clock.now()));
    }

    private MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway) {
        return coordinator(gateway, delay -> clock.advance(delay));
    }

    private MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway, RecoveryRetryWaiter waiter) {
        return coordinator(gateway, waiter, meters);
    }

    private MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway, SimpleMeterRegistry registry) {
        return coordinator(gateway, delay -> clock.advance(delay), registry);
    }

    private MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway, RecoveryRetryWaiter waiter,
            SimpleMeterRegistry registry) {
        var processor = new ProcessMarketKlineUseCase(db, registry, ignored -> false,
                event -> events.incrementAndGet(), clock);
        return new MarketRecoveryCoordinator(db, gateway, new MarketGapDetector(),
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)), processor, clock, bounds,
                waiter, registry);
    }

    private double count(String name, MarketSubscription subscription) {
        var counter = meters.find(name).tags("symbol", subscription.symbol().value(),
                "interval", subscription.interval().externalValue()).counter();
        return counter == null ? 0 : counter.count();
    }

    private static MarketRecoverySettings settings(int pageSize, int maxPages, Duration lookback,
            Duration timeout, Duration bootstrap) {
        return new MarketRecoverySettings(pageSize, maxPages, lookback, timeout, bootstrap,
                3, Duration.ofSeconds(1), Duration.ofSeconds(30));
    }

    private List<MarketKline> history(MarketSymbol symbol, MarketInterval interval,
            Instant from, Instant to, int limit) {
        calls.incrementAndGet();
        return rows(symbol, interval, from, to, limit);
    }

    private static List<MarketKline> rows(MarketSymbol symbol, MarketInterval interval,
            Instant from, Instant to, int limit) {
        List<MarketKline> result = new ArrayList<>();
        for (Instant at = from; at.isBefore(to) && result.size() < limit; at = at.plus(interval.duration())) {
            result.add(kline(symbol, interval, at));
        }
        return result;
    }

    private static MarketKline kline(MarketSymbol symbol, MarketInterval interval, Instant at) {
        return new MarketKline(UUID.randomUUID(), symbol, interval, at,
                at.plus(interval.duration()).minusMillis(1), BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, 1,
                BigDecimal.ZERO, BigDecimal.ZERO, KlineState.CLOSED, null);
    }

    private static final class MemoryRepository implements MarketKlineRepository {
        final Map<KlineKey, MarketKline> rows = new ConcurrentHashMap<>();

        @Override public Optional<MarketKline> findByKey(KlineKey key) { return Optional.ofNullable(rows.get(key)); }
        @Override public KlineWriteResult write(MarketKlineWrite command) {
            MarketKline previous = rows.putIfAbsent(command.kline().key(), command.kline());
            return new KlineWriteResult(command.kline().key(), previous == null ? null : KlineState.CLOSED,
                    KlineState.CLOSED, previous == null ? KlineWriteResult.Outcome.INSERTED_CLOSED
                            : KlineWriteResult.Outcome.DUPLICATE_CLOSED);
        }
        @Override public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
            return rows.values().stream().filter(k -> k.symbol().equals(symbol) && k.interval() == interval)
                    .max(Comparator.comparing(MarketKline::openTime));
        }
        @Override public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
                Instant from, Instant to, Instant after, int limit) {
            return rows.values().stream().filter(k -> k.symbol().equals(symbol) && k.interval() == interval
                            && !k.openTime().isBefore(from) && k.openTime().isBefore(to)
                            && (after == null || k.openTime().isAfter(after)))
                    .sorted(Comparator.comparing(MarketKline::openTime)).limit(limit).toList();
        }
    }
}
