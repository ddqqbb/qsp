package com.qsp.trading.application;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Bounded evidence contains only facts actually consulted. */
public record TradeEligibilityResult(UUID tradingIntentId, long intentRevision, boolean eligible,
        EligibilityReason primaryReasonCode, List<EligibilityReason> reasonCodes,
        Instant checkedAt, Map<String, String> evidence,
        NormalizedExecutionCandidate normalizedExecutionCandidate) {
    public TradeEligibilityResult {
        reasonCodes = List.copyOf(reasonCodes);
        evidence = Map.copyOf(evidence);
        if (evidence.size() > 24 || evidence.entrySet().stream().anyMatch(e ->
                e.getKey().length() > 64 || e.getValue().length() > 256))
            throw new IllegalArgumentException("eligibility evidence too large");
        if (eligible != (primaryReasonCode == EligibilityReason.ELIGIBLE)
                || reasonCodes.size() != 1 || reasonCodes.getFirst() != primaryReasonCode)
            throw new IllegalArgumentException("inconsistent eligibility result");
    }
}
