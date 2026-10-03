package com.qsp.market.internal.freshness;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;

class MarketFreshnessPropertiesTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withUserConfiguration(BindingConfiguration.class);

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(MarketFreshnessProperties.class)
    static class BindingConfiguration { }

    @Test
    void bindsPositiveAndZeroDurationsAndRejectsNegativeOrMissing() {
        context.withPropertyValues("qsp.market.freshness.allowed-close-delay=37s")
                .run(ctx -> {
                    assertNull(ctx.getStartupFailure());
                    assertEquals(Duration.ofSeconds(37),
                            ctx.getBean(MarketFreshnessProperties.class).getAllowedCloseDelay());
                });
        context.withPropertyValues("qsp.market.freshness.allowed-close-delay=PT0S")
                .run(ctx -> {
                    assertNull(ctx.getStartupFailure());
                    assertEquals(Duration.ZERO,
                            ctx.getBean(MarketFreshnessProperties.class).getAllowedCloseDelay());
                });
        context.withPropertyValues("qsp.market.freshness.allowed-close-delay=-1s")
                .run(ctx -> assertNotNull(ctx.getStartupFailure()));
        context.run(ctx -> assertNotNull(ctx.getStartupFailure()));
    }
}
