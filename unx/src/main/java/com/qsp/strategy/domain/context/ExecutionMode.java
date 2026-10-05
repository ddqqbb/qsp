package com.qsp.strategy.domain.context;

/** Evaluation scope only; LIVE does not grant trading permission. */
public enum ExecutionMode { LIVE, PAPER, BACKTEST, SHADOW, EXPERIMENT }
