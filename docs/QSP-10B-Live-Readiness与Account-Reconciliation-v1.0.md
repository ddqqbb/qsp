# QSP-10B Live Readiness 与 Account Reconciliation v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `account` / `trading` / `strategy` / `market` integration
> boundary\
> **Capability**: Live Readiness / Exchange Account Facts / Account
> Reconciliation / Live Trading Control\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-03E-Market数据恢复与Readiness-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-05A-Portfolio与资金模型-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

10A 已经解决：

``` text
哪一个经过验证并由 Human Approval 明确批准的 StrategyVersion
可以成为当前 Champion？
```

10B 解决的是另一件完全不同的事：

``` text
即使已经存在 Champion，
QSP 当前是否拥有足够可信、足够新鲜、彼此一致的
市场事实、交易所账户事实、本地 Order/Fill/Position/Portfolio 事实，
从而允许真实交易链路继续？
```

正式链路：

``` text
Exchange Account Facts
+ Local Trading Facts
+ Portfolio Facts
+ Market Readiness
+ Strategy Champion State
+ Symbol Trading Rules
+ Live Trading Control
→ Account Reconciliation
→ immutable Reconciliation Result
→ Live Readiness Evaluation
→ TradeEligibility input
```

核心原则：

> **Champion 决定"使用哪个正式策略"；Live Readiness
> 决定"当前环境是否足够可信"；TradeEligibility 决定"这一笔具体 Intent
> 是否可以进入真实执行"。三者必须永久分开。**

------------------------------------------------------------------------

# 2. Core Invariants

必须始终成立：

``` text
Champion
≠ Live Ready

Live Trading Enabled
≠ Live Ready

Exchange Balance
≠ QSP Portfolio

Exchange Base Asset Balance
≠ QSP Position

Account Snapshot
≠ Reconciliation

Reconciliation
≠ Order Submission

Reconciliation
≠ Manual Position Adoption

Reconciliation CONSISTENT
≠ guaranteed exchange availability forever

Live Readiness READY
≠ order guaranteed accepted

Market READY
≠ Account READY

Account READY
≠ Reconciliation CONSISTENT

New BUY blocked
≠ Existing Position abandoned

Exchange fact
> local assumption
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
ExchangeAccountRef
ExchangeAccountBinding
AccountOwnershipMode
ExchangeAccountSnapshot
ExchangeAssetBalance
AccountSnapshot freshness
Account connection/readiness
AccountBaselineSnapshot
ReconciliationRun
ReconciliationTrigger
ReconciliationPhase
ReconciliationFinding
ReconciliationSeverity
ReconciliationResult
QSP-managed order ownership
external activity detection
Order/Fill reconciliation
UNKNOWN order reconciliation
balance adequacy reconciliation
Portfolio vs exchange separation
reconciliation cursor
repair plan / local repair
LiveReadinessSnapshot
LiveReadinessStatus
Live capability flags
LiveTradingControl
Live preflight
startup / reconnect / periodic reconciliation
stale-data handling
entry blocking / exit-only behavior
idempotency
crash recovery
persistence
public APIs
frontend
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

10B 不实现：

``` text
actual Binance order submission
actual Binance cancel order
actual LiveExecutionGateway
Binance user-data WebSocket final implementation
exchange-specific signature algorithm
API-key provisioning UI
secret storage implementation
multi-exchange smart routing
cross-account portfolio netting
margin
futures
leverage
borrowing
short selling
automatic adoption of external trades
automatic liquidation
automatic force-close
automatic Champion promotion
automatic Live enable after promotion
```

这些分别属于后续 Live Execution、security/secret、或未来交易能力。

------------------------------------------------------------------------

# 5. Formal Separation

正式模型：

``` text
Strategy Governance
    Champion

Market Safety
    MarketReadiness

Account Safety
    AccountReadiness
    AccountReconciliation

Operational Control
    LiveTradingControl

Per-Intent Safety
    TradeEligibility

Execution
    LiveExecutionGateway
```

不得合并成：

``` text
if (everythingLooksFine) placeOrder();
```

------------------------------------------------------------------------

# 6. Account Module Responsibility

`account` authoritative 负责：

``` text
exchange account identity
exchange account snapshots
asset balances
account permissions
account connectivity/readiness
reconciliation orchestration
reconciliation findings/results
external activity detection
account-level freshness
```

------------------------------------------------------------------------

# 7. Account Module Does Not Own

`account` 不拥有：

``` text
StrategyVersion
Position
Portfolio
Order
Fill
TradingIntent
ExecutionRequest
PnL
MarketKline
```

------------------------------------------------------------------------

# 8. Portfolio vs Account

沿用正式边界：

``` text
Account
= actual exchange facts

Portfolio
= QSP logical capital / positions / PnL
```

------------------------------------------------------------------------

# 9. Exchange Balance Is Not Portfolio Capital

例如交易所：

``` text
USDT total = 25,000
```

QSP Portfolio：

``` text
initialCapital = 20,000
```

则额外：

``` text
5,000 USDT
```

是：

``` text
unallocated exchange balance
```

不得自动变成：

``` text
QSP availableCapital
```

------------------------------------------------------------------------

# 10. Exchange BTC Is Not QSP Position

交易所账户已有：

``` text
0.1 BTC
```

而 QSP 没有 Position。

禁止自动创建：

``` text
Position(acquiredQuantity = 0.1 BTC)
```

------------------------------------------------------------------------

# 11. QSP Position Is Logical Ownership

只有通过：

``` text
QSP TradingIntent
→ ExecutionRequest
→ Order
→ Fill
→ Position
```

形成的资产数量，才能属于 QSP Position。

------------------------------------------------------------------------

# 12. Account Ownership Mode

建议：

``` text
AccountOwnershipMode
├── DEDICATED_QSP_ACCOUNT
└── SHARED_ACCOUNT
```

------------------------------------------------------------------------

# 13. V1 Ownership Policy

正式 V1 Live 只支持：

``` text
DEDICATED_QSP_ACCOUNT
```

`SHARED_ACCOUNT` 可以保留 enum/schema，但：

``` text
LIVE entry admission = unsupported
```

------------------------------------------------------------------------

# 14. Why Dedicated Account V1

Dedicated account/subaccount 可以显著降低：

``` text
manual order attribution ambiguity
external fill ambiguity
balance drift ambiguity
QSP position vs external holding ambiguity
```

V1 不为共享账户构建复杂资产归属账本。

------------------------------------------------------------------------

# 15. Dedicated Does Not Mean Empty

Dedicated account 可以在启用前拥有：

``` text
quote asset balance
base asset balance
other assets
```

但这些只是 exchange facts。

------------------------------------------------------------------------

# 16. Pre-existing Open Orders

首次 Live preflight 时：

``` text
pre-existing open orders
```

默认是 BLOCKING。

原因：

``` text
它们可能在 QSP 启用后改变账户余额，
但 QSP 没有对应本地 Order 生命周期。
```

------------------------------------------------------------------------

# 17. ExchangeAccountRef

建议：

``` text
ExchangeAccountRef
├── exchange
├── accountKey
└── environment
```

示例：

``` text
BINANCE
primary-spot
PRODUCTION
```

------------------------------------------------------------------------

# 18. No Secret in AccountRef

禁止：

``` text
apiKey
secretKey
privateKey
sessionToken
```

进入 AccountRef。

------------------------------------------------------------------------

# 19. Credential Reference

如需要关联 credential：

``` text
credentialRef
```

只能是 opaque reference。

真正 secret 由：

``` text
secret provider / environment / secure runtime
```

管理。

------------------------------------------------------------------------

# 20. ExchangeAccountBinding

建议：

``` text
ExchangeAccountBinding
├── exchangeAccountRef
├── portfolioId
├── ownershipMode
├── quoteAsset
├── enabledSymbols
├── clientOrderIdNamespace
├── credentialRef
├── active
├── createdAt
└── rowVersion
```

------------------------------------------------------------------------

# 21. One Live Portfolio Per Account V1

V1 正式限制：

``` text
one active Live Portfolio
per ExchangeAccountRef
```

避免两个 Portfolio 同时认为同一份 exchange balance 属于自己。

------------------------------------------------------------------------

# 22. Portfolio Binding Does Not Transfer Balance

绑定：

``` text
ExchangeAccountRef ↔ Portfolio
```

不表示：

``` text
Portfolio.availableCapital = exchange free quote balance
```

------------------------------------------------------------------------

# 23. Initial Capital Validation

首次 Live preflight：

``` text
exchange quote asset available balance
```

必须能够覆盖：

``` text
Portfolio initial/current required quote capital
```

否则不能 READY。

------------------------------------------------------------------------

# 24. ExchangeAccountSnapshot

建议：

``` text
ExchangeAccountSnapshot
├── snapshotId
├── exchangeAccountRef
├── accountType
├── canTrade
├── permissions
├── balances
├── exchangeUpdateTime nullable
├── fetchedAt
├── snapshotRevision
├── snapshotHash
└── source
```

------------------------------------------------------------------------

# 25. ExchangeAssetBalance

建议：

``` text
ExchangeAssetBalance
├── asset
├── free
├── locked
└── total
```

正式：

``` text
total = free + locked
```

------------------------------------------------------------------------

# 26. Financial Types

全部使用：

``` text
BigDecimal
NUMERIC
```

禁止：

``` text
double
float
```

------------------------------------------------------------------------

# 27. Snapshot Immutability

每次成功 fetch 形成新的 immutable：

``` text
ExchangeAccountSnapshot
```

不得原地覆盖历史快照内容。

------------------------------------------------------------------------

# 28. Snapshot Hash

`ExchangeAccountSnapshot.snapshotHash` 至少覆盖：

``` text
exchangeAccountRef
accountType
canTrade
permissions
ordered normalized balances
exchangeUpdateTime if authoritative
source
schemaVersion
```

不覆盖：

``` text
snapshotId
fetchedAt
```

------------------------------------------------------------------------

# 29. Balance Ordering

canonical hash 中 balances 按：

``` text
asset ASC
```

排序。

------------------------------------------------------------------------

# 30. Zero Balances

是否持久化 exchange 返回的 zero balance：

``` text
可配置
```

但 hash canonicalization 必须稳定。

推荐：

``` text
只保留 non-zero + QSP required assets
```

------------------------------------------------------------------------

# 31. Account Connection State

建议：

``` text
UNCONFIGURED
CONNECTING
READY
DEGRADED
DISCONNECTED
AUTH_FAILED
```

------------------------------------------------------------------------

# 32. Account Data Readiness

建议：

``` text
UNKNOWN
INITIALIZING
READY
STALE
INCONSISTENT
```

------------------------------------------------------------------------

# 33. Connection vs Data Readiness

例如：

``` text
REST connectivity READY
```

但最后 AccountSnapshot 已过期：

``` text
AccountDataReadiness = STALE
```

两者不得混为一个 boolean。

------------------------------------------------------------------------

# 34. Account Snapshot Freshness

配置：

``` text
qsp.account.snapshot-max-age
```

超过：

``` text
now - fetchedAt > snapshotMaxAge
```

则：

``` text
AccountDataReadiness = STALE
```

------------------------------------------------------------------------

# 35. Freshness Uses QspClock

所有 freshness：

``` text
QspClock
```

不得直接：

``` java
Instant.now()
```

------------------------------------------------------------------------

# 36. Account Permission

如果交易所明确：

``` text
canTrade = false
```

则：

``` text
new Live entry = blocked
new Live exit = blocked unless exchange semantics later prove otherwise
```

V1 统一视为：

``` text
ACCOUNT_TRADING_NOT_ALLOWED
```

------------------------------------------------------------------------

# 37. Account Baseline

首次启用 Live 前创建 immutable：

``` text
AccountBaselineSnapshot
```

------------------------------------------------------------------------

# 38. AccountBaselineSnapshot

建议：

``` text
AccountBaselineSnapshot
├── baselineId
├── exchangeAccountRef
├── portfolioId
├── accountSnapshotId
├── accountSnapshotHash
├── capturedOpenOrders
├── tradeCursorBySymbol
├── enabledSymbols
├── clientOrderIdNamespace
├── baselineHash
├── capturedAt
└── schemaVersion
```

------------------------------------------------------------------------

# 39. Baseline Purpose

Baseline 用于：

``` text
establish reconciliation starting point
establish external activity detection cursor
record pre-Live account state
```

不是：

``` text
Portfolio initial capital source
```

------------------------------------------------------------------------

# 40. Baseline Open Orders

V1 要求：

``` text
capturedOpenOrders = empty
```

才能通过首次 Live preflight。

------------------------------------------------------------------------

# 41. Pre-existing Holdings

Baseline 可以包含：

``` text
pre-existing BTC
```

这些记录为：

``` text
unallocated exchange asset
```

不是 QSP Position。

------------------------------------------------------------------------

# 42. Client Order Namespace

所有 QSP Live Order 必须使用稳定 namespace：

``` text
QSP-
```

实际格式可包含：

``` text
environment
strategy/portfolio short key
stable order identity
checksum/version
```

------------------------------------------------------------------------

# 43. Namespace Must Be Deterministic

同一 logical Exchange Order retry：

``` text
same clientOrderId
```

沿用 05D idempotency。

------------------------------------------------------------------------

# 44. Namespace Is Ownership Evidence

Exchange order：

``` text
clientOrderId starts with QSP namespace
```

表示：

``` text
它声称由 QSP 创建
```

但仍必须与本地 Order 对账。

------------------------------------------------------------------------

# 45. Namespace Is Not Enough to Auto-Adopt

如果 exchange 存在：

``` text
QSP-prefixed order
```

但本地完全不存在对应 Order：

``` text
ORPHAN_QSP_EXCHANGE_ORDER
```

V1 不自动 adoption。

------------------------------------------------------------------------

# 46. Why No Auto-Adoption

05D 已要求：

``` text
persist local Order + stable clientOrderId
before external side effect
```

因此 orphan QSP order 表示：

``` text
DB loss
manual misuse
bug
environment mismatch
```

必须阻断并人工调查。

------------------------------------------------------------------------

# 47. External Activity

Dedicated account 中，以下属于 external activity：

``` text
non-QSP open order
non-QSP trade after baseline
unknown exchange order changing managed assets
manual asset movement causing managed-asset shortfall
```

------------------------------------------------------------------------

# 48. External Activity Policy

V1：

``` text
external activity detected
→ block new Live BUY
→ mark reconciliation INCONSISTENT
```

------------------------------------------------------------------------

# 49. External Activity Does Not Auto-Create Facts

禁止自动：

``` text
create Position
create QSP Fill
adjust Portfolio realizedPnL
increase Portfolio availableCapital
```

------------------------------------------------------------------------

# 50. Deposit / Withdrawal

Deposit/withdrawal 可能造成 exchange balance 变化。

规则：

``` text
excess balance
→ informational/unallocated

