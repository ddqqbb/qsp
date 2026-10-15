# QSP-12E Release、Deployment 与 Change Management v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Release Engineering / Deployment / Schema Migration / Change Governance / Rollback  
> **Primary Areas**: `infrastructure.release`, `infrastructure.deployment`, `common.audit`, deployment scripts/config  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Operations**: `docker/`, `scripts/`, `docs/runbooks/`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-10D-Live-Operations与Kill-Switch-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`

---

# 1. Objective

QSP 已经具备：

```text
Production Acceptance
Live Safety / Kill Switch
Risk Limits
Identity / RBAC
Secrets / Credential Hardening
Backup / Restore / DR
Observability / SLO / Incident Response
```

但生产系统还必须回答：

```text
当前运行的代码到底是哪一个构建产物？
这个 Artifact 是由哪个 Commit 构建的？
生产是否使用了和测试环境完全相同的 Artifact？
部署前数据库是否备份？
Flyway Migration 会做什么？
如果 Migration 不兼容，是否能安全停止？
发布期间是否仍可能产生真实交易副作用？
部署后哪些 Check 必须重新验证？
Config 是否发生了未经审批的漂移？
部署失败怎样 Rollback？
数据库 Migration 是否允许“代码回滚”？
Rollback 后为什么 Live 仍然不能自动恢复？
谁批准了 Change？
谁执行了 Deployment？
AI / Research Automation 能否直接发布生产？
```

12E 正式建立：

```text
Source Revision
→ Reproducible Build
→ Immutable Build Artifact
→ Build Provenance / SBOM
→ Release Candidate
→ Validation Evidence
→ Change Request
→ Change Approval
→ Deployment Plan
→ Pre-Deployment Gate
→ Maintenance / Safety Restriction
→ Backup / Migration Preparation
→ Deployment Run
→ Post-Deployment Verification
→ Production Acceptance Refresh
→ Change Completion
→ separate Live Re-Enable
```

失败时：

```text
Deployment Failure
→ Incident / Restriction
→ Rollback Decision
→ Application Rollback
→ Schema Compatibility Check
→ Verification
→ Live remains DISABLED
→ normal readiness/governance
```

核心原则：

> **Release 是“批准哪个不可变 Artifact 可以进入某环境”；Deployment 是“把该 Artifact 安装到目标环境”；Change Management 是“谁批准、为什么改、风险是什么、怎样验证和回退”。三者必须分离。部署成功绝不等于 Live 自动恢复。**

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

Application Rollback
≠ Database Rollback

Database Migration
≠ Application Startup

Config Change
≠ Code Release

Credential Rotation
≠ Config Change

RiskPolicy Change
≠ Generic Deployment Change

Strategy Promotion
≠ Release

Change Approval
≠ Business Approval

Maintenance Window
≠ Alert Silence

Artifact Hash
≠ Git Commit Hash

Container Tag
≠ Immutable Image Digest

Rollback
≠ Restore

Restore
≠ Rollback

Post-Deployment Verification
≠ Incident Resolution
```

---

# 3. Core Invariants

必须永久成立：

```text
production deployment
must use immutable build artifact identity

production deployment
must not rebuild source on production host

same release artifact
should move across environments unchanged

container image tag
must not be treated as immutable identity

production deployment
must pin exact image digest or artifact hash

build provenance
must identify source revision and build environment

dirty/uncommitted production build
must be rejected by policy

AI_SESSION
must never approve or execute production deployment

AUTOMATION
must never approve production deployment

Research Orchestrator
must have no production deployment capability

deployment
must not enable Live

deployment
must not arm ProductionSideEffectGuard

deployment
must not approve Promotion

deployment
must not activate RiskPolicy

deployment
must not mutate Credential secret values

deployment
must not bypass Production Acceptance

database migration
must be explicit and versioned

database migration
must not run arbitrary SQL supplied by user/AI

Flyway repair
must not run automatically

rollback
must not blindly revert irreversible schema change

rollback
must preserve audit trail

production change
must be auditable

production-sensitive deployment actions
must require HUMAN authorization

configuration
must have safe canonical fingerprint

secret values
must be excluded from config fingerprint and release manifests

post-deployment startup
must pass startup recovery/readiness before external mutation

restart
must not automatically restore persisted Live permission

release evidence
must bind exact artifact/build/config/schema identities
```

---

# 4. Scope

本规格定义：

```text
SourceRevision
BuildIdentity
BuildArtifact
ArtifactType
ArtifactDigest
BuildProvenance
DependencyLockEvidence
SBOMRef
Release
ReleaseCandidate
ReleaseStatus
ReleaseManifest
EnvironmentPromotion
ChangeRequest
ChangeType
ChangeRiskClass
ChangeStatus
ChangeApproval
ChangeWindow
MaintenancePlan
DeploymentPlan
DeploymentMode
DeploymentRun
DeploymentStep
PreDeploymentCheck
DatabaseMigrationPlan
MigrationCompatibility
Flyway rules
ConfigBundle
ConfigFingerprint
ConfigDrift
PostDeploymentVerification
RollbackPlan
RollbackRun
RollbackCompatibility
ReleaseHealth
ReleaseAudit
RBAC
CLI/scripts
Frontend
Events
Persistence
Observability
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
Kubernetes
GitOps controller
ArgoCD
Spinnaker
multi-region deployment orchestrator
automatic canary traffic splitting
service mesh rollout
microservice rolling orchestration
automatic production deployment by AI
automatic release approval
automatic rollback on every alert
automatic schema downgrade
custom package repository
custom container registry
custom CI platform
custom source-control platform
feature-flag platform
full ITIL change-management suite
automatic cloud infrastructure provisioning
```

---

# 6. Deployment Baseline

QSP V1 仍是：

```text
Modular Monolith
Docker Compose
PostgreSQL
Redis
unx
unm
```

生产 V1 默认 Deployment Mode：

```text
CONTROLLED_RESTART
```

允许维护窗口内：

```text
stop / replace / start / verify
```

不要求：

```text
zero downtime
blue-green
rolling cluster upgrade
```

---

# 7. Why Controlled Restart

单体量化交易系统首先需要：

```text
state correctness
safe external side effects
recoverability
auditability
```

而不是为了“零停机”引入：

```text
dual-writer
schema compatibility matrix
traffic router
cluster election
```

V1 明确避免过度工程化。

---

# 8. Source Revision

```text
SourceRevision
├── repository
├── commitId
├── branchName nullable
├── tagName nullable
├── dirty
├── commitTimestamp
└── sourceRevisionHash
```

---

# 9. Dirty Build

生产 Release 默认：

```text
dirty = false
```

若 dirty：

```text
release validation FAIL
```

---

# 10. Git Tag Is Metadata

Git tag：

```text
human-readable reference
```

真正 Source identity：

```text
commitId
```

---

# 11. Build Identity

```text
BuildIdentity
├── buildId
├── sourceRevision
├── buildStartedAt
├── buildCompletedAt
├── buildToolVersions
├── javaVersion
├── nodeVersion
├── backendArtifactDigest
├── frontendArtifactDigest
├── containerImageDigests
├── dependencyLockEvidenceRef
├── sbomRef nullable
└── buildIdentityHash
```

---

# 12. Build Tool Versions

至少：

```text
Java 25
Maven
Node.js 24
Vite
Docker/build engine
```

---

# 13. Build Artifact

```text
BuildArtifact
├── artifactId
├── artifactType
├── name
├── version
├── digestAlgorithm
├── digest
├── sizeBytes
├── repositoryRef
├── buildIdentityId
├── createdAt
└── immutable
```

---

# 14. Artifact Type

至少：

```text
BACKEND_JAR
FRONTEND_BUNDLE
CONTAINER_IMAGE
RELEASE_BUNDLE
SBOM
MIGRATION_BUNDLE
```

---

# 15. Artifact Digest

V1：

```text
SHA-256
```

容器：

```text
registry image digest
```

---

# 16. Container Tag

例如：

```text
qsp:1.2.3
latest
production
```

只允许作为：

```text
human alias
```

Deployment 必须冻结：

```text
sha256:<digest>
```

---

# 17. No `latest` In Production Plan

生产 DeploymentPlan 中：

```text
imageRef must include digest
```

---

# 18. Build Once, Promote Same Artifact

正式要求：

```text
Build once
→ Test
→ Staging/Testnet
→ Production
```

不可：

```text
build again for production
```

导致 artifact drift。

---

# 19. Reproducibility

V1 目标：

```text
build inputs and provenance reproducible enough for audit
```

不强制：

```text
byte-for-byte reproducible build
```

但必须保存 exact digest。

---

# 20. Dependency Lock Evidence

必须记录：

```text
pom dependency resolution
frontend lockfile hash
base image identity
```

---

# 21. SBOM

生产 Release 推荐生成：

```text
CycloneDX/SPDX compatible SBOM
```

具体格式可选。

---

# 22. Security Scan Evidence

12B vulnerability scan结果可绑定 Release：

```text
SecurityScanEvidenceRef
```

---

# 23. Release Candidate

```text
ReleaseCandidate
├── releaseCandidateId
├── humanVersion
├── buildIdentityId
├── artifactRefs
├── sourceRevisionHash
├── releaseManifestHash
├── validationEvidenceRefs
├── status
├── createdByActorSnapshotId
├── createdAt
└── candidateHash
```

---

# 24. Release Candidate Status

```text
DRAFT
VALIDATING
READY
REJECTED
RELEASED
SUPERSEDED
```

---

# 25. READY

至少：

```text
mvn verify PASS
frontend tests PASS
required integration tests PASS
security scan acceptable
artifact digests verified
migration validation PASS
release manifest complete
```

---

# 26. Release

```text
Release
├── releaseId
├── releaseCandidateId
├── humanVersion
├── status
├── releasedArtifactDigests
├── releaseManifestHash
├── approvedByActorSnapshotId
├── approvedAt
├── releasedAt
└── releaseHash
```

---

# 27. Release Status

```text
APPROVED
ACTIVE
RETIRED
REVOKED
```

---

# 28. APPROVED

允许进入目标部署流程。

---

# 29. ACTIVE

表示：

```text
currently deployed in at least one governed environment
```

不表示 Live。

---

# 30. RETIRED

不再推荐新部署，

但历史可运行。

---

# 31. REVOKED

因安全/完整性问题：

```text
must not be newly deployed
```

