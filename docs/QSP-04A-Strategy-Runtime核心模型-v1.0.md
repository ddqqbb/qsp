# QSP-04A Strategy Runtime 核心模型 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `strategy`  
> **Capability**: Strategy Runtime Core  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.strategy`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`

---

# 1. Objective

本文件定义 QSP 最核心的 Strategy Runtime。

Strategy Runtime 必须成为以下运行模式共享的同一套确定性决策核心：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

目标不是实现某一个 BTC 策略，而是建立一个能够承载未来策略研究和演化的稳定运行框架。

核心调用形态：

```java
StrategyDecision evaluate(
    StrategyContext context,
    StrategyVersion strategyVersion
);
```

同样的：

```text
StrategyContext
StrategyVersion
Runtime Code Revision
```

必须产生同样的 Strategy Decision。

---

# 2. Fundamental Principle

Strategy Runtime 是：

> 纯粹的策略决策计算核心。

它读取已经准备好的：

```text
Market facts
Indicators
Signals
Positions
Portfolio
Strategy configuration
Optional AI snapshot
Time context
Execution mode
```

然后输出：

```text
StrategyDecision
```

它不负责执行交易。

---

# 3. Runtime Must Not

Strategy Runtime 内部禁止：

```text
access Binance
access PostgreSQL
access Redis
call REST API
call WebSocket
call AI provider
submit order
send SSE
read environment variables
read mutable Spring configuration
call Instant.now()
generate uncontrolled random values
```

Runtime 不应该依赖外部世界才能完成一次 `evaluate()`。

---

# 4. Why Runtime First

如果 Live、Paper、Backtest 各自写一套策略：

```text
LiveStrategyService
PaperStrategyService
BacktestStrategyService
```

最终一定产生：

```text
backtest says profitable
live executes different logic
```

因此必须：

```text
same runtime
different input/output adapters
```

---

# 5. Runtime Architecture

目标链：

```text
Closed Kline
    ↓
Indicator Engine
    ↓
Signal Engine
    ↓
Signal Edge
    ↓
StrategyContext Builder
    ↓
Strategy Runtime
    ↓
StrategyDecision
    ↓
TradingIntent
    ↓
TradeEligibility
    ↓
Execution
```

本规格只负责：

```text
StrategyContext
→ Strategy Runtime
→ StrategyDecision
```

---

# 6. Module Boundary

`strategy` 模块拥有：

```text
Strategy Runtime
Strategy Context
Strategy Decision
Strategy Version contracts
Strategy evaluation orchestration
```

但不拥有：

```text
Order
Fill
Exchange execution
Account balance
Market transport
```

---

# 7. Suggested Package Structure

```text
com.qsp.strategy/
├── api/
├── application/
├── domain/
│   ├── runtime/
│   ├── decision/
│   ├── context/
│   └── version/
└── internal/
```

不要机械照搬目录，如果现有结构已有合理组织，应保持一致。

---

# 8. Runtime Interface

建议核心接口：

```java
public interface StrategyRuntime {

    StrategyDecision evaluate(
        StrategyContext context,
        StrategyVersion strategyVersion
    );
}
```

可以有默认实现：

```text
DefaultStrategyRuntime
```

但不要建立：

```text
BinanceStrategyRuntime
BacktestStrategyRuntime
LiveStrategyRuntime
```

---

# 9. ExecutionMode

定义：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

`ExecutionMode` 是 Context 的运行环境事实。

Runtime 可以根据 Mode 应用明确、版本化的安全策略，但不能因此拥有五套核心算法。

---

# 10. Mode Independence

相同策略规则原则上不应出现：

```java
if (mode == BACKTEST) {
    return BUY;
}
if (mode == LIVE) {
    return HOLD;
}
```

这种人为差异。

如果某项能力仅某 Mode 可用，应通过：

```text
Context capability
Policy
StrategyVersion
```

显式表达。

---

# 11. StrategyContext

核心输入：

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

所有内容在一次 evaluate 中必须视为不可变。

---

# 12. Context Immutability

StrategyContext 构建完成后：

```text
immutable
```

Runtime 不得：

```text
context.getPositions().add(...)
context.getConfig().set(...)
```

集合使用：

```text
immutable copy
```

避免评估过程中被其他线程修改。

---

