package com.qsp.strategy.internal.orchestration;

import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.api.PortfolioValuations;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.strategy.application.StrategyPortfolioContextProvider;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.PortfolioContext;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Read-only Strategy projection of persisted M4 financial facts. */
public final class PersistedStrategyPortfolioContextProvider implements StrategyPortfolioContextProvider {
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final PortfolioValuations valuations;

    public PersistedStrategyPortfolioContextProvider(PortfolioQueries portfolios, PositionQueries positions) {
        this(portfolios, positions, null);
    }

    public PersistedStrategyPortfolioContextProvider(PortfolioQueries portfolios, PositionQueries positions,
            PortfolioValuations valuations) {
        this.portfolios = Objects.requireNonNull(portfolios);
        this.positions = Objects.requireNonNull(positions);
        this.valuations = valuations;
    }

    @Override public Optional<Context> load(UUID strategyVersionId, String symbol, Instant asOfMarketTime,
            ExecutionMode mode, String runScope) {
        Objects.requireNonNull(strategyVersionId);
        Objects.requireNonNull(symbol);
        Objects.requireNonNull(asOfMarketTime);
        Objects.requireNonNull(mode);
        var scope = new PortfolioScope(mode.name(), runScope);
        var portfolio = portfolios.byScope(scope);
        if (portfolio.isEmpty()) return Optional.empty();
        var p = portfolio.orElseThrow();
        var snapshot = portfolios.snapshotAt(p.portfolioId(), asOfMarketTime);
        if (snapshot.isEmpty()) return Optional.empty();
        var s = snapshot.orElseThrow();
        // Raw Position persistence cannot yet supply authoritative currentNetProfitRate (W07).
        if (positions.activeCount(p.portfolioId()) != 0 || s.activePositionCount() != 0
                || s.positionCapital().signum() != 0
                || p.positionCapital().signum() != 0 || s.capitalUtilization().isEmpty()
                || s.revision() != p.revision()
                || !s.accountingCurrency().equals(p.accountingCurrency())
                || s.availableCapital().compareTo(p.availableCapital()) != 0
                || s.frozenCapital().compareTo(p.frozenCapital()) != 0
                || s.positionCapital().compareTo(p.positionCapital()) != 0
                || s.realizedPnL().compareTo(p.realizedPnL()) != 0) return Optional.empty();
        return Optional.of(new Context(List.of(), new PortfolioContext(s.availableCapital(),
                s.frozenCapital(), s.positionCapital(), s.realizedPnL(), s.unrealizedPnL(),
                s.equity(), s.capitalUtilization().orElseThrow(), s.activePositionCount())));
    }
}
