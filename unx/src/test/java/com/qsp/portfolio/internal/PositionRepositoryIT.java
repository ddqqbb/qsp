package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static com.qsp.infrastructure.jooq.generated.tables.PositionFillApplication.POSITION_FILL_APPLICATION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.Position;
import com.qsp.portfolio.application.PositionApplicationUseCase;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;

/** Real PostgreSQL V009, CAS, row-lock, immutable fill identity and keyset proof. */
class PositionRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-07T00:00:00.123456Z");
    private final UUID portfolioId = UUID.randomUUID();
    private final UUID versionId = UUID.randomUUID();

    private JooqPositionRepository repository() {
        return new JooqPositionRepository(DSL.using(postgresDataSource(), SQLDialect.POSTGRES));
    }

    private PositionApplicationUseCase commands() { return new PositionApplicationUseCase(repository()); }

    private void portfolio() {
        var value = Portfolio.initial(portfolioId, new AccountingCurrency("USDT"), bd("1000"), T);
        new JooqPortfolioRepository(DSL.using(postgresDataSource(), SQLDialect.POSTGRES))
                .insert(new PortfolioScope("PAPER", "paper"), value);
    }

    private PositionView pending(JooqPositionRepository repo, UUID intentId, Instant created) {
        return new PositionApplicationUseCase(repo).createPending(new PositionSeed(UUID.randomUUID(), portfolioId, "BTCUSDT", versionId,
                intentId, "origin-exit-v1", created));
    }

    private static PositionEntryFact entry(String amount, Instant at) {
        return new PositionEntryFact(bd(amount), bd("10.123456789012345678901"), bd("0.001"),
                bd("10.124456789012345678901"), bd("10.123456789012345678901"), at, at);
    }

    private static PositionExitFact exit(String amount, String cost, Instant at) {
        return new PositionExitFact(bd(amount), bd(cost), bd("-0.2"), at, at);
    }

    private static BigDecimal bd(String value) { return new BigDecimal(value); }

    @Test void migrationAndAllAuthoritativeFieldsRoundTripWithoutAssetScale() {
        assertEquals(9, postgresMigrationsExecuted());
        portfolio();
        var repo = repository();
        var pending = pending(repo, UUID.randomUUID(), T);
        assertEquals(pending, repo.byPositionId(pending.positionId()).orElseThrow());
        assertEquals(pending, repo.byEntryTradingIntentId(pending.entryTradingIntentId()).orElseThrow());
        var entered = new PositionApplicationUseCase(repo).applyEntry(pending.positionId(), UUID.randomUUID(),
                entry("1.00000000000123456789", T.plusSeconds(1))).position();
        assertEquals(entered, repository().byPositionId(entered.positionId()).orElseThrow());
        assertEquals("origin-exit-v1", entered.exitDefinitionReference());
        assertEquals(versionId, entered.strategyVersionId());
        assertEquals(bd("1.00000000000123456789"), entered.acquiredQuantity());
        assertEquals(bd("10.124456789012345678901"), entered.acquisitionCost());
        assertNull(entered.highestPrice());
        assertNull(entered.highestProfitRate());
        assertEquals(1, entered.revision());
        var peaked = new PositionApplicationUseCase(repo).updatePeak(entered.positionId(),
                new PositionPeakFact(bd("12.123456789012345678901"), bd("0.123456789012345678901"),
                        T.plusSeconds(1), T.plusSeconds(1)));
        var reloadedPeak = repository().byPositionId(entered.positionId()).orElseThrow();
        assertEquals(peaked.highestPrice(), reloadedPeak.highestPrice());
        assertEquals(peaked.highestProfitRate(), reloadedPeak.highestProfitRate());
        assertEquals(peaked.highestProfitRateAt(), reloadedPeak.highestProfitRateAt());
        var second = new PositionApplicationUseCase(repo).applyEntry(pending.positionId(), UUID.randomUUID(),
                entry("0.00000000000000000001", T.plusSeconds(2))).position();
        assertEquals(bd("1.00000000000123456790"), second.remainingQuantity());
        assertEquals(second, repository().byPositionId(second.positionId()).orElseThrow());
        var held = new PositionApplicationUseCase(repo).enterDeepHold(second.positionId(), T.plusSeconds(3));
        var exiting = new PositionApplicationUseCase(repo).beginExit(held.positionId(), T.plusSeconds(4));
        assertEquals("DEEP_HOLD", exiting.preExitState());
        assertEquals(exiting, repository().byPositionId(exiting.positionId()).orElseThrow());
        var residual = new PositionApplicationUseCase(repo).applyExit(exiting.positionId(), UUID.randomUUID(),
                exit("1", "10.124456789012345678901", T.plusSeconds(5))).position();
        assertEquals("PENDING_EXIT", residual.state());
        assertEquals(bd("0.00000000000123456790"), residual.remainingQuantity());
        var restored = new PositionApplicationUseCase(repo).cancelExit(residual.positionId(), T.plusSeconds(6));
        assertEquals("DEEP_HOLD", restored.state());
        assertEquals(restored, repository().byPositionId(restored.positionId()).orElseThrow());
        assertEquals("OPEN", new PositionApplicationUseCase(repo).leaveDeepHold(restored.positionId(), T.plusSeconds(7)).state());
    }

    @Test void publicPeakCommandPersistsMonotonicPeaksTimeAndRevision() {
        portfolio();
        var repo = repository();
        var position = pending(repo, UUID.randomUUID(), T);
        var entered = commands().applyEntry(position.positionId(), UUID.randomUUID(),
                entry("1", T.plusSeconds(1))).position();

        var first = commands().updatePeak(position.positionId(), new PositionPeakFact(
                bd("12.125"), bd("0.10"), T.plusSeconds(2), T.plusSeconds(3)));
        assertEquals(entered.revision() + 1, first.revision());
        assertEquals(T.plusSeconds(2), first.highestProfitRateAt());
        assertEquals(T.plusSeconds(3), first.updatedAt());
        assertEquals(first, repository().byPositionId(position.positionId()).orElseThrow());

        var higherPrice = commands().updatePeak(position.positionId(), new PositionPeakFact(
                bd("13.500"), bd("0.05"), T.plusSeconds(4), T.plusSeconds(5)));
        assertEquals(bd("13.500"), higherPrice.highestPrice());
        assertEquals(bd("0.10"), higherPrice.highestProfitRate());
        assertEquals(T.plusSeconds(2), higherPrice.highestProfitRateAt());
        assertEquals(first.revision() + 1, higherPrice.revision());
        assertEquals(higherPrice, repository().byPositionId(position.positionId()).orElseThrow());

        var higherProfit = commands().updatePeak(position.positionId(), new PositionPeakFact(
                bd("11.000"), bd("0.20"), T.plusSeconds(6), T.plusSeconds(7)));
        assertEquals(bd("13.500"), higherProfit.highestPrice());
        assertEquals(bd("0.20"), higherProfit.highestProfitRate());
        assertEquals(T.plusSeconds(6), higherProfit.highestProfitRateAt());
        assertEquals(higherPrice.revision() + 1, higherProfit.revision());
        assertEquals(higherProfit, repository().byPositionId(position.positionId()).orElseThrow());

        var lower = commands().updatePeak(position.positionId(), new PositionPeakFact(
                bd("10.000"), bd("0.01"), T.plusSeconds(8), T.plusSeconds(9)));
        assertEquals(higherProfit.highestPrice(), lower.highestPrice());
        assertEquals(higherProfit.highestProfitRate(), lower.highestProfitRate());
        assertEquals(higherProfit.highestProfitRateAt(), lower.highestProfitRateAt());
        assertEquals(T.plusSeconds(9), lower.updatedAt());
        assertEquals(higherProfit.revision() + 1, lower.revision());
        assertEquals(lower, repository().byPositionId(position.positionId()).orElseThrow());

        assertThrows(IllegalArgumentException.class, () -> commands().updatePeak(position.positionId(),
                new PositionPeakFact(BigDecimal.ZERO, bd("0.30"), T.plusSeconds(10), T.plusSeconds(11))));
        assertEquals(lower, repository().byPositionId(position.positionId()).orElseThrow());
        assertEquals(1, DSL.using(postgresDataSource(), SQLDialect.POSTGRES)
                .fetchCount(POSITION_FILL_APPLICATION));
    }

    @Test void allSevenStatesAndConstraintsAreDatabaseEnforced() {
        portfolio();
        var repo = repository();
        var p = pending(repo, UUID.randomUUID(), T);
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> new PositionApplicationUseCase(repo).createPending(new PositionSeed(p.positionId(), portfolioId, "BTCUSDT",
                        versionId, UUID.randomUUID(), "origin-exit-v1", T)));
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> pending(repo, p.entryTradingIntentId(), T));
        var cancelled = new PositionApplicationUseCase(repo).cancelEntry(p.positionId(), T.plusSeconds(1));
        assertEquals("CANCELLED", repository().byPositionId(cancelled.positionId()).orElseThrow().state());
        var failed = new PositionApplicationUseCase(repo).failEntry(pending(repo, UUID.randomUUID(), T).positionId(), T.plusSeconds(1));
        assertEquals("FAILED", repository().byPositionId(failed.positionId()).orElseThrow().state());
        var open = new PositionApplicationUseCase(repo).applyEntry(pending(repo, UUID.randomUUID(), T).positionId(), UUID.randomUUID(),
                entry("1", T.plusSeconds(1))).position();
        assertEquals("OPEN", repo.byPositionId(open.positionId()).orElseThrow().state());
        assertEquals("DEEP_HOLD", new PositionApplicationUseCase(repo).enterDeepHold(open.positionId(), T.plusSeconds(2)).state());
        assertEquals("PENDING_EXIT", new PositionApplicationUseCase(repo).beginExit(open.positionId(), T.plusSeconds(3)).state());
        assertEquals("CLOSED", new PositionApplicationUseCase(repo).applyExit(open.positionId(), UUID.randomUUID(),
                exit("1", "10.124456789012345678901", T.plusSeconds(4))).position().state());
        var dsl = DSL.using(postgresDataSource(), SQLDialect.POSTGRES);
        for (String invalid : new String[] {"state = 'BOGUS'", "acquired_quantity = -1",
                "remaining_quantity = 2", "remaining_cost_basis = 1000", "revision = -1",
                "pre_exit_state = 'CLOSED'"}) {
            assertThrows(org.jooq.exception.DataAccessException.class,
                    () -> dsl.execute("UPDATE portfolio_position SET " + invalid + " WHERE id = ?", p.positionId()));
        }
        assertEquals("CANCELLED", repo.byPositionId(p.positionId()).orElseThrow().state());
    }

    @Test void duplicateClaimConflictAndFailedMutationRollback() {
        portfolio();
        var repo = repository();
        var p = pending(repo, UUID.randomUUID(), T);
        UUID fill = UUID.randomUUID();
        var first = new PositionApplicationUseCase(repo).applyEntry(p.positionId(), fill, entry("1", T.plusSeconds(1)));
        assertTrue(first.applied());
        var duplicate = commands().applyEntry(p.positionId(), fill, entry("999", T.plusSeconds(9)));
        assertFalse(duplicate.applied());
        assertEquals(first.position(), duplicate.position());
        var other = pending(repo, UUID.randomUUID(), T);
        assertThrows(IllegalStateException.class,
                () -> new PositionApplicationUseCase(repo).applyEntry(other.positionId(), fill, entry("1", T.plusSeconds(2))));
        assertThrows(IllegalStateException.class,
                () -> new PositionApplicationUseCase(repo).applyExit(p.positionId(), fill, exit("1", "1", T.plusSeconds(2))));
        UUID failedFill = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> new PositionApplicationUseCase(repo).applyEntry(p.positionId(), failedFill, entry("-1", T.plusSeconds(2))));
        var dsl = DSL.using(postgresDataSource(), SQLDialect.POSTGRES);
        assertEquals(0, dsl.fetchCount(POSITION_FILL_APPLICATION,
                POSITION_FILL_APPLICATION.FILL_ID.eq(failedFill)));
        assertTrue(new PositionApplicationUseCase(repo).applyEntry(p.positionId(), failedFill, entry("1", T.plusSeconds(2))).applied());
        var stale = Position.pendingEntry(p.positionId(), p.portfolioId(), p.symbol(), p.strategyVersionId(),
                p.entryTradingIntentId(), p.exitDefinitionReference(), p.createdAt())
                .applyEntry(bd("1"), bd("10"), bd("0"), bd("10"), bd("10"),
                        T.plusSeconds(1), T.plusSeconds(1));
        assertFalse(repo.saveRevision(stale, 0));
    }

    @Test void concurrentEntryIntentCreationHasOnePersistedPosition() throws Exception {
        portfolio();
        UUID intent = UUID.randomUUID();
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var a = workers.submit(() -> { start.await(); return pending(repository(), intent, T); });
            var b = workers.submit(() -> { start.await(); return pending(repository(), intent, T); });
            start.countDown();
            int successes = 0;
            for (var future : new java.util.concurrent.Future[] {a, b}) {
                try { future.get(); successes++; }
                catch (java.util.concurrent.ExecutionException e) {
                    assertInstanceOf(org.jooq.exception.DataAccessException.class, e.getCause());
                }
            }
            assertEquals(1, successes);
        }
        assertEquals(1, DSL.using(postgresDataSource(), SQLDialect.POSTGRES)
                .fetchCount(PORTFOLIO_POSITION, PORTFOLIO_POSITION.ENTRY_TRADING_INTENT_ID.eq(intent)));
    }

    @Test void hundredConcurrentDuplicateDeliveriesAndDistinctFillsHaveNoLostUpdate() throws Exception {
        portfolio();
        var repo = repository();
        UUID id = pending(repo, UUID.randomUUID(), T).positionId();
        UUID fill = UUID.randomUUID();
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(20)) {
            var futures = new ArrayList<java.util.concurrent.Future<PositionApplication>>();
            for (int n = 0; n < 100; n++) futures.add(workers.submit(() -> {
                start.await();
                return commands().applyEntry(id, fill, entry("1", T.plusSeconds(1)));
            }));
            start.countDown();
            assertEquals(1, futures.stream().filter(f -> {
                try { return f.get().applied(); }
                catch (Exception e) { throw new AssertionError(e); }
            }).count());
        }
        assertEquals(bd("1"), repo.byPositionId(id).orElseThrow().remainingQuantity());
        assertEquals(1, repo.byPositionId(id).orElseThrow().revision());
        var next = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var a = workers.submit(() -> { next.await(); return new PositionApplicationUseCase(repo).applyEntry(id, UUID.randomUUID(),
                    entry("0.1", T.plusSeconds(2))); });
            var b = workers.submit(() -> { next.await(); return new PositionApplicationUseCase(repo).applyEntry(id, UUID.randomUUID(),
                    entry("0.2", T.plusSeconds(2))); });
            next.countDown();
            assertTrue(a.get().applied());
            assertTrue(b.get().applied());
        }
        assertEquals(bd("1.3"), repo.byPositionId(id).orElseThrow().remainingQuantity());
        assertEquals(3, repo.byPositionId(id).orElseThrow().revision());
        assertEquals(3, DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(POSITION_FILL_APPLICATION));
    }

    @Test void exitSingleFlightAndAuthoritativeActiveCount() throws Exception {
        portfolio();
        var repo = repository();
        UUID pendingId = pending(repo, UUID.randomUUID(), T).positionId();
        UUID openId = pending(repo, UUID.randomUUID(), T).positionId();
        new PositionApplicationUseCase(repo).applyEntry(openId, UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        UUID heldId = pending(repo, UUID.randomUUID(), T).positionId();
        new PositionApplicationUseCase(repo).applyEntry(heldId, UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        new PositionApplicationUseCase(repo).enterDeepHold(heldId, T.plusSeconds(2));
        UUID exitingId = pending(repo, UUID.randomUUID(), T).positionId();
        new PositionApplicationUseCase(repo).applyEntry(exitingId, UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var a = workers.submit(() -> { start.await(); return new PositionApplicationUseCase(repo).beginExit(exitingId, T.plusSeconds(2)); });
            var b = workers.submit(() -> { start.await(); return new PositionApplicationUseCase(repo).beginExit(exitingId, T.plusSeconds(2)); });
            start.countDown();
            int successes = 0;
            for (var future : new java.util.concurrent.Future[] {a, b}) {
                try { future.get(); successes++; }
                catch (java.util.concurrent.ExecutionException e) {
                    assertInstanceOf(IllegalStateException.class, e.getCause());
                }
            }
            assertEquals(1, successes);
        }
        assertEquals(4, repo.activeCount(portfolioId));
        new PositionApplicationUseCase(repo).cancelEntry(pendingId, T.plusSeconds(3));
        new PositionApplicationUseCase(repo).beginExit(openId, T.plusSeconds(3));
        new PositionApplicationUseCase(repo).applyExit(openId, UUID.randomUUID(), exit("1", "10.124456789012345678901", T.plusSeconds(4)));
        assertEquals(2, repo.activeCount(portfolioId));
        assertEquals(0, repo.activeCount(UUID.randomUUID()));
        assertEquals("PENDING_EXIT", repository().byPositionId(exitingId).orElseThrow().state());
    }

    @Test void keysetFiltersAndManageableReadsAreBoundedPureAndOriginOwned() {
        portfolio();
        var repo = repository();
        var ids = new HashSet<UUID>();
        for (int i = 0; i < 4; i++) {
            var p = pending(repo, UUID.randomUUID(), T);
            ids.add(p.positionId());
            new PositionApplicationUseCase(repo).applyEntry(p.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        }
        var q = new PositionQuery(portfolioId, versionId, "BTCUSDT", "OPEN", 2, null);
        var first = repo.list(q);
        assertEquals(2, first.items().size());
        assertNotNull(first.nextCursor());
        var inserted = pending(repo, UUID.randomUUID(), T.plusSeconds(2));
        new PositionApplicationUseCase(repo).applyEntry(inserted.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(3)));
        var second = repo.list(new PositionQuery(portfolioId, versionId, "BTCUSDT", "OPEN", 2,
                first.nextCursor()));
        assertEquals(2, second.items().size());
        var seen = new HashSet<UUID>();
        first.items().forEach(p -> seen.add(p.positionId()));
        second.items().forEach(p -> seen.add(p.positionId()));
        assertEquals(ids, seen);
        assertNull(second.nextCursor());
        assertThrows(InvalidCursorException.class, () -> repo.list(new PositionQuery(
                portfolioId, versionId, "ETHUSDT", "OPEN", 2, first.nextCursor())));
        assertEquals(5, repo.manageable(portfolioId, versionId, "BTCUSDT", 10, null).items().size());
        assertEquals(0, repo.manageable(portfolioId, UUID.randomUUID(), "BTCUSDT", 10, null).items().size());
        assertEquals(0, repo.list(new PositionQuery(portfolioId, versionId, "ETHUSDT", null, 10, null)).items().size());
        assertEquals(5, DSL.using(postgresDataSource(), SQLDialect.POSTGRES).fetchCount(PORTFOLIO_POSITION));
        assertEquals(5, repo.activeCount(portfolioId));
        assertEquals(versionId, repo.byPositionId(inserted.positionId()).orElseThrow().strategyVersionId());
    }

    @Test void manageableIsScopedToPortfolioAndCursorCannotCrossScope() {
        portfolio();
        UUID otherPortfolioId = UUID.randomUUID();
        var otherPortfolio = Portfolio.initial(otherPortfolioId, new AccountingCurrency("USDT"), bd("1000"), T);
        new JooqPortfolioRepository(DSL.using(postgresDataSource(), SQLDialect.POSTGRES))
                .insert(new PortfolioScope("BACKTEST", "run:other"), otherPortfolio);
        var repo = repository();
        var ownOpen = pending(repo, UUID.randomUUID(), T);
        commands().applyEntry(ownOpen.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        var ownHold = pending(repo, UUID.randomUUID(), T);
        commands().applyEntry(ownHold.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        commands().enterDeepHold(ownHold.positionId(), T.plusSeconds(2));
        var ownPending = pending(repo, UUID.randomUUID(), T);
        var otherOpen = commands().createPending(new PositionSeed(UUID.randomUUID(), otherPortfolioId,
                "BTCUSDT", versionId, UUID.randomUUID(), "other-origin-v1", T));
        commands().applyEntry(otherOpen.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        var otherHold = commands().createPending(new PositionSeed(UUID.randomUUID(), otherPortfolioId,
                "BTCUSDT", versionId, UUID.randomUUID(), "other-origin-v1", T));
        commands().applyEntry(otherHold.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        commands().enterDeepHold(otherHold.positionId(), T.plusSeconds(2));
        var otherExiting = commands().createPending(new PositionSeed(UUID.randomUUID(), otherPortfolioId,
                "BTCUSDT", versionId, UUID.randomUUID(), "other-origin-v1", T));
        commands().applyEntry(otherExiting.positionId(), UUID.randomUUID(), entry("1", T.plusSeconds(1)));
        commands().beginExit(otherExiting.positionId(), T.plusSeconds(2));

        var own = repo.manageable(portfolioId, versionId, "BTCUSDT", 1, null);
        assertEquals(1, own.items().size());
        assertNotNull(own.nextCursor());
        var ownNext = repo.manageable(portfolioId, versionId, "BTCUSDT", 1, own.nextCursor());
        assertNull(ownNext.nextCursor());
        var ownIds = new HashSet<>(own.items().stream().map(PositionView::positionId).toList());
        ownNext.items().forEach(view -> ownIds.add(view.positionId()));
        assertEquals(java.util.Set.of(ownOpen.positionId(), ownHold.positionId()), ownIds);
        assertEquals(java.util.Set.of("OPEN", "DEEP_HOLD"),
                java.util.Set.of(repo.byPositionId(ownOpen.positionId()).orElseThrow().state(),
                        repo.byPositionId(ownHold.positionId()).orElseThrow().state()));
        assertThrows(InvalidCursorException.class,
                () -> repo.manageable(otherPortfolioId, versionId, "BTCUSDT", 1, own.nextCursor()));

        var other = repo.manageable(otherPortfolioId, versionId, "BTCUSDT", 10, null).items();
        assertEquals(java.util.Set.of(otherOpen.positionId(), otherHold.positionId()),
                new HashSet<>(other.stream().map(PositionView::positionId).toList()));
        assertTrue(other.stream().allMatch(view -> view.portfolioId().equals(otherPortfolioId)
                && view.strategyVersionId().equals(versionId)
                && (view.state().equals("OPEN") || view.state().equals("DEEP_HOLD"))));
        assertEquals("PENDING_ENTRY", repo.byPositionId(ownPending.positionId()).orElseThrow().state());
        assertEquals("PENDING_EXIT", repo.byPositionId(otherExiting.positionId()).orElseThrow().state());
    }
}
