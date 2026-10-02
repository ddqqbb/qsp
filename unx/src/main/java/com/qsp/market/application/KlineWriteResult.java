package com.qsp.market.application;

import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.KlineState;
import java.util.Objects;

/** Outcome of the locked database decision; no follow-up read is needed. */
public record KlineWriteResult(KlineKey key, KlineState previousState, KlineState currentState, Outcome outcome) {
    public enum Outcome { INSERTED_OPEN, INSERTED_CLOSED, UPDATED_OPEN, CLOSED_OPEN,
        DUPLICATE_OPEN, DUPLICATE_CLOSED, STALE_OPEN, OPEN_AFTER_CLOSED, CLOSED_CONFLICT }

    public KlineWriteResult {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(currentState, "currentState");
        Objects.requireNonNull(outcome, "outcome");
    }

    public boolean inserted() { return outcome == Outcome.INSERTED_OPEN || outcome == Outcome.INSERTED_CLOSED; }
    public boolean changed() { return inserted() || outcome == Outcome.UPDATED_OPEN || outcome == Outcome.CLOSED_OPEN; }
    public boolean firstCloseTransition() { return outcome == Outcome.INSERTED_CLOSED || outcome == Outcome.CLOSED_OPEN; }
    public boolean duplicate() { return outcome == Outcome.DUPLICATE_OPEN || outcome == Outcome.DUPLICATE_CLOSED; }
    public boolean staleOrIgnored() { return outcome == Outcome.STALE_OPEN || outcome == Outcome.OPEN_AFTER_CLOSED; }
    public boolean conflict() { return outcome == Outcome.CLOSED_CONFLICT; }
}
