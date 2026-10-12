package com.qsp.portfolio.application;

import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.api.PositionNetProfitRateEvidence;
import java.util.Optional;
import java.util.UUID;

/** Durable B05 evidence; it never reads or certifies legacy portfolio_snapshot rows. */
public interface PortfolioValuationSnapshotStore {
    PortfolioValuationResult save(PortfolioValuationResult result);
    Optional<PortfolioValuationResult> byId(UUID snapshotId);
    PositionNetProfitRateEvidence saveRates(PositionNetProfitRateEvidence evidence);
    Optional<PositionNetProfitRateEvidence> ratesById(UUID snapshotId);
}
