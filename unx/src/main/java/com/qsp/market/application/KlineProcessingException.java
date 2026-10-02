package com.qsp.market.application;

import java.util.Objects;

/** Failure before a reliable processing result can be returned. */
public final class KlineProcessingException extends RuntimeException {
    private final KlineProcessingReasonCode reasonCode;

    public KlineProcessingException(KlineProcessingReasonCode reasonCode, String message, Throwable cause) {
        super(message, cause);
        this.reasonCode = Objects.requireNonNull(reasonCode);
    }

    public KlineProcessingReasonCode reasonCode() { return reasonCode; }
}
