package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioSnapshot.PORTFOLIO_SNAPSHOT;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalUtilization;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.PortfolioSnapshot;
import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.InvalidCursorException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Condition;

/** PostgreSQL capital authority and side-effect-free public query adapter. */
public final class JooqPortfolioRepository implements PortfolioStore, PortfolioQueries {
    private static final String SNAPSHOT_CURSOR_KIND = "portfolio-snapshots-v1";
    private final DSLContext dsl;

    public JooqPortfolioRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public void insert(PortfolioScope scope, Portfolio value) {
        Objects.requireNonNull(scope);
        Objects.requireNonNull(value);
        dsl.insertInto(PORTFOLIO).set(PORTFOLIO.ID, value.portfolioId())
                .set(PORTFOLIO.EXECUTION_MODE, scope.executionMode())
                .set(PORTFOLIO.RUN_SCOPE, scope.runScope())
                .set(PORTFOLIO.ACCOUNTING_CURRENCY, value.accountingCurrency().code())
                .set(PORTFOLIO.INITIAL_CAPITAL, value.initialCapital())
                .set(PORTFOLIO.AVAILABLE_CAPITAL, value.availableCapital())
                .set(PORTFOLIO.FROZEN_CAPITAL, value.frozenCapital())
                .set(PORTFOLIO.POSITION_CAPITAL, value.positionCapital())
                .set(PORTFOLIO.REALIZED_PNL, value.realizedPnL())
                .set(PORTFOLIO.REVISION, value.revision())
                .set(PORTFOLIO.CREATED_AT, at(value.createdAt()))
                .set(PORTFOLIO.UPDATED_AT, at(value.updatedAt())).execute();
    }

