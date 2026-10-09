package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.CapitalReservation.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static com.qsp.infrastructure.jooq.generated.tables.PositionGrossBuyTotals.POSITION_GROSS_BUY_TOTALS;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.FinancialSettlementStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.CapitalReservationState;
import com.qsp.portfolio.domain.Portfolio;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;
import org.jooq.DSLContext;

/** Row lock order: Portfolio, Position, then reservation; admission uses Portfolio first. */
public final class JooqFinancialSettlementStore implements FinancialSettlementStore {
    private final DSLContext dsl;
    public JooqFinancialSettlementStore(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public Optional<Portfolio> lockPortfolio(UUID id) {
        var row = dsl.selectFrom(PORTFOLIO)
                .where(PORTFOLIO.ID.eq(id))
                .forUpdate().fetchOne();
        return row == null ? Optional.empty() : new JooqPortfolioRepository(dsl).load(id);
    }

    @Override public Optional<PositionView> lockPosition(UUID id) {
        var row = dsl.selectFrom(PORTFOLIO_POSITION).where(PORTFOLIO_POSITION.ID.eq(id))
                .forUpdate().fetchOne();
        return row == null ? Optional.empty() : new JooqPositionRepository(dsl).byPositionId(id);
    }

    @Override public boolean currentExitMatches(UUID positionId, UUID intentId, UUID orderId) {
        var row = dsl.fetchOne("select order_id from position_exit_flow where position_id = ? "
                + "and trading_intent_id = ? and state = 'ACTIVE' for update", positionId, intentId);
        return row != null && orderId.equals(row.get(0, UUID.class));
    }

    @Override public void completeExit(UUID intentId, UUID orderId, Instant at) {
        if (dsl.execute("update position_exit_flow set state = 'COMPLETED', ended_at = ?::timestamptz "
                + "where trading_intent_id = ? and order_id = ? and state = 'ACTIVE'",
                at.atOffset(java.time.ZoneOffset.UTC), intentId, orderId) != 1)
            throw new IllegalStateException("exit flow completion identity changed");
    }
    @Override public PositionView cancelExitVerified(UUID positionId, PositionExitClosure closure, Instant at) {
        return new JooqPositionRepository(dsl).cancelExitVerified(positionId, closure, at);
    }

    @Override public Optional<CapitalReservation> reservationByIntent(UUID id) {
        var r = dsl.selectFrom(CAPITAL_RESERVATION)
                .where(CAPITAL_RESERVATION.TRADING_INTENT_ID.eq(id)).forUpdate().fetchOne();
        return Optional.ofNullable(r).map(row -> new CapitalReservation(row.getReservationId(),
                row.getPortfolioId(), row.getTradingIntentId(), row.getStrategyVersionId(),
                row.getPositionId(), new AccountingCurrency(row.getAccountingCurrency()),
                row.getRequestedAmount(), row.getReservedAmount(), row.getConsumedAmount(),
                row.getReleasedAmount(), CapitalReservationState.valueOf(row.getState()),
                row.getCreatedAt().toInstant(), row.getUpdatedAt().toInstant(), row.getRevision()));
    }

    @Override public boolean savePortfolio(Portfolio p, long expected) {
        return new JooqPortfolioRepository(dsl).saveRevision(p, expected);
    }

    @Override public boolean saveReservation(CapitalReservation r, long expected) {
        return new JooqCapitalClaimRepository(dsl).saveReservation(r, expected);
    }

    @Override public PositionApplication applyEntry(UUID id, UUID fill, PositionEntryFact f) {
        return new JooqPositionRepository(dsl).applyEntry(id, fill, f);
    }

    @Override public PositionApplication applyExit(UUID id, UUID fill, PositionExitFact f) {
        return new JooqPositionRepository(dsl).applyExit(id, fill, f);
    }

    @Override public PositionView cancelEntry(UUID id, Instant at) {
        return new JooqPositionRepository(dsl).cancelEntry(id, at);
    }

    @Override public PositionView failEntry(UUID id, Instant at) {
        return new JooqPositionRepository(dsl).failEntry(id, at);
    }

    @Override public Optional<GrossBuyTotals> grossBuyTotals(UUID id) {
        var row = dsl.selectFrom(POSITION_GROSS_BUY_TOTALS)
                .where(POSITION_GROSS_BUY_TOTALS.POSITION_ID.eq(id)).fetchOne();
        return Optional.ofNullable(row).map(r -> new GrossBuyTotals(
                r.getGrossTradedBuyBaseQuantity(), r.getGrossBuyQuoteAmount(),
                r.getAppliedBuyFillCount()));
    }

    @Override public void saveGrossBuyTotals(UUID id, GrossBuyTotals before, GrossBuyTotals after) {
        int changed;
        if (before == null) {
            changed = dsl.insertInto(POSITION_GROSS_BUY_TOTALS)
                    .set(POSITION_GROSS_BUY_TOTALS.POSITION_ID, id)
                    .set(POSITION_GROSS_BUY_TOTALS.GROSS_TRADED_BUY_BASE_QUANTITY, after.grossBase())
                    .set(POSITION_GROSS_BUY_TOTALS.GROSS_BUY_QUOTE_AMOUNT, after.grossQuote())
                    .set(POSITION_GROSS_BUY_TOTALS.APPLIED_BUY_FILL_COUNT, after.fillCount()).execute();
        } else {
            changed = dsl.update(POSITION_GROSS_BUY_TOTALS)
                    .set(POSITION_GROSS_BUY_TOTALS.GROSS_TRADED_BUY_BASE_QUANTITY, after.grossBase())
                    .set(POSITION_GROSS_BUY_TOTALS.GROSS_BUY_QUOTE_AMOUNT, after.grossQuote())
                    .set(POSITION_GROSS_BUY_TOTALS.APPLIED_BUY_FILL_COUNT, after.fillCount())
                    .where(POSITION_GROSS_BUY_TOTALS.POSITION_ID.eq(id))
                    .and(POSITION_GROSS_BUY_TOTALS.GROSS_TRADED_BUY_BASE_QUANTITY.eq(before.grossBase()))
                    .and(POSITION_GROSS_BUY_TOTALS.GROSS_BUY_QUOTE_AMOUNT.eq(before.grossQuote()))
                    .and(POSITION_GROSS_BUY_TOTALS.APPLIED_BUY_FILL_COUNT.eq(before.fillCount()))
                    .execute();
        }
        if (changed != 1) throw new IllegalStateException("stale gross BUY totals");
    }
}
