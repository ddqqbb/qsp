package com.qsp.market.internal.binance;

import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;

class BinanceMarketPropertiesTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withUserConfiguration(BindingConfiguration.class);

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(BinanceMarketProperties.class)
    static class BindingConfiguration { }

    @Test
    void springBindingValidatesWithoutOpeningAConnection() {
        context.withPropertyValues(
                "qsp.market.binance.enabled=true",
                "qsp.market.binance.rest-base-url=http://localhost:8080",
                "qsp.market.binance.websocket-base-url=ws://localhost:8081",
                "qsp.market.binance.connect-timeout=2s",
                "qsp.market.binance.max-history-lookback=2d",
                "qsp.market.binance.symbols=BTCUSDT",
                "qsp.market.binance.intervals=15m")
                .run(ctx -> {
                    assertNull(ctx.getStartupFailure());
                    assertEquals(Duration.ofSeconds(2), ctx.getBean(BinanceMarketProperties.class).getConnectTimeout());
                    assertEquals(Duration.ofDays(2), ctx.getBean(BinanceMarketProperties.class).getMaxHistoryLookback());
                });
        context.withPropertyValues("qsp.market.binance.enabled=true")
                .run(ctx -> assertNotNull(ctx.getStartupFailure()));
        context.withPropertyValues(
                "qsp.market.binance.enabled=true",
                "qsp.market.binance.rest-base-url=http://localhost:8080",
                "qsp.market.binance.websocket-base-url=ws://localhost:8081",
                "qsp.market.binance.max-history-lookback=0s")
                .run(ctx -> assertNotNull(ctx.getStartupFailure()));
        context.run(ctx -> {
            assertNull(ctx.getStartupFailure());
            assertFalse(ctx.getBean(BinanceMarketProperties.class).isEnabled());
        });
    }

    @Test
    void disabledDefaultsNeedNoUrlOrCredentials() {
        BinanceMarketProperties properties = new BinanceMarketProperties();
        assertFalse(properties.isEnabled());
        assertDoesNotThrow(properties::validate);
        assertEquals(Duration.ofDays(30), properties.getMaxHistoryLookback());
    }

    @Test
    void enabledPublicEndpointsAndConfiguredStreamAreValid() {
        BinanceMarketProperties properties = enabled();
        assertDoesNotThrow(properties::validate);
        properties.setRestBaseUrl("http://localhost:8080");
        properties.setWebsocketBaseUrl("ws://localhost:8081");
        assertDoesNotThrow(properties::validate);
    }

    @Test
    void invalidEnabledConfigurationFailsFast() {
        BinanceMarketProperties properties = enabled();
        properties.setRestBaseUrl(" ");
        assertInvalid(properties);
        properties = enabled();
        properties.setWebsocketBaseUrl(" ");
        assertInvalid(properties);
        properties = enabled();
        properties.setRestBaseUrl("ftp://example.com");
        assertInvalid(properties);
        properties = enabled();
        properties.setConnectTimeout(Duration.ZERO);
        assertInvalid(properties);
        properties = enabled();
        properties.setRequestTimeout(Duration.ofSeconds(-1));
        assertInvalid(properties);
        properties = enabled();
        properties.setMaxHistoryLookback(Duration.ZERO);
        assertInvalid(properties);
        properties = enabled();
        properties.setMaxHistoryLookback(Duration.ofSeconds(-1));
        assertInvalid(properties);
        properties = enabled();
        properties.setMaxHistoryLookback(null);
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectInitialDelay(Duration.ZERO);
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectMaxDelay(Duration.ofMillis(1));
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectMaxAttempts(0);
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectJitterRatio(-0.01);
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectJitterRatio(0.26);
        assertInvalid(properties);
        properties = enabled();
        properties.setReconnectJitterRatio(Double.NaN);
        assertInvalid(properties);
        properties = enabled();
        properties.setRestPageLimit(0);
        assertInvalid(properties);
        properties = enabled();
        properties.setRestPageLimit(1001);
        assertInvalid(properties);
        properties = enabled();
        properties.setSymbols(List.of("BTC-USDT"));
        assertInvalid(properties);
        properties = enabled();
        properties.setSymbols(List.of("ETHUSDT"));
        assertInvalid(properties);
        properties = enabled();
        properties.setIntervals(List.of("2m"));
        assertInvalid(properties);
        properties = enabled();
        properties.setSymbols(List.of("BTCUSDT", "btcusdt"));
        assertInvalid(properties);
        properties = enabled();
        properties.setIntervals(List.of("15m", "15m"));
        assertInvalid(properties);
    }

    private static BinanceMarketProperties enabled() {
        BinanceMarketProperties properties = new BinanceMarketProperties();
        properties.setEnabled(true);
        properties.setRestBaseUrl("https://api.binance.com");
        properties.setWebsocketBaseUrl("wss://stream.binance.com:9443");
        return properties;
    }

    private static void assertInvalid(BinanceMarketProperties properties) {
        assertThrows(IllegalArgumentException.class, properties::validate);
    }
}
