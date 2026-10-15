# QSP-05C Trade Eligibility 与 Trading Intent v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `trading`  
> **Capability**: Trading Intent / Trade Eligibility / Execution Admission  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.trading`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`

---

# 1. Objective

本文件定义 QSP 从：

```text
StrategyDecision
```

到：

```text
ExecutionRequest
```

之间的交易准入层。

核心链：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Capital / Position Reservation
→ ExecutionRequest
→ Order
```

本层必须回答：

> 策略“想做”的动作，在当前真实运行状态下是否允许进入执行系统？

---

# 2. Fundamental Separation

必须永久保持：

```text
StrategyDecision
≠
TradingIntent
≠
TradeEligibility
≠
ExecutionRequest
≠
Order
```

例如：

```text
StrategyDecision = BUY
```

但：

```text
TradeEligibility = REJECTED
Reason = NO_AVAILABLE_CAPITAL
```

则：

```text
no Order
```

同时原始 BUY Decision 不被改写。

---

# 3. Why This Layer Exists

Strategy Runtime 不应知道：

```text
Binance filters
actual current capital race
live safety switch
account reconciliation
position already exiting
exchange minimum notional
```

这些都是执行前约束。

因此必须有统一：

```text
TradeEligibilityService
```

---

# 4. Scope

本规格包含：

```text
TradingIntent
Intent identity
Intent lifecycle
Decision → Intent mapping
TradeEligibilityService
eligibility context
BUY checks
SELL checks
Market readiness
Account readiness
Reconciliation readiness
Live trading switch
capital check
position limit
position sellability
exchange rule pre-check
reservation sequencing
idempotency
persistence
events
tests
```

---

# 5. Non-Goals

本规格不实现：

```text
exchange order API
Order state machine
Fill model
fee model
Paper fill simulation
exact PnL formula
```

这些由：

```text
05D
05E
05F
```

定义。

---

# 6. TradingIntent

TradingIntent 表示：

> Trading 模块接受并规范化后的“拟执行交易动作”。

建议：

```text
TradingIntent
├── tradingIntentId
├── strategyDecisionId
├── portfolioId
├── strategyVersionId
├── symbol
├── action
├── targetPositionId nullable
├── requestedQuoteAmount nullable
├── requestedQuantity nullable
├── executionMode
├── state
├── createdAt
└── updatedAt
```

---

# 7. TradingAction

V1：

```text
OPEN_POSITION
CLOSE_POSITION
```

不要直接使用：

```text
BUY
SELL
```

作为业务 Intent 名称，因为 Intent 表达的是 Position 生命周期动作。

ExecutionRequest 再映射 Exchange side。

---

# 8. Decision Mapping

映射：

```text
StrategyDecision.BUY
→ OPEN_POSITION

