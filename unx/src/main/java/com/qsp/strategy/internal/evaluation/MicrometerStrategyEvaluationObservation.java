package com.qsp.strategy.internal.evaluation;

import com.qsp.strategy.application.StrategyEvaluationObservation;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.decision.DecisionType;
import com.qsp.strategy.domain.decision.StrategyEvaluationStatus;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Objects;

public final class MicrometerStrategyEvaluationObservation implements StrategyEvaluationObservation {
    private final MeterRegistry meters;
    public MicrometerStrategyEvaluationObservation(MeterRegistry meters) {
        this.meters = Objects.requireNonNull(meters);
    }
    @Override public void evaluation(ExecutionMode mode, StrategyEvaluationStatus status) {
        safe(() -> {
            meters.counter("qsp.strategy.evaluations", "mode", mode.name(), "status", status.name()).increment();
            if (status == StrategyEvaluationStatus.FAILED)
                meters.counter("qsp.strategy.evaluation_failed", "mode", mode.name()).increment();
            if (status == StrategyEvaluationStatus.SKIPPED)
                meters.counter("qsp.strategy.evaluation_skipped", "mode", mode.name()).increment();
        });
    }
    @Override public void decision(ExecutionMode mode, DecisionType type) {
        safe(() -> meters.counter("qsp.strategy.decisions", "mode", mode.name(),
                "type", type.name()).increment());
    }
    @Override public void publication(String eventType, String outcome) {
        safe(() -> meters.counter("qsp.strategy.event_publications", "event", eventType,
                "outcome", outcome).increment());
    }
    private static void safe(Runnable action) {
        try { action.run(); } catch (RuntimeException ignored) { /* metrics are never business authority */ }
    }
}
