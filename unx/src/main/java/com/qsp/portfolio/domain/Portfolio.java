package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** QSP strategy capital, independent of exchange account balances. */
public record Portfolio(
        UUID portfolioId,
        AccountingCurrency accountingCurrency,
        BigDecimal initialCapital,
        BigDecimal availableCapital,
        BigDecimal frozenCapital,
        BigDecimal positionCapital,
        BigDecimal realizedPnL,
        long revision,
        Instant createdAt,
        Instant updatedAt) {

    public Portfolio {
        Objects.requireNonNull(portfolioId, "portfolioId");
        Objects.requireNonNull(accountingCurrency, "accountingCurrency");
        requireNonnegative(initialCapital, "initialCapital");
        requireNonnegative(availableCapital, "availableCapital");
        requireNonnegative(frozenCapital, "frozenCapital");
        requireNonnegative(positionCapital, "positionCapital");
        Objects.requireNonNull(realizedPnL, "realizedPnL");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (revision < 0 || updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("invalid portfolio revision or timestamps");
        }
        BigDecimal buckets = availableCapital.add(frozenCapital).add(positionCapital);
        if (buckets.compareTo(initialCapital.add(realizedPnL)) != 0) {
            throw new IllegalArgumentException("capital buckets do not reconcile to initial capital plus realized PnL");
        }
    }

    public static Portfolio initial(UUID portfolioId, AccountingCurrency accountingCurrency,
                                    BigDecimal initialCapital, Instant createdAt) {
        return new Portfolio(portfolioId, accountingCurrency, initialCapital, initialCapital,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, 0, createdAt, createdAt);
    }

    public BigDecimal costBasisCapital() {
        return availableCapital.add(frozenCapital).add(positionCapital);
    }

    public CapitalUtilization capitalUtilization() {
        return CapitalUtilization.of(frozenCapital.add(positionCapital), costBasisCapital());
    }

    public PortfolioSnapshot snapshot(BigDecimal unrealizedPnL, int activePositionCount, Instant asOf) {
        return PortfolioSnapshot.from(this, unrealizedPnL, activePositionCount, asOf);
    }

    static void requireNonnegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must be nonnegative");
        }
    }
}
