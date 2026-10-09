package com.qsp.portfolio.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PositionPnLCalculatorTest {
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test void readsAppliedProfitAndLossWithoutReallocatingCost() {
        var partial = PositionPnLCalculator.interpret(d("50"), d("0.1"), d("50.1"),
                d("30.06"), d("3.94"), d("0.6"), false);
        assertEquals(0, d("20.04").compareTo(partial.releasedCostBasisToDate()));
        assertEquals(0, d("3.94").compareTo(partial.appliedRealizedPnL()));
        assertDoesNotThrow(() -> PositionPnLCalculator.requireSettlementConsistency(partial,
                d("23.98")));
        var closed = PositionPnLCalculator.interpret(d("50"), d("0.1"), d("50.1"),
                d("0"), d("-2.12"), d("0"), true);
        assertEquals(0, d("50.1").compareTo(closed.releasedCostBasisToDate()));
        assertEquals(0, d("-2.12").compareTo(closed.appliedRealizedPnL()));
        assertDoesNotThrow(() -> PositionPnLCalculator.requireSettlementConsistency(closed,
                d("47.98")));
    }

    @Test void rejectsInconsistentCostOrCapitalWithoutInventingAnAdjustment() {
        assertThrows(IllegalStateException.class, () -> PositionPnLCalculator.interpret(
                d("50"), d("0.1"), d("50.2"), d("30"), d("0"), d("1"), false));
        assertThrows(IllegalStateException.class, () -> PositionPnLCalculator.interpret(
                d("50"), d("0"), d("50"), d("0"), d("0"), d("0.1"), true));
        assertDoesNotThrow(() -> PositionPnLCalculator.requireCapitalConservation(
                d("1000"), d("950"), d("0"), d("53.94"), d("3.94")));
        assertThrows(IllegalStateException.class, () -> PositionPnLCalculator.requireCapitalConservation(
                d("1000"), d("950"), d("0"), d("53.93"), d("3.94")));
        var partial = PositionPnLCalculator.interpret(d("50"), d("0"), d("50"),
                d("30"), d("4"), d("0.6"), false);
        assertThrows(IllegalStateException.class,
                () -> PositionPnLCalculator.requireSettlementConsistency(partial, d("23")));
    }
}
