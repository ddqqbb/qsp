package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Immutable persisted valuation and its distinct processing timestamp. */
public record PortfolioSnapshotView(UUID snapshotId, UUID portfolioId, String accountingCurrency,
        BigDecimal availableCapital, BigDecimal frozenCapital, BigDecimal positionCapital,
        BigDecimal costBasisCapital, BigDecimal realizedPnL, BigDecimal unrealizedPnL,
        BigDecimal totalPnL, BigDecimal equity, Optional<BigDecimal> capitalUtilization,
        int activePositionCount, Instant asOf, long revision, Instant createdAt) { }
