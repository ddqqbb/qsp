# QSP-05A Portfolio 与资金模型 v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `portfolio`  
> **Capability**: Portfolio / Capital / Equity / Capital Utilization  
> **Backend**: `unx`  
> **Java Package**: `com.qsp.portfolio`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04A-Strategy-Runtime核心模型-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`

---

# 1. Objective

本文件定义 QSP 的 Portfolio 与资金模型。

核心目标：

> 把“交易所账户事实”和“QSP 策略资金视图”严格分离，并建立可用于 Live、Paper、Backtest、Shadow 的统一资金语义。

QSP 必须明确区分：

```text
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
totalPnL
capitalUtilization
activePositionCount
```

不能只维护一个：

```text
balance
```

字段。

---

# 2. Fundamental Separation

必须保持：

```text
Account
≠
Portfolio
```

Account 表示：

```text
Exchange account facts
```

例如：

```text
USDT free
USDT locked
BTC free
BTC locked
```

Portfolio 表示：

```text
QSP strategy capital
QSP independent positions
QSP PnL
QSP capital allocation
```

---

# 3. Why Separation Is Required

Binance Spot 可能只显示：

```text
BTC balance = 0.153 BTC
```

但 QSP 内部可能有：

```text
Position A
Position B
Position C
```

它们：

```text
entry price different
entry fee different
holding time different
exit policy different
strategy version different
```

因此 Exchange Balance 不能代替 Portfolio/Position。

---

# 4. Scope

本规格包含：

```text
Portfolio identity
PortfolioContext
capital buckets
capital allocation
capital reservation semantics
equity
PnL aggregation
capital utilization
position count
execution mode isolation
strategy version ownership
portfolio snapshots
account reconciliation boundary
persistence
concurrency
queries
tests
```

---

# 5. Non-Goals

本规格不完整定义：

```text
Position lifecycle
TradingIntent
TradeEligibility
Order
Fill
fee conversion
exact realized PnL settlement
exit policy
Binance account adapter
```

这些由后续 05B–05F 定义。

---

# 6. Portfolio

建议：

```text
Portfolio
├── portfolioId
├── name
├── executionMode
├── baseCurrency
├── initialCapital
├── availableCapital
├── frozenCapital
├── positionCapital
├── realizedPnL
├── unrealizedPnL
├── equity
├── activePositionCount
├── status
├── createdAt
└── updatedAt
```

---

# 7. Base Currency

V1：

```text
USDT
```

作为初始 quote/base accounting currency。

但 Domain 不应命名：

```text
btcUsdtPortfolio
```

未来应允许其他 quote currency。

---

# 8. Initial Capital

早期实验：

```text
initialCapital ≈ 20,000 USDT
```

只是初始配置。

禁止硬编码：

```java
new BigDecimal("20000")
```

---

# 9. Position Allocation

早期默认：

```text
maxActivePositions = 10
targetOrderAmount ≈ 2,000 USDT
```

同样必须配置化。

Portfolio 不假设永远：

```text
10 × 2000
```

---

# 10. Capital Buckets

至少区分：

```text
availableCapital
frozenCapital
positionCapital
```

---

# 11. Available Capital

定义：

> 当前 Portfolio 可用于新的交易意图、且尚未被其他交易流程占用的策略资金。

它不是简单：

```text
exchange USDT free balance
```

---

# 12. Frozen Capital

定义：

> 已被 QSP 为未完成买入流程预留或冻结、暂时不能再次用于其他新仓位的资金。

典型：

```text
BUY intent accepted
→ capital reserved
→ order pending/filling
```

---

# 13. Position Capital

定义：

> 已进入 QSP Open Position 的 acquisition cost / allocated capital 聚合。

具体从 Fill 转入 Position 的时点由 05B/05D 定义。

---

# 14. Capital Conservation

对于无外部入金/出金的简单场景，应能够解释：

```text
initial capital
+ realized PnL
≈
available capital
+ frozen capital
+ position capital
```

但实际 Equity 还需要当前市场价值和未实现 PnL。

必须避免资金凭空生成/消失。

---

# 15. Realized PnL

定义：

> 已完成并结算的 Position/Trade 所产生的净损益聚合。

必须基于实际：

```text
Fill
Fee
```

而不是订单请求价格。

---

# 16. Unrealized PnL

定义：

> 当前 Open Position 按明确估值价格计算的尚未实现净损益。

必须记录估值：

```text
valuationTime
valuationPrice source
```

不能假装是已实现利润。

---

# 17. Equity

概念：

```text
equity
=
availableCapital
+ frozenCapital
+ current market value of open positions
```

等价地在适当成本定义下：

```text
initialCapital
+ realizedPnL
+ unrealizedPnL
```

需要保证实现使用统一定义。

---

# 18. Total PnL

建议：

```text
totalPnL
=
realizedPnL
+
unrealizedPnL
```

不要把：

```text
gross sell revenue
```

误称 PnL。

---

# 19. Capital Utilization

建议：

```text
capitalUtilization
=
(positionCapital + frozenCapital)
/
equity or allocatable capital base
```

具体分母必须固定。

V1 推荐：

```text
(positionCapital + frozenCapital) / equity
```

若 equity <= 0，使用明确边界语义。

---

# 20. Active Position Count

统计：

```text
当前占用 Position slot 的逻辑 QSP Position
```

具体哪些 Position State 计数由 05B 固定。

不要直接使用：

```text
BTC balance > 0 ? 1 : 0
```

---

# 21. PortfolioContext

Strategy Runtime 只读取不可变：

```text
PortfolioContext
```

建议：

```text
portfolioId
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
capitalUtilization
activePositionCount
maxActivePositions
asOf
```

---

# 22. PortfolioContext Is Snapshot

它代表：

```text
evaluation-time portfolio facts
```

Runtime 不持有可变 Portfolio Aggregate。

---

# 23. Runtime vs Eligibility

Strategy Runtime 可以利用：

```text
PortfolioContext
```

做策略层判断。

但最终执行前：

```text
TradeEligibility
```

必须重新检查：

```text
available capital
position limit
```

因为两者之间可能发生并发变化。

---

# 24. No Capital Behavior

当：

```text
availableCapital insufficient
```

系统必须：

```text
stop accepting new BUY execution
continue market processing
continue indicators
continue signals
continue strategy evaluation
continue existing position management
continue SELL
```

不能停掉整个策略系统。

---

# 25. NO_CAPITAL

正式执行拒绝原因由 05C：

```text
NO_AVAILABLE_CAPITAL
```

Portfolio 提供权威资金事实。

StrategyDecision 仍可以是：

```text
BUY
```

Trading 再拒绝。

---

# 26. Why Keep BUY Decision

如果因为无资金把 Strategy Signal 改成：

```text
NO_ACTION
```

Research 将无法知道：

```text
strategy had a valid opportunity
but portfolio was fully allocated
```

因此 Decision 与 Eligibility 分离。

---

# 27. Capital Reservation

必须支持原子：

```text
reserve
release
consume
```

概念。

---

# 28. Reserve

BUY Intent 通过 Eligibility 后：

```text
availableCapital -= reservationAmount
frozenCapital += reservationAmount
```

必须原子执行。

---

# 29. Release

订单：

```text
cancelled
rejected
failed
unused remainder
```

时：

```text
frozenCapital -= releasedAmount
availableCapital += releasedAmount
```

---

# 30. Consume

Fill 转为 Position acquisition：

```text
frozenCapital
→ positionCapital
```

具体按 partial fill 处理。

---

# 31. Partial Fill

例如冻结：

```text
2000 USDT
```

实际成交成本：

```text
1200 USDT
```

订单取消剩余：

```text
800 USDT
```

则最终：

```text
1200 → position capital
800 → available
```

不能整笔都进入 Position。

---

# 32. Reservation Identity

每次冻结必须有稳定：

```text
capitalReservationId
```

并关联：

```text
TradingIntent
Order
```

避免无法解释 frozenCapital。

---

# 33. Reservation State

建议：

```text
RESERVED
PARTIALLY_CONSUMED
CONSUMED
RELEASED
```

不要只改 Portfolio 总数字而不保留来源。

---

# 34. Capital Reservation Record

建议：

```text
CapitalReservation
├── reservationId
├── portfolioId
├── tradingIntentId
├── requestedAmount
├── reservedAmount
├── consumedAmount
├── releasedAmount
├── state
├── createdAt
└── updatedAt
```

---

# 35. Reservation Invariants

始终：

```text
reservedAmount
=
consumedAmount
+
releasedAmount
+
remainingFrozenAmount
```

且所有值：

```text
>= 0
```

---

# 36. Concurrency

两个 BUY Intent 同时看到：

```text
available = 2000
```

都不能各冻结：

```text
2000
```

导致负数。

Reservation 必须使用数据库事务/锁/条件更新保证原子性。

---

# 37. No In-Memory Capital Lock

禁止只使用：

```text
synchronized
ReentrantLock
```

作为最终资金正确性保证。

应用重启、多实例或并发事务时不可靠。

PostgreSQL 是最终一致性防线。

---

# 38. Portfolio Ownership

Portfolio 模块拥有：

```text
capital accounting
portfolio snapshot
capital reservation
aggregate PnL view
```

Trading 通过 Public API 请求资金操作。

不能直接：

```text
UPDATE portfolio
```

---

# 39. Account Boundary

Account 模块拥有：

```text
exchange account balance
exchange asset balance
account readiness
reconciliation facts
```

Portfolio 不直接调用 Binance。

---

# 40. Live Reconciliation

Live 模式需要比较：

```text
QSP expected portfolio/account usage
vs
Exchange actual account facts
```

但不能简单强制两者完全相等，因为：

```text
exchange balance aggregates positions
fees may use other assets
manual external activity may exist
```

---

# 41. Reconciliation Readiness

若 Account/Portfolio reconciliation 未完成：

```text
new Live BUY
```

必须被阻止。

具体：

```text
RECONCILIATION_IN_PROGRESS
```

由 05C Eligibility 处理。

---

# 42. Portfolio Does Not Own Market Connectivity

Portfolio 不判断：

```text
WebSocket connected?
Market gap?
```

这些来自 Market Readiness。

---

# 43. Execution Mode Isolation

至少支持：

```text
LIVE
PAPER
BACKTEST
SHADOW
EXPERIMENT
```

不同 Mode 的 Portfolio 必须隔离。

---

# 44. Live Portfolio

Live Portfolio：

```text
capital backed by actual exchange account facts
```

并需要 Account reconciliation。

---

# 45. Paper Portfolio

Paper：

```text
virtual capital
```

不修改 Binance account。

---

# 46. Backtest Portfolio

每个 Backtest Run：

```text
independent initial capital
independent reservations
independent positions
independent PnL
```

---

# 47. Shadow Portfolio

每个 Challenger：

```text
independent virtual portfolio
```

不得占用 Champion 的真实 capital。

---

# 48. Experiment Portfolio

每个 Candidate Run：

```text
isolated virtual capital
```

确保候选策略之间公平比较。

---

# 49. Portfolio Scope

建议：

```text
PortfolioScope
├── executionMode
├── strategyId / strategyVersionId where appropriate
└── runId where applicable
```

具体 Portfolio 是否跨多个 Strategy 共享资金必须显式。

---

# 50. V1 Portfolio Scope Decision

V1 推荐：

```text
one portfolio per execution/run scope
```

允许一个 Portfolio 内存在多个由不同 StrategyVersion 创建的 Position。

但所有资金操作必须关联：

```text
strategyVersionId
```

以便审计。

---

# 51. Champion Promotion

Promotion 新 StrategyVersion 不创建新的 Live 钱包余额。

Live Portfolio 继续存在。

已有 Position 保持：

```text
originating strategyVersionId
```

新 BUY 使用新 Champion Version。

---

# 52. Position Capital Attribution

Portfolio 聚合总额，同时必须能按：

```text
positionId
strategyVersionId
symbol
```

追踪资本来源。

不要只有总数。

---

# 53. Monetary Type

所有资金：

```text
BigDecimal
```

数据库：

```text
NUMERIC
```

禁止：

```text
double
float
```

---

# 54. Currency

金额必须知道：

```text
currency
```

V1 可以在 Portfolio 上固定：

```text
USDT
```

但 Value Object 建议：

```text
Money(amount, currency)
```

或等价受控模型。

---

# 55. Cross-Currency

V1 不做复杂多币种 Portfolio accounting。

如果 feeAsset：

```text
BNB
```

由 Fill/Fee 模型转换成：

```text
feeQuoteValue
```

再进入 Portfolio/PnL。

---

# 56. Precision

Portfolio 内部不要为了 UI：

```text
round to 2 decimals
```

使用统一 Financial Math Policy。

展示层单独格式化。

---

# 57. Negative Capital

正常状态：

```text
availableCapital >= 0
frozenCapital >= 0
positionCapital >= 0
```

出现负值视为：

```text
accounting invariant violation
```

不能自动 clamp 到 0。

---

# 58. Equity Negative Case

极端情况下 Equity 理论上可能：

```text
<= 0
```

Capital Utilization 必须有明确处理：

```text
undefined / special status
```

不要除零。

---

# 59. Portfolio Status

建议：

```text
ACTIVE
RECONCILING
DEGRADED
CLOSED
```

V1 不要过度扩展。

---

# 60. Snapshot

建议：

```text
PortfolioSnapshot
├── snapshotId
├── portfolioId
├── executionMode
├── asOf
├── availableCapital
├── frozenCapital
├── positionCapital
├── realizedPnL
├── unrealizedPnL
├── equity
├── capitalUtilization
├── activePositionCount
└── createdAt
```

---

# 61. Snapshot Purpose

用于：

```text
StrategyContext
UI
Research
Backtest curve
incident investigation
```

不是另一个可变 Portfolio Aggregate。

---

# 62. Snapshot Frequency

Live/Paper V1 可以在关键事件后生成：

```text
reservation
fill
position settlement
valuation update
```

不要求每毫秒保存。

Backtest 可以按：

```text
each closed Kline
```

或重要事件记录 Equity Curve。

06 系列进一步定义。

---

# 63. Valuation

Unrealized PnL 需要：

```text
valuationPrice
```

V1 推荐使用：

```text
latest accepted CLOSED Kline close
```

用于正式 Portfolio Snapshot。

UI 可以额外展示实时价格，但不要混淆正式估值。

---

# 64. Valuation Time

必须记录：

```text
asOf
```

这样：

```text
equity = 20500
```

才知道对应哪个市场时点。

---

# 65. Stale Valuation

如果 Market 不 Ready：

可以继续展示最近 Portfolio Snapshot，但必须标记：

```text
valuation stale
```

不要假装实时。

---

# 66. Persistence Tables

建议：

```text
portfolio
capital_reservation
portfolio_snapshot
```

Position 表由 05B 定义。

---

# 67. portfolio Table

建议字段：

```text
id UUID PK
name
execution_mode VARCHAR NOT NULL
base_currency VARCHAR NOT NULL
initial_capital NUMERIC NOT NULL
available_capital NUMERIC NOT NULL
frozen_capital NUMERIC NOT NULL
position_capital NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
status VARCHAR NOT NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

