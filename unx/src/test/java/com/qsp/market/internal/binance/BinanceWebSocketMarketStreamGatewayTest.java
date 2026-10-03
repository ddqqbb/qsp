package com.qsp.market.internal.binance;

import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.application.MarketKlineEnvelope;
import com.qsp.market.application.MarketStreamListener;
import com.qsp.market.application.MarketSubscription;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import com.qsp.market.internal.binance.websocket.BinanceWebSocketMarketStreamGateway;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BinanceWebSocketMarketStreamGatewayTest {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final MarketInterval FIFTEEN = MarketInterval.FIFTEEN_MINUTES;
    private static final Instant RECEIVED = Instant.parse("2026-10-02T00:00:00Z");

    @Test
    void connectsMapsFramesAndExplicitlyUnsubscribes() throws Exception {
        try (MockWebSocketServer server = new MockWebSocketServer()) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            RecordingListener listener = new RecordingListener();
            try (var gateway = gateway(server, meters)) {
                gateway.subscribe(BTC, FIFTEEN, listener);
                assertEquals(MarketConnectionState.CONNECTING, listener.state());
                assertEquals("/ws/btcusdt@kline_15m", server.accept().path());
                assertEquals(MarketConnectionState.CONNECTED, listener.awaitState());
                assertThrows(IllegalStateException.class, () -> gateway.subscribe(BTC, FIFTEEN, listener));
                assertEquals(1, server.connections());
                server.send(resource("websocket-open-kline.json"));
                MarketKlineEnvelope open = listener.awaitKline();
                assertEquals(KlineState.OPEN, open.kline().state());
                assertEquals(MarketDataSource.BINANCE, open.source());
                assertEquals(MarketDataChannel.WEBSOCKET, open.channel());
                assertEquals(RECEIVED, open.receivedAt());
                assertEquals(Instant.ofEpochMilli(1609459259999L), open.kline().sourceEventTime());
                assertDoesNotThrow(() -> UUID.fromString(open.correlationId()));
                server.send(resource("websocket-closed-kline.json"));
                MarketKlineEnvelope closed = listener.awaitKline();
                assertEquals(KlineState.CLOSED, closed.kline().state());
                assertEquals("9007199254740993.123456789012345678", closed.kline().openPrice().toPlainString());
                assertEquals("0.000000000000000001", closed.kline().takerBuyBaseVolume().toPlainString());
                assertNotEquals(open.correlationId(), closed.correlationId());
                gateway.unsubscribe(BTC, FIFTEEN);
                assertEquals(MarketConnectionState.DISCONNECTED, listener.awaitState());
                gateway.unsubscribe(BTC, FIFTEEN); // absent is a no-op
                assertEquals(List.of(MarketConnectionState.DISCONNECTED, MarketConnectionState.CONNECTING,
                        MarketConnectionState.CONNECTED,
                        MarketConnectionState.DISCONNECTED), listener.states);
                assertEquals(0, meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
            }
        }
    }

    @Test
    void malformedAndMismatchedFramesAreRejectedWithoutDelivery() throws Exception {
        try (MockWebSocketServer server = new MockWebSocketServer()) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            RecordingListener listener = new RecordingListener();
            try (var gateway = gateway(server, meters)) {
                gateway.subscribe(BTC, FIFTEEN, listener);
                server.accept();
                assertEquals(MarketConnectionState.CONNECTED, listener.awaitState());
                String valid = resource("websocket-closed-kline.json");
                server.send("{");
                server.send(valid.replace("9007199254740993.123456789012345678", "bad"));
                server.send(valid.replace("15m", "2m"));
                server.send(valid.replace("BTCUSDT", "ETHUSDT"));
                server.send(valid.replace("\"x\":true", "\"x\":null"));
                server.send(valid.replace("\"h\":\"9007199254740994.123456789012345678\"", "\"h\":\"1\""));
                server.send(resource("websocket-with-unknown-field.json"));
                assertEquals(KlineState.CLOSED, listener.awaitKline().kline().state());
                assertTrue(listener.klines.isEmpty());
                assertEquals(6, meters.find("qsp.market.binance.websocket.mapping_failures")
                        .tag("reason", "INVALID_FRAME").counter().count());
                assertNull(meters.find("qsp.market.kline.received").counter());
            }
        }
    }

    @Test
    void invalidSubscriptionFailsBeforeConnectAndCloseIsTerminal() throws Exception {
        try (MockWebSocketServer server = new MockWebSocketServer()) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            RecordingListener listener = new RecordingListener();
            var gateway = gateway(server, meters);
            assertThrows(NullPointerException.class, () -> gateway.subscribe(null, FIFTEEN, listener));
            assertThrows(RuntimeException.class, () -> gateway.subscribe(new MarketSymbol("ETHUSDT"), FIFTEEN, listener));
            assertEquals(0, server.connections());
            gateway.close();
            assertThrows(IllegalStateException.class, () -> gateway.subscribe(BTC, FIFTEEN, listener));
        }
    }

    @Test
    void failedHandshakeReportsFailureWithoutReconnect() throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            BinanceMarketProperties properties = properties("ws://127.0.0.1:" + server.getLocalPort());
            RecordingListener listener = new RecordingListener();
            try (var gateway = new BinanceWebSocketMarketStreamGateway(properties, () -> RECEIVED, meters)) {
                gateway.subscribe(BTC, FIFTEEN, listener);
                try (Socket socket = server.accept()) {
                    socket.getOutputStream().write("HTTP/1.1 403 Forbidden\r\nContent-Length: 0\r\n\r\n"
                            .getBytes(StandardCharsets.US_ASCII));
                }
                assertEquals(MarketConnectionState.FAILED, listener.awaitState());
                assertEquals(0, meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
            }
        }
    }

    @Test
    void remoteCloseSchedulesReconnectWithoutImmediateConnection() throws Exception {
        try (MockWebSocketServer server = new MockWebSocketServer()) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            RecordingListener listener = new RecordingListener();
            try (var gateway = gateway(server, meters)) {
                gateway.subscribe(BTC, FIFTEEN, listener);
                server.accept();
                assertEquals(MarketConnectionState.CONNECTED, listener.awaitState());
                server.sendClose();
                assertEquals(MarketConnectionState.RECONNECTING, listener.awaitState());
                assertEquals(1, server.connections());
                assertEquals(1, meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
                assertEquals(1, meters.find("qsp.market.binance.websocket.connection_attempts").counter().count());
            }
        }
    }

    @Test
    void closeDeactivatesAnActiveSubscriptionAndRejectsNewWork() throws Exception {
        try (MockWebSocketServer server = new MockWebSocketServer()) {
            SimpleMeterRegistry meters = new SimpleMeterRegistry();
            RecordingListener listener = new RecordingListener();
            var gateway = gateway(server, meters);
            gateway.subscribe(BTC, FIFTEEN, listener);
            server.accept();
            assertEquals(MarketConnectionState.CONNECTED, listener.awaitState());
            gateway.close();
            assertEquals(MarketConnectionState.DISCONNECTED, listener.awaitState());
            assertEquals(0, meters.find("qsp.market.binance.websocket.active_subscriptions").gauge().value());
            assertTrue(listener.klines.isEmpty());
            assertThrows(IllegalStateException.class, () -> gateway.subscribe(BTC, FIFTEEN, listener));
        }
    }

    private static BinanceWebSocketMarketStreamGateway gateway(MockWebSocketServer server, SimpleMeterRegistry meters) {
        return new BinanceWebSocketMarketStreamGateway(properties(server.url()), () -> RECEIVED, meters);
    }

    private static BinanceMarketProperties properties(String url) {
        var properties = new BinanceMarketProperties();
        properties.setEnabled(true);
        properties.setRestBaseUrl("http://127.0.0.1:1");
        properties.setWebsocketBaseUrl(url);
        return properties;
    }

    private static String resource(String name) throws Exception {
        try (InputStream in = BinanceWebSocketMarketStreamGatewayTest.class
                .getResourceAsStream("/binance/" + name)) {
            assertNotNull(in);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static final class RecordingListener implements MarketStreamListener {
        final List<MarketConnectionState> states = new ArrayList<>();
        final BlockingQueue<MarketConnectionState> nextStates = new LinkedBlockingQueue<>();
        final BlockingQueue<MarketKlineEnvelope> klines = new LinkedBlockingQueue<>();

        @Override public void onKline(MarketKlineEnvelope envelope) { klines.add(envelope); }
        @Override public synchronized void onConnectionState(MarketSubscription key, MarketConnectionState state) {
            boolean initial = states.isEmpty();
            states.add(state);
            if (!initial && state != MarketConnectionState.CONNECTING) nextStates.add(state);
        }
        synchronized MarketConnectionState state() { return states.getLast(); }
        MarketConnectionState awaitState() throws Exception {
            var state = nextStates.poll(3, TimeUnit.SECONDS);
            assertNotNull(state);
            return state;
        }
        MarketKlineEnvelope awaitKline() throws Exception {
            var envelope = klines.poll(3, TimeUnit.SECONDS);
            assertNotNull(envelope);
            return envelope;
        }
    }

    /** Minimal local RFC 6455 text server; no Binance internet and no additional dependency. */
    private static final class MockWebSocketServer implements AutoCloseable {
        private final ServerSocket server;
        private final BlockingQueue<Connection> accepted = new LinkedBlockingQueue<>();
        private volatile Connection current;
        private volatile int count;
        private final Thread worker;

        MockWebSocketServer() throws Exception {
            server = new ServerSocket(0);
            worker = Thread.startVirtualThread(() -> {
                try {
                    while (!server.isClosed()) {
                        Socket socket = server.accept();
                        String headers = readHeaders(socket.getInputStream());
                        String key = null;
                        for (String line : headers.split("\r\n")) {
                            if (line.toLowerCase().startsWith("sec-websocket-key:")) key = line.split(":", 2)[1].trim();
                        }
                        String path = headers.split(" ")[1];
                        byte[] digest = MessageDigest.getInstance("SHA-1")
                                .digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII));
                        String accept = java.util.Base64.getEncoder().encodeToString(digest);
                        socket.getOutputStream().write(("HTTP/1.1 101 Switching Protocols\r\n"
                                + "Upgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + accept + "\r\n\r\n")
                                .getBytes(StandardCharsets.US_ASCII));
                        current = new Connection(socket, path);
                        count++;
                        accepted.add(current);
                    }
                } catch (Exception ignored) { /* server closed by test */ }
            });
        }

        String url() { return "ws://127.0.0.1:" + server.getLocalPort(); }
        int connections() { return count; }
        Connection accept() throws Exception {
            Connection connection = accepted.poll(3, TimeUnit.SECONDS);
            assertNotNull(connection);
            return connection;
        }
        void send(String text) throws Exception {
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            var out = current.socket.getOutputStream();
            synchronized (out) {
                out.write(0x81);
                if (bytes.length < 126) out.write(bytes.length);
                else { out.write(126); out.write(bytes.length >>> 8); out.write(bytes.length); }
                out.write(bytes);
                out.flush();
            }
        }
        void sendClose() throws Exception {
            var out = current.socket.getOutputStream();
            synchronized (out) {
                out.write(new byte[] {(byte) 0x88, 0x02, 0x03, (byte) 0xe8});
                out.flush();
            }
        }
        static String readHeaders(InputStream in) throws Exception {
            var bytes = new java.io.ByteArrayOutputStream();
            while (!bytes.toString(StandardCharsets.US_ASCII).endsWith("\r\n\r\n")) {
                int value = in.read();
                if (value < 0) throw new IllegalStateException("Handshake ended");
                bytes.write(value);
            }
            return bytes.toString(StandardCharsets.US_ASCII);
        }
        @Override public void close() throws Exception {
            server.close();
            if (current != null) current.socket.close();
            worker.join(1000);
        }
        record Connection(Socket socket, String path) { }
    }
}
