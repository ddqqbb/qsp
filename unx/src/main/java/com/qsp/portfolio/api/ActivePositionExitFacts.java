package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Portfolio-owned, read-only current-ledger bridge for Strategy. A missing or ambiguous
 * V022 capture remains absent; the returned complete member list still identifies known targets.
 */
public interface ActivePositionExitFacts {
    List<UUID> originVersions(PortfolioScope scope, String symbol);

    Optional<Read> read(PortfolioScope scope, String symbol, String interval, Instant asOf);

    record Read(PortfolioView ledger, List<PositionView> members,
            Optional<PortfolioValuationResult> valuation,
            Optional<PositionNetProfitRateEvidence> rates, boolean conflictingCaptures) {
        public Read {
            Objects.requireNonNull(ledger);
            members = List.copyOf(Objects.requireNonNull(members));
            Objects.requireNonNull(valuation);
            Objects.requireNonNull(rates);
            if (valuation.isPresent() != rates.isPresent())
                throw new IllegalArgumentException("V021/V022 pair required");
        }
    }
}
