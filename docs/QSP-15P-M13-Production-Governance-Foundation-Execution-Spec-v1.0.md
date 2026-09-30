# QSP-15P M13 Production Governance Foundation Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M13 — Production Governance Foundation`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Primary Areas**: `infrastructure.release`, `infrastructure.deployment`, `infrastructure.database`, `infrastructure.jobs`, `infrastructure.observability`, `infrastructure.integrity`, `infrastructure.security`, `common.audit`, `common.config`, `common.api`, `common.database`, `common.jobs`, `common.release`, `common.lifecycle`  
> **Java Root Package**: `com.qsp`  
> **Goal**: 在 M0–M12 的功能、安全与研究能力已经完成的基础上，补齐“生产系统长期可运行、可恢复、可发布、可审计、可容量保护、可证据化”的治理底座，使 QSP 从“功能完整”进入“可进入正式 Operator Console、RC Acceptance 与最终 Go-Live Drill 的生产工程状态”。  
> **Primary Source Specs**:
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> **Deepening / Integration Specs**:
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15M-M10-Live-Safety-Foundation-Execution-Spec-v1.0.md`
> - `QSP-15N-M11-Controlled-Live-Execution-Spec-v1.0.md`
> - `QSP-15O-M12-AI-Research与Evolution-Execution-Spec-v1.0.md`
> **Entry Condition**: M12 已 `ACCEPTED`，且 M0–M12 regression green。  
> **Exit Intent**: M13 完成后，生产治理 authority、typed operations、evidence、resource isolation、release/config/job/API/data lifecycle/DR foundations 已稳定，M14 可以在这些 backend authorities 上构建 Operator Console；M15 才进行正式 RC System Acceptance / Evidence Pack；M16 才进行 Production Readiness & Go-Live Drill。  
> **Critical Boundary**: M13 可以实现 Production Readiness Review 的 backend evidence/readiness foundation，但 **不得执行真实 Production Go-Live**。正式 Guard ARM → Live ENABLE → observation drill 留给 M16。  
> **Production Default Remains**:
> ```text
> qsp.live-trading.enabled=false
> qsp.live.execution.enabled=false
> LiveTradingControl=DISABLED
> ProductionSideEffectGuard=BLOCKED
> ```

---

# 1. Objective

M13 的核心不是继续增加交易功能，而是把已有能力纳入统一生产治理：

```text
Software
→ immutable build identity
→ supply-chain evidence
→ ReleaseCandidate
→ governed Release

Configuration
→ typed catalog
→ immutable snapshot
→ activation
→ drift detection

Background Work
→ durable job
→ queue isolation
→ lease/fencing
→ bounded retry/recovery

API
→ stable contract
→ idempotency
→ optimistic concurrency
→ SSE resync

Database
→ workload admission
→ query identity
→ capacity evidence
→ protection

Data
→ retention
→ archive
→ purge/hold/privacy

Production Change
→ ChangeRequest
→ exact DeploymentPlan
→ backup/migration
→ deployment
→ post-deploy verification
→ Live still disabled

Failure
→ Incident / Restriction
→ rollback OR restore
→ recovery/reconciliation
→ fresh readiness

Readiness
→ exact production context
→ evidence
→ blockers
→ Human review
→ STOP before real Go-Live in M13
```

---

# 2. M13 Fundamental Separation

必须永久成立：

```text
Build
≠ Release

Release
≠ Deployment

Deployment
≠ Production Acceptance

Production Acceptance
≠ Production Readiness Review

Production Readiness Review
≠ Go-Live Approval

Go-Live Approval
≠ Guard ARM

Guard ARM
≠ Live ENABLE

Backup
≠ Archive

Archive
≠ Purge

Rollback
≠ Restore

Database Restore
≠ Trading Reality Restored

Config
≠ Strategy Config

Config
≠ RiskPolicy

Feature Flag
≠ LiveTradingControl

Feature Flag
≠ Kill Switch

Schedule
≠ Job

Job
≠ Attempt

Lease
≠ Exactly-Once

Retry
≠ Recovery

Generic Job Retry
≠ Order Retry

API Idempotency
≠ Exchange Idempotency

HTTP Timeout
≠ Server Did Nothing

DB Retry
≠ Order Retry

Performance
≠ Correctness

Benchmark PASS
≠ Production Capacity Proof

QualityGate PASS
≠ Human Approval

SBOM
≠ Security Guarantee

Tag
≠ Artifact Digest

Same Commit
≠ Same Build Artifact

Integrity Check
≠ Reconciliation
≠ Recovery
≠ Repair

Alert RECOVERED
≠ Incident RESOLVED
≠ Restriction CLEARED
≠ Live RE-ARMED
```

---

# 3. M13 Scope

M13 实现以下生产治理能力：

```text
Backup / Restore / DR
Release / Deployment / Change
Data Retention / Archive / Purge / Privacy
System Config / Feature Flags
Scheduler / Durable Jobs / Worker Isolation
API Contract / Idempotency / SSE Governance
Database Performance / Capacity
Testing Governance / Quality Gates
Performance Benchmark / Load Harness
Supply Chain / Build Reproducibility
Production Readiness Review foundation
Observability / Incident integration
Time / Clock governance integration
Operational Integrity integration
Production governance RBAC / Audit
```

---

# 4. Explicit Non-Goals

M13 不实现：

```text
full M14 Operator Console
M15 RC System Acceptance pipeline
M15 immutable Release Candidate Evidence Pack final workflow
M16 real Production Go-Live drill
automatic production launch
Kubernetes
GitOps controller
service mesh
multi-region active-active
auto DB failover cluster
automatic database downgrade
AI-driven production config/deploy/indexing
automatic CVE upgrade
automatic dependency bump
automatic rollback from one alert
generic shell deployment engine
arbitrary SQL admin console
public third-party API
Kafka
microservice split
```

---

# 5. M13 Work Units

M13 不允许一个大 Work Unit。

正式拆分：

```text
M13-W01 Backup / Restore / DR
M13-W02 Release / Deployment / Change Management
M13-W03 Data Retention / Archive / Privacy
M13-W04 System Config / Feature Flags
M13-W05 Scheduler / Durable Jobs / Worker Governance
M13-W06 API Contract / Idempotency / SSE Governance
M13-W07 Database Performance / Capacity Protection
M13-W08 Testing Governance / Quality Gates
M13-W09 Performance Benchmark / Load Testing
M13-W10 Dependency / Supply Chain / Reproducible Build
M13-W11 Production Governance Observability / Incident Integration
M13-W12 Production Readiness Review Foundation
M13-W13 Cross-Governance Integration / Restart / DR / Acceptance
M13-EXIT-B01 Milestone Exit Review
```

---

# 6. Recommended Batch Plan

```text
M13-W01-B01 Backup Policy / Backup Metadata
M13-W01-B02 Restore Plan / Recovery Mode
M13-W01-B03 Redis Rebuild / Reconciliation Gates
M13-W01-B04 Tombstone / Lifecycle Replay / DR Cutover Evidence

M13-W02-B01 Build Artifact / Release Candidate / Release Manifest
M13-W02-B02 ChangeRequest / Approval / DeploymentPlan
M13-W02-B03 Migration Plan / Deployment Lock / Controlled Restart
M13-W02-B04 Post-Deploy Verification / Rollback Compatibility

M13-W03-B01 Data Inventory / Classification / Retention Policy
M13-W03-B02 Archive Plan / Manifest / Verification
M13-W03-B03 Purge / Hold / Reference Protection
M13-W03-B04 Privacy / De-identification / Post-Restore Replay

M13-W04-B01 Config Catalog / Definition / Snapshot
M13-W04-B02 Activation / Rollback / Drift
M13-W04-B03 Feature Flag Definition / Evaluation / Safety Boundaries

M13-W05-B01 Job Registry / Queue / Job / Attempt
M13-W05-B02 Lease / Fencing / Worker Claim
M13-W05-B03 Retry / Recovery / Dead Letter
M13-W05-B04 Schedule / Misfire / Queue Isolation / Restart

M13-W06-B01 API Contract Catalog / OpenAPI
M13-W06-B02 Error / Decimal / Time / DTO Conventions
M13-W06-B03 HTTP Idempotency / Optimistic Concurrency
M13-W06-B04 Cursor / SSE Resume / Contract Diff

M13-W07-B01 DB Workload Registry / Admission
M13-W07-B02 Pool / Query / Transaction / Retry Policy
M13-W07-B03 Index / Query Plan / Lock / Deadlock Governance
M13-W07-B04 Capacity / WAL / Bloat / Redis / Safety Protection

