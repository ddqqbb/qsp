package com.qsp.strategy.domain.decision;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StrategyEvaluationResultTest {
    private static final UUID A = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID B = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final DecisionEvidence EMPTY = DecisionEvidence.empty();

    private static StrategyDecision decision(DecisionType type, UUID target) {
        return new StrategyDecision(type, target, ReasonCode.NO_SIGNAL_EDGE, List.of(), EMPTY);
    }

    private static void invalid(StrategyDecision... decisions) {
        assertThrows(InvalidStrategyResultException.class,
                () -> new StrategyEvaluationResult(Arrays.asList(decisions)));
    }

    @Test void vocabularyAndTargetRules() {
        assertArrayEquals(new DecisionType[] {DecisionType.BUY, DecisionType.SELL,
                DecisionType.HOLD, DecisionType.SKIP, DecisionType.NO_ACTION}, DecisionType.values());
        for (DecisionType type : DecisionType.values()) {
            boolean targeted = type == DecisionType.SELL || type == DecisionType.HOLD;
            assertDoesNotThrow(() -> decision(type, targeted ? A : null));
            assertThrows(InvalidStrategyResultException.class,
                    () -> decision(type, targeted ? null : A));
        }
    }

    @Test void reasonCodesAreCanonicalAndImmutable() {
        var input = new ArrayList<>(List.of(ReasonCode.SELL_SIGNAL_EDGE,
                ReasonCode.BUY_SIGNAL_EDGE, ReasonCode.SELL_SIGNAL_EDGE));
        var decision = new StrategyDecision(DecisionType.BUY, null,
                ReasonCode.NO_SIGNAL_EDGE, input, EMPTY);
        input.clear();
        assertEquals(List.of(ReasonCode.BUY_SIGNAL_EDGE, ReasonCode.SELL_SIGNAL_EDGE,
                ReasonCode.NO_SIGNAL_EDGE), decision.reasonCodes());
        assertThrows(UnsupportedOperationException.class,
                () -> decision.reasonCodes().add(ReasonCode.INVALID_CONTEXT));
        assertThrows(NullPointerException.class,
                () -> new StrategyDecision(DecisionType.BUY, null, null, List.of(), EMPTY));
        assertThrows(NullPointerException.class,
                () -> new StrategyDecision(DecisionType.BUY, null, ReasonCode.NO_SIGNAL_EDGE,
                        Arrays.asList((ReasonCode) null), EMPTY));
    }

    @Test void evidenceCopiesAndSortsTypedFactsWithoutChangingDecimals() {
        var texts = new LinkedHashMap<String, String>();
        texts.put("signal.state", "GREEN");
        texts.put("signal.edge", "BUY_TRIGGER");
        var decimals = new LinkedHashMap<String, BigDecimal>();
        decimals.put("signal.score", new BigDecimal("0.7400"));
        var evidence = new DecisionEvidence(texts, decimals, Map.of("market.ready", true));
        texts.clear();
        decimals.clear();
        assertEquals(List.of("signal.edge", "signal.state"),
                List.copyOf(evidence.textFacts().keySet()));
        assertEquals(new BigDecimal("0.7400"), evidence.decimalFacts().get("signal.score"));
        assertEquals(evidence, new DecisionEvidence(
                Map.of("signal.edge", "BUY_TRIGGER", "signal.state", "GREEN"),
                Map.of("signal.score", new BigDecimal("0.7400")), Map.of("market.ready", true)));
        assertThrows(UnsupportedOperationException.class,
                () -> evidence.textFacts().put("x", "y"));
        assertThrows(IllegalArgumentException.class,
                () -> new DecisionEvidence(Map.of(" ", "x"), Map.of(), Map.of()));
    }

    @Test void resultRejectsEmptyConflictsAndDuplicates() {
        assertThrows(InvalidStrategyResultException.class, () -> new StrategyEvaluationResult(List.of()));
        assertEquals(1, new StrategyEvaluationResult(List.of(decision(DecisionType.BUY, null)))
                .decisions().size());
        invalid(decision(DecisionType.BUY, null), decision(DecisionType.BUY, null));
        invalid(decision(DecisionType.SELL, A), decision(DecisionType.HOLD, A));
        invalid(decision(DecisionType.SELL, A), decision(DecisionType.SELL, A));
        invalid(decision(DecisionType.SKIP, null), decision(DecisionType.BUY, null));
        invalid(decision(DecisionType.SKIP, null), decision(DecisionType.SELL, A));
        invalid(decision(DecisionType.NO_ACTION, null), decision(DecisionType.BUY, null));
        invalid(decision(DecisionType.NO_ACTION, null), decision(DecisionType.SELL, A));
        invalid(decision(DecisionType.NO_ACTION, null), decision(DecisionType.HOLD, A));
        invalid(decision(DecisionType.SKIP, null), decision(DecisionType.NO_ACTION, null));
    }

    @Test void independentTargetsAndInputOrderProduceSameResult() {
        var input = new ArrayList<>(List.of(decision(DecisionType.HOLD, B),
                decision(DecisionType.SELL, A), decision(DecisionType.BUY, null)));
        var first = new StrategyEvaluationResult(input);
        Collections.reverse(input);
        var second = new StrategyEvaluationResult(input);
        input.clear();
        assertEquals(first, second);
        assertEquals(List.of(DecisionType.BUY, DecisionType.SELL, DecisionType.HOLD),
                first.decisions().stream().map(StrategyDecision::decisionType).toList());
        assertThrows(UnsupportedOperationException.class,
                () -> first.decisions().add(decision(DecisionType.HOLD, A)));
        assertEquals(new StrategyEvaluationResult(List.of(decision(DecisionType.SKIP, null))),
                new StrategyEvaluationResult(List.of(decision(DecisionType.SKIP, null))));
        assertEquals(new StrategyEvaluationResult(List.of(decision(DecisionType.NO_ACTION, null))),
                new StrategyEvaluationResult(List.of(decision(DecisionType.NO_ACTION, null))));
    }
}
