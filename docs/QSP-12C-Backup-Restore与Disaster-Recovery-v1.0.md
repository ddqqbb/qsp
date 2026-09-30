# QSP-12C Backup、Restore 与 Disaster Recovery v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Backup / Point-in-Time Recovery / Restore Verification / Disaster Recovery / Post-Restore Reconciliation  
> **Primary Areas**: `infrastructure.backup`, `infrastructure.recovery`, `common.audit`  
> **Backend**: `unx`  
> **Operations**: `scripts/`, `docker/`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-03E-Market数据恢复与Readiness-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`

---

# 1. Objective

QSP 已经明确：

```text
PostgreSQL = Source of Truth
Redis      = rebuildable cache/runtime
Exchange   = authoritative external source for actual orders/fills/balances
Secrets    = external secret source
```

12C 正式回答：

```text
如果 PostgreSQL 损坏、磁盘丢失、节点不可恢复、误操作破坏数据、
部署事故导致需要回滚，QSP 如何备份和恢复？

怎样保证 backup 可验证、可追踪、可恢复，而不只是“有一个 dump 文件”？

怎样支持 Point-in-Time Recovery？

如果数据库恢复到了 T0，
但 Binance 在 T0 之后已经产生了真实订单、Fill、余额变化，
QSP 如何避免把旧数据库直接当成现实继续交易？

如何保证恢复后：
- 不自动 Live
- 不盲目重发订单
- 不复用已在 Exchange 使用过的 order identity
- 不假装 Position / Portfolio 已一致
- 不丢失 Audit / Strategy / Research lineage
- 不把 Redis 当恢复来源
- 不把 Secret 打进 Backup
```

正式恢复链：

```text
Backup Policy
→ consistent PostgreSQL backup
→ BackupManifest
→ checksums / validation
→ protected BackupRepository
→ retention
→ restore request
→ isolated restore target
→ artifact verification
→ PostgreSQL restore / PITR
→ schema/runtime compatibility verification
→ QSP RECOVERY_MODE
→ Redis rebuild
→ Market recovery/backfill
→ Exchange account/order/fill reconciliation
→ Position/Portfolio reconciliation
→ consistency verification
→ Human DR cutover approval
→ production starts with Live DISABLED
→ normal production readiness chain
→ explicit Live re-enable only later
```

核心原则：

> **Restore 成功只表示“数据库成功恢复”，不表示“交易现实已经恢复一致”。对于真实交易系统，Restore 后必须把 Exchange 视为恢复窗口内订单、Fill、余额的外部事实来源，完成 reconciliation 后才能重新进入正常生产状态；任何 Restore 都不得自动开启 Live。**

---

# 2. Fundamental Separation

永久成立：

```text
Backup
≠ Restore

Restore
≠ Recovery Complete

Recovery Complete
≠ Reconciliation Complete

Reconciliation Complete
≠ Live Enabled

Database Snapshot
≠ Exchange Reality

Backup Manifest
≠ Backup Artifact

Backup Integrity
≠ Backup Authenticity

Redis Recovery
≠ Database Restore

Secret Backup
≠ QSP Database Backup

Application Release
≠ Database Backup

Point-In-Time Recovery
≠ Application Rollback

Disaster Recovery
≠ Trading Retry

DR Drill
≠ Production Cutover
```

---

# 3. Core Invariants

必须永久成立：

```text
PostgreSQL backup
must be transactionally consistent

backup artifacts
must have integrity metadata

backup manifest
must be stored outside the primary PostgreSQL database

restore
must not depend on primary PostgreSQL being healthy

Redis
must never be the authoritative restore source

secret plaintext
must never be included in QSP backup artifacts

restore target
must start with production side effects disabled

restore target
must not automatically enable Live

restore target
must not automatically arm ProductionSideEffectGuard

restore target
must not automatically activate new RiskPolicy

restore target
must not automatically approve Promotion

restored UNKNOWN/PENDING orders
must not be blindly resubmitted

post-restore execution
must be blocked until required reconciliation completes

Exchange orders/fills after restore point
must be discovered or explicitly proven absent

post-restore market data gaps
must be recovered before new Live BUY

open Positions
must remain bound to their originating StrategyVersion

audit/history
must survive restore

backup deletion
must be governed and auditable

backup verification
must not require secret values to be stored in manifest

DR workflow
must be usable when normal QSP UI is unavailable

production DR cutover
must require HUMAN authorization

all restore/cutover actions
must be auditable

