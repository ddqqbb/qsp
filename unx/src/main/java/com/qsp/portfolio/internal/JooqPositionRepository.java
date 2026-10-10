package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static com.qsp.infrastructure.jooq.generated.tables.PositionFillApplication.POSITION_FILL_APPLICATION;

import com.qsp.infrastructure.jooq.generated.tables.records.PortfolioPositionRecord;
import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.PositionStore;
import com.qsp.portfolio.domain.Position;
import com.qsp.portfolio.domain.PositionState;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;

/** Portfolio-owned persistence and application boundary; no Trading Fill dependency. */
public final class JooqPositionRepository implements PositionStore, PositionQueries {
    private static final String CURSOR_KIND = "positions-v1";
    private final DSLContext dsl;

    public JooqPositionRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public <T> T inTransaction(Function<PositionStore, T> work) {
        Objects.requireNonNull(work);
        return dsl.transactionResult(configuration ->
                work.apply(new JooqPositionRepository(DSL.using(configuration))));
    }

    /** Internal fixture/claim insertion only; production callers use CapitalClaims. */
    PositionView createPending(PositionSeed seed) {
        Objects.requireNonNull(seed);
        Position position = Position.pendingEntry(seed.positionId(), seed.portfolioId(), seed.symbol(),
                seed.strategyVersionId(), seed.entryTradingIntentId(), seed.exitDefinitionReference(),
                seed.createdAt());
        dsl.insertInto(PORTFOLIO_POSITION)
                .set(PORTFOLIO_POSITION.ID, position.positionId())
                .set(PORTFOLIO_POSITION.PORTFOLIO_ID, position.portfolioId())
                .set(PORTFOLIO_POSITION.SYMBOL, position.symbol())
                .set(PORTFOLIO_POSITION.STRATEGY_VERSION_ID, position.strategyVersionId())
                .set(PORTFOLIO_POSITION.ENTRY_TRADING_INTENT_ID, position.entryTradingIntentId())
                .set(PORTFOLIO_POSITION.EXIT_DEFINITION_REFERENCE, position.exitDefinitionReference())
                .set(PORTFOLIO_POSITION.STATE, position.state().name())
                .set(PORTFOLIO_POSITION.ACQUIRED_QUANTITY, position.acquiredQuantity())
                .set(PORTFOLIO_POSITION.REMAINING_QUANTITY, position.remainingQuantity())
                .set(PORTFOLIO_POSITION.GROSS_BUY_QUOTE_AMOUNT, position.grossBuyQuoteAmount())
                .set(PORTFOLIO_POSITION.ENTRY_FEE_QUOTE_VALUE, position.entryFeeQuoteValue())
                .set(PORTFOLIO_POSITION.ACQUISITION_COST, position.acquisitionCost())
                .set(PORTFOLIO_POSITION.REMAINING_COST_BASIS, position.remainingCostBasis())
                .set(PORTFOLIO_POSITION.REALIZED_PNL, position.realizedPnL())
                .set(PORTFOLIO_POSITION.CREATED_AT, at(position.createdAt()))
                .set(PORTFOLIO_POSITION.UPDATED_AT, at(position.updatedAt()))
                .set(PORTFOLIO_POSITION.REVISION, position.revision()).execute();
        return view(position);
    }

    @Override public PositionApplication applyEntry(UUID positionId, UUID fillId, PositionEntryFact fact) {
        Objects.requireNonNull(fact);
        return apply(positionId, fillId, "ENTRY", fact.processedAt(), position -> position.applyEntry(
                fact.quantity(), fact.grossQuote(), fact.feeQuote(), fact.acquisitionCostDelta(),
                fact.resultingAverageEntryPrice(), fact.executedAt(), fact.processedAt()));
    }

    @Override public PositionApplication applyExit(UUID positionId, UUID fillId, PositionExitFact fact) {
        Objects.requireNonNull(fact);
        return apply(positionId, fillId, "EXIT", fact.processedAt(), position -> position.applyExit(
                fact.soldQuantity(), fact.releasedCostBasis(), fact.realizedPnLDelta(),
                fact.executedAt(), fact.processedAt()));
    }

