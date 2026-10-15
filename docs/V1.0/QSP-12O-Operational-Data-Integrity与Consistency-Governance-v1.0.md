# QSP-12O Operational Data Integrity 与 Consistency Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Operational Data Integrity / Cross-Module Consistency / Drift Detection / Repair Governance  
> **Primary Areas**: `common.integrity`, `infrastructure.integrity`, cross-module Public API / read models  
> **Backend**: `unx`  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03A` ～ `QSP-12N` 全部正式规格
> - 特别依赖：
>   - `QSP-03D-Market持久化与数据模型-v1.0.md`
>   - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
>   - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
>   - `QSP-05A-Portfolio与资金模型-v1.0.md`
>   - `QSP-05B-独立Position生命周期-v1.0.md`
>   - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
>   - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
>   - `QSP-05F-PnL与Profit-Exit-v1.0.md`
>   - `QSP-10B-Live-Readiness与Account-Reconciliation-v1.0.md`
>   - `QSP-10C-Binance-Live-Execution与Order-Recovery-v1.0.md`
>   - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
>   - `QSP-10E-Live-Risk-Limits与Capital-Protection-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
>   - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
>   - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
>   - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`

---

# 1. Objective

QSP 的核心业务事实分布在多个模块中：

```text
Market
Strategy
Trading
Portfolio
Account
Risk
Jobs
API Idempotency
Audit
Research
```

即使每个模块内部都满足自己的局部约束，系统仍可能出现跨模块不一致：

```text
Order 已 FILLED，但本地缺少 Fill
Fill 已存在，但 Position 未更新
Position.remainingQuantity 与 Fill 汇总不一致
Position 已 CLOSED，但仍有可卖数量
CapitalReservation 未释放
RiskAdmissionReservation 与订单状态不一致
Portfolio.available/frozen/positionCapital 合计漂移
Portfolio.realizedPnL 与 Position 聚合不一致
Order.clientOrderId 重复
TradingIntent 已 ADMITTED，但没有 ExecutionRequest
ExecutionRequest 已存在，但没有 Order
UNKNOWN Order 误释放资本
Exchange Fill 已导入，但 reconciliation cursor 未推进
Job 已成功，但 domain work 仍未落地
API IdempotencyRecord 标记 COMPLETED，但 resourceRef 不存在
已归档数据仍被在线 FK / lineage 引用
Redis projection 与 PostgreSQL authority 长期偏离
审计记录缺失敏感状态变更
```

12O 正式建立：

```text
Authoritative Domain Facts
→ Integrity Rule Catalog
→ Scoped Integrity Scan
→ Integrity Observation
→ Finding Classification
→ Integrity Snapshot
→ Incident / Safety Integration
→ Repair Proposal
→ Human Review
→ Deterministic Repair Command
→ Re-scan
→ Evidence Closure
```

核心原则：

> **Integrity Checker 只负责发现、解释和证明不一致；它不可以为了“让检查变绿”而偷偷修改财务事实、订单事实、Position、PnL、Risk 或 Exchange 对账状态。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Integrity Check
≠ Reconciliation

Integrity Check
≠ Recovery

Integrity Check
≠ Repair

Repair
≠ Rewrite History

Database Constraint
≠ Cross-Module Integrity Proof

Foreign Key
≠ Economic Consistency

Row Exists
≠ Row Is Correct

Aggregate Snapshot
≠ Source Fact

Projection
≠ Authority

Redis
≠ Integrity Authority

Audit Record
≠ Business Fact

Consistency Finding
≠ Confirmed Data Corruption

Drift
≠ Exchange Mismatch

Exchange Mismatch
≠ Local Corruption

Missing Observation
≠ Missing Economic Fact

Duplicate Record
≠ Duplicate Economic Effect

UNKNOWN
≠ Corrupt

INDETERMINATE
≠ Healthy

Repair Plan
≠ Repair Execution

Repair Execution
≠ Approval

Auto-Detection
≠ Auto-Mutation

Recompute
≠ Override

Backfill
≠ Fabrication

Synthetic Record
≠ Authoritative Fact

Historical Correction
≠ Silent Update

PostgreSQL
≠ Every Derived Projection
```

---

# 3. Core Invariants

必须永久成立：

```text
PostgreSQL authoritative domain facts
must remain source of truth

Redis
must never be used as integrity authority

integrity checks
must be read-only by default

integrity scanner
must not place/cancel orders

integrity scanner
must not create Fill

integrity scanner
must not close Position

integrity scanner
must not change Portfolio balances

integrity scanner
must not release CapitalReservation

integrity scanner
must not activate/deactivate RiskPolicy

integrity scanner
must not enable Live

integrity scanner
must not mutate Champion

repair commands
must be explicit typed application use cases

repair commands
must be idempotent

repair commands
must be audited

financial repair
must preserve original source facts

repair must never invent Exchange facts

missing Exchange fact
must be recovered through Reconciliation/Order Recovery

derived projection mismatch
may be rebuilt from authoritative facts

immutable fact conflict
must never be overwritten silently

integrity finding
must preserve evidence

finding resolution
must require post-repair re-scan

UNKNOWN/INDETERMINATE
must not be treated as PASS

critical integrity uncertainty
must block new Live entry

integrity recovery
must not auto re-arm Live

consistency scans
must be bounded

deep scans
must not starve Live/Recovery workloads

repair
must not run concurrently with conflicting recovery without coordination

integrity rules
must be versioned

same rule version + same frozen data snapshot
must produce same result

integrity result
must identify scope and as-of time

integrity result
must distinguish observed fact from derived expectation

no repair
may bypass domain module Public API
```

---

# 4. Scope

本规格定义：

```text
IntegrityRule
IntegrityRuleCatalog
IntegrityScope
IntegrityScan
IntegrityObservation
IntegrityFinding
IntegritySeverity
IntegrityCategory
IntegrityStatus
IntegritySnapshot
IntegrityEvidence
CrossModuleInvariant
FinancialInvariant
OrderFillInvariant
PositionInvariant
PortfolioInvariant
ReservationInvariant
RiskInvariant
IdempotencyInvariant
JobInvariant
AuditInvariant
RetentionInvariant
ProjectionInvariant
IntegrityScanPolicy
DeepScanPolicy
Repairability
RepairProposal
RepairPlan
RepairAction
RepairExecution
RepairEvidence
IntegrityIncident
Readiness/Safety Integration
RBAC
API
Frontend
Persistence
Observability
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
generic data quality platform
arbitrary SQL rule engine
self-healing database
automatic financial ledger rewrite
automatic Exchange trade fabrication
AI-driven repair execution
database trigger for every invariant
full event sourcing migration
blockchain/hash-chain ledger
global serializable snapshot across all modules
continuous full-table scan
cross-region consistency checker
automatic schema fixer
automatic orphan deletion
```

---

# 6. Architecture Position

建议新增技术能力：

```text
common.integrity
infrastructure.integrity
```

但不新增业务微服务。

业务规则来源仍由对应模块：

```text
market.api
account.api
portfolio.api
strategy.api
trading.api
research.api
...
```

提供只读 Public API / typed projection。

---

# 7. Integrity Module Must Not Own Business Facts

Integrity 层：

```text
does not own Order
does not own Fill
does not own Position
does not own Portfolio
does not own RiskPolicy
```

只拥有：

```text
rules
scans
findings
repair governance metadata
```

---

# 8. Integrity Rule Catalog

```text
IntegrityRuleCatalog
├── catalogVersion
├── rules
└── catalogHash
```

---

# 9. Integrity Rule

```text
IntegrityRule
├── ruleId
├── version
├── name
├── category
├── severityPolicy
├── scopeTypes
├── requiredSources
├── evaluationMode
├── repairability
├── ownerModule
├── description
└── ruleHash
```

---

# 10. Rule ID

稳定，例如：

```text
TRADING.ORDER_FILLED_REQUIRES_FILL
TRADING.FILL_ORDER_REFERENCE_VALID
PORTFOLIO.POSITION_QUANTITY_CONSERVATION
PORTFOLIO.CAPITAL_CONSERVATION
PORTFOLIO.REALIZED_PNL_AGGREGATE_MATCH
RISK.ADMISSION_RESERVATION_STATE_MATCH
API.IDEMPOTENCY_COMPLETED_RESOURCE_EXISTS
JOB.SUCCESS_DOMAIN_EFFECT_PRESENT
```

---

# 11. Rule Version

规则语义变化：

```text
new version
```

不能静默改旧结果含义。

---

# 12. Integrity Category

正式：

```text
REFERENTIAL
UNIQUENESS
STATE_MACHINE
ECONOMIC
ACCOUNTING
TEMPORAL
IDEMPOTENCY
RESERVATION
RECOVERY
AUDIT
RETENTION
PROJECTION
SECURITY_GOVERNANCE
```

---

# 13. Integrity Severity

```text
INFO
WARNING
HIGH
CRITICAL
```

---

# 14. Finding Status

```text
OPEN
ACKNOWLEDGED
REPAIR_PROPOSED
REPAIR_APPROVED
REPAIR_IN_PROGRESS
RECOVERED
RESOLVED
FALSE_POSITIVE
INDETERMINATE
```

---

# 15. RESOLVED

只在：

```text
post-repair/recovery re-scan PASS
```

后成立。

---

# 16. RECOVERED

表示：

```text
condition no longer present
```

但尚未完成最终 review/closure。

---

# 17. FALSE_POSITIVE

必须：

```text
Human review
reason
evidence
rule/version reference
```

不能 AI 自动标记。

---

# 18. INDETERMINATE

表示：

```text
insufficient evidence
scan incomplete
source unavailable
snapshot incompatible
```

不是：

```text
healthy
```

---

# 19. Integrity Scope

```text
IntegrityScope
├── scopeType
├── portfolioId nullable
├── accountId nullable
├── strategyId nullable
├── strategyVersionId nullable
├── symbol nullable
├── orderId nullable
├── positionId nullable
├── timeRange nullable
└── scopeHash
```

---

# 20. Scope Type

```text
SYSTEM
ACCOUNT
PORTFOLIO
STRATEGY
SYMBOL
ORDER
POSITION
TIME_RANGE
```

---

# 21. Scan Types

正式：

```text
ONLINE_LIGHT
ONLINE_TARGETED
OFFLINE_DEEP
REPAIR_VERIFICATION
STARTUP_GUARD
PRODUCTION_ACCEPTANCE
```

---

