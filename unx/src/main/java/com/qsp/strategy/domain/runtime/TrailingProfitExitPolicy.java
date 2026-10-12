package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;
import java.util.Map;

/** M3 observes a frozen peak; the missing minimum-exit rule defers SELL to M4. */
public final class TrailingProfitExitPolicy implements ExitPolicy {
    @Override public ExitMode mode() { return ExitMode.TRAILING_PROFIT; }

    @Override public StrategyDecision evaluate(PositionContext position, SignalEdge edge, ExitDefinition definition) {
        if (definition instanceof ExitDefinition.TrailingProfitV2)
            return ExitPolicyDecisions.decision(position, edge, DecisionType.HOLD,
                    ReasonCode.TRAILING_NOT_ACTIVATED, Map.of());
        var trailing = (ExitDefinition.TrailingProfit) definition;
        var peak = position.highestProfitRate();
        var current = position.currentNetProfitRate();
        var drawdown = peak.subtract(current);
        var reason = peak.compareTo(trailing.activationRate()) < 0
                ? ReasonCode.TRAILING_NOT_ACTIVATED
                : drawdown.compareTo(trailing.drawdownRate()) < 0
                    ? ReasonCode.TRAILING_DRAWDOWN_NOT_REACHED : ReasonCode.TRAILING_ACTIVE;
        return ExitPolicyDecisions.decision(position, edge, DecisionType.HOLD, reason,
                Map.of("exit.activationRate", trailing.activationRate(),
                        "exit.drawdownRate", trailing.drawdownRate(),
                        "profit.highestRate", peak, "profit.drawdownRate", drawdown));
    }
}
