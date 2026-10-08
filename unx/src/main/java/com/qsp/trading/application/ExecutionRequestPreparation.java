package com.qsp.trading.application;

import com.qsp.portfolio.api.PositionQueries;
import com.qsp.trading.domain.ExecutionRequest;
import com.qsp.trading.domain.TradingAction;
import com.qsp.trading.domain.TradingIntentState;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Internal B03 composition seam: requires an existing shared PostgreSQL transaction. */
public class ExecutionRequestPreparation {
    private final ExecutionRequestStore requests;
    private final TradingIntentStore intents;
    private final PositionQueries positions;

    public ExecutionRequestPreparation(ExecutionRequestStore requests, TradingIntentStore intents,
            PositionQueries positions) {
        this.requests = Objects.requireNonNull(requests);
        this.intents = Objects.requireNonNull(intents);
        this.positions = Objects.requireNonNull(positions);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public ExecutionRequest persistReserved(ExecutionRequest request) {
        Objects.requireNonNull(request);
        var existing = requests.byIntent(request.tradingIntentId());
        if (existing.isPresent()) {
            var canonical = existing.orElseThrow();
            if (!sameOrigin(canonical, request))
                throw new IllegalStateException("conflicting ExecutionRequest for TradingIntent");
            return canonical;
        }
        var intent = intents.byId(request.tradingIntentId()).orElseThrow(
                () -> new IllegalStateException("TradingIntent absent"));
        if (intent.state() != TradingIntentState.RESERVED
                || !intent.portfolioId().equals(request.portfolioId())
                || !intent.symbol().equals(request.symbol())
                || intent.executionMode() != request.executionMode()
                || !sameDecimal(intent.requestedQuantity(), request.requestedQuantity())
                || !sameDecimal(intent.requestedQuoteAmount(), request.requestedQuoteAmount())
                || (intent.action() == TradingAction.OPEN_POSITION
                    ? request.side() != com.qsp.trading.domain.ExecutionSide.BUY
                    : request.side() != com.qsp.trading.domain.ExecutionSide.SELL
                        || !intent.targetPositionId().equals(request.positionId())))
            throw new IllegalStateException("ExecutionRequest does not match reserved TradingIntent");
        var position = positions.byPositionId(request.positionId()).orElseThrow(
                () -> new IllegalStateException("Position absent"));
        if (!position.portfolioId().equals(intent.portfolioId())
                || !position.strategyVersionId().equals(intent.strategyVersionId())
                || !position.symbol().equals(intent.symbol())
                || (intent.action() == TradingAction.OPEN_POSITION
                    ? !"PENDING_ENTRY".equals(position.state())
                        || !intent.tradingIntentId().equals(position.entryTradingIntentId())
                    : !"PENDING_EXIT".equals(position.state())))
            throw new IllegalStateException("Position lineage or admission state mismatch");
        if (intent.action() == TradingAction.CLOSE_POSITION
                && (!sameDecimal(request.resolvedQuantity(), intent.requestedQuantity() == null
                        ? position.remainingQuantity() : intent.requestedQuantity())
                    || request.resolvedQuantity().compareTo(position.remainingQuantity()) > 0))
            throw new IllegalStateException("resolved exit quantity does not match Position authority");
        var canonical = requests.insertOrExisting(request);
        if (!sameOrigin(canonical, request))
            throw new IllegalStateException("conflicting ExecutionRequest for TradingIntent");
        return canonical;
    }

    private static boolean sameOrigin(ExecutionRequest a, ExecutionRequest b) {
        return a.tradingIntentId().equals(b.tradingIntentId())
                && a.portfolioId().equals(b.portfolioId()) && a.positionId().equals(b.positionId())
                && a.symbol().equals(b.symbol()) && a.side() == b.side() && a.orderType() == b.orderType()
                && sameDecimal(a.requestedQuantity(), b.requestedQuantity())
                && sameDecimal(a.requestedQuoteAmount(), b.requestedQuoteAmount())
                && sameDecimal(a.resolvedQuantity(), b.resolvedQuantity())
                && sameDecimal(a.normalizedQuantity(), b.normalizedQuantity())
                && sameDecimal(a.normalizedPrice(), b.normalizedPrice())
                && a.executionMode() == b.executionMode()
                && a.clientOrderId().equals(b.clientOrderId())
                && a.createdAt().equals(b.createdAt());
    }
    private static boolean sameDecimal(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }
}
