package com.qsp.strategy.domain.version;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.context.StrategyConfigSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.signal.SignalDefinition;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Pure typed version construction; application supplies IDs, version number and time. */
public final class StrategyVersionFactory {
    private final StrategyValidator validator;

    public StrategyVersionFactory(StrategyValidator validator) {
        this.validator = Objects.requireNonNull(validator);
    }

    public StrategyVersion draft(UUID id, UUID strategyId, VersionNumber number,
            List<IndicatorRequirement> indicators, SignalDefinition signal, ExitDefinition exit,
            UUID futureSnapshotId, Optional<String> codeRevision, CreatorIdentity creator, Instant createdAt) {
        return new StrategyVersion(id, strategyId, number, StrategyVersionStatus.DRAFT,
                indicators, signal, exit, futureSnapshotId, Optional.empty(), codeRevision, creator, createdAt,
                "v2");
    }

    public StrategyVersion replaceDraft(StrategyVersion source, List<IndicatorRequirement> indicators,
            SignalDefinition signal, ExitDefinition exit, Optional<String> codeRevision) {
        requireDraft(source);
        return draft(source.strategyVersionId(), source.strategyId(), source.version(), indicators, signal, exit,
                source.configSnapshotId(), codeRevision, source.createdBy(), source.createdAt());
    }

    public StrategyVersion cloneToDraft(StrategyVersion source, UUID newId, VersionNumber newNumber,
            UUID newSnapshotId, CreatorIdentity creator, Instant createdAt) {
        requireCloneIdentity(source, newId, newNumber, newSnapshotId);
        if (source.exitDefinition() instanceof ExitDefinition.TrailingProfit)
            throw new LegacyTrailingV2DefinitionRequiredException();
        return draft(newId, source.strategyId(), newNumber, source.indicatorRequirements(),
                source.signalDefinition(), source.exitDefinition(), newSnapshotId, source.codeRevision(),
                creator, createdAt);
    }

    public StrategyVersion cloneLegacyTrailingToDraft(StrategyVersion source, UUID newId,
            VersionNumber newNumber, UUID newSnapshotId, CreatorIdentity creator, Instant createdAt,
            ExitDefinition.TrailingProfitV2 explicitExit) {
        Objects.requireNonNull(explicitExit, "explicitExit");
        requireCloneIdentity(source, newId, newNumber, newSnapshotId);
        if (!"v1".equals(source.definitionSchemaVersion())
                || !(source.exitDefinition() instanceof ExitDefinition.TrailingProfit))
            throw new IllegalArgumentException("explicit v2 Trailing clone requires v1 two-field source");
        return draft(newId, source.strategyId(), newNumber, source.indicatorRequirements(),
                source.signalDefinition(), explicitExit, newSnapshotId, source.codeRevision(), creator, createdAt);
    }

    private static void requireCloneIdentity(StrategyVersion source, UUID newId, VersionNumber newNumber,
            UUID newSnapshotId) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(newId, "newId");
        Objects.requireNonNull(newNumber, "newNumber");
        Objects.requireNonNull(newSnapshotId, "newSnapshotId");
        if (source.status() != StrategyVersionStatus.CANDIDATE
                && source.status() != StrategyVersionStatus.SHADOW
                && source.status() != StrategyVersionStatus.CHAMPION)
            throw new IllegalArgumentException("clone source must be Candidate, Shadow or Champion");
        if (newId.equals(source.strategyVersionId()) || newSnapshotId.equals(source.configSnapshotId())
                || newNumber.equals(source.version())) throw new IllegalArgumentException("new clone identity required");
    }

    public StrategyValidationResult validate(StrategyVersion source, StrategyConfig config) {
        return validator.validate(source, config);
    }

    public FreezeResult freeze(StrategyVersion source, StrategyConfig config, Instant frozenAt) {
        var validation = validate(source, config);
        if (!validation.valid()) return new FreezeResult(validation, Optional.empty(), Optional.empty());
        Objects.requireNonNull(frozenAt, "frozenAt");
        String configJson = StrategyCanonicalJson.config(StrategyCanonicalJson.SCHEMA_VERSION, config);
        var snapshot = new StrategyConfigSnapshot(source.configSnapshotId(), source.strategyVersionId(),
                StrategyCanonicalJson.SCHEMA_VERSION, config,
                Optional.of(StrategyCanonicalJson.hash(configJson)), frozenAt, source.createdBy());
        var frozen = new StrategyVersion(source.strategyVersionId(), source.strategyId(), source.version(),
                StrategyVersionStatus.CANDIDATE, source.indicatorRequirements(), source.signalDefinition(),
                source.exitDefinition(), source.configSnapshotId(),
                Optional.of(StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(source, config))),
                source.codeRevision(), source.createdBy(), source.createdAt(),
                source.definitionSchemaVersion());
        return new FreezeResult(validation, Optional.of(frozen), Optional.of(snapshot));
    }

    private static void requireDraft(StrategyVersion source) {
        if (source.status() != StrategyVersionStatus.DRAFT)
            throw new IllegalStateException("Frozen StrategyVersion cannot be edited");
    }

    public record FreezeResult(StrategyValidationResult validation, Optional<StrategyVersion> version,
            Optional<StrategyConfigSnapshot> snapshot) {
        public FreezeResult {
            Objects.requireNonNull(validation);
            Objects.requireNonNull(version);
            Objects.requireNonNull(snapshot);
            if (validation.valid() != (version.isPresent() && snapshot.isPresent()))
                throw new IllegalArgumentException("freeze result mismatch");
        }
    }
}
