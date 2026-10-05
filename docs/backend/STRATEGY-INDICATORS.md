# Strategy Indicators — M3-W03-B02

An Indicator is a derived market fact, separate from Signal and StrategyDecision.
The Engine and history preparation are accepted W02 contracts. W03-B01/B02 provide all eleven initial V1 production calculators.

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
are specified below.

The Engine reports outcome and monotonic elapsed duration through pure
`IndicatorObservation`. Its Micrometer adapter records calculations, failures,
not-ready, and duration metrics under `qsp.strategy.indicator.*`, with only
indicatorType and result tags. Calculator failures have bounded structured
scope/key/reason logging; full history is never logged. Telemetry exceptions do
not alter business results. No indicator cache or snapshot persistence is added.
W05 owns StrategyVersion freeze and definition hash,
and later batches own Signal and Decision behavior.

## M3-W03-B01 price formulas

**FORMAL QSP RULE:** Production calculators are pure functions of ordered CLOSED
Klines and a validated definition. They emit derived numerical facts only. Each
calculator declares its minimum `HistoryRequirement`, uses `BigDecimal` and the
shared `MathContext(34, HALF_EVEN)` project precision policy, and returns typed
READY, NOT_READY, or FAILED results. Invalid parameters are `INVALID_PARAMETERS`;
too few bars are `INSUFFICIENT_HISTORY`; a nonpositive selected price is
`INVALID_MARKET_INPUT`. They do not perform I/O or read a clock or random source.
The Market domain guarantees positive OHLC prices; the public Kline view does
not enforce that guarantee, so calculators check selected prices too.

`priceField` accepts only the `CLOSE` token and defaults to `CLOSE` when omitted.
An explicit unsupported token fails; no property lookup or fallback is used.
Scalar results use component `value`. Parameter periods/lookback are positive
integer values; unexpected keys and scalar types fail. MACD also requires
`slowPeriod > fastPeriod` and all three periods positive. All eleven initial
calculators are available through `IndicatorCalculatorRegistry.production()`.

| Type | Parameters | Minimum CLOSED bars | Output |
| --- | --- | ---: | --- |
| EMA | `period`, optional `priceField` | `period` | `value` |
| SMA | `period`, optional `priceField` | `period` | `value` |
| RSI | `period`, optional `priceField` | `period + 1` | `value` |
| MACD | `fastPeriod`, `slowPeriod`, `signalPeriod`, optional `priceField` | `slowPeriod + signalPeriod - 1` | `macd`, `signal`, `histogram` |
| PRICE_CHANGE | `lookback` | `lookback + 1` | `value` |

**FORMAL QSP RULE:** SMA is the sum of the last `period` selected prices divided
by `period`, including the current CLOSED bar. It ignores older surplus bars;
only its used suffix must be continuous. PRICE_CHANGE follows the same suffix
rule. EMA, RSI, and MACD consume all supplied history for recursive state, so
that entire consumed history must be continuous or the result is
`INVALID_MARKET_INPUT`.

**V1 PROJECT POLICY:** EMA starts with the arithmetic mean of the first
`period` supplied, contiguous prices. For each later bar, `alpha =
2 / (period + 1)` and `EMA_t = EMA_(t-1) + alpha * (price_t - EMA_(t-1))`.
Exactly `period` bars yield the seed. Additional older supplied bars change
the seed window and are consumed in ascending order. The result is the final
EMA at `asOf`; no input is sorted, skipped, or filled.

**V1 PROJECT POLICY:** RSI uses Wilder initialization and smoothing. The first
`period + 1` prices produce `period` adjacent deltas. Their positive and
negative magnitudes form initial gain and loss sums, equivalent to simple
average gain/loss after division by `period`. For later delta, each sum becomes
`oldSum * (period - 1) / period + currentGainOrLoss`; this is algebraically the
Wilder average recurrence. RSI is `100 * gainSum / (gainSum + lossSum)` under
the shared precision policy. With no losses and some gains it is `100`; with
no gains and some losses it is `0`; an entirely flat history is `50`.
These valid zero edges do not cause division exceptions or FAILED results.

**V1 PROJECT POLICY:** MACD uses the same SMA-seeded EMA algorithm for fast and
slow lines. Fast EMA first exists at bar `fastPeriod`; slow EMA and first MACD
line exist at bar `slowPeriod`. MACD line is fast EMA minus slow EMA. The
signal EMA is seeded with the SMA of the first `signalPeriod` MACD values and
then recursively updated with factor `2 / (signalPeriod + 1)`. Thus the first
fully READY result is at bar `slowPeriod + signalPeriod - 1`. Histogram is
`macd - signal`. All three components are required and named exactly as shown.

