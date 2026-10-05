package com.qsp.strategy.domain.signal;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** W01 scope/status only; W04 owns signal state, score, edge and evidence. */
public record SignalSnapshot(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, Status status) {
    public enum Status { READY, NOT_READY, FAILED }

    public SignalSnapshot {
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(asOfKlineOpenTime, "asOfKlineOpenTime");
        Objects.requireNonNull(status, "status");
    }
}
