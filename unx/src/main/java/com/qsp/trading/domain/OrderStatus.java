package com.qsp.trading.domain;

public enum OrderStatus {
    CREATED, SUBMITTING, SUBMITTED, PARTIALLY_FILLED, FILLED,
    CANCEL_PENDING, CANCELLED, REJECTED, EXPIRED, FAILED, UNKNOWN;

    public boolean terminal() {
        return this == FILLED || this == CANCELLED || this == REJECTED
                || this == EXPIRED || this == FAILED;
    }
}
