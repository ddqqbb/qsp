package com.qsp.strategy.domain.context;

import java.util.Objects;

/** Opaque, precomputed input reference; no provider or mutable payload. */
public record OptionalAISnapshot(String snapshotId) {
    public OptionalAISnapshot {
        Objects.requireNonNull(snapshotId, "snapshotId");
        if (snapshotId.isBlank()) throw new IllegalArgumentException("snapshotId must not be blank");
    }
}
