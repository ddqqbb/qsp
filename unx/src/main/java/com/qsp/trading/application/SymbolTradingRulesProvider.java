package com.qsp.trading.application;

import com.qsp.trading.domain.ExecutionMode;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

/** Exchange-neutral executable rules and trusted price observation. */
public interface SymbolTradingRulesProvider {
    Optional<SymbolTradingRules> rules(String symbol, ExecutionMode mode, Instant checkedAt);

    record SymbolTradingRules(String symbol, String quoteCurrency, BigDecimal minQuantity,
            BigDecimal maxQuantity, BigDecimal stepSize, BigDecimal minNotional,
            BigDecimal tickSize, BigDecimal referencePrice, Instant priceAsOf,
            Instant asOf, String source, String revision) { }
}
