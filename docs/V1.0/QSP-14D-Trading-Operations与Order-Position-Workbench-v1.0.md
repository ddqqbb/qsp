# QSP-14D Trading Operations 与 Order / Position Workbench v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Trading Operations / Portfolio / Orders / Fills / Positions / Execution Lineage / Recovery-Oriented Operator Workbench  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/trading/portfolio`
> - `/trading/positions`
> - `/trading/positions/:positionId`
> - `/trading/orders`
> - `/trading/orders/:orderId`
> - `/trading/fills`
> - `/trading/fills/:fillId`
> - `/trading/intents`
> - `/trading/intents/:tradingIntentId`
> - `/trading/execution-requests`
> - `/trading/execution-requests/:executionRequestId`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05E-Paper-Execution-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12O-Data-Integrity-Reconciliation与Repair-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14C-Market-Monitoring与Kline-Workbench-v1.0.md`

---

# 1. Objective

Trading Operations 是 QSP 最接近真实资金与 Exchange side effect 的 Operator Console 区域。

这里最危险的 UI 错误不是“页面不好看”，而是把不同层次的交易事实混成一个简单的“买 / 卖 / 成交”概念。

例如：

```text
StrategyDecision = OPEN_POSITION
→ UI显示“已买入”
```

但真实链路可能停在：

```text
TradingIntent created
→ TradeEligibility denied
→ no ExecutionRequest
→ no Order
→ no Fill
→ no Position
```

又例如：

```text
Order.status = UNKNOWN
→ UI显示“下单失败”
→ Operator点击 Retry
→ 生成新的clientOrderId
→ Exchange上出现重复真实订单
```

或者：

```text
Order PARTIALLY_FILLED
→ UI把Position当成已完整建立
→ available/frozen/position capital显示错误
```

再或者：

```text
Fill fee由Exchange实际返回
→ UI仍按配置feeRate重新估算
→ PnL与backend账本不一致
```

以及：

```text
Champion升级到StrategyVersion V2
→ UI把仍然OPEN的V1 Position标为“V2持仓”
→ Exit逻辑追溯错误
```

因此 14D 正式建立：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility / RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Order
→ Exchange Observation
→ Fill
→ Position
→ Portfolio / PnL
→ Recovery / Reconciliation / Audit
```

并提供：

```text
Portfolio Workbench
Order Workbench
Fill Explorer
Position Workbench
Trading Intent Explorer
Execution Request Explorer
Cross-Entity Timeline
Market Context Deep Link
StrategyVersion Lineage
Recovery / Incident Linkage
```

核心原则：

> **Trading Operations Console 必须展示真实交易因果链和经济事实；它不能通过一个“Buy/Sell”按钮绕过 StrategyDecision、TradeEligibility、RiskAdmission、ExecutionRequest 与稳定 Order identity。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Signal
≠ Signal Edge

Signal Edge
≠ StrategyDecision

StrategyDecision
≠ TradingIntent

TradingIntent
≠ TradeEligibility PASS

TradeEligibility PASS
≠ RiskAdmission PASS

RiskAdmission PASS
≠ ExecutionRequest Submitted

ExecutionRequest
≠ Order

Order
≠ Fill

Order FILLED
≠ Fill Detail Can Be Invented

Fill
≠ Position

Exchange Balance
≠ QSP Position

Position
≠ Exchange Order

Position
≠ Current Champion

Position StrategyVersion
≠ Current Champion StrategyVersion

Available Capital
≠ Exchange Free Balance

Frozen Capital
≠ Position Capital

Position Capital
≠ Unrealized PnL

Cost Basis
≠ Market Value

Realized PnL
≠ Unrealized PnL

Gross Sell Proceeds
≠ Net Sell Income

Configured feeRate
≠ Actual Fill Fee

Order Created
≠ Exchange Accepted

SUBMITTING
≠ SUBMITTED

UNKNOWN
≠ FAILED

UNKNOWN
≠ RETRYABLE_WITH_NEW_ID

PARTIALLY_FILLED
≠ FILLED

Cancel Requested
≠ Cancelled

Cancelled
≠ No Fill Ever Happened

Position CLOSED
≠ Order CANCELLED

DEEP_HOLD
≠ Failed Position

NO_CAPITAL
≠ Risk Rejection

Entry Block
≠ Execution Halt

Execution Halt
≠ Liquidation Command

Reconciliation Mismatch
≠ Automatic Repair

Operator Refresh
≠ Exchange Query Command

UI Retry
≠ Safe Trading Retry

Browser Timeout
≠ Server Did Nothing

Frontend optimistic state
≠ Exchange truth

SSE Delivery
≠ Exactly Once

Timeline Order
≠ Database Insert Order
```

---

# 3. Canonical Trading Chain

所有 Trading UI 必须围绕以下 canonical chain：

```text
Closed Kline
→ Indicator
→ Signal
→ Signal Edge
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Order
→ Exchange
→ Fill
→ Position
→ Portfolio
→ PnL
```

---

# 4. Core Invariants

必须永久成立：

```text
frontend
must not create arbitrary manual OPEN_POSITION orders

frontend
must not create arbitrary manual CLOSE_POSITION orders

frontend
must not bypass TradingIntent

frontend
must not bypass TradeEligibility

frontend
must not bypass RiskAdmission

frontend
must not bypass ExecutionRequest

frontend
must not directly call Exchange

frontend
must not invent Order state

frontend
must not infer Fill from Order state

frontend
must not infer Position from Exchange balance

frontend
must not calculate authoritative PnL

frontend
must not recalculate actual Fill fee

frontend
must not release capital reservation locally

frontend
must not retry UNKNOWN Order with a new clientOrderId

frontend
must not treat UNKNOWN as FAILED

frontend
must not treat PARTIALLY_FILLED as FILLED

frontend
must not hide partial fill quantities

frontend
must preserve StrategyVersion lineage

frontend
must preserve Decision → Intent → Request → Order lineage

frontend
must preserve Order → Fill lineage

frontend
must preserve Position → entry/exit Fill lineage

frontend
must distinguish entry and exit side effects

frontend
must distinguish Paper / Shadow / Live / Backtest contexts

frontend
must make Production environment persistent

frontend
must make Live / Guard / Restriction persistent

frontend
must show exact source timestamps

frontend
must show stale/unknown projections explicitly

all financial values
must preserve DecimalString precision

all business mutations
must be typed, idempotent and backend-authorized

all production side-effect mutations
must be explicit Human actions where allowed

allowed operator action
must never expand beyond formal 10C/10D/10E authority

read-only page load
must not trigger Exchange operation

read-only refresh
must not trigger Exchange operation

opening an UNKNOWN Order
must not query/retry Exchange as a side effect unless using an explicit governed recovery command

system state recovery
must be driven by existing domain recovery mechanisms, not UI heuristics
```

---

# 5. Scope

本规格定义：

```text
Trading IA
Portfolio Page
Position List
Position Detail
Order List
Order Detail
Fill List
Fill Detail
Trading Intent List/Detail
Execution Request List/Detail
Trading Lineage Graph
Cross-Entity Timeline
Capital Summary
Position Lifecycle
Partial Fill Visualization
Order Recovery State Visualization
UNKNOWN Order UX
Order Cancel UX Boundary
PnL Presentation
Fee Presentation
StrategyVersion Provenance
Market Context Links
Risk / Reconciliation Links
Incident / Audit Links
Permissions
API Contracts
SSE Updates
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 6. Non-Goals

V1 不实现：

```text
manual discretionary order terminal
manual market-buy button
manual market-sell button
manual arbitrary limit order entry
drag-to-edit exchange order
copy trading
batch manual trading
portfolio optimizer
tax accounting
multi-broker OMS
exchange wallet management
withdrawal/deposit UI
manual fee override
manual PnL override
browser-side Position reconstruction
browser-side risk engine
browser-side reconciliation
```

---

# 7. Trading Routes

正式：

```text
/trading/portfolio
/trading/positions
/trading/positions/:positionId
/trading/orders
/trading/orders/:orderId
/trading/fills
/trading/fills/:fillId
/trading/intents
/trading/intents/:tradingIntentId
/trading/execution-requests
/trading/execution-requests/:executionRequestId
```

---

# 8. Route Names

建议：

```text
trading.portfolio
trading.positions
trading.positions.detail
trading.orders
trading.orders.detail
trading.fills
trading.fills.detail
trading.intents
trading.intents.detail
trading.executionRequests
trading.executionRequests.detail
```

---

# 9. Related Routes

不在 14D 重复实现：

```text
/trading/risk
/trading/reconciliation
/operations/incidents
/audit
/market/klines
/strategies/decisions
```

但必须深度互链。

---

# 10. Permissions

至少按 canonical catalog提供：

```text
PORTFOLIO_READ
POSITION_READ
ORDER_READ
FILL_READ
TRADING_INTENT_READ
EXECUTION_REQUEST_READ
```

若现有 PermissionCode 命名不同：

```text
reuse existing canonical codes
```

---

# 11. Mutation Permissions

只有现有正式业务能力允许时才暴露。

例如：

```text
ORDER_CANCEL_REQUEST
ORDER_RECOVERY_REQUEST
```

如果 10C/12A 尚未正式存在：

```text
do not invent UI-only permissions
```

---

# 12. No `ORDER_CREATE_MANUAL`

V1明确不新增：

```text
MANUAL_ORDER_CREATE
MANUAL_BUY
MANUAL_SELL
```

---

# 13. Production Context

所有 Trading routes：

```text
productionSensitive = true
```

---

# 14. Global Context

持续显示：

```text
Environment
Account
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
```

---

# 15. Execution Mode

页面必须明确：

```text
PAPER
LIVE
```

如果用于 Shadow/Backtest结果查看：

则使用对应 Research routes，

不要把历史模拟和 Live Trading UI 混在一起。

---

# 16. Portfolio Page

Route：

```text
/trading/portfolio
```

---

# 17. Purpose

回答：

```text
当前资金在哪里？
当前Position是什么？
哪些资金可用？
哪些资金被Order reservation冻结？
哪些资金已经成为Position cost basis？
实际PnL是多少？
```

---

# 18. Portfolio Authority

来自：

```text
portfolio module authoritative read model
```

---

# 19. Portfolio Snapshot

```text
PortfolioView
├── portfolioId
├── accountRef
├── quoteAsset
├── initialCapital
├── availableCapital
├── frozenCapital
├── positionCapital
├── costBasisCapital
├── realizedPnL
├── unrealizedPnL
├── equity
├── capitalUtilization
├── openPositionCount
├── pendingEntryCount
├── pendingExitCount
├── deepHoldCount
├── asOf
├── revision
└── reasonCodes
```

---

# 20. Financial Formula

UI解释必须与正式模型一致：

```text
CostBasisCapital
= availableCapital
+ frozenCapital
+ positionCapital

CostBasisCapital
= initialCapital
+ realizedPnL

Equity
= CostBasisCapital
+ unrealizedPnL
```

---

# 21. Frontend Does Not Recalculate Formula As Authority

可在测试/展示时校验，

但显示值来自 backend。

---

# 22. Capital Utilization

正式：

