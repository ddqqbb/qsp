package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.OrderRecord.ORDER_RECORD;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.internal.JooqCapitalClaimRepository;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.api.Orders;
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
class OrderRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    @Autowired TradingIntentStore intents;
    @Autowired PortfolioStore portfolios;
    @Autowired JooqCapitalClaimRepository claims;
    @Autowired ExecutionRequestPreparation preparation;
    @Autowired ExecutionRequestStore requests;
    @Autowired JooqOrderRepository orders;
    @Autowired Orders queries;
    @Autowired PlatformTransactionManager manager;
    @Autowired DSLContext dsl;

    private record Fixture(ExecutionRequest request, UUID portfolio, UUID position) { }
    private <T> T tx(java.util.function.Supplier<T> action) {
        return new TransactionTemplate(manager).execute(status -> action.get());
    }
    private ExecutionObservationApplicationService service() {
        return new ExecutionObservationApplicationService(orders, requests, intents, manager);
    }
    private Fixture admitted() {
        UUID portfolio = UUID.randomUUID(), position = UUID.randomUUID(), version = UUID.randomUUID();
        portfolios.insert(new PortfolioScope("BACKTEST", "run:" + portfolio),
                Portfolio.initial(portfolio, new AccountingCurrency("USDT"), new BigDecimal("1000"), T));
        var intent = intents.insertOrExisting(TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(),
                portfolio, version, "BTCUSDT", TradingAction.OPEN_POSITION, null,
                new BigDecimal("100"), null, ExecutionMode.BACKTEST, T));
        var claim = new CapitalClaim(UUID.randomUUID(), portfolio, intent.tradingIntentId(),
                position, version, "BTCUSDT", "frozen-test-version", "USDT", new BigDecimal("100"), T);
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
        return new Fixture(request, portfolio, position);
    }
    private OrderObservation obs(OrderStatus status, String qty, String quote, int seconds,
            OrderObservation.Provenance origin, ReconciliationReason reason) {
        return new OrderObservation(status, null, new BigDecimal(qty), new BigDecimal(quote),
                T.plusSeconds(seconds), origin, reason);
    }

    @Test void oneRequestOneOrderAcrossConcurrencyAndRestart() throws Exception {
        assertEquals(14, postgresMigrationsExecuted());
        var f = admitted();
        UUID id = UUID.randomUUID();
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(12)) {
            var futures = new ArrayList<java.util.concurrent.Future<Order>>();
            for (int i = 0; i < 120; i++) futures.add(pool.submit(() -> {
                gate.await();
                return service().createFromAdmittedRequest(f.request().executionRequestId(), id, T);
            }));
            gate.countDown();
            var identities = new HashSet<UUID>();
            for (var future : futures) identities.add(future.get().orderId());
            assertEquals(java.util.Set.of(id), identities);
        }
        assertEquals(1, dsl.fetchCount(ORDER_RECORD));
        assertThrows(OrderConflictException.class, () -> service().createFromAdmittedRequest(
                f.request().executionRequestId(), UUID.randomUUID(), T));
        assertEquals(id, new JooqOrderRepository(dsl).byRequest(f.request().executionRequestId()).orElseThrow().orderId());
        assertEquals(f.request().clientOrderId(), queries.byId(f.portfolio(), id).orElseThrow().clientOrderId());
        assertTrue(queries.byId(UUID.randomUUID(), id).isEmpty());
        assertTrue(queries.byRequest(UUID.randomUUID(), f.request().executionRequestId()).isEmpty());
        assertTrue(queries.byClientOrderId(UUID.randomUUID(), f.request().clientOrderId()).isEmpty());
    }

    @Test void unknownRoundTripRevisionCasAndOuterRollback() {
        var f = admitted();
        UUID id = UUID.randomUUID();
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            service().createFromAdmittedRequest(f.request().executionRequestId(), id, T);
            throw new IllegalStateException("later stage failed");
        }));
        assertTrue(orders.byRequest(f.request().executionRequestId()).isEmpty());
        var created = service().createFromAdmittedRequest(f.request().executionRequestId(), id, T);
        assertEquals(OrderStatus.CREATED, created.status());
        var submitting = service().observe(id, 0, obs(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            service().observe(id, 1, obs(OrderStatus.UNKNOWN, "0", "0", 2,
                    OrderObservation.Provenance.EXTERNAL_STATUS,
                    ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN));
            throw new IllegalStateException("later stage failed");
        }));
        assertEquals(submitting, orders.byId(id).orElseThrow());
        var unknown = service().observe(id, 1, obs(OrderStatus.UNKNOWN, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN));
        assertEquals(ReconciliationStatus.PENDING, unknown.reconciliationStatus());
        assertEquals(ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN, unknown.reconciliationReason());
        assertEquals(unknown, new JooqOrderRepository(dsl).byId(id).orElseThrow());
        assertEquals(created.clientOrderId(), unknown.clientOrderId());
        assertEquals(unknown, service().createFromAdmittedRequest(f.request().executionRequestId(), id, T));
        assertThrows(OrderConflictException.class, () -> service().observe(id, 1, obs(
                OrderStatus.SUBMITTED, "0", "0", 3,
                OrderObservation.Provenance.RECONCILIATION_QUERY, ReconciliationReason.NONE)));
        var submitted = service().observe(id, 2, obs(OrderStatus.SUBMITTED, "0", "0", 3,
                OrderObservation.Provenance.RECONCILIATION_QUERY, ReconciliationReason.NONE));
        var filled = service().observe(id, 3, obs(OrderStatus.FILLED, "2", "100", 4,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        assertEquals(ReconciliationStatus.PENDING, filled.reconciliationStatus());
        assertEquals(ReconciliationReason.EXTERNAL_EXECUTION_UNVERIFIED, filled.reconciliationReason());
        assertEquals(submitted.orderId(), filled.orderId());
        assertEquals(f.request().clientOrderId(), filled.clientOrderId());
        assertEquals(1, dsl.fetchCount(ORDER_RECORD));
        var reservedIntent = intents.byId(f.request().tradingIntentId()).orElseThrow();
        assertTrue(intents.saveRevision(reservedIntent.submit(T.plusSeconds(5)), reservedIntent.revision()));
        assertEquals(filled, service().createFromAdmittedRequest(f.request().executionRequestId(), id,
                T.plusSeconds(6)));
    }

    @Test void databaseGuardRejectsInventedSnapshotAndImmutableMutation() {
        var f = admitted();
        var created = service().createFromAdmittedRequest(f.request().executionRequestId(), UUID.randomUUID(), T);
        var wrong = dsl.selectFrom(ORDER_RECORD).where(ORDER_RECORD.ID.eq(created.orderId())).fetchOne();
        wrong.setId(UUID.randomUUID());
        wrong.setPortfolioId(UUID.randomUUID());
        assertThrows(RuntimeException.class, () -> dsl.insertInto(ORDER_RECORD).set(wrong).execute());
        assertThrows(RuntimeException.class, () -> dsl.update(ORDER_RECORD)
                .set(ORDER_RECORD.CLIENT_ORDER_ID, "qsp-invalid")
                .set(ORDER_RECORD.REVISION, 1L)
                .where(ORDER_RECORD.ID.eq(created.orderId())).execute());
        assertThrows(RuntimeException.class, () -> dsl.update(ORDER_RECORD)
                .set(ORDER_RECORD.EXECUTED_QUANTITY, new BigDecimal("3"))
                .set(ORDER_RECORD.REVISION, 1L)
                .where(ORDER_RECORD.ID.eq(created.orderId())).execute());
        assertThrows(RuntimeException.class, () -> dsl.update(ORDER_RECORD)
                .set(ORDER_RECORD.STATUS, "FILLED")
                .set(ORDER_RECORD.EXECUTED_QUANTITY, new BigDecimal("2"))
                .set(ORDER_RECORD.REVISION, 1L)
                .where(ORDER_RECORD.ID.eq(created.orderId())).execute());
        assertEquals(created, orders.byId(created.orderId()).orElseThrow());
    }

    @Test void concurrentStatusCasHasOneWinnerAndMismatchNeverMeansMatched() throws Exception {
        var f = admitted();
        var created = service().createFromAdmittedRequest(f.request().executionRequestId(), UUID.randomUUID(), T);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(12)) {
            var futures = new ArrayList<java.util.concurrent.Future<Boolean>>();
            for (int i = 0; i < 120; i++) {
                final int attempt = i;
                futures.add(pool.submit(() -> {
                    gate.await();
                    try {
                        service().observe(created.orderId(), 0, obs(OrderStatus.SUBMITTING,
                                "0", "0", 1 + attempt,
                                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                                ReconciliationReason.NONE));
                        return true;
                    } catch (OrderConflictException conflict) { return false; }
                }));
            }
            gate.countDown();
            int wins = 0;
            for (var future : futures) if (future.get()) wins++;
            assertEquals(1, wins);
        }
        var stored = orders.byId(created.orderId()).orElseThrow();
        assertEquals(1, stored.revision());
        assertEquals(OrderStatus.SUBMITTING, stored.status());
        int nextSecond = (int) java.time.Duration.between(T, stored.updatedAt()).getSeconds() + 1;
        var submitted = service().observe(created.orderId(), 1, obs(OrderStatus.SUBMITTED,
                "0", "0", nextSecond, OrderObservation.Provenance.EXTERNAL_ACK,
                ReconciliationReason.NONE));
        var filled = service().observe(created.orderId(), 2, obs(OrderStatus.FILLED,
                "2", "100", nextSecond + 1, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE));
        assertEquals(ReconciliationStatus.PENDING, filled.reconciliationStatus());
        var mismatch = service().observeIncompleteLocalCoverage(created.orderId(), 3,
                BigDecimal.ONE, new BigDecimal("50"), T.plusSeconds(nextSecond + 2));
        assertEquals(ReconciliationStatus.MISMATCH, mismatch.reconciliationStatus());
        assertEquals(ReconciliationReason.LOCAL_FILL_INCOMPLETE, mismatch.reconciliationReason());
        assertEquals(mismatch, orders.byId(created.orderId()).orElseThrow());
        assertThrows(IllegalStateException.class, () -> service().observeIncompleteLocalCoverage(
                created.orderId(), 4, new BigDecimal("2"), new BigDecimal("100"),
                T.plusSeconds(nextSecond + 3)));
        assertEquals(submitted.clientOrderId(), mismatch.clientOrderId());
    }
}
