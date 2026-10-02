package com.qsp.common.decimal;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

/** Exact, plain decimal representation at an API boundary. */
public final class DecimalStrings {

    public static final String PATTERN = "^-?(0|[1-9][0-9]*)(\\.[0-9]+)?$";
    private static final Pattern DECIMAL = Pattern.compile(PATTERN);

    private DecimalStrings() {
    }

    public static BigDecimal parse(String value) {
        if (value == null || !DECIMAL.matcher(value).matches()) {
            throw new IllegalArgumentException("Expected a plain DecimalString");
        }
        return new BigDecimal(value);
    }

    public static String format(BigDecimal value) {
        Objects.requireNonNull(value, "value");
        return value.signum() == 0 ? "0" : value.toPlainString();
    }
}
