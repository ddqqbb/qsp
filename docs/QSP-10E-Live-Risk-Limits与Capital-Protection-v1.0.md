# QSP-10E Live Risk Limits 与 Capital Protection v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: Live Risk Limits / Capital Protection / Exposure Guard
> / Loss Guard\
> **Primary Modules**: `portfolio`, `trading`, `account`,
> `infrastructure`\
> **Backend**: `unx`\
> **Frontend**: `unm`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-02-前端架构-v1.0.md` - `QSP-05A-Portfolio与资金模型-v1.0.md` -
> `QSP-05B-独立Position生命周期-v1.0.md` -
> `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md` -
> `QSP-05D-Order-Fill与手续费模型-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md` -
> `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md` -
> `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

10D 已经定义：

``` text
Operational Safety
=
系统事实是否可信、执行通道是否安全、是否应该收紧 Live 权限
```

10E 正式定义：

``` text
Live Risk Limits
=
即使系统技术上完全健康，
QSP 仍然最多允许使用多少资本、
建立多少风险暴露、
承受多少已实现/未实现亏损和权益回撤
```

正式链路：

``` text
StrategyDecision
→ TradingIntent
→ TradeEligibility
→ LiveRiskGuard
→ RiskAdmissionReservation
→ CapitalReservation
→ ExecutionRequest
→ Live Permission Preflight
→ Exchange Order
→ Fill
→ Portfolio / PnL
→ LiveRiskSnapshot
→ Risk Breach Detection
→ Capital Protection
```

核心原则：

> **Risk Limit 是真实资金的确定性上限，不是 Strategy
> 建议；触发资本保护后默认阻止继续增加风险，而不是自动清仓、伪造成交或修改策略决策。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
Risk Limit
≠ Strategy Signal

Risk Limit
≠ Profit Exit Rule

Risk Limit
≠ automatic stop loss

Risk Limit
≠ automatic liquidation

Risk Limit
≠ Kill Switch itself

Risk Limit
≠ exchange balance ownership

Risk Limit breach
≠ rewrite StrategyDecision

Risk Limit breach
≠ rewrite historical Fill

Risk Limit breach
≠ mark Position CLOSED

Risk Limit breach
≠ cancel existing exchange Order automatically

OPEN_POSITION
must satisfy projected post-admission risk

CLOSE_POSITION
must not be blocked merely because portfolio is already over an exposure/loss limit

Pending entry risk
must count before Fill

Concurrent admissions
must not oversubscribe risk budgets

Actual Fill
is authoritative even when it pushes a metric beyond a limit

Post-Fill breach
must protect future capital, not rewrite exchange truth

External exchange funds
must never silently increase QSP risk capacity

Risk policy changes
must be versioned and audited

Loosening risk limits
must not silently clear an existing latched capital-protection restriction

PostgreSQL
is the durable source of truth for Live risk policy, reservations, counters, breaches and high-water marks
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
LiveRiskPolicy
RiskPolicyVersion
typed risk limits
portfolio risk limits
symbol risk limits
activity limits
loss limits
per-intent risk evaluation
projected post-trade exposure
atomic risk admission
risk budget reservation
pending-entry accounting
daily risk counters
daily realized loss
daily open notional
capital utilization
minimum free capital
symbol exposure
active position limit
pending entry limit
equity high-water mark
equity drawdown
aggregate unrealized loss
LiveRiskSnapshot
risk snapshot readiness
warning threshold
hard threshold
RiskLimitDecision
RiskLimitBreach
Capital Protection latch integration
10D restriction-cause integration
policy activation
policy replacement
tightening/loosening semantics
restart recovery
midnight rollover
Fill reconciliation
risk audit
frontend risk console
SSE
Micrometer
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

V1 不实现：

``` text
automatic liquidation
automatic stop-loss order
forced Position close based on risk limit
margin/leverage risk
futures liquidation price
options Greeks
VaR
CVaR
Monte Carlo portfolio risk
correlation matrix
multi-asset covariance
dynamic Kelly sizing
AI-generated Live risk limits
AI approval of Live risk changes
automatic risk-limit loosening
per-user discretionary risk overrides
break-glass bypass of hard risk checks
withdrawal protection
asset transfer automation
multi-account netting
cross-exchange netting
complex intraday session calendars
non-UTC risk day
automatic capital injection
automatic adoption of extra exchange balance
```

------------------------------------------------------------------------

# 5. Operational Safety vs Capital Risk

10D：

``` text
Can the system safely act?
```

10E：

``` text
Even if it can act, how much risk may it take?
```

------------------------------------------------------------------------

# 6. Independent Gates

正式：

``` text
Live Permission
AND
Trade Eligibility
AND
Live Risk Eligibility
=
possible execution
```

任何一个失败：

``` text
no new exchange mutation for that OPEN
```

------------------------------------------------------------------------

# 7. Risk Does Not Replace 10D

例如：

``` text
Risk = healthy
Account = inconsistent
```

结果：

``` text
no OPEN
```

------------------------------------------------------------------------

# 8. 10D Does Not Replace Risk

例如：

``` text
Operations = NORMAL
Projected capital utilization = 100%
Limit = 80%
```

结果：

``` text
no OPEN
```

------------------------------------------------------------------------

# 9. Default Enforcement Philosophy

V1：

``` text
new risk
→ strictly bounded

existing risk
→ continue deterministic management

risk breach
→ stop adding exposure

risk-reducing exit
→ remain possible if operationally safe
```

------------------------------------------------------------------------

# 10. No Forced Stop Loss

用户策略的：

``` text
DEEP_HOLD
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

语义不因 10E 被偷偷改成：

``` text
loss threshold → SELL
```

------------------------------------------------------------------------

# 11. No Auto Liquidation

即使：

``` text
daily realized loss exceeded
equity drawdown exceeded
unrealized loss exceeded
```

V1 默认动作：

``` text
ENTRY_BLOCK
```

不是：

``` text
SELL ALL
```

------------------------------------------------------------------------

# 12. Risk-Reducing CLOSE

当 Portfolio 已超限时：

``` text
CLOSE_POSITION
```

不因以下限制而被拒绝：

``` text
max capital utilization
max active positions
max symbol exposure
max daily open notional
daily loss
drawdown
unrealized loss
```

------------------------------------------------------------------------

# 13. CLOSE Still Has Other Guards

SELL 仍必须满足：

``` text
Position sellable
quantity valid
exchange rules
UNKNOWN-order protection
account consistency
10D Live permission
10C execution safety
```

------------------------------------------------------------------------

# 14. LiveRiskPolicy

正式聚合：

``` text
LiveRiskPolicy
```

代表一个 Live Portfolio 的风险政策身份。

------------------------------------------------------------------------

# 15. LiveRiskPolicyVersion

正式配置版本：

``` text
LiveRiskPolicyVersion
├── riskPolicyVersionId
├── riskPolicyId
├── portfolioId
├── humanVersion
├── status
├── quoteAsset
├── portfolioLimits
├── symbolLimits
├── activityLimits
├── lossLimits
├── warningPolicy
├── schemaVersion
├── policyHash
├── createdAt
├── createdBy
├── activatedAt nullable
└── retiredAt nullable
```

------------------------------------------------------------------------

# 16. Policy Status

V1：

``` text
DRAFT
ACTIVE
RETIRED
```

------------------------------------------------------------------------

# 17. DRAFT

可编辑。

不能用于 Live enforcement。

------------------------------------------------------------------------

# 18. ACTIVE

不可编辑。

用于：

``` text
Live risk evaluation
```

------------------------------------------------------------------------

# 19. RETIRED

历史只读。

------------------------------------------------------------------------

# 20. One Active Policy

每个 Live Portfolio：

``` text
exactly one ACTIVE LiveRiskPolicyVersion
```

是进入正常 Live 的必要条件。

------------------------------------------------------------------------

# 21. Missing Active Policy

结果：

``` text
OPEN_POSITION blocked
```

Reason：

``` text
LIVE_RISK_POLICY_NOT_ACTIVE
```

------------------------------------------------------------------------

# 22. Policy Is Typed

V1 不实现 giant generic DSL。

使用明确类型：

``` text
PortfolioRiskLimits
SymbolRiskLimits
ActivityRiskLimits
LossRiskLimits
WarningPolicy
```

------------------------------------------------------------------------

# 23. PortfolioRiskLimits

建议：

``` text
PortfolioRiskLimits
├── maxActivePositionCount
├── maxPendingEntryCount
├── maxCapitalUtilizationRate
├── minAvailableCapitalQuote
└── maxAggregateUnrealizedLossQuote nullable
```

------------------------------------------------------------------------

# 24. SymbolRiskLimits

每个 enabled symbol：

``` text
SymbolRiskLimits
├── symbol
├── maxOpenPositionQuoteBudget
├── maxCostBasisExposureQuote
└── maxActivePositionCount nullable
```

------------------------------------------------------------------------

# 25. ActivityRiskLimits

V1：

``` text
ActivityRiskLimits
├── maxDailyOpenNotionalQuote
└── maxDailyOpenCount nullable
```

------------------------------------------------------------------------

# 26. LossRiskLimits

V1：

``` text
LossRiskLimits
├── maxDailyRealizedLossQuote
└── maxEquityDrawdownRate
```

------------------------------------------------------------------------

# 27. WarningPolicy

建议：

``` text
WarningPolicy
├── enabled
└── warningRatio
```

例如：

``` text
warningRatio = 0.80
```

表示对有明确 hard maximum 的正向消耗型 limit：

``` text
usage >= hardLimit * 0.80
→ WARNING
```

------------------------------------------------------------------------

# 28. Warning Is Not Hard Limit

WARNING：

``` text
does not reject OPEN
```

只产生：

``` text
event
metric
UI state
```

------------------------------------------------------------------------

# 29. Warning Ratio Range

必须：

``` text
0 < warningRatio < 1
```

------------------------------------------------------------------------

# 30. No Magic Defaults

业务阈值不能硬编码：

``` text
10 positions
2,000 USDT
1% loss
20% drawdown
```

这些必须来自：

``` text
ACTIVE RiskPolicyVersion
```

------------------------------------------------------------------------

# 31. Bootstrap Values

初始研究假设可以配置为：

``` text
initial capital ≈ 20,000 USDT
max active positions = 10
max open budget ≈ 2,000 USDT
```

但它们不是 Java 常量。

------------------------------------------------------------------------

# 32. Rate Storage

所有 rate：

``` text
decimal fraction
```

例如：

``` text
0.80 = 80%
0.10 = 10%
```

------------------------------------------------------------------------

# 33. Numeric Type

Java：

``` text
BigDecimal
```

DB：

``` text
NUMERIC
```

禁止：

``` text
double
float
```

处理资金/比例。

------------------------------------------------------------------------

# 34. Explicit Rounding

所有投影计算必须指定：

``` text
scale
RoundingMode
```

------------------------------------------------------------------------

# 35. Quote Asset

V1 Live Portfolio 以单一 quote asset 计价。

首个实验：

``` text
USDT
```

但模型不得写死 USDT。

------------------------------------------------------------------------

# 36. External Balance Is Not Risk Capacity

沿用 10B：

``` text
exchange USDT = 25,000
QSP Portfolio capital = 20,000
```

风险分母：

``` text
QSP Portfolio capital
```

不是：

``` text
25,000
```

------------------------------------------------------------------------

# 37. Extra Exchange Funds

额外 exchange balance：

``` text
does not increase
max exposure
capital utilization denominator
daily budget
availableCapital
```

------------------------------------------------------------------------

# 38. Portfolio Capital Identity

沿用 05F：

``` text
CostBasisCapital
=
availableCapital
+ frozenCapital
+ positionCapital
```

且：

``` text
CostBasisCapital
=
initialCapital
+ realizedPnL
```

------------------------------------------------------------------------

# 39. Equity

沿用：

``` text
Equity
=
CostBasisCapital
+ unrealizedPnL
```

------------------------------------------------------------------------

# 40. Capital Utilization

正式：

``` text
capitalUtilization
=
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

------------------------------------------------------------------------

# 41. Utilization Preconditions

分母必须：

``` text
> 0
```

否则：

``` text
risk snapshot INCONSISTENT
OPEN blocked
```

------------------------------------------------------------------------

# 42. Projected Utilization

OPEN admission 前：

``` text
projectedAvailable
=
availableCapital - requestedQuoteBudget

projectedFrozen
=
frozenCapital + requestedQuoteBudget

projectedPositionCapital
=
positionCapital
```

所以：

``` text
projectedUtilization
=
(projectedFrozen + projectedPositionCapital)
/
CostBasisCapital
```

------------------------------------------------------------------------

# 43. Max Capital Utilization

要求：

``` text
projectedUtilization
<= maxCapitalUtilizationRate
```

否则：

``` text
RISK_CAPITAL_UTILIZATION_EXCEEDED
```

------------------------------------------------------------------------

# 44. Boundary Is Inclusive

如果：

``` text
projectedUtilization == limit
```

允许。

只有：

``` text
projectedUtilization > limit
```

拒绝。

------------------------------------------------------------------------

# 45. Min Available Capital

OPEN 后必须：

``` text
projectedAvailableCapital
>= minAvailableCapitalQuote
```

------------------------------------------------------------------------

