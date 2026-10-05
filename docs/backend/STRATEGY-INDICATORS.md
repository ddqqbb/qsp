# Strategy Indicators — M3-W02-B01

An Indicator is a derived market fact, separate from Signal and StrategyDecision.
This batch defines contracts and a registry. It does not add an Indicator Engine,
history loading or validation, readiness aggregation, or formula calculators.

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
keeps StrategyVersion ID, symbol, interval, as-of Kline open time, status, and
immutable key-sorted results. B02 will define status aggregation; the B01
constructor does not claim to calculate it. No clock-generated timestamp exists.

`HistoryRequirement` declares a positive CLOSED-bar count and whether a prior
close is needed. A pure `IndicatorCalculator` reports its type and history
requirement, and calculates from an `IndicatorContext` and definition.
`IndicatorContext` copies a list of public `market.api.MarketKlineView` facts
and rejects OPEN facts. B02 owns ordering, duplicate, gap, and no-look-ahead
validation. Calculators have no I/O, clock, AI, Signal, or Decision authority.

`IndicatorCalculatorRegistry` maps each type to one calculator using immutable
constructor registration. Duplicate types fail immediately; unsupported lookup
raises a typed error. Registration needs no Runtime edit or giant switch.
W03 will validate formula-specific parameters and implement the calculators.
W02-B02/W03 will establish calculation precision and rounding. W05 owns
StrategyVersion freeze and canonical definition hashing.
