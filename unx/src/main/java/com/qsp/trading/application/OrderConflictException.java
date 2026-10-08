package com.qsp.trading.application;

public final class OrderConflictException extends RuntimeException {
    public OrderConflictException(String message) { super(message); }
}
