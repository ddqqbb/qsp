package com.qsp.strategy.domain.version;

import java.util.List;
import java.util.Objects;

public record StrategyValidationResult(List<StrategyValidationError> errors) {
    public StrategyValidationResult {
        Objects.requireNonNull(errors, "errors");
        errors = errors.stream().sorted().toList();
    }

    public boolean valid() { return errors.isEmpty(); }
}
