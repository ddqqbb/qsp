# QSP-06B Backtest Execution Simulator v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `backtest` / `trading` integration  
> **Capability**: Historical Execution Simulation  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05E-Paper-Execution-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`

---

# 1. Objective

本文件定义 QSP Backtest 的 Execution Simulator。

它负责把：

```text
ExecutionRequest
```

在历史回放环境中转换为：

```text
Order
→ simulated Fill(s)
→ simulated Fee
```

并复用正式：

```text
Position
Portfolio
PnL
```

链路。

核心原则：

> **Backtest 不允许跳过 Order/Fill 模型直接修改资金或 Position。**

---

# 2. Architecture

正式链路：

```text
Historical Kline
→ Indicator
→ Signal
→ Strategy Runtime
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ ExecutionRequest
→ BacktestExecutionGateway
→ Order
→ Fill
→ Position
→ Portfolio
→ PnL
```

Backtest 只替换：

```text
Market Feed
Clock
Execution Gateway
```

策略核心不替换。

---

# 3. Scope

本规格包含：

```text
BacktestExecutionGateway
ExecutionModelSnapshot
fill timing
price reference
fee model
slippage model
quantity normalization
exchange filter simulation
full-fill V1 policy
deterministic execution
execution idempotency
no-look-ahead safeguards
capital integration
Position integration
tests
```

---

# 4. Non-Goals

V1 不实现：

```text
order book reconstruction
queue position
maker matching engine
market impact
liquidity curve
latency distribution
probabilistic fill
multi-venue routing
```

这些未来按研究价值增加。

---

# 5. Gateway Contract

实现统一接口：

```java
public final class BacktestExecutionGateway implements ExecutionGateway {
    @Override
    public ExecutionResult execute(ExecutionRequest request) {
        // deterministic simulation
    }
}
```

只接受：

```text
ExecutionMode.BACKTEST
```

---

# 6. No Backtest-Specific Strategy

禁止：

```text
BacktestStrategyService
BacktestSignalService
BacktestProfitCalculator
```

复制生产规则。

必须复用正式组件。

---

# 7. Execution Model

建议：

```text
BacktestExecutionModelSnapshot
├── snapshotId
├── modelVersion
├── marketOrderTimingPolicy
├── marketOrderPricePolicy
├── feeModel
├── slippageModel
├── fillPolicy
├── exchangeRulePolicy
├── randomSeed nullable
├── configHash
└── createdAt
```

---

# 8. Snapshot Immutability

Run 开始后：

```text
ExecutionModelSnapshot
```

不可修改。

Fee/slippage/fill policy 变化：

```text
new snapshot
new run
```

---

# 9. V1 Recommended Model

V1 默认：

```text
MarketOrderTimingPolicy = SAME_EVENT_CLOSE
MarketOrderPricePolicy = CURRENT_CLOSED_KLINE_CLOSE
FillPolicy = FULL_FILL
FeeModel = FIXED_RATE
SlippageModel = FIXED_RATE
Randomness = NONE
```

这是明确的模拟假设，不声称等于真实交易所微观执行。

---

# 10. SAME_EVENT_CLOSE Semantics

当 Strategy 在 Kline N closed 后产生 ExecutionRequest：

```text
referencePrice = Kline N close
```

并在同一 replay event 中模拟成交。

---

# 11. Why This Is Allowed

Strategy 只在：

```text
Kline N closed
```

后决策，因此 close price 已是当时可见事实。

但这种模型忽略真实：

```text
decision latency
network latency
spread
next tick movement
```

所以必须记录 modelVersion。

---

# 12. Alternative Next-Bar Model

未来可以增加：

```text
NEXT_BAR_OPEN
```

但不能把它偷偷替换 V1 默认。

它属于不同 ExecutionModel。

---

# 13. No Look-Ahead

SAME_EVENT_CLOSE 下：

```text
Fill of N
```

不得读取：

```text
N+1 open/high/low/close
```

---

# 14. Execution Market Context

建议：

```text
BacktestExecutionContext
├── backtestRunId
├── datasetRevisionId
├── currentKline
├── replayTime
├── symbolTradingRules
└── executionModelSnapshot
```

---

# 15. Context Ownership

Execution Gateway 不自行查询：

```text
future Dataset rows
```

Runner 只提供当前允许看到的 Market Context。

---

# 16. Fill Price

固定滑点模型：

BUY：

```text
rawFillPrice
=
referencePrice × (1 + slippageRate)
```

SELL：

```text
rawFillPrice
=
referencePrice × (1 - slippageRate)
```

---

# 17. Slippage

要求：

```text
slippageRate >= 0
```

使用 BigDecimal。

允许：

```text
0
```

用于理想执行基线。

---

# 18. Slippage Evidence

每个模拟 Fill 应可追踪：

```text
referencePrice
slippageRate
rawFillPrice
normalizedFillPrice
slippageModelVersion
```

---

# 19. Price Normalization

如果模型要求模拟真实 Exchange filters：

```text
normalizedFillPrice
```

遵循：

```text
tickSize
```

但 Market Order 实际成交价格并不由客户端 tick rounding 决定。

因此 V1 推荐：

```text
do not round simulated market Fill price to tickSize merely because order price filters exist
```

而是对：

```text
order quantity/notional eligibility
```

执行规则约束。

---

# 20. Quantity Model

OPEN_POSITION 若以总 Quote Budget 下单：

```text
totalBudget
```

包含手续费。

与 05E 对齐：

```text
tradeQuoteBudget
=
totalBudget / (1 + feeRate)
```

然后：

```text
rawQuantity
=
tradeQuoteBudget / fillPrice
```

再：

```text
normalize quantity down by stepSize
```

---

# 21. Final Buy Quote

```text
fillQuoteAmount
=
normalizedQuantity × fillPrice
```

---

# 22. Buy Fee

V1：

```text
feeQuoteValue
=
fillQuoteAmount × feeRate
```

且：

```text
feeAsset = quoteAsset
```

---

# 23. Budget Invariant

必须：

```text
fillQuoteAmount + feeQuoteValue
<= reservedQuoteBudget
```

若 rounding 留有余额：

```text
release unused reservation
```

---

# 24. SELL Quantity

CLOSE_POSITION 默认：

```text
requestedQuantity
=
authoritative remaining sellable quantity
```

经过：

```text
stepSize normalize down
```

后执行。

---

# 25. Sell Quote

```text
grossSellQuoteAmount
=
normalizedSellQuantity × fillPrice
```

---

# 26. Sell Fee

```text
sellFeeQuoteValue
=
grossSellQuoteAmount × feeRate
```

净收入由 05F 统一：

```text
gross sell
- fee
```

---

# 27. Fee Rate

FeeRate 必须：

```text
configured
snapshotted
versioned
```

不得硬编码 Binance 当前费率。

---

# 28. Fee Rate Meaning

统一：

```text
0.001 = 0.1%
```

---

# 29. Fee Source

Backtest Fill：

```text
source = BACKTEST_SIMULATOR
```

Fee 必须标明：

```text
SIMULATED
```

不能冒充 Exchange actual fee。

---

# 30. Full Fill Policy

V1：

```text
FULL_FILL
```

Eligibility/normalization 成功后：

```text
one Order
one Fill
Order FILLED
```

---

# 31. Why Full Fill First

初始目标是验证：

```text
strategy logic
capital allocation
exit logic
PnL
```

而不是模拟微观流动性。

---

# 32. Domain Still Supports Partial Fill

05D 的：

```text
PARTIALLY_FILLED
```

仍保留。

未来 simulator 可增加：

```text
VOLUME_CONSTRAINED
```

而无需修改 Order Domain。

---

# 33. Volume-Constrained Future

未来模型可能：

```text
maxFillQuantity
=
klineVolume × participationRate
```

但 V1 不实现，因为 OHLCV bar 无法可靠还原真实订单簿成交路径。

---

# 34. Exchange Rules

Backtest 应使用：

```text
SymbolTradingRulesSnapshot
```

至少：

```text
stepSize
minQty
maxQty
minNotional
```

---

# 35. Historical Exchange Rules Problem

真实 Exchange rules 会随时间变化。

V1 可以使用 Run 固定：

```text
rules snapshot
```

但必须记录这一假设。

---

# 36. Rules Revision

ExecutionModel/Run 保存：

```text
symbolTradingRulesRevision
```

避免以后规则变化导致旧 Run 无法解释。

---

# 37. No Current-Live Rule Leakage

Backtest 不能在每次重跑时偷偷读取“今天 Binance 最新规则”而不记录。

否则历史结果会漂移。

---

# 38. Min Quantity

Normalization 后：

```text
quantity >= minQty
```

否则模拟订单拒绝/Eligibility fail。

---

# 39. Min Notional

使用：

```text
normalizedQuantity × relevant price
```

检查：

```text
>= minNotional
```

---

# 40. Eligibility Ownership

基础 Exchange rule eligibility 优先在 05C：

```text
TradeEligibility
```

完成。

Simulator 仍做防御性结构校验，但不要维护另一套冲突规则。

---

# 41. Capital Ownership

BacktestExecutionGateway 不自己维护：

```text
availableCapital
```

资金由正式：

```text
Portfolio
CapitalReservation
```

管理。

---

# 42. Position Ownership

Gateway 不直接：

```text
position.setQuantity(...)
```

Fill 通过正式 Fill application 更新 Position。

---

# 43. PnL Ownership

Gateway 不计算最终：

```text
realizedPnL
```

由 05F：

```text
PositionPnLCalculator / settlement
```

完成。

---

# 44. Order Model

Backtest 使用 05D 标准：

```text
Order
```

状态正常：

```text
CREATED
→ SUBMITTING
→ SUBMITTED
→ FILLED
```

---

# 45. Fill Model

使用标准：

```text
Fill
```

至少：

```text
fillId
orderId
symbol
side
quantity
price
quoteAmount
feeAmount
feeAsset
feeQuoteValue
executedAt
receivedAt
source
```

---

# 46. Simulated Fee Amount

V1 feeAsset=quoteAsset：

```text
feeAmount = feeQuoteValue
```

---

# 47. Execution Time

SAME_EVENT_CLOSE：

```text
Fill.executedAt
=
currentKline.closeTime
```

---

# 48. Processing Time

Backtest：

```text
Fill.receivedAt
=
ReplayQspClock.now()
```

在 SAME_EVENT_CLOSE 模型中通常相同。

仍保留语义区别。

---

# 49. Stable Simulated Fill Identity

建议业务 key：

```text
backtestRunId
+ orderId/orderBusinessKey
+ fillSequence
```

V1：

```text
fillSequence = 1
```

---

# 50. Idempotency

同一：

```text
ExecutionRequest
```

重复 execute：

```text
one logical Order
one logical Fill
```

---

# 51. Retry

Backtest 不存在真实网络“不知道交易所是否收到”的问题。

但应用 crash/replay 仍可能重复调用。

必须靠 persistence/business key 幂等。

---

# 52. Randomness

V1：

```text
none
```

因此同一 input 必须得到同一经济 Fill 结果。

---

# 53. Future Randomness

若未来：

```text
random slippage
partial fill probability
latency distribution
```

必须：

```text
randomSeed
```

进入 ExecutionModelSnapshot。

---

# 54. Determinism Definition

固定：

```text
ExecutionRequest
Current Market Context
ExecutionModelSnapshot
SymbolTradingRulesSnapshot
```

必须得到相同：

```text
side
fill price
quantity
quote amount
fee
execution time
```

---

# 55. IDs vs Economic Determinism

数据库 UUID 可不同。

Determinism 验证主要比较：

```text
ordered economic execution facts
```

不是随机 UUID。

---

# 56. Execution Evidence

建议：

```text
BacktestExecutionEvidence
├── executionModelVersion
├── referencePolicy
├── referencePrice
├── slippageRate
├── fillPrice
├── feeRate
├── rawQuantity
├── normalizedQuantity
├── fillQuoteAmount
├── feeQuoteValue
├── rulesRevision
└── replayTime
```

---

# 57. Persist Evidence

可以：

```text
Order execution_evidence_json
```

或独立：

```text
backtest_execution_record
```

V1 推荐避免额外表，若 Order/Fill audit 字段足够则使用 JSON evidence。

---

# 58. Backtest Run Binding

每个模拟 Order 必须能追溯：

```text
backtestRunId
datasetRevisionId
executionModelSnapshotId
```

可直接字段或通过 Intent/Run 关系。

---

# 59. No Live Leakage

BacktestExecutionGateway 永远不得：

```text
call Binance private API
read Live Account balance
modify Live Portfolio
consume Live SignalState
```

---

# 60. Portfolio Isolation

每个 Run 使用独立：

```text
virtual Portfolio
```

例如：

```text
initialCapital = 20,000 USDT
```

---

# 61. Run A/B Isolation

两个 Run 即使：

```text
same StrategyVersion
same Dataset
```

也必须拥有独立：

```text
capital
positions
orders
fills
signal state
```

---

# 62. Strategy Version Binding

Backtest Execution 不自行选择 StrategyVersion。

它继承：

```text
BacktestRun frozen StrategyVersion
```

---

# 63. Historical Decision Timing

ExecutionRequest 产生于 Kline N：

SAME_EVENT_CLOSE：

```text
fill on N.close
```

不能由于数据库写入稍晚而使用：

```text
N+1 price
```

---

# 64. Slippage Application Ordering

BUY：

```text
referencePrice
→ apply slippage
→ derive quantity from budget
→ normalize quantity
→ calculate quote
→ calculate fee
```

SELL：

```text
referencePrice
→ apply slippage
→ normalize requested quantity
→ calculate quote
→ calculate fee
```

顺序必须固定。

---

# 65. Financial Math

统一使用：

```text
BigDecimal
FinancialMathPolicy
```

---

# 66. Division Scale

计算：

```text
budget / fillPrice
```

必须使用足够高内部 scale，再按：

```text
stepSize
```

normalize。

不要先过早 round 到资产显示精度。

---

# 67. Rounding Residual

BUY 未用 quote：

```text
reservation
-
(fillQuote + fee)
```

必须释放。

---

# 68. Dust

SELL normalize 后若剩余不可交易：

```text
do not silently mark zero
```

保留 Position dust。

这与 05B/05D 一致。

---

# 69. Full Close Semantics

只有实际模拟 Fill 后：

```text
remainingQuantity == 0
```

才：

```text
Position CLOSED
```

---

# 70. Backtest Rejection

Simulator 可产生：

```text
REJECTED
```

用于：

```text
invalid request
rule violation discovered defensively
unsupported order type
```

但正常资金/position eligibility 应在上游被挡住。

---

# 71. Supported Order Types

V1 正式支持：

```text
MARKET
```

LIMIT 可保留 Domain enum，但 Backtest Simulator V1 可以：

```text
reject unsupported
```

---

# 72. Why Not Fake LIMIT

LIMIT fill 需要：

```text
bar path ambiguity
price touch semantics
gap behavior
```

如果没有正式模型，不能简单“low <= price 就成交”并假装准确。

---

# 73. Future LIMIT Model

未来必须明确：

```text
touch policy
gap policy
fill timing
bar path assumption
volume constraint
```

再启用。

---

# 74. Bar Ambiguity

OHLC 无法知道同一 Kline 内：

```text
high happened before low
or low before high
```

因此 V1 不实现依赖 intrabar path 的复杂执行。

---

# 75. Same-Bar Decision Constraint

Strategy 在 Kline close 才决策。

因此 SAME_EVENT_CLOSE 模型只允许：

```text
fill at close-derived price
```

不能回头利用该 Kline：

```text
high/low
```

寻找更优成交。

---

# 76. No Favorable Fill Bias

禁止：

BUY：

```text
fill at Kline low
```

SELL：

```text
fill at Kline high
```

这是典型 Look-Ahead/optimistic bias。

---

# 77. Slippage Sign Test

必须验证：

```text
BUY fillPrice >= referencePrice
SELL fillPrice <= referencePrice
```

当 slippageRate >= 0。

---

# 78. Zero Slippage Baseline

```text
slippageRate = 0
```

则：

```text
fillPrice = referencePrice
```

---

# 79. Extreme Slippage Guard

配置必须设置合理范围。

至少拒绝会造成：

```text
SELL fillPrice <= 0
```

的值。

---

# 80. Fee Guard

FeeRate：

```text
>= 0
```

并有合理上限。

---

# 81. Model Validation

Run 启动前验证：

```text
supported timing policy
supported price policy
supported fill policy
fee rate
slippage rate
rules snapshot
```

不能跑到中途才发现配置无效。

---

# 82. Snapshot Hash

对 resolved model config：

```text
canonical serialize
→ SHA-256 configHash
```

---

# 83. Model Version vs Config Hash

```text
modelVersion
```

表示算法语义。

```text
configHash
```

表示具体参数。

两者都要记录。

---

# 84. Execution Gateway State

V1 Gateway 本身应尽量：

```text
stateless
```

运行状态由：

```text
Run context
Order persistence
Portfolio
```

持有。

---

# 85. Pure Calculator Extraction

建议把模拟经济计算抽成纯组件：

```java
public interface BacktestFillCalculator {
    SimulatedFillPlan calculate(
        ExecutionRequest request,
        BacktestExecutionContext context
    );
}
```

---

# 86. SimulatedFillPlan

建议：

```text
SimulatedFillPlan
├── referencePrice
├── fillPrice
├── quantity
├── quoteAmount
├── feeAmount
├── feeAsset
├── feeQuoteValue
├── executedAt
└── evidence
```

---

# 87. Calculator Purity

`BacktestFillCalculator`：

```text
no DB
no Redis
no network
no wall clock
no AI
```

输入相同，输出相同。

---

# 88. Gateway Responsibility

Gateway/Application orchestration：

```text
idempotency
Order persistence
state transitions
Fill persistence
events
```

Calculator 只算模拟 Fill。

---

# 89. Failure Atomicity

如果 Fill calculation 成功但 persistence 失败：

retry 必须：

```text
same Order business key
same Fill economics
no duplicate accounting
```

---

# 90. Fill Application

与 05D 一致：

```text
persist Fill
→ update Order aggregates
→ apply Position
→ apply Portfolio
→ settle PnL when relevant
```

必须幂等。

---

# 91. Event Publication

可以发布标准：

```text
OrderCreatedEvent
OrderStatusChangedEvent
FillRecordedEvent
```

Event source/mode 明确为：

```text
BACKTEST
```

---

# 92. Synchronous Run

06A 已规定 V1 Run 内 sequential。

因此 Backtest Runner 可以同步调用：

```text
Trading → Gateway → Fill Application
```

以确保确定性。

仍使用相同领域组件。

---

# 93. No Async Race

V1 Backtest Run 内避免：

```text
async fill processing
parallel portfolio mutation
```

多个 Run 之间可以并行。

---

# 94. Persistence Strategy

Backtest 是否持久化每个 Order/Fill：

V1 推荐：

```text
yes
```

原因：

```text
audit
debug
research
determinism comparison
```

---

# 95. Scale Consideration

15m 初始规模不大。

未来大量参数实验可增加：

```text
compact execution trace
bulk persistence
retention policy
```

但 V1 先保证可解释。

---

# 96. Query

至少能按 Run 查询：

```text
Orders
Fills
rejected executions
execution evidence
```

---

# 97. Frontend/Research

Backtest Trade Detail 应能显示：

```text
signal time
reference price
slippage
fill price
quantity
fee
net PnL
execution model
```

---

# 98. Metrics

建议：

```text
qsp.backtest.execution.orders
qsp.backtest.execution.fills
qsp.backtest.execution.rejections
qsp.backtest.execution.fees
qsp.backtest.execution.slippage
```

Run-level经济 metrics 最终由 06D 计算。

---

# 99. Error Codes

建议：

```text
BACKTEST_EXECUTION_MODE_MISMATCH
BACKTEST_EXECUTION_MODEL_INVALID
BACKTEST_MARKET_CONTEXT_MISSING
BACKTEST_REFERENCE_PRICE_INVALID
BACKTEST_UNSUPPORTED_ORDER_TYPE
BACKTEST_INVALID_FEE_RATE
BACKTEST_INVALID_SLIPPAGE_RATE
BACKTEST_RULES_NOT_READY
BACKTEST_MIN_QTY_REJECTED
BACKTEST_MIN_NOTIONAL_REJECTED
BACKTEST_DUPLICATE_EXECUTION
BACKTEST_FILL_CALCULATION_FAILED
BACKTEST_FUTURE_DATA_ACCESS
```

---

# 100. Unit Tests — BUY

固定：

```text
budget
reference price
fee rate
slippage
step size
```

验证：

```text
fill price
normalized quantity
quote amount
fee
unused reservation
```

---

# 101. Unit Tests — SELL

固定：

```text
remaining quantity
reference price
fee rate
slippage
```

验证：

```text
fill price
quantity
gross proceeds
fee
```

---

# 102. Budget Invariant Test

任何 BUY：

```text
quoteAmount + feeQuoteValue
<= reserved budget
```

---

# 103. Slippage Test

```text
BUY +1%
SELL -1%
```

方向正确。

---

# 104. Fee Test

```text
feeRate = 0
feeRate = 0.001
```

验证精度。

---

# 105. Step Size Test

```text
raw qty = 0.012345
step = 0.0001
```

必须向下 normalize：

```text
0.0123
```

---

# 106. Min Notional Test

normalize 前满足，normalize 后不足：

最终必须：

```text
reject
```

---

# 107. No Look-Ahead Test

Kline N 触发 BUY。

修改 N+1：

```text
open/high/low/close
```

Fill N 不变化。

---

# 108. No Favorable Price Test

BUY 不使用：

```text
N.low
```

SELL 不使用：

```text
N.high
```

---

# 109. Determinism Test

同：

```text
request
context
model
rules
```

执行 100 次纯 calculator：

```text
same economics
```

---

# 110. Idempotency Test

同 ExecutionRequest 两次：

```text
one Order
one Fill
one Position mutation
one Portfolio mutation
```

---

# 111. Run Isolation Test

Run A Fill：

```text
does not alter Run B Portfolio/Position/Order
```

---

# 112. Live Isolation Test

Backtest：

```text
never invokes Binance private API
never changes Live state
```

---

# 113. Full Fill Test

V1 accepted Market Order：

```text
one Fill
Order FILLED
```

---

# 114. Unsupported Limit Test

LIMIT：

```text
explicit rejection
```

不能默默按 Market 执行。

---

# 115. PnL Parity Test

构造相同 Fill/Fee：

```text
Paper
Backtest
```

进入 05F Calculator：

```text
same PnL
```

---

# 116. Restart/Replay Idempotency Test

模拟 Fill persisted 后 Runner crash。

重进相同 ExecutionRequest：

```text
does not generate second Fill
```

---

# 117. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
Order
Fill
business keys
run scoping
NUMERIC precision
idempotency
```

