package com.qsp.trading.application;

import java.math.BigDecimal;
import java.util.UUID;

/** Indicative snapshot only; final admission must recheck all authority. */
public record NormalizedExecutionCandidate(UUID tradingIntentId, BigDecimal quantity,
        BigDecimal quoteAmount, BigDecimal referencePrice, String rulesSource, String rulesRevision) { }
