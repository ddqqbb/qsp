package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Terminal observation and complete persisted execution coverage for one exit generation. */
public record PositionExitClosure(UUID tradingIntentId, UUID orderId, String terminalStatus,
        BigDecimal observedQuantity, BigDecimal observedQuote,
        BigDecimal persistedQuantity, BigDecimal persistedQuote) { }
