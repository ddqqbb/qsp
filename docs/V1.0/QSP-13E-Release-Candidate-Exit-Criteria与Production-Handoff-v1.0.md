# QSP-13E Release Candidate Exit Criteria 与 Production Handoff v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Release Candidate Exit Criteria / Release Sign-off / Production Handoff / Operational Transfer  
> **Primary Areas**: release governance, deployment handoff, operations readiness, `common.release`, `common.governance`, CI/CD metadata  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12P` 全部正式规格
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md`
> - `QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md`
> - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`
> - 特别依赖：
>   - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
>   - `QSP-12C-Backup-Restore与Disaster-Recovery-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
>   - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
>   - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
>   - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`

---

# 1. Objective

到 `QSP-13D` 为止，QSP 已经可以对一个 exact Release Candidate 执行：

```text
Quality
Security
Supply Chain
Performance
Migration
System Acceptance
Traceability
Evidence Pack
Validation Gate
```

但一个 Candidate “验证完成”以后，仍然不能直接进入 Production Deployment。

在真实工程中，Release Candidate 到 Production 之间经常出现最后一公里问题：

```text
ValidationGate PASS
→ 但没有明确谁确认这个Candidate可以交给Production

Evidence Pack完整
→ 但Operations不知道该部署哪个digest

Rollback artifact还在
→ 但没人确认schema是否允许rollback

Migration验证PASS
→ 但Production数据库规模和执行窗口没有写进handoff

Config schema没问题
→ 但Production要用的ConfigSnapshot没有明确列出

Release Notes只写了feature
→ 没写数据库、风险、操作影响

Known Issue存在
→ 但被口头认为“没事”

一个Q2问题被接受
→ 但没有owner、expiry、mitigation

Runbook存在
→ 但部署人员不知道哪些是本次必须读的

DR证据存在
→ 但没有绑定本次Release

Monitoring新增了指标
→ 但Dashboard/Alert还没部署

Change Request已经批准
→ Candidate后来又重新Validation了一次
→ 原approval仍指向旧EvidencePack

Release交给Operations
→ 但Operations不知道是否允许部署、允许何时部署、部署后是否自动Live

Production部署完成
→ 团队错误地认为“上线了”
```

因此 13E 正式建立：

```text
Validated Release Candidate
→ RC Exit Evaluation
→ Known Issue / Residual Risk Review
→ Deployment Compatibility Review
→ Operational Handoff Package
→ Release Sign-off
→ Production Handoff Acceptance
→ Deployment Authorization Readiness
→ 12E Deployment
→ 10F Production Acceptance
→ 12P Production Readiness / Go-Live
```

核心原则：

> **Release Candidate Exit 的含义只是“这个 exact Candidate 已满足离开验证阶段、可以交给受控 Production Deployment 流程的条件”；它不代表已部署、不代表 Production Acceptance、不代表 Live Ready，更不代表 Live Enabled。**

---

# 2. Fundamental Separation

必须永久成立：

```text
ValidationGate PASS
≠ RC Exit Approved

RC Exit Approved
≠ Release Approved

Release Approved
≠ Deployment Authorized

Deployment Authorized
≠ Deployment Started

Deployment Success
≠ Production Acceptance

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live Approval

Go-Live Approval
≠ Live Enabled

Release Candidate
≠ Production Release

Release Sign-off
≠ Go-Live Sign-off

Known Issue
≠ Waiver

Waiver
≠ Risk Accepted Forever

Residual Risk
≠ Hidden Defect

Release Note
≠ Handoff Manifest

Handoff Complete
≠ Operations Has Accepted

Operations Accepted
≠ Production Change Executed

Deployment Plan
≠ Rollback Plan

Rollback Plan
≠ Restore Plan

Rollback Artifact Available
≠ Rollback Compatible

Migration PASS
≠ Production Migration Safe At Any Time

Runbook Exists
≠ Runbook Applicable

Monitoring Exists
≠ Monitoring Deployed

Alert Rule Exists
≠ Alert Delivery Verified

Backup Exists
≠ Restore Is Proven

Release READY
≠ Live Trading Enabled
```

---

# 3. Core Invariants

必须永久成立：

```text
RC Exit
must bind exact ReleaseCandidateId

RC Exit
must bind exact ValidationGateHash

RC Exit
must bind exact EvidencePackHash

RC Exit
must bind exact artifact digests

RC Exit
must bind exact source revision

RC Exit
must bind exact migration set

RC Exit
must bind exact release notes version

RC Exit
must bind exact handoff manifest

RC Exit evaluation
must be immutable after decision

candidate context change
must make previous RC Exit decision stale

candidate artifact change
must require new candidate

new validation evidence selection
must require RC Exit reevaluation

new active exception
must require RC Exit reevaluation

expired waiver/exception
must invalidate applicable exit decision

all non-waivable validation failures
must be absent

all required Validation Gates
must PASS

all required evidence
must remain applicable

all required evidence
must remain fresh where policy requires

known production-impacting issues
must be explicit

residual risk
must be explicit

every accepted residual risk
must have owner

every accepted residual risk
must have mitigation or rationale

every time-bound residual risk
must have expiry/review date

critical safety defect
must not be accepted as residual risk

critical economic integrity defect
must not be accepted as residual risk

production secret exposure
must not be accepted as residual risk

unknown order correctness defect
must not be accepted as residual risk

rollback feasibility
must be evaluated before handoff

migration compatibility
must be evaluated before handoff

production config requirements
must be explicit before handoff

required runbooks
must be identified before handoff

required observability assets
must be identified before handoff

handoff package
must not contain secret plaintext

handoff package
must be immutable/hash-bound

Production Handoff
must require Human acceptance

SYSTEM
may prepare handoff package
but must not approve production handoff

AI
may summarize handoff
but must not accept residual risk or approve release

RC Exit
must not deploy anything

RC Exit
must not activate RiskPolicy

RC Exit
must not switch Champion

RC Exit
must not enable Live