# 46. Capital Reserve

`minAvailableCapitalQuote` 是显式安全缓冲。

若不需要保留：

``` text
0
```

------------------------------------------------------------------------

# 47. No Negative Available Capital

无论 policy 如何：

``` text
projectedAvailableCapital >= 0
```

仍是基础资金不变量。

------------------------------------------------------------------------

# 48. Max Active Position Count

沿用 05B active slot：

``` text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
```

------------------------------------------------------------------------

# 49. Position Limit Source

LIVE 模式中：

``` text
maxActivePositionCount
```

的 authoritative 配置来源是：

``` text
ACTIVE LiveRiskPolicyVersion
```

不要再创建第二个 Live max-position 配置。

------------------------------------------------------------------------

# 50. Existing 05C Reason

达到上限继续使用：

``` text
POSITION_LIMIT_REACHED
```

避免同义 reason code。

------------------------------------------------------------------------

# 51. Pending Entry Count

独立限制：

``` text
maxPendingEntryCount
```

用于防止同一时刻大量尚未成交的 BUY。

------------------------------------------------------------------------

# 52. Pending Entry Definition

至少包括：

``` text
Position.state = PENDING_ENTRY
```

以及已完成 risk admission、但 Position/Order 流程尚未终态释放的 entry
reservation。

------------------------------------------------------------------------

# 53. Pending Entry Reason

``` text
RISK_PENDING_ENTRY_LIMIT_REACHED
```

------------------------------------------------------------------------

# 54. Symbol Max Open Budget

每个新 Position：

``` text
requestedQuoteBudget
<= symbol.maxOpenPositionQuoteBudget
```

------------------------------------------------------------------------

# 55. Quote Budget Includes Fee Budget

沿用 Paper/Live BUY 资金语义：

``` text
requestedQuoteBudget
```

代表 QSP 愿意为该 entry 消耗的总 quote budget。

------------------------------------------------------------------------

# 56. Per-Position Budget Is Admission Limit

如果实际 Fill 由于真实手续费估值等原因出现微小偏差：

``` text
do not rewrite Fill
```

而是：

``` text
post-fill risk observation
```

------------------------------------------------------------------------

# 57. Symbol Cost-Basis Exposure

定义：

``` text
symbolCostBasisExposure
=
Σ remaining cost basis
for active Positions of symbol
+
pending entry quote risk reservations
```

------------------------------------------------------------------------

# 58. Why Include Pending

否则两个并发 BUY 都可能看到：

``` text
current exposure below limit
```

并共同超限。

------------------------------------------------------------------------

# 59. Projected Symbol Exposure

``` text
projectedSymbolExposure
=
currentSettledSymbolCostBasis
+ currentPendingRiskReservations
+ requestedQuoteBudget
```

------------------------------------------------------------------------

# 60. Symbol Exposure Limit

要求：

``` text
projectedSymbolExposure
<= maxCostBasisExposureQuote
```

------------------------------------------------------------------------

# 61. Symbol Exposure Reason

``` text
RISK_SYMBOL_EXPOSURE_EXCEEDED
```

------------------------------------------------------------------------

# 62. Symbol Position Count

若 `SymbolRiskLimits.maxActivePositionCount` 配置：

``` text
projected symbol active position count
<= limit
```

------------------------------------------------------------------------

# 63. Symbol Count Optional

`null` 表示：

``` text
only portfolio-wide active-position limit applies
```

------------------------------------------------------------------------

# 64. Daily Risk Day

V1：

``` text
UTC calendar day
```

正式区间：

``` text
[00:00:00Z, next 00:00:00Z)
```

------------------------------------------------------------------------

# 65. No Local-Time Day

不使用：

``` text
server timezone
browser timezone
operator timezone
exchange UI timezone
```

------------------------------------------------------------------------

# 66. Risk Day Key

建议：

``` text
LocalDate in UTC
```

持久化：

``` text
risk_day
```

------------------------------------------------------------------------

# 67. Daily Open Notional

正式定义为：

``` text
DailyOpenNotionalConsumed
=
Σ actual acquisition cost
of BUY Fill portions executed in current UTC risk day
```

------------------------------------------------------------------------

# 68. Admission Needs Reserved Daily Budget

只看 Fill 不足以防并发超限。

因此：

``` text
DailyOpenNotionalReserved
```

必须计入。

------------------------------------------------------------------------

# 69. Projected Daily Open Notional

``` text
projectedDailyOpenNotional
=
consumed
+ reserved
+ requestedQuoteBudget
```

------------------------------------------------------------------------

# 70. Daily Open Limit

要求：

``` text
projectedDailyOpenNotional
<= maxDailyOpenNotionalQuote
```

------------------------------------------------------------------------

# 71. Daily Open Reason

``` text
RISK_DAILY_OPEN_NOTIONAL_EXCEEDED
```

------------------------------------------------------------------------

# 72. Daily Open Count

若启用：

``` text
consumedOpenCount
+ reservedOpenCount
+ 1
<= maxDailyOpenCount
```

------------------------------------------------------------------------

# 73. Daily Count Meaning

一次逻辑：

``` text
OPEN_POSITION TradingIntent
```

最多消费一次 count reservation。

不能按 Fill 数量重复计数。

------------------------------------------------------------------------

# 74. Daily Count Reason

``` text
RISK_DAILY_OPEN_COUNT_EXCEEDED
```

------------------------------------------------------------------------

# 75. RiskAdmissionReservation

为了并发安全，定义：

``` text
RiskAdmissionReservation
├── riskReservationId
├── portfolioId
├── tradingIntentId
├── executionRequestId nullable
├── riskPolicyVersionId
├── riskDay
├── symbol
├── reservedQuoteBudget
├── reservedOpenCount
├── status
├── createdAt
├── consumedAt nullable
├── releasedAt nullable
└── rowVersion
```

------------------------------------------------------------------------

# 76. Reservation Status

V1：

``` text
RESERVED
PARTIALLY_CONSUMED
CONSUMED
RELEASED
```

------------------------------------------------------------------------

# 77. One Reservation Per OPEN Intent

唯一约束：

``` text
tradingIntentId
```

------------------------------------------------------------------------

# 78. No Reservation For HOLD

``` text
HOLD
SKIP
NO_ACTION
```

无 risk reservation。

------------------------------------------------------------------------

# 79. CLOSE Does Not Reserve Open Budget

CLOSE 不消费：

``` text
daily open notional
new position slot
entry exposure budget
```

------------------------------------------------------------------------

# 80. Reservation Is Not CapitalReservation

正式区分：

``` text
RiskAdmissionReservation
= risk budget claim

CapitalReservation
= actual QSP capital claim
```

------------------------------------------------------------------------

# 81. Both Must Succeed

OPEN admission：

``` text
risk reservation
AND
capital reservation
AND
Position PENDING_ENTRY creation
```

必须形成一致事务语义。

------------------------------------------------------------------------

# 82. Atomic Admission

建议在同一短 DB transaction 中：

``` text
lock/read portfolio risk counters
evaluate projected limits
reserve risk budget
reserve capital
allocate PositionId
persist PENDING_ENTRY
persist/advance TradingIntent admission
commit
```

------------------------------------------------------------------------

# 83. No Exchange Call In Admission Transaction

严格禁止。

------------------------------------------------------------------------

# 84. Admission Failure

任一检查失败：

``` text
no risk reservation
no capital reservation
no Position creation
no ExecutionRequest
```

或事务整体 rollback。

------------------------------------------------------------------------

# 85. Concurrency

两个并发 OPEN：

``` text
cannot both consume the same remaining risk capacity
```

------------------------------------------------------------------------

# 86. DB Coordination

使用：

``` text
row-level lock
optimistic version
atomic update
unique constraints
```

之一或组合。

不能只靠：

``` text
synchronized
```

------------------------------------------------------------------------

# 87. Risk Counter

建议：

``` text
LiveRiskDailyCounter
├── portfolioId
├── riskDay
├── openNotionalConsumed
├── openNotionalReserved
├── openCountConsumed
├── openCountReserved
├── realizedPnLBaseline
├── currentDailyRealizedPnL
├── rowVersion
└── updatedAt
```

------------------------------------------------------------------------

# 88. Daily Counter Source

counter 是：

``` text
durable projection
```

必须可由 authoritative facts 重建。

------------------------------------------------------------------------

# 89. Open Notional Consume

BUY Fill 后：

``` text
reserved amount
→ actual acquisition cost consumed
```

------------------------------------------------------------------------

# 90. Partial BUY Fill

reservation 不能在第一笔 partial Fill 后全部释放。

保持足够预算覆盖：

``` text
remaining possible entry execution
```

------------------------------------------------------------------------

# 91. Final FILLED

最终：

``` text
consume actual acquisition cost
release unused reserved budget
```

------------------------------------------------------------------------

# 92. Partial Fill + Cancel

``` text
consume actual filled acquisition cost
release unfilled remainder
```

------------------------------------------------------------------------

# 93. REJECTED Before Fill

``` text
release all risk reservation
```

------------------------------------------------------------------------

# 94. UNKNOWN Order

``` text
do not release risk reservation
```

直到 10C recovery 确认终态。

------------------------------------------------------------------------

# 95. Why UNKNOWN Keeps Reservation

否则：

``` text
unknown BUY may actually be live/filled
+ released budget
+ second BUY
= double exposure
```

------------------------------------------------------------------------

# 96. Risk Reservation Recovery

应用重启：

``` text
load non-terminal reservations
correlate Order/ExecutionRequest
query/recover if needed
```

------------------------------------------------------------------------

# 97. No TTL Blind Release

risk reservation 不能仅因时间过去：

``` text
auto release
```

------------------------------------------------------------------------

# 98. Daily Boundary With Pending Order

若 BUY 在 23:59 UTC admission，次日成交：

V1 风险预算归属：

``` text
admission risk day for reserved capacity
actual Fill consumption by Fill.executedAt risk day
```

------------------------------------------------------------------------

# 99. Midnight Transfer

跨日 pending reservation 必须：

``` text
move/re-reserve outstanding capacity
into new risk day
```

在释放旧日 reservation 前完成新日原子保护。

------------------------------------------------------------------------

# 100. Midnight Failure

若新日 limit 无法容纳 pending entry：

``` text
do not fabricate cancellation
do not release protection
```

触发：

``` text
risk incident / entry block
```

并由 Order lifecycle 决定后续。

------------------------------------------------------------------------

# 101. No New BUY During Counter Rollover Inconsistency

如果 daily counter rollover 未完成：

``` text
OPEN blocked
```

------------------------------------------------------------------------

# 102. Daily Realized PnL

定义：

``` text
dailyRealizedPnL
=
Portfolio.realizedPnL(now)
-
Portfolio.realizedPnL(at UTC day start)
```

------------------------------------------------------------------------

# 103. Daily Realized Loss

``` text
dailyRealizedLoss
=
max(0, -dailyRealizedPnL)
```

------------------------------------------------------------------------

# 104. Max Daily Realized Loss

硬限制：

``` text
dailyRealizedLoss
<= maxDailyRealizedLossQuote
```

------------------------------------------------------------------------

# 105. Breach Condition

``` text
dailyRealizedLoss > limit
```

才 breach。

等于 limit：

``` text
not yet exceeded
```

但任何新 OPEN 仍需 projected checks；可选择 policy 明确是否边界时阻止。

V1 统一：

``` text
hard maximum is inclusive
```

------------------------------------------------------------------------

# 106. Daily Loss Does Not Reject SELL

即使 daily loss 已超限：

``` text
risk-reducing CLOSE remains risk-eligible
```

------------------------------------------------------------------------

# 107. Daily Loss Breach Action

默认：

``` text
ENTRY_BLOCK
```

并创建：

``` text
LiveRiskBreach
```

------------------------------------------------------------------------

# 108. Daily Loss Day Reset

UTC 新日：

``` text
dailyRealizedLoss metric resets
```

------------------------------------------------------------------------

# 109. Day Reset Does Not Auto Re-Arm

若昨日 breach 已触发 10D latched restriction：

``` text
new day
≠ automatic resume
```

------------------------------------------------------------------------

# 110. Equity High-Water Mark

定义：

``` text
LiveEquityHighWaterMark
```

属于：

``` text
Portfolio Live history
```

不是某个 RiskPolicyVersion。

------------------------------------------------------------------------

# 111. Why Policy-Independent HWM

更换 policy 不应：

``` text
reset drawdown history
```

------------------------------------------------------------------------

# 112. HWM Initialization

首次正式 Live 风险基线：

``` text
highWaterMark = initial trustworthy Portfolio equity
```

通常等于：

``` text
initialCapital
```

若存在已实现/未实现事实，则使用一致快照。

------------------------------------------------------------------------

# 113. HWM Update

当：

``` text
LiveRiskSnapshot.status = READY
currentEquity > highWaterMark
```

则：

``` text
highWaterMark = currentEquity
```

------------------------------------------------------------------------

# 114. HWM Monotonic

V1：

``` text
never decreases
```

------------------------------------------------------------------------

# 115. No HWM Update From Stale Snapshot

``` text
STALE
NOT_READY
INCONSISTENT
```

不得更新 HWM。

------------------------------------------------------------------------

# 116. External Funds Do Not Raise HWM