managed requirement shortfall
→ blocking inconsistency
```

------------------------------------------------------------------------

# 51. Excess Is Not Drift Failure By Itself

如果：

``` text
exchange total asset > QSP required asset
```

可记录：

``` text
UNALLOCATED_EXCHANGE_BALANCE
```

但不必阻止 Live。

------------------------------------------------------------------------

# 52. Shortfall Is Blocking

如果：

``` text
exchange total asset < QSP required asset
```

则：

``` text
MANAGED_ASSET_SHORTFALL
```

必须阻止相关真实执行。

------------------------------------------------------------------------

# 53. Reconciliation Definition

Reconciliation 是：

``` text
把 immutable exchange facts
与 immutable/local authoritative QSP facts
进行可审计比较，
并通过受控 Public API 导入遗漏的 exchange Order/Fill updates，
直到能够证明本地状态与交易所事实一致，
或明确得到 blocking inconsistency。
```

------------------------------------------------------------------------

# 54. Reconciliation Is Not Reset

禁止：

``` text
truncate local orders
rebuild portfolio from exchange balances
delete local fills
set all positions from BTC balance
```

------------------------------------------------------------------------

# 55. Exchange Facts Are Authoritative for Execution

对于真实交易：

``` text
exchange order status
exchange executed quantity
exchange fill price
exchange fill fee
exchange fill time
```

优先于本地推测。

------------------------------------------------------------------------

# 56. Local Facts Are Authoritative for QSP Ownership

对于：

``` text
which StrategyVersion owns Position
which Portfolio owns capital
which Position a SELL targets
```

QSP 本地 immutable lineage authoritative。

交易所没有 QSP Position 概念。

------------------------------------------------------------------------

# 57. Reconciliation Trigger

建议：

``` text
STARTUP
BEFORE_LIVE_ENABLE
PERIODIC
ACCOUNT_RECONNECT
PRIVATE_STREAM_RECONNECT
ORDER_AMBIGUITY
BALANCE_DRIFT
FILL_GAP
MANUAL
```

------------------------------------------------------------------------

# 58. Mandatory Startup Reconciliation

应用启动后：

``` text
new Live BUY
```

必须保持 blocked，直到：

``` text
startup reconciliation = CONSISTENT
```

------------------------------------------------------------------------

# 59. Mandatory Reconnect Reconciliation

Account/private execution channel 发生断线并恢复后：

``` text
reconciliation
```

必须在恢复新 BUY 前完成。

------------------------------------------------------------------------

# 60. UNKNOWN Order Triggers Reconciliation

05D：

``` text
Order.status = UNKNOWN
```

必须触发：

``` text
ORDER_AMBIGUITY reconciliation
```

------------------------------------------------------------------------

# 61. Periodic Reconciliation

配置：

``` text
qsp.account.reconciliation-interval
```

定期运行。

------------------------------------------------------------------------

# 62. Reconciliation Freshness

配置：

``` text
qsp.account.reconciliation-max-age
```

即使最近一次结果是 CONSISTENT，超过 max age：

``` text
Live Readiness cannot remain fully READY
```

------------------------------------------------------------------------

# 63. ReconciliationRun

建议：

``` text
ReconciliationRun
├── reconciliationRunId
├── exchangeAccountRef
├── portfolioId
├── trigger
├── status
├── phase
├── startedAt
├── completedAt nullable
├── accountSnapshotId nullable
├── baselineId
├── localStateRevision
├── findingCount
├── blockingFindingCount
├── repairCount
├── resultHash nullable
├── failureCode nullable
├── rowVersion
└── createdAt
```

------------------------------------------------------------------------

# 64. Reconciliation Status

正式：

``` text
CREATED
RUNNING
CONSISTENT
INCONSISTENT
FAILED
```

------------------------------------------------------------------------

# 65. Terminal Status

``` text
CONSISTENT
INCONSISTENT
FAILED
```

是 terminal。

------------------------------------------------------------------------

# 66. No Resume Same Run

crash 后旧 RUNNING 可以：

``` text
mark FAILED/ABANDONED via recovery audit
```

然后创建新的 ReconciliationRun。

不要在同一个 run 中隐藏跨进程时间断层。

------------------------------------------------------------------------

# 67. Reconciliation Phase

建议：

``` text
LOAD_LOCAL_STATE
FETCH_ACCOUNT
FETCH_OPEN_ORDERS
FETCH_RECENT_TRADES
RECONCILE_ORDERS
RECONCILE_FILLS
APPLY_LOCAL_REPAIRS
RECONCILE_BALANCES
VERIFY
FINALIZE
```

------------------------------------------------------------------------

# 68. Reconciliation Is Bounded

每个 run 必须：

``` text
bounded symbols
bounded page size
bounded retry
bounded wall duration
```

不得无限扫描完整交易历史。

------------------------------------------------------------------------

# 69. Reconciliation Cursor

每个：

``` text
exchangeAccountRef + symbol
```

维护：

``` text
ReconciliationCursor
├── lastVerifiedTradeId nullable
├── lastVerifiedTradeTime nullable
├── lastVerifiedOrderUpdateTime nullable
├── cursorRevision
└── updatedAt
```

------------------------------------------------------------------------

# 70. Cursor Advances Only After Verified Run

只有 run：

``` text
CONSISTENT
```

并成功持久化所有 required local repairs 后，才推进 cursor。

------------------------------------------------------------------------

# 71. Failed Run Does Not Skip Facts

`FAILED/INCONSISTENT`：

``` text
不得把 cursor 推过尚未验证的 exchange facts
```

------------------------------------------------------------------------

# 72. Reconciliation Finding

建议：

``` text
ReconciliationFinding
├── findingId
├── reconciliationRunId
├── category
├── severity
├── code
├── symbol nullable
├── asset nullable
├── localRef nullable
├── exchangeRef nullable
├── expectedValue nullable
├── actualValue nullable
├── evidence
├── detectedAt
└── findingHash
```

------------------------------------------------------------------------

# 73. Finding Severity

``` text
INFO
WARNING
BLOCKING
CRITICAL
```

------------------------------------------------------------------------

# 74. Blocking vs Critical

`BLOCKING`：

``` text
不能继续相关 Live operation
但系统事实仍可理解
```

`CRITICAL`：

``` text
ownership/invariant/identity 出现严重矛盾
需要人工调查
```

------------------------------------------------------------------------

# 75. Reconciliation Result

建议：

``` text
ReconciliationResult
├── reconciliationRunId
├── exchangeAccountRef
├── portfolioId
├── status
├── accountSnapshotHash
├── localStateFingerprint
├── findings
├── appliedRepairRefs
├── cursorSnapshot
├── resultHash
├── completedAt
└── schemaVersion
```

------------------------------------------------------------------------

# 76. Result Hash

至少覆盖：

``` text
exchangeAccountRef
portfolioId
trigger
accountSnapshotHash
localStateFingerprint
ordered finding hashes
ordered applied repair refs/hashes
cursor snapshot
status
schemaVersion
```

不覆盖：

``` text
run UUID
startedAt
completedAt
```

------------------------------------------------------------------------

# 77. Local State Fingerprint

用于证明本次 reconciliation 比较的是哪一组本地事实。

至少包含：

``` text
Order revisions
Fill identities
Position revisions
Portfolio revision
CapitalReservation revisions
```

按稳定顺序 canonicalize。

------------------------------------------------------------------------

# 78. No Whole-Database Hash Requirement

V1 不需要 hash 整个数据库。

只 hash：

``` text
当前 account/portfolio/symbol scope
所依赖的 local facts
```

------------------------------------------------------------------------

# 79. Reconciliation Read Set

建议通过 Public Query API 获取：

``` text
non-terminal Live Orders
recent terminal Live Orders since cursor
UNKNOWN Orders
Fill identities for those Orders
active Positions
pending entry/exit Positions
CapitalReservations
Portfolio capital snapshot
```

------------------------------------------------------------------------

# 80. No Cross-Module Repository Access

`account` 禁止访问：

``` text
trading.internal.*
portfolio.internal.*
strategy.internal.*
market.internal.*
```

------------------------------------------------------------------------

# 81. Trading Reconciliation Public API

建议 `trading.api`：

``` text
GetReconciliationTradingSnapshotQuery
GetOrderByClientOrderIdQuery
ApplyExchangeOrderObservationCommand
ApplyExchangeFillObservationCommand
MarkOrderReconciliationRequiredCommand
```

------------------------------------------------------------------------

# 82. Portfolio Reconciliation Public API

建议 `portfolio.api`：

``` text
GetPortfolioReconciliationSnapshotQuery
RebuildPortfolioProjectionFromAuthoritativeFactsCommand
```

注意：

``` text
rebuild projection
```

不是从 exchange balance 重建 Position。

------------------------------------------------------------------------

# 83. Position Reconciliation

Position 变化必须继续由：

``` text
authoritative Fill application
```

驱动。

不得直接：

``` text
set remainingQuantity from account balance
```

------------------------------------------------------------------------

# 84. Fill Repair

如果 exchange 已有 Fill，但本地缺失：

``` text
fetch immutable exchange Fill
→ ApplyExchangeFillObservationCommand
→ normal Fill idempotency
→ normal Position/Portfolio update
```

------------------------------------------------------------------------

# 85. Fill Idempotency

按 05D：

``` text
exchange + exchangeTradeId
```

或等价稳定 identity 唯一。

重复 reconciliation 不产生第二 Fill。

------------------------------------------------------------------------

# 86. Fee Preservation

reconciliation 导入 Fill 时：

``` text
original fee asset
original fee quantity
original exchange fee facts
```

必须保留。

------------------------------------------------------------------------

# 87. Fee Quote Valuation

如原 fee 不是 quote asset：

``` text
feeQuoteValue
```

按 05D 的正式规则处理。

10B 不发明第二套 fee model。

------------------------------------------------------------------------

# 88. Local SUBMITTED, Exchange FILLED

流程：

``` text
local SUBMITTED
exchange FILLED
→ fetch fills
→ import missing fills
→ apply order status
→ local FILLED
```

------------------------------------------------------------------------

# 89. Local PARTIALLY_FILLED, Exchange FILLED

同样：

``` text
import only missing fills
→ local FILLED
```

------------------------------------------------------------------------

# 90. Local SUBMITTED, Exchange CANCELLED

如果 exchange 无 fills：

``` text
apply CANCELLED
→ release remaining reservation through normal trading/portfolio flow
```

------------------------------------------------------------------------

# 91. Partial Fill + Cancel

如果 exchange：

``` text
partial fills + CANCELLED
```

则：

``` text
import fills
→ apply CANCELLED
→ Position remains with actual quantity for BUY
or remaining quantity for SELL
→ release only unused reservation
```

------------------------------------------------------------------------

# 92. Local Terminal Regression

如果本地：

``` text
FILLED
```

exchange observation 却声称：

``` text
NEW
```

不得回退。

记录：

``` text
EXCHANGE_ORDER_STATE_REGRESSION
```

并根据证据分类为：

``` text
BLOCKING/CRITICAL
```

------------------------------------------------------------------------

# 93. Exchange Fill Missing for FILLED

exchange order status：

``` text
FILLED
```

但无法获取完整 Fill 明细：

``` text
ORDER_FILLED_WITH_MISSING_FILL_DETAILS
```

Reconciliation：

``` text
INCONSISTENT
```

不得凭 average price 伪造 Fill。

------------------------------------------------------------------------

# 94. UNKNOWN Order Resolution

Local：

``` text
UNKNOWN
```

Reconciliation 必须优先使用：

``` text
stable clientOrderId
```

查询 exchange。

------------------------------------------------------------------------

# 95. UNKNOWN Found

如果 exchange 找到相同 clientOrderId：

``` text
import authoritative order status/fills
→ resolve UNKNOWN
```

------------------------------------------------------------------------

# 96. UNKNOWN Not Found Once

一次 `not found`：

``` text
不能立即创建新 clientOrderId 重试
```

仍保留：

``` text
UNKNOWN / reconciliation required
```

------------------------------------------------------------------------

# 97. UNKNOWN Confirmation Policy

建议配置：

``` text
qsp.account.unknown-order-confirmation-attempts
qsp.account.unknown-order-confirmation-delay
```

只有满足明确 exchange semantics 的 bounded repeated checks
后，才允许形成：

``` text
UNKNOWN_NOT_FOUND_CONFIRMED
```

------------------------------------------------------------------------

# 98. 10B Does Not Resubmit

即使：

``` text
UNKNOWN_NOT_FOUND_CONFIRMED
```

10B 也不自动：

``` text
submit replacement order
```

是否重试属于后续 execution recovery policy。

------------------------------------------------------------------------

# 99. Exchange QSP Order Missing Locally

发现：

``` text
QSP namespace clientOrderId
```

但：

``` text
local Order absent
```

记录：

``` text
ORPHAN_QSP_EXCHANGE_ORDER
severity = CRITICAL
```

------------------------------------------------------------------------

# 100. No Orphan Auto-Adoption V1

V1 不创建 synthetic：

``` text
Order
Position
TradingIntent
```

来"修好" orphan。

------------------------------------------------------------------------

# 101. External Open Order

Dedicated account 中：

``` text
non-QSP open order
```

记录：

``` text
EXTERNAL_OPEN_ORDER_DETECTED
```

并阻止 new BUY。

------------------------------------------------------------------------

# 102. External Filled Trade

baseline/cursor 后发现：

``` text
trade cannot be correlated to known QSP Order
```

记录：

``` text
EXTERNAL_TRADE_DETECTED
```

------------------------------------------------------------------------

# 103. External Activity Severity

Dedicated account：

``` text
EXTERNAL_OPEN_ORDER_DETECTED = BLOCKING
EXTERNAL_TRADE_DETECTED = CRITICAL
```

推荐默认。

------------------------------------------------------------------------

# 104. Manual Deposit

新增资产而无 trade：

``` text
不自动视为 external trade
```

记录：

``` text
UNALLOCATED_EXCHANGE_BALANCE
```

------------------------------------------------------------------------

# 105. Manual Withdrawal

如果 withdrawal 导致：

``` text
managed asset shortfall
```

记录：

``` text
MANAGED_ASSET_SHORTFALL
severity = CRITICAL
```

------------------------------------------------------------------------

# 106. Managed Asset Requirement

Reconciliation 需要构造：

``` text
ManagedAssetRequirement
├── asset
├── requiredTotal
├── requiredFree nullable
├── sourceBreakdown
└── requirementHash
```

------------------------------------------------------------------------

# 107. Base Asset Requirement

对每个 base asset：

``` text
requiredTotalBase
=
Σ remainingQuantity of active QSP Positions
```

必须正确考虑：

``` text
base-asset entry fee already deducted
partial exits
pending exits
```

------------------------------------------------------------------------

# 108. Pending Sell and Total Balance

pending sell 可能把 base asset 从：

``` text
free → locked
```

因此 reconciliation 的 ownership coverage 优先比较：

``` text
exchange total
```

不是只比较 free。

------------------------------------------------------------------------

# 109. Quote Asset Requirement

V1 对 Portfolio quote asset：

``` text
requiredQuoteCoverage
=
availableCapital + frozenCapital
```

因为：

``` text
positionCapital
```

已经对应持有的 base asset cost basis，不应再要求同额 quote asset。

------------------------------------------------------------------------

# 110. Quote Coverage Is Logical Minimum

如果 exchange quote total：

``` text
> requiredQuoteCoverage
```

差额：

``` text
unallocated
```

不自动加入 Portfolio。

------------------------------------------------------------------------

# 111. Exchange Locked Quote

QSP pending BUY 可能导致 exchange locked quote。

因此 account-level coverage 使用：

``` text
free + locked
```

验证总 coverage。

------------------------------------------------------------------------

# 112. Per-Intent Free Balance

真正提交新的 BUY 时仍必须验证：

``` text
exchange free quote
```

足够。

这是：

``` text
TradeEligibility / execution preflight
```

不是只靠周期 reconciliation。

------------------------------------------------------------------------

# 113. Per-Intent Base Free Balance

提交 SELL 时必须验证：

``` text
exchange free base quantity
```

足够覆盖本次 SELL normalized quantity。

如果被其他 open order 锁定，不得盲目 submit。

------------------------------------------------------------------------

# 114. Reconciliation vs Per-Intent Check

正式：

``` text
Reconciliation
= broad account consistency

