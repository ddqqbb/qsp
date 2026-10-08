package com.qsp.trading.api;

import com.qsp.trading.domain.ExecutionMode;
import com.qsp.trading.domain.IntentReasonCode;
import com.qsp.trading.domain.TradingAction;
import com.qsp.trading.domain.TradingIntentState;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TradingIntentView(UUID tradingIntentId, UUID strategyDecisionId, UUID portfolioId,
        UUID strategyVersionId, String symbol, TradingAction action, UUID targetPositionId,
        BigDecimal requestedQuoteAmount, BigDecimal requestedQuantity, ExecutionMode executionMode,
        TradingIntentState state, IntentReasonCode primaryReasonCode, List<IntentReasonCode> reasonCodes,
        Instant createdAt, Instant updatedAt, long revision) {
    public TradingIntentView { reasonCodes = List.copyOf(reasonCodes); }
}
