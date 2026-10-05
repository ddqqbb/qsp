package com.qsp.strategy.domain.signal;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class SignalComponentEvaluatorRegistry {
    private final Map<String, SignalComponentEvaluator> evaluators;

    public SignalComponentEvaluatorRegistry(List<SignalComponentEvaluator> evaluators) {
        if (evaluators == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        var copy = new TreeMap<String, SignalComponentEvaluator>();
        for (var evaluator : evaluators) {
            if (evaluator == null || evaluator.evaluatorId() == null
                    || !evaluator.evaluatorId().matches("[A-Za-z][A-Za-z0-9._-]*"))
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
            if (copy.putIfAbsent(evaluator.evaluatorId(), evaluator) != null)
                throw new InvalidSignalException(InvalidSignalException.Reason.DUPLICATE_EVALUATOR);
        }
        this.evaluators = Collections.unmodifiableMap(copy);
    }

    public SignalComponentEvaluator require(String id) {
        var evaluator = evaluators.get(id);
        if (evaluator == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.UNSUPPORTED_EVALUATOR);
        return evaluator;
    }
}