因为：

``` text
external exchange funds
≠ QSP Portfolio equity
```

------------------------------------------------------------------------

# 117. Equity Drawdown

``` text
equityDrawdownQuote
=
max(0, highWaterMark - currentEquity)
```

------------------------------------------------------------------------

# 118. Equity Drawdown Rate

当：

``` text
highWaterMark > 0
```

``` text
equityDrawdownRate
=
equityDrawdownQuote / highWaterMark
```

------------------------------------------------------------------------

# 119. Invalid HWM

若：

``` text
highWaterMark <= 0
```

则：

``` text
LiveRiskSnapshot = INCONSISTENT
OPEN blocked
```

------------------------------------------------------------------------

# 120. Max Equity Drawdown

要求：

``` text
equityDrawdownRate
<= maxEquityDrawdownRate
```

------------------------------------------------------------------------

# 121. Drawdown Breach Action

默认：

``` text
ENTRY_BLOCK
```

------------------------------------------------------------------------

# 122. Drawdown Recovery

若后续 equity 回升到阈值内：

``` text
breach condition may become RECOVERED
```

但：

``` text
10D latched restriction remains
```

直到显式 re-arm。

------------------------------------------------------------------------

# 123. Aggregate Unrealized Loss

定义：

``` text
aggregateUnrealizedLossQuote
=
max(0, -Portfolio.unrealizedPnL)
```

------------------------------------------------------------------------

# 124. Optional Limit

`maxAggregateUnrealizedLossQuote = null`：

``` text
disabled
```

------------------------------------------------------------------------

# 125. Why Optional

QSP V1 允许：

``` text
DEEP_HOLD
```

因此未实现亏损限制必须是显式 policy，而不是隐藏默认止损。

------------------------------------------------------------------------

# 126. Unrealized Loss Breach

若启用并超限：

``` text
ENTRY_BLOCK
```

不是：

``` text
forced SELL
```

------------------------------------------------------------------------

# 127. Valuation Source

沿用 05F：

``` text
latest accepted CLOSED Kline close
```

用于 Portfolio unrealized PnL。

10E 不另造第二套 mark-price 估值。

------------------------------------------------------------------------

# 128. Stale Valuation

若 market valuation stale：

``` text
risk snapshot STALE
```

OPEN blocked。

------------------------------------------------------------------------

# 129. No Future Price

Risk snapshot 只能使用：

``` text
facts available as of evaluatedAt
```

------------------------------------------------------------------------

# 130. LiveRiskSnapshot

建议：

``` text
LiveRiskSnapshot
├── riskSnapshotId
├── portfolioId
├── riskPolicyVersionId
├── status
├── asOf
├── portfolioRevision
├── accountReconciliationRevision
├── marketDataAsOf
├── costBasisCapital
├── availableCapital
├── frozenCapital
├── positionCapital
├── capitalUtilization
├── activePositionCount
├── pendingEntryCount
├── symbolExposures
├── dailyOpenNotionalConsumed
├── dailyOpenNotionalReserved
├── dailyOpenCountConsumed
├── dailyOpenCountReserved
├── dailyRealizedPnL
├── dailyRealizedLoss
├── unrealizedPnL
├── aggregateUnrealizedLoss
├── equity
├── equityHighWaterMark
├── equityDrawdownQuote
├── equityDrawdownRate
├── warningStates
├── hardBreachStates
├── snapshotHash
└── createdAt
```

------------------------------------------------------------------------

# 131. Snapshot Status

V1：

``` text
READY
NOT_READY
STALE
INCONSISTENT
```

------------------------------------------------------------------------

# 132. READY

所有 OPEN 所需风险事实：

``` text
present
fresh
internally consistent
```

------------------------------------------------------------------------

# 133. NOT_READY

例如：

``` text
active policy missing
initial HWM not established
daily counter not initialized
```

------------------------------------------------------------------------

# 134. STALE

例如：

``` text
portfolio projection old
valuation market data stale
account reconciliation too old
```

------------------------------------------------------------------------

# 135. INCONSISTENT

例如：

``` text
negative impossible capital
reservation > logical capacity
counter mismatch
HWM invalid
Position cost basis conservation broken
```

------------------------------------------------------------------------

# 136. Non-READY Snapshot

``` text
OPEN_POSITION denied
```

------------------------------------------------------------------------

# 137. Non-READY Does Not Auto Block Safe CLOSE

CLOSE 继续由：

``` text
10D/10C/Position safety
```

判断。

------------------------------------------------------------------------

# 138. Snapshot Hash

`LiveRiskSnapshot` 可计算：

``` text
snapshotHash
```

用于审计。

不用于研究 determinism。

------------------------------------------------------------------------

# 139. Snapshot Hash Inputs

包含：

``` text
policy version/hash
portfolio revision
risk day
counters
HWM
economic metrics
symbol exposure
status
```

排除：

``` text
UUID
createdAt
thread
host
```

------------------------------------------------------------------------

# 140. Snapshot Persistence

不需要每个 market tick 都持久化完整 snapshot。

V1 推荐在：

``` text
risk-relevant event
OPEN admission
Fill
Position transition
PnL update
policy activation
day rollover
reconciliation completion
hard breach
```

时持久化/刷新。

------------------------------------------------------------------------

# 141. LiveRiskGuard

核心接口建议：

``` java
public interface LiveRiskGuard {
    RiskLimitDecision evaluateOpen(
        LiveRiskEvaluationContext context
    );

    RiskLimitDecision evaluateClose(
        LiveRiskEvaluationContext context
    );
}
```

------------------------------------------------------------------------

# 142. RiskLimitDecision

建议：

``` text
RiskLimitDecision
├── decision
├── primaryReasonCode
├── violations
├── warnings
├── riskPolicyVersionId
├── riskSnapshotId
├── evaluatedAt
└── evidence
```

------------------------------------------------------------------------

# 143. Decision

``` text
ALLOW
ALLOW_WITH_WARNING
REJECT
```

------------------------------------------------------------------------

# 144. Violations

每项：

``` text
RiskLimitViolation
├── limitType
├── scope
├── actualValue
├── projectedValue nullable
├── limitValue
├── unit
├── severity
└── reasonCode
```

------------------------------------------------------------------------

# 145. Deterministic Ordering

多项 violation：

``` text
stable priority
then limitType
then scope
```

------------------------------------------------------------------------

# 146. Primary Reason

按固定优先级选择。

不能依赖：

``` text
HashMap iteration order
```

------------------------------------------------------------------------

# 147. Recommended Priority

V1：

``` text
RISK_SNAPSHOT_NOT_READY
RISK_SNAPSHOT_INCONSISTENT
RISK_DAILY_REALIZED_LOSS_EXCEEDED
RISK_EQUITY_DRAWDOWN_EXCEEDED
RISK_AGGREGATE_UNREALIZED_LOSS_EXCEEDED
POSITION_LIMIT_REACHED
RISK_PENDING_ENTRY_LIMIT_REACHED
RISK_CAPITAL_UTILIZATION_EXCEEDED
RISK_MIN_AVAILABLE_CAPITAL_VIOLATED
RISK_SYMBOL_EXPOSURE_EXCEEDED
RISK_OPEN_BUDGET_EXCEEDED
RISK_DAILY_OPEN_NOTIONAL_EXCEEDED
RISK_DAILY_OPEN_COUNT_EXCEEDED
```

------------------------------------------------------------------------

# 148. Reason Codes

正式建议：

``` text
LIVE_RISK_POLICY_NOT_ACTIVE
LIVE_RISK_POLICY_INVALID
LIVE_RISK_SNAPSHOT_NOT_READY
LIVE_RISK_SNAPSHOT_STALE
LIVE_RISK_SNAPSHOT_INCONSISTENT
RISK_OPEN_BUDGET_EXCEEDED
RISK_PENDING_ENTRY_LIMIT_REACHED
RISK_CAPITAL_UTILIZATION_EXCEEDED
RISK_MIN_AVAILABLE_CAPITAL_VIOLATED
RISK_SYMBOL_EXPOSURE_EXCEEDED
RISK_SYMBOL_POSITION_LIMIT_REACHED
RISK_DAILY_OPEN_NOTIONAL_EXCEEDED
RISK_DAILY_OPEN_COUNT_EXCEEDED
RISK_DAILY_REALIZED_LOSS_EXCEEDED
RISK_EQUITY_DRAWDOWN_EXCEEDED
RISK_AGGREGATE_UNREALIZED_LOSS_EXCEEDED
RISK_WARNING_THRESHOLD_REACHED
RISK_RESERVATION_CONFLICT
RISK_RESERVATION_NOT_FOUND
RISK_RESERVATION_ALREADY_TERMINAL
RISK_DAILY_COUNTER_NOT_READY
RISK_DAILY_ROLLOVER_IN_PROGRESS
RISK_HIGH_WATER_MARK_NOT_READY
RISK_POLICY_CHANGED_BEFORE_EXECUTION
RISK_POST_FILL_LIMIT_BREACH
```

------------------------------------------------------------------------

# 149. Reuse Existing Reasons

语义完全相同时继续使用：

``` text
POSITION_LIMIT_REACHED
NO_AVAILABLE_CAPITAL
```

不要制造同义 code。

------------------------------------------------------------------------

# 150. TradeEligibility Integration

05C `TradeEligibilityService` 增加 Live 风险步骤：

``` text
basic intent validation
→ position/capital checks
→ LiveRiskGuard
→ atomic admission
```

------------------------------------------------------------------------

# 151. StrategyDecision Remains Immutable

例如：

``` text
Decision = BUY
Risk = REJECT
```

数据库仍保留：

``` text
BUY
```

Execution 结果是：

``` text
not admitted
```

------------------------------------------------------------------------

# 152. TradingIntent Remains Auditable

被 risk 拒绝的 Intent：

``` text
persist
```

带：

``` text
eligibility/risk reason
```

------------------------------------------------------------------------

# 153. No Automatic Retry

因 risk limit 被拒绝的 OPEN：

``` text
do not automatically retry later
```

未来需要新的策略触发/Intent。

------------------------------------------------------------------------

# 154. Why No Retry

否则：

``` text
old BUY intent
```

可能在市场环境完全不同后突然执行。

------------------------------------------------------------------------

# 155. Pre-Execution Risk Check

即使 admission 已通过：

``` text
ExecutionRequest
```

真正送 Binance 前仍检查：

``` text
current ACTIVE policy
current hard portfolio breaches
10D effective permission
```

------------------------------------------------------------------------

# 156. Policy Changed Before Send

如果新 policy 更严格且当前 request 不再允许：

``` text
do not send
```

Reason：

``` text
RISK_POLICY_CHANGED_BEFORE_EXECUTION
```

------------------------------------------------------------------------

# 157. Reservation After Preflight Reject

如果尚未产生 exchange side effect：

``` text
release risk reservation
release capital reservation
recover PENDING_ENTRY according to trading lifecycle
```

------------------------------------------------------------------------

# 158. Policy Loosened Before Send

可以继续，但：

``` text
must still pass all current checks
```

------------------------------------------------------------------------

# 159. Already Sent Order

policy change：

``` text
does not pretend Order can be unsent
```

继续 10C lifecycle。

------------------------------------------------------------------------

# 160. Post-Fill Risk Evaluation

每次 authoritative Fill：

``` text
update portfolio
update reservation/counter
update PnL
recompute risk
detect hard breaches
```

------------------------------------------------------------------------

# 161. Actual Fill Wins

如果真实 Fill 导致：

``` text
capital utilization > limit
```

不能：

``` text
truncate Fill
change quantity
change price
```

------------------------------------------------------------------------

# 162. Post-Fill Response

``` text
persist breach
block future OPEN
continue position management
```

------------------------------------------------------------------------

# 163. LiveRiskBreach

正式：

``` text
LiveRiskBreach
├── riskBreachId
├── breachKey
├── portfolioId
├── riskPolicyVersionId
├── limitType
├── scope
├── status
├── severity
├── actualValue
├── limitValue
├── firstDetectedAt
├── lastObservedAt
├── recoveredAt nullable
├── closedAt nullable
├── riskSnapshotId
├── operationalIncidentId nullable
├── restrictionCauseId nullable
├── evidence
└── rowVersion
```

------------------------------------------------------------------------

# 164. Breach Status

V1：

``` text
OPEN
ACKNOWLEDGED
RECOVERED
CLOSED
```

------------------------------------------------------------------------

# 165. OPEN

当前 hard breach 存在。

------------------------------------------------------------------------

# 166. ACKNOWLEDGED

operator 已看到。

breach 仍存在。

------------------------------------------------------------------------

# 167. RECOVERED

当前 metric 已回到阈值内。

但：

``` text
capital protection may remain latched
```

------------------------------------------------------------------------

# 168. CLOSED

完成：

``` text
risk review
10D re-arm/closure
```

------------------------------------------------------------------------

# 169. Breach Key

建议：

``` text
{portfolioId}:{limitType}:{scope}:{riskEpisode}
```

实现可使用稳定 episode key。

------------------------------------------------------------------------

# 170. Active Breach Dedup

同一 active limit/scope：

``` text
update lastObservedAt/actual/evidence
```

不要每根 Kline 新建 breach。

------------------------------------------------------------------------

