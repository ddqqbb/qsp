# QSP-05E Paper Execution v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `trading`  
> **Capability**: Paper Execution / Simulated Order & Fill  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.trading`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A-市场领域模型与模块边界-v1.0.md`
> - `QSP-03C-Kline处理与Closed事件-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的 Paper Execution。

Paper 模式的目标不是建立一套“简化版交易系统”，而是：

> 在不向真实交易所提交订单的前提下，尽可能复用正式 Trading、Order、Fill、Position、Portfolio 与 PnL 链路。

正式链路：

```text
Closed Market Data
→ Strategy
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ ExecutionRequest
→ PaperExecutionGateway
→ Order
→ Fill
→ Position
→ Portfolio
→ PnL
```

与 Live 的主要差异应集中在：

```text
ExecutionGateway
```

而不是 Strategy Runtime。

---

# 2. Fundamental Principle

必须保持：

```text
Paper Strategy Logic
=
Live Strategy Logic
```

以及：

```text
Paper Order/Fill Domain
=
Live Order/Fill Domain
```

差异仅来自：

```text
execution environment
fill model
fee model
slippage model
account backing
```

---

# 3. Scope

本规格包含：

```text
PaperExecutionGateway
PaperExecutionModel
PaperOrder execution
simulated Fill generation
market price reference
fee simulation
slippage simulation
partial fill policy
determinism
execution timing
Paper portfolio isolation
exchange-rule compatibility
idempotency
persistence
events
tests
```

---

# 4. Non-Goals

本规格不定义：

```text
final PnL formulas
profit exit formulas
historical replay runner
advanced order book simulator
market impact model
queue position model
latency microstructure simulation
```

这些由：

```text
05F
06A
06B
```

或未来研究版本定义。

---

# 5. Execution Gateway

Paper 必须实现统一接口：

```java
public final class PaperExecutionGateway implements ExecutionGateway {
    @Override
    public ExecutionResult execute(ExecutionRequest request) {
        // ...
    }
}
```

不能建立：

```text
PaperStrategyService
PaperTradingService with duplicated business rules
```

---

# 6. Execution Mode

Paper Execution 只接受：

```text
ExecutionMode.PAPER
```

如果错误传入：

```text
LIVE
BACKTEST
SHADOW
```

必须拒绝。

---

# 7. No Exchange Side Effect

PaperExecutionGateway 永远不得：

```text
call Binance private order API
sign trading request
create real exchange order
cancel real exchange order
modify Live Portfolio
```

---

# 8. Market Data

Paper 可以消费真实实时 Market Data：

```text
Binance public Kline
```

但交易结果是模拟的。

因此：

```text
real market data
+
virtual execution
```

是合法组合。

---

# 9. Closed Kline Discipline

正式 Paper Strategy Evaluation 继续遵守：

```text
accepted CLOSED Kline
```

原则。

Paper Execution 不应因为能够看到正在形成的 Open Kline 就偷偷使用未来/未确认价格。

---

# 10. Execution Price Reference

V1 推荐 Paper Market Order 使用：

> 触发 ExecutionRequest 时可用的、确定且无未来数据的价格基准。

在当前 15m Closed-Kline 策略下，推荐基准：

```text
triggering closed Kline close price
```

再应用：

```text
slippage
```

---

# 11. Why Explicit Price Policy Is Required

如果 Paper 使用：

```text
“whatever latest price happens to be when async code runs”
```

同一 StrategyDecision 可能因机器调度延迟产生不同结果。

这会破坏：

```text
determinism
replayability
comparability
```

---

# 12. Execution Price Snapshot

ExecutionRequest 或关联上下文必须能够提供：

```text
marketReference
├── symbol
├── referencePrice
├── referenceTime
├── referenceType
└── marketDataRevision
```

---

# 13. Reference Type

V1 至少支持：

```text
CLOSED_KLINE_CLOSE
```

未来可增加：

```text
NEXT_KLINE_OPEN
MID_PRICE
BEST_BID
BEST_ASK
ORDER_BOOK
```

但不能悄悄改变已有 Paper Run 的语义。

---

# 14. No Look-Ahead

如果 Paper Order 在：

```text
12:45 closed candle
```

产生，则不得使用：

```text
13:00 candle high/low/close
```

决定 12:45 的成交价。

---

# 15. Paper Execution Model

建议：

```text
PaperExecutionModel
├── modelVersion
├── marketOrderFillPolicy
├── feeModel
├── slippageModel
├── partialFillPolicy
├── quantityPolicy
└── deterministicSeed nullable
```

---

# 16. Model Version

必须有：

```text
modelVersion
```

例如：

```text
paper-v1
```

因为未来模拟模型变化时，旧结果必须可解释。

---

# 17. V1 Fill Policy

V1 推荐简单且明确：

```text
MARKET order
→ immediate simulated fill
```

在当前 reference price 基础上加 Slippage。

---

# 18. Immediate Does Not Mean Wall Clock

“Immediate”表示：

```text
same simulated execution event
```

而不是：

```text
Instant.now()
```

Fill `executedAt` 应来自：

```text
execution context / QspClock / market event time policy
```

---

# 19. V1 Partial Fill Policy

Paper V1 推荐：

```text
FULL_FILL
```

即符合 Eligibility 的正常 Paper Order 一次完全成交。

原因：

```text
Paper phase focuses on validating business chain
not exchange microstructure
```

---

# 20. Live Domain Still Supports Partial Fill

Paper V1 FULL_FILL 不意味着 Domain 删除：

```text
PARTIALLY_FILLED
```

05D 的 Order/Fill 模型仍必须支持真实 Partial Fill。

---

# 21. Future Partial Fill Models

未来可增加：

```text
FIXED_RATIO
VOLUME_CONSTRAINED
PROBABILISTIC
ORDER_BOOK_SIMULATED
```

必须作为新的：

```text
ExecutionModel version/config
```

不能改变 `paper-v1` 历史语义。

---

# 22. Fee Model

Paper 使用配置化：

```text
feeRate
```

生成模拟 Fee。

例如：

```text
0.001
```

表示 0.1%。

不得硬编码。

---

# 23. Fee Formula

如果 Fee 使用 quote currency：

```text
feeQuoteValue
=
fillQuoteAmount × feeRate
```

使用：

```text
BigDecimal
```

---

# 24. Fee Asset

Paper V1 推荐：

```text
feeAsset = portfolio quote currency
```

例如：

```text
USDT
```

以保持模型简单。

---

# 25. Fee Model Extensibility

未来可以模拟：

```text
base-asset fee
BNB fee discount
maker/taker fee
tiered fee
```

但 V1 不需要。

---

# 26. Fee Source

模拟 Fill 必须标记：

```text
source = PAPER_SIMULATOR
```

Fee Evidence 应能表明：

```text
simulated
feeRate
feeModelVersion
```

不能看起来像 Exchange actual fee。

---

# 27. Slippage

Paper V1 必须支持：

```text
slippageRate
```

可配置。

允许：

```text
0
```

---

# 28. BUY Slippage

推荐：

```text
fillPrice
=
referencePrice × (1 + slippageRate)
```

---

# 29. SELL Slippage

推荐：

```text
fillPrice
=
referencePrice × (1 - slippageRate)
```

---

# 30. Slippage Validation

要求：

```text
slippageRate >= 0
```

并设置合理配置上限。

异常值必须配置校验失败，而不是运行时产生负价格。

---

# 31. Fixed Slippage Limitation

固定 Slippage 只是 V1 模拟假设。

它不声称代表真实：

```text
spread
market impact
order book depth
latency
```

研究结果必须保留 ExecutionModel 信息。

---

# 32. Price Precision

模拟价格仍应遵循统一：

```text
Financial Math Policy
```

如果 Paper 要模拟 Exchange Rule：

```text
tickSize
```

则在 ExecutionRequest normalization 阶段完成。

不要在 Paper Gateway 里重新发明不同规则。

---

# 33. Quantity

BUY 如果 ExecutionRequest 已有：

```text
normalizedQuantity
```

Paper Fill 使用该数量。

如果 BUY 使用：

```text
normalizedQuoteAmount
```

则需通过 fillPrice 推导可成交 quantity，并按 SymbolTradingRules normalize。

---

# 34. Quantity Formula

概念：

```text
quantity
=
quoteAmount / fillPrice
```

然后：

```text
normalize by stepSize
```

必须 BigDecimal。

---

# 35. No Overspend

由于 BUY slippage 提高 fillPrice：

如果以 quote budget 为准，最终：

```text
fillQuoteAmount + fee
```

不得无意突破已预留资本。

---

# 36. Fee Reservation

BUY Admission 必须考虑：

```text
order amount
+ expected simulated fee
```

否则：

```text
reserve 2000
fillQuote 2000
fee 2
```

会需要 2002。

V1 必须明确采用一种策略。

---

# 37. Recommended BUY Budget Policy

推荐把：

```text
requestedQuoteAmount
```

定义为：

> BUY 的总可使用 quote budget，包含模拟交易费。

则：

```text
tradeQuoteBudget
=
totalBudget / (1 + feeRate)
```

再按 fillPrice 计算 quantity。

这样不会突破 Reservation。

---

# 38. Alternative Policy Prohibited Without Explicit Config

不能有的地方把：

```text
2000
```

解释为“成交金额”，另一些地方解释为“含手续费总预算”。

QSP 必须全链一致。

---

# 39. SELL Quantity

Paper SELL 默认：

```text
normalizedQuantity
=
target Position sellable remaining quantity
```

Fee 从模拟 sell proceeds 中扣除。

---

# 40. Exchange Filters

Paper 应尽量使用与 Live 相同：

```text
SymbolTradingRules
```

包括：

```text
stepSize
minQty
minNotional
```

这样可以提前发现：

```text
Live cannot execute but Paper unrealistically can
```

的问题。

---

# 41. Rule Source

Paper 可使用：

```text
current normalized exchange rules snapshot
```

或测试 fixture。

规则来源必须可审计。

---

# 42. Missing Rules

如果系统配置要求：

```text
enforceExchangeRules=true
```

但规则不可用：

Paper 不应自行猜测。

返回明确错误。

---

# 43. Order Creation

Paper 仍必须创建标准：

```text
Order
```

而不是直接：

```text
Position += quantity
```

---

# 44. Paper Order Lifecycle

V1 正常成功：

```text
CREATED
→ SUBMITTING
→ SUBMITTED
→ FILLED
```

可以在同一个应用流程中快速推进，但状态事实仍遵循正式模型。

---

# 45. Paper Fill

成功 Order 至少产生一个：

```text
Fill
```

包含：

```text
quantity
price
quoteAmount
feeAmount
feeAsset
feeQuoteValue
executedAt
source=PAPER_SIMULATOR
```

---

# 46. Paper Exchange Order ID

Paper 不应伪造 Binance order ID。

可使用：

```text
paperOrderReference
```

或把 `exchangeOrderId` 留空。

如果统一字段要求非空，可使用明确命名空间：

```text
PAPER-...
```

但 UI 必须知道它不是 Exchange ID。

---

# 47. Paper Exchange Trade ID

同理：

```text
exchangeTradeId
```

可以为空。

Fill 仍有稳定：

```text
QSP fillId
```

---

# 48. Deterministic IDs

若 Replay/Backtest 需要严格序列一致性，不应依赖随机 UUID 比较业务结果。

Paper Live-like runtime 可以使用 UUID 作为 persistence identity，但业务幂等使用：

```text
ExecutionRequest
Order business key
Fill business key
```

---

# 49. Idempotent Execute

同一个：

```text
ExecutionRequest
```

重复调用：

```text
one logical Paper Order
one logical Paper Fill set
```

不得重复成交。

---

# 50. Paper Client Order ID

继续使用 05D 的：

```text
stable clientOrderId
```

即使没有真实 Exchange。

这样 Live/Paper audit 链一致。

---

# 51. Simulated Fill Key

建议从：

```text
orderId
+ fillSequence
+ executionModelVersion
```

形成稳定业务 identity。

V1 FULL_FILL：

```text
fillSequence = 1
```

---

# 52. No Randomness by Default

Paper V1 默认：

```text
no uncontrolled randomness
```

固定：

```text
feeRate
slippageRate
FULL_FILL
```

可完全确定。

---

# 53. Future Random Model

若未来模拟随机 Fill/Slippage：

必须显式：

```text
randomSeed
```

并进入：

```text
ExecutionModel snapshot
```

同 seed + input 必须重现。

---

# 54. QspClock

Paper 不允许直接：

```java
Instant.now()
```

使用：

```text
QspClock
```

---

# 55. Market Time vs Processing Time

Fill：

```text
executedAt
```

应基于 Paper execution policy。

`receivedAt/createdAt`：

```text
QspClock processing time
```

二者不要混淆。

---

# 56. Paper Portfolio

Paper 使用：

```text
virtual Portfolio
```

例如：

```text
initialCapital = 20,000 USDT
```

---

# 57. Portfolio Isolation

Paper 不能读取/修改：

```text
Live availableCapital
Live frozenCapital
Live Positions
```

---

# 58. Paper Account

V1 不要求建立虚拟 Exchange Account 模块。

Portfolio + Position + Order/Fill 足够。

但如果 Eligibility API 要求 AccountReadiness：

Paper 应通过明确：

```text
VirtualAccountReadiness = READY
```

适配，而不是伪造 Binance Account。

---

# 59. Capital Flow

BUY：

```text
available
→ frozen reservation
→ Fill
→ position capital
→ release unused reservation
```

SELL：

```text
Position quantity
→ Fill
→ net proceeds
→ available capital
```

与 Live 领域链保持一致。

---

# 60. Position Flow

BUY：

```text
PENDING_ENTRY
→ Paper Fill
→ OPEN
```

SELL：

```text
OPEN/DEEP_HOLD
→ PENDING_EXIT
→ Paper Fill
→ CLOSED
```

V1 FULL_FILL 下通常一次完成。

---

# 61. Failure Compensation

如果 Paper Fill 生成前发生系统失败：

必须可从：

```text
Order
ExecutionRequest
```

恢复并幂等继续。

不能留下永久：

```text
frozen capital
PENDING_ENTRY
```

而无恢复路径。

---

# 62. Simulated Rejection

Paper V1 可以支持显式测试用：

```text
FORCE_REJECT
```

但不应作为生产默认随机行为。

主要用于测试 Order compensation。

---

# 63. Eligibility Rejection Is Upstream

例如：

```text
NO_AVAILABLE_CAPITAL
MIN_NOTIONAL
POSITION_LIMIT
```

应该在 05C 被拒绝。

PaperExecutionGateway 不重复实现这些规则。

---

# 64. Gateway Validation

Paper Gateway 仍验证：

```text
executionMode=PAPER
request structurally valid
execution model available
market reference available
```

---

# 65. No Strategy Logic

Paper Gateway 禁止：

```text
calculate EMA
calculate Signal
check profit target
decide BUY/SELL
```

它只执行已经 admitted 的 ExecutionRequest。

---

# 66. No PnL Decision

Paper Gateway 可以产生：

```text
Fill
Fee
```

但不能根据：

```text
current PnL
```

决定是否应该卖。

那属于 Strategy/Exit Policy。

---

# 67. Execution Model Snapshot

每个 Paper Run/Session 必须绑定不可变：

```text
PaperExecutionModelSnapshot
```

建议：

```text
executionModelSnapshotId
modelVersion
feeRate
feeAssetPolicy
slippageRate
fillPolicy
referencePricePolicy
enforceExchangeRules
rulesRevision
randomSeed nullable
createdAt
configHash
```

---

# 68. Snapshot Immutability

运行开始后：

```text
feeRate
slippageRate
fillPolicy
```

不能悄悄修改。

修改必须创建新 Snapshot/Run boundary。

---

# 69. Why Snapshot

否则：

```text
09:00 fee 0.1%
12:00 config changed 0.05%
```

同一 Paper session 的结果无法重现和比较。

---

# 70. Config Hash

必须对完全 resolved config 做：

```text
canonical serialization
→ configHash
```

语义与 QSP-04D Config Snapshot 一致。

---

# 71. Persistence

建议增加：

```text
paper_execution_model_snapshot
```

如果未来 Execution Model 被统一到通用 run config，也可复用更通用表。

V1 优先清晰，不必过度抽象。

---

# 72. Snapshot Table

建议：

```text
id UUID PK
model_version VARCHAR NOT NULL
fee_rate NUMERIC NOT NULL
fee_asset_policy VARCHAR NOT NULL
slippage_rate NUMERIC NOT NULL
fill_policy VARCHAR NOT NULL
reference_price_policy VARCHAR NOT NULL
enforce_exchange_rules BOOLEAN NOT NULL
rules_revision VARCHAR NULL
random_seed BIGINT NULL
config_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 73. Paper Session

