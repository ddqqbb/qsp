package com.qsp.infrastructure.time;

import com.qsp.common.time.QspClock;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Component;

/** Production business clock backed by the UTC system clock. */
@Component
public final class SystemQspClock implements QspClock {

    private final Clock clock = Clock.systemUTC();

    @Override
    public Instant now() {
        return clock.instant();
    }
}
