package com.qsp.trading.application;

import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.PositionPnLInterpretations;
import com.qsp.trading.api.PositionFinancialQueries;
import com.qsp.trading.api.PositionFinancialReadiness;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/** Snapshot-isolated read of Portfolio-owned economics and Trading-owned evidence. */
public final class PositionFinancialQueryUseCase implements PositionFinancialQueries {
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
}
