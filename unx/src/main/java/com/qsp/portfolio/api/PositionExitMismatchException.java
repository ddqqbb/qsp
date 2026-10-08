package com.qsp.portfolio.api;

/** The locked Position no longer matches the supplied exit facts. */
public final class PositionExitMismatchException extends RuntimeException {
    public PositionExitMismatchException() { super("locked Position exit facts changed"); }
}