```text
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

但 UI authority仍是 backend value。

---

# 23. Portfolio Page Sections

建议：

```text
Capital Summary
PnL Summary
Active Position Summary
Pending Execution Summary
Capital Reservations
Recent Closed Positions
Portfolio Timeline
```

---

# 24. Capital Summary

至少显示：

```text
Available
Frozen
Position Capital
Cost Basis Capital
Equity
Utilization
```

---

# 25. No “Cash” Ambiguity

使用：

```text
Available Capital
```

而不是：

```text
Cash
```

因为 Exchange free balance ≠ Portfolio available capital。

---

# 26. PnL Summary

至少：

```text
Realized PnL
Unrealized PnL
Equity Effect
```

---

# 27. No Client `Total PnL = realized + unrealized` As Authority

如果需要 Total：

backend返回。

---

# 28. Capital Reservation

必须可见：

```text
reservationId
purpose
executionRequest / position ref
amount
state
createdAt
updatedAt
```

---

# 29. Reservation State

按正式 backend enum显示。

---

# 30. Frozen Capital

必须可下钻到：

```text
which reservations
```

---

# 31. No Invisible Frozen Capital

如果：

```text
frozenCapital > 0
```

至少能找到对应 reservation facts。

---

# 32. Position List

Route：

```text
/trading/positions
```

---

# 33. Default Filter

建议：

```text
ACTIVE
```

包含：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
```

---

# 34. Position States

正式：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
CLOSED
CANCELLED
FAILED
```

---

# 35. State Is Backend Authority

---

# 36. List Columns

至少：

```text
Position ID
Symbol
State
Origin StrategyVersion
Opened At
Quantity
Acquisition Cost
Current Value
Unrealized PnL
Unrealized PnL Rate
Exit Mode
Age
```

字段按正式 read model可用性调整。

---

# 37. Closed Position Columns

增加：

```text
Closed At
Released Acquisition Cost
Net Sell Income
Realized Net Profit
Net Profit Rate
```

---

# 38. No Aggregate “Trade Result” Guess

---

# 39. Position StrategyVersion

必须显示：

```text
originatingStrategyVersionId
```

---

# 40. Current Champion

可作为辅助标签：

```text
Current Champion: V2
Position Origin: V1
```

但绝不能改写 Position Origin。

---

# 41. Position Detail Route

```text
/trading/positions/:positionId
```

---

# 42. Position Detail Sections

至少：

```text
Identity & State
Strategy Lineage
Entry Economics
Current Economics
Exit Policy
Entry Orders / Fills
Exit Orders / Fills
Decision / Intent / Request Lineage
Position Timeline
Risk / Restriction Context
Market Context
Audit / Incident Relations
```

---

# 43. Position Identity

```text
positionId
accountRef
symbol
state
originatingStrategyVersion
executionMode
createdAt
openedAt
closedAt nullable
revision
```

---

# 44. Entry Economics

至少：

```text
filledQuantity
buyQuoteAmount
buyFeeQuoteValue
acquisitionCost
averageEntryPrice if authoritative
```

---

# 45. Acquisition Cost

正式：

```text
AcquisitionCost
=
BuyQuoteAmount
+
BuyFeeQuoteValue
```

---

# 46. Fee Asset

如果实际 fee 非 quote asset：

必须显示：

```text
raw fee amount
raw fee asset
quote-converted fee if authoritative
conversion provenance if available
```

---

# 47. No UI Fee Conversion Guess

---

# 48. Current Economics

OPEN/DEEP_HOLD：

至少：

```text
remainingQuantity
currentReferencePrice
currentMarketValue
unrealizedPnL
unrealizedPnLRate
highestPrice if trailing mode
```

---

# 49. Current Price

必须标：

```text
asOf
source
```

---

# 50. PnL As-Of

必须显示。

---

# 51. Exit Economics

CLOSED或partial exit：

```text
soldQuantity
sellQuoteAmount
sellFeeQuoteValue
netSellIncome
releasedAcquisitionCost
realizedNetProfit
realizedNetProfitRate
remainingQuantity
```

---

# 52. Net Sell Income

正式：

```text
NetSellIncome
=
SellQuoteAmount
-
SellFeeQuoteValue
```

---

# 53. Net Profit

正式：

```text
NetProfit
=
NetSellIncome
-
ReleasedAcquisitionCost
```

---

# 54. Net Profit Rate

正式：

```text
NetProfitRate
=
NetProfit
/
AcquisitionCost
```

对于 partial release，

按 backend正式定义显示。

---

# 55. No Gross Profit Label As Net Profit

---

# 56. Partial Exit

必须清楚显示：

```text
realized portion
remaining quantity
remaining acquisition cost
```

---

# 57. Dust

如果剩余 quantity低于可交易阈值：

显示：

```text
DUST / residual
```

仅当 backend正式分类。

---

# 58. No Fake CLOSED For Dust

---

# 59. DEEP_HOLD

必须解释为：

```text
position lifecycle state
```

不是：

```text
error
```

---

# 60. Deep Hold Reason

如 backend提供：

```text
reasonCodes
```

显示。

---

# 61. Exit Mode

至少：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT_PROTECTION
```

按正式 model。

---

# 62. Exit Policy Snapshot

Position必须显示：

```text
entry-time StrategyVersion / exit config snapshot
```

而不是当前全局 strategy config。

---

# 63. Position Timeline

正式按：

```text
business event time
```

排序。

---

# 64. Timeline Events

至少：

```text
POSITION_CREATED
ENTRY_INTENT
ENTRY_ELIGIBILITY
ENTRY_RISK_ADMISSION
CAPITAL_RESERVED
ENTRY_EXECUTION_REQUEST
ENTRY_ORDER
ENTRY_FILL
POSITION_OPENED
POSITION_DEEP_HOLD
EXIT_DECISION
EXIT_INTENT
EXIT_EXECUTION_REQUEST
EXIT_ORDER
EXIT_FILL
POSITION_PARTIALLY_EXITED
POSITION_CLOSED
RECOVERY
RECONCILIATION
INTEGRITY_FINDING
INCIDENT_LINK
```

按实际事件映射。

---

# 65. No Fabricated Event

如果 backend没有 event：

UI不能通过状态差异自行造“事件”。

---

# 66. Order List

Route：

```text
/trading/orders
```

---

# 67. Default Operational Filters

建议：

```text
UNKNOWN
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
CANCEL_PENDING
```

可有：

```text
All
Terminal
```

---

# 68. Order Status

以 05D/10C正式 enum为准。

至少需要正确处理：

```text
CREATED
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
FILLED
CANCEL_PENDING
CANCELLED
REJECTED
EXPIRED
UNKNOWN
FAILED
```

若实际 enum不同：

```text
adapt canonical backend values
```

---

# 69. UNKNOWN

必须拥有独立高可见语义。

---

# 70. UNKNOWN Is Not Red “Failed”

UI建议：

```text
UNKNOWN
Outcome cannot be confirmed yet
```

---

# 71. Order List Columns

至少：

```text
Order ID
clientOrderId
Symbol
Side
Type
Status
Requested Qty
Filled Qty
Remaining Qty
Requested Price nullable
Average Fill Price nullable
Created At
Submitted At nullable
Last Exchange Event At nullable
Position Ref nullable
StrategyVersion Ref
```

---

# 72. `clientOrderId`

允许显示/copy：

```text
safe business identifier
```

---

# 73. Exchange Order ID

如存在：

可显示。

---

# 74. UNKNOWN Without Exchange Order ID

必须支持。

---

# 75. Partial Fill

列表同时显示：

```text
filled / requested
```

---

# 76. No Boolean “Filled?”

---

# 77. Order Detail

Route：

```text
/trading/orders/:orderId
```

---

# 78. Order Detail Sections

至少：

```text
Identity
Current State
Requested Economics
Exchange Identity
Execution Request
Strategy / Decision Lineage
Fill Summary
Fill List
Capital Reservation
Recovery State
Reconciliation State
Timeline
Related Position
Market Context
Incident / Integrity / Audit
Operator Actions
```

---

# 79. Order Identity

```text
orderId
clientOrderId
exchangeOrderId nullable
accountRef
symbol
side
orderType
executionMode
strategyVersionId
revision
```

---

# 80. Requested Economics

```text
requestedQuantity
requestedPrice nullable
estimatedNotional nullable
```

---

# 81. Actual Economics

来自 Fill：

```text
filledQuantity
fillQuoteAmount
actualFees
averageFillPrice if authoritative
```

---

# 82. No Actual From Requested

---

# 83. Exchange Identity

必须区分：

```text
QSP orderId
clientOrderId
exchangeOrderId
```

---

# 84. Stable Recovery Identity

UNKNOWN recovery围绕：

```text
same clientOrderId
```

---

# 85. Recovery State

至少显示：

```text
needsRecovery
lastRecoveryAttemptAt
recoveryResult
authoritativeExchangeObservation
```

按 10C正式 read model。

---

# 86. UNKNOWN Order Warning

Order detail顶部：

```text
Outcome unknown — do not resubmit with a new clientOrderId
```

---

# 87. UI Must Not Offer “Retry Submit”

V1禁止：

```text
Retry Submit
Resubmit
Duplicate Order
```

---

# 88. Explicit Recovery Action

如果 10C已有正式 command：

可以提供：

```text
Request Recovery Check
```

---

# 89. Recovery Command Semantics

必须：

```text
query/reconcile existing order identity
```

绝不：

```text
submit new order
```

---

# 90. Recovery Permission

独立 permission。

---

# 91. Recovery Is Governed

Mutation flow：

```text
Human click
→ exact Order identity
→ reason
→ same clientOrderId confirmation
→ idempotency key
→ backend recovery command
→ asynchronous job/status
```

---

# 92. Recovery Command Can Be Automated Elsewhere

UI只是：

```text
explicit request
```

不能假装它是唯一 recovery source。

---

# 93. Cancel Order Boundary

V1不得提供：

```text
generic cancel button
```

除非 10C正式支持 operator-requested cancel。

---

# 94. If Cancellation Is Supported

必须使用：

```text
typed RequestOrderCancellationCommand
```

---

# 95. Cancellation Must Not Directly Call Exchange

---

# 96. Cancel Confirmation

显示：

```text
Environment
Account
Order ID
clientOrderId
Exchange Order ID if known
Current Status
Filled Qty
Remaining Qty
Position impact
```

---

# 97. Unknown Order Cancellation

除非 10C明确支持：

默认：

```text
do not expose cancel
```

因为可能：

```text
local unknown / exchange exists
```

需要先 recovery。

---

# 98. Cancel Pending

显示：

```text
CANCEL_PENDING
```

不是立即 CANCELLED。

---

# 99. Cancel Timeout

结果：

```text
UNKNOWN / recovery required
```

按 backend状态。

UI不能：

```text
assume cancelled
```

---

# 100. Fill List

Route：

```text
/trading/fills
```

---

# 101. Fill Is Immutable Fact

UI必须以：

```text
append-only immutable execution fact
```

展示。

---

# 102. Fill Columns

至少：

```text
Fill ID
Exchange Trade ID
Order ID
Position ID nullable
Symbol
Side
Price
Quantity
Quote Amount
Fee Amount
Fee Asset
Fee Quote Value
Fill Time
Observed At
StrategyVersion
```

