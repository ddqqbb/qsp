package com.qsp.trading.application;

import com.qsp.market.api.MarketDataQuality;
import com.qsp.market.api.MarketConnectionState;
import com.qsp.market.api.MarketReadiness;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.api.MarketStatusView;
import com.qsp.portfolio.api.PortfolioQueries;
import com.qsp.portfolio.api.PositionCapacityAuthority;
import com.qsp.portfolio.api.PositionQueries;
import com.qsp.trading.domain.ExecutionMode;
import com.qsp.trading.domain.TradingAction;
import com.qsp.trading.domain.TradingIntent;
import com.qsp.trading.domain.TradingIntentState;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Read-only pre-admission snapshot. No decision here reserves a capital or Position slot. */
public final class TradeEligibilityService {
    private final TradingIntentStore intents;
    private final MarketStatusQueryService markets;
    private final PortfolioQueries portfolios;
    private final PositionQueries positions;
    private final PositionCapacityAuthority capacity;
    private final ExecutionPermissionProvider permissions;
    private final AccountReadinessProvider accounts;
    private final SymbolTradingRulesProvider rules;
    private final CloseSafetyPolicy closePolicy;

    public TradeEligibilityService(TradingIntentStore intents, MarketStatusQueryService markets,
            PortfolioQueries portfolios, PositionQueries positions, PositionCapacityAuthority capacity,
            ExecutionPermissionProvider permissions, AccountReadinessProvider accounts,
            SymbolTradingRulesProvider rules, CloseSafetyPolicy closePolicy) {
        this.intents = Objects.requireNonNull(intents); this.markets = Objects.requireNonNull(markets);
        this.portfolios = Objects.requireNonNull(portfolios); this.positions = Objects.requireNonNull(positions);
        this.capacity = Objects.requireNonNull(capacity); this.permissions = Objects.requireNonNull(permissions);
        this.accounts = Objects.requireNonNull(accounts); this.rules = Objects.requireNonNull(rules);
        this.closePolicy = Objects.requireNonNull(closePolicy);
    }