StrategyDecision.SELL
→ CLOSE_POSITION
```

以下不创建 TradingIntent：

```text
HOLD
SKIP
NO_ACTION
```

---

# 9. Intent Identity

使用：

```text
UUID tradingIntentId
```

并对：

```text
strategyDecisionId
+ targetPositionId
+ action
```

建立稳定逻辑幂等语义。

---

# 10. BUY Intent

`OPEN_POSITION`：

```text
targetPositionId initially absent
```

在 Eligibility 成功并进入执行准备阶段后：

```text
allocate PositionId
```

然后创建：

```text
PENDING_ENTRY Position
```

---

# 11. SELL Intent

`CLOSE_POSITION` 必须：

```text
targetPositionId != null
```

且目标必须与 StrategyDecision 一致。

---

# 12. Intent State

建议：

```text
CREATED
CHECKING
ELIGIBLE
REJECTED
RESERVED
SUBMITTED
COMPLETED
CANCELLED
FAILED
```

注意：

```text
SUBMITTED/COMPLETED
```

是 Trading orchestration 状态，不替代 Order 状态。

---

# 13. State Simplicity

如果实现阶段认为：

```text
CHECKING
```

没有持久化价值，可以省略。

但必须至少区分：

```text
CREATED
ELIGIBLE/REJECTED
RESERVED
SUBMITTED
terminal state
```

不要只存 boolean：

```text
executed
```

---

# 14. TradeEligibility

建议结果：

```text
TradeEligibilityResult
├── eligible
├── primaryReasonCode
├── reasonCodes
├── checkedAt
├── evidence
└── normalizedExecutionCandidate
```

---

# 15. Eligibility Is Deterministic Over Facts

给定同一组：

```text
Intent
Market readiness
Account readiness
Portfolio facts
Position facts
Trading runtime config
Exchange rules
```

应得到相同 Eligibility 结果。

但由于这些事实会变化，执行前必须使用最新事实重新检查。

---

# 16. Eligibility Reason Codes

至少：

```text
ELIGIBLE
MARKET_DATA_NOT_READY
ACCOUNT_NOT_READY
RECONCILIATION_IN_PROGRESS
LIVE_TRADING_DISABLED
SYMBOL_DISABLED
STRATEGY_NOT_EXECUTABLE
NO_AVAILABLE_CAPITAL
POSITION_LIMIT_REACHED
INSUFFICIENT_ORDER_AMOUNT
POSITION_NOT_FOUND
POSITION_NOT_SELLABLE
POSITION_ALREADY_EXITING
SYMBOL_MISMATCH
STRATEGY_VERSION_MISMATCH
EXCHANGE_RULE_NOT_READY
EXCHANGE_FILTER_REJECTED
INVALID_TRADING_INTENT
```

---

# 17. No Giant Risk Module

V1 不创建：

```text
risk microservice
enterprise risk engine
rule DSL
```

把轻量：

```text
TradeEligibilityService
```

放在：

```text
trading.application
```

即可。

当真实风险规则复杂后再抽取独立 Risk Module。

---

# 18. Eligibility Checks Order

推荐按“廉价、基础、安全”顺序：

```text
1. Intent validity
2. execution mode / live switch
3. strategy/symbol enabled
4. Market readiness
5. Account/reconciliation readiness
6. Position facts
7. Portfolio capital / position slots
8. Exchange filters
9. final reservation / admission
```

但最终正确性不能依赖单纯检查顺序。

---

# 19. Market Readiness

新 Live BUY 必须要求：

```text
MarketReadiness = READY
```

如果：

```text
DISCONNECTED
BACKFILLING
RECONCILING
STALE
INCONSISTENT
```

拒绝新 Live BUY。

---

# 20. SELL During Market Degradation

SELL 涉及已有风险敞口，不能机械采用：

```text
Market not READY → block all SELL
```

V1 应区分：

```text
new exposure
vs
reduce exposure
```

---

# 21. SELL Safety Policy

推荐：

```text
OPEN_POSITION
→ strict Market READY

CLOSE_POSITION
→ requires enough trustworthy execution context,
   but may be allowed under a controlled degraded-market policy
```

具体 Live Exchange execution 规则后续完善。

V1 至少不能因恢复状态而停止管理 Position。

---

# 22. Account Readiness

Live Execution 必须检查：

```text
AccountReadiness
```

例如：

```text
account snapshot loaded
credentials valid
exchange account reachable
```

Paper/Backtest 不依赖真实 Account。

---

# 23. Reconciliation

Live 新 BUY 必须要求：

```text
reconciliation ready
```

否则：

```text
RECONCILIATION_IN_PROGRESS
```

---

# 24. Existing Position Exit During Reconciliation

是否允许 SELL 必须采用显式安全策略。

V1 推荐：

```text
do not blindly block risk-reducing exit,
but require target Position and exchange holdings to be sufficiently reconciled
```

如果无法确认可卖数量：

```text
POSITION_NOT_SELLABLE
```

而不是猜。

---

# 25. Live Trading Switch

默认：

```text
LIVE_TRADING_ENABLED=false
```

当：

```text
executionMode = LIVE
```

且 switch=false：

```text
LIVE_TRADING_DISABLED
```

---

# 26. Non-Live Modes

以下模式不受真实 Live switch 阻止：

```text
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

但它们各自的 Execution Gateway 仍需遵守相同 Intent/Eligibility 业务模型。

