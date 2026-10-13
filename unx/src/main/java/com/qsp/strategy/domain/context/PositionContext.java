package com.qsp.strategy.domain.context;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Read-only runtime fact; financial and lifecycle authority belongs to M4. */
public record PositionContext(UUID positionId, UUID strategyVersionId, String symbol,
        BigDecimal remainingQuantity, BigDecimal acquisitionCost, BigDecimal averageEntryPrice,
        BigDecimal entryFeeQuoteValue, Instant openedAt, BigDecimal highestPrice,
        BigDecimal highestProfitRate, BigDecimal currentNetProfitRate, String state, String exitMode,
        ExitProfitInput exitProfit, TrailingPeakInput trailingPeak) {
    public PositionContext(UUID positionId, UUID strategyVersionId, String symbol,
            BigDecimal remainingQuantity, BigDecimal acquisitionCost, BigDecimal averageEntryPrice,
            BigDecimal entryFeeQuoteValue, Instant openedAt, BigDecimal highestPrice,
            BigDecimal highestProfitRate, BigDecimal currentNetProfitRate, String state, String exitMode,
            ExitProfitInput exitProfit) {
        this(positionId, strategyVersionId, symbol, remainingQuantity, acquisitionCost,
                averageEntryPrice, entryFeeQuoteValue, openedAt, highestPrice, highestProfitRate,
                currentNetProfitRate, state, exitMode, exitProfit, null);
    }
    public PositionContext(UUID positionId, UUID strategyVersionId, String symbol,
            BigDecimal remainingQuantity, BigDecimal acquisitionCost, BigDecimal averageEntryPrice,
            BigDecimal entryFeeQuoteValue, Instant openedAt, BigDecimal highestPrice,
            BigDecimal highestProfitRate, BigDecimal currentNetProfitRate, String state, String exitMode) {
        this(positionId, strategyVersionId, symbol, remainingQuantity, acquisitionCost,
                averageEntryPrice, entryFeeQuoteValue, openedAt, highestPrice, highestProfitRate,
                currentNetProfitRate, state, exitMode,
                ExitProfitInput.unavailable(com.qsp.strategy.domain.decision.ReasonCode.PNL_NOT_READY,
                        java.util.List.of(), java.util.List.of("LEGACY_RATE_UNQUALIFIED")), null);
    }
    public PositionContext {
        Objects.requireNonNull(positionId, "positionId");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(remainingQuantity, "remainingQuantity");
        Objects.requireNonNull(acquisitionCost, "acquisitionCost");
        Objects.requireNonNull(averageEntryPrice, "averageEntryPrice");
        Objects.requireNonNull(entryFeeQuoteValue, "entryFeeQuoteValue");
        Objects.requireNonNull(openedAt, "openedAt");
        // W03 peak and W07 displayed rate may be absent; neither is B01 eligibility authority.
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(exitMode, "exitMode");
        Objects.requireNonNull(exitProfit, "exitProfit");
    }
}