M13-W08-B01 Requirement-Test Traceability / Risk Classes
M13-W08-B02 QualityGate / Flaky Governance / Test Evidence
M13-W08-B03 CI Gate Integration / Artifact-bound Evidence

M13-W09-B01 Benchmark Scenario / Workload / Environment Fingerprint
M13-W09-B02 Latency / Throughput / Goodput / Resource Evidence
M13-W09-B03 Stress / Soak / Backpressure / Regression Gate

M13-W10-B01 Dependency Graph / Lock / Repository Policy
M13-W10-B02 Build Input Manifest / BuildIdentity / Provenance
M13-W10-B03 SBOM / Vulnerability / License / Secret Scan
M13-W10-B04 Immutable Artifact Retention / Reproducibility / Rollback Bytes

M13-W11-B01 Operational Safety Detector integration
M13-W11-B02 Incident lifecycle / evidence / restrictions
M13-W11-B03 SLI/SLO foundation / missing-data INDETERMINATE semantics

M13-W12-B01 Readiness Requirement Catalog / Production Context
M13-W12-B02 Evidence Collectors / Freshness / Compatibility
M13-W12-B03 Blocker / Waiver / Review / Report
M13-W12-B04 GoLivePlan model only / Final Preflight dry-run contract

M13-W13-B01 Production Restart Governance
M13-W13-B02 Post-Deployment Safety Integration
M13-W13-B03 DR Cross-Governance Exercise
M13-W13-B04 M13 Integrated Acceptance

M13-EXIT-B01
```

---

# 7. Risk Classification

全部 M13 Work Units 至少：

```text
R2 HIGH
```

以下必须视为：

```text
R3 CRITICAL
```

```text
Backup / Restore / DR
Production deployment
DB migration
Durable job retry/fencing
API idempotency
Database external-side-effect retry
Retention purge
Supply-chain release identity
Readiness blockers
```

---

# 8. M13-W01 — Backup Policy

必须建立：

```text
BackupPolicy
BackupPlan
BackupRun
BackupArtifact
BackupManifest
BackupVerification
RestorePoint
```

---

# 9. Backup Identity

每次backup至少绑定：

```text
backupId
sourceEnvironment
databaseIdentity
schemaVersion
startedAt
completedAt
backupType
artifactRef
artifactDigest
encryptionMetadata
verificationStatus
policyVersion
```

---

# 10. Secret Boundary

Backup metadata可以存：

```text
SecretRef
```

不得存：

```text
secret plaintext
```

---

# 11. Backup Verification

至少验证：

```text
artifact exists
digest matches
manifest parseable
database identity
schema metadata
restore tooling compatibility
```

---

# 12. Backup PASS ≠ Restore PASS

必须有：

```text
actual restore test
```

证明。

---

# 13. Restore Plan

正式：

```text
RestorePlan
├── sourceBackupId
├── targetEnvironment
├── expectedSchema
├── artifact/build requirements
├── tombstoneReplayRef
├── reconciliationPlan
├── verificationPlan
├── cutoverPlan
└── planHash
```

---

# 14. Restore Enters RECOVERY_MODE

数据库恢复后：

```text
RECOVERY_MODE
```

必须默认：

```text
LiveTradingControl=DISABLED
ProductionSideEffectGuard=BLOCKED
new entry blocked
```

---

# 15. Database Restore ≠ Trading Reality Restored

恢复后必须重新验证：

```text
Market
Exchange account
Orders
Fills
Positions
Portfolio
Capital reservations
Risk reservations
Champion
Config
Credentials metadata
Clock
Integrity
Lifecycle tombstones
```

---

# 16. Redis Restore

Redis不是authority。

DR流程：

```text
discard/rebuild
```

而不是：

```text
restore stale Redis snapshot and trust it
```

---

# 17. Exchange Truth After Restore

必须：

```text
query Exchange
→ reconcile
→ recover UNKNOWN / non-terminal Orders
→ import authoritative Fills
```

---

# 18. clientOrderId Collision Safety

恢复旧DB后：

```text
future clientOrderId generation
```

不得与恢复点以后已在Exchange出现的logical identities发生可预测collision。

必须通过：

```text
namespace + stable Order identity + recovery/reconciliation safeguards
```

验证。

---

# 19. Tombstone / Lifecycle Replay

Post-restore必须重放：

```text
privacy deletion/de-identification tombstones
retention restrictions
lifecycle journals
```

避免：

```text
deleted/de-identified metadata resurrection
```

---

# 20. PostRestoreExecutionBarrier

明确：

```text
RESTORE
→ verification
→ reconciliation
→ integrity
→ lifecycle replay
→ Human cutover approval
```

之前：

```text
no production mutation
```

---

# 21. DR Cutover

M13只实现：

```text
typed cutover readiness + approval contract
```

不做M16 Go-Live。

---

# 22. M13-W02 — Build Identity

必须复用M0/M12N：

```text
SourceRevision
BuildInputManifest
BuildIdentity
ArtifactDigest
BuildProvenance
SBOMRef
```

---

# 23. Release Candidate

至少：

```text
releaseCandidateId
buildIdentity
artifactDigests
schemaMigrationSet
configCompatibility
qualityEvidenceRefs
performanceEvidenceRefs
supplyChainEvidenceRefs
status
candidateHash
```

---

# 24. Release

Human-approved：

```text
exact artifact set
```

不是：

```text
Git branch
Git tag only
Docker tag only
```

---

# 25. Immutable Artifact Identity

Production必须使用：

```text
exact digest
```

不得：

```text
latest
stable
production
```

作为identity。

---

# 26. Same Commit ≠ Same Artifact

重新build：

```text
new BuildIdentity
new artifact digest
```

即使source revision相同。

---

# 27. ChangeRequest

至少：

```text
changeRequestId
changeType
environment
releaseRef nullable
configBundleRef nullable
reason
riskClass
impact
rollbackPlanRef
requestedBy
status
createdAt
rowVersion
```

---

# 28. Change Types

至少：

```text
APPLICATION_RELEASE
CONFIG_CHANGE
DATABASE_MIGRATION
HOTFIX
ROLLBACK
RESTORE
MAINTENANCE
```

---

# 29. Human Approval

Production-sensitive：

```text
HUMAN only
```

AI/AUTOMATION不能approve。

---

# 30. DeploymentPlan

immutable：

```text
deploymentPlanId
changeRequestId
environment
releaseDigestSet
configFingerprint
schemaFrom
schemaTo
migrationPlan
backupRequirement
steps
verificationChecks
rollbackPlan
planHash
```

---

# 31. No Arbitrary Shell Plan

Deployment steps必须typed。

禁止：

```text
shell="..."
```

作为通用step。

---

# 32. Deployment Lock

每environment：

```text
one active deployment
```

---

# 33. Controlled Restart

V1正式：

```text
Live disabled
→ maintenance/restriction
→ backup
→ migrate if required
→ stop app
→ deploy exact artifact
→ start
→ startup recovery
→ post-deploy verification
```

---

# 34. Migration

必须：

```text
Flyway explicit/versioned
```

禁止：

```text
automatic repair
production ad-hoc SQL
AI SQL
```

---

# 35. Migration Compatibility

至少分类：

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
ROLLBACK_COMPATIBLE
RESTORE_REQUIRED
INDETERMINATE
```

---

# 36. Application Rollback

不等于：

```text
database downgrade
```

---

# 37. Rollback Bytes

必须使用：

```text
retained exact previous artifact
```

禁止：

```text
checkout old commit
rebuild
call it same release
```

---

# 38. Post-Deploy Verification

至少：

```text
artifact digest
build identity
schema version
config fingerprint
Flyway state
startup health
Clock
account/reconciliation
integrity
critical jobs
DB capacity
Redis rebuild/health
Live still disabled
Guard blocked
```

---

# 39. Deployment Must Stale Prior Readiness

部署后：

```text
old ProductionReadiness evidence stale
```

---

# 40. M13-W03 — Data Inventory

必须建立所有durable data asset catalog。

至少分类：

```text
Market
Trading
Portfolio
Research
AI
Audit
Identity metadata
Operational logs
Metrics
Traces
Release evidence
Job history
Config history
Backup metadata
```

---

# 41. Unknown Durable Table

如果无DataAsset descriptor：

```text
Retention policy validation FAIL
```

---

# 42. Retention Policy

immutable version：

```text
RetentionPolicyVersion
```

---

# 43. Data Lifecycle

正式：

```text
HOT
WARM
ARCHIVE_CANDIDATE
ARCHIVED
PURGE_CANDIDATE
PURGED
HELD
```

按formal spec实际枚举调整，但语义不得混淆。

---

# 44. Archive

必须：

```text
ArchivePlan
→ ArchiveBundle
→ ArchiveManifest
→ checksum/digest verification
```

