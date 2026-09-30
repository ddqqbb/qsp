# QSP-14E Risk / Reconciliation 与 Live Safety Operations v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Live Risk Operations / Account Reconciliation / Operational Restriction / Kill Switch / Live Safety Console  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/trading/risk`
> - `/trading/reconciliation`
> - `/operations/live`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
> - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12O-Data-Integrity-Reconciliation与Repair-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`

---

# 1. Objective

`QSP-14D` 已经定义 Order / Fill / Position / Portfolio 的生产交易运营工作台。

但 Live 安全运营真正困难的地方，不是“能不能看到订单”，而是必须同时理解：

```text
当前风险策略是什么？
RiskSnapshot是否新鲜？
为什么新的entry现在被允许/拒绝？
是否已经发生Capital Protection限制？
Market / Clock / Reconciliation / Integrity是否足够可信？
Exchange和QSP的余额、Open Orders、Fills是否一致？
有没有External Manual Activity？
当前Restriction是NONE、ENTRY_BLOCK还是EXECUTION_HALT？
Restriction是谁触发的？
是自动Safety detector还是Human？
Kill Switch是否处于latched状态？
LiveTradingControl是不是ENABLED？
ProductionSideEffectGuard是否ARMED？
Live ENABLED但ENTRY_BLOCK时，到底还能不能管理已有Position？
Incident已经RECOVERED，为什么Restriction还没解除？
Reconciliation重新PASS以后，为什么不能自动重新Enable Live？
```

如果 UI 把这些概念混成一个：

```text
Live: Healthy / Unhealthy
```

就会掩盖最重要的生产安全语义。

因此 14E 正式建立：

```text
RiskPolicy
→ RiskSnapshot
→ Trade Admission
→ Capital Protection

Exchange Observations
→ Reconciliation
→ Integrity

Clock / Market / Execution / Observability Safety Inputs
→ OperationalSafetyDetector
→ OperationalRestriction

Production Acceptance
→ Production Readiness
→ Go-Live Governance
→ ProductionSideEffectGuard
→ LiveTradingControl

Operator
→ restrictive action
→ evidence
→ incident/recovery
→ governed release action
```

核心原则：

> **Live Safety Console 必须把“风险限制、数据可信度、账户一致性、运行限制、Live控制”分别展示；任何自动机制可以收紧安全边界，但不能因为某个指标恢复就自动放宽 Production 权限。**

---

# 2. Fundamental Separation

必须永久成立：

```text
RiskPolicy
≠ RiskSnapshot

RiskSnapshot
≠ TradeEligibility

TradeEligibility
≠ RiskAdmission

RiskAdmission
≠ OperationalRestriction

Risk Limit Reached
≠ Kill Switch

Entry Block
≠ Execution Halt

Execution Halt
≠ Forced Liquidation

OperationalRestriction
≠ LiveTradingControl

LiveTradingControl
≠ ProductionSideEffectGuard

ProductionSideEffectGuard
≠ Go-Live Approval

Go-Live Approval
≠ Live Enabled

Live Enabled
≠ Entry Allowed

Entry Allowed
≠ Order Submitted

RiskPolicy ACTIVE
≠ RiskSnapshot Fresh

RiskSnapshot Fresh
≠ Reconciliation Fresh

Reconciliation Fresh
≠ Reconciliation Matched

Reconciliation Matched
≠ Data Integrity PASS

Data Integrity PASS
≠ Clock Healthy

Clock Healthy
≠ Market Ready

Market Ready
≠ Live Ready

Alert Recovered
≠ Incident Resolved

Incident Resolved
≠ Restriction Cleared

Restriction Cleared
≠ Guard Armed

Guard Armed
≠ Live Enabled

Reconciliation Run
≠ Reconciliation Result

Reconciliation Mismatch
≠ Data Corruption

External Manual Activity
≠ QSP Strategy Trade

Exchange Balance
≠ Portfolio Capital

Exchange Open Order
≠ QSP Order State

Exchange Fill
≠ QSP Position

Repair
≠ Reconciliation

Recovery
≠ Repair

Automatic Restriction
≠ Automatic Release

Safety Improvement
≠ Permission Increase

Operator Acknowledge
≠ Safety Clear

Readiness READY
≠ Safe Forever

Stale Evidence
≠ Current PASS

Dashboard Status
≠ Safety Authority
```

---

# 3. Safety Monotonicity

QSP 必须遵守：

```text
automatic safety action
→ may only keep or increase restriction
```

禁止：

```text
automatic recovery
→ automatically decrease restriction
```

---

# 4. Restriction Ordering

正式安全限制至少需要表达：

```text
NONE
ENTRY_BLOCK
EXECUTION_HALT
```

如果 10D 还定义：

```text
QUARANTINE
```

则复用正式模型。

---

# 5. Restriction Severity

建议概念顺序：

```text
NONE
< ENTRY_BLOCK
< EXECUTION_HALT
< QUARANTINE
```

实际 lattice 以 10D 为准。

---

# 6. Automatic Safety Ceiling

SYSTEM/AUTOMATION 可以：

```text
NONE → ENTRY_BLOCK
ENTRY_BLOCK → EXECUTION_HALT
```

但不能：

```text
EXECUTION_HALT → ENTRY_BLOCK
ENTRY_BLOCK → NONE
```

除非正式 10D 明确存在安全的系统释放机制。

V1 默认：

```text
release requires Human governed action
```

---

# 7. Core Invariants

必须永久成立：

```text
frontend
must not compute authoritative RiskSnapshot

frontend
must not compute TradeEligibility

frontend
must not compute RiskAdmission

frontend
must not decide OperationalRestriction severity

frontend
must not infer Reconciliation PASS

frontend
must not repair mismatches locally

frontend
must not directly query Exchange to “verify” a mismatch

frontend
must not clear a restriction because a chart looks healthy

frontend
must not enable Live because Readiness is READY

frontend
must not arm ProductionSideEffectGuard automatically

frontend
must not activate RiskPolicy automatically

frontend
must not clear Kill Switch automatically

frontend
must not mutate RiskPolicy thresholds from the Live Safety page

frontend
must not hide active restrictions behind green dashboard state

backend
must provide explicit authoritative safety/readiness states

backend
must provide source timestamps and evidence freshness

automatic safety
must never increase production authority

automatic safety
must never re-enable Live

automatic safety
must never clear a latched Human-relevant restriction

reconciliation recovery
must not automatically repair financial history

reconciliation result
must preserve exact mismatch evidence

external manual activity
must remain explicitly classified

production-sensitive mutation
must bind exact environment/account/current revision

restriction release
must require current fresh evidence

restriction release
must require Human permission

restriction release
must be audited

Live enable
must remain separate from restriction release

RiskPolicy activation
must remain separate from Live enable

Production Readiness
must remain separate from Live enable

all financial values
must preserve DecimalString precision

all safety status
must fail to UNKNOWN/INDETERMINATE, never optimistic healthy
```

---

# 8. Scope

本规格定义：

```text
Risk Operations Page
RiskPolicy Summary
RiskSnapshot Summary
Risk Limit Utilization
Risk Admission Evidence
Capital Protection State
Reconciliation Operations Page
Reconciliation Run History
Mismatch Categories
Mismatch Detail
External Manual Activity
Account Observation Summary
Live Safety Operations Page
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Kill Switch / Safety Latch
Safety Cause / Evidence
Restrictive Operator Actions
Restriction Release Governance
Reconciliation Request Governance
Safety Timeline
Cross-Links to Incident / Integrity / Clock / Market / Orders / Positions
Permissions
API Contracts
SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 9. Non-Goals

V1 不实现：

```text
manual arbitrary risk-limit editing from Live page
one-click risk-policy activation without governance
manual forced liquidation
manual arbitrary market sell
browser-side risk engine
browser-side account reconciliation
browser-side PnL recomputation
browser-side exchange polling
generic incident management replacement
automatic restriction release
automatic Live re-enable
automatic guard re-arm
automatic risk relaxation
automatic mismatch repair
```

---

# 10. Primary Routes

正式：

```text
/trading/risk
/trading/reconciliation
/operations/live
```

---

# 11. Route Names

```text
trading.risk
trading.reconciliation
operations.live
```

---

# 12. Production Sensitivity

三者：

```text
productionSensitive = true
```

---

# 13. Read Permissions

按 canonical catalog 复用/扩展：

```text
RISK_READ
RECONCILIATION_READ
LIVE_OPERATIONS_READ
```

---

# 14. Mutation Permissions

根据既有正式能力复用：

```text
RISK_POLICY_ACTIVATE
RECONCILIATION_EXECUTE
OPERATIONAL_RESTRICTION_APPLY
OPERATIONAL_RESTRICTION_RELEASE
LIVE_ENABLE
LIVE_DISABLE
PRODUCTION_SIDE_EFFECT_GUARD_ARM
PRODUCTION_SIDE_EFFECT_GUARD_DISARM
```

具体 PermissionCode 名称以 12A / 10D / 10E / 12P 已定义为准。

---

# 15. No Generic `SAFETY_ADMIN`

避免：

```text
one permission can do everything
```

---

# 16. Separation Of Duties

至少概念上分：

```text
Risk governance
Live operations
Reconciliation
Go-Live
System administration
```

---

# 17. System Admin Is Not Business Superuser

继续遵 12A。

---

# 18. `/trading/risk`

职责：

```text
observe current financial risk state
understand admission limits
inspect active RiskPolicy and RiskSnapshot
trace why entry is allowed/denied
```

---

# 19. Risk Page Is Not Policy Editor

RiskPolicy 的创建/审批/激活治理可以在：

```text
dedicated governance flow
```

如果已有页面。

14E Risk 页面默认：

```text
operational observation
```

---

# 20. Risk Page Sections

至少：

```text
Risk Header
Active Risk Policy
Risk Snapshot
Entry Admission State
Capital Protection
Limit Utilization
Active Risk Reasons
Affected Positions / Orders
Risk Timeline
Related Incidents
Audit Links
```

---

# 21. Risk Header

必须显示：

```text
Environment
Account
RiskPolicyVersion
RiskSnapshotState
RiskSnapshotAsOf
EntryPermissionState
OperationalRestriction
Live state
```

---

# 22. RiskPolicy View

```text
RiskPolicyView
├── riskPolicyId
├── version
├── status
├── activatedAt nullable
├── activatedBy nullable
├── policyHash
├── limitDefinitions
└── changeRef nullable
```

---

