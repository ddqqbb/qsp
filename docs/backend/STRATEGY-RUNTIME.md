# Strategy Runtime — M3-W01-B01/B02

Live, Paper, Backtest, Shadow, and Experiment share one future runtime contract.
`ExecutionMode` identifies the evaluation scope; `LIVE` grants no trading permission.
No runtime implementation or decision logic exists in this batch.

`TimeContext` stores caller-supplied `marketTime` and `evaluationTime` as UTC
`Instant` values. The pure context neither reads a wall clock nor depends on
`QspClock`. For a current CLOSED Kline, `marketTime` equals its `closeTime`;
`asOfKlineOpenTime` is its `openTime`. Processing time may differ from market time.

`StrategyContext` is an immutable record. It uses `market.api.MarketSnapshot`,
which holds the accepted public `MarketKlineView` and `MarketReadiness` facts.
Indicator values are copied into an immutable key-sorted map; Position contexts
are copied into an immutable list. Nested facts are immutable records.
Construction rejects missing parts, scope mismatches (symbol, interval,
StrategyVersion), future Indicator/Signal as-of times, future Position `openedAt`,
and incompatible market time with typed `INVALID_CONTEXT` reasons.

The W01 Indicator snapshot has been refined in M3-W02-B01 to hold immutable
results keyed by canonical IndicatorKey; see STRATEGY-INDICATORS.md. The W01
Signal placeholder is refined in M3-W04-B01/B02 into pure calculation plus
durable scope-specific previous state, Edge, and recovery safety; see
SIGNAL-ENGINE.md. This does not add Strategy Runtime decision logic.
The StrategyConfigSnapshot is now an immutable typed strategy-only configuration
fact introduced in M3-W05-B01. W05-B02 adds canonical hashing, PostgreSQL persistence,
and transactional Candidate freeze. The application resolves typed frozen values;
the future pure Runtime must not query this repository. See STRATEGY-VERSIONING.md.
`OptionalAISnapshot` is an opaque immutable input reference with
no provider call or fact timestamp. Consequently the context cannot validate
AI fact-time ordering; a later typed AI payload must include provenance/time
before it can carry time-sensitive data.

`PositionContext` and `PortfolioContext` are read-only input facts, with decimal
financial fields. M4 owns real Position/Portfolio financial authority and
supplies their adapters. No repository, capital reservation, PnL calculation,
or Trading side effect is present here. Pure context construction performs no
database, Redis, Binance, HTTP, WebSocket, or AI I/O and generates no random
business identifier.

## Pure result contract (M3-W01-B02)

`DecisionType` is exactly `BUY`, `SELL`, `HOLD`, `SKIP`, `NO_ACTION`.
`BUY` is an opening candidate, `SELL` an exit candidate for an exact QSP
Position, and `HOLD` an explicit decision to keep one Position. `SKIP` means
normal evaluation could not proceed; `NO_ACTION` means it completed normally
without an opening or position decision. No type implies Trading approval,
reservation, Order, Fill, or execution success.

`StrategyDecision` is an immutable pure fact. `targetPositionId` is a `UUID`
matching the W01 Position input identity: required for `SELL`/`HOLD`, absent
for `BUY`/global `SKIP`/global `NO_ACTION`. `primaryReasonCode` is required and
is always included in `reasonCodes`. Codes are Strategy-owned, deduplicated,
and sorted by the canonical `ReasonCode` enum order. Human message text is
not part of machine semantics. `DecisionEvidence` holds optional typed text,
`BigDecimal`, and boolean facts in immutable key-sorted maps. Evidence is
decision-local; callers must supply only relevant non-secret facts, never a
full context graph or large Kline history. W03/W04/W06 will define the
concrete fact keys and producers.

`StrategyEvaluationResult` contains one or more immutable decisions. Empty
results are rejected: emit explicit `NO_ACTION` or `SKIP` instead. It sorts
decisions by type (`BUY`, `SELL`, `HOLD`, `SKIP`, `NO_ACTION`), then Position UUID.
Construction rejects a second BUY, more than one SELL/HOLD for the same
Position, all duplicate decisions, and any combination with global `SKIP`
or `NO_ACTION` with `InvalidStrategyResultException`. These are structural
invariants; W06 owns runtime choice and exit rules. Logical result equality
is independent of input list/map order.

The pure result has no generated evaluation/decision ID, timestamp, or
`evaluationKey`. QSP-04A/04E describe the full evaluation record with a stable
key and persistence metadata; W07 owns that record, idempotency, and events.
No schema, repository, event publisher, or DefaultStrategyRuntime exists in
this batch.
