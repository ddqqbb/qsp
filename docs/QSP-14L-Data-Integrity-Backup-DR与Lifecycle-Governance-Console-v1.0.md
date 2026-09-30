# QSP-14L Data Integrity / Backup / DR 与 Lifecycle Governance Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Data Integrity / Consistency Scan / Repair Governance / Backup / Restore / Disaster Recovery / Retention / Archive / Purge / Privacy Lifecycle  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/system/integrity`
> - `/system/integrity/findings/:findingId`
> - `/system/integrity/scans/:scanId`
> - `/system/backup`
> - `/system/backup/:backupManifestId`
> - `/system/restore`
> - `/system/restore/:restoreRunId`
> - `/system/disaster-recovery`
> - `/system/disaster-recovery/:drRunId`
> - `/governance/data-lifecycle`
> - `/governance/data-lifecycle/archives`
> - `/governance/data-lifecycle/purge`
> - `/governance/data-lifecycle/privacy`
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
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md`
> - `QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14D-Trading-Operations与Order-Position-Workbench-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14K-Identity-Security与Audit-Governance-Console-v1.0.md`

---

# 1. Objective

QSP 的数据治理必须同时面对四类完全不同的问题：

```text
当前数据库里的事实是否一致？
备份是否存在且可验证？
发生灾难后能否恢复到可信状态？
历史数据应当保留、归档、匿名化还是删除？
```

如果把这些都放进一个“Data Management”页面，并提供：

```text
Repair
Restore
Delete
```

三个通用按钮，会立即破坏生产安全边界。

本规格必须让 Operator 明确回答：

```text
当前有哪些Integrity Finding？
某个Finding是事实冲突、派生数据错误，还是外部事实缺失？
这个Finding能不能Repair？
Repair会不会伪造Order/Fill？
Portfolio差异应当重新计算还是直接改余额？
这个Finding恢复以后，为什么Restriction仍可能没有释放？

最新Backup是什么？
BackupManifest是否完整？
Hash是否验证？
备份是否离开主机保存？
备份是否加密？
RPO/RTO是什么？
有没有实际Restore Drill证据？

Database Restore完成以后，为什么Live仍然必须Disabled？
Redis为什么要重建而不是恢复成authority？
Restore以后是否重新对账Exchange Order / Fill / Balance？
如果Exchange存在数据库回滚期间产生的“孤儿事实”怎么办？
clientOrderId会不会因为数据库回滚而碰撞？

某类数据保留多久？
Archive是否已经验证？
Legal/Operational Hold是否阻止Purge？
Purge是不是已经产生Lifecycle Journal？
Restore旧Backup以后，已经删除的数据会不会“复活”？
Privacy动作到底是PURGE、ANONYMIZE还是DE-IDENTIFY？
金融事实是否允许被匿名化到破坏经济审计？
```

因此 14L 正式建立三条彼此独立但互相关联的治理链。

Data Integrity：

```text
Integrity Rule
→ Scan
→ Finding
→ Classification
→ Restriction / Incident if required
→ Recovery or Typed Repair Plan
→ Execute
→ Verification Scan
→ Finding Recovery
→ Separate Restriction Release
→ Separate Live Re-arm
```

Backup / DR：

```text
Backup Policy
→ Backup Run
→ Backup Manifest
→ Hash / Encryption Verification
→ Off-Primary Retention
→ Restore Drill
→ Recovery Mode
→ Database Restore
→ Redis Rebuild
→ Trading Reality Reconciliation
→ PostRestoreExecutionBarrier
→ Human Cutover
→ Fresh Production Readiness
→ Separate Go-Live
```

Lifecycle：

```text
Data Inventory
→ Classification
→ Retention Policy
→ Archive
→ Archive Verification
→ Hold Check
→ Purge / Anonymize / De-identify
→ Lifecycle Journal
→ Restore Replay
```

核心原则：

> **Data Console 必须区分“检测事实、恢复事实、修复派生状态、灾备恢复、生命周期处置”。任何动作都不能因为 UI 方便而伪造交易事实、跳过验证、绕过 Human 治理或自动恢复 Live。**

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

Reconciliation
≠ Repair

Recovery
≠ Repair

Repair
≠ Direct SQL Mutation

Finding
≠ Incident

Finding RECOVERED
≠ Incident RESOLVED

Finding RECOVERED
≠ Restriction CLEARED

Restriction CLEARED
≠ Guard ARMED

Guard ARMED
≠ Live ENABLED

Backup
≠ Archive

Backup
≠ Retention

Backup
≠ Restore

Backup Completed
≠ Backup Verified

Backup Verified
≠ Restore Verified

Restore
≠ Disaster Recovery Complete

Database Restore
≠ Trading Reality Restored

Database Restore
≠ Live Ready

Database Restore
≠ Live Enabled

Redis Restore
≠ Required

Redis Cache
≠ Source Of Truth

RPO
≠ RTO

RPO Met
≠ RTO Met

Restore Point
≠ Current Exchange Reality

Database State
≠ Exchange State

Exchange Observation
≠ QSP Position

Exchange Balance
≠ QSP Position

External Orphan Fact
≠ QSP-Created Trade

Archive
≠ Delete

Archive
≠ Purge

Purge
≠ Archive

Purge
≠ Anonymize

Anonymize
≠ De-identify

Retention Expired
≠ Immediate Delete

Retention Policy
≠ Backup Policy

Legal Hold
≠ Retention Extension

Hold Release
≠ Automatic Purge

Privacy Request
≠ Blind Delete

Financial Record
≠ Disposable User Metadata

Audit De-identification
≠ Audit Deletion

Lifecycle Journal
≠ Audit Log

Restore Replay
≠ Restore Snapshot Alone

Restore
≠ Re-enable Live
```

---

# 3. Core Integrity Invariants

必须永久成立：

```text
integrity scanner
must never synthesize authoritative Order facts

integrity scanner
must never synthesize authoritative Fill facts

integrity scanner
must never invent Exchange observations

integrity scanner
must not directly mutate financial balances

integrity scanner
must not silently repair discrepancies

repair executor
must use typed RepairPlan

repair executor
must be limited to declared repairability

financial repair
must prefer deterministic recomputation from authoritative facts

portfolio correction
must not be implemented as arbitrary balance adjustment

position repair
must preserve Fill / Order / StrategyVersion lineage

reservation repair
must preserve capital conservation

repair
must preserve immutable Fill evidence

repair
must preserve immutable Audit evidence

critical finding
may automatically tighten safety restriction

automatic safety
must never automatically relax restriction

verification
must run after repair/recovery

finding recovery
must require verification evidence

finding recovery
must not auto-enable Live

frontend
must never classify repairability itself

frontend
must never generate ad-hoc SQL repair

frontend
must never expose force-fix button

frontend
must never mark Finding recovered based on UI state only
```

---

# 4. Core Backup / DR Invariants

必须永久成立：

```text
PostgreSQL
is source of truth

Redis
is rebuildable

backup
must have immutable manifest

backup
must include cryptographic hashes

backup
must be encrypted

backup
must be retained off-primary

backup verification
must be recorded

restore drill
must use exact backup identity

restore
must enter RECOVERY_MODE

restore
must keep LiveTradingControl DISABLED

restore
must keep ProductionSideEffectGuard DISARMED

restore
must not auto-place orders

restore
must not auto-cancel all exchange orders

restore
must not force-liquidate positions

restore
must rebuild Redis from authoritative state

restore
must reconcile market data

restore
must reconcile exchange balances

restore
must reconcile orders

restore
must reconcile fills

restore
must reconcile positions

restore
must reconcile portfolio capital

restore
must reconcile governance state

restore
must replay lifecycle tombstones/journal

restore
must detect external orphan facts

external orphan facts
must remain explicit

database rollback
must not cause clientOrderId collision

PostRestoreExecutionBarrier
must remain active until formal cutover

Human cutover
must be explicit

DR completion
must not enable Live

fresh Production Readiness
must be required after DR

fresh Go-Live governance
must be required after DR
```

---

# 5. Core Lifecycle Invariants

必须永久成立：

```text
every governed data class
must have inventory/classification

retention policy
must be versioned

archive bundle
must be immutable

archive bundle
must be hash-verified

purge
must require verified archive when policy requires

purge
must be bounded

purge
must be resumable/idempotent where applicable

purge
must honor active holds

purge
must not delete protected financial facts contrary to policy

privacy action
must be asset-specific

audit history
must not be blindly deleted

audit privacy treatment
should use de-identification overlay where required

lifecycle mutation
must append lifecycle journal/tombstone

restore
must replay lifecycle journal

old backup restore
must not resurrect previously purged personal data

hold
must block purge

hold release
must not trigger unreviewed bulk deletion

frontend
must not provide arbitrary DELETE by table

frontend
must not provide retention override without policy

frontend
must not infer archive completeness

frontend
must not execute purge without typed plan

frontend
must not allow destructive production purge without Human approval
```

---

# 6. Scope

本规格定义：

```text
Integrity Overview
Integrity Rule Catalog
Online Scan
Deep Scan
Integrity Finding List / Detail
Repairability
Typed Repair Plan
Verification Scan
Integrity Incident / Restriction Relations

Backup Policy
Backup Runs
Backup Manifest
Verification
Restore Drill
Restore Run
Recovery Mode
Post-Restore Reconciliation
PostRestoreExecutionBarrier
DR Run
Cutover
RPO / RTO Evidence

Data Inventory
Classification
Retention Policy
Archive Runs / Bundles
Hold Governance
Purge Plan
Anonymization / De-identification
Privacy Actions
Lifecycle Journal
Restore-Replay Protection

Permissions
REST / SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 7. Non-Goals

V1 不实现：

```text
generic SQL repair console
generic database browser
table-row editor
direct balance editor
direct Position status editor
manual Fill creation
manual Order creation
one-click "fix all integrity"
automatic production data repair without typed plan
automatic Live enable after restore
automatic DR cutover
automatic delete-all old data
generic filesystem backup browser
generic S3 console
arbitrary backup destination editor
browser encryption key reveal
browser database restore shell
generic GDPR workflow engine
cross-border data residency engine
full records-management suite
```

---

# 8. Routes

正式：

```text
/system/integrity
/system/integrity/findings/:findingId
/system/integrity/scans/:scanId

/system/backup
/system/backup/:backupManifestId

/system/restore
/system/restore/:restoreRunId

/system/disaster-recovery
/system/disaster-recovery/:drRunId