# 23. RiskPolicy Status

以 10E 正式模型为准。

至少能正确表示：

```text
DRAFT
APPROVED
ACTIVE
RETIRED
```

如实际状态不同则适配。

---

# 24. ACTIVE Is Not Freshness

---

# 25. RiskSnapshot

```text
RiskSnapshotView
├── riskSnapshotId
├── riskPolicyVersion
├── state
├── asOf
├── sourceRevisions
├── portfolioRevision
├── reconciliationRevision nullable
├── marketRevision nullable
├── clockRevision nullable
├── limits
├── reasons
└── snapshotHash
```

---

# 26. Snapshot State

至少：

```text
READY
STALE
INDETERMINATE
FAILED
```

以正式模型为准。

---

# 27. STALE / INDETERMINATE

不得显示：

```text
Risk Normal
```

---

# 28. Entry Permission State

必须来自 backend：

```text
ALLOWED
BLOCKED
INDETERMINATE
```

或正式等价。

---

# 29. Entry State Reason

例如：

```text
RISK_LIMIT_REACHED
MARKET_NOT_READY
RECONCILIATION_STALE
CLOCK_UNSAFE
OPERATIONAL_RESTRICTION
NO_CAPITAL
RISK_SNAPSHOT_STALE
```

按真实 reason codes。

---

# 30. TradeEligibility vs Risk

UI需区分：

```text
TradeEligibility denial
```

与：

```text
RiskAdmission denial
```

---

# 31. Capital Protection Summary

至少：

```text
availableCapital
frozenCapital
positionCapital
capitalUtilization
openPositionCount
pendingEntryCount
dailyNotionalUsage if defined
loss/drawdown state if defined
```

---

# 32. No Generic Risk Score

禁止：

```text
Risk Score = 72
```

若后端没有正式定义。

---

# 33. Risk Limit View

```text
RiskLimitStatus
├── limitCode
├── limitType
├── currentValue
├── limitValue nullable
├── unit
├── state
├── reasonCode
├── asOf
└── sourceRef
```

---

# 34. Limit State

建议展示：

```text
NORMAL
WARNING
BLOCKING
UNKNOWN
```

实际以 backend state 映射。

---

# 35. Backend Determines State

Frontend不自行做：

```text
usage > 80% = warning
```

---

# 36. Limit Value Unknown

必须显示：

```text
UNKNOWN
```

不能：

```text
0
```

---

# 37. Utilization Bars

可以作为：

```text
presentation
```

但 exact value必须文本显示。

---

# 38. No Forced Sell Suggestion

Risk block只表示：

```text
entry/risk restriction
```

不是自动 liquidation。

---

# 39. Risk Timeline

至少：

```text
RiskPolicy activated
RiskSnapshot changed
Limit entered WARNING
Limit became BLOCKING
Entry blocked
Restriction escalated
Risk recovered
Restriction released
```

仅展示真实 backend events。

---

# 40. Risk Recovered

不等于：

```text
restriction released
```

---

# 41. `/trading/reconciliation`

职责：

```text
compare QSP authoritative state
with authoritative Exchange observations
and expose mismatch evidence
```

---

# 42. Reconciliation Is Not Repair

页面必须持续强调：

```text
Reconciliation
≠ Repair
```

---

# 43. Reconciliation Page Sections

至少：

```text
Current Reconciliation Status
Latest Run
Freshness
Balances
Open Orders
Fills
Position Derivation
External Manual Activity
Unresolved Mismatches
Run History
Reconciliation Timeline
Related Integrity Findings
Related Incidents
Audit
```

---

# 44. Reconciliation Snapshot

```text
ReconciliationSnapshotView
├── reconciliationRunId
├── accountRef
├── state
├── startedAt
├── completedAt nullable
├── asOf
├── freshness
├── balanceResult
├── orderResult
├── fillResult
├── positionResult
├── externalManualActivityCount
├── mismatchCount
├── criticalMismatchCount
├── reasons
└── reconciliationHash
```

---

# 45. Reconciliation State

至少：

```text
RUNNING
MATCHED
MISMATCH
FAILED
INDETERMINATE
STALE
```

实际以 10B/12O 正式 enum 为准。

---

# 46. MATCHED

只代表：

```text
the checked dimensions matched at that evidence time
```

不代表永远一致。

---

# 47. Freshness

必须显著显示：

```text
asOf
age
fresh/stale
```

---

# 48. Stale Matched

必须表现为：

```text
MATCHED + STALE
```

而不是单纯绿色。

---

# 49. Balance Reconciliation

展示：

```text
asset
QSP expected
Exchange observed
delta
classification
```

仅使用 backend结果。

---

# 50. Exchange Balance ≠ Portfolio Capital

Balance表不得标成：

```text
Portfolio
```

---

# 51. Open Order Reconciliation

至少：

```text
QSP Order ref
clientOrderId
exchangeOrderId
QSP state
Exchange observed state
match result
```

---

# 52. UNKNOWN Order

如果 reconciliation找到 Exchange Order：

必须能回链：

```text
Order Recovery
```

---

# 53. Fill Reconciliation

至少：

```text
Exchange trade ID
QSP Fill ref
existence result
economic match
fee match
```

---

# 54. Missing QSP Fill

显示：

```text
Exchange fact exists / QSP fact missing
```

不是自动插入。

---

# 55. Position Derivation

验证：

```text
QSP Position
↔ authoritative Fill-derived position facts
```

不能直接：

```text
Exchange balance = Position
```

---

# 56. External Manual Activity

正式分类显示：

```text
external/non-QSP activity
```

---

# 57. External Activity Examples

例如：

```text
manual exchange order
manual fill
deposit/withdrawal-related balance movement if detectable
```

具体分类以正式 backend 为准。

---

# 58. External Activity Must Not Be Rebound To Champion

---

# 59. Mismatch Model

```text
ReconciliationMismatchView
├── mismatchId
├── category
├── severity
├── state
├── qspRef nullable
├── exchangeRef nullable
├── expectedSummary
├── observedSummary
├── delta nullable
├── detectedAt
├── lastObservedAt
├── reasonCodes
├── integrityFindingRef nullable
└── incidentRef nullable
```

---

# 60. Mismatch Category

至少支持：

```text
BALANCE
ORDER
FILL
POSITION_DERIVATION
FEE
EXTERNAL_ACTIVITY
UNKNOWN
```

---

# 61. Mismatch Severity

来自 backend。

---

# 62. Mismatch State

至少：

```text
OPEN
INVESTIGATING
RECOVERED
RESOLVED
ACCEPTED_EXTERNAL_ACTIVITY
```

若正式模型不同则映射。

---

# 63. RECOVERED ≠ RESOLVED

继续遵 12D。

---

# 64. Reconciliation Request

如果 10B/12H 支持 operator-requested reconciliation：

可以提供：

```text
Request Reconciliation
```

---

# 65. It Is A Typed Job Command

不是：

```text
browser calls Exchange directly
```

---

# 66. Request Flow

```text
Human
→ target account
→ reason
→ idempotency key
→ backend command
→ durable job
→ Reconciliation Run
```

---

# 67. Permission

独立：

```text
RECONCILIATION_EXECUTE
```

按 canonical permission。

---

# 68. No “Repair All”

14E 禁止：

```text
one-click repair all mismatches
```

---

# 69. Repair

如 12O 支持：

必须跳：

```text
dedicated repair governance
```

或者未来专门规格。

---

# 70. `/operations/live`

职责：

```text
single authoritative operator surface for current Live safety controls
```

---

# 71. Live Safety Page Sections

至少：

```text
Production Context
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Kill Switch / Safety Latch
Production Acceptance
Production Readiness
Go-Live
Risk Snapshot
Reconciliation
Clock
Market Readiness
Integrity
Execution Health
Active Incidents
Safety Causes
Safety Timeline
Restrictive Actions
Release / Re-Arm Actions
```

---

# 72. No Single “System Healthy”

---

# 73. Production Context

始终显示：

```text
Environment
Account
Deployed Release
Schema Version
Config Revision
Champion StrategyVersion
RiskPolicyVersion
```

---

# 74. LiveTradingControl

```text
LiveTradingControlView
├── state
├── revision
├── changedAt
├── changedBy
├── reason
├── approvalRef nullable
└── controlHash
```

---

# 75. Live State

至少：

```text
ENABLED
DISABLED
UNKNOWN
```

---

# 76. UNKNOWN

必须：

```text
unsafe / cannot confirm
```

---

# 77. ProductionSideEffectGuard

```text
ProductionSideEffectGuardView
├── state
├── revision
├── armedAt nullable
├── armedBy nullable
├── reason
└── guardHash
```

---

# 78. Guard State

```text
ARMED
DISARMED
UNKNOWN
```

---

# 79. Guard Is Not Live

可以存在：

```text
Guard ARMED
Live DISABLED
```

---

# 80. OperationalRestriction

```text
OperationalRestrictionView
├── level
├── revision
├── activeCauses
├── latched
├── appliedAt
├── appliedBy
├── initiatorActor
├── source
└── restrictionHash
```

---

# 81. Restriction Source

至少：

```text
HUMAN
SYSTEM
AUTOMATION
```

AI 不能成为 production restriction authority，除非仅 initiator/proposal。

---

# 82. Restriction Cause

复用 10D：

```text
OperationalRestrictionCause
```

---

# 83. Examples

可能包括：

```text
MARKET_DATA_UNSAFE
CLOCK_UNSAFE
RECONCILIATION_UNSAFE
UNKNOWN_ORDER
DATA_INTEGRITY_UNSAFE
RISK_UNSAFE
DATABASE_UNSAFE
OPERATOR_REQUEST
INCIDENT
```

以正式 enum 为准。

---

# 84. Cause Details

每个 cause：

```text
sourceRef
state
firstObservedAt
lastObservedAt
recovered?
```

---

# 85. Recovered Cause

即使：

```text
recovered = true
```

Restriction仍可能：

```text
latched = true
```

---

# 86. Safety Latch

UI必须突出：

```text
Cause recovered
but restriction still latched
```

---

# 87. Kill Switch

如果 10D 将 Kill Switch 表达为某种：

```text
EXECUTION_HALT / latch
```

14E 必须复用。

不要另造平行 KillSwitch state machine。

---

# 88. Kill Switch UI Label

可以展示：

```text
Kill Switch / Execution Halt
```

但 authority是：

```text
OperationalRestriction
```

---

# 89. Entry Block Semantics

表示：

