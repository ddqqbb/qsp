package com.qsp.infrastructure.idempotency;

/** Stable transport error; never includes a key, request body, or secret. */
public final class IdempotencyException extends RuntimeException {
    private final int status;
    private final String errorCode;

    private IdempotencyException(int status, String errorCode) {
        super(errorCode);
        this.status = status;
        this.errorCode = errorCode;
    }

    public static IdempotencyException invalidKey() {
        return new IdempotencyException(400, "INVALID_IDEMPOTENCY_KEY");
    }

    public static IdempotencyException keyReused() {
        return new IdempotencyException(409, "IDEMPOTENCY_KEY_REUSED");
    }

    public static IdempotencyException recoveryRequired() {
        return new IdempotencyException(409, "IDEMPOTENCY_RECOVERY_REQUIRED");
    }

    public static IdempotencyException expired() {
        return new IdempotencyException(409, "IDEMPOTENCY_KEY_EXPIRED");
    }

    public int status() {
        return status;
    }

    public String errorCode() {
        return errorCode;
    }
}