建议明确：

```text
PaperSession / PaperRun
```

用于绑定：

```text
Portfolio
StrategyVersion
StrategyConfigSnapshot
ExecutionModelSnapshot
startedAt
status
```

---

# 74. Avoid Overlap with Backtest Run

PaperSession 是：

```text
realtime virtual trading session
```

BacktestRun 是：

```text
historical replay
```

不要混成同一实体。

---

# 75. Paper Session Model

建议：

```text
PaperSession
├── paperSessionId
├── portfolioId
├── strategyVersionId
├── strategyConfigSnapshotId
├── executionModelSnapshotId
├── status
├── startedAt
├── stoppedAt
└── createdAt
```

---

# 76. Session Status

建议：

```text
CREATED
RUNNING
STOPPED
FAILED
```

V1 足够。

---

# 77. Session Start Validation

开始前至少验证：

```text
StrategyVersion resolvable
StrategyConfigSnapshot valid
Indicator calculators available
Signal definition valid
Paper Portfolio active
ExecutionModel valid
Market subscription configured
```

---

# 78. Session Stop

Stop：

```text
prevents new Paper BUY evaluations/intents
```

但对已有 Paper Position 的处理必须显式。

V1 推荐：

```text
STOPPED session preserves open virtual positions
```

不自动强制平仓。

