package com.qsp.common.time;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Explicitly controlled clock for deterministic tests; never a Spring bean. */
public final class MutableTestQspClock implements QspClock {

    private Instant current;

    public MutableTestQspClock(Instant initial) {
        current = Objects.requireNonNull(initial);
    }

    @Override
    public Instant now() {
        return current;
    }

    public void advance(Duration duration) {
        current = current.plus(Objects.requireNonNull(duration));
    }

    public void set(Instant instant) {
        current = Objects.requireNonNull(instant);
    }
}
