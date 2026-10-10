package com.qsp.trading.application;

import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.PositionPnLInterpretations;
import com.qsp.portfolio.api.PortfolioView;
import com.qsp.portfolio.api.PositionView;
import com.qsp.portfolio.api.PortfolioFinancialEvidence;
import com.qsp.trading.api.PositionFinancialQueries;
import com.qsp.trading.api.PositionFinancialReadiness;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.sql.Connection;

/** Snapshot-isolated read of Portfolio-owned economics and Trading-owned evidence. */
public final class PositionFinancialQueryUseCase implements PositionFinancialQueries, PortfolioFinancialEvidence {
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final PositionPnLInterpretations interpretations;
    private final PositionFinancialEvidenceStore evidence;
    private final TransactionTemplate transaction;

    public PositionFinancialQueryUseCase(PortfolioQueries portfolios, PositionQueries positions,
            PositionPnLInterpretations interpretations, PositionFinancialEvidenceStore evidence,
            PlatformTransactionManager manager) {
        this.portfolios = Objects.requireNonNull(portfolios);
        this.positions = Objects.requireNonNull(positions);
        this.interpretations = Objects.requireNonNull(interpretations);
        this.evidence = Objects.requireNonNull(evidence);
        transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        transaction.setReadOnly(true);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    }

    @Override public Optional<PositionFinancialReadiness> byPosition(UUID portfolioId, UUID positionId) {
        Objects.requireNonNull(portfolioId);
        Objects.requireNonNull(positionId);
        return transaction.execute(ignored -> {
            var p = positions.byPositionId(positionId).filter(value ->
                    portfolioId.equals(value.portfolioId()));
            if (p.isEmpty()) return Optional.empty();
            var portfolio = portfolios.byId(portfolioId).orElseThrow(() ->
                    new IllegalStateException("Position has no Portfolio"));
            var facts = evidence.inspect(portfolioId, positionId);
            boolean established = facts.hasAppliedEntry() && p.orElseThrow().acquisitionCost().signum() > 0;
            var pnl = established ? Optional.of(interpretations.interpret(p.orElseThrow(), portfolio))
                    : Optional.<com.qsp.portfolio.api.PositionPnLView>empty();
            pnl.ifPresent(value -> interpretations.requireSettlementConsistency(
                    value, facts.appliedNetSellIncome()));
            return Optional.of(new PositionFinancialReadiness(portfolioId, positionId, pnl,
                    facts.executionFactsComplete(), facts.reasons()));
        });
    }

    private PositionFinancialReadiness withinLedgerSnapshot(
            PortfolioView portfolio, PositionView position) {
        Objects.requireNonNull(portfolio);
        Objects.requireNonNull(position);
        if (!TransactionSynchronizationManager.isActualTransactionActive()
                || !Integer.valueOf(Connection.TRANSACTION_REPEATABLE_READ).equals(
                        TransactionSynchronizationManager.getCurrentTransactionIsolationLevel()))
            throw new IllegalStateException("Trading ledger evidence requires caller repeatable-read transaction");
        if (!portfolio.portfolioId().equals(position.portfolioId()))
            throw new IllegalArgumentException("Position/Portfolio lineage mismatch");
        var facts = evidence.inspect(portfolio.portfolioId(), position.positionId());
        boolean established = facts.hasAppliedEntry() && position.acquisitionCost().signum() > 0;
        var pnl = established ? Optional.of(interpretations.interpret(position, portfolio))
                : Optional.<com.qsp.portfolio.api.PositionPnLView>empty();
        pnl.ifPresent(value -> interpretations.requireSettlementConsistency(
                value, facts.appliedNetSellIncome()));
        return new PositionFinancialReadiness(portfolio.portfolioId(), position.positionId(), pnl,
                facts.executionFactsComplete(), facts.reasons());
    }

    @Override public PortfolioFinancialEvidence.Readiness forValuation(
            PortfolioView portfolio, PositionView position) {
        var readiness = withinLedgerSnapshot(portfolio, position);
        return new PortfolioFinancialEvidence.Readiness(readiness.appliedPnL(),
                readiness.executionFactsComplete(), readiness.reasons().stream()
                        .map(reason -> PortfolioFinancialEvidence.Readiness.Reason.valueOf(reason.name()))
                        .collect(java.util.stream.Collectors.toUnmodifiableSet()));
    }
}