```text
new entry denied
```

---

# 90. Existing Position Management

必须显示：

```text
existing positions remain visible
```

且 backend可能允许：

```text
risk-reducing exit
```

---

# 91. Execution Halt Semantics

表示：

```text
external execution side effects halted
```

具体允许哪些安全查询/恢复操作，以 10D 为准。

---

# 92. Execution Halt ≠ Cancel All

除非 10D明确：

```text
cancel all
```

否则 UI不能暗示。

---

# 93. Execution Halt ≠ Forced Liquidation

---

# 94. Restrictive Operator Actions

如果 Human具有权限：

至少可以考虑：

```text
Apply ENTRY_BLOCK
Apply EXECUTION_HALT
Disable Live
```

前提：

```text
existing 10D/12P commands formally support them
```

---

# 95. Safety Asymmetry

UI必须：

```text
restrictive actions
→ prominent / fast / clear

permission-increasing actions
→ separated / governed / stronger confirmation
```

---

# 96. Apply Entry Block

若支持：

流程：

```text
Human
→ exact environment/account
→ reason
→ current revision
→ typed command
→ backend
→ restriction revision changes
→ audit
```

---

# 97. Apply Execution Halt

同理。

---

# 98. Disable Live

如果 Live 已 ENABLED：

可作为：

```text
restrictive action
```

但仍必须：

```text
typed backend command
audit
```

---

# 99. No Browser-Side “Emergency State”

UI不能只在本地：

```text
set Live disabled
```

---

# 100. Restriction Release

属于：

```text
permission increase
```

---

# 101. Release Preconditions

至少：

```text
restriction cause evidence reviewed
fresh RiskSnapshot
fresh Reconciliation
Clock acceptable
Market acceptable
Integrity acceptable
no conflicting active cause
current revision matches
Human permission
```

具体 authority来自 backend。

---

# 102. Frontend Does Not Decide Preconditions

Backend返回：

```text
RestrictionReleaseCapability
```

---

# 103. Restriction Release Capability

```text
RestrictionReleaseCapability
├── allowed
├── currentRestrictionRevision
├── blockers
├── requiredEvidenceRefs
├── capabilityAsOf
└── capabilityHash
```

---

# 104. Capability FALSE

显示：

```text
why
```

---

# 105. Release Action

若 `allowed=true`：

Human仍需：

```text
explicit confirm
```

---

# 106. Release Confirmation

至少显示：

```text
Environment
Account
Current Restriction
Causes
Recovered Causes
Still Active Causes
RiskSnapshot asOf
Reconciliation asOf
Clock state
Integrity state
Market readiness
Incident state
Expected resulting restriction
```

---

# 107. Release Is Not Live Enable

动作完成后：

```text
Restriction may become NONE
```

但：

```text
Live stays unchanged
```

---

# 108. Live Enable

仍由：

```text
12P Go-Live governance
```

---

# 109. Live Safety Page Must Not Invent Shortcut

不能：

```text
Clear Restriction + Enable Live
```

一个按钮完成。

---

# 110. Guard Arm

仍属于：

```text
production side-effect authorization
```

不与 restriction release合并。

---

# 111. RiskPolicy Activation

不与 restriction release 合并。

---

# 112. Safe State Sequence

一个典型恢复可能是：

```text
Incident recovered
→ Risk fresh
→ Reconciliation matched/fresh
→ Clock healthy
→ Integrity pass
→ Market ready
→ Human resolves incident
→ Human releases restriction
→ Production Readiness re-evaluated
→ Guard governed
→ separate Live enable
```

---

# 113. Not Mandatory Exact Order

实际顺序以各正式治理流程为准。

UI只需保持：

```text
separation
```

---

# 114. Safety Evidence Matrix

Live page建议展示：

```text
Market
Clock
Reconciliation
Integrity
Risk
Order Recovery
Private Stream
Database
Observability
Production Acceptance
Production Readiness
```

---

# 115. Evidence Row

```text
SafetyEvidenceItem
├── type
├── state
├── asOf
├── freshness
├── reasonCodes
├── sourceRef
├── blocking
└── evidenceHash nullable
```

---

# 116. UNKNOWN Evidence

不得：

```text
collapse to green
```

---

# 117. Freshness

必须由 backend policy判断。

---

# 118. Production Acceptance

历史 deployment-specific evidence。

---

# 119. Production Readiness

current dynamic evidence。

---

# 120. Both Must Be Visible

---

# 121. Current Release

显示：

```text
deployedReleaseId
artifact digests short
```

---

# 122. Champion

显示：

```text
current Champion
```

但 Live safety不推断已有Position策略归属。

---

# 123. RiskPolicy Version

显示 exact：

```text
version/hash
```

---

# 124. Reconciliation Detail Integration

Live page只显示摘要。

点击：

```text
/trading/reconciliation
```

---

# 125. Risk Detail Integration

点击：

```text
/trading/risk
```

---

# 126. Market

点击：

```text
/market/health
```

---

# 127. Clock

点击：

```text
/operations/clock
```

---

# 128. Integrity

点击：

```text
/operations/integrity
```

---

# 129. Incident

点击：

```text
/operations/incidents/:incidentId
```

---

# 130. Readiness

点击：

```text
/release/readiness
```

---

# 131. Go-Live

点击：

```text
/release/go-live
```

---

# 132. Trading

Unknown Order cause可跳：

```text
/trading/orders?status=UNKNOWN
```

---

# 133. Safety Timeline

统一展示：

```text
Restriction applied
Restriction escalated
Live disabled
Incident opened
Cause recovered
Incident resolved
Restriction release requested
Restriction released
Guard armed/disarmed
Live enabled/disabled
RiskPolicy activated
Reconciliation completed
```

只记录真实事件。

---

# 134. Timeline Authority

来自：

```text
domain/application/audit events
```

不是前端拼状态差。

---

# 135. Actor

显示：

```text
effectiveActor
initiatorActor where allowed
```

---

# 136. Automatic Action

清楚标：

```text
SYSTEM / AUTOMATION
```

---

# 137. Human Action

显示：

```text
Human actor
reason
```

---

# 138. No AI Production Authority Label

如果 AI只提出建议：

应显示：

```text
AI proposal
```

而不是执行 actor。

---

# 139. Reconciliation History

支持：

```text
cursor pagination
```

---

# 140. Reconciliation Run Detail

可以作为：

```text
drawer / sub-route
```

---

# 141. Suggested Route

如需正式 detail：

```text
/trading/reconciliation/:runId
```

可扩展 14A catalog。

---

# 142. V1 Minimal

可先：

```text
list + details drawer
```

---

# 143. Mismatch Deep Link

如果 mismatch关联：

```text
Order
Fill
Position
Integrity Finding
Incident
```

必须 deep-link。

---

# 144. External Manual Activity Detail

至少：

```text
observed fact
time
source
classification
related Exchange identity
whether bound to QSP entity
```

---

# 145. Unbound Fact

显示：

```text
UNBOUND
```

---

# 146. No Auto Bind To Champion

---

# 147. Manual Activity Acceptance

如果需要 classify/accept：

属于 12O governance。

14E只链接正式 action。

---

# 148. Risk Limit Breach

如果 breach导致：

```text
ENTRY_BLOCK
```

Live page显示 cause chain：

```text
Risk Limit
→ RiskAdmission blocked
→ OperationalRestriction ENTRY_BLOCK
```

如果正式 domain如此。

---

# 149. No Inferred Cause Chain

只有 backend提供 lineage才显示。

---

# 150. Risk Policy Change

Risk page显示：

```text
current active version
previous version
activation time
actor
change ref
```

---

# 151. Risk Policy Drafts

V1可不在 operational page显示。

---

# 152. Risk Activation UI

如果已有 dedicated workflow：

Live Safety页只：

```text
View Risk Policy Governance
```

---

# 153. No Threshold Editing Inline

---

# 154. Capital Protection

可显示：

```text
new entry capacity
remaining slots
remaining budget
```

只使用 backend值。

---

# 155. Initial 10 Positions

不是 UI hardcode。

来自：

```text
RiskPolicy
```

---

# 156. Per-Position Budget

不硬编码 2000。

---

# 157. Profit Threshold

不在 Risk page当 risk limit。

它属于 Strategy exit policy。

---

# 158. Risk vs Strategy Separation

Risk 页面不要混：

```text
1% profit target
```

除非只是 Position context。

---

# 159. Readiness vs Risk

Risk ready并不表示：

```text
Live ready
```

---

# 160. Reconciliation Request UX

按钮：

```text
Request Reconciliation
```

---

# 161. Not “Sync Now”

避免让用户误以为：

```text
local state will be automatically overwritten
```

---

# 162. Confirmation

显示：

```text
This will compare QSP state with Exchange observations.
It will not automatically repair mismatches.
```

---

# 163. Reconciliation Job

返回：

```text
202 + run/job ref
```

---

# 164. UI State

显示：

```text
Reconciliation requested
```

不是：

```text
Synchronized
```

---

# 165. Duplicate Request

同 Human意图：

```text
same Idempotency-Key
```

---

# 166. Existing Run

如果已有：

```text
RUNNING
```

UI显示现有 run，

不鼓励重复。

---

# 167. Reconciliation Failure

不等于：

```text
mismatch
```

可能：

```text
Exchange unavailable
credentials unavailable
timeout
```

应显示：

```text
FAILED / INDETERMINATE
```

---

# 168. Exchange Rate Limit

可显示：

```text
RATE_LIMITED
```

若 backend reason。

---

# 169. Credential State

Reconciliation失败可能关联：

```text
credential unavailable
```

只显示 safe status/ref。

---

# 170. No Secret

---

# 171. Live Control Commands

14E不重新定义 10D/12P command semantics。

只定义 UI 调用现有：

```text
typed application commands
```

---

# 172. Disable Live

如果 formal capability存在：

允许作为 restrictive action。

---

# 173. Enable Live

必须跳：

```text
/release/go-live
```

或调用 12P formal flow。

不在 `/operations/live` 提供 shortcut enable。

---

# 174. Guard Disarm

如果是 restrictive：

仍需正式权限。

---

# 175. Guard Arm

permission-increasing，需正式 Go-Live/production governance。

---

# 176. Live Page Action Zones

建议：

```text
Safety Actions
Governed Recovery / Release
Navigation To Go-Live
```

---

# 177. Safety Actions

可包含：

```text
Disable Live
Apply Entry Block
Apply Execution Halt
```

