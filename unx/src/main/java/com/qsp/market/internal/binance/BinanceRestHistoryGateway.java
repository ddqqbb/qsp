package com.qsp.market.internal.binance;

import com.qsp.common.time.QspClock;
import com.qsp.market.application.MarketHistoryGateway;
import com.qsp.market.application.MarketHistoryException;
import com.qsp.market.application.MarketHistoryException.Classification;
import com.qsp.market.application.MarketMetricRecorder;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.config.BinanceMarketProperties;
import com.qsp.market.internal.binance.dto.BinanceRestKline;
import com.qsp.market.internal.binance.error.BinanceMappingException;
import com.qsp.market.internal.binance.mapper.BinanceIntervalTranslator;
import com.qsp.market.internal.binance.mapper.BinanceMarketMapper;
import com.qsp.market.internal.binance.mapper.BinanceSymbolTranslator;
import io.micrometer.core.instrument.MeterRegistry;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A single public Spot history page, without persistence, events or hidden pagination. */
public final class BinanceRestHistoryGateway implements MarketHistoryGateway {
    private static final Logger LOG = LoggerFactory.getLogger(BinanceRestHistoryGateway.class);
    private static final Duration MAX_RETRY_AFTER = Duration.ofDays(1);
    private final BinanceMarketProperties properties;
    private final HttpClient client;
    private final QspClock clock;
    private final MeterRegistry meters;
    private final JsonMapper json = new JsonMapper();
    private final BinanceMarketMapper mapper = new BinanceMarketMapper();
    private final BinanceSymbolTranslator symbols = new BinanceSymbolTranslator();
    private final BinanceIntervalTranslator intervals = new BinanceIntervalTranslator();

    public BinanceRestHistoryGateway(BinanceMarketProperties properties, QspClock clock, MeterRegistry meters) {
        this.properties = Objects.requireNonNull(properties);
        this.clock = Objects.requireNonNull(clock);
        this.meters = Objects.requireNonNull(meters);
        properties.validate();
        if (!properties.isEnabled()) {
            throw new IllegalArgumentException("Binance history gateway requires enabled configuration");
        }
        this.client = HttpClient.newBuilder().connectTimeout(properties.getConnectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER).build();
        MarketMetricRecorder.register("qsp.market.binance.rest.latency",
                () -> meters.timer("qsp.market.binance.rest.latency", "operation", "klines"));
    }

    @Override
    public List<MarketKline> queryKlines(MarketSymbol symbol, MarketInterval interval,
                                         Instant fromInclusive, Instant toExclusive, int limit) {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(fromInclusive, "fromInclusive");
        Objects.requireNonNull(toExclusive, "toExclusive");
        if (!fromInclusive.isBefore(toExclusive) || limit < 1 || limit > properties.getRestPageLimit()
                || limit > 1000) {
            throw new IllegalArgumentException("Invalid Binance history range or page limit");
        }
        if (Duration.between(fromInclusive, toExclusive).compareTo(properties.getMaxHistoryLookback()) > 0) {
            throw new IllegalArgumentException("Binance history range exceeds maxHistoryLookback");
        }
        String providerSymbol = symbols.toBinance(symbol);
        String providerInterval = intervals.toBinance(interval);
        long startMillis;
        long endMillis;
        try {
            startMillis = fromInclusive.toEpochMilli();
            endMillis = toExclusive.minusNanos(1).toEpochMilli();
        } catch (ArithmeticException | java.time.DateTimeException exception) {
            throw new IllegalArgumentException("History boundary cannot be represented in epoch milliseconds", exception);
        }
        if (startMillis < 0 || endMillis < startMillis) {
            throw new IllegalArgumentException("History boundary is outside provider milliseconds");
        }
        URI uri = URI.create(properties.getRestBaseUrl().replaceAll("/+$", "")
                + "/api/v3/klines?symbol=" + providerSymbol + "&interval=" + providerInterval
                + "&startTime=" + startMillis + "&endTime=" + endMillis + "&limit=" + limit);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(properties.getRequestTimeout())
                .header("Accept", "application/json").GET().build();
        MarketMetricRecorder.increment(meters, "qsp.market.binance.rest.requests", "operation", "klines");
        try {
            return MarketMetricRecorder.timed(
                    () -> execute(request, symbol, interval, fromInclusive, toExclusive, limit),
                    meters, "qsp.market.binance.rest.latency", "operation", "klines");
        } catch (MarketHistoryException exception) {
            MarketMetricRecorder.increment(meters, "qsp.market.binance.rest.failures", "classification",
                    exception.classification().name());
            if (exception.classification() == Classification.RATE_LIMIT) {
                MarketMetricRecorder.increment(meters, "qsp.market.binance.rate_limited");
            }
            LOG.warn("Binance history request failed: operation=klines classification={} status={}",
                    exception.classification(), exception.httpStatus());
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Unexpected history gateway failure", exception);
        }
    }

