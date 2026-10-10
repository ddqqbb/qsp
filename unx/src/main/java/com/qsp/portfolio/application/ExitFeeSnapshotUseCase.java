package com.qsp.portfolio.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.portfolio.api.ExitFeeEstimateRequest;
import com.qsp.portfolio.api.ExitFeeEstimateResult;
import com.qsp.portfolio.api.ExitFeeEstimateResult.Reason;
import com.qsp.portfolio.api.ExitFeeEstimates;
import com.qsp.portfolio.api.ExitFeeRevocationProof;
import com.qsp.portfolio.api.ExitFeeSnapshotFreezes;
import com.qsp.portfolio.api.ExitFeeSnapshotTerms;
import com.qsp.portfolio.api.ExitFeeSourceAuthority;
import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.domain.ExitFeeEstimationPolicy;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.time.temporal.ChronoUnit;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Portfolio verifies independently attested frozen source facts before any prospective fee math. */
public final class ExitFeeSnapshotUseCase implements ExitFeeEstimates, ExitFeeSnapshotFreezes {
    private final ExitFeeSourceAuthority authority;
    private final Set<String> approvedIssuers;
    private final ExitFeeSnapshotStore store;
    private final MarketValuationPriceQueryService market;
    private final QspClock clock;
    private final TransactionTemplate transactions;

    public ExitFeeSnapshotUseCase(ExitFeeSourceAuthority authority, Set<String> approvedIssuers,
            ExitFeeSnapshotStore store, MarketValuationPriceQueryService market,
            QspClock clock, PlatformTransactionManager manager) {
        this.authority = Objects.requireNonNull(authority);
        this.approvedIssuers = Set.copyOf(Objects.requireNonNull(approvedIssuers));
        this.store = Objects.requireNonNull(store);
        this.market = Objects.requireNonNull(market);
        this.clock = Objects.requireNonNull(clock);
        this.transactions = new TransactionTemplate(Objects.requireNonNull(manager));
    }

    @Override public FreezeResult freeze(UUID sourceFactId) {
        Objects.requireNonNull(sourceFactId);
        var attested = authority.preAttestedSnapshot(sourceFactId);
        if (attested.isEmpty() || !sourceFactId.equals(attested.get().sourceFactId())
                || !approvedIssuers.contains(attested.get().issuerId()))
            return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        ExitFeeSnapshotTerms terms = attested.get();
        if (!validSource(terms) || terms.sourceCapturedAt().isAfter(clock.now()))
            return new FreezeResult(FreezeResult.Status.INVALID_SOURCE, null);
        String hash = ExitFeeSnapshotHash.of(terms);
        return transactions.execute(status -> store.freeze(terms, hash));
    }

    @Override public FreezeResult revoke(UUID sourceFactId) {
        Objects.requireNonNull(sourceFactId);
        var attested = authority.preAttestedRevocation(sourceFactId);
        if (attested.isEmpty() || !sourceFactId.equals(attested.get().sourceFactId()))
            return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        ExitFeeRevocationProof proof = attested.get();
        var original = authority.preAttestedSnapshotForRevocation(proof.snapshotId());
        if (original.isEmpty() || !proof.snapshotId().equals(original.get().snapshotId())
                || !approvedIssuers.contains(original.get().issuerId()) || !validSource(original.get())
                || !proof.issuerId().equals(original.get().issuerId())
                || !proof.originalSourceFactId().equals(original.get().sourceFactId())
                || !proof.originalIssuanceProofId().equals(original.get().issuanceProofId())
                || !proof.originalContentHash().equals(ExitFeeSnapshotHash.of(original.get()))
                || !proof.issuedAt().equals(proof.issuedAt().truncatedTo(ChronoUnit.MICROS))
                || proof.issuedAt().isAfter(clock.now()))
            return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        var bySource = authority.preAttestedSnapshot(original.get().sourceFactId());
        if (bySource.isEmpty()
                || !original.get().snapshotId().equals(bySource.get().snapshotId())
                || !original.get().sourceFactId().equals(bySource.get().sourceFactId())
                || !ExitFeeSnapshotHash.of(original.get()).equals(ExitFeeSnapshotHash.of(bySource.get())))
            return new FreezeResult(FreezeResult.Status.PENDING_AUTHORITY, null);
        return transactions.execute(status -> store.revoke(proof, original.get()));
    }

