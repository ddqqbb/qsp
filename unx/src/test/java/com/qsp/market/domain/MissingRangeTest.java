package com.qsp.market.domain;

import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MissingRangeTest {
    @Test
    void enforcesNonEmptyHalfOpenBounds() {
        Instant from = Instant.parse("2026-10-02T12:15:00Z");
        Instant to = Instant.parse("2026-10-02T12:30:00Z");
        assertEquals(from, new MissingRange(from, to).fromInclusive());
        assertEquals(to, new MissingRange(from, to).toExclusive());
        assertThrows(IllegalArgumentException.class, () -> new MissingRange(from, from));
        assertThrows(IllegalArgumentException.class, () -> new MissingRange(to, from));
        assertThrows(NullPointerException.class, () -> new MissingRange(null, to));
    }
}
