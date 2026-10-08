package com.qsp.trading.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FillTest {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    private static BigDecimal n(String value) { return new BigDecimal(value); }
    private Fill fact(FillIdentity identity, FeeFact fee, String quantity, String price,
            String quote, Instant executed, Instant received) {
        UUID request = UUID.randomUUID();
        return new Fill(UUID.randomUUID(), identity, request, UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), ExecutionRequest.clientOrderIdFor(request),
                identity.source() == FillSource.EXCHANGE ? identity.sourceTradeKey() : null,
                "BTCUSDT", ExecutionSide.BUY, identity.source().mode(), n(quantity), n(price),
                n(quote), fee, executed, received);
    }
    private static FeeFact direct(String amount) {
        return new FeeFact(n(amount), "USDT", "USDT", n(amount), FeeConversionStatus.DIRECT,
                null, null, null);
    }
    @Test void exactAmountsAndDistinctTimesAndSourceIdentity() {
        var id = new FillIdentity(UUID.randomUUID(), FillSource.BACKTEST_SIMULATOR, "model-v1", "step-7");
        var f = fact(id, direct("0.000000000000000001"), "0.000000001", "123456789.123456789",
                "0.123456789123456789", T, T.plusSeconds(2));
        assertEquals(T, f.executedAt());
        assertEquals(T.plusSeconds(2), f.receivedAt());
        assertEquals(id, f.identity());
        assertThrows(IllegalArgumentException.class, () -> fact(id, direct("0"), "0", "10", "0", T, T));
        assertThrows(IllegalArgumentException.class, () -> fact(id, direct("0"), "1", "0", "1", T, T));
        assertThrows(IllegalArgumentException.class, () -> fact(id, direct("0"), "1", "10", "9.99", T, T));
        assertThrows(IllegalArgumentException.class, () -> fact(id, direct("0"), "1", "10", "10",
                T.plusNanos(1), T.plusSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> new FillIdentity(id.orderId(), id.source(), " ", "x"));
    }
    @Test void feeAssetsAndAllConversionStates() {
        var quote = direct("1.25");
        assertEquals(0, quote.amount().compareTo(quote.quoteValue()));
        assertEquals(0, direct("0").quoteValue().signum());
        var base = new FeeFact(n("0.00002"), "BTC", "USDT", null,
                FeeConversionStatus.PENDING, null, null, null);
        assertNull(base.quoteValue());
        var unavailable = new FeeFact(n("0.001"), "BTC", "USDT", null,
                FeeConversionStatus.UNAVAILABLE, null, null, null);
        assertNull(unavailable.quoteValue());
        var third = new FeeFact(n("0.01"), "BNB", "USDT", n("6"),
                FeeConversionStatus.CONVERTED, n("600"), "historical-trade-price", T);
        assertEquals(n("0.01"), third.amount());
        assertEquals(n("6"), third.quoteValue());
        assertThrows(IllegalArgumentException.class, () -> new FeeFact(n("-1"), "BNB", "USDT",
                null, FeeConversionStatus.PENDING, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new FeeFact(n("1"), "BNB", "USDT",
                n("1"), FeeConversionStatus.PENDING, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> new FeeFact(n("1"), "BNB", "USDT",
                n("5"), FeeConversionStatus.CONVERTED, n("6"), "historical", T));
        assertThrows(IllegalArgumentException.class, () -> new FeeFact(n("1"), "BNB", "USDT",
                n("6"), FeeConversionStatus.CONVERTED, n("6"), null, T));
        assertThrows(IllegalArgumentException.class, () -> new FeeFact(n("1"), "USDT", "USDT",
                null, FeeConversionStatus.DIRECT, null, null, null));
    }
    @Test void liveRequiresTrueExchangeKeyAndMatchingMode() {
        var live = new FillIdentity(UUID.randomUUID(), FillSource.EXCHANGE, "binance-account-1", "trade-1");
        var f = fact(live, direct("0"), "1", "10", "10", T, T);
        assertEquals("trade-1", f.exchangeTradeId());
        assertThrows(IllegalArgumentException.class, () -> new Fill(f.fillId(), f.identity(), f.executionRequestId(),
                f.tradingIntentId(), f.portfolioId(), f.positionId(), f.strategyVersionId(),
                f.clientOrderId(), null, f.symbol(), f.side(), f.executionMode(), f.quantity(),
                f.price(), f.quoteAmount(), f.fee(), f.executedAt(), f.receivedAt()));
    }
}
