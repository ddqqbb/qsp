# QSP-15F M3 Deterministic Strategy Runtime Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M3 — Deterministic Strategy Runtime`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Module**: `strategy`  
> **Java Package**: `com.qsp.strategy`  
> **Primary Goal**: 建立 Live / Paper / Backtest / Shadow / Experiment 共用的、I/O-free、可重放、可审计、StrategyVersion/ConfigSnapshot/RuntimeRevision 绑定的确定性 Strategy Runtime  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md`
> - `QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md`
> **Entry Condition**: M2 已 `ACCEPTED`，可信 Closed Kline、MarketReadiness、Market Public API、KlineClosedEvent 已可用  
> **Important**: 本规格实现 Strategy Runtime、Indicator、Signal、Signal Edge、Strategy Version/Config Snapshot、StrategyEvaluation/Decision。不得提前实现 Portfolio/Capital/Position authority、TradingIntent、TradeEligibility、Order、Fill、ExecutionGateway、Exchange side effect 或 AI Provider 调用。

---

# 1. Objective

M3 的目标不是：

```text
写一个 BTC 买卖 if/else
```

而是建立整个 QSP 后续：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

必须共同使用的同一套策略计算核心。

正式核心链：

```text
Closed Kline
→ Required Market History
→ Indicator Engine
→ Signal Engine
→ Signal Edge
→ StrategyContext
→ StrategyRuntime
→ StrategyEvaluationResult
→ StrategyDecision(s)
→ Durable Evaluation / Evidence
```

必须满足：

```text
same frozen input
+ same StrategyVersion
+ same ConfigSnapshot
+ same RuntimeRevision
= same logical result
```

不能出现：

```text
BacktestStrategy
LiveStrategy
PaperStrategy
ShadowStrategy
```

各写一份核心规则。

正确：

```text
same runtime
+ different input/output adapters
```

---

# 2. Fundamental Separation

必须永久成立：

```text
Market Fact
≠ Indicator

Indicator
≠ Signal

Signal State
≠ Signal Edge

Signal Edge
≠ StrategyDecision

StrategyDecision
≠ TradingIntent

BUY_TRIGGER
≠ BUY Decision Automatically

BUY Decision
≠ Order

SELL_CANDIDATE
≠ Sell Execution

SELL Decision
≠ Fill

HOLD
≠ NO_ACTION

SKIP
≠ NO_ACTION

NEUTRAL
≠ NOT_READY

Indicator NOT_READY
≠ Indicator FAILED

Signal NOT_READY
≠ Signal NEUTRAL

First GREEN Observation
≠ BUY_TRIGGER

GREEN → GREEN
≠ New BUY_TRIGGER

Recovery Replay Edge
≠ Fresh Live Trigger

Market READY
≠ Indicator READY

Indicator READY
≠ Signal READY Automatically

Signal READY
≠ Trade Eligible

Runtime Evaluation
≠ Capital Reservation

Runtime PositionContext
≠ Portfolio/Trading Aggregate

StrategyVersion
≠ StrategyConfigSnapshot

Config Hash
≠ Runtime Revision

Same StrategyVersion
≠ Same Runtime Code Automatically

Strategy Evaluation ID
≠ Evaluation Idempotency Key

Decision Evidence
≠ Full Runtime Object Graph

ReasonCode
≠ Human Message

Runtime Determinism
≠ Database Exactly-Once

Strategy CANDIDATE
≠ CHAMPION

CHAMPION
≠ Live Trading Enabled

Validation PASS
≠ Promotion Approved

M3 ACCEPTED
≠ M4 Trading Authority Implemented
```

---

# 3. M3 Core Chain

正式：

```text
KlineClosedEvent
→ Strategy Evaluation Application
→ resolve StrategyVersion
→ load exact StrategyConfigSnapshot
→ load required CLOSED Market history
→ IndicatorEngine
→ SignalEngine
→ SignalState / SignalEdge
→ build immutable StrategyContext
→ StrategyRuntime.evaluate()
→ validate result
→ persist StrategyEvaluation + StrategyDecision(s)
→ publish StrategyDecisionCreatedEvent
```

对于：

```text
LIVE
```

只有：

```text
MarketReadiness = READY
+
fresh eligible KlineClosedEvent
```

才进入正式 Live evaluation。

对于：

```text
RECOVERY replay / state reconstruction
```

可以重建 Signal State，但不能产生 fresh Live BUY trigger。

---

# 4. M3 Scope

M3 实现：

```text
ExecutionMode
TimeContext
StrategyContext
PositionContext
PortfolioContext
OptionalAISnapshot contract only
StrategyRuntime
DefaultStrategyRuntime

IndicatorType
IndicatorKey
IndicatorDefinition
IndicatorRequirement
IndicatorStatus
IndicatorResult
IndicatorSnapshot
IndicatorContext
IndicatorCalculator
IndicatorRegistry
IndicatorEngine
initial indicator calculators

SignalState
SignalScore
ComponentKey
ComponentScore
SignalDefinition
SignalRule
SignalCalculationStatus
SignalSnapshot
SignalStateScope
SignalEdge
SignalEngine
signal state persistence
recovery state reconstruction semantics

Strategy
StrategyStatus
StrategyVersion
StrategyVersionStatus
StrategyConfigSnapshot
IndicatorRequirements binding
SignalDefinition binding
ExitDefinition
canonical config/definition hashing
version validation
DRAFT edit / CANDIDATE freeze
version persistence
lifecycle state model

StrategyEvaluationKey
StrategyEvaluation
StrategyEvaluationStatus
StrategyEvaluationResult
StrategyDecision
DecisionType
ReasonCode
DecisionEvidence
ResultValidator
evaluation/decision persistence
evaluation idempotency
decision transactional events
strategy read/query API

KlineClosedEvent consumer/orchestrator
determinism tests
no-look-ahead tests
architecture tests
```

---

# 5. M3 Explicit Non-Goals

M3 不实现：

```text
Portfolio aggregate authority
Capital ledger
Capital reservation
Position lifecycle authority
Position cost basis
Actual PnL
Fee settlement
TradingIntent
TradeEligibility
ExecutionRequest
Order
Fill
PaperExecutionGateway
Binance trading gateway
Account reconciliation
Profit Exit final financial authority
Shadow runner
Backtest runner
Experiment runner
Promotion Gate
Human production approval
LiveTradingControl
AI provider call
AI mutation
```

M3 中出现的：

```text
PositionContext
PortfolioContext
```

只能是：

```text
read-only Runtime input contracts / fixtures
```

不得成为 M4 financial authority。

---

# 6. Important Boundary With M4

M3 可以判断：

```text
Signal Edge suggests BUY candidate
Position appears eligible for strategy exit
```

但最终：

```text
available capital?
position limit?
capital reservation?
exchange minimum?
actual PnL?
position state transition?
```

属于 M4。

因此：

```text
StrategyDecision
→ later TradingIntent
→ later TradeEligibility
```

不是：

```text
StrategyDecision
→ directly create Order
```

---

# 7. Profit / Exit Boundary

`QSP-04D` 的 `ExitDefinition` 需要随 StrategyVersion 冻结，例如：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

M3 负责：

```text
definition model
validation
runtime extension point
reason/evidence contract
```

但最终精确：

```text
acquisition cost
actual fee
net profit
released cost basis
trailing economic authority
```

由 M4 / `QSP-05F` 实现。

M3 不应凭空建立第二套 PnL。

---

# 8. M3 Work Units

正式拆成：

```text
M3-W01 Runtime Contracts & Immutable Context
M3-W02 Indicator Framework
M3-W03 Initial Indicator Calculators
M3-W04 Signal Engine & Signal Edge
M3-W05 StrategyVersion & ConfigSnapshot
M3-W06 Pure Strategy Runtime
M3-W07 Strategy Evaluation / Decision Persistence
M3-W08 Closed-Kline Evaluation Orchestration
M3-W09 Determinism / Replay-Equivalence Verification
M3-EXIT-B01 Milestone Exit Review
```

---

# 9. Recommended Batch Plan

建议：

```text
M3-W01-B01 ExecutionMode / Time / Context
M3-W01-B02 Runtime Result Contracts

M3-W02-B01 Indicator Model / Registry
M3-W02-B02 Indicator Engine / Readiness / History Requirement

M3-W03-B01 Trend & Momentum Calculators
M3-W03-B02 Volume / Flow / Volatility / Structure Calculators

M3-W04-B01 Signal Model / Definition / Engine
M3-W04-B02 Signal State Persistence / Edge / Recovery Semantics

M3-W05-B01 Strategy / StrategyVersion / ConfigSnapshot Model
M3-W05-B02 Validation / Canonical Hash / Persistence / Freeze

M3-W06-B01 DefaultStrategyRuntime Core
M3-W06-B02 Multi-Position / Exit Extension / Result Invariants

M3-W07-B01 Evaluation / Decision Schema & Persistence
M3-W07-B02 Idempotent Evaluation / Evidence / Transactional Events

M3-W08-B01 KlineClosedEvent Evaluation Orchestrator
M3-W08-B02 Recovery Reconstruction / Live Edge Safety

M3-W09-B01 Determinism Harness
M3-W09-B02 Architecture / No-I/O / Frozen Input Regression

M3-EXIT-B01
```

---

# 10. Risk Classification

建议：

```text
W01 = R2
W02 = R2
W03 = R2
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R3
EXIT = R2
```

尤其：

```text
Signal State
Evaluation Idempotency
Runtime Determinism
Decision Persistence
Recovery Edge Safety
```

不可放进一个巨大 Batch。

---

# 11. Dependency Order

正式：

```text
W01
→ W02
→ W03
→ W04
→ W05
→ W06
→ W07
→ W08
→ W09
→ EXIT
```

可有限并行：

```text
W03 indicator calculators
||
W05 StrategyVersion persistence
```

前提 W02 contracts稳定。

---

# 12. Package Shape

建议：

```text
com.qsp.strategy/
├── api/
├── application/
├── domain/
│   ├── context/
│   ├── indicator/
│   ├── signal/
│   ├── runtime/
│   ├── version/
│   └── decision/
└── internal/
    ├── persistence/
    └── web/
