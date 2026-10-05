# Strategy Indicators — M3-W02-B02

An Indicator is a derived market fact, separate from Signal and StrategyDecision.
This batch adds the Engine and history preparation, without production formulas.

The initial `IndicatorType` values are EMA, SMA, RSI, MACD, VOLUME_MA,
VOLUME_RATIO, TAKER_BUY_RATIO, ATR, RECENT_HIGH, RECENT_LOW, and PRICE_CHANGE.
Periods and input selection are definition parameters, never enum variants.
`IndicatorDefinition` holds a type, canonical `IndicatorKey`, sorted immutable
parameters, and caller-supplied schema version. Parameters are limited to integer,
`BigDecimal`, token, and boolean scalars. Their canonical representation determines
the key together with the type. `IndicatorRequirement` holds a human alias, the
definition, and an explicit required flag. Different configured instances of one
type have different keys; aliases such as `trend.fast` and `trend.slow` are
available to future Signal definitions.

`IndicatorStatus` is exactly READY, NOT_READY, or FAILED. `IndicatorResult`
holds an immutable `IndicatorValue` with one or several named `BigDecimal`
components only when READY. NOT_READY and FAILED hold a typed machine reason
and detail. Missing history is not represented as zero or FAILED. `IndicatorSnapshot`
keeps StrategyVersion ID, symbol, interval, as-of Kline open time, aggregate
`IndicatorSnapshotStatus`, and immutable key-sorted results. No clock-generated
timestamp exists.

`HistoryRequirement` declares a positive CLOSED-bar count and whether a prior
close is needed. A pure `IndicatorCalculator` reports its type and history
requirement, and calculates from an `IndicatorContext` and definition.
`IndicatorContext` freezes scope, as-of T, interval duration, and a copy of public
`market.api.MarketKlineView` facts. It rejects OPEN facts. Engine rejects mixed
symbol/interval, non-ASC or duplicate open times, and future bars as typed
`INVALID_MARKET_INPUT`; it never sorts or truncates. Calculators have no I/O,
business clock, AI, Signal, or Decision authority.

`IndicatorCalculatorRegistry` maps each type to one calculator using immutable
constructor registration. Duplicate types fail immediately; unsupported lookup
raises a typed error. Registration needs no Runtime edit or giant switch.
`DefaultIndicatorEngine` resolves only declared requirements through the Registry.
An exact duplicate or reused alias is invalid. Different aliases may share one
definition key: it calculates once and stores one result. Different parameter sets
calculate separately. Input requirement order does not change snapshot content.

Each calculator declares `HistoryRequirement`; `totalClosedBars()` includes the
prior-close flag exactly once. `IndicatorContextBuilder` uses the maximum total
to request CLOSED history through `MarketQueryService.closedKlines` over
`[T - (N - 1) * MarketInterval.duration(), T + duration())`. Strategy obtains
that duration through `MarketQueryService.intervalDuration`, preserving
the Modulith public boundary. Arithmetic is checked.
Pagination uses a fixed page size at most 200 and at most N pages, rejecting
empty continuing pages or repeated cursors. No repository, Binance, or recovery
call is made. The existing model has minimum history and prior-close, but no
preferred history count.

The Engine checks each required suffix ending exactly at T. Missing T or too few
bars yields NOT_READY/INSUFFICIENT_HISTORY without calling the calculator. A gap
inside the suffix yields NOT_READY/INVALID_MARKET_INPUT; gaps in older surplus
history do not block shorter indicators. Continuity uses openTime and interval
duration, not provider closeTime. Unsupported calculators produce explicit
FAILED/UNSUPPORTED_INDICATOR. Ordinary calculator exceptions produce
FAILED/CALCULATION_FAILED and leave other results intact; JVM Error propagates.

Snapshot aggregation is deterministic: required FAILED -> FAILED; otherwise
required NOT_READY -> NOT_READY; otherwise any optional non-READY ->
PARTIALLY_READY; otherwise READY, including an empty requirement list. No missing
value becomes zero or null readiness.

`IndicatorPrecision` is the project policy for W03: BigDecimal,
`MathContext(34, HALF_EVEN)`, and explicit `RoundingMode.HALF_EVEN`. QSP does not
mandate that numeric precision constant. Presentation formatting stays separate;
there is no blanket `setScale`. Formula-specific zero-denominator semantics
remain W03 work.

The Engine reports outcome and monotonic elapsed duration through pure
`IndicatorObservation`. Its Micrometer adapter records calculations, failures,
not-ready, and duration metrics under `qsp.strategy.indicator.*`, with only
indicatorType and result tags. Calculator failures have bounded structured
scope/key/reason logging; full history is never logged. Telemetry exceptions do
not alter business results. No indicator cache or snapshot persistence is added.
W03 implements formulas, W05 owns StrategyVersion freeze and definition hash,
and later batches own Signal and Decision behavior.
