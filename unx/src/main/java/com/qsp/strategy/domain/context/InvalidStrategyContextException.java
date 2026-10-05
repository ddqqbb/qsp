package com.qsp.strategy.domain.context;

/** Machine-readable rejection of an inconsistent frozen runtime input. */
public final class InvalidStrategyContextException extends IllegalArgumentException {
    public enum Reason {
        MISSING_PART, MARKET_TIME_MISMATCH, SYMBOL_MISMATCH, INTERVAL_MISMATCH,
        STRATEGY_VERSION_MISMATCH, CONFIG_SNAPSHOT_MISMATCH, VERSION_NOT_FROZEN,
        SIGNAL_DEFINITION_MISMATCH, SIGNAL_EDGE_MISSING, SIGNAL_EDGE_MISMATCH,
        SNAPSHOT_AS_OF_MISMATCH, FUTURE_INDICATOR,
        FUTURE_SIGNAL, FUTURE_POSITION, POSITION_EXIT_MODE_MISMATCH,
        DUPLICATE_POSITION
    }

    private final Reason reason;

    public InvalidStrategyContextException(Reason reason) {
        super("INVALID_CONTEXT: " + reason);
        this.reason = reason;
    }

    public String code() { return "INVALID_CONTEXT"; }
    public Reason reason() { return reason; }
}