```

不要拆独立微服务或 Maven module。

---

# 13. M3-W01-B01 — Runtime Contracts & Immutable Context

## Goal

建立所有模式共享的纯 Runtime 输入模型。

---

# 14. ExecutionMode

固定：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

不得建立：

```text
LIVE_RUNTIME
BACKTEST_RUNTIME
```

两套 Runtime。

---

# 15. Mode Independence

原则：

```text
same rules
same runtime
different context/run scope
```

禁止：

```java
if (mode == BACKTEST) return BUY;
if (mode == LIVE) return HOLD;
```

除非策略定义中有明确 mode capability，并且版本化、可审计。

---

# 16. TimeContext

至少：

```text
marketTime
evaluationTime
```

两者均：

```text
Instant
```

---

# 17. Market Time

表示：

```text
当前评估对应的市场推进时间
```

通常绑定：

```text
current CLOSED Kline
```

---

# 18. Evaluation Time

表示：

```text
QSP执行此次评估的处理时间
```

Live中来自：

```text
QspClock
```

Backtest未来来自 ReplayClock/显式输入。

---

# 19. Runtime No Clock Read

Runtime不得：

```text
Instant.now()
System.currentTimeMillis()
QspClock.now()
```

Runtime连 `QspClock` 都不应注入。

因为 Runtime 所需时间已经在：

```text
TimeContext
```

中冻结。

---

# 20. StrategyContext

正式：

```text
StrategyContext
├── MarketSnapshot
├── IndicatorSnapshot
├── SignalSnapshot
├── PositionContexts
├── PortfolioContext
├── StrategyConfigSnapshot
├── OptionalAISnapshot
├── TimeContext
└── ExecutionMode
```

---

# 21. Context Immutability

所有：

```text
records / immutable classes
immutable collections
defensive copies
```

Runtime不得修改。

---

# 22. MarketSnapshot

来自 `market.api`。

至少：

```text
symbol
interval
asOfKlineOpenTime
latestClosedKline
marketReadiness
```

不得：

```text
strategy -> market.internal repository
```

---

# 23. IndicatorSnapshot

至少：

```text
strategyVersionId
symbol
interval
asOfKlineOpenTime
status/readiness
values
```

---

# 24. SignalSnapshot

至少：

```text
strategyVersionId
symbol
interval
asOfKlineOpenTime
status
signalState
previousSignalState
signalScore
componentScores
signalEdge
evidence
definitionHash
```

---

# 25. PositionContext

M3只定义只读输入合同。

建议最小：

```text
positionId
strategyVersionId
symbol
remainingQuantity
acquisitionCost
averageEntryPrice
entryFeeQuoteValue
openedAt
highestPrice
highestProfitRate
state
exitMode
```

但这些字段暂时：

```text
not financial authority
```

M4将用真实 Position/Portfolio适配生成。

---

# 26. PortfolioContext

只读：

```text
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
capitalUtilization
activePositionCount
```

M3测试可以用 fixture。

M3不得创建：

```text
PortfolioRepository
CapitalLedger
```

---

# 27. OptionalAISnapshot

只建立：

```text
immutable optional context contract
```

Runtime不得调用：

```text
LLM
AI provider
Spring AI
```

如果未来AI参与：

```text
AI outside runtime
→ frozen AISnapshot
→ runtime input
```

---

# 28. Snapshot Consistency

Context Builder必须验证：

```text
same symbol
same interval
same strategyVersion where applicable
compatible asOf
```

---

# 29. No Look-Ahead

禁止：

```text
IndicatorSnapshot.asOf > MarketSnapshot.asOf
SignalSnapshot.asOf > MarketSnapshot.asOf
Position fact time > evaluation marketTime if replay semantics disallow
```

---

# 30. Invalid Context

必须产生：

```text
INVALID_CONTEXT
```

或 typed failure。

不能继续评估。

---

# 31. Context Validation Tests

至少：

```text
BTC market + ETH indicator rejected
15m market + 1h signal rejected
future indicator rejected
future signal rejected
wrong strategyVersion rejected
mutable input collection cannot affect context
```

---

# 32. M3-W01-B02 — Runtime Result Contracts

## Goal

先固定 Runtime输出语义，再实现具体逻辑。

---

# 33. DecisionType

固定：

```text
BUY
SELL
HOLD
SKIP
NO_ACTION
```

---

# 34. BUY

含义：

```text
open-position strategy candidate
```

不含义：

```text
capital reserved
position created
order sent
```

---

# 35. SELL

必须指定：

```text
targetPositionId
```

含义：

```text
strategy exit candidate for one exact QSP position
```

不是：

```text
sell all BTC balance
```

---

# 36. HOLD

必须针对明确 Position。

表示：

```text
position evaluated
→ keep holding
```

---

# 37. SKIP

表示：

```text
required prerequisites unavailable
or evaluation prohibited
```

例如：

```text
MARKET_DATA_NOT_READY
INDICATOR_NOT_READY
STRATEGY_DISABLED
INVALID_CONTEXT
```

---

# 38. NO_ACTION

表示：

```text
evaluation completed normally
but no actionable strategy decision exists
```

典型：

```text
no Signal Edge
```

---

# 39. HOLD vs NO_ACTION

必须：

```text
HOLD = explicit position-specific decision
NO_ACTION = global/no specific action
```

---

# 40. SKIP vs NO_ACTION

必须：

```text
SKIP = evaluation could not/should not proceed normally
NO_ACTION = evaluation succeeded
```

---

# 41. Runtime IDs

纯 Runtime output：

不得生成：

```text
random UUID
random run token
wall-clock timestamp
```

Application层后续添加：

```text
evaluationId
decisionId
createdAt
```

---

# 42. Runtime Deterministic Result

逻辑比较至少：

```text
decisionType
targetPositionId
reasonCodes
evidence
```

相同输入必须一致。

---

# 43. Result Invariants

V1：

```text
max one BUY candidate per evaluation
SELL requires target
HOLD requires target
BUY has no target
same Position cannot HOLD and SELL
global SKIP cannot coexist with BUY/SELL/HOLD
NO_ACTION cannot coexist with actionable decisions
```

---

# 44. M3-W02-B01 — Indicator Model & Registry

## Goal

建立可插拔指标契约，而不是 giant switch。

---

# 45. Fundamental Rule

```text
Indicator Calculator
→ numeric/typed derived fact
```

绝不能：

```text
Indicator Calculator
→ BUY / SELL
```

---

# 46. Indicator Model

至少：

```text
IndicatorType
IndicatorKey
IndicatorDefinition
IndicatorRequirement
IndicatorStatus
IndicatorResult
IndicatorSnapshot
```

---

# 47. IndicatorType

类型：

```text
EMA
SMA
RSI
MACD
VOLUME_MA
VOLUME_RATIO
TAKER_BUY_RATIO
ATR
RECENT_HIGH
RECENT_LOW
PRICE_CHANGE
```

不要：

```text
EMA_9
EMA_21
RSI_14
```

写进 enum。

Period属于：

```text
IndicatorDefinition.parameters
```

---

# 48. IndicatorKey

必须能区分：

```text
trend.fast
trend.slow
momentum.rsi
volume.ratio
```

即同一 type多实例。

---

# 49. IndicatorDefinition

至少：

```text
type
alias/key
parameters
schemaVersion
```

---

# 50. IndicatorRequirement

StrategyVersion声明：

```text
which indicators are required
```

可含：

```text
required/optional
historyRequirement
```

---

# 51. IndicatorStatus

固定：

```text
READY
NOT_READY
FAILED
```

---

# 52. NOT_READY

表示：

```text
input history insufficient
or required prerequisite unavailable
```

不是：

```text
value = 0
```

---

# 53. FAILED

表示：

```text
calculation attempted but failed unexpectedly/invalidly
```

不得把异常伪装成 NOT_READY。

---

# 54. IndicatorCalculator

概念：

```java
public interface IndicatorCalculator {
    IndicatorType type();
    HistoryRequirement historyRequirement(IndicatorDefinition definition);
    IndicatorResult calculate(
        IndicatorContext context,
        IndicatorDefinition definition
    );
}
```

---

# 55. Indicator Context

只包含：

```text
ordered CLOSED Market Klines
```

不得：

```text
OPEN Kline
```

进入正式指标计算。

---

# 56. Calculator Must Not

禁止：

```text
DB
Redis
Binance
HTTP
AI
Instant.now()
Spring mutable config
Order
Position mutation
```

---

# 57. Registry

必须：

```text
one calculator per IndicatorType
```

重复启动：

```text
fail fast
```

Unsupported required type：

```text
validation failure
```

不能忽略。

---

# 58. Extensibility Test

test中注册：

```text
TestIndicatorCalculator
```

Engine可消费，而无需修改：

```text
DefaultStrategyRuntime
```

---

# 59. M3-W02-B02 — Indicator Engine

## Goal

按 StrategyVersion requirements只计算需要的指标。

---

# 60. Engine Flow

```text
StrategyVersion IndicatorRequirements
→ resolve definitions
→ deduplicate
→ compute required history
→ validate closed-history continuity
→ run calculators
→ aggregate readiness
→ IndicatorSnapshot
```

---

# 61. History Requirement

每个 Calculator必须声明。

示例：

```text
SMA(N) → N
ATR(N) → at least N + prior close needs
MACD → slow + signal initialization requirements
```

不能由 ContextBuilder写死每种算法。

---

# 62. Required History

Context Builder：

```text
asks Market Public API for sufficient CLOSED history
```

Engine本身：

```text
no DB
```

---

# 63. History Ordering

必须：

```text
openTime ASC
```

---

# 64. Duplicate Kline

不得静默接受。

---

# 65. Gap

Required window存在 Gap：

```text
NOT_READY
```

或 typed failed condition，根据04B semantics。

不得“跳过缺失bar继续算”。

---

# 66. No Look-Ahead

当前 evaluation at：

```text
T
```

Indicator Context不得包含：

```text
Kline > T
```

---

# 67. Precision Policy

统一：

```text
BigDecimal
MathContext
RoundingMode
```

---

# 68. No Global Arbitrary Scale

不要：

```text
setScale(8)
```

作为全部指标真理。

---

# 69. Zero Denominator

每个指标定义明确。

不能让普通行情：

```text
ArithmeticException
```

成为正常路径。

---

# 70. Indicator Snapshot

不可变。

必须可记录：

```text
definition hash / calculator version if formal
asOf
status
values
```

---

# 71. M3-W03-B01 — Trend & Momentum Calculators

## Goal

实现首批核心公式并固定 regression semantics。

---

# 72. EMA

参数：

```text
period
priceField
```

默认：

```text
CLOSE
```

Seed算法必须固定。

推荐按04B：

```text
SMA seed
```

若04B代码示例更具体，服从04B。

---

# 73. SMA

```text
sum(last N selected values) / N
```

必须：

```text
exactly sufficient history
```

才 READY。

---

# 74. RSI

参数：

```text
period
priceField
```

固定初始化公式。

明确：

```text
no gains
no losses
all flat
```

边界。

---

# 75. MACD

参数：

```text
fastPeriod
slowPeriod
signalPeriod
priceField
```

输出至少：

```text
macd
signal
histogram
```

---

# 76. Price Change

参数：

```text
lookback
```

定义当前close与N bars基准。

零分母明确。

---

# 77. Trend/Momentum Tests

使用手工或可信 reference vector。

不要只断言：

```text
not null
```

至少数值 regression。

---

# 78. M3-W03-B02 — Volume / Flow / Volatility / Structure

实现：

```text
Volume MA
Volume Ratio
Taker Buy Ratio
ATR
Recent High
Recent Low
```

---

# 79. Volume MA

参数：

```text
period
volumeField
```

支持至少：

```text
BASE_VOLUME
QUOTE_VOLUME
```

---

# 80. Volume Ratio

正式推荐：

```text
current closed bar volume
/
average of preceding N closed bars
```

即 baseline不包含current。

必须写test固定。

---

# 81. Taker Buy Ratio

V1 canonical：

```text
takerBuyBaseVolume / baseVolume
```

baseVolume=0时明确结果/status。

---

# 82. ATR

必须使用：

```text
high
low
previous close
```

不得：

```text
high-low
```

冒充ATR。

---

# 83. Recent High / Low

V1：

```text
last N CLOSED bars
include current CLOSED bar
```

---

# 84. All Indicator Tests

至少：

```text
minimum history
one less than minimum
precision
zero denominator
negative/invalid impossible inputs
deterministic repeat
no mutation
```

---

# 85. M3-W04-B01 — Signal Model / Definition / Engine

## Goal

把指标组合成 Signal，而不是交易动作。

## Risk

```text
R3 CRITICAL
```

---

# 86. SignalState

固定：

```text
GREEN
RED
NEUTRAL
```

不能：

```text
BUY
SELL
HOLD
```

---

# 87. SignalScore

范围：

```text
[-1, 1]
```

类型：

```text
BigDecimal
```

---

# 88. ComponentKey

受控 normalized string，例如：

```text
trend
momentum
volume
buyPressure
priceStructure
```

不要每个component固定成Java字段。

---

# 89. ComponentScore

至少：

```text
key
score
weight
weightedScore
status
evidence
```

---

# 90. SignalDefinition

至少：

```text
components
aggregation
greenThreshold
redThreshold
rule/schema version
```

---

# 91. Weight Validation

如果 normalized weighted sum：

```text
Σ weight = 1
```

应在 StrategyVersion validation时检查。

Runtime不得悄悄归一化非法配置。

---

# 92. Threshold

```text
score >= greenThreshold → GREEN
score <= redThreshold → RED
else → NEUTRAL
```

---

# 93. Threshold Validation

至少：

```text
-1 <= redThreshold
redThreshold < greenThreshold
greenThreshold <= 1
```

---

# 94. Signal Rules

可读：

```text
IndicatorSnapshot
MarketSnapshot
```

不得读：

```text
available capital
Order
Fill
Exchange account
```

---

# 95. Signal Engine Must Not

禁止：

```text
PostgreSQL
Redis
Binance
AI provider
Order
Position mutation
Instant.now()
```

---

# 96. Signal Readiness

Required indicator任一：

```text
NOT_READY
```

则：

```text
SignalCalculationStatus = NOT_READY
```

不能：

```text
missing indicator → score 0 → NEUTRAL
```

---

# 97. SignalCalculationStatus

固定：

```text
READY
NOT_READY
FAILED
```

---

# 98. NEUTRAL vs NOT_READY

```text
NEUTRAL
= all required inputs ready; valid calculation gave no GREEN/RED

NOT_READY
= formal calculation could not be completed
```

---

# 99. FAILED

unexpected rule/calculation failure。

不得伪造 NEUTRAL。

---

# 100. SignalSnapshot

至少：

```text
strategyVersionId
symbol
interval
asOfKlineOpenTime
status
signalState
previousSignalState
signalScore
componentScores
signalEdge
evidence
definitionHash
calculatedAt
```

`calculatedAt`由 Application输入 QspClock产生，不由纯 engine读clock。

---

# 101. M3-W04-B02 — Signal State / Edge / Recovery

## Goal

正确管理 previous signal并防重复 BUY trigger。

---

# 102. Signal State Scope

稳定key：

```text
strategyVersionId
+ symbol
+ interval
+ executionMode
+ runScope
```

---

# 103. Run Scope

必须隔离：

```text
LIVE
PAPER
BACKTEST run A
BACKTEST run B
SHADOW run
EXPERIMENT candidate run
```

---

# 104. No Global Singleton State

禁止：

```text
Map<symbol, previousSignal>
```

跨版本/模式共用。

---

# 105. Signal Edge

固定：

```text
BUY_TRIGGER
SELL_CANDIDATE
NONE
```

---

# 106. Edge Rules

正式：

```text
RED     → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER

GREEN   → RED   = SELL_CANDIDATE

GREEN   → GREEN = NONE
RED     → RED   = NONE
NEUTRAL → NEUTRAL = NONE

