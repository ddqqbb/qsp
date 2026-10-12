package com.qsp.strategy.application;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.context.SignalStateScope;
import com.qsp.strategy.domain.signal.*;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Application transaction owns the durable state transition; domain calculation stays pure. */
public class SignalEvaluationUseCase {
    public enum Mode { FRESH, RECOVERY }
    public record Input(SignalContext context, SignalDefinition definition, SignalStateScope scope) {
        public Input {
            Objects.requireNonNull(context);
            Objects.requireNonNull(definition);
            Objects.requireNonNull(scope);
            if (!context.strategyVersionId().equals(scope.strategyVersionId())
                    || !context.symbol().equals(scope.symbol()) || !context.interval().equals(scope.interval()))
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
        }
    }

    private final SignalEngine engine;
    private final SignalEdgeDetector detector;
    private final SignalStateStore states;
    private final SignalSnapshotRepository snapshots;
    private final QspClock clock;
    private final SignalObservation observation;

    public SignalEvaluationUseCase(SignalEngine engine, SignalEdgeDetector detector,
            SignalStateStore states, SignalSnapshotRepository snapshots, QspClock clock) {
        this(engine, detector, states, snapshots, clock, (status, edge, outcome, mode) -> {});
    }

    public SignalEvaluationUseCase(SignalEngine engine, SignalEdgeDetector detector,
            SignalStateStore states, SignalSnapshotRepository snapshots, QspClock clock,
            SignalObservation observation) {
        this.engine = Objects.requireNonNull(engine);
        this.detector = Objects.requireNonNull(detector);
        this.states = Objects.requireNonNull(states);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.clock = Objects.requireNonNull(clock);
        this.observation = Objects.requireNonNull(observation);
    }

    @Transactional
    public SignalAdvanceResult evaluate(Input input, Mode mode) {
        return evaluateThenCommit(input, mode, Function.identity());
    }

    /** Caller validates the pure Runtime result while the scope is locked, before any state write. */
    public <T> T evaluateThenCommit(Input input, Mode mode, Function<SignalAdvanceResult, T> beforeWrite) {
        Objects.requireNonNull(input);
        Objects.requireNonNull(mode);
        Objects.requireNonNull(beforeWrite);
        if (!TransactionSynchronizationManager.isActualTransactionActive())
            throw new IllegalStateException("Signal evaluation requires caller transaction");
        SignalSnapshot calculated = engine.evaluate(input.context(), input.definition());
        SignalEvaluationKey key = new SignalEvaluationKey(input.scope(), calculated.asOfKlineOpenTime());
        Instant at = clock.now();
        var previous = states.lock(input.scope(), at);
        var stored = snapshots.find(key);
        if (stored.isPresent()) {
            if (!sameCalculation(calculated, stored.get().snapshot()))
                throw new SignalEvaluationConflictException();
            var duplicate = observed(new SignalAdvanceResult(SignalAdvanceResult.Outcome.DUPLICATE_SAME_AS_OF,
                    stored.get().snapshot(), false), mode, calculated.status());
            return beforeWrite.apply(duplicate);
        }
        if (previous.isPresent() && !key.asOfKlineOpenTime().isAfter(previous.get().lastAsOf()))
            return beforeWrite.apply(observed(new SignalAdvanceResult(
                    SignalAdvanceResult.Outcome.STALE_SIGNAL_EVALUATION,
                    null, false), mode, calculated.status()));
        SignalSnapshot accepted;
        if (calculated.status() == SignalCalculationStatus.READY) {
            Optional<SignalState> priorState = previous.map(SignalStateStore.Current::state);
            SignalEdge edge = detector.detect(priorState, calculated.signalState().orElseThrow());
            accepted = calculated.accepted(priorState, edge, at);
        } else {
            accepted = new SignalSnapshot(calculated.strategyVersionId(), calculated.symbol(),
                    calculated.interval(), calculated.asOfKlineOpenTime(), calculated.definitionSchemaVersion(),
                    calculated.status(), calculated.signalState(), calculated.signalScore(),
                    calculated.componentScores(), calculated.evidence(), Optional.empty(), Optional.empty(),
                    calculated.definitionHash(), Optional.of(at));
        }
        var result = new SignalAdvanceResult(calculated.status() != SignalCalculationStatus.READY
                ? SignalAdvanceResult.Outcome.AUDIT_ONLY : previous.isEmpty()
                ? SignalAdvanceResult.Outcome.FIRST_ACCEPTED : SignalAdvanceResult.Outcome.ADVANCED,
                accepted, mode == Mode.FRESH && accepted.signalEdge().orElse(SignalEdge.NONE) != SignalEdge.NONE);
        T value = beforeWrite.apply(result);
        snapshots.insert(key, accepted, mode == Mode.RECOVERY);
        if (calculated.status() == SignalCalculationStatus.READY)
            states.advance(input.scope(), key.asOfKlineOpenTime(), calculated.signalState().orElseThrow(), at);
        observed(result, mode, calculated.status());
        return value;
    }

    /** Read-only check for an already accepted transition; does not advance Signal State. */
    public boolean matchesCommitted(Input input) {
        Objects.requireNonNull(input);
        var calculated = engine.evaluate(input.context(), input.definition());
        var key = new SignalEvaluationKey(input.scope(), calculated.asOfKlineOpenTime());
        return snapshots.find(key).map(stored -> sameCalculation(calculated, stored.snapshot())
                && stored.snapshot().calculatedAt().isPresent()).orElse(false);
    }

    private SignalAdvanceResult observed(SignalAdvanceResult result, Mode mode, SignalCalculationStatus status) {
        try {
            observation.record(status, result.snapshot() == null ? null
                    : result.snapshot().signalEdge().orElse(null), result.outcome(), mode);
        } catch (RuntimeException ignored) {
            // Observation cannot alter business state.
        }
        return result;
    }

    @Transactional
    public List<SignalAdvanceResult> reconstruct(List<Input> chronological) {
        Objects.requireNonNull(chronological);
        SignalStateScope scope = null;
        Instant last = null;
        for (Input input : chronological) {
            Objects.requireNonNull(input);
            Instant asOf = input.context().asOfKlineOpenTime();
            if (scope != null && (!scope.equals(input.scope()) || !asOf.isAfter(last)))
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_CONTEXT);
            scope = input.scope();
            last = asOf;
        }
        return chronological.stream().map(input -> evaluate(input, Mode.RECOVERY)).toList();
    }

    static boolean sameCalculation(SignalSnapshot a, SignalSnapshot b) {
        return a.status() == b.status() && a.signalState().equals(b.signalState())
                && a.signalScore().equals(b.signalScore())
                && a.componentScores().equals(b.componentScores())
                && a.evidence().equals(b.evidence())
                && a.definitionSchemaVersion().equals(b.definitionSchemaVersion())
                && a.definitionHash().equals(b.definitionHash());
    }
}
