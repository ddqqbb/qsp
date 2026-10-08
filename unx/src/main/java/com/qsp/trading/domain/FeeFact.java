package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Raw charged asset and its accounting-currency valuation are separate immutable facts. */
public record FeeFact(BigDecimal amount, String asset, String accountingCurrency,
        BigDecimal quoteValue, FeeConversionStatus status, BigDecimal conversionRate,
        String conversionSource, Instant conversionTime) {
    public FeeFact {
        Objects.requireNonNull(amount); Objects.requireNonNull(status);
        if (amount.signum() < 0 || !assetCode(asset) || !assetCode(accountingCurrency))
            throw new IllegalArgumentException("invalid fee amount or currency");
        if (quoteValue != null && quoteValue.signum() < 0)
            throw new IllegalArgumentException("negative fee quote value");
        switch (status) {
            case DIRECT -> {
                if (!asset.equals(accountingCurrency) || quoteValue == null
                        || quoteValue.compareTo(amount) != 0 || conversionRate != null
                        || conversionSource != null || conversionTime != null)
                    throw new IllegalArgumentException("invalid direct fee valuation");
            }
            case CONVERTED -> {
                if (asset.equals(accountingCurrency) || amount.signum() == 0
                        || quoteValue == null || conversionRate == null
                        || conversionRate.signum() <= 0
                        || amount.multiply(conversionRate).compareTo(quoteValue) != 0
                        || !FillIdentity.valid(conversionSource, 128) || conversionTime == null
                        || !conversionTime.equals(conversionTime.truncatedTo(ChronoUnit.MICROS)))
                    throw new IllegalArgumentException("invalid converted fee valuation");
            }
            case PENDING, UNAVAILABLE -> {
                if (quoteValue != null || conversionRate != null || conversionSource != null
                        || conversionTime != null || asset.equals(accountingCurrency))
                    throw new IllegalArgumentException("unresolved fee cannot carry valuation");
            }
        }
    }
    private static boolean assetCode(String value) {
        return value != null && value.matches("[A-Z0-9]{2,16}");
    }
}
