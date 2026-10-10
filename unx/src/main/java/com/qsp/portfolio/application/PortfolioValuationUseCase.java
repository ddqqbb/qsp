package com.qsp.portfolio.application;

import com.qsp.common.time.QspClock;
import com.qsp.market.api.MarketValuationPriceQueryService;
import com.qsp.market.api.ValuationPriceEvidence;
import com.qsp.market.api.ValuationPriceRequest;
import com.qsp.portfolio.api.*;
import com.qsp.portfolio.api.PortfolioValuationResult.*;
import com.qsp.portfolio.domain.CapitalUtilization;
import com.qsp.portfolio.domain.PositionValuationCalculator;
import com.qsp.portfolio.domain.ReturnMathPolicy;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** One PostgreSQL repeatable-read ledger/Trading/Market/fee boundary and immutable assessment. */
public final class PortfolioValuationUseCase implements PortfolioValuations {
    private static final int PAGE_SIZE = 200;
    private static final int MAX_MEMBERS = 10_000;
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final PortfolioFinancialEvidence trading;
    private final MarketValuationPriceQueryService market;
    private final ExitFeeEstimates fees;
    private final Set<String> approvedFeeIssuers;
    private final SymbolQuoteEvidence symbols;
    private final PortfolioRunIdentityEvidence runs;
    private final Set<String> approvedRunIssuers;
    private final Set<String> approvedSymbolIssuers;
    private final SellTradeAuditQueries tradeAudit;
    private final PortfolioValuationSnapshotStore snapshots;
    private final QspClock clock;
    private final TransactionTemplate transaction;

    public PortfolioValuationUseCase(PortfolioQueries portfolios, PositionQueries positions,
            PortfolioFinancialEvidence trading, MarketValuationPriceQueryService market,
            ExitFeeEstimates fees, Set<String> approvedFeeIssuers,
            SymbolQuoteEvidence symbols, Set<String> approvedSymbolIssuers,
            PortfolioRunIdentityEvidence runs, Set<String> approvedRunIssuers,
            SellTradeAuditQueries tradeAudit, PortfolioValuationSnapshotStore snapshots,
            QspClock clock, PlatformTransactionManager manager) {
        this.portfolios = Objects.requireNonNull(portfolios);
        this.positions = Objects.requireNonNull(positions);
        this.trading = Objects.requireNonNull(trading);
        this.market = Objects.requireNonNull(market);
        this.fees = Objects.requireNonNull(fees);
        this.approvedFeeIssuers = Set.copyOf(Objects.requireNonNull(approvedFeeIssuers));
        this.symbols = Objects.requireNonNull(symbols);
        this.approvedSymbolIssuers = Set.copyOf(Objects.requireNonNull(approvedSymbolIssuers));
        this.runs = Objects.requireNonNull(runs);
        this.approvedRunIssuers = Set.copyOf(Objects.requireNonNull(approvedRunIssuers));
        this.tradeAudit = Objects.requireNonNull(tradeAudit);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.clock = Objects.requireNonNull(clock);
        transaction = new TransactionTemplate(Objects.requireNonNull(manager));
        transaction.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
    }

    @Override public PortfolioValuationResult assess(PortfolioValuationRequest request) {
        Objects.requireNonNull(request);
        return transaction.execute(ignored -> {
            if (!Integer.valueOf(Connection.TRANSACTION_REPEATABLE_READ).equals(
                    TransactionSynchronizationManager.getCurrentTransactionIsolationLevel()))
                throw new IllegalStateException("valuation requires one repeatable-read ledger boundary");
            var prior = snapshots.byId(request.snapshotId());
            if (prior.isPresent()) {
                if (!prior.orElseThrow().request().equals(request))
                    throw new IllegalStateException("valuation snapshot identity conflicts with prior request");
                return prior.orElseThrow();
            }
            return assessInOneBoundary(request);
        });
    }

    @Override public Optional<PortfolioValuationResult> bySnapshotId(UUID snapshotId) {
        return snapshots.byId(snapshotId);
    }

    @Override public Optional<PositionNetProfitRateEvidence> ratesBySnapshotId(UUID snapshotId) {
        return snapshots.ratesById(snapshotId);
    }

