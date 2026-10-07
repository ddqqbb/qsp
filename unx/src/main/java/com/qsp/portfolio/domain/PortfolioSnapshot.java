package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable calculation from a Portfolio and explicitly supplied frozen facts. */
public record PortfolioSnapshot(
        UUID portfolioId,
        AccountingCurrency accountingCurrency,
        BigDecimal availableCapital,
        BigDecimal frozenCapital,
        BigDecimal positionCapital,
        BigDecimal costBasisCapital,
        BigDecimal realizedPnL,
        BigDecimal unrealizedPnL,
        BigDecimal totalPnL,
        BigDecimal equity,
        CapitalUtilization capitalUtilization,
        int activePositionCount,
        Instant asOf,
        long revision) {

    public PortfolioSnapshot {
        Objects.requireNonNull(portfolioId, "portfolioId");
        Objects.requireNonNull(accountingCurrency, "accountingCurrency");
        Portfolio.requireNonnegative(availableCapital, "availableCapital");
        Portfolio.requireNonnegative(frozenCapital, "frozenCapital");
        Portfolio.requireNonnegative(positionCapital, "positionCapital");
        Objects.requireNonNull(costBasisCapital, "costBasisCapital");
        Objects.requireNonNull(realizedPnL, "realizedPnL");
        Objects.requireNonNull(unrealizedPnL, "unrealizedPnL");
        Objects.requireNonNull(totalPnL, "totalPnL");
        Objects.requireNonNull(equity, "equity");
        Objects.requireNonNull(capitalUtilization, "capitalUtilization");
        Objects.requireNonNull(asOf, "asOf");
        if (activePositionCount < 0 || revision < 0) {
            throw new IllegalArgumentException("negative position count or revision");
        }
        BigDecimal buckets = availableCapital.add(frozenCapital).add(positionCapital);
        if (costBasisCapital.compareTo(buckets) != 0
                || totalPnL.compareTo(realizedPnL.add(unrealizedPnL)) != 0
                || equity.compareTo(costBasisCapital.add(unrealizedPnL)) != 0
                || !sameUtilization(capitalUtilization,
                        CapitalUtilization.of(frozenCapital.add(positionCapital), buckets))) {
            throw new IllegalArgumentException("inconsistent portfolio snapshot financial identity");
        }
    }

    private static boolean sameUtilization(CapitalUtilization left, CapitalUtilization right) {
        return left.status() == right.status()
                && (left.ratio().isEmpty() || left.ratio().orElseThrow()
                        .compareTo(right.ratio().orElseThrow()) == 0);
    }

    public static PortfolioSnapshot from(Portfolio portfolio, BigDecimal unrealizedPnL,
                                         int activePositionCount, Instant asOf) {
        Objects.requireNonNull(portfolio, "portfolio");
        Objects.requireNonNull(unrealizedPnL, "unrealizedPnL");
        BigDecimal costBasis = portfolio.costBasisCapital();
        return new PortfolioSnapshot(portfolio.portfolioId(), portfolio.accountingCurrency(),
                portfolio.availableCapital(), portfolio.frozenCapital(), portfolio.positionCapital(),
                costBasis, portfolio.realizedPnL(), unrealizedPnL,
                portfolio.realizedPnL().add(unrealizedPnL), costBasis.add(unrealizedPnL),
                portfolio.capitalUtilization(), activePositionCount, asOf, portfolio.revision());
    }
}