# 22. ONLINE_LIGHT

周期快速检查：

```text
small bounded queries
recent/active entities
critical invariants
```

---

# 23. ONLINE_TARGETED

针对：

```text
Order
Position
Incident
Reconciliation
```

局部深查。

---

# 24. OFFLINE_DEEP

大范围：

```text
historical/full retained dataset
```

必须：

```text
RESEARCH/MAINTENANCE workload
bounded streaming
```

不能拖垮 Live。

---

# 25. REPAIR_VERIFICATION

修复完成后：

```text
same target scope
+ dependent rules
```

重新扫描。

---

# 26. STARTUP_GUARD

生产启动重点：

```text
active Orders
active Positions
Capital/Risk reservations
latest Portfolio
UNKNOWN states
```

---

# 27. PRODUCTION_ACCEPTANCE

10F 发布前：

```text
critical integrity rules
```

必须可证明。

---

# 28. Integrity Scan

```text
IntegrityScan
├── integrityScanId
├── scanType
├── scope
├── ruleCatalogVersion
├── status
├── requestedByActorSnapshotId
├── startedAt
├── completedAt nullable
├── sourceRevisionVector
├── findingsCount
├── summary
└── scanHash
```

---

# 29. Scan Status

```text
CREATED
RUNNING
PASS
WARNING
FAIL
INDETERMINATE
CANCELLED
```

---

# 30. PASS

只有：

```text
all required rules evaluated
no blocking finding
```

---

# 31. WARNING

只有非阻断问题。

---

# 32. FAIL

存在：

```text
HIGH/CRITICAL blocking finding
```

或 policy 指定 failure。

---

# 33. Source Revision Vector

扫描必须记录：

```text
portfolioRevision
reconciliationRevision
riskSnapshotRevision
order/fill high-water marks
job snapshot revision
config revision
```

按 scope适用。

---

# 34. Why Revision Vector

跨模块无法总是得到：

```text
single global transaction snapshot
```

所以必须说明：

```text
scan saw which version of each source
```

---

# 35. Snapshot Consistency

V1支持两种：

```text
SAME_DB_TRANSACTION
REVISION_BOUNDED
```

---

# 36. SAME_DB_TRANSACTION

如果规则所需数据都在同一 PostgreSQL：

可在：

```text
read-only transaction
```

中一致读取。

---

# 37. REVISION_BOUNDED

跨模块 projection/API：

记录：

```text
before/after revisions
```

若扫描期间关键 revision变化超出规则容忍：

```text
INDETERMINATE / retry later
```

---

# 38. No Fake Global Snapshot

禁止假装：

```text
all modules atomic snapshot
```

如果实际没有。

---

# 39. Integrity Observation

```text
IntegrityObservation
├── ruleId
├── ruleVersion
├── scope
├── observedFacts
├── expectedFacts
├── result
├── evidenceRefs
├── evaluatedAt
└── observationHash
```

---

# 40. Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 41. Observed Fact

必须来自：

```text
authoritative module/public query
```

---

# 42. Expected Fact

由：

```text
deterministic invariant
```

计算。

---

# 43. No AI Expected Fact

AI不能定义：

```text
expected capital
expected PnL
expected Order state
```

---

# 44. Integrity Finding

```text
IntegrityFinding
├── findingId
├── ruleId
├── ruleVersion
├── category
├── severity
├── scope
├── status
├── summary
├── observedEvidence
├── expectedEvidence
├── detectedAt
├── firstScanId
├── lastSeenScanId
├── occurrenceCount
├── repairability
└── findingHash
```

---

# 45. Finding Dedup

同一 logical issue：

```text
same rule
+ same scope key
+ same root identity
```

更新：

```text
lastSeenScanId
occurrenceCount
```

不重复建海量 finding。

---

# 46. Finding Episode

修复后再次出现：

```text
new episode
```

不要无限复用旧 resolved finding。

---

# 47. Repairability

```text
NOT_REPAIRABLE
REBUILD_DERIVED_STATE
RECOVER_FROM_AUTHORITY
DOMAIN_COMMAND_REPAIR
MANUAL_INVESTIGATION
```

---

# 48. NOT_REPAIRABLE

例如：

```text
authoritative immutable Fill conflict
```

不能自动修。

---

# 49. REBUILD_DERIVED_STATE

例如：

```text
Redis cache
read projection
derived metric snapshot
```

可从 authority 重建。

---

# 50. RECOVER_FROM_AUTHORITY

例如：

```text
Exchange Fill missing locally
```

通过：

```text
Account Reconciliation / Order Recovery
```

获取。

---

# 51. DOMAIN_COMMAND_REPAIR

例如：

```text
stale reservation
```

若事实足够明确，

通过所属模块正式：

```text
ReleaseReservationRepairCommand
```

处理。

---

# 52. MANUAL_INVESTIGATION

证据不足时：

```text
no automated repair
```

---

# 53. Order / Fill Integrity Rules

至少：

```text
Order.clientOrderId unique
Order exchangeOrderId uniqueness where applicable
Fill exchange identity unique
Fill.orderId exists
Fill symbol matches Order
Fill side matches Order
Fill quantity > 0
Fill price > 0
sum Fill quantity <= valid Order executed quantity semantics
FILLED order has sufficient authoritative Fill detail
CANCELLED order may have partial fills
REJECTED order has no impossible Fill unless reconciliation proves exchange accepted
UNKNOWN order retains reservation
```

---

# 54. FILLED Requires Fill Detail

如果 Exchange Order 已 FILLED但本地 Fill detail缺失：

```text
FAIL / RECOVER_FROM_AUTHORITY
```

不能：

```text
synthesize Fill from cumulative fields
```

除非 formal adapter future spec 明确允许 authoritative detail construction；V1禁止。

---

# 55. Fill Duplicate Conflict

相同 exchange fill identity：

```text
same content
→ duplicate observation

different content
→ CRITICAL integrity conflict
```

不能覆盖。

---

# 56. Order State Monotonicity

例如：

```text
FILLED
→ SUBMITTED
```

非法回退。

---

# 57. Position Integrity Rules

至少：

```text
0 <= remainingQuantity <= acquiredQuantity
CLOSED → remainingQuantity == 0
OPEN/DEEP_HOLD/PENDING_EXIT → remainingQuantity >= 0
position strategyVersionId exists
position portfolioId exists
entryOrderId exists where entry filled
position symbol matches entry order
position quantity matches applied entry/exit Fill ledger
openedAt = first entry Fill executedAt
closedAt = final exit Fill executedAt
highestPrice monotonic evidence
```

---

# 58. Position Quantity Reconciliation

正式：

```text
ExpectedRemainingQty
=
EntryAcquiredQty
-
ExitSoldQty
-
explicitly accounted base-asset fee quantity effects
```

具体 fee quantity semantics复用 05D。

---

# 59. Dust

如果 remainingQuantity > 0 且低于 Exchange sellable threshold：

```text
not corruption
```

应分类：

```text
DUST / unsellable state
```

除非状态错误标 CLOSED。

---

# 60. CLOSED With Dust

如果：

```text
remainingQuantity > 0
state = CLOSED
```

则：

```text
FAIL
```

不能因 dust静默归零。

---

# 61. Portfolio Integrity Rules

至少：

```text
availableCapital >= 0 unless formal temporary state exists
frozenCapital >= 0
positionCapital >= 0

CostBasisCapital
=
availableCapital + frozenCapital + positionCapital

CostBasisCapital
=
initialCapital + realizedPnL

Equity
=
CostBasisCapital + unrealizedPnL

realizedPnL
=
Σ PositionRealizedPnL

unrealizedPnL
=
Σ active Position UnrealizedPnL

activePositionCount
=
count(active Position states)
```

---

# 62. BigDecimal

所有 integrity arithmetic：

```text
BigDecimal
```

---

# 63. No Floating Tolerance By Default

如果 rounding rule明确：

使用：

```text
domain rounding
```

不能随意：

```text
abs(delta) < 0.01
```

掩盖错误。

---

# 64. Capital Reservation Integrity

至少：

```text
RESERVED capital
must map to active/opening work

consumed reservation
must map to actual accepted/fill lifecycle

released reservation
must not still be counted frozen

UNKNOWN Order
must not have reservation silently released

sum active reservations
must reconcile with frozenCapital
```

---

# 65. Position Slot Integrity

active slot count：

```text
PENDING_ENTRY
OPEN
DEEP_HOLD
PENDING_EXIT
```

必须与 Portfolio activePositionCount 一致。

---

# 66. Risk Admission Reservation Integrity

至少：

```text
RESERVED risk reservation
→ active pending/open admission

PARTIALLY_CONSUMED
→ partial Fill lifecycle

CONSUMED
→ actual Fill usage

RELEASED
→ no longer counted reserved

UNKNOWN BUY Order
→ outstanding reservation retained

riskDay
→ correct UTC attribution
```

---

# 67. Daily Risk Counter Integrity

重算来源：

```text
authoritative Fill/accounting history
```

检查：

```text
DailyOpenNotionalConsumed
DailyOpenNotionalReserved
DailyOpenCount
```

---

# 68. Late Fill

必须可以导致：

```text
historical counter correction finding
```

但不是：

```text
rewrite Fill.executedAt
```

---

# 69. Equity HWM Integrity

至少：

```text
HWM >= historical READY equity values included by policy
HWM non-decreasing
HWM not raised by external unallocated exchange deposit
```

---

# 70. TradingIntent Integrity Rules

至少：

```text
BUY Decision → at most one OPEN_POSITION Intent
SELL Decision + position → at most one CLOSE_POSITION Intent
HOLD/SKIP/NO_ACTION → no TradingIntent
admitted Intent → admission evidence exists
rejected Intent → no ExecutionRequest created
```

---

# 71. ExecutionRequest Integrity

至少：

```text
one ExecutionRequest per admitted Intent
ExecutionRequest references Intent
one Order per ExecutionRequest
symbol/side/position association consistent
```

---

# 72. API Idempotency Integrity

至少：

```text
COMPLETED record
→ logical result/resource exists

same key fingerprint
→ one command result

UNKNOWN record
→ must not claim completed

expired/tombstoned key
→ no unsafe reuse

resourceRef
→ valid type/id
```

---

# 73. Job Integrity

至少：

```text
SUCCEEDED job
→ expected durable domain result exists where applicable

RUNNING job
→ valid lease/fencing token

expired lease
→ reclaim semantics consistent

DEAD_LETTER
→ terminal failure evidence retained

job idempotency key
→ no duplicate logical work
```