如果 formal capability支持。

---

# 178. Governed Recovery / Release

可包含：

```text
Request Reconciliation
Request Restriction Release
```

---

# 179. Permission-Increasing Actions

不放在同一高亮区域：

```text
Enable Live
Arm Guard
Activate RiskPolicy
```

---

# 180. Kill Switch Accessibility

拥有权限的 Operator从任意 Production-sensitive page：

```text
one navigation action
→ /operations/live
```

---

# 181. Execution Halt Action Visibility

必须：

```text
prominent
```

但防误触。

---

# 182. Confirmation Depth

Restrictive action：

```text
single strong confirmation
```

可以比 release/enable更短。

---

# 183. Reason

仍要求：

```text
reasonCode / note
```

按 backend contract。

---

# 184. Restriction Release Confirmation

更强：

```text
fresh evidence summary
typed reason
current revision
```

---

# 185. No Typed “magic phrase” As Security

文本确认只防误操作。

---

# 186. Expected Revision

所有 Safety mutations：

```text
expectedRevision
```

---

# 187. Idempotency

所有 Safety mutations：

```text
Idempotency-Key
```

---

# 188. Timeout

如果 mutation timeout：

```text
Outcome unknown
→ query authoritative control/restriction state
```

---

# 189. Never Send New Command Blindly

---

# 190. 409

```text
state changed
→ refresh
→ capability re-evaluate
```

---

# 191. Backend Capability DTOs

建议：

```text
LiveSafetyCapabilities
├── canDisableLive
├── canApplyEntryBlock
├── canApplyExecutionHalt
├── canRequestRestrictionRelease
├── canRequestReconciliation
├── blockers
├── revision
└── capabilityHash
```

---

# 192. Capability Is Not Permission Alone

由：

```text
permission
+ current state
+ environment
+ readiness
+ policy
```

backend决定。

---

# 193. Frontend Uses Capability

不能仅：

```text
if permission show button
```

---

# 194. Backend Still Revalidates On Command

---

# 195. Risk API

建议：

```http
GET /api/v1/trading/risk
GET /api/v1/trading/risk/limits
GET /api/v1/trading/risk/timeline
```

---

# 196. Reconciliation API

```http
GET /api/v1/trading/reconciliation
GET /api/v1/trading/reconciliation/runs
GET /api/v1/trading/reconciliation/mismatches
GET /api/v1/trading/reconciliation/external-activity
POST /api/v1/trading/reconciliation/requests
```

POST仅 formal capability存在时。

---

# 197. Live Operations API

建议：

```http
GET /api/v1/operations/live
GET /api/v1/operations/live/timeline
GET /api/v1/operations/live/capabilities
```

---

# 198. Restrictive Actions

如 formal backend支持：

```http
POST /api/v1/operations/live/restrictions/entry-block
POST /api/v1/operations/live/restrictions/execution-halt
POST /api/v1/operations/live/live-disable-requests
```

---

# 199. Release Request

如果 10D提供：

```http
POST /api/v1/operations/live/restrictions/release-requests
```

---

# 200. No Generic Restriction PATCH

禁止：

```http
PATCH /api/v1/operations/live
{
  "restriction": "NONE",
  "live": true
}
```

---

# 201. No Generic Risk PATCH

---

# 202. No Direct Risk Limit Mutation Here

---

# 203. Safety Mutation DTO

至少：

```text
expectedRevision
reasonCode
note nullable
```

Environment/account由 authenticated/request context明确绑定。

---

# 204. No Client-Selected Arbitrary Actor

Actor来自：

```text
authenticated ActorContext
```

---

# 205. Reconciliation Query Is Read-Only

GET不能：

```text
perform new Exchange reconciliation
```

---

# 206. Live GET Is Read-Only

---

# 207. Risk GET Is Read-Only

---

# 208. No Exchange Probe On Page Load

页面加载使用：

```text
latest authoritative/persisted observations
```

---

# 209. Why

避免：

```text
page load
→ Exchange API traffic
→ rate limit
→ stateful side effect
```

---

# 210. Public Module API

Backend composition只能调用：

```text
portfolio.api
trading.api
account.api
market.api
common/audit public contracts
operations/readiness public APIs
```

按已有模块边界。

---

# 211. No Internal Repository Access

---

# 212. No New Safety Authority Module

14E是 UI/read composition。

Safety authority仍在：

```text
trading / portfolio / existing operational governance
```

---

# 213. Reconciliation Authority

仍在：

```text
10B / 12O defined services
```

---

# 214. Frontend File Structure

建议：

```text
unm/src/pages/trading/risk/
├── RiskOperationsPage.vue
├── components/
│   ├── RiskPolicySummary.vue
│   ├── RiskSnapshotSummary.vue
│   ├── RiskAdmissionSummary.vue
│   ├── RiskLimitTable.vue
│   ├── CapitalProtectionPanel.vue
│   └── RiskTimeline.vue
└── risk.spec.ts

unm/src/pages/trading/reconciliation/
├── ReconciliationPage.vue
├── components/
│   ├── ReconciliationStatus.vue
│   ├── ReconciliationRunTable.vue
│   ├── ReconciliationMismatchTable.vue
│   ├── BalanceReconciliationTable.vue
│   ├── OrderReconciliationTable.vue
│   ├── FillReconciliationTable.vue
│   ├── ExternalManualActivityTable.vue
│   └── ReconciliationRequestAction.vue
└── reconciliation.spec.ts

unm/src/pages/operations/live/
├── LiveSafetyOperationsPage.vue
├── components/
│   ├── LiveControlPanel.vue
│   ├── SideEffectGuardPanel.vue
│   ├── OperationalRestrictionPanel.vue
│   ├── SafetyEvidenceMatrix.vue
│   ├── SafetyCauseList.vue
│   ├── LiveSafetyCapabilities.vue
│   ├── SafetyTimeline.vue
│   ├── RestrictiveActionPanel.vue
│   └── RestrictionReleasePanel.vue
└── live-safety.spec.ts
```

---

# 215. API Clients

复用 14A centralized API：

```text
trading.api.ts
operations.api.ts
```

---

# 216. No Fetch In Components

---

# 217. Stores

建议：

```text
no persistent domain giant store
```

可以有：

```text
useRiskOperations()
useReconciliation()
useLiveSafetyOperations()
```

composables。

---

# 218. Global Safety Store

14A已有：

```text
useSafetyStore()
```

Live page必须复用 same source。

---

# 219. No Duplicate Live State Store

---

# 220. Source Revisions

Risk / Reconciliation / Restriction / Live：

都应带：

```text
revision/asOf
```

---

# 221. Safety Cross-Consistency

如果 GlobalContextBar和 Live page：

```text
restriction revision differs
```

必须：

```text
show refreshing/inconsistent
```

---

# 222. Never Pick “Less Restrictive” Value

如果暂时冲突：

UI展示：

```text
state inconsistent / refresh required
```

不能选：

```text
NONE
```

因为更乐观。

---

# 223. Conservative Rendering

当同一 safety state来源冲突：

```text
UNKNOWN / INCONSISTENT
```

---

# 224. SSE Integration

相关事件至少：

```text
RiskPolicyChanged
RiskSnapshotChanged
ReconciliationStarted
ReconciliationCompleted
ReconciliationMismatchChanged
OperationalRestrictionChanged
LiveTradingControlChanged
SideEffectGuardChanged
IncidentChanged
ClockHealthChanged
MarketReadinessChanged
IntegrityChanged
OrderRecoveryChanged
```

按已有正式事件复用。

---

# 225. No Duplicate Domain Events

---

# 226. SSE Handling

优先：

```text
invalidate + refetch
```

---

# 227. Restriction Event

立即刷新：

```text
GlobalContext
Live page
Risk page
Trading pages capability
```

---

# 228. Live State Event

同样。

---

# 229. Reconciliation Event

刷新：

```text
Reconciliation page
Risk admission summary if dependent
Live evidence matrix
```

---

# 230. Risk Event

刷新：

```text
Risk page
Live evidence matrix
Trading capabilities
```

---

# 231. Duplicate Events

不得：

```text
double-release
double-restrict
double-count
```

前端不做 domain mutation。

---

# 232. RESYNC_REQUIRED

REST重新加载。

---

# 233. SSE Disconnected

Live Safety页显著：

```text
Realtime updates unavailable
```

---

# 234. Offline

所有 permission-increasing actions：

```text
disabled
```

---

# 235. Restrictive Actions Offline

V1默认也：

```text
disabled
```

因为无法确认 command送达。

---

# 236. No Local Emergency Toggle

---

# 237. API Unavailable

Operator可看到：

```text
last confirmed state + STALE
```

但不能假装执行了限制动作。

---

# 238. Emergency Resilience

真正 emergency kill能力由后端/ops runbook保证，

不是浏览器离线按钮。

---

# 239. Risk Page Freshness

至少显示：

```text
RiskSnapshot asOf
Portfolio asOf
Reconciliation asOf
Market asOf
Clock asOf
```

若 backend lineage可用。

---

# 240. No Hidden Stale Dependency

---

# 241. Risk Snapshot Lineage

可显示：

```text
input revisions
```

---

# 242. Risk Limit Drill-Down

点击 limit：

显示：

```text
current
limit
state
source
reason
affected scope
```

---

# 243. Per-Symbol Limits

若存在：

可以列表。

---

# 244. V1 One Symbol

仍不 hardcode BTC。

---

# 245. Position Limits

显示：

```text
used / maximum
```

若正式 policy存在。

---

# 246. Daily Notional

显示：

```text
used / limit
```

若存在。

---

# 247. Drawdown

只显示 backend正式 metric。

---

# 248. Loss Limit

同上。

---

# 249. No Risk Forecast

V1不做预测性风险 score。

---

# 250. Reconciliation Freshness Policy

由 backend：

```text
fresh/stale/unsafe
```

---

# 251. Browser Age

仅 display。

---

# 252. Reconciliation Mismatch Count

要区分：

```text
open
critical
recovered
external accepted
```

---

# 253. No One “Mismatch Count” As Whole Truth

---

# 254. Mismatch Evidence

可展示：

```text
expected
observed
delta
source times
```

---

# 255. Financial Delta

DecimalString。

---

# 256. No Browser Tolerance Logic

是否匹配：

```text
backend
```

---

# 257. Fee Mismatch

实际 Exchange fee是权威事实来源之一。

---

# 258. Position Mismatch

不能通过 balance自动覆盖Position。

---

