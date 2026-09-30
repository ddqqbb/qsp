# QSP-04C Signal 与 Signal Edge v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `strategy`  
> **Capability**: Signal Engine / Signal State / Signal Edge  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.strategy`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的 Signal Engine、Signal State、Signal Score、Component Score、Evidence 以及 Signal Edge。

核心链路：

```text
Closed Market Fact
→ IndicatorSnapshot
→ Signal Engine
→ SignalSnapshot
→ Signal Edge
→ Strategy Runtime
```

本规格的关键目标是把：

```text
“当前信号是什么”
```

与：

```text
“信号刚刚发生了什么变化”
```

严格分离。

例如：

```text
GREEN → GREEN
```

表示信号仍为 GREEN，但不能不断产生新的 BUY_TRIGGER。

---

# 2. Fundamental Separation

必须区分：

```text
Indicator
Signal
Signal Edge
Strategy Decision
Trading Execution
```

示例：

```text
EMA_FAST > EMA_SLOW
RSI = 61
VolumeRatio = 1.4
```

属于指标事实。

经过 Signal Definition：

```text
SignalState = GREEN
SignalScore = 0.72
```

再与上一状态比较：

```text
NEUTRAL → GREEN
```

得到：

```text
BUY_TRIGGER
```

Strategy Runtime 才决定是否产生：

```text
BUY StrategyDecision
```

---

# 3. Scope

本规格包含：

```text
SignalState
SignalScore
ComponentScore
SignalDefinition
SignalRule
SignalEngine
SignalSnapshot
SignalState persistence
Signal Edge
Signal Edge scope
idempotency
warm-up behavior
evidence
determinism
tests
```

---

# 4. Non-Goals

本规格不实现：

```text
Order
Fill
Capital reservation
TradeEligibility
Profit calculation
Exchange execution
AI provider call
Strategy promotion
Backtest runner
```

---

# 5. SignalState

V1 统一状态：

```text
GREEN
RED
NEUTRAL
```

不要用：

```text
BUY
SELL
HOLD
```

作为 SignalState。

因为：

```text
Signal != StrategyDecision
```

---

# 6. Signal Semantics

初始概念：

```text
GREEN
= 市场/策略信号偏向进入或继续正向状态

RED
= 市场/策略信号偏向退出或负向状态

NEUTRAL
= 没有足够证据形成 GREEN/RED
```

具体含义由 StrategyVersion 的 SignalDefinition 决定。

不要把这些描述硬编码为某个 EMA 规则。

---

# 7. Signal Score

统一允许：

```text
SignalScore
```

建议规范范围：

```text
[-1, 1]
```

例如：

```text
-1   strongly RED
 0   neutral
+1   strongly GREEN
```

如果项目最终采用其他范围，必须统一且版本化。

V1 推荐固定：

```text
[-1, 1]
```

---

# 8. BigDecimal

Signal Score 使用：

```text
BigDecimal
```

禁止正式逻辑使用：

```text
double
float
```

---

# 9. Component Score

Signal 不应只保留最终分数。

必须允许：

```text
componentScores
```

例如：

```text
trend = 0.80
momentum = 0.55
volume = 0.40
buyPressure = 0.72
priceStructure = 0.30
```

---

# 10. Extensible Components

不要固定 Java 字段：

```java
trendScore;
momentumScore;
volumeScore;
buyPressureScore;
```

否则未来增加：

```text
volatility
marketStructure
candlestick
orderFlow
AIContext
```

必须改 DTO/DB/Runtime。

应使用稳定：

```text
ComponentKey
ComponentScore
```

或受控 Map-like 结构。

---

# 11. ComponentKey

推荐：

```text
ComponentKey
```

使用规范化字符串：

```text
trend
momentum
volume
buyPressure
priceStructure
```

StrategyVersion 定义自己使用哪些 Component。

---

# 12. ComponentScore Model

建议：

```text
ComponentScore
├── key
├── score
├── weight
├── weightedScore
├── status
└── evidence
```

但：

```text
weight
```

属于 SignalDefinition。

不要让 Calculator 自己决定策略权重。

---

# 13. Score Formula

概念：

```text
SignalScore
=
Σ(componentWeight × componentScore)
```

如果权重总和需要归一化：

```text
Σ weight = 1
```

则 StrategyVersion Validation 阶段检查。

不要在运行时悄悄修正非法权重。

---

# 14. Thresholds

例如：

```text
score >= greenThreshold
→ GREEN