    private PortfolioValuationResult assessInOneBoundary(PortfolioValuationRequest request) {
        var portfolio = portfolios.byId(request.portfolioId());
        if (portfolio.isEmpty() || !portfolio.get().scope().equals(
                new PortfolioScope(request.executionMode(), request.runScope())))
            return unavailable(request, null, -1, Reason.INCONSISTENT_SNAPSHOT);
        if (request.kind() == PortfolioValuationRequest.Kind.HISTORICAL_POINT_IN_TIME)
            return persist(unavailable(request, null, -1, Reason.HISTORICAL_LEDGER_UNAVAILABLE));

        Instant capturedAt = clock.now().truncatedTo(ChronoUnit.MICROS);
        var ledger = portfolio.orElseThrow();
        long total = positions.totalCount(request.portfolioId());
        if (total > MAX_MEMBERS)
            return persist(unavailable(request, capturedAt, ledger.revision(),
                    Reason.INCONSISTENT_SNAPSHOT));
        var members = allMembers(request.portfolioId(), total);
        if (members == null)
            return persist(unavailable(request, capturedAt, ledger.revision(),
                    Reason.INCONSISTENT_SNAPSHOT));

        EnumSet<Reason> financial = EnumSet.noneOf(Reason.class);
        EnumSet<Reason> valuation = EnumSet.noneOf(Reason.class);
        var detail = new ArrayList<PositionValuation>();
        var marketBySymbol = new HashMap<String, ValuationPriceEvidence>();
        var quoteBySymbol = new HashMap<String, Optional<SymbolQuoteEvidence.Proof>>();
        BigDecimal positionCost = BigDecimal.ZERO;
        BigDecimal realizedSum = BigDecimal.ZERO;
        BigDecimal unrealizedSum = BigDecimal.ZERO;
        boolean realizedProven = true;
        boolean allUnrealizedProven = true;
        for (var member : members) {
            positionCost = positionCost.add(member.remainingCostBasis());
            realizedSum = realizedSum.add(member.realizedPnL());
            PositionValuation value = assessPosition(request, ledger, member,
                    marketBySymbol, quoteBySymbol);
            detail.add(value);
            financial.addAll(value.financialReasons());
            valuation.addAll(value.marketReasons());
            if (member.acquiredQuantity().signum() > 0 && value.provenRealizedPnL() == null)
                realizedProven = false;
            if (member.remainingQuantity().signum() > 0 && value.unrealizedPnL() == null)
                allUnrealizedProven = false;
            if (value.unrealizedPnL() != null) unrealizedSum = unrealizedSum.add(value.unrealizedPnL());
        }
        BigDecimal costCapital = ledger.availableCapital().add(ledger.frozenCapital())
                .add(ledger.positionCapital());
        if (positionCost.compareTo(ledger.positionCapital()) != 0
                || realizedSum.compareTo(ledger.realizedPnL()) != 0
                || costCapital.compareTo(ledger.initialCapital().add(ledger.realizedPnL())) != 0
                || positions.totalCount(request.portfolioId()) != members.size()
                || portfolios.byId(request.portfolioId()).map(PortfolioView::revision)
                        .orElse(-1L) != ledger.revision()) {
            financial.add(Reason.INCONSISTENT_SNAPSHOT);
            valuation.add(Reason.INCONSISTENT_SNAPSHOT);
            realizedProven = false;
            allUnrealizedProven = false;
        }
        if (!realizedProven) financial.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        List<Reason> auditReasons = audit(request);
        BigDecimal realized = realizedProven ? ledger.realizedPnL() : null;
        Layer financialLayer = layer(financial);
        Layer valuationLayer = layer(valuation);
        EnumSet<Reason> aggregate = EnumSet.noneOf(Reason.class);
        aggregate.addAll(financial);
        aggregate.addAll(valuation);
        var runProof = runs.preAttestedRun(ledger.scope(), request.runIdentity())
                .filter(proof -> approvedRunIssuers.contains(proof.issuerId())
                        && proof.scope().equals(ledger.scope())
                        && proof.runIdentity().equals(request.runIdentity())).orElse(null);
        if (runProof == null) aggregate.add(Reason.PENDING_AUTHORITY);
        if (!allUnrealizedProven) aggregate.add(Reason.PENDING_MARKET_VALUATION);
        boolean ready = aggregate.isEmpty();
        CapitalUtilization utilization = com.qsp.portfolio.domain.CapitalUtilization.of(
                ledger.frozenCapital().add(ledger.positionCapital()), costCapital);
        boolean capitalProven = !financial.contains(Reason.INCONSISTENT_SNAPSHOT);
        var result = new PortfolioValuationResult(request, capturedAt, ledger.revision(), ledger,
                members.size(), detail, financialLayer, valuationLayer, layer(aggregate),
                runProof, auditReasons, realized, ready ? unrealizedSum : null,
                ready ? realized.add(unrealizedSum) : null,
                capitalProven ? costCapital : null,
                ready ? costCapital.add(unrealizedSum) : null,
                capitalProven ? utilization.ratio().orElse(null) : null);
        return persist(result);
    }

