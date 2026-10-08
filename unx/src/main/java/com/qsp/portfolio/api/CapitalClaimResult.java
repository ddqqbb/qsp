package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Portfolio-stage result only; no TradingIntent or ExecutionRequest state is implied. */
public record CapitalClaimResult(Status status, UUID reservationId, UUID positionId,
        UUID tradingIntentId, UUID portfolioId, BigDecimal amount) {
    public enum Status { RESERVED, ALREADY_RESERVED, NO_AVAILABLE_CAPITAL,
        POSITION_LIMIT_REACHED, INVALID, INCONSISTENT, UNAVAILABLE }

    public static CapitalClaimResult rejected(Status status, CapitalClaim claim) {
        return new CapitalClaimResult(status, null, null, claim.tradingIntentId(),
                claim.portfolioId(), claim.amount());
    }
}
