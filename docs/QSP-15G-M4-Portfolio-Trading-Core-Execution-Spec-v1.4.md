> **SPEC-M4-W08-ENTRY-01 / Issue #57 candidate — NOT CANONICAL / PENDING HUMAN RE-REVIEW.** QSP-INDEX v1.3 continues to select QSP-05F v1.2 and QSP-15G v1.3. Existing Issue #44 candidate wording below is historical; no new rule takes effect from this copy.

# QSP-15G M4 Portfolio / Trading Core Execution Spec v1.4

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）
> **Document Type**: Codex Executable Milestone Specification
> **Version**: v1.4（Issue #57 候选；NOT CANONICAL / PENDING HUMAN RE-REVIEW）
> **Prior revision scope (historical)**: SPEC-M4-W07-B02-FIN-01 / Issue #44；在已验收 v1.2 上仅为 W07-B02 增加 QSP-05F v1.2 §149–152 的实施依赖、Requirement IDs 与验收向量。v1.1 G1–G3、v1.2 平均价 MathContext、原 REQ-001–054 及 W06 已验收实现不变；旧版本保留。Issue #44 [Human Direction](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) 已批准 A/B/C/D 财务方向；本候选仍须 PR #45 Human Re-Review、人工合并及准确 main CI 才可生效，不授权 B02 实施。
> **Milestone**: `M4 — Portfolio / Trading Core`
> **Repository**: `qsp/`
> **Backend**: `unx/`
> **Primary Modules**: `portfolio`, `trading`
> **Java Root Package**: `com.qsp`
> **Primary Goal**: 在不依赖真实 Exchange side effect 的前提下，建立 QSP 的资金、独立 Position、TradingIntent、TradeEligibility、原子 Capital Reservation、ExecutionRequest、Order、Fill、Fee、PnL 与 Profit Exit 金融 authority
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.1.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.1.md`
> - `QSP-05F-PnL与Profit-Exit-v1.2.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15D-M1-Architecture-Persistence与Core-Infrastructure-Execution-Spec-v1.0.md`
> - `QSP-15E-M2-Market-Data-Foundation-Execution-Spec-v1.0.md`
> - `QSP-15F-M3-Deterministic-Strategy-Runtime-Execution-Spec-v1.0.md`
> **Entry Condition**: M3 已 `ACCEPTED`；StrategyDecision、StrategyVersion、ConfigSnapshot、Signal/Edge 与 Market Public API 可用
> **Important**: 本规格只建立金融与 Trading Core，不实现真实 Binance Order API，不产生真实 Exchange side effect。`PaperExecutionGateway` 在 M5；`BinanceLiveExecutionGateway`、UNKNOWN Exchange recovery 与真实 Account Reconciliation 在后续 Live milestones 完成。

---

# 1. Objective

M4 是 QSP 从：

```text
“策略判断”
```

进入：

```text
“金融事实与执行准备”
```

的边界。

正式链：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Atomic Admission / Capital Reservation
→ Position Identity
→ ExecutionRequest
→ Order
→ Fill
→ Position Mutation
→ Portfolio Accounting
→ PnL / Settlement
```

M4 的关键目标不是连接 Binance。

M4 必须先证明：

```text
资金不会因为并发 BUY 被超卖
同一 StrategyDecision 不会创建多个 Intent
同一 Intent 不会创建多个 Position
同一 ExecutionRequest 不会创建多个逻辑 Order
同一 Fill 不会被应用两次
Partial Fill 不会丢失资金/数量
Partial Exit 不会错误关闭 Position
实际手续费进入成本/PnL
Position 始终绑定原始 StrategyVersion
PnL 公式在 Live/Paper/Backtest/Shadow 共享
```

M4 完成时，即使所有 Execution 结果都由：

```text
test fixture / deterministic fake result applicator
```

提供，也必须能够严格证明金融账本正确。

---

# 2. Fundamental Separation

必须永久成立：

```text
StrategyDecision
≠ TradingIntent

TradingIntent
≠ TradeEligibility

TradeEligibility
≠ Risk Admission

Eligibility PASS
≠ Capital Reserved

Capital Reservation
≠ Order

ExecutionRequest
≠ Order

Order
≠ Fill

Order Status
≠ Reconciliation Status

Order FILLED
≠ Local Fill Facts Complete

Order ACK
≠ Position Quantity Increased

Fill
= execution fact

Position
≠ Exchange Balance

Portfolio
≠ Exchange Account Balance

Available Capital
≠ Exchange Free USDT

Frozen Capital
≠ Exchange Locked Balance

Position Capital
≠ Current Market Value

Realized PnL
≠ Unrealized PnL

Gross Sell Amount
≠ Net Sell Income

Price Return
≠ Net Profit Rate

Configured feeRate
≠ Actual Fill Fee

Estimated Exit Fee
≠ Actual Exit Fee

UNKNOWN
≠ FAILED

REJECTED
≠ FAILED

CANCEL_REQUESTED
≠ CANCELLED

Partial Fill
≠ Full Fill

Partial Exit
≠ Position CLOSED

Dust
≠ Quantity Zero

Current Champion
≠ Position Origin StrategyVersion

Signal RED
≠ Sell All Exchange Asset

SELL_CANDIDATE
≠ SELL Decision
≠ CLOSE_POSITION Intent
≠ Execution
≠ Fill

NO_CAPITAL
≠ Stop Strategy System

Capital Utilization
≠ Risk Score

M4 Financial Core
≠ Paper Simulator

M4 Financial Core
≠ Live Exchange Adapter
```

---

# 3. Canonical Financial Identities

`QSP-05F` 是 05A 候选定义的后续正式收敛。

正式：

```text
CostBasisCapital
=
availableCapital
+ frozenCapital
+ positionCapital
```

在无外部现金流时：

```text
CostBasisCapital
=
initialCapital
+ realizedPnL
```

Equity：

```text
Equity
=
CostBasisCapital
+ unrealizedPnL
```

也即：

```text
Equity
=
initialCapital
+ realizedPnL
+ unrealizedPnL
```

前提：

```text
no external cash flow
```

---

# 4. Capital Utilization

正式采用 05F 覆盖 05A 尚未最终固定的 cost-based 定义：

```text
capitalUtilization
=
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

不是：

```text
(frozen + position) / equity
```

原因：

```text
市场涨跌不应改变“实际占用资金比例”的含义
```

分母：

```text
<= 0
```

时不伪造百分比。

内部：

```text
NOT_AVAILABLE / INCONSISTENT
```

由具体模型表示。

---

# 5. Canonical PnL

买入成本：

```text
AcquisitionCost
=
BuyQuoteAmount
+
BuyFeeQuoteValue
```

净卖出收入：

```text
NetSellIncome
=
SellQuoteAmount
-
SellFeeQuoteValue
```

实际净利润：

```text
NetProfit
=
NetSellIncome
-
ReleasedAcquisitionCost
```

完整关闭时：

```text
NetProfit
=
Actual Sell Proceeds
- Buy Cost
- Buy Fee
- Sell Fee
```

利润率：

```text
NetProfitRate
=
NetProfit / AcquisitionCost
```

部分退出：

```text
RealizedProfitRate
=
RealizedNetProfit / ReleasedAcquisitionCost
```

不得：

```text
(sellPrice - buyPrice) / buyPrice
```

冒充净利润率。

---

# 6. M4 Scope

M4 实现：

```text
Portfolio
PortfolioContext provider for Strategy
Capital buckets
CapitalReservation
atomic reserve / release / consume
active position slot accounting

Position
independent Position lifecycle
origin StrategyVersion binding
entry / exit fill application
partial fill
partial exit
deep hold
peak state
dust/residual truthful handling

TradingIntent
Decision → Intent mapping
Intent identity/idempotency/lifecycle

TradeEligibilityService
basic execution readiness model
BUY eligibility
SELL eligibility
position/symbol/version checks
capital/slot checks
exchange-rule capability contract
final atomic admission

ExecutionRequest
stable business identity
requested/normalized execution parameters
clientOrderId logical contract

Order
Order lifecycle
UNKNOWN semantic model
reconciliation status model

Fill
immutable fill facts
fill identity/idempotency
fee facts
fee conversion status

PnL
cost basis
partial cost release
realized PnL
unrealized PnL
valuation
portfolio aggregation
TradeRecord

Exit Policies
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
DEEP_HOLD semantics

persistence
transactional events
query APIs
concurrency tests
accounting invariant tests
architecture tests
```

---

# 7. M4 Non-Goals

明确不实现：

```text
Paper order matching
Paper slippage
Paper market impact
Binance private REST
Binance order submit
Binance cancel
Binance user data stream
real Exchange reconciliation
real Account balance reconciliation
Exchange credential
LiveTradingControl production activation
Kill Switch
Live risk policy
full 10E capital-protection rules
real fee API lookup
real BNB fee conversion market service
real UNKNOWN order recovery
Backtest execution simulator
Shadow execution simulator
```

M4 可以：

```text
model these states/contracts
test them with deterministic fixtures
```

但不连接真实外部系统。

---

# 8. Formal M4 → M5 Boundary

M4 完成：

```text
Decision
→ Intent
→ Eligibility
→ Reservation
→ ExecutionRequest
→ Order / Fill domain application
→ Position / Portfolio / PnL
```

其中：

```text
Execution result
```

由测试fixture注入。

M5 才实现：

```text
ExecutionGateway
→ PaperExecutionGateway
→ deterministic simulated order/fill generation
```

所以 M4 不得偷偷实现：

```text
BinanceExecutionGateway
```

或：

```text
PaperExecutionGateway
```

---

# 9. M4 Work Units

正式拆成：

```text
M4-W01 Portfolio Capital Model
M4-W02 Capital Reservation & Position Slot Admission
M4-W03 Independent Position Aggregate
M4-W04 TradingIntent & TradeEligibility
M4-W05 ExecutionRequest / Order Core
M4-W06 Fill / Fee / Settlement Application
M4-W07 PnL / Valuation / TradeRecord
M4-W08 Profit Exit Policies & Deep Hold
M4-W09 Decision-to-Financial-Core Orchestration
M4-W10 Accounting / Concurrency / Recovery-Semantic Verification
M4-EXIT-B01 Milestone Exit Review
```

---

# 10. Recommended Batch Plan

```text
M4-W01-B01 Portfolio / Capital Domain
M4-W01-B02 Portfolio Persistence / Snapshot Queries

M4-W02-B01 CapitalReservation Domain
M4-W02-B02 Atomic Reserve + Position Slot Concurrency

M4-W03-B01 Position Aggregate / Lifecycle
M4-W03-B02 Position Persistence / Fill Idempotency Hooks

M4-W04-B01 TradingIntent
M4-W04-B02 Eligibility Model / Providers
M4-W04-B03 Final Admission Transaction

M4-W05-B01 ExecutionRequest / ClientOrderId
M4-W05-B02 Order Aggregate / Persistence / Reconciliation State

M4-W06-B01 Fill / Fee Model
M4-W06-B02 Idempotent Fill Application Across Trading + Portfolio

M4-W07-B01 PnL / Cost Basis / Partial Release
M4-W07-B02 Valuation / Portfolio Aggregation / TradeRecord

M4-W08-B01 ExitPolicy SPI + Fixed / SignalAndProfit
M4-W08-B02 Trailing / Peak / DeepHold

M4-W09-B01 StrategyDecision → TradingIntent
M4-W09-B02 Intent → Admission → ExecutionRequest Skeleton

M4-W10-B01 Financial Invariant Harness
M4-W10-B02 Concurrency / Partial / Restart Semantics

M4-EXIT-B01
```

---

# 11. Risk Classification

```text
W01 = R3
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R3
W10 = R3
EXIT = R2
```

原因：

```text
任何资金/Fill/PnL错误
都可能在 M5/M11 被放大为经济错误
```

---

# 12. Module Ownership

`portfolio` 拥有：

```text
Portfolio
Capital
CapitalReservation accounting
Position
Position valuation
PnL
TradeRecord
Portfolio snapshots
```

`trading` 拥有：

```text
TradingIntent
TradeEligibility
ExecutionRequest
Order
Fill
Fee execution facts
execution orchestration contracts
```

---

# 13. Dependency Direction

正式允许：

```text
trading
→ portfolio.api
```

因为 Trading 需要：

```text
capital admission
position lookup/sellability
fill application
```

禁止：

```text
trading
→ portfolio.internal
```

Portfolio 不应依赖 Trading internal。

如需 Fill facts：

通过：

```text
portfolio.api command/event contract
```

传入规范化 facts。

---

# 14. No Cross-Module Repository

永远禁止：

```text
TradingIntentService
→ PositionRepositoryImpl
```

必须：

```text
TradingIntentService
→ portfolio.api.PortfolioTradingService
```

或正式等价公开contract。

---

# 15. M4-W01-B01 — Portfolio / Capital Domain

## Goal

建立 QSP 自己的资金账本，而不是 Exchange Balance 映射。

---

# 16. Portfolio Identity

至少：

```text
portfolioId UUID
accountingCurrency
initialCapital
availableCapital
frozenCapital
positionCapital
realizedPnL
revision
createdAt
updatedAt
```

`unrealizedPnL` / `equity` 可以：

```text
derived snapshot
```

不一定作为 mutable ledger field持久化。

---

# 17. Accounting Currency

V1：

```text
USDT
```

但 domain 使用：

```text
AssetCode / CurrencyCode
```

或等价。

不要：

```text
UsdtPortfolio
```

---

# 18. Initial Capital

早期实验：

```text
~ 20,000 USDT
```

只是配置/fixture。

不得硬编码：

```java
new BigDecimal("20000")
```

---

# 19. Target Allocation

早期：

```text
target order amount ~ 2,000 USDT
max active positions ~ 10
```

同样：

```text
not Java constants
```

---

# 20. Capital Buckets

必须：

```text
availableCapital
frozenCapital
positionCapital
```

---

# 21. Available Capital

含义：

```text
QSP allocatable strategy capital
```

不是：

```text
exchange free balance
```

---

# 22. Frozen Capital

含义：

```text
capital reserved for accepted but incomplete entry flow
```

---

# 23. Position Capital

含义：

```text
remaining acquisition cost / cost basis currently allocated into positions
```

不是：

```text
current market value
```

---

# 24. Realized PnL

只来自：

```text
settled exit Fill + Fee facts
```

---

# 25. Unrealized PnL

基于：

```text
explicit valuation price
explicit valuation time
estimated exit fee
remaining cost basis
```

---

# 26. Portfolio Snapshot

至少：

```text
portfolioId
accountingCurrency
availableCapital
frozenCapital
positionCapital
costBasisCapital
realizedPnL
unrealizedPnL
totalPnL
equity
capitalUtilization
activePositionCount
asOf
revision
```

---

# 27. Cost Basis Identity

每次资本变动后验证：

```text
available >= 0
frozen >= 0
positionCapital >= 0
```

以及在适用场景：

```text
costBasisCapital
=
available + frozen + positionCapital
```

---

# 28. No Double Count

如果卖出净收入已经：

```text
credited to availableCapital
```

计算 Equity 时不能再：

```text
+ realizedPnL
```

一次。

---

# 29. External Cash Flow

M4 V1：

```text
no in-run deposit / withdrawal
```

未来需要：

```text
PortfolioAdjustment
```

再建模。

不要把 Exchange额外资金自动加入Portfolio。

---

# 30. M4-W01-B02 — Persistence / Snapshot

至少 tables：

```text
portfolio
```

可增加：

```text
portfolio_accounting_entry
```

仅当05A/05F正式设计需要。

不要无理由建立 enterprise double-entry ledger。

---

# 31. Portfolio Concurrency

使用：

```text
revision/CAS
row lock
```

保证资本原子变更。

---

# 32. Portfolio Query

通过：

```text
portfolio.api
```

暴露只读 snapshot。

---

# 33. Strategy PortfolioContext

M3 的：

```text
PortfolioContextProvider
```

现在由 portfolio 模块正式实现。

---

# 34. Snapshot Time

使用：

```text
QspClock
```

估值Market Time另存。

---

# 35. W01 Tests

至少：

```text
initial capital
cost-basis identity
negative capital rejection
realized PnL negative allowed
equity
capital utilization
zero denominator
no double count
snapshot immutability
```

---

# 36. M4-W02-B01 — CapitalReservation Domain

## Goal

建立 BUY admission 的资金抢占事实。

---

# 37. CapitalReservation

至少：

```text
reservationId
portfolioId
tradingIntentId
positionId
requestedAmount
reservedAmount
consumedAmount
releasedAmount
state
createdAt
updatedAt
revision
```

---

# 38. Reservation State

建议：

```text
ACTIVE
PARTIALLY_CONSUMED
CONSUMED
RELEASED
```

如05A正式定义不同，以05A为准。

---

# 39. Core Conservation

始终：

```text
reservedAmount
=
consumedAmount
+ releasedAmount
+ remainingReservedAmount
```

---

# 40. Reserve

原子：

```text
available -= amount
frozen += amount
```

---

# 41. Consume

Entry Fill经济成本：

```text
frozen
→ positionCapital
```

---

# 42. Release

未使用余额：

```text
frozen
→ available
```

---

# 43. Partial Fill Example

冻结：

```text
2000
```

实际 Entry Fill成本：

```text
1200
```

订单结束后：

```text
1200 consumed to positionCapital
800 released to available
```

不得：

```text
positionCapital = 2000
```

---

# 44. Reservation Identity

一个：

```text
OPEN_POSITION TradingIntent
```

最多一个 active reservation。

---

# 45. Duplicate Reserve

同Intent重试：

```text
same reservation
```

不能再次扣 available。

---

# 46. Reservation Is Not Exchange Lock

---

# 47. Slot Reservation

除了资本还必须保护：

```text
maxActivePositions
```

---

# 48. Active States

V1计数：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
```

