package com.qsp.trading.internal;

import static com.qsp.infrastructure.jooq.generated.tables.FeeValuationEvidence.FEE_VALUATION_EVIDENCE;
import static com.qsp.infrastructure.jooq.generated.tables.FillFinancialApplication.FILL_FINANCIAL_APPLICATION;
import static com.qsp.infrastructure.jooq.generated.tables.OrderAppliedFillTotals.ORDER_APPLIED_FILL_TOTALS;
import static com.qsp.infrastructure.jooq.generated.tables.PositionGrossBuyTotals.POSITION_GROSS_BUY_TOTALS;
import static com.qsp.infrastructure.jooq.generated.tables.SellAllocationEvidence.SELL_ALLOCATION_EVIDENCE;
import static com.qsp.infrastructure.jooq.generated.tables.TradeRecord.TRADE_RECORD;
import static org.junit.jupiter.api.Assertions.*;

import com.qsp.QspApplication;
import com.qsp.strategy.internal.orchestration.PersistedStrategyPortfolioContextProvider;
import com.qsp.strategy.application.*;
import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.decision.*;
import com.qsp.strategy.domain.indicator.*;
import com.qsp.strategy.domain.runtime.*;
import com.qsp.strategy.domain.signal.*;
import com.qsp.strategy.domain.version.*;
import com.qsp.strategy.internal.evaluation.JooqStrategyEvaluationRepository;
import com.qsp.strategy.internal.signal.JooqSignalRepository;
import com.qsp.strategy.internal.version.JooqStrategyVersionRepository;
import com.qsp.strategy.support.StrategyFixture;
import com.qsp.portfolio.internal.JooqActivePositionExitFacts;
import com.qsp.portfolio.internal.JooqQualifiedTrailingPeaks;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.application.CapitalClaimUseCase;
import com.qsp.portfolio.application.ExitFeeSnapshotUseCase;
import com.qsp.portfolio.application.PortfolioValuationUseCase;
import com.qsp.portfolio.application.PositionPnLInterpretationUseCase;
import com.qsp.portfolio.application.PortfolioStore;
import com.qsp.portfolio.domain.AccountingCurrency;
import com.qsp.portfolio.domain.Portfolio;
import com.qsp.portfolio.domain.ExitFeeEstimationPolicy;
import com.qsp.portfolio.internal.JooqCapitalClaimRepository;
import com.qsp.portfolio.internal.JooqExitFeeSnapshotStore;
import com.qsp.portfolio.internal.JooqPortfolioValuationSnapshotStore;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.*;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.market.application.MarketKlineRepository;
import com.qsp.market.application.MarketKlineWrite;
import com.qsp.market.domain.KlineState;
import com.qsp.market.domain.MarketDataSource;
import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketKline;
import com.qsp.market.domain.MarketSymbol;
import com.qsp.testsupport.PostgreSqlIntegrationTestSupport;
import com.qsp.trading.application.*;
import com.qsp.trading.domain.*;
import com.qsp.trading.api.PositionFinancialQueries;
import com.qsp.trading.api.PositionFinancialReadiness.Reason;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import org.jooq.DSLContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(classes = QspApplication.class)
@ActiveProfiles("local")
class FillFinancialApplicationIT extends PostgreSqlIntegrationTestSupport {
    private static final Instant T = Instant.parse("2026-10-09T10:00:00.123456Z");
    @Autowired TradingIntentStore intents;
    @Autowired PortfolioStore portfolios;
    @Autowired JooqCapitalClaimRepository claims;
    @Autowired ExecutionRequestPreparation preparation;
    @Autowired ExecutionRequestStore requests;
    @Autowired JooqOrderRepository orders;
    @Autowired JooqFillRepository fills;
    @Autowired FillFinancialApplicationStore applications;
    @Autowired PortfolioFillSettlements settlement;
    @Autowired PortfolioEntryFinalizations entryFinalizations;
    @Autowired PositionCommands positions;
    @Autowired PositionQueries positionQueries;
    @Autowired PortfolioQueries portfolioQueries;
    @Autowired DSLContext dsl;
    @Autowired PlatformTransactionManager manager;
    @Autowired PositionFinancialQueries financialQueries;
    @Autowired SellTradeAuditQueries sellAudit;
    @Autowired MarketKlineRepository marketKlines;
    @Autowired MarketValuationPriceQueryService marketPrices;

