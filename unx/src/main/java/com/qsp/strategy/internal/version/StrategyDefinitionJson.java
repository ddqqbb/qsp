package com.qsp.strategy.internal.version;

import com.qsp.strategy.domain.context.StrategyConfig;
import com.qsp.strategy.domain.indicator.IndicatorDefinition;
import com.qsp.strategy.domain.indicator.IndicatorParameterValue;
import com.qsp.strategy.domain.indicator.IndicatorRequirement;
import com.qsp.strategy.domain.indicator.IndicatorType;
import com.qsp.strategy.domain.signal.ComponentDefinition;
import com.qsp.strategy.domain.signal.ComponentKey;
import com.qsp.strategy.domain.signal.SignalDefinition;
import com.qsp.strategy.domain.version.ExitDefinition;
import com.qsp.strategy.domain.version.ExitMode;
import com.qsp.strategy.domain.version.StrategyCanonicalJson;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Versioned JSONB reader; malformed or unknown persisted schemas fail closed. */
final class StrategyDefinitionJson {
    private static final JsonMapper JSON = new JsonMapper();
    private StrategyDefinitionJson() { }

    static Parsed parse(String json) {
        var root = JSON.readTree(json);
        String schema = text(root, "schemaVersion");
        if (!StrategyCanonicalJson.SCHEMA_VERSION.equals(schema) && !"v2".equals(schema))
            throw new IllegalStateException("Unsupported strategy definition schema");
        if ("v2".equals(schema))
            exactKeys(root, "config", "exitDefinition", "indicatorRequirements",
                    "schemaVersion", "signalDefinition");
        var strategyConfig = parseConfig(root.get("config"));
        var indicators = requirements(root.get("indicatorRequirements"));
        var signalNode = root.get("signalDefinition");
        var components = new ArrayList<ComponentDefinition>();
        for (var component : signalNode.get("components")) {
            var aliases = new ArrayList<String>();
            for (var alias : component.get("requiredIndicatorAliases")) aliases.add(alias.asText());
            components.add(new ComponentDefinition(new ComponentKey(text(component, "key")),
                    text(component, "evaluatorId"), decimal(component, "weight"), aliases));
        }
        var signal = new SignalDefinition(text(signalNode, "schemaVersion"),
                requirements(signalNode.get("indicatorRequirements")), components,
                decimal(signalNode, "greenThreshold"), decimal(signalNode, "redThreshold"));
        var exitNode = root.get("exitDefinition");
        var exit = "v2".equals(schema) ? v2Exit(exitNode) : v1Exit(exitNode);
        return new Parsed(indicators, signal, exit, strategyConfig, schema);
    }

    private static ExitDefinition v1Exit(JsonNode node) {
        var exit = switch (ExitMode.valueOf(text(node, "mode"))) {
            case FIXED_PROFIT -> new ExitDefinition.FixedProfit(decimal(node, "minProfitRate"));
            case SIGNAL_AND_PROFIT -> new ExitDefinition.SignalAndProfit(decimal(node, "minProfitRate"));
            case TRAILING_PROFIT -> new ExitDefinition.TrailingProfit(decimal(node, "activationRate"),
                    decimal(node, "drawdownRate"));
        };
        if (exit instanceof ExitDefinition.FixedProfit fixed && fixed.minProfitRate().signum() <= 0
                || exit instanceof ExitDefinition.SignalAndProfit signal
                && signal.minProfitRate().signum() <= 0)
            throw new IllegalStateException("Invalid v1 positive-only threshold");
        return exit;
    }

