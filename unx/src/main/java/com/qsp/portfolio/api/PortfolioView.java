package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Authoritative persisted capital buckets; exchange balances are separate facts. */
public record PortfolioView(UUID portfolioId, PortfolioScope scope, String accountingCurrency,
        BigDecimal initialCapital, BigDecimal availableCapital, BigDecimal frozenCapital,
        BigDecimal positionCapital, BigDecimal realizedPnL, long revision,
        Instant createdAt, Instant updatedAt) { }