---

# 118. Architecture Test

必须证明：

```text
BacktestExecutionGateway
```

不依赖：

```text
Binance private adapter
Live account repository
strategy.internal
portfolio.internal repository
```

---

# 119. Implementation Tasks

## Task 1 — Define BacktestExecutionModelSnapshot

包含：

```text
timing
price
fee
slippage
fill
rules
hash
```

## Task 2 — Implement Model Validation

Run 前验证所有参数。

## Task 3 — Implement BacktestFillCalculator

纯确定性计算。

## Task 4 — Implement BacktestExecutionGateway

实现统一 ExecutionGateway。

## Task 5 — Integrate SymbolTradingRulesSnapshot

固定 Run 使用的规则 revision。

## Task 6 — Integrate Order/Fill

复用 05D 标准模型。

## Task 7 — Integrate Portfolio/Position/PnL

不复制业务公式。

## Task 8 — Implement Idempotency

ExecutionRequest 不重复成交。

## Task 9 — Persist Execution Evidence

支持 Run 级审计。

## Task 10 — Add Tests

覆盖：

```text
budget
slippage
fee
rules
look-ahead
determinism
idempotency
isolation
PnL parity
```

---

# 120. Acceptance Criteria

完成本规格后必须满足：

1. BacktestExecutionGateway 实现 ExecutionGateway。
2. Gateway 只接受 BACKTEST。
3. Backtest 不复制 Strategy Runtime。
4. Backtest 不复制 Signal Engine。
5. Backtest 不复制 PnL Calculator。
6. Backtest 不直接修改 Position。
7. Backtest 不直接维护 Portfolio capital。
8. Backtest 使用标准 Order。
9. Backtest 使用标准 Fill。
10. ExecutionModelSnapshot immutable。
11. ExecutionModel 有 modelVersion。
12. ExecutionModel 有 configHash。
13. V1 timing policy 为 SAME_EVENT_CLOSE。
14. V1 price policy 为 CURRENT_CLOSED_KLINE_CLOSE。
15. V1 fill policy 为 FULL_FILL。
16. V1 fee 为 FIXED_RATE。
17. V1 slippage 为 FIXED_RATE。
18. V1 默认无 randomness。
19. Fill N 不访问 N+1。
20. BUY 不使用 Kline low 获取有利成交。
21. SELL 不使用 Kline high 获取有利成交。
22. BUY slippage 增加价格。
23. SELL slippage 降低价格。
24. slippageRate 使用 BigDecimal。
25. feeRate 使用 BigDecimal。
26. 0.001 表示 0.1%。
27. BUY 总 budget 包含 fee。
28. BUY 不突破 reservation。
29. 未使用 reservation 被释放。
30. SELL 使用 authoritative remaining quantity。
31. Quantity 按 stepSize 向下 normalize。
32. normalize 后重新检查 minQty。
33. normalize 后重新检查 minNotional。
34. SymbolTradingRules revision 被固定。
35. 重跑不偷偷读取当前 Live rules。
36. Simulator 不实现另一套 Eligibility。
37. Simulator 不实现另一套 PnL。
38. V1 accepted Market Order 产生一个 Fill。
39. Domain 仍支持未来 Partial Fill。
40. V1 不假装支持不完整 LIMIT 模型。
41. Unsupported LIMIT 明确拒绝。
42. Fill source=BACKTEST_SIMULATOR。
43. 模拟 Fee 明确标记。
44. Fill.executedAt 使用 replay event time。
45. Backtest 使用 ReplayQspClock。
46. 同一 ExecutionRequest 幂等。
47. Crash/retry 不重复 Fill。
48. Run A/B 状态隔离。
49. Backtest 不访问 Live Portfolio。
50. Backtest 不访问 Live Account balance。
51. Backtest 不调用 Binance private API。
52. BacktestFillCalculator 是 pure。
53. Calculator 不访问 DB。
54. Calculator 不访问 Redis。
55. Calculator 不访问 Network。
56. Calculator 不访问 wall clock。
57. Calculator 不调用 AI。
58. 固定 input 产生固定经济结果。
59. UUID 差异不影响经济 determinism 判断。
60. Order/Fill 可按 backtestRunId 审计。
61. Execution Evidence 保存 reference/slippage/fee/rules。
62. BUY Budget Invariant Test 通过。
63. SELL Calculation Test 通过。
64. Step Size Test 通过。
65. Min Notional Test 通过。
66. No Look-Ahead Test 通过。
67. No Favorable Price Test 通过。
68. Determinism Test 通过。
69. Idempotency Test 通过。
70. Run Isolation Test 通过。
71. Live Isolation Test 通过。
72. Unsupported Limit Test 通过。
73. PnL Parity Test 通过。
74. Restart Idempotency Test 通过。
75. PostgreSQL Testcontainers 测试通过。
76. Spring Modulith Architecture Test 通过。
77. `mvn test` / `mvn verify` 通过。

