package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class AtrCalculator implements IndicatorCalculator {
    private record Parameters(int period) { }

    @Override public IndicatorType type() { return IndicatorType.ATR; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("period"));
        int period = PriceCalculatorSupport.positive(definition, "period");
        if (period == Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return new Parameters(period);
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).period(), true);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            int period = parameters(definition).period();
            PriceCalculatorSupport.validate(context, 0);
            var missing = PriceCalculatorSupport.insufficient(context, period + 1);
            if (missing != null) return missing;
            BigDecimal sum = BigDecimal.ZERO;
            BigDecimal atr = null;
            var klines = context.closedKlines();
            for (int i = 1; i < klines.size(); i++) {
                var previousClose = PriceCalculatorSupport.price(klines.get(i - 1), PriceField.CLOSE);
                var high = klines.get(i).highPrice();
                var low = klines.get(i).lowPrice();
                if (high.signum() <= 0 || low.signum() <= 0 || high.compareTo(low) < 0)
                    throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
                var range = high.subtract(low, IndicatorPrecision.MATH_CONTEXT)
                        .max(high.subtract(previousClose, IndicatorPrecision.MATH_CONTEXT).abs())
                        .max(low.subtract(previousClose, IndicatorPrecision.MATH_CONTEXT).abs());
                if (i <= period) {
                    sum = sum.add(range, IndicatorPrecision.MATH_CONTEXT);
                    if (i == period)
                        atr = sum.divide(BigDecimal.valueOf(period), IndicatorPrecision.MATH_CONTEXT);
                } else {
                    atr = atr.multiply(BigDecimal.valueOf(period - 1L), IndicatorPrecision.MATH_CONTEXT)
                            .add(range, IndicatorPrecision.MATH_CONTEXT)
                            .divide(BigDecimal.valueOf(period), IndicatorPrecision.MATH_CONTEXT);
                }
            }
            return IndicatorResult.ready(IndicatorValue.scalar(atr));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
