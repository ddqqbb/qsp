package com.qsp.trading.api;

import com.qsp.portfolio.api.PositionPnLView;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Applied settlement is distinct from complete external execution evidence. */
public record PositionFinancialReadiness(UUID portfolioId, UUID positionId,
        Optional<PositionPnLView> appliedPnL, boolean executionFactsComplete,
        Set<Reason> reasons) {
    public enum Reason {
        PENDING_FEE_VALUATION, PENDING_AUTHORITY, STALE_EXIT_FLOW,
        INCOMPLETE_EXECUTION_FACTS
    }

    public PositionFinancialReadiness {
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(positionId);
        Objects.requireNonNull(appliedPnL);
        reasons = Set.copyOf(Objects.requireNonNull(reasons));
        if (executionFactsComplete == reasons.contains(Reason.INCOMPLETE_EXECUTION_FACTS))
            throw new IllegalArgumentException("execution completeness contradicts reasons");
        appliedPnL.ifPresent(pnl -> {
            if (!portfolioId.equals(pnl.portfolioId()) || !positionId.equals(pnl.positionId()))
                throw new IllegalArgumentException("PnL lineage mismatch");
        });
    }

    public boolean ready() { return appliedPnL.isPresent() && reasons.isEmpty(); }
}