终态：

```text
CLOSED
CANCELLED
FAILED
```

不占slot。

---

# 49. Position Slot Race

场景：

```text
active = 9
max = 10
```

两个并发BUY：

最多一个通过。

---

# 50. M4-W02-B02 — Atomic Admission

最终 BUY admission 必须在一个短 PostgreSQL transaction 中：

```text
lock/check Portfolio
→ check available capital
→ check active slot
→ reserve capital
→ allocate PositionId
→ create PENDING_ENTRY Position
→ attach reservation
→ mark Intent RESERVED
→ create ExecutionRequest
→ commit
```

---

# 51. Final Admission ≠ Earlier Eligibility

之前：

```text
Eligibility says eligible
```

不能保证此刻还有资金。

因此最终：

```text
atomic admission
```

必须重检。

---

# 52. No Network

Admission transaction禁止：

```text
Exchange call
Market HTTP call
AI
sleep
```

---

# 53. Atomic Failure

任一失败：

```text
no reservation
no position
no request
```

---

# 54. NO_AVAILABLE_CAPITAL

如果资金不足：

```text
Intent REJECTED
Reason NO_AVAILABLE_CAPITAL
```

原始 StrategyDecision 保持 BUY。

---

# 55. POSITION_LIMIT_REACHED

同理。

---

# 56. No Capital Behavior

当无法新BUY：

系统仍继续：

```text
Market
Indicators
Signal
Strategy evaluation
existing Position management
SELL
```

不能全局停掉。

---

# 57. W02 Concurrency Tests

真实 PostgreSQL：

```text
20 concurrent reservations
available only enough for 10
→ exactly bounded accepted
→ no negative available
→ no duplicate reservation
```

另测：

```text
slot 9/10 + two concurrent BUY
→ max 10
```

---

# 58. M4-W03-B01 — Independent Position Aggregate

## Goal

每笔QSP仓位独立管理。

---

# 59. Position Identity

```text
positionId UUID
```

不得用：

```text
asset
entry order ID
timestamp
```

替代。

---

# 60. Position Core Fields

至少：

```text
positionId
portfolioId
symbol
strategyVersionId
entryTradingIntentId
exitDefinitionSnapshot/reference
state

acquiredQuantity
remainingQuantity

grossBuyQuoteAmount
entryFeeQuoteValue
acquisitionCost
remainingCostBasis
realizedPnL

averageEntryPrice

highestPrice
highestProfitRate
highestProfitRateAt

createdAt
openedAt
closedAt
updatedAt
revision
```

`averageEntryPrice` 按 QSP-05B v1.1 §24 为 gross BUY 成交的**派生价格投影**。精确 `grossBuyQuoteAmount` 与 gross 成交 BUY 基础资产累计数量必须分开可审计；若 Position 行不承载后者，Portfolio-owned 的有界持久累计记录可承载。现有 Position 的净 `acquiredQuantity` 不能充当 gross 分母；本条不要求在本规格 PR 修改 Position 实际存储结构。

---

# 61. Origin StrategyVersion

Position创建时绑定：

```text
strategyVersionId
```

终生不可变。

---

# 62. Champion Change

例如：

```text
Position A created by V1
Champion becomes V2
```

则：

```text
Position A remains V1-owned
```

---

# 63. Exit Definition

Position默认使用：

```text
originating StrategyVersion ExitDefinition
```

不得读取当前Champion。

---

# 64. Position State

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

# 65. No Order State Duplication

不增加：

```text
BUY_PARTIALLY_FILLED
SELL_PARTIALLY_FILLED
```

作为Position state。

数量由Fill表达。

---

# 66. PENDING_ENTRY

已创建逻辑Position，但尚未有有效entry quantity。

---

# 67. First Entry Fill

```text
PENDING_ENTRY
→ OPEN
```

并设置：

```text
openedAt = first accepted entry Fill executedAt
```

---

# 68. Partial Entry

即使订单未完全成交：

```text
valid fill > 0
→ Position OPEN
```

已成交部分不得丢失。

---

# 69. Multiple Entry Fills

聚合：

```text
acquiredQuantity
grossBuyQuoteAmount
grossTradedBuyBaseQuantity（独立精确可审计的 Portfolio-owned 累计量）
entryFeeQuoteValue
acquisitionCost
averageEntryPrice
```

前五个经济/数量累计量各自按权威 Fill/Fee 事实及已批准规则精确计算；其中 `acquiredQuantity` 可以因 BUY Base Asset Fee 小于 gross 成交数量。平均价只由 `grossBuyQuoteAmount / grossTradedBuyBaseQuantity` 派生，不得用已舍入平均价回推任一累计量。

---

# 70. Acquired vs Remaining

必须分开。

```text
remainingQuantity <= acquiredQuantity
```

---

# 71. OPEN

```text
remainingQuantity > 0
```

正常估值与退出。

---

# 72. DEEP_HOLD

仍：

```text
remainingQuantity > 0
in Portfolio
valued
exit-evaluated later
```

不代表error。

---

# 73. PENDING_EXIT

存在已接受exit flow。

防止并发创建多个冲突exit流程。

---

# 74. Partial Exit

Exit Fill：

```text
remainingQuantity -= soldQuantity
```

若仍：

```text
> 0
```

则不能 CLOSED。

---

# 75. Full Exit

只有：

```text
remainingQuantity == 0
```

且必要settlement完成：

```text
CLOSED
```

---

# 76. CANCELLED

仅适合：

```text
PENDING_ENTRY with no Fill
```

---

# 77. FAILED

仅适合：

```text
entry establishment irrecoverably failed
and no owned quantity exists
```

---

# 78. Order Failure With Partial Fill

如果已有Fill：

```text
Position stays OPEN
```

不能：

```text
FAILED
```

---

# 79. Dust

若：

```text
remainingQuantity > 0
but below executable threshold
```

Position仍：

```text
not CLOSED
```

M4不新增复杂DUST state。

Eligibility返回：

```text
INSUFFICIENT_ORDER_AMOUNT
```

或正式reason。

---

# 80. No Position Merge

```text
Position A
Position B
```

永不自动合并。

---

# 81. No Position Split

Partial Exit不创建新Position。

---

# 82. Peak Fields

```text
highestPrice
highestProfitRate
```

单调不下降。

---

# 83. Invalid Transitions

至少拒绝：

```text
CLOSED → OPEN
CANCELLED → OPEN
FAILED → OPEN
PENDING_ENTRY → PENDING_EXIT before valid entry quantity
```

---

# 84. No Public Setters

变化通过：

```text
applyEntryFill
markEntryCancelled
beginExit
applyExitFill
cancelExit
enterDeepHold
leaveDeepHold if policy permits
updatePeak
```

---

# 85. Position Persistence

table：

```text
position
```

若SQL保留字冲突，使用：

```text
portfolio_position
```

以05B正式DDL为准。

---

# 86. Position Query

公开：

```text
PositionView
PositionContext
```

不暴露aggregate本体。

---

# 87. M4-W03-B02 — Position Idempotency Hooks

Position本身需要记录应用过的：

```text
fill identity
```

但最终Fill唯一authority在 Trading。

可通过 settlement/applied link table：

```text
position_fill_application
```

或由统一Fill application transaction保证。

不得只靠：

```text
if currentQuantity looks same
```

猜重复。

---

# 88. Entry Intent Uniqueness

一个：

```text
entryTradingIntentId
```

最多一个Position。

DB unique。

---

# 89. Exit Single Flight

Position进入：

```text
PENDING_EXIT
```

后重复SELL Decision：

```text
reject as POSITION_ALREADY_EXITING
```

---

# 90. Position Tests

至少：

```text
pending entry
first fill
multi fill
partial entry cancelled
deep hold
begin exit
partial exit
cancel partial exit
full exit
dust
invalid transitions
origin version immutable
Champion change isolation
peak monotonic
duplicate fill
concurrent fill
```

---

# 91. M4-W04-B01 — TradingIntent

## Goal

把 StrategyDecision 规范化成 Trading 层动作。

---

# 92. TradingIntent Model

至少：

```text
tradingIntentId
strategyDecisionId
portfolioId
strategyVersionId
symbol
action
targetPositionId nullable
requestedQuoteAmount nullable
requestedQuantity nullable
executionMode
state
primaryReasonCode
reasonCodes
createdAt
updatedAt
revision
```

---

# 93. TradingAction

固定：

```text
OPEN_POSITION
CLOSE_POSITION
```

不要用：

```text
BUY
SELL
```

作为Intent action。

---

# 94. Mapping

```text
StrategyDecision.BUY
→ OPEN_POSITION

StrategyDecision.SELL
→ CLOSE_POSITION

HOLD / SKIP / NO_ACTION
→ no TradingIntent
```

---

# 95. Intent Logical Key

至少：

```text
strategyDecisionId
+ action
+ normalized targetPositionId
```

---

# 96. Duplicate Decision Event

同StrategyDecision重复：

```text
one TradingIntent
```

---

# 97. OPEN Intent

起初：

```text
targetPositionId absent
```

Admission后分配：

```text
positionId
```

---

# 98. CLOSE Intent

必须：

```text
targetPositionId present
```

且与StrategyDecision一致。

---

# 99. Intent State

至少：

```text
CREATED
ELIGIBLE
REJECTED
RESERVED
SUBMITTED
COMPLETED
CANCELLED
FAILED
```

如`CHECKING`无持久化价值可省略。

---

# 100. Intent ≠ Order State

`SUBMITTED`只表达orchestration进度。

不替代：

```text
OrderStatus
```

---

# 101. M4-W04-B02 — TradeEligibility

## Goal

建立执行前统一检查，不建立 giant risk module。

---

# 102. Service Placement

```text
trading.application.TradeEligibilityService
```

---

# 103. TradeEligibilityResult

至少：

```text
eligible
primaryReasonCode
reasonCodes
checkedAt
evidence
normalizedExecutionCandidate
```

---

# 104. Eligibility Inputs

```text
TradingIntent
Market readiness
Execution-mode capability
Portfolio snapshot
Position facts
Strategy execution status
Account/reconciliation capability snapshot
SymbolTradingRules
basic trading config
```

---

# 105. M4 Provider Boundary

真实：

```text
Account readiness
Exchange rules
Live switch
```

尚未完成时，以：

```text
typed provider contracts
```

接入。

Production默认必须：

```text
fail closed / NOT_READY
```

不能用：

```text
AlwaysReadyProvider
```

在 production。

Tests可使用 fake provider。

---

# 106. Eligibility Reason Codes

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

# 107. BUY Check Order

推荐：

```text
intent validity
execution mode / capability
strategy/symbol executable
Market readiness
account/reconciliation readiness
portfolio capital
position slots
exchange rule availability
normalized order feasibility
final admission
```

正确性不能依赖顺序。

---

# 108. Live BUY

必须：

```text
MarketReadiness = READY
```

未来还必须：

```text
AccountReadiness
RiskAdmission
Live control
```

M4先保留extension。

---

# 109. SELL Under Degradation

风险减少类 CLOSE：

可以在某些 degraded 条件下继续。

M4不做简单：

```text
Market not READY → block all SELL
```

必须通过：

```text
CloseEligibilityPolicy
```

或明确规则决定。

但无可信：

```text
position quantity / execution rules
```

时仍应拒绝。

---

# 110. Position Match

CLOSE必须校验：

```text
position exists
symbol matches
strategyVersion matches decision/origin policy
state sellable
not already exiting
remainingQuantity > 0
```

---

# 111. Current Champion Not Required For Old Position Exit

如果Position来自：

```text
retired V1
```

当前Champion V2：

仍可退出V1 Position。

不能因version不等currentChampion而阻止必要exit。

---

# 112. Entry Version

新OPEN只能使用：

```text
currently executable StrategyVersion
```

具体Live Champion authority后续Gate提供。

---

# 113. Exchange Rule Model

至少：

```text
minQuantity
maxQuantity
stepSize
minNotional
tickSize if price used
quantityPrecision semantics
pricePrecision semantics
asOf
source
```

---

# 114. No Hardcoded Precision

禁止：

```text
BTC 6 decimals
USDT 2 decimals
```

---

# 115. Normalization

```text
requested
→ normalized
→ validate
```

结果进入：

```text
NormalizedExecutionCandidate
```

---

# 116. Eligibility Is Snapshot

即使：

```text
eligible = true
```

仍必须最终Admission重检资本与slot。

---

# 117. M4-W04-B03 — Final Admission

OPEN：

```text
Eligibility result
→ short transaction
→ re-read authoritative Portfolio/Position slot
→ reserve
→ allocate Position
→ ExecutionRequest
```

CLOSE：

```text
Eligibility result
→ short transaction
→ re-read/lock target Position
→ mark PENDING_EXIT
→ ExecutionRequest
```

---

# 118. CLOSE No Capital Reservation

Exit不冻结新的entry资本。

---

# 119. Exit Quantity Reservation

Position进入PENDING_EXIT后，逻辑上保护：

```text
remainingQuantity
```

不让第二exit flow并发卖同一Position。

---

# 120. M4-W05-B01 — ExecutionRequest / ClientOrderId

## Goal

建立执行动作的稳定本地身份。

---

# 121. ExecutionRequest

至少：

```text
executionRequestId
tradingIntentId
portfolioId
positionId
symbol
side
orderType
requestedQuantity
requestedQuoteAmount
normalizedQuantity
normalizedPrice nullable
executionMode
state
createdAt
revision
```

---

# 122. Side

```text
OPEN_POSITION → BUY
CLOSE_POSITION → SELL
```

---

# 123. Order Type

至少：

```text
MARKET
LIMIT
```

V1可主要使用 MARKET。

---

# 124. Requested vs Normalized

必须分开。

---

# 125. ExecutionRequest Idempotency

一个：

```text
reserved/accepted TradingIntent
```

最多一个 active logical ExecutionRequest。

---

# 126. ClientOrderId

M4建立：

```text
stable logical clientOrderId contract
```

用于未来：

```text
Paper / Live / recovery
```

---

# 127. Stability

同一个 ExecutionRequest：

```text
same clientOrderId
```

任何transport retry不得变。

---

# 128. Format

M4只需：

```text
opaque
stable
ASCII-safe
bounded
derived from stable business identity
```

真实Binance长度/字符校验由 Live adapter。

---

# 129. No Timestamp-Only ID

---

# 130. No New ID On Timeout

永远：

```text
UNKNOWN recovery
→ same clientOrderId
```

---

# 131. M4-W05-B02 — Order Aggregate

## Goal

建立执行状态机器，即使M4还没有真实Gateway。

---

# 132. Order Model

至少：

```text
orderId
executionRequestId
tradingIntentId
positionId
portfolioId
symbol
side
orderType
clientOrderId
exchangeOrderId nullable

requestedQuantity
requestedQuoteAmount
normalizedQuantity
normalizedPrice nullable

status
reconciliationStatus

executedQuantity
cumulativeQuoteAmount

createdAt
submittingAt
submittedAt
completedAt
updatedAt
revision
```

---

# 133. One Order Per ExecutionRequest

DB unique：

```text
execution_request_id
```

---

# 134. ClientOrderId Unique

按 execution environment/provider scope合理唯一。

M4至少全局或portfolio级避免collision。

---

# 135. OrderStatus

