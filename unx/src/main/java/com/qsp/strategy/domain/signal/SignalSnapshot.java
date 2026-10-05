package com.qsp.strategy.domain.signal;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Calculation result; B02 owns previous state and edge, W05 owns definition hash. */
public record SignalSnapshot(UUID strategyVersionId, String symbol, String interval,
        Instant asOfKlineOpenTime, String definitionSchemaVersion, SignalCalculationStatus status,
        Optional<SignalState> signalState, Optional<SignalScore> signalScore,
        List<ComponentScore> componentScores, SignalEvidence evidence,
        Optional<SignalState> previousSignalState, Optional<SignalEdge> signalEdge,
        Optional<String> definitionHash, Optional<Instant> calculatedAt) {
    public SignalSnapshot {
        if (strategyVersionId == null || symbol == null || symbol.isBlank()
                || interval == null || interval.isBlank() || asOfKlineOpenTime == null
                || definitionSchemaVersion == null || definitionSchemaVersion.isBlank()
                || status == null || signalState == null || signalScore == null
                || componentScores == null || evidence == null || previousSignalState == null
                || signalEdge == null || definitionHash == null || calculatedAt == null
                || (status == SignalCalculationStatus.READY) != (signalState.isPresent() && signalScore.isPresent())
                || !signalScore.equals(evidence.score())
                || status == SignalCalculationStatus.READY && componentScores.isEmpty()
                || status == SignalCalculationStatus.READY && evidence.failure().isPresent()
                || status != SignalCalculationStatus.READY && evidence.failure().isEmpty()
                || status != SignalCalculationStatus.READY
                    && (!componentScores.isEmpty() || signalState.isPresent() || signalScore.isPresent()))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        componentScores = componentScores.stream().sorted(Comparator.comparing(ComponentScore::key)).toList();
        if (!componentScores.equals(evidence.components()))
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
    }

    public static SignalSnapshot calculated(SignalContext context, SignalDefinition definition,
            SignalCalculationStatus status, Optional<SignalState> state, Optional<SignalScore> score,
            List<ComponentScore> components, SignalEvidence evidence) {
        return new SignalSnapshot(context.strategyVersionId(), context.symbol(), context.interval(),
                context.asOfKlineOpenTime(), definition.schemaVersion(), status, state, score,
                components, evidence, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public SignalSnapshot accepted(Optional<SignalState> previous, SignalEdge edge, Instant at) {
        if (status != SignalCalculationStatus.READY || at == null || edge == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_SNAPSHOT);
        return new SignalSnapshot(strategyVersionId, symbol, interval, asOfKlineOpenTime,
                definitionSchemaVersion, status, signalState, signalScore, componentScores,
                evidence, previous, Optional.of(edge), definitionHash, Optional.of(at));
    }
}
