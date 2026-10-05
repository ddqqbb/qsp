package com.qsp.strategy.domain.signal;

import com.qsp.strategy.domain.indicator.IndicatorPrecision;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public record ComponentScore(ComponentKey key, String evaluatorId, SignalScore score, BigDecimal weight,
        BigDecimal weightedScore, SignalCalculationStatus status, List<IndicatorReference> evidence) {
    public ComponentScore {
        if (key == null || evaluatorId == null || evaluatorId.isBlank()
                || score == null || weight == null || weightedScore == null
                || status != SignalCalculationStatus.READY || evidence == null
                || weight.compareTo(BigDecimal.ZERO) < 0 || weight.compareTo(BigDecimal.ONE) > 0
                || weightedScore.compareTo(score.value().multiply(weight, IndicatorPrecision.MATH_CONTEXT)) != 0)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        evidence = evidence.stream().sorted(Comparator.comparing(IndicatorReference::alias)
                .thenComparing(IndicatorReference::key)).toList();
        weight = weight.stripTrailingZeros();
        weightedScore = weightedScore.stripTrailingZeros();
    }

    public static ComponentScore ready(ComponentKey key, String evaluatorId, SignalScore score, BigDecimal weight,
            List<IndicatorReference> evidence) {
        return new ComponentScore(key, evaluatorId, score, weight,
                score.value().multiply(weight, IndicatorPrecision.MATH_CONTEXT),
                SignalCalculationStatus.READY, evidence);
    }
}
