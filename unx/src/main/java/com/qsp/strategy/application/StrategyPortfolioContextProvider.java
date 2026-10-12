package com.qsp.strategy.application;

import com.qsp.strategy.domain.context.PortfolioContext;
import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.context.ExecutionMode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Read-only M4 adapter boundary. Absence means financial context is unavailable. */
public interface StrategyPortfolioContextProvider {
    Optional<Context> load(UUID strategyVersionId, String symbol, Instant asOfMarketTime,
            ExecutionMode executionMode, String runScope);

    default Optional<Context> load(UUID strategyVersionId, String symbol, String interval,
            Instant asOfMarketTime, ExecutionMode executionMode, String runScope, String exitMode) {
        return load(strategyVersionId, symbol, asOfMarketTime, executionMode, runScope);
    }

    default List<UUID> originVersions(String symbol, ExecutionMode executionMode, String runScope) {
        return List.of();
    }

    record Context(List<PositionContext> positions, PortfolioContext portfolio) {
        public Context { positions = List.copyOf(positions); }
    }
}
