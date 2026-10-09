package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Facts that must still match while the Position row is locked for exit. */
public record PositionExitExpectation(UUID portfolioId, String symbol, UUID strategyVersionId,
        long revision, BigDecimal normalizedQuantity, UUID tradingIntentId) { }
