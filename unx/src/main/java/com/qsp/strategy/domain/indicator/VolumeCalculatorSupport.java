package com.qsp.strategy.domain.indicator;

import java.math.BigDecimal;

final class VolumeCalculatorSupport {
    private VolumeCalculatorSupport() { }

    static VolumeField field(IndicatorDefinition definition) {
        var value = definition.parameters().get("volumeField");
        if (value instanceof IndicatorParameterValue.TokenValue token) {
            try {
                return VolumeField.valueOf(token.value());
            } catch (IllegalArgumentException ignored) {
                // An explicit unsupported field is invalid, never a default.
            }
        }
        throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_DEFINITION);
    }

    static BigDecimal volume(BigDecimal value) {
        if (value.signum() < 0)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_MARKET_INPUT);
        return value;
    }
}
