package com.qsp.trading.application;

import com.qsp.trading.domain.TradingIntent;
import java.time.Instant;

/** Controlled execution, strategy, symbol and Live-switch facts. */
public interface ExecutionPermissionProvider {
    PermissionSnapshot snapshot(TradingIntent intent, Instant checkedAt);
    record PermissionSnapshot(boolean modeCapable, boolean strategyExecutable,
            boolean symbolEnabled, boolean liveEnabled, Instant asOf, String source) { }
}