    @Override public Optional<Portfolio> load(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO).where(PORTFOLIO.ID.eq(id)).fetchOne())
                .map(row -> new Portfolio(row.getId(), new AccountingCurrency(row.getAccountingCurrency()),
                        row.getInitialCapital(), row.getAvailableCapital(), row.getFrozenCapital(),
                        row.getPositionCapital(), row.getRealizedPnl(), row.getRevision(),
                        row.getCreatedAt().toInstant(), row.getUpdatedAt().toInstant()));
    }

    @Override public boolean saveRevision(Portfolio value, long expectedRevision) {
        Objects.requireNonNull(value);
        if (expectedRevision < 0 || value.revision() != Math.addExact(expectedRevision, 1))
            throw new IllegalArgumentException("revision must advance exactly once");
        return dsl.update(PORTFOLIO).set(PORTFOLIO.AVAILABLE_CAPITAL, value.availableCapital())
                .set(PORTFOLIO.FROZEN_CAPITAL, value.frozenCapital())
                .set(PORTFOLIO.POSITION_CAPITAL, value.positionCapital())
                .set(PORTFOLIO.REALIZED_PNL, value.realizedPnL())
                .set(PORTFOLIO.REVISION, value.revision())
                .set(PORTFOLIO.UPDATED_AT, at(value.updatedAt()))
                .where(PORTFOLIO.ID.eq(value.portfolioId()))
                .and(PORTFOLIO.ACCOUNTING_CURRENCY.eq(value.accountingCurrency().code()))
                .and(PORTFOLIO.INITIAL_CAPITAL.eq(value.initialCapital()))
                .and(PORTFOLIO.REVISION.eq(expectedRevision)).execute() == 1;
    }

    @Override public void insertSnapshot(UUID snapshotId, PortfolioSnapshot value, Instant createdAt) {
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(value);
        Objects.requireNonNull(createdAt);
        dsl.insertInto(PORTFOLIO_SNAPSHOT).set(PORTFOLIO_SNAPSHOT.ID, snapshotId)
                .set(PORTFOLIO_SNAPSHOT.PORTFOLIO_ID, value.portfolioId())
                .set(PORTFOLIO_SNAPSHOT.ACCOUNTING_CURRENCY, value.accountingCurrency().code())
                .set(PORTFOLIO_SNAPSHOT.AVAILABLE_CAPITAL, value.availableCapital())
                .set(PORTFOLIO_SNAPSHOT.FROZEN_CAPITAL, value.frozenCapital())
                .set(PORTFOLIO_SNAPSHOT.POSITION_CAPITAL, value.positionCapital())
                .set(PORTFOLIO_SNAPSHOT.COST_BASIS_CAPITAL, value.costBasisCapital())
                .set(PORTFOLIO_SNAPSHOT.REALIZED_PNL, value.realizedPnL())
                .set(PORTFOLIO_SNAPSHOT.UNREALIZED_PNL, value.unrealizedPnL())
                .set(PORTFOLIO_SNAPSHOT.TOTAL_PNL, value.totalPnL())
                .set(PORTFOLIO_SNAPSHOT.EQUITY, value.equity())
                .set(PORTFOLIO_SNAPSHOT.CAPITAL_UTILIZATION_STATUS,
                        value.capitalUtilization().status().name())
                .set(PORTFOLIO_SNAPSHOT.CAPITAL_UTILIZATION,
                        value.capitalUtilization().ratio().orElse(null))
                .set(PORTFOLIO_SNAPSHOT.ACTIVE_POSITION_COUNT, value.activePositionCount())
                .set(PORTFOLIO_SNAPSHOT.AS_OF, at(value.asOf()))
                .set(PORTFOLIO_SNAPSHOT.REVISION, value.revision())
                .set(PORTFOLIO_SNAPSHOT.CREATED_AT, at(createdAt)).execute();
    }

    @Override public Optional<PortfolioView> byId(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO).where(PORTFOLIO.ID.eq(id)).fetchOne())
                .map(JooqPortfolioRepository::view);
    }

    @Override public Optional<PortfolioView> byScope(PortfolioScope scope) {
        Objects.requireNonNull(scope);
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO)
                .where(PORTFOLIO.EXECUTION_MODE.eq(scope.executionMode()))
                .and(PORTFOLIO.RUN_SCOPE.eq(scope.runScope())).fetchOne())
                .map(JooqPortfolioRepository::view);
    }

    @Override public Optional<PortfolioSnapshotView> latestSnapshot(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO_SNAPSHOT)
                .where(PORTFOLIO_SNAPSHOT.PORTFOLIO_ID.eq(id))
                .orderBy(PORTFOLIO_SNAPSHOT.AS_OF.desc(), PORTFOLIO_SNAPSHOT.REVISION.desc(),
                        PORTFOLIO_SNAPSHOT.CREATED_AT.desc(), PORTFOLIO_SNAPSHOT.ID.desc())
                .limit(1).fetchOne()).map(JooqPortfolioRepository::view);
    }

    @Override public Optional<PortfolioSnapshotView> snapshotAt(UUID id, Instant asOf) {
        Objects.requireNonNull(asOf);
        return Optional.ofNullable(dsl.selectFrom(PORTFOLIO_SNAPSHOT)
                .where(PORTFOLIO_SNAPSHOT.PORTFOLIO_ID.eq(id))
                .and(PORTFOLIO_SNAPSHOT.AS_OF.eq(at(asOf)))
                .orderBy(PORTFOLIO_SNAPSHOT.REVISION.desc(), PORTFOLIO_SNAPSHOT.CREATED_AT.desc(),
                        PORTFOLIO_SNAPSHOT.ID.desc()).limit(1).fetchOne())
                .map(JooqPortfolioRepository::view);
    }

    @Override public PortfolioSnapshotPage snapshots(PortfolioSnapshotQuery query) {
        Objects.requireNonNull(query);
        SnapshotKey after = query.cursor() == null ? null : decodeSnapshotCursor(query);
        Condition where = PORTFOLIO_SNAPSHOT.PORTFOLIO_ID.eq(query.portfolioId());
        if (after != null) where = where.and(before(after));
        var fetched = dsl.selectFrom(PORTFOLIO_SNAPSHOT).where(where)
                .orderBy(PORTFOLIO_SNAPSHOT.AS_OF.desc(), PORTFOLIO_SNAPSHOT.REVISION.desc(),
                        PORTFOLIO_SNAPSHOT.CREATED_AT.desc(), PORTFOLIO_SNAPSHOT.ID.desc())
                .limit(query.limit() + 1).fetch().stream().map(JooqPortfolioRepository::view).toList();
        boolean more = fetched.size() > query.limit();
        List<PortfolioSnapshotView> items = more ? fetched.subList(0, query.limit()) : fetched;
        String next = more ? CursorToken.encode(snapshotCursorContext(query) + "|"
                + snapshotKey(items.getLast())).value() : null;
        return new PortfolioSnapshotPage(items, next);
    }

    private record SnapshotKey(Instant asOf, long revision, Instant createdAt, UUID id) { }

    private static String snapshotCursorContext(PortfolioSnapshotQuery query) {
        return SNAPSHOT_CURSOR_KIND + "|" + query.portfolioId() + "|" + query.limit();
    }

    private static String snapshotKey(PortfolioSnapshotView snapshot) {
        return snapshot.asOf() + "|" + snapshot.revision() + "|" + snapshot.createdAt()
                + "|" + snapshot.snapshotId();
    }

    private static SnapshotKey decodeSnapshotCursor(PortfolioSnapshotQuery query) {
        String payload = CursorToken.decode(query.cursor());
        String prefix = snapshotCursorContext(query) + "|";
        if (!payload.startsWith(prefix)) throw new InvalidCursorException();
        String[] fields = payload.substring(prefix.length()).split("\\|", -1);
        if (fields.length != 4) throw new InvalidCursorException();
        try {
            SnapshotKey key = new SnapshotKey(Instant.parse(fields[0]), Long.parseLong(fields[1]),
                    Instant.parse(fields[2]), UUID.fromString(fields[3]));
            if (key.revision() < 0) throw new InvalidCursorException();
            return key;
        } catch (DateTimeParseException | IllegalArgumentException exception) {
            throw new InvalidCursorException();
        }
    }

    private static Condition before(SnapshotKey key) {
        var asOf = PORTFOLIO_SNAPSHOT.AS_OF;
        var revision = PORTFOLIO_SNAPSHOT.REVISION;
        var created = PORTFOLIO_SNAPSHOT.CREATED_AT;
        var id = PORTFOLIO_SNAPSHOT.ID;
        var time = at(key.asOf());
        var processing = at(key.createdAt());
        return asOf.lt(time)
                .or(asOf.eq(time).and(revision.lt(key.revision())))
                .or(asOf.eq(time).and(revision.eq(key.revision())).and(created.lt(processing)))
                .or(asOf.eq(time).and(revision.eq(key.revision()))
                        .and(created.eq(processing)).and(id.lt(key.id())));
    }

    private static PortfolioView view(com.qsp.infrastructure.jooq.generated.tables.records.PortfolioRecord row) {
        return new PortfolioView(row.getId(), new PortfolioScope(row.getExecutionMode(), row.getRunScope()),
                row.getAccountingCurrency(), row.getInitialCapital(), row.getAvailableCapital(),
                row.getFrozenCapital(), row.getPositionCapital(), row.getRealizedPnl(), row.getRevision(),
                row.getCreatedAt().toInstant(), row.getUpdatedAt().toInstant());
    }

    private static PortfolioSnapshotView view(
            com.qsp.infrastructure.jooq.generated.tables.records.PortfolioSnapshotRecord row) {
        var utilization = new CapitalUtilization(CapitalUtilization.Status.valueOf(
                row.getCapitalUtilizationStatus()), Optional.ofNullable(row.getCapitalUtilization()));
        // Rebuild the domain invariant on every read; corrupt financial facts fail closed.
        new PortfolioSnapshot(row.getPortfolioId(), new AccountingCurrency(row.getAccountingCurrency()),
                row.getAvailableCapital(), row.getFrozenCapital(), row.getPositionCapital(),
                row.getCostBasisCapital(), row.getRealizedPnl(), row.getUnrealizedPnl(),
                row.getTotalPnl(), row.getEquity(), utilization, row.getActivePositionCount(),
                row.getAsOf().toInstant(), row.getRevision());
        return new PortfolioSnapshotView(row.getId(), row.getPortfolioId(), row.getAccountingCurrency(),
                row.getAvailableCapital(), row.getFrozenCapital(), row.getPositionCapital(),
                row.getCostBasisCapital(), row.getRealizedPnl(), row.getUnrealizedPnl(),
                row.getTotalPnl(), row.getEquity(), utilization.ratio(), row.getActivePositionCount(),
                row.getAsOf().toInstant(), row.getRevision(), row.getCreatedAt().toInstant());
    }

    private static OffsetDateTime at(Instant value) { return value.atOffset(ZoneOffset.UTC); }
}
