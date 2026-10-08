package com.qsp.trading.domain;

import java.util.Objects;
import java.util.UUID;

/** A source key is stable inside one Order and one identified provider/simulator. */
public record FillIdentity(UUID orderId, FillSource source, String provider, String sourceTradeKey) {
    public FillIdentity {
        Objects.requireNonNull(orderId); Objects.requireNonNull(source);
        if (!valid(provider, 128) || !valid(sourceTradeKey, 128))
            throw new IllegalArgumentException("Fill source identity must be bounded and nonblank");
    }
    static boolean valid(String value, int max) {
        return value != null && !value.isBlank() && value.length() <= max && value.equals(value.trim());
    }
}
