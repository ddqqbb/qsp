package com.qsp.strategy.domain.version;

/** A legacy two-field Trailing exit cannot supply the four fields of a new v2 Draft. */
public final class LegacyTrailingV2DefinitionRequiredException extends IllegalArgumentException {
    public static final String CODE = "LEGACY_TRAILING_V2_DEFINITION_REQUIRED";

    public LegacyTrailingV2DefinitionRequiredException() {
        super(CODE);
    }

    public String code() { return CODE; }
}
