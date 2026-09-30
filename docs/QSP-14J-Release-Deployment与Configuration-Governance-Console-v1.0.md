# QSP-14J Release / Deployment 与 Configuration Governance Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Release / Deployment / Change Management / Configuration / Feature Flag / Production Readiness / Go-Live Governance  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/release/releases`
> - `/release/releases/:releaseId`
> - `/release/changes`
> - `/release/changes/:changeRequestId`
> - `/release/deployments`
> - `/release/deployments/:deploymentId`
> - `/release/configuration`
> - `/release/configuration/changes/:configChangeSetId`
> - `/release/feature-flags`
> - `/release/migrations`
> - `/release/readiness`
> - `/release/go-live`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
> - `QSP-12G-System-Configuration与Feature-Flag-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12J-Database-Performance与Capacity-Planning-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14B-Operator-Dashboard与Global-System-Status-v1.0.md`
> - `QSP-14E-Risk-Reconciliation与Live-Safety-Operations-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`

---

# 1. Objective

Release / Deployment 区域是 QSP 最容易因为“方便”而突破生产治理边界的地方。

Operator 必须能回答：

```text
现在生产运行的是哪个Release？
这个Release对应哪个SourceRevision和Image Digest？
这个Release Candidate通过了哪些Quality Gate？
某个Change Request到底包含Application、Schema还是Config变更？
当前Deployment Plan是否仍然和实际环境一致？
部署前Backup是否足够新？
Flyway migration是否已经显式执行？
这个Migration是BACKWARD_COMPATIBLE还是FORWARD_ONLY？
部署以后为什么Production Acceptance变成STALE？
为什么Deployment Success以后仍然不能直接Enable Live？
当前ConfigSnapshot revision/hash是什么？
某个ConfigChangeSet到底改了什么？
这个配置项是DYNAMIC还是RESTART_REQUIRED？
当前是否有Config Drift？
Feature Flag为什么不能拿来代替Live enable？
Rollback能不能直接回旧Application？
当前Schema是否还兼容旧版本Application？
什么时候应该Rollback，什么时候必须Forward Fix，什么时候必须走Restore/DR？
Go-Live Approval通过以后，为什么仍然需要单独执行Live Enable？
```

因此本规格建立：

```text
Source Revision
→ Build Artifact
→ Release Candidate
→ Quality Evidence
→ Release
→ Change Request
→ Deployment Plan
→ Pre-Deployment Checks
→ Backup
→ Migration
→ Deployment
→ Reconciliation / Verification
→ Production Acceptance
→ Production Readiness
→ Go-Live Governance
→ Guard / Live Enable
```

配置链：

```text
ConfigDefinition
→ ConfigChangeSet
→ Validation
→ Approval
→ Atomic Activation
→ ConfigSnapshot
→ Module Convergence
→ Drift Detection
```

Feature Flag链：

```text
FeatureFlagDefinition
→ Flag Version
→ Approval
→ Activation
→ Deterministic Evaluation
→ Retirement
```

核心原则：

> **Release Console 负责把“构建、发布、变更、部署、配置、迁移、验收、Go-Live”分成清晰且可审计的治理步骤，而不是把它们压缩成一个“Deploy to Production”按钮。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Build
≠ Release

Release
≠ Deployment

Deployment
≠ Production Acceptance

Deployment Success
≠ Live Ready

Live Ready
≠ Live Enabled

Go-Live Approval
≠ Live Enabled

ProductionSideEffectGuard ARMED
≠ Live Enabled

Application Rollback
≠ Database Rollback

Rollback
≠ Restore

Forward Fix
≠ Rollback

Migration
≠ Deployment

Migration Applied
≠ Application Compatible

Backup Created
≠ Restore Verified

Change Request
≠ Deployment Plan

Change Approved
≠ Deployment Executed

Release Candidate
≠ Released Artifact

Release
≠ Strategy Promotion

Strategy Promotion
≠ Deployment

System Config
≠ Strategy Config

System Config
≠ RiskPolicy

System Config
≠ LiveTradingControl

System Config
≠ OperationalRestriction

Feature Flag
≠ Live Enable

Feature Flag
≠ Kill Switch

Feature Flag
≠ Risk Limit

Feature Flag
≠ Strategy Promotion

Feature Flag
≠ RBAC

Feature Flag
≠ Security Boundary

Config Activation
≠ Deployment

Config Rollback
≠ Revision Rewind

Config Drift
≠ Config Change

Technical Live Flag
≠ LiveTradingControl

Environment Variable
≠ Secret Store

ConfigSnapshot Hash
≠ Build Artifact Digest

Maintenance Mode
≠ Live Disabled

Live Disabled
≠ Maintenance Mode

Production Readiness
≠ Production Acceptance

Production Acceptance
≠ Permanent Certification

Release Revoked
≠ Running Deployment Automatically Removed

Deploy Old Application
≠ Safe Rollback

Migration Forward-Only
≠ Reversible

Database Restore
≠ Application Rollback
```

---

# 3. Core Invariants

必须永久成立：

```text
frontend
must not build production artifacts

frontend
must not mutate production source code

frontend
must not invoke arbitrary shell

frontend
must not invoke arbitrary SQL

frontend
must not execute arbitrary Flyway repair

frontend
must not set arbitrary environment variables

frontend
must not directly mutate Actuator /env

frontend
must not directly call Docker daemon with arbitrary commands

frontend
must not choose arbitrary image tag without digest

frontend
must not enable Live after deployment

frontend
must not arm Guard after deployment

frontend
must not approve its own Change Request

frontend
must not infer migration compatibility

frontend
must not infer rollback safety

frontend
must not infer Config convergence

frontend
must not infer Production Readiness

frontend
must not use Feature Flag as authorization

frontend
must not use Feature Flag to alter Strategy BUY/SELL semantics

frontend
must not mutate RiskPolicy through generic config

frontend
must not mutate LiveTradingControl through generic config

frontend
must not mutate Credential Secret through generic config

frontend
must not silently overwrite Config Drift

frontend
must not create implicit last-write-wins config updates

backend
must bind deployment to exact artifact digest

backend
must bind approved change to exact changeHash

backend
must bind deployment plan to exact environment state

backend
must validate migration compatibility before production execution

backend
must require current revision/hash for config mutation

backend
must make config activation atomic

backend
must preserve monotonically increasing config revision

backend
must preserve previous config history

backend
must invalidate Production Acceptance after relevant deployment/config/schema change

backend
must not automatically enable Live after deployment

backend
must not automatically clear restriction after deployment

backend
must not automatically arm Guard after deployment

backend
must fail closed on UNKNOWN production compatibility

all production-sensitive mutations
must be typed, permissioned, idempotent, revision/hash-bound and audited
```

---

# 4. Scope

本规格定义：

```text
Release Candidate List / Detail
Release List / Detail
Quality Evidence View
Change Request List / Detail
Change Approval
Deployment Plan
Pre-Deployment Checks
Maintenance / Live Safety Integration
Backup Requirement
Migration Plan / Execution State
Deployment Execution / Verification
Rollback Planning / Execution Boundary
Configuration Catalog
Config Snapshot
Config ChangeSet
Config Activation
Config Convergence
Config Drift
Feature Flag Catalog
Feature Flag Activation / Retirement
Production Acceptance
Production Readiness
Go-Live Review
Guard / Live Enable Handoff
Permissions
REST / SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
arbitrary CI/CD pipeline designer
Kubernetes deployment dashboard
SSH terminal
shell console
SQL console
Docker command console
Flyway repair button
automatic blue/green deployment
automatic canary deployment
automatic database downgrade
automatic Live enable after deploy
automatic rollback based only on SLO
generic config key/value editor
generic JSON config blob editor
feature-flag percentage rollout
feature-flag user targeting
feature-flag strategy semantics
one-click deploy-and-trade
```

---

# 6. Routes

正式：

```text
/release/releases
/release/releases/:releaseId
/release/changes
/release/changes/:changeRequestId
/release/deployments
/release/deployments/:deploymentId
/release/configuration
/release/configuration/changes/:configChangeSetId
/release/feature-flags
/release/migrations
/release/readiness
/release/go-live
```

Route names：

```text
release.releases
release.releaseDetail
release.changes
release.changeDetail
release.deployments
release.deploymentDetail
release.configuration
release.configChangeDetail
release.featureFlags
release.migrations
release.readiness
release.goLive
```

---

# 7. Permissions

按 canonical catalog 复用 12E / 12G / 12P：

```text
RELEASE_READ
RELEASE_CREATE_CANDIDATE
RELEASE_APPROVE

CHANGE_READ
CHANGE_REQUEST_CREATE
CHANGE_APPROVE
CHANGE_FREEZE_OVERRIDE

DEPLOYMENT_READ
DEPLOYMENT_EXECUTE
ROLLBACK_EXECUTE

CONFIG_READ
CONFIG_CHANGE_CREATE
CONFIG_CHANGE_APPROVE
CONFIG_ACTIVATE
CONFIG_ROLLBACK

FEATURE_FLAG_READ
FEATURE_FLAG_CREATE
FEATURE_FLAG_APPROVE
FEATURE_FLAG_ACTIVATE
FEATURE_FLAG_RETIRE

