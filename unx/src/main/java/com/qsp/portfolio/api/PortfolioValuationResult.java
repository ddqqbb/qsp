package com.qsp.portfolio.api;

import com.qsp.market.api.ValuationPriceEvidence;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Audited amounts are nullable only where their readiness layer is unavailable. */
public record PortfolioValuationResult(PortfolioValuationRequest request,
        Instant ledgerCapturedAt, long portfolioRevision, PortfolioView ledgerPortfolio,
        int completeMemberCount,
        List<PositionValuation> positions, Layer financialReadiness,
        Layer marketValuationReadiness, Layer portfolioAggregationReadiness,
        PortfolioRunIdentityEvidence.Proof runProof,
        List<Reason> tradeAuditReasons,
        BigDecimal realizedPnL, BigDecimal unrealizedPnL, BigDecimal totalPnL,
        BigDecimal costBasisCapital, BigDecimal equity, BigDecimal capitalUtilization) {
    public enum Status { READY, UNAVAILABLE }
    public enum Reason {
        INCOMPLETE_EXECUTION_FACTS, PENDING_FEE_VALUATION, PENDING_AUTHORITY,
        STALE_EXIT_FLOW, PENDING_MARKET_VALUATION, PENDING_EXIT_FEE_ESTIMATE,
        INCONSISTENT_SNAPSHOT, HISTORICAL_LEDGER_UNAVAILABLE,
        CURRENCY_PROOF_UNAVAILABLE, POSITION_STATE_UNAVAILABLE, INVALID_COST_BASIS,
        UNPROVEN_LEGACY
    }
    public record Layer(Status status, List<Reason> reasons) {
        public Layer {
            Objects.requireNonNull(status);
            reasons = List.copyOf(Objects.requireNonNull(reasons));
            if ((status == Status.READY) != reasons.isEmpty())
                throw new IllegalArgumentException("readiness and reasons disagree");
        }
    }
    public record PositionValuation(UUID positionId, String state, long revision,
            PositionView ledgerPosition,
            BigDecimal remainingQuantity, BigDecimal remainingCostBasis,
            BigDecimal provenRealizedPnL, PositionPnLView appliedFinancialPnL,
            boolean executionFactsComplete, BigDecimal valuationPrice,
            BigDecimal estimatedGrossSellValue, BigDecimal estimatedExitFeeQuote,
            BigDecimal estimatedNetExitIncome, BigDecimal unrealizedPnL,
            BigDecimal unrealizedProfitRate, BigDecimal totalPositionPnL,
            List<Reason> financialReasons, List<Reason> marketReasons,
            ValuationPriceEvidence.Reason marketCause,
            ExitFeeEstimateResult.Reason feeCause,
            ValuationPriceEvidence.PriceFact marketFact,
            ExitFeeEstimateResult.FeeFact feeFact,
            SymbolQuoteEvidence.Proof quoteProof) {
        public PositionValuation {
            Objects.requireNonNull(positionId);
            Objects.requireNonNull(state);
            Objects.requireNonNull(ledgerPosition);
            if (!positionId.equals(ledgerPosition.positionId())
                    || !state.equals(ledgerPosition.state()) || revision != ledgerPosition.revision())
                throw new IllegalArgumentException("Position valuation lineage mismatch");
            if (appliedFinancialPnL != null && (!positionId.equals(appliedFinancialPnL.positionId())
                    || revision != appliedFinancialPnL.positionRevision()
                    || appliedFinancialPnL.appliedRealizedPnL().compareTo(
                            ledgerPosition.realizedPnL()) != 0))
                throw new IllegalArgumentException("applied financial evidence lineage mismatch");
            Objects.requireNonNull(remainingQuantity);
            Objects.requireNonNull(remainingCostBasis);
            financialReasons = List.copyOf(Objects.requireNonNull(financialReasons));
            marketReasons = List.copyOf(Objects.requireNonNull(marketReasons));
            Objects.requireNonNull(marketCause);
            Objects.requireNonNull(feeCause);
        }
    }

    public PortfolioValuationResult {
        Objects.requireNonNull(request);
        positions = List.copyOf(Objects.requireNonNull(positions));
        Objects.requireNonNull(financialReadiness);
        Objects.requireNonNull(marketValuationReadiness);
        Objects.requireNonNull(portfolioAggregationReadiness);
        tradeAuditReasons = List.copyOf(Objects.requireNonNull(tradeAuditReasons));
        if (completeMemberCount < -1 || completeMemberCount >= 0
                && completeMemberCount != positions.size())
            throw new IllegalArgumentException("incomplete member evidence");
        if (completeMemberCount >= 0 && (ledgerPortfolio == null
                || !request.portfolioId().equals(ledgerPortfolio.portfolioId())
                || portfolioRevision != ledgerPortfolio.revision()))
            throw new IllegalArgumentException("complete ledger requires Portfolio source view");
        if (positions.stream().map(PositionValuation::positionId).distinct().count() != positions.size())
            throw new IllegalArgumentException("duplicate position evidence");
        if (positions.stream().anyMatch(position -> !request.portfolioId()
                .equals(position.ledgerPosition().portfolioId())
                || position.remainingQuantity().compareTo(
                        position.ledgerPosition().remainingQuantity()) != 0
                || position.remainingCostBasis().compareTo(
                        position.ledgerPosition().remainingCostBasis()) != 0))
            throw new IllegalArgumentException("Position and ledger source disagree");
        if (runProof != null && (!runProof.scope().equals(
                new PortfolioScope(request.executionMode(), request.runScope()))
                || !runProof.runIdentity().equals(request.runIdentity())))
            throw new IllegalArgumentException("run proof does not bind request");
        if (portfolioAggregationReadiness.status() == Status.READY
                && (realizedPnL == null || unrealizedPnL == null || totalPnL == null
                    || costBasisCapital == null || equity == null))
            throw new IllegalArgumentException("READY aggregation requires proven amounts");
        if (portfolioAggregationReadiness.status() == Status.READY
                && (financialReadiness.status() != Status.READY
                    || marketValuationReadiness.status() != Status.READY
                    || completeMemberCount < 0 || runProof == null))
            throw new IllegalArgumentException("READY aggregation requires complete layered evidence");
        if (portfolioAggregationReadiness.status() != Status.READY
                && (unrealizedPnL != null || totalPnL != null || equity != null))
            throw new IllegalArgumentException("unavailable aggregation cannot assert amounts");
        if (portfolioAggregationReadiness.status() == Status.READY) {
            if (totalPnL.compareTo(realizedPnL.add(unrealizedPnL)) != 0
                    || equity.compareTo(costBasisCapital.add(unrealizedPnL)) != 0)
                throw new IllegalArgumentException("aggregation arithmetic mismatch");
            BigDecimal positionRealized = BigDecimal.ZERO, positionUnrealized = BigDecimal.ZERO;
            for (var position : positions) {
                if (position.provenRealizedPnL() == null)
                    throw new IllegalArgumentException("READY position has unproved realized amount");
                positionRealized = positionRealized.add(position.provenRealizedPnL());
                if (position.remainingQuantity().signum() > 0) {
                    if (position.unrealizedPnL() == null)
                        throw new IllegalArgumentException("READY position has unproved remaining amount");
                    positionUnrealized = positionUnrealized.add(position.unrealizedPnL());
                }
            }
            if (realizedPnL.compareTo(positionRealized) != 0
                    || unrealizedPnL.compareTo(positionUnrealized) != 0)
                throw new IllegalArgumentException("Position and Portfolio aggregate disagree");
        }
    }
}
