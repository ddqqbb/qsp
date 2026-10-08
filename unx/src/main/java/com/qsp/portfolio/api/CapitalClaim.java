package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Stable caller-assigned Portfolio-stage identity and frozen Position origin. */
public record CapitalClaim(UUID reservationId, UUID portfolioId, UUID tradingIntentId,
        UUID positionId, UUID strategyVersionId, String symbol, String exitDefinitionReference,
        String accountingCurrency, BigDecimal amount, Instant at) { }