    private PortfolioValuationResult persist(PortfolioValuationResult result) {
        var saved = snapshots.save(result);
        var rateEvidence = new PositionNetProfitRateEvidence(saved.request().snapshotId(),
                saved.request().portfolioId(), saved.request().valuationAsOf(),
                saved.portfolioRevision(), saved.positions().stream()
                        .map(p -> fullRate(saved, p)).toList());
        snapshots.saveRates(rateEvidence);
        return saved;
    }

    private static PositionNetProfitRateEvidence.PositionRate fullRate(
            PortfolioValuationResult valuation, PositionValuation p) {
        var member = p.ledgerPosition();
        var applied = p.appliedFinancialPnL();
        EnumSet<Reason> reasons = EnumSet.noneOf(Reason.class);
        reasons.addAll(p.financialReasons());
        reasons.addAll(p.marketReasons());
        // Portfolio-wide per-SELL legacy audit coverage is disclosed separately in V021.
        if (valuation.financialReadiness().reasons().contains(Reason.INCONSISTENT_SNAPSHOT))
            reasons.add(Reason.INCONSISTENT_SNAPSHOT);
        if (member.acquisitionCost() == null || member.acquisitionCost().signum() <= 0)
            reasons.add(Reason.INVALID_COST_BASIS);
        if (applied == null || !p.executionFactsComplete())
            reasons.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        boolean closed = "CLOSED".equals(member.state())
                && member.remainingQuantity().signum() == 0
                && member.remainingCostBasis().signum() == 0
                && member.acquiredQuantity().signum() > 0;
        boolean estimated = Set.of("OPEN", "DEEP_HOLD", "PENDING_EXIT")
                .contains(member.state()) && member.remainingQuantity().signum() > 0
                && member.remainingCostBasis().signum() > 0;
        if (!closed && !estimated) reasons.add(Reason.POSITION_STATE_UNAVAILABLE);
        if (estimated) {
            if (p.unrealizedPnL() == null || p.marketFact() == null)
                reasons.add(Reason.PENDING_MARKET_VALUATION);
            if (p.feeFact() == null) reasons.add(Reason.PENDING_EXIT_FEE_ESTIMATE);
            if (p.quoteProof() == null) reasons.add(Reason.CURRENCY_PROOF_UNAVAILABLE);
            if (valuation.runProof() == null) reasons.add(Reason.PENDING_AUTHORITY);
        } else if (closed) {
            // Actual terminal economics do not require a current Market or fee estimate.
            reasons.removeAll(p.marketReasons());
        }
        if (!reasons.isEmpty())
            return new PositionNetProfitRateEvidence.PositionRate(p.positionId(), p.revision(),
                    member.strategyVersionId(), PositionNetProfitRateEvidence.Kind.UNAVAILABLE,
                    ordered(reasons), member.acquisitionCost(), null, null, null,
                    applied, null, null, null, null);
        BigDecimal profit = closed ? applied.appliedRealizedPnL()
                : applied.appliedRealizedPnL().add(p.unrealizedPnL());
        return new PositionNetProfitRateEvidence.PositionRate(p.positionId(), p.revision(),
                member.strategyVersionId(), closed
                        ? PositionNetProfitRateEvidence.Kind.FULL_ACTUAL_CLOSED
                        : PositionNetProfitRateEvidence.Kind.CURRENT_ESTIMATED_FULL_POSITION,
                List.of(), member.acquisitionCost(), profit,
                ReturnMathPolicy.rate(profit, member.acquisitionCost()), ReturnMathPolicy.ID,
                applied, closed ? null : p.marketFact(), closed ? null : p.feeFact(),
                closed ? null : p.quoteProof(), closed ? null : valuation.runProof());
    }

