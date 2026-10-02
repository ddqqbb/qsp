package com.qsp.market.application;

import java.time.Duration;

/** Provider failure details stay inside Market; a successful empty page is not a failure. */
public final class MarketHistoryException extends RuntimeException {
    public enum Classification {
        TEMPORARY_TRANSPORT, TIMEOUT, RATE_LIMIT, CLIENT_REQUEST_ERROR,
        SERVER_ERROR, PROTOCOL_ERROR, MAPPING_ERROR
    }

    private final Classification classification;
    private final Integer httpStatus;
    private final Duration retryAfter;

    public MarketHistoryException(Classification classification, Integer httpStatus,
                                  Duration retryAfter, Throwable cause) {
        super("Market history request failed: " + classification, cause);
        this.classification = classification;
        this.httpStatus = httpStatus;
        this.retryAfter = retryAfter;
    }

    public Classification classification() { return classification; }
    public Integer httpStatus() { return httpStatus; }
    public Duration retryAfter() { return retryAfter; }
}
