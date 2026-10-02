package com.qsp.market.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable normalized market fact. Natural identity is {@link KlineKey}, not {@code id}. */
public final class MarketKline {

    private final UUID id;
    private final MarketSymbol symbol;
    private final MarketInterval interval;
    private final Instant openTime;
    private final Instant closeTime;
    private final BigDecimal openPrice;
    private final BigDecimal highPrice;
    private final BigDecimal lowPrice;
    private final BigDecimal closePrice;
    private final BigDecimal baseVolume;
    private final BigDecimal quoteVolume;
    private final long tradeCount;
    private final BigDecimal takerBuyBaseVolume;
    private final BigDecimal takerBuyQuoteVolume;
    private final KlineState state;
    private final Instant sourceEventTime;

    public MarketKline(
            UUID id,
            MarketSymbol symbol,
            MarketInterval interval,
            Instant openTime,
            Instant closeTime,
            BigDecimal openPrice,
            BigDecimal highPrice,
            BigDecimal lowPrice,
            BigDecimal closePrice,
            BigDecimal baseVolume,
            BigDecimal quoteVolume,
            long tradeCount,
            BigDecimal takerBuyBaseVolume,
            BigDecimal takerBuyQuoteVolume,
            KlineState state,
            Instant sourceEventTime) {
        this.id = Objects.requireNonNull(id, "id");
        this.symbol = Objects.requireNonNull(symbol, "symbol");
        this.interval = Objects.requireNonNull(interval, "interval");
        this.openTime = Objects.requireNonNull(openTime, "openTime");
        this.closeTime = Objects.requireNonNull(closeTime, "closeTime");
        this.openPrice = Objects.requireNonNull(openPrice, "openPrice");
        this.highPrice = Objects.requireNonNull(highPrice, "highPrice");
        this.lowPrice = Objects.requireNonNull(lowPrice, "lowPrice");
        this.closePrice = Objects.requireNonNull(closePrice, "closePrice");
        this.baseVolume = Objects.requireNonNull(baseVolume, "baseVolume");
        this.quoteVolume = Objects.requireNonNull(quoteVolume, "quoteVolume");
        this.tradeCount = tradeCount;
        this.takerBuyBaseVolume = Objects.requireNonNull(takerBuyBaseVolume, "takerBuyBaseVolume");
        this.takerBuyQuoteVolume = Objects.requireNonNull(takerBuyQuoteVolume, "takerBuyQuoteVolume");
        this.state = Objects.requireNonNull(state, "state");
        this.sourceEventTime = sourceEventTime;

        if (!openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("openTime must precede closeTime");
        }
        requirePositive(openPrice, "openPrice");
        requirePositive(highPrice, "highPrice");
        requirePositive(lowPrice, "lowPrice");
        requirePositive(closePrice, "closePrice");
        if (highPrice.compareTo(openPrice) < 0 || highPrice.compareTo(closePrice) < 0
                || highPrice.compareTo(lowPrice) < 0) {
            throw new IllegalArgumentException("highPrice must be the highest OHLC value");
        }
        if (lowPrice.compareTo(openPrice) > 0 || lowPrice.compareTo(closePrice) > 0) {
            throw new IllegalArgumentException("lowPrice must be the lowest OHLC value");
        }
        requireNonNegative(baseVolume, "baseVolume");
        requireNonNegative(quoteVolume, "quoteVolume");
        requireNonNegative(takerBuyBaseVolume, "takerBuyBaseVolume");
        requireNonNegative(takerBuyQuoteVolume, "takerBuyQuoteVolume");
        if (tradeCount < 0) {
            throw new IllegalArgumentException("tradeCount must be non-negative");
        }
        if (takerBuyBaseVolume.compareTo(baseVolume) > 0) {
            throw new IllegalArgumentException("takerBuyBaseVolume exceeds baseVolume");
        }
    }

    private static void requirePositive(BigDecimal value, String name) {
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }

    private static void requireNonNegative(BigDecimal value, String name) {
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must be non-negative");
        }
    }

    public KlineKey key() { return new KlineKey(symbol, interval, openTime); }
    public UUID id() { return id; }
    public MarketSymbol symbol() { return symbol; }
    public MarketInterval interval() { return interval; }
    public Instant openTime() { return openTime; }
    public Instant closeTime() { return closeTime; }
    public BigDecimal openPrice() { return openPrice; }
    public BigDecimal highPrice() { return highPrice; }
    public BigDecimal lowPrice() { return lowPrice; }
    public BigDecimal closePrice() { return closePrice; }
    public BigDecimal baseVolume() { return baseVolume; }
    public BigDecimal quoteVolume() { return quoteVolume; }
    public long tradeCount() { return tradeCount; }
    public BigDecimal takerBuyBaseVolume() { return takerBuyBaseVolume; }
    public BigDecimal takerBuyQuoteVolume() { return takerBuyQuoteVolume; }
    public KlineState state() { return state; }
    public Instant sourceEventTime() { return sourceEventTime; }
}