RC Exit
must not arm ProductionSideEffectGuard
```

---

# 4. Scope

本规格定义：

```text
ReleaseCandidateExitPolicy
ReleaseCandidateExitEvaluation
ReleaseCandidateExitDecision
ReleaseCandidateExitCriteria
ReleaseCandidateExitBlocker
KnownIssue
ResidualRisk
ResidualRiskAcceptance
ReleaseNote
ReleaseImpactSummary
ProductionHandoffManifest
ProductionHandoffPackage
ProductionHandoffAcceptance
DeploymentCompatibilityAssessment
MigrationHandoff
RollbackHandoff
RestoreHandoff
ConfigHandoff
SecurityHandoff
ObservabilityHandoff
RunbookHandoff
OperationalOwnership
ChangeWindowHandoff
ProductionEnvironmentExpectation
HandoffChecklist
HandoffStaleness
Release Sign-off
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
automatic Production Deployment
automatic Go-Live
automatic residual-risk acceptance
automatic business approval
automatic strategy promotion
automatic risk-limit relaxation
automatic rollback execution
automatic DR cutover
generic ITSM platform
generic project-management workflow
generic release-note generator as authority
```

---

# 6. Canonical Chain

正式：

```text
ReleaseCandidate Validation PASS
→ RC Exit Evaluation
→ Exit Criteria PASS
→ Known Issue / Residual Risk Review
→ Deployment Compatibility Assessment
→ Handoff Manifest Freeze
→ Release Sign-off
→ Production Handoff Acceptance
→ Candidate READY_FOR_PRODUCTION_DEPLOYMENT
→ 12E Change / Deployment
→ 10F Production Acceptance
→ 12P Production Readiness
→ separate Go-Live
```

---

# 7. RC Exit Is A Gate

它回答：

```text
“这个Candidate能否离开Validation阶段，进入Production Deployment Governance？”
```

它不回答：

```text
“现在是否可以开真钱交易？”
```

---

# 8. Release Candidate Exit Policy

```text
ReleaseCandidateExitPolicy
├── policyId
├── currentVersionId
└── policyHash
```

---

# 9. Policy Version

```text
ReleaseCandidateExitPolicyVersion
├── versionId
├── version
├── status
├── requiredExitCriteria
├── knownIssuePolicy
├── residualRiskPolicy
├── handoffRequirements
├── signoffPolicy
├── stalenessRules
└── versionHash
```

---

# 10. Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 11. ACTIVE Immutable

---

# 12. Exit Criteria

```text
ReleaseCandidateExitCriterion
├── criterionId
├── category
├── description
├── required
├── evidenceType
├── blocking
├── waiverPolicy
└── criterionHash
```

---

# 13. Criterion Categories

正式：

```text
IDENTITY
VALIDATION
QUALITY
SECURITY
SUPPLY_CHAIN
PERFORMANCE
ACCEPTANCE
TRACEABILITY
MIGRATION
DATABASE
CONFIG
ROLLBACK
DR
OBSERVABILITY
RUNBOOK
OPERATIONS
DOCUMENTATION
CHANGE_MANAGEMENT
```

---

# 14. Mandatory Exit Criteria

V1至少包含：

```text
RCX-IDENTITY-001 Candidate immutable and exact digests known
RCX-VALIDATION-001 ValidationGate PASS
RCX-VALIDATION-002 EvidencePack VALIDATED/PUBLISHED
RCX-QUALITY-001 required QualityGate PASS
RCX-SECURITY-001 no non-waivable security failure
RCX-SC-001 SupplyChainGate PASS
RCX-PERF-001 required PerformanceGate acceptable
RCX-SA-001 SystemAcceptanceGate PASS
RCX-TRACE-001 ReleaseCoverageGate PASS
RCX-MIGRATION-001 migration package validated
RCX-ROLLBACK-001 rollback feasibility assessed
RCX-DR-001 required restore/DR evidence current
RCX-CONFIG-001 production config requirements declared
RCX-OBS-001 required observability changes declared
RCX-RUNBOOK-001 required runbooks identified
RCX-OPS-001 operational owners assigned
RCX-CHANGE-001 ChangeRequest/DeploymentPlan can be created from handoff
RCX-DOC-001 Release Notes complete
```

---

# 15. Criterion Result

```text
PASS
FAIL
INDETERMINATE
WAIVED
NOT_APPLICABLE
```

---

# 16. Required Criterion Missing

```text
INDETERMINATE
```

不是 PASS。

---

# 17. WAIVED

必须：

```text
criterion allows waiver
+
Human approval
+
exact candidate context
+
expiry/review
```

---

# 18. Non-Waivable Criteria

至少：

```text
Candidate identity mismatch
ValidationGate not PASS
EvidencePack hash invalid
Q0 Quality failure
SystemAcceptance Q0 failure
ReleaseCoverage Q0 gap
Supply Chain integrity mismatch
production secret leakage
migration integrity failure
rollback state unknown for destructive migration
critical unresolved data-integrity issue
```

---

# 19. RC Exit Evaluation

```text
ReleaseCandidateExitEvaluation
├── evaluationId
├── releaseCandidateId
├── candidateContextHash
├── exitPolicyVersion
├── validationGateRef
├── evidencePackRef
├── criteriaResults
├── blockers
├── knownIssues
├── residualRisks
├── deploymentCompatibilityRef
├── handoffManifestRef nullable
├── status
├── startedAt
├── completedAt nullable
└── evaluationHash
```

---

# 20. Evaluation Status

```text
DRAFT
EVALUATING
READY_FOR_REVIEW
BLOCKED
APPROVED
REJECTED
STALE
CANCELLED
```

---

# 21. Exit Decision

```text
ReleaseCandidateExitDecision
├── decisionId
├── evaluationId
├── decision
├── candidateContextHash
├── validationGateHash
├── evidencePackHash
├── handoffManifestHash
├── knownIssueSnapshotHash
├── residualRiskSnapshotHash
├── actorSnapshot
├── reason
├── decidedAt
└── decisionHash
```

---

# 22. Decision

```text
APPROVE_EXIT
REJECT_EXIT
HOLD
```

---

# 23. Human-Only

Production Release Candidate：

```text
APPROVE_EXIT
```

必须 Human。

---

# 24. HOLD

例如：

```text
waiting for deployment window
waiting for rollback feasibility clarification
waiting for runbook update
```

---

# 25. Candidate Context Hash

至少包括：

```text
ReleaseCandidateId
source revision
backend/frontend digests
BuildIdentityHash
migrationSetHash
ValidationGateHash
EvidencePackHash
RequirementRegistryHash
ScenarioCatalogHash
```

---

# 26. Any Context Change

旧：

```text
ExitDecision
```

变：

```text
STALE
```

---

# 27. Known Issue

```text
KnownIssue
├── knownIssueId
├── title
├── description
├── severity
├── affectedArea
├── userImpact
├── operationalImpact
├── productionImpact
├── workaround
├── owner
├── defectRef nullable
├── status
├── discoveredAt
├── targetResolution nullable
└── issueHash
```

---

# 28. Known Issue Severity

```text
LOW
MEDIUM
HIGH
CRITICAL
```

---

# 29. Critical Known Issue

默认：

```text
RC Exit blocked
```

---

# 30. High Known Issue

需：

```text
explicit review
```

能否接受由 policy决定。

---

# 31. Known Issue Status

```text
OPEN
MITIGATED
ACCEPTED_FOR_RELEASE
FIXED
DEFERRED
```

---

# 32. ACCEPTED_FOR_RELEASE

不代表：

```text
fixed
```

---

# 33. Known Issue Cannot Hide Failed Gate

如果 issue对应：

```text
non-waivable failed gate
```

不能通过 Known Issue方式绕过。

---

# 34. Residual Risk

```text
ResidualRisk
├── residualRiskId
├── sourceType
├── sourceRef
├── category
├── description
├── likelihoodClass
├── impactClass
├── mitigation
├── detection
├── contingency
├── owner
├── reviewAt
├── expiresAt nullable
├── status
└── riskHash
```

---

# 35. Residual Risk Source

```text
KNOWN_ISSUE
VALIDATION_EXCEPTION
PERFORMANCE_EXCEPTION
SECURITY_EXCEPTION
OPERATIONAL_LIMITATION
EXTERNAL_DEPENDENCY
```

---

# 36. Residual Risk Status

```text
PROPOSED
ACCEPTED
REJECTED
EXPIRED
CLOSED
```

---

# 37. Risk Acceptance

```text
ResidualRiskAcceptance
├── acceptanceId
├── residualRiskId
├── releaseCandidateId
├── contextHash
├── acceptedBy
├── acceptedAt
├── reviewAt
├── expiresAt nullable
├── rationale
└── acceptanceHash
```

---

# 38. Human-Only

Residual Risk Acceptance：

```text
Human
```

---

# 39. AI Cannot Accept Risk

---

# 40. SYSTEM Cannot Accept Risk

---

# 41. No Numeric Risk Score Requirement

可以使用：

```text
likelihood class
impact class
```

但不要求：

```text
risk = 7.2
```

---

# 42. Non-Acceptable Residual Risk

至少：

```text
duplicate order possibility
Fill double-application possibility
capital/PnL conservation defect
UNKNOWN Order blind retry defect
Live cannot fail closed
Kill Switch ineffective
AI production permission breach
production secret exposure
artifact identity uncertainty
critical data integrity defect
unrecoverable migration without governed Restore path
```

---

# 43. Release Note

```text
ReleaseNote
├── releaseNoteId
├── releaseCandidateId
├── version
├── summary
├── userVisibleChanges
├── operationalChanges
├── databaseChanges
├── configChanges
├── securityChanges
├── observabilityChanges
├── runbookChanges
├── knownIssues
├── compatibilityNotes
├── upgradeNotes
├── rollbackNotes
└── noteHash
```

---

# 44. Release Notes Are Structured

不能只是一段 Markdown free text。

可以导出 Markdown，

但 canonical model必须 typed。

---

# 45. Release Impact Summary

```text
ReleaseImpactSummary
├── applicationImpact
├── databaseImpact
├── configImpact
├── APIImpact
├── securityImpact
├── operationalImpact
├── observabilityImpact
├── DRImpact
├── userImpact
└── impactHash
```

---

# 46. Impact Classification

每类：

```text
NONE
LOW
MEDIUM
HIGH
CRITICAL
UNKNOWN
```

---

# 47. UNKNOWN Impact

Production handoff：

```text
not acceptable for required area
```

---

# 48. Deployment Compatibility Assessment

```text
DeploymentCompatibilityAssessment
├── assessmentId
├── releaseCandidateId
├── currentProductionStateRef
├── targetReleaseRef
├── schemaCompatibility
├── appCompatibility
├── configCompatibility
├── APICompatibility
├── rollbackCompatibility
├── rollingCompatibility
├── downtimeRequirement
├── maintenanceModeRequirement
├── migrationRisk
├── blockers
└── assessmentHash
```

---

# 49. Schema Compatibility

```text
BACKWARD_COMPATIBLE
FORWARD_ONLY
DESTRUCTIVE
UNKNOWN
```

复用 12E。

---

# 50. UNKNOWN

阻断 handoff。

---

# 51. App Compatibility

至少：

```text
old app with new schema?
new app with old schema?
```

明确。

---

# 52. V1 Deployment Mode

仍：

```text
CONTROLLED_RESTART
```

---

# 53. No Fake Zero-Downtime Claim

---

# 54. Downtime Requirement

可：

```text
NONE
SHORT_MAINTENANCE
FULL_MAINTENANCE
```

---

# 55. Migration Handoff

```text
MigrationHandoff
├── migrationSetHash
├── fromSchemaVersion
├── toSchemaVersion
├── compatibility
├── estimatedExecutionClass
├── lockRisk
├── WALRisk
├── storageHeadroomRequired
├── backupRequired
├── maintenanceWindowRequired
├── validationEvidenceRefs
├── rollbackStrategy
└── migrationHandoffHash
```

---

# 56. Estimated Execution Class

不硬编码秒数作为 guarantee。

可：

```text
SMALL
MEDIUM
HEAVY
UNKNOWN
```

---

# 57. UNKNOWN Migration Cost

对于 Production sensitive migration：

```text
block
```

---

# 58. Backup Before Migration

按 12E/12C：

```text
required where policy says
```

---

# 59. No Automatic Flyway Repair

---

# 60. Rollback Handoff

```text
RollbackHandoff
├── previousReleaseId
├── previousArtifactDigests
├── previousConfigSnapshotRef
├── currentTargetSchemaVersion
├── rollbackMode
├── appRollbackCompatible
├── configRollbackCompatible
├── schemaRollbackCompatible
├── retainedArtifactVerified
├── expectedRecoverySteps
├── requiresRestore
├── rollbackRunbookRef
└── rollbackHandoffHash
```

---

# 61. Rollback Mode

复用 12E：

```text
APPLICATION_ONLY
CONFIG_ONLY
APPLICATION_AND_CONFIG
FORWARD_FIX
RESTORE_REQUIRED
```

---

# 62. Important

```text
previous artifact exists
```

不等于：

```text
safe to rollback
```

---

# 63. Rollback Compatibility

必须明确：

```text
old app can run on target/new schema?
```

---

# 64. Destructive Migration

默认：

```text
application rollback may be impossible
```

必须：

```text
FORWARD_FIX or RESTORE_REQUIRED
```

---

# 65. Restore Handoff

```text
RestoreHandoff
├── backupPolicyRef
├── latestRestoreEvidenceRef
├── DRRunbookRef
├── RecoveryModeRequirements
├── reconciliationRequirements
├── lifecycleReplayRequirements
├── integrityRequirements
├── cutoverApprovalRequirements
└── restoreHandoffHash
```

---

# 66. Restore Is Not Rollback Shortcut

---

# 67. Config Handoff

```text
ConfigHandoff
├── configSchemaVersion
├── expectedProductionConfigKeys
├── mustBeExplicitKeys
├── restartRequiredKeys
├── dynamicKeys
├── featureFlagDefinitions
├── expectedInitialFlagStates
├── SecretRefRequirements
├── forbiddenOverrides
└── configHandoffHash
```

---

# 68. No Secret Value

只列：

```text
SecretRef requirement
```

---

# 69. Production Config Snapshot

13E不负责：

```text
activate config
```

只定义：

```text
expected handoff requirements
```

12E/12G负责实际变更。

---

# 70. Feature Flag Handoff

必须列：

```text
new flags
default state
expiry/retirement
production sensitivity
```

---

# 71. No Feature Flag As Release Authorization

---

# 72. Security Handoff

```text
SecurityHandoff
├── requiredCredentialProfiles
├── requiredPermissions
├── newSecurityHeaders
├── newOIDCClaimsOrRoles
├── secretRotationRequirement
├── securityExceptions
├── vulnerabilityExceptions
├── securityRunbooks
└── securityHandoffHash
```

---

# 73. Credential Rotation

如果 Release需要：

```text
must be explicit
```

但 13E不执行 rotation。

---

# 74. Observability Handoff

```text
ObservabilityHandoff
├── newMetrics
├── changedMetrics
├── newAlerts
├── changedAlerts
├── dashboardChanges
├── logSchemaChanges
├── traceChanges
├── SLI/SLOImpact
├── expectedBaselineChanges
├── alertRoutingChanges
└── observabilityHandoffHash
```

---

# 75. Required Monitoring Before Deployment Completion

如果新功能需要新的 critical observability：

```text
must be deployable/available with release
```

---

# 76. Alert Rule Deployed Later

对 critical path：

```text
not acceptable
```

除非 release feature remains disabled safely。

---

# 77. Runbook Handoff

```text
RunbookHandoff
├── requiredRunbooks
├── changedRunbooks
├── newRunbooks
├── operatorMustRead
├── drillRequired
├── runbookHashes
└── runbookHandoffHash
```

---

# 78. Runbook Applicability

必须：

```text
bind to release/version where relevant
```

---

# 79. Operational Ownership

```text
OperationalOwnership
├── releaseOwner
├── deploymentOwner
├── databaseOwner
├── liveOperationsOwner
├── securityOwner
├── incidentOwner
├── rollbackDecisionOwner
├── DRDecisionOwner
└── ownershipHash
```

---

# 80. Owner Is Actor/Role Reference

不要写：

```text
hardcoded email in code
```

---

# 81. Release Owner

负责：

```text
candidate/handoff coordination
```

不自动拥有：

```text
Live enable
```

---

# 82. Deployment Owner

负责：

```text
12E deployment execution
```

---

# 83. Live Operations Owner

负责：

```text
10D/12P
```

---

# 84. Separation Of Duties

允许 policy要求：

```text
Release Sign-off
≠ Deployment Execution
```

尤其高风险变更。

---

# 85. Change Window Handoff

```text
ChangeWindowHandoff
├── preferredWindow
├── blackoutWindows
├── maintenanceRequired
├── operatorCoverageRequired
├── expectedDurationClass
├── rollbackDecisionPoint
└── windowHandoffHash
```

---

# 86. Window Is Recommendation/Constraint

不是：

```text
automatic scheduling
```

---

# 87. Production Environment Expectation

```text
ProductionEnvironmentExpectation
├── JavaVersion
├── containerRuntime
├── postgresVersion
├── redisVersion
├── timezone
├── filesystemRequirements
├── storageHeadroom
├── networkRequirements
├── externalEndpoints
├── requiredSecretRefs
└── expectationHash
```

---

# 88. Exact Runtime Major Versions

应匹配：

```text
Java 25
PostgreSQL 18.x
Redis 8.x
```

---

# 89. Environment Compatibility

12E部署前：

```text
actual Production
vs
ProductionEnvironmentExpectation
```

必须比较。

---

# 90. Unknown Compatibility

```text
block
```

---

# 91. Production Handoff Manifest

```text
ProductionHandoffManifest
├── manifestId
├── releaseCandidateId
├── candidateContextHash
├── validationGateHash
├── evidencePackHash
├── releaseNoteHash
├── releaseImpactHash
├── deploymentCompatibilityHash
├── migrationHandoffHash
├── rollbackHandoffHash
├── restoreHandoffHash
├── configHandoffHash
├── securityHandoffHash
├── observabilityHandoffHash
├── runbookHandoffHash
├── operationalOwnershipHash
├── changeWindowHash
├── environmentExpectationHash
├── knownIssueSnapshotHash
├── residualRiskSnapshotHash
├── createdAt
└── manifestHash
```

---

# 92. Manifest Immutable

一旦用于：

```text
Release Sign-off
```

不可修改。

---

# 93. Changed Handoff

任何关键内容变化：

```text
new manifest
→ new hash
→ new sign-off
```

---

# 94. Production Handoff Package

```text
ProductionHandoffPackage
├── handoffPackageId
├── manifest
├── releaseNotes
├── deploymentPlanTemplateRef
├── migrationPlanRef
├── rollbackPlanRef
├── restorePlanRef
├── observabilityRefs
├── runbookRefs
├── knownIssueRefs
├── residualRiskRefs
├── evidencePackRef
├── generatedAt
└── handoffPackageHash
```

---

# 95. Handoff Package ≠ Evidence Pack

Evidence Pack证明：

```text
candidate validation
```

Handoff Package说明：

```text
how to safely transfer into Production deployment governance
```

---

# 96. Handoff Package Must Not Duplicate Huge Evidence

使用：

```text
refs + hashes
```

---

# 97. Handoff Package Secret Policy

禁止：

```text
secret plaintext
tokens
passwords
private keys
```

---

# 98. Release Sign-off

```text
ReleaseSignoff
├── signoffId
├── releaseCandidateId
├── exitDecisionId
├── handoffManifestHash
├── validationGateHash
├── evidencePackHash
├── signoffType
├── actorSnapshot
├── signedAt
└── signoffHash
```

---

# 99. Signoff Type

```text
RELEASE_OWNER
OPERATIONS_REVIEW
SECURITY_REVIEW
DATABASE_REVIEW
```

---

# 100. Required Signoffs

由 policy决定。

V1正式 Production Release建议至少：

```text
RELEASE_OWNER
OPERATIONS_REVIEW
```

高风险 migration/security变更可追加：

```text
DATABASE_REVIEW
SECURITY_REVIEW
```

---

# 101. No Self-Signoff Assumption

是否允许同人多个signoff：

由组织policy，

不硬编码。

---

# 102. Production Handoff Acceptance

```text
ProductionHandoffAcceptance
├── acceptanceId
├── handoffPackageId
├── handoffManifestHash
├── acceptedBy
├── acceptedAt
├── status
├── blockers
├── notes
└── acceptanceHash
```

---

# 103. Status

```text
ACCEPTED
REJECTED
HOLD
STALE
```

---

# 104. Human-Only

必须 Human。

---

# 105. Acceptance Meaning

表示：

```text
Operations has accepted the exact deployment handoff package
```

不是：

```text
deployment executed
```

---

# 106. Handoff Blockers

至少：

```text
missing rollback path
unknown migration impact
missing required runbook
missing required observability
unassigned owner
expired residual-risk acceptance
invalid Evidence Pack
environment incompatibility
missing backup/restore requirement
```

---

# 107. Handoff Staleness

以下变化使 handoff stale：

```text
candidate artifact changes
ValidationGate changes
EvidencePack changes
migration plan changes
rollback path changes
config requirement changes
new critical known issue
residual risk expires
required runbook changes
production environment baseline changes materially
```

---

# 108. Handoff Staleness Model

```text
HandoffStaleness
├── handoffManifestId
├── stale
├── causes
├── detectedAt
└── stalenessHash
```

---

# 109. No Silent Handoff Refresh

需：

```text
new manifest
new sign-off
new acceptance
```

---

# 110. Release Candidate Exit Blocker

```text
ReleaseCandidateExitBlocker
├── blockerId
├── category
├── severity
├── sourceRef
├── description
├── status
├── owner
├── openedAt
├── resolvedAt nullable
└── blockerHash
```

---

# 111. Blocker Severity

```text
HIGH
CRITICAL
```

---

# 112. Blocker Status

```text
OPEN
ACKNOWLEDGED
RECOVERED
RESOLVED
WAIVED
```

---

# 113. Critical Blocker

不可 waiver。

---

# 114. Known Issue vs Blocker

```text
Known Issue
```

可以是：

```text
non-blocking
```

而：

```text
Exit Blocker
```

是：

```text
candidate cannot exit
```

---

# 115. Deployment Authorization Readiness

13E可以产生：

```text
READY_FOR_PRODUCTION_DEPLOYMENT
```

治理状态。

---

# 116. This Is Not Deployment Authorization Command

12E仍需要：

```text
ChangeRequest
Approval
DeploymentPlan
```

---

# 117. Release Candidate Lifecycle Integration

建议：

```text
DRAFT
→ VALIDATING
→ READY
→ RELEASED
```

13D决定：

```text
validation complete
```

13E决定：

```text
eligible for Production handoff/release review
```

---

# 118. READY Clarification

若 12E已使用 `READY`：

不要新增冲突状态。

可以在 RC metadata增加：

```text
validationReady = true
handoffReady = true
```

或：

```text
releaseEligibility
```

Codex必须复用既有 state machine，而非另造平行状态机。

---

# 119. Release Eligibility

建议：

```text
NOT_EVALUATED
BLOCKED
ELIGIBLE
STALE
```

---

# 120. ELIGIBLE

只有：

```text
RC Exit Approved
+
Handoff Accepted
```

---

# 121. ELIGIBLE ≠ RELEASED

Human Release approval仍属于 12E。

---

# 122. Production Release

12E最终创建/批准：

```text
Release
```

必须引用：

```text
RC Exit Decision
Production Handoff Acceptance
ValidationGate
EvidencePack
```

---

# 123. Deployment Plan Creation

可从 Handoff Package预填：

```text
artifact digests
migration plan
rollback plan
runbooks
expected config
```

但仍需 12E正式：

```text
immutable DeploymentPlan
```

---

# 124. No Hidden Handoff-to-Deploy Shortcut

---

# 125. Production Acceptance Handoff

部署成功后：

10F需要：

```text
actual deployed artifact
actual config
actual schema
actual account
actual readiness
```

不能直接复用 13E假设为现实。

---

# 126. Pre-Deployment Expected vs Actual

13E：

```text
expected production state
```

10F/12P：

```text
actual observed production state
```

---

# 127. Important

```text
Expected == Actual
```

必须在部署后重新证明。

---

# 128. Operational Checklist

`ProductionHandoffChecklist`至少包含：

```text
exact artifacts
release notes
migration
backup prerequisite
rollback
restore
config
feature flags
credentials
observability
alerts
dashboards
runbooks
operators
change window
known issues
residual risks
post-deploy verification
Production Acceptance
Live remains disabled
```

---

# 129. No Live Enable In Handoff Checklist

只确认：

```text
Live must remain disabled after deployment
```

---

# 130. Handoff Package Report

生成：

```text
production-handoff.json
production-handoff.md
release-notes.md
known-issues.md
residual-risks.md
```

---

# 131. Canonical Authority

JSON/DB governance objects为 machine-readable snapshot。

Markdown用于 Human review。

---

# 132. Release Notes Version

必须绑定：

```text
candidate context
```

---

# 133. No Editing Release Notes After Sign-off

修改：

```text
new version/hash
→ sign-off stale
```

---

# 134. Known Issues Snapshot

必须冻结：

```text
KnownIssueSnapshot
```

---

# 135. Residual Risk Snapshot

必须冻结：

```text
ResidualRiskSnapshot
```

---

# 136. New Critical Issue After Sign-off

立即：

```text
exit/handoff stale
```

---

# 137. New Non-Critical Issue

policy决定：

```text
refresh required
```

默认 Production Release前：

```text
refresh
```

---

# 138. Deployment Compatibility Current Production Reference

assessment必须引用：

```text
currentProductionReleaseId
currentSchemaVersion
currentConfigSchemaVersion
```

---

# 139. Production Changes Before Deployment

如果另一个 Release先部署：

旧：

```text
DeploymentCompatibilityAssessment
```

变：

```text
STALE
```

---

# 140. Deployment Queue

13E不假设：

```text
one release at a time globally
```

但同 Production environment：

Deployment Plan必须重新确认：

```text
expected current release
```

---

# 141. Change Collision

如果：

```text
current production release != assessed base release
```

handoff：

```text
reassessment required
```

---

# 142. Database Base Version Collision

同理。

---

# 143. Rollback Artifact Retention

Handoff前确认：

```text
previous approved artifact digest
```

仍可获取。

---

# 144. No Rebuild For Rollback

继续遵 12N：

```text
rollback exact bytes
```

---

# 145. Rollback Config

必须确认：

```text
previous config snapshot metadata
```

可用。

---

# 146. Config Secret Values

不放 handoff。

---

# 147. Database Backup Handoff

需要说明：

```text
which backup must be taken
when
verification requirement
```

不是把旧backup当自动满足。

---

# 148. DR Readiness

若本Release改变：

```text
schema
retention
backup
recovery
```

DR evidence可能需重新验证。

---

# 149. Runbook Drift

如果代码行为变化但 runbook未更新：

```text
block
```

对于 required critical runbook。

---

# 150. Observability Drift

新状态/错误码出现：

必须判断：

```text
metrics/alerts/dashboard是否理解
```

---

# 151. API Compatibility Handoff

如果有 Breaking API：

必须明确：

```text
frontend/backend deploy ordering
client compatibility
```

V1 monorepo同次部署仍需：

```text
compatibility note
```

---

# 152. Frontend Cache

如 production CDN/browser caching存在：

Release notes需说明：

```text
cache invalidation/versioning
```

如果项目实际未使用CDN，不引入复杂机制。

---

# 153. Database Migration Ordering

正式：

```text
backup
→ migration preflight
→ migration
→ verification
→ app start
```

或 12E已定义的 exact plan。

13E只handoff，不重写执行顺序。

---

# 154. Release Handoff API

建议：

```text
CreateReleaseCandidateExitEvaluationCommand
RefreshReleaseCandidateExitEvaluationCommand
GetReleaseCandidateExitEvaluationQuery
ApproveReleaseCandidateExitCommand
RejectReleaseCandidateExitCommand
HoldReleaseCandidateExitCommand