    private PositionValuation assessPosition(PortfolioValuationRequest request,
            PortfolioView portfolio, PositionView member,
            Map<String, ValuationPriceEvidence> marketBySymbol,
            Map<String, Optional<SymbolQuoteEvidence.Proof>> quoteBySymbol) {
        EnumSet<Reason> financial = EnumSet.noneOf(Reason.class);
        EnumSet<Reason> valuation = EnumSet.noneOf(Reason.class);
        PortfolioFinancialEvidence.Readiness actual;
        try {
            actual = trading.forValuation(portfolio, member);
            for (var reason : actual.reasons()) financial.add(Reason.valueOf(reason.name()));
            if (actual.appliedPnL().isPresent()) {
                var pnl = actual.appliedPnL().orElseThrow();
                if (!pnl.portfolioId().equals(portfolio.portfolioId())
                        || !pnl.positionId().equals(member.positionId())
                        || pnl.portfolioRevision() != portfolio.revision()
                        || pnl.positionRevision() != member.revision()
                        || pnl.acquisitionCost().compareTo(member.acquisitionCost()) != 0
                        || pnl.remainingCostBasis().compareTo(member.remainingCostBasis()) != 0
                        || pnl.releasedCostBasisToDate().compareTo(
                                member.acquisitionCost().subtract(member.remainingCostBasis())) != 0
                        || pnl.appliedRealizedPnL().compareTo(member.realizedPnL()) != 0)
                    financial.add(Reason.INCONSISTENT_SNAPSHOT);
            }
        } catch (IllegalStateException | IllegalArgumentException inconsistent) {
            actual = null;
            financial.add(Reason.INCONSISTENT_SNAPSHOT);
        }
        BigDecimal provenRealized = actual != null && actual.appliedPnL().isPresent()
                && !financial.contains(Reason.INCONSISTENT_SNAPSHOT)
                ? actual.appliedPnL().orElseThrow().appliedRealizedPnL()
                : member.acquiredQuantity().signum() == 0 && member.realizedPnL().signum() == 0
                    ? BigDecimal.ZERO : null;
        boolean valuable = Set.of("OPEN", "DEEP_HOLD", "PENDING_EXIT").contains(member.state())
                && member.remainingQuantity().signum() > 0;
        boolean terminal = Set.of("PENDING_ENTRY", "CANCELLED", "FAILED", "CLOSED")
                .contains(member.state());
        if (!valuable && (!terminal || member.remainingQuantity().signum() != 0
                || member.remainingCostBasis().signum() != 0))
            valuation.add(Reason.POSITION_STATE_UNAVAILABLE);
        if ("PENDING_ENTRY".equals(member.state()))
            financial.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        if (valuable && member.remainingCostBasis().signum() <= 0)
            valuation.add(Reason.INVALID_COST_BASIS);
        if (!valuable || !valuation.isEmpty())
            return position(member, actual, provenRealized, null, null, null, null, null,
                    financial, valuation, ValuationPriceEvidence.Reason.NONE,
                    ExitFeeEstimateResult.Reason.NONE, null, null, null);

        var quote = quoteBySymbol.computeIfAbsent(member.symbol(), symbols::preAttestedQuote)
                .filter(p -> approvedSymbolIssuers.contains(p.issuerId())
                        && p.symbol().equals(member.symbol())
                        && p.quoteCurrency().equals(portfolio.accountingCurrency()));
        if (quote.isEmpty()) {
            valuation.add(Reason.CURRENCY_PROOF_UNAVAILABLE);
            valuation.add(Reason.PENDING_EXIT_FEE_ESTIMATE);
        }
        ValuationPriceEvidence price = marketBySymbol.computeIfAbsent(member.symbol(), symbol ->
                market.priceAt(new ValuationPriceRequest(symbol, request.marketInterval(),
                        request.valuationAsOf())));
        ValuationPriceEvidence.PriceFact fact = price.fact().orElse(null);
        if (price.status() != ValuationPriceEvidence.Status.QUALIFIED
                || fact == null || !validPrice(request, member, fact)) {
            valuation.add(Reason.PENDING_MARKET_VALUATION);
            return position(member, actual, provenRealized, null, null, null, null, null,
                    financial, valuation,
                    price.status() == ValuationPriceEvidence.Status.QUALIFIED
                            ? ValuationPriceEvidence.Reason.UNCERTAIN_SOURCE : price.reason(),
                    ExitFeeEstimateResult.Reason.NONE,
                    fact, null, quote.orElse(null));
        }
        BigDecimal gross = member.remainingQuantity().multiply(fact.closePrice());
        if (quote.isEmpty())
            return position(member, actual, provenRealized, fact.closePrice(), gross, null, null, null,
                    financial, valuation, ValuationPriceEvidence.Reason.NONE,
                    ExitFeeEstimateResult.Reason.CURRENCY_MISMATCH, fact, null, null);
        ExitFeeEstimateResult fee = fees.estimate(new ExitFeeEstimateRequest(
                request.executionMode(), request.runScope(), request.runIdentity(),
                member.strategyVersionId(), member.symbol(), request.marketInterval(),
                quote.orElseThrow().quoteCurrency(), portfolio.accountingCurrency(),
                quote.orElseThrow().quoteCurrency(), gross, request.valuationAsOf()));
        var feeFact = fee.fact().orElse(null);
        if (fee.status() != ExitFeeEstimateResult.Status.ESTIMATED
                || feeFact == null || !validFee(request, portfolio, member, fact, gross, feeFact)) {
            valuation.add(Reason.PENDING_EXIT_FEE_ESTIMATE);
            return position(member, actual, provenRealized, fact.closePrice(), gross, null, null, null,
                    financial, valuation, ValuationPriceEvidence.Reason.NONE,
                    fee.status() == ExitFeeEstimateResult.Status.ESTIMATED
                            ? ExitFeeEstimateResult.Reason.SOURCE_PROOF_MISMATCH : fee.reason(),
                    fact, feeFact, quote.orElseThrow());
        }
        if (provenRealized == null) financial.add(Reason.INCOMPLETE_EXECUTION_FACTS);
        if (!financial.isEmpty())
            return position(member, actual, provenRealized, fact.closePrice(), gross,
                    feeFact.estimatedExitFeeQuote(), null, null, financial, valuation,
                    ValuationPriceEvidence.Reason.NONE, ExitFeeEstimateResult.Reason.NONE,
                    fact, feeFact, quote.orElseThrow());
        var amounts = PositionValuationCalculator.value(member.remainingQuantity(),
                member.remainingCostBasis(), member.realizedPnL(), fact.closePrice(),
                feeFact.estimatedExitFeeQuote());
        return position(member, actual, provenRealized, fact.closePrice(), amounts.gross(),
                feeFact.estimatedExitFeeQuote(), amounts.net(), amounts.unrealized(),
                financial, valuation, ValuationPriceEvidence.Reason.NONE,
                ExitFeeEstimateResult.Reason.NONE, fact, feeFact, quote.orElseThrow());
    }

