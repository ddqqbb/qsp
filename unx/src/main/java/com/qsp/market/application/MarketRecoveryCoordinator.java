package com.qsp.market.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.domain.KlineProcessingPolicy;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MissingRange;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Instant;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Bounded, explicit startup/gap-fill entry point. B02 owns activation and live reconciliation. */
public final class MarketRecoveryCoordinator {
    private static final int READ_PAGE_SIZE = 200;
    private final MarketKlineRepository repository;
    private final MarketHistoryGateway history;
    private final MarketGapDetector gaps;
    private final MarketFreshnessEvaluator freshness;
    private final ProcessMarketKlineUseCase processor;
    private final QspClock clock;
    private final MarketRecoverySettings settings;
    private final RecoveryRetryWaiter retryWaiter;
    private final MeterRegistry meters;
    private final ConcurrentHashMap<MarketSubscription, UUID> active = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<MarketSubscription, MarketRecoveryState> states = new ConcurrentHashMap<>();

    public MarketRecoveryCoordinator(MarketKlineRepository repository, MarketHistoryGateway history,
            MarketGapDetector gaps, MarketFreshnessEvaluator freshness,
            ProcessMarketKlineUseCase processor, QspClock clock, MarketRecoverySettings settings,
            RecoveryRetryWaiter retryWaiter) {
        this(repository, history, gaps, freshness, processor, clock, settings, retryWaiter, null);
    }

    public MarketRecoveryCoordinator(MarketKlineRepository repository, MarketHistoryGateway history,
            MarketGapDetector gaps, MarketFreshnessEvaluator freshness,
            ProcessMarketKlineUseCase processor, QspClock clock, MarketRecoverySettings settings,
            RecoveryRetryWaiter retryWaiter, MeterRegistry meters) {
        this.repository = Objects.requireNonNull(repository);
        this.history = Objects.requireNonNull(history);
        this.gaps = Objects.requireNonNull(gaps);
        this.freshness = Objects.requireNonNull(freshness);
        this.processor = Objects.requireNonNull(processor);
        this.clock = Objects.requireNonNull(clock);
        this.settings = Objects.requireNonNull(settings);
        this.retryWaiter = Objects.requireNonNull(retryWaiter);
        this.meters = meters;
    }

    public MarketRecoveryState state(MarketSubscription subscription) {
        return states.getOrDefault(Objects.requireNonNull(subscription), MarketRecoveryState.STARTING);
    }

    public MarketRecoverySettings settings() { return settings; }

    public boolean withinDeadline(Instant startedAt) {
        return clock.now().isBefore(startedAt.plus(settings.overallRecoveryTimeout()));
    }

    public MarketRecoveryResult recover(MarketSubscription subscription) {
        return recover(subscription, Function.identity());
    }

