package com.qsp.strategy.domain.version;

import java.util.Objects;

/** Provenance only; this value grants no approval or promotion authority. */
public record CreatorIdentity(CreatorType type, String creatorId) {
    public CreatorIdentity {
        Objects.requireNonNull(type, "type");
        if (creatorId == null || creatorId.isBlank()) throw new IllegalArgumentException("creatorId");
    }
}
