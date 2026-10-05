package com.qsp.strategy.domain.indicator;

import java.util.Set;

public final class EmaCalculator implements IndicatorCalculator {
    private record Parameters(int period, PriceField field) { }

    @Override public IndicatorType type() { return IndicatorType.EMA; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("period", "priceField"));
        return new Parameters(PriceCalculatorSupport.positive(definition, "period"),
                PriceCalculatorSupport.field(definition));
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).period(), false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            PriceCalculatorSupport.validate(context, 0);
            var missing = PriceCalculatorSupport.insufficient(context, parameters.period());
            if (missing != null) return missing;
            return IndicatorResult.ready(IndicatorValue.scalar(PriceCalculatorSupport.ema(
                    PriceCalculatorSupport.prices(context, parameters.field(), 0), parameters.period())));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
