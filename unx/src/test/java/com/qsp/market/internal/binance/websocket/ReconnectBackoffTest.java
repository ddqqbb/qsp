package com.qsp.market.internal.binance.websocket;

import java.time.Duration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReconnectBackoffTest {
    @Test
    void exponentialBaseCapsWithoutOverflow() {
        var policy = new ReconnectBackoff(Duration.ofSeconds(1), Duration.ofSeconds(5), 0, () -> 0.5);
        assertEquals(Duration.ofSeconds(1), policy.baseDelay(1));
        assertEquals(Duration.ofSeconds(2), policy.baseDelay(2));
        assertEquals(Duration.ofSeconds(4), policy.baseDelay(3));
        assertEquals(Duration.ofSeconds(5), policy.baseDelay(4));
        assertEquals(Duration.ofSeconds(5), policy.baseDelay(Integer.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> policy.baseDelay(0));
    }

    @Test
    void deterministicJitterStaysWithinConfiguredBounds() {
        var low = new ReconnectBackoff(Duration.ofSeconds(1), Duration.ofSeconds(30), 0.1, () -> 0);
        var high = new ReconnectBackoff(Duration.ofSeconds(1), Duration.ofSeconds(30), 0.1,
                () -> Math.nextDown(1.0));
        assertEquals(Duration.ofSeconds(1), low.delay(1));
        assertEquals(Duration.ofMillis(1800), low.delay(2));
        assertTrue(high.delay(2).compareTo(Duration.ofMillis(2200)) <= 0);
        assertEquals(Duration.ofSeconds(30), high.delay(100));
        assertTrue(low.delay(100).compareTo(Duration.ZERO) > 0);
    }
}
