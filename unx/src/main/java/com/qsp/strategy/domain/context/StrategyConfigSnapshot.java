package com.qsp.strategy.domain.context;

import com.qsp.strategy.domain.version.CreatorIdentity;
import com.qsp.strategy.domain.version.Sha256Hash;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Immutable strategy-only execution configuration fact. Hash authority belongs to W05-B02. */
public record StrategyConfigSnapshot(UUID configSnapshotId, UUID strategyVersionId, String schemaVersion,
        StrategyConfig config, Optional<Sha256Hash> configHash, Instant createdAt, CreatorIdentity createdBy) {
    public StrategyConfigSnapshot {
        Objects.requireNonNull(configSnapshotId, "configSnapshotId");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        if (schemaVersion == null || schemaVersion.isBlank()) throw new IllegalArgumentException("schemaVersion");
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(configHash, "configHash");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(createdBy, "createdBy");
    }
}
