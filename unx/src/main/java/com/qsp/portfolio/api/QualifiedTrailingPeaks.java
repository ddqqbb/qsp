package com.qsp.portfolio.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Portfolio's typed, transaction-bound preview/admission of one qualified exact Peak. */
public interface QualifiedTrailingPeaks {
    enum Status { FRESH, REPLAY, CONFLICT, LEGACY_UNQUALIFIED, OUT_OF_ORDER, NOT_READY }

    record Preparation(Status status, BigDecimal effectivePeakProfit,
            BigDecimal effectivePeakCost, Candidate candidate) {
        public Preparation {
            Objects.requireNonNull(status);
            if (status == Status.FRESH) {
                if (effectivePeakProfit == null || effectivePeakCost == null
                        || effectivePeakCost.signum() <= 0 || candidate == null)
                    throw new IllegalArgumentException("fresh observation requires exact Peak and candidate");
            } else if (effectivePeakProfit != null || effectivePeakCost != null || candidate != null)
                throw new IllegalArgumentException("refused Peak cannot assert operands");
        }

        public static Preparation refused(Status status) {
            if (status == Status.FRESH) throw new IllegalArgumentException("fresh needs candidate");
            return new Preparation(status, null, null, null);
        }
    }

    /** A preview token is valid only under the same Portfolio/Position lock and transaction. */
    record Candidate(String semanticKeyHash, UUID positionId, UUID originVersionId,
            UUID configSnapshotId, String exitDefinitionReference, String executionMode,
            String runScope, String symbol, String interval, UUID marketBarId,
            long marketBarSequence, Instant marketOpenTime, Instant marketCloseTime,
            Instant marketFirstAcceptedAt, Instant marketCommittedAt,
            long financialEpochSequence, String financialEpochHash, UUID snapshotId,
            String snapshotContentHash, String sourceContentHash, String sourceIdentityHash,
            long positionRevision, long portfolioRevision, BigDecimal originalCost,
            BigDecimal netProfit, BigDecimal effectivePeakCost,
            BigDecimal effectivePeakProfit, Instant recordedAt, long expectedStateRevision,
            boolean sameBarNewFinancialEpoch) { }

    Preparation prepare(ActivePositionExitFacts.Read read, PositionView target,
            UUID configSnapshotId, String expectedExitDefinitionReference, String interval);

    void admit(Candidate candidate);
}
