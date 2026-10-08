package com.qsp.trading.application;

import com.qsp.trading.api.ExecutionRequestView;
import com.qsp.trading.api.ExecutionRequests;
import com.qsp.trading.domain.ExecutionRequest;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Read-only projection with explicit Portfolio scope. */
public final class ExecutionRequestQueries implements ExecutionRequests {
    private final ExecutionRequestStore store;
    public ExecutionRequestQueries(ExecutionRequestStore store) { this.store = Objects.requireNonNull(store); }
    @Override public Optional<ExecutionRequestView> byId(UUID portfolioId, UUID requestId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(requestId);
        return store.byId(requestId).filter(r -> r.portfolioId().equals(portfolioId)).map(ExecutionRequestQueries::view);
    }
    @Override public Optional<ExecutionRequestView> byIntent(UUID portfolioId, UUID intentId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(intentId);
        return store.byIntent(intentId).filter(r -> r.portfolioId().equals(portfolioId)).map(ExecutionRequestQueries::view);
    }
    private static ExecutionRequestView view(ExecutionRequest r) {
        return new ExecutionRequestView(r.executionRequestId(), r.tradingIntentId(), r.portfolioId(),
                r.positionId(), r.symbol(), r.side(), r.orderType(), r.requestedQuantity(),
                r.requestedQuoteAmount(), r.resolvedQuantity(), r.normalizedQuantity(), r.normalizedPrice(),
                r.executionMode(), r.state(), r.clientOrderId(), r.createdAt(), r.revision());
    }
}
