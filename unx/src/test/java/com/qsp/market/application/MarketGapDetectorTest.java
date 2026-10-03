package com.qsp.market.application;

import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.market.domain.MissingRange;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TimeZone;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketGapDetectorTest {
    private static final MarketSymbol BTC = new MarketSymbol("BTCUSDT");
    private static final Instant START = Instant.parse("2026-10-02T12:00:00Z");
    private final MarketGapDetector detector = new MarketGapDetector();

    @Test
    void continuousEmptyAndSingleSequencesDoNotInferExternalBoundaries() {
        assertEquals(List.of(), detect(MarketInterval.FIFTEEN_MINUTES, 0, 1, 2).missingRanges());
        GapDetectionResult empty = detect(MarketInterval.FIFTEEN_MINUTES);
        assertEquals(List.of(), empty.missingRanges());
        assertNull(empty.latestClosedOpenTime());
        assertEquals(List.of(), detect(MarketInterval.FIFTEEN_MINUTES, 0).missingRanges());
    }

    @Test
    void groupsConsecutiveMissingCandlesButKeepsSeparatedGaps() {
        assertEquals(List.of(range(1, 2)), detect(MarketInterval.FIFTEEN_MINUTES, 0, 2).missingRanges());
        assertEquals(List.of(range(1, 4)), detect(MarketInterval.FIFTEEN_MINUTES, 0, 4).missingRanges());
        assertEquals(List.of(range(1, 2), range(4, 5)),
                detect(MarketInterval.FIFTEEN_MINUTES, 0, 2, 3, 5).missingRanges());
    }

    @Test
    void ignoresOpenAndUsesOnlyLatestClosed() {
        var result = detector.detect(BTC, MarketInterval.FIFTEEN_MINUTES, List.of(
                kline(BTC, MarketInterval.FIFTEEN_MINUTES, 0, KlineState.CLOSED),
                kline(BTC, MarketInterval.FIFTEEN_MINUTES, 1, KlineState.OPEN),
                kline(BTC, MarketInterval.FIFTEEN_MINUTES, 2, KlineState.CLOSED),
                kline(BTC, MarketInterval.FIFTEEN_MINUTES, 3, KlineState.OPEN)));
        assertEquals(List.of(range(1, 2)), result.missingRanges());
        assertEquals(at(2), result.latestClosedOpenTime());
    }

    @Test
    void sortsDefensiveCopyAndCollapsesEquivalentNaturalKeys() {
        MarketKline first = kline(BTC, MarketInterval.FIFTEEN_MINUTES, 0, KlineState.CLOSED);
        MarketKline duplicate = kline(BTC, MarketInterval.FIFTEEN_MINUTES, 0, KlineState.CLOSED);
        MarketKline last = kline(BTC, MarketInterval.FIFTEEN_MINUTES, 1, KlineState.CLOSED);
        List<MarketKline> input = new ArrayList<>(List.of(last, duplicate, first));
        List<MarketKline> before = List.copyOf(input);
        var result = detector.detect(BTC, MarketInterval.FIFTEEN_MINUTES, input);
        assertEquals(List.of(), result.missingRanges());
        assertEquals(at(1), result.latestClosedOpenTime());
        assertEquals(before, input);
        assertThrows(UnsupportedOperationException.class, () -> result.missingRanges().add(range(2, 3)));
    }

    @Test
    void rejectsContradictoryClosedFactsAndMixedClosedScope() {
        MarketKline first = kline(BTC, MarketInterval.FIFTEEN_MINUTES, 0, KlineState.CLOSED);
        MarketKline conflict = new MarketKline(UUID.randomUUID(), BTC, MarketInterval.FIFTEEN_MINUTES,
                first.openTime(), first.closeTime(), BigDecimal.TEN, new BigDecimal("12"),
                new BigDecimal("9"), BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN, 1,
                BigDecimal.ZERO, BigDecimal.ZERO, KlineState.CLOSED, null);
        assertThrows(IllegalArgumentException.class, () -> detector.detect(BTC,
                MarketInterval.FIFTEEN_MINUTES, List.of(first, conflict)));
        assertThrows(IllegalArgumentException.class, () -> detector.detect(BTC,
                MarketInterval.FIFTEEN_MINUTES, List.of(first,
                        kline(new MarketSymbol("ETHUSDT"), MarketInterval.FIFTEEN_MINUTES, 1,
                                KlineState.CLOSED))));
        assertThrows(IllegalArgumentException.class, () -> detector.detect(BTC,
                MarketInterval.FIFTEEN_MINUTES, List.of(first,
                        kline(BTC, MarketInterval.ONE_HOUR, 1, KlineState.CLOSED))));
        assertThrows(IllegalArgumentException.class, () -> detector.detect(BTC,
                MarketInterval.FIFTEEN_MINUTES, List.of(first,
                        kline(new MarketSymbol("ETHUSDT"), MarketInterval.FIFTEEN_MINUTES, 1,
                                KlineState.OPEN))));
    }

    @Test
    void coversEverySupportedIntervalWithoutLocalTimeRules() {
        for (MarketInterval interval : MarketInterval.values()) {
            Instant start = Instant.parse("2026-10-02T00:00:00Z");
            var result = detector.detect(BTC, interval, List.of(
                    klineAt(BTC, interval, start, KlineState.CLOSED),
                    klineAt(BTC, interval, start.plus(interval.duration().multipliedBy(2)), KlineState.CLOSED)));
            assertEquals(List.of(new MissingRange(start.plus(interval.duration()),
                    start.plus(interval.duration().multipliedBy(2)))), result.missingRanges());
        }
    }

    @Test
    void rejectsUnalignedInput() {
        Instant unaligned = START.plusSeconds(1);
        assertThrows(IllegalArgumentException.class, () -> detector.detect(BTC,
                MarketInterval.FIFTEEN_MINUTES, List.of(
                        klineAt(BTC, MarketInterval.FIFTEEN_MINUTES, unaligned, KlineState.CLOSED))));
    }

    @Test
    void systemTimezoneDoesNotChangeResult() {
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Pacific/Honolulu"));
            var west = detect(MarketInterval.FIFTEEN_MINUTES, 0, 2);
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
            assertEquals(west, detect(MarketInterval.FIFTEEN_MINUTES, 0, 2));
        } finally {
            TimeZone.setDefault(original);
        }
    }

    @Test
    void largeGapIsOneRangeAndGeneratedRunsMatchRemovedCandles() {
        Instant start = Instant.parse("2020-01-01T00:00:00Z");
        var huge = detector.detect(BTC, MarketInterval.ONE_MINUTE, List.of(
                klineAt(BTC, MarketInterval.ONE_MINUTE, start, KlineState.CLOSED),
                klineAt(BTC, MarketInterval.ONE_MINUTE, start.plusSeconds(60L * 1_000_000), KlineState.CLOSED)));
        assertEquals(List.of(new MissingRange(start.plusSeconds(60),
                start.plusSeconds(60L * 1_000_000))), huge.missingRanges());

        Random random = new Random(601);
        for (int trial = 0; trial < 50; trial++) {
            boolean[] present = new boolean[32];
            present[0] = true;
            present[31] = true;
            List<MarketKline> input = new ArrayList<>();
            List<MissingRange> expected = new ArrayList<>();
            for (int i = 1; i < 31; i++) present[i] = random.nextBoolean();
            for (int i = 0; i < present.length; i++) {
                if (present[i]) input.add(kline(BTC, MarketInterval.FIFTEEN_MINUTES, i, KlineState.CLOSED));
                if (!present[i] && present[i - 1]) {
                    int end = i + 1;
                    while (!present[end]) end++;
                    expected.add(range(i, end));
                }
            }
            Collections.shuffle(input, random);
            assertEquals(expected, detector.detect(BTC, MarketInterval.FIFTEEN_MINUTES, input).missingRanges());
        }
    }

    private GapDetectionResult detect(MarketInterval interval, int... indexes) {
        List<MarketKline> input = new ArrayList<>();
        for (int index : indexes) input.add(kline(BTC, interval, index, KlineState.CLOSED));
        return detector.detect(BTC, interval, input);
    }

    private static MissingRange range(int from, int to) { return new MissingRange(at(from), at(to)); }
    private static Instant at(int index) { return START.plusSeconds(900L * index); }

    private static MarketKline kline(MarketSymbol symbol, MarketInterval interval, int index,
            KlineState state) {
        return klineAt(symbol, interval, at(index), state);
    }

    private static MarketKline klineAt(MarketSymbol symbol, MarketInterval interval, Instant open,
            KlineState state) {
        return new MarketKline(UUID.randomUUID(), symbol, interval, open,
                open.plus(interval.duration()), BigDecimal.TEN, new BigDecimal("11"),
                new BigDecimal("9"), BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN, 1,
                BigDecimal.ZERO, BigDecimal.ZERO, state, null);
    }
}
