package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

/** Wilder RSI: simple-average initialization, then Wilder smoothing. */
public final class RsiCalculator implements IndicatorCalculator {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private record Parameters(int period, PriceField field) { }

    @Override public IndicatorType type() { return IndicatorType.RSI; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of("period", "priceField"));
        int period = PriceCalculatorSupport.positive(definition, "period");
        if (period == Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return new Parameters(period, PriceCalculatorSupport.field(definition));
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        return new HistoryRequirement(parameters(definition).period() + 1, false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            PriceCalculatorSupport.validate(context, 0);
            var missing = PriceCalculatorSupport.insufficient(context, parameters.period() + 1);
            if (missing != null) return missing;
            var prices = PriceCalculatorSupport.prices(context, parameters.field(), 0);
            BigDecimal gainSum = BigDecimal.ZERO;
            BigDecimal lossSum = BigDecimal.ZERO;
            for (int i = 1; i <= parameters.period(); i++) {
                var delta = prices.get(i).subtract(prices.get(i - 1), IndicatorPrecision.MATH_CONTEXT);
                if (delta.signum() > 0) gainSum = gainSum.add(delta, IndicatorPrecision.MATH_CONTEXT);
                else lossSum = lossSum.subtract(delta, IndicatorPrecision.MATH_CONTEXT);
            }
            var divisor = BigDecimal.valueOf(parameters.period());
            for (int i = parameters.period() + 1; i < prices.size(); i++) {
                var delta = prices.get(i).subtract(prices.get(i - 1), IndicatorPrecision.MATH_CONTEXT);
                var gain = delta.max(BigDecimal.ZERO);
                var loss = delta.negate().max(BigDecimal.ZERO);
                gainSum = gainSum.multiply(BigDecimal.valueOf(parameters.period() - 1L),
                        IndicatorPrecision.MATH_CONTEXT).divide(divisor, IndicatorPrecision.MATH_CONTEXT)
                        .add(gain, IndicatorPrecision.MATH_CONTEXT);
                lossSum = lossSum.multiply(BigDecimal.valueOf(parameters.period() - 1L),
                        IndicatorPrecision.MATH_CONTEXT).divide(divisor, IndicatorPrecision.MATH_CONTEXT)
                        .add(loss, IndicatorPrecision.MATH_CONTEXT);
            }
            BigDecimal rsi;
            if (lossSum.signum() == 0) rsi = gainSum.signum() == 0 ? BigDecimal.valueOf(50) : HUNDRED;
            else if (gainSum.signum() == 0) rsi = BigDecimal.ZERO;
            else rsi = HUNDRED.multiply(gainSum, IndicatorPrecision.MATH_CONTEXT)
                    .divide(gainSum.add(lossSum, IndicatorPrecision.MATH_CONTEXT),
                            IndicatorPrecision.MATH_CONTEXT);
            return IndicatorResult.ready(IndicatorValue.scalar(rsi));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
