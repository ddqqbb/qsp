package com.qsp.trading.application;

import com.qsp.trading.domain.IntentReasonCode;

/** Stable business reasons. Infrastructure failures propagate as exceptions. */
public enum EligibilityReason {
    ELIGIBLE, MARKET_DATA_NOT_READY, ACCOUNT_NOT_READY, RECONCILIATION_IN_PROGRESS,
    LIVE_TRADING_DISABLED, SYMBOL_DISABLED, STRATEGY_NOT_EXECUTABLE, NO_AVAILABLE_CAPITAL,
    POSITION_LIMIT_REACHED, INSUFFICIENT_ORDER_AMOUNT, POSITION_NOT_FOUND,
    POSITION_NOT_SELLABLE, POSITION_ALREADY_EXITING, SYMBOL_MISMATCH,
    STRATEGY_VERSION_MISMATCH, EXCHANGE_RULE_NOT_READY, EXCHANGE_FILTER_REJECTED,
    INVALID_TRADING_INTENT;

    public IntentReasonCode intentCode() { return new IntentReasonCode(name()); }
}
