package com.qsp.market.domain;

import java.util.Objects;

public enum KlineState {
    OPEN,
    CLOSED;

    /** Same-state observation is allowed; CLOSED cannot return to OPEN. */
    public boolean permits(KlineState next) {
        Objects.requireNonNull(next, "next");
        return this == OPEN || next == CLOSED;
    }
}