    /** Keeps B01 single-flight ownership through a B02 continuation. */
    public MarketRecoveryResult recover(MarketSubscription subscription,
            Function<MarketRecoveryResult, MarketRecoveryResult> continuation) {
        Objects.requireNonNull(subscription);
        Objects.requireNonNull(continuation);
        UUID runId = UUID.randomUUID();
        Instant started = clock.now();
        if (active.putIfAbsent(subscription, runId) != null) {
            return new MarketRecoveryResult(subscription, runId, started, clock.now(), null, null,
                    state(subscription), MarketRecoveryResult.Outcome.ALREADY_RUNNING, null, 0, 0, 0, 0);
        }
        count("qsp.market.recovery.run", subscription);
        int pages = 0;
        int networkAttempts = 0;
        int retryCount = 0;
        int processed = 0;
        MarketHistoryException.Classification historyFailure = null;
        MarketGapReport initial = null;
        MarketGapReport latest = null;
        MarketRecoveryResult.Outcome outcome;
        try {
            try {
            states.put(subscription, MarketRecoveryState.INITIALIZING);
            Instant deadline = started.plus(settings.overallRecoveryTimeout());
            initial = inspect(subscription);
            latest = initial;
            Instant end = initial.expectedLatestClosedOpenTime().plus(subscription.interval().duration());
            if (!end.isAfter(Instant.EPOCH)) {
                outcome = MarketRecoveryResult.Outcome.NO_EXPECTED_CLOSED;
                states.put(subscription, MarketRecoveryState.FAILED);
            } else {
                Instant floor = end.minus(settings.maxLookbackDuration());
                List<MissingRange> targets = new ArrayList<>(initial.missingRanges());
                if (initial.latestClosedOpenTime() == null) {
                    Instant bootstrapStart = alignedCeiling(end.minus(settings.initialHistoryLookback()),
                            subscription.interval());
                    targets.add(new MissingRange(bootstrapStart, end));
                }
                if (targets.stream().anyMatch(range -> range.fromInclusive().isBefore(floor))) {
                    outcome = MarketRecoveryResult.Outcome.MAX_LOOKBACK_EXCEEDED;
                    states.put(subscription, MarketRecoveryState.FAILED);
                } else {
                    if (!targets.isEmpty()) states.put(subscription, MarketRecoveryState.BACKFILLING);
                    MarketRecoveryResult.Outcome failure = null;
                    outer: for (MissingRange range : targets) {
                        Instant cursor = range.fromInclusive();
                        while (cursor.isBefore(range.toExclusive())) {
                            if (!clock.now().isBefore(deadline)) {
                                failure = MarketRecoveryResult.Outcome.OVERALL_TIMEOUT;
                                break outer;
                            }
                            if (pages >= settings.maxPagesPerRun()) {
                                failure = MarketRecoveryResult.Outcome.MAX_PAGES_EXCEEDED;
                                break outer;
                            }
                            // Keep each provider request below both the application page bound and
                            // the gateway's per-request history span, including one-day intervals.
                            Instant pageEnd = min(range.toExclusive(), cursor.plus(subscription.interval()
                                    .duration().multipliedBy(settings.pageSize())));
                            PageFetch fetched = fetchPage(subscription, cursor, pageEnd, deadline);
                            if (fetched.attempts() > 0) pages++;
                            networkAttempts += fetched.attempts();
                            retryCount += Math.max(0, fetched.attempts() - 1);
                            if (fetched.failure() != null) {
                                failure = fetched.failure();
                                historyFailure = fetched.classification();
                                break outer;
                            }
                            List<MarketKline> page = fetched.page();
                            if (!clock.now().isBefore(deadline)) {
                                failure = MarketRecoveryResult.Outcome.OVERALL_TIMEOUT;
                                break outer;
                            }
                            if (!validPage(page, subscription, cursor, pageEnd)) {
                                failure = MarketRecoveryResult.Outcome.INVALID_HISTORY_RESPONSE;
                                break outer;
                            }
                            if (page.isEmpty()) break;
                            List<MarketKline> ordered = page.stream()
                                    .sorted(Comparator.comparing(MarketKline::openTime)).toList();
                            for (MarketKline kline : ordered) {
                                KlineProcessingResult result = processor.process(new MarketKlineEnvelope(kline,
                                        MarketDataSource.BINANCE, MarketDataChannel.REST, clock.now(),
                                        runId.toString()), KlineProcessingPolicy.RECOVERY);
                                processed++;
                                if (result.reasonCode() == KlineProcessingReasonCode.CLOSED_DATA_CONFLICT) {
                                    failure = MarketRecoveryResult.Outcome.CLOSED_DATA_CONFLICT;
                                    break outer;
                                }
                            }
                            Instant next = ordered.getLast().openTime().plus(subscription.interval().duration());
                            if (!next.isAfter(cursor)) {
                                failure = MarketRecoveryResult.Outcome.INVALID_HISTORY_RESPONSE;
                                break outer;
                            }
                            cursor = next;
                        }
                    }
                    latest = inspect(subscription);
                    if (failure == null && !clock.now().isBefore(deadline)) {
                        failure = MarketRecoveryResult.Outcome.OVERALL_TIMEOUT;
                    }
                    if (failure == null && initial.latestClosedOpenTime() == null
                            && repository.closedRange(subscription.symbol(), subscription.interval(),
                                    targets.getFirst().fromInclusive(), targets.getFirst().toExclusive(),
                                    null, 1).stream().noneMatch(row -> row.openTime()
                                            .equals(targets.getFirst().fromInclusive()))) {
                        failure = MarketRecoveryResult.Outcome.GAP_REMAINS;
                    }
                    if (failure != null) outcome = failure;
                    else if (latest.latestClosedOpenTime() == null) outcome = MarketRecoveryResult.Outcome.EMPTY_BOOTSTRAP;
                    else if (!latest.missingRanges().isEmpty() || latest.stale()) {
                        outcome = MarketRecoveryResult.Outcome.GAP_REMAINS;
                    } else outcome = targets.isEmpty() ? MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED
                            : MarketRecoveryResult.Outcome.BACKFILL_COMPLETED;
                    states.put(subscription, success(outcome) ? MarketRecoveryState.RECONCILING
                            : MarketRecoveryState.FAILED);
                }
            }
        } catch (RuntimeException exception) {
            states.put(subscription, MarketRecoveryState.FAILED);
            outcome = MarketRecoveryResult.Outcome.PROCESSING_FAILED;
        }
            MarketRecoveryResult completed = new MarketRecoveryResult(subscription, runId, started,
                    clock.now(), initial, latest,
                    states.get(subscription), outcome, historyFailure, pages, networkAttempts, retryCount, processed);
            if (success(outcome)) {
                try {
                    completed = Objects.requireNonNull(continuation.apply(completed));
                    states.put(subscription, completed.state());
                } catch (RuntimeException failure) {
                    states.put(subscription, MarketRecoveryState.FAILED);
                    completed = new MarketRecoveryResult(subscription, runId, started, clock.now(), initial, latest,
                            MarketRecoveryState.FAILED, MarketRecoveryResult.Outcome.PROCESSING_FAILED,
                            historyFailure, pages, networkAttempts, retryCount, processed);
                }
            }
            completed = new MarketRecoveryResult(completed.subscription(), completed.recoveryRunId(),
                    completed.startedAt(), clock.now(), completed.startingReport(), completed.finalReport(),
                    completed.state(), completed.outcome(), completed.historyFailureClassification(),
                    completed.pagesRequested(), completed.networkAttempts(), completed.retryCount(),
                    completed.observationsProcessed());
            if (completed.state() != MarketRecoveryState.READY
                    && completed.state() != MarketRecoveryState.RECONCILING) {
                count("qsp.market.recovery.failure", subscription);
            }
            return completed;
        } finally {
            active.remove(subscription, runId);
        }
    }

