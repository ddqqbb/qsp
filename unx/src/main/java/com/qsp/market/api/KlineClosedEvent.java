package com.qsp.market.api;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Notification that a CLOSED Kline became an accepted durable QSP fact. Not a transport frame. */
public record KlineClosedEvent(
        UUID eventId, String symbol, String interval, Instant openTime, Instant closeTime,
        Instant occurredAt, UUID correlationId) {

    public KlineClosedEvent {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(symbol, "symbol");
        Objects.requireNonNull(interval, "interval");
        Objects.requireNonNull(openTime, "openTime");
        Objects.requireNonNull(closeTime, "closeTime");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(correlationId, "correlationId");
        if (!openTime.isBefore(closeTime)) {
            throw new IllegalArgumentException("openTime must precede closeTime");
        }
    }
}