---

# 79. Resume

V1 可以不支持 Resume。

重新开始可创建新 PaperSession。

避免模糊运行边界。

---

# 80. Multiple Paper Sessions

不同 Session 必须隔离：

```text
Portfolio
Signal state
Positions
Orders
PnL
ExecutionModel
```

---

# 81. Signal State Isolation

根据 04C：

```text
PAPER + runScope/paperSessionId
```

必须隔离 previous Signal State。

Paper Session A/B 不共享 Edge baseline。

---

# 82. Strategy Version

同一 Paper Session 绑定固定：

```text
StrategyVersion
StrategyConfigSnapshot
```

中途切换需要新 Session 或显式 activation boundary。

V1 推荐新 Session。

---

# 83. Market Data Sharing

多个 Paper Sessions 可以共享同一：

```text
Market closed Kline fact
```

但各自：

```text
Signal state
Portfolio
Position
Decision
```

独立。

---

# 84. Paper Decision Audit

必须能追踪：

```text
Kline
→ Signal
→ StrategyDecision
→ TradingIntent
→ Paper Order
→ Paper Fill
→ Position
```

---

# 85. Research Value

Paper 的主要价值：

```text
validate strategy in current market
validate state machines
validate capital behavior
validate execution assumptions
collect decision/outcome data
```

