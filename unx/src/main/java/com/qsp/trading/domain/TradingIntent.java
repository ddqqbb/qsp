package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Immutable Trading fact. All identity, amounts, time and reasons are caller supplied. */
public record TradingIntent(UUID tradingIntentId, UUID strategyDecisionId, UUID portfolioId,
        UUID strategyVersionId, String symbol, TradingAction action, UUID targetPositionId,
        BigDecimal requestedQuoteAmount, BigDecimal requestedQuantity, ExecutionMode executionMode,
        TradingIntentState state, IntentReasonCode primaryReasonCode, List<IntentReasonCode> reasonCodes,
        Instant createdAt, Instant updatedAt, long revision) {

    public TradingIntent {
        Objects.requireNonNull(tradingIntentId); Objects.requireNonNull(strategyDecisionId);
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(strategyVersionId);
        Objects.requireNonNull(symbol); Objects.requireNonNull(action); Objects.requireNonNull(executionMode);
        Objects.requireNonNull(state); Objects.requireNonNull(createdAt); Objects.requireNonNull(updatedAt);
        Objects.requireNonNull(reasonCodes);
        if (symbol.isBlank() || !symbol.equals(symbol.strip()) || revision < 0 || updatedAt.isBefore(createdAt))
            throw new IllegalArgumentException("invalid Intent identity/time/revision");
        if ((action == TradingAction.OPEN_POSITION) != (targetPositionId == null))
            throw new IllegalArgumentException("OPEN must lack target; CLOSE requires target");
        if (requestedQuoteAmount != null && requestedQuoteAmount.signum() <= 0
                || requestedQuantity != null && requestedQuantity.signum() <= 0)
            throw new IllegalArgumentException("requested amount/quantity must be positive");
        var ordered = new LinkedHashSet<IntentReasonCode>();
        for (var reason : reasonCodes) ordered.add(Objects.requireNonNull(reason));
        if (primaryReasonCode != null) ordered.addFirst(primaryReasonCode);
        reasonCodes = List.copyOf(ordered);
        if (state == TradingIntentState.CREATED && (primaryReasonCode != null || !reasonCodes.isEmpty()))
            throw new IllegalArgumentException("CREATED has no eligibility facts");
        if ((state == TradingIntentState.REJECTED || state == TradingIntentState.CANCELLED
                || state == TradingIntentState.FAILED) && primaryReasonCode == null)
            throw new IllegalArgumentException("terminal rejection/cancellation/failure requires a reason");
    }

    public static TradingIntent create(UUID id, UUID decisionId, UUID portfolioId, UUID versionId,
            String symbol, TradingAction action, UUID targetPositionId, BigDecimal quote,
            BigDecimal quantity, ExecutionMode mode, Instant at) {
        return new TradingIntent(id, decisionId, portfolioId, versionId, symbol, action, targetPositionId,
                quote, quantity, mode, TradingIntentState.CREATED, null, List.of(), at, at, 0);
    }

    public TradingIntent eligible(Instant at) { return advance(TradingIntentState.CREATED, TradingIntentState.ELIGIBLE, null, List.of(), at); }
    public TradingIntent reject(IntentReasonCode primary, List<IntentReasonCode> reasons, Instant at) {
        Objects.requireNonNull(primary);
        if (state != TradingIntentState.CREATED && state != TradingIntentState.ELIGIBLE)
            throw new IllegalStateException("Intent cannot be rejected now");
        return next(TradingIntentState.REJECTED, primary, reasons, at);
    }
    public TradingIntent reserve(Instant at) { return advance(TradingIntentState.ELIGIBLE, TradingIntentState.RESERVED, null, List.of(), at); }
    public TradingIntent submit(Instant at) { return advance(TradingIntentState.RESERVED, TradingIntentState.SUBMITTED, null, List.of(), at); }
    public TradingIntent complete(Instant at) { return advance(TradingIntentState.SUBMITTED, TradingIntentState.COMPLETED, null, List.of(), at); }
    public TradingIntent cancel(IntentReasonCode reason, Instant at) {
        if (state != TradingIntentState.CREATED && state != TradingIntentState.ELIGIBLE
                && state != TradingIntentState.RESERVED) throw new IllegalStateException("Intent cannot be cancelled now");
        return next(TradingIntentState.CANCELLED, Objects.requireNonNull(reason), List.of(reason), at);
    }
    public TradingIntent fail(IntentReasonCode reason, Instant at) {
        if (state != TradingIntentState.RESERVED && state != TradingIntentState.SUBMITTED)
            throw new IllegalStateException("Intent cannot fail now");
        return next(TradingIntentState.FAILED, Objects.requireNonNull(reason), List.of(reason), at);
    }
    private TradingIntent advance(TradingIntentState from, TradingIntentState to,
            IntentReasonCode reason, List<IntentReasonCode> reasons, Instant at) {
        if (state != from) throw new IllegalStateException("invalid Intent transition");
        return next(to, reason, reasons, at);
    }
    private TradingIntent next(TradingIntentState to, IntentReasonCode reason,
            List<IntentReasonCode> reasons, Instant at) {
        Objects.requireNonNull(at);
        if (at.isBefore(updatedAt)) throw new IllegalArgumentException("Intent time regressed");
        return new TradingIntent(tradingIntentId, strategyDecisionId, portfolioId, strategyVersionId,
                symbol, action, targetPositionId, requestedQuoteAmount, requestedQuantity,
                executionMode, to, reason, reasons, createdAt, at, Math.addExact(revision, 1));
    }
}
