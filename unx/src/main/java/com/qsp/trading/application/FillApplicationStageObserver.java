package com.qsp.trading.application;

/** Deterministic failure injection hook; production uses the no-op implementation. */
public interface FillApplicationStageObserver {
    enum Stage { CLAIMED, LOCAL_ORDER_TOTALS, PORTFOLIO_SETTLED, APPLIED }
    void after(Stage stage);
    static FillApplicationStageObserver none() { return stage -> { }; }
}
