package com.qsp.strategy.domain.context;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Read-only runtime fact; financial and lifecycle authority belongs to M4. */
public record PositionContext(UUID positionId, UUID strategyVersionId, String symbol,
        BigDecimal remainingQuantity, BigDecimal acquisitionCost, BigDecimal averageEntryPrice,
        BigDecimal entryFeeQuoteValue, Instant openedAt, BigDecimal highestPrice,
        BigDecimal highestProfitRate, BigDecimal currentNetProfitRate, String state, String exitMode) {
    public PositionContext {
        Objects.requireNonNull(positionId, "positionId");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(remainingQuantity, "remainingQuantity");
        Objects.requireNonNull(acquisitionCost, "acquisitionCost");
        Objects.requireNonNull(averageEntryPrice, "averageEntryPrice");
        Objects.requireNonNull(entryFeeQuoteValue, "entryFeeQuoteValue");
        Objects.requireNonNull(openedAt, "openedAt");
        Objects.requireNonNull(highestPrice, "highestPrice");
        Objects.requireNonNull(highestProfitRate, "highestProfitRate");
        Objects.requireNonNull(currentNetProfitRate, "currentNetProfitRate");
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(exitMode, "exitMode");
    }
}
