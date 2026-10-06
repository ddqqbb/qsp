package com.qsp.market.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qsp.market.domain.KlineState;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MarketKlineFixtureTest {
    @Test void sameFactsProduceSameIdentityAndExactValues() {
        var at = Instant.parse("2026-10-02T00:00:00Z");
        var id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        var first = MarketKlineFixture.btcOneMinute(id, at, new BigDecimal("1.2500"), KlineState.CLOSED);
        var second = MarketKlineFixture.btcOneMinute(id, at, new BigDecimal("1.2500"), KlineState.CLOSED);
        assertEquals(first.id(), second.id());
        assertEquals(first.openTime(), second.openTime());
        assertEquals(new BigDecimal("1.2500"), first.baseVolume());
        assertEquals(at.plusSeconds(60), first.closeTime());
    }
}
