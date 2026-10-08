package com.qsp.trading.internal;

import com.qsp.trading.application.AdmissionFailureClassifier;
import java.sql.SQLException;

/** Admission writes only Position, Reservation and Request identity-unique rows. */
public final class PostgresAdmissionFailureClassifier implements AdmissionFailureClassifier {
    @Override public boolean isIdentityConflict(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            // PostgreSQL 23505 is unique_violation. No other SQLSTATE is a
            // deterministic identity conflict in this bounded write path.
            if (cause instanceof SQLException sql) return "23505".equals(sql.getSQLState());
        }
        return false;
    }
}
