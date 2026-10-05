package com.qsp.strategy.domain.signal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SignalEdgeDetectorTest {
    @Test void fullV1Matrix() {
        var detector = new SignalEdgeDetector();
        for (SignalState current : SignalState.values())
            assertEquals(SignalEdge.NONE, detector.detect(Optional.empty(), current));
        for (SignalState previous : SignalState.values()) {
            for (SignalState current : SignalState.values()) {
                SignalEdge expected = current == SignalState.GREEN && previous != SignalState.GREEN
                        ? SignalEdge.BUY_TRIGGER : previous == SignalState.GREEN && current == SignalState.RED
                        ? SignalEdge.SELL_CANDIDATE : SignalEdge.NONE;
                assertEquals(expected, detector.detect(Optional.of(previous), current));
            }
        }
    }
}
