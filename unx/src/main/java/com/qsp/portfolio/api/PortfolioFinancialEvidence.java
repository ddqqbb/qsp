package com.qsp.portfolio.api;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Portfolio's outbound evidence port, implemented by Trading inside the caller's ledger boundary. */
public interface PortfolioFinancialEvidence {
    Readiness forValuation(PortfolioView portfolio, PositionView position);

    record Readiness(Optional<PositionPnLView> appliedPnL, boolean executionFactsComplete,
            Set<Reason> reasons) {
        public enum Reason {
            PENDING_FEE_VALUATION, PENDING_AUTHORITY, STALE_EXIT_FLOW,
            INCOMPLETE_EXECUTION_FACTS
        }
        public Readiness {
            Objects.requireNonNull(appliedPnL);
            reasons = Set.copyOf(Objects.requireNonNull(reasons));
            if (executionFactsComplete == reasons.contains(Reason.INCOMPLETE_EXECUTION_FACTS))
                throw new IllegalArgumentException("execution completeness contradicts reasons");
        }
    }
}
