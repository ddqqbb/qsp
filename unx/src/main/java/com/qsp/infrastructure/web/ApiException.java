package com.qsp.infrastructure.web;

import org.springframework.http.HttpStatus;

/** Safe transport failure for future application adapters. */
public final class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    private ApiException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Resource not found");
    }

    public static ApiException conflict() {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICT", "Request conflicts with current state");
    }

    public static ApiException validationFailed() {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed");
    }

    public HttpStatus status() {
        return status;
    }

    public String errorCode() {
        return errorCode;
    }
}
