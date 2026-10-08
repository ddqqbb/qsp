package com.qsp.strategy.application;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.context.StrategyConfigSnapshot;
import com.qsp.strategy.domain.version.Strategy;
import com.qsp.strategy.domain.version.StrategyVersion;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persistence operations called inside the application's transaction. */
public interface StrategyVersionRepository {
    void insertStrategy(Strategy strategy);
    LockedStrategy lockStrategy(UUID strategyId);
    Optional<Strategy> findStrategy(UUID strategyId);
    /** Stable enumeration of top-level strategy identities for LIVE selection. */
    List<Strategy> listStrategies();
    int nextVersionNumber(UUID strategyId);
    void insertDraft(StrategyVersion version, StrategyConfig config);
    StrategyVersion loadVersion(UUID id);
    Optional<StrategyVersion> findVersion(UUID id);
    StrategyConfig loadConfig(UUID versionId);
    void replaceDraft(StrategyVersion version, StrategyConfig config);
    void freeze(StrategyVersion frozen, StrategyConfigSnapshot snapshot, Instant frozenAt);
    void transition(UUID versionId, StrategyVersionStatus expected, StrategyVersionStatus target, Instant at);
    void setChampion(UUID strategyId, UUID championId, Instant at);
    Optional<StrategyVersion> currentChampion(UUID strategyId);
    Optional<StrategyConfigSnapshot> findSnapshot(UUID versionId);

    record LockedStrategy(Strategy strategy, long rowVersion) { }
}
