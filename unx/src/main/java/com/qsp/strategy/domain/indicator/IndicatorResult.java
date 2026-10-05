package com.qsp.strategy.domain.indicator;

public record IndicatorResult(IndicatorStatus status, IndicatorValue value,
        IndicatorFailure reason, String detail) {
    public IndicatorResult {
        if (status == null || (status == IndicatorStatus.READY) != (value != null)
                || (status == IndicatorStatus.READY) == (reason != null)
                || (status == IndicatorStatus.NOT_READY && reason != IndicatorFailure.INSUFFICIENT_HISTORY
                    && reason != IndicatorFailure.INVALID_MARKET_INPUT)
                || (status == IndicatorStatus.FAILED && reason == IndicatorFailure.INSUFFICIENT_HISTORY)
                || detail == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_RESULT);
    }

    public static IndicatorResult ready(IndicatorValue value) {
        return new IndicatorResult(IndicatorStatus.READY, value, null, "");
    }

    public static IndicatorResult notReady(IndicatorFailure reason, String detail) {
        return new IndicatorResult(IndicatorStatus.NOT_READY, null, reason, detail);
    }

    public static IndicatorResult failed(IndicatorFailure reason, String detail) {
        return new IndicatorResult(IndicatorStatus.FAILED, null, reason, detail);
    }
}
