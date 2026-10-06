package com.qsp.strategy.internal.evaluation;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.SaveStrategyEvaluationUseCase;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.ApplicationEventPublisher;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class EvaluationPersistenceConfiguration {
    @Bean com.qsp.strategy.application.StrategyEvaluationObservation strategyEvaluationObservation(
            MeterRegistry meters) {
        return new MicrometerStrategyEvaluationObservation(meters);
    }
    @Bean com.qsp.strategy.api.StrategyEvaluationQueries strategyEvaluationQueries(
            JooqStrategyEvaluationRepository repository) {
        return new StrategyEvaluationQueryAdapter(repository);
    }
    @Bean JooqStrategyEvaluationRepository strategyEvaluationRepository(DSLContext dsl) {
        return new JooqStrategyEvaluationRepository(dsl);
    }

    @Bean SaveStrategyEvaluationUseCase saveStrategyEvaluationUseCase(
            JooqStrategyEvaluationRepository repository, QspClock clock, PlatformTransactionManager manager,
            ApplicationEventPublisher events, com.qsp.strategy.application.StrategyEvaluationObservation observation) {
        return new SaveStrategyEvaluationUseCase(repository, clock, new BuildInfoRuntimeRevisionSource(),
                manager, events, observation);
    }
}
