package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.context.TrailingPeakInput;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;
import java.util.Map;
import java.math.BigDecimal;

/** Pure exact v2 trailing comparison; Portfolio alone admits and persists the peak. */
public final class TrailingProfitExitPolicy implements ExitPolicy {
    @Override public ExitMode mode() { return ExitMode.TRAILING_PROFIT; }

    @Override public StrategyDecision evaluate(PositionContext position, SignalEdge edge, ExitDefinition definition) {
        if (definition instanceof ExitDefinition.TrailingProfitV2 v2)
            return evaluateV2(position, edge, v2);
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

    private static StrategyDecision evaluateV2(PositionContext position, SignalEdge edge,
            ExitDefinition.TrailingProfitV2 definition) {
        var peak = position.trailingPeak();
        if (peak == null) return ExitPolicyDecisions.decision(position, edge, DecisionType.HOLD,
                ReasonCode.PEAK_NOT_READY, Map.of());
        if (peak.status() != TrailingPeakInput.Status.FRESH) {
            var reason = switch (peak.status()) {
                case LEGACY_UNQUALIFIED -> ReasonCode.PEAK_LEGACY_UNQUALIFIED;
                case OUT_OF_ORDER -> ReasonCode.PEAK_OUT_OF_ORDER;
                case REPLAY -> ReasonCode.PEAK_OBSERVATION_REPLAY;
                case CONFLICT -> ReasonCode.PEAK_PROOF_CONFLICT;
                case NOT_READY -> ReasonCode.PEAK_NOT_READY;
                case FRESH -> throw new IllegalStateException("fresh peak was not accepted");
            };
            return ExitPolicyDecisions.decision(position, edge, DecisionType.HOLD, reason, Map.of());
        }
        BigDecimal p = position.exitProfit().fullNetProfit();
        BigDecimal c = position.exitProfit().originalCost();
        BigDecimal pp = peak.peakProfit();
        BigDecimal cp = peak.peakCost();
        ReasonCode reason;
        DecisionType type = DecisionType.HOLD;
        // Every admitted Peak was itself a qualified current P/C observation.
        // Thus monotonic Peak >= A proves a prior exact P >= C*A activation;
        // activation remains reconstructible after drawdown and restart.
        if (pp.compareTo(cp.multiply(definition.activationProfitRate())) < 0)
            reason = ReasonCode.TRAILING_NOT_ACTIVATED;
        else if (pp.multiply(c).subtract(p.multiply(cp)).compareTo(
                definition.trailingDrawdownRate().multiply(cp).multiply(c)) < 0)
            reason = ReasonCode.TRAILING_DRAWDOWN_NOT_REACHED;
        else if (p.compareTo(c.multiply(definition.minimumExitProfitRate())) < 0)
            reason = ReasonCode.TRAILING_MINIMUM_NOT_REACHED;
        else if (definition.requireSellSignal() && edge != SignalEdge.SELL_CANDIDATE)
            reason = ReasonCode.TRAILING_SIGNAL_NOT_PRESENT;
        else {
            reason = ReasonCode.TRAILING_STOP_TRIGGERED;
            type = DecisionType.SELL;
        }
        return ExitPolicyDecisions.trailingDecision(position, edge, type, reason,
                definition, pp, cp);
    }
}
