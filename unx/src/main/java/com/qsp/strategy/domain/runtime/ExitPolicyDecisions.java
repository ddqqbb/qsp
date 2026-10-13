package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.version.ExitDefinition;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

final class ExitPolicyDecisions {
    private ExitPolicyDecisions() {}

    static StrategyDecision decision(PositionContext position, SignalEdge edge, DecisionType type, ReasonCode reason,
            Map<String, BigDecimal> thresholds) {
        var decimals = new TreeMap<String, BigDecimal>(thresholds);
        var text = new TreeMap<String, String>(Map.of("exit.mode", position.exitMode(),
                "position.id", position.positionId().toString(), "position.state", position.state(),
                "signal.edge", edge.name()));
        if (position.exitProfit().qualified()) {
            decimals.put("profit.originalCost", position.exitProfit().originalCost());
            decimals.put("profit.fullNet", position.exitProfit().fullNetProfit());
        }
        sourceProof(text, position);
        return new StrategyDecision(type, position.positionId(), reason, List.of(),
                new DecisionEvidence(text, decimals, Map.of()));
    }

    static StrategyDecision notReady(PositionContext position, SignalEdge edge) {
        var input = position.exitProfit();
        var text = new TreeMap<String, String>(Map.of("exit.mode", position.exitMode(),
                "position.id", position.positionId().toString(), "position.state", position.state(),
                "signal.edge", edge.name()));
        String codes = String.join(",", input.sourceReasons());
        for (int i = 0, part = 0; i < codes.length(); i += 240, part++)
            text.put("w07.reasons." + part, codes.substring(i, Math.min(i + 240, codes.length())));
        sourceProof(text, position);
        return new StrategyDecision(DecisionType.HOLD, position.positionId(),
                input.unavailablePrimary(), input.unavailableSecondary(),
                new DecisionEvidence(text, Map.of(), Map.of()));
    }

    static StrategyDecision trailingDecision(PositionContext position, SignalEdge edge,
            DecisionType type, ReasonCode reason, ExitDefinition.TrailingProfitV2 definition,
            BigDecimal peakProfit, BigDecimal peakCost) {
        var proof = position.exitProfit();
        var text = new TreeMap<String, String>();
        text.put("position.state", position.state());
        text.put("signal.edge", edge.name());
        text.put("profit.sourceHash", proof.sourceHash());
        text.put("profit.proofIdentityHash", proof.sourceIdentity().proofIdentityHash());
        text.put("profit.snapshotId", proof.sourceIdentity().snapshotId().toString());
        text.put("profit.positionRevision", Long.toString(proof.sourceIdentity().positionRevision()));
        text.put("peak.observationKeyHash", position.trailingPeak().observationKeyHash());
        var decimals = new TreeMap<String, BigDecimal>();
        decimals.put("profit.originalCost", proof.originalCost());
        decimals.put("profit.fullNet", proof.fullNetProfit());
        decimals.put("profit.peakNet", peakProfit);
        decimals.put("profit.peakCost", peakCost);
        decimals.put("exit.activationRate", definition.activationProfitRate());
        decimals.put("exit.drawdownRate", definition.trailingDrawdownRate());
        decimals.put("exit.minimumRate", definition.minimumExitProfitRate());
        return new StrategyDecision(type, position.positionId(), reason, List.of(),
                new DecisionEvidence(text, decimals, Map.of()));
    }

    private static void sourceProof(Map<String, String> text, PositionContext position) {
        var proof = position.exitProfit();
        if (proof.sourceHash() == null) return;
        text.put("profit.sourceHash", proof.sourceHash());
        text.put("profit.proofIdentityHash", proof.sourceIdentity().proofIdentityHash());
        text.put("profit.snapshotId", proof.sourceIdentity().snapshotId().toString());
        text.put("profit.positionRevision", Long.toString(proof.sourceIdentity().positionRevision()));
        if (proof.peakHash() != null) text.put("profit.peakHash", proof.peakHash());
    }
}
