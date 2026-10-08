package com.qsp.trading.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Controlled, canonicalized fact. No network adapter is wired in M4-W05-B02. */
public record OrderObservation(OrderStatus status, String exchangeOrderId,
        BigDecimal executedQuantity, BigDecimal cumulativeQuoteAmount,
        Instant observedAt, Provenance provenance, ReconciliationReason reason) {
    public enum Provenance { LOCAL_SUBMISSION_STAGE, EXTERNAL_ACK, EXTERNAL_STATUS, RECONCILIATION_QUERY,
        AFFIRMATIVE_NO_ACTIVE_ORDER }
    public OrderObservation {
        Objects.requireNonNull(status); Objects.requireNonNull(executedQuantity);
        Objects.requireNonNull(cumulativeQuoteAmount); Objects.requireNonNull(observedAt);
        Objects.requireNonNull(provenance); Objects.requireNonNull(reason);
        if (executedQuantity.signum() < 0 || cumulativeQuoteAmount.signum() < 0)
            throw new IllegalArgumentException("negative observed execution totals");
        if (exchangeOrderId != null && (exchangeOrderId.isBlank() || exchangeOrderId.length() > 128))
            throw new IllegalArgumentException("invalid exchange order identity");
    }
}
