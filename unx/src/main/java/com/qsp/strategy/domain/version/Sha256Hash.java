package com.qsp.strategy.domain.version;

/** A supplied digest value; canonical generation belongs to W05-B02. */
public record Sha256Hash(String hex) {
    public Sha256Hash {
        if (hex == null || !hex.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("SHA-256 hex");
    }
}
