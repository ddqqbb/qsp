package com.qsp.market.internal.binance.websocket;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.application.MarketKlineEnvelope;
import com.qsp.market.application.MarketStreamListener;
import com.qsp.market.application.MarketSubscription;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.net.URI;
import java.net.http.WebSocket;
import java.time.Duration;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BinanceReconnectTest {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final MarketInterval INTERVAL = MarketInterval.FIFTEEN_MINUTES;

    @Test
    void meterFailuresDoNotChangeConnectionStateOrReconnectLifecycle() {
        for (var target : List.of("qsp.market.binance.websocket.active_subscriptions",
                "qsp.market.binance.websocket.connection_states",
                "qsp.market.binance.websocket.reconnect_attempts")) {
            var failure = target.endsWith("active_subscriptions") ? Failure.REGISTER : Failure.INCREMENT;
            Harness h = new Harness(new ThrowingMarketMeterRegistry(target, failure));
            h.gateway.subscribe(BTC, INTERVAL, h.listener);
            h.connector.open(0);
            h.connector.fail(0);
            assertEquals(MarketConnectionState.RECONNECTING, h.listener.states.getLast(), target);
            assertEquals(1, h.scheduler.pending(), target);
            h.scheduler.runNext();
            h.connector.open(1);
            assertEquals(MarketConnectionState.CONNECTED, h.listener.states.getLast(), target);
            assertEquals(2, h.connector.calls.size(), target);
            h.gateway.close();
            assertEquals(MarketConnectionState.DISCONNECTED, h.listener.states.getLast(), target);
        }
    }

    @Test
    void reconnectIsScheduledOnceAndRestoresSameTopic() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        assertEquals("/ws/btcusdt@kline_15m", h.connector.calls.getFirst().endpoint.getPath());
        h.connector.open(0);
        h.connector.fail(0);
        h.connector.calls.getFirst().listener.onClose(h.connector.calls.getFirst().socket, 1000, "");
        assertEquals(List.of(MarketConnectionState.DISCONNECTED, MarketConnectionState.CONNECTING,
                MarketConnectionState.CONNECTED, MarketConnectionState.RECONNECTING), h.listener.states);
        assertEquals(1, h.scheduler.tasks.size());
        assertEquals(Duration.ofSeconds(1), h.scheduler.tasks.getFirst().delay);
        assertEquals(1, h.connector.calls.size());
        h.scheduler.runNext();
        assertEquals(2, h.connector.calls.size());
        h.connector.open(1);
        assertEquals(MarketConnectionState.CONNECTED, h.listener.states.getLast());
        assertEquals(h.connector.calls.getFirst().endpoint, h.connector.calls.getLast().endpoint);
        assertEquals(1, h.meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
        h.gateway.close();
    }

    @Test
    void rapidReconnectFailuresExhaustBudgetAndDoNotResurrect() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        for (int i = 1; i <= 3; i++) {
            h.connector.fail(i - 1);
            assertEquals(MarketConnectionState.RECONNECTING, h.listener.states.getLast());
            assertEquals(Duration.ofSeconds(1L << (i - 1)), h.scheduler.tasks.getLast().delay);
            h.scheduler.runNext();
            h.connector.open(i);
        }
        h.connector.fail(3);
        assertEquals(MarketConnectionState.FAILED, h.listener.states.getLast());
        assertEquals(0, h.scheduler.pending());
        assertEquals(4, h.connector.calls.size());
        assertEquals(0, h.meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
        h.gateway.close();
    }

    @Test
    void failedHandshakeRetriesAndFatalHandshakeStops() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.scheduler.runNext();
        h.connector.calls.get(1).future.completeExceptionally(new java.io.IOException("reset"));
        assertEquals(MarketConnectionState.RECONNECTING, h.listener.states.getLast());
        assertEquals(Duration.ofSeconds(2), h.scheduler.tasks.getLast().delay);
        h.scheduler.runNext();
        h.connector.calls.get(2).future.completeExceptionally(new IllegalArgumentException("bad endpoint"));
        assertEquals(MarketConnectionState.FAILED, h.listener.states.getLast());
        h.gateway.close();
    }

    @Test
    void unsubscribeCancelsBackoffAndInFlightConnection() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.gateway.unsubscribe(BTC, INTERVAL);
        h.scheduler.runNext();
        assertEquals(1, h.connector.calls.size());
        assertEquals(MarketConnectionState.DISCONNECTED, h.listener.states.getLast());
        assertFalse(h.listener.states.contains(MarketConnectionState.FAILED));

        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(1);
        h.connector.fail(1);
        h.scheduler.runNext();
        h.gateway.unsubscribe(BTC, INTERVAL);
        h.connector.open(2);
        assertTrue(h.connector.calls.get(2).socket.aborted);
        assertEquals(MarketConnectionState.DISCONNECTED, h.listener.states.getLast());
        h.gateway.close();
    }

    @Test
    void shutdownCancelsBackoffAndInFlightConnection() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.gateway.close();
        h.gateway.close();
        h.scheduler.runNext();
        assertEquals(1, h.connector.calls.size());
        assertTrue(h.scheduler.closed);
        assertEquals(MarketConnectionState.DISCONNECTED, h.listener.states.getLast());

        Harness inFlight = new Harness();
        inFlight.gateway.subscribe(BTC, INTERVAL, inFlight.listener);
        inFlight.connector.open(0);
        inFlight.connector.fail(0);
        inFlight.scheduler.runNext();
        inFlight.gateway.close();
        inFlight.connector.open(1);
        inFlight.connector.calls.getFirst().listener.onError(inFlight.connector.calls.getFirst().socket,
                new java.io.IOException("late"));
        assertTrue(inFlight.connector.calls.get(1).socket.aborted);
        assertEquals(MarketConnectionState.DISCONNECTED, inFlight.listener.states.getLast());
    }

    @Test
    void staleGenerationCannotReplaceOrDeliver() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.scheduler.runNext();
        h.connector.open(1);
        h.connector.calls.getFirst().listener.onError(h.connector.calls.getFirst().socket,
                new java.io.IOException("late"));
        h.connector.calls.getFirst().listener.onText(h.connector.calls.getFirst().socket, "{}", true);
        assertEquals(MarketConnectionState.CONNECTED, h.listener.states.getLast());
        assertEquals(0, h.scheduler.pending());
        h.gateway.close();
    }

    @Test
    void lateConnectCompletionAfterReplacementIsAborted() {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.scheduler.runNext();
        h.connector.calls.get(1).listener.onError(h.connector.calls.get(1).socket,
                new java.io.IOException("reset"));
        h.scheduler.runNext();
        h.connector.open(2);
        h.connector.calls.get(1).future.complete(h.connector.calls.get(1).socket);
        assertTrue(h.connector.calls.get(1).socket.aborted);
        assertEquals(MarketConnectionState.CONNECTED, h.listener.states.getLast());
        h.gateway.close();
    }

    @Test
    void replacementMapsOpenAndClosedAndValidFrameResetsEpisode() throws Exception {
        Harness h = new Harness();
        h.gateway.subscribe(BTC, INTERVAL, h.listener);
        h.connector.open(0);
        h.connector.fail(0);
        h.scheduler.runNext();
        h.connector.open(1);
        String closed = resource("websocket-closed-kline.json");
        h.connector.calls.get(1).listener.onText(h.connector.calls.get(1).socket,
                closed.replace("\"x\":true", "\"x\":false"), true);
        h.connector.calls.get(1).listener.onText(h.connector.calls.get(1).socket, closed, true);
        assertEquals(2, h.listener.klines.size());
        assertEquals(KlineState.OPEN, h.listener.klines.getFirst().kline().state());
        assertEquals(KlineState.CLOSED, h.listener.klines.getLast().kline().state());
        assertEquals(MarketDataSource.BINANCE, h.listener.klines.getLast().source());
        assertEquals(MarketDataChannel.WEBSOCKET, h.listener.klines.getLast().channel());
        assertEquals(Instant.EPOCH, h.listener.klines.getLast().receivedAt());
        assertNotEquals(h.listener.klines.getFirst().correlationId(),
                h.listener.klines.getLast().correlationId());
        h.connector.fail(1);
        assertEquals(Duration.ofSeconds(1), h.scheduler.tasks.getLast().delay);
        h.gateway.close();
    }

    private static String resource(String name) throws Exception {
        try (InputStream in = BinanceReconnectTest.class.getResourceAsStream("/binance/" + name)) {
            assertNotNull(in);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static final class Harness {
        final FakeConnector connector = new FakeConnector();
        final FakeScheduler scheduler = new FakeScheduler();
        final RecordingListener listener = new RecordingListener();
        final SimpleMeterRegistry meters;
        final BinanceWebSocketMarketStreamGateway gateway;

        Harness() { this(new SimpleMeterRegistry()); }

        Harness(SimpleMeterRegistry meters) {
            this.meters = meters;
            var props = new BinanceMarketProperties();
            props.setEnabled(true);
            props.setRestBaseUrl("http://localhost:1");
            props.setWebsocketBaseUrl("ws://localhost:2");
            props.setReconnectMaxAttempts(3);
            props.setReconnectJitterRatio(0);
            gateway = new BinanceWebSocketMarketStreamGateway(props, () -> Instant.EPOCH,
                    meters, connector, scheduler, () -> 0.5);
        }
    }

    private static final class RecordingListener implements MarketStreamListener {
        final List<MarketConnectionState> states = new ArrayList<>();
        final List<MarketKlineEnvelope> klines = new ArrayList<>();
        @Override public void onKline(MarketKlineEnvelope envelope) { klines.add(envelope); }
        @Override public void onConnectionState(MarketSubscription subscription, MarketConnectionState state) {
            states.add(state);
        }
    }

    private static final class FakeScheduler implements ReconnectScheduler {
        final List<Task> tasks = new ArrayList<>();
        boolean closed;
        @Override public Cancellable schedule(Runnable runnable, Duration delay) {
            Task task = new Task(runnable, delay);
            tasks.add(task);
            return () -> task.cancelled = true;
        }
        void runNext() {
            Task task = tasks.stream().filter(t -> !t.ran).findFirst().orElseThrow();
            task.ran = true;
            if (!task.cancelled) task.runnable.run();
        }
        long pending() { return tasks.stream().filter(t -> !t.ran && !t.cancelled).count(); }
        @Override public void close() { closed = true; }
        static final class Task {
            final Runnable runnable;
            final Duration delay;
            boolean cancelled;
            boolean ran;
            Task(Runnable runnable, Duration delay) { this.runnable = runnable; this.delay = delay; }
        }
    }

    private static final class FakeConnector implements BinanceWebSocketMarketStreamGateway.Connector {
        final List<Call> calls = new ArrayList<>();
        @Override public CompletableFuture<WebSocket> connect(URI endpoint, Duration timeout, WebSocket.Listener listener) {
            Call call = new Call(endpoint, listener);
            calls.add(call);
            return call.future;
        }
        void open(int index) {
            Call call = calls.get(index);
            call.listener.onOpen(call.socket);
            call.future.complete(call.socket);
        }
        void fail(int index) {
            Call call = calls.get(index);
            call.listener.onError(call.socket, new java.io.IOException("connection reset"));
        }
        static final class Call {
            final URI endpoint;
            final WebSocket.Listener listener;
            final Socket socket = new Socket();
            final CompletableFuture<WebSocket> future = new CompletableFuture<>();
            Call(URI endpoint, WebSocket.Listener listener) {
                this.endpoint = endpoint;
                this.listener = listener;
            }
        }
    }

    private static final class Socket implements WebSocket {
        boolean aborted;
        @Override public CompletableFuture<WebSocket> sendText(CharSequence data, boolean last) { return CompletableFuture.completedFuture(this); }
        @Override public CompletableFuture<WebSocket> sendBinary(java.nio.ByteBuffer data, boolean last) { return CompletableFuture.completedFuture(this); }
        @Override public CompletableFuture<WebSocket> sendPing(java.nio.ByteBuffer message) { return CompletableFuture.completedFuture(this); }
        @Override public CompletableFuture<WebSocket> sendPong(java.nio.ByteBuffer message) { return CompletableFuture.completedFuture(this); }
        @Override public CompletableFuture<WebSocket> sendClose(int statusCode, String reason) { return CompletableFuture.completedFuture(this); }
        @Override public void request(long n) { }
        @Override public String getSubprotocol() { return ""; }
        @Override public boolean isOutputClosed() { return aborted; }
        @Override public boolean isInputClosed() { return aborted; }
        @Override public void abort() { aborted = true; }
    }
}
