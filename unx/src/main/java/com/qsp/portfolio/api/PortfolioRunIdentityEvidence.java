package com.qsp.portfolio.api;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Independent run-instance attestation; no production B05 issuer is installed. */
public interface PortfolioRunIdentityEvidence {
    Optional<Proof> preAttestedRun(PortfolioScope scope, String runIdentity);

    record Proof(UUID sourceFactId, String issuerId, PortfolioScope scope, String runIdentity) {
        public Proof {
            Objects.requireNonNull(sourceFactId);
            Objects.requireNonNull(issuerId);
            Objects.requireNonNull(scope);
            Objects.requireNonNull(runIdentity);
            if (issuerId.isBlank() || runIdentity.isBlank())
                throw new IllegalArgumentException("invalid run identity proof");
        }
    }
}
