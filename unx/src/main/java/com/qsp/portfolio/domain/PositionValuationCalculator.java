package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Exact quote-only amount math; evidence qualification belongs to the application layer. */
public final class PositionValuationCalculator {
    private PositionValuationCalculator() { }

    public static Amounts value(BigDecimal remainingQuantity, BigDecimal remainingCostBasis,
            BigDecimal provenRealizedPnL, BigDecimal qualifiedPrice, BigDecimal verifiedFee) {
        Objects.requireNonNull(remainingQuantity);
        Objects.requireNonNull(remainingCostBasis);
        Objects.requireNonNull(provenRealizedPnL);
        Objects.requireNonNull(qualifiedPrice);
        Objects.requireNonNull(verifiedFee);
        if (remainingQuantity.signum() <= 0 || remainingCostBasis.signum() <= 0
                || qualifiedPrice.signum() <= 0 || verifiedFee.signum() < 0)
            throw new IllegalArgumentException("unproved position valuation operands");
        BigDecimal gross = remainingQuantity.multiply(qualifiedPrice);
        BigDecimal net = gross.subtract(verifiedFee);
        BigDecimal unrealized = net.subtract(remainingCostBasis);
        return new Amounts(gross, net, unrealized,
                ReturnMathPolicy.rate(unrealized, remainingCostBasis),
                provenRealizedPnL.add(unrealized));
    }

    public record Amounts(BigDecimal gross, BigDecimal net, BigDecimal unrealized,
            BigDecimal unrealizedRate, BigDecimal totalPositionPnL) { }
}