    private static ExitDefinition v2Exit(JsonNode node) {
        if (node == null || !node.isObject() || node.get("mode") == null
                || !node.get("mode").isTextual())
            throw new IllegalStateException("Invalid v2 exit definition");
        return switch (ExitMode.valueOf(text(node, "mode"))) {
            case FIXED_PROFIT -> {
                exactKeys(node, "mode", "minProfitRate");
                yield new ExitDefinition.FixedProfit(strictDecimal(node, "minProfitRate"));
            }
            case SIGNAL_AND_PROFIT -> {
                exactKeys(node, "mode", "minProfitRate");
                yield new ExitDefinition.SignalAndProfit(strictDecimal(node, "minProfitRate"));
            }
            case TRAILING_PROFIT -> {
                exactKeys(node, "mode", "activationProfitRate", "trailingDrawdownRate",
                        "minimumExitProfitRate", "requireSellSignal");
                var flag = node.get("requireSellSignal");
                if (!flag.isBoolean()) throw new IllegalStateException("Invalid v2 requireSellSignal");
                yield new ExitDefinition.TrailingProfitV2(strictDecimal(node, "activationProfitRate"),
                        strictDecimal(node, "trailingDrawdownRate"),
                        strictDecimal(node, "minimumExitProfitRate"), flag.asBoolean());
            }
        };
    }

    private static void exactKeys(JsonNode node, String... keys) {
        if (node.size() != keys.length) throw new IllegalStateException("Invalid v2 exit properties");
        for (String key : keys)
            if (node.get(key) == null || node.get(key).isNull())
                throw new IllegalStateException("Missing v2 exit property " + key);
    }

    private static BigDecimal strictDecimal(JsonNode node, String key) {
        var value = node.get(key);
        if (value == null || !value.isTextual())
            throw new IllegalStateException("Invalid v2 decimal " + key);
        var parsed = new BigDecimal(value.asText());
        if (!parsed.stripTrailingZeros().toPlainString().equals(value.asText()))
            throw new IllegalStateException("Noncanonical v2 decimal " + key);
        return parsed;
    }

    static StrategyConfig parseConfig(String json) { return parseConfig(JSON.readTree(json)); }

    private static StrategyConfig parseConfig(JsonNode config) {
        if (config == null || !StrategyCanonicalJson.SCHEMA_VERSION.equals(text(config, "schemaVersion"))
                || config.get("config") == null || !config.get("config").isObject()
                || config.get("config").size() != 0)
            throw new IllegalStateException("Unsupported strategy config schema");
        return new StrategyConfig();
    }

    private static List<IndicatorRequirement> requirements(JsonNode array) {
        var result = new ArrayList<IndicatorRequirement>();
        for (var node : array) {
            var definition = node.get("definition");
            Map<String, IndicatorParameterValue> parameters = new TreeMap<>();
            definition.get("parameters").properties().forEach(entry ->
                    parameters.put(entry.getKey(), parameter(entry.getValue().asText())));
            result.add(new IndicatorRequirement(text(node, "alias"), IndicatorDefinition.of(
                    IndicatorType.valueOf(text(definition, "type")), parameters,
                    text(definition, "schemaVersion")), node.get("required").asBoolean()));
        }
        return List.copyOf(result);
    }

    private static IndicatorParameterValue parameter(String encoded) {
        if (encoded.startsWith("i:")) return new IndicatorParameterValue.IntegerValue(Long.parseLong(encoded.substring(2)));
        if (encoded.startsWith("d:")) return new IndicatorParameterValue.DecimalValue(new BigDecimal(encoded.substring(2)));
        if (encoded.startsWith("b:")) return new IndicatorParameterValue.BooleanValue(Boolean.parseBoolean(encoded.substring(2)));
        if (encoded.startsWith("t:")) {
            int end = encoded.indexOf(':', 2);
            String value = encoded.substring(end + 1);
            if (Integer.parseInt(encoded.substring(2, end)) != value.length())
                throw new IllegalStateException("Invalid encoded indicator token");
            return new IndicatorParameterValue.TokenValue(value);
        }
        throw new IllegalStateException("Unknown indicator parameter encoding");
    }

    private static String text(JsonNode node, String key) { return node.get(key).asText(); }
    private static BigDecimal decimal(JsonNode node, String key) { return new BigDecimal(text(node, key)); }

    record Parsed(List<IndicatorRequirement> indicators, SignalDefinition signal,
            ExitDefinition exit, StrategyConfig config, String schemaVersion) { }
}
