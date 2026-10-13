package com.qsp.strategy.internal.orchestration;

import com.qsp.portfolio.api.ActivePositionExitFacts;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PortfolioScope;
import com.qsp.portfolio.api.PortfolioValuationResult;
import com.qsp.portfolio.api.PositionNetProfitRateEvidence;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.portfolio.api.PositionView;
import com.qsp.portfolio.api.QualifiedTrailingPeaks;
import com.qsp.strategy.application.StrategyPortfolioContextProvider;
import com.qsp.strategy.domain.context.ExecutionMode;
import com.qsp.strategy.domain.context.ExitProfitInput;
import com.qsp.strategy.domain.context.ExitSourceIdentity;
import com.qsp.strategy.domain.context.PortfolioContext;
import com.qsp.strategy.domain.context.PositionContext;
import com.qsp.strategy.domain.context.TrailingPeakInput;
import com.qsp.strategy.domain.decision.ReasonCode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Read-only Strategy projection of Portfolio-owned current V021/V022 and persisted Position facts. */
public final class PersistedStrategyPortfolioContextProvider implements StrategyPortfolioContextProvider {
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final ActivePositionExitFacts facts;
    private final QualifiedTrailingPeaks peaks;

    public PersistedStrategyPortfolioContextProvider(PortfolioQueries portfolios, PositionQueries positions) {
        this(portfolios, positions, null);
    }

    public PersistedStrategyPortfolioContextProvider(PortfolioQueries portfolios, PositionQueries positions,
            ActivePositionExitFacts facts) {
        this(portfolios, positions, facts, null);
    }

    public PersistedStrategyPortfolioContextProvider(PortfolioQueries portfolios, PositionQueries positions,
            ActivePositionExitFacts facts, QualifiedTrailingPeaks peaks) {
        this.portfolios = Objects.requireNonNull(portfolios);
        this.positions = Objects.requireNonNull(positions);
        this.facts = facts;
        this.peaks = peaks;
    }

    @Override public List<UUID> originVersions(String symbol, ExecutionMode mode, String runScope) {
        return facts == null ? List.of() : facts.originVersions(new PortfolioScope(mode.name(), runScope), symbol);
    }

    @Override public Optional<Context> load(UUID version, String symbol, Instant asOf,
            ExecutionMode mode, String runScope) {
        return load(version, symbol, null, asOf, mode, runScope, "UNRESOLVED");
    }

    @Override public Optional<Context> load(UUID version, String symbol, String interval, Instant asOf,
            ExecutionMode mode, String runScope, String exitMode) {
        return load(version, symbol, interval, asOf, mode, runScope, exitMode, null, null);
    }

