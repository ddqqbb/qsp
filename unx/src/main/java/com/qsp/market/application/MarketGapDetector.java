package com.qsp.market.application;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Detects only internal gaps between known CLOSED market facts. */
public final class MarketGapDetector {

    public GapDetectionResult detect(MarketSymbol symbol, MarketInterval interval,
            Collection<MarketKline> klines) {
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(klines, "klines");
        List<MarketKline> closed = new ArrayList<>();
        for (MarketKline kline : klines) {
            Objects.requireNonNull(kline, "kline");
            if (!symbol.equals(kline.symbol()) || interval != kline.interval()) {
                throw new IllegalArgumentException("Kline outside requested symbol/interval: " + kline.key());
            }
            if (kline.state() != KlineState.CLOSED) {
                continue;
            }
            if (kline.openTime().getNano() != 0
                    || Math.floorMod(kline.openTime().getEpochSecond(), interval.duration().getSeconds()) != 0) {
                throw new IllegalArgumentException("CLOSED Kline openTime is not interval-aligned: " + kline.key());
            }
            closed.add(kline);
        }
        closed.sort(Comparator.comparing(MarketKline::openTime));

        List<MissingRange> gaps = new ArrayList<>();
        MarketKline previous = null;
        for (MarketKline next : closed) {
            if (previous != null) {
                if (previous.openTime().equals(next.openTime())) {
                    if (!sameClosedFacts(previous, next)) {
                        throw new IllegalArgumentException("Conflicting CLOSED Kline natural key: " + next.key());
                    }
                    continue;
                }
                Instant expected;
                try {
                    expected = interval.nextOpenTime(previous.openTime());
                } catch (DateTimeException | ArithmeticException exception) {
                    throw new IllegalArgumentException("Next Kline openTime is not representable: "
                            + previous.key(), exception);
                }
                if (next.openTime().isBefore(expected)) {
                    throw new IllegalArgumentException("CLOSED Kline openTimes are closer than interval duration");
                }
                if (next.openTime().isAfter(expected)) {
                    gaps.add(new MissingRange(expected, next.openTime()));
                }
            }
            previous = next;
        }
        return new GapDetectionResult(symbol, interval, gaps,
                previous == null ? null : previous.openTime());
    }

    // Match the repository's CLOSED fact comparison: UUID and source event time are not market facts.
    private static boolean sameClosedFacts(MarketKline a, MarketKline b) {
        return a.closeTime().equals(b.closeTime())
                && same(a.openPrice(), b.openPrice()) && same(a.highPrice(), b.highPrice())
                && same(a.lowPrice(), b.lowPrice()) && same(a.closePrice(), b.closePrice())
                && same(a.baseVolume(), b.baseVolume()) && same(a.quoteVolume(), b.quoteVolume())
                && a.tradeCount() == b.tradeCount()
                && same(a.takerBuyBaseVolume(), b.takerBuyBaseVolume())
                && same(a.takerBuyQuoteVolume(), b.takerBuyQuoteVolume());
    }

    private static boolean same(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) == 0;
    }
}
