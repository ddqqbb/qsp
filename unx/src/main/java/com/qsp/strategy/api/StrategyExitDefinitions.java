package com.qsp.strategy.api;

import java.util.Optional;
import java.util.UUID;

/** Resolves an immutable reference from the originating frozen StrategyVersion. */
public interface StrategyExitDefinitions {
    Optional<String> referenceForFrozenVersion(UUID strategyVersionId);
}
