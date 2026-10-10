package com.qsp.portfolio.api;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/** One named valuation attempt. Market asOf never denotes an economic ledger revision. */
public record PortfolioValuationRequest(UUID snapshotId, UUID portfolioId,
        String executionMode, String runScope, String runIdentity, String marketInterval,
        Instant valuationAsOf, Kind kind) {
    public enum Kind { CURRENT_LEDGER_AT_MARKET_BOUNDARY, HISTORICAL_POINT_IN_TIME }

    public PortfolioValuationRequest {
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(executionMode);
        Objects.requireNonNull(runScope);
        Objects.requireNonNull(runIdentity);
        Objects.requireNonNull(marketInterval);
        Objects.requireNonNull(valuationAsOf);
        Objects.requireNonNull(kind);
        new PortfolioScope(executionMode, runScope);
        if (runIdentity.isBlank() || !runIdentity.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || marketInterval.isBlank()
                || !valuationAsOf.equals(valuationAsOf.truncatedTo(ChronoUnit.MICROS)))
            throw new IllegalArgumentException("invalid valuation identity");
    }
}
