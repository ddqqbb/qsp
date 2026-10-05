package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;
import java.util.Objects;

/** Bounded, immutable configuration scalars. */
public sealed interface IndicatorParameterValue permits IndicatorParameterValue.IntegerValue,
        IndicatorParameterValue.DecimalValue, IndicatorParameterValue.TokenValue,
        IndicatorParameterValue.BooleanValue {
    String canonical();

    record IntegerValue(long value) implements IndicatorParameterValue {
        public String canonical() { return "i:" + value; }
    }

    record DecimalValue(BigDecimal value) implements IndicatorParameterValue {
        public DecimalValue {
            Objects.requireNonNull(value, "value");
            value = value.stripTrailingZeros();
        }
        public String canonical() { return "d:" + value.toPlainString(); }
    }

    record TokenValue(String value) implements IndicatorParameterValue {
        public TokenValue {
            if (value == null || !value.matches("[A-Za-z0-9_]+"))
                throw new IllegalArgumentException("invalid token");
        }
        public String canonical() { return "t:" + value.length() + ":" + value; }
    }

    record BooleanValue(boolean value) implements IndicatorParameterValue {
        public String canonical() { return "b:" + value; }
    }
}