---

# 103. Fee Quote Value

只有 backend有 authoritative/conversion provenance才显示。

---

# 104. No Config feeRate On Fill Screen As “Actual Fee”

---

# 105. Fill Detail

Route：

```text
/trading/fills/:fillId
```

---

# 106. Fill Detail Sections

```text
Identity
Execution Economics
Fee
Order
Position
StrategyVersion
Decision Lineage
Exchange Provenance
Timeline
Audit
Market Context
```

---

# 107. Fill Identity

至少：

```text
QSP fillId
exchangeTradeId
exchangeOrderId
clientOrderId
```

---

# 108. Fill Duplicate Protection

可显示：

```text
exchange identity
```

帮助解释 idempotency。

---

# 109. No “Edit Fill”

---

# 110. No “Delete Fill”

---

# 111. Trading Intent List

Route：

```text
/trading/intents
```

---

# 112. Purpose

解释：

```text
StrategyDecision之后，QSP到底想做什么
```

---

# 113. Intent Types

至少：

```text
OPEN_POSITION
CLOSE_POSITION
```

---

# 114. Intent List Columns

```text
Intent ID
Type
Symbol
StrategyVersion
Position Ref nullable
Created At
Status
Eligibility Result
Risk Result
Execution Request Ref nullable
Reason Codes
```

---

# 115. Intent Without Order

必须正常存在。

---

# 116. Example

```text
OPEN_POSITION
→ NO_CAPITAL
→ no ExecutionRequest
→ no Order
```

UI必须准确显示：

```text
Intent rejected / not admitted
```

而不是：

```text
Order failed
```

---

# 117. NO_CAPITAL

属于：

```text
eligibility/capital admission outcome
```

不是 Exchange failure。

---

# 118. Intent Detail

Route：

```text
/trading/intents/:tradingIntentId
```

---

# 119. Intent Detail Sections

```text
Source Decision
Intent
TradeEligibility
RiskAdmission
Capital Reservation
ExecutionRequest
Order
Position
Reason Codes
Timeline
Audit
```

---

# 120. Eligibility Result

至少：

```text
ALLOW
DENY
INDETERMINATE
```

按正式 model。

---

# 121. Eligibility Reasons

显示：

```text
NO_CAPITAL
MARKET_NOT_READY
LIVE_NOT_ENABLED
RESTRICTION_ACTIVE
...
```

按 backend reason codes。

---

# 122. No Frontend Eligibility Re-Evaluation

---

# 123. Risk Admission

独立于 eligibility展示。

---

# 124. Eligibility PASS But Risk DENY

必须正确表示。

---

# 125. Execution Request List

Route：

```text
/trading/execution-requests
```

---

# 126. Purpose

解释：

```text
已经通过业务 admission，准备/正在执行的外部 side effect
```

---

# 127. Execution Request Fields

至少：

```text
executionRequestId
intentId
sideEffectType
symbol
strategyVersion
positionRef nullable
state
idempotency/business identity
createdAt
submittedAt nullable
completedAt nullable
orderRef nullable
recoveryRequired
```

---

# 128. Execution Request State

按 10C/12H正式 model。

---

# 129. Job Relation

Execution Request detail可显示：

```text
background job ref
```

---

# 130. Job Is Not Execution Authority

---

# 131. Execution Request Detail

Route：

```text
/trading/execution-requests/:executionRequestId
```

---

# 132. Detail Sections

```text
Intent
Eligibility / Risk Evidence
Reservation
Request Identity
Order
Job
Recovery
Timeline
Audit
```

---

# 133. Stable External Identity

如果 Order尚未创建但 request存在：

显示：

```text
pending external identity
```

按正式流程。

---

# 134. Order Persist-Before-Side-Effect

UI timeline应能表现：

```text
local order persisted
→ external send
```

---

# 135. No DB Transaction Across Network

UI只解释，

不实现。

---

# 136. Cross-Entity Lineage Graph

建议通用组件：

```text
TradingLineageGraph
```

---

# 137. Lineage Nodes

```text
StrategyDecision
TradingIntent
TradeEligibility
RiskAdmission
CapitalReservation
ExecutionRequest
Order
Fill
Position
PortfolioEffect
```

---

# 138. Node State

每个节点显示：

```text
EXISTS
NOT_CREATED
DENIED
PENDING
UNKNOWN
TERMINAL
```

按对象实际状态。

---

# 139. No Fake Missing Nodes

如果：

```text
TradeEligibility DENY
```

后续：

```text
ExecutionRequest = NOT_CREATED
Order = NOT_CREATED
```

这是正常，不是错误。

---

# 140. Lineage Graph Is Explanation, Not Workflow Engine

---

# 141. Node Click

deep-link到详情。

---

# 142. Decision Deep Link

```text
/strategies/decisions/:decisionId
```

若 route存在。

---

# 143. Market Deep Link

从每个交易对象：

```text
View on Market Workbench
```

带：

```text
symbol
interval if known
focus entity
```

---

# 144. StrategyVersion Deep Link

所有：

```text
Position
Order
Fill
Intent
ExecutionRequest
```

如存在 lineage，都应能跳 StrategyVersion。

---

# 145. Audit Deep Link

有 `AUDIT_READ` 时：

```text
correlationId
causationId
entityRef
```

---

# 146. Incident Deep Link

如果交易对象关联 Incident：

可跳。

---

# 147. Integrity Finding Deep Link

如果 12O finding关联：

可跳。

---

# 148. Reconciliation Deep Link

Order / Position可：

```text
View reconciliation evidence
```

---

# 149. Risk Deep Link

Intent / Position可：

```text
View risk context
```

---

# 150. Cross-Entity Timeline

所有 detail页建议复用：

```text
TradingTimeline
```

---

# 151. Timeline Ordering

优先：

```text
business/event time
```

---

# 152. Tie-Breaker

稳定：

```text
sequence/revision/entity ID
```

---

# 153. No Browser Arrival Ordering

---

# 154. Timeline Item

```text
TradingTimelineItem
├── eventType
├── eventTime
├── observedAt nullable
├── entityType
├── entityId
├── state
├── summary
├── actor nullable
├── reasonCodes
├── correlationId nullable
└── provenance
```

---

# 155. Timeline Actor

