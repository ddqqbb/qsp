package com.qsp.trading.api;

import com.qsp.trading.domain.ExecutionMode;
import com.qsp.trading.domain.TradingAction;
import com.qsp.trading.domain.TradingIntentState;
import java.util.Objects;
import java.util.UUID;

public record TradingIntentQuery(UUID portfolioId, UUID strategyVersionId, String symbol,
        TradingAction action, TradingIntentState state, ExecutionMode executionMode, int limit, String cursor) {
    public TradingIntentQuery {
        Objects.requireNonNull(portfolioId, "portfolioId");
        if (limit < 1 || limit > 200 || cursor != null && cursor.isBlank()
                || symbol != null && symbol.isBlank()) throw new IllegalArgumentException("invalid Intent query");
    }
}
