# QSP-14B Operator Dashboard 与 Global System Status v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Operator Dashboard / Global System Status / Attention Required / Cross-Domain Operational Projection  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Route**: `/overview`  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12P`
> - `QSP-13A` ～ `QSP-13E`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - 特别依赖：
>   - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
>   - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
>   - `QSP-05A-Portfolio与资金模型-v1.0.md`
>   - `QSP-05B-独立Position生命周期-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-05F-PnL与Profit-Exit-v1.0.md`
>   - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
>   - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
>   - `QSP-12O-Data-Integrity-Reconciliation与Repair-Governance-v1.0.md`
>   - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`

---

# 1. Objective

`QSP-14A` 已经定义整个 Operator Console 的导航与全局上下文。

`QSP-14B` 进一步定义默认入口：

```text
/overview
```

它必须回答 Operator 每次进入 QSP 时最重要的几个问题：

```text
我现在在哪个环境？
Live 到底是 ENABLED 还是 DISABLED？
Guard 是否 ARMED？
当前有没有 ENTRY_BLOCK / EXECUTION_HALT？
有没有 UNKNOWN Order？
Market data 是否 fresh？
Private stream 是否正常？
Reconciliation 是否足够新？
Clock 是否可信？
Data Integrity 有没有 critical finding？
Portfolio 当前资金与PnL如何？
有没有需要处理的 Position / Order？
Risk是否正在阻止新entry？
有没有 Critical Incident / Alert？
PostgreSQL / Redis / Job Worker 是否正常？
当前部署的是哪个 Release？
Production Readiness 是什么状态？
哪些事情现在最需要我处理？
```

Dashboard 的目标不是：

```text
把所有页面缩小塞进首页
```

也不是：

```text
生成一个“系统健康分数”
```

而是建立：

```text
Authoritative Read Models
→ Cross-Domain Operational Snapshot
→ Explicit Freshness
→ Explicit Unknowns
→ Attention Required
→ Deep Links
→ Operator Action Context
```

核心原则：

> **Dashboard 是跨模块状态的只读投影与导航入口，不是新的业务权威、Risk Engine、Readiness Engine 或 Trading Controller。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Dashboard
≠ Business Authority

Dashboard Snapshot
≠ Transactionally Consistent Global State

Dashboard Healthy
≠ Live Ready

Dashboard Attention CLEAR
≠ Safe To Trade

System Runtime Healthy
≠ Market Ready

Market Ready
≠ Account Ready

Account Ready
≠ Reconciliation Fresh

Reconciliation Fresh
≠ Clock Healthy

Clock Healthy
≠ Data Integrity Healthy

Data Integrity Healthy
≠ Risk Allows Entry

Risk Allows Entry
≠ Live Enabled

Live Enabled
≠ Entry Allowed

Entry Allowed
≠ Order Submitted

Portfolio Equity
≠ Available Capital

Realized PnL
≠ Unrealized PnL

Redis Healthy
≠ PostgreSQL Healthy

Redis Down
≠ Authoritative Data Lost

Alert Count
≠ Incident Count

Alert Recovered
≠ Incident Resolved

Incident Resolved
≠ Restriction Cleared

Restriction Cleared
≠ Live Re-Armed

Release Deployed
≠ Production Accepted

Production Accepted
≠ Production Ready

Production Ready
≠ Go-Live Approved

Go-Live Approved
≠ Live Enabled

UNKNOWN
≠ Zero

Unavailable
≠ Empty

No Incident
≠ Monitoring Working

No UNKNOWN Order
≠ Execution System Fully Healthy

No Open Position
≠ No Trading Risk

No Recent Fill
≠ Trading Failure

SSE Connected
≠ Domain Freshness Guaranteed

Chart
≠ Financial Authority

Dashboard Refresh
≠ Reconciliation

Frontend Derived Status
≠ Backend Governance State
```

---

# 3. Non-Negotiable Dashboard Rules

必须永久成立：

```text
Dashboard must never calculate authoritative PnL

Dashboard must never calculate TradeEligibility

Dashboard must never calculate LiveReadiness

Dashboard must never calculate RiskAdmission

Dashboard must never infer Order recovery state

Dashboard must never infer Position state from balances

Dashboard must never infer system health solely from HTTP availability

Dashboard must never call Exchange mutation APIs

Dashboard page load must be read-only

Dashboard refresh must be read-only

Dashboard must not trigger reconciliation merely by opening the page

Dashboard must not trigger Market recovery merely by opening the page

Dashboard must not trigger Job retry merely by opening the page

Dashboard must not auto-clear alert/incident/restriction

Dashboard must not auto-enable Live

Dashboard must not auto-arm Guard

Dashboard must not auto-activate RiskPolicy

Dashboard must not auto-promote Strategy

Dashboard must expose stale/unknown data explicitly

Dashboard must distinguish 0 from unavailable

Dashboard must distinguish no-data from query failure

Dashboard must preserve backend exact DecimalString values

Dashboard must show the source timestamp of safety-critical summaries

Dashboard must show the reason when a safety-critical state is not normal

Dashboard must not collapse all system dimensions into one green/red indicator

Dashboard must not let one healthy subsystem hide another unknown subsystem

Dashboard must link every actionable condition to an authoritative detail page

Dashboard must respect backend RBAC when composing cross-domain data

Dashboard backend aggregation must use module public APIs/read models only

Dashboard aggregation must not access another module's internal repository directly
```

---

# 4. Scope

本规格定义：

```text
Operator Overview Page
Global System Status Matrix
Attention Required
Live Safety Summary
Portfolio Summary
Trading Execution Summary
Market Data Summary
Strategy Runtime Summary
Risk Summary
Reconciliation Summary
Incident / Alert Summary
Integrity Summary
Clock Summary
Database / Redis / Job Summary
Release / Readiness Summary
Dashboard Scope
Dashboard Snapshot
Section Freshness
Partial Failure
Permission-Filtered Sections
Deep Links
SSE Refresh
Read-Only Backend Composition
API
Frontend Components
State Management
Observability
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
user-customizable dashboard builder
drag-and-drop cards
arbitrary widget marketplace
portfolio trading from dashboard
manual order entry
one-click Go-Live
one-click Promotion
one-click Risk activation
full Grafana replacement
full Incident console replacement
full Database console replacement
full Research dashboard
AI-generated operational decisions
predictive anomaly scoring
profitability score
single overall health percentage
```

---

# 6. Route

正式：

```text
/overview
```

Route name：

```text
overview
```

---

# 7. Purpose

`/overview` 是：

```text
cross-domain operational landing page
```

而不是：

```text
management reporting page
```

---

# 8. Primary User

至少：

```text
VIEWER
TRADING_OPERATOR
LIVE_ADMIN
AUDITOR
SYSTEM_ADMIN
```

Research roles也可访问被授权部分。

---

# 9. Permission Model

Dashboard整体：

```text
OVERVIEW_READ
```

若 12A尚无：

```text
OVERVIEW_READ
```

则扩展 canonical PermissionCode。

---

# 10. Section-Level Authorization

即使有 `OVERVIEW_READ`，

不同 section仍必须按实际 read permission过滤。

---

# 11. Example

用户没有：

```text
PORTFOLIO_READ
```

Backend response：

```text
portfolioSection = OMITTED_BY_PERMISSION
```

或不返回该数据。

---

# 12. Client Must Not Receive Hidden Sensitive Data

不能：

```text
backend returns everything
→ frontend hides card
```

---

# 13. No Role-Based Dashboard Composition

基于：

```text
PermissionCode
```

不是 role name。

---

# 14. Operator Overview Backend Composition

建议建立：

```text
infrastructure.web.dashboard
```

或等价只读 composition layer。

---

# 15. No New Business Module

14B不建立：

```text
dashboard business domain module
```

Dashboard没有业务权威。

---

# 16. Query Facade

建议：

```java
public interface OperatorOverviewQueryFacade {
    OperatorOverviewSnapshot getOverview(
        OperatorOverviewQuery query,
        ActorContext actorContext
    );
}
```

---

# 17. Composition Boundary

`OperatorOverviewQueryFacade`：

只能调用：

```text
module api/query contracts
```

不能调用：

```text
market.internal
trading.internal
portfolio.internal
...
```

---

# 18. No Cross-Module Repository Reads

---

# 19. Dashboard Read Model

Dashboard可以：

```text
compose existing authoritative read DTOs
```

但不重新解释 business rules。

---

# 20. Dashboard Snapshot

```text
OperatorOverviewSnapshot
├── snapshotId
├── generatedAt
├── requestScope
├── dataStatus
├── actorPermissionRevision
├── sections
├── attentionItems
└── snapshotHash
```

---

# 21. Snapshot ID

用于：

```text
debug / evidence / UI correlation
```

不是 business ID。

---

# 22. Snapshot GeneratedAt

表示：

```text
aggregation time
```

不是各 section authority time。

---

# 23. Section As-Of

每 section必须独立：

```text
asOf
sourceRevision nullable
freshness
```

---

# 24. No Fake Global Transaction

不能声称：

```text
all sections reflect exact same database instant
```

---

# 25. Data Status

```text
COMPLETE
PARTIAL
FAILED
```

---

# 26. COMPLETE

所有 requested/permitted section成功。

---

# 27. PARTIAL

至少一个 section成功，

至少一个：

```text
unavailable / timeout / permission omitted / stale source
```

其中 permission omission不一定算错误，

实现需区分。

---

# 28. FAILED

核心 overview完全无法形成。

---

# 29. Section Result

```text
DashboardSectionResult<T>
├── section
├── availability
├── data nullable
├── asOf nullable
├── sourceRevision nullable
├── freshness
├── reasonCodes
├── correlationId nullable
└── sectionHash
```

---

# 30. Availability

```text
AVAILABLE
OMITTED_BY_PERMISSION
UNAVAILABLE
INDETERMINATE
```

---

# 31. Freshness

统一展示层：

```text
FRESH
STALE
UNKNOWN
NOT_APPLICABLE
```

---

# 32. Domain Freshness Is Authority

如果 domain提供：

```text
READY / STALE / UNSAFE
```

Dashboard保留原 domain state。

`freshness`只描述 projection/data age。

---

# 33. No Frontend Freshness Guess

---

# 34. Snapshot Hash

仅 debug/evidence用途，

不用于交易。

---

# 35. Request Scope

