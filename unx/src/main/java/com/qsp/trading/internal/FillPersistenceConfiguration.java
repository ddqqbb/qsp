package com.qsp.trading.internal;

import com.qsp.trading.application.FillQueries;
import com.qsp.trading.application.FillFinancialApplicationStore;
import com.qsp.trading.application.FillFinancialApplicationUseCase;
import com.qsp.trading.application.FinancialSourceAuthority;
import com.qsp.trading.application.FillApplicationStageObserver;
import com.qsp.trading.application.PositionFinancialEvidenceStore;
import com.qsp.trading.application.PositionFinancialQueryUseCase;
import com.qsp.trading.application.ExecutionRequestStore;
import com.qsp.trading.application.TradingIntentStore;
import com.qsp.trading.application.OrderStore;
import com.qsp.common.time.QspClock;
import com.qsp.portfolio.api.PortfolioFillSettlements;
import com.qsp.portfolio.api.PortfolioEntryFinalizations;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.PositionPnLInterpretations;
import com.qsp.trading.api.PositionFinancialQueries;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/** Only read queries are exposed; no production Fill writer or application flow is wired. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class FillPersistenceConfiguration {
    @Bean PositionFinancialEvidenceStore positionFinancialEvidenceStore(DSLContext dsl) {
        return new JooqPositionFinancialEvidenceStore(dsl);
    }
    @Bean PositionFinancialQueryUseCase positionFinancialQueries(PortfolioQueries portfolios,
            PositionQueries positions, PositionPnLInterpretations interpretations,
            PositionFinancialEvidenceStore evidence, PlatformTransactionManager manager) {
        return new PositionFinancialQueryUseCase(portfolios, positions, interpretations,
                evidence, manager);
    }
    @Bean JooqFillRepository fillRepository(DSLContext dsl) { return new JooqFillRepository(dsl); }
    @Bean FillQueries fillQueries(JooqFillRepository repository) { return new FillQueries(repository); }
    @Bean FillFinancialApplicationStore fillFinancialApplicationStore(DSLContext dsl) {
        return new JooqFillFinancialApplicationStore(dsl);
    }
    @Bean @ConditionalOnBean(FinancialSourceAuthority.class)
    FillFinancialApplicationUseCase fillFinancialApplicationUseCase(JooqFillRepository fills,
            OrderStore orders, ExecutionRequestStore requests, TradingIntentStore intents,
            FillFinancialApplicationStore applications, PortfolioFillSettlements portfolio,
            PortfolioEntryFinalizations entryFinalizations,
            FinancialSourceAuthority authority, QspClock clock, PlatformTransactionManager manager) {
        return new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, portfolio, entryFinalizations, authority, clock, manager,
                FillApplicationStageObserver.none());
    }
}
