package com.qsp.strategy.domain.indicator;

import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketKlineState;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Shared parameter and arithmetic rules for the first price calculators. */
final class PriceCalculatorSupport {
    private PriceCalculatorSupport() { }

    static void require(IndicatorDefinition definition, IndicatorType type, Set<String> keys) {
        if (definition == null || definition.type() != type || !keys.containsAll(definition.parameters().keySet()))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
    }

    static int positive(IndicatorDefinition definition, String name) {
        var value = definition.parameters().get(name);
        if (!(value instanceof IndicatorParameterValue.IntegerValue integer)
                || integer.value() < 1 || integer.value() > Integer.MAX_VALUE)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
        return (int) integer.value();
    }

    static PriceField field(IndicatorDefinition definition) {
        var value = definition.parameters().get("priceField");
        if (value == null) return PriceField.CLOSE;
        if (value instanceof IndicatorParameterValue.TokenValue token && token.value().equals("CLOSE"))
            return PriceField.CLOSE;
        throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
    }

    static IndicatorResult insufficient(IndicatorContext context, int bars) {
        return context.closedKlines().size() < bars
                ? IndicatorResult.notReady(IndicatorFailure.INSUFFICIENT_HISTORY, "required CLOSED bars unavailable") : null;
    }

    static void validate(IndicatorContext context, int firstUsed) {
        MarketKlineView previous = null;
        int index = 0;
        for (var kline : context.closedKlines()) {
            if (kline.state() != MarketKlineState.CLOSED || !context.symbol().equals(kline.symbol())
                    || !context.interval().equals(kline.interval())
                    || kline.openTime().isAfter(context.asOfKlineOpenTime())
                    || previous != null && (!previous.openTime().isBefore(kline.openTime())
                    || index > firstUsed && !previous.openTime().plus(context.intervalDuration())
                            .equals(kline.openTime())))
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
            previous = kline;
            index++;
        }
        if (previous != null && !previous.openTime().equals(context.asOfKlineOpenTime()))
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
    }

    static BigDecimal price(MarketKlineView kline, PriceField field) {
        BigDecimal value = switch (field) { case CLOSE -> kline.closePrice(); };
        if (value.signum() <= 0)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
        return value;
    }

    static BigDecimal average(List<BigDecimal> values, int start, int end) {
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = start; i < end; i++) sum = sum.add(values.get(i), IndicatorPrecision.MATH_CONTEXT);
        return sum.divide(BigDecimal.valueOf(end - start), IndicatorPrecision.MATH_CONTEXT);
    }

    static BigDecimal ema(List<BigDecimal> values, int period) {
        var state = new EmaState(period);
        for (var value : values) state.add(value);
        return state.value();
    }

    static final class EmaState {
        private final int period;
        private final BigDecimal alpha;
        private int count;
        private BigDecimal sum = BigDecimal.ZERO;
        private BigDecimal value;

        EmaState(int period) {
            this.period = period;
            this.alpha = BigDecimal.valueOf(2).divide(BigDecimal.valueOf((long) period + 1),
                    IndicatorPrecision.MATH_CONTEXT);
        }

        void add(BigDecimal price) {
            count++;
            if (count <= period) {
                sum = sum.add(price, IndicatorPrecision.MATH_CONTEXT);
                if (count == period)
                    value = sum.divide(BigDecimal.valueOf(period), IndicatorPrecision.MATH_CONTEXT);
            } else {
                value = value.add(alpha.multiply(price.subtract(value, IndicatorPrecision.MATH_CONTEXT),
                        IndicatorPrecision.MATH_CONTEXT), IndicatorPrecision.MATH_CONTEXT);
            }
        }

        BigDecimal value() { return value; }
    }

    static List<BigDecimal> prices(IndicatorContext context, PriceField field, int firstUsed) {
        return context.closedKlines().subList(Math.max(0, firstUsed), context.closedKlines().size())
                .stream().map(k -> price(k, field)).toList();
    }

    static IndicatorResult invalid(InvalidIndicatorException exception) {
        return IndicatorResult.failed(exception.reason() == InvalidIndicatorException.Reason.INVALID_MARKET_INPUT
                ? IndicatorFailure.INVALID_MARKET_INPUT : IndicatorFailure.INVALID_PARAMETERS, exception.reason().name());
    }
}
