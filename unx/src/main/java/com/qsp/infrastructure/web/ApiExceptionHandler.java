package com.qsp.infrastructure.web;

import com.qsp.common.time.QspClock;
import com.qsp.infrastructure.idempotency.IdempotencyException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public final class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private final QspClock clock;

    public ApiExceptionHandler(QspClock clock) {
        this.clock = clock;
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiErrorResponse> known(ApiException exception, HttpServletRequest request) {
        return response(exception.status(), exception.errorCode(), exception.getMessage(), List.of(), request);
    }

    @ExceptionHandler(IdempotencyException.class)
    ResponseEntity<ApiErrorResponse> idempotency(IdempotencyException exception, HttpServletRequest request) {
        return response(HttpStatus.valueOf(exception.status()), exception.errorCode(),
                "Idempotency request cannot be completed", List.of(), request);
    }

    @ExceptionHandler(InvalidCursorException.class)
    ResponseEntity<ApiErrorResponse> invalidCursor(InvalidCursorException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_CURSOR", "Invalid cursor", List.of(), request);
    }

    @ExceptionHandler(InvalidRevisionException.class)
    ResponseEntity<ApiErrorResponse> invalidRevision(InvalidRevisionException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", List.of(), request);
    }

    @ExceptionHandler(InvalidPageSizeException.class)
    ResponseEntity<ApiErrorResponse> invalidPageSize(InvalidPageSizeException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", List.of(), request);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    ResponseEntity<ApiErrorResponse> fieldValidation(BindException exception, HttpServletRequest request) {
        List<ApiErrorResponse.FieldError> fields = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiErrorResponse.FieldError(error.getField(),
                        error.getCode() == null ? "INVALID" : error.getCode(), "Invalid field value", null))
                .sorted(Comparator.comparing(ApiErrorResponse.FieldError::field)
                        .thenComparing(ApiErrorResponse.FieldError::code))
                .toList();
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", fields, request);
    }

    @ExceptionHandler({ConstraintViolationException.class, HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiErrorResponse> invalidRequest(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", List.of(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiErrorResponse> missingResource(NoResourceFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Resource not found", List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> unexpected(Exception exception, HttpServletRequest request) {
        // Exception messages and stack traces may contain SQL, signed URLs or secrets.
        RequestContext context = (RequestContext) request.getAttribute(RequestContext.ATTRIBUTE);
        String requestId = context == null ? "" : context.requestId();
        String correlationId = context == null ? "" : context.correlationId();
        LOGGER.error("Unexpected API failure requestId={} correlationId={} exceptionClass={} message={}",
                requestId, correlationId, exception.getClass().getName(), "Internal server error");
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Internal server error", List.of(), request);
    }

    private ResponseEntity<ApiErrorResponse> response(HttpStatus status, String code, String message,
            List<ApiErrorResponse.FieldError> fields, HttpServletRequest request) {
        RequestContext context = (RequestContext) request.getAttribute(RequestContext.ATTRIBUTE);
        String requestId = context == null ? "" : context.requestId();
        String correlationId = context == null ? "" : context.correlationId();
        return ResponseEntity.status(status).body(new ApiErrorResponse(clock.now(), requestId, correlationId,
                status.value(), code, message, List.of(), fields, false, null));
    }
}
