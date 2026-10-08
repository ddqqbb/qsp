package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.CapitalReservation.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;

import com.qsp.infrastructure.jooq.generated.tables.records.CapitalReservationRecord;
import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.CapitalReservationState;
import com.qsp.portfolio.domain.Portfolio;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;

/** One Portfolio row lock precedes every capital and live Position count check. */
public final class JooqCapitalClaimRepository implements CapitalClaimStore {
    private static final String CURSOR_KIND = "capital-reservations-v1";
    private final DSLContext dsl;

    public JooqCapitalClaimRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public <T> T inTransaction(Function<CapitalClaimStore, T> work) {
        Objects.requireNonNull(work);
        return dsl.transactionResult(configuration ->
                work.apply(new JooqCapitalClaimRepository(DSL.using(configuration))));
    }

    @Override public Optional<Portfolio> lockPortfolio(UUID id) {
        Objects.requireNonNull(id);
        var row = dsl.selectFrom(PORTFOLIO).where(PORTFOLIO.ID.eq(id)).forUpdate().fetchOne();
        if (row == null) return Optional.empty();
        return new JooqPortfolioRepository(dsl).load(id);
    }

    @Override public long activePositions(UUID id) {
        Objects.requireNonNull(id);
        return dsl.fetchCount(PORTFOLIO_POSITION, PORTFOLIO_POSITION.PORTFOLIO_ID.eq(id)
                .and(PORTFOLIO_POSITION.STATE.in("PENDING_ENTRY", "OPEN", "DEEP_HOLD", "PENDING_EXIT")));
    }

    @Override public boolean positionMatches(UUID id, String symbol, String exitDefinition) {
        var row = dsl.select(PORTFOLIO_POSITION.SYMBOL, PORTFOLIO_POSITION.EXIT_DEFINITION_REFERENCE)
                .from(PORTFOLIO_POSITION).where(PORTFOLIO_POSITION.ID.eq(id)).fetchOne();
        return row != null && symbol.equals(row.value1()) && exitDefinition.equals(row.value2());
    }

    @Override public boolean savePortfolio(Portfolio value, long expectedRevision) {
        return new JooqPortfolioRepository(dsl).saveRevision(value, expectedRevision);
    }

    @Override public void insertPosition(PositionSeed seed) {
        new JooqPositionRepository(dsl).createPending(seed);
    }

    @Override public void insertReservation(CapitalReservation r) {
        Objects.requireNonNull(r);
        dsl.insertInto(CAPITAL_RESERVATION)
                .set(CAPITAL_RESERVATION.RESERVATION_ID, r.reservationId())
                .set(CAPITAL_RESERVATION.PORTFOLIO_ID, r.portfolioId())
                .set(CAPITAL_RESERVATION.TRADING_INTENT_ID, r.tradingIntentId())
                .set(CAPITAL_RESERVATION.STRATEGY_VERSION_ID, r.strategyVersionId())
                .set(CAPITAL_RESERVATION.POSITION_ID, r.positionId())
                .set(CAPITAL_RESERVATION.ACCOUNTING_CURRENCY, r.accountingCurrency().code())
                .set(CAPITAL_RESERVATION.REQUESTED_AMOUNT, r.requestedAmount())
                .set(CAPITAL_RESERVATION.RESERVED_AMOUNT, r.reservedAmount())
                .set(CAPITAL_RESERVATION.CONSUMED_AMOUNT, r.consumedAmount())
                .set(CAPITAL_RESERVATION.RELEASED_AMOUNT, r.releasedAmount())
                .set(CAPITAL_RESERVATION.STATE, r.state().name())
                .set(CAPITAL_RESERVATION.CREATED_AT, at(r.createdAt()))
                .set(CAPITAL_RESERVATION.UPDATED_AT, at(r.updatedAt()))
                .set(CAPITAL_RESERVATION.REVISION, r.revision()).execute();
    }