正式：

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
FAILED
UNKNOWN
```

---

# 136. UNKNOWN

表示：

```text
external acceptance status cannot be determined
```

M4必须完整建模。

即使真正触发UNKNOWN的 Live网络场景在M11。

---

# 137. UNKNOWN Is Not Terminal Failure

```text
UNKNOWN
→ reconciliation required
```

---

# 138. No Blind Retry

核心不变量：

```text
UNKNOWN
→ same Order
→ same clientOrderId
→ reconcile
```

绝不：

```text
UNKNOWN
→ FAILED
→ new Order
→ new clientOrderId
```

---

# 139. REJECTED

明确外部执行方拒绝。

---

# 140. FAILED

只在确定：

```text
no potentially active external order
```

时使用。

---

# 141. Status Progression

```text
CREATED
→ SUBMITTING
→ SUBMITTED
→ PARTIALLY_FILLED
→ FILLED
```

取消：

```text
SUBMITTED/PARTIALLY_FILLED
→ CANCEL_PENDING
→ CANCELLED
```

未知：

```text
SUBMITTING
→ UNKNOWN
→ reconciled state
```

---

# 142. Terminal Monotonicity

例如：

```text
FILLED
```

不得被晚到：

```text
PARTIALLY_FILLED
```

回退。

---

# 143. ReconciliationStatus

独立：

```text
NOT_REQUIRED
PENDING
MATCHED
MISMATCH
```

或05D canonical。

---

# 144. FILLED + Reconciliation PENDING

是合法组合。

---

# 145. Order Does Not Create Quantity

收到：

```text
SUBMITTED
FILLED status
```

本身不直接更新Position quantity。

只有：

```text
accepted Fill facts
```

更新。

---

# 146. M4 Test Execution Outcome Applicator

M4可提供：

```text
internal/test-oriented ExecutionObservationApplicationService
```

接受规范化：

```text
OrderAcknowledged
OrderRejected
OrderUnknown
OrderStatusObserved
FillObserved
```

用于测试。

它不是Gateway。

---

# 147. No Production Network Adapter

---

# 148. M4-W06-B01 — Fill / Fee Model

## Goal

建立不可变execution facts。

---

# 149. Fill

至少：

```text
fillId
orderId
exchangeTradeId nullable
sourceTradeKey
symbol
side
quantity
price
quoteAmount
feeAmount
feeAsset
feeQuoteValue nullable
feeConversionStatus
feeConversionSource nullable
feeConversionTime nullable
executedAt
receivedAt
source
```

---

# 150. Fill Is Immutable

accepted后：

```text
quantity
price
feeAmount
feeAsset
executedAt
```

不得改写。

---

# 151. Fill Identity

Live未来优先：

```text
exchange + order + exchangeTradeId
```

Paper/Backtest：

```text
stable simulator fill key
```

M4 domain需要统一：

```text
FillIdentity
```

---

# 152. Fill Unique Constraint

数据库最终防线。

---

# 153. Duplicate Fill

必须：

```text
one persisted Fill
one Order aggregation
one Position mutation
one Portfolio mutation
one PnL settlement application
```

---

# 154. Quote Amount

```text
quantity × price
```

若execution source提供authoritative quote amount：

保存并校验。

---

# 155. Fee Model

必须保留：

```text
feeAmount
feeAsset
feeQuoteValue
```

---

# 156. Fee Asset

可能：

```text
quote asset
base asset
third asset
```

不能只存：

```text
fee=1.2
```

---

# 157. FeeQuoteValue

PnL统一accounting currency使用。

---

# 158. Fee Conversion Status

至少：

```text
DIRECT
CONVERTED
PENDING
UNAVAILABLE
```

或05D正式值。

---

# 159. Pending Fee

必要feeQuoteValue未完成时：

```text
final authoritative PnL != READY
```

---

# 160. Actual vs Config Fee

未来 Live：

```text
actual Fill fee authoritative
```

Paper/Backtest：

```text
configured fee model generates simulated Fill fee
```

不得用配置feeRate覆盖Live实际fee。

---

# 161. Base Asset Fee

必须区分：

```text
quantity effect
economic fee value
```

避免double count。

---

# 162. W06 Fee Tests

至少：

```text
quote fee
base fee
third-asset fee
direct quote value
converted quote value
pending fee
duplicate fill
BigDecimal precision
```

---

# 163. M4-W06-B02 — Idempotent Fill Application

## Goal

一个Fill同时推进：

```text
Order
Position
Portfolio
PnL
```

且只一次。

SPEC-M4-FIN-01 / Issue #36 已经 Human 验收，PR #37 人工合并至 main `258d876cf8f9a693e1d840c3ff4ef3a457841c04`，CI #141 双门 SUCCESS；其 G1–G3 继续生效。Issue #35 的金融应用因新发现的 Average Entry Price SPEC_GAP 仍为 `BLOCKED / SPEC_GAP`，须等待本 SPEC-M4-AVG-01 / Issue #38 的独立 Human Review、人工合并及新 main 双门 CI，再重新核对入口。本规格 PR 不实现业务代码、存储结构或 V016。

---

# 164. Fill Application Transaction

在同一 Modular Monolith数据库中，推荐：

```text
begin transaction
→ persist/claim Fill identity
→ update Order aggregate
→ call portfolio.api apply fill
→ update Position
→ update reservation/capital
→ settlement if exit
→ create events
→ commit
```

---

# 165. Cross-Module Rule

Trading只能调用：

```text
portfolio.api
```

不能直接拿PositionRepository。

W06-B02 的 gross BUY 累计量和平均价策略由 Portfolio 模块拥有。Trading 提交已持久化的规范 Fill 身份和原始价格、数量、报价事实，通过 `portfolio.api` 在同一短事务中完成一次受控应用；Trading 不访问 `portfolio.internal`，不计算或持久化另一个平均价权威。对外 Position 视图和上下文必须把 `averageEntryPrice` 标为派生价格投影，经济计算只使用独立的精确 Fill/成本/资本事实。

---

# 166. Fill Recorded First

可通过：

```text
unique Fill claim
```

确保duplicate第二次：

```text
no-op / existing result
```

---

# 167. Entry Fill Application

必须：

```text
update Order executed quantity
consume reservation
increase acquired/remaining quantity
increase acquisition cost / position capital
open Position on first Fill
```

BUY 手续费使用 QSP-05D v1.1 §34 / QSP-05F v1.1 §11：基础资产手续费可减少净获得数量，权威 `feeQuoteValue` 独立计入经济成本，不得重复扣费。`PENDING` / `UNAVAILABLE` 无权威证据时不得以零替代或提交金融应用。

同一原子 Fill 应用还须按 QSP-05B v1.1 §24 更新或可重建精确 `grossBuyQuoteAmount` 与 `grossTradedBuyBaseQuantity`，并从这两个精确累计量重新派生 `averageEntryPrice`。首笔有效 BUY Fill 后平均价须非空、正数；后续部分 Fill 及重启重试不得使用净获得数量或前次已舍入平均价。若任一累计/价格投影校验或持久化失败，Order 本地已应用累计、Position、Portfolio、Reservation、Fill APPLIED 和该投影一并回滚。

## 167.1 Average Entry Price Calculation Boundary

只有此派生价格除法：有限十进制商精确保留；无限商以 `MathContext(34, RoundingMode.HALF_EVEN)` 的最终结果为权威，即 34 **有效数字**。正商的精确十进制量级 `e=floor(log10(商))` 必须由精确比较确定，`33-e` 只是舍入前候选小数 scale，不得用浮点近似；舍入进位跨越十进制数量级时，最终 34 位有效数字表示的 scale 必须相应调整，不能无条件保留 `33-e`。QSP-05B v1.1 §24.2 的两笔 BUY Fill 进位向量须得到数值 `10`，内存 `BigDecimal.precision()=34`、`scale()=32`，而非候选 scale `33`。PostgreSQL `NUMERIC` 不得二次改变数值，但无需保留无经济意义的尾零文本形式；精确累计量须支持确定性重算。不得将 34 有效位用于 Fill 报价/数量、手续费、成本、资本或 PnL，也不得改写 QSP-05F v1.1 §16.1 独立的部分 SELL 成本 24 小数位政策。`averageEntryPrice` 仅供价格呈现/查询；`rounded average × quantity` 不能成为任何经济账本输入。

必须覆盖 QSP-05B v1.1 §24.2 的全部规范向量，包括 `5/3`、精确 `2/4`、高/低数量级、跨数量级进位两笔 BUY Fill 的数值/34 位有效数字/最终 scale、BUY Base Asset Fee gross 与 net 差异、第三笔后从精确累计重新计算及重复/重启幂等。不可识别的规范 Fill、非正输入或不一致累计均 fail closed，不允许一个已开仓 Position 拥有空值或非正的平均价。

---

# 168. Reservation Consumption

按：

```text
actual acquisition economic cost
```

消费。

如果 Fill cost最终超过reservation：

不得：

```text
available negative
```

应形成：

```text
financial inconsistency / overrun
```

Paper/Live正常normalization应避免，但必须防御。

---

# 169. Entry Partial + Cancel

之后：

```text
release unused reservation
Position remains OPEN
```

---

# 170. Entry Rejected No Fill

```text
release full reservation
PENDING_ENTRY → CANCELLED/FAILED according to reason
```

---

# 171. Exit Fill Application

必须：

```text
reduce remaining quantity
release proportional cost basis
compute net sell income
compute realized PnL when fee ready
credit available capital
reduce positionCapital
update Position realizedPnL
```

上述经济步骤只适用于执行事实、手续费估值和资产扣减语义均已获权威证明的 Fill。`Fill.quantity` 是实际交易的基础资产数量。手续费币种等于 SELL 交易基础资产时，原始 Fill 仍可持久化，但 W06-B02 必须返回 `FINANCIAL_APPLICATION_BLOCKED / PENDING_AUTHORITY`，不更新 Order 的**本地已应用累计量**、Position、Portfolio、Reservation、成本、PnL 或 APPLIED/READY；外部 Order 观察累计量仍保持其独立来源事实。不得把额外基础资产手续费当第二笔交易量，亦不得在未另行批准完整处置账务前凭 `feeQuoteValue` 放行。未来规则另行审查；不在 B02 或本规格 PR 发明。

若原始 Fill 的手续费 `PENDING` / `UNAVAILABLE`，需按 QSP-05D v1.1 §33.1 的只追加 `FeeValuationEvidence` 取得唯一可信有效估值；原始 Fill 不可修改。无证据时停留 `PENDING_FEE_VALUATION` / `UNAVAILABLE`，不提交金融应用、最终净 PnL 或 READY。证据重复幂等，矛盾/无权威证据阻断；应用标记绑定有效证据身份，已应用后不同估值不能静默覆盖。

---

# 172. Exit Partial + Cancel

```text
remainingQuantity > 0
→ Position not CLOSED
→ exit flow cancelled/released
→ Position returns OPEN/DEEP_HOLD according to previous lifecycle policy
```

必须保留原本DeepHold状态信息或明确恢复规则。

---

# 173. Exit Full

最终：

```text
remainingQuantity = 0
remainingCostBasis = 0
Position CLOSED
```

---

# 174. Fill Before Ack

必须支持：

```text
Fill arrives
→ Order exists by local identity/clientOrderId mapping
→ Fill applied
→ later Ack enriches exchangeOrderId
```

如果M4无external provider，用fixture模拟。

---

# 175. Order FILLED Missing Fill

如果order observation说：

```text
FILLED
```

但本地：

```text
sum fills < authoritative executed quantity
```

标记：

```text
reconciliation PENDING/MISMATCH
```

不得凭Order cumulative值直接伪造Position Fill。

---

# 176. M4-W07-B01 — PnL / Cost Basis

## Goal

建立全平台唯一金融计算语义。

---

# 177. PnL Ownership

纯计算建议：

```text
portfolio.domain
```

例如：

```text
PositionPnLCalculator
CostBasisAllocator
PositionValuationCalculator
PortfolioPnLAggregator
```

---

# 178. Entry Aggregation

```text
GrossBuyQuoteAmount
=
Σ entryFill.quoteAmount
```

```text
EntryFeeQuoteValue
=
Σ entryFill.feeQuoteValue
```

```text
AcquisitionCost
=
GrossBuyQuoteAmount + EntryFeeQuoteValue
```

---

# 179. PnL Status

至少：

```text
READY
PENDING_FEE_VALUATION
PENDING_MARKET_VALUATION
INCOMPLETE_EXECUTION_FACTS
```

不能用：

```text
0
```

表示“暂时算不了”。

---

# 180. Remaining Cost Basis

Partial Exit后必须持有/可确定性推导：

```text
remainingCostBasis
```

---

# 181. Partial Cost Release

正式：

```text
ReleasedCostBasis
=
CostBasisBeforeExit
×
SoldQuantity
/
RemainingQuantityBeforeExit
```

比例计算严格依 QSP-05F v1.1 §16.1 的 `portfolio.domain FinancialMathPolicy`：先精确乘；依 QSP-00 §12 确定性识别有限十进制商及其精确 scale，以不舍入除法保留精确结果，不对有限商强制 `setScale(24)`；仅无限小数商按 scale 24 / `HALF_EVEN` 除法。正成本严格部分退出的舍入结果必须满足 `0 < releasedCostBasis < remainingCostBasisBefore`、`remainingCostBasisAfter > 0`、`remainingQuantityAfter > 0`；舍入到零或全部成本均 `REJECT / FINANCIAL_APPLICATION_BLOCKED`，不得提交 Order、Position、Portfolio、资本结算、已实现 PnL 经济变更或 Fill `APPLIED`。每笔剩余成本精确相减；超卖、非正/不一致数据均 fail closed。该 scale 不传播至其他货币、数量、价格、手续费或收益率。

---

# 182. Final Close Residual

最后一笔：

```text
ReleasedCostBasis
=
all RemainingCostBasis
```

避免 rounding residual。仅真实交易数量等于退出前实际剩余数量时才直接全额释放实际剩余成本，不执行比例舍入。

---

# 183. Cost Conservation

永远：

```text
Σ ReleasedCostBasis
+
RemainingCostBasis
=
Original AcquisitionCost
```

部分比例除法的明确舍入残差保留在实际 `RemainingCostBasis`，通过每笔精确减法保证恒等式精确成立；真实全额退出直接释放全部剩余成本。对正成本严格部分退出，成本守恒**不足以**证明有效性：还必须满足 §181 的释放成本严格介于零和退出前成本之间、退出后成本与数量均为正。舍入使成本先于数量耗尽时整笔金融应用 fail closed。PostgreSQL `NUMERIC` 不作第二次隐式舍入，非零剩余资产/dust 不得强制关仓。

---

# 184. Exit Fill Economics

```text
GrossSellQuoteAmount
=
fill.quoteAmount
```

```text
ExitFeeQuoteValue
=
fill.feeQuoteValue
```

```text
NetSellIncome
=
GrossSellQuoteAmount - ExitFeeQuoteValue
```

```text
RealizedNetProfit
=
NetSellIncome - ReleasedCostBasis
```

---

# 185. Negative PnL

是正常业务事实。

不能：

```text
throw because profit < 0
```

---

# 186. Position Cumulative Realized

```text
Σ exit allocation realized PnL
```

---

# 187. Closed Position

最终：

```text
PositionRealizedPnL
=
Total Net Sell Income
-
Original AcquisitionCost
```

---

# 188. M4-W07-B02 — Valuation / Portfolio Aggregation

## Goal

建立未实现收益与Equity。

W07-B02 的新增约束与实施前置门槛见本候选 §431–434 及 QSP-05F v1.2 §149–152；Issue #44 Human Direction 已批准四项金融裁决，但正式规格仍须同一 PR 新 HEAD Re-Review、人工合并、准确 main CI，以及独立 B02 实施授权。在这些门禁前 B02 保持 `NOT_STARTED / PLANNED`；缺估费 issuer 按 §151 非 READY。§189–204 的原有公式与身份合同继续适用。

---

# 189. Valuation Price

V1正式策略估值：

```text
latest accepted CLOSED Kline close
```

来源：

```text
market.api
```

---

# 190. Valuation Price Facts

必须：

```text
price
source
asOf
```

---

# 191. Estimated Exit Fee

必须通过：

```text
ExitFeeEstimationPolicy
```

统一。

---

# 192. Estimated vs Actual

必须命名区分：

```text
estimatedUnrealizedPnL
actualRealizedPnL
```

---

# 193. Estimated Gross Sell Value

```text
sellableRemainingQuantity × valuationPrice
```

---

# 194. Estimated Net Exit Income

```text
EstimatedGrossSellValue
-
EstimatedExitFee
```

---

# 195. Unrealized PnL

```text
EstimatedNetExitIncome
-
RemainingCostBasis
```

---

# 196. Unrealized Profit Rate

```text
UnrealizedPnL / RemainingCostBasis
```

分母0时不除。

---

# 197. PositionValuation

至少：

```text
positionId
valuationPrice
valuationTime
remainingQuantity
remainingCostBasis
estimatedGrossSellValue
estimatedExitFee
estimatedNetExitIncome
unrealizedPnL
unrealizedProfitRate
realizedPnL
status
```

---

# 198. Portfolio Aggregation

```text
PortfolioRealizedPnL
=
Σ position realized
```

```text
PortfolioUnrealizedPnL
=
Σ open position unrealized
```

```text
TotalPnL
=
realized + unrealized
```

---

# 199. Equity

正式：

```text
CostBasisCapital + unrealizedPnL
```

---

# 200. Market Query Boundary

Portfolio valuation：

```text
portfolio application
→ market.api read
```

不得：

```text
portfolio → market.internal
```

---

# 201. TradeRecord

每个退出settlement allocation可产生：

```text
tradeId
positionId
entryCostBasis
sellQuantity
grossSellAmount
sellFeeQuoteValue
netSellIncome
releasedCostBasis
realizedPnL
realizedProfitRate
openedAt
exitExecutedAt
holdingDuration
```

---

# 202. TradeRecord Immutable

settled后不可改。

---

# 203. Fee Pending

fee quote value unresolved：

```text
do not create final TradeRecord
```

或：

```text
TradeRecord settlement PENDING
```

按05F canonical。

不得生成错误final PnL。

---

# 204. Trade Settlement Idempotency

同一 Exit Fill/settlement：

```text
one TradeRecord
one realizedPnL increment
one available credit
```

---

# 205. M4-W08-B01 — ExitPolicy SPI

## Goal

把 Signal 与 Profit 条件只在 ExitPolicy层组合。

---

# 206. PnL Calculator Must Not Know Signal

---

# 207. Signal Engine Must Not Know PnL

---

# 208. ExitPolicy Contract

概念：

```java
public interface ExitPolicy {
    ExitPolicyType type();

