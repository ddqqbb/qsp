package com.qsp.market.internal.binance.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(BinanceMarketProperties.class)
class BinanceMarketConfiguration {
}
