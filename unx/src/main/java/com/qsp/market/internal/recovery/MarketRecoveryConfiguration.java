package com.qsp.market.internal.recovery;

import com.qsp.common.time.QspClock;
import com.qsp.market.application.MarketFreshnessEvaluator;
import com.qsp.market.application.MarketGapDetector;
import com.qsp.market.application.MarketHistoryGateway;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketRecoveryCoordinator;
import com.qsp.market.application.MarketReconciler;
import com.qsp.market.application.ProcessMarketKlineUseCase;
import com.qsp.market.application.RecoveryRetryWaiter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MarketRecoveryProperties.class)
class MarketRecoveryConfiguration {
    @Bean
    RecoveryRetryWaiter recoveryRetryWaiter() { return new TimedRecoveryRetryWaiter(); }

    @Bean
    @ConditionalOnProperty(prefix = "qsp.market.binance", name = "enabled", havingValue = "true")
    MarketRecoveryCoordinator marketRecoveryCoordinator(MarketKlineRepository repository,
            MarketHistoryGateway history, MarketFreshnessEvaluator freshness,
            ProcessMarketKlineUseCase processor, QspClock clock, MarketRecoveryProperties properties,
            RecoveryRetryWaiter waiter, MeterRegistry meters) {
        return new MarketRecoveryCoordinator(repository, history, new MarketGapDetector(),
                freshness, processor, clock, properties.settings(), waiter, meters);
    }

    @Bean
    @ConditionalOnProperty(prefix = "qsp.market.binance", name = "enabled", havingValue = "true")
    MarketReconciler marketReconciler(MarketHistoryGateway history, MarketKlineRepository repository,
            ProcessMarketKlineUseCase processor, QspClock clock, MarketRecoveryProperties properties,
            RecoveryRetryWaiter waiter) {
        return new MarketReconciler(history, repository, processor, clock,
                properties.getReconciliationBars(), properties.settings(), waiter);
    }
}
