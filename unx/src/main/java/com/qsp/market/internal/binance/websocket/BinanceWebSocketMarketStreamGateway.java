package com.qsp.market.internal.binance.websocket;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.application.MarketKlineEnvelope;
import com.qsp.market.application.MarketMetricRecorder;
import com.qsp.market.application.MarketStreamGateway;
import com.qsp.market.application.MarketStreamListener;
import com.qsp.market.application.MarketSubscription;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import com.qsp.market.internal.binance.dto.BinanceKlineStreamEvent;
import com.qsp.market.internal.binance.mapper.BinanceMarketMapper;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.http.WebSocketHandshakeException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;
import java.util.function.DoubleSupplier;
import javax.net.ssl.SSLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

/** One logical subscription owns at most one current physical WebSocket generation. */
public final class BinanceWebSocketMarketStreamGateway implements MarketStreamGateway {
    private static final Logger LOG = LoggerFactory.getLogger(BinanceWebSocketMarketStreamGateway.class);
    private static final int MAX_FRAME_CHARS = 1_048_576;
    private final BinanceMarketProperties properties;
    private final QspClock clock;
    private final MeterRegistry meters;
    private final Connector connector;
    private final ReconnectScheduler scheduler;
    private final ReconnectBackoff backoff;
    private HttpClient ownedClient;
    private final BinanceKlineTopic topics = new BinanceKlineTopic();
    private final BinanceMarketMapper mapper = new BinanceMarketMapper();
    private final JsonMapper json = new JsonMapper();
    private final Map<MarketSubscription, Session> sessions = new ConcurrentHashMap<>();
    private volatile boolean closed;

    @FunctionalInterface
    interface Connector {
        CompletableFuture<WebSocket> connect(URI endpoint, Duration timeout, WebSocket.Listener listener);
    }