/governance/data-lifecycle
/governance/data-lifecycle/archives
/governance/data-lifecycle/purge
/governance/data-lifecycle/privacy
```

---

# 9. Route Names

建议：

```text
system.integrity
system.integrityFinding
system.integrityScan
system.backup
system.backupDetail
system.restore
system.restoreDetail
system.disasterRecovery
system.disasterRecoveryDetail
governance.dataLifecycle
governance.archives
governance.purge
governance.privacy
```

---

# 10. Permissions

复用 canonical catalog：

```text
INTEGRITY_READ
INTEGRITY_SCAN_RUN
INTEGRITY_REPAIR_PLAN_CREATE
INTEGRITY_REPAIR_APPROVE
INTEGRITY_REPAIR_EXECUTE

BACKUP_READ
BACKUP_RUN
BACKUP_VERIFY
RESTORE_READ
RESTORE_EXECUTE
DR_READ
DR_EXECUTE
DR_CUTOVER_APPROVE

DATA_LIFECYCLE_READ
ARCHIVE_RUN
HOLD_MANAGE
PURGE_PLAN_CREATE
PURGE_APPROVE
PURGE_EXECUTE
PRIVACY_ACTION_READ
PRIVACY_ACTION_APPROVE
```

实际名称以 12A / 12C / 12F / 12O 为准。

---

# 11. No Generic Data Admin Wildcard

禁止：

```text
DATA_ADMIN_ALL
DB_SUPERUSER_UI
FORCE_REPAIR
FORCE_DELETE
FORCE_RESTORE
```

---

# 12. `/system/integrity`

职责：

```text
current integrity posture + findings + scans
```

---

# 13. Integrity Overview Sections

至少：

```text
Current Integrity State
Critical Findings
Open Findings By Domain
Recent Online Scans
Recent Deep Scans
Repair / Recovery In Progress
Restriction / Incident Relations
Last Verified Clean Point
Rule Catalog Coverage
```

---

# 14. Integrity State

建议：

```text
HEALTHY
DEGRADED
CRITICAL
UNKNOWN
STALE
```

authority在 backend。

---

# 15. No Aggregate Score

禁止：

```text
Integrity Score 96/100
```

因为单个 critical financial inconsistency不能被平均数掩盖。

---

# 16. Integrity Rule Catalog

每条：

```text
IntegrityRuleView
├── ruleCode
├── domain
├── description
├── severityPolicy
├── scanModes
├── repairability
├── sourceOfTruth
├── affectedEntities
├── version
└── ruleHash
```

---

# 17. Domain Categories

至少：

```text
ORDER
FILL
POSITION
PORTFOLIO
CAPITAL_RESERVATION
RISK
JOB
API_IDEMPOTENCY
MARKET
GOVERNANCE
LIFECYCLE
```

---

# 18. Scan Modes

正式：

```text
ONLINE
DEEP
```

---

# 19. Online Scan

目标：

```text
frequent
bounded
low operational impact
```

---

# 20. Deep Scan

目标：

```text
broader
slower
historical
maintenance/research capacity-aware
```

---

# 21. Scan ≠ Repair

启动 Scan：

```text
read-only verification
```

---

# 22. Integrity Scan Model

```text
IntegrityScanView
├── scanId
├── scanMode
├── state
├── ruleSetVersion
├── scope
├── startedAt
├── completedAt nullable
├── findingCount
├── criticalCount
├── scannedEntityCount
├── initiatedBy
├── jobRef
└── scanHash
```

---

# 23. Scan State

至少：

```text
QUEUED
RUNNING
COMPLETED
FAILED
CANCELLED
INDETERMINATE
```

---

# 24. Scan Scope

必须 bounded：

```text
domain
entity type
time range
subject IDs
```

---

# 25. No Full DB Scan By Default

Deep scan仍需要：

```text
bounded plan
capacity admission
```

---

# 26. Finding Model

```text
IntegrityFindingView
├── findingId
├── ruleCode
├── domain
├── severity
├── state
├── repairability
├── subjectRefs
├── expectedEvidence
├── observedEvidence
├── detectedAt
├── lastVerifiedAt nullable
├── incidentRef nullable
├── restrictionRef nullable
├── repairPlanRef nullable
├── recoveryRef nullable
└── findingHash
```

---

# 27. Finding State

至少：

```text
OPEN
INVESTIGATING
RECOVERY_IN_PROGRESS
REPAIR_PLANNED
REPAIR_IN_PROGRESS
VERIFICATION_REQUIRED
RECOVERED
ACCEPTED_EXCEPTION
INDETERMINATE
```

---

# 28. Severity

建议：

```text
INFO
WARNING
HIGH
CRITICAL
```

backend authority。

---

# 29. Repairability

正式：

```text
NOT_REPAIRABLE
RECOVERABLE_FROM_AUTHORITY
DETERMINISTIC_RECOMPUTE
TYPED_REPAIR_ALLOWED
HUMAN_INVESTIGATION_REQUIRED
UNKNOWN
```

---

# 30. NOT_REPAIRABLE

表示：

```text
system must recover authoritative fact elsewhere or escalate
```

不是：

```text
ignore
```

---

# 31. Order / Fill Findings

例如：

```text
missing local Fill
```

scanner不能：

```text
invent Fill
```

必须走：

```text
Exchange recovery/reconciliation
```

---

# 32. Portfolio Finding

如果：

```text
portfolio total inconsistent with immutable Fill / Position facts
```

允许：

```text
deterministic recompute
```

禁止：

```text
set availableCapital = expected number
```

---

# 33. Position Finding

Position数量/成本：

必须：

```text
derive from authoritative Fill/position lineage
```

---

# 34. Reservation Finding

必须保留：

```text
available + frozen + positionCapital conservation
```

---

# 35. Idempotency Finding

例如：

```text
duplicate economic effect
```

可能是：

```text
CRITICAL
```

且不能通过删除重复记录掩盖事实。

---

# 36. Job Finding

例如：

```text
durable work missing
```

可以由：

```text
DurableWorkReconciler
```

恢复。

---

# 37. Finding Detail

Sections：

```text
Identity
Rule
Severity
State
Subject
Expected Evidence
Observed Evidence
Source Of Truth
Repairability
Incident
Restriction
Recovery
Repair Plan
Verification History
Audit
```

---

# 38. Evidence

必须：

```text
typed
redacted
source-referenced
```

---

# 39. No Raw SQL Evidence Dump

---

# 40. Critical Finding

backend可：

```text
request ENTRY_BLOCK / stronger restriction
open Incident
```

---

# 41. Automatic Safety

必须始终：

```text
tighten only
```

---

# 42. Finding Recovered

只表示：

```text
verification says the integrity rule is currently satisfied
```

---

# 43. Recovered ≠ Restriction Cleared

固定 banner：

```text
Integrity recovery does not automatically clear operational restrictions or re-enable Live.
```

---

# 44. Repair Plan

```text
IntegrityRepairPlanView
├── repairPlanId
├── findingIds
├── repairType
├── sourceOfTruthRefs
├── operations
├── preconditions
├── expectedEffects
├── verificationPlan
├── riskClass
├── state
├── planHash
└── createdAt
```

---

# 45. Repair Types

至少：

```text
DETERMINISTIC_RECOMPUTE
REBUILD_DERIVED_STATE
REQUEUE_MISSING_DURABLE_WORK
RELINK_EXISTING_AUTHORITY
APPLY_TYPED_CORRECTION
```

---

# 46. Forbidden Repair Types

禁止：

```text
CREATE_FAKE_FILL
CREATE_FAKE_ORDER
SET_BALANCE_ARBITRARY
DELETE_DUPLICATE_TO_HIDE
SET_POSITION_CLOSED_FORCE
RUN_SQL
```

---

# 47. Repair Plan Creation

只允许从：

```text
backend supported RepairTemplate
```

生成。

---

# 48. No Free-Form Repair Script

---

# 49. Repair Approval

Production financial repair：

```text
Human-only
```

---

# 50. Repair Execution

必须：

```text
typed
idempotent where possible
revision-bound
audited
```

---

# 51. Verification

任何 repair后：

```text
Verification Scan required
```

---

# 52. Repair Success

不是：

```text
command returned 200
```

而是：

```text
repair execution completed
+ verification PASS
```

---

# 53. Accepted Exception

只允许：

```text
known non-critical non-repairable finding
with owner/reason/expiry
```

---

# 54. Critical Financial Finding

默认：

```text
non-waivable
```

以 12O正式规则。

---

# 55. `/system/backup`

职责：

```text
backup posture + manifests + verification
```

---

# 56. Backup Policy

```text
BackupPolicyView
├── policyVersion
├── schedule
├── backupTypes
├── retention
├── encryptionPolicy
├── offPrimaryPolicy
├── verificationPolicy
├── rpoTarget
├── restoreDrillPolicy
└── policyHash
```

---

# 57. Backup Types

至少：

```text
FULL
INCREMENTAL
WAL / PITR SUPPORT
```

按 12C正式实现。

---

# 58. Backup Run

```text
BackupRunView
├── backupRunId
├── backupType
├── state
├── startedAt
├── completedAt nullable
├── sourceDatabaseIdentity
├── sourceSchemaVersion
├── sourceReleaseRef
├── sourceConfigRevision
├── manifestRef nullable
├── sizeBytes nullable
├── storageLocationClass
├── encryptionState
├── verificationState
└── jobRef
```

---

# 59. Backup State

```text
QUEUED
RUNNING
COMPLETED
FAILED
CANCELLED
INDETERMINATE
```

---

# 60. Completed ≠ Verified

---

# 61. Backup Manifest

```text
BackupManifestView
├── backupManifestId
├── backupRunId
├── backupType
├── createdAt
├── sourceDatabaseIdentity
├── databaseVersion
├── schemaVersion
├── releaseRef
├── configRevision
├── files
├── checksums
├── encryption
├── storageClass
├── lifecycleJournalCheckpoint
├── manifestHash
└── verificationState
```

---

# 62. Manifest Is Immutable

---

# 63. Backup File Metadata

只显示：

```text
logical name
size
hash
storage class
```

不显示：

```text
storage credential
encryption key
```

---

# 64. Encryption

状态：

```text
ENCRYPTED
FAILED
UNKNOWN
```

---

# 65. Off-Primary

必须显示：

```text
PRIMARY_ONLY
OFF_PRIMARY_VERIFIED
OFF_PRIMARY_PENDING
UNKNOWN
```

---

# 66. Production Backup

应达到：

```text
OFF_PRIMARY_VERIFIED
```

按 policy。

---

# 67. Verification State

```text
VERIFIED
FAILED
NOT_VERIFIED
INDETERMINATE
```

---

# 68. Backup Posture

至少显示：

```text
last completed
last verified
last off-primary verified
RPO age
last restore drill
next scheduled backup
```

---

# 69. RPO

```text
maximum acceptable data loss window
```

---

# 70. RTO

```text
target recovery time
```

---

# 71. No Frontend RPO/RTO Guess

backend computes policy compliance。

---

# 72. Backup Run Action

如果允许 manual：

```text
Request Backup
```

---

# 73. Backup Request

必须 typed：

```text
backupType
reason
policyRef
```

---

# 74. No Arbitrary Destination

---

# 75. Backup Job

queue：

```text
MAINTENANCE / BACKUP
```

按 12H。

---

# 76. Backup Must Not Starve Live

---

# 77. Restore Drill

Backup detail显示：

```text
restore drill history
```

---

# 78. Restore Drill ≠ Production Restore

---

# 79. Drill Environment

必须：

```text
isolated
non-production
production guard
```

---

# 80. Drill Success

证明：

```text
backup can be restored under tested procedure
```

不证明：

```text
current production DR will meet RTO in every scenario
```

---

# 81. `/system/restore`

职责：

```text
restore run governance / evidence
```

---

# 82. Restore Run Model

```text
RestoreRunView
├── restoreRunId
├── restoreType
├── backupManifestId
├── targetEnvironment
├── state
├── recoveryMode
├── startedAt
├── completedAt nullable
├── restoredSchemaVersion nullable
├── restoredReleaseRef nullable
├── redisRebuildState
├── reconciliationState
├── lifecycleReplayState
├── postRestoreBarrierState
├── cutoverState
└── restoreHash
```

---

# 83. Restore Types

```text
DRILL
PRODUCTION_RECOVERY
POINT_IN_TIME_RECOVERY
```

---

# 84. Restore State

至少：

```text
PLANNED
PRECHECKING
RESTORING
DATABASE_RESTORED
REBUILDING
RECONCILING
VERIFICATION_REQUIRED
READY_FOR_CUTOVER
CUTOVER_APPROVED
COMPLETED
FAILED
INDETERMINATE
```

---

# 85. Database Restored Is Intermediate

不能显示成：

```text
Success
```

最终 Success。

---

# 86. RECOVERY_MODE

Production restore期间：

```text
RECOVERY_MODE = true
```

---

# 87. Recovery Mode Effects

至少：

```text
new Live risk-increasing execution blocked
LiveTradingControl disabled
Guard disarmed
background jobs selectively controlled
recovery/reconciliation jobs allowed
```

按 12C正式规则。

---

# 88. PostRestoreExecutionBarrier

必须单独显示：

```text
ACTIVE
READY_FOR_RELEASE
RELEASED
```

或正式状态。

---

# 89. Barrier Blocks

至少：

```text
new production side effects
```

直到：

```text
formal Human cutover
```

---

# 90. Database Restore Sequence

正式 UI stepper：

```text
Precheck
→ Live disabled confirmation
→ Guard disarmed confirmation
→ Backup identity verification
→ Restore database
→ Validate schema
→ Replay lifecycle journal/tombstones
→ Rebuild Redis
→ Rebuild caches/projections
→ Reconcile Market
→ Reconcile Account
→ Reconcile Orders
→ Reconcile Fills
→ Reconcile Positions
→ Recompute Portfolio
→ Verify Governance state
→ Integrity Scan
→ Resolve orphan facts
→ PostRestore barrier verification
→ Human cutover
→ Fresh readiness review
```

---

# 91. No Stepper Click Mutation

Stepper仅：

```text
projection
```

---

# 92. Redis Rebuild

必须：

```text
from PostgreSQL / authoritative facts
```

---

# 93. No Restore Redis Snapshot As Authority

如果 Redis快照用于加速：

仍必须：

```text
invalidate/rebuild/verify
```

---

# 94. Market Reconciliation

恢复后：

```text
historical Kline continuity
gap recovery
latest closed Kline
readiness
```

---

# 95. Account Reconciliation

必须对：

```text
balances
permissions
account identity
```

---

# 96. Order Reconciliation

必须：

```text
open orders
recent orders
UNKNOWN local orders
exchange-only orders
local-only assumptions
```

---

# 97. Fill Reconciliation

必须检测：

```text
exchange Fill absent locally
duplicate local apply
fee differences
```

---

# 98. Position Rebuild / Verification

必须基于：

```text
authoritative Fill + position lineage
```

---

# 99. Portfolio Recompute

必须：

```text
deterministic
```

验证：

```text
capital conservation
realizedPnL
positionCapital
frozenCapital
availableCapital
```

---

# 100. Governance State

恢复后验证：

```text
Champion
RiskPolicy
ConfigSnapshot
Feature Flags
OperationalRestriction
LiveTradingControl
Guard
```

---

# 101. Safety Ceiling

恢复完成后：

```text
LiveTradingControl = DISABLED
Guard = DISARMED
```

即使备份里保存为 ENABLED/ARMED。

---

# 102. Old Backup Live State

不得直接恢复成 active production side effect状态。

---

# 103. Orphan Exchange Facts

定义：

```text
facts that exist on Exchange
but are absent from restored DB timeline
```

例如：

```text
Order
Fill
Balance effect
```

---

# 104. Orphan Facts

必须显式：

```text
ORPHAN_EXTERNAL_FACT
```

或正式 classification。

---

# 105. No Auto Attribution

不能：

```text
assign orphan Fill to current Champion
```

---

# 106. External Manual Activity

可能：

```text
Human/manual exchange activity
other system
historical QSP state lost by restore
```

必须调查/恢复。

---

# 107. clientOrderId Collision

数据库回滚后仍必须保证：

```text
new clientOrderId
does not collide with prior Exchange-side IDs
```

---

# 108. Recommended Identity

使用：

```text
installation/process generation
time-independent collision-resistant component
```

以 12C正式设计。

---

# 109. UI Visibility

Restore detail显示：

```text
clientOrderId namespace/generation status
```

只显示 safe metadata。

---

# 110. Lifecycle Replay

恢复旧 backup以后：

必须重新应用：

```text
purge tombstones
privacy lifecycle events
revocations
post-backup retention actions
```

---

# 111. Privacy Resurrection Prevention

固定：

```text
Restore Snapshot
→ Lifecycle Journal Replay
→ previously purged/de-identified data remains purged/de-identified
```

---

# 112. Restore Cutover

Human-only。

---

# 113. Cutover Preconditions

至少：

```text
database restore verified
lifecycle replay PASS
Redis rebuild PASS
market reconciliation PASS
account reconciliation PASS
order/fill recovery PASS
position/portfolio verification PASS
governance verification PASS
integrity scan acceptable
critical incidents resolved or formally accepted
post-restore barrier ready
```

---

# 114. Cutover Approval

不是：

```text
Live enable
```

---

# 115. Restore Completed

仍：

```text
Live DISABLED
Guard DISARMED
```

---

# 116. Fresh Production Readiness

12P重新评估。

---

# 117. Fresh Go-Live

需要新的：

```text
GoLiveApproval
```

---

# 118. `/system/disaster-recovery`

职责：

```text
DR plan / invocation / cutover evidence
```

---

# 119. DR Plan

```text
DisasterRecoveryPlanView
├── drPlanId
├── scenario
├── recoveryTarget
├── backupPolicyRef
├── rpoTarget
├── rtoTarget
├── dependencies
├── runbooks
├── owner
├── lastDrillAt
├── lastDrillResult
└── planHash
```

---

# 120. DR Scenarios

至少：

```text
DATABASE_LOSS
PRIMARY_HOST_LOSS
REDIS_LOSS
APPLICATION_HOST_LOSS
CREDENTIAL_PROVIDER_OUTAGE
EXCHANGE_CONNECTIVITY_OUTAGE
PARTIAL_DATA_CORRUPTION
REGION / SITE LOSS if supported
```

---

# 121. Redis Loss

通常：

```text
rebuild
```

而不是 full DR。

---

# 122. Database Loss

需要：

```text
restore + reconciliation
```

---

# 123. DR Run

```text
DisasterRecoveryRunView
├── drRunId
├── drPlanId
├── scenario
├── state
├── declaredAt
├── declaredBy
├── restoreRunRef nullable
├── incidentRef
├── rpoEvidence
├── rtoEvidence
├── cutoverState
├── completedAt nullable
└── drRunHash
```

---

# 124. DR Run State

```text
DECLARED
ASSESSING
RECOVERING
RECONCILING
READY_FOR_CUTOVER
CUTOVER_APPROVED
POST_CUTOVER_VERIFYING
COMPLETED
FAILED
INDETERMINATE
```

---

# 125. DR Declaration

Human / policy-governed。

---

# 126. DR Does Not Auto Liquidate

---

# 127. DR Does Not Auto Cancel-All

---

# 128. Exchange Reality Continues

即使 QSP离线：

```text
exchange orders may execute
market continues
fees accrue
balances change
```

---

# 129. Therefore

恢复必须：

```text
observe current external reality
```

而不是只恢复数据库。

---

# 130. RPO Evidence

显示：

```text
last durable backup/WAL point
declared incident time
estimated/actual data loss interval
```

---

# 131. RTO Evidence

显示：

```text
declaration
restore start
database restore
reconciliation complete
cutover
```

---

# 132. RPO / RTO Result

```text
MET
MISSED
INDETERMINATE
```

backend authority。

---

# 133. DR Drill

定期：

```text
non-production
isolated
```

---

# 134. Drill Findings

可形成：

```text
Incident / Improvement Action
```

不直接修改生产。

---

# 135. `/governance/data-lifecycle`

职责：

```text
data inventory / retention / lifecycle current posture
```

---

# 136. Data Inventory

```text
DataAssetView
├── assetCode
├── ownerModule
├── dataClass
├── authorityLevel
├── sensitivity
├── retentionPolicyRef
├── archivePolicyRef
├── privacyTreatment
├── restoreRequirement
└── assetHash
```

---

# 137. Data Classes

至少：

```text
FINANCIAL_FACT
TRADING_FACT
MARKET_DATA
RESEARCH_ARTIFACT
AUDIT
SECURITY
OPERATIONAL
CONFIGURATION
IDENTITY_METADATA
PERSONAL_DATA
DERIVED_CACHE
```

---

# 138. Authority Level

至少：

```text
AUTHORITATIVE
DERIVED
REBUILDABLE
EPHEMERAL
```

---

# 139. Sensitivity

例如：

```text
PUBLIC
INTERNAL
SENSITIVE
RESTRICTED
SECRET_REFERENCE
```

SecretMaterial不应是普通 inventory asset。

---

# 140. Retention Policy

```text
RetentionPolicyView
├── retentionPolicyId
├── version
├── assetCode
├── activeRetention
├── archiveAfter
├── purgeAfter
├── holdRules
├── minimumRetention
├── legalOperationalBasis
├── effectiveAt
└── policyHash
```

---

# 141. Versioned Policy

历史数据：

```text
must know which policy/version governed action
```

---

# 142. Retention Expiry

只表示：

```text
eligible for lifecycle action
```

不代表：

```text
immediate deletion
```

---

# 143. Financial Facts

Order/Fill/PnL/Audit等：

默认受到：

```text
strong retention
```

不能因为 generic privacy action破坏经济审计。

---

# 144. Derived Cache

可：

```text
short retention / rebuild
```

---

# 145. `/governance/data-lifecycle/archives`

职责：

```text
archive runs / immutable archive bundles
```

---

# 146. Archive Run

```text
ArchiveRunView
├── archiveRunId
├── assetCode
├── scope
├── state
├── policyVersion
├── startedAt
├── completedAt nullable
├── itemCount
├── byteCount
├── bundleRef nullable
├── verificationState
└── jobRef
```

---

# 147. Archive Bundle

```text
ArchiveBundleView
├── archiveBundleId
├── assetCode
├── scope
├── createdAt
├── policyVersion
├── manifest
├── hashes
├── encryption
├── storageClass
├── itemCount
├── restore/readabilityState
└── bundleHash
```

---

# 148. Archive Immutable

---

# 149. Archive Verification

至少：

```text
HASH_VERIFIED
READABILITY_VERIFIED
FAILED
INDETERMINATE
```

---

# 150. Archive ≠ Backup

UI必须固定提示：

```text
Archive preserves lifecycle-managed historical data.
Backup supports operational recovery.
```

---

# 151. Archive Storage Credentials

不展示。

---

# 152. Archive Restore

如果未来需要读取：

通过：

```text
controlled retrieval
```

不把 archive重新注入 production authority。

---

# 153. Hold Governance

```text
DataHoldView
├── holdId
├── holdType
├── assetScope
├── reason
├── state
├── appliedAt
├── appliedBy
├── expiresAt nullable
├── releasedAt nullable
└── holdHash
```

---

# 154. Hold Types

至少：

```text
LEGAL
SECURITY_INCIDENT
OPERATIONAL_INVESTIGATION
FINANCIAL_REVIEW
MANUAL_GOVERNANCE
```

---

# 155. Hold State

```text
ACTIVE
RELEASED
EXPIRED
```

---

# 156. Active Hold

必须：

```text
block purge
```

---

# 157. Hold Release

不自动触发 purge。

---

# 158. `/governance/data-lifecycle/purge`

职责：

```text
typed destructive lifecycle governance
```

---

# 159. Purge Plan

```text
PurgePlanView
├── purgePlanId
├── assetCode
├── scope
├── policyVersion
├── eligibleCount
├── archiveRequirement
├── archiveVerificationRef nullable
├── activeHoldCount
├── privacyTreatment
├── executionBatchSize
├── verificationPlan
├── state
├── planHash
└── createdAt
```

---

# 160. Purge State

```text
DRAFT
VALIDATING
READY_FOR_REVIEW
APPROVED
EXECUTING
VERIFYING
COMPLETED
FAILED
BLOCKED
INDETERMINATE
```

---

# 161. Purge Preconditions

至少：

```text
retention eligibility
required archive VERIFIED
no active hold
asset allows purge
scope bounded
financial/audit protection rules pass
privacy rules pass
capacity acceptable
```

---

# 162. Destructive Approval

Production purge：

```text
Human-only
```

---

# 163. No Generic “Delete Older Than X”

---

# 164. Purge Boundedness

执行：

```text
batch
checkpoint
idempotent
resume-safe
```

---

# 165. Purge Verification

至少：

```text
target rows/assets removed
protected rows retained
archive still readable
lifecycle journal appended
```

---

# 166. No Purge Of Authoritative Financial Fact Unless Explicit Policy

---

# 167. Audit Lifecycle

如果法规/隐私要求：

优先：

```text
de-identification overlay
```

而不是删除 immutable audit event。

---

# 168. Lifecycle Journal

```text
DataLifecycleJournalEntry
├── entryId
├── actionType
├── assetCode
├── scopeRef
├── policyVersion
├── actionAt
├── actorSnapshot
├── archiveRef nullable
├── holdRefs
├── privacyTreatment
├── tombstoneRef nullable
└── entryHash
```

---

# 169. Action Types

至少：

```text
ARCHIVED
PURGED
ANONYMIZED
DE_IDENTIFIED
HOLD_APPLIED
HOLD_RELEASED
RESTORE_REPLAY_APPLIED
```

---

# 170. Journal Append-Only

---

# 171. Tombstone

用于：

```text
prevent restore resurrection
```

---

# 172. Restore Replay

恢复旧备份后：

```text
lifecycle journal newer than backup checkpoint
```

必须重放。

---

# 173. `/governance/data-lifecycle/privacy`

职责：

```text
privacy action governance
```

---

# 174. Privacy Action

```text
PrivacyActionView
├── privacyActionId
├── actionType
├── subjectScope
├── affectedAssets
├── treatmentByAsset
├── state
├── requestedAt
├── approvedAt nullable
├── executedAt nullable
├── verificationState
└── actionHash
```

---

# 175. Privacy Actions

至少：

```text
PURGE
ANONYMIZE
DE_IDENTIFY
RESTRICT
NO_ACTION_REQUIRED
```

---

# 176. Asset-Specific Treatment

同一请求：

```text
Identity metadata → anonymize
Audit → de-identify overlay
Financial fact → retain if legally/operationally required
Derived cache → purge
```

---

# 177. No Blind Cross-Table Delete

---

# 178. Privacy Request ≠ Guaranteed Erasure Of All Financial Facts

必须按：

```text
data class
legal/operational retention
audit integrity
```

处理。

---

# 179. Privacy Verification

必须：

```text
per asset
```

---

# 180. Restore Safety

Privacy action完成后：

未来 restore：

```text
must reapply lifecycle journal
```

---

# 181. Backup / Lifecycle Interaction

Backup自身可能包含：

```text
historical personal data
```

必须按 12F：

```text
backup lifecycle policy
restore tombstone replay
```

而不是尝试逐块编辑 immutable backup。

---

# 182. Backup Expiry

Backup可按独立 backup retention policy过期。

---

# 183. Archive Expiry

Archive按 lifecycle policy。

---

# 184. No Conflation

```text
delete old backup
```

不等于：

```text
purge application records
```

---

# 185. API — Integrity

建议：

```http
GET  /api/v1/system/integrity
GET  /api/v1/system/integrity/rules
GET  /api/v1/system/integrity/scans
GET  /api/v1/system/integrity/scans/{scanId}
POST /api/v1/system/integrity/scans
GET  /api/v1/system/integrity/findings
GET  /api/v1/system/integrity/findings/{findingId}
GET  /api/v1/system/integrity/repair-plans/{repairPlanId}
POST /api/v1/system/integrity/repair-plans
POST /api/v1/system/integrity/repair-plans/{repairPlanId}/approvals
POST /api/v1/system/integrity/repair-plans/{repairPlanId}/execution-requests
```

---

# 186. No Generic Repair API

禁止：

```text
POST /repair
{sql: ...}
```

---

# 187. API — Backup

```http
GET  /api/v1/system/backups
GET  /api/v1/system/backups/{backupManifestId}
GET  /api/v1/system/backups/policy
POST /api/v1/system/backups/requests
POST /api/v1/system/backups/{backupManifestId}/verification-requests
POST /api/v1/system/backups/{backupManifestId}/restore-drill-requests
```

---

# 188. API — Restore

```http
GET  /api/v1/system/restores
GET  /api/v1/system/restores/{restoreRunId}
GET  /api/v1/system/restores/{restoreRunId}/timeline
GET  /api/v1/system/restores/{restoreRunId}/reconciliation
POST /api/v1/system/restores
POST /api/v1/system/restores/{restoreRunId}/cutover-approvals
```

---

# 189. No Restore-And-Live Endpoint

---

# 190. API — DR

```http
GET  /api/v1/system/disaster-recovery/plans
GET  /api/v1/system/disaster-recovery/runs
GET  /api/v1/system/disaster-recovery/runs/{drRunId}
POST /api/v1/system/disaster-recovery/runs
POST /api/v1/system/disaster-recovery/runs/{drRunId}/cutover-approvals
```

---

# 191. API — Lifecycle

```http
GET /api/v1/governance/data-lifecycle/assets
GET /api/v1/governance/data-lifecycle/retention-policies
GET /api/v1/governance/data-lifecycle/holds
GET /api/v1/governance/data-lifecycle/journal
```

---

# 192. API — Archive

```http
GET  /api/v1/governance/data-lifecycle/archives
GET  /api/v1/governance/data-lifecycle/archives/{archiveBundleId}
POST /api/v1/governance/data-lifecycle/archive-requests
```

---

# 193. API — Holds

```http
POST /api/v1/governance/data-lifecycle/holds
POST /api/v1/governance/data-lifecycle/holds/{holdId}/release-requests
```

---

# 194. API — Purge

```http
GET  /api/v1/governance/data-lifecycle/purge-plans
GET  /api/v1/governance/data-lifecycle/purge-plans/{purgePlanId}
POST /api/v1/governance/data-lifecycle/purge-plans
POST /api/v1/governance/data-lifecycle/purge-plans/{purgePlanId}/approvals
POST /api/v1/governance/data-lifecycle/purge-plans/{purgePlanId}/execution-requests
```

---

# 195. API — Privacy

```http
GET  /api/v1/governance/data-lifecycle/privacy-actions
GET  /api/v1/governance/data-lifecycle/privacy-actions/{privacyActionId}
POST /api/v1/governance/data-lifecycle/privacy-actions
POST /api/v1/governance/data-lifecycle/privacy-actions/{privacyActionId}/approvals
```

---

# 196. Page Load Read-Only

所有 GET：

```text
must not scan
must not repair
must not backup
must not restore
must not reconcile
must not purge
must not anonymize
must not release hold
must not cut over DR
```

---

# 197. Idempotency

以下 mutation：

```text
scan
repair plan creation
repair execution
backup request
verification
restore
DR declaration
cutover approval
archive
hold
purge plan
purge execute
privacy action
```

必须使用：

```text
Idempotency-Key
```

适用时。

---

# 198. Expected Revision / Hash

高风险 action至少：

```text
expectedFindingRevision
repairPlanHash
backupManifestHash
restoreRunRevision
purgePlanHash
policyVersion
```

---

# 199. Unknown Outcome

HTTP timeout：

```text
query authoritative run/plan state
```

绝不盲目：

```text
start second restore
start second purge
execute repair twice
```

---

# 200. Capability DTOs

建议：

```text
IntegrityFindingCapabilities
RepairPlanCapabilities
BackupCapabilities
RestoreCapabilities
DrCapabilities
PurgeCapabilities
PrivacyActionCapabilities
```

---

# 201. Finding Capabilities

```text
canRunVerification
canCreateRepairPlan
canOpenRecovery
canAcceptException
blockers
revision
```

---

# 202. RepairPlan Capabilities

```text
canApprove
canExecute
canCancel
blockers
planHash
revision
```

---

# 203. Restore Capabilities

```text
canStart
canApproveCutover
canOpenReadiness
canOpenGoLive
blockers
barrierState
revision
```

---

# 204. Purge Capabilities

```text
canApprove
canExecute
blockers
archiveVerified
activeHoldCount
policyVersion
planHash
```

---

# 205. Backend Authority

Frontend不自行判断：

```text
repair safe
restore ready
purge eligible
```

---

# 206. SSE

可能事件：

```text
IntegrityScanChanged
IntegrityFindingChanged
RepairPlanChanged
BackupRunChanged
BackupVerificationChanged
RestoreRunChanged
RestoreReconciliationChanged
PostRestoreBarrierChanged
DisasterRecoveryRunChanged
ArchiveRunChanged
DataHoldChanged
PurgePlanChanged
PrivacyActionChanged
LifecycleJournalAppended
```

复用正式 event。

---

# 207. SSE Strategy

默认：

```text
invalidate + authoritative refetch
```

---

# 208. Duplicate / Out-of-Order

不得：

```text
duplicate finding
duplicate journal event
rollback restore state
rollback purge state
```

---

# 209. RESYNC_REQUIRED

REST reload。

---

# 210. Offline

允许 stale read。

所有 mutation：

```text
disabled
```

---

# 211. Frontend Structure

建议：

```text
unm/src/pages/system/data-governance/
├── IntegrityPage.vue
├── IntegrityFindingDetailPage.vue
├── IntegrityScanDetailPage.vue
├── BackupPage.vue
├── BackupDetailPage.vue
├── RestorePage.vue
├── RestoreDetailPage.vue
├── DisasterRecoveryPage.vue
├── DisasterRecoveryDetailPage.vue
├── components/
│   ├── IntegrityStateBadge.vue
│   ├── IntegrityRuleTable.vue
│   ├── IntegrityFindingTable.vue
│   ├── IntegrityEvidencePanel.vue
│   ├── RepairabilityBadge.vue
│   ├── RepairPlanPanel.vue
│   ├── IntegrityVerificationPanel.vue
│   ├── BackupPosturePanel.vue
│   ├── BackupManifestPanel.vue
│   ├── BackupVerificationPanel.vue
│   ├── RestoreTimeline.vue
│   ├── RecoveryModeBanner.vue
│   ├── PostRestoreBarrierPanel.vue
│   ├── RestoreReconciliationMatrix.vue
│   ├── OrphanExternalFactPanel.vue
│   ├── DisasterRecoveryPlanPanel.vue
│   └── RpoRtoEvidencePanel.vue
├── data-governance.api.ts
├── data-governance.types.ts
├── data-governance.adapters.ts
└── data-governance.events.ts
```

Lifecycle：

```text
unm/src/pages/governance/data-lifecycle/
├── DataLifecyclePage.vue
├── ArchivesPage.vue
├── PurgePage.vue
├── PrivacyPage.vue
├── components/
│   ├── DataAssetTable.vue
│   ├── RetentionPolicyPanel.vue
│   ├── ArchiveRunTable.vue
│   ├── ArchiveBundlePanel.vue
│   ├── DataHoldTable.vue
│   ├── PurgePlanPanel.vue
│   ├── PrivacyActionPanel.vue
│   ├── LifecycleJournalTable.vue
│   └── RestoreReplayProtectionPanel.vue
├── data-lifecycle.api.ts
├── data-lifecycle.types.ts
└── data-lifecycle.events.ts
```

---

# 212. Reuse Shared Components

```text
QspStatusBadge
QspEntityLink
QspUtcTime
QspCopyId
QspStaleBanner
QspUnknownBanner
QspDangerAction
QspRestrictiveAction
QspCapabilityPanel
```

---

# 213. Critical Integrity Banner

如果存在：

```text
CRITICAL finding
```

页面顶部必须显著显示：

```text
Critical integrity issue detected.
New risk-increasing operations may be restricted.
```

---

# 214. No Green When Critical Finding Exists

---

# 215. Finding Filters

至少：

```text
state
severity
domain
rule
repairability
incident linked?
restriction linked?
time range
```

---

# 216. Scan Filters

```text
mode
state
rule set
time range
```

---

# 217. Backup Filters

```text
type
state
verification
off-primary state
time range
```

---

# 218. Restore Filters

```text
type
state
environment
cutover state
time range
```

---

# 219. Lifecycle Filters

```text
asset class
retention policy
hold state
archive state
privacy treatment
```

---

# 220. Cursor Pagination

历史 runs/findings/journal必须 cursor-based。

---

# 221. Performance

Integrity / lifecycle查询可能很重。

必须：

```text
bounded scans
server-side filters
cursor pagination
lazy evidence load
separate current summary from historical detail
```

---

# 222. Deep Scan Workload

```text
MAINTENANCE
```

或 12J正式 workload class。

---

# 223. Repair / Restore / Purge

不能占用：

```text
LIVE_CRITICAL worker capacity
```

但 Recovery相关可使用：

```text
RECOVERY
```

正式 queue。

---

# 224. Backup Workload

需要：

```text
I/O admission
capacity awareness
```

---

# 225. Purge Workload

必须：

```text
bounded batch
DB pressure aware
pause/resume
```

---

# 226. Query Operation IDs

12J建议：

```text
integrity.current
integrity.rules
integrity.findings.list
integrity.findings.detail
integrity.scans.list
integrity.scans.detail

