package com.qsp.portfolio.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ReturnMathPolicyTest {
    private static BigDecimal d(String value) { return new BigDecimal(value); }

    @Test void exactAndNonterminatingRatesRetainApprovedSignificantDigits() {
        String[][] vectors = {
                {"1", "4", "0.25"}, {"1", "8E+20", "1.25E-21"},
                {"1234567890123456789", "1", "1234567890123456789"},
                {"1", "3", "0.333333333333333333"},
                {"-1", "3", "-0.333333333333333333"},
                {"1E-40", "3", "3.33333333333333333E-41"},
                {"1E+40", "3", "3.33333333333333333E+39"},
                {"3.703703670370370355000000000001", "3", "1.23456789012345679"},
                {"3.703703670370370354999999999999", "3", "1.23456789012345678"},
                {"29.999999999999999985000000000004", "3", "10"},
                {"0", "3", "0"}
        };
        for (String[] v : vectors)
            assertEquals(0, d(v[2]).compareTo(ReturnMathPolicy.rate(d(v[0]), d(v[1]))),
                    v[0] + "/" + v[1]);
    }

    @Test void thresholdUsesExactAmountsEvenWhenRatesRenderIdentically() {
        assertTrue(ReturnMathPolicy.reaches(d("1"), d("100"), d("0.01")));
        assertFalse(ReturnMathPolicy.reaches(d("0.9999999999999999995"), d("100"), d("0.01")));
        assertTrue(ReturnMathPolicy.reaches(d("1.0000000000000000005"), d("100"), d("0.01")));
        assertFalse(ReturnMathPolicy.reaches(d("0.0299999999999999999999999999999999999999"),
                d("3"), d("0.01")));
        assertTrue(ReturnMathPolicy.reaches(d("0.0300000000000000000000000000000000000001"),
                d("3"), d("0.01")));
        assertFalse(ReturnMathPolicy.reaches(d("-1"), d("100"), d("0")));
        assertTrue(ReturnMathPolicy.reaches(d("1E-40"), d("3"), d("0")));
        assertThrows(IllegalArgumentException.class, () -> ReturnMathPolicy.rate(d("1"), d("0")));
        assertThrows(IllegalArgumentException.class, () -> ReturnMathPolicy.reaches(d("1"), d("-1"), d("0.01")));
        assertThrows(NullPointerException.class, () -> ReturnMathPolicy.rate(d("1"), null));
    }
}
