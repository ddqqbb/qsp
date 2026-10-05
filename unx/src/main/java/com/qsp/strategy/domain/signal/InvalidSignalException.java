package com.qsp.strategy.domain.signal;

public final class InvalidSignalException extends IllegalArgumentException {
    public enum Reason {
        INVALID_DEFINITION, INVALID_CONTEXT, INVALID_SCORE, INVALID_SNAPSHOT,
        DUPLICATE_EVALUATOR, UNSUPPORTED_EVALUATOR
    }

    private final Reason reason;

    public InvalidSignalException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public Reason reason() { return reason; }
}