backup.current
backup.runs.list
backup.manifest.detail

restore.runs.list
restore.runs.detail
restore.reconciliation

dr.plans.list
dr.runs.list
dr.runs.detail

lifecycle.assets
lifecycle.policies
lifecycle.archives
lifecycle.holds
lifecycle.purge-plans
lifecycle.privacy-actions
lifecycle.journal
```

---

# 227. PostgreSQL Index Expectations

至少：

```text
integrity_finding(state,severity,detected_at)
integrity_finding(rule_code,state)
integrity_finding(domain,state)
integrity_scan(state,started_at)
repair_plan(state,created_at)

backup_run(state,started_at)
backup_manifest(created_at)
restore_run(state,started_at)
dr_run(state,declared_at)

archive_run(state,started_at)
data_hold(state,asset_code)
purge_plan(state,created_at)
privacy_action(state,requested_at)
lifecycle_journal(action_at,entry_id)
lifecycle_journal(asset_code,action_at)
```

以正式 schema。

---

# 228. Redis

只做：

```text
cache
```

---

# 229. Integrity Authority

来自：

```text
PostgreSQL authoritative facts
Exchange authoritative observations where applicable
deterministic recomputation
```

---

# 230. Lifecycle Authority

PostgreSQL lifecycle journal / policies。

---

# 231. Backup Metadata Authority

PostgreSQL + immutable manifest store。

---

# 232. Redis Loss

不得影响：

```text
backup manifest
integrity finding
lifecycle journal
restore governance
```

正确性。

---

# 233. Audit

所有 high-risk mutation：

```text
scan start
repair plan
repair approve
repair execute
backup request
restore start
DR declaration
cutover
archive request
hold apply/release
purge approve/execute
privacy action
```

必须 audit。

---

# 234. Audit Payload

包含：

```text
ActorContext
target
plan/manifest hash
policy version
old/new state
reason
correlation
requestId
```

不含：

```text
backup encryption key
storage credential
personal raw data
secret material
```

---

# 235. Accessibility

必须：

```text
severity not color-only
repairability textual
backup verification textual
restore steps textual
RPO/RTO result textual
hold state textual
purge blockers textual
privacy treatment textual
timeline keyboard accessible
matrices have table alternatives
```

---

# 236. Responsive

Desktop优先。

Mobile：

```text
read-only summary
```

禁止在 V1 mobile执行：

```text
repair
restore
cutover
purge
privacy destructive action
```

---

# 237. Security

页面禁止：

```text
SQL
shell
database superuser credentials
backup encryption key
storage secret
secret provider material
raw personal-data export by default
```

---

# 238. Download Backup

V1不提供：

```text
download production database backup
```

浏览器操作。

---

# 239. Archive Download

如果需要：

必须：

```text
permissioned
bounded
audited
redacted/decrypted through controlled backend
```

且不在 V1核心要求。

---

# 240. Backend Tests — Integrity

至少：

```text
rule catalog
online scan
deep scan
finding creation
severity
repairability
incident/restriction relation
verification
recovery
```

---

# 241. No Synthetic Fill Test

构造：

```text
Exchange Fill absent locally
```

scanner：

```text
does not create Fill
```

而是：

```text
recovery required
```

---

# 242. Portfolio Recompute Test

构造派生余额错误：

```text
immutable Fill correct
Position lineage correct
portfolio projection wrong
```

Repair：

```text
deterministic recompute
```

且资本守恒。

---

# 243. No Direct Balance Edit Test

不存在：

```text
SET availableCapital
```

repair command。

---

# 244. Reservation Conservation Test

Repair后：

```text
CostBasisCapital
= available + frozen + positionCapital
```

保持。

---

# 245. Finding Recovery Test

```text
repair
→ verification
→ RECOVERED
```

但：

```text
restriction unchanged
Live unchanged
```

---

# 246. Critical Finding Restriction Test

Critical：

可：

```text
tighten safety
```

恢复后：

```text
no auto relax
```

---

# 247. Backend Tests — Backup

至少：

```text
backup request
manifest
hashes
encryption
off-primary
verification
RPO
restore drill
```

---

# 248. Completed vs Verified Test

```text
Backup COMPLETED
verification NOT_VERIFIED
```

UI/API不得报告 verified。

---

# 249. Manifest Immutability Test

---

# 250. No Secret In Manifest Test

---

# 251. Backend Tests — Restore

至少：

```text
RECOVERY_MODE
Live disabled
Guard disarmed
database restore
lifecycle replay
Redis rebuild
market reconciliation
account reconciliation
orders
fills
positions
portfolio
governance
integrity scan
barrier
Human cutover
```

---

# 252. No Auto Live Test

Restore COMPLETED：

```text
Live DISABLED
Guard DISARMED
```

---

# 253. Redis Rebuild Test

Redis数据丢失：

```text
rebuild from PostgreSQL
```

---

# 254. Orphan Exchange Fact Test

Database restored before a real Exchange Fill：

```text
Fill discovered
→ explicit orphan/recovery
→ not silently discarded
→ not attributed to current Champion
```

---

# 255. clientOrderId Collision Test

restore旧 DB：

后续新 order：

```text
clientOrderId unique vs historical Exchange-side IDs
```

---

# 256. Lifecycle Replay Test

backup时间 T1：

之后：

```text
personal data purged at T2
```

restore T1：

```text
lifecycle replay
→ data remains purged
```

---

# 257. Restore Barrier Test

在 barrier ACTIVE：

```text
risk-increasing production execution denied
```

---

# 258. Cutover Test

所有 preconditions满足：

```text
Human cutover
→ barrier released
```

但：

```text
Live still DISABLED
```

---

# 259. Backend Tests — DR

至少：

```text
declaration
incident link
restore
reconciliation
RPO
RTO
cutover
post-cutover verification
```

---

# 260. RPO Miss Test

必须可：

```text
MISSED
```

而不是 UI算 PASS。

---

# 261. RTO Miss Test

同理。

---

# 262. DR No Force Liquidation Test

---

# 263. Backend Tests — Lifecycle

至少：

```text
inventory
classification
retention policy version
archive
archive verification
hold
purge eligibility
purge
privacy action
lifecycle journal
```

---

# 264. Active Hold Test

```text
hold ACTIVE
→ purge BLOCKED
```

---

# 265. Hold Release Test

```text
release hold
→ purge not auto-started
```

---

# 266. Archive Required Test

policy要求 archive：

```text
archive unverified
→ purge denied
```

---

# 267. Protected Financial Fact Test

generic privacy purge：

```text
financial/audit protected asset
→ policy-specific treatment
→ no blind delete
```

---

# 268. Audit De-identification Test

历史 audit：

```text
event immutable
privacy overlay applied
```

---

# 269. Purge Resume Test

batch中断：

```text
resume
no duplicate effect
```

---

# 270. Purge Verification Test

确认：

```text
eligible removed
protected retained
journal appended
```

---

# 271. GET Read-Only Tests

所有 Data Governance GET：

```text
no scan
no repair
no backup
no restore
no reconciliation
no purge
no anonymization
```

---

# 272. Idempotency Tests

覆盖：

```text
scan
repair
backup
restore
DR
archive
hold
purge
privacy action
```

---

# 273. Concurrency Tests

stale revision/hash：

```text
409
```

---

# 274. Permission Tests

至少：

```text
VIEWER
AUDITOR
TRADING_OPERATOR
LIVE_ADMIN
SYSTEM_ADMIN
```

并验证没有通配破坏性权限。

---

# 275. PostgreSQL Testcontainers

覆盖：

```text
finding filters
scan queries
repair plans
backup metadata
restore state
lifecycle journal
holds
purge plans
privacy actions
```

---

# 276. No H2

---

# 277. Redis Loss Tests

数据治理正确性不变。

---

# 278. Frontend Unit Tests — Integrity

覆盖：

```text
critical
recovered
repairability
recovery required
restriction relation
no auto clear
```

---

# 279. Frontend Unit Tests — Repair

覆盖：

```text
typed plan
forbidden fake Fill
deterministic recompute
verification required
```

---

# 280. Frontend Unit Tests — Backup

覆盖：

```text
completed
verified
off-primary
encryption
RPO
restore drill
```

---

# 281. Frontend Unit Tests — Restore

覆盖：

```text
RECOVERY_MODE
database restored intermediate
Redis rebuild
reconciliation matrix
barrier
cutover
Live disabled
```

---

# 282. Frontend Unit Tests — DR

覆盖：

```text
scenario
RPO/RTO
cutover
post verify
```

---

# 283. Frontend Unit Tests — Lifecycle

覆盖：

```text
inventory
retention
archive
hold
purge
privacy
journal
restore replay
```

---

# 284. Secret / Sensitive Render Tests

不得显示：

```text
backup key
storage credential
raw personal data not authorized
```

---

# 285. SSE Tests

覆盖：

```text
IntegrityFindingChanged
RepairPlanChanged
BackupRunChanged
RestoreRunChanged
BarrierChanged
DRRunChanged
ArchiveRunChanged
HoldChanged
PurgePlanChanged
PrivacyActionChanged
LifecycleJournalAppended
duplicate
out-of-order
disconnect
resync
```

---

# 286. Accessibility Tests

badges/tables/timelines/matrices/dialogs。

---

# 287. Playwright Scenarios

至少：

```text
E2E-UI-DATA-INTEGRITY-SCAN-001
E2E-UI-DATA-INTEGRITY-REPAIR-001
E2E-UI-DATA-INTEGRITY-NO-SYNTHETIC-FILL-001
E2E-UI-BACKUP-VERIFICATION-001
E2E-UI-RESTORE-RECOVERY-MODE-001
E2E-UI-RESTORE-ORPHAN-FACT-001
E2E-UI-RESTORE-LIFECYCLE-REPLAY-001
E2E-UI-DR-CUTOVER-001
E2E-UI-DATA-HOLD-PURGE-001
E2E-UI-DATA-ARCHIVE-BEFORE-PURGE-001
E2E-UI-PRIVACY-ASSET-TREATMENT-001
E2E-UI-DATA-GOVERNANCE-PERMISSION-001
E2E-UI-DATA-GOVERNANCE-SSE-RESYNC-001
```

---

# 288. E2E — Integrity Scan

```text
seed valid state
→ Online Scan
→ HEALTHY

