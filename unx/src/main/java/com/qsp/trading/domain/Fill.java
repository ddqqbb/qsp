package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/** An accepted execution fact. Recording it does not apply any financial effect. */
public record Fill(UUID fillId, FillIdentity identity, UUID executionRequestId,
        UUID tradingIntentId, UUID portfolioId, UUID positionId, UUID strategyVersionId,
        String clientOrderId, String exchangeTradeId, String symbol, ExecutionSide side,
        ExecutionMode executionMode, BigDecimal quantity, BigDecimal price,
        BigDecimal quoteAmount, FeeFact fee, Instant executedAt, Instant receivedAt) {
    public Fill {
        Objects.requireNonNull(fillId); Objects.requireNonNull(identity);
        Objects.requireNonNull(executionRequestId); Objects.requireNonNull(tradingIntentId);
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(positionId);
        Objects.requireNonNull(strategyVersionId); Objects.requireNonNull(clientOrderId);
        Objects.requireNonNull(side); Objects.requireNonNull(executionMode);
        Objects.requireNonNull(quantity); Objects.requireNonNull(price);
        Objects.requireNonNull(quoteAmount); Objects.requireNonNull(fee);
        Objects.requireNonNull(executedAt); Objects.requireNonNull(receivedAt);
        if (!FillIdentity.valid(symbol, 64) || quantity.signum() <= 0
                || price.signum() <= 0 || quoteAmount.signum() <= 0
                || quantity.multiply(price).compareTo(quoteAmount) != 0
                || identity.source().mode() != executionMode
                || !clientOrderId.equals(ExecutionRequest.clientOrderIdFor(executionRequestId))
                || !executedAt.equals(executedAt.truncatedTo(ChronoUnit.MICROS))
                || !receivedAt.equals(receivedAt.truncatedTo(ChronoUnit.MICROS))
                || receivedAt.isBefore(executedAt)
                || fee.conversionTime() != null && fee.conversionTime().isAfter(receivedAt))
            throw new IllegalArgumentException("invalid Fill economic facts or source");
        if (identity.source() == FillSource.EXCHANGE) {
            if (exchangeTradeId == null || !exchangeTradeId.equals(identity.sourceTradeKey()))
                throw new IllegalArgumentException("exchange fill needs genuine matching trade key");
        } else if (exchangeTradeId != null) {
            throw new IllegalArgumentException("simulated fill cannot assert exchange trade ID");
        }
    }

    public UUID orderId() { return identity.orderId(); }
    /** sourceQuoteAmount is retained as supplied; B01 accepts only exact quantity × price.
     * No tolerance or rounding rule is inferred from an unspecified exchange precision. */
    public static Fill fromOrder(UUID fillId, Order order, FillIdentity identity,
            String exchangeTradeId, BigDecimal quantity, BigDecimal price,
            BigDecimal sourceQuoteAmount, FeeFact fee, Instant executedAt, Instant receivedAt) {
        Objects.requireNonNull(order);
        if (!identity.orderId().equals(order.orderId()) || executedAt.isBefore(order.createdAt()))
            throw new IllegalArgumentException("Fill does not reference the source Order");
        return new Fill(fillId, identity, order.executionRequestId(), order.tradingIntentId(),
                order.portfolioId(), order.positionId(), order.strategyVersionId(),
                order.clientOrderId(), exchangeTradeId, order.symbol(), order.side(),
                order.executionMode(), quantity, price, sourceQuoteAmount, fee, executedAt, receivedAt);
    }
}
