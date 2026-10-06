package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.indicator.IndicatorEngine;
import com.qsp.strategy.domain.signal.SignalContext;
import com.qsp.strategy.domain.signal.SignalCalculationStatus;
import com.qsp.strategy.domain.signal.SignalEngine;
import com.qsp.strategy.domain.version.StrategyVersion;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Reconciles a durable LIVE baseline against bounded authoritative CLOSED history. */
public class StrategySignalStateReconstructor {
    public enum Outcome { ACCEPTED, HISTORY_GAP, DURABLE_CONFLICT, OLDER_INPUT }

    private final MarketQueryService market;
    private final IndicatorContextBuilder history;
    private final IndicatorEngine indicators;
    private final SignalEngine signalEngine;
    private final SignalEvaluationUseCase signals;
    private final SignalStateStore states;
    private final SignalSnapshotRepository snapshots;
    private final QspClock clock;
    private final TransactionTemplate transaction;

    public StrategySignalStateReconstructor(MarketQueryService market, IndicatorContextBuilder history,
            IndicatorEngine indicators, SignalEngine signalEngine, SignalEvaluationUseCase signals,
            SignalStateStore states, SignalSnapshotRepository snapshots, QspClock clock,
            PlatformTransactionManager transactionManager) {
        this.market = Objects.requireNonNull(market);
        this.history = Objects.requireNonNull(history);
        this.indicators = Objects.requireNonNull(indicators);
        this.signalEngine = Objects.requireNonNull(signalEngine);
        this.signals = Objects.requireNonNull(signals);
        this.states = Objects.requireNonNull(states);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.clock = Objects.requireNonNull(clock);
        this.transaction = new TransactionTemplate(Objects.requireNonNull(transactionManager));
    }

    /** The target candle is reserved for the normal fresh path; reconstruction ends before it. */
    public Outcome reconstructBefore(StrategyVersion version, SignalStateScope scope, Instant targetOpenTime) {
        return transaction.execute(status -> {
            Outcome outcome = reconstructInTransaction(version, scope, targetOpenTime);
            if (outcome != Outcome.ACCEPTED) status.setRollbackOnly();
            return outcome;
        });
    }

    private Outcome reconstructInTransaction(StrategyVersion version, SignalStateScope scope,
            Instant targetOpenTime) {
        Objects.requireNonNull(version);
        Objects.requireNonNull(scope);
        Objects.requireNonNull(targetOpenTime);
        if (scope.executionMode() != ExecutionMode.LIVE
                || !scope.strategyVersionId().equals(version.strategyVersionId()))
            throw new IllegalArgumentException("Reconstruction requires the exact LIVE StrategyVersion scope");
        Duration step = market.intervalDuration(scope.interval());
        int count = Math.addExact(Math.max(1, history.requiredClosedBars(version.indicatorRequirements())), 1);
        var current = states.lock(scope, clock.now());
        if (current.isPresent() && !current.orElseThrow().lastAsOf().isBefore(targetOpenTime))
            return Outcome.OLDER_INPUT;
        Instant from = current.map(SignalStateStore.Current::lastAsOf)
                .orElseGet(() -> targetOpenTime.minus(step.multipliedBy(count)));
        Instant previous = null;
        boolean checkedDurable = current.isEmpty();
        var cursors = new HashSet<String>();
        String cursor = null;
        do {
            // Each Market request and each indicator calculation remains bounded. A long gap is
            // traversed in pages, in one rollback-capable transaction, without loading it at once.
            int limit = current.isPresent() ? ClosedKlineQuery.MAX_LIMIT
                    : Math.min(count, ClosedKlineQuery.MAX_LIMIT);
            var page = market.closedKlines(new ClosedKlineQuery(scope.symbol(), scope.interval(),
                    from, targetOpenTime, limit, cursor));
            if (page == null || page.items().size() > limit
                    || page.items().isEmpty() && page.nextCursor() != null)
                return Outcome.HISTORY_GAP;
            for (var candle : page.items()) {
                if (candle.state() != MarketKlineState.CLOSED || !scope.symbol().equals(candle.symbol())
                        || !scope.interval().equals(candle.interval()) || candle.openTime().isBefore(from)
                        || !candle.openTime().isBefore(targetOpenTime)
                        || previous != null && !previous.plus(step).equals(candle.openTime()))
                    return Outcome.HISTORY_GAP;
                if (!checkedDurable) {
                    var durable = current.orElseThrow();
                    if (!durable.lastAsOf().equals(candle.openTime())) return Outcome.HISTORY_GAP;
                    var stored = snapshots.find(new SignalEvaluationKey(scope, durable.lastAsOf()));
                    if (stored.isEmpty() || stored.orElseThrow().snapshot().signalState().isEmpty()
                            || stored.orElseThrow().snapshot().signalState().orElseThrow() != durable.state()
                            || !SignalEvaluationUseCase.sameCalculation(
                                    signalEngine.evaluate(input(version, scope, candle,
                                            stored.orElseThrow().recovery() ? MarketReadiness.NOT_READY
                                                    : MarketReadiness.READY).context(),
                                            version.signalDefinition()), stored.orElseThrow().snapshot()))
                        return Outcome.DURABLE_CONFLICT;
                    checkedDurable = true;
                } else {
                    var result = signals.evaluate(input(version, scope, candle, MarketReadiness.NOT_READY),
                            SignalEvaluationUseCase.Mode.RECOVERY);
                    if (result.outcome() == SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION)
                        return Outcome.OLDER_INPUT;
                    if (result.outcome() == SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF
                            && result.snapshot().status() == SignalCalculationStatus.READY
                            && states.load(scope).map(state -> state.lastAsOf().isBefore(candle.openTime()))
                                    .orElse(true))
                        return Outcome.DURABLE_CONFLICT;
                }
                previous = candle.openTime();
            }
            cursor = page.nextCursor();
            if (cursor != null && !cursors.add(cursor)) return Outcome.HISTORY_GAP;
        } while (cursor != null);
        if (!checkedDurable || previous != null && !previous.plus(step).equals(targetOpenTime))
            return Outcome.HISTORY_GAP;
        return Outcome.ACCEPTED;
    }

    private SignalEvaluationUseCase.Input input(StrategyVersion version, SignalStateScope scope,
            MarketKlineView candle, MarketReadiness readiness) {
        var indicatorContext = history.build(version.strategyVersionId(), scope.symbol(), scope.interval(),
                candle.openTime(), version.indicatorRequirements());
        var indicator = indicators.calculate(indicatorContext, version.indicatorRequirements());
        var context = new SignalContext(version.strategyVersionId(), scope.symbol(), scope.interval(),
                candle.openTime(), new MarketSnapshot(candle, readiness), indicator);
        return new SignalEvaluationUseCase.Input(context, version.signalDefinition(), scope);
    }

}
