package com.qsp.market.internal.binance.config;

import com.qsp.common.time.QspClock;
import com.qsp.market.application.MarketHistoryGateway;
import com.qsp.market.application.MarketStreamGateway;
import com.qsp.market.application.MarketSubscriptionCatalog;
import com.qsp.market.internal.binance.BinanceRestHistoryGateway;
import com.qsp.market.internal.binance.websocket.BinanceWebSocketMarketStreamGateway;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(BinanceMarketProperties.class)
class BinanceMarketConfiguration {
    @Bean
    MarketSubscriptionCatalog marketSubscriptionCatalog(BinanceMarketProperties properties) {
        return new MarketSubscriptionCatalog(properties.getSymbols(), properties.getIntervals());
    }

    @Bean
    @ConditionalOnProperty(prefix = "qsp.market.binance", name = "enabled", havingValue = "true")
    MarketHistoryGateway marketHistoryGateway(BinanceMarketProperties properties,
                                              QspClock clock, MeterRegistry meters) {
        return new BinanceRestHistoryGateway(properties, clock, meters);
    }

    @Bean
    @ConditionalOnProperty(prefix = "qsp.market.binance", name = "enabled", havingValue = "true")
    MarketStreamGateway marketStreamGateway(BinanceMarketProperties properties,
                                            QspClock clock, MeterRegistry meters) {
        return new BinanceWebSocketMarketStreamGateway(properties, clock, meters);
    }
}
