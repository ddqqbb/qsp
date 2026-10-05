package com.qsp.strategy.domain.signal;

import com.qsp.strategy.domain.indicator.IndicatorPrecision;
import com.qsp.strategy.domain.indicator.IndicatorStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;

/** Pure normalized weighted aggregation over registered versioned component rules. */
public final class DefaultSignalEngine implements SignalEngine {
    private final SignalComponentEvaluatorRegistry registry;

    public DefaultSignalEngine(SignalComponentEvaluatorRegistry registry) {
        if (registry == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        this.registry = registry;
    }

    @Override public SignalSnapshot evaluate(SignalContext context, SignalDefinition definition) {
        if (context == null || definition == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
        var requirements = new TreeMap<String, com.qsp.strategy.domain.indicator.IndicatorRequirement>();
        definition.indicatorRequirements().forEach(r -> requirements.put(r.alias(), r));
        var references = new ArrayList<IndicatorReference>();
        SignalFailure unready = null;
        for (var component : definition.components()) {
            for (var alias : component.requiredIndicatorAliases()) {
                var key = requirements.get(alias).definition().key();
                var result = context.indicatorSnapshot().results().get(key);
                if (result == null) {
                    if (unready == null) unready = SignalFailure.MISSING_REQUIRED_INDICATOR;
                } else if (result.status() == IndicatorStatus.FAILED) {
                    return unavailable(context, definition, SignalCalculationStatus.FAILED,
                            SignalFailure.REQUIRED_INDICATOR_FAILED, List.of());
                } else if (result.status() == IndicatorStatus.NOT_READY) {
                    if (unready == null) unready = SignalFailure.REQUIRED_INDICATOR_NOT_READY;
                } else {
                    references.add(new IndicatorReference(alias, key, result.value()));
                }
            }
        }
        if (unready != null)
            return unavailable(context, definition, SignalCalculationStatus.NOT_READY, unready, List.of());

        var scores = new ArrayList<ComponentScore>();
        var allReferences = new TreeMap<String, IndicatorReference>();
        var total = BigDecimal.ZERO;
        for (var component : definition.components()) {
            var required = references.stream().filter(r -> component.requiredIndicatorAliases().contains(r.alias()))
                    .distinct().toList();
            required.forEach(r -> allReferences.put(r.alias(), r));
            SignalComponentEvaluator evaluator;
            try {
                evaluator = registry.require(component.evaluatorId());
            } catch (InvalidSignalException failure) {
                return unavailable(context, definition, SignalCalculationStatus.FAILED,
                        SignalFailure.UNSUPPORTED_EVALUATOR, new ArrayList<>(allReferences.values()));
            }
            SignalScore score;
            try {
                score = evaluator.evaluate(context, component, required);
            } catch (InvalidSignalException failure) {
                if (failure.reason() == InvalidSignalException.Reason.INVALID_SCORE)
                    return unavailable(context, definition, SignalCalculationStatus.FAILED,
                            SignalFailure.INVALID_COMPONENT_SCORE, new ArrayList<>(allReferences.values()));
                return unavailable(context, definition, SignalCalculationStatus.FAILED,
                        SignalFailure.EVALUATOR_FAILED, new ArrayList<>(allReferences.values()));
            } catch (RuntimeException failure) {
                return unavailable(context, definition, SignalCalculationStatus.FAILED,
                        SignalFailure.EVALUATOR_FAILED, new ArrayList<>(allReferences.values()));
            }
            if (score == null)
                return unavailable(context, definition, SignalCalculationStatus.FAILED,
                        SignalFailure.INVALID_COMPONENT_SCORE, new ArrayList<>(allReferences.values()));
            var contribution = ComponentScore.ready(component.key(), component.evaluatorId(),
                    score, component.weight(), required);
            scores.add(contribution);
            total = total.add(contribution.weightedScore(), IndicatorPrecision.MATH_CONTEXT);
        }
        final SignalScore score;
        try {
            score = new SignalScore(total);
        } catch (InvalidSignalException failure) {
            return unavailable(context, definition, SignalCalculationStatus.FAILED,
                    SignalFailure.INVALID_COMPONENT_SCORE, new ArrayList<>(allReferences.values()));
        }
        var state = total.compareTo(definition.greenThreshold()) >= 0 ? SignalState.GREEN
                : total.compareTo(definition.redThreshold()) <= 0 ? SignalState.RED : SignalState.NEUTRAL;
        var evidence = new SignalEvidence(Optional.of(score), definition.greenThreshold(),
                definition.redThreshold(), scores, new ArrayList<>(allReferences.values()), Optional.empty());
        return SignalSnapshot.calculated(context, definition, SignalCalculationStatus.READY,
                Optional.of(state), Optional.of(score), scores, evidence);
    }

    private static SignalSnapshot unavailable(SignalContext context, SignalDefinition definition,
            SignalCalculationStatus status, SignalFailure failure, List<IndicatorReference> references) {
        var evidence = new SignalEvidence(Optional.empty(), definition.greenThreshold(),
                definition.redThreshold(), List.of(), references, Optional.of(failure));
        return SignalSnapshot.calculated(context, definition, status, Optional.empty(), Optional.empty(),
                List.of(), evidence);
    }
}
