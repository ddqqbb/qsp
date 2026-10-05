package com.qsp.strategy.application;

import com.qsp.strategy.domain.signal.SignalState;
import com.qsp.strategy.domain.context.SignalStateScope;
import java.time.Instant;
import java.util.Optional;

/** Calls to lock and advance belong to one application transaction. */
public interface SignalStateStore {
    record Current(Instant lastAsOf, SignalState state, long version) {}
    Optional<Current> load(SignalStateScope scope);
    Optional<Current> lock(SignalStateScope scope, Instant at);
    void advance(SignalStateScope scope, Instant asOf, SignalState state, Instant at);
}