    @Override public ExitFeeEstimateResult estimate(ExitFeeEstimateRequest request) {
        Objects.requireNonNull(request);
        if (!allowedMode(request.executionMode()))
            return ExitFeeEstimateResult.pending(Reason.UNSUPPORTED_EXECUTION_MODE);
        if (!validScope(request.executionMode(), request.runScope(), request.runIdentity())
                || !request.symbol().matches("[A-Z0-9]{2,32}"))
            return ExitFeeEstimateResult.pending(Reason.SCOPE_MISMATCH);
        if (request.estimatedGrossExitQuote() == null || request.estimatedGrossExitQuote().signum() < 0)
            return ExitFeeEstimateResult.pending(Reason.INVALID_GROSS_QUOTE);
        if (approvedIssuers.isEmpty())
            return ExitFeeEstimateResult.pending(Reason.SOURCE_AUTHORITY_UNAVAILABLE);
        if (!store.commitTrackingEnabled())
            return ExitFeeEstimateResult.pending(Reason.COMMIT_PROVENANCE_UNAVAILABLE);

        List<ExitFeeSnapshotStore.StoredSnapshot> selected = store.eligible(request);
        if (selected.isEmpty()) return ExitFeeEstimateResult.pending(Reason.NO_FROZEN_VERSION);
        if (selected.size() > 1) return ExitFeeEstimateResult.pending(Reason.AMBIGUOUS_VERSION);
        var stored = selected.getFirst();
        ExitFeeSnapshotTerms terms = stored.terms();
        if (stored.committedAt() == null)
            return ExitFeeEstimateResult.pending(Reason.COMMIT_PROVENANCE_UNAVAILABLE);
        if (stored.conflict()) return ExitFeeEstimateResult.pending(Reason.FROZEN_CONFLICT);
        if (stored.revoked()) return ExitFeeEstimateResult.pending(Reason.REVOKED);
        if (!approvedIssuers.contains(terms.issuerId()) || !validSource(terms)
                || !stored.contentHash().equals(ExitFeeSnapshotHash.of(terms)))
            return ExitFeeEstimateResult.pending(Reason.SOURCE_PROOF_MISMATCH);
        var attested = authority.preAttestedSnapshot(terms.sourceFactId());
        if (attested.isEmpty() || !terms.snapshotId().equals(attested.get().snapshotId())
                || !stored.contentHash().equals(ExitFeeSnapshotHash.of(attested.get())))
            return ExitFeeEstimateResult.pending(Reason.SOURCE_PROOF_MISMATCH);
        if (!terms.quoteCurrency().equals(request.quoteCurrency())
                || !terms.accountingCurrency().equals(request.accountingCurrency())
                || !terms.feeAsset().equals(request.feeAsset()))
            return ExitFeeEstimateResult.pending(Reason.CURRENCY_MISMATCH);
        if (!"QUOTE_PROPORTIONAL".equals(terms.feeModel()) || terms.quoteFeeRate() == null
                || terms.quoteFeeRate().signum() < 0 || !terms.feeAsset().equals(terms.quoteCurrency())
                || !terms.accountingCurrency().equals(terms.quoteCurrency()))
            return ExitFeeEstimateResult.pending(Reason.UNSUPPORTED_FEE_MODEL);

        ValuationPriceEvidence marketEvidence = market.priceAt(new ValuationPriceRequest(
                request.symbol(), request.marketInterval(), request.valuationAsOf()));
        if (marketEvidence.status() != ValuationPriceEvidence.Status.QUALIFIED
                || marketEvidence.fact().isEmpty())
            return ExitFeeEstimateResult.pending(Reason.MARKET_EVIDENCE_UNAVAILABLE);
        var price = marketEvidence.fact().orElseThrow();
        if (!price.symbol().equals(request.symbol()) || !price.interval().equals(request.marketInterval())
                || !"BINANCE".equals(price.source())
                || !price.valuationAsOf().equals(request.valuationAsOf())
                || price.closeTime().isAfter(request.valuationAsOf())
                || price.firstAcceptedClosedAt().isAfter(request.valuationAsOf())
                || price.committedAt().isAfter(request.valuationAsOf()))
            return ExitFeeEstimateResult.pending(Reason.MARKET_EVIDENCE_UNAVAILABLE);

        var estimated = ExitFeeEstimationPolicy.estimateQuoteFee(
                request.estimatedGrossExitQuote(), terms.quoteFeeRate());
        return ExitFeeEstimateResult.estimated(new ExitFeeEstimateResult.FeeFact(
                terms.snapshotId(), terms.policyId(), terms.version(), stored.contentHash(),
                terms.issuerId(), terms.sourceOwner(), terms.sourceFactId(), terms.issuanceProofId(),
                terms.captureId(), terms.executionMode(), terms.runScope(), terms.runIdentity(),
                terms.strategyVersionId(), terms.symbol(), terms.side(), terms.quoteCurrency(),
                terms.accountingCurrency(), terms.feeAsset(), terms.feeModel(), terms.quoteFeeRate(),
                request.estimatedGrossExitQuote(), estimated,
                terms.effectiveFrom(), terms.effectiveTo(), terms.issuedAt(), terms.sourceCapturedAt(), stored.frozenAt(),
                stored.committedAt(), request.valuationAsOf(), price));
    }

    private static boolean validSource(ExitFeeSnapshotTerms terms) {
        return allowedMode(terms.executionMode())
                && terms.effectiveFrom().equals(terms.effectiveFrom().truncatedTo(ChronoUnit.MICROS))
                && terms.effectiveTo().equals(terms.effectiveTo().truncatedTo(ChronoUnit.MICROS))
                && terms.issuedAt().equals(terms.issuedAt().truncatedTo(ChronoUnit.MICROS))
                && terms.sourceCapturedAt().equals(terms.sourceCapturedAt().truncatedTo(ChronoUnit.MICROS))
                && validScope(terms.executionMode(), terms.runScope(), terms.runIdentity())
                && terms.symbol().matches("[A-Z0-9]{2,32}")
                && "SELL".equals(terms.side())
                && asset(terms.quoteCurrency()) && asset(terms.accountingCurrency())
                && asset(terms.feeAsset())
                && (terms.quoteFeeRate() == null || terms.quoteFeeRate().signum() >= 0);
    }

    private static boolean allowedMode(String mode) {
        return Set.of("PAPER", "BACKTEST", "SHADOW").contains(mode);
    }

    private static boolean validScope(String mode, String scope, String runIdentity) {
        try {
            new PortfolioScope(mode, scope);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        return runIdentity != null && runIdentity.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                && !("PAPER".equals(mode) && runIdentity.equals("paper"));
    }

    private static boolean asset(String code) {
        return code != null && code.matches("[A-Z0-9]{2,16}");
    }
}
