package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.domain.context.*;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.runtime.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** B01 fresh LIVE orchestration. Market reads precede the short Strategy write transaction. */
public final class StrategyEvaluationOrchestrator {
    public enum Kind { INVALID_PROVENANCE, NO_ELIGIBLE_STRATEGY, ARCHIVED, NO_CHAMPION,
        PORTFOLIO_UNAVAILABLE, RECOVERY_BLOCKED, CREATED, REUSED, IN_PROGRESS, FAILED }
    public record Outcome(UUID strategyId, Kind kind, Optional<StrategyEvaluationProcessOutcome> evaluation) { }

    private final MarketQueryService market;
    private final MarketStatusQueryService marketStatus;
    private final StrategyVersionRepository versions;
    private final StrategyVersionUseCase versionUseCase;
    private final IndicatorContextBuilder history;
    private final IndicatorEngine indicators;
    private final SignalEvaluationUseCase signals;
    private final StrategySignalStateReconstructor reconstructor;
    private final StrategyRuntime runtime;
    private final StrategyPortfolioContextProvider portfolios;
    private final SaveStrategyEvaluationUseCase evaluations;
    private final QspClock clock;
    private final StrategyEvaluationResultValidator validator = new StrategyEvaluationResultValidator();

    public StrategyEvaluationOrchestrator(MarketQueryService market, MarketStatusQueryService marketStatus,
            StrategyVersionRepository versions, StrategyVersionUseCase versionUseCase,
            IndicatorContextBuilder history, IndicatorEngine indicators, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor,
            StrategyRuntime runtime, StrategyPortfolioContextProvider portfolios,
            SaveStrategyEvaluationUseCase evaluations, QspClock clock) {
        this.market = Objects.requireNonNull(market);
        this.marketStatus = Objects.requireNonNull(marketStatus);
        this.versions = Objects.requireNonNull(versions);
        this.versionUseCase = Objects.requireNonNull(versionUseCase);
        this.history = Objects.requireNonNull(history);
        this.indicators = Objects.requireNonNull(indicators);
        this.signals = Objects.requireNonNull(signals);
        this.reconstructor = Objects.requireNonNull(reconstructor);
        this.runtime = Objects.requireNonNull(runtime);
        this.portfolios = Objects.requireNonNull(portfolios);
        this.evaluations = Objects.requireNonNull(evaluations);
        this.clock = Objects.requireNonNull(clock);
    }

    public List<Outcome> onClosed(KlineClosedEvent event) {
        Objects.requireNonNull(event);
        var kline = exactClosed(event);
        if (kline.isEmpty()) return List.of(new Outcome(null, Kind.INVALID_PROVENANCE, Optional.empty()));
        var strategies = versions.listStrategies();
        if (strategies.isEmpty())
            return List.of(new Outcome(null, Kind.NO_ELIGIBLE_STRATEGY, Optional.empty()));
        var outcomes = new ArrayList<Outcome>();
        for (var strategy : strategies) outcomes.add(evaluate(strategy, event, kline.orElseThrow()));
        return List.copyOf(outcomes);
    }

    private Optional<MarketKlineView> exactClosed(KlineClosedEvent event) {
        var duration = market.intervalDuration(event.interval());
        var page = market.closedKlines(new ClosedKlineQuery(event.symbol(), event.interval(),
                event.openTime(), event.openTime().plus(duration), 1, null));
        if (page.items().size() != 1 || page.nextCursor() != null) return Optional.empty();
        var fact = page.items().getFirst();
        return fact.state() == MarketKlineState.CLOSED && fact.symbol().equals(event.symbol())
                && fact.interval().equals(event.interval()) && fact.openTime().equals(event.openTime())
                && fact.closeTime().equals(event.closeTime()) ? Optional.of(fact) : Optional.empty();
    }

