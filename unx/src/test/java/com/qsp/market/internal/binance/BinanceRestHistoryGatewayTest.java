package com.qsp.market.internal.binance;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.application.MarketHistoryException;
import com.qsp.market.application.MarketHistoryException.Classification;
import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import com.qsp.market.support.ThrowingMarketMeterRegistry;
import com.qsp.market.support.ThrowingMarketMeterRegistry.Failure;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BinanceRestHistoryGatewayTest {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final MarketInterval INTERVAL = MarketInterval.FIFTEEN_MINUTES;
    private static final long START = 1609459200000L;
    private static final long NEXT = 1609460100000L;
    private HttpServer server;
    private BinanceMarketProperties properties;
    private SimpleMeterRegistry meters;
    private final AtomicInteger calls = new AtomicInteger();
    private final AtomicReference<String> query = new AtomicReference<>();
    private final AtomicReference<Boolean> hasCredentials = new AtomicReference<>();
    private int status = 200;
    private String body = "[]";
    private String retryAfter;
    private CountDownLatch hold;

    @Test
    void metricFailureCannotPreventHistoryRequestOrMaskProviderFailure() {
        for (String name : List.of("qsp.market.binance.rest.requests", "qsp.market.binance.rest.latency")) {
            var failure = name.endsWith("latency") ? Failure.RECORD : Failure.INCREMENT;
            try (var broken = new ThrowingMarketMeterRegistry(name, failure)) {
                var gateway = new BinanceRestHistoryGateway(properties, () -> Instant.EPOCH, broken);
                assertEquals(List.of(), gateway.queryKlines(BTC, INTERVAL,
                        Instant.ofEpochMilli(START), Instant.ofEpochMilli(NEXT), 2));
            }
        }
        status = 400;
        try (var broken = new ThrowingMarketMeterRegistry("qsp.market.binance.rest.failures",
                Failure.INCREMENT)) {
            var gateway = new BinanceRestHistoryGateway(properties, () -> Instant.EPOCH, broken);
            assertEquals(Classification.CLIENT_REQUEST_ERROR,
                    assertThrows(MarketHistoryException.class, () -> gateway.queryKlines(BTC, INTERVAL,
                            Instant.ofEpochMilli(START), Instant.ofEpochMilli(NEXT), 2)).classification());
        }
    }

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v3/klines", this::respond);
        server.start();
        properties = new BinanceMarketProperties();
        properties.setEnabled(true);
        properties.setRestBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
        properties.setWebsocketBaseUrl("ws://127.0.0.1:9999");
        properties.setRestPageLimit(2);
        properties.setRequestTimeout(Duration.ofSeconds(2));
        meters = new SimpleMeterRegistry();
    }

    @AfterEach
    void stop() {
        if (hold != null) hold.countDown();
        if (server != null) server.stop(0);
        if (meters != null) meters.close();
    }

    private void respond(HttpExchange exchange) throws IOException {
        calls.incrementAndGet();
        query.set(exchange.getRequestURI().getRawQuery());
        hasCredentials.set(exchange.getRequestHeaders().containsKey("X-MBX-APIKEY")
                || exchange.getRequestURI().getRawQuery().contains("signature="));
        if (hold != null) {
            try {
                hold.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        if (retryAfter != null) exchange.getResponseHeaders().set("Retry-After", retryAfter);
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, payload.length);
        try (var output = exchange.getResponseBody()) {
            output.write(payload);
        } catch (IOException ignored) {
            // A timed-out client may close its socket while the mock is released.
        }
    }

    private BinanceRestHistoryGateway gateway() {
        return new BinanceRestHistoryGateway(properties, () -> Instant.parse("2021-01-01T00:00:00Z"), meters);
    }

    private List<MarketKline> query(long from, long to, int limit) {
        return gateway().queryKlines(BTC, INTERVAL, Instant.ofEpochMilli(from), Instant.ofEpochMilli(to), limit);
    }

    private static String row(long open, long close, String price) {
        return "[" + open + ",\"" + price + "\",\"9007199254740994.123456789012345678\","
                + "\"9007199254740992.123456789012345678\",\"" + price + "\","
                + "\"0.000000000000000001\"," + close + ",\"12345678901234567890.987654321\",42,"
                + "\"0.000000000000000001\",\"1.000000000000000000\",\"0\"]";
    }

    @Test
    void sendsOneBoundedPublicPageAndPreservesFacts() {
        body = "[" + row(START, NEXT - 1, "9007199254740993.123456789012345678") + "]";
        var result = query(START, NEXT, 1);
        assertEquals(1, calls.get());
        assertFalse(hasCredentials.get());
        assertEquals("symbol=BTCUSDT&interval=15m&startTime=" + START + "&endTime=" + (NEXT - 1)
                + "&limit=1", query.get());
        assertEquals(1, result.size());
        MarketKline kline = result.getFirst();
        assertEquals(KlineState.CLOSED, kline.state());
        assertEquals(Instant.ofEpochMilli(START), kline.openTime());
        assertEquals(Instant.ofEpochMilli(NEXT - 1), kline.closeTime());
        assertEquals("9007199254740993.123456789012345678", kline.openPrice().toPlainString());
        assertEquals("12345678901234567890.987654321", kline.quoteVolume().toPlainString());
        assertEquals("0.000000000000000001", kline.takerBuyBaseVolume().toPlainString());
        assertEquals("1.000000000000000000", kline.takerBuyQuoteVolume().toPlainString());
        assertNull(kline.sourceEventTime());
        assertEquals(1, meters.get("qsp.market.binance.rest.requests").counter().count());
        assertEquals(1, meters.get("qsp.market.binance.rest.latency").timer().count());
    }

    @Test
    void emptyIsSuccessAndFullPageDoesNotTriggerPagination() {
        assertTrue(query(START, NEXT + 900000 * 20, 2).isEmpty());
        body = "[" + row(START, NEXT - 1, "9007199254740993.123456789012345678")
                + "," + row(NEXT, NEXT + 900000 - 1, "9007199254740993.123456789012345678") + "]";
        assertEquals(2, query(START, NEXT + 900000 * 20, 2).size());
        assertEquals(2, calls.get());
    }

    @Test
    void filtersUnexpectedOutsideRowsAndIncompleteBoundary() {
        body = "[" + row(START - 900000, START - 1, "9007199254740993.123456789012345678")
                + "," + row(START, NEXT - 1, "9007199254740993.123456789012345678") + "]";
        assertEquals(START, query(START, NEXT, 2).getFirst().openTime().toEpochMilli());
        body = "[" + row(START, NEXT - 1, "9007199254740993.123456789012345678")
                + "," + row(NEXT, NEXT + 900000 - 1, "9007199254740993.123456789012345678") + "]";
        assertEquals(1, query(START, NEXT, 2).size());
        assertEquals(1, query(START, NEXT + 1, 2).size());
        body = "[" + row(NEXT, NEXT + 900000 - 1, "9007199254740993.123456789012345678") + "]";
        assertTrue(query(START, NEXT + 1, 2).isEmpty());
    }

    @Test
    void invalidInputsFailBeforeNetwork() {
        var gateway = gateway();
        assertThrows(IllegalArgumentException.class, () -> query(START, START, 1));
        assertThrows(IllegalArgumentException.class, () -> query(NEXT, START, 1));
        assertThrows(IllegalArgumentException.class, () -> query(START, NEXT, 0));
        assertThrows(IllegalArgumentException.class, () -> query(START, NEXT, 3));
        assertThrows(IllegalArgumentException.class, () -> gateway.queryKlines(
                new MarketSymbol("ETHUSDT"), INTERVAL, Instant.ofEpochMilli(START), Instant.ofEpochMilli(NEXT), 1));
        assertThrows(NullPointerException.class, () -> gateway.queryKlines(
                BTC, null, Instant.ofEpochMilli(START), Instant.ofEpochMilli(NEXT), 1));
        assertEquals(0, calls.get());
    }

    @Test
    void perRequestLookbackAcceptsExactMaximumAndRejectsLargerRangeBeforeHttp() {
        properties.setMaxHistoryLookback(Duration.ofHours(2));
        var gateway = gateway();
        Instant from = Instant.ofEpochMilli(START);
        assertThrows(IllegalArgumentException.class, () -> gateway.queryKlines(
                BTC, INTERVAL, from, from.plus(Duration.ofHours(2)).plusNanos(1), 1));
        assertEquals(0, calls.get());
        assertTrue(gateway.queryKlines(BTC, INTERVAL, from, from.plus(Duration.ofHours(2)), 1).isEmpty());
        assertEquals(1, calls.get());
    }

    @Test
    void rateLimitAndHttpErrorsAreTypedAndNotRetried() {
        status = 429;
        retryAfter = "12";
        assertFailure(Classification.RATE_LIMIT, Duration.ofSeconds(12));
        assertEquals(1, meters.get("qsp.market.binance.rate_limited").counter().count());
        retryAfter = "Fri, 01 Jan 2021 00:00:30 GMT";
        assertFailure(Classification.RATE_LIMIT, Duration.ofSeconds(30));
        retryAfter = "invalid";
        assertFailure(Classification.RATE_LIMIT, null);
        status = 400;
        assertFailure(Classification.CLIENT_REQUEST_ERROR, null);
        status = 503;
        assertFailure(Classification.SERVER_ERROR, null);
        assertEquals(5, calls.get());
    }

    @Test
    void malformedJsonRowsDecimalsAndInvariantsAreDistinguished() {
        body = "{";
        assertFailure(Classification.PROTOCOL_ERROR, null);
        body = "[{}]";
        assertFailure(Classification.PROTOCOL_ERROR, null);
        body = "[" + row(START, NEXT - 1, "bad") + "]";
        assertFailure(Classification.MAPPING_ERROR, null);
        body = "[" + row(START, START, "9007199254740993.123456789012345678") + "]";
        assertFailure(Classification.MAPPING_ERROR, null);
        assertEquals(4, calls.get());
    }

    @Test
    void duplicateAndOutOfOrderRowsAreProtocolErrors() {
        String first = row(START, NEXT - 1, "9007199254740993.123456789012345678");
        body = "[" + first + "," + first + "]";
        assertFailure(Classification.PROTOCOL_ERROR, null);
        body = "[" + row(NEXT, NEXT + 900000 - 1, "9007199254740993.123456789012345678")
                + "," + first + "]";
        assertFailure(Classification.PROTOCOL_ERROR, null);
    }

    @Test
    void fractionalFromBoundaryAndOversizedProviderPageAreEnforced() {
        String first = row(START, NEXT - 1, "9007199254740993.123456789012345678");
        body = "[" + first + "]";
        var gateway = gateway();
        assertTrue(gateway.queryKlines(BTC, INTERVAL, Instant.ofEpochMilli(START).plusNanos(1),
                Instant.ofEpochMilli(NEXT), 1).isEmpty());
        body = "[" + first + "," + row(NEXT, NEXT + 900000 - 1,
                "9007199254740993.123456789012345678") + "]";
        assertFailure(Classification.PROTOCOL_ERROR, null);
    }

    @Test
    void timeoutIsDistinctFromTransportFailure() {
        properties.setRequestTimeout(Duration.ofMillis(100));
        hold = new CountDownLatch(1);
        assertFailure(Classification.TIMEOUT, null);
        hold.countDown();
        hold = null;
        int port = server.getAddress().getPort();
        server.stop(0);
        properties.setRestBaseUrl("http://127.0.0.1:" + port);
        MarketHistoryException failure = assertThrows(MarketHistoryException.class,
                () -> query(START, NEXT, 1));
        assertEquals(Classification.TEMPORARY_TRANSPORT, failure.classification());
    }

    private void assertFailure(Classification classification, Duration retry) {
        MarketHistoryException failure = assertThrows(MarketHistoryException.class,
                () -> query(START, NEXT, 1));
        assertEquals(classification, failure.classification());
        assertEquals(retry, failure.retryAfter());
    }
}