```text
OperatorOverviewScope
├── environment
├── accountRef nullable
├── symbolScope
└── scopeHash
```

---

# 36. Symbol Scope

```text
ALL_ACTIVE
SPECIFIC_SYMBOL
```

---

# 37. V1 Default

```text
ALL_ACTIVE
```

即使初期只有：

```text
BTCUSDT
```

---

# 38. No Hardcoded BTC

---

# 39. No Hardcoded 15m

Market card可以默认展示当前 active strategy timeframe，

但必须来自 backend/config/StrategyVersion。

---

# 40. Account Scope

V1如果只有一个 trading account：

仍使用：

```text
accountRef
```

而不是假定全局唯一。

---

# 41. Global Dashboard Layout

推荐自上而下：

```text
1. GlobalContextBar          # 14A
2. Attention Required
3. Live Safety & Readiness
4. Portfolio / Trading / Market
5. Strategy / Risk / Reconciliation
6. Incidents / Integrity / Time
7. Platform / Database / Jobs
8. Release / Production State
```

---

# 42. No Endless Dashboard

Desktop默认首屏必须优先看到：

```text
Attention
Live / Guard / Restriction
UNKNOWN Order
Portfolio
Market
Critical Incident
```

---

# 43. Progressive Detail

低优先级平台信息可位于：

```text
lower sections
```

或 summary card。

---

# 44. No Critical State Below Research Widgets

---

# 45. Attention Required

核心组件：

```text
AttentionRequiredPanel
```

---

# 46. Purpose

列出：

```text
operator should investigate / act / acknowledge
```

的条件。

---

# 47. Attention Is Not Incident Authority

它只是：

```text
cross-domain attention projection
```

---

# 48. Attention Item

```text
DashboardAttentionItem
├── attentionKey
├── type
├── severity
├── state
├── title
├── summary
├── reasonCodes
├── entityRef nullable
├── route
├── firstObservedAt nullable
├── observedAt
├── sourceDomain
├── sourceRevision nullable
└── attentionHash
```

---

# 49. Attention Type

至少：

```text
UNKNOWN_ORDER
CRITICAL_INCIDENT
HIGH_INCIDENT
EXECUTION_HALT
ENTRY_BLOCK
MARKET_NOT_READY
MARKET_GAP
PRIVATE_STREAM_DOWN
RECONCILIATION_STALE
CLOCK_UNSAFE
CLOCK_UNKNOWN
CRITICAL_INTEGRITY_FINDING
INTEGRITY_INDETERMINATE
RISK_LIMIT_ACTIVE
DATABASE_UNAVAILABLE
DATABASE_CAPACITY_CRITICAL
REDIS_UNAVAILABLE
JOB_WORKER_STALLED
CONFIG_DRIFT
OBSERVABILITY_BLIND
BACKUP_DR_STALE
LIVE_ENABLED
GUARD_STATE_UNSAFE
PRODUCTION_READINESS_BLOCKED
```

---

# 50. LIVE_ENABLED As Attention?

在 PRODUCTION：

可以作为：

```text
persistent informational/high-visibility attention
```

不是 defect。

---

# 51. Guard Unsafe

例如：

```text
Live ENABLED
+
Guard DISARMED
```

若架构上属于 impossible/unsafe：

```text
CRITICAL
```

---

# 52. Attention Severity

展示层：

```text
INFO
WARNING
HIGH
CRITICAL
UNKNOWN
```

---

# 53. Unknown Attention

当 source无法判断：

```text
UNKNOWN
```

必须显示。

---

# 54. No Dismiss In V1

Critical/High attention：

```text
cannot be locally dismissed
```

---

# 55. Acknowledgement

如果源 domain有：

```text
Alert ACK
Incident ACK
```

应进入源页面处理。

Dashboard不发明自己的 ACK。

---

# 56. Attention Stable Key

例如：

```text
UNKNOWN_ORDER:<orderId>
INCIDENT:<incidentId>
CLOCK:GLOBAL
INTEGRITY:<findingId>
```

---

# 57. Attention Ordering

建议：

```text
CRITICAL
→ UNKNOWN
→ HIGH
→ WARNING
→ INFO
```

同级：

```text
oldest unresolved first
```

---

# 58. Ordering Is UX Only

不是业务优先级 authority。

---

# 59. Attention Empty State

显示：

```text
No current dashboard attention items
```

不能显示：

```text
System fully safe
```

---

# 60. Important

```text
Attention CLEAR
≠ Live Ready
```

必须在文案/组件语义中固定。

---

# 61. Global System Status Matrix

禁止使用：

```text
one giant green “System Healthy”
```

---

# 62. Status Matrix

建议展示以下 dimensions：

```text
Application
PostgreSQL
Redis
Market Data
Private Stream
Reconciliation
Clock
Data Integrity
Risk
Job Workers
Observability
Backup / DR
Configuration
Database Capacity
```

---

# 63. Matrix Cell

```text
GlobalSystemStatusItem
├── dimension
├── displayState
├── domainState
├── reasonCodes
├── asOf
├── freshness
├── route
└── statusHash
```

---

# 64. Display State

仅 UI normalization：

```text
NORMAL
DEGRADED
BLOCKED
UNKNOWN
NOT_APPLICABLE
```

---

# 65. Display State Is Not Business State

必须同时保留：

```text
domainState
```

---

# 66. Mapping

必须：

```text
code-defined
explicit
tested
fail-to-UNKNOWN
```

---

# 67. Unknown Domain Enum

前端/aggregator遇到未识别 enum：

```text
UNKNOWN
```

不是 NORMAL。

---

# 68. Example — PostgreSQL

```text
available + pool healthy
→ NORMAL

available but pressure high
→ DEGRADED

unavailable
→ BLOCKED

status unavailable
→ UNKNOWN
```

---

# 69. Example — Redis

```text
available
→ NORMAL

unavailable but DB authority intact
→ DEGRADED
```

一般不能因为 Redis down：

```text
claim authoritative data lost
```

---

# 70. Example — Clock

```text
HEALTHY
→ NORMAL

DEGRADED
→ DEGRADED

UNSAFE
→ BLOCKED

UNKNOWN
→ UNKNOWN
```

---

# 71. Example — Integrity

```text
PASS
→ NORMAL

WARNING/noncritical
→ DEGRADED

critical finding
→ BLOCKED

INDETERMINATE
→ UNKNOWN
```

---

# 72. Example — Reconciliation

```text
fresh + matched
→ NORMAL

stale but within degraded policy
→ DEGRADED

unsafe/mismatch blocks entry
→ BLOCKED

unknown
→ UNKNOWN
```

---

# 73. No Global Status Scalar Required

V1默认：

```text
status matrix + attention
```

优于：

```text
single overall state
```

---

# 74. Optional Attention Summary State

如果 UI需要 header summary：

```text
CLEAR
ATTENTION
CRITICAL
UNKNOWN
```

但必须明确：

```text
display-only
```

且 raw matrix仍展示。

---

# 75. Summary State Cannot Hide UNKNOWN

如果有：

```text
critical unknown source
```

summary至少：

```text
UNKNOWN or CRITICAL_WITH_UNKNOWN
```

实现不要只显示绿色。

---

# 76. Live Safety Summary

建议：

```text
LiveSafetyCard
```

---

# 77. Fields

```text
Environment
Account
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
LiveReadiness
ProductionAcceptance
ProductionReadinessReview
GoLiveApproval
lastChangedAt
```

---

# 78. Do Not Collapse Lifecycle

必须分别显示：

```text
Acceptance
Readiness
Approval
Guard
Live
```

---

# 79. Example

```text
Production Acceptance: PASS
Production Readiness: READY
Go-Live Approval: APPROVED
Guard: ARMED
Live: ENABLED
Restriction: NONE
```

---

# 80. Another Valid State

```text
Production Acceptance: PASS
Production Readiness: READY
Go-Live Approval: APPROVED
Guard: ARMED
Live: DISABLED
```

不能误报异常，

可能尚未执行 enable。

---

# 81. Another Valid State

```text
Live: ENABLED
Restriction: ENTRY_BLOCK
```

表示：

```text
Live technically enabled
but new entry blocked
```

---

# 82. No “Live = Green” Shortcut

---

# 83. Live Safety Deep Links

至少：

```text
/operations/live
/release/production-acceptance
/release/readiness
/release/go-live
```

---

# 84. No Enable Button On Overview

V1 Dashboard不提供：

```text
Enable Live
Clear Restriction
Arm Guard
```

---

# 85. Why

高风险 governance应在：

```text
dedicated detail/review page
```

完成。

---

# 86. Restrictive Emergency Shortcut

可提供：

```text
Go to Live Safety
```

而不是在 Dashboard直接执行。

---

# 87. Portfolio Summary

```text
PortfolioSummaryCard
```

---

# 88. Authoritative Values

至少：

```text
initialCapital
availableCapital
frozenCapital
positionCapital
costBasisCapital
unrealizedPnL
realizedPnL
equity
capitalUtilization
openPositionCount
pendingEntryCount
pendingExitCount
deepHoldCount
```

---

# 89. Financial Formula Authority

来自 backend。

Dashboard不重算：

```text
CostBasisCapital
Equity
CapitalUtilization
```

---

# 90. Precision

API：

```text
DecimalString
```

---

# 91. Display

显示 quote currency。

---

# 92. PnL

至少分：

```text
Realized
Unrealized
Total/Equity effect
```

不要一个“Profit”数字。

---

# 93. Position Count

必须区分：

```text
OPEN
DEEP_HOLD
PENDING_ENTRY
PENDING_EXIT
```

---

# 94. Closed Position

不进入 active count。

---

# 95. Portfolio As-Of

必须显示。

---

# 96. Portfolio Deep Link

```text
/trading/portfolio
```

---

# 97. Trading Execution Summary

```text
TradingExecutionSummaryCard
```

---

# 98. Fields

至少：

```text
ordersOpen
ordersPartiallyFilled
ordersUnknown
oldestUnknownAge
executionRequestsPending
executionRequestsRecoveryRequired
fillsRecentCount
lastFillAt
privateStreamState
lastPrivateEventAt
```

---

# 99. UNKNOWN Order Priority

只要：

```text
ordersUnknown > 0
```

必须进入：

```text
Attention Required
```

---

# 100. Oldest Unknown

显示：

```text
age
```

但不自行决定 recovery action。

---

# 101. Orders Deep Link

例如：

```text
/trading/orders?status=UNKNOWN
```

