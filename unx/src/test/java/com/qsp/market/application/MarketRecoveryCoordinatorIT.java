package com.qsp.market.application;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.domain.*;
import com.qsp.market.internal.persistence.JooqMarketKlineRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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

    @BeforeAll
    static void setup() {
        POSTGRES.start();
        var source = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        Flyway.configure().dataSource(source).locations("classpath:db/migration").load().migrate();
        var manager = new DataSourceTransactionManager(source);
        dsl = DSL.using(new TransactionAwareDataSourceProxy(source), SQLDialect.POSTGRES);
        clock = new MutableTestQspClock(BASE.plus(Duration.ofMinutes(91)));
        var meters = new SimpleMeterRegistry();
        repository = new JooqMarketKlineRepository(dsl, manager, clock, meters);
        events = new AtomicInteger();
        processor = new ProcessMarketKlineUseCase(repository, meters, ignored -> false,
                event -> events.incrementAndGet(), clock);
    }

    @AfterAll static void stop() { POSTGRES.stop(); }
    @BeforeEach void clear() { dsl.deleteFrom(MARKET_KLINE).execute(); events.set(0); }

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

    private static MarketRecoveryCoordinator coordinator(MarketHistoryGateway gateway) {
        return new MarketRecoveryCoordinator(repository, gateway, new MarketGapDetector(),
                new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)), processor, clock,
                new MarketRecoverySettings(2, 20, Duration.ofHours(3), Duration.ofMinutes(2),
                        Duration.ofHours(1), 3, Duration.ofSeconds(1), Duration.ofSeconds(30)),
                delay -> clock.advance(delay));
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