---

# 32. Release Manifest

```text
ReleaseManifest
├── manifestVersion
├── releaseVersion
├── sourceRevision
├── buildIdentityHash
├── backendDigest
├── frontendDigest
├── imageDigests
├── expectedSchemaRange
├── includedMigrationVersions
├── configSchemaVersion
├── roleCatalogVersion
├── requiredRuntimeVersion
├── requiredSecretAliases
├── requiredExternalEndpoints
├── validationEvidenceRefs
├── securityEvidenceRefs
├── sbomRef
└── releaseManifestHash
```

---

# 33. No Secret In Release Manifest

只允许：

```text
secret alias
credential profile requirement
```

禁止：

```text
secret value
token
password
private key
```

---

# 34. Environment

至少：

```text
DEVELOPMENT
TEST
TESTNET
PRODUCTION
```

---

# 35. Environment Promotion

```text
EnvironmentPromotionRecord
├── releaseId
├── fromEnvironment nullable
├── toEnvironment
├── artifactDigests
├── evidenceRefs
├── approvedByActorSnapshotId
├── promotedAt
└── promotionHash
```

---

# 36. Release Promotion ≠ Strategy Promotion

必须命名清晰：

```text
EnvironmentPromotionRecord
```

不能与：

```text
Strategy Promotion
```

混淆。

---

# 37. Production Promotion Evidence

至少可要求：

```text
TEST pass
TESTNET deployment pass
migration check
security check
observability check
DR/backup readiness
```

由 policy决定。

---

# 38. Change Request

```text
ChangeRequest
├── changeRequestId
├── title
├── description
├── changeType
├── riskClass
├── targetEnvironment
├── releaseId nullable
├── configBundleRef nullable
├── migrationPlanRef nullable
├── maintenancePlanRef nullable
├── rollbackPlanRef
├── validationPlan
├── reason
├── status
├── requestedByActorSnapshotId
├── createdAt
├── rowVersion
└── changeHash
```

---

# 39. Change Type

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

# 40. Not Generic Change Types

以下继续走专用治理：

```text
STRATEGY_PROMOTION
RISK_POLICY_CHANGE
CREDENTIAL_ROTATION
LIVE_ENABLE
DR_CUTOVER
```

不能通过 generic ChangeRequest 绕过。

---

# 41. Change Risk Class

```text
LOW
MEDIUM
HIGH
CRITICAL
```

---

# 42. Risk Class Is Operational

它描述：

```text
deployment/change operational risk
```

不是交易市场 Risk。

---

# 43. Change Status

```text
DRAFT
VALIDATING
AWAITING_APPROVAL
APPROVED
SCHEDULED
EXECUTING
VERIFYING
COMPLETED
FAILED
ROLLED_BACK
CANCELLED
```

---

# 44. Change Approval

```text
ChangeApproval
├── changeApprovalId
├── changeRequestId
├── changeHash
├── actorSnapshotId
├── decision
├── comment
├── decidedAt
└── approvalHash
```

---

# 45. Approval Decision

```text
APPROVE
REJECT
```

---

# 46. Human-Only

生产 Change Approval：

```text
ActorType = HUMAN
```

---

# 47. Approval Hash Binding

Change内容变化：

```text
changeHash changes
→ old approval stale
```

---

# 48. No AI Approval

AI可以：

```text
summarize diff
draft risk analysis
suggest checks
```

不能：

```text
approve
deploy
rollback production
```

---

# 49. Change Window

```text
ChangeWindow
├── startAt
├── endAt
├── timezone
├── changeFreezePolicy
└── windowHash
```

所有持久化时间：

```text
Instant / UTC
```

timezone只用于 UI/解释。

---

# 50. Maintenance Plan

```text
MaintenancePlan
├── maintenancePlanId
├── expectedStartAt
├── expectedEndAt
├── expectedServiceImpact
├── liveControlTarget
├── safetyOverlayTarget
├── alertSilenceRefs
├── operatorChecklist
└── planHash
```

---

# 51. Maintenance ≠ Alert Silence

Maintenance可以：

```text
DISABLED / EXIT_ONLY
ENTRY_BLOCK
```

Alert Silence只控制 notification。

两者独立。

---

# 52. Production Deployment Safety

默认生产 Application Release：

```text
LiveTradingControl = DISABLED
```

进入部署。

---

# 53. Why Disable Instead Of Assume

部署会导致：

```text
process restart
private stream reconnect
market reconnect
runtime state rebuild
account reconciliation
```

因此：

```text
must not continue new entry blindly
```

---

# 54. Existing Exchange Orders

Deployment 不表示：

```text
orders disappear
```

重启后必须按 10C：

```text
recover/reconcile
```

---

# 55. Deployment Does Not Cancel All Orders

禁止：

```text
deploy
→ exchange cancel-all
```

---

# 56. Deployment Plan

```text
DeploymentPlan
├── deploymentPlanId
├── changeRequestId
├── releaseId
├── targetEnvironment
├── deploymentMode
├── exactArtifactRefs
├── artifactDigests
├── currentRuntimeRevision
├── targetRuntimeRevision
├── currentSchemaVersion
├── targetSchemaVersion
├── configBundleRef
├── configFingerprint
├── migrationPlanRef nullable
├── preDeploymentChecks
├── deploymentSteps
├── postDeploymentChecks
├── rollbackPlanRef
├── planHash
└── immutable
```

---

# 57. Plan Freeze

进入：

```text
APPROVED / SCHEDULED
```

后 DeploymentPlan immutable。

---

# 58. Deployment Mode

V1：

```text
CONTROLLED_RESTART
```

可保留 enum：

```text
BLUE_GREEN
```

但 V1 标记：

```text
UNSUPPORTED
```

不得伪实现。

---

# 59. Exact Artifact Refs

必须：

```text
digest pinned
```

---

# 60. Current Runtime Revision

计划执行前读取：

```text
currently deployed exact revision
```

---

# 61. Stale Plan

如果当前 runtime/config/schema和计划 expected current state不一致：

```text
deployment denied
```

---

# 62. Pre-Deployment Checks

至少：

```text
Change approved
Artifact digests valid
Release not revoked
Source/build provenance valid
Security scan policy pass
Current environment identity correct
Current runtime matches expected
Current schema matches expected
No unresolved SEV1/SEV2
No active DR recovery
Backup policy healthy
Required fresh backup exists
Required SecretRefs resolvable
Required credentials healthy
DB capacity sufficient for migration
Disk/WAL headroom sufficient
Migration plan valid
Rollback plan valid
Observability/notification available
Live control target applied
```

---

# 63. Required Fresh Backup

涉及：

```text
schema migration
critical config
high/critical production change
```

默认必须有：

```text
fresh validated backup
```

freshness由 policy配置。

---

# 64. Backup ≠ Rollback

即使有 backup：

```text
restore
```

也属于 12C DR/restore流程。

不能把 DB restore伪装成普通 rollback。

---

# 65. Config Bundle

```text
ConfigBundle
├── configBundleId
├── schemaVersion
├── environment
├── semanticConfig
├── secretRefs
├── createdByActorSnapshotId
├── createdAt
├── configFingerprint
└── immutable
```

---

# 66. Secret Values Excluded

ConfigBundle 只含：

```text
SecretRef
CredentialProfileRef
```

---

# 67. Config Fingerprint

canonical serialization + SHA-256。

应包含影响生产语义的：

```text
environment
module enablement
exchange endpoints
symbol/interval
timeouts
reconciliation freshness
risk technical settings
live technical flags
clientOrder namespace
security mode
observability critical settings
```

---

# 68. Config Fingerprint Excludes

```text
secret values
volatile timestamps
instance IDs
temporary runtime counters
```

---

# 69. Config Drift

定义：

```text
ConfigDrift
├── expectedFingerprint
├── observedFingerprint
├── detectedAt
├── driftClass
├── changedKeys
├── status
└── driftHash
```

---

# 70. Drift Class

```text
EXPECTED
UNAPPROVED
INDETERMINATE
```

---

# 71. Production Unapproved Drift

必须：

```text
alert
incident depending severity
block deployment completion
```

---

# 72. No Secret Diff

Drift report不能显示：

```text
secret value before/after
```

---

# 73. Config Change

必须经过：

```text
ConfigBundle
→ ChangeRequest
→ Approval
→ Deployment/Reload Plan
```

---

# 74. Dynamic Config

如果某配置支持 runtime reload：

仍需：

```text
governed change
audit
fingerprint update
verification
```

---

# 75. No Arbitrary Runtime Property Mutation

禁止：

```text
POST /env
Actuator env write
```

---

# 76. Database Migration Plan

```text
DatabaseMigrationPlan
├── migrationPlanId
├── fromSchemaVersion
├── toSchemaVersion
├── migrationVersions
├── compatibilityClass
├── expectedLockRisk
├── expectedDuration
├── preconditions
├── validationQueries
├── rollbackSemantics
├── requiresFreshBackup
├── planHash
└── immutable
```

---

# 77. Migration Compatibility

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
DESTRUCTIVE
UNKNOWN
```

---

# 78. V1 Production Policy

推荐：

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
```

允许。

`DESTRUCTIVE`：

```text
explicit HIGH/CRITICAL change
manual review
fresh backup
dedicated runbook
```

---

# 79. UNKNOWN Migration

生产：

```text
deny
```

---

# 80. Flyway

继续为：

```text
schema migration source of truth
```

---

# 81. Flyway Validate

部署前：

```text
flyway validate
```

必须通过。

---

# 82. No Auto Repair

永久禁止：

```text
flyway repair
```

作为自动故障处理。

---

# 83. Migration Execution

必须：

```text
explicit step
```

不能隐藏在：

```text
application silently starts and mutates DB unexpectedly
```

生产推荐把 Migration 与 App start分成部署步骤。

---

# 84. App Auto-Migrate Policy

开发可允许。

生产：

```text
qsp.database.migration.auto=false
```

推荐。

---

# 85. Migration Transaction

遵循：

```text
Flyway/PostgreSQL migration semantics
```

不要跨 migration人为持有超大 application transaction。

---

# 86. Lock Risk

DDL可能锁表。

Migration Plan必须说明：

```text
expected lock
expected duration
affected tables
```

---

# 87. Heavy Migration

例如：

```text
large table rewrite
index rebuild
backfill
```

不能伪装成普通 startup migration。

应拆：

