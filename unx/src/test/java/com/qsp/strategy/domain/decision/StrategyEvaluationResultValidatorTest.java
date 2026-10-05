package com.qsp.strategy.domain.decision;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StrategyEvaluationResultValidatorTest {
    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);
    private final StrategyEvaluationResultValidator validator = new StrategyEvaluationResultValidator();

    private static StrategyDecision decision(DecisionType type, UUID target) {
        return new StrategyDecision(type, target, ReasonCode.NO_SIGNAL_EDGE,
                List.of(), DecisionEvidence.empty());
    }

    @Test void validatesTargetAndPrimaryReasonAtDecisionConstruction() {
        for (var type : List.of(DecisionType.SELL, DecisionType.HOLD)) {
            assertThrows(InvalidStrategyResultException.class, () -> decision(type, null));
        }
        assertThrows(InvalidStrategyResultException.class, () -> decision(DecisionType.BUY, A));
        assertThrows(NullPointerException.class, () -> new StrategyDecision(DecisionType.HOLD, A,
                null, List.of(), DecisionEvidence.empty()));
    }

    @Test void rejectsDuplicateAndGlobalConflicts() {
        assertInvalid(decision(DecisionType.BUY, null), decision(DecisionType.BUY, null));
        assertInvalid(decision(DecisionType.SELL, A), decision(DecisionType.SELL, A));
        assertInvalid(decision(DecisionType.SELL, A), decision(DecisionType.HOLD, A));
        assertInvalid(decision(DecisionType.SKIP, null), decision(DecisionType.BUY, null));
        assertInvalid(decision(DecisionType.SKIP, null), decision(DecisionType.HOLD, A));
        assertInvalid(decision(DecisionType.NO_ACTION, null), decision(DecisionType.BUY, null));
        assertInvalid(decision(DecisionType.NO_ACTION, null), decision(DecisionType.HOLD, A));
    }

    @Test void acceptsBuyAndIndependentPositionDecisions() {
        validator.validate(List.of(decision(DecisionType.BUY, null)));
        validator.validate(List.of(decision(DecisionType.SELL, A), decision(DecisionType.HOLD, B)));
        validator.validate(List.of(decision(DecisionType.BUY, null),
                decision(DecisionType.SELL, A), decision(DecisionType.HOLD, B)));
    }

    @Test void evidenceIsBoundedAndImmutable() {
        var facts = new java.util.HashMap<String, String>();
        for (int i = 0; i < 17; i++) facts.put("fact" + i, "value");
        assertThrows(InvalidStrategyResultException.class,
                () -> new DecisionEvidence(facts, Map.of(), Map.of()));
        assertThrows(InvalidStrategyResultException.class,
                () -> new DecisionEvidence(Map.of("fact", "x".repeat(257)), Map.of(), Map.of()));
        var evidence = new DecisionEvidence(Map.of("fact", "value"), Map.of(), Map.of());
        assertThrows(UnsupportedOperationException.class, () -> evidence.textFacts().put("other", "value"));
    }

    private void assertInvalid(StrategyDecision... decisions) {
        assertThrows(InvalidStrategyResultException.class, () -> validator.validate(List.of(decisions)));
        assertThrows(InvalidStrategyResultException.class,
                () -> new StrategyEvaluationResult(List.of(decisions)));
    }
}
