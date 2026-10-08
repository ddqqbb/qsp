package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable execution preparation. Requested amounts retain the original Intent values.
 * For SELL, resolvedQuantity is the pre-normalization input: requestedQuantity when present,
 * otherwise the locked Position.remainingQuantity. For BUY it is null (quote-based sizing).
 * All identifiers and time are supplied by final Admission.
 */
public record ExecutionRequest(UUID executionRequestId, UUID tradingIntentId, UUID portfolioId,
        UUID positionId, String symbol, ExecutionSide side, ExecutionOrderType orderType,
        BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount, BigDecimal resolvedQuantity,
        BigDecimal normalizedQuantity,
        BigDecimal normalizedPrice, ExecutionMode executionMode, ExecutionRequestState state,
        String clientOrderId, Instant createdAt, long revision) {

    public ExecutionRequest {
        Objects.requireNonNull(executionRequestId); Objects.requireNonNull(tradingIntentId);
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(positionId);
        Objects.requireNonNull(symbol); Objects.requireNonNull(side); Objects.requireNonNull(orderType);
        Objects.requireNonNull(normalizedQuantity); Objects.requireNonNull(executionMode);
        Objects.requireNonNull(state); Objects.requireNonNull(clientOrderId); Objects.requireNonNull(createdAt);
        if (symbol.isBlank() || !symbol.equals(symbol.strip()) || symbol.length() > 64)
            throw new IllegalArgumentException("invalid execution symbol");
        if (side == ExecutionSide.BUY && requestedQuantity == null && requestedQuoteAmount == null)
            throw new IllegalArgumentException("missing requested economic fact");
        if (side == ExecutionSide.SELL && (resolvedQuantity == null || resolvedQuantity.signum() <= 0
                || normalizedQuantity.compareTo(resolvedQuantity) > 0
                || requestedQuantity != null && requestedQuantity.compareTo(resolvedQuantity) != 0)
                || side == ExecutionSide.BUY && resolvedQuantity != null)
            throw new IllegalArgumentException("invalid resolved execution quantity");
        if (requestedQuantity != null && requestedQuantity.signum() <= 0
                || requestedQuoteAmount != null && requestedQuoteAmount.signum() <= 0
                || normalizedQuantity.signum() <= 0
                || normalizedPrice != null && normalizedPrice.signum() <= 0)
            throw new IllegalArgumentException("execution amounts must be positive");
        if (orderType == ExecutionOrderType.LIMIT && normalizedPrice == null)
            throw new IllegalArgumentException("LIMIT requires normalized price");
        if (state != ExecutionRequestState.PREPARED || revision != 0)
            throw new IllegalArgumentException("B01 supports only initial preparation");
        if (createdAt.getNano() % 1_000 != 0)
            throw new IllegalArgumentException("createdAt exceeds PostgreSQL microsecond precision");
        if (!clientOrderId.equals(clientOrderIdFor(executionRequestId)))
            throw new IllegalArgumentException("clientOrderId does not match stable request identity");
    }

    /** 36 ASCII characters; UUID hex preserves all 128 identity bits. */
    public static String clientOrderIdFor(UUID id) {
        Objects.requireNonNull(id);
        return "qsp-" + id.toString().replace("-", "");
    }

    public static ExecutionRequest prepare(UUID requestId, UUID intentId, UUID portfolioId,
            UUID positionId, String symbol, TradingAction action, ExecutionOrderType type,
            BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount, BigDecimal normalizedQuantity,
            BigDecimal normalizedPrice, ExecutionMode mode, Instant at) {
        return prepare(requestId, intentId, portfolioId, positionId, symbol, action, type,
                requestedQuantity, requestedQuoteAmount,
                action == TradingAction.CLOSE_POSITION ? requestedQuantity : null,
                normalizedQuantity, normalizedPrice, mode, at);
    }

    public static ExecutionRequest prepare(UUID requestId, UUID intentId, UUID portfolioId,
            UUID positionId, String symbol, TradingAction action, ExecutionOrderType type,
            BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount, BigDecimal resolvedQuantity,
            BigDecimal normalizedQuantity, BigDecimal normalizedPrice, ExecutionMode mode, Instant at) {
        Objects.requireNonNull(action);
        return new ExecutionRequest(requestId, intentId, portfolioId, positionId, symbol,
                action == TradingAction.OPEN_POSITION ? ExecutionSide.BUY : ExecutionSide.SELL,
                type, requestedQuantity, requestedQuoteAmount, resolvedQuantity, normalizedQuantity, normalizedPrice,
                mode, ExecutionRequestState.PREPARED, clientOrderIdFor(requestId), at, 0);
    }
}