---

# 27. Symbol Enabled

Trading Runtime Config 可包含：

```text
enabledSymbols
```

例如只允许：

```text
BTCUSDT
```

策略即使生成其他 Symbol BUY：

```text
SYMBOL_DISABLED
```

---

# 28. Strategy Executability

必须验证：

```text
StrategyVersion status
entry/exit management permission
```

例如：

```text
CHAMPION → may open new Live positions
RETIRED with old open positions → may close its own positions
RETIRED → no new entry
```

---

# 29. BUY Capital Check

BUY Intent 必须检查：

```text
availableCapital
```

及所需：

```text
requestedQuoteAmount
```

---

# 30. Capital Amount

早期默认：

```text
~2000 USDT
```

来自 Trading/Strategy config。

不得硬编码。

---

# 31. Capital Check Is Not Enough

不能：

```text
if available >= amount
  return eligible
```

然后稍后再非原子冻结。

必须在最终 admission 阶段：

```text
atomically reserve capital
```

---

# 32. Position Limit

BUY 必须检查：

```text
activePositionCount < maxActivePositions
```

早期默认：

```text
10
```

但配置化。

---

# 33. Position Slot Race

两个并发 BUY：

```text
active = 9
max = 10
```

不能都通过并最终变成：

```text
11
```

Position slot admission 必须与 Position 创建/Reservation 有数据库并发保护。

---

# 34. Capital + Slot Atomicity

理想 BUY Admission：

```text
check/reserve capital
check/reserve position slot
allocate Position
```

必须作为一个明确事务编排。

不能发生：

```text
capital frozen
but no position
```

后永久泄漏。

失败必须可补偿/回滚。

---

# 35. BUY Admission Result

Eligibility 成功后建议产生：

```text
TradeAdmission
├── tradingIntentId
├── capitalReservationId
├── positionId
├── normalizedQuoteAmount
└── admittedAt
```

再创建 ExecutionRequest。

---

# 36. SELL Position Existence

SELL 必须确认：

```text
Position exists
```

否则：

```text
POSITION_NOT_FOUND
```

---

# 37. SELL Ownership

目标 Position 必须匹配：

```text
portfolio
symbol
originating strategyVersion
```

根据 05B 的管理规则。

不允许 V2 随意关闭 V1 Position。

---

# 38. SELL State

默认可退出：

```text
OPEN
DEEP_HOLD
```

不可重复退出：

```text
PENDING_EXIT
```

终态：

```text
CLOSED
CANCELLED
FAILED
```

不可 SELL。

---

# 39. PENDING_EXIT

如果 Position 已：

```text
PENDING_EXIT
```

返回：

```text
POSITION_ALREADY_EXITING
```

不要创建第二个 SELL Order。

---

# 40. SELL Quantity

默认：

```text
requestedQuantity = position.remainingQuantity
```

但必须在 Execution 前按 Exchange Rules normalize。

V1 主要支持完整关闭 Position 的 Intent。

Partial Fill 是执行结果，不是默认 Partial Exit 策略。

---

# 41. Exchange Rule Snapshot

Trading 需要一个 Exchange-neutral：

```text
SymbolTradingRules
```

例如：

```text
tickSize
stepSize
minQty
maxQty
minNotional
pricePrecision
quantityPrecision
```

---

# 42. Exchange Rules Boundary

Binance adapter 负责获取/转换。

Trading Eligibility 只依赖 QSP：

```text
SymbolTradingRules
```

不能依赖 Binance DTO。

---

# 43. Rule Readiness

如果 Live 执行需要 Exchange Rules，但尚未加载：

```text
EXCHANGE_RULE_NOT_READY
```

不要用硬编码 precision 猜。

---

# 44. Quantity Normalization

Strategy Runtime 不做：

```text
stepSize rounding
```

Execution preparation 做。

例如：

```text
raw quantity
→ normalize down to valid stepSize
```

避免超出实际持仓。

---

# 45. Price Normalization

若 Order 类型需要指定价格：

```text
tickSize
```

在 Execution 层处理。

V1 如果主要 Market Order，仍要保留规则模型。

