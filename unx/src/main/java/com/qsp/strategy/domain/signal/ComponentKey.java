package com.qsp.strategy.domain.signal;

import java.util.Locale;

public record ComponentKey(String value) implements Comparable<ComponentKey> {
    public ComponentKey {
        if (value == null || !value.trim().matches("[A-Za-z][A-Za-z0-9]*(\\.[A-Za-z][A-Za-z0-9]*)*"))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        value = value.trim().toLowerCase(Locale.ROOT);
    }

    @Override public int compareTo(ComponentKey other) { return value.compareTo(other.value); }
}
