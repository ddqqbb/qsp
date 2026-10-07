package com.qsp.portfolio.internal;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.application.PortfolioSnapshotUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class PortfolioPersistenceConfiguration {
    @Bean JooqPortfolioRepository portfolioRepository(DSLContext dsl) {
        return new JooqPortfolioRepository(dsl);
    }

    @Bean PortfolioSnapshotUseCase portfolioSnapshotUseCase(PortfolioStore store, QspClock clock) {
        return new PortfolioSnapshotUseCase(store, clock);
    }
}
