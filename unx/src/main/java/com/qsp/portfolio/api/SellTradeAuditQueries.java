package com.qsp.portfolio.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.Instant;

/** Read-only, scoped per-Fill TradeRecord coverage; unrelated W06/B01 readiness is independent. */
public interface SellTradeAuditQueries {
    Coverage coverage(UUID portfolioId, String executionMode, String runScope,
            UUID afterFillId, int limit);
    Optional<TradeRecordView> byFill(UUID portfolioId, String executionMode,
            String runScope, UUID fillId);

    record Entry(UUID fillId, String status, String reason) { }
    record Coverage(long totalAppliedSell, long proven, long unprovenLegacy,
            List<Entry> entries, UUID nextAfterFillId, boolean completeHistoryReady) { }
    record PositionTransition(long beforeRevision, long afterRevision,
            BigDecimal beforeQuantity, BigDecimal afterQuantity,
            BigDecimal beforeCost, BigDecimal afterCost,
            BigDecimal beforeRealized, BigDecimal afterRealized) { }
    record PortfolioTransition(long beforeRevision, long afterRevision,
            BigDecimal beforeAvailable, BigDecimal afterAvailable,
            BigDecimal beforePositionCapital, BigDecimal afterPositionCapital,
            BigDecimal beforeRealized, BigDecimal afterRealized) { }
    record TradeRecordView(UUID fillId, UUID orderId, UUID tradingIntentId,
            UUID portfolioId, UUID positionId, UUID strategyVersionId,
            String executionMode, String runScope, BigDecimal grossQuantity,
            BigDecimal grossSellQuote, String feeAsset, BigDecimal feeAmount,
            BigDecimal feeQuoteValue, UUID feeEvidenceId, BigDecimal netSellIncome,
            BigDecimal releasedCostBasis, BigDecimal realizedPnL,
            BigDecimal entryCostBasis, BigDecimal realizedProfitRate,
            String returnPolicyId, Instant openedAt, Instant exitExecutedAt,
            long holdingDurationMicros, Instant appliedAt, Instant recordedAt,
            PositionTransition position, PortfolioTransition portfolio) { }
}
