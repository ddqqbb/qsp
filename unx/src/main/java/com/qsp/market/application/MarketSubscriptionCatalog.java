package com.qsp.market.application;

import com.qsp.market.domain.MarketInterval;
import com.qsp.market.domain.MarketSymbol;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Configured public Market read scopes, independent of runtime connection state. */
public final class MarketSubscriptionCatalog {
    private final Set<MarketSubscription> subscriptions;

    public MarketSubscriptionCatalog(List<String> symbols, List<String> intervals) {
        this.subscriptions = symbols.stream().map(MarketSymbol::new)
                .flatMap(symbol -> intervals.stream().map(interval ->
                        new MarketSubscription(symbol, MarketInterval.fromExternalValue(interval))))
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean supports(MarketSubscription subscription) {
        return subscriptions.contains(subscription);
    }

    public List<CanonicalScope> scopes() {
        return subscriptions.stream().map(scope -> new CanonicalScope(scope.symbol().value(),
                scope.interval().externalValue())).sorted((left, right) ->
                (left.symbol() + left.interval()).compareTo(right.symbol() + right.interval())).toList();
    }

    public CanonicalScope require(String symbol, String interval) {
        MarketSubscription scope = new MarketSubscription(new MarketSymbol(symbol),
                MarketInterval.fromExternalValue(interval));
        if (!supports(scope)) throw new IllegalArgumentException("Unsupported market subscription");
        return new CanonicalScope(scope.symbol().value(), scope.interval().externalValue());
    }

    public record CanonicalScope(String symbol, String interval) { }
}