score <= redThreshold
→ RED

otherwise
→ NEUTRAL
```

阈值属于：

```text
SignalDefinition
```

不是代码常量。

---

# 15. Threshold Validation

必须验证：

```text
-1 <= redThreshold
redThreshold < greenThreshold
greenThreshold <= 1
```

如果采用推荐范围。

非法 StrategyVersion 不允许激活。

---

# 16. SignalDefinition

建议：

```text
SignalDefinition
├── components
├── aggregation
├── greenThreshold
├── redThreshold
└── versioned rules
```

具体由 04D 作为 StrategyVersion 的不可变组成部分。

---

# 17. Component Definition

示例：

```text
trend:
  weight: 0.35
  rule:
    EMA_FAST > EMA_SLOW

momentum:
  weight: 0.25
  rule:
    RSI in configured range
```

这只是结构示例。

不要在 04C 把当前实验规则写死为永久规则。

---

# 18. Rule Boundary

Signal Rule 可以读取：

```text
IndicatorSnapshot
MarketSnapshot
```

必要时也可以读取明确允许的派生上下文。

它不读取：

```text
Order
Fill
Exchange account
available capital
```

这些不是市场 Signal。

---

# 19. Signal Engine

建议：

```java
public interface SignalEngine {

    SignalSnapshot evaluate(
        SignalContext context,
        SignalDefinition definition
    );
}
```

---

# 20. SignalContext

建议：

```text
SignalContext
├── strategyVersionId
├── symbol
├── interval
├── asOf
├── MarketSnapshot
└── IndicatorSnapshot
```

必要时未来扩展：

```text
OptionalAISnapshot
```

但 AI 必须是已经冻结的 Snapshot，而不是 Engine 在线调用。

---

# 21. Signal Engine Must Not

禁止：

```text
query PostgreSQL
query Redis
call Binance
call AI provider
submit order
mutate Position
read Instant.now()
```

Signal Engine 应保持确定性。

---

# 22. Required Indicator Readiness

如果 SignalDefinition 依赖：

```text
trend.fast
trend.slow
momentum.rsi
```

其中 required Indicator 未 READY：

```text
SignalSnapshot.status = NOT_READY
```

不能用缺失指标默认：

```text
score = 0
```

继续产生 NEUTRAL。

---

# 23. NOT_READY vs NEUTRAL

这是关键区别。

```text
NEUTRAL
```

表示：

> 输入完整，Signal 正常计算，但没有达到 GREEN/RED。

```text
NOT_READY
```

表示：

> 无法完成正式 Signal 计算。

不能混淆。

---

# 24. SignalCalculationStatus

建议：

```text
READY
NOT_READY
FAILED
```

当 status != READY 时：

```text
signalState
```

可以为空或使用明确 Optional。

不要伪造 NEUTRAL。

---

# 25. SignalSnapshot

建议：

```text
SignalSnapshot
├── strategyVersionId
├── symbol
├── interval
├── asOfKlineOpenTime
├── status
├── signalState
├── previousSignalState
├── signalScore
├── componentScores
├── signalEdge
├── evidence
├── definitionHash
└── calculatedAt
```

---

# 26. Current vs Previous State

`signalState`：

```text
本次 Closed Kline 的信号状态
```

`previousSignalState`：

```text
同一 Signal State Scope 中上一根已接受评估的状态
```

---

# 27. Signal State Scope

状态至少按：

```text
strategyVersionId
+ symbol
+ interval
```

隔离。

不要只按：

```text
symbol
```

保存 previous signal。

---

# 28. Execution Mode Isolation

为了：

```text
LIVE
PAPER
SHADOW
BACKTEST
EXPERIMENT
```

不互相污染状态，运行态 Signal State 还必须考虑 execution/run scope。

推荐逻辑 Key：

```text
SignalStateScope
├── strategyVersionId
├── symbol
├── interval
├── executionMode
└── runId when applicable
```

---

# 29. Why Run Scope Matters

Backtest Run A 与 Backtest Run B：

```text
same StrategyVersion
same symbol
same interval
```

也不能共享 previous signal。

因此：

```text
runId
```

在 Backtest/Experiment/Shadow virtual run 中必须隔离。

Live/Paper 可使用稳定 runtime scope。

---

# 30. Signal Edge

V1 至少：

```text
BUY_TRIGGER
SELL_CANDIDATE
NONE
```

不要命名：

```text
BUY
SELL
```

因为 Edge 仍不是交易 Decision。

---

# 31. Edge Rules

初始规则：

```text
RED     → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER

GREEN   → RED   = SELL_CANDIDATE

GREEN   → GREEN = NONE
RED     → RED   = NONE
NEUTRAL → NEUTRAL = NONE
```

---

# 32. Other Transitions

建议 V1：

```text
GREEN → NEUTRAL = NONE
RED → NEUTRAL = NONE
NEUTRAL → RED = NONE
```

除非 StrategyVersion 明确扩展。

不要未经设计把：

```text
GREEN → NEUTRAL
```

当 SELL。

---

# 33. Initial State

第一次 Signal 计算没有 previous state。

推荐：

```text
previousSignalState = UNKNOWN / absent
```

首次：

```text
UNKNOWN → GREEN
```

是否触发 BUY 是必须明确的策略。

V1 安全默认：

```text
no edge on first observation
```

原因：

启动系统时当前已经 GREEN，不代表“刚刚转绿”。

---

# 34. Startup Edge Safety

如果启动时直接：

```text
current = GREEN
```

并当作 BUY_TRIGGER，会产生启动即追单风险。

因此 V1：

```text
first accepted signal
→ establish baseline state
→ SignalEdge.NONE
```

后续真实状态转换才产生 Edge。

---

# 35. Recovery Edge Safety

Recovery 历史 Kline 可以用于：

```text
rebuild signal state
```

但不能把历史 Edge 当作新的 Live Trading Trigger。

因此必须区分：

```text
state reconstruction
```

与：

```text
live edge emission
```

---

# 36. Recovery State Rebuild

Market 03E 补回历史 Kline 后，如果 Strategy/Indicator 需要恢复 Signal previous state：

可以按时间顺序：

```text
recompute indicators
→ recompute signals
→ advance signal state
```

但使用：

```text
RECOVERY / state-only mode
```

最终只建立最新 baseline。

---

# 37. No Historical BUY Burst

例如恢复三根：

```text
RED
GREEN
RED
GREEN
```

不能恢复后产生两个新的 Live：

```text
BUY_TRIGGER
```

它们是历史 Edge。

---

# 38. Edge Detector

建议独立：

```java
public interface SignalEdgeDetector {