---

# 46. Minimum Notional

BUY/SELL normalized 后必须满足：

```text
minNotional
```

否则：

```text
INSUFFICIENT_ORDER_AMOUNT
```

或：

```text
EXCHANGE_FILTER_REJECTED
```

---

# 47. Dust

Position 剩余数量 normalize 后：

```text
quantity = 0
```

或 notional 太小：

不能提交无效 SELL。

返回：

```text
POSITION_NOT_SELLABLE
```

并保留真实 Position remainingQuantity。

---

# 48. Eligibility Evidence

拒绝结果应结构化记录：

```text
requiredCapital
availableCapital
activePositionCount
maxActivePositions
marketReadiness
accountReadiness
reconciliationStatus
positionState
normalizedQuantity
minNotional
```

只保存与原因相关的字段。

---

# 49. No Reason Message Logic

同 Strategy：

```text
Decision Reason
```

一样，Trading 使用：

```text
ReasonCode
```

而不是解析：

```text
"not enough money"
```

---

# 50. Intent Persistence

建议表：

```text
trading_intent
```

---

# 51. trading_intent Table

建议：

```text
id UUID PK
strategy_decision_id UUID NOT NULL
portfolio_id UUID NOT NULL
strategy_version_id UUID NOT NULL
symbol VARCHAR NOT NULL
action VARCHAR NOT NULL
target_position_id UUID NULL
requested_quote_amount NUMERIC NULL
requested_quantity NUMERIC NULL
execution_mode VARCHAR NOT NULL
state VARCHAR NOT NULL
primary_reason_code VARCHAR NULL
eligibility_evidence_json JSONB NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
row_version BIGINT NOT NULL
```

---

# 52. Intent Uniqueness

建议：

```text
UNIQUE(strategy_decision_id, action, normalized_target)
```

BUY target 为 null 时需处理 PostgreSQL NULL 唯一语义。

可使用：

```text
stable intent business key
```

避免重复。

---

# 53. Intent Immutability

以下创建后不可修改：

```text
strategyDecisionId
portfolioId
strategyVersionId
symbol
action
targetPositionId
executionMode
```

状态和执行关联可以推进。

---

# 54. Rejected Intent

Rejected Intent 应保留。

例如：

```text
BUY
→ NO_AVAILABLE_CAPITAL
```

对 Research 很重要。

不能直接丢弃。

---

# 55. Retry Semantics

同一 Decision 被 Eligibility 拒绝后，是否稍后自动重试？

V1 默认：

```text
no automatic retry of rejected BUY intent
```

因为原 Signal Edge 属于那个时点。

后续新的 Signal Edge/Decision 再产生新 Intent。

---

# 56. Why No Delayed BUY Retry

如果：

```text
12:45 BUY trigger
no capital
```

到了：

```text
15:00 capital available
```

自动执行旧 BUY 可能已脱离原市场条件。

因此不排队等待资金后补买。

---

# 57. SELL Retry

SELL 执行失败可能涉及已有 Position 风险。

其 retry 由：

```text
Order/Execution recovery
```

管理，而不是重新制造 StrategyDecision。

05D/Live specs 再定义。

---

# 58. Intent Creation Idempotency

同一：

```text
StrategyDecisionCreatedEvent
```

重复投递：

```text
one TradingIntent
```

---

# 59. Eligibility Idempotency

对同一个 Intent 重复检查：

如果尚未 Admission：

```text
may recompute from latest facts
```

但一旦：

```text
RESERVED/SUBMITTED
```

不能再次冻结资金或创建 Position。

---

# 60. Admission Is Stateful

区别：

```text
Eligibility Check
```

和：

```text
Admission Commit
```

前者是判断。

后者会：

```text
reserve capital
reserve position slot/create PENDING_ENTRY
mark Position PENDING_EXIT for SELL
```

因此 Admission 必须事务化/幂等。

---

# 61. BUY Admission

推荐编排：

```text
load Intent
→ ensure CREATED
→ evaluate latest eligibility
→ reserve capital
→ create PENDING_ENTRY Position
→ mark Intent RESERVED
→ create ExecutionRequest
```

