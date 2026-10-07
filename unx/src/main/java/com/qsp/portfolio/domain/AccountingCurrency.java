package com.qsp.portfolio.domain;

import java.util.Objects;

/** The currency in which one QSP portfolio accounts for its capital. */
public record AccountingCurrency(String code) {
    public AccountingCurrency {
        Objects.requireNonNull(code, "code");
        if (!code.matches("[A-Z0-9]{2,20}")) {
            throw new IllegalArgumentException("accounting currency must be an uppercase asset code");
        }
    }
}