    private PageFetch fetchPage(MarketSubscription subscription, Instant cursor,
            Instant pageEnd, Instant deadline) {
        int attempts = 0;
        while (true) {
            if (!clock.now().isBefore(deadline)) {
                return new PageFetch(null, MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, null, attempts);
            }
            attempts++;
            try {
                List<MarketKline> page = history.queryKlines(subscription.symbol(), subscription.interval(),
                        cursor, pageEnd, settings.pageSize());
                if (!clock.now().isBefore(deadline)) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.OVERALL_TIMEOUT, null, attempts);
                }
                return new PageFetch(page, null, null, attempts);
            } catch (MarketHistoryException exception) {
                var classification = exception.classification();
                if (!clock.now().isBefore(deadline)) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.OVERALL_TIMEOUT,
                            classification, attempts);
                }
                if (!retryable(classification)) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.HISTORY_GATEWAY_FAILED,
                            classification, attempts);
                }
                if (attempts >= settings.maxAttemptsPerPage()) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.HISTORY_RETRY_EXHAUSTED,
                            classification, attempts);
                }
                Duration delay = settings.retryDelay();
                if (classification == MarketHistoryException.Classification.RATE_LIMIT
                        && exception.retryAfter() != null && exception.retryAfter().compareTo(delay) > 0) {
                    delay = exception.retryAfter();
                }
                if (delay.compareTo(settings.maxRetryDelay()) > 0) delay = settings.maxRetryDelay();
                if (!clock.now().plus(delay).isBefore(deadline)) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.OVERALL_TIMEOUT,
                            classification, attempts);
                }
                try {
                    retryWaiter.await(delay);
                } catch (RuntimeException waitFailure) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.PROCESSING_FAILED,
                            classification, attempts);
                }
                if (!clock.now().isBefore(deadline)) {
                    return new PageFetch(null, MarketRecoveryResult.Outcome.OVERALL_TIMEOUT,
                            classification, attempts);
                }
            }
        }
    }

    private static boolean retryable(MarketHistoryException.Classification classification) {
        return classification == MarketHistoryException.Classification.TIMEOUT
                || classification == MarketHistoryException.Classification.RATE_LIMIT
                || classification == MarketHistoryException.Classification.TEMPORARY_TRANSPORT
                || classification == MarketHistoryException.Classification.SERVER_ERROR;
    }

    private record PageFetch(List<MarketKline> page, MarketRecoveryResult.Outcome failure,
            MarketHistoryException.Classification classification, int attempts) { }

    private MarketGapReport inspect(MarketSubscription subscription) {
        Instant snapshot = clock.now();
        MarketInterval interval = subscription.interval();
        MarketFreshnessAssessment boundary = freshness.assess(subscription.symbol(), interval, null, snapshot);
        Instant end = boundary.expectedLatestClosedOpenTime().plus(interval.duration());
        Instant from = alignedCeiling(end.minus(settings.maxLookbackDuration()), interval);
        // The persisted latest fact is checked separately so an old tail cannot silently vanish
        // from the bounded inspection window.
        Instant latest = repository.latestClosed(subscription.symbol(), interval)
                .map(MarketKline::openTime).orElse(null);
        Instant readEnd = latest != null && !latest.isBefore(end)
                ? latest.plus(interval.duration()) : end;
        if (latest != null && latest.isBefore(from)) {
            MarketFreshnessAssessment assessment = freshness.assess(subscription.symbol(), interval, latest, snapshot);
            return observed(new MarketGapReport(subscription.symbol(), interval,
                    List.of(new MissingRange(latest.plus(interval.duration()), end)), latest,
                    assessment.expectedLatestClosedOpenTime(), assessment.status(), assessment.assessedAt()));
        }
        List<MarketKline> rows = new ArrayList<>();
        Instant after = null;
        while (true) {
            List<MarketKline> page = repository.closedRange(subscription.symbol(), interval,
                    from, readEnd, after, READ_PAGE_SIZE);
            if (page.isEmpty()) break;
            if (after != null && !page.getLast().openTime().isAfter(after)) {
                throw new IllegalStateException("Persisted history cursor did not advance");
            }
            rows.addAll(page);
            after = page.getLast().openTime();
            if (page.size() < READ_PAGE_SIZE) break;
        }
        return observed(freshness.evaluate(gaps.detect(subscription.symbol(), interval, rows), snapshot));
    }

    private MarketGapReport observed(MarketGapReport report) {
        if (!report.missingRanges().isEmpty()) {
            count("qsp.market.gap.detected", new MarketSubscription(report.symbol(), report.interval()));
        }
        return report;
    }

    private void count(String name, MarketSubscription subscription) {
        if (meters == null) return;
        try {
            meters.counter(name, "symbol", subscription.symbol().value(),
                    "interval", subscription.interval().externalValue()).increment();
        } catch (RuntimeException ignored) {
            // Recovery facts and outcomes do not depend on telemetry.
        }
    }

    /** A bounded PostgreSQL re-read for the final runtime transition. */
    public MarketGapReport inspectCurrent(MarketSubscription subscription) {
        return inspect(Objects.requireNonNull(subscription));
    }

    private static Instant alignedCeiling(Instant value, MarketInterval interval) {
        long step = interval.duration().getSeconds();
        long seconds = Math.multiplyExact(Math.floorDiv(value.getEpochSecond(), step), step);
        Instant floor = Instant.ofEpochSecond(seconds);
        return floor.isBefore(value) ? floor.plus(interval.duration()) : floor;
    }

    private static Instant min(Instant a, Instant b) { return a.isBefore(b) ? a : b; }

    private boolean validPage(List<MarketKline> page, MarketSubscription subscription,
            Instant from, Instant to) {
        if (page == null || page.size() > settings.pageSize()) return false;
        for (MarketKline row : page) {
            if (row == null || !row.symbol().equals(subscription.symbol())
                    || row.interval() != subscription.interval() || row.state() != KlineState.CLOSED
                    || row.openTime().isBefore(from) || !row.openTime().isBefore(to)
                    || !row.closeTime().isBefore(to)) return false;
        }
        return true;
    }

    private static boolean success(MarketRecoveryResult.Outcome outcome) {
        return outcome == MarketRecoveryResult.Outcome.NO_BACKFILL_NEEDED
                || outcome == MarketRecoveryResult.Outcome.BACKFILL_COMPLETED;
    }
}