    @Override public Optional<Context> load(UUID version, String symbol, String interval, Instant asOf,
            ExecutionMode mode, String runScope, String exitMode,
            UUID configSnapshotId, String exitDefinitionReference) {
        Objects.requireNonNull(version); Objects.requireNonNull(symbol); Objects.requireNonNull(asOf);
        Objects.requireNonNull(mode); Objects.requireNonNull(exitMode);
        var scope = new PortfolioScope(mode.name(), runScope);
        if (facts == null || interval == null) return legacyEmpty(scope, asOf);
        var read = facts.read(scope, symbol, interval, asOf);
        if (read.isEmpty()) return Optional.empty();
        var source = read.orElseThrow();
        var valuation = source.valuation().orElse(null);
        var rates = source.rates().orElse(null);
        boolean consistent = valuation != null && valuation.request().marketInterval().equals(interval)
                && valuation.request().valuationAsOf().equals(asOf)
                && valuation.ledgerPortfolio() != null
                && valuation.ledgerPortfolio().equals(source.ledger())
                && rates.valuationAsOf().equals(asOf)
                && completeMembers(source.members(), valuation, rates);
        // A present but inconsistent V022 pair is still evidence for a typed HOLD.
        var targets = new ArrayList<PositionContext>();
        var admissions = new ArrayList<QualifiedTrailingPeaks.Candidate>();
        var sameBarFinancialEpochs = new ArrayList<QualifiedTrailingPeaks.Candidate>();
        for (var member : source.members()) {
            if (!member.symbol().equals(symbol) || !member.strategyVersionId().equals(version)
                    || !active(member.state())) continue;
            var input = operand(member, valuation, rates, source.conflictingCaptures(), consistent);
            TrailingPeakInput peak = null;
            if (exitMode.equals("TRAILING_PROFIT") && configSnapshotId != null
                    && exitDefinitionReference != null && peaks != null) {
                if (input.qualified() && active(member.state())) {
                    var prepared = peaks.prepare(source, member, configSnapshotId,
                            exitDefinitionReference, interval);
                    peak = prepared.status() == QualifiedTrailingPeaks.Status.FRESH
                            ? TrailingPeakInput.fresh(prepared.effectivePeakProfit(),
                                    prepared.effectivePeakCost(), prepared.candidate().semanticKeyHash())
                            : TrailingPeakInput.unavailable(TrailingPeakInput.Status.valueOf(
                                    prepared.status().name()));
                    if (prepared.candidate() != null) {
                        admissions.add(prepared.candidate());
                        if (prepared.candidate().sameBarNewFinancialEpoch())
                            sameBarFinancialEpochs.add(prepared.candidate());
                    }
                } else peak = TrailingPeakInput.unavailable(TrailingPeakInput.Status.NOT_READY);
            }
            targets.add(new PositionContext(member.positionId(), member.strategyVersionId(), member.symbol(),
                    member.remainingQuantity(), member.acquisitionCost(), member.averageEntryPrice(),
                    member.entryFeeQuoteValue(), member.openedAt(), member.highestPrice(),
                    member.highestProfitRate(), null, member.state(), exitMode, input, peak));
        }
        var aggregation = consistent ? valuation.portfolioAggregationReadiness() : null;
        boolean ready = aggregation != null && aggregation.status() == PortfolioValuationResult.Status.READY;
        var ledger = source.ledger();
        var context = new PortfolioContext(ledger.availableCapital(), ledger.frozenCapital(),
                ledger.positionCapital(), ledger.realizedPnL(), ready ? valuation.unrealizedPnL() : null,
                ready ? valuation.equity() : null, ready ? valuation.capitalUtilization() : null,
                (int) source.members().stream().filter(p -> active(p.state())).count());
        return Optional.of(new Context(targets, context,
                () -> { if (peaks != null) admissions.forEach(peaks::admit); },
                () -> { if (peaks != null) sameBarFinancialEpochs.forEach(peaks::admit); }));
    }

    private static boolean active(String state) {
        return state.equals("OPEN") || state.equals("DEEP_HOLD") || state.equals("PENDING_EXIT");
    }

    private static boolean completeMembers(List<PositionView> members,
            PortfolioValuationResult valuation, PositionNetProfitRateEvidence rates) {
        if (valuation.positions().size() != members.size() || rates.positions().size() != members.size())
            return false;
        var byId = new java.util.HashMap<UUID, PositionView>();
        for (var member : members)
            if (byId.putIfAbsent(member.positionId(), member) != null) return false;
        return valuation.positions().stream().allMatch(position ->
                    position.ledgerPosition().equals(byId.get(position.positionId())))
                && rates.positions().stream().allMatch(rate -> {
                    var member = byId.get(rate.positionId());
                    return member != null && rate.positionRevision() == member.revision()
                            && rate.strategyVersionId().equals(member.strategyVersionId());
                });
    }