Per-Intent Balance Check
= immediate execution safety
```

两者都需要。

------------------------------------------------------------------------

# 115. No Floating Tolerance

managed shortfall 比较使用：

``` text
BigDecimal exact normalized units
```

不得使用：

``` text
0.1% fuzzy tolerance
```

掩盖真实缺口。

------------------------------------------------------------------------

# 116. Dust

如果差异来自 exchange asset precision/dust：

``` text
explicit DustPolicy
```

必须以最小资产单位/规则表达。

不得写：

``` text
if abs(diff) < magicNumber
```

------------------------------------------------------------------------

# 117. Symbol Trading Rules

Account reconciliation 可读取：

``` text
SymbolTradingRules
```

用于：

``` text
asset mapping
quantity precision
dust interpretation
```

但不拥有规则。

------------------------------------------------------------------------

# 118. Balance Shortfall Does Not Auto-Shrink Position

如果：

``` text
QSP remaining BTC = 0.01
exchange BTC total = 0.009
```

禁止：

``` text
Position.remainingQuantity = 0.009
```

必须：

``` text
CRITICAL inconsistency
```

------------------------------------------------------------------------

# 119. Balance Excess Does Not Auto-Grow Position

同理：

``` text
exchange BTC = 0.02
QSP remaining BTC = 0.01
```

额外 0.01 不属于 Position。

------------------------------------------------------------------------

# 120. Reconciliation Repair Definition

`repair` 只允许：

``` text
导入 authoritative exchange order observation
导入 authoritative exchange Fill
应用正常 Order lifecycle transition
通过正常 Fill pipeline 更新 Position/Portfolio
释放由已确认 terminal order 产生的剩余 reservation
重建可再生 projection/cache
```

------------------------------------------------------------------------

# 121. Forbidden Repair

禁止：

``` text
invent Fill
edit Fill
delete Fill
change fee
change Position owner
change StrategyVersion
set Portfolio = exchange balance
create Position from external holding
silently ignore orphan order
```

------------------------------------------------------------------------

# 122. Repair Plan

建议：

``` text
ReconciliationRepairPlan
├── runId
├── orderedActions
├── planHash
└── createdAt
```

------------------------------------------------------------------------

# 123. Repair Action

建议：

``` text
IMPORT_ORDER_OBSERVATION
IMPORT_FILL
APPLY_TERMINAL_ORDER_STATE
RELEASE_CONFIRMED_UNUSED_RESERVATION
REBUILD_DERIVED_PROJECTION
```

------------------------------------------------------------------------

# 124. Repair Idempotency

每个 action 必须有：

``` text
repairKey
```

重复执行得到同一 logical result。

------------------------------------------------------------------------

# 125. Reconciliation Transaction Scope

不得把整个 reconciliation：

``` text
fetch exchange
+ scan DB
+ apply all repairs
```

放在一个长事务。

------------------------------------------------------------------------

# 126. Network Outside DB Transaction

流程：

``` text
load local snapshot
→ commit/read boundary
→ fetch exchange facts
→ calculate comparison
→ apply small idempotent repairs in bounded transactions
→ re-read authoritative local facts
→ verify
→ finalize result
```

------------------------------------------------------------------------

# 127. Exchange Fact Snapshot

一个 run 应保存它实际使用的 exchange observations：

``` text
account snapshot
open-order snapshot refs
trade observation refs
specific order query refs
```

便于审计。

------------------------------------------------------------------------

# 128. Changing Exchange During Run

真实交易所会继续变化。

V1 consistency 语义：

``` text
consistent as of the run's captured observation boundary
```

而不是声称账户永久静止。

------------------------------------------------------------------------

# 129. Observation Boundary

建议：

``` text
observationStartedAt
observationCompletedAt
```

以及 exchange cursor/IDs。

如果变化过快导致无法得到一致 cut：

``` text
RECONCILIATION_OBSERVATION_UNSTABLE
```

------------------------------------------------------------------------

# 130. New BUY During Reconciliation

05C 正式规则：

``` text
Reconciliation RUNNING
→ block new Live BUY
```

reason：

``` text
RECONCILIATION_IN_PROGRESS
```

------------------------------------------------------------------------

# 131. Exit During Reconciliation

不能简单：

``` text
block all SELL
```

因为退出是风险降低动作。

------------------------------------------------------------------------

# 132. Exit Safety

Reconciliation RUNNING/DEGRADED 时，SELL 可继续的最低条件：

``` text
target Position authoritative and sellable
no ambiguity on that Position's pending exit
fresh enough account snapshot
exchange base free balance sufficient
account trading permission true
execution channel available
symbol rules ready
no CRITICAL finding affecting target asset/order lineage
```

------------------------------------------------------------------------

# 133. Exit-Only Capability

Live Readiness 必须显式提供：

``` text
allowNewEntry
allowRiskReducingExit
```

而不是单 boolean。

------------------------------------------------------------------------

# 134. LiveReadinessStatus

建议：

``` text
READY
DEGRADED
NOT_READY
```

------------------------------------------------------------------------

# 135. READY

表示：

``` text
full required prerequisites satisfied
allowNewEntry = true
allowRiskReducingExit = true
```

------------------------------------------------------------------------

# 136. DEGRADED

表示：

``` text
new entry not safe
但满足条件的 risk-reducing exit 仍可能安全
```

通常：

``` text
allowNewEntry = false
allowRiskReducingExit = true
```

------------------------------------------------------------------------

# 137. NOT_READY

表示：

``` text
不能证明真实执行安全
```

通常：

``` text
allowNewEntry = false
allowRiskReducingExit = false
```

但最终 SELL 仍由具体 TradeEligibility 根据最新 facts 判断，不把 snapshot
当永恒事实。

------------------------------------------------------------------------

# 138. LiveReadinessSnapshot

建议：

``` text
LiveReadinessSnapshot
├── readinessSnapshotId
├── exchangeAccountRef
├── portfolioId
├── strategyId nullable
├── championVersionId nullable
├── championRevision
├── marketReadiness
├── accountConnectionState
├── accountDataReadiness
├── accountSnapshotId nullable
├── reconciliationRunId nullable
├── reconciliationStatus
├── reconciliationAge
├── symbolRulesReadiness
├── executionChannelReadiness
├── liveTradingControlMode
├── allowNewEntry
├── allowRiskReducingExit
├── status
├── reasonCodes
├── evaluatedAt
├── validUntil
├── snapshotHash
└── schemaVersion
```

------------------------------------------------------------------------

# 139. Strategy Scope

如果一个 Live Portfolio 只运行一个 Strategy，snapshot 可绑定：

``` text
strategyId
championVersionId
```

未来多 Strategy 时可拆成：

``` text
account readiness
+ strategy readiness
```

V1 保持接口可扩展。

------------------------------------------------------------------------

# 140. Champion Requirement

new Live entry 需要：

``` text
current Champion exists
```

且 target evaluation 使用该 Champion。

------------------------------------------------------------------------

# 141. No Champion

如果：

``` text
championVersionId = null
```

则：

``` text
allowNewEntry = false
```

------------------------------------------------------------------------

# 142. Old Position Exit Without Current Champion

即使 Strategy 当前没有 Champion，只要存在旧 Position：

``` text
risk-reducing exit
```

仍应允许按 originating StrategyVersion 管理。

------------------------------------------------------------------------

# 143. Market Readiness Input

来自 03E：

``` text
UNKNOWN
HEALTHY
STALE
GAP_DETECTED
RECOVERING
INCONSISTENT
```

new Live BUY 只在满足正式 Market READY/HEALTHY 语义时允许。

------------------------------------------------------------------------

# 144. Market Degradation and Exit

市场数据不完整时：

``` text
Strategy-generated new SELL signal
```

是否可信需由 Strategy/TradeEligibility 判断。

但已经明确需要执行的风险降低 exit，不应仅因 new BUY readiness
规则被一刀切阻止。

------------------------------------------------------------------------

# 145. Symbol Rules Readiness

如果：

``` text
SymbolTradingRules unavailable/stale
```

则：

``` text
allowNewEntry = false
```

且任何需要 quantity normalization 的新 execution 都不能盲目提交。

------------------------------------------------------------------------

# 146. Execution Channel Readiness

10B 定义 exchange-neutral：

``` text
ExecutionChannelReadiness
├── status
├── lastSuccessfulPrivateCallAt nullable
├── lastFailureAt nullable
├── reasonCodes
└── observedAt
```

------------------------------------------------------------------------

# 147. Execution Channel Implementation

真正 Binance private execution readiness：

``` text
由后续 LiveExecutionGateway spec 实现
```

10B 只定义输入契约。

------------------------------------------------------------------------

# 148. Execution Channel Status

建议：

``` text
NOT_CONFIGURED
READY
DEGRADED
UNAVAILABLE
AUTH_FAILED
```

------------------------------------------------------------------------

# 149. Live Trading Control

沿用：

``` text
LIVE_TRADING_ENABLED=false
```

默认安全原则。

10B 正式细化为：

``` text
LiveTradingControlMode
├── DISABLED
├── EXIT_ONLY
└── ENABLED
```

------------------------------------------------------------------------

# 150. Backward Compatibility

有效：

``` text
LIVE_TRADING_ENABLED=false
```

等价于：

``` text
global capability disabled
```

无论 DB control mode 是什么，都不能 new Live BUY。

------------------------------------------------------------------------

# 151. Global Capability Flag

配置：

``` text
qsp.live-trading.enabled=false
```

默认 false。

------------------------------------------------------------------------

# 152. Operational Control

数据库保存：

``` text
LiveTradingControl
├── exchangeAccountRef
├── mode
├── controlRevision
├── changedBy
├── changedAt
├── reasonCode
└── rowVersion
```

------------------------------------------------------------------------

# 153. Effective Live Control

正式：

``` text
if qsp.live-trading.enabled == false:
    effectiveMode = DISABLED
else:
    effectiveMode = persisted control mode
