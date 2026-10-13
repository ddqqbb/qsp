package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.*;
import com.qsp.strategy.api.StrategyExitDefinitions;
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

/** B01 fresh scoped orchestration. Market reads precede the short Strategy write transaction. */
public final class StrategyEvaluationOrchestrator {
    public enum Kind { INVALID_PROVENANCE, NO_ELIGIBLE_STRATEGY, ARCHIVED, NO_CHAMPION,
        PORTFOLIO_UNAVAILABLE, RECOVERY_BLOCKED, CREATED, REUSED, CONFLICT, IN_PROGRESS, FAILED }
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
    private final StrategyExitDefinitions exitDefinitions;
    private final StrategyPortfolioContextProvider portfolios;
    private final SaveStrategyEvaluationUseCase evaluations;
    private final QspClock clock;
    private final ExecutionMode executionMode;
    private final String runId;
    private final StrategyEvaluationResultValidator validator = new StrategyEvaluationResultValidator();

    public StrategyEvaluationOrchestrator(MarketQueryService market, MarketStatusQueryService marketStatus,
            StrategyVersionRepository versions, StrategyVersionUseCase versionUseCase,
            IndicatorContextBuilder history, IndicatorEngine indicators, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor,
            StrategyRuntime runtime, StrategyPortfolioContextProvider portfolios,
            SaveStrategyEvaluationUseCase evaluations, QspClock clock) {
        this(market, marketStatus, versions, versionUseCase, history, indicators, signals,
                reconstructor, runtime, portfolios, evaluations, clock, ExecutionMode.LIVE, null, null);
    }

    public StrategyEvaluationOrchestrator(MarketQueryService market, MarketStatusQueryService marketStatus,
            StrategyVersionRepository versions, StrategyVersionUseCase versionUseCase,
            IndicatorContextBuilder history, IndicatorEngine indicators, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor,
            StrategyRuntime runtime, StrategyPortfolioContextProvider portfolios,
            SaveStrategyEvaluationUseCase evaluations, QspClock clock,
            ExecutionMode executionMode, String runId) {
        this(market, marketStatus, versions, versionUseCase, history, indicators, signals,
                reconstructor, runtime, portfolios, evaluations, clock, executionMode, runId, null);
    }

    public StrategyEvaluationOrchestrator(MarketQueryService market, MarketStatusQueryService marketStatus,
            StrategyVersionRepository versions, StrategyVersionUseCase versionUseCase,
            IndicatorContextBuilder history, IndicatorEngine indicators, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor,
            StrategyRuntime runtime, StrategyPortfolioContextProvider portfolios,
            SaveStrategyEvaluationUseCase evaluations, QspClock clock,
            ExecutionMode executionMode, String runId, StrategyExitDefinitions exitDefinitions) {
        this.market = Objects.requireNonNull(market);
        this.marketStatus = Objects.requireNonNull(marketStatus);
        this.versions = Objects.requireNonNull(versions);
        this.versionUseCase = Objects.requireNonNull(versionUseCase);
        this.history = Objects.requireNonNull(history);
        this.indicators = Objects.requireNonNull(indicators);
        this.signals = Objects.requireNonNull(signals);
        this.reconstructor = Objects.requireNonNull(reconstructor);
        this.runtime = Objects.requireNonNull(runtime);
        this.exitDefinitions = exitDefinitions;
        this.portfolios = Objects.requireNonNull(portfolios);
        this.evaluations = Objects.requireNonNull(evaluations);
        this.clock = Objects.requireNonNull(clock);
        this.executionMode = Objects.requireNonNull(executionMode);
        this.runId = runId;
    }