```text
prepare
backfill
validate
switch
cleanup
```

如实际需要。

---

# 88. Expand / Contract

对于未来需要兼容切换的迁移：

可采用：

```text
expand
deploy compatible code
migrate/backfill
contract later
```

但 V1 CONTROLLED_RESTART不强制所有 migration都实现 zero-downtime。

---

# 89. Data Backfill

必须：

```text
idempotent
restartable
bounded
observable
```

---

# 90. Migration Verification

至少：

```text
Flyway history
schema version
required index/constraint existence
critical row invariants
application startup compatibility
```

---

# 91. Application Startup

部署后启动：

```text
startup guard
```

必须运行。

---

# 92. Startup Guard

至少确认：

```text
environment
runtime revision
schema compatibility
security hardening
credential refs
market adapters
account recovery prerequisites
operational restriction state
```

---

# 93. Restart Never Auto-Enables

沿用 10D：

```text
persisted previous ENABLED
does not automatically restore trading
```

部署后：

```text
Live remains DISABLED
```

直到正常 governance。

---

# 94. Deployment Steps

建议：

```text
1. Acquire deployment lock
2. Verify plan freshness
3. Apply maintenance restriction
4. Disable Live
5. Wait for safe local quiescence
6. Verify/record exchange outstanding order state
7. Ensure fresh backup
8. Run migration prechecks
9. Stop old application
10. Run explicit DB migration if required
11. Deploy exact backend artifact/image digest
12. Deploy exact frontend bundle/image digest
13. Start application in startup-guarded mode
14. Run recovery/reconciliation
15. Run post-deployment verification
16. Verify config fingerprint
17. Verify observability
18. Mark DeploymentRun verified
19. End maintenance where appropriate
20. Live remains DISABLED
21. Refresh Production Acceptance evidence
```

---

# 95. Quiescence

不等于：

```text
cancel all exchange orders
```

它表示：

```text
stop new application-side production mutations
allow state persistence/recovery checkpoint
```

---

# 96. Deployment Lock

```text
DeploymentLock
├── environment
├── lockOwner
├── acquiredAt
├── leaseUntil
└── lockToken
```

确保：

```text
one active production deployment
```

---

# 97. Lock Is Operational

不进入 release semantic hash。

---

# 98. Lock Failure

另一个部署正在执行：

```text
deny
```

---

# 99. DeploymentRun

```text
DeploymentRun
├── deploymentRunId
├── deploymentPlanId
├── changeRequestId
├── releaseId
├── environment
├── status
├── startedByActorSnapshotId
├── startedAt
├── completedAt nullable
├── currentStep
├── sourceRuntimeRevision
├── targetRuntimeRevision
├── sourceSchemaVersion
├── targetSchemaVersion
├── observedConfigFingerprint nullable
├── verificationResultRef nullable
├── rollbackRunId nullable
├── failureCode nullable
├── rowVersion
└── runHash
```

---

# 100. Deployment Status

```text
CREATED
PRECHECKING
READY
EXECUTING
MIGRATING
STARTING
RECOVERING
VERIFYING
COMPLETED
FAILED
ROLLBACK_PENDING
ROLLING_BACK
ROLLED_BACK
CANCELLED
```

---

# 101. Deployment Step

```text
DeploymentStep
├── stepId
├── deploymentRunId
├── ordinal
├── stepType
├── status
├── startedAt nullable
├── completedAt nullable
├── evidenceRef nullable
├── failureCode nullable
└── stepHash
```

---

# 102. Step Status

```text
PENDING
RUNNING
PASS
FAIL
SKIPPED
```

---

# 103. No Silent Skip

required step：

```text
cannot disappear
```

---

# 104. Skip

只能：

```text
explicit NOT_APPLICABLE
```

并说明原因。

---

# 105. External Side Effects

Deployment manager不得：

```text
place/cancel trading order
```

它只控制：

```text
application process
migration
config
maintenance restriction
```

---

# 106. Process Control

V1 可通过：

```text
Docker Compose
scripts
system process manager adapter
```

实现。

---

# 107. No Arbitrary Shell From API

Deployment commands必须调用：

```text
registered typed deployment operations
```

不能让 Web/API 提交 shell command。

---

# 108. Deployment Executor

建议：

```text
DeploymentExecutor
```

只支持：

```text
known step types
```

---

# 109. Known Step Types

例如：

```text
VERIFY_ARTIFACT
VERIFY_BACKUP
ENTER_MAINTENANCE
DISABLE_LIVE
STOP_APPLICATION
RUN_FLYWAY_MIGRATE
DEPLOY_BACKEND
DEPLOY_FRONTEND
START_APPLICATION
RUN_STARTUP_GUARD
RUN_RECONCILIATION
VERIFY_CONFIG
VERIFY_HEALTH
VERIFY_OBSERVABILITY
EXIT_MAINTENANCE
```

---

# 110. AI Cannot Add Step Type

不存在 registry的：

```text
reject
```

---

# 111. Post-Deployment Verification

```text
PostDeploymentVerification
├── verificationId
├── deploymentRunId
├── checks
├── status
├── runtimeRevision
├── artifactDigests
├── schemaVersion
├── configFingerprint
├── healthSnapshotRefs
├── readinessRefs
├── observabilityRefs
├── verifiedAt
└── verificationHash
```

---

# 112. Verification Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 113. Required Post Checks

至少：

```text
runtime revision exact
artifact digest exact
schema version exact
config fingerprint exact
security hardening PASS
DB health
Redis rebuild/health
Market reconnect/recovery
Private stream recovery
Account reconciliation
UNKNOWN orders resolved/known
Risk snapshot availability
OperationalSafetyOverlay state
no new SEV1/SEV2
critical alerts acceptable
metrics/logging/tracing active
frontend backend compatibility
```

---

# 114. Verification PASS Does Not Enable Live

永久：

```text
PASS
≠ Live Enable
```

---

# 115. Production Acceptance Refresh

部署完成后：

```text
10F critical dynamic evidence
```

必须重新获取。

---

# 116. Acceptance Staleness

Deployment必然会改变：

```text
runtime revision
build hash
possibly config/schema
application generation
```

因此部署前旧 Acceptance：

```text
STALE
```

---

# 117. First Launch / Subsequent Release

无论：

```text
first launch
upgrade
hotfix
```

都不允许沿用旧 exact build acceptance。

---

# 118. Change Completion

只有：

```text
DeploymentRun COMPLETED
PostVerification PASS
Change evidence complete
```

才能：

```text
ChangeRequest COMPLETED
```

---

# 119. Live Remains Separate

之后如需要实盘：

```text
Production Acceptance
→ Human activation
→ LiveTradingControl ENABLED
```

另行完成。

---

# 120. Rollback Plan

每个 production change必须有：

```text
RollbackPlan
```

---

# 121. RollbackPlan

```text
RollbackPlan
├── rollbackPlanId
├── sourceReleaseId
├── targetReleaseId nullable
├── sourceSchemaVersion
├── targetCodeExpectedSchemaRange
├── rollbackType
├── compatibilityAssessment
├── triggerConditions
├── steps
├── verificationPlan
├── dataRecoveryRequired
├── planHash
└── immutable
```

---

# 122. Rollback Type

```text
APPLICATION_ONLY
CONFIG_ONLY
APPLICATION_AND_CONFIG
FORWARD_FIX
RESTORE_REQUIRED
```

---

# 123. Database “Rollback”

V1 默认原则：

```text
prefer forward migration
```

而不是自动 down migration。

---

# 124. Why

生产 DB schema/data变更可能：

```text
irreversible
lossy
used by new code
```

盲目 down migration危险。

---

# 125. APPLICATION_ONLY Rollback

只有当旧应用：

```text
compatible with current schema
```

才允许。

---

# 126. Schema Compatibility Range

ReleaseManifest必须声明：

```text
minSupportedSchemaVersion
maxSupportedSchemaVersion / exact constraints
```

---

# 127. Incompatible Old App

如果 schema 已升级且旧 app不兼容：

```text
APPLICATION_ONLY rollback denied
```

---

# 128. Forward Fix

可选择：

```text
new release
```

修复，而不是 DB downgrade。

---

# 129. Restore Required

若必须回数据库：

```text
12C Restore / DR
```

不是普通 RollbackRun。

---

# 130. Rollback Trigger

可以：

```text
Human decision
critical post-deployment verification fail
startup fail
schema incompatibility
```

---

# 131. No Blind Auto Rollback V1

Alert/SLO breach：

```text
may recommend rollback
```

但不自动执行生产 rollback。

---

# 132. Why

某些故障例如：

```text
Exchange incident
Credential incident
DB external issue
```

与新版本无关。

自动 rollback可能扩大事故。

---

# 133. RollbackRun

```text
RollbackRun
├── rollbackRunId
├── deploymentRunId
├── rollbackPlanId
├── status
├── initiatedByActorSnapshotId
├── startedAt
├── completedAt nullable
├── resultingRuntimeRevision nullable
├── resultingSchemaVersion nullable
├── verificationResultRef nullable
└── rollbackHash
```

---

# 134. Rollback Status

```text
CREATED
VALIDATING
EXECUTING
VERIFYING
COMPLETED
FAILED
RESTORE_REQUIRED
```

---

# 135. Human-Only Rollback

生产：

```text
ActorType = HUMAN
permission = ROLLBACK_EXECUTE
```

---

# 136. Rollback Does Not Enable Live

同部署。

---

# 137. Failed Rollback

触发：

```text
Incident
Operational Restriction
```

Live仍 disabled/restricted。

---

# 138. Emergency Fix

`EMERGENCY_FIX` 仍必须：

```text
immutable artifact
exact digest
Human approval
rollback plan
audit
post verification
```

可缩短：

```text
change window / review ceremony
```

不能绕过：

```text
artifact identity
security
migration safety
Live separation
```

---

# 139. Change Freeze

可配置：

```text
ChangeFreezePolicy
```

---

# 140. Freeze Scope

例如：

```text
PRODUCTION_APPLICATION
PRODUCTION_SCHEMA
PRODUCTION_CONFIG
```

---

# 141. Emergency Override

必须：

```text
HUMAN
CHANGE_FREEZE_OVERRIDE
reason
audit
```

---

# 142. No AI Freeze Override

---

# 143. Config-only Deployment

仍要：

```text
exact ConfigBundle
fingerprint
approval
verification
```

