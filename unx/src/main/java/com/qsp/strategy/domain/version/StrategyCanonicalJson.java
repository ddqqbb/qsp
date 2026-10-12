package com.qsp.strategy.domain.version;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Explicit V1 wire form. Field order is fixed; key-based collections are sorted. */
public final class StrategyCanonicalJson {
    public static final String SCHEMA_VERSION = "v1";
    private StrategyCanonicalJson() { }

    public static String config(String schemaVersion, StrategyConfig config) {
        if (config == null) throw new IllegalArgumentException("config");
        return "{\"config\":{},\"schemaVersion\":" + quote(schemaVersion) + "}";
    }

    public static String definition(StrategyVersion version, StrategyConfig config) {
        var signal = version.signalDefinition();
        var result = new StringBuilder("{\"config\":").append(config(SCHEMA_VERSION, config))
                .append(",\"exitDefinition\":");
        var exit = version.exitDefinition();
        result.append("{\"mode\":").append(quote(exit.mode().name()));
        if (exit instanceof ExitDefinition.FixedProfit fixed)
            result.append(",\"minProfitRate\":").append(decimal(fixed.minProfitRate()));
        else if (exit instanceof ExitDefinition.SignalAndProfit signalExit)
            result.append(",\"minProfitRate\":").append(decimal(signalExit.minProfitRate()));
        else if (exit instanceof ExitDefinition.TrailingProfit trailing)
            result.append(",\"activationRate\":").append(decimal(trailing.activationRate()))
                    .append(",\"drawdownRate\":").append(decimal(trailing.drawdownRate()));
        else if (exit instanceof ExitDefinition.TrailingProfitV2 trailing)
            result.append(",\"activationProfitRate\":").append(decimal(trailing.activationProfitRate()))
                    .append(",\"trailingDrawdownRate\":").append(decimal(trailing.trailingDrawdownRate()))
                    .append(",\"minimumExitProfitRate\":").append(decimal(trailing.minimumExitProfitRate()))
                    .append(",\"requireSellSignal\":").append(trailing.requireSellSignal());
        result.append("},\"indicatorRequirements\":");
        requirements(result, version.indicatorRequirements());
        result.append(",\"schemaVersion\":").append(quote(version.definitionSchemaVersion()));
        result.append(",\"signalDefinition\":{\"components\":[");
        boolean first = true;
        for (ComponentDefinition component : signal.components().stream()
                .sorted(Comparator.comparing(ComponentDefinition::key)).toList()) {
            if (!first) result.append(',');
            first = false;
            result.append("{\"evaluatorId\":").append(quote(component.evaluatorId()))
                    .append(",\"key\":").append(quote(component.key().value()))
                    .append(",\"requiredIndicatorAliases\":[");
            for (int i = 0; i < component.requiredIndicatorAliases().size(); i++) {
                if (i != 0) result.append(',');
                result.append(quote(component.requiredIndicatorAliases().get(i)));
            }
            result.append("],\"weight\":").append(decimal(component.weight())).append('}');
        }
        result.append("],\"greenThreshold\":").append(decimal(signal.greenThreshold()))
                .append(",\"indicatorRequirements\":");
        requirements(result, signal.indicatorRequirements());
        result.append(",\"redThreshold\":").append(decimal(signal.redThreshold()))
                .append(",\"schemaVersion\":").append(quote(signal.schemaVersion())).append("}}");
        return result.toString();
    }

    private static void requirements(StringBuilder result, List<IndicatorRequirement> requirements) {
        result.append('[');
        boolean first = true;
        for (var requirement : requirements.stream().sorted(Comparator.comparing(IndicatorRequirement::alias)).toList()) {
            if (!first) result.append(',');
            first = false;
            var definition = requirement.definition();
            result.append("{\"alias\":").append(quote(requirement.alias()))
                    .append(",\"definition\":{\"parameters\":{");
            boolean firstParameter = true;
            for (Map.Entry<String, IndicatorParameterValue> parameter :
                    new TreeMap<>(definition.parameters()).entrySet()) {
                if (!firstParameter) result.append(',');
                firstParameter = false;
                // V1 token parameters are closed enums. Arbitrary token material must not be persisted.
                if (parameter.getValue() instanceof IndicatorParameterValue.TokenValue token
                        && !(parameter.getKey().equals("priceField") && token.value().equals("CLOSE"))
                        && !(parameter.getKey().equals("volumeField")
                                && (token.value().equals("BASE_VOLUME") || token.value().equals("QUOTE_VOLUME"))))
                    throw new IllegalArgumentException("Unsupported V1 indicator token parameter");
                result.append(quote(parameter.getKey())).append(':')
                        .append(quote(parameter.getValue().canonical()));
            }
            result.append("},\"schemaVersion\":").append(quote(definition.schemaVersion()))
                    .append(",\"type\":").append(quote(definition.type().name()))
                    .append("},\"required\":").append(requirement.required()).append('}');
        }
        result.append(']');
    }

    private static String decimal(BigDecimal value) {
        return quote(value.stripTrailingZeros().toPlainString());
    }

    private static String quote(String value) {
        if (value == null) throw new IllegalArgumentException("canonical string");
        var out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20) out.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    public static Sha256Hash hash(String canonicalJson) {
        try {
            return new Sha256Hash(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(canonicalJson.getBytes(StandardCharsets.UTF_8))));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }
}
