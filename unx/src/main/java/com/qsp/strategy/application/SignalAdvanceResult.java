package com.qsp.strategy.application;

import com.qsp.strategy.domain.signal.SignalSnapshot;

public record SignalAdvanceResult(Outcome outcome, SignalSnapshot snapshot, boolean freshEdge) {
    public enum Outcome { FIRST_ACCEPTED, ADVANCED, AUDIT_ONLY, DUPLICATE_SAME_AS_OF, STALE_SIGNAL_EVALUATION }
}
