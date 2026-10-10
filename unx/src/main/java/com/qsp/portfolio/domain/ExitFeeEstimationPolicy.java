package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** The sole B04 fee formula. Eligibility and source proof are checked by Portfolio application. */
public final class ExitFeeEstimationPolicy {
    private ExitFeeEstimationPolicy() { }

    public static BigDecimal estimateQuoteFee(BigDecimal exactGrossQuote, BigDecimal approvedQuoteRate) {
        Objects.requireNonNull(exactGrossQuote);
        Objects.requireNonNull(approvedQuoteRate);
        if (exactGrossQuote.signum() < 0 || approvedQuoteRate.signum() < 0)
            throw new IllegalArgumentException("exit gross and approved fee rate must be nonnegative");
        return exactGrossQuote.multiply(approvedQuoteRate);
    }
}
