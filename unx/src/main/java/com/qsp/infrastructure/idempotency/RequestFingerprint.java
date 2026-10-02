package com.qsp.infrastructure.idempotency;

import com.qsp.common.decimal.DecimalStrings;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/** Hashes typed command semantics, not raw JSON or transport headers. */
public final class RequestFingerprint {
    private RequestFingerprint() {
    }

    public static String sha256(String method, String operationId, Object typedCommand) {
        if (method == null || !method.matches("POST|PUT|PATCH|DELETE")
                || operationId == null || !operationId.matches("[a-z][a-z0-9]*(\\.[a-z][a-z0-9]*)+")
                || operationId.length() > 128) {
            throw new IllegalArgumentException("Invalid server operation identity");
        }
        StringBuilder canonical = new StringBuilder();
        append(canonical, method);
        append(canonical, operationId);
        value(canonical, typedCommand);
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static void append(StringBuilder out, String value) {
        out.append(value.length()).append(':').append(value);
    }

    private static void value(StringBuilder out, Object input) {
        if (input == null) {
            out.append('N');
        } else if (input instanceof String string) {
            out.append('S');
            append(out, string);
        } else if (input instanceof BigDecimal decimal) {
            out.append('D');
            append(out, DecimalStrings.format(decimal.stripTrailingZeros()));
        } else if (input instanceof BigInteger integer) {
            out.append('I');
            append(out, integer.toString());
        } else if (input instanceof Integer || input instanceof Long || input instanceof Short || input instanceof Byte) {
            out.append('I');
            append(out, input.toString());
        } else if (input instanceof Boolean bool) {
            out.append(bool ? 'T' : 'F');
        } else if (input instanceof Enum<?> enumeration) {
            out.append('E');
            append(out, enumeration.name());
        } else if (input instanceof List<?> list) {
            out.append('[').append(list.size()).append(':');
            list.forEach(item -> value(out, item));
            out.append(']');
        } else if (input instanceof Map<?, ?> map) {
            out.append('{').append(map.size()).append(':');
            map.entrySet().stream().sorted(Comparator.comparing(entry -> {
                if (!(entry.getKey() instanceof String key)) {
                    throw new IllegalArgumentException("Command map keys must be strings");
                }
                return key;
            })).forEach(entry -> {
                append(out, (String) entry.getKey());
                value(out, entry.getValue());
            });
            out.append('}');
        } else if (input.getClass().isRecord()) {
            var components = input.getClass().getRecordComponents();
            out.append('{').append(components.length).append(':');
            for (var component : java.util.Arrays.stream(components)
                    .sorted(Comparator.comparing(java.lang.reflect.RecordComponent::getName)).toList()) {
                append(out, component.getName());
                try {
                    var accessor = component.getAccessor();
                    if (!accessor.trySetAccessible()) {
                        throw new IllegalArgumentException("Command field is not accessible");
                    }
                    value(out, accessor.invoke(input));
                } catch (IllegalAccessException | InvocationTargetException exception) {
                    throw new IllegalArgumentException("Command field is not readable", exception);
                }
            }
            out.append('}');
        } else {
            throw new IllegalArgumentException("Fingerprint requires a typed immutable command");
        }
    }
}