---

# 74. Important

`SUCCEEDED job`不意味着：

```text
business outcome success
```

如果 Job职责只是：

```text
trigger reconciliation
```

则 rule检查：

```text
trigger command/result exists
```

而不是强行要求 reconciliation CONSISTENT。

---

# 75. Audit Integrity

敏感 action至少：

```text
state change
→ audit record
```

例如：

```text
Live control change
Risk policy activation
Promotion approval
Kill switch
Re-arm
Config activation
Dependency exception
Repair approval/execution
```

---

# 76. Audit Missing

对于要求强审计的动作：

```text
HIGH/CRITICAL
```

具体 severity由 rule。

---

# 77. Audit Does Not Reconstruct Missing Business Fact

只能：

```text
evidence
```

不能当 Position/Order authority。

---

# 78. Retention Integrity

至少：

```text
retained authoritative row
must not reference purged required parent

legal/operational hold
must block governed purge

archive manifest
must match archived object hash/count

tombstone
must prevent privacy resurrection after restore

active Position/Order
must not depend on purged historical facts needed for recovery
```

---

# 79. Archive Rehydration

rehydrated data：

```text
must preserve identity/hash
```

不能创建新 economic identity。

---

# 80. Projection Integrity

例如：

```text
Redis cached Portfolio
SSE read projection
dashboard aggregate
```

与 PostgreSQL authority不一致：

```text
REBUILD_DERIVED_STATE
```

通常不是 financial corruption。

---

# 81. Projection Drift Severity

根据：

```text
age
scope
business impact
```

通常：

```text
WARNING
```

如果 UI错误显示 Live安全状态：

可升：

```text
HIGH
```

---

# 82. Redis Integrity

Redis内容可以直接：

```text
delete/rebuild
```

但必须通过：

```text
cache/projection rebuild use case
```

不是把 Redis反写 PostgreSQL。

---

# 83. Account / Reconciliation Integrity

12O不重复 10B 的 Exchange reconciliation。

它检查：

```text
reconciliation result
local state
managed coverage
recovery cursors
```

之间是否自洽。

---

# 84. Exchange Balance ≠ Position

Integrity rule永久禁止：

```text
exchange BTC balance == sum QSP positions
```

作为简单等式。

要使用 10B：

```text
managed required coverage
unallocated balance
locked amounts
```

语义。

---

# 85. Coverage Shortfall

属于：

```text
Account/Reconciliation finding
```

可能触发：

```text
CRITICAL
```

但不是 12O自行改 Portfolio。

---

# 86. External Activity

未归属 Exchange Order/Balance变化：

```text
finding
→ reconciliation/incident
```

不自动 adopt。

---

# 87. Market Integrity Rules

至少：

```text
(symbol, interval, openTime) unique
closed Kline strategy source only
fixed interval continuity where dataset requires
revision monotonic
accepted historical recovery bars not emitted as fresh Live edge
```

---

# 88. Live Market Gap

Market readiness由 03E负责。

12O可检查：

```text
readiness state consistent with known gap evidence
```

但不负责 backfill。

---

# 89. Signal / Evaluation Integrity

至少：

```text
evaluation key unique
same closed Kline not double-evaluated
Signal State monotonic by accepted event-time
first observation baseline has no edge
replay/run state isolated
```

---

# 90. Strategy Version Integrity

至少：

```text
Position.strategyVersionId resolvable
formal non-DRAFT StrategyVersion immutable
one Champion per Strategy
retired version with open Position still resolvable
```

---

# 91. Promotion Integrity

至少：

```text
Champion pointer/version state consistent
championRevision consistent
one active Champion
promotion evidence refs exist
human approval exists
promotion does not imply Live enabled
```

---

# 92. Research Integrity

主要检查：

```text
lineage
hashes
immutable run refs
evidence compatibility
```

不把研究 FAIL视为数据 corruption。

---

# 93. AI Artifact Integrity

至少：

```text
evidence refs exist
source hashes match
AI artifact cannot be production authority
DRAFT candidate lineage exists
```

---

# 94. Build/Release Integrity

12N / 12E integration：

```text
deployed artifact digest
= authorized Release digest
```

不一致可成为：

```text
CRITICAL integrity finding
```

---

# 95. Config Integrity

12G：

```text
active ConfigSnapshot hash
module observed config revisions
```

长期不一致：

```text
config drift finding
```

---

# 96. Clock Integrity

12M：

```text
ClockHealth snapshot fresh
```

是 readiness evidence，

但 clock offset本身不是数据 corruption。

---

# 97. Cross-Module Invariant Types

正式：

```text
FACT_REFERENCE
STATE_ALIGNMENT
QUANTITY_CONSERVATION
CAPITAL_CONSERVATION
PNL_RECONCILIATION
RESERVATION_ALIGNMENT
IDEMPOTENCY_ALIGNMENT
REVISION_ALIGNMENT
LINEAGE_ALIGNMENT
AUTHORITY_ALIGNMENT
```

---

# 98. Authority Alignment

用于确认：

```text
derived state
does not override source fact
```

例如：

```text
simulated fee
must not replace Live Fill fee
```

---

# 99. Financial Integrity Snapshot

```text
FinancialIntegritySnapshot
├── portfolioId
├── asOf
├── availableCapital
├── frozenCapital
├── positionCapital
├── costBasisCapital
├── realizedPnL
├── unrealizedPnL
├── equity
├── activePositionCount
├── reservationTotals
├── riskReservationTotals
├── positionAggregates
├── computedDeltas
└── snapshotHash
```

---

# 100. Financial Delta

每个公式保留：

```text
observed
expected
delta
```

---

# 101. Delta Is Not Auto Adjustment

---

# 102. Recompute Service

建议：

```java
public interface FinancialIntegrityCalculator {
    FinancialIntegritySnapshot calculate(FinancialIntegrityInput input);
}
```

必须：

```text
I/O-free
deterministic
BigDecimal
```

---

# 103. Fact Loading Separate

```text
IntegrityFactLoader
```

读取 source facts。

Calculator不查 DB。

---

# 104. Why

便于：

```text
unit/property tests
replay
determinism
```

---

# 105. Rule Evaluation Mode

```text
PURE
DATABASE_QUERY
CROSS_MODULE
EXTERNAL_AUTHORITY_REQUIRED
```

---

# 106. EXTERNAL_AUTHORITY_REQUIRED

例如：

```text
missing Exchange Fill
```

12O不能自己调用 Exchange并修。

可以：

```text
mark RECOVER_FROM_AUTHORITY
→ request Reconciliation
```

---

# 107. Scan Policy

```text
IntegrityScanPolicy
├── policyId
├── version
├── onlineRuleSet
├── startupRuleSet
├── deepRuleSet
├── productionAcceptanceRuleSet
├── maxConcurrentScans
├── maxRowsPerBatch
├── maxDuration
├── sourceFreshnessRules
└── policyHash
```

---

# 108. Policy Version

```text
DRAFT
ACTIVE
RETIRED
```

ACTIVE immutable。

---

# 109. Online Schedule

通过 12H：

```text
OPERATIONAL
```

低成本。

---

# 110. Deep Schedule

通过 12H：

```text
MAINTENANCE
```

---

# 111. Repair Verification

优先：

```text
RECOVERY/OPERATIONAL
```

按修复类型。

---

# 112. Scan Concurrency

同 scope deep scan：

```text
one active
```

避免重复重负载。

---

# 113. Scan Idempotency

同：

```text
ruleCatalogVersion
scope
source snapshot/fingerprint
```

重复 scan可复用结果，

但新的 source revision需要新 scan。

---

# 114. Source Freshness

如果：

```text
Account snapshot stale
Risk snapshot stale
```

相关 rule：

```text
INDETERMINATE
```

不是 FAIL，也不是 PASS。

---

# 115. Deep Scan Batching

使用：

```text
cursor
stable ordering
bounded fetch
```

---

# 116. No Giant Transaction

OFFLINE_DEEP不持有：

```text
hours-long single read transaction
```

---

# 117. Revision-Bounded Deep Scan

按：

```text
immutable/historical range
```

优先，

active volatile tail另行 targeted scan。

---

# 118. Repair Proposal

```text
IntegrityRepairProposal
├── proposalId
├── findingId
├── repairability
├── proposedActionType
├── targetModule
├── targetRefs
├── expectedPreconditions
├── evidenceRefs
├── expectedEffects
├── risks
├── rollbackOrRecovery
├── createdByActorSnapshotId
└── proposalHash
```

---

# 119. Proposal Creator

可：

```text
SYSTEM
HUMAN
AI research suggestion
```

但 AI只能：

```text
proposal draft / investigation suggestion
```

不能 approve/execute。

---

# 120. Repair Action Type

至少：

```text
REBUILD_PROJECTION
TRIGGER_RECONCILIATION
TRIGGER_ORDER_RECOVERY
RELEASE_STALE_RESERVATION
RECOMPUTE_DERIVED_PORTFOLIO_SNAPSHOT
REPLAY_DERIVED_COUNTER
REINDEX_READ_MODEL
MANUAL_DATA_INVESTIGATION
```

---

# 121. No Generic SQL Repair

永久禁止：

```text
UPDATE_ANY_ROW
DELETE_ORPHAN
FIX_BALANCE
```

这类 generic action。

---

# 122. Repair Plan

```text
IntegrityRepairPlan
├── planId
├── proposalId
├── findingIds
├── typedActions
├── preconditionSnapshot
├── expectedRevisionVector
├── requiresHumanApproval
├── approvedBy nullable
├── approvedAt nullable
├── planHash
└── status
```

---

# 123. Plan Status

```text
DRAFT
VALIDATED
APPROVED
EXECUTING
SUCCEEDED
FAILED
CANCELLED
STALE
```

---

# 124. Stale Plan

如果修复前：

```text
target revision changed
```

计划：

```text
STALE
```

不能继续执行旧假设。

---

# 125. Repair Preconditions

必须至少：

```text
finding still OPEN
source evidence still same
target revisions match
no conflicting recovery running
Live safety state considered
```

---

# 126. Repair Execution

```text
IntegrityRepairExecution
├── repairExecutionId
├── planId
├── status
├── startedAt
├── completedAt
├── actionResults
├── auditRef
├── verificationScanId nullable
└── executionHash
```

---

# 127. Repair Status

