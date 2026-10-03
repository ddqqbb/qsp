package com.qsp.market.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Deterministic Market freshness and expected CLOSED boundary evaluation. */
public final class MarketFreshnessEvaluator {
    private final QspClock clock;
    private final Duration allowedCloseDelay;

    public MarketFreshnessEvaluator(QspClock clock, Duration allowedCloseDelay) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.allowedCloseDelay = Objects.requireNonNull(allowedCloseDelay, "allowedCloseDelay");
        if (allowedCloseDelay.isNegative()) {
            throw new IllegalArgumentException("allowedCloseDelay must be non-negative");
        }
    }

    public MarketFreshnessAssessment assess(MarketSymbol symbol, MarketInterval interval,
            Instant latestClosedOpenTime) {
        return assess(symbol, interval, latestClosedOpenTime, clock.now());
    }

    public MarketFreshnessAssessment assess(MarketSymbol symbol, MarketInterval interval,
            Instant latestClosedOpenTime, Instant assessedAt) {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(assessedAt, "assessedAt");
        Instant expected = expectedLatestClosedOpenTime(assessedAt, interval);
        FreshnessStatus status = latestClosedOpenTime == null ? FreshnessStatus.UNKNOWN
                : latestClosedOpenTime.isBefore(expected) ? FreshnessStatus.STALE : FreshnessStatus.FRESH;
        return new MarketFreshnessAssessment(symbol, interval, latestClosedOpenTime, expected, status, assessedAt);
    }

    public MarketGapReport evaluate(GapDetectionResult gaps) {
        return evaluate(gaps, clock.now());
    }

    public MarketGapReport evaluate(GapDetectionResult gaps, Instant assessedAt) {
        Objects.requireNonNull(gaps, "gaps");
        MarketFreshnessAssessment assessment = assess(gaps.symbol(), gaps.interval(), gaps.latestClosedOpenTime(), assessedAt);
        List<MissingRange> ranges = new ArrayList<>(gaps.missingRanges());
        if (assessment.status() == FreshnessStatus.STALE) {
            try {
                Instant from = gaps.latestClosedOpenTime().plus(gaps.interval().duration());
                Instant to = assessment.expectedLatestClosedOpenTime().plus(gaps.interval().duration());
                MissingRange trailing = new MissingRange(from, to);
                if (!ranges.isEmpty() && ranges.getLast().toExclusive().equals(trailing.fromInclusive())) {
                    MissingRange last = ranges.removeLast();
                    trailing = new MissingRange(last.fromInclusive(), trailing.toExclusive());
                }
                ranges.add(trailing);
            } catch (DateTimeException | ArithmeticException exception) {
                throw new IllegalArgumentException("Trailing CLOSED range is outside representable Instant bounds", exception);
            }
        }
        return new MarketGapReport(gaps.symbol(), gaps.interval(), ranges,
                assessment.latestClosedOpenTime(), assessment.expectedLatestClosedOpenTime(),
                assessment.status(), assessment.assessedAt());
    }

    private Instant expectedLatestClosedOpenTime(Instant assessedAt, MarketInterval interval) {
        try {
            Instant cutoff = assessedAt.minus(allowedCloseDelay);
            long stepSeconds = interval.duration().getSeconds();
            long boundarySeconds = Math.multiplyExact(Math.floorDiv(cutoff.getEpochSecond(), stepSeconds), stepSeconds);
            return Instant.ofEpochSecond(boundarySeconds).minus(interval.duration());
        } catch (DateTimeException | ArithmeticException exception) {
            throw new IllegalArgumentException("Expected CLOSED boundary is outside representable Instant bounds", exception);
        }
    }
}
