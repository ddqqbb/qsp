package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Side-effect-free reads. Eligible strategy valuations require exact asOf. */
public interface PortfolioQueries {
    Optional<PortfolioView> byId(UUID portfolioId);
    Optional<PortfolioView> byScope(PortfolioScope scope);
    Optional<PortfolioSnapshotView> latestSnapshot(UUID portfolioId);
    Optional<PortfolioSnapshotView> snapshotAt(UUID portfolioId, Instant asOf);
    List<PortfolioSnapshotView> snapshots(UUID portfolioId, int limit, int offset);
}
