package com.qsp.strategy.domain.indicator;

public final class InvalidIndicatorException extends IllegalArgumentException {
    public enum Reason {
        INVALID_DEFINITION, DUPLICATE_CALCULATOR, UNSUPPORTED_CALCULATOR,
        INVALID_RESULT, INVALID_CONTEXT, INVALID_REQUIREMENTS, INVALID_MARKET_INPUT
    }

    private final Reason reason;

    public InvalidIndicatorException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() { return reason; }
}
