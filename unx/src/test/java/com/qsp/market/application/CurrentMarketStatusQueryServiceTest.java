package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CurrentMarketStatusQueryServiceTest {
    private static final MarketSubscription SCOPE = new MarketSubscription(new MarketSymbol("BTCUSDT"),
            MarketInterval.FIFTEEN_MINUTES);
    private static final Instant OPEN = Instant.parse("2026-10-03T12:00:00Z");
    private final MutableTestQspClock clock = new MutableTestQspClock(OPEN.plusSeconds(960));
    private final FakeRepository repository = new FakeRepository();
    private final MarketLiveRuntimeState runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(clock,
            new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))));
    private final CurrentMarketStatusQueryService service = new CurrentMarketStatusQueryService(repository,
            runtime, new MarketReadinessEvaluator(clock,
                    new MarketFreshnessEvaluator(clock, Duration.ofMinutes(1))),
            new MarketSubscriptionCatalog(List.of("BTCUSDT"), List.of("15m")));

    @Test void emptyStatusIsReadOnlyAndNotReady() {
        var status = service.status("BTCUSDT", "15m").orElseThrow();
        assertEquals(MarketReadiness.NOT_READY, status.readiness());
        assertTrue(status.reasonCodes().contains("NO_CLOSED_DATA"));
        assertNull(status.latestClosedKlineOpenTime());
        assertEquals(MarketConnectionState.DISCONNECTED, status.connectionState());
        assertNull(status.lastMessageReceivedAt());
        assertEquals(1, repository.reads);
        assertEquals(0, repository.writes);
        assertEquals(MarketRecoveryState.STARTING, runtime.snapshot(SCOPE).recovery());
    }

    @Test void readyFactsBecomeStaleOnNextReadWithoutRuntimeMutation() {
        var kline = closed();
        repository.latest = kline;
        var slot = runtime.slot(SCOPE);
        slot.connection = MarketConnectionState.CONNECTED;
        slot.state = MarketRecoveryState.READY;
        slot.boundary = kline.key();
        slot.report = new MarketGapReport(SCOPE.symbol(), SCOPE.interval(), List.of(), OPEN, OPEN,
                FreshnessStatus.FRESH, clock.now());
        slot.reconciliation = new MarketReconciliationResult(MarketReconciliationResult.Status.CONSISTENT,
                OPEN, OPEN.plusSeconds(900), null, null);
        slot.lastMessageReceivedAt = OPEN.plusSeconds(900);
        var ready = service.status("BTCUSDT", "15m").orElseThrow();
        assertEquals(MarketReadiness.READY, ready.readiness());
        assertEquals(List.of("HEALTHY"), ready.reasonCodes());
        assertEquals(OPEN.plusSeconds(900), ready.lastMessageReceivedAt());
        clock.advance(Duration.ofMinutes(15));
        var stale = service.status("BTCUSDT", "15m").orElseThrow();
        assertEquals(MarketReadiness.NOT_READY, stale.readiness());
        assertEquals(MarketDataQuality.STALE, stale.dataQuality());
        assertTrue(stale.reasonCodes().contains("LATEST_CLOSED_STALE"));
        assertTrue(stale.lastCheckedAt().isAfter(ready.lastCheckedAt()));
        assertEquals(MarketRecoveryState.READY, runtime.snapshot(SCOPE).recovery());
        assertEquals(kline.key(), runtime.snapshot(SCOPE).boundary());
        assertEquals(2, repository.reads);
        assertEquals(0, repository.writes);
    }

    @Test void unsupportedScopeNeverTouchesRepository() {
        assertTrue(service.status("ETHUSDT", "15m").isEmpty());
        assertEquals(0, repository.reads);
    }

    @Test void repeatedStatusReadsDoNotRecordGapDetection() {
        var meters = new SimpleMeterRegistry();
        var counter = meters.counter("qsp.market.gap.detected", "symbol", "BTCUSDT", "interval", "15m");
        counter.increment();
        assertTrue(service.status("BTCUSDT", "15m").isPresent());
        assertTrue(service.status("BTCUSDT", "15m").isPresent());
        assertEquals(1, counter.count());
        assertEquals(0, repository.writes);
        meters.close();
    }

    private static MarketKline closed() {
        BigDecimal one = new BigDecimal("1.000000");
        return new MarketKline(UUID.randomUUID(), SCOPE.symbol(), SCOPE.interval(), OPEN,
                OPEN.plusSeconds(900), one, one, one, one, one, one, 1, one, one,
                KlineState.CLOSED, OPEN.plusSeconds(900));
    }

    private static final class FakeRepository implements MarketKlineRepository {
        MarketKline latest;
        int reads;
        int writes;
        @Override public Optional<MarketKline> findByKey(KlineKey key) { throw new AssertionError("GET findByKey"); }
        @Override public KlineWriteResult write(MarketKlineWrite command) {
            writes++;
            throw new AssertionError("GET write");
        }
        @Override public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
            reads++;
            return Optional.ofNullable(latest);
        }
        @Override public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
                Instant fromInclusive, Instant toExclusive, Instant afterOpenTime, int limit) {
            throw new AssertionError("GET closedRange");
        }
    }
}