    private static PositionValuation position(PositionView p,
            PortfolioFinancialEvidence.Readiness actual, BigDecimal realized,
            BigDecimal price, BigDecimal gross, BigDecimal fee, BigDecimal net,
            BigDecimal unrealized, Set<Reason> financial, Set<Reason> valuation,
            ValuationPriceEvidence.Reason marketCause, ExitFeeEstimateResult.Reason feeCause,
            ValuationPriceEvidence.PriceFact marketFact, ExitFeeEstimateResult.FeeFact feeFact,
            SymbolQuoteEvidence.Proof quote) {
        BigDecimal rate = unrealized != null && p.remainingCostBasis().signum() > 0
                ? com.qsp.portfolio.domain.ReturnMathPolicy.rate(unrealized, p.remainingCostBasis()) : null;
        BigDecimal total = unrealized != null && realized != null ? realized.add(unrealized)
                : "CLOSED".equals(p.state()) ? realized : null;
        return new PositionValuation(p.positionId(), p.state(), p.revision(), p,
                p.remainingQuantity(), p.remainingCostBasis(), realized,
                actual == null ? null : actual.appliedPnL().orElse(null),
                actual != null && actual.executionFactsComplete(), price, gross, fee,
                net, unrealized, rate, total, ordered(financial), ordered(valuation),
                marketCause, feeCause, marketFact, feeFact, quote);
    }

    private List<PositionView> allMembers(UUID portfolioId, long expected) {
        var members = new ArrayList<PositionView>();
        var seen = new HashSet<UUID>();
        String cursor = null;
        do {
            var page = positions.list(new PositionQuery(portfolioId, null, null, null,
                    PAGE_SIZE, cursor));
            for (var p : page.items()) {
                if (!portfolioId.equals(p.portfolioId()) || !seen.add(p.positionId())) return null;
                members.add(p);
                if (members.size() > MAX_MEMBERS) return null;
            }
            if (page.items().isEmpty() && page.nextCursor() != null
                    || cursor != null && Objects.equals(cursor, page.nextCursor())) return null;
            cursor = page.nextCursor();
        } while (cursor != null);
        return members.size() == expected ? members : null;
    }

