package com.qsp.portfolio.application;

import com.qsp.portfolio.api.PositionPnLInterpretations;
import com.qsp.portfolio.api.PositionPnLView;
import com.qsp.portfolio.api.PositionView;
import com.qsp.portfolio.api.PortfolioView;
import com.qsp.portfolio.domain.PositionPnLCalculator;
import java.math.BigDecimal;
import java.util.Objects;

public final class PositionPnLInterpretationUseCase implements PositionPnLInterpretations {
    @Override public PositionPnLView interpret(PositionView position, PortfolioView portfolio) {
        Objects.requireNonNull(position);
        Objects.requireNonNull(portfolio);
        if (!position.portfolioId().equals(portfolio.portfolioId()))
            throw new IllegalArgumentException("Position/Portfolio lineage mismatch");
        PositionPnLCalculator.requireCapitalConservation(portfolio.initialCapital(),
                portfolio.availableCapital(), portfolio.frozenCapital(),
                portfolio.positionCapital(), portfolio.realizedPnL());
        var cost = PositionPnLCalculator.interpret(position.grossBuyQuoteAmount(),
                position.entryFeeQuoteValue(), position.acquisitionCost(),
                position.remainingCostBasis(), position.realizedPnL(),
                position.remainingQuantity(), "CLOSED".equals(position.state()));
        return new PositionPnLView(portfolio.portfolioId(), position.positionId(),
                portfolio.revision(), position.revision(), cost.acquisitionCost(),
                cost.remainingCostBasis(), cost.releasedCostBasisToDate(),
                cost.appliedRealizedPnL());
    }

    @Override public void requireSettlementConsistency(PositionPnLView position,
            BigDecimal appliedNetSellIncome) {
        Objects.requireNonNull(position);
        PositionPnLCalculator.requireSettlementConsistency(
                new PositionPnLCalculator.CostBasis(position.acquisitionCost(),
                        position.remainingCostBasis(), position.releasedCostBasisToDate(),
                        position.appliedRealizedPnL()), appliedNetSellIncome);
    }
}
