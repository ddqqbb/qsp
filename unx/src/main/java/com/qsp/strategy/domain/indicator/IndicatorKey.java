package com.qsp.strategy.domain.indicator;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Stable definition identity; human aliases are held by IndicatorRequirement. */
public record IndicatorKey(String value) implements Comparable<IndicatorKey> {
    public IndicatorKey {
        if (value == null || value.isBlank() || !value.matches("[A-Za-z0-9][A-Za-z0-9._:-]*"))
            throw new IllegalArgumentException("invalid indicator key");
    }

    public static IndicatorKey of(IndicatorType type, Map<String, IndicatorParameterValue> parameters) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(parameters, "parameters");
        var ordered = new TreeMap<String, IndicatorParameterValue>();
        parameters.forEach((name, value) -> {
            if (name == null || name.isBlank() || !name.matches("[A-Za-z][A-Za-z0-9_]*") || value == null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
            ordered.put(name, value);
        });
        var key = new StringBuilder(type.name());
        ordered.forEach((name, value) -> key.append(':').append(name.length()).append(':')
                .append(name).append(':').append(value.canonical().length()).append(':')
                .append(value.canonical()));
        return new IndicatorKey(key.toString());
    }

    @Override public int compareTo(IndicatorKey other) { return value.compareTo(other.value); }
}
