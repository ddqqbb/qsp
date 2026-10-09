package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Objects;

/** The two separately approved division boundaries for W06-B02. */
public final class FinancialMathPolicy {
    private static final MathContext AVERAGE_CONTEXT = new MathContext(34, RoundingMode.HALF_EVEN);

    private FinancialMathPolicy() { }

    /** A display price only; never use its rounded value to reconstruct economic totals. */
    public static BigDecimal averageEntryPrice(BigDecimal grossQuote, BigDecimal grossBase) {
        positive(grossQuote);
        positive(grossBase);
        return divide(grossQuote, grossBase, () -> grossQuote.divide(grossBase, AVERAGE_CONTEXT));
    }

    /** Full exit takes the real residue; strict partial exit keeps positive cost on both sides. */
    public static BigDecimal releasedCostBasis(BigDecimal remainingCost,
            BigDecimal remainingQuantity, BigDecimal soldQuantity) {
        Objects.requireNonNull(remainingCost);
        positive(remainingQuantity);
        positive(soldQuantity);
        if (remainingCost.signum() < 0 || soldQuantity.compareTo(remainingQuantity) > 0)
            throw new IllegalArgumentException("invalid exit cost or quantity");
        if (remainingCost.signum() == 0)
            throw new IllegalStateException("zero-cost exit requires separate authority");
        if (soldQuantity.compareTo(remainingQuantity) == 0) return remainingCost;
        BigDecimal product = remainingCost.multiply(soldQuantity);
        BigDecimal released = divide(product, remainingQuantity,
                () -> product.divide(remainingQuantity, 24, RoundingMode.HALF_EVEN));
        if (released.signum() <= 0 || released.compareTo(remainingCost) >= 0
                || remainingCost.subtract(released).signum() <= 0
                || remainingQuantity.subtract(soldQuantity).signum() <= 0)
            throw new IllegalStateException("partial exit would exhaust or lose cost basis");
        return released;
    }

    private static BigDecimal divide(BigDecimal numerator, BigDecimal denominator,
            java.util.function.Supplier<BigDecimal> infiniteQuotient) {
        try {
            return numerator.divide(denominator);
        } catch (ArithmeticException nonTerminating) {
            return infiniteQuotient.get();
        }
    }

    private static void positive(BigDecimal value) {
        if (Objects.requireNonNull(value).signum() <= 0)
            throw new IllegalArgumentException("financial operand must be positive");
    }
}
