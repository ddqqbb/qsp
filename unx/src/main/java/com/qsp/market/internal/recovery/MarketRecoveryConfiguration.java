package com.qsp.market.internal.recovery;

import com.qsp.common.time.QspClock;
import com.qsp.market.application.MarketFreshnessEvaluator;
import com.qsp.market.application.MarketGapDetector;
import com.qsp.market.application.MarketHistoryGateway;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketRecoveryCoordinator;
import com.qsp.market.application.ProcessMarketKlineUseCase;
import com.qsp.market.application.RecoveryRetryWaiter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MarketRecoveryProperties.class)
class MarketRecoveryConfiguration {
    @Bean
    RecoveryRetryWaiter recoveryRetryWaiter() { return new TimedRecoveryRetryWaiter(); }

    @Bean
    @ConditionalOnBean({MarketKlineRepository.class, MarketHistoryGateway.class})
    MarketRecoveryCoordinator marketRecoveryCoordinator(MarketKlineRepository repository,
            MarketHistoryGateway history, MarketFreshnessEvaluator freshness,
            ProcessMarketKlineUseCase processor, QspClock clock, MarketRecoveryProperties properties,
            RecoveryRetryWaiter waiter) {
        return new MarketRecoveryCoordinator(repository, history, new MarketGapDetector(),
                freshness, processor, clock, properties.settings(), waiter);
    }
}
