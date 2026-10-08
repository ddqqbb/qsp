package com.qsp.strategy.application;

import com.qsp.strategy.api.StrategyExitDefinitions;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import java.util.Optional;
import java.util.UUID;

/** Read-only version-bound source; a missing frozen definition denies an OPEN claim. */
public final class StrategyExitDefinitionQuery implements StrategyExitDefinitions {
    private final StrategyVersionRepository versions;

    public StrategyExitDefinitionQuery(StrategyVersionRepository versions) { this.versions = versions; }

    @Override public Optional<String> referenceForFrozenVersion(UUID id) {
        if (id == null) return Optional.empty();
        var version = versions.findVersion(id).orElse(null);
        if (version == null) return Optional.empty();
        if (version.status() == StrategyVersionStatus.DRAFT || version.definitionHash().isEmpty()
                || versions.findSnapshot(id).filter(s -> s.configSnapshotId()
                        .equals(version.configSnapshotId())).isEmpty()) return Optional.empty();
        return Optional.of("strategy-version:" + id + ":" + version.definitionHash().orElseThrow().hex());
    }
}
