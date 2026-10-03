package com.qsp.market.internal.binance.config;

import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketLiveRuntimeState;
import com.qsp.market.application.MarketReconciler;
import com.qsp.market.application.MarketRecoveryCoordinator;
import com.qsp.market.application.MarketRuntimeSupervisor;
import com.qsp.market.application.MarketStreamGateway;
import com.qsp.market.application.MarketSubscription;
import com.qsp.market.application.ProcessMarketKlineUseCase;
import com.qsp.market.internal.binance.mapper.BinanceIntervalTranslator;
import com.qsp.market.internal.binance.mapper.BinanceSymbolTranslator;
import com.qsp.market.internal.recovery.MarketRecoveryProperties;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "qsp.market.binance", name = "enabled", havingValue = "true")
class BinanceMarketRuntimeConfiguration {
    @Bean(destroyMethod = "close")
    MarketRuntimeSupervisor marketRuntimeSupervisor(MarketStreamGateway stream,
            MarketRecoveryCoordinator recovery, MarketReconciler reconciler,
            MarketKlineRepository repository, ProcessMarketKlineUseCase processor,
            MarketLiveRuntimeState state, MeterRegistry meters, BinanceMarketProperties properties,
            MarketRecoveryProperties recoveryProperties) {
        var symbols = new BinanceSymbolTranslator();
        var intervals = new BinanceIntervalTranslator();
        List<MarketSubscription> subscriptions = new ArrayList<>();
        for (String symbol : properties.getSymbols()) {
            for (String interval : properties.getIntervals()) {
                MarketSubscription subscription = new MarketSubscription(symbols.fromBinance(symbol),
                        intervals.fromBinance(interval));
                var span = subscription.interval().duration().multipliedBy(recoveryProperties.getReconciliationBars());
                if (recoveryProperties.getReconciliationBars() > properties.getRestPageLimit()
                        || span.compareTo(properties.getMaxHistoryLookback()) > 0
                        || span.compareTo(recoveryProperties.getMaxLookbackDuration()) > 0) {
                    throw new IllegalArgumentException("Reconciliation window exceeds configured history bounds");
                }
                subscriptions.add(subscription);
            }
        }
        return new MarketRuntimeSupervisor(stream, recovery, reconciler, repository,
                processor, state, meters, subscriptions);
    }

    @Bean
    MarketRuntimeStartup marketRuntimeStartup(MarketRuntimeSupervisor supervisor) {
        return new MarketRuntimeStartup(supervisor);
    }

    static final class MarketRuntimeStartup {
        private final MarketRuntimeSupervisor supervisor;
        MarketRuntimeStartup(MarketRuntimeSupervisor supervisor) { this.supervisor = supervisor; }
        @EventListener(ApplicationReadyEvent.class)
        void start() { supervisor.start(); }
    }
}
