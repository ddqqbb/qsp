package com.qsp.market.application;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.*;
import com.qsp.market.internal.persistence.JooqMarketKlineRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;
import org.flywaydb.core.Flyway;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.testcontainers.containers.PostgreSQLContainer;

class MarketRecoveryCoordinatorIT {
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");
    private static final Instant BASE = Instant.parse("2026-10-02T11:00:00Z");
    private static final MarketSubscription BTC = new MarketSubscription(new MarketSymbol("BTCUSDT"),
            MarketInterval.FIFTEEN_MINUTES);
    private static DSLContext dsl;
    private static MarketKlineRepository repository;
    private static ProcessMarketKlineUseCase processor;
    private static MutableTestQspClock clock;
    private static AtomicInteger events;
    private static SimpleMeterRegistry meters;

    @BeforeAll
    static void setup() {
        POSTGRES.start();
        var source = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        Flyway.configure().dataSource(source).locations("classpath:db/migration").load().migrate();
        var manager = new DataSourceTransactionManager(source);
        dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
        clock = new MutableTestQspClock(BASE.plus(Duration.ofMinutes(91)));
        meters = new SimpleMeterRegistry();
        repository = new JooqMarketKlineRepository(dsl, manager, clock, meters);
        events = new AtomicInteger();
        processor = new ProcessMarketKlineUseCase(repository, meters, ignored -> false,
                event -> events.incrementAndGet(), clock);
    }

    @AfterAll static void stop() { meters.close(); POSTGRES.stop(); }
    @BeforeEach void clear() { dsl.deleteFrom(MARKET_KLINE).execute(); events.set(0); meters.clear(); }

    @Test
    void partialPagesSurviveCoordinatorRestartAndConvergeWithoutLiveEvents() {
        seed(0);
        AtomicInteger calls = new AtomicInteger();
        MarketHistoryGateway partial = (symbol, interval, from, to, limit) -> {
            if (calls.incrementAndGet() >= 2) {
                throw new MarketHistoryException(MarketHistoryException.Classification.SERVER_ERROR,
                        503, null, null);
            }
            return rows(symbol, interval, from, to, limit);
        };
        assertEquals(MarketRecoveryResult.Outcome.HISTORY_RETRY_EXHAUSTED, coordinator(partial).recover(BTC).outcome());
        assertEquals(1, count("qsp.market.recovery.run"));
        assertEquals(1, count("qsp.market.recovery.failure"));
        assertTrue(count("qsp.market.gap.detected") >= 1);
        assertEquals(3, dsl.fetchCount(MARKET_KLINE));
        List<Instant> queriedFrom = new ArrayList<>();
        MarketHistoryGateway resumed = (symbol, interval, from, to, limit) -> {
            queriedFrom.add(from);
            return rows(symbol, interval, from, to, limit);
        };
        var result = coordinator(resumed).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(MarketRecoveryState.RECONCILING, result.state());
        assertEquals(BASE.plus(Duration.ofMinutes(45)), queriedFrom.getFirst());
        assertEquals(6, dsl.fetchCount(MARKET_KLINE));
        assertEquals(0, events.get());
        assertEquals(2, count("qsp.market.recovery.run"));
        assertEquals(1, count("qsp.market.recovery.failure"));
        assertEquals(MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED,
                coordinator(resumed).recover(BTC).outcome());
    }

    @Test
    void duplicateRowsAndConflictingClosedPreserveDatabaseAuthority() {
        seed(0);
        MarketHistoryGateway duplicate = (symbol, interval, from, to, limit) -> {
            List<MarketKline> normal = rows(symbol, interval, from, to, limit);
            if (normal.size() == 1) return List.of(normal.getFirst(), normal.getFirst());
            return normal;
        };
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED,
                coordinator(duplicate).recover(BTC).outcome());
        assertEquals(6, dsl.fetchCount(MARKET_KLINE));
        assertEquals(0, events.get());

