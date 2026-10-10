package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.TradingIntent.TRADING_INTENT;
import static com.qsp.infrastructure.jooq.generated.Tables.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.Tables.PORTFOLIO_POSITION;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.api.*;
import com.qsp.trading.application.*;
import com.qsp.trading.application.TradingIntentUseCase;
import com.qsp.trading.domain.*;
import com.qsp.market.api.*;
import com.qsp.portfolio.api.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.time.Duration;

class TradingIntentRepositoryIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    private static final UUID PORTFOLIO = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000102");
    private DSLContext dsl() { return DSL.using(postgresDataSource(), SQLDialect.POSTGRES); }
    private JooqTradingIntentRepository repo() { return new JooqTradingIntentRepository(dsl()); }
    private TradingIntentUseCase useCase() { return new TradingIntentUseCase(repo()); }
    private TradingIntentCreate buy(UUID id, UUID decision, UUID portfolio, UUID version, String amount) {
        return new TradingIntentCreate(id, decision, portfolio, version, "BTCUSDT", DecisionKind.BUY,
                null, amount == null ? null : new BigDecimal(amount), null, ExecutionMode.PAPER, T);
    }
    private long count() { return dsl().fetchCount(TRADING_INTENT); }

    @Test void positiveOutcomeRepeatsWithoutRevisionWriteThenChangedFactsReject() {
        var created = useCase().create(buy(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION, "100"))
                .orElseThrow();
        var context = new EligibilityContext(T.plusSeconds(1), "1m", Duration.ofMinutes(2), Duration.ofMinutes(5));
        var markets = mock(MarketStatusQueryService.class);
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(new MarketStatusView(
                "BTCUSDT", "1m", MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                MarketReadiness.READY, T.minusSeconds(60), T.minusSeconds(1), T, T)));
        var portfolio = mock(PortfolioView.class);
        when(portfolio.scope()).thenReturn(new PortfolioScope("PAPER", "paper"));
        when(portfolio.accountingCurrency()).thenReturn("USDT");
        when(portfolio.availableCapital()).thenReturn(new BigDecimal("100"));
        when(portfolio.revision()).thenReturn(2L);
        var portfolios = mock(PortfolioQueries.class);
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio));
        var positions = mock(PositionQueries.class);
        when(positions.activeCount(PORTFOLIO)).thenReturn(0L);
        var capacity = mock(PositionCapacityAuthority.class);
        when(capacity.maxActivePositions(PORTFOLIO)).thenReturn(OptionalInt.of(1));
        var permissions = mock(ExecutionPermissionProvider.class);
        when(permissions.snapshot(any(), eq(context.checkedAt()))).thenReturn(
                new ExecutionPermissionProvider.PermissionSnapshot(true, true, true, false,
                        context.checkedAt(), "controlled-test"));
        var rules = mock(SymbolTradingRulesProvider.class);
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, context.checkedAt())).thenReturn(Optional.of(
                new SymbolTradingRulesProvider.SymbolTradingRules("BTCUSDT", "USDT",
                        new BigDecimal("0.001"), new BigDecimal("100"), new BigDecimal("0.001"),
                        new BigDecimal("10"), new BigDecimal("0.01"), new BigDecimal("30"),
                        T, T, "controlled-test", "r1")));
        var eligibility = new TradeEligibilityService(repo(), markets, portfolios, positions, capacity,
                permissions, mock(AccountReadinessProvider.class), rules, mock(CloseSafetyPolicy.class));

        var initial = eligibility.evaluate(created.tradingIntentId(), context);
        assertTrue(initial.eligible());
        assertEquals(TradingIntentState.CREATED, repo().byId(created.tradingIntentId()).orElseThrow().state());
        var first = eligibility.recordOutcome(initial, context);
        assertEquals(TradingIntentState.ELIGIBLE, first.state());
        assertEquals(1, first.revision());
        assertEquals(first, repo().byId(created.tradingIntentId()).orElseThrow());
        assertThrows(IllegalStateException.class, () -> eligibility.recordOutcome(initial, context));

        var repeated = eligibility.evaluate(created.tradingIntentId(), context);
        assertTrue(repeated.eligible());
        assertEquals(first, eligibility.recordOutcome(repeated, context));
        assertEquals(first, new JooqTradingIntentRepository(dsl()).byId(created.tradingIntentId()).orElseThrow());
        assertEquals(1, dsl().select(TRADING_INTENT.REVISION).from(TRADING_INTENT)
                .where(TRADING_INTENT.ID.eq(created.tradingIntentId())).fetchOne(TRADING_INTENT.REVISION));

        when(portfolio.availableCapital()).thenReturn(BigDecimal.ZERO);
        var denied = eligibility.evaluate(created.tradingIntentId(), context);
        assertEquals(EligibilityReason.NO_AVAILABLE_CAPITAL, denied.primaryReasonCode());
        var rejected = eligibility.recordOutcome(denied, context);
        assertEquals(TradingIntentState.REJECTED, rejected.state());
        assertEquals(2, rejected.revision());
        assertEquals(rejected, new JooqTradingIntentRepository(dsl()).byId(created.tradingIntentId()).orElseThrow());
        assertThrows(IllegalStateException.class, () -> eligibility.recordOutcome(repeated, context));
        assertThrows(IllegalStateException.class, () -> eligibility.recordOutcome(denied, context));
        assertEquals(EligibilityReason.INVALID_TRADING_INTENT,
                eligibility.evaluate(created.tradingIntentId(), context).primaryReasonCode());
        assertEquals(0, dsl().fetchCount(CAPITAL_RESERVATION));
        assertEquals(0, dsl().fetchCount(PORTFOLIO_POSITION));
    }

    @Test void eligibilityReadOnlyThenExplicitRejectedCasSurvivesReload() {
        var created = useCase().create(buy(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION, "100"))
                .orElseThrow();
        var repository = repo();
        var eligibility = new TradeEligibilityService(repository,
                mock(com.qsp.market.api.MarketStatusQueryService.class),
                mock(com.qsp.portfolio.api.PortfolioQueries.class),
                mock(com.qsp.portfolio.api.PositionQueries.class),
                mock(com.qsp.portfolio.api.PositionCapacityAuthority.class),
                mock(ExecutionPermissionProvider.class), mock(AccountReadinessProvider.class),
                mock(SymbolTradingRulesProvider.class), mock(CloseSafetyPolicy.class));
        var context = new EligibilityContext(T.plusSeconds(1), "1m", Duration.ofMinutes(2), Duration.ofMinutes(5));
        var outcome = eligibility.evaluate(created.tradingIntentId(), context);
        assertEquals(EligibilityReason.STRATEGY_NOT_EXECUTABLE, outcome.primaryReasonCode());
        assertEquals(1, count());
        assertEquals(0, dsl().fetchCount(CAPITAL_RESERVATION));
        assertEquals(0, dsl().fetchCount(PORTFOLIO_POSITION));
        assertNotNull(dsl().fetchValue("select to_regclass('public.execution_request')"));
        assertEquals(TradingIntentState.CREATED, repo().byId(created.tradingIntentId()).orElseThrow().state());
        var forged = new TradeEligibilityResult(outcome.tradingIntentId(), outcome.intentRevision(), false,
                EligibilityReason.SYMBOL_DISABLED, List.of(EligibilityReason.SYMBOL_DISABLED), outcome.checkedAt(),
                outcome.evidence(), null);
        assertThrows(IllegalStateException.class, () -> eligibility.recordOutcome(forged, context));
        var rejected = eligibility.recordOutcome(outcome, context);
        assertEquals(TradingIntentState.REJECTED, rejected.state());
        assertEquals(rejected, repo().byId(created.tradingIntentId()).orElseThrow());
        assertEquals("STRATEGY_NOT_EXECUTABLE", rejected.primaryReasonCode().value());
        assertEquals(1, count());
        assertEquals(EligibilityReason.INVALID_TRADING_INTENT,
                eligibility.evaluate(created.tradingIntentId(), context).primaryReasonCode());
        assertThrows(IllegalStateException.class, () -> eligibility.recordOutcome(outcome, context));
    }

    @Test void nonTradingDecisionsCreateNoIntent() {
        for (var kind : List.of(DecisionKind.HOLD, DecisionKind.SKIP, DecisionKind.NO_ACTION))
            assertTrue(useCase().create(new TradingIntentCreate(UUID.randomUUID(), UUID.randomUUID(),
                    PORTFOLIO, VERSION, "BTCUSDT", kind, null, null, null, ExecutionMode.SHADOW, T)).isEmpty());
        assertEquals(0, count());
    }

    @Test void migrationRoundTripRejectedFactsAndRevisionCas() {
        assertEquals(20, postgresMigrationsExecuted());
        UUID decision = UUID.randomUUID();
        var request = buy(UUID.randomUUID(), decision, PORTFOLIO, VERSION, "1.000000000000000000001");
        var created = useCase().create(request).orElseThrow();
        assertEquals(created, useCase().byId(created.tradingIntentId()).orElseThrow());
        assertEquals(created, useCase().byDecision(decision).orElseThrow());
        assertEquals(0, created.requestedQuoteAmount().compareTo(new BigDecimal("1.000000000000000000001")));
        assertNull(created.requestedQuantity());
        assertEquals(TradingIntentState.CREATED, created.state());
        var prior = repo().byId(created.tradingIntentId()).orElseThrow();
        var rejected = prior.reject(new IntentReasonCode("NO_AVAILABLE_CAPITAL"),
                List.of(new IntentReasonCode("NO_AVAILABLE_CAPITAL"), new IntentReasonCode("POSITION_LIMIT_REACHED")), T.plusSeconds(1));
        assertTrue(repo().saveRevision(rejected, 0));
        assertFalse(repo().saveRevision(rejected, 0));
        var reloaded = new JooqTradingIntentRepository(dsl()).byId(created.tradingIntentId()).orElseThrow();
        assertEquals(rejected, reloaded);
        assertEquals(TradingIntentState.REJECTED, useCase().create(buy(UUID.randomUUID(), decision,
                PORTFOLIO, VERSION, "1.000000000000000000001")).orElseThrow().state());
        assertThrows(IllegalStateException.class, () -> reloaded.eligible(T.plusSeconds(2)));
        assertEquals(1, count());
    }

    @Test void hundredDuplicateCreationsReturnOneCanonicalIdAndConflictFailsClosed() throws Exception {
        UUID decision = UUID.randomUUID();
        var requests = new ArrayList<TradingIntentCreate>();
        for (int i = 0; i < 100; i++) requests.add(buy(UUID.randomUUID(), decision, PORTFOLIO, VERSION, "1.0"));
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(12)) {
            var futures = new ArrayList<java.util.concurrent.Future<UUID>>();
            for (var request : requests) futures.add(pool.submit(() -> {
                gate.await();
                return useCase().create(request).orElseThrow().tradingIntentId();
            }));
            gate.countDown();
            var ids = new java.util.HashSet<UUID>();
            for (var future : futures) ids.add(future.get());
            assertEquals(1, ids.size());
            assertEquals(1, count());
            assertEquals(ids.iterator().next(), useCase().create(buy(UUID.randomUUID(), decision,
                    PORTFOLIO, VERSION, "1.000")).orElseThrow().tradingIntentId());
        }
        assertThrows(IllegalStateException.class, () -> useCase().create(buy(UUID.randomUUID(), decision,
                UUID.randomUUID(), VERSION, "1")));
        assertThrows(IllegalStateException.class, () -> useCase().create(buy(UUID.randomUUID(), decision,
                PORTFOLIO, UUID.randomUUID(), "1")));
        assertThrows(IllegalStateException.class, () -> useCase().create(buy(UUID.randomUUID(), decision,
                PORTFOLIO, VERSION, "2")));
        var sell = new TradingIntentCreate(UUID.randomUUID(), decision, PORTFOLIO, VERSION,
                "BTCUSDT", DecisionKind.SELL, UUID.randomUUID(), null, new BigDecimal("1"), ExecutionMode.PAPER, T);
        assertThrows(IllegalStateException.class, () -> useCase().create(sell));
        assertThrows(IllegalStateException.class, () -> useCase().create(new TradingIntentCreate(
                UUID.randomUUID(), decision, PORTFOLIO, VERSION, "ETHUSDT", DecisionKind.BUY,
                null, BigDecimal.ONE, null, ExecutionMode.PAPER, T)));
        assertThrows(IllegalStateException.class, () -> useCase().create(new TradingIntentCreate(
                UUID.randomUUID(), decision, PORTFOLIO, VERSION, "BTCUSDT", DecisionKind.BUY,
                null, BigDecimal.ONE, null, ExecutionMode.LIVE, T)));
        assertThrows(IllegalStateException.class, () -> useCase().create(new TradingIntentCreate(
                UUID.randomUUID(), decision, PORTFOLIO, VERSION, "BTCUSDT", DecisionKind.BUY,
                null, BigDecimal.ONE, BigDecimal.ONE, ExecutionMode.PAPER, T)));
        assertEquals(1, count());
    }

    @Test void distinctDecisionsRemainIndependentAndDatabaseGuardsOrigin() throws Exception {
        UUID firstDecision = UUID.randomUUID();
        UUID secondDecision = UUID.randomUUID();
        UUID otherPortfolio = UUID.randomUUID();
        var first = buy(UUID.randomUUID(), firstDecision, PORTFOLIO, VERSION, null);
        var second = buy(UUID.randomUUID(), secondDecision, otherPortfolio, UUID.randomUUID(), null);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> useCase().create(first).orElseThrow());
            var b = pool.submit(() -> useCase().create(second).orElseThrow());
            assertNotEquals(a.get().tradingIntentId(), b.get().tradingIntentId());
        }
        assertEquals(2, count());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().update(TRADING_INTENT)
                .set(TRADING_INTENT.PORTFOLIO_ID, otherPortfolio)
                .set(TRADING_INTENT.REVISION, 1L)
                .where(TRADING_INTENT.ID.eq(first.tradingIntentId())).execute());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().update(TRADING_INTENT)
                .set(TRADING_INTENT.STATE, "ELIGIBLE")
                .set(TRADING_INTENT.REVISION, 2L)
                .where(TRADING_INTENT.ID.eq(first.tradingIntentId())).execute());
        assertEquals(PORTFOLIO, useCase().byDecision(firstDecision).orElseThrow().portfolioId());
    }

    @Test void positionAndPortfolioIdentityAndContextBoundKeyset() {
        UUID position = UUID.randomUUID();
        UUID otherPosition = UUID.randomUUID();
        UUID otherPortfolio = UUID.randomUUID();
        var a = new TradingIntentCreate(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION,
                "BTCUSDT", DecisionKind.SELL, position, null, new BigDecimal("0.1"), ExecutionMode.PAPER, T);
        var b = new TradingIntentCreate(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION,
                "BTCUSDT", DecisionKind.SELL, position, null, new BigDecimal("0.2"), ExecutionMode.PAPER, T);
        useCase().create(a); useCase().create(b);
        assertThrows(IllegalStateException.class, () -> useCase().create(new TradingIntentCreate(
                UUID.randomUUID(), a.strategyDecisionId(), PORTFOLIO, VERSION, "BTCUSDT",
                DecisionKind.SELL, otherPosition, null, new BigDecimal("0.1"), ExecutionMode.PAPER, T)));
        useCase().create(new TradingIntentCreate(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION,
                "BTCUSDT", DecisionKind.SELL, otherPosition, null, BigDecimal.ONE, ExecutionMode.PAPER, T));
        useCase().create(buy(UUID.randomUUID(), UUID.randomUUID(), otherPortfolio, VERSION, null));
        var first = useCase().byTargetPosition(PORTFOLIO, position, 1, null);
        assertEquals(1, first.items().size()); assertNotNull(first.nextCursor());
        useCase().create(new TradingIntentCreate(UUID.randomUUID(), UUID.randomUUID(), PORTFOLIO, VERSION,
                "BTCUSDT", DecisionKind.SELL, position, null, BigDecimal.ONE, ExecutionMode.PAPER, T.plusSeconds(1)));
        var second = useCase().byTargetPosition(PORTFOLIO, position, 1, first.nextCursor());
        assertEquals(1, second.items().size()); assertNull(second.nextCursor());
        assertNotEquals(first.items().getFirst().tradingIntentId(), second.items().getFirst().tradingIntentId());
        assertThrows(InvalidCursorException.class, () -> useCase().byTargetPosition(otherPortfolio,
                position, 1, first.nextCursor()));
        assertThrows(InvalidCursorException.class, () -> useCase().byTargetPosition(PORTFOLIO,
                otherPosition, 1, first.nextCursor()));
        var q = new TradingIntentQuery(PORTFOLIO, VERSION, "BTCUSDT", TradingAction.CLOSE_POSITION,
                null, ExecutionMode.PAPER, 2, null);
        var page = useCase().list(q);
        assertEquals(2, page.items().size());
        assertNotNull(page.nextCursor());
        assertThrows(InvalidCursorException.class, () -> useCase().list(new TradingIntentQuery(PORTFOLIO,
                VERSION, "ETHUSDT", TradingAction.CLOSE_POSITION, null, ExecutionMode.PAPER, 2, page.nextCursor())));
    }
}
