# QSP-12F Data Retention、Archival 与 Privacy Governance v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Data Classification / Retention / Archival / Privacy Governance / De-identification / Purge Safety  
> **Primary Areas**: `infrastructure.data.lifecycle`, `common.audit`, cross-module lifecycle contracts  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Operations**: `docs/runbooks/`, `scripts/`, archive storage configuration  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-03D-Market持久化与数据模型-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-11A-AI-Research-Workspace与Research-Memory-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
> - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
> - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`

---

# 1. Objective

QSP 会持续积累：

```text
Market Kline
Indicator / Signal / Decision
TradingIntent
Order / Fill / Fee
Position / Portfolio / PnL
Strategy / StrategyVersion
Backtest / Experiment / Walk-Forward / Shadow
AI Research Context / Memory / Artifact
Promotion Evidence
Live Risk / Reconciliation / Incident
Identity / Audit
Logs / Metrics / Traces
Backup / DR metadata
Release / Deployment history
```

如果没有统一的数据生命周期治理，长期运行后会出现：

```text
PostgreSQL 无限膨胀
Market 历史表越来越慢
Research Artifact 无边界增长
AI Prompt / Response 长期保存却没有用途
日志与 Trace 保存过久
用户显示名、Email 等身份 metadata 在所有表中复制
已经不用的数据无法安全清理
需要保留的审计却被错误清除
Backup 中的旧数据永远无法自然退出
Archive 文件无法证明完整性
Archive 数据恢复后又破坏 Live Source of Truth
```

12F 正式建立：

```text
Data Inventory
→ Data Classification
→ Retention Class
→ Retention Policy Version
→ Lifecycle Evaluation
→ HOT / WARM / ARCHIVE_CANDIDATE
→ Archive Plan
→ Immutable Archive Bundle + Manifest
→ Archive Verification
→ Safe Source Compaction / Purge Eligibility
→ Legal Hold / Governance Hold check
→ Referential / Operational Safety check
→ Purge
→ Audit
```

Privacy 治理链：

```text
Personal Data Inventory
→ Privacy Action Request
→ Scope Resolution
→ Eligibility / Hold / Integrity Check
→ EXPORT / RECTIFY / RESTRICT / DE-IDENTIFY / DELETE-ELIGIBLE
→ immutable Action Record
→ future processing rules
```

核心原则：

> **Retention 的目标不是“尽可能删除”，而是让每类数据只保存其业务、研究、审计与恢复真正需要的时间；Archival 的目标不是“把数据库搬到对象存储就算完成”，而是生成可验证、可追踪、可恢复的不可变数据包；Privacy Governance 的目标不是破坏交易与审计事实，而是在保持金融/执行/治理完整性的同时，最小化不必要的个人可识别信息。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Retention
≠ Backup

Archive
≠ Backup

Archive
≠ Delete

Purge
≠ Archive

Purge
≠ Anonymize

Anonymize
≠ Encrypt

De-identification
≠ Secret Redaction

Personal Data
≠ Secret

Secret
≠ PII

Audit Immutability
≠ Infinite Retention Of Every Field

Trading Fact
≠ User Profile Metadata

Identity Key
≠ Display Name

Archive Restore
≠ Disaster Recovery

Archive Rehydration
≠ Live Recovery

Legal Hold
≠ Retention Policy

Retention Expiry
≠ Immediate Deletion

Privacy Request
≠ Automatic Deletion

Log Retention
≠ Audit Retention

Research Memory
≠ Raw AI Transcript

Historical Dataset
≠ Market Operational HOT Storage

Data Minimization
≠ Loss Of Required Evidence
```

---

# 3. Core Invariants

必须永久成立：

```text
authoritative trading facts
must not be purged while referenced by active/open/recoverable state

open Position lineage
must never be broken by archival/purge

Order/Fill recovery
must retain required execution identity

StrategyVersion referenced by Position
must not be purged

Champion / Promotion lineage
must remain explainable

audit actor identity
must remain historically stable

display-name/email changes
must not rewrite historical governance identity

secret plaintext
must never enter archive bundles

retention policy
must be versioned

policy change
must not silently rewrite historical action records

archive bundle
must be content-verifiable

archive manifest
must identify exact source scope and schema version

archive source purge
must require verified archive when archive-first policy applies

Redis
must never be archival source of truth

backup
must not be mutated in place to satisfy ordinary retention

privacy action
must be auditable

privacy action
must not fabricate or rewrite trading facts

privacy action
must not rewrite Order/Fill economics

privacy action
must not delete required approval/audit lineage

AI_SESSION
must not approve retention/purge/privacy actions

AUTOMATION
must not approve destructive production purge

data lifecycle job
must be bounded and restartable

purge
must be idempotent

archive
must be idempotent

retention evaluation
must use UTC/Instant

archive storage credentials
must use 12B SecretRef/CredentialProfile

archive and purge
must not run inside Live trading transaction

PostgreSQL
= lifecycle/governance metadata source of truth

ArchiveRepository
= archived payload source of truth after verified source purge
```

---

# 4. Scope

本规格定义：

```text
DataAssetType
DataClassification
SensitivityClass
PersonalDataClass
RetentionClass
RetentionPolicy
RetentionRule
RetentionPolicyVersion
LifecycleState
LifecycleEvaluation
ArchivePolicy
ArchiveCandidate
ArchivePlan
ArchiveRun
ArchiveBundle
ArchiveManifest
ArchiveEntry
ArchiveRepository
ArchiveVerification
ArchiveRehydration
PurgeEligibility
PurgePlan
PurgeRun
LegalHold
GovernanceHold
ReferenceProtection
OperationalProtection
PersonalDataInventory
PrivacyActionRequest
PrivacyActionType
PrivacyScope
PrivacyDecision
PrivacyExecution
DeIdentificationPolicy
Pseudonymization
DataExport
DataRectification
ProcessingRestriction
Retention exemptions
logs/traces/metrics retention integration
AI/research retention
Market retention
Trading/audit retention
Backup interaction
DR interaction
RBAC
Frontend
Events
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
jurisdiction-specific legal advice
automatic determination of legal obligations
full GDPR/CCPA/PDPA compliance engine
custom DLP platform
custom enterprise records-management suite
custom data warehouse
custom lakehouse
custom object storage
custom cold-storage encryption system
automatic cryptographic erasure
cross-tenant privacy
multi-tenant data residency
automatic cloud lifecycle policy provisioning
automatic deletion from third-party AI provider systems
automatic deletion from external observability vendors
automatic deletion from immutable backups before expiry
full eDiscovery platform
full consent-management platform
full data-subject verification system
```

---

# 6. V1 Governance Position

12F 提供：

```text
technical lifecycle controls
auditability
policy versioning
safe archival
privacy action workflow
de-identification mechanisms
```

但：

```text
which retention period is legally required
which privacy action must be honored
which jurisdiction applies
```

由部署组织/运营者配置并承担责任。

---

# 7. Data Asset Type

正式枚举至少：

```text
MARKET_KLINE
MARKET_RUNTIME_STATE
INDICATOR_RESULT
SIGNAL_SNAPSHOT
STRATEGY_EVALUATION
STRATEGY_DECISION
TRADING_INTENT
EXECUTION_REQUEST
ORDER
FILL
FEE
POSITION
PORTFOLIO_SNAPSHOT
PNL_SNAPSHOT

STRATEGY
STRATEGY_VERSION
CONFIG_SNAPSHOT
PROMOTION_EVIDENCE
PROMOTION_RECORD

HISTORICAL_DATASET
BACKTEST_RUN
BACKTEST_RESULT
EXPERIMENT
WALK_FORWARD
SHADOW_RUN
SHADOW_RESULT

AI_RESEARCH_SESSION
AI_PROMPT_RECORD
AI_RESPONSE_RECORD
RESEARCH_ARTIFACT
RESEARCH_MEMORY
EVOLUTION_RUN

PRINCIPAL_ACCOUNT
ROLE_ASSIGNMENT
AUDIT_ACTOR_SNAPSHOT
SECURITY_AUDIT_EVENT

RISK_SNAPSHOT
RISK_BREACH
RECONCILIATION_RUN
INCIDENT
POSTMORTEM
CHANGE_REQUEST
DEPLOYMENT_RUN

OBSERVABILITY_LOG
OBSERVABILITY_TRACE
OBSERVABILITY_METRIC

BACKUP_MANIFEST
BACKUP_ARTIFACT
DR_RECORD
ARCHIVE_MANIFEST
```

---

# 8. Data Classification

正式：

```text
OPERATIONAL_EPHEMERAL
OPERATIONAL_DURABLE
FINANCIAL_EXECUTION_FACT
GOVERNANCE_RECORD
RESEARCH_DERIVED
RESEARCH_SOURCE
IDENTITY_METADATA
SECURITY_RECORD
OBSERVABILITY_TELEMETRY
RECOVERY_RECORD
```

---

# 9. Sensitivity Class

```text
PUBLIC_INTERNAL
INTERNAL
SENSITIVE
HIGHLY_SENSITIVE
```

---

# 10. Personal Data Class

```text
NONE
PSEUDONYMOUS_ID
PERSONAL_METADATA
AUTHENTICATION_METADATA
CONTENT_MAY_CONTAIN_PERSONAL_DATA
```

---

# 11. Secret Is Separate

Secret由 12B 管理。

任何：

```text
SecretMaterial
```

都不允许作为 Archive Asset。

---

# 12. Data Asset Descriptor

```text
DataAssetDescriptor
├── assetType
├── classification
├── sensitivity
├── personalDataClass
├── authoritativeStore
├── defaultRetentionClass
├── archiveEligible
├── purgeEligible
├── deIdentificationEligible
├── referenceProtectionPolicy
└── descriptorHash
```

---

# 13. Data Inventory

维护：

```text
DataInventoryCatalog
```

必须列出每个正式持久化资产。

新增表/数据资产时：

```text
must add DataAssetDescriptor
```

---

# 14. Unknown Data Asset

如果持久化表没有 lifecycle descriptor：

```text
fail retention validation
```

不能默认删除。

---

# 15. Retention Class

V1：

```text
EPHEMERAL
SHORT
STANDARD
EXTENDED
AUDIT_LONG_TERM
FINANCIAL_LONG_TERM
RESEARCH_ARCHIVABLE
PERMANENT_REFERENCE
POLICY_DEFINED
```

---

# 16. No Hardcoded Periods

类名不意味着固定：

```text
7 days
90 days
7 years
```

实际期限：

```text
RetentionPolicyVersion
```

配置。

---

# 17. Retention Policy

```text
RetentionPolicy
├── retentionPolicyId
├── name
├── environment
├── status
├── currentVersionId
├── createdAt
└── policyHash
```

---

# 18. Retention Policy Version

```text
RetentionPolicyVersion
├── retentionPolicyVersionId
├── retentionPolicyId
├── version
├── status
├── rules
├── archivePolicies
├── privacyPolicies
├── effectiveFrom
├── createdByActorSnapshotId
├── approvedByActorSnapshotId nullable
├── policyHash
└── immutable
```

---

# 19. Policy Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 20. Active Policy

生产：

```text
exactly one ACTIVE policy
```

---

# 21. Retention Rule

```text
RetentionRule
├── ruleId
├── assetType
├── retentionClass
├── hotRetention
├── archiveAfter nullable
├── purgeAfter nullable
├── purgeRequiresArchive
├── minimumRequiredAge
├── legalHoldEligible
├── referenceProtection
├── operationalProtection
├── batchPolicy
└── ruleHash
```

---

# 22. Retention Clock

默认从资产的：

```text
business terminal timestamp
```

或明确字段计算。

