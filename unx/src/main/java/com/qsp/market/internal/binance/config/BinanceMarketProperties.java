package com.qsp.market.internal.binance.config;

import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.mapper.BinanceIntervalTranslator;
import com.qsp.market.internal.binance.mapper.BinanceSymbolTranslator;
import jakarta.annotation.PostConstruct;
import java.net.URI;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Public market transport settings. Validation creates no transport or connection. */
@ConfigurationProperties(prefix = "qsp.market.binance")
public class BinanceMarketProperties {
    private boolean enabled;
    private String restBaseUrl;
    private String websocketBaseUrl;
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration requestTimeout = Duration.ofSeconds(10);
    private Duration maxHistoryLookback = Duration.ofDays(30);
    private Duration reconnectInitialDelay = Duration.ofSeconds(1);
    private Duration reconnectMaxDelay = Duration.ofSeconds(30);
    private int reconnectMaxAttempts = 5;
    private double reconnectJitterRatio = 0.1;
    private int restPageLimit = 500;
    private List<String> symbols = List.of("BTCUSDT");
    private List<String> intervals = List.of("15m");

    @PostConstruct
    public void validate() {
        if (enabled) {
            validateUrl(restBaseUrl, "restBaseUrl", Set.of("http", "https"));
            validateUrl(websocketBaseUrl, "websocketBaseUrl", Set.of("ws", "wss"));
        }
        positive(connectTimeout, "connectTimeout");
        positive(requestTimeout, "requestTimeout");
        positive(maxHistoryLookback, "maxHistoryLookback");
        positive(reconnectInitialDelay, "reconnectInitialDelay");
        positive(reconnectMaxDelay, "reconnectMaxDelay");
        if (reconnectMaxDelay.compareTo(reconnectInitialDelay) < 0) {
            throw new IllegalArgumentException("reconnectMaxDelay must be >= reconnectInitialDelay");
        }
        if (reconnectMaxAttempts < 1) {
            throw new IllegalArgumentException("reconnectMaxAttempts must be positive");
        }
        if (!Double.isFinite(reconnectJitterRatio) || reconnectJitterRatio < 0 || reconnectJitterRatio > 0.25) {
            throw new IllegalArgumentException("reconnectJitterRatio must be within 0..0.25");
        }
        if (restPageLimit < 1 || restPageLimit > 1000) {
            throw new IllegalArgumentException("restPageLimit must be within 1..1000");
        }
        if (symbols == null || symbols.isEmpty() || intervals == null || intervals.isEmpty()) {
            throw new IllegalArgumentException("At least one Binance symbol and interval are required");
        }
        var symbolTranslator = new BinanceSymbolTranslator();
        var intervalTranslator = new BinanceIntervalTranslator();
        Set<MarketSymbol> canonicalSymbols = new HashSet<>();
        for (String raw : symbols) {
            MarketSymbol symbol;
            try {
                symbol = new MarketSymbol(raw);
            } catch (RuntimeException exception) {
                throw new IllegalArgumentException("Invalid configured Binance symbol", exception);
            }
            symbolTranslator.toBinance(symbol);
            if (!canonicalSymbols.add(symbol)) {
                throw new IllegalArgumentException("Duplicate configured Binance symbol: " + symbol.value());
            }
        }
        Set<String> canonicalIntervals = new HashSet<>();
        for (String raw : intervals) {
            String token = intervalTranslator.toBinance(intervalTranslator.fromBinance(raw));
            if (!canonicalIntervals.add(token)) {
                throw new IllegalArgumentException("Duplicate configured Binance interval: " + token);
            }
        }
    }

    private static void positive(Duration value, String field) {
        if (value == null || value.isNegative() || value.isZero()) {
            throw new IllegalArgumentException(field + " must be positive");
        }
    }

    private static void validateUrl(String raw, String field, Set<String> schemes) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(field + " is required when Binance is enabled");
        }
        try {
            URI uri = URI.create(raw);
            if (!schemes.contains(uri.getScheme()) || uri.getHost() == null
                    || uri.getUserInfo() != null || uri.getFragment() != null) {
                throw new IllegalArgumentException(field + " must be a valid public endpoint URL");
            }
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(field + " must be a valid public endpoint URL", exception);
        }
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getRestBaseUrl() { return restBaseUrl; }
    public void setRestBaseUrl(String restBaseUrl) { this.restBaseUrl = restBaseUrl; }
    public String getWebsocketBaseUrl() { return websocketBaseUrl; }
    public void setWebsocketBaseUrl(String websocketBaseUrl) { this.websocketBaseUrl = websocketBaseUrl; }
    public Duration getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(Duration connectTimeout) { this.connectTimeout = connectTimeout; }
    public Duration getRequestTimeout() { return requestTimeout; }
    public void setRequestTimeout(Duration requestTimeout) { this.requestTimeout = requestTimeout; }
    public Duration getMaxHistoryLookback() { return maxHistoryLookback; }
    public void setMaxHistoryLookback(Duration maxHistoryLookback) { this.maxHistoryLookback = maxHistoryLookback; }
    public Duration getReconnectInitialDelay() { return reconnectInitialDelay; }
    public void setReconnectInitialDelay(Duration reconnectInitialDelay) { this.reconnectInitialDelay = reconnectInitialDelay; }
    public Duration getReconnectMaxDelay() { return reconnectMaxDelay; }
    public void setReconnectMaxDelay(Duration reconnectMaxDelay) { this.reconnectMaxDelay = reconnectMaxDelay; }
    public int getReconnectMaxAttempts() { return reconnectMaxAttempts; }
    public void setReconnectMaxAttempts(int reconnectMaxAttempts) { this.reconnectMaxAttempts = reconnectMaxAttempts; }
    public double getReconnectJitterRatio() { return reconnectJitterRatio; }
    public void setReconnectJitterRatio(double reconnectJitterRatio) { this.reconnectJitterRatio = reconnectJitterRatio; }
    public int getRestPageLimit() { return restPageLimit; }
    public void setRestPageLimit(int restPageLimit) { this.restPageLimit = restPageLimit; }
    public List<String> getSymbols() { return symbols; }
    public void setSymbols(List<String> symbols) { this.symbols = symbols; }
    public List<String> getIntervals() { return intervals; }
    public void setIntervals(List<String> intervals) { this.intervals = intervals; }
}