# 259. Orphan Order

显示：

```text
Exchange order without matching QSP order
```

---

# 260. Orphan Fill

同理。

---

# 261. Safety Response

Orphan critical facts是否触发 restriction：

由 backend detector。

UI只显示：

```text
restriction cause
```

---

# 262. Reconciliation Run Provenance

至少：

```text
trigger
actor
jobRef
startedAt
completedAt
exchange observation window
result
```

---

# 263. Trigger

可能：

```text
SCHEDULED
STARTUP
MANUAL
RECOVERY
POST_DEPLOY
POST_RESTORE
```

以正式模型。

---

# 264. Manual Trigger Actor

显示 Human。

---

# 265. Scheduled Trigger Actor

显示 SYSTEM。

---

# 266. Safety Action Actor

Audit actor snapshot。

---

# 267. Restriction Applied By System

显示：

```text
automatic safety
```

不是：

```text
admin action
```

---

# 268. Restriction Release By Human

显示：

```text
Human actor
evidence refs
reason
```

---

# 269. No “Auto recovered” Release

---

# 270. Incident Integration

Active restriction可能关联：

```text
incidentId
```

---

# 271. Cause Without Incident

允许。

---

# 272. Incident Open

不一定自动：

```text
restriction active
```

除非 detector/policy决定。

---

# 273. Incident Resolved

不自动清 restriction。

---

# 274. Alert Silenced

不影响 restriction。

---

# 275. Alert Recovered

不影响 latch。

---

# 276. Clock Integration

Clock：

```text
HEALTHY
DEGRADED
UNSAFE
UNKNOWN
```

---

# 277. UNSAFE

如果 backend定义为 blocking：

Live page显示：

```text
blocking evidence
```

---

# 278. UNKNOWN

同样非 green。

---

# 279. Market Integration

Market：

```text
READY
NOT_READY
RECOVERING
FAILED
INDETERMINATE
```

---

# 280. WS Connected

不能替代 Market READY。

---

# 281. Data Integrity Integration

至少：

```text
PASS
WARNING
BLOCKED
INDETERMINATE
```

按 12O。

---

# 282. Repair In Progress

不等于 PASS。

---

# 283. Order Recovery Integration

UNKNOWN orders：

```text
count
oldest age
recovery in progress
```

---

# 284. UNKNOWN Count Zero

如果 query unavailable：

显示：

```text
UNKNOWN
```

不是 0。

---

# 285. Database Integration

如果 persistence correctness不能保证：

可能：

```text
EXECUTION_HALT
```

由 12J/10D detector决定。

---

# 286. Redis Integration

Redis down通常：

```text
degraded
```

不自动等于 halt。

---

# 287. Observability Integration

如果 safety observability blind：

必须：

```text
UNKNOWN/BLOCKED
```

按 12D。

---

# 288. Backup / DR

一般不作为实时 entry condition，

但 Production readiness可能受影响。

Live page可显示：

```text
readiness evidence
```

---

# 289. Production Acceptance

显示：

```text
PASS / STALE / FAIL / INDETERMINATE
```

---

# 290. Production Readiness

显示：

```text
READY / NOT_READY / STALE / INDETERMINATE
```

---

# 291. Go-Live Approval

显示：

```text
approval state
planHash
approvedAt
```

仅 safe metadata。

---

# 292. Live Enable Execution

显示：

```text
last execution
actor
time
result
```

---

# 293. No Combined “Ready And Live”

---

# 294. Safety Matrix Ordering

建议：

```text
Restriction
Live
Guard
Risk
Reconciliation
Clock
Market
Integrity
UNKNOWN Orders
Private Stream
Database
Observability
Readiness
```

---

# 295. Blocking First

前端可以把：

```text
blocking / unknown
```

移到上方。

---

# 296. Ordering Is Presentation

---

# 297. Safety Cause Banner

如果 restriction非 NONE：

顶部显示：

```text
Restriction Level
Latched?
Active Causes
Recovered Causes Awaiting Release
```

---

# 298. Multiple Causes

必须全部显示。

---

# 299. No “Primary Cause” Guess

除非 backend正式定义。

---

# 300. Cause Recovery

每 cause：

```text
ACTIVE
RECOVERED
UNKNOWN
```

---

# 301. Latch Release

只能整体/按正式 restriction model。

Frontend不自行删除 cause。

---

# 302. Restriction Release Request

可能：

```text
async
```

---

# 303. Accepted ≠ Released

UI区分：

```text
request accepted
restriction state changed
```

---

# 304. Restriction Revision

变更成功后必须看到：

```text
new revision
```

---

# 305. Live Disable Request

同样：

```text
request accepted
≠ disabled
```

直到 authority返回 state。

---

# 306. Kill Switch Timeline

必须包含：

```text
apply
escalate
cause recover
release
```

---

# 307. No “Reset” Button

使用：

```text
Request Restriction Release
```

而不是：

```text
Reset Safety
```

---

# 308. No “Force Clear”

除非已有极端治理命令正式定义。

V1 UI不提供。

---

# 309. Risk Policy Governance Link

如果 policy inactive/stale：

可：

```text
View Policy Governance
```

---

# 310. No Activate Here Unless Formal Dedicated Flow

---

# 311. Reconciliation Run Request Button

放：

```text
/trading/reconciliation
```

以及 Live页可只提供 deep-link。

---

# 312. Avoid Duplicate Mutation Surfaces

建议：

```text
Run Reconciliation action only on reconciliation page
```

Live页：

```text
Go to Reconciliation
```

---

# 313. Restrictive Actions Centralized

建议只在：

```text
/operations/live
```

提供。

---

# 314. Risk Page No Kill Switch Button

---

# 315. Reconciliation Page No Live Disable Button

---

# 316. One Canonical Safety Mutation Surface

减少误操作与实现漂移。

---

# 317. Confirmation Components

建议：

```text
ApplyRestrictionDialog
DisableLiveDialog
ReleaseRestrictionReview
RequestReconciliationDialog
```

---

# 318. ReleaseRestrictionReview

应是：

```text
dedicated review panel/page-like dialog
```

不是简单“Are you sure?”

---

# 319. Required Evidence Summary

至少：

```text
Risk
Reconciliation
Clock
Market
Integrity
Incidents
UNKNOWN Orders
```

---

# 320. Evidence Source Time

显示 exact UTC。

---

# 321. Stale Evidence

release capability应 false。

---

# 322. Backend Authority

即使 UI显示 false/true：

command endpoint仍重新验证。

---

# 323. Financial Values

Risk page：

```text
DecimalString
```

---

# 324. Reconciliation Delta

同样。

---

# 325. Percentages

backend rate strings。

---

# 326. No binary float business logic

---

# 327. Time Semantics

至少：

```text
policyActivatedAt
snapshotAsOf
reconciliationStartedAt
reconciliationCompletedAt
exchangeObservedAt
restrictionAppliedAt
causeObservedAt
incidentResolvedAt
controlChangedAt
```

---

# 328. Do Not Label All “Updated”

---

# 329. Timezone

UTC authority。

---

# 330. Operator local timezone display optional。

---

# 331. Browser Clock

不用来决定：

```text
freshness
release eligibility
```

---

# 332. Capability Freshness

backend返回：

```text
capabilityAsOf
revision
```

---

# 333. Capability Old

如果页面停留太久：

mutation前 refresh。

---

# 334. Pre-Submit Refresh

permission-increasing action：

建议：

```text
refresh capability
→ compare revision
→ confirm
→ submit
```

---

# 335. Restrictive Action

也携带 latest revision。

---

# 336. Session Permission Change

实时/周期刷新后：

```text
mutation controls removed
```

---

# 337. Direct API Denial

UI显示：

```text
permission denied
```

---

# 338. No Optimistic Safety Success

---

# 339. Page Loading States

Risk：

```text
policy
snapshot
limits
timeline
```

Reconciliation：

```text
summary
mismatches
history
```

Live：

```text
context
restriction
evidence
timeline
capabilities
```

---

# 340. Partial Failure

Live state成功、Risk失败：

```text
Live still displays
Risk = unavailable
overall safety unknown/degraded
```

---

# 341. No Healthy Aggregate From Partial

---

# 342. Error Boundary

各 panel独立。

---

# 343. Reload

GET only。

---

# 344. Query Performance

所有列表：

```text
bounded
cursor-based where historical
```

---

# 345. No Full Reconciliation History Fetch

---

# 346. No Full Audit Timeline Fetch

---

# 347. Operation IDs

12J建议：

```text
risk.current
risk.limits
risk.timeline
reconciliation.current
reconciliation.runs
reconciliation.mismatches
reconciliation.external-activity
live-safety.current
live-safety.timeline
live-safety.capabilities
```

---

# 348. Workload Class

```text
LIVE_CRITICAL
```

用于：

```text
live-safety.current
```

或按 12J定义最接近的 operational critical class。

Risk/reconciliation查询：

```text
OPERATIONAL / RECOVERY
```

按真实 workload归类。

---

# 349. Do Not Starve Trading

UI历史列表不得占满 DB pool。

---

# 350. Reconciliation Job

12H queue：

```text
RECOVERY
```

或正式 queue。

---

# 351. No UI Polling Storm

long-running run：

```text
SSE + bounded polling fallback
```

---

# 352. Backend Metrics

建议复用 domain metrics。

Console endpoint额外仅：

```text
qsp_live_safety_console_requests_total{operation,result}
qsp_live_safety_console_duration_seconds{operation}
qsp_reconciliation_console_requests_total{operation,result}
qsp_risk_console_requests_total{operation,result}
```

---

# 353. No IDs In Labels

---

# 354. Business Metrics

例如：

```text
unknown orders
restriction level
risk snapshot age
```

应由 domain/operations metrics提供，

不是 UI duplicate authority。

---

# 355. Alerts

UI查询失败可产生：

```text
console/service alert
```

但不自动改变 restriction。

---

# 356. Safety Backend Failure

如果真正 safety source unavailable：

由 detector判断 restriction。

---

# 357. Audit

所有 mutations必须记录：

```text
ActorContext
effectiveActor
initiatorActor
permission
requestId
correlationId
old state
new state
reason
evidence refs
```

---

# 358. Reconciliation Request Audit

记录：

```text
requested by
account
reason
runId/jobId
```

---

# 359. Restriction Apply Audit

记录 exact：

```text
old level
new level
causes
```

---

# 360. Restriction Release Audit

必须记录：

```text
current evidence refs
blockers evaluated
released by Human
```