如果同一 DB/模块边界无法单事务完成，必须有明确补偿和幂等恢复。

---

# 62. SELL Admission

推荐：

```text
load Intent
→ evaluate latest eligibility
→ atomically mark Position PENDING_EXIT
→ mark Intent RESERVED/ELIGIBLE
→ create ExecutionRequest
```

SELL 不需要 BUY capital reservation。

---

# 63. Cross-Module Transaction Caution

QSP 是 Modular Monolith，同 PostgreSQL。

可以由 Application orchestration 调用 Public Facades。

但不要：

```text
trading
→ portfolio internal repository
```

为了“方便事务”。

优先通过公开 Application API 定义原子业务操作。

---

# 64. ExecutionRequest

Eligibility/Admission 成功后生成：

```text
ExecutionRequest
├── executionRequestId
├── tradingIntentId
├── positionId
├── symbol
├── side
├── orderType
├── normalizedQuantity
├── normalizedQuoteAmount
├── executionMode
└── clientOrderKey
```

---

# 65. Side Mapping

```text
OPEN_POSITION
→ BUY

CLOSE_POSITION
→ SELL
```

但这个映射发生在 Trading Execution preparation。

---

# 66. Execution Gateway

05D/05E 使用统一：

```java
public interface ExecutionGateway {
    ExecutionResult execute(ExecutionRequest request);
}
```

实现：

```text
PaperExecutionGateway
BinanceExecutionGateway
BacktestExecutionGateway
ShadowExecutionGateway
```

---

# 67. Stable Client Order Key

ExecutionRequest 必须有稳定：

```text
clientOrderKey
```

重复提交时能够映射同一逻辑 Order。

不要每次 retry 生成完全无关联随机 key。

具体格式由 05D 定义。

---

# 68. Live Safety Double Check

即使 Strategy Decision 产生时 Market READY：

到 Admission 时也必须重新检查。

因为期间可能：

```text
disconnect
account stale
reconciliation start
capital consumed
position changed
live switch disabled
```

---

# 69. Pre-Submit Check

Live Execution Gateway 提交前可以再做极轻量：

```text
kill switch / connection / request validity
```

但不能复制整套 Eligibility 业务逻辑。

---

# 70. Kill Switch

未来可以增加：

```text
TRADING_KILL_SWITCH
```

V1 至少保留扩展点。

不要把 kill switch 混成 Strategy disabled。

---

# 71. Eligibility Policy Structure

可以实现为多个小 Check：

```text
IntentValidationCheck
ExecutionModeCheck
MarketReadinessCheck
AccountReadinessCheck
ReconciliationCheck
StrategyExecutionCheck
PortfolioCapitalCheck
PositionLimitCheck
PositionSellabilityCheck
ExchangeRuleCheck
```

由 Service 按固定顺序组合。

---

# 72. Avoid Over-Engineering

不要在 V1 构建：

```text
Drools
generic rules engine
dynamic scripting
```

普通 Java Policy/Check 足够。

---

# 73. Check Result

每个 Check 返回：

```text
PASS
REJECT
```

及：

```text
ReasonCode
Evidence
```

不要通过 exception 表示正常拒绝。

---

# 74. Fail Fast vs Collect All

交易准入推荐：

```text
fail on first decisive rejection
```

同时可保留少量已检查 Evidence。

原因：

```text
capital unavailable
```

时没必要继续做昂贵 Exchange validation。

但 Validation UI/Config 校验可以收集全部错误。

---

# 75. Authoritative Final Reason

`primaryReasonCode` 是第一个决定性拒绝原因。

检查顺序必须稳定，避免同一事实集随机返回不同原因。

---

# 76. Eligibility Snapshot

为了审计，可保存：

```text
eligibility evidence
checkedAt
```

到 TradingIntent。

但不要认为旧 Eligibility 结果永久有效。

Admission 必须基于当前状态。

---

# 77. Strategy Decision Remains Immutable

TradingIntent：

```text
REJECTED
```

不能修改：

```text
StrategyDecision.decisionType
```

---

