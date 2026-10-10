package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.CapitalReservation.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.tables.ExecutionRequest.EXECUTION_REQUEST;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.*;
import com.qsp.portfolio.domain.*;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.application.*;
import com.qsp.trading.domain.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.UUID;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;

/** Real PostgreSQL transactions, row locks and correlated reloads through V013. */
@SpringBootTest(classes = QspApplication.class)
@ActiveProfiles("local")
class FinalAdmissionIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    private static final Instant NOW = T.plusSeconds(5);
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000029");
    @Autowired TradingIntentStore intents;
    @Autowired ExecutionRequestStore requests;
    @Autowired PortfolioStore portfolios;
    @Autowired PortfolioQueries portfolioQueries;
    @Autowired PositionQueries positionQueries;
    @Autowired PositionCommands positionCommands;
    @Autowired PortfolioFillSettlements fillSettlements;
    @Autowired CapitalClaimStore claimStore;
    @Autowired CapitalReservationQueries reservationQueries;
    @Autowired ExecutionRequestPreparation preparation;
    @Autowired FinalAdmissionUseCase productionAdmission;
    @Autowired PlatformTransactionManager manager;
    @Autowired DSLContext dsl;

    private UUID portfolio(String capital) {
        UUID id = UUID.randomUUID();
        portfolios.insert(new PortfolioScope("BACKTEST", "run:" + id), Portfolio.initial(id,
                new AccountingCurrency("USDT"), new BigDecimal(capital), T));
        return id;
    }
    private TradingIntent intent(UUID portfolio, TradingAction action, UUID target, String quote, String quantity) {
        return intents.insertOrExisting(TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(),
                portfolio, VERSION, "BTCUSDT", action, target,
                quote == null ? null : new BigDecimal(quote),
                quantity == null ? null : new BigDecimal(quantity), ExecutionMode.BACKTEST, T));
    }
    private AdmissionCommand command(TradingIntent intent) {
        return new AdmissionCommand(intent.tradingIntentId(), intent.revision(), UUID.randomUUID(),
                intent.action() == TradingAction.OPEN_POSITION ? UUID.randomUUID() : null,
                intent.action() == TradingAction.OPEN_POSITION ? UUID.randomUUID() : null,
                "1m", Duration.ofMinutes(2), Duration.ofMinutes(2));
    }
    private FinalAdmissionUseCase admission(int capacity, AdmissionStageObserver observer) {
        return admission(capacity, observer, new AtomicBoolean(true));
    }
    private FinalAdmissionUseCase admission(int capacity, AdmissionStageObserver observer,
            AtomicBoolean executable) {
        return admission(capacity, observer, executable, new AtomicBoolean(true), true);
    }
    private FinalAdmissionUseCase admission(int capacity, AdmissionStageObserver observer,
            AtomicBoolean executable, AtomicBoolean rulesReady, boolean exitDefinitionReady) {
        return admission(capacity, observer, executable, rulesReady, exitDefinitionReady, () -> NOW);
    }
    private FinalAdmissionUseCase admission(int capacity, AdmissionStageObserver observer,
            AtomicBoolean executable, AtomicBoolean rulesReady, boolean exitDefinitionReady,
            QspClock admissionClock) {
        var eligibility = eligibility(capacity, executable, rulesReady);
        PositionCapacityAuthority controlledCapacity = ignored -> OptionalInt.of(capacity);
        // Explicit test authorities. Production defaults remain unavailable.
        return new FinalAdmissionUseCase(intents, requests, eligibility,
                new CapitalClaimUseCase(claimStore, controlledCapacity), reservationQueries,
                positionCommands, id -> exitDefinitionReady
                        ? Optional.of("frozen-test-version:" + id) : Optional.empty(), preparation,
                admissionClock, manager, observer,
                (intent, interval, marketAge, rulesAge) -> "1m".equals(interval)
                        && marketAge.compareTo(Duration.ofMinutes(2)) <= 0
                        && rulesAge.compareTo(Duration.ofMinutes(2)) <= 0,
                new PostgresAdmissionFailureClassifier());
    }
    private TradeEligibilityService eligibility(int capacity, AtomicBoolean executable) {
        return eligibility(capacity, executable, new AtomicBoolean(true));
    }
    private TradeEligibilityService eligibility(int capacity, AtomicBoolean executable,
            AtomicBoolean rulesReady) {
        PositionCapacityAuthority controlledCapacity = ignored -> OptionalInt.of(capacity);
        MarketStatusQueryService market = (symbol, interval) -> Optional.of(new MarketStatusView(
                symbol, interval, MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                MarketReadiness.READY, T.minusSeconds(60), T.minusSeconds(1), NOW, NOW,
                "NONE", T.minusSeconds(60), false, false, java.util.List.of()));
        ExecutionPermissionProvider permission = (intent, at) ->
                new ExecutionPermissionProvider.PermissionSnapshot(true, executable.get(), true, false, at, "fixture-authority");
        SymbolTradingRulesProvider rules = (symbol, mode, at) -> rulesReady.get() ? Optional.of(
                new SymbolTradingRulesProvider.SymbolTradingRules(symbol, "USDT",
                        new BigDecimal("0.001"), new BigDecimal("100"), new BigDecimal("0.001"),
                        new BigDecimal("10"), new BigDecimal("0.01"), new BigDecimal("30"),
                        at, at, "fixture-rules", "r1")) : Optional.empty();
        return new TradeEligibilityService(intents, market, portfolioQueries,
                positionQueries, controlledCapacity, permission, (intent, at) -> null, rules,
                new CloseSafetyPolicy() {
                    @Override public boolean permitsDegradedMarket(TradingIntent i, MarketStatusView m, Instant at) { return false; }
                    @Override public boolean permitsReconciliationExit(TradingIntent i, Instant at) { return false; }
                });
    }
    private FinalAdmissionUseCase admission(int capacity) { return admission(capacity, stage -> { }); }

    @Test void openCommitsCorrelatedFactsAndReplayKeepsStableIdentity() {
        assertEquals(19, postgresMigrationsExecuted());
        UUID p = portfolio("100");
        var intent = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var command = command(intent);
        var admitted = admission(1).admit(command);
        assertEquals(AdmissionResult.Status.ADMITTED, admitted.status());
        assertEquals(AdmissionResult.Status.ALREADY_ADMITTED, admission(1).admit(command).status());
        assertEquals(AdmissionResult.Status.CONFLICT, admission(1).admit(
                new AdmissionCommand(command.tradingIntentId(), 0, UUID.randomUUID(),
                        command.reservationId(), command.entryPositionId(), "1m",
                        command.maxMarketAge(), command.maxRulesAge())).status());
        assertEquals(TradingIntentState.RESERVED, intents.byId(intent.tradingIntentId()).orElseThrow().state());
        assertEquals(2, intents.byId(intent.tradingIntentId()).orElseThrow().revision());
        assertEquals(admitted.request(), requests.byIntent(intent.tradingIntentId()).orElseThrow());
        assertEquals(ExecutionRequest.clientOrderIdFor(command.executionRequestId()), admitted.request().clientOrderId());
        var reservation = reservationQueries.byTradingIntentId(intent.tradingIntentId()).orElseThrow();
        assertEquals(command.reservationId(), reservation.reservationId());
        assertEquals(command.entryPositionId(), reservation.positionId());
        var position = positionQueries.byPositionId(command.entryPositionId()).orElseThrow();
        assertEquals("PENDING_ENTRY", position.state());
        assertEquals(VERSION, position.strategyVersionId());
        assertEquals("frozen-test-version:" + VERSION, position.exitDefinitionReference());
        assertEquals(0, portfolioQueries.byId(p).orElseThrow().availableCapital().signum());
        assertEquals(0, portfolioQueries.byId(p).orElseThrow().frozenCapital().compareTo(new BigDecimal("100")));
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
        assertEquals(1, dsl.fetchCount(PORTFOLIO_POSITION));
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
    }

    @Test void everyOpenStageFailureRollsBackNestedJooqAndSpringWrites() {
        for (var stage : java.util.List.of(AdmissionStageObserver.Stage.CAPITAL_CLAIMED,
                AdmissionStageObserver.Stage.INTENT_RESERVED, AdmissionStageObserver.Stage.REQUEST_PREPARED)) {
            UUID p = portfolio("100");
            var intent = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
            var command = command(intent);
            var subject = admission(1, reached -> { if (reached == stage) throw new IllegalStateException("injected " + stage); });
            assertThrows(IllegalStateException.class, () -> subject.admit(command));
            assertEquals(TradingIntentState.CREATED, intents.byId(intent.tradingIntentId()).orElseThrow().state());
            assertEquals(0, intents.byId(intent.tradingIntentId()).orElseThrow().revision());
            assertEquals(0, portfolioQueries.byId(p).orElseThrow().frozenCapital().signum());
            assertTrue(reservationQueries.byTradingIntentId(intent.tradingIntentId()).isEmpty());
            assertTrue(positionQueries.byPositionId(command.entryPositionId()).isEmpty());
            assertTrue(requests.byIntent(intent.tradingIntentId()).isEmpty());
        }
    }

    @Test void databaseFailureIsTypedAndStillRollsBackAllClaims() {
        UUID p = portfolio("100");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var command = command(open);
        var subject = admission(1, stage -> {
            if (stage == AdmissionStageObserver.Stage.REQUEST_PREPARED)
                throw new org.springframework.dao.DataAccessResourceFailureException("injected database loss");
        });
        assertEquals(AdmissionResult.Status.INFRASTRUCTURE_FAILURE, subject.admit(command).status());
        assertEquals(TradingIntentState.CREATED, intents.byId(open.tradingIntentId()).orElseThrow().state());
        assertTrue(requests.byIntent(open.tradingIntentId()).isEmpty());
        assertTrue(reservationQueries.byTradingIntentId(open.tradingIntentId()).isEmpty());
        assertTrue(positionQueries.byPositionId(command.entryPositionId()).isEmpty());
        assertEquals(0, portfolioQueries.byId(p).orElseThrow().frozenCapital().signum());
    }

    @Test void nonMicrosecondClockOpenUsesOneExactPersistedAdmissionTimeAndRollsBack() {
        Instant raw = Instant.parse("2026-10-08T12:00:05.123456789Z");
        UUID p = portfolio("300");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var command = command(open);
        AtomicInteger reads = new AtomicInteger();
        QspClock clock = () -> { reads.incrementAndGet(); return raw; };
        var subject = admission(3, stage -> { }, new AtomicBoolean(true),
                new AtomicBoolean(true), true, clock);
        var result = subject.admit(command);
        assertEquals(AdmissionResult.Status.ADMITTED, result.status());
        assertEquals(1, reads.get());
        assertEquals(NOW, result.request().createdAt());
        assertEquals(NOW, requests.byIntent(open.tradingIntentId()).orElseThrow().createdAt());
        assertEquals(NOW, intents.byId(open.tradingIntentId()).orElseThrow().updatedAt());
        assertEquals(T, intents.byId(open.tradingIntentId()).orElseThrow().createdAt());
        assertEquals(NOW, reservationQueries.byTradingIntentId(open.tradingIntentId()).orElseThrow().createdAt());
        assertEquals(NOW, positionQueries.byPositionId(command.entryPositionId()).orElseThrow().createdAt());
        assertTrue(intents.byId(open.tradingIntentId()).orElseThrow().updatedAt().isAfter(T));

        var failed = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var failureCommand = command(failed);
        var failing = admission(3, stage -> {
            if (stage == AdmissionStageObserver.Stage.REQUEST_PREPARED) throw new IllegalStateException("injected");
        }, new AtomicBoolean(true), new AtomicBoolean(true), true, () -> raw);
        assertThrows(IllegalStateException.class, () -> failing.admit(failureCommand));
        assertEquals(TradingIntentState.CREATED, intents.byId(failed.tradingIntentId()).orElseThrow().state());
        assertTrue(requests.byIntent(failed.tradingIntentId()).isEmpty());
        assertTrue(reservationQueries.byTradingIntentId(failed.tradingIntentId()).isEmpty());
        assertTrue(positionQueries.byPositionId(failureCommand.entryPositionId()).isEmpty());
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));

        var regressed = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var regression = admission(3, stage -> { }, new AtomicBoolean(true),
                new AtomicBoolean(true), true, () -> T.minusNanos(1));
        assertEquals(EligibilityReason.INVALID_TRADING_INTENT,
                regression.admit(command(regressed)).reason());
        assertTrue(requests.byIntent(regressed.tradingIntentId()).isEmpty());
    }

    @Test void nonMicrosecondClockClosePersistsSameTimeAndRollsBack() {
        Instant raw = Instant.parse("2026-10-08T12:00:05.123456789Z");
        UUID p = portfolio("300");
        UUID target = openFixture(p);
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, "1.5");
        var command = command(close);
        var subject = admission(3, stage -> { }, new AtomicBoolean(true),
                new AtomicBoolean(true), true, () -> raw);
        assertEquals(AdmissionResult.Status.ADMITTED, subject.admit(command).status());
        assertEquals(NOW, requests.byIntent(close.tradingIntentId()).orElseThrow().createdAt());
        assertEquals(NOW, intents.byId(close.tradingIntentId()).orElseThrow().updatedAt());
        assertEquals(NOW, positionQueries.byPositionId(target).orElseThrow().updatedAt());
        assertEquals("PENDING_EXIT", positionQueries.byPositionId(target).orElseThrow().state());
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION)); // CLOSE did not reserve capital.

        UUID secondTarget = openFixture(p);
        var failingClose = intent(p, TradingAction.CLOSE_POSITION, secondTarget, null, "1.5");
        var failing = admission(3, stage -> {
            if (stage == AdmissionStageObserver.Stage.REQUEST_PREPARED) throw new IllegalStateException("injected");
        }, new AtomicBoolean(true), new AtomicBoolean(true), true, () -> raw);
        assertThrows(IllegalStateException.class, () -> failing.admit(command(failingClose)));
        assertEquals("OPEN", positionQueries.byPositionId(secondTarget).orElseThrow().state());
        assertEquals(TradingIntentState.CREATED,
                intents.byId(failingClose.tradingIntentId()).orElseThrow().state());
        assertTrue(requests.byIntent(failingClose.tradingIntentId()).isEmpty());
    }

    @Test void crossIntentUuidCollisionsAreConflictsWithNoResidualWrites() {
        UUID p = portfolio("500");
        var first = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var original = command(first);
        var subject = admission(10);
        var accepted = subject.admit(original);
        assertEquals(AdmissionResult.Status.ADMITTED, accepted.status());
        var firstReservation = reservationQueries.byTradingIntentId(first.tradingIntentId()).orElseThrow();
        var firstPosition = positionQueries.byPositionId(original.entryPositionId()).orElseThrow();
        var firstRequest = requests.byIntent(first.tradingIntentId()).orElseThrow();

        for (int collision = 0; collision < 3; collision++) {
            var second = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
            var proposed = command(second);
            var duplicate = new AdmissionCommand(second.tradingIntentId(), 0,
                    collision == 0 ? original.executionRequestId() : proposed.executionRequestId(),
                    collision == 1 ? original.reservationId() : proposed.reservationId(),
                    collision == 2 ? original.entryPositionId() : proposed.entryPositionId(),
                    proposed.interval(), proposed.maxMarketAge(), proposed.maxRulesAge());
            assertEquals(AdmissionResult.Status.CONFLICT, subject.admit(duplicate).status(),
                    "collision kind " + collision);
            assertEquals(TradingIntentState.CREATED, intents.byId(second.tradingIntentId()).orElseThrow().state());
            assertEquals(0, intents.byId(second.tradingIntentId()).orElseThrow().revision());
            assertTrue(requests.byIntent(second.tradingIntentId()).isEmpty());
            assertTrue(reservationQueries.byTradingIntentId(second.tradingIntentId()).isEmpty());
            if (collision != 2) assertTrue(positionQueries.byPositionId(duplicate.entryPositionId()).isEmpty());
            assertEquals(firstRequest, requests.byIntent(first.tradingIntentId()).orElseThrow());
            assertEquals(firstRequest.clientOrderId(),
                    ExecutionRequest.clientOrderIdFor(original.executionRequestId()));
            assertEquals(firstReservation,
                    reservationQueries.byTradingIntentId(first.tradingIntentId()).orElseThrow());
            assertEquals(firstPosition, positionQueries.byPositionId(original.entryPositionId()).orElseThrow());
            assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
            assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
            assertEquals(1, dsl.fetchCount(PORTFOLIO_POSITION));
            assertEquals(0, portfolioQueries.byId(p).orElseThrow().frozenCapital()
                    .compareTo(new BigDecimal("100")));
        }
    }

    @Test void hundredSameIntentCallsAndDistinctOpenCompetition() throws Exception {
        UUID p = portfolio("100");
        var intent = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var command = command(intent);
        var subject = admission(1);
        var gate = new CountDownLatch(1);
        var futures = new ArrayList<Future<AdmissionResult>>();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) futures.add(pool.submit(() -> {
                gate.await(); return subject.admit(command);
            }));
            gate.countDown();
            for (var future : futures) assertTrue(java.util.Set.of(AdmissionResult.Status.ADMITTED,
                    AdmissionResult.Status.ALREADY_ADMITTED).contains(future.get().status()));
        }
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
        assertEquals(1, dsl.fetchCount(PORTFOLIO_POSITION));
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
        var loser = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        assertEquals(AdmissionResult.Status.REJECTED, subject.admit(command(loser)).status());
    }

    private UUID openFixture(UUID p) {
        return openFixture(p, "2");
    }
    private UUID openFixture(UUID p, String quantity) {
        var entry = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var claim = new CapitalClaim(UUID.randomUUID(), p, entry.tradingIntentId(), UUID.randomUUID(),
                VERSION, "BTCUSDT", "frozen-test-version:" + VERSION, "USDT", new BigDecimal("100"), T);
        assertEquals(CapitalClaimResult.Status.RESERVED,
                new CapitalClaimUseCase(claimStore, ignored -> OptionalInt.of(3)).claim(claim).status());
        positionCommands.applyEntry(claim.positionId(), UUID.randomUUID(), new PositionEntryFact(
                new BigDecimal(quantity), new BigDecimal("60"), BigDecimal.ZERO,
                new BigDecimal("60"), new BigDecimal("30"), T.plusSeconds(1), T.plusSeconds(1)));
        return claim.positionId();
    }

    @Test void defaultFullCloseAcceptsMissingOriginalRequestedAmounts() {
        for (boolean deepHold : java.util.List.of(false, true)) {
            UUID p = portfolio("200");
            UUID target = openFixture(p, "2.0005");
            if (deepHold) positionCommands.enterDeepHold(target, T.plusSeconds(2));
            var before = positionQueries.byPositionId(target).orElseThrow();
            var capitalBefore = portfolioQueries.byId(p).orElseThrow();
            var close = intent(p, TradingAction.CLOSE_POSITION, target, null, null);
            var command = command(close);
            var admitted = admission(3).admit(command);
            assertEquals(AdmissionResult.Status.ADMITTED, admitted.status());
            var request = new JooqExecutionRequestRepository(dsl).byIntent(close.tradingIntentId()).orElseThrow();
            assertEquals(admitted.request(), request);
            assertNull(request.requestedQuantity());
            assertNull(request.requestedQuoteAmount());
            assertEquals(0, before.remainingQuantity().compareTo(request.resolvedQuantity()));
            assertEquals(0, new BigDecimal("2").compareTo(request.normalizedQuantity()));
            assertTrue(request.normalizedQuantity().compareTo(request.resolvedQuantity()) < 0);
            assertEquals(ExecutionRequestState.PREPARED, request.state());
            assertEquals(target, request.positionId());
            assertEquals(p, request.portfolioId());
            assertEquals(close.tradingIntentId(), request.tradingIntentId());
            assertEquals(ExecutionRequest.clientOrderIdFor(command.executionRequestId()), request.clientOrderId());
            var view = new ExecutionRequestQueries(new JooqExecutionRequestRepository(dsl))
                    .byIntent(p, close.tradingIntentId()).orElseThrow();
            assertEquals(request.resolvedQuantity(), view.resolvedQuantity());
            assertNull(view.requestedQuantity());
            assertNull(view.requestedQuoteAmount());
            var reloaded = intents.byId(close.tradingIntentId()).orElseThrow();
            assertEquals(TradingIntentState.RESERVED, reloaded.state());
            assertEquals(2, reloaded.revision());
            assertNull(reloaded.requestedQuantity());
            assertNull(reloaded.requestedQuoteAmount());
            var order = new ExecutionObservationApplicationService(new JooqOrderRepository(dsl),
                    requests, intents, fillSettlements, positionCommands, manager)
                    .createFromAdmittedRequest(request.executionRequestId(),
                    UUID.randomUUID(), request.createdAt());
            var orderReloaded = new JooqOrderRepository(dsl).byRequest(request.executionRequestId()).orElseThrow();
            assertEquals(order, orderReloaded);
            assertNull(orderReloaded.requestedQuantity());
            assertNull(orderReloaded.requestedQuoteAmount());
            assertEquals(request.resolvedQuantity(), orderReloaded.resolvedQuantity());
            assertEquals(request.normalizedQuantity(), orderReloaded.normalizedQuantity());
            assertEquals(request.clientOrderId(), orderReloaded.clientOrderId());
            assertEquals(OrderStatus.CREATED, orderReloaded.status());
            var position = positionQueries.byPositionId(target).orElseThrow();
            assertEquals("PENDING_EXIT", position.state());
            assertEquals(before.state(), position.preExitState());
            assertEquals(before.remainingQuantity(), position.remainingQuantity());
            assertEquals(before.strategyVersionId(), position.strategyVersionId());
            assertNull(position.closedAt()); // Normalization does not settle dust or create a Fill.
            assertEquals(capitalBefore, portfolioQueries.byId(p).orElseThrow());
            assertEquals(request, admission(3).admit(command).request());
            assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST, EXECUTION_REQUEST.TRADING_INTENT_ID.eq(close.tradingIntentId())));
        }
    }

    @Test void defaultCloseDustIsRejectedWithoutClosingOrMutatingPosition() {
        UUID p = portfolio("200");
        UUID target = openFixture(p, "0.0005");
        var before = positionQueries.byPositionId(target).orElseThrow();
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, null);
        assertEquals(EligibilityReason.POSITION_NOT_SELLABLE, admission(3).admit(command(close)).reason());
        assertEquals(before, positionQueries.byPositionId(target).orElseThrow());
        assertEquals(close, intents.byId(close.tradingIntentId()).orElseThrow());
        assertTrue(requests.byIntent(close.tradingIntentId()).isEmpty());
    }

    @Test void defaultClosePreparationAndDatabaseRejectInventedResolvedQuantity() {
        UUID p = portfolio("200");
        UUID target = openFixture(p);
        var before = positionQueries.byPositionId(target).orElseThrow();
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, null);
        for (boolean directRepository : java.util.List.of(false, true)) {
            Class<? extends RuntimeException> error = directRepository
                    ? org.jooq.exception.DataAccessException.class : IllegalStateException.class;
            assertThrows(error, () -> new org.springframework.transaction.support.TransactionTemplate(manager)
                    .execute(status -> {
                        positionCommands.beginExitVerified(target, new PositionExitExpectation(p,
                                close.symbol(), VERSION, before.revision(), BigDecimal.ONE,
                                close.tradingIntentId()), NOW);
                        var eligible = close.eligible(NOW);
                        assertTrue(intents.saveRevision(eligible, 0));
                        assertTrue(intents.saveRevision(eligible.reserve(NOW), 1));
                        var invented = ExecutionRequest.prepare(UUID.randomUUID(), close.tradingIntentId(),
                                p, target, close.symbol(), close.action(), ExecutionOrderType.MARKET,
                                null, null, new BigDecimal("1.5"), BigDecimal.ONE, null, close.executionMode(), NOW);
                        return directRepository ? requests.insertOrExisting(invented)
                                : preparation.persistReserved(invented);
                    }));
            assertEquals(before, positionQueries.byPositionId(target).orElseThrow());
            assertEquals(close, intents.byId(close.tradingIntentId()).orElseThrow());
            assertTrue(requests.byIntent(close.tradingIntentId()).isEmpty());
        }
    }

    @Test void defaultCloseRequestCollisionRollsBackEntireExit() {
        UUID p = portfolio("300");
        UUID firstTarget = openFixture(p);
        UUID target = openFixture(p);
        var first = command(intent(p, TradingAction.CLOSE_POSITION, firstTarget, null, null));
        var canonical = admission(3).admit(first).request();
        var before = positionQueries.byPositionId(target).orElseThrow();
        var capitalBefore = portfolioQueries.byId(p).orElseThrow();
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, null);
        var duplicate = new AdmissionCommand(close.tradingIntentId(), 0, first.executionRequestId(),
                null, null, first.interval(), first.maxMarketAge(), first.maxRulesAge());
        assertEquals(AdmissionResult.Status.CONFLICT, admission(3).admit(duplicate).status());
        assertEquals(before, positionQueries.byPositionId(target).orElseThrow());
        assertEquals(close, intents.byId(close.tradingIntentId()).orElseThrow());
        assertTrue(requests.byIntent(close.tradingIntentId()).isEmpty());
        assertEquals(canonical, requests.byIntent(first.tradingIntentId()).orElseThrow());
        assertEquals(capitalBefore, portfolioQueries.byId(p).orElseThrow());
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
    }

    @Test void defaultCloseRollsBackAtEveryStageAndSerializesOneHundredRetries() throws Exception {
        UUID p = portfolio("200");
        UUID target = openFixture(p);
        positionCommands.enterDeepHold(target, T.plusSeconds(2));
        var before = positionQueries.byPositionId(target).orElseThrow();
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, null);
        var command = command(close);
        for (var stage : java.util.List.of(AdmissionStageObserver.Stage.EXIT_STARTED,
                AdmissionStageObserver.Stage.INTENT_RESERVED, AdmissionStageObserver.Stage.REQUEST_PREPARED)) {
            assertThrows(IllegalStateException.class, () -> admission(3, reached -> {
                if (reached == stage) throw new IllegalStateException("injected");
            }).admit(command));
            assertEquals(before, positionQueries.byPositionId(target).orElseThrow());
            assertEquals(close, intents.byId(close.tradingIntentId()).orElseThrow());
            assertTrue(requests.byIntent(close.tradingIntentId()).isEmpty());
        }
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var futures = new ArrayList<Future<AdmissionResult>>();
            for (int i = 0; i < 100; i++)
                futures.add(pool.submit(() -> { gate.await(); return admission(3).admit(command); }));
            gate.countDown();
            int successes = 0;
            for (var future : futures) {
                var result = future.get();
                if (result.status() == AdmissionResult.Status.ADMITTED) successes++;
                else assertEquals(AdmissionResult.Status.ALREADY_ADMITTED, result.status());
                assertEquals(command.executionRequestId(), result.request().executionRequestId());
                assertEquals(before.remainingQuantity(), result.request().resolvedQuantity());
            }
            assertEquals(1, successes);
        }
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
        assertEquals("PENDING_EXIT", positionQueries.byPositionId(target).orElseThrow().state());
    }

    @Test void closeCommitsSingleExitWithoutBuyCapitalAndRollsBackAtEveryStage() {
        UUID p = portfolio("200");
        UUID target = openFixture(p);
        var before = portfolioQueries.byId(p).orElseThrow();
        var close = intent(p, TradingAction.CLOSE_POSITION, target, null, "1.5");
        var command = command(close);
        for (var stage : java.util.List.of(AdmissionStageObserver.Stage.EXIT_STARTED,
                AdmissionStageObserver.Stage.INTENT_RESERVED, AdmissionStageObserver.Stage.REQUEST_PREPARED)) {
            var subject = admission(3, reached -> { if (reached == stage) throw new IllegalStateException("injected"); });
            assertThrows(IllegalStateException.class, () -> subject.admit(command));
            assertEquals("OPEN", positionQueries.byPositionId(target).orElseThrow().state());
            assertEquals(TradingIntentState.CREATED, intents.byId(close.tradingIntentId()).orElseThrow().state());
            assertTrue(requests.byIntent(close.tradingIntentId()).isEmpty());
        }
        var admitted = admission(3).admit(command);
        assertEquals(AdmissionResult.Status.ADMITTED, admitted.status());
        assertEquals(AdmissionResult.Status.ALREADY_ADMITTED, admission(3).admit(command).status());
        var position = positionQueries.byPositionId(target).orElseThrow();
        assertEquals(0, new BigDecimal("1.5").compareTo(admitted.request().requestedQuantity()));
        assertEquals(0, new BigDecimal("1.5").compareTo(admitted.request().resolvedQuantity()));
        assertEquals(0, new BigDecimal("1.5").compareTo(admitted.request().normalizedQuantity()));
        assertEquals("PENDING_EXIT", position.state());
        assertEquals("OPEN", position.preExitState());
        assertEquals(target, admitted.request().positionId());
        assertNull(admitted.reservationId());
        assertEquals(0, before.frozenCapital().compareTo(portfolioQueries.byId(p).orElseThrow().frozenCapital()));
        var other = intent(p, TradingAction.CLOSE_POSITION, target, null, "1.5");
        assertEquals(EligibilityReason.POSITION_ALREADY_EXITING,
                admission(3).admit(command(other)).reason());
        assertTrue(requests.byIntent(other.tradingIntentId()).isEmpty());
        var newBuy = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        assertEquals(EligibilityReason.POSITION_LIMIT_REACHED,
                admission(1).admit(command(newBuy)).reason()); // PENDING_EXIT still occupies the slot.
    }

    @Test void distinctOpenIntentsCompeteForLastCapitalAndSlot() throws Exception {
        UUID p = portfolio("100");
        var first = command(intent(p, TradingAction.OPEN_POSITION, null, "100", null));
        var second = command(intent(p, TradingAction.OPEN_POSITION, null, "100", null));
        var subject = admission(1);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<AdmissionResult> a = pool.submit(() -> { gate.await(); return subject.admit(first); });
            Future<AdmissionResult> b = pool.submit(() -> { gate.await(); return subject.admit(second); });
            gate.countDown();
            var outcomes = java.util.List.of(a.get().status(), b.get().status());
            assertEquals(1, outcomes.stream().filter(s -> s == AdmissionResult.Status.ADMITTED).count());
            assertEquals(1, outcomes.stream().filter(s -> s == AdmissionResult.Status.REJECTED).count());
        }
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
        assertEquals(1, dsl.fetchCount(PORTFOLIO_POSITION));
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
        assertEquals(0, portfolioQueries.byId(p).orElseThrow().availableCapital().signum());
    }

    @Test void distinctCloseIntentsCompeteForExactlyOneExit() throws Exception {
        competeForExit("1");
    }

    @Test void distinctDefaultCloseIntentsCompeteForExactlyOneExit() throws Exception {
        competeForExit(null);
    }

    private void competeForExit(String quantity) throws Exception {
        UUID p = portfolio("200");
        UUID target = openFixture(p);
        var first = command(intent(p, TradingAction.CLOSE_POSITION, target, null, quantity));
        var second = command(intent(p, TradingAction.CLOSE_POSITION, target, null, quantity));
        var subject = admission(3);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<AdmissionResult> a = pool.submit(() -> { gate.await(); return subject.admit(first); });
            Future<AdmissionResult> b = pool.submit(() -> { gate.await(); return subject.admit(second); });
            gate.countDown();
            var outcomes = java.util.List.of(a.get(), b.get());
            assertEquals(1, outcomes.stream().filter(s -> s.status() == AdmissionResult.Status.ADMITTED).count());
            assertEquals(1, outcomes.stream().filter(s -> s.status() == AdmissionResult.Status.CONFLICT
                    || s.reason() == EligibilityReason.POSITION_ALREADY_EXITING).count());
        }
        assertEquals("PENDING_EXIT", positionQueries.byPositionId(target).orElseThrow().state());
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
    }

    @Test void staleEligibilityAndTerminalIntentNeverCreateEconomicFacts() {
        UUID p = portfolio("100");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var command = command(open);
        AtomicBoolean executable = new AtomicBoolean(true);
        var subject = admission(1, stage -> { }, executable);
        var prior = eligibility(1, executable).evaluate(open.tradingIntentId(),
                new EligibilityContext(NOW, "1m", Duration.ofMinutes(2), Duration.ofMinutes(2)));
        assertTrue(prior.eligible());
        // The earlier positive snapshot is not a command: permission is consulted anew.
        executable.set(false);
        var rejected = subject.admit(command);
        assertEquals(AdmissionResult.Status.REJECTED, rejected.status());
        assertEquals(EligibilityReason.STRATEGY_NOT_EXECUTABLE, rejected.reason());
        assertEquals(0, dsl.fetchCount(CAPITAL_RESERVATION));
        executable.set(true);
        var eligible = open.eligible(NOW);
        assertTrue(intents.saveRevision(eligible, 0));
        var eligibleCommand = new AdmissionCommand(open.tradingIntentId(), 1, command.executionRequestId(),
                command.reservationId(), command.entryPositionId(), command.interval(),
                command.maxMarketAge(), command.maxRulesAge());
        assertEquals(AdmissionResult.Status.ADMITTED, subject.admit(eligibleCommand).status());
        assertEquals(2, intents.byId(open.tradingIntentId()).orElseThrow().revision());
        var terminal = intent(portfolio("100"), TradingAction.OPEN_POSITION, null, "100", null);
        assertTrue(intents.saveRevision(terminal.reject(EligibilityReason.NO_AVAILABLE_CAPITAL.intentCode(),
                java.util.List.of(EligibilityReason.NO_AVAILABLE_CAPITAL.intentCode()), NOW), 0));
        assertEquals(AdmissionResult.Status.CONFLICT, subject.admit(command(terminal)).status());
        assertTrue(requests.byIntent(terminal.tradingIntentId()).isEmpty());
    }

    @Test void productionDefaultsFailClosedAndLockedExitChecksIdentityQuantity() {
        UUID p = portfolio("200");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        assertEquals(EligibilityReason.INVALID_TRADING_INTENT,
                productionAdmission.admit(command(open)).reason());
        assertEquals(0, dsl.fetchCount(CAPITAL_RESERVATION));
        var withoutExitDefinition = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var unbounded = command(withoutExitDefinition);
        assertEquals(EligibilityReason.INVALID_TRADING_INTENT,
                admission(1).admit(new AdmissionCommand(unbounded.tradingIntentId(), 0,
                        unbounded.executionRequestId(), unbounded.reservationId(),
                        unbounded.entryPositionId(), "1m", Duration.ofDays(1), Duration.ofDays(1))).reason());
        assertEquals(EligibilityReason.STRATEGY_NOT_EXECUTABLE,
                admission(1, stage -> { }, new AtomicBoolean(true),
                        new AtomicBoolean(true), false).admit(command(withoutExitDefinition)).reason());
        assertEquals(0, dsl.fetchCount(CAPITAL_RESERVATION));
        UUID target = openFixture(p);
        var actual = positionQueries.byPositionId(target).orElseThrow();
        for (var expected : java.util.List.of(
                new PositionExitExpectation(UUID.randomUUID(), actual.symbol(), VERSION,
                        actual.revision(), BigDecimal.ONE, UUID.randomUUID()),
                new PositionExitExpectation(p, "ETHUSDT", VERSION,
                        actual.revision(), BigDecimal.ONE, UUID.randomUUID()),
                new PositionExitExpectation(p, actual.symbol(), UUID.randomUUID(),
                        actual.revision(), BigDecimal.ONE, UUID.randomUUID()),
                new PositionExitExpectation(p, actual.symbol(), VERSION,
                        actual.revision() - 1, BigDecimal.ONE, UUID.randomUUID()),
                new PositionExitExpectation(p, actual.symbol(), VERSION,
                        actual.revision(), new BigDecimal("3"), UUID.randomUUID()))) {
            assertThrows(PositionExitMismatchException.class,
                    () -> positionCommands.beginExitVerified(target, expected, NOW));
            assertEquals("OPEN", positionQueries.byPositionId(target).orElseThrow().state());
        }
    }

    @Test void staleRuleSnapshotCannotForceAdmission() {
        UUID p = portfolio("100");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        AtomicBoolean rulesReady = new AtomicBoolean(true);
        var executable = new AtomicBoolean(true);
        assertTrue(eligibility(1, executable, rulesReady).evaluate(open.tradingIntentId(),
                new EligibilityContext(NOW, "1m", Duration.ofMinutes(2), Duration.ofMinutes(2))).eligible());
        rulesReady.set(false);
        var outcome = admission(1, stage -> { }, executable, rulesReady, true).admit(command(open));
        assertEquals(EligibilityReason.EXCHANGE_RULE_NOT_READY, outcome.reason());
        assertEquals(0, dsl.fetchCount(CAPITAL_RESERVATION));
    }

    @Test void nineToTenSlotRaceAndTenToTenDenial() throws Exception {
        UUID p = portfolio("2000");
        var seedClaims = new CapitalClaimUseCase(claimStore, ignored -> OptionalInt.of(10));
        for (int i = 0; i < 9; i++) {
            var seed = intent(p, TradingAction.OPEN_POSITION, null, "1", null);
            var claim = new CapitalClaim(UUID.randomUUID(), p, seed.tradingIntentId(), UUID.randomUUID(),
                    VERSION, "BTCUSDT", "frozen-test-version:" + VERSION, "USDT", BigDecimal.ONE, T);
            assertEquals(CapitalClaimResult.Status.RESERVED, seedClaims.claim(claim).status());
        }
        assertEquals(9, positionQueries.activeCount(p));
        var a = command(intent(p, TradingAction.OPEN_POSITION, null, "100", null));
        var b = command(intent(p, TradingAction.OPEN_POSITION, null, "100", null));
        var subject = admission(10);
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Future<AdmissionResult> first = pool.submit(() -> { gate.await(); return subject.admit(a); });
            Future<AdmissionResult> second = pool.submit(() -> { gate.await(); return subject.admit(b); });
            gate.countDown();
            assertEquals(1, java.util.List.of(first.get(), second.get()).stream()
                    .filter(r -> r.status() == AdmissionResult.Status.ADMITTED).count());
        }
        assertEquals(10, positionQueries.activeCount(p));
        var blocked = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        assertEquals(EligibilityReason.POSITION_LIMIT_REACHED, subject.admit(command(blocked)).reason());
        assertEquals(TradingIntentState.REJECTED, intents.byId(blocked.tradingIntentId()).orElseThrow().state());
        assertEquals(10, dsl.fetchCount(CAPITAL_RESERVATION));
    }

    @Test void concurrentConflictingProposedIdentitiesCannotCreateSecondClaim() throws Exception {
        UUID p = portfolio("100");
        var open = intent(p, TradingAction.OPEN_POSITION, null, "100", null);
        var canonical = command(open);
        var conflicting = command(open);
        var subject = admission(1);
        var gate = new CountDownLatch(1);
        var futures = new ArrayList<Future<AdmissionResult>>();
        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100; i++) {
                var proposal = i % 2 == 0 ? canonical : conflicting;
                futures.add(pool.submit(() -> { gate.await(); return subject.admit(proposal); }));
            }
            gate.countDown();
            int admitted = 0;
            int conflictingCount = 0;
            for (var future : futures) {
                var result = future.get();
                if (result.status() == AdmissionResult.Status.ADMITTED) admitted++;
                if (result.status() == AdmissionResult.Status.CONFLICT) conflictingCount++;
            }
            assertEquals(1, admitted);
            assertEquals(50, conflictingCount);
        }
        assertEquals(1, dsl.fetchCount(CAPITAL_RESERVATION));
        assertEquals(1, dsl.fetchCount(PORTFOLIO_POSITION));
        assertEquals(1, dsl.fetchCount(EXECUTION_REQUEST));
    }
}
