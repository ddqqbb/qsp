package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.FillRecord.FILL_RECORD;

import com.qsp.infrastructure.jooq.generated.tables.records.FillRecordRecord;
import com.qsp.trading.application.FillConflictException;
import com.qsp.trading.application.FillStore;
import com.qsp.trading.domain.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;

/** PostgreSQL UNIQUE arbitrates concurrent source replays; accepted rows are append-only. */
public final class JooqFillRepository implements FillStore {
    private final DSLContext dsl;
    public JooqFillRepository(DSLContext dsl) { this.dsl = Objects.requireNonNull(dsl); }

    @Override public Fill insertOrExisting(Fill f) {
        Objects.requireNonNull(f);
        if (f.executionMode() == ExecutionMode.LIVE)
            throw new IllegalStateException("LIVE Fill capture authority is unavailable in B01");
        var existingId = byId(f.fillId());
        if (existingId.isPresent()) return canonical(existingId.orElseThrow(), f);
        try {
            dsl.insertInto(FILL_RECORD)
                .set(FILL_RECORD.ID, f.fillId())
                .set(FILL_RECORD.ORDER_ID, f.orderId())
                .set(FILL_RECORD.EXECUTION_REQUEST_ID, f.executionRequestId())
                .set(FILL_RECORD.TRADING_INTENT_ID, f.tradingIntentId())
                .set(FILL_RECORD.PORTFOLIO_ID, f.portfolioId())
                .set(FILL_RECORD.POSITION_ID, f.positionId())
                .set(FILL_RECORD.STRATEGY_VERSION_ID, f.strategyVersionId())
                .set(FILL_RECORD.CLIENT_ORDER_ID, f.clientOrderId())
                .set(FILL_RECORD.SOURCE, f.identity().source().name())
                .set(FILL_RECORD.PROVIDER, f.identity().provider())
                .set(FILL_RECORD.SOURCE_TRADE_KEY, f.identity().sourceTradeKey())
                .set(FILL_RECORD.EXCHANGE_TRADE_ID, f.exchangeTradeId())
                .set(FILL_RECORD.SYMBOL, f.symbol())
                .set(FILL_RECORD.SIDE, f.side().name())
                .set(FILL_RECORD.EXECUTION_MODE, f.executionMode().name())
                .set(FILL_RECORD.QUANTITY, f.quantity())
                .set(FILL_RECORD.PRICE, f.price())
                .set(FILL_RECORD.QUOTE_AMOUNT, f.quoteAmount())
                .set(FILL_RECORD.FEE_AMOUNT, f.fee().amount())
                .set(FILL_RECORD.FEE_ASSET, f.fee().asset())
                .set(FILL_RECORD.ACCOUNTING_CURRENCY, f.fee().accountingCurrency())
                .set(FILL_RECORD.FEE_QUOTE_VALUE, f.fee().quoteValue())
                .set(FILL_RECORD.FEE_CONVERSION_STATUS, f.fee().status().name())
                .set(FILL_RECORD.FEE_CONVERSION_RATE, f.fee().conversionRate())
                .set(FILL_RECORD.FEE_CONVERSION_SOURCE, f.fee().conversionSource())
                .set(FILL_RECORD.FEE_CONVERSION_TIME, at(f.fee().conversionTime()))
                .set(FILL_RECORD.EXECUTED_AT, at(f.executedAt()))
                .set(FILL_RECORD.RECEIVED_AT, at(f.receivedAt()))
                    .onConflict(FILL_RECORD.ORDER_ID, FILL_RECORD.SOURCE,
                            FILL_RECORD.PROVIDER, FILL_RECORD.SOURCE_TRADE_KEY).doNothing().execute();
        } catch (org.springframework.dao.DataAccessException
                | org.jooq.exception.DataAccessException failure) {
            // A failed PostgreSQL transaction cannot be queried for the winning row here.
            // Only these two known Fill identity constraints are business conflicts.
            if (fillIdentityViolation(failure))
                throw new FillConflictException("conflicting immutable Fill identity");
            throw failure;
        }
        return canonical(byIdentity(f.identity()).orElseThrow(), f);
    }