        dsl.deleteFrom(MARKET_KLINE).execute();
        seed(0);
        MarketHistoryGateway conflict = (symbol, interval, from, to, limit) -> {
            MarketKline existing = kline(symbol, interval, from, "1");
            processor.process(new MarketKlineEnvelope(existing, MarketDataSource.BINANCE,
                    MarketDataChannel.REST, clock.now(), UUID.randomUUID().toString()),
                    KlineProcessingPolicy.RECOVERY);
            return List.of(kline(symbol, interval, from, "2"));
        };
        var failed = coordinator(conflict).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.CLOSED_DATA_CONFLICT, failed.outcome());
        assertEquals(MarketRecoveryState.FAILED, failed.state());
        assertEquals(0, repository.findByKey(new KlineKey(BTC.symbol(), BTC.interval(),
                BASE.plus(Duration.ofMinutes(15)))).orElseThrow().closePrice().compareTo(BigDecimal.ONE));
        assertEquals(0, events.get());
    }

    @Test
    void retryAfterDurableFirstPageConvergesWithoutLiveEvent() {
        seed(0);
        AtomicInteger calls = new AtomicInteger();
        MarketHistoryGateway gateway = (symbol, interval, from, to, limit) -> {
            int attempt = calls.incrementAndGet();
            if (attempt == 2) {
                assertEquals(3, dsl.fetchCount(MARKET_KLINE));
                throw new MarketHistoryException(MarketHistoryException.Classification.SERVER_ERROR,
                        503, null, null);
            }
            return rows(symbol, interval, from, to, limit);
        };
        var result = coordinator(gateway).recover(BTC);
        assertEquals(MarketRecoveryResult.Outcome.BACKFILL_COMPLETED, result.outcome());
        assertEquals(MarketRecoveryState.RECONCILING, result.state());
        assertEquals(3, result.pagesRequested());
        assertEquals(4, result.networkAttempts());
        assertEquals(1, result.retryCount());
        assertEquals(6, dsl.fetchCount(MARKET_KLINE));
        assertEquals(0, events.get());
    }

    @Test
    void readinessFollowsRuntimeAndStaleCandidateCannotPublish() {
        Instant originalTime = clock.now();
        try {
            for (int index = 0; index < 6; index++) seed(index);
            MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                    new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
            AtomicInteger liveEvents = new AtomicInteger();
            ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                    new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
            FakeStream stream = new FakeStream();
            try (var supervisor = supervisor(stream, MarketRecoveryCoordinatorIT::rows, runtime, liveProcessor)) {
                supervisor.start();
                awaitState(runtime, MarketRecoveryState.READY);
                assertEquals(MarketReadiness.READY, runtime.assess(BTC).readiness());
                stream.disconnect();
                assertEquals(MarketReadiness.NOT_READY, runtime.assess(BTC).readiness());
                stream.connect();
                awaitState(runtime, MarketRecoveryState.READY);
                assertEquals(MarketReadiness.READY, runtime.assess(BTC).readiness());
                KlineKey boundary = runtime.slot(BTC).boundary();
                clock.advance(Duration.ofMinutes(45));
                assertEquals(MarketDataQuality.STALE, runtime.assess(BTC).dataQuality());
                assertEquals(MarketReadiness.NOT_READY, runtime.assess(BTC).readiness());
                stream.emit(kline(BTC.symbol(), BTC.interval(),
                        BTC.interval().nextOpenTime(boundary.openTime()), "1"));
                assertEquals(0, liveEvents.get());
                assertNotEquals(boundary.openTime().plus(BTC.interval().duration()),
                        runtime.slot(BTC).boundary() == null ? null : runtime.slot(BTC).boundary().openTime());
            }
        } finally {
            clock.set(originalTime);
        }
    }

    @Test
    void streamDuringRestIsRecoveryThenOnlyNextCloseEmitsOnce() throws Exception {
        for (int index = 0; index < 5; index++) seed(index);
        CountDownLatch enteredRest = new CountDownLatch(1);
        CountDownLatch releaseRest = new CountDownLatch(1);
        MarketHistoryGateway history = (symbol, interval, from, to, limit) -> {
            if (from.equals(BASE.plus(Duration.ofMinutes(75)))) {
                enteredRest.countDown();
                try { assertTrue(releaseRest.await(5, TimeUnit.SECONDS)); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IllegalStateException(failure); }
            }
            return rows(symbol, interval, from, to, limit);
        };
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                meters, runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, history, runtime, liveProcessor)) {
            supervisor.start();
            assertTrue(enteredRest.await(5, TimeUnit.SECONDS));
            MarketKline overlap = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(75)), "1");
            stream.emit(overlap);
            assertEquals(0, liveEvents.get());
            releaseRest.countDown();
            awaitState(runtime, MarketRecoveryState.READY);
            assertEquals(overlap.key(), runtime.slot(BTC).boundary());
            MarketRuntimeRecoveryResult episode = awaitResult(runtime);
            assertEquals(MarketRecoveryState.READY, episode.recovery().state());
            assertEquals(MarketReconciliationResult.Status.CONSISTENT, episode.reconciliation().status());
            assertEquals(overlap.key(), episode.liveBoundary());
            assertNotNull(episode.recovery().recoveryRunId());
            assertEquals(0, liveEvents.get());
            double receivedBeforeLive = count("qsp.market.kline.received");
            MarketKline next = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(90)), "1");
            stream.emit(next);
            stream.emit(next);
            assertEquals(receivedBeforeLive + 2, count("qsp.market.kline.received"));
            assertEquals(1, liveEvents.get());
            assertEquals(next.key(), runtime.slot(BTC).boundary());
            stream.emit(overlap);
            assertEquals(1, liveEvents.get());
        } finally { releaseRest.countDown(); }
    }

    @Test
    void restConflictNeverOverwritesOrEnablesLive() throws Exception {
        for (int index = 0; index < 6; index++) seed(index);
        MarketKline original = repository.latestClosed(BTC.symbol(), BTC.interval()).orElseThrow();
        MarketHistoryGateway conflicting = (symbol, interval, from, to, limit) -> {
            List<MarketKline> response = rows(symbol, interval, from, to, limit);
            return response.stream().map(row -> row.key().equals(original.key())
                    ? kline(symbol, interval, row.openTime(), "2") : row).toList();
        };
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, conflicting, runtime, liveProcessor)) {
            supervisor.start();
            awaitState(runtime, MarketRecoveryState.DEGRADED);
            assertEquals(MarketReconciliationResult.Status.CONFLICT, runtime.slot(BTC).reconciliation().status());
            assertNull(runtime.slot(BTC).boundary());
            assertEquals(0, original.closePrice().compareTo(repository.findByKey(original.key()).orElseThrow().closePrice()));
            assertEquals(0, liveEvents.get());
        }
    }

    @Test
    void skippedClosedReentersRecoveryAndReconnectRebuildsBoundary() {
        for (int index = 0; index < 6; index++) seed(index);
        MarketHistoryGateway history = MarketRecoveryCoordinatorIT::rows;
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, history, runtime, liveProcessor)) {
            supervisor.start();
            awaitState(runtime, MarketRecoveryState.READY);
            MarketKline skipped = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(105)), "1");
            double gapsBeforeSkip = count("qsp.market.gap.detected");
            stream.emit(skipped);
            assertTrue(count("qsp.market.gap.detected") > gapsBeforeSkip);
            assertEquals(0, liveEvents.get());
            awaitState(runtime, MarketRecoveryState.READY);
            assertEquals(skipped.key(), runtime.slot(BTC).boundary());
            stream.disconnect();
            assertEquals(MarketRecoveryState.DISCONNECTED, runtime.slot(BTC).state());
            assertNull(runtime.slot(BTC).boundary());
            stream.connect();
            awaitState(runtime, MarketRecoveryState.READY);
            assertEquals(0, liveEvents.get());
            MarketKline next = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(120)), "1");
            stream.emit(next);
            assertEquals(1, liveEvents.get());
        }
    }

    @Test
    void frameAtBoundaryTransitionIsSerializedAfterBoundaryAndEmitsOnce() throws Exception {
        for (int index = 0; index < 6; index++) seed(index);
        BarrierRepository guarded = new BarrierRepository(repository);
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(guarded,
                new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, MarketRecoveryCoordinatorIT::rows,
                runtime, liveProcessor, guarded)) {
            supervisor.start();
            assertTrue(guarded.entered.await(5, TimeUnit.SECONDS));
            MarketKline next = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(90)), "1");
            CountDownLatch attempting = new CountDownLatch(1);
            AtomicReference<Throwable> failure = new AtomicReference<>();
            Thread frame = new Thread(() -> {
                attempting.countDown();
                try { stream.emit(next); } catch (Throwable error) { failure.set(error); }
            });
            frame.start();
            assertTrue(attempting.await(5, TimeUnit.SECONDS));
            guarded.release.countDown();
            frame.join(5000);
            assertFalse(frame.isAlive());
            assertNull(failure.get());
            assertEquals(1, liveEvents.get());
            assertEquals(next.key(), runtime.slot(BTC).boundary());
            stream.emit(next);
            assertEquals(1, liveEvents.get());
        } finally { guarded.release.countDown(); }
    }

    @Test
    void disconnectWinningBeforeLateFrameSuppressesLiveEvent() throws Exception {
        for (int index = 0; index < 6; index++) seed(index);
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, MarketRecoveryCoordinatorIT::rows, runtime, liveProcessor)) {
            supervisor.start();
            awaitState(runtime, MarketRecoveryState.READY);
            MarketKline next = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(90)), "1");
            CountDownLatch releaseFrame = new CountDownLatch(1);
            AtomicReference<Throwable> failure = new AtomicReference<>();
            Thread lateFrame = new Thread(() -> {
                try {
                    assertTrue(releaseFrame.await(5, TimeUnit.SECONDS));
                    stream.emit(next);
                } catch (Throwable error) { failure.set(error); }
            });
            lateFrame.start();
            stream.disconnect();
            releaseFrame.countDown();
            lateFrame.join(5000);
            assertFalse(lateFrame.isAlive());
            assertNull(failure.get());
            assertEquals(0, liveEvents.get());
            assertEquals(MarketRecoveryState.DISCONNECTED, runtime.slot(BTC).state());
            assertNull(runtime.slot(BTC).boundary());
        }
    }

    @Test
    void staleReconciliationConflictCannotPoisonNewConnection() throws Exception {
        for (int index = 0; index < 6; index++) seed(index);
        CountDownLatch firstRest = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger requests = new AtomicInteger();
        MarketHistoryGateway history = (symbol, interval, from, to, limit) -> {
            List<MarketKline> response = rows(symbol, interval, from, to, limit);
            if (requests.incrementAndGet() == 1) {
                firstRest.countDown();
                try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IllegalStateException(failure); }
                return response.stream().map(row -> row.openTime().equals(BASE.plus(Duration.ofMinutes(75)))
                        ? kline(symbol, interval, row.openTime(), "2") : row).toList();
            }
            return response;
        };
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                new SimpleMeterRegistry(), runtime, ignored -> fail("recovery cannot publish a live event"), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, history, runtime, liveProcessor)) {
            supervisor.start();
            assertTrue(firstRest.await(5, TimeUnit.SECONDS));
            stream.disconnect();
            stream.connect();
            release.countDown();
            awaitState(runtime, MarketRecoveryState.READY);
            assertEquals(MarketReconciliationResult.Status.CONSISTENT,
                    runtime.slot(BTC).reconciliation().status());
            assertNotNull(runtime.slot(BTC).boundary());
        } finally { release.countDown(); }
    }

    @Test
    void websocketRecoveryFactConflictingWithRestOverlapStaysDurableAndNonLive() throws Exception {
        for (int index = 0; index < 5; index++) seed(index);
        CountDownLatch backfillRest = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger requests = new AtomicInteger();
        MarketHistoryGateway history = (symbol, interval, from, to, limit) -> {
            List<MarketKline> response = rows(symbol, interval, from, to, limit);
            if (requests.incrementAndGet() == 1) {
                backfillRest.countDown();
                try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IllegalStateException(failure); }
                return response;
            }
            return response.stream().map(row -> row.openTime().equals(BASE.plus(Duration.ofMinutes(75)))
                    ? kline(symbol, interval, row.openTime(), "2") : row).toList();
        };
        MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
        AtomicInteger liveEvents = new AtomicInteger();
        ProcessMarketKlineUseCase liveProcessor = new ProcessMarketKlineUseCase(repository,
                new SimpleMeterRegistry(), runtime, ignored -> liveEvents.incrementAndGet(), clock);
        FakeStream stream = new FakeStream();
        try (var supervisor = supervisor(stream, history, runtime, liveProcessor)) {
            supervisor.start();
            assertTrue(backfillRest.await(5, TimeUnit.SECONDS));
            MarketKline websocket = kline(BTC.symbol(), BTC.interval(), BASE.plus(Duration.ofMinutes(75)), "1");
            stream.emit(websocket);
            release.countDown();
            awaitState(runtime, MarketRecoveryState.DEGRADED);
            assertEquals(MarketReconciliationResult.Status.CONFLICT,
                    runtime.slot(BTC).reconciliation().status());
            assertEquals(0, websocket.closePrice().compareTo(repository.findByKey(websocket.key())
                    .orElseThrow().closePrice()));
            assertNull(runtime.slot(BTC).boundary());
            assertEquals(0, liveEvents.get());
        } finally { release.countDown(); }
    }

    private static MarketRuntimeSupervisor supervisor(FakeStream stream, MarketHistoryGateway history,
            MarketLiveRuntimeState runtime, ProcessMarketKlineUseCase liveProcessor) {
        return supervisor(stream, history, runtime, liveProcessor, repository);
    }

    private static MarketRuntimeSupervisor supervisor(FakeStream stream, MarketHistoryGateway history,
            MarketLiveRuntimeState runtime, ProcessMarketKlineUseCase liveProcessor,
            MarketKlineRepository store) {
        var recovery = new MarketRecoveryCoordinator(store, history, new MarketGapDetector(),
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)), liveProcessor, clock,
                new MarketRecoverySettings(2, 20, Duration.ofHours(3), Duration.ofMinutes(2),
                        Duration.ofHours(1), 3, Duration.ofSeconds(1), Duration.ofSeconds(30)),
                delay -> clock.advance(delay), meters);
        return new MarketRuntimeSupervisor(stream, recovery,
                new MarketReconciler(history, store, liveProcessor, clock, 4), store,
                liveProcessor, runtime, meters, List.of(BTC));
    }

    private static void awaitState(MarketLiveRuntimeState runtime, MarketRecoveryState expected) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (runtime.slot(BTC).state() != expected && System.nanoTime() < deadline) Thread.onSpinWait();
        assertEquals(expected, runtime.slot(BTC).state());
    }

    private static MarketRuntimeRecoveryResult awaitResult(MarketLiveRuntimeState runtime) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (runtime.slot(BTC).lastResult() == null && System.nanoTime() < deadline) Thread.onSpinWait();
        return java.util.Objects.requireNonNull(runtime.slot(BTC).lastResult());
    }

    private static final class FakeStream implements MarketStreamGateway {
        MarketStreamListener listener;
        @Override public void subscribe(MarketSymbol symbol, MarketInterval interval, MarketStreamListener listener) {
            this.listener = listener;
            listener.onConnectionState(new MarketSubscription(symbol, interval),
                    com.qsp.market.api.MarketConnectionState.CONNECTED);
        }
        void emit(MarketKline fact) {
            listener.onKline(new MarketKlineEnvelope(fact, MarketDataSource.BINANCE,
                    MarketDataChannel.WEBSOCKET, clock.now(), UUID.randomUUID().toString()));
        }
        void disconnect() { listener.onConnectionState(BTC, com.qsp.market.api.MarketConnectionState.DISCONNECTED); }
        void connect() { listener.onConnectionState(BTC, com.qsp.market.api.MarketConnectionState.CONNECTED); }
        @Override public void unsubscribe(MarketSymbol symbol, MarketInterval interval) { }
        @Override public void close() { }
    }

    private static final class BarrierRepository implements MarketKlineRepository {
        final MarketKlineRepository delegate;
        final CountDownLatch entered = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        final AtomicInteger latestCalls = new AtomicInteger();
        BarrierRepository(MarketKlineRepository delegate) { this.delegate = delegate; }
        @Override public Optional<MarketKline> findByKey(KlineKey key) { return delegate.findByKey(key); }
        @Override public KlineWriteResult write(MarketKlineWrite command) { return delegate.write(command); }
        @Override public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
            if (latestCalls.incrementAndGet() == 5) {
                entered.countDown();
                try { assertTrue(release.await(5, TimeUnit.SECONDS)); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IllegalStateException(failure); }
            }
            return delegate.latestClosed(symbol, interval);
        }
        @Override public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
                Instant from, Instant to, Instant after, int limit) {
            return delegate.closedRange(symbol, interval, from, to, after, limit);
        }
    }

    private static MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway) {
        return new MarketRecoveryCoordinator(repository, gateway, new MarketGapDetector(),
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)), processor, clock,
                new MarketRecoverySettings(2, 20, Duration.ofHours(3), Duration.ofMinutes(2),
                        Duration.ofHours(1), 3, Duration.ofSeconds(1), Duration.ofSeconds(30)),
                delay -> clock.advance(delay), meters);
    }

    private static double count(String name) {
        var counter = meters.find(name).tags("symbol", BTC.symbol().value(),
                "interval", BTC.interval().externalValue()).counter();
        return counter == null ? 0 : counter.count();
    }

    private static void seed(int index) {
        processor.process(new MarketKlineEnvelope(kline(BTC.symbol(), BTC.interval(),
                BASE.plus(BTC.interval().duration().multipliedBy(index)), "1"),
                MarketDataSource.BINANCE, MarketDataChannel.REST, clock.now(), UUID.randomUUID().toString()),
                KlineProcessingPolicy.RECOVERY);
    }

    private static List<MarketKline> rows(MarketSymbol symbol, MarketInterval interval,
            Instant from, Instant to, int limit) {
        List<MarketKline> result = new ArrayList<>();
        for (Instant at = from; at.isBefore(to) && result.size() < limit; at = at.plus(interval.duration())) {
            result.add(kline(symbol, interval, at, "1"));
        }
        return result;
    }

    private static MarketKline kline(MarketSymbol symbol, MarketInterval interval, Instant at, String price) {
        BigDecimal amount = new BigDecimal(price);
        return new MarketKline(UUID.randomUUID(), symbol, interval, at,
                at.plus(interval.duration()).minusMillis(1), amount, amount, amount, amount,
                BigDecimal.ONE, BigDecimal.ONE, 1, BigDecimal.ZERO, BigDecimal.ZERO,
                KlineState.CLOSED, null);
    }
}