`unrealizedPnL/equity` 可以是 Snapshot 派生值，不一定作为可变账本字段。

---

# 68. Avoid Derived-State Drift

如果：

```text
equity
unrealizedPnL
capitalUtilization
```

可从 Position + Market 计算，优先在 Snapshot 中固化，而不是让 Portfolio 主表同时维护过多派生字段。

避免多个真相来源。

---

# 69. capital_reservation Table

建议：

```text
id UUID PK
portfolio_id UUID NOT NULL
trading_intent_id UUID NOT NULL
strategy_version_id UUID NOT NULL
requested_amount NUMERIC NOT NULL
reserved_amount NUMERIC NOT NULL
consumed_amount NUMERIC NOT NULL
released_amount NUMERIC NOT NULL
state VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

---

# 70. Reservation Uniqueness

一个：

```text
TradingIntent
```

最多一个逻辑 CapitalReservation。

建立：

```text
UNIQUE(trading_intent_id)
```

或等价约束。

---

# 71. portfolio_snapshot Table

建议：

```text
id UUID PK
portfolio_id UUID NOT NULL
as_of TIMESTAMPTZ NOT NULL
available_capital NUMERIC NOT NULL
frozen_capital NUMERIC NOT NULL
position_capital NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
unrealized_pnl NUMERIC NOT NULL
equity NUMERIC NOT NULL
capital_utilization NUMERIC NULL
active_position_count INTEGER NOT NULL
valuation_status VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 72. Source of Truth

