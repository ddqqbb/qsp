package com.qsp.market.application;

import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import java.util.Objects;

/** Public Market read use case; no Portfolio or current MarketStatus authority is inferred. */
public final class MarketValuationPriceUseCase implements MarketValuationPriceQueryService {
    private final MarketValuationPriceRepository repository;

    public MarketValuationPriceUseCase(MarketValuationPriceRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public ValuationPriceEvidence priceAt(ValuationPriceRequest request) {
        return repository.priceAt(request);
    }
}