GetKnownIssueQuery
ListKnownIssuesQuery
CreateResidualRiskProposalCommand
AcceptResidualRiskCommand
RejectResidualRiskCommand

GenerateProductionHandoffManifestCommand
GetProductionHandoffManifestQuery
GetProductionHandoffPackageQuery
AcceptProductionHandoffCommand
RejectProductionHandoffCommand
```

---

# 155. No Direct Deploy API

13E不提供：

```text
/deploy
```

---

# 156. No Live API

13E不提供：

```text
/live/enable
```

---

# 157. Idempotency

所有 mutating command：

```text
12I Idempotency-Key
```

---

# 158. Optimistic Concurrency

Decision/acceptance：

```text
expectedRevision
contextHash
manifestHash
```

---

# 159. Long-Running Assessment

Migration/compatibility assessment可 async：

```text
202 + assessmentRef
```

---

# 160. RBAC

向 12A可增加：

```text
RC_EXIT_READ
RC_EXIT_EVALUATE
RC_EXIT_APPROVE
KNOWN_ISSUE_READ
KNOWN_ISSUE_MANAGE
RESIDUAL_RISK_READ
RESIDUAL_RISK_ACCEPT
HANDOFF_READ
HANDOFF_GENERATE
HANDOFF_ACCEPT
RELEASE_SIGNOFF
```

---

# 161. Human-Only

至少：

```text
RC_EXIT_APPROVE
RESIDUAL_RISK_ACCEPT
HANDOFF_ACCEPT
RELEASE_SIGNOFF
```

---

# 162. SYSTEM

可以：

```text
evaluate criteria
detect stale context
generate draft manifest
generate reports
```

不能：

```text
approve exit
accept risk
accept handoff
sign release
```

---

# 163. AI

可以：

```text
summarize release changes
draft release notes
summarize known issues
summarize residual risks
suggest runbook updates
```

不能：

```text
accept risk
hide issue
approve exit
approve handoff
sign release
deploy
enable Live
```

---

# 164. Audit

至少：

```text
RC_EXIT_EVALUATION_CREATED
RC_EXIT_CRITERION_EVALUATED
RC_EXIT_BLOCKER_OPENED
RC_EXIT_BLOCKER_RESOLVED
RC_EXIT_APPROVED
RC_EXIT_REJECTED
RC_EXIT_STALE

