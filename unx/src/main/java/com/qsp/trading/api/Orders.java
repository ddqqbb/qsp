package com.qsp.trading.api;

import java.util.Optional;
import java.util.UUID;

/** Every lookup requires Portfolio identity; no mutation or unbounded list endpoint. */
public interface Orders {
    Optional<OrderView> byId(UUID portfolioId, UUID orderId);
    Optional<OrderView> byRequest(UUID portfolioId, UUID executionRequestId);
    Optional<OrderView> byClientOrderId(UUID portfolioId, String clientOrderId);
}
