package com.qsp.market.internal.binance.dto;

import com.qsp.market.internal.binance.error.BinanceMappingException;
import tools.jackson.databind.JsonNode;

/** Positional REST wire format is decoded here and never escapes to the mapper. */
public record BinanceRestKline(
        long openTime, String open, String high, String low, String close,
        String baseVolume, long closeTime, String quoteVolume, long tradeCount,
        String takerBuyBaseVolume, String takerBuyQuoteVolume) {

    public static BinanceRestKline fromJson(JsonNode row) {
        if (row == null || !row.isArray() || row.size() < 11) {
            throw new BinanceMappingException("Invalid Binance REST kline row");
        }
        return new BinanceRestKline(
                integer(row.get(0), "openTime"), string(row.get(1), "open"),
                string(row.get(2), "high"), string(row.get(3), "low"),
                string(row.get(4), "close"), string(row.get(5), "baseVolume"),
                integer(row.get(6), "closeTime"), string(row.get(7), "quoteVolume"),
                integer(row.get(8), "tradeCount"), string(row.get(9), "takerBuyBaseVolume"),
                string(row.get(10), "takerBuyQuoteVolume"));
    }

    private static String string(JsonNode node, String field) {
        if (node == null || !node.isTextual()) {
            throw new BinanceMappingException("Missing or invalid REST " + field);
        }
        return node.asText();
    }

    private static long integer(JsonNode node, String field) {
        if (node == null || !node.isIntegralNumber() || !node.canConvertToLong()) {
            throw new BinanceMappingException("Missing or invalid REST " + field);
        }
        return node.longValue();
    }
}
