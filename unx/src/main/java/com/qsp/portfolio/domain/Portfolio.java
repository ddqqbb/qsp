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

    Portfolio reserveCapital(BigDecimal amount, Instant at) {
        requirePositive(amount);
        requireOperationTime(at);
        if (availableCapital.compareTo(amount) < 0) {
            throw new IllegalArgumentException("insufficient available capital");
        }
        return withBuckets(availableCapital.subtract(amount), frozenCapital.add(amount), positionCapital, at);
    }

    Portfolio consumeReservation(BigDecimal amount, Instant at) {
        requirePositive(amount);
        requireOperationTime(at);
        if (frozenCapital.compareTo(amount) < 0) {
            throw new IllegalArgumentException("insufficient frozen capital");
        }
        return withBuckets(availableCapital, frozenCapital.subtract(amount), positionCapital.add(amount), at);
    }

    Portfolio releaseReservation(BigDecimal amount, Instant at) {
        requirePositive(amount);
        requireOperationTime(at);
        if (frozenCapital.compareTo(amount) < 0) {
            throw new IllegalArgumentException("insufficient frozen capital");
        }
        return withBuckets(availableCapital.add(amount), frozenCapital.subtract(amount), positionCapital, at);
    }

    /** Exact cost-basis settlement for an authoritative SELL Fill. Negative profit is valid. */
    public Portfolio settleExit(BigDecimal releasedCost, BigDecimal netIncome, Instant at) {
        requireNonnegative(releasedCost, "releasedCost");
        Objects.requireNonNull(netIncome, "netIncome");
        requireOperationTime(at);
        if (positionCapital.compareTo(releasedCost) < 0)
            throw new IllegalStateException("position capital is below released cost basis");
        return new Portfolio(portfolioId, accountingCurrency, initialCapital,
                availableCapital.add(netIncome), frozenCapital,
                positionCapital.subtract(releasedCost),
                realizedPnL.add(netIncome.subtract(releasedCost)),
                Math.addExact(revision, 1), createdAt, at);
    }

    private Portfolio withBuckets(BigDecimal available, BigDecimal frozen, BigDecimal position, Instant at) {
        return new Portfolio(portfolioId, accountingCurrency, initialCapital, available, frozen, position,
                realizedPnL, Math.addExact(revision, 1), createdAt, at);
    }

    private void requireOperationTime(Instant at) {
        Objects.requireNonNull(at, "at");
        if (at.isBefore(updatedAt)) {
            throw new IllegalArgumentException("operation time precedes portfolio update");
        }
    }

    static void requirePositive(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }

    static void requireNonnegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must be nonnegative");
        }
    }
}
