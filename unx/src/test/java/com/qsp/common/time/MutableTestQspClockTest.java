package com.qsp.common.time;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MutableTestQspClockTest {

    @Test
    void holdsExactInstantUntilExplicitlyAdvanced() {
        Instant initial = Instant.parse("2026-09-30T12:34:56.789Z");
        MutableTestQspClock clock = new MutableTestQspClock(initial);

        assertEquals(initial, clock.now());
        assertEquals(initial, clock.now());

        clock.advance(Duration.ofMillis(211));
        assertEquals(Instant.parse("2026-09-30T12:34:57Z"), clock.now());
    }
}