可显示：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
```

---

# 156. AI_SESSION

如研究链产生 proposal，

不应出现在 Live Order execution actor链，

除非作为 initiator metadata且无 production authority。

---

# 157. Initiator vs Effective Actor

Audit view继续遵 12A：

```text
initiatorActor
≠ effectiveActor
```

---

# 158. Order State Machine UX

UI必须能正确表现：

```text
CREATED
→ SUBMITTING
→ SUBMITTED
→ PARTIALLY_FILLED
→ FILLED
```

以及分支：

```text
CANCEL_PENDING
→ CANCELLED
```

和：

```text
UNKNOWN
```

---

# 159. UNKNOWN Can Occur Around Side-Effect Boundary

UI帮助文案：

```text
QSP cannot yet prove whether the Exchange accepted the request.
```

---

# 160. UNKNOWN Must Surface

至少：

```text
Order list default operational filter
Overview Attention
Order detail warning
Trading badge/count
```

---

# 161. UNKNOWN Age

显示：

```text
created/submitted/last recovery age
```

---

# 162. UNKNOWN SLA/Threshold

由 backend operational policy提供。

Frontend不自行决定：

```text
“超过5分钟就严重”
```

---

# 163. Unknown Recovery Outcome

可能：

```text
Exchange order found
Exchange order not found with authoritative evidence
Exchange fill found
still indeterminate
```

---

# 164. UI Must Preserve Each Outcome

---

# 165. Never Blind Retry

帮助文案和按钮设计都必须强化。

---

# 166. Partial Fill UX

Order detail必须显示：

```text
requestedQuantity
filledQuantity
remainingQuantity
fill count
reservation consumed
reservation remaining
```

---

# 167. Partial Fill Progress

可以 progress bar，

但：

```text
numeric exact quantities
```

必须同时显示。

---

# 168. Progress Bar Is Presentation

---

# 169. Position After Partial Entry

如果 backend position model允许 partial/open：

UI按 backend状态显示。

---

# 170. No UI Assumption

不能：

```text
any Fill → OPEN complete position
```

---

# 171. Partial Exit

类似。

---

# 172. Cancel After Partial Fill

显示：

```text
fills remain authoritative
remaining cancelled
Position remains based on filled qty
```

---

# 173. Rejected Order

显示：

```text
exchange/local rejection reason
```

按安全契约。

---

# 174. No Secretful Exchange Payload

---

# 175. Error Codes

使用 stable reason/error codes。

---

# 176. Order Recovery UI

建议顶部：

```text
Recovery Status
```

字段：

```text
required
state
lastCheckAt
nextAutomaticCheckAt nullable
evidenceSource
result
```

---

# 177. Automatic Recovery

UI显示：

```text
automatic recovery in progress
```

时，不应鼓励重复手工 request。

---

# 178. Manual Recovery Request

若支持：

按钮在：

```text
Order detail
```

不是 list row。

---

# 179. Manual Recovery Is Idempotent

同一个 recovery intent：

```text
Idempotency-Key
```

---

# 180. Button Disabled Conditions

例如：

```text
recovery already running
order terminal
permission missing
environment unknown
```

---

# 181. Recovery Action Confirmation

不是：

```text
“Retry order?”
```

应是：

```text
“Request status recovery for existing Order identity”
```

---

# 182. Order Cancel UX

如果支持：

只在：

```text
cancellable state
```

显示。

---

# 183. Cancel Eligibility

由 backend：

```text
cancelCapability
```

返回。

---

# 184. Frontend Does Not Maintain Cancellable Status Table As Authority

可做 presentation guard，

最终以 backend为准。

---

# 185. Capability DTO

建议：

```text
OrderCapabilities
├── canRequestRecovery
├── canRequestCancel
├── recoveryReason
├── cancelReason
├── revision
└── capabilityHash
```

---

# 186. Capability Is Snapshot

Mutation仍携带：

```text
expectedRevision
```

---

# 187. Concurrency Conflict

如果 state变更：

```text
409
→ refresh
```

---

# 188. No Optimistic Cancelled State

点击 cancel后：

```text
CANCEL_PENDING
```

只有 backend确认才显示 CANCELLED。

---

# 189. Position Workbench Actions

V1默认：

```text
read-only
```

---

# 190. No Manual Close Position Button

除非未来正式设计 operator-initiated governed exit。

---

# 191. Why

QSP exit policy属于：

```text
StrategyDecision / Risk / Operational safety governance
```

不能临时加：

```text
Sell Now
```

绕过规则。

---

# 192. Emergency Risk Reduction

如果 10D未来有：

```text
explicit reduce-only operator action
```

必须单独正式规格，

14D不暗中实现。

---

# 193. Position State Banner

例如：

```text
OPEN
DEEP_HOLD
PENDING_EXIT
```

顶部显著。

---

# 194. PENDING_EXIT

显示：

```text
exit execution chain
```

---

# 195. CLOSED

显示：

```text
closure evidence
```

包括：

```text
exit Fill(s)
realized PnL
```

---

# 196. CANCELLED Position

仅按正式 lifecycle语义。

---

# 197. FAILED Position

必须展示：

```text
reason
```

不要与 investment loss混淆。

---

# 198. Position Age

UI计算相对 age可以，

但：

```text
state authority
```

不依赖 browser clock。

---

# 199. Trailing Exit

如果 mode为：

```text
TRAILING_PROFIT_PROTECTION
```

显示：

```text
highestPrice
trigger threshold
current reference
```

仅 backend authoritative values。

---

# 200. No Browser Trailing Calculation

---

# 201. SIGNAL_AND_PROFIT

显示：

```text
profitConditionState
sellSignalCandidateState
finalExitEligibility
```

如果 backend read model提供。

---

# 202. No Browser AND Calculation As Authority

---

# 203. Fixed Profit

显示：

```text
target condition
```

来自 Position/Strategy snapshot。

---

# 204. Position Origin Config

必须能查看：

```text
StrategyVersion
StrategyConfigSnapshot
ExitMode
thresholds
```

---

# 205. Current Config

如不同：

可以并列显示：

```text
Current Champion differs
```

---

# 206. No Retrospective Rebinding

---

# 207. Order / Fill / Position Market Context

每个 detail页提供：

```text
View on Market Workbench
```

---

# 208. Focus Time

Order：

```text
submitted/event time
```

Fill：

```text
fill time
```

Position：

```text
openedAt / closedAt range
```

---

# 209. Market Interval

优先来自：

```text
originating StrategyVersion timeframe
```

---

# 210. Fallback

如果未知：

```text
current default market interval
```

但 UI标：

```text
view context default
```

不能假装原始 strategy timeframe。

---

# 211. List Filtering

所有列表支持：

```text
status
symbol
strategyVersion
positionId/orderId relation
time range
executionMode
```

按资源适用。

---

# 212. Search

Order：

```text
QSP Order ID
clientOrderId
exchangeOrderId
```

---

# 213. Fill

```text
Fill ID
exchangeTradeId
orderId
```

---

# 214. Position

```text
Position ID
symbol
strategyVersion
```

---

# 215. Intent / Request

按 ID。

---

# 216. Search Is Server-Side

---

# 217. Pagination

大历史：

```text
cursor-based
```

---

# 218. Sort

server allowlist。

---

# 219. Default Sort

Operational active list：

```text
most urgent/current first
```

历史：

```text
event time DESC
```

---

# 220. UNKNOWN Orders

可单独默认优先。

---

# 221. No Client Sort As Business Ordering

---

# 222. URL Filter State

例如：

```text
/trading/orders?status=UNKNOWN&symbol=BTCUSDT
```

---

# 223. No Secrets In URL

---

# 224. Saved Filters

V1可不实现。

---

# 225. List Refresh

GET only。

---

# 226. Row Quick Inspect

可 drawer。

---

# 227. High-Risk Actions

不放 list row三点菜单。

---

# 228. Detail First

Recovery/cancel：

```text
detail page
→ context
→ confirm
```

---

# 229. Fill Has No Mutation Actions

---

# 230. Position Has No Mutation Actions V1

---

# 231. Intent Has No Mutation Actions

---

# 232. Execution Request Has No Direct Retry Button

---

# 233. Job Recovery

如果 ExecutionRequest需要 job recovery：

跳：

```text
/operations/jobs/:jobId
```

---

# 234. No Generic Job Retry Here

---

# 235. Risk Context

Position / Intent detail显示：

```text
RiskPolicyVersion
RiskSnapshotRef
RiskAdmission
```

---

# 236. RiskPolicy Is Versioned

---

# 237. Risk Current State

与 historical admission分开。

---

# 238. Reconciliation Context

Order / Position detail显示：

```text
last reconciledAt
reconciliation status
mismatch refs
```

---

# 239. Do Not Equate Last Reconciliation With Current Exchange Truth Forever

显示 freshness。

---

# 240. Data Integrity Context

如果 finding：

```text
findingId
severity
state
```

---

# 241. Critical Integrity

详情页显著 banner。

---

# 242. Incident Context

如果关联 active Incident：

顶部 warning。

---

# 243. Alert Context

可展示相关 alert，

但 Alert≠Incident。

---

# 244. Global Safety Overlay

如果：

```text
EXECUTION_HALT
```

所有 Trading detail页：

顶部 persistent banner。

---

# 245. Entry Block

Position exit观察仍可访问。

---

# 246. Live Disabled

已有 Position仍可：

```text
read/manage according to backend safety rules
```

UI不能简单禁用所有 Trading页面。

---

# 247. Safe Exit Under Degraded State

如果 backend允许 risk-reducing close：

14D只显示 capability。

V1不提供 manual close action。

---

# 248. Order Capability Under Restriction

由 backend返回。

---

# 249. Paper Execution

Paper Orders / Fills / Positions：

必须显著：

```text
PAPER
```

---

# 250. Live Execution

显著：

```text
LIVE
```

---

# 251. Never Merge Paper & Live Without Filter

列表默认：

```text
current execution context
```

或显式 filter。

---

# 252. If Mixed View

每 row必须：

```text
Execution Mode
```

---

# 253. Shadow

不应出现在真实 Trading Order列表，

除非 shadow engine生成模拟 execution entities且正式模型如此定义。

优先放 Research Shadow页面。

---

# 254. Backtest

不进入 production Trading Orders。

---

# 255. No Context Contamination

---

# 256. API Design — Portfolio

建议：

```http
GET /api/v1/trading/portfolio
GET /api/v1/trading/portfolio/reservations
GET /api/v1/trading/portfolio/timeline
```

---

# 257. API Design — Positions

```http
GET /api/v1/trading/positions
GET /api/v1/trading/positions/{positionId}
GET /api/v1/trading/positions/{positionId}/timeline
```

---

# 258. API Design — Orders

```http
GET /api/v1/trading/orders
GET /api/v1/trading/orders/{orderId}
GET /api/v1/trading/orders/{orderId}/timeline
```

---

# 259. API Design — Fills

```http
GET /api/v1/trading/fills
GET /api/v1/trading/fills/{fillId}
```

---

# 260. API Design — Intents

```http
GET /api/v1/trading/intents
GET /api/v1/trading/intents/{tradingIntentId}
```

---

# 261. API Design — Execution Requests

```http
GET /api/v1/trading/execution-requests
GET /api/v1/trading/execution-requests/{executionRequestId}
```

---

# 262. Lineage API

可选：

```http
GET /api/v1/trading/lineage
```

Query：

```text
entityType
entityId
```

---

# 263. Timeline API

可按 entity单独 endpoint，

避免 giant graph。

---

# 264. Mutation — Recovery

仅正式支持时：

```http
POST /api/v1/trading/orders/{orderId}/recovery-requests
```

---

# 265. Mutation — Cancel

仅正式支持时：

```http
POST /api/v1/trading/orders/{orderId}/cancellation-requests
```

---

# 266. No Direct `/orders`

明确禁止：

```http
POST /api/v1/trading/orders
```

作为 manual live-order API。

---

# 267. No Generic Status PATCH

禁止：

```http
PATCH /api/v1/trading/orders/{id}
{
  "status": "FILLED"
}
```

---

# 268. Recovery Request DTO

建议：

```text
orderId
expectedRevision
reason
```

Idempotency-Key 在 header。

---

# 269. Cancel Request DTO

建议：

```text
orderId
expectedRevision
reason
```

---

# 270. No clientOrderId Override

Recovery/Cancel request：

不能由 browser提供新的 clientOrderId。

---

# 271. API Financial Values

全部：

```text
DecimalString
```

---

# 272. API Times

```text
Instant UTC
```

---

# 273. IDs

opaque string。

---

# 274. API Error

遵 12I。

---

# 275. Unknown Outcome Of Mutation

例如 recovery request HTTP timeout：

UI：

```text
Outcome unknown
→ query Order / recovery request status
```

---

# 276. No New Idempotency Key On Auto Retry

---

# 277. Concurrency

Mutation必须：

```text
expectedRevision
```

---

# 278. 409 Conflict

UI：

```text
State changed
→ refresh
→ re-evaluate capability
```

---

# 279. Backend Read Facades

建议使用各模块 `api`：

```text
portfolio.api
trading.api
strategy.api
account.api
```

---

# 280. No Cross-Module Internal Repository

---

# 281. Trading Workbench Composition

可以放：

```text
infrastructure.web.trading
```

---

# 282. No New Trading Authority

---

# 283. List Read Models

应针对 UI：

```text
bounded projections
```

避免序列化整个 aggregate。

---

# 284. Order List Projection

只含：

```text
summary fields
```

详情再加载。

---

# 285. Position List Projection

同理。

---

# 286. N+1 Avoidance

通过：

```text
purpose-built read query
```

解决。

---

# 287. No Giant Domain Object Graph Serialization

---

# 288. Query Operation IDs

12J建议：

```text
trading.portfolio-summary
trading.portfolio-reservations
trading.positions.list
trading.positions.detail
trading.positions.timeline
trading.orders.list
trading.orders.detail
trading.orders.timeline
trading.fills.list
trading.fills.detail
trading.intents.list
trading.intents.detail
trading.execution-requests.list
trading.execution-requests.detail
trading.lineage
```

---

# 289. Workload Class

```text
OPERATIONAL
```

---

# 290. No Research Heavy Query

---

# 291. Index Expectations

至少依赖：

```text
Order status/time
Order clientOrderId
Order exchangeOrderId
Fill orderId
Fill exchangeTradeId
Position state/symbol
Position strategyVersion
Intent decisionId
ExecutionRequest intentId
Reservation execution/position ref
Timeline/correlation indexes
```

以正式 DB spec为准。

---

# 292. PostgreSQL Authority

所有 Trading current facts：

```text
PostgreSQL
```

---

# 293. Redis

只可：

```text
cache
```

---

# 294. Redis Loss

Trading workbench必须：

```text
remain correct
```

可变慢。

---

# 295. No Financial Authority In Redis

---

# 296. SSE Integration

Trading page使用：

```text
initial REST snapshot
→ SSE events
→ revision-aware invalidation/refetch
```

---

# 297. Relevant Events

例如：

```text
TradingIntentChanged
ExecutionRequestChanged
OrderChanged
OrderFilledEvent
FillObserved
PositionChanged
PortfolioChanged
ReconciliationChanged
IntegrityChanged
IncidentChanged
RestrictionChanged
```

按已有正式 event复用。

---

# 298. No Duplicate Event Invention

---

# 299. Event → Page Invalidation

例如：

```text
OrderChanged
→ order list/detail
→ portfolio reservation
→ position if related
```

---

# 300. Fill Event

```text
fill list
order detail
position
portfolio
```

---

# 301. Position Event

```text
position list/detail
portfolio
```

---

# 302. Safety Event

```text
Restriction
Live
Guard
```

刷新 global context。

---

# 303. SSE Does Not Mutate Financial Values By Delta Unless Proven Safe

优先：

```text
invalidate + REST refetch
```

---

# 304. Why

防止：

```text
duplicate SSE
out-of-order
partial event
```

造成余额/PnL双算。

---

# 305. Lightweight Direct Update

只有拥有：

```text
subject revision
full authoritative snapshot
```

时可直接替换。

---

# 306. No Delta PnL Accumulation In Browser

---

# 307. SSE Duplicate

幂等。

---

# 308. Old Revision

忽略。

---

# 309. RESYNC_REQUIRED

```text
REST reload affected resource/list
```

---

# 310. Offline

旧 Trading数据：

```text
STALE
```

---

# 311. No Offline Mutation

如果 API disconnected：

```text
all production mutation controls disabled
```

---

# 312. Reconnect

先：

```text
refresh authoritative state
```

再恢复 capability actions。

---

# 313. Frontend File Structure

建议：

```text
unm/src/pages/trading/
├── PortfolioPage.vue
├── PositionsPage.vue
├── PositionDetailPage.vue
├── OrdersPage.vue
├── OrderDetailPage.vue
├── FillsPage.vue
├── FillDetailPage.vue
├── TradingIntentsPage.vue
├── TradingIntentDetailPage.vue
├── ExecutionRequestsPage.vue
├── ExecutionRequestDetailPage.vue
├── components/
│   ├── PortfolioCapitalSummary.vue
│   ├── PortfolioPnlSummary.vue
│   ├── CapitalReservationTable.vue
│   ├── PositionStateBadge.vue
│   ├── PositionEconomicsPanel.vue
│   ├── PositionExitPolicyPanel.vue
│   ├── OrderStateBadge.vue
│   ├── OrderRecoveryBanner.vue
│   ├── OrderFillProgress.vue
│   ├── FillEconomicsPanel.vue
│   ├── TradingLineageGraph.vue
│   ├── TradingTimeline.vue
│   ├── ExecutionModeBadge.vue
│   ├── TradingEntityRelations.vue
│   └── TradingCapabilityActions.vue
├── trading.api.ts
├── trading.types.ts
├── trading.adapters.ts
├── trading.events.ts
└── trading.spec.ts
```

---

# 314. Reuse 14A Components

至少：

```text
QspStatusBadge
QspEntityLink
QspUtcTime
QspCopyId
QspStaleBanner
QspUnknownBanner
QspDangerAction
QspRestrictiveAction
```

---

# 315. OrderStateBadge

建议独立组件：

```text
QspOrderStateBadge
```

因为：

```text
UNKNOWN
PARTIALLY_FILLED
```

有特殊交易语义。

---

# 316. PositionStateBadge

同理。

---

# 317. ExecutionModeBadge

明确：

```text
PAPER
LIVE
```

---

# 318. Financial Formatting

统一：

```text
DecimalString formatter
```

---

# 319. No `Number()` In Financial Business Logic

渲染可转换有限数值，

但显示保留原始 string。

---

# 320. Percentage

backend返回：

```text
DecimalString rate
```

前端只格式化百分比。

---

# 321. PnL Color

可正负颜色，

但同时：

```text
+ / -
```

---

# 322. Profitability Is Fact

不要标签：

```text
Good Trade
Bad Trade
```

---

# 323. Loss Position

不要自动显示：

```text
Should Sell
```

---

# 324. DEEP_HOLD

中性生命周期标签。

---

# 325. Reason Codes

所有：

```text
eligibility
risk
order rejection
recovery
position transition
```

优先展示 stable code + human explanation。

---

# 326. No Parsing Human Message

---

# 327. Lineage UI

`TradingLineageGraph`必须支持：

```text
missing downstream nodes
```

---

# 328. Example — NO_CAPITAL

```text
Decision
→ Intent
→ Eligibility DENY(NO_CAPITAL)
→ no Reservation
→ no ExecutionRequest
→ no Order
```

---

# 329. Example — UNKNOWN

```text
Decision
→ Intent
→ Eligibility PASS
→ Risk PASS
→ Reservation ACTIVE
→ ExecutionRequest
→ Order UNKNOWN
→ Exchange truth pending
```

---

# 330. Example — Partial Fill

```text
Order PARTIALLY_FILLED
→ Fill 1
→ Fill 2
→ Position quantity reflects actual fills
→ Reservation remaining
```

---

# 331. Example — Cancel After Partial

```text
Order PARTIALLY_FILLED
→ Cancel Requested
→ CANCELLED
→ existing Fill remains
→ Position remains for filled quantity
```

---

# 332. Example — Full Exit

```text
Exit Decision
→ Close Intent
→ Eligibility/Risk
→ ExecutionRequest
→ Sell Order
→ Fill(s)
→ Position CLOSED
→ Realized PnL
```

---

# 333. Timeline Detail

每 event：

```text
time
state
reason
entity link
actor
```

---

# 334. Full Audit

有 permission时：

```text
View Audit
```

---

# 335. No Timeline Mutation

---

# 336. UI Mutation Framework

如果 14D暴露 Recovery/Cancel：

必须共用：

```text
QspGovernedCommandForm
```

或等价 pattern。

---

# 337. Governed Command Inputs

至少：

```text
target identity
expected revision
reason
environment
account
idempotency key generated client-side once
```

---

# 338. Idempotency Key Lifetime

一次 Human意图：

```text
one key
```

---

# 339. Retry Same Request

网络失败允许：

```text
same key + same payload
```

---

# 340. New Intent

用户取消后重新发起：

```text
new key
```

---

# 341. UI Must Persist Pending Key In Memory

直到 command outcome resolved。

---

# 342. Page Refresh During Unknown Mutation

需要：

```text
query authoritative status
```

不能直接发新 command。

---

# 343. Browser Storage Of Idempotency Key

V1不要求长期存储。

---

# 344. If Refresh Loses Key

依赖：

```text
Order/recovery authoritative state
```

而不是猜。

---

# 345. Mutating UI Audit

backend负责。

---

# 346. UI Reason

传 structured reason。

---

# 347. Cancel Reason

不要求自由文本为唯一字段。

可：

```text
reasonCode + optional note
```

---

# 348. Recovery Reason

同理。

---

# 349. No Arbitrary Exchange Params

---

# 350. Confirmation Dialog

Recovery：

```text
This will reconcile/recover existing Order identity.
It will not create a new order.
```

---

# 351. Cancel Confirmation

如果允许：

```text
Cancellation is a request.
Existing fills remain authoritative.
```

---

# 352. No “Undo”

---

# 353. Unknown Command Result

persistent banner。

---

# 354. Capability Refresh

Mutation完成后：

```text
refetch detail
```

---

# 355. Portfolio Trend

可显示：

```text
equity
realized PnL
capital utilization
```

近期时间序列。

---

# 356. Trend Is Read Model

---

# 357. No Client Ledger Reconstruction

---

# 358. Position Table Density

支持：

```text
compact operator mode
```

但不隐藏：

```text
state
symbol
qty
PnL
strategy version
```

---

# 359. Orders Table Density

不能隐藏：

```text
UNKNOWN
filled qty
clientOrderId
```

在 operational view。

---

# 360. Column Preferences

可 localStorage。

---

# 361. No Sensitive Column Persist Values

只存：

```text
column names / widths
```

---

# 362. Quick Filters

Orders：

```text
UNKNOWN
Open
Partial
Recovery Required
Terminal
```

---

# 363. Positions：

```text
Active
Open
Deep Hold
Pending Exit
Closed
```

---

# 364. Fills：

```text
Buy
Sell
By Position
By Order
```

---

# 365. Intents：

```text
Allowed
Denied
No Capital
No ExecutionRequest
```

---

# 366. Execution Requests：

```text
Pending
Recovery Required
Completed
Failed
```

---

# 367. Filter Semantics

必须由 backend query model定义，

前端不 reinterpret domain states。

---

# 368. Page Header Counts

显示：

```text
result count if cheap
```

但 cursor API可不提供总 count。

---

# 369. No Expensive COUNT(*) Requirement

---

# 370. Cursor UI

使用：

```text
Next / Previous where supported
```

或 infinite scroll。

---

# 371. Operational Lists

优先：

```text
table pagination
```

避免无限滚动丢上下文。

---

# 372. Stable Row Key

使用 entity ID。

---

# 373. Row Updates

SSE刷新后：

保持 selection/filter。

---

# 374. Detail Auto-Refresh

如果状态变化：

```text
update current detail
```

并可显示：

```text
State changed
```

---

# 375. User Reviewing Historical State

如果 timeline选中旧 event：

实时更新不要自动跳回 current。

---

# 376. Current State Header

始终显示最新 state。

---

# 377. Historical Event Inspector

独立。

---

# 378. Time Semantics

至少：

```text
createdAt
submittedAt
exchangeEventAt
fillTime
observedAt
openedAt
closedAt
```

不能全部叫：

```text
Time
```

---

# 379. Tooltips

说明不同时间含义。

---

# 380. UTC Authority

所有 backend time：

```text
Instant UTC
```

---

# 381. Operator Timezone

仅 display。

---

# 382. Browser Clock

不用来决定：

```text
stale/recovery severity
```

---

# 383. Order Age

相对显示可用 browser，

但 authoritative threshold state来自 backend。

---

# 384. PnL Time

显示：

```text
asOf
```

---

# 385. Position Current Price

显示：

```text
market source/asOf
```

---

# 386. Stale Price

Unrealized PnL section：

```text
STALE
```

不能正常绿色。

---

# 387. No PnL If Price Unknown

backend若：

```text
unrealizedPnL = unavailable
```

UI不能自行用旧 price估。

---

# 388. Fee Breakdown

Fill detail显示：

```text
feeAmount
feeAsset
feeQuoteValue
valuation time/method if available
```

---

# 389. Multi-Fee Position

Position entry/exit fee可以：

```text
aggregate + Fill detail
```

---

# 390. No Fee Rounding Loss

---

# 391. Quantity Precision

显示 exchange normalized precision。

---

# 392. No Browser StepSize Re-rounding Of Historical Facts

---

# 393. Order Requested vs Exchange Accepted Values

如果 Exchange返回 normalized values不同：

必须分别显示。

---

# 394. Exchange Filter Rejection

显示原因。

---

# 395. No Hardcoded Precision

---

# 396. Execution Request Identity

必须显示：

```text
executionRequestId
business identity / idempotency ref
```

---

# 397. ClientOrderId Provenance

显示：

```text
generated by QSP
```

不提供编辑。

---

# 398. Risk Reservation

如果 10E保留 risk reservation：

可显示：

```text
risk reservation state
```

---

# 399. Capital Reservation

与 risk reservation分开。

---

# 400. No “Reserved” Single Ambiguous Field

---

# 401. Account Reconciliation

Order detail可显示：

```text
last exchange observation
```

---

# 402. Observation Source

例如：

```text
private stream
REST query
reconciliation
recovery
```

---

# 403. Observation Time

显示：

```text
exchange event time
observedAt
```

---

# 404. Recovery Imported Facts

DR/restore后导入的 Exchange facts：

必须显示：

```text
recovery provenance
```

---

# 405. Orphan Exchange Fact

如果无法绑定到 StrategyVersion/Position：

UI必须：

```text
ORPHAN / UNBOUND
```

而不是自动归当前 Champion。

---

# 406. External Manual Activity

如果 Reconciliation识别：

```text
EXTERNAL_MANUAL_ACTIVITY
```

Trading UI明确标识。

---

# 407. External Activity Is Not QSP Strategy Trade

---

# 408. Account Balance Differences

不在 14D自行修复。

---

# 409. Audit Actor Snapshot

操作/恢复 timeline可显示：

```text
effectiveActor
initiatorActor
```

如有权限。

---

# 410. No Human Attribution To Automation Only

遵 12A。

---

# 411. Security

Trading details属于：

```text
production-sensitive business data
```

---

# 412. No Credential Material

Order detail绝不显示：

```text
API key
signature
secret
raw Authorization header
```

---

# 413. Exchange Request / Response

如需 debug：

只显示：

```text
sanitized protocol metadata
```

---

# 414. No Full Raw Payload By Default

---

# 415. Browser Console

不得打印完整 sensitive trading DTO。

---

# 416. Frontend Error Telemetry

不得带：

```text
secret
raw credentials
full account payload
```

---

# 417. Export

V1不提供：

```text
full account order/fill CSV export
```

除非后续数据导出治理。

---

# 418. Copy

允许：

```text
IDs
reason codes
hashes
```

---

# 419. No Copy Secret

---

# 420. Accessibility

必须：

```text
Order state not color-only
Position state not color-only
UNKNOWN has text/icon
partial fill progress has numeric text
timeline keyboard accessible
lineage graph has textual alternative
financial values have labels
```

---

# 421. Lineage Graph Text Alternative

至少：

```text
ordered node list
```

---

# 422. Table Accessibility

header/row semantics。

---

# 423. Confirmation Dialog

focus trap / keyboard safe。

---

# 424. No Keyboard Shortcut For Cancel/Recovery

---

# 425. Responsive

Desktop优先。

---

# 426. Narrow Screen

必须仍看到：

```text
State
Symbol
Qty
UNKNOWN warning
PnL
StrategyVersion
```

---

# 427. Mobile

V1 read-only可用。

Production cancel/recovery：

可禁用并要求 desktop。

---

# 428. No Security Reliance On Screen Size

backend authority不变。

---

# 429. Frontend Loading States

独立：

```text
list initial
list refresh
detail initial
timeline
lineage
mutation
```

---

# 430. Mutation Loading

按钮 disabled，

但 detail继续显示当前 state。

---

# 431. Mutation Success

不直接显示 terminal state。

先：

```text
command accepted
→ refetch
```

---

# 432. Mutation Accepted vs Completed

必须区分。

---

# 433. Long-Running Recovery

返回：

```text
202 + operation/job ref
```

---

# 434. UI Shows

```text
Recovery requested
```

不是：

```text
Recovered
```

---

# 435. Error States

必须区分：

```text
403
404
409
validation
unknown outcome
service unavailable
```

---

# 436. Unknown Order Missing

如果 Order detail 404：

不能：

```text
assume exchange order gone
```

只是 QSP resource not found/unauthorized。

---

# 437. API Response Staleness

详情可带：

```text
revision
asOf
```

---

# 438. Capability Staleness

mutation提交：

必须带 latest revision。

---

# 439. Browser Multi-Tab

两个 tab cancel/recovery：

backend concurrency/idempotency保障。

---

# 440. UI Conflict

后提交者看到：

```text
state changed
```

---

# 441. No Cross-Tab Local Lock As Authority

---

# 442. Backend Metrics

建议：

```text
qsp_trading_console_requests_total{operation,result}
qsp_trading_console_duration_seconds{operation}
qsp_trading_console_unknown_orders
qsp_trading_console_active_positions
```

---

# 443. High-Cardinality

禁止 labels：

```text
orderId
positionId
clientOrderId
```

---

# 444. UNKNOWN Order Metric

权威 operational metric应来自 trading domain，

不是 console duplicate metric。

Console只可：

```text
reuse
```

---

# 445. No New Business Metric Authority

---

# 446. Frontend Telemetry

可：

```text
page load failure
SSE reconnect
command UI error
```

---

# 447. No Financial Values In Analytics

---

# 448. Performance

列表查询 bounded。

---

# 449. Detail Query

按主键/index。

---

# 450. Timeline

cursor/bounded。

---

# 451. Fills

大历史 cursor。

---

# 452. No Full Lifetime Fetch On Position If Huge

V1 Position通常 fills少，

仍设计 bounded timeline。

---

# 453. Lineage

节点有限。

---

# 454. Query Benchmark

建议：

```text
PERF-TRADING-ORDERS-001
PERF-TRADING-POSITIONS-001
PERF-TRADING-DETAIL-001
```

---

# 455. Query Plan

12J验证。

---

# 456. No DB Full Scan

尤其：

```text
UNKNOWN orders
active positions
recent fills
```

---

# 457. Required Backend Tests — Portfolio

至少：

```text
empty portfolio
capital reservation
open position
partial entry
partial exit
closed position
deep hold
realized/unrealized PnL
```

---

# 458. Conservation Test

read model必须与：

```text
CostBasisCapital
= available + frozen + positionCapital
```

一致。

---

# 459. Backend Test — No UI Recalculation Dependency

API直接返回 authoritative values。

---

# 460. Required Backend Tests — Orders

```text
CREATED
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
FILLED
CANCEL_PENDING
CANCELLED
REJECTED
UNKNOWN
```

---

# 461. UNKNOWN Test

必须：

```text
same clientOrderId
reservation retained
recovery state
```

---

# 462. Partial Fill Test

```text
requested
filled
remaining
fills
reservation
position effect
```

---

# 463. Cancel After Partial Test

existing Fill保留。

---

# 464. Required Backend Tests — Fills

```text
immutable
duplicate exchange trade ignored
actual fee
fee asset
quote fee valuation
order lineage
position lineage
```

---

# 465. Required Backend Tests — Positions

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
CLOSED
CANCELLED
FAILED
```

