package com.qsp.infrastructure.web;

import java.time.Instant;
import java.util.List;

/** QSP-12I transport error DTO. Values in details must be safe structured metadata. */
public record ApiErrorResponse(
        Instant timestamp,
        String requestId,
        String correlationId,
        int status,
        String errorCode,
        String message,
        List<Object> details,
        List<FieldError> fieldErrors,
        boolean retryable,
        String documentationRef) {

    public record FieldError(String field, String code, String message, String rejectedValueSummary) {
    }
}
