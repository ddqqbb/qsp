package com.qsp.trading.application;

import com.qsp.trading.domain.Order;
import java.util.Optional;
import java.util.UUID;

/** Trading-private durable state port. */
public interface OrderStore {
    Order insertOrExisting(Order proposal);
    Optional<Order> byId(UUID orderId);
    Optional<Order> byRequest(UUID requestId);
    Optional<Order> byClientOrderId(String clientOrderId);
    boolean saveRevision(Order order, long expectedRevision);
}
