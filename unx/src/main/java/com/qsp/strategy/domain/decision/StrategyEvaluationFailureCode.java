package com.qsp.strategy.domain.decision;

/** Safe, machine-readable evaluation failure; never a decision ReasonCode. */
public enum StrategyEvaluationFailureCode {
    INPUT_NOT_READY, INVALID_CONTEXT, DEFINITION_INVALID, CALCULATION_FAILED,
    PERSISTENCE_FAILED, UNEXPECTED_RUNTIME_FAILURE
}