    ExitEvaluation evaluate(
        PositionContext position,
        PositionValuation valuation,
        SignalSnapshot signal,
        ExitDefinition definition,
        TimeContext timeContext
    );
}
```

必须：

```text
pure
deterministic
I/O-free
```

---

# 209. ExitPolicyType

正式：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

---

# 210. ExitEvaluation

至少：

```text
action
primaryReasonCode
reasonCodes
evidence
stateUpdate
```

Action：

```text
SELL
HOLD
DEEP_HOLD
```

---

# 211. FIXED_PROFIT

```text
currentNetProfitRate >= minProfitRate
→ SELL
else HOLD
```

不要求Signal。

---

# 212. SIGNAL_AND_PROFIT

```text
SignalEdge = SELL_CANDIDATE
AND
currentNetProfitRate >= minProfitRate
→ SELL
else HOLD
```

---

# 213. No Persistent RED Retrigger

必须用：

```text
SELL_CANDIDATE
```

不是：

```text
SignalState == RED
```

---

# 214. Mode B Example

```text
SELL edge + 2% vs 1% threshold
→ SELL
```

```text
SELL edge + 0.4%
→ HOLD PROFIT_NOT_ELIGIBLE
```

```text
no SELL edge + 3%
→ HOLD NO_SIGNAL_EDGE
```

---

# 215. Independent Positions

同一edge：

```text
A +2% → SELL
B +0.3% → HOLD
C -1% → HOLD/DEEP_HOLD
```

不得Sell All。

---

# 216. 1% Is Configuration

不得：

```java
new BigDecimal("0.01")
```

写死。

---

# 217. M4-W08-B02 — Trailing / Peak / DeepHold

## Goal

实现可重放 trailing semantics。

---

# 218. Trailing Definition

至少：

```text
activationProfitRate
trailingDrawdownRate
minimumExitProfitRate
requireSellSignal
```

---

# 219. Activation

```text
currentProfitRate >= activationProfitRate
```

进入 trailing active。

---

# 220. Peak

维护：

```text
highestProfitRate
highestProfitRateAt
```

必须单调。

---

# 221. Drawdown

```text
drawdownFromPeak
=
highestProfitRate - currentProfitRate
```

---

# 222. Trailing Trigger

至少：

```text
active
AND drawdown >= trailingDrawdownRate
AND currentProfitRate >= minimumExitProfitRate
AND optional signal requirement satisfied
→ SELL
```

---

# 223. Same-Bar New Peak

如果current创造新peak：

```text
drawdown = 0
```

不能先用旧peak触发sell再更新peak。

---

# 224. Peak Persistence

Position需要保存，以便restart。

---

# 225. DEEP_HOLD

表示：

```text
lifecycle/exit-policy state
```

不改变：

```text
quantity
cost basis
realized PnL
```

---

# 226. No Forced Stop Loss

V1默认：

```text
loss
≠ forced sell
```

可以进入/保持：

```text
HOLD / DEEP_HOLD
```

---

# 227. Deep Hold Re-evaluation

后续每个eligible evaluation仍参与退出判断。

---

# 228. ExitPolicy Result → Strategy/Trading Boundary

M3 Strategy Runtime已可产生Position-specific Decision。

M4必须将权威PositionValuation输入Strategy Context/Exit Policy。

不得由Trading在收到SELL后重新发明另一套profit rule。

---

# 229. Strategy Runtime Integration

`portfolio.api` 提供：

```text
PositionContext
PositionValuation
PortfolioContext
```

供 Strategy Context Builder。

---

# 230. Current Champion Isolation

旧Position的ExitDefinition从原version解析。

---

# 231. M4-W09-B01 — StrategyDecision → TradingIntent

## Goal

接上M3 transactionally/idempotently。

---

# 232. Decision Event Consumer

`trading.application` 消费：

```text
StrategyDecisionCreatedEvent
```

---

# 233. BUY

创建：

```text
OPEN_POSITION TradingIntent
```

---

# 234. SELL

创建：

```text
CLOSE_POSITION TradingIntent
```

---

# 235. HOLD/SKIP/NO_ACTION

不创建Intent。

---

# 236. At-Least-Once

Decision event可能重复。

因此：

```text
stable logical Intent unique constraint
```

是最终防线。

---

# 237. Original Decision Immutable

Eligibility reject：

```text
BUY StrategyDecision remains BUY
```

---

# 238. M4-W09-B02 — Intent → Admission → ExecutionRequest Skeleton

流程：

```text
Intent CREATED
→ Eligibility
→ if reject: REJECTED
→ if eligible: final admission
→ reservation/position lock
→ ExecutionRequest
→ local Order CREATED
```

是否在M4就创建Order：

建议是，便于证明identity/lifecycle。

但：

```text
Order stays CREATED
```

直到M5 ExecutionGateway处理。

---

# 239. No Fake Submission

M4 production流程不得自动：

```text
CREATED → SUBMITTED
```

因为没有ExecutionGateway。

---

# 240. Test Fixture

tests可调用：

```text
applyOrderAcknowledged
applyFill
applyOrderCancelled
applyOrderRejected
applyOrderUnknown
```

证明domain/application semantics。

---

# 241. OPEN Chain

```text
BUY Decision
→ OPEN Intent
→ Eligibility
→ Reservation
→ PENDING_ENTRY
→ ExecutionRequest
→ Order CREATED
```

到此是 M4 production boundary。

---

# 242. CLOSE Chain

```text
SELL Decision
→ CLOSE Intent
→ Eligibility
→ Position PENDING_EXIT
→ ExecutionRequest
→ Order CREATED
```

---

# 243. M5 Will Continue

```text
Order CREATED
→ PaperExecutionGateway
→ simulated Fill
→ M4 Fill Application
```

---

# 244. M11 Will Continue

```text
Order CREATED
→ BinanceLiveExecutionGateway
→ external side effect
→ recovery/reconciliation
```

---

# 245. Public API / Query Boundary

至少提供只读：

```text
PortfolioView
PositionView
TradingIntentView
ExecutionRequestView
OrderView
FillView
TradeRecordView
PositionValuationView
```

---

# 246. Suggested HTTP Read APIs

如果当前12I/14D无冲突：

```http
GET /api/v1/portfolio
GET /api/v1/portfolio/positions
GET /api/v1/portfolio/positions/{positionId}
GET /api/v1/trading/intents
GET /api/v1/trading/intents/{intentId}
GET /api/v1/trading/execution-requests
GET /api/v1/trading/orders
GET /api/v1/trading/orders/{orderId}
GET /api/v1/trading/fills
GET /api/v1/portfolio/trades
```

如正式API已有其他路径，服从12I/14D。

---

# 247. GET Side Effects

不得：

```text
create Intent
reserve capital
create Position
submit Order
apply Fill
reconcile Exchange
```

---

# 248. No Manual Buy/Sell API

M4不提供：

```http
POST /buy
POST /sell
```

---

# 249. Typed Commands Only

如果为test/admin内部暴露：

必须test profile。

Production mutation由：

```text
StrategyDecision event
Paper/Live execution adapter
governed operations
```

驱动。

---

# 250. M4-W10-B01 — Financial Invariant Harness

## Goal

把金融守恒变成自动验收。

---

# 251. Invariant A — Capital Buckets

```text
available >= 0
frozen >= 0
positionCapital >= 0
```

---

# 252. Invariant B — CostBasisCapital

无外部flow：

```text
available + frozen + positionCapital
=
initialCapital + realizedPnL
```

---

# 253. Invariant C — Equity

```text
equity
=
costBasisCapital + unrealizedPnL
```

---

# 254. Invariant D — Reservation

```text
original reserved
=
consumed + released + remaining reserved
```

---

# 255. Invariant E — Position Quantity

```text
0 <= remainingQuantity <= acquiredQuantity
```

---

# 256. Invariant F — Closed

```text
CLOSED
→ remainingQuantity = 0
→ remainingCostBasis = 0
```

---

# 257. Invariant G — Cost Release

```text
sum(releasedCostBasis)
+ remainingCostBasis
=
originalAcquisitionCost
```

---

# 258. Invariant H — Fill Once

同Fill identity：

```text
economic effect exactly once
```

---

# 259. Invariant I — Trade Settlement Once

同settlement：

```text
available credit once
realized PnL once
trade record once
```

---

# 260. Invariant J — Position Slot

```text
activePositionCount <= configured maximum
```

在M4 basic policy下。

---

# 261. Invariant K — One Position Per Entry Intent

---

# 262. Invariant L — One Order Per ExecutionRequest

---

# 263. Invariant M — UNKNOWN Reservation

Entry Order UNKNOWN时：

```text
reservation preserved
Position PENDING_ENTRY/OPEN if partial fill
```

不能为了“清理”而释放所有资金。

---

# 264. Invariant N — Current Champion

改变current Champion：

```text
does not mutate old Position strategyVersionId
```

---

# 265. Property/Sequence Tests

可生成：

```text
reserve
partial fill
more fill
cancel
partial exit
more exit
close
```

随机合法序列。

每步检查 invariants。

---

# 266. M4-W10-B02 — Concurrency / Partial / Restart

至少覆盖：

```text
concurrent BUY reservation
concurrent position slot
duplicate Decision event
duplicate Intent admission
duplicate Fill
concurrent same Fill
partial BUY then cancel
partial SELL then cancel
fill before ack
out-of-order Order status
UNKNOWN state
PostgreSQL restart
fee pending then resolved fixture
multiple independent Positions
```

---

# 267. UNKNOWN M4 Test

M4虽然无真实网络，也必须通过 fixture证明：

```text
Order SUBMITTING
→ UNKNOWN
→ reservation remains
→ no second Order
→ same clientOrderId
```

真正query recovery在M11。

---

# 268. Reconciliation Contract Placeholder

M4 Order提供：

```text
reconciliationStatus
reconciliationRequired reason
```

但不实现 Exchange query。

---

# 269. Missing Fill

test可模拟：

```text
order observation executed=2
local fills=1
```

必须：

```text
MISMATCH/PENDING
```

不能修改Position成2。

---

# 270. Extra Fill

test fixture声明external authoritative不存在本地fill时：

```text
data inconsistency
```

不能自动delete。

---

# 271. Order/Fill Persistence

tables至少：

```text
trading_intent
execution_request
order_record
fill_record
```

---

# 272. Portfolio Persistence

tables至少：

```text
portfolio
capital_reservation
portfolio_position
trade_record
```

如果正式05A/05B命名不同，服从正式spec。

---

# 273. Applied Fill Link

如需要：

```text
fill_application
```

或：

```text
trade_settlement unique fill
```

用于幂等。

---

# 274. PostgreSQL Types

所有金融：

```text
NUMERIC
```

所有time：

```text
TIMESTAMPTZ
```

IDs：

```text
UUID
```

---

# 275. Decimal JSON

所有financial decimal API：

```text
string
```

---

# 276. No Double

全M4禁：

```text
double / float
```

作为financial authority。

---

# 277. MathContext

统一明确。

不要各Calculator随意。

QSP-05F v1.1 §16.1 仅对无限小数的部分 SELL 成本比例除法规定 scale 24 / `RoundingMode.HALF_EVEN`；有限商精确保留。其他金融除法不得套用该 24 位设置。

---

# 278. Rounding

必须明确：

```text
quantity normalization
price normalization
cost allocation
fee conversion
profit rate
```

不同语义可不同policy。

---

# 279. Final Cost Residual

最后关闭强制：

```text
remainingCostBasis = 0
```

而非继续舍入。

---

# 280. Currency Consistency

Portfolio中所有capital/PnL：

```text
accounting currency
```

---

# 281. Multi-Currency

V1不实现完整FX账本。

Fee third-asset通过：

```text
feeQuoteValue
```

进入经济计算。

---

# 282. Fee Conversion Provenance

至少：

```text
source
asOf
rate if stored
status
```

---

# 283. Fee Conversion Update

原始Fill不可变。

如果feeQuoteValue后补：

通过：

```text
FeeValuation/Enrichment
```

显式模型。

模型为 QSP-05D v1.1 §33.1 定义的独立只追加 `FeeValuationEvidence`，绑定规范 `fillId`、原始手续费/币种、唯一证据身份、签发 authority、汇率/quote 值、来源和时间。只有经受控权限验证且完整一致的首个有效证据可供尚未应用的 Fill 使用；相同投递幂等，矛盾/无权威投递阻断。应用后修正须另行批准调整账务，不得静默改写。

不得修改：

```text
feeAmount
feeAsset
executedAt
```

---

# 284. PnL Finality

只有执行facts完整且fee valuation完成：

```text
PnLStatus = READY
```

Order `FILLED`、本地 Fill 存在或执行事实 `MATCHED` 均不自动证明 fee valuation、资产扣减和金融应用完整。SELL 基础资产手续费的金融应用阻断或 PENDING/UNAVAILABLE 无可信估值时，PnL 不得 READY。

---

# 285. Unrealized Is Estimate

UI/API必须标：

```text
estimated
```

---

# 286. Actual Is Settlement

realized：

```text
actual Fill facts
```

---

# 287. Market Valuation Failure

没有可信latest CLOSED：

```text
PENDING_MARKET_VALUATION
```

不是：

```text
PnL=0
```

---

# 288. Strategy Context Provider

Portfolio对M3提供：

```text
PortfolioContext
PositionContexts
PositionValuations
```

---

# 289. Exit Evaluation Timing

每个fresh Strategy evaluation：

可以对每个Position使用同一：

```text
valuation asOf Kline
```

---

# 290. No Look-Ahead

Backtest未来复用。

M4 valuation contract必须支持：

```text
explicit asOf
```

---

# 291. No Realtime Display Price As Strategy Authority

未来UI realtime price：

不自动替代 formal valuation。

---

# 292. Position Capital

建议始终对应：

```text
remaining cost basis across active positions
```

加上适用entry成本。

---

# 293. Position Capital Update — Entry

Fill settled：

```text
positionCapital += acquisition cost consumed
```

---

# 294. Position Capital Update — Exit

```text
positionCapital -= releasedCostBasis
```

---

# 295. Available Update — Exit

```text
availableCapital += netSellIncome
```

---

# 296. Realized Update

```text
realizedPnL += netSellIncome - releasedCostBasis
```

因此：

```text
new CostBasisCapital
=
old CostBasisCapital + realizedPnL change
```

---

# 297. Example Full Trade

```text
initial = 20000
reserve = 2000

available = 18000
frozen = 2000
position = 0
```

Buy execution:

```text
gross buy = 1998
fee = 2
cost = 2000
```

then:

```text
available = 18000
frozen = 0
position = 2000
```

Sell:

```text
gross sell = 2040
fee = 2
net income = 2038
released cost = 2000
realized = +38
```

then:

```text
available = 20038
frozen = 0
position = 0
realizedPnL = 38
CostBasisCapital = 20038
```

---

# 298. Example Partial Entry

Reserve:

```text
2000
```

Fill cost:

```text
1200
```

cancel rest:

```text
available += 800
positionCapital += 1200
frozen = 0
```

---

# 299. Example Partial Exit

Before:

```text
quantity = 2
remainingCostBasis = 2000
```

sell:

```text
0.5
```

released:

```text
500
```

remaining:

```text
1.5
1500 cost basis
```

---

# 300. Full Exit Final Allocation

最后一笔永远释放：

```text
all remaining cost basis
```

---

# 301. Trade Eligibility vs Risk

M4不要创建：

```text
RiskService
```

巨型模块。

后续10E将把Live财务风险能力加入：

```text
portfolio + trading
```

并通过active RiskPolicy。

---

# 302. M4 Basic Position Limit

配置可存在于：

```text
portfolio/trading test/dev/basic policy
```

但未来Live authority由：

```text
Active LiveRiskPolicyVersion
```

替代。

---

# 303. No Duplicate Live Config

M4不要把：

```text
maxActivePositions=10
```

写成无法覆盖的永久配置source。

---

# 304. Extension Points

Eligibility应能后续加入：

```text
RiskAdmissionResult
OperationalRestriction
LiveTradingControl
AccountReadiness
ExchangeRuleReadiness
```

不用改Strategy Runtime。

---

# 305. No Risk DSL

---

# 306. No Generic Rule Engine

---

# 307. Events

至少可定义：

```text
TradingIntentCreatedEvent
TradingIntentRejectedEvent
CapitalReservedEvent
CapitalReleasedEvent
PositionCreatedEvent
PositionOpenedEvent
PositionClosedEvent
OrderCreatedEvent
OrderStatusChangedEvent
FillRecordedEvent
TradeSettledEvent
PortfolioChangedEvent
```

payload保持小。

---

# 308. Transactional Event Rule

```text
durable fact
→ commit
→ event deliverable
```

---

# 309. FillRecordedEvent

只能：

```text
Fill durable
```

后发布。

---

# 310. TradeSettledEvent

最小：

```text
tradeId
positionId
portfolioId
realizedPnL
exitExecutedAt
correlationId
```

---

# 311. Events At-Least-Once

consumer必须幂等。

---

# 312. No Event As Authority

PostgreSQL facts是authority。

---

# 313. Redis

M4不需要Redis authority。

---

# 314. Redis Loss

如果未来cache：

```text
rebuildable
```

---

# 315. Query Pagination

Position/Order/Fill/Trade列表：

```text
cursor bounded
```

---

# 316. Ordering

Operational lists：

```text
createdAt/updatedAt + ID tie breaker
```

Trade history：

```text
exitExecutedAt + tradeId
```

---

# 317. No Unbounded List

---

# 318. Observability

至少metrics：

```text
portfolio_capital_reservation_total
portfolio_capital_reservation_rejected_total
portfolio_active_position_count
portfolio_capital_utilization
portfolio_realized_pnl
portfolio_unrealized_pnl

trading_intent_total
trading_eligibility_total
trading_order_status_total
trading_order_unknown_total
trading_fill_recorded_total
trading_fill_duplicate_total
trading_reconciliation_mismatch_total