---

# 361. Live Disable Audit

记录。

---

# 362. No Client Audit As Authority

backend写审计。

---

# 363. Security

页面禁止：

```text
API secret
raw exchange signature
OIDC token
session token
database credential
```

---

# 364. Exchange Observations

仅 safe business facts。

---

# 365. Raw Exchange Payload

默认不显示。

---

# 366. Credential Errors

显示：

```text
credential unavailable / revoked
```

不显示值。

---

# 367. Browser Console

不输出完整 reconciliation/account payload。

---

# 368. Export

V1不提供：

```text
raw reconciliation account dump
```

---

# 369. Copy

允许：

```text
IDs
hashes
reason codes
safe refs
```

---

# 370. Accessibility

必须：

```text
restriction not color-only
Live not color-only
Guard not color-only
UNKNOWN text
risk limit exact values
mismatch tables keyboard accessible
safety actions keyboard accessible
confirmation focus trap
timeline text
```

---

# 371. Restriction Level

必须：

```text
text + icon + semantic style
```

---

# 372. Critical Action

button有明确名称：

```text
Apply Execution Halt
```

不是：

```text
Stop
```

---

# 373. Release Action

```text
Request Restriction Release
```

不是：

```text
Resume
```

---

# 374. Live Disable

明确：

```text
Disable Live Trading
```

---

# 375. No Ambiguous “Start/Stop”

---

# 376. Responsive

Desktop优先。

---

# 377. Narrow View

始终优先显示：

```text
Environment
Live
Guard
Restriction
Active Causes
```

---

# 378. Mobile

read-only emergency view。

Restrictive action可按产品决定是否允许，

V1建议：

```text
desktop required for mutation
```

---

# 379. Backend Remains Security Authority

---

# 380. Tests — Risk Backend

至少：

```text
active policy
stale snapshot
indeterminate snapshot
entry allowed
entry blocked
limit warning
limit blocking
capital protection
no policy
```

---

# 381. Risk Reason Tests

```text
NO_CAPITAL
RISK_LIMIT_REACHED
RECONCILIATION_STALE
CLOCK_UNSAFE
OPERATIONAL_RESTRICTION
```

按真实 codes。

---

# 382. No Frontend Risk Calculation Test

UI只显示 backend state。

---

# 383. Tests — Reconciliation Backend

至少：

```text
matched
mismatch
stale matched
failed
indeterminate
balance mismatch
order mismatch
fill mismatch
position derivation mismatch
external manual activity
```

---

# 384. Reconciliation Read-Only Test

GET：

```text
no Exchange call
no reconciliation job enqueue
```

---

# 385. Reconciliation Request Test

如支持：

```text
typed command
durable job
idempotent
no repair
```

---

# 386. Duplicate Reconciliation Request

same idempotency：

```text
same logical result
```

---

# 387. Tests — Live Safety Backend

至少：

```text
Live disabled
Live enabled
Guard armed
Guard disarmed
Restriction none
Entry block
Execution halt
Multiple causes
Recovered cause still latched
unknown source
```

---

# 388. Automatic Escalation Test

SYSTEM：

```text
NONE → ENTRY_BLOCK
```

allowed。

---

# 389. Automatic Release Test

SYSTEM：

```text
ENTRY_BLOCK → NONE
```

must deny in V1。

---

# 390. Human Release Test

Human + permission + fresh evidence：

```text
allowed
```

---

# 391. Stale Evidence Release Test

must deny。

---

# 392. Active Cause Release Test

must deny。

---

# 393. Live Enable Separation Test

restriction release：

```text
does not enable Live
```

---

# 394. Guard Separation Test

restriction release：

```text
does not arm Guard
```

---

# 395. Risk Activation Separation Test

restriction release：

```text
does not activate RiskPolicy
```

---

# 396. Incident Separation Test

Incident RESOLVED：

```text
restriction remains until governed release
```

---

# 397. Alert Separation Test

Alert RECOVERED：

```text
restriction remains
```

---

# 398. Reconciliation Recovery Test

Reconciliation MATCHED：

```text
restriction remains if latched
```

---

# 399. Clock Recovery Test

Clock HEALTHY：

```text
restriction remains if latched
```

---

# 400. Market Recovery Test

Market READY：

```text
restriction remains if latched
```

---

# 401. Integrity Recovery Test

Integrity PASS：

```text
restriction remains if latched
```

---

# 402. Tests — Mutations

每 mutation：

```text
permission
expectedRevision
idempotency
audit
timeout unknown outcome
409 conflict
```

---

# 403. Restrictive Action Test

```text
Apply ENTRY_BLOCK
Apply EXECUTION_HALT
Disable Live
```

只在 formal capability支持时。

---

# 404. No Generic PATCH Test

API不存在：

```text
set arbitrary safety state
```

---

# 405. No Risk Inline Edit Test

---

# 406. No Live Enable Shortcut Test

`/operations/live`：

```text
no direct Enable Live button
```

必须进入 formal Go-Live flow。

---

# 407. Permission Tests

至少：

```text
read-only operator
risk governor
reconciliation operator
live operator
system admin without business permission
```

---

# 408. Data Leak Tests

unauthorized sections not serialized。

---

# 409. Actor Ceiling Test

SYSTEM/AI不能：

```text
release restriction
enable Live
activate RiskPolicy
```

---

# 410. SSE Tests

```text
risk event
reconciliation event
restriction event
Live event
duplicate
out-of-order
disconnect
resync
```

---

# 411. Conservative Conflict Rendering Test

Global context：

```text
Restriction NONE rev10
```

Live page：

```text
ENTRY_BLOCK rev11
```

UI不得显示 NONE为最终。

---

# 412. Partial Failure Test

Risk source unavailable：

```text
Live state remains visible
Risk UNKNOWN
release capability false
```

---

# 413. Redis Loss Test

Safety authority remains from PostgreSQL。

---

# 414. PostgreSQL Loss Test

safety state：

```text
UNKNOWN/BLOCKED
```

按 backend detector。

UI不使用Redis旧缓存冒充 fresh。

---

# 415. Frontend Unit Tests — Risk

```text
policy
snapshot
stale
limits
unknown values
reason codes
```

---

# 416. Frontend Unit Tests — Reconciliation

```text
matched fresh
matched stale
mismatch
external activity
run failed
run in progress
```

---

# 417. Frontend Unit Tests — Live

```text
Live enabled/disabled/unknown
Guard armed/disarmed/unknown
restriction none/entry/halt
multiple causes
latched recovered causes
```

---

# 418. Button Capability Tests

```text
allowed
blocked
permission missing
revision stale
offline
```

---

# 419. Confirmation Tests

release review includes required evidence。

---

# 420. Unknown Outcome Tests

command timeout：

```text
Check Status
```

不是：

```text
Retry with new command
```

---

# 421. Accessibility Tests

status text/action names/focus。

---

# 422. Playwright Scenario Set

建议新增：

```text
E2E-UI-RISK-OPERATIONS-001
E2E-UI-RECONCILIATION-001
E2E-UI-RECONCILIATION-STALE-001
E2E-UI-RECONCILIATION-EXTERNAL-ACTIVITY-001
E2E-UI-LIVE-SAFETY-ENTRY-BLOCK-001
E2E-UI-LIVE-SAFETY-EXECUTION-HALT-001
E2E-UI-LIVE-SAFETY-LATCH-001
E2E-UI-LIVE-SAFETY-RELEASE-001
E2E-UI-LIVE-SAFETY-NO-AUTO-REARM-001
E2E-UI-LIVE-SAFETY-PERMISSION-001
E2E-UI-LIVE-SAFETY-SSE-RESYNC-001
```

---

# 423. `E2E-UI-RISK-OPERATIONS-001`

验证：

```text
RiskPolicy
RiskSnapshot
limits
entry state
capital protection
reason codes
```

---

# 424. `E2E-UI-RECONCILIATION-001`

```text
request reconciliation
→ durable run
→ Exchange observations
→ MATCHED
→ exact freshness
```

若 manual request capability未实现：

通过 scheduled/test run fixture完成查看链。

---

# 425. `E2E-UI-RECONCILIATION-STALE-001`

```text
MATCHED at T0
→ advance clock
→ stale
→ UI shows MATCHED + STALE
→ not green-ready
```

---

# 426. `E2E-UI-RECONCILIATION-EXTERNAL-ACTIVITY-001`

```text
FakeExchange external manual order/fill
→ reconciliation detects
→ classified external activity
→ no StrategyVersion/Champion rebinding
```

---

# 427. `E2E-UI-LIVE-SAFETY-ENTRY-BLOCK-001`

```text
Live ENABLED
→ Human applies ENTRY_BLOCK
→ new entries blocked
→ existing Position visible
→ Live remains ENABLED
```

---

# 428. `E2E-UI-LIVE-SAFETY-EXECUTION-HALT-001`

```text
critical safety cause
→ EXECUTION_HALT
→ no new external side effects
→ UI shows active causes
```

---

# 429. `E2E-UI-LIVE-SAFETY-LATCH-001`

```text
Clock UNSAFE
→ ENTRY_BLOCK
→ Clock recovers
→ restriction remains latched
→ UI shows recovered cause awaiting release
```

---

# 430. `E2E-UI-LIVE-SAFETY-RELEASE-001`

```text
all required evidence fresh
→ Human with permission
→ request restriction release
→ restriction becomes NONE
→ Live state unchanged
```

---

# 431. `E2E-UI-LIVE-SAFETY-NO-AUTO-REARM-001`

```text
restriction
→ recovery
→ release
→ Production Readiness re-evaluation
→ Guard/Live remain unchanged
```

---

# 432. `E2E-UI-LIVE-SAFETY-PERMISSION-001`

```text
read-only operator
→ can inspect
→ cannot apply/release restriction
→ direct API denied
```

---

# 433. `E2E-UI-LIVE-SAFETY-SSE-RESYNC-001`

```text
restriction changes during SSE disconnect
→ reconnect
→ RESYNC
→ exact latest revision
→ no optimistic stale state
```

---

# 434. Traceability Candidate Requirements

13C至少新增：