    private static boolean fillIdentityViolation(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                String detail = sql.getMessage();
                return detail != null && (detail.contains("\"fill_record_pkey\"")
                        || detail.contains("\"fill_source_identity_uq\""));
            }
        }
        return false;
    }

    private static Fill canonical(Fill saved, Fill incoming) {
        if (!saved.identity().equals(incoming.identity())
                || !saved.executionRequestId().equals(incoming.executionRequestId())
                || !saved.tradingIntentId().equals(incoming.tradingIntentId())
                || !saved.portfolioId().equals(incoming.portfolioId())
                || !saved.positionId().equals(incoming.positionId())
                || !saved.strategyVersionId().equals(incoming.strategyVersionId())
                || !saved.clientOrderId().equals(incoming.clientOrderId())
                || !Objects.equals(saved.exchangeTradeId(), incoming.exchangeTradeId())
                || !saved.symbol().equals(incoming.symbol()) || saved.side() != incoming.side()
                || saved.executionMode() != incoming.executionMode()
                || !same(saved.quantity(), incoming.quantity()) || !same(saved.price(), incoming.price())
                || !same(saved.quoteAmount(), incoming.quoteAmount())
                || !same(saved.fee().amount(), incoming.fee().amount())
                || !saved.fee().asset().equals(incoming.fee().asset())
                || !saved.fee().accountingCurrency().equals(incoming.fee().accountingCurrency())
                || !same(saved.fee().quoteValue(), incoming.fee().quoteValue())
                || saved.fee().status() != incoming.fee().status()
                || !same(saved.fee().conversionRate(), incoming.fee().conversionRate())
                || !Objects.equals(saved.fee().conversionSource(), incoming.fee().conversionSource())
                || !Objects.equals(saved.fee().conversionTime(), incoming.fee().conversionTime())
                || !saved.executedAt().equals(incoming.executedAt()))
            throw new FillConflictException("conflicting immutable Fill identity or facts");
        // receivedAt and fillId are local first-seen facts. A proven source replay
        // returns the original values rather than rewriting either one.
        return saved;
    }
    private static boolean same(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }
    @Override public Optional<Fill> byId(UUID id) {
        return Optional.ofNullable(dsl.selectFrom(FILL_RECORD).where(FILL_RECORD.ID.eq(id)).fetchOne()).map(this::domain);
    }
    @Override public Optional<Fill> byIdentity(FillIdentity id) {
        return Optional.ofNullable(dsl.selectFrom(FILL_RECORD)
                .where(FILL_RECORD.ORDER_ID.eq(id.orderId()))
                .and(FILL_RECORD.SOURCE.eq(id.source().name()))
                .and(FILL_RECORD.PROVIDER.eq(id.provider()))
                .and(FILL_RECORD.SOURCE_TRADE_KEY.eq(id.sourceTradeKey())).fetchOne()).map(this::domain);
    }
    @Override public List<Fill> byOrder(UUID portfolioId, UUID orderId, int limit) {
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("Fill query limit out of range");
        return dsl.selectFrom(FILL_RECORD).where(FILL_RECORD.PORTFOLIO_ID.eq(portfolioId))
                .and(FILL_RECORD.ORDER_ID.eq(orderId))
                .orderBy(FILL_RECORD.EXECUTED_AT, FILL_RECORD.ID).limit(limit).fetch(this::domain);
    }
    private Fill domain(FillRecordRecord r) {
        var fee = new FeeFact(r.getFeeAmount(), r.getFeeAsset(), r.getAccountingCurrency(),
                r.getFeeQuoteValue(), FeeConversionStatus.valueOf(r.getFeeConversionStatus()),
                r.getFeeConversionRate(), r.getFeeConversionSource(), instant(r.getFeeConversionTime()));
        return new Fill(r.getId(), new FillIdentity(r.getOrderId(), FillSource.valueOf(r.getSource()),
                r.getProvider(), r.getSourceTradeKey()), r.getExecutionRequestId(),
                r.getTradingIntentId(), r.getPortfolioId(), r.getPositionId(), r.getStrategyVersionId(),
                r.getClientOrderId(), r.getExchangeTradeId(), r.getSymbol(),
                ExecutionSide.valueOf(r.getSide()), ExecutionMode.valueOf(r.getExecutionMode()),
                r.getQuantity(), r.getPrice(), r.getQuoteAmount(), fee,
                r.getExecutedAt().toInstant(), r.getReceivedAt().toInstant());
    }
    private static OffsetDateTime at(Instant time) { return time == null ? null : time.atOffset(ZoneOffset.UTC); }
    private static Instant instant(OffsetDateTime time) { return time == null ? null : time.toInstant(); }
}
