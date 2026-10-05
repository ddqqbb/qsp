# Strategy Runtime — M3-W01-B01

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

The W01 Indicator snapshot only contains identity, scope, status, and decimal
values. The W01 Signal snapshot only contains identity, scope, and status;
W04 owns states, scores, edges, and evidence. The StrategyConfigSnapshot here
is a frozen identity/reference; W05 owns configuration validation, lifecycle,
and hashing. `OptionalAISnapshot` is an opaque immutable input reference with
no provider call or fact timestamp. Consequently the context cannot validate
AI fact-time ordering; a later typed AI payload must include provenance/time
before it can carry time-sensitive data.

`PositionContext` and `PortfolioContext` are read-only input facts, with decimal
financial fields. M4 owns real Position/Portfolio financial authority and
supplies their adapters. No repository, capital reservation, PnL calculation,
or Trading side effect is present here. Pure context construction performs no
database, Redis, Binance, HTTP, WebSocket, or AI I/O and generates no random
business identifier.
