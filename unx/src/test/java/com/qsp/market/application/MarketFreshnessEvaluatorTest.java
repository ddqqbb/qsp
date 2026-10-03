package com.qsp.market.application;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.time.Duration;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarketFreshnessEvaluatorTest {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final MarketInterval FIFTEEN = MarketInterval.FIFTEEN_MINUTES;
    private static final Instant NOON = Instant.parse("2026-10-02T12:00:00Z");
    private final MutableTestQspClock clock = new MutableTestQspClock(NOON);

    @Test
    void preciseGraceDeadlineAndFreshnessUseOneClockSnapshot() {
        var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(2));
        Instant open = NOON;
        Instant previous = open.minus(FIFTEEN.duration());
        for (Instant time : List.of(open.plusSeconds(899), open.plusSeconds(900),
                open.plusSeconds(1019))) {
            clock.advance(Duration.between(clock.now(), time));
            var assessment = evaluator.assess(BTC, FIFTEEN, previous);
            assertEquals(previous, assessment.expectedLatestClosedOpenTime());
            assertEquals(FreshnessStatus.FRESH, assessment.status());
            assertEquals(time, assessment.assessedAt());
        }
        clock.advance(Duration.ofSeconds(1));
        assertEquals(FreshnessStatus.STALE, evaluator.assess(BTC, FIFTEEN, previous).status());
        assertEquals(open, evaluator.assess(BTC, FIFTEEN, open).expectedLatestClosedOpenTime());
        clock.advance(Duration.ofNanos(1));
        assertEquals(open, evaluator.assess(BTC, FIFTEEN, open).expectedLatestClosedOpenTime());
    }

    @Test
    void zeroAndNonHardcodedGraceAcrossIntervals() {
        for (MarketInterval interval : List.of(MarketInterval.ONE_MINUTE, FIFTEEN,
                MarketInterval.ONE_HOUR, MarketInterval.FOUR_HOURS, MarketInterval.ONE_DAY)) {
            Instant open = interval == MarketInterval.ONE_DAY
                    ? Instant.parse("2026-10-03T00:00:00Z") : NOON;
            Instant close = open.plus(interval.duration());
            clock.advance(Duration.between(clock.now(), close));
            assertEquals(open, new MarketFreshnessEvaluator(clock, Duration.ZERO)
                    .assess(BTC, interval, open).expectedLatestClosedOpenTime());
            assertEquals(open.minus(interval.duration()), new MarketFreshnessEvaluator(clock,
                    Duration.ofSeconds(37)).assess(BTC, interval, open).expectedLatestClosedOpenTime());
            clock.advance(Duration.ofSeconds(37));
            assertEquals(open, new MarketFreshnessEvaluator(clock, Duration.ofSeconds(37))
                    .assess(BTC, interval, open).expectedLatestClosedOpenTime());
        }
    }

    @Test
    void alignedAndUnalignedUtcCutoffIgnoresJvmTimezone() {
        TimeZone original = TimeZone.getDefault();
        try {
            for (String zone : List.of("UTC", "Asia/Dubai", "America/Los_Angeles")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone));
                clock.advance(Duration.between(clock.now(), Instant.parse("2026-10-02T12:32:00Z")));
                var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(2));
                assertEquals(Instant.parse("2026-10-02T12:15:00Z"),
                        evaluator.assess(BTC, FIFTEEN, NOON).expectedLatestClosedOpenTime());
                clock.advance(Duration.ofNanos(1));
                assertEquals(Instant.parse("2026-10-02T12:15:00Z"),
                        evaluator.assess(BTC, FIFTEEN, NOON).expectedLatestClosedOpenTime());
            }
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void freshAheadStaleOneAndMultipleAndUnknown() {
        clock.advance(Duration.ofMinutes(47)); // expected 12:30 with one-minute grace
        var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1));
        Instant expected = NOON.plusSeconds(1800);
        assertEquals(FreshnessStatus.FRESH, evaluator.assess(BTC, FIFTEEN, expected).status());
        assertEquals(FreshnessStatus.STALE, evaluator.assess(BTC, FIFTEEN,
                expected.minus(FIFTEEN.duration())).status());
        assertEquals(FreshnessStatus.STALE, evaluator.assess(BTC, FIFTEEN,
                expected.minus(FIFTEEN.duration().multipliedBy(3))).status());
        assertEquals(FreshnessStatus.UNKNOWN, evaluator.assess(BTC, FIFTEEN, null).status());
        clock.advance(Duration.between(clock.now(), NOON.plus(Duration.ofMinutes(45)).plusSeconds(30)));
        assertEquals(FreshnessStatus.FRESH, evaluator.assess(BTC, FIFTEEN, expected).status());
        assertEquals(expected.minus(FIFTEEN.duration()),
                evaluator.assess(BTC, FIFTEEN, expected).expectedLatestClosedOpenTime());
    }

    @Test
    void reportComposesB01InternalAndTrailingFactsWithoutEnumerating() {
        clock.advance(Duration.ofMinutes(47)); // expected 12:30
        var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1));
        Instant quarter = NOON.plus(FIFTEEN.duration());
        Instant half = quarter.plus(FIFTEEN.duration());
        var continuousFresh = evaluator.evaluate(gaps(List.of(), half));
        assertEquals(List.of(), continuousFresh.missingRanges());
        assertEquals(FreshnessStatus.FRESH, continuousFresh.freshness());
        assertFalse(continuousFresh.stale());
        assertEquals(half, continuousFresh.expectedLatestClosedOpenTime());
        assertEquals(clock.now(), continuousFresh.generatedAt());

        var internalFresh = evaluator.evaluate(gaps(List.of(new MissingRange(quarter, half)), half));
        assertEquals(List.of(new MissingRange(quarter, half)), internalFresh.missingRanges());
        assertEquals(FreshnessStatus.FRESH, internalFresh.freshness());

        var trailing = evaluator.evaluate(gaps(List.of(), NOON));
        assertEquals(List.of(new MissingRange(quarter, half.plus(FIFTEEN.duration()))), trailing.missingRanges());
        assertEquals(FreshnessStatus.STALE, trailing.freshness());
        assertTrue(trailing.stale());

        var ahead = evaluator.evaluate(gaps(List.of(), half.plus(FIFTEEN.duration())));
        assertEquals(List.of(), ahead.missingRanges());
        assertEquals(FreshnessStatus.FRESH, ahead.freshness());
        var empty = evaluator.evaluate(gaps(List.of(), null));
        assertEquals(FreshnessStatus.UNKNOWN, empty.freshness());
        assertEquals(List.of(), empty.missingRanges());
    }

    @Test
    void separateInternalAndTrailingRangesStaySorted() {
        clock.advance(Duration.ofMinutes(77)); // expected 13:00
        var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1));
        Instant quarter = NOON.plus(FIFTEEN.duration());
        Instant half = quarter.plus(FIFTEEN.duration());
        Instant threeQuarter = half.plus(FIFTEEN.duration());
        var report = evaluator.evaluate(gaps(List.of(new MissingRange(quarter, half)), half));
        assertEquals(List.of(new MissingRange(quarter, half),
                new MissingRange(threeQuarter, NOON.plus(Duration.ofMinutes(75)))), report.missingRanges());
    }

    @Test
    void composedReportUsesB01ClosedOnlyAndDuplicateSemantics() {
        clock.advance(Duration.ofMinutes(77));
        var detector = new MarketGapDetector();
        Instant half = NOON.plus(Duration.ofMinutes(30));
        var detected = detector.detect(BTC, FIFTEEN, List.of(
                kline(NOON, KlineState.CLOSED), kline(NOON, KlineState.CLOSED),
                kline(NOON.plus(FIFTEEN.duration()), KlineState.OPEN),
                kline(half, KlineState.CLOSED)));
        var report = new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)).evaluate(detected);
        assertEquals(List.of(new MissingRange(NOON.plus(FIFTEEN.duration()), half),
                new MissingRange(half.plus(FIFTEEN.duration()), NOON.plus(Duration.ofMinutes(75)))),
                report.missingRanges());
        assertEquals(half, report.latestClosedOpenTime());
        assertEquals(FreshnessStatus.STALE, report.freshness());
    }

    @Test
    void evaluatesWithExactlyOneClockRead() {
        AtomicInteger reads = new AtomicInteger();
        var evaluator = new MarketFreshnessEvaluator(() -> {
            reads.incrementAndGet();
            return NOON.plus(Duration.ofMinutes(47));
        }, Duration.ofMinutes(1));
        var report = evaluator.evaluate(gaps(List.of(), NOON));
        assertEquals(1, reads.get());
        assertEquals(NOON.plus(Duration.ofMinutes(47)), report.generatedAt());
    }

    @Test
    void rejectsInvalidConfigAndInstantOverflow() {
        assertThrows(NullPointerException.class, () -> new MarketFreshnessEvaluator(clock, null));
        assertThrows(IllegalArgumentException.class,
                () -> new MarketFreshnessEvaluator(clock, Duration.ofSeconds(-1)));
        var evaluator = new MarketFreshnessEvaluator(clock, Duration.ofDays(1));
        clock.advance(Duration.between(clock.now(), Instant.MIN));
        assertThrows(IllegalArgumentException.class, () -> evaluator.assess(BTC, FIFTEEN, null));
    }

    private static GapDetectionResult gaps(List<MissingRange> ranges, Instant latest) {
        return new GapDetectionResult(BTC, FIFTEEN, ranges, latest);
    }

    private static MarketKline kline(Instant open, KlineState state) {
        return new MarketKline(UUID.randomUUID(), BTC, FIFTEEN, open,
                open.plus(FIFTEEN.duration()), BigDecimal.TEN, new BigDecimal("11"),
                new BigDecimal("9"), BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN, 1,
                BigDecimal.ZERO, BigDecimal.ZERO, state, null);
    }
}
