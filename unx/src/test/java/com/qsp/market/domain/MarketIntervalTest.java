package com.qsp.market.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketIntervalTest {

    @Test
    void supportsExactlyTheRequiredStableValuesAndDurations() {
        Map<String, Duration> expected = Map.of(
                "1m", Duration.ofMinutes(1),
                "5m", Duration.ofMinutes(5),
                "15m", Duration.ofMinutes(15),
                "30m", Duration.ofMinutes(30),
                "1h", Duration.ofHours(1),
                "4h", Duration.ofHours(4),
                "1d", Duration.ofDays(1));
        assertEquals(expected.size(), MarketInterval.values().length);
        Instant open = Instant.parse("2026-10-02T00:00:00Z");
        expected.forEach((value, duration) -> {
            MarketInterval interval = MarketInterval.fromExternalValue(value);
            assertEquals(value, interval.externalValue());
            assertEquals(duration, interval.duration());
            assertEquals(open.plus(duration), interval.nextOpenTime(open));
        });
    }

    @Test
    void unsupportedValuesNeverDefaultToFifteenMinutes() {
        assertThrows(NullPointerException.class, () -> MarketInterval.fromExternalValue(null));
        for (String value : new String[] {"", "15M", "2m", "15m ", "1w"}) {
            assertThrows(IllegalArgumentException.class, () -> MarketInterval.fromExternalValue(value));
        }
        assertThrows(NullPointerException.class, () -> MarketInterval.FIFTEEN_MINUTES.nextOpenTime(null));
    }
}
