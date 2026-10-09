package com.qsp.trading.application;

import java.util.UUID;

public record FillFinancialApplicationResult(UUID fillId, Status status) {
    public enum Status {
        APPLIED, ALREADY_APPLIED, PENDING_FEE_VALUATION,
        PENDING_AUTHORITY, FINANCIAL_APPLICATION_BLOCKED
    }
}