inject deterministic projection inconsistency
→ Scan
→ Finding OPEN
→ detail shows source of truth + repairability
```

---

# 289. E2E — Integrity Repair

```text
derived Portfolio state corrupted
→ Finding
→ typed deterministic recompute plan
→ Human approve
→ execute
→ verification
→ Finding RECOVERED
→ restriction unchanged
→ Live unchanged
```

---

# 290. E2E — No Synthetic Fill

```text
Exchange fake has Fill
DB lacks Fill
→ Integrity Finding
→ no Create Fill repair button
→ Open Recovery
→ Exchange reconciliation recovers authoritative Fill
```

---

# 291. E2E — Backup Verification

```text
backup run
→ COMPLETED
→ manifest
→ hash verification
→ off-primary verification
→ VERIFIED
```

验证中间：

```text
COMPLETED != VERIFIED
```

---

# 292. E2E — Restore Recovery Mode

```text
select exact verified BackupManifest
→ start Production Restore
→ RECOVERY_MODE
→ Live DISABLED
→ Guard DISARMED
→ DB restored
→ Redis rebuilt
→ reconciliations
→ integrity scan
→ barrier READY
```

---

# 293. E2E — Restore Orphan Fact

```text
T1 backup
→ later Exchange Order/Fill at T2
→ restore T1
→ recovery finds T2 external facts
→ explicit orphan/recovery
→ correct lineage
→ no attribution to current Champion
```

---

# 294. E2E — Lifecycle Replay

```text
backup at T1 contains personal metadata
→ purge at T2
→ restore T1
→ lifecycle journal replay
→ purged data not resurrected
```

---

# 295. E2E — DR Cutover

```text
declare DR
→ restore
→ reconcile
→ verification
→ READY_FOR_CUTOVER
→ Human cutover
→ DR completed
→ Live remains DISABLED
→ fresh Production Readiness required
```

---

# 296. E2E — Hold / Purge

```text
retention expired
→ hold ACTIVE
→ purge plan BLOCKED
→ release hold
→ purge remains not executed
→ new review/approval
```

---

# 297. E2E — Archive Before Purge

```text
policy requires archive
→ create Archive
→ hash/readability verify
→ purge becomes eligible
→ Human approve
→ bounded purge
→ verify
→ lifecycle journal
```

---

# 298. E2E — Privacy Asset Treatment

```text
privacy request
→ identity metadata anonymized
→ derived cache purged
→ Audit de-identified via overlay
→ financial fact retained per policy
→ verification per asset
```

---

# 299. E2E — Permission

```text
INTEGRITY_READ only
→ inspect
→ cannot scan/repair/restore/purge
→ direct API denied
```

---

# 300. E2E — SSE Resync

```text
restore/purge/finding state changes while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ no stale destructive action enabled
```

---

# 301. Traceability Requirements

13C 至少新增：

```text
QSP-14L-REQ-001 Integrity Check, Reconciliation, Recovery and Repair must remain distinct
QSP-14L-REQ-002 integrity scanning/repair must never synthesize authoritative Order or Fill facts
QSP-14L-REQ-003 financial/portfolio repair must use authoritative deterministic recomputation rather than arbitrary balance mutation
QSP-14L-REQ-004 Finding RECOVERED must not automatically resolve Incident, clear Restriction, arm Guard or enable Live
QSP-14L-REQ-005 Backup completion must remain distinct from backup verification and restore verification
QSP-14L-REQ-006 Database Restore must remain distinct from Trading Reality recovery and Live readiness
QSP-14L-REQ-007 production restore must force Recovery Mode, Live disabled and Guard disarmed
QSP-14L-REQ-008 Redis must remain rebuildable and must not become post-restore source of truth
QSP-14L-REQ-009 restore must reconcile Market, Account, Order, Fill, Position, Portfolio and Governance state before cutover
QSP-14L-REQ-010 Exchange-side facts absent from restored DB must remain explicit and must not be silently discarded or attributed to current Champion
QSP-14L-REQ-011 clientOrderId generation must remain collision-safe across database rollback/restore
QSP-14L-REQ-012 PostRestoreExecutionBarrier must remain active until governed Human cutover
QSP-14L-REQ-013 DR completion/cutover must not automatically enable Live
QSP-14L-REQ-014 Archive, Backup, Retention, Purge and Anonymization must remain distinct lifecycle concepts
QSP-14L-REQ-015 purge must honor active holds and verified archive requirements
QSP-14L-REQ-016 lifecycle journal/tombstone replay must prevent privacy resurrection after restoring older backups
QSP-14L-REQ-017 privacy actions must use asset-specific treatment and must not blindly delete protected financial/audit facts
QSP-14L-REQ-018 page load/read-only inspection must not scan, repair, restore, purge or mutate lifecycle state
QSP-14L-REQ-019 destructive data-governance mutations must be typed, permissioned, idempotent/revision-bound where applicable and audited
```

Q0 建议：

```text
REQ-001
REQ-002
REQ-003
REQ-004
REQ-005
REQ-006
REQ-007
REQ-008
REQ-009
REQ-010
REQ-011
REQ-012
REQ-013
REQ-014
REQ-015
REQ-016
REQ-017
REQ-018
REQ-019
```

---

# 302. Required Documentation

Codex必须生成：

```text
docs/frontend/DATA-INTEGRITY-CONSOLE.md
docs/frontend/INTEGRITY-REPAIR-GOVERNANCE.md
docs/frontend/BACKUP-GOVERNANCE.md
docs/frontend/RESTORE-RECOVERY-MODE.md
docs/frontend/DISASTER-RECOVERY-UX.md
docs/frontend/DATA-LIFECYCLE-GOVERNANCE.md
docs/frontend/PURGE-HOLD-PRIVACY-UX.md
docs/frontend/RESTORE-LIFECYCLE-REPLAY.md
```

---

# 303. `DATA-INTEGRITY-CONSOLE.md`

至少：

```text
rules
scan modes
findings
severity
repairability
incident/restriction links
verification
```

---

# 304. `INTEGRITY-REPAIR-GOVERNANCE.md`

至少：

```text
typed repair plans
source of truth
forbidden synthetic facts
deterministic recompute
approval
verification
```

---

# 305. `BACKUP-GOVERNANCE.md`

至少：

```text
policy
runs
manifest
hashes
encryption
off-primary
verification
RPO
restore drill
```

---

# 306. `RESTORE-RECOVERY-MODE.md`

至少：

```text
RECOVERY_MODE
Live disabled
Guard disarmed
Redis rebuild
market/account/order/fill/position/portfolio/governance reconciliation
barrier
cutover
```

---

# 307. `DISASTER-RECOVERY-UX.md`

至少：

```text
DR plans
scenarios
RPO/RTO
declaration
restore
cutover
post-cutover verify
fresh readiness
```

---

# 308. `DATA-LIFECYCLE-GOVERNANCE.md`

至少：

```text
inventory
classification
retention
archive
holds
lifecycle journal
```

---

# 309. `PURGE-HOLD-PRIVACY-UX.md`

至少：

```text
purge plan
archive prerequisite
holds
Human approval
asset-specific privacy treatment
verification
```

---

# 310. `RESTORE-LIFECYCLE-REPLAY.md`

至少：

```text
backup checkpoint
post-backup lifecycle events
tombstones
restore replay
privacy resurrection prevention
```

---

# 311. Implementation Tasks

## Task 1 — Integrity Rule Catalog

实现 rule read model。

## Task 2 — Integrity Overview

current posture / critical findings。

## Task 3 — Online / Deep Scan

typed bounded requests。

## Task 4 — Finding Detail

evidence/source-of-truth/repairability。

## Task 5 — Repair Plan

typed plan / approval / execution。

## Task 6 — Verification

post-repair scan + finding recovery。

## Task 7 — Backup Policy / Runs

policy + manifests + verification。

## Task 8 — Restore Drill

isolated validation。

## Task 9 — Production Restore

Recovery Mode / DB restore / rebuild。

## Task 10 — Restore Reconciliation Matrix

Market/Account/Order/Fill/Position/Portfolio/Governance。

## Task 11 — Orphan External Facts

explicit evidence + recovery links。

## Task 12 — PostRestoreExecutionBarrier

visibility/capability/cutover。

## Task 13 — DR Plan / Run

scenario / RPO / RTO / cutover。

## Task 14 — Data Inventory

asset/classification/policy。

## Task 15 — Archive

run/bundle/verification。

## Task 16 — Holds

apply/release/block purge。

## Task 17 — Purge

typed destructive plan / bounded execution。

## Task 18 — Privacy Actions

asset-specific treatment。

## Task 19 — Lifecycle Journal

append-only + restore replay。

## Task 20 — Capability DTOs

backend-authoritative buttons。

## Task 21 — SSE

finding/backup/restore/lifecycle updates。

## Task 22 — Idempotency / Concurrency

12I-compatible。

## Task 23 — Permissions / Audit

12A-compatible。

## Task 24 — Security

no secrets / no SQL / no backup download。

## Task 25 — Performance

bounded scans/purge/queries。

## Task 26 — Accessibility

states/timelines/matrices。

## Task 27 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 28 — Traceability

13C requirements/scenarios。

## Task 29 — Documentation

生成第 302 节文件。

---

# 312. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /system/integrity
- /system/integrity/findings/:id
- /system/integrity/scans/:id
- /system/backup
- /system/backup/:id
- /system/restore
- /system/restore/:id
- /system/disaster-recovery
- /system/disaster-recovery/:id
- /governance/data-lifecycle
- /governance/data-lifecycle/archives
- /governance/data-lifecycle/purge
- /governance/data-lifecycle/privacy

Integrity:
- rule catalog:
- online scan:
- deep scan:
- findings:
- severity:
- repairability:
- source of truth:
- incident/restriction:
- verification:
- no synthetic Order/Fill:

Repair:
- typed plans:
- deterministic recompute:
- approval:
- execution:
- verification:
- no arbitrary SQL:
- no balance force edit:

Backup:
- policy:
- run:
- manifest:
- hashes:
- encryption:
- off-primary:
- verification:
- RPO:
- restore drill:

Restore:
- exact BackupManifest:
- Recovery Mode:
- Live disabled:
- Guard disarmed:
- DB restore:
- lifecycle replay:
- Redis rebuild:
- Market:
- Account:
- Orders:
- Fills:
- Positions:
- Portfolio:
- Governance:
- integrity scan:
- orphan facts:
- clientOrderId safety:
- barrier:
- Human cutover:
- fresh readiness:

DR:
- plans:
- scenarios:
- declaration:
- incident:
- RPO:
- RTO:
- restore:
- cutover:
- post-cutover:
- no auto Live:

Lifecycle:
- inventory:
- classification:
- retention:
- archive:
- archive verification:
- holds:
- purge:
- privacy:
- journal:
- tombstones:
- restore replay:

Capabilities:
- finding:
- repair:
- backup:
- restore:
- DR:
- purge:
- privacy:
- blockers:
- revisions/hashes:

Idempotency:
- keys:
- unknown outcome:

Concurrency:
- expectedRevision:
- expectedHash:
- stale handling:

SSE:
- events:
- revisions:
- duplicates:
- out-of-order:
- resync:

Permissions:
- integrity:
- repair:
- backup:
- restore:
- DR:
- archive:
- hold:
- purge:
- privacy:
- server enforcement:

Security:
- no SQL:
- no shell:
- no storage credentials:
- no encryption key:
- no DB backup browser download:
- no raw personal data default:

Performance:
- operation IDs:
- workload classes:
- pagination:
- indexes:
- bounded scan/purge:

Accessibility:
- findings:
- repair:
- backup:
- restore:
- DR:
- lifecycle:

Traceability:
- QSP-14L requirements:
- E2E scenarios:

Documentation:
- DATA-INTEGRITY-CONSOLE.md
- INTEGRITY-REPAIR-GOVERNANCE.md
- BACKUP-GOVERNANCE.md
- RESTORE-RECOVERY-MODE.md
- DISASTER-RECOVERY-UX.md
- DATA-LIFECYCLE-GOVERNANCE.md
- PURGE-HOLD-PRIVACY-UX.md
- RESTORE-LIFECYCLE-REPLAY.md

Tests:
- backend:
- PostgreSQL:
- Redis loss:
- frontend:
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
- generic SQL repair console
- arbitrary DB browser
- backup download console
- automatic DR cutover
- automatic Live re-enable
- arbitrary retention editor
- generic privacy workflow engine
- cross-border residency engine

TODO:
- ...

Blockers:
- ...
```

