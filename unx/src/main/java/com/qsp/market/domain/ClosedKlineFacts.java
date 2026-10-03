package com.qsp.market.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Equality of immutable CLOSED market facts, independent of ingestion metadata. */
public final class ClosedKlineFacts {
    private ClosedKlineFacts() { }

    public static boolean same(MarketKline a, MarketKline b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        return a.key().equals(b.key()) && a.closeTime().equals(b.closeTime())
                && number(a.openPrice(), b.openPrice()) && number(a.highPrice(), b.highPrice())
                && number(a.lowPrice(), b.lowPrice()) && number(a.closePrice(), b.closePrice())
                && number(a.baseVolume(), b.baseVolume()) && number(a.quoteVolume(), b.quoteVolume())
                && a.tradeCount() == b.tradeCount()
                && number(a.takerBuyBaseVolume(), b.takerBuyBaseVolume())
                && number(a.takerBuyQuoteVolume(), b.takerBuyQuoteVolume());
    }

    private static boolean number(BigDecimal a, BigDecimal b) { return a.compareTo(b) == 0; }
}