# 78. Research Chain

必须支持：

```text
BUY Decision
→ OPEN_POSITION Intent
→ REJECTED
→ NO_AVAILABLE_CAPITAL
```

未来可以分析：

```text
missed opportunities due to capital saturation
```

---

# 79. Position Limit Research

同样：

```text
BUY Decision
→ POSITION_LIMIT_REACHED
```

可用于研究：

```text
max positions = 10
```

是否限制策略表现。

---

# 80. Live vs Paper Comparison

同一 Decision 在不同独立 Run 中可能：

```text
Paper eligible
Live rejected by reconciliation
```

必须保留 executionMode。

---

# 81. Time

使用：

```text
QspClock
```

记录：

```text
createdAt
checkedAt
admittedAt
updatedAt
```

Exchange time 由后续 Order/Fill fact 提供。

---

# 82. Precision

金额和数量：

```text
BigDecimal
```

Normalization 过程不得使用 double。

---

# 83. Rounding

Quantity：

```text
round down to stepSize
```

通常更安全，避免超卖。

Price 的 rounding 由 Order side/type 和 Exchange rule 明确决定。

不要全局一个 `setScale()`。

---

# 84. Exchange Rule Revision

如果 Exchange Rules 发生变化，Execution audit 应能知道使用了哪份：

```text
SymbolTradingRules snapshot/revision
```

V1 至少保存：

```text
rules loadedAt / version hash
```

或足够 Evidence。

---

# 85. Error Boundary

正常业务拒绝：

```text
TradeEligibilityResult.REJECTED
```

系统错误：

```text
DB unavailable
repository corruption
unexpected exception
```

应失败并记录，不要伪装：

```text
NOT_ELIGIBLE
```

---

# 86. Events

建议：

```text
TradingIntentCreatedEvent
TradingIntentRejectedEvent
TradeAdmittedEvent
ExecutionRequestedEvent
```

下游事件最小化。

---

# 87. Event Publication

必须：

```text
state committed
→ event consumable
```

按 Spring Modulith transaction event 模式。

---

# 88. Event Consumer Idempotency

Execution 对：

```text
ExecutionRequestedEvent
```

重复消费不得创建两个逻辑 Order。

05D 再强化。

---

# 89. Query API

至少：

```text
get TradingIntent
list TradingIntents
list rejected intents
list intents by StrategyDecision
list intents by Position
```

列表分页。

---

# 90. Filters

建议：

```text
action
state
reasonCode
symbol
strategyVersionId
executionMode
from
to
positionId
```

---

# 91. Frontend

Decision 详情应显示：

```text
StrategyDecision
↓
TradingIntent
↓
Eligibility
↓
ExecutionRequest / Order
```

如果被拒绝：

```text
ReasonCode
Evidence
```

必须可见。

---

# 92. Safety UI

LIVE Intent 必须显著：

```text
LIVE
```

不要与：

```text
PAPER
SHADOW
```

混淆。

---

# 93. Unit Tests: Mapping

至少：

```text
BUY → OPEN_POSITION
SELL → CLOSE_POSITION
HOLD → no Intent
SKIP → no Intent
NO_ACTION → no Intent
```

---

# 94. Unit Tests: BUY Eligibility

覆盖：

```text
market not ready
account not ready
reconciliation not ready
live disabled
symbol disabled
strategy retired for entry
no capital
position limit
exchange rules missing
min notional fail
fully eligible
```

---

# 95. Unit Tests: SELL Eligibility

覆盖：

```text
position missing
position closed
position already exiting
strategy version mismatch
symbol mismatch
dust/not sellable
valid OPEN
valid DEEP_HOLD
```

---

# 96. No-Capital Test

输入：

```text
BUY Decision
availableCapital = 0
```

结果：

```text
Intent REJECTED
reason = NO_AVAILABLE_CAPITAL
no Order
Decision remains BUY
```

---

# 97. Position Limit Test

```text
active = max
```

结果：

```text
POSITION_LIMIT_REACHED
```

不创建 PENDING_ENTRY Position。

---

# 98. Concurrency Capital Test