不是证明未来盈利。

---

# 86. Metrics

建议：

```text
qsp.paper.sessions.running
qsp.paper.orders.executed
qsp.paper.fills.generated
qsp.paper.execution.failures
qsp.paper.fill.slippage
qsp.paper.fees
```

---

# 87. Low Cardinality

Metric tags 可用：

```text
strategy code category
side
result
modelVersion
```

不要使用：

```text
sessionId
orderId
positionId
```

作为普通 metrics tags。

---

# 88. Structured Logs

至少：

```text
paperSessionId
executionRequestId
orderId
positionId
symbol
side
referencePrice
fillPrice
slippageRate
feeRate
fillQuantity
feeQuoteValue
executionModelVersion
correlationId
```

---

# 89. Error Codes

建议：

```text
PAPER_EXECUTION_MODE_MISMATCH
PAPER_SESSION_NOT_RUNNING
PAPER_EXECUTION_MODEL_NOT_FOUND
PAPER_MARKET_REFERENCE_NOT_FOUND
PAPER_INVALID_REFERENCE_PRICE
PAPER_INVALID_FEE_RATE
PAPER_INVALID_SLIPPAGE_RATE
PAPER_EXCHANGE_RULE_NOT_READY
PAPER_ORDER_ALREADY_EXECUTED
PAPER_FILL_GENERATION_FAILED
```

