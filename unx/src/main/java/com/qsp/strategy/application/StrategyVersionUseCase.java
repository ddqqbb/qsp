package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.context.StrategyConfigSnapshot;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.signal.SignalDefinition;
import com.qsp.strategy.domain.version.CreatorIdentity;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.Strategy;
import com.qsp.strategy.domain.version.StrategyVersion;
import com.qsp.strategy.domain.version.StrategyVersionFactory;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import com.qsp.strategy.domain.version.StrategyVersionTransitions;
import com.qsp.strategy.domain.version.VersionNumber;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Transactional internal version mechanism. Governance must authorize promotion separately. */
public final class StrategyVersionUseCase {
    private final StrategyVersionRepository repository;
    private final StrategyVersionFactory factory;
    private final QspClock clock;
    private final TransactionTemplate transactions;

    public StrategyVersionUseCase(StrategyVersionRepository repository, StrategyVersionFactory factory,
            QspClock clock, PlatformTransactionManager manager) {
        this.repository = Objects.requireNonNull(repository);
        this.factory = Objects.requireNonNull(factory);
        this.clock = Objects.requireNonNull(clock);
        this.transactions = new TransactionTemplate(Objects.requireNonNull(manager));
    }

    public void createStrategy(Strategy strategy) {
        transactions.executeWithoutResult(ignored -> repository.insertStrategy(strategy));
    }

    /** Application-side resolution supplies immutable typed inputs to the future pure Runtime. */
    public ResolvedVersion resolveFrozen(UUID versionId) {
        var version = repository.loadVersion(versionId);
        if (version.status() == StrategyVersionStatus.DRAFT)
            throw new IllegalStateException("Draft is not executable");
        var snapshot = repository.findSnapshot(versionId).orElseThrow();
        if (!snapshot.configSnapshotId().equals(version.configSnapshotId()))
            throw new IllegalStateException("Version/Snapshot identity mismatch");
        return new ResolvedVersion(version, snapshot);
    }

    public record ResolvedVersion(StrategyVersion version, StrategyConfigSnapshot snapshot) { }

    public StrategyVersion createDraft(UUID strategyId, UUID versionId, UUID snapshotId,
            List<IndicatorRequirement> indicators, SignalDefinition signal, ExitDefinition exit,
            StrategyConfig config, Optional<String> codeRevision, CreatorIdentity creator) {
        Objects.requireNonNull(config);
        return transactions.execute(ignored -> {
            repository.lockStrategy(strategyId);
            var draft = factory.draft(versionId, strategyId, new VersionNumber(repository.nextVersionNumber(strategyId)),
                    indicators, signal, exit, snapshotId, codeRevision, creator, clock.now());
            repository.insertDraft(draft, config);
            return draft;
        });
    }

    public StrategyVersion editDraft(UUID versionId, List<IndicatorRequirement> indicators,
            SignalDefinition signal, ExitDefinition exit, StrategyConfig config, Optional<String> codeRevision) {
        Objects.requireNonNull(config);
        return transactions.execute(ignored -> {
            var source = repository.loadVersion(versionId);
            repository.lockStrategy(source.strategyId());
            var edited = factory.replaceDraft(repository.loadVersion(versionId), indicators, signal, exit, codeRevision);
            repository.replaceDraft(edited, config);
            return edited;
        });
    }

    public StrategyVersionFactory.FreezeResult freezeCandidate(UUID versionId) {
        return transactions.execute(ignored -> {
            var source = repository.loadVersion(versionId);
            repository.lockStrategy(source.strategyId());
            source = repository.loadVersion(versionId);
            var frozenAt = clock.now();
            var result = factory.freeze(source, repository.loadConfig(versionId), frozenAt);
            if (result.validation().valid())
                repository.freeze(result.version().orElseThrow(), result.snapshot().orElseThrow(), frozenAt);
            return result;
        });
    }

