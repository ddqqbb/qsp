package com.qsp.trading.application;

import java.util.UUID;

public record ExitOrderFinalizationResult(UUID orderId, Status status) {
    public enum Status { CANCELLED, NOT_TERMINAL, LOCAL_FILL_INCOMPLETE, NOT_CURRENT_EXIT }
}
