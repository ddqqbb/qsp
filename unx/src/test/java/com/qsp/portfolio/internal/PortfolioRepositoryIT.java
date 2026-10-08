package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioSnapshot.PORTFOLIO_SNAPSHOT;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.api.PortfolioSnapshotQuery;
import com.qsp.portfolio.application.PortfolioSnapshotUseCase;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.internal.orchestration.PersistedStrategyPortfolioContextProvider;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.infrastructure.web.InvalidCursorException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;

/** PostgreSQL 18 authority, scope uniqueness, CAS, immutable valuation and provider integration. */
class PortfolioRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant CREATED = Instant.parse("2026-10-07T00:00:00.123456Z");
    private static final Instant AS_OF = Instant.parse("2026-10-07T00:15:00Z");
    private static final Instant PROCESSED = Instant.parse("2026-10-07T00:15:03Z");
    private static final PortfolioScope LIVE = new PortfolioScope("LIVE", "live");

    private JooqPortfolioRepository repository() {
        return new JooqPortfolioRepository(DSL.using(postgresDataSource(), SQLDialect.POSTGRES));
    }

    private JooqPositionRepository positionRepository() {
        return new JooqPositionRepository(DSL.using(postgresDataSource(), SQLDialect.POSTGRES));
    }

    private static Portfolio initial(UUID id, String amount) {
        return Portfolio.initial(id, new AccountingCurrency("USDT"), new BigDecimal(amount), CREATED);
    }

    private static Portfolio moved(Portfolio p, String available, String frozen) {
        return new Portfolio(p.portfolioId(), p.accountingCurrency(), p.initialCapital(),
                new BigDecimal(available), new BigDecimal(frozen), BigDecimal.ZERO,
                p.realizedPnL(), 1, p.createdAt(), p.updatedAt().plusSeconds(1));
    }

    @Test void portfolioRoundTripScopeUniquenessAndCasPreventLostUpdate() throws Exception {
        var repository = repository();
        var id = UUID.randomUUID();
        var value = initial(id, "100.0000");
        repository.insert(LIVE, value);
        var loaded = repository.load(id).orElseThrow();
        assertEquals(0, loaded.initialCapital().compareTo(new BigDecimal("100")));
        assertEquals(CREATED, loaded.createdAt());
        assertEquals(0, loaded.revision());
        assertEquals(id, repository.byScope(LIVE).orElseThrow().portfolioId());
        assertEquals(id, repository.byId(id).orElseThrow().portfolioId());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> repository.insert(LIVE, initial(UUID.randomUUID(), "1")));

        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var a = workers.submit(() -> { start.await(); return repository.saveRevision(moved(value, "90", "10"), 0); });
            var b = workers.submit(() -> { start.await(); return repository.saveRevision(moved(value, "80", "20"), 0); });
            start.countDown();
            assertNotEquals(a.get(), b.get());
        }
        var after = repository.load(id).orElseThrow();
        assertEquals(1, after.revision());
        assertEquals(0, after.costBasisCapital().compareTo(new BigDecimal("100")));
        assertFalse(repository.saveRevision(moved(value, "70", "30"), 0));
        assertEquals(after, repository.load(id).orElseThrow());
    }

    @Test void snapshotRoundTripTimeImmutabilityQueriesAndFailClosedProvider() {
        var repository = repository();
        var id = UUID.randomUUID();
        var portfolio = initial(id, "100.0000");
        repository.insert(LIVE, portfolio);
        var snapshots = new PortfolioSnapshotUseCase(repository, () -> PROCESSED);
        snapshots.persist(UUID.randomUUID(), portfolio, new BigDecimal("5.2500"), 0, AS_OF);
        var latest = repository.latestSnapshot(id).orElseThrow();
        assertEquals(AS_OF, latest.asOf());
        assertEquals(PROCESSED, latest.createdAt());
        assertEquals(0, latest.totalPnL().compareTo(new BigDecimal("5.25")));
        assertEquals(0, latest.equity().compareTo(new BigDecimal("105.25")));
        assertEquals(0, latest.capitalUtilization().orElseThrow().compareTo(BigDecimal.ZERO));
        assertEquals(latest, repository.snapshotAt(id, AS_OF).orElseThrow());
        assertTrue(repository.snapshotAt(id, AS_OF.minusSeconds(1)).isEmpty());
        assertTrue(repository.snapshotAt(id, AS_OF.plusSeconds(1)).isEmpty());
        assertEquals(1, repository.snapshots(new PortfolioSnapshotQuery(id, 1, null)).items().size());
        assertNull(repository.snapshots(new PortfolioSnapshotQuery(id, 1, null)).nextCursor());
        assertThrows(IllegalArgumentException.class,
                () -> new PortfolioSnapshotQuery(id, 201, null));

        var provider = new PersistedStrategyPortfolioContextProvider(repository, positionRepository());
        var version = UUID.randomUUID();
        var context = provider.load(version, "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").orElseThrow();
        assertEquals(0, context.portfolio().availableCapital().compareTo(new BigDecimal("100")));
        assertEquals(0, context.portfolio().unrealizedPnL().compareTo(new BigDecimal("5.25")));
        assertTrue(context.positions().isEmpty());
        assertTrue(provider.load(version, "BTCUSDT", AS_OF.plusSeconds(1), ExecutionMode.LIVE, "live").isEmpty());
        assertTrue(provider.load(version, "BTCUSDT", AS_OF, ExecutionMode.PAPER, "paper").isEmpty());

        var dsl = DSL.using(postgresDataSource(), SQLDialect.POSTGRES);
        assertEquals(1, dsl.fetchCount(PORTFOLIO_SNAPSHOT));
        assertEquals(0, dsl.select(PORTFOLIO.REVISION).from(PORTFOLIO).where(PORTFOLIO.ID.eq(id))
                .fetchOne(PORTFOLIO.REVISION));
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl.update(PORTFOLIO_SNAPSHOT).set(PORTFOLIO_SNAPSHOT.UNREALIZED_PNL,
                        new BigDecimal("999")).where(PORTFOLIO_SNAPSHOT.ID.eq(latest.snapshotId())).execute());
    }

    @Test void missingFactsPositionAndUnavailableUtilizationFailClosed() {
        var repository = repository();
        var provider = new PersistedStrategyPortfolioContextProvider(repository, positionRepository());
        var version = UUID.randomUUID();
        assertTrue(provider.load(version, "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").isEmpty());
        var id = UUID.randomUUID();
        var zero = initial(id, "0.000");
        repository.insert(LIVE, zero);
        assertTrue(provider.load(version, "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").isEmpty());
        new PortfolioSnapshotUseCase(repository, () -> PROCESSED)
                .persist(UUID.randomUUID(), zero, BigDecimal.ZERO, 0, AS_OF);
        var snapshot = repository.snapshotAt(id, AS_OF).orElseThrow();
        assertTrue(snapshot.capitalUtilization().isEmpty());
        assertTrue(provider.load(version, "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").isEmpty());
        new PortfolioSnapshotUseCase(repository, () -> PROCESSED.plusSeconds(1))
                .persist(UUID.randomUUID(), zero, BigDecimal.ZERO, 1, AS_OF.plusSeconds(1));
        assertTrue(provider.load(version, "BTCUSDT", AS_OF.plusSeconds(1), ExecutionMode.LIVE, "live").isEmpty());
    }

    @Test void positiveCapitalStillFailsClosedWhenPositionContextIsNotYetAuthoritative() {
        var repository = repository();
        var id = UUID.randomUUID();
        var portfolio = initial(id, "100");
        repository.insert(LIVE, portfolio);
        var useCase = new PortfolioSnapshotUseCase(repository, () -> PROCESSED);
        useCase.persist(UUID.randomUUID(), portfolio, BigDecimal.ONE, 1, AS_OF);
        useCase.persist(UUID.randomUUID(), portfolio, new BigDecimal("2"), 1, AS_OF.plusSeconds(60));
        assertEquals(AS_OF.plusSeconds(60), repository.latestSnapshot(id).orElseThrow().asOf());
        var first = repository.snapshots(new PortfolioSnapshotQuery(id, 1, null));
        assertEquals(AS_OF.plusSeconds(60), first.items().getFirst().asOf());
        assertNotNull(first.nextCursor());
        assertEquals(AS_OF, repository.snapshots(new PortfolioSnapshotQuery(id, 1,
                first.nextCursor())).items().getFirst().asOf());
        assertTrue(new PersistedStrategyPortfolioContextProvider(repository, positionRepository())
                .load(UUID.randomUUID(), "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").isEmpty());
    }

    @Test void casDoesNotDependOnNanosecondPrecisionBeyondPostgresTimestampResolution() {
        var repository = repository();
        var time = Instant.parse("2026-10-07T01:00:00.123456789Z");
        var initial = Portfolio.initial(UUID.randomUUID(), new AccountingCurrency("USDT"),
                new BigDecimal("10"), time);
        repository.insert(LIVE, initial);
        var revision = new Portfolio(initial.portfolioId(), initial.accountingCurrency(),
                initial.initialCapital(), new BigDecimal("9"), BigDecimal.ONE, BigDecimal.ZERO,
                BigDecimal.ZERO, 1, initial.createdAt(), initial.updatedAt().plusSeconds(1));
        assertTrue(repository.saveRevision(revision, 0));
        assertEquals(1, repository.load(initial.portfolioId()).orElseThrow().revision());
    }

    @Test void historyCursorRemainsStableWhenNewerSnapshotArrivesBetweenPages() {
        var repository = repository();
        var id = UUID.randomUUID();
        var portfolio = initial(id, "100");
        repository.insert(LIVE, portfolio);
        var useCase = new PortfolioSnapshotUseCase(repository, () -> PROCESSED);
        var oldest = UUID.randomUUID();
        var middle = UUID.randomUUID();
        var newest = UUID.randomUUID();
        useCase.persist(oldest, portfolio, BigDecimal.ZERO, 0, AS_OF);
        useCase.persist(middle, portfolio, BigDecimal.ONE, 0, AS_OF.plusSeconds(60));
        useCase.persist(newest, portfolio, new BigDecimal("2"), 0, AS_OF.plusSeconds(120));
        var first = repository.snapshots(new PortfolioSnapshotQuery(id, 2, null));
        assertEquals(java.util.List.of(newest, middle), first.items().stream()
                .map(snapshot -> snapshot.snapshotId()).toList());
        assertNotNull(first.nextCursor());

        var inserted = UUID.randomUUID();
        useCase.persist(inserted, portfolio, new BigDecimal("3"), 0, AS_OF.plusSeconds(180));
        var second = repository.snapshots(new PortfolioSnapshotQuery(id, 2, first.nextCursor()));
        assertEquals(java.util.List.of(oldest), second.items().stream()
                .map(snapshot -> snapshot.snapshotId()).toList());
        assertNull(second.nextCursor());
        assertEquals(inserted, repository.latestSnapshot(id).orElseThrow().snapshotId());
        assertThrows(InvalidCursorException.class,
                () -> repository.snapshots(new PortfolioSnapshotQuery(UUID.randomUUID(), 2,
                        first.nextCursor())));
        assertThrows(InvalidCursorException.class,
                () -> repository.snapshots(new PortfolioSnapshotQuery(id, 1, first.nextCursor())));
    }

    @Test void nonzeroPositionCapitalWithZeroCountStillFailsClosedWithoutW03Facts() {
        var repository = repository();
        var original = initial(UUID.randomUUID(), "100");
        repository.insert(LIVE, original);
        var allocated = new Portfolio(original.portfolioId(), original.accountingCurrency(),
                original.initialCapital(), new BigDecimal("70"), BigDecimal.ZERO,
                new BigDecimal("30"), BigDecimal.ZERO, 1, original.createdAt(),
                original.updatedAt().plusSeconds(1));
        assertTrue(repository.saveRevision(allocated, 0));
        new PortfolioSnapshotUseCase(repository, () -> PROCESSED)
                .persist(UUID.randomUUID(), allocated, BigDecimal.ZERO, 0, AS_OF);
        assertEquals(0, repository.snapshotAt(original.portfolioId(), AS_OF)
                .orElseThrow().activePositionCount());
        assertEquals(0, repository.snapshotAt(original.portfolioId(), AS_OF)
                .orElseThrow().positionCapital().compareTo(new BigDecimal("30")));
        assertTrue(new PersistedStrategyPortfolioContextProvider(repository, positionRepository())
                .load(UUID.randomUUID(), "BTCUSDT", AS_OF, ExecutionMode.LIVE, "live").isEmpty());
    }

    @Test void cursorUsesSnapshotIdToBreakEqualTimeAndRevisionTies() {
        var repository = repository();
        var portfolio = initial(UUID.randomUUID(), "100");
        repository.insert(LIVE, portfolio);
        var useCase = new PortfolioSnapshotUseCase(repository, () -> PROCESSED);
        var lower = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var higher = UUID.fromString("00000000-0000-0000-0000-000000000002");
        useCase.persist(lower, portfolio, BigDecimal.ZERO, 0, AS_OF);
        useCase.persist(higher, portfolio, BigDecimal.ZERO, 0, AS_OF);
        var first = repository.snapshots(new PortfolioSnapshotQuery(portfolio.portfolioId(), 1, null));
        assertEquals(higher, first.items().getFirst().snapshotId());
        assertEquals(lower, repository.snapshots(new PortfolioSnapshotQuery(portfolio.portfolioId(), 1,
                first.nextCursor())).items().getFirst().snapshotId());
    }
}