KNOWN_ISSUE_REGISTERED
KNOWN_ISSUE_UPDATED
RESIDUAL_RISK_PROPOSED
RESIDUAL_RISK_ACCEPTED
RESIDUAL_RISK_REJECTED
RESIDUAL_RISK_EXPIRED

HANDOFF_MANIFEST_GENERATED
HANDOFF_PACKAGE_GENERATED
RELEASE_SIGNOFF_RECORDED
PRODUCTION_HANDOFF_ACCEPTED
PRODUCTION_HANDOFF_REJECTED
PRODUCTION_HANDOFF_STALE
```

---

# 165. Persistence

建议：

```text
release_candidate_exit_policy
release_candidate_exit_policy_version
release_candidate_exit_evaluation
release_candidate_exit_criterion_result
release_candidate_exit_blocker
release_candidate_exit_decision

known_issue
known_issue_snapshot
residual_risk
residual_risk_acceptance
residual_risk_snapshot

release_note
release_impact_summary
deployment_compatibility_assessment

production_handoff_manifest
production_handoff_package
production_handoff_acceptance
release_signoff
handoff_staleness
release_handoff_audit
```

---

# 166. Immutable Snapshots

以下冻结后不可改：

```text
KnownIssueSnapshot
ResidualRiskSnapshot
ProductionHandoffManifest
ReleaseSignoff
HandoffAcceptance
ExitDecision
```

---

# 167. Raw Evidence

继续引用：

```text
13D Evidence Pack
```

不重复存入 DB。

---

# 168. Frontend

新增/扩展：

```text
Release / RC Exit
Release / Handoff
Release / Known Issues
Release / Residual Risks
```

---

# 169. RC Exit Page

展示：

```text
Candidate identity
ValidationGate
EvidencePack
Exit criteria
Blockers
Known issues
Residual risks
Compatibility
Handoff readiness
```

---

# 170. No Overall Score

禁止：

```text
RC Ready 94%
```

---

# 171. Criteria UI

显示：

```text
PASS
FAIL
INDETERMINATE
WAIVED
NOT_APPLICABLE
```

---

# 172. Non-Waivable

明显标：

```text
Cannot waive
```

---

# 173. Known Issue Page

必须区分：

```text
Open
Mitigated
Accepted for Release
Fixed
Deferred
```

---

# 174. Residual Risk Page

显示：

```text
source
owner
mitigation
contingency
review date
expiry
acceptance actor
```

---

# 175. Handoff Page

展示：

```text
artifacts
migration
rollback
restore
config
security
observability
runbooks
owners
window
known issues
residual risks
manifest hash
```

---

# 176. Operations Acceptance UI

Human确认：

```text
exact manifestHash
```

---

# 177. No One-Click Deploy

handoff accepted后：

页面可显示：

```text
Proceed to Deployment Governance
```

但实际进入 12E。

---

# 178. Release Sign-off UI

显示：

```text
ValidationGateHash
EvidencePackHash
HandoffManifestHash
```

---

# 179. Staleness Banner

任何 stale cause：

```text
prominent
```

---

# 180. Observability Metrics

建议：

```text
qsp_rc_exit_evaluations_total{result}
qsp_rc_exit_blockers{severity,status}
qsp_known_issues{severity,status}
qsp_residual_risks{category,status}
qsp_production_handoff_total{status}
qsp_handoff_stale_total{cause_group}
qsp_release_signoff_total{type}
```

---

# 181. No Candidate ID Labels

---

# 182. Alerts

Release工程：

```text
RC_EXIT_BLOCKED
RC_EXIT_STALE
RC_CRITICAL_KNOWN_ISSUE
RC_RESIDUAL_RISK_EXPIRED
RC_HANDOFF_INCOMPLETE
RC_HANDOFF_STALE
RC_ROLLBACK_COMPATIBILITY_UNKNOWN
RC_MIGRATION_IMPACT_UNKNOWN
```

---

# 183. Not Production Trading Alert

默认去：

```text
release/operations engineering
```

---

# 184. Incident Integration

如果发现：

```text
critical safety defect
```

可建立 release-blocking Incident/Defect。

---

# 185. Change Management Integration

ProductionHandoffPackage必须可供 12E：

```text
ChangeRequest
DeploymentPlan
```

引用。

---

# 186. Handoff Does Not Auto Create Approved Change

可以：

```text
draft
```

不能：

```text
auto approve
```

---

# 187. Production Acceptance Integration

10F记录：

```text
releaseId
handoffManifestHash
```

可作为 provenance。

---

# 188. 12P Integration

Readiness Review可以显示：

```text
Release Handoff summary
Known Issues
Residual Risks
```

但 Readiness仍用当前生产动态证据。

---

# 189. Residual Risk Does Not Bypass Readiness Blocker

例如：

```text
“Clock occasionally stale”
```

不能以 residual risk让：

```text
ClockHealth UNSAFE
```

通过 Go-Live。

---

# 190. Known Issue Does Not Bypass Runtime Safety

---

# 191. Deployment Compatibility Refresh

12E Pre-Deployment Check必须重新比较：

```text
actual current production
```

---

# 192. Handoff Compatibility Is Pre-Assessment

---

# 193. Operational Handoff Checklist

正式至少：

```text
[ ] exact candidate identity
[ ] ValidationGate PASS
[ ] EvidencePack valid
[ ] SystemAcceptanceGate PASS
[ ] ReleaseCoverageGate PASS
[ ] SupplyChainGate PASS
[ ] required PerformanceGate acceptable
[ ] Known Issues reviewed
[ ] Residual Risks accepted/rejected
[ ] migration path explicit
[ ] DB headroom requirements explicit
[ ] backup prerequisite explicit
[ ] rollback path explicit
[ ] restore path explicit
[ ] production config expectations explicit
[ ] SecretRefs explicit
[ ] feature flag states explicit
[ ] observability changes explicit
[ ] alerts/dashboard updates explicit
[ ] runbooks identified
[ ] operators/owners assigned
[ ] deployment/change window explicit
[ ] post-deploy verification requirements explicit
[ ] Live must remain disabled after deployment
[ ] Production Acceptance required
[ ] Production Readiness required
[ ] Go-Live separate
```

---

# 194. Checklist Is Generated

尽量来自 typed model。

---

# 195. No Checkbox As Authority

Authority：

```text
criterion/evidence/governance state
```

---

# 196. Runbooks

Codex必须生成：

```text
docs/runbooks/RC-EXIT-REVIEW.md
docs/runbooks/PRODUCTION-HANDOFF.md
docs/runbooks/RELEASE-KNOWN-ISSUE.md
docs/runbooks/RESIDUAL-RISK-ACCEPTANCE.md
docs/runbooks/ROLLBACK-HANDOFF-REVIEW.md
```

---

# 197. RC-EXIT-REVIEW

至少：

```text
exact candidate
ValidationGate
EvidencePack
exit criteria
blockers
known issues
residual risks
compatibility
decision
```

---

# 198. PRODUCTION-HANDOFF

至少：

```text
manifest
artifacts
migration
backup
rollback
restore
config
security
observability
runbooks
owners
window
Operations acceptance
```

---

# 199. RELEASE-KNOWN-ISSUE

至少：

```text
register
classify
impact
workaround
owner
release eligibility
fix/defer
```

---

# 200. RESIDUAL-RISK-ACCEPTANCE

至少：

```text
source
risk description
mitigation
detection
contingency
owner
review/expiry
Human acceptance
```

---

# 201. ROLLBACK-HANDOFF-REVIEW

至少：

```text
previous artifact retained
schema compatibility
config compatibility
rollback mode
forward-fix
restore-required path
```

---

# 202. Implementation Tasks

## Task 1 — RC Exit Policy

实现 versioned exit criteria。

## Task 2 — Exit Evaluation

实现 criterion evaluation/blockers/status。

## Task 3 — Exit Decision

Human exact-hash approval。

## Task 4 — Known Issues

typed registry/snapshot。

## Task 5 — Residual Risks

proposal/acceptance/expiry。

## Task 6 — Release Notes

typed notes + Markdown renderer。

## Task 7 — Impact Summary

application/database/config/API/security/ops。

## Task 8 — Deployment Compatibility

当前Production vs target candidate。

## Task 9 — Migration Handoff

迁移、headroom、backup、lock/WAL风险。

## Task 10 — Rollback Handoff

exact previous artifact / schema compatibility。

## Task 11 — Restore Handoff

12C integration。

## Task 12 — Config/Security Handoff

12G/12B integration。

## Task 13 — Observability Handoff

12D integration。

## Task 14 — Runbook Handoff

version/hash/applicability。

## Task 15 — Ownership / Window

typed roles and change constraints。

## Task 16 — Production Handoff Manifest

canonical hash。

## Task 17 — Handoff Package

refs/reports/manifest。

## Task 18 — Sign-off

typed Human signoffs。

## Task 19 — Operations Acceptance

exact manifestHash acceptance。

## Task 20 — Staleness Detection

candidate/evidence/production-base changes。

## Task 21 — Release Integration

12E Release approval refs。

## Task 22 — 10F / 12P Integration

handoff provenance。

## Task 23 — API

12I-compatible。

## Task 24 — RBAC

扩展 12A。

## Task 25 — Persistence

Flyway + jOOQ。

## Task 26 — Frontend

RC Exit/Handoff/Known Issue/Risk UI。

## Task 27 — Observability

metrics/alerts。

## Task 28 — Runbooks

生成第196节文件。

## Task 29 — Tests

完成以下 test matrix。

---

# 203. Required Tests — Exit Criteria

至少：

```text
all mandatory PASS
missing required criterion
indeterminate criterion
waivable criterion
non-waivable criterion
ValidationGate mismatch
EvidencePack invalid
SystemAcceptanceGate missing
ReleaseCoverageGate missing
SupplyChainGate mismatch
Performance evidence stale
```

---

# 204. Required Tests — Context Staleness

```text
artifact digest changes
ValidationGate changes
EvidencePack changes
migrationSet changes
registry/catalog changes
new active exception
expired exception
```

旧 ExitDecision：

```text
STALE
```

---

# 205. Required Tests — Known Issues

```text
critical issue blocks
high issue policy review
accepted-for-release retains OPEN/FIX state correctly
fixed issue closes
deferred issue visible
```

---

# 206. Required Tests — Residual Risk

```text
Human can accept allowed risk
AI cannot accept
SYSTEM cannot accept
expired risk invalidates handoff
non-acceptable risk rejected
owner required
mitigation/rationale required
```

---

# 207. Required Tests — Release Notes

```text
structured fields
candidate binding
hash stable
change after signoff → stale
no secret
```

---

# 208. Required Tests — Compatibility

至少：

```text
backward compatible migration
forward-only migration
destructive migration
UNKNOWN migration
previous app on new schema
new app on old schema
```

---

# 209. UNKNOWN Compatibility

```text
block
```

---

# 210. Required Tests — Rollback

```text
previous artifact exists
digest verifies
schema compatible
schema incompatible
config rollback compatible
RESTORE_REQUIRED
```

---

# 211. Rebuild Old Commit Test

```text
new bytes
≠ retained rollback artifact
```

must reject as rollback evidence.

---

# 212. Required Tests — Handoff Manifest

```text
all hashes included
canonical hash
secret-free
immutable
changed section → new hash
```

---

# 213. Required Tests — Handoff Acceptance

```text
Human permission
exact manifestHash
stale manifest rejected
missing rollback rejected
missing runbook rejected
unknown migration rejected
missing owner rejected
```

---

# 214. Required Tests — Signoff

```text
required signoff roles
wrong manifest hash
wrong EvidencePack hash
wrong ValidationGate hash
stale signoff
```

---

# 215. Required Tests — Production Base Change

assessed：

```text
Production Release A
```

实际变：

```text
Production Release B
```

handoff compatibility：

```text
STALE
```

---

# 216. Required Tests — Environment Expectation

```text
Java mismatch
Postgres incompatible
Redis incompatible
timezone mismatch
storage headroom insufficient
```

结果：

```text
block/predeploy fail
```

---

# 217. Required Tests — Observability Handoff

critical new feature without required alert：

```text
block
```

unless feature remains safely OFF and policy allows.

---

# 218. Required Tests — Runbook Drift

required runbook hash outdated：

```text
block/stale
```

---

# 219. Required Tests — Live Separation

Exit approved：

```text
Live still disabled
```

Handoff accepted：

```text
Live still disabled
```

Release approved：

```text
Live still disabled
```

Deployment completed：

```text
Live still disabled
```

直到：

```text
12P explicit Go-Live
```

---

# 220. Required Tests — No Production Action

13E commands：

```text
cannot deploy
cannot activate RiskPolicy
cannot switch Champion
cannot arm Guard
cannot enable Live
```

---

# 221. Required Tests — Handoff Package Reports

生成：

```text
JSON
Markdown
```

same canonical source：

```text
same semantic hash
```

---

# 222. Required Tests — Secret Sentinel

Release Note/Handoff/Residual Risk中注入 fake secret：

```text
publication fails
```

---

# 223. Required Tests — Concurrency

至少：

```text
two exit approvals
exit approval vs candidate staleness
handoff generation vs new issue
handoff acceptance vs production base change
risk acceptance vs expiry
release signoff vs manifest regeneration
```

---

# 224. Safety Result

任何 race：

```text
permission increase only if exact hashes/revisions still current
```

---

# 225. Architecture Tests

必须断言：

```text
RC Exit module cannot deploy
RC Exit module cannot place/cancel order
RC Exit module cannot mutate Portfolio
RC Exit module cannot activate RiskPolicy
RC Exit module cannot switch Champion
RC Exit module cannot enable Live
RC Exit module cannot arm Guard
AI cannot approve exit/risk/handoff/signoff
SYSTEM cannot approve exit/risk/handoff/signoff
no secret plaintext in handoff DTOs
```

---

# 226. Persistence Tests

覆盖：

```text
immutable exit decision
known issue snapshots
residual risk acceptance
manifest snapshots
signoffs
handoff acceptance
staleness
audit
```

---

# 227. Frontend Tests

至少：

```text
criterion statuses
non-waivable blocker
known issue state
risk expiry
manifest hash
signoff hashes
stale banner
no score
no deploy button
no Live button
```

---

# 228. Integration Tests

与：

```text
13D EvidencePack
12E Release/Deployment
12C DR
12D Observability
12G Config
12P Readiness
```

真实 metadata integration。

---

# 229. System Acceptance Scenario

建议新增：

```text
E2E-RC-EXIT-HANDOFF-001
```

---

# 230. Scenario Chain

```text
Validated Candidate
→ Exit Evaluation
→ Known Issue Review
→ Residual Risk Acceptance
→ Handoff Manifest
→ Release Signoff
→ Operations Handoff Acceptance
```

---

# 231. Scenario Assertions

至少：

```text
exact hashes
no secret
Live disabled
no deployment side effect
handoff accepted only when complete
old manifest stale after context change
```

---

# 232. Negative Scenario

建议：

```text
E2E-RC-EXIT-STALE-001
```

流程：

```text
Exit approved
→ new critical issue
→ old Exit/Handoff becomes STALE
→ Release blocked
```

---

# 233. Rollback Scenario

建议：

```text
E2E-RC-ROLLBACK-HANDOFF-001
```

验证：

```text
exact previous bytes
schema compatibility
RESTORE_REQUIRED handling
```

---

# 234. Traceability

13C新增 requirements/scenarios关联。

---

# 235. ReleaseCoverageGate

必须包含 13E新增Q0/Q1 requirements。

---

# 236. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

RC Exit Policy:
- criteria:
- non-waivable:
- staleness:
- signoff:

Exit Evaluation:
- context:
- criteria:
- blockers:
- result:
- decision:

Known Issues:
- model:
- severity:
- status:
- release acceptance rules:
- snapshots:

Residual Risks:
- sources:
- owner:
- mitigation:
- review/expiry:
- Human acceptance:
- prohibited risks:

Release Notes:
- structured model:
- impact summary:
- hashes:
- Markdown renderer:

Deployment Compatibility:
- production base:
- app/schema/config/API:
- downtime:
- maintenance:

Migration Handoff:
- set hash:
- lock/WAL/storage:
- backup:
- compatibility:

Rollback Handoff:
- exact previous artifact:
- config:
- schema:
- modes:
- restore-required:

Restore Handoff:
- backup:
- DR:
- lifecycle replay:
- reconciliation:
- integrity:

Config / Security:
- expected config:
- flags:
- SecretRefs:
- credentials:
- exceptions:

Observability:
- metrics:
- alerts:
- dashboards:
- SLO impact:

Runbooks:
- applicability:
- hashes:
- operator-must-read:

Ownership / Window:
- roles:
- separation:
- maintenance:
- rollback decision point:

Production Handoff:
- manifest:
- package:
- hash:
- secret scan:
- staleness:
- Operations acceptance:

Release Signoff:
- types:
- required roles:
- exact hashes:

12E Integration:
- Release:
- ChangeRequest:
- DeploymentPlan:

10F / 12P Integration:
- provenance:
- Live separation:

RBAC:
- ...

Persistence:
- ...

Frontend:
- ...

Observability:
- ...

System Acceptance:
- E2E-RC-EXIT-HANDOFF-001
- E2E-RC-EXIT-STALE-001
- E2E-RC-ROLLBACK-HANDOFF-001

Runbooks:
- RC-EXIT-REVIEW.md
- PRODUCTION-HANDOFF.md
- RELEASE-KNOWN-ISSUE.md
- RESIDUAL-RISK-ACCEPTANCE.md
- ROLLBACK-HANDOFF-REVIEW.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- frontend tests
- RC handoff E2E
- traceability validation

Changed files:
- ...

Deferred:
- generic ITSM platform
- automatic deployment
- automatic release approval
- automatic risk acceptance
- automatic rollback
- automatic Go-Live
- AI release authority

TODO:
- ...

Blockers:
- ...
```

