package com.qsp.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.qsp.infrastructure.idempotency.IdempotencyException;
import com.qsp.infrastructure.idempotency.IdempotencyKey;
import com.qsp.infrastructure.idempotency.LogicalResponse;
import com.qsp.infrastructure.idempotency.RequestFingerprint;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IdempotencyPrimitivesTest {
    private record Command(String reason, BigDecimal amount) {
    }

    @Test
    void keyIsBoundedOpaqueAndStoredAsDigest() {
        String raw = "550e8400-e29b-41d4-a716-446655440000";
        assertEquals(64, IdempotencyKey.parse(raw).hash().length());
        assertNotEquals(raw, IdempotencyKey.parse(raw).hash());
        for (String invalid : new String[]{"", "bad key", "bad\nkey", "é", "a".repeat(129)}) {
            assertEquals("INVALID_IDEMPOTENCY_KEY",
                    assertThrows(IdempotencyException.class, () -> IdempotencyKey.parse(invalid)).errorCode());
        }
    }

    @Test
    void fingerprintUsesTypedCanonicalSemantics() {
        var first = new Command("x", new BigDecimal("1.0"));
        var second = new Command("x", new BigDecimal("1.00"));
        String hash = RequestFingerprint.sha256("POST", "portfolio.create", first);
        assertEquals(hash, RequestFingerprint.sha256("POST", "portfolio.create", second));
        assertEquals(RequestFingerprint.sha256("POST", "portfolio.create", Map.of("a", 1, "b", "2")),
                RequestFingerprint.sha256("POST", "portfolio.create", Map.of("b", "2", "a", 1)));
        assertNotEquals(RequestFingerprint.sha256("POST", "portfolio.create", Map.of("value", 1)),
                RequestFingerprint.sha256("POST", "portfolio.create", Map.of("value", "1")));
        assertNotEquals(hash, RequestFingerprint.sha256("PUT", "portfolio.create", first));
        assertNotEquals(hash, RequestFingerprint.sha256("POST", "portfolio.update", first));
        assertThrows(IllegalArgumentException.class,
                () -> RequestFingerprint.sha256("POST", "portfolio.create", Map.of("value", 1.0)));
    }

    @Test
    void onlySmallSanitizedLogicalJsonCanBeReplayed() {
        assertEquals(422, new LogicalResponse(422, "application/json", "{\"errorCode\":\"REJECTED\"}").status());
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(500, "application/json", "{}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(401, "application/json", "{}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(403, "application/json", "{}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(200, "application/json", "{\"SecretMaterial\":\"s\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(200, "application/json", "{\"requestId\":\"old\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(200, "application/json", "{\"value\":\"" + "x".repeat(65_537) + "\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalResponse(200, "application/octet-stream", "{}"));
    }
}
