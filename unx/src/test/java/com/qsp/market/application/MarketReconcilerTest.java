package com.qsp.market.application;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.market.domain.*;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class MarketReconcilerTest {
    private static final MarketSubscription BTC = new MarketSubscription(new MarketSymbol("BTCUSDT"),
            MarketInterval.FIFTEEN_MINUTES);
    private static final Instant BASE = Instant.parse("2026-10-02T12:00:00Z");
    private final MemoryRepository db = new MemoryRepository();
    private final MutableTestQspClock clock = new MutableTestQspClock(BASE.plusSeconds(3600));
    private final AtomicInteger events = new AtomicInteger();

    @Test void comparesFourFactsIgnoringProcessingMetadataAndDecimalScale() {
        List<MarketKline> rest = bars();
        for (MarketKline fact : rest) db.rows.put(fact.key(), fact);
        List<MarketKline> reidentified = rest.stream().map(fact -> candle(fact.openTime(),
                new BigDecimal("101.00"), UUID.randomUUID())).toList();
        var outcome = reconciler((s, i, from, to, limit) -> reidentified).reconcile(BTC,
                BASE.plusSeconds(3600), clock.now().plusSeconds(120));
        assertEquals(MarketReconciliationResult.Status.CONSISTENT, outcome.status());
        assertEquals(4, db.rows.size());
        assertEquals(0, events.get());
    }

    @Test void differentClosedFactIsConflictWithoutOverwrite() {
        List<MarketKline> rest = bars();
        for (MarketKline fact : rest) db.rows.put(fact.key(), fact);
        MarketKline changed = candle(rest.get(1).openTime(), new BigDecimal("102"), UUID.randomUUID());
        List<MarketKline> response = new ArrayList<>(rest);
        response.set(1, changed);
        var result = reconciler((s, i, from, to, limit) -> response).reconcile(BTC,
                BASE.plusSeconds(3600), clock.now().plusSeconds(120));
        assertEquals(MarketReconciliationResult.Status.CONFLICT, result.status());
        assertEquals(changed.key(), result.evidenceKey());
        assertEquals(0, db.rows.get(changed.key()).closePrice().compareTo(new BigDecimal("101")));
    }

    @Test void missingLocalFactUsesRecoveryProcessorWithoutEvent() {
        List<MarketKline> rest = bars();
        for (MarketKline fact : rest.subList(0, 3)) db.rows.put(fact.key(), fact);
        var result = reconciler((s, i, from, to, limit) -> rest).reconcile(BTC,
                BASE.plusSeconds(3600), clock.now().plusSeconds(120));
        assertEquals(MarketReconciliationResult.Status.CONSISTENT, result.status());
        assertEquals(4, db.rows.size());
        assertEquals(0, events.get());
    }

    @Test void missingRestFactCannotDeclareSuccess() {
        List<MarketKline> rest = bars();
        for (MarketKline fact : rest) db.rows.put(fact.key(), fact);
        var result = reconciler((s, i, from, to, limit) -> rest.subList(1, 4))
                .reconcile(BTC, BASE.plusSeconds(3600), clock.now().plusSeconds(120));
        assertEquals(MarketReconciliationResult.Status.INCOMPLETE, result.status());
        assertEquals(rest.getFirst().key(), result.evidenceKey());
    }

    @Test void malformedOverlapCannotPersistOrEnableReconciliation() {
        MarketKline unaligned = candle(BASE.plusSeconds(1), new BigDecimal("101"), UUID.randomUUID());
        var result = reconciler((s, i, from, to, limit) -> List.of(unaligned)).reconcile(BTC,
                BASE.plusSeconds(3600), clock.now().plusSeconds(120));
        assertEquals(MarketReconciliationResult.Status.FAILED, result.status());
        assertTrue(db.rows.isEmpty());
    }

    private MarketReconciler reconciler(MarketHistoryGateway history) {
        var processor = new ProcessMarketKlineUseCase(db, new SimpleMeterRegistry(), ignored -> true,
                ignored -> events.incrementAndGet(), clock);
        return new MarketReconciler(history, db, processor, clock, 4);
    }

    private static List<MarketKline> bars() {
        return List.of(candle(BASE, new BigDecimal("101"), UUID.randomUUID()),
                candle(BASE.plusSeconds(900), new BigDecimal("101"), UUID.randomUUID()),
                candle(BASE.plusSeconds(1800), new BigDecimal("101"), UUID.randomUUID()),
                candle(BASE.plusSeconds(2700), new BigDecimal("101"), UUID.randomUUID()));
    }

    private static MarketKline candle(Instant open, BigDecimal close, UUID id) {
        return new MarketKline(id, BTC.symbol(), BTC.interval(), open, open.plusSeconds(900).minusMillis(1),
                new BigDecimal("100"), new BigDecimal("110"), new BigDecimal("90"), close,
                new BigDecimal("2"), new BigDecimal("200"), 3,
                new BigDecimal("1"), new BigDecimal("100"), KlineState.CLOSED, open.plusSeconds(900));
    }

    private static final class MemoryRepository implements MarketKlineRepository {
        final Map<KlineKey, MarketKline> rows = new HashMap<>();
        @Override public Optional<MarketKline> findByKey(KlineKey key) { return Optional.ofNullable(rows.get(key)); }
        @Override public KlineWriteResult write(MarketKlineWrite command) {
            MarketKline fact = command.kline();
            MarketKline old = rows.putIfAbsent(fact.key(), fact);
            return new KlineWriteResult(fact.key(), old == null ? null : old.state(), KlineState.CLOSED,
                    old == null ? KlineWriteResult.Outcome.INSERTED_CLOSED
                            : ClosedKlineFacts.same(old, fact) ? KlineWriteResult.Outcome.DUPLICATE_CLOSED
                            : KlineWriteResult.Outcome.CLOSED_CONFLICT);
        }
        @Override public Optional<MarketKline> latestClosed(MarketSymbol symbol, MarketInterval interval) {
            return rows.values().stream().max(java.util.Comparator.comparing(MarketKline::openTime));
        }
        @Override public List<MarketKline> closedRange(MarketSymbol symbol, MarketInterval interval,
                Instant from, Instant to, Instant after, int limit) {
            return rows.values().stream().filter(row -> !row.openTime().isBefore(from) && row.openTime().isBefore(to)
                    && (after == null || row.openTime().isAfter(after)))
                    .sorted(java.util.Comparator.comparing(MarketKline::openTime)).limit(limit).toList();
        }
    }
}