# 13. MarketSnapshot

来自 Market Public API。

必须代表明确：

```text
symbol
interval
asOf
latest closed market fact
```

Runtime 不读取 Market Repository。

---

# 14. IndicatorSnapshot

由后续 Indicator Engine 产生。

概念：

```text
IndicatorSnapshot
├── strategyVersionId
├── symbol
├── interval
├── asOf
├── values
└── readiness
```

Runtime 不自己从数据库 Kline 重新计算指标。

---

# 15. SignalSnapshot

由 Signal Engine 产生。

至少：

```text
signalState
previousSignalState
signalScore
componentScores
evidence
generatedAt
```

Signal 细节由 04C 定义。

---

# 16. PositionContexts

Runtime 需要知道当前策略可管理的独立 Position。

不是：

```text
BTC aggregate exchange balance
```

而是：

```text
Position A
Position B
Position C
```

每个 Position 独立评估退出。

---

# 17. PositionContext

在 Strategy Runtime 中使用只读 Snapshot，而不是 Trading Aggregate 本体。

建议包含后续决策所需最小字段：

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

具体模型在 05B 固化。

---

# 18. PortfolioContext

只读表达：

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

Runtime 可以利用 Portfolio Context 做策略层判断。

但最终：

```text
capital available?
position limit?
exchange filter?
```

仍由 TradeEligibility 再验证。

---

# 19. StrategyConfigSnapshot

Runtime 不读取动态配置中心。

输入必须是：

```text
immutable StrategyConfigSnapshot
```

它对应某个 StrategyVersion 的确定配置。

后续 04D 定义版本与 Snapshot。

---

# 20. OptionalAISnapshot

AI 不是 Runtime 内的在线依赖。

如果某个未来策略允许 AI 信息参与：

```text
AI call
→ immutable AISnapshot
→ StrategyContext
→ Runtime
```

而不是：

```text
Runtime
→ call LLM
```

这样 Replay 不需要重新调用非确定性模型。

---

# 21. TimeContext

Runtime 不调用：

```java
Instant.now()
```

需要时间信息时，从：

```text
TimeContext
```

读取。

建议：

```text
marketTime
evaluationTime
```

必要时还可以有：

```text
session/holding duration derived values
```

---

# 22. Market Time vs Evaluation Time

必须区分：

```text
marketTime
= 当前策略评估对应的市场时间

evaluationTime
= QSP 执行该次评估的处理时间
```

Backtest 中：

```text
marketTime
```

来自 Replay Clock。

Live 中来自当前 Closed Kline progression。

---

# 23. Evaluation Identity

每次正式评估必须有稳定幂等 Key：

```text
strategyVersionId
+ symbol
+ interval
+ klineOpenTime
+ executionMode
```

建议：

```text
StrategyEvaluationKey
```

不要使用随机 UUID 作为唯一幂等依据。

---

# 24. StrategyEvaluationId

每次已接受评估记录仍可有：

```text
UUID strategyEvaluationId
```

用于审计关联。

但：

```text
EvaluationKey
```

用于防止同一逻辑评估重复执行。

---

# 25. Closed Kline Driven

V1 正式策略由：

```text
KlineClosedEvent
```

驱动。

只有：

```text
Market READY
new accepted Closed Kline
```

才进入正式 Live evaluation pipeline。

OPEN Candle 不进入正式生产决策。

---

# 26. Context Builder

建议 Application 层：

```text
StrategyContextBuilder
```

职责：

```text
load MarketSnapshot
load IndicatorSnapshot
load SignalSnapshot
load PositionContexts
load PortfolioContext
resolve StrategyConfigSnapshot
build TimeContext
```

Runtime 本身不加载这些数据。

---

# 27. Context Builder Is Outside Runtime

这条边界必须保持：

```text
I/O
→ Context Builder
→ immutable Context
→ pure Runtime
```

否则 Backtest 无法可靠复用。

---

# 28. Runtime Output

输出：

```text
StrategyDecision
```

允许：

```text
BUY
SELL
HOLD
SKIP
NO_ACTION
```

---

# 29. Decision Semantics

## BUY

策略认为当前存在开仓意图候选。

不代表订单一定可以执行。

## SELL

策略认为某个明确 Position 满足退出策略候选。

不代表 Exchange 已卖出。

