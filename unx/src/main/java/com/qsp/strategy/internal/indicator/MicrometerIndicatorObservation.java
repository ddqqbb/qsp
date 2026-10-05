package com.qsp.strategy.internal.indicator;

import com.qsp.strategy.domain.indicator.IndicatorContext;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorObservation;
import com.qsp.strategy.domain.indicator.IndicatorResult;
import com.qsp.strategy.domain.indicator.IndicatorFailure;
import com.qsp.strategy.domain.indicator.IndicatorStatus;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Low-cardinality telemetry for a caller-supplied IndicatorEngine. */
public final class MicrometerIndicatorObservation implements IndicatorObservation {
    private static final Logger LOG = LoggerFactory.getLogger(MicrometerIndicatorObservation.class);
    private final MeterRegistry meters;

    public MicrometerIndicatorObservation(MeterRegistry meters) {
        this.meters = Objects.requireNonNull(meters);
    }

    @Override
    public void calculated(IndicatorContext context, IndicatorDefinition definition,
            IndicatorResult result, long durationNanos, Throwable cause) {
        String type = definition.type().name();
        String status = result.status().name();
        try {
            meters.counter("qsp.strategy.indicator.calculations", "indicatorType", type,
                    "result", status).increment();
            if (result.status() == IndicatorStatus.FAILED)
                meters.counter("qsp.strategy.indicator.failures", "indicatorType", type,
                        "result", status).increment();
            if (result.status() == IndicatorStatus.NOT_READY)
                meters.counter("qsp.strategy.indicator.not_ready", "indicatorType", type,
                        "result", status).increment();
            meters.timer("qsp.strategy.indicator.duration", "indicatorType", type,
                    "result", status).record(durationNanos, TimeUnit.NANOSECONDS);
        } catch (RuntimeException metricFailure) {
            LOG.warn("indicator_metric_failure indicatorType={} result={}", type, status, metricFailure);
        }
        if (cause != null && result.reason() == IndicatorFailure.CALCULATION_FAILED) {
            LOG.error("indicator_calculation_failure strategyVersionId={} symbol={} interval={} asOf={} "
                    + "indicatorType={} indicatorKey={} reasonCode={}", context.strategyVersionId(),
                    context.symbol(), context.interval(), context.asOfKlineOpenTime(), type,
                    definition.key(), result.reason(), cause);
        }
    }
}
