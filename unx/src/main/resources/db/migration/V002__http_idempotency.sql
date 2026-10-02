CREATE TABLE http_idempotency_record (
    id UUID PRIMARY KEY,
    operation_id VARCHAR(128) NOT NULL,
    idempotency_key CHAR(64) NOT NULL,
    request_hash CHAR(64) NOT NULL,
    state VARCHAR(32) NOT NULL CHECK (state IN ('IN_PROGRESS', 'COMPLETED', 'TERMINAL_RESPONSE')),
    response_status INTEGER,
    response_content_type VARCHAR(128),
    response_body TEXT,
    execution_class VARCHAR(32) NOT NULL CHECK (execution_class IN
        ('LOCAL_ATOMIC', 'DOMAIN_RECOVERABLE', 'EXTERNAL_AMBIGUOUS')),
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ,
    revision BIGINT NOT NULL DEFAULT 0 CHECK (revision >= 0),
    CONSTRAINT http_idempotency_operation_key_uk UNIQUE (operation_id, idempotency_key),
    CONSTRAINT http_idempotency_body_size_ck CHECK
        (response_body IS NULL OR octet_length(response_body) <= 65536),
    CONSTRAINT http_idempotency_terminal_ck CHECK (
        (state = 'IN_PROGRESS' AND response_status IS NULL AND completed_at IS NULL)
        OR (state <> 'IN_PROGRESS' AND response_status IS NOT NULL AND completed_at IS NOT NULL))
);

CREATE INDEX http_idempotency_expires_idx ON http_idempotency_record (expires_at)
    WHERE expires_at IS NOT NULL;
CREATE INDEX http_idempotency_state_created_idx ON http_idempotency_record (state, created_at);