不得统一：

```text
createdAt only
```

---

# 23. Retention Anchor Examples

```text
MarketKline → closeTime
Order → terminalAt / lastExchangeFactAt
Position → closedAt
Backtest → completedAt
ResearchSession → completedAt
Audit → occurredAt
Incident → closedAt
Deployment → completedAt
```

---

# 24. Non-Terminal Assets

如果没有 terminal timestamp：

```text
not purge eligible
```

除非规则明确。

---

# 25. Lifecycle State

统一：

```text
HOT
WARM
ARCHIVE_CANDIDATE
ARCHIVING
ARCHIVED
PURGE_CANDIDATE
PURGING
PURGED
HELD
RESTRICTED
```

---

# 26. HOT

正常在线主库使用。

---

# 27. WARM

仍在线，但可能：

```text
compressed/partitioned/less frequently queried
```

V1 不强制 PG tiering实现。

---

# 28. ARCHIVED

payload已进入验证通过的 ArchiveRepository。

---

# 29. PURGED

源 payload已按政策安全清理。

Governance metadata可继续保留。

---

# 30. HELD

存在：

```text
LegalHold / GovernanceHold
```

禁止 purge。

---

# 31. RESTRICTED

Privacy processing restriction。

不等于：

```text
delete
```

---

# 32. Lifecycle Evaluation

```text
LifecycleEvaluation
├── evaluationId
├── assetType
├── policyVersionId
├── evaluatedAt
├── evaluatedRange
├── candidateCount
├── heldCount
├── protectedCount
├── eligibleCount
├── result
└── evaluationHash
```

---

# 33. Evaluation Result

```text
PASS
PARTIAL
FAILED
```

---

# 34. Candidate Query

必须：

```text
bounded
indexed
paged
deterministic order
```

---

# 35. No Full-DB Unbounded Delete Scan

---

# 36. Reference Protection

正式：

```text
ReferenceProtectionPolicy
```

用于判断：

```text
is this data still referenced by non-purgeable state?
```

---

# 37. Reference Protection Examples

绝对保护：

```text
StrategyVersion referenced by active Position
Order referenced by non-terminal recovery state
Fill used by active Position cost basis
Promotion evidence for current Champion
AuditActorSnapshot referenced by active governance record
Incident evidence referenced by unresolved Incident
Release artifact metadata referenced by active production release
Backup manifest protected by 12C retention/incident
```

---

# 38. Operational Protection

```text
OperationalProtectionPolicy
```

用于判断：

```text
could purge/archive break current operation/recovery?
```

---

# 39. Operational Protection Examples

保护：

```text
latest Live signal baseline
current Risk snapshot
current reconciliation cursor
open Order
PENDING_ENTRY Position
OPEN Position
DEEP_HOLD Position
PENDING_EXIT Position
active ResearchRun state
current deployment/incident state
```

---

# 40. Purge Eligibility

```text
PurgeEligibility
├── subject
├── eligible
├── reasonCodes
├── policyVersionId
├── retentionExpired
├── archiveVerified
├── holdPresent
├── referenceProtected
├── operationalProtected
└── eligibilityHash
```

---

# 41. Fail Closed Purge

如果任何判断：

```text
UNKNOWN
FAILED
INDETERMINATE
```

则：

```text
not purge eligible
```

---

# 42. Archive Policy

```text
ArchivePolicy
├── archivePolicyId
├── assetType
├── repositoryProfileRef
├── archiveFormat
├── partitioningStrategy
├── compression
├── encryptionRequirement
├── verifyBeforeSourcePurge
├── rehydrationSupported
├── policyHash
└── immutable
```

---

# 43. Archive Format

V1 推荐：

```text
JSONL
CSV only for flat data where safe
PARQUET optional/future
```

---

# 44. V1 Preferred Format

对于领域记录：

```text
canonical JSONL + Manifest
```

优先简单、可审计。

Market Kline 大规模归档可允许：

```text
Parquet adapter
```

但不是 V1 强制。

---

# 45. Archive Bundle

```text
ArchiveBundle
├── archiveBundleId
├── archiveRunId
├── assetType
├── sourceEnvironment
├── sourceSchemaVersion
├── sourceRange
├── recordCount
├── payloadRefs
├── manifestRef
├── bundleHash
└── immutable
```

---

# 46. Archive Manifest

```text
ArchiveManifest
├── manifestVersion
├── archiveBundleId
├── assetType
├── classification
├── sensitivity
├── personalDataClass
├── sourceEnvironment
├── sourceSchemaVersion
├── sourceTableSet
├── sourceRange
├── retentionPolicyVersionId
├── archivePolicyHash
├── recordCount
├── minBusinessTime nullable
├── maxBusinessTime nullable
├── entries
├── compression
├── encryptionMetadata
├── canonicalizationVersion
├── createdAt
├── manifestHashAlgorithm
└── manifestHash
```

---

# 47. Archive Entry

```text
ArchiveEntry
├── relativePath
├── recordCount
├── sizeBytes
├── checksumAlgorithm
├── checksum
├── minKey nullable
├── maxKey nullable
└── entryHash
```

---

# 48. Archive Integrity

V1：

```text
SHA-256
```

与 Backup 一样：

```text
integrity
≠ cryptographic authenticity
```

---

# 49. Archive Repository

接口：

```java
public interface ArchiveRepository {
    ArchiveRepositoryType type();
    ArchiveArtifactHandle write(...);
    ArchiveArtifactHandle read(...);
    ArchiveManifestRef writeManifest(...);
    ArchiveVerificationResult verify(...);
}
```

---

# 50. Archive Repository Type

```text
LOCAL_FILESYSTEM
EXTERNAL_OBJECT_STORE
```

---

# 51. Production Archive Repository

推荐：

```text
off-database
encrypted at rest
access controlled
versioning/immutability where available
```

---

# 52. Archive Credential

复用 12B：

```text
CredentialProfileRef / SecretRef
```

---

# 53. No Secret In Archive

即使源表意外存在：

```text
known secret-like field
```

Archive serializer必须拒绝或显式过滤。

---

# 54. Archive Run

```text
ArchiveRun
├── archiveRunId
├── assetType
├── policyVersionId
├── archivePolicyId
├── sourceRange
├── status
├── startedAt
├── completedAt nullable
├── candidateCount
├── archivedCount
├── skippedCount
├── manifestRef nullable
├── verificationStatus nullable
├── failureCode nullable
└── runHash
```

---

# 55. Archive Status

```text
CREATED
SCANNING
WRITING
VERIFYING
COMPLETED
PARTIAL
FAILED
CANCELLED
```

---

# 56. Archive Idempotency

同：

```text
assetType + policyVersion + sourceRange + archive policy
```

不得生成互相矛盾的 bundle。

---

# 57. Archive Retry

允许：

```text
resume/retry
```

不得：

```text
duplicate source purge
```

---

# 58. Archive Verification

至少：

```text
manifest hash
entry checksums
record counts
source range
schema/version metadata
sample decode
```

---

# 59. Archive First Purge

若：

```text
purgeRequiresArchive = true
```

则必须：

```text
ArchiveRun COMPLETED
+
Verification PASS
```

才允许 purge。

---

# 60. Archive Partial

```text
PARTIAL
```

不能触发 source purge。

---

# 61. Archive Rehydration

正式：

```text
ArchiveRehydrationRequest
```

---

# 62. Rehydration Is Not Live Restore

目标：

```text
research/query/staging restore
```

不是：

```text
replace production authoritative state
```

---

# 63. Rehydration Modes

V1：

```text
READ_ONLY_QUERY
TEMPORARY_RESEARCH_DATASET
ISOLATED_RESTORE
```

---

# 64. No Direct Rehydrate Into Live Tables

生产主表：

```text
forbidden
```

除非未来单独 recovery spec。

---

# 65. Historical Dataset Integration

归档 Market Kline可：

```text
rehydrate/materialize as HistoricalDatasetRevision source
```

但必须生成：

```text
new dataset provenance
```

---

# 66. Dataset Determinism

Archive rehydration必须保持：

```text
original values
ordering
closed status
timestamps
```

---

# 67. Purge Plan

```text
PurgePlan
├── purgePlanId
├── assetType
├── policyVersionId
├── evaluatedRange
├── sourceSelectionHash
├── archiveManifestRefs
├── holdCheckHash
├── referenceCheckHash
├── operationalCheckHash
├── estimatedRowCount
├── batchPolicy
├── createdByActorSnapshotId
├── approvedByActorSnapshotId nullable
├── planHash
└── immutable
```

---

# 68. Destructive Production Purge

必须：

```text
HUMAN approval
```

---

# 69. Automated Purge

V1 允许 SYSTEM 执行已批准、固定 policy 的低风险 purge batch，

前提：

```text
policy already Human-approved
plan exact
no holds
reference checks fresh
```

但 SYSTEM 不可：

```text
change retention period
override hold
override reference protection
```

---

# 70. Purge Run

```text
PurgeRun
├── purgeRunId
├── purgePlanId
├── status
├── startedAt
├── completedAt nullable
├── attemptedCount
├── purgedCount
├── skippedCount
├── failureCount
├── lastCursor nullable
└── runHash
```

---

# 71. Purge Status

```text
CREATED
VALIDATING
RUNNING
COMPLETED
PARTIAL
FAILED
CANCELLED
```

---

# 72. Purge Batching

必须：

```text
bounded batch size
transaction per batch
cursor checkpoint
restartable
```

---

# 73. No Giant Delete Transaction

禁止：

```text
DELETE millions of rows in one transaction
```

---

# 74. Postgres Table Strategy

大表推荐：

```text
time partitioning
```

未来/按需。

V1 不强制重构所有表为 partitioned。

---

# 75. Partition Drop

只有当整个 partition：

```text
same retention eligibility
no hold
no protected reference
```

才可 drop。

---

# 76. Legal Hold

技术模型：

```text
LegalHold
├── legalHoldId
├── name
├── scope
├── reason
├── status
├── issuedByActorSnapshotId
├── issuedAt
├── releasedByActorSnapshotId nullable
├── releasedAt nullable
└── holdHash
```

---

# 77. Hold Status

```text
ACTIVE
RELEASED
```

---

# 78. Governance Hold

非法律但运营上需要冻结：

```text
GovernanceHold
```

例如：

```text
active incident investigation
DR investigation
security investigation
promotion dispute
data-quality investigation
```

---

# 79. Hold Scope

```text
asset type
time range
subject refs
principal ref nullable
incident ref nullable
```

---

# 80. Hold Override

ACTIVE Hold：

```text
cannot be overridden by purge
```

---

# 81. Release Hold

必须 HUMAN：

```text
DATA_HOLD_RELEASE
```

---

# 82. AI Cannot Create/Release Hold

AI可建议：

```text
evidence worth preserving
```

不能执行。

---

# 83. Hold Evaluation

每个 purge batch执行前：

```text
re-check active hold
```

避免 plan创建后新 hold生效。

---

# 84. Retention Policy Change

缩短保留期：

```text
TIGHTENING_PURGE
```

延长：

```text
RETENTION_EXTENSION
```

---

# 85. Policy Change Does Not Immediately Delete

激活新 policy后：

```text
new lifecycle evaluation
→ archive/purge plan
→ approvals/checks
```

---

# 86. No Retroactive Audit Rewrite

旧 Archive/Purge action保持其当时：

```text
policyVersionId
policyHash
```

---

# 87. Market Data Retention

Market Kline是：

```text
RESEARCH_SOURCE
OPERATIONAL_DURABLE
```

双重用途。

---

# 88. Closed Kline

可长期保留/归档。

---

# 89. Open Kline Runtime

