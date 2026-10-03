package com.qsp.market.internal.binance.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import com.qsp.market.application.*;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.recovery.MarketRecoveryProperties;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class BinanceMarketRuntimeConfigurationTest {
    @Test void connectionGaugeRegistrationFailureDoesNotChangeRuntimeConnectionTruth() {
        var scope = new MarketSubscription(new MarketSymbol("BTCUSDT"), MarketInterval.FIFTEEN_MINUTES);
        var runtime = new MarketLiveRuntimeState(new MarketReadinessEvaluator(
                () -> java.time.Instant.EPOCH, new MarketFreshnessEvaluator(
                        () -> java.time.Instant.EPOCH, java.time.Duration.ofMinutes(1))));
        try (var supervisor = new MarketRuntimeSupervisor(mock(MarketStreamGateway.class),
                mock(MarketRecoveryCoordinator.class), mock(MarketReconciler.class),
                mock(MarketKlineRepository.class), mock(ProcessMarketKlineUseCase.class), runtime,
                new ThrowingMarketMeterRegistry("qsp.market.ws.connection.state", Failure.REGISTER),
                List.of(scope))) {
            assertEquals(MarketConnectionState.DISCONNECTED, runtime.snapshot(scope).connection());
            supervisor.onConnectionState(scope, MarketConnectionState.RECONNECTING);
            assertEquals(MarketConnectionState.RECONNECTING, runtime.snapshot(scope).connection());
            supervisor.onConnectionState(scope, MarketConnectionState.FAILED);
            assertEquals(MarketConnectionState.FAILED, runtime.snapshot(scope).connection());
        }
    }

    @Test void enabledRuntimeSubscribesConfiguredLogicalSetOnceAndCloses() {
        RecordingStream stream = new RecordingStream();
        BinanceMarketProperties properties = new BinanceMarketProperties();
        properties.setEnabled(true);
        properties.setRestBaseUrl("http://localhost:8080");
        properties.setWebsocketBaseUrl("ws://localhost:8081");
        properties.setSymbols(List.of("BTCUSDT"));
        properties.setIntervals(List.of("15m", "1h"));
        new ApplicationContextRunner()
                .withUserConfiguration(BinanceMarketRuntimeConfiguration.class)
                .withPropertyValues("qsp.market.binance.enabled=true")
                .withBean(MarketStreamGateway.class, () -> stream)
                .withBean(MarketRecoveryCoordinator.class, () -> mock(MarketRecoveryCoordinator.class))
                .withBean(MarketReconciler.class, () -> mock(MarketReconciler.class))
                .withBean(MarketKlineRepository.class, () -> mock(MarketKlineRepository.class))
                .withBean(ProcessMarketKlineUseCase.class, () -> mock(ProcessMarketKlineUseCase.class))
                .withBean(MarketLiveRuntimeState.class, () -> new MarketLiveRuntimeState(new MarketReadinessEvaluator(
                        () -> java.time.Instant.EPOCH, new MarketFreshnessEvaluator(
                                () -> java.time.Instant.EPOCH, java.time.Duration.ofMinutes(1)))))
                .withBean(io.micrometer.core.instrument.MeterRegistry.class, SimpleMeterRegistry::new)
                .withBean(BinanceMarketProperties.class, () -> properties)
                .withBean(MarketRecoveryProperties.class, MarketRecoveryProperties::new)
                .run(ctx -> {
                    assertNull(ctx.getStartupFailure());
                    var startup = ctx.getBean(BinanceMarketRuntimeConfiguration.MarketRuntimeStartup.class);
                    startup.start();
                    startup.start();
                    assertEquals(List.of(new MarketSubscription(new MarketSymbol("BTCUSDT"),
                                    MarketInterval.FIFTEEN_MINUTES),
                            new MarketSubscription(new MarketSymbol("BTCUSDT"),
                                    MarketInterval.ONE_HOUR)), stream.subscriptions);
                    var meters = ctx.getBean(io.micrometer.core.instrument.MeterRegistry.class);
                    var btc = stream.subscriptions.getFirst();
                    for (MarketConnectionState state : List.of(MarketConnectionState.DISCONNECTED,
                            MarketConnectionState.CONNECTING, MarketConnectionState.RECONNECTING,
                            MarketConnectionState.FAILED, MarketConnectionState.CONNECTED)) {
                        if (state != MarketConnectionState.DISCONNECTED) stream.listener.onConnectionState(btc, state);
                        for (MarketConnectionState candidate : MarketConnectionState.values()) {
                            assertEquals(candidate == state ? 1.0 : 0.0,
                                    meters.get("qsp.market.ws.connection.state")
                                            .tag("symbol", "BTCUSDT").tag("interval", "15m")
                                            .tag("state", candidate.name()).gauge().value());
                        }
                    }
                    ctx.getBean(MarketRuntimeSupervisor.class).close();
                    stream.listener.onConnectionState(btc, MarketConnectionState.CONNECTED);
                    assertEquals(1.0, meters.get("qsp.market.ws.connection.state")
                            .tag("symbol", "BTCUSDT").tag("interval", "15m")
                            .tag("state", "DISCONNECTED").gauge().value());
                    assertEquals(0.0, meters.get("qsp.market.ws.connection.state")
                            .tag("symbol", "BTCUSDT").tag("interval", "15m")
                            .tag("state", "CONNECTED").gauge().value());
                    assertEquals(2, stream.unsubscribed);
                    assertTrue(stream.closed);
                });
    }

    private static final class RecordingStream implements MarketStreamGateway {
        final List<MarketSubscription> subscriptions = new ArrayList<>();
        int unsubscribed;
        boolean closed;
        MarketStreamListener listener;
        @Override public void subscribe(MarketSymbol symbol, MarketInterval interval, MarketStreamListener listener) {
            subscriptions.add(new MarketSubscription(symbol, interval));
            this.listener = listener;
        }
        @Override public void unsubscribe(MarketSymbol symbol, MarketInterval interval) { unsubscribed++; }
        @Override public void close() { closed = true; }
    }
}