---

# 102. Execution Backlog

必须区分：

```text
pending
recovery required
```

---

# 103. No Retry From Card

---

# 104. Fill Summary

近期 Fill只是观察信息。

---

# 105. No Fill Is Not Failure

---

# 106. Market Data Summary

```text
MarketDataSummaryCard
```

---

# 107. Fields Per Active Symbol/Interval

至少：

```text
symbol
interval
marketReadiness
lastClosedKlineOpenTime
lastClosedKlineCloseTime
lastClosedKlineReceivedAt
dataAge
gapState
recoveryState
websocketState
lastRecoveryAt nullable
```

---

# 108. Current Price

可以显示：

```text
latest display price
```

但必须注明：

```text
formal strategy decisions use closed Kline
```

---

# 109. Open Kline

可以显示：

```text
in-progress
```

但不得与：

```text
lastClosedKline
```

混淆。

---

# 110. Market Not Ready

进入 attention。

---

# 111. Gap Detected

进入 attention。

---

# 112. Recovery Replay

Dashboard可显示：

```text
recovered/replayed bars
```

但不能把 replay edge显示成：

```text
fresh trading trigger
```

---

# 113. Market Deep Links

```text
/market
/market/klines
/market/health
/market/recovery
```

---

# 114. Strategy Runtime Summary

```text
StrategyRuntimeSummaryCard
```

---

# 115. Fields

至少：

```text
activeChampion
championVersion
executionMode
signalReadiness
currentSignal
signalScore
lastSignalAt
lastDecision
lastDecisionAt
lastDecisionReasonCodes
runtimeRevision
```

---

# 116. No Signal If Not Ready

如果：

```text
SignalReadiness = NOT_READY
```

UI不能：

```text
treat last GREEN as current valid signal
```

---

# 117. Signal State

保留：

```text
GREEN
RED
NEUTRAL
```

与：

```text
READY/NOT_READY/FAILED
```

分开。

---

# 118. Signal Score

显示：

```text
[-1, 1]
```

但不是 order probability。

---

# 119. Last Decision

例如：

```text
OPEN_POSITION
CLOSE_POSITION
HOLD
NO_ACTION
```

按正式模型。

---

# 120. BUY Trigger ≠ Buy Order

Dashboard文案不得写：

```text
“Buy executed”
```

除非确有 Order/Fill。

---

# 121. Champion Does Not Rebind Positions

如果有旧 Position：

Dashboard可以显示：

```text
open positions by originating StrategyVersion
```

不能只显示当前 Champion。

---

# 122. Strategy Deep Links

```text
/strategies/champion
/strategies/signals
/strategies/decisions
```

---

# 123. Risk Summary

```text
RiskSummaryCard
```

---

# 124. Fields

至少：

```text
activeRiskPolicyVersion
riskSnapshotState
entryPermissionState
capitalUtilization
dailyNotionalUsage
openPositionUsage
loss/drawdown state where applicable
activeRiskLimitReasons
asOf
```

---

# 125. Entry Permission

必须来自 backend：

```text
risk/readiness/trading authority
```

Dashboard不模拟 TradeEligibility。

---

# 126. Risk Reason Codes

显示：

```text
LIMIT_REACHED
DATA_STALE
POLICY_INACTIVE
...
```

按正式 backend reason code。

---

# 127. Risk Limit Active

如果导致 new entry block：

进入 attention。

---

# 128. Risk Does Not Mean Liquidate

Dashboard不得：

```text
“Risk limit reached → Sell”
```

---

# 129. Risk Deep Link

```text
/trading/risk
```

---

# 130. Reconciliation Summary

```text
ReconciliationSummaryCard
```

---

# 131. Fields

至少：

```text
state
lastStartedAt
lastCompletedAt
freshness
accountBalanceMatch
openOrderMatch
fillMatch
positionDerivedMatch
unresolvedMismatchCount
externalManualActivityCount
```

---

# 132. Reconciliation State

来自 10B/12O。

---

# 133. Unresolved Mismatch

进入：

```text
Attention
```

按 severity。

---

# 134. External Manual Activity

明确显示：

```text
classified external activity
```

---

# 135. No Dashboard Auto-Fix

---

# 136. Deep Link

```text
/trading/reconciliation
```

---

# 137. Incident Summary

```text
IncidentSummaryCard
```

---

# 138. Fields

至少：

```text
openSEV1
openSEV2
openSEV3
openSEV4
mitigatingCount
recoveryInProgressCount
oldestCriticalIncidentAt
latestIncident
```

---

# 139. SEV1/SEV2

进入 Attention。

---

# 140. Incident RESOLVED

不表示：

```text
restriction cleared
```

Dashboard两者分开显示。

---

# 141. Incident Deep Link

```text
/operations/incidents
```

---

# 142. Alert Summary

可与 Incident卡同区域，

但必须分开：

```text
FIRING alerts
ACKNOWLEDGED alerts
RECOVERED alerts
```

---

# 143. Recovered Alert

不从 Incident card推断 incident resolved。

---

# 144. Integrity Summary

```text
IntegritySummaryCard
```

---

# 145. Fields

至少：

```text
overallIntegrityState
criticalFindingCount
highFindingCount
indeterminateRuleCount
latestVerificationAt
latestRepairAt nullable
repairInProgress
```

---

# 146. Critical Finding

进入 Attention。

---

# 147. Indeterminate Integrity

不能显示绿色。

---

# 148. Repair In Progress

显示：

```text
Repair in progress
```

不代表已恢复。

---

# 149. Deep Link

```text
/operations/integrity
```

---

# 150. Clock Summary

```text
ClockSummaryCard
```

---

# 151. Fields

至少：

```text
clockHealth
hostClockState
exchangeClockState
offset
uncertainty
lastSyncAt
```

---

# 152. Clock UNSAFE

进入 Attention。

---

# 153. Clock UNKNOWN

进入 Attention。

---

# 154. No Frontend Clock Health Calculation

---

# 155. Deep Link

```text
/operations/clock
```

---

# 156. Platform Summary

建议：

```text
PlatformSummaryCard
```

内部列：

```text
Application
PostgreSQL
Redis
Job Workers
Observability
Config
Backup
Database Capacity
```

---

# 157. Application

显示：

```text
build identity
uptime
readiness endpoint state
```

但：

```text
app readiness ≠ Live readiness
```

---

# 158. PostgreSQL

至少：

```text
availability
pool utilization summary
capacity pressure
```

---

# 159. Redis

至少：

```text
availability
memory pressure
```

并注明：

```text
cache/rebuildable
```

---

# 160. Job Workers

至少：

```text
LIVE_CRITICAL queue
RECOVERY queue
OPERATIONAL queue
RESEARCH queue
dead letter / recovery required
worker stalled state
```

---

# 161. Research Queue Pressure

不能与：

```text
LIVE_CRITICAL
```

混成单一 backlog。

---

# 162. Observability

显示：

```text
telemetry healthy?
critical blind spots?
```

---

# 163. Config

显示：

```text
active revision
convergence
critical drift
```

---

# 164. Backup / DR

显示：

```text
latest backup verification
latest restore drill
status
```

---

# 165. Database Capacity

显示：

```text
pressure level
disk/headroom summary
forecast confidence
```

---

# 166. Database Capacity UNKNOWN

不显示绿色。

---

# 167. Platform Deep Links

分别：

```text
/system/database
/system/capacity
/operations/jobs
/system/config
/operations/dr
```

---

# 168. Release / Production Summary

```text
ReleaseProductionSummaryCard
```

---

# 169. Fields

至少：

```text
deployedRelease
backendArtifactDigestShort
frontendArtifactDigestShort
schemaVersion
configSnapshotRevision
currentReleaseCandidate nullable
ValidationGate state nullable
ProductionAcceptance state
ProductionReadiness state
latestGoLiveExecution state nullable
```

---

# 170. Release Candidate Is Not Deployed Release

必须分开。

---

# 171. Production Acceptance

可：

```text
PASS
FAIL
INDETERMINATE
STALE
```

---

# 172. Production Readiness

可：

```text
READY
NOT_READY
INDETERMINATE
STALE
```

---

# 173. Latest Go-Live

显示：

```text
approval/execution lifecycle
```

不要只显示：

```text
last go-live = success
```

---

# 174. Release Deep Links

```text
/release/candidates
/release/deployments
/release/production-acceptance
/release/readiness
/release/go-live
```

---

# 175. Research Summary

V1不放在首屏核心区域。

可在低优先级或按 permission显示：

```text
running backtests
running experiments
running shadow validations
AI research jobs
```

---

# 176. Research Must Not Distract From Live Safety

---

# 177. Attention vs Research

Research failure：

默认不进入顶级 Attention，

除非：

```text
it affects production platform health
```

---

# 178. Dashboard API

建议：

```http
GET /api/v1/operator-overview
```

---

# 179. Query Params

允许 bounded：

```text
symbol
sections
```

---

# 180. `sections`

Allowlist：

```text
LIVE_SAFETY
ATTENTION
PORTFOLIO
TRADING
MARKET
STRATEGY
RISK
RECONCILIATION
INCIDENTS
INTEGRITY
CLOCK
PLATFORM
RELEASE
RESEARCH
```

---

# 181. No Arbitrary Field Selection

---

# 182. Default Request

返回：

```text
all permitted overview sections
```

---

# 183. Section Refresh

Frontend可：

```text
GET /api/v1/operator-overview?sections=TRADING
```

---

# 184. Partial Failure Response

HTTP整体可：

```text
200
```

同时：

```text
dataStatus = PARTIAL
```

如果 aggregate service正常但个别 section不可用。

---

# 185. Full Aggregator Failure

例如认证/核心请求失败：

```text
appropriate 4xx/5xx
```

---

# 186. Permission Omission

不是 500。

---

# 187. API DTO

建议：

