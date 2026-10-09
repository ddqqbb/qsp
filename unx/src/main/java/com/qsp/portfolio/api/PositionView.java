package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Raw persisted facts. averageEntryPrice is a derived gross BUY price projection,
 * never a cost, capital or PnL authority. Profit valuation is deliberately absent. */
public record PositionView(UUID positionId, UUID portfolioId, String symbol, UUID strategyVersionId,
        UUID entryTradingIntentId, String exitDefinitionReference, String state,
        BigDecimal acquiredQuantity, BigDecimal remainingQuantity, BigDecimal grossBuyQuoteAmount,
        BigDecimal entryFeeQuoteValue, BigDecimal acquisitionCost, BigDecimal remainingCostBasis,
        BigDecimal realizedPnL, BigDecimal averageEntryPrice, BigDecimal highestPrice,
        BigDecimal highestProfitRate, Instant highestProfitRateAt, Instant createdAt,
        Instant openedAt, Instant closedAt, Instant updatedAt, long revision, String preExitState) { }
