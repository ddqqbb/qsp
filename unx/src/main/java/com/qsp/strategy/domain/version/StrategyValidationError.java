package com.qsp.strategy.domain.version;

import java.util.Objects;

/** Stable machine-readable validation location and reason. */
public record StrategyValidationError(String path, String code, String message)
        implements Comparable<StrategyValidationError> {
    public StrategyValidationError {
        if (path == null || path.isBlank() || code == null || code.isBlank())
            throw new IllegalArgumentException("validation path/code");
        Objects.requireNonNull(message, "message");
    }

    @Override public int compareTo(StrategyValidationError other) {
        int pathOrder = path.compareTo(other.path);
        return pathOrder != 0 ? pathOrder : code.compareTo(other.code);
    }
}
