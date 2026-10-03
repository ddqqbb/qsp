package com.qsp.market.application;

import com.qsp.market.domain.KlineKey;
import java.util.Objects;

/** One completed runtime episode: B01 counts/timestamps plus B02 reconciliation and boundary. */
public record MarketRuntimeRecoveryResult(MarketRecoveryResult recovery,
        MarketReconciliationResult reconciliation, KlineKey liveBoundary) {
    public MarketRuntimeRecoveryResult {
        Objects.requireNonNull(recovery);
    }
}