Live enable after DR
must still use the normal production readiness chain
```

---

# 4. Scope

本规格定义：

```text
RecoveryObjectiveProfile
BackupPolicy
BackupMode
BackupRun
BackupManifest
BackupArtifact
BackupRepository
BackupRepositoryProvider
BackupChecksum
BackupValidation
BackupRetentionPolicy
BackupCatalog
PostgreSQL logical backup
PostgreSQL physical base backup
WAL archival / PITR contract
backup compression
backup encryption metadata
backup retention
backup pruning
restore request
RestorePlan
RestoreTarget
RestoreMode
RestoreRun
RestorePoint
restore verification
schema compatibility
Flyway compatibility
application release compatibility
RECOVERY_MODE
post-restore safety
Redis rebuild
Market recovery
Exchange reconciliation
Order/Fill reconciliation
Position/Portfolio reconciliation
post-restore integrity checks
DR cutover
DR drill
recovery evidence
recovery audit
CLI/offline operation
RBAC
secrets boundary
events
persistence
observability
tests
acceptance criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
multi-region active-active database
automatic cross-region failover
PostgreSQL operator/Kubernetes operator
distributed consensus
custom block-level backup engine
custom WAL protocol
custom object-storage implementation
custom encryption/KMS system
automatic exchange account failover
automatic secondary exchange
automatic credential recovery
automatic Secret backup
automatic Live restart after disaster
automatic Champion rollback
automatic strategy rollback
automatic historical exchange reconstruction beyond provider capabilities
zero-RPO guarantee
zero-RTO guarantee
```

---

# 6. Recovery Objectives

正式：

```text
RecoveryObjectiveProfile
├── profileId
├── environment
├── maxAcceptableDataLossDuration
├── targetRestoreDuration
├── backupFrequencyPolicy
├── walArchivalRequired
├── restoreDrillFrequency
├── minimumRetainedRestorePoints
├── maximumBackupAge
├── profileVersion
└── profileHash
```

---

# 7. RPO

`maxAcceptableDataLossDuration` 对应：

```text
Recovery Point Objective
```

---

# 8. RTO

`targetRestoreDuration` 对应：

```text
Recovery Time Objective
```

---

# 9. No Fake SLA

12C V1 不硬编码：

```text
RPO = 5 minutes
RTO = 30 minutes
```

生产部署必须显式配置实际目标。

---

# 10. Production Acceptance

生产上线前必须存在：

```text
non-null RecoveryObjectiveProfile
```

并通过 DR readiness 检查。

---

# 11. Backup Modes

正式：

```text
LOGICAL_SNAPSHOT
PHYSICAL_BASE_WAL
```

---

# 12. LOGICAL_SNAPSHOT

使用 PostgreSQL 官方逻辑工具语义：

```text
pg_dump / pg_restore
```

适合：

```text
development
test
small deployment
portable schema/data recovery
```

---

# 13. PHYSICAL_BASE_WAL

生产推荐：

```text
physical base backup
+ continuous WAL archive
+ point-in-time recovery
```

使用 PostgreSQL 官方能力。

---

# 14. No Custom Backup Format

QSP 不实现自己的：

```text
row export format
database serialization
```

---

# 15. BackupPolicy

```text
BackupPolicy
├── backupPolicyId
├── environment
├── backupMode
├── schedule
├── repositoryProfileRef
├── compressionPolicy
├── encryptionRequirement
├── retentionPolicy
├── validationPolicy
├── recoveryObjectiveProfileId
├── enabled
├── policyVersion
└── policyHash
```

---

# 16. Backup Schedule

可以由：

```text
OS scheduler
container scheduler
QSP bounded scheduler
```

触发。

V1 推荐：

```text
external cron/system scheduler
```

调用 QSP script/CLI。

---

# 17. Why External Scheduling Is Acceptable

Backup 必须在：

```text
main application unavailable
```

时仍可管理。

---

# 18. Backup Trigger Is Idempotent

同 logical schedule slot：

```text
at most one active BackupRun
```

---

# 19. BackupRun

```text
BackupRun
├── backupRunId
├── backupPolicyId
├── backupMode
├── status
├── requestedAt
├── startedAt nullable
├── completedAt nullable
├── databaseIdentity
├── PostgreSqlVersion
├── schemaVersion
├── applicationRevision
├── backupStartLsn nullable
├── backupEndLsn nullable
├── consistentAt
├── artifactRefs
├── manifestRef nullable
├── failureCode nullable
└── runHash
```

---

# 20. Backup Status

```text
REQUESTED
RUNNING
VALIDATING
COMPLETED
FAILED
CANCELLED
```

---

# 21. COMPLETED

只允许在：

```text
backup artifact written
manifest written
required checksums verified
validation policy passed
```

后。

---

# 22. No “Command Exit 0 = Backup Good”

工具成功退出：

```text
necessary
but not sufficient
```

---

# 23. Database Identity

至少：

```text
cluster/system identifier if available
database name
environment
```

避免把：

```text
test backup
```

误恢复到 production。

---

# 24. BackupManifest

备份自包含旁车文件：

```text
BackupManifest
├── manifestSchemaVersion
├── backupRunSemanticId
├── environment
├── backupMode
├── databaseIdentity
├── PostgreSqlVersion
├── databaseEncoding
├── schemaVersion
├── flywayVersionState
├── applicationRevision
├── runtimeCodeRevision
├── roleCatalogVersion nullable
├── roleCatalogHash nullable
├── backupStartedAt
├── backupCompletedAt
├── consistentAt
├── restorePoint
├── artifactEntries
├── walMetadata nullable
├── compression
├── encryptionMetadata
├── retentionClass
├── manifestHashAlgorithm
└── manifestHash
```

---

# 25. Manifest Must Be Outside Primary DB

至少与 artifact 一起保存在：

```text
BackupRepository
```

---

# 26. Why

如果 PostgreSQL 丢失：

```text
database backup catalog inside PostgreSQL
```

不能成为唯一恢复目录。

---

# 27. Database Backup Catalog

QSP DB 中可额外保存：

```text
BackupRun metadata
```

用于 UI/审计。

但不是离线恢复唯一来源。

---

# 28. Artifact Entry

```text
BackupArtifactEntry
├── artifactType
├── artifactName
├── relativePath
├── sizeBytes
├── checksumAlgorithm
├── checksum
├── encrypted
├── storageClass nullable
└── artifactHash
```

---

# 29. Artifact Type

至少：

```text
LOGICAL_DUMP
PHYSICAL_BASE
WAL_SEGMENT
MANIFEST
VALIDATION_REPORT
```

---

# 30. Checksum

V1：

```text
SHA-256
```

---

# 31. Checksum Is Integrity, Not Authenticity

必须明确：

```text
checksum
```

不能防止拥有仓库写权限的攻击者同时篡改：

```text
artifact + checksum
```

---

# 32. Repository Protection

生产依赖：

```text
access control
immutability/versioning where available
encryption at rest
separate credentials
```

---

# 33. Future Manifest Signing

数字签名/独立 KMS 验证：

```text
deferred
```

---

# 34. BackupRepository

接口建议：

```java
public interface BackupRepository {
    BackupRepositoryType type();
    BackupArtifactHandle write(...);
    BackupArtifactHandle read(...);
    List<BackupManifestRef> listManifests(...);
    void delete(...);
}
```

---

# 35. Repository Type

V1：

```text
LOCAL_FILESYSTEM
EXTERNAL_OBJECT_STORE
```

---

# 36. LOCAL_FILESYSTEM

适合：

```text
dev/test
local drill
```

---

# 37. Production Repository

推荐：

```text
EXTERNAL_OBJECT_STORE
```

或等价独立存储。

12C 不绑定云厂商。

---

# 38. No Primary DB Disk Only

生产 backup 不能只存在：

```text
same database host / same volume
```

---

# 39. Repository Profile

```text
BackupRepositoryProfile
├── repositoryProfileId
├── type
├── environment
├── logicalLocation
├── encryptionMode
├── immutabilityMode
├── retentionCapability
└── profileHash
```

---

# 40. Repository Credential

沿用 12B：

```text
CredentialProfileRef / SecretRef
```

不写 backup manifest。

---

# 41. Backup Contains Sensitive Data

虽然没有 Secret，

仍包含：

```text
orders
fills
positions
audit actors
research history
strategy definitions
possibly PII metadata
```

必须受保护。

---

# 42. Encryption At Rest

生产 BackupPolicy：

```text
encryptionRequirement = REQUIRED
```

---

# 43. Encryption Implementation

可以由：

```text
repository server-side encryption
encrypted storage volume
external object-store encryption
```

满足。

---

# 44. No Fake App Encryption

如果 QSP 没实现 application-level encryption：

不要在 manifest 声称：

```text
APP_ENCRYPTED
```

---

# 45. Encryption Metadata

只保存：

```text
mode
provider
key reference identifier if safe
```

不保存 key。

---

# 46. Secret Boundary

Database backup 包含：

```text
SecretRef
CredentialProfile metadata
```

不包含：

```text
secret plaintext
```

---

# 47. External Secrets Backed Up Separately

Secret store 的 DR：

```text
outside QSP database backup
```

属于部署/SecretProvider责任。

---

# 48. Recovery Dependency Manifest

DR 文档必须列出：

```text
database backup
application release artifact
runtime revision
external secret availability
OIDC availability
exchange credential availability
backup repository access
```

---

# 49. Application Release Is Not In DB Backup

恢复某旧 DB：

```text
must know compatible QSP release
```

---

# 50. Runtime Code Revision

manifest 保存：

```text
runtimeCodeRevision / applicationRevision
```

用于恢复兼容性判断。

---

# 51. Flyway State

manifest 保存：

```text
schema version / applied migration state
```

---

# 52. Backup Consistency

LOGICAL_SNAPSHOT 必须使用：

```text
transactionally consistent PostgreSQL snapshot semantics
```

---

# 53. No Table-By-Table Independent Dump

禁止：

```text
dump order
then later dump fills
then later dump positions
without consistent snapshot
```

---

# 54. Physical Backup

必须符合 PostgreSQL 官方：

```text
base backup consistency
WAL requirements
```

---

# 55. WAL Archive

当：

```text
walArchivalRequired=true
```

必须可验证：

```text
continuous archive coverage
```

---

# 56. WAL Gap

任何所需 WAL 缺失：

```text
PITR target unavailable
```

不能伪造恢复点。

---

# 57. RestorePoint

统一：

```text
RestorePoint
├── type
├── targetTime nullable
├── targetLsn nullable
├── backupConsistentAt
└── restorePointHash
```

---

# 58. Restore Point Type

```text
BACKUP_END
POINT_IN_TIME
```

---

# 59. Point-In-Time Boundary

PITR 必须明确：

```text
target timestamp / LSN
```

---

# 60. Timezone

恢复时间：

```text
UTC
```

使用：

```text
Instant
```

---

# 61. Backup Validation Policy

```text
BackupValidationPolicy
├── verifyChecksums
├── verifyManifest
├── verifyArtifactReadable
├── verifyPostgresBackup
├── requireRestoreDrillWithin
├── validationVersion
└── policyHash
```

---

# 62. Logical Validation

至少：

```text
artifact checksum
manifest checksum
archive/list validation
```

---

# 63. Physical Validation

使用 PostgreSQL 官方验证能力，例如：

```text
pg_verifybackup
```

如适用。

---

# 64. Restore Validation Is Stronger

真正证明 backup 可恢复：

```text
restore drill
```

比仅 checksum 更强。

---

# 65. BackupValidationResult

```text
BackupValidationResult
├── backupRunId
├── checks
├── status
├── validatedAt
├── toolVersions
├── reportRef
└── validationHash
```

---

# 66. Validation Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 67. INDETERMINATE

例如：

```text
external repository temporarily unavailable
restore drill overdue but artifact checksum valid
```

---

# 68. Production Backup Readiness

生产 readiness 不能只看：

```text
last backup exists
```

至少看：

```text
age
validation
repository
PITR coverage if required
drill recency
```

---

# 69. Backup Retention Policy

```text
BackupRetentionPolicy
├── retentionPolicyId
├── minimumRestorePointCount
├── maximumAge
├── dailyRetention nullable
├── weeklyRetention nullable
├── monthlyRetention nullable
├── legalHoldSupported
├── deletionGracePeriod
├── policyVersion
└── policyHash
```

---

# 70. No Hardcoded Retention

生产环境必须显式配置。

---

# 71. Backup Pruning

只能删除：

```text
retention policy明确判定可删除
```

的 artifact。

---

# 72. Prune Is Destructive

必须：

```text
human/system authorized
auditable
```

---

# 73. Protected Restore Points

以下不能自动 prune：

```text
active incident restore point
legal hold
pending drill reference
explicit protected backup
```

---

# 74. Backup Delete Permission

补充 12A：

```text
BACKUP_READ
BACKUP_TRIGGER
BACKUP_DELETE
RESTORE_PLAN_CREATE
RESTORE_EXECUTE
RESTORE_VERIFY
DR_CUTOVER_APPROVE
DR_DRILL_EXECUTE
```

---

# 75. Human-Only

至少：

```text
BACKUP_DELETE
RESTORE_EXECUTE
DR_CUTOVER_APPROVE
```

必须 HUMAN。

---

# 76. Automation Backup

`BACKUP_TRIGGER`：

可允许 SYSTEM scheduler。

---

# 77. Automation Restore

V1：

```text
AUTOMATION / AI_SESSION
cannot execute production restore
```

---

# 78. AI Boundary

AI Research 无：

```text
backup repository read
restore
backup delete
```

工具。

---

# 79. Offline CLI

DR 必须提供：

```text
scripts/qsp-backup
scripts/qsp-restore
scripts/qsp-dr-verify
```

或等价可执行 CLI。

---

# 80. Why CLI

灾难时可能：

```text
QSP API unavailable
frontend unavailable
primary DB unavailable
```

---

# 81. CLI Safety

CLI 仍需要：

```text
explicit environment
explicit backup/restore point
confirmation flags
safe path validation
credential injection
audit output
```

---

# 82. No Secret On Command Line

避免：

```text
--db-password=...
```

因为 shell history/process list。

---

# 83. CLI Secret Input

通过：

```text
environment/file/SecretProvider compatible mechanism
```

---

# 84. Restore Request

在线管理层：

```text
RestoreRequest
├── restoreRequestId
├── environment
├── backupManifestRef
├── restorePoint
├── targetProfile
├── reason
├── requestedByActorSnapshotId
├── status
├── createdAt
└── requestHash
```

---

# 85. Restore Request Status

```text
DRAFT
VALIDATING
READY
EXECUTING
VERIFYING
AWAITING_CUTOVER
COMPLETED
FAILED
CANCELLED
```

---

# 86. Restore Plan

冻结：

```text
RestorePlan
├── restorePlanId
├── restoreRequestId
├── manifestHash
├── sourceEnvironment
├── targetEnvironment
├── restorePoint
├── targetDatabaseProfile
├── expectedApplicationRevision
├── expectedSchemaVersion
├── recoveryModePolicy
├── reconciliationPolicy
├── verificationPlan
├── cutoverPolicy
├── planVersion
└── planHash
```

---

# 87. Restore Plan Immutable

进入 READY 后：

```text
immutable
```

---

# 88. Production Restore Requires Exact Source

必须绑定：

```text
exact manifestHash
exact restorePoint
```

---

# 89. No “Restore Latest”

生产执行命令不得模糊：

```text
restore latest
```

必须先解析并冻结 exact manifest。

---

# 90. Restore Target

默认：

```text
isolated target database
```

---

# 91. No In-Place Destructive Restore Default

生产：

```text
do not overwrite current database in place
```

作为默认流程。

---

# 92. Why

保留：

```text
failed current state
for forensics/reconciliation
```

并降低误恢复风险。

---

# 93. RestoreMode

```text
ISOLATED_VERIFY
DISASTER_RECOVERY
DRILL
```

---

# 94. ISOLATED_VERIFY

只验证：

```text
artifact + DB restore + schema/data
```

不准备 production cutover。

---

# 95. DISASTER_RECOVERY

实际灾难恢复流程。

---

# 96. DRILL

周期性演练。

必须：

```text
no production cutover
no exchange side effects
```

---

# 97. RestoreRun

```text
RestoreRun
├── restoreRunId
├── restorePlanId
├── mode
├── status
├── startedAt
├── completedAt nullable
├── targetDatabaseIdentity
├── restoredSchemaVersion nullable
├── restoredAtPoint nullable
├── verificationResultRef nullable
├── recoveryEvidenceRef nullable
├── failureCode nullable
└── runHash
```

---

# 98. RestoreRun Status

```text
PREPARING
RESTORING
DATABASE_RESTORED
VERIFYING
RECOVERY_MODE
RECONCILING
READY_FOR_CUTOVER
CUTOVER_PENDING
COMPLETED
FAILED
CANCELLED
```

---

# 99. DATABASE_RESTORED

仅说明：

```text
PostgreSQL restore completed
```

不说明 business consistency。

---

# 100. Restore Artifact Verification

执行前必须：

```text
manifest parse
manifest hash verify
artifact checksum verify
repository/environment check
encryption requirement check
PostgreSQL version compatibility check
```

---

# 101. Environment Mismatch

例如：

```text
TEST backup → PROD
```

默认：

```text
DENY
```

---

# 102. Cross-Environment Restore

只允许：

```text
DRILL / explicit test restore
```

并强制：

```text
production side effects unavailable
```

---

# 103. Database Version Compatibility

恢复前验证：

```text
PostgreSQL major version
backup mode compatibility
```

---

# 104. Logical Backup Compatibility

可以允许目标 PG 兼容版本，

但必须由：

```text
RestoreCompatibilityPolicy
```

明确。

---

# 105. Physical Backup Compatibility

必须遵循 PostgreSQL 物理恢复规则。

不能假定：

```text
any major version
```

都可直接恢复。

---

# 106. Application Revision Compatibility

恢复 DB 后首先运行：

```text
schema compatibility check
```

---

# 107. Flyway In Recovery Verify Mode

默认：

```text
validate
do not automatically migrate
```

---

# 108. Why

验证阶段应先确认：

```text
what was restored
```

而不是立即改变它。

---

# 109. Planned Forward Migration

如果 cutover 要使用较新 QSP release：

必须：

```text
explicit RestorePlan step
```

执行 Flyway migration。

---

# 110. No Flyway Repair Automatic

禁止：

```text
automatic flyway repair
```

掩盖恢复问题。

---

# 111. Schema Too New

旧应用无法读取：

```text
fail compatibility check
```

---

# 112. Schema Too Old

新应用需要 migration：

```text
explicit migration plan
```

---

# 113. Recovery Application Mode

新增运行模式：

```text
RECOVERY_MODE
```

---

# 114. RECOVERY_MODE Properties

必须：

```text
LiveTradingEnabled = false
ProductionSideEffectGuard = DISARMED
new Live BUY = blocked
new Live order submission = blocked
research autonomous execution = disabled by default
Promotion execution = blocked
risk-policy activation = blocked
credential mutation = blocked unless DR admin flow explicitly allows
```

---

# 115. Recovery Mode Reads

允许：

```text
queries
verification
reconciliation
market recovery
account/order/fill import
portfolio consistency calculations
```

---

# 116. Recovery Mode Exchange Access

允许：

```text
read-only exchange reconciliation calls
```

---

# 117. No Exchange Trading Side Effects

RECOVERY_MODE：

```text
no new order
no cancel
```

默认。

---

# 118. Emergency External Order Handling

如果 Exchange 上存在危险 open order：

取消它属于：

```text
operational incident response
```

不能由 Restore 自动流程盲目执行。

如未来支持：

```text
separate HUMAN emergency control
```

---

# 119. Redis Restore

正式：

```text
do not restore Redis dump as authoritative state
```

---

# 120. Redis Recovery

流程：

```text
clear/recreate
→ rebuild from PostgreSQL / Market state
```

---

# 121. Why

Redis 只保存：

```text
rebuildable cache/runtime
```

---

# 122. No Redis Snapshot Dependency

生产 DR success 不依赖：

```text
Redis RDB/AOF backup
```

---

# 123. Optional Redis Operational Backup

可用于加速，

但不能跳过：

```text
authoritative rebuild validation
```

---

# 124. Market Recovery After Restore

恢复后：

```text
Market module status != READY
```

直到完成：

```text
gap detection
REST backfill
revision consistency
closed-Kline validation
```

---

# 125. Kline Recovery

沿用 03E：

```text
RECOVERING / BACKFILLING / RECONCILING
```

---

# 126. No Live BUY While Market Recovering

保持既有规则。

---

# 127. Strategy Signal State

Live Signal State 可能回滚到 Restore Point。

恢复后：

```text
must rebuild / reconcile from accepted closed Klines
```

---

# 128. No Historical Edge As Fresh Trigger

沿用 04C：

```text
replayed recovery edge
≠ fresh Live trigger
```

---

# 129. Why

防止恢复期间：

```text
replay GREEN edge
→ create duplicate BUY
```

---

# 130. Exchange Reality Problem

这是 12C 的核心。

如果恢复到：

```text
T_restore
```

Exchange 可能已经存在：

```text
orders submitted after T_restore
fills after T_restore
cancellations after T_restore
balance changes after T_restore
fees after T_restore
```

数据库可能完全不知道。

---

# 131. Therefore

数据库恢复后：

```text
must not resume execution from restored local state
```

---

# 132. Reconciliation Window

至少从：

```text
restorePoint - configuredSafetyLookback
```

开始查询 Exchange。

---

# 133. Why Lookback

处理：

```text
clock skew
delayed exchange events
orders near restore boundary
```

---

# 134. Reconciliation End

直到：

```text
current exchange reconciliation snapshot time
```

---

# 135. Exchange Reconciliation Inputs

至少：

```text
account balances
open orders
recent/all relevant orders
fills/trades
fees where available
exchange timestamps
clientOrderIds
exchangeOrderIds
```

---

# 136. Exchange API Limits

若 Exchange 不能一次返回全部历史：

```text
paginate
bounded retry
persist reconciliation cursor
```

---

# 137. Post-Restore Reconciliation Session

```text
PostRestoreReconciliationSession
├── sessionId
├── restoreRunId
├── exchangeAccountRef
├── restorePoint
├── lookbackStart
├── reconciliationAsOf
├── status
├── cursorState
├── discoveredOrders
├── discoveredFills
├── discrepancyCount
├── completedAt nullable
└── sessionHash
```

---

# 138. Reconciliation Status

```text
CREATED
FETCHING
MATCHING
APPLYING_FACTS
VERIFYING
COMPLETED
FAILED
INDETERMINATE
```

---

# 139. Exchange Facts Are Authoritative

对真实：

```text
order status
fill
fee
balance
```

Exchange 可验证事实优先。

---

# 140. Local Strategy Decision Is Still Historical Fact

Exchange reconciliation 不修改：

```text
past StrategyDecision
```

---

# 141. Missing Local Order

如果 Exchange 有：

```text
clientOrderId/order
```

而 restored DB 无本地 Order：

必须：

```text
import/reconstruct external execution fact
```

并标：

```text
POST_RESTORE_DISCOVERED
```

---

# 142. No Invented StrategyDecision

如果本地 decision 已因 PITR 丢失：

不能伪造：

```text
StrategyDecision
```

解释订单来源。

---

# 143. Recovery Provenance

重建 Order/Fill 必须标明：

```text
recoverySource = EXCHANGE_RECONCILIATION
```

---

# 144. Orphan Exchange Order

定义：

```text
exchange order exists
local causal chain missing
```

必须显式：

```text
ORPHAN_EXTERNAL_ORDER
```

---

# 145. Orphan Handling

不能自动：

```text
associate to arbitrary Position
```

---

# 146. Known ClientOrderId

如果 clientOrderId 可映射：

```text
reconstruct known intent lineage where safe
```

---

# 147. Unknown ClientOrderId

保留：

```text
unresolved external fact
```

导致 reconciliation：

```text
INDETERMINATE
```

直到人工/规则解决。

---

# 148. Fill Import

Exchange Fill 是 immutable fact。

必须按 05D：

```text
idempotent
fees preserved
executedAt exchange fact
```

---

# 149. Duplicate Fill

按 exchange trade identity：

```text
idempotent
```

---

# 150. Order Status Regression

沿用 05D：

```text
FILLED cannot regress
```

---

# 151. Restored UNKNOWN Order

不得：

```text
blindly retry submit
```

必须先 query Exchange。

---

# 152. Restored SUBMITTING Order

同样：

```text
reconcile by stable clientOrderId
```

---

# 153. Restored SUBMITTED Order

必须获取：

```text
latest exchange status/fills
```

---

# 154. Restored PARTIALLY_FILLED

必须：

```text
fetch subsequent fills/cancel/status
```

---

# 155. Restored CANCEL_PENDING

必须：

```text
query actual exchange state
```

---

# 156. No Blind Resubmission

任何网络不确定状态：

```text
UNKNOWN
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
CANCEL_PENDING
```

不得直接创建新 clientOrderId 重试。

---

# 157. Client Order Identity Across Restore

生产 `clientOrderId` 生成必须：

```text
collision-resistant across database restore
```

---

# 158. Forbidden Generator

禁止只使用：

```text
rollback-able DB sequence
```

生成 Exchange clientOrderId。

---

# 159. Recommended Generator

使用：

```text
stable semantic prefix
+ collision-resistant unique component
```

例如 UUID/ULID 类方案，

并保留 Exchange 长度限制。

---

# 160. Existing Idempotency

如果恢复 point 后的 ExecutionRequest 行丢失：

Exchange reconciliation必须先完成，

然后才能恢复 execution。

---

# 161. No New Live Orders Before Reconciliation

正式硬规则：

```text
PostRestoreExecutionBarrier = ACTIVE
```

---

# 162. PostRestoreExecutionBarrier

```text
ACTIVE
RECONCILING
VERIFIED
RELEASED
```

---

# 163. Barrier Default

Restore 后：

```text
ACTIVE
```

---

# 164. VERIFIED

表示：

```text
required exchange/local checks passed
```

---

# 165. RELEASED

只能在：

```text
DR cutover complete
normal production readiness chain begins
```

时。

---

# 166. Barrier Does Not Enable Live

`RELEASED`：

```text
≠ LiveTradingEnabled
```

---

# 167. Position Reconciliation

Exchange Fill 导入后：

```text
recompute/reconcile Position state
```

---

# 168. Position Source

Position 仍是：

```text
QSP logical position
```

不是 Exchange BTC balance。

---

# 169. Missing Position Lineage

若真实 BUY Fill 存在但对应 Position/Intent 已丢失：

建立：

```text
RecoveryPositionResolution
```

---

# 170. No Silent Position Fabrication

必须保存：

```text
why created
which exchange facts
which local lineage existed/missing
```

---

# 171. Position Binding

如果可确认 originating StrategyVersion：

继续绑定原版本。

---

# 172. Unknown Origin

如果无法证明：

不能随便绑定当前 Champion。

---

# 173. Recovery-Owned Position

V1 可定义：

```text
RECOVERY_UNRESOLVED
```

作为恢复异常状态，

不得开新交易，

直到 Human/规则 resolution。

---

# 174. Do Not Rewrite Existing Position States Silently

所有修复：

```text
RecoveryAdjustment / ReconciliationFact
```

可审计。

---

# 175. Portfolio Reconciliation

完成 Fill/Position reconciliation 后：

重新计算：

```text
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
activePositionCount
```

---

# 176. Exchange Balance vs Portfolio

继续保持：

```text
Exchange Balance
≠ QSP Portfolio
```

---

# 177. Balance Difference

必须解释：

```text
open order reservation
fees
external manual activity
untracked asset movement
recovery discrepancy
```

---

# 178. External Manual Trading

若 Exchange 在 QSP 外发生操作：

```text
must be detected
```

不能自动假装是 QSP Strategy trade。

---

# 179. External Activity Classification

建议：

```text
QSP_KNOWN
QSP_RECOVERED
EXTERNAL_MANUAL
UNRESOLVED
```

---

# 180. External Manual Activity

可能导致：

```text
reconciliation INDETERMINATE
```

并阻止 Live。

---

# 181. PnL Rebuild

权威：

```text
Fill + Fee
```

沿用 05F。

---

# 182. No PnL From Backup Assumption Alone

恢复后发现新 Fill：

```text
PnL must be recomputed
```

---

# 183. Highest Price / Trailing State

Position 的：

```text
highestPrice
highestProfitRate
```

如果恢复点后市场已经走过一段时间，

不能仅看当前价。

---

# 184. Rebuild Trailing State

需要按：

```text
accepted closed Klines after restore point
```

顺序恢复相应 Position runtime state。

---

# 185. No Future-Look-Ahead

仍按事件时间顺序 rebuild。

---

# 186. Exit Trigger During Recovery

历史恢复期间检测到：

```text
trailing/signal sell condition
```

不能作为新实时交易 trigger自动执行。

---

# 187. Recovery Observation

标记：

```text
RECOVERY_REPLAY
```

用于状态重建。

---

# 188. Live Decision Baseline

恢复完成后从：

```text
current consistent market state
```

建立新的 Live baseline。

---

# 189. No Historical BUY Edge

再次强调：

```text
recovery replay
→ no fresh BUY trigger
```

---

# 190. Open Orders At Cutover

如果 Exchange 仍有 QSP open orders：

必须明确策略：

```text
fully reconciled and tracked
```

否则不能 READY_FOR_CUTOVER。

---

# 191. Unknown Open Order

阻止 cutover。

---

# 192. Account Readiness

恢复后 Account：

```text
not READY
```

直到 reconciliation完成。

---

# 193. Market Readiness

同理。

---

# 194. Trading Readiness

必须：

```text
Market READY
Account READY
Reconciliation complete
PostRestoreExecutionBarrier released
```

然后才进入普通 Live eligibility。

---

# 195. StrategyVersion Integrity

恢复后验证：

```text
definitionHash
configHash
immutable version records
```

---

# 196. Champion Integrity

最多只能：

```text
one Champion per Strategy
```

数据库约束必须仍有效。

---

# 197. Open Position Strategy Binding

所有 open Position 的：

```text
strategyVersionId
```

必须存在。

---

# 198. Retired Version Exit Capability

恢复后仍保持：

```text
RETIRED may manage existing exits
cannot open new
```

---

# 199. Promotion State

Restore 可能回滚：

```text
recent PromotionRecord
```

而现实系统曾经短暂使用新 Champion。

这必须检测。

---

# 200. Champion vs Exchange Reality

Exchange 本身不知道 Champion。

需要从：

```text
orders/clientOrderId/position lineage/audit if recoverable
```

分析恢复窗口。

---

# 201. No Auto Champion Reconstruction From Exchange

如果 Promotion metadata丢失：

```text
do not infer Champion solely from trades
```

---

# 202. Governance Recovery

缺失 Promotion/Approval records：

```text
governance inconsistency
```

必须 Human review。

---

# 203. No Automatic Re-Promotion

恢复后：

```text
do not automatically restore “what we think Champion was”
```

若 DB snapshot本身明确有 Champion，则保留。

恢复点后 Promotion 需通过 audit/DR resolution另行处理。

---

# 204. Audit Recovery

Backup 应包含：

```text
SecurityAuditEvent
AuditActorSnapshot
PromotionRecord
domain audits
Research audits
```

---

# 205. Append-Only Semantics After Restore

Restore 不应：

```text
merge by overwriting old immutable audit row
```

---

# 206. Post-Restore Audit

所有 reconciliation adjustment：

```text
new append-only recovery records
```

---

# 207. Lost Audit Window

PITR 到过去意味着：

```text
DB-local audit after restore point may be absent
```

必须在 DR report 中明确：

```text
potential audit gap
```

---

# 208. External Log/Audit Sources

如果有外部集中日志：

可以作为：

```text
recovery evidence
```

但不能直接伪造 DB audit rows。

---

# 209. Recovery Verification Plan

```text
RecoveryVerificationPlan
├── databaseChecks
├── schemaChecks
├── hashChecks
├── marketChecks
├── exchangeChecks
├── orderFillChecks
├── positionChecks
├── portfolioChecks
├── governanceChecks
├── securityChecks
└── planHash
```

---

# 210. Database Checks

至少：

```text
PostgreSQL starts
schema readable
Flyway history consistent
required tables exist
constraints/indexes valid
```

---

# 211. Hash Checks

抽样/关键对象：

```text
StrategyVersion definitionHash
ConfigSnapshot hash
Backtest result fingerprint
Shadow execution hash
Promotion evidence hash
Audit snapshot hash
```

---

# 212. No Need Rehash Entire DB V1

避免：

```text
unbounded full-database semantic recomputation
```

但关键对象必须有 targeted checks。

---

# 213. Referential Checks

至少：

```text
Position → StrategyVersion
Fill → Order
Order → execution scope
PromotionRecord → target version
Research evidence refs
```

---

# 214. Financial Checks

至少：

```text
remainingQuantity bounds
capital accounting identity
cost-basis conservation
portfolio totals
no negative impossible reserved capital
```

---

# 215. Order Checks

至少：

```text
no terminal status regression
no duplicate exchange trade identity
no duplicate authoritative clientOrderId
```

---

# 216. Market Checks

至少：

```text
closed Kline uniqueness
interval continuity for active symbols
no unresolved revision conflict
```

---

# 217. Governance Checks

至少：

```text
one Champion per Strategy
Human-only approvals have HUMAN actor snapshots
credential metadata valid
role catalog compatibility
```

---

# 218. Recovery Verification Result

```text
RecoveryVerificationResult
├── restoreRunId
├── checks
├── status
├── criticalFailures
├── warnings
├── evidenceRefs
├── verifiedAt
└── verificationHash
```

---

# 219. Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 220. READY_FOR_CUTOVER

只允许：

```text
verification PASS
post-restore reconciliation required checks complete
no unresolved critical discrepancy
```

---

# 221. Warnings

可保留：

```text
non-critical research cache rebuild pending
```

但不能包含交易一致性关键问题。

---

# 222. Cutover

生产 cutover 是独立步骤。

---

# 223. Cutover Preconditions

至少：

```text
RestoreRun READY_FOR_CUTOVER
verification PASS
Market recovery acceptable
Exchange reconciliation COMPLETED
Account reconciliation COMPLETED
Order/Fill integrity PASS
Position/Portfolio integrity PASS
PostRestoreExecutionBarrier VERIFIED
required secrets available
application release compatible
security hardening PASS
```

---

# 224. Human Approval

必须：

```text
ActorType = HUMAN
permission = DR_CUTOVER_APPROVE
```

---

# 225. Approval Binding

绑定：

```text
restorePlanHash
manifestHash
restorePointHash
verificationHash
reconciliationHash
targetDatabaseIdentity
```

---

# 226. Stale Cutover Approval

任何绑定 hash变化：

```text
approval invalid
```

---

# 227. Cutover Does Not Enable Live

切换到恢复数据库后：

```text
LiveTradingEnabled = false
```

---

# 228. Production Guard

保持：

```text
DISARMED
```

除非普通生产流程明确重新 arm。

---

# 229. Normal Production Acceptance

DR cutover后应重新运行：

```text
relevant Production Acceptance / readiness checks
```

---

# 230. Live Re-Enable

必须另由正常：

```text
Human Live governance
```

完成。

---

# 231. No DR Shortcut

禁止：

```text
DR_CUTOVER_APPROVE
→ LIVE_ENABLE
```

自动联动。

---

# 232. DR Cutover Record

```text
DisasterRecoveryCutoverRecord
├── cutoverId
├── restoreRunId
├── sourceDatabaseIdentity
├── targetDatabaseIdentity
├── manifestHash
├── restorePointHash
├── verificationHash
├── reconciliationHash
├── approvalActorSnapshotId
├── cutoverAt
├── liveTradingStateAfterCutover
├── productionGuardStateAfterCutover
└── cutoverHash
```

---

# 233. Required Final States

必须：

```text
liveTradingStateAfterCutover = DISABLED
productionGuardStateAfterCutover = DISARMED
```

---

# 234. DR Drill

正式：

```text
DisasterRecoveryDrill
```

---

# 235. Drill Purpose

验证：

```text
backup discoverability
artifact integrity
restore tooling
schema compatibility
RTO measurement
verification checks
operator procedure
```

---

# 236. Drill Must Not

```text
touch production DB
change DNS/routing to production
enable Live
call exchange trading endpoints
modify Champion
modify RiskPolicy
```

---

# 237. Drill Exchange Reconciliation

可：

```text
use recorded/sandbox data
or skip production-side reconciliation
```

但报告必须标：

```text
which checks were simulated/not exercised
```

---

# 238. Drill Report

```text
DisasterRecoveryDrillReport
├── drillId
├── backupManifestHash
├── restoreMode
├── startedAt
├── completedAt
├── measuredRestoreDuration
├── objectiveProfileRef
├── checks
├── skippedChecks
├── result
├── findings
├── reportHash
└── immutable
```

---

# 239. Drill Result

```text
PASS
FAIL
PARTIAL
```

---

# 240. PARTIAL

例如：

```text
DB restore verified
but exchange reconciliation intentionally not exercised
```

---

# 241. Production DR Readiness

最近 drill：

```text
must satisfy BackupValidationPolicy
```

---

# 242. No Fake Drill PASS

如果关键 check没执行：

不能：

```text
PASS
```

应：

```text
PARTIAL
```

---

# 243. Backup Catalog Query

UI/API：

```text
list manifests
validation status
age
restore points
repository
encryption status
drill status
```

---

# 244. No Backup Artifact Download In Browser V1

备份包含敏感业务数据。

V1 不提供：

```text
Download Backup
```

普通 Web UI。

---

# 245. Offline Operator Access

通过受控：

```text
BackupRepository + CLI
```

---

# 246. Backup Restore UI

可管理：

```text
plans
status
verification
audit
```

但真正 large artifact transfer 不经过浏览器。

---

# 247. Frontend Pages

建议：

```text
System / Backups
System / Restore
System / Disaster Recovery
```

---

# 248. Backup Page

展示：

```text
policy
last successful backup
last validation
age
mode
repository type
encryption
PITR coverage
retention
```

---

# 249. Restore Page

展示：

```text
exact manifest
restore point
source environment
target
plan hash
status
verification
```

---

# 250. Reconciliation Page

展示：

```text
exchange session
orders discovered
fills discovered
orphans
unresolved discrepancies
market readiness
account readiness
```

---

# 251. Cutover UI

必须显示：

```text
Live will remain DISABLED
Production Guard will remain DISARMED
```

---

# 252. No “Restore And Resume Trading” Button

永久禁止。

---

# 253. Drill UI

展示：

```text
last drill
duration
PASS/FAIL/PARTIAL
skipped checks
findings
```

---

# 254. Backup Alerts

至少：

```text
backup overdue
backup failed
backup validation failed
PITR WAL gap
repository unavailable
encryption requirement not met
retention prune failed
restore drill overdue
```

---

# 255. Recovery Alerts

至少：

```text
restore failed
schema incompatibility
exchange reconciliation failed
orphan external order
unknown external fill lineage
portfolio inconsistency
market gap unresolved
governance inconsistency
cutover approval stale
```

---

# 256. Metrics

建议：

```text
qsp_backup_runs_total{mode,status}
qsp_backup_duration_seconds{mode}
qsp_backup_age_seconds{environment}
qsp_backup_validation_total{mode,status}
qsp_backup_artifact_bytes{type}
qsp_backup_repository_errors_total{type,reason}
qsp_wal_archive_lag_seconds
qsp_restore_runs_total{mode,status}
qsp_restore_duration_seconds{mode}
qsp_recovery_reconciliation_total{status}
qsp_recovery_discrepancies_total{type}
qsp_dr_drills_total{result}
qsp_dr_drill_duration_seconds
```

---

# 257. No High-Cardinality Tags

禁止：

```text
backupRunId
restoreRunId
manifestHash
orderId
fillId
principalId
```

---

# 258. Structured Logs

字段建议：

```text
backupMode
backupStatus
repositoryType
restoreMode
restoreStatus
restorePointType
environment
reconciliationStatus
discrepancyType
reasonCode
correlationId
```

---

# 259. No Secret Logging

沿用 12B。

---

# 260. Backup Logs

不得包含：

```text
DB password
repository credential
Secret values
full sensitive connection URL
```

---

# 261. Restore Reason Codes

至少：

```text
BACKUP_POLICY_INVALID
BACKUP_ALREADY_RUNNING
BACKUP_TOOL_FAILED
BACKUP_ARTIFACT_WRITE_FAILED
BACKUP_MANIFEST_INVALID
BACKUP_CHECKSUM_MISMATCH
BACKUP_VALIDATION_FAILED
BACKUP_REPOSITORY_UNAVAILABLE
BACKUP_ENCRYPTION_REQUIRED
BACKUP_RETENTION_PROTECTED
WAL_ARCHIVE_GAP
RESTORE_MANIFEST_NOT_FOUND
RESTORE_MANIFEST_HASH_MISMATCH
RESTORE_ARTIFACT_CHECKSUM_MISMATCH
RESTORE_ENVIRONMENT_MISMATCH
RESTORE_POSTGRES_VERSION_INCOMPATIBLE
RESTORE_SCHEMA_INCOMPATIBLE
RESTORE_APPLICATION_REVISION_INCOMPATIBLE
RESTORE_TOOL_FAILED
RESTORE_DATABASE_START_FAILED
RESTORE_VERIFICATION_FAILED
RECOVERY_MARKET_NOT_READY
RECOVERY_ACCOUNT_NOT_READY
RECOVERY_EXCHANGE_RECONCILIATION_FAILED
RECOVERY_ORPHAN_EXTERNAL_ORDER
RECOVERY_UNRESOLVED_EXTERNAL_FILL
RECOVERY_ORDER_STATE_INCONSISTENT
RECOVERY_POSITION_INCONSISTENT
RECOVERY_PORTFOLIO_INCONSISTENT
RECOVERY_GOVERNANCE_INCONSISTENT
RECOVERY_AUDIT_GAP_DETECTED
DR_CUTOVER_NOT_READY
DR_CUTOVER_APPROVAL_REQUIRED
DR_CUTOVER_APPROVAL_STALE
DR_DRILL_PARTIAL
```

---

# 262. Persistence Tables

建议：

```text
backup_policy
backup_run
backup_validation_result
backup_catalog_entry
recovery_objective_profile
backup_retention_policy
restore_request
restore_plan
restore_run
post_restore_reconciliation_session
recovery_discrepancy
recovery_verification_result
dr_cutover_record
dr_drill
dr_drill_report
dr_audit_record
```

---

# 263. No Artifact Bytes In PostgreSQL

不要把大型：

```text
dump/base backup/WAL
```

存成 DB BLOB。

---

# 264. Backup Manifest In Repository

DB 可存：

```text
manifest ref/hash
```

---

# 265. Recovery Discrepancy

```text
RecoveryDiscrepancy
├── discrepancyId
├── restoreRunId
├── type
├── severity
├── subjectRef
├── localFactRef nullable
├── externalFactRef nullable
├── status
├── resolutionRef nullable
├── detectedAt
└── discrepancyHash
```

---

# 266. Severity

```text
INFO
WARNING
CRITICAL
```

---

# 267. Critical Discrepancy

例如：

```text
unresolved live open order
missing fill affecting Position
portfolio capital mismatch
unknown Champion/governance state
```

阻止 cutover。

---

# 268. Discrepancy Status

```text
OPEN
RESOLVED
ACCEPTED_WITH_JUSTIFICATION
```

---

# 269. Accepted With Justification

只允许：

```text
non-critical
```

默认。

---

# 270. No Accept Critical Shortcut

V1 不允许点击：

```text
ignore critical discrepancy
```

然后 cutover。

---

# 271. DR Audit

定义：

```text
DisasterRecoveryAuditRecord
```

---

# 272. Audit Actions

至少：

```text
BACKUP_TRIGGERED
BACKUP_COMPLETED
BACKUP_FAILED
BACKUP_VALIDATED
BACKUP_PRUNED
RESTORE_REQUEST_CREATED
RESTORE_PLAN_READY
RESTORE_STARTED
DATABASE_RESTORED
RECOVERY_MODE_STARTED
EXCHANGE_RECONCILIATION_STARTED
EXCHANGE_RECONCILIATION_COMPLETED
RECOVERY_DISCREPANCY_DETECTED
RECOVERY_DISCREPANCY_RESOLVED
RECOVERY_VERIFIED
CUTOVER_APPROVAL_REQUESTED
CUTOVER_APPROVED
CUTOVER_COMPLETED
DRILL_STARTED
DRILL_COMPLETED
```

---

# 273. Audit Actor

引用 12A：

```text
AuditActorSnapshot
```

---

# 274. SYSTEM Backup Actor

Scheduled backup：

```text
SYSTEM_BACKUP_SCHEDULER
```

---

# 275. SYSTEM Recovery Worker

例如：

```text
SYSTEM_DR_RECOVERY
```

但生产：

```text
RESTORE_EXECUTE
```

仍要求 Human initiation/authorization。

---

# 276. Human Cutover

永远：

```text
HUMAN
```

---

# 277. API

建议：

```text
GetRecoveryObjectiveProfileQuery
GetBackupPolicyQuery
ListBackupRunsQuery
GetBackupRunQuery
TriggerBackupCommand
ValidateBackupCommand
ListBackupManifestsQuery

