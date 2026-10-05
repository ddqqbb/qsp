package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class RecentHighCalculator implements IndicatorCalculator {
    @Override public IndicatorType type() { return IndicatorType.RECENT_HIGH; }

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
            BigDecimal maximum = null;
            for (int i = first; i < context.closedKlines().size(); i++) {
                var value = context.closedKlines().get(i).highPrice();
                if (value.signum() <= 0)
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
                maximum = maximum == null ? value : maximum.max(value);
            }
            return IndicatorResult.ready(IndicatorValue.scalar(maximum));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
