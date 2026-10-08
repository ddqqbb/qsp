package com.qsp.trading.application;

import com.qsp.trading.domain.TradingIntent;
import java.time.Instant;

/** Live account and reconciliation facts, including independently confirmed exit quantity. */
public interface AccountReadinessProvider {
    AccountSnapshot snapshot(TradingIntent intent, Instant checkedAt);
    record AccountSnapshot(boolean ready, boolean reconciled, boolean exitQuantityConfirmed,
            Instant asOf, String source) { }
}
