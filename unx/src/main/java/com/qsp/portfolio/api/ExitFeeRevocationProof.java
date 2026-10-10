package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Separately attested withdrawal fact, explicitly bound to its original frozen source. */
public record ExitFeeRevocationProof(UUID revocationId, UUID snapshotId, UUID sourceFactId,
        UUID issuanceProofId, String issuerId, UUID originalSourceFactId,
        UUID originalIssuanceProofId, String originalContentHash, Instant issuedAt) {
    public ExitFeeRevocationProof {
        Objects.requireNonNull(revocationId);
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(sourceFactId);
        Objects.requireNonNull(issuanceProofId);
        Objects.requireNonNull(issuerId);
        Objects.requireNonNull(originalSourceFactId);
        Objects.requireNonNull(originalIssuanceProofId);
        Objects.requireNonNull(originalContentHash);
        Objects.requireNonNull(issuedAt);
        if (issuerId.isBlank() || !issuerId.equals(issuerId.trim())
                || !originalContentHash.matches("[0-9a-f]{64}"))
            throw new IllegalArgumentException("invalid revocation source binding");
    }
}