属于：

```text
OPERATIONAL_EPHEMERAL
```

不需要长期保留历史版本，除非用于调试策略明确。

---

# 90. Market Archive

建议按：

```text
symbol
interval
UTC month
```

分区归档。

---

# 91. Market Archive Must Preserve

```text
OHLC
volumes
trade count
taker buy fields
openTime
closeTime
revision/source
closed flag
```

---

# 92. Market Gap Metadata

如归档期间存在历史 gap：

```text
must preserve quality metadata
```

不能假装连续。

---

# 93. Historical Dataset

已经冻结的 DatasetRevision：

```text
immutable
```

如其 underlying Kline源主表被 purge：

必须保证：

```text
DatasetRevision remains materialized
or references verified archive
```

---

# 94. Dataset Source Reference

可：

```text
archiveManifestRef
```

进入 provenance。

---

# 95. Trading Facts

以下默认属于：

```text
FINANCIAL_EXECUTION_FACT
```

```text
Order
Fill
Fee
Position
Trade completion
realized accounting facts
```

---

# 96. Trading Fact Purge

V1 默认：

```text
not automatically purged
```

除非部署 policy显式允许且满足长期保留要求。

---

# 97. Open/Recoverable Trading State

永久硬保护：

```text
no archive-only source removal
no purge
```

---

# 98. Closed Position

可成为：

```text
archive candidate
```

但其：

```text
Order / Fill / Fee / cost basis lineage
```

必须一起可解释。

---

# 99. Trading Archive Unit

推荐：

```text
Position-centric closed trade bundle
```

包含 references：

```text
Position
entry/exit Orders
Fills
Fee facts
origin StrategyVersion refs
Decision/Intent refs
```

---

# 100. No Partial Financial Purge

禁止：

```text
purge Fill
but keep Position realizedPnL without lineage
```

---

# 101. StrategyVersion

被任何：

```text
Position
Backtest
Shadow
Promotion
Research Evidence
```

引用时保护。

---

# 102. Champion StrategyVersion

默认：

```text
PERMANENT_REFERENCE
```

至少直到不再被任何治理/position引用。

---

# 103. Retired StrategyVersion

仍可能：

```text
manage exits
```

所以 open Position存在时不可归档到不可在线访问状态。

---

# 104. Strategy Definition Archive

未来可归档 payload，

但主库至少保留：

```text
stable identity
version
hash
status
critical definition ref
```

---

# 105. Research Data

分类：

```text
Backtest/Experiment results
= RESEARCH_DERIVED

HistoricalDataset
= RESEARCH_SOURCE

AI raw prompt/response
= RESEARCH_DERIVED + potentially sensitive
```

---

# 106. Research Retention

不同层级应不同：

```text
summary metrics
candidate evidence
raw detailed traces
AI prompts/responses
temporary intermediate artifacts
```

---

# 107. Promotion Evidence Protection

参与：

```text
Promotion Gate
Champion decision
```

的 research evidence必须：

```text
GOVERNANCE_RECORD
```

提升 retention。

---

# 108. Non-Promoted Research

可较早：

```text
archive/purge
```

由 policy决定。

---

# 109. Failed/Cancelled Research

中间 scratch数据可：

```text
SHORT
```

但最小 audit/provenance记录保留。

---

# 110. AI Prompt / Response Retention

必须独立于 Research Summary。

---

# 111. Raw AI Transcript

默认不进入：

```text
PERMANENT_REFERENCE
```

---

# 112. AI Research Memory

经筛选/发布的 memory：

```text
separate curated record
```

不能依赖所有 raw prompt永久存在。

---

# 113. AI Sensitive Content

Archive/Purge前仍需：

```text
12B secret detection/redaction policy
```

---

# 114. Third-Party AI Provider

QSP只能治理：

```text
its own retained copy
```

无法假装删除 provider端数据。

Provider retention需：

```text
external provider policy/config
```

单独记录。

---

# 115. Identity Metadata

`PrincipalAccount` 包含：

```text
principal key
displayName
email
status
```

---

# 116. Stable Identity

治理记录真正依赖：

```text
principalAccountId
actorId
```

而不是：

```text
email/displayName
```

---

# 117. AuditActorSnapshot

保持：

```text
immutable historical actor identity
```

但可以设计：

```text
de-identification projection
```

避免到处展示 personal metadata。

---

# 118. Personal Metadata Minimization

默认不要把：

```text
email
displayName
```

复制到每张业务表。

统一引用：

```text
principalAccountId
AuditActorSnapshot
```

---

# 119. Historical Display Name

如果业务审计要求保持当时显示名：

可以保留。

如果 deployment privacy policy允许 de-identification：

可将 human-readable display label替换为：

```text
De-identified User <opaque suffix>
```

但：

```text
actor identity continuity
permission/audit hash
governance lineage
```

不得破坏。

---

# 120. Pseudonymization

正式：

```text
PseudonymizedPrincipalRef
```

---

# 121. Pseudonymization Token

必须：

```text
stable within governed scope
non-reversible without separate mapping if mapping retained
```

---

# 122. V1 Simplification

推荐：

```text
opaque principalAccountId
```

本身作为低暴露标识。

不额外创建复杂 tokenization service，除非 deployment需要。

---

# 123. Privacy Action Type

正式：

```text
ACCESS_EXPORT
RECTIFY_METADATA
RESTRICT_PROCESSING
DE_IDENTIFY
DELETE_ELIGIBLE
```

---

# 124. No Automatic “Delete Everything”

Privacy request：

```text
must be evaluated
```

---

# 125. Privacy Action Request

```text
PrivacyActionRequest
├── privacyActionRequestId
├── actionType
├── principalAccountId nullable
├── subjectDescription
├── scope
├── reason
├── verificationStatus
├── status
├── requestedByActorSnapshotId
├── requestedAt
├── rowVersion
└── requestHash
```

---

# 126. Verification Status

```text
UNVERIFIED
VERIFIED
NOT_REQUIRED
FAILED
```

---

# 127. Verification

12F 不实现完整 data-subject identity verification产品。

但外部/用户发起的 privacy request必须有：

```text
verification evidence
```

---

# 128. Privacy Request Status

```text
DRAFT
VERIFYING
ANALYZING
READY
EXECUTING
COMPLETED
PARTIAL
DENIED
FAILED
CANCELLED
```

---

# 129. Privacy Scope

```text
PRINCIPAL_PROFILE
SECURITY_AUDIT
DOMAIN_AUDIT
RESEARCH_CONTENT
AI_TRANSCRIPTS
OBSERVABILITY_DATA
ALL_ELIGIBLE_QSP_DATA
```

---

# 130. Privacy Decision

```text
PrivacyDecision
├── requestId
├── assetType
├── action
├── decision
├── reasonCodes
├── holdRefs
├── integrityProtectionRefs
├── eligibleFields
├── ineligibleFields
├── policyVersionId
└── decisionHash
```

---

# 131. Privacy Decision Result

```text
ALLOW
PARTIAL
DENY
INDETERMINATE
```

---

# 132. DELETE_ELIGIBLE

只删除：

```text
eligible data
```

不是：

```text
all records mentioning principal
```

---

# 133. Protected Records

即使 privacy request存在，也默认不能删除必要的：

```text
financial execution facts
governance approvals
security audit
incident evidence
DR evidence
release/change approvals
```

直到对应 retention/hold政策允许。

---

# 134. De-identification Instead Of Deletion

对必须保留的审计记录，可优先：

```text
remove/minimize display metadata
keep opaque actor identity
```

若 policy允许。

---

# 135. No Audit Fabrication

不能：

```text
replace Human approval with SYSTEM
```

来实现去标识。

---

# 136. Rectification

`RECTIFY_METADATA` 允许改：

```text
current displayName
current email/contact metadata
```

不改历史：

```text
past decision
past permission set
past actor identity
```

---

# 137. Restrict Processing

```text
RESTRICT_PROCESSING
```

可：

```text
disable new non-essential research use
exclude from AI context
disable analytics projection
```

不影响必要：

```text
security
financial integrity
audit
incident investigation
```

---

# 138. Restriction Flag

```text
PrivacyProcessingRestriction
├── principalAccountId
├── scopes
├── reason
├── active
├── appliedAt
└── restrictionHash
```

---

# 139. AI Context Integration

若 principal有：

```text
RESEARCH_CONTENT processing restriction
```

Context Builder不得把其 personal metadata加入 AI。

---

# 140. ACCESS_EXPORT

导出技术上可提供：

```text
current profile
role history
user-attributable governance actions
eligible research content
privacy action history
```

---

# 141. Export Safety

不得包含：

```text
other users' private data
Secrets
credential material
internal security details beyond allowed scope
```

---

# 142. Privacy Export

```text
PrivacyExportPackage
├── exportId
├── requestId
├── principalAccountId
├── generatedAt
├── includedScopes
├── excludedScopes
├── artifactRef
├── checksum
├── expiresAt
└── exportHash
```

---

# 143. Export Storage

短期：

```text
secure temporary artifact storage
```

---

# 144. Export Expiry

必须：

```text
explicit
```

过期后删除 export package。

---

# 145. No Browser Permanent Archive

隐私 export不能永久暴露公开 URL。

---

# 146. External Log/Trace Privacy

QSP 可配置：

```text
retention
field minimization
```

但真正删除由外部 observability backend执行。

---

# 147. External Deletion Evidence

若执行 provider deletion：

记录：

```text
provider
scope
requestedAt
completedAt
provider result ref
```

不伪造成功。

---

# 148. Metrics Privacy

Metrics原则上：

```text
no principal IDs
no emails
no business high-cardinality identity
```

因此隐私删除通常不需要修改 metric samples。

---

# 149. Logs Privacy

日志应：

```text
prefer opaque IDs
avoid email/displayName
```

缩短 privacy surface。

---

# 150. Traces Privacy

同样：

```text
no personal payload
no email
no OIDC claims
```

---

# 151. Audit Retention

Security / Governance Audit：

默认：

```text
AUDIT_LONG_TERM
```

---

# 152. Audit Purge

只能由：

```text
explicit retention policy
+
no active hold
+
no active governance dependency
```

触发。

---

# 153. Audit De-identification

允许字段级政策：

```text
displayLabel
email snapshot
```

如不是完整性必需。

---

# 154. Audit Hash Impact

若 immutable audit hash覆盖 personal display metadata：

不能就地改写。

应采用：

```text
separate identity display projection
```

或：

```text
de-identification overlay
```

---

# 155. De-identification Overlay

推荐：

```text
AuditIdentityDisplayOverride
├── principalAccountId
├── displayMode
├── replacementLabel
├── reason
├── appliedAt
└── overrideHash
```

---

# 156. Historical Raw Audit

原始 immutable record保持不变，

UI默认根据 privacy policy显示：

```text
override/projection
```

---

# 157. Why

保持：

```text
audit hash
historical truth
```

同时减少：

```text
routine personal display exposure
```

---

# 158. Backup Interaction

12C Backup 是：

```text
point-in-time recovery artifact
```

不能为了普通 privacy request：

```text
edit backup in place
```

---

# 159. Existing Backup

隐私/retention action后：

```text
existing backups expire under backup retention
```

---

# 160. Restore From Older Backup

如果恢复包含已被生产系统删除/去标识的数据：

必须：

```text
replay DataLifecycleTombstone / PrivacyAction ledger
```

或重新应用 lifecycle actions。

---

# 161. Critical Requirement

否则 DR restore会：

```text
resurrect deleted/de-identified data
```

---

# 162. Lifecycle Tombstone

正式：