    public BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties,
                                               QspClock clock, MeterRegistry meters) {
        this(properties, clock, meters, HttpClient.newBuilder()
                .connectTimeout(properties.getConnectTimeout()).build(), true);
    }

    public BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties,
                                               QspClock clock, MeterRegistry meters, HttpClient client) {
        this(properties, clock, meters, client, false);
    }

    private BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties,
                                                QspClock clock, MeterRegistry meters,
                                                HttpClient client, boolean owned) {
        this(properties, clock, meters,
                (endpoint, timeout, listener) -> client.newWebSocketBuilder().connectTimeout(timeout)
                        .buildAsync(endpoint, listener),
                new ReconnectScheduler.ExecutorScheduler(), Math::random);
        if (owned) ownedClient = client;
    }

    BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties, QspClock clock,
                                        MeterRegistry meters, Connector connector,
                                        ReconnectScheduler scheduler, DoubleSupplier random) {
        this.properties = Objects.requireNonNull(properties);
        this.clock = Objects.requireNonNull(clock);
        this.meters = Objects.requireNonNull(meters);
        this.connector = Objects.requireNonNull(connector);
        this.scheduler = Objects.requireNonNull(scheduler);
        properties.validate();
        if (!properties.isEnabled()) {
            throw new IllegalArgumentException("Binance stream gateway requires enabled configuration");
        }
        backoff = new ReconnectBackoff(properties.getReconnectInitialDelay(),
                properties.getReconnectMaxDelay(), properties.getReconnectJitterRatio(), random);
        MarketMetricRecorder.register("qsp.market.binance.websocket.active_subscriptions",
                () -> Gauge.builder("qsp.market.binance.websocket.active_subscriptions", sessions, Map::size)
                        .register(meters));
    }

    @Override
    public void subscribe(MarketSymbol symbol, MarketInterval interval, MarketStreamListener listener) {
        MarketSubscription key = new MarketSubscription(symbol, interval);
        Objects.requireNonNull(listener, "listener");
        String topic = topics.forSubscription(key);
        URI endpoint = URI.create(properties.getWebsocketBaseUrl().replaceAll("/+$", "") + "/ws/" + topic);
        Session session = new Session(key, listener, endpoint);
        synchronized (this) {
            if (closed) throw new IllegalStateException("Market stream gateway is closed");
            if (sessions.putIfAbsent(key, session) != null) {
                throw new IllegalStateException("Market subscription already exists: " + key);
            }
        }
        synchronized (session) {
            if (!session.active) return;
            state(session, MarketConnectionState.DISCONNECTED);
            if (!session.active || closed) return;
            state(session, MarketConnectionState.CONNECTING);
        }
        connect(session, false);
    }

    private void connect(Session session, boolean retry) {
        synchronized (session) {
            if (!session.active || closed) return;
            Physical physical = new Physical(session, ++session.generation);
            session.current = physical;
            session.pending = null;
            if (retry) {
                session.attempts++;
                MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.reconnect_attempts");
            }
            MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.connection_attempts");
            try {
                CompletableFuture<WebSocket> future = connector.connect(session.endpoint,
                        properties.getConnectTimeout(), physical);
                session.connectFuture = future;
                future.whenComplete((socket, failure) -> {
                    if (failure != null) fail(physical, failure, "CONNECT_FAILURE");
                    else {
                        synchronized (session) {
                            if (!current(physical)) socket.abort();
                        }
                    }
                });
            } catch (RuntimeException failure) {
                fail(physical, failure, "CONNECT_FAILURE");
                if (!retry) throw failure;
            }
        }
    }

    private void fail(Physical physical, Throwable failure, String reason) {
        Session session = physical.session;
        synchronized (session) {
            if (!current(physical)) return;
            boolean recoverable = recoverable(failure);
            disconnectPhysical(session, physical);
            if (recoverable && (session.state == MarketConnectionState.CONNECTED
                    || session.state == MarketConnectionState.RECONNECTING)) {
                MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.reconnect_failures", "reason", reason);
                schedule(session, reason);
            } else {
                terminal(session, reason);
            }
        }
    }

    private static boolean recoverable(Throwable failure) {
        while (failure instanceof CompletionException && failure.getCause() != null) failure = failure.getCause();
        if (failure instanceof SSLException || failure instanceof IllegalArgumentException) return false;
        if (failure instanceof WebSocketHandshakeException handshake) {
            return handshake.getResponse().statusCode() >= 500;
        }
        return failure instanceof IOException || failure instanceof TimeoutException;
    }

    private void schedule(Session session, String reason) {
        if (!session.active || closed || session.pending != null) return;
        if (session.attempts >= properties.getReconnectMaxAttempts()) {
            MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.reconnect_exhausted");
            terminal(session, "RECONNECT_EXHAUSTED");
            return;
        }
        state(session, MarketConnectionState.RECONNECTING);
        if (!session.active || closed) return;
        int nextAttempt = session.attempts + 1;
        Duration delay = backoff.delay(nextAttempt);
        LOG.info("Binance WebSocket reconnect scheduled: subscription={}, attempt={}, delay={}, reason={}",
                session.key, nextAttempt, delay, reason);
        MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.reconnect_scheduled");
        session.pending = scheduler.schedule(() -> connect(session, true), delay);
    }

    private void terminal(Session session, String reason) {
        session.active = false;
        session.current = null;
        if (session.pending != null) session.pending.cancel();
        session.pending = null;
        sessions.remove(session.key, session);
        MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.failures", "reason", reason);
        LOG.warn("Binance WebSocket stopped: subscription={}, classification={}", session.key, reason);
        state(session, MarketConnectionState.FAILED);
    }

    private static void disconnectPhysical(Session session, Physical physical) {
        session.current = null;
        session.connectFuture = null;
        if (physical.socket != null) physical.socket.abort();
    }

    private boolean current(Physical physical) {
        return !closed && physical.session.active && physical.session.current == physical
                && physical.session.generation == physical.generation;
    }

    private void state(Session session, MarketConnectionState next) {
        if (session.state == next) return;
        session.state = next;
        MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.connection_states", "state", next.name());
        try {
            session.listener.onConnectionState(session.key, next);
        } catch (RuntimeException failure) {
            LOG.warn("Market stream connection listener failed: classification=LISTENER_FAILURE");
        }
    }

    @Override
    public void unsubscribe(MarketSymbol symbol, MarketInterval interval) {
        MarketSubscription key = new MarketSubscription(symbol, interval);
        Session session = sessions.get(key);
        if (session == null) return;
        try {
            stop(session);
        } finally {
            sessions.remove(key, session);
        }
    }

    private void stop(Session session) {
        synchronized (session) {
            if (!session.active) return;
            session.active = false;
            if (session.pending != null) session.pending.cancel();
            session.pending = null;
            Physical physical = session.current;
            session.current = null;
            if (session.connectFuture != null) session.connectFuture.cancel(true);
            session.connectFuture = null;
            state(session, MarketConnectionState.DISCONNECTED);
            if (physical != null && physical.socket != null) {
                WebSocket socket = physical.socket;
                try {
                    socket.sendClose(WebSocket.NORMAL_CLOSURE, "unsubscribe")
                            .whenComplete((ignored, failure) -> socket.abort());
                } catch (RuntimeException failure) {
                    socket.abort();
                }
            }
        }
    }

    @Override
    public void close() {
        Session[] snapshot;
        synchronized (this) {
            if (closed) return;
            closed = true;
            snapshot = sessions.values().toArray(Session[]::new);
            sessions.clear();
        }
        for (Session session : snapshot) stop(session);
        scheduler.close();
        if (ownedClient != null) ownedClient.shutdownNow();
    }

    private final class Session {
        final MarketSubscription key;
        final MarketStreamListener listener;
        final URI endpoint;
        boolean active = true;
        long generation;
        int attempts;
        MarketConnectionState state;
        Physical current;
        CompletableFuture<WebSocket> connectFuture;
        ReconnectScheduler.Cancellable pending;

        Session(MarketSubscription key, MarketStreamListener listener, URI endpoint) {
            this.key = key;
            this.listener = listener;
            this.endpoint = endpoint;
        }
    }

    private final class Physical implements WebSocket.Listener {
        final Session session;
        final long generation;
        final StringBuilder frame = new StringBuilder();
        WebSocket socket;
        boolean invalidLogged;
        boolean listenerFailureLogged;
        Instant receivedAt;

        Physical(Session session, long generation) {
            this.session = session;
            this.generation = generation;
        }

        @Override public void onOpen(WebSocket webSocket) {
            synchronized (session) {
                if (!current(this)) {
                    webSocket.abort();
                    return;
                }
                socket = webSocket;
                if (session.state == MarketConnectionState.RECONNECTING) {
                    MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.reconnect_successes");
                }
                state(session, MarketConnectionState.CONNECTED);
                if (current(this)) webSocket.request(1);
            }
        }

        @Override public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            synchronized (session) {
                if (!current(this) || session.state != MarketConnectionState.CONNECTED) {
                    return CompletableFuture.completedFuture(null);
                }
                if (frame.isEmpty()) receivedAt = clock.now();
                if (frame.length() + data.length() > MAX_FRAME_CHARS) {
                    frame.setLength(0);
                    MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.mapping_failures", "reason", "OVERSIZE");
                    disconnectPhysical(session, this);
                    terminal(session, "OVERSIZE");
                    return CompletableFuture.completedFuture(null);
                }
                frame.append(data);
                if (last) {
                    MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.messages");
                    try {
                        BinanceKlineStreamEvent event = json.readValue(frame.toString(), BinanceKlineStreamEvent.class);
                        MarketKline kline = mapper.fromWebSocket(event);
                        if (!session.key.symbol().equals(kline.symbol()) || session.key.interval() != kline.interval()) {
                            throw new IllegalArgumentException("Frame does not match subscription");
                        }
                        MarketKlineEnvelope envelope = new MarketKlineEnvelope(kline, MarketDataSource.BINANCE,
                                MarketDataChannel.WEBSOCKET, receivedAt, UUID.randomUUID().toString());
                        session.attempts = 0; // A rapid reconnect failure cannot reset the bounded episode.
                        try {
                            session.listener.onKline(envelope);
                        } catch (RuntimeException failure) {
                            MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.listener_failures");
                            if (!listenerFailureLogged) {
                                listenerFailureLogged = true;
                                LOG.warn("Market stream kline listener failed: classification=LISTENER_FAILURE; further warnings suppressed for this connection");
                            }
                        }
                    } catch (RuntimeException failure) {
                        MarketMetricRecorder.increment(meters, "qsp.market.binance.websocket.mapping_failures", "reason", "INVALID_FRAME");
                        if (!invalidLogged) {
                            invalidLogged = true;
                            LOG.warn("Binance WebSocket frame rejected: classification=INVALID_FRAME; further frame warnings suppressed for this connection");
                        }
                    } finally {
                        frame.setLength(0);
                        receivedAt = null;
                    }
                }
                if (current(this)) webSocket.request(1);
            }
            return CompletableFuture.completedFuture(null);
        }

        @Override public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            synchronized (session) {
                if (current(this)) {
                    disconnectPhysical(session, this);
                    if (statusCode == 1002 || statusCode == 1003 || statusCode == 1007 || statusCode == 1008) {
                        terminal(session, "PROTOCOL_FAILURE");
                    } else {
                        schedule(session, "REMOTE_CLOSE");
                    }
                }
            }
            return CompletableFuture.completedFuture(null);
        }

        @Override public void onError(WebSocket webSocket, Throwable error) {
            fail(this, error, "TRANSPORT_FAILURE");
        }
    }
}
