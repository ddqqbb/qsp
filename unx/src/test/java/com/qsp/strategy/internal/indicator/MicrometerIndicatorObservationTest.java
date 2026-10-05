package com.qsp.strategy.internal.indicator;

import com.qsp.strategy.domain.indicator.IndicatorContext;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorFailure;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorResult;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.indicator.IndicatorValue;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MicrometerIndicatorObservationTest {
    @Test void recordsLowCardinalityOutcomeMetrics() {
        var meters = new SimpleMeterRegistry();
            var observer = new MicrometerIndicatorObservation(meters);
            var definition = IndicatorDefinition.of(IndicatorType.EMA,
                    Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1");
            var context = new IndicatorContext(UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m", Instant.EPOCH,
                    Duration.ofMinutes(15), List.of());
            observer.calculated(context, definition, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                    1000, null);
            observer.calculated(context, definition,
                    IndicatorResult.notReady(IndicatorFailure.INSUFFICIENT_HISTORY, "warm-up"), 2000, null);
            observer.calculated(context, definition,
                    IndicatorResult.failed(IndicatorFailure.UNSUPPORTED_INDICATOR, "unsupported"), 3000, null);
            assertEquals(1, meters.get("qsp.strategy.indicator.calculations")
                    .tag("result", "READY").counter().count());
            assertEquals(1, meters.get("qsp.strategy.indicator.not_ready").counter().count());
            assertEquals(1, meters.get("qsp.strategy.indicator.failures").counter().count());
            assertEquals(1, meters.get("qsp.strategy.indicator.duration")
                    .tag("result", "READY").timer().count());
            assertEquals(Map.of("indicatorType", "EMA", "result", "READY"),
                    meters.get("qsp.strategy.indicator.calculations").tag("result", "READY")
                            .counter().getId().getTags().stream().collect(java.util.stream.Collectors.toMap(
                                    io.micrometer.core.instrument.Tag::getKey,
                                    io.micrometer.core.instrument.Tag::getValue)));
        meters.close();
    }
}
