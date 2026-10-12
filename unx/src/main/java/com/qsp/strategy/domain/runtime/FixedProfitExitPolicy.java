package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;
import java.util.Map;

public final class FixedProfitExitPolicy implements ExitPolicy {
    @Override public ExitMode mode() { return ExitMode.FIXED_PROFIT; }

    @Override public StrategyDecision evaluate(PositionContext position, SignalEdge edge, ExitDefinition definition) {
        var threshold = ((ExitDefinition.FixedProfit) definition).minProfitRate();
        if (!position.exitProfit().qualified())
            return ExitPolicyDecisions.notReady(position, edge);
        boolean reached = position.exitProfit().reaches(threshold);
        return ExitPolicyDecisions.decision(position, edge, reached ? DecisionType.SELL : DecisionType.HOLD,
                reached ? ReasonCode.PROFIT_TARGET_REACHED : ReasonCode.PROFIT_NOT_ELIGIBLE,
                Map.of("exit.minProfitRate", threshold));
    }
}
