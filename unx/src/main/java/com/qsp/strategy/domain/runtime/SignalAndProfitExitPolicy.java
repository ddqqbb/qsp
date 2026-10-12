package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;
import java.util.Map;

public final class SignalAndProfitExitPolicy implements ExitPolicy {
    @Override public ExitMode mode() { return ExitMode.SIGNAL_AND_PROFIT; }

    @Override public StrategyDecision evaluate(PositionContext position, SignalEdge edge, ExitDefinition definition) {
        var threshold = ((ExitDefinition.SignalAndProfit) definition).minProfitRate();
        if (!position.exitProfit().qualified())
            return ExitPolicyDecisions.notReady(position, edge);
        boolean sellEdge = edge == SignalEdge.SELL_CANDIDATE;
        boolean profitEligible = position.exitProfit().reaches(threshold);
        var reason = !sellEdge ? ReasonCode.NO_SIGNAL_EDGE
                : profitEligible ? ReasonCode.SELL_SIGNAL_EDGE : ReasonCode.PROFIT_NOT_ELIGIBLE;
        return ExitPolicyDecisions.decision(position, edge,
                sellEdge && profitEligible ? DecisionType.SELL : DecisionType.HOLD,
                reason, Map.of("exit.minProfitRate", threshold));
    }
}