GREEN   → NEUTRAL = NONE
RED     → NEUTRAL = NONE
NEUTRAL → RED = NONE
```

除非某个StrategyVersion未来明确版本化扩展。

---

# 107. First Observation

第一次：

```text
previous = absent
current = GREEN/RED/NEUTRAL
```

统一：

```text
edge = NONE
```

---

# 108. Startup Safety

启动时：

```text
current GREEN
```

不能：

```text
BUY_TRIGGER
```

---

# 109. Recovery Reconstruction

历史 Recovery可按顺序：

```text
rebuild previous signal state
```

但所有 reconstruction edge：

```text
not fresh Live trigger
```

---

# 110. Live State Durability

LIVE/PAPER等长生命周期 scope 的 previous signal状态必须：

```text
durable
monotonic
idempotent
```

不能仅靠 JVM memory，否则 restart会重新把GREEN当first或产生错误edge。

---

# 111. Signal State Persistence

建议 tables：

```text
signal_snapshot
signal_state
```

具体04C如已有DDL则服从。

---

# 112. Signal Snapshot

正式评估的 signal evidence应可持久化/追踪。

---

# 113. State Natural Key

至少：

```text
strategy_version_id
symbol
interval
execution_mode
run_scope
```

---

# 114. Monotonic Kline

同scope：

新接受状态必须：

```text
asOfKlineOpenTime increasing
```

Duplicate same Kline：

```text
idempotent
```

Older Kline：

```text
must not move state backward
```

---

# 115. Concurrent Same Kline

只有一个 logical update。

---

# 116. Recovery vs Live

恢复结束建立 state baseline后：

下一根 fresh Live CLOSED才允许产生 edge。

---

# 117. Tests — Edge

必须覆盖所有 transition matrix。

---

# 118. Tests — Scope

至少：

```text
same symbol different version isolated
LIVE vs PAPER isolated
backtest run A vs B isolated
restart reload state
duplicate same Kline
out-of-order older Kline
recovery reconstruction
```

---

# 119. M3-W05-B01 — Strategy / StrategyVersion / ConfigSnapshot Model

## Goal

冻结“运行的到底是哪套策略”。

## Risk

```text
R3 CRITICAL
```

---

# 120. Strategy

长期身份：

```text
strategyId
name
description
status
currentChampionVersionId
createdAt
updatedAt
```

---

# 121. StrategyStatus

至少：

```text
ACTIVE
DISABLED
ARCHIVED
```

---

# 122. StrategyVersion

至少：

```text
strategyVersionId
strategyId
version
status
indicatorRequirements
signalDefinition
exitDefinition
configSnapshotId
definitionHash
codeRevision semantics
createdBy
createdAt
```

---

# 123. Version Number

同 Strategy：

```text
UNIQUE(strategy_id, version)
```

---

# 124. UUID vs Version

跨模块使用：

```text
strategyVersionId
```

不是只用：

```text
v3
```

---

# 125. StrategyVersionStatus

正式：

```text
DRAFT
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

---

# 126. DRAFT

允许编辑。

不允许：

```text
production Live formal evaluation
```

---

# 127. CANDIDATE

进入时：

```text
definition frozen
```

后续修改：

```text
clone → new DRAFT
```

---

# 128. SHADOW / CHAMPION

M3必须：

```text
support status model
persist/reference statuses
enforce immutability
```

但实际：

```text
CANDIDATE → SHADOW
SHADOW → CHAMPION
```

的生产治理入口，必须由后续：

```text
Shadow / Promotion Gate
```

调用。

M3不得暴露：

```http
POST /api/v1/strategy/{id}/make-champion
```

作为无Gate捷径。

---

# 129. Important Governance Staging

`QSP-04D` 定义完整 lifecycle语义：

```text
DRAFT → CANDIDATE
CANDIDATE → SHADOW
CANDIDATE → RETIRED
SHADOW → CHAMPION
SHADOW → RETIRED
CHAMPION → RETIRED
```

M3负责：

```text
state model
transition invariant primitives
one-Champion persistence invariant
```

但后续 Promotion Gate负责：

```text
who/when may execute production promotion
```

即：

```text
mechanism in Strategy
≠ authority to promote
```

---

# 130. One Champion

数据库/transaction层必须能保证：

```text
one current CHAMPION per Strategy
```

但 M3测试可通过 internal fixture/lifecycle service验证，不建立无治理HTTP endpoint。

---

# 131. CHAMPION ≠ Live Enabled

硬性：

```text
CHAMPION
≠ LIVE_TRADING_ENABLED
```

---

# 132. StrategyConfigSnapshot

不可变。

至少：

```text
configSnapshotId
strategyVersionId
schemaVersion
config
configHash
createdAt
```

---

# 133. No Secret

Config snapshot不得含：

```text
API key
credential
secret material
```

---

# 134. Config Hash

```text
SHA-256
```

基于：

```text
canonical config serialization
```

---

# 135. Definition Hash

覆盖：

```text
indicator requirements
signal definition
exit definition
strategy config
```

---

# 136. Canonicalization

JSON property order变化：

```text
same semantic config
→ same hash
```

---

# 137. RuntimeRevision

必须与：

```text
StrategyVersion
```

区分。

同一版本在不同代码revision运行：

必须记录实际：

```text
runtimeCodeRevision
```

---

# 138. Build/Runtime Revision Source

应来自：

```text
M0/M1 BuildIdentity / source revision
```

不能：

```text
hardcoded "v1"
```

---

# 139. ExitDefinition

至少能表达：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

及参数。

但M3不实现最终金融PnL authority。

---

# 140. Strategy Config Not Platform Config

必须：

```text
StrategyConfigSnapshot
≠ System Configuration
≠ RiskPolicy
≠ LiveTradingControl
```

---

# 141. M3-W05-B02 — Validation / Hash / Persistence / Freeze

## Goal

让可执行版本在运行前已经结构合法且不可变。

---

# 142. Validation Pipeline

DRAFT → CANDIDATE前：

```text
structural validation
indicator validation
signal validation
exit validation
cross-reference validation
calculator availability
canonical hash generation
freeze
```

---

# 143. Indicator Validation

至少：

```text
type supported
parameters valid
aliases unique
calculator registered
```

---

# 144. Signal Validation

至少：

```text
indicator alias refs exist
weights valid
thresholds valid
rules supported
```

---

# 145. Exit Validation

至少：

```text
mode supported
required params present
rates valid
```

精确 financial semantics M4再次验证。

---

# 146. Cross Definition

例如 Signal引用：

```text
trend.fast
```

但 requirements无此alias：

```text
reject
```

---

# 147. StrategyVersionFactory

推荐职责：

```text
create draft
clone draft from version
freeze candidate
```

---

# 148. Persistence Tables

按04D：

```text
strategy
strategy_version
strategy_config_snapshot
```

可有 definition子结构 JSONB / typed tables，须服从04D正式设计。

---

# 149. Typed Definition

不得：

```text
one giant Map<String,Object>
```

作为全部 StrategyDefinition。

JSONB持久化可以，但Java层必须 typed。

---

# 150. Candidate Freeze

冻结后：

```text
indicatorRequirements
signalDefinition
exitDefinition
configSnapshot
definitionHash
```

不可变。

---

# 151. DRAFT Edit

必须是 typed mutation。

M3不需要Operator HTTP UI，但Application service可用。

---

# 152. Frozen Edit Attempt

必须失败。

---

# 153. Clone

修改：

```text
CANDIDATE/SHADOW/CHAMPION
```

只能：

```text
clone to new DRAFT
```

---

# 154. M3-W06-B01 — Pure StrategyRuntime

## Goal

实现一个真正 I/O-free 的核心 Runtime。

## Risk

```text
R3 CRITICAL
```

---

# 155. Interface

可为：

```java
public interface StrategyRuntime {
    StrategyEvaluationResult evaluate(
        StrategyContext context,
        StrategyVersion strategyVersion
    );
}
```

如果04A已有实际签名，以04A为准。

---

# 156. Runtime Must Not

禁止：

```text
Binance
PostgreSQL
Redis
REST
WebSocket
AI provider
repository
Spring Environment
mutable config
QspClock.now()
Instant.now()
random
order creation
capital reservation
position mutation
```

---

# 157. Context Builder Outside Runtime

正确：

```text
I/O
→ Application Context Builder
→ immutable context
→ pure runtime
```

---

# 158. Market Readiness

如果：

```text
MarketReadiness != READY
```

正式 Live evaluation：

```text
SKIP
MARKET_DATA_NOT_READY
```

Backtest/other modes的 readiness input由其 adapter明确提供，不可硬编码Live state。

---

# 159. Indicator Readiness

required Indicator：

```text
NOT_READY
```

Runtime：

```text
SKIP
INDICATOR_NOT_READY
```

FAILED：

应产生 typed failure/FAILED evaluation，而不是普通 SKIP，除非04A/04E明确策略。

---

# 160. Signal Readiness

Signal NOT_READY：

```text
SKIP
```

Signal FAILED：

```text
evaluation FAILED
```

---

# 161. BUY Candidate

典型：

```text
signalEdge = BUY_TRIGGER
→ runtime may produce BUY
```

但 Runtime可以基于 Strategy-level context进一步决定：

```text
NO_ACTION/SKIP
```

不得直接Order。

---

# 162. GREEN → GREEN

```text
edge = NONE
```

不得重复BUY。

---

# 163. SELL Candidate

```text
signalEdge = SELL_CANDIDATE
```

Runtime对：

```text
each PositionContext
```

独立评估。

---

# 164. No Sell-All

禁止：

```text
RED → SELL all asset balance
```

---

# 165. Multi-Position

一次 Evaluation可输出：

```text
Position A → SELL
Position B → HOLD
Position C → HOLD
```

同时可能有：

```text
one BUY candidate
```

如果04A允许组合。

ResultValidator最终限制冲突。

---

# 166. Position Version Origin

已有Position未来必须携带：

```text
originating StrategyVersion
```

Runtime不得默认：

```text
all current positions belong to current Champion
```

---

# 167. M3 Test Fixtures

因为M4尚未实现真实Position：

建立纯 test fixture：

```text
PositionContextFixture
PortfolioContextFixture
```

不得建立假的 production Repository。

---

# 168. Capital Precheck

Runtime可以参考：

```text
availableCapital
activePositionCount
```

减少无意义BUY。

但：

```text
final authority = M4 TradeEligibility
```

因此 Runtime ReasonCode不能冒充：

```text
EXCHANGE_FILTER_REJECTED
```

---

# 169. No Capital Reservation

Runtime无副作用。

---

# 170. M3-W06-B02 — Multi-Position / Exit Extension / Result Validation

## Goal

确保复杂position结果仍确定、无冲突。

---

# 171. Position-Specific Decision

SELL/HOLD必须 target。

---

# 172. One Position One Outcome

同次evaluation：

```text
Position A SELL + HOLD
```

无效。

---

# 173. BUY Count

V1：

```text
max one BUY candidate
```

---

# 174. Global SKIP

若evaluation-level precondition失败：

只允许：

```text
SKIP
```

不得同时：

```text
BUY/SELL
```

---

# 175. NO_ACTION

不能和：

```text
BUY/SELL/HOLD
```

矛盾共存。

---

# 176. Exit Extension

M3实现：

```text
ExitPolicy contract
```

可根据只读PositionContext + Signal + frozen ExitDefinition输出候选。

但：

```text
profit financial authority
```

仍由M4。

如果当前04A/04D要求基本 profit-style判断，测试必须明确其输入是：

```text
precomputed immutable PositionContext fields
```

不是Runtime自己重新算实际费用/PnL。

---

# 177. Decision Reason

每个Decision：

```text
primaryReasonCode
reasonCodes[]
evidence
```

---

# 178. Core Reason Codes

至少：

```text
BUY_SIGNAL_EDGE
SELL_SIGNAL_EDGE
NO_SIGNAL_EDGE
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
STRATEGY_DISABLED
INVALID_CONTEXT
PROFIT_NOT_ELIGIBLE
PROFIT_TARGET_REACHED
TRAILING_STOP_TRIGGERED
DEEP_HOLD_ACTIVE
POSITION_NOT_FOUND
POSITION_NOT_SELLABLE
```

