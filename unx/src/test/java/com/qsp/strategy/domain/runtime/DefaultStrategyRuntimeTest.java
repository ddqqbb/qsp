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
        assertDecision(withPosition, DecisionType.NO_ACTION, ReasonCode.SELL_SIGNAL_EDGE);
        assertNull(only(runtime.evaluate(withPosition, version())).targetPositionId());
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
        assertEquals(List.of(ReasonCode.BUY_SIGNAL_EDGE), only(expected).reasonCodes());
        assertEquals(Map.of("signal.edge", "BUY_TRIGGER", "signal.state", "GREEN"),
                only(expected).evidence().textFacts());
        assertEquals(0, DefaultStrategyRuntime.class.getDeclaredFields().length);
        assertNull(only(expected).targetPositionId());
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
        return new StrategyVersion(VERSION, STRATEGY, new VersionNumber(1), StrategyVersionStatus.CANDIDATE,
                List.of(REQUIRED), SIGNAL_DEFINITION, new ExitDefinition.FixedProfit(new BigDecimal("0.01")),
                CONFIG, Optional.of(HASH), Optional.empty(), CREATOR, OPEN);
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
                BigDecimal.TEN, BigDecimal.ZERO, "OPEN", "FIXED_PROFIT");
    }
}
