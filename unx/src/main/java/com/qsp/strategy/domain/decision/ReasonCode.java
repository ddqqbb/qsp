package com.qsp.strategy.domain.decision;

/** Strategy-owned machine reasons. Trading admission and execution use separate reasons. */
public enum ReasonCode {
    BUY_SIGNAL_EDGE, SELL_SIGNAL_EDGE, NO_SIGNAL_EDGE,
    INDICATOR_NOT_READY, MARKET_DATA_NOT_READY, STRATEGY_DISABLED, INVALID_CONTEXT,
    PROFIT_NOT_ELIGIBLE, PROFIT_TARGET_REACHED, TRAILING_STOP_TRIGGERED,
    DEEP_HOLD_ACTIVE, POSITION_NOT_FOUND, POSITION_NOT_SELLABLE
}
