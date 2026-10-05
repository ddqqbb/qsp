package com.qsp.strategy.domain.version;

import java.util.Objects;

/** Structural lifecycle matrix only; this does not authorize a transition. */
public final class StrategyVersionTransitions {
    private StrategyVersionTransitions() { }

    public static boolean isAllowed(StrategyVersionStatus from, StrategyVersionStatus to) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        return switch (from) {
            case DRAFT -> to == StrategyVersionStatus.CANDIDATE;
            case CANDIDATE -> to == StrategyVersionStatus.SHADOW || to == StrategyVersionStatus.RETIRED;
            case SHADOW -> to == StrategyVersionStatus.CHAMPION || to == StrategyVersionStatus.RETIRED;
            case CHAMPION -> to == StrategyVersionStatus.RETIRED;
            case RETIRED -> false;
        };
    }
}
