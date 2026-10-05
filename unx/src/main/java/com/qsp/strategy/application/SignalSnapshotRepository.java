package com.qsp.strategy.application;

import com.qsp.strategy.domain.context.SignalEvaluationKey;
import com.qsp.strategy.domain.signal.SignalSnapshot;
import java.util.Optional;

public interface SignalSnapshotRepository {
    record Stored(SignalSnapshot snapshot, boolean recovery) {}
    Optional<Stored> find(SignalEvaluationKey key);
    void insert(SignalEvaluationKey key, SignalSnapshot snapshot, boolean recovery);
}
