package com.qsp.trading.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class TradingIntentTest {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00Z");
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID DECISION = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID PORTFOLIO = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000004");
    private static final UUID POSITION = UUID.fromString("00000000-0000-0000-0000-000000000005");
    private static final IntentReasonCode NO_CAPITAL = new IntentReasonCode("NO_AVAILABLE_CAPITAL");

    private TradingIntent buy() {
        return TradingIntent.create(ID, DECISION, PORTFOLIO, VERSION, "BTCUSDT",
                TradingAction.OPEN_POSITION, null, new BigDecimal("1.000"), null, ExecutionMode.PAPER, T);
    }

    @Test void decisionNormalizationAndTargetRules() {
        assertEquals(TradingAction.OPEN_POSITION, DecisionAction.normalize(DecisionKind.BUY, null).orElseThrow());
        assertEquals(TradingAction.CLOSE_POSITION, DecisionAction.normalize(DecisionKind.SELL, POSITION).orElseThrow());
        for (var kind : List.of(DecisionKind.HOLD, DecisionKind.SKIP, DecisionKind.NO_ACTION))
            assertTrue(DecisionAction.normalize(kind, null).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> DecisionAction.normalize(DecisionKind.BUY, POSITION));
        assertThrows(IllegalArgumentException.class, () -> DecisionAction.normalize(DecisionKind.SELL, null));
        assertThrows(IllegalArgumentException.class, () -> TradingIntent.create(ID, DECISION, PORTFOLIO, VERSION,
                "BTCUSDT", TradingAction.CLOSE_POSITION, null, null, null, ExecutionMode.PAPER, T));
    }

    @Test void frozenIdentityAmountsTimeAndTerminalRejection() {
        var created = buy();
        assertEquals(ID, created.tradingIntentId());
        assertEquals(DECISION, created.strategyDecisionId());
        assertEquals(PORTFOLIO, created.portfolioId());
        assertEquals(VERSION, created.strategyVersionId());
        assertEquals("BTCUSDT", created.symbol());
        assertNull(created.targetPositionId());
        assertNull(created.requestedQuantity());
        assertEquals(0, created.requestedQuoteAmount().compareTo(new BigDecimal("1")));
        assertEquals(T, created.createdAt());
        assertEquals(0, created.revision());
        var rejected = created.reject(NO_CAPITAL, List.of(NO_CAPITAL, new IntentReasonCode("POSITION_LIMIT_REACHED")), T.plusSeconds(1));
        assertEquals(TradingIntentState.REJECTED, rejected.state());
        assertEquals(NO_CAPITAL, rejected.primaryReasonCode());
        assertEquals(2, rejected.reasonCodes().size());
        assertEquals(created.strategyDecisionId(), rejected.strategyDecisionId());
        assertEquals(1, rejected.revision());
        assertThrows(IllegalStateException.class, () -> rejected.eligible(T.plusSeconds(2)));
        assertThrows(IllegalStateException.class, () -> rejected.reserve(T.plusSeconds(2)));
        assertThrows(IllegalArgumentException.class, () -> created.reject(NO_CAPITAL, List.of(), T.minusSeconds(1)));
        for (String amount : List.of("0", "-0.01"))
            assertThrows(IllegalArgumentException.class, () -> TradingIntent.create(ID, DECISION, PORTFOLIO, VERSION,
                    "BTCUSDT", TradingAction.OPEN_POSITION, null, new BigDecimal(amount), null, ExecutionMode.PAPER, T));
    }

    @Test void boundedLifecycleTransitions() {
        var created = buy();
        assertThrows(IllegalStateException.class, () -> created.reserve(T));
        var eligible = created.eligible(T.plusSeconds(1));
        var reserved = eligible.reserve(T.plusSeconds(2));
        var submitted = reserved.submit(T.plusSeconds(3));
        var completed = submitted.complete(T.plusSeconds(4));
        assertEquals(4, completed.revision());
        assertEquals(T.plusSeconds(4), completed.updatedAt());
        assertThrows(IllegalStateException.class, () -> completed.cancel(NO_CAPITAL, T.plusSeconds(5)));
        assertThrows(IllegalStateException.class, () -> completed.fail(NO_CAPITAL, T.plusSeconds(5)));
        assertEquals(TradingIntentState.CANCELLED, eligible.cancel(NO_CAPITAL, T.plusSeconds(2)).state());
        assertEquals(TradingIntentState.FAILED, submitted.fail(NO_CAPITAL, T.plusSeconds(4)).state());
        assertThrows(IllegalArgumentException.class, () -> reserved.submit(T));
    }
}
