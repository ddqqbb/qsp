# QSP-04B Indicator 可插拔计算框架 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `strategy`  
> **Capability**: Pluggable Indicator Engine  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.strategy`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的可插拔 Indicator Engine。

核心目标：

> 指标是“市场事实的派生计算”，不是交易规则。

当前 V1 可以提供：

```text
EMA
SMA
RSI
MACD
Volume MA
Volume Ratio
Taker Buy Ratio
ATR
Recent High
Recent Low
Price Change
```

但这些只是第一批 Calculator，不是 QSP 永久固定的策略指标。

未来增加：

```text
VWAP
ADX
CCI
OBV
Bollinger Bands
custom buy pressure
market structure
```

时，不应修改 Strategy Runtime 核心模型。

---

# 2. Fundamental Separation

必须保持：

```text
Market Fact
→ Indicator
→ Signal
→ Signal Edge
→ Strategy Decision
```

严禁：

```text
Indicator Calculator
→ BUY / SELL
```

例如：

正确：

```text
RSI_14 = 72.4
```

错误：

```text
RSI > 70
→ SELL
```

后者属于 Signal/Strategy Definition。

---

# 3. Scope

本规格包含：

```text
IndicatorDefinition
IndicatorRequirement
IndicatorKey
IndicatorValue
IndicatorContext
IndicatorCalculator
IndicatorRegistry
IndicatorEngine
IndicatorSnapshot
warm-up
required market history
parameter validation
dependency handling
determinism
precision
calculation failure
structured readiness
tests
```

---

# 4. Non-Goals

本规格不定义：

```text
GREEN / RED / NEUTRAL thresholds
Signal Score formula
Signal Edge
BUY/SELL decision
Position exit
Trading eligibility
AI indicator generation
Python ML service
```

这些属于后续规格。

---

# 5. Module Placement

V1 Indicator 属于：

```text
strategy
```

推荐：

```text
com.qsp.strategy.domain.indicator
```

或按当前项目模块结构：

```text
strategy/
├── api/
├── application/
├── domain/
│   └── indicator/
└── internal/
    └── indicator/
```

不要现在拆成独立微服务或 Maven module。

---

# 6. Core Abstraction

建议：

```java
public interface IndicatorCalculator {

    IndicatorType type();

