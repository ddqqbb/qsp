package com.qsp.market.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketSymbolTest {

    @Test
    void canonicalizesWithoutRestrictingTheDomainToBtcusdt() {
        assertEquals(new MarketSymbol("BTCUSDT"), new MarketSymbol("btcusdt"));
        assertEquals("BTCUSDT", new MarketSymbol("btcusdt").value());
        assertNotEquals(new MarketSymbol("BTCUSDT"), new MarketSymbol("ETHUSDT"));
    }

    @Test
    void rejectsMissingWhitespaceIllegalAndOverlongValues() {
        assertThrows(NullPointerException.class, () -> new MarketSymbol(null));
        for (String value : new String[] {"", "  ", "BTC USDT", "BTC\tUSDT", "BTC-USDT", "BTC/USDT", "éth", "ß", "A".repeat(33)}) {
            assertThrows(IllegalArgumentException.class, () -> new MarketSymbol(value), value);
        }
        assertEquals(32, new MarketSymbol("A".repeat(32)).value().length());
    }
}
