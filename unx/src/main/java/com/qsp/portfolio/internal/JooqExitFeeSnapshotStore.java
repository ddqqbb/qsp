package com.qsp.portfolio.internal;

import com.qsp.portfolio.api.ExitFeeEstimateRequest;
import com.qsp.portfolio.api.ExitFeeRevocationProof;
import com.qsp.portfolio.api.ExitFeeSnapshotFreezes.FreezeResult;
import com.qsp.portfolio.api.ExitFeeSnapshotTerms;
import com.qsp.portfolio.application.ExitFeeSnapshotStore;
import com.qsp.portfolio.application.ExitFeeSnapshotHash;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.jooq.DSLContext;
import org.jooq.Record;

/** PostgreSQL owns frozen/observed times and rejects every later mutation of B04 evidence. */
public final class JooqExitFeeSnapshotStore implements ExitFeeSnapshotStore {
    private final DSLContext dsl;

    public JooqExitFeeSnapshotStore(DSLContext dsl) {
        this.dsl = Objects.requireNonNull(dsl);
    }

    @Override public FreezeResult freeze(ExitFeeSnapshotTerms t, String hash) {
        int inserted = dsl.execute("""
                INSERT INTO portfolio_exit_fee_snapshot (
                    snapshot_id, policy_id, version, content_hash, issuer_id, source_owner,
                    source_fact_id, issuance_proof_id, capture_id, execution_mode, run_scope,
                    run_identity, strategy_version_id, symbol, side, quote_currency,
                    accounting_currency, fee_asset, fee_model, quote_fee_rate, effective_from,
                    effective_to, issued_at, source_captured_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                        ?::timestamptz, ?::timestamptz, ?::timestamptz, ?::timestamptz)
                ON CONFLICT DO NOTHING
                """, t.snapshotId(), t.policyId(), t.version(), hash, t.issuerId(), t.sourceOwner(),
                t.sourceFactId(), t.issuanceProofId(), t.captureId(), t.executionMode(), t.runScope(),
                t.runIdentity(), t.strategyVersionId(), t.symbol(), t.side(), t.quoteCurrency(),
                t.accountingCurrency(), t.feeAsset(), t.feeModel(), t.quoteFeeRate(),
                at(t.effectiveFrom()), at(t.effectiveTo()), at(t.issuedAt()), at(t.sourceCapturedAt()));
        if (inserted == 1) return new FreezeResult(FreezeResult.Status.FROZEN, t.snapshotId());
        Record existing = dsl.fetchOne("""
                SELECT snapshot_id, content_hash, source_fact_id
                FROM portfolio_exit_fee_snapshot
                WHERE snapshot_id = ? OR source_fact_id = ?
                   OR (execution_mode = ? AND run_scope = ? AND run_identity = ?
                       AND strategy_version_id IS NOT DISTINCT FROM ?::uuid
                       AND symbol = ? AND policy_id = ? AND version = ?)
                ORDER BY snapshot_id LIMIT 1
                """, t.snapshotId(), t.sourceFactId(), t.executionMode(), t.runScope(),
                t.runIdentity(), t.strategyVersionId(), t.symbol(), t.policyId(), t.version());
        if (existing == null) throw new IllegalStateException("fee freeze conflict has no durable winner");
        UUID existingId = existing.get("snapshot_id", UUID.class);
        if (existingId.equals(t.snapshotId()) && existing.get("source_fact_id", UUID.class).equals(t.sourceFactId())
                && existing.get("content_hash", String.class).equals(hash))
            return new FreezeResult(FreezeResult.Status.IDEMPOTENT, existingId);
        dsl.execute("""
                INSERT INTO portfolio_exit_fee_conflict
                    (snapshot_id, attempted_source_fact_id, attempted_content_hash)
                VALUES (?, ?, ?) ON CONFLICT DO NOTHING
                """, existingId, t.sourceFactId(), hash);
        return new FreezeResult(FreezeResult.Status.CONFLICT, existingId);
    }