    private static ExitProfitInput operand(PositionView member, PortfolioValuationResult valuation,
            PositionNetProfitRateEvidence rates, boolean conflicting, boolean consistent) {
        if (conflicting || valuation == null || rates == null)
            return unavailable(List.of(PortfolioValuationResult.Reason.INCONSISTENT_SNAPSHOT));
        var rate = rates.positions().stream().filter(p -> p.positionId().equals(member.positionId()))
                .findFirst().orElse(null);
        var financial = valuation.positions().stream().filter(p -> p.positionId().equals(member.positionId()))
                .findFirst().orElse(null);
        if (!consistent || rate == null || financial == null || !financial.ledgerPosition().equals(member)
                || rate.positionRevision() != member.revision()
                || !rate.strategyVersionId().equals(member.strategyVersionId()))
            return unavailableWithProof(List.of(PortfolioValuationResult.Reason.INCONSISTENT_SNAPSHOT),
                    member, valuation, rates, rate);
        if (rate.kind() == PositionNetProfitRateEvidence.Kind.UNAVAILABLE)
            return unavailableWithProof(rate.reasons(), member, valuation, rates, rate);
        if (rate.kind() != PositionNetProfitRateEvidence.Kind.CURRENT_ESTIMATED_FULL_POSITION
                || !active(member.state()) || member.remainingQuantity().signum() <= 0
                || rate.originalAcquisitionCost() == null
                || rate.originalAcquisitionCost().signum() <= 0
                || rate.originalAcquisitionCost().compareTo(member.acquisitionCost()) != 0
                || rate.netProfit() == null || financial.totalPositionPnL() == null
                || rate.netProfit().compareTo(financial.totalPositionPnL()) != 0
                || rate.appliedFinancialPnL() == null || rate.marketFact() == null
                || rate.feeFact() == null || rate.quoteProof() == null || rate.runProof() == null
                || valuation.ledgerCapturedAt() == null)
            return unavailableWithProof(List.of(PortfolioValuationResult.Reason.INCONSISTENT_SNAPSHOT),
                    member, valuation, rates, rate);
        var applied = rate.appliedFinancialPnL();
        var market = rate.marketFact();
        var fee = rate.feeFact();
        var request = valuation.request();
        if (!request.kind().equals(com.qsp.portfolio.api.PortfolioValuationRequest.Kind
                    .CURRENT_LEDGER_AT_MARKET_BOUNDARY)
                || !rate.returnPolicyId().equals("QSP-05F-v1.2-RETURN-1")
                || applied.portfolioRevision() != rates.portfolioRevision()
                || applied.positionRevision() != member.revision()
                || applied.acquisitionCost().compareTo(member.acquisitionCost()) != 0
                || applied.remainingCostBasis().compareTo(member.remainingCostBasis()) != 0
                || applied.appliedRealizedPnL().compareTo(member.realizedPnL()) != 0
                || financial.provenRealizedPnL() == null || financial.unrealizedPnL() == null
                || financial.provenRealizedPnL().compareTo(applied.appliedRealizedPnL()) != 0
                || rate.netProfit().compareTo(
                        applied.appliedRealizedPnL().add(financial.unrealizedPnL())) != 0
                || !market.symbol().equals(member.symbol())
                || !market.interval().equals(request.marketInterval())
                || !market.valuationAsOf().equals(request.valuationAsOf())
                || market.closeTime().isAfter(request.valuationAsOf())
                || market.firstAcceptedClosedAt().isAfter(request.valuationAsOf())
                || !fee.marketPriceFact().equals(market)
                || !fee.strategyVersionId().equals(member.strategyVersionId())
                || !fee.symbol().equals(member.symbol())
                || !fee.executionMode().equals(request.executionMode())
                || !fee.runScope().equals(request.runScope())
                || !fee.runIdentity().equals(request.runIdentity())
                || !fee.valuationAsOf().equals(request.valuationAsOf())
                || !rate.quoteProof().symbol().equals(member.symbol())
                || !rate.quoteProof().quoteCurrency().equals(
                        valuation.ledgerPortfolio().accountingCurrency())
                || !rate.runProof().scope().equals(new PortfolioScope(
                        request.executionMode(), request.runScope()))
                || !rate.runProof().runIdentity().equals(request.runIdentity()))
            return unavailableWithProof(List.of(PortfolioValuationResult.Reason.INCONSISTENT_SNAPSHOT),
                    member, valuation, rates, rate);
        // V022 read verifies immutable JSON/hash and NUMERIC; this excludes snapshotId from
        // the semantic source proof while retaining underlying financial/source content.
        String sourceHash = ExitSourceContent.hash(valuation, rates);
        var identity = identity(member, valuation, rates, rate);
        return ExitProfitInput.qualified(rate.originalAcquisitionCost(), rate.netProfit(),
                sourceHash, identity, ExitSourceContent.peakHash(member));
    }

