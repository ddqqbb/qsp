package com.qsp.strategy.domain.signal;

import java.math.BigDecimal;

public record SignalScore(BigDecimal value) {
    public SignalScore {
        if (value == null || value.compareTo(BigDecimal.ONE.negate()) < 0
                || value.compareTo(BigDecimal.ONE) > 0)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SCORE);
        value = value.stripTrailingZeros();
    }
}
