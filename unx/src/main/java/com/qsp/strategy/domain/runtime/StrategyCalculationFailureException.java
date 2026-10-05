package com.qsp.strategy.domain.runtime;

/** A frozen upstream calculation failed; no StrategyDecision was produced. */
public final class StrategyCalculationFailureException extends RuntimeException {
    public enum Source { INDICATOR, SIGNAL }

    private final Source source;
    private final String failureCode;

    public StrategyCalculationFailureException(Source source, String failureCode) {
        super("STRATEGY_CALCULATION_FAILED: " + source + ": " + failureCode);
        this.source = java.util.Objects.requireNonNull(source, "source");
        if (failureCode == null || failureCode.isBlank()) throw new IllegalArgumentException("failureCode");
        this.failureCode = failureCode;
    }

    public String code() { return "STRATEGY_CALCULATION_FAILED"; }
    public Source source() { return source; }
    public String failureCode() { return failureCode; }
}
