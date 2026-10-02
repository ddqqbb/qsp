package com.qsp.market.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MarketContractsTest {

    private static final Instant OPEN = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant CLOSE = Instant.parse("2026-01-01T00:15:00Z");

    @Test
    void formalStateSetsAreExactAndIndependent() {
        assertEquals(List.of("DISCONNECTED", "CONNECTING", "CONNECTED", "RECONNECTING", "FAILED"),
                names(MarketConnectionState.values()));
        assertEquals(List.of("UNKNOWN", "HEALTHY", "STALE", "GAP_DETECTED", "RECOVERING", "INCONSISTENT"),
                names(MarketDataQuality.values()));
        assertEquals(List.of("NOT_READY", "READY", "DEGRADED"), names(MarketReadiness.values()));
        assertEquals(List.of("OPEN", "CLOSED"), names(MarketKlineState.values()));
        MarketStatusView connectedNotReady = new MarketStatusView("BTCUSDT", "15m",
                MarketConnectionState.CONNECTED, MarketDataQuality.GAP_DETECTED,
                MarketReadiness.NOT_READY, null, null, null, null);
        assertEquals(MarketReadiness.NOT_READY, connectedNotReady.readiness());
    }

    @Test
    void publicKlineViewPreservesExactDecimalsAndInstants() {
        BigDecimal exact = new BigDecimal("1.000000000000000000123456789");
        MarketKlineView view = new MarketKlineView("BTCUSDT", "15m", OPEN, CLOSE,
                exact, exact, exact, exact, BigDecimal.ZERO, BigDecimal.ZERO, 0,
                BigDecimal.ZERO, BigDecimal.ZERO, MarketKlineState.CLOSED, CLOSE);
        assertEquals(exact, view.closePrice());
        assertEquals(CLOSE, view.sourceEventTime());
    }

    @Test
    void boundedHalfOpenQueryAndImmutablePage() {
        ClosedKlineQuery query = new ClosedKlineQuery("BTCUSDT", "15m", OPEN, CLOSE, 200, "opaque");
        assertEquals(OPEN, query.fromInclusive());
        assertEquals(CLOSE, query.toExclusive());
        assertEquals("opaque", query.cursor());
        assertThrows(IllegalArgumentException.class,
                () -> new ClosedKlineQuery("BTCUSDT", "15m", CLOSE, OPEN, 1, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ClosedKlineQuery("BTCUSDT", "15m", OPEN, CLOSE, 201, null));
        ArrayList<MarketKlineView> items = new ArrayList<>();
        ClosedKlinePage page = new ClosedKlinePage(items, null);
        items.clear();
        assertThrows(UnsupportedOperationException.class, () -> page.items().add(null));
    }

    @Test
    void statusTimeDimensionsAndEventTimeAreSeparate() {
        Instant received = CLOSE.plusSeconds(3);
        Instant checked = CLOSE.plusSeconds(5);
        MarketStatusView status = new MarketStatusView("BTCUSDT", "15m",
                MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY, MarketReadiness.READY,
                OPEN, CLOSE, received, checked);
        assertEquals(CLOSE, status.latestClosedKlineCloseTime());
        assertEquals(received, status.lastMessageReceivedAt());
        assertEquals(checked, status.lastCheckedAt());
        KlineClosedEvent event = new KlineClosedEvent(UUID.randomUUID(), "BTCUSDT", "15m",
                OPEN, CLOSE, received, UUID.randomUUID());
        assertEquals(CLOSE, event.closeTime());
        assertEquals(received, event.occurredAt());
        assertEquals(7, KlineClosedEvent.class.getRecordComponents().length);
    }

    private static List<String> names(Enum<?>[] values) {
        return java.util.Arrays.stream(values).map(Enum::name).toList();
    }
}