```text
RUNNING
SUCCEEDED
FAILED
INDETERMINATE
CANCELLED
```

---

# 128. SUCCEEDED

只表示：

```text
typed repair actions executed
```

最终 finding closure仍需：

```text
verification scan
```

---

# 129. Repair Must Be Idempotent

同 `planHash`重复执行：

```text
no duplicate economic effect
```

---

# 130. Repair External Side Effect

默认：

```text
no direct Exchange mutation
```

如果 action为：

```text
TRIGGER_RECONCILIATION
```

只是调用正式 recovery use case。

---

# 131. No Repair Place Order

永久禁止。

---

# 132. No Repair Cancel Order

除非未来专门由 10D emergency cancel plan明确治理；12O本身不做。

---

# 133. Derived-State Repair

例如：

```text
Portfolio read projection wrong
```

如果 Portfolio aggregate itself authoritative facts正确，

可以：

```text
rebuild projection
```

---

# 134. Authoritative Aggregate Drift

如果：

```text
Portfolio persisted aggregate
```

本身是 authoritative operational state且与 Fill/Position ledger不一致，

不能 generic overwrite。

必须走：

```text
portfolio domain-specific correction use case
```

并保留 correction audit。

---

# 135. Historical Correction

如果未来允许：

必须：

```text
append correction record
```

优先，

而不是修改旧 immutable Fill。

---

# 136. Repair Evidence

```text
IntegrityRepairEvidence
├── planHash
├── beforeSnapshotRef
├── actionResultRefs
├── afterSnapshotRef
├── verificationScanRef
├── actor
└── evidenceHash
```

---

# 137. Integrity Incident

HIGH/CRITICAL finding：

可创建/关联 12D Incident。

---

# 138. Critical Finding Examples

至少：

```text
duplicate economic Fill conflict
capital conservation failure
CLOSED Position with remaining quantity
UNKNOWN Order reservation released
deployed artifact digest mismatch
missing audit for Live re-arm
managed asset shortfall
one Strategy has multiple Champion states
```

---

# 139. Safety Integration

正式：

```text
Critical Integrity Finding
→ immediate local/open-entry guard
→ 12D Incident
→ 10D OperationalRestrictionCause
```

---

# 140. Restriction

默认：

```text
ENTRY_BLOCK
```

---

# 141. Escalate To Execution Halt

如果 integrity问题意味着：

```text
QSP cannot safely determine current Order/Position/Capital state
```

可以：

```text
EXECUTION_HALT
```

由 10D policy决定。

---

# 142. Risk-Reducing Exit

若可信 position/execution facts足够：

```text
may remain allowed
```

---

# 143. No Forced Liquidation

Integrity finding：

```text
never creates SELL
```

---

# 144. Immediate Guard

不能只等 async Incident consumer。

关键 finding在检测线程内：

```text
entry admission guard
```

立即生效。

---

# 145. Recovery

Finding不再出现：

```text
RECOVERED
```

但：

```text
restriction remains latched
```

直到 10D re-arm。

---

# 146. Startup Guard

启动时至少检查：

```text
active Order states
UNKNOWN/SUBMITTING/CANCEL_PENDING
active Position
capital reservations
risk reservations
Portfolio invariants
latest reconciliation
```

---

# 147. Startup Failure

Critical integrity unresolved：

```text
application may start
Live entry not ready
```

---

# 148. No Startup Auto Repair

---

# 149. Production Acceptance

10F增加：

```text
critical integrity scan PASS
no OPEN CRITICAL findings
no unverified repair
no stale financial integrity snapshot
no unresolved orphan reservation
```

---

# 150. Deployment

12E post-deploy：

```text
targeted integrity scan
```

---

# 151. Restore / DR

12C restore后：

```text
integrity scan
```

必须在：

```text
Live re-enable
```

之前。

---

# 152. Post-Restore Rules

至少：

```text
Order/Fill references
Position quantity
Portfolio capital
Risk reservations
Idempotency records
Job recovery state
Retention tombstones
Artifact/config identity
```

---

# 153. Archive Restore

rehydrated historical data：

需要：

```text
lineage/hash integrity scan
```

---

# 154. Integrity Snapshot

```text
OperationalIntegritySnapshot
├── snapshotId
├── scanId
├── scope
├── ruleCatalogVersion
├── sourceRevisionVector
├── totalRules
├── passRules
├── failedRules
├── indeterminateRules
├── openFindingsBySeverity
├── blocking
├── evaluatedAt
├── validUntil
└── snapshotHash
```

---

# 155. Snapshot Status

可派生：

```text
HEALTHY
DEGRADED
UNSAFE
INDETERMINATE
```

---

# 156. HEALTHY

required rules：

```text
PASS
```

且无 blocking findings。

---

# 157. DEGRADED

仅：

```text
non-blocking warnings
```

---

# 158. UNSAFE

存在 blocking high/critical。

---

# 159. INDETERMINATE

关键 rule未成功评估。

---

# 160. Snapshot Expiry

`validUntil`后：

```text
cannot be reused as current acceptance evidence
```

---

# 161. Frontend

新增：

```text
System / Data Integrity
```

---

# 162. Integrity Overview

展示：

```text
overall status
last scan
critical/high findings
financial integrity
order/fill integrity
position integrity
reservation integrity
audit integrity
projection drift
repair status
```

---

# 163. Finding Detail

必须区分：

```text
Observed Fact
Expected Invariant
Delta
Authority Source
Repairability
Safety Impact
Evidence
```

---

# 164. No “Fix Automatically” Button

---

# 165. Allowed Actions

根据 RBAC：

```text
Acknowledge
Run Targeted Scan
Create Repair Proposal
Approve Typed Repair Plan
Execute Approved Repair
Trigger Reconciliation
Trigger Order Recovery
```

---

# 166. Dangerous UI

不能提供：

```text
Edit Portfolio Balance
Edit Position Quantity
Mark Order FILLED
Create Missing Fill
Delete Duplicate Fill
```

---

# 167. Repair Preview

审批前显示：

```text
target refs
expected revisions
actions
expected effects
risks
planHash
```

---

# 168. Plan Hash Confirmation

高风险 repair：

```text
approve exact planHash
```

---

# 169. RBAC

向 12A 增加：

```text
INTEGRITY_READ
INTEGRITY_SCAN_RUN
INTEGRITY_REPAIR_PROPOSE
INTEGRITY_REPAIR_APPROVE
INTEGRITY_REPAIR_EXECUTE
INTEGRITY_FALSE_POSITIVE_REVIEW
```

---

# 170. Human-Only

生产至少：

```text
INTEGRITY_REPAIR_APPROVE
INTEGRITY_REPAIR_EXECUTE for financial authoritative repair
INTEGRITY_FALSE_POSITIVE_REVIEW
```

---

# 171. SYSTEM Actor

建议：

```text
SYSTEM_INTEGRITY_MONITOR
SYSTEM_INTEGRITY_SCANNER
```

可以：

```text
run scan
create finding
create safe projection rebuild proposal
request safety restriction
```

不能：

```text
approve financial repair
```

---

# 172. AI Boundary

AI可以：

```text
summarize findings
cluster recurring patterns
suggest likely root cause
draft repair proposal
suggest additional integrity rules
```

不能：

```text
mark finding resolved
mark false positive
approve repair
execute repair
change Portfolio
create Fill
enable Live
```

---

# 173. Public API

建议：

```text
GetOperationalIntegritySnapshotQuery
ListIntegrityScansQuery
GetIntegrityScanQuery
ListIntegrityFindingsQuery
GetIntegrityFindingQuery
ListIntegrityRulesQuery
RunTargetedIntegrityScanCommand
CreateIntegrityRepairProposalCommand
ValidateIntegrityRepairPlanCommand
ApproveIntegrityRepairPlanCommand
ExecuteIntegrityRepairPlanCommand
TriggerRepairVerificationScanCommand
AcknowledgeIntegrityFindingCommand
MarkIntegrityFindingFalsePositiveCommand
```

---

# 174. Idempotency

所有 mutating command：

```text
12I Idempotency-Key
```

按 endpoint policy。

---

# 175. Optimistic Concurrency

Repair approval/execute：

```text
expectedRevision
planHash
findingRevision
```

---

# 176. No Generic Integrity SQL API

禁止：

```text
POST /integrity/sql
POST /integrity/fix
```

---

# 177. Scheduler

12H建议 Job Type：

```text
INTEGRITY_ONLINE_SCAN
INTEGRITY_DEEP_SCAN
INTEGRITY_REPAIR_VERIFY
```

---

# 178. Queue Class

```text
ONLINE_SCAN → OPERATIONAL
DEEP_SCAN → MAINTENANCE
REPAIR_VERIFY → OPERATIONAL/RECOVERY
```

---

# 179. Job Retry

Read-only scan：

```text
bounded retry safe
```

Repair execution：

```text
domain action specific
```

不能 generic retry external side effects。

---

# 180. Scan Backpressure

如果 DB pressure：

```text
defer Deep Scan
```

---

# 181. Live-Critical Scan

只允许：

```text
small targeted checks
```

不能在 critical incident中启动全库扫描占资源。

---

# 182. Observability Metrics

建议：

```text
qsp_integrity_scans_total{type,result}
qsp_integrity_findings{severity,status,category}
qsp_integrity_rule_evaluations_total{category,result}
qsp_integrity_scan_duration_seconds{type}
qsp_integrity_repair_plans_total{status,type}
qsp_integrity_repairs_total{result,type}
qsp_integrity_snapshot{status}
qsp_integrity_indeterminate_rules{category}
```

---

# 183. Cardinality

禁止：

```text
findingId
orderId
positionId
ruleId if unbounded
```

作为高频 metric label。

rule category可用。

---

# 184. Alerts

至少：

```text
INTEGRITY_CRITICAL_FINDING
INTEGRITY_FINANCIAL_MISMATCH
INTEGRITY_ORDER_FILL_MISMATCH
INTEGRITY_POSITION_QUANTITY_MISMATCH
INTEGRITY_RESERVATION_ORPHAN
INTEGRITY_AUDIT_MISSING
INTEGRITY_SCAN_INDETERMINATE
INTEGRITY_DEEP_SCAN_STALE
INTEGRITY_REPAIR_FAILED
INTEGRITY_DEPLOYMENT_DIGEST_MISMATCH
```

---

# 185. Finding Alert Dedup

同 finding episode：

```text
deduplicate
```

避免 alert storm。

---