MIGRATION_EXECUTE
MAINTENANCE_MANAGE

PRODUCTION_READINESS_READ
PRODUCTION_ACCEPTANCE_SIGNOFF
GO_LIVE_APPROVE
LIVE_ENABLE
```

实际命名以 12A / 12E / 12G / 12P canonical catalog 为准。

---

# 8. No Generic Release Superuser

禁止：

```text
RELEASE_ADMIN_ALL
DEPLOY_EVERYTHING
FORCE_PRODUCTION
```

---

# 9. Separation Of Duties

至少概念上分离：

```text
Release creation
Change approval
Deployment execution
Migration execution
Config approval
Config activation
Production acceptance
Go-Live approval
Live enable
```

---

# 10. SYSTEM_ADMIN

继续遵：

```text
SYSTEM_ADMIN
≠ implicit deployment/release/live superuser
```

---

# 11. `/release/releases`

职责：

```text
Release Candidate / Release inventory
```

---

# 12. Build Artifact

正式 artifact至少：

```text
artifactId
sourceRevision
buildArtifactDigest
imageDigest
sbomRef
buildProvenanceRef
qualityEvidenceRef
createdAt
```

---

# 13. Tag Is Not Identity

生产部署必须以：

```text
imageDigest
```

为权威。

---

# 14. No `latest`

UI不得提供：

```text
latest
```

作为 production artifact selector。

---

# 15. Release Candidate

```text
ReleaseCandidateView
├── releaseCandidateId
├── sourceRevision
├── artifactRef
├── artifactDigest
├── imageDigest
├── state
├── qualityGateState
├── qualityEvidenceRef
├── securityEvidenceRef
├── sbomRef
├── createdAt
├── createdBy
└── candidateHash
```

---

# 16. Candidate State

至少：

```text
DRAFT
VALIDATING
READY
REJECTED
RELEASED
SUPERSEDED
```

---

# 17. Release

```text
ReleaseView
├── releaseId
├── releaseCandidateId
├── version
├── artifactDigest
├── imageDigest
├── sourceRevision
├── status
├── releasedAt
├── releasedBy
├── releaseHash
└── revokedAt nullable
```

---

# 18. Release Status

至少：

```text
APPROVED
ACTIVE
RETIRED
REVOKED
```

以 12E 正式模型。

---

# 19. Revoked Release

不能用于：

```text
new deployment
```

但已运行实例不会因为 UI状态而神奇消失。

---

# 20. Release List Columns

至少：

```text
Release
Source Revision
Image Digest
Quality State
Security State
Released At
Status
Current Deployment Count
Current Production?
```

---

# 21. Release Detail

Sections：

```text
Identity
Source Revision
Artifacts
Build Provenance
SBOM
Quality Evidence
Security Evidence
Release State
Deployment History
Change Requests
Revocation
Audit
```

---

# 22. Build Provenance

必须能回答：

```text
exact source revision
dirty build?
build tool versions
base image identity
dependency evidence
artifact digest
```

---

# 23. Dirty Production Build

必须：

```text
REJECTED / not releasable
```

---

# 24. Build Once, Promote Same Artifact

UI必须显示同一 digest跨环境 promotion。

---

# 25. No Rebuild Per Environment

---

# 26. Quality Evidence

复用 12K：

```text
QualityEvidenceBundle
```

---

# 27. Quality PASS

表示：

```text
software quality gate passed
```

不表示：

```text
Production Acceptance
Live ready
Live enabled
```

---

# 28. Security Evidence

包括：

```text
dependency scan
secret scan
SBOM
known waiver refs
```

---

# 29. Waiver

如果存在：

必须显示：

```text
scope
reason
approvedBy
expiresAt
```

---

# 30. Expired Waiver

不能继续视为有效 PASS。

---

# 31. `/release/changes`

职责：

```text
production Change Request governance
```

---

# 32. Change Types

正式：

```text
APPLICATION_RELEASE
CONFIG_CHANGE
SCHEMA_MIGRATION
INFRASTRUCTURE_CONFIG
OBSERVABILITY_CONFIG
SECURITY_CONFIG
EMERGENCY_FIX
```

---

# 33. Dedicated Governance Exclusions

以下不能被 generic Change Request替代：

```text
Strategy Promotion
RiskPolicy activation
Credential rotation
Live enable
DR cutover
```

Change Request可以引用它们，但不能越权执行。

---

# 34. Change Request

```text
ChangeRequestView
├── changeRequestId
├── changeType
├── title
├── description
├── environment
├── riskClass
├── state
├── targetReleaseRef nullable
├── configChangeSetRef nullable
├── migrationPlanRef nullable
├── expectedCurrentState
├── changeHash
├── createdAt
├── createdBy
├── approvedAt nullable
├── approvedBy nullable
└── expiry nullable
```

---

# 35. Risk Class

```text
LOW
MEDIUM
HIGH
CRITICAL
```

---

# 36. Change State

至少：

```text
DRAFT
READY_FOR_REVIEW
APPROVED
REJECTED
EXECUTING
COMPLETED
FAILED
STALE
EXPIRED
```

按正式模型。

---

# 37. Approval Exact Binding

审批必须绑定：

```text
changeHash
environment
target release/config/migration refs
expected current state
```

---

# 38. Change Becomes Stale

以下变化可使其 STALE：

```text
current release changed
schema changed
config revision changed
environment identity changed
artifact changed
migration changed
```

由 backend判断。

---

# 39. No Approve Stale Change

---

# 40. Change Detail

Sections：

```text
Identity
Scope
Risk Class
Current Environment State
Target State
Release
Config
Migration
Backup Requirement
Verification Plan
Rollback / Forward Fix Plan
Approvals
Execution History
Audit
```

---

# 41. Approval ≠ Execution

必须分开。

---

# 42. Emergency Fix

可以缩短流程，

但不能：

```text
skip artifact digest
skip audit
skip identity
skip post verification
auto enable Live
```

---

# 43. `/release/deployments`

职责：

```text
immutable deployment plans + execution evidence
```

---

# 44. V1 Deployment Strategy

正式：

```text
CONTROLLED_RESTART
```

---

# 45. No Fake Zero Downtime

UI不展示：

```text
zero-downtime
blue-green
canary
```

除非未来真正实现。

---

# 46. Deployment Plan

```text
DeploymentPlanView
├── deploymentId
├── changeRequestId
├── environment
├── targetReleaseId
├── artifactDigest
├── imageDigest
├── expectedCurrentReleaseId
├── expectedSchemaVersion
├── expectedConfigRevision
├── expectedConfigHash
├── migrationPlanRef nullable
├── backupRequirement
├── maintenanceRequirement
├── precheckState
├── state
├── planHash
└── createdAt
```

---

# 47. Immutable After Approval

已批准 plan：

```text
cannot mutate
```

变更必须：

```text
new plan / new change revision
```

---

# 48. Pre-Deployment Checks

至少：

```text
current release matches expected
schema matches expected
config revision/hash matches expected
no critical drift
backup requirement satisfied
migration preflight PASS
database capacity sufficient
required incidents absent/accepted
Live disabled when required
maintenance state correct
artifact digest available
release not revoked
```

---

# 49. Precheck Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 50. INDETERMINATE

Production deployment：

```text
blocked
```

---

# 51. Fresh Backup

Schema migration / high-risk change：

必须显示：

```text
backupManifestRef
createdAt
verificationState
```

---

# 52. Backup Exists ≠ Restore Verified

分开：

```text
Backup Created
Restore/Verification State
```

---

# 53. Maintenance

如果 plan要求：

显示：

```text
maintenanceRequired
maintenanceState
```

---

# 54. Live Safety Integration

部署前可能需要：

```text
LiveTradingControl = DISABLED
```

但：

```text
Deployment page
```

不能自行通过隐藏动作 disable/enable Live，除非调用正式 typed restrictive command且 capability明确。

V1推荐：

```text
navigate to /operations/live
```

完成 Live disable。

---

# 55. No Cancel-All On Deploy

部署流程不得隐含：

```text
cancel all Exchange orders
```

---

# 56. Deployment Execution

链：

```text
Approved Change
→ immutable Plan
→ Prechecks
→ Live Disabled / Maintenance if required
→ Fresh Backup if required
→ Explicit Migration
→ Deploy exact digest
→ Startup Guards
→ Market / Account / Order recovery
→ Reconciliation
→ Post-Deployment Verification
→ Production Acceptance STALE / Refresh
```

---

# 57. Deployment Success

只表示：

```text
target release deployed and post-deploy technical verification completed
```

不表示：

```text
Live Enabled
```

---

# 58. Deployment State

至少：

```text
PLANNED
PRECHECKING
READY
EXECUTING
VERIFYING
SUCCEEDED
FAILED
ROLLBACK_REQUIRED
ROLLED_BACK
INDETERMINATE
```

---

# 59. Deployment Detail

Sections：

```text
Plan
Expected State
Prechecks
Backup
Migration
Execution Steps
Startup
Reconciliation
Verification
Config Drift
Production Acceptance
Rollback
Timeline
Audit
```

---

# 60. Step Registry

部署 steps必须来自：

```text
typed registered deployment step catalog
```

---

# 61. No Arbitrary Shell Step

---

# 62. Exact Digest

执行详情必须显示：

```text
imageDigest
artifactDigest
```

---

# 63. Source Mount Forbidden

Production不能：

```text
mount source and run Maven/npm build
```

---

# 64. Build Tools Not Needed On Production

---

# 65. Startup Guard

部署后显示：

```text
application started
schema verified
config loaded
config convergence
market recovery
account reconciliation
order recovery
```

---

# 66. Restart Recovery

必须遵既有：

```text
UNKNOWN order
reconciliation
market gap recovery
```

语义。

---

# 67. Production Acceptance Invalidated

Deployment成功后：

```text
previous acceptance → STALE
```

---

# 68. Acceptance Refresh

必须执行新的：

```text
Production Acceptance
```

---

# 69. No Auto Live Enable

---

# 70. `/release/migrations`

职责：

```text
database migration governance / visibility
```

---

# 71. Migration Plan

```text
DatabaseMigrationPlanView
├── migrationPlanId
├── fromSchemaVersion
├── toSchemaVersion
├── migrationRefs
├── compatibility
├── estimatedImpact
├── lockRisk
├── walImpact
├── storageHeadroom
├── backupRequirement
├── validationState
├── state
└── planHash
```

---

# 72. Compatibility

正式：

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
DESTRUCTIVE
UNKNOWN
```

