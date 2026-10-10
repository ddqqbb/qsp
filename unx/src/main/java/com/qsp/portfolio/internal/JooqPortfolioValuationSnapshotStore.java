package com.qsp.portfolio.internal;

import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.application.PortfolioValuationSnapshotStore;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;
import tools.jackson.databind.json.JsonMapper;

/** JSON is a complete typed evidence document; explicit columns guard unavailable amounts. */
public final class JooqPortfolioValuationSnapshotStore implements PortfolioValuationSnapshotStore {
    private static final JsonMapper JSON = new JsonMapper();
    private final DSLContext dsl;

    public JooqPortfolioValuationSnapshotStore(DSLContext dsl) {
        this.dsl = Objects.requireNonNull(dsl);
    }

    @Override public PortfolioValuationResult save(PortfolioValuationResult result) {
        Objects.requireNonNull(result);
        String payload = JSON.writeValueAsString(result);
        // The first capture time is observational metadata, not a mutable business revision.
        String semantic = JSON.writeValueAsString(new PortfolioValuationResult(
                result.request(), null, result.portfolioRevision(), result.ledgerPortfolio(),
                result.completeMemberCount(),
                result.positions(), result.financialReadiness(), result.marketValuationReadiness(),
                result.portfolioAggregationReadiness(), result.runProof(), result.tradeAuditReasons(),
                result.realizedPnL(), result.unrealizedPnL(),
                result.totalPnL(), result.costBasisCapital(), result.equity(), result.capitalUtilization()));
        String hash = hash(semantic);
        var request = result.request();
        int inserted = dsl.execute("""
                INSERT INTO portfolio_valuation_evidence
                (snapshot_id, portfolio_id, valuation_kind, execution_mode, run_scope,
                 run_identity, market_interval, valuation_as_of, ledger_captured_at,
                 portfolio_revision, complete_member_count, content_hash,
                 financial_status, market_status, aggregation_status, realized_pnl,
                 unrealized_pnl, total_pnl, cost_basis_capital, equity,
                 capital_utilization, evidence_json)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?::timestamptz, ?::timestamptz,
                        ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb)
                ON CONFLICT (snapshot_id) DO NOTHING
                """, request.snapshotId(), request.portfolioId(), request.kind().name(),
                request.executionMode(), request.runScope(), request.runIdentity(),
                request.marketInterval(), at(request.valuationAsOf()), at(result.ledgerCapturedAt()),
                result.portfolioRevision() < 0 ? null : result.portfolioRevision(),
                result.completeMemberCount(), hash,
                result.financialReadiness().status().name(),
                result.marketValuationReadiness().status().name(),
                result.portfolioAggregationReadiness().status().name(),
                result.realizedPnL(), result.unrealizedPnL(), result.totalPnL(),
                result.costBasisCapital(), result.equity(), result.capitalUtilization(), payload);
        if (inserted == 1) return result;
        Record prior = dsl.fetchOne("SELECT * FROM portfolio_valuation_evidence "
                + "WHERE snapshot_id = ?", request.snapshotId());
        if (prior == null) throw new IllegalStateException("concurrent snapshot not visible in read boundary");
        if (!hash.equals(prior.get("content_hash", String.class)))
            throw new IllegalStateException("valuation snapshot identity conflicts with prior content");
        return decode(prior);
    }

    @Override public Optional<PortfolioValuationResult> byId(UUID snapshotId) {
        Objects.requireNonNull(snapshotId);
        return Optional.ofNullable(dsl.fetchOne("SELECT * FROM "
                + "portfolio_valuation_evidence WHERE snapshot_id = ?", snapshotId))
                .map(JooqPortfolioValuationSnapshotStore::decode);
    }

    private static PortfolioValuationResult decode(Record row) {
        String json = row.get("evidence_json", org.jooq.JSONB.class).data();
        PortfolioValuationResult value = JSON.readValue(json, PortfolioValuationResult.class);
        String semantic = JSON.writeValueAsString(new PortfolioValuationResult(
                value.request(), null, value.portfolioRevision(), value.ledgerPortfolio(),
                value.completeMemberCount(),
                value.positions(), value.financialReadiness(), value.marketValuationReadiness(),
                value.portfolioAggregationReadiness(), value.runProof(), value.tradeAuditReasons(),
                value.realizedPnL(), value.unrealizedPnL(),
                value.totalPnL(), value.costBasisCapital(), value.equity(), value.capitalUtilization()));
        if (!hash(semantic).equals(row.get("content_hash", String.class)))
            throw new IllegalStateException("persisted valuation evidence hash mismatch");
        var request = value.request();
        if (!request.snapshotId().equals(row.get("snapshot_id", UUID.class))
                || !request.portfolioId().equals(row.get("portfolio_id", UUID.class))
                || !request.kind().name().equals(row.get("valuation_kind", String.class))
                || !request.executionMode().equals(row.get("execution_mode", String.class))
                || !request.runScope().equals(row.get("run_scope", String.class))
                || !request.runIdentity().equals(row.get("run_identity", String.class))
                || !request.marketInterval().equals(row.get("market_interval", String.class))
                || !request.valuationAsOf().equals(row.get("valuation_as_of", OffsetDateTime.class).toInstant())
                || !Objects.equals(value.ledgerCapturedAt(),
                        row.get("ledger_captured_at", OffsetDateTime.class) == null ? null
                        : row.get("ledger_captured_at", OffsetDateTime.class).toInstant())
                || !Objects.equals(value.portfolioRevision() < 0 ? null : value.portfolioRevision(),
                        row.get("portfolio_revision", Long.class))
                || value.completeMemberCount() != row.get("complete_member_count", Integer.class)
                || !value.financialReadiness().status().name().equals(row.get("financial_status", String.class))
                || !value.marketValuationReadiness().status().name().equals(row.get("market_status", String.class))
                || !value.portfolioAggregationReadiness().status().name()
                        .equals(row.get("aggregation_status", String.class))
                || !amount(value.realizedPnL(), row.get("realized_pnl", java.math.BigDecimal.class))
                || !amount(value.unrealizedPnL(), row.get("unrealized_pnl", java.math.BigDecimal.class))
                || !amount(value.totalPnL(), row.get("total_pnl", java.math.BigDecimal.class))
                || !amount(value.costBasisCapital(), row.get("cost_basis_capital", java.math.BigDecimal.class))
                || !amount(value.equity(), row.get("equity", java.math.BigDecimal.class))
                || !amount(value.capitalUtilization(), row.get("capital_utilization", java.math.BigDecimal.class)))
            throw new IllegalStateException("persisted valuation metadata does not match evidence");
        return value;
    }

    private static boolean amount(java.math.BigDecimal expected, java.math.BigDecimal stored) {
        return expected == null ? stored == null : stored != null && expected.compareTo(stored) == 0;
    }

    private static String at(java.time.Instant time) {
        return time == null ? null : OffsetDateTime.ofInstant(time, ZoneOffset.UTC).toString();
    }

    private static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