# 186. Incident Link

Finding可：

```text
incidentId
```

关联。

---

# 187. Persistence

建议：

```text
integrity_rule_catalog_metadata
integrity_scan
integrity_observation
integrity_finding
integrity_repair_proposal
integrity_repair_plan
integrity_repair_execution
integrity_snapshot
integrity_audit
```

---

# 188. Evidence Payload

大 evidence：

```text
structured JSON + refs
```

避免复制整张业务表。

---

# 189. No Business Fact Duplication

Integrity DB不保存第二份：

```text
Order
Fill
Position
Portfolio
```

作为 authority。

---

# 190. Finding Evidence

只保留：

```text
IDs
hashes
selected values
revision refs
```

---

# 191. Evidence Immutability

首次发现 evidence：

```text
immutable
```

后续 occurrence新增：

```text
new observation
```

---

# 192. Repair History

append-only。

---

# 193. Finding Status History

必须可审计。

---

# 194. Retention

12F：

```text
Integrity findings / repairs / audit
```

属于：

```text
GOVERNANCE / OPERATIONAL
```

Critical financial integrity evidence保留周期更长。

---

# 195. Financial Integrity Rule Examples

正式至少实现：

```text
FIN-001 CostBasisCapital Formula
FIN-002 Equity Formula
FIN-003 Portfolio Realized PnL Aggregate
FIN-004 Portfolio Unrealized PnL Aggregate
FIN-005 Frozen Capital vs Active Capital Reservations
FIN-006 Position Capital vs Remaining Cost Basis Aggregate
FIN-007 Active Position Count
FIN-008 Position Quantity Conservation
FIN-009 Partial Exit Cost Basis Conservation
FIN-010 CLOSED Position Zero Remaining Quantity
```

---

# 196. Trading Integrity Rule Examples

至少：

```text
TRD-001 TradingIntent unique per decision/position/action
TRD-002 Admitted Intent has ExecutionRequest
TRD-003 Rejected Intent has no ExecutionRequest
TRD-004 One Order per ExecutionRequest
TRD-005 Stable clientOrderId unique
TRD-006 Fill identity unique
TRD-007 Fill references existing Order
TRD-008 FILLED Order has authoritative Fill detail
TRD-009 UNKNOWN Order keeps reservations
TRD-010 Order terminal state non-regression
```

---

# 197. Risk Integrity Rules

至少：

```text
RSK-001 One ACTIVE RiskPolicy per Live Portfolio
RSK-002 RiskReservation maps to active trading lifecycle
RSK-003 UNKNOWN BUY retains risk reservation
RSK-004 Daily consumed notional matches Fill history
RSK-005 Daily reserved notional matches outstanding reservations
RSK-006 HWM monotonic
RSK-007 Risk Snapshot source revisions resolvable
RSK-008 Risk breach restriction linkage valid
```

---

# 198. Operational Governance Rules

至少：

```text
OPS-001 Live re-arm has Human audit
OPS-002 Kill Switch restriction cause lineage valid
OPS-003 Production artifact digest matches authorized release
OPS-004 Active ConfigSnapshot hash matches modules
OPS-005 Required clock health evidence fresh
OPS-006 Quality/SupplyChain evidence refs resolvable
```

---

# 199. API / Job Rules

至少：

```text
API-001 Completed idempotency record resolves
API-002 Same key has one request fingerprint
API-003 UNKNOWN idempotency record not reused
JOB-001 RUNNING job has valid lease/fence
JOB-002 SUCCEEDED job has expected domain result ref
JOB-003 Dead-letter retains final failure evidence
JOB-004 Idempotency key unique in job type/scope
```

---

# 200. Audit / Retention Rules

至少：

```text
AUD-001 Sensitive state change has audit
AUD-002 Audit actor snapshot resolvable
RET-001 Hold prevents purge
RET-002 Archive manifest hash/count valid
RET-003 Tombstone replay state valid
RET-004 Active authority does not depend on purged required record
```

---

# 201. Repair Matrix

正式：

| Finding Type | Default Repairability | Action |
|---|---|---|
| Redis/read projection drift | REBUILD_DERIVED_STATE | rebuild |
| Missing local Exchange Fill evidence | RECOVER_FROM_AUTHORITY | reconciliation/recovery |
| Orphan capital reservation with definitive rejected/cancelled lifecycle | DOMAIN_COMMAND_REPAIR | typed release command |
| UNKNOWN Order reservation | NOT_REPAIRABLE automatically | recovery first |
| Fill identity conflict | MANUAL_INVESTIGATION | no overwrite |
| Position quantity mismatch | MANUAL_INVESTIGATION / domain repair | no direct SQL |
| Portfolio aggregate mismatch | domain repair | recompute/correction use case |
| Missing audit | usually NOT_REPAIRABLE historically | incident/governance review |
| Deployed artifact digest mismatch | external deployment repair | redeploy approved artifact |
| Stale cache | REBUILD_DERIVED_STATE | rebuild |

---

# 202. Orphan Definition

必须语义化。

例如：

```text
CapitalReservation without active work
```

只有当所有相关 lifecycle都明确 terminal且无 ambiguity时才是 orphan。

---

# 203. UNKNOWN Is Not Orphan

Order：

```text
UNKNOWN
```

时 reservation仍然有合法 owner。

---

# 204. Stale Reservation Detector

必须检查：

```text
Order/Intent state
Recovery state
Reconciliation state
lease/job state if applicable
```

不能只看：

```text
age > 5m
```

---

# 205. Age Is Signal, Not Proof

---

# 206. Duplicate Economic Effect Detection

例如：

```text
same ExecutionRequest
→ >1 distinct Exchange Order
```

或：

```text
same Exchange Fill economic identity
→ applied twice
```

必须：

```text
CRITICAL
```

---

# 207. Duplicate Row ≠ Duplicate Effect

如果 duplicate inbound event被 idempotently ignored：

```text
PASS
```

---

# 208. Economic Effect Ledger

V1不要求新增 event ledger，

但 scan必须能通过现有：

```text
Order
Fill
Position
Reservation
Portfolio
```

重构关键 effect。

---

# 209. Invariant Determinism

Rule evaluator：

```text
same fact snapshot
→ same result
```

---

# 210. No Wall Clock In Pure Rule

纯 rule evaluator：

```text
QspClock not needed
```

如果需 freshness：

时间由：

```text
scan context
```

显式传入。

---

# 211. Integrity Evaluation Context

```text
IntegrityEvaluationContext
├── evaluatedAt
├── sourceRevisionVector
├── policyVersion
├── scope
└── executionMode
```

---

# 212. Repair Execution Context

```text
RepairExecutionContext
├── planHash
├── actor
├── expectedRevisionVector
├── correlationId
├── idempotencyKeyRef
└── startedAt
```

---

# 213. No Direct Repository Cross-Module

Integrity layer不能：

```text
portfolio internal repository
trading internal repository
```

直接访问。

---

# 214. Exception

仅在：

```text
infrastructure database consistency query
```

确有性能必要时，

必须通过：

```text
explicit approved read-only integrity projection
```

而不是绕 modular boundary随意 join private tables。

---

# 215. Recommended Integrity Read Model

可建立：

```text
integrity_* read views
```

或 public query DTO。

---

# 216. Database View

如果用：

```text
SQL VIEW
```

必须 Flyway versioned，

只读。

---

# 217. Materialized View

V1不默认。

如果未来使用：

需处理：

```text
refresh/freshness
```

---

# 218. Strongest Rule Source

优先：

```text
domain public API
```

对跨表高成本历史规则：

可使用：

```text
approved integrity query repository
```

---

# 219. No Generic Cross-Module SQL

---

# 220. Scan Isolation

ONLINE_LIGHT：

```text
short reads
```

OFFLINE_DEEP：

```text
streaming batches
```

---

# 221. Scan DB Workload Class

12J：

```text
ONLINE_LIGHT = OPERATIONAL
OFFLINE_DEEP = MAINTENANCE
```

---

# 222. Performance Budgets

12L可为：

```text
integrity online scan
deep scan throughput
```

定义性能场景。

---

# 223. Deep Scan Resume

长 scan支持：

```text
checkpoint cursor
```

---

# 224. Resume Key

必须：

```text
stable ordered key
```

不是 offset。

---

# 225. Deep Scan Restart

不丢已完成 evidence，

但最终 snapshot需确认：

```text
all required partitions/ranges completed
```

---

# 226. Partial Deep Scan

```text
INDETERMINATE
```

不能 PASS。

---

# 227. Cancellation

取消 deep scan：

```text
safe
```

不改变业务数据。

---

# 228. Repair Cancellation

只能在：

```text
between typed actions
```

或 action支持协作取消。

已经 committed action：

```text
not rolled back by pretending cancel
```

---

# 229. Multi-Step Repair

必须：

```text
action by action durable result
```

---

# 230. No Distributed Transaction

跨模块 repair：

```text
orchestrated
idempotent
audited
```

不追求 XA。

---

# 231. Repair Failure

进入：

```text
FAILED / INDETERMINATE
```

并再次 scan。

---

# 232. Partial Repair

必须明确：

```text
which actions committed
```

后续从 durable state继续。

---

# 233. No Blind Retry

尤其如果 action触发：

```text
reconciliation
external recovery
```

按对应模块语义。

---

# 234. Data Correction Policy

V1优先级：

```text
1. recover missing authoritative external facts
2. rebuild derived projections
3. use typed domain correction commands
4. manual investigation
```

最后才考虑未来：

```text
direct database surgery
```

---

# 235. Direct Database Surgery

V1不通过 QSP API提供。

如生产紧急 DBA 操作：

```text
Incident
ChangeRequest
backup
exact SQL review
Human approval
post-repair scan
audit
```

属于外部 emergency process。

---

# 236. No Hidden SQL Fix Script

repo中的 script若会修改 authoritative data：

必须：

```text
explicitly governed
```

不能普通 maintenance script随意运行。

---

# 237. Script Policy

V1默认：

```text
read-only diagnostics
```

写修复必须：

```text
typed application command preferred
```

---

# 238. False Positive Review

仅可用于：

```text
rule not applicable
known modeling exception
evidence proves finding incorrect
```

不能用于：

```text
不想处理
```

---

# 239. Rule Suppression

如果某 rule长期误报：

应：

```text
new rule version / scope predicate
```

而不是无限 false-positive。

---

# 240. Finding Suppression

V1不支持：

```text
ignore forever
```

