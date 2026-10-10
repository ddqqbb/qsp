package com.qsp.portfolio.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PositionValuationCalculatorTest {
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test void exactPositiveNegativeZeroAndRealizedAreKeptDistinct() {
        var positive = PositionValuationCalculator.value(d("2"), d("80.125"), d("4.25"),
                d("50"), d("0.125"));
        assertEquals(d("100"), positive.gross());
        assertEquals(d("99.875"), positive.net());
        assertEquals(d("19.750"), positive.unrealized());
        assertEquals(d("24.000"), positive.totalPositionPnL());
        var loss = PositionValuationCalculator.value(d("1"), d("80.125"), d("-2"),
                d("70"), d("0.10015625"));
        assertEquals(d("-10.22515625"), loss.unrealized());
        assertEquals(d("-12.22515625"), loss.totalPositionPnL());
        var flat = PositionValuationCalculator.value(d("1"), d("80.125"), BigDecimal.ZERO,
                d("80.125"), BigDecimal.ZERO);
        assertEquals(0, flat.unrealized().signum());
    }

    @Test void exactTerminatingAndNonterminatingReturnPolicyAndInvalidDenominator() {
        assertEquals(d("0.25"), ReturnMathPolicy.rate(d("1"), d("4")));
        assertEquals(d("0.333333333333333333"), ReturnMathPolicy.rate(BigDecimal.ONE, d("3")));
        assertEquals(d("-0.333333333333333333"), ReturnMathPolicy.rate(d("-1"), d("3")));
        assertThrows(IllegalArgumentException.class, () -> ReturnMathPolicy.rate(BigDecimal.ONE, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> ReturnMathPolicy.rate(BigDecimal.ONE, d("-1")));
        assertThrows(IllegalArgumentException.class, () -> PositionValuationCalculator.value(
                BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ZERO));
        assertEquals(d("99999999999999999999.000000000000000001"),
                PositionValuationCalculator.value(d("100000000000000000000"), BigDecimal.ONE,
                        BigDecimal.ZERO, BigDecimal.ONE, d("0.999999999999999999")).net());
    }
}
