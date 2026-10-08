package com.qsp.trading.application;

import com.qsp.trading.domain.ExecutionRequest;
import java.util.UUID;

public record AdmissionResult(Status status, UUID tradingIntentId, ExecutionRequest request,
        UUID reservationId, EligibilityReason reason) {
    public enum Status { ADMITTED, ALREADY_ADMITTED, REJECTED, CONFLICT, INFRASTRUCTURE_FAILURE }
    public static AdmissionResult rejected(UUID id, EligibilityReason reason) {
        return new AdmissionResult(Status.REJECTED, id, null, null, reason);
    }
    public static AdmissionResult conflict(UUID id) {
        return new AdmissionResult(Status.CONFLICT, id, null, null, null);
    }
    public static AdmissionResult infrastructureFailure(UUID id) {
        return new AdmissionResult(Status.INFRASTRUCTURE_FAILURE, id, null, null, null);
    }
}
