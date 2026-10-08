package com.qsp.trading.domain;

/** A bounded explanation; none of these states proves accepted local Fill completeness. */
public enum ReconciliationReason {
    NONE, SUBMISSION_OUTCOME_UNKNOWN, EXTERNAL_EXECUTION_UNVERIFIED, LOCAL_FILL_INCOMPLETE,
    EXTERNAL_FACT_CONFLICT
}