    public TradeEligibilityResult evaluate(UUID intentId, EligibilityContext context) {
        Objects.requireNonNull(intentId); Objects.requireNonNull(context);
        TradingIntent intent = intents.byId(intentId).orElseThrow(() ->
                new IllegalArgumentException("persisted TradingIntent not found"));
        var facts = new LinkedHashMap<String, String>();
        facts.put("intentRevision", Long.toString(intent.revision()));
        if (context.checkedAt().isBefore(intent.updatedAt())
                || intent.state() != TradingIntentState.CREATED && intent.state() != TradingIntentState.ELIGIBLE
                || intent.action() == TradingAction.OPEN_POSITION && intent.targetPositionId() != null
                || intent.action() == TradingAction.CLOSE_POSITION && intent.targetPositionId() == null)
            return reject(intent, context, facts, EligibilityReason.INVALID_TRADING_INTENT);

        var permission = permissions.snapshot(intent, context.checkedAt());
        if (permission == null || !observed(permission.asOf(), context.checkedAt(), context.maxRulesAge())
                || permission.source() == null || permission.source().isBlank())
            return reject(intent, context, facts, EligibilityReason.STRATEGY_NOT_EXECUTABLE);
        facts.put("permissionSource", permission.source());
        if (!permission.modeCapable())
            return reject(intent, context, facts, EligibilityReason.INVALID_TRADING_INTENT);
        if (intent.executionMode() == ExecutionMode.LIVE && !permission.liveEnabled())
            return reject(intent, context, facts, EligibilityReason.LIVE_TRADING_DISABLED);
        if (!permission.strategyExecutable())
            return reject(intent, context, facts, EligibilityReason.STRATEGY_NOT_EXECUTABLE);
        if (!permission.symbolEnabled())
            return reject(intent, context, facts, EligibilityReason.SYMBOL_DISABLED);

        MarketStatusView market = markets.status(intent.symbol(), context.interval()).orElse(null);
        boolean marketCredible = market != null && intent.symbol().equals(market.symbol())
                && context.interval().equals(market.interval())
                && observed(market.lastCheckedAt(), context.checkedAt(), context.maxMarketAge())
                && market.latestClosedKlineCloseTime() != null
                && !market.latestClosedKlineCloseTime().isAfter(context.checkedAt())
                && !market.hasGap() && !market.conflict()
                && market.connectionState() == MarketConnectionState.CONNECTED
                && market.dataQuality() == MarketDataQuality.HEALTHY;
        boolean marketUsable = marketCredible && market.readiness() == MarketReadiness.READY;
        if (market != null) {
            facts.put("marketReadiness", market.readiness().name());
            facts.put("marketConnection", market.connectionState().name());
            facts.put("marketDataQuality", market.dataQuality().name());
            if (market.lastCheckedAt() != null) facts.put("marketAsOf", market.lastCheckedAt().toString());
        }
        boolean controlledDegradedClose = marketCredible && market.readiness() == MarketReadiness.DEGRADED
                && intent.action() == TradingAction.CLOSE_POSITION
                && closePolicy.permitsDegradedMarket(intent, market, context.checkedAt());
        if (!marketUsable && !controlledDegradedClose)
            return reject(intent, context, facts, EligibilityReason.MARKET_DATA_NOT_READY);

        if (intent.executionMode() == ExecutionMode.LIVE) {
            var account = accounts.snapshot(intent, context.checkedAt());
            if (account == null || !observed(account.asOf(), context.checkedAt(), context.maxRulesAge())
                    || account.source() == null || account.source().isBlank() || !account.ready())
                return reject(intent, context, facts, EligibilityReason.ACCOUNT_NOT_READY);
            facts.put("accountSource", account.source());
            facts.put("reconciled", Boolean.toString(account.reconciled()));
            if (!account.reconciled() && (intent.action() == TradingAction.OPEN_POSITION
                    || !closePolicy.permitsReconciliationExit(intent, context.checkedAt())))
                return reject(intent, context, facts, EligibilityReason.RECONCILIATION_IN_PROGRESS);
            if (intent.action() == TradingAction.CLOSE_POSITION && !account.exitQuantityConfirmed())
                return reject(intent, context, facts, EligibilityReason.POSITION_NOT_SELLABLE);
        }

        var portfolio = portfolios.byId(intent.portfolioId()).orElse(null);
        if (portfolio == null || portfolio.scope() == null
                || !intent.executionMode().name().equals(portfolio.scope().executionMode())
                || portfolio.accountingCurrency() == null || portfolio.accountingCurrency().isBlank())
            return reject(intent, context, facts, EligibilityReason.INVALID_TRADING_INTENT);
        facts.put("portfolioRevision", Long.toString(portfolio.revision()));
        facts.put("accountingCurrency", portfolio.accountingCurrency());

        BigDecimal quantity;
        if (intent.action() == TradingAction.OPEN_POSITION) {
            BigDecimal required = intent.requestedQuoteAmount();
            if (required == null || required.signum() <= 0)
                return reject(intent, context, facts, EligibilityReason.INSUFFICIENT_ORDER_AMOUNT);
            facts.put("requiredCapital", required.toPlainString());
            if (portfolio.availableCapital() == null)
                return reject(intent, context, facts, EligibilityReason.NO_AVAILABLE_CAPITAL);
            facts.put("availableCapital", portfolio.availableCapital().toPlainString());
            if (portfolio.availableCapital().compareTo(required) < 0)
                return reject(intent, context, facts, EligibilityReason.NO_AVAILABLE_CAPITAL);
            long active = positions.activeCount(intent.portfolioId());
            var max = capacity.maxActivePositions(intent.portfolioId());
            facts.put("activePositionCount", Long.toString(active));
            if (max.isEmpty() || max.getAsInt() <= 0 || active < 0)
                return reject(intent, context, facts, EligibilityReason.POSITION_LIMIT_REACHED);
            facts.put("maxActivePositions", Integer.toString(max.getAsInt()));
            if (active >= max.getAsInt())
                return reject(intent, context, facts, EligibilityReason.POSITION_LIMIT_REACHED);
            quantity = null;
        } else {
            var position = positions.byPositionId(intent.targetPositionId()).orElse(null);
            if (position == null || !intent.portfolioId().equals(position.portfolioId()))
                return reject(intent, context, facts, EligibilityReason.POSITION_NOT_FOUND);
            facts.put("positionId", position.positionId().toString());
            facts.put("positionState", position.state());
            facts.put("positionRevision", Long.toString(position.revision()));
            if (!intent.symbol().equals(position.symbol()))
                return reject(intent, context, facts, EligibilityReason.SYMBOL_MISMATCH);
            if (!intent.strategyVersionId().equals(position.strategyVersionId()))
                return reject(intent, context, facts, EligibilityReason.STRATEGY_VERSION_MISMATCH);
            if ("PENDING_EXIT".equals(position.state()))
                return reject(intent, context, facts, EligibilityReason.POSITION_ALREADY_EXITING);
            if (!"OPEN".equals(position.state()) && !"DEEP_HOLD".equals(position.state()))
                return reject(intent, context, facts, EligibilityReason.POSITION_NOT_SELLABLE);
            quantity = intent.requestedQuantity() == null ? position.remainingQuantity() : intent.requestedQuantity();
            if (position.remainingQuantity() == null || quantity == null || quantity.signum() <= 0
                    || quantity.compareTo(position.remainingQuantity()) > 0)
                return reject(intent, context, facts, EligibilityReason.POSITION_NOT_SELLABLE);
            facts.put("remainingQuantity", position.remainingQuantity().toPlainString());
        }

        var rule = rules.rules(intent.symbol(), intent.executionMode(), context.checkedAt()).orElse(null);
        if (!validRules(rule, intent.symbol(), context))
            return reject(intent, context, facts, EligibilityReason.EXCHANGE_RULE_NOT_READY);
        facts.put("rulesSource", rule.source()); facts.put("rulesRevision", rule.revision());
        if (!portfolio.accountingCurrency().equals(rule.quoteCurrency()))
            return reject(intent, context, facts, EligibilityReason.INVALID_TRADING_INTENT);
        BigDecimal normalized = quantity == null
                ? intent.requestedQuoteAmount().divideToIntegralValue(
                        rule.referencePrice().multiply(rule.stepSize())).multiply(rule.stepSize())
                : quantity.divideToIntegralValue(rule.stepSize()).multiply(rule.stepSize());
        if (quantity == null && intent.requestedQuantity() != null)
            normalized = normalized.min(intent.requestedQuantity().divideToIntegralValue(rule.stepSize())
                    .multiply(rule.stepSize()));
        facts.put("normalizedQuantity", normalized.toPlainString());
        BigDecimal notional = normalized.multiply(rule.referencePrice());
        facts.put("normalizedNotional", notional.toPlainString());
        if (normalized.signum() <= 0 || normalized.compareTo(rule.minQuantity()) < 0
                || notional.compareTo(rule.minNotional()) < 0)
            return reject(intent, context, facts, intent.action() == TradingAction.CLOSE_POSITION
                    ? EligibilityReason.POSITION_NOT_SELLABLE : EligibilityReason.INSUFFICIENT_ORDER_AMOUNT);
        if (normalized.compareTo(rule.maxQuantity()) > 0)
            return reject(intent, context, facts, EligibilityReason.EXCHANGE_FILTER_REJECTED);
        var candidate = new NormalizedExecutionCandidate(intent.tradingIntentId(), quantity, normalized,
                notional, rule.referencePrice(), rule.source(), rule.revision());
        return new TradeEligibilityResult(intent.tradingIntentId(), intent.revision(), true,
                EligibilityReason.ELIGIBLE, List.of(EligibilityReason.ELIGIBLE), context.checkedAt(), facts, candidate);
    }