    private List<Reason> audit(PortfolioValuationRequest request) {
        try {
            UUID after = null;
            long total = 0, proven = 0, unproven = 0;
            do {
                var page = tradeAudit.coverage(request.portfolioId(), request.executionMode(),
                        request.runScope(), after, 500);
                total = page.totalAppliedSell();
                proven += page.entries().stream().filter(e -> "PROVEN".equals(e.status())).count();
                unproven += page.entries().stream().filter(e -> !"PROVEN".equals(e.status())).count();
                if (page.entries().isEmpty() && page.nextAfterFillId() != null)
                    return List.of(Reason.UNPROVEN_LEGACY);
                after = page.nextAfterFillId();
                if (proven + unproven > 100_000) return List.of(Reason.UNPROVEN_LEGACY);
            } while (after != null);
            return unproven == 0 && proven == total ? List.of() : List.of(Reason.UNPROVEN_LEGACY);
        } catch (RuntimeException unavailable) {
            return List.of(Reason.UNPROVEN_LEGACY);
        }
    }

    private static boolean validPrice(PortfolioValuationRequest request, PositionView p,
            ValuationPriceEvidence.PriceFact fact) {
        return p.symbol().equals(fact.symbol()) && request.marketInterval().equals(fact.interval())
                && "BINANCE".equals(fact.source())
                && request.valuationAsOf().equals(fact.valuationAsOf())
                && fact.openTime().isBefore(fact.closeTime())
                && !fact.closeTime().isAfter(request.valuationAsOf())
                && !fact.firstAcceptedClosedAt().isAfter(request.valuationAsOf())
                && !fact.committedAt().isAfter(request.valuationAsOf())
                && fact.closePrice().signum() > 0;
    }

    private boolean validFee(PortfolioValuationRequest request, PortfolioView portfolio,
            PositionView p, ValuationPriceEvidence.PriceFact price, BigDecimal gross,
            ExitFeeEstimateResult.FeeFact fee) {
        return !fee.policyId().isBlank() && fee.version() > 0
                && fee.contentHash().matches("[0-9a-f]{64}")
                && approvedFeeIssuers.contains(fee.issuerId()) && !fee.sourceOwner().isBlank()
                && request.executionMode().equals(fee.executionMode())
                && request.runScope().equals(fee.runScope())
                && request.runIdentity().equals(fee.runIdentity())
                && Objects.equals(p.strategyVersionId(), fee.strategyVersionId())
                && p.symbol().equals(fee.symbol()) && "SELL".equals(fee.side())
                && portfolio.accountingCurrency().equals(fee.accountingCurrency())
                && fee.quoteCurrency().equals(fee.accountingCurrency())
                && fee.feeAsset().equals(fee.quoteCurrency())
                && "QUOTE_PROPORTIONAL".equals(fee.feeModel())
                && fee.quoteFeeRate().signum() >= 0
                && gross.compareTo(fee.estimatedGrossExitQuote()) == 0
                && gross.multiply(fee.quoteFeeRate()).compareTo(fee.estimatedExitFeeQuote()) == 0
                && price.equals(fee.marketPriceFact())
                && request.valuationAsOf().equals(fee.valuationAsOf())
                && !fee.issuedAt().isAfter(request.valuationAsOf())
                && !fee.sourceCapturedAt().isAfter(request.valuationAsOf())
                && !fee.frozenAt().isAfter(request.valuationAsOf())
                && !fee.committedAt().isAfter(request.valuationAsOf())
                && !request.valuationAsOf().isBefore(fee.effectiveFrom())
                && request.valuationAsOf().isBefore(fee.effectiveTo());
    }

    private static PortfolioValuationResult unavailable(PortfolioValuationRequest request,
            Instant capturedAt, long revision, Reason reason) {
        Layer state = layer(EnumSet.of(reason));
        return new PortfolioValuationResult(request, capturedAt, revision, null, -1,
                List.of(), state, state, state, null, List.of(),
                null, null, null, null, null, null);
    }

    private static Layer layer(Set<Reason> reasons) {
        return new Layer(reasons.isEmpty() ? Status.READY : Status.UNAVAILABLE, ordered(reasons));
    }

    private static List<Reason> ordered(Set<Reason> reasons) {
        return reasons.stream().sorted().toList();
    }
}
