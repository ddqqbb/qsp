package com.qsp.strategy.domain.indicator;

import java.util.Set;

public final class SmaCalculator implements IndicatorCalculator {
    private record Parameters(int period, PriceField field) { }

    @Override public IndicatorType type() { return IndicatorType.SMA; }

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
            int firstUsed = Math.max(0, context.closedKlines().size() - parameters.period());
            PriceCalculatorSupport.validate(context, firstUsed);
            var missing = PriceCalculatorSupport.insufficient(context, parameters.period());
            if (missing != null) return missing;
            var prices = PriceCalculatorSupport.prices(context, parameters.field(), firstUsed);
            return IndicatorResult.ready(IndicatorValue.scalar(PriceCalculatorSupport.average(prices, 0, prices.size())));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