```ts
interface OperatorOverviewResponse {
  snapshotId: string;
  generatedAt: string;
  dataStatus: 'COMPLETE' | 'PARTIAL' | 'FAILED';
  scope: OperatorOverviewScopeDto;
  attention: DashboardSectionResult<AttentionItemDto[]>;
  liveSafety: DashboardSectionResult<LiveSafetySummaryDto>;
  portfolio?: DashboardSectionResult<PortfolioSummaryDto>;
  trading?: DashboardSectionResult<TradingExecutionSummaryDto>;
  market?: DashboardSectionResult<MarketDataSummaryDto>;
  strategy?: DashboardSectionResult<StrategyRuntimeSummaryDto>;
  risk?: DashboardSectionResult<RiskSummaryDto>;
  reconciliation?: DashboardSectionResult<ReconciliationSummaryDto>;
  incidents?: DashboardSectionResult<IncidentSummaryDto>;
  integrity?: DashboardSectionResult<IntegritySummaryDto>;
  clock?: DashboardSectionResult<ClockSummaryDto>;
  platform?: DashboardSectionResult<PlatformSummaryDto>;
  release?: DashboardSectionResult<ReleaseProductionSummaryDto>;
}
```

---

# 188. Decimal Fields

全部：

```text
string
```

---

# 189. Time

全部：

```text
ISO-8601 UTC Instant
```

---

# 190. Enum

```text
UPPER_SNAKE_CASE
```

---

# 191. API Permissions

Aggregator根据 `ActorContext`：

```text
filters sections server-side
```

---

# 192. API Does Not Elevate Permission

---

# 193. Section Query Ports

推荐通过各 module `api` 暴露只读 query。

例如：

```text
MarketOverviewQuery
PortfolioOverviewQuery
TradingOverviewQuery
StrategyOverviewQuery
RiskOverviewQuery
ReconciliationOverviewQuery
OperationsOverviewQuery
ReleaseOverviewQuery
```

---

# 194. These Are Read Contracts

不得：

```text
mutate
trigger recovery
trigger reconciliation
trigger refresh side effect
```

---

# 195. No External Network On Overview Load

Dashboard query默认不得直接调用：

```text
Binance REST
AI provider
OIDC provider
```

---

# 196. Why

Page load不能：

```text
become operational side effect / latency amplifier
```

---

# 197. External State Source

使用：

```text
latest persisted/reconciled authoritative observation
```

---

# 198. Exception

如果某模块现有 health adapter本身需要轻量 external probe，

Dashboard也不应主动触发。

由后台：

```text
scheduled/operational health subsystem
```

维护结果。

---

# 199. No DB Giant Join

Aggregator不写：

```text
one cross-domain SQL join
```

绕过 modules。

---

# 200. Query Performance

12J workload class：

```text
OPERATIONAL
```

---

# 201. Overview Query Budget

必须：

```text
bounded
```

且不允许 research-heavy scans。

---

# 202. No Full History Scan

所有 summary应基于：

```text
indexed current state
bounded recent range
pre-existing metrics/read model
```

---

# 203. Snapshot Parallelism

不同 section可：

```text
bounded parallel read
```

---

# 204. No Unbounded Future Fan-Out

---

# 205. Section Timeout

每 section有：

```text
bounded read timeout
```

---

# 206. Timeout Result

```text
UNAVAILABLE / INDETERMINATE
```

不伪造 0。

---

# 207. Aggregator Transaction

不使用：

```text
one DB transaction around all modules
```

---

# 208. No Network Inside DB Transaction

---

# 209. Cache

可选短时：

```text
in-memory
Redis
```

用于 overview summary。

---

# 210. Cache Is Not Authority

Redis丢失：

```text
rebuild
```

---

# 211. Cache Hit Response

仍保留：

```text
sourceAsOf
```

---

# 212. Do Not Reset `asOf` To Cache Read Time

---

# 213. Cache TTL

短且配置化。

---

# 214. Safety-Critical Summary

例如：

```text
Live
Guard
Restriction
UNKNOWN Orders
```

不应因长 cache TTL失真。

---

# 215. Preferred

Safety-sensitive data：

```text
direct latest DB/read model
```

非 critical card可短 cache。

---

# 216. SSE Integration

Dashboard不需要专用“全量 snapshot stream”。

---

# 217. Client Strategy

```text
initial REST overview snapshot
→ subscribe SSE
→ relevant event invalidates section
→ debounce
→ refetch section
```

---

# 218. Relevant Event Examples

```text
OrderChanged
FillObserved
PositionChanged
PortfolioChanged
RiskStateChanged
MarketReadinessChanged
IncidentChanged
IntegrityChanged
ClockHealthChanged
LiveStateChanged
ReleaseStateChanged
```

名称按现有正式 events/contracts实现。

---

# 219. Do Not Invent Duplicate Domain Events

如果已有：

```text
OrderFilledEvent
KlineClosedEvent
...
```

优先复用 projection/application event。

---

# 220. UI Invalidation Map

建议：

```ts
const eventToDashboardSections: Record<EventType, DashboardSection[]>
```

---

# 221. Debounce

高频 market/fill事件：

```text
bounded debounce/coalescing
```

避免 API storm。

---

# 222. Safety Event

Live/Restriction/UNKNOWN Order：

可以：

```text
immediate refresh
```

---

# 223. SSE Lost

显示：

```text
Realtime disconnected
```

并启动：

```text
bounded polling fallback
```

---

# 224. Polling Fallback

不能高频打 DB。

---

# 225. Poll Interval

配置化。

---

# 226. SSE Reconnect

连接恢复：

```text
RESYNC if required
→ full relevant REST refresh
```

---

# 227. Revision

Section response：

可带：

```text
sourceRevision
```

防旧 response覆盖新状态。

---

# 228. Async Request Race

必须：

```text
latest requested/accepted revision wins
```

---

# 229. Frontend Page Structure

建议：

```text
unm/src/pages/overview/
├── OperatorOverviewPage.vue
├── components/
│   ├── AttentionRequiredPanel.vue
│   ├── LiveSafetyCard.vue
│   ├── PortfolioSummaryCard.vue
│   ├── TradingExecutionSummaryCard.vue
│   ├── MarketDataSummaryCard.vue
│   ├── StrategyRuntimeSummaryCard.vue
│   ├── RiskSummaryCard.vue
│   ├── ReconciliationSummaryCard.vue
│   ├── IncidentSummaryCard.vue
│   ├── IntegritySummaryCard.vue
│   ├── ClockSummaryCard.vue
│   ├── GlobalSystemStatusMatrix.vue
│   ├── PlatformSummaryCard.vue
│   └── ReleaseProductionSummaryCard.vue
├── overview.api.ts
├── overview.types.ts
├── overview.adapters.ts
├── overview.events.ts
└── overview.spec.ts
```

---

# 230. Page Component

`OperatorOverviewPage.vue`：

只负责：

```text
layout
section coordination
refresh
error boundaries
```

---

# 231. Card Components

不能自己：

```text
call arbitrary module APIs
```

优先由：

```text
page composable/query
```

统一获取 snapshot。

---

# 232. Composable

建议：

```ts
useOperatorOverview()
```

---

# 233. Composable Responsibilities

```text
load snapshot
refresh selected sections
SSE invalidation
partial errors
loading state
revision protection
```

---

# 234. No Business Calculations In Composable

---

# 235. Attention Adapter

只把 backend attention DTO：

```text
map to route/icon/label
```

不重新决定：

```text
whether order is UNKNOWN
```

---

# 236. Status Matrix Adapter

可以：

```text
domain state → display token
```

但 mapping必须 code-defined/tested。

---

# 237. Dashboard Grid

Desktop建议：

```text
12-column responsive grid
```

---

# 238. Priority Sizes

建议：

```text
Attention Required: full width
Live Safety: 6
Portfolio: 6
Trading: 6
Market: 6
Risk/Reconciliation: 6/6
Operations/Integrity/Clock: grouped
Platform/Release: lower
```

---

# 239. No Exact Pixel Contract

---

# 240. Attention Height

如果很多 items：

```text
show top N
+
View all / source links
```

---

# 241. No Infinite Attention Feed

---

# 242. Attention Top N

配置/常量：

```text
bounded
```

例如 10，

不作为 business policy。

---

# 243. Critical Items Never Hidden Behind “More” If Space Allows

至少显示：

```text
critical count
```

---

# 244. Card Header

统一：

```text
title
status
asOf
deep-link
refresh indicator
```

---

# 245. Card Stale Banner

如果 stale：

```text
visible
```

---

# 246. Card Unavailable

显示：

```text
Data unavailable
correlationId
retry read
```

---

# 247. No Zero Placeholder

错误示例：

```text
UNKNOWN Orders: 0
```

当 query失败。

正确：

```text
UNKNOWN Orders: unavailable
```

---

# 248. Portfolio Financial Display

建议：

```text
Available
Frozen
Position Capital
Equity
Realized PnL
Unrealized PnL
Utilization
```

---

# 249. PnL Positive/Negative

可颜色辅助，

但同时：

```text
sign + text/number
```

---

# 250. No “Good/Bad” Profit Label

PnL是事实。

---

# 251. Sparkline

可显示：

```text
equity / realized PnL recent trend
```

但：

```text
optional
```

---

# 252. Trend Source

必须来自：

```text
backend timeseries/read model
```

---

# 253. No Client Reconstruct Ledger

---

# 254. Market Mini Chart

可显示：

```text
latest closed Klines
```

---

# 255. Open Kline

如果显示：

```text
different visual style
```

并明确：

```text
IN_PROGRESS
```

---

# 256. Strategy Signal Display

显示：

```text
Signal
Readiness
Score
Last Edge
```

---

# 257. Edge

例如：

```text
BUY_TRIGGER
SELL_CANDIDATE
NONE
```

如果 backend有对应 read model。

---

# 258. Recovery Edge

必须：

```text
not rendered as fresh Live trigger
```

---

# 259. Decision Reason Codes

最多显示：

```text
top/bounded list
```

详细页查看完整。

---

# 260. Risk Usage Bars

可显示：

```text
current / limit
```

---

# 261. Unknown Limit

不画：

```text
0/0
```

显示 unknown。

---

# 262. Risk Limit Nearness

Dashboard不自行决定：

```text
warning threshold
```

由 backend policy state提供。

---

# 263. Reconciliation Mismatch Count

如果无法计算：

```text
unknown
```

---

# 264. Platform Matrix

优先：

```text
compact rows
```

而不是十几个大卡。

---

# 265. Database / Redis

必须有：

```text
authority distinction
```

可在 tooltip：

```text
PostgreSQL: authoritative
Redis: rebuildable cache
```

---

# 266. Global System Status Help

提供：

```text
What do these statuses mean?
```

链接：

```text
STATUS-SEMANTICS
```

---

# 267. No “All Systems Operational” Unless Strictly Qualified

V1建议完全不使用此文案。

---

