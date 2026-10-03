package com.qsp.market.application;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.market.domain.*;
import com.qsp.market.internal.persistence.JooqMarketKlineRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.flywaydb.core.Flyway;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.aop.support.AopUtils;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

class ProcessMarketKlineUseCaseIT {
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6");
    private static final Instant OPEN = Instant.parse("2026-10-02T00:00:00Z");
    private static AnnotationConfigApplicationContext context;
    private static ProcessMarketKlineUseCase processor;
    private static DataSourceTransactionManager manager;
    private static DSLContext dsl;

    @EnableTransactionManagement
    static class Transactions { }

    @BeforeAll
    static void setup() {
        POSTGRES.start();
        var dataSource = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        Flyway.configure().dataSource(dataSource).locations("classpath:db/migration").load().migrate();
        manager = new DataSourceTransactionManager(dataSource);
        dsl = DSL.using(new TransactionAwareDataSourceProxy(dataSource), SQLDialect.POSTGRES);
        var meters = new SimpleMeterRegistry();
        context = new AnnotationConfigApplicationContext();
        context.register(Transactions.class);
        context.registerBean("transactionManager", DataSourceTransactionManager.class, () -> manager);
        context.registerBean(SimpleMeterRegistry.class, () -> meters);
        context.registerBean(MarketKlineRepository.class,
                () -> new JooqMarketKlineRepository(dsl, manager, () -> OPEN.plusSeconds(90), meters));
        context.registerBean(ProcessMarketKlineUseCase.class,
                () -> new ProcessMarketKlineUseCase(context.getBean(MarketKlineRepository.class), meters,
                        ignored -> false, event -> { }, () -> OPEN.plusSeconds(90)));
        context.refresh();
        processor = context.getBean(ProcessMarketKlineUseCase.class);
        assertTrue(AopUtils.isAopProxy(processor));
    }

    @AfterAll
    static void stop() {
        if (context != null) context.close();
        POSTGRES.stop();
    }

    @BeforeEach
    void clear() { dsl.deleteFrom(MARKET_KLINE).execute(); }

    @Test
    void mapsOpenUpdateCloseDuplicateStaleAndConflictOverRealDatabase() {
        var first = processor.process(envelope(OPEN, "1", KlineState.OPEN), KlineProcessingPolicy.LIVE);
        assertEquals(KlineProcessingReasonCode.NEW_OPEN_KLINE, first.reasonCode());
        assertEquals(KlineProcessingReasonCode.OPEN_KLINE_UPDATED,
                processor.process(envelope(OPEN, "2", KlineState.OPEN), KlineProcessingPolicy.LIVE).reasonCode());
        assertEquals(KlineProcessingReasonCode.OUTDATED_OPEN_UPDATE,
                processor.process(envelope(OPEN, "1", KlineState.OPEN), KlineProcessingPolicy.LIVE).reasonCode());
        var closed = processor.process(envelope(OPEN, "2", KlineState.CLOSED), KlineProcessingPolicy.LIVE);
        assertEquals(KlineProcessingReasonCode.OPEN_TO_CLOSED, closed.reasonCode());
        assertTrue(closed.firstCloseTransition());
        assertFalse(closed.closedEventCreated());
        assertEquals(KlineProcessingReasonCode.DUPLICATE_CLOSED,
                processor.process(envelope(OPEN, "2", KlineState.CLOSED), KlineProcessingPolicy.LIVE).reasonCode());
        assertEquals(KlineProcessingReasonCode.STALE_OPEN_AFTER_CLOSED,
                processor.process(envelope(OPEN, "3", KlineState.OPEN), KlineProcessingPolicy.LIVE).reasonCode());
        var conflict = processor.process(envelope(OPEN, "3", KlineState.CLOSED), KlineProcessingPolicy.LIVE);
        assertEquals(KlineProcessingReasonCode.CLOSED_DATA_CONFLICT, conflict.reasonCode());
        assertEquals(KlineProcessingAction.REJECTED, conflict.action());
        assertEquals("CLOSED", row(OPEN).getState());
        assertEquals(0, new BigDecimal("2").compareTo(row(OPEN).getBaseVolume()));
        assertEquals(1, dsl.fetchCount(MARKET_KLINE));
    }

    @Test
    void recoveryAndImportPersistClosedButDoNotCreateEvents() {
        var recovery = processor.process(envelope(OPEN, "1", KlineState.CLOSED), KlineProcessingPolicy.RECOVERY);
        var imported = processor.process(envelope(OPEN.plusSeconds(60), "1", KlineState.CLOSED),
                KlineProcessingPolicy.IMPORT);
        assertEquals(KlineProcessingReasonCode.NEW_CLOSED_KLINE, recovery.reasonCode());
        assertTrue(recovery.firstCloseTransition());
        assertFalse(recovery.closedEventCreated());
        assertFalse(imported.closedEventCreated());
        assertEquals(2, dsl.fetchCount(MARKET_KLINE));
    }

    @Test
    void useCaseParticipatesInEnclosingRollback() {
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            processor.process(envelope(OPEN, "1", KlineState.CLOSED), KlineProcessingPolicy.RECOVERY);
            status.setRollbackOnly();
        });
        assertEquals(0, dsl.fetchCount(MARKET_KLINE));
    }

    @Test
    void concurrentClosedCallsHaveOneFirstClose() throws Exception {
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var a = executor.submit(() -> { start.await(); return processor.process(
                    envelope(OPEN, "1", KlineState.CLOSED), KlineProcessingPolicy.LIVE); });
            var b = executor.submit(() -> { start.await(); return processor.process(
                    envelope(OPEN, "1", KlineState.CLOSED), KlineProcessingPolicy.RECOVERY); });
            start.countDown();
            List<KlineProcessingResult> results = List.of(a.get(), b.get());
            assertEquals(1, results.stream().filter(KlineProcessingResult::firstCloseTransition).count());
            assertEquals(1, results.stream().filter(r -> r.reasonCode() == KlineProcessingReasonCode.DUPLICATE_CLOSED).count());
            assertTrue(results.stream().noneMatch(KlineProcessingResult::closedEventCreated));
            assertEquals(1, dsl.fetchCount(MARKET_KLINE));
        }
    }

    private static com.qsp.infrastructure.jooq.generated.tables.records.MarketKlineRecord row(Instant open) {
        return dsl.selectFrom(MARKET_KLINE).where(MARKET_KLINE.OPEN_TIME.eq(open.atOffset(java.time.ZoneOffset.UTC)))
                .fetchOne();
    }

    private static MarketKlineEnvelope envelope(Instant open, String volume, KlineState state) {
        var value = new BigDecimal(volume);
        var one = BigDecimal.ONE;
        var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"), MarketInterval.ONE_MINUTE,
                open, open.plusSeconds(60), one, one, one, one, value, value, 1, value, value, state, null);
        return new MarketKlineEnvelope(kline, MarketDataSource.BINANCE, MarketDataChannel.REST,
                open.plusSeconds(20), UUID.randomUUID().toString());
    }
}