---

# 144. Hot Reload

若支持：

```text
no process restart
```

也不能跳过 governance。

---

# 145. Security Config

例如：

```text
CORS
OIDC
secret provider policy
```

ChangeRiskClass至少：

```text
HIGH
```

可配置 policy。

---

# 146. Observability Config

Alert/SLO rule变化：

走：

```text
OBSERVABILITY_CONFIG
```

同时遵 12D versioning。

---

# 147. Risk Config

业务 `LiveRiskPolicy`：

不走 generic config change激活。

仍走 10E：

```text
RiskPolicy governance
```

---

# 148. Live Flags

```text
qsp.live-trading.enabled
qsp.live.execution.enabled
```

属于敏感生产配置。

Change deployment只可：

```text
set technical availability
```

实际 persisted LiveTradingControl仍独立。

---

# 149. Safer Production Default

Release package：

```text
qsp.live-trading.enabled=false
qsp.live.execution.enabled=false
```

如果生产运营决定技术开关置 true：

必须：

```text
explicit approved Config Change
```

并仍不等于 Live Control ENABLED。

---

# 150. ClientOrder Namespace

改变：

```text
clientOrderId prefix/namespace
```

属于 HIGH risk config。

必须检查：

```text
collision
recovery compatibility
historical order lookup
```

---

# 151. Exchange Endpoint Change

例如：

```text
testnet → production
```

必须：

```text
CRITICAL/high governed change
environment compatibility
credential compatibility
```

---

# 152. No Environment Flip By Tag

不能通过：

```text
same config + different image tag
```

隐式切换 exchange环境。

---

# 153. Release Health

```text
ReleaseHealth
├── releaseId
├── environment
├── deploymentRunId
├── healthStatus
├── observedAt
├── activeIncidentRefs
├── sloStatusSummary
├── verificationHash
└── healthHash
```

---

# 154. Release Health ≠ Live Readiness

---

# 155. Incident Integration

部署期间发生：

```text
SEV1/SEV2
```

DeploymentRun：

```text
pause/fail depending policy
```

---

# 156. Deployment Incident Type

12D：

```text
DEPLOYMENT
```

---

# 157. Recent Change Evidence

IncidentEvidenceSnapshot应可引用：

```text
deploymentRunId
releaseId
changeRequestId
runtimeRevision
configFingerprint
schemaVersion
```

---

# 158. Correlation ≠ Cause

最近 deployment：

```text
does not automatically become root cause
```

---

# 159. SLO Integration

Deployment后可观察：

```text
error rate
latency
queue depth
readiness
```

但 V1：

```text
no automatic rollback from SLO alone
```

---

# 160. Deployment Verification Window

可配置：

```text
immediate checks
short observation window
```

---

# 161. Long SLO Window

不需要等：

```text
30-day SLO
```

才能完成 deployment。

---

# 162. Verification Focus

部署完成需证明：

```text
system operationally coherent
```

不是长期可靠性已被证明。

---

# 163. Build Provenance

至少记录：

```text
source revision
build tools
artifact digests
dependency lock hashes
base image digest
CI run reference if available
```

---

# 164. CI Identity

如有：

```text
ciRunId
```

可存 metadata。

不作为唯一 artifact identity。

---

# 165. CI Secret

不进入 provenance。

---

# 166. Build Environment

生产 artifact不应在开发者笔记本随意构建。

推荐：

```text
CI-controlled build
```

---

# 167. Manual Build

开发/test允许。

生产 Release policy默认：

```text
CI provenance required
```

---

# 168. Artifact Repository

可以是：

```text
container registry
package artifact store
```

12E只存：

```text
ref + digest
```

---

# 169. No Artifact Blob In PostgreSQL

---

# 170. Artifact Verification

下载/部署前：

```text
digest verify
```

---

# 171. Artifact Revocation

若 Release REVOKED：

```text
new deployment denied
```

已运行实例：

```text
alert/operator decision
```

不自动 kill。

---

# 172. Release Roll-Forward

新 hotfix：

```text
new ReleaseCandidate
new Release
new ChangeRequest
```

不能修改已 Released artifact。

---

# 173. Release Immutability

`RELEASED` candidate/artifacts：

```text
immutable
```

---

# 174. Version Number

humanVersion例如：

```text
1.4.0
1.4.1
```

用于人类识别。

真正 identity：

```text
releaseHash + artifact digests
```

---

# 175. No Version Reuse

同 environment governance中：

```text
humanVersion unique
```

推荐。

---

# 176. Backend / Frontend Compatibility

ReleaseManifest必须把：

```text
backend
frontend
```

作为同一 release bundle或明确兼容组合。

---

# 177. Frontend Cache

部署新 frontend需考虑：

```text
hashed static assets
cache-control
```

避免旧 index引用不存在bundle。

---

# 178. API Compatibility

CONTROLLED_RESTART下不要求跨多个 backend版本长期兼容。

但 frontend/browser可能短暂缓存旧版本。

关键 API 应：

```text
graceful compatibility or force reload/version mismatch handling
```

---

# 179. Runtime Version API

提供：

```text
GET /api/system/version
```

返回安全 metadata：

```text
releaseVersion
runtimeRevision
buildArtifactHash
schemaVersion
configFingerprint prefix/hash
startupGeneration
```

不返回 secret。

---

# 180. Frontend Version Check

unm 可检测：

```text
frontend release != backend compatible release
```

提示 reload。

---

# 181. Startup Generation

每次 app启动：

```text
new startupGeneration
```

进入：

```text
operational status
Production Acceptance staleness
incident evidence
```

---

# 182. Deployment History

UI 可查询：

```text
Release
Change Request
Deployment Run
Rollback Run
```

---

# 183. No Deployment Button For AI

AI Research UI没有：

```text
Deploy
Approve Change
Rollback
```

---

# 184. RBAC Permissions