    IndicatorResult calculate(
        IndicatorContext context,
        IndicatorDefinition definition
    );
}
```

具体 Calculator：

```text
EmaIndicatorCalculator
SmaIndicatorCalculator
RsiIndicatorCalculator
MacdIndicatorCalculator
AtrIndicatorCalculator
VolumeMovingAverageCalculator
VolumeRatioIndicatorCalculator
TakerBuyRatioIndicatorCalculator
RecentHighIndicatorCalculator
RecentLowIndicatorCalculator
PriceChangeIndicatorCalculator
```

---

# 7. Calculator Responsibility

Calculator 只负责：

```text
validate supported definition
read required market inputs
calculate value(s)
return result
```

不负责：

```text
query database
query Binance
emit Signal
emit StrategyDecision
write Redis
write PostgreSQL
call AI
```

---

# 8. IndicatorType

定义稳定类型，例如：

```text
EMA
SMA
RSI
MACD
ATR
VOLUME_MA
VOLUME_RATIO
TAKER_BUY_RATIO
RECENT_HIGH
RECENT_LOW
PRICE_CHANGE
```

不要使用：

```text
EMA_9
EMA_21
RSI_14
```

作为固定 Enum。

周期是参数，不是类型。

---

# 9. IndicatorDefinition

建议：

```text
IndicatorDefinition
├── key
├── type
├── parameters
└── input
```

示例：

```text
type = EMA
parameters = {
  period: 9,
  priceField: CLOSE
}
```

---

# 10. IndicatorKey

同一种 Indicator 可以存在多个实例。

例如：

```text
EMA(period=9)
EMA(period=21)
RSI(period=14)
```

因此 Snapshot 不能只按：

```text
IndicatorType
```

索引。

需要稳定：

```text
IndicatorKey
```

---

# 11. Key Identity

`IndicatorKey` 必须由：

```text
type
normalized parameters
input definition
```

确定。

相同定义必须得到相同 Key。

不同参数必须不同。

---

# 12. Human Alias

StrategyVersion 可以为 Requirement 提供：

```text
alias = "trend.fast"
alias = "trend.slow"
alias = "momentum.rsi"
```

Alias 用于：

```text
Signal Definition
Evidence
UI
```

但 Calculator 本身不依赖策略业务名称。

---

# 13. IndicatorRequirement

每个 StrategyVersion 声明自己的指标需求：

```text
IndicatorRequirement
├── alias
├── definition
└── required
```

示例：

```text
Strategy V1
├── trend.fast = EMA(period=9)
├── trend.slow = EMA(period=21)
├── momentum.rsi = RSI(period=14)
└── flow.takerBuy = TAKER_BUY_RATIO
```

---

# 14. Strategy-Specific Requirements

未来 Strategy V2：

```text
VWAP
ATR(14)
ADX(14)
VOLUME_RATIO(20)
```

Indicator Engine 只计算 V2 声明的指标。

不要每根 Kline 把系统支持的所有指标全部计算一遍。

---

# 15. Parameters

不要以：

```text
Map<String, Object>
```

直接贯穿整个计算代码。

可以在配置/序列化边界使用 JSON-like 参数。

进入 Calculator 后应验证并转换为明确参数类型，例如：

```text
MovingAverageParameters
RsiParameters
MacdParameters
AtrParameters
```

---

# 16. Parameter Validation

例如：

```text
period > 0
fastPeriod > 0
slowPeriod > fastPeriod
signalPeriod > 0
lookback > 0
priceField supported
```

非法 Strategy Definition 应尽量在：

```text
StrategyVersion validation / activation
```

阶段被拒绝，而不是等 Live 运行时才发现。

---

# 17. IndicatorContext

建议：

```text
IndicatorContext
├── symbol
├── interval
├── asOf
└── closedKlines
```

其中：

```text
closedKlines
```

必须：

- 同一 symbol；
- 同一 interval；
- 按 openTime ASC；
- 全部 CLOSED；
- 不包含 asOf 之后数据。

---

# 18. No OPEN Candle

V1 正式 Indicator Snapshot 只使用：

```text
CLOSED Kline
```

不得将当前未完成 OPEN Candle 混入正式策略指标。

UI 可以单独展示实时 OPEN Candle。

---

# 19. No Look-Ahead

若评估：

```text
asOf = 12:45 candle
```

Indicator 输入不能包含：

```text
13:00
```

之后的数据。

这是 Live/Backtest 一致性的硬约束。

---

# 20. History Loading

Indicator Calculator 不自己查询 Market Repository。

Application 层：

```text
IndicatorContextBuilder
```

根据 Requirements 计算最大历史需求，然后通过 Market Public Query 一次性加载。

---

# 21. History Requirement

每个 Calculator 必须能够声明：

```text
minimumBars
preferredBars
```

或等价的：

```text
historyRequirement(definition)
```

这样 Context Builder 知道需要多少 CLOSED Kline。

---

# 22. Warm-Up

如果历史不足：

```text
IndicatorResult = NOT_READY
Reason = INSUFFICIENT_HISTORY
```

不能：

```text
用已有 5 根数据计算 EMA21
```

然后假装正式可用。

---

# 23. Warm-Up Is Per Indicator

例如：

```text
EMA9 = READY
EMA21 = NOT_READY
```

整个 Indicator Snapshot 可以表达：

```text
PARTIALLY_READY
```

Strategy 如果要求两者都 required：

```text
Strategy Runtime → SKIP / INDICATOR_NOT_READY
```

---

# 24. Readiness

建议：

```text
READY
NOT_READY
FAILED
```

Snapshot 层可聚合：

```text
READY
PARTIALLY_READY
NOT_READY
FAILED
```

不要用：

```text
null
```

表示指标未准备好。

---

# 25. IndicatorResult

建议：

```text
IndicatorResult
├── key
├── status
├── values
├── reasonCode
└── evidence
```

简单指标：

```text
EMA → one value
```

多值指标：

```text
MACD
├── macd
├── signal
└── histogram
```

因此不能假设每个 Indicator 只有一个 Decimal。

---

# 26. IndicatorValue

推荐受控结构：

```text
IndicatorValue
```

支持：

```text
scalar decimal
named decimal components
```

V1 不需要支持任意 Java Object。

保持可：

```text
serialize
persist
compare
replay
```

---

# 27. BigDecimal

所有价格/数量派生的正式数值：

```text
BigDecimal
```

不要用：

```text
double
float
```

作为最终 Indicator Result。

内部算法如确有数学库限制需要 double，必须明确转换边界和误差策略；V1 优先纯 BigDecimal 实现。

---

# 28. MathContext

建立统一：

```text
MathContext
scale
rounding policy
```

不要每个 Calculator 随意：

```java
setScale(8, ...)
setScale(12, ...)
```

指标计算精度应足够高，展示层再格式化。

---

# 29. Division

涉及：

```text
ratio
average
RSI
ATR-related average
```

的除法必须显式：

```text
MathContext / RoundingMode
```

禁止 BigDecimal 无终止小数导致运行时异常。

---

# 30. Zero Division

例如：

```text
TakerBuyRatio
VolumeRatio
RSI
```

可能遇到分母为 0。

必须定义稳定语义：

```text
NOT_READY
zero
special mathematically-defined value
```

具体由指标公式决定。

不得让：

```text
ArithmeticException
```

成为正常行情数据路径。

---

# 31. EMA

支持参数：

```text
period
priceField
```

V1 默认 priceField：

```text
CLOSE
```

初始 seed 算法必须固定并测试，例如：

```text
SMA seed
```

或其他明确方法。

不要让实现版本之间悄悄变化。

---

# 32. SMA

定义：

```text
sum(last N selected prices) / N
```

必须恰好满足：

```text
N bars
```

才能 READY。

---

# 33. RSI

RSI 公式和初始化方式必须在代码注释/Test 中固定。

至少参数：

```text
period
priceField
```

对于：

```text
no losses
no gains
```

等边界情况必须有明确结果。

---

# 34. MACD

参数：

```text
fastPeriod
slowPeriod
signalPeriod
priceField
```

输出：

```text
macd
signal
histogram
```

Warm-Up 要覆盖慢 EMA 和 Signal line 的初始化需求。

---

# 35. ATR

输入：

```text
high
low
previous close
```

因此至少需要：

```text
period + prior bar
```

等实际算法所需历史。

不要只用当前：

```text
high-low
```

冒充 ATR。

---

# 36. Volume MA

参数：

```text
period
volumeField
```

V1 默认可支持：

```text
BASE_VOLUME
QUOTE_VOLUME
```

---

# 37. Volume Ratio

概念：

```text
current volume / moving average volume
```

必须明确：

```text
moving average 是否包含 current bar
```

V1 固定一种定义并写 Test。

不要让实现者自由选择。

推荐：

```text
current closed bar volume
/
average of preceding N closed bars
```

这样避免当前值同时污染基准。

---

# 38. Taker Buy Ratio

基于 Market 已保留：

```text
takerBuyBaseVolume
baseVolume
```

或：

```text
takerBuyQuoteVolume
quoteVolume
```

选择一种 canonical 定义并配置/文档化。

V1 推荐：

```text
takerBuyBaseVolume / baseVolume
```

若 baseVolume = 0，返回明确边界结果。

---

# 39. Recent High / Low

参数：

```text
lookback
price field semantics
```

推荐：

```text
Recent High = max(highPrice over last N closed bars)
Recent Low  = min(lowPrice over last N closed bars)
```

明确是否包含当前 Closed Kline。

V1 推荐包含当前评估 Candle。

---

# 40. Price Change

必须明确基准：

```text
current close vs previous close
```

或：

```text
current close vs N bars ago close
```

因此定义需要：

```text
lookback
```

推荐：

```text
(close_now - close_N) / close_N
```

并明确 N 的索引语义。

---

# 41. Calculator Registry

建议：

```text
IndicatorCalculatorRegistry
```

按：

```text
IndicatorType
```

找到 Calculator。

启动时验证：

```text
one calculator per supported type
```

重复注册：

```text
fail fast
```

---

# 42. No Giant Switch

避免：

```java
switch(type) {
  case EMA: ...
  case RSI: ...
  case MACD: ...
  ...
}
```

不断增长。

Registry + Calculator 负责扩展。

---

# 43. Spring Integration

Calculator 可以是 Spring Bean。

Registry 在启动时注入：

```text
List<IndicatorCalculator>
```

然后建立 immutable map。

但核心 Calculator 仍应可以脱离 Spring Unit Test。

---

# 44. Indicator Engine

建议：

```java
public interface IndicatorEngine {