---

# 45. Archive ≠ Backup

Archive用于：

```text
lifecycle
historical access
```

Backup用于：

```text
recovery
```

---

# 46. Purge Preconditions

至少：

```text
retention expired
policy allows purge
archive verified if archive-first
no legal/governance hold
no active reference protection
no operational recovery dependency
fresh revalidation
```

---

# 47. Financial Facts Protection

不得purge：

```text
Order/Fill/Position/Strategy lineage
```

如果仍被：

```text
active/open/recoverable state
```

引用。

---

# 48. Purge Journal

每次：

```text
scope
policy
cutoff
manifest refs
tombstones
row counts
hash
```

持久化。

---

# 49. Privacy

Personal data处理：

```text
EXPORT
RECTIFY
RESTRICT
DE_IDENTIFY
DELETE_ELIGIBLE
```

---

# 50. Privacy Must Not Rewrite Economics

禁止：

```text
modify Order quantity
modify Fill fee
modify PnL
```

---

# 51. Research / AI Retention

建议：

```text
raw prompt/response shorter
curated ResearchArtifact / Memory longer
```

按RetentionPolicy配置。

---

# 52. M13-W04 — Config Catalog

所有governed runtime config：

```text
registered in ConfigCatalog
```

---

# 53. ConfigDefinition

至少：

```text
key
type
scope
category
sensitivity
mutability
reloadMode
required
defaultPolicy
validation
owner
definitionHash
```

---

# 54. Config Source Precedence

必须：

```text
deterministic
documented
```

---

# 55. ConfigSnapshot

immutable：

```text
revision
values
sources
definitionHashes
fingerprint
activatedAt
```

---

# 56. Secret Values Excluded

Config fingerprint可包括：

```text
SecretRef identity
```

不能包括plaintext。

---

# 57. Dynamic Activation

必须：

```text
validate all
→ atomic snapshot activation
```

不能逐key半更新。

---

# 58. Coherent Revision

一个request/use case：

```text
one config revision
```

不能执行中途读到另一revision。

---

# 59. Strategy Runtime

不得：

```text
ad-hoc read mutable system config mid evaluation
```

---

# 60. Feature Flag

独立：

```text
FeatureFlagDefinition
FeatureFlagVersion
FeatureFlagEvaluation
```

---

# 61. Feature Flag Hard Ceiling

Feature Flag永远不能：

```text
enable Live
bypass Risk
clear restriction
arm Guard
approve Promotion
grant permission
reveal secret
```

---

# 62. Config Drift

比较：

```text
expected ConfigSnapshot / deployment bundle
vs
runtime effective config
```

结果：

```text
NONE
DRIFT
INDETERMINATE
```

---

# 63. Drift Must Not Auto-Fix

---

# 64. M13-W05 — JobDefinition

code-first registry：

```text
JobDefinition
```

至少：

```text
jobType
payloadSchema
queueClass
retryClass
timeoutPolicy
handlerRef
actorCapability
definitionHash
```

---

# 65. Durable Queue Authority

```text
PostgreSQL
```

不是Redis。

---

# 66. Canonical Separation

```text
Schedule
≠ Job
≠ Attempt
```

---

# 67. Job Retry Class

至少：

```text
SAFE
CONDITIONAL
NEVER
```

---

# 68. Exchange Mutation Retry

```text
submit = NEVER
cancel = NEVER
```

generic retry。

UNKNOWN进入：

```text
domain recovery
```

---

# 69. BackgroundJob

至少：

```text
jobId
jobType
payload
payloadSchemaVersion
idempotencyKey
queueClass
state
availableAt
deadline nullable
createdAt
rowVersion
```

---

# 70. JobAttempt

append-only：

```text
attemptNo
workerId
fencingToken
startedAt
completedAt
result
failureCode
```

---

# 71. Lease

必须：

```text
leaseUntil
fencingToken
```

---

# 72. Lease Expired ≠ Worker Dead

旧worker提交结果时必须检查：

```text
fencingToken still current
```

---

# 73. Queue Classes

至少：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
```

---

# 74. Queue Isolation

```text
LIVE_CRITICAL
> RECOVERY
> OPERATIONAL
> RESEARCH
> MAINTENANCE
```

研究不能饿死Recovery。

---

# 75. Misfire Policy

每Schedule显式：

```text
SKIP
FIRE_ONCE
DOMAIN_RECONCILE
```

如formal 12H还有其他typed值则沿用。

---

# 76. Trading Misfire

绝不能：

```text
catch up historical BUY
```

---

# 77. No @Scheduled Long Work

`@Scheduled`最多：

```text
enqueue durable work / trigger evaluator
```

---

# 78. No commonPool Durable Work

---

# 79. Job Actor

SYSTEM job不得继承Human发起人的全部权限。

---

# 80. M13-W06 — API Contract Catalog

所有 `/api/v1` endpoint进入：

```text
API Contract Catalog
```

---

# 81. DTO Only

controller不得返回：

```text
jOOQ record
domain aggregate
internal entity
```

---

# 82. Decimal Convention

金融Decimal：

```text
JSON string
```

---

# 83. Time Convention

```text
ISO-8601 UTC
```

---

# 84. Error Envelope

统一：

```text
errorCode
message
requestId
correlationId
timestamp
details
```

无stack/raw SQL/secret。

---

# 85. HTTP Idempotency

生产mutation必须明确定义。

---

# 86. Same Key Same Request

```text
same logical result
```

---

# 87. Same Key Different Request

```text
409 / typed conflict
```

---

# 88. PostgreSQL Idempotency

不能只在：

```text
browser
Redis
memory
```

---

# 89. Layered Idempotency

```text
HTTP key
≠ domain command id
≠ job idempotency
≠ clientOrderId
≠ exchangeTradeId
```

---

# 90. Optimistic Concurrency

mutable governance resources：

```text
revision / ETag / If-Match / expectedRevision
```

---

# 91. Cursor Pagination

默认：

```text
cursor
deterministic sort
tie-breaker
supporting index
```

---

# 92. No Giant Count

列表默认不：

```text
COUNT(*) huge tables
```

---

# 93. SSE

```text
versioned projection events
Last-Event-ID
bounded replay
REST resync
```

---

# 94. SSE Connected ≠ Synced

---

# 95. OpenAPI Diff

CI保存baseline并检测breaking contract。

---

# 96. M13-W07 — DB Workload Classes

正式：

```text
LIVE_CRITICAL
RECOVERY
OPERATIONAL
RESEARCH
MAINTENANCE
MIGRATION
```

---

# 97. DatabaseOperationRegistry

关键SQL operation必须注册：

```text
operationId
ownerModule
workloadClass
operationType
transactionMode
timeoutPolicy
retryPolicy
requiredIndexes
```

---

# 98. Stable Query ID

metrics使用：

```text
operationId
```

不使用：

```text
raw SQL
SQL literals
```

---

# 99. Workload Admission

```text
maxConcurrentOperations
queueWaitTimeout
admissionMode
```

---

# 100. V1 Connection Model

```text
one bounded primary HikariCP
+
application-level workload admission
```

不提前做多DataSource。

---

# 101. Pool Headroom

必须为：

```text
migration/admin/monitoring/emergency
```

保留连接。

---

# 102. Query/Transaction Budgets

按workload：

```text
statement timeout
lock timeout
transaction age
```

---

# 103. Network In Transaction

继续强约束：

```text
no external network in DB transaction
```

---

# 104. DB Retry Classes

```text
READ_ONLY
INTERNAL_IDEMPOTENT
EXTERNAL_SIDE_EFFECT_BOUNDARY
NON_RETRYABLE
```

---

# 105. External Side Effect DB Retry

```text
NEVER
```

---

# 106. No Global @Retryable

---

# 107. Lock Order

关键Trading/Portfolio/Risk transaction必须一致。

---

# 108. Critical Index Catalog

至少：

```text
Order recovery
Fill identity
Job claim
API idempotency
Position exit
Market kline range
Cursor pagination
```

---

# 109. Query Plan Evidence

registered critical queries至少可生成：

```text
schema version
dataset profile
plan summary
indexes
statistics state
```

---

# 110. Capacity Snapshot

至少：

```text
DB size
table/index size
free disk
WAL
pool saturation
slow queries
bloat
autovacuum health
job backlog
archive backlog
Redis memory/evictions
```

---

# 111. Capacity Pressure

```text
NORMAL
WARNING
HIGH
CRITICAL
UNKNOWN
```

---

# 112. Pressure Protection

先：

```text
throttle Research
pause Maintenance
```

必要时：

```text
12D detector
→ 10D restriction
```

---

# 113. Capacity Recovery

不自动：

```text
re-enable Live
clear restriction
```

---

# 114. M13-W08 — Quality Risk Classes

正式：

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
Q3_LOW
```

