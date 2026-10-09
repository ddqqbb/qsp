package com.qsp.portfolio.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FinancialMathPolicyTest {
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test void averageEntryPriceUsesFinalMathContextAndExactGrossCumulatives() {
        assertEquals(0, d("1.666666666666666666666666666666667")
                .compareTo(FinancialMathPolicy.averageEntryPrice(d("5"), d("3"))));
        assertEquals(d("0.5"), FinancialMathPolicy.averageEntryPrice(d("2"), d("4")));
        assertEquals(-7, FinancialMathPolicy.averageEntryPrice(d("5E+40"), d("3")).scale());
        assertEquals(73, FinancialMathPolicy.averageEntryPrice(d("5E-40"), d("3")).scale());
        BigDecimal quote = d("9.9999999999999999999999999999999999")
                .add(d("10").multiply(d("2")));
        BigDecimal carried = FinancialMathPolicy.averageEntryPrice(quote, d("3"));
        assertEquals(0, d("10").compareTo(carried));
        assertEquals(34, carried.precision());
        assertEquals(32, carried.scale());
        assertEquals(0, d("100000").compareTo(
                FinancialMathPolicy.averageEntryPrice(d("2000"), d("0.020"))));
        assertThrows(IllegalArgumentException.class,
                () -> FinancialMathPolicy.averageEntryPrice(d("1"), d("0")));
    }

    @Test void strictPartialCostProtectsBothRoundoffEdgesAndFinalResidue() {
        assertEquals(0, d("0.333333333333333333333333").compareTo(
                FinancialMathPolicy.releasedCostBasis(d("1"), d("3"), d("1"))));
        assertEquals(0, d("0.5").compareTo(
                FinancialMathPolicy.releasedCostBasis(d("2"), d("4"), d("1"))));
        assertEquals(0, d("0.666666666666666666666667").compareTo(
                FinancialMathPolicy.releasedCostBasis(d("0.666666666666666666666667"), d("2"), d("2"))));
        assertThrows(IllegalStateException.class, () ->
                FinancialMathPolicy.releasedCostBasis(d("0.000000000000000000000001"), d("3"), d("1")));
        assertThrows(IllegalStateException.class, () ->
                FinancialMathPolicy.releasedCostBasis(d("0.000000000000000000000001"), d("3"), d("2")));
        assertThrows(IllegalArgumentException.class, () ->
                FinancialMathPolicy.releasedCostBasis(d("1"), d("3"), d("4")));
        assertThrows(IllegalStateException.class, () ->
                FinancialMathPolicy.releasedCostBasis(d("0"), d("3"), d("3")));
    }
}
