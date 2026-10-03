package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MarketReadinessEvaluatorTest {
    private static final MarketSubscription BTC = new MarketSubscription(new MarketSymbol("BTCUSDT"),
            MarketInterval.FIFTEEN_MINUTES);
    private static final Instant LATEST = Instant.parse("2026-10-02T12:00:00Z");
    private final MutableTestQspClock clock = new MutableTestQspClock(LATEST.plus(Duration.ofMinutes(16)));
    private final MarketReadinessEvaluator evaluator = new MarketReadinessEvaluator(clock,
            new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)));

    private MarketReadinessInput ready() {
        KlineKey key = new KlineKey(BTC.symbol(), BTC.interval(), LATEST);
        return new MarketReadinessInput(BTC, MarketConnectionState.CONNECTED, MarketRecoveryState.READY,
                key, report(List.of()), new MarketReconciliationResult(
                        MarketReconciliationResult.Status.CONSISTENT, LATEST, LATEST.plusSeconds(900), null, null),
                key, false);
    }

    private MarketGapReport report(List<MissingRange> ranges) {
        return new MarketGapReport(BTC.symbol(), BTC.interval(), ranges, LATEST, LATEST,
                FreshnessStatus.FRESH, clock.now());
    }

    @Test void completeFactsAreHealthyAndReady() {
        var result = evaluator.assess(ready());
        assertEquals(MarketReadiness.READY, result.readiness());
        assertEquals(MarketDataQuality.HEALTHY, result.dataQuality());
        assertEquals(List.of(MarketReadinessReasonCode.HEALTHY), result.reasonCodes());
        assertEquals(clock.now(), result.assessedAt());
        assertEquals(LATEST, result.expectedLatestClosedOpenTime());
    }

    @Test void assessmentMetricFailureCannotChangeReadiness() {
        var runtime = new MarketLiveRuntimeState(evaluator,
                new ThrowingMarketMeterRegistry("qsp.market.readiness.assessments", Failure.INCREMENT));
        var input = ready();
        var slot = runtime.slot(BTC);
        slot.connection = input.connection();
        slot.state = input.recovery();
        slot.report = input.gapReport();
        slot.reconciliation = input.reconciliation();
        slot.boundary = input.liveBoundary();
        assertEquals(evaluator.assess(input), runtime.assess(BTC));
    }

    @Test void eachMandatoryFactBlocksReady() {
        var base = ready();
        List<MarketReadinessInput> failures = List.of(
                new MarketReadinessInput(BTC, MarketConnectionState.DISCONNECTED, base.recovery(),
                        base.latestClosed(), base.gapReport(), base.reconciliation(), base.liveBoundary(), false),
                new MarketReadinessInput(BTC, base.connection(), MarketRecoveryState.BACKFILLING,
                        base.latestClosed(), base.gapReport(), base.reconciliation(), base.liveBoundary(), false),
                new MarketReadinessInput(BTC, base.connection(), base.recovery(), null,
                        null, base.reconciliation(), null, false),
                new MarketReadinessInput(BTC, base.connection(), base.recovery(), base.latestClosed(),
                        report(List.of(new MissingRange(LATEST.minusSeconds(900), LATEST))),
                        base.reconciliation(), base.liveBoundary(), false),
                new MarketReadinessInput(BTC, base.connection(), base.recovery(), base.latestClosed(),
                        base.gapReport(), null, base.liveBoundary(), false),
                new MarketReadinessInput(BTC, base.connection(), base.recovery(), base.latestClosed(),
                        base.gapReport(), base.reconciliation(), null, false),
                new MarketReadinessInput(BTC, base.connection(), base.recovery(), base.latestClosed(),
                        base.gapReport(), base.reconciliation(), base.liveBoundary(), true));
        for (var input : failures) assertEquals(MarketReadiness.NOT_READY, evaluator.assess(input).readiness());
    }

    @Test void connectedFactsBecomeStaleAsClockMoves() {
        assertEquals(MarketReadiness.READY, evaluator.assess(ready()).readiness());
        clock.advance(Duration.ofMinutes(15));
        var stale = evaluator.assess(ready());
        assertEquals(MarketReadiness.NOT_READY, stale.readiness());
        assertEquals(MarketDataQuality.STALE, stale.dataQuality());
        assertTrue(stale.reasonCodes().contains(MarketReadinessReasonCode.LATEST_CLOSED_STALE));
        assertEquals(clock.now(), stale.assessedAt());
    }

    @Test void conflictWinsAndAllReasonsAreOrdered() {
        var base = ready();
        clock.advance(Duration.ofMinutes(15));
        var input = new MarketReadinessInput(BTC, MarketConnectionState.RECONNECTING,
                MarketRecoveryState.DEGRADED, base.latestClosed(),
                report(List.of(new MissingRange(LATEST.minusSeconds(900), LATEST))),
                new MarketReconciliationResult(MarketReconciliationResult.Status.CONFLICT,
                        LATEST, LATEST.plusSeconds(900), base.latestClosed(), "CONFLICT"), null, false);
        var result = evaluator.assess(input);
        assertEquals(MarketDataQuality.INCONSISTENT, result.dataQuality());
        assertEquals(MarketReadiness.NOT_READY, result.readiness());
        assertEquals(List.of(MarketReadinessReasonCode.STREAM_RECONNECTING,
                MarketReadinessReasonCode.RECOVERY_IN_PROGRESS,
                MarketReadinessReasonCode.LATEST_CLOSED_STALE, MarketReadinessReasonCode.GAP_PRESENT,
                MarketReadinessReasonCode.CLOSED_DATA_CONFLICT,
                MarketReadinessReasonCode.LIVE_BOUNDARY_NOT_ESTABLISHED), result.reasonCodes());
    }

    @Test void boundaryIdentityAndPositionAreChecked() {
        var base = ready();
        assertThrows(IllegalArgumentException.class, () -> new MarketReadinessInput(BTC, base.connection(),
                base.recovery(), base.latestClosed(), base.gapReport(), base.reconciliation(),
                new KlineKey(new MarketSymbol("ETHUSDT"), BTC.interval(), LATEST), false));
        var beyond = new MarketReadinessInput(BTC, base.connection(), base.recovery(),
                base.latestClosed(), base.gapReport(), base.reconciliation(),
                new KlineKey(BTC.symbol(), BTC.interval(), LATEST.plusSeconds(900)), false);
        assertEquals(MarketReadiness.NOT_READY, evaluator.assess(beyond).readiness());
        assertTrue(evaluator.assess(beyond).reasonCodes().contains(MarketReadinessReasonCode.LIVE_BOUNDARY_INVALID));
    }

    @Test void samplesQspClockOnce() {
        AtomicInteger calls = new AtomicInteger();
        var single = new MarketReadinessEvaluator(() -> {
            calls.incrementAndGet();
            return LATEST.plus(Duration.ofMinutes(16));
        }, new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1)));
        single.assess(ready());
        assertEquals(1, calls.get());
    }

    @Test void startupAndConnectionPhasesNeverBecomeReady() {
        var base = ready();
        for (MarketConnectionState connection : MarketConnectionState.values()) {
            for (MarketRecoveryState recovery : MarketRecoveryState.values()) {
                if (connection == MarketConnectionState.CONNECTED && recovery == MarketRecoveryState.READY) continue;
                var input = new MarketReadinessInput(BTC, connection, recovery, base.latestClosed(),
                        base.gapReport(), base.reconciliation(), base.liveBoundary(), false);
                assertEquals(MarketReadiness.NOT_READY, evaluator.assess(input).readiness(),
                        connection + "/" + recovery);
            }
        }
        var empty = evaluator.assess(new MarketReadinessInput(BTC, MarketConnectionState.CONNECTED,
                MarketRecoveryState.READY, null, null, base.reconciliation(), null, false));
        assertEquals(MarketDataQuality.UNKNOWN, empty.dataQuality());
        assertTrue(empty.reasonCodes().contains(MarketReadinessReasonCode.NO_CLOSED_DATA));
    }

    @Test void reconciliationOutcomesAreNonReadyExceptConsistent() {
        var base = ready();
        for (var status : MarketReconciliationResult.Status.values()) {
            var reconciliation = new MarketReconciliationResult(status, LATEST,
                    LATEST.plusSeconds(900), base.latestClosed(), status.name());
            var result = evaluator.assess(new MarketReadinessInput(BTC, base.connection(), base.recovery(),
                    base.latestClosed(), base.gapReport(), reconciliation, base.liveBoundary(), false));
            assertEquals(status == MarketReconciliationResult.Status.CONSISTENT
                    ? MarketReadiness.READY : MarketReadiness.NOT_READY, result.readiness());
            if (status == MarketReconciliationResult.Status.CONFLICT) {
                assertEquals(MarketDataQuality.INCONSISTENT, result.dataQuality());
            }
        }
    }

    @Test void assessmentConstructorRejectsImpossibleReady() {
        assertThrows(IllegalArgumentException.class, () -> new MarketReadinessAssessment(BTC,
                MarketReadiness.READY, MarketDataQuality.STALE,
                List.of(MarketReadinessReasonCode.HEALTHY), LATEST, LATEST,
                false, false, new KlineKey(BTC.symbol(), BTC.interval(), LATEST), clock.now()));
    }
}