```text
DataLifecycleTombstone
├── tombstoneId
├── subjectType
├── subjectRefHash
├── actionType
├── scope
├── effectiveAt
├── policyVersionId
├── privacyRequestId nullable
├── holdReleaseRef nullable
└── tombstoneHash
```

---

# 163. Tombstone Stores No Deleted Payload

---

# 164. Tombstone Retention

长期：

```text
GOVERNANCE_RECORD
```

用于防止 restore resurrect。

---

# 165. Post-Restore Lifecycle Replay

12C Recovery Verification新增：

```text
apply/reconcile lifecycle tombstones newer than restore point
```

---

# 166. Tombstone Source

必须存于：

```text
separate durable governance repository
or replicated authoritative lifecycle ledger
```

V1可先：

```text
PostgreSQL + exported sidecar ledger with backups
```

但恢复到过去时需要恢复点后的 ledger来源。

---

# 167. V1 Practical Design

每次 lifecycle destructive action同时生成：

```text
append-only external lifecycle action journal
```

到 Archive/Backup governance repository。

---

# 168. Lifecycle Action Journal

```text
LifecycleActionJournalEntry
├── journalEntryId
├── actionType
├── subjectRefHash
├── scope
├── effectiveAt
├── policyVersionId
├── actorSnapshotRef
├── tombstoneHash
├── previousJournalHash nullable
└── journalHash
```

---

# 169. Hash Chain

可作为：

```text
integrity aid
```

不冒充 digital signature。

---

# 170. DR Integration

恢复时：

```text
restore DB
→ load external lifecycle journal after RestorePoint
→ identify post-restore purge/de-identification actions
→ reapply before normal cutover
```

---

# 171. Backup Retention Still Applies

Journal不要求永久保存完整被删除数据。

只保存：

```text
action metadata/tombstone
```

---

# 172. Privacy Restore Safety

如果无法确认 lifecycle journal完整：

```text
privacy/lifecycle verification INDETERMINATE
```

并阻止正常 DR cutover，若恢复会导致已删除个人数据重新上线。

---

# 173. Archive vs Backup

Archive：

```text
business lifecycle destination
```

Backup：

```text
recovery snapshot
```

Archive bundle可以比 Backup保存更久或更短。

二者政策独立。

---

# 174. Archive Backup

ArchiveRepository本身的 durability：

```text
deployment responsibility
```

可依赖 object store replication/versioning。

12F不再次对 archive做 QSP database backup。

---

# 175. Archive Deletion

Archive也受 retention。

最终 purge archive payload时：

```text
same hold / privacy / reference checks
```

---

# 176. Archive Manifest Retention

即使 payload删除：

可保留最小：

```text
manifest/tombstone metadata
```

证明发生过什么。

---

# 177. Archive Payload Purge

```text
ArchivePayloadPurgePlan
```

必须：

```text
Human-approved destructive policy
```

或预批准 policy automation。

---

# 178. Research Archive Query

Archive数据不是默认线上查询。

需要：

```text
explicit rehydration/query flow
```

避免主应用到处读对象存储。

---

# 179. No Archive Dependency In Live Hot Path

Live：

```text
must never require cold archive read
```

---

# 180. Market Hot Window

保留至少满足：

```text
active indicators warm-up
signal reconstruction
recovery lookback
trailing state rebuild
current research needs
```

中最大的 operational window。

---

# 181. Operational Minimum Retention

每个 asset可有：

```text
minimumOperationalRetention
```

Retention policy不能配置得更短。

---

# 182. Policy Validation

例如 Market Kline：

如果：

```text
hotRetention < required warmup/recovery window
```

则 policy invalid。

---

# 183. Strategy Runtime Dependency

Runtime不得因为清理历史：

```text
Indicator warmup不足
```

---

# 184. Account/Order Recovery Window

Order/Fill hot retention至少覆盖：

```text
exchange reconciliation history / recovery requirement
```

---

# 185. Incident Evidence

Open Incident引用的数据：

```text
GovernanceHold
```

自动保护。

---

# 186. Postmortem Evidence

Incident CLOSED 后是否继续长期保留：

由：

```text
AUDIT_LONG_TERM
```

策略。

---

# 187. Release / Deployment Records

默认：

```text
GOVERNANCE_RECORD
```

长期保留。

---

# 188. Backup / DR Records

同样：

```text
RECOVERY_RECORD
```

长期保留 metadata。

---

# 189. Observability Retention Integration

12D `ObservabilityRetentionPolicy` 与 12F统一 catalog。

---

# 190. Metrics

高频原始：

```text
HIGH_RESOLUTION_SHORT
```

rollup：

```text
LONG_TERM_ROLLUP
```

---

# 191. Logs

按：

```text
security
production runtime
research
debug
```

区分。

---

# 192. Debug Logs

默认：

```text
SHORT
```

---

# 193. Security Logs

较长，

但仍不等于 Audit source of truth。

---

# 194. Traces

默认：

```text
SHORT / STANDARD
```

不长期保留全 trace。

---

# 195. Local File Log Rotation

必须有：

```text
size/time rotation
max history
disk cap
```

---

# 196. Disk Safety

Retention不能让日志填满生产磁盘。

---

# 197. Archive Compression

可：

```text
gzip/zstd
```

具体实现配置。

---

# 198. Archive Encryption

生产：

```text
REQUIRED
```

由 repository/storage encryption满足。

---

# 199. No Fake Encryption Flag

与 12C一致。

---

# 200. Archive Access

最小权限：

```text
ARCHIVE_READ
ARCHIVE_WRITE
ARCHIVE_PURGE
```

---

# 201. RBAC

向 12A 增加：

```text
DATA_RETENTION_READ
DATA_RETENTION_MANAGE
ARCHIVE_READ_METADATA
ARCHIVE_EXECUTE
ARCHIVE_REHYDRATE
ARCHIVE_PURGE
PURGE_PLAN_CREATE
PURGE_EXECUTE
DATA_HOLD_CREATE
DATA_HOLD_RELEASE
PRIVACY_REQUEST_CREATE
PRIVACY_REQUEST_REVIEW
PRIVACY_ACTION_EXECUTE
PRIVACY_EXPORT
```

---

# 202. Human-Only

至少：

```text
DATA_RETENTION_MANAGE
ARCHIVE_PURGE
DATA_HOLD_CREATE
DATA_HOLD_RELEASE
PRIVACY_REQUEST_REVIEW
PRIVACY_ACTION_EXECUTE destructive
```

必须 HUMAN。

---

# 203. SYSTEM Lifecycle Worker

允许：

```text
evaluate
archive
execute pre-approved bounded purge
```

不能：

```text
change policy
release hold
override protection
approve privacy deletion
```

---

# 204. AI Boundary

AI可：

```text
summarize storage growth
suggest retention tuning
classify research artifact usefulness
draft privacy inventory explanation
```

不能：

```text
change retention policy
create/release hold
execute purge
approve privacy action
read archive secrets
```

---

# 205. Retention Policy Approval

生产 ACTIVE policy：

```text
HUMAN
DATA_RETENTION_MANAGE
```

---

# 206. Policy Activation

```text
DRAFT
→ validate
→ Human approve
→ ACTIVE
```

旧：

```text
ACTIVE → RETIRED
```

atomic。

---

# 207. Policy Validation

至少：

```text
all durable assets classified
no unknown asset
minimum operational retention satisfied
archive repository available if required
encryption requirement satisfied
hold system healthy
no secret asset class
purge rules not contradictory
```

---

# 208. Data Lifecycle Worker

```text
DataLifecycleWorker
```

职责：

```text
evaluate
build archive plan
archive
verify
build purge plan
execute approved purge
emit metrics/audit
```

---

# 209. Worker Isolation

不能运行在：

```text
Live trading critical executor
```

---

# 210. Resource Limits

配置：

```text
max batch
max rows/sec
max IO bandwidth if supported
schedule window
```

---

# 211. Backpressure

DB压力高时：

```text
pause lifecycle work
```

---

# 212. Production Priority

```text
Live > Recovery > Lifecycle Maintenance
```

---

# 213. Lifecycle Schedule

建议：

```text
off-peak / configurable
```

不依赖市场“闭市”概念，因为 crypto 24/7。

---

# 214. No Assume Quiet Market

必须根据：

```text
system load
```

动态/规则判断是否可运行 heavy archive。

---

# 215. Archive Snapshot Consistency

多表 bundle：

```text
consistent snapshot / stable cutoff
```

---

# 216. Financial Bundle

Position-centric archive：

必须确保：

```text
Position
Orders
Fills
Fees
refs
```

来自一致范围。

---

# 217. Cutoff

使用：

```text
closedAt <= cutoff
```

等明确业务条件。

---

# 218. Late Arriving Fact

如果 purge前出现：

```text
late Fill/reconciliation correction
```

必须重新：

```text
eligibility/reference check
```

---

# 219. No Stale Purge Plan

PurgePlan有：

```text
validUntil / source revision
```

或执行前强 revalidation。

---

# 220. Revalidation

至少重新检查：

```text
hold
reference protection
operational protection
source terminal state
archive verification
```

---

# 221. Archive Source Hash

可保存：

```text
selection hash / row content hash summary
```

但不要求全库 Merkle tree。

---

# 222. Data Purge Audit

必须记录：

```text
what asset type
which range
count
policy version
archive manifest refs
actor
reason
started/completed
```

不复制已删除 payload。

---

# 223. Privacy Audit

记录：

```text
request
decision per asset class
actions
denials/partial
export generation
restriction/de-identification
```

---

# 224. Privacy Request Confidentiality

Privacy request本身可能敏感。

UI/API仅授权：

```text
privacy/security admin
subject self-service scope if future
```

---

# 225. No Cross-User Export

导出必须 enforce：

```text
subject scope
```

---

# 226. Personal Data Inventory

```text
PersonalDataInventory
├── inventoryVersion
├── entries
├── generatedAt
└── inventoryHash
```

Entry：

```text
assetType
fields
personalDataClass
purpose
retentionRuleRef
deIdentificationPolicyRef
externalProcessors
```

---

# 227. External Processor

例如：

```text
OIDC provider
AI provider
observability backend
email/webhook notification provider
```

---

# 228. External Processor Metadata

只记录：

```text
provider/category
data categories
configured retention knowledge
contract/policy ref optional
```

不实现法律合同管理。

---

# 229. Data Purpose

可分类：

```text
AUTHENTICATION
SECURITY
TRADING_EXECUTION
FINANCIAL_ACCOUNTING
RESEARCH
SYSTEM_OPERATION
INCIDENT_RESPONSE
RECOVERY
USER_EXPERIENCE
```

---

# 230. Purpose Limitation

Research Context Builder不能因为数据存在就：

```text
automatically include all personal metadata
```

---

# 231. Data Minimization

原则：

```text
collect only fields needed
persist only fields needed
send only fields needed
retain only as long as needed
```

---

# 232. OIDC Claims

只持久化：

```text
subject
issuer
displayName optional
email optional
necessary metadata
```

不要保存完整 claim set。

---

# 233. IP Address

如果 HTTP logs记录：

```text
IP
```

应标：

```text
PERSONAL_METADATA
```

并设置 retention。

---

# 234. User-Agent

同样可能是 metadata。

---

# 235. Session Metadata

短期：

```text
OPERATIONAL_EPHEMERAL / SECURITY_RECORD
```

按 security policy。

---

# 236. Archive Search

V1不实现：

```text
global full-text query across all cold archive
```

---

# 237. Archive Catalog

保留 metadata：

```text
asset type
range
count
manifest
repository
retention
hold
```

---

# 238. Archive Catalog Query

UI可查。

---

# 239. No Raw Archive Browser Download

