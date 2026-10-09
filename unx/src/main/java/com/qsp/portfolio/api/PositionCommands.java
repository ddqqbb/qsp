package com.qsp.portfolio.api;

import java.time.Instant;
import java.util.UUID;

/** Position authority only. The opaque fill ID belongs to the future Trading authority. */
public interface PositionCommands {
    PositionApplication applyEntry(UUID positionId, UUID fillId, PositionEntryFact fact);
    PositionApplication applyExit(UUID positionId, UUID fillId, PositionExitFact fact);
    PositionView beginExit(UUID positionId, Instant processedAt);
    PositionView beginExitVerified(UUID positionId, PositionExitExpectation expected, Instant processedAt);
    void bindExitOrder(UUID positionId, UUID tradingIntentId, UUID orderId);
    PositionView cancelExitVerified(UUID positionId, PositionExitClosure closure, Instant processedAt);
    PositionView cancelExit(UUID positionId, Instant processedAt);
    PositionView cancelEntry(UUID positionId, Instant processedAt);
    PositionView failEntry(UUID positionId, Instant processedAt);
    PositionView enterDeepHold(UUID positionId, Instant processedAt);
    PositionView leaveDeepHold(UUID positionId, Instant processedAt);
    PositionView updatePeak(UUID positionId, PositionPeakFact fact);
}