    public List<Outcome> onClosed(KlineClosedEvent event) {
        Objects.requireNonNull(event);
        var kline = exactClosed(event);
        if (kline.isEmpty()) return List.of(new Outcome(null, Kind.INVALID_PROVENANCE, Optional.empty()));
        var strategies = versions.listStrategies();
        if (strategies.isEmpty())
            return List.of(new Outcome(null, Kind.NO_ELIGIBLE_STRATEGY, Optional.empty()));
        var outcomes = new ArrayList<Outcome>();
        var scope = SignalStateScope.of(new UUID(0, 0), event.symbol(), event.interval(),
                executionMode, runId);
        var origins = portfolios.originVersions(event.symbol(), executionMode, scope.runScope());
        for (var strategy : strategies) {
            var champion = strategy.currentChampionVersionId();
            if (champion.isPresent()) outcomes.add(evaluate(strategy, champion.orElseThrow(), true,
                    event, kline.orElseThrow()));
            else outcomes.add(new Outcome(strategy.strategyId(), Kind.NO_CHAMPION, Optional.empty()));
            for (var origin : origins) {
                if (champion.isPresent() && champion.orElseThrow().equals(origin)) continue;
                var found = versions.findVersion(origin);
                if (found.isPresent() && found.orElseThrow().strategyId().equals(strategy.strategyId()))
                    outcomes.add(evaluate(strategy, origin, false, event, kline.orElseThrow()));
            }
        }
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

    private Outcome evaluate(Strategy strategy, UUID versionId, boolean champion,
            KlineClosedEvent event, MarketKlineView fact) {
        if (strategy.status() == StrategyStatus.ARCHIVED && champion)
            return new Outcome(strategy.strategyId(), Kind.ARCHIVED, Optional.empty());
        var frozen = versionUseCase.resolveFrozen(versionId);
        var version = frozen.version();
        var config = frozen.snapshot();
        if (!version.strategyId().equals(strategy.strategyId())
                || champion && version.status() != StrategyVersionStatus.CHAMPION
                || version.definitionHash().isEmpty() || config.configHash().isEmpty())
            throw new IllegalStateException("Current Champion/frozen provenance mismatch");
        if (!StrategyCanonicalJson.hash(StrategyCanonicalJson.definition(version, config.config()))
                .equals(version.definitionHash().orElseThrow()))
            throw new IllegalStateException("Frozen StrategyVersion definition hash mismatch");
        var key = StrategyEvaluationKey.of(version.strategyVersionId(), event.symbol(), event.interval(),
                event.openTime(), executionMode, runId);
        if (strategy.status() == StrategyStatus.DISABLED)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.STRATEGY_DISABLED));
        var readiness = currentReadiness(event);
        if (readiness != MarketReadiness.READY)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.MARKET_DATA_NOT_READY));

        var scope = SignalStateScope.of(version.strategyVersionId(), event.symbol(), event.interval(),
                executionMode, runId);
        // The M3 reconstructor is deliberately LIVE-only. Scoped non-LIVE fresh
        // evaluation uses its own durable Signal State and never asserts Live recovery.
        if (executionMode == ExecutionMode.LIVE) {
            var reconstruction = reconstructor.reconstructBefore(version, scope, event.openTime());
            if (reconstruction == StrategySignalStateReconstructor.Outcome.HISTORY_GAP
                    || reconstruction == StrategySignalStateReconstructor.Outcome.DURABLE_CONFLICT)
                return new Outcome(strategy.strategyId(), Kind.RECOVERY_BLOCKED, Optional.empty());
        }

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
        // The active Portfolio bridge locks complete ledger members inside the Strategy claim
        // transaction, so it must not be read here before claim.
        if (currentReadiness(event) != MarketReadiness.READY)
            return saved(strategy, key, config, event, Optional.empty(),
                    () -> skip(ReasonCode.MARKET_DATA_NOT_READY));
        var signalInput = new SignalEvaluationUseCase.Input(signalContext, version.signalDefinition(), scope);
        String expectedExitReference = version.exitDefinition() instanceof ExitDefinition.TrailingProfitV2
                && exitDefinitions != null
                ? exitDefinitions.referenceForFrozenVersion(version.strategyVersionId()).orElse(null)
                : null;
        return savedPrepared(strategy, key, config, event, Optional.of(signalKey), () ->
            signals.evaluateThenCommit(
                signalInput,
                SignalEvaluationUseCase.Mode.FRESH, signal -> {
                    if (signal.outcome() == SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION
                            || signal.outcome() == SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF)
                        throw new StaleSignalEvaluationException();
                    if (signal.snapshot().status() == SignalCalculationStatus.FAILED)
                        throw new StrategyCalculationFailureException(
                                StrategyCalculationFailureException.Source.SIGNAL,
                                signal.snapshot().evidence().failure().orElseThrow().name());
                    var available = portfolios.load(version.strategyVersionId(), event.symbol(),
                            event.interval(), fact.closeTime(), key.executionMode(), key.runScope(),
                            version.exitDefinition().mode().name(), config.configSnapshotId(),
                            expectedExitReference);
                    if (available.isEmpty()) return prepared(skip(ReasonCode.INVALID_CONTEXT));
                    if (signal.snapshot().status() == SignalCalculationStatus.NOT_READY)
                        return prepared(bindEventIdentity(signalNotReady(available.orElseThrow()), key,
                                SignalEdge.NONE, version.exitDefinition()));
                    var financial = available.orElseThrow();
                    var context = new StrategyContext(marketSnapshot, indicator, signal.snapshot(),
                            financial.positions(), financial.portfolio(), config, Optional.empty(),
                new TimeContext(fact.closeTime(), clock.now()), executionMode);
                    var result = runtime.evaluate(context, version);
                    if (!champion) result = originOnly(result);
                    result = bindEventIdentity(result, key,
                            signal.snapshot().signalEdge().orElseThrow(), version.exitDefinition());
                    validator.validate(result.decisions());
                    return new SaveStrategyEvaluationUseCase.PreparedResult(result,
                            financial.admitPeaks());
                }), prior -> reusable(prior, signalInput, version, event, fact, key));
    }

    private static StrategyEvaluationResult signalNotReady(StrategyPortfolioContextProvider.Context financial) {
        if (financial.positions().isEmpty()) return skip(ReasonCode.SIGNAL_NOT_READY);
        return new StrategyEvaluationResult(financial.positions().stream().map(position -> {
            var proof = position.exitProfit();
            var facts = new java.util.TreeMap<String, String>(Map.of(
                    "position.id", position.positionId().toString(),
                    "position.state", position.state(), "signal.proof", "NOT_READY"));
            if (proof.sourceHash() != null) {
                facts.put("profit.sourceHash", proof.sourceHash());
                facts.put("profit.snapshotId", proof.sourceIdentity().snapshotId().toString());
                facts.put("profit.proofIdentityHash", proof.sourceIdentity().proofIdentityHash());
                facts.put("profit.positionRevision",
                        Long.toString(proof.sourceIdentity().positionRevision()));
                if (proof.peakHash() != null) facts.put("profit.peakHash", proof.peakHash());
            }
            if (proof.qualified()) {
                return new StrategyDecision(DecisionType.HOLD, position.positionId(),
                        ReasonCode.SIGNAL_NOT_READY, List.of(),
                        new DecisionEvidence(facts, Map.of(
                                "profit.originalCost", proof.originalCost(),
                                "profit.fullNet", proof.fullNetProfit()), Map.of()));
            }
            String codes = String.join(",", proof.sourceReasons());
            for (int i = 0, part = 0; i < codes.length(); i += 240, part++)
                facts.put("w07.reasons." + part, codes.substring(i, Math.min(i + 240, codes.length())));
            var secondary = new java.util.TreeSet<ReasonCode>(java.util.Comparator.comparing(Enum::name));
            secondary.add(ReasonCode.SIGNAL_NOT_READY);
            secondary.addAll(proof.unavailableSecondary());
            if (proof.unavailablePrimary() != ReasonCode.PNL_NOT_READY)
                secondary.add(proof.unavailablePrimary());
            return new StrategyDecision(DecisionType.HOLD, position.positionId(), ReasonCode.PNL_NOT_READY,
                    List.copyOf(secondary), new DecisionEvidence(facts, Map.of(), Map.of()));
        }).toList());
    }

    private static StrategyEvaluationResult originOnly(StrategyEvaluationResult result) {
        var retained = result.decisions().stream().filter(d -> d.decisionType() != DecisionType.BUY).toList();
        return retained.isEmpty() ? new StrategyEvaluationResult(List.of(new StrategyDecision(
                DecisionType.NO_ACTION, null, ReasonCode.NO_SIGNAL_EDGE, List.of(),
                DecisionEvidence.empty()))) : new StrategyEvaluationResult(retained);
    }

    private static StrategyEvaluationResult bindEventIdentity(StrategyEvaluationResult result,
            StrategyEvaluationKey key, SignalEdge edge,
            ExitDefinition exitDefinition) {
        return new StrategyEvaluationResult(result.decisions().stream().map(decision -> {
            if (decision.targetPositionId() == null) return decision;
            String purpose = edge == SignalEdge.SELL_CANDIDATE
                    && (exitDefinition.mode() == ExitMode.SIGNAL_AND_PROFIT
                        || exitDefinition instanceof ExitDefinition.TrailingProfitV2 trailing
                            && trailing.requireSellSignal()
                            && decision.decisionType() == DecisionType.SELL)
                    ? "SELL_CANDIDATE_CONSUMPTION" : "POSITION_EXIT_EVALUATION";
            var text = new java.util.TreeMap<>(decision.evidence().textFacts());
            text.put("event.purpose", purpose);
            text.put("event.semanticKeyHash", semanticKey(key, decision.targetPositionId(), purpose));
            return new StrategyDecision(decision.decisionType(), decision.targetPositionId(),
                    decision.primaryReasonCode(), decision.reasonCodes(),
                    new DecisionEvidence(text, decision.evidence().decimalFacts(),
                            decision.evidence().booleanFacts()));
        }).toList());
    }

    private static String semanticKey(StrategyEvaluationKey key, UUID positionId, String purpose) {
        return StrategyCanonicalJson.hash(positionId + "|" + key.strategyVersionId() + "|"
                + key.executionMode() + "|" + key.runScope() + "|" + key.symbol() + "|"
                + key.interval() + "|" + key.asOfKlineOpenTime() + "|" + purpose).hex();
    }

    private boolean reusable(List<DurableStrategyDecision> prior,
            SignalEvaluationUseCase.Input signalInput, StrategyVersion version,
            KlineClosedEvent event, MarketKlineView fact, StrategyEvaluationKey key) {
        if (!signals.matchesCommitted(signalInput)) return false;
        boolean trailingV2 = version.exitDefinition() instanceof ExitDefinition.TrailingProfitV2;
        var frozen = trailingV2 ? versionUseCase.resolveFrozen(version.strategyVersionId()) : null;
        String reference = trailingV2 && exitDefinitions != null
                ? exitDefinitions.referenceForFrozenVersion(version.strategyVersionId()).orElse(null) : null;
        var current = portfolios.load(version.strategyVersionId(), event.symbol(), event.interval(),
                fact.closeTime(), key.executionMode(), key.runScope(),
                version.exitDefinition().mode().name(),
                frozen == null ? null : frozen.snapshot().configSnapshotId(), reference);
        if (current.isEmpty()) return false;
        var available = current.orElseThrow();
        boolean equivalent = matchesPrior(prior, available.positions(), key, trailingV2);
        // A later APPLIED partial SELL can advance Portfolio's economic epoch on the
        // same CLOSED bar. Admit only that newly proved Peak observation; the
        // existing StrategyEvaluation/Signal Edge remains consumed and conflicts.
        if (!equivalent && trailingV2) available.admitSameBarNewFinancialEpoch().run();
        return equivalent;
    }

    private static boolean matchesPrior(List<DurableStrategyDecision> prior,
            List<com.qsp.strategy.domain.context.PositionContext> targets, StrategyEvaluationKey key,
            boolean requirePeakReplay) {
        var recorded = prior.stream().filter(d -> d.targetPositionId() != null).toList();
        if (recorded.size() != targets.size()) return false;
        for (var decision : recorded) {
            var position = targets.stream().filter(p -> p.positionId().equals(decision.targetPositionId()))
                    .findFirst().orElse(null);
            if (position == null || !position.state().equals(
                    decision.evidence().textFacts().get("position.state"))) return false;
            if (requirePeakReplay && (position.trailingPeak() == null
                    || position.trailingPeak().status()
                            != com.qsp.strategy.domain.context.TrailingPeakInput.Status.REPLAY))
                return false;
            String purpose = decision.evidence().textFacts().get("event.purpose");
            if (purpose == null || !semanticKey(key, position.positionId(), purpose).equals(
                    decision.evidence().textFacts().get("event.semanticKeyHash"))) return false;
            var oldText = decision.evidence().textFacts();
            var proof = position.exitProfit();
            String oldHash = oldText.get("profit.sourceHash");
            // An unproven missing projection cannot be certified as an equivalent retry.
            if (oldHash == null || !oldHash.equals(proof.sourceHash())) return false;
            String oldRevision = oldText.get("profit.positionRevision");
            if (oldRevision == null || proof.sourceIdentity() == null) return false;
            long revision;
            try { revision = Long.parseLong(oldRevision); }
            catch (NumberFormatException invalid) { return false; }
            if (revision != proof.sourceIdentity().positionRevision()) {
                // The content hash covers all non-Peak Position and V021/V022 fields;
                // the separate Peak proof covers higher and lower/no-op observations.
                String oldPeak = oldText.get("profit.peakHash");
                if (revision >= proof.sourceIdentity().positionRevision()
                        || oldPeak == null || proof.peakHash() == null) return false;
            }
            boolean previouslyQualified = decision.evidence().decimalFacts()
                    .containsKey("profit.originalCost");
            if (previouslyQualified != proof.qualified()) return false;
            if (proof.qualified()) {
                if (decision.evidence().decimalFacts().get("profit.originalCost")
                            .compareTo(proof.originalCost()) != 0
                        || decision.evidence().decimalFacts().get("profit.fullNet")
                            .compareTo(proof.fullNetProfit()) != 0) return false;
            } else {
                String original = String.join(",", position.exitProfit().sourceReasons());
                StringBuilder priorReasons = new StringBuilder();
                for (int i = 0; ; i++) {
                    String part = decision.evidence().textFacts().get("w07.reasons." + i);
                    if (part == null) break;
                    priorReasons.append(part);
                }
                if (!original.contentEquals(priorReasons)) return false;
            }
        }
        return true;
    }

    private MarketReadiness currentReadiness(KlineClosedEvent event) {
        return marketStatus.status(event.symbol(), event.interval())
                .map(MarketStatusView::readiness).orElse(MarketReadiness.NOT_READY);
    }

    private Outcome saved(Strategy strategy, StrategyEvaluationKey key, StrategyConfigSnapshot config,
            KlineClosedEvent event, Optional<SignalEvaluationKey> signalKey,
            java.util.function.Supplier<StrategyEvaluationResult> producer) {
        return saved(strategy, key, config, event, signalKey, producer, ignored -> true);
    }

    private Outcome saved(Strategy strategy, StrategyEvaluationKey key, StrategyConfigSnapshot config,
            KlineClosedEvent event, Optional<SignalEvaluationKey> signalKey,
            java.util.function.Supplier<StrategyEvaluationResult> producer,
            java.util.function.Predicate<List<DurableStrategyDecision>> reuseProof) {
        var result = evaluations.process(key, config.configSnapshotId(), signalKey, producer,
                event.correlationId(), reuseProof);
        Kind kind = switch (result.kind()) {
            case CREATED -> Kind.CREATED;
            case REUSED -> Kind.REUSED;
            case CONFLICT -> Kind.CONFLICT;
            case IN_PROGRESS -> Kind.IN_PROGRESS;
            case FAILED -> Kind.FAILED;
        };
        return new Outcome(strategy.strategyId(), kind, Optional.of(result));
    }

    private Outcome savedPrepared(Strategy strategy, StrategyEvaluationKey key,
            StrategyConfigSnapshot config, KlineClosedEvent event,
            Optional<SignalEvaluationKey> signalKey,
            java.util.function.Supplier<SaveStrategyEvaluationUseCase.PreparedResult> producer,
            java.util.function.Predicate<List<DurableStrategyDecision>> reuseProof) {
        var result = evaluations.processPrepared(key, config.configSnapshotId(), signalKey,
                producer, event.correlationId(), reuseProof);
        Kind kind = switch (result.kind()) {
            case CREATED -> Kind.CREATED;
            case REUSED -> Kind.REUSED;
            case CONFLICT -> Kind.CONFLICT;
            case IN_PROGRESS -> Kind.IN_PROGRESS;
            case FAILED -> Kind.FAILED;
        };
        return new Outcome(strategy.strategyId(), kind, Optional.of(result));
    }

    private static SaveStrategyEvaluationUseCase.PreparedResult prepared(StrategyEvaluationResult result) {
        return new SaveStrategyEvaluationUseCase.PreparedResult(result, () -> {});
    }

    private static StrategyEvaluationResult skip(ReasonCode reason) {
        return new StrategyEvaluationResult(List.of(new StrategyDecision(DecisionType.SKIP, null,
                reason, List.of(), DecisionEvidence.empty())));
    }
}
