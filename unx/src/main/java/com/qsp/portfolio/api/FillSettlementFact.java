package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Canonical persisted Fill facts passed through Trading; Portfolio owns the economic math. */
public record FillSettlementFact(UUID fillId, UUID orderId, UUID tradingIntentId,
        UUID portfolioId, UUID positionId, UUID strategyVersionId, String symbol,
        String side, BigDecimal grossQuantity, BigDecimal grossQuoteAmount,
        BigDecimal feeAmount, String feeAsset, String baseAsset, String accountingCurrency,
        BigDecimal feeQuoteValue, UUID feeEvidenceId, Instant executedAt, Instant processedAt) { }