CreateRestoreRequestCommand
ValidateRestorePlanCommand
StartRestoreCommand
GetRestoreRunQuery
StartPostRestoreReconciliationCommand
GetPostRestoreReconciliationQuery
RunRecoveryVerificationCommand

RequestDrCutoverApprovalCommand
ApproveDrCutoverCommand
ExecuteDrCutoverCommand

StartDrDrillCommand
GetDrDrillReportQuery
ListDrDrillsQuery
```

---

# 278. No Browser `UploadDatabaseBackup`

V1 不支持通过 Web：

```text
upload arbitrary database dump
```

---

# 279. Why

降低：

```text
large-file
malware
path
resource
operator-error
```

风险。

---

# 280. CLI Commands

示意：

```text
scripts/qsp-backup create --policy <id>
scripts/qsp-backup verify --manifest <ref>

scripts/qsp-restore plan --manifest <ref> --target <profile>
scripts/qsp-restore execute --plan <file/ref>
scripts/qsp-dr-verify --restore-run <id/ref>
```

实际 CLI 参数可调整。

---

# 281. CLI Must Print Safe Summary

只打印：

```text
manifest hash prefix
environment
restore point
target
status
```

无 secrets。

---

# 282. Confirmation

Production destructive/cutover step：

```text
explicit --confirm-production-restore
```

可作为 CLI UX。

但真正授权仍由：

```text
actor/credential/governance procedure
```

---

# 283. Offline Audit Artifact

当 primary DB不可用时，

CLI 应生成：

```text
signed? no
hash-chained? optional
safe local DR operation record
```

V1 至少：

```text
JSON operation report + SHA-256
```

待 restored DB可用后导入/附加引用。

---

# 284. No False Cryptographic Authenticity

SHA-256 report：

```text
integrity helper
```

不是身份签名。

---

# 285. Offline Operation Report

```text
OfflineDrOperationReport
├── operationType
├── operatorRef
├── manifestHash
├── restorePlanHash
├── target
├── startedAt
├── completedAt
├── result
├── toolVersions
├── reportHash
└── safeDetails
```

---

# 286. Operator Identity Offline

可使用：

```text
OS/deployment operator identity metadata
```

但不得伪装成 12A online HUMAN Principal。

恢复后审计应区分：

```text
OFFLINE_OPERATOR
```

证据类型。

---

# 287. No Fake Human Principal

离线脚本无法验证 OIDC 时：

不能写：

```text
principalAccountId = Alice
```

除非有正式离线认证机制。

---

# 288. Restore Test Environment

DR drill使用：

```text
isolated DB
separate Redis
no production exchange side effects
```

---

# 289. Test Credential Policy

不应把 production exchange secret挂载给 drill。

---

# 290. Read-Only Exchange Drill

如确实需要验证 production account read：

必须：

```text
separate explicit read-only credential
```

不是交易 credential。

---

# 291. Backup Data Volume

Market Kline可能很大。

Backup implementation必须：

```text
streaming
compression
no whole DB in memory
```

---

# 292. Restore Streaming

同理。

---

# 293. WAL Retention

必须与：

```text
RPO + repository availability
```

匹配。

---

# 294. Disk Pressure

WAL archive失败时：

```text
alert
```

防止数据库磁盘被未归档 WAL拖满。

---

# 295. Backup Concurrency

同 DB：

```text
bounded
```

默认最多一个 heavy backup run。

---

# 296. Backup Impact

备份不能抢占 Live critical resource。

需要：

```text
IO/resource monitoring
timeouts
scheduler policy
```

---

# 297. Backup Failure

不得自动影响：

```text
current Live orders
```

但应触发：

```text
production readiness/ops alert
```

---

# 298. Prolonged Backup Failure

是否禁止继续 Live：

属于未来 operational policy。

12C V1 不自动 Kill Live。

---

# 299. DR Readiness Status

可定义：

```text
UNKNOWN
READY
DEGRADED
NOT_READY
```

---

# 300. NOT_READY

例如：

```text
no valid backup within RPO
WAL gap
restore drill overdue per strict policy
repository unreachable prolonged
```

---

# 301. DR Readiness Is Operational Evidence

不自动：

```text
disable Live
```

除非未来 Production Acceptance policy明确集成。

---

# 302. Startup

普通 app startup 不应：

```text
require backup repository online
```

才能运行 Live core。

---

# 303. Why

Backup storage outage：

```text
must not crash trading process
```

但必须告警。

---

# 304. DR Repository Credential

使用 12B：

```text
SecretProvider
```

---

# 305. Repository Secret Not In Manifest

---

# 306. Repository URL

受：

```text
SSRF/URL policy
```

---

# 307. Local Repository Path

受：

```text
path allowlist
traversal protection
```

---

# 308. Manifest Canonicalization

生成：

```text
canonical JSON
```

再 SHA-256。

---

# 309. Decimal/Time Encoding

manifest：

```text
UTC ISO-8601
stable field ordering
no locale formatting
```

---

# 310. Tool Versions

记录：

```text
pg_dump
pg_restore
pg_basebackup
pg_verifybackup
PostgreSQL server
QSP CLI
```

---

# 311. Why

帮助解释：

```text
compatibility / validation difference
```

---

# 312. Backup Immutable Reference

完成后：

```text
manifestHash
```

成为 restore identity。

---

# 313. Same Backup Revalidation

允许产生：

```text
new BackupValidationResult
```

不改原 manifest。

---

# 314. Backup Relocation

如果 artifact复制到新 repository：

内容 checksum可相同，

但：

```text
repository metadata
```

可新增 catalog entry。

---

# 315. Restore From Replica Copy

允许：

```text
same manifest/artifact checksums
```

---

# 316. No Backup Mutation In Place

已完成 artifact：

```text
do not modify
```

---

# 317. Retention Delete

是：

```text
deletion
```

不是修改。

---

# 318. Restore Point Catalog

PITR 可展示：

```text
base backup
WAL coverage start/end
available restore interval
```

---

# 319. No Fake Continuous PITR

WAL gap 存在：

```text
split available interval
```

不能展示完整连续区间。

---

# 320. Recovery State Projection

UI可显示：

```text
DATABASE
MARKET
ACCOUNT
ORDERS
FILLS
POSITIONS
PORTFOLIO
GOVERNANCE
SECURITY
```

各自：

```text
PENDING / RUNNING / PASS / FAIL / INDETERMINATE
```

---

# 321. Cutover Requires Critical Domains PASS

至少：

```text
DATABASE
MARKET
ACCOUNT
ORDERS
FILLS
POSITIONS
PORTFOLIO
GOVERNANCE
SECURITY
```

无 critical FAIL/INDETERMINATE。

---

# 322. Research Cache

可在 cutover后继续重建，

前提：

```text
does not affect trading correctness
```

---

# 323. Backtest Runs In Progress At Restore Point

恢复后：

```text
RUNNING research jobs
```

不得假装仍在 worker执行。

---

# 324. Research Recovery

将 orphan RUNNING research execution：

```text
reconcile or mark interrupted
```

依各模块规则。

---

# 325. AI Request At Restore Point

如果 DB 记录 RUNNING 但 provider call早已结束：

不能伪造结果。

按 11A：

```text
FAILED / retry bounded
```

---

# 326. Evolution Campaign

恢复后按 11E/11C：

```text
pause/recover
```

默认：

```text
do not auto-resume autonomous research
```

---

# 327. Why

生产灾难后优先：

```text
trading/account consistency
```

不是自动研究。

---

# 328. Scheduled Tasks

恢复/cutover后：

```text
do not replay missed scheduled task blindly
```

每类 scheduler必须有 catch-up policy。

---

# 329. Backup Scheduler

错过 backup：

```text
run next eligible backup
```

可配置。

---

# 330. Trading Scheduler

不通过 12C replay missed trading action。

---

# 331. DR Event Time

恢复过程使用：

```text
SystemQspClock
```

记录 processing/audit。

历史 exchange facts：

```text
executedAt = exchange fact
```

---

# 332. No Timestamp Rewrite

导入 Fill 时：

```text
do not set executedAt = reconciliation time
```

---

# 333. Recovery Processing Time

另存：

```text
recoveredAt / receivedAt
```

---

# 334. Test Strategy

必须覆盖：

```text
backup consistency
manifest
checksums
repository
retention
logical backup
physical/WAL contracts
restore planning
isolated restore
schema compatibility
RECOVERY_MODE
Redis rebuild
Market recovery
exchange reconciliation
order/fill recovery
position/portfolio reconciliation
governance checks
cutover
DR drill
offline tooling
RBAC
secrets
concurrency
idempotency
restart
PostgreSQL Testcontainers
```

---

# 335. Test — Logical Backup Transaction Consistency

并发写入场景验证：

```text
Order/Fill/Position
```

不会形成不一致 snapshot。

---

# 336. Test — Manifest Outside DB

删除 primary DB catalog仍可发现 backup。

---

# 337. Test — Manifest Hash

篡改 manifest：

```text
verification fail
```

---

# 338. Test — Artifact Checksum

篡改 dump：

```text
verification fail
```

---

# 339. Test — Secret Not In Backup Config

sentinel secret不出现在：

```text
manifest
backup metadata
CLI report
```

---

# 340. Test — Secret Ref Is Backed Up

CredentialProfile/SecretRef metadata正常恢复。

---

# 341. Test — Redis Not Required

删除 Redis后 restore/rebuild成功。

---

# 342. Test — Backup Repository Same Disk Production

hardening validator拒绝/FAIL policy。

---

# 343. Test — Encryption Required Production

unencrypted repository profile：

```text
backup readiness fail
```

---

# 344. Test — LOGICAL_SNAPSHOT Validation

pass。

---

# 345. Test — Physical Backup Verification Contract

`pg_verifybackup` integration path可用。

---

# 346. Test — WAL Gap

PITR target unavailable。

---

# 347. Test — PITR Exact Target

恢复到目标 Instant/LSN。

---

# 348. Test — UTC Restore Time

无local timezone ambiguity。

---

# 349. Test — Retention Protected Backup

不能prune。

---

# 350. Test — Retention Human Delete

permission required。

---

# 351. Test — AI Backup Delete

DENY。

---

# 352. Test — Automation Production Restore

DENY。

---

# 353. Test — CLI No Password Argument

无plaintext password option。

---

# 354. Test — Restore Latest Forbidden Production

必须 exact manifest。

---

# 355. Test — Environment Mismatch

TEST→PROD denied。

---

# 356. Test — Drill Cross Environment

允许且side effects disabled。

---

# 357. Test — Physical Version Compatibility

invalid major version denied。

---

# 358. Test — Recovery Flyway Validate Only

不自动migrate。

---

# 359. Test — Explicit Migration Required

schema older时无silent migration。

---

# 360. Test — No Flyway Repair

自动路径不存在。

---

# 361. Test — RECOVERY_MODE Live Disabled

通过。

---

# 362. Test — RECOVERY_MODE Guard Disarmed

通过。

---

# 363. Test — RECOVERY_MODE No Order Submit

硬阻断。

---

# 364. Test — Recovery Read-Only Exchange Calls

允许。

---

# 365. Test — Redis Rebuild

PostgreSQL→Redis projection重建。

---

# 366. Test — Redis Dump Cannot Override DB

通过。

---

# 367. Test — Market Gap Recovery

REST backfill后READY。

---

# 368. Test — Historical Signal Edge No Buy

recovery replay不产生fresh BUY。

---

# 369. Test — Exchange Order After Restore Point

被发现并导入。

---

# 370. Test — Fill After Restore Point

被发现，PnL/Position更新。

---

# 371. Test — Orphan External Order

显式 discrepancy。

---

# 372. Test — Unknown ClientOrderId

不绑定任意 Position。

---

# 373. Test — Duplicate Fill Idempotent

通过。

---

# 374. Test — Restored UNKNOWN Order

不blind retry。

---

# 375. Test — Restored SUBMITTING Order

先query exchange。

---

# 376. Test — Restored PARTIALLY_FILLED

发现subsequent fills。

---

# 377. Test — Restored CANCEL_PENDING

query actual status。

---

# 378. Test — ClientOrderId Generator

不依赖单独rollback DB sequence。

---

# 379. Test — PostRestore Barrier

reconciliation前无Live order。

---

# 380. Test — Barrier Release Does Not Enable Live

通过。

---

# 381. Test — Position Reconciliation

Fill事实正确反映。

---

# 382. Test — Unknown Position Origin

不绑定current Champion。

---

# 383. Test — Recovery Unresolved Position

阻止cutover。

---

# 384. Test — Portfolio Recompute

capital/PnL identities成立。

---

# 385. Test — External Manual Trading

检测并分类。

---

# 386. Test — External Manual Not QSP Strategy

无伪造Decision。

---

# 387. Test — PnL Rebuild From Fill/Fee

正确。

---

# 388. Test — HighestPrice Rebuild

按closed Kline顺序。

---

# 389. Test — Recovery Exit Trigger No Side Effect

不下单。

---

# 390. Test — Open Order At Cutover

必须fully tracked。

---

# 391. Test — Unknown Open Order Blocks Cutover

通过。

---

# 392. Test — Account Not Ready Blocks Cutover

通过。

---

# 393. Test — Market Not Ready Blocks Cutover

通过。

---

# 394. Test — Strategy Hash Integrity

恢复后相同。

---

# 395. Test — One Champion Constraint

保持。

---

# 396. Test — Open Position Strategy Exists

缺失则critical。

---

# 397. Test — Retired Version Exit Capability

保持。

---

# 398. Test — Missing Promotion Audit

governance inconsistency。

---

# 399. Test — No Auto Re-Promotion

通过。

---

# 400. Test — Audit Snapshot Restored

通过。

---

# 401. Test — Audit Gap Reported

restore window gap明确。

---

# 402. Test — Verification Financial Identity

失败则cutover blocked。

---

# 403. Test — Verification Order Identity

duplicate clientOrderId detected。

---

# 404. Test — Verification Market Continuity

gap detected。

---

# 405. Test — Verification Human Approval Actor

Promotion approval actor type checked。

---

# 406. Test — Cutover Exact Hash Binding

hash变化旧approval失效。

---

# 407. Test — Cutover Human Only

AI/AUTOMATION denied。

---

# 408. Test — Cutover Leaves Live Disabled

通过。

---

# 409. Test — Cutover Leaves Guard Disarmed

通过。

---

# 410. Test — No DR Shortcut To Live

通过。

---

# 411. Test — Drill No Production Side Effect

通过。

---

# 412. Test — Partial Drill

skipped exchange check不能PASS。

---

# 413. Test — Drill RTO Measurement

report记录。

---

# 414. Test — No Backup Download UI

route不存在。

---

# 415. Test — Recovery UI No Resume Trading

按钮不存在。

---

# 416. Test — Backup Failure Does Not Kill Live

默认仅告警。

---

# 417. Test — Repository Outage Does Not Crash App

普通Live core保持。

---

# 418. Test — Offline Report No Secret

sentinel absent。

---

# 419. Test — Offline Actor Not Fake Human

类型正确。

---

# 420. Test — Drill No Production Credential

deployment/test assertion。

---

# 421. Test — Large Backup Streaming

无whole-db memory load。

---

# 422. Test — Backup Concurrency

同DB bounded。

---

# 423. Test — WAL Pressure Alert Hook

存在。

---

# 424. Test — Manifest Canonical Hash

稳定。

---

# 425. Test — Revalidation Append-Only

旧validation保留。

---

# 426. Test — Artifact Immutable

完成后不可modify。

---

# 427. Test — PITR Interval Gap Display

无fake continuous range。

---

# 428. Test — Research RUNNING After Restore

不自动resume。

---

# 429. Test — AI RUNNING After Restore

不伪造completion。

---

# 430. Test — Evolution Disabled During Recovery

默认。

---

# 431. Test — Scheduled Trading No Catch-Up Replay

通过。

---

# 432. Test — Fill Event Time

executedAt保留exchange time。

---

# 433. Architecture Tests

必须断言：

```text
Redis is not used as restore authority
business modules do not implement backup tool logic
backup module has no LiveExecutionGateway submit capability
restore module has no Promotion approval capability
restore module has no Live-enable capability
DRILL mode has no production side-effect adapter
AI/Research tool registry has no restore/delete-backup tool
backup manifests contain no SecretMaterial
backup artifacts are not stored as PostgreSQL BLOBs
reconciliation uses trading/account public APIs or dedicated recovery contracts
```

---

# 434. PostgreSQL Testcontainers

覆盖：

```text
logical backup/restore integration
schema restore
Flyway history
backup catalog persistence
restore plan immutability
reconciliation persistence
discrepancy persistence
verification persistence
cutover audit
concurrency
restart recovery
```

---

# 435. Real PostgreSQL Tool Integration

CI/acceptance环境应运行：

```text
pg_dump
pg_restore
pg_basebackup/pg_verifybackup where supported by profile
```

而不是只 mock。

---

# 436. Tool Version Detection

测试确保：

```text
installed client tools compatible with PostgreSQL 18 baseline
```

---

# 437. Recovery Drill Integration Test

至少自动执行一个：

```text
source PostgreSQL
→ backup
→ isolated target restore
→ verification
```

---

# 438. No Exchange Side Effect In Integration Test

Exchange adapter使用：

```text
stub/read-only fixture
```

---

# 439. Performance Requirements

Backup：

```text
streaming
bounded process output capture
bounded logs
compression
resource limits
```

Restore：

```text
streaming
bounded verification
parallelism only where tool-safe
```

---

# 440. Process Output

调用 PostgreSQL CLI：

不能无限把 stdout/stderr：

```text
accumulate in memory
```

---

# 441. Process Timeout

Backup/restore tool：

```text
bounded configurable timeout
```

---

# 442. Large Restore

允许超过普通 HTTP request timeout，

通过：

```text
background run / CLI
```

---

# 443. UI Poll/SSE

长 restore：

```text
query/SSE status
```

不保持一个巨型 HTTP transaction。

---

# 444. Backup Process Exit

捕获：

```text
exit code
safe stderr summary
tool version
```

---

# 445. No Command Injection

CLI process invocation：

```text
ProcessBuilder argument list
```

不拼 shell string。

---

# 446. User-Controlled Path

不直接进入：

```text
shell
filesystem path
```

必须由 repository/manifest ref解析。

---

# 447. Implementation Tasks

## Task 1 — Recovery Objectives

实现：

```text
RecoveryObjectiveProfile
RPO/RTO config
DR readiness
```

## Task 2 — Backup Domain

实现：

```text
BackupPolicy
BackupRun
BackupStatus
BackupManifest
BackupArtifactEntry
RestorePoint
```

## Task 3 — Manifest Canonicalization

实现：

```text
canonical JSON
SHA-256
safe sidecar storage
```

## Task 4 — Backup Repository

实现：

```text
BackupRepository
LOCAL_FILESYSTEM
EXTERNAL_OBJECT_STORE SPI
repository profile
```

不要伪造具体云实现。

## Task 5 — PostgreSQL Logical Backup

实现：

```text
pg_dump
pg_restore
transactionally consistent snapshot
```

## Task 6 — Physical/WAL Contract

实现：

```text
base-backup integration hooks
pg_verifybackup
WAL archive health/catalog
PITR plan
```

如部署层负责 WAL archive，QSP 仍要能读取/验证状态。

## Task 7 — Backup Validation

实现：

```text
checksums
manifest
artifact readability
PostgreSQL validation
```

## Task 8 — Retention

实现：

```text
RetentionPolicy
protected restore points
safe prune
audit
```

## Task 9 — Offline CLI

实现：

```text
qsp-backup
qsp-restore
qsp-dr-verify
```

或等价 scripts。

## Task 10 — Restore Domain

实现：

```text
RestoreRequest
RestorePlan
RestoreRun
RestoreMode
```

## Task 11 — Compatibility Verification

实现：

```text
environment
PostgreSQL
schema
Flyway
application revision
```

## Task 12 — RECOVERY_MODE

实现硬边界：

```text
Live disabled
Production Guard disarmed
no order submit/cancel
no Promotion execute
autonomous research disabled
```

## Task 13 — Redis Rebuild

从 PostgreSQL authoritative state 重建。

## Task 14 — Market Recovery

复用 03E：

```text
gap detection
backfill
readiness
signal baseline rebuild
```

## Task 15 — Post-Restore Exchange Reconciliation

实现：

```text
lookback window
orders
fills
balances
pagination
idempotent import
orphan detection
```

## Task 16 — Order Recovery

处理：

```text
UNKNOWN
SUBMITTING
SUBMITTED
PARTIALLY_FILLED
CANCEL_PENDING
```

禁止 blind retry。

## Task 17 — Position / Portfolio Recovery

实现：

```text
Fill-driven reconciliation
RecoveryPositionResolution
capital/PnL recompute
```

## Task 18 — PostRestoreExecutionBarrier

实现：

```text
ACTIVE
RECONCILING
VERIFIED
RELEASED
```

且 RELEASED 不 enable Live。

## Task 19 — Recovery Verification

实现：

```text
DB
market
account
order/fill
position
portfolio
governance
security
hash
financial
```

checks。

## Task 20 — DR Cutover

实现：

```text
human-only approval
exact hash binding
stale approval
cutover record
```

切换后：

```text
Live DISABLED
Guard DISARMED
```

## Task 21 — DR Drill

实现：

```text
isolated restore
verification
duration
PARTIAL semantics
report
```

## Task 22 — RBAC

向 12A 添加：

```text
BACKUP_READ
BACKUP_TRIGGER
BACKUP_DELETE
RESTORE_PLAN_CREATE
RESTORE_EXECUTE
RESTORE_VERIFY
DR_CUTOVER_APPROVE
DR_DRILL_EXECUTE
```

并 actor ceilings。

## Task 23 — Secret Integration

所有 DB/repository credential复用 12B。

## Task 24 — Persistence

Flyway + jOOQ 实现 262 节。

## Task 25 — Events / Audit

实现 DR audit/event。

## Task 26 — Frontend

实现：

```text
Backups
Restore
Reconciliation
DR Drill
Cutover
```

但无 artifact download / restore-and-live。

## Task 27 — Observability

metrics / alerts / logs。

## Task 28 — Tests

完成 334～438 节。

---

# 448. Production Restore Runbook

Codex 必须同时生成：

```text
docs/runbooks/DR-RESTORE-RUNBOOK.md
```

至少包含以下顺序：

```text
1. Declare incident / freeze production changes
2. Confirm LiveTradingEnabled=false
3. Confirm ProductionSideEffectGuard=DISARMED
4. Preserve failed database/storage evidence
5. Select exact BackupManifest
6. Verify checksums/encryption/repository
7. Select exact RestorePoint
8. Create isolated target PostgreSQL
9. Restore database
10. Validate schema/Flyway/application compatibility
11. Start QSP in RECOVERY_MODE
12. Rebuild Redis
13. Recover Market data
14. Establish exchange reconciliation lookback
15. Reconcile balances
16. Reconcile orders
17. Reconcile fills/fees
18. Resolve orphan external facts
19. Reconcile Positions
20. Recompute Portfolio/PnL
21. Verify StrategyVersion/Champion/governance integrity
22. Run RecoveryVerificationPlan
23. Resolve all critical discrepancies
24. Request HUMAN DR cutover approval
25. Cut over application/database
26. Confirm Live remains DISABLED
27. Confirm Production Guard remains DISARMED
28. Run normal Production Acceptance/readiness
29. Only later, through normal Live governance, consider enabling Live
30. Close incident with DR report
```

---

# 449. Backup Runbook

同时生成：

```text
docs/runbooks/BACKUP-OPERATIONS-RUNBOOK.md
```

至少：

```text
how to trigger
how to validate
how to inspect manifest
how to inspect PITR coverage
how to detect overdue backup
how to protect a restore point
how to prune safely
how to respond to repository failure
how to perform isolated restore verification
```

---

# 450. DR Drill Runbook

同时生成：

```text
docs/runbooks/DR-DRILL-RUNBOOK.md
```

明确：

```text
no production side effects
no production credential by default
no Live enable
no cutover
PASS/PARTIAL/FAIL semantics
```

---

# 451. Acceptance Criteria

完成后必须满足：

1. Backup 与 Restore 分离。
2. Restore 与 Recovery Complete 分离。
3. Recovery 与 Reconciliation 分离。
4. Reconciliation 与 Live Enabled 分离。
5. DB Snapshot 与 Exchange Reality 分离。
6. Manifest 与 Artifact 分离。
7. checksum不冒充authenticity。
8. Redis restore不冒充DB restore。
9. Secret backup与DB backup分离。
10. application release与DB backup分离。
11. PITR与application rollback分离。
12. DR与trading retry分离。
13. Drill与production cutover分离。
14. PostgreSQL backup transactionally consistent。
15. backup artifact有integrity metadata。
16. manifest存primary DB之外。
17. restore不依赖primary DB健康。
18. Redis不是restore authority。
19. secret plaintext不进backup。
20. restore target production side effects disabled。
21. restore不自动Live。
22. restore不自动arm guard。
23. restore不自动activate Risk。
24. restore不自动Promotion。
25. uncertain orders不blind retry。
26. post-restore execution受barrier阻断。
27. restore-point之后Exchange事实必须reconcile。
28. market gap恢复后才允许Live BUY。
29. Position保留originating StrategyVersion。
30. audit/history可恢复。
31. backup deletion governed/auditable。
32. backup verification不需要Secret value。
33. DR可在UI不可用时执行。
34. cutover HUMAN-only。
35. restore/cutover动作可audit。
36. Live re-enable仍走普通governance。
37. RecoveryObjectiveProfile完成。
38. RPO/RTO可配置。
39.不伪造固定SLA。
40. production acceptance要求DR profile。
41. BackupMode支持LOGICAL_SNAPSHOT。
42.支持PHYSICAL_BASE_WAL契约。
43.不自定义DB backup format。
44. BackupPolicy完成。
45. schedule策略明确。
46. external scheduler可用。
47. schedule slot幂等。
48. BackupRun完成。
49. Backup status完整。
50. COMPLETED要求validation通过。
51. command exit0不等于backup good。
52. database identity完成。
53. test backup不能误作prod。
54. BackupManifest完成。
55. manifest self-contained。
56. manifest outside DB。
57. DB catalog不是唯一恢复目录。
58. ArtifactEntry完成。
59. artifact types完整。
60. SHA-256 checksum完成。
61. checksum limitation明确。
62. repository access/immutability要求明确。
63. manifest signing明确deferred。
64. BackupRepository完成。
65. LOCAL_FILESYSTEM支持。
66. EXTERNAL_OBJECT_STORE SPI支持。
67. production不只存同盘。
68. RepositoryProfile完成。
69. repository credential复用12B。
70. backup按敏感业务数据保护。
71. production encryption required。
72. encryption implementation不虚报。
73. encryption metadata无key。
74. DB backup只有SecretRef metadata。
75. Secret store DR独立。
76. recovery dependencies完整。
77. application release不在DB backup。
78. runtime revision存manifest。
79. Flyway state存manifest。
80. logical backup consistent snapshot。
81.无table-by-table inconsistent dump。
82. physical backup遵Postgres规则。
83. WAL archive contract完成。
84. WAL gap不伪造PITR。
85. RestorePoint完成。
86. BACKUP_END支持。
87. POINT_IN_TIME支持。
88. restore time使用UTC/Instant。
89. BackupValidationPolicy完成。
90. logical validation完成。
91. physical verification path完成。
92. restore drill作为强验证完成。
93. BackupValidationResult完成。
94. PASS/FAIL/INDETERMINATE完成。
95. production backup readiness检查age/validation/PITR/drill。
96. RetentionPolicy完成。
97. retention不硬编码。
98. prune仅policy允许。
99. prune有authorization/audit。
100. protected restore point不可prune。
101. DR permissions补充12A。
102. destructive DR permissions Human-only。
103. SYSTEM可scheduled backup。
104. AI/AUTOMATION不能prod restore。
105. AI无backup delete/restore tool。
106. offline CLI完成。
107. CLI不依赖primary DB。
108. CLI无plaintext password arg。
109. RestoreRequest完成。
110. RestorePlan完成。
111. READY后plan immutable。
112. production绑定exact manifestHash。
113. production无模糊restore latest。
114.默认isolated target。
115.默认不in-place overwrite。
116. RestoreMode完整。
117. DRILL无production side effect。
118. RestoreRun完成。
119. status完整。
120. DATABASE_RESTORED不等于business consistent。
121. artifact verification完整。
122. environment mismatch默认拒绝。
123. cross-environment仅drill/test。
124. Postgres version compatibility验证。
125. logical compatibility policy完成。
126. physical compatibility遵官方规则。
127. application/schema compatibility检查。
128. recovery verify默认Flyway validate-only。
129. forward migration必须显式。
130. no automatic Flyway repair。
131. schema too new失败。
132. schema too old显式migration plan。
133. RECOVERY_MODE完成。
134. Live disabled。
135. Guard disarmed。
136. new Live BUY blocked。
137. order submit blocked。
138. Promotion execute blocked。
139. autonomous research默认disabled。
140. recovery mode允许read/reconciliation。
141. exchange access read-only默认。
142. no cancel side effect默认。
143. Redis不作为restore source。
144. Redis从DB重建。
145. Redis backup不决定DR success。
146. market恢复后才READY。
147. signal state按Kline重建。
148. historical edge不fresh trigger。
149. restore point后的exchange reality被正式建模。
150.不从旧local state直接恢复execution。
151. reconciliation有safety lookback。
152. lookback覆盖clock skew/delayed events。
153. reconciliation到current snapshot。
154. account/order/fill/balance输入完整。
155. exchange pagination/cursor完成。
156. ReconciliationSession完成。
157. reconciliation status完整。
158. exchange实际Order/Fill/Fee/Balance优先。
159. past StrategyDecision不被改写。
160. missing local order可恢复external fact。
161.不伪造丢失的StrategyDecision。
162. recovery provenance完成。
163. orphan external order显式。
164. orphan不绑定随机Position。
165. known clientOrderId按安全规则恢复。
166. unknown clientOrderId导致unresolved。
167. Fill import immutable/idempotent。
168. duplicate Fill idempotent。
169. terminal order不regress。
170. UNKNOWN不blind retry。
171. SUBMITTING先reconcile。
172. SUBMITTED先reconcile。
173. PARTIALLY_FILLED找后续fill。
174. CANCEL_PENDING查真实状态。
175.无blind resubmit。
176. clientOrderId跨restore collision-resistant。
177.禁止仅rollback DB sequence。
178. PostRestoreExecutionBarrier完成。
179. restore后barrier ACTIVE。
180. VERIFIED语义完成。
181. RELEASED不enable Live。
182. Position reconciliation完成。
183. Position仍是QSP logical position。
184. missing lineage用RecoveryPositionResolution。
185.不silent fabricate position。
186. originating StrategyVersion尽量保留。
187. unknown origin不绑定current Champion。
188. unresolved recovery position阻止cutover。
189. state修复有recovery audit。
190. Portfolio重新计算。
191. Exchange Balance与Portfolio继续分离。
192. Balance差异可解释。
193. external manual trading可检测。
194. external activity分类完成。
195. external manual activity不伪造Strategy trade。
196. PnL从Fill/Fee重算。
197. new Fill触发PnL更新。
198. trailing/highestPrice按历史closed Kline重建。
199.无look-ahead rebuild。
200.历史exit trigger不产生side effect。
201. RECOVERY_REPLAY标记完成。
202. Live baseline重新建立。
203. historical BUY edge仍不触发。
204. cutover前open orders必须tracked。
205. unknown open order阻止cutover。
206. account readiness恢复。
207. market readiness恢复。
208. trading readiness条件完整。
209. StrategyVersion hash验证。
210. one Champion constraint验证。
211. open Position strategy binding验证。
212. Retired exit capability保持。
213. Promotion回滚风险明确。
214.不从Exchange推断Champion。
215.缺governance metadata触发inconsistency。
216.不自动re-promote。
217. audit tables包含backup。
218. restore后audit追加不覆盖。
219. audit gap显式报告。
220. external logs只是evidence，不伪造DB audit。
221. RecoveryVerificationPlan完成。
222. DB checks完成。
223. hash checks完成。
224.不要求全库重hash。
225. referential checks完成。
226. financial checks完成。
227. order checks完成。
228. market checks完成。
229. governance checks完成。
230. VerificationResult完成。
231. PASS/FAIL/INDETERMINATE完成。
232. READY_FOR_CUTOVER仅verification pass。
233. critical discrepancy不能warning化。
234. cutover独立步骤。
235. cutover preconditions完整。
236. cutover HUMAN-only。
237. approval exact hash-bound。
238. stale approval失效。
239. cutover不enable Live。
240. Guard保持disarmed。
241. cutover后重跑production readiness。
242. Live另走普通governance。
243.无DR shortcut。
244. CutoverRecord完成。
245. final live state=DISABLED。
246. final guard=DISARMED。
247. DR Drill完成。
248. Drill验证工具和RTO。
249. Drill无prod side effects。
250. Drill未执行check明确。
251. DrillReport完成。
252. PASS/FAIL/PARTIAL完成。
253.关键check缺失不能PASS。
254. drill recency进入DR readiness。
255. Backup catalog API完成。
256. Web无backup artifact download。
257. artifact操作走CLI/repository。
258. frontend pages完成。
259. Backup page完成。
260. Restore page完成。
261. Reconciliation page完成。
262. Cutover UI明确Live remains disabled。
263.无Restore And Resume Trading按钮。
264. Drill UI完成。
265. backup alerts完成。
266. recovery alerts完成。
267. metrics完成。
268. metrics无高基数ID。
269. structured logs完成。
270. logs无secret。
271. reason codes完成。
272. persistence tables完成。
273.无backup BLOB。
274. manifest ref/hash可存DB。
275. RecoveryDiscrepancy完成。
276. severity完成。
277. critical discrepancy阻止cutover。
278. discrepancy status完成。
279. critical不能ignore shortcut。
280. DR audit完成。
281. audit actions完整。
282. audit引用AuditActorSnapshot。
283. scheduled backup actor稳定。
284. restore execution保留Human authority。
285. cutover必须Human。
286. Public API完成。
287.无browser arbitrary dump upload。
288. CLI commands完成。
289. CLI output安全。
290. production restore显式确认。
291. offline operation report完成。
292. offline report hash不冒充signature。
293. offline operator不冒充online Human Principal。
294. drill隔离DB/Redis。
295. drill默认无prod exchange secret。
296. read-only drill credential策略明确。
297. large backup streaming。
298. large restore streaming。
299. WAL retention匹配RPO。
300. WAL pressure alert完成。
301. backup concurrency bounded。
302. backup资源不抢Live critical path。
303. backup failure默认不Kill Live。
304. prolonged failure不自动Kill Live。
305. DR readiness完成。
306. NOT_READY原因完整。
307. DR readiness不自动disable Live。
308. backup repository outage不阻止普通app startup。
309. repository credential用12B。
310. repository secret不进manifest。
311. repository URL/path安全。
312. manifest canonical JSON。
313. UTC/stable encoding。
314. tool versions记录。
315. manifestHash成为restore identity。
316. backup可重复revalidate。
317. relocation不改artifact hash。
318. completed artifact immutable。
319. retention delete不是mutation。
320. PITR catalog展示真实连续区间。
321. WAL gap不显示fake interval。
322. recovery domain projection完成。
323. cutover critical domains全部PASS。
324. research cache可后续重建。
325. interrupted Backtest不假装running。
326. interrupted AI不伪造result。
327. Evolution默认不auto-resume。
328. disaster后research优先级降低。
329. scheduled task不盲目catch-up。
330. trading action不由12C补执行。
331. historical Fill executedAt不改。
332. recoveredAt/receivedAt分离。
333. backup consistency tests通过。
334. manifest outside DB test通过。
335. manifest checksum test通过。
336. artifact checksum test通过。
337. secret sentinel backup test通过。
338. SecretRef restore test通过。
339. Redis independence test通过。
340. same-disk production repository test通过。
341. encryption requirement test通过。
342. logical backup validation test通过。
343. physical verify contract test通过。
344. WAL gap test通过。
345. exact PITR test通过。
346. UTC restore test通过。
347. protected retention test通过。
348. backup delete auth test通过。
349. AI delete test通过。
350. automation restore test通过。
351. CLI password test通过。
352. restore-latest forbidden test通过。
353. environment mismatch test通过。
354. drill cross-environment test通过。
355. physical version test通过。
356. Flyway validate-only test通过。
357. migration explicit test通过。
358. no Flyway repair test通过。
359. RECOVERY_MODE safety tests通过。
360. Redis rebuild tests通过。
361. market recovery test通过。
362. no historical edge trigger test通过。
363. post-restore order/fill discovery tests通过。
364. orphan order test通过。
365. unknown clientOrderId test通过。
366. duplicate fill test通过。
367. uncertain order no-retry tests通过。
368. clientOrderId restore safety test通过。
369. execution barrier tests通过。
370. position recovery tests通过。
371. portfolio accounting tests通过。
372. external manual activity tests通过。
373. PnL rebuild tests通过。
374. highestPrice rebuild test通过。
375. no recovery side-effect test通过。
376. open-order cutover tests通过。
377. readiness cutover tests通过。
378. strategy/governance integrity tests通过。
379. audit restore/gap tests通过。
380. verification checks通过。
381. stale cutover approval test通过。
382. Human-only cutover test通过。
383. live-disabled-after-cutover test通过。
384. guard-disarmed-after-cutover test通过。
385. no DR shortcut test通过。
386. Drill side-effect test通过。
387. Drill PARTIAL test通过。
388. RTO measurement test通过。
389. frontend no-download/no-resume test通过。
390. repository outage core-independence test通过。
391. offline report tests通过。
392. large streaming tests通过。
393. backup concurrency test通过。
394. WAL alert hook test通过。
395. canonical manifest test通过。
396. revalidation append-only test通过。
397. artifact immutability test通过。
398. PITR interval gap test通过。
399. research recovery tests通过。
400. event-time preservation test通过。
401. Architecture Tests通过。
402. PostgreSQL Testcontainers Tests通过。
403. real PostgreSQL tool integration tests通过。
404. isolated restore drill integration test通过。
405. no exchange side-effect integration test通过。
406. process timeout/stream handling tests通过。
407. command-injection/path tests通过。
408. `mvn test`通过。
409. `mvn verify`通过。

---

# 452. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Recovery Objectives:
- RPO:
- RTO:
- profile:
- readiness:

Backup:
- modes:
- policies:
- scheduling:
- BackupRun:
- transaction consistency:
- compression:
- encryption:
- retention:

Manifest:
- schema:
- canonicalization:
- checksums:
- repository sidecar:
- restore identity:

Repository:
- LOCAL_FILESYSTEM:
- EXTERNAL_OBJECT_STORE SPI:
- path/URL safety:
- credentials:
- off-host policy:

PostgreSQL:
- pg_dump/pg_restore:
- physical backup:
- pg_verifybackup:
- WAL:
- PITR:
- tool versions:

Validation:
- artifact:
- manifest:
- Postgres:
- drill requirement:

Restore:
- request:
- plan:
- exact restore point:
- isolated target:
- schema/Flyway compatibility:
- RECOVERY_MODE:

Redis:
- authoritative policy:
- rebuild:

Market Recovery:
- gaps:
- backfill:
- signal baseline:
- no historical trigger:

Exchange Reconciliation:
- lookback:
- balances:
- orders:
- fills:
- fees:
- pagination:
- orphan facts:
- idempotency:

Order Recovery:
- UNKNOWN:
- SUBMITTING:
- SUBMITTED:
- PARTIALLY_FILLED:
- CANCEL_PENDING:
- no blind retry:
- clientOrderId safety:

Position / Portfolio:
- recovery lineage:
- unresolved positions:
- capital/PnL recompute:
- external manual activity:

Execution Barrier:
- states:
- release:
- no Live enable:

Verification:
- DB:
- market:
- account:
- orders/fills:
- positions:
- portfolio:
- governance:
- security:
- financial identities:

Cutover:
- Human approval:
- hash binding:
- stale approval:
- Live disabled:
- Guard disarmed:
- post-cutover production readiness:

DR Drill:
- isolated restore:
- PASS/PARTIAL/FAIL:
- measured duration:
- skipped checks:

Offline CLI:
- qsp-backup:
- qsp-restore:
- qsp-dr-verify:
- safe credential handling:
- operation reports:

Persistence:
- ...

Frontend:
- ...

Observability:
- ...

Runbooks:
- DR-RESTORE-RUNBOOK.md
- BACKUP-OPERATIONS-RUNBOOK.md
- DR-DRILL-RUNBOOK.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- multi-region active-active
- automatic cross-region failover
- vendor-specific cloud object-storage implementation
- custom KMS/backup signing
- automatic secret-store DR
- automatic exchange credential failover
- automatic Live restart
- zero-RPO/zero-RTO guarantees
- emergency open-order cancellation during restore
- offline break-glass identity

TODO:
- ...

Blockers:
- ...
```

