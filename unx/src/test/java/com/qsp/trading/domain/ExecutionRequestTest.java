package com.qsp.trading.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ExecutionRequestTest {
    private static final Instant AT = Instant.parse("2026-10-08T12:00:00Z");
    private static final UUID ID = UUID.fromString("01234567-89ab-cdef-0123-456789abcdef");

    private ExecutionRequest request(TradingAction action, ExecutionOrderType type,
            BigDecimal requestedQuantity, BigDecimal quote, BigDecimal quantity, BigDecimal price) {
        return ExecutionRequest.prepare(ID, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "BTCUSDT", action, type, requestedQuantity, quote, quantity, price,
                ExecutionMode.PAPER, AT);
    }

    @Test void stableIdentityMappingAndExactEconomicFacts() {
        var quote = new BigDecimal("123.000000000000000000000001");
        var quantity = new BigDecimal("0.000000000000000000123456789");
        var buy = request(TradingAction.OPEN_POSITION, ExecutionOrderType.MARKET, null, quote, quantity, null);
        assertEquals(ExecutionSide.BUY, buy.side());
        assertNull(buy.requestedQuantity());
        assertEquals(quote, buy.requestedQuoteAmount());
        assertEquals(quantity, buy.normalizedQuantity());
        assertNull(buy.normalizedPrice());
        assertEquals("qsp-0123456789abcdef0123456789abcdef", buy.clientOrderId());
        assertEquals(buy.clientOrderId(), ExecutionRequest.clientOrderIdFor(ID));
        assertEquals(36, buy.clientOrderId().length());
        assertTrue(buy.clientOrderId().matches("[a-z0-9-]+"));
        var sell = request(TradingAction.CLOSE_POSITION, ExecutionOrderType.LIMIT,
                quantity, null, quantity, new BigDecimal("123.456789012345678901"));
        assertEquals(ExecutionSide.SELL, sell.side());
        assertEquals(ExecutionOrderType.LIMIT, sell.orderType());
        assertEquals(0, sell.normalizedPrice().compareTo(new BigDecimal("123.456789012345678901")));
        var ids = new HashSet<String>();
        for (int i = 0; i < 1000; i++) ids.add(ExecutionRequest.clientOrderIdFor(UUID.randomUUID()));
        assertEquals(1000, ids.size());
    }

    @Test void rejectsMissingContradictoryOrNonpositiveFacts() {
        assertThrows(IllegalArgumentException.class, () -> request(TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, null, BigDecimal.ONE, null));
        assertThrows(IllegalArgumentException.class, () -> request(TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, BigDecimal.ZERO, BigDecimal.ONE, null));
        assertThrows(IllegalArgumentException.class, () -> request(TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, BigDecimal.ONE, BigDecimal.ZERO, null));
        assertThrows(IllegalArgumentException.class, () -> request(TradingAction.CLOSE_POSITION,
                ExecutionOrderType.LIMIT, BigDecimal.ONE, null, BigDecimal.ONE, null));
        var valid = request(TradingAction.OPEN_POSITION, ExecutionOrderType.MARKET,
                null, BigDecimal.ONE, BigDecimal.ONE, null);
        assertThrows(IllegalArgumentException.class, () -> new ExecutionRequest(valid.executionRequestId(),
                valid.tradingIntentId(), valid.portfolioId(), valid.positionId(), valid.symbol(),
                valid.side(), valid.orderType(), valid.requestedQuantity(), valid.requestedQuoteAmount(),
                valid.resolvedQuantity(), valid.normalizedQuantity(), valid.normalizedPrice(), valid.executionMode(), valid.state(),
                "retry-new-id", valid.createdAt(), valid.revision()));
    }

    @Test void defaultClosePreservesOriginalAndResolvedInputsWithoutOverselling() {
        var resolved = new BigDecimal("2.005");
        var normalized = new BigDecimal("2.00");
        var request = ExecutionRequest.prepare(ID, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "BTCUSDT", TradingAction.CLOSE_POSITION, ExecutionOrderType.MARKET,
                null, null, resolved, normalized, null, ExecutionMode.PAPER, AT);
        assertNull(request.requestedQuantity());
        assertNull(request.requestedQuoteAmount());
        assertEquals(resolved, request.resolvedQuantity());
        assertEquals(normalized, request.normalizedQuantity());
        assertThrows(IllegalArgumentException.class, () -> ExecutionRequest.prepare(ID,
                request.tradingIntentId(), request.portfolioId(), request.positionId(), "BTCUSDT",
                TradingAction.CLOSE_POSITION, ExecutionOrderType.MARKET,
                null, null, resolved, new BigDecimal("2.01"), null, ExecutionMode.PAPER, AT));
        assertThrows(IllegalArgumentException.class, () -> ExecutionRequest.prepare(ID,
                request.tradingIntentId(), request.portfolioId(), request.positionId(), "BTCUSDT",
                TradingAction.CLOSE_POSITION, ExecutionOrderType.MARKET,
                BigDecimal.ONE, null, resolved, normalized, null, ExecutionMode.PAPER, AT));
    }
}