# 171. New Breach Episode

CLOSED 后再次超限：

``` text
new riskBreachId
```

------------------------------------------------------------------------

# 172. Warning Is Not Breach

warning 记录：

``` text
RiskLimitWarningEvent
```

可投影，不必创建 `LiveRiskBreach`。

------------------------------------------------------------------------

# 173. Capital Protection

Portfolio-level hard breach 触发：

``` text
Capital Protection
```

V1 默认 operational response：

``` text
10D OperationalRestrictionCause
sourceType = RISK_LIMIT
requestedOverlay = ENTRY_BLOCK
```

------------------------------------------------------------------------

# 174. Per-Intent Oversize Is Not Global Incident

例如单个 BUY 请求：

``` text
2,500
```

而单笔上限：

``` text
2,000
```

仅：

``` text
reject that Intent
```

默认不创建全局 Incident。

------------------------------------------------------------------------

# 175. Portfolio-Level Breach Is Global Protection

以下属于 portfolio-level hard breach：

``` text
daily realized loss
equity drawdown
aggregate unrealized loss
post-fill capital utilization
persistent exposure inconsistency
```

触发：

``` text
ENTRY_BLOCK
```

------------------------------------------------------------------------

# 176. Daily Budget Exhaustion

`maxDailyOpenNotional` 被单个新 Intent 触碰：

``` text
reject that OPEN
```

若已完全耗尽：

``` text
future OPEN naturally rejected
```

不要求创建高危 Incident。

------------------------------------------------------------------------

# 177. Loss Breach Requires Incident

以下默认创建 10D Incident：

``` text
RISK_DAILY_REALIZED_LOSS_EXCEEDED
RISK_EQUITY_DRAWDOWN_EXCEEDED
RISK_AGGREGATE_UNREALIZED_LOSS_EXCEEDED
RISK_POST_FILL_LIMIT_BREACH
```

------------------------------------------------------------------------

# 178. 10D Integration

10E 不复制：

``` text
Kill Switch
Incident lifecycle
Re-Arm
OperationalSafetyOverlay
```

而是通过 Public API/Event 接入 10D。

------------------------------------------------------------------------

# 179. Immediate Risk Guard

即使 10D incident event 尚未消费：

``` text
LiveRiskGuard
```

也必须立即拒绝新的 OPEN。

------------------------------------------------------------------------

# 180. No Async Safety Gap

不能依赖：

``` text
event eventually creates ENTRY_BLOCK
```

才停止新开仓。

------------------------------------------------------------------------

# 181. Risk Breach Event

after commit：

``` text
LiveRiskHardBreachDetectedEvent
```

------------------------------------------------------------------------

# 182. Recovery Event

``` text
LiveRiskBreachRecoveredEvent
```

------------------------------------------------------------------------

# 183. Recovery Does Not Clear 10D Latch

10D 根据其规则：

``` text
operator/evidence-gated re-arm
```

------------------------------------------------------------------------

# 184. Daily Loss Recovery

新 UTC day 使 metric 回到阈值内：

``` text
breach → RECOVERED
```

但 restriction 仍可保持。

------------------------------------------------------------------------

# 185. Drawdown Recovery

equity 回升：

``` text
breach → RECOVERED
```

不自动 resume。

------------------------------------------------------------------------

# 186. Unrealized Loss Recovery

市场回升：

``` text
breach → RECOVERED
```

不自动 resume。

------------------------------------------------------------------------

# 187. Policy Activation

命令：

``` text
ActivateLiveRiskPolicyVersionCommand
```

------------------------------------------------------------------------

# 188. Activation Preconditions

至少：

``` text
status = DRAFT
valid schema
all required limits present
all values positive/non-negative as appropriate
rates in valid range
all enabled Live symbols covered
portfolio/quote asset match
policy hash valid
no duplicate humanVersion
```

------------------------------------------------------------------------

# 189. Required Limits

V1 ACTIVE policy 必须有：

``` text
maxActivePositionCount
maxPendingEntryCount
maxCapitalUtilizationRate
minAvailableCapitalQuote
per-symbol maxOpenPositionQuoteBudget
per-symbol maxCostBasisExposureQuote
maxDailyOpenNotionalQuote
maxDailyRealizedLossQuote
maxEquityDrawdownRate
```

`maxAggregateUnrealizedLossQuote` 可 null。

------------------------------------------------------------------------

# 190. Validation Relationships

必须满足：

``` text
maxActivePositionCount >= 1
maxPendingEntryCount >= 1
maxPendingEntryCount <= maxActivePositionCount

0 < maxCapitalUtilizationRate <= 1

minAvailableCapitalQuote >= 0

maxOpenPositionQuoteBudget > 0
maxCostBasisExposureQuote > 0
maxOpenPositionQuoteBudget <= maxCostBasisExposureQuote

maxDailyOpenNotionalQuote > 0
maxDailyRealizedLossQuote > 0

0 < maxEquityDrawdownRate < 1
```

------------------------------------------------------------------------

# 191. Portfolio Feasibility

激活时检查：

``` text
minAvailableCapitalQuote
< current CostBasisCapital
```

否则 policy 无法正常开仓。

------------------------------------------------------------------------

# 192. Exposure Feasibility

至少：

``` text
maxOpenPositionQuoteBudget
<= current deployable capital envelope
```

可允许 policy 更小。

------------------------------------------------------------------------

# 193. Policy Hash

使用：

``` text
canonical serialization
+ SHA-256
```

------------------------------------------------------------------------

# 194. Policy Hash Excludes

``` text
UUID
createdAt
createdBy
activatedAt
```

------------------------------------------------------------------------

# 195. Policy Hash Includes

``` text
schemaVersion
quoteAsset
all typed limit values
all symbol scopes
warning policy
```

------------------------------------------------------------------------

# 196. Immutable After Activation

ACTIVE：

``` text
no field mutation
```

变更必须：

``` text
new version
```

------------------------------------------------------------------------

# 197. Tightening vs Loosening

policy replacement 要计算：

``` text
RiskPolicyChangeClassification
```

------------------------------------------------------------------------

# 198. TIGHTENING

新 policy 在至少一个维度更严格，且没有任何维度更宽松。

------------------------------------------------------------------------

# 199. LOOSENING

至少一个维度扩大允许风险。

------------------------------------------------------------------------

# 200. MIXED

同时有：

``` text
tightening
and loosening
```

------------------------------------------------------------------------

# 201. SAME

经济语义相同。

------------------------------------------------------------------------

# 202. Tightening Activation

可立即激活，但必须：

``` text
audit
recompute current risk
```

------------------------------------------------------------------------

# 203. Tightening Can Create Immediate Breach

若当前 Portfolio 已超过新 limit：

``` text
new policy ACTIVE
→ hard breach
→ ENTRY_BLOCK
```

不回滚历史 Position。

------------------------------------------------------------------------

# 204. Loosening Activation

必须：

``` text
LIVE_ADMIN
reason
audit
explicit confirmation
```

------------------------------------------------------------------------

# 205. Loosening Does Not Clear Existing Latch

即使新 policy 让 metric 不再超限：

``` text
10D restriction remains
```

直到 re-arm。

------------------------------------------------------------------------

# 206. Mixed Change

按：

``` text
LOOSENING safety requirements
```

处理。

------------------------------------------------------------------------

# 207. Same Change

若 policyHash 相同：

``` text
reject duplicate semantic version
```

或显式 no-op。

V1 推荐：

``` text
reject
```

------------------------------------------------------------------------

# 208. No AI Activation

AI 可建议 DRAFT。

AI 不可：

``` text
activate
loosen
re-arm
```

------------------------------------------------------------------------

# 209. Policy Version and Existing Reservation

旧 policy 下已 RESERVED、尚未发送的 OPEN：

``` text
final preflight uses current ACTIVE policy
```

------------------------------------------------------------------------

# 210. Existing Filled Position

新 policy 不会：

``` text
resize
close
rewrite
```

已有 Position。

------------------------------------------------------------------------

# 211. Policy History

正式保留：

``` text
which policy admitted each OPEN
```

在：

``` text
RiskAdmissionReservation.riskPolicyVersionId
```

------------------------------------------------------------------------

# 212. Execution Audit

ExecutionRequest/Order evidence 可记录：

``` text
riskPolicyVersionId
riskSnapshotId
riskReservationId
```

------------------------------------------------------------------------

# 213. High-Water Mark Persistence

建议表：

``` text
live_equity_high_water_mark
```

------------------------------------------------------------------------

# 214. HWM Fields

``` text
portfolioId
quoteAsset
highWaterMarkEquity
establishedAt
lastRaisedAt
sourceRiskSnapshotId
rowVersion
```

------------------------------------------------------------------------

# 215. HWM Update Concurrency

使用原子：

``` text
max(currentHwm, candidateEquity)
```

------------------------------------------------------------------------

# 216. HWM Cannot Be Lowered By Policy API

V1 无：

``` text
ResetHighWaterMarkCommand
```

------------------------------------------------------------------------

# 217. Capital Injection Deferred

若未来支持增加 QSP managed capital：

``` text
must separately define HWM adjustment semantics
```

10E v1 不实现。

------------------------------------------------------------------------

# 218. Capital Withdrawal Deferred

同理。

------------------------------------------------------------------------

# 219. Daily Counter Initialization

每个 UTC risk day：

``` text
create counter lazily or scheduled
```

但创建必须幂等。

------------------------------------------------------------------------

# 220. Day-Start Realized Baseline

需要记录：

``` text
realizedPnLBaseline
```

------------------------------------------------------------------------

# 221. App Down At Midnight

恢复后不能假定：

``` text
baseline = current realizedPnL
```

否则会丢失停机期间 Fill。

------------------------------------------------------------------------

# 222. Baseline Reconstruction

从 authoritative：

``` text
Fill
Position realized PnL ledger
Portfolio accounting ledger
```

按 `executedAt` 重建。

------------------------------------------------------------------------

# 223. ExecutedAt Is Economic Time

daily realized/open notional 归属使用：

``` text
Fill.executedAt
```

不是：

``` text
receivedAt
```

------------------------------------------------------------------------

# 224. Late Fill Arrival

次日收到昨日 executed Fill：

``` text
update yesterday risk-day facts
```

并重新评估：

``` text
whether yesterday breach should have existed
```

------------------------------------------------------------------------

# 225. Late Fill Cannot Time-Travel Execution

历史 breach 可补记。

不能：

``` text
pretend yesterday's system already blocked an order
```

------------------------------------------------------------------------

# 226. Current Protection After Late Fill

若 late Fill 说明风险事实仍影响当前资本：

``` text
recompute current risk
```

必要时现在触发保护。

------------------------------------------------------------------------

# 227. Daily Counter Corrections

correction 必须：

``` text
auditable
derived from authoritative Fill
```

------------------------------------------------------------------------

# 228. No Manual Counter Edit

V1 不提供：

``` text
set daily loss = 0
set open notional = 0
```

------------------------------------------------------------------------

# 229. Reconciliation

10B reconciliation 完成后：

``` text
risk projection must reconcile
```

------------------------------------------------------------------------

# 230. Risk Reconciliation Checks

至少：

``` text
QSP active Position cost basis
capital reservation
risk reservation
daily counters
managed asset coverage
Portfolio capital identity
```

------------------------------------------------------------------------

# 231. Reconciliation Mismatch

``` text
LiveRiskSnapshot = INCONSISTENT
OPEN blocked
```

并可触发 10D：

``` text
EXECUTION_HALT / ACCOUNT_QUARANTINE
```

如果属于事实可信性问题。

------------------------------------------------------------------------

# 232. Risk vs Operational Severity

纯粹超过正常风险阈值：

``` text
ENTRY_BLOCK
```

事实不可信：

``` text
10D may escalate further
```

------------------------------------------------------------------------

# 233. Risk Snapshot Freshness

配置：

``` text
qsp.live.risk.max-snapshot-age
```

------------------------------------------------------------------------

# 234. Snapshot Freshness Is Not Market Freshness Replacement

仍使用：

``` text
MarketReadiness
```

------------------------------------------------------------------------

# 235. Risk Snapshot Trigger

推荐 event-driven：

``` text
PortfolioUpdated
PositionUpdated
OrderFilled
CapitalReservationChanged
RiskReservationChanged
Market valuation update
RiskPolicyActivated
AccountReconciled
UTC day rollover
```

------------------------------------------------------------------------

# 236. No Tick-Level Overengineering

15m strategy V1 不需要每个 trade tick 重算完整风险。

但：

``` text
Fill
admission
preflight
```

必须即时。

------------------------------------------------------------------------

# 237. Warning Evaluation

对于 maximum 型 limit：

``` text
usageRatio = current/projected / hardLimit
```

若：

``` text
usageRatio >= warningRatio
and <= 1
```

产生 warning。

------------------------------------------------------------------------

# 238. Min Available Warning

对于 minimum 型：

``` text
available headroom
```

使用独立逻辑，不反转错误。

建议：

``` text
warning when projectedAvailable
<= minAvailable + warningBuffer
```

V1 可只对 maximum 型做统一 warning。

------------------------------------------------------------------------

# 239. V1 Warning Simplification

正式：

``` text
warningRatio applies only to maximum-type limits
```