    /** Explicit audit operation; recomputation and revision CAS bind outcome to current facts. */
    public TradingIntent recordOutcome(TradeEligibilityResult outcome, EligibilityContext context) {
        Objects.requireNonNull(outcome); Objects.requireNonNull(context);
        TradeEligibilityResult fresh = evaluate(outcome.tradingIntentId(), context);
        if (!fresh.equals(outcome) || !fresh.checkedAt().equals(context.checkedAt())
                || fresh.primaryReasonCode() == EligibilityReason.INVALID_TRADING_INTENT)
            throw new IllegalStateException("stale or untrusted eligibility outcome");
        TradingIntent current = intents.byId(outcome.tradingIntentId()).orElseThrow();
        if (current.revision() != outcome.intentRevision()) throw new IllegalStateException("Intent revision changed");
        if (outcome.eligible() && current.state() == TradingIntentState.ELIGIBLE) return current;
        TradingIntent updated = outcome.eligible() ? current.eligible(context.checkedAt())
                : current.reject(outcome.primaryReasonCode().intentCode(),
                        outcome.reasonCodes().stream().map(EligibilityReason::intentCode).toList(), context.checkedAt());
        if (!intents.saveRevision(updated, current.revision())) throw new IllegalStateException("Intent CAS conflict");
        return updated;
    }

    private static TradeEligibilityResult reject(TradingIntent intent, EligibilityContext context,
            LinkedHashMap<String, String> facts, EligibilityReason reason) {
        return new TradeEligibilityResult(intent.tradingIntentId(), intent.revision(), false,
                reason, List.of(reason), context.checkedAt(), facts, null);
    }
    private static boolean observed(Instant at, Instant now, java.time.Duration age) {
        return at != null && !at.isAfter(now) && !at.isBefore(now.minus(age));
    }
    private static boolean validRules(SymbolTradingRulesProvider.SymbolTradingRules r, String symbol,
            EligibilityContext context) {
        return r != null && symbol.equals(r.symbol()) && r.quoteCurrency() != null
                && !r.quoteCurrency().isBlank() && r.source() != null && !r.source().isBlank()
                && r.revision() != null && !r.revision().isBlank()
                && observed(r.asOf(), context.checkedAt(), context.maxRulesAge())
                && observed(r.priceAsOf(), context.checkedAt(), context.maxMarketAge())
                && positive(r.minQuantity()) && positive(r.maxQuantity()) && positive(r.stepSize())
                && positive(r.minNotional()) && positive(r.tickSize()) && positive(r.referencePrice())
                && r.maxQuantity().compareTo(r.minQuantity()) >= 0;
    }
    private static boolean positive(BigDecimal v) { return v != null && v.signum() > 0; }
}
