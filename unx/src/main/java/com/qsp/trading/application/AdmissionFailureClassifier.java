package com.qsp.trading.application;

/** Classifies a rolled-back persistence failure without exposing SQL to the use case. */
@FunctionalInterface
public interface AdmissionFailureClassifier {
    boolean isIdentityConflict(Throwable failure);
}