注意：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
LIVE_TRADING_DISABLED
EXCHANGE_FILTER_REJECTED
```

主要属于M4/Trading。

---

# 179. Reason Namespace

保持：

```text
SIGNAL_*
MARKET_*
INDICATOR_*
STRATEGY_*
POSITION_*
PROFIT_*
TRAILING_*
CONTEXT_*
```

---

# 180. Human Message

可有：

```text
reasonMessage
```

但机器判断不得解析。

---

# 181. DecisionEvidence

typed / structured。

可含：

```text
signal
indicators
components
position
profit snapshot
exit policy
thresholds
market
```

只存 relevant facts。

---

# 182. Evidence Must Not

禁止：

```text
5000 candles
full StrategyContext graph
full Binance payload
Secret
```

---

# 183. Evidence Decimal

JSON：

```text
decimal string
```

---

# 184. Evidence Immutable

Decision后：

```text
historical evidence never mutates
```

---

# 185. M3-W07-B01 — StrategyEvaluation / Decision Persistence

## Goal

把Runtime结果变成可审计Strategy事实。

## Risk

```text
R3 CRITICAL
```

---

# 186. StrategyEvaluationKey

稳定逻辑key：

```text
strategyVersionId
+ symbol
+ interval
+ asOfKlineOpenTime
+ executionMode
+ runScope
```

---

# 187. Evaluation UUID

```text
evaluationId
```

用于审计。

但duplicate prevention：

```text
EvaluationKey
```

---

# 188. Run Scope

必须支持：

```text
LIVE stable scope
PAPER stable scope
BACKTEST runId
SHADOW runId
EXPERIMENT runId
```

---

# 189. EvaluationStatus

至少：

```text
STARTED
COMPLETED
SKIPPED
FAILED
```

---

# 190. StrategyDecision Persistence

至少：

```text
decisionId
evaluationId
decisionType
targetPositionId nullable
primaryReasonCode
reasonCodes
evidence
strategyVersionId
configSnapshotId
signalSnapshotId/reference
asOfKlineOpenTime
executionMode
createdAt
```

---

# 191. RuntimeRevision

Evaluation必须：

```text
runtimeCodeRevision
```

---

# 192. Config Provenance

Evaluation/Decision至少可追踪：

```text
strategyVersionId
configSnapshotId
configHash
definitionHash
runtimeRevision
source Kline
```

ConfigHash可通过关联查询，但审计view必须提供。

---

# 193. Tables

至少：

```text
strategy_evaluation
strategy_decision
```

Signal相关表由W04。

---

# 194. Unique Constraint

必须对 EvaluationKey等价字段建唯一约束。

特别处理 nullable runId。

推荐：

```text
normalized run_scope
```

不要依赖 PostgreSQL NULL uniqueness产生重复Live evaluation。

---

# 195. Decision Constraints

至少Application/Domain保证：

```text
SELL target required
HOLD target required
BUY target absent
```

可加合理DB CHECK。

---

# 196. Duplicate Decision

同evaluation：

```text
same type + same target
```

不得重复。

---

# 197. Conflicting Decision

同target：

```text
SELL + HOLD
```

不得持久化。

---

# 198. M3-W07-B02 — Idempotent Evaluation / Events

## Goal

重复 KlineClosedEvent 不产生重复逻辑Evaluation/Decision。

---

# 199. Idempotency

必须基于：

```text
EvaluationKey
```

不是：

```text
event UUID
```

---

# 200. Concurrent Duplicate Event

两个线程相同 EvaluationKey：

```text
one logical evaluation
one logical decision set
```

---

# 201. Evaluation Transaction

推荐：

```text
claim/create Evaluation
→ persist SignalSnapshot reference/state transition
→ persist Decision(s)
→ mark completed/skipped
→ commit
```

具体signal state transaction边界按04C/04E正式要求。

---

# 202. Decision Events

至少：

```text
StrategyEvaluatedEvent
StrategyDecisionCreatedEvent
```

如04E正式定义。

---

# 203. Transactional Publication

必须：

```text
commit successful
→ event deliverable
```

rollback：

```text
no committed downstream decision event
```

---

# 204. At-Least-Once

M4 consumer未来仍按：

```text
at-least-once
```

设计。

---

# 205. No Trading Mutation

M3 event publication只发事实。

不能：

```text
create Order
reserve Capital
```

---

# 206. Unexpected Runtime Failure

必须：

```text
Evaluation FAILED
```

并记录safe diagnostics。

不得：

```text
exception → SKIP
```

掩盖bug。

---

# 207. Evidence Size Bound

必须：

```text
bounded
```

超限不得无限写JSONB。

---

# 208. Evidence Schema Version

建议：

```text
schemaVersion
```

便于未来读取。

---

# 209. Persistence Tests

PostgreSQL Testcontainers：

```text
unique evaluation key
multiple decisions
multi-position
JSONB evidence round-trip
decimal strings
immutability
concurrent duplicate evaluation
transaction rollback
event publication
```

---

# 210. M3-W08-B01 — KlineClosedEvent Evaluation Orchestrator

## Goal

把M2 Closed Kline事实接到M3，但保持Runtime纯净。

## Risk

```text
R3 CRITICAL
```

---

# 211. Consumer Boundary

Application层：

```text
KlineClosedEvent
→ StrategyEvaluationOrchestrator
```

---

# 212. Consumer Must Not

不得：

```text
put I/O inside Runtime
```

---

# 213. Orchestration Flow

```text
receive KlineClosedEvent
→ verify event provenance
→ verify MarketReadiness for LIVE
→ resolve eligible StrategyVersion(s)
→ build EvaluationKey
→ idempotency check/claim
→ load required history via market.api
→ IndicatorEngine
→ SignalEngine / state
→ load position/portfolio adapters if available
→ build StrategyContext
→ Runtime.evaluate
→ validate result
→ persist evaluation/decisions
→ publish decision events
```

---

# 214. M3 Without M4

因为M4尚未实现：

生产Orchestrator需要一个明确：

```text
Empty/No-Portfolio Strategy Context Provider
```

用于没有Position authority时。

它只能表示：

```text
no existing managed positions
no authoritative capital decision
```

不能伪造：

```text
20,000 USDT available
```

---

# 215. BUY Candidate During M3

为了测试 runtime：

可以使用 fixture context。

但正式M3-only production chain在没有M4 financial provider时：

可：

```text
persist strategy evaluation/signal
```

但是否发BUY Decision必须按04A是否允许缺失PortfolioContext处理。

推荐正式 runtime需要完整 typed PortfolioContext；在M4 adapter接入前，M3 end-to-end只使用test/fixture provider。

不要让M3假装已经可以真实开仓。

---

# 216. Position Context Adapter Boundary

先定义：

```text
StrategyPortfolioContextProvider
```

或等价port。

M4 later implements。

不要让Strategy直接访问Portfolio internal repo。

---

# 217. Strategy Version Selection

M3不实现Promotion Gate。

Live正式选取：

```text
current Champion
```

如果没有Champion：

```text
SKIP / no eligible strategy
```

但在M3测试可显式指定 Candidate version进行：

```text
TEST / experiment-style evaluation
```

---

# 218. Candidate Evaluation

Backtest/Experiment未来可指定 Candidate。

不能把：

```text
CANDIDATE
```

自动当Live Champion。

---

# 219. Strategy Disabled

如果 top-level Strategy：

```text
DISABLED
```

正式Live：

```text
SKIP
STRATEGY_DISABLED
```

---

# 220. Source Kline Provenance

Evaluation必须保存：

```text
symbol
interval
asOfKlineOpenTime
```

并可追踪Market Kline。

---

# 221. Market Readiness

Live event processing：

如果Market状态在构建Context时已：

```text
not READY
```

应该：

```text
SKIP
```

不能继续BUY。

---

# 222. Race

Market可以：

```text
READY at event publish
→ NOT_READY before evaluation
```

Orchestrator必须重新读取 current authoritative readiness/context。

---

# 223. Indicator History

根据StrategyVersion requirements：

```text
calculate max needed history
→ market.api bounded query
```

---

# 224. No Hardcoded 500 Bars In Runtime

可以应用层配置一个上限，但实际需求来自IndicatorRequirements。

---

# 225. Historical Continuity

IndicatorEngine再次检查 required window。

不因为Market整体READY就跳过。

---

# 226. M3-W08-B02 — Recovery Reconstruction / Live Edge Safety

## Goal

确保restart/recovery后Signal State正确，且历史Edge不变成fresh trigger。

---

# 227. Reconstruction Input

M2提供：

```text
recovered CLOSED history
```

Strategy可按顺序重算：

```text
Indicator
→ Signal
```

建立baseline。

---

# 228. Reconstruction Mode

必须显式：

```text
STATE_RECONSTRUCTION
```

或通过：

```text
KlineProcessing provenance / evaluation policy
```

表达。

不要偷偷当LIVE。

---

# 229. Recovery Edge

即使历史序列中：

```text
RED → GREEN
```

发生：

可以记录：

```text
historical BUY_TRIGGER edge
```

但：

```text
freshLiveTrigger = false
```

不能创建新的Live BUY Decision。

---

# 230. Restart At GREEN

重建最终state：

```text
GREEN
```

系统进入LIVE后：

第一根还是GREEN：

```text
GREEN → GREEN
→ NONE
```

不会启动即买。

---

# 231. Restart Then RED

如果baseline GREEN，下一fresh CLOSED为RED：

```text
SELL_CANDIDATE
```

可以正常产生position-specific strategy candidate。

---

# 232. Reconstruction Does Not Pollute Backtest

Live reconstruction scope和：

```text
BACKTEST run A
```

分开。

---

# 233. State Recovery Source

可以从 durable signal state直接恢复，再用最近history reconcile。

不要只靠JVM memory。

---

# 234. Inconsistent State

如果 durable state asOf 与 Market authoritative history无法匹配：

```text
evaluation blocked / reconstruction required
```

不得继续Live edge。

---

# 235. Recovery Tests

至少：

```text
fresh startup no state
restart with GREEN baseline
recovery RED→GREEN suppressed
next GREEN no edge
next RED sell candidate
duplicate recovery
out-of-order reconstruction input
durable state conflict
```

---

# 236. M3-W09-B01 — Determinism Harness

## Goal

把“确定性”变成自动化验收，而不是口号。

## Risk

```text
R3 CRITICAL
```

---

# 237. Deterministic Inputs

冻结：

```text
Market history
MarketSnapshot
Indicator definitions
Signal definition
Signal state baseline
PositionContexts
PortfolioContext
StrategyConfigSnapshot
StrategyVersion
TimeContext
ExecutionMode
RuntimeRevision
```

---

# 238. Repeated Evaluation

同一输入：

```text
run N times
```

必须：

```text
logical result equal
```

---

# 239. Ignore Application IDs

比较不包括：

```text
evaluation UUID
decision UUID
DB createdAt
```

因为这些不属于纯runtime result。

---

# 240. Compare

至少：

```text
Indicator values/status
Signal state
Signal score
component scores
SignalEdge
DecisionType
targetPositionId
ReasonCodes
DecisionEvidence
```

---

# 241. Stable Serialization

可以生成：

```text
LogicalDecisionHash
```

用于测试。

必须基于 canonical deterministic content。

---

# 242. RuntimeRevision

同一输入不同RuntimeRevision：

不要求结果相同。

但必须被记录。

---

# 243. Same RuntimeRevision

同 frozen input：

必须相同。

---

# 244. Randomness

Runtime禁止 uncontrolled random。

如果未来策略需要random：

必须：

```text
explicit seed in Context
```

M3不实现。

---

# 245. Locale

不同 JVM locale：

不得影响结果。

---

# 246. Timezone

不同 default timezone：

不得影响结果。

---

# 247. Collection Order

Map iteration顺序不得影响 Signal/Decision。

必须：

```text
canonical ordered processing
```

---

# 248. BigDecimal

避免：

```text
scale-dependent accidental equals
```

导致逻辑不稳定。

---

# 249. W09 Determinism Cases

至少：

```text
same JVM run repeated
different insertion order of component maps
different default timezone
different default locale
restart persistence/reload
same signal state reconstruction
```

---

# 250. M3-W09-B02 — Architecture / No-I/O Verification

## Goal

自动证明Runtime core没有外部依赖。

---

# 251. Architecture Rule

`strategy.domain.runtime..`不得依赖：

```text
org.jooq
jakarta.servlet
Spring Web
Redis
Binance adapter
market.internal
trading.internal
AI provider
repository implementation
```

---

# 252. Clock Rule

Runtime package不得调用：

```text
Instant.now()
System.currentTimeMillis()
LocalDateTime.now()
```

---

# 253. Network Rule

不得依赖：

```text
WebClient
RestClient
HttpClient
WebSocket client
```

---

# 254. Repository Rule

不得注入：

```text
Repository
DSLContext
```

---

# 255. Spring

PureRuntime ideally纯Java。

如果用Spring注入Runtime bean：

Runtime class可以被Bean管理，但业务计算不得依赖Spring state。

---

# 256. Unit Tests Must Be Pure

Runtime unit test：

不启动：

```text
Spring
PostgreSQL
Redis
Binance
```

---

# 257. No Sleep

Strategy tests无真实sleep。

---

# 258. StrategyVersion Persistence

持久化/validation tests才用Spring/Testcontainers。

---

# 259. Signal State Persistence

使用PostgreSQL Testcontainers。

---

# 260. Evaluation Persistence

使用PostgreSQL Testcontainers。

---

# 261. Runtime Performance

15m频率低。

优先：

```text
correctness
determinism
auditability
```

不要：

```text
object pool
lock-free framework
binary protocol
unsafe cache
```

---

# 262. Indicator Performance

历史window可预加载一次。

不要每个calculator重新DB query。

---

# 263. Context Builder

正确：

```text
one bounded history load
→ multiple calculators
```

---

# 264. Calculator Cache

M3不需要跨evaluation全局缓存。

如引入：

必须以 frozen input key确定，不能污染run scope。

---

# 265. Signal State Is Not Cache

Signal previous state是业务运行状态。

Live需 durable。

---

# 266. StrategyVersion Cache

可缓存 immutable version，但 PostgreSQL仍为 authoritative persistence。

M3不需要Redis。

---

# 267. Redis

M3默认不使用。

---

# 268. No Redis Strategy Authority

---

# 269. Persistence — Strategy Tables

可能至少：

```text
strategy
strategy_version
strategy_config_snapshot
signal_state
signal_snapshot
strategy_evaluation
strategy_decision
```

实际按04C/04D/04E DDL设计。

---

# 270. Flyway

每次新增：

```text
new forward migration
```

不得修改M1/M2 applied migrations。

---

# 271. jOOQ

migration后重新生成。

---

# 272. No Cross-Module FK Requirement

`target_position_id` 在M3时期可为 UUID logical reference。

M4加入Position后是否建立DB FK必须考虑模块ownership。

不要在M3创建假的 `position` table。

---

# 273. Strategy Decision Immutability

持久化后：

```text
immutable
```

后续Trading结果不能改：

```text
BUY Decision
→ SKIP
```

---

# 274. Trading Later Rejects BUY

未来：

```text
Strategy BUY
→ Trading NO_AVAILABLE_CAPITAL
```

历史 StrategyDecision仍：

```text
BUY
```

---

# 275. Decision Event Consumer

M4消费。

M3不实现Trading consumer。

---

# 276. Public Query API

Strategy module可公开：

```text
StrategyVersionView
StrategyEvaluationView
StrategyDecisionView
SignalSnapshotView
```

---

# 277. HTTP Read API

可建议：

```http
GET /api/v1/strategy/strategies
GET /api/v1/strategy/strategies/{id}
GET /api/v1/strategy/versions
GET /api/v1/strategy/versions/{id}
GET /api/v1/strategy/evaluations
GET /api/v1/strategy/evaluations/{id}
GET /api/v1/strategy/decisions
GET /api/v1/strategy/signals
```

但若14F/12I已有canonical路径则服从正式API。

---

# 278. No Generic Strategy PATCH

M3若提供mutation：

只能 typed command，例如：

```text
create draft
update draft definition
validate/freeze candidate
clone version
```

---

# 279. No Direct Champion HTTP

M3禁止：

```text
makeChampion
```

绕过未来Promotion Gate。

---

# 280. CANDIDATE Freeze Command

可：

```text
validate-and-freeze
```

并使用 M1 HTTP idempotency如果暴露HTTP。

---

# 281. DRAFT Update

使用：

```text
expectedRevision
Idempotency-Key
```

如果对外API已建。

---

# 282. M3 Minimal API Choice

如果M3重点后端runtime，可只建立 application/public Java API + read API，mutation留M14。

但 persistence/service必须可测试。

---

# 283. Reason / Evidence Query

UI以后需要：

```text
why did runtime decide?
```

查询必须返回：

```text
primaryReasonCode
reasonCodes
structured evidence
strategyVersion/config/runtime provenance
```

---

# 284. No Raw Context Dump

---

# 285. Signal Query

应显示：

```text
READY/NOT_READY/FAILED
GREEN/RED/NEUTRAL only when READY
previous
edge
score
```

---

# 286. First Observation Query

明确：

```text
edge = NONE
```

---

# 287. Recovery Query

可以提供：

```text
provenance = RECONSTRUCTION
```

或等价。

---

# 288. Observability

至少 metrics：

```text
strategy_evaluation_total
strategy_evaluation_duration
strategy_evaluation_failed_total
strategy_decision_total
strategy_skip_total
indicator_calculation_total
indicator_not_ready_total
indicator_failed_total
signal_calculation_total
signal_state_transition_total
signal_edge_total
signal_reconstruction_total
```

---

# 289. Metric Labels

低基数：

```text
executionMode
decisionType
status
indicatorType
edge
reason category
```

---

# 290. No StrategyVersionId Label By Default

避免高基数。

---

# 291. No PositionId Label

---

# 292. Structured Logs

可：

```text
evaluationId
strategyVersionId
symbol
interval
asOf
executionMode
decisionType
reasonCode
runtimeRevision
correlationId
```

但不要把这些都变metric label。

---

# 293. No Full Indicator History Log

---

# 294. No Secret

Strategy Config/Evidence不得含secret。

---

# 295. Runtime Failure Logs

记录：

```text
safe error class
evaluation key
runtime revision
```

不输出巨大context。

---

# 296. KlineClosedEvent Consumer Correlation

继承：

```text
correlationId
```

---

# 297. Evaluation Idempotency ≠ HTTP Idempotency

Kline event重复：

使用：

```text
StrategyEvaluationKey
```

不是：

```text
Idempotency-Key
```

---

# 298. Evaluation Idempotency ≠ Signal State Idempotency

两者各自自然key不同。

---

# 299. Evaluation Idempotency ≠ Trading Idempotency

继续分离。

---

# 300. No Universal Idempotency Service

---

# 301. Decision Persistence Transaction

`strategy_evaluation` + `strategy_decision`：

应：

```text
same logical transaction
```

避免：

```text
COMPLETED evaluation
but missing decisions
```

---

# 302. Signal State Transaction

必须谨慎与Evaluation transaction协调。

推荐 live evaluation：

```text
load/lock signal state
→ compute current signal + edge
→ evaluate runtime
→ persist signal snapshot/state
→ persist evaluation/decisions
→ commit
```

使 duplicate same Kline不会产生两次edge。

---

# 303. Critical Race

两个相同 KlineClosedEvent并发：

不能：

```text
both read previous RED
both compute RED→GREEN
both produce BUY
```

---

# 304. Required Concurrency Solution

必须通过：

```text
scope row lock
CAS revision
unique evaluation key
```

或等价事务设计保证。

---

# 305. Signal State And Evaluation Atomicity

对于 LIVE：

推荐同一 transaction中：

```text
claim EvaluationKey
lock signal scope
compute signal edge
persist signal state
persist evaluation/decision
```

Indicator calculation可在 transaction前基于 frozen market history计算，以缩短transaction。

---

# 306. Recheck

进入 transaction后如果state revision改变：

应：

```text
retry deterministic local calculation from new previous state
```

bounded。

不要无限retry。

---

# 307. No Network In Strategy DB Transaction

Market historyload：

```text
module call / DB query
```

应在transaction设计上谨慎。

绝不在strategy transaction里：

```text
Binance
HTTP
AI
```

---

# 308. Market Module Call

同 monolith `market.api` query可能访问DB。

Context build可以在外部短transaction/query完成。

Strategy write transaction单独。

---

# 309. Snapshot TOCTOU

Market CLOSED history是immutable facts，所以 preloaded frozen history可以安全用于evaluation。

Readiness可能变化，因此Live入口要检查。

---

# 310. Decision Time

`decisionAt`：

由 Application在持久化时用：

```text
QspClock
```

不是pure runtime。

---

# 311. Runtime Evidence Time

如果需要time facts：

用：

```text
TimeContext
```

---

# 312. Config Snapshot Time

不影响runtime逻辑除非明确字段。

---

# 313. Formula Versioning

Indicator算法如果未来改变：

必须通过：

```text
RuntimeRevision
```

可追踪。

如需要更细：

```text
calculator implementation version
```

可加入 evidence。

M3不必为每calculator独立发布版本。

---

# 314. Signal Rule Versioning

SignalDefinition包含：

```text
schema/rule version
definitionHash
```

---

# 315. Edge Policy Versioning

如果未来edge规则可变：

StrategyVersion需绑定 edge policy version。

V1可以固定：

```text
EDGE_V1
```

---

# 316. First Edge Policy

V1：

```text
FIRST_OBSERVATION_NONE
```

必须可测试。

---

# 317. Recovery Provenance

SignalSnapshot/evaluation应能区分：

```text
LIVE
STATE_RECONSTRUCTION
BACKTEST
SHADOW
EXPERIMENT
```

不要用一个boolean `isLive`。

---

# 318. ExecutionMode vs ProcessingProvenance

`ExecutionMode=LIVE`

仍可能有：

```text
reconstruction
```

所以需要额外：

```text
EvaluationProvenance / ProcessingPurpose
```

或 equivalent.

---

# 319. Recommended EvaluationProvenance

```text
FRESH
STATE_RECONSTRUCTION
REPLAY
```

如果04C/04E已有命名，以正式spec为准。

---

# 320. Recovery Reconstruction Persistence

可保存 SignalSnapshot用于审计。

但默认：

```text
no StrategyDecisionCreatedEvent for fresh trading
```

---

# 321. Historical Edge Evidence

可以记录：

```text
edge = BUY_TRIGGER
provenance = STATE_RECONSTRUCTION
```

但Orchestrator不调用fresh runtime action path。

---

# 322. M3 Testing Layers

至少：

```text
Pure Unit
Formula Regression
Domain Invariant
Architecture
PostgreSQL Integration
Concurrency
Spring Modulith Event
Application Orchestration
Determinism Harness
```

---

# 323. Pure Runtime Test

不启动Spring。

---

# 324. Formula Test

不启动Spring。

---

# 325. Signal Engine Test

不启动Spring，除Signal state repository integration另测。

---

# 326. StrategyVersion Hash Test

纯unit。

---

# 327. Persistence Tests

PostgreSQL Testcontainers。

---

# 328. Concurrency Tests

真实PostgreSQL。

---

# 329. Event Tests

Spring integration。

---

# 330. Mandatory Core Runtime Cases

至少：

```text
BUY_TRIGGER → BUY candidate
GREEN→GREEN → no BUY
SELL_CANDIDATE + test position → SELL/HOLD per policy
multiple independent positions
market not ready → SKIP
indicator not ready → SKIP
indicator failed → FAILED
signal not ready → SKIP
signal failed → FAILED
strategy disabled → SKIP
invalid context → SKIP/failure per formal rule
same input twice → same logical output
```

---

# 331. Multi-Position Test

明确：

```text
Position A → SELL
Position B → HOLD
Position C → HOLD
```

不能只测一个position。

---

# 332. No Position Test

无Position：

```text
BUY edge can create at most one BUY candidate
SELL edge cannot invent target
```

---

# 333. Signal Edge Matrix Test

完整9种 READY state transition + first observation。

---

# 334. Recovery Edge Test

```text
historical RED→GREEN
→ edge evidence maybe BUY_TRIGGER
→ no fresh LIVE decision
```

---

# 335. Indicator Warm-Up Tests

每种 initial calculator：

```text
minimum - 1 → NOT_READY
minimum → READY
```

---

# 336. Indicator Failure Test

invalid definition：

应在 version validation前拦截。

unexpected calculator exception：

```text
FAILED
```

---

# 337. StrategyVersion Validation Tests

至少：

```text
duplicate alias
unsupported calculator
bad period
bad weight sum
bad threshold
missing indicator ref
bad exit params
```

---

# 338. Config Hash Tests

```text
same semantic JSON different property order
→ same hash
```

---

# 339. Definition Hash Tests

任何：

```text
indicator/signal/exit/config
```

semantic change：

```text
different definitionHash
```

---

# 340. RuntimeRevision Tests

Evaluation保存实际 BuildIdentity source revision。

拿不到：

```text
UNKNOWN
```

不得伪造。

Production candidate以后会阻止UNKNOWN，M3仅记录。

---

# 341. Evaluation Key Tests

```text
same version/symbol/interval/kline/mode/scope
→ same key