```text
QSP-14E-REQ-001 automatic safety may tighten but must not automatically relax OperationalRestriction
QSP-14E-REQ-002 restriction release must not enable Live
QSP-14E-REQ-003 restriction release must not arm ProductionSideEffectGuard
QSP-14E-REQ-004 RiskPolicy, RiskSnapshot, TradeEligibility, RiskAdmission and OperationalRestriction must remain distinct in UI
QSP-14E-REQ-005 Reconciliation MATCHED but STALE must not render healthy/current
QSP-14E-REQ-006 Reconciliation page load must not call Exchange or trigger a reconciliation run
QSP-14E-REQ-007 external manual activity must not be rebound to current Champion
QSP-14E-REQ-008 frontend must not calculate authoritative risk/reconciliation decisions
QSP-14E-REQ-009 active restriction causes must remain visible after underlying cause RECOVERED until governed release
QSP-14E-REQ-010 Live, Guard and Restriction must remain separate authoritative states
QSP-14E-REQ-011 safety mutation must bind exact revision, permission, idempotency and audit actor
QSP-14E-REQ-012 UNKNOWN/INDETERMINATE safety evidence must never render healthy
QSP-14E-REQ-013 reconciliation mismatch must not trigger automatic repair from UI
QSP-14E-REQ-014 /operations/live must not expose direct Live enable shortcut bypassing Go-Live governance
```

---

# 435. Q0 Candidate Requirements

至少：

```text
QSP-14E-REQ-001
QSP-14E-REQ-002
QSP-14E-REQ-003
QSP-14E-REQ-004
QSP-14E-REQ-006
QSP-14E-REQ-007
QSP-14E-REQ-008
QSP-14E-REQ-009
QSP-14E-REQ-010
QSP-14E-REQ-011
QSP-14E-REQ-012
QSP-14E-REQ-013
QSP-14E-REQ-014
```

---

# 436. Q1 Candidate Requirements

至少：

```text
QSP-14E-REQ-005
```

---

# 437. Documentation

Codex必须生成：

```text
docs/frontend/RISK-OPERATIONS.md
docs/frontend/RECONCILIATION-OPERATIONS.md
docs/frontend/LIVE-SAFETY-OPERATIONS.md
docs/frontend/OPERATIONAL-RESTRICTION-UX.md
docs/frontend/SAFETY-EVIDENCE-SEMANTICS.md
```

---

# 438. `RISK-OPERATIONS.md`

至少：

```text
RiskPolicy
RiskSnapshot
limits
entry state
capital protection
freshness
```

---

# 439. `RECONCILIATION-OPERATIONS.md`

至少：

```text
runs
freshness
balances
orders
fills
position derivation
external activity
mismatches
request semantics
```

---

# 440. `LIVE-SAFETY-OPERATIONS.md`

至少：

```text
Live
Guard
Restriction
Kill Switch
actions
release governance
incidents
readiness
```

---

# 441. `OPERATIONAL-RESTRICTION-UX.md`

至少：

```text
NONE
ENTRY_BLOCK
EXECUTION_HALT
QUARANTINE if formal
latch
causes
apply
release
```

---

# 442. `SAFETY-EVIDENCE-SEMANTICS.md`

至少：

```text
Risk
Reconciliation
Clock
Market
Integrity
Order Recovery
Database
Observability
Acceptance
Readiness
freshness
```

---

# 443. Implementation Tasks

## Task 1 — Risk Read API

实现 current policy/snapshot/limits/timeline。

## Task 2 — Risk Operations Page

实现 `/trading/risk`。

## Task 3 — Reconciliation Read API

current/runs/mismatches/external activity。

## Task 4 — Reconciliation Page

实现 `/trading/reconciliation`。

## Task 5 — Reconciliation Request

仅在 formal capability存在时实现。

## Task 6 — Live Safety Read API

Live/Guard/Restriction/evidence/capabilities。

## Task 7 — Live Safety Page

实现 `/operations/live`。

## Task 8 — Safety Evidence Matrix

Market/Clock/Reconciliation/Integrity/Risk/etc。

## Task 9 — Restriction Cause Model

active/recovered/latched。

## Task 10 — Restrictive Actions

仅接现有 typed commands。

## Task 11 — Restriction Release Review

Human + fresh evidence + exact revision。

## Task 12 — Live Disable

仅正式 capability存在时实现。

## Task 13 — No Live Enable Shortcut

Go-Live deep link only。

## Task 14 — Capability DTO

backend authoritative actions。

## Task 15 — Timeline

Risk/Reconciliation/Safety event timeline。

## Task 16 — Cross Links

Orders/Positions/Market/Clock/Integrity/Incidents/Readiness/Go-Live。

## Task 17 — SSE

revision-aware invalidation。

## Task 18 — Permission Filtering

server + frontend。

## Task 19 — Idempotency / Concurrency

12I compatible。

## Task 20 — Audit

12A actor snapshots。

## Task 21 — Precision / Time

DecimalString + UTC。

## Task 22 — Performance

bounded queries/history。

## Task 23 — Accessibility

statuses/actions/tables。

## Task 24 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 25 — Traceability

13C requirements/scenarios。

## Task 26 — Documentation

生成第 437 节文件。

---

# 444. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /trading/risk
- /trading/reconciliation
- /operations/live

Risk:
- active RiskPolicy:
- RiskSnapshot:
- freshness:
- entry permission:
- limits:
- capital protection:
- reason codes:
- timeline:

Reconciliation:
- current status:
- freshness:
- balance:
- orders:
- fills:
- position derivation:
- external activity:
- mismatches:
- run history:
- request action:

Live Safety:
- environment:
- account:
- deployed release:
- Champion:
- RiskPolicy:
- LiveTradingControl:
- SideEffectGuard:
- OperationalRestriction:
- Kill Switch semantics:
- latch:
- active causes:
- recovered causes:

Safety Evidence:
- Market:
- Clock:
- Reconciliation:
- Integrity:
- Risk:
- UNKNOWN Orders:
- Private Stream:
- Database:
- Observability:
- Production Acceptance:
- Production Readiness:

Actions:
- Apply ENTRY_BLOCK:
- Apply EXECUTION_HALT:
- Disable Live:
- Request Restriction Release:
- direct Enable Live: ABSENT
- RiskPolicy inline activation: ABSENT

Capabilities:
- backend authority:
- revision:
- freshness:
- blockers:

Idempotency:
- key:
- retry:
- unknown outcome:

Concurrency:
- expectedRevision:
- 409 handling:

SSE:
- events:
- invalidation:
- resync:
- conflict rendering:

Permissions:
- read:
- restrictive actions:
- release:
- reconciliation:
- server filtering:

Audit:
- actor:
- initiator/effective:
- reason:
- evidence refs:

Security:
- no secrets:
- no exchange probe on GET:
- no browser-side repair:
- no generic PATCH:

Performance:
- operation IDs:
- workload classes:
- pagination:
- queue integration:

Accessibility:
- status text:
- action names:
- focus:
- tables:

Traceability:
- QSP-14E requirements:
- E2E scenarios:

Documentation:
- RISK-OPERATIONS.md
- RECONCILIATION-OPERATIONS.md
- LIVE-SAFETY-OPERATIONS.md
- OPERATIONAL-RESTRICTION-UX.md
- SAFETY-EVIDENCE-SEMANTICS.md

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
- browser risk engine
- manual liquidation
- one-click repair all
- automatic restriction release
- automatic Live re-enable
- inline RiskPolicy editing
- generic safety admin API

TODO:
- ...

