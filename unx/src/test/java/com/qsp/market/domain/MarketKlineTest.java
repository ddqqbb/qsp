package com.qsp.market.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketKlineTest {

    @Test
    void constructsOpenAndClosedWithoutConflatingStorageAndNaturalIdentity() {
        Fixture fixture = new Fixture();
        MarketKline open = fixture.build();
        fixture.state = KlineState.CLOSED;
        fixture.id = UUID.fromString("00000000-0000-0000-0000-000000000002");
        fixture.sourceEventTime = null;
        MarketKline closed = fixture.build();
        assertEquals(KlineState.OPEN, open.state());
        assertEquals(KlineState.CLOSED, closed.state());
        assertEquals(open.key(), closed.key());
        assertNull(closed.sourceEventTime());
        assertEquals(Instant.parse("2026-10-02T12:15:00Z"), closed.closeTime());
    }

    @Test
    void retainsHighPrecisionAndComparesDecimalValuesNumerically() {
        Fixture fixture = new Fixture();
        fixture.openPrice = new BigDecimal("1.0000000000000000000000000000000000001");
        fixture.highPrice = new BigDecimal("1.00000000000000000000000000000000000010");
        fixture.lowPrice = new BigDecimal("1.000000000000000000000000000000000000100");
        fixture.closePrice = new BigDecimal("1.0000000000000000000000000000000000001");
        fixture.baseVolume = new BigDecimal("123456789.123456789123456789123456789");
        fixture.takerBuyBaseVolume = new BigDecimal("123456789.1234567891234567891234567890");
        MarketKline kline = fixture.build();
        assertEquals(fixture.openPrice, kline.openPrice());
        assertEquals(fixture.highPrice, kline.highPrice());
        assertEquals(fixture.lowPrice, kline.lowPrice());
        assertEquals(fixture.closePrice, kline.closePrice());
        assertEquals(fixture.baseVolume, kline.baseVolume());
        assertEquals(fixture.takerBuyBaseVolume, kline.takerBuyBaseVolume());
    }

    @Test
    void rejectsInvalidTimeOhlcAndVolumeFacts() {
        invalid(f -> f.openTime = f.closeTime);
        invalid(f -> f.openTime = f.closeTime.plusSeconds(1));
        invalid(f -> f.openPrice = BigDecimal.ZERO);
        invalid(f -> f.highPrice = BigDecimal.ZERO);
        invalid(f -> f.lowPrice = BigDecimal.ZERO);
        invalid(f -> f.closePrice = BigDecimal.ZERO);
        invalid(f -> f.openPrice = new BigDecimal("-1"));
        invalid(f -> f.highPrice = new BigDecimal("-1"));
        invalid(f -> f.lowPrice = new BigDecimal("-1"));
        invalid(f -> f.closePrice = new BigDecimal("-1"));
        invalid(f -> f.highPrice = new BigDecimal("9"));
        invalid(f -> { f.highPrice = new BigDecimal("10"); f.closePrice = new BigDecimal("11"); });
        invalid(f -> f.lowPrice = new BigDecimal("11"));
        invalid(f -> { f.lowPrice = new BigDecimal("10"); f.closePrice = new BigDecimal("9"); });
        invalid(f -> f.baseVolume = new BigDecimal("-0.1"));
        invalid(f -> f.quoteVolume = new BigDecimal("-0.1"));
        invalid(f -> f.tradeCount = -1);
        invalid(f -> f.takerBuyBaseVolume = new BigDecimal("-0.1"));
        invalid(f -> f.takerBuyQuoteVolume = new BigDecimal("-0.1"));
        invalid(f -> f.takerBuyBaseVolume = new BigDecimal("11"));
    }

    @Test
    void rejectsMissingRequiredFacts() {
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.id = null; f.build(); });
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.symbol = null; f.build(); });
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.interval = null; f.build(); });
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.openTime = null; f.build(); });
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.closeTime = null; f.build(); });
        assertThrows(NullPointerException.class, () -> { Fixture f = new Fixture(); f.state = null; f.build(); });
    }

    private static void invalid(Consumer<Fixture> mutation) {
        Fixture fixture = new Fixture();
        mutation.accept(fixture);
        assertThrows(IllegalArgumentException.class, fixture::build);
    }

    private static final class Fixture {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        MarketSymbol symbol = new MarketSymbol("BTCUSDT");
        MarketInterval interval = MarketInterval.FIFTEEN_MINUTES;
        Instant openTime = Instant.parse("2026-10-02T12:00:00Z");
        Instant closeTime = Instant.parse("2026-10-02T12:15:00Z");
        BigDecimal openPrice = new BigDecimal("10");
        BigDecimal highPrice = new BigDecimal("11");
        BigDecimal lowPrice = new BigDecimal("9");
        BigDecimal closePrice = new BigDecimal("10");
        BigDecimal baseVolume = new BigDecimal("10");
        BigDecimal quoteVolume = new BigDecimal("100");
        long tradeCount = 1;
        BigDecimal takerBuyBaseVolume = new BigDecimal("5");
        BigDecimal takerBuyQuoteVolume = new BigDecimal("50");
        KlineState state = KlineState.OPEN;
        Instant sourceEventTime = Instant.parse("2026-10-02T12:14:59Z");

        MarketKline build() {
            return new MarketKline(id, symbol, interval, openTime, closeTime, openPrice, highPrice,
                    lowPrice, closePrice, baseVolume, quoteVolume, tradeCount, takerBuyBaseVolume,
                    takerBuyQuoteVolume, state, sourceEventTime);
        }
    }
}