---

# 313. Acceptance Criteria

必须满足：

1. Integrity Check ≠ Reconciliation。
2. Integrity Check ≠ Recovery。
3. Integrity Check ≠ Repair。
4. Reconciliation ≠ Repair。
5. Finding ≠ Incident。
6. Finding RECOVERED ≠ Incident RESOLVED。
7. Finding RECOVERED ≠ Restriction CLEARED。
8. Restriction CLEARED ≠ Guard ARMED。
9. Guard ARMED ≠ Live ENABLED。
10. Backup ≠ Archive。
11. Backup ≠ Retention。
12. Backup ≠ Restore。
13. Backup completed ≠ verified。
14. Backup verified ≠ restore verified。
15. Restore ≠ DR complete。
16. Database restore ≠ trading reality restored。
17. Database restore ≠ Live ready。
18. Redis ≠ source of truth。
19. RPO ≠ RTO。
20. restore point ≠ current Exchange reality。
21. DB state ≠ Exchange state。
22. Archive ≠ purge。
23. Purge ≠ anonymize。
24. Retention expired ≠ immediate delete。
25. hold release ≠ automatic purge。
26. privacy request ≠ blind delete。
27. lifecycle journal ≠ audit log。
28. scanner never synthesizes Order。
29. scanner never synthesizes Fill。
30. scanner never invents Exchange facts。
31. no direct financial balance mutation。
32. no silent repair。
33. typed RepairPlan完成。
34. deterministic recompute优先完成。
35. immutable Fill preserved。
36. immutable Audit preserved。
37. critical finding may tighten restriction。
38. recovery never auto relaxes restriction。
39. verification required after repair。
40. recovery does not auto Live。
41. frontend no repairability inference。
42. no SQL repair UI。
43. PostgreSQL source of truth。
44. Redis rebuildable完成。
45. immutable BackupManifest完成。
46. backup hashes完成。
47. encryption完成。
48. off-primary完成。
49. verification完成。
50. restore RECOVERY_MODE完成。
51. restore Live disabled完成。
52. restore Guard disarmed完成。
53. no restore auto order。
54. no restore cancel-all。
55. no restore force liquidation。
56. Redis rebuild完成。
57. Market reconciliation完成。
58. Account reconciliation完成。
59. Order reconciliation完成。
60. Fill reconciliation完成。
61. Position verification完成。
62. Portfolio recompute完成。
63. Governance verification完成。
64. lifecycle replay完成。
65. orphan facts explicit完成。
66. no orphan current-Champion attribution。
67. clientOrderId rollback-safe完成。
68. PostRestoreExecutionBarrier完成。
69. Human cutover完成。
70. DR completion no Live enable。
71. fresh readiness required。
72. fresh Go-Live required。
73. data inventory完成。
74. classification完成。
75. versioned retention policies完成。
76. immutable archive bundles完成。
77. archive hash verification完成。
78. purge archive prerequisites完成。
79. purge bounded完成。
80. active holds block purge。
81. financial facts protected。
82. asset-specific privacy treatment完成。
83. audit de-identification overlay完成。
84. lifecycle journal append-only完成。
85. old restore privacy resurrection prevention完成。
86. routes完成。
87. permissions完成。
88. no data-admin wildcard。
89. integrity overview完成。
90. no integrity score。
91. rule catalog完成。
92. Online/Deep scans完成。
93. bounded scope完成。
94. finding lifecycle完成。
95. severity/repairability完成。
96. source-of-truth view完成。
97. critical finding banner完成。
98. repair plan完成。
99. forbidden repair types完成。
100. Human approval for financial repair完成。
101. repair verification完成。
102. accepted exception governance完成。
103. backup policy完成。
104. backup run/model完成。
105. completed/verified separation完成。
106. manifest immutable完成。
107. safe file metadata完成。
108. off-primary状态完成。
109. RPO posture完成。
110. restore drill完成。
111. drill vs production restore分离完成。
112. restore run完成。
113. DB restored intermediate semantics完成。
114. Recovery Mode effects完成。
115. barrier state完成。
116. restore stepper projection-only完成。
117. Redis snapshot non-authority完成。
118. market/account/order/fill/position/portfolio/governance matrix完成。
119. old backup Live state not restored active。
120. orphan external facts完成。
121. clientOrderId metadata完成。
122. lifecycle replay完成。
123. cutover preconditions完成。
124. cutover ≠ Live enable完成。
125. DR plans完成。
126. DR scenarios完成。
127. RPO/RTO evidence完成。
128. DR no liquidation/cancel-all完成。
129. Lifecycle inventory完成。
130. authority/sensitivity classes完成。
131. retention policies完成。
132. financial retention protections完成。
133. archive runs/bundles完成。
134. archive verification完成。
135. Archive ≠ Backup提示完成。
136. holds完成。
137. hold release no auto purge。
138. purge plan完成。
139. destructive Human approval完成。
140. no generic Delete Older Than X。
141. bounded/resumable purge完成。
142. purge verification完成。
143. Lifecycle Journal完成。
144. tombstones完成。
145. privacy actions完成。
146. asset-specific verification完成。
147. backup/privacy interaction完成。
148. APIs完成。
149. no generic repair API。
150. no Restore-And-Live endpoint。
151. GET read-only完成。
152. idempotency完成。
153. expected revisions/hashes完成。
154. unknown outcome safe handling完成。
155. capability DTOs完成。
156. SSE完成。
157. duplicate/out-of-order safe完成。
158. offline mutation disabled。
159. frontend structure完成。
160. filters/pagination完成。
161. bounded performance完成。
162. queue/workload isolation完成。
163. operation IDs完成。
164. indexes完成。
165. Redis non-authority完成。
166. audit mutations完成。
167. no sensitive audit payload完成。
168. accessibility完成。
169. mobile destructive action disabled。
170. no backup browser download。
171. Integrity backend tests完成。
172. no synthetic Fill test完成。
173. portfolio recompute test完成。
174. no direct balance edit test完成。
175. capital conservation test完成。
176. finding recovery/no auto restriction clear test完成。
177. critical finding tighten-only test完成。
178. Backup tests完成。
179. completed vs verified test完成。
180. manifest immutability test完成。
181. no secret manifest test完成。
182. Restore tests完成。
183. no auto Live restore test完成。
184. Redis rebuild test完成。
185. orphan fact test完成。
186. clientOrderId collision test完成。
187. lifecycle replay test完成。
188. restore barrier test完成。
189. cutover no Live test完成。
190. DR tests完成。
191. RPO/RTO miss tests完成。
192. DR no force liquidation test完成。
193. Lifecycle backend tests完成。
194. active hold test完成。
195. hold release test完成。
196. archive requirement test完成。
197. protected financial fact test完成。
198. audit de-identification test完成。
199. purge resume test完成。
200. purge verification test完成。
201. GET read-only tests完成。
202. idempotency tests完成。
203. concurrency tests完成。
204. permission tests完成。
205. PostgreSQL Testcontainers完成。
206. no H2完成。
207. Redis loss tests完成。
208. frontend Integrity tests完成。
209. frontend Repair tests完成。
210. frontend Backup tests完成。
211. frontend Restore tests完成。
212. frontend DR tests完成。
213. frontend Lifecycle tests完成。
214. sensitive render tests完成。
215. SSE tests完成。
216. accessibility tests完成。
217. Integrity Scan E2E完成。
218. Integrity Repair E2E完成。
219. No Synthetic Fill E2E完成。
220. Backup Verification E2E完成。
221. Restore Recovery Mode E2E完成。
222. Restore Orphan Fact E2E完成。
223. Restore Lifecycle Replay E2E完成。
224. DR Cutover E2E完成。
225. Hold/Purge E2E完成。
226. Archive Before Purge E2E完成。
227. Privacy Asset Treatment E2E完成。
228. Permission E2E完成。
229. SSE Resync E2E完成。
230. traceability登记完成。
231. documentation生成完成。
232. `mvn test`通过。
233. `mvn verify`通过。
234. frontend lint通过。
235. frontend typecheck通过。
236. frontend unit tests通过。
237. frontend build通过。
238. Playwright通过。