---

# 73. UNKNOWN

Production：

```text
deny
```

---

# 74. Flyway Validate

必须：

```text
PASS
```

---

# 75. No Auto Flyway Repair

UI不存在：

```text
Repair Flyway
```

按钮。

---

# 76. Production Auto-Migrate

V1建议：

```text
disabled
```

Migration作为：

```text
explicit governed step
```

---

# 77. Large Migration

可能拆：

```text
prepare
backfill
validate
switch
cleanup
```

---

# 78. Backfill

必须：

```text
idempotent
restartable
observable
bounded
```

---

# 79. Migration Preflight

至少：

```text
disk headroom
WAL headroom
table size
index size
lock risk
connection pressure
backup freshness
```

---

# 80. Migration Execution

必须权限：

```text
MIGRATION_EXECUTE
```

Human / approved execution only。

---

# 81. Migration Applied ≠ App Deploy

允许先 prepare migration。

---

# 82. Rollback Compatibility

每 Migration Plan必须说明：

```text
old app compatibility after migration
```

---

# 83. No Blind DB Downgrade

---

# 84. Rollback Modes

正式：

```text
APPLICATION_ONLY
CONFIG_ONLY
APPLICATION_AND_CONFIG
FORWARD_FIX
RESTORE_REQUIRED
```

---

# 85. Rollback Decision

backend/plan提供：

```text
allowed modes
```

Frontend不自行判断。

---

# 86. Application Rollback

只有：

```text
previous app compatible with current schema
```

才允许。

---

# 87. Forward-Only Migration

如果旧 app不兼容：

```text
application rollback blocked
```

走：

```text
FORWARD_FIX
```

或：

```text
RESTORE_REQUIRED
```

---

# 88. Restore Required

跳：

```text
12C DR flow
```

而不是 Deployment page自己执行数据库 restore。

---

# 89. SLO Does Not Auto Rollback

Operations Alert可触发：

```text
Incident / Human review
```

不能：

```text
automatic rollback
```

V1默认。

---

# 90. Rollback Is Human Governed

---

# 91. Rollback Does Not Enable Live

---

# 92. `/release/configuration`

职责：

```text
System Configuration governance
```

---

# 93. Config Catalog

来自 12G：

```text
ConfigCatalog
ConfigDefinition
ConfigSnapshot
```

---

# 94. Config Definition View

```text
ConfigDefinitionView
├── key
├── type
├── category
├── scope
├── mutability
├── reloadMode
├── allowedSources
├── sensitive
├── mustBeExplicitInProduction
├── description
└── definitionHash
```

---

# 95. Config Keys

格式：

```text
qsp.<area>.<name>
```

---

# 96. Explicit Exclusions

Configuration页面必须显著说明 generic config不能管理：

```text
Strategy Config
RiskPolicy
LiveTradingControl
OperationalRestriction
Credential Secret
Promotion Approval
```

---

# 97. ConfigSnapshot

```text
ConfigSnapshotView
├── revision
├── catalogVersion
├── activatedAt
├── activatedBy
├── configHash
├── convergenceState
├── driftState
└── environment
```

---

# 98. Config Revision

必须：

```text
monotonic increasing
```

---

# 99. Config Rollback

产生：

```text
new revision
```

绝不：

```text
revision rewind
```

---

# 100. Config Values

根据定义：

```text
BOOLEAN
INTEGER
LONG
DECIMAL
STRING
DURATION
INSTANT
ENUM
STRING_LIST
STRING_SET
URI
PATH
```

---

# 101. Financial Decimals

```text
DecimalString / BigDecimal
```

---

# 102. Secret Values

不能出现在 ConfigSnapshot。

只允许：

```text
SecretRef metadata
```

如 definition允许。

---

# 103. Config Source

至少：

```text
BUILT_IN_DEFAULT
APPLICATION_FILE
ENVIRONMENT_VARIABLE
COMMAND_LINE
DATABASE_GOVERNED
```

---

# 104. Effective Value

UI可以显示：

```text
effective value
source
revision
```

但敏感值必须按定义 redact。

---

# 105. Mutability

正式：

```text
IMMUTABLE_AFTER_BOOT
RESTART_REQUIRED
DYNAMIC
DYNAMIC_RESTRICTIVE_ONLY
```

---

# 106. Reload Mode

```text
NONE
ATOMIC_SNAPSHOT
MODULE_REFRESH
PROCESS_RESTART
```

---

# 107. Unknown Dynamic Behavior

默认：

```text
PROCESS_RESTART
```

按 12G。

---

# 108. Config ChangeSet

```text
ConfigChangeSetView
├── configChangeSetId
├── expectedRevision
├── expectedConfigHash
├── changeItems
├── changeClass
├── state
├── validationState
├── approvalState
├── createdBy
├── createdAt
├── changeSetHash
└── activatedRevision nullable
```

---

# 109. Change Classes

至少：

```text
DYNAMIC_SAFE
DYNAMIC_RESTRICTIVE
RESTART_REQUIRED
PRODUCTION_SENSITIVE
FORBIDDEN_GENERIC_CHANGE
```

---

# 110. Forbidden Generic Change

例如尝试改：

```text
RiskPolicy
Live control
Promotion
Credential Secret
```

必须：

```text
REJECTED
```

---

# 111. Config Change UI

使用：

```text
typed editor per ConfigDefinition
```

禁止：

```text
raw JSON blob
```

作为唯一编辑方式。

---

# 112. Activation

链：

```text
ChangeSet
→ validation
→ approval if required
→ expected revision/hash check
→ atomic DB activation
→ new ConfigSnapshot
→ module convergence
→ drift detection
```

---

# 113. Atomicity

同一 ChangeSet：

```text
all items
or none
```

---

# 114. No Partial Config Activation

---

# 115. Convergence

模块发布：

```text
appliedConfigRevision
```

---

# 116. Convergence State

```text
CONVERGED
PARTIAL
FAILED
UNKNOWN
```

---

# 117. Restrictive Change Partial

属于：

```text
critical operational problem
```

---

# 118. Dynamic Config

前端不得假定：

```text
activation complete == all modules applied
```

---

# 119. Restart Required Config

Activation后可能需要：

```text
deployment/restart
```

---

# 120. Config Change ≠ Deployment

但可以生成：

```text
Change Request / Deployment requirement
```

---

# 121. Config Drift

```text
ConfigDriftView
├── driftId
├── driftType
├── key/module
├── expectedRevision
├── observedRevision
├── expectedFingerprint
├── observedFingerprint
├── state
├── detectedAt
└── reasonCodes
```

---

# 122. Drift Types

正式：

```text
SOURCE_DRIFT
VALUE_DRIFT
REVISION_DRIFT
MODULE_CONVERGENCE_DRIFT
UNREGISTERED_KEY
MISSING_REQUIRED_KEY
```

---

# 123. No Auto-Correct

---

# 124. Drift Severity

backend authority。

---

# 125. Safety-Relaxing Drift

必须 fail closed，

可能：

```text
request safety restriction
```

由 backend detector。

Frontend只显示。

---

# 126. Drift Recovery

不自动：

```text
clear latched restriction
```

---

# 127. `/release/feature-flags`

职责：

```text
Feature Flag governance
```

---

# 128. Feature Flag Key

格式：

```text
qsp.feature.<area>.<name>
```

---

# 129. V1 Flag State

仅：

```text
OFF
ON
```

---

# 130. No Percentage Rollout

---

# 131. No Random Cohort

---

# 132. Allowed Scopes

```text
GLOBAL
ENVIRONMENT
INSTALLATION
MODULE
```

---

# 133. No User / Principal Targeting

---

# 134. No Strategy Targeting

---

# 135. Feature Flag Definition

```text
FeatureFlagDefinitionView
├── flagKey
├── description
├── allowedScope
├── defaultState
├── productionSensitive
├── expiresAt nullable
├── retirementTarget nullable
├── definitionVersion
└── definitionHash
```