---

# 237. Acceptance Criteria

完成后必须满足：

1. Validation PASS ≠ RC Exit。
2. RC Exit ≠ Release Approved。
3. Release Approved ≠ Deployment Authorized。
4. Deployment Authorized ≠ Deployment Started。
5. Deployment Success ≠ Production Acceptance。
6. Production Acceptance ≠ Readiness。
7. Readiness ≠ Go-Live。
8. Go-Live approval ≠ Live enabled。
9. RC ≠ Production Release。
10. Release Sign-off ≠ Go-Live Sign-off。
11. Known Issue ≠ waiver。
12. waiver ≠ forever。
13. residual risk ≠ hidden defect。
14. Release Note ≠ Handoff Manifest。
15. handoff complete ≠ accepted。
16. accepted ≠ deployed。
17. Deployment Plan ≠ Rollback Plan。
18. Rollback ≠ Restore。
19. artifact exists ≠ rollback compatible。
20. migration PASS ≠ any-time-safe。
21. runbook exists ≠ applicable。
22. monitoring exists ≠ deployed。
23. backup exists ≠ restore proven。
24. exact Candidate绑定。
25. ValidationGateHash绑定。
26. EvidencePackHash绑定。
27. artifact digests绑定。
28. source revision绑定。
29. migration set绑定。
30. release note version绑定。
31. handoff manifest绑定。
32. exit immutable。
33. context change → stale。
34. artifact change → new candidate。
35. evidence selection change → reevaluate。
36. active exception change → reevaluate。
37. expired exception invalidates。
38. non-waivable failures absent。
39. required gates PASS。
40. evidence applicable/fresh。
41. known production issues explicit。
42. residual risks explicit。
43. risk owner required。
44. mitigation/rationale required。
45. review/expiry required where policy。
46. critical safety risk cannot be residual。
47. economic integrity critical cannot be residual。
48. secret exposure cannot be residual。
49. UNKNOWN correctness defect cannot be residual。
50. rollback evaluated。
51. migration compatibility evaluated。
52. production config explicit。
53. runbooks explicit。
54. observability explicit。
55. package secret-free。
56. manifest immutable。
57. handoff Human-accepted。
58. SYSTEM cannot approve。
59. AI cannot approve/risk accept。
60. exit cannot deploy。
61. exit cannot RiskPolicy activate。
62. exit cannot Champion switch。
63. exit cannot Live enable。
64. exit cannot Guard arm。
65. exit policy versioned。
66. criteria model完成。
67. mandatory criteria完成。
68. criterion result semantics完成。
69. non-waivable完成。
70. ExitEvaluation完成。
71. ExitDecision完成。
72. Human-only approve完成。
73. context hash完成。
74. KnownIssue完成。
75. severity/status完成。
76. critical issue blocks。
77. known issue cannot bypass gate。
78. ResidualRisk完成。
79. source/status完成。
80. RiskAcceptance完成。
81. Human-only risk acceptance完成。
82. prohibited risk list完成。
83. ReleaseNote typed model完成。
84. ImpactSummary完成。
85. UNKNOWN impact blocks。
86. DeploymentCompatibilityAssessment完成。
87. schema compatibility完成。
88. app compatibility完成。
89. controlled restart preserved。
90. downtime classification完成。
91. MigrationHandoff完成。
92. unknown migration cost blocks。
93. backup requirement完成。
94. RollbackHandoff完成。
95. exact previous artifact完成。
96. no rebuild rollback完成。
97. schema rollback compatibility完成。
98. destructive migration path完成。
99. RestoreHandoff完成。
100. ConfigHandoff完成。
101. no secret values完成。
102. flags handoff完成。
103. SecurityHandoff完成。
104. credential requirement explicit。
105. ObservabilityHandoff完成。
106. critical monitoring before deploy完成。
107. RunbookHandoff完成。
108. runbook applicability完成。
109. OperationalOwnership完成。
110. ownership role refs完成。
111. duty separation policy完成。
112. ChangeWindowHandoff完成。
113. ProductionEnvironmentExpectation完成。
114. Java/Postgres/Redis baseline完成。
115. unknown env compatibility blocks。
116. ProductionHandoffManifest完成。
117. manifest immutable。
118. key change → new manifest/signoff。
119. HandoffPackage完成。
120. handoff/evidence pack distinction完成。
121. package refs/hashes完成。
122. secret policy完成。
123. ReleaseSignoff完成。
124. signoff types完成。
125. required signoffs policy完成。
126. ProductionHandoffAcceptance完成。
127. Human-only acceptance完成。
128. handoff blockers完成。
129. HandoffStaleness完成。
130. no silent refresh完成。
131. ExitBlocker完成。
132. KnownIssue vs Blocker distinction完成。
133. deployment readiness eligibility完成。
134. state machine reuse 12E完成。
135. ELIGIBLE ≠ RELEASED完成。
136. 12E Release refs完成。
137. DeploymentPlan prefill only完成。
138. no handoff→deploy shortcut。
139. 10F actual-state reproving完成。
140. expected vs actual separation完成。
141. checklist完成。
142. no Live enable in checklist。
143. handoff reports完成。
144. typed authority vs Markdown完成。
145. Release Notes hash/stale完成。
146. issue/risk snapshots完成。
147. new critical issue stale完成。
148. production base binding完成。
149. production base collision stale完成。
150. rollback artifact retention完成。
151. rollback config metadata完成。
152. backup timing requirement完成。
153. DR evidence refresh完成。
154. runbook drift blocks完成。
155. observability drift review完成。
156. API compatibility handoff完成。
157. Release Handoff APIs完成。
158. no deploy/live API。
159. idempotency/concurrency完成。
160. RBAC完成。
161. Human-only permissions完成。
162. SYSTEM boundary完成。
163. AI boundary完成。
164. audit完成。
165. persistence完成。
166. immutable snapshots完成。
167. frontend完成。
168. no score完成。
169. criteria state display完成。
170. non-waivable UI完成。
171. known issue UI完成。
172. residual risk UI完成。
173. handoff UI完成。
174. exact manifest acceptance完成。
175. no one-click deploy完成。
176. signoff hashes visible完成。
177. staleness banner完成。
178. metrics完成。
179. no candidate label完成。
180. alerts完成。
181. change-management integration完成。
182. no auto-approved change。
183. 10F/12P integration完成。
184. residual risk cannot bypass readiness。
185. compatibility refresh in predeploy完成。
186. generated operational checklist完成。
187. checkbox not authority完成。
188. runbooks全部生成。
189. exit criteria tests完成。
190. staleness tests完成。
191. known issue tests完成。
192. residual risk tests完成。
193. release note tests完成。
194. compatibility tests完成。
195. rollback tests完成。
196. manifest tests完成。
197. handoff acceptance tests完成。
198. signoff tests完成。
199. production base change tests完成。
200. environment expectation tests完成。
201. observability handoff tests完成。
202. runbook drift tests完成。
203. Live separation tests完成。
204. no production action tests完成。
205. report hash tests完成。
206. secret sentinel tests完成。
207. concurrency tests完成。
208. architecture tests完成。
209. persistence tests完成。
210. frontend tests完成。
211. integration tests完成。
212. E2E-RC-EXIT-HANDOFF-001完成。
213. E2E-RC-EXIT-STALE-001完成。
214. E2E-RC-ROLLBACK-HANDOFF-001完成。
215. 13C traceability更新完成。
216. ReleaseCoverageGate覆盖13E requirements。
217. `mvn test`通过。
218. `mvn verify`通过。
219. frontend tests通过。
220. RC handoff E2E通过。
221. traceability validation通过。