向 12A 增加：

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
CONFIG_CHANGE_EXECUTE
MIGRATION_EXECUTE
MAINTENANCE_MANAGE
```

---

# 185. Human-Only

至少：

```text
RELEASE_APPROVE
CHANGE_APPROVE
CHANGE_FREEZE_OVERRIDE
DEPLOYMENT_EXECUTE production
ROLLBACK_EXECUTE production
CONFIG_CHANGE_EXECUTE production
MIGRATION_EXECUTE production
```

---

# 186. Suggested Role

可新增 built-in：

```text
RELEASE_OPERATOR
```

---

# 187. RELEASE_OPERATOR

建议显式权限：

```text
RELEASE_READ
CHANGE_READ
DEPLOYMENT_READ
DEPLOYMENT_EXECUTE
ROLLBACK_EXECUTE
MAINTENANCE_MANAGE
```

---

# 188. RELEASE_APPROVER

可选新增：

```text
RELEASE_APPROVER
```

拥有：

```text
RELEASE_READ
RELEASE_APPROVE
CHANGE_READ
CHANGE_APPROVE
```

---

# 189. No Implicit LIVE_ADMIN

Release roles：

```text
do not include Live/Risk/Promotion permissions
```

---

# 190. SYSTEM_ADMIN

也不自动拥有 deployment。

如需要：

```text
assign additional role
```

---

# 191. Separation Of Duties

V1可配置：

```text
requesterMayApprove = true
executorMayApprove = true
```

兼容单操作者。

严格模式未来可要求：

```text
distinct approver
```

但不能假装已有 four-eyes。

---

# 192. Deployment Initiator

实际执行 production：

```text
HUMAN
```

Deployment step executor可由：

```text
SYSTEM_DEPLOYMENT_WORKER
```

代执行 typed steps，

但必须保留：

```text
Human initiator + approval chain
```

---

# 193. SYSTEM_DEPLOYMENT_WORKER

只拥有：

```text
typed deployment step capability
```

不能：

```text
approve
change plan
enable Live
```

---

# 194. AI Boundary

AI可：

```text
review release notes
summarize test failures
draft ChangeRequest
draft RollbackPlan
analyze deployment incident evidence
```

不能：

```text
approve Release
approve Change
execute Deployment
execute Rollback
run Migration
change production Config
```

---

# 195. Change Audit

```text
ReleaseAuditRecord
```

至少动作：

```text
RELEASE_CANDIDATE_CREATED
RELEASE_VALIDATION_COMPLETED
RELEASE_APPROVED
RELEASE_REVOKED
CHANGE_REQUEST_CREATED
CHANGE_APPROVED
CHANGE_REJECTED
CHANGE_SCHEDULED
DEPLOYMENT_STARTED
DEPLOYMENT_STEP_COMPLETED
MIGRATION_STARTED
MIGRATION_COMPLETED
DEPLOYMENT_VERIFICATION_COMPLETED
DEPLOYMENT_COMPLETED
DEPLOYMENT_FAILED
ROLLBACK_STARTED
ROLLBACK_COMPLETED
ROLLBACK_FAILED
CONFIG_DRIFT_DETECTED
CHANGE_FREEZE_OVERRIDDEN
```

---

# 196. Audit Actor

复用：

```text
AuditActorSnapshot
```

---

# 197. Deployment Events

建议：

```text
ReleaseApprovedEvent
ChangeApprovedEvent
DeploymentStartedEvent
DeploymentCompletedEvent
DeploymentFailedEvent
RollbackStartedEvent
RollbackCompletedEvent
ConfigDriftDetectedEvent
```

---

# 198. No Live Enable Listener

Architecture test必须保证：

```text
DeploymentCompletedEvent
↛ EnableLive
```

---

# 199. Persistence Tables

建议：

```text
build_identity
build_artifact
release_candidate
release
release_manifest
environment_promotion_record
change_request
change_approval
config_bundle
config_drift
database_migration_plan
deployment_plan
deployment_run
deployment_step
post_deployment_verification
rollback_plan
rollback_run
release_audit
```

---

# 200. Artifact Bytes

不存 DB BLOB。

---

# 201. Build Metadata Immutability

BuildIdentity / BuildArtifact：

```text
immutable
```

---

# 202. Release Candidate Mutation

只有 DRAFT 可更新。

进入 VALIDATING 后核心 artifact refs冻结。

---

# 203. Release Immutable

APPROVED/ACTIVE release定义：

```text
immutable
```

---

# 204. Change Draft

DRAFT可编辑。

---

# 205. Approved Change

核心内容：

```text
immutable
```

如需修改：

```text
new revision/new ChangeRequest
```

---

# 206. Deployment Run Immutable Facts

历史 step/result不覆盖。

---

# 207. Deployment State Transitions

必须验证合法 transition。

---

# 208. Concurrency

同 environment：

```text
one deployment lock
```

---

# 209. Concurrent Config Change

生产：

```text
cannot race with deployment
```

除非属于同 ChangeRequest。

---

# 210. Concurrent Migration

严格：

```text
one active migration
```

---

# 211. Migration Lock

可使用：

```text
Flyway lock/database advisory lock/deployment lock
```

---

# 212. No Long DB Lock For Human Approval

approval和execution分离。

---

# 213. Deployment CLI

必须提供：

```text
scripts/qsp-release
scripts/qsp-deploy
scripts/qsp-rollback
scripts/qsp-config-verify
```

或等价。

---

# 214. Why CLI

生产 UI可能在部署期间不可用。

---

# 215. CLI No Secret Args

沿用 12B。

---

# 216. CLI Exact Identity

Production command必须输入/解析：

```text
releaseId
planHash
artifact digest
target environment
```

---

# 217. No `deploy latest`

生产禁止。

---

# 218. CLI Confirmation

可要求：

```text
--confirm-production
```

但它只是 UX，不替代 RBAC/Change Approval。

---

# 219. No Arbitrary Compose File From User

部署脚本使用：

```text
version-controlled known compose/config templates
```

---

# 220. Docker Compose

production compose需：

```text
pin image digest
read-only secret mounts
health checks
restart policy
resource limits where appropriate
```

---

# 221. No Source Mount In Production

禁止：

```text
bind-mount working source tree
```

运行生产服务。

---

# 222. No Maven/Node Build On Production Host

生产只运行：

```text
prebuilt artifacts/images
```

---

# 223. Container Image

应包含：

```text
runtime only
```

尽量不包含 build toolchain。

---

# 224. Frontend Deployment

如 nginx/static image：

同样：

```text
digest pinned
```

---

# 225. Migration Tool

可使用 backend image中的 Flyway能力或独立 migration command。

必须：

```text
same migration bundle as Release
```

---

# 226. Release Notes

建议：

```text
ReleaseNotes
├── summary
├── breakingChanges
├── migrationNotes
├── configChanges
├── operationalChanges
├── knownIssues
└── notesHash
```

---

# 227. AI Draft Release Notes

允许，

但最终内容需 Human review。

---

# 228. Production Change Checklist

至少：

```text
exact artifact
exact digest
exact config fingerprint
exact schema transition
backup
rollback
observability
maintenance
RBAC
approval
post verification
```

---

# 229. Pre-Deployment Operational State

建议：

```text
no unresolved UNKNOWN Order
reconciliation CONSISTENT
Market READY or intentionally maintenance-blocked
DB healthy
no active critical incident
```

---

# 230. Existing Critical Incident

默认：

```text
block non-emergency deployment
```

---

# 231. Emergency Fix During Incident

允许：

```text
EMERGENCY_FIX
```

但必须显式关联 Incident。

---

# 232. Emergency Fix Evidence

至少：

```text
incidentId
reason
expected mitigation
rollback plan
```

---

# 233. No Emergency Shortcut To Live

---

# 234. Deployment Failure

立即：

```text
keep Live DISABLED
keep/increase restriction
open/update DEPLOYMENT incident
preserve evidence
```

---

# 235. Migration Failure

不得：

```text
continue starting application blindly
```

---

# 236. Partial Migration

进入：

```text
FAILED / manual recovery
```

按 Flyway状态调查。

不能自动 repair。

---

# 237. Post-Migration App Failure

先评估：

```text
old app schema compatibility
```

再决定 rollback。

---

# 238. Rollback Compatibility Evaluator

```text
RollbackCompatibilityEvaluator
```

纯确定性判断：

```text
ALLOW_APPLICATION_ROLLBACK
FORWARD_FIX_REQUIRED
RESTORE_REQUIRED
INDETERMINATE
```

---

# 239. No AI Rollback Authority

AI可以建议，

Evaluator + Human决定。

---

# 240. Restore Required

必须切换到 12C：

```text
RestorePlan / DR
```

---

# 241. Post-Rollback Verification

同 deployment：

```text
runtime
schema
config
health
reconciliation
observability
```

---

# 242. Rollback Acceptance

Rollback成功后旧 production acceptance也：

```text
STALE
```

因为 startup generation / runtime facts已变化。

---

# 243. Release Revocation

安全漏洞/错误 artifact时：

```text
Release = REVOKED
```

---

# 244. Revocation Does Not Kill Current Process

只是：

```text
prevent new deployment
alert current deployment
```

是否下线：

```text
Human incident/change decision
```

---

# 245. Change Freeze

例如：

```text
during active DR
during critical incident
scheduled freeze
```

阻止非紧急 production changes。

---

# 246. Freeze Check

PreDeployment必须执行。

---

# 247. Drift Detection

部署后和周期性：

```text
observed runtime config fingerprint
vs expected
```

---

# 248. Drift Sources

例如：

```text
manual env change
compose edit
property override
wrong image
unexpected secret ref version metadata
```

---

# 249. Secret Version

Secret value不进 fingerprint。

可包含：

```text
opaque versionRef
```

如果安全。

---

# 250. Drift Response

`UNAPPROVED`：

```text
alert
incident per severity
block next deployment completion
```

若影响安全：

```text
request restriction
```

由 12D/10D policy。

---

# 251. No Auto Rewrite To Expected Config

检测 drift后：

```text
do not silently overwrite production
```

需 Human change。

---

# 252. Environment Identity

应用启动必须知道：

```text
environment
deployment target identity
exchange environment
DB identity
```

---

# 253. Environment Guard

Production Release若连接：

```text
test DB / testnet credential / wrong exchange endpoint
```

必须 fail startup/readiness。

---

# 254. Production DB Guard

可检查：

```text
database environment marker
```

避免误连接。

---

# 255. Environment Marker

建议：

```text
system_environment_identity
```

表/配置，

包含：

```text
environment
installationId
```

---

# 256. Installation ID

长期稳定：

```text
production installation identity
```

不含 secret。

---

# 257. Restore Integration

12C DR cutover后：

```text
installation/environment identity
```

必须正确恢复/确认。

---

# 258. Observability Integration

12D metrics/logs包含：

```text
releaseVersion
runtime revision
environment
```

但避免高基数 digest作为 metric tag。

digest可出现在：

```text
info endpoint/log metadata
```

---

# 259. Info Endpoint

Actuator `/info` 可安全展示：

```text
releaseVersion
source commit short hash
runtime revision
```

不要完整 config/secrets。

---

# 260. Change Metrics

建议：

```text
qsp_release_deployments_total{environment,result}
qsp_release_deployment_duration_seconds{environment}
qsp_release_rollbacks_total{result}
qsp_release_migrations_total{result}
qsp_release_config_drift_total{class}
qsp_release_post_verification_total{result}
```

---

# 261. No ReleaseId Metric Tag

---

# 262. Alerts

至少：

```text
DEPLOYMENT_FAILED
MIGRATION_FAILED
POST_DEPLOYMENT_VERIFICATION_FAILED
CONFIG_DRIFT_UNAPPROVED
RELEASE_REVOKED_RUNNING
SCHEMA_RUNTIME_INCOMPATIBLE
DEPLOYMENT_LOCK_STUCK
```

---

# 263. Deployment Lock Stuck

必须：

```text
lease/expiry or explicit operator recovery
```

不能永远锁死。

---

# 264. Lock Recovery

只清理：

```text
expired lock + no active deployment worker
```

并审计。

---

# 265. No Unsafe Force Unlock

生产 force unlock：

```text
HUMAN
reason
audit
```

---

# 266. Release Runbooks

本规格要求生成：

```text
docs/runbooks/PRODUCTION-DEPLOYMENT.md
docs/runbooks/DATABASE-MIGRATION.md
docs/runbooks/APPLICATION-ROLLBACK.md
docs/runbooks/CONFIG-DRIFT.md
docs/runbooks/EMERGENCY-HOTFIX.md
```

---

# 267. PRODUCTION-DEPLOYMENT Runbook

至少：

```text
verify exact Release
verify Change approval
confirm Live disabled
confirm maintenance restriction
confirm backup
verify migration
deploy digest-pinned artifact
startup guard
reconcile
post verification
confirm Live remains disabled
refresh Production Acceptance
```

---

# 268. DATABASE-MIGRATION Runbook

至少：

```text
Flyway validate
schema from/to
lock risk
backup
migration execution
verification
partial failure
no automatic repair
rollback compatibility
forward fix / restore escalation
```

---

# 269. APPLICATION-ROLLBACK Runbook

至少：

```text
determine schema compatibility
choose target Release
keep Live disabled
deploy exact old artifact
verify
if schema incompatible → forward fix or 12C restore
```

---

# 270. CONFIG-DRIFT Runbook

至少：

```text
detect
compare fingerprint
identify safe changed keys
never reveal secret values
classify expected/unapproved
open ChangeRequest
apply approved correction
verify
```

---

# 271. EMERGENCY-HOTFIX Runbook

至少：

```text
link Incident
immutable hotfix Artifact
minimum required tests
Human approval
rollback plan
deploy with Live disabled
verify
no auto re-enable
postmortem/change follow-up
```

---

# 272. Test Strategy

必须覆盖：

```text
artifact identity
digest pinning
build provenance
dirty build rejection
release lifecycle
change lifecycle
approval hash binding
environment promotion
config fingerprint
drift
migration compatibility
Flyway validation
deployment plan staleness
deployment locking
maintenance
restart safety
post verification
rollback compatibility
rollback
incident integration
RBAC
AI boundaries
CLI
Docker Compose hardening
persistence
concurrency
restart
PostgreSQL Testcontainers
```

---

# 273. Test — Build Identity

same metadata canonical hash stable。

---

# 274. Test — Dirty Production Build

rejected。

---

# 275. Test — Artifact Digest

tampered artifact rejected。

---

# 276. Test — Container Tag Only

production plan rejected。

---

# 277. Test — Exact Digest

accepted。

---

# 278. Test — Build Once Promote

production uses same digest as validated artifact。

---

# 279. Test — Rebuild For Production

different digest requires new ReleaseCandidate。

---

# 280. Test — Release Candidate READY

all required evidence must pass。

---

# 281. Test — Release Immutable

after approval cannot change digest。

---

# 282. Test — Revoked Release

new deploy denied。

---

# 283. Test — Release Manifest Secret Sentinel

absent。

---

# 284. Test — Strategy Promotion Not Generic Change

cannot invoke through ChangeRequest。

---

# 285. Test — RiskPolicy Not Generic Config Activation

cannot bypass 10E。

---

# 286. Test — Credential Rotation Not Generic Change

cannot bypass 12B。

---

# 287. Test — Change Approval Human Only

AI/AUTOMATION denied。

---

# 288. Test — Stale Approval

changeHash changed → invalid。

---

# 289. Test — Deployment Human Initiator

required。

---

# 290. Test — SYSTEM Worker Cannot Approve

denied。

---

# 291. Test — Deployment Does Not Enable Live

through all statuses。

---

# 292. Test — Deployment Does Not Arm Guard

through all statuses。

---

# 293. Test — Deployment Does Not Promote Strategy

architecture test。

---

# 294. Test — Deployment Does Not Activate Risk

architecture test。

---

# 295. Test — Maintenance vs Silence

independent。

---

# 296. Test — Plan Immutable

approved plan cannot edit。

---

# 297. Test — Stale Current Runtime

plan execution denied。

---

# 298. Test — Fresh Backup Required

migration/high risk no fresh backup denied。

---

# 299. Test — Backup Not Rollback

database restore path invokes 12C only。

---

# 300. Test — Config Fingerprint Deterministic

same semantic config same hash。

---

# 301. Test — Secret Value Excluded From Fingerprint

different secret material same ref/version policy behaves correctly。

---

# 302. Test — SecretRef Version Included If Configured

opaque version change detected。

---

# 303. Test — Unapproved Drift

alert + completion blocked。

---

# 304. Test — No Secret In Drift

sentinel absent。

---

# 305. Test — Runtime Property Mutation Endpoint

absent。

---

# 306. Test — Migration UNKNOWN

production denied。

---

# 307. Test — Flyway Validate Failure

deployment blocked。

---

# 308. Test — No Auto Flyway Repair

path absent。

---

# 309. Test — Explicit Migration Step

production app startup does not silently migrate when disabled。

---

# 310. Test — Migration Lock

concurrent migrations blocked。

---

# 311. Test — Partial Migration Failure

app does not continue startup blindly。

---

# 312. Test — Backfill Idempotent

restart safe。

---

# 313. Test — Restart Live Disabled

pass。

---

# 314. Test — Persisted Previous Live Enabled

does not auto restore。

---

# 315. Test — Outstanding Exchange Orders

not cancel-all during deploy。

---

# 316. Test — Startup Recovery

reconciliation executes before readiness。

---

# 317. Test — Deployment Lock

one environment one active run。

---

# 318. Test — Expired Lock Recovery

safe/audited。

---

# 319. Test — Required Deployment Step

cannot silent skip。

---

# 320. Test — No Arbitrary Shell Step

unknown step rejected。

---

# 321. Test — AI Cannot Add Step

rejected。

---

# 322. Test — Post Verification Exact Runtime

mismatch FAIL。

---

# 323. Test — Post Verification Schema

mismatch FAIL。

---

# 324. Test — Post Verification Config

mismatch FAIL。

---

# 325. Test — Post Verification Market/Account Recovery

required。

---

# 326. Test — Verification PASS No Live

pass。

---

# 327. Test — Old Production Acceptance Stale

deployment invalidates。

---

# 328. Test — RollbackPlan Required

production change without plan rejected。

---

# 329. Test — Application Rollback Compatible Schema

allowed。

---

# 330. Test — Application Rollback Incompatible Schema

denied。

---

# 331. Test — Restore Required

routes to 12C。

---

# 332. Test — No Auto DB Down Migration

pass。

---

# 333. Test — SLO Breach Does Not Auto Rollback

pass。

---

# 334. Test — Human Rollback Only

AI/AUTOMATION denied。

---

# 335. Test — Rollback No Live Enable

pass。

---

# 336. Test — Emergency Hotfix Still Immutable

pass。

---

# 337. Test — Emergency Hotfix Has Incident Link

required when incident-triggered。

---

# 338. Test — Change Freeze

normal deploy denied。

---

# 339. Test — Freeze Override Human Only

pass。

---

# 340. Test — Config-only Change Governed

pass。

---

# 341. Test — Runtime Reload Still Audited

pass。

---

# 342. Test — Live Technical Flag Does Not Enable Control

pass。

---

# 343. Test — ClientOrder Namespace High Risk

requires appropriate approval/checks。

---

# 344. Test — Exchange Environment Mismatch

startup/readiness fail。

---

# 345. Test — Release Revocation Current Runtime

alert generated, process not auto-killed。

---

# 346. Test — Backend/Frontend Release Compatibility

mismatch detected。

---

# 347. Test — Version API No Secret

sentinel absent。

---

# 348. Test — Startup Generation Changes

every restart。

---

# 349. Test — AI No Deploy/Approve/Rollback

architecture/RBAC pass。

---

# 350. Test — Release Roles No Live Permission

pass。

---

# 351. Test — SYSTEM_ADMIN No Implicit Deployment

pass。

---

# 352. Test — Deployment Audit

all transitions traceable。

---

# 353. Test — DeploymentCompleted No Live Listener

architecture pass。

---

# 354. Test — Artifact Not Stored In DB

schema/repository pass。

---

# 355. Test — Approved Change Immutable

pass。

---

# 356. Test — Concurrent Config Change

blocked during deployment。

---

# 357. Test — CLI No Deploy Latest

pass。

---

# 358. Test — CLI No Secret Args

pass。

---

# 359. Test — No Source Mount Production

compose validation pass。

---

# 360. Test — No Build Tool On Production Path

deployment script uses prebuilt artifacts。

---

# 361. Test — Image Digest Pinned

compose/rendered plan pass。

---

# 362. Test — Migration Bundle Matches Release

pass。

---

# 363. Test — Deployment Failure Opens Incident

pass。

---

# 364. Test — Deployment Failure Keeps Live Disabled

pass。

---

# 365. Test — Config Drift Alert

pass。

---

# 366. Test — Metrics Cardinality

no releaseId/digest labels。

---

# 367. Test — Runbook Validation

all required files and sections。

---

# 368. Architecture Tests

必须断言：

```text
AI module has no production DeploymentExecutor dependency
Research Orchestrator has no production DeploymentExecutor dependency
Deployment module has no LiveExecutionGateway submit/cancel capability
Deployment module has no Strategy Promotion approval capability
Deployment module has no RiskPolicy activation capability
DeploymentCompletedEvent has no LiveEnable listener
Rollback module cannot invoke database restore directly; uses 12C contract
Config change path cannot modify Secret material
Release artifact bytes are not stored in PostgreSQL
Production deployment cannot resolve mutable "latest" identity
```

---

# 369. PostgreSQL Testcontainers

覆盖：

```text
release lifecycle
candidate immutability
change lifecycle
approval hash binding
config bundle
drift records
migration plans
deployment plan/run
deployment steps
deployment lock
post verification
rollback plan/run
audit append-only
concurrency
restart persistence
```

---

# 370. Migration Integration Tests

必须使用真实：

```text
Flyway
PostgreSQL 18 compatible Testcontainers
```

覆盖：

```text
validate
migrate
failed migration
constraint/index presence
application compatibility
```

---

# 371. Deployment Simulation Test

自动执行：

```text
ReleaseCandidate
→ Change
→ Approval
→ Plan
→ Controlled Restart simulation
→ Migration
→ App start
→ Reconciliation fixture
→ PostVerification
→ COMPLETED
```

最后断言：

```text
LiveTradingControl != automatically ENABLED
```

---

# 372. Rollback Simulation Test

覆盖：

```text
deploy new app
post-check fail
compatible old app
rollback
verify
Live remains disabled
```

---

# 373. Incompatible Rollback Test

覆盖：

```text
schema advanced incompatibly
old app unsupported
→ APPLICATION_ONLY denied
→ FORWARD_FIX_REQUIRED / RESTORE_REQUIRED
```

---

# 374. Performance

Release/Deployment不是 Live hot path。

但要求：

```text
bounded log output
bounded CLI process output
bounded DB validation
no full artifact in memory
stream digest verification
migration timeout policy
step timeout policy
```

---

# 375. Deployment Process Output

外部 process stdout/stderr：

```text
stream / bounded capture
```

不能无限累计。

---

# 376. Step Timeout

每个 DeploymentStep：

```text
configured timeout
```

---

# 377. Migration Timeout

不可简单 kill PostgreSQL transaction而不记录状态。

Timeout后：

```text
FAILED
manual/Flyway state inspection
```

---

# 378. Frontend

新增：

```text
System / Releases
System / Changes
System / Deployments
System / Rollbacks
System / Config Drift
```

---

# 379. Release Page

展示：

```text
version
source revision
artifact digests
build provenance
SBOM/security evidence
status
environment promotion history
```

---

# 380. Change Page

展示：

```text
type
risk class
reason
plan
migration
backup evidence
rollback
approvals
window
```

---

# 381. Deployment Page

展示：

```text
exact release
plan hash
current step
runtime from/to
schema from/to
config fingerprint
maintenance state
post verification
```

---

# 382. Rollback Page

展示：

```text
compatibility
target release
schema state
reason
steps
verification
```

---

# 383. Config Drift Page

展示：

```text
expected fingerprint
observed fingerprint
safe changed keys
classification
incident/change refs
```

无 secret diff。

---

# 384. No Dangerous Combined Buttons

永久禁止：

```text
Deploy + Enable Live
Rollback + Enable Live
Approve Change + Deploy + Enable Live
```

---

# 385. SSE

可推送：

```text
ReleaseUpdated
ChangeUpdated
DeploymentUpdated
DeploymentStepUpdated
RollbackUpdated
ConfigDriftDetected
```

SSE只是 projection。

---

# 386. Production Acceptance Link

Deployment UI必须显示：

```text
Production Acceptance Status
```

部署完成后默认：

```text
STALE / REQUIRES_REFRESH
```

直到 10F重新完成。

---

# 387. Runbook Link

Deployment / Migration / Rollback 页面直接链接对应 Runbook。

---

# 388. Observability

每个 DeploymentRun设置：

```text
correlationId
changeRequestId in logs only
releaseVersion
```

不要作为高基数 metrics tag。

---

# 389. Deployment Metrics

```text
qsp_release_deployments_total{environment,result}
qsp_release_deployment_duration_seconds{environment}
qsp_release_rollbacks_total{result}
qsp_release_migrations_total{result}
qsp_release_config_drift_total{class}
qsp_release_post_verification_total{result}
```

---

# 390. Deployment Alert Catalog

至少：

```text
DEPLOYMENT_FAILED
MIGRATION_FAILED
POST_DEPLOYMENT_VERIFICATION_FAILED
CONFIG_DRIFT_UNAPPROVED
RELEASE_REVOKED_RUNNING
SCHEMA_RUNTIME_INCOMPATIBLE
DEPLOYMENT_LOCK_STUCK
```

---

# 391. Persistence / Retention

Release / Change / Deployment / Rollback / Audit：

```text
no hard delete V1
```

---

# 392. Artifact Retention

Artifact repository retention必须至少覆盖：

```text
currently deployed releases
rollback target releases
active incident evidence
retained audit requirements
```

---

# 393. Do Not Prune Rollback Target

当前生产上一已知可回退 Artifact：

```text
protected
```

直到 policy允许。

---

# 394. Release Retention ≠ Backup Retention

二者独立。

---

# 395. Implementation Tasks

## Task 1 — Build Identity Domain

实现：

```text
SourceRevision
BuildIdentity
BuildArtifact
digests
provenance
```

## Task 2 — Release Domain

实现：

```text
ReleaseCandidate
Release
ReleaseManifest
EnvironmentPromotionRecord
```

## Task 3 — Artifact Validation

实现：

```text
digest pinning
mutable tag rejection
artifact repository refs
```

## Task 4 — Change Management

实现：

```text
ChangeRequest
ChangeType
RiskClass
Approval
Window
Freeze
```

## Task 5 — Config Bundle / Fingerprint

实现：

```text
canonical config
secret exclusion
drift detection
```

## Task 6 — Migration Plan

实现：

```text
DatabaseMigrationPlan
Compatibility
Flyway validation
explicit migrate
```

## Task 7 — Deployment Plan

实现 immutable exact plan。

## Task 8 — Deployment Lock

实现 environment-level concurrency control。

## Task 9 — Deployment Executor

实现 typed steps。

禁止 arbitrary shell。

## Task 10 — Controlled Restart

实现 Docker Compose / process adapter。

## Task 11 — Startup Guard Integration

部署后复用 10B/10D/10F相关 readiness。

## Task 12 — Post Deployment Verification

实现 exact runtime/schema/config/health/reconciliation验证。

## Task 13 — Acceptance Staleness

部署使 10F acceptance stale。

## Task 14 — Rollback

实现：

```text
RollbackPlan
CompatibilityEvaluator
RollbackRun
```

## Task 15 — 12C Integration

`RESTORE_REQUIRED` 跳转正式 Restore/DR flow。

## Task 16 — Incident Integration

失败通过 12D创建/更新 DEPLOYMENT Incident。

## Task 17 — RBAC

扩展 12A roles/permissions。

## Task 18 — Audit / Events

实现 ReleaseAuditRecord和events。

## Task 19 — CLI

实现：

```text
qsp-release
qsp-deploy
qsp-rollback
qsp-config-verify
```

## Task 20 — Docker Hardening

实现：

```text
digest pinning
no source mount
prebuilt runtime
secret mounts
healthchecks
```

## Task 21 — Frontend

实现 378～387。

## Task 22 — Observability

实现 metrics/alerts/logging。

## Task 23 — Runbooks

生成 266 节全部文件。

## Task 24 — Persistence

Flyway + jOOQ 实现 199 节。

## Task 25 — Tests

完成全部 test matrix。

---

# 396. Acceptance Criteria

完成后必须满足：

1. Build ≠ Release。
2. Release ≠ Deployment。
3. Deployment ≠ Production Acceptance。
4. Deployment Success ≠ Live Ready。
5. Live Ready ≠ Live Enabled。
6. Application Rollback ≠ DB Rollback。
7. DB Migration ≠ App Startup。
8. Config Change ≠ Code Release。
9. Credential Rotation ≠ Config Change。
10. RiskPolicy Change ≠ Generic Change。
11. Strategy Promotion ≠ Release。
12. Maintenance ≠ Alert Silence。
13. Artifact Hash ≠ Git Commit。
14. Image Tag ≠ Image Digest。
15. Rollback ≠ Restore。
16. production使用immutable artifact。
17. production不现场rebuild。
18.同一artifact跨环境promotion。
19. production pin exact digest。
20. dirty build默认拒绝。
21. AI无production deploy authority。
22. Automation无approval authority。
23. Research Orchestrator无deployment capability。
24. Deployment不enable Live。
25. Deployment不arm guard。
26. Deployment不approve Promotion。
27. Deployment不activate Risk。
28. Deployment不改Secret value。
29. Deployment不绕Production Acceptance。
30. migration explicit/versioned。
31. no arbitrary SQL from user/AI。
32. no automatic Flyway repair。
33. rollback不blind downgrade schema。
34. production change全审计。
35. sensitive deploy HUMAN-only。
36. config fingerprint安全。
37. secret值不进fingerprint/manifest。
38. restart先startup guard。
39. restart不auto restore Live。
40. evidence绑定exact artifact/config/schema。
41. CONTROLLED_RESTART成为V1默认。
42.不伪装zero downtime。
43. SourceRevision完成。
44. commitId稳定。
45. dirty字段完成。
46. BuildIdentity完成。
47.工具版本记录。
48. BuildArtifact完成。
49. artifact types完整。
50. SHA-256 digest完成。
51. container digest支持。
52. production拒绝tag-only。
53.禁止deploy latest。
54. build-once-promote完成。
55. reproducibility审计完成。
56. dependency lock evidence完成。
57. SBOM支持。
58. security scan evidence可绑定。
59. ReleaseCandidate完成。
60. candidate status完整。
61. READY evidence检查完成。
62. Release完成。
63. Release status完整。
64. ReleaseManifest完成。
65. manifest无Secret。
66. environment模型完成。
67. EnvironmentPromotionRecord完成。
68. release promotion不混淆strategy promotion。
69. ChangeRequest完成。
70. ChangeType完整。
71.专用治理不被generic change绕过。
72. risk class完整。
73. Change status完整。
74. ChangeApproval完成。
75. production approval Human-only。
76. stale approval失效。
77. AI不能approve/deploy/rollback。
78. ChangeWindow完成。
79. MaintenancePlan完成。
80. maintenance和silence分离。
81. production deploy默认Live disabled。
82. outstanding order不被cancel-all。
83. DeploymentPlan完成。
84. plan immutable。
85. BLUE_GREEN不伪实现。
86. exact artifact refs完成。
87. current runtime校验。
88. stale plan拒绝。
89. pre-deployment checks完整。
90. fresh backup要求完成。
91. backup不伪作rollback。
92. ConfigBundle完成。
93. secret refs only。
94. fingerprint canonical。
95. fingerprint含生产语义配置。
96. fingerprint排除secret值。
97. ConfigDrift完成。
98. unapproved drift可观测。
99. drift report无secret。
100. Config change受治理。
101. runtime reload不绕治理。
102.无Actuator property mutation。
103. MigrationPlan完成。
104. compatibility分类完整。
105. UNKNOWN production migration拒绝。
106. Flyway validate完成。
107. production auto migrate默认关闭。
108. migration explicit step。
109. lock risk记录。
110. heavy migration不伪装startup migration。
111. backfill idempotent/restartable。
112. migration verification完成。
113. startup guard完成。
114. persisted Live ENABLED不auto restore。
115. deployment steps完整。
116. quiescence语义正确。
117. DeploymentLock完成。
118. one active production deployment。
119. lock可安全恢复。
120. DeploymentRun完成。
121. status完整。
122. DeploymentStep完成。
123. required step无silent skip。
124. deployment无trading side effect。
125. process control typed。
126. no arbitrary shell from API。
127. unknown step拒绝。
128. PostDeploymentVerification完成。
129. PASS/FAIL/INDETERMINATE完成。
130. runtime exact验证。
131. artifact exact验证。
132. schema exact验证。
133. config exact验证。
134. security/db/redis/market/account/order/risk/observability验证。
135. verification PASS不enable Live。
136. deployment使旧Acceptance stale。
137. first launch与upgrade都刷新Acceptance。
138. Change completion需verification PASS。
139. Live另走Human governance。
140. RollbackPlan强制。
141. rollback types完整。
142. prefer forward migration。
143.旧app需schema compatibility。
144. incompatible app rollback denied。
145. Forward Fix支持。
146. Restore Required走12C。
147.无blind auto rollback。
148. RollbackRun完成。
149. production rollback Human-only。
150. rollback不enable Live。
151. failed rollback产生Incident/restriction。
152. Emergency Fix仍immutable/governed。
153. ChangeFreeze完成。
154. freeze override Human-only。
155. Config-only change同样governed。
156. Security config高风险处理。
157. Observability config版本化。
158. RiskPolicy不走generic config activation。
159. Live technical flags不等于Live Control。
160. clientOrder namespace变更高风险。
161. exchange endpoint环境guard完成。
162. ReleaseHealth完成。
163. ReleaseHealth不等于LiveReadiness。
164. deploy incident integration完成。
165. change evidence进入incident snapshot。
166. correlation不冒充causality。
167. SLO不自动rollback。
168. verification window可配置。
169. build provenance完整。
170. CI provenance可记录。
171. CI secret不进provenance。
172.生产推荐CI build。
173. artifact repository用ref+digest。
174.无artifact BLOB。
175. download/deploy前digest verify。
176. revoked release不允许新deploy。
177. revocation不自动kill当前进程。
178. hotfix是new Release。
179. released artifact immutable。
180. humanVersion不作为真正identity。
181. backend/frontend兼容关系完成。
182. frontend cache/version handling完成。
183. version API完成且无Secret。
184. startupGeneration完成。
185. deployment history可查询。
186. AI UI无deploy按钮。
187. RBAC permissions完成。
188. Human-only deploy权限完成。
189. Release roles无Live权限。
190. SYSTEM_ADMIN不隐式deploy。
191.单operator policy可配置且不伪four-eyes。
192. SYSTEM worker只执行typed steps。
193. AI只可draft/analyze。
194. audit actions完整。
195. AuditActorSnapshot复用。
196. deployment events完成。
197. DeploymentCompleted无Live listener。
198. persistence tables完成。
199. immutable records正确。
200. concurrency正确。
201. config change与deployment不race。
202. migration单实例执行。
203. CLI完成。
204. CLI无Secret args。
205. CLI exact identity。
206. production无deploy latest。
207. known compose templates only。
208. production compose pin digest。
209. no source mount。
210. no Maven/Node build on prod。
211. runtime image尽量无build toolchain。
212. frontend digest pinned。
213. migration bundle匹配Release。
214. ReleaseNotes支持。
215. AI release notes仅draft。
216. production checklist完整。
217. pre-deploy operational state验证。
218. critical incident默认阻止普通deploy。
219. emergency fix关联incident。
220. emergency fix无Live shortcut。
221. deployment failure保持Live disabled。
222. migration failure不继续启动。
223. partial migration不auto repair。
224. post-migration app failure先compatibility评估。
225. RollbackCompatibilityEvaluator完成。
226. AI无rollback authority。
227. post-rollback verification完成。
228. rollback使Acceptance stale。
229. release revocation完成。
230. change freeze integration完成。
231. drift周期检测完成。
232. drift不auto overwrite。
233. environment identity完成。
234. wrong DB/exchange/credential fail startup/readiness。
235. installationId完成。
236. DR integration完成。
237. observability integration完成。
238. no high-cardinality release metrics。
239. deployment metrics完成。
240. deployment alerts完成。
241. lock stuck alert完成。
242. release runbooks全部生成。
243. required tests全部通过。
244. Architecture Tests通过。
245. PostgreSQL Testcontainers通过。
246. real Flyway integration tests通过。
247. deployment simulation通过。
248. rollback simulation通过。
249. incompatible rollback test通过。
250. `mvn test`通过。
251. `mvn verify`通过。

---

# 397. Required Runbooks

Codex 必须生成：

```text
docs/runbooks/PRODUCTION-DEPLOYMENT.md
docs/runbooks/DATABASE-MIGRATION.md
docs/runbooks/APPLICATION-ROLLBACK.md
docs/runbooks/CONFIG-DRIFT.md
docs/runbooks/EMERGENCY-HOTFIX.md
```

---

# 398. Production Deployment Runbook Minimum Sequence

```text
1. Select exact approved Release
2. Verify artifact digest
3. Verify approved ChangeRequest/hash
4. Verify no blocking Change Freeze
5. Verify no unresolved blocking incident
6. Set/confirm Live DISABLED
7. Apply maintenance/restrictive safety state
8. Record outstanding Exchange order state
9. Confirm fresh validated backup
10. Flyway validate
11. Verify migration plan
12. Acquire deployment lock
13. Stop production mutations
14. Stop old application
15. Execute explicit migration if required
16. Deploy exact backend digest
17. Deploy exact frontend digest
18. Start application
19. Run startup guard
20. Rebuild/recover runtime state
21. Reconnect Market/Public stream
22. Reconnect Private stream
23. Run account/order reconciliation
24. Verify UNKNOWN orders
25. Build Risk snapshot
26. Verify config fingerprint
27. Verify metrics/logs/traces
28. Run post-deployment checks
29. Complete DeploymentRun
30. Confirm Live remains DISABLED
31. Mark previous Production Acceptance stale
32. Re-run required 10F acceptance/readiness
33. End maintenance when safe
34. If Live is later desired, use separate Human Live activation
```

---

# 399. Database Migration Runbook Minimum Sequence

```text
1. Identify from/to schema
2. Review migration SQL
3. Classify compatibility
4. Review lock/rewrite risk
5. Confirm DB capacity/WAL/disk
6. Confirm fresh backup
7. Run Flyway validate
8. Confirm application rollback compatibility
9. Disable Live / enter maintenance
10. Execute migration explicitly
11. Check Flyway history
12. Check required constraints/indexes
13. Run invariant checks
14. If migration fails, do not auto repair
15. Determine forward fix / compatible app rollback / 12C restore
```

---

# 400. Rollback Runbook Minimum Sequence

```text
1. Keep Live DISABLED
2. Identify exact current runtime/schema/config
3. Identify target Release digest
4. Run RollbackCompatibilityEvaluator
5. If compatible, deploy exact prior artifact
6. Restore approved prior ConfigBundle if required
7. Do not automatically downgrade DB
8. Start application
9. Run startup/recovery/reconciliation
10. Run post-rollback verification
11. Confirm Live remains DISABLED
12. Refresh Production Acceptance
13. If DB restore required, stop and use QSP-12C
```

---

# 401. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Build:
- source revision:
- build identity:
- provenance:
- artifact digests:
- SBOM:
- dependency locks:

Release:
- candidate:
- manifest:
- lifecycle:
- environment promotion:
- revocation:

Change Management:
- change types:
- risk classes:
- approval:
- windows:
- freeze:
- emergency fix:

Configuration:
- ConfigBundle:
- fingerprint:
- secret exclusion:
- drift:
- runtime reload governance:

Database Migration:
- plans:
- compatibility:
- Flyway validate:
- explicit migrate:
- lock risk:
- backfill:
- no auto repair:

Deployment:
- plan:
- lock:
- typed steps:
- controlled restart:
- startup guard:
- recovery:
- post verification:
- acceptance staleness:

Rollback:
- plan:
- compatibility evaluator:
- application-only:
- forward-fix:
- restore-required:
- post rollback verification:

Safety:
- Live disabled:
- no auto guard arm:
- no Strategy Promotion:
- no Risk activation:
- no Exchange order side effects:

RBAC:
- release roles:
- permissions:
- Human-only:
- AI/Automation boundaries:

CLI:
- qsp-release:
- qsp-deploy:
- qsp-rollback:
- qsp-config-verify:

Docker:
- digest pinning:
- no source mounts:
- prebuilt runtime:
- secret mounts:

Persistence:
- ...

Frontend:
- ...

Observability:
- metrics:
- alerts:
- incident integration:

Runbooks:
- PRODUCTION-DEPLOYMENT.md
- DATABASE-MIGRATION.md
- APPLICATION-ROLLBACK.md
- CONFIG-DRIFT.md
- EMERGENCY-HOTFIX.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- Kubernetes
- GitOps
- blue-green production rollout
- canary traffic shifting
- automatic deployment by AI
- automatic rollback by SLO
- automatic DB downgrade
- multi-region release orchestration
- custom artifact registry
- custom CI platform
- full four-eyes mandatory workflow

TODO:
- ...

Blockers:
- ...
```

