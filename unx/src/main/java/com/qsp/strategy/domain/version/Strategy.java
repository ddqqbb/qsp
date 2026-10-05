package com.qsp.strategy.domain.version;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Long-lived business identity; champion linkage is enforced transactionally in W05-B02. */
public record Strategy(UUID strategyId, String name, String description, StrategyStatus status,
        Optional<UUID> currentChampionVersionId, Instant createdAt, Instant updatedAt) {
    public Strategy {
        Objects.requireNonNull(strategyId, "strategyId");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(currentChampionVersionId, "currentChampionVersionId");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(updatedAt, "updatedAt");
        if (updatedAt.isBefore(createdAt)) throw new IllegalArgumentException("updatedAt before createdAt");
    }
}
