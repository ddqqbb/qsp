package com.qsp.market.internal.binance;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.internal.binance.dto.BinanceKlineStreamEvent;
import com.qsp.market.internal.binance.dto.BinanceRestKline;
import com.qsp.market.internal.binance.error.BinanceMappingException;
import com.qsp.market.internal.binance.mapper.BinanceIntervalTranslator;
import com.qsp.market.internal.binance.mapper.BinanceMarketMapper;
import com.qsp.market.internal.binance.mapper.BinanceSymbolTranslator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class BinanceMarketMapperTest {
    private final JsonMapper json = new JsonMapper();
    private final BinanceMarketMapper mapper = new BinanceMarketMapper();
    private final MarketSymbol btc = new MarketSymbol("BTCUSDT");

    @Test
    void symbolAndIntervalTranslationsHaveNoFallback() {
        var symbols = new BinanceSymbolTranslator();
        assertEquals("BTCUSDT", symbols.toBinance(btc));
        assertEquals(btc, symbols.fromBinance("btcusdt"));
        assertThrows(BinanceMappingException.class, () -> symbols.fromBinance("ETHUSDT"));
        assertThrows(BinanceMappingException.class, () -> symbols.fromBinance("BTC-USDT"));
        assertThrows(BinanceMappingException.class, () -> symbols.toBinance(new MarketSymbol("ETHUSDT")));

        var intervals = new BinanceIntervalTranslator();
        Map<MarketInterval, String> expected = Map.of(
                MarketInterval.ONE_MINUTE, "1m", MarketInterval.FIVE_MINUTES, "5m",
                MarketInterval.FIFTEEN_MINUTES, "15m", MarketInterval.THIRTY_MINUTES, "30m",
                MarketInterval.ONE_HOUR, "1h", MarketInterval.FOUR_HOURS, "4h",
                MarketInterval.ONE_DAY, "1d");
        assertEquals(MarketInterval.values().length, expected.size());
        expected.forEach((interval, token) -> {
            assertEquals(token, intervals.toBinance(interval));
            assertEquals(interval, intervals.fromBinance(token));
        });
        assertThrows(BinanceMappingException.class, () -> intervals.fromBinance("2m"));
        assertThrows(BinanceMappingException.class, () -> intervals.fromBinance("15M"));
    }

    @Test
    void websocketOpenClosedTimeAndDecimalsStayExact() throws Exception {
        MarketKline open = mapper.fromWebSocket(ws("websocket-open-kline.json"));
        MarketKline closed = mapper.fromWebSocket(ws("websocket-closed-kline.json"));
        assertEquals(KlineState.OPEN, open.state());
        assertEquals(KlineState.CLOSED, closed.state());
        assertEquals(Instant.ofEpochMilli(1609459259999L), open.sourceEventTime());
        assertEquals(Instant.ofEpochMilli(1609460100000L), closed.sourceEventTime());
        assertEquals(Instant.ofEpochMilli(1609459200000L), closed.openTime());
        assertEquals(Instant.ofEpochMilli(1609460099999L), closed.closeTime());
        assertEquals(new BigDecimal("9007199254740993.123456789012345678"), closed.openPrice());
        assertEquals(new BigDecimal("9007199254740994.123456789012345678"), closed.highPrice());
        assertEquals(new BigDecimal("9007199254740992.123456789012345678"), closed.lowPrice());
        assertEquals(new BigDecimal("9007199254740993.000000000000000001"), closed.closePrice());
        assertEquals(new BigDecimal("0.000000000000000001"), closed.baseVolume());
        assertEquals(new BigDecimal("12345678901234567890.987654321"), closed.quoteVolume());
        assertEquals(42, closed.tradeCount());
        assertEquals(new BigDecimal("0.000000000000000001"), closed.takerBuyBaseVolume());
        assertEquals(new BigDecimal("1.000000000000000000"), closed.takerBuyQuoteVolume());
        assertEquals(closed.key(), open.key());
    }

    @Test
    void unknownFieldsAreIgnoredButKnownFieldsAreRequired() throws Exception {
        assertEquals(KlineState.CLOSED, mapper.fromWebSocket(ws("websocket-with-unknown-field.json")).state());
        assertThrows(BinanceMappingException.class, () -> mapper.fromWebSocket(ws("websocket-malformed-kline.json")));
        assertThrows(BinanceMappingException.class,
                () -> mapper.fromWebSocket(json.readValue("{\"s\":\"BTCUSDT\"}", BinanceKlineStreamEvent.class)));
    }

    @Test
    void restConfirmedClosedMatchesWebsocketCoreFacts() throws Exception {
        BinanceRestKline row = rest("rest-history-kline.json");
        MarketKline rest = mapper.fromConfirmedHistoricalRest(
                row, btc, MarketInterval.FIFTEEN_MINUTES, Instant.ofEpochMilli(1609460100000L));
        MarketKline ws = mapper.fromWebSocket(ws("websocket-closed-kline.json"));
        assertEquals(KlineState.CLOSED, rest.state());
        assertNull(rest.sourceEventTime());
        assertEquals(ws.key(), rest.key());
        assertEquals(ws.closeTime(), rest.closeTime());
        assertEquals(ws.openPrice(), rest.openPrice());
        assertEquals(ws.highPrice(), rest.highPrice());
        assertEquals(ws.lowPrice(), rest.lowPrice());
        assertEquals(ws.closePrice(), rest.closePrice());
        assertEquals(ws.baseVolume(), rest.baseVolume());
        assertEquals(ws.quoteVolume(), rest.quoteVolume());
        assertEquals(ws.tradeCount(), rest.tradeCount());
        assertEquals(ws.takerBuyBaseVolume(), rest.takerBuyBaseVolume());
        assertEquals(ws.takerBuyQuoteVolume(), rest.takerBuyQuoteVolume());
        assertThrows(BinanceMappingException.class, () -> mapper.fromConfirmedHistoricalRest(
                row, btc, MarketInterval.FIFTEEN_MINUTES, rowCloseTime(row)));
    }

    @Test
    void invalidPayloadsFailInsteadOfBeingRepaired() throws Exception {
        String base = resource("websocket-closed-kline.json");
        assertWsRejected(base.replace("\"o\":\"9007199254740993.123456789012345678\"", "\"o\":null"));
        assertWsRejected(base.replace("\"T\":1609460099999", "\"T\":-1"));
        assertWsRejected(base.replace("\"T\":1609460099999", "\"T\":1609459200000"));
        assertWsRejected(base.replace("\"t\":1609459200000", "\"t\":1609459620000"));
        assertWsRejected(base.replace("\"h\":\"9007199254740994.123456789012345678\"", "\"h\":\"1\""));
        assertWsRejected(base.replace("\"v\":\"0.000000000000000001\"", "\"v\":\"-1\""));
        assertWsRejected(base.replace("\"n\":42", "\"n\":-1"));
        assertWsRejected(base.replace("\"i\":\"15m\"", "\"i\":\"2m\""));
        assertWsRejected(base.replace("\"s\":\"BTCUSDT\"", "\"s\":\"ETHUSDT\""));
        assertWsRejected(base.replace("\"x\":true", "\"x\":null"));
        assertThrows(BinanceMappingException.class, () -> BinanceRestKline.fromJson(json.readTree("[1,2]")));
        assertThrows(BinanceMappingException.class, () -> BinanceRestKline.fromJson(
                json.readTree(resource("rest-history-kline.json").replace("1609459200000", "\"bad\""))));
    }

    private void assertWsRejected(String payload) throws Exception {
        assertThrows(BinanceMappingException.class,
                () -> mapper.fromWebSocket(json.readValue(payload, BinanceKlineStreamEvent.class)));
    }

    private BinanceKlineStreamEvent ws(String name) throws Exception {
        return json.readValue(resource(name), BinanceKlineStreamEvent.class);
    }

    private BinanceRestKline rest(String name) throws Exception {
        return BinanceRestKline.fromJson(json.readTree(resource(name)));
    }

    private static Instant rowCloseTime(BinanceRestKline row) {
        return Instant.ofEpochMilli(row.closeTime());
    }

    private String resource(String name) throws Exception {
        try (var in = getClass().getResourceAsStream("/binance/" + name)) {
            assertNotNull(in, name);
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}
