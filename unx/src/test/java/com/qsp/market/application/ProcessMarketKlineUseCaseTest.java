package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.market.domain.*;
import com.qsp.market.api.KlineClosedEvent;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProcessMarketKlineUseCaseTest {
    private static final Instant OPEN = Instant.parse("2026-10-02T00:00:00Z");
    private static final Instant RECEIVED = OPEN.plusSeconds(20);
    private static final String CORRELATION = "00000000-0000-0000-0000-000000000001";

    @Test
    void mapsEveryAtomicRepositoryOutcomeWithoutExtraRead() {
        var cases = List.of(
                new Case(KlineWriteResult.Outcome.INSERTED_OPEN, null, KlineState.OPEN,
                        KlineProcessingAction.INSERTED, KlineProcessingReasonCode.NEW_OPEN_KLINE, true, false),
                new Case(KlineWriteResult.Outcome.UPDATED_OPEN, KlineState.OPEN, KlineState.OPEN,
                        KlineProcessingAction.UPDATED, KlineProcessingReasonCode.OPEN_KLINE_UPDATED, true, false),
                new Case(KlineWriteResult.Outcome.DUPLICATE_OPEN, KlineState.OPEN, KlineState.OPEN,
                        KlineProcessingAction.IGNORED, KlineProcessingReasonCode.DUPLICATE_OPEN, false, false),
                new Case(KlineWriteResult.Outcome.STALE_OPEN, KlineState.OPEN, KlineState.OPEN,
                        KlineProcessingAction.IGNORED, KlineProcessingReasonCode.OUTDATED_OPEN_UPDATE, false, false),
                new Case(KlineWriteResult.Outcome.INSERTED_CLOSED, null, KlineState.CLOSED,
                        KlineProcessingAction.CLOSED, KlineProcessingReasonCode.NEW_CLOSED_KLINE, true, true),
                new Case(KlineWriteResult.Outcome.CLOSED_OPEN, KlineState.OPEN, KlineState.CLOSED,
                        KlineProcessingAction.CLOSED, KlineProcessingReasonCode.OPEN_TO_CLOSED, true, true),
                new Case(KlineWriteResult.Outcome.DUPLICATE_CLOSED, KlineState.CLOSED, KlineState.CLOSED,
                        KlineProcessingAction.IGNORED, KlineProcessingReasonCode.DUPLICATE_CLOSED, false, false),
                new Case(KlineWriteResult.Outcome.OPEN_AFTER_CLOSED, KlineState.CLOSED, KlineState.CLOSED,
                        KlineProcessingAction.IGNORED, KlineProcessingReasonCode.STALE_OPEN_AFTER_CLOSED, false, false),
                new Case(KlineWriteResult.Outcome.CLOSED_CONFLICT, KlineState.CLOSED, KlineState.CLOSED,
                        KlineProcessingAction.REJECTED, KlineProcessingReasonCode.CLOSED_DATA_CONFLICT, false, false));
        for (var test : cases) {
            var repository = new StubRepository();
            var envelope = envelope(test.current == KlineState.CLOSED ? KlineState.CLOSED : KlineState.OPEN);
            repository.result = new KlineWriteResult(envelope.kline().key(), test.previous, test.current, test.outcome);
            {
                var meters = new SimpleMeterRegistry();
                var published = new ArrayList<KlineClosedEvent>();
                var actual = processor(repository, meters, ignored -> false, published)
                        .process(envelope, KlineProcessingPolicy.LIVE);
                assertEquals(test.action, actual.action());
                assertEquals(test.reason, actual.reasonCode());
                assertEquals(test.previous, actual.previousState());
                assertEquals(test.current, actual.currentState());
                assertEquals(envelope.kline().key(), actual.key());
                assertTrue(actual.persisted());
                assertEquals(test.changed, actual.changed());
                assertEquals(test.firstClose, actual.firstCloseTransition());
                assertFalse(actual.closedEventCreated());
                assertTrue(published.isEmpty());
                assertEquals(envelope.source(), actual.source());
                assertEquals(envelope.channel(), actual.channel());
                assertEquals(envelope.receivedAt(), actual.receivedAt());
                assertEquals(envelope.correlationId(), actual.correlationId());
                assertEquals(1, repository.writes);
                assertEquals(0, repository.reads);
                assertSame(envelope.kline(), repository.command.kline());
                assertEquals(1, meters.get("qsp.market.kline.received").counter().count());
                assertEquals(envelope.source(), repository.command.source());
                assertEquals(envelope.receivedAt(), repository.command.receivedAt());
            }
        }
    }

    @Test
    void everyExplicitPolicyUsesSameWritePathWithoutEvent() {
        for (var policy : KlineProcessingPolicy.values()) {
            var repository = new StubRepository();
            var envelope = envelope(KlineState.CLOSED);
            repository.result = new KlineWriteResult(envelope.kline().key(), null, KlineState.CLOSED,
                    KlineWriteResult.Outcome.INSERTED_CLOSED);
            {
                var meters = new SimpleMeterRegistry();
                var result = processor(repository, meters, ignored -> false, new ArrayList<>()).process(envelope, policy);
                assertEquals(policy, result.policy());
                assertTrue(result.firstCloseTransition());
                assertFalse(result.closedEventCreated());
                assertEquals(1, repository.writes);
                assertEquals(1, meters.get("qsp.market.kline.received").counter().count());
            }
        }
    }

    @Test
    void invalidInputAndPersistenceFailureHaveTypedReasons() {
        var repository = new StubRepository();
        {
                var meters = new SimpleMeterRegistry();
            var processor = processor(repository, meters, ignored -> false, new ArrayList<>());
            assertEquals(KlineProcessingReasonCode.INVALID_KLINE,
                    assertThrows(KlineProcessingException.class,
                            () -> processor.process(null, KlineProcessingPolicy.LIVE)).reasonCode());
            assertEquals(KlineProcessingReasonCode.INVALID_KLINE,
                    assertThrows(KlineProcessingException.class,
                            () -> processor.process(envelope(KlineState.OPEN), null)).reasonCode());
            assertEquals(0, repository.writes);
            assertNull(meters.find("qsp.market.kline.received").counter());
            repository.failure = new MarketPersistenceException(new IllegalStateException("database unavailable"));
            var failure = assertThrows(KlineProcessingException.class,
                    () -> processor.process(envelope(KlineState.CLOSED), KlineProcessingPolicy.RECOVERY));
            assertEquals(KlineProcessingReasonCode.PERSISTENCE_FAILED, failure.reasonCode());
            assertSame(repository.failure, failure.getCause());
            assertEquals(1, repository.writes);
            assertEquals(1, meters.get("qsp.market.kline.received").counter().count());
            assertNull(meters.find("qsp.market.kline.processed").counter());
        }
    }

    @Test
    void metricsUseOnlyBoundedPolicyActionAndReasonTags() {
        var repository = new StubRepository();
        var envelope = envelope(KlineState.CLOSED);
        repository.result = new KlineWriteResult(envelope.kline().key(), KlineState.CLOSED,
                KlineState.CLOSED, KlineWriteResult.Outcome.CLOSED_CONFLICT);
        var meters = new SimpleMeterRegistry();
        processor(repository, meters, ignored -> false, new ArrayList<>()).process(envelope, KlineProcessingPolicy.REPLAY);
        assertEquals(1, meters.get("qsp.market.kline.conflicts").counter().count());
        assertEquals(1, meters.get("qsp.market.kline.received").tag("symbol", "BTCUSDT")
                .tag("interval", "1m").counter().count());
        assertEquals(1, meters.get("qsp.market.kline.rejected")
                .tag("reason", "CLOSED_DATA_CONFLICT").counter().count());
        assertEquals(1, meters.get("qsp.market.kline.processed")
                .tag("policy", "REPLAY").tag("action", "REJECTED").counter().count());
        assertEquals(1, meters.get("qsp.market.kline.processing_duration")
                .tag("policy", "REPLAY").timer().count());
        assertTrue(meters.getMeters().stream().flatMap(meter -> meter.getId().getTags().stream())
                .noneMatch(tag -> tag.getValue().contains(CORRELATION)
                        || tag.getKey().equals("openTime") || tag.getKey().equals("correlationId")));
        meters.close();
    }

    @Test
    void receivedCountsNormalizedObservationsBeforeProcessingAndIncludesDuplicates() {
        var repository = new StubRepository();
        var meters = new SimpleMeterRegistry();
        var processor = processor(repository, meters, ignored -> false, new ArrayList<>());
        var open = envelope(KlineState.OPEN);
        repository.result = new KlineWriteResult(open.kline().key(), null, KlineState.OPEN,
                KlineWriteResult.Outcome.INSERTED_OPEN);
        var wsOpen = new MarketKlineEnvelope(open.kline(), open.source(), MarketDataChannel.WEBSOCKET,
                open.receivedAt(), open.correlationId());
        processor.process(wsOpen, KlineProcessingPolicy.LIVE);
        var closed = envelope(KlineState.CLOSED);
        repository.result = new KlineWriteResult(closed.kline().key(), KlineState.OPEN, KlineState.CLOSED,
                KlineWriteResult.Outcome.CLOSED_OPEN);
        var wsClosed = new MarketKlineEnvelope(closed.kline(), closed.source(), MarketDataChannel.WEBSOCKET,
                closed.receivedAt(), closed.correlationId());
        processor.process(wsClosed, KlineProcessingPolicy.LIVE);
        repository.result = new KlineWriteResult(closed.kline().key(), KlineState.CLOSED, KlineState.CLOSED,
                KlineWriteResult.Outcome.DUPLICATE_CLOSED);
        processor.process(closed, KlineProcessingPolicy.RECOVERY);
        processor.process(closed, KlineProcessingPolicy.RECOVERY);
        assertEquals(4, meters.get("qsp.market.kline.received").counter().count());
        assertEquals(4, repository.writes);
        assertEquals(1, meters.get("qsp.market.kline.processed")
                .tag("policy", "LIVE").tag("action", "INSERTED").counter().count());
        assertEquals(2, meters.get("qsp.market.kline.processed")
                .tag("policy", "RECOVERY").tag("action", "IGNORED").counter().count());
    }

    private static MarketKlineEnvelope envelope(KlineState state) {
        var one = BigDecimal.ONE;
        var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"), MarketInterval.ONE_MINUTE,
                OPEN, OPEN.plusSeconds(60), one, one, one, one, one, one, 1, one, one, state, null);
        return new MarketKlineEnvelope(kline, MarketDataSource.BINANCE, MarketDataChannel.REST,
                RECEIVED, CORRELATION);
    }

    @Test
    void allowedFirstLiveClosePublishesMappedEventAndOtherPoliciesCannot() {
        var repository = new StubRepository();
        var envelope = envelope(KlineState.CLOSED);
        repository.result = new KlineWriteResult(envelope.kline().key(), null, KlineState.CLOSED,
                KlineWriteResult.Outcome.INSERTED_CLOSED);
        var published = new ArrayList<KlineClosedEvent>();
        var meters = new SimpleMeterRegistry();
        var processor = processor(repository, meters, ignored -> true, published);
        var live = processor.process(envelope, KlineProcessingPolicy.LIVE);
        assertTrue(live.closedEventCreated());
        assertEquals(1, published.size());
        var event = published.getFirst();
        assertNotNull(event.eventId());
        assertEquals("BTCUSDT", event.symbol());
        assertEquals("1m", event.interval());
        assertEquals(OPEN, event.openTime());
        assertEquals(OPEN.plusSeconds(60), event.closeTime());
        assertEquals(RECEIVED.plusSeconds(70), event.occurredAt());
        assertEquals(UUID.fromString(CORRELATION), event.correlationId());
        for (var policy : List.of(KlineProcessingPolicy.RECOVERY, KlineProcessingPolicy.IMPORT,
                KlineProcessingPolicy.REPLAY)) {
            assertFalse(processor.process(envelope, policy).closedEventCreated());
        }
        assertEquals(1, published.size());
        assertEquals(1, meters.get("qsp.market.kline.closed_events.created").counter().count());
        assertEquals(4, meters.get("qsp.market.kline.received").counter().count());
    }

    @Test
    void gateCannotPromoteDuplicateOrConflictingClose() {
        var repository = new StubRepository();
        var envelope = envelope(KlineState.CLOSED);
        var published = new ArrayList<KlineClosedEvent>();
        var gateCalls = new java.util.concurrent.atomic.AtomicInteger();
        var processor = processor(repository, new SimpleMeterRegistry(), ignored -> {
            gateCalls.incrementAndGet();
            return true;
        }, published);
        for (var outcome : List.of(KlineWriteResult.Outcome.DUPLICATE_CLOSED,
                KlineWriteResult.Outcome.CLOSED_CONFLICT, KlineWriteResult.Outcome.OPEN_AFTER_CLOSED,
                KlineWriteResult.Outcome.INSERTED_OPEN)) {
            var current = outcome == KlineWriteResult.Outcome.INSERTED_OPEN ? KlineState.OPEN : KlineState.CLOSED;
            repository.result = new KlineWriteResult(envelope.kline().key(),
                    outcome == KlineWriteResult.Outcome.INSERTED_OPEN ? null : KlineState.CLOSED, current, outcome);
            assertFalse(processor.process(envelope, KlineProcessingPolicy.LIVE).closedEventCreated());
        }
        assertEquals(0, gateCalls.get());
        assertTrue(published.isEmpty());
    }

    @Test
    void metricRegistrationIncrementAndTimerFailuresPreserveEveryProcessingOutcome() {
        var cases = List.of(
                new FaultCase(KlineWriteResult.Outcome.INSERTED_OPEN, KlineState.OPEN,
                        "qsp.market.kline.received", Failure.REGISTER),
                new FaultCase(KlineWriteResult.Outcome.INSERTED_OPEN, KlineState.OPEN,
                        "qsp.market.kline.received", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.INSERTED_OPEN, KlineState.OPEN,
                        "qsp.market.kline.processed", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.CLOSED_OPEN, KlineState.CLOSED,
                        "qsp.market.kline.closed", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.INSERTED_CLOSED, KlineState.CLOSED,
                        "qsp.market.kline.closed_events.created", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.DUPLICATE_CLOSED, KlineState.CLOSED,
                        "qsp.market.kline.duplicates", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.CLOSED_CONFLICT, KlineState.CLOSED,
                        "qsp.market.kline.conflicts", Failure.INCREMENT),
                new FaultCase(KlineWriteResult.Outcome.INSERTED_OPEN, KlineState.OPEN,
                        "qsp.market.kline.processing_duration", Failure.REGISTER),
                new FaultCase(KlineWriteResult.Outcome.INSERTED_OPEN, KlineState.OPEN,
                        "qsp.market.kline.processing_duration", Failure.RECORD));
        for (var fault : cases) {
            var envelope = envelope(fault.state());
            var baseline = new StubRepository();
            var failing = new StubRepository();
            KlineState previous = switch (fault.outcome()) {
                case CLOSED_OPEN -> KlineState.OPEN;
                case DUPLICATE_CLOSED, CLOSED_CONFLICT -> KlineState.CLOSED;
                default -> null;
            };
            var result = new KlineWriteResult(envelope.kline().key(), previous, fault.state(), fault.outcome());
            baseline.result = result;
            failing.result = result;
            var baselineEvents = new ArrayList<KlineClosedEvent>();
            var failingEvents = new ArrayList<KlineClosedEvent>();
            var expected = processor(baseline, new SimpleMeterRegistry(), ignored -> true, baselineEvents)
                    .process(envelope, KlineProcessingPolicy.LIVE);
            var actual = processor(failing, new ThrowingMarketMeterRegistry(fault.metric(), fault.failure()),
                    ignored -> true, failingEvents).process(envelope, KlineProcessingPolicy.LIVE);
            assertEquals(expected, actual, fault.toString());
            assertEquals(1, baseline.writes);
            assertEquals(1, failing.writes);
            assertEquals(baselineEvents.size(), failingEvents.size(), fault.toString());
        }
    }

    @Test
    void metricFailureCannotMaskOriginalPersistenceFailure() {
        var repository = new StubRepository();
        repository.failure = new MarketPersistenceException(new IllegalStateException("database unavailable"));
        var processor = processor(repository,
                new ThrowingMarketMeterRegistry("qsp.market.kline.rejected", Failure.INCREMENT),
                ignored -> false, new ArrayList<>());
        var thrown = assertThrows(KlineProcessingException.class,
                () -> processor.process(envelope(KlineState.CLOSED), KlineProcessingPolicy.LIVE));
        assertEquals(KlineProcessingReasonCode.PERSISTENCE_FAILED, thrown.reasonCode());
        assertSame(repository.failure, thrown.getCause());
    }

    private record FaultCase(KlineWriteResult.Outcome outcome, KlineState state,
            String metric, Failure failure) { }

    private static ProcessMarketKlineUseCase processor(StubRepository repository, SimpleMeterRegistry meters,
            LiveClosedEventGate gate, List<KlineClosedEvent> published) {
        return new ProcessMarketKlineUseCase(repository, meters, gate, event -> published.add((KlineClosedEvent) event),
                () -> RECEIVED.plusSeconds(70));
    }

    private record Case(KlineWriteResult.Outcome outcome, KlineState previous, KlineState current,
            KlineProcessingAction action, KlineProcessingReasonCode reason, boolean changed, boolean firstClose) { }

    private static final class StubRepository implements MarketKlineRepository {
        KlineWriteResult result;
        RuntimeException failure;
        MarketKlineWrite command;
        int writes;
        int reads;

        @Override public KlineWriteResult write(MarketKlineWrite value) {
            writes++;
            command = value;
            if (failure != null) throw failure;
            return result;
        }
        @Override public Optional<MarketKline> findByKey(KlineKey key) { reads++; return Optional.empty(); }
        @Override public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
            reads++; return Optional.empty();
        }
        @Override public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
                Instant from, Instant to, Instant after, int limit) { reads++; return List.of(); }
    }
}