---

# 90. Unit Tests: Price

至少：

```text
BUY zero slippage
SELL zero slippage
BUY positive slippage
SELL positive slippage
BigDecimal precision
invalid negative slippage
```

---

# 91. Unit Tests: Fee

至少：

```text
zero fee
configured fee
fee quote asset
total BUY budget includes fee
SELL proceeds deduct fee
```

---

# 92. BUY Budget Test

例如：

```text
total budget = 2000
feeRate = 0.001
slippage = 0
reference price = 100000
```

必须证明：

```text
fillQuoteAmount + feeQuoteValue <= 2000
```

且剩余 Reservation 正确释放。

---

# 93. SELL Test

Position：

```text
remainingQuantity = 0.02
```

Paper SELL：

```text
FULL_FILL
```

必须产生：

```text
one SELL Order
one Fill
remainingQuantity = 0
Position CLOSED
net proceeds credited
```

---

# 94. Idempotency Test

同一个 ExecutionRequest 调用两次：

```text
one Order
one Fill
one Position mutation
one capital mutation
```

---

# 95. Session Isolation Test

Paper A：

```text
capital 20000
```

Paper B：

```text
capital 20000
```

A 买入后：

```text
B remains unchanged
```

---

# 96. Live Isolation Test

Paper BUY 后：