## HOLD

明确判断继续持有某 Position。

## SKIP

本次评估因前置条件不满足而跳过。

例如：

```text
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
```

## NO_ACTION

评估正常完成，但当前没有需要产生的交易动作。

---

# 30. HOLD vs NO_ACTION

二者不能混淆。

```text
HOLD
```

通常针对：

```text
existing Position
```

表达明确继续持有。

```text
NO_ACTION
```

表示当前策略评估没有交易动作。

例如无 Position 且没有 BUY trigger：

```text
NO_ACTION
```

---

# 31. SKIP vs NO_ACTION

```text
SKIP
```

表示：

> 本次策略评估无法正常执行完整决策。

例如：

```text
indicator not ready
invalid context
```

而：

```text
NO_ACTION
```

表示：

> 正常评估完成，只是没有动作。

这对 Research 数据非常重要。

---

# 32. Decision Target

SELL/HOLD 必须明确：

```text
targetPositionId
```

BUY 通常：

```text
targetPositionId = null
```

因为它是新建 Position 候选。

禁止：

```text
SELL BTC
```

这种无法知道卖哪个独立 Position 的模糊 Decision。

---

# 33. Multiple Position Decisions

一次 Closed Kline 可能：

```text
BUY candidate
+
Position A HOLD
+
Position B SELL
+
Position C HOLD
```

因此需要明确设计：

```text
StrategyEvaluationResult
```

包含多个：

```text
StrategyDecision
```

而不是强迫一次 evaluate 只能返回一个动作。

推荐核心接口最终形态：

```java
StrategyEvaluationResult evaluate(
    StrategyContext context,
    StrategyVersion strategyVersion
);
```

其中：

```text
StrategyEvaluationResult
├── evaluationKey
├── decisions[]
└── metadata
```

---

# 34. Interface Decision

若现有基线已写：

```java
StrategyDecision evaluate(...)
```

本规格允许正式优化为：

```java
StrategyEvaluationResult evaluate(...)
```

原因是独立 Position 模型天然允许同一市场时点对多个 Position 产生不同 Decision。

不要为了保持旧草案签名而损失正确领域表达。

---

# 35. One BUY Candidate Per Evaluation

V1 默认一次：

```text
strategyVersion + symbol + interval + closed kline
```

最多产生一个新 BUY Decision。

是否最终开仓由：

```text
TradeEligibility
```

决定。

不要在 Runtime 一次 Signal Edge 生成 10 个 BUY。

---

# 36. Independent SELL Decisions

SELL 必须逐 Position 评估。

例如：

```text
SELL_CANDIDATE
Position A profit 1.5% → SELL
Position B profit 0.4% → HOLD
Position C deep hold → HOLD
```

不得：

```text
RED → sell all BTC
```

---

# 37. Signal Edge Input

Runtime 使用已经确定的：

```text
Signal Edge
```

而不是简单：

```text
signalState == GREEN → BUY
```

V1：

```text
RED → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER
GREEN → RED = SELL_CANDIDATE
GREEN → GREEN = no retrigger
```

Signal Edge 由 04C 计算。

---

# 38. BUY_TRIGGER Is Not BUY Order

Runtime 可以将：

```text
BUY_TRIGGER
```

转化为：

```text
BUY StrategyDecision
```

但后续仍需：

```text
TradingIntent
TradeEligibility
ExecutionRequest
```

因此：

```text
BUY Decision != Order
```

---

# 39. SELL_CANDIDATE Is Not Automatic Sell

SELL_CANDIDATE 后还要检查：

```text
exit mode
profit eligibility
position state
```

这些策略退出规则可以在 Runtime/Exit Policy 中计算。

最终 Exchange sellability 仍由 TradeEligibility 检查。

---

# 40. Exit Policy Abstraction

建议 Strategy Runtime 使用：

```text
ExitPolicy
```

例如：

```text
FixedProfitExitPolicy
SignalAndProfitExitPolicy
TrailingProfitExitPolicy
```

不要把三种模式塞进一个 500 行 `if/else`。

---

# 41. Mode A

Fixed Profit：

```text
net profit rate >= target
→ SELL candidate
```

不要求 SELL Signal。

具体 Profit 模型在 05F 固化。

---

# 42. Mode B

Signal + Profit：