# 268. Preferred Empty Attention Copy

```text
No current attention items from monitored dashboard sources.
```

---

# 269. Preferred Normal Matrix Copy

逐项：

```text
Normal
```

不做 overall “safe”。

---

# 270. Permission-Aware Layout

无某 section permission：

```text
layout reflow
```

---

# 271. No “Access denied card” For Every Hidden Section

避免暴露资源存在。

---

# 272. Exception

如果用户 direct route/access：

显示 403。

---

# 273. Dashboard Section Availability

如果 backend明确返回：

```text
OMITTED_BY_PERMISSION
```

Frontend可直接不渲染。

---

# 274. Auditor View

可看到：

```text
Incidents
Integrity
Release
Audit-oriented status
```

按 permissions。

---

# 275. Researcher View

可看到：

```text
Market
Strategy
Research status
```

但无 Trading sensitive details如果无permission。

---

# 276. Trading Operator View

重点：

```text
Portfolio
Positions
Orders
Risk
Reconciliation
Market
```

---

# 277. Live Admin View

增加：

```text
Live safety
Readiness
Incidents
```

---

# 278. System Admin View

可看到：

```text
Platform
Database
Config
Jobs
```

但不因为 SYSTEM_ADMIN role自动获得 business details。

---

# 279. Dashboard Is Not Custom Per Role

同一 IA，

只是：

```text
permission-driven sections
```

---

# 280. Error Boundary Per Section

某一 card崩溃：

```text
other cards remain usable
```

---

# 281. Frontend Component Error

记录 safe telemetry。

---

# 282. API Partial Failure

也只影响对应 card。

---

# 283. Global Context Failure

如果：

```text
environment / Live safety unavailable
```

页面必须：

```text
safe degraded
```

Production mutation elsewhere仍受 14A规则限制。

---

# 284. Dashboard Has No Mutation Actions

因此 14B page本身：

```text
remains read-only
```

---

# 285. Manual Refresh

允许：

```text
Refresh
```

---

# 286. Refresh Is Read-Only

---

# 287. Per-Card Refresh

可选。

---

# 288. Refresh Throttling

避免用户：

```text
spam refresh
```

造成 DB压力。

---

# 289. Last Updated

每 card：

```text
source asOf
```

比：

```text
“just now”
```

更重要。

---

# 290. Relative Age

可附：

```text
12s ago
```

但 hover显示 exact UTC。

---

# 291. Browser Tab Visibility

后台 tab恢复时：

```text
refresh critical sections
```

---

# 292. Do Not Assume SSE Buffered Forever

---

# 293. Network Offline

显示：

```text
API disconnected
```

保留旧数据但全部：

```text
stale/degraded indication
```

---

# 294. Offline Data

不能继续显示：

```text
normal fresh
```

---

# 295. Authentication Expiry

Dashboard清数据并返回 login。

---

# 296. Sensitive Data

Overview响应禁止：

```text
SecretRef values
credential metadata beyond safe profile identity
raw AI prompts
raw audit sensitive payload
```

---

# 297. PII

尽量不显示：

```text
email
```

作为 operator card内容。

---

# 298. Actor Display

Header按 14A处理。

---

# 299. Attention Links

必须使用：

```text
QspEntityLink / named route
```

---

# 300. No Raw URL Construction

---

# 301. Card Actions

允许：

```text
View details
View UNKNOWN orders
View incidents
View readiness
```

---

# 302. Forbidden Card Actions

V1至少禁止：

```text
Submit Order
Cancel Order
Enable Live
Clear Restriction
Activate RiskPolicy
Switch Champion
Approve Promotion
Run Repair
Run Reconciliation
Retry Job
Deploy
```

---

# 303. Why

Overview应避免：

```text
high-risk action density
```

---

# 304. Operational Shortcut

如果未来需要 emergency restrictive action，

另文档单独设计，

不能偷偷加入。

---

# 305. Backend Attention Builder

建议：

```java
public interface DashboardAttentionQuery {
    List<DashboardAttentionItem> findCurrentAttention(
        ActorContext actor,
        OperatorOverviewScope scope
    );
}
```

---

# 306. Attention Builder Must Not Query Internals Directly

可通过：

```text
public read APIs
```

组合。

---

# 307. Attention Policy

code-defined：

```text
DashboardAttentionPolicy
```

---

# 308. Attention Policy Is Presentation Policy

不改变：

```text
domain risk / incident / restriction
```

---

# 309. Attention Policy Version

建议：

```text
code version/hash
```

用于 debug，

无需业务DB治理。

---

# 310. Rule Example — UNKNOWN_ORDER

```text
Order status = UNKNOWN
→ CRITICAL/HIGH attention per domain policy
→ link Order detail
```

具体 severity优先来自 domain。

---

# 311. Rule Example — CLOCK_UNSAFE

```text
ClockHealth = UNSAFE
→ attention
```

---

# 312. Rule Example — REDIS_UNAVAILABLE

```text
Redis unavailable
→ WARNING/HIGH platform attention
```

不宣称 financial loss。

---

# 313. Rule Example — LIVE_ENABLED

```text
environment = PRODUCTION
AND Live = ENABLED
→ persistent high-visibility informational attention
```

---

# 314. Rule Example — RESEARCH_BACKTEST_FAIL

默认：

```text
not global attention
```

---

# 315. Attention Rule Unknown

如果 source状态不认识：

```text
UNKNOWN attention / status
```

---

# 316. No Suppression By Healthy Related State

例如：

```text
Market READY
```

不能 suppress：

```text
Clock UNKNOWN
```

---

# 317. Duplicate Attention

相同 root source：

避免多个重复 item。

---

# 318. Example

UNKNOWN Order：

不要同时生成：

```text
UNKNOWN_ORDER
ORDER_RECOVERY_REQUIRED
EXECUTION_DEGRADED
```

三个同义 item，

除非它们代表不同 operator action。

---

# 319. Correlation

Attention item可带：

```text
correlationId
```

方便跳 Audit/Incident。

---

# 320. No Dismissal Persistence

V1无 dashboard-only dismiss DB表。

---

# 321. Global System Status Backend

建议：

```java
public interface GlobalSystemStatusQuery {
    GlobalSystemStatusMatrix getStatus(
        ActorContext actorContext
    );
}
```

---

# 322. It Is Read-Only

---

# 323. Source Dimensions

每 dimension必须标：

```text
source
domainState
observedAt
```

---

# 324. Missing Source

```text
UNKNOWN
```

---

# 325. Observability Blindness

如果 metrics/log pipeline本身失效：

Status Matrix：

```text
Observability = BLOCKED/UNKNOWN
```

按 12D。

---

# 326. No Incidents Due To No Observability

不能：

```text
incident count 0
→ system normal
```

当 observability blind。

---

# 327. Backend Endpoint Split

可以：

```text
GET /api/v1/operator-context
GET /api/v1/operator-overview
```

---

# 328. `operator-context`

由 14A：

```text
environment
actor
Live
Guard
Restriction
connection/bootstrap metadata
```

---

# 329. `operator-overview`

由 14B：

```text
operational sections
```

---

# 330. Do Not Duplicate Conflicting Safety Values

如果两 endpoint都返回安全状态：

必须来自：

```text
same underlying query contract
```

---

# 331. Frontend Reconciliation

GlobalContextBar为：

```text
persistent primary display
```

Dashboard card为：

```text
expanded detail
```

---

# 332. If Values Differ

Frontend：

```text
show inconsistency / refresh
```

不静默选绿色那个。

---

# 333. Snapshot Consistency Marker

可返回：

```text
safetyRevision
```

用于比较。

---

# 334. No Optimistic Safety State

---

# 335. Dashboard API Contract Tests

至少：

```text
all Decimal as string
UTC Instant
permission filtering
partial response
unknown enums
missing section
source revisions
freshness
no secrets
```

---

# 336. Database Query Tests

至少：

```text
UNKNOWN orders count
oldest UNKNOWN
open position counts
portfolio summary
latest reconciliation
latest incident
latest integrity finding
```

通过各模块 query实现测试。

---

# 337. No H2

PostgreSQL 18 Testcontainers。

---

# 338. Redis Loss Test

Dashboard：

```text
Redis section DEGRADED
other authoritative sections still render
```

---

# 339. DB Loss Test

Dashboard：

```text
critical sections unavailable
PostgreSQL BLOCKED
```

不能显示旧 cache为 fresh authority。

---

# 340. Cache Stale Test

Redis有旧 overview：

DB恢复前：

```text
must not relabel as fresh
```

---

# 341. Permission Tests

至少：

```text
OVERVIEW_READ only
PORTFOLIO_READ missing
TRADING read missing
SYSTEM read missing
AUDIT-only actor
mixed permissions
```

---

# 342. No Data Leakage Test

hidden section fields：

```text
not serialized
```

---

# 343. Attention Tests

至少：

```text
UNKNOWN Order
critical incident
clock unsafe
integrity critical
reconciliation stale
entry block
Redis down
database capacity critical
Live enabled
no attention
```

---

# 344. Attention Clear Test

无 item：

UI文案：

```text
No current attention items
```

不是：

```text
Safe to trade
```

---

# 345. Status Matrix Tests

每 dimension：

```text
normal
degraded
blocked
unknown
```

---

# 346. Unknown Enum Test

新 backend enum：

```text
frontend maps UNKNOWN
```

---

# 347. Portfolio Tests

验证：

```text
available
frozen
position
cost basis
equity
realized/unrealized
utilization
```

不在前端重算。

---

# 348. Zero Vs Unavailable Test

```text
openPositionCount = 0
```

与：

```text
section unavailable
```

不同。

---

# 349. Trading Tests

```text
UNKNOWN count
partial fill count
recovery required
last fill
private stream down
```

---

# 350. Market Tests

```text
ready
gap
recovering
stale
open candle
closed candle
```

---

# 351. Strategy Tests

```text
READY GREEN
NOT_READY with previous GREEN
FAILED
last Decision
Champion
```

NOT_READY不得显示：

```text
active GREEN
```

无说明。

---

# 352. Risk Tests

```text
entry allowed
entry blocked
snapshot stale
policy missing
```

---

# 353. Reconciliation Tests

```text
matched
mismatch
stale
in progress
external manual activity
```

---

# 354. Incident Tests

```text
SEV1
RECOVERED alert + open incident
resolved incident + restriction still active
```

---

# 355. Integrity Tests