```text
Live Portfolio unchanged
Live Position unchanged
no Binance private API invocation
```

---

# 97. Signal State Isolation Test

A/B 同 StrategyVersion。

A 已建立：

```text
previous GREEN
```

B 首次观察 GREEN：

```text
baseline only
no inherited edge
```

---

# 98. Determinism Test

固定：

```text
StrategyVersion
ConfigSnapshot
MarketReference
ExecutionModelSnapshot
Portfolio state
```

重复执行模型计算：

```text
same fill price
same fill quantity
same fee
```

---

# 99. No-Look-Ahead Test

Paper order 由 Kline N 触发。

测试提供 Kline N+1 极端价格。

断言：

```text
Fill price unaffected by N+1
```

---

# 100. Exchange Rule Test

设置：

```text
stepSize
minQty
minNotional
```

Paper 与 Live Eligibility normalization 使用相同规则。

---

# 101. Failure Recovery Test

模拟：

```text
Order CREATED
capital reserved
crash before Fill
```

恢复后：

```text
same ExecutionRequest
same Order
generate Fill once
```

不能重复冻结/成交。

---

# 102. Stop Session Test

Session STOPPED 后：

```text
no new entry
```

已有 Open Position：

```text
preserved
not silently force-sold
```

---

# 103. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
PaperSession
ExecutionModelSnapshot
Order
Fill
Portfolio isolation
idempotency
restart
```

---

# 104. Architecture Test

必须证明：

```text
PaperExecutionGateway
```

不依赖：

```text
Binance private trading adapter
Strategy internal
Portfolio internal repository
```

只使用正式 Public contracts。

---

# 105. Implementation Tasks

## Task 1 — Implement PaperExecutionGateway

实现统一：

```text
ExecutionGateway
```

且只接受 PAPER。

## Task 2 — Implement PaperExecutionModel

支持：

```text
FULL_FILL
feeRate
slippageRate
CLOSED_KLINE_CLOSE reference
```

## Task 3 — Implement Immutable ExecutionModelSnapshot

记录：

```text
modelVersion
configHash
fee/slippage/fill policy
```

## Task 4 — Implement PaperSession

绑定：

```text
StrategyVersion
ConfigSnapshot
Portfolio
ExecutionModelSnapshot
```

## Task 5 — Implement Simulated Fill Generation

生成标准：

```text
Order
Fill
Fee
```

## Task 6 — Integrate Portfolio / Position

复用 05A/05B：

```text
reservation
PENDING_ENTRY
OPEN
PENDING_EXIT
CLOSED
```

## Task 7 — Implement Idempotency / Recovery

同 ExecutionRequest 不重复成交。

## Task 8 — Enforce Isolation

Paper Session、Live、其他 Paper Session 互不污染。

## Task 9 — Implement Query / Observability

支持 Session 与执行审计。

## Task 10 — Add Tests

覆盖：

```text
price
fee
slippage
budget
sell
determinism
no look-ahead
isolation
idempotency
recovery
```

---

# 106. Acceptance Criteria

完成本规格后必须满足：

1. Paper 使用正式 Strategy Runtime。
2. Paper 使用正式 TradingIntent。
3. Paper 使用正式 TradeEligibility。
4. Paper 使用正式 Order 模型。
5. Paper 使用正式 Fill 模型。
6. Paper 使用正式 Position 模型。
7. Paper 使用正式 Portfolio 模型。
8. PaperExecutionGateway 实现 ExecutionGateway。
9. Paper 不建立独立策略算法。
10. Paper 不调用 Binance private order API。
11. Paper 不修改 Live Portfolio。
12. Paper 不修改 Live Position。
13. Paper 正式策略仍只消费 Closed Kline。
14. V1 有明确 Reference Price Policy。
15. V1 默认 CLOSED_KLINE_CLOSE。
16. Paper Fill 不使用未来 Kline。
17. V1 支持 FULL_FILL。
18. FULL_FILL 不删除 Domain 的 Partial Fill 能力。
19. feeRate 配置化。
20. slippageRate 配置化。
21. BUY slippage 方向正确。
22. SELL slippage 方向正确。
23. feeRate/slippageRate 使用 BigDecimal。
24. Paper Fee 明确标记模拟来源。
25. V1 Paper Fee 默认使用 quote asset。
26. BUY 总预算语义明确。
27. BUY Fill + Fee 不突破 Reservation。
28. SELL proceeds 正确考虑模拟 Fee。
29. Paper 尽量复用 SymbolTradingRules。
30. stepSize/minQty/minNotional 不在 Gateway 中复制实现。
31. Paper 创建标准 Order。
32. Paper 创建标准 Fill。
33. Paper Fill source 为 PAPER_SIMULATOR。
34. 不伪造真实 Exchange Order ID。
35. 同 ExecutionRequest 幂等。
36. 默认无 uncontrolled randomness。
37. 未来随机模型必须有 randomSeed。
38. Paper 使用 QspClock。
39. executedAt 与 processing time 语义明确。
40. Paper 使用独立 Virtual Portfolio。
41. Paper Session 之间资金隔离。
42. Paper Session 之间 Position 隔离。
43. Paper Session 之间 Signal State 隔离。
44. Paper 与 Live 完全隔离。
45. Paper Session 绑定固定 StrategyVersion。
46. Paper Session 绑定固定 StrategyConfigSnapshot。
47. Paper Session 绑定固定 ExecutionModelSnapshot。
48. ExecutionModelSnapshot immutable。
49. fee/slippage 修改不静默影响运行中的 Session。
50. ExecutionModel 有 modelVersion/configHash。
51. Session STOPPED 后不接受新 Entry。
52. STOPPED 不自动强平已有 Position。
53. Paper execution failure 可恢复。
54. Restart 不重复 Order/Fill。
55. Decision→Intent→Order→Fill→Position 链可审计。
56. BUY Budget Test 通过。
57. SELL Test 通过。
58. Idempotency Test 通过。
59. Session Isolation Test 通过。
60. Live Isolation Test 通过。
61. Signal State Isolation Test 通过。
62. Determinism Test 通过。
63. No-Look-Ahead Test 通过。
64. Exchange Rule Test 通过。
65. Failure Recovery Test 通过。
66. PostgreSQL Testcontainers 测试通过。
67. Spring Modulith Architecture Test 通过。
68. `mvn test` / `mvn verify` 通过。

---

# 107. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

PaperExecutionGateway:
- ...

PaperExecutionModel:
- ...

Reference price:
- ...

Fee model:
- ...

Slippage model:
- ...

PaperSession:
- ...

ExecutionModelSnapshot:
- ...

Order / Fill integration:
- ...

Portfolio / Position integration:
- ...

Isolation:
- ...

Idempotency / recovery:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05F:
- authoritative PnL
- profit eligibility
- exit modes
- trailing profit

Deferred to QSP-06A/06B:
- historical Replay
- next-bar execution models
- advanced slippage
- volume-constrained partial fill
- deterministic Backtest execution simulator

TODO:
- ...

Blockers:
- ...
```

---

# 108. Final Constraint

Paper Trading 的目的不是“做一个看起来会成交的 Demo”。

它必须成为：

```text
Live Trading without real exchange side effects
```

因此正式结构应保持：

```text
same Strategy
same Signal
same StrategyDecision
same TradingIntent
same Eligibility
same Order model
same Fill model
same Position model
same Portfolio model
```

只替换：

```text
ExecutionGateway
+
ExecutionModel
```

V1 模拟假设必须明确：

```text
Reference Price = triggering CLOSED Kline close
Fill Policy = FULL_FILL
Fee = configured simulated fee
Slippage = configured deterministic slippage
Randomness = none by default
```

任何 Paper 结果都必须能够回答：

```text
用了哪个 StrategyVersion？
用了哪个 StrategyConfigSnapshot？
用了哪个 PaperExecutionModelSnapshot？
基于哪个 Market Reference？
成交价如何得到？
手续费如何得到？
```

只有这样，Paper 才能成为后续 Backtest、Shadow 和 Live Trading 之间可信的中间验证层。
