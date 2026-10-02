package com.qsp.market.domain;

import java.util.Locale;
import java.util.Objects;

/** Exchange-independent QSP symbol. Provider names are mapped by adapters. */
public record MarketSymbol(String value) {

    private static final int MAX_LENGTH = 32;

    public MarketSymbol {
        Objects.requireNonNull(value, "value");
        if (value.isBlank() || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Invalid market symbol length");
        }
        if (!value.matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException("Market symbol must contain only ASCII letters and digits");
        }
        value = value.toUpperCase(Locale.ROOT);
    }
}
