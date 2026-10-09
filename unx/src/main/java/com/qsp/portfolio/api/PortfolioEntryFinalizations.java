package com.qsp.portfolio.api;

import java.math.BigDecimal;

public interface PortfolioEntryFinalizations {
    BigDecimal finalizeEntry(EntryFinalizationFact fact);
}
