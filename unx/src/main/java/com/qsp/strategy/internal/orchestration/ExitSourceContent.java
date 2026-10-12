package com.qsp.strategy.internal.orchestration;

import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.api.PortfolioView;
import com.qsp.portfolio.api.PositionNetProfitRateEvidence;
import com.qsp.portfolio.api.PositionPnLView;
import com.qsp.portfolio.api.PositionView;
import com.qsp.strategy.domain.version.StrategyCanonicalJson;
import tools.jackson.databind.json.JsonMapper;

/** Content of a verified V021/V022 pair, excluding capture identity and Peak-only metadata. */
final class ExitSourceContent {
    private static final JsonMapper JSON = new JsonMapper();

    private ExitSourceContent() { }

    static String hash(PortfolioValuationResult valuation, PositionNetProfitRateEvidence rates) {
        var request = valuation.request();
        var normalizedRates = rates.positions().stream().map(rate ->
                new PositionNetProfitRateEvidence.PositionRate(rate.positionId(), 0,
                        rate.strategyVersionId(), rate.kind(), rate.reasons(),
                        rate.originalAcquisitionCost(), rate.netProfit(), rate.netProfitRate(),
                        rate.returnPolicyId(), normalize(rate.appliedFinancialPnL()),
                        rate.marketFact(), rate.feeFact(), rate.quoteProof(), rate.runProof())).toList();
        var normalizedPositions = valuation.positions().stream().map(position ->
                new PortfolioValuationResult.PositionValuation(position.positionId(),
                        position.state(), 0, normalize(position.ledgerPosition()),
                        position.remainingQuantity(), position.remainingCostBasis(),
                        position.provenRealizedPnL(), normalize(position.appliedFinancialPnL()),
                        position.executionFactsComplete(), position.valuationPrice(),
                        position.estimatedGrossSellValue(), position.estimatedExitFeeQuote(),
                        position.estimatedNetExitIncome(), position.unrealizedPnL(),
                        position.unrealizedProfitRate(), position.totalPositionPnL(),
                        position.financialReasons(), position.marketReasons(),
                        position.marketCause(), position.feeCause(), position.marketFact(),
                        position.feeFact(), position.quoteProof())).toList();
        var ledger = valuation.ledgerPortfolio();
        PortfolioView normalizedLedger = ledger == null ? null : new PortfolioView(
                ledger.portfolioId(), ledger.scope(), ledger.accountingCurrency(),
                ledger.initialCapital(), ledger.availableCapital(), ledger.frozenCapital(),
                ledger.positionCapital(), ledger.realizedPnL(), 0, ledger.createdAt(), null);
        // Fixed-order JSON uses the complete qualified or partially unavailable source facts.
        // Snapshot IDs, capture time and revisions belong to proof identity, not event content.
        String canonical = JSON.writeValueAsString(new Object[] {
                request.portfolioId(), request.executionMode(), request.runScope(),
                request.runIdentity(), request.marketInterval(), request.valuationAsOf(),
                request.kind(), normalizedLedger, valuation.completeMemberCount(),
                normalizedPositions, valuation.financialReadiness(),
                valuation.marketValuationReadiness(), valuation.portfolioAggregationReadiness(),
                valuation.runProof(), valuation.tradeAuditReasons(), valuation.realizedPnL(),
                valuation.unrealizedPnL(), valuation.totalPnL(), valuation.costBasisCapital(),
                valuation.equity(), valuation.capitalUtilization(), normalizedRates
        });
        return StrategyCanonicalJson.hash(canonical).hex();
    }

    static String peakHash(PositionView position) {
        return StrategyCanonicalJson.hash(JSON.writeValueAsString(new Object[] {
                position.highestPrice(), position.highestProfitRate(), position.highestProfitRateAt()
        })).hex();
    }

    private static PositionPnLView normalize(PositionPnLView pnl) {
        return pnl == null ? null : new PositionPnLView(pnl.portfolioId(), pnl.positionId(),
                0, 0, pnl.acquisitionCost(), pnl.remainingCostBasis(),
                pnl.releasedCostBasisToDate(), pnl.appliedRealizedPnL());
    }

    private static PositionView normalize(PositionView position) {
        return new PositionView(position.positionId(), position.portfolioId(), position.symbol(),
                position.strategyVersionId(), position.entryTradingIntentId(),
                position.exitDefinitionReference(), position.state(), position.acquiredQuantity(),
                position.remainingQuantity(), position.grossBuyQuoteAmount(),
                position.entryFeeQuoteValue(), position.acquisitionCost(),
                position.remainingCostBasis(), position.realizedPnL(), position.averageEntryPrice(),
                null, null, null, position.createdAt(), position.openedAt(), position.closedAt(),
                null, 0, position.preExitState());
    }
}
