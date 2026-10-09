package com.qsp.trading.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class FeeValuationEvidenceTest {
    private static final Instant T = Instant.parse("2026-10-09T10:00:00Z");

    @Test void laterTrustedZeroFeeCanCarryARealConversionRateWithoutInventedCost() {
        var evidence = new FeeValuationEvidence(UUID.randomUUID(), UUID.randomUUID(),
                "fixture-ledger", "BACKTEST_FIXTURE", "zero-fee-source", BigDecimal.ZERO,
                "BNB", "USDT", FeeConversionStatus.CONVERTED,
                new BigDecimal("600"), BigDecimal.ZERO, "historical-fixture", T, T, T, null);
        assertEquals(0, evidence.feeQuoteValue().signum());
        assertThrows(IllegalArgumentException.class, () -> new FeeValuationEvidence(
                evidence.evidenceId(), evidence.fillId(), evidence.issuer(), evidence.authorityType(),
                evidence.sourceEvidenceKey(), BigDecimal.ZERO, "BNB", "USDT",
                FeeConversionStatus.CONVERTED, new BigDecimal("600"), BigDecimal.ONE,
                "historical-fixture", T, T, T, null));
    }
}