PostgreSQL：

```text
portfolio
reservation
position
fill/trade
```

是正式资金事实。

Redis：

```text
latest portfolio snapshot
```

可作为 Cache。

不能依赖 Redis 保证资金不超卖。

---

# 73. Ledger Consideration

V1 不要求立即构建完整复式记账 Ledger。

但所有资金状态变化必须：

```text
traceable
transactional
linked to business cause
```

如果后续资金复杂度提高，再抽取：

```text
PortfolioLedger
```

不要现在过度工程化。

---

# 74. Capital Operation API

建议 Portfolio Public Application API：

```text
getPortfolioContext(...)
reserveCapital(...)
consumeReservation(...)
releaseReservation(...)
recordRealizedPnL(...)
createSnapshot(...)
```

实际方法可按领域优化。

---

# 75. No Generic Balance Setter

禁止：

```java
setAvailableCapital(...)
setFrozenCapital(...)
```

作为 Public API。

必须通过业务操作改变资金。

---

# 76. Reservation Command

概念：

```text
ReserveCapitalCommand
├── portfolioId
├── tradingIntentId
├── strategyVersionId
├── requestedAmount
└── currency
```

返回：

```text
RESERVED
REJECTED
ALREADY_RESERVED
```

---

# 77. Insufficient Capital

