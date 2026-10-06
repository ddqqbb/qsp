# Strategy Evaluation — M3-W07-B01

`StrategyEvaluation` is one durable, immutable strategy assessment. `StrategyDecision` is each separate outcome of that assessment. Neither is a TradingIntent, Order, or Fill. The pure Runtime still returns a `StrategyEvaluationResult` with pure `StrategyDecision` values; the application boundary assigns audit UUIDs and persists the complete fact set.

## Identity and provenance

`StrategyEvaluationKey` is `(strategyVersionId, symbol, interval, asOfKlineOpenTime, executionMode, runScope)`. It is the logical identity and the database unique key. `evaluationId` is a separate audit UUID. The normalized, non-null run scopes reuse the W04 convention: `live`, `paper`, and explicit `run:<id>` for BACKTEST, SHADOW, and EXPERIMENT. The exact source MarketKline natural key is referenced by FK and checked as `CLOSED` at Evaluation insertion. A signal reference is the W04 SignalSnapshot composite natural key. The application requires it for a completed Runtime result; SKIP paths that do not yet have a persisted snapshot may omit it. Decisions inherit their Evaluation's version, config snapshot, as-of time, and execution mode. The application validates this agreement before insertion.

The Evaluation references one frozen `StrategyConfigSnapshot` with a composite FK that also binds its StrategyVersion. Audit reads join the immutable Snapshot `config_hash` and Version `definition_hash`; the hashes are not copied into mutable rows. `runtimeCodeRevision` is sourced from the same embedded `sourceRevision` build resource used by `/actuator/info`. If unavailable, it is explicitly `UNKNOWN`; it is never derived from StrategyVersion or DefinitionHash.

## Status, evidence, and history

The schema supports `STARTED`, `COMPLETED`, `SKIPPED`, and `FAILED`. B01's save use case accepts an already completed Runtime result and writes `COMPLETED` or `SKIPPED`; it does not claim work or retry failures. A `STARTED` row can only transition to a final status with its identity, provenance, and start time unchanged. Final Evaluations and all Decisions reject update/delete at the database boundary. No generic history mutation API exists.

Each Decision stores `decisionId`, `evaluationId`, one of `BUY/SELL/HOLD/SKIP/NO_ACTION`, nullable `targetPositionId`, `primaryReasonCode`, ordered `reasonCodes`, versioned structured Evidence, version/config IDs, optional SignalSnapshot natural key, as-of time, execution mode, and creation time. SELL/HOLD require a target; BUY/SKIP/NO_ACTION prohibit one. The unique index uses PostgreSQL `NULLS NOT DISTINCT`, so two global Decisions of the same type for one Evaluation cannot evade uniqueness. The pure ResultValidator remains the authority for cross-decision conflicts and global exclusivity; the persistence adapter reconstructs its checks before writing.

Evidence JSON schema `v1` contains `schemaVersion`, `textFacts`, `decimalFacts`, and `booleanFacts`. The typed Runtime Evidence is immutable and bounded to 16 named facts. Decimal values are serialized with `BigDecimal.toPlainString()` as JSON strings, preserving scale and avoiding binary floats. The adapter measures serialized UTF-8 bytes before any insert and throws `EvidenceTooLargeException` above 4,096 bytes; it never truncates. It does not store full StrategyContext graphs, Kline history, framework objects, stack traces, or secrets.

## Persistence and boundary

Flyway V006 adds `strategy_evaluation` and `strategy_decision`; V001–V005 remain unchanged. jOOQ code is regenerated from migrated PostgreSQL 18.6. The application `SaveStrategyEvaluationUseCase` validates the supplied result and Signal reference, assigns UUIDs and a QspClock completion time, then inserts Evaluation and all Decisions in one transaction. A failure rolls back the entire set. Internal repository queries support Evaluation by ID/key, Decision by ID, and Decisions by Evaluation. No jOOQ Record crosses the internal adapter boundary.

M3-W07-B02 will implement same-key claim/reuse, concurrent duplicate processing, controlled failure/retry policy, StrategyEvaluatedEvent and StrategyDecisionCreatedEvent publication after commit, and rollback event semantics. M3-W08 will provide KlineClosedEvent orchestration. B01 has no Trading mutation or Live execution authority.