---

# 453. Final Constraint

QSP Backup 必须始终遵循：

```text
authoritative PostgreSQL state
→ consistent backup
→ immutable artifact
→ sidecar BackupManifest
→ checksum validation
→ protected repository
→ retention
→ regular restore drill
```

QSP Disaster Recovery 必须始终遵循：

```text
exact BackupManifest
→ exact RestorePoint
→ isolated target
→ PostgreSQL restore
→ schema/runtime verification
→ RECOVERY_MODE
→ Redis rebuild
→ Market recovery
→ Exchange reconciliation
→ Order/Fill recovery
→ Position/Portfolio recovery
→ governance/security verification
→ PostRestoreExecutionBarrier VERIFIED
→ HUMAN cutover approval
→ cutover
→ Live DISABLED
→ Production Guard DISARMED
→ normal production readiness
→ separate explicit Live enable
```

绝不：

```text
restore DB
→ start trading
```

绝不：

```text
restored UNKNOWN order
→ retry submit
```

绝不：

```text
PITR to yesterday
→ assume Exchange also went back to yesterday
```

绝不：

```text
Exchange unknown order
→ bind to current Champion
```

绝不：

```text
recovery replay signal edge
→ create fresh BUY
```

绝不：

```text
Redis dump
→ overwrite restored PostgreSQL truth
```

