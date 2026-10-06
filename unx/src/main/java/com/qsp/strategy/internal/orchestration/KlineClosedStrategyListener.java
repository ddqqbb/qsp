package com.qsp.strategy.internal.orchestration;

import com.qsp.market.api.KlineClosedEvent;
import com.qsp.strategy.application.StrategyEvaluationOrchestrator;
import java.util.Objects;
import org.springframework.modulith.events.ApplicationModuleListener;

/** Committed Market event entry; application layer owns the evaluation. */
public class KlineClosedStrategyListener {
    private final StrategyEvaluationOrchestrator orchestrator;

    public KlineClosedStrategyListener(StrategyEvaluationOrchestrator orchestrator) {
        this.orchestrator = Objects.requireNonNull(orchestrator);
    }

    @ApplicationModuleListener
    public void onClosed(KlineClosedEvent event) {
        orchestrator.onClosed(event);
    }
}
