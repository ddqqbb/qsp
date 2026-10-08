package com.qsp.trading.application;

import com.qsp.trading.domain.TradingIntent;
import java.time.Instant;

/** Explicit authority for managing existing exposure under degraded observations. */
public interface CloseSafetyPolicy {
    boolean permitsDegradedMarket(TradingIntent intent, Instant checkedAt);
    boolean permitsReconciliationExit(TradingIntent intent, Instant checkedAt);
}