---

# 136. Feature Flag Version

```text
FeatureFlagVersionView
├── flagKey
├── version
├── state
├── scope
├── activatedAt nullable
├── activatedBy nullable
├── expiresAt nullable
└── versionHash
```

---

# 137. Missing / Unknown In Production

默认：

```text
OFF
```

---

# 138. Expired Flag

```text
OFF
```

通过正式 evaluation。

---

# 139. Flag Is Not Authorization

即使：

```text
flag ON
```

也不能扩大：

```text
RBAC
```

---

# 140. Flag Is Not Live Enable

技术开关：

```text
true
```

仍不等于：

```text
LiveTradingControl ENABLED
```

---

# 141. Flag Is Not Strategy Semantics

任何会改变：

```text
BUY/SELL decision semantics
```

的变更：

必须：

```text
new StrategyVersion
```

---

# 142. Feature Flag Lifecycle

推荐：

```text
introduce OFF
→ deploy both code paths
→ activate if needed
→ verify
→ make desired path normal
→ remove old path
→ retire flag
```

---

# 143. Flag Debt

页面显示：

```text
expiresAt
retirementTarget
age
```

---

# 144. No Permanent Toggle By Accident

---

# 145. Flag Activation

production-sensitive：

```text
Human approval
```

---

# 146. Flag Activation ≠ Deployment

---

# 147. `/release/readiness`

职责：

```text
Production Acceptance + current Production Readiness
```

---

# 148. Production Acceptance

deployment/version-specific。

至少：

```text
acceptanceId
releaseId
deploymentId
schemaVersion
configRevision
configHash
evidenceRefs
state
signedAt
signedBy
acceptanceHash
```

---

# 149. Acceptance State

至少：

```text
PASS
FAIL
INDETERMINATE
STALE
```

---

# 150. Acceptance Becomes STALE

以下变化可使其 stale：

```text
new deployment
schema change
production-sensitive config change
critical feature flag change
material environment drift
```

由 backend policy。

---

# 151. Acceptance ≠ Readiness

---

# 152. Production Readiness

current dynamic evidence：

```text
market
clock
reconciliation
risk
integrity
orders
database
observability
config convergence
incidents
acceptance
```

---

# 153. Readiness State

```text
READY
NOT_READY
STALE
INDETERMINATE
```

---

# 154. Readiness Is Current

不是永久证书。

---

# 155. Readiness Evidence

每项：

```text
state
asOf
freshness
sourceRef
reasonCodes
blocking
```

---

# 156. Unknown Evidence

不能：

```text
READY
```

---

# 157. `/release/go-live`

职责：

```text
production Live enable governance review
```

---

# 158. Go-Live Is Final Governance Layer

链：

```text
Release Deployed
→ Production Acceptance PASS
→ Production Readiness READY
→ no blocking Restriction
→ Guard governance
→ Go-Live Approval
→ explicit Live Enable execution
```

---

# 159. Go-Live Approval

```text
GoLiveApprovalView
├── approvalId
├── environment
├── releaseId
├── deploymentId
├── acceptanceId
├── readinessSnapshotRef
├── configRevision
├── riskPolicyVersion
├── championStrategyVersion
├── approvalState
├── approvalHash
├── approvedAt nullable
└── approvedBy nullable
```

---

# 160. Approval Exact Binding

必须绑定：

```text
Release
Deployment
Acceptance
Readiness Snapshot
Config Revision
RiskPolicy Version
Champion
Environment
```

---

# 161. Stale Approval

任何关键状态变化：

```text
approval → STALE
```

---

# 162. Live Enable Is Separate Command

即使：

```text
Go-Live Approval APPROVED
```

Live仍可能：

```text
DISABLED
```

---

# 163. No Approve-And-Enable One Click

V1要求：

```text
Approve
→ separate Enable Live
```

---

# 164. Live Enable Preconditions

backend重新验证：

```text
approval still valid
readiness fresh
acceptance valid
restriction NONE
Guard state acceptable
risk policy active
account/reconciliation fresh
config converged
```

---

# 165. Frontend Does Not Recompute Preconditions

使用：

```text
GoLiveCapabilities
```

---

# 166. GoLiveCapabilities

```text
GoLiveCapabilities
├── canApprove
├── canArmGuard
├── canEnableLive
├── blockers
├── readinessAsOf
├── approvalRevision
└── capabilityHash
```

---

# 167. Guard Governance

如果 12P规定 Guard需在 Live Enable前单独 arm：

页面显示单独步骤。

---

# 168. Guard Arm ≠ Live Enable

---

# 169. OperationalRestriction

如果非 NONE：

```text
Go-Live blocked
```

---

# 170. Restriction Release

只能跳：

```text
/operations/live
```

不能在 Go-Live页 force clear。

---

# 171. RiskPolicy

必须显示：

```text
active version/hash
```

---

# 172. Champion

必须显示 exact：

```text
StrategyVersion
configHash
runtimeRevision
```

---

# 173. Existing Legacy Positions

可以显示摘要，

但 Champion切换治理属于 14F。

---

# 174. Configuration

显示 exact：

```text
ConfigSnapshot revision/hash
convergence
drift
```

---

# 175. Deployment

显示 exact：

```text
Release/Image Digest
```

---

# 176. Database

显示：

```text
schemaVersion
migration state
capacity
```

---

# 177. Readiness Review

所有 blocking items可 deep-link：

```text
Market
Clock
Reconciliation
Risk
Integrity
Orders
Incidents
Config
Capacity
```

---

# 178. No Hidden Blocker

---

# 179. APIs — Releases

建议：

```http
GET /api/v1/release/releases
GET /api/v1/release/releases/{releaseId}
GET /api/v1/release/release-candidates
GET /api/v1/release/release-candidates/{releaseCandidateId}
```

Mutation按 12E typed command。

---

# 180. APIs — Changes

```http
GET  /api/v1/release/changes
GET  /api/v1/release/changes/{changeRequestId}
POST /api/v1/release/changes
POST /api/v1/release/changes/{changeRequestId}/approvals
```

---

# 181. APIs — Deployments

```http
GET  /api/v1/release/deployments
GET  /api/v1/release/deployments/{deploymentId}
GET  /api/v1/release/deployments/{deploymentId}/timeline
POST /api/v1/release/deployments
POST /api/v1/release/deployments/{deploymentId}/execution-requests
POST /api/v1/release/deployments/{deploymentId}/rollback-requests
```

按 formal backend capability。

---

# 182. No Generic Deployment PATCH

禁止：

```http
PATCH /api/v1/release/deployments/{id}
{ "state": "SUCCEEDED" }
```

---

# 183. APIs — Migrations

```http
GET  /api/v1/release/migrations
GET  /api/v1/release/migrations/{migrationPlanId}
POST /api/v1/release/migrations/{migrationPlanId}/execution-requests
```

---

# 184. No Flyway Repair Endpoint

---

# 185. APIs — Config

```http
GET  /api/v1/release/configuration
GET  /api/v1/release/configuration/definitions
GET  /api/v1/release/configuration/snapshots
GET  /api/v1/release/configuration/drift
GET  /api/v1/release/configuration/changes
GET  /api/v1/release/configuration/changes/{configChangeSetId}
POST /api/v1/release/configuration/changes
POST /api/v1/release/configuration/changes/{id}/approvals
POST /api/v1/release/configuration/changes/{id}/activation-requests
POST /api/v1/release/configuration/rollback-requests
```

---

# 186. No Generic Key PATCH

禁止：

```http
PATCH /config/{key}
```

绕过 ChangeSet。

---

# 187. APIs — Feature Flags

```http
GET  /api/v1/release/feature-flags
GET  /api/v1/release/feature-flags/{flagKey}
POST /api/v1/release/feature-flags/{flagKey}/versions
POST /api/v1/release/feature-flags/{flagKey}/activation-requests
POST /api/v1/release/feature-flags/{flagKey}/retirement-requests
```

---

# 188. APIs — Readiness

```http
GET /api/v1/release/readiness
GET /api/v1/release/production-acceptance
```

---

# 189. APIs — Go-Live

```http
GET  /api/v1/release/go-live
GET  /api/v1/release/go-live/capabilities
POST /api/v1/release/go-live/approvals
POST /api/v1/release/go-live/guard-arm-requests
POST /api/v1/release/go-live/live-enable-requests
```

仅复用 12P formal commands。

---

# 190. No Combined Deploy + Go-Live Endpoint

---

# 191. No Combined Approval + Enable Endpoint

---

# 192. Page Load Read-Only

所有 GET：

```text
must not deploy
must not migrate
must not activate config
must not activate flags
must not arm Guard
must not enable Live
```

---

# 193. Mutation Idempotency

所有：

```text
Change create
Approval
Deployment execution
Migration execution
Config activation
Config rollback
Flag activation
Go-Live approval
Guard arm
Live enable
```

都需：

```text
Idempotency-Key
```

---

# 194. Optimistic Concurrency

使用：

```text
expectedRevision
expectedHash
If-Match where applicable
```

---

# 195. Unknown Outcome

HTTP timeout：

```text
query authoritative state
```

禁止盲目重发新的 production command。

---