    IndicatorSnapshot calculate(
        IndicatorContext context,
        List<IndicatorRequirement> requirements
    );
}
```

Engine 负责：

```text
deduplicate equivalent definitions
resolve calculators
check history
calculate
aggregate readiness
```

---

# 45. Deduplication

如果 Strategy Definition 中两个 alias 指向相同：

```text
EMA(period=21)
```

Engine 可以只计算一次，然后映射两个 alias。

不要重复执行完全相同计算。

---

# 46. Calculation Ordering

V1 Indicator 主要直接依赖 Market Kline。

未来可能出现：

```text
Indicator B depends on Indicator A
```

V1 不建立通用 DAG Engine。

如果当前确实需要复合指标，优先在对应 Calculator 内明确实现或后续扩展 Dependency Contract。

避免过早复杂化。

---

# 47. Unsupported Indicator

StrategyVersion 声明：

```text
ADX
```

但系统没有 Calculator：

```text
activation validation should fail
```

如果运行时仍遇到：

```text
FAILED / UNSUPPORTED_INDICATOR
```

不能静默跳过 required Indicator。

---

# 48. Optional Indicator

Requirement 可以：

```text
required = false
```

Optional Indicator 失败时，是否允许 Strategy 继续，由 Strategy Definition 明确。

V1 如果没有实际需求，可先只支持 required=true，但模型不要阻止未来扩展。

---

# 49. Snapshot Identity

建议 Indicator Snapshot 至少关联：

```text
strategyVersionId
symbol
interval
asOfKlineOpenTime
calculatedAt
definitionHash
```

如果多个 StrategyVersion 有相同 Requirement，也可以未来复用计算。

V1 不要求做复杂跨策略缓存。

---

# 50. definitionHash

对规范化后的：

```text
IndicatorRequirements
```

生成稳定 Hash，有助于：

```text
audit
cache
replay
```

Hash 算法和 canonical serialization 必须稳定。

如果当前没有实际使用场景，可以先保留设计，不强制落库。

---

# 51. Snapshot Immutability

生成后的 IndicatorSnapshot：

```text
immutable
```

不能在 Signal Engine 里修改某个值。

新 Kline 到来：

```text
new Snapshot
```

---

# 52. Persistence

V1 可以先按实际审计需求决定是否永久保存每个 Indicator Snapshot。

但是 Strategy Decision 的 Replay/Audit 必须最终能够关联到：

```text
exact StrategyVersion
market asOf
indicator definition
computed values
```

04E 会进一步定义审计策略。

---

# 53. Recompute vs Persist

原则：

```text
Market Kline + Indicator Definition + Runtime Revision
```

理论上可以重算。

但为了：

```text
decision explainability
research
production incident analysis
```

关键 Evaluation 的 Indicator values 建议随 Evaluation Evidence/Snapshot 持久化或可追溯。

不要为了节省极少存储导致无法解释交易。

---

# 54. Cache

可以缓存：

```text
latest IndicatorSnapshot
```

但 Cache 不是 Source of Truth。

Cache Key 至少：

```text
strategyVersionId
symbol
interval
asOf
```

或基于 definition hash。

V1 无需先实现复杂 Redis Indicator Cache。

---

# 55. Determinism

同样：

```text
same ordered CLOSED Klines
same IndicatorDefinition
same calculator code revision
=
same IndicatorResult
```

Calculator 不使用：

```text
current time
random
network
DB
```

---

# 56. Calculation Time

`calculatedAt` 是 Processing Metadata。

它不能参与指标数值计算。

Backtest 结果不能因为执行日期不同而改变。

---

# 57. Error Classification

Reason Code 至少：

```text
INDICATOR_READY
INSUFFICIENT_HISTORY
UNSUPPORTED_INDICATOR
INVALID_PARAMETERS
INVALID_MARKET_INPUT
DIVISION_BY_ZERO
CALCULATION_FAILED
```

对于数学上已定义的零分母边界，不应错误标记失败。

---

# 58. Failure Isolation

一个 Indicator Calculator 异常：

```text
must not crash entire application
```

Engine 应：

```text
capture/classify
mark result FAILED
```

但 required Indicator FAILED：

```text
Snapshot not READY
```

Strategy 后续 SKIP。

---

# 59. Programming Bug

不要吞掉所有：

```text
RuntimeException
```

然后假装正常。

必须：

```text
structured error log
metric
FAILED result
```

并保留 cause。

严重 invariant violation 可继续向上失败，由 Application 记录。

---

# 60. Observability

建议 Metrics：

```text
qsp.strategy.indicator.calculations
qsp.strategy.indicator.failures
qsp.strategy.indicator.not_ready
qsp.strategy.indicator.duration
```

Tags：

```text
indicatorType
result
```

不要用：

```text
strategyVersionId
raw parameters
```

作为高基数 tag。

---

# 61. Structured Logging

失败日志包含：

```text
strategyVersionId
symbol
interval
asOf
indicatorType
indicatorKey
reasonCode
```

参数可以结构化输出，但不要把巨大历史 Kline 数组打印出来。

---

# 62. Context History Ordering

Engine 开始前验证：

```text
closedKlines sorted ASC
```

可以选择：

```text
reject unsorted input
```

而不是悄悄 sort。

推荐 Context Builder 负责排序，Engine 验证。

这样错误更容易发现。

---

# 63. Duplicate Kline Input

同一个：

```text
symbol + interval + openTime
```

在 IndicatorContext 不应出现两次。

发现 duplicate：

```text
INVALID_MARKET_INPUT
```

不要默默去重，因为这可能掩盖上游 bug。

---

# 64. Gap Input

是否允许有 Gap 取决于 Indicator 的正式策略语义。

V1 正式 Live IndicatorContext 来自：

```text
Market READY
```

因此默认要求：

```text
required history continuous
```

发现 Gap：

```text
NOT_READY / INVALID_MARKET_INPUT
```

不要跨缺口计算假装连续。

---

# 65. Backtest Data

Backtest IndicatorContext 同样必须保证：

```text
ordered
closed
no look-ahead
required continuity
```

这样 Live/Backtest 数值才一致。

---

# 66. Formula Regression Fixtures

对每个核心 Indicator 建立小型固定 Candle Dataset。

固定预期结果。

未来重构 Calculator 时：

```text
same fixture
→ same result
```

如果算法定义有意改变，应创建新的版本/明确 migration，而不是静默修改历史语义。

---

# 67. Reference Validation

建议测试阶段使用一个可信数学实现或手工计算样本验证公式。

但 Production 不需要引入 Python。

不要为了计算 EMA/RSI 就新增 Python Service。

---

# 68. Unit Tests: Common Contract

所有 Calculator 应通过共同 Contract Tests：

```text
reject wrong type
reject invalid params
insufficient history → NOT_READY
same input → same result
no mutation of input
no future data
```

可以建立：

```text
IndicatorCalculatorContractTest
```

但不要为了测试抽象而让测试难读。

---

# 69. EMA Tests

至少：

```text
period validation
insufficient bars
seed calculation
next EMA
precision
```

---

# 70. SMA Tests

至少：

```text
exact N bars
more than N uses correct window
precision
```

---

# 71. RSI Tests

至少：

```text
normal gains/losses
all gains
all losses
flat prices
warm-up
```

---

# 72. MACD Tests

至少：

```text
fast/slow validation
signal line
histogram
warm-up
```

---

# 73. ATR Tests

至少：

```text
gap-up true range
gap-down true range
normal range
warm-up
```

---

# 74. Volume Tests

至少：

```text
volume MA
volume ratio
zero baseline
current bar inclusion/exclusion rule
```

---

# 75. Taker Buy Ratio Tests

至少：

```text
normal
0 volume
full taker buy
precision
```

---

# 76. Recent High/Low Tests

至少：

```text
window selection
includes current closed bar
correct max/min
```

---

# 77. Price Change Tests

至少：

```text
positive
negative
zero
zero denominator policy
lookback boundary
```

---

# 78. Engine Tests

至少：

```text
multiple requirements
same definition deduplication
unsupported calculator
partial readiness
required failure
deterministic snapshot
```

---

# 79. Strategy Runtime Integration Test

建立一个不访问 DB 的组合测试：

```text
Closed Kline fixtures
→ IndicatorEngine
→ IndicatorSnapshot
→ StrategyContext
→ StrategyRuntime
```

证明 Runtime 可以消费动态 Indicator Snapshot，而不依赖固定 EMA/RSI 字段。

---

# 80. Extensibility Test

测试中增加一个简单：

```text
TestIndicatorCalculator
```

注册后 Engine 可以使用。

不修改：

```text
DefaultStrategyRuntime
```

这是“可插拔”能力的关键验收。

---

# 81. Implementation Tasks

## Task 1 — Define Indicator Model

实现：

```text
IndicatorType
IndicatorKey
IndicatorDefinition
IndicatorRequirement
IndicatorStatus
IndicatorResult
IndicatorSnapshot
```

## Task 2 — Define Indicator Context

只允许：

```text
ordered CLOSED Market Klines
```

## Task 3 — Define Calculator Contract

实现：

```text
IndicatorCalculator
historyRequirement
calculate
```

## Task 4 — Implement Registry

保证：

```text
one calculator per type
fail-fast duplicates
```

## Task 5 — Implement Engine

按 Strategy Requirements：

```text
resolve
deduplicate
validate history
calculate
aggregate readiness
```

## Task 6 — Implement Initial Calculators

完成：

```text
EMA
SMA
RSI
MACD
Volume MA
Volume Ratio
Taker Buy Ratio
ATR
Recent High
Recent Low
Price Change
```

## Task 7 — Implement Precision Policy

统一：

```text
MathContext
rounding
```

## Task 8 — Implement Context Builder Hook

Application 根据 Requirement 加载足够 Market history。

## Task 9 — Add Observability

Metric + structured errors。

## Task 10 — Add Formula/Engine Tests

覆盖核心公式和插件扩展。

---

# 82. Acceptance Criteria

完成本规格后必须满足：

1. Indicator 与 Signal/Decision 明确分离。
2. Calculator 不产生 BUY/SELL。
3. IndicatorType 不把 period 写死在 Enum 名。
4. 同一种 Indicator 支持多个参数实例。
5. StrategyVersion 可声明自己的 IndicatorRequirements。
6. Engine 只计算所需 Indicator。
7. Calculator 不访问数据库。
8. Calculator 不访问 Binance。
9. Calculator 不访问 Redis。
10. Calculator 不调用 AI。
11. Calculator 不读取当前时间。
12. 正式指标只使用 CLOSED Kline。
13. 不允许 Look-Ahead。
14. IndicatorContext Kline 顺序可验证。
15. Duplicate Kline input 可检测。
16. Required history Gap 不被静默忽略。
17. 每个 Calculator 可以声明历史需求。
18. 历史不足返回 NOT_READY。
19. 不使用 null 表示 readiness。
20. Snapshot 支持 partial readiness。
21. Runtime 可将 required Indicator not ready 转为 SKIP。
22. EMA 可配置 period。
23. SMA 可配置 period。
24. RSI 可配置 period。
25. MACD 可配置 fast/slow/signal。
26. ATR 正确使用 previous close。
27. Volume MA 可配置 period。
28. Volume Ratio 的基准窗口定义固定。
29. Taker Buy Ratio 基于 Market 原始事实。
30. Recent High/Low 可配置 lookback。
31. Price Change 可配置 lookback。
32. 所有正式数值使用 BigDecimal。
33. 除法有明确 MathContext/RoundingMode。
34. 零分母有明确策略。
35. Calculator Registry 可扩展。
36. 不使用不断增长的 giant switch。
37. 重复 Calculator type 启动 fail fast。
38. Unsupported required Indicator 不被静默忽略。
39. Snapshot 不可变。
40. 同输入计算结果确定。
41. Formula Regression Tests 通过。
42. Engine Tests 通过。
43. 新增 Test Calculator 不需修改 Runtime。
44. Strategy Runtime 不硬编码 EMA/RSI 字段。
45. Spring Modulith Architecture Test 继续通过。
46. `mvn test` / `mvn verify` 通过。

---

# 83. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Indicator model:
- ...

Calculators:
- EMA
- SMA
- RSI
- MACD
- ATR
- Volume MA
- Volume Ratio
- Taker Buy Ratio
- Recent High
- Recent Low
- Price Change

Warm-up rules:
- ...

Precision policy:
- ...

Registry / Engine:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-04C:
- Signal State
- Signal Score
- component scoring
- Signal Edge

Deferred to QSP-04D:
- StrategyVersion indicator requirement persistence/versioning

Deferred to QSP-04E:
- Indicator evidence association with decisions

TODO:
- ...

Blockers:
- ...
```

---

# 84. Final Constraint

QSP 的 Indicator 系统必须始终满足：

```text
Indicator = deterministic derived market fact
```

而不是：

```text
Indicator = hidden trading rule
```

最终结构应保持：

```text
StrategyVersion
    ↓ declares
IndicatorRequirements
    ↓
IndicatorEngine
    ↓ calculates
IndicatorSnapshot
    ↓
Signal Engine
    ↓
Strategy Runtime
```

因此未来研究发现：

```text
EMA 没用
RSI 参数要换
需要 VWAP
需要 ADX
需要自定义买盘压力
```

都应该只是：

```text
新增/替换 IndicatorDefinition + Calculator + StrategyVersion Requirement
```

而不是重写整个 Strategy Runtime。
