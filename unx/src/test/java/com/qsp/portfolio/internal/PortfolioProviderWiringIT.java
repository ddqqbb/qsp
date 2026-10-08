package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.api.PositionCommands;
import com.qsp.portfolio.api.PositionSeed;
import com.qsp.portfolio.api.CapitalClaim;
import com.qsp.portfolio.api.CapitalClaimResult;
import com.qsp.portfolio.api.CapitalClaims;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.strategy.application.StrategyPortfolioContextProvider;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.internal.orchestration.PersistedStrategyPortfolioContextProvider;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(classes = QspApplication.class)
@ActiveProfiles("local")
class PortfolioProviderWiringIT extends PostgreSqlIntegrationTestSupport {
    @Autowired PortfolioStore store;
    @Autowired PortfolioQueries queries;
    @Autowired StrategyPortfolioContextProvider provider;
    @Autowired JooqPositionRepository positions;
    @Autowired JooqCapitalClaimRepository capitalClaims;
    @Autowired CapitalClaims productionClaims;
    @Autowired PlatformTransactionManager transactionManager;

    @Test void productionAdapterReadsPersistedScopeAndFailsClosedWithoutEligibleSnapshot() {
        assertInstanceOf(PersistedStrategyPortfolioContextProvider.class, provider);
        var time = Instant.parse("2026-10-07T10:00:00Z");
        var id = UUID.randomUUID();
        var version = UUID.randomUUID();
        var portfolio = Portfolio.initial(id, new AccountingCurrency("USDT"),
                new BigDecimal("100.00"), time.minusSeconds(10));
        assertTrue(provider.load(version, "BTCUSDT", time, ExecutionMode.LIVE, "live").isEmpty());
        store.insert(new PortfolioScope("LIVE", "live"), portfolio);
        assertEquals(id, queries.byScope(new PortfolioScope("LIVE", "live")).orElseThrow().portfolioId());
        assertTrue(provider.load(version, "BTCUSDT", time, ExecutionMode.LIVE, "live").isEmpty());
        store.insertSnapshot(UUID.randomUUID(), portfolio.snapshot(new BigDecimal("2.5"), 0, time),
                time.plusSeconds(2));
        var context = provider.load(version, "BTCUSDT", time, ExecutionMode.LIVE, "live").orElseThrow();
        assertEquals(0, context.portfolio().unrealizedPnL().compareTo(new BigDecimal("2.5")));
        assertEquals(0, context.portfolio().equity().compareTo(new BigDecimal("102.5")));
        assertTrue(context.positions().isEmpty());
        assertTrue(provider.load(version, "BTCUSDT", time.plusSeconds(1), ExecutionMode.LIVE, "live").isEmpty());
        positions.createPending(new PositionSeed(UUID.randomUUID(), id, "BTCUSDT", version,
                UUID.randomUUID(), "origin-exit-v1", time.minusSeconds(1)));
        assertTrue(provider.load(version, "BTCUSDT", time, ExecutionMode.LIVE, "live").isEmpty());
    }

    @Test void portfolioClaimJoinsSpringOuterTransactionAndDefaultCapacityFailsClosed() {
        var id = UUID.randomUUID();
        var intent = UUID.randomUUID();
        var time = Instant.parse("2026-10-08T01:00:00Z");
        store.insert(new PortfolioScope("BACKTEST", "run:spring-outer"),
                Portfolio.initial(id, new AccountingCurrency("USDT"), new BigDecimal("10"), time));
        var c = new CapitalClaim(UUID.randomUUID(), id, intent, UUID.randomUUID(), UUID.randomUUID(),
                "BTCUSDT", "exit-v1", "USDT", BigDecimal.ONE, time.plusSeconds(1));
        assertEquals(CapitalClaimResult.Status.UNAVAILABLE,
                productionClaims.claim(c).status());
        var controlled = new CapitalClaimUseCase(capitalClaims,
                ignored -> java.util.OptionalInt.of(2));
        assertThrows(IllegalStateException.class, () -> new TransactionTemplate(transactionManager)
                .execute(status -> {
                    assertEquals(CapitalClaimResult.Status.RESERVED, controlled.claim(c).status());
                    throw new IllegalStateException("later Trading write failed");
                }));
        assertTrue(capitalClaims.byTradingIntentId(intent).isEmpty());
        assertTrue(positions.byPositionId(c.positionId()).isEmpty());
        assertEquals(0, store.load(id).orElseThrow().frozenCapital().signum());
        assertEquals(CapitalClaimResult.Status.RESERVED, controlled.claim(c).status());
    }
}
