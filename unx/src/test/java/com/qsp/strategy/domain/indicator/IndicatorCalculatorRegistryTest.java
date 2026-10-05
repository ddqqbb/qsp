package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndicatorCalculatorRegistryTest {
    @Test void fakeCalculatorShowsPureExtensibilityAndStableLookup() {
        var fake = new FixedCalculator(IndicatorType.EMA);
        var registry = new IndicatorCalculatorRegistry(List.of(fake));
        var definition = IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1");
        assertSame(fake, registry.resolve(IndicatorType.EMA));
        assertSame(fake, registry.resolve(IndicatorType.EMA));
        assertEquals(new HistoryRequirement(9, false), fake.historyRequirement(definition));
        assertEquals(IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.TEN)),
                fake.calculate(new IndicatorContext(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m",
                        java.time.Instant.EPOCH, java.time.Duration.ofMinutes(15), List.of()), definition));
        assertEquals(IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.TEN)),
                fake.calculate(new IndicatorContext(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"), "BTCUSDT", "15m",
                        java.time.Instant.EPOCH, java.time.Duration.ofMinutes(15), List.of()), definition));
    }

    @Test void registryRejectsInvalidRegistrationsAndMissingTypes() {
        var empty = new IndicatorCalculatorRegistry(List.of());
        assertReason(InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR,
                () -> empty.resolve(IndicatorType.EMA));
        assertReason(InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR,
                () -> empty.resolve(null));
        assertReason(InvalidIndicatorException.Reason.DUPLICATE_CALCULATOR,
                () -> new IndicatorCalculatorRegistry(List.of(
                        new FixedCalculator(IndicatorType.EMA),
                        new FixedCalculator(IndicatorType.EMA))));
        var withNull = new ArrayList<IndicatorCalculator>();
        withNull.add(null);
        assertReason(InvalidIndicatorException.Reason.INVALID_DEFINITION,
                () -> new IndicatorCalculatorRegistry(withNull));
        assertReason(InvalidIndicatorException.Reason.INVALID_DEFINITION,
                () -> new IndicatorCalculatorRegistry(List.of(new FixedCalculator(null))));
        assertReason(InvalidIndicatorException.Reason.INVALID_DEFINITION,
                () -> new IndicatorCalculatorRegistry(null));
        var supplied = new ArrayList<IndicatorCalculator>();
        supplied.add(new FixedCalculator(IndicatorType.EMA));
        var registry = new IndicatorCalculatorRegistry(supplied);
        supplied.clear();
        assertEquals(IndicatorType.EMA, registry.resolve(IndicatorType.EMA).type());
        assertReason(InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR,
                () -> registry.resolve(IndicatorType.RSI));
    }

    private record FixedCalculator(IndicatorType type) implements IndicatorCalculator {
        @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
            return new HistoryRequirement(9, false);
        }
        @Override public IndicatorResult calculate(IndicatorContext context,
                IndicatorDefinition definition) {
            return IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.TEN));
        }
    }

    private static void assertReason(InvalidIndicatorException.Reason reason,
            org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(InvalidIndicatorException.class, action).reason());
    }
}