```text
PASS
critical
indeterminate
repair in progress
```

---

# 356. Clock Tests

```text
HEALTHY
DEGRADED
UNSAFE
UNKNOWN
```

---

# 357. Platform Tests

```text
Postgres down
Redis down
worker stalled
config drift
capacity critical
backup stale
observability blind
```

---

# 358. Release Tests

```text
RC validating
release deployed
ProductionAcceptance stale
Readiness not ready
Go-Live approved but Live disabled
Live enabled with entry block
```

---

# 359. SSE Tests

至少：

```text
Order event refreshes Trading
Portfolio event refreshes Portfolio
Clock event refreshes Clock
Incident event refreshes Incidents
high-frequency market debounce
SSE disconnect fallback
RESYNC_REQUIRED
```

---

# 360. Async Race Test

older REST response：

```text
must not overwrite newer revision
```

---

# 361. Partial Failure Test

Portfolio fails，

Market/Trading still visible。

---

# 362. Card Error Boundary Test

one component exception：

other cards render。

---

# 363. Browser Visibility Test

tab hidden较久：

return
→ critical sections refresh。

---

# 364. Offline Test

old data变 stale/degraded，

not normal.

---

# 365. Frontend Permission Test

backend omits section：

card absent。

---

# 366. Deep Link Tests

Attention：

```text
UNKNOWN order
→ /trading/orders/:id
```

Incident：

```text
→ /operations/incidents/:id
```

Integrity：

```text
→ /operations/integrity/:id
```

---

# 367. No Mutation Test

mount `/overview`：

断言：

```text
no POST
no PUT
no PATCH
no DELETE
```

---

# 368. Refresh No Mutation Test

同样。

---

# 369. Playwright — Overview Basic

场景：

```text
login
→ /overview
→ environment visible
→ GlobalContext visible
→ Attention
→ Portfolio
→ Trading
→ Market
```

---

# 370. Playwright — UNKNOWN Order

FakeExchange造成 UNKNOWN：

```text
Attention item appears
→ click
→ Order detail
→ status UNKNOWN
```

---

# 371. Playwright — Redis Loss

stop Redis：

```text
Redis degraded
Portfolio/Orders authoritative data remains
```

---

# 372. Playwright — Clock Unsafe

注入 clock skew：

```text
Clock BLOCKED
Attention appears
Risk/entry block visible
```

---

# 373. Playwright — Integrity Critical

注入 finding：

```text
Integrity BLOCKED
Attention
restriction visible
```

---

# 374. Playwright — Permission Filtering

Researcher无 Portfolio read：

```text
Portfolio card absent
direct Portfolio route denied
```

---

# 375. Playwright — SSE Disconnect

```text
Realtime disconnected
poll fallback
no fake fresh state
```

---

# 376. Playwright — Production Context

production-like acceptance env：

```text
PRODUCTION
Account
Live
Guard
Restriction
```

always visible.

---

# 377. Playwright — Release State Separation

必须同时能看到：

```text
Deployed Release
Production Acceptance
Readiness
Live
```

不同状态。

---

# 378. Accessibility

至少：

```text
cards have headings
status has text
attention list keyboard accessible
deep links keyboard accessible
charts have text alternatives/summary
```

---

# 379. Chart Accessibility

如果 sparkline存在：

必须有：

```text
numeric summary
```

---

# 380. No Critical Information Chart-Only

---

# 381. Responsive

1280+：

完整布局。

较窄：

```text
cards stack
Attention remains top
GlobalContext remains visible
```

---

# 382. Mobile Read-Only

至少能看到：

```text
Attention
Live/Guard/Restriction
critical incidents
```

---

# 383. No Mobile High-Risk Mutation

本页本来无 mutation。

---

# 384. Backend Observability

Dashboard endpoint metrics：

```text
qsp_operator_overview_requests_total{result}
qsp_operator_overview_duration_seconds
qsp_operator_overview_section_failures_total{section}
qsp_operator_overview_partial_total
```

---

# 385. Section Label Cardinality

固定 allowlist，

可用于 metric。

---

# 386. No User ID Metric Label

---

# 387. No Symbol If Unbounded

如 symbol数量未来高，

metric不直接 label symbol。

---

# 388. Slow Dashboard Alert

可：

```text
release/platform alert
```

但不自动影响 trading。

---

# 389. Dashboard Failure Is Not Automatically Live Halt

除非 underlying source本身：

```text
safety condition
```

---

# 390. Example

Overview endpoint down：

```text
operator console degraded
```

不等于：

```text
trading execution corrupt
```

---

# 391. But Observability Blindness

若 Dashboard failure来自：

```text
broader monitoring blindness
```

由 12D authority决定 restriction。

---

# 392. Audit

普通 Dashboard view：

V1无需业务审计。

---

# 393. Security Audit

认证/授权 denial仍由 security层记录。

---

# 394. No View Audit Noise

避免：

```text
every refresh writes DB audit
```

---

# 395. Performance

Overview endpoint目标：

```text
fast bounded operational query
```

---

# 396. No Hard SLA In This Spec

12L定义正式 benchmark。

---

# 397. Benchmark Scenario

建议新增：

```text
PERF-OPERATOR-OVERVIEW-001
```

---

# 398. Benchmark Data

包含：

```text
open positions
orders
incidents
jobs
market symbols
```

合理规模。

---

# 399. Performance Fail

不能通过：

```text
remove critical sections
```

解决。

---

# 400. Query Plan

12J对 critical overview queries：

```text
stable operation IDs
```

---

# 401. Suggested Operation IDs

例如：

```text
dashboard.overview
dashboard.attention
dashboard.portfolio-summary
dashboard.trading-summary
dashboard.market-summary
dashboard.platform-summary
dashboard.release-summary
```

---

# 402. Database Workload Class

```text
OPERATIONAL
```

---

# 403. No Research Workload In Overview Query

---

# 404. Retention

Dashboard本身不需要保存历史 snapshot。

---

# 405. Historical Trends

从：

```text
authoritative metrics/financial read model
```

查询。

---

# 406. No `dashboard_snapshot` Table Required V1

---

# 407. Exception

13A acceptance evidence可以保存：

```text
captured screenshot/snapshot ref
```

但不是 production dashboard persistence。

---

# 408. API Idempotency

GET：

```text
no Idempotency-Key required
```

---

# 409. ETag

可选。

---

# 410. Cache-Control

对 production operator data：

建议：

```text
private
no-store or short controlled caching
```

具体安全策略按 12B。

---

# 411. Browser Cache

不能导致：

```text
old safety state after reload
```

---

# 412. Global Context Priority

14A `operator-context`：

建议：

```text
no-store
```

---

# 413. Overview Snapshot

可：

```text
short-lived
```

但 safety sensitive sections保守。

---

# 414. API Error Details

Section failure：

可返回：

```text
reasonCode
correlationId
```

不返回 stack trace。

---

# 415. Section Reason Codes

例如：

```text
SOURCE_UNAVAILABLE
SOURCE_TIMEOUT
SOURCE_STALE
PERMISSION_OMITTED
UNKNOWN_SOURCE_STATE
```

---

# 416. No Raw Exception Message Contract

---

# 417. Reason Codes Stable

12I规则。

---

# 418. Frontend Status Copy

例如：

```text
Data unavailable
Last confirmed 2m ago
```

---

# 419. Avoid False Certainty

不要：

```text
Everything is fine
```

---

# 420. Dashboard Documentation

Codex必须生成：

```text
docs/frontend/OPERATOR-DASHBOARD.md
docs/frontend/GLOBAL-SYSTEM-STATUS.md
docs/frontend/DASHBOARD-ATTENTION-RULES.md
docs/frontend/DASHBOARD-DATA-FRESHNESS.md
```

---

# 421. OPERATOR-DASHBOARD

至少：

```text
layout
cards
permissions
deep links
read-only rule
```

---

# 422. GLOBAL-SYSTEM-STATUS

至少：

```text
dimensions
display normalization
domain state preservation
UNKNOWN handling
```

---

# 423. DASHBOARD-ATTENTION-RULES

至少：

```text
attention types
source domain
severity source
link
deduplication
no dismiss
```

---

# 424. DASHBOARD-DATA-FRESHNESS

至少：

```text
snapshot generatedAt
section asOf
fresh/stale/unknown
SSE disconnect
poll fallback
```

---

# 425. Implementation Tasks

## Task 1 — Overview Backend Facade

实现：

```text
OperatorOverviewQueryFacade
```

只读 composition。

## Task 2 — Overview DTO

实现：

```text
OperatorOverviewSnapshot
DashboardSectionResult
```

## Task 3 — Module Read Contracts

补齐必要的 public read API。

## Task 4 — Permission Filtering

server-side section filtering。

## Task 5 — Attention Query

实现 typed current attention。

## Task 6 — Global Status Matrix

实现 dimension normalization。

## Task 7 — Portfolio Summary

接入 authoritative portfolio read model。

## Task 8 — Trading Summary

Order/Execution/Fill/private-stream。

## Task 9 — Market Summary

Readiness/Kline/gap/recovery。

## Task 10 — Strategy Summary

Champion/Signal/Decision。

## Task 11 — Risk Summary

RiskPolicy/snapshot/entry state。

## Task 12 — Reconciliation Summary

freshness/mismatch/manual activity。

## Task 13 — Incident / Alert Summary

12D read model。

## Task 14 — Integrity Summary

12O read model。

## Task 15 — Clock Summary

12M read model。

## Task 16 — Platform Summary

Postgres/Redis/jobs/config/capacity/backup/observability。

## Task 17 — Release Summary

deployed release/acceptance/readiness/go-live。

## Task 18 — API Endpoint

```text
GET /api/v1/operator-overview
```

## Task 19 — Frontend Page

实现 `OperatorOverviewPage.vue`。

## Task 20 — Cards

实现第 229 节组件。

## Task 21 — useOperatorOverview

REST + SSE invalidation + partial refresh。

## Task 22 — Attention UX

无 local dismiss。

## Task 23 — Status Matrix UX

无 overall green light。

## Task 24 — Permission-Aware Layout

sections按 permission重排。

## Task 25 — Error/Freshness UX

0 ≠ unavailable。

## Task 26 — Deep Links

复用 14A EntityRouteRegistry。

## Task 27 — Accessibility

status/text/chart fallback。

## Task 28 — Observability

endpoint metrics。

## Task 29 — Tests