different runId
→ different key

different mode
→ different key
```

---

# 342. Evaluation Concurrency Test

相同key并发：

```text
one evaluation
one logical decision set
```

---

# 343. Signal State Concurrency Test

相同scope同Kline并发：

```text
one transition
```

---

# 344. Signal State Out-Of-Order Test

older Kline：

```text
cannot replace newer state
```

---

# 345. Restart Test

持久化：

```text
previous GREEN
```

重启后下一 GREEN：

```text
NONE
```

---

# 346. Different Version Isolation

V1 signal state：

```text
StrategyVersion A RED
StrategyVersion B GREEN
```

互不影响。

---

# 347. Mode Isolation

LIVE与PAPER同version：

互不影响。

---

# 348. Backtest Isolation

未来两个runId：

互不影响。

M3可用fixture直接测试scope。

---

# 349. Determinism Test

同 frozen fixture：

```text
100 runs
```

逻辑结果一致。

数字100不是硬性，可用足够次数。

---

# 350. Map Ordering Test

随机改变 component definition insertion order：

结果一致。

---

# 351. Locale Test

例如：

```text
en_US
tr_TR
```

结果一致。

---

# 352. Timezone Test

例如：

```text
UTC
Asia/Seoul
America/New_York
```

结果一致。

---

# 353. No I/O Test

ArchUnit + constructor dependency scan。

---

# 354. No Clock Test

静态architecture/test scan。

---

# 355. No Random Test

Runtime package禁止：

```text
Random
SecureRandom
UUID.randomUUID
ThreadLocalRandom
```

用于业务输出。

---

# 356. UUID At Application Layer

Evaluation/Decision persistence可用 UUID。

---

# 357. Strategy Decision Public API

跨模块M4未来只通过：

```text
strategy.api
```

---

# 358. Suggested Event

```text
StrategyDecisionCreatedEvent
```

至少：

```text
decisionId
evaluationId
decisionType
targetPositionId
strategyVersionId
symbol
interval
asOfKlineOpenTime
executionMode
correlationId
```

不需要塞完整 Evidence。

M4可按decisionId query。

---

# 359. BUY Decision Event

不代表：

```text
execution permitted
```

---

# 360. SELL Decision Event

不代表：

```text
position changed
```

---

# 361. Query API Side Effects

所有GET：

不得：

```text
run indicator
run signal
run evaluation
promote version
```

---

# 362. StrategyVersion Read

只读 exact frozen definitions。

---

# 363. Decision Query

不重新计算Evidence。

---

# 364. Signal Query

不重新计算历史Edge。

---

# 365. Manual Re-Evaluate

M3不提供production：

```http
POST /evaluations/retry
```

任意重放。

后续Research/Backtest用独立runScope。

---

# 366. Duplicate Event Handling

自动幂等，不需要Operator retry。

---

# 367. Failed Evaluation

是否重试必须分类。

M3不自动反复retry Runtime bug。

---

# 368. Failure Classes

至少：

```text
INPUT_NOT_READY
INVALID_CONTEXT
DEFINITION_INVALID
CALCULATION_FAILED
PERSISTENCE_FAILED
UNEXPECTED_RUNTIME_FAILURE
```

---

# 369. INPUT_NOT_READY

通常：

```text
SKIP
```

---

# 370. INVALID_CONTEXT

通常：

```text
SKIP/FAILED
```

以04E正式语义为准。

但必须可区分。

---

# 371. CALCULATION_FAILED

```text
FAILED
```

---

# 372. Persistence Failure

不会产生 committed Decision event。

---

# 373. Evaluation Failed Evidence

保留：

```text
safe error code
```

不写stack进decision evidence。

---

# 374. ReasonCode vs FailureCode

不要混为一个无限 enum。

---

# 375. Strategy Version Lifecycle API Boundary

M3 application可以：

```text
createDraft
editDraft
validateAndFreezeCandidate
cloneVersion
retireCandidate maybe
```

Production promotion：

留后续Gate。

---

# 376. One Champion Invariant

即使M3暂不公开promotion：

schema/transaction test必须能证明：

```text
cannot have two Champion
```

---

# 377. Strategy.currentChampionVersionId

可nullable。

---

# 378. No Champion At M3 Bootstrap

允许。

Runtime测试可直接指定version。

---

# 379. Initial Reference Strategy

M3可以提供：

```text
test/dev fixture strategy
```

不得自动创建 production Champion。

---

# 380. Default Strategy Seed

不建议Flyway自动插入“冠军策略”。

---

# 381. BTC Reference Config

可以在：

```text
test fixture / example docs
```

包含：

```text
BTCUSDT 15m
```

不得成为domain constant。

---

# 382. Signal Definition Example

可用示例：

```text
trend.fast EMA(9)
trend.slow EMA(21)
...
```

但不要宣称是最终Champion。

---

# 383. Current 1% Profit

可以作为：

```text
example candidate config
```

不是系统常量。

最终金融exit由M4/QSP-05F。

---

# 384. No Strategy Logic In Controller

所有：

```text
validate
freeze
evaluate
```

走application/domain。

---

# 385. No Signal Logic In SQL

SQL只持久化。

---

# 386. No Indicator Logic In Database

不使用：

```text
SQL window functions as authoritative indicator engine
```

M3公式在Java pure calculators。

---

# 387. Backtest Reuse

M6会：

```text
Replay Market Klines
→ same IndicatorEngine
→ same SignalEngine
→ same Runtime
```

因此 M3不得写Live-only I/O。

---

# 388. Shadow Reuse

M9同理。

---

# 389. Experiment Reuse

M7同理。

---

# 390. Runtime Statelessness

Runtime instance可以 singleton bean，因为：

```text
no mutable evaluation state
```

---

# 391. Signal State Is External State

previous Signal不存在Runtime singleton字段。

---

# 392. Calculator Statelessness

Calculator最好无mutable per-run state。

---

# 393. Stateful Indicator

如果未来某calculator内部需要state：

必须由explicit context/snapshot表达，不可singleton hidden state。

---

# 394. Thread Safety

不使用：

```text
synchronized evaluate()
```

全局锁。

---

# 395. Concurrent Different Strategies

可并行。

---

# 396. Concurrent Same Scope

Signal state persistence负责序列化/optimistic control。

---

# 397. Runtime Mutable Static

禁止。

---

# 398. Environment Variables

Runtime不得读取。

---

# 399. System Config

Runtime只消费：

```text
StrategyConfigSnapshot
```

不是动态：

```text
SystemConfigService.get(...)
```

---

# 400. Feature Flag

不得在Runtime深处用Feature Flag悄悄改变算法。

如果算法改变：

```text
StrategyVersion/RuntimeRevision
```

必须可追踪。

---

# 401. AI

M3无Spring AI runtime依赖。

如果M0/M1未加入Spring AI，不需现在加入。

---

# 402. OptionalAISnapshot

可以仅interface/record placeholder。

---

# 403. No Online LLM

---

# 404. Documentation

M3实施后至少：

```text
docs/backend/STRATEGY-RUNTIME.md
docs/backend/INDICATOR-ENGINE.md
docs/backend/SIGNAL-ENGINE.md
docs/backend/STRATEGY-VERSIONING.md
docs/backend/STRATEGY-DECISIONS.md
docs/backend/STRATEGY-DETERMINISM.md
```

已有同义文件则更新。

---

# 405. STRATEGY-RUNTIME.md

说明：

```text
context
mode
purity
position/portfolio read-only inputs
decision semantics
```

---

# 406. INDICATOR-ENGINE.md

说明：

```text
calculator plugin
requirements
warm-up
precision
formulas/version assumptions
```

---

# 407. SIGNAL-ENGINE.md

说明：

```text
state
score
components
readiness
edge matrix
scope
recovery
```

---

# 408. STRATEGY-VERSIONING.md

说明：

```text
Strategy
Version
ConfigSnapshot
hash
immutability
freeze
lifecycle staging
```

---

# 409. STRATEGY-DECISIONS.md

说明：

```text
evaluation
decision
reason
evidence
idempotency
event
```

---

# 410. STRATEGY-DETERMINISM.md

说明：

```text
frozen inputs
no I/O
no clock
no random
logical equality
runtime revision
```

---

# 411. AGENTS Update

至少：

```text
Strategy Runtime must be I/O-free.
Do not call QspClock/Instant.now from Runtime.
Indicator != Signal != Edge != Decision != Trading.
Formal indicators use CLOSED Klines only.
Signal first observation creates no edge.
GREEN→GREEN creates no new BUY_TRIGGER.
Signal state must be isolated by StrategyVersion + symbol + interval + execution/run scope.
Recovery reconstruction must not become a fresh Live trigger.
StrategyVersion/ConfigSnapshot are immutable once frozen.
Decision is not Order/Fill.
Trading may reject a Strategy BUY later without rewriting historical StrategyDecision.
```

---

# 412. PROJECT_STATUS

进入：

```text
Current Milestone: M3
```

---

# 413. WORK-QUEUE

登记所有M3 Batch。

---

# 414. Risk Register

至少：

```text
indicator formula drift
BigDecimal rounding drift
signal state race
duplicate evaluation race
recovery edge replay
config hash instability
runtime code revision mismatch
context look-ahead
decision evidence bloat
```

---

# 415. M3 Requirements

至少登记：

```text
QSP-15F-REQ-001 Live, Paper, Backtest, Shadow and Experiment must share the same core StrategyRuntime contract

