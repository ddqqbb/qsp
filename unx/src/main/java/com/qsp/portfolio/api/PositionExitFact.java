package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;

/** Already normalized exit values; released cost and PnL are caller supplied. */
public record PositionExitFact(BigDecimal soldQuantity, BigDecimal releasedCostBasis,
        BigDecimal realizedPnLDelta, Instant executedAt, Instant processedAt) { }
