package com.qsp.trading.domain;

/** A source classification is part of the immutable execution fact. */
public enum FillSource {
    EXCHANGE(ExecutionMode.LIVE), PAPER_SIMULATOR(ExecutionMode.PAPER),
    BACKTEST_SIMULATOR(ExecutionMode.BACKTEST), SHADOW_SIMULATOR(ExecutionMode.SHADOW),
    EXPERIMENT_SIMULATOR(ExecutionMode.EXPERIMENT);

    private final ExecutionMode mode;
    FillSource(ExecutionMode mode) { this.mode = mode; }
    public ExecutionMode mode() { return mode; }
}
