package com.qsp.strategy.domain.signal;

import java.math.BigDecimal;
import java.util.List;
import java.util.TreeSet;

/** Serializable rule identity and required aliases; no executable code in a definition. */
public record ComponentDefinition(ComponentKey key, String evaluatorId, BigDecimal weight,
        List<String> requiredIndicatorAliases) {
    public ComponentDefinition {
        if (key == null || evaluatorId == null || !evaluatorId.matches("[A-Za-z][A-Za-z0-9._-]*")
                || weight == null || weight.compareTo(BigDecimal.ZERO) < 0
                || weight.compareTo(BigDecimal.ONE) > 0 || requiredIndicatorAliases == null)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        var aliases = new TreeSet<String>();
        for (var alias : requiredIndicatorAliases) {
            if (alias == null || !alias.matches("[A-Za-z][A-Za-z0-9]*(\\.[A-Za-z][A-Za-z0-9]*)*")
                    || !aliases.add(alias))
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        }
        weight = weight.stripTrailingZeros();
        requiredIndicatorAliases = List.copyOf(aliases);
    }
}
