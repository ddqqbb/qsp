package com.qsp.strategy.internal.version;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.StrategyVersionUseCase;
import com.qsp.strategy.application.StrategyExitDefinitionQuery;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.signal.SignalComponentEvaluatorRegistry;
import com.qsp.strategy.domain.version.StrategyValidator;
import com.qsp.strategy.domain.version.StrategyVersionFactory;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class StrategyVersionConfiguration {
    @Bean JooqStrategyVersionRepository strategyVersionRepository(DSLContext dsl) {
        return new JooqStrategyVersionRepository(dsl);
    }
    @Bean StrategyExitDefinitionQuery strategyExitDefinitionQuery(JooqStrategyVersionRepository repository) {
        return new StrategyExitDefinitionQuery(repository);
    }

    @Bean StrategyVersionUseCase strategyVersionUseCase(JooqStrategyVersionRepository repository,
            SignalComponentEvaluatorRegistry evaluators, QspClock clock, PlatformTransactionManager manager) {
        return new StrategyVersionUseCase(repository,
                new StrategyVersionFactory(new StrategyValidator(IndicatorCalculatorRegistry.production(), evaluators)),
                clock, manager);
    }
}
