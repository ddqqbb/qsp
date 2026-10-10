package com.qsp.market.api;

/** Public read-only Market authority for a single explicitly bounded price observation. */
public interface MarketValuationPriceQueryService {
    ValuationPriceEvidence priceAt(ValuationPriceRequest request);
}
