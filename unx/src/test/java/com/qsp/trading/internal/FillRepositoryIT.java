package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.FillRecord.FILL_RECORD;
import static com.qsp.infrastructure.jooq.generated.tables.OrderRecord.ORDER_RECORD;
import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.internal.JooqCapitalClaimRepository;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.api.Fills;
import com.qsp.trading.application.*;
import com.qsp.trading.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(classes = QspApplication.class)
@ActiveProfiles("local")
class FillRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    @Autowired TradingIntentStore intents;
    @Autowired PortfolioStore portfolios;
    @Autowired JooqCapitalClaimRepository claims;
    @Autowired ExecutionRequestPreparation preparation;
    @Autowired ExecutionRequestStore requests;
    @Autowired JooqOrderRepository orders;
    @Autowired JooqFillRepository fills;
    @Autowired Fills queries;
    @Autowired DSLContext dsl;
    @Autowired PlatformTransactionManager manager;

    private <T> T tx(java.util.function.Supplier<T> work) {
        return new TransactionTemplate(manager).execute(status -> work.get());
    }
    private Order order() {
        UUID portfolio = UUID.randomUUID(), position = UUID.randomUUID(), version = UUID.randomUUID();
        portfolios.insert(new PortfolioScope("BACKTEST", "run:" + portfolio),
                Portfolio.initial(portfolio, new AccountingCurrency("USDT"), new BigDecimal("1000"), T));
        var intent = intents.insertOrExisting(TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(),
                portfolio, version, "BTCUSDT", TradingAction.OPEN_POSITION, null,
                new BigDecimal("100"), null, ExecutionMode.BACKTEST, T));
        var claim = new CapitalClaim(UUID.randomUUID(), portfolio, intent.tradingIntentId(),
                position, version, "BTCUSDT", "version", "USDT", new BigDecimal("100"), T);
        assertEquals(CapitalClaimResult.Status.RESERVED,
                new CapitalClaimUseCase(claims, ignored -> java.util.OptionalInt.of(2)).claim(claim).status());
        var eligible = intent.eligible(T);
        assertTrue(intents.saveRevision(eligible, 0));
        assertTrue(intents.saveRevision(eligible.reserve(T), 1));
        var request = ExecutionRequest.prepare(UUID.randomUUID(), intent.tradingIntentId(),
                portfolio, position, "BTCUSDT", TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, new BigDecimal("100"),
                new BigDecimal("2.000"), null, ExecutionMode.BACKTEST, T);
        tx(() -> preparation.persistReserved(request));
        return new ExecutionObservationApplicationService(orders, requests, intents, manager)
                .createFromAdmittedRequest(request.executionRequestId(), UUID.randomUUID(), T);
    }
    private static FeeFact direct() {
        return new FeeFact(new BigDecimal("0.05"), "USDT", "USDT", new BigDecimal("0.05"),
                FeeConversionStatus.DIRECT, null, null, null);
    }
    private static Fill fill(Order order, String key, String amount, FeeFact fee) {
        return Fill.fromOrder(UUID.randomUUID(), order,
                new FillIdentity(order.orderId(), FillSource.BACKTEST_SIMULATOR, "fixture-v1", key),
                null, new BigDecimal(amount), new BigDecimal("50"),
                new BigDecimal(amount).multiply(new BigDecimal("50")), fee,
                T.plusSeconds(1), T.plusSeconds(2));
    }
    private static Fill redelivery(Fill source, UUID proposedId, Instant receivedAt) {
        return new Fill(proposedId, source.identity(), source.executionRequestId(),
                source.tradingIntentId(), source.portfolioId(), source.positionId(),
                source.strategyVersionId(), source.clientOrderId(), source.exchangeTradeId(),
                source.symbol(), source.side(), source.executionMode(), source.quantity(),
                source.price(), source.quoteAmount(), source.fee(), source.executedAt(), receivedAt);
    }

    @Test void durableMultipleFeesAndNoEconomicEffectsBeforeAck() {
        assertEquals(20, postgresMigrationsExecuted());
        var order = order();
        assertEquals(OrderStatus.CREATED, order.status());
        var beforeOrder = dsl.selectFrom(ORDER_RECORD).where(ORDER_RECORD.ID.eq(order.orderId())).fetchOne().intoMap();
        var beforePortfolio = dsl.selectFrom(PORTFOLIO).where(PORTFOLIO.ID.eq(order.portfolioId())).fetchOne().intoMap();
        var beforePosition = dsl.selectFrom(PORTFOLIO_POSITION)
                .where(PORTFOLIO_POSITION.ID.eq(order.positionId())).fetchOne().intoMap();
        var a = fill(order, "sim-1", "0.25", direct());
        var b = fill(order, "sim-2", "0.75", new FeeFact(new BigDecimal("0.00002"),
                "BTC", "USDT", null, FeeConversionStatus.PENDING, null, null, null));
        var c = fill(order, "sim-3", "0.50", new FeeFact(new BigDecimal("0.01"),
                "BNB", "USDT", new BigDecimal("6"), FeeConversionStatus.CONVERTED,
                new BigDecimal("600"), "historical-feed", T.plusSeconds(1)));
        var d = fill(order, "sim-4", "0.25", new FeeFact(new BigDecimal("0.001"),
                "BTC", "USDT", null, FeeConversionStatus.UNAVAILABLE, null, null, null));
        var e = fill(order, "sim-5", "0.25", new FeeFact(BigDecimal.ZERO,
                "USDT", "USDT", BigDecimal.ZERO, FeeConversionStatus.DIRECT, null, null, null));
        for (var fill : new Fill[] {a, b, c, d, e})
            assertEquals(fill.fillId(), fills.insertOrExisting(fill).fillId());
        assertEquals(5, dsl.fetchCount(FILL_RECORD));
        assertEquals(5, queries.byOrder(order.portfolioId(), order.orderId(), 100).size());
        assertTrue(queries.byId(UUID.randomUUID(), a.fillId()).isEmpty());
        assertTrue(queries.byOrder(UUID.randomUUID(), order.orderId(), 100).isEmpty());
        assertEquals(a, new JooqFillRepository(dsl).byIdentity(a.identity()).orElseThrow());
        assertNull(fills.byId(b.fillId()).orElseThrow().fee().quoteValue());
        assertEquals(beforeOrder, dsl.selectFrom(ORDER_RECORD)
                .where(ORDER_RECORD.ID.eq(order.orderId())).fetchOne().intoMap());
        assertEquals(beforePortfolio, dsl.selectFrom(PORTFOLIO)
                .where(PORTFOLIO.ID.eq(order.portfolioId())).fetchOne().intoMap());
        assertEquals(beforePosition, dsl.selectFrom(PORTFOLIO_POSITION)
                .where(PORTFOLIO_POSITION.ID.eq(order.positionId())).fetchOne().intoMap());
    }

    @Test void concurrentReplayAndConflictingPayloadsKeepOneCanonicalFact() throws Exception {
        var order = order();
        var original = fill(order, "one-key", "0.25", direct());
        assertEquals(original, fills.insertOrExisting(original));
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<Fill>>();
            for (int i = 0; i < 120; i++) {
                var retry = redelivery(original, UUID.randomUUID(), T.plusSeconds(3 + i));
                tasks.add(pool.submit(() -> {
                gate.await();
                return fills.insertOrExisting(retry);
                }));
            }
            gate.countDown();
            for (var task : tasks) assertEquals(original, task.get());
        }
        try (var connection = postgresDataSource().getConnection()) {
            var restarted = new JooqFillRepository(DSL.using(connection, SQLDialect.POSTGRES));
            assertEquals(original, restarted.byIdentity(original.identity()).orElseThrow());
            assertEquals(original, restarted.insertOrExisting(redelivery(original,
                    UUID.randomUUID(), T.plusSeconds(500))));
        }
        var conflict = fill(order, "one-key", "0.30", direct());
        assertThrows(FillConflictException.class, () -> fills.insertOrExisting(conflict));
        var changedExecutionTime = new Fill(UUID.randomUUID(), original.identity(),
                original.executionRequestId(), original.tradingIntentId(), original.portfolioId(),
                original.positionId(), original.strategyVersionId(), original.clientOrderId(),
                original.exchangeTradeId(), original.symbol(), original.side(), original.executionMode(),
                original.quantity(), original.price(), original.quoteAmount(), original.fee(),
                original.executedAt().plusSeconds(1), original.receivedAt().plusSeconds(2));
        assertThrows(FillConflictException.class, () -> fills.insertOrExisting(changedExecutionTime));
        var changedFee = redelivery(original, UUID.randomUUID(), T.plusSeconds(4));
        changedFee = new Fill(changedFee.fillId(), changedFee.identity(), changedFee.executionRequestId(),
                changedFee.tradingIntentId(), changedFee.portfolioId(), changedFee.positionId(),
                changedFee.strategyVersionId(), changedFee.clientOrderId(), changedFee.exchangeTradeId(),
                changedFee.symbol(), changedFee.side(), changedFee.executionMode(), changedFee.quantity(),
                changedFee.price(), changedFee.quoteAmount(), new FeeFact(new BigDecimal("0.06"),
                        "USDT", "USDT", new BigDecimal("0.06"), FeeConversionStatus.DIRECT,
                        null, null, null), changedFee.executedAt(), changedFee.receivedAt());
        var changedFeeProposal = changedFee;
        assertThrows(FillConflictException.class, () -> fills.insertOrExisting(changedFeeProposal));
        assertEquals(1, dsl.fetchCount(FILL_RECORD));
        assertEquals(original, new JooqFillRepository(dsl).byIdentity(original.identity()).orElseThrow());
    }

    @Test void conversionProvenanceChangeIsConflictDespiteLaterReceipt() {
        var order = order();
        var converted = new FeeFact(new BigDecimal("0.01"), "BNB", "USDT",
                new BigDecimal("6"), FeeConversionStatus.CONVERTED,
                new BigDecimal("600"), "historical-feed-a", T.plusSeconds(1));
        var original = fills.insertOrExisting(fill(order, "converted", "0.25", converted));
        var changed = redelivery(original, UUID.randomUUID(), T.plusSeconds(10));
        changed = new Fill(changed.fillId(), changed.identity(), changed.executionRequestId(),
                changed.tradingIntentId(), changed.portfolioId(), changed.positionId(),
                changed.strategyVersionId(), changed.clientOrderId(), changed.exchangeTradeId(),
                changed.symbol(), changed.side(), changed.executionMode(), changed.quantity(),
                changed.price(), changed.quoteAmount(), new FeeFact(new BigDecimal("0.01"),
                        "BNB", "USDT", new BigDecimal("6"), FeeConversionStatus.CONVERTED,
                        new BigDecimal("600"), "historical-feed-b", T.plusSeconds(1)),
                changed.executedAt(), changed.receivedAt());
        var changedProposal = changed;
        assertThrows(FillConflictException.class, () -> fills.insertOrExisting(changedProposal));
        assertEquals(original, fills.byId(original.fillId()).orElseThrow());
    }

    @Test void racingDifferentSourceKeysWithSameFillIdReturnTypedConflictAndKeepWinner() throws Exception {
        var order = order();
        var first = fill(order, "collision-a", "0.25", direct());
        var other = fill(order, "collision-b", "0.30", direct());
        var second = new Fill(first.fillId(), other.identity(), other.executionRequestId(),
                other.tradingIntentId(), other.portfolioId(), other.positionId(),
                other.strategyVersionId(), other.clientOrderId(), other.exchangeTradeId(),
                other.symbol(), other.side(), other.executionMode(), other.quantity(),
                other.price(), other.quoteAmount(), other.fee(), other.executedAt(), other.receivedAt());
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { gate.await(); return fills.insertOrExisting(first); });
            var b = pool.submit(() -> { gate.await(); return fills.insertOrExisting(second); });
            gate.countDown();
            var outcomes = new ArrayList<Object>();
            for (var future : java.util.List.of(a, b)) {
                try { outcomes.add(future.get()); }
                catch (java.util.concurrent.ExecutionException failure) { outcomes.add(failure.getCause()); }
            }
            assertEquals(1, outcomes.stream().filter(Fill.class::isInstance).count());
            assertEquals(1, outcomes.stream().filter(FillConflictException.class::isInstance).count(),
                    () -> outcomes.toString());
            var winner = (Fill) outcomes.stream().filter(Fill.class::isInstance).findFirst().orElseThrow();
            assertEquals(winner, fills.byId(first.fillId()).orElseThrow());
            var losingProposal = winner.identity().equals(first.identity()) ? second : first;
            assertThrows(FillConflictException.class, () -> tx(() -> {
                fills.insertOrExisting(fill(order, "must-rollback", "0.10", direct()));
                fills.insertOrExisting(losingProposal);
                return null;
            }));
            assertTrue(fills.byIdentity(new FillIdentity(order.orderId(),
                    FillSource.BACKTEST_SIMULATOR, "fixture-v1", "must-rollback")).isEmpty());
        }
        assertEquals(1, dsl.fetchCount(FILL_RECORD));
    }

    @Test void genuineInfrastructureFailureIsNotAnIdentityConflict() throws Exception {
        var proposal = fill(order(), "infra", "0.25", direct());
        try (var closed = postgresDataSource().getConnection()) {
            closed.close();
            var failing = new JooqFillRepository(DSL.using(closed, SQLDialect.POSTGRES));
            var error = assertThrows(org.jooq.exception.DataAccessException.class,
                    () -> failing.insertOrExisting(proposal));
            assertNotEquals(FillConflictException.class, error.getClass());
        }
        // A SELECT can read through SHARE, while the INSERT blocks and times out.
        // This exercises the insert catch path with a real non-23505 PostgreSQL failure.
        try (var locker = postgresDataSource().getConnection();
                var worker = postgresDataSource().getConnection()) {
            locker.setAutoCommit(false);
            DSL.using(locker, SQLDialect.POSTGRES).execute("LOCK TABLE fill_record IN SHARE MODE");
            DSL.using(worker, SQLDialect.POSTGRES).execute("SET statement_timeout = '200ms'");
            try {
                assertThrows(org.jooq.exception.DataAccessException.class,
                        () -> new JooqFillRepository(DSL.using(worker, SQLDialect.POSTGRES))
                                .insertOrExisting(proposal));
            } finally {
                locker.rollback();
            }
        }
        assertEquals(0, dsl.fetchCount(FILL_RECORD));
    }

    @Test void concurrentConflictingProposalsHaveOneWinner() throws Exception {
        var order = order();
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int i = 0; i < 120; i++) {
                final int number = i;
                tasks.add(pool.submit(() -> {
                    gate.await();
                    try {
                        fills.insertOrExisting(fill(order, "contested", "0." + (100 + number), direct()));
                        return true;
                    } catch (FillConflictException expected) {
                        return false;
                    }
                }));
            }
            gate.countDown();
            int accepted = 0;
            for (var task : tasks) if (task.get()) accepted++;
            assertEquals(1, accepted);
        }
        assertEquals(1, dsl.fetchCount(FILL_RECORD));
    }

    @Test void directSqlForgeryImmutabilityAndOuterRollback() {
        var order = order();
        var fill = fills.insertOrExisting(fill(order, "safe", "0.25", direct()));
        var row = dsl.selectFrom(FILL_RECORD).where(FILL_RECORD.ID.eq(fill.fillId())).fetchOne();
        for (var mutation : new String[] {"order", "portfolio", "symbol", "side", "mode",
                "position", "fee", "live", "negative", "missing-key"}) {
            var forged = row.copy();
            forged.setId(UUID.randomUUID());
            forged.setSourceTradeKey("forged-" + mutation);
            switch (mutation) {
                case "order" -> forged.setOrderId(UUID.randomUUID());
                case "portfolio" -> forged.setPortfolioId(UUID.randomUUID());
                case "symbol" -> forged.setSymbol("ETHUSDT");
                case "side" -> forged.setSide("SELL");
                case "mode" -> forged.setExecutionMode("LIVE");
                case "position" -> forged.setPositionId(UUID.randomUUID());
                case "fee" -> forged.setFeeQuoteValue(new BigDecimal("999"));
                case "live" -> {
                    forged.setSource("EXCHANGE");
                    forged.setExecutionMode("LIVE");
                    forged.setExchangeTradeId(forged.getSourceTradeKey());
                }
                case "negative" -> forged.setQuantity(new BigDecimal("-1"));
                case "missing-key" -> forged.setSourceTradeKey("");
                default -> throw new AssertionError();
            }
            assertThrows(RuntimeException.class, () -> dsl.insertInto(FILL_RECORD).set(forged).execute());
        }
        assertThrows(RuntimeException.class, () -> dsl.update(FILL_RECORD)
                .set(FILL_RECORD.QUANTITY, new BigDecimal("9"))
                .where(FILL_RECORD.ID.eq(fill.fillId())).execute());
        assertThrows(RuntimeException.class, () -> dsl.deleteFrom(FILL_RECORD)
                .where(FILL_RECORD.ID.eq(fill.fillId())).execute());
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            fills.insertOrExisting(fill(order, "rollback", "0.25", direct()));
            throw new IllegalStateException("outer rollback");
        }));
        assertEquals(1, dsl.fetchCount(FILL_RECORD));
    }
}
