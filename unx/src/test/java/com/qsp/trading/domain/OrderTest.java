package com.qsp.trading.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderTest {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00.123456Z");
    private static final BigDecimal Q = new BigDecimal("2.000");

    private Order created() {
        var portfolio = UUID.randomUUID();
        var intent = TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(), portfolio,
                UUID.randomUUID(), "BTCUSDT", TradingAction.OPEN_POSITION, null,
                new BigDecimal("100"), null, ExecutionMode.PAPER, T);
        intent = intent.eligible(T).reserve(T);
        var request = ExecutionRequest.prepare(UUID.randomUUID(), intent.tradingIntentId(), portfolio,
                UUID.randomUUID(), "BTCUSDT", TradingAction.OPEN_POSITION, ExecutionOrderType.MARKET,
                null, new BigDecimal("100"), Q, null, ExecutionMode.PAPER, T);
        return Order.fromRequest(UUID.randomUUID(), request, intent, T);
    }
    private static OrderObservation observation(OrderStatus status, String quantity, String quote,
            int seconds, OrderObservation.Provenance source, ReconciliationReason reason) {
        return new OrderObservation(status, null, new BigDecimal(quantity), new BigDecimal(quote),
                T.plusSeconds(seconds), source, reason);
    }

    @Test void normalProgressionAndFilledStillPendingLocalFill() {
        var order = created();
        assertEquals(OrderStatus.CREATED, order.status());
        order = order.observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        order = order.observe(observation(OrderStatus.SUBMITTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        order = order.observe(observation(OrderStatus.PARTIALLY_FILLED, "1", "50", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        assertEquals(ReconciliationStatus.PENDING, order.reconciliationStatus());
        order = order.observe(observation(OrderStatus.FILLED, "2", "100", 4,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        assertEquals(ReconciliationStatus.PENDING, order.reconciliationStatus());
        assertEquals(ReconciliationReason.EXTERNAL_EXECUTION_UNVERIFIED, order.reconciliationReason());
        var filled = order;
        assertSame(filled, filled.observe(observation(OrderStatus.FILLED, "2", "100", 4,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE)));
        assertThrows(IllegalStateException.class, () -> filled.observe(observation(
                OrderStatus.PARTIALLY_FILLED, "1", "50", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE)));
    }

    @Test void unknownRetainsIdentityAndRequiresReconciledEvidence() {
        var start = created();
        var submitting = start.observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        var unknown = submitting.observe(observation(OrderStatus.UNKNOWN, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN));
        assertEquals(ReconciliationStatus.PENDING, unknown.reconciliationStatus());
        assertEquals(start.orderId(), unknown.orderId());
        assertEquals(start.clientOrderId(), unknown.clientOrderId());
        assertThrows(IllegalStateException.class, () -> unknown.observe(observation(OrderStatus.FAILED,
                "0", "0", 3, OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER,
                ReconciliationReason.NONE)));
        assertThrows(IllegalStateException.class, () -> unknown.observe(observation(OrderStatus.SUBMITTED,
                "0", "0", 3, OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        var reconciled = unknown.observe(observation(OrderStatus.SUBMITTED, "0", "0", 3,
                OrderObservation.Provenance.RECONCILIATION_QUERY, ReconciliationReason.NONE));
        assertEquals(unknown.orderId(), reconciled.orderId());
        assertEquals(ReconciliationStatus.NOT_REQUIRED, reconciled.reconciliationStatus());
    }

    @Test void cancellationRejectionAndAffirmativeFailure() {
        var start = created();
        var submitting = start.observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        var rejected = submitting.observe(observation(OrderStatus.REJECTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        assertThrows(IllegalStateException.class, () -> rejected.observe(observation(OrderStatus.SUBMITTED,
                "0", "0", 3, OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        assertThrows(IllegalStateException.class, () -> submitting.observe(observation(OrderStatus.FAILED,
                "0", "0", 2, OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        assertEquals(OrderStatus.FAILED, start.observe(observation(OrderStatus.FAILED,
                "0", "0", 1, OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER,
                ReconciliationReason.NONE)).status());
        var submitted = submitting.observe(observation(OrderStatus.SUBMITTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        var pending = submitted.observe(observation(OrderStatus.CANCEL_PENDING, "0", "0", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        assertEquals(OrderStatus.CANCELLED, pending.observe(observation(OrderStatus.CANCELLED,
                "0", "0", 4, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE)).status());
    }

    @Test void invalidTotalsTimeAndExchangeIdentityFailClosed() {
        var start = created();
        assertThrows(IllegalStateException.class, () -> start.observe(observation(OrderStatus.FILLED,
                "3", "100", 1, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE)));
        assertThrows(IllegalStateException.class, () -> start.observe(observation(OrderStatus.SUBMITTED,
                "0", "0", 1, OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        assertThrows(IllegalArgumentException.class, () -> observation(OrderStatus.FILLED,
                "-1", "100", 1, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE));
        var submitting = start.observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        assertThrows(IllegalStateException.class, () -> submitting.observe(observation(OrderStatus.UNKNOWN,
                "0", "0", 2, OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE)));
    }

    @Test void defaultFullCloseKeepsNullableOriginalAndDistinctResolvedQuantity() {
        var portfolio = UUID.randomUUID();
        var position = UUID.randomUUID();
        var intent = TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(), portfolio,
                UUID.randomUUID(), "BTCUSDT", TradingAction.CLOSE_POSITION, position,
                null, null, ExecutionMode.BACKTEST, T).eligible(T).reserve(T);
        var request = ExecutionRequest.prepare(UUID.randomUUID(), intent.tradingIntentId(),
                portfolio, position, "BTCUSDT", TradingAction.CLOSE_POSITION,
                ExecutionOrderType.MARKET, null, null, new BigDecimal("2.0005"),
                new BigDecimal("2.000"), null, ExecutionMode.BACKTEST, T);
        var order = Order.fromRequest(UUID.randomUUID(), request, intent, T);
        assertNull(order.requestedQuantity());
        assertNull(order.requestedQuoteAmount());
        assertEquals(new BigDecimal("2.0005"), order.resolvedQuantity());
        assertEquals(new BigDecimal("2.000"), order.normalizedQuantity());
        assertEquals(OrderStatus.CREATED, order.status());
        assertEquals(BigDecimal.ZERO, order.executedQuantity());
    }

    @Test void partialCancelExpiryAndUnknownRecoveryAreDistinctTerminalPaths() {
        var submitting = created().observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        var submitted = submitting.observe(observation(OrderStatus.SUBMITTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        var partial = submitted.observe(observation(OrderStatus.PARTIALLY_FILLED, "1", "50", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        var cancelPending = partial.observe(observation(OrderStatus.CANCEL_PENDING, "1", "50", 4,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        var cancelled = cancelPending.observe(observation(OrderStatus.CANCELLED, "1", "50", 5,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        assertEquals(ReconciliationStatus.PENDING, cancelled.reconciliationStatus());
        assertThrows(IllegalStateException.class, () -> cancelled.observe(observation(
                OrderStatus.FILLED, "2", "100", 6,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE)));
        assertEquals(OrderStatus.EXPIRED, submitted.observe(observation(OrderStatus.EXPIRED,
                "0", "0", 3, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE)).status());
        var unknown = partial.observe(observation(OrderStatus.UNKNOWN, "1", "50", 4,
                OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN));
        assertEquals(OrderStatus.FILLED, unknown.observe(observation(OrderStatus.FILLED,
                "2", "100", 5, OrderObservation.Provenance.RECONCILIATION_QUERY,
                ReconciliationReason.NONE)).status());
    }

    @Test void equivalentLaterTerminalAndAckReportsAreNoOpsButChangedFactsFailClosed() {
        var submitting = created().observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        var submitted = submitting.observe(observation(OrderStatus.SUBMITTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        assertSame(submitted, submitted.observe(observation(OrderStatus.SUBMITTED, "0", "0", 8,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        var filled = submitted.observe(observation(OrderStatus.FILLED, "2", "100", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        var cancelled = submitted.observe(observation(OrderStatus.CANCELLED, "0", "0", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        var rejected = submitting.observe(observation(OrderStatus.REJECTED, "0", "0", 3,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        var expired = submitted.observe(observation(OrderStatus.EXPIRED, "0", "0", 3,
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE));
        var failed = submitting.observe(observation(OrderStatus.FAILED, "0", "0", 3,
                OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER, ReconciliationReason.NONE));
        for (var terminal : java.util.List.of(filled, cancelled, rejected, expired, failed)) {
            var source = terminal.status() == OrderStatus.REJECTED
                    ? OrderObservation.Provenance.EXTERNAL_ACK
                    : terminal.status() == OrderStatus.FAILED
                        ? OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER
                        : OrderObservation.Provenance.EXTERNAL_STATUS;
            var duplicate = new OrderObservation(terminal.status(), terminal.exchangeOrderId(),
                    terminal.executedQuantity(), terminal.cumulativeQuoteAmount(), T.plusSeconds(9),
                    source, ReconciliationReason.NONE);
            var replayed = terminal.observe(duplicate);
            assertSame(terminal, replayed);
            assertEquals(terminal.revision(), replayed.revision());
            assertEquals(terminal.completedAt(), replayed.completedAt());
            assertEquals(terminal.updatedAt(), replayed.updatedAt());
            assertThrows(IllegalStateException.class, () -> terminal.observe(new OrderObservation(
                    terminal.status(), "conflicting-exchange-id", terminal.executedQuantity(),
                    terminal.cumulativeQuoteAmount(), T.plusSeconds(9), source, ReconciliationReason.NONE)));
        }
        assertThrows(IllegalStateException.class, () -> filled.observe(observation(OrderStatus.FILLED,
                "2", "101", 9, OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE)));
    }

    @Test void partialRequiresStrictlyBetweenZeroAndNormalizedAndProvenanceMustProveStatus() {
        var submitting = created().observe(observation(OrderStatus.SUBMITTING, "0", "0", 1,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE));
        var submitted = submitting.observe(observation(OrderStatus.SUBMITTED, "0", "0", 2,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE));
        for (String quantity : java.util.List.of("0", "2")) {
            assertThrows(IllegalStateException.class, () -> submitted.observe(observation(
                    OrderStatus.PARTIALLY_FILLED, quantity, "50", 3,
                    OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE)));
        }
        for (var status : java.util.List.of(OrderStatus.FILLED, OrderStatus.REJECTED, OrderStatus.SUBMITTED)) {
            var quantity = status == OrderStatus.FILLED ? "2" : "0";
            var quote = status == OrderStatus.FILLED ? "100" : "0";
            assertThrows(IllegalStateException.class, () -> submitting.observe(observation(status,
                    quantity, quote, 3, OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER,
                    ReconciliationReason.NONE)));
        }
        assertThrows(IllegalStateException.class, () -> submitting.observe(observation(
                OrderStatus.FILLED, "2", "100", 3,
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE)));
        assertThrows(IllegalStateException.class, () -> submitting.observe(observation(
                OrderStatus.UNKNOWN, "0", "0", 3,
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN)));
        assertThrows(IllegalStateException.class, () -> submitting.observe(observation(
                OrderStatus.FAILED, "1", "50", 3,
                OrderObservation.Provenance.AFFIRMATIVE_NO_ACTIVE_ORDER, ReconciliationReason.NONE)));
    }
}
