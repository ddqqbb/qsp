package com.qsp.trading.domain;

import java.util.Objects;
import java.util.regex.Pattern;

/** Typed, immutable reason identity; reason computation belongs to later eligibility/admission work. */
public record IntentReasonCode(String value) {
    private static final Pattern CODE = Pattern.compile("[A-Z][A-Z0-9_]{0,99}");
    public IntentReasonCode {
        Objects.requireNonNull(value, "value");
        if (!CODE.matcher(value).matches()) throw new IllegalArgumentException("invalid reason code");
    }
}
