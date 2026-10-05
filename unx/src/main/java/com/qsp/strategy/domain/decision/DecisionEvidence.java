package com.qsp.strategy.domain.decision;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Small typed, JSON-compatible decision facts; callers must never place secrets here. */
public record DecisionEvidence(Map<String, String> textFacts,
        Map<String, BigDecimal> decimalFacts, Map<String, Boolean> booleanFacts) {
    public DecisionEvidence {
        textFacts = sortedCopy(textFacts);
        decimalFacts = sortedCopy(decimalFacts);
        booleanFacts = sortedCopy(booleanFacts);
        if (textFacts.size() + decimalFacts.size() + booleanFacts.size() > 16)
            throw new InvalidStrategyResultException("too many evidence facts");
        textFacts.values().forEach(value -> {
            if (value.length() > 256) throw new InvalidStrategyResultException("evidence text too long");
        });
        decimalFacts.values().forEach(value -> {
            if (value.toPlainString().length() > 128)
                throw new InvalidStrategyResultException("evidence decimal too long");
        });
    }

    public static DecisionEvidence empty() {
        return new DecisionEvidence(Map.of(), Map.of(), Map.of());
    }

    private static <T> Map<String, T> sortedCopy(Map<String, T> facts) {
        Objects.requireNonNull(facts, "facts");
        var copy = new TreeMap<String, T>();
        facts.forEach((key, value) -> {
            if (key == null || key.isBlank() || key.length() > 64) {
                throw new InvalidStrategyResultException("evidence key must not be blank");
            }
            copy.put(key, Objects.requireNonNull(value, "evidence value"));
        });
        return Collections.unmodifiableMap(copy);
    }
}