```text
SELL_CANDIDATE
AND
net profit rate >= minProfitRate
→ SELL
```

这是早期实验默认模式。

`minProfitRate ≈ 1%` 只是初始配置，不是代码常量。

---

# 43. Mode C

Trailing Profit Protection：

```text
profit reached activation threshold
→ track peak
→ drawdown from peak exceeds configured threshold
→ SELL
```

具体算法和 PnL 输入在 05F 固化。

Runtime 只通过稳定 ExitPolicy 接口使用。

---

# 44. Deep Hold

亏损 Position 可以：

```text
HOLD
DEEP_HOLD
```

而不是默认止损。

但：

```text
DEEP_HOLD
```

是 Position State / Policy Result，不意味着永远不可卖。

未来信号和退出规则仍可以重新评估。

---

# 45. No Forced Stop Loss

V1 不强制：

```text
price down X% → SELL
```

未来可以增加：

```text
StopLossExitPolicy
```

而不修改 Runtime 核心接口。

---

# 46. Runtime Preconditions

Runtime 开始评估前至少验证：

```text
context != null
strategyVersion != null
symbol/interval consistent
snapshot times consistent
strategyVersion enabled for evaluation
required indicators present
signal snapshot compatible
```

不满足时返回：

```text
SKIP
```

或明确 domain exception，取决于错误性质。

---

# 47. Invalid Context vs Not Ready

区分：

```text
INVALID_CONTEXT
```

与：

```text
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
```

前者通常是程序/数据 Contract 问题。

后两者是可预期运行状态。

---

# 48. Reason Codes

StrategyDecision 必须有结构化 Reason Code。

至少预留：

```text
BUY_SIGNAL_EDGE
SELL_SIGNAL_EDGE
NO_SIGNAL_EDGE
INDICATOR_NOT_READY
MARKET_DATA_NOT_READY
STRATEGY_DISABLED
INVALID_CONTEXT
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
PROFIT_NOT_ELIGIBLE
PROFIT_TARGET_REACHED
TRAILING_STOP_TRIGGERED
DEEP_HOLD_ACTIVE
POSITION_NOT_FOUND
POSITION_NOT_SELLABLE
RECONCILIATION_IN_PROGRESS
LIVE_TRADING_DISABLED
```

注意其中部分属于后续 TradeEligibility。

不要强迫所有 Reason Code 都由 Runtime 产生。

---

# 49. Runtime Reason Codes

