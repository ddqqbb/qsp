package com.qsp.market.internal.web;

import com.qsp.infrastructure.web.ApiException;
import com.qsp.infrastructure.web.CursorPageResponse;
import com.qsp.infrastructure.web.PageSize;
import com.qsp.market.api.ClosedKlineQuery;
import com.qsp.market.api.MarketKlineView;
import com.qsp.market.api.MarketQueryService;
import com.qsp.market.api.MarketStatusQueryService;
import com.qsp.market.api.MarketStatusView;
import com.qsp.market.application.MarketSubscriptionCatalog;
import java.time.Instant;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Read-only HTTP adapter. It has no recovery, provider, repository or event dependency. */
@RestController
@RequestMapping("/api/v1/market")
@ConditionalOnProperty(name = "spring.datasource.url")
public final class MarketReadController {
    private final MarketQueryService queries;
    private final MarketStatusQueryService statuses;
    private final MarketSubscriptionCatalog catalog;

    public MarketReadController(MarketQueryService queries, MarketStatusQueryService statuses,
            MarketSubscriptionCatalog catalog) {
        this.queries = queries;
        this.statuses = statuses;
        this.catalog = catalog;
    }

    @GetMapping("/status")
    public MarketStatusView status(@RequestParam String symbol, @RequestParam String interval) {
        var scope = scope(symbol, interval);
        return statuses.status(scope.symbol(), scope.interval())
                .orElseThrow(ApiException::validationFailed);
    }

    @GetMapping("/klines")
    public CursorPageResponse<MarketKlineView> history(@RequestParam String symbol,
            @RequestParam String interval, @RequestParam Instant from, @RequestParam Instant to,
            @RequestParam(required = false) Integer limit, @RequestParam(required = false) String cursor) {
        var scope = scope(symbol, interval);
        int pageSize = PageSize.of(limit).value();
        if (!from.isBefore(to)) throw ApiException.validationFailed();
        if (cursor != null && cursor.isBlank()) throw ApiException.validationFailed();
        var page = queries.closedKlines(new ClosedKlineQuery(scope.symbol(),
                scope.interval(), from, to, pageSize, cursor));
        return new CursorPageResponse<>(page.items(), page.nextCursor(), page.nextCursor() != null, pageSize);
    }

    @GetMapping("/klines/latest-closed")
    public ResponseEntity<MarketKlineView> latestClosed(@RequestParam String symbol,
            @RequestParam String interval) {
        var scope = scope(symbol, interval);
        return queries.latestClosedKline(scope.symbol(), scope.interval())
                .map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    private MarketSubscriptionCatalog.CanonicalScope scope(String symbol, String interval) {
        try {
            return catalog.require(symbol, interval);
        } catch (IllegalArgumentException exception) {
            // The common envelope deliberately does not echo the rejected value.
        }
        throw ApiException.validationFailed();
    }
}