`minAvailableCapitalQuote` 不要求 warning。

------------------------------------------------------------------------

# 240. Warning Dedup

同 limit/scope：

``` text
do not emit every evaluation
```

使用：

``` text
entered warning
exited warning
```

状态变化事件。

------------------------------------------------------------------------

# 241. Warning Events

``` text
LiveRiskWarningEnteredEvent
LiveRiskWarningClearedEvent
```

------------------------------------------------------------------------

# 242. Hard Breach Events

``` text
LiveRiskHardBreachDetectedEvent
LiveRiskHardBreachRecoveredEvent
LiveRiskBreachClosedEvent
```

------------------------------------------------------------------------

# 243. Policy Events

``` text
LiveRiskPolicyVersionActivatedEvent
LiveRiskPolicyVersionRetiredEvent
```

------------------------------------------------------------------------

# 244. Reservation Events

通常不需要跨模块广播每个 reservation。

必要事实通过：

``` text
Trading/Portfolio Public API
```

查询。

------------------------------------------------------------------------

# 245. Module Ownership

推荐：

``` text
portfolio
├── LiveRiskPolicy
├── LiveRiskSnapshot
├── HWM
├── daily counters
├── risk calculations
└── breach facts

trading
├── TradingIntent
├── TradeEligibility
├── admission orchestration
└── RiskAdmissionReservation integration

account
└── reconciliation facts

infrastructure
└── persistence / clock / metrics
```

------------------------------------------------------------------------

# 246. No `risk` Giant Module V1

沿用项目原则：

``` text
do not create a giant generic risk microservice/module
```

10E 能力优先放在：

``` text
portfolio + trading
```

边界内。

------------------------------------------------------------------------

# 247. Public API Boundary

`trading` 不得直接访问：

``` text
portfolio.internal repository
```

------------------------------------------------------------------------

# 248. Suggested Portfolio API

``` text
GetLiveRiskPolicyQuery
GetLiveRiskSnapshotQuery
EvaluateLiveOpenRiskCommand/Query
ReserveLiveRiskBudgetCommand
ConsumeLiveRiskReservationCommand
ReleaseLiveRiskReservationCommand
GetLiveRiskBreachesQuery
ActivateLiveRiskPolicyVersionCommand
```

具体可按 Modulith 边界调整。

------------------------------------------------------------------------

# 249. Prefer One Atomic Admission Facade

为避免：

``` text
evaluate
→ race
→ reserve
```

推荐 Public API 提供：

``` text
TryReserveLiveRiskBudgetCommand
```

其内部：

``` text
evaluate + reserve
```

原子完成。

------------------------------------------------------------------------

# 250. Evaluation-Only API

UI/diagnostic 可以：

``` text
preview
```

但 preview 不能作为 admission 授权。

------------------------------------------------------------------------

# 251. Preview Is Non-Binding

正式：

``` text
Risk Preview
≠ Risk Reservation
```

------------------------------------------------------------------------

# 252. Trading Admission Orchestrator

建议：

``` text
LiveTradeAdmissionService
```

协调：

``` text
TradeEligibility
Portfolio Risk Reservation
Capital Reservation
Position creation
ExecutionRequest creation
```

------------------------------------------------------------------------

# 253. Avoid Circular Dependency

如果 `portfolio` 与 `trading` 产生循环：

``` text
use public contracts/events
```

不要跨 internal。

------------------------------------------------------------------------

# 254. Persistence Tables

建议：

``` text
live_risk_policy
live_risk_policy_version
live_risk_symbol_limit
live_risk_daily_counter
live_risk_admission_reservation
live_equity_high_water_mark
live_risk_snapshot
live_risk_breach
live_risk_warning_state
live_risk_audit
```

------------------------------------------------------------------------

# 255. Policy Table

稳定 identity：

``` text
live_risk_policy
```

------------------------------------------------------------------------

# 256. Policy Version Table

不可变正式版本。

------------------------------------------------------------------------

# 257. Symbol Limit Table

一 version + symbol：

``` text
unique(risk_policy_version_id, symbol)
```

------------------------------------------------------------------------

# 258. Daily Counter Key

``` text
unique(portfolio_id, risk_day)
```

------------------------------------------------------------------------

# 259. Reservation Key

``` text
unique(trading_intent_id)
```

------------------------------------------------------------------------

# 260. HWM Key

V1：

``` text
one row per Live portfolio
```

------------------------------------------------------------------------

# 261. Active Policy Constraint

PostgreSQL partial unique index：

``` text
one ACTIVE version per risk_policy_id/portfolio
```

------------------------------------------------------------------------

# 262. Active Breach Constraint

尽可能保证：

``` text
one active breach episode
per portfolio + limitType + scope
```

------------------------------------------------------------------------

# 263. Snapshot Retention

不必永久保存每次 preview。

必须保存：

``` text
admission-referenced snapshots
hard breach snapshots
policy activation snapshots
re-arm evidence snapshots
```

------------------------------------------------------------------------

# 264. Audit

定义：

``` text
LiveRiskAuditRecord
```

------------------------------------------------------------------------

# 265. Audit Actions

至少：

``` text
CREATE_POLICY_DRAFT
UPDATE_POLICY_DRAFT
ACTIVATE_POLICY
RETIRE_POLICY
RISK_ADMISSION_REJECTED
HARD_BREACH_DETECTED
HARD_BREACH_RECOVERED
BREACH_ACKNOWLEDGED
BREACH_CLOSED
RISK_RESERVATION_RECOVERED
DAILY_COUNTER_CORRECTED
```

------------------------------------------------------------------------

# 266. Audit Append-Only

不能通过普通 API 修改。

------------------------------------------------------------------------

# 267. Operator Identity

policy activation/retire：

``` text
actor from auth context
```

------------------------------------------------------------------------

# 268. Roles

沿用 10D：

``` text
VIEWER
LIVE_OPERATOR
LIVE_ADMIN
```

------------------------------------------------------------------------

# 269. Policy Draft

`LIVE_OPERATOR` 可按产品权限创建/编辑 DRAFT。

------------------------------------------------------------------------

# 270. Policy Activation

V1：

``` text
LIVE_ADMIN
```

------------------------------------------------------------------------

# 271. Policy Loosening

必须：

``` text
LIVE_ADMIN
explicit reason
change classification
```

------------------------------------------------------------------------

# 272. No Force Override

不存在：

``` text
ignore risk limit
execute anyway
```

按钮/API。

------------------------------------------------------------------------

# 273. Risk Breach Acknowledge

`LIVE_OPERATOR` 可 acknowledge。

------------------------------------------------------------------------

# 274. Risk Re-Arm

仍通过：

``` text
10D ReArmLiveOperationsCommand
```

不是 10E 自己恢复 Live 权限。

------------------------------------------------------------------------

# 275. Re-Arm Evidence

10E 提供：

``` text
current LiveRiskSnapshot
active/recovered breaches
current policy
HWM
daily counters
```

供 10D validator 使用。

------------------------------------------------------------------------

# 276. Re-Arm Preconditions For Risk Cause

至少：

``` text
risk snapshot READY
no currently OPEN hard breach for target permission
active policy valid
daily counters consistent
HWM valid
risk reservations consistent
```

------------------------------------------------------------------------

# 277. Re-Arm Does Not Require Historical Breach Deletion

历史 breach 保留。

------------------------------------------------------------------------

# 278. Frontend --- Live Risk

新增页面/区域：

``` text
Live Risk
```

------------------------------------------------------------------------

# 279. Risk Summary Card

展示：

``` text
Policy Version
Policy Hash short form
Risk Snapshot Status
Capital Utilization
Available Capital
Frozen Capital
Position Capital
Active Positions
Pending Entries
Daily Open Notional
Daily Realized PnL/Loss
Unrealized PnL/Loss
Equity
Equity HWM
Drawdown
Capital Protection State
```

------------------------------------------------------------------------

# 280. Limit Headroom

每个 limit 展示：

``` text
current
reserved
projected where applicable
limit
headroom
warning state
hard state
```

------------------------------------------------------------------------

# 281. Symbol Exposure Table

展示：

``` text
symbol
settled cost basis
pending reserved exposure
total projected exposure
limit
active positions
```

------------------------------------------------------------------------

# 282. Policy View

展示 immutable ACTIVE policy。

------------------------------------------------------------------------

# 283. Policy Draft Editor

只编辑：

``` text
DRAFT
```

------------------------------------------------------------------------

# 284. Policy Change Diff

激活前显示：

``` text
old value
new value
TIGHTENING / LOOSENING / MIXED
```

------------------------------------------------------------------------

# 285. No Ambiguous Percent Input

UI：

``` text
10%
```

提交 API 时明确转换：

``` text
0.10
```

并测试。

------------------------------------------------------------------------

# 286. Breach Panel

展示：

``` text
limit type
scope
actual
limit
first detected
last observed
status
linked 10D incident
linked restriction
```

------------------------------------------------------------------------

# 287. Risk Warning

WARNING 与 HARD BREACH 视觉区分。

------------------------------------------------------------------------

# 288. No "Safe" Label From PnL Alone

UI 不因盈利：

``` text
green
```

就隐含整个 Live 系统安全。

------------------------------------------------------------------------

# 289. Capital Protection Banner

若 risk cause 正在阻止 entry：

``` text
CAPITAL PROTECTION — NEW ENTRIES BLOCKED
```

------------------------------------------------------------------------

# 290. Banner Does Not Say Positions Liquidated

必须避免误导。

------------------------------------------------------------------------

# 291. SSE

可推送：

``` text
LiveRiskSnapshotUpdated
LiveRiskWarningChanged
LiveRiskBreachChanged
LiveRiskPolicyChanged
```

------------------------------------------------------------------------

# 292. SSE Is Projection

reload 后：

``` text
query API
```

为 source of truth。

------------------------------------------------------------------------

# 293. Observability Metrics

建议：

``` text
qsp_live_risk_capital_utilization
qsp_live_risk_available_capital
qsp_live_risk_frozen_capital
qsp_live_risk_position_capital
qsp_live_risk_active_positions
qsp_live_risk_pending_entries
qsp_live_risk_daily_open_notional
qsp_live_risk_daily_realized_loss
qsp_live_risk_unrealized_loss
qsp_live_risk_equity
qsp_live_risk_equity_hwm
qsp_live_risk_drawdown_rate
qsp_live_risk_admission_rejected_total{reason}
qsp_live_risk_warning_total{type}
qsp_live_risk_breach_total{type}
qsp_live_risk_snapshot_status{status}
qsp_live_risk_reservation_total{status}
```

------------------------------------------------------------------------

# 294. Metric Cardinality

禁止 tag：

``` text
positionId
orderId
intentId
reservationId
breachId
actorId
```

------------------------------------------------------------------------

# 295. Symbol Tag

V1 symbol 数量低，可对 symbol exposure metric 使用：

``` text
symbol
```

但未来多 symbol 时需重新评估 cardinality。

------------------------------------------------------------------------

# 296. Alerts

至少：

``` text
risk snapshot NOT_READY
risk snapshot STALE
risk snapshot INCONSISTENT
capital utilization warning
capital utilization hard breach
daily realized loss hard breach
drawdown hard breach
unrealized loss hard breach
risk reservation recovery stuck
daily rollover stuck
HWM invalid
policy missing
policy changed while requests pending
```

------------------------------------------------------------------------

# 297. Structured Logs

字段：

``` text
portfolioId
riskPolicyVersionId
policyHash
riskSnapshotId
limitType
scope
actualValue
projectedValue
limitValue
decision
reasonCode
tradingIntentId
riskReservationId
```

------------------------------------------------------------------------

# 298. No Sensitive Logs

不记录：

``` text
API key
secret
signature
full private exchange payload
```

------------------------------------------------------------------------

# 299. Configuration

技术配置建议：

``` text
qsp.live.risk.enabled=true
qsp.live.risk.max-snapshot-age
qsp.live.risk.daily-rollover-enabled=true
qsp.live.risk.warning-events-enabled=true
qsp.live.risk.reservation-recovery-enabled=true
```

业务阈值不放 application.yml 作为双重 source of truth。

------------------------------------------------------------------------

# 300. Risk Enabled In Live

Production Live：

``` text
qsp.live.risk.enabled=true
```

必须是 enablement prerequisite。

------------------------------------------------------------------------

# 301. Cannot Disable Risk While Live Enabled

如果：

``` text
LiveTradingControl = ENABLED or EXIT_ONLY
```

禁止关闭：

``` text
qsp.live.risk.enabled
```

------------------------------------------------------------------------

# 302. Startup Safe Default

risk subsystem 未 ready：

``` text
OPEN blocked
```

------------------------------------------------------------------------

# 303. Startup Sequence

10D startup sequence 增加：

``` text
load ACTIVE risk policy
→ recover risk reservations
→ rebuild/verify daily counters
→ load HWM
→ reconcile portfolio risk facts
→ build READY risk snapshot
→ then OPEN can become eligible
```

------------------------------------------------------------------------

# 304. Restart With Pending Entry

必须恢复：

``` text
risk reservation
capital reservation
Position PENDING_ENTRY
Order
```

之间关联。

------------------------------------------------------------------------

# 305. Restart With UNKNOWN BUY

risk budget 保留。

