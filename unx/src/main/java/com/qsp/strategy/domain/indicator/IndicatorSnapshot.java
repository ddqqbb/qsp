package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;

/** W01 input shape only; W02 owns calculation, requirements and readiness behavior. */
public record IndicatorSnapshot(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, Status status, Map<String, BigDecimal> values) {
    public enum Status { READY, NOT_READY, FAILED }

    public IndicatorSnapshot {
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(asOfKlineOpenTime, "asOfKlineOpenTime");
        Objects.requireNonNull(status, "status");
        var copy = new TreeMap<String, BigDecimal>();
        Objects.requireNonNull(values, "values").forEach((key, value) ->
                copy.put(Objects.requireNonNull(key, "indicator key"),
                        Objects.requireNonNull(value, "indicator value")));
        values = Collections.unmodifiableSortedMap(copy);
    }
}
