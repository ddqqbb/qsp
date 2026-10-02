package com.qsp.infrastructure.idempotency;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A small sanitized logical response, with transport request IDs added after replay. */
public record LogicalResponse(int status, String contentType, String body) {
    public static final int MAX_BODY_BYTES = 65_536;
    private static final Set<String> FORBIDDEN = Set.of("secret", "secretmaterial", "password",
            "credential", "authorization", "cookie", "privatekey", "apikey", "accesstoken", "refreshtoken",
            "requestid", "correlationid");
    private static final JsonMapper VALIDATOR = new JsonMapper();

    public LogicalResponse {
        if (status < 200 || status >= 500 || status == 401 || status == 403) {
            throw new IllegalArgumentException("Response is not a replayable logical result");
        }
        if (contentType == null || !contentType.equals("application/json")) {
            throw new IllegalArgumentException("Only JSON response snapshots are supported");
        }
        if (body == null || body.getBytes(StandardCharsets.UTF_8).length > MAX_BODY_BYTES) {
            throw new IllegalArgumentException("Response snapshot exceeds bound");
        }
        JsonNode parsed;
        try {
            parsed = VALIDATOR.readTree(body);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Response snapshot must be JSON");
        }
        if (parsed == null || containsForbiddenField(parsed)) {
            throw new IllegalArgumentException("Response snapshot contains forbidden transport or secret field");
        }
    }

    private static boolean containsForbiddenField(JsonNode node) {
        if (node.isObject()) {
            for (var field : node.properties()) {
                String name = field.getKey().replace("_", "").replace("-", "")
                        .toLowerCase(Locale.ROOT);
                if (FORBIDDEN.contains(name) || containsForbiddenField(field.getValue())) {
                    return true;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                if (containsForbiddenField(item)) {
                    return true;
                }
            }
        }
        return false;
    }
}