position_state_total
trade_settlement_total
pnl_pending_fee_total
```

---

# 319. Metric Safety

金融金额是否作为metric：

需考虑泄漏/高基数。

可以：

```text
aggregate gauge
```

但不要：

```text
positionId
orderId
fillId
clientOrderId
```

作为label。

---

# 320. Structured Logs

关键：

```text
portfolioId
positionId
strategyDecisionId
tradingIntentId
executionRequestId
orderId
clientOrderId
fillId
state
reasonCode
correlationId
```

---

# 321. No Secret

无任何Exchange credential。

---

# 322. No Full Fee Sensitive Dump

Fee本身不是secret，但仍保持structured bounded。

---

# 323. Audit Chain

最终：

```text
StrategyDecision
→ TradingIntent
→ Eligibility
→ Reservation
→ Position
→ ExecutionRequest
→ Order
→ Fill
→ TradeRecord
→ Portfolio/PnL
```

必须可查询。

---

# 324. Decision Link

Intent必须保存：

```text
strategyDecisionId
```

---

# 325. Strategy Version Link

Position/Intent保留：

```text
strategyVersionId
```

---

# 326. Order Link

Order保留：

```text
executionRequestId
tradingIntentId
positionId
```

---

# 327. Fill Link

Fill保留：

```text
orderId
```

---

# 328. Trade Link

TradeRecord保留：

```text
positionId
source exit Fill/settlement refs
```

---

# 329. No Orphan Fill

Fill必须能关联Order。

特殊future reconciliation orphan暂不支持。

---

# 330. Fill Before Ack Still Has Local Order

因为Order在external side effect前持久化。

---

# 331. Durable Identity Before Side Effect

M5/M11必须遵循：

```text
ExecutionRequest durable
→ Order durable
→ clientOrderId durable
→ external side effect
```

M4先建立此结构。

---

# 332. No Network In Transaction

继续硬性。

---

# 333. M5 Paper Will Use Same Core

Paper生成模拟：

```text
Order observations
Fill facts
fees
```

进入M4同一application。

---

# 334. Live Will Use Same Core

Live实际Fill也进入：

```text
same Fill application
same Position
same Portfolio
same PnL
```

---

# 335. Backtest Will Use Same Core Semantics

Backtest simulator产生execution facts。

经济计算复用。

---

# 336. Shadow Will Use Same Core Semantics

---

# 337. Financial Parity Goal

```text
same Fill/Fee facts
→ same Position/PnL result
```

无论：

```text
Paper
Backtest
Shadow
Live
```

---

# 338. Architecture Tests

必须保证：

```text
trading → portfolio.api only
trading not → portfolio.internal
portfolio not → trading.internal
portfolio.domain not → market.internal
trading.domain not → Binance DTO
```

---

# 339. No Exchange DTO

M4 domain/application：

不得有：

```text
BinanceOrderResponse
BinanceTradeDto
```

---

# 340. No Account Balance Model Pollution

Portfolio字段不要命名：

```text
binanceFreeUsdt
```

---

# 341. No BTC-Specific Position

---

# 342. No Fixed Quantity Scale

---

# 343. No Fixed Fee Asset

---

# 344. No Auto Sell Loss

---

# 345. No Stop Loss Unless Future Version Adds

---

# 346. No Force Close On No Capital

---

# 347. No Sell All

---

# 348. No Merge

---

# 349. No Fake Close For Dust

---

# 350. No Order Status From Position

各自状态独立。

---

# 351. No Position State From Intent Only

Intent SUBMITTED不等于Position OPEN。

只有Fill。

---

# 352. No Order FILLED Without Fill Application

Order可观察FILLED，但financial completion仍依赖Fill completeness。

---

# 353. Reconciliation Required

若：

```text
Order says FILLED
Fill details incomplete
```

Portfolio不能伪造settlement。

---

# 354. Error/Reason Codes

至少分类：

```text
PORTFOLIO_*
CAPITAL_*
POSITION_*
INTENT_*
ELIGIBILITY_*
EXECUTION_REQUEST_*
ORDER_*
FILL_*
FEE_*
PNL_*
SETTLEMENT_*
```

---

# 355. No Giant Global Enum

各domain namespace清晰。

---

# 356. Normal Rejection vs Exception

例如：

```text
NO_AVAILABLE_CAPITAL
```

是业务结果。

```text
DB unavailable
```

是system failure。

---

# 357. UNKNOWN Is Business/Operational State

不是exception吞掉。

---

# 358. Invalid Financial Invariant

属于：

```text
critical consistency failure
```

不能自动修正。

---

# 359. M4 Tests — Portfolio

至少：

```text
initial state
reserve
release
consume
partial consume
realized loss
capital utilization
cost basis identity
equity
no double count
```

---

# 360. M4 Tests — Reservation

```text
duplicate reserve
concurrent reserve
slot concurrency
release exact
consume exact
reservation conservation
```

---

# 361. M4 Tests — Position

```text
lifecycle
partial entry
multiple entry fills
partial exit
full exit
cancel partial
deep hold
dust
origin version
peak
```

---

# 362. M4 Tests — Intent

```text
BUY map
SELL map
HOLD no intent
duplicate event
close requires target
```

---

# 363. M4 Tests — Eligibility

```text
market not ready BUY
account not ready
live disabled provider
no capital
position limit
position missing
already exiting
symbol mismatch
strategy version mismatch
exchange rules unavailable
min notional
valid close under allowed degraded condition
```

---

# 364. M4 Tests — Order

```text
CREATED
SUBMITTING
SUBMITTED
PARTIAL
FILLED
CANCEL_PENDING
CANCELLED
REJECTED
EXPIRED
UNKNOWN
terminal monotonicity
same execution request
stable clientOrderId
```

---

# 365. M4 Tests — Fill

```text
one fill
multiple fills
duplicate
concurrent duplicate
fill before ack
out-of-order
quote/base/third fee
```

---

# 366. M4 Tests — PnL

```text
full profit
full loss
partial exits
cost conservation
pending fee
unrealized valuation
equity identity
no double count
```

---

# 367. Full Trade Numeric Fixture

至少使用：

```text
BuyQuote = 2000
BuyFee = 2
AcquisitionCost = 2002

SellQuote = 2040
SellFee = 2.04
NetSellIncome = 2037.96

NetProfit = 35.96
NetProfitRate = 35.96 / 2002
```

BigDecimal exact assertion。

---

# 368. Exit Policy Tests

至少：

```text
Fixed below/at/above threshold
SignalAndProfit all truth combinations
independent positions
Trailing activation
Trailing drawdown
minimum exit profit
optional sell signal
peak monotonic
same-bar peak
DeepHold re-evaluation
```

---

# 369. Restart Tests

PostgreSQL restart后：

```text
Portfolio balances
reservations
Position state
Order state
Fill facts
TradeRecords
```

恢复一致。

---

# 370. No JVM-Memory Financial Authority

---

# 371. Concurrency Tests Require PostgreSQL

不能Mock证明：

```text
no overspend
```

---

# 372. Transaction Rollback Tests

至少：

```text
reservation + Position creation rollback
Fill persistence + Portfolio mutation rollback
Settlement rollback
```

---

# 373. Partial Transaction Failure

不能出现：

```text
Fill persisted
but Position/Portfolio not applied
```

除非有明确 recovery marker。

首选同transaction。

---

# 374. Event Rollback

未commit：

```text
no economic event deliverable
```

---

# 375. Test Clock

所有processing time：

```text
QspClock
```

---

# 376. Fill executedAt

来自execution fact。

---

# 377. openedAt

首entry Fill：

```text
executedAt
```

---

# 378. closedAt

final exit Fill：

```text
executedAt
```

---

# 379. Holding Duration

基于：

```text
openedAt → exitExecutedAt
```

不是processing received time。

---

# 380. Documentation

M4完成至少：

```text
docs/backend/PORTFOLIO-ACCOUNTING.md
docs/backend/CAPITAL-RESERVATION.md
docs/backend/POSITION-LIFECYCLE.md
docs/backend/TRADING-INTENT-ELIGIBILITY.md
docs/backend/ORDER-FILL-MODEL.md
docs/backend/PNL-SETTLEMENT.md
docs/backend/PROFIT-EXIT.md
```

已有同义则更新。

---

# 381. PORTFOLIO-ACCOUNTING.md

包含正式三条：

```text
CostBasisCapital
Equity
CapitalUtilization
```

---

# 382. POSITION-LIFECYCLE.md

包含：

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

# 383. ORDER-FILL-MODEL.md

必须突出：

```text
UNKNOWN != FAILED
Order != Fill
```

---

# 384. PNL-SETTLEMENT.md

包含：

```text
actual Fill/Fee
partial cost release
fee readiness
settlement idempotency
```

---

# 385. PROFIT-EXIT.md

包含三种Policy。

---

# 386. AGENTS Update

至少：

```text
Exchange balance is not QSP Portfolio.
Never mutate Portfolio capital outside typed domain/application operations.
Capital reservation must be atomic with final admission.
Do not use current Champion to manage an existing Position.
Do not close a Position on partial exit.
Do not use Order ACK/Order FILLED alone as Position quantity authority.
Fill facts are immutable and idempotent.
Actual Fill fees are authoritative for realized PnL.
UNKNOWN must never be converted to FAILED just to enable retry.
Do not retry UNKNOWN with a new clientOrderId.
Do not calculate financial values with double/float.
Frontend/Trading must not implement another PnL formula.
```

---

# 387. PROJECT_STATUS

```text
Current Milestone: M4
```

---

# 388. WORK-QUEUE

登记M4 W01-W10与Exit。

---

# 389. Risk Register

至少：

```text
capital reservation race
position slot race
duplicate fill
partial fill accounting
base-asset fee double count
pending fee finality
cost release rounding
UNKNOWN reservation release
position version drift
equity double count
```

---

# 390. QSP-15G Requirements

至少登记：

```text
QSP-15G-REQ-001 QSP Portfolio must remain a platform capital model and must not be treated as a direct copy of exchange account balances

QSP-15G-REQ-002 Portfolio capital must distinguish availableCapital, frozenCapital and positionCapital with all financial authority represented by BigDecimal/NUMERIC

QSP-15G-REQ-003 CostBasisCapital must equal availableCapital + frozenCapital + positionCapital and, without external cash flow, must reconcile to initialCapital + realizedPnL

QSP-15G-REQ-004 Equity must equal CostBasisCapital + unrealizedPnL without double-counting realized PnL already represented in available capital

QSP-15G-REQ-005 capitalUtilization must use the formal cost-based denominator and must not be calculated using changing market equity

QSP-15G-REQ-006 a BUY final admission must reserve capital atomically and must never permit availableCapital to become negative

QSP-15G-REQ-007 active Position slot admission must be concurrency-safe and must count PENDING_ENTRY, OPEN, DEEP_HOLD and PENDING_EXIT states

QSP-15G-REQ-008 duplicate processing of one OPEN_POSITION TradingIntent must not create multiple capital reservations or multiple Position identities

QSP-15G-REQ-009 every Position must be an independent QSP identity and must remain permanently bound to the originating StrategyVersion

QSP-15G-REQ-010 changing the current Champion must not mutate the StrategyVersion ownership or ExitDefinition semantics of existing Positions

QSP-15G-REQ-011 Position lifecycle must use PENDING_ENTRY, OPEN, DEEP_HOLD, PENDING_EXIT, CLOSED, CANCELLED and FAILED without copying Order partial-fill statuses into Position states

QSP-15G-REQ-012 a first valid Entry Fill must open a Position and partial Entry Fill must be preserved even when the remaining Order is cancelled

QSP-15G-REQ-013 a Position must not become CLOSED until remainingQuantity is zero and remaining cost basis has been fully released

QSP-15G-REQ-014 non-zero residual or dust quantity must remain visible and must never be converted to a fake CLOSED Position

QSP-15G-REQ-015 StrategyDecision, TradingIntent, TradeEligibility, ExecutionRequest, Order and Fill must remain distinct facts and lifecycle stages

QSP-15G-REQ-016 BUY StrategyDecision must map idempotently to OPEN_POSITION Intent, SELL StrategyDecision to CLOSE_POSITION Intent, while HOLD/SKIP/NO_ACTION must not create TradingIntent

QSP-15G-REQ-017 TradeEligibility rejection must not rewrite or mutate the originating StrategyDecision

QSP-15G-REQ-018 final OPEN admission must re-check authoritative capital and Position slot facts inside the same short transaction that creates reservation/Position/ExecutionRequest state

QSP-15G-REQ-019 CLOSE_POSITION admission must target one exact Position and must prevent multiple concurrent conflicting exit flows

QSP-15G-REQ-020 M4 production defaults must fail closed when Live account/readiness/exchange-rule capabilities are unavailable rather than supplying permissive fake readiness

QSP-15G-REQ-021 every ExecutionRequest must have stable business identity and one ExecutionRequest must create at most one logical Order

QSP-15G-REQ-022 clientOrderId must remain stable for one ExecutionRequest and an UNKNOWN outcome must never be retried under a newly generated clientOrderId

QSP-15G-REQ-023 Order UNKNOWN must remain distinct from FAILED and must preserve reconciliation-required semantics and associated reservation/Position state

QSP-15G-REQ-024 Order status and reconciliation status must remain distinct and Order FILLED must not by itself prove that local Fill facts are complete

QSP-15G-REQ-025 Position quantity and Portfolio economics must be driven by accepted Fill facts rather than Order acknowledgement or requested Order values

QSP-15G-REQ-026 every Fill must be immutable after acceptance and must have a stable unique identity preventing duplicate economic application

QSP-15G-REQ-027 duplicate/concurrent delivery of one Fill must produce one persisted Fill, one Position effect, one Portfolio effect and one settlement effect

QSP-15G-REQ-028 Fee facts must preserve feeAmount, feeAsset and feeQuoteValue and must distinguish quantity effect from economic fee valuation

QSP-15G-REQ-029 actual execution Fill fee facts must be authoritative for realized PnL and must not be replaced by configured simulation fee rates

QSP-15G-REQ-030 authoritative realized PnL must not be marked READY while required feeQuoteValue or execution Fill facts remain unresolved

QSP-15G-REQ-031 AcquisitionCost must equal BuyQuoteAmount + BuyFeeQuoteValue

QSP-15G-REQ-032 NetSellIncome must equal SellQuoteAmount - SellFeeQuoteValue

QSP-15G-REQ-033 RealizedNetProfit must equal NetSellIncome - ReleasedCostBasis and must permit negative values as normal economic results

QSP-15G-REQ-034 partial exit cost release must use deterministic proportional cost allocation and final close must release all remaining cost basis

QSP-15G-REQ-035 sum of released cost basis plus remaining cost basis must reconcile to original acquisition cost

QSP-15G-REQ-036 unrealized PnL must use explicit valuation price/time and estimated exit fee and must remain visibly distinct from actual realized PnL

QSP-15G-REQ-037 Portfolio/Position PnL semantics must be reusable by Paper, Backtest, Shadow and Live rather than reimplemented in those execution modes

QSP-15G-REQ-038 FIXED_PROFIT, SIGNAL_AND_PROFIT and TRAILING_PROFIT ExitPolicies must be deterministic, I/O-free and StrategyVersion-bound

QSP-15G-REQ-039 SIGNAL_AND_PROFIT must require SELL_CANDIDATE edge plus profit eligibility rather than persistent RED signal state

QSP-15G-REQ-040 Trailing profit state must preserve monotonic peak semantics across restart and same-bar new peaks must not spuriously trigger drawdown exits

QSP-15G-REQ-041 DEEP_HOLD must not change Position quantity, cost basis or PnL and must remain eligible for future re-evaluation

QSP-15G-REQ-042 lack of available capital must block new OPEN admission while allowing Market/Strategy processing and management/closing of existing Positions to continue

QSP-15G-REQ-043 all cross-module Trading-to-Portfolio mutations must use portfolio.api rather than direct portfolio.internal repository access

QSP-15G-REQ-044 all financial updates caused by a Fill must be transactionally consistent or carry an explicit recoverable consistency state; silent partial application is forbidden

QSP-15G-REQ-045 M4 must create durable ExecutionRequest/Order/clientOrderId identity before any future external execution side effect occurs

QSP-15G-REQ-046 M4 must not implement PaperExecutionGateway or BinanceLiveExecutionGateway; those execution adapters belong to later milestones

QSP-15G-REQ-047 M4 must not introduce a generic universal Risk module or universal idempotency mechanism

QSP-15G-REQ-048 M4 automated verification must include PostgreSQL capital concurrency, Position-slot concurrency, duplicate Fill, partial Fill, fee, PnL conservation and UNKNOWN semantic tests

QSP-15G-REQ-049 all read APIs must remain side-effect free and must not reserve capital, submit/cancel Orders or synthesize Fill facts

QSP-15G-REQ-050 Codex may mark M4 READY_FOR_REVIEW but must not self-declare M4 ACCEPTED

QSP-15G-REQ-051 partial SELL cost allocation must retain exact terminating quotients under QSP-00 §12, use scale 24/HALF_EVEN only for nonterminating quotients, persist without a second rounding, conserve released plus remaining cost exactly, and fail closed when a positive-cost strict partial exit rounds released cost to zero or all remaining cost while unsold quantity remains

QSP-15G-REQ-052 SELL Fill with fee charged in its traded base asset must remain financially unapplied pending separate authoritative disposition rules, without phantom traded quantity or any Position/Portfolio/PnL effect

QSP-15G-REQ-053 unresolved Fill fee valuation may be completed only by trusted immutable append-only evidence bound to the canonical Fill and applied valuation identity; absent, conflicting or late-corrected evidence must not fabricate or silently rewrite settlement

QSP-15G-REQ-054 gross averageEntryPrice for an OPEN Position must be recomputed from separately auditable, exact cumulative canonical applied BUY Fill quote and gross traded base quantity; terminating quotients stay exact, nonterminating quotients follow final MathContext(34, HALF_EVEN) semantics with exact magnitude, including a rounding carry across a decimal exponent that adjusts final scale, and PostgreSQL must not re-round the numeric value or be required to preserve superficial trailing-zero text; this derived price must never feed economic totals or a later average calculation

QSP-15G-REQ-055 positive-cost profit threshold eligibility must use exact PnL versus cost-times-decimal-threshold with inclusive equality, independently of any rounded displayed/stored rate; missing or invalid operands must fail closed

QSP-15G-REQ-056 realized, unrealized, full-Position and TradeRecord rates must use their distinct QSP-05F v1.2 §149 numerators/denominators under one versioned policy: exact terminating decimal quotient; otherwise MathContext(18, HALF_EVEN) significant-digit result; positive denominator, valid negative profit, unconstrained NUMERIC with no second rounding, exact source amounts and restart-stable policy provenance

