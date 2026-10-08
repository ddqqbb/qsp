package com.qsp.trading.application;

import com.qsp.trading.api.*;
import com.qsp.trading.domain.DecisionAction;
import com.qsp.trading.domain.TradingIntent;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class TradingIntentUseCase implements TradingIntents {
    private final TradingIntentStore store;
    public TradingIntentUseCase(TradingIntentStore store) { this.store = Objects.requireNonNull(store); }

    @Override public Optional<TradingIntentView> create(TradingIntentCreate request) {
        Objects.requireNonNull(request);
        var action = DecisionAction.normalize(request.decisionKind(), request.targetPositionId());
        if (action.isEmpty()) return Optional.empty();
        var proposed = TradingIntent.create(request.tradingIntentId(), request.strategyDecisionId(),
                request.portfolioId(), request.strategyVersionId(), request.symbol(), action.orElseThrow(),
                request.targetPositionId(), request.requestedQuoteAmount(), request.requestedQuantity(),
                request.executionMode(), request.createdAt());
        var canonical = store.insertOrExisting(proposed);
        if (!sameOrigin(canonical, proposed)) throw new IllegalStateException("conflicting StrategyDecision Intent identity");
        return Optional.of(view(canonical));
    }

    /** A Decision has at most one Intent; compare all immutable payload, not the caller's proposed ID/time. */
    private static boolean sameOrigin(TradingIntent a, TradingIntent b) {
        return a.strategyDecisionId().equals(b.strategyDecisionId()) && a.portfolioId().equals(b.portfolioId())
                && a.strategyVersionId().equals(b.strategyVersionId()) && a.symbol().equals(b.symbol())
                && a.action() == b.action() && Objects.equals(a.targetPositionId(), b.targetPositionId())
                && a.executionMode() == b.executionMode() && sameDecimal(a.requestedQuoteAmount(), b.requestedQuoteAmount())
                && sameDecimal(a.requestedQuantity(), b.requestedQuantity());
    }
    private static boolean sameDecimal(java.math.BigDecimal a, java.math.BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }
    public static TradingIntentView view(TradingIntent value) {
        return new TradingIntentView(value.tradingIntentId(), value.strategyDecisionId(), value.portfolioId(),
                value.strategyVersionId(), value.symbol(), value.action(), value.targetPositionId(),
                value.requestedQuoteAmount(), value.requestedQuantity(), value.executionMode(), value.state(),
                value.primaryReasonCode(), value.reasonCodes(), value.createdAt(), value.updatedAt(), value.revision());
    }
    @Override public Optional<TradingIntentView> byId(UUID id) { return store.byId(id).map(TradingIntentUseCase::view); }
    @Override public Optional<TradingIntentView> byDecision(UUID id) { return store.byDecision(id).map(TradingIntentUseCase::view); }
    @Override public TradingIntentPage byTargetPosition(UUID portfolioId, UUID positionId, int limit, String cursor) {
        Objects.requireNonNull(positionId);
        return store.list(new TradingIntentQuery(portfolioId, null, null,
                com.qsp.trading.domain.TradingAction.CLOSE_POSITION, null, null, limit, cursor), positionId);
    }
    @Override public TradingIntentPage list(TradingIntentQuery query) { return store.list(query); }
}
