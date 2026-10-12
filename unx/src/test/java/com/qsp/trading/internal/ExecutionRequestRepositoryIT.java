package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.ExecutionRequest.EXECUTION_REQUEST;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.internal.JooqCapitalClaimRepository;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.api.*;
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
class ExecutionRequestRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    @Autowired TradingIntentStore intents;
    @Autowired PortfolioStore portfolios;
    @Autowired JooqCapitalClaimRepository claims;
    @Autowired ExecutionRequestPreparation preparation;
    @Autowired JooqExecutionRequestRepository requests;
    @Autowired ExecutionRequests queries;
    @Autowired PlatformTransactionManager transactions;
    @Autowired DSLContext dsl;

    private record Fixture(UUID intentId, UUID portfolioId, UUID positionId, UUID versionId) { }

    private Fixture reserved() {
        var portfolioId = UUID.randomUUID();
        var intentId = UUID.randomUUID();
        var positionId = UUID.randomUUID();
        var versionId = UUID.randomUUID();
        portfolios.insert(new PortfolioScope("PAPER", "paper"), Portfolio.initial(
                portfolioId, new AccountingCurrency("USDT"), new BigDecimal("1000"), T));
        var intent = TradingIntent.create(intentId, UUID.randomUUID(), portfolioId, versionId,
                "BTCUSDT", TradingAction.OPEN_POSITION, null, new BigDecimal("100.000"), null,
                ExecutionMode.PAPER, T);
        intents.insertOrExisting(intent);
        var claim = new CapitalClaim(UUID.randomUUID(), portfolioId, intentId, positionId, versionId,
                "BTCUSDT", "exit-v1", "USDT", new BigDecimal("100"), T.plusSeconds(1));
        assertEquals(CapitalClaimResult.Status.RESERVED,
                new CapitalClaimUseCase(claims, ignored -> java.util.OptionalInt.of(2)).claim(claim).status());
        var eligible = intent.eligible(T.plusSeconds(2));
        assertTrue(intents.saveRevision(eligible, 0));
        assertTrue(intents.saveRevision(eligible.reserve(T.plusSeconds(3)), 1));
        return new Fixture(intentId, portfolioId, positionId, versionId);
    }

    private ExecutionRequest request(Fixture f, UUID id) {
        return ExecutionRequest.prepare(id, f.intentId(), f.portfolioId(), f.positionId(),
                "BTCUSDT", TradingAction.OPEN_POSITION, ExecutionOrderType.MARKET, null,
                new BigDecimal("100.000"), new BigDecimal("0.001234567890123456789"), null,
                ExecutionMode.PAPER, T.plusSeconds(3));
    }
    private <T> T tx(java.util.function.Supplier<T> work) {
        return new TransactionTemplate(transactions).execute(status -> work.get());
    }

    @Test void guardedPreparationRoundTripsAndOuterRollbackLeavesNoRequest() {
        assertEquals(22, postgresMigrationsExecuted());
        var f = reserved();
        var proposed = request(f, UUID.randomUUID());
        assertThrows(org.springframework.transaction.IllegalTransactionStateException.class,
                () -> preparation.persistReserved(proposed));
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            assertEquals(proposed, preparation.persistReserved(proposed));
            assertEquals(proposed, requests.byIntent(f.intentId()).orElseThrow());
            throw new IllegalStateException("later Admission stage failed");
        }));
        assertTrue(requests.byIntent(f.intentId()).isEmpty());
        var persisted = tx(() -> preparation.persistReserved(proposed));
        assertEquals(proposed, persisted);
        assertEquals(persisted, tx(() -> preparation.persistReserved(proposed)));
        assertEquals(persisted, new JooqExecutionRequestRepository(dsl).byId(proposed.executionRequestId()).orElseThrow());
        assertEquals(persisted.clientOrderId(), queries.byId(f.portfolioId(), proposed.executionRequestId())
                .orElseThrow().clientOrderId());
        assertEquals(persisted.clientOrderId(), queries.byIntent(f.portfolioId(), f.intentId())
                .orElseThrow().clientOrderId());
        assertTrue(queries.byId(UUID.randomUUID(), proposed.executionRequestId()).isEmpty());
        assertTrue(queries.byIntent(UUID.randomUUID(), f.intentId()).isEmpty());
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
    }

    @Test void concurrentSameIntentHasOneCanonicalIdentityAndConflictsFailClosed() throws Exception {
        var f = reserved();
        var proposed = request(f, UUID.randomUUID());
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(12)) {
            var futures = new ArrayList<java.util.concurrent.Future<ExecutionRequest>>();
            for (int i = 0; i < 100; i++) futures.add(pool.submit(() -> {
                gate.await();
                return tx(() -> preparation.persistReserved(proposed));
            }));
            gate.countDown();
            var identities = new HashSet<UUID>();
            var clientIds = new HashSet<String>();
            for (var future : futures) {
                var result = future.get();
                identities.add(result.executionRequestId());
                clientIds.add(result.clientOrderId());
            }
            assertEquals(1, identities.size());
            assertEquals(1, clientIds.size());
        }
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
        assertThrows(IllegalStateException.class, () -> tx(() -> preparation.persistReserved(
                request(f, UUID.randomUUID()))));
        var changed = new ExecutionRequest(proposed.executionRequestId(), proposed.tradingIntentId(),
                proposed.portfolioId(), proposed.positionId(), proposed.symbol(), proposed.side(),
                ExecutionOrderType.LIMIT, proposed.requestedQuantity(), proposed.requestedQuoteAmount(),
                proposed.resolvedQuantity(), proposed.normalizedQuantity(), BigDecimal.ONE, proposed.executionMode(), proposed.state(),
                proposed.clientOrderId(), proposed.createdAt(), proposed.revision());
        assertThrows(IllegalStateException.class, () -> tx(() -> preparation.persistReserved(changed)));
        assertEquals(proposed, requests.byIntent(f.intentId()).orElseThrow());
    }

    @Test void databaseConstraintsRejectForeignIntentAndImmutableMutation() {
        var f = reserved();
        var proposed = request(f, UUID.randomUUID());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl.insertInto(EXECUTION_REQUEST)
                .set(EXECUTION_REQUEST.ID, UUID.randomUUID())
                .set(EXECUTION_REQUEST.TRADING_INTENT_ID, f.intentId())
                .set(EXECUTION_REQUEST.PORTFOLIO_ID, UUID.randomUUID())
                .set(EXECUTION_REQUEST.POSITION_ID, f.positionId())
                .set(EXECUTION_REQUEST.SYMBOL, "BTCUSDT")
                .set(EXECUTION_REQUEST.SIDE, "BUY")
                .set(EXECUTION_REQUEST.ORDER_TYPE, "MARKET")
                .set(EXECUTION_REQUEST.REQUESTED_QUOTE_AMOUNT, new BigDecimal("100"))
                .set(EXECUTION_REQUEST.NORMALIZED_QUANTITY, BigDecimal.ONE)
                .set(EXECUTION_REQUEST.EXECUTION_MODE, "PAPER")
                .set(EXECUTION_REQUEST.STATE, "PREPARED")
                .set(EXECUTION_REQUEST.CLIENT_ORDER_ID, ExecutionRequest.clientOrderIdFor(UUID.randomUUID()))
                .set(EXECUTION_REQUEST.CREATED_AT, T.atOffset(java.time.ZoneOffset.UTC))
                .set(EXECUTION_REQUEST.REVISION, 0L).execute());
        tx(() -> preparation.persistReserved(proposed));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl.update(EXECUTION_REQUEST)
                .set(EXECUTION_REQUEST.NORMALIZED_QUANTITY, BigDecimal.TEN)
                .where(EXECUTION_REQUEST.ID.eq(proposed.executionRequestId())).execute());
        assertEquals(proposed, requests.byId(proposed.executionRequestId()).orElseThrow());
    }

    @Test void creationRejectsUnreservedAndConflictingOriginFacts() {
        var f = reserved();
        var base = request(f, UUID.randomUUID());
        var created = TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(), f.portfolioId(),
                f.versionId(), "BTCUSDT", TradingAction.OPEN_POSITION, null,
                new BigDecimal("100.000"), null, ExecutionMode.PAPER, T);
        intents.insertOrExisting(created);
        var unreserved = ExecutionRequest.prepare(UUID.randomUUID(), created.tradingIntentId(),
                f.portfolioId(), f.positionId(), "BTCUSDT", TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, new BigDecimal("100.000"), BigDecimal.ONE,
                null, ExecutionMode.PAPER, T.plusSeconds(3));
        assertThrows(IllegalStateException.class, () -> tx(() -> preparation.persistReserved(unreserved)));
        assertThrows(org.jooq.exception.DataAccessException.class,
                () -> requests.insertOrExisting(unreserved));
        assertTrue(requests.byIntent(created.tradingIntentId()).isEmpty());

        assertRejectedVariant(base, UUID.randomUUID(), base.positionId(), base.side(),
                base.requestedQuoteAmount(), base.executionMode());
        assertRejectedVariant(base, base.portfolioId(), UUID.randomUUID(), base.side(),
                base.requestedQuoteAmount(), base.executionMode());
        assertRejectedVariant(base, base.portfolioId(), base.positionId(), ExecutionSide.SELL,
                base.requestedQuoteAmount(), base.executionMode());
        assertRejectedVariant(base, base.portfolioId(), base.positionId(), base.side(),
                new BigDecimal("200"), base.executionMode());
        assertRejectedVariant(base, base.portfolioId(), base.positionId(), base.side(),
                base.requestedQuoteAmount(), ExecutionMode.LIVE);
        assertTrue(requests.byIntent(f.intentId()).isEmpty());
    }

    private void assertRejectedVariant(ExecutionRequest base, UUID portfolioId, UUID positionId,
            ExecutionSide side, BigDecimal quote, ExecutionMode mode) {
        var variant = new ExecutionRequest(base.executionRequestId(), base.tradingIntentId(),
                portfolioId, positionId, base.symbol(), side, base.orderType(),
                base.requestedQuantity(), quote, side == ExecutionSide.SELL ? base.normalizedQuantity() : null,
                base.normalizedQuantity(), base.normalizedPrice(),
                mode, base.state(), base.clientOrderId(), base.createdAt(), base.revision());
        assertThrows(IllegalStateException.class, () -> tx(() -> preparation.persistReserved(variant)));
    }
}