------------------------------------------------------------------------

# 306. Restart With Late Fill

消费/修正 reservation 与 daily counter。

------------------------------------------------------------------------

# 307. Redis Loss

不能丢：

``` text
policy
reservation
counter
HWM
breach
```

------------------------------------------------------------------------

# 308. PostgreSQL Source of Truth

Redis 只能：

``` text
cache current snapshot/headroom
```

------------------------------------------------------------------------

# 309. Test Strategy

必须覆盖：

``` text
policy validation
hash
activation
tightening/loosening
risk calculations
projected exposure
atomic admission
concurrency
reservation lifecycle
partial Fill
UNKNOWN
daily rollover
late Fill
HWM
drawdown
breach lifecycle
10D integration
restart
frontend contracts
architecture
PostgreSQL Testcontainers
```

------------------------------------------------------------------------

# 310. Test --- Capital Utilization Formula

验证：

``` text
(frozen + positionCapital)
/
(available + frozen + positionCapital)
```

------------------------------------------------------------------------

# 311. Test --- Projected Utilization

OPEN budget 正确进入 frozen projection。

------------------------------------------------------------------------

# 312. Test --- Utilization Boundary

等于 limit：

``` text
ALLOW
```

超过：

``` text
REJECT
```

------------------------------------------------------------------------

# 313. Test --- Min Available

projected available 低于 floor：

``` text
REJECT
```

------------------------------------------------------------------------

# 314. Test --- Position Limit

active states 计数正确。

------------------------------------------------------------------------

# 315. Test --- CLOSED Not Active

CLOSED 不占 slot。

------------------------------------------------------------------------

# 316. Test --- PENDING_ENTRY Active

PENDING_ENTRY 占 slot。

------------------------------------------------------------------------

# 317. Test --- PENDING_EXIT Active

PENDING_EXIT 仍占 slot。

------------------------------------------------------------------------

# 318. Test --- Pending Entry Limit

并发 pending entries 不能超限。

------------------------------------------------------------------------

# 319. Test --- Open Budget

单笔 quote budget 超限拒绝。

------------------------------------------------------------------------

# 320. Test --- Symbol Exposure

settled + pending + new request 正确。

------------------------------------------------------------------------

# 321. Test --- Pending Exposure Prevents Oversubscription

两个并发 Intent 只有符合剩余 headroom 的成功。

------------------------------------------------------------------------

# 322. Test --- Daily Open Notional

consumed + reserved + request 正确。

------------------------------------------------------------------------

# 323. Test --- Daily Open Count

一个 Intent 多 Fill 只消费一个 logical count。

------------------------------------------------------------------------

# 324. Test --- Risk Reservation Atomicity

risk fail：

``` text
no capital reservation
no Position
```

------------------------------------------------------------------------

# 325. Test --- Capital Reservation Failure

事务 rollback risk reservation。

------------------------------------------------------------------------

# 326. Test --- Duplicate Intent

只存在一个 risk reservation。

------------------------------------------------------------------------

# 327. Test --- Partial Fill

部分 consume，剩余 reservation 保持。

------------------------------------------------------------------------

# 328. Test --- Partial Fill Cancel

consume actual，release remainder。

------------------------------------------------------------------------

# 329. Test --- Rejected Order

release all。

------------------------------------------------------------------------

# 330. Test --- UNKNOWN Order

不 release。

------------------------------------------------------------------------

# 331. Test --- UNKNOWN Recovery Filled

正确 consume。

------------------------------------------------------------------------

# 332. Test --- UNKNOWN Recovery Rejected

正确 release。

------------------------------------------------------------------------

# 333. Test --- No TTL Blind Release

超时不会释放 UNKNOWN reservation。

------------------------------------------------------------------------

# 334. Test --- UTC Risk Day

边界严格 UTC。

------------------------------------------------------------------------

# 335. Test --- Midnight Pending Transfer

reservation 安全迁移到新日。

------------------------------------------------------------------------

# 336. Test --- Midnight New-Day Capacity Failure

不伪造 cancel，不释放保护。

------------------------------------------------------------------------

# 337. Test --- Rollover Inconsistent

OPEN blocked。

------------------------------------------------------------------------

# 338. Test --- Daily Realized PnL

用 day-start realized baseline。

------------------------------------------------------------------------

# 339. Test --- Daily Loss Positive Convention

PnL `-500`：

``` text
dailyRealizedLoss = 500
```

------------------------------------------------------------------------

# 340. Test --- Daily Loss Equal Limit

不算 exceeded。

------------------------------------------------------------------------

# 341. Test --- Daily Loss Exceeded

ENTRY_BLOCK protection。

------------------------------------------------------------------------

# 342. Test --- Daily Loss Does Not Block Safe Close

CLOSE risk-eligible。

------------------------------------------------------------------------

# 343. Test --- New Day Metric Reset

daily loss metric 新日重置。

------------------------------------------------------------------------

# 344. Test --- New Day Does Not Re-Arm

10D latch 保留。

------------------------------------------------------------------------

# 345. Test --- HWM Initialization

使用 trustworthy QSP equity。

------------------------------------------------------------------------

# 346. Test --- HWM Monotonic

equity 下跌不降低 HWM。

------------------------------------------------------------------------

# 347. Test --- HWM Raises

新 equity high 正确提高。

------------------------------------------------------------------------

# 348. Test --- Stale Snapshot Does Not Raise HWM

HWM 不变。

------------------------------------------------------------------------

# 349. Test --- External Funds Do Not Raise HWM

额外 exchange balance 不影响。

------------------------------------------------------------------------

# 350. Test --- Drawdown Formula

正确。

------------------------------------------------------------------------

# 351. Test --- Drawdown Equal Limit

不算 exceeded。

------------------------------------------------------------------------

# 352. Test --- Drawdown Exceeded

ENTRY_BLOCK。

------------------------------------------------------------------------

# 353. Test --- Drawdown Recovery

breach RECOVERED，但不 auto re-arm。

------------------------------------------------------------------------

# 354. Test --- Unrealized Loss Disabled

null limit 不触发。

------------------------------------------------------------------------

# 355. Test --- Unrealized Loss Enabled

超限 ENTRY_BLOCK。

------------------------------------------------------------------------

# 356. Test --- Unrealized Loss Does Not Sell

无自动 TradingIntent SELL。

------------------------------------------------------------------------

# 357. Test --- Valuation Stale

snapshot STALE，OPEN blocked。

------------------------------------------------------------------------

# 358. Test --- Risk Snapshot READY

所有事实一致。

------------------------------------------------------------------------

# 359. Test --- Risk Snapshot NOT_READY

policy/HWM/counter 缺失。

------------------------------------------------------------------------

# 360. Test --- Risk Snapshot INCONSISTENT

不变量错误。

------------------------------------------------------------------------

# 361. Test --- Snapshot Hash Deterministic

相同经济事实 hash 相同。

------------------------------------------------------------------------

# 362. Test --- Snapshot Hash Excludes UUID/Time

非语义字段不改变 hash。

------------------------------------------------------------------------

# 363. Test --- Multiple Violations Stable Ordering

primary reason 稳定。

------------------------------------------------------------------------

# 364. Test --- BUY Decision Preserved

risk reject 不改 StrategyDecision。

------------------------------------------------------------------------

# 365. Test --- Rejected Intent Persisted

reason 可审计。

------------------------------------------------------------------------

# 366. Test --- No Risk Retry

旧 Intent 不自动重新执行。

------------------------------------------------------------------------

# 367. Test --- Pre-Execution Policy Tightened

不再合规的未发送 request 被阻止。

------------------------------------------------------------------------

# 368. Test --- Reservation Released On Preflight Reject

无 side effect 时正确释放。

------------------------------------------------------------------------

# 369. Test --- Already-Sent Order Policy Change

不伪造终态。

------------------------------------------------------------------------

# 370. Test --- Post-Fill Breach

Fill 保留，future OPEN blocked。

------------------------------------------------------------------------

# 371. Test --- Per-Intent Oversize No Global Incident

只拒绝该 Intent。

------------------------------------------------------------------------

# 372. Test --- Loss Breach Creates Operational Cause

10D ENTRY_BLOCK cause。

------------------------------------------------------------------------

# 373. Test --- Immediate Guard Before Async Incident

即使 event 未消费，OPEN 仍 rejected。

------------------------------------------------------------------------

# 374. Test --- Breach Dedup

同 episode 不无限新增。

------------------------------------------------------------------------

# 375. Test --- Breach New Episode

CLOSED 后再 breach 新 ID。

------------------------------------------------------------------------

# 376. Test --- Breach Recovery

metric 恢复后 RECOVERED。

------------------------------------------------------------------------

# 377. Test --- Recovery Does Not Clear Latch

10D restriction 仍 active。

------------------------------------------------------------------------

# 378. Test --- Warning Does Not Reject

ALLOW_WITH_WARNING。

------------------------------------------------------------------------

# 379. Test --- Warning Enter/Clear Dedup

状态变化才发事件。

------------------------------------------------------------------------

# 380. Test --- Policy Validation

非法 rate/count/value 拒绝。

------------------------------------------------------------------------

# 381. Test --- Symbol Coverage

enabled symbol 无 limit 拒绝 activation。

------------------------------------------------------------------------

# 382. Test --- Policy Hash

canonical deterministic。

------------------------------------------------------------------------

# 383. Test --- Policy Hash Excludes Metadata

createdAt/actor 不影响。

------------------------------------------------------------------------

# 384. Test --- ACTIVE Immutable

不能修改。

------------------------------------------------------------------------

# 385. Test --- One Active Policy

DB constraint。

------------------------------------------------------------------------

# 386. Test --- Tightening Classification

正确。

------------------------------------------------------------------------

# 387. Test --- Loosening Classification

正确。

------------------------------------------------------------------------

# 388. Test --- Mixed Classification

正确。

------------------------------------------------------------------------

# 389. Test --- Tightening Immediate Breach

当前 exposure 超新 limit → protection。

------------------------------------------------------------------------

# 390. Test --- Loosening Requires LIVE_ADMIN

operator 不可。

------------------------------------------------------------------------

# 391. Test --- Loosening Requires Reason

空 reason rejected。

------------------------------------------------------------------------

# 392. Test --- Loosening Does Not Clear Latch

restriction 保留。

------------------------------------------------------------------------

# 393. Test --- AI Cannot Activate

无 mutation authority。

------------------------------------------------------------------------

# 394. Test --- Policy Version Recorded On Reservation

历史可追溯。

------------------------------------------------------------------------

# 395. Test --- HWM Cannot Reset

V1 无 reset API。

------------------------------------------------------------------------

# 396. Test --- App Down Across Midnight

baseline/counters 可重建。

------------------------------------------------------------------------

# 397. Test --- Late Fill Uses ExecutedAt

归属正确 risk day。

------------------------------------------------------------------------

# 398. Test --- Late Fill Corrects Historical Counter

可审计。

------------------------------------------------------------------------

# 399. Test --- No Manual Counter Edit

Public API 不存在。

------------------------------------------------------------------------

# 400. Test --- Reconciliation Risk Consistency

reservation/capital/position 一致。

------------------------------------------------------------------------

# 401. Test --- Risk Reconciliation Mismatch

snapshot INCONSISTENT。

------------------------------------------------------------------------

# 402. Test --- Fact Inconsistency Can Escalate 10D

不是单纯 risk threshold。

------------------------------------------------------------------------

# 403. Test --- Risk Preview Non-Binding

preview 不占预算。

------------------------------------------------------------------------

# 404. Test --- Atomic Reserve API

evaluate+reserve 无 race。

------------------------------------------------------------------------

# 405. Test --- Concurrent 100 OPEN Attempts

不超过：

``` text
position
pending
capital
symbol exposure
daily budget
```

任一上限。

------------------------------------------------------------------------

# 406. Test --- Redis Loss

风险事实可恢复。

------------------------------------------------------------------------

# 407. Test --- PostgreSQL Restart

policy/reservation/counter/HWM/breach 恢复。

------------------------------------------------------------------------

# 408. Test --- Startup Missing Policy

OPEN blocked。

------------------------------------------------------------------------

# 409. Test --- Startup Pending UNKNOWN

budget 保留。

------------------------------------------------------------------------

# 410. Test --- Risk Disabled While Live

配置验证失败/Live blocked。

------------------------------------------------------------------------

# 411. Test --- UI Percent Conversion

`10% ↔ 0.10` 正确。

------------------------------------------------------------------------

# 412. Test --- UI Does Not Claim Liquidation

Capital Protection 文案正确。

------------------------------------------------------------------------

# 413. Test --- SSE Reload

query source of truth。

------------------------------------------------------------------------

# 414. Test --- Metrics No High Cardinality

通过。

------------------------------------------------------------------------

# 415. Architecture Tests

必须断言：

``` text
strategy does not depend on Live risk internal package
ai cannot activate Live risk policy
ai cannot bypass LiveRiskGuard
portfolio risk does not submit exchange orders
risk breach detector does not create SELL TradingIntent
risk module logic does not mutate Fill
trading does not access portfolio.internal repositories
Binance adapter does not own risk policy
frontend does not calculate authoritative risk eligibility
10E does not duplicate 10D Kill Switch state machine
10E does not duplicate 05F PnL formulas
```

