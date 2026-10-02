package com.qsp.market.application;

/** Stable, sanitized boundary for unexpected database failures. */
public final class MarketPersistenceException extends RuntimeException {
    public MarketPersistenceException(Throwable cause) {
        super("Market persistence operation failed", cause);
    }
}
