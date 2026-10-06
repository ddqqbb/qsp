package com.qsp.strategy.internal.evaluation;

import com.qsp.strategy.domain.decision.DecisionEvidence;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import tools.jackson.databind.json.JsonMapper;

/** Versioned bounded JSONB encoding; all decimal facts are exact JSON strings. */
public final class DecisionEvidenceJson {
    public static final String SCHEMA_VERSION = "v1";
    public static final int MAX_UTF8_BYTES = 4096;
    private static final JsonMapper JSON = new JsonMapper();

    private DecisionEvidenceJson() { }

    public record Document(String schemaVersion, Map<String, String> textFacts,
            Map<String, String> decimalFacts, Map<String, Boolean> booleanFacts) { }

    public static String encode(DecisionEvidence evidence) {
        var decimals = new TreeMap<String, String>();
        evidence.decimalFacts().forEach((key, value) -> decimals.put(key, value.toPlainString()));
        String json = JSON.writeValueAsString(new Document(SCHEMA_VERSION,
                evidence.textFacts(), decimals, evidence.booleanFacts()));
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES)
            throw new EvidenceTooLargeException(MAX_UTF8_BYTES);
        return json;
    }

    public static DecisionEvidence decode(String json) {
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_UTF8_BYTES)
            throw new EvidenceTooLargeException(MAX_UTF8_BYTES);
        var document = JSON.readValue(json, Document.class);
        if (!SCHEMA_VERSION.equals(document.schemaVersion()))
            throw new IllegalArgumentException("unsupported evidence schema version");
        var decimals = new TreeMap<String, BigDecimal>();
        document.decimalFacts().forEach((key, value) -> decimals.put(key, new BigDecimal(value)));
        return new DecisionEvidence(document.textFacts(), decimals, document.booleanFacts());
    }

    public static final class EvidenceTooLargeException extends IllegalArgumentException {
        public EvidenceTooLargeException(int maximum) {
            super("decision evidence exceeds " + maximum + " UTF-8 bytes");
        }
    }
}
