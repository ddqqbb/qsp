package com.qsp.trading.application;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Indicative snapshot only; final admission must recheck all authority.
 * resolvedQuantity is the CLOSE input before normalization, null for quote-sized OPEN.
 */
public record NormalizedExecutionCandidate(UUID tradingIntentId, BigDecimal resolvedQuantity, BigDecimal quantity,
        BigDecimal quoteAmount, BigDecimal referencePrice, String rulesSource, String rulesRevision) { }
