package com.qsp.market.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Market-owned price evidence, independent of current MarketStatus and Portfolio valuation. */
public record ValuationPriceEvidence(ValuationPriceRequest request, Status status, Reason reason,
        Optional<PriceFact> fact) {
    public enum Status { QUALIFIED, UNAVAILABLE }
    public enum Reason {
        NONE, COMMIT_PROVENANCE_UNAVAILABLE, NO_ELIGIBLE_CLOSED, UNPROVEN_HISTORY,
        UNCERTAIN_SOURCE, GAP_OR_STALE_BOUNDARY, CLOSED_CONFLICT, HISTORY_WINDOW_LIMIT_EXCEEDED
    }

    public ValuationPriceEvidence {
        Objects.requireNonNull(request);
        Objects.requireNonNull(status);
        Objects.requireNonNull(reason);
        Objects.requireNonNull(fact);
        if ((status == Status.QUALIFIED) != (reason == Reason.NONE && fact.isPresent())) {
            throw new IllegalArgumentException("Qualified price requires one fact and no unavailability reason");
        }
    }

    public static ValuationPriceEvidence unavailable(ValuationPriceRequest request, Reason reason) {
        if (reason == Reason.NONE) throw new IllegalArgumentException("Unavailability requires a reason");
        return new ValuationPriceEvidence(request, Status.UNAVAILABLE, reason, Optional.empty());
    }

    public static ValuationPriceEvidence qualified(ValuationPriceRequest request, PriceFact fact) {
        return new ValuationPriceEvidence(request, Status.QUALIFIED, Reason.NONE, Optional.of(fact));
    }

    public record PriceFact(UUID id, String symbol, String interval, String source,
            Instant openTime, Instant closeTime, BigDecimal closePrice,
            Instant firstAcceptedClosedAt, Instant committedAt, Instant valuationAsOf) {
        public PriceFact {
            Objects.requireNonNull(id);
            Objects.requireNonNull(symbol);
            Objects.requireNonNull(interval);
            Objects.requireNonNull(source);
            Objects.requireNonNull(openTime);
            Objects.requireNonNull(closeTime);
            Objects.requireNonNull(closePrice);
            Objects.requireNonNull(firstAcceptedClosedAt);
            Objects.requireNonNull(committedAt);
            Objects.requireNonNull(valuationAsOf);
        }
    }
}