    @Override public FreezeResult revoke(ExitFeeRevocationProof proof, ExitFeeSnapshotTerms original) {
        // This row lock makes competing withdrawals of one immutable target serialize.
        Record snapshot = dsl.fetchOne("SELECT * FROM portfolio_exit_fee_snapshot WHERE snapshot_id = ? FOR UPDATE",
                proof.snapshotId());
        if (snapshot == null) return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        ExitFeeSnapshotTerms persisted = terms(snapshot);
        String persistedHash = snapshot.get("content_hash", String.class);
        if (!persisted.snapshotId().equals(original.snapshotId())
                || !persistedHash.equals(ExitFeeSnapshotHash.of(original))
                || !persistedHash.equals(ExitFeeSnapshotHash.of(persisted))
                || !persistedHash.equals(proof.originalContentHash())
                || !persisted.snapshotId().equals(proof.snapshotId())
                || !persisted.sourceFactId().equals(proof.originalSourceFactId())
                || !persisted.issuerId().equals(proof.issuerId())
                || !persisted.issuanceProofId().equals(proof.originalIssuanceProofId()))
            return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        FreezeResult existing = priorRevocation(proof);
        if (existing != null) return existing;
        int inserted = dsl.execute("""
                INSERT INTO portfolio_exit_fee_revocation
                    (revocation_id, snapshot_id, source_fact_id, issuance_proof_id,
                     issuer_id, original_source_fact_id, original_issuance_proof_id,
                     original_content_hash, issued_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?::timestamptz) ON CONFLICT DO NOTHING
                """, proof.revocationId(), proof.snapshotId(), proof.sourceFactId(),
                proof.issuanceProofId(), proof.issuerId(), proof.originalSourceFactId(),
                proof.originalIssuanceProofId(), proof.originalContentHash(), at(proof.issuedAt()));
        if (inserted == 1) return new FreezeResult(FreezeResult.Status.REVOKED, proof.snapshotId());
        FreezeResult raced = priorRevocation(proof);
        if (raced != null) return raced;
        throw new IllegalStateException("exit fee revocation collision has no durable prior fact");
    }

    private FreezeResult priorRevocation(ExitFeeRevocationProof proof) {
        Record prior = dsl.fetchOne("""
                SELECT revocation_id, snapshot_id, source_fact_id, issuance_proof_id,
                       issuer_id, original_source_fact_id, original_issuance_proof_id,
                       original_content_hash, issued_at
                FROM portfolio_exit_fee_revocation
                WHERE snapshot_id = ? OR revocation_id = ? OR source_fact_id = ?
                ORDER BY revocation_id LIMIT 1
                """, proof.snapshotId(), proof.revocationId(), proof.sourceFactId());
        if (prior == null) return null;
        if (proof.revocationId().equals(prior.get("revocation_id", UUID.class))
                && proof.snapshotId().equals(prior.get("snapshot_id", UUID.class))
                && proof.sourceFactId().equals(prior.get("source_fact_id", UUID.class))
                && proof.issuanceProofId().equals(prior.get("issuance_proof_id", UUID.class))
                && proof.issuerId().equals(prior.get("issuer_id", String.class))
                && proof.originalSourceFactId().equals(prior.get("original_source_fact_id", UUID.class))
                && proof.originalIssuanceProofId().equals(prior.get("original_issuance_proof_id", UUID.class))
                && proof.originalContentHash().equals(prior.get("original_content_hash", String.class))
                && proof.issuedAt().equals(prior.get("issued_at", OffsetDateTime.class).toInstant()))
            return new FreezeResult(FreezeResult.Status.IDEMPOTENT, proof.snapshotId());
        return new FreezeResult(FreezeResult.Status.CONFLICT, proof.snapshotId());
    }

    @Override public boolean commitTrackingEnabled() {
        return "on".equals(dsl.fetchValue("SHOW track_commit_timestamp", String.class));
    }

