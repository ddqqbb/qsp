package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Issuer-owned frozen source fact. Its fields are data, never proof of their own authority. */
public record ExitFeeSnapshotTerms(UUID snapshotId, String policyId, long version,
        String issuerId, String sourceOwner, UUID sourceFactId, UUID issuanceProofId, UUID captureId,
        String executionMode, String runScope, String runIdentity, UUID strategyVersionId,
        String symbol, String side, String quoteCurrency, String accountingCurrency,
        String feeAsset, String feeModel, BigDecimal quoteFeeRate,
        Instant effectiveFrom, Instant effectiveTo, Instant issuedAt, Instant sourceCapturedAt) {
    public ExitFeeSnapshotTerms {
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(sourceFactId);
        Objects.requireNonNull(issuanceProofId);
        Objects.requireNonNull(captureId);
        Objects.requireNonNull(effectiveFrom);
        Objects.requireNonNull(effectiveTo);
        Objects.requireNonNull(issuedAt);
        Objects.requireNonNull(sourceCapturedAt);
        if (version <= 0 || !effectiveFrom.isBefore(effectiveTo)
                || issuedAt.isAfter(sourceCapturedAt))
            throw new IllegalArgumentException("invalid frozen fee version or time range");
        for (String value : new String[] {policyId, issuerId, sourceOwner, executionMode,
                runScope, runIdentity, symbol, side, quoteCurrency, accountingCurrency, feeAsset, feeModel}) {
            if (value == null || value.isBlank() || !value.equals(value.trim()))
                throw new IllegalArgumentException("missing or noncanonical fee source field");
        }
    }
}
