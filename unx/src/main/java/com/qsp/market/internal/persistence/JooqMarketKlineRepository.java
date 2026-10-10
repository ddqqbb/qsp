package com.qsp.market.internal.persistence;

import static com.qsp.infrastructure.jooq.generated.tables.MarketKline.MARKET_KLINE;
import static com.qsp.infrastructure.jooq.generated.tables.MarketKlineClosedConflict.MARKET_KLINE_CLOSED_CONFLICT;
import static com.qsp.market.internal.persistence.MarketKlineRecordMapper.at;

import com.qsp.common.time.QspClock;
import com.qsp.infrastructure.jooq.generated.tables.records.MarketKlineRecord;
import com.qsp.market.application.KlineWriteResult;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketKlineWrite;
import com.qsp.market.application.MarketMetricRecorder;
import com.qsp.market.application.MarketPersistenceException;
import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.ClosedKlineFacts;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionTemplate;

/** PostgreSQL is the concurrency authority for each natural Kline key. */
public final class JooqMarketKlineRepository implements MarketKlineRepository {
    private final DSLContext dsl;
    private final TransactionTemplate transaction;
    private final QspClock clock;
    private final MeterRegistry meters;

    public JooqMarketKlineRepository(DSLContext dsl, PlatformTransactionManager manager,
            QspClock clock, MeterRegistry meters) {
        this.dsl = Objects.requireNonNull(dsl);
        this.transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        this.clock = Objects.requireNonNull(clock);
        this.meters = Objects.requireNonNull(meters);
        for (String operation : List.of("market.kline.write", "market.kline.findByKey",
                "market.kline.latestClosed", "market.kline.closedRange")) {
            MarketMetricRecorder.register("qsp.db.operation", () -> meters.timer("qsp.db.operation",
                    "operationName", operation));
        }
    }

    private static <T> T safe(Supplier<T> action) {
        try {
            return action.get();
        } catch (DataAccessException | org.springframework.dao.DataAccessException
                | TransactionException exception) {
            throw new MarketPersistenceException(exception);
        }
    }

    @Override
    public Optional<MarketKline> findByKey(KlineKey key) {
        Objects.requireNonNull(key);
        return safe(() -> MarketMetricRecorder.timed(() -> Optional.ofNullable(dsl.selectFrom(MARKET_KLINE)
                .where(MARKET_KLINE.SYMBOL.eq(key.symbol().value()))
                .and(MARKET_KLINE.INTERVAL.eq(key.interval().externalValue()))
                .and(MARKET_KLINE.OPEN_TIME.eq(at(key.openTime())))
                .fetchOne()).map(MarketKlineRecordMapper::fromRecord),
                meters, "qsp.db.operation", "operationName", "market.kline.findByKey"));
    }

    @Override
    public KlineWriteResult write(MarketKlineWrite command) {
        Objects.requireNonNull(command);
        return safe(() -> MarketMetricRecorder.timed(() -> transaction.execute(status -> writeLocked(command)),
                meters, "qsp.db.operation", "operationName", "market.kline.write"));
    }