---

# 466. Strategy Lineage Test

Champion changes：

old Position origin不变。

---

# 467. PnL Test

必须与 05F exact formulas一致。

---

# 468. Required Backend Tests — Intent

```text
OPEN_POSITION
CLOSE_POSITION
NO_CAPITAL
market not ready
restriction
risk deny
allowed
```

---

# 469. Required Backend Tests — Execution Request

```text
created
order linked
recovery required
job linked
terminal
```

---

# 470. Read-Only Tests

所有 GET：

```text
no side effect
```

---

# 471. No Exchange Call Test

GET pages：

```text
FakeExchange request count unchanged
```

---

# 472. No Recovery Trigger Test

Order detail GET：

```text
does not enqueue ORDER_RECOVERY
```

---

# 473. Recovery Command Test

若支持：

```text
existing identity only
same clientOrderId
no submit-new
```

---

# 474. Cancel Command Test

若支持：

```text
typed cancel intent
no direct exchange in controller
same Order identity
partial fill preserved
```

---

# 475. API Idempotency Test

Recovery/cancel重复：

```text
same key + same payload
→ same logical result
```

---

# 476. Different Payload Same Key

```text
409
```

---

# 477. Concurrency Test

Order revision变：

```text
409
```

---

# 478. Permission Tests

server-side read/mutation。

