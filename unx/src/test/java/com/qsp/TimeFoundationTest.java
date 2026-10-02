package com.qsp;

import com.qsp.common.time.MutableTestQspClock;
import com.qsp.common.time.QspClock;
import com.qsp.infrastructure.time.SystemQspClock;
import java.time.Clock;
import java.time.Instant;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class TimeFoundationTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void springExposesOneAuthoritativeProductionClock() {
        var clocks = context.getBeansOfType(QspClock.class);
        assertEquals(1, clocks.size());
        assertInstanceOf(SystemQspClock.class, clocks.values().iterator().next());
        assertTrue(context.getBeansOfType(MutableTestQspClock.class).isEmpty());
    }

    @Test
    void productionClockReadsUtcSystemInstant() {
        QspClock clock = context.getBean(QspClock.class);
        Instant before = Clock.systemUTC().instant();
        Instant actual = clock.now();
        Instant after = Clock.systemUTC().instant();
        assertTrue(!actual.isBefore(before) && !actual.isAfter(after));
    }

    @Test
    void canonicalInstantUsesIso8601JsonRoundTrip() throws Exception {
        Instant instant = Instant.parse("2026-09-30T12:34:56.789Z");
        String json = jsonMapper.writeValueAsString(instant);
        assertEquals("\"2026-09-30T12:34:56.789Z\"", json);
        assertEquals(instant, jsonMapper.readValue(json, Instant.class));
    }

    @Test
    @ResourceLock("java.util.TimeZone.default")
    void defaultJvmTimeZoneDoesNotChangeCanonicalInstant() throws Exception {
        TimeZone original = TimeZone.getDefault();
        Instant expected = Instant.parse("2026-09-30T12:34:56.789Z");
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Honolulu"));
            assertEquals(expected, jsonMapper.readValue(jsonMapper.writeValueAsString(expected), Instant.class));
            assertEquals("\"2026-09-30T12:34:56.789Z\"", jsonMapper.writeValueAsString(expected));

            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
            assertEquals(expected, jsonMapper.readValue(jsonMapper.writeValueAsString(expected), Instant.class));
            assertEquals("\"2026-09-30T12:34:56.789Z\"", jsonMapper.writeValueAsString(expected));
        } finally {
            TimeZone.setDefault(original);
        }
    }
}