QSP-15G-REQ-057 each future canonical APPLIED SELL Fill allocation must have exactly one immutable, identity-bound per-Fill allocation evidence and final TradeRecord in the W06 economic transaction, with atomic rollback, uniqueness and no second cost release, realized-PnL increment or capital credit

QSP-15G-REQ-058 V016 historical APPLIED SELL must undergo read-only evidence audit before any idempotent audit-only TradeRecord backfill; unverifiable allocation/order/fee history remains UNPROVEN_LEGACY with exact identity/count coverage and fail-closed history-dependent outputs, without fabricated records or extra economics; proven B01 cumulative facts retain their own readiness

QSP-15G-REQ-059 Portfolio-owned ExitFeeEstimationPolicy may consume only allowlisted, auditable Paper/Backtest/Shadow run-frozen issuer-verified quote-fee snapshots with immutable ID/version/hash, scope and effective time; exact quote-gross-times-rate multiplication needs no rounding, while absent issuer, conflict or unapproved asset conversion is PENDING_EXIT_FEE_ESTIMATE; actual Fill fee alone governs realized PnL

QSP-15G-REQ-060 formal valuation must require explicit UTC valuationAsOf and market.api-provided sourced CLOSED Kline whose closeTime and immutable firstAcceptedClosedAt are each no later than asOf; late backfill, OPEN, gaps, uncertain provenance and future data must not enter the old asOf view

QSP-15G-REQ-061 CURRENT_LEDGER_AT_MARKET_BOUNDARY and HISTORICAL_POINT_IN_TIME valuation must be distinct; without a provable historical economic ledger, historical valuation returns HISTORICAL_LEDGER_UNAVAILABLE, while all applicable current Portfolio/Position/Market/fee inputs must form one version-consistent snapshot with distinct ledger capture time and Market asOf

QSP-15G-REQ-062 B01 financial settlement readiness, B02 market valuation readiness, Portfolio aggregation readiness and TradeRecord historical audit coverage must have separate scopes with coexisting reasons; unknown unrealized PnL/Equity cannot be replaced with zero or partial READY aggregation

```

建议全部 Q0。

---

# 391. Mandatory Test Inventory

至少：

```text
PortfolioTest
PortfolioAccountingIdentityTest
PortfolioRepositoryIT
PortfolioSnapshotTest

CapitalReservationTest
CapitalReservationRepositoryIT
CapitalReservationConcurrencyIT
PositionSlotConcurrencyIT

PositionTest
PositionLifecycleTest
PositionPartialFillTest
AverageEntryPricePolicyTest（QSP-05B v1.1 §24.2 全部规范向量：5/3、精确 2/4、高/低数量级、两笔 BUY Fill 跨数量级进位后数值 10 / precision 34 / scale 32、BUY Base Asset Fee gross/net、重复/重启及禁止链式平均价；精确累计与资本守恒独立断言）
PositionVersionOwnershipTest
PositionRepositoryIT

TradingIntentTest
TradingIntentIdempotencyIT
TradeEligibilityServiceTest
TradeAdmissionIT
TradeAdmissionConcurrencyIT

ExecutionRequestTest
ClientOrderIdTest
OrderTest
OrderRepositoryIT
OrderUnknownSemanticsTest

FillTest
FeeTest
FillRepositoryIT
FillIdempotencyIT
FillApplicationIT
FillConcurrencyIT

PositionPnLCalculatorTest
PartialCostAllocationTest
PositionValuationTest
PortfolioPnLAggregatorTest
TradeSettlementIT

FixedProfitExitPolicyTest
SignalAndProfitExitPolicyTest
TrailingProfitExitPolicyTest
DeepHoldTest

DecisionToIntentIntegrationTest
TradingFinancialChainIT
FinancialInvariantSequenceTest
PortfolioTradingArchitectureTest
```

---

# 392. Capital Reservation Concurrency Scenario

配置：

```text
initialCapital = 20,000
targetReservation = 2,000
maxPositions = 10
```

启动至少：

```text
20 concurrent OPEN admissions
```

断言：

```text
accepted <= 10
sum reservations <= 20,000
available >= 0
active slots <= 10
```

不能靠test运行快慢偶然通过。

---

# 393. Ten Independent Positions

显式测试：

```text
10 Positions
same symbol
same StrategyVersion possible
distinct positionId
distinct reservation/order/fill lineage
independent exit
```

---

# 394. Independent Exit Scenario

同一SELL edge：

```text
P1 profit eligible → SELL
P2 not profitable → HOLD
P3 DEEP_HOLD → evaluate independently
```

不能：

```text
close all symbol positions
```

---

# 395. Duplicate Fill Test

同一Fill 100次并发：

最终：

```text
one fill
one quantity change
one capital change
one realized result
```

对 BUY Fill，还须证明 100 次并发/重启重试只计入一次精确 gross quote 与 gross base 数量，平均价由该精确累计重建，结果与单次应用一致。

---

# 396. Partial BUY Cancel

```text
reserve 2000
fill 1200 cost
cancel remainder
```

断言：

```text
position OPEN
positionCapital 1200
frozen 0
available recovered 800 from reservation
```

实际数字按fee fixture精确。

---

# 397. Partial SELL Cancel

```text
remaining 0.020
sell 0.012
cancel remainder
```

断言：

```text
remaining 0.008
not CLOSED
remaining cost basis correct
position manageable
```

---

# 398. Fill Before Ack

```text
Order CREATED/SUBMITTING
Fill arrives
Ack later
```

最终：

```text
one Order
one Fill
correct Position
correct Portfolio
```

---

# 399. Stale Order Status

```text
FILLED
then PARTIALLY_FILLED
```

最终仍：

```text
FILLED
```

---

# 400. UNKNOWN Preservation

```text
SUBMITTING
→ UNKNOWN
```

断言：

```text
same orderId
same clientOrderId
reservation not blindly released
no replacement order
reconciliationStatus PENDING
```

---

# 401. Accounting Full Trade Test

必须验证：

```text
capital buckets
realized PnL
cost basis identity
equity
trade record
```

在每个步骤都一致。

---

# 402. Loss Test

亏损：

```text
realizedPnL < 0
```

正常。

---

# 403. Pending Fee Test

feeQuoteValue unresolved：

```text
PnLStatus != READY
```

且：

```text
final settlement not falsely completed
```

补充 `PENDING` / `UNAVAILABLE` 原始 Fill 不可变、无权威证据不应用、可信 `FeeValuationEvidence` 同键同内容幂等、矛盾或无授权证据 fail closed、应用标记绑定证据身份、已应用后不同估值不得重写结算。SELL 手续费币种等于交易基础资产时，Fill 持久化但本地已应用累计量、Position/Portfolio/成本/PnL 全部不变；BUY 基础资产手续费仍按净获得数量与经济估值分开。

---

# 404. Cost Conservation Test

多个partial exit后：

```text
released + remaining = original
```

final：

```text
remaining = 0
```

按 QSP-05F v1.1 §16.1 验证 `C=1,Q=3,q=1` 释放 `0.333333333333333333333333`、剩余 `0.666666666666666666666667`，最后卖出真实剩余 `Q=2` 时全额释放；`C=2,Q=4,q=1` 依 QSP-00 §12 精确释放 `0.5`，不得强制 `setScale(24)`；验证 HALF_EVEN 原语两个相反方向的中点。正成本严格部分退出必须覆盖 `C=1e-24,Q=3,q=1` 舍入到零与 `C=1e-24,Q=3,q=2` 舍入到全部成本、仍余数量 `1`，两者均 `REJECT / FINANCIAL_APPLICATION_BLOCKED` 且无任何经济变更或 `APPLIED`；成本守恒本身不能代替双侧界限。另覆盖超卖/零数量阻断及非零 dust 不强制关仓。HALF_EVEN 中点向量是舍入原语检验，不得误用于本应保持精确的有限商。

---

# 405. No Double Count Test

卖出后：

```text
available includes net income
```

Equity不再额外加同一realized PnL。

---

# 406. Capital Utilization Test

必须精确使用：

```text
(frozen + positionCapital) / CostBasisCapital
```

并证明价格上涨不直接改变utilization。

---

# 407. Exit Mode A Test

```text
0.9% vs 1% → HOLD
1.0% → SELL
1.1% → SELL
```

---

# 408. Exit Mode B Test

```text
SELL edge + profit → SELL
SELL edge + no profit → HOLD
no SELL edge + profit → HOLD
```

---

# 409. Trailing Test

至少：

```text
below activation
at activation
new peak
drawdown below threshold
drawdown at threshold
below minimum exit profit
signal required/not required
restart
```

---

# 410. M4 Architecture Rejection

任一不能进入M5：

```text
Trading imports portfolio.internal
Portfolio imports trading.internal
domain imports Binance DTO
Position reads current Champion dynamically
Portfolio reads Exchange balance as own authority
```

---

# 411. M4 Financial Rejection

任一：

```text
double/float financial authority
available capital becomes negative
reservation duplicates
position slot exceeds limit
Fill duplicates economic effect
partial exit closes Position
dust quantity forced to zero
actual fee ignored
cost conservation fails
equity double-counts realized
```

---

# 412. M4 Order Rejection

任一：

```text
UNKNOWN mapped to FAILED
UNKNOWN creates new clientOrderId
Order ACK changes Position quantity
Order FILLED invents missing Fill
FILLED regresses
```

---

# 413. M4 Version Rejection

任一：

```text
old Position reads current Champion exit rule
position strategyVersionId mutable
```

---

# 414. M4 Execution Boundary Rejection

任一：

```text
real Binance network call
PaperExecutionGateway implemented early
order submit hidden in repository
network inside DB transaction
```

---

# 415. Full Verification

运行：

```text
cd unx
./mvnw verify
```

必须包括：

```text
architecture
unit
PostgreSQL
concurrency
transactional event
```

---

# 416. M0–M3 Regression

全部仍通过。

---

# 417. M4-EXIT-B01 — Exit Review

必须证明：

```text
StrategyDecision
→ Intent
→ Eligibility
→ Reservation
→ ExecutionRequest
→ Order
```

本地准备正确。

并用deterministic execution fixtures证明：

```text
Order/Fill facts
→ Position
→ Portfolio
→ PnL
→ TradeRecord
```

正确。

---

# 418. Exit — Portfolio

必须：

```text
capital identities pass
no negative buckets
cost-based utilization
```

---

# 419. Exit — Reservation

必须：

```text
capital concurrency pass
slot concurrency pass
```

---

# 420. Exit — Position

必须：

```text
partial fills
partial exits
dust
origin version
deep hold
```

---

# 421. Exit — Trading

必须：

```text
Intent idempotency
Eligibility typed reasons
final admission
```

---

# 422. Exit — Order

必须：

```text
stable clientOrderId
UNKNOWN semantics
state monotonicity
```

---

# 423. Exit — Fill

必须：

```text
immutable
unique
duplicate safe
fee complete/pending
```

---

# 424. Exit — PnL

必须：

```text
actual Fill based
fee aware
partial cost release
loss support
unrealized explicit estimate
```

---

# 425. Exit — Profit Policy

三种全部：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

---

# 426. Exit — No Real Side Effect

必须：

```text
no real Exchange order adapter
```

---

# 427. M4 Completion State

Codex只能：

```text
READY_FOR_REVIEW
```

---

# 428. M4 Completion Report

必须：

```text
Milestone: M4
State:
Source Revision:

Portfolio:
- accounting currency:
- initial capital:
- available:
- frozen:
- position capital:
- cost basis identity:
- realized:
- unrealized:
- equity:
- utilization:

Capital Reservation:
- model:
- uniqueness:
- reserve:
- consume:
- release:
- concurrency:
- slot admission:

Position:
- states:
- origin StrategyVersion:
- entry fills:
- partial entry:
- exit fills:
- partial exit:
- dust:
- deep hold:
- peak state:
- persistence:

TradingIntent:
- mapping:
- identity:
- state:
- idempotency:

Eligibility:
- checks:
- reason codes:
- readiness providers:
- exchange rules:
- final admission:

ExecutionRequest:
- identity:
- normalized fields:
- clientOrderId:

Order:
- statuses:
- UNKNOWN:
- reconciliation status:
- monotonicity:
- persistence:

Fill / Fee:
- identity:
- immutability:
- duplicate handling:
- fee assets:
- fee quote valuation:
- pending valuation:

PnL:
- acquisition cost:
- net sell income:
- realized:
- partial cost release:
- unrealized:
- status:
- settlement:
- TradeRecord:

Exit Policies:
- fixed:
- signal+profit:
- trailing:
- deep hold:

Cross-Module:
- strategy decision:
- portfolio.api:
- events:

Tests:
- financial:
- PostgreSQL:
- capital concurrency:
- slot concurrency:
- fill concurrency:
- partial:
- UNKNOWN:
- PnL:
- exit:
- restart:
- architecture:

Verification:
- commands:
- results:

QSP-15G Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- ...

Deferred To M5:
- ExecutionGateway
- PaperExecutionGateway
- fill simulation
- slippage/fee simulation policy wiring
- full Paper E2E

Deferred To Live:
- Binance execution
- real Account reconciliation
- UNKNOWN external recovery
- real Symbol rules source
- Kill Switch
- Live risk policy

Blockers:
- ...

Recommended Next:
- M5 Paper Trading End-to-End