    private static BigDecimal d(String value) { return new BigDecimal(value); }
    private <R> R tx(java.util.function.Supplier<R> work) {
        return new TransactionTemplate(manager).execute(ignored -> work.get());
    }
    private final FinancialSourceAuthority authority = new ConfiguredFixtureFinancialSourceAuthority(
            java.util.List.of(new ConfiguredFixtureFinancialSourceAuthority.AssetPairProof(
                    FillSource.BACKTEST_SIMULATOR, "fixture-v1", "BTCUSDT", "BTC", "USDT",
                    "fixture-catalog-v1")),
            java.util.List.of(new ConfiguredFixtureFinancialSourceAuthority.FeeIssuerProof(
                    FillSource.BACKTEST_SIMULATOR, "fixture-v1", "fixture-ledger",
                    "BACKTEST_FIXTURE", "fixture-ledger-v1")));
    private FinancialSourceAuthority authorized(FeeValuationEvidence... evidence) {
        return new ConfiguredFixtureFinancialSourceAuthority(
                java.util.List.of(new ConfiguredFixtureFinancialSourceAuthority.AssetPairProof(
                        FillSource.BACKTEST_SIMULATOR, "fixture-v1", "BTCUSDT", "BTC", "USDT",
                        "fixture-catalog-v1")),
                java.util.List.of(new ConfiguredFixtureFinancialSourceAuthority.FeeIssuerProof(
                        FillSource.BACKTEST_SIMULATOR, "fixture-v1", "fixture-ledger",
                        "BACKTEST_FIXTURE", "fixture-ledger-v1")),
                java.util.List.of(evidence));
    }
    private FillFinancialApplicationUseCase service(FillApplicationStageObserver observer) {
        return service(authority, observer);
    }
    private FillFinancialApplicationUseCase service(FinancialSourceAuthority source,
            FillApplicationStageObserver observer) {
        return new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, source,
                () -> T.plusSeconds(200), manager, observer);
    }
    private FillFinancialApplicationUseCase service() { return service(FillApplicationStageObserver.none()); }

    private Order entryOrder() { return entryOrder("2"); }
    private Order entryOrder(String normalizedQuantity) {
        return entryOrder(normalizedQuantity, UUID.randomUUID());
    }
    private Order entryOrder(String normalizedQuantity, UUID version) {
        return entryOrder(normalizedQuantity, version, "version");
    }
    private Order entryOrder(String normalizedQuantity, UUID version, String exitReference) {
        return entryOrderAt(normalizedQuantity, version, exitReference, T);
    }
    private Order entryOrderAt(String normalizedQuantity, UUID version,
            String exitReference, Instant at) {
        UUID portfolio = UUID.randomUUID(), position = UUID.randomUUID();
        portfolios.insert(new PortfolioScope("BACKTEST", "run:" + portfolio),
                Portfolio.initial(portfolio, new AccountingCurrency("USDT"), d("1000"), at));
        var intent = intents.insertOrExisting(TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(),
                portfolio, version, "BTCUSDT", TradingAction.OPEN_POSITION, null,
                d("100"), null, ExecutionMode.BACKTEST, at));
        var claim = new CapitalClaim(UUID.randomUUID(), portfolio, intent.tradingIntentId(),
                position, version, "BTCUSDT", exitReference, "USDT", d("100"), at);
        assertEquals(CapitalClaimResult.Status.RESERVED,
                new CapitalClaimUseCase(claims, ignored -> OptionalInt.of(2)).claim(claim).status());
        var eligible = intent.eligible(at);
        assertTrue(intents.saveRevision(eligible, 0));
        assertTrue(intents.saveRevision(eligible.reserve(at), 1));
        var request = ExecutionRequest.prepare(UUID.randomUUID(), intent.tradingIntentId(),
                portfolio, position, "BTCUSDT", TradingAction.OPEN_POSITION,
                ExecutionOrderType.MARKET, null, d("100"), d(normalizedQuantity), null,
                ExecutionMode.BACKTEST, at);
        tx(() -> preparation.persistReserved(request));
        return new ExecutionObservationApplicationService(orders, requests, intents, manager)
                .createFromAdmittedRequest(request.executionRequestId(), UUID.randomUUID(), at);
    }

    private Order exitOrder(Order entry) { return exitOrder(entry, T.plusSeconds(210)); }
    private Order exitOrder(Order entry, Instant at) {
        var before = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        BigDecimal quantity = before.remainingQuantity();
        var intent = intents.insertOrExisting(TradingIntent.create(UUID.randomUUID(), UUID.randomUUID(),
                entry.portfolioId(), entry.strategyVersionId(), "BTCUSDT",
                TradingAction.CLOSE_POSITION, entry.positionId(), null, quantity,
                ExecutionMode.BACKTEST, at));
        var eligible = intent.eligible(at);
        assertTrue(intents.saveRevision(eligible, 0));
        assertTrue(intents.saveRevision(eligible.reserve(at), 1));
        positions.beginExitVerified(entry.positionId(), new PositionExitExpectation(entry.portfolioId(),
                entry.symbol(), entry.strategyVersionId(), before.revision(), quantity,
                intent.tradingIntentId()), at);
        var request = ExecutionRequest.prepare(UUID.randomUUID(), intent.tradingIntentId(),
                entry.portfolioId(), entry.positionId(), "BTCUSDT", TradingAction.CLOSE_POSITION,
                ExecutionOrderType.MARKET, quantity, null, quantity, null,
                ExecutionMode.BACKTEST, at);
        tx(() -> preparation.persistReserved(request));
        return new ExecutionObservationApplicationService(orders, requests, intents,
                settlement, positions, manager)
                .createFromAdmittedRequest(request.executionRequestId(), UUID.randomUUID(), at);
    }

    private Fill fill(Order order, String key, String qty, String price, FeeFact fee, Instant time) {
        var f = Fill.fromOrder(UUID.randomUUID(), order,
                new FillIdentity(order.orderId(), FillSource.BACKTEST_SIMULATOR, "fixture-v1", key),
                null, d(qty), d(price), d(qty).multiply(d(price)), fee,
                time, time.plusSeconds(1));
        return fills.insertOrExisting(f);
    }
    private static FeeFact quoteFee(String amount) {
        return new FeeFact(d(amount), "USDT", "USDT", d(amount),
                FeeConversionStatus.DIRECT, null, null, null);
    }
    private static FeeFact convertedFee(String asset, String amount, String rate, Instant time) {
        return new FeeFact(d(amount), asset, "USDT", d(amount).multiply(d(rate)),
                FeeConversionStatus.CONVERTED, d(rate), "historical-fixture", time);
    }
    private static FeeFact pendingFee(String asset, String amount) {
        return new FeeFact(d(amount), asset, "USDT", null,
                FeeConversionStatus.PENDING, null, null, null);
    }
    private void equal(String expected, BigDecimal actual) {
        assertEquals(0, d(expected).compareTo(actual), () -> "expected " + expected + ", actual " + actual);
    }

    @Test void appliedPartialSellReachesOriginalVersionRuntimeAndDurableDecision() {
        // V021 CURRENT valuation must be later than the real PostgreSQL commit of
        // its Market fixture; all simulated CLOSED timestamps stay ordered.
        Instant marketBase = Instant.now().truncatedTo(ChronoUnit.HOURS)
                .plus(1, ChronoUnit.HOURS);
        var clock = (com.qsp.common.time.QspClock) () -> marketBase.plusSeconds(100_000);
        var calculators = IndicatorCalculatorRegistry.production();
        SignalComponentEvaluator evaluator = new SignalComponentEvaluator() {
            @Override public String evaluatorId() { return "test.w08.real.applied.v1"; }
            @Override public SignalScore evaluate(SignalContext context, ComponentDefinition component,
                    List<IndicatorReference> indicators) {
                int bar = (int) Duration.between(marketBase,
                        context.asOfKlineOpenTime()).toHours();
                return new SignalScore(bar == 4 || bar == 6 || bar == 8 || bar == 10
                        ? d("-0.8") : d("0.8"));
            }
        };
        var evaluators = new SignalComponentEvaluatorRegistry(List.of(evaluator));
        var versions = new JooqStrategyVersionRepository(dsl);
        var versionUseCase = new StrategyVersionUseCase(versions,
                new StrategyVersionFactory(new StrategyValidator(calculators, evaluators)),
                clock, manager);
        UUID strategyId = UUID.randomUUID();
        versionUseCase.createStrategy(StrategyFixture.active(strategyId, "W08 real applied", T));
        var indicator = new IndicatorRequirement("trend", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(2),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
        var signal = new SignalDefinition("v1", List.of(indicator), List.of(
                new ComponentDefinition(new ComponentKey("trend"), evaluator.evaluatorId(),
                        BigDecimal.ONE, List.of("trend"))), d("0.5"), d("-0.5"));
        var creator = new CreatorIdentity(CreatorType.HUMAN, "test");
        var origin = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(indicator), signal, new ExitDefinition.SignalAndProfit(d("0.4")),
                new StrategyConfig(), Optional.empty(), creator);
        assertTrue(versionUseCase.freezeCandidate(origin.strategyVersionId()).validation().valid());
        versionUseCase.enterShadow(origin.strategyVersionId());
        versionUseCase.promoteAuthorizedShadow(origin.strategyVersionId(),
                versions.lockStrategy(strategyId).rowVersion());

        Order entry = entryOrder("1", origin.strategyVersionId());
        Fill buy = fill(entry, "w08-real-buy", "1", "50", quoteFee("0.10"), T.plusSeconds(1));
        var apply = service();
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, apply.apply(buy.fillId()).status());
        var entryFilled = observed(acknowledged(entry), OrderStatus.FILLED, "1", "50",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED,
                apply.finalizeEntryOrder(entryFilled.orderId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "w08-real-sell", "0.4", "60", quoteFee("0.02"),
                T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        var cancelled = observed(observed(observed(exit, OrderStatus.SUBMITTING, "0", "0",
                T.plusSeconds(221), OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.NONE), OrderStatus.SUBMITTED, "0", "0", T.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE),
                OrderStatus.PARTIALLY_FILLED, "0.4", "24", T.plusSeconds(223),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        cancelled = observed(cancelled, OrderStatus.CANCELLED, "0.4", "24", T.plusSeconds(225),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        var finalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(230), manager, FillApplicationStageObserver.none());
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                finalizer.finalizeExitOrder(cancelled.orderId()).status());
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("50.10", position.acquisitionCost());
        equal("30.06", position.remainingCostBasis());
        equal("3.94", position.realizedPnL());
        assertEquals("OPEN", position.state());

        var successor = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(indicator), signal, new ExitDefinition.SignalAndProfit(d("0.8")),
                new StrategyConfig(), Optional.empty(), creator);
        assertTrue(versionUseCase.freezeCandidate(successor.strategyVersionId()).validation().valid());
        versionUseCase.enterShadow(successor.strategyVersionId());
        versionUseCase.promoteAuthorizedShadow(successor.strategyVersionId(),
                versions.lockStrategy(strategyId).rowVersion());

        var bars = new ArrayList<MarketKlineView>();
        for (int i = 0; i <= 10; i++) {
            Instant open = marketBase.plusSeconds(3600L * i);
            Instant close = open.plusSeconds(3600);
            BigDecimal price = i == 6 ? d("70") : d("80");
            var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"),
                    MarketInterval.ONE_HOUR, open, close, price, price, price, price,
                    BigDecimal.ONE, price, 1, BigDecimal.ONE, price, KlineState.CLOSED, close);
            marketKlines.write(new MarketKlineWrite(kline, MarketDataSource.BINANCE, close));
            bars.add(new MarketKlineView("BTCUSDT", "1h", open, close, price, price, price,
                    price, BigDecimal.ONE, price, 1, BigDecimal.ONE, price,
                    MarketKlineState.CLOSED, close));
        }
        String runScope = "run:" + entry.portfolioId();
        String runIdentity = "w08-real-run";
        var terms = new ExitFeeSnapshotTerms(UUID.randomUUID(), "w08-test-fee", 1,
                "TEST_W08_INDEPENDENT_FEE_ISSUER", "test-fixture", UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "BACKTEST", runScope, runIdentity,
                origin.strategyVersionId(), "BTCUSDT", "SELL", "USDT", "USDT", "USDT",
                "QUOTE_PROPORTIONAL", d("0.00125"), marketBase.minusSeconds(7200),
                marketBase.plusSeconds(100_000), marketBase.minusSeconds(3000),
                marketBase.minusSeconds(2900));
        ExitFeeSourceAuthority attestation = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return terms.sourceFactId().equals(id) ? Optional.of(terms) : Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var fee = new ExitFeeSnapshotUseCase(attestation,
                Set.of("TEST_W08_INDEPENDENT_FEE_ISSUER"), new JooqExitFeeSnapshotStore(dsl),
                marketPrices, () -> marketBase.minusSeconds(2800), manager);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                fee.freeze(terms.sourceFactId()).status());
        var quote = new SymbolQuoteEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_INSTRUMENT_ISSUER", "BTCUSDT", "USDT");
        SymbolQuoteEvidence quotes = symbol -> quote.symbol().equals(symbol)
                ? Optional.of(quote) : Optional.empty();
        var run = new PortfolioRunIdentityEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_RUN_ISSUER", new PortfolioScope("BACKTEST", runScope), runIdentity);
        PortfolioRunIdentityEvidence runs = (scope, identity) -> run.scope().equals(scope)
                && run.runIdentity().equals(identity) ? Optional.of(run) : Optional.empty();
        PortfolioFinancialEvidence trading = new PositionFinancialQueryUseCase(
                portfolioQueries, positionQueries, new PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl), manager);
        var snapshots = new JooqPortfolioValuationSnapshotStore(dsl);
        var valuations = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, fee, Set.of("TEST_W08_INDEPENDENT_FEE_ISSUER"),
                quotes, Set.of("TEST_W08_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_W08_RUN_ISSUER"), sellAudit, snapshots,
                () -> marketBase.plusSeconds(100_000), manager);
        var unavailable = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, fee, Set.of(), quotes,
                Set.of("TEST_W08_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_W08_RUN_ISSUER"), sellAudit, snapshots,
                () -> marketBase.plusSeconds(100_000), manager);
        var adapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries,
                positionQueries, new JooqActivePositionExitFacts(dsl, portfolioQueries,
                        positionQueries, valuations));
        MarketQueryService strategyMarket = new MarketQueryService() {
            @Override public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
                return Optional.of(bars.getLast());
            }
            @Override public Duration intervalDuration(String interval) { return Duration.ofHours(1); }
            @Override public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
                return new ClosedKlinePage(bars.stream().filter(bar ->
                        !bar.openTime().isBefore(query.fromInclusive())
                                && bar.openTime().isBefore(query.toExclusive()))
                        .limit(query.limit()).toList(), null);
            }
        };
        MarketStatusQueryService ready = (symbol, interval) -> Optional.of(new MarketStatusView(
                symbol, interval, MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                MarketReadiness.READY, null, null, null, T));
        var signalRepo = new JooqSignalRepository(dsl);
        var signalUseCase = new SignalEvaluationUseCase(new DefaultSignalEngine(evaluators),
                new SignalEdgeDetector(), signalRepo, signalRepo, clock);
        var history = new IndicatorContextBuilder(strategyMarket, calculators);
        var indicatorEngine = new DefaultIndicatorEngine(calculators);
        var reconstructor = new StrategySignalStateReconstructor(strategyMarket, history,
                indicatorEngine, new DefaultSignalEngine(evaluators), signalUseCase, signalRepo,
                signalRepo, clock, manager);
        var evaluations = new JooqStrategyEvaluationRepository(dsl);
        var save = new SaveStrategyEvaluationUseCase(evaluations, clock, () -> "test-revision",
                manager, event -> { });
        var orchestrator = new StrategyEvaluationOrchestrator(strategyMarket, ready, versions,
                versionUseCase, history, indicatorEngine, signalUseCase, reconstructor,
                new DefaultStrategyRuntime(), adapter, save, clock,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST,
                entry.portfolioId().toString());
        java.util.function.IntFunction<StrategyEvaluationOrchestrator.Outcome> originAt = bar -> {
            var candle = bars.get(bar);
            var event = new KlineClosedEvent(UUID.randomUUID(), "BTCUSDT", "1h",
                    candle.openTime(), candle.closeTime(), candle.closeTime().plusSeconds(1),
                    UUID.randomUUID());
            return orchestrator.onClosed(event).stream()
                    .filter(outcome -> outcome.evaluation().isPresent()
                            && outcome.evaluation().orElseThrow().evaluation().key()
                                    .strategyVersionId().equals(origin.strategyVersionId()))
                    .findFirst().orElseThrow();
        };
        java.util.function.IntFunction<PortfolioValuationResult> capture = bar -> valuations.assess(
                new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(), "BACKTEST",
                        runScope, runIdentity, "1h", bars.get(bar).closeTime(),
                        PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        capture.apply(3);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, originAt.apply(3).kind());
        var s1 = capture.apply(4);
        assertEquals(PortfolioValuationResult.Status.READY,
                s1.portfolioAggregationReadiness().status(), s1.toString());
        var rate = valuations.ratesBySnapshotId(s1.request().snapshotId()).orElseThrow()
                .positions().getFirst();
        equal("50.10", rate.originalAcquisitionCost());
        equal("21.82", rate.netProfit());
        var first = originAt.apply(4);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, first.kind());
        var decision = first.evaluation().orElseThrow().decisions().getFirst();
        assertEquals(DecisionType.SELL, decision.decisionType());
        assertEquals(origin.strategyVersionId(), decision.strategyVersionId());
        equal("50.10", decision.evidence().decimalFacts().get("profit.originalCost"));
        equal("21.82", decision.evidence().decimalFacts().get("profit.fullNet"));
        assertEquals(s1.request().snapshotId().toString(),
                decision.evidence().textFacts().get("profit.snapshotId"));
        assertEquals(1, evaluations.decisions(first.evaluation().orElseThrow()
                .evaluation().evaluationId()).size());
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(4).kind());
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("81"), d("0.45"),
                bars.get(4).closeTime(), bars.get(4).closeTime()));
        var s2 = capture.apply(4);
        assertNotEquals(s1.request().snapshotId(), s2.request().snapshotId());
        var retryProof = tx(() -> adapter.load(origin.strategyVersionId(), "BTCUSDT", "1h",
                bars.get(4).closeTime(), com.qsp.strategy.domain.context.ExecutionMode.BACKTEST,
                runScope, "SIGNAL_AND_PROFIT")).orElseThrow().positions().getFirst().exitProfit();
        assertEquals(decision.evidence().textFacts().get("profit.sourceHash"),
                retryProof.sourceHash());
        assertNotEquals(decision.evidence().textFacts().get("profit.proofIdentityHash"),
                retryProof.sourceIdentity().proofIdentityHash());
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(4).kind());
        assertEquals(1, evaluations.decisions(first.evaluation().orElseThrow()
                .evaluation().evaluationId()).size());
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("79"), d("0.2"),
                bars.get(4).closeTime().plusSeconds(1),
                bars.get(4).closeTime().plusSeconds(1)));
        capture.apply(4);
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(4).kind(),
                "a lower Peak observation changes only metadata revision, not Edge authority");
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("81.5"), d("0.455"),
                bars.get(4).closeTime().plusSeconds(2),
                bars.get(4).closeTime().plusSeconds(2)));
        var otherQualifiedRun = new PortfolioRunIdentityEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_RUN_ISSUER", new PortfolioScope("BACKTEST", runScope), runIdentity);
        PortfolioRunIdentityEvidence qualifiedRuns = (scope, identity) ->
                otherQualifiedRun.scope().equals(scope)
                        && otherQualifiedRun.runIdentity().equals(identity)
                        ? Optional.of(otherQualifiedRun) : Optional.empty();
        var conflictingQualified = new PortfolioValuationUseCase(portfolioQueries,
                positionQueries, trading, marketPrices, fee,
                Set.of("TEST_W08_INDEPENDENT_FEE_ISSUER"), quotes,
                Set.of("TEST_W08_INSTRUMENT_ISSUER"), qualifiedRuns,
                Set.of("TEST_W08_RUN_ISSUER"), sellAudit, snapshots,
                () -> marketBase.plusSeconds(100_000), manager);
        var conflictingQualifiedSnapshot = conflictingQualified.assess(
                new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                        "BACKTEST", runScope, runIdentity, "1h", bars.get(4).closeTime(),
                        PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(PortfolioValuationResult.Status.READY,
                conflictingQualifiedSnapshot.portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(4).kind(),
                "same Edge with changed qualified run source must not issue a second SELL");
        capture.apply(5);
        originAt.apply(5);
        capture.apply(6);
        var below = originAt.apply(6);
        assertEquals(DecisionType.HOLD,
                below.evaluation().orElseThrow().decisions().getFirst().decisionType());
        assertEquals(ReasonCode.PROFIT_NOT_ELIGIBLE,
                below.evaluation().orElseThrow().decisions().getFirst().primaryReasonCode());
        capture.apply(7);
        originAt.apply(7);
        var missing = unavailable.assess(new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1h",
                bars.get(8).closeTime(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var held = originAt.apply(8);
        assertEquals(DecisionType.HOLD, held.evaluation().orElseThrow().decisions().getFirst()
                .decisionType());
        assertEquals(missing.request().snapshotId().toString(), held.evaluation().orElseThrow()
                .decisions().getFirst().evidence().textFacts().get("profit.snapshotId"));
        assertNotNull(held.evaluation().orElseThrow().decisions().getFirst().evidence()
                .textFacts().get("profit.sourceHash"));
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(8).kind());
        var conflictingRun = new PortfolioRunIdentityEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_RUN_ISSUER", new PortfolioScope("BACKTEST", runScope), runIdentity);
        PortfolioRunIdentityEvidence otherRuns = (scope, identity) -> conflictingRun.scope().equals(scope)
                && conflictingRun.runIdentity().equals(identity)
                ? Optional.of(conflictingRun) : Optional.empty();
        var conflictingUnavailable = new PortfolioValuationUseCase(portfolioQueries,
                positionQueries, trading, marketPrices, fee, Set.of(), quotes,
                Set.of("TEST_W08_INSTRUMENT_ISSUER"), otherRuns,
                Set.of("TEST_W08_RUN_ISSUER"), sellAudit, snapshots,
                () -> marketBase.plusSeconds(100_000), manager);
        conflictingUnavailable.assess(new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1h",
                bars.get(8).closeTime(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(8).kind(),
                "same-revision V021 source conflict must not be hidden by equal V022 reasons");
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("82"), d("0.46"),
                bars.get(8).closeTime(), bars.get(8).closeTime()));
        var unavailableS2 = unavailable.assess(new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1h",
                bars.get(8).closeTime(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        assertNotEquals(missing.request().snapshotId(), unavailableS2.request().snapshotId());
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(8).kind());
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("83"), d("0.47"),
                bars.get(8).closeTime().plusSeconds(1),
                bars.get(8).closeTime().plusSeconds(1)));
        conflictingUnavailable.assess(new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1h",
                bars.get(8).closeTime(),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var conflict = originAt.apply(8);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, conflict.kind());
        assertTrue(conflict.evaluation().orElseThrow().decisions().isEmpty());
        assertEquals(1, evaluations.decisions(held.evaluation().orElseThrow()
                .evaluation().evaluationId()).size());
        capture.apply(9);
        originAt.apply(9);
        capture.apply(10);
        var fresh = originAt.apply(10);
        assertEquals(DecisionType.SELL, fresh.evaluation().orElseThrow().decisions()
                .getFirst().decisionType());
        assertNotEquals(decision.evidence().textFacts().get("event.semanticKeyHash"),
                fresh.evaluation().orElseThrow().decisions().getFirst().evidence()
                        .textFacts().get("event.semanticKeyHash"));
    }

    private Order observed(Order order, OrderStatus status, String quantity, String quote,
            Instant at, OrderObservation.Provenance provenance, ReconciliationReason reason) {
        return new ExecutionObservationApplicationService(orders, requests, intents, manager)
                .observe(order.orderId(), order.revision(), new OrderObservation(status,
                        status == OrderStatus.SUBMITTING ? null : "fixture-order",
                        d(quantity), d(quote), at, provenance, reason));
    }

    private Order acknowledged(Order order) {
        return acknowledgedAt(order, T);
    }
    private Order acknowledgedAt(Order order, Instant at) {
        Order submitting = observed(order, OrderStatus.SUBMITTING, "0", "0", at.plusSeconds(3),
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE);
        return observed(submitting, OrderStatus.SUBMITTED, "0", "0", at.plusSeconds(4),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE);
    }

    @Test void skippedPredecessorBarsCannotInitializeTrailingPeak() throws Exception {
        trailingPostgreSqlPath(true, false);
    }

    @Test void unavailableMiddleObservationCannotBeBridgedByLaterReadySources() throws Exception {
        trailingPostgreSqlPath(false, true);
    }

    @Test void appliedPartialSellFlowsThroughDurableExactPeakToTrailingDecision() throws Exception {
        trailingPostgreSqlPath(false, false);
    }

    private void trailingPostgreSqlPath(boolean skippedBeforeFirstPeak,
            boolean unavailableMiddleObservation) throws Exception {
        // B03/V021 requires the Market commit to precede the requested asOf.
        // A future aligned fixture keeps the real PostgreSQL commit qualified.
        Instant marketBase = Instant.now().truncatedTo(ChronoUnit.HOURS)
                .plus(1, ChronoUnit.HOURS);
        Instant tradeBase = marketBase.plusSeconds(skippedBeforeFirstPeak ? 0 : 3 * 3600L)
                .plusNanos(123_456_000);
        var clock = (com.qsp.common.time.QspClock) () -> marketBase.plusSeconds(100_000);
        var calculators = IndicatorCalculatorRegistry.production();
        var originVersion = new java.util.concurrent.atomic.AtomicReference<UUID>();
        SignalComponentEvaluator evaluator = new SignalComponentEvaluator() {
            @Override public String evaluatorId() { return "test.w08.trailing.real.v1"; }
            @Override public SignalScore evaluate(SignalContext context, ComponentDefinition component,
                    List<IndicatorReference> indicators) {
                // Only the retained Position's frozen version has this fresh
                // GREEN -> RED edge. The promoted Champion stays GREEN.
                return new SignalScore(context.strategyVersionId().equals(originVersion.get())
                        && context.asOfKlineOpenTime().equals(marketBase.plusSeconds(4 * 3600L))
                        ? d("-0.8") : d("0.8"));
            }
        };
        var evaluators = new SignalComponentEvaluatorRegistry(List.of(evaluator));
        var versions = new JooqStrategyVersionRepository(dsl);
        var versionUseCase = new StrategyVersionUseCase(versions,
                new StrategyVersionFactory(new StrategyValidator(calculators, evaluators)), clock, manager);
        UUID strategyId = UUID.randomUUID();
        versionUseCase.createStrategy(StrategyFixture.active(strategyId, "W08 real Trailing", tradeBase));
        var indicator = new IndicatorRequirement("trend", IndicatorDefinition.of(IndicatorType.EMA,
                Map.of("period", new IndicatorParameterValue.IntegerValue(2),
                        "priceField", new IndicatorParameterValue.TokenValue("CLOSE")), "v1"), true);
        var signal = new SignalDefinition("v1", List.of(indicator), List.of(
                new ComponentDefinition(new ComponentKey("trend"), evaluator.evaluatorId(),
                        BigDecimal.ONE, List.of("trend"))), d("0.5"), d("-0.5"));
        var creator = new CreatorIdentity(CreatorType.HUMAN, "test");
        var original = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(indicator), signal, new ExitDefinition.TrailingProfitV2(
                        d("0.4"), d("0.1"), d("0.2"), true), new StrategyConfig(),
                Optional.empty(), creator);
        originVersion.set(original.strategyVersionId());
        assertTrue(versionUseCase.freezeCandidate(original.strategyVersionId()).validation().valid());
        versionUseCase.enterShadow(original.strategyVersionId());
        versionUseCase.promoteAuthorizedShadow(original.strategyVersionId(),
                versions.lockStrategy(strategyId).rowVersion());
        var exitReference = new StrategyExitDefinitionQuery(versions)
                .referenceForFrozenVersion(original.strategyVersionId()).orElseThrow();
        Order entry = entryOrderAt("1", original.strategyVersionId(), exitReference, tradeBase);
        var apply = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> tradeBase.plusSeconds(200), manager, FillApplicationStageObserver.none());
        Fill buy = fill(entry, "w08-trailing-buy", "1", "50", quoteFee("0.10"),
                tradeBase.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, apply.apply(buy.fillId()).status());
        var entryFilled = observed(acknowledgedAt(entry, tradeBase), OrderStatus.FILLED, "1", "50",
                tradeBase.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED,
                apply.finalizeEntryOrder(entryFilled.orderId()).status());
        Order exit = exitOrder(entry, tradeBase.plusSeconds(210));
        Fill sell = fill(exit, "w08-trailing-sell", "0.4", "60", quoteFee("0.02"),
                tradeBase.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> tradeBase.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        var cancelled = observed(observed(observed(exit, OrderStatus.SUBMITTING, "0", "0",
                tradeBase.plusSeconds(221), OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.NONE), OrderStatus.SUBMITTED, "0", "0", tradeBase.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE),
                OrderStatus.PARTIALLY_FILLED, "0.4", "24", tradeBase.plusSeconds(223),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        cancelled = observed(cancelled, OrderStatus.CANCELLED, "0.4", "24",
                tradeBase.plusSeconds(225),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        var finalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> tradeBase.plusSeconds(230), manager, FillApplicationStageObserver.none());
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                finalizer.finalizeExitOrder(cancelled.orderId()).status());
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        assertEquals("OPEN", position.state());
        equal("50.10", position.acquisitionCost());
        equal("30.06", position.remainingCostBasis());
        equal("3.94", position.realizedPnL());
        assertEquals(2, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_applied_event_epoch WHERE position_id = ?
                """, entry.positionId())).intValue());

        var successor = versionUseCase.createDraft(strategyId, UUID.randomUUID(), UUID.randomUUID(),
                List.of(indicator), signal, new ExitDefinition.FixedProfit(d("0.9")),
                new StrategyConfig(), Optional.empty(), creator);
        assertTrue(versionUseCase.freezeCandidate(successor.strategyVersionId()).validation().valid());
        versionUseCase.enterShadow(successor.strategyVersionId());
        versionUseCase.promoteAuthorizedShadow(successor.strategyVersionId(),
                versions.lockStrategy(strategyId).rowVersion());

        var bars = new ArrayList<MarketKlineView>();
        for (int i = 0; i <= 7; i++) {
            Instant open = marketBase.plusSeconds(3600L * i);
            Instant close = open.plusSeconds(3600);
            BigDecimal price = i == 4 ? d("70") : d("80");
            var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"),
                    MarketInterval.ONE_HOUR, open, close, price, price, price, price,
                    BigDecimal.ONE, price, 1, BigDecimal.ONE, price, KlineState.CLOSED, close);
            marketKlines.write(new MarketKlineWrite(kline, MarketDataSource.BINANCE, close));
            bars.add(new MarketKlineView("BTCUSDT", "1h", open, close, price, price, price,
                    price, BigDecimal.ONE, price, 1, BigDecimal.ONE, price,
                    MarketKlineState.CLOSED, close));
        }
        MarketQueryService strategyMarket = new MarketQueryService() {
            @Override public Optional<MarketKlineView> latestClosedKline(String symbol, String interval) {
                return Optional.of(bars.getLast());
            }
            @Override public Duration intervalDuration(String interval) { return Duration.ofHours(1); }
            @Override public ClosedKlinePage closedKlines(ClosedKlineQuery query) {
                return new ClosedKlinePage(bars.stream().filter(bar ->
                        !bar.openTime().isBefore(query.fromInclusive())
                                && bar.openTime().isBefore(query.toExclusive()))
                        .limit(query.limit()).toList(), null);
            }
        };
        String runScope = "run:" + entry.portfolioId();
        String runIdentity = "w08-trailing-run";
        var terms = new ExitFeeSnapshotTerms(UUID.randomUUID(), "w08-test-fee", 1,
                "TEST_W08_INDEPENDENT_FEE_ISSUER", "test-fixture", UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "BACKTEST", runScope, runIdentity,
                original.strategyVersionId(), "BTCUSDT", "SELL", "USDT", "USDT", "USDT",
                "QUOTE_PROPORTIONAL", d("0.00125"), marketBase.minusSeconds(7200),
                marketBase.plusSeconds(100_000), marketBase.minusSeconds(3000),
                marketBase.minusSeconds(2900));
        ExitFeeSourceAuthority attestation = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return terms.sourceFactId().equals(id) ? Optional.of(terms) : Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var fee = new ExitFeeSnapshotUseCase(attestation,
                Set.of("TEST_W08_INDEPENDENT_FEE_ISSUER"), new JooqExitFeeSnapshotStore(dsl),
                marketPrices, () -> marketBase.minusSeconds(2800), manager);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                fee.freeze(terms.sourceFactId()).status());
        var quote = new SymbolQuoteEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_INSTRUMENT_ISSUER", "BTCUSDT", "USDT");
        var currentQuote = new java.util.concurrent.atomic.AtomicReference<>(quote);
        SymbolQuoteEvidence quotes = symbol -> Optional.ofNullable(currentQuote.get())
                .filter(proof -> proof.symbol().equals(symbol));
        var run = new PortfolioRunIdentityEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_RUN_ISSUER", new PortfolioScope("BACKTEST", runScope), runIdentity);
        PortfolioRunIdentityEvidence runs = (scope, identity) -> run.scope().equals(scope)
                && run.runIdentity().equals(identity) ? Optional.of(run) : Optional.empty();
        PortfolioFinancialEvidence trading = new PositionFinancialQueryUseCase(
                portfolioQueries, positionQueries, new PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl), manager);
        var valuations = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, fee, Set.of("TEST_W08_INDEPENDENT_FEE_ISSUER"),
                quotes, Set.of("TEST_W08_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_W08_RUN_ISSUER"), sellAudit,
                new JooqPortfolioValuationSnapshotStore(dsl), clock, manager);
        var peakAuthority = new JooqQualifiedTrailingPeaks(dsl, marketPrices, strategyMarket, clock);
        var adapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries,
                positionQueries, new JooqActivePositionExitFacts(dsl, portfolioQueries,
                        positionQueries, valuations), peakAuthority);
        MarketStatusQueryService ready = (symbol, interval) -> Optional.of(new MarketStatusView(
                symbol, interval, MarketConnectionState.CONNECTED, MarketDataQuality.HEALTHY,
                MarketReadiness.READY, null, null, null, tradeBase));
        var signalRepo = new JooqSignalRepository(dsl);
        var signalUseCase = new SignalEvaluationUseCase(new DefaultSignalEngine(evaluators),
                new SignalEdgeDetector(), signalRepo, signalRepo, clock);
        var history = new IndicatorContextBuilder(strategyMarket, calculators);
        var indicatorEngine = new DefaultIndicatorEngine(calculators);
        var reconstructor = new StrategySignalStateReconstructor(strategyMarket, history,
                indicatorEngine, new DefaultSignalEngine(evaluators), signalUseCase, signalRepo,
                signalRepo, clock, manager);
        var evaluations = new JooqStrategyEvaluationRepository(dsl);
        var save = new SaveStrategyEvaluationUseCase(evaluations, clock, () -> "test-revision",
                manager, event -> { });
        var orchestrator = new StrategyEvaluationOrchestrator(strategyMarket, ready, versions,
                versionUseCase, history, indicatorEngine, signalUseCase, reconstructor,
                new DefaultStrategyRuntime(), adapter, save, clock,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST,
                entry.portfolioId().toString(), new StrategyExitDefinitionQuery(versions));
        java.util.function.IntFunction<StrategyEvaluationOrchestrator.Outcome> originAt = bar -> {
            var candle = bars.get(bar);
            var event = new KlineClosedEvent(UUID.randomUUID(), "BTCUSDT", "1h",
                    candle.openTime(), candle.closeTime(), candle.closeTime().plusSeconds(1),
                    UUID.randomUUID());
            return orchestrator.onClosed(event).stream()
                    .filter(outcome -> outcome.evaluation().isPresent()
                            && outcome.evaluation().orElseThrow().evaluation().key()
                                    .strategyVersionId().equals(original.strategyVersionId()))
                    .findFirst().orElseThrow();
        };
        java.util.function.IntFunction<PortfolioValuationResult> capture = bar -> valuations.assess(
                new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(), "BACKTEST",
                        runScope, runIdentity, "1h", bars.get(bar).closeTime(),
                        PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var firstValuation = capture.apply(3);
        assertEquals(PortfolioValuationResult.Status.READY,
                firstValuation.portfolioAggregationReadiness().status(), firstValuation::toString);
        var first = originAt.apply(3);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, first.kind());
        var firstTarget = first.evaluation().orElseThrow().decisions().stream()
                .filter(decision -> entry.positionId().equals(decision.targetPositionId()))
                .findFirst().orElseThrow();
        assertEquals(DecisionType.HOLD, firstTarget.decisionType(), "first peak has zero drawdown");
        if (skippedBeforeFirstPeak) {
            assertEquals(ReasonCode.PEAK_NOT_READY, firstTarget.primaryReasonCode(),
                    "a qualified current quote cannot certify skipped Position observations since opening");
            assertEquals(0, ((Number) dsl.fetchValue("""
                    SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                    """, entry.positionId())).intValue());
            assertEquals(0, ((Number) dsl.fetchValue("""
                    SELECT count(*) FROM portfolio_peak_state WHERE position_id = ?
                    """, entry.positionId())).intValue());
            return;
        }
        assertEquals(1, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue());
        equal("21.82", (BigDecimal) dsl.fetchValue(
                "SELECT peak_profit FROM portfolio_peak_state WHERE position_id = ?", entry.positionId()));
        equal("50.10", (BigDecimal) dsl.fetchValue(
                "SELECT peak_cost FROM portfolio_peak_state WHERE position_id = ?", entry.positionId()));
        if (unavailableMiddleObservation) {
            currentQuote.set(null);
            assertNotEquals(PortfolioValuationResult.Status.READY,
                    capture.apply(4).portfolioAggregationReadiness().status());
            currentQuote.set(quote);
            assertEquals(PortfolioValuationResult.Status.READY,
                    capture.apply(5).portfolioAggregationReadiness().status());
            var laterOutcome = originAt.apply(5);
            var laterTarget = laterOutcome.evaluation().orElseThrow().decisions().stream()
                    .filter(decision -> entry.positionId().equals(decision.targetPositionId()))
                    .findFirst().orElseThrow();
            assertEquals(DecisionType.HOLD, laterTarget.decisionType());
            assertEquals(ReasonCode.PEAK_OUT_OF_ORDER, laterTarget.primaryReasonCode(),
                    "later READY sources cannot certify the missing bar 4 Position observation");
            assertEquals(1, ((Number) dsl.fetchValue("""
                    SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                    """, entry.positionId())).intValue());
            return;
        }
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(4).portfolioAggregationReadiness().status());
        var second = originAt.apply(4);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, second.kind());
        var secondTarget = second.evaluation().orElseThrow().decisions().stream()
                .filter(decision -> entry.positionId().equals(decision.targetPositionId()))
                .findFirst().orElseThrow();
        assertEquals(DecisionType.SELL, secondTarget.decisionType());
        assertEquals(original.strategyVersionId(), secondTarget.strategyVersionId());
        assertEquals("SELL_CANDIDATE_CONSUMPTION",
                secondTarget.evidence().textFacts().get("event.purpose"));
        equal("50.10", secondTarget.evidence().decimalFacts().get("profit.originalCost"));
        equal("15.8275", secondTarget.evidence().decimalFacts().get("profit.fullNet"));
        assertEquals(dsl.fetchValue("""
                SELECT semantic_key_hash FROM portfolio_peak_observation
                 WHERE position_id = ? AND market_bar_sequence = ?
                """, entry.positionId(), Math.floorDiv(bars.get(4).openTime().getEpochSecond(), 3600)),
                secondTarget.evidence().textFacts().get("peak.observationKeyHash"));
        assertEquals(2, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue());
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(4).portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.REUSED, originAt.apply(4).kind());
        assertEquals(2, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(), "S2 cannot mint another Peak event");
        assertEquals(1, evaluations.decisions(second.evaluation().orElseThrow()
                .evaluation().evaluationId()).size());

        assertThrows(org.springframework.dao.DataAccessException.class, () -> tx(() ->
                dsl.execute("""
                        INSERT INTO portfolio_peak_observation
                        SELECT * FROM portfolio_peak_observation WHERE position_id = ?
                        ORDER BY recorded_at LIMIT 1
                        """, entry.positionId())), "database semantic uniqueness must reject replay insert");
        assertThrows(org.jooq.exception.DataAccessException.class, () -> tx(() ->
                dsl.execute("""
                        UPDATE portfolio_peak_state SET peak_profit = peak_profit - 1
                        WHERE position_id = ?
                        """, entry.positionId())), "database must reject a decreasing Peak");

        // A new APPLIED partial SELL on the same CLOSED bar advances the economic
        // epoch, not the already consumed Strategy Evaluation or Signal Edge.
        Order nextExit = exitOrder(entry, tradeBase.plusSeconds(240));
        Fill nextSell = fill(nextExit, "w08-trailing-second-sell", "0.2", "70",
                quoteFee("0.01"), tradeBase.plusSeconds(241));
        var nextApply = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> tradeBase.plusSeconds(250), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED,
                nextApply.apply(nextSell.fillId()).status());
        var nextCancelled = observed(observed(observed(nextExit, OrderStatus.SUBMITTING, "0", "0",
                tradeBase.plusSeconds(251), OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.NONE), OrderStatus.SUBMITTED, "0", "0", tradeBase.plusSeconds(252),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE),
                OrderStatus.PARTIALLY_FILLED, "0.2", "14", tradeBase.plusSeconds(253),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        nextCancelled = observed(nextCancelled, OrderStatus.CANCELLED, "0.2", "14",
                tradeBase.plusSeconds(254), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                nextApply.finalizeExitOrder(nextCancelled.orderId()).status());
        assertEquals(3, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_applied_event_epoch WHERE position_id = ?
                """, entry.positionId())).intValue());
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(4).portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(4).kind());
        assertEquals(3, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(),
                "new economic epoch is a Peak event, never a second same-bar Decision");
        assertEquals(1, evaluations.decisions(second.evaluation().orElseThrow()
                .evaluation().evaluationId()).size());

        // A candidate admitted before a later use-case failure is rolled back with
        // its observation/state, then a fresh process can commit it after restart.
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(5).portfolioAggregationReadiness().status());
        int beforeRollback = ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue();
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            var prepared = adapter.load(original.strategyVersionId(), "BTCUSDT", "1h",
                    bars.get(5).closeTime(), com.qsp.strategy.domain.context.ExecutionMode.BACKTEST,
                    runScope, "TRAILING_PROFIT",
                    original.configSnapshotId(), exitReference).orElseThrow();
            prepared.admitPeaks().run();
            throw new IllegalStateException("forced post-admission rollback");
        }));
        assertEquals(beforeRollback, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue());
        var race = Executors.newFixedThreadPool(2);
        var startRace = new CountDownLatch(1);
        try {
            var left = race.submit(() -> { startRace.await(); return originAt.apply(5).kind(); });
            var right = race.submit(() -> { startRace.await(); return originAt.apply(5).kind(); });
            startRace.countDown();
            assertEquals(Set.of(StrategyEvaluationOrchestrator.Kind.CREATED,
                    StrategyEvaluationOrchestrator.Kind.REUSED),
                    Set.of(left.get(), right.get()));
        } finally {
            race.shutdownNow();
        }
        assertEquals(beforeRollback + 1, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(), "concurrent same-bar claims admit once");

        Instant pendingStart = bars.get(6).openTime().plusSeconds(1800);
        Order pendingExit = exitOrder(entry, pendingStart);
        assertEquals("PENDING_EXIT", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        capture.apply(6);
        var duringExit = originAt.apply(6);
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, duringExit.kind());
        var pendingTarget = duringExit.evaluation().orElseThrow().decisions().stream()
                .filter(decision -> entry.positionId().equals(decision.targetPositionId()))
                .findFirst().orElseThrow();
        assertEquals(DecisionType.HOLD, pendingTarget.decisionType());
        assertEquals("POSITION_EXIT_EVALUATION",
                pendingTarget.evidence().textFacts().get("event.purpose"),
                "PENDING_EXIT cannot consume another Position Signal Edge");
        assertEquals(4, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(), "PENDING_EXIT cannot observe Peak");
        var zeroSubmitting = observed(pendingExit, OrderStatus.SUBMITTING, "0", "0",
                pendingStart.plusSeconds(1), OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.NONE);
        var zeroSubmitted = observed(zeroSubmitting, OrderStatus.SUBMITTED, "0", "0",
                pendingStart.plusSeconds(2), OrderObservation.Provenance.EXTERNAL_ACK,
                ReconciliationReason.NONE);
        var zeroCancelled = observed(zeroSubmitted, OrderStatus.CANCELLED, "0", "0",
                bars.get(6).closeTime().plusSeconds(1), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var zeroFinalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> bars.get(6).closeTime().plusSeconds(2), manager,
                FillApplicationStageObserver.none());
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                zeroFinalizer.finalizeExitOrder(zeroCancelled.orderId()).status());
        assertEquals("OPEN", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        positions.enterDeepHold(entry.positionId(), bars.get(6).closeTime().plusSeconds(3));
        assertEquals("DEEP_HOLD", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(7).portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CREATED, originAt.apply(7).kind());
        assertEquals(5, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(),
                "cancelled exit and DEEP_HOLD resume on a later qualified bar");
        assertEquals("DEEP_HOLD", positionQueries.byPositionId(entry.positionId()).orElseThrow().state(),
                "Trailing decision cannot mutate Position lifecycle");

        // A changed quote authority proof is not a new economic/Market event.
        currentQuote.set(new SymbolQuoteEvidence.Proof(UUID.randomUUID(),
                "TEST_W08_INSTRUMENT_ISSUER", "BTCUSDT", "USDT"));
        assertEquals(PortfolioValuationResult.Status.READY,
                capture.apply(4).portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(4).kind());
        assertEquals(5, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(), "conflicting source cannot replace Peak");
        currentQuote.set(null);
        assertNotEquals(PortfolioValuationResult.Status.READY,
                capture.apply(4).portfolioAggregationReadiness().status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(4).kind());
        assertEquals(5, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(), "missing source cannot assert Peak");
        currentQuote.set(quote);
        positions.updatePeak(entry.positionId(), new PositionPeakFact(d("90"), d("0.9"),
                bars.get(7).closeTime(), bars.get(7).closeTime()));
        capture.apply(7);
        var legacy = tx(() -> {
            var read = new JooqActivePositionExitFacts(dsl, portfolioQueries,
                    positionQueries, valuations).read(new PortfolioScope("BACKTEST", runScope),
                    "BTCUSDT", "1h", bars.get(7).closeTime()).orElseThrow();
            return peakAuthority.prepare(read, read.members().stream()
                    .filter(member -> member.positionId().equals(entry.positionId()))
                    .findFirst().orElseThrow(), original.configSnapshotId(), exitReference, "1h");
        });
        assertEquals(QualifiedTrailingPeaks.Status.LEGACY_UNQUALIFIED, legacy.status());
        assertEquals(StrategyEvaluationOrchestrator.Kind.CONFLICT, originAt.apply(7).kind());
        assertEquals(5, ((Number) dsl.fetchValue("""
                SELECT count(*) FROM portfolio_peak_observation WHERE position_id = ?
                """, entry.positionId())).intValue(),
                "unqualified M3 Peak metadata cannot rewrite qualified observation");
    }

    @Test void appliedFillAndTerminalExitProduceRealTradingEvidenceAndB05Ready() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "b05-real-buy", "1", "50", quoteFee("0.10"), T.plusSeconds(1));
        var apply = service();
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, apply.apply(buy.fillId()).status());
        Order entryAck = acknowledged(entry);
        Order entryFilled = observed(entryAck, OrderStatus.FILLED, "1", "50", T.plusSeconds(5),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED,
                apply.finalizeEntryOrder(entryFilled.orderId()).status());

        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "b05-real-sell", "0.4", "60", quoteFee("0.02"),
                T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        var ledger = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        equal("50.10", position.acquisitionCost());
        equal("0.6", position.remainingQuantity());
        equal("30.06", position.remainingCostBasis());
        equal("3.94", position.realizedPnL());
        equal("3.94", ledger.realizedPnL());
        equal("30.06", ledger.positionCapital());
        assertEquals("APPLIED", dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(buy.fillId())).fetchSingle().getState());
        assertEquals("APPLIED", dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(sell.fillId())).fetchSingle().getState());
        var audit = sellAudit.byFill(entry.portfolioId(), "BACKTEST", "run:" + entry.portfolioId(),
                sell.fillId()).orElseThrow();
        equal("3.94", audit.realizedPnL());
        equal("20.04", audit.releasedCostBasis());
        equal("23.98", audit.netSellIncome());
        assertEquals(position.revision(), audit.position().afterRevision());
        assertEquals(ledger.revision(), audit.portfolio().afterRevision());

        Instant now = Instant.now().truncatedTo(ChronoUnit.MICROS);
        Instant open = now.truncatedTo(ChronoUnit.DAYS).minus(1, ChronoUnit.DAYS);
        Instant close = open.plus(1, ChronoUnit.DAYS);
        var kline = new MarketKline(UUID.randomUUID(), new MarketSymbol("BTCUSDT"),
                MarketInterval.ONE_DAY, open, close, d("80"), d("81"), d("79"), d("80"),
                d("1"), d("80"), 1, d("1"), d("80"), KlineState.CLOSED, now);
        marketKlines.write(new MarketKlineWrite(kline, MarketDataSource.BINANCE, now));

        String runScope = "run:" + entry.portfolioId();
        String runIdentity = "b05-test-run";
        var terms = new ExitFeeSnapshotTerms(UUID.randomUUID(), "b05-fixture-fee", 1,
                "TEST_B05_INDEPENDENT_FEE_ISSUER", "test-fixture", UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "BACKTEST", runScope, runIdentity,
                position.strategyVersionId(), "BTCUSDT", "SELL", "USDT", "USDT", "USDT",
                "QUOTE_PROPORTIONAL", d("0.00125"), now.minusSeconds(3600),
                now.plus(2, ChronoUnit.DAYS), now.minusSeconds(120), now.minusSeconds(60));
        ExitFeeSourceAuthority attestation = new ExitFeeSourceAuthority() {
            @Override public Optional<ExitFeeSnapshotTerms> preAttestedSnapshot(UUID id) {
                return terms.sourceFactId().equals(id) ? Optional.of(terms) : Optional.empty();
            }
            @Override public Optional<ExitFeeRevocationProof> preAttestedRevocation(UUID id) {
                return Optional.empty();
            }
        };
        var feeService = new ExitFeeSnapshotUseCase(attestation,
                Set.of("TEST_B05_INDEPENDENT_FEE_ISSUER"), new JooqExitFeeSnapshotStore(dsl),
                marketPrices, () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        assertEquals(ExitFeeSnapshotFreezes.FreezeResult.Status.FROZEN,
                feeService.freeze(terms.sourceFactId()).status());
        Instant asOf = Instant.now().plusSeconds(1).truncatedTo(ChronoUnit.MICROS);
        assertFalse(close.isAfter(asOf));
        assertTrue(asOf.isBefore(close.plus(1, ChronoUnit.DAYS)));
        var price = marketPrices.priceAt(new ValuationPriceRequest("BTCUSDT", "1d", asOf));
        assertEquals(ValuationPriceEvidence.Status.QUALIFIED, price.status(), price.toString());
        assertEquals(kline.id(), price.fact().orElseThrow().id());
        assertFalse(price.fact().orElseThrow().firstAcceptedClosedAt().isAfter(asOf));
        assertFalse(price.fact().orElseThrow().committedAt().isAfter(asOf));

        PortfolioFinancialEvidence trading = new PositionFinancialQueryUseCase(
                portfolioQueries, positionQueries, new PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl), manager);
        var boundary = new TransactionTemplate(manager);
        boundary.setIsolationLevel(org.springframework.transaction.TransactionDefinition.ISOLATION_REPEATABLE_READ);
        var incomplete = boundary.execute(ignored -> trading.forValuation(ledger, position));
        assertNotNull(incomplete);
        assertFalse(incomplete.executionFactsComplete());
        assertTrue(incomplete.reasons().contains(
                PortfolioFinancialEvidence.Readiness.Reason.INCOMPLETE_EXECUTION_FACTS));
        var applied = incomplete.appliedPnL().orElseThrow();
        assertEquals(position.revision(), applied.positionRevision());
        assertEquals(ledger.revision(), applied.portfolioRevision());
        equal("50.10", applied.acquisitionCost());
        equal("30.06", applied.remainingCostBasis());
        equal("20.04", applied.releasedCostBasisToDate());
        equal("3.94", applied.appliedRealizedPnL());

        var quoteProof = new SymbolQuoteEvidence.Proof(
                UUID.nameUUIDFromBytes("b05-symbol-proof".getBytes()),
                "TEST_B05_INSTRUMENT_ISSUER", "BTCUSDT", "USDT");
        SymbolQuoteEvidence symbols = symbol -> quoteProof.symbol().equals(symbol)
                ? Optional.of(quoteProof) : Optional.empty();
        var runProof = new PortfolioRunIdentityEvidence.Proof(
                        UUID.nameUUIDFromBytes("b05-run-proof".getBytes()),
                        "TEST_B05_RUN_ISSUER", new PortfolioScope("BACKTEST", runScope),
                        runIdentity);
        PortfolioRunIdentityEvidence runs = (scope, identity) -> runProof.scope().equals(scope)
                && runProof.runIdentity().equals(identity) ? Optional.of(runProof) : Optional.empty();
        assertTrue(symbols.preAttestedQuote("ETHUSDT").isEmpty());
        assertTrue(runs.preAttestedRun(new PortfolioScope("BACKTEST", runScope),
                "another-run").isEmpty());
        var valuations = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, feeService, Set.of("TEST_B05_INDEPENDENT_FEE_ISSUER"),
                symbols, Set.of("TEST_B05_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_B05_RUN_ISSUER"), sellAudit,
                new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        Instant pendingAsOf = asOf.minusMillis(100);
        var pendingRequest = new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1d", pendingAsOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var pending = valuations.assess(pendingRequest);
        assertEquals(PortfolioValuationResult.Status.UNAVAILABLE,
                pending.financialReadiness().status());
        assertEquals(PortfolioValuationResult.Status.READY,
                pending.marketValuationReadiness().status(), pending.toString());
        assertTrue(pending.financialReadiness().reasons().contains(
                PortfolioValuationResult.Reason.INCOMPLETE_EXECUTION_FACTS));
        equal("3.94", pending.realizedPnL());
        assertNull(pending.unrealizedPnL());
        assertNull(pending.totalPnL());
        assertNull(pending.equity());
        var pendingRate = valuations.ratesBySnapshotId(pendingRequest.snapshotId()).orElseThrow()
                .positions().getFirst();
        assertEquals(com.qsp.portfolio.api.PositionNetProfitRateEvidence.Kind.UNAVAILABLE,
                pendingRate.kind());
        assertNull(pendingRate.netProfitRate());
        assertTrue(pendingRate.reasons().contains(
                PortfolioValuationResult.Reason.INCOMPLETE_EXECUTION_FACTS));
        var pendingAdapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries,
                positionQueries, new JooqActivePositionExitFacts(dsl, portfolioQueries,
                        positionQueries, valuations));
        var pendingContext = boundary.execute(ignored -> pendingAdapter.load(
                position.strategyVersionId(), "BTCUSDT", "1d", pendingAsOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"));
        assertNotNull(pendingContext);
        assertEquals(1, pendingContext.orElseThrow().positions().size());
        assertFalse(pendingContext.orElseThrow().positions().getFirst().exitProfit().qualified());
        assertEquals(com.qsp.strategy.domain.decision.ReasonCode.PNL_NOT_READY,
                pendingContext.orElseThrow().positions().getFirst().exitProfit().unavailablePrimary());
        assertEquals(java.util.List.of(com.qsp.strategy.domain.decision.ReasonCode.AUTHORITY_NOT_READY,
                        com.qsp.strategy.domain.decision.ReasonCode.MARKET_VALUATION_NOT_READY),
                pendingContext.orElseThrow().positions().getFirst().exitProfit().unavailableSecondary());
        assertEquals(java.util.List.of("INCOMPLETE_EXECUTION_FACTS", "PENDING_MARKET_VALUATION"),
                pendingContext.orElseThrow().positions().getFirst().exitProfit().sourceReasons());

        Order submitting = observed(exit, OrderStatus.SUBMITTING, "0", "0", T.plusSeconds(221),
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE);
        Order submitted = observed(submitting, OrderStatus.SUBMITTED, "0", "0", T.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE);
        Order partial = observed(submitted, OrderStatus.PARTIALLY_FILLED, "0.4", "24",
                T.plusSeconds(223), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        Order cancelled = observed(partial, OrderStatus.CANCELLED, "0.4", "24",
                T.plusSeconds(225), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var finalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(230), manager, FillApplicationStageObserver.none());
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                finalizer.finalizeExitOrder(cancelled.orderId()).status());
        var finalPosition = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        var finalLedger = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        assertEquals("OPEN", finalPosition.state());
        var finalActual = boundary.execute(ignored -> trading.forValuation(finalLedger, finalPosition));
        assertNotNull(finalActual);
        assertTrue(finalActual.executionFactsComplete(), finalActual.toString());
        assertTrue(finalActual.reasons().isEmpty());
        assertEquals(finalPosition.revision(), finalActual.appliedPnL().orElseThrow().positionRevision());
        assertEquals(finalLedger.revision(), finalActual.appliedPnL().orElseThrow().portfolioRevision());
        equal("3.94", finalActual.appliedPnL().orElseThrow().appliedRealizedPnL());

        var readyRequest = new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1d", asOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var ready = valuations.assess(readyRequest);
        assertEquals(PortfolioValuationResult.Status.READY,
                ready.financialReadiness().status(), ready.toString());
        assertEquals(PortfolioValuationResult.Status.READY,
                ready.marketValuationReadiness().status(), ready.toString());
        assertEquals(PortfolioValuationResult.Status.READY,
                ready.portfolioAggregationReadiness().status(), ready.toString());
        assertTrue(ready.tradeAuditReasons().isEmpty(), ready.toString());
        assertEquals(1, ready.completeMemberCount());
        assertEquals(finalPosition, ready.positions().getFirst().ledgerPosition());
        assertEquals(finalActual.appliedPnL().orElseThrow(),
                ready.positions().getFirst().appliedFinancialPnL());
        assertEquals(price.fact().orElseThrow(), ready.positions().getFirst().marketFact());
        assertEquals(terms.snapshotId(), ready.positions().getFirst().feeFact().snapshotId());
        assertEquals(price.fact().orElseThrow(),
                ready.positions().getFirst().feeFact().marketPriceFact());
        equal("48", ready.positions().getFirst().estimatedGrossSellValue());
        equal("0.06000", ready.positions().getFirst().estimatedExitFeeQuote());
        equal("47.94000", ready.positions().getFirst().estimatedNetExitIncome());
        equal("17.88000", ready.unrealizedPnL());
        equal("3.94", ready.realizedPnL());
        equal("21.82000", ready.totalPnL());
        var rate = valuations.ratesBySnapshotId(readyRequest.snapshotId()).orElseThrow()
                .positions().getFirst();
        assertEquals(com.qsp.portfolio.api.PositionNetProfitRateEvidence.Kind
                .CURRENT_ESTIMATED_FULL_POSITION, rate.kind());
        equal("50.10", rate.originalAcquisitionCost());
        equal("21.82", rate.netProfit());
        // B01 red-first: a genuine APPLIED BUY/partial SELL must reach Strategy through V022.
        var adapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries, positionQueries,
                new JooqActivePositionExitFacts(dsl, portfolioQueries, positionQueries, valuations));
        var strategyContext = boundary.execute(ignored -> adapter.load(position.strategyVersionId(),
                "BTCUSDT", "1d", asOf, com.qsp.strategy.domain.context.ExecutionMode.BACKTEST,
                runScope, "FIXED_PROFIT"));
        assertTrue(strategyContext.isPresent(), "qualified active Position must reach Strategy");
        assertEquals(1, strategyContext.orElseThrow().positions().size());
        var activeTarget = strategyContext.orElseThrow().positions().getFirst();
        assertTrue(activeTarget.exitProfit().qualified());
        equal("50.10", activeTarget.exitProfit().originalCost());
        equal("21.82", activeTarget.exitProfit().fullNetProfit());
        assertEquals(readyRequest.snapshotId(), activeTarget.exitProfit().sourceIdentity().snapshotId());
        assertEquals(com.qsp.strategy.domain.decision.DecisionType.SELL,
                new com.qsp.strategy.domain.runtime.FixedProfitExitPolicy().evaluate(activeTarget,
                        com.qsp.strategy.domain.signal.SignalEdge.NONE,
                        new com.qsp.strategy.domain.version.ExitDefinition.FixedProfit(d("0.4")))
                        .decisionType());
        assertEquals(com.qsp.strategy.domain.decision.DecisionType.HOLD,
                new com.qsp.strategy.domain.runtime.FixedProfitExitPolicy().evaluate(activeTarget,
                        com.qsp.strategy.domain.signal.SignalEdge.NONE,
                        new com.qsp.strategy.domain.version.ExitDefinition.FixedProfit(d("0.5")))
                        .decisionType());
        assertEquals(com.qsp.strategy.domain.decision.DecisionType.SELL,
                new com.qsp.strategy.domain.runtime.SignalAndProfitExitPolicy().evaluate(activeTarget,
                        com.qsp.strategy.domain.signal.SignalEdge.SELL_CANDIDATE,
                        new com.qsp.strategy.domain.version.ExitDefinition.SignalAndProfit(d("0.4")))
                        .decisionType());
        assertEquals(com.qsp.strategy.domain.decision.DecisionType.HOLD,
                new com.qsp.strategy.domain.runtime.SignalAndProfitExitPolicy().evaluate(activeTarget,
                        com.qsp.strategy.domain.signal.SignalEdge.NONE,
                        new com.qsp.strategy.domain.version.ExitDefinition.SignalAndProfit(d("0.4")))
                        .decisionType());
        var recaptureRequest = new PortfolioValuationRequest(UUID.randomUUID(),
                entry.portfolioId(), "BACKTEST", runScope, runIdentity, "1d", asOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        valuations.assess(recaptureRequest);
        var equivalentCapture = boundary.execute(ignored -> adapter.load(position.strategyVersionId(),
                "BTCUSDT", "1d", asOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"))
                .orElseThrow().positions().getFirst().exitProfit();
        assertTrue(equivalentCapture.qualified());
        assertEquals(activeTarget.exitProfit().sourceHash(), equivalentCapture.sourceHash());
        assertEquals(readyRequest.snapshotId(), equivalentCapture.sourceIdentity().snapshotId(),
                "a second capture cannot mint a new business event identity");
        var noFeeAuthority = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, feeService, Set.of(), symbols,
                Set.of("TEST_B05_INSTRUMENT_ISSUER"), runs, Set.of("TEST_B05_RUN_ISSUER"),
                sellAudit, new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        Instant feeAsOf = asOf.plusSeconds(1);
        var feeRequest = new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                "BACKTEST", runScope, runIdentity, "1d", feeAsOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        noFeeAuthority.assess(feeRequest);
        var feeAdapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries,
                positionQueries, new JooqActivePositionExitFacts(dsl, portfolioQueries,
                        positionQueries, noFeeAuthority));
        var feeInput = boundary.execute(ignored -> feeAdapter.load(position.strategyVersionId(),
                "BTCUSDT", "1d", feeAsOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"))
                .orElseThrow().positions().getFirst().exitProfit();
        assertFalse(feeInput.qualified());
        // W07 also reports missing unrealized PnL as pending Market when its fee estimate is absent.
        assertEquals(com.qsp.strategy.domain.decision.ReasonCode.PNL_NOT_READY,
                feeInput.unavailablePrimary());
        assertEquals(java.util.List.of(com.qsp.strategy.domain.decision.ReasonCode.FEE_VALUATION_PENDING,
                        com.qsp.strategy.domain.decision.ReasonCode.MARKET_VALUATION_NOT_READY),
                feeInput.unavailableSecondary());
        assertEquals(java.util.List.of("PENDING_EXIT_FEE_ESTIMATE", "PENDING_MARKET_VALUATION"),
                feeInput.sourceReasons());

        MarketValuationPriceQueryService unavailableMarket = request ->
                ValuationPriceEvidence.unavailable(request, ValuationPriceEvidence.Reason.NO_ELIGIBLE_CLOSED);
        var missingMarket = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, unavailableMarket, feeService, Set.of("TEST_B05_INDEPENDENT_FEE_ISSUER"),
                symbols, Set.of("TEST_B05_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_B05_RUN_ISSUER"), sellAudit,
                new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        Instant marketAsOf = asOf.plusSeconds(2);
        missingMarket.assess(new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                "BACKTEST", runScope, runIdentity, "1d", marketAsOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var marketAdapter = new PersistedStrategyPortfolioContextProvider(portfolioQueries,
                positionQueries, new JooqActivePositionExitFacts(dsl, portfolioQueries,
                        positionQueries, missingMarket));
        var multi = boundary.execute(ignored -> marketAdapter.load(position.strategyVersionId(),
                "BTCUSDT", "1d", marketAsOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"))
                .orElseThrow().positions().getFirst().exitProfit();
        assertEquals(com.qsp.strategy.domain.decision.ReasonCode.PNL_NOT_READY,
                multi.unavailablePrimary());
        assertEquals(java.util.List.of(com.qsp.strategy.domain.decision.ReasonCode.FEE_VALUATION_PENDING,
                        com.qsp.strategy.domain.decision.ReasonCode.MARKET_VALUATION_NOT_READY),
                multi.unavailableSecondary());
        assertEquals(java.util.List.of("PENDING_EXIT_FEE_ESTIMATE", "PENDING_MARKET_VALUATION"),
                multi.sourceReasons());

        var missingRun = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, feeService, Set.of("TEST_B05_INDEPENDENT_FEE_ISSUER"),
                symbols, Set.of("TEST_B05_INSTRUMENT_ISSUER"), runs, Set.of(), sellAudit,
                new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        Instant runAsOf = asOf.plusSeconds(3);
        missingRun.assess(new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                "BACKTEST", runScope, runIdentity, "1d", runAsOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var runInput = boundary.execute(ignored -> new PersistedStrategyPortfolioContextProvider(
                portfolioQueries, positionQueries, new JooqActivePositionExitFacts(dsl,
                        portfolioQueries, positionQueries, missingRun)).load(position.strategyVersionId(),
                "BTCUSDT", "1d", runAsOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"))
                .orElseThrow().positions().getFirst().exitProfit();
        assertFalse(runInput.qualified());
        assertEquals(com.qsp.strategy.domain.decision.ReasonCode.AUTHORITY_NOT_READY,
                runInput.unavailablePrimary());
        assertEquals(java.util.List.of("PENDING_AUTHORITY"), runInput.sourceReasons());

        SymbolQuoteEvidence missingQuote = symbol -> Optional.empty();
        var noQuoteAuthority = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices, feeService, Set.of("TEST_B05_INDEPENDENT_FEE_ISSUER"),
                missingQuote, Set.of("TEST_B05_INSTRUMENT_ISSUER"), runs,
                Set.of("TEST_B05_RUN_ISSUER"), sellAudit,
                new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        Instant quoteAsOf = asOf.plusSeconds(4);
        noQuoteAuthority.assess(new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                "BACKTEST", runScope, runIdentity, "1d", quoteAsOf,
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY));
        var quoteInput = boundary.execute(ignored -> new PersistedStrategyPortfolioContextProvider(
                portfolioQueries, positionQueries, new JooqActivePositionExitFacts(dsl,
                        portfolioQueries, positionQueries, noQuoteAuthority)).load(position.strategyVersionId(),
                "BTCUSDT", "1d", quoteAsOf,
                com.qsp.strategy.domain.context.ExecutionMode.BACKTEST, runScope, "FIXED_PROFIT"))
                .orElseThrow().positions().getFirst().exitProfit();
        assertFalse(quoteInput.qualified());
        assertEquals(com.qsp.strategy.domain.decision.ReasonCode.PNL_NOT_READY,
                quoteInput.unavailablePrimary());
        assertTrue(quoteInput.unavailableSecondary().contains(
                com.qsp.strategy.domain.decision.ReasonCode.QUOTE_PROOF_NOT_READY));
        assertTrue(quoteInput.sourceReasons().contains("CURRENCY_PROOF_UNAVAILABLE"));
        assertEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy
                .rate(d("21.82"), d("50.10")).compareTo(rate.netProfitRate()));
        assertNotEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy
                .rate(d("17.88"), d("30.06")).compareTo(rate.netProfitRate()));
        assertNotEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy
                .rate(d("3.94"), d("20.04")).compareTo(rate.netProfitRate()));
        var storedRate = dsl.fetchOne("SELECT original_acquisition_cost, net_profit, "
                        + "net_profit_rate FROM position_net_profit_rate_amount "
                        + "WHERE snapshot_id = ? AND position_id = ?",
                readyRequest.snapshotId(), finalPosition.positionId());
        equal("50.10", storedRate.get("original_acquisition_cost", BigDecimal.class));
        equal("21.82", storedRate.get("net_profit", BigDecimal.class));
        assertEquals(0, rate.netProfitRate().compareTo(
                storedRate.get("net_profit_rate", BigDecimal.class)));
        equal("1003.94", ready.costBasisCapital());
        equal("1021.82000", ready.equity());
        assertEquals(com.qsp.portfolio.domain.CapitalUtilization.of(d("30.06"), d("1003.94"))
                .ratio().orElseThrow(), ready.capitalUtilization());
        equal("0", finalLedger.frozenCapital());
        equal("30.06", finalLedger.positionCapital());
        equal("1003.94", finalLedger.availableCapital().add(finalLedger.frozenCapital())
                .add(finalLedger.positionCapital()));
        assertEquals(ready, new JooqPortfolioValuationSnapshotStore(dsl)
                .byId(readyRequest.snapshotId()).orElseThrow());
        assertEquals(1, dsl.fetchCount(com.qsp.infrastructure.jooq.generated.tables.PortfolioValuationEvidence
                .PORTFOLIO_VALUATION_EVIDENCE,
                com.qsp.infrastructure.jooq.generated.tables.PortfolioValuationEvidence
                        .PORTFOLIO_VALUATION_EVIDENCE.SNAPSHOT_ID.eq(readyRequest.snapshotId())));
        assertEquals(finalPosition, positionQueries.byPositionId(entry.positionId()).orElseThrow());
        assertEquals(finalLedger, portfolioQueries.byId(entry.portfolioId()).orElseThrow());
        assertEquals(2, dsl.fetchCount(FILL_FINANCIAL_APPLICATION));
    }

    @Test void prospectiveFeeDifferentFromAppliedFillFeeCannotChangeRealizedPnL() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "fee-boundary-buy", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "fee-boundary-sell", "0.4", "60", quoteFee("0.02"),
                T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        equal("0.02", sell.fee().quoteValue());
        var before = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("3.98", before.realizedPnL());
        var portfolioBefore = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        equal("3.98", portfolioBefore.realizedPnL());

        BigDecimal prospective = ExitFeeEstimationPolicy.estimateQuoteFee(
                sell.quoteAmount(), new BigDecimal("0.00125"));
        equal("0.03", prospective);
        assertNotEquals(0, prospective.compareTo(sell.fee().quoteValue()));
        equal("3.98", positionQueries.byPositionId(entry.positionId()).orElseThrow().realizedPnL());
        equal("3.98", portfolioQueries.byId(entry.portfolioId()).orElseThrow().realizedPnL());
        assertEquals(FillFinancialApplicationResult.Status.ALREADY_APPLIED,
                later.apply(sell.fillId()).status());
        equal("3.98", positionQueries.byPositionId(entry.positionId()).orElseThrow().realizedPnL());
    }

    @Test void realAppliedTerminalPositionsHaveActualFullRateWithoutMarketOrEstimatedFee() {
        assertRealClosedRate("60", "9.88");
        assertRealClosedRate("40", "-10.12");
        assertRealClosedRate("50.12", "0");
    }

    @Test void realAppliedTerminalRateSurvivesIndependentLegacyAuditCoverageResponse() {
        assertRealClosedRate("60", "9.88", true);
    }

    private void assertRealClosedRate(String exitPrice, String expectedProfit) {
        assertRealClosedRate(exitPrice, expectedProfit, false);
    }

    private void assertRealClosedRate(String exitPrice, String expectedProfit,
            boolean legacyAuditCoverage) {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "q0-buy-" + exitPrice, "1", "50", quoteFee("0.10"),
                T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order ack = acknowledged(entry);
        Order filled = observed(ack, OrderStatus.FILLED, "1", "50", T.plusSeconds(5),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED,
                service().finalizeEntryOrder(filled.orderId()).status());

        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "q0-sell-" + exitPrice, "1", exitPrice,
                quoteFee("0.02"), T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        Order submitting = observed(exit, OrderStatus.SUBMITTING, "0", "0", T.plusSeconds(221),
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE);
        Order submitted = observed(submitting, OrderStatus.SUBMITTED, "0", "0", T.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE);
        observed(submitted, OrderStatus.FILLED, "1", exitPrice,
                T.plusSeconds(223), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        var ledger = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        assertEquals("CLOSED", position.state());
        equal("0", position.remainingQuantity());
        equal("0", position.remainingCostBasis());
        equal(expectedProfit, position.realizedPnL());
        equal(expectedProfit, ledger.realizedPnL());
        var trading = new PositionFinancialQueryUseCase(portfolioQueries, positionQueries,
                new PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl), manager);
        SellTradeAuditQueries audit = legacyAuditCoverage ? new SellTradeAuditQueries() {
            @Override public Coverage coverage(UUID portfolioId, String mode, String scope,
                    UUID after, int limit) {
                var actual = sellAudit.coverage(portfolioId, mode, scope, after, limit);
                assertEquals(1, actual.proven());
                return new Coverage(2, 1, 1, java.util.List.of(
                        new Entry(UUID.randomUUID(), "UNPROVEN_LEGACY",
                                "independent historical audit coverage unavailable")), null, false);
            }
            @Override public Optional<TradeRecordView> byFill(UUID portfolioId, String mode,
                    String scope, UUID fillId) {
                return sellAudit.byFill(portfolioId, mode, scope, fillId);
            }
        } : sellAudit;
        var valuation = new PortfolioValuationUseCase(portfolioQueries, positionQueries,
                trading, marketPrices,
                q -> ExitFeeEstimateResult.pending(
                        ExitFeeEstimateResult.Reason.SOURCE_AUTHORITY_UNAVAILABLE),
                Set.of(), symbol -> Optional.empty(), Set.of(),
                (scope, identity) -> Optional.empty(), Set.of(), audit,
                new JooqPortfolioValuationSnapshotStore(dsl),
                () -> Instant.now().truncatedTo(ChronoUnit.MICROS), manager);
        var request = new PortfolioValuationRequest(UUID.randomUUID(), entry.portfolioId(),
                "BACKTEST", "run:" + entry.portfolioId(), "unproved-run", "1d",
                Instant.now().truncatedTo(ChronoUnit.MICROS),
                PortfolioValuationRequest.Kind.CURRENT_LEDGER_AT_MARKET_BOUNDARY);
        var snapshot = valuation.assess(request);
        if (legacyAuditCoverage) {
            assertEquals(java.util.List.of(PortfolioValuationResult.Reason.UNPROVEN_LEGACY),
                    snapshot.tradeAuditReasons());
            assertEquals(snapshot.tradeAuditReasons(), valuation.bySnapshotId(
                    request.snapshotId()).orElseThrow().tradeAuditReasons());
        }
        var rate = valuation.ratesBySnapshotId(request.snapshotId()).orElseThrow()
                .positions().getFirst();
        assertEquals(com.qsp.portfolio.api.PositionNetProfitRateEvidence.Kind.FULL_ACTUAL_CLOSED,
                rate.kind(), rate.toString());
        equal("50.10", rate.originalAcquisitionCost());
        equal(expectedProfit, rate.netProfit());
        assertEquals(0, com.qsp.portfolio.domain.ReturnMathPolicy.rate(d(expectedProfit),
                d("50.10")).compareTo(rate.netProfitRate()));
        assertEquals(com.qsp.portfolio.domain.ReturnMathPolicy.ID, rate.returnPolicyId());
        assertNull(rate.marketFact());
        assertNull(rate.feeFact());
        assertNull(rate.runProof());
        assertEquals(position.revision(), rate.appliedFinancialPnL().positionRevision());
        assertEquals(ledger.revision(), rate.appliedFinancialPnL().portfolioRevision());
        var storedRate = dsl.fetchOne("SELECT original_acquisition_cost, net_profit, "
                        + "net_profit_rate FROM position_net_profit_rate_amount "
                        + "WHERE snapshot_id = ? AND position_id = ?",
                request.snapshotId(), position.positionId());
        equal("50.10", storedRate.get("original_acquisition_cost", BigDecimal.class));
        equal(expectedProfit, storedRate.get("net_profit", BigDecimal.class));
        assertEquals(0, rate.netProfitRate().compareTo(
                storedRate.get("net_profit_rate", BigDecimal.class)));
        assertEquals(snapshot, valuation.bySnapshotId(request.snapshotId()).orElseThrow());
        assertEquals(rate, new JooqPortfolioValuationSnapshotStore(dsl)
                .ratesById(request.snapshotId()).orElseThrow().positions().getFirst());
    }

    @Test void readOnlyPnLUsesAppliedW06FactsAndSeparatesExecutionCompleteness() {
        Order entry = entryOrder("1");
        Fill buyA = fill(entry, "read-buy-a", "0.5", "50", quoteFee("0.05"), T.plusSeconds(1));
        Fill buyB = fill(entry, "read-buy-b", "0.5", "50", quoteFee("0.05"), T.plusSeconds(2));
        var apply = service();
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, apply.apply(buyA.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, apply.apply(buyB.fillId()).status());
        var first = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        equal("50.1", first.appliedPnL().orElseThrow().acquisitionCost());
        equal("50.1", first.appliedPnL().orElseThrow().remainingCostBasis());
        equal("0", first.appliedPnL().orElseThrow().appliedRealizedPnL());
        assertFalse(first.ready());
        assertEquals(java.util.Set.of(Reason.INCOMPLETE_EXECUTION_FACTS), first.reasons());
        Order ack = acknowledged(entry);
        Order filled = observed(ack, OrderStatus.FILLED, "1", "50", T.plusSeconds(5),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED,
                apply.finalizeEntryOrder(filled.orderId()).status());
        assertTrue(financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow().ready());

        Order exit = exitOrder(entry);
        Fill sellA = fill(exit, "read-sell-a", "0.4", "60", quoteFee("0.02"), T.plusSeconds(211));
        Fill sellB = fill(exit, "read-sell-b", "0.6", "40", quoteFee("0"), T.plusSeconds(212));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sellA.fillId()).status());
        var partial = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        equal("30.06", partial.appliedPnL().orElseThrow().remainingCostBasis());
        equal("20.04", partial.appliedPnL().orElseThrow().releasedCostBasisToDate());
        equal("3.94", partial.appliedPnL().orElseThrow().appliedRealizedPnL());
        assertEquals(java.util.Set.of(Reason.INCOMPLETE_EXECUTION_FACTS), partial.reasons());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sellB.fillId()).status());
        var closed = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        equal("0", closed.appliedPnL().orElseThrow().remainingCostBasis());
        equal("-2.12", closed.appliedPnL().orElseThrow().appliedRealizedPnL());
        assertFalse(closed.ready());
        Order exitSubmitting = observed(exit, OrderStatus.SUBMITTING, "0", "0",
                T.plusSeconds(213), OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE,
                ReconciliationReason.NONE);
        Order exitAck = observed(exitSubmitting, OrderStatus.SUBMITTED, "0", "0",
                T.plusSeconds(214), OrderObservation.Provenance.EXTERNAL_ACK,
                ReconciliationReason.NONE);
        observed(exitAck, OrderStatus.FILLED, "1", "48", T.plusSeconds(230),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        var complete = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        assertTrue(complete.ready());
        assertEquals(complete, financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow());
        assertEquals(complete, new PositionFinancialQueryUseCase(portfolioQueries, positionQueries,
                new com.qsp.portfolio.application.PositionPnLInterpretationUseCase(),
                new JooqPositionFinancialEvidenceStore(dsl), manager)
                .byPosition(entry.portfolioId(), entry.positionId()).orElseThrow());
        assertTrue(financialQueries.byPosition(UUID.randomUUID(), entry.positionId()).isEmpty());
    }

    @Test void readOnlyReadinessRetainsConcurrentFeeAndAuthorityReasons() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "read-entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill pending = fill(exit, "read-pending", "0.2", "60",
                pendingFee("BNB", "0.01"), T.plusSeconds(211));
        Fill unavailable = fill(exit, "read-unavailable", "0.2", "60",
                new FeeFact(d("0.01"), "BNB", "USDT", null,
                        FeeConversionStatus.UNAVAILABLE, null, null, null), T.plusSeconds(212));
        Fill baseFee = fill(exit, "read-base-fee", "0.2", "60",
                convertedFee("BTC", "0.001", "60", T.plusSeconds(212)), T.plusSeconds(213));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION,
                later.apply(pending.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION,
                later.apply(unavailable.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_AUTHORITY,
                later.apply(baseFee.fillId()).status());
        var read = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        equal("0", read.appliedPnL().orElseThrow().appliedRealizedPnL());
        assertFalse(read.ready());
        assertEquals(java.util.Set.of(Reason.PENDING_FEE_VALUATION, Reason.PENDING_AUTHORITY,
                Reason.INCOMPLETE_EXECUTION_FACTS), read.reasons());
        assertEquals(read, financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow());
    }

    @Test void lateAppliedFillDoesNotClearPersistedOrderMismatch() {
        Order entry = entryOrder("1");
        Fill first = fill(entry, "mismatch-first", "0.5", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(first.fillId()).status());
        Order acknowledged = acknowledged(entry);
        Order observedFilled = observed(acknowledged, OrderStatus.FILLED, "1", "50",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var observations = new ExecutionObservationApplicationService(orders, requests, intents, manager);
        Order mismatch = observations.observeIncompleteLocalCoverage(observedFilled.orderId(),
                observedFilled.revision(), d("0.5"), d("25"), T.plusSeconds(6));
        assertEquals(ReconciliationStatus.MISMATCH, mismatch.reconciliationStatus());
        assertEquals(ReconciliationReason.LOCAL_FILL_INCOMPLETE, mismatch.reconciliationReason());

        Fill late = fill(entry, "mismatch-late", "0.5", "50", quoteFee("0"), T.plusSeconds(7));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(late.fillId()).status());
        equal("1", applications.localOrderTotals(entry.orderId()).orElseThrow().quantity());
        equal("50", applications.localOrderTotals(entry.orderId()).orElseThrow().quote());
        var read = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        assertFalse(read.ready());
        assertFalse(read.executionFactsComplete());
        assertEquals(java.util.Set.of(Reason.INCOMPLETE_EXECUTION_FACTS), read.reasons());
        equal("50", read.appliedPnL().orElseThrow().acquisitionCost());
        assertEquals(mismatch, orders.byId(entry.orderId()).orElseThrow());
        assertEquals(read, financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow());
    }

    @Test void appliedSellRejectsFeeEvidenceBoundToAnotherFill() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "binding-buy", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "binding-sell", "0.2", "60",
                pendingFee("BNB", "0.01"), T.plusSeconds(211));
        Fill other = fill(exit, "binding-other", "0.2", "60",
                pendingFee("BNB", "0.02"), T.plusSeconds(212));
        var otherEvidence = new FeeValuationEvidence(UUID.randomUUID(), other.fillId(),
                "fixture-ledger", "BACKTEST_FIXTURE", "binding-other-evidence",
                d("0.02"), "BNB", "USDT", FeeConversionStatus.CONVERTED,
                d("100"), d("2"), "historical-fixture", T.plusSeconds(212),
                T.plusSeconds(212), T.plusSeconds(220), null);
        assertEquals(otherEvidence, service(authorized(otherEvidence), FillApplicationStageObserver.none())
                .recordFeeEvidence(otherEvidence));
        var at = java.time.OffsetDateTime.ofInstant(T.plusSeconds(230), java.time.ZoneOffset.UTC);
        // V017 also requires the same-transaction immutable allocation/TradeRecord pair.
        assertThrows(org.jooq.exception.DataAccessException.class, () ->
                dsl.insertInto(FILL_FINANCIAL_APPLICATION)
                .set(FILL_FINANCIAL_APPLICATION.FILL_ID, sell.fillId())
                .set(FILL_FINANCIAL_APPLICATION.ORDER_ID, sell.orderId())
                .set(FILL_FINANCIAL_APPLICATION.PORTFOLIO_ID, sell.portfolioId())
                .set(FILL_FINANCIAL_APPLICATION.POSITION_ID, sell.positionId())
                .set(FILL_FINANCIAL_APPLICATION.STATE, "APPLIED")
                .set(FILL_FINANCIAL_APPLICATION.FEE_EVIDENCE_ID, otherEvidence.evidenceId())
                .set(FILL_FINANCIAL_APPLICATION.APPLIED_AT, at)
                .set(FILL_FINANCIAL_APPLICATION.UPDATED_AT, at).execute());
        assertEquals(0, dsl.fetchCount(FILL_FINANCIAL_APPLICATION,
                FILL_FINANCIAL_APPLICATION.FILL_ID.eq(sell.fillId())));
        assertDoesNotThrow(() -> financialQueries.byPosition(entry.portfolioId(), entry.positionId()));
    }

    @Test void concurrentReadNeverCombinesUncommittedPositionAndFillApplication() throws Exception {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "consistent-buy", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "consistent-sell", "0.4", "60", quoteFee("0"), T.plusSeconds(211));
        var reached = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var paused = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, stage -> {
            if (stage == FillApplicationStageObserver.Stage.PORTFOLIO_SETTLED) {
                reached.countDown();
                try { release.await(); }
                catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(interrupted);
                }
            }
        });
        try (var pool = Executors.newSingleThreadExecutor()) {
            var pending = pool.submit(() -> paused.apply(sell.fillId()));
            assertTrue(reached.await(10, java.util.concurrent.TimeUnit.SECONDS));
            try {
                var beforeCommit = financialQueries.byPosition(entry.portfolioId(),
                        entry.positionId()).orElseThrow();
                equal("50", beforeCommit.appliedPnL().orElseThrow().remainingCostBasis());
                equal("0", beforeCommit.appliedPnL().orElseThrow().appliedRealizedPnL());
                assertTrue(beforeCommit.reasons().contains(Reason.INCOMPLETE_EXECUTION_FACTS));
            } finally {
                release.countDown();
            }
            assertEquals(FillFinancialApplicationResult.Status.APPLIED,
                    pending.get(10, java.util.concurrent.TimeUnit.SECONDS).status());
        }
        var afterCommit = financialQueries.byPosition(entry.portfolioId(), entry.positionId())
                .orElseThrow();
        equal("30", afterCommit.appliedPnL().orElseThrow().remainingCostBasis());
        equal("4", afterCommit.appliedPnL().orElseThrow().appliedRealizedPnL());
    }

    @Test void concurrentReplayRestartAndDistinctBuysKeepOneEconomicEffectPerFill() throws Exception {
        assertEquals(23, postgresMigrationsExecuted());
        Order order = entryOrder();
        Fill first = fill(order, "buy-1", "0.5", "50", quoteFee("0.05"), T.plusSeconds(1));
        var service = service();
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<FillFinancialApplicationResult>>();
            for (int n = 0; n < 120; n++) tasks.add(pool.submit(() -> {
                gate.await(); return service.apply(first.fillId());
            }));
            gate.countDown();
            long applied = 0;
            for (var task : tasks) if (task.get().status() == FillFinancialApplicationResult.Status.APPLIED) applied++;
            assertEquals(1, applied);
        }
        assertEquals(FillFinancialApplicationResult.Status.ALREADY_APPLIED,
                service().apply(first.fillId()).status());
        var p1 = positionQueries.byPositionId(order.positionId()).orElseThrow();
        equal("0.5", p1.acquiredQuantity()); equal("25.05", p1.acquisitionCost());
        equal("50", p1.averageEntryPrice());
        Fill second = fill(order, "buy-2", "0.5", "60", quoteFee("0"), T.plusSeconds(2));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service.apply(second.fillId()).status());
        var p2 = positionQueries.byPositionId(order.positionId()).orElseThrow();
        equal("1", p2.remainingQuantity()); equal("55.05", p2.remainingCostBasis());
        equal("55", p2.averageEntryPrice());
        var capital = portfolioQueries.byId(order.portfolioId()).orElseThrow();
        equal("900", capital.availableCapital()); equal("44.95", capital.frozenCapital());
        equal("55.05", capital.positionCapital());
        equal("1000", capital.availableCapital().add(capital.frozenCapital()).add(capital.positionCapital()));
        equal("1", applications.localOrderTotals(order.orderId()).orElseThrow().quantity());
        assertEquals(2, applications.localOrderTotals(order.orderId()).orElseThrow().fillCount());
        equal("1", dsl.selectFrom(POSITION_GROSS_BUY_TOTALS)
                .where(POSITION_GROSS_BUY_TOTALS.POSITION_ID.eq(order.positionId()))
                .fetchOne().getGrossTradedBuyBaseQuantity());
        assertEquals(OrderStatus.CREATED, orders.byId(order.orderId()).orElseThrow().status());
    }

    @Test void partialAndFinalSellUseRealResidualCostAndPermitLoss() {
        Order entry = entryOrder();
        Fill buy = fill(entry, "entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill a = fill(exit, "exit-a", "0.4", "40", quoteFee("0.02"), T.plusSeconds(211));
        Fill b = fill(exit, "exit-b", "0.6", "50", quoteFee("0"), T.plusSeconds(212));
        // Advance the controlled business clock past both later Fill receipts.
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents, applications,
                settlement, entryFinalizations, authority, () -> T.plusSeconds(220),
                manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(a.fillId()).status());
        var partial = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        assertEquals("PENDING_EXIT", partial.state());
        equal("0.6", partial.remainingQuantity()); equal("30", partial.remainingCostBasis());
        equal("-4.02", partial.realizedPnL());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(b.fillId()).status());
        var closed = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        assertEquals("CLOSED", closed.state()); equal("0", closed.remainingQuantity());
        equal("0", closed.remainingCostBasis()); equal("-4.02", closed.realizedPnL());
        var capital = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        equal("995.98", capital.availableCapital().add(capital.frozenCapital()).add(capital.positionCapital()));
        equal("-4.02", capital.realizedPnL());
        var aEvidence = dsl.selectFrom(SELL_ALLOCATION_EVIDENCE)
                .where(SELL_ALLOCATION_EVIDENCE.FILL_ID.eq(a.fillId())).fetchSingle();
        var bEvidence = dsl.selectFrom(SELL_ALLOCATION_EVIDENCE)
                .where(SELL_ALLOCATION_EVIDENCE.FILL_ID.eq(b.fillId())).fetchSingle();
        equal("20", aEvidence.getReleasedCostBasis());
        equal("15.98", aEvidence.getNetSellIncome());
        equal("-4.02", aEvidence.getRealizedPnl());
        equal("30", bEvidence.getReleasedCostBasis());
        equal("0", bEvidence.getRealizedPnl());
        assertEquals(aEvidence.getPositionAfterRevision(), bEvidence.getPositionBeforeRevision());
        assertEquals(aEvidence.getPortfolioAfterRevision(), bEvidence.getPortfolioBeforeRevision());
        assertEquals(T.plusSeconds(1), aEvidence.getOpenedAt().toInstant());
        assertEquals(T.plusSeconds(211), aEvidence.getExitExecutedAt().toInstant());
        assertEquals(210_000_000L, aEvidence.getHoldingDurationMicros());
        var aTrade = dsl.selectFrom(TRADE_RECORD).where(TRADE_RECORD.FILL_ID.eq(a.fillId()))
                .fetchSingle();
        equal("-4.02", aTrade.getRealizedPnl());
        equal("-0.201", aTrade.getRealizedProfitRate());
        assertEquals("QSP-05F-v1.2-RETURN-1", aTrade.getReturnPolicyId());
        var auditView = sellAudit.byFill(entry.portfolioId(), "BACKTEST",
                "run:" + entry.portfolioId(), a.fillId()).orElseThrow();
        assertEquals(a.fillId(), auditView.fillId());
        assertEquals(entry.strategyVersionId(), auditView.strategyVersionId());
        equal("50", auditView.entryCostBasis());
        equal("20", auditView.releasedCostBasis());
        equal("-4.02", auditView.realizedPnL());
        equal("-0.201", auditView.realizedProfitRate());
        assertEquals(aEvidence.getPositionBeforeRevision(), auditView.position().beforeRevision());
        assertEquals(aEvidence.getPortfolioAfterRevision(), auditView.portfolio().afterRevision());
        assertTrue(sellAudit.byFill(entry.portfolioId(), "PAPER", "paper", a.fillId()).isEmpty());
        var coverage = sellAudit.coverage(entry.portfolioId(), "BACKTEST",
                "run:" + entry.portfolioId(), null, 1);
        assertEquals(2, coverage.totalAppliedSell());
        assertEquals(2, coverage.proven());
        assertEquals(0, coverage.unprovenLegacy());
        assertTrue(coverage.completeHistoryReady());
        assertEquals(1, coverage.entries().size());
        assertNotNull(coverage.nextAfterFillId());
        var nextPage = sellAudit.coverage(entry.portfolioId(), "BACKTEST",
                "run:" + entry.portfolioId(), coverage.nextAfterFillId(), 1);
        assertEquals(1, nextPage.entries().size());
        assertNotEquals(coverage.entries().getFirst().fillId(), nextPage.entries().getFirst().fillId());
        assertEquals(0, sellAudit.coverage(entry.portfolioId(), "PAPER", "paper", null, 10)
                .totalAppliedSell());
        assertThrows(RuntimeException.class, () -> dsl.update(TRADE_RECORD)
                .set(TRADE_RECORD.REALIZED_PNL, d("0"))
                .where(TRADE_RECORD.FILL_ID.eq(a.fillId())).execute());
        assertThrows(RuntimeException.class, () -> dsl.deleteFrom(SELL_ALLOCATION_EVIDENCE)
                .where(SELL_ALLOCATION_EVIDENCE.FILL_ID.eq(a.fillId())).execute());
    }

    @Test void oneSellReplayHundredTimesAndDistinctSellsSerializeOneCostReleaseEach() throws Exception {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "sell-race-entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill first = fill(exit, "sell-race-first", "0.25", "60", quoteFee("0.1"),
                T.plusSeconds(211));
        Fill second = fill(exit, "sell-race-second", "0.25", "40", quoteFee("0"),
                T.plusSeconds(212));
        Fill third = fill(exit, "sell-race-third", "0.25", "50", quoteFee("0"),
                T.plusSeconds(213));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<FillFinancialApplicationResult>>();
            for (int n = 0; n < 100; n++) tasks.add(pool.submit(() -> {
                gate.await(); return later.apply(first.fillId());
            }));
            gate.countDown();
            long newlyApplied = 0;
            for (var task : tasks)
                if (task.get().status() == FillFinancialApplicationResult.Status.APPLIED) newlyApplied++;
            assertEquals(1, newlyApplied);
        }
        assertEquals(1, dsl.fetchCount(SELL_ALLOCATION_EVIDENCE));
        assertEquals(1, dsl.fetchCount(TRADE_RECORD));
        var replayed = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(230), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.ALREADY_APPLIED,
                replayed.apply(first.fillId()).status());
        var distinctGate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { distinctGate.await(); return replayed.apply(second.fillId()); });
            var b = pool.submit(() -> { distinctGate.await(); return replayed.apply(third.fillId()); });
            distinctGate.countDown();
            assertEquals(FillFinancialApplicationResult.Status.APPLIED, a.get().status());
            assertEquals(FillFinancialApplicationResult.Status.APPLIED, b.get().status());
        }
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("0.25", position.remainingQuantity());
        equal("12.5", position.remainingCostBasis());
        equal("-0.1", position.realizedPnL());
        assertEquals(3, dsl.fetchCount(SELL_ALLOCATION_EVIDENCE));
        assertEquals(3, dsl.fetchCount(TRADE_RECORD));
        var coverage = sellAudit.coverage(entry.portfolioId(), "BACKTEST",
                "run:" + entry.portfolioId(), null, 10);
        assertEquals(3, coverage.totalAppliedSell());
        assertEquals(3, coverage.proven());
    }

    @Test void sellAuditInsertAndPostAuditFailureRollBackWholeW06Transaction() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "audit-rollback-buy", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "audit-rollback-sell", "0.4", "60", quoteFee("0"),
                T.plusSeconds(211));
        var failingAfterAudit = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, stage -> {
            if (stage == FillApplicationStageObserver.Stage.PORTFOLIO_SETTLED)
                throw new IllegalStateException("injected after audit");
        });
        assertThrows(IllegalStateException.class, () -> failingAfterAudit.apply(sell.fillId()));
        assertEquals(0, dsl.fetchCount(SELL_ALLOCATION_EVIDENCE));
        assertEquals(0, dsl.fetchCount(TRADE_RECORD));
        assertEquals(0, dsl.fetchCount(FILL_FINANCIAL_APPLICATION,
                FILL_FINANCIAL_APPLICATION.FILL_ID.eq(sell.fillId())));
        equal("50", positionQueries.byPositionId(entry.positionId()).orElseThrow()
                .remainingCostBasis());
        dsl.execute("""
                create function reject_trade_record_test() returns trigger language plpgsql as $$
                begin raise exception 'injected before TradeRecord'; end $$
                """);
        dsl.execute("create trigger reject_trade_record_test before insert on trade_record "
                + "for each row execute function reject_trade_record_test()");
        try {
            var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                    applications, settlement, entryFinalizations, authority,
                    () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
            assertThrows(org.jooq.exception.DataAccessException.class,
                    () -> later.apply(sell.fillId()));
            assertEquals(0, dsl.fetchCount(SELL_ALLOCATION_EVIDENCE));
            assertEquals(0, dsl.fetchCount(TRADE_RECORD));
            assertEquals(0, dsl.fetchCount(FILL_FINANCIAL_APPLICATION,
                    FILL_FINANCIAL_APPLICATION.FILL_ID.eq(sell.fillId())));
            equal("50", positionQueries.byPositionId(entry.positionId()).orElseThrow()
                    .remainingCostBasis());
        } finally {
            dsl.execute("drop trigger if exists reject_trade_record_test on trade_record");
            dsl.execute("drop function if exists reject_trade_record_test()");
        }
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED,
                later.apply(sell.fillId()).status());
        assertEquals(1, dsl.fetchCount(SELL_ALLOCATION_EVIDENCE));
        assertEquals(1, dsl.fetchCount(TRADE_RECORD));
    }

    @Test void nonterminatingSellRatePersistsWithoutSecondNumericRounding() {
        Order entry = entryOrder("1");
        Fill buy = fill(entry, "third-buy", "1", "3", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "third-sell", "1", "4", quoteFee("0"), T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority,
                () -> T.plusSeconds(220), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        var trade = dsl.selectFrom(TRADE_RECORD).where(TRADE_RECORD.FILL_ID.eq(sell.fillId()))
                .fetchSingle();
        equal("1", trade.getRealizedPnl());
        equal("3", trade.getReleasedCostBasis());
        equal("0.333333333333333333", trade.getRealizedProfitRate());
        assertEquals(FillFinancialApplicationResult.Status.ALREADY_APPLIED,
                later.apply(sell.fillId()).status());
        equal("0.333333333333333333", dsl.selectFrom(TRADE_RECORD)
                .where(TRADE_RECORD.FILL_ID.eq(sell.fillId())).fetchSingle()
                .getRealizedProfitRate());
        String[][] vectors = {
                {"1", "4", "0.25"}, {"1234567890123456789", "1", "1234567890123456789"},
                {"1", "3", "0.333333333333333333"},
                {"-1", "3", "-0.333333333333333333"},
                {"1E-40", "3", "3.33333333333333333E-41"},
                {"1E+40", "3", "3.33333333333333333E+39"},
                {"29.999999999999999985000000000004", "3", "10"}
        };
        for (String[] v : vectors)
            assertTrue(dsl.fetchOne("select sell_return_rate_matches(?::numeric,?::numeric,?::numeric)",
                    d(v[0]), d(v[1]), d(v[2])).get(0, Boolean.class), v[0] + "/" + v[1]);
        assertFalse(dsl.fetchOne("select sell_return_rate_matches(1,3,0.34)")
                .get(0, Boolean.class));
    }

    @Test void differentFillsRaceOnOneOrderAndPositionWithoutLostUpdates() throws Exception {
        Order order = entryOrder();
        var facts = new ArrayList<Fill>();
        for (int n = 0; n < 120; n++) facts.add(fill(order, "race-" + n,
                "0.001", "50", quoteFee("0"), T.plusSeconds(1)));
        var service = service();
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(16)) {
            var tasks = new ArrayList<java.util.concurrent.Future<FillFinancialApplicationResult>>();
            for (var fact : facts) tasks.add(pool.submit(() -> {
                gate.await(); return service.apply(fact.fillId());
            }));
            gate.countDown();
            for (var task : tasks) assertEquals(FillFinancialApplicationResult.Status.APPLIED,
                    task.get().status());
        }
        var position = positionQueries.byPositionId(order.positionId()).orElseThrow();
        equal("0.12", position.acquiredQuantity());
        equal("6", position.grossBuyQuoteAmount());
        equal("6", position.acquisitionCost());
        equal("50", position.averageEntryPrice());
        var capital = portfolioQueries.byId(order.portfolioId()).orElseThrow();
        equal("94", capital.frozenCapital());
        equal("6", capital.positionCapital());
        equal("1000", capital.availableCapital().add(capital.frozenCapital())
                .add(capital.positionCapital()));
        assertEquals(120, applications.localOrderTotals(order.orderId()).orElseThrow().fillCount());
        assertEquals(120, dsl.fetchCount(FILL_FINANCIAL_APPLICATION));
    }

    @Test void sellBaseFeeStaysUnappliedEvenWithQuoteValuation() {
        Order entry = entryOrder();
        Fill buy = fill(entry, "entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "sell-base", "0.4", "40",
                convertedFee("BTC", "0.001", "40", T.plusSeconds(211)), T.plusSeconds(211));
        var beforePosition = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        var beforeCapital = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents, applications,
                settlement, entryFinalizations, authority, () -> T.plusSeconds(220),
                manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_AUTHORITY,
                later.apply(sell.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_AUTHORITY,
                later.apply(sell.fillId()).status());
        assertEquals(beforePosition, positionQueries.byPositionId(entry.positionId()).orElseThrow());
        assertEquals(beforeCapital, portfolioQueries.byId(entry.portfolioId()).orElseThrow());
        assertTrue(applications.localOrderTotals(exit.orderId()).isEmpty());
        assertEquals("PENDING_AUTHORITY", dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(sell.fillId())).fetchOne().getState());
    }

    @Test void sellThirdAssetFeeUsesNetIncomeAndPreservesDeepHoldOnPartialCancel() {
        Order entry = entryOrder();
        Fill buy = fill(entry, "entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        positions.enterDeepHold(entry.positionId(), T.plusSeconds(205));
        Order exit = exitOrder(entry);
        Fill sell = fill(exit, "sell-third", "0.4", "60",
                convertedFee("BNB", "0.01", "100", T.plusSeconds(211)), T.plusSeconds(211));
        var later = new FillFinancialApplicationUseCase(fills, orders, requests, intents, applications,
                settlement, entryFinalizations, authority, () -> T.plusSeconds(220),
                manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, later.apply(sell.fillId()).status());
        var partial = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("0.6", partial.remainingQuantity());
        equal("30", partial.remainingCostBasis());
        equal("3", partial.realizedPnL());
        assertEquals("DEEP_HOLD", partial.preExitState());
        Order submitting = observed(exit, OrderStatus.SUBMITTING, "0", "0", T.plusSeconds(221),
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE);
        Order submitted = observed(submitting, OrderStatus.SUBMITTED, "0", "0", T.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE);
        Order partialOrder = observed(submitted, OrderStatus.PARTIALLY_FILLED, "0.4", "24", T.plusSeconds(223),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        Order terminal = observed(partialOrder, OrderStatus.CANCELLED, "0.4", "24", T.plusSeconds(225),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        var finalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority, () -> T.plusSeconds(230),
                manager, FillApplicationStageObserver.none());
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                finalizer.finalizeExitOrder(terminal.orderId()).status());
        assertEquals("DEEP_HOLD", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        var capital = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        equal("1003", capital.availableCapital().add(capital.frozenCapital())
                .add(capital.positionCapital()));
        equal("3", capital.realizedPnL());
    }

    @Test void cancelledExitPendingFeeCannotPostIntoNewExitGeneration() throws Exception {
        Order entry = entryOrder();
        Fill buy = fill(entry, "entry", "1", "50", quoteFee("0"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        Order a = exitOrder(entry);
        Fill a1 = fill(a, "exit-a1", "0.4", "60", quoteFee("0"), T.plusSeconds(211));
        Fill a2 = fill(a, "exit-a2", "0.2", "60", pendingFee("BNB", "0.01"), T.plusSeconds(212));
        var application = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority, () -> T.plusSeconds(220),
                manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, application.apply(a1.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION,
                application.apply(a2.fillId()).status());
        assertThrows(PositionExitMismatchException.class,
                () -> positions.cancelExit(entry.positionId(), T.plusSeconds(221)));
        Order submitting = observed(a, OrderStatus.SUBMITTING, "0", "0", T.plusSeconds(221),
                OrderObservation.Provenance.LOCAL_SUBMISSION_STAGE, ReconciliationReason.NONE);
        Order submitted = observed(submitting, OrderStatus.SUBMITTED, "0", "0", T.plusSeconds(222),
                OrderObservation.Provenance.EXTERNAL_ACK, ReconciliationReason.NONE);
        Order partial = observed(submitted, OrderStatus.PARTIALLY_FILLED, "0.6", "36", T.plusSeconds(223),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        assertEquals(ExitOrderFinalizationResult.Status.NOT_TERMINAL,
                application.finalizeExitOrder(a.orderId()).status());
        Order cancelled = observed(partial, OrderStatus.CANCELLED, "0.6", "36", T.plusSeconds(225),
                OrderObservation.Provenance.EXTERNAL_STATUS, ReconciliationReason.NONE);
        var finalizer = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authority, () -> T.plusSeconds(240),
                manager, FillApplicationStageObserver.none());
        assertThrows(IllegalStateException.class, () -> tx(() -> {
            assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                    finalizer.finalizeExitOrder(cancelled.orderId()).status());
            throw new IllegalStateException("inject rollback after exit-flow cancellation");
        }));
        assertEquals("PENDING_EXIT", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        assertEquals("PENDING_FEE_VALUATION", dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(a2.fillId())).fetchOne().getState());
        assertEquals("ACTIVE", dsl.fetchOne("select state from position_exit_flow "
                + "where trading_intent_id = ?", a.tradingIntentId()).get(0, String.class));
        assertEquals(ExitOrderFinalizationResult.Status.CANCELLED,
                finalizer.finalizeExitOrder(cancelled.orderId()).status());
        assertEquals("OPEN", positionQueries.byPositionId(entry.positionId()).orElseThrow().state());
        assertEquals(ExitOrderFinalizationResult.Status.NOT_CURRENT_EXIT,
                finalizer.finalizeExitOrder(cancelled.orderId()).status());
        Order b = exitOrder(entry, T.plusSeconds(250));
        Fill b1 = fill(b, "exit-b1", "0.4", "70", quoteFee("0"), T.plusSeconds(251));
        var evidence = new FeeValuationEvidence(UUID.randomUUID(), a2.fillId(), "fixture-ledger",
                "BACKTEST_FIXTURE", "exit-a2-valuation", d("0.01"), "BNB", "USDT",
                FeeConversionStatus.CONVERTED, d("100"), d("1"), "historical-fixture",
                T.plusSeconds(212), T.plusSeconds(212), T.plusSeconds(260), null);
        var restarted = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations, authorized(evidence), () -> T.plusSeconds(270),
                manager, FillApplicationStageObserver.none());
        assertEquals(evidence, restarted.recordFeeEvidence(evidence));
        var beforeStale = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        var capitalBeforeStale = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        assertEquals(FillFinancialApplicationResult.Status.STALE_EXIT_FLOW,
                restarted.apply(a2.fillId()).status());
        assertEquals(beforeStale, positionQueries.byPositionId(entry.positionId()).orElseThrow());
        assertEquals(capitalBeforeStale, portfolioQueries.byId(entry.portfolioId()).orElseThrow());
        assertEquals("STALE_EXIT_FLOW", dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(a2.fillId())).fetchOne().getState());
        equal("0.4", applications.localOrderTotals(a.orderId()).orElseThrow().quantity());
        assertTrue(applications.localOrderTotals(b.orderId()).isEmpty());
        var gate = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(12)) {
            var tasks = new ArrayList<java.util.concurrent.Future<FillFinancialApplicationResult>>();
            for (int i = 0; i < 24; i++) tasks.add(pool.submit(() -> {
                gate.await(); return restarted.apply(a2.fillId());
            }));
            tasks.add(pool.submit(() -> { gate.await(); return restarted.apply(b1.fillId()); }));
            gate.countDown();
            int applied = 0;
            for (var task : tasks) {
                var result = task.get();
                if (result.status() == FillFinancialApplicationResult.Status.APPLIED) applied++;
                else assertEquals(FillFinancialApplicationResult.Status.STALE_EXIT_FLOW, result.status());
            }
            assertEquals(1, applied);
        }
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("0.2", position.remainingQuantity());
        equal("10", position.remainingCostBasis());
        equal("12", position.realizedPnL());
        var capital = portfolioQueries.byId(entry.portfolioId()).orElseThrow();
        equal("1012", capital.availableCapital().add(capital.frozenCapital())
                .add(capital.positionCapital()));
        equal("12", capital.realizedPnL());
        equal("0.4", applications.localOrderTotals(b.orderId()).orElseThrow().quantity());
        assertEquals(FillFinancialApplicationResult.Status.STALE_EXIT_FLOW,
                restarted.apply(a2.fillId()).status());
        Fill lateA = fills.insertOrExisting(Fill.fromOrder(UUID.randomUUID(), a,
                new FillIdentity(a.orderId(), FillSource.BACKTEST_SIMULATOR, "fixture-v1", "exit-a-late"),
                null, d("0.1"), d("60"), d("6"), quoteFee("0"),
                T.plusSeconds(213), T.plusSeconds(261)));
        assertEquals(FillFinancialApplicationResult.Status.STALE_EXIT_FLOW,
                restarted.apply(lateA.fillId()).status());
        assertEquals(position, positionQueries.byPositionId(entry.positionId()).orElseThrow());
        assertEquals(capital, portfolioQueries.byId(entry.portfolioId()).orElseThrow());
        var oldFlow = dsl.fetchOne("select state, order_id, observed_quantity, persisted_quantity "
                + "from position_exit_flow where trading_intent_id = ?", a.tradingIntentId());
        assertEquals("CANCELLED", oldFlow.get(0, String.class));
        assertEquals(a.orderId(), oldFlow.get(1, UUID.class));
        equal("0.6", oldFlow.get(2, BigDecimal.class));
        equal("0.6", oldFlow.get(3, BigDecimal.class));
        var readiness = financialQueries.byPosition(entry.portfolioId(), entry.positionId()).orElseThrow();
        assertTrue(readiness.reasons().contains(Reason.STALE_EXIT_FLOW));
        assertTrue(readiness.reasons().contains(Reason.INCOMPLETE_EXECUTION_FACTS));
        equal("12", readiness.appliedPnL().orElseThrow().appliedRealizedPnL());
        assertFalse(readiness.ready());
    }

    @Test void convertedThirdAssetFeeUsesPersistedQuoteValuation() {
        Order entry = entryOrder();
        Fill buy = fill(entry, "third-fee", "0.5", "50",
                convertedFee("BNB", "0.01", "6", T.plusSeconds(1)), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(buy.fillId()).status());
        var position = positionQueries.byPositionId(entry.positionId()).orElseThrow();
        equal("0.5", position.acquiredQuantity());
        equal("25.06", position.acquisitionCost());
        equal("50", position.averageEntryPrice());
    }

    @Test void pendingFeeRequiresAppendOnlyTrustedEvidenceAndBuyBaseFeeUsesNetQuantity() {
        Order order = entryOrder();
        Fill fill = fill(order, "pending-base", "0.5", "50", pendingFee("BTC", "0.001"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION,
                service().apply(fill.fillId()).status());
        assertTrue(applications.localOrderTotals(order.orderId()).isEmpty());
        equal("100", portfolioQueries.byId(order.portfolioId()).orElseThrow().frozenCapital());
        var evidence = new FeeValuationEvidence(UUID.randomUUID(), fill.fillId(), "fixture-ledger",
                "BACKTEST_FIXTURE", "base-fee-one", d("0.001"), "BTC", "USDT",
                FeeConversionStatus.CONVERTED, d("50"), d("0.05"), "historical-fixture",
                T.plusSeconds(1), T.plusSeconds(1), T.plusSeconds(3), null);
        var conflict = new FeeValuationEvidence(UUID.randomUUID(), fill.fillId(), "fixture-ledger",
                "BACKTEST_FIXTURE", "base-fee-conflict", d("0.001"), "BTC", "USDT",
                FeeConversionStatus.CONVERTED, d("60"), d("0.06"), "historical-fixture",
                T.plusSeconds(1), T.plusSeconds(1), T.plusSeconds(3), null);
        var trusted = service(authorized(evidence, conflict), FillApplicationStageObserver.none());
        assertEquals(evidence, trusted.recordFeeEvidence(evidence));
        assertEquals(evidence, trusted.recordFeeEvidence(evidence));
        assertThrows(IllegalStateException.class, () -> trusted.recordFeeEvidence(conflict));
        var untrusted = new FeeValuationEvidence(UUID.randomUUID(), fill.fillId(), "self-asserted",
                "BACKTEST_FIXTURE", "untrusted", d("0.001"), "BTC", "USDT",
                FeeConversionStatus.CONVERTED, d("50"), d("0.05"), "historical-fixture",
                T.plusSeconds(1), T.plusSeconds(1), T.plusSeconds(3), null);
        assertThrows(IllegalStateException.class, () -> trusted.recordFeeEvidence(untrusted));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, trusted.apply(fill.fillId()).status());
        var position = positionQueries.byPositionId(order.positionId()).orElseThrow();
        equal("0.499", position.acquiredQuantity());
        equal("25.05", position.acquisitionCost());
        equal("50", position.averageEntryPrice());
        assertEquals(evidence.evidenceId(), dsl.selectFrom(FILL_FINANCIAL_APPLICATION)
                .where(FILL_FINANCIAL_APPLICATION.FILL_ID.eq(fill.fillId()))
                .fetchOne().getFeeEvidenceId());
        assertEquals(1, dsl.fetchCount(FEE_VALUATION_EVIDENCE));
        assertThrows(RuntimeException.class, () -> dsl.update(FEE_VALUATION_EVIDENCE)
                .set(FEE_VALUATION_EVIDENCE.FEE_QUOTE_VALUE, d("0.06"))
                .where(FEE_VALUATION_EVIDENCE.EVIDENCE_ID.eq(evidence.evidenceId())).execute());
        assertThrows(RuntimeException.class, () -> dsl.deleteFrom(FEE_VALUATION_EVIDENCE)
                .where(FEE_VALUATION_EVIDENCE.EVIDENCE_ID.eq(evidence.evidenceId())).execute());
    }

    @Test void unavailableFeeAndMissingAssetProofBothFailClosed() {
        Order order = entryOrder();
        Fill unresolved = fill(order, "unavailable", "0.5", "50",
                new FeeFact(d("0.01"), "BNB", "USDT", null,
                        FeeConversionStatus.UNAVAILABLE, null, null, null), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.PENDING_FEE_VALUATION,
                service().apply(unresolved.fillId()).status());
        Fill ready = fill(order, "unknown-base", "0.5", "50", quoteFee("0"), T.plusSeconds(2));
        var noProof = new FillFinancialApplicationUseCase(fills, orders, requests, intents,
                applications, settlement, entryFinalizations,
                new ConfiguredFixtureFinancialSourceAuthority(java.util.List.of(), java.util.List.of()),
                () -> T.plusSeconds(200), manager, FillApplicationStageObserver.none());
        assertEquals(FillFinancialApplicationResult.Status.PENDING_AUTHORITY,
                noProof.apply(ready.fillId()).status());
        assertTrue(applications.localOrderTotals(order.orderId()).isEmpty());
        equal("100", portfolioQueries.byId(order.portfolioId()).orElseThrow().frozenCapital());
    }

    @Test void grossAverageRoundingCarryUsesExactAppliedBuyTotals() {
        Order order = entryOrder("3");
        Fill first = fill(order, "average-a", "1", "9.9999999999999999999999999999999999",
                quoteFee("0"), T.plusSeconds(1));
        Fill second = fill(order, "average-b", "2", "10", quoteFee("0"), T.plusSeconds(2));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(first.fillId()).status());
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(second.fillId()).status());
        var position = positionQueries.byPositionId(order.positionId()).orElseThrow();
        equal("29.9999999999999999999999999999999999", position.grossBuyQuoteAmount());
        equal("29.9999999999999999999999999999999999", position.acquisitionCost());
        equal("10", position.averageEntryPrice());
        equal("3", dsl.selectFrom(POSITION_GROSS_BUY_TOTALS)
                .where(POSITION_GROSS_BUY_TOTALS.POSITION_ID.eq(order.positionId()))
                .fetchOne().getGrossTradedBuyBaseQuantity());
        assertEquals(FillFinancialApplicationResult.Status.ALREADY_APPLIED,
                service().apply(second.fillId()).status());
        equal("29.9999999999999999999999999999999999",
                positionQueries.byPositionId(order.positionId()).orElseThrow().acquisitionCost());
    }

    @Test void everyInjectedStageRollsBackAllEconomicRows() {
        for (var stage : FillApplicationStageObserver.Stage.values()) {
            cleanPostgres();
            Order order = entryOrder();
            Fill fill = fill(order, "failure-" + stage, "0.5", "50",
                    quoteFee("0.05"), T.plusSeconds(1));
            var failing = service(reached -> {
                if (reached == stage) throw new IllegalStateException("injected " + stage);
            });
            assertThrows(IllegalStateException.class, () -> failing.apply(fill.fillId()));
            assertEquals(0, dsl.fetchCount(FILL_FINANCIAL_APPLICATION));
            assertEquals(0, dsl.fetchCount(ORDER_APPLIED_FILL_TOTALS));
            equal("0", positionQueries.byPositionId(order.positionId()).orElseThrow().acquiredQuantity());
            var capital = portfolioQueries.byId(order.portfolioId()).orElseThrow();
            equal("900", capital.availableCapital()); equal("100", capital.frozenCapital());
            equal("0", capital.positionCapital());
            assertEquals(FillFinancialApplicationResult.Status.APPLIED,
                    service().apply(fill.fillId()).status());
        }
    }

    @Test void terminalOrderRequiresExactLocalCoverageBeforeFrozenCapitalRelease() {
        Order order = entryOrder();
        Fill fill = fill(order, "partial", "0.5", "50", quoteFee("0.05"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(fill.fillId()).status());
        assertEquals(EntryOrderFinalizationResult.Status.NOT_TERMINAL,
                service().finalizeEntryOrder(order.orderId()).status());
        Order submitted = acknowledged(order);
        Order externallyFilled = observed(submitted, OrderStatus.FILLED, "2", "100",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        assertEquals(EntryOrderFinalizationResult.Status.LOCAL_FILL_INCOMPLETE,
                service().finalizeEntryOrder(externallyFilled.orderId()).status());
        equal("74.95", portfolioQueries.byId(order.portfolioId()).orElseThrow().frozenCapital());
    }

    @Test void verifiedPartialCancellationReleasesOnlyUnusedReservation() {
        Order order = entryOrder();
        Fill fill = fill(order, "partial", "0.5", "50", quoteFee("0.05"), T.plusSeconds(1));
        assertEquals(FillFinancialApplicationResult.Status.APPLIED, service().apply(fill.fillId()).status());
        Order submitted = acknowledged(order);
        Order partial = observed(submitted, OrderStatus.PARTIALLY_FILLED, "0.5", "25",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        Order cancelled = observed(partial, OrderStatus.CANCELLED, "0.5", "25",
                T.plusSeconds(6), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var result = service().finalizeEntryOrder(cancelled.orderId());
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED, result.status());
        equal("74.95", result.releasedReservation());
        assertEquals(EntryOrderFinalizationResult.Status.ALREADY_FINALIZED,
                service().finalizeEntryOrder(cancelled.orderId()).status());
        var capital = portfolioQueries.byId(order.portfolioId()).orElseThrow();
        equal("974.95", capital.availableCapital());
        equal("0", capital.frozenCapital());
        equal("25.05", capital.positionCapital());
        assertEquals("OPEN", positionQueries.byPositionId(order.positionId()).orElseThrow().state());
        assertThrows(RuntimeException.class, () -> fill(order, "late", "0.1", "50",
                quoteFee("0"), T.plusSeconds(7)));
    }

    @Test void unknownOrderNeverReleasesFrozenCapital() {
        Order order = entryOrder();
        Order submitted = acknowledged(order);
        Order unknown = observed(submitted, OrderStatus.UNKNOWN, "0", "0",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.SUBMISSION_OUTCOME_UNKNOWN);
        assertEquals(EntryOrderFinalizationResult.Status.NOT_TERMINAL,
                service().finalizeEntryOrder(unknown.orderId()).status());
        equal("100", portfolioQueries.byId(order.portfolioId()).orElseThrow().frozenCapital());
        assertEquals("PENDING_ENTRY", positionQueries.byPositionId(order.positionId()).orElseThrow().state());
    }

    @Test void provedZeroFillCancellationReleasesFullReservationAndCancelsPendingEntry() {
        Order order = entryOrder();
        Order submitted = acknowledged(order);
        Order cancelled = observed(submitted, OrderStatus.CANCELLED, "0", "0",
                T.plusSeconds(5), OrderObservation.Provenance.EXTERNAL_STATUS,
                ReconciliationReason.NONE);
        var result = service().finalizeEntryOrder(cancelled.orderId());
        assertEquals(EntryOrderFinalizationResult.Status.FINALIZED, result.status());
        equal("100", result.releasedReservation());
        assertEquals("CANCELLED", positionQueries.byPositionId(order.positionId()).orElseThrow().state());
        var capital = portfolioQueries.byId(order.portfolioId()).orElseThrow();
        equal("1000", capital.availableCapital());
        equal("0", capital.frozenCapital());
    }
}
