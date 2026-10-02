package com.qsp.infrastructure.web;

/** Transport identifiers only; neither identifier is an authenticated actor. */
public record RequestContext(String requestId, String correlationId) {

    public static final String ATTRIBUTE = RequestContext.class.getName();
    public static final String REQUEST_HEADER = "X-Request-Id";
    public static final String CORRELATION_HEADER = "X-Correlation-Id";
}