---

# 402. Final Constraint

QSP Release 必须始终：

```text
SourceRevision
→ BuildIdentity
→ immutable Artifact
→ exact Digest
→ Validation Evidence
→ ReleaseCandidate
→ Human Release Approval
→ Release
```

QSP Production Change 必须始终：

```text
exact Release / ConfigBundle
→ ChangeRequest
→ Risk Classification
→ RollbackPlan
→ Human Approval
→ immutable DeploymentPlan
→ Pre-Deployment Checks
→ Live DISABLED
→ Maintenance / Restriction
→ Fresh Backup
→ explicit Migration
→ exact Artifact Deployment
→ Startup Guard
→ Recovery / Reconciliation
→ PostDeploymentVerification
→ Production Acceptance Refresh
```

失败时：

```text
Deployment Failure
→ Live remains DISABLED
→ Incident
→ RollbackCompatibilityEvaluator
→ compatible Application Rollback
OR Forward Fix
OR QSP-12C Restore
→ Verification
→ Production Acceptance Refresh
```

绝不：

```text
git pull
→ mvn package
→ production
```

绝不：

```text
docker pull latest
→ production
```

绝不：

```text
Deployment COMPLETED
→ Enable Live
```

绝不：

```text
Restart
→ restore previous ENABLED state automatically
```

