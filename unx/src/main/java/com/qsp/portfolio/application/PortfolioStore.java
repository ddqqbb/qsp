package com.qsp.portfolio.application;

import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.PortfolioSnapshot;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Internal application persistence port; no generic public balance editing. */
public interface PortfolioStore {
    void insert(PortfolioScope scope, Portfolio portfolio);
    Optional<Portfolio> load(UUID portfolioId);
    boolean saveRevision(Portfolio portfolio, long expectedRevision);
    void insertSnapshot(UUID snapshotId, PortfolioSnapshot snapshot, Instant createdAt);
}