    @Override public List<StoredSnapshot> eligible(ExitFeeEstimateRequest request) {
        OffsetDateTime asOf = at(request.valuationAsOf());
        return dsl.fetch("""
                WITH eligible AS MATERIALIZED (
                    SELECT s.*, pg_xact_commit_timestamp(s.xmin) AS committed_at
                    FROM portfolio_exit_fee_snapshot s
                    WHERE s.execution_mode = ? AND s.run_scope = ? AND s.run_identity = ?
                      AND s.strategy_version_id IS NOT DISTINCT FROM ?::uuid
                      AND s.symbol = ? AND s.side = 'SELL'
                      AND s.effective_from <= ?::timestamptz
                      AND s.effective_to > ?::timestamptz
                      AND s.issued_at <= ?::timestamptz
                      AND s.source_captured_at <= ?::timestamptz
                      AND s.frozen_at <= ?::timestamptz
                      AND (pg_xact_commit_timestamp(s.xmin) IS NULL
                           OR pg_xact_commit_timestamp(s.xmin) <= ?::timestamptz)
                    ORDER BY s.effective_from, s.snapshot_id LIMIT 2
                )
                SELECT e.*,
                    EXISTS (SELECT 1 FROM portfolio_exit_fee_conflict c
                            WHERE c.snapshot_id = e.snapshot_id AND c.observed_at <= ?::timestamptz
                              AND (pg_xact_commit_timestamp(c.xmin) IS NULL
                                   OR pg_xact_commit_timestamp(c.xmin) <= ?::timestamptz)) AS has_conflict,
                    EXISTS (SELECT 1 FROM portfolio_exit_fee_revocation r
                            WHERE r.snapshot_id = e.snapshot_id AND r.issued_at <= ?::timestamptz
                              AND r.observed_at <= ?::timestamptz
                              AND (pg_xact_commit_timestamp(r.xmin) IS NULL
                                   OR pg_xact_commit_timestamp(r.xmin) <= ?::timestamptz)) AS is_revoked
                FROM eligible e
                """, request.executionMode(), request.runScope(), request.runIdentity(),
                request.strategyVersionId(), request.symbol(), asOf, asOf, asOf, asOf, asOf, asOf,
                asOf, asOf, asOf, asOf, asOf).map(this::map);
    }

    private StoredSnapshot map(Record row) {
        var terms = terms(row);
        OffsetDateTime committed = row.get("committed_at", OffsetDateTime.class);
        return new StoredSnapshot(terms, row.get("content_hash", String.class),
                instant(row, "frozen_at"), committed == null ? null : committed.toInstant(),
                Boolean.TRUE.equals(row.get("has_conflict", Boolean.class)),
                Boolean.TRUE.equals(row.get("is_revoked", Boolean.class)));
    }

    private static ExitFeeSnapshotTerms terms(Record row) {
        return new ExitFeeSnapshotTerms(row.get("snapshot_id", UUID.class),
                row.get("policy_id", String.class), row.get("version", Long.class),
                row.get("issuer_id", String.class), row.get("source_owner", String.class),
                row.get("source_fact_id", UUID.class), row.get("issuance_proof_id", UUID.class),
                row.get("capture_id", UUID.class), row.get("execution_mode", String.class),
                row.get("run_scope", String.class), row.get("run_identity", String.class),
                row.get("strategy_version_id", UUID.class), row.get("symbol", String.class),
                row.get("side", String.class), row.get("quote_currency", String.class),
                row.get("accounting_currency", String.class), row.get("fee_asset", String.class),
                row.get("fee_model", String.class), row.get("quote_fee_rate", BigDecimal.class),
                instant(row, "effective_from"), instant(row, "effective_to"),
                instant(row, "issued_at"), instant(row, "source_captured_at"));
    }

    private static Instant instant(Record row, String field) {
        return row.get(field, OffsetDateTime.class).toInstant();
    }
    private static OffsetDateTime at(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