------------------------------------------------------------------------

# 416. PostgreSQL Testcontainers

覆盖：

``` text
one ACTIVE policy constraint
risk policy immutable persistence
daily counter unique key
reservation unique intent
concurrent admission
reservation consume/release
midnight rollover
HWM atomic max
active breach dedup
restart recovery
late Fill correction
policy activation race
policy replacement
audit append-only
```

------------------------------------------------------------------------

# 417. Performance

OPEN admission 路径必须：

``` text
bounded DB rows
indexed lookup
short transaction
no full Position history scan
no full Fill history scan
no exchange network call
```

------------------------------------------------------------------------

# 418. Derived Aggregates

生产路径使用 durable projection：

``` text
current symbol exposure
daily counter
HWM
```

而不是每次从历史全量 SUM。

------------------------------------------------------------------------

# 419. Rebuild Path

后台/recovery 可以从 authoritative history：

``` text
rebuild and verify
```

------------------------------------------------------------------------

# 420. No Premature Distributed Risk Service

V1 Modular Monolith 内实现。

------------------------------------------------------------------------

# 421. Implementation Tasks

## Task 1 --- Risk Policy Domain

实现：

``` text
LiveRiskPolicy
LiveRiskPolicyVersion
PortfolioRiskLimits
SymbolRiskLimits
ActivityRiskLimits
LossRiskLimits
WarningPolicy
```

## Task 2 --- Policy Validation / Hash

实现：

``` text
validation
canonical serialization
SHA-256
immutability
one ACTIVE version
```

## Task 3 --- Policy Change Classification

实现：

``` text
TIGHTENING
LOOSENING
MIXED
SAME
```

## Task 4 --- Live Risk Snapshot

实现：

``` text
READY
NOT_READY
STALE
INCONSISTENT
all required economic metrics
snapshotHash
```

## Task 5 --- Capital Utilization / Headroom

严格复用 05A/05F 资金公式。

## Task 6 --- Symbol Exposure

实现：

``` text
settled remaining cost basis
+ pending entry reservation
```

## Task 7 --- Daily Counters

实现：

``` text
UTC risk day
open notional
open count
realized PnL baseline
daily realized loss
```

## Task 8 --- HWM / Drawdown

实现：

``` text
monotonic HWM
equity drawdown
drawdown rate
```

## Task 9 --- Risk Admission Reservation

实现：

``` text
RESERVED
PARTIALLY_CONSUMED
CONSUMED
RELEASED
```

## Task 10 --- Atomic OPEN Admission

与：

``` text
CapitalReservation
PENDING_ENTRY
TradingIntent
```

形成并发安全事务。

## Task 11 --- Fill Integration

处理：

``` text
full fill
partial fill
cancel
reject
UNKNOWN recovery
late fill
```

## Task 12 --- Risk Guard

实现：

``` text
ALLOW
ALLOW_WITH_WARNING
REJECT
stable violations
primary reason
```

## Task 13 --- Pre-Execution Recheck

当前 policy + current breach + 10D permission。

## Task 14 --- Risk Breach Domain

实现：

``` text
OPEN
ACKNOWLEDGED
RECOVERED
CLOSED
dedup
episodes
```

## Task 15 --- 10D Capital Protection Integration

hard portfolio breach：

``` text
RISK_LIMIT cause
ENTRY_BLOCK
```

## Task 16 --- Warning State

entered/cleared 去重。

## Task 17 --- Policy Activation

角色、reason、diff、audit。

## Task 18 --- Startup Recovery

恢复：

``` text
policy
reservations
counters
HWM
breaches
snapshot
```

## Task 19 --- Midnight Rollover

包括跨日 pending reservation。

## Task 20 --- Reconciliation

校验：

``` text
risk reservation
capital reservation
Position
Portfolio
daily counter
```

## Task 21 --- Persistence

Flyway + jOOQ 实现 254 节表。

## Task 22 --- Public API

实现：

``` text
CreateLiveRiskPolicyDraftCommand
UpdateLiveRiskPolicyDraftCommand
ValidateLiveRiskPolicyVersionCommand
ActivateLiveRiskPolicyVersionCommand
GetActiveLiveRiskPolicyQuery
GetLiveRiskSnapshotQuery
PreviewLiveRiskQuery
TryReserveLiveRiskBudgetCommand
ConsumeLiveRiskReservationCommand
ReleaseLiveRiskReservationCommand
ListLiveRiskBreachesQuery
GetLiveRiskBreachQuery
AcknowledgeLiveRiskBreachCommand
GetLiveRiskHeadroomQuery
```

## Task 23 --- Frontend

实现：

``` text
Live Risk summary
headroom
symbol exposure
policy view/editor
policy diff
warnings
breaches
capital protection banner
```

## Task 24 --- Observability

metrics / alerts / structured logs。

## Task 25 --- Tests

实现 309～416 节。

------------------------------------------------------------------------

# 422. Acceptance Criteria

完成后必须满足：

1.  Live Risk 与 Strategy Signal 分离。
2.  Live Risk 与 Exit Rule 分离。
3.  Live Risk 与 10D Operational Safety 分离。
4.  Risk limit 不自动创建止损 SELL。
5.  Risk limit 不自动 liquidation。
6.  Risk breach 不改 StrategyDecision。
7.  Risk breach 不改 Fill。
8.  Risk breach 不伪造 Position CLOSED。
9.  Risk breach 不自动取消 exchange Order。
10. OPEN 必须通过 risk guard。
11. CLOSE 不因 portfolio 已超 exposure/loss limit 而被 risk guard 阻止。
12. CLOSE 仍通过 10D/10C/Position safety。
13. `LiveRiskPolicy` 完成。
14. `LiveRiskPolicyVersion` 完成。
15. DRAFT 可编辑。
16. ACTIVE 不可编辑。
17. RETIRED 只读。
18. 每个 Live Portfolio 只有一个 ACTIVE policy。
19. 无 ACTIVE policy 时 OPEN blocked。
20. policy 使用 typed model，不实现 giant DSL。
21. PortfolioRiskLimits 完成。
22. SymbolRiskLimits 完成。
23. ActivityRiskLimits 完成。
24. LossRiskLimits 完成。
25. WarningPolicy 完成。
26. warning 不拒绝 OPEN。
27. warningRatio 范围正确。
28. 业务阈值不硬编码。
29. 初始 20k/10/2k 只能作为配置。
30. rate 使用 decimal fraction。
31. 金额使用 BigDecimal/NUMERIC。
32. rounding 显式。
33. quote asset 不写死 USDT。
34. extra exchange funds 不增加 QSP risk capacity。
35. extra exchange funds 不增加 utilization denominator。
36. CostBasisCapital 复用 05F。
37. Equity 复用 05F。
38. capital utilization 公式正确。
39. utilization denominator \<= 0 时 snapshot inconsistent。
40. projected utilization 正确。
41. utilization equal limit 可通过。
42. utilization above limit 拒绝。
43. min available capital 正确。
44. projected available 不可负。
45. active Position states 与 05B 一致。
46. LIVE maxActivePositionCount 的 source of truth 是 ACTIVE risk
    policy。
