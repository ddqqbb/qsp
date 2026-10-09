package com.qsp.trading.application;

import com.qsp.trading.domain.FeeValuationEvidence;
import com.qsp.trading.domain.Fill;
import java.util.Optional;

/** Explicitly injected, auditable Paper/Backtest/Shadow/Experiment fixture authority. */
public interface FinancialSourceAuthority {
    /** Return the proved traded base asset; an absent or ambiguous mapping blocks application. */
    Optional<String> baseAsset(Fill canonicalFill);
    /** Caller supplied issuer text alone is never sufficient to authorize evidence. */
    boolean permits(Fill canonicalFill, FeeValuationEvidence evidence);
}