Runtime 自己重点产生：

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
```

Trading-specific reason 留给 Trading。

---

# 50. Evidence

每个 Decision 必须允许携带：

```text
evidence
```

结构化表示本次判断依据。

例如：

```json
{
  "signalEdge": "BUY_TRIGGER",
  "signalScore": "0.78",
  "components": {
    "trend": "0.80",
    "momentum": "0.65"
  }
}
```

Evidence 不应该是唯一的自由文本。

---

# 51. Evidence Requirements

Evidence：

- JSON-compatible；
- 不包含 ORM Entity；
- 不包含 Binance DTO；
- 不包含 Secret；
- 字段可扩展；
- 可持久化；
- 可用于 Research / AI review。

---

# 52. Human Message

Decision 可以额外有：

```text
reasonMessage
```

用于 UI。

但系统逻辑不能解析：

```text
reasonMessage
```

机器判断必须使用：

```text
ReasonCode
structured evidence
```

---

# 53. Determinism

Runtime 必须满足：

```text
same immutable input
+
same StrategyVersion
+
same runtime code revision
=
same StrategyEvaluationResult
```

---

# 54. Randomness

如果未来 Strategy 研究确实需要随机过程：

必须把：

```text
randomSeed
```

作为 Replayable Context/Run Definition 输入。

V1 Runtime 默认禁止随机。

---

# 55. Floating Point

Runtime 金融计算：

```text
BigDecimal
```

禁止：

```text
double
float
```

Signal Score 如果定义为 Decimal，同样优先 BigDecimal。

---

# 56. Comparison

BigDecimal 比较：

```java
compareTo(...)
```

不要依赖：

```java
equals(...)
```

判断数值大小。

Scale 规范在公共 Decimal Utility / Domain Policy 中统一。

---

# 57. No Global Mutable State

Runtime 禁止：

```text
static lastSignal
static currentPosition
singleton mutable strategy state
```

所有评估状态必须来自：

```text
Context
StrategyVersion
explicit persisted state
```

---

# 58. Signal State Persistence

`previousSignalState` 不能藏在 Runtime Singleton 内。

它由 Signal 模块按：

```text
strategyVersionId
symbol
interval
```

管理。

这样：

```text
Live
Shadow
Backtest
```

可以拥有独立状态。

---

# 59. StrategyVersion Isolation

不同：

```text
StrategyVersion A
StrategyVersion B
```

即使同一 symbol/interval，也不能共享可变信号状态或配置。

这对 Champion/Challenger 非常重要。

---

# 60. Shadow Isolation

Shadow Challenger：

```text
same Market
same Runtime
different StrategyVersion
independent Signal State
independent virtual Portfolio
```

Runtime 不需要知道它是“挑战者”，只看：

```text
ExecutionMode.SHADOW
```

和输入 Context。

---

# 61. Backtest Reuse

Backtest 只替换：

```text
Market Feed
Clock
Execution Gateway
Portfolio initial state
```

Strategy Runtime 不替换。

这必须成为后续 06 系列规格的硬约束。

---

# 62. Evaluation Application Service

建议：

```text
EvaluateStrategyUseCase
```

负责：

```text
receive closed event
resolve active StrategyVersion(s)
check evaluation idempotency
build context
call runtime
persist evaluation/decisions
publish decision event
```

Runtime 本身不处理这些 I/O。

---

# 63. Evaluation Idempotency

同一个：

```text
strategyVersionId
symbol
interval
klineOpenTime
executionMode
```

只能形成一次正式 Evaluation。

即使：

```text
KlineClosedEvent
```

重复投递。

---

# 64. Evaluation Persistence

具体表在 04E 进一步定义。

至少未来应能审计：

```text
evaluationId
evaluationKey
strategyVersion
configSnapshot
market time
mode
result
reason
evidence
runtime code revision
```

---

# 65. Runtime Code Revision

为了 Replay，Evaluation/Run 应关联：

```text
runtimeCodeRevision
```

例如 Git commit SHA / build revision。

不要让同一个：

```text
StrategyVersion 1
```

在完全不同 Runtime Code 下被误认为绝对相同实验。

---

# 66. Strategy Runtime Registry

未来不同策略类型可以通过：

```text
StrategyDefinition / Policy composition
```

进入同一个 Runtime。

如果确实存在完全不同算法族，可以设计：

```text
StrategyEvaluator
```

Registry。

但 V1 不要建立反射式插件平台。

先保证配置化组合能力。

---

# 67. No Hardcoded Indicator Set

Runtime 不能写：

```java
context.getRsi14()
context.getEma9()
context.getEma21()
```

作为固定接口。

Indicator Snapshot 必须允许 StrategyVersion 声明所需指标。

后续新增：

```text
VWAP
ADX
CCI
OBV
Bollinger
```

不应修改 Runtime Context 类型。

---

# 68. Typed Indicator Access

虽然指标集合可扩展，也不要到处：

```text
Map<String, Object>
```

裸取。

建议提供：

```text
IndicatorKey
IndicatorValue
IndicatorSnapshot.get(...)
```

并有类型/Decimal 校验。

04B 详细定义。

---

# 69. Signal Independence

Runtime 不重新实现：

```text
EMA cross
RSI threshold
volume score
```

这些属于 Signal Definition。

Runtime 消费：

```text
SignalSnapshot
SignalEdge
```

以及必要 Evidence。

---

# 70. Capital Check

Runtime 可以根据 PortfolioContext 输出策略意图。

但：

```text
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
```

最终权威检查必须在 Trading 的：

```text
TradeEligibility
```

因为 Context 构建后到执行前状态可能变化。

---

# 71. Double Validation

因此：

```text
Runtime
```

可以做策略层预判断，减少无意义 BUY Decision。

但：

```text
TradeEligibility
```

必须再次检查实时执行条件。

不能因为 Runtime 看见 availableCapital > 0 就直接下单。

---

# 72. Decision Does Not Mutate Position

Runtime 返回：

```text
SELL(positionId)
```

不会：

```text
position.state = SELLING
```

Position 状态改变由 Trading Application 在接受 Intent/Execution 后完成。

---

# 73. Decision Does Not Reserve Capital

BUY Decision 不冻结资金。

冻结资金属于：

```text
Trading / Portfolio transaction
```

避免 Runtime 产生副作用。

---

# 74. Thread Safety

因为 Runtime 无外部可变状态，应天然支持并发调用。

禁止为了简单使用：

```text
synchronized evaluate()
```

全局串行所有 Strategy。

---

# 75. Runtime Performance

V1 15m 频率极低。

优先：

```text
correctness
determinism
auditability
```

不要提前做：

```text
unsafe object pooling
custom binary serialization
lock-free framework
```

---

# 76. Unit Testing

Runtime Test 必须是纯 Java。

不启动：

```text
Spring
PostgreSQL
Redis
Binance
```

输入固定 Context，断言固定结果。

---

# 77. Core Unit Cases

至少：

```text
BUY_TRIGGER → BUY candidate
GREEN → GREEN → no new BUY
SELL_CANDIDATE + eligible Position → SELL
SELL_CANDIDATE + profit not eligible → HOLD
multiple Positions independently evaluated
indicator not ready → SKIP
market not ready → SKIP
disabled strategy → SKIP
invalid context → expected failure/SKIP
same input twice → same output
```

---

# 78. Multi-Position Test

必须显式测试：

```text
Position A → SELL
Position B → HOLD
Position C → DEEP_HOLD/HOLD
```

同一次 Evaluation 返回多个 Position-specific Decisions。

禁止测试只覆盖单仓位。

---

# 79. Determinism Test

对同一：

```text
Context
StrategyVersion
```

调用 Runtime 多次。

断言：

```text
Decision types equal
Reason codes equal
Evidence equal
Target Position IDs equal
```

如果 Decision 自带随机 UUID，可将 ID 生成放到 Runtime 外部，避免破坏纯确定性结果。

---

# 80. Runtime IDs

推荐 Runtime 纯输出不生成随机 ID。

Application 持久化时分配：

```text
evaluationId
decisionId
```

这样 Runtime output 完全由输入决定。

---

# 81. Snapshot Consistency

Context Builder 必须验证所有 Snapshot 对应：

```text
same strategyVersion where applicable
same symbol
same interval
compatible asOf
```

不能把：

```text
BTCUSDT Market
ETHUSDT Indicator
```

组合到一次评估。

---

# 82. Temporal Consistency

禁止 Context 中：

```text
IndicatorSnapshot.asOf > MarketSnapshot.asOf
```

即 Future Indicator。

SignalSnapshot 同样不得引用未来 Market 数据。

发现时：

```text
INVALID_CONTEXT
```

---

# 83. No Look-Ahead

这条规则同时适用于：

```text
LIVE
BACKTEST
SHADOW
EXPERIMENT
```

Runtime 不能看到评估 Market Time 之后的数据。

---

# 84. Public API

`strategy.api` 后续可以公开：

```text
StrategyDecisionView
StrategyEvaluationView
StrategyVersionView
```

但 Runtime Domain 不需要直接暴露为 Controller DTO。

API / Domain 分层保持清晰。

---

# 85. Events

后续 Strategy 可以发布：

```text
StrategyEvaluatedEvent
StrategyDecisionCreatedEvent
```

供：

```text
Trading
Research
UI projection
```

消费。

事件设计在 04E 固化。

---

# 86. No Trading Event Yet

不要在 Runtime 直接发布：

```text
PlaceOrderEvent
```

正确链：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Execution
```

