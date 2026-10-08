package com.qsp.trading.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class DecisionAction {
    private DecisionAction() { }

    public static Optional<TradingAction> normalize(DecisionKind kind, UUID targetPositionId) {
        Objects.requireNonNull(kind, "kind");
        return switch (kind) {
            case BUY -> {
                if (targetPositionId != null) throw new IllegalArgumentException("BUY cannot target a Position");
                yield Optional.of(TradingAction.OPEN_POSITION);
            }
            case SELL -> {
                if (targetPositionId == null) throw new IllegalArgumentException("SELL requires a Position");
                yield Optional.of(TradingAction.CLOSE_POSITION);
            }
            case HOLD, SKIP, NO_ACTION -> Optional.empty();
        };
    }
}
