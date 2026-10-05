package com.qsp.strategy.domain.context;

import java.util.Objects;
import java.util.UUID;

/** W01 frozen identity; W05 adds validated configuration, hash and lifecycle here. */
public record StrategyConfigSnapshot(UUID configSnapshotId, UUID strategyVersionId) {
    public StrategyConfigSnapshot {
        Objects.requireNonNull(configSnapshotId, "configSnapshotId");
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
    }
}
