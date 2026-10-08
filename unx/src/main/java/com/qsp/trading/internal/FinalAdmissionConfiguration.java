package com.qsp.trading.internal;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.api.CapitalClaims;
import com.qsp.portfolio.api.CapitalReservationQueries;
import com.qsp.portfolio.api.PositionCommands;
import com.qsp.strategy.api.StrategyExitDefinitions;
import com.qsp.trading.application.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class FinalAdmissionConfiguration {
    @Bean @ConditionalOnMissingBean(AdmissionObservationAuthority.class)
    AdmissionObservationAuthority unavailableAdmissionObservationAuthority() {
        return (intent, interval, marketAge, rulesAge) -> false;
    }
    @Bean FinalAdmissionUseCase finalAdmissionUseCase(TradingIntentStore intents,
            ExecutionRequestStore requests, TradeEligibilityService eligibility,
            CapitalClaims claims, CapitalReservationQueries reservations, PositionCommands positions,
            StrategyExitDefinitions definitions, ExecutionRequestPreparation preparation,
            QspClock clock, PlatformTransactionManager manager,
            AdmissionObservationAuthority observations, PostgresAdmissionFailureClassifier failures) {
        return new FinalAdmissionUseCase(intents, requests, eligibility, claims, reservations,
                positions, definitions, preparation, clock, manager, stage -> { }, observations, failures);
    }

    @Bean PostgresAdmissionFailureClassifier postgresAdmissionFailureClassifier() {
        return new PostgresAdmissionFailureClassifier();
    }
}
