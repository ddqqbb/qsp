package com.qsp.portfolio.api;

import com.qsp.market.api.ValuationPriceEvidence;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Fee evidence only; this is never a Position/Portfolio valuation readiness decision. */
public record ExitFeeEstimateResult(Status status, Reason reason, Optional<FeeFact> fact) {
    public enum Status { ESTIMATED, PENDING_EXIT_FEE_ESTIMATE }
    public enum Reason {
        NONE, SOURCE_AUTHORITY_UNAVAILABLE, UNSUPPORTED_EXECUTION_MODE, SCOPE_MISMATCH,
        MARKET_EVIDENCE_UNAVAILABLE, NO_FROZEN_VERSION, AMBIGUOUS_VERSION,
        SOURCE_PROOF_MISMATCH, COMMIT_PROVENANCE_UNAVAILABLE, FROZEN_CONFLICT,
        REVOKED, UNSUPPORTED_FEE_MODEL, CURRENCY_MISMATCH, INVALID_GROSS_QUOTE
    }

    public ExitFeeEstimateResult {
        Objects.requireNonNull(status);
        Objects.requireNonNull(reason);
        Objects.requireNonNull(fact);
        if ((status == Status.ESTIMATED) != (reason == Reason.NONE && fact.isPresent()))
            throw new IllegalArgumentException("estimated fee requires one complete fact");
    }

    public static ExitFeeEstimateResult pending(Reason reason) {
        if (reason == Reason.NONE) throw new IllegalArgumentException("pending fee requires reason");
        return new ExitFeeEstimateResult(Status.PENDING_EXIT_FEE_ESTIMATE, reason, Optional.empty());
    }

    public static ExitFeeEstimateResult estimated(FeeFact fact) {
        return new ExitFeeEstimateResult(Status.ESTIMATED, Reason.NONE, Optional.of(fact));
    }

    public record FeeFact(UUID snapshotId, String policyId, long version, String contentHash,
            String issuerId, String sourceOwner, UUID sourceFactId, UUID issuanceProofId, UUID captureId,
            String executionMode, String runScope, String runIdentity, UUID strategyVersionId,
            String symbol, String side, String quoteCurrency, String accountingCurrency, String feeAsset,
            String feeModel, BigDecimal quoteFeeRate, BigDecimal estimatedGrossExitQuote,
            BigDecimal estimatedExitFeeQuote, Instant effectiveFrom, Instant effectiveTo,
            Instant issuedAt, Instant sourceCapturedAt, Instant frozenAt,
            Instant committedAt, Instant valuationAsOf, ValuationPriceEvidence.PriceFact marketPriceFact) {
        public FeeFact {
            Objects.requireNonNull(snapshotId);
            Objects.requireNonNull(policyId);
            Objects.requireNonNull(contentHash);
            Objects.requireNonNull(issuerId);
            Objects.requireNonNull(sourceOwner);
            Objects.requireNonNull(sourceFactId);
            Objects.requireNonNull(issuanceProofId);
            Objects.requireNonNull(captureId);
            Objects.requireNonNull(quoteFeeRate);
            Objects.requireNonNull(estimatedGrossExitQuote);
            Objects.requireNonNull(estimatedExitFeeQuote);
            Objects.requireNonNull(effectiveFrom);
            Objects.requireNonNull(effectiveTo);
            Objects.requireNonNull(issuedAt);
            Objects.requireNonNull(sourceCapturedAt);
            Objects.requireNonNull(frozenAt);
            Objects.requireNonNull(committedAt);
            Objects.requireNonNull(valuationAsOf);
            Objects.requireNonNull(marketPriceFact);
        }
    }
}
