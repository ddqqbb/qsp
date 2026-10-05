package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;

/** Pure candidate evaluation over caller-supplied, immutable valuation facts. */
public interface ExitPolicy {
    ExitMode mode();
    StrategyDecision evaluate(PositionContext position, SignalEdge edge, ExitDefinition definition);
}
