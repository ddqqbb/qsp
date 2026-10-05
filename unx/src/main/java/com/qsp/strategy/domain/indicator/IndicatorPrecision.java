package com.qsp.strategy.domain.indicator;

import java.math.MathContext;
import java.math.RoundingMode;

/** Project calculation policy; presentation scale belongs outside calculators. */
public final class IndicatorPrecision {
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;
    public static final MathContext MATH_CONTEXT = new MathContext(34, ROUNDING_MODE);

    private IndicatorPrecision() { }
}
