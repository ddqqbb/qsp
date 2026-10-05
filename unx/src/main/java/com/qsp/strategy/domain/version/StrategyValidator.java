package com.qsp.strategy.domain.version;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.indicator.IndicatorCalculatorRegistry;
import com.qsp.strategy.domain.indicator.IndicatorRequirements;
import com.qsp.strategy.domain.signal.SignalComponentEvaluatorRegistry;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;

/** Checks a constructed typed Draft without running any strategy calculation. */
public final class StrategyValidator {
    private final IndicatorCalculatorRegistry calculators;
    private final SignalComponentEvaluatorRegistry evaluators;

    public StrategyValidator(IndicatorCalculatorRegistry calculators, SignalComponentEvaluatorRegistry evaluators) {
        this.calculators = Objects.requireNonNull(calculators);
        this.evaluators = Objects.requireNonNull(evaluators);
    }

    public StrategyValidationResult validate(StrategyVersion version, StrategyConfig config) {
        Objects.requireNonNull(version);
        var errors = new ArrayList<StrategyValidationError>();
        if (version.status() != StrategyVersionStatus.DRAFT)
            errors.add(error("status", "NOT_DRAFT", "Only a Draft can be frozen"));
        if (config == null)
            errors.add(error("config", "MISSING_CONFIG", "Strategy config is required"));
        var aliases = new HashSet<String>();
        for (int i = 0; i < version.indicatorRequirements().size(); i++) {
            var requirement = version.indicatorRequirements().get(i);
            String path = "indicatorRequirements[" + i + "]";
            if (!aliases.add(requirement.alias()))
                errors.add(error(path + ".alias", "DUPLICATE_INDICATOR_ALIAS", "Alias is duplicated"));
            try {
                calculators.resolve(requirement.definition().type()).historyRequirement(requirement.definition());
            } catch (com.qsp.strategy.domain.indicator.InvalidIndicatorException failure) {
                String code = failure.reason() == com.qsp.strategy.domain.indicator.InvalidIndicatorException.Reason.UNSUPPORTED_CALCULATOR
                        ? "UNSUPPORTED_CALCULATOR" : "INVALID_INDICATOR_PARAMETERS";
                errors.add(error(path + ".definition", code, "Indicator definition is unavailable or invalid"));
            }
        }
        try {
            IndicatorRequirements.canonical(version.indicatorRequirements());
        } catch (com.qsp.strategy.domain.indicator.InvalidIndicatorException failure) {
            if (errors.stream().noneMatch(e -> e.code().equals("DUPLICATE_INDICATOR_ALIAS")))
                errors.add(error("indicatorRequirements", "INVALID_INDICATOR_REQUIREMENTS", "Requirements conflict"));
        }
        var signal = version.signalDefinition();
        for (int i = 0; i < signal.indicatorRequirements().size(); i++) {
            var required = signal.indicatorRequirements().get(i);
            var matching = version.indicatorRequirements().stream()
                    .filter(candidate -> candidate.alias().equals(required.alias())).findFirst();
            if (matching.isEmpty() || !matching.get().equals(required))
                errors.add(error("signalDefinition.indicatorRequirements[" + i + "].alias",
                        "UNKNOWN_INDICATOR_ALIAS", "Signal requirement must match the version requirement"));
        }
        for (int i = 0; i < signal.components().size(); i++) {
            var component = signal.components().get(i);
            try {
                evaluators.require(component.evaluatorId());
            } catch (com.qsp.strategy.domain.signal.InvalidSignalException failure) {
                errors.add(error("signalDefinition.components[" + i + "].evaluatorId",
                        "UNSUPPORTED_SIGNAL_EVALUATOR", "Signal evaluator is not registered"));
            }
        }
        return new StrategyValidationResult(errors);
    }

    private static StrategyValidationError error(String path, String code, String message) {
        return new StrategyValidationError(path, code, message);
    }
}
