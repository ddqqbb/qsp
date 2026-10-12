package com.qsp.strategy.domain.context;

import com.qsp.strategy.domain.version.StrategyCanonicalJson;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Separate snapshot/provenance identity; nullable source IDs describe unavailable V022 facts. */
public record ExitSourceIdentity(UUID snapshotId, UUID portfolioId, long positionRevision,
        long portfolioRevision, String executionMode, String runScope, String symbol,
        String interval, Instant valuationAsOf, Instant ledgerCapturedAt,
        UUID marketFactId, UUID feeSnapshotId, UUID quoteProofId, UUID runProofId) {
    public ExitSourceIdentity {
        Objects.requireNonNull(snapshotId); Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(executionMode); Objects.requireNonNull(runScope);
        Objects.requireNonNull(symbol); Objects.requireNonNull(interval);
        Objects.requireNonNull(valuationAsOf);
        if (positionRevision < 0 || portfolioRevision < 0)
            throw new IllegalArgumentException("negative source revision");
    }

    public boolean complete() {
        return ledgerCapturedAt != null && marketFactId != null && feeSnapshotId != null
                && quoteProofId != null && runProofId != null;
    }

    public String proofIdentityHash() {
        return StrategyCanonicalJson.hash(snapshotId + "|" + portfolioId + "|" + positionRevision
                + "|" + portfolioRevision + "|" + executionMode + "|" + runScope + "|"
                + symbol + "|" + interval + "|" + valuationAsOf + "|" + ledgerCapturedAt
                + "|" + marketFactId + "|" + feeSnapshotId + "|" + quoteProofId + "|"
                + runProofId).hex();
    }
}
