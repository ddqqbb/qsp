package com.qsp.strategy.domain.indicator;

public record HistoryRequirement(int closedBars, boolean priorCloseRequired) {
    public HistoryRequirement {
        if (closedBars < 1)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
    }

    public int totalClosedBars() { return Math.addExact(closedBars, priorCloseRequired ? 1 : 0); }
}