# 196. Capability DTOs

建议：

```text
ReleaseCapabilities
ChangeCapabilities
DeploymentCapabilities
MigrationCapabilities
ConfigCapabilities
FeatureFlagCapabilities
GoLiveCapabilities
```

---

# 197. Backend Authority

Frontend不能仅根据状态 enum显示按钮并假定可执行。

---

# 198. DeploymentCapabilities

至少：

```text
canExecute
canRequestRollback
canOpenRestore
blockers
expectedCurrentState
revision
planHash
```

---

# 199. ConfigCapabilities

至少：

```text
canCreateChange
canApprove
canActivate
canRollback
blockers
revision
configHash
```

---

# 200. FeatureFlagCapabilities

至少：

```text
canCreateVersion
canApprove
canActivate
canRetire
blockers
revision
```

---

# 201. SSE

可能事件：

```text
ReleaseCandidateChanged
ReleaseChanged
ChangeRequestChanged
DeploymentChanged
DeploymentStepChanged
MigrationChanged
ConfigSnapshotChanged
ConfigChangeSetChanged
ConfigConvergenceChanged
ConfigDriftChanged
FeatureFlagChanged
ProductionAcceptanceChanged
ProductionReadinessChanged
GoLiveApprovalChanged
LiveTradingControlChanged
OperationalRestrictionChanged
```

复用正式 events。

---

# 202. SSE Handling

默认：

```text
invalidate + authoritative refetch
```

---

# 203. Deployment Timeline

只有 stable event sequence时可 append。

---

# 204. Duplicate SSE

不得重复：

```text
deployment step
approval
config activation
```

---

# 205. Out-Of-Order

不得回退：

```text
deployment state
config revision
flag version
readiness revision
```

---

# 206. RESYNC_REQUIRED

REST全量重新加载相关 current state。

---

# 207. Offline

允许 stale read，

所有 production mutations：

```text
disabled
```

---

# 208. Frontend Structure

建议：

```text
unm/src/pages/release/
├── ReleasesPage.vue
├── ReleaseDetailPage.vue
├── ChangesPage.vue
├── ChangeDetailPage.vue
├── DeploymentsPage.vue
├── DeploymentDetailPage.vue
├── ConfigurationPage.vue
├── ConfigChangeDetailPage.vue
├── FeatureFlagsPage.vue
├── MigrationsPage.vue
├── ReadinessPage.vue
├── GoLivePage.vue
├── components/
│   ├── ReleaseStateBadge.vue
│   ├── ArtifactDigestPanel.vue
│   ├── BuildProvenancePanel.vue
│   ├── QualityEvidencePanel.vue
│   ├── ChangeRiskBadge.vue
│   ├── ChangeScopePanel.vue
│   ├── ChangeApprovalPanel.vue
│   ├── DeploymentPlanPanel.vue
│   ├── DeploymentPrecheckPanel.vue
│   ├── DeploymentStepTimeline.vue
│   ├── DeploymentVerificationPanel.vue
│   ├── RollbackCapabilityPanel.vue
│   ├── MigrationPlanPanel.vue
│   ├── MigrationCompatibilityBadge.vue
│   ├── ConfigCatalogTable.vue
│   ├── ConfigSnapshotPanel.vue
│   ├── ConfigChangeSetPanel.vue
│   ├── ConfigConvergencePanel.vue
│   ├── ConfigDriftPanel.vue
│   ├── FeatureFlagTable.vue
│   ├── FeatureFlagLifecyclePanel.vue
│   ├── ProductionAcceptancePanel.vue
│   ├── ProductionReadinessMatrix.vue
│   ├── GoLiveApprovalPanel.vue
│   └── GoLiveCapabilityPanel.vue
├── release.api.ts
├── release.types.ts
├── release.adapters.ts
├── release.events.ts
└── release.spec.ts
```

---

# 209. Reuse Shared Components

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

# 210. Digest UX

Digest显示：

```text
short prefix
copy full digest
```

不能只显示 tag。

---

# 211. Change Hash UX

审批页显示 full/copy。

---

# 212. Config Hash UX

同样。

---

# 213. Typed Confirmation

高风险 mutation：

```text
exact target
current state
target state
hash/revision
blocking evidence
```

---

# 214. No “Are You Sure?” Only

Deployment / Migration / Go-Live必须 dedicated review。

---

# 215. Release Page Filters

至少：

```text
status
source revision
release version
currently deployed?
created time
```

---

# 216. Change Filters

```text
state
type
risk class
environment
creator
time range
```

---

# 217. Deployment Filters

```text
state
environment
release
time range
rollback state
```

---

# 218. Config Filters

```text
category
scope
mutability
reload mode
source
drift?
```

---

# 219. Feature Flag Filters

```text
state
scope
production sensitive
expired/expiring
retirement due
```

---

# 220. Pagination

历史：

```text
cursor-based
```

---

# 221. Current State

可普通 current endpoint。

---

# 222. Performance

必须：

```text
bounded metadata
lazy evidence/artifacts
cursor history
no N+1
```

---

# 223. Operation IDs

12J建议：

```text
release.releases.list
release.releases.detail
release.changes.list
release.changes.detail
release.deployments.list
release.deployments.detail
release.migrations.list
release.configuration.current
release.configuration.definitions
release.configuration.changes
release.configuration.drift
release.feature-flags.list
release.readiness.current
release.go-live.current
```

---

# 224. Workload Class

大多数：

```text
OPERATIONAL
```

Go-Live current / production-sensitive state：

可按 12J catalog映射为：

```text
LIVE_CRITICAL
```

如果正式 operation class允许。

---

# 225. PostgreSQL Index Expectations

至少覆盖：

```text
release(status,releasedAt)
change_request(state,environment,riskClass)
deployment(state,environment,createdAt)
deployment(releaseId,environment)
config_snapshot(revision)
config_change_set(state,createdAt)
config_drift(state,detectedAt)
feature_flag_version(flagKey,version)
production_acceptance(state,createdAt)
go_live_approval(state,createdAt)
```

以正式 schema 为准。

---

# 226. Redis

仅：

```text
cache
```

不得成为：

```text
Release authority
Deployment authority
Config authority
Go-Live authority
```

---

# 227. Security

禁止 UI提供：

```text
shell
SSH
raw SQL
Docker command
kubectl
Flyway repair
Actuator /env mutation
Redis CONFIG SET
secret reveal
environment dump
```

---

# 228. Config Secret Safety

Config页面：

```text
never renders SecretMaterial
```

---

# 229. Environment Variables

敏感环境变量：

```text
redacted / existence only
```

---

# 230. Artifact URL

如果内部 artifact store存在：

通过：

```text
controlled signed/download endpoint
```

不泄露 storage credentials。

---

# 231. Audit

所有 production mutation：

```text
ActorContext
effectiveActor
initiatorActor
target refs
old state
new state
hash/revision
reason
requestId
correlationId
```

---

# 232. Release Approval Audit

记录 exact candidate/artifact digests。

---

# 233. Change Approval Audit

记录 exact changeHash。

---

# 234. Deployment Audit

记录 exact planHash + digest。

---

# 235. Config Audit

记录：

```text
old/new typed values
```

敏感值仅 hash/ref。

---

# 236. Feature Flag Audit

记录 old/new state/version。

---

# 237. Go-Live Audit

记录：

```text
approval
readiness snapshot
acceptance
Guard
Live control result
```

---

# 238. No Client Audit Authority

---

# 239. Accessibility

必须：

```text
Release state not color-only
Change risk not color-only
Migration compatibility textual
Config drift textual
Feature flag ON/OFF textual
Readiness state textual
Go-Live blockers textual
Deployment timeline keyboard accessible
hash copy controls accessible
```

---

# 240. Responsive

Desktop优先。

Mobile：

```text
read-only
```

Deployment / Migration / Config activation / Go-Live建议 desktop only。

---

# 241. Backend Tests — Release

至少：

```text
exact source revision
exact artifact digest
release candidate lifecycle
revoked release blocked for new deployment
dirty build rejected
quality evidence binding
security waiver expiry
```

---

# 242. Backend Tests — Change Request

覆盖：

```text
types
risk classes
changeHash
approval
stale detection
approval does not execute
```

---

# 243. Backend Tests — Deployment

覆盖：

```text
exact digest
expected current release
expected schema
expected config revision/hash
precheck PASS/FAIL/INDETERMINATE
backup requirement
maintenance
migration
execution
post verification
acceptance stale
no Live enable
```

---

# 244. No Deploy-And-Live Test

部署成功：

```text
Live remains DISABLED
```

如部署前就是 disabled。

不得自动 enable。

---

# 245. Migration Tests

