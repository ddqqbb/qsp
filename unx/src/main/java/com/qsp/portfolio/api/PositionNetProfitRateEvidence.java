package com.qsp.portfolio.api;

import com.qsp.market.api.ValuationPriceEvidence;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Versioned, immutable full-Position return evidence, separate from legacy V021 JSON. */
public record PositionNetProfitRateEvidence(UUID snapshotId, UUID portfolioId,
        Instant valuationAsOf, long portfolioRevision, List<PositionRate> positions) {
    public enum Kind { FULL_ACTUAL_CLOSED, CURRENT_ESTIMATED_FULL_POSITION, UNAVAILABLE }

    public record PositionRate(UUID positionId, long positionRevision, UUID strategyVersionId,
            Kind kind, List<PortfolioValuationResult.Reason> reasons,
            BigDecimal originalAcquisitionCost, BigDecimal netProfit,
            BigDecimal netProfitRate, String returnPolicyId,
            PositionPnLView appliedFinancialPnL,
            ValuationPriceEvidence.PriceFact marketFact,
            ExitFeeEstimateResult.FeeFact feeFact,
            SymbolQuoteEvidence.Proof quoteProof,
            PortfolioRunIdentityEvidence.Proof runProof) {
        public PositionRate {
            Objects.requireNonNull(positionId);
            Objects.requireNonNull(kind);
            reasons = List.copyOf(Objects.requireNonNull(reasons));
            if (kind == Kind.UNAVAILABLE) {
                if (reasons.isEmpty() || netProfit != null || netProfitRate != null
                        || returnPolicyId != null)
                    throw new IllegalArgumentException("unavailable rate must have reasons and no amount");
            } else {
                if (!reasons.isEmpty() || originalAcquisitionCost == null
                        || originalAcquisitionCost.signum() <= 0 || netProfit == null
                        || netProfitRate == null || appliedFinancialPnL == null
                        || returnPolicyId == null || returnPolicyId.isBlank()
                        || !positionId.equals(appliedFinancialPnL.positionId())
                        || positionRevision != appliedFinancialPnL.positionRevision()
                        || originalAcquisitionCost.compareTo(
                                appliedFinancialPnL.acquisitionCost()) != 0)
                    throw new IllegalArgumentException("complete Position rate evidence mismatch");
                if (kind == Kind.CURRENT_ESTIMATED_FULL_POSITION
                        && (marketFact == null || feeFact == null || quoteProof == null
                            || runProof == null || !marketFact.equals(feeFact.marketPriceFact())))
                    throw new IllegalArgumentException("estimated rate requires qualified sources");
                if (kind == Kind.FULL_ACTUAL_CLOSED
                        && (marketFact != null || feeFact != null || quoteProof != null))
                    throw new IllegalArgumentException("actual closed rate cannot depend on estimates");
            }
        }
    }

    public PositionNetProfitRateEvidence {
        Objects.requireNonNull(snapshotId);
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(valuationAsOf);
        positions = List.copyOf(Objects.requireNonNull(positions));
        if (positions.stream().map(PositionRate::positionId).distinct().count() != positions.size())
            throw new IllegalArgumentException("duplicate Position rate evidence");
    }
}
