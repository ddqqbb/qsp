package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class VolumeRatioCalculator implements IndicatorCalculator {
    private record Parameters(int period, VolumeField field) { }

    @Override public IndicatorType type() { return IndicatorType.VOLUME_RATIO; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("period", "volumeField"));
        int period = PriceCalculatorSupport.positive(definition, "period");
        if (period == Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return new Parameters(period, VolumeCalculatorSupport.field(definition));
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).period() + 1, false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            int count = parameters.period() + 1;
            int first = Math.max(0, context.closedKlines().size() - count);
            PriceCalculatorSupport.validate(context, first);
            var missing = PriceCalculatorSupport.insufficient(context, count);
            if (missing != null) return missing;
            BigDecimal sum = BigDecimal.ZERO;
            for (int i = first; i < context.closedKlines().size() - 1; i++)
                sum = sum.add(VolumeCalculatorSupport.volume(
                        parameters.field().from(context.closedKlines().get(i))), IndicatorPrecision.MATH_CONTEXT);
            var baseline = sum.divide(BigDecimal.valueOf(parameters.period()), IndicatorPrecision.MATH_CONTEXT);
            var current = VolumeCalculatorSupport.volume(parameters.field().from(context.closedKlines().getLast()));
            if (baseline.signum() == 0)
                return IndicatorResult.failed(IndicatorFailure.DIVISION_BY_ZERO, "preceding volume baseline is zero");
            return IndicatorResult.ready(IndicatorValue.scalar(current.divide(baseline,
                    IndicatorPrecision.MATH_CONTEXT)));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