绝不：

```text
Flyway failed
→ auto repair
```

绝不：

```text
Schema changed
→ blindly start old application
```

绝不：

```text
Rollback
→ automatic DB downgrade
```

绝不：

```text
SLO breach
→ automatic rollback
```

绝不：

```text
AI recommendation
→ deploy production
```

绝不：

```text
Research Orchestrator
→ DeploymentExecutor
```

绝不：

```text
Generic Config Change
→ activate RiskPolicy
```

绝不：

```text
Generic ChangeRequest
→ rotate Secret plaintext
```

绝不：

```text
Config Drift
→ silently overwrite production
```

必须始终成立：

```text
BuildIdentity
= exact provenance of immutable software output

BuildArtifact
= digest-addressed deployable artifact

Release
= Human-approved immutable artifact set

ChangeRequest
= governed reason/risk/plan for production mutation

ConfigBundle
= immutable non-secret configuration snapshot

DatabaseMigrationPlan
= explicit schema transition contract

DeploymentPlan
= exact frozen execution plan

DeploymentRun
= auditable actual deployment execution

PostDeploymentVerification
= proof that deployed runtime matches intended runtime

RollbackPlan
= pre-declared recovery path for change failure

RollbackCompatibilityEvaluator
= prevents unsafe old-code/new-schema combinations

Production Acceptance
= separate gate after deployment

LiveTradingControl
= separate Human operational authority
```

只有当 QSP 能明确回答：

```text
现在 production 跑的是哪个 exact Artifact digest？
它来自哪个 Git commit？
Build 是否 dirty？
这个 Artifact 在 Test/Testnet 是否就是同一份？
ReleaseManifest 的 hash 是什么？
当前 ChangeRequest 为什么被批准？
谁批准？
DeploymentPlan 是否仍匹配当前 runtime/schema/config？
数据库迁移从哪个版本到哪个版本？
Migration 是 backward-compatible、forward-only、destructive 还是 unknown？
Fresh Backup 在哪里？
Rollback target是否兼容当前 schema？
如果不兼容，为什么不能盲目 rollback？
Deployment 后为什么旧 Production Acceptance 自动 stale？
当前 observed ConfigFingerprint 是否与 approved bundle一致？
有没有 unapproved drift？
部署期间为什么不会下单或 cancel-all？
部署完成后为什么 Live 仍是 DISABLED？
谁可以最终重新启用 Live？
```

QSP 才具备可审计、可回退、不会因发布过程绕过交易安全边界的生产 Release / Deployment / Change Management 基础。