---

# 314. Final Constraint

Data Integrity 必须始终遵循：

```text
Rule
→ Scan
→ Finding
→ Source Of Truth
→ Repairability
→ Recovery / Typed Repair
→ Verification
→ Finding Recovery
```

绝不：

```text
Finding
→ arbitrary SQL
→ green
```

绝不：

```text
Missing Fill
→ create fake Fill
```

Financial repair 必须始终遵循：

```text
immutable authoritative facts
→ deterministic recompute
→ verification
```

绝不：

```text
expected balance
→ overwrite balance
```

Backup / Restore 必须始终遵循：

```text
Backup Run
→ immutable Manifest
→ Hash / Encryption / Off-Primary Verification
→ Restore Drill
```

而生产 Restore 必须：

```text
RECOVERY_MODE
→ Database Restore
→ Lifecycle Replay
→ Redis Rebuild
→ Market Reconciliation
→ Account Reconciliation
→ Order / Fill Recovery
→ Position Verification
→ Portfolio Recompute
→ Governance Verification
→ Integrity Scan
→ PostRestoreExecutionBarrier
→ Human Cutover
→ Fresh Production Readiness
→ Fresh Go-Live
```

绝不：

```text
Database Restore Complete
→ Live Enabled
```

DR 必须始终承认：

