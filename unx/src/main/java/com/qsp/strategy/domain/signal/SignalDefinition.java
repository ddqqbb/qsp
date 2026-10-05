package com.qsp.strategy.domain.signal;

import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

/** Immutable V1 normalized weighted sum definition. W05 owns freeze and hash. */
public record SignalDefinition(String schemaVersion, List<IndicatorRequirement> indicatorRequirements,
        List<ComponentDefinition> components, BigDecimal greenThreshold, BigDecimal redThreshold) {
    public SignalDefinition {
        if (schemaVersion == null || schemaVersion.isBlank() || indicatorRequirements == null
                || components == null || components.isEmpty() || greenThreshold == null || redThreshold == null
                || redThreshold.compareTo(BigDecimal.ONE.negate()) < 0
                || redThreshold.compareTo(greenThreshold) >= 0
                || greenThreshold.compareTo(BigDecimal.ONE) > 0)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        var aliases = new TreeMap<String, IndicatorRequirement>();
        for (var requirement : indicatorRequirements) {
            if (requirement == null || aliases.putIfAbsent(requirement.alias(), requirement) != null)
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        }
        var keys = new TreeSet<ComponentKey>();
        var ordered = new ArrayList<ComponentDefinition>();
        var weightSum = BigDecimal.ZERO;
        for (var component : components) {
            if (component == null || !keys.add(component.key()))
                throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
            for (var alias : component.requiredIndicatorAliases()) {
                var requirement = aliases.get(alias);
                if (requirement == null || !requirement.required())
                    throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
            }
            weightSum = weightSum.add(component.weight());
            ordered.add(component);
        }
        if (weightSum.compareTo(BigDecimal.ONE) != 0)
            throw new InvalidSignalException(InvalidSignalException.Reason.INVALID_DEFINITION);
        ordered.sort(Comparator.comparing(ComponentDefinition::key));
        indicatorRequirements = List.copyOf(aliases.values());
        components = List.copyOf(ordered);
        greenThreshold = greenThreshold.stripTrailingZeros();
        redThreshold = redThreshold.stripTrailingZeros();
    }
}
