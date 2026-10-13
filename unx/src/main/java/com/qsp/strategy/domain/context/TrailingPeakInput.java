package com.qsp.strategy.domain.context;

import java.math.BigDecimal;
import java.util.Objects;

/** Exact Portfolio-qualified effective peak for one current observation. */
public record TrailingPeakInput(Status status, BigDecimal peakProfit, BigDecimal peakCost,
        String observationKeyHash) {
    public enum Status { FRESH, REPLAY, CONFLICT, LEGACY_UNQUALIFIED, OUT_OF_ORDER, NOT_READY }

    public TrailingPeakInput {
        Objects.requireNonNull(status);
        if (status == Status.FRESH) {
            if (peakProfit == null || peakCost == null || peakCost.signum() <= 0
                    || observationKeyHash == null || !observationKeyHash.matches("[0-9a-f]{64}"))
                throw new IllegalArgumentException("fresh peak requires exact operands");
        } else if (peakProfit != null || peakCost != null || observationKeyHash != null) {
            throw new IllegalArgumentException("unqualified peak cannot assert operands");
        }
    }

    public static TrailingPeakInput fresh(BigDecimal profit, BigDecimal cost, String observationKeyHash) {
        return new TrailingPeakInput(Status.FRESH, profit, cost, observationKeyHash);
    }

    public static TrailingPeakInput unavailable(Status status) {
        if (status == Status.FRESH) throw new IllegalArgumentException("fresh needs operands");
        return new TrailingPeakInput(status, null, null, null);
    }
}