```text
QSP database may have stopped
while Exchange reality continued
```

因此：

```text
Database State
≠ Exchange Reality
```

Orphan external facts必须：

```text
detect
→ preserve
→ investigate/recover
```

绝不：

```text
discard
```

绝不：

```text
attach to current Champion by default
```

Lifecycle 必须始终遵循：

```text
Data Inventory
→ Classification
→ Retention Policy
→ Archive
→ Verification
→ Hold Check
→ Purge / Anonymize / De-identify
→ Lifecycle Journal
```

而 Restore 必须：

```text
Snapshot Restore
→ Lifecycle Journal Replay
```

从而保证：

```text
previously purged personal data
does not resurrect
```

必须始终成立：

```text
IntegrityFinding
= explicit consistency violation evidence

IntegrityRepairPlan
= typed governed repair, never arbitrary SQL

BackupManifest
= immutable verified operational recovery artifact

RestoreRun
= recovery workflow, not merely database import

PostRestoreExecutionBarrier
= hard production-side-effect barrier until governed cutover

DisasterRecoveryRun
= end-to-end recovery governance including external reality reconciliation

DataAsset
= classified governed data category

RetentionPolicy
= versioned lifecycle policy

ArchiveBundle
= immutable lifecycle archive, not backup

DataHold
= explicit blocker against destructive lifecycle action

PurgePlan
= bounded destructive action plan

LifecycleJournal
= append-only record used to preserve lifecycle effects across restore

PrivacyAction
= asset-specific privacy treatment, never blind deletion

Data Integrity / Backup / DR / Lifecycle Console
= evidence + governed recovery/destruction surface, never a database superuser console
```

只有当 QSP 能明确回答：

```text
这个Finding到底违反了哪条Integrity Rule？
它的source of truth是什么？
为什么Missing Fill不能直接Repair成一条新Fill？
为什么Portfolio差异应该重算而不是直接改余额？
Finding已经RECOVERED以后为什么Restriction还可能存在？
Backup到底只是完成了，还是已经hash verified / off-primary verified？
为什么Restore PostgreSQL以后仍然远远没有恢复交易现实？
Redis为什么可以重建而不是恢复成authority？
数据库回滚期间Exchange发生的新Order/Fill怎么被发现？
为什么restore以后clientOrderId仍不会撞到历史Exchange订单？
为什么DR cutover完成以后Live仍然必须关闭？
Archive为什么不是Backup？
Retention到期为什么不等于立刻Delete？
Hold为什么必须阻止Purge？
Privacy Request为什么不能盲删Order/Fill/Audit？
为什么旧Backup恢复以后已经Purge的数据不会重新出现？
```

QSP 才真正拥有一个可以支撑生产级一致性治理、灾难恢复和数据生命周期控制的 Data Integrity / Backup / DR / Lifecycle Governance Console。
