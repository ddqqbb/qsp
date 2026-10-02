package com.qsp.infrastructure.idempotency;

import com.qsp.common.time.QspClock;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
public class IdempotencyConfiguration {
    @Bean
    @ConditionalOnProperty(name = "spring.datasource.url")
    IdempotentCommandExecutor idempotentCommandExecutor(DataSource dataSource,
            PlatformTransactionManager manager, QspClock clock, MeterRegistry meters,
            @Value("${qsp.http-idempotency.retention:PT168H}") Duration retention) {
        return new IdempotentCommandExecutor(new JdbcTemplate(dataSource), manager, clock, retention, meters);
    }
}