QSP-15F-REQ-002 StrategyRuntime must remain I/O-free and must not access Binance, PostgreSQL, Redis, HTTP, AI providers or mutable external configuration

QSP-15F-REQ-003 StrategyRuntime must not read wall-clock time or uncontrolled randomness and all required temporal facts must be supplied through immutable context

QSP-15F-REQ-004 StrategyContext and all nested runtime snapshots must be immutable during one evaluation

QSP-15F-REQ-005 runtime context validation must reject symbol, interval, StrategyVersion or as-of inconsistencies and must prevent look-ahead data

QSP-15F-REQ-006 Indicator, Signal, Signal Edge, StrategyDecision and Trading execution semantics must remain distinct

QSP-15F-REQ-007 formal Indicator calculation must consume only ordered CLOSED Klines and required history gaps must not be silently ignored

QSP-15F-REQ-008 Indicator calculators must be pluggable by type and must not generate BUY/SELL actions

QSP-15F-REQ-009 Indicator READY, NOT_READY and FAILED states must remain distinct and missing required history must not be represented by zero/default indicator values

QSP-15F-REQ-010 all indicator and signal numerical authority must use deterministic BigDecimal precision rules

QSP-15F-REQ-011 V1 must implement EMA, SMA, RSI, MACD, Volume MA, Volume Ratio, Taker Buy Ratio, ATR, Recent High/Low and Price Change calculators with regression tests

QSP-15F-REQ-012 SignalState must use GREEN, RED and NEUTRAL rather than BUY/SELL/HOLD semantics

QSP-15F-REQ-013 SignalScore must use the formal [-1,1] range and required indicator unavailability must produce Signal NOT_READY rather than NEUTRAL

QSP-15F-REQ-014 first accepted Signal observation must establish baseline state with SignalEdge NONE

QSP-15F-REQ-015 RED→GREEN and NEUTRAL→GREEN must produce BUY_TRIGGER, GREEN→RED must produce SELL_CANDIDATE, and GREEN→GREEN must not retrigger BUY

QSP-15F-REQ-016 Signal state must be isolated by StrategyVersion, symbol, interval, execution mode and run scope where applicable

QSP-15F-REQ-017 durable Live signal state must be monotonic/idempotent and restart must not recreate a false first-observation edge

QSP-15F-REQ-018 recovery/state reconstruction may rebuild historical Signal state but must not present historical edges as fresh Live triggers

QSP-15F-REQ-019 Strategy, StrategyVersion and StrategyConfigSnapshot must remain distinct identities

QSP-15F-REQ-020 StrategyVersion core definitions and ConfigSnapshot must become immutable when a DRAFT is frozen into CANDIDATE

QSP-15F-REQ-021 modifying a frozen StrategyVersion must require creation/cloning of a new DRAFT version

QSP-15F-REQ-022 canonical ConfigHash and DefinitionHash must be deterministic and independent from JSON property order

QSP-15F-REQ-023 StrategyVersion identity must remain distinct from RuntimeRevision and every formal evaluation must record the actual runtime code revision

QSP-15F-REQ-024 M3 must model SHADOW/CHAMPION lifecycle invariants without exposing a production Champion-promotion shortcut that bypasses the later Promotion Gate

QSP-15F-REQ-025 CHAMPION status must remain distinct from Live Trading Enabled

QSP-15F-REQ-026 DecisionType must use BUY, SELL, HOLD, SKIP and NO_ACTION with the formal distinct semantics

QSP-15F-REQ-027 BUY StrategyDecision must not reserve capital, create positions, submit orders or imply execution success

QSP-15F-REQ-028 SELL/HOLD decisions must target one explicit QSP Position identifier and Runtime must never convert a RED signal into 'sell all exchange balance'

QSP-15F-REQ-029 one evaluation must support multiple independent position-specific decisions while prohibiting conflicting decisions for the same Position

QSP-15F-REQ-030 StrategyEvaluation must use a stable logical EvaluationKey rather than random UUID as its idempotency authority

QSP-15F-REQ-031 duplicate or concurrent processing of the same EvaluationKey must create one logical Evaluation and one logical set of Decisions

QSP-15F-REQ-032 StrategyEvaluation and StrategyDecision facts must retain exact source Kline, StrategyVersion, ConfigSnapshot/hash, Signal/Indicator evidence, execution mode and RuntimeRevision provenance

QSP-15F-REQ-033 every StrategyDecision must contain a stable machine-readable primary ReasonCode and structured immutable evidence

QSP-15F-REQ-034 Decision evidence must not persist giant history graphs, SecretMaterial or binary-floating financial values

QSP-15F-REQ-035 committed Decision events must become deliverable only after the corresponding Strategy evaluation/decision facts commit successfully

QSP-15F-REQ-036 downstream Trading must be allowed to reject a StrategyDecision without mutating or rewriting the historical StrategyDecision

QSP-15F-REQ-037 PositionContext and PortfolioContext introduced in M3 must remain read-only strategy inputs and must not become duplicate financial authorities ahead of M4

QSP-15F-REQ-038 M3 must not implement Capital Reservation, TradeEligibility, Order, Fill, ExecutionGateway or Exchange side effects

