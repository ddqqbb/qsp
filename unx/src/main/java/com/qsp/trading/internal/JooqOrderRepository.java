package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.OrderRecord.ORDER_RECORD;

import com.qsp.infrastructure.jooq.generated.tables.records.OrderRecordRecord;
import com.qsp.trading.application.OrderConflictException;
import com.qsp.trading.application.OrderStore;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;

/** PostgreSQL owns uniqueness and direct-write provenance; updates use revision CAS. */
public final class JooqOrderRepository implements OrderStore {
    private final DSLContext dsl;
    public JooqOrderRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public Order insertOrExisting(Order o) {
        Objects.requireNonNull(o);
        var existing = byRequest(o.executionRequestId());
        if (existing.isPresent()) return canonical(existing.orElseThrow(), o);
        dsl.insertInto(ORDER_RECORD)
                .set(ORDER_RECORD.ID, o.orderId())
                .set(ORDER_RECORD.EXECUTION_REQUEST_ID, o.executionRequestId())
                .set(ORDER_RECORD.TRADING_INTENT_ID, o.tradingIntentId())
                .set(ORDER_RECORD.PORTFOLIO_ID, o.portfolioId())
                .set(ORDER_RECORD.POSITION_ID, o.positionId())
                .set(ORDER_RECORD.STRATEGY_VERSION_ID, o.strategyVersionId())
                .set(ORDER_RECORD.SYMBOL, o.symbol())
                .set(ORDER_RECORD.SIDE, o.side().name())
                .set(ORDER_RECORD.ORDER_TYPE, o.orderType().name())
                .set(ORDER_RECORD.EXECUTION_MODE, o.executionMode().name())
                .set(ORDER_RECORD.CLIENT_ORDER_ID, o.clientOrderId())
                .set(ORDER_RECORD.REQUESTED_QUANTITY, o.requestedQuantity())
                .set(ORDER_RECORD.REQUESTED_QUOTE_AMOUNT, o.requestedQuoteAmount())
                .set(ORDER_RECORD.RESOLVED_QUANTITY, o.resolvedQuantity())
                .set(ORDER_RECORD.NORMALIZED_QUANTITY, o.normalizedQuantity())
                .set(ORDER_RECORD.NORMALIZED_PRICE, o.normalizedPrice())
                .set(ORDER_RECORD.EXCHANGE_ORDER_ID, o.exchangeOrderId())
                .set(ORDER_RECORD.STATUS, o.status().name())
                .set(ORDER_RECORD.RECONCILIATION_STATUS, o.reconciliationStatus().name())
                .set(ORDER_RECORD.RECONCILIATION_REASON, o.reconciliationReason().name())
                .set(ORDER_RECORD.EXECUTED_QUANTITY, o.executedQuantity())
                .set(ORDER_RECORD.CUMULATIVE_QUOTE_AMOUNT, o.cumulativeQuoteAmount())
                .set(ORDER_RECORD.CREATED_AT, at(o.createdAt()))
                .set(ORDER_RECORD.SUBMITTING_AT, at(o.submittingAt()))
                .set(ORDER_RECORD.SUBMITTED_AT, at(o.submittedAt()))
                .set(ORDER_RECORD.COMPLETED_AT, at(o.completedAt()))
                .set(ORDER_RECORD.LAST_EXCHANGE_UPDATE_AT, at(o.lastExchangeUpdateAt()))
                .set(ORDER_RECORD.UPDATED_AT, at(o.updatedAt()))
                .set(ORDER_RECORD.REVISION, o.revision())
                .onConflict(ORDER_RECORD.EXECUTION_REQUEST_ID).doNothing().execute();
        var canonical = byRequest(o.executionRequestId()).orElseThrow();
        return canonical(canonical, o);
    }