---

# 87. Implementation Tasks

## Task 1 — Establish Runtime Domain

创建/整理：

```text
StrategyRuntime
StrategyContext
StrategyEvaluationResult
StrategyDecision
DecisionType
ExecutionMode
TimeContext
```

## Task 2 — Define Read-Only Contexts

为：

```text
Position
Portfolio
Market
Indicator
Signal
```

建立稳定只读输入 Contract。

已有模块类型能安全复用时不要重复创建。

## Task 3 — Define Evaluation Key

实现：

```text
StrategyEvaluationKey
```

## Task 4 — Implement Runtime Preconditions

检查：

```text
readiness
snapshot consistency
version
time consistency
```

## Task 5 — Implement Basic Decision Flow

支持：

```text
BUY trigger
SELL candidate
HOLD
SKIP
NO_ACTION
```

## Task 6 — Support Multi-Position Evaluation

一次 Evaluation 可产生多个 Position-specific Decision。

## Task 7 — Add Exit Policy Extension Point

为 Mode A/B/C 留出明确 Policy Contract。

本文件阶段不必完成 05F 的全部 PnL 算法。

## Task 8 — Keep Runtime Pure

移除/禁止：

```text
repository
gateway
clock-now
AI client
Spring HTTP
```

依赖。

## Task 9 — Add Unit Tests