QSP-15F-REQ-039 same frozen inputs, same StrategyVersion, same ConfigSnapshot and same RuntimeRevision must produce logically equivalent Indicator, Signal, Edge and Decision outputs across repeated runs

QSP-15F-REQ-040 Codex may mark M3 READY_FOR_REVIEW but must not self-declare M3 ACCEPTED
```

建议全部 Q0。

---

# 416. Mandatory Test Inventory

至少：

```text
StrategyContextTest
StrategyContextConsistencyTest
StrategyRuntimeDeterminismTest
StrategyRuntimeMultiPositionTest

IndicatorRegistryTest
IndicatorEngineTest
EmaCalculatorTest
SmaCalculatorTest
RsiCalculatorTest
MacdCalculatorTest
VolumeMaCalculatorTest
VolumeRatioCalculatorTest
TakerBuyRatioCalculatorTest
AtrCalculatorTest
RecentHighCalculatorTest
RecentLowCalculatorTest
PriceChangeCalculatorTest

SignalEngineTest
SignalEdgeTest
SignalStateScopeTest
SignalStateRepositoryIT
SignalStateConcurrencyIT
SignalRecoveryReconstructionTest

StrategyVersionTest
StrategyVersionValidationTest
StrategyConfigSnapshotHashTest
StrategyVersionRepositoryIT
StrategyChampionInvariantIT

StrategyEvaluationTest
StrategyDecisionValidatorTest
StrategyEvaluationRepositoryIT
StrategyEvaluationIdempotencyIT
StrategyDecisionEventIT

KlineClosedStrategyOrchestratorTest
StrategyRecoverySafetyTest
StrategyArchitectureTest
```

名称可调整，语义不能减少。

---

# 417. Formula Regression Required

每种 Calculator不能只测：

```text
non-null
```

必须有固定输入/期望输出。

---

# 418. Runtime Pure Test

不能启动：

```text
Spring
PostgreSQL
Redis
Binance
```

---

# 419. Persistence Tests

必须：

```text
PostgreSQL Testcontainers
```

---

# 420. No H2

继续禁止作为SQL唯一证明。

---

# 421. M3 Failure Matrix

至少覆盖：

```text
Market NOT_READY
insufficient history
indicator calculator failure
signal rule failure
signal state conflict
duplicate KlineClosedEvent
out-of-order signal state
invalid StrategyVersion
config hash mismatch
runtime exception
DB write failure
transaction rollback
event publication retry
recovery state reconstruction
```

---

# 422. Failure — Market Not Ready

```text
Live formal evaluation
→ SKIP MARKET_DATA_NOT_READY
```

---

# 423. Failure — History Insufficient

```text
Indicator NOT_READY
→ Signal NOT_READY
→ Runtime SKIP INDICATOR_NOT_READY
```

---

# 424. Failure — Indicator Exception

```text
Indicator FAILED
→ Evaluation FAILED
```

不得伪造：

```text
NEUTRAL
```

---

# 425. Failure — Signal Exception

```text
Signal FAILED
→ Evaluation FAILED
```

---

# 426. Failure — Duplicate Event

```text
same EvaluationKey
→ no duplicate BUY
```

---

# 427. Failure — DB Rollback

```text
no committed StrategyDecisionCreatedEvent
```

---

# 428. Failure — Recovery Historical Edge

```text
no fresh Live decision
```

---

# 429. Exit Entry Conditions

所有W01–W09：

```text
READY_FOR_REVIEW
```

---

# 430. M3-EXIT-B01 — Architecture

必须：

```text
Spring Modulith verify PASS
Strategy architecture rules PASS
no strategy → market.internal
no strategy → trading.internal
Runtime no I/O dependency
```

---

# 431. Exit — Indicator

必须：

```text
all initial calculators implemented
warm-up tests
formula regression
precision
determinism
```

---

# 432. Exit — Signal

必须：

```text
READY/NOT_READY/FAILED
GREEN/RED/NEUTRAL
all edge transitions
first observation none
scope isolation
restart durability
recovery suppression
```

---

# 433. Exit — Version

必须：

```text
Strategy/Version/Snapshot distinct
freeze immutable
hash stable
runtime revision recorded
one Champion invariant support
no promotion bypass endpoint
```

---

# 434. Exit — Runtime

必须：

```text
BUY/SELL/HOLD/SKIP/NO_ACTION
multi-position
no side effect
no clock
no random
same input same output
```

---

# 435. Exit — Evaluation

必须：

```text
stable EvaluationKey
concurrent dedup
Decision evidence
transactional event
immutable history
```

---

# 436. Exit — Recovery

必须：

```text
state reconstruction
historical edge suppression
next fresh edge correct
```

---

# 437. Exit — M0/M1/M2 Regression

全部仍绿。

---

# 438. Full Backend Verification

运行：

```text
cd unx
./mvnw verify
```

---

# 439. M3 Completion Report

必须：

```text
Milestone: M3
State:
Source Revision:
Runtime Revision:

Runtime:
- ExecutionModes:
- StrategyContext:
- TimeContext:
- no-I/O verification:
- no-clock verification:
- determinism:

Indicators:
- registry:
- engine:
- history requirements:
- readiness:
- precision:
- EMA:
- SMA:
- RSI:
- MACD:
- Volume MA:
- Volume Ratio:
- Taker Buy Ratio:
- ATR:
- Recent High:
- Recent Low:
- Price Change:

Signal:
- states:
- status:
- score:
- components:
- edge rules:
- first observation:
- scope:
- durable state:
- reconstruction:

Strategy Versioning:
- Strategy:
- StrategyVersion:
- ConfigSnapshot:
- status model:
- freeze:
- configHash:
- definitionHash:
- runtime revision:
- one Champion invariant:
- promotion boundary:

Decisions:
- EvaluationKey:
- Evaluation status:
- Decision types:
- result validator:
- reason codes:
- evidence:
- multi-position:
- persistence:
- idempotency:
- transactional events:

Orchestration:
- KlineClosedEvent:
- market readiness:
- context building:
- duplicate event:
- recovery replay:

Tests:
- pure runtime:
- formula:
- signal edge:
- PostgreSQL:
- concurrency:
- event:
- determinism:
- architecture:

Verification:
- commands:
- results:

QSP-15F Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- ...

Deferred To M4:
- Portfolio authority
- Position lifecycle
- Capital reservation
- PnL authority
- TradeEligibility
- TradingIntent
- Order/Fill

Deferred To Later:
- Backtest runner
- Experiment
- Shadow
- Promotion Gate
- AI research

Blockers:
- ...

Recommended Next:
- M4 Portfolio / Trading Core

Ready For Review:
- YES / NO
```

---

# 440. Rejection Conditions — Runtime

任一即不能进入M4：

```text
Runtime accesses DB
Runtime accesses Redis
Runtime accesses Binance
Runtime calls AI
Runtime reads Instant.now/QspClock
Runtime creates Order
Runtime reserves capital
Runtime mutates Position
Runtime random UUID affects business result
```

---

# 441. Rejection Conditions — Indicator

任一：

```text
OPEN Kline used formally
double/float authority
calculator generates BUY/SELL
missing history becomes zero
formula tests absent
```

---

# 442. Rejection Conditions — Signal

任一：

```text
SignalState BUY/SELL
NOT_READY represented as NEUTRAL
first GREEN triggers BUY edge
GREEN→GREEN retriggers BUY
scope ignores StrategyVersion/run
recovery historical edge becomes fresh Live trigger
```

---

# 443. Rejection Conditions — Version

任一：

```text
Candidate mutable
ConfigSnapshot mutable
hash unstable
runtime revision omitted
secret in config
direct makeChampion HTTP shortcut
two Champions possible
```

---

# 444. Rejection Conditions — Decision

任一：

```text
BUY creates order
SELL without target
HOLD without target
same target SELL+HOLD
two BUY candidates
random Evaluation UUID used as dedup key
decision evidence unstructured-only message
Trading later rewrites StrategyDecision
```

---

# 445. Rejection Conditions — Determinism

任一：

```text
same frozen input differs across runs
timezone changes result
locale changes result
Map insertion order changes result
restart changes edge baseline incorrectly
```

---

# 446. M3 Performance Baseline

记录但不优化过度：

```text
IndicatorEngine per evaluation
SignalEngine per evaluation
pure Runtime evaluation
Strategy write transaction
```

---

# 447. Initial Goal

15m频率下：

```text
correctness > micro-optimization
```

---

# 448. No Premature Streaming Indicators

M3默认可以：

```text
calculate from bounded closed history
```

未来性能有证据再做 incremental state。

---

# 449. Incremental Cache

若实现必须：

```text
run-scope deterministic
rebuildable
```

不建议M3首版。

---

# 450. No Python Indicator Service

全部Java。

---

# 451. No ML

M3不引入机器学习。

---

# 452. No Spring AI

除非M0已有依赖，也不能Runtime在线调用。

---

# 453. No Remote Formula Engine

---

# 454. No User Script Evaluation

V1不允许动态Groovy/JS脚本作为StrategyDefinition。

避免：

```text
arbitrary code execution
non-determinism
```

---

# 455. Typed StrategyDefinition

优先typed Java model。

---

# 456. Config JSON

持久化可以JSONB，但读回必须typed validate。

---

# 457. Unknown Config Fields

Candidate validation：

```text
reject unsupported schema
```

不要静默忽略关键策略字段。

---

# 458. Schema Version

ConfigSnapshot必须：

```text
schemaVersion
```

---

# 459. Future Migration

旧Snapshot永久可读。

不能重新解释成新schema不留版本。

---

# 460. Historical StrategyVersion

RETIRED不删除。

---

# 461. Historical Config

不删除。

---

# 462. Historical Decision

不更新。

---

# 463. Historical Signal Snapshot

不覆盖。

---

# 464. Current Signal State

可以更新，是运行态。

这与 immutable历史Snapshot区分。

---

# 465. Signal State vs Snapshot

```text
signal_state
= current scope baseline

