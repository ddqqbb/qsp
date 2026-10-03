package com.qsp.market.internal.persistence;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.LiveClosedEventGate;
import com.qsp.market.application.ProcessMarketKlineUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
public class MarketPersistenceConfiguration {
    @Bean
    MarketKlineRepository marketKlineRepository(DSLContext dsl, PlatformTransactionManager manager,
            QspClock clock, MeterRegistry meters) {
        return new JooqMarketKlineRepository(dsl, manager, clock, meters);
    }

    @Bean
    MarketQueryService marketQueryService(MarketKlineRepository repository) {
        return new PostgresMarketQueryService(repository);
    }

    @Bean
    @ConditionalOnMissingBean(LiveClosedEventGate.class)
    LiveClosedEventGate liveClosedEventGate() {
        return envelope -> false;
    }

    @Bean
    ProcessMarketKlineUseCase processMarketKlineUseCase(MarketKlineRepository repository, MeterRegistry meters,
            LiveClosedEventGate gate, ApplicationEventPublisher events, QspClock clock) {
        return new ProcessMarketKlineUseCase(repository, meters, gate, events, clock);
    }
}