    private Outcome evaluate(Strategy strategy, KlineClosedEvent event, MarketKlineView fact) {
        if (strategy.status() == StrategyStatus.ARCHIVED)
            return new Outcome(strategy.strategyId(), Kind.ARCHIVED, Optional.empty());
        var championId = strategy.currentChampionVersionId();
        if (championId.isEmpty())
            return new Outcome(strategy.strategyId(), Kind.NO_CHAMPION, Optional.empty());
        var frozen = versionUseCase.resolveFrozen(championId.orElseThrow());
        var version = frozen.version();
        var config = frozen.snapshot();
        if (!version.strategyId().equals(strategy.strategyId()) || version.status() != StrategyVersionStatus.CHAMPION
                || version.definitionHash().isEmpty() || config.configHash().isEmpty())
            throw new IllegalStateException("Current Champion/frozen provenance mismatch");
        if (!StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(version, config.config()))
                .equals(version.definitionHash().orElseThrow()))
            throw new IllegalStateException("Frozen StrategyVersion definition hash mismatch");
        var key = StrategyEvaluationKey.of(version.strategyVersionId(), event.symbol(), event.interval(),
                event.openTime(), ExecutionMode.LIVE, null);
        if (strategy.status() == StrategyStatus.DISABLED)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.STRATEGY_DISABLED));
        var readiness = currentReadiness(event);
        if (readiness != MarketReadiness.READY)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.MARKET_DATA_NOT_READY));

        var scope = SignalStateScope.of(version.strategyVersionId(), event.symbol(), event.interval(),
                ExecutionMode.LIVE, null);
        var reconstruction = reconstructor.reconstructBefore(version, scope, event.openTime());
        if (reconstruction == StrategySignalStateReconstructor.Outcome.HISTORY_GAP
                || reconstruction == StrategySignalStateReconstructor.Outcome.DURABLE_CONFLICT)
            return new Outcome(strategy.strategyId(), Kind.RECOVERY_BLOCKED, Optional.empty());

        // Immutable CLOSED history is bounded to the exact target candle by calculator requirements.
        var indicatorContext = history.build(version.strategyVersionId(), event.symbol(), event.interval(),
                event.openTime(), version.indicatorRequirements());
        var indicator = indicators.calculate(indicatorContext, version.indicatorRequirements());
        // A status change during history loading may not become a normal LIVE action.
        readiness = currentReadiness(event);
        if (readiness != MarketReadiness.READY)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.MARKET_DATA_NOT_READY));
        if (indicator.status() == IndicatorSnapshotStatus.FAILED)
            return saved(strategy, key, config, event, Optional.empty(), () -> {
                throw new StrategyCalculationFailureException(
                        StrategyCalculationFailureException.Source.INDICATOR, "SNAPSHOT_FAILED");
            });

        var marketSnapshot = new MarketSnapshot(fact, readiness);
        var signalContext = new SignalContext(version.strategyVersionId(), event.symbol(), event.interval(),
                event.openTime(), marketSnapshot, indicator);
        var signalKey = new SignalEvaluationKey(scope, event.openTime());
        var portfolio = portfolios.load(version.strategyVersionId(), event.symbol(), fact.closeTime(),
                key.executionMode(), key.runScope());
        if (portfolio.isEmpty() && indicator.status() != IndicatorSnapshotStatus.NOT_READY)
            return new Outcome(strategy.strategyId(), Kind.PORTFOLIO_UNAVAILABLE, Optional.empty());
        // A future M4 provider may perform I/O; recheck immediately before the LIVE write phase.
        if (currentReadiness(event) != MarketReadiness.READY)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.MARKET_DATA_NOT_READY));
        var available = portfolio;
        return saved(strategy, key, config, event, Optional.of(signalKey), () -> signals.evaluateThenCommit(
                new SignalEvaluationUseCase.Input(signalContext, version.signalDefinition(), scope),
                SignalEvaluationUseCase.Mode.FRESH, signal -> {
                    if (signal.outcome() == SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION
                            || signal.outcome() == SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF)
                        throw new StaleSignalEvaluationException();
                    if (signal.snapshot().status() == SignalCalculationStatus.FAILED)
                        throw new StrategyCalculationFailureException(
                                StrategyCalculationFailureException.Source.SIGNAL,
                                signal.snapshot().evidence().failure().orElseThrow().name());
                    if (signal.snapshot().status() == SignalCalculationStatus.NOT_READY)
                        return skip(ReasonCode.INDICATOR_NOT_READY);
                    var financial = available.orElseThrow();
                    var context = new StrategyContext(marketSnapshot, indicator, signal.snapshot(),
                            financial.positions(), financial.portfolio(), config, Optional.empty(),
                            new TimeContext(fact.closeTime(), clock.now()), ExecutionMode.LIVE);
                    var result = runtime.evaluate(context, version);
                    validator.validate(result.decisions());
                    return result;
                }));
    }

    private MarketReadiness currentReadiness(KlineClosedEvent event) {
        return marketStatus.status(event.symbol(), event.interval())
                .map(MarketStatusView::readiness).orElse(MarketReadiness.NOT_READY);
    }

    private Outcome saved(Strategy strategy, StrategyEvaluationKey key, StrategyConfigSnapshot config,
            KlineClosedEvent event, Optional<SignalEvaluationKey> signalKey,
            java.util.function.Supplier<StrategyEvaluationResult> producer) {
        var result = evaluations.process(key, config.configSnapshotId(), signalKey, producer,
                event.correlationId());
        Kind kind = switch (result.kind()) {
            case CREATED -> Kind.CREATED;
            case REUSED -> Kind.REUSED;
            case IN_PROGRESS -> Kind.IN_PROGRESS;
            case FAILED -> Kind.FAILED;
        };
        return new Outcome(strategy.strategyId(), kind, Optional.of(result));
    }

    private static StrategyEvaluationResult skip(ReasonCode reason) {
        return new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.SKIP, null,
                reason, List.of(), DecisionEvidence.empty())));
    }
}
