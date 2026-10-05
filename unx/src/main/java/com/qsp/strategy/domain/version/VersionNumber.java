package com.qsp.strategy.domain.version;

/** Human-facing sequence scoped to one Strategy; UUID remains the cross-module identity. */
public record VersionNumber(int value) implements Comparable<VersionNumber> {
    public VersionNumber {
        if (value <= 0) throw new IllegalArgumentException("version must be positive");
    }

    @Override public int compareTo(VersionNumber other) {
        return Integer.compare(value, other.value);
    }
}
