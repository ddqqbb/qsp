package com.qsp.strategy.domain.indicator;

public record IndicatorRequirement(String alias, IndicatorDefinition definition, boolean required) {
    public IndicatorRequirement {
        if (alias == null || !alias.matches("[A-Za-z][A-Za-z0-9]*(\\.[A-Za-z][A-Za-z0-9]*)*")
                || definition == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
    }
}