---

# 115. Q0 Examples

至少：

```text
Order ambiguity
Fill idempotency
Position accounting
Capital reservation
PnL
Risk
Kill Switch
Reconciliation
UNKNOWN recovery
Guard
Backup/Restore
DR
RBAC
Secrets
API idempotency
Job fencing
```

---

# 116. Requirement → Test Traceability

正式：

```text
Formal Requirement
→ Test Obligation
→ Test Layer
→ Fixture/Harness
→ Evidence
→ QualityGate
```

---

# 117. No Coverage Score Shortcut

不能：

```text
90% coverage → quality PASS
```

---

# 118. Flaky Test

不能：

```text
retry until green
```

---

# 119. Quarantine

必须：

```text
owner
reason
expiry
risk
replacement evidence
```

---

# 120. Quality Evidence

绑定：

```text
source revision
artifact digest
environment
test suite version
```

---

# 121. QualityGate

```text
PASS
FAIL
INDETERMINATE
```

需要理由/evidence。

---

# 122. QualityGate ≠ Human Approval

---

# 123. M13-W09 — Performance Scenario

至少：

```text
scenarioId
version
riskClass
workloadModel
datasetProfile
environmentRequirements
warmupPolicy
measurementPolicy
correctnessAssertions
budgetPolicy
scenarioHash
```

---

# 124. Performance Types

```text
BENCHMARK
LOAD
STRESS
SOAK
```

明确分离。

---

# 125. Evidence

必须：

```text
artifact
config
environment
dataset
workload
warmup
measurement window
```

全部绑定。

---

# 126. Metrics

至少：

```text
p50
p95
p99
throughput attempted
accepted
completed
failed
goodput
resource metrics
```

---

# 127. Correctness During Load

必须继续断言：

```text
no duplicate Fill
no duplicate order
no lost job
no incorrect PnL
no stale-worker completion
```

---

# 128. Load Generator Saturation

需要被检测。

不能把client瓶颈当server capacity。

---

# 129. Stress

必须：

```text
bounded ramp
safety cutoff
cooldown
```

---

# 130. Soak

必须检查：

```text
memory
threads
connections
queues
Redis keys
DB sessions
```

无无限增长。

---

# 131. Performance Baseline

immutable once accepted。

---

# 132. Incompatible Evidence

```text
INDETERMINATE
```

不能PASS。

---

# 133. M13-W10 — Dependency Graph

Backend：

```text
Maven resolved dependency graph
```

Frontend：

```text
package-lock authority
```

---

# 134. No Dynamic Production Dependency

禁止：

```text
SNAPSHOT
unlocked npm
latest tool image
curl|sh unpinned installer
```

生产build。

---

# 135. BuildInputManifest

至少：

```text
source revision
dirty state
JDK
Maven wrapper
Node/npm
dependency locks
container base digests
build flags
environment-relevant inputs
manifestHash
```

---

# 136. BuildIdentity

一个具体build执行：

```text
buildIdentityId
inputManifestHash
artifactDigests
startedAt
completedAt
builder identity
provenanceRef
```

---

# 137. SBOM

必须artifact-bound。

---

# 138. Vulnerability / License / Secret Scan

ReleaseCandidate之前运行。

---

# 139. Scan PASS ≠ Absolute Security

---

# 140. Dependency Exception

必须：

```text
explicit
Human-governed
expiry
scope
mitigation
```

不能hidden PASS。

---

# 141. Critical Integrity Mismatch

不可waive。

---

# 142. Artifact Retention

已Release artifact必须：

```text
exact bytes retained
```

支持rollback/DR。

---

# 143. Reproducibility

目标至少：

```text
backend jar meaningful reproducibility
frontend dist meaningful reproducibility
```

若某metadata导致byte-diff，必须记录解释并有stable semantic evidence。

---

# 144. Promotion Across Environments

```text
same artifact digest
```

不rebuild。

---

# 145. M13-W11 — Observability Integration

必须把以下治理事件进入统一事件/incident体系：

```text
backup failure
restore verification failure
deployment failure
config drift
job dead letter
DB critical pressure
supply-chain gate failure
archive/purge failure
API idempotency anomaly
readiness evidence failure
```

---

# 146. Detector

Safety-critical事实直接：

```text
authoritative detector
→ restriction / incident
```

不能等metric scrape。

---

# 147. Alert vs Incident

继续：

```text
Alert RECOVERED
≠ Incident RESOLVED
```

---

# 148. Missing SLI

如果关键观测缺失：

```text
INDETERMINATE
```

不是healthy。

---

# 149. Incident Timeline

append-only。

---

# 150. Restriction Recovery

incident/condition恢复：

```text
restriction remains until governed clear/re-arm
```

---

# 151. M13-W12 — ProductionReadinessContext

至少绑定：

```text
environmentId
Release
Deployment
artifact digests
BuildIdentity
schema version
ConfigSnapshot
RiskPolicy
Champion
exchange account
credential metadata health
market readiness
account reconciliation
order recovery state
clock health
integrity
DB capacity
Redis health
backup/DR evidence
observability
incidents
quality
performance
supply chain
```

---

# 152. Context Hash

必须canonical。

---

# 153. ReadinessRequirementCatalog

versioned。

---

# 154. Requirement Result

至少：

```text
PASS
FAIL
INDETERMINATE
STALE
WAIVED
NOT_APPLICABLE
```

---

# 155. No Aggregate Score

禁止：

```text
96 / 100 readiness
```

---

# 156. Non-Waivable Blockers

至少：

```text
UNKNOWN Order
artifact digest mismatch
critical integrity finding
reconciliation inconsistent
unsafe clock
production credential mismatch
critical DB capacity
missing production release identity
```

按12P正式catalog实现。

---

# 157. Readiness Evidence

必须：

```text
typed
hash-bound
freshness-aware
context-compatible
```

---

# 158. Static vs Dynamic Evidence

至少区分：

```text
STATIC
DYNAMIC
DEPLOYMENT_BOUND
RESTART_BOUND
CONFIG_BOUND
RISK_BOUND
CHAMPION_BOUND
```

---

# 159. Evidence Freshness

每类独立。

---

# 160. ProductionReadinessReview

至少：

```text
reviewId
contextHash
catalogVersion
evidenceSnapshotId
blockers
waivers
decision
reviewedBy
reviewedAt
reviewHash
```

---

# 161. Review Decision

```text
APPROVED
REJECTED
HOLD
```

如12P canonical枚举不同，服从12P。

---

# 162. Human Review

Production approval：

```text
HUMAN only
```

---

# 163. Waiver

只允许：

```text
explicitly waivable requirement
Human
expiry
compensating controls
context hash
```

---

# 164. Critical Unknowns

不能generic waive。

---

# 165. GoLivePlan Model

M13可以建立：

```text
plan structure
activation steps
abort conditions
observation plan
plan hash
```

但：

```text
execution disabled in M13
```

---

# 166. FinalPreFlight Dry-Run

M13实现：

```text
collect/evaluate exact fresh state
→ PASS/FAIL/INDETERMINATE
```

但不：

```text
ARM Guard
ENABLE Live
```

---

# 167. M16 Boundary

真实：

```text
Guard ARM
→ verify
→ Live ENABLE
→ observation
```

只在M16 Go-Live Drill。

---

# 168. Readiness Report

M13生成：

```text
ProductionReadinessReport JSON/Markdown
```

报告不是authority，DB records才是。

---

# 169. M13-W13 — Production Restart Governance

每次production restart：

```text
Live effective disabled
Guard blocked
fresh clock
fresh account/reconciliation
job recovery
order recovery
integrity
DB capacity
config fingerprint
runtime artifact identity
```

---

# 170. Restart Must Not

```text
reuse old READY
auto arm Guard
auto enable Live
auto clear restrictions
```

---

# 171. Deployment + Restart

部署后顺序：

```text
startup
→ recover jobs
→ recover Orders
→ reconcile
→ Clock
→ Integrity
→ Capacity
→ Config
→ runtime identity
→ PostDeploymentVerification
```

---

# 172. DR Integrated Exercise

Fake/staging：

```text
backup
→ restore isolated environment
→ RECOVERY_MODE
→ Redis rebuild
→ tombstone replay
→ order/account reconciliation
→ integrity
→ readiness blocked
→ Human cutover evidence
```

不需要真钱。

---

# 173. Cross-Governance Invariant

任何一个：

```text
deployment
restore
config activation
risk change
Champion change
critical incident
credential rotation
```

若影响Readiness context：