    SignalEdge detect(
        Optional<SignalState> previous,
        SignalState current,
        SignalEdgePolicy policy
    );
}
```

它应是纯函数。

---

# 39. Edge Policy

V1 默认规则可以作为：

```text
SignalEdgePolicy
```

后续 StrategyVersion 若研究出不同 Edge 语义，可版本化。

但不要让每个策略复制一套散乱 `if`。

---

# 40. Edge Detector Determinism

给定：

```text
previous
current
policy
```

必须总是返回相同 Edge。

无 I/O。

---

# 41. Signal State Store

Application 层需要：

```text
SignalStateStore
```

用于正式 Live/Paper 状态。

接口概念：

```text
load(scope)
advance(scope, asOf, newState)
```

具体 PostgreSQL/Redis 策略由审计和恢复需求决定。

---

# 42. Source of Truth

如果 Signal State 直接影响 Live Edge，不能只存在不可恢复的进程内存。

V1 推荐：

```text
PostgreSQL durable state / snapshot
```

作为可恢复依据。

Redis 可做 Cache。

---

# 43. Atomic Advance

必须防止：

```text
same Closed Kline
```

重复推进 Signal State 两次。

`advance` 必须携带：

```text
asOfKlineOpenTime
```

并原子检查：

```text
new asOf > last accepted asOf
```

或同 asOf 幂等。

---

# 44. Duplicate Evaluation

同一个：

```text
strategyVersion
symbol
interval
mode/run
asOf
```

重复调用 Signal Pipeline：

必须得到：

```text
same persisted SignalSnapshot
no new edge side effect
```

---

# 45. Out-of-Order Signal

如果状态已经推进到：

```text
12:45
```

又收到：

```text
12:30
```

Live State Store 不得倒退。

返回：

```text
STALE_SIGNAL_EVALUATION
```

Recovery/Backtest 使用自己的顺序 scope。

---

# 46. Signal Evaluation Key

建议：

```text
SignalEvaluationKey
=
strategyVersionId
+ symbol
+ interval
+ asOfKlineOpenTime
+ executionMode
+ runScope
```

---

# 47. Snapshot Persistence

建议正式 Evaluation 保存 SignalSnapshot 或足够完整的等价事实：

```text
state
previous state
score
components
edge
definition hash
evidence
asOf
```

这样 Decision 可以被解释。

---

# 48. Signal Definition Hash

规范化 SignalDefinition 后生成稳定：

```text
definitionHash
```

用于：

```text
audit
replay
cache
```

同一个 StrategyVersion 的 immutable SignalDefinition 理论上 Hash 固定。

---

# 49. Component Rule Abstraction

不要建立一个巨大：

```java
SignalEngine {
    if EMA...
    if RSI...
    if volume...
}
```

建议：

```text
SignalComponentEvaluator
```

每个 Component 根据 Definition 读取 Indicator values，输出 ComponentScore。

---

# 50. Generic Rule DSL

V1 不要构建复杂：

```text
user programmable DSL
expression compiler
scripting language
```

优先实现有限、明确、可测试的 Rule/Component 类型。

等真实策略研究需要后再扩展。

---

# 51. Initial Component Families

可以支持：

```text
trend
momentum
volume
buyPressure
priceStructure
```

但这些是默认研究组件，不是永久固定字段。

---

# 52. Trend Component

可以读取：

```text
EMA fast/slow
price vs moving average
```

但具体规则来自 Definition。

例如：

```text
fast > slow
```

只是某个策略版本的规则。

---

# 53. Momentum Component

可以读取：

```text
RSI
MACD
price change
```

但不写死：

```text
RSI > 50 = GREEN
```

参数和评分函数版本化。

---

# 54. Volume Component

可以读取：

```text
VolumeRatio
VolumeMA
```

输出标准化 ComponentScore。

---

# 55. Buy Pressure Component

可以读取：

```text
TakerBuyRatio
```

未来可替换成更复杂的买盘压力指标。

Signal Engine 不依赖 Binance raw fields。

---

# 56. Price Structure Component

可以读取：

```text
RecentHigh
RecentLow
PriceChange
```

未来可扩展：

```text
breakout
support/resistance
market structure
```

---

# 57. Component Score Range

推荐所有 ComponentScore 统一：

```text
[-1, 1]
```

这样权重聚合容易解释。

Component Evaluator 必须验证输出范围。

---

# 58. Clamp Policy

不要自动：

```text
score 1.4 → clamp to 1
```

掩盖算法错误。

除非 SignalDefinition 明确某种 normalization。

默认越界：

```text
FAILED / INVALID_COMPONENT_SCORE
```

---

# 59. Weight

Weight 使用：

```text
BigDecimal
```

推荐：

```text
0 <= weight <= 1
```

若允许负权重必须显式设计。

V1 默认非负。

---

# 60. Missing Optional Component

如果未来支持 optional Component：

必须明确 aggregation 是否：

```text
renormalize remaining weights
```

V1 推荐 required components 全部 READY 才产生正式 Signal。

避免隐藏重归一化。

---

# 61. Evidence

SignalSnapshot Evidence 应至少能解释：

```text
why score was produced
which indicators participated
which component scores participated
which thresholds produced state
```

---

# 62. Example Evidence

概念：

```json
{
  "score": "0.72",
  "greenThreshold": "0.60",
  "redThreshold": "-0.60",
  "components": {
    "trend": {
      "score": "0.80",
      "weight": "0.40"
    },
    "momentum": {
      "score": "0.60",
      "weight": "0.30"
    }
  }
}
```

不要把 Evidence 做成无法查询的长自然语言。

---

# 63. Indicator References

Evidence 可以引用：

```text
indicator alias
indicator key
indicator value
```

这样 UI/Research 能追踪：

```text
Indicator → Component → Signal → Decision
```

---

# 64. No Position Data in Signal

Signal 是市场/策略信号。

不要因为：

```text
Position A currently profitable
```

就改变 SignalState。

Position 盈亏属于 Strategy Runtime Exit Decision。

这样同一个 Signal 可被多个独立 Position 共享。

---

# 65. No Capital Data in Signal

同样：

```text
availableCapital = 0
```

不能把 GREEN 改成 NEUTRAL。

正确链：

```text
Signal = GREEN
BUY_TRIGGER exists
StrategyDecision candidate
TradeEligibility = NO_AVAILABLE_CAPITAL
```

保留真实研究数据。

---

# 66. Why This Matters

如果 Signal 被资金状态污染：

Research 会错误得出：

```text
“市场当时没有买入信号”
```

实际只是：

```text
“当时没有资金”
```

必须保持原因分层。

---

# 67. AI Context

未来 AI 可以提供：

```text
AISnapshot
```

作为一个显式 Signal Component 输入。

但必须记录：

```text
provider
model
modelVersion
promptVersion
inputHash
output
```

并作为不可变 Snapshot。

V1 不要求启用。

---

# 68. No Online AI Call

Signal Engine 禁止：

```text
signal calculation
→ HTTP call to LLM
```

否则：

```text
Backtest
Replay
Determinism
```

都会被破坏。

---

# 69. Time

Signal 计算使用：

```text
asOf Market Time
```

`calculatedAt` 只作为 Processing Metadata。

禁止用：

```text
LocalDateTime.now()
```

影响 Signal State。

---

# 70. Precision

Signal Score、Weight、Threshold：

```text
BigDecimal
```

统一 MathContext。

不要因为 UI 显示两位小数就只保存两位。

---

# 71. State Comparison

Threshold 判断：

```text
compareTo
```

明确边界：

```text
score == greenThreshold
→ GREEN

