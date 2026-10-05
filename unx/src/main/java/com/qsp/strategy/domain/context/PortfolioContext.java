package com.qsp.strategy.domain.context;

import java.math.BigDecimal;
import java.util.Objects;

/** Read-only runtime input; M4 supplies authoritative financial facts. */
public record PortfolioContext(BigDecimal availableCapital, BigDecimal frozenCapital,
        BigDecimal positionCapital, BigDecimal realizedPnL, BigDecimal unrealizedPnL,
        BigDecimal equity, BigDecimal capitalUtilization, int activePositionCount) {
    public PortfolioContext {
        Objects.requireNonNull(availableCapital, "availableCapital");
        Objects.requireNonNull(frozenCapital, "frozenCapital");
        Objects.requireNonNull(positionCapital, "positionCapital");
        Objects.requireNonNull(realizedPnL, "realizedPnL");
        Objects.requireNonNull(unrealizedPnL, "unrealizedPnL");
        Objects.requireNonNull(equity, "equity");
        Objects.requireNonNull(capitalUtilization, "capitalUtilization");
        if (activePositionCount < 0) throw new IllegalArgumentException("activePositionCount must be nonnegative");
    }
}
