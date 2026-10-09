package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Read-only interpretation of already settled Position and Portfolio amounts. */
public final class PositionPnLCalculator {
    private PositionPnLCalculator() { }

    public record CostBasis(BigDecimal acquisitionCost, BigDecimal remainingCostBasis,
            BigDecimal releasedCostBasisToDate, BigDecimal appliedRealizedPnL) { }

    public static CostBasis interpret(BigDecimal grossBuyQuote, BigDecimal entryFeeQuote,
            BigDecimal acquisitionCost, BigDecimal remainingCostBasis,
            BigDecimal appliedRealizedPnL, BigDecimal remainingQuantity, boolean closed) {
        Objects.requireNonNull(grossBuyQuote);
        Objects.requireNonNull(entryFeeQuote);
        Objects.requireNonNull(acquisitionCost);
        Objects.requireNonNull(remainingCostBasis);
        Objects.requireNonNull(appliedRealizedPnL);
        Objects.requireNonNull(remainingQuantity);
        if (grossBuyQuote.signum() < 0 || entryFeeQuote.signum() < 0
                || acquisitionCost.compareTo(grossBuyQuote.add(entryFeeQuote)) != 0
                || remainingCostBasis.signum() < 0
                || remainingCostBasis.compareTo(acquisitionCost) > 0
                || remainingQuantity.signum() < 0
                || closed && (remainingQuantity.signum() != 0 || remainingCostBasis.signum() != 0)
                || !closed && acquisitionCost.signum() > 0 && remainingQuantity.signum() <= 0)
            throw new IllegalStateException("inconsistent settled Position cost basis");
        // A cumulative difference, not a reconstructed per-Fill allocation.
        BigDecimal released = acquisitionCost.subtract(remainingCostBasis);
        if (released.add(remainingCostBasis).compareTo(acquisitionCost) != 0)
            throw new IllegalStateException("Position cost is not conserved");
        return new CostBasis(acquisitionCost, remainingCostBasis, released, appliedRealizedPnL);
    }

    public static void requireCapitalConservation(BigDecimal initialCapital,
            BigDecimal availableCapital, BigDecimal frozenCapital,
            BigDecimal positionCapital, BigDecimal portfolioRealizedPnL) {
        if (Objects.requireNonNull(availableCapital).add(Objects.requireNonNull(frozenCapital))
                .add(Objects.requireNonNull(positionCapital)).compareTo(
                        Objects.requireNonNull(initialCapital).add(
                                Objects.requireNonNull(portfolioRealizedPnL))) != 0)
            throw new IllegalStateException("Portfolio cost-basis capital is not conserved");
    }

    public static void requireSettlementConsistency(CostBasis cost, BigDecimal appliedNetSellIncome) {
        Objects.requireNonNull(cost);
        if (Objects.requireNonNull(appliedNetSellIncome).subtract(cost.releasedCostBasisToDate())
                .compareTo(cost.appliedRealizedPnL()) != 0)
            throw new IllegalStateException("applied SELL income and Position realized PnL disagree");
    }
}
