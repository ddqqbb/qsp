package com.qsp.market.internal.binance.mapper;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.dto.BinanceKlinePayload;
import com.qsp.market.internal.binance.dto.BinanceKlineStreamEvent;
import com.qsp.market.internal.binance.dto.BinanceRestKline;
import com.qsp.market.internal.binance.error.BinanceMappingException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Pure transport normalization. It neither accepts nor persists an authoritative close. */
public final class BinanceMarketMapper {
    private final BinanceSymbolTranslator symbols = new BinanceSymbolTranslator();
    private final BinanceIntervalTranslator intervals = new BinanceIntervalTranslator();

    public MarketKline fromWebSocket(BinanceKlineStreamEvent event) {
        if (event == null || event.kline() == null) {
            throw new BinanceMappingException("Missing Binance WebSocket kline");
        }
        BinanceKlinePayload kline = event.kline();
        MarketSymbol symbol = symbols.fromBinance(event.symbol());
        if (!symbol.equals(symbols.fromBinance(kline.symbol()))) {
            throw new BinanceMappingException("WebSocket envelope and kline symbols disagree");
        }
        if (kline.closed() == null) {
            throw new BinanceMappingException("Missing WebSocket closed flag");
        }
        return normalize(symbol, intervals.fromBinance(kline.interval()),
                epochMillis(kline.openTime(), "openTime"), epochMillis(kline.closeTime(), "closeTime"),
                kline.open(), kline.high(), kline.low(), kline.close(), kline.baseVolume(),
                kline.quoteVolume(), required(kline.tradeCount(), "tradeCount"),
                kline.takerBuyBaseVolume(), kline.takerBuyQuoteVolume(),
                kline.closed() ? KlineState.CLOSED : KlineState.OPEN,
                epochMillis(event.eventTime(), "eventTime"));
    }

    /** Only call with a confirmed historical query boundary; the row must end before it. */
    public MarketKline fromConfirmedHistoricalRest(
            BinanceRestKline row, MarketSymbol symbol, MarketInterval interval,
            Instant confirmedThroughExclusive) {
        if (row == null || confirmedThroughExclusive == null) {
            throw new BinanceMappingException("REST row and confirmed boundary are required");
        }
        String providerSymbol = symbols.toBinance(symbol);
        MarketSymbol normalizedSymbol = symbols.fromBinance(providerSymbol);
        MarketInterval normalizedInterval = intervals.fromBinance(intervals.toBinance(interval));
        Instant closeTime = epochMillis(row.closeTime(), "closeTime");
        if (!closeTime.isBefore(confirmedThroughExclusive)) {
            throw new BinanceMappingException("REST candle is not inside confirmed closed history");
        }
        return normalize(normalizedSymbol, normalizedInterval,
                epochMillis(row.openTime(), "openTime"), closeTime,
                row.open(), row.high(), row.low(), row.close(), row.baseVolume(),
                row.quoteVolume(), row.tradeCount(), row.takerBuyBaseVolume(),
                row.takerBuyQuoteVolume(), KlineState.CLOSED, null);
    }

    private static MarketKline normalize(
            MarketSymbol symbol, MarketInterval interval, Instant openTime, Instant closeTime,
            String open, String high, String low, String close, String baseVolume,
            String quoteVolume, long tradeCount, String takerBuyBaseVolume,
            String takerBuyQuoteVolume, KlineState state, Instant sourceEventTime) {
        if (Math.floorMod(openTime.toEpochMilli(), interval.duration().toMillis()) != 0) {
            throw new BinanceMappingException("Binance openTime is not aligned to the UTC interval");
        }
        try {
            return new MarketKline(UUID.randomUUID(), symbol, interval, openTime, closeTime,
                    decimal(open, "open"), decimal(high, "high"), decimal(low, "low"),
                    decimal(close, "close"), decimal(baseVolume, "baseVolume"),
                    decimal(quoteVolume, "quoteVolume"), tradeCount,
                    decimal(takerBuyBaseVolume, "takerBuyBaseVolume"),
                    decimal(takerBuyQuoteVolume, "takerBuyQuoteVolume"), state, sourceEventTime);
        } catch (IllegalArgumentException exception) {
            throw new BinanceMappingException("Invalid normalized Binance kline", exception);
        }
    }

    private static BigDecimal decimal(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new BinanceMappingException("Missing Binance decimal: " + field);
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException exception) {
            throw new BinanceMappingException("Invalid Binance decimal: " + field, exception);
        }
    }

    private static long required(Long value, String field) {
        if (value == null) {
            throw new BinanceMappingException("Missing Binance integer: " + field);
        }
        return value;
    }

    private static Instant epochMillis(Long value, String field) {
        return epochMillis(required(value, field), field);
    }

    private static Instant epochMillis(long value, String field) {
        if (value < 0) {
            throw new BinanceMappingException("Invalid Binance epoch milliseconds: " + field);
        }
        return Instant.ofEpochMilli(value);
    }
}
