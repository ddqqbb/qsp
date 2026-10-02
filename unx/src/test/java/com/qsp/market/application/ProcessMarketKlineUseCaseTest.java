package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.market.domain.*;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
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
                var actual = new ProcessMarketKlineUseCase(repository, meters).process(envelope, KlineProcessingPolicy.LIVE);
                assertEquals(test.action, actual.action());
                assertEquals(test.reason, actual.reasonCode());
                assertEquals(test.previous, actual.previousState());
                assertEquals(test.current, actual.currentState());
                assertEquals(envelope.kline().key(), actual.key());
                assertTrue(actual.persisted());
                assertEquals(test.changed, actual.changed());
                assertEquals(test.firstClose, actual.firstCloseTransition());
                assertFalse(actual.closedEventCreated());
                assertEquals(envelope.source(), actual.source());
                assertEquals(envelope.channel(), actual.channel());
                assertEquals(envelope.receivedAt(), actual.receivedAt());
                assertEquals(envelope.correlationId(), actual.correlationId());
                assertEquals(1, repository.writes);
                assertEquals(0, repository.reads);
                assertSame(envelope.kline(), repository.command.kline());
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
                var result = new ProcessMarketKlineUseCase(repository, meters).process(envelope, policy);
                assertEquals(policy, result.policy());
                assertTrue(result.firstCloseTransition());
                assertFalse(result.closedEventCreated());
                assertEquals(1, repository.writes);
            }
        }
    }

    @Test
    void invalidInputAndPersistenceFailureHaveTypedReasons() {
        var repository = new StubRepository();
        {
                var meters = new SimpleMeterRegistry();
            var processor = new ProcessMarketKlineUseCase(repository, meters);
            assertEquals(KlineProcessingReasonCode.INVALID_KLINE,
                    assertThrows(KlineProcessingException.class,
                            () -> processor.process(null, KlineProcessingPolicy.LIVE)).reasonCode());
            assertEquals(KlineProcessingReasonCode.INVALID_KLINE,
                    assertThrows(KlineProcessingException.class,
                            () -> processor.process(envelope(KlineState.OPEN), null)).reasonCode());
            assertEquals(0, repository.writes);
            repository.failure = new MarketPersistenceException(new IllegalStateException("database unavailable"));
            var failure = assertThrows(KlineProcessingException.class,
                    () -> processor.process(envelope(KlineState.CLOSED), KlineProcessingPolicy.RECOVERY));
            assertEquals(KlineProcessingReasonCode.PERSISTENCE_FAILED, failure.reasonCode());
            assertSame(repository.failure, failure.getCause());
            assertEquals(1, repository.writes);
        }
    }

    @Test
    void metricsUseOnlyBoundedPolicyActionAndReasonTags() {
        var repository = new StubRepository();
        var envelope = envelope(KlineState.CLOSED);
        repository.result = new KlineWriteResult(envelope.kline().key(), KlineState.CLOSED,
                KlineState.CLOSED, KlineWriteResult.Outcome.CLOSED_CONFLICT);
        var meters = new SimpleMeterRegistry();
        new ProcessMarketKlineUseCase(repository, meters).process(envelope, KlineProcessingPolicy.REPLAY);
        assertEquals(1, meters.get("qsp.market.kline.conflicts").counter().count());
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

    private static MarketKlineEnvelope envelope(KlineState state) {
        var one = BigDecimal.ONE;
        var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"), MarketInterval.ONE_MINUTE,
                OPEN, OPEN.plusSeconds(60), one, one, one, one, one, one, 1, one, one, state, null);
        return new MarketKlineEnvelope(kline, MarketDataSource.BINANCE, MarketDataChannel.REST,
                RECEIVED, CORRELATION);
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
