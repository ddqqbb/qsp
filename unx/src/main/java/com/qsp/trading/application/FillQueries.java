package com.qsp.trading.application;

import com.qsp.trading.api.FillView;
import com.qsp.trading.api.Fills;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class FillQueries implements Fills {
    private final FillStore store;
    public FillQueries(FillStore store) { this.store = Objects.requireNonNull(store); }
    @Override public Optional<FillView> byId(UUID portfolioId, UUID fillId) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(fillId);
        return store.byId(fillId).filter(f -> portfolioId.equals(f.portfolioId())).map(FillView::new);
    }
    @Override public List<FillView> byOrder(UUID portfolioId, UUID orderId, int limit) {
        Objects.requireNonNull(portfolioId); Objects.requireNonNull(orderId);
        if (limit < 1 || limit > 100) throw new IllegalArgumentException("Fill query limit out of range");
        return store.byOrder(portfolioId, orderId, limit).stream().map(FillView::new).toList();
    }
}
