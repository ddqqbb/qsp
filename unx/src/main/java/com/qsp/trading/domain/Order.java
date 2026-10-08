package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable snapshots of one logical Order; supplied observations cannot change its lineage. */
public record Order(UUID orderId, UUID executionRequestId, UUID tradingIntentId, UUID portfolioId,
        UUID positionId, UUID strategyVersionId, String symbol, ExecutionSide side,
        ExecutionOrderType orderType, ExecutionMode executionMode, String clientOrderId,
        BigDecimal requestedQuantity, BigDecimal requestedQuoteAmount, BigDecimal resolvedQuantity,
        BigDecimal normalizedQuantity, BigDecimal normalizedPrice, String exchangeOrderId,
        OrderStatus status, ReconciliationStatus reconciliationStatus, ReconciliationReason reconciliationReason,
        BigDecimal executedQuantity, BigDecimal cumulativeQuoteAmount, Instant createdAt,
        Instant submittingAt, Instant submittedAt, Instant completedAt,
        Instant lastExchangeUpdateAt, Instant updatedAt, long revision) {
    public Order {
        Objects.requireNonNull(orderId); Objects.requireNonNull(executionRequestId);
        Objects.requireNonNull(tradingIntentId); Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(positionId); Objects.requireNonNull(strategyVersionId);
        Objects.requireNonNull(symbol); Objects.requireNonNull(side); Objects.requireNonNull(orderType);
        Objects.requireNonNull(executionMode); Objects.requireNonNull(clientOrderId);
        Objects.requireNonNull(normalizedQuantity); Objects.requireNonNull(status);
        Objects.requireNonNull(reconciliationStatus); Objects.requireNonNull(reconciliationReason);
        Objects.requireNonNull(executedQuantity); Objects.requireNonNull(cumulativeQuoteAmount);
        Objects.requireNonNull(createdAt); Objects.requireNonNull(updatedAt);
        if (revision < 0 || updatedAt.isBefore(createdAt) || normalizedQuantity.signum() <= 0
                || executedQuantity.signum() < 0 || executedQuantity.compareTo(normalizedQuantity) > 0
                || cumulativeQuoteAmount.signum() < 0 || !clientOrderId.equals(ExecutionRequest.clientOrderIdFor(executionRequestId)))
            throw new IllegalArgumentException("invalid Order identity, quantity or time");
        for (Instant instant : new Instant[] {createdAt, submittingAt, submittedAt, completedAt,
                lastExchangeUpdateAt, updatedAt})
            if (instant != null && instant.getNano() % 1_000 != 0)
                throw new IllegalArgumentException("Order time exceeds PostgreSQL microsecond precision");
        if (status == OrderStatus.UNKNOWN && (reconciliationStatus != ReconciliationStatus.PENDING
                || reconciliationReason != ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN))
            throw new IllegalArgumentException("UNKNOWN requires pending reconciliation and reason");
        if (reconciliationStatus == ReconciliationStatus.NOT_REQUIRED
                && reconciliationReason != ReconciliationReason.NONE
                || reconciliationStatus != ReconciliationStatus.NOT_REQUIRED
                && reconciliationReason == ReconciliationReason.NONE)
            throw new IllegalArgumentException("reconciliation status/reason mismatch");
    }

    public static Order fromRequest(UUID orderId, ExecutionRequest request, TradingIntent intent, Instant at) {
        Objects.requireNonNull(request); Objects.requireNonNull(intent); Objects.requireNonNull(at);
        if (request.state() != ExecutionRequestState.PREPARED || intent.state() != TradingIntentState.RESERVED
                || !request.tradingIntentId().equals(intent.tradingIntentId())
                || !request.portfolioId().equals(intent.portfolioId())
                || !request.symbol().equals(intent.symbol())
                || request.executionMode() != intent.executionMode()
                || request.requestedQuantity() != null && intent.requestedQuantity() == null
                || request.requestedQuantity() == null && intent.requestedQuantity() != null
                || request.requestedQuantity() != null && request.requestedQuantity().compareTo(intent.requestedQuantity()) != 0
                || request.requestedQuoteAmount() != null && intent.requestedQuoteAmount() == null
                || request.requestedQuoteAmount() == null && intent.requestedQuoteAmount() != null
                || request.requestedQuoteAmount() != null && request.requestedQuoteAmount().compareTo(intent.requestedQuoteAmount()) != 0
                || intent.action() == TradingAction.OPEN_POSITION && request.side() != ExecutionSide.BUY
                || intent.action() == TradingAction.CLOSE_POSITION && (request.side() != ExecutionSide.SELL
                    || !request.positionId().equals(intent.targetPositionId()))
                || at.isBefore(request.createdAt()))
            throw new IllegalArgumentException("Order source is not a matching admitted Request");
        return new Order(orderId, request.executionRequestId(), intent.tradingIntentId(),
                intent.portfolioId(), request.positionId(), intent.strategyVersionId(), intent.symbol(),
                request.side(), request.orderType(), request.executionMode(), request.clientOrderId(),
                request.requestedQuantity(), request.requestedQuoteAmount(), request.resolvedQuantity(),
                request.normalizedQuantity(), request.normalizedPrice(), null, OrderStatus.CREATED,
                ReconciliationStatus.NOT_REQUIRED, ReconciliationReason.NONE, BigDecimal.ZERO,
                BigDecimal.ZERO, at, null, null, null, null, at, 0);
    }

    public Order observe(OrderObservation fact) {
        Objects.requireNonNull(fact);
        if (fact.executedQuantity().compareTo(normalizedQuantity) > 0
                || fact.executedQuantity().compareTo(executedQuantity) < 0
                || fact.cumulativeQuoteAmount().compareTo(cumulativeQuoteAmount) < 0
                || fact.observedAt().isBefore(updatedAt)
                || fact.exchangeOrderId() != null && exchangeOrderId != null
                    && !exchangeOrderId.equals(fact.exchangeOrderId()))
            throw new IllegalStateException("stale or conflicting Order observation");
        OrderStatus next = fact.status();
        if (next == status && Objects.equals(exchangeOrderId, fact.exchangeOrderId())
                && fact.executedQuantity().compareTo(executedQuantity) == 0
                && fact.cumulativeQuoteAmount().compareTo(cumulativeQuoteAmount) == 0
                && !fact.observedAt().isAfter(updatedAt)) return this;
        if (!legal(status, next, fact.provenance()))
            throw new IllegalStateException("illegal Order transition");
        if (next == OrderStatus.UNKNOWN && fact.reason() != ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN
                || next == OrderStatus.FAILED && fact.provenance() != OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER
                || fact.provenance() == OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE
                    && (fact.exchangeOrderId() != null
                        || fact.executedQuantity().compareTo(executedQuantity) != 0
                        || fact.cumulativeQuoteAmount().compareTo(cumulativeQuoteAmount) != 0)
                || (next == OrderStatus.SUBMITTING && fact.provenance() != OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE)
                || next != OrderStatus.SUBMITTING && next != OrderStatus.UNKNOWN && next != OrderStatus.FAILED
                    && fact.provenance() == OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE)
            throw new IllegalStateException("observation lacks required provenance");
        if (next == OrderStatus.FILLED && fact.executedQuantity().compareTo(normalizedQuantity) != 0)
            throw new IllegalStateException("FILLED quantity must equal normalized quantity");
        ReconciliationStatus reconcile = next == OrderStatus.UNKNOWN ? ReconciliationStatus.PENDING
                : reconciliationStatus == ReconciliationStatus.MISMATCH ? ReconciliationStatus.MISMATCH
                : fact.executedQuantity().signum() > 0 ? ReconciliationStatus.PENDING
                : status == OrderStatus.UNKNOWN ? ReconciliationStatus.NOT_REQUIRED : reconciliationStatus;
        ReconciliationReason reason = next == OrderStatus.UNKNOWN
                ? ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN
                : reconcile == ReconciliationStatus.MISMATCH ? reconciliationReason
                : fact.executedQuantity().signum() > 0 ? ReconciliationReason.EXTERNAL_EXECUTION_UNVERIFIED
                : reconcile == ReconciliationStatus.PENDING ? reconciliationReason : ReconciliationReason.NONE;
        return new Order(orderId, executionRequestId, tradingIntentId, portfolioId, positionId,
                strategyVersionId, symbol, side, orderType, executionMode, clientOrderId,
                requestedQuantity, requestedQuoteAmount, resolvedQuantity, normalizedQuantity,
                normalizedPrice, fact.exchangeOrderId() == null ? exchangeOrderId : fact.exchangeOrderId(),
                next, reconcile, reason, fact.executedQuantity(), fact.cumulativeQuoteAmount(),
                createdAt, next == OrderStatus.SUBMITTING ? fact.observedAt() : submittingAt,
                next == OrderStatus.SUBMITTED ? fact.observedAt() : submittedAt,
                next.terminal() ? fact.observedAt() : completedAt,
                fact.provenance() == OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE
                        ? lastExchangeUpdateAt : fact.observedAt(),
                fact.observedAt(), Math.addExact(revision, 1));
    }

    /** Controlled fixture only: incomplete local coverage is an incident, never MATCHED. */
    public Order observeIncompleteLocalCoverage(BigDecimal localQuantity, BigDecimal localQuote,
            Instant at) {
        Objects.requireNonNull(localQuantity); Objects.requireNonNull(localQuote); Objects.requireNonNull(at);
        if (localQuantity.signum() < 0 || localQuote.signum() < 0
                || localQuantity.compareTo(executedQuantity) > 0
                || localQuote.compareTo(cumulativeQuoteAmount) > 0
                || localQuantity.compareTo(executedQuantity) == 0
                    && localQuote.compareTo(cumulativeQuoteAmount) == 0
                || at.isBefore(updatedAt) || executedQuantity.signum() == 0)
            throw new IllegalStateException("local Fill coverage is not demonstrably incomplete");
        return new Order(orderId, executionRequestId, tradingIntentId, portfolioId, positionId,
                strategyVersionId, symbol, side, orderType, executionMode, clientOrderId,
                requestedQuantity, requestedQuoteAmount, resolvedQuantity, normalizedQuantity,
                normalizedPrice, exchangeOrderId, status, ReconciliationStatus.MISMATCH,
                ReconciliationReason.LOCAL_FILL_INCOMPLETE, executedQuantity, cumulativeQuoteAmount,
                createdAt, submittingAt, submittedAt, completedAt, lastExchangeUpdateAt, at,
                Math.addExact(revision, 1));
    }

    private static boolean legal(OrderStatus from, OrderStatus to, OrderObservation.Provenance source) {
        if (from.terminal()) return false;
        if (from == to) return true;
        return switch (from) {
            case CREATED -> to == OrderStatus.SUBMITTING || to == OrderStatus.FAILED;
            case SUBMITTING -> to == OrderStatus.SUBMITTED || to == OrderStatus.REJECTED
                    || to == OrderStatus.UNKNOWN || to == OrderStatus.FAILED
                    || to == OrderStatus.PARTIALLY_FILLED || to == OrderStatus.FILLED;
            case UNKNOWN -> source == OrderObservation.Provenance.RECONCILIATION_QUERY
                    && (to == OrderStatus.SUBMITTED || to == OrderStatus.PARTIALLY_FILLED
                    || to == OrderStatus.FILLED || to == OrderStatus.REJECTED
                    || to == OrderStatus.CANCELLED || to == OrderStatus.EXPIRED);
            case SUBMITTED -> to == OrderStatus.PARTIALLY_FILLED || to == OrderStatus.FILLED
                    || to == OrderStatus.CANCEL_PENDING || to == OrderStatus.CANCELLED
                    || to == OrderStatus.EXPIRED || to == OrderStatus.UNKNOWN;
            case PARTIALLY_FILLED -> to == OrderStatus.FILLED || to == OrderStatus.CANCEL_PENDING
                    || to == OrderStatus.CANCELLED || to == OrderStatus.EXPIRED || to == OrderStatus.UNKNOWN;
            case CANCEL_PENDING -> to == OrderStatus.CANCELLED || to == OrderStatus.FILLED
                    || to == OrderStatus.PARTIALLY_FILLED || to == OrderStatus.UNKNOWN;
            default -> false;
        };
    }
}
