package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioTest {
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000011");
    private static final AccountingCurrency CURRENCY = new AccountingCurrency("USDT");
    private static final Instant CREATED = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant AS_OF = Instant.parse("2026-01-02T00:00:00Z");

    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test void initialCapitalIsAnExplicitInputAndNoBucketsAreOccupied() {
        Portfolio portfolio = Portfolio.initial(ID, new AccountingCurrency("EUR"), d("125.50"), CREATED);
        assertEquals(0, portfolio.availableCapital().compareTo(d("125.50")));
        assertEquals(0, portfolio.frozenCapital().signum());
        assertEquals(0, portfolio.positionCapital().signum());
        assertEquals(0, portfolio.realizedPnL().signum());
        assertEquals("EUR", portfolio.accountingCurrency().code());
        assertEquals(CREATED, portfolio.createdAt());
        assertEquals(CREATED, portfolio.updatedAt());
        assertEquals(0, portfolio.revision());
        assertThrows(IllegalArgumentException.class,
                () -> Portfolio.initial(ID, CURRENCY, d("-1"), CREATED));
    }

    @Test void capitalConservesCostBasisWithNegativeRealizedPnLAndDifferentScales() {
        Portfolio portfolio = new Portfolio(ID, CURRENCY, d("100.00"), d("30.0"),
                d("10.00"), d("55"), d("-5.000"), 7, CREATED, AS_OF);
        assertEquals(0, portfolio.costBasisCapital().compareTo(d("95")));
        assertEquals(0, portfolio.initialCapital().add(portfolio.realizedPnL())
                .compareTo(portfolio.costBasisCapital()));
        assertEquals(0, portfolio.capitalUtilization().ratio().orElseThrow()
                .compareTo(d("65").divide(d("95"), java.math.MathContext.DECIMAL128)));
    }

    @Test void invalidCapitalStatesFailRatherThanBeingRepaired() {
        for (int bucket = 0; bucket < 3; bucket++) {
            BigDecimal[] values = {d("100"), d("0"), d("0")};
            values[bucket] = d("-1");
            assertThrows(IllegalArgumentException.class, () -> new Portfolio(ID, CURRENCY,
                    d("100"), values[0], values[1], values[2], d("0"), 1, CREATED, AS_OF));
        }
        assertThrows(IllegalArgumentException.class, () -> new Portfolio(ID, CURRENCY,
                d("100"), d("90"), d("0"), d("0"), d("0"), 1, CREATED, AS_OF));
    }

    @Test void snapshotSeparatesTotalPnLFromEquityAndKeepsUtilizationCostBased() {
        Portfolio portfolio = new Portfolio(ID, CURRENCY, d("100"), d("90"), d("10"),
                d("20"), d("20"), 3, CREATED, AS_OF);
        PortfolioSnapshot rising = portfolio.snapshot(d("15"), 2, AS_OF);
        PortfolioSnapshot falling = portfolio.snapshot(d("-30"), 2, AS_OF);
        assertEquals(0, rising.costBasisCapital().compareTo(d("120")));
        assertEquals(0, rising.totalPnL().compareTo(d("35")));
        assertEquals(0, rising.equity().compareTo(d("135")));
        assertEquals(0, falling.equity().compareTo(d("90")));
        assertEquals(0, falling.totalPnL().compareTo(d("-10")));
        assertEquals(rising.capitalUtilization(), falling.capitalUtilization());
        assertEquals(0, rising.capitalUtilization().ratio().orElseThrow()
                .compareTo(d("30").divide(d("120"))));
        assertEquals(AS_OF, rising.asOf());
        assertEquals(2, rising.activePositionCount());
        assertEquals(3, rising.revision());
    }

    @Test void zeroCostBasisHasNoInventedUtilizationPercentage() {
        PortfolioSnapshot snapshot = Portfolio.initial(ID, CURRENCY, BigDecimal.ZERO, CREATED)
                .snapshot(BigDecimal.ZERO, 0, AS_OF);
        assertEquals(CapitalUtilization.Status.NOT_AVAILABLE, snapshot.capitalUtilization().status());
        assertTrue(snapshot.capitalUtilization().ratio().isEmpty());
        assertEquals(0, snapshot.equity().signum());
    }

    @Test void snapshotRejectsInconsistentDerivedFactsAndIsImmutable() {
        Portfolio portfolio = Portfolio.initial(ID, CURRENCY, d("100"), CREATED);
        PortfolioSnapshot snapshot = portfolio.snapshot(d("5"), 0, AS_OF);
        assertTrue(PortfolioSnapshot.class.isRecord());
        assertThrows(IllegalArgumentException.class, () -> new PortfolioSnapshot(ID, CURRENCY,
                d("100"), BigDecimal.ZERO, BigDecimal.ZERO, d("100"), BigDecimal.ZERO,
                d("5"), d("5"), d("106"), snapshot.capitalUtilization(), 0, AS_OF, 0));
        assertThrows(IllegalArgumentException.class, () -> portfolio.snapshot(d("5"), -1, AS_OF));
        assertEquals(0, snapshot.equity().compareTo(d("105")));
    }
}