signal_snapshot
= immutable evaluation-time history
```

---

# 466. StrategyEvaluation vs SignalSnapshot

一根Kline可有：

```text
one SignalSnapshot per evaluation scope
```

或按04C正式key。

必须可关联。

---

# 467. One Signal Snapshot Duplicate

同scope同Kline：

幂等。

---

# 468. Evaluation Without Decision

如果正常无action：

仍保存：

```text
NO_ACTION
```

或04E允许零decision+status，按正式04E执行。

推荐保持可审计：

```text
NO_ACTION Decision
```

---

# 469. SKIP Persistence

必须保存：

```text
why skipped
```

---

# 470. Failed Evaluation

保存Evaluation FAILED。

不要创建虚假Decision。

---

# 471. Strategy Evaluation Audit Chain

最终：

```text
Market Kline
→ Indicator Snapshot
→ Signal Snapshot
→ Evaluation
→ Decision
```

必须查得回来。

---

# 472. Decision to Trading Future Chain

后续：

```text
Decision
→ TradingIntent
```

M3只提供source ID/event。

---

# 473. No Data Duplication Excess

Evidence保存相关 facts。

不复制整套 market history。

---

# 474. Evidence Hash

可选：

```text
evidenceHash
```

用于 integrity。

不是M3硬要求。

---

# 475. Decision Logical Hash

Determinism harness可以用。

生产持久化可不存。

---

# 476. Strategy Runtime API

不要暴露：

```http
POST /evaluate arbitrary context JSON
```

生产。

这会允许外部伪造事实。

---

# 477. Test Evaluation Harness

仅test/internal。

---

# 478. Research Evaluation

未来Backtest/Experiment通过内部application APIs，使用 HistoricalDataset，不是公网任意context。

---

# 479. Security Boundary

Strategy Definition未来由RBAC治理。

M3无正式RBAC，但 mutation API若存在必须准备capability hook，不自行发明security。

---

# 480. Secret Boundary

Definition/Evidence均无secret。

---

# 481. Read API

可以无auth直到M10接入，但不要把mutation开放成生产无保护端点。

---

# 482. M3 Minimal External Exposure

推荐：

```text
read-only endpoints
```

Mutation暂时application-only，等14F/RBAC。

---

# 483. Reference Candidate Fixture

可以在test中创建：

```text
strategy
draft
candidate
```

---

# 484. No Production Auto Seed

---

# 485. ExecutionMode In Persistence

必须保存。

---

# 486. RunScope In Persistence

必须可明确normalize。

---

# 487. Live RunScope

推荐固定：

```text
LIVE
```

或 stable token。

---

# 488. Paper RunScope

固定：

```text
PAPER
```

如果有单个paper runtime。

未来多paper account可扩展。

---

# 489. Backtest RunScope

runId。

---

# 490. Shadow RunScope

shadowRunId。

---

# 491. Experiment RunScope

experiment/candidate runId。

---

# 492. No Nullable Ambiguity

数据库unique key不能因NULL重复。

---

# 493. Decision createdAt

QspClock application time。

---

# 494. Runtime comparison ignores createdAt

---

# 495. Signal calculatedAt

Application提供。

---

# 496. Indicator calculatedAt

如果需要，同理Application提供。

---

# 497. Pure Calculator No Time

---

# 498. Pure Signal Engine No Time

---

# 499. Pure Runtime No Time

---

# 500. Final Acceptance Criteria

M3必须全部满足：

1. 单一 StrategyRuntime contract存在。
2. LIVE/PAPER/BACKTEST/SHADOW/EXPERIMENT共享。
3. Runtime无Binance依赖。
4. Runtime无PostgreSQL依赖。
5. Runtime无Redis依赖。
6. Runtime无HTTP/WebSocket依赖。
7. Runtime无AI provider调用。
8. Runtime无Repository依赖。
9. Runtime不读environment。
10. Runtime不读mutable config。
11. Runtime不调Instant.now。
12. Runtime不调QspClock.now。
13. Runtime不生成业务随机值。
14. StrategyContext不可变。
15. nested collection不可变。
16. ExecutionMode明确。
17. TimeContext明确。
18. marketTime/evaluationTime区分。
19. MarketSnapshot来自market.api。
20. Strategy不访问market.internal。
21. Snapshot symbol一致验证。
22. Snapshot interval一致验证。
23. Snapshot asOf一致验证。
24. Future indicator被拒绝。
25. Future signal被拒绝。
26. PositionContext只读。
27. PortfolioContext只读。
28. M3无Portfolio Repository authority。
29. M3无Position Repository authority。
30. Indicator与Signal分离。
31. Indicator与Decision分离。
32. IndicatorType不把period写死。
33. 同type多实例可用。
34. IndicatorKey/alias明确。
35. Calculator registry可扩展。
36. duplicate calculator fail fast。
37. unsupported calculator validation fail。
38. Calculator不访问DB。
39. Calculator不访问Binance。
40. Calculator不访问Redis。
41. Calculator不访问AI。
42. Calculator不读clock。
43. 只使用CLOSED Kline。
44. Ordered history校验。
45. Duplicate history检测。
46. Gap不被静默忽略。
47. HistoryRequirement每calculator声明。
48. NOT_READY distinct。
49. FAILED distinct。
50. Snapshot不可变。
51. BigDecimal统一。
52. MathContext明确。
53. no global arbitrary setScale。
54. EMA完成。
55. EMA seed固定。
56. SMA完成。
57. RSI完成。
58. MACD完成。
59. Volume MA完成。
60. Volume Ratio完成。
61. Taker Buy Ratio完成。
62. ATR完成。
63. Recent High完成。
64. Recent Low完成。
65. Price Change完成。
66. 每指标minimum history测试。
67. 每指标formula regression。
68. SignalState GREEN/RED/NEUTRAL。
69. SignalScore范围[-1,1]。
70. SignalScore BigDecimal。
71. ComponentKey可扩展。
72. weight属于SignalDefinition。
73. thresholds属于SignalDefinition。
74. invalid thresholds candidate validation失败。
75. invalid weight candidate validation失败。
76. SignalEngine无I/O。
77. required indicator NOT_READY→Signal NOT_READY。
78. NOT_READY不伪装NEUTRAL。
79. Signal FAILED明确。
80. SignalSnapshot不可变历史。
81. Signal State Scope含StrategyVersion。
82. Scope含symbol。
83. Scope含interval。
84. Scope含executionMode。
85. Scope含run scope。
86. first observation edge NONE。
87. RED→GREEN BUY_TRIGGER。
88. NEUTRAL→GREEN BUY_TRIGGER。
89. GREEN→RED SELL_CANDIDATE。
90. GREEN→GREEN NONE。
91. GREEN→NEUTRAL NONE。
92. RED→NEUTRAL NONE。
93. NEUTRAL→RED NONE。
94. Live signal state durable。
95. Signal state monotonic。
96. duplicate same Kline idempotent。
97. older Kline不回滚state。
98. concurrent sameKline one transition。
99. restart保留baseline。
100. Recovery重建state。
101. Recovery historical edge不fresh trigger。
102. Strategy与Version分离。
103. Version与ConfigSnapshot分离。
104. Strategy UUID。
105. StrategyVersion UUID。
106. per-strategy version unique。
107. StrategyStatus存在。
108. StrategyVersionStatus存在。
109. DRAFT editable。
110. CANDIDATE frozen。
111. frozen version不能原地修改。
112. clone new DRAFT支持。
113. SHADOW状态支持。
114. CHAMPION状态支持。
115. RETIRED状态支持。
116. lifecycle非法transition拒绝。
117. one Champion invariant可保证。
118. M3无promotion bypass HTTP。
119. CHAMPION != Live Enabled。
120. IndicatorRequirements随version冻结。
121. SignalDefinition随version冻结。
122. ExitDefinition随version冻结。
123. ConfigSnapshot immutable。
124. ConfigSnapshot有schemaVersion。
125. Config无Secret。
126. Config canonical serialization。
127. ConfigHash SHA-256或正式等价。
128. ConfigHash property-order稳定。
129. DefinitionHash稳定。
130. runtimeCodeRevision与version区分。
131. evaluation保存runtimeRevision。
132. UNKNOWN revision不伪造。
133. DecisionType仅BUY/SELL/HOLD/SKIP/NO_ACTION。
134. BUY不等于Order。
135. BUY不reserve capital。
136. BUY无target。
137. SELL有target。
138. HOLD有target。
139. Runtime不sell all exchange balance。
140. multi-position独立。
141. same position不SELL+HOLD。
142.最多一个BUY。
143. global SKIP不与action共存。
144. NO_ACTION不与action冲突。
145. SKIP与NO_ACTION语义不同。
146. HOLD与NO_ACTION语义不同。
147.每Decision有primary ReasonCode。
148. machine logic不解析reasonMessage。
149. Evidence结构化。
150. Evidence immutable。
151. Evidence Decimal string-safe。
152. Evidence不含Secret。
153. Evidence不含巨大history。
154. EvaluationKey稳定。
155. Evaluation UUID与key分离。
156. key含version。
157. key含symbol。
158. key含interval。
159. key含asOf Kline。
160. key含executionMode。
161. key含runScope。
162. nullable runId uniqueness问题已解决。
163. EvaluationStatus明确。
164. strategy_evaluation migration存在。
165. strategy_decision migration存在。
166. signal state/snapshot persistence存在。
167. Strategy version/config persistence存在。
168. Flyway forward migration。
169. jOOQ regenerated。
170. duplicate EvaluationKey不重复evaluation。
171. concurrent same key one logical result。
172. Decision duplicate constraint/invariant。
173. Evaluation/Decision事务一致。
174. rollback无committed decision event。
175. commit后decision event可deliver。
176. event delivery允许at-least-once。
177. StrategyDecision历史不可变。
178. Trading future reject不重写Decision。
179. source Kline provenance可追踪。
180. StrategyVersion provenance可追踪。
181. ConfigSnapshot/hash可追踪。
182. SignalSnapshot可追踪。
183. Indicator evidence可追踪。
184. RuntimeRevision可追踪。
185. KlineClosedEvent consumer在application层。
186. Live event重新检查MarketReadiness。
187. duplicate closed event evaluation幂等。
188. ContextBuilder负责I/O。
189. Runtime无I/O。
190. history request来自IndicatorRequirements。
191. required history bounded。
192. no hardcoded BTC in Runtime。
193. no hardcoded 15m in Runtime。
194. no hardcoded EMA fields in Runtime。
195. no giant indicator switch。
196. no giant untyped StrategyDefinition Map。
197. no dynamic script execution。
198. no Python service。
199. no Spring AI online dependency。
200. no TradingIntent。
201. no TradeEligibility。
202. no CapitalReservation。
203. no Order。
204. no Fill。
205. no ExecutionGateway。
206. no exchange order side effect。
207. no final PnL authority。
208. no Promotion Gate bypass。
209. no Backtest runner。
210. no Shadow runner。
211. no Experiment runner。
212. Determinism harness存在。
213. same frozen input repeated same logical indicator output。
214. same frozen input repeated same signal output。
215. same frozen input repeated same edge。
216. same frozen input repeated same Decision。
217. timezone change不影响。
218. locale change不影响。
219. component map insertion order不影响。
220. restart正确恢复signal baseline。
221. recovery edge suppression测试通过。
222. pure runtime unit tests通过。
223. formula tests通过。
224. edge matrix tests通过。
225. version/hash tests通过。
226. PostgreSQL persistence tests通过。
227. concurrency tests通过。
228. transactional event tests通过。
229. architecture tests通过。
230. Spring Modulith verify通过。
231. M0/M1/M2 regression通过。
232. `./mvnw verify`实际通过。
233.文档更新完成。
234. AGENTS更新完成。
235. PROJECT_STATUS更新完成。
236. WORK-QUEUE更新完成。
237. WORK-UNIT-LOG更新完成。
238. Risk Register更新完成。
239. Known Deviations显式。
240. QSP-15F requirements登记完成。
241.未运行项标NOT RUN。
242.无Q0 silent defer。
243. Completion Report生成。
244. Codex只标READY_FOR_REVIEW。
245. Codex不自行ACCEPTED。
246.下一步推荐M4。
247.不宣称真实交易已可用。
248.不宣称Champion已正式获批。
249.不宣称有Position/Capital authority。
250. M3可以独立证明 frozen input→deterministic decision。

---

# 501. Final Constraint

M3 必须把：

```text
Closed Kline
```

转换成：

```text
deterministic auditable StrategyDecision
```

但绝不能跨越到：

```text
Trading execution
```

正式主链必须：

```text
Closed Market Fact
→ Indicator
→ Signal
→ Signal Edge
→ Immutable Context
→ Pure Runtime
→ StrategyDecision
```

绝不：

```text
Closed Kline
→ if price > MA
→ submit Binance order
```

Indicator必须：

```text
market facts
→ derived values
```

绝不：

```text
Indicator
→ BUY
```

Signal必须：

```text
Indicator / Market facts
→ GREEN / RED / NEUTRAL
+ score
```

而Edge必须：

```text
previous signal
+ current signal
→ BUY_TRIGGER / SELL_CANDIDATE / NONE
```

并始终：

```text
first observation
→ NONE
```

```text
GREEN → GREEN
→ NONE
```

Recovery必须：

```text
rebuild historical state
```

但绝不能：

```text
historical RED→GREEN
→ fresh Live BUY
```

Strategy Runtime必须：

```text
immutable frozen inputs
→ pure calculation
→ deterministic logical result
```

绝不读取：

```text
DB
Redis
Binance
AI
clock
random
mutable configuration
```

StrategyVersion必须：

```text
Definition
+ ConfigSnapshot
+ ConfigHash
+ DefinitionHash
```

冻结后不可原地修改。

同时：

```text
StrategyVersion
≠ RuntimeRevision
```

每一次正式Evaluation都必须能回答：

```text
哪根Closed Kline？
哪个Strategy？
哪个StrategyVersion？
哪份ConfigSnapshot？
什么ConfigHash？
什么DefinitionHash？
什么RuntimeRevision？
哪些Indicator？
Indicator是否READY？
Signal是什么？
Signal前态是什么？
Edge是什么？
为什么BUY/SELL/HOLD/SKIP/NO_ACTION？
针对哪个Position？
```

StrategyDecision必须：

```text
strategy fact
```

而不是：

```text
execution fact
```

因此必须：

```text
BUY Decision
≠ Capital Reserved
≠ Order Created
≠ Exchange Accepted
≠ Position Opened
```

以及：

```text
SELL Decision
≠ Position Closed
≠ Asset Sold
```

必须始终成立：

```text
StrategyContext
= immutable complete decision-time input

IndicatorSnapshot
= deterministic derived market facts

SignalSnapshot
= current/previous signal state + score + components + edge

SignalEdge
= transition fact, not trade action

StrategyRuntime
= I/O-free deterministic decision core

StrategyVersion
= immutable strategy definition identity

StrategyConfigSnapshot
= immutable strategy config fact

RuntimeRevision
= exact implementation revision used for evaluation

StrategyEvaluationKey
= logical evaluation idempotency authority

StrategyDecision
= immutable auditable strategy-layer fact

M3
= deterministic strategy decision foundation reusable by Live/Paper/Backtest/Shadow/Experiment
```

只有当系统可以重复回答并证明：

```text
为什么第一根GREEN不能BUY_TRIGGER？
为什么GREEN持续10根只出现一次BUY edge？
为什么Recovery中的RED→GREEN不能成为Live trigger？
为什么Backtest Run A/B不能共享previous signal？
为什么同一个StrategyVersion在不同RuntimeRevision必须分别记录？
为什么Indicator不能查DB？
为什么Runtime不能调Clock？
为什么StrategyDecision不能创建Order？
为什么两个重复KlineClosedEvent不会创建两个BUY Decision？
为什么Trading未来拒绝BUY后不能回头把StrategyDecision改成SKIP？
为什么同一Frozen Input重复100次仍是同样的逻辑结果？
```

M3 才真正达到让 M4 Portfolio / Trading Core 安全建立金融 authority 的成熟度。
