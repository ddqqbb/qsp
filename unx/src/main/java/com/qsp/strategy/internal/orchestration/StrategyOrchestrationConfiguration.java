package com.qsp.strategy.internal.orchestration;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.ActivePositionExitFacts;
import com.qsp.portfolio.api.QualifiedTrailingPeaks;
import com.qsp.strategy.api.StrategyExitDefinitions;
import com.qsp.strategy.application.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.runtime.DefaultStrategyRuntime;
import com.qsp.strategy.domain.runtime.StrategyRuntime;
import com.qsp.strategy.domain.signal.SignalEngine;
import com.qsp.strategy.internal.signal.JooqSignalRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class StrategyOrchestrationConfiguration {
    @Bean IndicatorCalculatorRegistry orchestrationIndicatorCalculators() {
        return IndicatorCalculatorRegistry.production();
    }

    @Bean IndicatorContextBuilder orchestrationHistory(MarketQueryService market,
            IndicatorCalculatorRegistry calculators) {
        return new IndicatorContextBuilder(market, calculators);
    }

    @Bean IndicatorEngine orchestrationIndicators(IndicatorCalculatorRegistry calculators) {
        return new DefaultIndicatorEngine(calculators);
    }

    @Bean StrategyRuntime strategyRuntime() { return new DefaultStrategyRuntime(); }

    @Bean StrategySignalStateReconstructor strategySignalStateReconstructor(MarketQueryService market,
            IndicatorContextBuilder history, IndicatorEngine indicators, SignalEngine signalEngine,
            SignalEvaluationUseCase signals, JooqSignalRepository repository, QspClock clock,
            PlatformTransactionManager transactionManager) {
        return new StrategySignalStateReconstructor(market, history, indicators, signalEngine,
                signals, repository, repository, clock, transactionManager);
    }

    /** Fail closed when no authoritative Portfolio adapter is available. */
    @ConditionalOnMissingBean(StrategyPortfolioContextProvider.class)
    @Bean StrategyPortfolioContextProvider strategyPortfolioContextProvider(
            ObjectProvider<PortfolioQueries> queries, ObjectProvider<PositionQueries> positionQueries,
            ObjectProvider<ActivePositionExitFacts> activeFacts,
            ObjectProvider<QualifiedTrailingPeaks> trailingPeaks) {
        var portfolioQueries = queries.getIfAvailable();
        var positions = positionQueries.getIfAvailable();
        var facts = activeFacts.getIfAvailable();
        return portfolioQueries == null || positions == null || facts == null
                ? (version, symbol, marketTime, mode, runScope) -> java.util.Optional.empty()
                : new PersistedStrategyPortfolioContextProvider(portfolioQueries, positions, facts,
                        trailingPeaks.getIfAvailable());
    }

    @Bean StrategyEvaluationOrchestrator strategyEvaluationOrchestrator(MarketQueryService market,
            MarketStatusQueryService marketStatus, StrategyVersionRepository versions,
            StrategyVersionUseCase versionUseCase, IndicatorContextBuilder history,
            IndicatorEngine indicators, SignalEvaluationUseCase signals,
            StrategySignalStateReconstructor reconstructor, StrategyRuntime runtime,
            StrategyPortfolioContextProvider portfolios, SaveStrategyEvaluationUseCase evaluations,
            QspClock clock, StrategyExitDefinitions exitDefinitions) {
        return new StrategyEvaluationOrchestrator(market, marketStatus, versions, versionUseCase,
                history, indicators, signals, reconstructor, runtime, portfolios, evaluations, clock,
                com.qsp.strategy.domain.context.ExecutionMode.LIVE, null, exitDefinitions);
    }

    @Bean KlineClosedStrategyListener klineClosedStrategyListener(StrategyEvaluationOrchestrator orchestrator) {
        return new KlineClosedStrategyListener(orchestrator);
    }
}