    private PositionApplication apply(UUID id, UUID fillId, String kind, Instant appliedAt,
            Function<Position, Position> transition) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(fillId);
        Objects.requireNonNull(appliedAt);
        Position before = locked(dsl, id);
        int claimed = dsl.insertInto(POSITION_FILL_APPLICATION)
                .set(POSITION_FILL_APPLICATION.FILL_ID, fillId)
                .set(POSITION_FILL_APPLICATION.POSITION_ID, id)
                .set(POSITION_FILL_APPLICATION.APPLICATION_KIND, kind)
                .set(POSITION_FILL_APPLICATION.APPLIED_AT, at(appliedAt))
                .onConflict(POSITION_FILL_APPLICATION.FILL_ID).doNothing().execute();
        if (claimed == 0) {
            var existing = dsl.selectFrom(POSITION_FILL_APPLICATION)
                    .where(POSITION_FILL_APPLICATION.FILL_ID.eq(fillId)).fetchOne();
            if (existing == null || !id.equals(existing.getPositionId())
                    || !kind.equals(existing.getApplicationKind()))
                throw new IllegalStateException("fill identity conflicts with prior Position application");
            return new PositionApplication(view(before), false);
        }
        Position after = transition.apply(before);
        save(dsl, after, before.revision());
        return new PositionApplication(view(after), true);
    }

    @Override public PositionView beginExit(UUID id, Instant at) { return mutate(id, p -> p.beginExit(at)); }
    @Override public PositionView beginExitVerified(UUID id, PositionExitExpectation expected, Instant at) {
        Objects.requireNonNull(expected);
        if (expected.tradingIntentId() == null) throw new PositionExitMismatchException();
        if (dsl.fetchOne("select id from portfolio where id = ? for update", expected.portfolioId()) == null)
            throw new PositionExitMismatchException();
        PositionView result = mutate(id, p -> {
            if (p.state() != PositionState.OPEN && p.state() != PositionState.DEEP_HOLD
                    || !p.portfolioId().equals(expected.portfolioId())
                    || !p.symbol().equals(expected.symbol())
                    || !p.strategyVersionId().equals(expected.strategyVersionId())
                    || p.revision() != expected.revision()
                    || expected.normalizedQuantity() == null
                    || expected.normalizedQuantity().signum() <= 0
                    || expected.normalizedQuantity().compareTo(p.remainingQuantity()) > 0)
                throw new PositionExitMismatchException();
            return p.beginExit(at);
        });
        dsl.execute("insert into position_exit_flow (trading_intent_id, position_id, portfolio_id, state, started_at) "
                + "values (?, ?, ?, 'ACTIVE', ?::timestamptz)", expected.tradingIntentId(), id,
                expected.portfolioId(), at(at));
        return result;
    }
    @Override public void bindExitOrder(UUID id, UUID intent, UUID order) {
        Objects.requireNonNull(id); Objects.requireNonNull(intent); Objects.requireNonNull(order);
        Position before = locked(dsl, id);
        if (before.state() != PositionState.PENDING_EXIT)
            throw new PositionExitMismatchException();
        var row = dsl.fetchOne("select order_id from position_exit_flow "
                + "where position_id = ? and trading_intent_id = ? and state = 'ACTIVE' for update", id, intent);
        if (row == null) throw new PositionExitMismatchException();
        UUID existing = row.get(0, UUID.class);
        if (existing != null && !existing.equals(order)) throw new PositionExitMismatchException();
        if (existing == null) dsl.execute("update position_exit_flow set order_id = ? "
                + "where trading_intent_id = ? and state = 'ACTIVE' and order_id is null", order, intent);
    }
    @Override public PositionView cancelExitVerified(UUID id, PositionExitClosure closure, Instant at) {
        Objects.requireNonNull(closure); Objects.requireNonNull(at);
        Position before = locked(dsl, id);
        var row = dsl.fetchOne("select order_id from position_exit_flow where position_id = ? "
                + "and trading_intent_id = ? and state = 'ACTIVE' for update", id, closure.tradingIntentId());
        if (before.state() != PositionState.PENDING_EXIT || row == null
                || !closure.orderId().equals(row.get(0, UUID.class))
                || !java.util.Set.of("CANCELLED", "REJECTED", "EXPIRED", "FAILED").contains(closure.terminalStatus())
                || closure.observedQuantity().compareTo(closure.persistedQuantity()) != 0
                || closure.observedQuote().compareTo(closure.persistedQuote()) != 0)
            throw new PositionExitMismatchException();
        var order = dsl.fetchOne("select status, executed_quantity, cumulative_quote_amount "
                + "from order_record where id = ? for update", closure.orderId());
        if (order == null || !closure.terminalStatus().equals(order.get(0, String.class))
                || closure.observedQuantity().compareTo(order.get(1, java.math.BigDecimal.class)) != 0
                || closure.observedQuote().compareTo(order.get(2, java.math.BigDecimal.class)) != 0)
            throw new PositionExitMismatchException();
        var facts = dsl.fetchOne("select coalesce(sum(quantity),0), coalesce(sum(quote_amount),0) "
                + "from fill_record where order_id = ?", closure.orderId());
        if (facts == null || closure.persistedQuantity().compareTo(facts.get(0, java.math.BigDecimal.class)) != 0
                || closure.persistedQuote().compareTo(facts.get(1, java.math.BigDecimal.class)) != 0)
            throw new PositionExitMismatchException();
        PositionView restored = mutate(id, p -> p.cancelExit(at));
        if (dsl.execute("update position_exit_flow set state = 'CANCELLED', ended_at = ?::timestamptz, "
                + "terminal_order_status = ?, observed_quantity = ?, observed_quote = ?, "
                + "persisted_quantity = ?, persisted_quote = ? where trading_intent_id = ? and state = 'ACTIVE'",
                at(at), closure.terminalStatus(), closure.observedQuantity(), closure.observedQuote(),
                closure.persistedQuantity(), closure.persistedQuote(), closure.tradingIntentId()) != 1)
            throw new PositionExitMismatchException();
        return restored;
    }
    @Override public PositionView cancelExit(UUID id, Instant at) {
        return mutate(id, p -> {
            if (dsl.fetchExists(org.jooq.impl.DSL.selectOne().from("position_exit_flow")
                    .where(org.jooq.impl.DSL.field("position_id", UUID.class).eq(id))
                    .and(org.jooq.impl.DSL.field("state", String.class).eq("ACTIVE"))))
                throw new PositionExitMismatchException();
            return p.cancelExit(at);
        });
    }
    @Override public PositionView cancelEntry(UUID id, Instant at) { return mutate(id, p -> p.cancelEntry(at)); }
    @Override public PositionView failEntry(UUID id, Instant at) { return mutate(id, p -> p.failEntry(at)); }
    @Override public PositionView enterDeepHold(UUID id, Instant at) { return mutate(id, p -> p.enterDeepHold(at)); }
    @Override public PositionView leaveDeepHold(UUID id, Instant at) { return mutate(id, p -> p.leaveDeepHold(at)); }
    @Override public PositionView updatePeak(UUID id, PositionPeakFact fact) {
        Objects.requireNonNull(fact);
        return mutate(id, p -> p.updatePeak(fact.price(), fact.profitRate(),
                fact.observedAt(), fact.processedAt()));
    }

    private PositionView mutate(UUID id, Function<Position, Position> transition) {
        Objects.requireNonNull(id);
        Position before = locked(dsl, id);
        Position after = transition.apply(before);
        save(dsl, after, before.revision());
        return view(after);
    }

    private static Position locked(DSLContext tx, UUID id) {
        var row = tx.selectFrom(PORTFOLIO_POSITION).where(PORTFOLIO_POSITION.ID.eq(id))
                .forUpdate().fetchOne();
        if (row == null) throw new IllegalArgumentException("unknown positionId");
        return position(row);
    }

    /** CAS also protects callers that later use a preloaded revision outside this row-lock path. */
    public boolean saveRevision(Position value, long expectedRevision) {
        Objects.requireNonNull(value);
        return write(dsl, value, expectedRevision) == 1;
    }

    private static void save(DSLContext tx, Position value, long expectedRevision) {
        if (write(tx, value, expectedRevision) != 1)
            throw new IllegalStateException("stale Position revision");
    }

    private static int write(DSLContext tx, Position p, long expectedRevision) {
        if (expectedRevision < 0 || p.revision() != Math.addExact(expectedRevision, 1))
            throw new IllegalArgumentException("revision must advance once");
        return tx.update(PORTFOLIO_POSITION)
                .set(PORTFOLIO_POSITION.STATE, p.state().name())
                .set(PORTFOLIO_POSITION.ACQUIRED_QUANTITY, p.acquiredQuantity())
                .set(PORTFOLIO_POSITION.REMAINING_QUANTITY, p.remainingQuantity())
                .set(PORTFOLIO_POSITION.GROSS_BUY_QUOTE_AMOUNT, p.grossBuyQuoteAmount())
                .set(PORTFOLIO_POSITION.ENTRY_FEE_QUOTE_VALUE, p.entryFeeQuoteValue())
                .set(PORTFOLIO_POSITION.ACQUISITION_COST, p.acquisitionCost())
                .set(PORTFOLIO_POSITION.REMAINING_COST_BASIS, p.remainingCostBasis())
                .set(PORTFOLIO_POSITION.REALIZED_PNL, p.realizedPnL())
                .set(PORTFOLIO_POSITION.AVERAGE_ENTRY_PRICE, p.averageEntryPrice())
                .set(PORTFOLIO_POSITION.HIGHEST_PRICE, p.highestPrice())
                .set(PORTFOLIO_POSITION.HIGHEST_PROFIT_RATE, p.highestProfitRate())
                .set(PORTFOLIO_POSITION.HIGHEST_PROFIT_RATE_AT, nullableAt(p.highestProfitRateAt()))
                .set(PORTFOLIO_POSITION.OPENED_AT, nullableAt(p.openedAt()))
                .set(PORTFOLIO_POSITION.CLOSED_AT, nullableAt(p.closedAt()))
                .set(PORTFOLIO_POSITION.UPDATED_AT, at(p.updatedAt()))
                .set(PORTFOLIO_POSITION.REVISION, p.revision())
                .set(PORTFOLIO_POSITION.PRE_EXIT_STATE,
                        p.preExitState() == null ? null : p.preExitState().name())
                .where(PORTFOLIO_POSITION.ID.eq(p.positionId()))
                .and(PORTFOLIO_POSITION.PORTFOLIO_ID.eq(p.portfolioId()))
                .and(PORTFOLIO_POSITION.STRATEGY_VERSION_ID.eq(p.strategyVersionId()))
                .and(PORTFOLIO_POSITION.ENTRY_TRADING_INTENT_ID.eq(p.entryTradingIntentId()))
                .and(PORTFOLIO_POSITION.REVISION.eq(expectedRevision)).execute();
    }

    @Override public Optional<PositionView> byPositionId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO_POSITION)
                .where(PORTFOLIO_POSITION.ID.eq(id)).fetchOne()).map(JooqPositionRepository::view);
    }

    @Override public Optional<PositionView> byEntryTradingIntentId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO_POSITION)
                .where(PORTFOLIO_POSITION.ENTRY_TRADING_INTENT_ID.eq(id)).fetchOne())
                .map(JooqPositionRepository::view);
    }

    @Override public long activeCount(UUID portfolioId) {
        Objects.requireNonNull(portfolioId);
        return dsl.fetchCount(PORTFOLIO_POSITION, PORTFOLIO_POSITION.PORTFOLIO_ID.eq(portfolioId)
                .and(PORTFOLIO_POSITION.STATE.in("PENDING_ENTRY", "OPEN", "DEEP_HOLD", "PENDING_EXIT")));
    }

    @Override public long totalCount(UUID portfolioId) {
        Objects.requireNonNull(portfolioId);
        return dsl.fetchCount(PORTFOLIO_POSITION, PORTFOLIO_POSITION.PORTFOLIO_ID.eq(portfolioId));
    }

    @Override public PositionPage manageable(UUID portfolioId, UUID version, String symbol,
            int limit, String cursor) {
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(version);
        Objects.requireNonNull(symbol);
        return page(new PositionQuery(portfolioId, version, symbol, null, limit, cursor), true);
    }

    @Override public PositionPage list(PositionQuery query) { return page(query, false); }

    private PositionPage page(PositionQuery query, boolean manageable) {
        Objects.requireNonNull(query);
        CursorKey after = query.cursor() == null ? null : decode(query, manageable);
        Condition where = DSL.trueCondition();
        if (query.portfolioId() != null) where = where.and(PORTFOLIO_POSITION.PORTFOLIO_ID.eq(query.portfolioId()));
        if (query.strategyVersionId() != null) where = where.and(PORTFOLIO_POSITION.STRATEGY_VERSION_ID.eq(query.strategyVersionId()));
        if (query.symbol() != null) where = where.and(PORTFOLIO_POSITION.SYMBOL.eq(query.symbol()));
        if (query.state() != null) where = where.and(PORTFOLIO_POSITION.STATE.eq(query.state()));
        if (manageable) where = where.and(PORTFOLIO_POSITION.STATE.in("OPEN", "DEEP_HOLD"));
        if (after != null) where = where.and(PORTFOLIO_POSITION.CREATED_AT.lt(at(after.createdAt()))
                .or(PORTFOLIO_POSITION.CREATED_AT.eq(at(after.createdAt()))
                        .and(PORTFOLIO_POSITION.ID.lt(after.id()))));
        var rows = dsl.selectFrom(PORTFOLIO_POSITION).where(where)
                .orderBy(PORTFOLIO_POSITION.CREATED_AT.desc(), PORTFOLIO_POSITION.ID.desc())
                .limit(query.limit() + 1).fetch();
        boolean more = rows.size() > query.limit();
        List<PositionView> items = rows.stream().limit(query.limit()).map(JooqPositionRepository::view).toList();
        String next = more ? CursorToken.encode(context(query, manageable) + "|"
                + items.getLast().createdAt() + "|" + items.getLast().positionId()).value() : null;
        return new PositionPage(items, next);
    }

    private record CursorKey(Instant createdAt, UUID id) { }
    private static String context(PositionQuery q, boolean manageable) {
        return CURSOR_KIND + "|" + manageable + "|" + q.portfolioId() + "|" + q.strategyVersionId()
                + "|" + bound(q.symbol()) + "|" + bound(q.state()) + "|" + q.limit();
    }
    private static String bound(String value) { return value == null ? "-1:" : value.length() + ":" + value; }
    private static CursorKey decode(PositionQuery q, boolean manageable) {
        String payload = CursorToken.decode(q.cursor());
        String prefix = context(q, manageable) + "|";
        if (!payload.startsWith(prefix)) throw new InvalidCursorException();
        String[] fields = payload.substring(prefix.length()).split("\\|", -1);
        if (fields.length != 2) throw new InvalidCursorException();
        try { return new CursorKey(Instant.parse(fields[0]), UUID.fromString(fields[1])); }
        catch (DateTimeParseException | IllegalArgumentException e) { throw new InvalidCursorException(); }
    }

    private static Position position(PortfolioPositionRecord r) {
        return new Position(r.getId(), r.getPortfolioId(), r.getSymbol(), r.getStrategyVersionId(),
                r.getEntryTradingIntentId(), r.getExitDefinitionReference(), PositionState.valueOf(r.getState()),
                r.getAcquiredQuantity(), r.getRemainingQuantity(), r.getGrossBuyQuoteAmount(),
                r.getEntryFeeQuoteValue(), r.getAcquisitionCost(), r.getRemainingCostBasis(), r.getRealizedPnl(),
                r.getAverageEntryPrice(), r.getHighestPrice(), r.getHighestProfitRate(),
                instant(r.getHighestProfitRateAt()), r.getCreatedAt().toInstant(), instant(r.getOpenedAt()),
                instant(r.getClosedAt()), r.getUpdatedAt().toInstant(), r.getRevision(),
                r.getPreExitState() == null ? null : PositionState.valueOf(r.getPreExitState()));
    }
    private static PositionView view(PortfolioPositionRecord r) { return view(position(r)); }
    private static PositionView view(Position p) {
        return new PositionView(p.positionId(), p.portfolioId(), p.symbol(), p.strategyVersionId(),
                p.entryTradingIntentId(), p.exitDefinitionReference(), p.state().name(),
                p.acquiredQuantity(), p.remainingQuantity(), p.grossBuyQuoteAmount(), p.entryFeeQuoteValue(),
                p.acquisitionCost(), p.remainingCostBasis(), p.realizedPnL(), p.averageEntryPrice(),
                p.highestPrice(), p.highestProfitRate(), p.highestProfitRateAt(), p.createdAt(),
                p.openedAt(), p.closedAt(), p.updatedAt(), p.revision(),
                p.preExitState() == null ? null : p.preExitState().name());
    }
    private static OffsetDateTime at(Instant time) { return time.atOffset(ZoneOffset.UTC); }
    private static OffsetDateTime nullableAt(Instant time) { return time == null ? null : at(time); }
    private static Instant instant(OffsetDateTime time) { return time == null ? null : time.toInstant(); }
}
