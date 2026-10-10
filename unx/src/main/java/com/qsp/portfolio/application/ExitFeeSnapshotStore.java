package com.qsp.portfolio.application;

import com.qsp.portfolio.api.ExitFeeEstimateRequest;
import com.qsp.portfolio.api.ExitFeeRevocationProof;
import com.qsp.portfolio.api.ExitFeeSnapshotFreezes.FreezeResult;
import com.qsp.portfolio.api.ExitFeeSnapshotTerms;
import java.time.Instant;
import java.util.List;

/** Durable freeze and historical query port. All read blockers come from one PostgreSQL snapshot. */
public interface ExitFeeSnapshotStore {
    FreezeResult freeze(ExitFeeSnapshotTerms terms, String contentHash);
    FreezeResult revoke(ExitFeeRevocationProof proof, ExitFeeSnapshotTerms independentlyAttestedOriginal);
    boolean commitTrackingEnabled();
    List<StoredSnapshot> eligible(ExitFeeEstimateRequest request);

    record StoredSnapshot(ExitFeeSnapshotTerms terms, String contentHash, Instant frozenAt,
            Instant committedAt, boolean conflict, boolean revoked) { }
}
