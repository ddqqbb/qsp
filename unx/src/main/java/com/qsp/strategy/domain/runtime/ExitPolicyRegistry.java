package com.qsp.strategy.domain.runtime;

import com.qsp.strategy.domain.version.ExitMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Fixed V1 pure policies, resolved by the originating frozen definition mode. */
public final class ExitPolicyRegistry {
    private final Map<ExitMode, ExitPolicy> policies;

    public ExitPolicyRegistry(List<ExitPolicy> policies) {
        var indexed = new EnumMap<ExitMode, ExitPolicy>(ExitMode.class);
        for (var policy : List.copyOf(policies)) {
            if (indexed.putIfAbsent(policy.mode(), policy) != null)
                throw new IllegalArgumentException("duplicate exit policy: " + policy.mode());
        }
        this.policies = Map.copyOf(indexed);
    }

    public static ExitPolicyRegistry v1() {
        return new ExitPolicyRegistry(List.of(new FixedProfitExitPolicy(),
                new SignalAndProfitExitPolicy(), new TrailingProfitExitPolicy()));
    }

    public ExitPolicy resolve(ExitMode mode) {
        var policy = policies.get(mode);
        if (policy == null) throw new IllegalArgumentException("missing exit policy: " + mode);
        return policy;
    }
}
