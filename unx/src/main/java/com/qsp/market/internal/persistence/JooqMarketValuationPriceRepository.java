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
        Record row = dsl.fetchOne("""
                WITH candidate AS (
                    SELECT k.id, k.symbol, k.interval, k.source, k.open_time, k.close_time,
                           k.close_price, k.first_accepted_closed_at,
                           pg_xact_commit_timestamp(k.xmin) AS committed_at
                    FROM market_kline k
                    WHERE k.symbol = ? AND k.interval = ? AND k.state = 'CLOSED'
                      AND k.source = 'BINANCE' AND k.open_time < k.close_time
                      AND k.close_time <= ?::timestamptz AND k.first_accepted_closed_at <= ?::timestamptz
                      AND pg_xact_commit_timestamp(k.xmin) <= ?::timestamptz
                    ORDER BY k.open_time DESC, k.id DESC LIMIT 1
                ), history AS (
                    SELECT q.id, q.source, q.open_time, q.close_time, q.first_accepted_closed_at,
                           pg_xact_commit_timestamp(q.xmin) AS committed_at,
                           LAG(q.open_time) OVER (ORDER BY q.open_time, q.id) AS prior_open_time
                    FROM market_kline q JOIN candidate k
                      ON q.symbol = k.symbol AND q.interval = k.interval
                    WHERE q.state = 'CLOSED' AND q.close_time <= ?::timestamptz
                      AND (q.first_accepted_closed_at IS NULL
                           OR q.first_accepted_closed_at <= ?::timestamptz)
                      AND (pg_xact_commit_timestamp(q.xmin) IS NULL
                           OR pg_xact_commit_timestamp(q.xmin) <= ?::timestamptz)
                )
                SELECT k.*,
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
                FROM candidate k
                """, symbol.value(), interval.externalValue(), asOf, asOf, asOf,
                asOf, asOf, asOf, interval.duration().getSeconds(), interval.duration().getSeconds(), asOf, asOf);
        if (row == null) {
            Boolean unproven = dsl.fetchOne("SELECT EXISTS (SELECT 1 FROM market_kline "
                    + "WHERE symbol = ? AND interval = ? AND state = 'CLOSED' "
                    + "AND close_time <= ?::timestamptz AND first_accepted_closed_at IS NULL)",
                    symbol.value(), interval.externalValue(), asOf).get(0, Boolean.class);
            if (Boolean.TRUE.equals(unproven)) {
                return ValuationPriceEvidence.unavailable(canonical,
                        ValuationPriceEvidence.Reason.UNPROVEN_HISTORY);
            }
            Boolean noCommit = dsl.fetchOne("SELECT EXISTS (SELECT 1 FROM market_kline "
                    + "WHERE symbol = ? AND interval = ? AND state = 'CLOSED' "
                    + "AND close_time <= ?::timestamptz AND first_accepted_closed_at <= ?::timestamptz "
                    + "AND pg_xact_commit_timestamp(xmin) IS NULL)",
                    symbol.value(), interval.externalValue(), asOf, asOf).get(0, Boolean.class);
            if (Boolean.TRUE.equals(noCommit)) {
                return ValuationPriceEvidence.unavailable(canonical,
                        ValuationPriceEvidence.Reason.COMMIT_PROVENANCE_UNAVAILABLE);
            }
            Boolean unknown = dsl.fetchOne("SELECT EXISTS (SELECT 1 FROM market_kline "
                    + "WHERE symbol = ? AND interval = ? AND state = 'CLOSED' "
                    + "AND close_time <= ?::timestamptz AND source <> 'BINANCE')",
                    symbol.value(), interval.externalValue(), asOf).get(0, Boolean.class);
            if (Boolean.TRUE.equals(unknown)) {
                return ValuationPriceEvidence.unavailable(canonical,
                        ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE);
            }
            return ValuationPriceEvidence.unavailable(canonical,
                    ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED);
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
