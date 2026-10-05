package com.qsp.strategy.domain.signal;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Bounded structured calculation evidence, without history or mutable context. */
public record SignalEvidence(Optional<SignalScore> score, BigDecimal greenThreshold,
        BigDecimal redThreshold, List<ComponentScore> components,
        List<IndicatorReference> indicatorReferences, Optional<SignalFailure> failure) {
    public SignalEvidence {
        if (score == null || greenThreshold == null || redThreshold == null
                || components == null || indicatorReferences == null || failure == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        components = components.stream().sorted(Comparator.comparing(ComponentScore::key)).toList();
        indicatorReferences = indicatorReferences.stream().sorted(Comparator.comparing(IndicatorReference::alias)
                .thenComparing(IndicatorReference::key)).toList();
    }
}