    public StrategyVersion cloneToDraft(UUID sourceId, UUID newVersionId, UUID newSnapshotId,
            CreatorIdentity creator) {
        return transactions.execute(ignored -> {
            var source = repository.loadVersion(sourceId);
            repository.lockStrategy(source.strategyId());
            source = repository.loadVersion(sourceId);
            var draft = factory.cloneToDraft(source, newVersionId,
                    new VersionNumber(repository.nextVersionNumber(source.strategyId())), newSnapshotId,
                    creator, clock.now());
            repository.insertDraft(draft, repository.loadConfig(sourceId));
            return draft;
        });
    }

    /** The caller supplies every new v2 Trailing field; no v1 exit parameter is mapped. */
    public StrategyVersion cloneLegacyTrailingToDraft(UUID sourceId, UUID newVersionId, UUID newSnapshotId,
            CreatorIdentity creator, ExitDefinition.TrailingProfitV2 explicitExit) {
        Objects.requireNonNull(explicitExit, "explicitExit");
        return transactions.execute(ignored -> {
            var source = repository.loadVersion(sourceId);
            repository.lockStrategy(source.strategyId());
            source = repository.loadVersion(sourceId);
            var draft = factory.cloneLegacyTrailingToDraft(source, newVersionId,
                    new VersionNumber(repository.nextVersionNumber(source.strategyId())), newSnapshotId,
                    creator, clock.now(), explicitExit);
            repository.insertDraft(draft, repository.loadConfig(sourceId));
            return draft;
        });
    }

    public void enterShadow(UUID versionId) { transition(versionId, StrategyVersionStatus.SHADOW); }

    public void retire(UUID versionId) { transition(versionId, StrategyVersionStatus.RETIRED); }

    private void transition(UUID versionId, StrategyVersionStatus target) {
        transactions.executeWithoutResult(ignored -> {
            var initial = repository.loadVersion(versionId);
            var strategy = repository.lockStrategy(initial.strategyId()).strategy();
            var current = repository.loadVersion(versionId);
            if (!StrategyVersionTransitions.isAllowed(current.status(), target))
                throw new IllegalStateException("Invalid StrategyVersion transition");
            repository.transition(versionId, current.status(), target, clock.now());
            if (target == StrategyVersionStatus.RETIRED
                    && strategy.currentChampionVersionId().filter(versionId::equals).isPresent())
                repository.setChampion(strategy.strategyId(), null, clock.now());
        });
    }

    /** Internal primitive for the future Promotion Gate; no HTTP or automatic caller. */
    public void promoteAuthorizedShadow(UUID versionId, long expectedStrategyRevision) {
        transactions.executeWithoutResult(ignored -> {
            var initial = repository.loadVersion(versionId);
            var locked = repository.lockStrategy(initial.strategyId());
            if (locked.rowVersion() != expectedStrategyRevision)
                throw new IllegalStateException("Strategy revision conflict");
            var strategy = locked.strategy();
            var current = repository.loadVersion(versionId);
            if (current.status() != StrategyVersionStatus.SHADOW)
                throw new IllegalStateException("Only SHADOW can become Champion");
            // A competing promotion that committed while we waited is a conflict, not a second winner.
            if (strategy.currentChampionVersionId().isPresent()) {
                var old = repository.currentChampion(strategy.strategyId()).orElseThrow();
                if (!old.strategyVersionId().equals(strategy.currentChampionVersionId().orElseThrow()))
                    throw new IllegalStateException("Champion reference is inconsistent");
                repository.transition(old.strategyVersionId(), StrategyVersionStatus.CHAMPION,
                        StrategyVersionStatus.RETIRED, clock.now());
            }
            repository.transition(versionId, StrategyVersionStatus.SHADOW, StrategyVersionStatus.CHAMPION, clock.now());
            repository.setChampion(strategy.strategyId(), versionId, clock.now());
        });
    }
}
