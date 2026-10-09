package com.qsp.portfolio.application;

import com.qsp.portfolio.api.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Owns the short Position transaction; no external side effect is called here. */
public final class PositionApplicationUseCase implements PositionCommands {
    private final PositionStore store;

    public PositionApplicationUseCase(PositionStore store) { this.store = Objects.requireNonNull(store); }

    @Override public PositionApplication applyEntry(UUID id, UUID fill, PositionEntryFact fact) {
        return store.inTransaction(tx -> tx.applyEntry(id, fill, fact));
    }
    @Override public PositionApplication applyExit(UUID id, UUID fill, PositionExitFact fact) {
        return store.inTransaction(tx -> tx.applyExit(id, fill, fact));
    }
    @Override public PositionView beginExit(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.beginExit(id, at));
    }
    @Override public PositionView beginExitVerified(UUID id, PositionExitExpectation expected, Instant at) {
        return store.inTransaction(tx -> tx.beginExitVerified(id, expected, at));
    }
    @Override public void bindExitOrder(UUID id, UUID intent, UUID order) {
        store.inTransaction(tx -> { tx.bindExitOrder(id, intent, order); return null; });
    }
    @Override public PositionView cancelExitVerified(UUID id, PositionExitClosure closure, Instant at) {
        return store.inTransaction(tx -> tx.cancelExitVerified(id, closure, at));
    }
    @Override public PositionView cancelExit(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.cancelExit(id, at));
    }
    @Override public PositionView cancelEntry(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.cancelEntry(id, at));
    }
    @Override public PositionView failEntry(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.failEntry(id, at));
    }
    @Override public PositionView enterDeepHold(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.enterDeepHold(id, at));
    }
    @Override public PositionView leaveDeepHold(UUID id, Instant at) {
        return store.inTransaction(tx -> tx.leaveDeepHold(id, at));
    }
    @Override public PositionView updatePeak(UUID id, PositionPeakFact fact) {
        return store.inTransaction(tx -> tx.updatePeak(id, fact));
    }
}
