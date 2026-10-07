package com.qsp.portfolio.application;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.PortfolioSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Explicit frozen valuation inputs; QspClock supplies only processing time in the store. */
public final class PortfolioSnapshotUseCase {
    private final PortfolioStore store;
    private final QspClock clock;

    public PortfolioSnapshotUseCase(PortfolioStore store, QspClock clock) {
        this.store = Objects.requireNonNull(store);
        this.clock = Objects.requireNonNull(clock);
    }

    public PortfolioSnapshot persist(UUID snapshotId, Portfolio portfolio, BigDecimal unrealizedPnL,
            int activePositionCount, Instant asOf) {
        var snapshot = portfolio.snapshot(unrealizedPnL, activePositionCount, asOf);
        store.insertSnapshot(snapshotId, snapshot, clock.now());
        return snapshot;
    }
}
