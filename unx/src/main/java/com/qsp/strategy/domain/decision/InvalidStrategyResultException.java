package com.qsp.strategy.domain.decision;

/** Structural violation of the pure decision/result contract. */
public final class InvalidStrategyResultException extends IllegalArgumentException {
    public InvalidStrategyResultException(String message) {
        super(message);
    }
}