普通浏览器不直接：

```text
download sensitive archive bundle
```

---

# 240. Rehydration Export

需：

```text
ARCHIVE_REHYDRATE
```

并写 audit。

---

# 241. Archive Purge

高风险：

```text
HUMAN
ARCHIVE_PURGE
```

或预批准 policy严格自动化。

---

# 242. Archive Purge Hold Check

同样执行。

---

# 243. Archive Repository Outage

不影响 Live。

但：

```text
archive/purge pauses
alert
```

---

# 244. No Purge When Archive Required But Repository Down

---

# 245. Lifecycle Health

```text
LifecycleHealth
├── policyStatus
├── archiveRepositoryStatus
├── overdueArchiveCount
├── overduePurgeCount
├── failedRuns
├── holdSystemStatus
└── status
```

---

# 246. Lifecycle Health Status

```text
HEALTHY
DEGRADED
UNHEALTHY
UNKNOWN
```

---

# 247. Lifecycle Failure Does Not Auto Stop Live

除非：

```text
storage pressure threatens core operation
```

由 12D Capacity Incident / 10D safety处理。

---

# 248. Storage Pressure

如果 Retention failure导致：

```text
DB disk critical
```

应触发：

```text
capacity incident
```

而不是 lifecycle模块自己 kill trading。

---

# 249. Metrics

建议：

```text
qsp_data_lifecycle_evaluations_total{asset_type,result}
qsp_data_archive_runs_total{asset_type,result}
qsp_data_archive_records_total{asset_type}
qsp_data_archive_bytes_total{asset_type}
qsp_data_purge_runs_total{asset_type,result}
qsp_data_purged_records_total{asset_type}
qsp_data_hold_active{type}
qsp_data_privacy_requests_total{action,status}
qsp_data_archive_repository_errors_total{reason}
qsp_data_lifecycle_backlog{asset_type,state}
```

---

# 250. No Principal Metric Tag

隐私 request metrics禁止：

```text
principalAccountId
email
```

---

# 251. Alerts

至少：

```text
RETENTION_POLICY_INVALID
ARCHIVE_OVERDUE
ARCHIVE_VERIFICATION_FAILED
ARCHIVE_REPOSITORY_UNAVAILABLE
PURGE_RUN_FAILED
LIFECYCLE_BACKLOG_HIGH
LEGAL_HOLD_EVALUATION_FAILED
PRIVACY_ACTION_FAILED
PRIVACY_EXPORT_EXPIRED_NOT_DELETED
LIFECYCLE_JOURNAL_WRITE_FAILED
RESTORE_PRIVACY_REPLAY_INCOMPLETE
DATA_STORAGE_PRESSURE
```

---

# 252. Journal Failure

任何 destructive action：

```text
if external lifecycle journal write required and fails
→ fail closed before purge/de-identification completion
```

---

# 253. Why

防止未来 DR：

```text
resurrect data
```

却没有 tombstone证据。

---

# 254. Archive Manifest Security

Manifest可包含：

```text
schema/table/range metadata
```

属于内部敏感。

不公开互联网。

---

# 255. Archive Integrity Failure

任何 checksum mismatch：

```text
do not purge source
open incident
```

---

# 256. Privacy Action Failure

如果部分完成：

```text
PARTIAL
```

并明确：

```text
completed scopes
failed scopes
next action
```

---

# 257. No False Completed

不能因为：

```text
QSP DB删除完成
```

就声称：

```text
all external processors deleted
```

---

# 258. External Processor Status

```text
NOT_APPLICABLE
REQUESTED
CONFIRMED
FAILED
UNKNOWN
```

---

# 259. Privacy Completion

如果 policy要求外部 processor确认：

必须：

```text
all required CONFIRMED
```

否则：

```text
PARTIAL / INDETERMINATE
```

---

# 260. Privacy Data Export Format

推荐：

```text
JSON + manifest
```

UTF-8、stable field names。

---

# 261. Export Manifest

```text
PrivacyExportManifest
├── requestId
├── subjectRef
├── generatedAt
├── includedScopes
├── excludedScopes
├── fileEntries
├── checksum
└── manifestHash
```

---

# 262. Export Encryption

生产：

```text
encrypted at rest
```

传输通过：

```text
authenticated HTTPS
```

---

# 263. Export Download Authorization

一次性/短期：

```text
authorized session
```

---

# 264. No Public Pre-Signed URL By Default

若外部 object store必须使用 URL：

```text
short expiry
single-purpose
audit
```

---

# 265. Export Deletion

过期后：

```text
automatic purge
```

---

# 266. Frontend Pages

新增：

```text
System / Data Lifecycle
System / Archive Catalog
System / Retention Policies
System / Data Holds
Security / Privacy Requests
```

---

# 267. Data Lifecycle Overview

展示：

```text
active policy
policy version/hash
archive repository health
archive backlog
purge backlog
active holds
last successful archive
last successful purge
privacy action backlog
```

---

# 268. Retention Policy UI

展示：

```text
asset type
classification
hot retention
archive after
purge after
archive required
minimum operational retention
holds
```

---

# 269. No Direct Period Edit On Active Policy

修改：

```text
new DRAFT version
```

---

# 270. Archive Catalog UI

展示：

```text
asset type
range
record count
manifest hash
verification
repository
retention
hold state
```

---

# 271. No Raw Payload Preview By Default

敏感 Archive metadata页不显示：

```text
rows
AI prompt body
PII content
```

---

# 272. Purge Preview

必须：

```text
estimated count
scope/range
retention rule
archive verification
holds
protected refs
```

---

# 273. Destructive Confirmation

Human执行：

```text
exact planHash
```

---

# 274. Privacy Request UI

展示：

```text
action
subject
verification
scope
decision by asset type
holds
protected records
status
external processors
```

---

# 275. Privacy UI Language

必须区分：

```text
Deleted
De-identified
Restricted
Retained due to integrity/governance requirement
Pending external processor
```

---

# 276. No False “All Data Deleted”

---

# 277. Data Hold UI

展示：

```text
scope
reason
issuedBy
issuedAt
status
release actor
```

---

# 278. Hold Release Warning

明确：

```text
release enables future lifecycle processing
but does not immediately delete
```

---

# 279. SSE

可：

```text
LifecycleRunUpdated
ArchiveRunUpdated
PurgeRunUpdated
PrivacyRequestUpdated
DataHoldUpdated
```

只 projection。

---

# 280. Public API

建议：

```text
GetDataInventoryQuery
GetActiveRetentionPolicyQuery
ListRetentionPolicyVersionsQuery
CreateRetentionPolicyDraftCommand
ValidateRetentionPolicyCommand
ActivateRetentionPolicyCommand

RunLifecycleEvaluationCommand
ListLifecycleEvaluationsQuery

CreateArchivePlanCommand
StartArchiveRunCommand
GetArchiveRunQuery
ListArchiveBundlesQuery
VerifyArchiveBundleCommand
CreateArchiveRehydrationRequestCommand
StartArchiveRehydrationCommand

CreatePurgePlanCommand
ApprovePurgePlanCommand
StartPurgeRunCommand
GetPurgeRunQuery

CreateDataHoldCommand
ReleaseDataHoldCommand
ListDataHoldsQuery

CreatePrivacyActionRequestCommand
VerifyPrivacyActionRequestCommand
AnalyzePrivacyActionCommand
ApprovePrivacyActionCommand
ExecutePrivacyActionCommand
GetPrivacyActionRequestQuery
CreatePrivacyExportCommand
GetPrivacyExportStatusQuery
```

---

# 281. No Generic Delete API

永久禁止：

```text
DELETE /api/data?table=...
```

---

# 282. No User SQL

Lifecycle APIs不接受：

```text
SQL
table name arbitrary
where clause arbitrary
```

---

# 283. Typed Asset Registry

只能处理：

```text
registered DataAssetType
```

---

# 284. Lifecycle Event

建议：

```text
RetentionPolicyActivatedEvent
ArchiveCompletedEvent
ArchiveVerificationFailedEvent
PurgeCompletedEvent
DataHoldCreatedEvent
DataHoldReleasedEvent
PrivacyActionCompletedEvent
LifecycleTombstoneCreatedEvent
```

---

# 285. No Domain Replay From Purge Event

例如：

```text
PurgeCompletedEvent
```

不得触发 Live状态变化。

---

# 286. Persistence Tables

建议：

```text
data_asset_descriptor
retention_policy
retention_policy_version
retention_rule
archive_policy
lifecycle_evaluation
archive_run
archive_bundle
archive_manifest_ref
archive_verification_result
purge_plan
purge_run
data_hold
privacy_action_request
privacy_decision
privacy_processing_restriction
privacy_export
audit_identity_display_override
data_lifecycle_tombstone
lifecycle_action_journal_ref
data_lifecycle_audit
```

---

# 287. Archive Payload Not In PostgreSQL

只存：

```text
refs / manifest hashes / lifecycle metadata
```

---

# 288. Privacy Export Bytes Not In PostgreSQL

同样只存 ref/hash/status。

---

# 289. Immutability

以下一旦完成：

```text
ArchiveManifest
ArchiveBundle
PrivacyDecision
LifecycleTombstone
LifecycleActionJournalEntry
```

immutable。

---

# 290. PurgePlan

批准后 immutable。

---

# 291. Policy Hash

canonical：

```text
asset rules
periods
hold behavior
archive policies
privacy policies
minimums
```

---

# 292. Duration Encoding

使用：

```text
ISO-8601 duration / explicit Duration
```

---

# 293. Calendar Retention

如有：

```text
N calendar years
```

需独立 typed semantics。

不要用：

```text
years * 365 days
```

偷偷近似。

---

# 294. V1 Recommendation

优先使用：

```text
Duration
```

如部署法规要求 calendar semantics：

```text
CalendarRetentionPeriod
```

显式实现。

---

# 295. Timezone

Lifecycle execution：

```text
UTC
```

---

# 296. Retention Boundary

明确：

```text
eligible when anchorTime < cutoff
```

或：

```text
<=
```

必须全局一致。

V1 建议：

```text
anchorTime < cutoff
```

避免边界重复。

---

# 297. Cutoff

```text
cutoff = evaluationTime - retentionDuration
```

---

# 298. Idempotency

同一记录：

```text
purged once
archived once per archive version
```

---

# 299. Tombstone Prevents Re-processing

已 PURGED：

```text
lifecycle query excludes
```

---

# 300. Concurrent Lifecycle Runs

同 asset/range：

```text
one active archive/purge owner
```

---

# 301. Locking

可使用：

```text
lifecycle lease
PostgreSQL advisory/row lock
```

---

# 302. Lease Expiry

worker crash后：

```text
recoverable
```

---

# 303. Restart

Archive/Purge Run：

```text
resume from checkpoint
```

---

# 304. No Delete On Uncertain Resume

恢复 worker先：

```text
verify previous archive/checkpoint
```

---

# 305. Retention Query Performance

为 anchor字段建立：

```text
index
```

必要时。

---

# 306. Large Market Table

优先：

```text
range scans by time
```

---

# 307. Vacuum / Analyze

大量 purge后：

```text
operational maintenance
```

可调度。

不能在 Live critical transaction里执行。

---

# 308. Table Bloat

12D metrics可增加：

```text
estimated table bloat
dead tuples
```

如可行。

---

# 309. Archive Backlog

定义：

```text
eligible-but-not-archived count/age
```

---

# 310. Purge Backlog

定义：

```text
eligible-but-not-purged count/age
```

---

# 311. SLO

可定义 internal lifecycle objective：

```text
Archive Backlog Age
Privacy Request Processing Age
```

但不自动删除/approve。

---

