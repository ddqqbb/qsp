package com.qsp.strategy.support;

import com.qsp.strategy.domain.version.Strategy;
import com.qsp.strategy.domain.version.StrategyStatus;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Minimal active strategy; tests supply their own identity and frozen time. */
public final class StrategyFixture {
    private StrategyFixture() { }

    public static Strategy active(UUID id, String name, Instant at) {
        return new Strategy(id, name, "fixture", StrategyStatus.ACTIVE, Optional.empty(), at, at);
    }
}