绝不：

```text
TEST backup
→ silently restore production
```

绝不：

```text
Restore latest
→ production without frozen manifest hash
```

绝不：

```text
DR cutover approval
→ automatically enable Live
```

绝不：

```text
DRILL
→ production exchange side effect
```

绝不：

```text
backup exists
→ claim backup is recoverable
```

绝不：

```text
checksum matches
→ claim artifact origin is cryptographically authenticated
```

必须始终成立：

```text
PostgreSQL
= internal authoritative durable state

Exchange
= external authoritative execution facts

BackupManifest
= exact recoverable artifact description

RestorePoint
= exact database historical boundary

RECOVERY_MODE
= production-side-effect isolation

Exchange Reconciliation
= bridge from restored database past to exchange present

PostRestoreExecutionBarrier
= hard block on resumed execution

RecoveryVerificationResult
= evidence that critical restored domains are coherent

DR Cutover
= Human-governed infrastructure transition

LiveTradingEnabled
= independent operational control

ProductionSideEffectGuard
= independent production safety control

DR Drill
= proof that recovery tooling actually works

Redis
= rebuildable only

Secrets
= restored from their own external source, never DB backup
```

只有当 QSP 能明确回答：

```text
最后一个有效 backup 是什么时候？
它满足哪个 RPO profile？
manifestHash 是什么？
artifact checksum 是否验证过？
备份是否在独立 repository？
是否加密？
PITR WAL 覆盖到哪里？
有没有 gap？
最近一次真正 restore drill 是什么时候？
恢复用了哪个 exact restore point？
恢复的 PostgreSQL/Flyway/application revision 是否兼容？
为什么恢复后 Live 一定是 disabled？
Redis 为什么不需要成为 backup authority？
Market gap 是否已经补齐？
恢复点之后 Exchange 发生过哪些 Orders/Fills？
有没有 local DB 不认识的 external order？
UNKNOWN/SUBMITTING order 为什么没有被重复提交？
Position/Portfolio 是否已经按真实 Fill/Fee重建？
有没有 external manual activity？
有没有 unresolved orphan order/fill？
Champion/StrategyVersion/governance records是否一致？
是否存在 audit gap？
PostRestoreExecutionBarrier 为什么仍然阻止执行？
RecoveryVerification 为什么 PASS？
谁以 HUMAN 身份批准了 cutover？
审批绑定的是哪些 exact hashes？
cutover之后为什么仍然不能自动交易？
```

QSP 才具备真实交易系统所需要的可恢复性，而不是只有“备份文件”的表面安全。