```text
old readiness approval becomes stale
```

---

# 174. APIs — Production Governance

所有接口 `/api/v1`。

---

# 175. Backup / DR APIs

只允许typed：

```http
GET  /api/v1/operations/backups
GET  /api/v1/operations/backups/{id}
GET  /api/v1/operations/restores/{id}
POST /api/v1/operations/backup-requests
POST /api/v1/operations/restore-plan-requests
POST /api/v1/operations/restore-verification-requests
```

Production restore执行若实现，必须Human + strong governance；M13 acceptance使用non-production。

---

# 176. Release APIs

```http
GET  /api/v1/releases
GET  /api/v1/releases/{id}
GET  /api/v1/deployments
GET  /api/v1/deployments/{id}
POST /api/v1/release-candidates
POST /api/v1/change-requests
POST /api/v1/deployment-plan-requests
POST /api/v1/deployment-requests
POST /api/v1/rollback-plan-requests
```

---

# 177. Config APIs

```http
GET  /api/v1/config/catalog
GET  /api/v1/config/snapshots
GET  /api/v1/config/drift
POST /api/v1/config/change-sets
POST /api/v1/config/activation-requests
```

无generic unsafe PATCH。

---

# 178. Jobs APIs

```http
GET /api/v1/operations/jobs
GET /api/v1/operations/jobs/{id}
GET /api/v1/operations/job-schedules
POST /api/v1/operations/jobs/{id}/recovery-requests
```

External mutation job不得有generic Retry按钮/API。

---

# 179. API Governance APIs

contract metadata可read-only：

```http
GET /api/v1/system/api-contracts
GET /api/v1/system/api-contracts/compatibility
```

---

# 180. DB Capacity APIs

read-only为主：

```http
GET /api/v1/system/database/capacity
GET /api/v1/system/database/operations
GET /api/v1/system/database/query-plans
GET /api/v1/system/redis/capacity
```

破坏性maintenance不做generic endpoint。

---

# 181. Retention APIs

```http
GET  /api/v1/data-lifecycle/policies
GET  /api/v1/data-lifecycle/archive-runs
GET  /api/v1/data-lifecycle/purge-runs
GET  /api/v1/data-lifecycle/holds
POST /api/v1/data-lifecycle/archive-plan-requests
POST /api/v1/data-lifecycle/purge-plan-requests
POST /api/v1/data-lifecycle/hold-requests
```

---

# 182. Readiness APIs

M13：

```http
GET  /api/v1/operations/production-readiness
GET  /api/v1/operations/production-readiness/reviews
POST /api/v1/operations/production-readiness/review-requests
POST /api/v1/operations/production-readiness/preflight-requests
```

M13不得暴露可工作的：

```http
POST /go-live/execute
POST /guard/arm
POST /live/enable
```

作为新捷径。

---

# 183. Mutation API Requirements

统一：

```text
authorization
Human-only where required
Idempotency-Key
expectedRevision
reason
AuditActorSnapshot
stable error
```

---

# 184. No Generic Admin Endpoint

禁止：

```text
/admin/sql
/admin/shell
/admin/set-status
/admin/retry-anything
```

---

# 185. Required Persistence

M13建议新增/完善：

```text
backup_policy
backup_run
backup_artifact
restore_plan
restore_run
restore_verification
dr_cutover_record

release_candidate
release
release_manifest
change_request
change_approval
deployment_plan
deployment_run
deployment_step
rollback_plan
rollback_run

data_asset_descriptor
retention_policy_version
lifecycle_evaluation
archive_plan
archive_run
archive_manifest
purge_plan
purge_run
data_hold
privacy_action

config_definition
config_snapshot
config_activation
config_drift
feature_flag_definition
feature_flag_version

job_definition_registry_meta
background_job
job_attempt
job_schedule_version
scheduled_occurrence
job_dead_letter

api_contract_version
api_idempotency_record
sse_event_catalog_version

database_operation_descriptor
query_plan_evidence
database_capacity_snapshot
redis_capacity_snapshot

quality_gate_run
quality_evidence_ref
performance_scenario
performance_run
performance_evidence
performance_baseline

build_input_manifest
build_identity
build_provenance
sbom_record
supply_chain_scan
dependency_exception
artifact_registry_record

production_readiness_review
readiness_evidence_snapshot
readiness_requirement_result
readiness_waiver
go_live_plan
final_preflight_snapshot
```

只存governance metadata，不复制domain authority。

---

# 186. No Duplicate Authority

例如：

```text
readiness table
```

不能复制：

```text
Order status
Position status
RiskPolicy content
Champion state
```

只存ref/hash/snapshot evidence。

---

# 187. Required Documentation

至少：

```text
docs/operations/BACKUP-RESTORE-DR.md
docs/operations/RELEASE-DEPLOYMENT.md
docs/operations/DATA-LIFECYCLE.md
docs/operations/CONFIG-FEATURE-FLAGS.md
docs/operations/JOBS-WORKERS.md
docs/api/API-CONVENTIONS.md
docs/api/IDEMPOTENCY.md
docs/api/SSE.md
docs/operations/DATABASE-CAPACITY.md
docs/quality/TESTING-STRATEGY.md
docs/quality/PERFORMANCE-TESTING.md
docs/operations/SUPPLY-CHAIN.md
docs/operations/PRODUCTION-READINESS.md
```

已有则更新。

---

# 188. Required Runbooks

至少：

```text
docs/runbooks/BACKUP-AND-RESTORE.md
docs/runbooks/DISASTER-RECOVERY.md
docs/runbooks/PRODUCTION-DEPLOYMENT.md
docs/runbooks/DATABASE-MIGRATION.md
docs/runbooks/APPLICATION-ROLLBACK.md
docs/runbooks/CONFIG-DRIFT.md
docs/runbooks/DATA-RETENTION-OPERATIONS.md
docs/runbooks/ARCHIVE-VERIFY-AND-REHYDRATE.md
docs/runbooks/DATA-PURGE.md
docs/runbooks/JOB-DEAD-LETTER.md
docs/runbooks/API-IDEMPOTENCY-UNKNOWN.md
docs/runbooks/SSE-RESYNC.md
docs/runbooks/DATABASE-CAPACITY-PRESSURE.md
docs/runbooks/QUERY-PLAN-REGRESSION.md
docs/runbooks/SUPPLY-CHAIN-EXCEPTION.md
docs/runbooks/PRODUCTION-READINESS-REVIEW.md
```

---

# 189. Required Tests — Backup / DR

```text
BackupManifestHashTest
BackupVerificationTest
RestoreIsolatedDatabaseTest
RestoreEntersRecoveryModeTest
RestoreLiveDisabledTest
RestoreGuardBlockedTest
RedisRebuildTest
PostRestoreAccountReconciliationTest
PostRestoreOrderRecoveryTest
PostRestoreIntegrityTest
PostRestoreLifecycleTombstoneReplayTest
RestoreDoesNotAutoLiveTest
DRCutoverHumanOnlyTest
```

---

# 190. Tests — Release / Deployment

```text
ArtifactDigestIdentityTest
SameCommitDifferentBuildIdentityTest
NoLatestProductionArtifactTest
ReleaseManifestHashTest
DirtyBuildProductionRejectTest
ChangeRequestHumanApprovalTest
AiDeploymentApprovalDeniedTest
DeploymentPlanImmutableTest
DeploymentLockIT
NoArbitraryShellDeploymentTest
FlywayExplicitMigrationTest
FlywayAutoRepairForbiddenTest
ControlledRestartTest
PostDeployArtifactVerificationTest
PostDeployConfigVerificationTest
PostDeployLiveDisabledTest
RollbackUsesRetainedArtifactTest
RollbackNoDbDowngradeTest
RestoreRequiredRoutingTest
```

---

# 191. Tests — Data Lifecycle

```text
DataAssetRegistryCompletenessTest
UnknownDurableTableFailsPolicyTest
RetentionPolicyImmutableTest
ArchiveManifestTest
ArchiveChecksumTest
ArchiveIdempotencyTest
PurgeHoldProtectionTest
PurgeActivePositionProtectionTest
PurgeRecoverableOrderProtectionTest
PurgeIdempotencyTest
PrivacyDoesNotRewriteEconomicsTest
PostRestoreTombstoneReplayTest
```

---

# 192. Tests — Config

```text
ConfigCatalogUnknownKeyTest
RequiredProductionConfigMissingTest
ConfigSnapshotHashTest
AtomicConfigActivationIT
RequestCoherentConfigRevisionTest
FeatureFlagCannotEnableLiveTest
FeatureFlagCannotBypassRiskTest
FeatureFlagCannotArmGuardTest
ConfigDriftTest
ConfigDriftNoAutoRepairTest
SecretExcludedFromFingerprintTest
```