# 312. Incident Integration

以下可创建 12D Incident：

```text
archive verification corruption
lifecycle journal failure
privacy restore replay incomplete
storage pressure
repeated purge failure
```

---

# 313. Incident Hold

Incident创建后可自动请求：

```text
GovernanceHold
```

保存相关 evidence。

---

# 314. Auto Hold

可允许 SYSTEM：

```text
create restrictive hold
```

因为 hold只减少删除权限。

---

# 315. Auto Hold Release

禁止。

必须 Human。

---

# 316. Privacy Incident

错误删除/错误暴露：

```text
SECURITY / DATA GOVERNANCE incident
```

---

# 317. No Attempt To Hide Error

若错误 purge：

必须：

```text
Incident
Audit
Recovery analysis
```

不能修改日志掩盖。

---

# 318. Archive Corruption

Source尚未 purge：

```text
re-archive
```

Source已 purge：

```text
incident
attempt replica/repository recovery
```

---

# 319. Archive Is Not Backup

若 archive本身损坏：

12C backup可能含源数据，

但恢复它需：

```text
DR/isolated recovery
```

不能直接把 backup当 archive替代。

---

# 320. Privacy and Backup Conflict

原则：

```text
do not mutate immutable backup in place
```

通过：

```text
retention expiration
restricted access
post-restore tombstone replay
```

处理。

---

# 321. Privacy and Audit Conflict

原则：

```text
preserve minimum governance identity
minimize display metadata
use overlay/projection where possible
```

---

# 322. Privacy and Financial Facts

原则：

```text
do not alter economics
do not alter execution identity
remove unnecessary personal metadata around the fact
```

---

# 323. Privacy and AI Research

原则：

```text
raw transcript shorter retention
curated research artifact independent
exclude personal metadata by default
```

---

# 324. Privacy and Observability

原则：

```text
don't put personal data in metrics
minimize logs/traces
short retention
external provider governance
```

---

# 325. Data Lifecycle Runbooks

必须生成：

```text
docs/runbooks/DATA-RETENTION-OPERATIONS.md
docs/runbooks/ARCHIVE-VERIFY-AND-REHYDRATE.md
docs/runbooks/DATA-PURGE.md
docs/runbooks/DATA-HOLD.md
docs/runbooks/PRIVACY-ACTION.md
docs/runbooks/POST-RESTORE-LIFECYCLE-REPLAY.md
```

---

# 326. DATA-RETENTION-OPERATIONS Runbook

至少：

```text
inspect active policy
validate policy
inspect backlog
check archive repository
run lifecycle evaluation
review protected data
handle failed archive/purge
check storage pressure
```

---

# 327. ARCHIVE-VERIFY-AND-REHYDRATE

至少：

```text
select exact manifest
verify checksum
verify schema/version
create read-only rehydration
never write directly into Live tables
create HistoricalDataset provenance when applicable
```

---

# 328. DATA-PURGE

至少：

```text
exact plan
policy/hash
retention cutoff
archive verification
hold check
reference protection
operational protection
fresh revalidation
bounded batches
journal/tombstone
audit
post-run verification
```

---

# 329. DATA-HOLD

至少：

```text
create hold
scope
reason
inspect affected lifecycle actions
release hold
why release does not instantly purge
```

---

# 330. PRIVACY-ACTION

至少：

```text
verify request
resolve scope
inventory personal data
classify protected records
export/rectify/restrict/de-identify/delete eligible
track external processors
record partial/denied reasons
never claim total deletion falsely
```

---

# 331. POST-RESTORE-LIFECYCLE-REPLAY

至少：

```text
identify RestorePoint
load lifecycle journal newer than RestorePoint
verify journal hash chain
apply tombstones/de-identification restrictions
verify no prohibited resurrection
record recovery evidence
block cutover if indeterminate
```

---

# 332. Test Strategy

必须覆盖：

```text
asset registry completeness
classification
policy versioning
policy validation
retention boundaries
archive manifest
checksum
archive idempotency
rehydration
purge eligibility
hold
reference protection
operational protection
batch purge
resume/restart
privacy requests
de-identification
audit overlays
external processor tracking
backup interaction
tombstone/journal
post-restore replay
RBAC
AI boundary
observability
persistence
concurrency
Testcontainers
```

---

# 333. Test — Unknown Durable Table

without descriptor：

```text
policy validation fails
```

---

# 334. Test — Secret Asset

cannot be archived。

---

# 335. Test — Policy Version Immutable

ACTIVE version不能编辑。

---

# 336. Test — New Policy Version

old lifecycle action仍引用旧 hash。

---

# 337. Test — One Active Policy

DB/application constraint。

---

# 338. Test — Operational Minimum

policy shorter than warmup/recovery window rejected。

---

# 339. Test — Retention Boundary

exact cutoff deterministic。

---

# 340. Test — Non-Terminal Asset

not purge eligible。

---

# 341. Test — Open Position Protection

StrategyVersion/Order/Fill cannot purge。

---

# 342. Test — Deep Hold Position Protection

same。

---

# 343. Test — Pending Exit Protection

same。

---

# 344. Test — UNKNOWN Order Protection

cannot archive away required recovery data。

---

# 345. Test — Current Champion Evidence

protected。

---

# 346. Test — Open Incident Evidence

held/protected。

---

# 347. Test — Archive Manifest Hash

deterministic。

---

# 348. Test — Archive Payload Tamper

verification fails。

---

# 349. Test — Record Count Mismatch

verification fails。

---

# 350. Test — Archive Partial

no source purge。

---

# 351. Test — Archive Required

purge denied without verified archive。

---

# 352. Test — Archive Retry

no duplicate logical bundle conflict。

---

# 353. Test — Archive Repository Down

archive/purge pause; Live unaffected。

---

# 354. Test — Archive No Secret Sentinel

absent。

---

# 355. Test — Rehydrate Read-Only

cannot target Live tables。

---

# 356. Test — Market Rehydrate

values/order preserved。

---

# 357. Test — Dataset Provenance

archive manifest ref recorded。

---

# 358. Test — Purge Plan Immutable

after approval。

---

# 359. Test — Purge Human Approval

required for destructive production plan。

---

# 360. Test — SYSTEM Purge

only pre-approved bounded plan。

---

# 361. Test — AI Purge

DENY。

---

# 362. Test — Hold Prevents Purge

pass。

---

# 363. Test — Hold Added After Plan

execution recheck blocks purge。

---

# 364. Test — Hold Release Human Only

pass。

---

# 365. Test — Auto Hold

allowed reduce-only。

---

# 366. Test — Auto Hold Release

DENY。

---

# 367. Test — Reference Becomes Active After Plan

revalidation blocks affected rows。

---

# 368. Test — Late Fill Before Purge

revalidation protects financial lineage。

---

# 369. Test — Batch Purge

bounded transaction。

---

# 370. Test — Worker Crash

resume safely。

---

# 371. Test — Already Purged Row

idempotent。

---

# 372. Test — Market Archive Partitioning

symbol/interval/time range correct。

---

# 373. Test — Market Gap Metadata

preserved。

---

# 374. Test — Frozen HistoricalDataset

remains reproducible after source purge。

---

# 375. Test — Financial Lineage

cannot purge Fill while keeping dependent Position without archive lineage。

---

# 376. Test — Retired Strategy With Open Position

protected。

---

# 377. Test — Promotion Research Evidence

retention elevated。

---

# 378. Test — Failed Research Scratch

eligible per policy but audit remains。

---

# 379. Test — AI Raw Transcript

shorter policy independent of curated memory。

---

# 380. Test — AI Secret Detection

sentinel never archived as permitted research payload。

---

# 381. Test — External AI Deletion Unknown

Privacy request cannot claim COMPLETED if required confirmation missing。

---

# 382. Test — Principal Metadata Rectification

current profile updates。

---

# 383. Test — Historical Decision Unchanged

pass。

---

# 384. Test — Audit Actor Identity Stable

pass。

---

# 385. Test — De-identification Overlay

UI label changes; raw audit hash unchanged。

---

# 386. Test — Privacy DELETE_ELIGIBLE

only eligible assets removed。

---

# 387. Test — Financial Fact Protected

privacy request does not alter economics。

---

# 388. Test — Governance Approval Protected

not deleted while required。

---

# 389. Test — Processing Restriction

AI context excludes restricted metadata。

---

# 390. Test — Privacy Export Scope

no cross-user data。

---

# 391. Test — Privacy Export Secret Sentinel

absent。

---

# 392. Test — Privacy Export Expiry

artifact deleted after expiry。

---

# 393. Test — Metrics No Personal IDs

pass。

---

# 394. Test — Logs Minimize Personal Metadata

policy test。

---

# 395. Test — Trace No Email/OIDC Claims

pass。

---

# 396. Test — Existing Backup Not Mutated

pass。

---

# 397. Test — Tombstone Created

destructive action writes tombstone。

---

# 398. Test — External Journal Created

before completion。

---

# 399. Test — Journal Failure

destructive action fail closed。

---

# 400. Test — Restore Older Backup

post-restore tombstone replay removes/restricts resurrected data。

---

# 401. Test — Incomplete Journal

DR verification INDETERMINATE / cutover blocked。

---

# 402. Test — Hash Chain

journal tamper detected。

---

# 403. Test — Archive Payload Final Purge

hold/reference checks applied。

---

# 404. Test — Active Archive Hold

payload not deleted。

---

# 405. Test — No Archive Read On Live Path

architecture test。

---

# 406. Test — Hot Market Window

satisfies indicator warmup/recovery minimum。

---

# 407. Test — Account Recovery Window

Order/Fill hot retention valid。

---

# 408. Test — Incident Auto Hold

evidence protected。

---

# 409. Test — Lifecycle Repository Outage

core app continues。

---

# 410. Test — Storage Pressure

12D incident integration works。

---

# 411. Test — Policy Approval Human Only

AI/AUTOMATION denied。

---

# 412. Test — Data Hold Human Release

pass。

---

# 413. Test — Privacy Review Human Only

pass。

---

# 414. Test — Lifecycle Worker Resource Isolation

not Live executor。

---

# 415. Test — Heavy Archive Backpressure

pauses under DB load policy。

---

# 416. Test — Archive Consistent Cutoff

multi-table financial bundle coherent。

---

# 417. Test — No Stale Purge Plan

fresh revalidation。

---

# 418. Test — Purge Audit Has No Deleted Payload

pass。

---

# 419. Test — No Generic Delete API

route absent。

---

# 420. Test — No Arbitrary SQL

pass。

---

# 421. Test — Typed Asset Only

unknown table/asset rejected。

---

# 422. Test — One Lifecycle Lease

concurrent overlapping runs prevented。

---

# 423. Test — Lease Recovery

worker crash recoverable。

---

# 424. Test — Retention Duration Canonicalization

deterministic。

---

# 425. Test — Calendar Period Not Approximated

if supported。

---

# 426. Test — UTC

all lifecycle cutoffs stable。

---

# 427. Test — Archive/Purge Metrics Cardinality

no principal/bundle IDs tags。

---

# 428. Test — Privacy Metrics Cardinality

no PII tags。

---

# 429. Test — Archive Verification Incident

created on corruption。

---

# 430. Test — Partial Privacy Action

accurate state。

---

# 431. Test — External Processor Failed

not false-complete。

---

# 432. Test — Frontend No Raw Archive Payload

default UI。

---

# 433. Test — Frontend No False Delete Language

correct labels。

---

# 434. Test — Hold Release UI

does not imply immediate purge。

---

# 435. Architecture Tests

必须断言：

