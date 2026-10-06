package com.qsp.market.application;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.common.time.QspClock;
import com.qsp.market.api.KlineClosedEvent;
import com.qsp.market.domain.*;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import io.micrometer.core.instrument.MeterRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.flywaydb.core.Flyway;
import org.jooq.DSLContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;
import com.qsp.strategy.api.StrategyDecisionCreatedEvent;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.DecisionType;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(classes = {QspApplication.class, KlineClosedEventPublicationIT.Fixture.class},
        webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("local")
class KlineClosedEventPublicationIT {
    private static final Instant OPEN = Instant.parse("2026-10-02T00:00:00Z");
    private static final Instant OCCURRED = Instant.parse("2026-10-02T00:02:00Z");
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");

    static { POSTGRES.start(); }

    @BeforeAll
    static void migrate() {
        Flyway.configure().dataSource(new DriverManagerDataSource(POSTGRES.getJdbcUrl(),
                POSTGRES.getUsername(), POSTGRES.getPassword()))
                .locations("classpath:db/migration").load().migrate();
    }

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry properties) {
        properties.add("QSP_DB_URL", POSTGRES::getJdbcUrl);
        properties.add("QSP_DB_USERNAME", POSTGRES::getUsername);
        properties.add("QSP_DB_PASSWORD", POSTGRES::getPassword);
        properties.add("spring.modulith.events.jdbc.schema-initialization.enabled", () -> "false");
    }

    @Autowired ProcessMarketKlineUseCase processor;
    @Autowired DSLContext dsl;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transaction;
    @Autowired Listener listener;
    @Autowired MarketKlineRepository repository;
    @Autowired ApplicationEventPublisher events;
    @Autowired QspClock clock;

    @BeforeEach
    void clear() {
        listener.reset();
        jdbc.update("DELETE FROM EVENT_PUBLICATION");
        dsl.deleteFrom(MARKET_KLINE).execute();
    }

    @Test
    void openThenCloseCommitsOnePublicationAndPreservesPayload() {
        var open = processor.process(envelope(OPEN, KlineState.OPEN), KlineProcessingPolicy.LIVE);
        assertFalse(open.closedEventCreated());
        assertEquals(0, publicationCount());
        var closed = processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE);
        assertTrue(closed.firstCloseTransition());
        assertTrue(closed.closedEventCreated());
        assertEquals(1, dsl.fetchCount(MARKET_KLINE));
        assertEquals("CLOSED", dsl.select(MARKET_KLINE.STATE).from(MARKET_KLINE).fetchOne(MARKET_KLINE.STATE));
        assertEquals(1, publicationCount());
        assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM EVENT_PUBLICATION", Integer.class));
        assertEquals(1, listener.count());
        var event = listener.first();
        assertNotNull(event.eventId());
        assertEquals("BTCUSDT", event.symbol());
        assertEquals("1m", event.interval());
        assertEquals(OPEN, event.openTime());
        assertEquals(OPEN.plusSeconds(60), event.closeTime());
        assertEquals(OCCURRED, event.occurredAt());
        assertEquals(UUID.fromString(CORRELATION), event.correlationId());
        assertFalse(processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE)
                .closedEventCreated());
        assertEquals(1, publicationCount());
        assertEquals(2, jdbc.queryForObject("SELECT count(*) FROM EVENT_PUBLICATION", Integer.class));
    }

    @Test
    void directClosedCommitsButRollbackAfterPublicationLeavesNeitherFactNorRecord() {
        var direct = processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE);
        assertTrue(direct.closedEventCreated());
        assertEquals(1, publicationCount());
        jdbc.update("DELETE FROM EVENT_PUBLICATION");
        dsl.deleteFrom(MARKET_KLINE).execute();
        transaction.executeWithoutResult(status -> {
            var result = processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE);
            assertTrue(result.closedEventCreated());
            assertEquals(1, publicationCount());
            status.setRollbackOnly();
        });
        assertEquals(0, dsl.fetchCount(MARKET_KLINE));
        assertEquals(0, publicationCount());
        assertEquals(1, listener.count());
    }

    @Test
    void recoveryImportAndReplayPersistWithoutProductionPublication() {
        for (var policy : List.of(KlineProcessingPolicy.RECOVERY, KlineProcessingPolicy.IMPORT,
                KlineProcessingPolicy.REPLAY)) {
            var result = processor.process(envelope(OPEN.plusSeconds(60L * policy.ordinal()), KlineState.CLOSED), policy);
            assertTrue(result.firstCloseTransition());
            assertFalse(result.closedEventCreated());
        }
        assertEquals(3, dsl.fetchCount(MARKET_KLINE));
        assertEquals(0, publicationCount());
    }

    @Test
    void failedConsumerKeepsMarketFactAndIncompletePublication() {
        listener.setFail(true);
        assertTrue(processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE)
                .closedEventCreated());
        assertEquals(1, dsl.fetchCount(MARKET_KLINE));
        assertEquals(1, publicationCount());
        assertNotEquals("COMPLETED", jdbc.queryForObject("SELECT status FROM EVENT_PUBLICATION "
                + "WHERE listener_id LIKE '%KlineClosedEventPublicationIT%'", String.class));
    }

    @Test
    void concurrentEquivalentLiveCloseCreatesOneLogicalPublication() throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> { start.await(); return processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE); });
            var b = executor.submit(() -> { start.await(); return processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE); });
            start.countDown();
            var results = List.of(a.get(), b.get());
            assertEquals(1, results.stream().filter(KlineProcessingResult::firstCloseTransition).count());
            assertEquals(1, results.stream().filter(KlineProcessingResult::closedEventCreated).count());
            assertEquals(1, dsl.fetchCount(MARKET_KLINE));
            assertEquals(1, publicationCount());
        }
    }

    @Test
    void duplicateAndConflictMetricFailuresKeepCommittedFactAndSingleEvent() {
        assertTrue(processor.process(envelope(OPEN, KlineState.CLOSED), KlineProcessingPolicy.LIVE)
                .closedEventCreated());
        for (var metric : List.of("qsp.market.kline.duplicates", "qsp.market.kline.conflicts")) {
            var faulty = new ProcessMarketKlineUseCase(repository,
                    new ThrowingMarketMeterRegistry(metric, Failure.INCREMENT),
                    envelope -> true, events, clock);
            var result = transaction.execute(status -> faulty.process(
                    envelope(OPEN, KlineState.CLOSED, metric.endsWith("conflicts")
                            ? new BigDecimal("2") : BigDecimal.ONE), KlineProcessingPolicy.LIVE));
            if (metric.endsWith("duplicates")) {
                assertEquals(KlineProcessingReasonCode.DUPLICATE_CLOSED, result.reasonCode());
            } else {
                assertEquals(KlineProcessingReasonCode.CLOSED_DATA_CONFLICT, result.reasonCode());
            }
        }
        assertEquals("CLOSED", dsl.select(MARKET_KLINE.STATE).from(MARKET_KLINE).fetchOne(MARKET_KLINE.STATE));
        assertEquals(1, publicationCount());
        assertEquals(1, listener.count());
    }

    @Test
    void strategyDecisionEventUsesFlywayManagedRegistryAfterCommit() {
        var decisionId = UUID.randomUUID();
        var event = new StrategyDecisionCreatedEvent(UUID.randomUUID(), decisionId, UUID.randomUUID(),
                UUID.randomUUID(), DecisionType.BUY, null, "BTCUSDT", "15m", OPEN,
                ExecutionMode.PAPER, OCCURRED, null);
        transaction.executeWithoutResult(status -> {
            events.publishEvent(event);
            assertEquals(0, listener.strategyDecisionCount());
            assertEquals(1, publicationCount());
        });
        assertEquals(1, publicationCount());
        assertEquals(decisionId, listener.firstStrategyDecision().decisionId());
        jdbc.update("DELETE FROM EVENT_PUBLICATION");
        listener.clearStrategyDecisions();
        transaction.executeWithoutResult(status -> {
            events.publishEvent(event);
            status.setRollbackOnly();
        });
        assertEquals(0, publicationCount());
        assertEquals(0, listener.strategyDecisionCount());
    }

    private int publicationCount() {
        return jdbc.queryForObject("SELECT count(*) FROM EVENT_PUBLICATION "
                + "WHERE listener_id LIKE '%KlineClosedEventPublicationIT%'", Integer.class);
    }

    private static final String CORRELATION = "00000000-0000-0000-0000-000000000001";

    private static MarketKlineEnvelope envelope(Instant open, KlineState state) {
        return envelope(open, state, BigDecimal.ONE);
    }

    private static MarketKlineEnvelope envelope(Instant open, KlineState state, BigDecimal volume) {
        var one = BigDecimal.ONE;
        var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"), MarketInterval.ONE_MINUTE,
                open, open.plusSeconds(60), one, one, one, one, volume, volume, 1, volume, volume, state, null);
        return new MarketKlineEnvelope(kline, MarketDataSource.BINANCE, MarketDataChannel.REST,
                open.plusSeconds(20), CORRELATION);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class Fixture {
        @Bean @Primary MeterRegistry failingClosedMetricRegistry() {
            return new ThrowingMarketMeterRegistry("qsp.market.kline.closed", Failure.INCREMENT);
        }
        @Bean @Primary LiveClosedEventGate allowLiveClosedEventGate() { return envelope -> true; }
        @Bean @Primary QspClock fixedEventClock() { return () -> OCCURRED; }
        @Bean Listener eventListener() { return new Listener(); }
    }

    static class Listener {
        private final List<KlineClosedEvent> received = new CopyOnWriteArrayList<>();
        private final List<StrategyDecisionCreatedEvent> strategyDecisions = new CopyOnWriteArrayList<>();
        private volatile boolean fail;

        public void reset() { fail = false; received.clear(); strategyDecisions.clear(); }
        public void setFail(boolean value) { fail = value; }
        public int count() { return received.size(); }
        public int strategyDecisionCount() { return strategyDecisions.size(); }
        public StrategyDecisionCreatedEvent firstStrategyDecision() { return strategyDecisions.getFirst(); }
        public void clearStrategyDecisions() { strategyDecisions.clear(); }
        public KlineClosedEvent first() { return received.getFirst(); }

        @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
        public void on(KlineClosedEvent event) {
            received.add(event);
            if (fail) throw new IllegalStateException("test consumer failure");
        }

        @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
        public void onStrategyDecision(StrategyDecisionCreatedEvent event) {
            strategyDecisions.add(event);
        }
    }
}