score == redThreshold
→ RED
```

并写测试。

---

# 72. Hysteresis

未来可能需要：

```text
enterGreenThreshold
exitGreenThreshold
```

避免信号在边界抖动。

V1 不提前实现复杂 hysteresis，除非当前策略明确需要。

SignalDefinition 模型应允许未来扩展。

---

# 73. Signal Chatter

如果分数：

```text
0.59
0.61
0.59
0.61
```

可能频繁产生 Edge。

V1 先通过：

```text
Closed 15m
threshold definition
```

观察。

不要未经实验擅自加 debounce。

后续可通过 StrategyVersion 增加确认 bars / hysteresis。

---

# 74. Confirmation Bars

未来可能：

```text
GREEN must persist N bars
```

才形成状态。

V1 不默认实现。

若加入必须属于：

```text
SignalDefinition
```

并纳入 Replay state。

---

# 75. Determinism

给定：

```text
same MarketSnapshot
same IndicatorSnapshot
same SignalDefinition
same previous SignalState
```

必须产生相同：

```text
SignalScore
SignalState
SignalEdge
Evidence
```

---

# 76. State Mutation Boundary

纯：

```text
SignalEngine
```

不直接修改持久状态。

Application orchestration：

```text
load previous
→ calculate
→ atomically persist/advance
```

保持计算与状态 I/O 分离。

---

# 77. Application Use Case

建议：

```text
EvaluateSignalUseCase
```

流程：

```text
receive strategy evaluation trigger
→ resolve StrategyVersion
→ load/build IndicatorSnapshot
→ load previous Signal State
→ call SignalEngine
→ detect Edge
→ persist SignalSnapshot/state
→ return snapshot
```

---

# 78. Transaction Boundary

对于 Live/Paper durable state：

```text
load current state
→ calculate next
→ atomic advance
```

需要防止并发同一 scope。

可用：

```text
unique key
optimistic version
conditional update
row lock
```

具体 Persistence 在实现时选择。

---

# 79. Signal State Table

如果落 PostgreSQL，建议逻辑表：

```text
signal_state
```

字段概念：

```text
scope key
last_as_of
current_state
version
updated_at
```

SignalSnapshot 历史可另表：

```text
signal_snapshot
```

不要把“当前状态”和“全部历史”混成一个不断 UPDATE 的审计表。

---

# 80. Persistence Ownership

这些表属于：

```text
strategy
```

其他模块不能直接更新。

Trading 只消费公开：

```text
SignalSnapshot / StrategyDecision
```

---

# 81. Unit Tests: State

至少：

```text
score above green threshold → GREEN
score below red threshold → RED
between thresholds → NEUTRAL
threshold equality
not-ready indicator → signal NOT_READY
invalid component score → FAILED
```

---

# 82. Unit Tests: Edge Matrix

完整测试：

```text
UNKNOWN → GREEN = NONE
UNKNOWN → RED = NONE
UNKNOWN → NEUTRAL = NONE

