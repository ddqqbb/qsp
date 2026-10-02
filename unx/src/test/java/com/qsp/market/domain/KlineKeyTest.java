package com.qsp.market.domain;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KlineKeyTest {

    @Test
    void naturalIdentityHasExactlySymbolIntervalAndOpenTime() {
        Instant open = Instant.parse("2026-10-02T12:00:00Z");
        KlineKey key = new KlineKey(new MarketSymbol("BTCUSDT"), MarketInterval.FIFTEEN_MINUTES, open);
        assertEquals(key, new KlineKey(new MarketSymbol("btcusdt"), MarketInterval.FIFTEEN_MINUTES, open));
        assertEquals(key.hashCode(), new KlineKey(new MarketSymbol("btcusdt"), MarketInterval.FIFTEEN_MINUTES, open).hashCode());
        assertNotEquals(key, new KlineKey(new MarketSymbol("ETHUSDT"), MarketInterval.FIFTEEN_MINUTES, open));
        assertNotEquals(key, new KlineKey(new MarketSymbol("BTCUSDT"), MarketInterval.ONE_HOUR, open));
        assertNotEquals(key, new KlineKey(new MarketSymbol("BTCUSDT"), MarketInterval.FIFTEEN_MINUTES, open.plusSeconds(900)));
        UUID unrelatedStorageId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals(key, new KlineKey(key.symbol(), key.interval(), key.openTime()));
        assertNotEquals(unrelatedStorageId, key);
    }

    @Test
    void rejectsNullParts() {
        Instant open = Instant.parse("2026-10-02T12:00:00Z");
        MarketSymbol symbol = new MarketSymbol("BTCUSDT");
        assertThrows(NullPointerException.class, () -> new KlineKey(null, MarketInterval.FIFTEEN_MINUTES, open));
        assertThrows(NullPointerException.class, () -> new KlineKey(symbol, null, open));
        assertThrows(NullPointerException.class, () -> new KlineKey(symbol, MarketInterval.FIFTEEN_MINUTES, null));
    }
}
