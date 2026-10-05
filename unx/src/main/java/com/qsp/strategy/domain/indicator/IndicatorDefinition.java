package com.qsp.strategy.domain.indicator;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

public record IndicatorDefinition(IndicatorType type, IndicatorKey key,
        Map<String, IndicatorParameterValue> parameters, String schemaVersion) {
    public IndicatorDefinition {
        if (type == null || key == null || parameters == null || schemaVersion == null || schemaVersion.isBlank())
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        try {
            parameters = Collections.unmodifiableSortedMap(new TreeMap<>(parameters));
            if (!key.equals(IndicatorKey.of(type, parameters)))
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        }
    }

    public static IndicatorDefinition of(IndicatorType type,
            Map<String, IndicatorParameterValue> parameters, String schemaVersion) {
        return new IndicatorDefinition(type, IndicatorKey.of(type, parameters), parameters, schemaVersion);
    }
}
