package com.qsp.strategy.application;

/** A newer durable signal baseline already exists for this scope. */
public final class StaleSignalEvaluationException extends RuntimeException {
    public StaleSignalEvaluationException() { super("STALE_SIGNAL_EVALUATION"); }
}