---

# 193. Tests — Jobs

```text
JobSurvivesRestartIT
JobAtLeastOnceTest
JobLeaseTest
LeaseExpiryOldWorkerStillAliveTest
FencingRejectsStaleCompletionTest
JobIdempotencyTest
SafeRetryTest
ConditionalRetryTest
NeverRetryTest
OrderSubmitGenericRetryForbiddenTest
OrderCancelGenericRetryForbiddenTest
ResearchQueueCannotStarveRecoveryTest
MisfireSkipTest
MisfireFireOnceTest
TradingCatchupForbiddenTest
DeadLetterTest
JobActorCeilingTest
RedisLossJobQueueSafeTest
```

---

# 194. Tests — API

```text
NoDomainEntityApiExposureArchitectureTest
DecimalStringApiTest
UtcInstantApiTest
StableErrorEnvelopeTest
IdempotencySameKeySamePayloadIT
IdempotencySameKeyDifferentPayloadIT
IdempotencyRestartIT
HttpTimeoutDoesNotCreateSecondCommandTest
ETagConflictTest
CursorDeterministicTest
SseResumeTest
SseGapRestResyncTest
OpenApiBreakingDiffTest
SecretResponseScanTest
```

---

# 195. Tests — Database

```text
DatabaseOperationRegistryTest
StableQueryIdTest
PoolBoundedTest
ReservedHeadroomTest
ResearchAdmissionTest
MaintenanceAdmissionTest
LiveCriticalAdmissionTest
StatementTimeoutByWorkloadTest
LockTimeoutTest
NoNetworkInsideTransactionArchitectureTest
ExternalSideEffectDbRetryNeverTest
SafeSqlStateRetryTest
CriticalIndexPresenceTest
CursorIndexTest
DeadlockEvidenceTest
CapacityPressureTest
CapacityRestrictionReduceOnlyTest
CapacityRecoveryNoRearmTest
RedisEvictionRebuildTest
```

---

# 196. Tests — Quality Governance

```text
Q0RequirementTraceabilityTest
QualityEvidenceArtifactBindingTest
QualityGatePassTest
QualityGateFailTest
QualityGateIndeterminateTest
FlakyTestNoAutoRetryPolicyTest
QuarantineExpiryTest
CoverageNotGateByItselfTest
```

---

# 197. Tests — Performance

```text
PerformanceScenarioHashTest
EnvironmentFingerprintTest
WarmupExcludedTest
TailLatencyEvidenceTest
ThroughputCompletedVsAcceptedTest
GoodputTest
CorrectnessUnderLoadTest
LoadGeneratorSaturationDetectionTest
StressSafetyCutoffTest
SoakNoUnboundedGrowthTest
CompatibleBaselineComparisonTest
IncompatibleEvidenceIndeterminateTest
ResearchLoadDoesNotStarveRecoveryTest
```

---

# 198. Tests — Supply Chain

```text
DependencyLockTest
NoSnapshotDependencyTest
BuildInputManifestHashTest
BuildIdentityTest
ArtifactDigestTest
SbomArtifactBindingTest
VulnerabilityGateTest
LicenseGateTest
ArtifactSecretScanTest
DependencyExceptionExpiryTest
SameArtifactAcrossEnvironmentTest
RollbackNoRebuildTest
RegistryDigestVerificationTest
```

---

# 199. Tests — Readiness Foundation

```text
ProductionContextHashTest
EvidenceFreshnessTest
EvidenceCompatibilityTest
UnknownOrderNonWaivableTest
DigestMismatchNonWaivableTest
CriticalIntegrityNonWaivableTest
ReconciliationStaleTest
ClockStaleTest
DbCapacityCriticalTest
ReadinessNoAggregateScoreTest
HumanReviewOnlyTest
AiReadinessApprovalDeniedTest
WaiverExpiryTest
ContextChangeStalesReviewTest
DeploymentStalesReviewTest
RiskPolicyChangeStalesReviewTest
ChampionChangeStalesReviewTest
ConfigChangeStalesReviewTest
FinalPreflightDryRunTest
M13GoLiveExecutionDisabledTest
```

---

# 200. Cross-Governance Tests

必须：

```text
Deployment → Live remains disabled
Restore → Live remains disabled
Config drift → readiness stale/block
DB critical pressure → research throttled first
DB critical unrecovered → safety restriction
Job retry cannot resubmit UNKNOWN Order
Retention cannot purge UNKNOWN recovery evidence
Supply-chain digest mismatch blocks readiness
Quality FAIL blocks release/readiness
Performance incompatible evidence not PASS
Incident recovered does not clear restriction
Readiness approved context change makes approval stale
```

---

# 201. Testcontainers

至少：

```text
PostgreSQL 18.x
Redis 8.x
```

覆盖：

```text
jobs
idempotency
config activation
deployment locks
capacity snapshots
retention
readiness
restore metadata
```

---

# 202. No H2 Sole Proof

---

# 203. Performance Harness Must Not Hit Production

---

# 204. Production Credentials Must Not Enter Tests

---

# 205. Quality Evidence

所有test/performance/supply-chain evidence应绑定：

```text
BuildIdentity
artifact digest
source revision
test environment fingerprint
```

---

# 206. M13 Requirement Catalog

至少登记：