覆盖核心行为与 determinism。

## Task 10 — Architecture Verification

确保 Runtime 不依赖：

```text
market.internal
trading.internal
infrastructure exchange adapters
```

---

# 88. Acceptance Criteria

完成本规格后必须满足：

1. 存在统一 Strategy Runtime。
2. LIVE/PAPER/BACKTEST/SHADOW/EXPERIMENT 共享同一 Runtime contract。
3. Runtime 不访问 Binance。
4. Runtime 不访问 PostgreSQL。
5. Runtime 不访问 Redis。
6. Runtime 不调用 AI Provider。
7. Runtime 不下单。
8. Runtime 不调用 `Instant.now()`。
9. Runtime 输入为不可变 StrategyContext。
10. Context 包含明确 ExecutionMode。
11. Context 包含 TimeContext。
12. Context 支持 Market/Indicator/Signal/Position/Portfolio/Config Snapshot。
13. Runtime 输出支持 BUY/SELL/HOLD/SKIP/NO_ACTION。
14. BUY 不等于 Order。
15. SELL 必须可以指定 targetPositionId。
16. 一次 Evaluation 可以独立评估多个 Position。
17. 不存在“RED 就卖全部 BTC”的实现。
18. Signal Edge 而不是持续 GREEN 触发重复 BUY。
19. Runtime 不硬编码 EMA/RSI/MACD 字段。
20. StrategyVersion 可决定未来指标需求。
21. Market not ready 可产生 SKIP。
22. Indicator not ready 可产生 SKIP。
23. SKIP 与 NO_ACTION 语义不同。
24. HOLD 与 NO_ACTION 语义不同。
25. Decision 使用结构化 Reason Code。
26. Decision 支持结构化 Evidence。
27. Runtime 不依赖 reasonMessage 做机器判断。
28. Financial Decimal 使用 BigDecimal。
29. Runtime 无全局可变 Strategy State。
30. Signal previous state 不存 Runtime Singleton。
31. StrategyVersion 状态相互隔离。
32. Shadow 可以使用同 Runtime。
33. Backtest 可以使用同 Runtime。
34. 同输入重复 evaluate 产生同业务结果。
35. Runtime 不生成影响确定性的随机 ID。
36. Context Builder 负责 I/O，Runtime 不负责。
37. Snapshot symbol/interval/time consistency 可验证。
38. Future Data 被拒绝。
39. Multi-position Unit Test 通过。
40. Determinism Unit Test 通过。
41. Spring Modulith Architecture Test 继续通过。
42. `mvn test` / `mvn verify` 通过。

---

# 89. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Runtime contract:
- ...

Context model:
- ...

Decision model:
- ...

Execution modes:
- ...

Exit policy extension:
- ...

Determinism guarantees:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-04B:
- indicator calculation framework

Deferred to QSP-04C:
- signal / signal edge implementation

Deferred to QSP-04D:
- immutable strategy version/config persistence

Deferred to QSP-04E:
- decision persistence/events/audit details

Deferred to QSP-05:
- trade eligibility/order/execution/PnL

TODO:
- ...

Blockers:
- ...
```

---

# 90. Final Constraint

Strategy Runtime 必须保持这个边界：

```text
Prepared Immutable Facts
        ↓
Deterministic Strategy Runtime
        ↓
Structured Strategy Decisions
```

绝不能退化为：

```text
Strategy Service
├── query DB
├── call Binance
├── calculate indicator
├── call AI
├── decide
├── reserve capital
└── place order
```

QSP 后续能否可靠完成：

```text
Paper
Backtest
Walk-Forward
Shadow
AI Strategy Evolution
Live Trading
```

取决于这里是否真正做到：

> **同一策略核心、同一输入语义、无隐藏副作用、可确定性重放。**