---

# 479. No Data Leak Test

unauthorized fills/orders不序列化。

---

# 480. PostgreSQL Testcontainers

覆盖：

```text
list filters
UNKNOWN index
clientOrderId lookup
exchangeOrderId lookup
fill lookup
active position
strategy lineage
timeline
```

---

# 481. No H2

---

# 482. Redis Loss Test

correctness unaffected。

---

# 483. Frontend Unit Tests — Portfolio

至少：

```text
empty
capital split
PnL positive
PnL negative
stale price
reservation
```

---

# 484. Frontend Unit Tests — Position

```text
all states
deep hold
partial exit
dust
origin StrategyVersion
Champion differs
```

---

# 485. Frontend Unit Tests — Order

```text
UNKNOWN
partial fill
cancel pending
rejected
filled
```

---

# 486. UNKNOWN Visual Test

不能使用：

```text
FAILED copy
```

---

# 487. Recovery UX Test

按钮：

```text
Request Recovery Check
```

不是：

```text
Retry Submit
```

---

# 488. Recovery Button Absence

如果 backend capability false：

隐藏/禁用。

---

# 489. Cancel UX Test

如果 supported：

```text
request semantics
not immediate cancelled
```

---

# 490. Fill Tests

actual fee precision。

---

# 491. Intent Tests

DENY不显示 Order failure。

---

# 492. Lineage Tests

missing downstream正常。

---

# 493. Timeline Tests

event ordering + tie-break。

---

# 494. Deep Link Tests

Order→Fill→Position→Strategy→Market→Audit。

---

# 495. Financial Precision Tests

DecimalString不丢精度。

---

# 496. Time Tests

event vs observed。

---

# 497. Permission Revocation Test

page open时权限失效：

```text
sensitive cache removed
403
```

---

# 498. Offline Test

mutation disabled。

---

# 499. SSE Tests

duplicate/out-of-order/resync。

---

# 500. No Delta Double-Apply Test

duplicate Fill SSE：

```text
does not add PnL twice
```

通过：

```text
refetch/revision
```

保证。

---

# 501. Accessibility Tests

state text / timeline / graph alternative。

---

# 502. Playwright Scenario Set

建议新增：

```text
E2E-UI-TRADING-PORTFOLIO-001
E2E-UI-TRADING-ORDER-LINEAGE-001
E2E-UI-TRADING-UNKNOWN-ORDER-001
E2E-UI-TRADING-PARTIAL-FILL-001
E2E-UI-TRADING-PARTIAL-CANCEL-001
E2E-UI-TRADING-POSITION-LIFECYCLE-001
E2E-UI-TRADING-STRATEGY-LINEAGE-001
E2E-UI-TRADING-NO-CAPITAL-001
E2E-UI-TRADING-PERMISSION-001
E2E-UI-TRADING-SSE-RESYNC-001
```

---

# 503. `E2E-UI-TRADING-PORTFOLIO-001`

流程：

```text
seed legal portfolio
→ available/frozen/position/equity visible
→ active positions
→ reservations
→ exact values
```

---

# 504. `E2E-UI-TRADING-ORDER-LINEAGE-001`

```text
Decision
→ Intent
→ Eligibility
→ Risk
→ Reservation
→ ExecutionRequest
→ Order
→ Fill
→ Position
```

每层可 deep-link。

---

# 505. `E2E-UI-TRADING-UNKNOWN-ORDER-001`

```text
timeout-after-accept
→ UNKNOWN
→ warning
→ no Retry Submit
→ same clientOrderId
→ reservation retained
→ Recovery Check
→ Exchange order found
→ state converges
```

---

# 506. `E2E-UI-TRADING-PARTIAL-FILL-001`

```text
Order partial
→ exact fills
→ filled/remaining
→ reservation remaining
→ Position quantity matches fills
```

---

# 507. `E2E-UI-TRADING-PARTIAL-CANCEL-001`

如果 cancellation正式支持：

```text
partial fill
→ cancel request
→ CANCEL_PENDING
→ CANCELLED
→ Fill retained
→ Position retained for fill quantity
```

如果 V1不支持 manual cancellation：

此场景只验证：

```text
backend/system cancellation projection
```

不要求 UI mutation。

---

