package com.qsp.trading.application;

import com.qsp.trading.api.PositionFinancialReadiness.Reason;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

/** Trading-owned read projection; the implementation never mutates Fill/Order facts. */
public interface PositionFinancialEvidenceStore {
    Evidence inspect(UUID portfolioId, UUID positionId);

    record Evidence(boolean hasAppliedEntry, boolean executionFactsComplete,
            BigDecimal appliedNetSellIncome, Set<Reason> reasons) { }
}