backend + frontend + Playwright。

## Task 30 — Traceability

13C requirements/scenarios。

## Task 31 — Documentation

生成第 420 节文件。

---

# 426. Required Backend Tests

至少：

```text
overview read-only
no external exchange call
no mutation application API call
permission filtered serialization
partial section failure
section timeout
source freshness
unknown enum
DecimalString
UTC Instant
attention dedupe
status normalization
Redis loss
Postgres loss
```

---

# 427. Read-Only Safety Test

请求：

```text
GET /api/v1/operator-overview
```

前后比较：

```text
Order count/state
Position state
Risk state
Job state
Reconciliation state
Live state
```

无 mutation。

---

# 428. No External Probe Test

Overview请求期间：

```text
FakeExchange normal endpoint request count unchanged
```

除非读取既有 local state。

---

# 429. No Reconciliation Trigger Test

Overview请求：

```text
does not enqueue ACCOUNT_RECONCILIATION
```

---

# 430. No Recovery Trigger Test

Overview请求：

```text
does not enqueue ORDER_RECOVERY / MARKET_GAP_RECOVERY
```

---

# 431. Permission Serialization Test

未经授权 section：

```text
sensitive DTO absent
```

---

# 432. Snapshot Time Test

`generatedAt`：

```text
QspClock
```

---

# 433. Section AsOf Test

保留 source authority time。

---

# 434. Cache Test

旧 source：

cache read不能更新 `asOf`。

---

# 435. Status Mapping Exhaustiveness

known domain states：

全部映射。

unknown：

```text
UNKNOWN
```

---

# 436. Attention Deduplication Test

同一个 UNKNOWN Order：

只生成一个 primary item。

---

# 437. Critical Attention Test

不能因为：

```text
other dimensions normal
```

消失。

---

# 438. Required Frontend Unit Tests

至少：

```text
layout
section omission
attention ordering
attention empty wording
status matrix
UNKNOWN visual
zero vs unavailable
DecimalString display
asOf display
route links
no mutation action
```

---

# 439. Component Tests

每核心 card：

```text
normal
stale
unknown
unavailable
permission omitted
```

---

# 440. Live Safety Card Tests

组合：

```text
Ready + Live disabled
Ready + Live enabled
Live enabled + entry block
Go-Live approved + Live disabled
Acceptance stale
Guard unknown
```

---

# 441. Portfolio Card Tests

精确 decimal展示。

---

# 442. Market Card Tests

open vs closed Kline视觉区分。

---

# 443. Strategy Card Tests

NOT_READY不把旧 GREEN当有效 current。

---

# 444. Incident Card Tests

Alert recovered但Incident open：

UI正确。

---

# 445. Release Card Tests

Deployed ≠ Accepted ≠ Ready ≠ Live。

---

# 446. Required Playwright Scenarios

新增/固定：

```text
E2E-UI-OVERVIEW-001
E2E-UI-OVERVIEW-UNKNOWN-ORDER-001
E2E-UI-OVERVIEW-REDIS-LOSS-001
E2E-UI-OVERVIEW-CLOCK-UNSAFE-001
E2E-UI-OVERVIEW-INTEGRITY-001
E2E-UI-OVERVIEW-PERMISSION-001
E2E-UI-OVERVIEW-SSE-001
E2E-UI-OVERVIEW-RELEASE-STATE-001
```

---

# 447. `E2E-UI-OVERVIEW-001`

验证：

```text
environment
GlobalContext
Attention
Live Safety
Portfolio
Trading
Market
status matrix
deep links
```

---

# 448. `E2E-UI-OVERVIEW-UNKNOWN-ORDER-001`

```text
FakeExchange timeout-after-accept
→ Order UNKNOWN
→ Attention
→ Orders UNKNOWN count
→ detail deep link
→ no retry action
```

---

# 449. `E2E-UI-OVERVIEW-REDIS-LOSS-001`

```text
Redis stop
→ Redis DEGRADED
→ PostgreSQL authoritative Portfolio/Orders remain
→ no fake data loss
```

---

# 450. `E2E-UI-OVERVIEW-CLOCK-UNSAFE-001`

```text
clock skew
→ Clock BLOCKED
→ attention
→ entry restriction visible
```

---

# 451. `E2E-UI-OVERVIEW-INTEGRITY-001`

```text
critical integrity finding
→ matrix BLOCKED
→ attention
→ detail link
```

---

# 452. `E2E-UI-OVERVIEW-PERMISSION-001`

```text
limited permissions
→ sections not serialized/rendered
→ direct route denied
```

---

# 453. `E2E-UI-OVERVIEW-SSE-001`

```text
event
→ affected section refresh
disconnect
→ realtime unavailable
reconnect
→ resync
```

---

# 454. `E2E-UI-OVERVIEW-RELEASE-STATE-001`

明确展示：

```text
deployed release
production acceptance
readiness
go-live
Live state
```

互不混淆。

---

# 455. Traceability Requirements

13C至少新增 Q0/Q1：

```text
Dashboard must not mutate system on load
UNKNOWN must not render healthy
0 must differ from unavailable
UNKNOWN Order must surface as attention
Production context must remain visible
Live/Guard/Restriction must remain separate
Redis loss must not imply authority loss
Dashboard must not recompute financial/risk/readiness authority
Dashboard must preserve section freshness
Permission-hidden section must not leak from backend
```

---

# 456. Q0 Candidate Requirements

至少：

```text
QSP-14B-REQ-001 Dashboard load is read-only
QSP-14B-REQ-002 UNKNOWN/STALE/INDETERMINATE never render healthy
QSP-14B-REQ-003 UNKNOWN Order surfaces in operator attention
QSP-14B-REQ-004 Live/Guard/Restriction states remain explicit and separate
QSP-14B-REQ-005 dashboard does not calculate authoritative PnL/Risk/Readiness
QSP-14B-REQ-006 unauthorized dashboard sections are not serialized to client
```

---

# 457. Q1 Candidate Requirements

至少：

```text
QSP-14B-REQ-007 section source freshness is visible
QSP-14B-REQ-008 zero and unavailable are distinguishable
QSP-14B-REQ-009 Redis loss preserves authoritative DB-backed dashboard facts
QSP-14B-REQ-010 partial section failure does not erase healthy independent sections
QSP-14B-REQ-011 SSE disconnect is visible and triggers bounded fallback
QSP-14B-REQ-012 release/acceptance/readiness/live are displayed separately
```

---

# 458. Production Acceptance Relevance

10F可检查：

```text
Operator Overview loads
Production context correct
Live/Guard/Restriction correct
critical statuses visible
```

---

# 459. Production Readiness Relevance

12P可引用：

```text
Dashboard operator visibility
```

但：

```text
Dashboard itself is not readiness evidence authority
```

---

# 460. Release Handoff Relevance

13E可要求：

```text
operator overview compatible with new Release
```

尤其新增 critical state时。

---

# 461. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Backend:
- OperatorOverviewQueryFacade:
- public module query contracts:
- no cross-module internal repository:
- read-only verification:
- permission filtering:
- section timeouts:
- partial response:

Snapshot:
- generatedAt:
- section asOf:
- sourceRevision:
- freshness:
- dataStatus:
- snapshot hash:

Attention:
- item model:
- rules:
- severity:
- dedupe:
- links:
- no dismiss:

Global System Status:
- dimensions:
- display states:
- domain-state preservation:
- UNKNOWN fallback:
- no overall green light:

Live Safety:
- Environment:
- Account:
- Live:
- Guard:
- Restriction:
- Acceptance:
- Readiness:
- Go-Live:

Portfolio:
- capital:
- equity:
- PnL:
- utilization:
- positions:

Trading:
- Orders:
- UNKNOWN:
- execution requests:
- recovery required:
- fills:
- private stream:

Market:
- readiness:
- last closed Kline:
- open Kline:
- gap:
- recovery:

Strategy:
- Champion:
- readiness:
- Signal:
- Score:
- Edge:
- Decision:

Risk:
- policy:
- snapshot:
- entry state:
- usage:
- reasons:

Reconciliation:
- freshness:
- mismatch:
- external activity:

Operations:
- Incidents:
- Alerts:
- Integrity:
- Clock:

Platform:
- Application:
- PostgreSQL:
- Redis:
- Jobs:
- Config:
- Observability:
- Backup/DR:
- Capacity:

Release:
- deployed release:
- RC:
- Validation:
- Production Acceptance:
- Readiness:
- Go-Live:

Frontend:
- OperatorOverviewPage:
- cards:
- useOperatorOverview:
- status matrix:
- attention panel:
- permission layout:
- error/freshness:

SSE:
- invalidation map:
- debounce:
- immediate safety refresh:
- polling fallback:
- resync:

Security:
- no hidden data serialization:
- no secrets:
- no mutation:
- no external probes:

Observability:
- endpoint metrics:
- section failures:

Traceability:
- QSP-14B requirements:
- E2E overview scenarios:

Documentation:
- OPERATOR-DASHBOARD.md
- GLOBAL-SYSTEM-STATUS.md
- DASHBOARD-ATTENTION-RULES.md
- DASHBOARD-DATA-FRESHNESS.md

Tests:
- backend:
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
- custom dashboard builder
- arbitrary widgets
- predictive anomaly scoring
- dashboard-side production mutations
- personalized analytics
- full Grafana replacement

TODO:
- ...

