package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {
    private static final UUID PORTFOLIO = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID INTENT = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID POSITION = UUID.fromString("00000000-0000-0000-0000-000000000004");
    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = T0.plusSeconds(1);
    private static final Instant T2 = T0.plusSeconds(2);
    private static final Instant T3 = T0.plusSeconds(3);
    private static final Instant T4 = T0.plusSeconds(4);
    private static final Instant T5 = T0.plusSeconds(5);

    private static BigDecimal d(String value) { return new BigDecimal(value); }
    private static void amount(BigDecimal actual, String expected) { assertEquals(0, actual.compareTo(d(expected))); }
    private static Position pending() {
        return Position.pendingEntry(POSITION, PORTFOLIO, "BTCUSDT", VERSION, INTENT, "exit-v1", T0);
    }
    private static Position opened() {
        return pending().applyEntry(d("0.0120"), d("1200.00"), d("1.20"),
                d("1201.20"), d("100000"), T1, T2);
    }

    @Test void creationHasIndependentStableIdentityAndFrozenOwnership() {
        var p = pending();
        assertEquals(PositionState.PENDING_ENTRY, p.state());
        assertEquals(POSITION, p.positionId());
        assertEquals(PORTFOLIO, p.portfolioId());
        assertEquals("BTCUSDT", p.symbol());
        assertEquals(VERSION, p.strategyVersionId());
        assertEquals(INTENT, p.entryTradingIntentId());
        assertEquals("exit-v1", p.exitDefinitionReference());
        amount(p.acquiredQuantity(), "0");
        amount(p.remainingQuantity(), "0");
        assertNull(p.openedAt());
        assertNull(p.closedAt());
        assertEquals(T0, p.createdAt());
        assertEquals(T0, p.updatedAt());
        assertEquals(0, p.revision());
        var otherVersion = Position.pendingEntry(UUID.fromString("00000000-0000-0000-0000-000000000005"),
                PORTFOLIO, "BTCUSDT", UUID.fromString("00000000-0000-0000-0000-000000000006"),
                UUID.fromString("00000000-0000-0000-0000-000000000007"), "exit-v2", T0);
        var third = Position.pendingEntry(UUID.fromString("00000000-0000-0000-0000-000000000008"),
                PORTFOLIO, "BTCUSDT", VERSION,
                UUID.fromString("00000000-0000-0000-0000-000000000009"), "exit-v1", T0);
        assertNotEquals(p.positionId(), otherVersion.positionId());
        assertNotEquals(p.positionId(), third.positionId());
        assertNotEquals(otherVersion.positionId(), third.positionId());
        assertEquals(VERSION, opened().strategyVersionId());
        assertEquals("exit-v1", opened().exitDefinitionReference());
    }

    @Test void entryFactsAggregateWithoutReplacingFirstExecutionTime() {
        var first = opened();
        assertEquals(PositionState.OPEN, first.state());
        assertEquals(T1, first.openedAt());
        assertEquals(T2, first.updatedAt());
        var second = first.applyEntry(d("0.008"), d("808"), d("0.8"), d("808.8"),
                d("100400.00"), T3, T4);
        amount(second.acquiredQuantity(), "0.020");
        amount(second.remainingQuantity(), "0.020");
        amount(second.grossBuyQuoteAmount(), "2008");
        amount(second.entryFeeQuoteValue(), "2");
        amount(second.acquisitionCost(), "2010");
        amount(second.remainingCostBasis(), "2010");
        amount(second.averageEntryPrice(), "100400");
        assertEquals(T1, second.openedAt());
        assertEquals(T0, second.createdAt());
        assertEquals(2, second.revision());
        assertEquals(POSITION, second.positionId());
        assertEquals(INTENT, second.entryTradingIntentId());
        assertThrows(IllegalStateException.class, () -> second.cancelEntry(T5));
        assertThrows(IllegalStateException.class, () -> second.failEntry(T5));
    }

    @Test void emptyEntryMayTerminateButCannotReopenOrExit() {
        var cancelled = pending().cancelEntry(T1);
        var failed = pending().failEntry(T1);
        assertEquals(PositionState.CANCELLED, cancelled.state());
        assertEquals(PositionState.FAILED, failed.state());
        assertThrows(IllegalStateException.class, () -> pending().beginExit(T1));
        for (var p : new Position[] {cancelled, failed}) {
            assertThrows(IllegalStateException.class, () -> p.applyEntry(d("1"), d("1"), d("0"),
                    d("1"), d("1"), T2, T2));
            assertThrows(IllegalStateException.class, () -> p.beginExit(T2));
        }
    }

    @Test void deepHoldAndPartialExitRestorePriorState() {
        var held = opened().enterDeepHold(T3);
        assertEquals(PositionState.DEEP_HOLD, held.state());
        assertEquals(PositionState.OPEN, held.leaveDeepHold(T4).state());
        var exiting = held.beginExit(T4);
        assertEquals(PositionState.PENDING_EXIT, exiting.state());
        assertEquals(PositionState.DEEP_HOLD, exiting.preExitState());
        var partial = exiting.applyExit(d("0.005"), d("500"), d("25.50"), T4, T5);
        amount(partial.remainingQuantity(), "0.007");
        amount(partial.remainingCostBasis(), "701.20");
        amount(partial.realizedPnL(), "25.50");
        assertEquals(PositionState.PENDING_EXIT, partial.state());
        assertNull(partial.closedAt());
        var restored = partial.cancelExit(T5);
        assertEquals(PositionState.DEEP_HOLD, restored.state());
        amount(restored.remainingQuantity(), "0.007");
        assertEquals(PositionState.OPEN, opened().beginExit(T3).cancelExit(T4).state());
    }

    @Test void fullExitRequiresCompleteSettlementAndResidualNeverCloses() {
        var exiting = opened().beginExit(T3);
        assertThrows(IllegalArgumentException.class, () -> exiting.applyExit(d("0.012"), d("1200"),
                d("1"), T4, T4));
        var dust = exiting.applyExit(d("0.01199999"), d("1201.19"), d("-2"), T4, T4);
        assertEquals(PositionState.PENDING_EXIT, dust.state());
        amount(dust.remainingQuantity(), "0.00000001");
        amount(dust.remainingCostBasis(), "0.01");
        var closed = dust.applyExit(d("0.00000001"), d("0.01"), d("0"), T5, T5);
        assertEquals(PositionState.CLOSED, closed.state());
        amount(closed.remainingQuantity(), "0");
        amount(closed.remainingCostBasis(), "0");
        assertEquals(T5, closed.closedAt());
        assertEquals(T1, closed.openedAt());
        assertThrows(IllegalStateException.class, () -> closed.beginExit(T5));
        assertThrows(IllegalStateException.class, () -> closed.applyEntry(d("1"), d("1"), d("0"),
                d("1"), d("1"), T5, T5));
    }

    @Test void quantitiesCostsAndExplicitTimesAreValidated() {
        var p = opened();
        assertThrows(IllegalArgumentException.class, () -> pending().applyEntry(d("0"), d("1"), d("0"),
                d("1"), d("1"), T1, T2));
        assertThrows(IllegalArgumentException.class, () -> pending().applyEntry(d("1"), d("-1"), d("0"),
                d("1"), d("1"), T1, T2));
        assertThrows(IllegalArgumentException.class, () -> pending().applyEntry(d("1"), d("1"), d("-1"),
                d("1"), d("1"), T1, T2));
        assertThrows(IllegalArgumentException.class, () -> pending().applyEntry(d("1"), d("1"), d("0"),
                d("-1"), d("1"), T1, T2));
        assertThrows(IllegalArgumentException.class, () -> p.applyEntry(d("1"), d("1"), d("0"),
                d("1"), d("1"), T1, T1));
        assertThrows(IllegalArgumentException.class, () -> p.applyEntry(d("1"), d("1"), d("0"),
                d("1"), d("1"), T0, T3));
        var exiting = p.beginExit(T3);
        assertThrows(IllegalArgumentException.class, () -> exiting.applyExit(d("0.013"), d("0"),
                d("0"), T4, T4));
        assertThrows(IllegalArgumentException.class, () -> exiting.applyExit(d("0.001"), d("1202"),
                d("0"), T4, T4));
        assertThrows(IllegalArgumentException.class, () -> exiting.applyExit(d("0.001"), d("-1"),
                d("0"), T4, T4));
        assertThrows(IllegalArgumentException.class, () -> exiting.applyExit(d("0.001"), d("1"),
                d("0"), T4, T2));
        assertThrows(IllegalArgumentException.class, () -> new Position(POSITION, PORTFOLIO, "BTCUSDT",
                VERSION, INTENT, "exit-v1", PositionState.OPEN, d("1"), d("2"), d("1"), d("0"),
                d("1"), d("1"), d("0"), d("1"), null, null, null, T0, T1, null, T2, 1, null));
        assertThrows(IllegalArgumentException.class, () -> new Position(POSITION, PORTFOLIO, "BTCUSDT",
                VERSION, INTENT, "exit-v1", PositionState.OPEN, d("1"), d("1"), d("1"), d("0"),
                d("1"), d("2"), d("0"), d("1"), null, null, null, T0, T1, null, T2, 1, null));
    }

    @Test void peakValuesNeverRegressAndRevisionAdvancesWithFrozenTime() {
        var first = opened().updatePeak(d("100000"), d("0.02"), T3, T3);
        var lower = first.updatePeak(d("99000"), d("-0.01"), T4, T4);
        amount(lower.highestPrice(), "100000");
        amount(lower.highestProfitRate(), "0.02");
        assertEquals(T3, lower.highestProfitRateAt());
        assertEquals(3, lower.revision());
        var higher = lower.updatePeak(d("101000"), d("0.0300"), T5, T5);
        amount(higher.highestPrice(), "101000");
        amount(higher.highestProfitRate(), "0.03");
        assertEquals(T5, higher.highestProfitRateAt());
        assertEquals(T1, higher.openedAt());
        assertEquals(T0, higher.createdAt());
        assertThrows(IllegalArgumentException.class, () -> higher.updatePeak(d("1"), d("1"), T4, T4));
    }
}
