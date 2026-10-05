package com.qsp.strategy.domain.signal;

import com.qsp.strategy.domain.indicator.IndicatorKey;
import com.qsp.strategy.domain.indicator.IndicatorValue;

public record IndicatorReference(String alias, IndicatorKey key, IndicatorValue value) {
    public IndicatorReference {
        if (alias == null || alias.isBlank() || key == null || value == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
    }
}
