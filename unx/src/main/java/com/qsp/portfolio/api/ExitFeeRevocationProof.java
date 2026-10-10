package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Separately attested withdrawal fact; its observed database time is persisted by V019. */
public record ExitFeeRevocationProof(UUID revocationId, UUID snapshotId, UUID sourceFactId,
        UUID issuanceProofId, Instant issuedAt) {
    public ExitFeeRevocationProof {
        Objects.requireNonNull(revocationId);
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(sourceFactId);
        Objects.requireNonNull(issuanceProofId);
        Objects.requireNonNull(issuedAt);
    }
}
