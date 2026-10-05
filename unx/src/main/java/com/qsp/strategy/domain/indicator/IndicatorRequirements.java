package com.qsp.strategy.domain.indicator;

import java.util.List;
import java.util.TreeMap;
import java.util.HashMap;

/** Canonical configuration validation shared by the Engine and history loader. */
public final class IndicatorRequirements {
    private IndicatorRequirements() { }

    public static TreeMap<IndicatorKey, Entry> canonical(List<IndicatorRequirement> requirements) {
        if (requirements == null)
            throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_REQUIREMENTS);
        var aliases = new HashMap<String, IndicatorRequirement>();
        var definitions = new TreeMap<IndicatorKey, Entry>();
        for (var requirement : requirements) {
            if (requirement == null || aliases.putIfAbsent(requirement.alias(), requirement) != null)
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_REQUIREMENTS);
            var key = requirement.definition().key();
            var previous = definitions.get(key);
            if (previous != null && !previous.definition().equals(requirement.definition()))
                throw new InvalidIndicatorException(InvalidIndicatorException.Reason.INVALID_REQUIREMENTS);
            definitions.put(key, new Entry(requirement.definition(),
                    requirement.required() || previous != null && previous.required()));
        }
        return definitions;
    }

    public record Entry(IndicatorDefinition definition, boolean required) { }
}
