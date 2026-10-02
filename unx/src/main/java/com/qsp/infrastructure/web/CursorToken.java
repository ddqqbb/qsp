package com.qsp.infrastructure.web;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.regex.Pattern;

/** Opaque, versioned transport token. Endpoint-specific sort/filter binding is deferred. */
public final class CursorToken {

    private static final String VERSION = "v1";
    private static final int MAX_PAYLOAD_BYTES = 1024;
    private static final int MAX_TOKEN_LENGTH = 1500;
    private static final Pattern URL_SAFE = Pattern.compile("[A-Za-z0-9_-]+");
    private final String value;

    private CursorToken(String value) {
        this.value = value;
    }

    public static CursorToken encode(String typedPayload) {
        if (typedPayload == null || typedPayload.isEmpty()) {
            throw new IllegalArgumentException("cursor payload is empty");
        }
        byte[] payload = typedPayload.getBytes(StandardCharsets.UTF_8);
        if (payload.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("cursor payload is too large");
        }
        String data = Base64.getUrlEncoder().withoutPadding().encodeToString(payload);
        String prefix = VERSION + "." + data;
        String digest = Base64.getUrlEncoder().withoutPadding().encodeToString(sha256(prefix));
        return new CursorToken(prefix + "." + digest);
    }

    public static String decode(String token) {
        if (token == null || token.length() > MAX_TOKEN_LENGTH) {
            throw new InvalidCursorException();
        }
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3 || !VERSION.equals(parts[0]) || !URL_SAFE.matcher(parts[1]).matches()
                || !URL_SAFE.matcher(parts[2]).matches()) {
            throw new InvalidCursorException();
        }
        try {
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            byte[] digest = Base64.getUrlDecoder().decode(parts[2]);
            if (payload.length == 0 || payload.length > MAX_PAYLOAD_BYTES || digest.length != 32
                    || !Base64.getUrlEncoder().withoutPadding().encodeToString(digest).equals(parts[2])
                    || !MessageDigest.isEqual(digest, sha256(parts[0] + "." + parts[1]))) {
                throw new InvalidCursorException();
            }
            String decoded = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(payload)).toString();
            if (!Base64.getUrlEncoder().withoutPadding().encodeToString(decoded.getBytes(StandardCharsets.UTF_8))
                    .equals(parts[1])) {
                throw new InvalidCursorException();
            }
            return decoded;
        } catch (IllegalArgumentException | CharacterCodingException exception) {
            throw new InvalidCursorException();
        }
    }

    public String value() {
        return value;
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 unavailable", exception);
        }
    }
}
