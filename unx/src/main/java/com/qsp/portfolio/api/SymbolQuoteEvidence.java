package com.qsp.portfolio.api;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Independent pre-attested instrument reference data; production has no approved provider. */
public interface SymbolQuoteEvidence {
    Optional<Proof> preAttestedQuote(String symbol);

    record Proof(UUID sourceFactId, String issuerId, String symbol, String quoteCurrency) {
        public Proof {
            Objects.requireNonNull(sourceFactId);
            Objects.requireNonNull(issuerId);
            Objects.requireNonNull(symbol);
            Objects.requireNonNull(quoteCurrency);
            if (issuerId.isBlank() || !symbol.matches("[A-Z0-9]{2,32}")
                    || !quoteCurrency.matches("[A-Z0-9]{2,16}"))
                throw new IllegalArgumentException("invalid instrument quote proof");
        }
    }
}
