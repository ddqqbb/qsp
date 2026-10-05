package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** A single decimal or named decimal components, with deterministic ordering. */
public record IndicatorValue(Map<String, BigDecimal> components) {
    public IndicatorValue {
        if (components == null || components.isEmpty())
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
        var copy = new TreeMap<String, BigDecimal>();
        components.forEach((name, value) -> {
            if (name == null || !name.matches("[a-z][a-zA-Z0-9_]*") || value == null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
            copy.put(name, value);
        });
        components = Collections.unmodifiableSortedMap(copy);
    }

    public static IndicatorValue scalar(BigDecimal value) {
        if (value == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
        return new IndicatorValue(Map.of("value", value));
    }
}