---

# 121. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

BacktestExecutionModelSnapshot:
- ...

Model validation:
- ...

BacktestFillCalculator:
- ...

BacktestExecutionGateway:
- ...

Price / timing policy:
- ...

Fee / slippage:
- ...

Exchange rules:
- ...

Order / Fill integration:
- ...

Portfolio / Position / PnL integration:
- ...

Idempotency:
- ...

Execution evidence:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-06C:
- BacktestRun lifecycle
- orchestration
- deterministic run comparison
- failure/restart policy

Deferred to QSP-06D:
- metrics
- evaluator
- reports

Future execution models:
- NEXT_BAR_OPEN
- LIMIT
- volume-constrained partial fill
- randomized seeded slippage
- latency simulation

TODO:
- ...

Blockers:
- ...
```

---

# 122. Final Constraint

Backtest Execution 必须是：

```text
a deterministic execution adapter
```

而不是：

```text
a second trading system
```

V1 正式执行假设固定为：

```text
Decision on closed Kline N
→ Market Order
→ Fill using N close as reference
→ deterministic side-aware slippage
→ deterministic fee
→ FULL_FILL
```

所有假设都必须进入：

```text
BacktestExecutionModelSnapshot
```

并随 Run 固定。

禁止任何乐观成交：

```text
BUY at candle low
SELL at candle high
use future bar
ignore fee
ignore slippage without declaring zero
ignore exchange minimums
```

最终：

```text
same historical facts
+ same strategy
+ same config
+ same execution model
+ same rules
=
same economic Order/Fill sequence
```

这才是 QSP 后续 Backtest Runner、Metrics、Experiment 与 Walk-Forward 可以信赖的执行基础。