```

------------------------------------------------------------------------

# 154. Default Persisted Mode

首次创建：

``` text
DISABLED
```

------------------------------------------------------------------------

# 155. ENABLED Meaning

`ENABLED` 只表示：

``` text
operator allows system to attempt Live trading
```

仍不表示：

``` text
Readiness READY
```

------------------------------------------------------------------------

# 156. EXIT_ONLY Meaning

``` text
new OPEN_POSITION blocked
risk-reducing CLOSE_POSITION may proceed
```

------------------------------------------------------------------------

# 157. DISABLED Meaning

默认：

``` text
new OPEN_POSITION blocked
```

对 existing Position exit 的策略需要明确。

V1 推荐：

``` text
DISABLED = block all automatic Live execution
EXIT_ONLY = allow managed exits
```

因此需要退出时不要把 kill switch 设成 DISABLED，而应设成 EXIT_ONLY。

------------------------------------------------------------------------

# 158. Emergency Semantics

UI 必须清楚区分：

``` text
DISABLED
EXIT_ONLY
ENABLED
```

避免"关闭 Live"同时意外阻止所有退出。

------------------------------------------------------------------------

# 159. Human Control

切换：

``` text
DISABLED → ENABLED
DISABLED → EXIT_ONLY
EXIT_ONLY → ENABLED
ENABLED → EXIT_ONLY
ENABLED → DISABLED
```

必须记录 actor/reason。

------------------------------------------------------------------------

# 160. No AI Enable

AI 不能：

``` text
set ENABLED
```

------------------------------------------------------------------------

# 161. No Champion Auto-Enable

`ChampionPromotedEvent` 不能：

``` text
set ENABLED
```

------------------------------------------------------------------------

# 162. Enable Preflight

`DISABLED/EXIT_ONLY → ENABLED` 前必须运行：

``` text
LivePreflightEvaluation
```

------------------------------------------------------------------------

# 163. LivePreflightEvaluation

建议：

``` text
LivePreflightEvaluation
├── preflightId
├── exchangeAccountRef
├── portfolioId
├── championVersionId
├── championRevision
├── accountSnapshotId
├── reconciliationRunId
├── marketReadinessRevision
├── symbolRulesRevision
├── executionChannelObservation
├── checks
├── status
├── reasonCodes
├── evaluatedAt
├── validUntil
└── preflightHash
```

------------------------------------------------------------------------

# 164. Preflight Status

``` text
PASS
FAIL
INDETERMINATE
```

------------------------------------------------------------------------

# 165. Enable Requires PASS

只有：

``` text
preflight.status = PASS
```

且仍未过期，才能：

``` text
mode = ENABLED
```

------------------------------------------------------------------------

# 166. Enable Does Not Freeze Readiness

启用后如果：

``` text
market becomes stale
account disconnects
reconciliation expires
```

TradeEligibility 必须立即按最新 readiness 阻止新 BUY。

------------------------------------------------------------------------

# 167. Automatic Downgrade of Readiness

环境变差：

``` text
LiveReadiness READY → DEGRADED/NOT_READY
```

可以自动发生。

------------------------------------------------------------------------

# 168. Do Not Silently Change Human Control

环境变差不必自动修改：

``` text
LiveTradingControl.mode
```

因为：

``` text
control = operator intent
readiness = current facts
```

两者分开审计。

------------------------------------------------------------------------

# 169. Effective New Entry Rule

正式：

``` text
New Live OPEN_POSITION eligible only if:

global live capability enabled
AND control mode = ENABLED
AND LiveReadiness.allowNewEntry = true
AND current TradeEligibility passes
```

------------------------------------------------------------------------

# 170. Effective Exit Rule

正式：

``` text
Live CLOSE_POSITION may proceed only if:

global live capability enabled
AND control mode IN (ENABLED, EXIT_ONLY)
AND LiveReadiness / per-intent exit safety allows it
AND target Position is sellable
AND execution-specific checks pass
```

------------------------------------------------------------------------

# 171. TradeEligibility Integration

05C 的 reason codes 继续使用，并新增 account-specific codes。

`TradeEligibilityService` 不直接调用 Binance。

它读取：

``` text
LiveReadiness Public API
Account Public API
ExecutionChannel readiness
```

------------------------------------------------------------------------

# 172. Readiness Is Snapshot, Not Lock

即使：

``` text
LiveReadinessSnapshot = READY
```

也不能跳过 execution-time recheck。

------------------------------------------------------------------------

# 173. TOCTOU

正式承认：

``` text
readiness evaluation
→ milliseconds later
→ exchange state may change
```

因此 10C 必须在实际 submit 前做必要 immediate checks。

------------------------------------------------------------------------

# 174. Live Readiness Reason Codes

建议：

``` text
LIVE_READY
LIVE_GLOBAL_CAPABILITY_DISABLED
LIVE_CONTROL_DISABLED
LIVE_CONTROL_EXIT_ONLY
LIVE_CHAMPION_NOT_AVAILABLE
LIVE_MARKET_NOT_READY
LIVE_ACCOUNT_UNCONFIGURED
LIVE_ACCOUNT_CONNECTING
LIVE_ACCOUNT_DISCONNECTED
LIVE_ACCOUNT_AUTH_FAILED
LIVE_ACCOUNT_SNAPSHOT_MISSING
LIVE_ACCOUNT_SNAPSHOT_STALE
LIVE_ACCOUNT_TRADING_NOT_ALLOWED
LIVE_RECONCILIATION_NOT_STARTED
LIVE_RECONCILIATION_IN_PROGRESS
LIVE_RECONCILIATION_STALE
LIVE_RECONCILIATION_INCONSISTENT
LIVE_RECONCILIATION_FAILED
LIVE_SYMBOL_RULES_NOT_READY
LIVE_EXECUTION_CHANNEL_NOT_CONFIGURED
LIVE_EXECUTION_CHANNEL_DEGRADED
LIVE_EXECUTION_CHANNEL_UNAVAILABLE
LIVE_EXECUTION_AUTH_FAILED
LIVE_MANAGED_ASSET_SHORTFALL
LIVE_EXTERNAL_ACTIVITY_DETECTED
LIVE_ORPHAN_EXCHANGE_ORDER
LIVE_UNKNOWN_ORDER_UNRESOLVED
```

------------------------------------------------------------------------

# 175. Reconciliation Finding Codes

建议：

``` text
ACCOUNT_SNAPSHOT_FETCH_FAILED
ACCOUNT_PERMISSION_DENIED
ACCOUNT_SNAPSHOT_STALE
PREEXISTING_OPEN_ORDER
EXTERNAL_OPEN_ORDER_DETECTED
EXTERNAL_TRADE_DETECTED
ORPHAN_QSP_EXCHANGE_ORDER
LOCAL_ORDER_MISSING_ON_EXCHANGE
UNKNOWN_ORDER_FOUND
UNKNOWN_ORDER_NOT_FOUND
UNKNOWN_ORDER_NOT_FOUND_CONFIRMED
ORDER_STATUS_MISMATCH
EXCHANGE_ORDER_STATE_REGRESSION
ORDER_FILLED_WITH_MISSING_FILL_DETAILS
MISSING_LOCAL_FILL
DUPLICATE_EXCHANGE_FILL
FILL_FEE_MISMATCH
MANAGED_ASSET_SHORTFALL
UNALLOCATED_EXCHANGE_BALANCE
PORTFOLIO_QUOTE_COVERAGE_SHORTFALL
POSITION_BASE_COVERAGE_SHORTFALL
RECONCILIATION_CURSOR_INVALID
RECONCILIATION_OBSERVATION_UNSTABLE
LOCAL_STATE_CHANGED_DURING_VERIFY
SYMBOL_RULES_UNAVAILABLE
```

------------------------------------------------------------------------

# 176. Account Reason Codes

建议：

``` text
ACCOUNT_READY
ACCOUNT_NOT_CONFIGURED
ACCOUNT_AUTH_FAILED
ACCOUNT_CONNECTION_UNAVAILABLE
ACCOUNT_DATA_NOT_READY
ACCOUNT_DATA_STALE
ACCOUNT_TRADING_NOT_ALLOWED
ACCOUNT_OWNERSHIP_MODE_UNSUPPORTED
ACCOUNT_PORTFOLIO_BINDING_CONFLICT
ACCOUNT_BASELINE_REQUIRED
ACCOUNT_BASELINE_INVALID
```

------------------------------------------------------------------------

# 177. Readiness Evaluation Determinism

给定冻结：

``` text
MarketReadinessSnapshot
AccountReadinessSnapshot
ReconciliationResult
ChampionSnapshot
SymbolRulesSnapshot
ExecutionChannelReadiness
LiveTradingControl
QspClock instant
```

必须得到相同：

``` text
status
capabilities
reasonCodes
snapshotHash
```

------------------------------------------------------------------------

# 178. Readiness Snapshot Hash

至少覆盖：

``` text
all source identity/revisions/hashes
effective control
allowNewEntry
allowRiskReducingExit
status
ordered reasonCodes
validUntil
schemaVersion
```

------------------------------------------------------------------------

# 179. evaluatedAt and Hash

如果 freshness calculation 依赖 evaluation time：

``` text
evaluationTime
```

必须作为语义 input canonicalized。

随机 UUID 不进入 hash。

------------------------------------------------------------------------

# 180. validUntil

可由最早 expiry 计算：

``` text
min(
  accountSnapshot expiry,
  reconciliation expiry,
  market readiness expiry if defined,
  execution channel expiry if defined,
  preflight/control constraints
)
```

------------------------------------------------------------------------

# 181. Readiness Re-evaluation Triggers

至少：

``` text
Market readiness changed
Account snapshot updated
Account connection changed
Reconciliation started/completed
Champion changed
Symbol rules changed
Execution channel changed
Live control changed
timer freshness expiry
```

------------------------------------------------------------------------

# 182. Timer Expiry

即使没有 event：

``` text
snapshotMaxAge
reconciliationMaxAge
```

到期也必须让 readiness 失效。

可用：

``` text
scheduled freshness evaluation
```

但不得依赖 UI 访问才更新。

------------------------------------------------------------------------

# 183. Startup State

应用启动默认：

``` text
AccountDataReadiness = INITIALIZING
Reconciliation = NOT_STARTED semantic
LiveReadiness = NOT_READY
LiveTradingControl effective = DISABLED unless explicitly configured and persisted
```

即使上次 shutdown 前是 READY，也不能直接复用为 READY。

------------------------------------------------------------------------

# 184. Persisted ENABLED After Restart

如果 persisted control：

``` text
ENABLED
```

应用重启后 operator intent 可仍是 ENABLED。

但：

``` text
LiveReadiness remains NOT_READY
```

直到 startup reconciliation 成功。

------------------------------------------------------------------------

# 185. Safer Optional Policy

生产环境可配置：

``` text
qsp.live-trading.reset-control-on-startup=true
```

启动时将 operational control 置：

``` text
DISABLED
```

推荐默认：

``` text
true
```

------------------------------------------------------------------------

# 186. Control Reset Audit

自动 startup reset 必须记录：

``` text
SYSTEM actor
STARTUP_SAFETY_RESET
```

这不是 auto-enable，因此允许 SYSTEM。

------------------------------------------------------------------------

# 187. Account Gateway Port

建议：

``` java
public interface ExchangeAccountGateway {

    ExchangeAccountSnapshot fetchAccountSnapshot(
        ExchangeAccountRef accountRef
    );

    ExchangeOpenOrdersSnapshot fetchOpenOrders(
        ExchangeAccountRef accountRef,
        Set<Symbol> symbols
    );

    ExchangeOrderObservation findOrderByClientOrderId(
        ExchangeAccountRef accountRef,
        Symbol symbol,
        String clientOrderId
    );

