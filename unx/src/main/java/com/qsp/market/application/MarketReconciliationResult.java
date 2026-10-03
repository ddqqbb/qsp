package com.qsp.market.application;

import com.qsp.market.domain.KlineKey;
import java.time.Instant;

/** Bounded overlap outcome retained by the subscription runtime for W08. */
public record MarketReconciliationResult(Status status, Instant fromInclusive,
        Instant toExclusive, KlineKey evidenceKey, String reason) {
    public enum Status { CONSISTENT, CONFLICT, INCOMPLETE, FAILED }
}
