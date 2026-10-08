package com.qsp.trading.internal;

import com.qsp.trading.application.TradingIntentUseCase;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class TradingIntentPersistenceConfiguration {
    @Bean JooqTradingIntentRepository tradingIntentRepository(DSLContext dsl) {
        return new JooqTradingIntentRepository(dsl);
    }
    @Bean TradingIntentUseCase tradingIntentUseCase(JooqTradingIntentRepository repository) {
        return new TradingIntentUseCase(repository);
    }
}
