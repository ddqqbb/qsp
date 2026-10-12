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
        CreatorIdentity createdBy, Instant createdAt, String definitionSchemaVersion) {
    public StrategyVersion(UUID strategyVersionId, UUID strategyId, VersionNumber version,
            StrategyVersionStatus status, List<IndicatorRequirement> indicatorRequirements,
            SignalDefinition signalDefinition, ExitDefinition exitDefinition, UUID configSnapshotId,
            Optional<Sha256Hash> definitionHash, Optional<String> codeRevision,
            CreatorIdentity createdBy, Instant createdAt) {
        this(strategyVersionId, strategyId, version, status, indicatorRequirements, signalDefinition,
                exitDefinition, configSnapshotId, definitionHash, codeRevision, createdBy, createdAt, "v1");
    }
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
        if (!"v1".equals(definitionSchemaVersion) && !"v2".equals(definitionSchemaVersion))
            throw new IllegalArgumentException("unsupported definition schema");
        if ("v1".equals(definitionSchemaVersion)) {
            if (exitDefinition instanceof ExitDefinition.FixedProfit fixed
                    && fixed.minProfitRate().signum() <= 0
                    || exitDefinition instanceof ExitDefinition.SignalAndProfit signal
                    && signal.minProfitRate().signum() <= 0
                    || exitDefinition instanceof ExitDefinition.TrailingProfitV2)
                throw new IllegalArgumentException("invalid v1 exit definition");
        } else if (exitDefinition instanceof ExitDefinition.TrailingProfit)
            throw new IllegalArgumentException("v2 trailing requires four explicit fields");
        indicatorRequirements = indicatorRequirements.stream()
                .peek(requirement -> Objects.requireNonNull(requirement, "indicatorRequirement"))
                .sorted(Comparator.comparing(IndicatorRequirement::alias)).toList();
    }
}
