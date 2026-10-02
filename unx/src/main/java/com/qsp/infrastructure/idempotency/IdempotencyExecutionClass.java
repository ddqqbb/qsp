package com.qsp.infrastructure.idempotency;

/** Only LOCAL_ATOMIC may be executed by the generic HTTP executor. */
public enum IdempotencyExecutionClass {
    LOCAL_ATOMIC,
    DOMAIN_RECOVERABLE,
    EXTERNAL_AMBIGUOUS
}