    ExchangeTradePage fetchTrades(
        ExchangeAccountRef accountRef,
        Symbol symbol,
        ReconciliationCursor cursor,
        int limit
    );
}
```

------------------------------------------------------------------------

# 188. Gateway Is Exchange-Neutral

`account` domain/application 不出现：

``` text
BinanceAccountResponse
BinanceOrderDto
BinanceTradeDto
```

------------------------------------------------------------------------

# 189. Binance Adapter Later

后续实现：

``` text
BinanceExchangeAccountGateway
```

负责：

``` text
DTO mapping
signature/auth
rate limits
exchange error mapping
```

------------------------------------------------------------------------

# 190. Gateway Read Only in 10B

10B 的 `ExchangeAccountGateway` 只允许：

``` text
read/query
```

不提供：

``` text
placeOrder
cancelOrder
withdraw
transfer
```

------------------------------------------------------------------------

# 191. Rate Limits

Reconciliation orchestrator 必须支持：

``` text
bounded concurrency
paging
backoff
rate-limit response
```

但不允许无限 retry。

------------------------------------------------------------------------

# 192. Retry Policy

read-only transient query 可：

``` text
bounded retry
```

例如：

``` text
timeout
5xx
temporary rate limit
```

------------------------------------------------------------------------

# 193. Auth Failure

以下不 retry storm：

``` text
invalid API key
signature rejected
permission denied
```

直接：

``` text
AUTH_FAILED
LiveReadiness NOT_READY
```

------------------------------------------------------------------------

# 194. Reconciliation Concurrency

同一个：

``` text
ExchangeAccountRef
```

最多一个 active ReconciliationRun。

------------------------------------------------------------------------

# 195. Different Accounts

不同 account 可并行 reconciliation。

------------------------------------------------------------------------

# 196. Reconciliation Lock

推荐 DB advisory/row lock 或 active-run partial unique constraint。

不要只用：

``` java
synchronized
```

------------------------------------------------------------------------

# 197. Duplicate Trigger

如果 PERIODIC 与 MANUAL 同时触发：

``` text
reuse/return active run identity
or reject with RECONCILIATION_ALREADY_RUNNING
```

不得创建两个并发 run。

------------------------------------------------------------------------

# 198. Crash Recovery

启动时发现：

``` text
RUNNING reconciliation
```

但 owner process 已不存在：

``` text
mark previous run FAILED with RECONCILIATION_INTERRUPTED
→ start fresh STARTUP run
```

------------------------------------------------------------------------

# 199. Local State Changed During Run

如果 compare 后、本地 verify 前发生合法 Fill：

``` text
localStateFingerprint changed
```

不要把旧 comparison 标为 CONSISTENT。

------------------------------------------------------------------------

# 200. Verify Retry

可进行 bounded：

``` text
re-read → re-compare
```

如果持续变化：

``` text
RECONCILIATION_OBSERVATION_UNSTABLE
```

------------------------------------------------------------------------

# 201. Reconciliation and New BUY Race

开始 reconciliation 时：

``` text
publish/account state = RUNNING
```

必须在新 BUY admission 能看到该状态后，再进行后续扫描。

------------------------------------------------------------------------

# 202. Existing Execution Race

已经提交 exchange 的 Order 可以在 reconciliation 中继续成交。

因此 reconciliation 必须容忍：

``` text
new Fill arrives while run active
```

并通过 verify phase 检测。

------------------------------------------------------------------------

# 203. Reconciliation Does Not Pause Exchange

它只能：

``` text
block new QSP admissions
```

不能冻结真实交易所。

------------------------------------------------------------------------

# 204. Account Private Stream

未来 private user stream 可提供：

``` text
order updates
fill updates
balance updates
```

但：

``` text
stream event ≠ reconciliation
```

------------------------------------------------------------------------

# 205. REST Reconciliation Remains Required

即使 private stream 健康：

``` text
startup
reconnect
periodic
ambiguity
```

仍使用 authoritative REST/query reconciliation。

------------------------------------------------------------------------

# 206. Stream Gap

如果检测：

``` text
private stream disconnect/gap
```

则：

``` text
new BUY blocked
→ reconnect
→ reconciliation
→ restore readiness
```

------------------------------------------------------------------------

# 207. Persistence Tables

建议：

``` text
exchange_account_binding
exchange_account_snapshot
exchange_asset_balance_snapshot
account_baseline_snapshot
account_reconciliation_run
account_reconciliation_finding
account_reconciliation_repair
account_reconciliation_cursor
live_readiness_snapshot
live_trading_control
live_preflight_evaluation
```

------------------------------------------------------------------------

# 208. exchange_account_binding

建议字段：

``` text
account_key VARCHAR
exchange VARCHAR
environment VARCHAR
portfolio_id UUID
ownership_mode VARCHAR
quote_asset VARCHAR
enabled_symbols_json JSONB
client_order_namespace VARCHAR
credential_ref VARCHAR
active BOOLEAN
row_version BIGINT
created_at TIMESTAMPTZ
updated_at TIMESTAMPTZ
```

唯一：

``` text
(exchange, environment, account_key)
```

------------------------------------------------------------------------

# 209. One Active Portfolio Constraint

应用 + DB 保证同一 account：

``` text
at most one active Live portfolio binding
```

------------------------------------------------------------------------

# 210. exchange_account_snapshot

建议：

``` text
id UUID PRIMARY KEY
account_binding_id UUID NOT NULL
account_type VARCHAR NOT NULL
can_trade BOOLEAN NOT NULL
permissions_json JSONB NOT NULL
exchange_update_time TIMESTAMPTZ NULL
fetched_at TIMESTAMPTZ NOT NULL
snapshot_revision BIGINT NOT NULL
snapshot_hash VARCHAR NOT NULL
source VARCHAR NOT NULL
UNIQUE(account_binding_id, snapshot_revision)
UNIQUE(snapshot_hash)
```

------------------------------------------------------------------------

# 211. exchange_asset_balance_snapshot

建议：

``` text
account_snapshot_id UUID NOT NULL
asset VARCHAR NOT NULL
free NUMERIC NOT NULL
locked NUMERIC NOT NULL
total NUMERIC NOT NULL
PRIMARY KEY(account_snapshot_id, asset)
```

------------------------------------------------------------------------

# 212. account_reconciliation_run

按 63 节持久化。

active run 可用 partial unique index：

``` text
WHERE status IN ('CREATED','RUNNING')
```

------------------------------------------------------------------------

# 213. account_reconciliation_finding

建议：

``` text
id UUID PRIMARY KEY
reconciliation_run_id UUID NOT NULL
category VARCHAR NOT NULL
severity VARCHAR NOT NULL
code VARCHAR NOT NULL
symbol VARCHAR NULL
asset VARCHAR NULL
local_ref VARCHAR NULL
exchange_ref VARCHAR NULL
expected_value JSONB NULL
actual_value JSONB NULL
evidence_json JSONB NOT NULL
detected_at TIMESTAMPTZ NOT NULL
finding_hash VARCHAR NOT NULL
```

------------------------------------------------------------------------

# 214. account_reconciliation_repair

建议：

``` text
id UUID PRIMARY KEY
reconciliation_run_id UUID NOT NULL
repair_key VARCHAR NOT NULL
repair_type VARCHAR NOT NULL
target_ref VARCHAR NOT NULL
source_observation_hash VARCHAR NOT NULL
status VARCHAR NOT NULL
result_ref VARCHAR NULL
applied_at TIMESTAMPTZ NULL
UNIQUE(repair_key)
```

------------------------------------------------------------------------

# 215. account_reconciliation_cursor

唯一：

``` text
account_binding_id + symbol
```

字段：

``` text
last_verified_trade_id
last_verified_trade_time
last_verified_order_update_time
cursor_revision
updated_at
```

------------------------------------------------------------------------

# 216. live_readiness_snapshot

建议持久化：

``` text
id
account_binding_id
portfolio_id
strategy_id nullable
champion_version_id nullable
champion_revision
source_refs_json
status
allow_new_entry
allow_risk_reducing_exit
reason_codes_json
evaluated_at
valid_until
snapshot_hash
schema_version
```

------------------------------------------------------------------------

# 217. Readiness History

保留有限审计历史。

可以有 retention policy，但：

``` text
被 TradingIntent/ExecutionRequest 引用的 readiness snapshot
不得删除
```

------------------------------------------------------------------------

# 218. live_trading_control

建议：

``` text
account_binding_id PRIMARY KEY
mode VARCHAR NOT NULL
control_revision BIGINT NOT NULL
changed_by VARCHAR NOT NULL
changed_at TIMESTAMPTZ NOT NULL
reason_code VARCHAR NOT NULL
row_version BIGINT NOT NULL
```

------------------------------------------------------------------------

# 219. Control History

建议 append-only：

``` text
live_trading_control_history
```

记录每次 mode change。

------------------------------------------------------------------------

# 220. live_preflight_evaluation

保存：

``` text
source revisions/hashes
checks
status
reasonCodes
evaluatedAt
validUntil
preflightHash
```

------------------------------------------------------------------------

# 221. No Secret Persistence

以上任何表不得保存：

``` text
apiSecret
raw private key
auth token
signed request payload with reusable credential
```

------------------------------------------------------------------------

# 222. Public Account API

建议：

``` text
GetExchangeAccountBindingQuery
GetLatestAccountSnapshotQuery
GetAccountReadinessQuery
StartAccountReconciliationCommand
GetReconciliationRunQuery
ListReconciliationFindingsQuery
GetLatestConsistentReconciliationQuery
GetManagedAssetCoverageQuery
CreateAccountBaselineCommand
```

------------------------------------------------------------------------

# 223. Public Live Readiness API

建议：

``` text
EvaluateLiveReadinessCommand
GetCurrentLiveReadinessQuery
GetLiveTradingControlQuery
SetLiveTradingControlCommand
RunLivePreflightCommand
```

------------------------------------------------------------------------

# 224. Reconciliation Service

建议：

``` text
AccountReconciliationService
AccountSnapshotService
ExchangeFactCollector
OrderReconciliationService
FillReconciliationService
BalanceReconciliationService
ExternalActivityDetector
ReconciliationRepairService
ReconciliationVerifier
```

------------------------------------------------------------------------

# 225. Readiness Services

建议：

``` text
LiveReadinessEvaluator
LiveReadinessProjectionService
LivePreflightService
LiveTradingControlService
```

------------------------------------------------------------------------

# 226. Pure Evaluator

`LiveReadinessEvaluator` 不直接访问：

``` text
DB
Redis
Binance
clock
```

Application 先构造 input。

------------------------------------------------------------------------

# 227. Readiness Input

建议：

``` text
LiveReadinessInput
├── evaluationTime
├── marketSnapshot
├── championSnapshot
├── accountConnectionSnapshot
├── accountSnapshot
├── reconciliationSnapshot
├── managedAssetCoverage
├── symbolRulesSnapshot
├── executionChannelSnapshot
├── liveTradingControl
└── configuration
```

------------------------------------------------------------------------

# 228. Application Events

建议：

``` text
ExchangeAccountSnapshotUpdatedEvent
AccountReconciliationStartedEvent
AccountReconciliationCompletedEvent
AccountReconciliationFailedEvent
AccountInconsistencyDetectedEvent
LiveReadinessChangedEvent
LiveTradingControlChangedEvent
LivePreflightCompletedEvent
```

------------------------------------------------------------------------

# 229. Event Minimalism

不要在 event 中塞：

``` text
all balances
all orders
all fills
all findings
```

只传：

``` text
identity
status
hash
reason summary
```

------------------------------------------------------------------------

# 230. Readiness Event Dedup

只有 semantic readiness 变化时：

``` text
READY → DEGRADED
DEGRADED → READY
...
```

才需要主要 `LiveReadinessChangedEvent`。

周期性相同 snapshot 不应造成 event storm。

------------------------------------------------------------------------

# 231. SSE

前端可投影：

``` text
AccountReadinessUpdated
ReconciliationUpdated
LiveReadinessUpdated
LiveTradingControlUpdated
```

------------------------------------------------------------------------

# 232. Frontend --- System Status

展示：

``` text
Market
Account Connection
Account Snapshot Age
Last Reconciliation
Reconciliation Age
Reconciliation Findings
Champion
Symbol Rules
Execution Channel
Live Control
Effective Live Readiness
```

------------------------------------------------------------------------

# 233. Frontend --- Account

展示：

``` text
exchange balances
QSP managed requirements
unallocated balances
shortfalls
account permission
baseline
cursor status
```

必须明确标签：

``` text
Exchange Balance
QSP Managed Requirement
QSP Portfolio Capital
```

不得混淆。

------------------------------------------------------------------------

# 234. Frontend --- Reconciliation

展示：

``` text
run id
trigger
status
phase
start/end
findings by severity
repairs
source snapshots
result hash
```

------------------------------------------------------------------------

# 235. Frontend --- External Activity

发现：

``` text
external order/trade
or orphan QSP order
```

必须高可见展示。

不能只写日志。

------------------------------------------------------------------------

# 236. Frontend --- Live Control

控制必须显示：

``` text
Global Capability
Operational Mode
Effective Readiness
```

------------------------------------------------------------------------

# 237. Frontend --- Enable Confirmation

从：

``` text
DISABLED/EXIT_ONLY → ENABLED
```

必须显示：

``` text
current Champion
account
portfolio
latest reconciliation
account snapshot age
market readiness
execution channel
preflight status
```

------------------------------------------------------------------------

# 238. Frontend --- EXIT_ONLY

必须明确：

``` text
New entries are blocked.
Eligible risk-reducing exits may continue.
```

------------------------------------------------------------------------

# 239. Frontend --- DISABLED

必须明确：

``` text
Automatic Live execution is blocked,
including automatic exits.
```

避免用户误以为只是停止买入。

------------------------------------------------------------------------

# 240. No Balance Editing UI

V1 不提供：

``` text
edit exchange balance
edit Position quantity
edit Fill fee
edit Portfolio to match exchange
```

------------------------------------------------------------------------

# 241. Observability Metrics

建议：

``` text
qsp_account_snapshot_fetch_total{result}
qsp_account_snapshot_age_seconds
qsp_account_reconciliation_total{result,trigger}
qsp_account_reconciliation_duration_seconds
qsp_account_reconciliation_findings_total{severity,code}
qsp_account_reconciliation_repairs_total{type,result}
qsp_live_readiness_total{status}
qsp_live_readiness_state
qsp_live_control_changes_total{mode}
qsp_live_preflight_total{status}
qsp_external_activity_detected_total{type}
qsp_unknown_orders_total{state}
```

------------------------------------------------------------------------

# 242. No High-Cardinality Metric Tags

禁止：

``` text
accountKey
portfolioId
strategyId
orderId
positionId
clientOrderId
runId
```

作为 metric tags。

------------------------------------------------------------------------

# 243. Structured Logs

建议字段：

``` text
accountRef
portfolioId
reconciliationRunId
trigger
phase
status
findingCode
severity
orderId
clientOrderId
symbol
asset
readinessStatus
allowNewEntry
allowRiskReducingExit
controlMode
reasonCode
```

------------------------------------------------------------------------

# 244. Secret Redaction

所有 account/exchange log 必须确认：

``` text
api key
secret
signature
authorization header
credentialRef resolved value
```

不泄露。

------------------------------------------------------------------------

# 245. Test --- Account vs Portfolio

exchange USDT=25,000。

Portfolio capital=20,000。

断言：

``` text
Portfolio remains 20,000
5,000 is unallocated
```

------------------------------------------------------------------------

# 246. Test --- Exchange BTC Not Position

exchange BTC\>0，QSP no Position。

断言：

``` text
no Position created
```

------------------------------------------------------------------------

# 247. Test --- Unsupported Shared Account

ownershipMode=SHARED_ACCOUNT。

断言：

``` text
new Live entry not ready
```

------------------------------------------------------------------------

# 248. Test --- One Live Portfolio Per Account

尝试绑定第二 active Portfolio。

DB/application 拒绝。

------------------------------------------------------------------------

# 249. Test --- Snapshot Hash

相同 semantic balances，不同 fetch UUID/time。

断言 canonical snapshot hash 相同。

------------------------------------------------------------------------

# 250. Test --- Snapshot Stale Boundary

FixedQspClock：

``` text
age == max → fresh
age > max → stale
```

------------------------------------------------------------------------

# 251. Test --- canTrade False

断言：

``` text
LiveReadiness NOT_READY
```

------------------------------------------------------------------------

# 252. Test --- Baseline Requires No Open Orders

首次 baseline 有 pre-existing open order。

preflight FAIL。

------------------------------------------------------------------------

# 253. Test --- Pre-existing BTC Allowed

无 open order，有 BTC。

baseline 可创建。

BTC 标记 unallocated。

------------------------------------------------------------------------

# 254. Test --- Startup Blocks BUY

启动后 reconciliation 未完成。

OPEN_POSITION：

``` text
RECONCILIATION_IN_PROGRESS / NOT_STARTED
```

------------------------------------------------------------------------

# 255. Test --- Startup Consistent

startup reconciliation 完成且其他条件满足。

new entry readiness 可恢复。

------------------------------------------------------------------------

# 256. Test --- Reconnect Blocks BUY

account reconnect 后在 reconciliation 完成前：

``` text
allowNewEntry=false
```

------------------------------------------------------------------------

# 257. Test --- Periodic Freshness Expiry

最后 CONSISTENT run 超过 max age。

readiness 自动降级。

------------------------------------------------------------------------

# 258. Test --- Duplicate Reconciliation Trigger

同 account 两个 trigger 同时发生。

只有一个 active run。

------------------------------------------------------------------------

# 259. Test --- Different Accounts Parallel

两个 account 可同时运行 reconciliation。

------------------------------------------------------------------------

# 260. Test --- Cursor Advances on Consistent

CONSISTENT 后 cursor 前进。

------------------------------------------------------------------------

# 261. Test --- Cursor Does Not Advance on Failed

FAILED 后 cursor 不越过未验证 trade。

------------------------------------------------------------------------

# 262. Test --- Cursor Does Not Advance on Inconsistent

同理。

------------------------------------------------------------------------

# 263. Test --- Local SUBMITTED / Exchange FILLED

导入 Fill，Order 最终 FILLED。

------------------------------------------------------------------------

# 264. Test --- Partial Fill / Exchange FILLED

只导入缺失 Fill。

无 duplicate。

------------------------------------------------------------------------

# 265. Test --- SUBMITTED / CANCELLED No Fill

Order CANCELLED，剩余 reservation release。

------------------------------------------------------------------------

# 266. Test --- Partial Fill + Cancel

Position 保留实际 acquired/remaining quantity。

只释放 unused reservation。

------------------------------------------------------------------------

# 267. Test --- FILLED Regression

local FILLED，exchange stale NEW observation。

不回退状态。

产生 finding。

------------------------------------------------------------------------

# 268. Test --- Missing Fill Details

exchange FILLED 但无法得到 Fill。

run INCONSISTENT。

不伪造 Fill。

------------------------------------------------------------------------

# 269. Test --- UNKNOWN Found

按 clientOrderId 找到。

导入 authoritative facts。

------------------------------------------------------------------------

# 270. Test --- UNKNOWN Not Found Once

不自动 resubmit。

仍 unresolved。

------------------------------------------------------------------------

# 271. Test --- UNKNOWN Bounded Confirmation

达到配置次数后形成明确：

``` text
UNKNOWN_NOT_FOUND_CONFIRMED
```

但仍不自动下新单。

------------------------------------------------------------------------

# 272. Test --- Orphan QSP Order

exchange QSP-prefixed order，本地无 Order。

CRITICAL。

不 auto-adopt。

------------------------------------------------------------------------

# 273. Test --- External Open Order

Dedicated account non-QSP open order。

BLOCKING。

------------------------------------------------------------------------

# 274. Test --- External Filled Trade

cursor 后 non-QSP trade。

CRITICAL。

------------------------------------------------------------------------

# 275. Test --- Manual Deposit

exchange excess 增加。

Portfolio 不增加。

finding 可为 INFO。

------------------------------------------------------------------------

# 276. Test --- Manual Withdrawal Shortfall

exchange managed asset coverage 不足。

CRITICAL。

------------------------------------------------------------------------

# 277. Test --- Base Coverage Exact

exchange base total == Σ remainingQuantity。

PASS。

------------------------------------------------------------------------

# 278. Test --- Base Coverage Shortfall

少一个最小单位。

BLOCKING/CRITICAL。

不修改 Position。

------------------------------------------------------------------------

# 279. Test --- Base Excess

exchange base total \> QSP requirement。

不增长 Position。

------------------------------------------------------------------------

# 280. Test --- Quote Coverage

exchange quote total \>= available+frozen。

coverage PASS。

------------------------------------------------------------------------

# 281. Test --- Quote Coverage Shortfall

不足。

new entry blocked。

------------------------------------------------------------------------

# 282. Test --- positionCapital Not Double Required

quote coverage 不加 positionCapital。

------------------------------------------------------------------------

# 283. Test --- Pending Sell Uses Total Base

base locked by QSP sell。

exchange total 仍覆盖。

account-level coverage PASS。

------------------------------------------------------------------------

# 284. Test --- Per-Intent SELL Free Balance

total 足够但 free 不足。

新的 SELL submit preflight 不通过。

------------------------------------------------------------------------

# 285. Test --- Per-Intent BUY Free Balance

total 足够但 free quote 不足。

BUY 不通过。

------------------------------------------------------------------------

# 286. Test --- No Fuzzy Tolerance

shortfall 非零且超过明确 dust policy。

不得被百分比容差吞掉。

------------------------------------------------------------------------

# 287. Test --- Repair Missing Fill Idempotent

同一 missing Fill repair 两次。

只有一条 Fill。

------------------------------------------------------------------------

# 288. Test --- Repair Fee Preservation

导入 fee asset/quantity 与 exchange 一致。

------------------------------------------------------------------------

# 289. Test --- Repair Position Via Fill

Position 变化来自 Fill pipeline。

不是 reconciliation 直接 update。

------------------------------------------------------------------------

# 290. Test --- Forbidden Position Shrink

balance shortfall 不直接 shrink Position。

------------------------------------------------------------------------

# 291. Test --- Forbidden Portfolio Reset

reconciliation 不把 Portfolio 设置成 exchange balance。

------------------------------------------------------------------------

# 292. Test --- Network Outside Transaction

架构/集成测试确认 exchange fetch 不发生在长 DB transaction 内。

------------------------------------------------------------------------

# 293. Test --- Local State Changes During Verify

run compare 后发生合法 Fill。

旧 fingerprint 不可 finalize CONSISTENT。

------------------------------------------------------------------------

# 294. Test --- Observation Unstable

bounded verify 仍持续变化。

run INCONSISTENT/FAILED with explicit reason。

------------------------------------------------------------------------

# 295. Test --- Reconciliation RUNNING Blocks BUY

TradeEligibility 返回：

``` text
RECONCILIATION_IN_PROGRESS
```

------------------------------------------------------------------------

# 296. Test --- Safe Exit During Reconciliation

满足 132 节全部条件。

CLOSE_POSITION 可继续。

------------------------------------------------------------------------

# 297. Test --- Unsafe Exit During Reconciliation

base free 不足或 target lineage ambiguous。

exit 被阻止并给明确 reason。

------------------------------------------------------------------------

# 298. Test --- LiveReadiness READY

所有 prerequisites 满足。

断言：

``` text
READY
allowNewEntry=true
allowRiskReducingExit=true
```

------------------------------------------------------------------------

# 299. Test --- LiveReadiness DEGRADED

reconciliation stale，但安全 exit facts 仍满足。

断言：

``` text
DEGRADED
allowNewEntry=false
allowRiskReducingExit=true
```

------------------------------------------------------------------------

# 300. Test --- LiveReadiness NOT_READY

AUTH_FAILED。

断言：

``` text
allowNewEntry=false
allowRiskReducingExit=false
```

------------------------------------------------------------------------

# 301. Test --- No Champion

无 Champion。

new entry false。

------------------------------------------------------------------------

# 302. Test --- Old Position Exit Without Champion

无 current Champion，但旧 Position 可按 originating version exit。

------------------------------------------------------------------------

# 303. Test --- Market Not Ready

new entry false。

------------------------------------------------------------------------

# 304. Test --- Symbol Rules Missing

new entry false。

------------------------------------------------------------------------

# 305. Test --- Execution Channel Unavailable

new entry false。

------------------------------------------------------------------------

# 306. Test --- Readiness Determinism

相同 frozen inputs + evaluationTime。

status/capabilities/hash 相同。

------------------------------------------------------------------------

# 307. Test --- Readiness Hash Ignores UUID

不同 snapshot ID，但 semantic inputs 相同。

hash 相同。

------------------------------------------------------------------------

# 308. Test --- validUntil

取所有 required source expiry 的最早时间。

------------------------------------------------------------------------

# 309. Test --- Timer Expiry Without Event

无 market/account event，但 freshness 到期。

readiness 不再 READY。

------------------------------------------------------------------------

# 310. Test --- Global Capability Default False

默认配置：

``` text
qsp.live-trading.enabled=false
```

new entry false。

------------------------------------------------------------------------

# 311. Test --- Persisted Control Default Disabled

新 binding：

``` text
DISABLED
```

------------------------------------------------------------------------

# 312. Test --- Global False Overrides Enabled

persisted ENABLED + config false。

effective DISABLED。

------------------------------------------------------------------------

# 313. Test --- EXIT_ONLY

OPEN_POSITION blocked。

safe CLOSE_POSITION 可通过。

------------------------------------------------------------------------

# 314. Test --- DISABLED

自动 OPEN/CLOSE 都 blocked。

------------------------------------------------------------------------

# 315. Test --- AI Cannot Enable

actorType AI。

SetLiveTradingControl(ENABLED) rejected。

------------------------------------------------------------------------

# 316. Test --- Champion Promotion Does Not Enable

ChampionPromotedEvent 后 control 不变。

------------------------------------------------------------------------

# 317. Test --- Enable Requires Preflight

无 PASS preflight。

不能 ENABLED。

------------------------------------------------------------------------

# 318. Test --- Expired Preflight

preflight PASS 但过期。

不能 ENABLED。

------------------------------------------------------------------------

# 319. Test --- Preflight Champion Changed

preflight 绑定 Champion V1，审批前变 V2。

不能用旧 preflight ENABLED。

------------------------------------------------------------------------

# 320. Test --- Readiness Drops After Enable

control 仍 ENABLED，但 account stale。

new entry 被 readiness 阻止。

------------------------------------------------------------------------

# 321. Test --- Control Intent Separate

readiness degraded 不静默修改 control revision。

------------------------------------------------------------------------

# 322. Test --- Startup Persisted Enabled

persisted ENABLED，启动尚未 reconciliation。

readiness NOT_READY。

------------------------------------------------------------------------

# 323. Test --- Startup Safety Reset

配置 reset=true。

control 变 DISABLED，写 SYSTEM audit。

------------------------------------------------------------------------

# 324. Test --- Account Gateway Read Only

10B port 不暴露 place/cancel/withdraw。

------------------------------------------------------------------------

# 325. Test --- Binance DTO Boundary

account domain/application 不依赖 Binance DTO。

------------------------------------------------------------------------

# 326. Test --- Auth Failure No Retry Storm

AUTH_FAILED 快速终止 bounded workflow。

------------------------------------------------------------------------

# 327. Test --- Transient Fetch Retry

timeout/5xx 按 bounded policy retry。

------------------------------------------------------------------------

# 328. Test --- Reconciliation Crash Recovery

旧 RUNNING 标记 interrupted。

新 STARTUP run 创建。

------------------------------------------------------------------------

# 329. Test --- Stream Disconnect

private stream gap 后 new BUY blocked，reconciliation required。

------------------------------------------------------------------------

# 330. Test --- Stream Healthy Does Not Replace Periodic Reconciliation

periodic reconciliation 仍运行。

------------------------------------------------------------------------

# 331. Test --- Readiness Event Dedup

相同 semantic readiness 不产生 event storm。

------------------------------------------------------------------------

# 332. Test --- Event After Commit

ReconciliationCompletedEvent 只在 terminal result commit 后发布。

------------------------------------------------------------------------

# 333. Test --- Repair Event Idempotency

重复 event 不重复应用 Fill。

------------------------------------------------------------------------

# 334. Test --- Public API Boundary

account 不访问 trading.internal / portfolio.internal。

------------------------------------------------------------------------

# 335. Test --- Pure Evaluator

LiveReadinessEvaluator 无 repository/gateway dependency。

------------------------------------------------------------------------

# 336. Test --- Secrets

日志、DB、events 不包含 raw secret。

------------------------------------------------------------------------

# 337. Test --- PostgreSQL Active Run Constraint

Testcontainers 验证同 account 只有一个 active run。

------------------------------------------------------------------------

# 338. Test --- PostgreSQL Portfolio Binding Constraint

同 account 第二 active portfolio binding 被拒绝。

------------------------------------------------------------------------

# 339. Test --- PostgreSQL Repair Key Unique

重复 repairKey 被幂等处理。

------------------------------------------------------------------------

# 340. Test --- PostgreSQL Cursor Concurrency

并发 run/repair 不可让 cursor 倒退。

------------------------------------------------------------------------

# 341. Test --- Control Optimistic Lock

两个 operator 同时改 mode。

一个成功，一个 conflict/reload。

------------------------------------------------------------------------

# 342. Test --- Account Snapshot Revision

revision 单调递增。

------------------------------------------------------------------------

# 343. Test --- Reconciliation Result Hash

同一 semantic facts，不同 run UUID/time。

resultHash 相同。

------------------------------------------------------------------------

# 344. Test --- Finding Hash

相同 finding semantic evidence hash 稳定。

------------------------------------------------------------------------

# 345. Test --- External Activity Visible

CRITICAL/BLOCKING finding 可通过 API/UI 查询。

------------------------------------------------------------------------

# 346. Test --- SSE Is Projection

SSE 丢失后页面通过 Query API 恢复 authoritative state。

------------------------------------------------------------------------

# 347. Architecture Tests

至少：

``` text
account does not access trading.internal
account does not access portfolio.internal
account does not access strategy.internal
account does not access market.internal
account.domain has no Binance dependency
account.application has no Binance DTO dependency
LiveReadinessEvaluator has no repository dependency
LiveReadinessEvaluator has no exchange gateway dependency
ExchangeAccountGateway has no write-order methods in 10B
Reconciliation repair uses Public API
Position mutation is not exposed to account
Portfolio raw balance overwrite is not exposed to account
```

------------------------------------------------------------------------

# 348. PostgreSQL Testcontainers

至少覆盖：

``` text
account binding uniqueness
one active Live portfolio/account
account snapshot revision uniqueness
active reconciliation uniqueness
finding persistence
repair-key uniqueness
cursor monotonicity
control optimistic lock
control history
baseline persistence
readiness snapshot persistence
preflight persistence
reconciliation crash recovery
concurrent repair idempotency
```

------------------------------------------------------------------------

# 349. Performance / Resource Tests

至少验证：

``` text
1 account
10 enabled symbols
1,000 local recent orders
10,000 recent fills/trades in paged observations
```

要求：

``` text
bounded memory
paged exchange fetch
bounded DB batch
no N+1 query explosion
no unbounded CompletableFuture/thread creation
```

V1 实际可能只启用 BTCUSDT，但架构不得绑定单 symbol。

------------------------------------------------------------------------

# 350. Implementation Tasks

## Task 1 --- Account Domain

实现：

``` text
ExchangeAccountRef
ExchangeAccountBinding
AccountOwnershipMode
ExchangeAccountSnapshot
ExchangeAssetBalance
AccountBaselineSnapshot
AccountConnectionState
AccountDataReadiness
```

## Task 2 --- Persistence

Flyway + jOOQ：

``` text
exchange_account_binding
exchange_account_snapshot
exchange_asset_balance_snapshot
account_baseline_snapshot
```

## Task 3 --- Read-Only ExchangeAccountGateway

实现 exchange-neutral port。

先提供：

``` text
Fake/Test adapter
```

真实 Binance adapter 可在后续 Live Execution spec 完成。

## Task 4 --- Account Snapshot Service

实现：

``` text
fetch
normalize
hash
persist
freshness
revision
```

## Task 5 --- Baseline

实现：

``` text
CreateAccountBaselineCommand
pre-existing open-order validation
trade cursor initialization
```

## Task 6 --- Reconciliation Domain

实现：

``` text
ReconciliationRun
Trigger
Phase
Finding
Severity
Result
Cursor
RepairPlan
RepairAction
```

## Task 7 --- Trading Public Reconciliation API

如现有 05D API 不足，增加：

``` text
query local reconciliation facts
apply exchange order observation
apply exchange Fill observation
```

不得暴露 repository。

## Task 8 --- Portfolio Public Reconciliation API

提供：

``` text
PortfolioReconciliationSnapshot
derived projection rebuild
```

不得提供：

``` text
set portfolio balance
```

## Task 9 --- Exchange Fact Collector

实现：

``` text
account snapshot
open orders
recent trades
specific UNKNOWN order lookup
paging
bounded retry
```

## Task 10 --- Order Reconciliation

实现 88\~100 节。

## Task 11 --- Fill Reconciliation

实现：

``` text
missing Fill detection
idempotent import
fee preservation
```

## Task 12 --- External Activity Detector

实现：

``` text
external open order
external trade
orphan QSP order
```

## Task 13 --- Managed Asset Coverage

实现：

``` text
base required total
quote required coverage
unallocated excess
shortfall
```

## Task 14 --- Repair Service

只实现 120 节允许的 local repairs。

## Task 15 --- Verify / Finalize

实现：

``` text
localStateFingerprint
re-read
bounded verify
resultHash
cursor advance
```

## Task 16 --- Reconciliation Scheduling

实现：

``` text
STARTUP
PERIODIC
RECONNECT
ORDER_AMBIGUITY
MANUAL
```

## Task 17 --- Crash Recovery

处理 stale RUNNING run。

## Task 18 --- Live Trading Control

实现：

``` text
global capability flag
DISABLED / EXIT_ONLY / ENABLED
control revision/history
human authorization
startup reset
```

## Task 19 --- Live Preflight

实现 immutable：

``` text
LivePreflightEvaluation
```

## Task 20 --- Live Readiness

实现 pure：

``` text
LiveReadinessEvaluator
```

和 projection/service。

## Task 21 --- TradeEligibility Integration

05C 接入：

``` text
allowNewEntry
allowRiskReducingExit
account freshness
reconciliation
control mode
```

## Task 22 --- Events

实现 228 节事件与 after-commit/outbox。

## Task 23 --- Frontend

实现 232\~240 节。

## Task 24 --- Observability

实现 241\~244 节。

## Task 25 --- Tests

完成 245\~349 节。

------------------------------------------------------------------------

# 351. Acceptance Criteria

完成本规格后必须满足：

1.  Champion 与 Live Readiness 分离。
2.  Live Enabled 与 Live Ready 分离。
3.  Exchange Balance 与 Portfolio 分离。
4.  Exchange base balance 与 Position 分离。
5.  Account Snapshot 与 Reconciliation 分离。
6.  Reconciliation 与 Order Submission 分离。
7.  Reconciliation 不自动 adoption external trade。
8.  Reconciliation CONSISTENT 不代表永久一致。
9.  READY 不保证 exchange order 一定接受。
10. Market readiness 与 Account readiness 分离。
11. Account readiness 与 Reconciliation 分离。
12. new BUY blocked 不影响旧 Position ownership。
13. Exchange execution facts authoritative。
14. QSP Position ownership lineage authoritative。
15. V1 Live 只支持 DEDICATED_QSP_ACCOUNT。
16. SHARED_ACCOUNT 不允许 new Live entry。
17. dedicated account 不要求初始余额为零。
18. pre-existing open orders 阻止首次 preflight。
19. pre-existing asset holding 不自动成为 Position。
20. ExchangeAccountRef 不含 secret。
21. credentialRef 仅为 opaque reference。
22. one active Live Portfolio per account。
23. binding 不把 exchange balance 复制成 Portfolio。
24. initial/current quote capital 必须有 exchange coverage。
25. ExchangeAccountSnapshot immutable。
26. ExchangeAssetBalance 使用 BigDecimal。
27. snapshot revision 单调。
28. snapshot hash canonical。
29. balance hash ordering stable。
30. Account connection state 与 data readiness 分离。
31. account snapshot 有 freshness。
32. freshness 使用 QspClock。
33. canTrade=false 阻止 Live。
34. AccountBaseline immutable。
35. baseline 建立 trade cursor。
36. baseline 不定义 Portfolio capital。
37. V1 baseline open orders 必须为空。
38. pre-existing holdings 标记 unallocated。
39. QSP Live Order 使用稳定 clientOrderId namespace。
40. logical retry 使用同 clientOrderId。
41. QSP namespace 用于 ownership evidence。
42. orphan QSP exchange order 不自动 adoption。
43. orphan QSP order 为 CRITICAL。
44. external open order 可检测。
45. external filled trade 可检测。
46. dedicated account external activity 阻止 new BUY。
47. external activity 不自动创建 Position。
48. external activity 不自动创建 QSP Fill。
49. external activity 不自动增加 Portfolio capital。
50. deposit excess 可记录 unallocated。
51. withdrawal shortfall 为 blocking/critical。
52. excess balance 本身不必阻止 Live。
53. managed shortfall 必须阻止相关 execution。
54. Reconciliation 比较 exchange 与 local facts。
55. Reconciliation 不 truncate local orders。
56. Reconciliation 不 delete Fill。
57. Reconciliation 不从 balance 重建 Position。
58. exchange status/quantity/price/fee/time authoritative。
59. StrategyVersion/Portfolio/Position ownership 仍由 QSP lineage 定义。
60. Reconciliation trigger 支持 STARTUP。
61. trigger 支持 BEFORE_LIVE_ENABLE。
62. trigger 支持 PERIODIC。
63. trigger 支持 ACCOUNT_RECONNECT。
64. trigger 支持 PRIVATE_STREAM_RECONNECT。
65. trigger 支持 ORDER_AMBIGUITY。
66. trigger 支持 BALANCE_DRIFT。
67. trigger 支持 FILL_GAP。
68. trigger 支持 MANUAL。
69. startup reconciliation 前 new BUY blocked。
70. reconnect reconciliation 前 new BUY blocked。
71. UNKNOWN Order 触发 reconciliation。
72. periodic reconciliation 可配置。
73. reconciliation 有 max age。
74. stale reconciliation 不保持 full READY。
75. ReconciliationRun 可审计。
76. Reconciliation status 支持 CREATED。
77. 支持 RUNNING。
78. 支持 CONSISTENT。
79. 支持 INCONSISTENT。
80. 支持 FAILED。
81. terminal run 不原地 resume。
82. reconciliation phase typed。
83. reconciliation resource bounded。
84. cursor per account+symbol。
85. cursor 只在 verified consistent 后推进。
86. FAILED 不推进 cursor。
87. INCONSISTENT 不推进 cursor。
88. finding typed。
89. finding severity typed。
90. BLOCKING 与 CRITICAL 区分。
91. ReconciliationResult immutable。
92. resultHash canonical。
93. run UUID 不进入 resultHash。
94. wall timestamps 不进入 research-like semantic resultHash，除非是
    exchange fact。
95. LocalStateFingerprint 覆盖 relevant Order/Fill/Position/Portfolio
    facts。
96. 不要求 hash whole DB。
97. reconciliation read set 通过 Public API。
98. account 不访问 trading.internal。
99. account 不访问 portfolio.internal。
100. Position mutation 由 Fill pipeline 驱动。
101. missing exchange Fill 可导入。
102. Fill import idempotent。
103. original fee facts 保留。
104. fee quote valuation 复用 05D。
105. SUBMITTED→exchange FILLED 可修复。
106. PARTIALLY_FILLED→exchange FILLED 可修复。
107. SUBMITTED→exchange CANCELLED 可修复。
108. partial fill+cancel 保留实际 Position。
109. terminal status 不回退。
110. FILLED 但缺 Fill detail 不伪造 Fill。
111. UNKNOWN 通过 stable clientOrderId 查询。
112. UNKNOWN found 可恢复。
113. UNKNOWN single not-found 不自动 resubmit。
114. UNKNOWN confirmation bounded。
115. 10B 不自动 replacement order。
116. orphan QSP order 不 synthetic adoption。
117. external open order blocking。
118. external trade critical。
119. manual deposit 不自动变 Portfolio。
120. manual withdrawal shortfall critical。
121. ManagedAssetRequirement typed。
122. base requiredTotal = active Position remaining quantities
     aggregate。
123. base fee/partial exit 被正确考虑。
124. pending sell account coverage 使用 total balance。
125. quote coverage = availableCapital + frozenCapital。
126. positionCapital 不重复要求 quote coverage。
127. excess quote 为 unallocated。
128. exchange locked quote 计入 total coverage。
129. new BUY execution 仍检查 free quote。
130. new SELL execution 仍检查 free base。
131. broad reconciliation 与 per-intent check 分离。
132. managed shortfall 不使用 fuzzy percentage。
133. dust policy 显式。
134. SymbolTradingRules 用于 precision/dust。
135. balance shortfall 不 shrink Position。
136. balance excess 不 grow Position。
137. repair 只导入 authoritative observations。
138. repair 可导入 Fill。
139. repair 可应用正常 terminal state。
140. repair 可释放 confirmed unused reservation。
141. repair 可 rebuild derived projection。
142. repair 不 invent Fill。
143. repair 不 edit Fill。
144. repair 不 change Position owner。
145. repair 不 change StrategyVersion。
146. repair 不 set Portfolio=exchange balance。
147. RepairPlan typed。
148. RepairAction typed。
149. repairKey 幂等。
150. network fetch 不在长 DB transaction。
151. repairs 使用 bounded local transaction。
152. run 保存 source observation refs。
153. consistency 是 observation boundary 下的一致。
154. observation boundary 可审计。
155. unstable observation 有明确 reason。
156. Reconciliation RUNNING 阻止 new BUY。
157. reconciliation 不一刀切所有 SELL。
158. safe risk-reducing exit 有明确最低条件。
159. LiveReadiness 提供 allowNewEntry。
160. LiveReadiness 提供 allowRiskReducingExit。
161. status 支持 READY。
162. status 支持 DEGRADED。
163. status 支持 NOT_READY。
164. READY 可允许 entry+exit。
165. DEGRADED 可表达 exit-only safety。
166. NOT_READY 表达无法证明 execution safety。
167. LiveReadinessSnapshot 引用 source identities。
168. snapshot 记录 Champion revision。
169. snapshot 记录 account snapshot。
170. snapshot 记录 reconciliation run。
171. snapshot 记录 market readiness。
172. snapshot 记录 symbol rules readiness。
173. snapshot 记录 execution channel readiness。
174. snapshot 记录 control mode。
175. current Champion 是 new entry prerequisite。
176. no Champion 时 new entry false。
177. no Champion 不阻止旧 Position 的合法 exit。
178. Market not ready 阻止 new entry。
179. Symbol rules not ready 阻止 new execution。
180. execution channel contract exchange-neutral。
181. Binance execution readiness 后续实现。
182. LiveTradingControl 支持 DISABLED。
183. 支持 EXIT_ONLY。
184. 支持 ENABLED。
185. qsp.live-trading.enabled 默认 false。
186. global false 覆盖 persisted mode。
187. persisted mode 默认 DISABLED。
188. ENABLED 只是 operator intent。
189. EXIT_ONLY 阻止 OPEN_POSITION。
190. EXIT_ONLY 可允许 safe CLOSE_POSITION。
191. DISABLED 阻止 automatic Live execution。
192. UI 明确 DISABLED 与 EXIT_ONLY 区别。
193. control change 保存 actor/reason。
194. AI 不能 enable。
195. Champion promotion 不能 auto-enable。
196. ENABLED 前需要 LivePreflight。
197. preflight status 支持 PASS/FAIL/INDETERMINATE。
198. 只有有效 PASS preflight 可 enable。
199. enable 后 readiness 可动态下降。
200. readiness 下降不静默改 operator control。
201. new entry 同时要求 global
     capability、ENABLED、readiness、TradeEligibility。
202. exit 同时要求 capability、control、exit safety、TradeEligibility。
203. TradeEligibility 不直接调用 Binance。
204. readiness 是 snapshot，不是 lock。
205. execution-time recheck 仍必须存在。
206. TOCTOU 被显式承认。
207. Live readiness reason codes structured。
208. reconciliation finding codes structured。
209. account reason codes structured。
210. readiness evaluation deterministic。
211. readiness hash canonical。
212. source revisions/hashes 进入 readiness hash。
213. random UUID 不影响 semantic hash。
214. validUntil 由最早 required expiry 决定。
215. market change 触发 readiness re-evaluation。
216. account snapshot change 触发 re-evaluation。
217. reconciliation change 触发 re-evaluation。
218. Champion change 触发 re-evaluation。
219. rules change 触发 re-evaluation。
220. execution channel change 触发 re-evaluation。
221. control change 触发 re-evaluation。
222. freshness timer 到期触发失效。
223. startup 默认 NOT_READY。
224. 上次 READY 不可直接跨重启复用。
225. persisted ENABLED 也不绕过 startup reconciliation。
226. 可配置 startup reset control。
227. startup reset 使用 SYSTEM audit。
228. ExchangeAccountGateway exchange-neutral。
229. Gateway 支持 account snapshot。
230. Gateway 支持 open-order query。
231. Gateway 支持 clientOrderId query。
232. Gateway 支持 paged trade query。
233. domain/application 不出现 Binance DTO。
234. 10B Gateway 是 read-only。
235. reconciliation 支持 bounded retry。
236. auth failure 不 retry storm。
237. same account 最多一个 active reconciliation。
238. different accounts 可并行。
239. 并发控制依赖 DB，不只 synchronized。
240. duplicate trigger 不产生两个 active run。
241. crash recovery 产生 fresh run。
242. local state changed during verify 不误报 CONSISTENT。
243. bounded verify 可检测 unstable。
244. reconciliation start 对 new BUY admission 可见。
245. existing exchange execution 可继续变化。
246. reconciliation 不假装冻结 exchange。
247. private stream event 不等于 reconciliation。
248. REST reconciliation 仍为 startup/reconnect/periodic safety net。
249. stream gap 要求 reconciliation。
250. persistence tables 完成。
251. account binding uniqueness 完成。
252. account snapshot persistence 完成。
253. asset balance snapshot persistence 完成。
254. reconciliation run persistence 完成。
255. finding persistence 完成。
256. repair persistence 完成。
257. cursor persistence 完成。
258. readiness snapshot persistence 完成。
259. control persistence/history 完成。
260. preflight persistence 完成。
261. DB 不保存 raw secret。
262. Public Account API 完成。
263. Public Live Readiness API 完成。
264. AccountReconciliationService 完成。
265. OrderReconciliationService 完成。
266. FillReconciliationService 完成。
267. BalanceReconciliationService 完成。
268. ExternalActivityDetector 完成。
269. ReconciliationVerifier 完成。
270. LiveReadinessEvaluator pure。
271. LivePreflightService 完成。
272. application events after commit。
273. events payload minimal。
274. readiness event dedup。
275. frontend System Status 展示所有 readiness dimensions。
276. frontend Account 区分 exchange/QSP facts。
277. frontend Reconciliation 可查看 findings/repairs/hash。
278. external activity 高可见。
279. frontend Live Control 显示 global/control/effective readiness。
280. Enable confirmation 显示
     Champion/account/reconciliation/preflight。
281. EXIT_ONLY UI 语义明确。
282. DISABLED UI 语义明确。
283. 无 balance editing UI。
284. observability metrics 完成。
285. metric tags 无高基数 identity。
286. structured logs 完成。
287. secret redaction 完成。
288. Account vs Portfolio Test 通过。
289. Exchange BTC Not Position Test 通过。
290. Unsupported Shared Account Test 通过。
291. One Live Portfolio Per Account Test 通过。
292. Snapshot Hash Test 通过。
293. Snapshot Stale Boundary Test 通过。
294. canTrade False Test 通过。
295. Baseline Requires No Open Orders Test 通过。
296. Pre-existing BTC Allowed Test 通过。
297. Startup Blocks BUY Test 通过。
298. Startup Consistent Test 通过。
299. Reconnect Blocks BUY Test 通过。
300. Periodic Freshness Expiry Test 通过。
301. Duplicate Reconciliation Trigger Test 通过。
302. Different Accounts Parallel Test 通过。
303. Cursor Advances on Consistent Test 通过。
304. Cursor Does Not Advance on Failed Test 通过。
305. Cursor Does Not Advance on Inconsistent Test 通过。
306. Local SUBMITTED / Exchange FILLED Test 通过。
307. Partial Fill / Exchange FILLED Test 通过。
308. SUBMITTED / CANCELLED No Fill Test 通过。
309. Partial Fill + Cancel Test 通过。
310. FILLED Regression Test 通过。
311. Missing Fill Details Test 通过。
312. UNKNOWN Found Test 通过。
313. UNKNOWN Not Found Once Test 通过。
314. UNKNOWN Bounded Confirmation Test 通过。
315. Orphan QSP Order Test 通过。
316. External Open Order Test 通过。
317. External Filled Trade Test 通过。
318. Manual Deposit Test 通过。
319. Manual Withdrawal Shortfall Test 通过。
320. Base Coverage Exact Test 通过。
321. Base Coverage Shortfall Test 通过。
322. Base Excess Test 通过。
323. Quote Coverage Test 通过。
324. Quote Coverage Shortfall Test 通过。
325. positionCapital Not Double Required Test 通过。
326. Pending Sell Uses Total Base Test 通过。
327. Per-Intent SELL Free Balance Test 通过。
328. Per-Intent BUY Free Balance Test 通过。
329. No Fuzzy Tolerance Test 通过。
330. Repair Missing Fill Idempotent Test 通过。
331. Repair Fee Preservation Test 通过。
332. Repair Position Via Fill Test 通过。
333. Forbidden Position Shrink Test 通过。
334. Forbidden Portfolio Reset Test 通过。
335. Network Outside Transaction Test 通过。
336. Local State Changes During Verify Test 通过。
337. Observation Unstable Test 通过。
338. Reconciliation RUNNING Blocks BUY Test 通过。
339. Safe Exit During Reconciliation Test 通过。
340. Unsafe Exit During Reconciliation Test 通过。
341. LiveReadiness READY Test 通过。
342. LiveReadiness DEGRADED Test 通过。
343. LiveReadiness NOT_READY Test 通过。
344. No Champion Test 通过。
345. Old Position Exit Without Champion Test 通过。
346. Market Not Ready Test 通过。
347. Symbol Rules Missing Test 通过。
348. Execution Channel Unavailable Test 通过。
349. Readiness Determinism Test 通过。
350. Readiness Hash Ignores UUID Test 通过。
351. validUntil Test 通过。
352. Timer Expiry Without Event Test 通过。
353. Global Capability Default False Test 通过。
354. Persisted Control Default Disabled Test 通过。
355. Global False Overrides Enabled Test 通过。
356. EXIT_ONLY Test 通过。
357. DISABLED Test 通过。
358. AI Cannot Enable Test 通过。
359. Champion Promotion Does Not Enable Test 通过。
360. Enable Requires Preflight Test 通过。
361. Expired Preflight Test 通过。
362. Preflight Champion Changed Test 通过。
363. Readiness Drops After Enable Test 通过。
364. Control Intent Separate Test 通过。
365. Startup Persisted Enabled Test 通过。
366. Startup Safety Reset Test 通过。
367. Account Gateway Read Only Test 通过。
368. Binance DTO Boundary Test 通过。
369. Auth Failure No Retry Storm Test 通过。
370. Transient Fetch Retry Test 通过。
371. Reconciliation Crash Recovery Test 通过。
372. Stream Disconnect Test 通过。
373. Stream Healthy Does Not Replace Periodic Reconciliation Test 通过。
374. Readiness Event Dedup Test 通过。
375. Event After Commit Test 通过。
376. Repair Event Idempotency Test 通过。
377. Public API Boundary Test 通过。
378. Pure Evaluator Test 通过。
379. Secrets Test 通过。
380. PostgreSQL Active Run Constraint Test 通过。
381. PostgreSQL Portfolio Binding Constraint Test 通过。
382. PostgreSQL Repair Key Unique Test 通过。
383. PostgreSQL Cursor Concurrency Test 通过。
384. Control Optimistic Lock Test 通过。
385. Account Snapshot Revision Test 通过。
386. Reconciliation Result Hash Test 通过。
387. Finding Hash Test 通过。
388. External Activity Visible Test 通过。
389. SSE Is Projection Test 通过。
390. ArchUnit/Spring Modulith tests 通过。
391. PostgreSQL Testcontainers tests 通过。
392. bounded resource/performance tests 通过。
393. `mvn test` 通过。
394. `mvn verify` 通过。

------------------------------------------------------------------------

# 352. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Account Binding:
- ownership mode:
- portfolio binding:
- clientOrderId namespace:
- credential reference:
- constraints:

Account Snapshot:
- fields:
- freshness:
- hash:
- revision:
- permission handling:

Baseline:
- open-order policy:
- initial trade cursors:
- unallocated holdings:

Reconciliation:
- triggers:
- statuses/phases:
- active-run concurrency:
- exchange observations:
- local fingerprint:
- order reconciliation:
- Fill reconciliation:
- UNKNOWN order handling:
- external activity:
- managed asset coverage:
- repair actions:
- verify:
- cursor:
- result hash:
- crash recovery:

Live Readiness:
- READY:
- DEGRADED:
- NOT_READY:
- allowNewEntry:
- allowRiskReducingExit:
- validUntil:
- source revisions:
- reason codes:

Live Control:
- global capability:
- DISABLED:
- EXIT_ONLY:
- ENABLED:
- startup reset:
- human authorization:

Preflight:
- inputs:
- PASS/FAIL/INDETERMINATE:
- expiry:
- Champion binding:

TradeEligibility Integration:
- OPEN_POSITION:
- CLOSE_POSITION:
- stale readiness:
- per-intent balance checks:

Persistence:
- ...

Public API:
- ...

Events:
- ...

Frontend:
- ...

Observability:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred to next Live Execution spec:
- Binance signed order submission
- cancel order
- private user-data stream implementation
- LiveExecutionGateway
- execution retry/recovery
- exchange error taxonomy
- immediate submit/result ambiguity handling
- order rate-limit behavior

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 353. Final Constraint

10B 必须把以下概念永久分开：

``` text
Champion
Account facts
Portfolio facts
Reconciliation
Live operator intent
Live readiness
Trade eligibility
Execution
```

正式启动安全链：

``` text
Application Startup
→ LiveReadiness NOT_READY
→ load account binding
→ fetch fresh account snapshot
→ establish/verify baseline
→ STARTUP Reconciliation
→ reconcile QSP Orders/Fills
→ verify managed asset coverage
→ detect external activity
→ CONSISTENT
→ evaluate Market/Account/Rules/Champion/Execution inputs
→ LivePreflight PASS
→ explicit Human Live Control ENABLED
→ LiveReadiness READY
→ individual TradingIntent
→ TradeEligibility
→ execution-time balance/readiness recheck
→ LiveExecutionGateway
```

断线恢复：

``` text
Account/Private Channel Disconnect
→ LiveReadiness DEGRADED or NOT_READY
→ block new BUY
→ reconnect
→ Reconciliation
→ import missing Order/Fill facts
→ verify balances/ownership
→ CONSISTENT
→ restore readiness
```

必须始终成立：

``` text
Exchange USDT balance
≠ QSP availableCapital