两个 Intent 竞争最后一份 Capital：

```text
exactly one admitted
```

另一个：

```text
NO_AVAILABLE_CAPITAL
```

---

# 99. Concurrency Slot Test

```text
active = 9
max = 10
```

两个并发 BUY：

```text
exactly one position slot admitted
```

---

# 100. Duplicate Decision Event Test

同一 StrategyDecision event 两次：

```text
one TradingIntent
```

---

# 101. Duplicate Admission Test

同一 Intent 两次 admission：

```text
one capital reservation
one PENDING_ENTRY Position
one ExecutionRequest
```

---

# 102. SELL Duplicate Test

同一 Position 两个并发 SELL Intent/Admission：

```text
only one marks PENDING_EXIT
```

另一个拒绝：

```text
POSITION_ALREADY_EXITING
```

---

# 103. Recovery State Test

Market：

```text
BACKFILLING
```

BUY：

```text
rejected MARKET_DATA_NOT_READY
```

历史恢复完成后，不自动重试旧 BUY。

---

# 104. Live Disabled Test

```text
LIVE_TRADING_ENABLED=false
```

Live BUY/SELL submission 不进入真实 Execution。

Paper 同配置：

```text
can continue
```

---

# 105. Retired Version Exit Test

V1：

```text
RETIRED
owns Position A
```

`CLOSE_POSITION A`：

```text
may be eligible
```

V1 新：

```text
OPEN_POSITION
```

必须拒绝：

```text
STRATEGY_NOT_EXECUTABLE
```

---

# 106. Exchange Filter Test

验证：

```text
stepSize
minQty
minNotional
```

Normalization 后再判断。

不要先用 raw quantity 通过，然后 normalized 后失效。

---

