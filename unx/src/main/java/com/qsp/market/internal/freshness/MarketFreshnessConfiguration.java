package com.qsp.market.internal.freshness;

import com.qsp.common.time.QspClock;
import com.qsp.market.application.MarketFreshnessEvaluator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MarketFreshnessProperties.class)
class MarketFreshnessConfiguration {
    @Bean
    MarketFreshnessEvaluator marketFreshnessEvaluator(QspClock clock, MarketFreshnessProperties properties) {
        return new MarketFreshnessEvaluator(clock, properties.getAllowedCloseDelay());
    }
}