Reservation 时：

```text
requestedAmount > availableCapital
```

不能产生负数。

返回明确失败。

05C 会把它映射成：

```text
NO_AVAILABLE_CAPITAL
```

或更具体原因。

---

# 78. Idempotent Reservation

相同：

```text
tradingIntentId
```

重复 Reserve：

不得再次冻结。

返回已有 Reservation。

---

# 79. Idempotent Consume

同一个 Fill/Consumption reference 重复投递：

不得重复把 frozen 转 positionCapital。

05D 需要提供稳定 Fill ID。

Portfolio API 应支持幂等 reference。

---

# 80. Idempotent Release

重复 Order Cancel Event：

不得释放两次。

Reservation State + amount invariants 必须防护。

---

# 81. Transaction Boundary

例如：

```text
reserve capital
```

必须在一个事务中完成：

```text
check available
create reservation
decrement available
increment frozen
commit
```

---

# 82. Fill Transaction Boundary

理想：

```text
record Fill
consume reservation
update Position
update Portfolio
```

跨模块不能直接共享 private repositories。

05D 需要通过 Application orchestration/events 设计一致性。

本规格先要求：

```text
no silent partial accounting
idempotent recovery possible
```

---

# 83. Eventual Consistency

跨模块事件更新 Portfolio 时：

