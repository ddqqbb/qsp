package com.qsp.market.internal.persistence;

import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.market.application.MarketValuationPriceRepository;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;

/** A single PostgreSQL statement selects the price and its historical quality blockers. */
public final class JooqMarketValuationPriceRepository implements MarketValuationPriceRepository {
    static final int MAX_ASOF_CLOSED_HISTORY_FACTS = 4096;
    // Materialization makes the ordered N+1 raw fact limit precede every candidate, window and conflict read.
    static final String PRICE_SQL = """
            WITH raw_history AS MATERIALIZED (
                SELECT q.id, q.symbol, q.interval, q.source, q.open_time, q.close_time,
                       q.close_price, q.first_accepted_closed_at,
                       pg_xact_commit_timestamp(q.xmin) AS committed_at
                FROM market_kline q
                WHERE q.symbol = ? AND q.interval = ? AND q.state = 'CLOSED'
                  AND q.close_time <= ?::timestamptz
                  AND (q.first_accepted_closed_at IS NULL
                       OR (q.first_accepted_closed_at <= ?::timestamptz
                           AND (pg_xact_commit_timestamp(q.xmin) IS NULL
                                OR pg_xact_commit_timestamp(q.xmin) <= ?::timestamptz)))
                ORDER BY q.open_time ASC, q.id ASC
                LIMIT ?
            ), candidate AS (
                SELECT q.* FROM raw_history q
                WHERE q.source = 'BINANCE' AND q.open_time < q.close_time
                  AND q.first_accepted_closed_at IS NOT NULL AND q.committed_at IS NOT NULL
                ORDER BY q.open_time DESC, q.id DESC LIMIT 1
            ), history AS (
                SELECT q.id, q.source, q.open_time, q.close_time, q.first_accepted_closed_at,
                       q.committed_at,
                       LAG(q.open_time) OVER (ORDER BY q.open_time, q.id) AS prior_open_time
                FROM raw_history q
            )
            SELECT k.*, (SELECT COUNT(*) FROM raw_history) AS history_count,
                   EXISTS (SELECT 1 FROM history h
                           WHERE h.first_accepted_closed_at IS NULL) AS unproven_history,
                   EXISTS (SELECT 1 FROM history h
                           WHERE h.committed_at IS NULL) AS uncertain_commit,
                   EXISTS (SELECT 1 FROM history h
                           WHERE h.source <> 'BINANCE') AS uncertain_source,
                   EXISTS (SELECT 1 FROM history h
                           WHERE h.open_time >= h.close_time
                              OR MOD(EXTRACT(EPOCH FROM h.open_time), ?) <> 0
                              OR (h.prior_open_time IS NOT NULL
                                  AND h.open_time <> h.prior_open_time + (? * INTERVAL '1 second'))
                   ) AS historical_gap,
                   EXISTS (SELECT 1 FROM history h
                           JOIN market_kline_closed_conflict c ON c.kline_id = h.id
                           WHERE c.observed_at <= ?::timestamptz
                             AND (pg_xact_commit_timestamp(c.xmin) IS NULL
                                  OR pg_xact_commit_timestamp(c.xmin) <= ?::timestamptz)
                   ) AS closed_conflict
            FROM (SELECT 1) one LEFT JOIN candidate k ON TRUE
            """;
    private final DSLContext dsl;

    public JooqMarketValuationPriceRepository(DSLContext dsl) {
        this.dsl = Objects.requireNonNull(dsl);
    }

    @Override
    public ValuationPriceEvidence priceAt(ValuationPriceRequest request) {
        Objects.requireNonNull(request);
        var symbol = new MarketSymbol(request.symbol());
        var interval = MarketInterval.fromExternalValue(request.interval());
        var canonical = new ValuationPriceRequest(symbol.value(), interval.externalValue(), request.valuationAsOf());

        // xmin's commit timestamp is required to prove that this transaction was visible at asOf.
        // PostgreSQL disables commit tracking by default; in that case historical qualification is unavailable.
        if (!"on".equals(dsl.fetchValue("SHOW track_commit_timestamp", String.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.COMMIT_PROVENANCE_UNAVAILABLE);
        }
        OffsetDateTime asOf = MarketKlineRecordMapper.at(canonical.valuationAsOf());
        Record row = dsl.fetchOne(PRICE_SQL, symbol.value(), interval.externalValue(), asOf, asOf, asOf,
                MAX_ASOF_CLOSED_HISTORY_FACTS + 1,
                interval.duration().getSeconds(), interval.duration().getSeconds(), asOf, asOf);
        if (row.get("history_count", Long.class) > MAX_ASOF_CLOSED_HISTORY_FACTS) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED);
        }
        if (Boolean.TRUE.equals(row.get("unproven_history", Boolean.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.UNPROVEN_HISTORY);
        }
        if (Boolean.TRUE.equals(row.get("uncertain_commit", Boolean.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.COMMIT_PROVENANCE_UNAVAILABLE);
        }
        if (Boolean.TRUE.equals(row.get("uncertain_source", Boolean.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE);
        }
        if (Boolean.TRUE.equals(row.get("closed_conflict", Boolean.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.CLOSED_CONFLICT);
        }
        if (Boolean.TRUE.equals(row.get("historical_gap", Boolean.class))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY);
        }
        if (row.get("id", UUID.class) == null) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED);
        }
        Instant open = row.get("open_time", OffsetDateTime.class).toInstant();
        // The price covers only its own candle and the interval until the next close is expected.
        // A missing subsequent CLOSED interval is a gap, never an implied carry-forward price.
        if (!canonical.valuationAsOf().isBefore(open.plus(interval.duration()).plus(interval.duration()))) {
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.GAP_OR_STALE_BOUNDARY);
        }
        return ValuationPriceEvidence.qualified(canonical, new ValuationPriceEvidence.PriceFact(
                row.get("id", UUID.class), row.get("symbol", String.class), row.get("interval", String.class),
                row.get("source", String.class), open, row.get("close_time", OffsetDateTime.class).toInstant(),
                row.get("close_price", BigDecimal.class),
                row.get("first_accepted_closed_at", OffsetDateTime.class).toInstant(),
                row.get("committed_at", OffsetDateTime.class).toInstant(), canonical.valuationAsOf()));
    }
}