    private static ExitProfitInput unavailableWithProof(List<PortfolioValuationResult.Reason> causes,
            PositionView member, PortfolioValuationResult valuation,
            PositionNetProfitRateEvidence rates,
            PositionNetProfitRateEvidence.PositionRate rate) {
        var classified = unavailable(causes);
        return ExitProfitInput.unavailable(classified.unavailablePrimary(),
                classified.unavailableSecondary(), classified.sourceReasons(),
                ExitSourceContent.hash(valuation, rates), identity(member, valuation, rates, rate),
                ExitSourceContent.peakHash(member));
    }

    private static ExitSourceIdentity identity(PositionView member, PortfolioValuationResult valuation,
            PositionNetProfitRateEvidence rates,
            PositionNetProfitRateEvidence.PositionRate rate) {
        var request = valuation.request();
        var financial = valuation.positions().stream()
                .filter(p -> p.positionId().equals(member.positionId())).findFirst().orElse(null);
        var market = rate != null && rate.marketFact() != null ? rate.marketFact()
                : financial == null ? null : financial.marketFact();
        var fee = rate != null && rate.feeFact() != null ? rate.feeFact()
                : financial == null ? null : financial.feeFact();
        var quote = rate != null && rate.quoteProof() != null ? rate.quoteProof()
                : financial == null ? null : financial.quoteProof();
        var run = rate != null && rate.runProof() != null ? rate.runProof() : valuation.runProof();
        return new ExitSourceIdentity(rates.snapshotId(), rates.portfolioId(), member.revision(),
                rates.portfolioRevision(), request.executionMode(), request.runScope(),
                member.symbol(), request.marketInterval(), rates.valuationAsOf(),
                valuation.ledgerCapturedAt(), market == null ? null : market.id(),
                fee == null ? null : fee.snapshotId(),
                quote == null ? null : quote.sourceFactId(),
                run == null ? null : run.sourceFactId());
    }

    static ExitProfitInput unavailable(List<PortfolioValuationResult.Reason> causes) {
        var categories = EnumSet.noneOf(ReasonCode.class);
        boolean invalid = causes.isEmpty();
        for (var cause : causes) {
            switch (cause) {
                case PENDING_FEE_VALUATION, PENDING_EXIT_FEE_ESTIMATE ->
                    categories.add(ReasonCode.FEE_VALUATION_PENDING);
                case PENDING_MARKET_VALUATION -> categories.add(ReasonCode.MARKET_VALUATION_NOT_READY);
                case PENDING_AUTHORITY, INCOMPLETE_EXECUTION_FACTS, STALE_EXIT_FLOW ->
                    categories.add(ReasonCode.AUTHORITY_NOT_READY);
                case CURRENCY_PROOF_UNAVAILABLE -> categories.add(ReasonCode.QUOTE_PROOF_NOT_READY);
                default -> invalid = true;
            }
        }
        var sorted = categories.stream().sorted(Comparator.comparing(Enum::name)).toList();
        ReasonCode primary = !invalid && sorted.size() == 1 ? sorted.getFirst() : ReasonCode.PNL_NOT_READY;
        var secondary = primary == ReasonCode.PNL_NOT_READY ? sorted : List.<ReasonCode>of();
        var original = causes.stream().map(Enum::name).distinct().sorted().toList();
        return ExitProfitInput.unavailable(primary, secondary, original);
    }

    private Optional<Context> legacyEmpty(PortfolioScope scope, Instant asOf) {
        var portfolio = portfolios.byScope(scope);
        if (portfolio.isEmpty()) return Optional.empty();
        var p = portfolio.orElseThrow();
        var snapshot = portfolios.snapshotAt(p.portfolioId(), asOf);
        if (snapshot.isEmpty()) return Optional.empty();
        var s = snapshot.orElseThrow();
        if (positions.activeCount(p.portfolioId()) != 0 || s.activePositionCount() != 0
                || s.positionCapital().signum() != 0 || p.positionCapital().signum() != 0
                || s.capitalUtilization().isEmpty() || s.revision() != p.revision()) return Optional.empty();
        return Optional.of(new Context(List.of(), new PortfolioContext(s.availableCapital(),
                s.frozenCapital(), s.positionCapital(), s.realizedPnL(), s.unrealizedPnL(),
                s.equity(), s.capitalUtilization().orElseThrow(), s.activePositionCount())));
    }
}