    /** Internal revision-safe hook for later Fill/Order-owned transaction orchestration. */
    @Override public boolean saveReservation(CapitalReservation r, long expectedRevision) {
        Objects.requireNonNull(r);
        if (expectedRevision < 0 || r.revision() != Math.addExact(expectedRevision, 1))
            throw new IllegalArgumentException("reservation revision must advance once");
        return dsl.update(CAPITAL_RESERVATION)
                .set(CAPITAL_RESERVATION.CONSUMED_AMOUNT, r.consumedAmount())
                .set(CAPITAL_RESERVATION.RELEASED_AMOUNT, r.releasedAmount())
                .set(CAPITAL_RESERVATION.STATE, r.state().name())
                .set(CAPITAL_RESERVATION.UPDATED_AT, at(r.updatedAt()))
                .set(CAPITAL_RESERVATION.REVISION, r.revision())
                .where(CAPITAL_RESERVATION.RESERVATION_ID.eq(r.reservationId()))
                .and(CAPITAL_RESERVATION.PORTFOLIO_ID.eq(r.portfolioId()))
                .and(CAPITAL_RESERVATION.TRADING_INTENT_ID.eq(r.tradingIntentId()))
                .and(CAPITAL_RESERVATION.POSITION_ID.eq(r.positionId()))
                .and(CAPITAL_RESERVATION.REVISION.eq(expectedRevision)).execute() == 1;
    }

    @Override public Optional<CapitalReservationView> byReservationId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(CAPITAL_RESERVATION)
                .where(CAPITAL_RESERVATION.RESERVATION_ID.eq(id)).fetchOne()).map(this::view);
    }

    @Override public Optional<CapitalReservationView> byTradingIntentId(UUID id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(dsl.selectFrom(CAPITAL_RESERVATION)
                .where(CAPITAL_RESERVATION.TRADING_INTENT_ID.eq(id)).fetchOne()).map(this::view);
    }

    @Override public CapitalReservationPage list(CapitalReservationQuery query) {
        Objects.requireNonNull(query);
        Key after = query.cursor() == null ? null : decode(query);
        var where = CAPITAL_RESERVATION.PORTFOLIO_ID.eq(query.portfolioId());
        if (after != null) where = where.and(CAPITAL_RESERVATION.CREATED_AT.lt(at(after.createdAt()))
                .or(CAPITAL_RESERVATION.CREATED_AT.eq(at(after.createdAt()))
                        .and(CAPITAL_RESERVATION.RESERVATION_ID.lt(after.id()))));
        var rows = dsl.selectFrom(CAPITAL_RESERVATION).where(where)
                .orderBy(CAPITAL_RESERVATION.CREATED_AT.desc(), CAPITAL_RESERVATION.RESERVATION_ID.desc())
                .limit(query.limit() + 1).fetch();
        boolean more = rows.size() > query.limit();
        List<CapitalReservationView> items = rows.stream().limit(query.limit()).map(this::view).toList();
        String next = more ? CursorToken.encode(context(query) + "|" + items.getLast().createdAt()
                + "|" + items.getLast().reservationId()).value() : null;
        return new CapitalReservationPage(items, next);
    }

    private CapitalReservationView view(CapitalReservationRecord row) {
        // Rebuild every domain invariant on reload, including state and exact conservation.
        var r = new CapitalReservation(row.getReservationId(), row.getPortfolioId(),
                row.getTradingIntentId(), row.getStrategyVersionId(), row.getPositionId(),
                new AccountingCurrency(row.getAccountingCurrency()), row.getRequestedAmount(),
                row.getReservedAmount(), row.getConsumedAmount(), row.getReleasedAmount(),
                CapitalReservationState.valueOf(row.getState()), row.getCreatedAt().toInstant(),
                row.getUpdatedAt().toInstant(), row.getRevision());
        return new CapitalReservationView(r.reservationId(), r.portfolioId(), r.tradingIntentId(),
                r.strategyVersionId(), r.positionId(), r.accountingCurrency().code(),
                r.requestedAmount(), r.reservedAmount(), r.consumedAmount(), r.releasedAmount(),
                r.state().name(), r.createdAt(), r.updatedAt(), r.revision());
    }

    private record Key(Instant createdAt, UUID id) { }
    private static String context(CapitalReservationQuery q) {
        return CURSOR_KIND + "|" + q.portfolioId() + "|" + q.limit();
    }
    private static Key decode(CapitalReservationQuery q) {
        String payload = CursorToken.decode(q.cursor());
        String prefix = context(q) + "|";
        if (!payload.startsWith(prefix)) throw new InvalidCursorException();
        String[] fields = payload.substring(prefix.length()).split("\\|", -1);
        if (fields.length != 2) throw new InvalidCursorException();
        try { return new Key(Instant.parse(fields[0]), UUID.fromString(fields[1])); }
        catch (DateTimeParseException | IllegalArgumentException e) { throw new InvalidCursorException(); }
    }
    private static OffsetDateTime at(Instant value) { return value.atOffset(ZoneOffset.UTC); }
}