```text
QSP-15P-REQ-001 M13 must complete production lifecycle governance before M14/M15/M16 consume those authorities

QSP-15P-REQ-002 database restore must always enter RECOVERY_MODE and must not be treated as trading reality restored

QSP-15P-REQ-003 post-restore LiveTradingControl must remain disabled and ProductionSideEffectGuard blocked until governed recovery/readiness completes

QSP-15P-REQ-004 Redis must remain rebuildable/non-authoritative during restore and DR

QSP-15P-REQ-005 post-restore recovery must reconcile Exchange Orders/Fills/Account/Positions/Portfolio and replay lifecycle tombstones before cutover

QSP-15P-REQ-006 production software identity must use immutable artifact digests/build identity rather than Git commit or mutable tags

QSP-15P-REQ-007 same source revision rebuilt again must create a distinct BuildIdentity unless exact bytes/provenance prove the same retained artifact

QSP-15P-REQ-008 production deployment must use exact previously validated artifact bytes and must not rebuild source on the production host

QSP-15P-REQ-009 deployment/change approval must be Human-governed; AI_SESSION/AUTOMATION must not approve production deployments

QSP-15P-REQ-010 deployment must not enable Live, arm Guard, approve Promotion, activate RiskPolicy or mutate credential secrets

QSP-15P-REQ-011 database migration must be explicit/versioned Flyway work and automatic Flyway repair/ad-hoc AI SQL must be forbidden

QSP-15P-REQ-012 application rollback must remain separate from database downgrade and must use retained exact prior artifact bytes

QSP-15P-REQ-013 all durable QSP data tables/assets must participate in explicit lifecycle classification and unknown durable assets must fail retention-policy completeness checks

QSP-15P-REQ-014 retention/archive/purge/privacy must preserve active/recoverable trading, Position, Strategy lineage and economic facts

QSP-15P-REQ-015 archive bundles must be manifest/digest verifiable and archive must remain distinct from Backup

QSP-15P-REQ-016 destructive purge must require policy, hold, archive/reference/operational protection and fresh eligibility checks

QSP-15P-REQ-017 post-restore lifecycle replay must prevent privacy/purge tombstone resurrection

QSP-15P-REQ-018 all governed runtime config must be registered in ConfigCatalog and unknown/missing critical production config must fail closed

QSP-15P-REQ-019 dynamic config activation must be validated and atomic at ConfigSnapshot revision boundaries

QSP-15P-REQ-020 Feature Flags must never replace/bypass StrategyVersion, RiskPolicy, LiveTradingControl, Kill Switch, RBAC, Guard or Promotion authority

QSP-15P-REQ-021 config drift must be detectable and must not be silently auto-corrected

QSP-15P-REQ-022 durable jobs must use PostgreSQL as source of truth and assume at-least-once execution

QSP-15P-REQ-023 Schedule/Job/Attempt and Retry/Recovery must remain distinct concepts

QSP-15P-REQ-024 job leases must use fencing so stale workers cannot commit completion after ownership loss

QSP-15P-REQ-025 generic job retry must never automatically retry ambiguous Exchange submit/cancel operations

QSP-15P-REQ-026 worker/DB resource isolation must protect LIVE_CRITICAL and RECOVERY capacity from RESEARCH/MAINTENANCE saturation

QSP-15P-REQ-027 generic scheduler misfire catch-up must never reconstruct historical trading decisions

QSP-15P-REQ-028 public APIs must expose versioned DTO contracts, Decimal strings, UTC time and stable machine-readable errors

QSP-15P-REQ-029 HTTP idempotency must be PostgreSQL durable and must remain distinct from domain/job/exchange/Fill idempotency

QSP-15P-REQ-030 same Idempotency-Key with a different canonical request must be rejected rather than executed again

QSP-15P-REQ-031 API timeout/disconnect must not be interpreted as proof that a production command had no effect

QSP-15P-REQ-032 mutable governance resources must use optimistic concurrency/revision semantics where stale writes are unsafe

QSP-15P-REQ-033 SSE must be versioned, bounded and support REST resync after gaps rather than implying exactly-once delivery

QSP-15P-REQ-034 PostgreSQL must remain authoritative and Redis only rebuildable optimization/cache

QSP-15P-REQ-035 database workload admission/pool/query concurrency must be bounded and critical workloads must have reserved headroom

QSP-15P-REQ-036 generic database retry must never replay an external side-effect boundary

QSP-15P-REQ-037 network calls must not be held inside long business database transactions

QSP-15P-REQ-038 critical query/index contracts and stable operation IDs must be registered and observable without raw SQL/literal high-cardinality metrics

QSP-15P-REQ-039 capacity protection must first reduce RESEARCH/MAINTENANCE load and any Live restriction must use the existing reduce-only safety chain

QSP-15P-REQ-040 database/capacity recovery must not automatically clear restrictions or enable Live

QSP-15P-REQ-041 every Q0 safety invariant must have automated test obligations/evidence and coverage percentage alone must never determine QualityGate PASS

QSP-15P-REQ-042 flaky tests must not be retried until green and any quarantine must be explicit/owned/time-bounded

QSP-15P-REQ-043 performance evidence must bind exact artifact/config/environment/workload/dataset and must include tail latency, completed work and correctness

QSP-15P-REQ-044 incompatible or missing performance evidence must be INDETERMINATE rather than PASS

QSP-15P-REQ-045 performance/load/stress/soak tests must never use production trading credentials or place production real-money orders

QSP-15P-REQ-046 build inputs/dependency resolution must be locked/traceable and production dependencies/tools must not rely on mutable/dynamic latest identities

QSP-15P-REQ-047 every release artifact must have artifact-bound SBOM/provenance and vulnerability/license/secret-scan evidence or an explicit governed exception where allowed

QSP-15P-REQ-048 rollback/DR must retrieve retained exact artifact bytes instead of rebuilding old source

QSP-15P-REQ-049 production governance incidents/restrictions must keep alert recovery, incident resolution, restriction clearance and Live re-arm as separate transitions

QSP-15P-REQ-050 ProductionReadinessContext must bind exact release/deployment/artifact/config/schema/risk/champion/account/runtime evidence

QSP-15P-REQ-051 readiness evidence must be typed/hash-bound/freshness-aware and any critical context drift must stale prior approval

QSP-15P-REQ-052 Readiness must not use aggregate scores that allow many PASS items to offset a single non-waivable blocker

QSP-15P-REQ-053 UNKNOWN Order, artifact mismatch and other non-waivable critical blockers must not be converted to PASS by generic waiver

QSP-15P-REQ-054 ProductionReadinessReview approval must require authorized HUMAN actor and AI/SYSTEM/AUTOMATION must not approve production readiness

QSP-15P-REQ-055 M13 may implement GoLivePlan/FinalPreflight data models and dry-run evaluation but must not execute production Guard ARM or Live ENABLE

QSP-15P-REQ-056 deployment/restore/restart/config/risk/champion/critical incident changes affecting readiness must invalidate/stale old production readiness evidence as defined by policy

QSP-15P-REQ-057 all production-sensitive governance APIs must be typed, idempotent where required, revision-aware and audited rather than generic status mutation endpoints

QSP-15P-REQ-058 M13 must provide runbooks and automated exercises for deployment/rollback/restore/job/API/capacity/data lifecycle/supply-chain/readiness failure paths

QSP-15P-REQ-059 M0–M12 regression, Spring Modulith architecture checks, security boundaries and no-production-side-effect acceptance must remain green

QSP-15P-REQ-060 Codex may mark M13 READY_FOR_REVIEW but must not self-declare M13 ACCEPTED or execute Production Go-Live
```

建议全部 Q0/Q1，具体风险按12K catalog登记。

---

# 207. Rejection Conditions — DR

任一：

```text
restore → Live enabled
restore → trust Redis
restore → skip Exchange reconciliation
restore → skip tombstone replay
restore → reuse old readiness
```

拒绝。

---

# 208. Rejection — Release

```text
docker latest as identity
git commit only as artifact identity
production rebuild
Flyway auto repair
rollback rebuilds old source
deployment auto enables Live
```

---

# 209. Rejection — Lifecycle

```text
purge active Position lineage
purge UNKNOWN recovery evidence
privacy rewrites PnL
archive without checksum
backup used as archive
```

---

# 210. Rejection — Config

```text
feature flag bypasses risk
feature flag enables Live
unknown production key silently accepted
partial config activation
secret in fingerprint
```

---

# 211. Rejection — Jobs

```text
lease == exactly once
timeout == safe retry
generic retry Exchange submit
research queue starves recovery
missed cron replays BUY
Redis queue authority
```

---

# 212. Rejection — API

```text
domain entity returned directly
financial JSON number
HTTP timeout creates new command
Idempotency-Key reused with changed payload
controller directly calls BinanceExecutionGateway
```

---

# 213. Rejection — Database

```text
unbounded pool
network in transaction
global @Retryable around trading
raw SQL metric labels
capacity recovery auto re-enables Live
```

---

# 214. Rejection — Quality / Performance

```text
test retry until green
coverage% treated correctness
performance average-only PASS
incompatible benchmark marked PASS
load test uses production account
```

---

# 215. Rejection — Supply Chain

```text
missing SBOM
missing provenance
mutable tag treated digest
old release rollback by rebuild
AI approves dependency exception
```

---

# 216. Rejection — Readiness

```text
readiness score averages blockers away
UNKNOWN Order waived
old review survives deployment/context drift
AI approves readiness
M13 executes real production Go-Live
```

---

# 217. M13 Integrated Demo

必须在non-production/staging/fake environment展示：

```text
BuildIdentity
→ immutable artifact digest
→ SBOM / provenance
→ ReleaseCandidate
→ Quality/Performance/SupplyChain evidence
→ Release
→ ChangeRequest
→ DeploymentPlan
→ backup
→ migration
→ controlled restart
→ recovery
→ post-deploy verification
→ ProductionReadinessReview
→ FinalPreflight dry-run
→ STOP
```

最终：

```text
Guard remains BLOCKED
Live remains DISABLED
```

---

# 218. DR Demo

```text
backup
→ restore
→ RECOVERY_MODE
→ Redis rebuild
→ tombstone replay
→ Exchange/account reconciliation
→ integrity
→ readiness blocked until full evidence
```

---

# 219. Job Failure Demo

```text
worker claims job
→ lease expires
→ second worker claims with new fencing token
→ first worker returns late
```

结果：

```text
stale completion rejected
```

---

# 220. Ambiguous Exchange Job Demo

```text
submit worker timeout
→ job RECOVERY_REQUIRED
→ Order UNKNOWN
```

不：

```text
job retry placement
```

---

# 221. DB Pressure Demo

```text
Research saturation
→ Research admission throttled
→ Recovery continues
```

严重：

```text
CRITICAL DB pressure
→ direct safety restriction
```

恢复：

```text
restriction not auto-cleared
```

---

# 222. Supply Chain Demo

```text
same commit
→ two builds
→ two BuildIdentity records
→ exact artifact digests
```

Release只引用被验证的确切digest。

---

# 223. Readiness Drift Demo

```text
Readiness Review APPROVED
→ ConfigSnapshot changes
```

结果：

```text
old review STALE
```

---

# 224. Full Verification

必须实际执行：

```text
cd unx
./mvnw verify
```

