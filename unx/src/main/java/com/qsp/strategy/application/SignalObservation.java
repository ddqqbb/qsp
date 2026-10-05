package com.qsp.strategy.application;

import com.qsp.strategy.domain.signal.SignalCalculationStatus;
import com.qsp.strategy.domain.signal.SignalEdge;

/** Best-effort low-cardinality evaluation counters. */
public interface SignalObservation {
    void record(SignalCalculationStatus status, SignalEdge edge,
            SignalAdvanceResult.Outcome outcome, SignalEvaluationUseCase.Mode mode);
}
