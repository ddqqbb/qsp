package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Set;

public final class TakerBuyRatioCalculator implements IndicatorCalculator {
    @Override public IndicatorType type() { return IndicatorType.TAKER_BUY_RATIO; }

    private void parameters(IndicatorDefinition definition) {
        PriceCalculatorSupport.require(definition, type(), Set.of());
    }

    @Override public HistoryRequirement historyRequirement(IndicatorDefinition definition) {
        parameters(definition);
        return new HistoryRequirement(1, false);
    }

    @Override public IndicatorResult calculate(IndicatorContext context, IndicatorDefinition definition) {
        try {
            parameters(definition);
            PriceCalculatorSupport.validate(context, Math.max(0, context.closedKlines().size() - 1));
            var missing = PriceCalculatorSupport.insufficient(context, 1);
            if (missing != null) return missing;
            var current = context.closedKlines().getLast();
            var base = VolumeCalculatorSupport.volume(current.baseVolume());
            var buy = VolumeCalculatorSupport.volume(current.takerBuyBaseVolume());
            if (buy.compareTo(base) > 0)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            if (base.signum() == 0)
                return IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ZERO));
            return IndicatorResult.ready(IndicatorValue.scalar(buy.divide(base,
                    IndicatorPrecision.MATH_CONTEXT)));
        } catch (InvalidIndicatorException exception) {
            return PriceCalculatorSupport.invalid(exception);
        }
    }
}
