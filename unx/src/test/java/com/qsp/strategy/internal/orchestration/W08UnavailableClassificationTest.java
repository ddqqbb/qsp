package com.qsp.strategy.internal.orchestration;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.portfolio.api.PortfolioValuationResult.Reason;
import com.qsp.strategy.domain.decision.ReasonCode;
import java.util.List;
import org.junit.jupiter.api.Test;

class W08UnavailableClassificationTest {
    @Test void singleSourceReasonsDoNotCollapseIntoGenericUnavailable() {
        assertEquals(ReasonCode.FEE_VALUATION_PENDING,
                classified(Reason.PENDING_EXIT_FEE_ESTIMATE).unavailablePrimary());
        assertEquals(ReasonCode.MARKET_VALUATION_NOT_READY,
                classified(Reason.PENDING_MARKET_VALUATION).unavailablePrimary());
        assertEquals(ReasonCode.AUTHORITY_NOT_READY,
                classified(Reason.PENDING_AUTHORITY).unavailablePrimary());
        assertEquals(ReasonCode.QUOTE_PROOF_NOT_READY,
                classified(Reason.CURRENCY_PROOF_UNAVAILABLE).unavailablePrimary());
        var feeCodes = classified(Reason.PENDING_FEE_VALUATION, Reason.PENDING_EXIT_FEE_ESTIMATE);
        assertEquals(ReasonCode.FEE_VALUATION_PENDING, feeCodes.unavailablePrimary());
        assertEquals(List.of("PENDING_EXIT_FEE_ESTIMATE", "PENDING_FEE_VALUATION"),
                feeCodes.sourceReasons());
    }

    @Test void independentSourcesOrInvalidCoreGetGenericWithSortedSpecificEvidence() {
        var combined = classified(Reason.PENDING_MARKET_VALUATION, Reason.PENDING_EXIT_FEE_ESTIMATE,
                Reason.PENDING_MARKET_VALUATION);
        assertEquals(ReasonCode.PNL_NOT_READY, combined.unavailablePrimary());
        assertEquals(List.of(ReasonCode.FEE_VALUATION_PENDING,
                ReasonCode.MARKET_VALUATION_NOT_READY), combined.unavailableSecondary());
        assertEquals(List.of("PENDING_EXIT_FEE_ESTIMATE", "PENDING_MARKET_VALUATION"),
                combined.sourceReasons());
        var invalid = classified(Reason.INCONSISTENT_SNAPSHOT, Reason.PENDING_EXIT_FEE_ESTIMATE);
        assertEquals(ReasonCode.PNL_NOT_READY, invalid.unavailablePrimary());
        assertEquals(List.of(ReasonCode.FEE_VALUATION_PENDING), invalid.unavailableSecondary());
        assertEquals(ReasonCode.PNL_NOT_READY, classified(Reason.UNPROVEN_LEGACY).unavailablePrimary());
        assertEquals(ReasonCode.PNL_NOT_READY, classified().unavailablePrimary());
    }

    private static com.qsp.strategy.domain.context.ExitProfitInput classified(Reason... reasons) {
        return PersistedStrategyPortfolioContextProvider.unavailable(List.of(reasons));
    }
}