---

# 241. Production Readiness

Live new entry前至少要求：

```text
latest critical integrity snapshot
not UNSAFE
not stale
```

具体 freshness：

```text
policy
```

---

# 242. Existing Orders

Integrity scan itself不能阻止：

```text
fact ingestion
Order recovery
Reconciliation
```

这些必须继续。

---

# 243. Existing Positions

继续允许：

```text
deterministic management
```

只要安全事实充分。

---

# 244. Financial Unknown

如果：

```text
Position quantity / capital state
```

无法可信确定，

可能升级：

```text
EXECUTION_HALT
```

---

# 245. Health Composition

System Status新增：

```text
DataIntegrity
```

状态：

```text
HEALTHY / DEGRADED / UNSAFE / INDETERMINATE
```

---

# 246. Health Is Separate

```text
DataIntegrity
≠ DatabaseHealth
≠ ReconciliationStatus
≠ LiveReadiness
```

但互相作为输入。

---

# 247. Production Acceptance Snapshot

10F加入：

```text
integritySnapshotId
integritySnapshotHash
integrityRuleCatalogVersion
```

---

# 248. Release Change

如果 migration影响 financial/trading schema：

Release Acceptance需要：

```text
post-migration targeted integrity scan
```

---

# 249. Migration Validation

12E/12J迁移后：

```text
schema check
+ data integrity check
```

不是只看 Flyway PASS。

---

# 250. Bulk Backfill

任何数据 backfill：

完成后：

```text
targeted integrity scan
```

---

# 251. Import

任何 historical import：

```text
referential/hash/range integrity scan
```

---

# 252. Audit Trail

Integrity治理动作至少记录：

```text
INTEGRITY_SCAN_STARTED
INTEGRITY_SCAN_COMPLETED
INTEGRITY_FINDING_OPENED
INTEGRITY_FINDING_ACKNOWLEDGED
INTEGRITY_REPAIR_PROPOSED
INTEGRITY_REPAIR_APPROVED
INTEGRITY_REPAIR_STARTED
INTEGRITY_REPAIR_COMPLETED
INTEGRITY_REPAIR_FAILED
INTEGRITY_FINDING_RECOVERED
INTEGRITY_FINDING_RESOLVED
INTEGRITY_FALSE_POSITIVE_MARKED
```

---

# 253. No Audit Rewrite

---

# 254. Evidence Hash

所有：

```text
scan
finding
repair plan
repair result
snapshot
```

都有：

```text
canonical SHA-256
```

---

# 255. Hash Purpose

用于：

```text
tamper evidence
plan confirmation
release acceptance binding
```

不是 cryptographic ledger。

---

# 256. No Blockchain Requirement

---

# 257. Frontend Warning Semantics

CRITICAL：

```text
red
```

INDETERMINATE：

```text
not green
```

WARNING：

```text
yellow
```

---

# 258. No “All Good” If Scan Stale

---

# 259. Finding Filters

按：

```text
severity
category
status
portfolio
symbol
rule
time
```

typed filter。

---

# 260. Finding Pagination

12I cursor pagination。

---

# 261. API Decimal

financial evidence：

```text
DecimalString
```

---

# 262. API Time

UTC Instant。

---

# 263. Repair API Security

所有 approve/execute：

```text
Idempotency-Key
expectedRevision
planHash
Human permission
audit
```

---

# 264. Repair Timeout

HTTP 202：

若长时间：

```text
RepairExecution ref
```

不能客户端超时后重建新 plan。

---

# 265. Repair Job

长 repair通过 12H durable Job。

---

# 266. Repair Job Type

例如：

```text
INTEGRITY_REPAIR_EXECUTE
```

必须：

```text
typed payload
planHash
expected revision
```

---

# 267. Generic Retry

Repair Job不能：

```text
generic retry external side effects
```

---

# 268. Projection Rebuild Retry

纯 derived rebuild：

可 bounded idempotent retry。

---

# 269. Reconciliation Trigger Retry

只重复：

```text
same reconciliation request identity
```

不重复下单。

---

# 270. Test Strategy

12K将 Integrity列为 Q0/Q1 交叉能力。

---

# 271. Q0 Integrity Tests

至少：

```text
capital conservation
Position quantity conservation
Fill duplicate effect
UNKNOWN reservation retention
Order/Fill linkage
Risk reservation
critical audit
artifact digest
```

---

# 272. Property Tests

至少：

```text
capital conservation over random Fill sequences
partial exit cost-basis conservation
position remaining quantity
reservation sum
idempotent duplicate facts
```

---

# 273. Concurrency Tests

至少：

```text
scan while Fill arrives
scan while Position closes
repair approval vs reconciliation
repair execute vs revision change
two repair executions same plan
```

---

# 274. Expected

关键：

```text
no stale repair
no duplicate repair
scan becomes INDETERMINATE if snapshot changed incompatibly
```

---

# 275. Fault Tests

至少：

```text
DB unavailable mid-scan
worker crash mid-deep-scan
worker crash mid-repair
audit write failure
reconciliation unavailable
projection rebuild failure
```

---

# 276. Crash Mid-Repair

已 committed action：

```text
must be discoverable
```

restart：

```text
resume/idempotently reconcile
```

---

# 277. No Economic Double Apply

---

# 278. Repair Verification Test

Repair action成功但 invariant仍 FAIL：

```text
finding not RESOLVED
```

---

# 279. False Positive Test

AI/SYSTEM：

```text
cannot mark
```

Human with evidence：

```text
can
```

---

# 280. Startup Guard Test

Critical finding：

```text
Live entry blocked
```

app仍可：

```text
start/read/reconcile
```

---

# 281. Recovery Re-arm Test

finding RECOVERED：

```text
Live not auto re-enabled
```

---

# 282. Deep Scan Load Isolation Test

大历史数据：

```text
Live/Recovery DB permits preserved
```

---

# 283. Redis Drift Test

Redis错误值：

```text
finding
→ rebuild Redis
→ PostgreSQL unchanged
```

---

# 284. Missing Fill Test

Order FILLED + no Fill：

```text
RECOVER_FROM_AUTHORITY
```

不 synthesize。

---

# 285. Fill Conflict Test

same identity + different content：

```text
CRITICAL
```

old Fill preserved。

---

# 286. CLOSED Dust Test

CLOSED + remaining > 0：

```text
FAIL
```

---

# 287. Valid Dust Test

OPEN/PENDING_EXIT with unsellable small remaining：

```text
not corruption
```

---

# 288. Unknown Order Reservation Test

UNKNOWN：

```text
capital and risk reservation retained
```

---

# 289. Daily Counter Test

late Fill：

```text
historical day recompute
```

---

# 290. HWM Test

monotonic。

---

# 291. Intent/ExecutionRequest Test

rejected intent：

```text
zero ExecutionRequest
```

---

# 292. API Idempotency Test

COMPLETED ref missing：

```text
finding
```

---

# 293. Job Test

SUCCEEDED job whose expected domain command missing：

```text
finding
```

---

# 294. Audit Test

Live re-arm no audit：

```text
CRITICAL/HIGH
```

---

# 295. Retention Test

hold + purge：

```text
purge blocked
```

---

# 296. Tombstone Restore Test

restore后：

```text
privacy deletion not resurrected
```

---

# 297. Artifact Digest Test

Release digest A, runtime digest B：

```text
CRITICAL finding
```

---

# 298. Config Drift Test

module revision mismatch：

```text
finding
```

---

# 299. Rule Determinism Test

same frozen facts：

```text
same observation hash/result
```

---

# 300. Scan Partial Test

one required source unavailable：

```text
INDETERMINATE
```

---

# 301. Scan Stale Test

source revision changes mid scan：

```text
not false PASS
```

---

# 302. Repair Plan Stale Test

expected revision changed：

```text
STALE
```

---

# 303. Repair Idempotency Test

same plan twice：

```text
one logical effect
```

---

# 304. No Generic SQL API Test

route absent。

---

# 305. No Edit-Balance UI Test

button/endpoint absent。

---

# 306. Architecture Tests

必须断言：

```text
integrity scanner cannot access Binance mutation gateway
integrity module cannot create Fill directly
integrity module cannot mutate Position/Portfolio repositories directly
integrity module cannot enable Live
integrity module cannot activate RiskPolicy
integrity module cannot promote Champion
integrity module cannot mark false positive via AI
repair execution must go through target module application API
Redis cannot be integrity authority
no generic SQL repair service/controller
```

---

# 307. PostgreSQL Testcontainers

覆盖：

```text
constraints
read-only scan
revision-bounded scans
financial aggregates
cursor deep scans
finding dedup
repair idempotency
plan stale conflict
crash recovery metadata
```

---

# 308. Performance Tests

12L至少：

```text
ONLINE_LIGHT scan latency
DEEP_SCAN throughput
deep scan resource isolation
finding explosion protection
```

---

# 309. Finding Explosion Protection

同 root issue：

```text
dedup
```

不能一小时生成百万条相同 finding。

---

# 310. Scan Result Size

摘要 bounded，

详细 observation分页/按需加载。

---

# 311. Evidence Size

大 diff：

```text
artifact ref/hash
```

而不是塞进 API/DB巨大 JSON。

---

# 312. Integrity Rule Review

新增 Q0 rule需：

```text
owner module review
test
severity
repairability
false-positive semantics
```

---

# 313. Rule Removal

不能直接删除历史语义。

Catalog新版本：

```text
retire rule
```

旧 scan仍可解释。

---

# 314. Rule Severity Change

新 policy/catalog version。

---

# 315. Rule Backfill

新增 rule后可：

```text
deep scan historical scope
```

不重写旧 scan结果。

---

# 316. Historical Findings

保留当时：

```text
rule version
source revisions
```

---

# 317. Integrity SLA

V1不单独定义 SLO，

但可通过 12D观察：

```text
time-to-detect
time-to-ack
time-to-recover
```

---

# 318. Detection Frequency

由：

```text
rule severity
cost
business volatility
```

决定。

---

# 319. Q0 Online Rules

必须：

```text
frequent/lightweight
```

或在相关 transition后 targeted check。

---

# 320. Transition-Triggered Check

例如：

```text
final Fill
→ post-commit Position/Portfolio invariant check
```

可作为：

```text
light guard
```

---

# 321. Guard ≠ Full Scan

---

# 322. Synchronous Guard

只用于：

```text
cheap critical invariant
```

不能让每个 Fill跑全 Portfolio历史。