47. POSITION_LIMIT_REACHED 复用。
48. maxPendingEntryCount 完成。
49. pending entry 定义覆盖未终态 reservation。
50. per-symbol max open budget 完成。
51. quote budget 语义与资金模型一致。
52. actual Fill 不因 budget limit 被改写。
53. symbol exposure 包含 remaining cost basis。
54. symbol exposure 包含 pending reservations。
55. projected symbol exposure 正确。
56. symbol exposure limit 正确。
57. optional symbol position count 完成。
58. risk day 固定 UTC。
59. risk day 不依赖本地时区。
60. daily open notional 使用 Fill.executedAt。
61. daily open notional 有 reserved capacity。
62. projected daily open notional 正确。
63. maxDailyOpenNotional 正确。
64. daily open count 可选。
65. logical OPEN 多 Fill 只消费一次 count。
66. RiskAdmissionReservation 完成。
67. reservation status 完成。
68. one reservation per OPEN Intent。
69. HOLD/SKIP/NO_ACTION 无 reservation。
70. CLOSE 不消费 entry risk budget。
71. RiskReservation 与 CapitalReservation 分离。
72. 两种 reservation 都必须成功。
73. OPEN admission 原子。
74. admission transaction 不跨 exchange network。
75. admission failure 不留下半成品。
76. concurrent OPEN 不 oversubscribe。
77. DB coordination 不只靠 synchronized。
78. LiveRiskDailyCounter 完成。
79. counter 可从 authoritative facts 重建。
80. partial BUY reservation 正确。
81. FILLED consume/release 正确。
82. partial Fill + cancel 正确。
83. rejected before Fill 释放。
84. UNKNOWN 不释放。
85. UNKNOWN recovery 正确。
86. restart 恢复 reservation。
87. 无 TTL blind release。
88. midnight pending reservation 安全处理。
89. midnight capacity failure 不伪造 cancel。
90. rollover inconsistent 时 OPEN blocked。
91. dailyRealizedPnL 公式正确。
92. dailyRealizedLoss 采用正数 loss convention。
93. daily realized loss limit 完成。
94. equal hard max 不算 exceeded。
95. daily loss breach 默认 ENTRY_BLOCK。
96. daily loss breach 不阻止 safe close。
97. UTC 新日 metric reset。
98. 新日不自动 re-arm。
99. LiveEquityHighWaterMark 完成。
100. HWM 不属于 policy version。
101. HWM 初始化使用 trustworthy QSP equity。
102. HWM 只在 READY snapshot 提高。
103. HWM 单调不降。
104. stale snapshot 不提高 HWM。
105. external funds 不提高 HWM。
106. equity drawdown quote 正确。
107. equity drawdown rate 正确。
108. invalid HWM → snapshot inconsistent。
109. max drawdown 完成。
110. drawdown breach 默认 ENTRY_BLOCK。
111. drawdown recovery 不 auto re-arm。
112. aggregate unrealized loss 正确。
113. unrealized loss limit 可 disabled。
114. unrealized loss breach 不自动 SELL。
115. unrealized valuation 复用 05F。
116. stale valuation → risk snapshot STALE。
117. LiveRiskSnapshot 完成。
118. snapshot status 完成。
119. READY 语义明确。
120. NOT_READY 语义明确。
121. STALE 语义明确。
122. INCONSISTENT 语义明确。
123. non-READY snapshot 阻止 OPEN。
124. non-READY 不自动阻止 safe CLOSE。
125. snapshotHash 完成。
126. snapshotHash 排除 UUID/timestamps。
127. admission/breach snapshots 持久化。
128. LiveRiskGuard 完成。
129. RiskLimitDecision 完成。
130. ALLOW/ALLOW_WITH_WARNING/REJECT 完成。
131. violation 有 actual/projected/limit。
132. 多 violation 排序稳定。
133. primary reason 稳定。
134. structured reason codes 完成。
135. 同义 existing reason code 复用。
136. TradeEligibility 接入 risk guard。
137. BUY Decision 在 risk reject 后仍为 BUY。
138. rejected TradingIntent 可审计。
139. risk rejected OPEN 不自动 retry。
140. exchange send 前重新检查 risk。
141. policy tightening before send 可阻止 request。
142. 无 side effect 时正确释放 reservation。
143. already-sent Order 不被 policy change 改写。
144. 每次 Fill 后重新评估 risk。
145. actual Fill 永远 authoritative。
146. post-Fill breach 不改 Fill。
147. post-Fill breach 阻止 future OPEN。
148. LiveRiskBreach 完成。
149. breach status 完成。
150. active breach dedup。
151. CLOSED 后新 episode 新 ID。
152. warning 不等于 breach。
153. portfolio hard breach 接入 Capital Protection。
154. Capital Protection 默认 ENTRY_BLOCK。
155. oversize single Intent 默认不创建全局 incident。
156. loss/drawdown/unrealized hard breach 创建 10D incident/cause。
157. 10E 不复制 10D Kill Switch。
158. 10E 不复制 10D Incident state machine。
159. LiveRiskGuard 在 async incident 前立即阻止 OPEN。
160. 无 async safety gap。
161. hard breach event after commit。
162. recovery event 完成。
163. recovery 不清 10D latch。
164. policy activation command 完成。
165. activation validation 完成。
166. required limits 完整。
167. relationship validation 完成。
168. portfolio feasibility validation 完成。
169. policyHash 使用 canonical SHA-256。
170. policyHash 排除 metadata。
171. policyHash 包含所有经济语义。
172. ACTIVE immutable。
173. policy change classification 完成。
174. TIGHTENING 正确。
175. LOOSENING 正确。
176. MIXED 正确。
177. SAME 正确。
178. tightening 可立即应用。
179. tightening 可产生 immediate breach。
180. loosening 需要 LIVE_ADMIN。
181. loosening 需要 reason。
182. loosening 不清已有 latch。
183. mixed 按 loosening 安全规则处理。
184. semantic duplicate version 被拒绝。
185. AI 不能 activate policy。
186. AI 不能 loosen policy。
187. AI 不能 re-arm。
188. current ACTIVE policy 用于 final preflight。
189. policy change 不改已有 filled Position。
190. reservation 保存 admission policy version。
191. execution evidence 可关联 risk facts。
192. HWM persistence 完成。
193. HWM atomic max 更新。
194. V1 无 HWM reset API。
195. capital injection/withdrawal HWM 语义 deferred。
196. daily counter 幂等初始化。
197. day-start realized baseline 持久化/可重建。
198. app down across midnight 可恢复。
199. Fill.executedAt 是经济日归属时间。
200. late Fill 更新正确 risk day。
201. late Fill 不伪造历史 execution control。
202. late Fill 触发当前风险重算。
203. counter correction 可审计。
204. 无 manual counter edit API。
205. reconciliation 后重建/校验 risk。
206. risk reconciliation 覆盖 reservation/capital/Position。
207. mismatch → snapshot inconsistent。
208. facts untrustworthy 时可由 10D 升级。
209. risk snapshot freshness 可配置。
210. freshness 不替代 MarketReadiness。
211. risk snapshot event-driven。
212. Fill/admission/preflight 必须即时 risk evaluation。
213. warning ratio 只作用 maximum-type limits。
214. warning entered/cleared 去重。
215. warning events 完成。
216. breach events 完成。
217. policy events 完成。
218. module ownership 明确。
219. V1 不创建 giant risk microservice。
220. `portfolio`/`trading` 边界符合 Modulith。
221. 不跨 module internal repository。
222. atomic reserve Public API 完成。
223. preview API non-binding。
224. LiveTradeAdmissionService 协调一致。
225. persistence tables 完成。
226. policy identity/version 分离。
227. symbol unique constraint 完成。
228. daily counter unique constraint 完成。
229. reservation unique intent constraint 完成。
230. HWM one-per-portfolio 完成。
231. active policy partial unique constraint 完成。
232. active breach episode constraint 完成。
233. snapshot retention 规则完成。
234. LiveRiskAuditRecord 完成。
235. audit append-only。
236. actor 来自 auth context。
237. VIEWER 只读。
238. LIVE_OPERATOR 不可 loosen/activate beyond permission。
239. LIVE_ADMIN 激活 policy。
240. 无 force override hard risk API。
241. breach acknowledge 不恢复权限。
242. re-arm 继续由 10D 控制。
243. 10E 为 re-arm 提供风险证据。
244. re-arm 要求 READY risk snapshot。
245. re-arm 要求无当前 hard breach。
246. re-arm 要求 counters/HWM/reservations consistent。
247. 历史 breach 不删除。
248. Live Risk frontend 完成。
249. summary card 完成。
250. headroom 完成。
251. symbol exposure table 完成。
252. ACTIVE policy view 完成。
253. DRAFT editor 完成。
254. policy diff 完成。
255. UI 百分比转换正确。
256. breach panel 完成。
257. WARNING/HARD 视觉区分。
258. UI 不以盈利代表整体 safe。
259. Capital Protection banner 不暗示 liquidation。
260. SSE 完成。
261. SSE 不是 source of truth。
262. metrics 完成。
263. metrics 无高基数 IDs。
264. alerts 完成。
265. structured logs 完成。
266. logs 不含 secrets。
267. technical config 与 business thresholds 分离。
268. production Live risk enabled。
269. Live 时不能关闭 risk guard。
270. startup risk not ready → OPEN blocked。
271. startup 加载 active policy。
272. startup 恢复 reservations。
273. startup 重建 daily counters。
274. startup 加载 HWM。
275. startup reconciliation risk facts。
276. startup READY snapshot 后才可 OPEN。
277. restart pending entry 关联恢复。
278. restart UNKNOWN budget 保留。
279. restart late Fill 正确消费。
280. Redis loss 不丢 risk facts。
281. PostgreSQL 是 risk source of truth。
282. Capital Utilization Formula Test 通过。
283. Projected Utilization Test 通过。
284. Utilization Boundary Test 通过。
285. Min Available Test 通过。
286. Position Limit Test 通过。
287. CLOSED Not Active Test 通过。
288. PENDING_ENTRY Active Test 通过。
289. PENDING_EXIT Active Test 通过。
290. Pending Entry Limit Test 通过。
291. Open Budget Test 通过。
292. Symbol Exposure Test 通过。
293. Pending Exposure Oversubscription Test 通过。
294. Daily Open Notional Test 通过。
295. Daily Open Count Test 通过。
296. Risk Reservation Atomicity Test 通过。
297. Capital Reservation Failure Rollback Test 通过。
298. Duplicate Intent Test 通过。
299. Partial Fill Test 通过。
300. Partial Fill Cancel Test 通过。
301. Rejected Order Test 通过。
302. UNKNOWN Order Test 通过。
303. UNKNOWN Recovery Filled Test 通过。
304. UNKNOWN Recovery Rejected Test 通过。
305. No TTL Blind Release Test 通过。
306. UTC Risk Day Test 通过。
307. Midnight Pending Transfer Test 通过。
308. Midnight Capacity Failure Test 通过。
309. Rollover Inconsistent Test 通过。
310. Daily Realized PnL Test 通过。
311. Daily Loss Positive Convention Test 通过。
312. Daily Loss Equal Limit Test 通过。
313. Daily Loss Exceeded Test 通过。
314. Daily Loss Safe Close Test 通过。
315. New Day Metric Reset Test 通过。
316. New Day Does Not Re-Arm Test 通过。
317. HWM Initialization Test 通过。
318. HWM Monotonic Test 通过。
319. HWM Raises Test 通过。
320. Stale Snapshot HWM Test 通过。
321. External Funds HWM Test 通过。
322. Drawdown Formula Test 通过。
323. Drawdown Boundary Test 通过。
324. Drawdown Exceeded Test 通过。
325. Drawdown Recovery Test 通过。
326. Unrealized Loss Disabled Test 通过。
327. Unrealized Loss Enabled Test 通过。
328. Unrealized Loss No Sell Test 通过。
329. Valuation Stale Test 通过。
330. Risk Snapshot READY Test 通过。
331. Risk Snapshot NOT_READY Test 通过。
332. Risk Snapshot INCONSISTENT Test 通过。
333. Snapshot Hash Deterministic Test 通过。
334. Snapshot Hash Metadata Test 通过。
335. Multiple Violations Ordering Test 通过。
336. BUY Decision Preserved Test 通过。
337. Rejected Intent Persisted Test 通过。
338. No Risk Retry Test 通过。
339. Pre-Execution Policy Tightened Test 通过。
340. Reservation Release On Preflight Reject Test 通过。
341. Already-Sent Policy Change Test 通过。
342. Post-Fill Breach Test 通过。
343. Per-Intent Oversize No Global Incident Test 通过。
344. Loss Breach Operational Cause Test 通过。
345. Immediate Guard Before Async Incident Test 通过。
346. Breach Dedup Test 通过。
347. Breach New Episode Test 通过。
348. Breach Recovery Test 通过。
349. Recovery Does Not Clear Latch Test 通过。
350. Warning Does Not Reject Test 通过。
351. Warning Dedup Test 通过。
352. Policy Validation Test 通过。
353. Symbol Coverage Test 通过。
354. Policy Hash Test 通过。
355. Policy Hash Metadata Test 通过。
356. ACTIVE Immutable Test 通过。
357. One Active Policy Test 通过。
358. Tightening Classification Test 通过。
359. Loosening Classification Test 通过。
360. Mixed Classification Test 通过。
361. Tightening Immediate Breach Test 通过。
362. Loosening Role Test 通过。
363. Loosening Reason Test 通过。
364. Loosening Latch Test 通过。
365. AI Cannot Activate Test 通过。
366. Policy Version Reservation Test 通过。
367. HWM Cannot Reset Test 通过。
368. App Down Midnight Test 通过。
369. Late Fill ExecutedAt Test 通过。
370. Late Fill Historical Counter Test 通过。
371. No Manual Counter Edit Test 通过。
372. Reconciliation Risk Consistency Test 通过。
373. Risk Mismatch Test 通过。
374. Operational Escalation Test 通过。
375. Preview Non-Binding Test 通过。
376. Atomic Reserve API Test 通过。
377. Concurrent 100 OPEN Test 通过。
378. Redis Loss Test 通过。
379. PostgreSQL Restart Test 通过。
380. Startup Missing Policy Test 通过。
381. Startup UNKNOWN Test 通过。
382. Risk Disabled While Live Test 通过。
383. UI Percent Conversion Test 通过。
384. UI No Liquidation Claim Test 通过。
385. SSE Reload Test 通过。
386. Metrics Cardinality Test 通过。
387. Architecture Tests 通过。
388. PostgreSQL Testcontainers Tests 通过。
389. OPEN admission bounded-resource test 通过。
390. `mvn test` 通过。
391. `mvn verify` 通过。

------------------------------------------------------------------------

# 423. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Risk Policy:
- model:
- versioning:
- validation:
- hash:
- activation:
- change classification:

Portfolio Limits:
- active positions:
- pending entries:
- capital utilization:
- min available capital:
- unrealized loss:

Symbol Limits:
- open budget:
- exposure:
- position count:

Activity Limits:
- UTC risk day:
- daily open notional:
- daily open count:
- rollover:

Loss Limits:
- daily realized loss:
- HWM:
- drawdown:
- unrealized loss:

Risk Snapshot:
- status:
- freshness:
- hash:
- triggers:

Risk Admission:
- reservation:
- atomicity:
- concurrency:
- capital reservation integration:
- Position integration:

Fill Integration:
- full fill:
- partial fill:
- cancel/reject:
- UNKNOWN:
- late fill:

Capital Protection:
- breach:
- warning:
- 10D restriction cause:
- recovery:
- re-arm evidence:

Persistence:
- ...

Public API:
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

Deferred:
- automatic liquidation
- forced stop loss
- margin/futures risk
- VaR/CVaR
- correlation risk
- dynamic Kelly sizing
- AI-controlled Live risk
- automatic capital injection/withdrawal
- HWM reset semantics after capital rebase
- multi-account netting
- cross-exchange netting

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 424. Final Constraint

QSP Live Risk 必须始终遵循：

``` text
before new exposure
→ evaluate projected risk
→ reserve risk capacity atomically
→ reserve capital atomically
→ create logical Position admission
→ final preflight
→ exchange side effect

after exchange fact
→ accept authoritative Fill
→ update accounting
→ consume/release reservations
→ recompute risk
→ persist breach if any
→ protect future capital
```

绝不：

``` text
risk limit exceeded
→ rewrite BUY as HOLD
```

必须：

``` text
StrategyDecision = BUY
RiskDecision = REJECT
```

绝不：

``` text
daily loss exceeded
→ SELL ALL
```

绝不：

``` text
drawdown exceeded
→ force-close DEEP_HOLD
```

绝不：

``` text
unrealized loss exceeded
→ fabricate stop loss
```

绝不：

``` text
extra Binance balance
→ increase QSP capital limit
```

绝不：

``` text
UNKNOWN BUY
→ release risk budget
→ place another BUY
```

绝不：

``` text
new UTC day
→ silently re-enable trading
```

绝不：

``` text
looser policy activated
→ silently clear Capital Protection
```

绝不：

``` text
policy changed
→ alter historical Fill / Position cost basis
```

必须始终成立：

``` text
Strategy
= decides desired action

TradeEligibility
= validates business eligibility

LiveRiskPolicy
= defines maximum permitted financial exposure

LiveRiskGuard
= evaluates projected/current financial risk

RiskAdmissionReservation
= prevents concurrent risk-budget oversubscription

CapitalReservation
= reserves actual QSP logical capital

LiveRiskSnapshot
= current auditable risk facts

LiveRiskBreach
= factual threshold breach

Capital Protection
= prevent additional exposure

Operational Safety
= determines whether the system can safely act

Re-Arm
= evidence-gated restoration of permission

Fill
= authoritative exchange fact
```

只有当 QSP 能在真实资金运行中明确回答：

``` text
当前 ACTIVE risk policy 是哪个版本？
它的 policyHash 是什么？
为什么这个 BUY 被允许或拒绝？
这个 BUY 预计把资金利用率提高到多少？
还有多少 available capital headroom？
还有多少 Position slot？
还有多少 pending-entry slot？
BTCUSDT 当前 settled exposure 是多少？
还有多少 pending exposure reservation？
今日已经实际开仓多少 quote notional？
还有多少 daily open budget 被 pending orders 占用？
今日已实现 PnL/亏损是多少？
当前 QSP equity 是多少？
历史 Live equity HWM 是多少？
当前 drawdown 是多少？
当前 aggregate unrealized loss 是多少？
风险快照是否 READY？
是否存在 warning？
是否存在 hard breach？
哪个 hard breach 正在阻止新开仓？
这个 breach 是否已经恢复但仍被 10D latch？
UNKNOWN BUY 为什么仍然占用 risk budget？
partial Fill 后 risk reservation 还剩多少？
跨 UTC 日 pending Order 如何迁移预算？
late Fill 被归属到哪一个 risk day？
policy tightening 后已有 Position 为什么没有被强制卖出？
policy loosening 后为什么系统没有自动恢复交易？
额外 Binance USDT 为什么没有扩大 QSP risk capacity？
并发 100 个 BUY 为什么不可能突破 position/exposure/daily budget？
```

QSP 才具备真实资金交易所需要的最小 Capital Protection 与 Live Risk Limit
能力。
