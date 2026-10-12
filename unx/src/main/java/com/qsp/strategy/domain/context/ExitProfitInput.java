package com.qsp.strategy.domain.context;

import com.qsp.strategy.domain.decision.ReasonCode;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Portfolio-qualified exact operands, or a typed refusal to qualify them. */
public record ExitProfitInput(BigDecimal originalCost, BigDecimal fullNetProfit,
        String sourceHash, ExitSourceIdentity sourceIdentity, String peakHash,
        ReasonCode unavailablePrimary, List<ReasonCode> unavailableSecondary,
        List<String> sourceReasons) {
    public ExitProfitInput {
        unavailableSecondary = List.copyOf(Objects.requireNonNull(unavailableSecondary));
        sourceReasons = List.copyOf(Objects.requireNonNull(sourceReasons));
        if (unavailablePrimary == null) {
            if (originalCost == null || originalCost.signum() <= 0 || fullNetProfit == null
                    || sourceHash == null || !sourceHash.matches("[0-9a-f]{64}")
                    || sourceIdentity == null || !sourceIdentity.complete()
                    || !unavailableSecondary.isEmpty() || !sourceReasons.isEmpty())
                throw new IllegalArgumentException("qualified exact profit proof required");
        } else if (originalCost != null || fullNetProfit != null
                || (sourceHash == null) != (sourceIdentity == null))
            throw new IllegalArgumentException("unavailable input cannot assert operands or partial proof");
        if (sourceHash != null && !sourceHash.matches("[0-9a-f]{64}")
                || peakHash != null && !peakHash.matches("[0-9a-f]{64}")
                || peakHash != null && sourceHash == null)
            throw new IllegalArgumentException("invalid source content proof");
    }

    public static ExitProfitInput qualified(BigDecimal cost, BigDecimal profit, String sourceHash,
            ExitSourceIdentity sourceIdentity) {
        return qualified(cost, profit, sourceHash, sourceIdentity, null);
    }

    public static ExitProfitInput qualified(BigDecimal cost, BigDecimal profit, String sourceHash,
            ExitSourceIdentity sourceIdentity, String peakHash) {
        return new ExitProfitInput(cost, profit, sourceHash, sourceIdentity, peakHash,
                null, List.of(), List.of());
    }

    public static ExitProfitInput unavailable(ReasonCode primary, List<ReasonCode> secondary,
            List<String> sourceReasons) {
        return unavailable(primary, secondary, sourceReasons, null, null, null);
    }

    public static ExitProfitInput unavailable(ReasonCode primary, List<ReasonCode> secondary,
            List<String> sourceReasons, String sourceHash, ExitSourceIdentity sourceIdentity,
            String peakHash) {
        return new ExitProfitInput(null, null, sourceHash, sourceIdentity, peakHash,
                Objects.requireNonNull(primary), secondary, sourceReasons);
    }

    public boolean qualified() { return unavailablePrimary == null; }

    public boolean reaches(BigDecimal threshold) {
        if (!qualified()) throw new IllegalStateException("unqualified profit input");
        return fullNetProfit.compareTo(originalCost.multiply(threshold)) >= 0;
    }
}
