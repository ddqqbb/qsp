package com.qsp.portfolio.api;

import java.util.UUID;

/** Source-fact IDs only; caller-provided fee rates or issuer labels cannot freeze authority. */
public interface ExitFeeSnapshotFreezes {
    FreezeResult freeze(UUID preAttestedSourceFactId);
    FreezeResult revoke(UUID preAttestedRevocationSourceFactId);

    record FreezeResult(Status status, UUID snapshotId) {
        public enum Status { FROZEN, IDEMPOTENT, CONFLICT, PENDING_AUTHORITY, INVALID_SOURCE, REVOKED }
    }
}
