package com.qsp.portfolio.internal;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.application.PortfolioSnapshotUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.application.PositionApplicationUseCase;
import com.qsp.portfolio.application.PositionStore;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class PortfolioPersistenceConfiguration {
    @Bean JooqPortfolioRepository portfolioRepository(DSLContext dsl) {
        return new JooqPortfolioRepository(dsl);
    }

    @Bean JooqPositionRepository positionRepository(DSLContext dsl) {
        return new JooqPositionRepository(dsl);
    }

    @Primary @Bean PositionApplicationUseCase positionApplicationUseCase(PositionStore store) {
        return new PositionApplicationUseCase(store);
    }

    @Bean PortfolioSnapshotUseCase portfolioSnapshotUseCase(PortfolioStore store, QspClock clock) {
        return new PortfolioSnapshotUseCase(store, clock);
    }
}