    private static Order canonical(Order persisted, Order proposal) {
        if (!persisted.orderId().equals(proposal.orderId())
                || !persisted.executionRequestId().equals(proposal.executionRequestId())
                || !persisted.tradingIntentId().equals(proposal.tradingIntentId())
                || !persisted.portfolioId().equals(proposal.portfolioId())
                || !persisted.positionId().equals(proposal.positionId())
                || !persisted.strategyVersionId().equals(proposal.strategyVersionId())
                || !persisted.symbol().equals(proposal.symbol()) || persisted.side() != proposal.side()
                || persisted.orderType() != proposal.orderType()
                || persisted.executionMode() != proposal.executionMode()
                || !persisted.clientOrderId().equals(proposal.clientOrderId())
                || !same(persisted.requestedQuantity(), proposal.requestedQuantity())
                || !same(persisted.requestedQuoteAmount(), proposal.requestedQuoteAmount())
                || !same(persisted.resolvedQuantity(), proposal.resolvedQuantity())
                || !same(persisted.normalizedQuantity(), proposal.normalizedQuantity())
                || !same(persisted.normalizedPrice(), proposal.normalizedPrice()))
            throw new OrderConflictException("conflicting logical Order identity or payload");
        return persisted;
    }
    private static boolean same(java.math.BigDecimal a, java.math.BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }

    @Override public Optional<Order> byId(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(ORDER_RECORD).where(ORDER_RECORD.ID.eq(id)).fetchOne()).map(this::domain);
    }
    @Override public Optional<Order> byRequest(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(ORDER_RECORD)
                .where(ORDER_RECORD.EXECUTION_REQUEST_ID.eq(id)).fetchOne()).map(this::domain);
    }
    @Override public Optional<Order> byClientOrderId(String clientOrderId) {
        return Optional.ofNullable(dsl.selectFrom(ORDER_RECORD)
                .where(ORDER_RECORD.CLIENT_ORDER_ID.eq(clientOrderId)).fetchOne()).map(this::domain);
    }
    @Override public boolean saveRevision(Order o, long expected) {
        if (o.revision() != expected + 1) throw new IllegalArgumentException("Order revision must advance once");
        return dsl.update(ORDER_RECORD)
                .set(ORDER_RECORD.EXCHANGE_ORDER_ID, o.exchangeOrderId())
                .set(ORDER_RECORD.STATUS, o.status().name())
                .set(ORDER_RECORD.RECONCILIATION_STATUS, o.reconciliationStatus().name())
                .set(ORDER_RECORD.RECONCILIATION_REASON, o.reconciliationReason().name())
                .set(ORDER_RECORD.EXECUTED_QUANTITY, o.executedQuantity())
                .set(ORDER_RECORD.CUMULATIVE_QUOTE_AMOUNT, o.cumulativeQuoteAmount())
                .set(ORDER_RECORD.SUBMITTING_AT, at(o.submittingAt()))
                .set(ORDER_RECORD.SUBMITTED_AT, at(o.submittedAt()))
                .set(ORDER_RECORD.COMPLETED_AT, at(o.completedAt()))
                .set(ORDER_RECORD.LAST_EXCHANGE_UPDATE_AT, at(o.lastExchangeUpdateAt()))
                .set(ORDER_RECORD.UPDATED_AT, at(o.updatedAt()))
                .set(ORDER_RECORD.REVISION, o.revision())
                .where(ORDER_RECORD.ID.eq(o.orderId()))
                .and(ORDER_RECORD.REVISION.eq(expected)).execute() == 1;
    }
    private Order domain(OrderRecordRecord r) {
        return new Order(r.getId(), r.getExecutionRequestId(), r.getTradingIntentId(),
                r.getPortfolioId(), r.getPositionId(), r.getStrategyVersionId(), r.getSymbol(),
                ExecutionSide.valueOf(r.getSide()), ExecutionOrderType.valueOf(r.getOrderType()),
                ExecutionMode.valueOf(r.getExecutionMode()), r.getClientOrderId(),
                r.getRequestedQuantity(), r.getRequestedQuoteAmount(), r.getResolvedQuantity(),
                r.getNormalizedQuantity(), r.getNormalizedPrice(), r.getExchangeOrderId(),
                OrderStatus.valueOf(r.getStatus()), ReconciliationStatus.valueOf(r.getReconciliationStatus()),
                ReconciliationReason.valueOf(r.getReconciliationReason()), r.getExecutedQuantity(),
                r.getCumulativeQuoteAmount(), r.getCreatedAt().toInstant(), instant(r.getSubmittingAt()),
                instant(r.getSubmittedAt()), instant(r.getCompletedAt()), instant(r.getLastExchangeUpdateAt()),
                r.getUpdatedAt().toInstant(), r.getRevision());
    }
    private static OffsetDateTime at(Instant instant) { return instant == null ? null : instant.atOffset(ZoneOffset.UTC); }
    private static Instant instant(OffsetDateTime time) { return time == null ? null : time.toInstant(); }
}