**V1 PROJECT POLICY:** PRICE_CHANGE compares current CLOSE with CLOSE exactly
`lookback` bars before it: `(close_now - close_N) / close_N`. The current bar
has index `size - 1`; the baseline has index `size - 1 - lookback`. Thus
`lookback + 1` CLOSED bars are necessary. A zero or negative baseline violates
Market price invariants and yields `INVALID_MARKET_INPUT`, never a synthetic
successful value.

Formula regression tests use fixed CLOSED Kline vectors with explicit numeric
expectations for seeding, updates, warm-up boundaries, zero edges, and the
named MACD components. The arithmetic policy is calculation authority;
presentation formatting and arbitrary per-calculator `setScale` are absent.

The accepted W02 `IndicatorContextBuilder` currently requests only the declared
minimum bars. For EMA/RSI/MACD that means it supplies their first-ready window;
the calculators also process additional contiguous bars when supplied by a
caller. A later Strategy evaluation orchestration must freeze the historical
loading depth or start point so Live and backtest use the same context policy.
This is tracked as M3-HISTORY-01, without changing W02's accepted Builder here.

## M3-W03-B02 volume, flow, volatility, and structure formulas

**FORMAL QSP RULE:** These calculators consume ordered CLOSED Market Kline public
facts only, return numerical `value` components, and declare their own history
requirements. All calculation uses `BigDecimal` under the accepted V1 project
`MathContext(34, HALF_EVEN)`; no binary floating point or presentation scale
is calculation authority. Invalid parameters yield `FAILED/INVALID_PARAMETERS`,
insufficient bars yield `NOT_READY/INSUFFICIENT_HISTORY`, and invalid selected
Market facts yield `FAILED/INVALID_MARKET_INPUT`. The Market domain guarantees
nonnegative volume and `takerBuyBaseVolume <= baseVolume`; the calculators
validate selected facts because the public view itself is a projection.

| Type | Parameters | Minimum CLOSED bars | Formula / output `value` |
| --- | --- | ---: | --- |
| VOLUME_MA | `period > 0`, `volumeField` | `period` | Mean volume over trailing N bars, current included |
| VOLUME_RATIO | `period > 0`, `volumeField` | `period + 1` | Current volume / mean of preceding N bars |
| TAKER_BUY_RATIO | none | 1 | Current `takerBuyBaseVolume / baseVolume` |
| ATR | `period > 0` | `period + 1` | Wilder ATR over previous-close True Range |
| RECENT_HIGH | `lookback > 0` | `lookback` | Maximum high over trailing N bars, current included |
| RECENT_LOW | `lookback > 0` | `lookback` | Minimum low over trailing N bars, current included |

**FORMAL QSP RULE:** `volumeField` supports `BASE_VOLUME` and `QUOTE_VOLUME`,
using the corresponding authoritative raw Market facts; quote volume is not
reconstructed from price. An explicit unsupported field fails. ATR True Range for bar i is
`max(high_i - low_i, abs(high_i - close_(i-1)), abs(low_i - close_(i-1)))`.
Recent High/Low include the current CLOSED bar. There are no Signal thresholds.

**V1 PROJECT POLICY:** Both volume calculators require an explicit
`volumeField` token. Volume MA averages the trailing N bars including current.
Volume Ratio follows QSP's recommended current / preceding N mean definition;
the current bar is excluded from its baseline. Taker Buy Ratio adopts QSP's
recommended base-volume formula using current raw Market facts.
Volume Ratio with zero preceding mean yields
`FAILED/DIVISION_BY_ZERO`, including the zero-current case; no synthetic
numeric ratio is assigned. Taker Buy Ratio for a zero-volume bar yields READY
`value = 0`; the Market invariant then requires taker-buy volume to be zero.

**V1 PROJECT POLICY:** ATR starts at the second supplied bar, using the first
bar's close as previous close. The first `period` True Ranges are averaged for
the seed at `period + 1` bars. Each later value is
`(previousATR * (period - 1) + currentTR) / period`, rounded only by the shared
MathContext. ATR consumes all supplied contiguous history and can change when
the caller supplies additional earlier bars. Volume MA, Volume Ratio, Recent
High, and Recent Low use only their declared trailing suffix; surplus earlier
history does not affect their values.

Fixed regression vectors include volume `[1,2,4]` with MA(2) `3`, volume
`[1,3,8]` with Ratio(2) `4`, taker-buy/base `1/4 = 0.25`, and ATR(2)
True Ranges `[3,9,13]` producing seed `6` then `9.5`. Tests also cover
one-less warm-up, gap-up/down, zero denominators, full/zero taker buy,
high-precision decimals, all three extreme positions, extra history,
deterministic repetition, and no input mutation. Engine remains formula
agnostic and calculator I/O free. M3-HISTORY-01 remains open for frozen
Live/backtest history loading depth.
