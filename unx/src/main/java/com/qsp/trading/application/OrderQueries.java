package com.qsp.trading.application;

import com.qsp.trading.api.OrderView;
import com.qsp.trading.api.Orders;
import com.qsp.trading.domain.Order;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class OrderQueries implements Orders {
    private final OrderStore store;
    public OrderQueries(OrderStore store) { this.store = Objects.requireNonNull(store); }
    @Override public Optional<OrderView> byId(UUID portfolioId, UUID orderId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(orderId);
        return scoped(portfolioId, store.byId(orderId));
    }
    @Override public Optional<OrderView> byRequest(UUID portfolioId, UUID requestId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(requestId);
        return scoped(portfolioId, store.byRequest(requestId));
    }
    @Override public Optional<OrderView> byClientOrderId(UUID portfolioId, String clientOrderId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(clientOrderId);
        return scoped(portfolioId, store.byClientOrderId(clientOrderId));
    }
    private static Optional<OrderView> scoped(UUID portfolioId, Optional<Order> found) {
        return found.filter(o -> o.portfolioId().equals(portfolioId)).map(OrderQueries::view);
    }
    private static OrderView view(Order o) {
        return new OrderView(o.orderId(), o.executionRequestId(), o.tradingIntentId(), o.portfolioId(),
                o.positionId(), o.strategyVersionId(), o.symbol(), o.side(), o.orderType(),
                o.executionMode(), o.clientOrderId(), o.requestedQuantity(), o.requestedQuoteAmount(),
                o.resolvedQuantity(), o.normalizedQuantity(), o.normalizedPrice(), o.exchangeOrderId(),
                o.status(), o.reconciliationStatus(), o.reconciliationReason(), o.executedQuantity(),
                o.cumulativeQuoteAmount(), o.createdAt(), o.submittingAt(), o.submittedAt(),
                o.completedAt(), o.lastExchangeUpdateAt(), o.updatedAt(), o.revision());
    }
}
