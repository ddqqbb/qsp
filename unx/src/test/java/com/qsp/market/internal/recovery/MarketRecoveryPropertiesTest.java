package com.qsp.market.internal.recovery;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class MarketRecoveryPropertiesTest {
    @Test
    void validatesEveryRunBound() {
        var properties = new MarketRecoveryProperties();
        assertEquals(20, properties.settings().pageSize());
        assertEquals(4, properties.getReconciliationBars());
        properties.setReconciliationBars(1);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setReconciliationBars(21);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setReconciliationBars(4);
        properties.setMaxPagesPerRun(0);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setMaxPagesPerRun(1);
        properties.setPageSize(21);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setPageSize(1);
        properties.setMaxLookbackDuration(Duration.ZERO);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setMaxLookbackDuration(Duration.ofHours(1));
        properties.setInitialHistoryLookback(Duration.ofHours(2));
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setInitialHistoryLookback(Duration.ofMinutes(30));
        properties.setOverallRecoveryTimeout(Duration.ZERO);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setOverallRecoveryTimeout(Duration.ofMinutes(2));
        properties.setMaxAttemptsPerPage(0);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setMaxAttemptsPerPage(3);
        properties.setRetryDelay(Duration.ZERO);
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setRetryDelay(Duration.ofSeconds(2));
        properties.setMaxRetryDelay(Duration.ofSeconds(1));
        assertThrows(IllegalArgumentException.class, properties::validate);
        properties.setMaxRetryDelay(Duration.ofDays(200000));
        assertThrows(IllegalArgumentException.class, properties::validate);
    }
}
