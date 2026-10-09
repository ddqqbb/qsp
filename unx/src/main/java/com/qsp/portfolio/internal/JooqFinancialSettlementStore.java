package com.qsp.portfolio.internal;

import static com.qsp.infrastructure.jooq.generated.tables.CapitalReservation.CAPITAL_RESERVATION;
import static com.qsp.infrastructure.jooq.generated.tables.Portfolio.PORTFOLIO;
import static com.qsp.infrastructure.jooq.generated.tables.PortfolioPosition.PORTFOLIO_POSITION;
import static com.qsp.infrastructure.jooq.generated.tables.PositionGrossBuyTotals.POSITION_GROSS_BUY_TOTALS;
import static com.qsp.infrastructure.jooq.generated.tables.SellAllocationEvidence.SELL_ALLOCATION_EVIDENCE;
import static com.qsp.infrastructure.jooq.generated.tables.TradeRecord.TRADE_RECORD;

import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.FinancialSettlementStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.CapitalReservation;
import com.qsp.portfolio.domain.CapitalReservationState;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.ReturnMathPolicy;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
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

    @Override public void recordSellAllocation(FillSettlementFact fill, Portfolio beforePortfolio,
            Portfolio afterPortfolio, PositionView beforePosition, PositionView afterPosition,
            BigDecimal releasedCostBasis, BigDecimal netSellIncome, BigDecimal realizedPnL,
            BigDecimal realizedProfitRate) {
        String mode = dsl.select(PORTFOLIO.EXECUTION_MODE).from(PORTFOLIO)
                .where(PORTFOLIO.ID.eq(fill.portfolioId())).fetchSingle(PORTFOLIO.EXECUTION_MODE);
        String runScope = dsl.select(PORTFOLIO.RUN_SCOPE).from(PORTFOLIO)
                .where(PORTFOLIO.ID.eq(fill.portfolioId())).fetchSingle(PORTFOLIO.RUN_SCOPE);
        if (beforePosition.openedAt() == null || fill.executedAt().isBefore(beforePosition.openedAt()))
            throw new IllegalStateException("SELL lacks genuine opening time");
        var allocation = dsl.newRecord(SELL_ALLOCATION_EVIDENCE);
        allocation.setFillId(fill.fillId());
        allocation.setOrderId(fill.orderId());
        allocation.setTradingIntentId(fill.tradingIntentId());
        allocation.setPortfolioId(fill.portfolioId());
        allocation.setPositionId(fill.positionId());
        allocation.setStrategyVersionId(fill.strategyVersionId());
        allocation.setExecutionMode(mode);
        allocation.setRunScope(runScope);
        allocation.setGrossQuantity(fill.grossQuantity());
        allocation.setGrossSellQuote(fill.grossQuoteAmount());
        allocation.setFeeAsset(fill.feeAsset());
        allocation.setFeeAmount(fill.feeAmount());
        allocation.setFeeQuoteValue(fill.feeQuoteValue());
        allocation.setFeeEvidenceId(fill.feeEvidenceId());
        allocation.setNetSellIncome(netSellIncome);
        allocation.setReleasedCostBasis(releasedCostBasis);
        allocation.setRealizedPnl(realizedPnL);
        allocation.setEntryCostBasis(beforePosition.acquisitionCost());
        allocation.setOpenedAt(beforePosition.openedAt().atOffset(ZoneOffset.UTC));
        allocation.setExitExecutedAt(fill.executedAt().atOffset(ZoneOffset.UTC));
        allocation.setHoldingDurationMicros(ChronoUnit.MICROS.between(
                beforePosition.openedAt(), fill.executedAt()));
        allocation.setPositionBeforeRevision(beforePosition.revision());
        allocation.setPositionAfterRevision(afterPosition.revision());
        allocation.setPositionBeforeQuantity(beforePosition.remainingQuantity());
        allocation.setPositionAfterQuantity(afterPosition.remainingQuantity());
        allocation.setPositionBeforeCost(beforePosition.remainingCostBasis());
        allocation.setPositionAfterCost(afterPosition.remainingCostBasis());
        allocation.setPositionBeforeRealized(beforePosition.realizedPnL());
        allocation.setPositionAfterRealized(afterPosition.realizedPnL());
        allocation.setPortfolioBeforeRevision(beforePortfolio.revision());
        allocation.setPortfolioAfterRevision(afterPortfolio.revision());
        allocation.setPortfolioBeforeAvailable(beforePortfolio.availableCapital());
        allocation.setPortfolioAfterAvailable(afterPortfolio.availableCapital());
        allocation.setPortfolioBeforePositionCapital(beforePortfolio.positionCapital());
        allocation.setPortfolioAfterPositionCapital(afterPortfolio.positionCapital());
        allocation.setPortfolioBeforeRealized(beforePortfolio.realizedPnL());
        allocation.setPortfolioAfterRealized(afterPortfolio.realizedPnL());
        allocation.setAppliedAt(fill.processedAt().atOffset(ZoneOffset.UTC));
        allocation.setRecordedAt(fill.processedAt().atOffset(ZoneOffset.UTC));
        if (allocation.store() != 1) throw new IllegalStateException("SELL allocation insert failed");
        var trade = dsl.newRecord(TRADE_RECORD);
        trade.setFillId(fill.fillId());
        trade.setPortfolioId(fill.portfolioId());
        trade.setPositionId(fill.positionId());
        trade.setRealizedPnl(realizedPnL);
        trade.setReleasedCostBasis(releasedCostBasis);
        trade.setRealizedProfitRate(realizedProfitRate);
        trade.setReturnPolicyId(ReturnMathPolicy.ID);
        trade.setRecordedAt(fill.processedAt().atOffset(ZoneOffset.UTC));
        if (trade.store() != 1) throw new IllegalStateException("TradeRecord insert failed");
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
