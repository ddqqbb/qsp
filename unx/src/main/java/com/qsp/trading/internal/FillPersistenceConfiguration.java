package com.qsp.trading.internal;

import com.qsp.trading.application.FillQueries;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Only read queries are exposed; no production Fill writer or application flow is wired. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class FillPersistenceConfiguration {
    @Bean JooqFillRepository fillRepository(DSLContext dsl) { return new JooqFillRepository(dsl); }
    @Bean FillQueries fillQueries(JooqFillRepository repository) { return new FillQueries(repository); }
}
