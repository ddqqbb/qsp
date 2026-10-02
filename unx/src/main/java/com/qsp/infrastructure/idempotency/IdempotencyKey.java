package com.qsp.infrastructure.idempotency;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

/** Opaque HTTP key. The database stores its digest, never the raw header. */
public final class IdempotencyKey {
    public static final int MAX_LENGTH = 128;
    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._~-]{0,127}");
    private final String value;

    private IdempotencyKey(String value) {
        this.value = value;
    }

    public static IdempotencyKey parse(String value) {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw IdempotencyException.invalidKey();
        }
        return new IdempotencyKey(value);
    }

    public String hash() {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
