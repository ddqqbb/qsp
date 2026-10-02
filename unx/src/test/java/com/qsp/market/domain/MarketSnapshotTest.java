package com.qsp.market.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MarketSnapshotTest {

    private static final Instant OPEN = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant CLOSE = Instant.parse("2026-01-01T00:15:00Z");
    private static final MarketSymbol SYMBOL = new MarketSymbol("BTCUSDT");
    private static final MarketInterval INTERVAL = MarketInterval.FIFTEEN_MINUTES;

    @Test
    void acceptsClosedFactAtOrBeforeExplicitEvaluationTime() {
        MarketKline kline = kline(KlineState.CLOSED);
        MarketSnapshot snapshot = new MarketSnapshot(SYMBOL, INTERVAL, CLOSE, kline);
        assertEquals(CLOSE, snapshot.asOf());
        assertEquals(kline, snapshot.latestClosedKline());
        assertEquals(4, MarketSnapshot.class.getRecordComponents().length);
    }

    @Test
    void rejectsOpenFactAndLookAhead() {
        assertThrows(IllegalArgumentException.class,
                () -> new MarketSnapshot(SYMBOL, INTERVAL, CLOSE, kline(KlineState.OPEN)));
        assertThrows(IllegalArgumentException.class,
                () -> new MarketSnapshot(SYMBOL, INTERVAL, CLOSE.minusNanos(1), kline(KlineState.CLOSED)));
        assertThrows(IllegalArgumentException.class,
                () -> new MarketSnapshot(new MarketSymbol("ETHUSDT"), INTERVAL, CLOSE, kline(KlineState.CLOSED)));
        assertThrows(IllegalArgumentException.class,
                () -> new MarketSnapshot(SYMBOL, INTERVAL, CLOSE,
                        kline(KlineState.CLOSED, CLOSE.plusSeconds(1))));
    }

    private static MarketKline kline(KlineState state) {
        return kline(state, CLOSE);
    }

    private static MarketKline kline(KlineState state, Instant sourceEventTime) {
        return new MarketKline(UUID.randomUUID(), SYMBOL, INTERVAL, OPEN, CLOSE,
                BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, state, sourceEventTime);
    }
}
