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
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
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

    @Test void durableMultipleFeesAndNoEconomicEffectsBeforeAck() {
        assertEquals(15, postgresMigrationsExecuted());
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
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<Fill>>();
            for (int i = 0; i < 120; i++) tasks.add(pool.submit(() -> {
                gate.await();
                return fills.insertOrExisting(original);
            }));
            gate.countDown();
            var ids = new HashSet<UUID>();
            for (var task : tasks) ids.add(task.get().fillId());
            assertEquals(java.util.Set.of(original.fillId()), ids);
        }
        var replayWithOtherLocalId = fill(order, "one-key", "0.25", direct());
        assertEquals(original.fillId(), fills.insertOrExisting(replayWithOtherLocalId).fillId());
        var conflict = fill(order, "one-key", "0.30", direct());
        assertThrows(FillConflictException.class, () -> fills.insertOrExisting(conflict));
        assertEquals(1, dsl.fetchCount(FILL_RECORD));
        assertEquals(original, new JooqFillRepository(dsl).byIdentity(original.identity()).orElseThrow());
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
