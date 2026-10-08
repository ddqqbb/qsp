package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.TradingIntent.TRADING_INTENT;

import com.qsp.infrastructure.jooq.generated.tables.records.TradingIntentRecord;
import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.trading.api.TradingIntentPage;
import com.qsp.trading.api.TradingIntentQuery;
import com.qsp.trading.application.TradingIntentStore;
import com.qsp.trading.application.TradingIntentUseCase;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.Condition;
import org.jooq.DSLContext;

/** Trading-owned durable identity and optimistic state authority. */
public final class JooqTradingIntentRepository implements TradingIntentStore {
    private final DSLContext dsl;
    public JooqTradingIntentRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public TradingIntent insertOrExisting(TradingIntent intent) {
        Objects.requireNonNull(intent);
        dsl.insertInto(TRADING_INTENT)
                .set(TRADING_INTENT.ID, intent.tradingIntentId())
                .set(TRADING_INTENT.STRATEGY_DECISION_ID, intent.strategyDecisionId())
                .set(TRADING_INTENT.PORTFOLIO_ID, intent.portfolioId())
                .set(TRADING_INTENT.STRATEGY_VERSION_ID, intent.strategyVersionId())
                .set(TRADING_INTENT.SYMBOL, intent.symbol())
                .set(TRADING_INTENT.ACTION, intent.action().name())
                .set(TRADING_INTENT.TARGET_POSITION_ID, intent.targetPositionId())
                .set(TRADING_INTENT.REQUESTED_QUOTE_AMOUNT, intent.requestedQuoteAmount())
                .set(TRADING_INTENT.REQUESTED_QUANTITY, intent.requestedQuantity())
                .set(TRADING_INTENT.EXECUTION_MODE, intent.executionMode().name())
                .set(TRADING_INTENT.STATE, intent.state().name())
                .set(TRADING_INTENT.PRIMARY_REASON_CODE, nullReason(intent.primaryReasonCode()))
                .set(TRADING_INTENT.REASON_CODES, intent.reasonCodes().stream().map(IntentReasonCode::value).toArray(String[]::new))
                .set(TRADING_INTENT.CREATED_AT, at(intent.createdAt()))
                .set(TRADING_INTENT.UPDATED_AT, at(intent.updatedAt()))
                .set(TRADING_INTENT.REVISION, intent.revision())
                .onConflict(TRADING_INTENT.STRATEGY_DECISION_ID).doNothing().execute();
        return byDecision(intent.strategyDecisionId()).orElseThrow();
    }
    @Override public Optional<TradingIntent> byId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(TRADING_INTENT)
                .where(TRADING_INTENT.ID.eq(id)).fetchOne()).map(this::domain);
    }
    @Override public Optional<TradingIntent> lockById(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(TRADING_INTENT)
                .where(TRADING_INTENT.ID.eq(id)).forUpdate().fetchOne()).map(this::domain);
    }
    @Override public Optional<TradingIntent> byDecision(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(TRADING_INTENT)
                .where(TRADING_INTENT.STRATEGY_DECISION_ID.eq(id)).fetchOne()).map(this::domain);
    }
    @Override public boolean saveRevision(TradingIntent intent, long expectedRevision) {
        Objects.requireNonNull(intent);
        if (expectedRevision < 0 || intent.revision() != Math.addExact(expectedRevision, 1))
            throw new IllegalArgumentException("Intent revision must advance once");
        return dsl.update(TRADING_INTENT)
                .set(TRADING_INTENT.STATE, intent.state().name())
                .set(TRADING_INTENT.PRIMARY_REASON_CODE, nullReason(intent.primaryReasonCode()))
                .set(TRADING_INTENT.REASON_CODES, intent.reasonCodes().stream().map(IntentReasonCode::value).toArray(String[]::new))
                .set(TRADING_INTENT.UPDATED_AT, at(intent.updatedAt()))
                .set(TRADING_INTENT.REVISION, intent.revision())
                .where(TRADING_INTENT.ID.eq(intent.tradingIntentId()))
                .and(TRADING_INTENT.STRATEGY_DECISION_ID.eq(intent.strategyDecisionId()))
                .and(TRADING_INTENT.PORTFOLIO_ID.eq(intent.portfolioId()))
                .and(TRADING_INTENT.REVISION.eq(expectedRevision)).execute() == 1;
    }
    @Override public TradingIntentPage list(TradingIntentQuery query, UUID targetPositionId) {
        Objects.requireNonNull(query);
        String context = context(query, targetPositionId);
        Key after = query.cursor() == null ? null : decode(query.cursor(), context);
        Condition where = TRADING_INTENT.PORTFOLIO_ID.eq(query.portfolioId());
        if (query.strategyVersionId() != null) where = where.and(TRADING_INTENT.STRATEGY_VERSION_ID.eq(query.strategyVersionId()));
        if (query.symbol() != null) where = where.and(TRADING_INTENT.SYMBOL.eq(query.symbol()));
        if (query.action() != null) where = where.and(TRADING_INTENT.ACTION.eq(query.action().name()));
        if (query.state() != null) where = where.and(TRADING_INTENT.STATE.eq(query.state().name()));
        if (query.executionMode() != null) where = where.and(TRADING_INTENT.EXECUTION_MODE.eq(query.executionMode().name()));
        if (targetPositionId != null) where = where.and(TRADING_INTENT.TARGET_POSITION_ID.eq(targetPositionId));
        if (after != null) where = where.and(TRADING_INTENT.CREATED_AT.lt(at(after.at()))
                .or(TRADING_INTENT.CREATED_AT.eq(at(after.at())).and(TRADING_INTENT.ID.lt(after.id()))));
        var rows = dsl.selectFrom(TRADING_INTENT).where(where)
                .orderBy(TRADING_INTENT.CREATED_AT.desc(), TRADING_INTENT.ID.desc())
                .limit(query.limit() + 1).fetch();
        boolean more = rows.size() > query.limit();
        var items = rows.stream().limit(query.limit()).map(this::domain)
                .map(TradingIntentUseCase::view).toList();
        String next = more ? CursorToken.encode(context + "|" + items.getLast().createdAt()
                + "|" + items.getLast().tradingIntentId()).value() : null;
        return new TradingIntentPage(items, next);
    }
    private static String context(TradingIntentQuery q, UUID target) {
        StringBuilder b = new StringBuilder("trading-intent-v1");
        for (Object value : new Object[] {q.portfolioId(), q.strategyVersionId(), q.symbol(),
                q.action(), q.state(), q.executionMode(), q.limit(), target}) {
            String text = value == null ? "" : value.toString();
            b.append('|').append(text.length()).append(':').append(text);
        }
        return b.toString();
    }
    private static Key decode(String cursor, String context) {
        String payload = CursorToken.decode(cursor);
        if (!payload.startsWith(context + "|")) throw new InvalidCursorException();
        String tail = payload.substring(context.length() + 1);
        int split = tail.lastIndexOf('|');
        if (split < 1) throw new InvalidCursorException();
        try {
            return new Key(Instant.parse(tail.substring(0, split)), UUID.fromString(tail.substring(split + 1)));
        } catch (IllegalArgumentException ex) {
            throw new InvalidCursorException();
        }
    }
    private TradingIntent domain(TradingIntentRecord r) {
        List<IntentReasonCode> reasons = Arrays.stream(r.getReasonCodes()).map(IntentReasonCode::new).toList();
        return new TradingIntent(r.getId(), r.getStrategyDecisionId(), r.getPortfolioId(),
                r.getStrategyVersionId(), r.getSymbol(), TradingAction.valueOf(r.getAction()),
                r.getTargetPositionId(), r.getRequestedQuoteAmount(), r.getRequestedQuantity(),
                ExecutionMode.valueOf(r.getExecutionMode()), TradingIntentState.valueOf(r.getState()),
                r.getPrimaryReasonCode() == null ? null : new IntentReasonCode(r.getPrimaryReasonCode()),
                reasons, r.getCreatedAt().toInstant(), r.getUpdatedAt().toInstant(), r.getRevision());
    }
    private static String nullReason(IntentReasonCode reason) { return reason == null ? null : reason.value(); }
    private static OffsetDateTime at(Instant time) { return time.atOffset(ZoneOffset.UTC); }
    private record Key(Instant at, UUID id) { }
}
