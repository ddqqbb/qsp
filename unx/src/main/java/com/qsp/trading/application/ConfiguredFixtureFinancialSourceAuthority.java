package com.qsp.trading.application;

import com.qsp.trading.domain.FeeValuationEvidence;
import com.qsp.trading.domain.Fill;
import com.qsp.trading.domain.FillSource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.math.BigDecimal;

/** Explicit immutable allowlist of simulator facts. No Live source or symbol parsing. */
public final class ConfiguredFixtureFinancialSourceAuthority implements FinancialSourceAuthority {
    public record AssetPairProof(FillSource source, String provider, String symbol,
            String baseAsset, String quoteAsset, String auditReference) { }
    public record FeeIssuerProof(FillSource source, String provider, String issuer,
            String authorityType, String auditReference) { }

    private final List<AssetPairProof> pairs;
    private final List<FeeIssuerProof> issuers;
    private final List<FeeValuationEvidence> approvedEvidence;

    public ConfiguredFixtureFinancialSourceAuthority(List<AssetPairProof> pairs,
            List<FeeIssuerProof> issuers) {
        this(pairs, issuers, List.of());
    }

    /** Every trusted fixture valuation is pre-attested as an exact fact, not an issuer label. */
    public ConfiguredFixtureFinancialSourceAuthority(List<AssetPairProof> pairs,
            List<FeeIssuerProof> issuers, List<FeeValuationEvidence> approvedEvidence) {
        this.pairs = List.copyOf(Objects.requireNonNull(pairs));
        this.issuers = List.copyOf(Objects.requireNonNull(issuers));
        this.approvedEvidence = List.copyOf(Objects.requireNonNull(approvedEvidence));
        for (var p : this.pairs) {
            if (p.source() == FillSource.EXCHANGE || !valid(p.provider())
                    || !valid(p.symbol()) || !asset(p.baseAsset()) || !asset(p.quoteAsset())
                    || p.baseAsset().equals(p.quoteAsset()) || !valid(p.auditReference()))
                throw new IllegalArgumentException("invalid fixture asset pair proof");
            if (this.pairs.stream().filter(other -> samePairKey(p, other)).count() != 1)
                throw new IllegalArgumentException("ambiguous fixture asset pair proof");
        }
        for (var e : this.approvedEvidence) {
            if (this.issuers.stream().noneMatch(i -> i.issuer().equals(e.issuer())
                    && i.authorityType().equals(e.authorityType())))
                throw new IllegalArgumentException("fee fact has no configured fixture issuer");
        }
        for (var i : this.issuers) {
            if (i.source() == FillSource.EXCHANGE || !valid(i.provider())
                    || !valid(i.issuer()) || !valid(i.auditReference())
                    || !i.authorityType().equals(typeFor(i.source())))
                throw new IllegalArgumentException("invalid fixture fee issuer proof");
            if (this.issuers.stream().filter(other -> sameIssuerKey(i, other)).count() != 1)
                throw new IllegalArgumentException("ambiguous fixture fee issuer proof");
        }
    }

    @Override public Optional<String> baseAsset(Fill f) {
        Objects.requireNonNull(f);
        return pairs.stream().filter(p -> p.source() == f.identity().source()
                && p.provider().equals(f.identity().provider())
                && p.symbol().equals(f.symbol())
                && p.quoteAsset().equals(f.fee().accountingCurrency()))
                .map(AssetPairProof::baseAsset).findFirst();
    }

    @Override public boolean permits(Fill f, FeeValuationEvidence e) {
        Objects.requireNonNull(f); Objects.requireNonNull(e);
        return baseAsset(f).isPresent() && issuers.stream().anyMatch(i ->
                i.source() == f.identity().source()
                && i.provider().equals(f.identity().provider())
                && i.issuer().equals(e.issuer())
                && i.authorityType().equals(e.authorityType()))
                && approvedEvidence.stream().anyMatch(approved -> sameFact(approved, e));
    }

    private static boolean sameFact(FeeValuationEvidence a, FeeValuationEvidence b) {
        return a.evidenceId().equals(b.evidenceId()) && a.fillId().equals(b.fillId())
                && a.issuer().equals(b.issuer()) && a.authorityType().equals(b.authorityType())
                && a.sourceEvidenceKey().equals(b.sourceEvidenceKey())
                && a.originalFeeAmount().compareTo(b.originalFeeAmount()) == 0
                && a.originalFeeAsset().equals(b.originalFeeAsset())
                && a.accountingCurrency().equals(b.accountingCurrency())
                && a.valuationStatus() == b.valuationStatus()
                && sameDecimal(a.conversionRate(), b.conversionRate())
                && a.feeQuoteValue().compareTo(b.feeQuoteValue()) == 0
                && Objects.equals(a.conversionSource(), b.conversionSource())
                && Objects.equals(a.conversionAsOf(), b.conversionAsOf())
                && a.sourceFactAt().equals(b.sourceFactAt())
                && a.recordedAt().equals(b.recordedAt())
                && Objects.equals(a.predecessorEvidenceId(), b.predecessorEvidenceId());
    }
    private static boolean sameDecimal(BigDecimal a, BigDecimal b) {
        return a == null ? b == null : b != null && a.compareTo(b) == 0;
    }

    private static boolean samePairKey(AssetPairProof a, AssetPairProof b) {
        return a.source() == b.source() && a.provider().equals(b.provider())
                && a.symbol().equals(b.symbol()) && a.quoteAsset().equals(b.quoteAsset());
    }
    private static boolean sameIssuerKey(FeeIssuerProof a, FeeIssuerProof b) {
        return a.source() == b.source() && a.provider().equals(b.provider())
                && a.issuer().equals(b.issuer()) && a.authorityType().equals(b.authorityType());
    }
    private static String typeFor(FillSource source) {
        return switch (source) {
            case PAPER_SIMULATOR -> "PAPER_FIXTURE";
            case BACKTEST_SIMULATOR -> "BACKTEST_FIXTURE";
            case SHADOW_SIMULATOR -> "SHADOW_FIXTURE";
            case EXPERIMENT_SIMULATOR -> "EXPERIMENT_FIXTURE";
            case EXCHANGE -> throw new IllegalArgumentException("LIVE fee authority is unavailable");
        };
    }
    private static boolean valid(String text) {
        return text != null && !text.isBlank() && text.equals(text.trim());
    }
    private static boolean asset(String code) {
        return code != null && code.matches("[A-Z0-9]{2,16}");
    }
}