Exchange BTC balance
≠ QSP Position

extra exchange asset
≠ extra QSP capital

missing exchange asset
≠ permission to shrink Position

UNKNOWN Order
≠ permission to retry with a new clientOrderId

QSP-prefixed orphan order
≠ permission to auto-adopt

external trade
≠ QSP Fill

Reconciliation
≠ reset local truth

Reconciliation RUNNING
→ no blind new BUY

Reconciliation degraded
≠ automatically abandon exits

Live Control ENABLED
≠ Live Readiness READY

Live Readiness READY
≠ skip TradeEligibility

ChampionPromotedEvent
≠ enable Live

AI
≠ Live enable authority

restart
≠ trust yesterday's readiness

private stream
≠ replacement for reconciliation

cache
≠ account source of truth
```

只有当 QSP 能在任何时刻回答：

``` text
当前连接的是哪个真实账户？
这个账户的最新 snapshot 是什么时候？
账户是否有交易权限？
QSP 当前逻辑 Portfolio 要求哪些资产？
交易所实际资产是否足够覆盖这些要求？
是否存在外部订单或外部成交？
是否存在 exchange 有、本地没有的 QSP order？
是否存在本地 UNKNOWN order？
是否存在 exchange Fill 尚未进入 QSP？
最后一次完整 reconciliation 是什么时候？
它比较了哪些本地 revision 与哪些 exchange observations？
当前为什么允许/禁止新 BUY？
当前为什么允许/禁止风险降低 SELL？
当前 Live Control 是谁、什么时候、为什么设置的？
Champion 是谁？
Live 是否真的 READY？
```

QSP 才具备进入真实交易执行层之前所需要的账户一致性与运行安全基础。
