package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

final class ExitPolicyDecisions {
    private ExitPolicyDecisions() {}

    static StrategyDecision decision(PositionContext position, SignalEdge edge, DecisionType type, ReasonCode reason,
            Map<String, BigDecimal> thresholds) {
        var decimals = new java.util.TreeMap<String, BigDecimal>(thresholds);
        decimals.put("profit.currentNetRate", position.currentNetProfitRate());
        return new StrategyDecision(type, position.positionId(), reason, List.of(),
                new DecisionEvidence(Map.of("exit.mode", position.exitMode(),
                        "position.id", position.positionId().toString(),
                        "signal.edge", edge.name()), decimals, Map.of()));
    }
}
