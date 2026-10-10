package com.qsp.portfolio.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;
import java.util.Optional;

/** Fraction of cost-basis capital allocated to frozen capital or positions. */
public record CapitalUtilization(Status status, Optional<BigDecimal> ratio) {
    public enum Status { AVAILABLE, NOT_AVAILABLE }

    public CapitalUtilization {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(ratio, "ratio");
        if ((status == Status.AVAILABLE) != ratio.isPresent()) {
            throw new IllegalArgumentException("utilization status and ratio disagree");
        }
        ratio.ifPresent(value -> {
            if (value.signum() < 0 || value.compareTo(BigDecimal.ONE) > 0) {
                throw new IllegalArgumentException("utilization ratio must be between zero and one");
            }
        });
    }

    public static CapitalUtilization of(BigDecimal occupied, BigDecimal costBasisCapital) {
        if (costBasisCapital.signum() <= 0) {
            return new CapitalUtilization(Status.NOT_AVAILABLE, Optional.empty());
        }
        return new CapitalUtilization(Status.AVAILABLE,
                Optional.of(occupied.divide(costBasisCapital, MathContext.DECIMAL128)));
    }
}
