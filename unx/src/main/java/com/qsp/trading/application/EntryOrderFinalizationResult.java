package com.qsp.trading.application;

import java.math.BigDecimal;
import java.util.UUID;

public record EntryOrderFinalizationResult(UUID orderId, Status status, BigDecimal releasedReservation) {
    public enum Status { FINALIZED, ALREADY_FINALIZED, NOT_TERMINAL, LOCAL_FILL_INCOMPLETE }
}
