package com.qsp.strategy.domain.version;

import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.signal.SignalDefinition;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Version identity and immutable definition; workflow validation and freeze belong to W05-B02. */
public record StrategyVersion(UUID strategyVersionId, UUID strategyId, VersionNumber version,
        StrategyVersionStatus status, List<IndicatorRequirement> indicatorRequirements,
        SignalDefinition signalDefinition, ExitDefinition exitDefinition, UUID configSnapshotId,
        Optional<Sha256Hash> definitionHash, Optional<String> codeRevision,
        CreatorIdentity createdBy, Instant createdAt) {
    public StrategyVersion {
        Objects.requireNonNull(strategyVersionId, "strategyVersionId");
        Objects.requireNonNull(strategyId, "strategyId");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(indicatorRequirements, "indicatorRequirements");
        Objects.requireNonNull(signalDefinition, "signalDefinition");
        Objects.requireNonNull(exitDefinition, "exitDefinition");
        Objects.requireNonNull(configSnapshotId, "configSnapshotId");
        Objects.requireNonNull(definitionHash, "definitionHash");
        Objects.requireNonNull(codeRevision, "codeRevision");
        if (codeRevision.isPresent() && codeRevision.get().isBlank()) throw new IllegalArgumentException("codeRevision");
        Objects.requireNonNull(createdBy, "createdBy");
        Objects.requireNonNull(createdAt, "createdAt");
        indicatorRequirements = indicatorRequirements.stream()
                .peek(requirement -> Objects.requireNonNull(requirement, "indicatorRequirement"))
                .sorted(Comparator.comparing(IndicatorRequirement::alias)).toList();
    }
}