Blockers:
- ...
```

---

# 462. Acceptance Criteria

完成后必须满足：

1. Dashboard ≠ authority。
2. snapshot ≠ transactionally consistent global state。
3. dashboard healthy ≠ Live ready。
4. attention clear ≠ safe to trade。
5. runtime healthy ≠ Market ready。
6. Market ready ≠ Account ready。
7. Account ready ≠ reconciliation fresh。
8. reconciliation fresh ≠ clock healthy。
9. clock healthy ≠ integrity healthy。
10. integrity healthy ≠ Risk allows entry。
11. Risk allows entry ≠ Live enabled。
12. Live enabled ≠ entry allowed。
13. entry allowed ≠ Order submitted。
14. equity ≠ available capital。
15. realized ≠ unrealized PnL。
16. Redis healthy ≠ PostgreSQL healthy。
17. Redis down ≠ authority lost。
18. Alert ≠ Incident。
19. recovered ≠ resolved。
20. incident resolved ≠ restriction cleared。
21. restriction cleared ≠ re-armed。
22. deployed ≠ production accepted。
23. accepted ≠ ready。
24. ready ≠ Go-Live approved。
25. Go-Live approved ≠ Live enabled。
26. UNKNOWN ≠ zero。
27. unavailable ≠ empty。
28. no incidents ≠ observability healthy。
29. no UNKNOWN order ≠ execution fully healthy。
30. no position ≠ no risk。
31. no fill ≠ failure。
32. SSE connected ≠ domain freshness。
33. chart ≠ authority。
34. refresh ≠ reconciliation。
35. no authoritative PnL calculation。
36. no TradeEligibility calculation。
37. no LiveReadiness calculation。
38. no RiskAdmission calculation。
39. no Order recovery inference。
40. no Position from balances inference。
41. no HTTP-only health inference。
42. no exchange mutation API。
43. page load read-only。
44. refresh read-only。
45. no reconciliation trigger。
46. no market recovery trigger。
47. no job retry trigger。
48. no auto alert/incident/restriction clear。
49. no auto Live。
50. no auto Guard arm。
51. no auto RiskPolicy。
52. no auto Promotion。
53. stale/unknown explicit。
54. zero vs unavailable explicit。
55. empty vs failure explicit。
56. DecimalString preserved。
57. safety source timestamp visible。
58. reasons visible。
59. no single global green/red health。
60. unknown subsystem cannot be hidden。
61. actionable conditions deep-link。
62. server-side RBAC filtering。
63. no cross-module internal repository access。
64. `/overview` route完成。
65. overview permission完成。
66. section authorization完成。
67. hidden sensitive data not serialized。
68. backend composition layer完成。
69. no new business authority module。
70. snapshot model完成。
71. section asOf完成。
72. no fake global transaction claim。
73. COMPLETE/PARTIAL/FAILED完成。
74. availability states完成。
75. freshness states完成。
76. request scope完成。
77. no BTC hardcode。
78. no 15m hardcode。
79. accountRef完成。
80. layout priority完成。
81. Attention Required完成。
82. attention model完成。
83. required attention types完成。
84. no local dismiss完成。
85. stable attention key完成。
86. attention ordering完成。
87. attention clear copy安全。
88. Global Status Matrix完成。
89. required dimensions完成。
90. NORMAL/DEGRADED/BLOCKED/UNKNOWN完成。
91. domain state preserved。
92. fail-to-UNKNOWN mapping完成。
93. Postgres mapping完成。
94. Redis authority distinction完成。
95. Clock mapping完成。
96. Integrity mapping完成。
97. Reconciliation mapping完成。
98. no scalar required完成。
99. LiveSafetyCard完成。
100. lifecycle states separated。
101. no Enable button dashboard完成。
102. Portfolio summary完成。
103. backend formula authority完成。
104. position state counts完成。
105. Trading summary完成。
106. UNKNOWN priority完成。
107. no retry card完成。
108. Market summary完成。
109. open/closed Kline distinction完成。
110. recovery edge not fresh完成。
111. Strategy summary完成。
112. readiness vs signal separated。
113. BUY_TRIGGER ≠ order UI完成。
114. Champion vs Position StrategyVersion完成。
115. Risk summary完成。
116. backend entry state authority完成。
117. risk no-liquidation inference完成。
118. Reconciliation summary完成。
119. no dashboard auto-fix。
120. Incident/Alert separation完成。
121. Integrity summary完成。
122. Clock summary完成。
123. Platform summary完成。
124. live/recovery queue separation完成。
125. Postgres/Redis authority tooltip完成。
126. Release summary完成。
127. deployed/accepted/ready/live separated。
128. Research lower-priority完成。
129. overview API完成。
130. bounded sections allowlist完成。
131. partial 200 semantics完成。
132. server-side permission filtering完成。
133. module read contracts完成。
134. no external network on load。
135. no giant cross-domain SQL。
136. OPERATIONAL workload完成。
137. bounded query timeout完成。
138. no global DB transaction完成。
139. optional cache non-authority完成。
140. source asOf not cache time完成。
141. safety-sensitive cache conservative完成。
142. REST + SSE invalidation完成。
143. no duplicate domain event requirement。
144. event→section map完成。
145. debounce完成。
146. immediate safety refresh完成。
147. polling fallback完成。
148. revision race protection完成。
149. frontend page structure完成。
150. card components完成。
151. `useOperatorOverview`完成。
152. no business calc composable完成。
153. permission-aware layout完成。
154. section error boundary完成。
155. manual refresh read-only完成。
156. source asOf display完成。
157. background-tab refresh完成。
158. offline stale behavior完成。
159. no sensitive payload完成。
160. no raw URL construction完成。
161. forbidden dashboard actions absent。
162. attention builder read-only完成。
163. presentation-only attention policy完成。
164. no healthy suppression完成。
165. attention dedupe完成。
166. system status query完成。
167. missing source UNKNOWN完成。
168. observability blindness handling完成。
169. context/overview endpoint consistency完成。
170. safetyRevision mismatch handling完成。
171. API contract tests完成。
172. PostgreSQL tests完成。
173. Redis loss test完成。
174. DB loss test完成。
175. cache stale test完成。
176. permission tests完成。
177. serialization leakage test完成。
178. attention tests完成。
179. matrix tests完成。
180. unknown enum test完成。
181. portfolio tests完成。
182. zero/unavailable tests完成。
183. trading tests完成。
184. market tests完成。
185. strategy tests完成。
186. risk tests完成。
187. reconciliation tests完成。
188. incident tests完成。
189. integrity tests完成。
190. clock tests完成。
191. platform tests完成。
192. release state tests完成。
193. SSE tests完成。
194. async race test完成。
195. partial failure test完成。
196. card error boundary test完成。
197. browser visibility test完成。
198. offline test完成。
199. no mutation mount test完成。
200. no mutation refresh test完成。
201. Playwright overview basic完成。
202. UNKNOWN Order E2E完成。
203. Redis loss E2E完成。
204. Clock unsafe E2E完成。
205. Integrity E2E完成。
206. permission E2E完成。
207. SSE E2E完成。
208. release-state E2E完成。
209. accessibility完成。
210. chart text fallback完成。
211. responsive attention priority完成。
212. dashboard endpoint metrics完成。
213. no user ID metric label。
214. dashboard failure not auto live halt。
215. no view audit noise。
216. performance scenario登记完成。
217. stable DB operation IDs完成。
218. no dashboard snapshot DB table required。
219. cache-control安全完成。
220. stable section reason codes完成。
221. documentation生成完成。
222. implementation tasks完成。
223. 13C requirements登记完成。
224. 13A E2E scenarios登记完成。
225. 10F/12P integration完成。
226. 13E operator visibility integration完成。
227. `mvn test`通过。
228. `mvn verify`通过。
229. frontend lint通过。
230. frontend typecheck通过。
231. frontend unit tests通过。
232. frontend build通过。
233. Playwright通过。
234. traceability validation通过。

---

# 463. Final Constraint

QSP Operator Dashboard 必须始终遵循：

```text
Authoritative Module Read Models
→ Permission-Filtered Overview Queries
→ Per-Section As-Of / Freshness
→ Attention Projection
→ Global Status Matrix
→ Read-Only Operator Overview
→ Deep Link To Authority Page
```

首页优先级必须始终是：

```text
Environment / Safety Context
→ Attention Required
→ Live / Guard / Restriction
→ UNKNOWN Orders / Execution
→ Portfolio
→ Market
→ Risk / Reconciliation
→ Incidents / Integrity / Clock
→ Platform
→ Release / Readiness
```

绝不：

```text
Dashboard green
→ claim Live Ready
```

绝不：

```text
No attention items
→ claim safe to trade
```

绝不：

```text
Redis down
→ claim financial data lost
```

绝不：

```text
query failed
→ display count 0
```

绝不：

```text
old cached data
→ mark as fresh
```

绝不：

```text
Signal GREEN
→ display “Buy executed”
```

绝不：

```text
Risk limit reached
→ recommend forced sell
```

绝不：

```text
Alert recovered
→ mark Incident resolved
```

绝不：

```text
Incident resolved
→ clear Restriction
```

绝不：

```text
Readiness READY
→ show Live ENABLED
```

绝不：

```text
Overview page load
→ trigger reconciliation/recovery/job retry
```

绝不：

```text
Overview card
→ Enable Live / Clear Restriction / Activate Risk / Deploy
```

绝不：

```text
frontend
→ recompute Portfolio/PnL/Risk/Readiness authority
```

必须始终成立：

```text
OperatorOverviewSnapshot
= cross-domain read-only operational projection

DashboardSectionResult
= one independently timestamped/freshness-aware section

AttentionRequiredPanel
= current operator-attention projection, not authority

GlobalSystemStatusMatrix
= multi-dimensional status view, not one green light

LiveSafetyCard
= explicit separation of Acceptance / Readiness / Guard / Live / Restriction

PortfolioSummary
= backend-authoritative capital/PnL projection

TradingExecutionSummary
= execution/recovery visibility

MarketDataSummary
= market readiness and closed-Kline visibility

StrategyRuntimeSummary
= strategy/signal/decision visibility

RiskSummary
= backend risk-state projection

ReconciliationSummary
= exchange-vs-QSP consistency visibility

IntegritySummary
= authoritative integrity verification projection

ClockSummary
= trusted time-health projection

PlatformSummary
= runtime infrastructure projection

ReleaseProductionSummary
= exact separation of candidate/deployed/accepted/ready/live states
```

只有当 QSP 的 `/overview` 能明确回答：

```text
现在是不是Production？
Live、Guard、Restriction各自是什么状态？
有没有UNKNOWN Order，最老多久了？
Portfolio的available/frozen/position/equity分别是多少？
Market最后一根正式closed Kline是什么时候？
当前Signal是否READY，还是只是在显示旧GREEN？
Risk为什么允许或阻止entry？
Reconciliation上次什么时候完成，有没有未解决mismatch？
Clock和Data Integrity是否可信？
Redis坏了以后哪些信息仍然是PostgreSQL权威？
有没有SEV1/SEV2 Incident？
当前部署的到底是哪一个Release？
Production Acceptance、Readiness、Go-Live、Live当前分别处于哪一步？
任意一个数据源无法确认时，为什么Dashboard不会用绿色或0把问题掩盖？
```

QSP 才拥有一个真正适用于交易运营的 Operator Dashboard，而不是一个只在一切正常时看起来漂亮的首页。
