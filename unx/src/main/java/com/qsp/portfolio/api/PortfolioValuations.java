package com.qsp.portfolio.api;

import java.util.Optional;
import java.util.UUID;

/** Portfolio-owned read/capture boundary; it never changes financial settlement. */
public interface PortfolioValuations {
    PortfolioValuationResult assess(PortfolioValuationRequest request);
    Optional<PortfolioValuationResult> bySnapshotId(UUID snapshotId);
    /** Empty for V021-only snapshots; they are never silently recertified. */
    Optional<PositionNetProfitRateEvidence> ratesBySnapshotId(UUID snapshotId);
}
