package com.qsp.trading.internal;

import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionCapacityAuthority;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.trading.application.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Missing production authorities deliberately deny eligibility. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class TradeEligibilityConfiguration {
    @Bean @ConditionalOnMissingBean(ExecutionPermissionProvider.class)
    ExecutionPermissionProvider unavailableExecutionPermission() { return (intent, at) -> null; }

    @Bean @ConditionalOnMissingBean(AccountReadinessProvider.class)
    AccountReadinessProvider unavailableAccountReadiness() { return (intent, at) -> null; }

    @Bean @ConditionalOnMissingBean(SymbolTradingRulesProvider.class)
    SymbolTradingRulesProvider unavailableSymbolRules() { return (symbol, mode, at) -> java.util.Optional.empty(); }

    @Bean @ConditionalOnMissingBean(CloseSafetyPolicy.class)
    CloseSafetyPolicy conservativeCloseSafety() { return new CloseSafetyPolicy() {
        @Override public boolean permitsDegradedMarket(com.qsp.trading.domain.TradingIntent intent,
                com.qsp.market.api.MarketStatusView observedMarket, java.time.Instant at) { return false; }
        @Override public boolean permitsReconciliationExit(com.qsp.trading.domain.TradingIntent intent,
                java.time.Instant at) { return false; }
    }; }

    @Bean TradeEligibilityService tradeEligibilityService(TradingIntentStore intents,
            MarketStatusQueryService markets, PortfolioQueries portfolios, PositionQueries positions,
            PositionCapacityAuthority capacity, ExecutionPermissionProvider permissions,
            AccountReadinessProvider accounts, SymbolTradingRulesProvider rules, CloseSafetyPolicy closePolicy) {
        return new TradeEligibilityService(intents, markets, portfolios, positions, capacity,
                permissions, accounts, rules, closePolicy);
    }
}
