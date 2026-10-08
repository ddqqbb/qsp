package com.qsp.trading.application;

/** Controlled test seam for proving rollback after each durable stage. */
@FunctionalInterface
public interface AdmissionStageObserver {
    enum Stage { CAPITAL_CLAIMED, EXIT_STARTED, INTENT_RESERVED, REQUEST_PREPARED }
    void after(Stage stage);
}
