package com.qsp.trading.internal;

import com.qsp.portfolio.api.PositionQueries;
import com.qsp.trading.application.ExecutionRequestPreparation;
import com.qsp.trading.application.ExecutionRequestQueries;
import com.qsp.trading.application.TradingIntentStore;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class ExecutionRequestPersistenceConfiguration {
    @Bean JooqExecutionRequestRepository executionRequestRepository(DSLContext dsl) {
        return new JooqExecutionRequestRepository(dsl);
    }
    @Bean ExecutionRequestQueries executionRequestQueries(JooqExecutionRequestRepository repository) {
        return new ExecutionRequestQueries(repository);
    }
    @Bean ExecutionRequestPreparation executionRequestPreparation(JooqExecutionRequestRepository repository,
            TradingIntentStore intents, PositionQueries positions) {
        return new ExecutionRequestPreparation(repository, intents, positions);
    }
}