# 107. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
TradingIntent persistence
unique business key
rejected intent persistence
optimistic locking
concurrent admission
filters/pagination
```

---

# 108. Architecture Test

必须证明：

```text
trading
```

不能访问：

```text
portfolio.internal
strategy.internal
market.internal
```

只使用 Public API/Events。

---

# 109. Implementation Tasks

## Task 1 — Define TradingIntent

实现：

```text
TradingIntent
TradingAction
TradingIntentState
```

## Task 2 — Implement Decision Mapper

仅：

```text
BUY → OPEN_POSITION
SELL → CLOSE_POSITION
```

## Task 3 — Define Eligibility Model

实现：

```text
TradeEligibilityResult
EligibilityReasonCode
EligibilityEvidence
```

## Task 4 — Implement TradeEligibilityService

组合小型 checks，不构建大型 Risk Engine。

## Task 5 — Implement BUY Admission

原子处理：

```text
capital reservation
position slot
PENDING_ENTRY Position
```

## Task 6 — Implement SELL Admission

原子处理：

```text
position sellability
PENDING_EXIT
```

## Task 7 — Implement SymbolTradingRules

Exchange-neutral：

```text
stepSize
tickSize
minQty
maxQty
minNotional
precision
```

## Task 8 — Implement ExecutionRequest

Eligibility 成功后创建规范化执行请求。

## Task 9 — Implement Persistence / Events / Query

Flyway + jOOQ + Spring Modulith events。

## Task 10 — Add Tests

覆盖：

```text
mapping
BUY/SELL eligibility
capital/slot concurrency
idempotency
live safety
retired version exit
exchange normalization
architecture
```

---

# 110. Acceptance Criteria

完成本规格后必须满足：

1. StrategyDecision 与 TradingIntent 分离。
2. TradingIntent 与 Order 分离。
3. BUY 映射 OPEN_POSITION。
4. SELL 映射 CLOSE_POSITION。
5. HOLD 不创建 Intent。
6. SKIP 不创建 Intent。
7. NO_ACTION 不创建 Intent。
8. 同一 Decision 不重复创建 Intent。
9. Rejected Intent 被持久化。
10. Rejected Intent 不修改 StrategyDecision。
11. TradeEligibilityService 位于 Trading Application 层。
12. V1 不创建巨大 Risk Module。
13. V1 不引入规则 DSL/Drools。
14. Live BUY 要求 Market READY。
15. Live BUY 要求 Account READY。
16. Live BUY 要求 Reconciliation READY。
17. Live 默认受 LIVE_TRADING_ENABLED=false 保护。
18. Paper/Backtest/Shadow 不依赖 Live switch。
19. Symbol disabled 可拒绝。
20. Retired Version 不允许新 Entry。
21. Retired Version 可继续管理自己旧 Position 的 Exit。
22. BUY 检查 availableCapital。
23. BUY 最终通过原子 Reservation 防止资金 race。
24. BUY 检查 maxActivePositions。
25. Position slot 有并发保护。
26. Capital 与 Position slot admission 不留下孤儿状态。
27. SELL 必须指定 Position。
28. SELL Position 必须存在。
29. SELL 验证 Symbol。
30. SELL 验证 StrategyVersion ownership。
31. OPEN/DEEP_HOLD 可作为正常退出候选。
32. PENDING_EXIT 不重复创建 SELL。
33. CLOSED Position 不可再次 SELL。
34. Exchange rules 不泄漏 Binance DTO。
35. Strategy Runtime 不处理 stepSize/tickSize。
36. Quantity 在执行前 normalize。
37. minQty/minNotional 在 normalize 后检查。
38. Dust 不被伪造成 Position closed。
39. Exchange rules 未准备好时不猜 precision。
40. Eligibility 使用结构化 ReasonCode。
41. Eligibility Evidence 可审计。
42. 正常拒绝不用 Exception 表达。
43. 系统异常不伪装正常拒绝。
44. Admission 与 Eligibility Check 明确分离。
45. Admission 幂等。
46. BUY Admission 不重复冻结资金。
47. BUY Admission 不重复创建 Position。
48. SELL Admission 不重复进入 PENDING_EXIT。
49. ExecutionRequest 有稳定 clientOrderKey。
50. Trading 只访问其他模块 Public API。
51. Trading 不访问 portfolio.internal。
52. Trading 不访问 strategy.internal。
53. Trading 不访问 market.internal。
54. Intent 历史查询分页。
55. UI 可展示 Decision→Intent→Eligibility 链。
56. No-Capital Test 通过。
57. Capital Concurrency Test 通过。
58. Position Slot Concurrency Test 通过。
59. Duplicate Admission Test 通过。
60. Retired Version Exit Test 通过。
61. Exchange Filter Test 通过。
62. PostgreSQL Testcontainers 集成测试通过。
63. Spring Modulith Architecture Test 通过。
64. `mvn test` / `mvn verify` 通过。

---

# 111. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

TradingIntent:
- ...

Decision mapping:
- ...

TradeEligibility:
- ...

BUY admission:
- ...

SELL admission:
- ...

SymbolTradingRules:
- ...

ExecutionRequest:
- ...

Idempotency / concurrency:
- ...

Persistence / events:
- ...

Public API:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05D:
- Order lifecycle
- Fill
- fee model
- clientOrderId final format
- exchange execution recovery

Deferred to QSP-05E:
- PaperExecutionGateway

Deferred to QSP-05F:
- authoritative profit eligibility
- realized/unrealized PnL
- trailing profit calculation

TODO:
- ...

Blockers:
- ...
```

---

# 112. Final Constraint

QSP 的交易准入必须始终保持：

```text
Strategy says:
“I want to BUY / SELL.”

Trading asks:
“Is that action executable safely right now?”
```

因此：

```text
BUY Decision
+ NO_AVAILABLE_CAPITAL
=
BUY Decision remains true
TradingIntent rejected
No Order
```

而不是：

```text
rewrite BUY into NO_ACTION
```

同样：

```text
SELL Decision
```

必须针对：

```text
one explicit QSP Position
```

进行 sellability、ownership、quantity 和 Exchange Rule 检查，而不是对 Exchange 聚合资产余额执行 `sell all`。

最终执行链固定为：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Admission
→ ExecutionRequest
→ Order
→ Fill
```

这条边界是后续 Paper、Backtest、Live Execution 能共享同一策略语义，同时保持真实交易安全性的核心。
