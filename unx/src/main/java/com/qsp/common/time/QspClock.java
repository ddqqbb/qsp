package com.qsp.common.time;

import java.time.Instant;

/** Canonical source of current business time. */
public interface QspClock {

    Instant now();
}
