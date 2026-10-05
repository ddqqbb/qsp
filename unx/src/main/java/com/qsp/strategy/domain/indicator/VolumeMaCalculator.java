package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class VolumeMaCalculator implements IndicatorCalculator {
    private record Parameters(int period, VolumeField field) { }

    @Override public IndicatorType type() { return IndicatorType.VOLUME_MA; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("period", "volumeField"));
        return new Parameters(PriceCalculatorSupport.positive(definition, "period"),
                VolumeCalculatorSupport.field(definition));
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).period(), false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            int count = parameters.period();
            int first = Math.max(0, context.closedKlines().size() - count);
            PriceCalculatorSupport.validate(context, first);
            var missing = PriceCalculatorSupport.insufficient(context, count);
            if (missing != null) return missing;
            BigDecimal sum = BigDecimal.ZERO;
            for (int i = first; i < context.closedKlines().size(); i++)
                sum = sum.add(VolumeCalculatorSupport.volume(
                        parameters.field().from(context.closedKlines().get(i))), IndicatorPrecision.MATH_CONTEXT);
            return IndicatorResult.ready(IndicatorValue.scalar(sum.divide(BigDecimal.valueOf(count),
                    IndicatorPrecision.MATH_CONTEXT)));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
