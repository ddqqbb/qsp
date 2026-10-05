package com.qsp.strategy.domain.indicator;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;

public final class IndicatorCalculatorRegistry {
    private final Map<IndicatorType, IndicatorCalculator> calculators;

    /** Production calculator set for the initial V1 indicator types. */
    public static IndicatorCalculatorRegistry production() {
        return new IndicatorCalculatorRegistry(List.of(new EmaCalculator(), new SmaCalculator(),
                new RsiCalculator(), new MacdCalculator(), new PriceChangeCalculator(),
                new VolumeMaCalculator(), new VolumeRatioCalculator(), new TakerBuyRatioCalculator(),
                new AtrCalculator(), new RecentHighCalculator(), new RecentLowCalculator()));
    }

    public IndicatorCalculatorRegistry(Collection<? extends IndicatorCalculator> supplied) {
        if (supplied == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        var copy = new EnumMap<IndicatorType, IndicatorCalculator>(IndicatorType.class);
        for (var calculator : supplied) {
            if (calculator == null || calculator.type() == null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
            if (copy.putIfAbsent(calculator.type(), calculator) != null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.DUPLICATE_CALCULATOR);
        }
        calculators = Collections.unmodifiableMap(copy);
    }

    public IndicatorCalculator resolve(IndicatorType type) {
        if (type == null || !calculators.containsKey(type))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR);
        return calculators.get(type);
    }
}
