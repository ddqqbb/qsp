package com.qsp.strategy.domain.indicator;

/** Best-effort telemetry boundary. Implementations must not alter calculation outcomes. */
public interface IndicatorObservation {
    void calculated(IndicatorContext context, IndicatorDefinition definition,
            IndicatorResult result, long durationNanos, Throwable cause);

    IndicatorObservation NONE = (context, definition, result, durationNanos, cause) -> { };
}