Blockers:
- ...
```

---

# 445. Acceptance Criteria

完成后必须满足：

1. RiskPolicy ≠ RiskSnapshot。
2. RiskSnapshot ≠ TradeEligibility。
3. TradeEligibility ≠ RiskAdmission。
4. RiskAdmission ≠ Restriction。
5. Risk limit ≠ Kill Switch。
6. ENTRY_BLOCK ≠ EXECUTION_HALT。
7. EXECUTION_HALT ≠ liquidation。
8. Restriction ≠ LiveTradingControl。
9. LiveTradingControl ≠ Guard。
10. Guard ≠ Go-Live approval。
11. Go-Live approval ≠ Live enabled。
12. Live enabled ≠ entry allowed。
13. entry allowed ≠ Order submitted。
14. RiskPolicy active ≠ snapshot fresh。
15. snapshot fresh ≠ reconciliation fresh。
16. reconciliation fresh ≠ matched。
17. matched ≠ integrity PASS。
18. integrity PASS ≠ clock healthy。
19. clock healthy ≠ market ready。
20. market ready ≠ live ready。
21. alert recovered ≠ incident resolved。
22. incident resolved ≠ restriction cleared。
23. restriction cleared ≠ Guard armed。
24. Guard armed ≠ Live enabled。
25. reconciliation run ≠ result。
26. mismatch ≠ corruption。
27. external activity ≠ QSP trade。
28. Exchange balance ≠ Portfolio capital。
29. Exchange open order ≠ QSP Order。
30. Exchange Fill ≠ Position。
31. repair ≠ reconciliation。
32. recovery ≠ repair。
33. auto restriction ≠ auto release。
34. safety improvement ≠ permission increase。
35. acknowledge ≠ clear。
36. readiness READY ≠ safe forever。
37. stale evidence ≠ PASS。
38. no frontend RiskSnapshot calculation。
39. no frontend TradeEligibility calculation。
40. no frontend RiskAdmission calculation。
41. no frontend restriction severity decision。
42. no frontend reconciliation PASS calculation。
43. no local repair。
44. no direct Exchange verify。
45. no chart-based restriction clear。
46. no readiness-based Live enable。
47. no auto Guard arm。
48. no auto RiskPolicy activation。
49. no auto Kill Switch clear。
50. no inline RiskPolicy thresholds mutation。
51. restriction visible even if other dashboard green。
52. explicit backend safety states。
53. evidence freshness完成。
54. automatic safety cannot increase authority。
55. no auto Live enable。
56. no auto latch release。
57. mismatch evidence preserved。
58. external activity classified。
59. production mutation exact env/account/revision。
60. restriction release fresh evidence required。
61. restriction release Human permission required。
62. restriction release audited。
63. release ≠ Live enable。
64. RiskPolicy activation ≠ Live enable。
65. Readiness ≠ Live enable。
66. DecimalString完成。
67. fail-to-unknown完成。
68. routes完成。
69. read permissions完成。
70. no generic safety admin permission。
71. Risk page完成。
72. RiskPolicy view完成。
73. RiskSnapshot view完成。
74. stale/indeterminate not normal完成。
75. entry permission backend authority完成。
76. eligibility/risk separation完成。
77. capital protection完成。
78. no generic Risk Score完成。
79. RiskLimit state backend-derived完成。
80. no client 80% threshold完成。
81. no forced sell suggestion完成。
82. risk timeline完成。
83. risk recovered ≠ restriction released完成。
84. reconciliation page完成。
85. reconciliation≠repair完成。
86. ReconciliationSnapshot完成。
87. MATCHED+STALE完成。
88. balance reconciliation完成。
89. Exchange balance not portfolio完成。
90. order reconciliation完成。
91. fill reconciliation完成。
92. no missing fill auto-insert完成。
93. position derivation完成。
94. external manual activity完成。
95. no Champion rebinding完成。
96. mismatch model完成。
97. recovered ≠ resolved完成。
98. reconciliation request typed job完成。
99. no repair-all完成。
100. live safety page完成。
101. production context完成。
102. Live control完成。
103. Guard完成。
104. Restriction完成。
105. source/cause完成。
106. recovered cause latch完成。
107. Kill Switch reuses restriction model完成。
108. entry block semantics完成。
109. execution halt semantics完成。
110. no cancel-all implication完成。
111. no forced liquidation implication完成。
112. restrictive actions capability-based完成。
113. apply ENTRY_BLOCK完成（如正式capability支持）。
114. apply EXECUTION_HALT完成（如正式capability支持）。
115. Disable Live完成（如正式capability支持）。
116. release capability backend authority完成。
117. release confirmation evidence完成。
118. release does not enable Live完成。
119. no combined clear+enable完成。
120. Guard/Risk activation separate完成。
121. safety evidence matrix完成。
122. acceptance/readiness separate完成。
123. cross-links完成。
124. safety timeline完成。
125. no fabricated timeline events。
126. actor semantics完成。
127. reconciliation history bounded完成。
128. unbound external facts完成。
129. no inferred cause chain完成。
130. no inline risk editing完成。
131. policy-derived position limit完成。
132. no hardcoded 10 positions完成。
133. no hardcoded 2000 budget完成。
134. strategy profit threshold not risk limit完成。
135. request reconciliation wording正确。
136. reconciliation request ≠ sync/repair完成。
137. run result semantics完成。
138. failure ≠ mismatch完成。
139. no credential leakage完成。
140. no Live enable shortcut完成。
141. action zones完成。
142. one canonical safety mutation surface完成。
143. release review stronger confirmation完成。
144. expected revision完成。
145. idempotency完成。
146. timeout unknown outcome完成。
147. capability DTO完成。
148. capability ≠ permission only完成。
149. no generic PATCH完成。
150. GET read-only完成。
151. no Exchange probe on load完成。
152. module public API完成。
153. no internal repo access。
154. no new safety authority module。
155. frontend structure完成。
156. no duplicate Live store。
157. source revisions完成。
158. conservative inconsistency rendering完成。
159. SSE integration完成。
160. offline mutations disabled。
161. no local emergency toggle。
162. risk dependency freshness完成。
163. no hidden stale dependency。
164. per-symbol limits without hardcode完成。
165. no predictive risk score。
166. mismatch exact deltas完成。
167. no browser tolerance logic。
168. orphan order/fill完成。
169. backend decides restriction from mismatch完成。
170. reconciliation provenance完成。
171. system/human actor display完成。
172. incident/restriction separation完成。
173. alert/latch separation完成。
174. Clock integration完成。
175. Market integration完成。
176. Integrity integration完成。
177. UNKNOWN Order integration完成。
178. DB/Redis distinction完成。
179. observability blindness完成。
180. Production Acceptance/Readiness完成。
181. no combined Ready+Live完成。
182. safety cause banner完成。
183. multiple causes完成。
184. no primary cause guess。
185. release request accepted ≠ released完成。
186. no reset/force-clear按钮。
187. risk governance deep link完成。
188. duplicate mutation surfaces avoided。
189. evidence source times完成。
190. no binary float business logic。
191. time semantics完成。
192. browser clock not freshness authority。
193. capability freshness完成。
194. pre-submit refresh完成。
195. session permission change完成。
196. no optimistic safety success。
197. partial failure完成。
198. no partial healthy aggregate。
199. bounded queries完成。
200. operation IDs完成。
201. workload classification完成。
202. reconciliation job queue integration完成。
203. no polling storm。
204. console metrics完成。
205. no high-card labels。
206. domain metrics remain authority。
207. audit actor/evidence refs完成。
208. no client audit authority。
209. secret-free UI完成。
210. accessibility完成。
211. clear action wording完成。
212. backend Risk tests完成。
213. reconciliation tests完成。
214. reconciliation GET no Exchange call完成。
215. reconciliation request tests完成。
216. Live Safety backend tests完成。
217. automatic escalation test完成。
218. automatic release denied test完成。
219. Human release test完成。
220. stale evidence release denied完成。
221. active cause release denied完成。
222. release/Live separation test完成。
223. release/Guard separation test完成。
224. release/RiskPolicy separation test完成。
225. Incident resolved latch test完成。
226. Alert recovered latch test完成。
227. reconciliation matched latch test完成。
228. clock recovered latch test完成。
229. market recovered latch test完成。
230. integrity recovered latch test完成。
231. mutation idempotency/concurrency tests完成。
232. no generic PATCH tests完成。
233. no Live enable shortcut test完成。
234. permission tests完成。
235. data leak tests完成。
236. actor ceiling tests完成。
237. SSE/resync tests完成。
238. conservative conflict rendering test完成。
239. partial failure tests完成。
240. Redis loss test完成。
241. PostgreSQL loss safety behavior完成。
242. frontend Risk tests完成。
243. frontend Reconciliation tests完成。
244. frontend Live tests完成。
245. capability button tests完成。
246. confirmation tests完成。
247. unknown outcome tests完成。
248. accessibility tests完成。
249. Risk operations E2E完成。
250. Reconciliation E2E完成。
251. stale reconciliation E2E完成。
252. external activity E2E完成。
253. ENTRY_BLOCK E2E完成。
254. EXECUTION_HALT E2E完成。
255. latch E2E完成。
256. governed release E2E完成。
257. no-auto-rearm E2E完成。
258. permission E2E完成。
259. SSE resync E2E完成。
260. 13C requirements登记完成。
261. Q0/Q1 classification完成。
262. documentation生成完成。
263. `mvn test`通过。
264. `mvn verify`通过。
265. frontend lint通过。
266. frontend typecheck通过。
267. frontend unit tests通过。
268. frontend build通过。
269. Playwright通过。
270. traceability validation通过。

---

# 446. Final Constraint

QSP Risk / Reconciliation / Live Safety Operations 必须始终遵循：

```text
RiskPolicy
→ RiskSnapshot
→ TradeEligibility
→ RiskAdmission
→ Capital Protection
```

与：

```text
Exchange Observation
→ Reconciliation
→ Mismatch Evidence
→ Integrity / Recovery Governance
```

以及：

```text
Safety Evidence
→ OperationalSafetyDetector
→ OperationalRestriction
→ Human Recovery Review
→ Restriction Release
→ separate Readiness
→ separate Guard Governance
→ separate Live Enable
```

安全动作必须始终遵循：

```text
Automatic
→ may tighten

Automatic
→ must not relax
```

恢复动作必须始终遵循：

```text
Cause RECOVERED
≠ Restriction CLEARED

Incident RESOLVED
≠ Restriction CLEARED

Restriction CLEARED
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED
```

Reconciliation 必须始终遵循：

```text
Exchange facts
→ compare
→ classify
→ evidence
```

绝不：

```text
compare
→ silently overwrite QSP financial history
```

绝不：

```text
MATCHED once
→ assume forever matched
```

绝不：

```text
External Manual Activity
→ assign current Champion
```

绝不：

```text
Exchange balance
→ create Position
```

绝不：

```text
Reconciliation page load
→ hit Exchange
```

Risk 必须始终遵循：

```text
RiskPolicy
≠ RiskSnapshot
≠ RiskAdmission
≠ Restriction
```

绝不：

```text
frontend utilization bar
→ decide admission
```

绝不：

```text
Risk limit reached
→ infer forced sell
```

Live Safety 必须始终遵循：

```text
LiveTradingControl
≠ ProductionSideEffectGuard
≠ OperationalRestriction
≠ ProductionReadiness
≠ Go-Live Approval
```

绝不：

```text
Readiness READY
→ auto Enable Live
```

绝不：

```text
Clock/Market/Reconciliation recovered
→ auto clear latch
```

绝不：

```text
Clear Restriction
→ also enable Live
```

绝不：

```text
SYSTEM / AUTOMATION
→ relax production restriction
```

绝不：

```text
AI
→ activate RiskPolicy / clear restriction / enable Live
```

必须始终成立：

```text
RiskOperationsPage
= current financial risk observation surface

ReconciliationPage
= Exchange-vs-QSP consistency evidence surface

LiveSafetyOperationsPage
= canonical operator safety control surface

RiskPolicy
= versioned risk governance

RiskSnapshot
= current evaluated risk facts

ReconciliationSnapshot
= account consistency evidence at a defined time

ReconciliationMismatch
= explicit divergence evidence

OperationalRestriction
= current safety limitation / latch authority

LiveTradingControl
= explicit Live execution enablement state

ProductionSideEffectGuard
= production side-effect authorization guard

RestrictionReleaseCapability
= backend-evaluated permission-increasing capability

SafetyEvidenceMatrix
= current multi-domain safety evidence projection

Human
= required authority for governed safety relaxation
```

只有当 QSP 能明确回答：

```text
当前RiskPolicy到底是哪一个version？
RiskSnapshot是什么时间生成的，是否STALE？
一个entry被拒绝到底是Eligibility、Risk还是Restriction原因？
Reconciliation上一次什么时候完成？
它是MATCHED还是MATCHED但已经STALE？
Exchange上的Order/Fill和QSP是否一致？
有没有External Manual Activity？
当前Restriction是NONE、ENTRY_BLOCK还是EXECUTION_HALT？
Restriction为什么存在，有几个cause？
某个cause已经RECOVERED以后为什么restriction还在？
是谁应用的restriction，是SYSTEM还是Human？
当前Live是否ENABLED？
Guard是否ARMED？
Production Acceptance和Readiness各自是什么状态？
为什么Incident RESOLVED以后不能自动恢复Live？
为什么Restriction Release以后Live仍保持原状态？
为什么Live Safety页面没有绕过Go-Live治理的Enable按钮？
```

QSP 才真正拥有一个可审计、可解释、以“自动收紧、人工放宽”为核心安全不对称原则的 Live Safety Operations 工作台。