RED → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER
GREEN → RED = SELL_CANDIDATE

GREEN → GREEN = NONE
RED → RED = NONE
NEUTRAL → NEUTRAL = NONE
GREEN → NEUTRAL = NONE
RED → NEUTRAL = NONE
NEUTRAL → RED = NONE
```

---

# 83. Unit Tests: Determinism

相同输入重复计算：

```text
same score
same state
same components
same evidence
same edge
```

---

# 84. Scope Isolation Test

验证：

```text
Strategy V1 LIVE
Strategy V1 SHADOW
Strategy V2 LIVE
Backtest Run A
Backtest Run B
```

previous state 互不污染。

---

# 85. Duplicate Evaluation Test

同一：

```text
SignalEvaluationKey
```

重复处理。

断言：

```text
one logical snapshot
one state advancement
no duplicate BUY_TRIGGER side effect
```

---

# 86. Out-of-Order Test

状态已：

```text
12:45 GREEN
```

再处理：

```text
12:30 RED
```

Live scope：

```text
state remains 12:45 GREEN
stale evaluation rejected/ignored with reason
```

---

# 87. Recovery Test

历史恢复：

```text
RED → GREEN → RED
```

可以重建最终：

```text
RED
```

但：

```text
no live BUY/SELL edge emitted
```

---

# 88. Startup Baseline Test

第一次观察：

```text
GREEN
```

结果：

```text
state = GREEN
edge = NONE
```

避免启动追单。

---

# 89. Integration With Runtime

测试：

```text
previous = RED
current = GREEN
→ BUY_TRIGGER
→ Strategy Runtime
→ BUY Decision candidate
```

以及：

```text
previous = GREEN
current = GREEN
→ NONE
→ no repeated BUY
```

---

# 90. Evidence Test

验证 Snapshot Evidence 至少包含：

```text
score
thresholds
component contribution
indicator references
```

并且可以 JSON serialization round-trip。

---

# 91. Observability

建议：

```text
qsp.strategy.signal.evaluations
qsp.strategy.signal.states
qsp.strategy.signal.edges
qsp.strategy.signal.not_ready
qsp.strategy.signal.failures
qsp.strategy.signal.duration
qsp.strategy.signal.stale_evaluations
```

Tags 只使用低基数：

```text
state
edge
result
executionMode
```

不要把：

```text
strategyVersionId
runId
```

默认作为 metric tag。

---

# 92. Structured Logging

正式 Edge 可以 INFO：

```text
strategyVersionId
symbol
interval
asOf
previousState
currentState
signalScore
signalEdge
executionMode
evaluation correlation id
```

每个普通 NONE Signal 不必大量 INFO。

---

# 93. Implementation Tasks

## Task 1 — Define Signal Domain

实现：

```text
SignalState
SignalCalculationStatus
SignalScore
ComponentKey
ComponentScore
SignalEdge
SignalSnapshot
```

## Task 2 — Define Signal Definition

支持：

```text
components
weights
thresholds
aggregation
```

并提供 Validation。

## Task 3 — Implement Component Evaluation

使用 IndicatorSnapshot 产生标准化 ComponentScore。

## Task 4 — Implement Signal Engine

完成：

```text
components
→ weighted score
→ SignalState
```

## Task 5 — Implement Edge Detector

完成 V1 Transition Matrix。

## Task 6 — Implement Scope Model

支持：

```text
strategyVersion
symbol
interval
executionMode
run scope
```

隔离。

## Task 7 — Implement State Store

保证：

```text
durable
idempotent
monotonic asOf
```

## Task 8 — Implement Recovery/Baseline Semantics

首次状态和历史恢复不产生新的 Live Edge。

## Task 9 — Integrate Indicator Engine

Required Indicator 未 Ready：

```text
Signal NOT_READY
```

## Task 10 — Add Tests

覆盖：

```text
score
state
edge matrix
scope
idempotency
out-of-order
recovery
runtime integration
```

---

# 94. Acceptance Criteria

完成本规格后必须满足：

1. Signal 与 Indicator 明确分离。
2. Signal 与 StrategyDecision 明确分离。
3. SignalState 使用 GREEN/RED/NEUTRAL。
4. Signal Score 使用 BigDecimal。
5. Signal Score 范围统一。
6. Component Score 可扩展。
7. 不把组件固定为永久 Java 字段。
8. Weight 属于 SignalDefinition。
9. Threshold 属于 SignalDefinition。
10. Signal Engine 不访问数据库。
11. Signal Engine 不访问 Redis。
12. Signal Engine 不访问 Binance。
13. Signal Engine 不调用 AI Provider。
14. Signal Engine 不下单。
15. Required Indicator NOT_READY 时 Signal 不伪装 NEUTRAL。
16. SignalSnapshot 区分 READY/NOT_READY/FAILED。
17. Snapshot 保存 current/previous state。
18. Signal State 至少按 strategyVersion/symbol/interval 隔离。
19. 不同 execution mode/run state 不互相污染。
20. RED→GREEN = BUY_TRIGGER。
21. NEUTRAL→GREEN = BUY_TRIGGER。
22. GREEN→RED = SELL_CANDIDATE。
23. GREEN→GREEN 不重复 BUY。
24. 首次 UNKNOWN→GREEN 默认不产生 BUY_TRIGGER。
25. Recovery 历史 Edge 不作为 Live Trigger。
26. Signal Edge 使用纯 Detector。
27. Edge 不命名为 Order BUY/SELL。
28. Signal 不读取 Position 盈亏。
29. Signal 不读取 availableCapital。
30. 无资金不会改变真实 SignalState。
31. Signal Evidence 可结构化解释。
32. Evidence 可以关联 Indicator。
33. Threshold equality 有固定语义。
34. Component 越界不被静默 clamp。
35. Signal State Store 可恢复。
36. State advance 对同 asOf 幂等。
37. Live State 不允许 out-of-order 倒退。
38. SignalEvaluationKey 稳定。
39. 同输入产生同 Signal 结果。
40. Edge Matrix Unit Test 完整通过。
41. Startup Baseline Test 通过。
42. Recovery No-Live-Edge Test 通过。
43. Scope Isolation Test 通过。
44. Duplicate Evaluation Test 通过。
45. Runtime Integration Test 证明 GREEN→GREEN 不重复 BUY。
46. Spring Modulith Architecture Test 继续通过。
47. `mvn test` / `mvn verify` 通过。

---

# 95. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Signal model:
- ...

Signal definition:
- ...

Component scoring:
- ...

Signal state:
- ...

Signal edge matrix:
- ...

State scope / persistence:
- ...

Recovery behavior:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-04D:
- immutable StrategyVersion / ConfigSnapshot persistence

Deferred to QSP-04E:
- StrategyDecision persistence / event / full audit chain

Deferred to QSP-05:
- TradingIntent
- TradeEligibility
- Position / PnL / execution

TODO:
- ...

Blockers:
- ...
```

---

# 96. Final Constraint

Signal 系统必须保持这条语义链：

```text
Indicator says what the market-derived facts are
        ↓
Signal says how the strategy interprets those facts now
        ↓
Signal Edge says what changed
        ↓
Strategy Runtime decides what action candidate exists
        ↓
Trading decides whether that action may execute
```

尤其必须保证：

```text
GREEN ≠ BUY every candle
RED ≠ sell all positions
BUY_TRIGGER ≠ Order
SELL_CANDIDATE ≠ Exchange Sell
```

Signal Edge 的存在就是为了防止：

```text
GREEN
GREEN
GREEN
GREEN
```

在每根 15m Candle 上重复开仓。

同时，启动与 Recovery 必须先建立 Signal baseline，而不是把历史状态误认为“刚刚发生的新交易机会”。

这是 QSP 从“指标脚本”走向可审计、可回放策略平台的重要边界。
