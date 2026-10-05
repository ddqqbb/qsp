package com.qsp.strategy.domain.signal;

import java.util.Objects;
import java.util.Optional;

/** V1 transition table; absence establishes a baseline. */
public final class SignalEdgeDetector {
    public SignalEdge detect(Optional<SignalState> previous, SignalState current) {
        Objects.requireNonNull(previous, "previous");
        Objects.requireNonNull(current, "current");
        if (current == SignalState.GREEN
                && (previous.orElse(null) == SignalState.RED
                    || previous.orElse(null) == SignalState.NEUTRAL))
            return SignalEdge.BUY_TRIGGER;
        if (previous.orElse(null) == SignalState.GREEN && current == SignalState.RED)
            return SignalEdge.SELL_CANDIDATE;
        return SignalEdge.NONE;
    }
}
