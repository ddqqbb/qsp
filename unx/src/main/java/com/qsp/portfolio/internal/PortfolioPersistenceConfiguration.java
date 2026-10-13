package com.qsp.portfolio.internal;

import com.qsp.common.time.QspClock;
import com.qsp.portfolio.application.PortfolioSnapshotUseCase;
import com.qsp.portfolio.application.PositionPnLInterpretationUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.application.PositionApplicationUseCase;
import com.qsp.portfolio.application.PortfolioFillSettlementUseCase;
import com.qsp.portfolio.application.PortfolioEntryFinalizationUseCase;
import com.qsp.portfolio.application.PositionStore;
import com.qsp.portfolio.application.CapitalClaimStore;
import com.qsp.portfolio.application.FinancialSettlementStore;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.api.PositionCapacityAuthority;
import com.qsp.portfolio.api.PortfolioFillSettlements;
import com.qsp.portfolio.api.PortfolioEntryFinalizations;
import com.qsp.portfolio.api.PositionPnLInterpretations;
import com.qsp.portfolio.api.SellTradeAuditQueries;
import com.qsp.portfolio.api.ExitFeeSourceAuthority;
import com.qsp.portfolio.api.ExitFeeRevocationProof;
import com.qsp.portfolio.api.ExitFeeSnapshotTerms;
import com.qsp.portfolio.application.ExitFeeSnapshotStore;
import com.qsp.portfolio.application.ExitFeeSnapshotUseCase;
import com.qsp.portfolio.application.PortfolioValuationSnapshotStore;
import com.qsp.portfolio.application.PortfolioValuationUseCase;
import com.qsp.portfolio.api.PortfolioValuations;
import com.qsp.portfolio.api.ActivePositionExitFacts;
import com.qsp.portfolio.api.QualifiedTrailingPeaks;
import com.qsp.portfolio.api.SymbolQuoteEvidence;
import com.qsp.portfolio.api.PortfolioRunIdentityEvidence;
import com.qsp.portfolio.api.ExitFeeEstimates;
import com.qsp.portfolio.api.PortfolioFinancialEvidence;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.MarketQueryService;
import java.util.OptionalInt;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.jooq.DSLContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.datasource.url")
class PortfolioPersistenceConfiguration {
    @Bean ActivePositionExitFacts activePositionExitFacts(DSLContext dsl,
            com.qsp.portfolio.api.PortfolioQueries portfolios,
            com.qsp.portfolio.api.PositionQueries positions, PortfolioValuations valuations) {
        return new JooqActivePositionExitFacts(dsl, portfolios, positions, valuations);
    }
    @Bean QualifiedTrailingPeaks qualifiedTrailingPeaks(DSLContext dsl,
            MarketValuationPriceQueryService market, MarketQueryService marketQueries,
            QspClock clock) {
        return new JooqQualifiedTrailingPeaks(dsl, market, marketQueries, clock);
    }
    @Bean PortfolioValuationSnapshotStore portfolioValuationSnapshotStore(DSLContext dsl) {
        return new JooqPortfolioValuationSnapshotStore(dsl);
    }

    @Bean @ConditionalOnMissingBean(SymbolQuoteEvidence.class)
    SymbolQuoteEvidence unavailableSymbolQuoteEvidence() {
        return symbol -> Optional.empty();
    }

    @Bean @ConditionalOnMissingBean(PortfolioRunIdentityEvidence.class)
    PortfolioRunIdentityEvidence unavailablePortfolioRunIdentityEvidence() {
        return (scope, runIdentity) -> Optional.empty();
    }

    @Bean PortfolioValuations portfolioValuations(com.qsp.portfolio.api.PortfolioQueries portfolios,
            com.qsp.portfolio.api.PositionQueries positions,
            PortfolioFinancialEvidence trading, MarketValuationPriceQueryService market,
            ExitFeeEstimates fees, SymbolQuoteEvidence symbols,
            PortfolioRunIdentityEvidence runs,
            SellTradeAuditQueries audit, PortfolioValuationSnapshotStore snapshots,
            QspClock clock, PlatformTransactionManager manager) {
        // No production instrument quote issuer or frozen prospective fee issuer is approved.
        return new PortfolioValuationUseCase(portfolios, positions, trading, market, fees, Set.of(),
                symbols, Set.of(), runs, Set.of(), audit, snapshots, clock, manager);
    }
    @Bean ExitFeeSnapshotStore exitFeeSnapshotStore(DSLContext dsl) {
        return new JooqExitFeeSnapshotStore(dsl);
    }

    @Bean @ConditionalOnMissingBean(ExitFeeSourceAuthority.class)
    ExitFeeSourceAuthority unavailableExitFeeSourceAuthority() {
        return new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID sourceFactId) {
                return Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID sourceFactId) {
                return Optional.empty();
            }
        };
    }

    @Bean ExitFeeSnapshotUseCase exitFeeSnapshotUseCase(ExitFeeSourceAuthority authority,
            ExitFeeSnapshotStore store, MarketValuationPriceQueryService market,
            QspClock clock, PlatformTransactionManager manager) {
        // No production run-frozen fee issuer is approved. Even an accidental provider bean
        // cannot authorize a fee until an independently reviewed allowlist is supplied.
        return new ExitFeeSnapshotUseCase(authority, Set.of(), store, market, clock, manager);
    }

    @Bean PositionPnLInterpretations positionPnLInterpretations() {
        return new PositionPnLInterpretationUseCase();
    }
    @Bean JooqPortfolioRepository portfolioRepository(DSLContext dsl) {
        return new JooqPortfolioRepository(dsl);
    }

    @Bean JooqPositionRepository positionRepository(DSLContext dsl) {
        return new JooqPositionRepository(dsl);
    }

    @Bean JooqCapitalClaimRepository capitalClaimRepository(DSLContext dsl) {
        return new JooqCapitalClaimRepository(dsl);
    }

    @Bean FinancialSettlementStore financialSettlementStore(DSLContext dsl) {
        return new JooqFinancialSettlementStore(dsl);
    }

    @Bean PortfolioFillSettlements portfolioFillSettlements(FinancialSettlementStore store) {
        return new PortfolioFillSettlementUseCase(store);
    }
    @Bean SellTradeAuditQueries sellTradeAuditQueries(DSLContext dsl,
            PlatformTransactionManager manager) {
        return new JooqSellTradeAuditQueries(dsl, manager);
    }
    @Bean PortfolioEntryFinalizations portfolioEntryFinalizations(FinancialSettlementStore store) {
        return new PortfolioEntryFinalizationUseCase(store);
    }

    @Bean @ConditionalOnMissingBean(PositionCapacityAuthority.class)
    PositionCapacityAuthority unavailablePositionCapacity() {
        return portfolioId -> OptionalInt.empty();
    }

    @Bean CapitalClaimUseCase capitalClaimUseCase(CapitalClaimStore store,
            PositionCapacityAuthority capacity) {
        return new CapitalClaimUseCase(store, capacity);
    }

    @Primary @Bean PositionApplicationUseCase positionApplicationUseCase(PositionStore store) {
        return new PositionApplicationUseCase(store);
    }

    @Bean PortfolioSnapshotUseCase portfolioSnapshotUseCase(PortfolioStore store, QspClock clock) {
        return new PortfolioSnapshotUseCase(store, clock);
    }
}
