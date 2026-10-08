package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CapitalReservationView(UUID reservationId, UUID portfolioId, UUID tradingIntentId,
        UUID strategyVersionId, UUID positionId, String accountingCurrency,
        BigDecimal requestedAmount, BigDecimal reservedAmount, BigDecimal consumedAmount,
        BigDecimal releasedAmount, String state, Instant createdAt, Instant updatedAt, long revision) { }