```text
at-least-once
```

消费必须幂等。

如果短时间 Projection 落后，不能影响核心资金 Reservation 的权威检查。

---

# 84. Portfolio Events

可发布：

```text
CapitalReservedEvent
CapitalReservationReleasedEvent
CapitalReservationConsumedEvent
PortfolioSnapshotCreatedEvent
```

事件保持最小 payload。

---

# 85. Query API

至少：

```text
get current Portfolio
get PortfolioContext
get latest PortfolioSnapshot
list PortfolioSnapshots
list CapitalReservations
get CapitalReservation
```

历史列表必须分页。

---

# 86. Frontend

Dashboard 至少显示：

```text
Available Capital
Frozen Capital
Position Capital
Realized PnL
Unrealized PnL
Equity
Capital Utilization
Active Positions
```

不要只显示：

```text
Balance
```

---

# 87. Execution Mode Visibility

UI 必须明确：

```text
LIVE
PAPER
BACKTEST
SHADOW
```

防止用户把虚拟资金误认为真实资金。

---

# 88. Portfolio vs Exchange View

未来 System/Account 页面可以同时显示：

```text
Exchange Account Facts
QSP Portfolio Facts
Reconciliation Status
```

但不要把两者合并成一张含义不清的 Balance。

---

# 89. Time

资金业务时间使用：

```text
QspClock
```

交易所 Fill 时间仍来自 Exchange fact。

Snapshot `asOf` 是估值 Market Time。

`createdAt` 是 Processing Time。

---

# 90. Error Model

至少：