Ready For Review:
- YES / NO
```

---

# 429. Final Acceptance Criteria

M4全部满足：

1. Portfolio是QSP资金模型。
2. Portfolio不等于Exchange balance。
3. accounting currency不写死在类名。
4. initialCapital配置化。
5. 20,000不是Java常量。
6. 2,000不是Java常量。
7. 10 positions不是Java常量。
8. available/frozen/positionCapital分离。
9. 所有金融字段BigDecimal。
10. SQL金融字段NUMERIC。
11. CostBasisCapital identity正确。
12. 无外部flow时initial+realized identity正确。
13. Equity = CostBasis + unrealized。
14. realized不被Equity double count。
15. utilization使用cost-based denominator。
16. utilization不是risk metric。
17.分母异常不伪造值。
18. Portfolio snapshot不可变。
19. PortfolioContext正式provider存在。
20. reservation有独立ID。
21. reservation按Intent幂等。
22. reserve原子。
23. consume原子。
24. release原子。
25. reservation conservation正确。
26. duplicate reserve不双扣。
27. available不负。
28. slot admission原子。
29. active states计数正确。
30. concurrent 9→10不变11。
31. Position独立UUID。
32. Position不以asset为identity。
33. Position绑定portfolioId。
34. Position绑定origin StrategyVersion。
35. strategyVersion不可变。
36. Champion变化不迁移Position。
37. ExitDefinition来自origin version。
38. PENDING_ENTRY支持。
39. OPEN支持。
40. DEEP_HOLD支持。
41. PENDING_EXIT支持。
42. CLOSED支持。
43. CANCELLED支持。
44. FAILED支持。
45. Position不复制Order PARTIAL state。
46. first entry Fill打开Position。
47. partial entry保留。
48. multi entry Fill聚合。
49. average price基于Fill。
50. fee进入cost。
51. acquired/remaining分开。
52. remaining<=acquired。
53. partial exit减少remaining。
54. partial exit不CLOSED。
55. full exit才CLOSED。
56. closed remaining=0。
57. closed cost basis=0。
58. partial exit cancel恢复可管理。
59. Dust不fake closed。
60. no Position merge。
61. no Position split。
62. peak单调。
63. Position无public setState。
64.非法transition拒绝。
65. one entry Intent one Position。
66. pending exit防双exit。
67. StrategyDecision和Intent分离。
68. BUY→OPEN_POSITION。
69. SELL→CLOSE_POSITION。
70. HOLD不建Intent。
71. SKIP不建Intent。
72. NO_ACTION不建Intent。
73. duplicate Decision event one Intent。
74. CLOSE target必填。
75. Intent state和Order state分离。
76. Eligibility typed。
77. Eligibility reason typed。
78. Market readiness check。
79. account readiness extension存在。
80. reconciliation extension存在。
81. Live control extension存在。
82. Position check。
83. Portfolio capital check。
84. slot check。
85. Exchange rule model存在。
86. no hardcoded precision。
87. requested/normalized分离。
88. Eligibility PASS不等于reserved。
89. final admission重检。
90. final admission短事务。
91. admission无network。
92. reject不改StrategyDecision。
93. no capital只阻止new BUY。
94. existing SELL仍可继续按可信条件管理。
95. ExecutionRequest有UUID。
96. one Intent one logical request。
97. side由action映射。
98. MARKET/LIMIT建模。
99. requested和normalized分开。
100. stable clientOrderId。
101. same request retry same clientOrderId。
102. timeout不能新clientOrderId。
103. one request one Order。
104. Order UUID独立。
105. exchangeOrderId不是QSP PK。
106. CREATED支持。
107. SUBMITTING支持。
108. SUBMITTED支持。
109. PARTIALLY_FILLED支持。
110. FILLED支持。
111. CANCEL_PENDING支持。
112. CANCELLED支持。
113. REJECTED支持。
114. EXPIRED支持。
115. FAILED支持。
116. UNKNOWN支持。
117. UNKNOWN != FAILED。
118. UNKNOWN保留reservation。
119. UNKNOWN需reconciliation。
120. no blind retry。
121. terminal状态不回退。
122. ReconciliationStatus独立。
123. FILLED+PENDING reconciliation可表达。
124. ACK不改Position quantity。
125. Order FILLED不造Fill。
126. Fill immutable。
127. Fill unique identity。
128. duplicate Fill once。
129. concurrent duplicate once。
130. Fill quantity BigDecimal。
131. Fill price BigDecimal。
132. quoteAmount保存。
133. feeAmount保存。
134. feeAsset保存。
135. feeQuoteValue支持。
136. quote fee支持。
137. base fee支持。
138. third asset fee支持。
139. fee conversion source/time/status。
140. pending fee可表达。
141. actual fee权威语义。
142. configured fee不覆盖actual。
143. Fill executedAt/receivedAt分离。
144. Fill application transactionally consistent。
145. Trading仅通过portfolio.api更新Portfolio。
146. no portfolio.internal access。
147. first fill更新reservation。
148. entry partial cancel释放unused。
149. rejection no Fill释放全部reservation。
150. partial exit正确settle。
151. exit cancel不fake close。
152. Fill-before-Ack可恢复语义。
153. missing Fill检测。
154. extra Fill不自动删除。
155. AcquisitionCost公式正确。
156. NetSellIncome公式正确。
157. NetProfit公式正确。
158. NetProfitRate分母正确。
159. 不用price return冒充profit。
160. Loss合法。
161. fee unresolved PnL非READY。
162. PnL状态typed。
163. remainingCostBasis存在/可推导。
164. partial cost release比例确定。
165. cost conservation。
166. final release清残差。
167. realized cumulative幂等。
168. valuation price有source/asOf。
169. formal valuation使用CLOSED market price。
170. estimated exit fee统一。
171. unrealized区分estimated。
172. actual realized区分。
173. Portfolio realized aggregation。
174. Portfolio unrealized aggregation。
175. TotalPnL正确。
176. TradeRecord存在。
177. TradeRecord immutable。
178. settlement idempotent。
179. settlement capital credit once。
180. settlement PnL once。
181. ExitPolicy SPI存在。
182. ExitPolicy pure。
183. ExitPolicy无DB。
184. ExitPolicy无Exchange。
185. ExitPolicy无AI。
186. FIXED_PROFIT正确。
187. SIGNAL_AND_PROFIT正确。
188.使用SELL_CANDIDATE不是persistent RED。
189. TRAILING_PROFIT正确。
190. activation threshold。
191. drawdown threshold。
192. minimum exit profit。
193. optional sell signal。
194. peak单调。
195. same-bar peak不误触发。
196. trailing restart可恢复。
197. DEEP_HOLD不改经济事实。
198. DEEP_HOLD继续评估。
199. V1无默认stop loss。
200. 1%不硬编码。
201. independent Position exit。
202. no Sell All。
203. Decision lineage完整。
204. Intent lineage完整。
205. Request lineage完整。
206. Order lineage完整。
207. Fill lineage完整。
208. Trade lineage完整。
209. events commit后可deliver。
210. at-least-once consumer语义。
211. PostgreSQL是financial source of truth。
212. Redis不是authority。
213. read APIs side-effect free。
214. read不reserve capital。
215. read不create Position。
216. read不create Order。
217. read不apply Fill。
218. no manual buy/sell API。
219. no Binance DTO in domain。
220. no Exchange secret。
221. no Binance network。
222. no PaperExecutionGateway early。
223. no BinanceLiveExecutionGateway。
224. no network inside DB transaction。
225. durable Order identity before future side effect。
226. all migrations forward-only。
227. jOOQ regenerated。
228. financial JSON decimals strings。
229. no double/float authority。
230. QspClock used for processing time。
231. executedAt from Fill fact。
232. openedAt from first Fill。
233. closedAt from final Fill。
234. holding duration uses execution time。
235. capital concurrency test通过。
236. slot concurrency test通过。
237. duplicate Fill test通过。
238. partial BUY cancel test通过。
239. partial SELL cancel test通过。
240. fee tests通过。
241. PnL tests通过。
242. cost conservation test通过。
243. accounting identity test通过。
244. no double count test通过。
245. exit policy tests通过。
246. UNKNOWN tests通过。
247. restart tests通过。
248. transaction rollback tests通过。
249. Spring Modulith architecture通过。
250. M0-M3 regression通过。
251. `./mvnw verify`实际执行。
252. docs更新。
253. AGENTS更新。
254. PROJECT_STATUS更新。
255. WORK-QUEUE更新。
256. WORK-UNIT-LOG更新。
257. Risk Register更新。
258. Known Deviations显式。
259. QSP-15G requirements登记。
260.未执行项NOT RUN。
261.无Q0 silent defer。
262. Completion Report完成。
263. Codex只标READY_FOR_REVIEW。
264.不自行ACCEPTED。
265.不宣称Paper E2E可用。
266.不宣称Live可用。
267.下一步推荐M5。
268. M4可独立证明financial core correctness。
```

---

# 430. Final Constraint

M4 必须把：

```text
StrategyDecision
```

转化为：

```text
financially safe execution preparation
```

而不是：

```text
direct Exchange action
```

正式链必须：

```text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ Final Atomic Admission
→ CapitalReservation
→ Position Identity
→ ExecutionRequest
→ Order Identity
```

然后由未来ExecutionGateway产生：

```text
execution observations / Fill facts
```

这些事实进入：

```text
Fill
→ Position
→ Portfolio
→ PnL
→ TradeRecord
```

必须始终：

```text
Exchange Balance
≠ QSP Portfolio
```

Portfolio必须满足：

```text
CostBasisCapital
=
available
+ frozen
+ positionCapital
```

以及：

```text
Equity
=
CostBasisCapital
+ unrealizedPnL
```

Capital Reservation必须：

```text
check
+ reserve
+ slot admission
```

在同一个短事务完成。

绝不：

```text
check available
→ release transaction
→ later reserve
```

留下并发超卖窗口。

Position必须始终：

```text
one Entry Intent
→ one independent Position
→ originating StrategyVersion
```

绝不：

```text
symbol balance
→ one aggregate position
```

也绝不：

```text
new Champion
→ silently changes old Position exit logic
```

Order必须：

```text
durable local identity
+ stable clientOrderId
```

在未来external side effect之前存在。

UNKNOWN必须：

```text
same Order
+ same clientOrderId
+ reservation preserved
+ reconciliation required
```

绝不：

```text
UNKNOWN
→ FAILED
→ retry as new Order
```

Fill必须：

```text
immutable
idempotent
actual execution fact
```

且：

```text
Order ACK
≠ Fill
```

```text
Order FILLED
≠ complete local Fill history
```

PnL必须：

```text
actual/simulated Fill facts
+ fee facts
→ one canonical calculator
```

核心：

```text
AcquisitionCost
=
BuyQuoteAmount + BuyFeeQuoteValue

NetSellIncome
=
SellQuoteAmount - SellFeeQuoteValue

NetProfit
=
NetSellIncome - ReleasedCostBasis
```

Partial Exit必须：

```text
proportional cost release
```

最终Close：

```text
RemainingCostBasis = 0
```

Profit Exit必须：

```text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

全部：

```text
StrategyVersion-bound
pure
deterministic
```

Signal + Profit模式必须：

```text
SELL_CANDIDATE
AND
ProfitEligible
→ SELL
```

绝不：

```text
SignalState RED
→ sell every candle
```

也绝不：

```text
Signal RED
→ sell all exchange BTC
```

必须始终成立：

```text
Portfolio
= QSP capital accounting authority

CapitalReservation
= atomic ownership of allocatable entry capital

Position
= independent QSP position identity

TradingIntent
= normalized requested lifecycle action

TradeEligibility
= latest-fact execution admissibility check

ExecutionRequest
= stable execution preparation identity

Order
= execution lifecycle identity

Fill
= immutable execution fact

Fee
= raw asset charge + quote-value economic cost

PositionPnLCalculator
= one authoritative PnL semantics

TradeRecord
= immutable realized settlement fact