    private KlineWriteResult writeLocked(MarketKlineWrite command) {
        MarketKline incoming = command.kline();
        var candidate = MarketKlineRecordMapper.forInsert(dsl.newRecord(MARKET_KLINE), command, clock.now());
        // DO NOTHING waits for an uncommitted competing natural-key insert. Once it returns,
        // the following READ COMMITTED statement can lock the committed winner.
        int inserted = dsl.insertInto(MARKET_KLINE).set(candidate)
                .onConflict(MARKET_KLINE.SYMBOL, MARKET_KLINE.INTERVAL, MARKET_KLINE.OPEN_TIME)
                .doNothing().execute();
        if (inserted == 1) {
            return result(incoming, null, incoming.state() == KlineState.CLOSED
                    ? KlineWriteResult.Outcome.INSERTED_CLOSED : KlineWriteResult.Outcome.INSERTED_OPEN);
        }
        MarketKlineRecord row = dsl.selectFrom(MARKET_KLINE)
                .where(MARKET_KLINE.SYMBOL.eq(incoming.symbol().value()))
                .and(MARKET_KLINE.INTERVAL.eq(incoming.interval().externalValue()))
                .and(MARKET_KLINE.OPEN_TIME.eq(at(incoming.openTime())))
                .forUpdate().fetchOne();
        if (row == null) {
            throw new IllegalStateException("Natural-key row disappeared during Kline write");
        }
        MarketKline stored = MarketKlineRecordMapper.fromRecord(row);
        if (stored.state() == KlineState.CLOSED) {
            if (incoming.state() == KlineState.OPEN) {
                return result(incoming, KlineState.CLOSED, KlineWriteResult.Outcome.OPEN_AFTER_CLOSED);
            }
            if (ClosedKlineFacts.same(stored, incoming) && MarketKlineRecordMapper.source(row) == command.source()) {
                return result(incoming, KlineState.CLOSED, KlineWriteResult.Outcome.DUPLICATE_CLOSED);
            }
            dsl.insertInto(MARKET_KLINE_CLOSED_CONFLICT)
                    .set(MARKET_KLINE_CLOSED_CONFLICT.KLINE_ID, row.getId())
                    .onConflict(MARKET_KLINE_CLOSED_CONFLICT.KLINE_ID).doNothing().execute();
            return result(incoming, KlineState.CLOSED, KlineWriteResult.Outcome.CLOSED_CONFLICT);
        }
        if (incoming.state() == KlineState.CLOSED) {
            update(row, command, true);
            return result(incoming, KlineState.OPEN, KlineWriteResult.Outcome.CLOSED_OPEN);
        }
        if (olderOpen(stored, incoming)) {
            return result(incoming, KlineState.OPEN, KlineWriteResult.Outcome.STALE_OPEN);
        }
        if (ClosedKlineFacts.same(stored, incoming) && Objects.equals(stored.sourceEventTime(), incoming.sourceEventTime())
                && MarketKlineRecordMapper.source(row) == command.source()) {
            return result(incoming, KlineState.OPEN, KlineWriteResult.Outcome.DUPLICATE_OPEN);
        }
        update(row, command, false);
        return result(incoming, KlineState.OPEN, KlineWriteResult.Outcome.UPDATED_OPEN);
    }

    private void update(MarketKlineRecord row, MarketKlineWrite command, boolean close) {
        MarketKline kline = command.kline();
        Instant now = clock.now();
        var update = dsl.update(MARKET_KLINE)
                .set(MARKET_KLINE.CLOSE_TIME, at(kline.closeTime()))
                .set(MARKET_KLINE.OPEN_PRICE, kline.openPrice())
                .set(MARKET_KLINE.HIGH_PRICE, kline.highPrice())
                .set(MARKET_KLINE.LOW_PRICE, kline.lowPrice())
                .set(MARKET_KLINE.CLOSE_PRICE, kline.closePrice())
                .set(MARKET_KLINE.BASE_VOLUME, kline.baseVolume())
                .set(MARKET_KLINE.QUOTE_VOLUME, kline.quoteVolume())
                .set(MARKET_KLINE.TRADE_COUNT, kline.tradeCount())
                .set(MARKET_KLINE.TAKER_BUY_BASE_VOLUME, kline.takerBuyBaseVolume())
                .set(MARKET_KLINE.TAKER_BUY_QUOTE_VOLUME, kline.takerBuyQuoteVolume())
                .set(MARKET_KLINE.STATE, kline.state().name())
                .set(MARKET_KLINE.SOURCE, command.source().name())
                .set(MARKET_KLINE.SOURCE_EVENT_TIME, at(kline.sourceEventTime() == null && !close
                        ? row.getSourceEventTime() == null ? null : row.getSourceEventTime().toInstant()
                        : kline.sourceEventTime()))
                .set(MARKET_KLINE.LAST_RECEIVED_AT, at(command.receivedAt().isAfter(
                        row.getLastReceivedAt().toInstant()) ? command.receivedAt()
                        : row.getLastReceivedAt().toInstant()))
                .set(MARKET_KLINE.UPDATED_AT, at(now));
        if (close) {
            update.set(MARKET_KLINE.CLOSED_AT, at(now));
        }
        int affected = update.where(MARKET_KLINE.ID.eq(row.getId()))
                .and(MARKET_KLINE.STATE.eq("OPEN")).execute();
        if (affected != 1) {
            throw new IllegalStateException("Locked OPEN row was not updated");
        }
    }

