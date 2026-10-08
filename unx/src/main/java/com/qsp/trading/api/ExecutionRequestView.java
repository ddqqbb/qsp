package com.qsp.trading.api;

import com.qsp.trading.domain.ExecutionMode;
import com.qsp.trading.domain.ExecutionOrderType;
import com.qsp.trading.domain.ExecutionRequestState;
import com.qsp.trading.domain.ExecutionSide;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** SELL resolvedQuantity comes from requestedQuantity, or the admitted Position when it is null. */
public record ExecutionRequestView(UUID executionRequestId, UUID tradingIntentId, UUID portfolioId,
        UUID positionId, String symbol, ExecutionSide side, ExecutionOrderType orderType,
        BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount, BigDecimal resolvedQuantity,
        BigDecimal normalizedQuantity,
        BigDecimal normalizedPrice, ExecutionMode executionMode, ExecutionRequestState state,
        String clientOrderId, Instant createdAt, long revision) { }
