package com.qsp.trading.api;

import com.qsp.trading.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Side-effect-free durable Order snapshot, always selected within Portfolio scope. */
public record OrderView(UUID orderId, UUID executionRequestId, UUID tradingIntentId,
        UUID portfolioId, UUID positionId, UUID strategyVersionId, String symbol,
        ExecutionSide side, ExecutionOrderType orderType, ExecutionMode executionMode,
        String clientOrderId, BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount,
        BigDecimal resolvedQuantity, BigDecimal normalizedQuantity, BigDecimal normalizedPrice,
        String exchangeOrderId, OrderStatus status, ReconciliationStatus reconciliationStatus,
        ReconciliationReason reconciliationReason, BigDecimal executedQuantity,
        BigDecimal cumulativeQuoteAmount, Instant createdAt, Instant submittingAt,
        Instant submittedAt, Instant completedAt, Instant lastExchangeUpdateAt,
        Instant updatedAt, long revision) { }