```text
Live Runtime does not depend on ArchiveRepository
Trading hot path does not query cold archive
AI module cannot execute purge
Research Orchestrator cannot change retention policy
Data lifecycle module cannot enable/disable Live
Data lifecycle module cannot mutate Order/Fill economics
Data lifecycle module cannot mutate StrategyDecision
Purge API cannot accept arbitrary SQL/table names
SecretMaterial cannot enter Archive serialization
Privacy action cannot rewrite immutable financial facts
Archive rehydration cannot target production live tables
Redis is not archive authority
```

---

# 436. PostgreSQL Testcontainers

覆盖：

```text
policy versioning
one active policy
asset descriptor completeness
archive run state
archive manifest refs
purge plan/run
holds
privacy request/decision
processing restrictions
de-identification overlays
tombstones
journal refs
lifecycle audit
concurrency
restart/checkpoint recovery
```

---

# 437. Archive Integration Test

至少自动执行：

```text
seed closed eligible records
→ lifecycle evaluation
→ archive
→ checksum verify
→ source purge
→ rehydrate read-only
→ compare semantic records
```

---

# 438. Privacy Restore Integration Test

必须：

```text
create personal metadata
→ backup at T0
→ privacy de-identification/delete at T1
→ lifecycle journal/tombstone
→ restore T0 in isolated DB
→ replay T1 journal
→ verify prohibited data not resurrected
```

---

# 439. Performance Requirements

Lifecycle工作不得影响 Live hot path。

要求：

```text
streaming archive
bounded batch purge
paged scans
indexed retention anchor
bounded memory
bounded process/file output
DB load backpressure
configurable schedule
```

---

# 440. No Whole Archive In Memory

---

# 441. Compression Streaming

---

# 442. Export Streaming

Privacy export大文件：

```text
stream
```

---

# 443. Hash Streaming

SHA-256计算：

```text
streaming
```

---

# 444. Archive Manifest Generation

不要求先把全部 rows加载内存。

---

# 445. Lifecycle Worker Timeout

每批：

```text
bounded
```

---

# 446. Long Archive

使用：

```text
background run
status query/SSE
```

---

# 447. Runbooks

Codex 必须生成：

```text
docs/runbooks/DATA-RETENTION-OPERATIONS.md
docs/runbooks/ARCHIVE-VERIFY-AND-REHYDRATE.md
docs/runbooks/DATA-PURGE.md
docs/runbooks/DATA-HOLD.md
docs/runbooks/PRIVACY-ACTION.md
docs/runbooks/POST-RESTORE-LIFECYCLE-REPLAY.md
```

---

# 448. Implementation Tasks

## Task 1 — Data Inventory

实现：

```text
DataAssetType
DataAssetDescriptor
DataInventoryCatalog
classification validation
```

## Task 2 — Retention Domain

实现：

```text
RetentionPolicy
RetentionPolicyVersion
RetentionRule
RetentionClass
LifecycleState
```

## Task 3 — Policy Validation

实现：

```text
minimum operational retention
asset completeness
archive dependency
hold system
secret exclusion
```

## Task 4 — Lifecycle Evaluation

实现 bounded candidate scan。

## Task 5 — Archive Domain

实现：

```text
ArchivePolicy
ArchivePlan
ArchiveRun
ArchiveBundle
ArchiveManifest
ArchiveEntry
```

## Task 6 — Archive Repository

实现：

```text
LOCAL_FILESYSTEM
EXTERNAL_OBJECT_STORE SPI
```

复用 12B SecretProvider。

## Task 7 — Archive Verification

实现：

```text
checksum
record count
range/schema
decode sample
```

## Task 8 — Rehydration

实现 read-only / dataset materialization flow。

## Task 9 — Purge Domain

实现：

```text
PurgeEligibility
PurgePlan
PurgeRun
batch/checkpoint/idempotency
```

## Task 10 — Reference Protection

为 Strategy/Trading/Incident/Release/Research建立 typed protection adapters。

## Task 11 — Operational Protection

保护所有 active runtime state。

## Task 12 — Data Holds

实现：

```text
LegalHold
GovernanceHold
scope
release
fresh recheck
```

## Task 13 — Privacy Inventory

实现 PersonalDataInventory。

## Task 14 — Privacy Actions

实现：

```text
ACCESS_EXPORT
RECTIFY_METADATA
RESTRICT_PROCESSING
DE_IDENTIFY
DELETE_ELIGIBLE
```

## Task 15 — De-identification Overlay

实现 AuditIdentityDisplayOverride 等 projection。

## Task 16 — Privacy Export

实现：

```text
secure temporary artifact
manifest
checksum
expiry
```

## Task 17 — External Processor Tracking

实现 provider action status。

## Task 18 — Backup/DR Integration

实现：

```text
LifecycleTombstone
LifecycleActionJournal
post-restore replay
```

并为 12C提供 verification hook。

## Task 19 — Research / AI Integration

实现 raw transcript / curated memory分离 retention、processing restriction。

## Task 20 — Observability Integration

实现 logs/traces/metrics retention policy bridge。

## Task 21 — Lifecycle Worker

实现：

```text
resource isolation
backpressure
scheduling
leases
restart
```

## Task 22 — RBAC

扩展 12A permissions / Human-only rules。

## Task 23 — Persistence

Flyway + jOOQ实现第 286 节。

## Task 24 — Frontend

实现 lifecycle/archive/policy/hold/privacy pages。

## Task 25 — Metrics / Alerts

实现第 249～251 节。

## Task 26 — Runbooks

生成第 447 节全部文件。

## Task 27 — Tests

完成全部 test matrix。

---

# 449. Production Policy Validation Checklist

Production Active Retention Policy至少验证：

```text
every durable asset classified
no Secret asset
trading financial facts have explicit retention
audit records have explicit retention
identity personal fields classified
AI transcript policy explicit
research memory policy explicit
Market hot window >= runtime warmup/recovery requirement
Order/Fill hot window >= reconciliation/recovery requirement
active Position dependencies protected
Champion/promotion evidence protected
Incident evidence protected
Backup/DR metadata protected
archive repository encrypted if required
archive repository credential valid
hold subsystem healthy
lifecycle journal available
post-restore replay configured
```

---

# 450. Suggested Default Policy Shape

不是固定时间，只定义相对策略类型：

```text
Market Closed Kline
→ HOT operational window
→ ARCHIVE
→ optional final purge much later

Order / Fill / Fee
→ FINANCIAL_LONG_TERM
→ archive only when all dependent Positions closed
→ no automatic V1 purge by default

Position
→ active states permanently HOT
→ CLOSED may archive with complete lineage

StrategyVersion
→ keep while referenced
→ governance-important versions long-term

Backtest / Experiment detailed trace
→ RESEARCH_ARCHIVABLE

Promotion evidence
→ AUDIT_LONG_TERM

AI raw prompt/response
→ shorter policy
→ curated Research Memory separate

Security / Governance Audit
→ AUDIT_LONG_TERM

Metrics / Traces
→ short/rollup external retention

Logs
→ bounded retention by class

Backup
→ governed by QSP-12C

Archive manifests / tombstones / lifecycle journal
→ long-term governance metadata
```

---

# 451. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Data Inventory:
- asset types:
- classification:
- sensitivity:
- personal-data classes:
- completeness validation:

Retention:
- classes:
- policy:
- versioning:
- rules:
- anchor semantics:
- minimum operational retention:
- policy activation:

Lifecycle:
- states:
- evaluation:
- batching:
- leases:
- restart:
- backpressure:

Archive:
- policy:
- bundle:
- manifest:
- checksum:
- repository:
- encryption:
- verification:
- idempotency:

Rehydration:
- read-only:
- historical dataset:
- provenance:
- no Live write:

Purge:
- eligibility:
- reference protection:
- operational protection:
- plan:
- Human approval:
- batch execution:
- checkpoint:
- audit:

Data Holds:
- legal:
- governance:
- scope:
- release:
- fresh execution recheck:

Privacy:
- personal data inventory:
- request lifecycle:
- access export:
- rectification:
- restriction:
- de-identification:
- delete-eligible:
- external processors:
- partial/denied semantics:

Identity:
- personal metadata minimization:
- audit display overlay:
- stable actor identity:

AI / Research:
- raw transcript retention:
- curated memory:
- privacy restriction:
- secret scanning:

Backup / DR:
- tombstones:
- lifecycle journal:
- post-restore replay:
- resurrection prevention:

Observability:
- logs:
- traces:
- metrics:
- external provider retention:

RBAC:
- permissions:
- Human-only:
- SYSTEM worker:
- AI boundary:

Persistence:
- ...

Frontend:
- ...

Metrics / Alerts:
- ...

Runbooks:
- DATA-RETENTION-OPERATIONS.md
- ARCHIVE-VERIFY-AND-REHYDRATE.md
- DATA-PURGE.md
- DATA-HOLD.md
- PRIVACY-ACTION.md
- POST-RESTORE-LIFECYCLE-REPLAY.md

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- jurisdiction-specific legal compliance engine
- automated legal-obligation determination
- enterprise DLP
- eDiscovery
- consent management
- cloud-vendor object-store implementation
- cryptographic erasure
- multi-tenant data residency
- third-party provider automatic deletion APIs
- full data warehouse/lakehouse
- global archive full-text search

TODO:
- ...

