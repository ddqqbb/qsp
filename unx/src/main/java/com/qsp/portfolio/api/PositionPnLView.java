package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Applied cumulative values only; no market estimate or historical per-Fill allocation. */
public record PositionPnLView(UUID portfolioId, UUID positionId, long portfolioRevision,
        long positionRevision, BigDecimal acquisitionCost, BigDecimal remainingCostBasis,
        BigDecimal releasedCostBasisToDate, BigDecimal appliedRealizedPnL) { }