覆盖：

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
DESTRUCTIVE
UNKNOWN
Flyway validate
capacity preflight
backup
backfill restartability
```

---

# 246. UNKNOWN Migration Test

Production：

```text
execution denied
```

---

# 247. No Flyway Repair Test

API/UI不存在。

---

# 248. Rollback Tests

覆盖：

```text
APPLICATION_ONLY allowed
CONFIG_ONLY
APPLICATION_AND_CONFIG
FORWARD_FIX
RESTORE_REQUIRED
old app incompatible with schema
```

---

# 249. No Blind DB Downgrade Test

---

# 250. Config Backend Tests

覆盖：

```text
catalog
typed definition
source
mutability
reload mode
change set
validation
approval
atomic activation
monotonic revision
rollback creates new revision
convergence
drift
```

---

# 251. Forbidden Generic Config Tests

尝试改：

```text
RiskPolicy
LiveTradingControl
Credential Secret
Promotion state
```

必须拒绝。

---

# 252. Config Convergence Test

partial restrictive activation：

```text
critical failure / not converged
```

---

# 253. Drift Test

safety-relaxing drift：

```text
not auto-corrected
```

---

# 254. Feature Flag Tests

覆盖：

```text
OFF
ON
scope
expiry
retirement
missing→OFF production
no RBAC expansion
no Live enable
no Strategy semantics mutation
```

---

# 255. Readiness Tests

覆盖：

```text
READY
NOT_READY
STALE
INDETERMINATE
freshness
blocking evidence
acceptance stale
```

---

# 256. Go-Live Tests

覆盖：

```text
approval exact binding
approval stale
restriction blocks
readiness blocks
acceptance blocks
Guard separate
Live enable separate
```

---

# 257. Approve Does Not Enable Test

```text
Go-Live APPROVED
→ Live remains DISABLED
```

---

# 258. Guard Does Not Enable Test

```text
Guard ARMED
→ Live remains DISABLED
```

---

# 259. Live Enable Revalidation Test

状态在 approval后变化：

```text
enable denied
```

---

# 260. GET Read-Only Tests

所有 Release/Config GET：

```text
no deploy
no migrate
no config activate
no flag activate
no Guard arm
no Live enable
```

---

# 261. Idempotency Tests

覆盖所有 POST mutations。

---

# 262. Concurrency Tests

stale：

```text
expectedRevision/hash
→ 409
```

---

# 263. Permission Tests

至少：

```text
viewer
release manager
deployment operator
config governor
live admin
system admin without business permission
```

---

# 264. Hard Ceiling Tests

Config role不能：

```text
enable Live
activate RiskPolicy
switch Champion
```

Deployment role不能：

```text
approve Promotion
```

---

# 265. PostgreSQL Testcontainers

覆盖：

```text
release history
change state
deployment plan
config revision
drift
flags
acceptance
go-live approval
```

---

# 266. No H2

---

# 267. Redis Loss Test

Release/Config/Go-Live correctness不变。

---

# 268. Frontend Unit Tests — Release

覆盖：

```text
candidate vs release
digest
quality
revoked
provenance
```

---

# 269. Frontend Unit Tests — Change

覆盖：

```text
risk
state
stale
approval
hash
```

---

# 270. Frontend Unit Tests — Deployment

覆盖：

```text
plan
prechecks
backup
migration
verification
rollback
acceptance stale
no Live button shortcut
```

---

# 271. Frontend Unit Tests — Migration

覆盖 compatibility。

---

# 272. Frontend Unit Tests — Config

覆盖：

```text
definition
mutability
reload
change set
convergence
drift
rollback new revision
```

---

# 273. Frontend Unit Tests — Feature Flag

覆盖：

```text
ON/OFF
expiry
retirement
no authorization semantics
```

---

# 274. Frontend Unit Tests — Readiness / Go-Live

覆盖：

```text
acceptance
readiness
blockers
approval
Guard
Live enable separation
```

---

# 275. SSE Tests

覆盖：

```text
DeploymentChanged
ConfigSnapshotChanged
ConfigDriftChanged
FeatureFlagChanged
ReadinessChanged
GoLiveApprovalChanged
LiveControlChanged
duplicate
out-of-order
disconnect
RESYNC_REQUIRED
```

---

# 276. Accessibility Tests

badges/tables/review panels/timeline。

---

# 277. Playwright Scenarios

至少：

```text
E2E-UI-RELEASE-ARTIFACT-PROVENANCE-001
E2E-UI-RELEASE-CHANGE-APPROVAL-001
E2E-UI-RELEASE-DEPLOYMENT-001
E2E-UI-RELEASE-NO-AUTO-LIVE-001
E2E-UI-RELEASE-MIGRATION-001
E2E-UI-RELEASE-ROLLBACK-COMPATIBILITY-001
E2E-UI-CONFIG-CHANGE-ACTIVATION-001
E2E-UI-CONFIG-DRIFT-001
E2E-UI-FEATURE-FLAG-BOUNDARY-001
E2E-UI-PRODUCTION-READINESS-001
E2E-UI-GO-LIVE-001
E2E-UI-RELEASE-PERMISSION-001
E2E-UI-RELEASE-SSE-RESYNC-001
```

---

# 278. E2E — Artifact Provenance

```text
source revision
→ build artifact
→ digest
→ quality evidence
→ Release Candidate
→ Release
```

全部可追溯。

---

# 279. E2E — Change Approval

```text
create Change Request
→ exact changeHash
→ Human approve
→ state APPROVED
→ no deployment yet
```

---

# 280. E2E — Deployment

```text
approved change
→ immutable deployment plan
→ prechecks
→ backup
→ migration
→ exact digest deployment
→ startup/reconciliation
→ post verify
→ SUCCEEDED
→ Production Acceptance STALE
```

---

# 281. E2E — No Auto Live

```text
deployment SUCCEEDED
→ Guard unchanged
→ Live DISABLED
→ must complete readiness/go-live separately
```

---

# 282. E2E — Migration

```text
BACKWARD_COMPATIBLE migration
→ preflight PASS
→ explicit execute
→ schema version advances
→ app deploy
```

另验证：

```text
UNKNOWN compatibility
→ blocked
```

---

# 283. E2E — Rollback Compatibility

```text
new schema FORWARD_ONLY
→ app failure
→ old app incompatible
→ APPLICATION_ONLY rollback unavailable
→ Forward Fix / Restore path shown
```

---

# 284. E2E — Config Activation

```text
create typed ChangeSet
→ validate
→ approve
→ atomic activate
→ revision N+1
→ modules converge
```

---

# 285. E2E — Config Drift

```text
expected revision/hash
→ introduce safe test drift
→ drift detected
→ no auto-correct
→ safety-relaxing drift blocks readiness as policy requires
```

---

# 286. E2E — Feature Flag Boundary

```text
activate feature flag ON
→ feature path changes
→ RBAC unchanged
→ Live unchanged
→ Strategy semantics unchanged
```

---

# 287. E2E — Production Readiness

```text
Acceptance PASS
→ current Risk/Reconciliation/Market/Clock/Config evidence
→ READY
```

随后制造 stale evidence：

```text
READY → NOT_READY/STALE
```

不自动启用/禁用其它 governance state，除非正式 safety detector。

---

# 288. E2E — Go-Live

```text
Release deployed
→ Acceptance PASS
→ Readiness READY
→ Restriction NONE
→ Human Go-Live approve
→ Guard separately armed
→ Live separately enabled
```

验证每一步独立。

---

# 289. E2E — Permission

```text
RELEASE_READ only
→ inspect
→ cannot approve/deploy/migrate/config activate/go-live
→ direct API denied
```

---

# 290. E2E — SSE Resync

```text
Config revision / deployment state changes while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ no stale action enabled
```

---

# 291. Traceability Requirements

13C 至少新增：

```text
QSP-14J-REQ-001 Build, Release, Deployment, Production Acceptance, Readiness and Live Enable must remain distinct
QSP-14J-REQ-002 production deployment must bind exact immutable artifact/image digest
QSP-14J-REQ-003 approved Change Request must bind exact changeHash and current environment expectations
QSP-14J-REQ-004 deployment success must not arm Guard or enable Live
QSP-14J-REQ-005 Production Acceptance must become stale after relevant deployment/schema/config changes
QSP-14J-REQ-006 UNKNOWN migration compatibility must block production migration execution
QSP-14J-REQ-007 application rollback must be denied when current schema is incompatible with the target old application
QSP-14J-REQ-008 Config activation must be typed, atomic, revisioned and hash-bound
QSP-14J-REQ-009 Config rollback must create a new monotonic revision and must not rewind revision history
QSP-14J-REQ-010 generic System Configuration must not mutate Strategy Config, RiskPolicy, LiveTradingControl, Promotion authority or SecretMaterial
QSP-14J-REQ-011 Config Drift must not be silently overwritten or automatically normalized away
QSP-14J-REQ-012 Feature Flag must not expand RBAC, enable Live, replace RiskPolicy or alter Strategy BUY/SELL semantics
QSP-14J-REQ-013 Go-Live Approval must remain separate from Guard arm and Live enable execution
QSP-14J-REQ-014 page load/read-only inspection must not deploy, migrate, activate config/flags, arm Guard or enable Live
QSP-14J-REQ-015 production-sensitive mutations must remain typed, permissioned, idempotent, revision/hash-bound and audited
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
```

---

# 292. Required Documentation

Codex必须生成：

```text
docs/frontend/RELEASE-GOVERNANCE.md
docs/frontend/DEPLOYMENT-OPERATIONS.md
docs/frontend/DATABASE-MIGRATION-UX.md
docs/frontend/CONFIGURATION-GOVERNANCE.md
docs/frontend/FEATURE-FLAG-GOVERNANCE.md
docs/frontend/PRODUCTION-READINESS-UX.md
docs/frontend/GO-LIVE-GOVERNANCE-UX.md
```

---

# 293. `RELEASE-GOVERNANCE.md`

至少：

```text
artifact
digest
candidate
release
quality evidence
revocation
```

---

# 294. `DEPLOYMENT-OPERATIONS.md`

至少：

```text
Change Request
Plan
Prechecks
Backup
Migration
Controlled Restart
Verification
Rollback
no auto Live
```

---

# 295. `DATABASE-MIGRATION-UX.md`

至少：

```text
compatibility
preflight
Flyway validate
backup
forward-only
rollback limits
restore handoff
```

---

# 296. `CONFIGURATION-GOVERNANCE.md`

至少：

```text
catalog
definition
snapshot
change set
activation
revision
convergence
drift
rollback
```

---

# 297. `FEATURE-FLAG-GOVERNANCE.md`

至少：

```text
OFF/ON
scope
approval
expiry
retirement
no authorization
no Live semantics
```

---

# 298. `PRODUCTION-READINESS-UX.md`

至少：

```text
Acceptance
Readiness
freshness
blockers
cross-links
```

---

# 299. `GO-LIVE-GOVERNANCE-UX.md`

至少：

```text
approval
exact binding
Guard
Live enable
restriction
readiness revalidation
```

---

# 300. Implementation Tasks

## Task 1 — Release Read APIs

Candidate / Release / artifact provenance。

## Task 2 — Release Pages

list/detail/quality/security/deployments。

## Task 3 — Change Request APIs / Pages

typed scope + approval + stale detection。

## Task 4 — Deployment Plan

immutable exact environment expectations。

## Task 5 — Deployment Prechecks

release/schema/config/backup/capacity/safety。

## Task 6 — Deployment Execution UX

typed steps / controlled restart。

## Task 7 — Migration Console

compatibility/preflight/execute。

## Task 8 — Rollback Capability

app/config/forward fix/restore handoff。

## Task 9 — Config Catalog

typed definitions。

## Task 10 — Config Snapshot

revision/hash/source/convergence。

## Task 11 — Config ChangeSet

typed create/approve/activate。

## Task 12 — Config Drift

detect/show/no auto-fix。

## Task 13 — Feature Flags

ON/OFF/version/expiry/retire。

## Task 14 — Production Acceptance

deployment-specific evidence。

## Task 15 — Production Readiness

dynamic evidence matrix。

## Task 16 — Go-Live Review

approval / Guard / Live separation。

## Task 17 — Capability DTOs

all backend-authoritative actions。

## Task 18 — SSE

release/change/deploy/config/readiness/go-live。

## Task 19 — Idempotency / Concurrency

12I-compatible。

## Task 20 — Permissions / Audit

12A。

## Task 21 — Security

no shell/SQL/secret/arbitrary commands。

## Task 22 — Performance

bounded operational/history queries。

## Task 23 — Accessibility

status/review/timeline/tables。

## Task 24 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 25 — Traceability

13C requirements/scenarios。

## Task 26 — Documentation

生成第 292 节文件。

---

# 301. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /release/releases
- /release/releases/:id
- /release/changes
- /release/changes/:id
- /release/deployments
- /release/deployments/:id
- /release/configuration
- /release/configuration/changes/:id
- /release/feature-flags
- /release/migrations
- /release/readiness
- /release/go-live

Release:
- source revision:
- artifact digest:
- image digest:
- build provenance:
- quality evidence:
- security evidence:
- candidate state:
- release state:
- revocation:

Change:
- type:
- risk class:
- changeHash:
- approval:
- stale detection:
- execution separation:

Deployment:
- controlled restart:
- immutable plan:
- expected release:
- expected schema:
- expected config:
- prechecks:
- backup:
- migration:
- exact digest:
- startup:
- reconciliation:
- post verification:
- acceptance stale:
- no Live enable:

Migration:
- compatibility:
- preflight:
- Flyway validate:
- backup:
- backfill:
- execution:
- rollback compatibility:
- no Flyway repair:

Rollback:
- APPLICATION_ONLY:
- CONFIG_ONLY:
- APPLICATION_AND_CONFIG:
- FORWARD_FIX:
- RESTORE_REQUIRED:
- schema compatibility:

Configuration:
- catalog:
- definitions:
- snapshot revision:
- configHash:
- sources:
- mutability:
- reload mode:
- ChangeSet:
- atomic activation:
- convergence:
- drift:
- rollback new revision:
- forbidden generic mutations:

Feature Flags:
- OFF/ON:
- scope:
- expiry:
- retirement:
- approval:
- no RBAC expansion:
- no Live enable:
- no Strategy semantics:

Production Acceptance:
- state:
- release binding:
- deployment binding:
- config/schema:
- evidence:
- stale rules:

Production Readiness:
- state:
- evidence:
- freshness:
- blockers:
- cross-links:

Go-Live:
- approval:
- exact binding:
- capability:
- Guard:
- Live enable:
- restriction:
- revalidation:
- no combined approve+enable:

Idempotency:
- keys:
- unknown outcome:

Concurrency:
- expectedRevision:
- expectedHash:
- stale response:

SSE:
- events:
- revisions:
- duplicates:
- out-of-order:
- resync:

Permissions:
- release:
- change:
- deployment:
- migration:
- config:
- flags:
- acceptance:
- go-live:
- Live:
- server filtering:

Security:
- no shell:
- no SQL:
- no Docker command:
- no Flyway repair:
- no Actuator mutation:
- no secret reveal:
- no raw env:

Performance:
- operation IDs:
- workload classes:
- pagination:
- indexes:

Accessibility:
- states:
- migration compatibility:
- drift:
- readiness:
- review panels:
- timeline:

Traceability:
- QSP-14J requirements:
- E2E scenarios:

Documentation:
- RELEASE-GOVERNANCE.md
- DEPLOYMENT-OPERATIONS.md
- DATABASE-MIGRATION-UX.md
- CONFIGURATION-GOVERNANCE.md
- FEATURE-FLAG-GOVERNANCE.md
- PRODUCTION-READINESS-UX.md
- GO-LIVE-GOVERNANCE-UX.md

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
- Kubernetes dashboard
- blue/green
- canary rollout
- auto rollback
- auto Live enable
- arbitrary config editor
- arbitrary shell/SQL
- percentage feature flags
- user-targeted feature flags

TODO:
- ...

Blockers:
- ...
```

