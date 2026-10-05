package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.StrategyContext;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.version.StrategyVersion;

/** Shared pure evaluation contract for every execution mode. */
public interface StrategyRuntime {
    StrategyEvaluationResult evaluate(StrategyContext context, StrategyVersion strategyVersion);
}
