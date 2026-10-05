package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class RecentLowCalculator implements IndicatorCalculator {
    @Override public IndicatorType type() { return IndicatorType.RECENT_LOW; }

    private int lookback(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("lookback"));
        return PriceCalculatorSupport.positive(definition, "lookback");
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(lookback(definition), false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            int count = lookback(definition);
            int first = Math.max(0, context.closedKlines().size() - count);
            PriceCalculatorSupport.validate(context, first);
            var missing = PriceCalculatorSupport.insufficient(context, count);
            if (missing != null) return missing;
            BigDecimal minimum = null;
            for (int i = first; i < context.closedKlines().size(); i++) {
                var value = context.closedKlines().get(i).lowPrice();
                if (value.signum() <= 0)
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
                minimum = minimum == null ? value : minimum.min(value);
            }
            return IndicatorResult.ready(IndicatorValue.scalar(minimum));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