---

# 238. Final Constraint

QSP Release Candidate Exit 与 Production Handoff 必须始终遵循：

```text
Exact Validated ReleaseCandidate
→ Exit Criteria Evaluation
→ Known Issue Review
→ Residual Risk Review
→ Deployment Compatibility
→ Migration / Rollback / Restore Handoff
→ Config / Security / Observability / Runbook Handoff
→ Immutable Handoff Manifest
→ Human Release Sign-off
→ Human Operations Acceptance
→ Eligible For Production Deployment Governance
→ 12E Deployment
→ 10F Production Acceptance
→ 12P Production Readiness
→ separate Go-Live
```

Candidate Exit 必须回答：

```text
验证是不是全部适用于这个exact candidate？
还有哪些Known Issue？
还有哪些Residual Risk？
这些风险谁接受、何时复审？
数据库怎么迁移？
旧版本还能不能rollback？
不能rollback时是forward-fix还是restore？
Production需要哪些Config/SecretRef？
哪些alert/dashboard/runbook必须随Release一起准备？
谁负责deploy、谁负责rollback decision、谁负责incident？
```

绝不：

```text
ValidationGate PASS
→ deploy production
```

绝不：

```text
Evidence Pack exists
→ assume Operations understands the change
```

绝不：

```text
Known Issue
→ hide failed Q0 gate
```