    private List<MarketKline> execute(HttpRequest request, MarketSymbol symbol, MarketInterval interval,
                                      Instant fromInclusive, Instant toExclusive, int limit) {
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException exception) {
            throw failure(Classification.TIMEOUT, null, null, exception);
        } catch (IOException exception) {
            throw failure(Classification.TEMPORARY_TRANSPORT, null, null, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw failure(Classification.TEMPORARY_TRANSPORT, null, null, exception);
        }
        int status = response.statusCode();
        if (status == 429) {
            Duration retryAfter = parseRetryAfter(response.headers().firstValue("Retry-After").orElse(null));
            throw failure(Classification.RATE_LIMIT, status, retryAfter, null);
        }
        if (status >= 400 && status < 500) {
            throw failure(Classification.CLIENT_REQUEST_ERROR, status, null, null);
        }
        if (status >= 500) {
            throw failure(Classification.SERVER_ERROR, status, null, null);
        }
        if (status < 200 || status >= 300) {
            throw failure(Classification.PROTOCOL_ERROR, status, null, null);
        }
        JsonNode root;
        try {
            root = json.readTree(response.body());
        } catch (JacksonException | IllegalArgumentException exception) {
            throw failure(Classification.PROTOCOL_ERROR, status, null, exception);
        }
        if (root == null || !root.isArray()) {
            throw failure(Classification.PROTOCOL_ERROR, status, null, null);
        }
        if (root.size() > limit) {
            throw failure(Classification.PROTOCOL_ERROR, status, null, null);
        }
        List<MarketKline> result = new ArrayList<>();
        long previousOpen = -1;
        for (JsonNode node : root) {
            BinanceRestKline row;
            try {
                row = BinanceRestKline.fromJson(node);
            } catch (BinanceMappingException exception) {
                throw failure(Classification.PROTOCOL_ERROR, status, null, exception);
            }
            if (row.openTime() <= previousOpen) {
                throw failure(Classification.PROTOCOL_ERROR, status, null, null);
            }
            previousOpen = row.openTime();
            Instant open = Instant.ofEpochMilli(row.openTime());
            if (open.isBefore(fromInclusive) || !open.isBefore(toExclusive)
                    || !Instant.ofEpochMilli(row.closeTime()).isBefore(toExclusive)) {
                continue;
            }
            try {
                result.add(mapper.fromConfirmedHistoricalRest(row, symbol, interval, toExclusive));
            } catch (BinanceMappingException exception) {
                throw failure(Classification.MAPPING_ERROR, status, null, exception);
            }
        }
        return List.copyOf(result);
    }

    private Duration parseRetryAfter(String raw) {
        if (raw == null) return null;
        try {
            Duration value = Duration.ofSeconds(Long.parseLong(raw.trim()));
            return value.isNegative() ? null : min(value, MAX_RETRY_AFTER);
        } catch (NumberFormatException ignored) {
            try {
                Instant date = ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
                Duration value = Duration.between(clock.now(), date);
                return value.isNegative() ? Duration.ZERO : min(value, MAX_RETRY_AFTER);
            } catch (DateTimeParseException exception) {
                return null;
            }
        }
    }

    private static Duration min(Duration first, Duration second) {
        return first.compareTo(second) <= 0 ? first : second;
    }

    private static MarketHistoryException failure(Classification classification, Integer status,
                                                   Duration retryAfter, Throwable cause) {
        return new MarketHistoryException(classification, status, retryAfter, cause);
    }
}