---

# 323. Async Integrity Check

较重规则：

```text
after commit event
→ targeted scan
```

---

# 324. Event Loss

如果 integrity event丢失：

周期 scan仍作为：

```text
safety net
```

---

# 325. No Integrity Event As Authority

---

# 326. Operational Runbooks

Codex 必须生成：

```text
docs/runbooks/DATA-INTEGRITY-INCIDENT.md
docs/runbooks/FINANCIAL-INTEGRITY-MISMATCH.md
docs/runbooks/ORDER-FILL-INTEGRITY.md
docs/runbooks/ORPHAN-RESERVATION.md
docs/runbooks/INTEGRITY-REPAIR.md
docs/runbooks/POST-RESTORE-INTEGRITY.md
```

---

# 327. DATA-INTEGRITY-INCIDENT

至少：

```text
identify rule/finding/scope
confirm authority source
capture current revisions
stop unsafe new entry if needed
do not edit rows manually
trigger targeted scan
choose reconciliation/rebuild/domain repair/manual investigation
verify with re-scan
re-arm separately
```

---

# 328. FINANCIAL-INTEGRITY-MISMATCH

至少：

```text
freeze new entries
inspect Position/Fill/reservation/Portfolio facts
recompute with authoritative formulas
do not overwrite Fill
do not set balance manually
use domain correction plan
verify conservation
```

---

# 329. ORDER-FILL-INTEGRITY

至少：

```text
inspect Order state
clientOrderId
exchangeOrderId
Fill identities
UNKNOWN state
private stream/reconciliation evidence
never create synthetic Fill
never blindly resubmit order
```

---

# 330. ORPHAN-RESERVATION

至少：

```text
determine whether truly orphan
check UNKNOWN
check active reconciliation
check partial fill
check pending job
release only with definitive terminal evidence
```

---

# 331. INTEGRITY-REPAIR

至少：

```text
finding
proposal
typed repairability
plan
planHash
expected revisions
Human approval
idempotent execution
verification scan
audit
```

---

# 332. POST-RESTORE-INTEGRITY

至少：

```text
Order/Fill
Position
Portfolio
reservations
Risk
Jobs
Idempotency
Retention tombstones
artifact/config identity
Clock fresh
Reconciliation
Live remains disabled
```

---

# 333. Implementation Tasks

## Task 1 — Integrity Core Model

实现：

```text
IntegrityRuleCatalog
IntegrityRule
IntegrityScope
IntegrityScan
IntegrityObservation
IntegrityFinding
IntegritySnapshot
```

## Task 2 — Rule Framework

实现 typed evaluator，不做 arbitrary SQL DSL。

## Task 3 — Financial Calculators

实现：

```text
capital
PnL
Position quantity
reservation
```

纯函数。

## Task 4 — Trading Rules

Order/Fill/Intent/ExecutionRequest invariants。

## Task 5 — Risk Rules

RiskReservation/daily counter/HWM invariants。

## Task 6 — Operational Rules

Audit/Release/Config/Clock/Live linkage。

## Task 7 — Read Models

通过：

```text
module Public API
or approved read-only integrity query
```

加载 facts。

## Task 8 — Online Scanner

轻量 bounded。

## Task 9 — Deep Scanner

cursor/batch/resume。

## Task 10 — Finding Dedup/Episodes

实现 root-key dedup。

## Task 11 — Repair Governance

实现：

```text
Proposal
Plan
Approval
Execution
Verification
```

## Task 12 — Typed Repair Actions

至少支持：

```text
projection rebuild
trigger reconciliation
trigger order recovery
safe stale reservation release
derived snapshot recompute
```

## Task 13 — Live Safety Integration

Critical finding：

```text
entry guard
12D incident
10D restriction
```

## Task 14 — Startup Guard

Active trading state integrity scan。

## Task 15 — Production Acceptance

10F集成。

## Task 16 — Restore / Deployment

12C/12E post-operation scan。

## Task 17 — Scheduler

12H jobs。

## Task 18 — API

12I-compatible APIs。

## Task 19 — RBAC

扩展 12A。

## Task 20 — Frontend

Data Integrity UI。

## Task 21 — Persistence

Flyway + jOOQ。

## Task 22 — Observability

metrics/alerts。

## Task 23 — Runbooks

生成第 326 节文件。

## Task 24 — Tests

完成全部 test matrix。

---

# 334. Required Initial Rule Set

V1上线前至少实现以下阻断规则：

```text
FIN-001 CostBasisCapital Formula
FIN-002 Equity Formula
FIN-003 Realized PnL Aggregate
FIN-005 Frozen Capital vs Reservation
FIN-007 Active Position Count
FIN-008 Position Quantity Conservation
FIN-010 CLOSED Position Zero Remaining

TRD-002 Admitted Intent Has ExecutionRequest
TRD-003 Rejected Intent Has No ExecutionRequest
TRD-004 One Order Per ExecutionRequest
TRD-005 clientOrderId Unique
TRD-006 Fill Identity Unique
TRD-007 Fill References Order
TRD-008 FILLED Order Has Fill Detail
TRD-009 UNKNOWN Keeps Reservations

RSK-001 One Active Risk Policy
RSK-002 Risk Reservation Lifecycle
RSK-003 UNKNOWN Keeps Risk Reservation

OPS-001 Live Re-arm Audit Exists
OPS-003 Runtime Artifact Digest Matches Release
OPS-004 Config Revision Alignment

API-001 Completed Idempotency Record Resolves
JOB-001 Running Job Lease/Fence Valid
RET-001 Hold Prevents Purge
RET-003 Tombstone Restore State Valid
```

---

# 335. Production Blocking Rule Policy

每 rule必须声明：

```text
blocksNewEntry
blocksExecution
requiresIncident
requiresHumanReview
```

---

# 336. Example

`TRD-009 UNKNOWN Keeps Reservations`：

```text
blocksNewEntry = true
blocksExecution = false by default
requiresIncident = true
```

---

# 337. Example

`FIN-008 Position Quantity Conservation`：

如果无法确定实际可卖 quantity：

```text
blocksNewEntry = true
blocksExecution = policy-dependent
requiresIncident = true
```

---

# 338. Example

`PROJECTION cache mismatch`：

```text
blocksNewEntry = false
requiresIncident = false unless safety UI affected
```

---

# 339. No Severity Guess In Code

severity/impact：

```text
rule metadata/policy
```

---

# 340. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Integrity Model:
- rule catalog:
- scopes:
- scans:
- observations:
- findings:
- snapshots:

Rule Sets:
- financial:
- trading:
- risk:
- API idempotency:
- jobs:
- audit:
- retention:
- operational:

Fact Sources:
- Public APIs:
- integrity read models:
- source revisions:
- freshness:

Scanning:
- online light:
- targeted:
- deep:
- resume:
- startup:
- production acceptance:

Finding Governance:
- severity:
- statuses:
- dedup:
- episodes:
- false positives:

Repair:
- repairability:
- proposal:
- plan:
- planHash:
- preconditions:
- approval:
- execution:
- verification:
- idempotency:

Typed Repair Actions:
- projection rebuild:
- reconciliation:
- order recovery:
- stale reservation release:
- derived recompute:

Live Safety:
- entry guard:
- incident:
- 10D restriction:
- safe exits:
- no forced sell:
- no auto re-arm:

Persistence:
- ...

Frontend:
- ...

RBAC:
- ...

Observability:
- metrics:
- alerts:

Deployment / Restore:
- startup:
- migration:
- post-deploy:
- post-restore:
- production acceptance:

Runbooks:
- DATA-INTEGRITY-INCIDENT.md
- FINANCIAL-INTEGRITY-MISMATCH.md
- ORDER-FILL-INTEGRITY.md
- ORPHAN-RESERVATION.md
- INTEGRITY-REPAIR.md
- POST-RESTORE-INTEGRITY.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- generic SQL rule DSL
- automatic financial self-healing
- event-sourcing migration
- cross-region integrity service
- automatic DBA surgery
- blockchain/hash-chain ledger
- global serializable snapshot

TODO:
- ...

