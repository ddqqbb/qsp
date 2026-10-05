# Strategy Runtime — M3-W01-B01/B02 and M3-W06-B01/B02

Live, Paper, Backtest, Shadow, and Experiment share one `StrategyRuntime` contract
and one stateless `DefaultStrategyRuntime` implementation.
`ExecutionMode` identifies the evaluation scope; `LIVE` grants no trading permission.
The application context builder supplies all frozen inputs, including an already
resolved StrategyVersion and ConfigSnapshot. The Runtime performs no I/O and
reads no clock, mutable configuration, or random source.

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
full context graph or large Kline history. B01 defines the core Runtime fact
keys; later per-position evidence belongs to B02.

`StrategyEvaluationResult` contains one or more immutable decisions. Empty
results are rejected: emit explicit `NO_ACTION` or `SKIP` instead. It sorts
decisions by type (`BUY`, `SELL`, `HOLD`, `SKIP`, `NO_ACTION`), then Position UUID.
Construction invokes `StrategyEvaluationResultValidator` and rejects a second BUY, more than one SELL/HOLD for the same
Position, all duplicate decisions, and any combination with global `SKIP`
or `NO_ACTION` with `InvalidStrategyResultException`. These are structural
invariants. Logical result equality
is independent of input list/map order.
Evidence is capped at 16 facts, 64 characters per key, 256 per text value,
and 128 characters per exact decimal representation; no rounding occurs.

The pure result has no generated evaluation/decision ID, timestamp, or
`evaluationKey`. QSP-04A/04E describe the full evaluation record with a stable
key and persistence metadata; W07 owns that record, idempotency, and events.
No schema, repository, event publisher, evaluation/decision persistence, or
application orchestration is added by B01.

## Pure core behavior (M3-W06-B01)

The Runtime first checks the Version and ConfigSnapshot identities, frozen
hash presence, snapshot version/schema/as-of compatibility, and the immutable
context checks established in W01. A Draft or inconsistent input raises typed
`InvalidStrategyContextException`; it cannot reach the decision path. The
top-level Strategy status is not present in this pure input contract, so an
application adapter must handle disabled Strategies. CHAMPION status grants no
Live permission.

For LIVE, a frozen MarketReadiness other than READY yields only
`SKIP/MARKET_DATA_NOT_READY`. Other modes supply their own readiness facts and
do not inherit that LIVE gate. A missing or NOT_READY required Indicator yields
only `SKIP/INDICATOR_NOT_READY`; a FAILED Indicator throws typed
`StrategyCalculationFailureException`. Signal NOT_READY yields SKIP with the
existing `INDICATOR_NOT_READY` reason, reflecting the W04 required-indicator
not-ready path. Signal FAILED throws the same typed exception with SIGNAL
source. Failure is not a StrategyDecision; W07 must map it to a persisted
FAILED Evaluation without fabricating NO_ACTION or SKIP.

A READY Signal must carry a previously determined edge consistent with its
previous/current states. BUY_TRIGGER yields one untargeted BUY candidate with
`BUY_SIGNAL_EDGE`; NONE yields NO_ACTION, including GREEN→GREEN. A
SELL_CANDIDATE with no Position yields NO_ACTION with `POSITION_NOT_FOUND`.
With Position facts present, B02 emits one targeted SELL or HOLD per Position.
The Runtime never invents a
Position target, sells an account balance, or treats BUY as an Order. Evidence
contains only bounded, deterministic signal/readiness facts, with no timestamp,
random ID, full context graph, or secret.

## Multi-position exit candidates (M3-W06-B02)

One evaluation may contain one untargeted BUY plus any number of independent,
explicitly targeted SELL/HOLD decisions. Positions are evaluated independently;
the result sorts by DecisionType and then UUID, regardless of input insertion
order. When Positions were evaluated, even if all HOLD, no global NO_ACTION is
added. A prerequisite failure yields only global SKIP. Duplicate Position IDs,
wrong originating StrategyVersion, or an ExitMode different from the frozen
version definition are invalid context. W08 application orchestration must
resolve and group positions by their originating version and supply the matching
frozen signal and definition. Promotion never reassigns an existing Position.

`ExitPolicy` receives read-only PositionContext, SignalEdge, and the frozen
ExitDefinition and returns a pure candidate Decision. `ExitPolicyRegistry`
resolves the three V1 modes without a Runtime mode switch. FIXED_PROFIT sells
when precomputed `currentNetProfitRate >= minProfitRate`, including equality,
without requiring a sell edge. SIGNAL_AND_PROFIT sells only when the edge is
SELL_CANDIDATE and the precomputed rate reaches the frozen threshold; otherwise
it holds with `NO_SIGNAL_EDGE` or `PROFIT_NOT_ELIGIBLE`. A persistent RED state
alone does not retrigger SELL. An explicitly DEEP_HOLD losing Position yields
targeted HOLD/DEEP_HOLD_ACTIVE; there is no forced stop loss. Non-open/non-deep-
hold states yield HOLD/POSITION_NOT_SELLABLE; final sellability is M4 authority.

TRAILING_PROFIT observes supplied highest and current profit rates and reports
HOLD with `TRAILING_NOT_ACTIVATED`, `TRAILING_DRAWDOWN_NOT_REACHED`, or
`TRAILING_ACTIVE`. It does not issue SELL yet: the accepted frozen
`ExitDefinition.TrailingProfit` lacks the minimum exit profit and optional signal
rule required for the full QSP-05F/15G trailing trigger. These semantics must
be supplied in the formal later definition/valuation work; Runtime does not
invent a floor, update a peak, or persist activation. `TRAILING_STOP_TRIGGERED`
is reserved until that trigger can be evaluated safely.

`currentNetProfitRate` and `highestProfitRate` are immutable, precomputed input
facts. M3 does not derive them from market price, entry price, cost, or fees.
M4 must provide authoritative valuation, remaining cost basis, fee treatment,
peak persistence, Position lifecycle, and final TradeEligibility. Evidence
contains only Position ID, mode, the precomputed rate, and relevant thresholds
and peak facts as exact BigDecimal values. The policy and Runtime use no I/O,
clock, random value, repository, or mutation.

W07 owns persistence, evaluation keys, IDs,
events, and failure recording. W08 owns CLOSED-Kline orchestration and the
fresh-edge/recovery boundary: a reconstructed edge must not be supplied as a
fresh Live trigger. M4 owns Position and financial authority, capital
reservation, TradeEligibility, and execution.
