package com.qsp.portfolio.api;

import java.util.Optional;
import java.util.UUID;

/** Independent issuer attestation lookup. Production has no approved implementation in B04. */
public interface ExitFeeSourceAuthority {
    Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID sourceFactId);
    Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID sourceFactId);
    default Optional<ExitFeeSnapshotTerms> preAttestedSnapshotForRevocation(UUID snapshotId) {
        return Optional.empty();
    }
}
