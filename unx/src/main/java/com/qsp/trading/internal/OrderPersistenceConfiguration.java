package com.qsp.trading.internal;

import com.qsp.trading.application.OrderQueries;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Production exposes read-only Order queries; observation service is deliberately not wired. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class OrderPersistenceConfiguration {
    @Bean JooqOrderRepository orderRepository(DSLContext dsl) {
        return new JooqOrderRepository(dsl);
    }
    @Bean OrderQueries orderQueries(JooqOrderRepository repository) {
        return new OrderQueries(repository);
    }
}