---

# 302. Acceptance Criteria

必须满足：

1. Build ≠ Release。
2. Release ≠ Deployment。
3. Deployment ≠ Production Acceptance。
4. Deployment Success ≠ Live Ready。
5. Live Ready ≠ Live Enabled。
6. Go-Live Approval ≠ Live Enabled。
7. Guard ARMED ≠ Live enabled。
8. App rollback ≠ DB rollback。
9. Rollback ≠ Restore。
10. Migration ≠ Deployment。
11. Backup created ≠ restore verified。
12. Change approved ≠ deployment executed。
13. Release ≠ Strategy Promotion。
14. System Config ≠ Strategy Config。
15. System Config ≠ RiskPolicy。
16. System Config ≠ Live control。
17. Feature Flag ≠ Live enable。
18. Feature Flag ≠ Kill Switch。
19. Feature Flag ≠ Risk limit。
20. Feature Flag ≠ Promotion。
21. Feature Flag ≠ RBAC。
22. Config rollback ≠ revision rewind。
23. technical Live flag ≠ LiveTradingControl。
24. Production readiness ≠ acceptance。
25. no frontend artifact build。
26. no production source mutation。
27. no shell。
28. no SQL。
29. no Flyway repair。
30. no arbitrary env mutation。
31. no Docker arbitrary command。
32. exact digest required。
33. no Live auto-enable。
34. no Guard auto-arm。
35. no self-approval。
36. no frontend migration compatibility inference。
37. no frontend rollback safety inference。
38. no frontend convergence inference。
39. no frontend readiness inference。
40. no feature flag authorization。
41. no Strategy semantics via flag。
42. no RiskPolicy via generic config。
43. no Live control via generic config。
44. no Secret via config。
45. no silent drift overwrite。
46. no last-write-wins。
47. exact deployment artifact binding完成。
48. exact changeHash binding完成。
49. exact environment plan binding完成。
50. migration compatibility validation完成。
51. config revision/hash mutation完成。
52. atomic config activation完成。
53. monotonic revision完成。
54. acceptance invalidation完成。
55. fail closed UNKNOWN完成。
56. all production mutations typed/audited/idempotent完成。
57. routes完成。
58. fine-grained permissions完成。
59. no generic release superuser。
60. Release Candidate完成。
61. Release完成。
62. revoked release new deploy blocked。
63. digest UX完成。
64. build provenance完成。
65. dirty production build rejected。
66. build-once/promote-same artifact完成。
67. quality evidence完成。
68. security evidence完成。
69. expired waiver完成。
70. Change Request完成。
71. risk class完成。
72. stale change完成。
73. approval/execution separation完成。
74. emergency change仍保留治理底线。
75. deployment plan完成。
76. CONTROLLED_RESTART完成。
77. no fake zero downtime。
78. immutable approved plan完成。
79. prechecks完成。
80. INDETERMINATE deploy blocked。
81. fresh backup evidence完成。
82. backup vs restore verification分离完成。
83. maintenance integration完成。
84. Live Safety integration完成。
85. no cancel-all deploy side effect。
86. deployment chain完成。
87. deployment state完成。
88. typed steps完成。
89. no arbitrary shell step。
90. exact image/artifact digest完成。
91. no production source build。
92. startup/recovery完成。
93. Production Acceptance stale完成。
94. no auto Live完成。
95. migration page完成。
96. compatibility states完成。
97. UNKNOWN production migration blocked。
98. Flyway validate完成。
99. no auto repair。
100. explicit migration完成。
101. large migration staged完成。
102. backfill restartable完成。
103. migration preflight完成。
104. no blind DB downgrade。
105. rollback modes完成。
106. old-app/schema compatibility完成。
107. restore handoff完成。
108. no SLO auto rollback。
109. rollback Human-governed。
110. rollback no Live enable。
111. config catalog完成。
112. config definition完成。
113. exclusions明确。
114. snapshot revision/hash完成。
115. typed config values完成。
116. SecretRef-only完成。
117. source provenance完成。
118. mutability完成。
119. reload mode完成。
120. typed ConfigChangeSet完成。
121. forbidden generic change完成。
122. atomic activation完成。
123. module convergence完成。
124. restrictive partial convergence handled。
125. restart-required config handled。
126. drift model完成。
127. no drift auto-correct。
128. safety-relaxing drift fail-closed。
129. no latch auto-clear。
130. feature flag page完成。
131. OFF/ON only完成。
132. no percentage rollout。
133. no random cohort。
134. no user targeting。
135. no Strategy targeting。
136. production missing flag OFF。
137. expiry OFF完成。
138. no RBAC expansion。
139. no Live enable via flag。
140. no Strategy BUY/SELL semantics via flag。
141. flag lifecycle/retirement完成。
142. production-sensitive flag approval完成。
143. readiness page完成。
144. acceptance model完成。
145. stale rules完成。
146. acceptance/readiness separation完成。
147. dynamic evidence matrix完成。
148. UNKNOWN not READY。
149. Go-Live page完成。
150. formal chain完成。
151. approval exact binding完成。
152. stale approval完成。
153. separate Live enable完成。
154. no approve+enable shortcut。
155. backend enable revalidation完成。
156. GoLiveCapabilities完成。
157. Guard separate完成。
158. restriction blocks Go-Live完成。
159. no force-clear。
160. RiskPolicy exact version显示。
161. Champion exact version显示。
162. config exact revision/hash显示。
163. deployment exact digest显示。
164. database schema/migration/capacity显示。
165. blockers deep-link完成。
166. REST APIs完成。
167. no generic deployment PATCH。
168. no Flyway repair API。
169. no generic config key PATCH。
170. no combined deploy+Live endpoint。
171. page load read-only。
172. idempotency完成。
173. optimistic concurrency完成。
174. unknown outcome safe handling完成。
175. capability DTOs完成。
176. SSE完成。
177. duplicate/out-of-order safe完成。
178. offline mutation disabled。
179. frontend structure完成。
180. digest/hash UX完成。
181. strong confirmation完成。
182. filters/pagination完成。
183. performance bounded完成。
184. operation IDs完成。
185. indexes完成。
186. PostgreSQL authority完成。
187. Redis non-authority完成。
188. security restrictions完成。
189. audit mutations完成。
190. accessibility完成。
191. Release backend tests完成。
192. Change tests完成。
193. Deployment tests完成。
194. no deploy-and-Live tests完成。
195. Migration tests完成。
196. UNKNOWN migration deny test完成。
197. no Flyway repair test完成。
198. Rollback tests完成。
199. no blind DB downgrade test完成。
200. Config tests完成。
201. forbidden generic config tests完成。
202. convergence tests完成。
203. drift tests完成。
204. Feature Flag tests完成。
205. Readiness tests完成。
206. Go-Live tests完成。
207. approval-does-not-enable test完成。
208. Guard-does-not-enable test完成。
209. Live enable revalidation test完成。
210. GET read-only tests完成。
211. idempotency tests完成。
212. concurrency tests完成。
213. permission tests完成。
214. hard ceiling tests完成。
215. PostgreSQL Testcontainers完成。
216. no H2完成。
217. Redis loss完成。
218. frontend Release tests完成。
219. frontend Change tests完成。
220. frontend Deployment tests完成。
221. frontend Migration tests完成。
222. frontend Config tests完成。
223. frontend Flag tests完成。
224. frontend Readiness/Go-Live tests完成。
225. SSE tests完成。
226. accessibility tests完成。
227. Artifact Provenance E2E完成。
228. Change Approval E2E完成。
229. Deployment E2E完成。
230. No Auto Live E2E完成。
231. Migration E2E完成。
232. Rollback Compatibility E2E完成。
233. Config Activation E2E完成。
234. Config Drift E2E完成。
235. Feature Flag Boundary E2E完成。
236. Production Readiness E2E完成。
237. Go-Live E2E完成。
238. Permission E2E完成。
239. SSE Resync E2E完成。
240. traceability登记完成。
241. documentation生成完成。
242. `mvn test`通过。
243. `mvn verify`通过。
244. frontend lint通过。
245. frontend typecheck通过。
246. frontend unit tests通过。
247. frontend build通过。
248. Playwright通过。

