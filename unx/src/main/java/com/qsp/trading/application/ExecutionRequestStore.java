package com.qsp.trading.application;

import com.qsp.trading.domain.ExecutionRequest;
import java.util.Optional;
import java.util.UUID;

/** Trading-private persistence port; V012 guards the reserved Intent in PostgreSQL. */
public interface ExecutionRequestStore {
    ExecutionRequest insertOrExisting(ExecutionRequest request);
    Optional<ExecutionRequest> byId(UUID id);
    Optional<ExecutionRequest> byIntent(UUID intentId);
}