绝不：

```text
Residual Risk
→ accept duplicate Order / bad PnL / broken Kill Switch
```

绝不：

```text
previous source commit
→ rebuild for rollback
```

绝不：

```text
previous artifact exists
→ assume schema rollback safe
```

绝不：

```text
handoff accepted
→ auto deploy
```

绝不：

```text
Release approved
→ auto enable Live
```

绝不：

```text
deployment succeeded
→ assume Production Accepted
```

绝不：

```text
Production Accepted
→ assume Go-Live approved
```

绝不：

```text
AI / SYSTEM
→ accept residual risk / approve exit / accept handoff
```

必须始终成立：

```text
ReleaseCandidateExitPolicy
= versioned exit-governance contract

ReleaseCandidateExitEvaluation
= exact candidate exit assessment

ReleaseCandidateExitDecision
= immutable Human decision on exact candidate evidence

KnownIssue
= explicit unresolved/relevant defect or limitation

ResidualRisk
= explicit remaining risk with owner/mitigation/review

ReleaseNote
= structured release change description

DeploymentCompatibilityAssessment
= target candidate vs current production compatibility

MigrationHandoff
= exact database-change operational contract

RollbackHandoff
= exact rollback feasibility contract

RestoreHandoff
= DR/restore fallback contract

ConfigHandoff
= production configuration expectation

ObservabilityHandoff
= monitoring/alerting change expectation

RunbookHandoff
= applicable operator procedure set

ProductionHandoffManifest
= immutable exact production-transfer contract

ReleaseSignoff
= Human acknowledgement of exact handoff/evidence hashes

ProductionHandoffAcceptance
= Operations acceptance of the exact handoff package

12E
= deployment/change authority

10F
= production acceptance authority

12P
= current-production readiness and Go-Live authority
```

只有当 QSP 能明确回答：

```text
这个Candidate为什么已经具备离开Validation阶段的资格？
它的ValidationGateHash、EvidencePackHash、artifact digests分别是什么？
还有哪些Known Issue没有修？
哪些Residual Risk被谁接受、什么时候过期？
这次Migration能否rollback？不能的话为什么？
上一版exact artifact还在不在？
当前Production schema到底能不能运行上一版app？
部署前必须做哪一次Backup？
如果Rollback不成立，Restore路径是什么？
Production必须准备哪些Config和SecretRef？
哪些新的Metric/Alert/Dashboard必须随Release上线？
Operations必须读哪些Runbook？
谁是Deployment Owner、Rollback Decision Owner和Incident Owner？
如果Production在真正部署前已经变成另一个Release，为什么旧handoff必须失效？
为什么Operations接受handoff以后仍然不能直接开真钱交易？
```

QSP 才真正完成从“Release Candidate已经测试通过”到“这个Candidate已经被完整、明确、安全地交给Production Deployment治理”的工程闭环。
