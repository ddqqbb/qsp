package com.qsp.market.internal.binance.websocket;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.application.MarketKlineEnvelope;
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
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

/** One public Spot WebSocket per logical subscription. No automatic reconnect in B01. */
public final class BinanceWebSocketMarketStreamGateway implements MarketStreamGateway {
    private static final Logger LOG = LoggerFactory.getLogger(BinanceWebSocketMarketStreamGateway.class);
    private static final int MAX_FRAME_CHARS = 1_048_576;
    private final BinanceMarketProperties properties;
    private final QspClock clock;
    private final MeterRegistry meters;
    private final HttpClient client;
    private final BinanceKlineTopic topics = new BinanceKlineTopic();
    private final BinanceMarketMapper mapper = new BinanceMarketMapper();
    private final JsonMapper json = new JsonMapper();
    private final Map<MarketSubscription, Session> sessions = new ConcurrentHashMap<>();
    private boolean closed;

    public BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties,
                                               QspClock clock, MeterRegistry meters) {
        this(properties, clock, meters, HttpClient.newBuilder()
                .connectTimeout(properties.getConnectTimeout()).build());
    }

    /** Client injection also keeps local mock tests independent of the public network. */
    public BinanceWebSocketMarketStreamGateway(BinanceMarketProperties properties,
                                               QspClock clock, MeterRegistry meters, HttpClient client) {
        this.properties = Objects.requireNonNull(properties);
        this.clock = Objects.requireNonNull(clock);
        this.meters = Objects.requireNonNull(meters);
        this.client = Objects.requireNonNull(client);
        properties.validate();
        if (!properties.isEnabled()) {
            throw new IllegalArgumentException("Binance stream gateway requires enabled configuration");
        }
        Gauge.builder("qsp.market.binance.websocket.active_subscriptions", sessions, Map::size)
                .register(meters);
    }

    @Override
    public void subscribe(MarketSymbol symbol, MarketInterval interval, MarketStreamListener listener) {
        MarketSubscription key = new MarketSubscription(symbol, interval);
        Objects.requireNonNull(listener, "listener");
        // All provider validation happens before registry mutation or network activity.
        String topic = topics.forSubscription(key);
        URI endpoint = URI.create(properties.getWebsocketBaseUrl().replaceAll("/+$", "") + "/ws/" + topic);
        Session session = new Session(key, listener);
        synchronized (this) {
            if (closed) {
                throw new IllegalStateException("Market stream gateway is closed");
            }
            if (sessions.containsKey(key)) {
                throw new IllegalStateException("Market subscription already exists: " + key);
            }
            sessions.put(key, session);
        }
        notifyState(session, MarketConnectionState.DISCONNECTED);
        notifyState(session, MarketConnectionState.CONNECTING);
        meters.counter("qsp.market.binance.websocket.connection_attempts").increment();
        try {
            client.newWebSocketBuilder().connectTimeout(properties.getConnectTimeout())
                    .buildAsync(endpoint, session).whenComplete((socket, failure) -> {
                        if (failure != null && session.active.get()) {
                            terminate(session, MarketConnectionState.FAILED);
                            LOG.warn("Binance WebSocket connection failed: classification=CONNECT_FAILURE");
                        } else if (!session.active.get()) {
                            if (socket != null) socket.abort();
                        }
                    });
        } catch (RuntimeException failure) {
            terminate(session, MarketConnectionState.FAILED);
            throw failure;
        }
    }

    @Override
    public void unsubscribe(MarketSymbol symbol, MarketInterval interval) {
        MarketSubscription key = new MarketSubscription(symbol, interval);
        Session session;
        synchronized (this) {
            session = sessions.remove(key);
        }
        if (session != null) {
            session.active.set(false);
            notifyState(session, MarketConnectionState.DISCONNECTED);
            WebSocket socket = session.socket;
            if (socket != null) {
                socket.sendClose(WebSocket.NORMAL_CLOSURE, "unsubscribe")
                        .whenComplete((ignored, failure) -> socket.abort());
            }
        }
    }

    @Override
    public void close() {
        MarketSubscription[] keys;
        synchronized (this) {
            if (closed) return;
            closed = true;
            keys = sessions.keySet().toArray(MarketSubscription[]::new);
        }
        for (MarketSubscription key : keys) {
            unsubscribe(key.symbol(), key.interval());
        }
    }

    private void terminate(Session session, MarketConnectionState state) {
        if (!session.active.compareAndSet(true, false)) return;
        synchronized (this) {
            sessions.remove(session.key, session);
        }
        notifyState(session, state);
        if (state == MarketConnectionState.FAILED && session.socket != null) {
            session.socket.abort();
        }
    }

    private void notifyState(Session session, MarketConnectionState state) {
        meters.counter("qsp.market.binance.websocket.connection_states", "state", state.name()).increment();
        try {
            session.listener.onConnectionState(session.key, state);
        } catch (RuntimeException failure) {
            LOG.warn("Market stream connection listener failed: classification=LISTENER_FAILURE");
        }
    }

    private final class Session implements WebSocket.Listener {
        private final MarketSubscription key;
        private final MarketStreamListener listener;
        private final StringBuilder frame = new StringBuilder();
        private volatile WebSocket socket;
        private final AtomicBoolean active = new AtomicBoolean(true);
        private final AtomicBoolean invalidLogged = new AtomicBoolean();
        private final AtomicBoolean listenerFailureLogged = new AtomicBoolean();
        private Instant receivedAt;

        private Session(MarketSubscription key, MarketStreamListener listener) {
            this.key = key;
            this.listener = listener;
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            socket = webSocket;
            if (active.get()) {
                notifyState(this, MarketConnectionState.CONNECTED);
                webSocket.request(1);
            } else {
                webSocket.abort();
            }
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            if (!active.get()) return CompletableFuture.completedFuture(null);
            if (frame.isEmpty()) receivedAt = clock.now();
            if (frame.length() + data.length() > MAX_FRAME_CHARS) {
                frame.setLength(0);
                meters.counter("qsp.market.binance.websocket.mapping_failures", "reason", "OVERSIZE").increment();
                // An oversized fragmented message cannot be safely continued.
                terminate(this, MarketConnectionState.FAILED);
                return CompletableFuture.completedFuture(null);
            }
            frame.append(data);
            if (last) {
                meters.counter("qsp.market.binance.websocket.messages").increment();
                try {
                    BinanceKlineStreamEvent event = json.readValue(frame.toString(), BinanceKlineStreamEvent.class);
                    MarketKline kline = mapper.fromWebSocket(event);
                    if (!key.symbol().equals(kline.symbol()) || key.interval() != kline.interval()) {
                        throw new IllegalArgumentException("Frame does not match subscription");
                    }
                    MarketKlineEnvelope envelope = new MarketKlineEnvelope(kline, MarketDataSource.BINANCE,
                            MarketDataChannel.WEBSOCKET, receivedAt, UUID.randomUUID().toString());
                    if (active.get()) {
                        try {
                            listener.onKline(envelope);
                        } catch (RuntimeException failure) {
                            meters.counter("qsp.market.binance.websocket.listener_failures").increment();
                            if (listenerFailureLogged.compareAndSet(false, true)) {
                                LOG.warn("Market stream kline listener failed: classification=LISTENER_FAILURE; further warnings suppressed for this connection");
                            }
                        }
                    }
                } catch (RuntimeException failure) {
                    meters.counter("qsp.market.binance.websocket.mapping_failures", "reason", "INVALID_FRAME").increment();
                    if (invalidLogged.compareAndSet(false, true)) {
                        LOG.warn("Binance WebSocket frame rejected: classification=INVALID_FRAME; further frame warnings suppressed for this connection");
                    }
                } finally {
                    frame.setLength(0);
                    receivedAt = null;
                }
            }
            if (active.get()) webSocket.request(1);
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            if (active.get()) terminate(this, MarketConnectionState.DISCONNECTED);
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            if (active.get()) terminate(this, MarketConnectionState.FAILED);
        }
    }
}
