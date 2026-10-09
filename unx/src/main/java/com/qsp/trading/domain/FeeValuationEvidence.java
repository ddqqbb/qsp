package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

/** Immutable later valuation of the original V015 fee, supplied by a permitted fixture issuer. */
public record FeeValuationEvidence(UUID evidenceId, UUID fillId, String issuer,
        String authorityType, String sourceEvidenceKey, BigDecimal originalFeeAmount,
        String originalFeeAsset, String accountingCurrency, FeeConversionStatus valuationStatus,
        BigDecimal conversionRate, BigDecimal feeQuoteValue, String conversionSource,
        Instant conversionAsOf, Instant sourceFactAt, Instant recordedAt,
        UUID predecessorEvidenceId) {
    public FeeValuationEvidence {
        Objects.requireNonNull(evidenceId);
        Objects.requireNonNull(fillId);
        Objects.requireNonNull(valuationStatus);
        Objects.requireNonNull(originalFeeAmount);
        Objects.requireNonNull(feeQuoteValue);
        Objects.requireNonNull(sourceFactAt);
        Objects.requireNonNull(recordedAt);
        if (!FillIdentity.valid(issuer, 128) || !FillIdentity.valid(sourceEvidenceKey, 128)
                || !FillIdentity.valid(originalFeeAsset, 16)
                || !FillIdentity.valid(accountingCurrency, 16)
                || !"PAPER_FIXTURE".equals(authorityType)
                    && !"BACKTEST_FIXTURE".equals(authorityType)
                    && !"SHADOW_FIXTURE".equals(authorityType)
                    && !"EXPERIMENT_FIXTURE".equals(authorityType)
                || originalFeeAmount.signum() < 0 || feeQuoteValue.signum() < 0
                || sourceFactAt.isAfter(recordedAt) || predecessorEvidenceId != null
                || !sourceFactAt.equals(sourceFactAt.truncatedTo(ChronoUnit.MICROS))
                || !recordedAt.equals(recordedAt.truncatedTo(ChronoUnit.MICROS)))
            throw new IllegalArgumentException("invalid fee valuation evidence identity or time");
        if (valuationStatus == FeeConversionStatus.DIRECT) {
            if (!originalFeeAsset.equals(accountingCurrency)
                    || originalFeeAmount.compareTo(feeQuoteValue) != 0
                    || conversionRate != null || conversionSource != null || conversionAsOf != null)
                throw new IllegalArgumentException("invalid direct fee evidence");
        } else if (valuationStatus == FeeConversionStatus.CONVERTED) {
            if (originalFeeAsset.equals(accountingCurrency)
                    || conversionRate == null || conversionRate.signum() <= 0
                    || originalFeeAmount.multiply(conversionRate).compareTo(feeQuoteValue) != 0
                    || !FillIdentity.valid(conversionSource, 128) || conversionAsOf == null
                    || conversionAsOf.isAfter(recordedAt)
                    || !conversionAsOf.equals(conversionAsOf.truncatedTo(ChronoUnit.MICROS)))
                throw new IllegalArgumentException("invalid converted fee evidence");
        } else {
            throw new IllegalArgumentException("evidence must resolve fee valuation");
        }
    }
}