```text
PORTFOLIO_NOT_FOUND
PORTFOLIO_NOT_ACTIVE
CURRENCY_MISMATCH
INSUFFICIENT_AVAILABLE_CAPITAL
RESERVATION_NOT_FOUND
RESERVATION_ALREADY_RELEASED
RESERVATION_ALREADY_CONSUMED
RESERVATION_AMOUNT_EXCEEDED
CAPITAL_INVARIANT_VIOLATION
```

---

# 91. Expected Rejection vs System Error

例如：

```text
insufficient capital
```

是正常业务拒绝。

```text
availableCapital becomes negative
```

是 invariant/system failure。

不要混为 HTTP 500/普通业务结果。

---

# 92. Observability

建议：

```text
qsp.portfolio.capital.available
qsp.portfolio.capital.frozen
qsp.portfolio.capital.position
qsp.portfolio.equity
qsp.portfolio.reservations
qsp.portfolio.reservation.failures
qsp.portfolio.invariant.failures
```

注意资金值作为 Gauge 时避免高基数 Portfolio tags。

---

# 93. Structured Logging

关键资金变化记录：

```text
portfolioId
reservationId
tradingIntentId
strategyVersionId
operation
amount
beforeAvailable
afterAvailable
beforeFrozen
afterFrozen
correlationId
```

不要记录 Secret。

---

# 94. Unit Tests

至少：

```text
reserve moves available → frozen
release moves frozen → available
consume moves frozen → position capital
partial consume
partial release
insufficient reserve rejected
negative amount rejected
currency mismatch rejected
capital invariant
utilization calculation
equity calculation
```

---

# 95. Idempotency Tests

至少：

```text
same intent reserve twice
same consumption reference twice
same release twice
```

资金只变化一次。

---

# 96. Concurrency Test

初始：

```text
available = 2000
```

两个并发：

```text
reserve 2000
reserve 2000
```

最终：

```text
one succeeds
one rejects
available = 0
frozen = 2000
```

绝不能：

```text
available = -2000
frozen = 4000
```

---

# 97. Partial Fill Test

```text
reserve 2000
consume 1200
release 800
```

最终：

```text
available restored 800
frozen = 0
positionCapital += 1200
```

---

# 98. Mode Isolation Test

```text
LIVE Portfolio
PAPER Portfolio
BACKTEST Run A
BACKTEST Run B
SHADOW Challenger
```

资金变化互不影响。

---

# 99. Snapshot Test

固定：

```text
available
frozen
positions
market valuation
```

断言：

```text
realizedPnL
unrealizedPnL
equity
capitalUtilization
```

计算一致。

---

# 100. Restart Test

持久化 Reservation 后模拟应用重启。

必须能够从 PostgreSQL 恢复：

```text
available
frozen
reservation state
```

不能因 JVM 内存丢失导致资金重新可用。

---

# 101. Implementation Tasks

## Task 1 — Define Portfolio Domain

实现：

```text
Portfolio
PortfolioStatus
PortfolioScope
PortfolioContext
PortfolioSnapshot
```

## Task 2 — Define Money/Precision Policy

统一：

```text
BigDecimal
currency
MathContext
rounding
```

## Task 3 — Implement Capital Buckets

```text
available
frozen
position
```

及 invariants。

## Task 4 — Implement CapitalReservation

支持：

```text
reserve
consume
release
partial fill
```

## Task 5 — Implement Transactional Persistence

Flyway + jOOQ：

```text
portfolio
capital_reservation
portfolio_snapshot
```

## Task 6 — Implement Concurrency Protection

数据库保证资金不能超额冻结。

## Task 7 — Implement Idempotency

按：

```text
tradingIntentId
consumption/fill reference
release reference
```

防重复。

## Task 8 — Implement Portfolio Snapshot Calculation

支持：

```text
PnL
equity
utilization
active positions
valuation status
```

## Task 9 — Implement Public API / Query

供 Strategy/Trading/UI 使用。

## Task 10 — Add Tests

覆盖：

```text
capital flow
partial fill
concurrency
idempotency
mode isolation
restart
snapshot
```

---

# 102. Acceptance Criteria

完成本规格后必须满足：