Blockers:
- ...
```

---

# 452. Acceptance Criteria

完成后必须满足：

1. Retention ≠ Backup。
2. Archive ≠ Backup。
3. Archive ≠ Delete。
4. Purge ≠ Archive。
5. Purge ≠ Anonymize。
6. De-identification ≠ Secret redaction。
7. Personal Data ≠ Secret。
8. Audit immutability不等于无限保留每个显示字段。
9. Trading Fact ≠ User Profile metadata。
10. Identity key ≠ Display Name。
11. Archive Restore ≠ DR。
12. Rehydration ≠ Live recovery。
13. Legal Hold ≠ Retention Policy。
14. Retention expiry ≠ instant deletion。
15. Privacy Request ≠ automatic deletion。
16. Logs retention ≠ Audit retention。
17. Data minimization不破坏required evidence。
18. open/recoverable trading facts不可purge。
19. Position lineage不破坏。
20. Order/Fill recovery identity保留。
21. referenced StrategyVersion不可purge。
22. Champion/Promotion lineage可解释。
23. Audit actor identity稳定。
24. display/email变更不改历史身份。
25. Secret plaintext不进archive。
26. policy versioned。
27. policy change不改历史action。
28. archive可验证。
29. manifest精确描述scope/schema。
30. archive-first purge要求verification。
31. Redis不是archive authority。
32. Backup不就地修改。
33. Privacy action可audit。
34. Privacy action不改交易事实。
35.不改Order/Fill economics。
36.不删除必要approval/audit lineage。
37. AI不能approve purge/privacy。
38. Automation不能override destructive governance。
39. lifecycle worker bounded/restartable。
40. purge idempotent。
41. archive idempotent。
42. UTC/Instant。
43. archive credential用12B。
44. lifecycle不进Live transaction。
45. PostgreSQL是lifecycle metadata source。
46. ArchiveRepository是purge后archive payload authority。
47. DataAssetType完整。
48. classification完整。
49. sensitivity完整。
50. personal data class完整。
51. Secret独立。
52. DataAssetDescriptor完成。
53. inventory catalog完整。
54. unknown durable asset使validation fail。
55. RetentionClass完成。
56. no hardcoded retention durations。
57. RetentionPolicy完成。
58. version完成。
59. one ACTIVE policy。
60. rule完成。
61. retention anchors typed。
62. non-terminal asset默认不purge。
63. lifecycle states完整。
64. lifecycle evaluation完成。
65. scans bounded/indexed。
66. reference protection完成。
67. operational protection完成。
68. purge fail-closed。
69. ArchivePolicy完成。
70. ArchiveBundle完成。
71. ArchiveManifest完成。
72. ArchiveEntry完成。
73. SHA-256 integrity完成。
74. authenticity limitation明确。
75. ArchiveRepository完成。
76. production off-DB/encrypted。
77. no Secret archive。
78. ArchiveRun完成。
79. status完整。
80. idempotent retry完成。
81. verification完整。
82. PARTIAL不purge。
83. rehydration完成。
84. rehydration不能写Live tables。
85. HistoricalDataset integration完成。
86. PurgePlan完成。
87. destructive purge Human approval。
88. SYSTEM仅pre-approved bounded purge。
89. PurgeRun完成。
90. bounded transactions。
91. partition drop安全规则明确。
92. LegalHold完成。
93. GovernanceHold完成。
94. active hold不能override。
95. hold release Human-only。
96. AI不能hold governance。
97. execution前hold recheck。
98. policy change不instant delete。
99. Market lifecycle完成。
100. open Kline ephemeral语义完成。
101. market archive保留完整字段。
102. gap metadata保留。
103. HistoricalDataset reproducibility保持。
104. financial facts分类完成。
105. V1不默认自动purge financial facts。
106. open financial state硬保护。
107. closed Position archive lineage完整。
108. no partial financial purge。
109. StrategyVersion引用保护。
110. Champion governance保护。
111. retired version open-position保护。
112. Research data classification完成。
113. promotion evidence retention提升。
114. failed research scratch与audit分离。
115. AI raw transcript独立policy。
116. Research Memory与raw transcript分离。
117. AI Secret guard完成。
118. external AI provider retention不虚报。
119. Principal metadata最小化。
120. stable identity不靠email/displayName。
121. audit identity稳定。
122. de-identification overlay完成。
123. raw audit hash不被display override修改。
124. privacy action types完整。
125. privacy request lifecycle完成。
126. verification status完成。
127.不实现虚假identity verification。
128. privacy scope完成。
129. privacy decision typed。
130. DELETE_ELIGIBLE只删eligible。
131. protected financial/governance记录不误删。
132. de-identification可替代不安全删除。
133. rectification只改当前metadata。
134. historical decisions不改。
135. processing restriction完成。
136. AI Context遵restriction。
137. privacy export完成。
138. export不含他人数据。
139. export无Secret。
140. export短期/expiry。
141. external observability processor治理完成。
142. metrics无personal identity。
143. logs/traces最小化。
144. audit long-term策略完成。
145. audit purge受policy/hold/dependency控制。
146. backup不就地修改。
147. tombstone完成。
148. tombstone无deleted payload。
149. lifecycle journal完成。
150. external journal用于DR replay。
151. restore后不会resurrect已删/去标识数据。
152. incomplete journal阻止安全cutover。
153. Archive与Backup政策独立。
154. archive payload最终purge也有hold/ref检查。
155. archive manifest可长期保留minimal metadata。
156. Live hot path不读archive。
157. Market hot window满足warmup/recovery。
158. Order/Fill hot window满足reconciliation。
159. open Incident evidence受保护。
160. release/deploy/DR records长期治理。
161. observability retention统一。
162. debug logs短期。
163. log rotation/disk cap完成。
164. archive compression streaming。
165. archive encryption production required。
166. no fake encryption。
167. RBAC permissions完成。
168. destructive controls Human-only。
169. SYSTEM lifecycle worker边界完成。
170. AI无policy/purge authority。
171. production policy activation Human-only。
172. policy validation完整。
173. lifecycle worker isolation完成。
174. resource limits/backpressure完成。
175. Live优先级高于maintenance。
176.不假设crypto有闭市。
177. multi-table archive snapshot一致。
178. late fact触发revalidation。
179. stale purge plan不能执行。
180. purge audit无deleted payload。
181. privacy audit完整。
182. privacy request访问受控。
183. PersonalDataInventory完成。
184. external processor inventory完成。
185. purpose classification完成。
186. purpose limitation完成。
187. OIDC claims最小化。
188. IP/User-Agent分类可配置。
189. archive catalog完成。
190. Web默认无raw archive下载。
191. rehydration有权限/audit。
192. Archive repository outage不影响Live。
193. required archive repository down时不purge。
194. LifecycleHealth完成。
195. lifecycle失败不自动stop Live。
196. storage pressure交12D/10D。
197. metrics完成。
198. metrics无PII标签。
199. alerts完成。
200. journal failure fail-closed。
201. archive corruption不purge source。
202. privacy PARTIAL准确。
203. external processor UNKNOWN不虚报complete。
204. PrivacyExportManifest完成。
205. export encrypted at rest。
206. download auth/expiry完成。
207. frontend pages完成。
208. active policy不可直接编辑。
209. archive catalog不默认显示payload。
210. purge preview完整。
211. exact planHash destructive confirmation。
212. privacy UI不虚假声称全删。
213. Hold release UI不暗示instant purge。
214. Public API完成。
215.无generic delete API。
216.无arbitrary SQL。
217. typed asset registry完成。
218. lifecycle events完成。
219. purge event无Live side effect。
220. persistence tables完成。
221. archive/export bytes不存PostgreSQL。
222. manifest/tombstone/decision immutability正确。
223. duration canonical。
224. calendar semantics不偷换365天。
225. UTC cutoff完成。
226. boundary语义一致。
227. idempotency完成。
228. concurrent lifecycle locking完成。
229. lease recovery完成。
230. restart/checkpoint完成。
231. retention indexes完成。
232. large table scan bounded。
233. vacuum/analyze operational handling明确。
234. archive/purge backlog完成。
235. lifecycle SLO只observe/alert。
236. 12D Incident integration完成。
237. Incident auto hold reduce-only可用。
238. auto hold release禁止。
239. privacy incident完成。
240. archive corruption response完成。
241. backup/archive职责分离。
242. privacy-backup策略完成。
243. privacy-audit策略完成。
244. privacy-financial策略完成。
245. privacy-AI策略完成。
246. privacy-observability策略完成。
247. runbooks全部生成。
248. Unknown durable table test通过。
249. Secret archive test通过。
250. Policy version tests通过。
251. Operational minimum tests通过。
252. Retention boundary tests通过。
253. open Position/Order/Fill protections tests通过。
254. archive hash/tamper/count tests通过。
255. archive partial/no-purge tests通过。
256. rehydration tests通过。
257. purge approval/batch/idempotency tests通过。
258. hold/recheck tests通过。
259. late fact/stale plan tests通过。
260. Market/Dataset tests通过。
261. financial lineage tests通过。
262. StrategyVersion protection tests通过。
263. research/AI retention tests通过。
264. identity/de-identification tests通过。
265. privacy request/export tests通过。
266. logs/metrics/traces privacy tests通过。
267. backup/tombstone/journal tests通过。
268. restore resurrection prevention integration test通过。
269. archive final purge tests通过。
270. live-path archive dependency architecture test通过。
271. lifecycle repository outage tests通过。
272. storage pressure incident integration test通过。
273. RBAC/AI boundary tests通过。
274. lifecycle worker isolation/backpressure tests通过。
275. concurrency/restart tests通过。
276. frontend language/safety tests通过。
277. Architecture Tests通过。
278. PostgreSQL Testcontainers通过。
279. archive integration test通过。
280. privacy restore integration test通过。
281. performance/streaming tests通过。
282. `mvn test`通过。
283. `mvn verify`通过。

---

# 453. Final Constraint

QSP Data Lifecycle 必须始终遵循：

```text
Data Asset
→ Classification
→ Retention Policy Version
→ Lifecycle Evaluation
→ Archive Candidate
→ Archive Plan
→ Immutable Archive Bundle
→ Verification PASS
→ Purge Eligibility
→ Hold / Reference / Operational Revalidation
→ bounded Purge
→ Tombstone
→ Lifecycle Journal
→ Audit
```

Privacy 必须始终遵循：

```text
Personal Data Inventory
→ Verified Privacy Request
→ Per-Asset Decision
→ integrity / hold / retention evaluation
→ Export / Rectify / Restrict / De-identify / Delete Eligible
→ external processor tracking
→ Tombstone / Journal when destructive
→ immutable action audit
```

Restore 后必须：

```text
Database Restore
→ Lifecycle Journal after RestorePoint
→ Tombstone / Restriction Replay
→ Privacy Verification
→ no prohibited resurrection
→ only then DR cutover
```

绝不：

```text
retention expired
→ DELETE immediately
```

绝不：

```text
archive write returned success
→ purge source
```

必须：

```text
verify manifest + checksum + counts
```

绝不：

```text
open Position referenced StrategyVersion
→ purge
```

绝不：

```text
UNKNOWN Order
→ archive away recovery facts
```

绝不：

```text
privacy delete request
→ rewrite Fill / Fee / PnL
```

绝不：

```text
privacy request
→ remove Human approval evidence
```

绝不：

```text
audit displayName removal
→ rewrite immutable audit hash
```

绝不：

```text
old backup restore
→ resurrect previously deleted personal data
```

绝不：

```text
AI
→ approve purge / release hold / change policy
```

绝不：

```text
ArchiveRepository outage
→ purge without archive
```

绝不：

```text
cold archive
→ dependency of Live hot path
```

绝不：

```text
browser
→ arbitrary archive payload download
```

绝不：

```text
generic API
→ DELETE FROM <user supplied table>
```

必须始终成立：

```text
DataAssetDescriptor
= authoritative lifecycle classification

RetentionPolicyVersion
= immutable lifecycle rule set

ArchiveManifest
= exact verifiable archived scope

ArchiveRepository
= cold payload storage boundary

PurgeEligibility
= fail-closed destructive-action gate

LegalHold / GovernanceHold
= deletion prohibition

ReferenceProtection
= prevents broken lineage

OperationalProtection
= prevents runtime/recovery breakage

PrivacyDecision
= per-asset governed privacy outcome

De-identification Overlay
= privacy-preserving display without rewriting immutable truth

LifecycleTombstone
= proof that data must remain absent/restricted

LifecycleActionJournal
= post-backup destructive-action ledger

Archive Rehydration
= isolated research/query path, never direct Live restore

PostgreSQL
= lifecycle/governance metadata source of truth

Live Trading
= independent from archival maintenance
```

只有当 QSP 能明确回答：

```text
每一种持久化数据属于什么 DataAssetType？
它是 Financial Fact、Governance Record、Research Data 还是 Personal Metadata？
当前 ACTIVE RetentionPolicyVersion 是什么？
Retention anchor 是 createdAt、closedAt 还是 executedAt？
为什么这条数据已经过期但仍不能 purge？
它是否被 open Position / UNKNOWN Order / Champion / Incident 引用？
Archive Bundle 的 manifestHash 是什么？
Archive payload 是否验证过 checksum 和 record count？
Source purge前有没有 active Hold？
这个 Privacy Request 对每个资产类别的结果是什么？
哪些数据被 Deleted、哪些只是 De-identified、哪些必须 Retained？
为什么去标识不会改写 immutable Audit？
AI raw transcript为什么可以比 Research Memory更早清理？
为什么 Metrics 基本不需要做 principal 删除？
旧 Backup Restore 后，系统如何知道某些数据在 RestorePoint之后已被删除？
Lifecycle Journal如果不完整，为什么 DR不能继续正常 cutover？
为什么 ArchiveRepository故障不会影响 Live，但会阻止 archive-required purge？
```

QSP 才具备长期运行所需要的数据生命周期、冷归档和隐私治理基础，而不是简单依赖“数据库越来越大”和“手工 DELETE”。