M4
= exchange-independent financial and trading-domain authority
```

只有当系统可以重复证明：

```text
为什么两个并发BUY不会同时花掉同一笔available capital？
为什么9/10仓位时两个并发BUY不能变成11？
为什么Order ACK不能增加Position数量？
为什么Partial Fill后取消仍必须保留Position？
为什么UNKNOWN不能释放reservation然后新建Order？
为什么同一Fill重复100次只产生一次经济效果？
为什么第三资产手续费必须保留feeAsset和feeQuoteValue？
为什么Partial Exit不能把Position直接CLOSED？
为什么Dust不能fake quantity=0？
为什么旧Position仍然属于原始StrategyVersion？
为什么Equity不能把realizedPnL加两遍？
为什么CapitalUtilization不能用Equity做分母？
为什么实际净利润不能只用买卖价格涨幅计算？
为什么无资金只阻止新BUY而不能停止已有Position管理？
```

M4 才真正达到让 M5 Paper Trading End-to-End 安全接入 ExecutionGateway 的成熟度。

---

# 431. SPEC-M4-W07-B02-FIN-01 — Versioned Entry Gate（Issue #44 Human 裁决候选）

本 §431–434 只把 QSP-05F v1.2 §149–152 转换为 M4-W07-B02 的有界交付与验收要求，不在 Execution Spec 建立第二份金融政策。[Human Direction 6084902564](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) 已批准收益率策略、历史覆盖限制、运行级费用来源边界和两种估值语义；原 [Review 5472626750](https://github.com/ddqqbb/qsp/pull/45#pullrequestreview-5472626750) 的 `HUMAN_DIRECTION_REQUIRED` 保留为旧 HEAD 审查历史。QSP-INDEX v1.2 仍是本 SPEC PR 审核期间的现行导航；本候选 QSP-15G v1.3/05F v1.2/INDEX v1.3 仅在新 HEAD Human Re-Review PASS、人工合并及准确 main backend/frontend 双门 CI 后可能成为现行版本。受控退出估费 issuer 当前未实现，缺源结果 `PENDING_EXIT_FEE_ESTIMATE`；此受限合同可验收，不能被解释为已有可用 provider 或 B02 授权。

前置状态：M4-W06 和 M4-W07-B01 已获 Human ACCEPTED；M4-W07/M4 IN_PROGRESS；B02 NOT_STARTED/PLANNED；M3-PORTFOLIO-01、M4-CAPACITY-01 OPEN。本 SPEC Batch 只交付三份候选规格、必要导航/tracking 与验证证据。不得修改 Java、SQL、Flyway、jOOQ、V016、真实历史数据，或启动 W08/W09/M5/Live。

---

# 432. W07-B02 Bounded Implementation Dependency and Authority Map

| REQ | 直接规范权威 | 进入 B02 的可审核合同 | 不得假设 |
|---|---|---|---|
| 055–056 | QSP-05F v1.2 §149；既有 §3、§30、§40–41、§98 | 正成本精确阈值比较；有限商精确，无限商 18 位有效数字 HALF_EVEN；NUMERIC 不二次舍入，UI 百分数仅展示 | W06 的 24 位或平均价 34 位可复用 |
| 057–058 | QSP-05F v1.2 §150；既有 §78–81、§111–113；QSP-05D v1.1 §33.1 | 新 SELL 同事务唯一证据/TradeRecord；旧 V016 先只读审计，充分证据才可审计补记 | 当前累计 Position 可倒推逐笔历史，或补记可再入账 |
| 059 | QSP-05F v1.2 §151；既有 §27–29 | `portfolio` policy 只接受受控签发的 Paper/Backtest/Shadow 运行冻结费用版本；报价币种比例精确乘法；当前无 issuer 时非 READY | StrategyConfigSnapshot 已有费率，Trading 的已发生 Fill fixture 就是估费 issuer，或跨币种转换获准 |
| 060–062 | QSP-05F v1.2 §152；既有 §25–34、§75–77；本文件 §§189–200、284、287、289–290 | Market public CLOSED point-in-time 证据；同版 Position/Portfolio/fee 快照；分层 READY | 当前账本等于旧时点账本，或一个已结算 Position 代表整个 Portfolio READY |

后续 B02 Task Packet 必须按上述顺序做入口核验：候选正式版本通过 Re-Review/合并/准确 main CI，并取得独立 B02 实施授权 → 旧 APPLIED 只读审计及覆盖基线 → 当前 Market/Position/Portfolio/fee 证据合同（缺可信估费源须以非 READY 验证）→ 前向新 SELL 逐笔持久证据及受限估值/聚合 → PostgreSQL/重启/并发与 L3。若实际实施跨越一个可审核 Batch，须在 Human 授权下拆分 B02 实施 Batches，不得借本 SPEC PR 提前实施。只有后续实现验收才可能推进 M3-PORTFOLIO-01；本 SPEC 不关闭任何 OPEN 风险。

---

# 433. W07-B02 Normative Acceptance Vectors and Failure Contracts

| 向量 | 对应 REQ | PostgreSQL/重启/并发必须证明 |
|---|---|---|
| `P=1,C=100,T=.01` 等于；`P=.9999999999999999995` 略低；`P=1.0000000000000000005` 略高；`C=3,T=.01,P=.03±1E-40` 无限商同表示、不同资格 | 055–056 | 精确比较在展示、NUMERIC 重读及重启后不翻转；负 P 合法，零/负/缺失 C 非 READY；`1/4` 精确，`1/3=0.333333333333333333`，无限商 HALF_EVEN 中点两侧/跨指数进位及高低数量级依 05F §149 向量 |
| 一个规范 SELL Fill 两次及 100 并发重复；新 Fill 在记录写入前/后抛错 | 057 | 唯一 TradeRecord、一次 W06 经济结算；失败全回滚；Position/Portfolio/Fill/APPLIED/TradeRecord 同事务，不存在半个 settlement |
| 历史 APPLIED 逐笔原始金额/顺序/fee 全证；缺任一证据；同时间戳无法证明顺序；重复补记及冲突；三笔中仅两笔可证明 | 058 | 只读审计先行；仅全证且守恒者可补；其他为 UNPROVEN_LEGACY，身份计数 `3=2+1` 且依赖完整历史的输出非 READY；补记前后资本、成本、realizedPnL、Position/Portfolio revision 不变 |
| 同 runScope 在估费 v1→v2 后重放；`80.125×0.00125=0.10015625`；生效区间端点；伪 issuer、来源缺失/冲突、base/第三币种换汇 | 059 | 同 asOf 仍用原冻结版本及精确报价币种乘法；其他非 READY；无半冻结配置；当前无可用估费 issuer 不得假称 READY；实际 Fill fee 与估计不同时 realized 只用实际值 |
| `asOf=10:00Z`，`close=09:59:59Z` 且首次接受 `10:00:01Z`；事后补数；OPEN、未来 CLOSED；gap/conflict | 060 | 旧 asOf 只取 close 与首次接受均不晚于边界的 CLOSED，晚到/补数不可反向改变；缺权威非 READY、不补零 |
| 两 Position 在读取中间被另一事务修改或集合变化；CLOSED、PENDING_EXIT 残量；历史账本不可得 | 061–062 | 一次聚合只有完整同版 revision 集合与费用/Market 身份，记录独立账本捕获时点；混合版本失败或全量重取；CLOSED 不估、残量仍估；历史请求明确 UNAVAILABLE，不用当前账本冒充 |
| 一 Position fee 未定、另一无 Market、旧 TradeRecord 缺口 | 062 | 多原因同时保留；已证明 realized 可单列；Portfolio unrealized/total/equity 不以零或部分和标 READY；TradeRecord 覆盖状态独立 |

向量是**规范待实现验收合同**，不是本规格 PR 已执行的业务测试。独立数学检查只证明精确阈值与已批准的 rate/quote-fee 数值策略；真实 PostgreSQL 事务/迁移/并发验证属于将来 B02 实施。

---

# 434. Human Decisions Recorded and Remaining Stop Conditions

Issue #44 [Human Direction](https://github.com/ddqqbb/qsp/issues/44#issuecomment-6084902564) 已确认：① §149 有限商精确、无限商 `MathContext(18, HALF_EVEN)`，无二次 NUMERIC 舍入，阈值精确金额比较；② §150 接受披露的 `UNPROVEN_LEGACY` 历史覆盖限制及审计先行；③ §151 只认可受控 Paper/Backtest/Shadow 冻结运行快照、报价币种精确比例乘法，其他转换非 READY；④ §152 两种估值语义、CLOSED 的关闭与首次接受双时间门和版本一致快照。以上不再作为未决财务政策。尚缺的实际估费 issuer/provider 是**实现输入的可用性缺口**，有明文 fail-closed 行为；未来若要提供来源或跨币种换算，须另行受控审查。B02 业务 Issue/实施尚未获授权。

发现 05B/05D/05F/15G 等现行正式规格存在真正互斥要求时，按 `SPEC_CONFLICT` 停止受影响工作并给出准确引用；不能在本候选里暗改已验收 G1/G2/G3、平均价或 QSP-00。只有 Human 批准候选版本、人工合并及准确 main CI 后，INDEX 才能选择新版本；SPEC PR 自身最多 `COMPLETED_READY_FOR_REVIEW`，M4-W07-B02 仍 `NOT_STARTED / PLANNED`。

---

# 435. SPEC-M4-W08-ENTRY-01 Rework 1 — Approved Direction, Candidate Gate

**NOT CANONICAL / PENDING INDEPENDENT HUMAN RE-REVIEW.** [Issue #57 Human Direction](https://github.com/ddqqbb/qsp/issues/57#issuecomment-6131623793) binds this same-PR SPEC rework to C1=A, C2=A, C3=A with exact qualified peak/ordering/legacy/partial/cancel protection, C4=A and C5=A. [Original PR #58 R1 HOLD](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495350286) at `87eaf669dea811a039777842a23c56c809ce4bfd` and PR CI #202 dual success remain historical; neither is retroactive PASS. QSP-INDEX v1.3 still selects QSP-15G v1.3 and QSP-05F v1.2. Human Re-Review, explicit merge approval, manual merge, exact-main backend/frontend CI and a controlled future INDEX selection are separate gates. W07 Human Post-Merge ACCEPTED on main `83f5f55e10b710fc6936248bf8b9d130e2242113` / main CI #200 is preserved. M4 is IN_PROGRESS; W08 business work NOT_STARTED.

[Independent R2 Re-Review](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495597408) of Rework 1 HEAD `5f60f16ac87f7d5f3c8fbe6b3ddbfcf75d35b934` is **REWORK_REQUIRED**, with CI #204 dual success retained as that HEAD's historical evidence. Rework 2 is limited to R2-01 source-specific UNAVAILABLE mapping and R2-02 semantic replay identity; C1–C5 are not reopened.

This candidate binds the later W08 entry to QSP-05F v1.3 §§153–158. It does not authorize B01/B02 Task Packets, Java/SQL/Flyway/jOOQ/frontend edits, production issuer, TradingIntent, Order, Fill, reservation, capital or Live actions. Existing W07 §§149–152, V021/V022, B03 N=4096, historical ledger, scoped `UNPROVEN_LEGACY`, G2 and open portfolio/capacity risks remain unchanged. Old pre-acceptance text elsewhere in this copied specification is immutable historical revision text.

# 436. Approved C1–C5 Dependency and Future Batch Cut

| Gate | Human-approved candidate contract | Future owner and stop boundary |
|---|---|---|
| C1=A | Portfolio public read-only port is the sole V022 exact P/C qualification and source authority; existing pure Strategy ExitPolicy uses one deterministic exact `P.compareTo(C.multiply(T)) >= 0` comparator with frozen T and scoped edge. No Strategy import of Portfolio internal/domain, no second financial SPI, no rate-as-eligibility. | B01 must prove still-open qualified V022 `CURRENT_ESTIMATED_FULL_POSITION`, original C>0, full source/revision/hash lineage, typed non-SELL on any unavailable proof. `FULL_ACTUAL_CLOSED` is closed-state only. |
| C2=A | Root definition schema `v2` has strict four-field Trailing wire and v2 zero ranges; unchanged v1 reader/writer/hash/ConfigSnapshot and historical positive-only validation. Old two-field v1 Trailing remains HOLD-only. | B02 must prove exact canonical bytes/hash and restart replay; old Position conversion needs a separate later Human-approved migration, not B02 inference. |
| C3=A | Portfolio owns qualified durable per-Position exact-fraction peak and provenance; effective peak update precedes same-bar drawdown. Old bare M3 rate is untrusted; first peak only if no unverifiable predecessor. Peak semantic key uses Position/origin/scope/CLOSED bar/ordered APPLIED financial-event epoch/purpose, **not** snapshot ID/hash or Peak-only Position revision; evidence identity separately certifies or conflicts. | B02 must prove exact cross-products, signed P/C, activation/minimum amount comparison, persisted state/restart, cross-snapshot no-op/conflict, APPLIED partial continuity, PENDING_EXIT/cancel and DEEP_HOLD. Extra entry/comparability gap is typed non-SELL pending separate policy. |
| C4=A | Each Position uses its originating frozen StrategyVersion/ConfigSnapshot, indicator/Signal State and fresh GREEN->RED edge within version/symbol/interval/mode/run scope. Champion-edge sharing is rejected. | B01 establishes durable Position/origin/scope/accepted Kline-transition/purpose **semantic consumption identity** independent of valuation snapshot, financial epoch and mutable revisions. Source hashes certify/conflict; a second snapshot or later partial cannot reuse an Edge. RED->RED, recovery/backfill/used edge and missing old-version proof are non-SELL. B02 reuses the contract. |
| C5=A | B01 contains active read-only V022 adapter plus Fixed/Signal and typed financial/Market/fee/authority/quote/Signal NOT_READY; B02 contains v2 Trailing/Peak. Inspect granular `UNAVAILABLE.reasons` first: exactly one recognized category without any unclassifiable/core-invalid cause gets its specific primary; missing/any unclassifiable/core-invalid proof or multiple independent categories gets `PNL_NOT_READY` primary, with recognized categories retained as secondary. Known nonready target gives evidence-bound HOLD; absent trustworthy target uses SKIP/unavailable with no invented Position. | B01 must preserve all original W07 causes in stable lexical code order and prove fee-only/Market-only UNAVAILABLE classification. If B01 cannot be one reviewable R3 Batch, obtain another Human scope decision. `DecisionType` has no DEEP_HOLD; optional ExitEvaluation stateUpdate is distinct and requires later authorized Portfolio orchestration. W09 alone owns Decision→TradingIntent/Final Admission/Order. |

The existing M3 `ExitPolicy/Registry`, `DefaultStrategyRuntime`, `PositionContext`, `StrategyVersion`, `StrategyCanonicalJson`/`StrategyDefinitionJson`, Signal Edge path and W07 `PortfolioValuations`/V022 are adaptation points. The present persisted Strategy adapter still rejects active Positions and old Fixed/Signal compares a raw rate; B01 must deliver the operational read-only bridge and PostgreSQL APPLIED path, rather than an isolated policy test. B02 must not bypass that bridge. These are **future candidate scopes**, each requiring its own Human-approved Issue/Task Packet. No automatic sub-Batch or next Work Unit is started by this SPEC PR.

# 437. Candidate Requirement IDs — Rework 1 Normative W08 Acceptance

The following candidate IDs remain REQ-063–069, unique to QSP-15G v1.4. They are not current Canonical requirements until the full acceptance chain selects this version.

| ID | Candidate requirement | Formal source |
|---|---|---|
| QSP-15G-REQ-063 | For a still-open eligible Position, Portfolio alone qualifies immutable V022 `CURRENT_ESTIMATED_FULL_POSITION` P = applied cumulative realized + qualified remaining estimated unrealized and exact original C>0; Strategy's existing pure policy uses one exact `P.compareTo(C.multiply(T)) >= 0` comparator, equality included. `FULL_ACTUAL_CLOSED`, rounded rate, partial released cost and remaining cost cannot authorize an active exit; missing/mismatched proof is typed non-SELL. | QSP-05F v1.2 §149; candidate §154; REQ-055/056 |
| QSP-15G-REQ-064 | The read-only public operand/adapter contract binds one V022 snapshot/hash, Position/Portfolio financial revisions, origin version/ConfigSnapshot, execution mode/runScope, UTC asOf and ledger capture, B03 CLOSED Market first-acceptance, B04 frozen fee and Trading/run/quote proof; V021-only and test-only issuer evidence cannot be promoted to production READY. | QSP-05F v1.2 §§151–152; candidate §154; REQ-059–062 |
| QSP-15G-REQ-065 | Reuse pure M3 ExitPolicy/runtime and evaluate each Position against its originating frozen StrategyVersion and independent scoped Signal State. Only a fresh accepted origin-version GREEN->RED transition is SELL_CANDIDATE; its durable semantic consumption key excludes valuation snapshotId/hash, financial epoch and mutable revisions, which are evidence/conflict inputs. RED->RED, recovery/backfill, consumed edge under a second snapshot, Champion fallback and mutable Position-revision-only idempotence are forbidden. | QSP-04D §§68–70; QSP-05F v1.2 §§47–51,106; candidate §157; REQ-038/039 |
| QSP-15G-REQ-066 | New freezes use strict definition root schema `v2`: Fixed/Signal `minProfitRate >=0`; Trailing explicit `activationProfitRate >=0`, `trailingDrawdownRate >0`, `minimumExitProfitRate >=0`, non-null Boolean `requireSellSignal`. v1 canonical bytes/schema/hash/ConfigSnapshot and positive-only rule stay immutable; two-field v1 Trailing remains HOLD-only. No absent/null/ill-typed default or implicit old Position conversion. | QSP-04D §§35–37,56; QSP-05F v1.2 §§53,59,67–68; candidate §155 |
| QSP-15G-REQ-067 | Portfolio durably qualifies exact P/C peak with full source identity, monotonic ordered application and lock/CAS; compare peak/current and drawdown by exact cross-products, not W07's rounded rate. Semantic Peak observation identity distinguishes an ordered APPLIED financial-event epoch or later CLOSED bar from a mere new valuation snapshot/Peak-only revision; snapshot/source hashes remain evidence and conflict inputs. Same-event equivalent retry is no-op, differing content rejects/non-SELL. Old unqualified peak, stale/out-of-order, altered original C or unproved comparability cannot yield SELL; partial APPLIED finance continues comparable peak, PENDING_EXIT cannot mutate or emit second SELL, cancel needs fresh later proof. | QSP-05F v1.2 §§55–61,103–104; candidate §156; REQ-040 |
| QSP-15G-REQ-068 | DEEP_HOLD changes no economics and permits later qualified re-evaluation. W08 projects only type-safe Position-specific StrategyDecision: inspect granular V022 `UNAVAILABLE.reasons` before primary mapping; exactly one recognized source category without an unclassifiable/core-invalid cause gets its specific NOT_READY, while missing/any unclassifiable/core-invalid proof or multiple independent categories gets `PNL_NOT_READY` with recognized categories secondary. Known nonready target HOLD with original W07 causes preserved; missing reliable target SKIP/unavailable. DEEP_HOLD is not a DecisionType; any stateUpdate/lifecycle mutation is separate. W09 retains TradingIntent/Final Admission/Order and W08 has no Fill/capital/Live action. | QSP-05F v1.2 §§62–64,73; candidate §157; REQ-041; §§228–231 |
| QSP-15G-REQ-069 | Future B01/B02 acceptance must include genuine PostgreSQL APPLIED BUY/partial SELL positive and negative active-adapter proof, fee-only/Market-only V022 UNAVAILABLE classification, exact threshold/fraction/rounding traps, v1/v2 golden read/write/hash/restart, origin-version edge and cross-snapshot one-time consumption, qualified/unqualified Peak and same-event no-op/conflict across snapshots, ordered new financial/Market observations, concurrency/Peak-only revision, partial/PENDING_EXIT/cancel/DEEP_HOLD, rollback and retained W07 fail-closed limits. Pure unit tests alone are insufficient. | QSP-05F v1.2 §149; candidate §158; §§371,5630–5673 |

# 438. Rework 1 Human Direction Record and Implementation Stop

**C1=A, C2=A, C3=A, C4=A, C5=A are settled for this SPEC candidate** by Issue #57 comment 6131623793. C4 Champion-scope Edge Option B and C2 retroactive v1 Trailing reinterpretation are rejected. The earlier issue-linked decision report's A/B options remain historical rationale, not live alternatives. No new normative decision is invented here. The accepted W07 financial/source contracts remain authoritative until a separately accepted later version supersedes them in scope.

R2-01 fixes the classification precedence: `UNAVAILABLE` is only a V022 kind; granular W07 reasons select a single source-specific primary only without an unclassifiable/core-invalid cause, with `PNL_NOT_READY` reserved for missing/any unclassifiable/core-invalid proof or multiple independent categories; recognized secondary categories and original codes stay visible in stable order. R2-02 fixes two distinct replay authorities: a stable business-event key consumes one Position-scoped Edge or admits one Peak observation; snapshotId/hash/revision and source proof verify or conflict with that event. A new snapshot alone cannot renew it. QSP-05F candidate §§156–158 define exact keys, conflict and genuine-new-event behavior. [R2 review](https://github.com/ddqqbb/qsp/pull/58#pullrequestreview-5495597408) and its reviewed HEAD/CI #204 remain historical REWORK_REQUIRED evidence.

A later B01/B02 Task Packet must list exact public API/typed reason and forward-only persistence/migration/jOOQ/test obligations as applicable. This candidate describes those obligations but implements none. If implementation reveals a genuine conflict between Canonical documents or an uncovered financial/lifecycle choice, stop affected work as `SPEC_CONFLICT`/`HUMAN_DIRECTION_REQUIRED` with exact sources; do not infer a new threshold, legacy default, peak reset, production issuer or W09 execution permission. Human Re-Review of this new PR HEAD is required before any merge or Canonical selection. M4-W08 business implementation remains NOT_STARTED.

# 439. Normative Future PostgreSQL, Replay and Failure Vectors

| Vector | Required later assertion |
|---|---|
| Amount eligibility | `P=1,C=100,T=.01` passes at equality; `P=.9999999999999999995` fails and `P=1.0000000000000000005` passes regardless of displayed rate. `T=0,P=0` passes; negative P fails. Missing/zero/negative/mismatched original C, wrong Position/revision/snapshot, released/remaining-cost substitution and `FULL_ACTUAL_CLOSED` for an active Position yield typed non-SELL. |
| Operational active bridge | Genuine PostgreSQL W06 APPLIED BUY + partial SELL yields applied realized `3.94`, qualified remaining estimated unrealized `17.88`, P `21.82`, original C `50.10` and remaining basis `30.06`. Controlled test-only B03 CLOSED/B04 fee/Trading/run/quote proofs bind V022 and produce both Fixed/Signal eligible and ineligible outcomes. Removing each source yields distinct §157 typed cause; no production READY is inferred. |
| Granular UNAVAILABLE primary | With a real active PostgreSQL target, V022 `kind=UNAVAILABLE,reasons=[PENDING_EXIT_FEE_ESTIMATE]` yields HOLD / `FEE_VALUATION_PENDING`, `[PENDING_MARKET_VALUATION]` yields `MARKET_VALUATION_NOT_READY`, `[PENDING_AUTHORITY]` yields `AUTHORITY_NOT_READY`, and `[CURRENCY_PROOF_UNAVAILABLE]` yields `QUOTE_PROOF_NOT_READY`; each retains its original code. Fee+Market gives primary `PNL_NOT_READY`, both specific secondary categories and stable ordered original codes. Two fee codes remain one category; empty/unclassifiable reasons or invalid core P/C give `PNL_NOT_READY`. Scoped `UNPROVEN_LEGACY` alone cannot erase independently proven P/C. No unavailable case is `PROFIT_NOT_ELIGIBLE`. |
| Exact fraction/rounding | Peak `1/3`, current `.9999999999999999997/3`, drawdown D `.0000000000000000001` reaches equality despite same 18-significant-digit displayed rate; current `.99999999999999999985/3` is below D. Negative and differing positive-denominator fractions compare by exact cross-products. New same-bar peak has drawdown zero; activation/minimum near equality obey exact P versus C×T. |
| Frozen schema and snapshots | v1 full canonical bytes/hash/config and positive-only Fixed/Signal replay unchanged; v1 two-field Trailing HOLD-only. v2 strict property names/order, normalized decimal strings, Boolean literal, explicit zero cases and complete SHA-256 golden bytes/hash remain stable across persist/read/restart. Missing/null/wrong type/extra v2 field rejects. V021 JSON/hash intact, V022 NUMERIC/source remains immutable and is never retro-certification of V021. |
| Qualified peak and order | Legacy bare highestProfitRate without W07 provenance is typed non-SELL and cannot be silently reinitialized. First qualified observation initializes only if no unverifiable predecessor. Duplicate same immutable key/content no mutation or SELL; same key/different content rejects. Older/out-of-order/later backfill, unknown first acceptance and missing continuity reject even with higher P/C. Concurrency serializes via row lock/CAS; stable key survives peak-induced Position revision; restart preserves peak/activation. |
| Semantic keys across snapshots | Snapshot S1 then S2 with different snapshotId/hash but same Position/origin/scope/CLOSED bar/APPLIED financial epoch/Peak purpose and equivalent underlying proof is one Peak observation, no second mutation/SELL, even after a **proven Peak-only** Position revision. Same semantic key with conflicting P/C, fee/source, underlying lineage or unproved revision is non-SELL and cannot replace S1. Same Position/origin/fresh GREEN->RED transition is consumed once under S1/S2, including after an APPLIED partial SELL; later snapshot cannot renew it, and different underlying P/C/source content against recorded Edge proof conflicts/non-SELL. A proven later accepted bar with a genuinely fresh transition has a new consumption key; a new ordered APPLIED partial SELL may create a new qualified Peak observation even at the same bar, but does not reuse the old Edge. Prove unique constraints, CAS, concurrent retry, restart and rollback with PostgreSQL. |
| Partial and lifecycle | Real APPLIED partial SELL keeps comparable original C/full cumulative P and prior peak; `5/100 -> 4/100` with D `.01`, activation `.04`, minimum `.02` reaches exact drawdown on fresh qualified cycle. Added entry changing C or unproved old peak comparability is non-SELL. Unresolved PENDING_EXIT yields no peak mutation/second SELL. Verified cancel/partial finalization restores prior OPEN/DEEP_HOLD, then only appropriately later qualified observations/edges act; old edge is not reused. DEEP_HOLD economic amounts unchanged and later re-evaluation allowed. |
| Version, target and idempotence | Independent A/B/C Positions, old origin version after Champion promotion, fresh GREEN->RED versus RED->RED/recovery/backfill/consumed edge, missing old-version proof non-SELL, no Champion fallback. Durable Position/version/Kline/source/purpose identity prevents duplicate Decision/Peak mutation across restart/concurrency. Known nonready target HOLD with typed W07 causes; no reliable target SKIP/unavailable without invented Position. No DEEP_HOLD DecisionType or W09 side effect. |
| Accepted W07 and future persistence | B03 full-known CLOSED N=4096 bound; 4097th `HISTORY_WINDOW_LIMIT_EXCEEDED/UNAVAILABLE`, historical economic ledger unavailable, per-SELL `UNPROVEN_LEGACY` audit independent, missing production prospective fee/run/quote non-READY, G2/open risks retained. Future forward-only PostgreSQL/Flyway/jOOQ evidence must prove exact operands, source/sequence identity, uniqueness, rollback/restart and conflict; **no schema or source issuer is changed by this SPEC PR**. |

These vectors are **future acceptance requirements**, not business tests run by SPEC-M4-W08-ENTRY-01 Rework 1.
