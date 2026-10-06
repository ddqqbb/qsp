package com.qsp.strategy.internal.orchestration;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.strategy.application.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.runtime.DefaultStrategyRuntime;
import com.qsp.strategy.domain.runtime.StrategyRuntime;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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

    /** M3 has no financial authority; M4 must supply the real adapter. */
    @ConditionalOnMissingBean(StrategyPortfolioContextProvider.class)
    @Bean StrategyPortfolioContextProvider strategyPortfolioContextProvider() {
        return (version, symbol, marketTime) -> java.util.Optional.empty();
    }

    @Bean StrategyEvaluationOrchestrator strategyEvaluationOrchestrator(MarketQueryService market,
            MarketStatusQueryService marketStatus, StrategyVersionRepository versions,
            StrategyVersionUseCase versionUseCase, IndicatorContextBuilder history,
            IndicatorEngine indicators, SignalEvaluationUseCase signals, StrategyRuntime runtime,
            StrategyPortfolioContextProvider portfolios, SaveStrategyEvaluationUseCase evaluations,
            QspClock clock) {
        return new StrategyEvaluationOrchestrator(market, marketStatus, versions, versionUseCase,
                history, indicators, signals, runtime, portfolios, evaluations, clock);
    }

    @Bean KlineClosedStrategyListener klineClosedStrategyListener(StrategyEvaluationOrchestrator orchestrator) {
        return new KlineClosedStrategyListener(orchestrator);
    }
}