# 508. `E2E-UI-TRADING-POSITION-LIFECYCLE-001`

```text
PENDING_ENTRY
→ OPEN
→ DEEP_HOLD
→ PENDING_EXIT
→ CLOSED
```

按 fixture/actual domain flow。

---

# 509. `E2E-UI-TRADING-STRATEGY-LINEAGE-001`

```text
Position opened by V1
→ Champion switches V2
→ Position still V1
→ exit lineage remains V1
```

---

# 510. `E2E-UI-TRADING-NO-CAPITAL-001`

```text
Decision
→ Intent
→ Eligibility DENY(NO_CAPITAL)
→ no ExecutionRequest
→ no Order
```

UI准确。

---

# 511. `E2E-UI-TRADING-PERMISSION-001`

```text
POSITION_READ only
→ Position visible
→ Order/Fill restricted
→ hidden data not serialized
```

---

# 512. `E2E-UI-TRADING-SSE-RESYNC-001`

```text
Order partial
→ SSE disconnect
→ more Fill(s)
→ reconnect
→ REST resync
→ exact final Fill/Position/PnL
→ no double application
```

---

# 513. Traceability Candidate Requirements

13C至少新增：

```text
QSP-14D-REQ-001 Trading UI must preserve Decision→Intent→Eligibility→Risk→ExecutionRequest→Order→Fill→Position lineage
QSP-14D-REQ-002 Trading UI must not expose arbitrary manual order creation
QSP-14D-REQ-003 UNKNOWN Order must not be presented as FAILED
QSP-14D-REQ-004 UNKNOWN Order UI must not offer blind resubmit with new clientOrderId
QSP-14D-REQ-005 PARTIALLY_FILLED must preserve exact filled and remaining quantities
QSP-14D-REQ-006 Fill fee shown as actual Exchange-observed fee, not configured estimate
QSP-14D-REQ-007 Position must preserve originating StrategyVersion after Champion changes
QSP-14D-REQ-008 frontend must not calculate authoritative PnL
QSP-14D-REQ-009 Exchange balance must not be presented as QSP Position
QSP-14D-REQ-010 page load and refresh must not trigger Exchange/trading/recovery side effects
QSP-14D-REQ-011 cancelled partially-filled Order must preserve existing Fill and Position effects
QSP-14D-REQ-012 denied TradingIntent must not be presented as failed Order
QSP-14D-REQ-013 duplicate/out-of-order SSE must not double-apply financial effects
QSP-14D-REQ-014 unauthorized trading detail data must not be serialized to the client
```

---

# 514. Q0 Candidate Requirements

至少：

```text
QSP-14D-REQ-001
QSP-14D-REQ-002
QSP-14D-REQ-003
QSP-14D-REQ-004
QSP-14D-REQ-005
QSP-14D-REQ-006
QSP-14D-REQ-007
QSP-14D-REQ-008
QSP-14D-REQ-009
QSP-14D-REQ-010
QSP-14D-REQ-011
QSP-14D-REQ-013
QSP-14D-REQ-014
```

---

# 515. Q1 Candidate Requirements

至少：

```text
QSP-14D-REQ-012
```

---

# 516. Documentation

Codex必须生成：

```text
docs/frontend/TRADING-OPERATIONS-WORKBENCH.md
docs/frontend/ORDER-STATE-UX.md
docs/frontend/POSITION-LIFECYCLE-UX.md
docs/frontend/TRADING-LINEAGE-UX.md
docs/frontend/UNKNOWN-ORDER-OPERATOR-UX.md
```

---

# 517. `TRADING-OPERATIONS-WORKBENCH.md`

至少：

```text
routes
pages
permissions
read-only vs governed actions
deep links
SSE
```

---

# 518. `ORDER-STATE-UX.md`

至少：

```text
status semantics
UNKNOWN
partial fill
cancel pending
terminal states
timestamps
```

---

# 519. `POSITION-LIFECYCLE-UX.md`

至少：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
CLOSED
CANCELLED
FAILED
economics
StrategyVersion
```

---

# 520. `TRADING-LINEAGE-UX.md`

至少：

```text
Decision
Intent
Eligibility
Risk
Reservation
ExecutionRequest
Order
Fill
Position
```

---

# 521. `UNKNOWN-ORDER-OPERATOR-UX.md`

至少：

```text
UNKNOWN meaning
same clientOrderId
no blind retry
reservation
recovery check
possible outcomes
incident/reconciliation
```

---

# 522. Implementation Tasks

## Task 1 — Trading Read APIs

补齐：

```text
Portfolio
Position
Order
Fill
Intent
ExecutionRequest
Lineage
Timeline
```

typed read contracts。

## Task 2 — Portfolio Page

实现资金/PnL/reservation视图。

## Task 3 — Position List

active/historical filters。

## Task 4 — Position Detail

economics/lifecycle/lineage/timeline。

## Task 5 — Order List

operational statuses与UNKNOWN优先。

## Task 6 — Order Detail

recovery/fills/reservation/lineage。

## Task 7 — Fill Explorer

immutable actual execution facts。

## Task 8 — Intent Explorer

Decision→Intent→Eligibility/Risk。

## Task 9 — Execution Request Explorer

side-effect boundary与job/recovery。

## Task 10 — TradingLineageGraph

统一跨实体链。

## Task 11 — TradingTimeline

统一 timeline。

## Task 12 — StrategyVersion Links

所有相关实体保留 origin/version。

## Task 13 — Market Workbench Links

focus entity/time。

## Task 14 — Risk/Reconciliation Links

复用相关页面。

## Task 15 — UNKNOWN UX

warning/no blind retry/recovery capability。

## Task 16 — Recovery Command

仅在现有 formal capability存在时实现。

## Task 17 — Cancellation Command

仅在 formal 10C capability存在时实现。

## Task 18 — Idempotency / Concurrency

12I compatible。

## Task 19 — SSE

revision-aware invalidation。

## Task 20 — Permission Filtering

backend + frontend。

## Task 21 — Decimal / Time

exact formatting。

## Task 22 — Accessibility

state/timeline/graph。

## Task 23 — Performance

bounded queries + indexes。

## Task 24 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 25 — Traceability

13C requirements/scenarios。

## Task 26 — Documentation

生成第 516 节文件。

---

# 523. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /trading/portfolio
- /trading/positions
- /trading/positions/:id
- /trading/orders
- /trading/orders/:id
- /trading/fills
- /trading/fills/:id
- /trading/intents
- /trading/intents/:id
- /trading/execution-requests
- /trading/execution-requests/:id

Portfolio:
- capital:
- reservations:
- realized PnL:
- unrealized PnL:
- equity:
- utilization:
- asOf/revision:

Positions:
- list:
- states:
- entry economics:
- exit economics:
- partial exit:
- dust:
- DEEP_HOLD:
- exit mode:
- StrategyVersion lineage:
- timeline:

Orders:
- list:
- statuses:
- UNKNOWN:
- partial fills:
- clientOrderId:
- exchangeOrderId:
- recovery:
- cancellation:
- capabilities:
- timeline:

Fills:
- immutable identity:
- actual fee:
- fee asset:
- fee quote value:
- order lineage:
- position lineage:

Trading Intents:
- source Decision:
- type:
- Eligibility:
- NO_CAPITAL:
- RiskAdmission:
- reasons:
- downstream state:

Execution Requests:
- identity:
- reservation:
- Order:
- Job:
- recovery:

Lineage:
- Decision:
- Intent:
- Eligibility:
- Risk:
- Reservation:
- ExecutionRequest:
- Order:
- Fill:
- Position:

Cross Links:
- StrategyVersion:
- Market Workbench:
- Risk:
- Reconciliation:
- Incident:
- Integrity:
- Audit:

Governed Actions:
- manual order creation: ABSENT
- recovery request:
- cancellation request:
- idempotency:
- expected revision:
- unknown command outcome:

SSE:
- events:
- invalidation:
- revision:
- duplicate:
- out-of-order:
- resync:

Permissions:
- read:
- recovery:
- cancellation:
- server filtering:

Security:
- no secrets:
- no direct Exchange:
- no raw trading payload logging:
- no hidden data leakage:

Performance:
- operation IDs:
- indexes:
- bounded pagination:

Accessibility:
- badges:
- partial fill:
- timeline:
- graph text alternative:

Traceability:
- QSP-14D requirements:
- E2E scenarios:

Documentation:
- TRADING-OPERATIONS-WORKBENCH.md
- ORDER-STATE-UX.md
- POSITION-LIFECYCLE-UX.md
- TRADING-LINEAGE-UX.md
- UNKNOWN-ORDER-OPERATOR-UX.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
- component:
- Playwright:

Verification:
- mvn test
- mvn verify
- frontend lint
- frontend typecheck
- frontend unit tests
- frontend build
- Playwright
- traceability validation

Changed files:
- ...

Deferred:
- manual discretionary trading
- direct manual order entry
- chart trading
- arbitrary Position close
- multi-broker OMS
- withdrawal/deposit console
- browser risk/PnL engines

TODO:
- ...

Blockers:
- ...
```

---

# 524. Acceptance Criteria

完成后必须满足：

