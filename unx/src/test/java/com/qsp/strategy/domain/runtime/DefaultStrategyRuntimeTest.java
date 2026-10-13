package com.qsp.strategy.domain.runtime;

import com.qsp.market.api.*;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultStrategyRuntimeTest {
    private static final Instant OPEN = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant CLOSE = OPEN.plusSeconds(900);
    private static final UUID STRATEGY = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID CONFIG = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final CreatorIdentity CREATOR = new CreatorIdentity(CreatorType.SYSTEM, "fixture");
    private static final Sha256Hash HASH = new Sha256Hash("a".repeat(64));
    private static final IndicatorRequirement REQUIRED = new IndicatorRequirement("trend.fast",
            IndicatorDefinition.of(IndicatorType.EMA,
                    Map.of("period", new IndicatorParameterValue.IntegerValue(9)), "v1"), true);
    private static final SignalDefinition SIGNAL_DEFINITION = new SignalDefinition("v1", List.of(REQUIRED),
            List.of(new ComponentDefinition(new ComponentKey("trend"), "fixture.rule.v1",
                    BigDecimal.ONE, List.of(REQUIRED.alias()))),
            new BigDecimal("0.5"), new BigDecimal("-0.5"));
    private final StrategyRuntime runtime = new DefaultStrategyRuntime();

    @Test void buyEdgeProducesOneUntargetedCandidateInEveryMode() {
        for (var mode : ExecutionMode.values()) {
            var input = context(mode, MarketReadiness.READY, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                    IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER, List.of());
            var decision = only(runtime.evaluate(input, version()));
            assertEquals(DecisionType.BUY, decision.decisionType());
            assertNull(decision.targetPositionId());
            assertEquals(ReasonCode.BUY_SIGNAL_EDGE, decision.primaryReasonCode());
            assertEquals("BUY_TRIGGER", decision.evidence().textFacts().get("signal.edge"));
            assertEquals(List.of(), input.positionContexts());
        }
        assertEquals(DefaultStrategyRuntime.class, runtime.getClass());
    }

    @Test void noEdgeAndContinuousGreenDoNotRepeatBuy() {
        var input = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.NONE, List.of());
        var decision = only(runtime.evaluate(input, version()));
        assertEquals(DecisionType.NO_ACTION, decision.decisionType());
        assertEquals(ReasonCode.NO_SIGNAL_EDGE, decision.primaryReasonCode());
        assertEquals("GREEN", input.signalSnapshot().signalState().orElseThrow().name());
    }

    @Test void liveMarketReadinessSkipsAndOtherModesUseReadyFrozenFacts() {
        for (var readiness : List.of(MarketReadiness.NOT_READY, MarketReadiness.DEGRADED)) {
            var live = context(ExecutionMode.LIVE, readiness, IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                    IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER, List.of());
            assertDecision(live, DecisionType.SKIP, ReasonCode.MARKET_DATA_NOT_READY);
        }
        for (var mode : List.of(ExecutionMode.PAPER, ExecutionMode.BACKTEST,
                ExecutionMode.SHADOW, ExecutionMode.EXPERIMENT)) {
            assertDecision(context(mode, MarketReadiness.READY,
                    IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                    IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER,
                    List.of()), DecisionType.BUY, ReasonCode.BUY_SIGNAL_EDGE);
        }
    }

    @Test void requiredIndicatorMissingOrNotReadySkipsWithoutSynthesizedValue() {
        assertDecision(context(ExecutionMode.LIVE, MarketReadiness.READY, null,
                IndicatorSnapshotStatus.NOT_READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER,
                List.of()), DecisionType.SKIP, ReasonCode.INDICATOR_NOT_READY);
        assertDecision(context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.notReady(IndicatorFailure.INSUFFICIENT_HISTORY, "history"),
                IndicatorSnapshotStatus.NOT_READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER,
                List.of()), DecisionType.SKIP, ReasonCode.INDICATOR_NOT_READY);
    }

    @Test void failedIndicatorAndSignalThrowTypedFailureInsteadOfDecision() {
        var indicatorFailed = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.failed(IndicatorFailure.CALCULATION_FAILED, "failure"),
                IndicatorSnapshotStatus.FAILED, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER, List.of());
        var indicatorError = assertThrows(StrategyCalculationFailureException.class,
                () -> runtime.evaluate(indicatorFailed, version()));
        assertEquals(StrategyCalculationFailureException.Source.INDICATOR, indicatorError.source());
        assertEquals("STRATEGY_CALCULATION_FAILED", indicatorError.code());

        var signalFailed = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.FAILED, null, List.of());
        var signalError = assertThrows(StrategyCalculationFailureException.class,
                () -> runtime.evaluate(signalFailed, version()));
        assertEquals(StrategyCalculationFailureException.Source.SIGNAL, signalError.source());
        assertEquals(SignalFailure.EVALUATOR_FAILED.name(), signalError.failureCode());
    }

    @Test void notReadySignalSkipsAndIsNotNeutralOrNoAction() {
        var input = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.NOT_READY, null, List.of());
        assertDecision(input, DecisionType.SKIP, ReasonCode.INDICATOR_NOT_READY);
        assertTrue(input.signalSnapshot().signalState().isEmpty());
    }

    @Test void invalidVersionOrContextCannotReachBuy() {
        var input = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER, List.of());
        assertInvalid(InvalidStrategyContextException.Reason.MISSING_PART,
                () -> runtime.evaluate(null, version()));
        assertInvalid(InvalidStrategyContextException.Reason.MISSING_PART,
                () -> runtime.evaluate(input, null));
        var draft = new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1), StrategyVersionStatus.DRAFT,
                List.of(REQUIRED), SIGNAL_DEFINITION, new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                CONFIG, Optional.empty(), Optional.empty(), CREATOR, OPEN);
        assertInvalid(InvalidStrategyContextException.Reason.VERSION_NOT_FROZEN,
                () -> runtime.evaluate(input, draft));
        var wrongConfig = new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, List.of(REQUIRED), SIGNAL_DEFINITION,
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")), STRATEGY,
                Optional.of(HASH), Optional.empty(), CREATOR, OPEN);
        assertInvalid(InvalidStrategyContextException.Reason.CONFIG_SNAPSHOT_MISMATCH,
                () -> runtime.evaluate(input, wrongConfig));
        var missingEdge = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, null, List.of());
        assertInvalid(InvalidStrategyContextException.Reason.SIGNAL_EDGE_MISSING,
                () -> runtime.evaluate(missingEdge, version()));
        var contradictory = new SignalSnapshot(VERSION, "BTCUSDT", "15m", OPEN, "v1",
                SignalCalculationStatus.READY, input.signalSnapshot().signalState(),
                input.signalSnapshot().signalScore(), input.signalSnapshot().componentScores(),
                input.signalSnapshot().evidence(), Optional.of(SignalState.GREEN),
                Optional.of(SignalEdge.BUY_TRIGGER), Optional.empty(), Optional.empty());
        var wrongEdge = new StrategyContext(input.marketSnapshot(), input.indicatorSnapshot(), contradictory,
                input.positionContexts(), input.portfolioContext(), input.strategyConfigSnapshot(),
                input.optionalAISnapshot(), input.timeContext(), input.executionMode());
        assertInvalid(InvalidStrategyContextException.Reason.SIGNAL_EDGE_MISMATCH,
                () -> runtime.evaluate(wrongEdge, version()));
        var wrongVersion = new StrategyVersion(STRATEGY, STRATEGY, new VersionNumber(1),
                StrategyVersionStatus.CANDIDATE, List.of(REQUIRED), SIGNAL_DEFINITION,
                new ExitDefinition.FixedProfit(new BigDecimal("0.01")), CONFIG,
                Optional.of(HASH), Optional.empty(), CREATOR, OPEN);
        assertInvalid(InvalidStrategyContextException.Reason.STRATEGY_VERSION_MISMATCH,
                () -> runtime.evaluate(input, wrongVersion));
        var staleIndicator = new IndicatorSnapshot(VERSION, "BTCUSDT", "15m", OPEN.minusSeconds(900),
                IndicatorSnapshotStatus.READY, input.indicatorSnapshot().results());
        var stale = new StrategyContext(input.marketSnapshot(), staleIndicator, input.signalSnapshot(),
                input.positionContexts(), input.portfolioContext(), input.strategyConfigSnapshot(),
                input.optionalAISnapshot(), input.timeContext(), input.executionMode());
        assertInvalid(InvalidStrategyContextException.Reason.SNAPSHOT_AS_OF_MISMATCH,
                () -> runtime.evaluate(stale, version()));
    }

    @Test void sellEdgeNeverInventsTargetOrSellsAll() {
        var empty = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.SELL_CANDIDATE, List.of());
        assertDecision(empty, DecisionType.NO_ACTION, ReasonCode.POSITION_NOT_FOUND);
        var withPosition = context(ExecutionMode.LIVE, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.SELL_CANDIDATE,
                List.of(position()));
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(withPosition, version())).decisionType());
        assertEquals(position().positionId(), only(runtime.evaluate(withPosition, version())).targetPositionId());
    }

    @Test void sameInputRepeatedlyHasSameCompleteLogicalResultAndNoInputMutation() {
        var positions = new ArrayList<>(List.of(position()));
        var input = context(ExecutionMode.BACKTEST, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, SignalEdge.BUY_TRIGGER, positions);
        var expected = runtime.evaluate(input, version());
        for (int i = 0; i < 100; i++) assertEquals(expected, runtime.evaluate(input, version()));
        positions.clear();
        assertEquals(1, input.positionContexts().size());
        assertEquals(List.of(ReasonCode.BUY_SIGNAL_EDGE), expected.decisions().getFirst().reasonCodes());
        assertEquals(Map.of("signal.edge", "BUY_TRIGGER", "signal.state", "GREEN"),
                expected.decisions().getFirst().evidence().textFacts());
        assertNull(expected.decisions().getFirst().targetPositionId());
    }

    @Test void fixedProfitUsesOriginalCostAndExactFullProfitIncludingEquality() {
        var definition = new ExitDefinition.FixedProfit(new BigDecimal("0.023"));
        for (var profit : List.of("0.024", "0.023")) {
            var input = ready(SignalEdge.NONE, List.of(position(1, profit, "FIXED_PROFIT", "OPEN")));
            var decision = only(runtime.evaluate(input, version(definition)));
            assertEquals(DecisionType.SELL, decision.decisionType());
            assertEquals(ReasonCode.PROFIT_TARGET_REACHED, decision.primaryReasonCode());
            assertEquals(new BigDecimal("0.023"), decision.evidence().decimalFacts().get("exit.minProfitRate"));
        }
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(position(1, "0.022", "FIXED_PROFIT", "OPEN"))),
                version(definition))).decisionType());
    }

    @Test void exactAmountComparisonRejectsRoundedRateBoundaryTrap() {
        var position = position(1, "0.333333333333333333", "FIXED_PROFIT", "OPEN");
        var exact = new PositionContext(position.positionId(), position.strategyVersionId(),
                position.symbol(), position.remainingQuantity(), new BigDecimal("3"),
                position.averageEntryPrice(), position.entryFeeQuoteValue(), position.openedAt(),
                position.highestPrice(), position.highestProfitRate(),
                new BigDecimal("0.333333333333333333"), position.state(), position.exitMode(),
                ExitProfitInput.qualified(new BigDecimal("3"), BigDecimal.ONE, "b".repeat(64),
                        sourceIdentity()));
        assertEquals(DecisionType.SELL, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(exact)), version(
                        new ExitDefinition.FixedProfit(new BigDecimal("0.333333333333333333")))))
                .decisionType());
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(exact)), version(
                        new ExitDefinition.FixedProfit(new BigDecimal("0.333333333333333334")))))
                .decisionType());
        var below = new PositionContext(exact.positionId(), exact.strategyVersionId(), exact.symbol(),
                exact.remainingQuantity(), exact.acquisitionCost(), exact.averageEntryPrice(),
                exact.entryFeeQuoteValue(), exact.openedAt(), exact.highestPrice(),
                exact.highestProfitRate(), exact.currentNetProfitRate(), exact.state(), exact.exitMode(),
                ExitProfitInput.qualified(new BigDecimal("3"),
                        new BigDecimal("0.999999999999999998"), "c".repeat(64), sourceIdentity()));
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(below)), version(
                        new ExitDefinition.FixedProfit(new BigDecimal("0.333333333333333333")))))
                .decisionType());
    }

    @Test void approvedAmountVectorsIncludeEqualityBothSidesAndV2Zero() {
        var fixed = new ExitDefinition.FixedProfit(new BigDecimal("0.01"));
        assertEquals(DecisionType.SELL, amountDecision("1", "100", fixed));
        assertEquals(DecisionType.HOLD,
                amountDecision("0.9999999999999999995", "100", fixed));
        assertEquals(DecisionType.SELL,
                amountDecision("1.0000000000000000005", "100", fixed));
        var zero = new ExitDefinition.FixedProfit(BigDecimal.ZERO);
        assertEquals(DecisionType.SELL, amountDecision("0", "100", zero));
        assertEquals(DecisionType.HOLD, amountDecision("-0.0000000000000000001", "100", zero));
        assertThrows(IllegalArgumentException.class,
                () -> ExitProfitInput.qualified(BigDecimal.ZERO, BigDecimal.ONE,
                        "a".repeat(64), sourceIdentity()));
        assertThrows(IllegalArgumentException.class,
                () -> ExitProfitInput.qualified(new BigDecimal("-1"), BigDecimal.ONE,
                        "a".repeat(64), sourceIdentity()));
    }

    private DecisionType amountDecision(String profit, String cost, ExitDefinition.FixedProfit policy) {
        var original = position(1, "0.01", "FIXED_PROFIT", "OPEN");
        var input = new PositionContext(original.positionId(), original.strategyVersionId(),
                original.symbol(), original.remainingQuantity(), new BigDecimal(cost),
                original.averageEntryPrice(), original.entryFeeQuoteValue(), original.openedAt(),
                original.highestPrice(), original.highestProfitRate(), original.currentNetProfitRate(),
                original.state(), original.exitMode(), ExitProfitInput.qualified(
                        new BigDecimal(cost), new BigDecimal(profit), "a".repeat(64), sourceIdentity()));
        return only(runtime.evaluate(ready(SignalEdge.NONE, List.of(input)),
                new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1),
                        StrategyVersionStatus.CANDIDATE, List.of(REQUIRED), SIGNAL_DEFINITION, policy,
                        CONFIG, Optional.of(HASH), Optional.empty(), CREATOR, OPEN, "v2")))
                .decisionType();
    }

    @Test void signalAndProfitNeedsFreshSellEdgeAndEligibleProfit() {
        var definition = new ExitDefinition.SignalAndProfit(new BigDecimal("0.01"));
        var eligible = position(1, "0.02", "SIGNAL_AND_PROFIT", "OPEN");
        var low = position(1, "0.004", "SIGNAL_AND_PROFIT", "OPEN");
        assertEquals(DecisionType.SELL, only(runtime.evaluate(
                ready(SignalEdge.SELL_CANDIDATE, List.of(eligible)), version(definition))).decisionType());
        assertEquals(ReasonCode.PROFIT_NOT_ELIGIBLE, only(runtime.evaluate(
                ready(SignalEdge.SELL_CANDIDATE, List.of(low)), version(definition))).primaryReasonCode());
        var noEdge = only(runtime.evaluate(ready(SignalEdge.NONE, List.of(eligible)), version(definition)));
        assertEquals(DecisionType.HOLD, noEdge.decisionType());
        assertEquals(ReasonCode.NO_SIGNAL_EDGE, noEdge.primaryReasonCode());
    }

    @Test void multiplePositionsAreIndependentStableAndCanCoexistWithOneBuy() {
        var definition = new ExitDefinition.FixedProfit(new BigDecimal("0.01"));
        var a = position(1, "0.02", "FIXED_PROFIT", "OPEN");
        var b = position(2, "0.005", "FIXED_PROFIT", "OPEN");
        var c = position(3, "-0.03", "FIXED_PROFIT", "DEEP_HOLD");
        var forward = ready(SignalEdge.NONE, List.of(c, a, b));
        var reverse = ready(SignalEdge.NONE, List.of(b, a, c));
        var expected = runtime.evaluate(forward, version(definition));
        assertEquals(expected, runtime.evaluate(reverse, version(definition)));
        assertEquals(List.of(DecisionType.SELL, DecisionType.HOLD, DecisionType.HOLD),
                expected.decisions().stream().map(StrategyDecision::decisionType).toList());
        assertEquals(List.of(a.positionId(), b.positionId(), c.positionId()),
                expected.decisions().stream().map(StrategyDecision::targetPositionId).toList());
        assertEquals(ReasonCode.PROFIT_NOT_ELIGIBLE, expected.decisions().get(2).primaryReasonCode());
        for (int i = 0; i < 100; i++) assertEquals(expected, runtime.evaluate(forward, version(definition)));
        assertEquals(new BigDecimal("-0.03"), c.currentNetProfitRate());
        var withBuy = runtime.evaluate(ready(SignalEdge.BUY_TRIGGER, List.of(c, a, b)), version(definition));
        assertEquals(4, withBuy.decisions().size());
        assertEquals(DecisionType.BUY, withBuy.decisions().getFirst().decisionType());
        assertNull(withBuy.decisions().getFirst().targetPositionId());
    }

    @Test void versionOriginAndExitModeMustMatchFrozenVersion() {
        var old = version(new ExitDefinition.SignalAndProfit(new BigDecimal("0.01")));
        var p = position(1, "0.007", "SIGNAL_AND_PROFIT", "OPEN");
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.SELL_CANDIDATE, List.of(p)), old)).decisionType());
        var newVersionId = UUID.fromString("00000000-0000-0000-0000-000000000099");
        var wrongOrigin = new PositionContext(p.positionId(), newVersionId, p.symbol(),
                p.remainingQuantity(), p.acquisitionCost(), p.averageEntryPrice(), p.entryFeeQuoteValue(),
                p.openedAt(), p.highestPrice(), p.highestProfitRate(), p.currentNetProfitRate(),
                p.state(), p.exitMode());
        assertInvalid(InvalidStrategyContextException.Reason.STRATEGY_VERSION_MISMATCH,
                () -> runtime.evaluate(ready(SignalEdge.SELL_CANDIDATE, List.of(wrongOrigin)), old));
        assertInvalid(InvalidStrategyContextException.Reason.POSITION_EXIT_MODE_MISMATCH,
                () -> runtime.evaluate(ready(SignalEdge.SELL_CANDIDATE,
                        List.of(position(1, "0.02", "FIXED_PROFIT", "OPEN"))), old));
        assertInvalid(InvalidStrategyContextException.Reason.DUPLICATE_POSITION,
                () -> runtime.evaluate(ready(SignalEdge.NONE, List.of(p, p)), old));
    }

    @Test void trailingObservesPeakWithoutMutatingOrClaimingMissingMinimumExitRule() {
        var definition = new ExitDefinition.TrailingProfit(new BigDecimal("0.01"), new BigDecimal("0.005"));
        var sample = position(1, "0.005", "TRAILING_PROFIT", "OPEN");
        var inactive = new PositionContext(sample.positionId(), sample.strategyVersionId(), sample.symbol(),
                sample.remainingQuantity(), sample.acquisitionCost(), sample.averageEntryPrice(),
                sample.entryFeeQuoteValue(), sample.openedAt(), sample.highestPrice(),
                new BigDecimal("0.005"), sample.currentNetProfitRate(), sample.state(), sample.exitMode(),
                sample.exitProfit());
        var active = position(1, "0.015", "TRAILING_PROFIT", "OPEN");
        assertEquals(ReasonCode.TRAILING_NOT_ACTIVATED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(inactive)), version(definition))).primaryReasonCode());
        assertEquals(ReasonCode.TRAILING_NOT_ACTIVATED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(active)), version(definition))).primaryReasonCode());
        var triggered = only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(position(1, "0.01", "TRAILING_PROFIT", "OPEN"))),
                version(definition)));
        assertEquals(DecisionType.HOLD, triggered.decisionType());
        assertEquals(ReasonCode.TRAILING_NOT_ACTIVATED, triggered.primaryReasonCode());
        assertEquals(0, active.highestProfitRate().compareTo(new BigDecimal("0.015")));
    }

    @Test void v2TrailingUsesExactEffectiveFractionsAndIndependentSignalRequirement() {
        var definition = new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO,
                new BigDecimal("0.0000000000000000001"), BigDecimal.ZERO, false);
        var atEquality = trailing("0.9999999999999999997", "3", "1", "3");
        var below = trailing("0.99999999999999999985", "3", "1", "3");
        assertEquals(DecisionType.SELL, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(atEquality)), versionV2(definition))).decisionType());
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(below)), versionV2(definition))).decisionType());
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(trailing("1", "3", "1", "3"))),
                versionV2(definition))).decisionType(), "new exact peak has zero drawdown");

        var signalRequired = new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO,
                new BigDecimal("0.0000000000000000001"), BigDecimal.ZERO, true);
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(atEquality)), versionV2(signalRequired))).decisionType());
        assertEquals(DecisionType.SELL, only(runtime.evaluate(
                ready(SignalEdge.SELL_CANDIDATE, List.of(atEquality)), versionV2(signalRequired))).decisionType());
    }

    @Test void v2TrailingHonorsActivationMinimumAndStateAtExactBoundaries() {
        var definition = new ExitDefinition.TrailingProfitV2(new BigDecimal("0.5"),
                new BigDecimal("0.25"), new BigDecimal("0.25"), false);
        assertEquals(ReasonCode.TRAILING_DRAWDOWN_NOT_REACHED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(trailing("2", "4", "2", "4"))),
                versionV2(definition))).primaryReasonCode(),
                "current activation equality establishes a peak with zero drawdown");
        var equality = trailing("1", "4", "2", "4");
        assertEquals(ReasonCode.TRAILING_STOP_TRIGGERED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(equality)), versionV2(definition))).primaryReasonCode());
        assertEquals(ReasonCode.TRAILING_NOT_ACTIVATED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(trailing("1", "4", "1.9999999999999999999", "4"))),
                versionV2(definition))).primaryReasonCode());
        assertEquals(ReasonCode.TRAILING_MINIMUM_NOT_REACHED, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(trailing("0.9999999999999999999", "4", "2", "4"))),
                versionV2(definition))).primaryReasonCode());
        var differentDenominators = new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO,
                new BigDecimal("0.08"), BigDecimal.ZERO, false);
        assertEquals(DecisionType.SELL, only(runtime.evaluate(ready(SignalEdge.NONE,
                List.of(trailing("1", "4", "1", "3"))),
                versionV2(differentDenominators))).decisionType());
        var deepHold = new PositionContext(equality.positionId(), equality.strategyVersionId(),
                equality.symbol(), equality.remainingQuantity(), equality.acquisitionCost(),
                equality.averageEntryPrice(), equality.entryFeeQuoteValue(), equality.openedAt(),
                equality.highestPrice(), equality.highestProfitRate(), null, "DEEP_HOLD",
                equality.exitMode(), equality.exitProfit(), equality.trailingPeak());
        assertEquals(DecisionType.SELL, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(deepHold)), versionV2(definition))).decisionType());
        var pending = new PositionContext(equality.positionId(), equality.strategyVersionId(),
                equality.symbol(), equality.remainingQuantity(), equality.acquisitionCost(),
                equality.averageEntryPrice(), equality.entryFeeQuoteValue(), equality.openedAt(),
                equality.highestPrice(), equality.highestProfitRate(), null, "PENDING_EXIT",
                equality.exitMode(), equality.exitProfit(), equality.trailingPeak());
        assertEquals(DecisionType.HOLD, only(runtime.evaluate(
                ready(SignalEdge.NONE, List.of(pending)), versionV2(definition))).decisionType());
    }

    @Test void v2TrailingRejectsEveryUnqualifiedPeakWithoutSell() {
        var definition = new ExitDefinition.TrailingProfitV2(BigDecimal.ZERO,
                new BigDecimal("0.1"), BigDecimal.ZERO, false);
        var qualifiedProfit = trailing("1", "4", "2", "4");
        var expected = Map.of(
                TrailingPeakInput.Status.LEGACY_UNQUALIFIED, ReasonCode.PEAK_LEGACY_UNQUALIFIED,
                TrailingPeakInput.Status.OUT_OF_ORDER, ReasonCode.PEAK_OUT_OF_ORDER,
                TrailingPeakInput.Status.REPLAY, ReasonCode.PEAK_OBSERVATION_REPLAY,
                TrailingPeakInput.Status.CONFLICT, ReasonCode.PEAK_PROOF_CONFLICT,
                TrailingPeakInput.Status.NOT_READY, ReasonCode.PEAK_NOT_READY);
        expected.forEach((status, reason) -> {
            var position = new PositionContext(qualifiedProfit.positionId(),
                    qualifiedProfit.strategyVersionId(), qualifiedProfit.symbol(),
                    qualifiedProfit.remainingQuantity(), qualifiedProfit.acquisitionCost(),
                    qualifiedProfit.averageEntryPrice(), qualifiedProfit.entryFeeQuoteValue(),
                    qualifiedProfit.openedAt(), qualifiedProfit.highestPrice(),
                    qualifiedProfit.highestProfitRate(), null, "OPEN", qualifiedProfit.exitMode(),
                    qualifiedProfit.exitProfit(), TrailingPeakInput.unavailable(status));
            var decision = only(runtime.evaluate(ready(SignalEdge.SELL_CANDIDATE,
                    List.of(position)), versionV2(definition)));
            assertEquals(DecisionType.HOLD, decision.decisionType());
            assertEquals(reason, decision.primaryReasonCode());
        });
    }

    private static PositionContext trailing(String profit, String cost, String peakProfit,
            String peakCost) {
        var sample = position(1, "0.01", "TRAILING_PROFIT", "OPEN");
        return new PositionContext(sample.positionId(), sample.strategyVersionId(), sample.symbol(),
                sample.remainingQuantity(), new BigDecimal(cost), sample.averageEntryPrice(),
                sample.entryFeeQuoteValue(), sample.openedAt(), sample.highestPrice(),
                sample.highestProfitRate(), null, sample.state(), sample.exitMode(),
                ExitProfitInput.qualified(new BigDecimal(cost), new BigDecimal(profit),
                        "a".repeat(64), sourceIdentity()),
                TrailingPeakInput.fresh(new BigDecimal(peakProfit), new BigDecimal(peakCost),
                        "a".repeat(64)));
    }

    private void assertDecision(StrategyContext input, DecisionType type, ReasonCode reason) {
        var result = runtime.evaluate(input, version());
        assertEquals(1, result.decisions().size());
        var decision = only(result);
        assertEquals(type, decision.decisionType());
        assertEquals(reason, decision.primaryReasonCode());
        assertNull(decision.targetPositionId());
    }

    private static StrategyDecision only(StrategyEvaluationResult result) { return result.decisions().getFirst(); }

    private static void assertInvalid(InvalidStrategyContextException.Reason reason,
            org.junit.jupiter.api.function.Executable action) {
        assertEquals(reason, assertThrows(InvalidStrategyContextException.class, action).reason());
    }

    private static StrategyVersion version() {
        return version(new ExitDefinition.FixedProfit(new BigDecimal("0.01")));
    }

    private static StrategyVersion version(ExitDefinition definition) {
        return new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1), StrategyVersionStatus.CANDIDATE,
                List.of(REQUIRED), SIGNAL_DEFINITION, definition,
                CONFIG, Optional.of(HASH), Optional.empty(), CREATOR, OPEN);
    }

    private static StrategyVersion versionV2(ExitDefinition definition) {
        return new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1), StrategyVersionStatus.CANDIDATE,
                List.of(REQUIRED), SIGNAL_DEFINITION, definition,
                CONFIG, Optional.of(HASH), Optional.empty(), CREATOR, OPEN, "v2");
    }

    private static StrategyContext ready(SignalEdge edge, List<PositionContext> positions) {
        return context(ExecutionMode.BACKTEST, MarketReadiness.READY,
                IndicatorResult.ready(IndicatorValue.scalar(BigDecimal.ONE)),
                IndicatorSnapshotStatus.READY, SignalCalculationStatus.READY, edge, positions);
    }

    private static PositionContext position(int id, String profit, String mode, String state) {
        var rate = new BigDecimal(profit);
        return new PositionContext(new UUID(0, id), VERSION, "BTCUSDT", BigDecimal.ONE,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, OPEN,
                BigDecimal.TEN, new BigDecimal("0.015"), rate, state, mode,
                ExitProfitInput.qualified(BigDecimal.TEN, BigDecimal.TEN.multiply(rate),
                        "a".repeat(64), sourceIdentity()));
    }

    private static ExitSourceIdentity sourceIdentity() {
        return new ExitSourceIdentity(new UUID(0, 100), new UUID(0, 101), 1, 2,
                "BACKTEST", "run:runtime-test", "BTCUSDT", "15m", CLOSE, CLOSE,
                new UUID(0, 102), new UUID(0, 103), new UUID(0, 104), new UUID(0, 105));
    }

    private static StrategyContext context(ExecutionMode mode, MarketReadiness readiness,
            IndicatorResult indicator, IndicatorSnapshotStatus indicatorStatus,
            SignalCalculationStatus signalStatus, SignalEdge edge, List<PositionContext> positions) {
        var one = BigDecimal.ONE;
        var market = new MarketSnapshot(new MarketKlineView("BTCUSDT", "15m", OPEN, CLOSE,
                one, one, one, one, one, one, 1, one, one, MarketKlineState.CLOSED, CLOSE), readiness);
        var indicators = new IndicatorSnapshot(VERSION, "BTCUSDT", "15m", OPEN, indicatorStatus,
                indicator == null ? Map.of() : Map.of(REQUIRED.definition().key(), indicator));
        var score = new SignalScore(edge == SignalEdge.SELL_CANDIDATE
                ? new BigDecimal("-0.7") : new BigDecimal("0.7"));
        var component = ComponentScore.ready(new ComponentKey("trend"), "fixture.rule.v1", score,
                BigDecimal.ONE, List.of());
        var ready = signalStatus == SignalCalculationStatus.READY;
        var components = ready ? List.of(component) : List.<ComponentScore>of();
        var evidence = new SignalEvidence(ready ? Optional.of(score) : Optional.empty(),
                new BigDecimal("0.5"), new BigDecimal("-0.5"), components, List.of(),
                ready ? Optional.empty() : Optional.of(signalStatus == SignalCalculationStatus.FAILED
                        ? SignalFailure.EVALUATOR_FAILED : SignalFailure.REQUIRED_INDICATOR_NOT_READY));
        var signal = new SignalSnapshot(VERSION, "BTCUSDT", "15m", OPEN, "v1", signalStatus,
                ready ? Optional.of(edge == SignalEdge.SELL_CANDIDATE
                        ? SignalState.RED : SignalState.GREEN) : Optional.empty(),
                ready ? Optional.of(score) : Optional.empty(), components, evidence,
                ready && edge != null ? Optional.of(edge == SignalEdge.BUY_TRIGGER
                        ? SignalState.RED : SignalState.GREEN) : Optional.empty(),
                Optional.ofNullable(edge), Optional.empty(), Optional.empty());
        var config = new StrategyConfigSnapshot(CONFIG, VERSION, "v1", new StrategyConfig(),
                Optional.of(HASH), OPEN, CREATOR);
        var portfolio = new PortfolioContext(BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.ZERO, positions.size());
        return new StrategyContext(market, indicators, signal, positions, portfolio, config,
                Optional.empty(), new TimeContext(CLOSE, CLOSE), mode);
    }

    private static PositionContext position() {
        return new PositionContext(STRATEGY, VERSION, "BTCUSDT", BigDecimal.ONE,
                BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, OPEN,
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, "OPEN", "FIXED_PROFIT");
    }
}
