package com.qsp.market.internal.persistence;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.market.api.ClosedKlineQuery;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.market.application.KlineWriteResult;
import com.qsp.market.application.MarketKlineWrite;
import com.qsp.market.domain.*;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

class MarketKlineRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final MarketInterval INTERVAL = MarketInterval.ONE_MINUTE;
    private static final Instant OPEN = Instant.parse("2026-10-02T00:00:00Z");
    private static final Instant RECEIVED = Instant.parse("2026-10-02T00:00:20.123456Z");
    private static final Instant CLOCK = Instant.parse("2026-10-02T00:01:09.654321Z");
    private static final AtomicReference<Instant> NOW = new AtomicReference<>(CLOCK);
    private static DataSourceTransactionManager manager;
    private static org.jooq.DSLContext dsl;
    private static JooqMarketKlineRepository repository;
    private static PostgresMarketQueryService queryService;
    private static SimpleMeterRegistry meters;

    @BeforeAll
    static void setup() {
        var dataSource = postgresDataSource();
        assertEquals(18, postgresMigrationsExecuted());
        manager = new DataSourceTransactionManager(dataSource);
        dsl = DSL.using(new TransactionAwareDataSourceProxy(dataSource), SQLDialect.POSTGRES);
        meters = new SimpleMeterRegistry();
        repository = new JooqMarketKlineRepository(dsl, manager, NOW::get, meters);
        queryService = new PostgresMarketQueryService(repository);
    }

    @org.junit.jupiter.api.AfterAll static void stop() { if (meters != null) meters.close(); }

    @BeforeEach
    void clear() {
        NOW.set(CLOCK);
    }

    @Test
    void timerRegistrationAndRecordFailuresCannotChangePostgresWriteOrRead() {
        for (var failure : List.of(Failure.REGISTER, Failure.RECORD)) {
            cleanPostgres();
            try (var broken = new ThrowingMarketMeterRegistry("qsp.db.operation", failure)) {
                var observed = new JooqMarketKlineRepository(dsl, manager, NOW::get, broken);
                var command = open(OPEN, "1", RECEIVED);
                assertEquals(KlineWriteResult.Outcome.INSERTED_OPEN, observed.write(command).outcome());
                assertTrue(observed.findByKey(command.kline().key()).isPresent());
                assertEquals(1, count());
            }
        }
    }

    @Test
    void insertOpenUpdateSameRowAndPreserveFirstReceipt() {
        var first = open(OPEN, "1", RECEIVED);
        var initial = repository.write(first);
        assertEquals(KlineWriteResult.Outcome.INSERTED_OPEN, initial.outcome());
        assertNull(initial.previousState());
        assertTrue(initial.inserted());
        assertFalse(initial.firstCloseTransition());
        var originalId = repository.findByKey(first.kline().key()).orElseThrow().id();
        var later = open(OPEN, "2", RECEIVED.plusSeconds(1));
        assertEquals(KlineWriteResult.Outcome.UPDATED_OPEN, repository.write(later).outcome());
        assertEquals(originalId, repository.findByKey(first.kline().key()).orElseThrow().id());
        assertEquals(0, new BigDecimal("2").compareTo(repository.findByKey(first.kline().key()).orElseThrow().baseVolume()));
        var row = row(OPEN);
        assertEquals(RECEIVED, row.getFirstReceivedAt().toInstant());
        assertEquals(later.receivedAt(), row.getLastReceivedAt().toInstant());
        assertEquals(CLOCK, row.getCreatedAt().toInstant());
        assertEquals(CLOCK, row.getUpdatedAt().toInstant());
        assertEquals(1, count());
    }

    @Test
    void duplicateOpenAndStaleVersionsDoNotChangeFactsOrTimestamps() {
        var first = open(OPEN, "2", RECEIVED);
        repository.write(first);
        assertEquals(KlineWriteResult.Outcome.DUPLICATE_OPEN,
                repository.write(new MarketKlineWrite(first.kline(), MarketDataSource.BINANCE,
                        RECEIVED.plusSeconds(1))).outcome());
        assertEquals(KlineWriteResult.Outcome.STALE_OPEN,
                repository.write(open(OPEN, "1", RECEIVED.plusSeconds(2))).outcome());
        assertEquals(RECEIVED, row(OPEN).getLastReceivedAt().toInstant());
        assertEquals(0, new BigDecimal("2").compareTo(row(OPEN).getBaseVolume()));
    }

    @Test
    void nullEqualAndOlderSourceEventTimePolicy() {
        repository.write(open(OPEN, "2", RECEIVED, RECEIVED));
        assertEquals(KlineWriteResult.Outcome.STALE_OPEN,
                repository.write(open(OPEN, "3", RECEIVED.plusSeconds(1), RECEIVED.minusSeconds(1))).outcome());
        assertEquals(KlineWriteResult.Outcome.UPDATED_OPEN,
                repository.write(open(OPEN, "3", RECEIVED.plusSeconds(2), RECEIVED)).outcome());
        assertEquals(KlineWriteResult.Outcome.UPDATED_OPEN,
                repository.write(open(OPEN, "4", RECEIVED.plusSeconds(3), null)).outcome());
        assertEquals(RECEIVED, repository.findByKey(new KlineKey(BTC, INTERVAL, OPEN))
                .orElseThrow().sourceEventTime());
        assertEquals(KlineWriteResult.Outcome.STALE_OPEN,
                repository.write(open(OPEN, "2", RECEIVED.plusSeconds(4), null)).outcome());
    }

    @Test
    void absentClosedAndOpenToClosedEachCloseOnce() {
        var first = closed(OPEN, "1", RECEIVED);
        var inserted = repository.write(first);
        assertEquals(KlineWriteResult.Outcome.INSERTED_CLOSED, inserted.outcome());
        assertTrue(inserted.firstCloseTransition());
        assertEquals(CLOCK, row(OPEN).getClosedAt().toInstant());
        assertNotNull(row(OPEN).getFirstAcceptedClosedAt());
        Instant second = OPEN.plusSeconds(60);
        repository.write(open(second, "1", RECEIVED));
        UUID id = row(second).getId();
        var transitioned = repository.write(closed(second, "2", RECEIVED.plusSeconds(3)));
        assertEquals(KlineWriteResult.Outcome.CLOSED_OPEN, transitioned.outcome());
        assertTrue(transitioned.firstCloseTransition());
        assertEquals(KlineState.OPEN, transitioned.previousState());
        assertEquals(KlineState.CLOSED, transitioned.currentState());
        assertEquals(id, row(second).getId());
        assertEquals(RECEIVED, row(second).getFirstReceivedAt().toInstant());
        assertEquals(CLOCK, row(second).getClosedAt().toInstant());
        assertNotNull(row(second).getFirstAcceptedClosedAt());
    }

    @Test
    void duplicateClosedIgnoresScaleAndMetadataButConflictAndOpenCannotOverwrite() {
        repository.write(closed(OPEN, "1.0", RECEIVED));
        var old = row(OPEN);
        NOW.set(CLOCK.plusSeconds(10));
        var sameFactsDifferentSourceTime = observation(OPEN, "1.00", RECEIVED.plusSeconds(10),
                RECEIVED.plusSeconds(9), KlineState.CLOSED);
        var duplicate = repository.write(sameFactsDifferentSourceTime);
        assertTrue(duplicate.duplicate());
        assertFalse(duplicate.firstCloseTransition());
        assertEquals(KlineWriteResult.Outcome.OPEN_AFTER_CLOSED,
                repository.write(open(OPEN, "4", RECEIVED.plusSeconds(11))).outcome());
        assertEquals(KlineWriteResult.Outcome.CLOSED_CONFLICT,
                repository.write(closed(OPEN, "4", RECEIVED.plusSeconds(12))).outcome());
        assertEquals("CLOSED", row(OPEN).getState());
        assertEquals(0, new BigDecimal("1").compareTo(row(OPEN).getBaseVolume()));
        assertEquals(old.getClosedAt(), row(OPEN).getClosedAt());
        assertEquals(old.getLastReceivedAt(), row(OPEN).getLastReceivedAt());
        assertEquals(old.getUpdatedAt(), row(OPEN).getUpdatedAt());
    }

    @Test
    void exactDecimalAndInstantRoundTrip() {
        var exact = new BigDecimal("123456789012345678901234567890.123456789012345678901234567890");
        var tiny = new BigDecimal("0.000000000000000000000000000000000001");
        var k = new MarketKline(UUID.randomUUID(), BTC, INTERVAL, OPEN, OPEN.plusSeconds(60),
                exact, exact, tiny, tiny, new BigDecimal("1.000000000000000000001"),
                exact, 4, tiny, tiny, KlineState.CLOSED, RECEIVED);
        repository.write(new MarketKlineWrite(k, MarketDataSource.BINANCE, RECEIVED));
        var read = repository.findByKey(k.key()).orElseThrow();
        assertEquals(exact, read.openPrice());
        assertEquals(tiny, read.lowPrice());
        assertEquals(k.baseVolume(), read.baseVolume());
        assertEquals(RECEIVED, read.sourceEventTime());
        assertEquals(OPEN, read.openTime());
        assertEquals(OPEN.plusSeconds(60), read.closeTime());
    }

    @Test
    void concurrentIdenticalClosedHasOneFirstCloseWinnerAndStableTimestamp() throws Exception {
        var results = race(() -> repository.write(closed(OPEN, "1", RECEIVED)),
                () -> repository.write(closed(OPEN, "1", RECEIVED.plusSeconds(1))));
        assertEquals(1, results.stream().filter(KlineWriteResult::firstCloseTransition).count());
        assertEquals(1, results.stream().filter(KlineWriteResult::duplicate).count());
        assertEquals(1, count());
        assertEquals("CLOSED", row(OPEN).getState());
        assertEquals(CLOCK, row(OPEN).getClosedAt().toInstant());
        NOW.set(CLOCK.plusSeconds(5));
        assertFalse(repository.write(closed(OPEN, "1", RECEIVED.plusSeconds(2))).firstCloseTransition());
        assertEquals(CLOCK, row(OPEN).getClosedAt().toInstant());
    }

    @Test
    void concurrentConflictingClosedRetainsOneFactAndFlagsLoser() throws Exception {
        var results = race(() -> repository.write(closed(OPEN, "1", RECEIVED)),
                () -> repository.write(closed(OPEN, "2", RECEIVED)));
        assertEquals(1, results.stream().filter(KlineWriteResult::firstCloseTransition).count());
        assertEquals(1, results.stream().filter(KlineWriteResult::conflict).count());
        assertEquals(1, count());
        assertTrue(List.of(new BigDecimal("1"), new BigDecimal("2")).contains(row(OPEN).getBaseVolume()));
        assertEquals(1, dsl.fetchCount(com.qsp.infrastructure.jooq.generated.tables.MarketKlineClosedConflict
                .MARKET_KLINE_CLOSED_CONFLICT));
    }

    @Test
    void valuationPriceRequiresBothBoundariesAndCommitProvenance() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant futureOpen = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        Instant close = futureOpen.plusSeconds(59).plusNanos(123_456_000);
        var kline = new MarketKline(UUID.randomUUID(), BTC, INTERVAL, futureOpen, close,
                new BigDecimal("10"), new BigDecimal("11"), new BigDecimal("9"),
                new BigDecimal("10.12345678901234567890"), BigDecimal.ONE,
                BigDecimal.TEN, 1, BigDecimal.ONE, BigDecimal.TEN, KlineState.CLOSED, RECEIVED);
        repository.write(new MarketKlineWrite(kline, MarketDataSource.BINANCE, RECEIVED));
        Instant asOf = close.plusNanos(1_000);
        var qualified = valuation.priceAt(new ValuationPriceRequest("btcusdt", "1m", asOf));
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, qualified.status());
        var fact = qualified.fact().orElseThrow();
        assertEquals(kline.id(), fact.id());
        assertEquals(kline.closePrice(), fact.closePrice());
        assertEquals(close, fact.closeTime());
        assertTrue(!fact.firstAcceptedClosedAt().isAfter(asOf));
        assertTrue(!fact.committedAt().isAfter(asOf));
        assertEquals(qualified, new JooqMarketValuationPriceRepository(dsl)
                .priceAt(new ValuationPriceRequest("BTCUSDT", "1m", asOf)));
        assertEquals(ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", futureOpen.plusSeconds(120))).reason());
        repository.write(closed(futureOpen.plusSeconds(60), "1", RECEIVED));
        assertEquals(qualified, valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", asOf)));
        assertEquals(ValuationPriceEvidence.Status.UNAVAILABLE,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", close.minusNanos(1_000))).status());
    }

    @Test
    void valuationRejectsCommittedInternalClosedGapBeforeFreshCandidate() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        repository.write(closed(first, "1", RECEIVED));
        repository.write(closed(first.plusSeconds(120), "1", RECEIVED));
        var request = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(180));
        assertEquals(ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY, valuation.priceAt(request).reason());
    }

    @Test
    void valuationQualifiesContiguousHistoryButRejectsEarlierCommittedConflict() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        for (int offset = 0; offset <= 120; offset += 60) {
            repository.write(closed(first.plusSeconds(offset), "1", RECEIVED));
        }
        var request = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(180));
        var qualified = valuation.priceAt(request);
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, qualified.status());
        assertEquals(first.plusSeconds(120), qualified.fact().orElseThrow().openTime());
        assertEquals(qualified, new JooqMarketValuationPriceRepository(dsl).priceAt(request));

        assertEquals(KlineWriteResult.Outcome.CLOSED_CONFLICT,
                repository.write(closed(first, "2", RECEIVED)).outcome());
        assertEquals(ValuationPriceEvidence.Reason.CLOSED_CONFLICT, valuation.priceAt(request).reason());
        assertEquals(ValuationPriceEvidence.Reason.CLOSED_CONFLICT,
                new JooqMarketValuationPriceRepository(dsl).priceAt(request).reason());
    }

    @Test
    void laterConflictAndBackfillCannotRewriteEarlierAsOfView() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant latest = Instant.now().minusSeconds(20).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        Instant first = latest.minusSeconds(120);
        repository.write(closed(first, "1", RECEIVED));
        repository.write(closed(latest, latest.plusSeconds(1), "1", RECEIVED));
        var request = new ValuationPriceRequest("BTCUSDT", "1m", Instant.now());
        var missing = valuation.priceAt(request);
        assertEquals(ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY, missing.reason());
        repository.write(closed(first.plusSeconds(60), "1", RECEIVED));
        assertEquals(missing, new JooqMarketValuationPriceRepository(dsl).priceAt(request));

        var laterView = new ValuationPriceRequest("BTCUSDT", "1m", Instant.now());
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, valuation.priceAt(laterView).status());
        assertEquals(KlineWriteResult.Outcome.CLOSED_CONFLICT,
                repository.write(closed(first, "2", RECEIVED)).outcome());
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, valuation.priceAt(laterView).status());
        assertEquals(ValuationPriceEvidence.Reason.CLOSED_CONFLICT,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", Instant.now())).reason());
    }

    @Test
    void valuationConflictAndDirectClosedMutationFailClosed() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant futureOpen = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        repository.write(closed(futureOpen, "1", RECEIVED));
        var stored = row(futureOpen);
        assertNotNull(stored.getFirstAcceptedClosedAt());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.update(MARKET_KLINE).set(MARKET_KLINE.CLOSE_PRICE, BigDecimal.ONE)
                        .where(MARKET_KLINE.ID.eq(stored.getId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.update(MARKET_KLINE).set(MARKET_KLINE.CLOSED_AT, MarketKlineRecordMapper.at(RECEIVED))
                        .where(MARKET_KLINE.ID.eq(stored.getId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.update(MARKET_KLINE).set(MARKET_KLINE.STATE, "OPEN")
                        .where(MARKET_KLINE.ID.eq(stored.getId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.deleteFrom(MARKET_KLINE).where(MARKET_KLINE.ID.eq(stored.getId())).execute());
        repository.write(closed(futureOpen, "2", RECEIVED));
        var asOf = futureOpen.plusSeconds(60);
        assertEquals(ValuationPriceEvidence.Reason.CLOSED_CONFLICT,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", asOf)).reason());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl.execute(
                "DELETE FROM market_kline_closed_conflict WHERE kline_id = ?", stored.getId()));
        assertEquals(stored.getId(), row(futureOpen).getId());
    }

    @Test
    void lateAcceptedAndOpenRowsCannotSupplyHistoricalPrice() {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant earlier = Instant.now().minusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        var asOf = earlier.plusSeconds(60);
        var request = new ValuationPriceRequest("BTCUSDT", "1m", asOf);
        var before = valuation.priceAt(request);
        repository.write(closed(earlier, "1", RECEIVED));
        repository.write(open(earlier.plusSeconds(60), "1", RECEIVED));
        assertEquals(before, valuation.priceAt(request));
        assertTrue(row(earlier).getFirstAcceptedClosedAt().toInstant().isAfter(asOf));
    }

    @Test
    void valuationHistoryCapQualifies4095And4096ButRejects4097() throws Exception {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        insertClosedBatch(first, 0, 4095, -1);
        var at4095 = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4095L * 60));
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, valuation.priceAt(at4095).status());

        insertClosedBatch(first, 4095, 1, -1);
        var at4096 = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4096L * 60));
        var qualified = valuation.priceAt(at4096);
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, qualified.status());
        assertEquals(first.plusSeconds(4095L * 60), qualified.fact().orElseThrow().openTime());
        assertEquals(qualified, new JooqMarketValuationPriceRepository(dsl).priceAt(at4096));

        insertClosedBatch(first, 4096, 1, -1);
        var at4097 = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4097L * 60));
        assertEquals(ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED,
                valuation.priceAt(at4097).reason());
        assertEquals(ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED,
                new JooqMarketValuationPriceRepository(dsl).priceAt(at4097).reason());
        assertTrue(valuation.priceAt(at4097).fact().isEmpty());
        assertEquals(qualified, valuation.priceAt(at4096));
    }

    @Test
    void earlyGapCannotBeHiddenByLatest4096AndOverflowWins() throws Exception {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        insertClosedBatch(first, 0, 1, -1);
        insertClosedBatch(first, 2, 4095, -1);
        var at4096 = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4097L * 60));
        assertEquals(ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY, valuation.priceAt(at4096).reason());
        insertClosedBatch(first, 4097, 1, -1);
        assertEquals(ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4098L * 60)))
                        .reason());
    }

    @Test
    void earlyConflictCannotBeHiddenByLatest4096AndOverflowWins() throws Exception {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        insertClosedBatch(first, 0, 4096, -1);
        assertEquals(KlineWriteResult.Outcome.CLOSED_CONFLICT,
                repository.write(closed(first, "2", RECEIVED)).outcome());
        var at4096 = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4096L * 60));
        assertEquals(ValuationPriceEvidence.Reason.CLOSED_CONFLICT, valuation.priceAt(at4096).reason());
        insertClosedBatch(first, 4096, 1, -1);
        assertEquals(ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4097L * 60)))
                        .reason());
    }

    @Test
    void boundedHistoryIncludesUnknownSourceAndNoCandidateEvidence() throws Exception {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        insertClosedBatch(first, 0, 2, 0);
        var request = new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(120));
        assertEquals(ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE, valuation.priceAt(request).reason());
        dsl.execute("TRUNCATE market_kline_closed_conflict, market_kline CASCADE");
        insertClosedBatch(first, 0, 1, 0);
        assertEquals(ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(60))).reason());
    }

    @Test
    void noCandidateHistoryAlsoRejectsThe4097thRawFact() throws Exception {
        var valuation = new JooqMarketValuationPriceRepository(dsl);
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        insertClosedBatch(first, 0, 4097, -2);
        assertEquals(ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4096L * 60)))
                        .reason());
        assertEquals(ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED,
                valuation.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(4097L * 60)))
                        .reason());
    }

    @Test
    void uncommittedClosedFactCannotBeTreatedAsHistoricalPrice() throws Exception {
        Instant first = Instant.now().plusSeconds(180).truncatedTo(java.time.temporal.ChronoUnit.MINUTES);
        try (var connection = postgresDataSource().getConnection()) {
            connection.setAutoCommit(false);
            try {
                insertClosedBatch(connection, first, 0, 1, -1);
                var query = new JooqMarketValuationPriceRepository(DSL.using(connection, SQLDialect.POSTGRES));
                assertEquals(ValuationPriceEvidence.Reason.COMMIT_PROVENANCE_UNAVAILABLE,
                        query.priceAt(new ValuationPriceRequest("BTCUSDT", "1m", first.plusSeconds(60))).reason());
            } finally {
                connection.rollback();
            }
        }
    }

    @Test
    void valuationSqlPlanLimitsRawHistoryBeforeWindowing() {
        Instant asOf = Instant.now().plusSeconds(180);
        var timestamp = MarketKlineRecordMapper.at(asOf);
        String plan = dsl.fetch("EXPLAIN (COSTS OFF) " + JooqMarketValuationPriceRepository.PRICE_SQL,
                        "BTCUSDT", "1m", timestamp, timestamp, timestamp,
                        JooqMarketValuationPriceRepository.MAX_ASOF_CLOSED_HISTORY_FACTS + 1,
                        60, 60, timestamp, timestamp)
                .stream().map(r -> r.get(0, String.class)).collect(Collectors.joining("\n"));
        System.out.println("BOUNDED_MARKET_HISTORY_EXPLAIN:\n" + plan);
        assertTrue(plan.contains("CTE raw_history"), plan);
        assertTrue(plan.contains("Limit"), plan);
        assertTrue(plan.contains("CTE Scan on raw_history"), plan);
        assertTrue(plan.contains("WindowAgg"), plan);
        assertTrue(plan.indexOf("CTE raw_history") < plan.indexOf("WindowAgg"), plan);
    }

    @Test
    void openClosedRaceAlwaysEndsClosedAndOpenCannotDowngrade() throws Exception {
        var results = race(() -> repository.write(open(OPEN, "1", RECEIVED)),
                () -> repository.write(closed(OPEN, "2", RECEIVED)));
        assertEquals(1, count());
        assertEquals("CLOSED", row(OPEN).getState());
        assertEquals(1, results.stream().filter(KlineWriteResult::firstCloseTransition).count());
        assertEquals(KlineWriteResult.Outcome.OPEN_AFTER_CLOSED,
                repository.write(open(OPEN, "3", RECEIVED.plusSeconds(2))).outcome());
        assertEquals("CLOSED", row(OPEN).getState());
    }

    @Test
    void concurrentDuplicateOpenCreatesOneRowWithoutUniqueViolation() throws Exception {
        var results = race(() -> repository.write(open(OPEN, "1", RECEIVED)),
                () -> repository.write(open(OPEN, "1", RECEIVED)));
        assertEquals(1, results.stream().filter(KlineWriteResult::inserted).count());
        assertEquals(1, results.stream().filter(KlineWriteResult::duplicate).count());
        assertEquals(1, count());
    }

    @Test
    void latestAndHistoryAreClosedOnlyAscendingHalfOpenAndPaged() {
        repository.write(closed(OPEN, "1", RECEIVED));
        repository.write(closed(OPEN.plusSeconds(60), "2", RECEIVED));
        repository.write(open(OPEN.plusSeconds(120), "3", RECEIVED));
        repository.write(closed(OPEN.plusSeconds(180), "4", RECEIVED));
        assertEquals(OPEN.plusSeconds(180), queryService.latestClosedKline("BTCUSDT", "1m")
                .orElseThrow().openTime());
        var request = new ClosedKlineQuery("BTCUSDT", "1m", OPEN, OPEN.plusSeconds(180), 1, null);
        var first = queryService.closedKlines(request);
        assertEquals(List.of(OPEN), first.items().stream().map(v -> v.openTime()).toList());
        assertNotNull(first.nextCursor());
        var second = queryService.closedKlines(new ClosedKlineQuery("BTCUSDT", "1m", OPEN,
                OPEN.plusSeconds(180), 1, first.nextCursor()));
        assertEquals(List.of(OPEN.plusSeconds(60)), second.items().stream().map(v -> v.openTime()).toList());
        assertNull(second.nextCursor());
        assertEquals(2, repository.closedRange(BTC, INTERVAL, OPEN, OPEN.plusSeconds(180), null, 201).size());
        assertThrows(IllegalArgumentException.class,
                () -> repository.closedRange(BTC, INTERVAL, OPEN, OPEN.plusSeconds(180), null, 202));
    }

    @Test
    void threeCursorPagesPreserveEveryPersistedClosedFactWithoutWriting() {
        for (int minute = 0; minute < 5; minute++) {
            repository.write(closed(OPEN.plusSeconds(60L * minute), "1", RECEIVED));
        }
        repository.write(open(OPEN.plusSeconds(300), "1", RECEIVED));
        int before = count();
        List<Instant> observed = new java.util.ArrayList<>();
        String cursor = null;
        for (int pageNumber = 0; pageNumber < 3; pageNumber++) {
            var page = queryService.closedKlines(new ClosedKlineQuery("BTCUSDT", "1m", OPEN,
                    OPEN.plusSeconds(360), 2, cursor));
            observed.addAll(page.items().stream().map(v -> v.openTime()).toList());
            cursor = page.nextCursor();
            assertEquals(pageNumber < 2, cursor != null);
        }
        assertEquals(List.of(OPEN, OPEN.plusSeconds(60), OPEN.plusSeconds(120),
                OPEN.plusSeconds(180), OPEN.plusSeconds(240)), observed);
        assertEquals(OPEN.plusSeconds(240), queryService.latestClosedKline("BTCUSDT", "1m")
                .orElseThrow().openTime());
        assertEquals(before, count());
    }

    @Test
    void cursorCannotCrossContextOrBeTampered() {
        repository.write(closed(OPEN, "1", RECEIVED));
        repository.write(closed(OPEN.plusSeconds(60), "2", RECEIVED));
        String cursor = queryService.closedKlines(new ClosedKlineQuery("BTCUSDT", "1m", OPEN,
                OPEN.plusSeconds(180), 1, null)).nextCursor();
        assertNotNull(cursor);
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("ETHUSDT", "1m", OPEN, OPEN.plusSeconds(180), 1, cursor)));
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("BTCUSDT", "5m", OPEN, OPEN.plusSeconds(180), 1, cursor)));
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("BTCUSDT", "1m", OPEN.plusSeconds(1), OPEN.plusSeconds(180), 1, cursor)));
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("BTCUSDT", "1m", OPEN, OPEN.plusSeconds(120), 1, cursor)));
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("BTCUSDT", "1m", OPEN, OPEN.plusSeconds(180), 2, cursor)));
        assertThrows(InvalidCursorException.class, () -> queryService.closedKlines(
                new ClosedKlineQuery("BTCUSDT", "1m", OPEN, OPEN.plusSeconds(180), 1,
                        cursor.substring(0, cursor.length() - 1) + "x")));
    }

    @Test
    void enclosingTransactionRollbackLeavesNoWrite() {
        var transaction = new TransactionTemplate(manager);
        transaction.executeWithoutResult(status -> {
            repository.write(closed(OPEN, "1", RECEIVED));
            status.setRollbackOnly();
        });
        assertEquals(0, count());
    }

    @Test
    void dbMetricsUseOnlyFixedOperationNames() {
        Set<String> names = meters.getMeters().stream()
                .filter(meter -> meter.getId().getName().equals("qsp.db.operation"))
                .map(meter -> meter.getId().getTag("operationName"))
                .collect(Collectors.toSet());
        assertEquals(Set.of("market.kline.write", "market.kline.findByKey",
                "market.kline.latestClosed", "market.kline.closedRange"), names);
        assertTrue(meters.getMeters().stream()
                .filter(meter -> meter.getId().getName().equals("qsp.db.operation"))
                .allMatch(meter -> meter.getId().getTags().size() == 1));
    }

    private static int count() { return dsl.fetchCount(MARKET_KLINE); }

    private static void insertClosedBatch(Instant first, int from, int count, int unknownSourceAt)
            throws SQLException {
        try (var connection = postgresDataSource().getConnection()) {
            connection.setAutoCommit(false);
            try {
                insertClosedBatch(connection, first, from, count, unknownSourceAt);
                connection.commit();
            } catch (SQLException failure) {
                connection.rollback();
                throw failure;
            }
        }
    }

    private static void insertClosedBatch(java.sql.Connection connection, Instant first, int from, int count,
            int unknownSourceAt) throws SQLException {
        try (var statement = connection.prepareStatement("""
                INSERT INTO market_kline (id, symbol, interval, open_time, close_time,
                    open_price, high_price, low_price, close_price, base_volume, quote_volume,
                    trade_count, taker_buy_base_volume, taker_buy_quote_volume, state, source,
                    first_received_at, last_received_at, closed_at, created_at, updated_at)
                VALUES (?, 'BTCUSDT', '1m', ?, ?, 10, 11, 9, 10, 1, 10, 1, 1, 10,
                    'CLOSED', ?, ?, ?, ?, ?, ?)
                """)) {
            for (int index = from; index < from + count; index++) {
                Instant open = first.plusSeconds(index * 60L);
                var close = open.plusSeconds(60).atOffset(ZoneOffset.UTC);
                var timestamp = open.atOffset(ZoneOffset.UTC);
                statement.setObject(1, UUID.randomUUID());
                statement.setObject(2, timestamp);
                statement.setObject(3, close);
                statement.setString(4, unknownSourceAt == -2 || index == unknownSourceAt
                        ? "UNVERIFIED" : "BINANCE");
                for (int parameter = 5; parameter <= 9; parameter++) statement.setObject(parameter, close);
                statement.addBatch();
            }
            assertEquals(count, statement.executeBatch().length);
        }
    }
    private static com.qsp.infrastructure.jooq.generated.tables.records.MarketKlineRecord row(Instant time) {
        return dsl.selectFrom(MARKET_KLINE).where(MARKET_KLINE.OPEN_TIME.eq(MarketKlineRecordMapper.at(time)))
                .fetchOne();
    }

    private static MarketKlineWrite open(Instant time, String volume, Instant received) {
        return open(time, volume, received, null);
    }

    private static MarketKlineWrite open(Instant time, String volume, Instant received, Instant sourceTime) {
        return observation(time, volume, received, sourceTime, KlineState.OPEN);
    }

    private static MarketKlineWrite closed(Instant time, String volume, Instant received) {
        return observation(time, volume, received, null, KlineState.CLOSED);
    }

    private static MarketKlineWrite closed(Instant time, Instant close, String volume, Instant received) {
        var original = closed(time, volume, received);
        var kline = original.kline();
        return new MarketKlineWrite(new MarketKline(kline.id(), kline.symbol(), kline.interval(),
                kline.openTime(), close, kline.openPrice(), kline.highPrice(), kline.lowPrice(),
                kline.closePrice(), kline.baseVolume(), kline.quoteVolume(), kline.tradeCount(),
                kline.takerBuyBaseVolume(), kline.takerBuyQuoteVolume(), kline.state(), kline.sourceEventTime()),
                original.source(), original.receivedAt());
    }

    private static MarketKlineWrite observation(Instant time, String volume, Instant received,
            Instant sourceTime, KlineState state) {
        BigDecimal amount = new BigDecimal(volume);
        var kline = new MarketKline(UUID.randomUUID(), BTC, INTERVAL, time, time.plusSeconds(60),
                new BigDecimal("10"), new BigDecimal("11"), new BigDecimal("9"), new BigDecimal("10"),
                amount, amount.multiply(new BigDecimal("10")), amount.longValue(),
                amount, amount.multiply(new BigDecimal("10")), state, sourceTime);
        return new MarketKlineWrite(kline, MarketDataSource.BINANCE, received);
    }

    private static List<KlineWriteResult> race(Callable<KlineWriteResult> a, Callable<KlineWriteResult> b)
            throws Exception {
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<KlineWriteResult> one = pool.submit(() -> { ready.countDown(); start.await(); return a.call(); });
            Future<KlineWriteResult> two = pool.submit(() -> { ready.countDown(); start.await(); return b.call(); });
            ready.await();
            start.countDown();
            return List.of(one.get(), two.get());
        }
    }
}
