package com.qsp.trading.application;

import com.qsp.portfolio.api.PortfolioFillSettlements;
import com.qsp.portfolio.api.PositionCommands;
import com.qsp.trading.domain.*;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Explicitly constructed by controlled tests; no production bean, consumer or gateway. */
public final class ExecutionObservationApplicationService {
    private final OrderStore orders;
    private final ExecutionRequestStore requests;
    private final TradingIntentStore intents;
    private final PortfolioFillSettlements portfolio;
    private final PositionCommands positions;
    private final TransactionTemplate transactions;

    public ExecutionObservationApplicationService(OrderStore orders, ExecutionRequestStore requests,
            TradingIntentStore intents, PlatformTransactionManager manager) {
        this(orders, requests, intents, null, null, manager);
    }

    public ExecutionObservationApplicationService(OrderStore orders, ExecutionRequestStore requests,
            TradingIntentStore intents, PortfolioFillSettlements portfolio,
            PositionCommands positions, PlatformTransactionManager manager) {
        this.orders = Objects.requireNonNull(orders);
        this.requests = Objects.requireNonNull(requests);
        this.intents = Objects.requireNonNull(intents);
        this.portfolio = portfolio;
        this.positions = positions;
        this.transactions = new TransactionTemplate(Objects.requireNonNull(manager));
    }

    public Order createFromAdmittedRequest(UUID requestId, UUID proposedOrderId, Instant createdAt) {
        Objects.requireNonNull(requestId); Objects.requireNonNull(proposedOrderId);
        Objects.requireNonNull(createdAt);
        return transactions.execute(status -> {
            var request = requests.byId(requestId).orElseThrow(() -> new OrderConflictException("missing Request"));
            if (request.side() == ExecutionSide.SELL) {
                if (portfolio == null || positions == null)
                    throw new OrderConflictException("CLOSE Order requires Portfolio exit authority");
                portfolio.lockCapitalScope(request.portfolioId());
            }
            var existing = orders.byRequest(requestId);
            if (existing.isPresent()) {
                var canonical = existing.orElseThrow();
                if (!canonical.orderId().equals(proposedOrderId)
                        || !canonical.clientOrderId().equals(request.clientOrderId())
                        || !canonical.tradingIntentId().equals(request.tradingIntentId()))
                    throw new OrderConflictException("conflicting logical Order identity");
                if (canonical.side() == ExecutionSide.SELL)
                    positions.bindExitOrder(canonical.positionId(), canonical.tradingIntentId(), canonical.orderId());
                return canonical;
            }
            var intent = intents.byId(request.tradingIntentId()).orElseThrow(
                    () -> new OrderConflictException("missing Intent"));
            var proposal = Order.fromRequest(proposedOrderId, request, intent, createdAt);
            if (proposal.side() == ExecutionSide.SELL)
                positions.bindExitOrder(proposal.positionId(), proposal.tradingIntentId(), proposal.orderId());
            Order inserted = orders.insertOrExisting(proposal);
            return inserted;
        });
    }

    public Order observe(UUID orderId, long expectedRevision, OrderObservation observation) {
        Objects.requireNonNull(orderId); Objects.requireNonNull(observation);
        return transactions.execute(status -> {
            var current = orders.byId(orderId).orElseThrow(() -> new OrderConflictException("missing Order"));
            var next = current.observe(observation);
            if (next == current) return current;
            if (current.revision() != expectedRevision)
                throw new OrderConflictException("stale Order revision");
            if (!orders.saveRevision(next, expectedRevision))
                throw new OrderConflictException("Order revision changed");
            return next;
        });
    }

    public Order observeIncompleteLocalCoverage(UUID orderId, long expectedRevision,
            BigDecimal localQuantity, BigDecimal localQuote, Instant at) {
        return transactions.execute(status -> {
            var current = orders.byId(orderId).orElseThrow(() -> new OrderConflictException("missing Order"));
            if (current.revision() != expectedRevision) throw new OrderConflictException("stale Order revision");
            var next = current.observeIncompleteLocalCoverage(localQuantity, localQuote, at);
            if (!orders.saveRevision(next, expectedRevision))
                throw new OrderConflictException("Order revision changed");
            return next;
        });
    }
}
