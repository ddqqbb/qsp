package com.qsp.strategy.internal.signal;

import com.qsp.strategy.application.SignalAdvanceResult;
import com.qsp.strategy.application.SignalEvaluationUseCase;
import com.qsp.strategy.application.SignalObservation;
import com.qsp.strategy.domain.signal.SignalCalculationStatus;
import com.qsp.strategy.domain.signal.SignalEdge;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Objects;

public final class MicrometerSignalObservation implements SignalObservation {
    private final MeterRegistry meters;

    public MicrometerSignalObservation(MeterRegistry meters) { this.meters = Objects.requireNonNull(meters); }

    @Override public void record(SignalCalculationStatus status, SignalEdge edge,
            SignalAdvanceResult.Outcome outcome, SignalEvaluationUseCase.Mode mode) {
        try {
            meters.counter("qsp.signal.evaluations", "status", status.name(),
                    "outcome", outcome.name(), "mode", mode.name()).increment();
            if (outcome == SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION)
                meters.counter("qsp.signal.stale", "mode", mode.name()).increment();
            if (edge != null && edge != SignalEdge.NONE
                    && (outcome == SignalAdvanceResult.Outcome.FIRST_ACCEPTED
                        || outcome == SignalAdvanceResult.Outcome.ADVANCED))
                meters.counter("qsp.signal.edges", "edge", edge.name(), "mode", mode.name()).increment();
        } catch (RuntimeException ignored) {
            // Metric failure has no authority over the persisted Signal transition.
        }
    }
}