Blockers:
- ...
```

---

# 341. Acceptance Criteria

完成后必须满足：

1. Integrity Check ≠ Reconciliation。
2. Integrity Check ≠ Recovery。
3. Integrity Check ≠ Repair。
4. Repair ≠ Rewrite History。
5. DB constraint ≠ cross-module proof。
6. FK ≠ economic consistency。
7. row exists ≠ row correct。
8. aggregate ≠ source fact。
9. projection ≠ authority。
10. Redis ≠ integrity authority。
11. audit ≠ business fact。
12. finding ≠ confirmed corruption。
13. drift ≠ exchange mismatch。
14. missing observation ≠ missing economic fact。
15. duplicate row ≠ duplicate economic effect。
16. UNKNOWN ≠ corrupt。
17. INDETERMINATE ≠ healthy。
18. repair plan ≠ execution。
19. auto detection ≠ auto mutation。
20. recompute ≠ override。
21. backfill ≠ fabrication。
22. PostgreSQL remains authority。
23. scans read-only by default。
24. scanner cannot place/cancel Order。
25. scanner cannot create Fill。
26. scanner cannot close Position。
27. scanner cannot modify Portfolio capital。
28. scanner cannot release reservations。
29. scanner cannot mutate RiskPolicy。
30. scanner cannot enable Live。
31. scanner cannot change Champion。
32. repairs typed。
33. repairs idempotent。
34. repairs audited。
35. financial repair preserves source facts。
36. no invented Exchange facts。
37. missing external fact → recovery/reconciliation。
38. derived projection may rebuild。
39. immutable conflict not overwritten。
40. findings preserve evidence。
41. resolve requires re-scan。
42. unknown/indeterminate not PASS。
43. critical uncertainty blocks new entry。
44. recovery no auto re-arm。
45. scans bounded。
46. deep scan isolated from Live。
47. repair coordinated with recovery。
48. rules versioned。
49. same facts/rule deterministic。
50. result includes scope/as-of。
51. observed vs expected separated。
52. repair never bypasses module API。
53. integrity architecture完成。
54. rule catalog完成。
55. rule stable IDs完成。
56. categories完成。
57. severity完成。
58. finding statuses完成。
59. false-positive Human-only。
60. scope model完成。
61. scan types完成。
62. online/deep/startup/acceptance完成。
63. scan status完成。
64. revision vector完成。
65. snapshot consistency mode完成。
66. no fake global snapshot。
67. observation完成。
68. AI cannot define authoritative expected values。
69. finding dedup/episode完成。
70. repairability完成。
71. Order/Fill rules完成。
72. no synthetic Fill for missing details。
73. Fill conflict critical。
74. Order monotonicity完成。
75. Position rules完成。
76. quantity recomputation完成。
77. dust semantics正确。
78. CLOSED dust fails。
79. Portfolio formulas完成。
80. BigDecimal完成。
81. no arbitrary float tolerance。
82. capital reservation rules完成。
83. active slot rules完成。
84. Risk reservation rules完成。
85. daily counters from Fill history。
86. late Fill historical correction semantics正确。
87. HWM monotonic rule完成。
88. TradingIntent rules完成。
89. ExecutionRequest rules完成。
90. API idempotency rules完成。
91. Job rules完成。
92. job success ≠ business success语义正确。
93. Audit rules完成。
94. audit不当business authority。
95. Retention rules完成。
96. archive rehydrate identity完成。
97. Projection integrity完成。
98. Redis rebuild semantics完成。
99. Account/Reconciliation boundary正确。
100. Exchange balance≠Position。
101. coverage shortfall integration完成。
102. external activity不auto-adopt。
103. Market rules完成。
104. Signal/evaluation rules完成。
105. Strategy version rules完成。
106. Promotion rules完成。
107. Research lineage rules完成。
108. AI artifact authority boundary完成。
109. artifact digest integrity完成。
110. config drift完成。
111. cross-module invariant types完成。
112. FinancialIntegritySnapshot完成。
113. pure calculator完成。
114. fact loading分离。
115. evaluation modes完成。
116. external-authority rules不直接mutate。
117. ScanPolicy完成。
118. policy version immutable。
119. scheduler queue classes完成。
120. scan concurrency完成。
121. scan idempotency完成。
122. source freshness完成。
123. deep scan cursor/batch完成。
124. no giant read transaction。
125. RepairProposal完成。
126. repair action types完成。
127. no generic SQL repair。
128. RepairPlan完成。
129. plan status完成。
130. stale plan detection完成。
131. repair preconditions完成。
132. RepairExecution完成。
133. execution success仍需verify。
134. repair idempotency完成。
135. repair不直接Exchange mutation。
136. derived rebuild完成。
137. authoritative aggregate repair边界正确。
138. historical correction保留source facts。
139. RepairEvidence完成。
140. Incident integration完成。
141. critical examples覆盖。
142. safety restriction完成。
143. execution halt仅policy决定。
144. safe exits保留。
145. no forced liquidation。
146. immediate guard完成。
147. recovered not rearm。
148. startup guard完成。
149. no startup auto repair。
150. 10F integrity checks完成。
151. 12E post-deploy scan完成。
152. 12C post-restore scan完成。
153. archive rehydrate scan完成。
154. OperationalIntegritySnapshot完成。
155. status派生完成。
156. snapshot expiry完成。
157. frontend Data Integrity完成。
158. finding detail区分事实/期望/Delta。
159. no auto-fix button。
160. typed actions完成。
161. dangerous edit UI不存在。
162. repair preview/planHash完成。
163. RBAC完成。
164. financial repair Human-only。
165. SYSTEM actor边界完成。
166. AI边界完成。
167. API完成。
168. mutating API Idempotency-Key完成。
169. optimistic concurrency完成。
170. no generic integrity SQL API。
171. scheduler jobs完成。
172. safe retry semantics完成。
173. scan backpressure完成。
174. observability metrics完成。
175. metric cardinality完成。
176. alerts完成。
177. finding alert dedup完成。
178. persistence完成。
179. no business fact duplication。
180. evidence immutable。
181. repair history append-only。
182. status history audit完成。
183. retention integration完成。
184. initial financial rules完成。
185. initial trading rules完成。
186. initial risk rules完成。
187. operational governance rules完成。
188. API/job rules完成。
189. audit/retention rules完成。
190. repair matrix完成。
191. orphan semantics完成。
192. UNKNOWN not orphan。
193. stale reservation detector不只看age。
194. duplicate effect detection完成。
195. duplicate event ignored不算failure。
196. invariant determinism完成。
197. evaluation context完成。
198. repair context完成。
199. no cross-module private repo access。
200. approved read-only integrity view边界完成。
201. no generic cross-module SQL。
202. scan workload class完成。
203. 12L perf scenarios完成。
204. deep scan resume完成。
205. partial scan INDETERMINATE。
206. cancellation完成。
207. multi-step repair durable。
208. no XA requirement。
209. repair failure/partial semantics完成。
210. no blind retry。
211. correction priority完成。
212. no QSP direct DB surgery API。
213. no hidden write-fix script。
214. false-positive规则完成。
215. no permanent suppression。
216. Live readiness integrity freshness完成。
217. fact ingestion/recovery不被scan阻断。
218. financial unknown may execution-halt via policy。
219. DataIntegrity health完成。
220. health与DB/Reconciliation/Readiness分离。
221. acceptance snapshot integration完成。
222. migration targeted scan完成。
223. bulk backfill scan完成。
224. import scan完成。
225. audit action list完成。
226. hashes完成。
227. no blockchain requirement。
228. frontend warning semantics完成。
229. no stale all-good UI。
230. cursor pagination完成。
231. DecimalString/UTC API完成。
232. repair API security完成。
233. long repair 202/ref完成。
234. durable repair job完成。
235. derived retry safe。
236. reconciliation request identity safe。
237. Q0 integrity tests完成。
238. property tests完成。
239. concurrency tests完成。
240. stale scan/repair concurrency正确。
241. fault tests完成。
242. crash mid-repair durable。
243. no duplicate economic repair。
244. verification fail不resolve。
245. false-positive auth tests完成。
246. startup guard tests完成。
247. re-arm tests完成。
248. deep scan isolation test完成。
249. Redis drift test完成。
250. missing Fill test完成。
251. Fill conflict test完成。
252. CLOSED dust test完成。
253. valid dust test完成。
254. UNKNOWN reservation test完成。
255. daily counter test完成。
256. HWM test完成。
257. intent/request test完成。
258. idempotency integrity test完成。
259. job integrity test完成。
260. audit integrity test完成。
261. retention/tombstone tests完成。
262. artifact/config drift tests完成。
263. deterministic rule test完成。
264. partial/stale scan tests完成。
265. repair plan stale/idempotency tests完成。
266. no generic SQL API test完成。
267. no edit-balance UI test完成。
268. Architecture Tests完成。
269. PostgreSQL Testcontainers完成。
270. Performance tests完成。
271. finding explosion protection完成。
272. bounded evidence/results完成。
273. rule review/versioning完成。
274. runbooks全部生成。
275. initial blocking rule set完成。
276. rule impact metadata完成。
277. `mvn test`通过。
278. `mvn verify`通过。

---

# 342. Final Constraint

QSP Operational Integrity 必须始终遵循：

```text
Authoritative Facts
→ Versioned Integrity Rule
→ Read-Only Evaluation
→ Observed vs Expected
→ Finding
→ Safety Decision
→ Typed Repair Proposal
→ Human Review where required
→ Domain Repair / Recovery
→ Verification Scan
→ Resolution
```

财务一致性必须：

```text
Fill / Fee / Position / Reservation facts
→ deterministic recomputation
→ compare persisted aggregate
→ preserve delta evidence
```

缺失 Exchange 事实必须：

```text
Integrity Finding
→ Reconciliation / Order Recovery
→ import authoritative fact
```

而不是：

```text
Integrity Scanner
→ fabricate Fill
```

Critical Integrity 安全链：

```text
Critical Finding
→ block new risk immediately
→ Incident
→ 10D restriction
→ investigate/recover/repair
→ verification scan
→ finding RECOVERED
→ separate re-arm
```

绝不：

```text
integrity mismatch
→ UPDATE portfolio SET balance = ...
```

绝不：

```text
Order FILLED but Fill missing
→ synthesize Fill
```

绝不：

```text
UNKNOWN Order is old
→ release reservation
```

绝不：

```text
dust
→ force remainingQuantity = 0
```

绝不：

```text
Redis projection
→ overwrite PostgreSQL authority
```

绝不：

```text
finding recovered
→ auto Enable Live
```

绝不：

```text
repair action success
→ mark finding RESOLVED without re-scan
```

绝不：

```text
AI
→ approve/execute financial repair
```

绝不：

```text
deep scan
→ starve Live / Recovery
```

绝不：

```text
cross-module integrity
→ bypass module Public API and mutate private repositories
```

绝不：

```text
missing evidence
→ PASS
```

必须始终成立：

```text
IntegrityRuleCatalog
= versioned invariant authority

IntegrityScan
= bounded read-only evaluation execution

IntegrityObservation
= observed fact vs deterministic expectation

IntegrityFinding
= durable inconsistency evidence

OperationalIntegritySnapshot
= current scoped integrity health

Repairability
= what class of remediation is legally/technically allowed

RepairProposal
= proposed typed remediation, not execution

RepairPlan
= exact versioned action set with preconditions

RepairExecution
= audited idempotent application use case

RepairVerification
= proof that invariant is restored

Reconciliation / Recovery
= authority for missing Exchange facts

PostgreSQL
= authoritative operational state

Redis / read projections
= rebuildable derived state

10D
= Live operational restriction authority
```

只有当 QSP 能明确回答：

```text
为什么这个 finding 被判定为不一致？
Observed fact来自哪个 authoritative source？
Expected value是按哪个 versioned rule 算出来的？
这个 scan看到的 Portfolio、Risk、Order revisions分别是什么？
Order显示FILLED但没有Fill时为什么不能自己补一条？
UNKNOWN Order的reservation为什么不能因超时直接释放？
Position剩余数量能否由Entry/Exit Fill严格重算出来？
Portfolio的available/frozen/positionCapital是否守恒？
Risk daily counters是否能由Fill历史重算？
Redis和PostgreSQL不一致时应该修谁？
这个 finding 能 rebuild、reconcile、domain repair，还是只能人工调查？
repair plan绑定了哪些revision和planHash？
如果repair执行到一半进程崩溃，重启后如何知道哪些动作已提交？
为什么repair成功后还必须再scan一次？
如果Critical finding恢复，为什么Live不会自动重新打开？
```

QSP 才具备长期生产量化平台所需要的跨模块业务一致性验证、数据完整性治理与安全修复能力，而不是等财务数字对不上时再人工查数据库。
