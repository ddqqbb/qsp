package com.qsp.trading.api;

import com.qsp.trading.domain.DecisionKind;
import com.qsp.trading.domain.ExecutionMode;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Explicit resolved scope and optional sizing; no StrategyVersion inference. */
public record TradingIntentCreate(UUID tradingIntentId, UUID strategyDecisionId, UUID portfolioId,
        UUID strategyVersionId, String symbol, DecisionKind decisionKind, UUID targetPositionId,
        BigDecimal requestedQuoteAmount, BigDecimal requestedQuantity, ExecutionMode executionMode,
        Instant createdAt) {
    public TradingIntentCreate {
        Objects.requireNonNull(tradingIntentId); Objects.requireNonNull(strategyDecisionId);
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(strategyVersionId);
        Objects.requireNonNull(symbol); Objects.requireNonNull(decisionKind);
        Objects.requireNonNull(executionMode); Objects.requireNonNull(createdAt);
    }
}
