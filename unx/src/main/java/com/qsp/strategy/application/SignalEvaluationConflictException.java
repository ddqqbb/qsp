package com.qsp.strategy.application;

/** Same logical evaluation key with different calculation facts. */
public final class SignalEvaluationConflictException extends IllegalStateException {
    public SignalEvaluationConflictException() { super("SIGNAL_EVALUATION_CONFLICT"); }
}