---

# 303. Final Constraint

QSP Release Governance 必须始终遵循：

```text
Source Revision
→ immutable Build Artifact
→ Release Candidate
→ Quality / Security Evidence
→ Release
→ Change Request
→ immutable Deployment Plan
→ Prechecks
→ Backup
→ Migration
→ exact Digest Deployment
→ Recovery / Reconciliation
→ Post Verification
→ Production Acceptance
→ Production Readiness
→ Go-Live Governance
→ Guard
→ Live Enable
```

绝不：

```text
Deploy
→ Enable Live
```

绝不：

```text
Release APPROVED
→ production changed
```

Migration 必须始终遵循：

```text
plan
→ compatibility
→ capacity/lock/WAL preflight
→ backup
→ explicit execute
→ validation
```

绝不：

```text
UNKNOWN compatibility
→ production migrate
```

Rollback 必须始终遵循：

```text
current schema compatibility
→ allowed rollback mode
```

绝不：

```text
app failed
→ blindly deploy old app
```

Config 必须始终遵循：

```text
typed ConfigDefinition
→ ConfigChangeSet
→ validation
→ approval
→ atomic activation
→ new monotonic ConfigSnapshot revision
→ convergence
→ drift detection
```

绝不：

```text
edit arbitrary key
→ instant production mutation
```

Feature Flag 必须始终遵循：

```text
registered definition
→ OFF/ON version
→ governed activation
→ bounded deterministic evaluation
→ expiry / retirement
```

并且：

```text
Feature Flag
≠ RBAC
≠ RiskPolicy
≠ Live Enable
≠ Strategy Semantics
```

Production Readiness 必须始终遵循：

```text
Production Acceptance
+ fresh Market
+ fresh Clock
+ fresh Reconciliation
+ Risk
+ Integrity
+ Order Recovery
+ Database
+ Observability
+ Config convergence
+ Incident state
→ READY / NOT_READY / STALE / INDETERMINATE
```

Go-Live 必须始终遵循：

```text
Readiness READY
→ Human Approval
→ separate Guard governance
→ separate Live Enable
```

绝不：

```text
Approve
→ automatically enable Live
```

必须始终成立：

```text
ReleaseCandidate
= immutable build evidence before Release

Release
= approved immutable artifact identity

ChangeRequest
= governed description of intended production change

DeploymentPlan
= immutable exact execution plan bound to current environment

DatabaseMigrationPlan
= explicit schema change plan with compatibility evidence

ConfigSnapshot
= exact immutable active system configuration revision

ConfigChangeSet
= typed governed config mutation

FeatureFlag
= bounded operational code-path switch, never authorization

ProductionAcceptance
= deployment/config/schema-specific acceptance evidence

ProductionReadiness
= current dynamic safety/readiness evidence

GoLiveApproval
= Human approval to proceed, not Live state

Release Console
= governed production change surface, never an unrestricted deployment terminal
```

只有当 QSP 能明确回答：

```text
当前生产Release到底是哪一个artifact/image digest？
这个Release来自哪个source revision？
这个Change Request审批的是哪一个changeHash？
Deployment Plan为什么可能因为当前config/schema变化而STALE？
为什么Deployment SUCCEEDED以后Production Acceptance反而需要重新确认？
为什么Migration UNKNOWN必须禁止生产执行？
为什么某些schema升级后旧Application不能直接Rollback？
Config Change为什么必须先形成ChangeSet再原子激活？
为什么Config rollback仍然产生新revision？
为什么Feature Flag永远不能代替RBAC、RiskPolicy或Live enable？
为什么Readiness READY仍然不能自动Enable Live？
Go-Live Approval通过后为什么Guard和Live Enable还必须分开执行？
```

QSP 才真正拥有一个可审计、可回滚、可验证、且不会把部署操作与交易权限混为一体的 Release / Deployment / Configuration Governance Console。
