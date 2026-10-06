package com.qsp.strategy.internal.evaluation;

import static org.junit.jupiter.api.Assertions.*;

import com.qsp.strategy.domain.decision.DecisionEvidence;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DecisionEvidenceJsonTest {
    @Test void decimalIsExactStringAndRoundTrips() {
        var evidence = new DecisionEvidence(Map.of("signal.edge", "BUY_TRIGGER"),
                Map.of("profit.rate", new BigDecimal("0.010000000000000000")), Map.of("ready", true));
        String json = DecisionEvidenceJson.encode(evidence);
        assertTrue(json.contains("\"0.010000000000000000\""));
        assertTrue(json.contains("\"schemaVersion\":\"v1\""));
        assertEquals(evidence, DecisionEvidenceJson.decode(json));
        assertEquals(json, DecisionEvidenceJson.encode(evidence));
    }

    @Test void utf8OverflowFailsWithoutTruncation() {
        var text = new java.util.TreeMap<String, String>();
        for (int i = 0; i < 16; i++) text.put("k" + i, "界".repeat(250));
        var evidence = new DecisionEvidence(text, Map.of(), Map.of());
        assertThrows(DecisionEvidenceJson.EvidenceTooLargeException.class,
                () -> DecisionEvidenceJson.encode(evidence));
    }
}