1. Account 与 Portfolio 明确分离。
2. Exchange aggregate balance 不被当作 QSP Position。
3. Portfolio 支持 availableCapital。
4. Portfolio 支持 frozenCapital。
5. Portfolio 支持 positionCapital。
6. Portfolio 支持 realizedPnL。
7. Portfolio Snapshot 支持 unrealizedPnL。
8. Portfolio Snapshot 支持 equity。
9. Portfolio Snapshot 支持 totalPnL 语义。
10. Portfolio Snapshot 支持 capitalUtilization。
11. Portfolio 支持 activePositionCount。
12. 初始 20,000 USDT 不硬编码。
13. 10 个 Position 不硬编码。
14. 2,000 USDT order amount 不硬编码。
15. 无资金只阻止新 BUY execution。
16. 无资金不停止市场数据。
17. 无资金不停止 Signal。
18. 无资金不停止已有 Position 管理。
19. 无资金不阻止 SELL。
20. Strategy BUY Decision 不因 Trading 无资金被改写。
21. Capital Reservation 原子。
22. Reserve 将 available 转 frozen。
23. Consume 将 frozen 转 position capital。
24. Release 将 frozen 返回 available。
25. Partial Fill 正确处理。
26. Reservation 有稳定 identity。
27. Reservation 可追踪 TradingIntent。
28. 同 TradingIntent 重复 Reserve 不重复冻结。
29. Consume 幂等。
30. Release 幂等。
31. 并发 Reserve 不产生负 availableCapital。
32. PostgreSQL 是资金正确性最终防线。
33. Redis 不是资金 Source of Truth。
34. 不依赖 JVM lock 保证最终正确性。
35. LIVE/PAPER/BACKTEST/SHADOW/EXPERIMENT Portfolio 隔离。
36. Backtest 不修改 Live Portfolio。
37. Shadow 不占用 Live Capital。
38. Promotion 不改变已有 Position 的 strategyVersionId。
39. Portfolio 金融值使用 BigDecimal/NUMERIC。
40. Currency 被显式建模。
41. 正常资金 Bucket 不允许负值。
42. Equity/Utilization 零分母有明确处理。
43. PortfolioSnapshot 区分 Market asOf 与 createdAt。
44. Stale valuation 可表示。
45. Public API 不提供任意 setBalance。
46. Query API 历史列表分页。
47. Capital operations 有结构化 Error Code。
48. PostgreSQL Testcontainers 测试通过。
49. Concurrent Reservation Test 通过。
50. Partial Fill Test 通过。
51. Idempotency Tests 通过。
52. Mode Isolation Test 通过。
53. Restart Recovery Test 通过。
54. Spring Modulith Architecture Test 继续通过。
55. `mvn test` / `mvn verify` 通过。

---

# 103. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Portfolio model:
- ...

Capital buckets:
- ...

Capital reservation:
- ...

Concurrency:
- ...

Idempotency:
- ...

Portfolio snapshot:
- ...

Persistence:
- ...

Public API:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-05B:
- independent Position lifecycle

Deferred to QSP-05C:
- TradingIntent
- TradeEligibility
- NO_AVAILABLE_CAPITAL mapping

Deferred to QSP-05D:
- Order / Fill
- exact partial fill integration
- fee model

Deferred to QSP-05F:
- authoritative realized/unrealized PnL formulas
- exit profit eligibility

TODO:
- ...

Blockers:
- ...
```

---

# 104. Final Constraint

QSP 的资金模型必须始终保持：

```text
Strategy Opportunity
≠
Capital Availability
≠
Exchange Balance
```

以及：

```text
Available Capital
→ Reservation
→ Frozen Capital
→ Fill
→ Position Capital
→ Position Settlement
→ Available Capital ± Realized PnL
```

所有资金变化必须：

```text
transactional
traceable
idempotent
replayable enough for audit
```

不能因为 Binance 只显示一个 BTC Balance，就丢失 QSP 独立 Position 与资本归属。

也不能因为：

```text
NO_AVAILABLE_CAPITAL
```

就停止整个策略系统。

正确行为是：

```text
stop new BUY execution
continue observing
continue evaluating
continue managing existing positions
continue SELL
```

这将成为后续独立 Position、Order/Fill、PnL 和 Live Trading 安全性的资金基础。
