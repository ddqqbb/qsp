package com.qsp.trading.api;

import java.util.Optional;
import java.util.UUID;

/** Read-only, portfolio-scoped execution identity. No admission or submission command. */
public interface ExecutionRequests {
    Optional<ExecutionRequestView> byId(UUID portfolioId, UUID executionRequestId);
    Optional<ExecutionRequestView> byIntent(UUID portfolioId, UUID tradingIntentId);
}
