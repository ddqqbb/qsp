package com.qsp.trading.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.qsp.market.api.*;
import com.qsp.portfolio.api.*;
import com.qsp.trading.domain.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TradeEligibilityServiceTest {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00Z");
    private static final UUID PORTFOLIO = UUID.fromString("00000000-0000-0000-0000-000000000101");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000102");
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000103");
    private static final UUID POSITION = UUID.fromString("00000000-0000-0000-0000-000000000104");
    private final EligibilityContext context = new EligibilityContext(T, "1m", Duration.ofMinutes(2), Duration.ofMinutes(5));
    private TradingIntentStore intents;
    private MarketStatusQueryService markets;
    private PortfolioQueries portfolios;
    private PositionQueries positions;
    private PositionCapacityAuthority capacity;
    private ExecutionPermissionProvider permissions;
    private AccountReadinessProvider accounts;
    private SymbolTradingRulesProvider rules;
    private CloseSafetyPolicy closePolicy;
    private TradingIntent intent;

    @BeforeEach void readyPaperOpen() {
        intents = mock(TradingIntentStore.class); markets = mock(MarketStatusQueryService.class);
        portfolios = mock(PortfolioQueries.class); positions = mock(PositionQueries.class);
        capacity = mock(PositionCapacityAuthority.class); permissions = mock(ExecutionPermissionProvider.class);
        accounts = mock(AccountReadinessProvider.class); rules = mock(SymbolTradingRulesProvider.class);
        closePolicy = mock(CloseSafetyPolicy.class);
        intent = TradingIntent.create(ID, UUID.randomUUID(), PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.OPEN_POSITION, null, new BigDecimal("100.00"), null, ExecutionMode.PAPER, T.minusSeconds(10));
        when(intents.byId(ID)).thenAnswer(x -> Optional.of(intent));
        when(permissions.snapshot(any(), eq(T))).thenReturn(new ExecutionPermissionProvider.PermissionSnapshot(
                true, true, true, false, T, "controlled-config"));
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.READY, T)));
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.PAPER, "USDT", "100")));
        when(positions.activeCount(PORTFOLIO)).thenReturn(9L);
        when(capacity.maxActivePositions(PORTFOLIO)).thenReturn(OptionalInt.of(10));
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, T)).thenReturn(Optional.of(rule()));
    }

    private TradeEligibilityService service() { return new TradeEligibilityService(intents, markets, portfolios,
            positions, capacity, permissions, accounts, rules, closePolicy); }
    private MarketStatusView market(MarketReadiness readiness, Instant asOf) {
        return new MarketStatusView("BTCUSDT", "1m", MarketConnectionState.CONNECTED,
                MarketDataQuality.HEALTHY, readiness, T.minusSeconds(60), T.minusSeconds(1),
                asOf, asOf, "NONE", T.minusSeconds(60), false, false, java.util.List.of());
    }
    private PortfolioView portfolio(ExecutionMode mode, String currency, String available) {
        return new PortfolioView(PORTFOLIO, new PortfolioScope(mode.name(), mode == ExecutionMode.PAPER ? "paper" : "live"),
                currency, new BigDecimal("100"), new BigDecimal(available), BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, 2, T.minusSeconds(60), T);
    }
    private SymbolTradingRulesProvider.SymbolTradingRules rule() {
        return new SymbolTradingRulesProvider.SymbolTradingRules("BTCUSDT", "USDT", new BigDecimal("0.001"),
                new BigDecimal("100"), new BigDecimal("0.001"), new BigDecimal("10"),
                new BigDecimal("0.01"), new BigDecimal("30"), T, T, "controlled-rules", "r1");
    }
    private PositionView position(String state, UUID portfolioId, String symbol, UUID version, String remaining) {
        var p = mock(PositionView.class);
        when(p.positionId()).thenReturn(POSITION); when(p.portfolioId()).thenReturn(portfolioId);
        when(p.symbol()).thenReturn(symbol); when(p.strategyVersionId()).thenReturn(version);
        when(p.state()).thenReturn(state); when(p.remainingQuantity()).thenReturn(new BigDecimal(remaining));
        when(p.revision()).thenReturn(5L);
        return p;
    }
    private void close(String state, UUID portfolioId, String symbol, UUID version, String remaining) {
        intent = TradingIntent.create(ID, intent.strategyDecisionId(), PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.CLOSE_POSITION, POSITION, null, null, ExecutionMode.PAPER, T.minusSeconds(10));
        PositionView fact = position(state, portfolioId, symbol, version, remaining);
        when(positions.byPositionId(POSITION)).thenReturn(Optional.of(fact));
    }
    private void reason(EligibilityReason expected) { assertEquals(expected, service().evaluate(ID, context).primaryReasonCode()); }

    @Test void deterministicOpenNormalizationAndNoWrites() {
        var first = service().evaluate(ID, context);
        assertEquals(first, service().evaluate(ID, context));
        assertTrue(first.eligible()); assertEquals(0, first.normalizedExecutionCandidate().quantity()
                .compareTo(new BigDecimal("3.333")));
        assertEquals(0, first.normalizedExecutionCandidate().quoteAmount()
                .compareTo(new BigDecimal("99.990")));
        verify(intents, never()).saveRevision(any(), anyLong());
        verify(markets, times(2)).status("BTCUSDT", "1m");
        verify(positions, times(2)).activeCount(PORTFOLIO);
        verifyNoInteractions(accounts);
    }

    @Test void openRejectsCapitalCapacityAndUnknownSizing() {
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.PAPER, "USDT", "99.99")));
        reason(EligibilityReason.NO_AVAILABLE_CAPITAL);
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.PAPER, "USDT", "100")));
        when(positions.activeCount(PORTFOLIO)).thenReturn(10L);
        reason(EligibilityReason.POSITION_LIMIT_REACHED);
        when(positions.activeCount(PORTFOLIO)).thenReturn(9L);
        when(capacity.maxActivePositions(PORTFOLIO)).thenReturn(OptionalInt.empty());
        reason(EligibilityReason.POSITION_LIMIT_REACHED);
        intent = TradingIntent.create(ID, intent.strategyDecisionId(), PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.OPEN_POSITION, null, null, null, ExecutionMode.PAPER, T.minusSeconds(10));
        reason(EligibilityReason.INSUFFICIENT_ORDER_AMOUNT);
    }

    @Test void marketAndProductionAuthoritiesFailClosed() {
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.DEGRADED, T)));
        reason(EligibilityReason.MARKET_DATA_NOT_READY);
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.READY, T.minusSeconds(200))));
        reason(EligibilityReason.MARKET_DATA_NOT_READY);
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.READY, T)));
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, T)).thenReturn(Optional.empty());
        reason(EligibilityReason.EXCHANGE_RULE_NOT_READY);
        when(permissions.snapshot(any(), eq(T))).thenReturn(null);
        reason(EligibilityReason.STRATEGY_NOT_EXECUTABLE);
    }

    @Test void conflictingMarketWrongPortfolioAndDisabledSymbolNeverPass() {
        var conflict = new MarketStatusView("BTCUSDT", "1m", MarketConnectionState.CONNECTED,
                MarketDataQuality.HEALTHY, MarketReadiness.READY, T.minusSeconds(60), T.minusSeconds(1),
                T, T, "NONE", T.minusSeconds(60), false, true, java.util.List.of("CONFLICT"));
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(conflict));
        reason(EligibilityReason.MARKET_DATA_NOT_READY);
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.READY, T)));
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.LIVE, "USDT", "100")));
        reason(EligibilityReason.INVALID_TRADING_INTENT);
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.PAPER, "EUR", "100")));
        reason(EligibilityReason.INVALID_TRADING_INTENT);
        when(permissions.snapshot(any(), eq(T))).thenReturn(new ExecutionPermissionProvider.PermissionSnapshot(
                true, true, false, false, T, "controlled-config"));
        reason(EligibilityReason.SYMBOL_DISABLED);
    }

    @Test void ruleNormalizationNeverRoundsUpOrInventsPrice() {
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, T)).thenReturn(Optional.of(
                new SymbolTradingRulesProvider.SymbolTradingRules("BTCUSDT", "USDT", new BigDecimal("0.001"),
                        new BigDecimal("100"), new BigDecimal("0.007"), new BigDecimal("10"),
                        new BigDecimal("0.01"), new BigDecimal("30"), T, T, "controlled-rules", "r2")));
        var candidate = service().evaluate(ID, context).normalizedExecutionCandidate();
        assertEquals(0, candidate.quantity().compareTo(new BigDecimal("3.332")));
        assertTrue(candidate.quoteAmount().compareTo(intent.requestedQuoteAmount()) <= 0);
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, T)).thenReturn(Optional.of(
                new SymbolTradingRulesProvider.SymbolTradingRules("BTCUSDT", "USDT", new BigDecimal("0.001"),
                        new BigDecimal("100"), new BigDecimal("0.001"), new BigDecimal("10"),
                        new BigDecimal("0.01"), null, null, T, "controlled-rules", "r3")));
        reason(EligibilityReason.EXCHANGE_RULE_NOT_READY);
    }

    @Test void liveChecksSwitchAccountAndReconciliationWithoutBlockingPaper() {
        intent = TradingIntent.create(ID, intent.strategyDecisionId(), PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.OPEN_POSITION, null, new BigDecimal("100"), null, ExecutionMode.LIVE, T.minusSeconds(10));
        reason(EligibilityReason.LIVE_TRADING_DISABLED);
        when(permissions.snapshot(any(), eq(T))).thenReturn(new ExecutionPermissionProvider.PermissionSnapshot(
                true, true, true, true, T, "live-control"));
        reason(EligibilityReason.ACCOUNT_NOT_READY);
        when(accounts.snapshot(any(), eq(T))).thenReturn(new AccountReadinessProvider.AccountSnapshot(
                true, false, false, T, "account-snapshot"));
        reason(EligibilityReason.RECONCILIATION_IN_PROGRESS);
        when(accounts.snapshot(any(), eq(T))).thenReturn(new AccountReadinessProvider.AccountSnapshot(
                true, true, true, T, "account-snapshot"));
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.LIVE, "USDT", "100")));
        when(rules.rules("BTCUSDT", ExecutionMode.LIVE, T)).thenReturn(Optional.of(rule()));
        assertTrue(service().evaluate(ID, context).eligible());
    }

    @Test void closeValidatesExactOwnershipStateAndQuantity() {
        close("OPEN", PORTFOLIO, "BTCUSDT", VERSION, "1.1059");
        var accepted = service().evaluate(ID, context);
        assertTrue(accepted.eligible());
        assertEquals(0, accepted.normalizedExecutionCandidate().quantity().compareTo(new BigDecimal("1.105")));
        when(positions.byPositionId(POSITION)).thenReturn(Optional.empty()); reason(EligibilityReason.POSITION_NOT_FOUND);
        close("OPEN", UUID.randomUUID(), "BTCUSDT", VERSION, "0.1"); reason(EligibilityReason.POSITION_NOT_FOUND);
        close("OPEN", PORTFOLIO, "ETHUSDT", VERSION, "0.1"); reason(EligibilityReason.SYMBOL_MISMATCH);
        close("OPEN", PORTFOLIO, "BTCUSDT", UUID.randomUUID(), "0.1"); reason(EligibilityReason.STRATEGY_VERSION_MISMATCH);
        close("PENDING_EXIT", PORTFOLIO, "BTCUSDT", VERSION, "0.1"); reason(EligibilityReason.POSITION_ALREADY_EXITING);
        for (String state : java.util.List.of("PENDING_ENTRY", "CLOSED", "CANCELLED", "FAILED")) {
            close(state, PORTFOLIO, "BTCUSDT", VERSION, "0.1"); reason(EligibilityReason.POSITION_NOT_SELLABLE);
        }
        close("DEEP_HOLD", PORTFOLIO, "BTCUSDT", VERSION, "0.0009"); reason(EligibilityReason.POSITION_NOT_SELLABLE);
        close("DEEP_HOLD", PORTFOLIO, "BTCUSDT", VERSION, "1.1");
        assertTrue(service().evaluate(ID, context).eligible()); // originating version need not be current Champion
        intent = TradingIntent.create(ID, intent.strategyDecisionId(), PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.CLOSE_POSITION, POSITION, null, new BigDecimal("1.2"), ExecutionMode.PAPER,
                T.minusSeconds(10));
        reason(EligibilityReason.POSITION_NOT_SELLABLE);
    }

    @Test void controlledDegradedExitRequiresPositionAndRules() {
        close("OPEN", PORTFOLIO, "BTCUSDT", VERSION, "1.1");
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(market(MarketReadiness.DEGRADED, T)));
        reason(EligibilityReason.MARKET_DATA_NOT_READY);
        when(closePolicy.permitsDegradedMarket(any(), any(), eq(T))).thenReturn(true);
        assertTrue(service().evaluate(ID, context).eligible());
        when(rules.rules("BTCUSDT", ExecutionMode.PAPER, T)).thenReturn(Optional.empty());
        reason(EligibilityReason.EXCHANGE_RULE_NOT_READY);
    }

    @Test void degradedCloseRequiresTypedCredibleMarketEvenWhenPolicyAllows() {
        close("OPEN", PORTFOLIO, "BTCUSDT", VERSION, "1.1");
        when(closePolicy.permitsDegradedMarket(any(), any(), eq(T))).thenReturn(true);
        var trusted = market(MarketReadiness.DEGRADED, T);
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(trusted));
        assertTrue(service().evaluate(ID, context).eligible());
        verify(closePolicy).permitsDegradedMarket(any(), eq(trusted), eq(T));

        for (var readiness : java.util.List.of(MarketReadiness.NOT_READY)) {
            var untrusted = marketFact(readiness, MarketDataQuality.HEALTHY,
                    MarketConnectionState.CONNECTED, T, false, false);
            when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(untrusted));
            reason(EligibilityReason.MARKET_DATA_NOT_READY);
        }
        for (var quality : java.util.List.of(MarketDataQuality.INCONSISTENT, MarketDataQuality.UNKNOWN,
                MarketDataQuality.RECOVERING, MarketDataQuality.STALE)) {
            for (var readiness : java.util.List.of(MarketReadiness.DEGRADED, MarketReadiness.READY)) {
                when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(marketFact(readiness,
                        quality, MarketConnectionState.CONNECTED, T, false, false)));
                reason(EligibilityReason.MARKET_DATA_NOT_READY);
            }
        }
        for (var connection : java.util.List.of(MarketConnectionState.DISCONNECTED,
                MarketConnectionState.RECONNECTING, MarketConnectionState.FAILED)) {
            for (var readiness : java.util.List.of(MarketReadiness.DEGRADED, MarketReadiness.READY)) {
                when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(marketFact(readiness,
                        MarketDataQuality.HEALTHY, connection, T, false, false)));
                reason(EligibilityReason.MARKET_DATA_NOT_READY);
            }
        }
        for (boolean gap : new boolean[] {true, false}) {
            when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(marketFact(
                    MarketReadiness.DEGRADED, MarketDataQuality.HEALTHY,
                    MarketConnectionState.CONNECTED, T, gap, !gap)));
            reason(EligibilityReason.MARKET_DATA_NOT_READY);
        }
        when(markets.status("BTCUSDT", "1m")).thenReturn(Optional.of(marketFact(
                MarketReadiness.DEGRADED, MarketDataQuality.HEALTHY,
                MarketConnectionState.CONNECTED, T.minusSeconds(200), false, false)));
        reason(EligibilityReason.MARKET_DATA_NOT_READY);
        verify(closePolicy, times(1)).permitsDegradedMarket(any(), any(), eq(T));
    }

    private MarketStatusView marketFact(MarketReadiness readiness, MarketDataQuality quality,
            MarketConnectionState connection, Instant asOf, boolean gap, boolean conflict) {
        return new MarketStatusView("BTCUSDT", "1m", connection, quality, readiness,
                T.minusSeconds(60), T.minusSeconds(1), asOf, asOf, "NONE",
                T.minusSeconds(60), gap, conflict, java.util.List.of());
    }

    @Test void eligibleIntentCanBeRecheckedAndRejectedButTerminalCannotRestart() {
        var first = service().evaluate(ID, context);
        when(intents.saveRevision(any(), eq(0L))).thenReturn(true);
        var eligible = service().recordOutcome(first, context);
        assertEquals(TradingIntentState.ELIGIBLE, eligible.state());
        intent = eligible;
        var repeated = service().evaluate(ID, context);
        assertEquals(eligible, service().recordOutcome(repeated, context));
        assertEquals(1, intent.revision());
        verify(intents, times(1)).saveRevision(any(), anyLong());
        assertThrows(IllegalStateException.class, () -> service().recordOutcome(first, context));
        when(portfolios.byId(PORTFOLIO)).thenReturn(Optional.of(portfolio(ExecutionMode.PAPER, "USDT", "0")));
        var rejected = service().evaluate(ID, context);
        assertEquals(EligibilityReason.NO_AVAILABLE_CAPITAL, rejected.primaryReasonCode());
        when(intents.saveRevision(any(), eq(1L))).thenReturn(true);
        intent = service().recordOutcome(rejected, context);
        assertEquals(TradingIntentState.REJECTED, intent.state());
        reason(EligibilityReason.INVALID_TRADING_INTENT);
    }
}
