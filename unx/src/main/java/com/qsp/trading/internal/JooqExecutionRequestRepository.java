package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.ExecutionRequest.EXECUTION_REQUEST;

import com.qsp.infrastructure.jooq.generated.tables.records.ExecutionRequestRecord;
import com.qsp.trading.application.ExecutionRequestStore;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;

/** Insert-only Trading persistence; V013 also binds resolved CLOSE input to Position authority. */
public final class JooqExecutionRequestRepository implements ExecutionRequestStore {
    private final DSLContext dsl;
    public JooqExecutionRequestRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public ExecutionRequest insertOrExisting(ExecutionRequest r) {
        Objects.requireNonNull(r);
        dsl.insertInto(EXECUTION_REQUEST)
                .set(EXECUTION_REQUEST.ID, r.executionRequestId())
                .set(EXECUTION_REQUEST.TRADING_INTENT_ID, r.tradingIntentId())
                .set(EXECUTION_REQUEST.PORTFOLIO_ID, r.portfolioId())
                .set(EXECUTION_REQUEST.POSITION_ID, r.positionId())
                .set(EXECUTION_REQUEST.SYMBOL, r.symbol())
                .set(EXECUTION_REQUEST.SIDE, r.side().name())
                .set(EXECUTION_REQUEST.ORDER_TYPE, r.orderType().name())
                .set(EXECUTION_REQUEST.REQUESTED_QUANTITY, r.requestedQuantity())
                .set(EXECUTION_REQUEST.REQUESTED_QUOTE_AMOUNT, r.requestedQuoteAmount())
                .set(EXECUTION_REQUEST.RESOLVED_QUANTITY, r.resolvedQuantity())
                .set(EXECUTION_REQUEST.NORMALIZED_QUANTITY, r.normalizedQuantity())
                .set(EXECUTION_REQUEST.NORMALIZED_PRICE, r.normalizedPrice())
                .set(EXECUTION_REQUEST.EXECUTION_MODE, r.executionMode().name())
                .set(EXECUTION_REQUEST.STATE, r.state().name())
                .set(EXECUTION_REQUEST.CLIENT_ORDER_ID, r.clientOrderId())
                .set(EXECUTION_REQUEST.CREATED_AT, at(r.createdAt()))
                .set(EXECUTION_REQUEST.REVISION, r.revision())
                .onConflict(EXECUTION_REQUEST.TRADING_INTENT_ID).doNothing().execute();
        return byIntent(r.tradingIntentId()).orElseThrow();
    }
    @Override public Optional<ExecutionRequest> byId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(EXECUTION_REQUEST)
                .where(EXECUTION_REQUEST.ID.eq(id)).fetchOne()).map(JooqExecutionRequestRepository::domain);
    }
    @Override public Optional<ExecutionRequest> byIntent(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(EXECUTION_REQUEST)
                .where(EXECUTION_REQUEST.TRADING_INTENT_ID.eq(id)).fetchOne()).map(JooqExecutionRequestRepository::domain);
    }
    private static ExecutionRequest domain(ExecutionRequestRecord r) {
        return new ExecutionRequest(r.getId(), r.getTradingIntentId(), r.getPortfolioId(),
                r.getPositionId(), r.getSymbol(), ExecutionSide.valueOf(r.getSide()),
                ExecutionOrderType.valueOf(r.getOrderType()), r.getRequestedQuantity(),
                r.getRequestedQuoteAmount(), r.getResolvedQuantity(), r.getNormalizedQuantity(), r.getNormalizedPrice(),
                ExecutionMode.valueOf(r.getExecutionMode()), ExecutionRequestState.valueOf(r.getState()),
                r.getClientOrderId(), r.getCreatedAt().toInstant(), r.getRevision());
    }
    private static OffsetDateTime at(Instant instant) { return instant.atOffset(ZoneOffset.UTC); }
}
