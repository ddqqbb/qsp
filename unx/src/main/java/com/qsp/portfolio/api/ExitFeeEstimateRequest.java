package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Gross exit quote is an input; B05 will own its Position and Market derivation. */
public record ExitFeeEstimateRequest(String executionMode, String runScope, String runIdentity,
        UUID strategyVersionId, String symbol, String marketInterval, String quoteCurrency,
        String accountingCurrency, String feeAsset, BigDecimal estimatedGrossExitQuote,
        Instant valuationAsOf) {
    public ExitFeeEstimateRequest {
        Objects.requireNonNull(executionMode);
        Objects.requireNonNull(runScope);
        Objects.requireNonNull(runIdentity);
        Objects.requireNonNull(symbol);
        Objects.requireNonNull(marketInterval);
        Objects.requireNonNull(quoteCurrency);
        Objects.requireNonNull(accountingCurrency);
        Objects.requireNonNull(feeAsset);
        Objects.requireNonNull(valuationAsOf);
    }
}
