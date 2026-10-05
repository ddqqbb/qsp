package com.qsp.strategy.domain.indicator;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** Frozen indicator facts; B02 owns status aggregation and calculation. */
public record IndicatorSnapshot(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, IndicatorSnapshotStatus status, Map<IndicatorKey, IndicatorResult> results) {
    public IndicatorSnapshot {
        if (strategyVersionId == null || symbol == null || symbol.isBlank()
                || interval == null || interval.isBlank() || asOfKlineOpenTime == null
                || status == null || results == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
        var copy = new TreeMap<IndicatorKey, IndicatorResult>();
        results.forEach((key, result) -> {
            if (key == null || result == null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
            copy.put(key, result);
        });
        results = Collections.unmodifiableSortedMap(copy);
    }
}
