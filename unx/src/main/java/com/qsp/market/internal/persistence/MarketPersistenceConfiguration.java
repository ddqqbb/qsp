package com.qsp.market.internal.persistence;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.application.CurrentMarketStatusQueryService;
import com.qsp.market.application.MarketSubscriptionCatalog;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketValuationPriceRepository;
import com.qsp.market.application.MarketValuationPriceUseCase;
import com.qsp.market.application.LiveClosedEventGate;
import com.qsp.market.application.MarketLiveRuntimeState;
import com.qsp.market.application.MarketReadinessEvaluator;
import com.qsp.market.application.MarketFreshnessEvaluator;
import com.qsp.market.application.ProcessMarketKlineUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
    MarketValuationPriceRepository marketValuationPriceRepository(DSLContext dsl) {
        return new JooqMarketValuationPriceRepository(dsl);
    }

    @Bean
    MarketValuationPriceQueryService marketValuationPriceQueryService(MarketValuationPriceRepository repository) {
        return new MarketValuationPriceUseCase(repository);
    }

    @Bean MarketStatusQueryService marketStatusQueryService(MarketKlineRepository repository,
            MarketLiveRuntimeState runtime, MarketReadinessEvaluator evaluator,
            MarketSubscriptionCatalog catalog) {
        return new CurrentMarketStatusQueryService(repository, runtime, evaluator, catalog);
    }

    @Bean MarketReadMetrics marketReadMetrics(MarketSubscriptionCatalog catalog,
            MarketStatusQueryService statuses, MeterRegistry meters) {
        return new MarketReadMetrics(catalog, statuses, meters);
    }

    @Bean MarketReadinessEvaluator marketReadinessEvaluator(QspClock clock, MarketFreshnessEvaluator freshness) {
        return new MarketReadinessEvaluator(clock, freshness);
    }

    @Bean MarketLiveRuntimeState marketLiveRuntimeState(MarketReadinessEvaluator readiness, MeterRegistry meters) {
        return new MarketLiveRuntimeState(readiness, meters);
    }

    @Bean
    ProcessMarketKlineUseCase processMarketKlineUseCase(MarketKlineRepository repository, MeterRegistry meters,
            LiveClosedEventGate gate, ApplicationEventPublisher events, QspClock clock) {
        return new ProcessMarketKlineUseCase(repository, meters, gate, events, clock);
    }
}
