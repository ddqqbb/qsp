package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/** QSP-05F v1.2 §149: amount comparison and the separate derived rate representation. */
public final class ReturnMathPolicy {
    public static final String ID = "QSP-05F-v1.2-RETURN-1";
    private static final MathContext NONTERMINATING = new MathContext(18, RoundingMode.HALF_EVEN);

    private ReturnMathPolicy() { }

    public static BigDecimal rate(BigDecimal profit, BigDecimal trustedCost) {
        Objects.requireNonNull(profit, "profit");
        positive(trustedCost);
        try {
            return profit.divide(trustedCost);
        } catch (ArithmeticException nonterminating) {
            return profit.divide(trustedCost, NONTERMINATING);
        }
    }

    public static boolean reaches(BigDecimal profit, BigDecimal trustedCost,
            BigDecimal threshold) {
        Objects.requireNonNull(profit, "profit");
        Objects.requireNonNull(threshold, "threshold");
        positive(trustedCost);
        return profit.compareTo(trustedCost.multiply(threshold)) >= 0;
    }

    private static void positive(BigDecimal value) {
        if (Objects.requireNonNull(value, "trustedCost").signum() <= 0)
            throw new IllegalArgumentException("trusted cost must be positive");
    }
}
