package com.qsp.strategy.internal.signal;

import com.qsp.common.time.QspClock;
import com.qsp.strategy.application.SignalEvaluationUseCase;
import com.qsp.strategy.domain.signal.*;
import java.util.List;
import io.micrometer.core.instrument.MeterRegistry;
import org.jooq.DSLContext;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class SignalPersistenceConfiguration {
    @Bean JooqSignalRepository jooqSignalRepository(DSLContext dsl) {
        return new JooqSignalRepository(dsl);
    }

    @Bean SignalEdgeDetector signalEdgeDetector() { return new SignalEdgeDetector(); }

    @Bean SignalComponentEvaluatorRegistry signalComponentEvaluatorRegistry() {
        return new SignalComponentEvaluatorRegistry(List.of());
    }

    @Bean SignalEngine signalEngine(SignalComponentEvaluatorRegistry evaluators) {
        return new DefaultSignalEngine(evaluators);
    }

    @Bean SignalEvaluationUseCase signalEvaluationUseCase(SignalEngine engine,
            SignalEdgeDetector detector, JooqSignalRepository repository, QspClock clock,
            MeterRegistry meters) {
        return new SignalEvaluationUseCase(engine, detector, repository, repository, clock,
                new MicrometerSignalObservation(meters));
    }
}