如frontend/governance UI已有变更：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
```

有Playwright则运行对应E2E。

---

# 225. Supply Chain Verification

至少实际生成或验证：

```text
dependency tree / lock state
artifact digest
SBOM
provenance/build metadata
vulnerability/license scan result
secret scan result
```

如果外部scanner当前不可用：

```text
NOT RUN / BLOCKED
```

不得fake PASS。

---

# 226. Performance Verification

至少：

```text
representative bounded scenarios
```

若重型soak无法在Codex环境执行：

```text
NOT RUN
```

并给出：

```text
exact command / harness
```

但不得自行waive required release gate。

---

# 227. Backup/Restore Verification

至少在：

```text
isolated Testcontainers / staging-compatible environment
```

执行真实backup/restore path或等价production tooling exercise。

不能只mock SQL dump metadata。

---

# 228. Documentation Tracking

更新：

```text
AGENTS.md
PROJECT_STATUS.md
docs/implementation/MILESTONE-PLAN.md
docs/implementation/WORK-QUEUE.md
docs/implementation/WORK-UNIT-LOG.md
docs/implementation/RISK-REGISTER.md
docs/implementation/KNOWN-DEVIATIONS.md
```

---

# 229. AGENTS Minimum Additions

```text
Build != Release != Deployment != Production Acceptance != Readiness != Go-Live.
Production artifact identity is exact digest, never mutable tag.
Same commit rebuilt is a new BuildIdentity unless exact retained bytes are reused.
Deployment never enables Live or arms Guard.
Restore always enters RECOVERY_MODE and requires fresh reconciliation/integrity/lifecycle replay.
Redis is never restore/business authority.
Backup != Archive != Purge.
Feature Flag never replaces Live/Risk/RBAC/Promotion/Guard.
Schedule != Job != Attempt; Lease != exactly-once.
Generic job retry never resubmits ambiguous Exchange mutation.
HTTP idempotency != Exchange idempotency.
HTTP timeout != server did nothing.
No external network call inside long DB transaction.
DB retry never retries external side effect.
Research/Maintenance cannot starve Live/Recovery DB/job capacity.
Quality coverage percentage does not prove correctness.
Performance PASS does not prove correctness or production capacity.
SBOM/provenance are artifact-bound release evidence.
Rollback uses retained exact bytes, not rebuild.
Readiness uses typed blockers/evidence, never aggregate score.
M13 does not execute real production Go-Live.
```

---

# 230. PROJECT_STATUS

```text
Current Milestone: M13
```

---

# 231. Completion Report

Codex必须输出：

```text
Milestone: M13
State:
Source Revision:
Build Identity:

Backup / DR:
- policy:
- backup artifact:
- verification:
- restore plan:
- RECOVERY_MODE:
- Redis rebuild:
- reconciliation:
- integrity:
- tombstone replay:
- cutover evidence:
- no auto Live:

Release:
- BuildIdentity:
- artifact digests:
- ReleaseCandidate:
- Release:
- manifests:
- immutable bytes:
- environment promotion:

Change / Deployment:
- ChangeRequest:
- risk classification:
- approval:
- DeploymentPlan:
- deployment lock:
- migration:
- controlled restart:
- post-deploy verification:
- Live remains disabled:
- rollback:
- restore routing:

Data Lifecycle:
- inventory:
- classification:
- retention policies:
- archive:
- manifest verification:
- purge:
- holds:
- privacy:
- post-restore replay:

Config:
- catalog:
- snapshot:
- activation:
- reload:
- fingerprint:
- drift:
- feature flags:
- safety ceilings:

Jobs:
- registry:
- queues:
- Job:
- Attempt:
- lease:
- fencing:
- retries:
- recovery:
- dead letter:
- schedule:
- misfire:
- queue isolation:
- restart:

API Governance:
- contract catalog:
- OpenAPI:
- DTO:
- decimal/time:
- errors:
- idempotency:
- concurrency:
- cursor:
- SSE:
- diff gate:

Database:
- operation registry:
- workload admission:
- pool:
- timeouts:
- retries:
- lock order:
- indexes:
- query plans:
- capacity:
- WAL/bloat:
- Redis:
- restrictions:

Testing Governance:
- Q0/Q1:
- requirement traceability:
- flaky:
- quarantine:
- QualityGate:
- artifact binding:

Performance:
- scenarios:
- workload:
- environment fingerprint:
- latency:
- throughput:
- goodput:
- correctness:
- stress:
- soak:
- baseline:
- regression:

Supply Chain:
- locks:
- repositories:
- BuildInputManifest:
- provenance:
- SBOM:
- vulnerabilities:
- licenses:
- secret scan:
- exceptions:
- retained artifacts:
- reproducibility:

Observability / Incident:
- detectors:
- incidents:
- restriction integration:
- missing SLI:
- evidence:

Production Readiness:
- requirement catalog:
- context:
- context hash:
- evidence:
- freshness:
- blockers:
- waivers:
- review:
- report:
- GoLivePlan model:
- FinalPreflight dry-run:
- real Go-Live execution disabled:

Cross-Governance:
- restart:
- deployment staleness:
- config staleness:
- risk/champion staleness:
- DR exercise:
- restrictions:
- no auto re-arm:

Tests:
- DR:
- release:
- lifecycle:
- config:
- jobs:
- API:
- DB:
- quality:
- performance:
- supply chain:
- readiness:
- Testcontainers:
- architecture:
- security:
- regression:

Verification:
- backend:
- frontend:
- performance:
- supply-chain:
- backup/restore:
- results:

QSP-15P Requirements:
- covered:
- missing:
- indeterminate:

Known Deviations:
- ...

Deferred To M14:
- complete Operator Console presentation/workflows

Deferred To M15:
- RC system acceptance / traceability / Evidence Pack

Deferred To M16:
- real Production Readiness & Go-Live Drill
- Guard ARM / Live ENABLE / observation sequence

Blockers:
- ...

Recommended Next:
- M14 Operator Console Core

Ready For Review:
- YES / NO
```

---

# 232. Final Acceptance Criteria

M13 完成必须证明：

```text
Backup verified
Restore tested
Restore enters RECOVERY_MODE
Redis rebuildable
Post-restore reconciliation works
Post-restore lifecycle replay works

Artifact digest authority
Build provenance
Release governance
Deployment typed
Rollback exact bytes
Migration controlled
Live remains disabled after deployment

Retention governed
Archive verifiable
Purge protected
Privacy does not rewrite economics

Config typed/versioned
Activation atomic
Drift visible
FeatureFlag cannot bypass safety

Jobs durable
Lease/fencing safe
Queue isolation
Generic retry cannot resubmit Exchange mutation
Misfire cannot replay trading decisions

API versioned
DTO-only
Decimal/time conventions
HTTP idempotency durable
Concurrency guarded
SSE resumable/resyncable

DB workload isolation
bounded pool
safe retry classes
critical indexes
capacity pressure visible
Research/Maintenance yield before Recovery
Recovery does not auto Live

Q0 test traceability
flaky governance
artifact-bound QualityGate

Performance scenarios
tail latency/goodput
correctness under load
bounded stress/soak
compatible regression evidence

Locked dependencies
BuildInputManifest
SBOM
provenance
vulnerability/license/secret scans
retained immutable artifacts

Readiness context exact
fresh typed evidence
non-waivable blockers
Human review only
context changes stale old review
M13 preflight dry-run only
no real production Guard ARM
no real production Live ENABLE
```

---

# 233. Final Constraint

M13 的本质是让 QSP 从：

```text
“功能上能运行”
```

进入：

```text
“生产上可治理、可解释、可恢复、可验证”
```

因此所有生产变更必须能回答：

```text
运行的到底是哪一个 artifact digest？
它由什么 source/toolchain/dependencies 构建？
SBOM 和 provenance 是什么？
谁批准了 release？
部署的 exact plan 是什么？
schema 怎样变化？
配置 exact fingerprint 是什么？
是否备份？
失败如何 rollback？
rollback 为什么不是 DB downgrade？
restore 为什么不是 trading reality restored？
恢复后 Exchange truth 如何 reconcile？
旧 privacy tombstone 为什么不会复活？
后台任务为什么不会因 lease timeout 重复产生经济副作用？
Research backlog 为什么不会挤死 Order Recovery？
HTTP timeout 为什么不会制造第二条 command？
DB deadlock 为什么不会导致 Exchange order 再发一次？
Capacity pressure时先牺牲谁？
Performance变快是否仍保持相同经济语义？
旧release为什么可以用exact bytes回滚？
Readiness review检查的是哪个 exact release/config/schema/risk/champion/account？
任何关键context变化后旧approval为什么立刻失效？
```

M13 必须坚持：

```text
Backup ≠ Archive ≠ Purge
Build ≠ Release ≠ Deployment
Deployment ≠ Production Acceptance
Production Acceptance ≠ Readiness
Readiness ≠ Go-Live
```

并且最终停在：

```text
ProductionReadinessReview
→ FinalPreflight dry-run
→ STOP
```

真正：

```text
Guard ARM
→ Live ENABLE
→ observation
```

留给 M16。

这样 M14 的 Operator Console 才不是“前端自己猜状态”，而是只展示和调用已经稳定存在的 backend authority；M15 才能对完整系统进行 RC Acceptance；M16 才能进行正式的 Go-Live Drill。
