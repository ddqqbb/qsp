package com.qsp.market.application;

import com.qsp.market.domain.KlineKey;
import com.qsp.market.domain.KlineProcessingPolicy;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataChannel;
import com.qsp.market.domain.MarketDataSource;
import java.time.Instant;
import java.util.Objects;

/** Authoritative repository transition plus the unchanged ingress context. */
public record KlineProcessingResult(KlineKey key, KlineProcessingAction action,
        KlineState previousState, KlineState currentState, boolean persisted, boolean changed,
        boolean firstCloseTransition, boolean closedEventCreated, KlineProcessingReasonCode reasonCode,
        KlineProcessingPolicy policy, MarketDataSource source, MarketDataChannel channel,
        Instant receivedAt, String correlationId) {
    public KlineProcessingResult {
        Objects.requireNonNull(key);
        Objects.requireNonNull(action);
        Objects.requireNonNull(currentState);
        Objects.requireNonNull(reasonCode);
        Objects.requireNonNull(policy);
        Objects.requireNonNull(source);
        Objects.requireNonNull(channel);
        Objects.requireNonNull(receivedAt);
        Objects.requireNonNull(correlationId);
    }
}
