package com.qsp.portfolio.internal;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.api.PortfolioValuationResult.Reason;
import com.qsp.portfolio.api.PortfolioValuationResult.Status;
import com.qsp.portfolio.application.PortfolioValuationUseCase;
import com.qsp.portfolio.application.ExitFeeSnapshotUseCase;
import com.qsp.portfolio.application.PositionApplicationUseCase;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.application.PositionFinancialQueryUseCase;
import com.qsp.trading.internal.JooqPositionFinancialEvidenceStore;
import com.qsp.portfolio.application.PositionPnLInterpretationUseCase;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.time.temporal.ChronoUnit;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

/** Real PostgreSQL membership, repeatable-read boundary and V021 evidence storage. */
class PortfolioValuationIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-08T12:00:00Z");
    private final UUID portfolioId = UUID.randomUUID();
    private final PortfolioScope scope = new PortfolioScope("PAPER", "paper");

    private DSLContext dsl() {
        return DSL.using(new TransactionAwareDataSourceProxy(postgresDataSource()), SQLDialect.POSTGRES);
    }

    private DataSourceTransactionManager manager() {
        return new DataSourceTransactionManager(postgresDataSource());
    }

    private void portfolio() {
        new JooqPortfolioRepository(dsl()).insert(scope,
                Portfolio.initial(portfolioId, new AccountingCurrency("USDT"),
                        new BigDecimal("1000"), T));
    }

    private void pending(int count) {
        var positions = new JooqPositionRepository(dsl());
        for (int i = 0; i < count; i++)
            positions.createPending(new PositionSeed(UUID.randomUUID(), portfolioId, "BTCUSDT",
                    UUID.randomUUID(), UUID.randomUUID(), "fixture-exit", T.plusNanos(i * 1000L)));
    }

    private PositionView open(String symbol, String cost) {
        var repo = new JooqPositionRepository(dsl());
        var pending = repo.createPending(new PositionSeed(UUID.randomUUID(), portfolioId,
                symbol, UUID.randomUUID(), UUID.randomUUID(), "fixture-exit", T));
        return new PositionApplicationUseCase(repo).applyEntry(pending.positionId(), UUID.randomUUID(),
                new PositionEntryFact(BigDecimal.ONE, new BigDecimal(cost), BigDecimal.ZERO,
                        new BigDecimal(cost), new BigDecimal(cost), T, T)).position();
    }

    private static PortfolioFinancialEvidence completeEntryFacts() {
        return (p, pos) -> new PortfolioFinancialEvidence.Readiness(
                Optional.of(new PositionPnLView(p.portfolioId(), pos.positionId(),
                        p.revision(), pos.revision(), pos.acquisitionCost(),
                        pos.remainingCostBasis(), BigDecimal.ZERO, pos.realizedPnL())),
                true, Set.of());
    }

    private static ExitFeeSnapshotTerms testFeeTerms(PositionView position, Instant now) {
        return new ExitFeeSnapshotTerms(UUID.randomUUID(), "fixture-fee", 1,
                "TEST_INDEPENDENT_FEE_ISSUER", "test-fixture", UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "PAPER", "paper", "paper-test",
                position.strategyVersionId(), position.symbol(), "SELL", "USDT", "USDT", "USDT",
                "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"),
                now.minusSeconds(3600), now.plusSeconds(3600),
                now.minusSeconds(120), now.minusSeconds(60));
    }

    private PortfolioValuationRequest request(UUID id, PortfolioValuationRequest.Kind kind) {
        return new PortfolioValuationRequest(id, portfolioId, "PAPER", "paper", "paper-test",
                "1m", T.plusSeconds(10), kind);
    }

    private PortfolioValuationUseCase service(PortfolioFinancialEvidence trading) {
        MarketValuationPriceQueryService market = q -> ValuationPriceEvidence.unavailable(q,
                ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED);
        ExitFeeEstimates fees = q -> ExitFeeEstimateResult.pending(
                ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE);
        return service(trading, market, fees, symbol -> Optional.empty(), Set.of(), false);
    }

    private PortfolioValuationUseCase service(PortfolioFinancialEvidence trading,
            MarketValuationPriceQueryService market, ExitFeeEstimates fees,
            SymbolQuoteEvidence symbols, Set<String> issuers) {
        return service(trading, market, fees, symbols, issuers, true);
    }

    private PortfolioValuationUseCase service(PortfolioFinancialEvidence trading,
            MarketValuationPriceQueryService market, ExitFeeEstimates fees,
            SymbolQuoteEvidence symbols, Set<String> issuers, boolean trustedRun) {
        return service(trading, market, fees, symbols, issuers, trustedRun, emptyAudit());
    }

    private static SellTradeAuditQueries emptyAudit() {
        return new SellTradeAuditQueries() {
            @Override public Coverage coverage(UUID id, String mode, String run, UUID after, int limit) {
                return new Coverage(0, 0, 0, List.of(), null, true);
            }
            @Override public Optional<TradeRecordView> byFill(UUID id, String mode, String run, UUID fill) {
                return Optional.empty();
            }
        };
    }

    private PortfolioValuationUseCase service(PortfolioFinancialEvidence trading,
            MarketValuationPriceQueryService market, ExitFeeEstimates fees,
            SymbolQuoteEvidence symbols, Set<String> issuers, boolean trustedRun,
            SellTradeAuditQueries audit) {
        return new PortfolioValuationUseCase(new JooqPortfolioRepository(dsl()),
                new JooqPositionRepository(dsl()), trading, market, fees,
                Set.of("TEST_INDEPENDENT_FEE_ISSUER"),
                symbols, issuers,
                (runScope, identity) -> trustedRun ? Optional.of(
                        new PortfolioRunIdentityEvidence.Proof(UUID.nameUUIDFromBytes(
                                "independent-run".getBytes()), "TEST_INDEPENDENT_RUN_ISSUER",
                                runScope, identity)) : Optional.empty(),
                trustedRun ? Set.of("TEST_INDEPENDENT_RUN_ISSUER") : Set.of(), audit,
                new JooqPortfolioValuationSnapshotStore(dsl()),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
    }

    private static PortfolioFinancialEvidence terminalFacts() {
        return (portfolio, position) -> new PortfolioFinancialEvidence.Readiness(
                Optional.empty(), true, Set.of());
    }

    private PortfolioFinancialEvidence realTradingFacts() {
        return new PositionFinancialQueryUseCase(new JooqPortfolioRepository(dsl()),
                new JooqPositionRepository(dsl()), new PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl()), manager());
    }

    @Test void all205MembersAreCapturedAndReplayIsIdempotentAcrossRestart() {
        assertEquals(22, postgresMigrationsExecuted());
        portfolio();
        pending(205);
        var id = UUID.randomUUID();
        var request = request(id, PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var first = service(realTradingFacts()).assess(request);
        assertEquals(205, first.completeMemberCount());
        assertEquals(205, first.positions().stream().map(PortfolioValuationResult.PositionValuation::positionId)
                .distinct().count());
        assertEquals(Status.UNAVAILABLE, first.portfolioAggregationReadiness().status());
        assertTrue(first.financialReadiness().reasons().contains(Reason.INCOMPLETE_EXECUTION_FACTS));
        assertNull(first.equity());
        var rates = service(realTradingFacts()).ratesBySnapshotId(id).orElseThrow();
        assertEquals(205, rates.positions().size());
        assertTrue(rates.positions().stream().allMatch(p ->
                p.kind() == PositionNetProfitRateEvidence.Kind.UNAVAILABLE
                && p.netProfitRate() == null));
        assertEquals(first, service(terminalFacts()).bySnapshotId(id).orElseThrow());
        pending(1);
        assertEquals(first, service(terminalFacts()).assess(request));
        assertEquals(rates, service(terminalFacts()).ratesBySnapshotId(id).orElseThrow());
        assertThrows(IllegalStateException.class, () -> service(terminalFacts()).assess(
                request(id, PortfolioValuationRequest.Kind.HISTORICAL_POINT_IN_TIME)));
    }

    @Test void declaredOverCapacityCannotTruncateToReadyOrExposeZeroUnrealized() {
        portfolio();
        PositionQueries db = new JooqPositionRepository(dsl());
        PositionQueries overflow = new PositionQueries() {
            @Override public Optional<PositionView> byPositionId(UUID id) { return db.byPositionId(id); }
            @Override public Optional<PositionView> byEntryTradingIntentId(UUID id) {
                return db.byEntryTradingIntentId(id);
            }
            @Override public PositionPage list(PositionQuery query) {
                throw new AssertionError("capacity must be checked before reading a partial page");
            }
            @Override public PositionPage manageable(UUID portfolio, UUID version, String symbol,
                    int limit, String cursor) { return db.manageable(portfolio, version, symbol, limit, cursor); }
            @Override public long activeCount(UUID id) { return db.activeCount(id); }
            @Override public long totalCount(UUID id) { return 10_001; }
        };
        var valuation = new PortfolioValuationUseCase(new JooqPortfolioRepository(dsl()),
                overflow, terminalFacts(), q -> ValuationPriceEvidence.unavailable(q,
                        ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED),
                q -> ExitFeeEstimateResult.pending(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                Set.of(), symbol -> Optional.empty(), Set.of(),
                (runScope, identity) -> Optional.empty(), Set.of(), emptyAudit(),
                new JooqPortfolioValuationSnapshotStore(dsl()),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
        var result = valuation.assess(request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertTrue(result.portfolioAggregationReadiness().reasons().contains(Reason.INCONSISTENT_SNAPSHOT));
        assertEquals(-1, result.completeMemberCount());
        assertNull(result.unrealizedPnL());
        assertNull(result.equity());
    }

    @Test void historicalLedgerIsUnavailableAndSnapshotRowsCannotBeMutated() {
        portfolio();
        var request = request(UUID.randomUUID(), PortfolioValuationRequest.Kind.HISTORICAL_POINT_IN_TIME);
        var value = service(terminalFacts()).assess(request);
        assertEquals(List.of(Reason.HISTORICAL_LEDGER_UNAVAILABLE),
                value.portfolioAggregationReadiness().reasons());
        assertNull(value.equity());
        assertEquals(value, service(terminalFacts()).bySnapshotId(request.snapshotId()).orElseThrow());
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "UPDATE portfolio_valuation_evidence SET content_hash = content_hash WHERE snapshot_id = ?",
                request.snapshotId()));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "DELETE FROM portfolio_valuation_evidence WHERE snapshot_id = ?", request.snapshotId()));
    }

    @Test void rollbackLeavesNoSnapshot() {
        portfolio();
        var request = request(UUID.randomUUID(), PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var outer = new TransactionTemplate(manager());
        outer.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        outer.execute(status -> {
            assertEquals(Status.UNAVAILABLE, service(terminalFacts()).assess(request).portfolioAggregationReadiness().status());
            status.setRollbackOnly();
            return null;
        });
        assertTrue(service(terminalFacts()).bySnapshotId(request.snapshotId()).isEmpty());
        assertTrue(service(terminalFacts()).ratesBySnapshotId(request.snapshotId()).isEmpty());
    }

    @Test void rateProjectionIsImmutableIdempotentAndRejectsSameIdentityConflict() {
        portfolio();
        pending(1);
        var request = request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var valuation = service(realTradingFacts());
        valuation.assess(request);
        var store = new JooqPortfolioValuationSnapshotStore(dsl());
        var original = store.ratesById(request.snapshotId()).orElseThrow();
        assertEquals(original, store.saveRates(original));
        var p = original.positions().getFirst();
        var changed = new PositionNetProfitRateEvidence(original.snapshotId(),
                original.portfolioId(), original.valuationAsOf(), original.portfolioRevision(),
                List.of(new PositionNetProfitRateEvidence.PositionRate(p.positionId(),
                        p.positionRevision(), p.strategyVersionId(),
                        PositionNetProfitRateEvidence.Kind.UNAVAILABLE,
                        List.of(Reason.INVALID_COST_BASIS), p.originalAcquisitionCost(),
                        null, null, null, p.appliedFinancialPnL(), null, null, null, null)));
        assertThrows(IllegalStateException.class, () -> store.saveRates(changed));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "UPDATE position_net_profit_rate_evidence SET content_hash = content_hash "
                        + "WHERE snapshot_id = ?", request.snapshotId()));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "DELETE FROM position_net_profit_rate_evidence WHERE snapshot_id = ?",
                request.snapshotId()));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "UPDATE position_net_profit_rate_amount SET net_profit_rate = net_profit_rate "
                        + "WHERE snapshot_id = ?", request.snapshotId()));
        assertThrows(org.jooq.exception.DataAccessException.class, () -> dsl().execute(
                "DELETE FROM position_net_profit_rate_amount WHERE snapshot_id = ?",
                request.snapshotId()));
        assertEquals(original, new JooqPortfolioValuationSnapshotStore(dsl())
                .ratesById(request.snapshotId()).orElseThrow());
    }

    @Test void provenEmptySetCanHaveExactZeroButUnprovedRunCannot() {
        portfolio();
        var plain = service(terminalFacts()).assess(request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(Status.UNAVAILABLE, plain.portfolioAggregationReadiness().status());
        assertTrue(plain.portfolioAggregationReadiness().reasons().contains(Reason.PENDING_AUTHORITY));
        assertNull(plain.unrealizedPnL());
        var proven = service(terminalFacts(), q -> ValuationPriceEvidence.unavailable(q,
                ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED),
                q -> ExitFeeEstimateResult.pending(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                s -> Optional.empty(), Set.of()).assess(request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(Status.READY, proven.portfolioAggregationReadiness().status());
        assertEquals(BigDecimal.ZERO, proven.unrealizedPnL());
        assertEquals(new BigDecimal("1000"), proven.equity());
        assertNotNull(proven.runProof());
    }

    @Test void legacyTradeAuditDoesNotInvalidateIndependentlyProvenCumulativeRealized() {
        portfolio();
        var open = open("BTCUSDT", "80");
        var commands = new PositionApplicationUseCase(new JooqPositionRepository(dsl()));
        commands.beginExit(open.positionId(), T.plusSeconds(1));
        commands.applyExit(open.positionId(), UUID.randomUUID(), new PositionExitFact(
                BigDecimal.ONE, new BigDecimal("80"), new BigDecimal("10"),
                T.plusSeconds(2), T.plusSeconds(2)));
        dsl().execute("UPDATE portfolio SET available_capital = 1010, "
                + "position_capital = 0, realized_pnl = 10, revision = 1 WHERE id = ?", portfolioId);
        PortfolioFinancialEvidence cumulative = (p, pos) -> new PortfolioFinancialEvidence.Readiness(
                Optional.of(new PositionPnLView(p.portfolioId(), pos.positionId(),
                        p.revision(), pos.revision(), pos.acquisitionCost(),
                        pos.remainingCostBasis(), pos.acquisitionCost().subtract(pos.remainingCostBasis()),
                        pos.realizedPnL())), true, Set.of());
        SellTradeAuditQueries legacy = unprovenLegacyAudit();
        var valuations = service(cumulative, q -> ValuationPriceEvidence.unavailable(q,
                ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED),
                q -> ExitFeeEstimateResult.pending(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                symbol -> Optional.empty(), Set.of(), true, legacy);
        var request = request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var value = valuations.assess(request);
        assertEquals(List.of(Reason.UNPROVEN_LEGACY), value.tradeAuditReasons());
        assertEquals(Status.READY, value.portfolioAggregationReadiness().status(), value.toString());
        assertEquals(new BigDecimal("10"), value.realizedPnL());
        assertEquals(new BigDecimal("1010"), value.equity());
        var rate = valuations.ratesBySnapshotId(request.snapshotId()).orElseThrow()
                .positions().getFirst();
        assertEquals(PositionNetProfitRateEvidence.Kind.FULL_ACTUAL_CLOSED, rate.kind());
        assertEquals(0, new BigDecimal("0.125").compareTo(rate.netProfitRate()));
        assertEquals(com.qsp.portfolio.domain.ReturnMathPolicy.ID, rate.returnPolicyId());
        assertEquals(rate, new JooqPortfolioValuationSnapshotStore(dsl())
                .ratesById(request.snapshotId()).orElseThrow().positions().getFirst());
    }

    private static SellTradeAuditQueries unprovenLegacyAudit() {
        return new SellTradeAuditQueries() {
            @Override public Coverage coverage(UUID id, String mode, String run, UUID after, int limit) {
                return new Coverage(1, 0, 1, List.of(new Entry(UUID.randomUUID(),
                        "UNPROVEN_LEGACY", "original allocation unavailable")), null, false);
            }
            @Override public Optional<TradeRecordView> byFill(UUID id, String mode, String run, UUID fill) {
                return Optional.empty();
            }
        };
    }

    @Test void unrelatedLegacySellAuditDoesNotVetoQualifiedOpenPositionRate() {
        portfolio();
        var closed = open("ETHUSDT", "80");
        var commands = new PositionApplicationUseCase(new JooqPositionRepository(dsl()));
        commands.beginExit(closed.positionId(), T.plusSeconds(1));
        commands.applyExit(closed.positionId(), UUID.randomUUID(), new PositionExitFact(
                BigDecimal.ONE, new BigDecimal("80"), new BigDecimal("10"),
                T.plusSeconds(2), T.plusSeconds(2)));
        var active = open("BTCUSDT", "80.125");
        dsl().execute("UPDATE portfolio SET available_capital = 929.875, "
                + "position_capital = 80.125, realized_pnl = 10, revision = 1 WHERE id = ?",
                portfolioId);

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Instant asOf = now.plusSeconds(10);
        var marketId = UUID.randomUUID();
        MarketValuationPriceQueryService market = q -> ValuationPriceEvidence.qualified(q,
                new ValuationPriceEvidence.PriceFact(marketId, q.symbol(), q.interval(), "BINANCE",
                        asOf.minusSeconds(60), asOf.minusSeconds(1), new BigDecimal("80.125"),
                        asOf.minusSeconds(2), asOf.minusSeconds(2), q.valuationAsOf()));
        var terms = testFeeTerms(active, now);
        ExitFeeSourceAuthority source = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return terms.sourceFactId().equals(id) ? Optional.of(terms) : Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var feeService = new ExitFeeSnapshotUseCase(source,
                Set.of("TEST_INDEPENDENT_FEE_ISSUER"), new JooqExitFeeSnapshotStore(dsl()),
                market, () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                feeService.freeze(terms.sourceFactId()).status());
        PortfolioFinancialEvidence cumulative = (p, pos) -> new PortfolioFinancialEvidence.Readiness(
                Optional.of(new PositionPnLView(p.portfolioId(), pos.positionId(),
                        p.revision(), pos.revision(), pos.acquisitionCost(),
                        pos.remainingCostBasis(), pos.acquisitionCost().subtract(
                                pos.remainingCostBasis()), pos.realizedPnL())), true, Set.of());
        SymbolQuoteEvidence symbols = symbol -> Optional.of(new SymbolQuoteEvidence.Proof(
                UUID.nameUUIDFromBytes(symbol.getBytes()),
                "TEST_INDEPENDENT_INSTRUMENT_ISSUER", symbol, "USDT"));
        var valuations = service(cumulative, market, feeService, symbols,
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER"), true, unprovenLegacyAudit());
        var request = new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                "paper", "paper-test", "1m", asOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var value = valuations.assess(request);
        assertEquals(List.of(Reason.UNPROVEN_LEGACY), value.tradeAuditReasons());
        assertEquals(Status.READY, value.portfolioAggregationReadiness().status(), value.toString());
        assertEquals(new BigDecimal("10"), value.realizedPnL());
        assertEquals(new BigDecimal("1009.89984375"), value.equity());
        var evidence = valuations.ratesBySnapshotId(request.snapshotId()).orElseThrow();
        var estimated = evidence.positions().stream().filter(p -> p.positionId().equals(
                active.positionId())).findFirst().orElseThrow();
        assertEquals(PositionNetProfitRateEvidence.Kind.CURRENT_ESTIMATED_FULL_POSITION,
                estimated.kind(), estimated.toString());
        assertEquals(0, new BigDecimal("-0.10015625").compareTo(estimated.netProfit()));
        assertEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy.rate(
                estimated.netProfit(), new BigDecimal("80.125")).compareTo(
                        estimated.netProfitRate()));
        assertEquals(com.qsp.portfolio.domain.ReturnMathPolicy.ID, estimated.returnPolicyId());
        assertNotNull(estimated.marketFact());
        assertNotNull(estimated.feeFact());
        var actual = evidence.positions().stream().filter(p -> p.positionId().equals(
                closed.positionId())).findFirst().orElseThrow();
        assertEquals(PositionNetProfitRateEvidence.Kind.FULL_ACTUAL_CLOSED, actual.kind());
        assertEquals(0, new BigDecimal("0.125").compareTo(actual.netProfitRate()));
        assertEquals(evidence, new JooqPortfolioValuationSnapshotStore(dsl())
                .ratesById(request.snapshotId()).orElseThrow());
        assertEquals(List.of(Reason.UNPROVEN_LEGACY), new JooqPortfolioValuationSnapshotStore(dsl())
                .byId(request.snapshotId()).orElseThrow().tradeAuditReasons());
    }

    @Test void positionAndPortfolioCapitalDivergenceCannotAssertEquity() {
        portfolio();
        open("BTCUSDT", "80.125");
        var value = service(completeEntryFacts(), q -> ValuationPriceEvidence.unavailable(q,
                ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED),
                q -> ExitFeeEstimateResult.pending(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                symbol -> Optional.empty(), Set.of()).assess(request(UUID.randomUUID(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertTrue(value.financialReadiness().reasons().contains(Reason.INCONSISTENT_SNAPSHOT));
        assertNull(value.realizedPnL());
        assertNull(value.costBasisCapital());
        assertNull(value.capitalUtilization());
        assertNull(value.equity());
    }

    @Test void independentlyAttestedTestFeeProducesExactUnrealizedAndEquity() {
        portfolio();
        var repository = new JooqPositionRepository(dsl());
        var member = repository.createPending(new PositionSeed(UUID.randomUUID(), portfolioId,
                "BTCUSDT", UUID.randomUUID(), UUID.randomUUID(), "fixture-exit", T));
        var open = new PositionApplicationUseCase(repository).applyEntry(member.positionId(),
                UUID.randomUUID(), new PositionEntryFact(BigDecimal.ONE,
                        new BigDecimal("80.025"), new BigDecimal("0.100"),
                        new BigDecimal("80.125"), new BigDecimal("80.025"), T, T)).position();
        dsl().execute("UPDATE portfolio SET available_capital = 919.875, "
                + "position_capital = 80.125, revision = 1 WHERE id = ?", portfolioId);

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Instant asOf = now.plusSeconds(10);
        var marketId = UUID.randomUUID();
        // Independently prequalified Market fixture; B03 PostgreSQL history proof has its own suite.
        MarketValuationPriceQueryService market = q -> ValuationPriceEvidence.qualified(q,
                new ValuationPriceEvidence.PriceFact(marketId, q.symbol(), q.interval(), "BINANCE",
                        asOf.minusSeconds(60), asOf.minusSeconds(1), new BigDecimal("80.125"),
                        asOf.minusSeconds(2), asOf.minusSeconds(2), q.valuationAsOf()));
        var terms = new ExitFeeSnapshotTerms(UUID.randomUUID(), "fixture-fee", 1,
                "TEST_INDEPENDENT_FEE_ISSUER", "test-fixture", UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "PAPER", "paper", "paper-test",
                open.strategyVersionId(), "BTCUSDT", "SELL", "USDT", "USDT", "USDT",
                "QUOTE_PROPORTIONAL", new BigDecimal("0.00125"),
                now.minusSeconds(3600), now.plusSeconds(3600),
                now.minusSeconds(120), now.minusSeconds(60));
        ExitFeeSourceAuthority attestation = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return terms.sourceFactId().equals(id) ? Optional.of(terms) : Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var feeService = new ExitFeeSnapshotUseCase(attestation,
                Set.of("TEST_INDEPENDENT_FEE_ISSUER"), new JooqExitFeeSnapshotStore(dsl()),
                market, () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                feeService.freeze(terms.sourceFactId()).status());
        PortfolioFinancialEvidence trading = (p, pos) -> new PortfolioFinancialEvidence.Readiness(
                Optional.of(new PositionPnLView(p.portfolioId(), pos.positionId(),
                        p.revision(), pos.revision(), pos.acquisitionCost(),
                        pos.remainingCostBasis(), BigDecimal.ZERO, BigDecimal.ZERO)),
                true, Set.of());
        SymbolQuoteEvidence symbols = symbol -> Optional.of(new SymbolQuoteEvidence.Proof(
                UUID.nameUUIDFromBytes("test-quote-proof".getBytes()),
                "TEST_INDEPENDENT_INSTRUMENT_ISSUER", symbol, "USDT"));
        var valuations = service(trading, market, feeService, symbols,
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER"));
        var request = new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                "paper", "paper-test", "1m", asOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var value = valuations.assess(request);
        assertEquals(Status.READY, value.portfolioAggregationReadiness().status(), value.toString());
        assertEquals(new BigDecimal("0.10015625"), value.positions().getFirst().estimatedExitFeeQuote());
        assertEquals(new BigDecimal("-0.10015625"), value.unrealizedPnL());
        assertEquals(new BigDecimal("999.89984375"), value.equity());
        assertEquals(BigDecimal.ZERO, value.realizedPnL());
        assertEquals(value, valuations.bySnapshotId(request.snapshotId()).orElseThrow());
        var fullRate = valuations.ratesBySnapshotId(request.snapshotId()).orElseThrow()
                .positions().getFirst();
        assertEquals(PositionNetProfitRateEvidence.Kind.CURRENT_ESTIMATED_FULL_POSITION,
                fullRate.kind());
        assertEquals(0, new BigDecimal("-0.10015625").compareTo(fullRate.netProfit()));
        assertEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy.rate(
                fullRate.netProfit(), new BigDecimal("80.125"))
                .compareTo(fullRate.netProfitRate()));
        var inventedProfit = fullRate.netProfit().add(BigDecimal.ONE);
        var forged = new PositionNetProfitRateEvidence(request.snapshotId(), portfolioId, asOf,
                value.portfolioRevision(), List.of(new PositionNetProfitRateEvidence.PositionRate(
                        fullRate.positionId(), fullRate.positionRevision(),
                        fullRate.strategyVersionId(), fullRate.kind(), List.of(),
                        fullRate.originalAcquisitionCost(), inventedProfit,
                        com.qsp.portfolio.domain.ReturnMathPolicy.rate(inventedProfit,
                                fullRate.originalAcquisitionCost()), fullRate.returnPolicyId(),
                        fullRate.appliedFinancialPnL(), fullRate.marketFact(), fullRate.feeFact(),
                        fullRate.quoteProof(), fullRate.runProof())));
        assertThrows(IllegalStateException.class,
                () -> new JooqPortfolioValuationSnapshotStore(dsl()).saveRates(forged));

        var originalFee = value.positions().getFirst().feeFact();
        for (String field : List.of("kline", "issuer", "policy", "version", "hash",
                "symbol", "scope", "gross")) {
            var changed = alteredFee(originalFee, field);
            var rejected = service(trading, market, q -> ExitFeeEstimateResult.estimated(changed),
                    symbols, Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER")).assess(
                            new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                                    "paper", "paper-test", "1m", asOf,
                                    PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
            assertEquals(ExitFeeEstimateResult.Reason.SOURCE_PROOF_MISMATCH,
                    rejected.positions().getFirst().feeCause(), field);
            assertNull(rejected.unrealizedPnL(), field);
        }

        var unprovedCurrency = service(trading, market, feeService,
                symbol -> Optional.of(new SymbolQuoteEvidence.Proof(UUID.randomUUID(),
                        "TEST_INDEPENDENT_INSTRUMENT_ISSUER", symbol, "BTC")),
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER")).assess(
                        new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                                "paper", "paper-test", "1m", asOf,
                                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertTrue(unprovedCurrency.marketValuationReadiness().reasons()
                .contains(Reason.CURRENCY_PROOF_UNAVAILABLE));
        assertNull(unprovedCurrency.equity());
    }

    @Test void twoProvenPositionsAggregateOnceWithOppositeProfitSigns() {
        portfolio();
        var a = open("BTCUSDT", "40");
        var b = open("ETHUSDT", "60");
        dsl().execute("UPDATE portfolio SET available_capital = 900, "
                + "position_capital = 100, revision = 1 WHERE id = ?", portfolioId);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Instant asOf = now.plusSeconds(10);
        MarketValuationPriceQueryService market = q -> ValuationPriceEvidence.qualified(q,
                new ValuationPriceEvidence.PriceFact(UUID.nameUUIDFromBytes(q.symbol().getBytes()),
                        q.symbol(), q.interval(), "BINANCE", asOf.minusSeconds(60),
                        asOf.minusSeconds(1), new BigDecimal("50"), asOf.minusSeconds(2),
                        asOf.minusSeconds(2), q.valuationAsOf()));
        var first = testFeeTerms(a, now);
        var second = testFeeTerms(b, now);
        var attested = java.util.Map.of(first.sourceFactId(), first, second.sourceFactId(), second);
        ExitFeeSourceAuthority authority = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return Optional.ofNullable(attested.get(id));
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var fees = new ExitFeeSnapshotUseCase(authority, Set.of("TEST_INDEPENDENT_FEE_ISSUER"),
                new JooqExitFeeSnapshotStore(dsl()), market,
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                fees.freeze(first.sourceFactId()).status());
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                fees.freeze(second.sourceFactId()).status());
        SymbolQuoteEvidence symbols = symbol -> Optional.of(new SymbolQuoteEvidence.Proof(
                UUID.nameUUIDFromBytes(symbol.getBytes()), "TEST_INDEPENDENT_INSTRUMENT_ISSUER",
                symbol, "USDT"));
        var result = service(completeEntryFacts(), market, fees, symbols,
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER")).assess(
                        new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                                "paper", "paper-test", "1m", asOf,
                                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(Status.READY, result.portfolioAggregationReadiness().status(), result.toString());
        assertEquals(2, result.completeMemberCount());
        assertEquals(new BigDecimal("0.06250"), result.positions().getFirst().estimatedExitFeeQuote());
        assertEquals(new BigDecimal("-0.12500"), result.unrealizedPnL());
        assertEquals(new BigDecimal("999.87500"), result.equity());
        assertEquals(new BigDecimal("0.1"), result.capitalUtilization());
        assertEquals(result, service(terminalFacts()).bySnapshotId(result.request().snapshotId()).orElseThrow());
    }

    private static ExitFeeEstimateResult.FeeFact alteredFee(ExitFeeEstimateResult.FeeFact value,
            String field) {
        var p = value.marketPriceFact();
        var price = "kline".equals(field) ? new ValuationPriceEvidence.PriceFact(UUID.randomUUID(),
                p.symbol(), p.interval(), p.source(), p.openTime(), p.closeTime(), p.closePrice(),
                p.firstAcceptedClosedAt(), p.committedAt(), p.valuationAsOf()) : p;
        return new ExitFeeEstimateResult.FeeFact(value.snapshotId(),
                "policy".equals(field) ? "" : value.policyId(),
                "version".equals(field) ? 0 : value.version(),
                "hash".equals(field) ? "unproved" : value.contentHash(),
                "issuer".equals(field) ? "UNAPPROVED_ISSUER" : value.issuerId(),
                value.sourceOwner(), value.sourceFactId(), value.issuanceProofId(),
                value.captureId(), value.executionMode(),
                "scope".equals(field) ? "run:foreign" : value.runScope(), value.runIdentity(),
                value.strategyVersionId(), "symbol".equals(field) ? "ETHUSDT" : value.symbol(),
                value.side(), value.quoteCurrency(), value.accountingCurrency(),
                value.feeAsset(), value.feeModel(), value.quoteFeeRate(),
                "gross".equals(field) ? value.estimatedGrossExitQuote().add(BigDecimal.ONE)
                        : value.estimatedGrossExitQuote(),
                value.estimatedExitFeeQuote(), value.effectiveFrom(), value.effectiveTo(),
                value.issuedAt(), value.sourceCapturedAt(), value.frozenAt(), value.committedAt(),
                value.valuationAsOf(), price);
    }

    @Test void twoDifferentUnavailableCausesCoexistWithoutInventingAggregateAmounts() {
        portfolio();
        open("BTCUSDT", "40");
        open("ETHUSDT", "60");
        dsl().execute("UPDATE portfolio SET available_capital = 900, "
                + "position_capital = 100, revision = 1 WHERE id = ?", portfolioId);
        Instant asOf = Instant.now().truncatedTo(ChronoUnit.MICROS).plusSeconds(10);
        MarketValuationPriceQueryService market = q -> "BTCUSDT".equals(q.symbol())
                ? ValuationPriceEvidence.qualified(q, new ValuationPriceEvidence.PriceFact(
                        UUID.randomUUID(), q.symbol(), q.interval(), "BINANCE",
                        asOf.minusSeconds(60), asOf.minusSeconds(1), new BigDecimal("50"),
                        asOf.minusSeconds(2), asOf.minusSeconds(2), q.valuationAsOf()))
                : ValuationPriceEvidence.unavailable(q,
                        ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED);
        ExitFeeSourceAuthority absent = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        ExitFeeEstimates fees = new ExitFeeSnapshotUseCase(absent, Set.of(),
                new JooqExitFeeSnapshotStore(dsl()), market,
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager());
        SymbolQuoteEvidence symbols = symbol -> Optional.of(new SymbolQuoteEvidence.Proof(
                UUID.nameUUIDFromBytes(symbol.getBytes()), "TEST_INDEPENDENT_INSTRUMENT_ISSUER",
                symbol, "USDT"));
        var service = service(completeEntryFacts(), market, fees, symbols,
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER"));
        var value = service.assess(new PortfolioValuationRequest(UUID.randomUUID(), portfolioId,
                "PAPER", "paper", "paper-test", "1m", asOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertTrue(value.marketValuationReadiness().reasons().containsAll(Set.of(
                Reason.PENDING_EXIT_FEE_ESTIMATE, Reason.PENDING_MARKET_VALUATION)));
        assertTrue(value.positions().stream().anyMatch(p ->
                p.feeCause() == ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE));
        assertTrue(value.positions().stream().anyMatch(p ->
                p.marketCause() == ValuationPriceEvidence.Reason.HISTORY_WINDOW_LIMIT_EXCEEDED));
        assertEquals(BigDecimal.ZERO, value.realizedPnL());
        assertNull(value.unrealizedPnL());
        assertNull(value.totalPnL());
        assertNull(value.equity());
        var rates = service.ratesBySnapshotId(value.request().snapshotId()).orElseThrow();
        assertEquals(2, rates.positions().size());
        assertTrue(rates.positions().stream().allMatch(p ->
                p.kind() == PositionNetProfitRateEvidence.Kind.UNAVAILABLE
                && p.netProfitRate() == null));
    }

    @Test void openDeepHoldAndPendingExitAllRetainRemainingAssetUnderMissingFee() {
        portfolio();
        var open = open("BTCUSDT", "40");
        var deep = open("ETHUSDT", "60");
        var exiting = open("SOLUSDT", "20");
        var commands = new PositionApplicationUseCase(new JooqPositionRepository(dsl()));
        commands.enterDeepHold(deep.positionId(), T.plusSeconds(1));
        commands.beginExit(exiting.positionId(), T.plusSeconds(1));
        dsl().execute("UPDATE portfolio SET available_capital = 880, "
                + "position_capital = 120, revision = 1 WHERE id = ?", portfolioId);
        Instant asOf = Instant.now().truncatedTo(ChronoUnit.MICROS).plusSeconds(10);
        MarketValuationPriceQueryService market = q -> ValuationPriceEvidence.qualified(q,
                new ValuationPriceEvidence.PriceFact(UUID.nameUUIDFromBytes(q.symbol().getBytes()),
                        q.symbol(), q.interval(), "BINANCE", asOf.minusSeconds(60),
                        asOf.minusSeconds(1), new BigDecimal("50"), asOf.minusSeconds(2),
                        asOf.minusSeconds(2), q.valuationAsOf()));
        var value = service(completeEntryFacts(), market,
                q -> ExitFeeEstimateResult.pending(ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                symbol -> Optional.of(new SymbolQuoteEvidence.Proof(
                        UUID.nameUUIDFromBytes(symbol.getBytes()),
                        "TEST_INDEPENDENT_INSTRUMENT_ISSUER", symbol, "USDT")),
                Set.of("TEST_INDEPENDENT_INSTRUMENT_ISSUER"))
                .assess(new PortfolioValuationRequest(UUID.randomUUID(), portfolioId, "PAPER",
                        "paper", "paper-test", "1m", asOf,
                        PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(3, value.completeMemberCount());
        assertEquals(Set.of("OPEN", "DEEP_HOLD", "PENDING_EXIT"),
                value.positions().stream().map(PortfolioValuationResult.PositionValuation::state)
                        .collect(java.util.stream.Collectors.toSet()));
        assertTrue(value.positions().stream().allMatch(p -> p.remainingQuantity().compareTo(BigDecimal.ONE) == 0
                && p.estimatedGrossSellValue() != null && p.unrealizedPnL() == null));
        assertTrue(value.marketValuationReadiness().reasons().contains(Reason.PENDING_EXIT_FEE_ESTIMATE));
        assertNull(value.equity());
    }

    @Test void concurrentInsertionDoesNotChangeCapturedMembership() throws Exception {
        portfolio();
        pending(1);
        UUID original = new JooqPositionRepository(dsl()).list(new PositionQuery(
                portfolioId, null, null, null, 200, null)).items().getFirst().positionId();
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        PortfolioFinancialEvidence facts = (portfolio, position) -> {
            started.countDown();
            try { assertTrue(release.await(10, TimeUnit.SECONDS)); }
            catch (InterruptedException e) { throw new IllegalStateException(e); }
            return new PortfolioFinancialEvidence.Readiness(Optional.empty(), true, Set.of());
        };
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            var result = threads.submit(() -> service(facts).assess(request(UUID.randomUUID(),
                    PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY)));
            assertTrue(started.await(10, TimeUnit.SECONDS));
            pending(1);
            new PositionApplicationUseCase(new JooqPositionRepository(dsl()))
                    .failEntry(original, T.plusSeconds(1));
            dsl().execute("UPDATE portfolio SET revision = revision + 1 WHERE id = ?", portfolioId);
            release.countDown();
            var captured = result.get(10, TimeUnit.SECONDS);
            assertEquals(1, captured.completeMemberCount());
            assertEquals(0, captured.portfolioRevision());
            assertEquals("PENDING_ENTRY", captured.positions().getFirst().state());
            assertEquals(2, new JooqPositionRepository(dsl()).totalCount(portfolioId));
            assertEquals("FAILED", new JooqPositionRepository(dsl())
                    .byPositionId(original).orElseThrow().state());
            assertEquals(1, new JooqPortfolioRepository(dsl()).byId(portfolioId).orElseThrow().revision());
        }
    }

    @Test void concurrentSameSnapshotIdentityLeavesOneImmutableCompleteRow() throws Exception {
        portfolio();
        pending(1);
        var inside = new CountDownLatch(2);
        var release = new CountDownLatch(1);
        PortfolioFinancialEvidence facts = (p, pos) -> {
            inside.countDown();
            try { assertTrue(release.await(10, TimeUnit.SECONDS)); }
            catch (InterruptedException e) { throw new IllegalStateException(e); }
            return new PortfolioFinancialEvidence.Readiness(Optional.empty(), true, Set.of());
        };
        var id = UUID.randomUUID();
        var request = request(id, PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        try (var threads = Executors.newVirtualThreadPerTaskExecutor()) {
            var a = threads.submit(() -> service(facts).assess(request));
            var b = threads.submit(() -> service(facts).assess(request));
            assertTrue(inside.await(10, TimeUnit.SECONDS));
            release.countDown();
            int success = 0;
            for (var future : List.of(a, b)) {
                try {
                    assertEquals(id, future.get(10, TimeUnit.SECONDS).request().snapshotId());
                    success++;
                } catch (java.util.concurrent.ExecutionException conflict) {
                    assertTrue(conflict.getCause() instanceof RuntimeException);
                }
            }
            assertTrue(success >= 1);
        }
        assertEquals(1, dsl().fetchOne("SELECT count(*) FROM portfolio_valuation_evidence "
                + "WHERE snapshot_id = ?", id).get(0, Integer.class));
        assertEquals(1, service(terminalFacts()).bySnapshotId(id).orElseThrow().completeMemberCount());
    }
}