1. Signal ≠ Edge。
2. Edge ≠ Decision。
3. Decision ≠ Intent。
4. Intent ≠ Eligibility PASS。
5. Eligibility PASS ≠ Risk PASS。
6. Risk PASS ≠ ExecutionRequest submitted。
7. ExecutionRequest ≠ Order。
8. Order ≠ Fill。
9. Fill ≠ Position。
10. Exchange balance ≠ QSP Position。
11. Position ≠ Current Champion。
12. available ≠ exchange free balance。
13. frozen ≠ position capital。
14. position capital ≠ unrealized PnL。
15. cost basis ≠ market value。
16. realized ≠ unrealized PnL。
17. gross proceeds ≠ net sell income。
18. configured feeRate ≠ actual Fill fee。
19. Order created ≠ Exchange accepted。
20. SUBMITTING ≠ SUBMITTED。
21. UNKNOWN ≠ FAILED。
22. UNKNOWN ≠ retry-with-new-id。
23. PARTIAL ≠ FILLED。
24. Cancel Requested ≠ Cancelled。
25. Cancelled ≠ no Fill。
26. DEEP_HOLD ≠ failed。
27. NO_CAPITAL ≠ risk rejection。
28. Entry Block ≠ Execution Halt。
29. Reconciliation mismatch ≠ auto repair。
30. browser timeout ≠ server did nothing。
31. no arbitrary manual OPEN order。
32. no arbitrary manual CLOSE order。
33. no bypass Intent。
34. no bypass Eligibility。
35. no bypass Risk。
36. no bypass ExecutionRequest。
37. no direct Exchange。
38. no invented Order state。
39. no Fill inference。
40. no Position-from-balance inference。
41. no frontend PnL authority。
42. no fee recalculation authority。
43. no local reservation release。
44. no blind UNKNOWN retry。
45. UNKNOWN not failed UX。
46. partial fill exact quantities。
47. StrategyVersion lineage preserved。
48. Decision→Intent→Request→Order lineage preserved。
49. Order→Fill preserved。
50. Position→Fill preserved。
51. Paper/Live separation完成。
52. Production context persistent。
53. Live/Guard/Restriction persistent。
54. timestamps explicit。
55. stale/unknown explicit。
56. DecimalString完成。
57. typed/idempotent mutations完成。
58. formal operator authority ceiling完成。
59. read page no Exchange operation。
60. read refresh no Exchange operation。
61. opening UNKNOWN no recovery side effect。
62. routes完成。
63. read permissions完成。
64. no manual order permission完成。
65. Portfolio page完成。
66. Portfolio authority完成。
67. capital formulas显示一致。
68. no “Cash” ambiguity。
69. reservation drill-down完成。
70. active Position states完成。
71. Position list/detail完成。
72. origin StrategyVersion完成。
73. current Champion不覆盖 origin。
74. entry economics完成。
75. actual fee asset完成。
76. no fee conversion guess。
77. current economics asOf完成。
78. exit economics完成。
79. net income/profit semantics完成。
80. partial exit完成。
81. dust不假close完成。
82. DEEP_HOLD中性状态完成。
83. exit mode完成。
84. entry-time config snapshot完成。
85. Position timeline完成。
86. no fabricated events。
87. Order list完成。
88. operational default filters完成。
89. Order states完成。
90. UNKNOWN高可见完成。
91. exact filled/remaining完成。
92. Order detail完成。
93. QSP/client/exchange IDs分离。
94. UNKNOWN recovery status完成。
95. no Retry Submit按钮。
96. Recovery Check语义完成。
97. recovery same identity完成。
98. cancellation capability条件化完成。
99. no direct exchange cancel完成。
100. cancel confirmation上下文完成。
101. unknown order cancel默认保守完成。
102. cancel pending语义完成。
103. cancel timeout不假成功完成。
104. Fill list/detail完成。
105. Fill immutable UX完成。
106. actual fee显示完成。
107. no edit/delete Fill。
108. Intent list/detail完成。
109. Intent without Order正常显示。
110. NO_CAPITAL不是Order failure完成。
111. eligibility/risk分离完成。
112. no frontend eligibility calc。
113. ExecutionRequest list/detail完成。
114. job relation完成。
115. no generic retry完成。
116. LineageGraph完成。
117. missing downstream正常完成。
118. deep links完成。
119. timeline完成。
120. initiator/effective actor语义完成。
121. UNKNOWN surfaces完成。
122. UNKNOWN age/backend threshold完成。
123. partial fill UX完成。
124. cancel-after-partial preserves Fill完成。
125. no UI assumption any-fill=open-complete完成。
126. recovery button idempotent完成。
127. capability DTO完成。
128. expectedRevision完成。
129. no optimistic cancel state。
130. Position V1 read-only完成。
131. no manual Sell Now完成。
132. trailing values backend authority完成。
133. SIGNAL_AND_PROFIT backend authority完成。
134. Position origin config完成。
135. market deep link完成。
136. list filters完成。
137. server search完成。
138. cursor pagination完成。
139. server sort完成。
140. no row high-risk action完成。
141. fill no mutation完成。
142. intent no mutation完成。
143. execution request no direct retry完成。
144. risk context完成。
145. reconciliation context完成。
146. integrity/incident context完成。
147. execution halt banner完成。
148. Live disabled不等于所有页面禁用完成。
149. execution mode labels完成。
150. no Paper/Live silent merge完成。
151. API set完成。
152. no POST /orders manual endpoint。
153. no generic status PATCH。
154. recovery/cancel typed DTO完成。
155. no clientOrderId override。
156. DecimalString/Instant完成。
157. unknown mutation outcome完成。
158. same idempotency key retry完成。
159. 409 refresh完成。
160. module public APIs完成。
161. no internal repo access。
162. no new authority module。
163. bounded projections完成。
164. no giant aggregate serialization。
165. operation IDs完成。
166. OPERATIONAL workload完成。
167. index expectations完成。
168. PostgreSQL authority完成。
169. Redis non-authority完成。
170. Redis loss correctness完成。
171. SSE REST snapshot模式完成。
172. duplicate/out-of-order safe完成。
173. no browser delta PnL累加。
174. RESYNC完成。
175. offline stale完成。
176. reconnect before mutations完成。
177. frontend structure完成。
178. shared components复用完成。
179. Order/Position badges完成。
180. no Number business logic完成。
181. no good/bad trade labels。
182. reason code mapping完成。
183. lineage examples完成。
184. governed command framework完成。
185. idempotency lifetime完成。
186. page refresh unknown command handling完成。
187. structured reasons完成。
188. confirmation wording完成。
189. trend read model完成。
190. table critical columns完成。
191. local column preferences only完成。
192. quick filters完成。
193. no expensive total count requirement。
194. stable row key完成。
195. live detail auto-refresh完成。
196. business time semantics完成。
197. browser clock not threshold authority完成。
198. stale PnL处理完成。
199. fee breakdown完成。
200. precision/exchange normalization显示完成。
201. risk/capital reservations分离完成。
202. exchange observation provenance完成。
203. DR imported facts provenance完成。
204. orphan facts不绑定Champion完成。
205. external manual activity标识完成。
206. secret-free trading UI完成。
207. safe debug metadata完成。
208. accessibility完成。
209. mobile read-only baseline完成。
210. loading states完成。
211. command accepted vs completed完成。
212. long-running recovery 202完成。
213. API error states完成。
214. multi-tab concurrency依赖backend完成。
215. metrics无高基数完成。
216. performance bounded完成。
217. query benchmarks登记完成。
218. backend portfolio tests完成。
219. conservation tests完成。
220. order state tests完成。
221. UNKNOWN tests完成。
222. partial fill tests完成。
223. cancel-after-partial tests完成。
224. fill tests完成。
225. position lifecycle tests完成。
226. Strategy lineage tests完成。
227. PnL tests完成。
228. intent tests完成。
229. execution request tests完成。
230. GET read-only tests完成。
231. no Exchange-call tests完成。
232. no recovery-trigger GET tests完成。
233. recovery command tests完成（如 capability存在）。
234. cancellation tests完成（如 capability存在）。
235. API idempotency tests完成。
236. concurrency tests完成。
237. permission/data leak tests完成。
238. PostgreSQL Testcontainers完成。
239. no H2完成。
240. Redis loss test完成。
241. frontend portfolio tests完成。
242. position tests完成。
243. order/UNKNOWN tests完成。
244. recovery UX tests完成。
245. fill precision tests完成。
246. intent tests完成。
247. lineage/timeline tests完成。
248. deep link tests完成。
249. permission revoke tests完成。
250. offline/SSE tests完成。
251. no delta double-apply tests完成。
252. accessibility tests完成。
253. Playwright Portfolio完成。
254. Order lineage E2E完成。
255. UNKNOWN Order E2E完成。
256. Partial Fill E2E完成。
257. Partial Cancel E2E按capability完成。
258. Position lifecycle E2E完成。
259. Strategy lineage E2E完成。
260. NO_CAPITAL E2E完成。
261. Permission E2E完成。
262. SSE Resync E2E完成。
263. 13C requirements登记完成。
264. Q0/Q1 classification完成。
265. documentation生成完成。
266. `mvn test`通过。
267. `mvn verify`通过。
268. frontend lint通过。
269. frontend typecheck通过。
270. frontend unit tests通过。
271. frontend build通过。
272. Playwright通过。
273. traceability validation通过。

---

# 525. Final Constraint

QSP Trading Operations Console 必须始终遵循：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Order
→ Exchange Observation
→ Fill
→ Position
→ Portfolio / PnL
```

所有页面必须清楚表达：

```text
what was decided
what was intended
what was admitted
what was reserved
what external side effect was requested
what Exchange state is known
what Fill actually happened
what Position exists
what financial effect was realized
```

UNKNOWN Order 必须始终遵循：

```text
UNKNOWN
→ same Order identity
→ same clientOrderId
→ reservation preserved
→ recovery / reconciliation
→ authoritative convergence
```

绝不：

```text
UNKNOWN
→ FAILED
→ Retry Submit
→ new clientOrderId
```

Partial Fill 必须始终遵循：

```text
Requested Qty
→ actual Fill(s)
→ Filled Qty
→ Remaining Qty
→ proportional reservation/cost-basis effects
→ actual Position quantity
```

绝不：

```text
first Fill
→ pretend full Order filled
```

Position 必须始终遵循：

```text
originating StrategyVersion
→ lifetime retained
→ current Champion changes do not rewrite history
```

Financial UI 必须始终遵循：

```text
actual Fill
→ actual fee
→ acquisition cost
→ net sell income
→ released acquisition cost
→ realized net profit
```

绝不：

```text
configured feeRate
→ overwrite actual Exchange Fill fee
```

绝不：

```text
Exchange balance
→ invent QSP Position
```

绝不：

```text
Order status
→ invent Fill
```

绝不：

```text
browser
→ calculate authoritative PnL / Risk / Eligibility
```

绝不：

```text
Trading page load
→ Exchange query/recovery/order mutation as hidden side effect
```

绝不：

```text
Trading Console
→ generic manual Buy/Sell terminal
```

绝不：

```text
Cancel request
→ immediately show CANCELLED
```

绝不：

```text
Champion V2
→ relabel V1 Position as V2
```

必须始终成立：

```text
PortfolioView
= backend-authoritative capital/PnL projection

Position
= QSP independent lifecycle entity

Order
= QSP external-execution request state with stable identity

Fill
= immutable Exchange-observed execution fact

TradingIntent
= requested economic action before admission

TradeEligibility
= deterministic trading admission evidence

RiskAdmission
= financial/safety admission evidence

CapitalReservation
= atomically reserved economic capacity

ExecutionRequest
= durable side-effect request identity

TradingLineageGraph
= causal explanation across all trading layers

TradingTimeline
= business-time ordered evidence view

UNKNOWN Order UX
= recovery-first, never blind-retry semantics

Trading Operations Console
= observation + governed recovery surface, never an authority-bypassing manual trading terminal
```

只有当 QSP 能明确回答：

```text
这个Position到底由哪个StrategyVersion建立？
当前Champion变化以后为什么这个Position仍属于旧版本？
这个Order是由哪个Decision、Intent和ExecutionRequest产生？
这个Intent为什么没有生成Order，是NO_CAPITAL、Risk DENY还是别的原因？
Order现在到底是SUBMITTED、PARTIALLY_FILLED还是UNKNOWN？
UNKNOWN为什么不能按FAILED处理？
它使用的clientOrderId是什么，Recovery是否仍围绕同一身份？
Partial Fill以后到底成交了多少、还剩多少、冻结资金还剩多少？
Cancel以后为什么已经发生的Fill仍然必须保留？
这个Fill的实际fee是多少，fee asset是什么？
这个Position的AcquisitionCost、NetSellIncome和NetProfit分别是什么？
为什么Exchange balance不能直接当Position？
为什么打开Order详情页不会暗中向Exchange重新下单或恢复？
为什么Trading Console里没有一个绕过Strategy/Risk的“Buy Now”按钮？
```

QSP 才真正拥有一个适合真实资金交易运营的 Order / Position Workbench，而不是一个把“策略想法、订单请求、交易所响应和实际经济结果”混成同一层的普通交易后台。
