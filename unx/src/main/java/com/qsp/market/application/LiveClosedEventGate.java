package com.qsp.market.application;

/** Decides whether a first durable close may advance the production Live Market stream. */
@FunctionalInterface
public interface LiveClosedEventGate {
    boolean allows(MarketKlineEnvelope envelope);
}
