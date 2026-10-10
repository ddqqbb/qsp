package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.CapitalReservation.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.CapitalClaimStore;
import com.qsp.portfolio.application.PositionApplicationUseCase;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.util.function.Function;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;

/** Real PostgreSQL row-lock, uniqueness, conservation and outer-transaction proof. */
class CapitalReservationConcurrencyIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T00:00:00.123456Z");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000099");
    private DSLContext dsl() { return DSL.using(postgresDataSource(), SQLDialect.POSTGRES); }
    private JooqCapitalClaimRepository repo() { return new JooqCapitalClaimRepository(dsl()); }
    private CapitalClaimUseCase useCase(int max) {
        return new CapitalClaimUseCase(repo(), id -> java.util.OptionalInt.of(max));
    }
    private UUID portfolio(String mode, String run, String funds) {
        UUID id = UUID.randomUUID();
        new JooqPortfolioRepository(dsl()).insert(new PortfolioScope(mode, run),
                Portfolio.initial(id, new AccountingCurrency("USDT"), new BigDecimal(funds), T));
        return id;
    }
    private CapitalClaim claim(UUID portfolioId, UUID intent, String amount) {
        return new CapitalClaim(UUID.randomUUID(), portfolioId, intent, UUID.randomUUID(),
                VERSION, "BTCUSDT", "exit-v1", "USDT", new BigDecimal(amount), T.plusSeconds(1));
    }
    private long rows(UUID portfolioId) {
        return dsl().fetchCount(CAPITAL_RESERVATION, CAPITAL_RESERVATION.PORTFOLIO_ID.eq(portfolioId));
    }
    private void unchanged(UUID id, String funds) {
        var p = new JooqPortfolioRepository(dsl()).load(id).orElseThrow();
        assertEquals(0, p.availableCapital().compareTo(new BigDecimal(funds)));
        assertEquals(0, p.frozenCapital().signum());
        assertEquals(0, rows(id));
        assertEquals(0, new JooqPositionRepository(dsl()).activeCount(id));
    }

    @Test void migrationRoundTripConstraintsAndExactFinancialIdentity() {
        assertEquals(22, postgresMigrationsExecuted());
        UUID id = portfolio("PAPER", "paper", "100.123456789012345678901");
        var c = claim(id, UUID.randomUUID(), "0.123456789012345678901");
        var result = useCase(3).claim(c);
        assertEquals(CapitalClaimResult.Status.RESERVED, result.status());
        var r = repo().byReservationId(c.reservationId()).orElseThrow();
        assertEquals(r, repo().byTradingIntentId(c.tradingIntentId()).orElseThrow());
        assertEquals(c.positionId(), r.positionId());
        assertEquals(c.strategyVersionId(), r.strategyVersionId());
        assertEquals("RESERVED", r.state());
        assertEquals(0, r.revision());
        assertEquals(c.at(), r.createdAt());
        assertEquals(c.at(), r.updatedAt());
        assertEquals(0, r.requestedAmount().compareTo(c.amount()));
        assertEquals(0, r.consumedAmount().signum());
        var p = new JooqPortfolioRepository(dsl()).load(id).orElseThrow();
        assertEquals(0, p.availableCapital().compareTo(new BigDecimal("100")));
        assertEquals(0, p.frozenCapital().compareTo(c.amount()));
        assertEquals(0, p.positionCapital().signum());
        assertEquals(0, p.realizedPnL().signum());
        assertEquals(0, p.costBasisCapital().compareTo(p.initialCapital()));
        assertEquals(1, p.revision());
        assertEquals("PENDING_ENTRY", new JooqPositionRepository(dsl())
                .byPositionId(c.positionId()).orElseThrow().state());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().insertInto(CAPITAL_RESERVATION)
                .set(CAPITAL_RESERVATION.RESERVATION_ID, UUID.randomUUID())
                .set(CAPITAL_RESERVATION.PORTFOLIO_ID, id)
                .set(CAPITAL_RESERVATION.TRADING_INTENT_ID, c.tradingIntentId())
                .set(CAPITAL_RESERVATION.STRATEGY_VERSION_ID, VERSION)
                .set(CAPITAL_RESERVATION.POSITION_ID, c.positionId())
                .set(CAPITAL_RESERVATION.ACCOUNTING_CURRENCY, "USDT")
                .set(CAPITAL_RESERVATION.REQUESTED_AMOUNT, BigDecimal.ONE)
                .set(CAPITAL_RESERVATION.RESERVED_AMOUNT, BigDecimal.ONE)
                .set(CAPITAL_RESERVATION.CONSUMED_AMOUNT, BigDecimal.ZERO)
                .set(CAPITAL_RESERVATION.RELEASED_AMOUNT, BigDecimal.ZERO)
                .set(CAPITAL_RESERVATION.STATE, "RESERVED")
                .set(CAPITAL_RESERVATION.CREATED_AT, c.at().atOffset(java.time.ZoneOffset.UTC))
                .set(CAPITAL_RESERVATION.UPDATED_AT, c.at().atOffset(java.time.ZoneOffset.UTC))
                .set(CAPITAL_RESERVATION.REVISION, 0L).execute());
    }

    @Test void invalidCurrencyCapacityCapitalAndDuplicatePayloadFailClosed() {
        UUID id = portfolio("PAPER", "paper", "10");
        var c = claim(id, UUID.randomUUID(), "4.000");
        assertEquals(CapitalClaimResult.Status.UNAVAILABLE,
                new CapitalClaimUseCase(repo(), ignored -> java.util.OptionalInt.empty()).claim(c).status());
        assertEquals(CapitalClaimResult.Status.UNAVAILABLE, useCase(0).claim(c).status());
        assertEquals(CapitalClaimResult.Status.NO_AVAILABLE_CAPITAL,
                useCase(3).claim(claim(id, UUID.randomUUID(), "11")).status());
        assertEquals(CapitalClaimResult.Status.INVALID,
                useCase(3).claim(claim(id, UUID.randomUUID(), "0")).status());
        assertEquals(CapitalClaimResult.Status.INVALID,
                useCase(3).claim(claim(id, UUID.randomUUID(), "-1")).status());
        var wrong = new CapitalClaim(c.reservationId(), c.portfolioId(), c.tradingIntentId(),
                c.positionId(), c.strategyVersionId(), c.symbol(), c.exitDefinitionReference(),
                "EUR", c.amount(), c.at());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT, useCase(3).claim(wrong).status());
        unchanged(id, "10");
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(3).claim(c).status());
        var retried = claim(id, c.tradingIntentId(), "4");
        assertEquals(c.reservationId(), useCase(3).claim(retried).reservationId());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(claim(id, c.tradingIntentId(), "5")).status());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(new CapitalClaim(UUID.randomUUID(), id, c.tradingIntentId(),
                        UUID.randomUUID(), VERSION, "ETHUSDT", "exit-v1", "USDT",
                        c.amount(), c.at())).status());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(new CapitalClaim(UUID.randomUUID(), id, c.tradingIntentId(),
                        UUID.randomUUID(), UUID.randomUUID(), "BTCUSDT", "exit-v1", "USDT",
                        c.amount(), c.at())).status());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(new CapitalClaim(UUID.randomUUID(), id, c.tradingIntentId(),
                        UUID.randomUUID(), VERSION, "BTCUSDT", "changed-exit", "USDT",
                        c.amount(), c.at())).status());
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(new CapitalClaim(UUID.randomUUID(), id, c.tradingIntentId(),
                        UUID.randomUUID(), VERSION, "BTCUSDT", "exit-v1", "EUR",
                        c.amount(), c.at())).status());
        UUID other = portfolio("BACKTEST", "run:conflicting-intent", "10");
        assertEquals(CapitalClaimResult.Status.INCONSISTENT,
                useCase(3).claim(new CapitalClaim(UUID.randomUUID(), other, c.tradingIntentId(),
                        UUID.randomUUID(), VERSION, "BTCUSDT", "exit-v1", "USDT",
                        c.amount(), c.at())).status());
        unchanged(other, "10");
        assertEquals(1, rows(id));
    }

    @Test void twentyConcurrentClaimsBoundCapitalAndRevision() throws Exception {
        UUID id = portfolio("BACKTEST", "run:capital", "100");
        List<CapitalClaim> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) requests.add(claim(id, UUID.randomUUID(), "10"));
        var results = concurrent(requests, useCase(30));
        assertEquals(10, results.stream().filter(r -> r.status() == CapitalClaimResult.Status.RESERVED).count());
        assertEquals(10, results.stream().filter(r -> r.status() == CapitalClaimResult.Status.NO_AVAILABLE_CAPITAL).count());
        assertEquals(10, rows(id));
        assertEquals(10, new JooqPositionRepository(dsl()).activeCount(id));
        var p = new JooqPortfolioRepository(dsl()).load(id).orElseThrow();
        assertEquals(10, p.revision());
        assertEquals(0, p.availableCapital().signum());
        assertEquals(0, p.frozenCapital().compareTo(new BigDecimal("100")));
        assertEquals(0, p.costBasisCapital().compareTo(p.initialCapital()));
    }

    @Test void concurrentSlotAndSameIntentRacesRemainBounded() throws Exception {
        UUID id = portfolio("BACKTEST", "run:slots", "200");
        for (int i = 0; i < 9; i++)
            assertEquals(CapitalClaimResult.Status.RESERVED,
                    useCase(10).claim(claim(id, UUID.randomUUID(), "1")).status());
        var pair = concurrent(List.of(claim(id, UUID.randomUUID(), "1"),
                claim(id, UUID.randomUUID(), "1")), useCase(10));
        assertEquals(1, pair.stream().filter(r -> r.status() == CapitalClaimResult.Status.RESERVED).count());
        assertEquals(1, pair.stream().filter(r -> r.status() == CapitalClaimResult.Status.POSITION_LIMIT_REACHED).count());
        assertEquals(10, rows(id));
        assertEquals(10, new JooqPositionRepository(dsl()).activeCount(id));

        UUID other = portfolio("BACKTEST", "run:duplicates", "100");
        UUID intent = UUID.randomUUID();
        List<CapitalClaim> duplicates = new ArrayList<>();
        for (int i = 0; i < 100; i++) duplicates.add(claim(other, intent, "7"));
        var results = concurrent(duplicates, useCase(10));
        assertEquals(1, results.stream().filter(r -> r.status() == CapitalClaimResult.Status.RESERVED).count());
        assertEquals(99, results.stream().filter(r -> r.status() == CapitalClaimResult.Status.ALREADY_RESERVED).count());
        assertEquals(1, new HashSet<>(results.stream().map(CapitalClaimResult::reservationId).toList()).size());
        assertEquals(1, new HashSet<>(results.stream().map(CapitalClaimResult::positionId).toList()).size());
        assertEquals(1, rows(other));
        assertEquals(1, new JooqPositionRepository(dsl()).activeCount(other));
        assertEquals(0, new JooqPortfolioRepository(dsl()).load(other).orElseThrow()
                .frozenCapital().compareTo(new BigDecimal("7")));
    }

    @Test void outerRollbackAndInsertionFailureLeaveNoPartialFacts() {
        UUID id = portfolio("BACKTEST", "run:rollback", "20");
        var c = claim(id, UUID.randomUUID(), "4");
        assertThrows(IllegalStateException.class, () -> dsl().transactionResult(configuration -> {
            var joined = new CapitalClaimUseCase(new JooqCapitalClaimRepository(DSL.using(configuration)),
                    ignored -> java.util.OptionalInt.of(2));
            assertEquals(CapitalClaimResult.Status.RESERVED, joined.claim(c).status());
            throw new IllegalStateException("later Trading write failed before outer commit");
        }));
        unchanged(id, "20");
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(c).status());
        var conflict = claim(id, UUID.randomUUID(), "3");
        var duplicatePosition = new CapitalClaim(conflict.reservationId(), id, conflict.tradingIntentId(),
                c.positionId(), VERSION, "BTCUSDT", "exit-v1", "USDT", conflict.amount(), conflict.at());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> useCase(2).claim(duplicatePosition));
        assertEquals(1, rows(id));
        assertEquals(0, new JooqPortfolioRepository(dsl()).load(id).orElseThrow()
                .frozenCapital().compareTo(new BigDecimal("4")));
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(conflict).status());
    }

    @Test void portfolioIsolationAndStableReadPagination() {
        UUID a = portfolio("BACKTEST", "run:history-a", "20");
        UUID b = portfolio("BACKTEST", "run:history-b", "20");
        var first = claim(a, UUID.randomUUID(), "2");
        var second = claim(a, UUID.randomUUID(), "2");
        var other = claim(b, UUID.randomUUID(), "2");
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(first).status());
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(second).status());
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(1).claim(other).status());
        assertEquals(2, rows(a));
        assertEquals(1, rows(b));
        var page = repo().list(new CapitalReservationQuery(a, 1, null));
        assertEquals(1, page.items().size());
        assertNotNull(page.nextCursor());
        assertEquals(1, repo().list(new CapitalReservationQuery(a, 1, page.nextCursor())).items().size());
        assertThrows(InvalidCursorException.class,
                () -> repo().list(new CapitalReservationQuery(b, 1, page.nextCursor())));
        assertThrows(InvalidCursorException.class,
                () -> repo().list(new CapitalReservationQuery(a, 2, page.nextCursor())));
        assertEquals(2, rows(a));
    }

    @Test void fourActiveStatesCountAndThreeTerminalStatesFreeSlots() {
        UUID id = portfolio("BACKTEST", "run:states", "100");
        var positions = new JooqPositionRepository(dsl());
        var commands = new PositionApplicationUseCase(positions);
        var pending = seed(positions, id);
        var open = seed(positions, id);
        commands.applyEntry(open.positionId(), UUID.randomUUID(), entry());
        var hold = seed(positions, id);
        commands.applyEntry(hold.positionId(), UUID.randomUUID(), entry());
        commands.enterDeepHold(hold.positionId(), T.plusSeconds(3));
        var exiting = seed(positions, id);
        commands.applyEntry(exiting.positionId(), UUID.randomUUID(), entry());
        commands.beginExit(exiting.positionId(), T.plusSeconds(3));
        var cancelled = seed(positions, id);
        commands.cancelEntry(cancelled.positionId(), T.plusSeconds(2));
        var failed = seed(positions, id);
        commands.failEntry(failed.positionId(), T.plusSeconds(2));
        var closed = seed(positions, id);
        commands.applyEntry(closed.positionId(), UUID.randomUUID(), entry());
        commands.beginExit(closed.positionId(), T.plusSeconds(3));
        commands.applyExit(closed.positionId(), UUID.randomUUID(), new PositionExitFact(
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO,
                T.plusSeconds(4), T.plusSeconds(4)));
        assertEquals(4, positions.activeCount(id));
        assertEquals(CapitalClaimResult.Status.POSITION_LIMIT_REACHED,
                useCase(4).claim(claim(id, UUID.randomUUID(), "1")).status());
        commands.cancelEntry(pending.positionId(), T.plusSeconds(2));
        assertEquals(3, positions.activeCount(id));
        assertEquals(CapitalClaimResult.Status.RESERVED,
                useCase(4).claim(claim(id, UUID.randomUUID(), "1")).status());
        assertEquals(4, positions.activeCount(id));
    }

    @Test void databaseGuardsAndStaleRevisionRejectWithoutNewFacts() {
        UUID id = portfolio("BACKTEST", "run:constraints", "20");
        var c = claim(id, UUID.randomUUID(), "2");
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(5).claim(c).status());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl().update(CAPITAL_RESERVATION)
                        .set(CAPITAL_RESERVATION.CONSUMED_AMOUNT, new BigDecimal("3"))
                        .where(CAPITAL_RESERVATION.RESERVATION_ID.eq(c.reservationId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl().update(CAPITAL_RESERVATION)
                        .set(CAPITAL_RESERVATION.STATE, "ACTIVE")
                        .where(CAPITAL_RESERVATION.RESERVATION_ID.eq(c.reservationId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> dsl().update(CAPITAL_RESERVATION)
                        .set(CAPITAL_RESERVATION.POSITION_ID, UUID.randomUUID())
                        .where(CAPITAL_RESERVATION.RESERVATION_ID.eq(c.reservationId())).execute());
        var initial = Portfolio.initial(id, new AccountingCurrency("USDT"),
                new BigDecimal("20"), T);
        var stale = new Portfolio(id, initial.accountingCurrency(), initial.initialCapital(),
                new BigDecimal("19"), BigDecimal.ONE, BigDecimal.ZERO,
                BigDecimal.ZERO, 1, T, T.plusSeconds(1));
        assertFalse(new JooqPortfolioRepository(dsl()).saveRevision(stale, 0));
        assertEquals(1, rows(id));
        assertEquals(0, repo().byReservationId(c.reservationId()).orElseThrow()
                .reservedAmount().compareTo(new BigDecimal("2")));
        assertEquals(0, new JooqPortfolioRepository(dsl()).load(id).orElseThrow()
                .frozenCapital().compareTo(new BigDecimal("2")));
    }

    @Test void allReservationStatesAndRevisionRoundTripThroughInternalCas() {
        UUID id = portfolio("BACKTEST", "run:states-roundtrip", "20");
        var c = claim(id, UUID.randomUUID(), "4");
        assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(c).status());
        assertTransitionRoundTrip(id, c, "2", false, "PARTIALLY_CONSUMED");
        assertTransitionRoundTrip(id, c, "4", false, "CONSUMED");
        assertTransitionRoundTrip(id, c, "4", true, "RELEASED");
        assertEquals("RESERVED", repo().byReservationId(c.reservationId()).orElseThrow().state());
        assertEquals(0, repo().byReservationId(c.reservationId()).orElseThrow().revision());
    }

    private void assertTransitionRoundTrip(UUID id, CapitalClaim c, String amount,
            boolean release, String expectedState) {
        assertThrows(IllegalStateException.class, () -> dsl().transactionResult(configuration -> {
            var tx = new JooqCapitalClaimRepository(DSL.using(configuration));
            var p = tx.lockPortfolio(id).orElseThrow();
            var view = tx.byReservationId(c.reservationId()).orElseThrow();
            var before = new CapitalReservation(view.reservationId(), view.portfolioId(),
                    view.tradingIntentId(), view.strategyVersionId(), view.positionId(),
                    new AccountingCurrency(view.accountingCurrency()), view.requestedAmount(),
                    view.reservedAmount(), view.consumedAmount(), view.releasedAmount(),
                    com.qsp.portfolio.domain.CapitalReservationState.valueOf(view.state()),
                    view.createdAt(), view.updatedAt(), view.revision());
            var transition = release
                    ? before.release(p, new BigDecimal(amount), T.plusSeconds(2))
                    : before.consume(p, new BigDecimal(amount), T.plusSeconds(2));
            assertTrue(tx.savePortfolio(transition.portfolio(), p.revision()));
            assertTrue(tx.saveReservation(transition.reservation(), before.revision()));
            var reloaded = tx.byReservationId(c.reservationId()).orElseThrow();
            assertEquals(expectedState, reloaded.state());
            assertEquals(1, reloaded.revision());
            assertEquals(T.plusSeconds(2), reloaded.updatedAt());
            assertEquals(0, reloaded.consumedAmount().compareTo(transition.reservation().consumedAmount()));
            assertEquals(0, reloaded.releasedAmount().compareTo(transition.reservation().releasedAmount()));
            assertFalse(tx.saveReservation(transition.reservation(), 0));
            throw new IllegalStateException("rollback fixture before future Fill/Order work");
        }));
    }

    @Test void historyCursorSurvivesNewerInsertionBetweenPages() {
        UUID id = portfolio("BACKTEST", "run:cursor", "30");
        var a = claim(id, UUID.randomUUID(), "1");
        var b = claim(id, UUID.randomUUID(), "1");
        useCase(4).claim(a);
        useCase(4).claim(b);
        var first = repo().list(new CapitalReservationQuery(id, 1, null));
        var later = claim(id, UUID.randomUUID(), "1");
        later = new CapitalClaim(later.reservationId(), id, later.tradingIntentId(),
                later.positionId(), VERSION, later.symbol(), later.exitDefinitionReference(),
                later.accountingCurrency(), later.amount(), T.plusSeconds(2));
        useCase(4).claim(later);
        var second = repo().list(new CapitalReservationQuery(id, 1, first.nextCursor()));
        assertEquals(1, second.items().size());
        assertNotEquals(first.items().getFirst().reservationId(), second.items().getFirst().reservationId());
        assertNotEquals(later.reservationId(), second.items().getFirst().reservationId());
        assertEquals(3, rows(id));
    }

    @Test void injectedFailureAtEachWriteStageRollsBackAndAllowsRetry() {
        for (Stage stage : Stage.values()) {
            UUID id = portfolio("BACKTEST", "run:failure-" + stage, "20");
            var c = claim(id, UUID.randomUUID(), "4");
            var failing = new CapitalClaimUseCase(new FailingStore(repo(), stage),
                    ignored -> java.util.OptionalInt.of(2));
            assertThrows(IllegalStateException.class, () -> failing.claim(c));
            unchanged(id, "20");
            assertEquals(CapitalClaimResult.Status.RESERVED, useCase(2).claim(c).status());
            assertEquals(1, rows(id));
        }
    }

    private enum Stage { PORTFOLIO_UPDATE, POSITION_INSERT, RESERVATION_INSERT }

    /** Injects inside the same real transaction, after the named durable write attempt. */
    private record FailingStore(CapitalClaimStore delegate, Stage stage) implements CapitalClaimStore {
        @Override public <T> T inTransaction(Function<CapitalClaimStore, T> work) {
            return delegate.inTransaction(tx -> work.apply(new FailingStore(tx, stage)));
        }
        @Override public Optional<Portfolio> lockPortfolio(UUID id) { return delegate.lockPortfolio(id); }
        @Override public long activePositions(UUID id) { return delegate.activePositions(id); }
        @Override public boolean positionMatches(UUID id, String symbol, String exit) {
            return delegate.positionMatches(id, symbol, exit);
        }
        @Override public boolean savePortfolio(Portfolio p, long revision) {
            boolean saved = delegate.savePortfolio(p, revision);
            if (stage == Stage.PORTFOLIO_UPDATE) throw new IllegalStateException("injected after Portfolio update");
            return saved;
        }
        @Override public void insertPosition(PositionSeed seed) {
            delegate.insertPosition(seed);
            if (stage == Stage.POSITION_INSERT) throw new IllegalStateException("injected after Position insert");
        }
        @Override public void insertReservation(CapitalReservation reservation) {
            delegate.insertReservation(reservation);
            if (stage == Stage.RESERVATION_INSERT) throw new IllegalStateException("injected after reservation insert");
        }
        @Override public boolean saveReservation(CapitalReservation reservation, long revision) {
            return delegate.saveReservation(reservation, revision);
        }
        @Override public Optional<CapitalReservationView> byReservationId(UUID id) {
            return delegate.byReservationId(id);
        }
        @Override public Optional<CapitalReservationView> byTradingIntentId(UUID id) {
            return delegate.byTradingIntentId(id);
        }
        @Override public CapitalReservationPage list(CapitalReservationQuery query) {
            return delegate.list(query);
        }
    }

    private PositionView seed(JooqPositionRepository positions, UUID portfolioId) {
        return positions.createPending(new PositionSeed(UUID.randomUUID(), portfolioId,
                "BTCUSDT", VERSION, UUID.randomUUID(), "exit-v1", T.plusSeconds(1)));
    }
    private PositionEntryFact entry() {
        return new PositionEntryFact(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO,
                BigDecimal.ONE, BigDecimal.ONE, T.plusSeconds(2), T.plusSeconds(2));
    }

    private static List<CapitalClaimResult> concurrent(List<CapitalClaim> claims, CapitalClaimUseCase useCase)
            throws Exception {
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(Math.min(20, claims.size()))) {
            List<Future<CapitalClaimResult>> futures = new ArrayList<>();
            for (var c : claims) futures.add(workers.submit(() -> { start.await(); return useCase.claim(c); }));
            start.countDown();
            List<CapitalClaimResult> results = new ArrayList<>();
            for (var future : futures) results.add(future.get());
            return results;
        }
    }
}
