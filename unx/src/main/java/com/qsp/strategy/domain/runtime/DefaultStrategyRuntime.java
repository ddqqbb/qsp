package com.qsp.strategy.domain.runtime;

import com.qsp.market.api.MarketReadiness;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.InvalidStrategyContextException;
import com.qsp.strategy.domain.context.StrategyContext;
import com.qsp.strategy.domain.decision.DecisionEvidence;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.ReasonCode;
import com.qsp.strategy.domain.decision.StrategyDecision;
import com.qsp.strategy.domain.decision.StrategyEvaluationResult;
import com.qsp.strategy.domain.indicator.IndicatorStatus;
import com.qsp.strategy.domain.signal.SignalCalculationStatus;
import com.qsp.strategy.domain.signal.SignalEdge;
import com.qsp.strategy.domain.signal.SignalEdgeDetector;
import com.qsp.strategy.domain.version.StrategyVersion;
import com.qsp.strategy.domain.version.StrategyVersionStatus;
import java.util.List;
import java.util.Map;

import static com.qsp.strategy.domain.context.InvalidStrategyContextException.Reason;

/** Stateless B01 core. Position-specific exit policy belongs to B02. */
public final class DefaultStrategyRuntime implements StrategyRuntime {
    @Override
    public StrategyEvaluationResult evaluate(StrategyContext context, StrategyVersion strategyVersion) {
        validate(context, strategyVersion);

        if (context.executionMode() == ExecutionMode.LIVE
                && context.marketSnapshot().readiness() != MarketReadiness.READY) {
            return result(DecisionType.SKIP, ReasonCode.MARKET_DATA_NOT_READY,
                    Map.of("market.readiness", context.marketSnapshot().readiness().name()));
        }

        // Failure wins over not-ready when both are present in a frozen snapshot.
        var indicators = context.indicatorSnapshot();
        if (indicators.status() == com.qsp.strategy.domain.indicator.IndicatorSnapshotStatus.FAILED) {
            throw new StrategyCalculationFailureException(
                    StrategyCalculationFailureException.Source.INDICATOR, "SNAPSHOT_FAILED");
        }
        for (var requirement : strategyVersion.indicatorRequirements()) {
            if (!requirement.required()) continue;
            var indicator = indicators.results().get(requirement.definition().key());
            if (indicator != null && indicator.status() == IndicatorStatus.FAILED) {
                throw new StrategyCalculationFailureException(
                        StrategyCalculationFailureException.Source.INDICATOR, indicator.reason().name());
            }
        }
        for (var requirement : strategyVersion.indicatorRequirements()) {
            if (!requirement.required()) continue;
            var indicator = indicators.results().get(requirement.definition().key());
            if (indicator == null || indicator.status() == IndicatorStatus.NOT_READY) {
                return result(DecisionType.SKIP, ReasonCode.INDICATOR_NOT_READY,
                        Map.of("indicator.alias", requirement.alias()));
            }
        }

        var signal = context.signalSnapshot();
        if (signal.status() == SignalCalculationStatus.FAILED) {
            throw new StrategyCalculationFailureException(
                    StrategyCalculationFailureException.Source.SIGNAL,
                    signal.evidence().failure().orElseThrow().name());
        }
        if (signal.status() == SignalCalculationStatus.NOT_READY) {
            return result(DecisionType.SKIP, ReasonCode.INDICATOR_NOT_READY,
                    Map.of("signal.status", "NOT_READY"));
        }
        var edge = signal.signalEdge().orElseThrow(() -> invalid(Reason.SIGNAL_EDGE_MISSING));
        if (new SignalEdgeDetector().detect(signal.previousSignalState(), signal.signalState().orElseThrow()) != edge)
            throw invalid(Reason.SIGNAL_EDGE_MISMATCH);
        return switch (edge) {
            case BUY_TRIGGER -> result(DecisionType.BUY, ReasonCode.BUY_SIGNAL_EDGE,
                    Map.of("signal.edge", edge.name(), "signal.state", signal.signalState().orElseThrow().name()));
            case NONE -> result(DecisionType.NO_ACTION, ReasonCode.NO_SIGNAL_EDGE,
                    Map.of("signal.edge", edge.name()));
            case SELL_CANDIDATE -> result(DecisionType.NO_ACTION,
                    context.positionContexts().isEmpty() ? ReasonCode.POSITION_NOT_FOUND : ReasonCode.SELL_SIGNAL_EDGE,
                    Map.of("signal.edge", edge.name()));
        };
    }

    private static void validate(StrategyContext context, StrategyVersion version) {
        if (context == null || version == null) throw invalid(Reason.MISSING_PART);
        var config = context.strategyConfigSnapshot();
        if (!version.strategyVersionId().equals(config.strategyVersionId()))
            throw invalid(Reason.STRATEGY_VERSION_MISMATCH);
        if (!version.configSnapshotId().equals(config.configSnapshotId()))
            throw invalid(Reason.CONFIG_SNAPSHOT_MISMATCH);
        if (version.status() == StrategyVersionStatus.DRAFT
                || version.definitionHash().isEmpty() || config.configHash().isEmpty())
            throw invalid(Reason.VERSION_NOT_FROZEN);
        if (!version.strategyVersionId().equals(context.indicatorSnapshot().strategyVersionId())
                || !version.strategyVersionId().equals(context.signalSnapshot().strategyVersionId()))
            throw invalid(Reason.STRATEGY_VERSION_MISMATCH);
        if (!version.signalDefinition().schemaVersion().equals(context.signalSnapshot().definitionSchemaVersion()))
            throw invalid(Reason.SIGNAL_DEFINITION_MISMATCH);
        if (!context.marketSnapshot().asOfKlineOpenTime().equals(context.indicatorSnapshot().asOfKlineOpenTime())
                || !context.marketSnapshot().asOfKlineOpenTime().equals(context.signalSnapshot().asOfKlineOpenTime()))
            throw invalid(Reason.SNAPSHOT_AS_OF_MISMATCH);
        // W01's StrategyContext constructor already checks symbol, interval, market time,
        // version scope and future Indicator/Signal/Position facts.
    }

    private static InvalidStrategyContextException invalid(Reason reason) {
        return new InvalidStrategyContextException(reason);
    }

    private static StrategyEvaluationResult result(DecisionType type, ReasonCode reason,
            Map<String, String> facts) {
        return new StrategyEvaluationResult(List.of(new StrategyDecision(type, null, reason,
                List.of(), new DecisionEvidence(facts, Map.of(), Map.of()))));
    }
}
