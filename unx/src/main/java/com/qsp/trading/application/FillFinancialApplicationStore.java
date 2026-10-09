package com.qsp.trading.application;

import com.qsp.trading.domain.FeeValuationEvidence;
import com.qsp.trading.domain.Fill;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Trading-owned local applied state, separate from external Order observations. */
public interface FillFinancialApplicationStore {
    ApplicationState claim(Fill fill, Instant at);
    Optional<FeeValuationEvidence> evidenceFor(UUID fillId);
    FeeValuationEvidence appendEvidence(FeeValuationEvidence evidence);
    void markPending(Fill fill, String state, Instant at);
    void addLocalOrderTotals(Fill fill);
    void markApplied(Fill fill, UUID evidenceId, Instant at);
    record ApplicationState(String state, UUID evidenceId) { }
    record LocalOrderTotals(BigDecimal quantity, BigDecimal quote, long fillCount) { }
    Optional<LocalOrderTotals> localOrderTotals(UUID orderId);
    LocalOrderTotals persistedOrderTotals(UUID orderId);
    void markUnappliedExitStale(UUID orderId, Instant at);
    void lockOrderForFinalization(UUID orderId);
    boolean hasUnappliedFill(UUID orderId);
    boolean entryFinalized(UUID orderId);
    void recordEntryFinalization(com.qsp.trading.domain.Order order,
            LocalOrderTotals totals, BigDecimal released, Instant at);
}
