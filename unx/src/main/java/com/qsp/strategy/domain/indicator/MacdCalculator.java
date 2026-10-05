package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

/** EMA seeded by SMA; signal EMA seeded from the first signalPeriod MACD values. */
public final class MacdCalculator implements IndicatorCalculator {
    private record Parameters(int fast, int slow, int signal, PriceField field) { }

    @Override public IndicatorType type() { return IndicatorType.MACD; }

    private Parameters parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(),
                Set.of("fastPeriod", "slowPeriod", "signalPeriod", "priceField"));
        int fast = PriceCalculatorSupport.positive(definition, "fastPeriod");
        int slow = PriceCalculatorSupport.positive(definition, "slowPeriod");
        int signal = PriceCalculatorSupport.positive(definition, "signalPeriod");
        if (slow <= fast || (long) slow + signal - 1 > Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return new Parameters(fast, slow, signal, PriceCalculatorSupport.field(definition));
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        var parameters = parameters(definition);
        return new HistoryRequirement(parameters.slow() + parameters.signal() - 1, false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            var parameters = parameters(definition);
            PriceCalculatorSupport.validate(context, 0);
            var missing = PriceCalculatorSupport.insufficient(context,
                    parameters.slow() + parameters.signal() - 1);
            if (missing != null) return missing;
            var prices = PriceCalculatorSupport.prices(context, parameters.field(), 0);
            var fastEma = new PriceCalculatorSupport.EmaState(parameters.fast());
            var slowEma = new PriceCalculatorSupport.EmaState(parameters.slow());
            var macdSeries = new ArrayList<BigDecimal>();
            for (int i = 0; i < prices.size(); i++) {
                fastEma.add(prices.get(i));
                slowEma.add(prices.get(i));
                if (i + 1 >= parameters.slow())
                    macdSeries.add(fastEma.value().subtract(slowEma.value(),
                                    IndicatorPrecision.MATH_CONTEXT));
            }
            var macd = macdSeries.getLast();
            var signal = PriceCalculatorSupport.ema(macdSeries, parameters.signal());
            return IndicatorResult.ready(new IndicatorValue(Map.of("macd", macd, "signal", signal,
                    "histogram", macd.subtract(signal, IndicatorPrecision.MATH_CONTEXT))));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