    private static KlineWriteResult result(MarketKline incoming, KlineState previous,
            KlineWriteResult.Outcome outcome) {
        KlineState current = switch (outcome) {
            case INSERTED_CLOSED, CLOSED_OPEN, DUPLICATE_CLOSED, OPEN_AFTER_CLOSED, CLOSED_CONFLICT -> KlineState.CLOSED;
            default -> KlineState.OPEN;
        };
        return new KlineWriteResult(incoming.key(), previous, current, outcome);
    }

    private static boolean olderOpen(MarketKline stored, MarketKline incoming) {
        if (stored.sourceEventTime() != null && incoming.sourceEventTime() != null
                && incoming.sourceEventTime().isBefore(stored.sourceEventTime())) {
            return true;
        }
        return incoming.tradeCount() < stored.tradeCount()
                || incoming.baseVolume().compareTo(stored.baseVolume()) < 0
                || incoming.quoteVolume().compareTo(stored.quoteVolume()) < 0
                || incoming.takerBuyBaseVolume().compareTo(stored.takerBuyBaseVolume()) < 0
                || incoming.takerBuyQuoteVolume().compareTo(stored.takerBuyQuoteVolume()) < 0
                || incoming.highPrice().compareTo(stored.highPrice()) < 0
                || incoming.lowPrice().compareTo(stored.lowPrice()) > 0;
    }

    @Override
    public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
        Objects.requireNonNull(symbol);
        Objects.requireNonNull(interval);
        return safe(() -> MarketMetricRecorder.timed(() -> Optional.ofNullable(dsl.selectFrom(MARKET_KLINE)
                .where(MARKET_KLINE.SYMBOL.eq(symbol.value()))
                .and(MARKET_KLINE.INTERVAL.eq(interval.externalValue()))
                .and(MARKET_KLINE.STATE.eq("CLOSED"))
                .orderBy(MARKET_KLINE.OPEN_TIME.desc()).limit(1).fetchOne())
                .map(MarketKlineRecordMapper::fromRecord),
                meters, "qsp.db.operation", "operationName", "market.kline.latestClosed"));
    }

    @Override
    public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
            Instant fromInclusive, Instant toExclusive, Instant afterOpenTime, int limit) {
        Objects.requireNonNull(symbol);
        Objects.requireNonNull(interval);
        Objects.requireNonNull(fromInclusive);
        Objects.requireNonNull(toExclusive);
        if (!fromInclusive.isBefore(toExclusive) || limit < 1 || limit > 201) {
            throw new IllegalArgumentException("Invalid bounded Kline range");
        }
        return safe(() -> MarketMetricRecorder.timed(() -> dsl.selectFrom(MARKET_KLINE)
                .where(MARKET_KLINE.SYMBOL.eq(symbol.value()))
                .and(MARKET_KLINE.INTERVAL.eq(interval.externalValue()))
                .and(MARKET_KLINE.STATE.eq("CLOSED"))
                .and(MARKET_KLINE.OPEN_TIME.ge(at(fromInclusive)))
                .and(MARKET_KLINE.OPEN_TIME.lt(at(toExclusive)))
                .and(afterOpenTime == null ? org.jooq.impl.DSL.trueCondition()
                        : MARKET_KLINE.OPEN_TIME.gt(at(afterOpenTime)))
                .orderBy(MARKET_KLINE.OPEN_TIME.asc()).limit(limit)
                .fetch(MarketKlineRecordMapper::fromRecord),
                meters, "qsp.db.operation", "operationName", "market.kline.closedRange"));
    }
}
