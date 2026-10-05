package com.qsp.strategy.domain.indicator;

import java.util.Set;

public final class PriceChangeCalculator implements IndicatorCalculator {
    private record Parameters(int lookback) { }

    @Override public IndicatorType type() { return IndicatorType.PRICE_CHANGE; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("lookback"));
        int lookback = PriceCalculatorSupport.positive(definition, "lookback");
        if (lookback == Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return new Parameters(lookback);
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).lookback() + 1, false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            int firstUsed = Math.max(0, context.closedKlines().size() - parameters.lookback() - 1);
            PriceCalculatorSupport.validate(context, firstUsed);
            var missing = PriceCalculatorSupport.insufficient(context, parameters.lookback() + 1);
            if (missing != null) return missing;
            var prices = PriceCalculatorSupport.prices(context, PriceField.CLOSE, firstUsed);
            var baseline = prices.get(prices.size() - 1 - parameters.lookback());
            var current = prices.getLast();
            return IndicatorResult.ready(IndicatorValue.scalar(current.subtract(baseline,
                    IndicatorPrecision.MATH_CONTEXT).divide(baseline, IndicatorPrecision.MATH_CONTEXT)));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
