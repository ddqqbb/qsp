# QSP-13D Release Candidate Validation Pipeline 与 Evidence Pack v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Release Candidate Validation Pipeline / Evidence Aggregation / Validation Gate / Immutable Evidence Pack  
> **Primary Areas**: CI/CD validation, release engineering, `common.validation`, `infrastructure.validation`, Release Candidate governance  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8  
> **Database**: PostgreSQL 18.x  
> **Container**: Docker / OCI-compatible registry  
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
> - 特别依赖：
>   - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
>   - `QSP-12D-Observability-SLO与Incident-Response-v1.0.md`
>   - `QSP-12E-Release-Deployment与Change-Management-v1.0.md`
>   - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
>   - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
>   - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
>   - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
>   - `QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md`

---

# 1. Objective

QSP 到 `13C` 已经拥有多种验证能力：

```text
Unit / Integration / Architecture Tests
Frontend Tests
Quality Gate
Performance Gate
Supply Chain Gate
Migration Verification
System Acceptance Gate
Release Coverage Gate
Artifact / SBOM / Provenance
Security / Secret Scans
```

但如果这些结果只是散落在：

```text
CI job
log
JUnit XML
HTML report
container registry
security scanner
acceptance artifact
manual note
```

则 Release Governance 仍然无法可靠回答：

```text
这些结果验证的是不是同一个 Release Candidate？
Quality Gate通过的是不是当前这个 backend digest？
Frontend Playwright跑的bundle是不是当前要Release的bundle？
Performance报告使用的是不是当前schema/config？
Supply Chain扫描的SBOM是不是绑定当前artifact？
System Acceptance是不是使用exact candidate，而不是重新build？
Requirement Coverage是不是基于当前Scenario Catalog？
某个失败Stage后来重跑通过后，原始失败证据去了哪里？
某个扫描证据已经过期，为什么Release UI还显示绿色？
Security scan工具/漏洞库升级后，旧结果还能不能用？
某个Stage被SKIPPED，为什么最后Validation仍然PASS？
一个hotfix只跑了部分pipeline，哪些证据被允许复用？
Release审批者看到的Evidence Pack是否真的是不可变快照？
```

因此 13D 正式建立：

```text
Frozen Release Candidate
→ Validation Context
→ Versioned Validation Pipeline
→ Stage Execution
→ Typed Evidence
→ Applicability / Freshness Evaluation
→ Stage Gate
→ Aggregate Validation Gate
→ Immutable Evidence Pack
→ Human Release Review
```

核心原则：

> **Release Candidate Validation 的对象不是“某次CI运行”，而是一个由 exact source revision、exact artifact digests、exact build identity、exact schema/config baseline 与 exact validation policy 共同绑定的 Candidate。所有证据必须能证明自己属于这个 Candidate。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Build
≠ Validation

Validation
≠ Release Approval

Validation Stage
≠ Validation Gate

Stage Execution
≠ Stage Result Selection

Evidence Generated
≠ Evidence Applicable

Evidence Applicable
≠ Evidence Fresh

Evidence Fresh
≠ Evidence PASS

Evidence Pack
≠ Log Archive

Evidence Pack
≠ Artifact Registry

Validation PASS
≠ Production Acceptance

Validation PASS
≠ Production Readiness

Validation PASS
≠ Go-Live

Stage Retry
≠ New Release Candidate

Stage Rerun
≠ Rewrite Previous Result

Latest Evidence
≠ Applicable Evidence

Cached Evidence
≠ Automatically Reusable Evidence

Same Git Commit
≠ Same Candidate

Same Tag
≠ Same Artifact

Same Artifact
≠ Same Validation Policy

Same Artifact
≠ Same Scenario Catalog

Same Artifact
≠ Same Vulnerability Knowledge

SKIPPED
≠ PASS

CANCELLED
≠ FAIL

INDETERMINATE
≠ PASS

Waived
≠ Clean

Partial Pipeline
≠ Full Validation

Evidence Hash
≠ Digital Signature

Manifest Complete
≠ Every Gate PASS
```

---

# 3. Core Invariants

必须永久成立：

```text
every formal Release Candidate validation
must bind exact ReleaseCandidateId

every formal Release Candidate validation
must bind exact backend artifact digest

every formal Release Candidate validation
must bind exact frontend artifact digest

every formal Release Candidate validation
must bind exact BuildIdentityHash

every formal Release Candidate validation
must bind exact source revision

every formal Release Candidate validation
must bind exact schema/migration set hash

every formal Release Candidate validation
must bind exact validation policy version

every formal Release Candidate validation
must bind exact requirement registry version

every formal Release Candidate validation
must bind exact acceptance scenario catalog version

required validation stages
must be versioned

stage dependencies
must be explicit

required stage SKIPPED
must not produce PASS

required stage INDETERMINATE
must not produce PASS

stage rerun
must create new immutable StageRun

old failed StageRun
must remain historical evidence

aggregate gate
must select evidence by deterministic applicability rules

evidence reuse
must be explicit and policy-governed

evidence reuse
must never cross artifact digest mismatch

evidence reuse
must never cross incompatible schema baseline

evidence reuse
must never cross incompatible policy/catalog version unless explicitly reviewed

artifact-bound evidence
must identify artifact digest

environment-bound evidence
must identify environment fingerprint

fixture/scenario evidence
must identify scenario/fixture versions

security scan evidence
must identify scanner/database version

performance evidence
must identify benchmark/profile/config/environment

all evidence
must have immutable content hash

Evidence Pack
must have canonical manifest hash

Evidence Pack
must not contain secret plaintext

Evidence Pack
must not hide failed/waived historical evidence

validation cache
must be optimization only

validation cache
must not become source of truth

validation pipeline
must never rebuild a Release Candidate artifact

validation pipeline
must never mutate candidate bytes

validation pipeline
must never approve Release

AI
must not mark stage PASS

AI
must not approve evidence waiver

SYSTEM
may execute/evaluate deterministic validation
but must not approve governed exceptions

Human Release approval
must consume exact Validation Gate / Evidence Pack hashes
```

---

# 4. Scope

本规格定义：

```text
ReleaseValidationContext
ValidationPipelineDefinition
ValidationPipelineVersion
ValidationStageDefinition
ValidationStageDependency
ValidationStageRun
ValidationStageResult
ValidationEvidence
EvidenceDescriptor
EvidenceApplicability
EvidenceFreshness
EvidenceReusePolicy
EvidenceSelection
ValidationFailure
ValidationException
ValidationGate
ReleaseCandidateValidationRun
EvidencePackManifest
EvidencePack
EvidencePackEntry
EvidencePackIndex
ValidationProfile
ValidationCache
RerunPolicy
Cancellation
Release Integration
RBAC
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
generic enterprise CI product
generic workflow engine
replacement for GitHub Actions/GitLab/Jenkins
custom artifact registry
custom vulnerability scanner
custom SBOM standard
custom performance framework
automatic Release approval
automatic Go-Live
automatic waiver approval
AI validation authority
distributed build farm scheduler
multi-region validation control plane
```

---

# 6. Canonical Validation Chain

正式：

```text
ReleaseCandidate FROZEN
→ Candidate Identity Verification
→ Source / Build Provenance
→ Dependency / Supply Chain
→ Backend Quality
→ Frontend Quality
→ Schema / Migration Validation
→ Security / Secret Validation
→ Performance Validation
→ System Acceptance
→ Requirement Coverage
→ Evidence Compatibility Check
→ Validation Gate
→ Evidence Pack Freeze
→ Release Review
```

---

# 7. Cost-Aware Execution

实际执行顺序可优化：

```text
cheap fail-fast
→ expensive stages
```

例如：

```text
artifact/provenance mismatch
→ immediately stop
```

而不是先跑一小时Acceptance。

---

# 8. Logical Dependency vs Physical Order

必须区分：

```text
logical dependency graph
```

与：

```text
CI scheduling order
```

---

# 9. Release Validation Context

```text
ReleaseValidationContext
├── releaseCandidateId
├── sourceRevision
├── sourceTreeHash
├── buildIdentityHash
├── backendArtifactDigest
├── frontendArtifactDigest
├── containerImageDigests
├── buildInputManifestHash
├── migrationSetHash
├── schemaVersion
├── apiContractHash
├── requirementRegistryVersion
├── requirementRegistryHash
├── scenarioCatalogVersion
├── scenarioCatalogHash
├── validationPolicyVersion
├── configSchemaVersion
├── contextCreatedAt
└── contextHash
```

---

# 10. Context Is Immutable

一旦 ValidationRun开始：

```text
context immutable
```

---

# 11. Candidate Mutation

如果 candidate artifact/config schema/migration set改变：

```text
new ReleaseCandidate / new context
```

不能更新旧 run。

---

# 12. Validation Pipeline Definition

```text
ValidationPipelineDefinition
├── pipelineId
├── name
├── currentVersion
└── pipelineHash
```

---

# 13. Pipeline Version

```text
ValidationPipelineVersion
├── pipelineVersionId
├── version
├── status
├── profiles
├── stages
├── dependencies
├── gatePolicy
├── evidencePolicy
├── reusePolicy
└── versionHash
```

---

# 14. Pipeline Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 15. ACTIVE Immutable

---

# 16. Validation Profile

正式：

```text
PR_FAST
MAINLINE
RELEASE_CANDIDATE
HOTFIX_RELEASE_CANDIDATE
DR_VALIDATION
```

---

# 17. PR_FAST

目标：

```text
fast developer feedback
```

不形成完整 Production Release evidence。

---

# 18. MAINLINE

可运行更广：

```text
quality
integration
selected acceptance
```

---

# 19. RELEASE_CANDIDATE

必须满足完整：

```text
Release Candidate validation policy
```

---

# 20. HOTFIX_RELEASE_CANDIDATE

仍然：

```text
not “skip safety”
```

只允许：

```text
reuse compatible existing evidence
+
rerun impact-required stages
+
all non-reusable critical stages
```

---

# 21. DR_VALIDATION

用于：

```text
restore/recovery validation evidence
```

但不能替代 normal RC pipeline。

---

# 22. Stage Definition

```text
ValidationStageDefinition
├── stageId
├── version
├── name
├── category
├── requiredProfiles
├── riskClass
├── executorType
├── dependencyStageIds
├── inputContract
├── outputEvidenceTypes
├── freshnessPolicy
├── reusePolicy
├── retryPolicy
├── timeoutPolicy
├── waiverPolicy
└── stageHash
```

---

# 23. Stage Category

正式：

```text
IDENTITY
BUILD_PROVENANCE
QUALITY_BACKEND
QUALITY_FRONTEND
ARCHITECTURE
API_CONTRACT
DATABASE_MIGRATION
SECURITY
SUPPLY_CHAIN
PERFORMANCE
SYSTEM_ACCEPTANCE
TRACEABILITY
DR
REPORTING
```

---

# 24. Recommended Release-Candidate Stages

至少：

```text
RC-IDENTITY
RC-PROVENANCE
RC-BACKEND-QUALITY
RC-FRONTEND-QUALITY
RC-ARCHITECTURE
RC-API-CONTRACT
RC-MIGRATION
RC-SECRET-SCAN
RC-SUPPLY-CHAIN
RC-PERFORMANCE
RC-SYSTEM-ACCEPTANCE
RC-TRACEABILITY
RC-EVIDENCE-COMPATIBILITY
RC-EVIDENCE-PACK
```

---

# 25. Optional/Policy Stages

例如：

```text
RC-BINANCE-TESTNET-CONTRACT
RC-DR-DRILL
RC-REPRODUCIBILITY
```

可按 policy要求。

---

# 26. Stage Risk Class

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
```

---

# 27. Executor Type

```text
CI_COMMAND
MAVEN
NODE
CONTAINER
ACCEPTANCE_RUNNER
VALIDATION_SERVICE
EXTERNAL_SCANNER
HUMAN_DRILL
```

---

# 28. No Arbitrary Command From DB

Stage command：

```text
code-defined / repository-defined
```

而不是 DB存 shell。

---

# 29. Stage Dependency

```text
ValidationStageDependency
├── stageId
├── dependsOnStageId
├── dependencyType
└── dependencyHash
```

---

# 30. Dependency Type

```text
REQUIRES_PASS
REQUIRES_COMPLETE
EVIDENCE_ONLY
```

---

# 31. REQUIRES_PASS

上游非PASS：

```text
downstream not run
```

---

# 32. REQUIRES_COMPLETE

允许上游：

```text
PASS / FAIL / INDETERMINATE
```

都完成后执行汇总型stage。

---

# 33. EVIDENCE_ONLY

下游只消费证据，

不影响调度。

---

# 34. Candidate Identity Stage

`RC-IDENTITY`至少验证：

```text
ReleaseCandidate exists
artifacts known
artifact digests resolvable
runtime/build manifest consistent
no mutable/floating artifact ref
source revision exact
build identity exact
```

---

# 35. Candidate Identity Failure

必须：

```text
fail-fast
```

---

# 36. Provenance Stage

`RC-PROVENANCE`至少验证：

```text
BuildInputManifest
BuildProvenance
SBOM refs
artifact descriptors
toolchain refs
source clean
approved CI builder
```

---

# 37. Backend Quality Stage

消费 12K：

```text
mvn test
mvn verify
architecture tests
Testcontainers suites
Q0/Q1 quality gate
```

---

# 38. Frontend Quality Stage

至少：

```text
clean install
lint
typecheck
Vitest
build
selected Playwright
```

---

# 39. Architecture Stage

验证：

```text
Spring Modulith boundaries
no forbidden cross-module access
no test-only production bean
no acceptance failpoint in prod
no AI production authority
```

---

# 40. API Contract Stage

至少：

```text
OpenAPI schema generation/compatibility
frontend generated types
error codes
SSE contract
breaking-change rules
```

---

# 41. Migration Stage

至少：

```text
Flyway validate
empty DB migration
supported previous schema upgrade
jOOQ generated-code compatibility
post-migration integrity smoke
```

---

# 42. Secret Scan Stage

至少：

```text
source
backend artifact
frontend bundle
container filesystem
Evidence Pack candidate files
```

synthetic sentinel test也可属于质量阶段。

---

# 43. Supply Chain Stage

消费 12N：

```text
dependency graph
SBOM
vulnerability
license
artifact integrity
base image digest
provenance
```

---

# 44. Performance Stage

消费 12L：

```text
required P0/P1 benchmark scenarios
regression comparison
resource profile
```

---

# 45. System Acceptance Stage

消费 13A：

```text
SystemAcceptanceGate
```

---

# 46. Traceability Stage

消费 13C：

```text
ReleaseCoverageGate
```

---

# 47. Evidence Compatibility Stage

检查：

```text
all evidence points to same exact candidate context
```

---

# 48. Evidence Pack Stage

只在：

```text
required evidence collection complete
```

后冻结 manifest。

---

# 49. Validation Stage Run

```text
ValidationStageRun
├── stageRunId
├── validationRunId
├── stageId
├── stageVersion
├── attempt
├── status
├── executorIdentity
├── startedAt
├── completedAt nullable
├── inputFingerprint
├── environmentFingerprint nullable
├── evidenceRefs
├── failureRefs
├── reusedEvidenceRefs
└── stageRunHash
```

---

# 50. Stage Run Status

```text
CREATED
QUEUED
RUNNING
PASS
FAIL
INDETERMINATE
SKIPPED
CANCELLED
TIMED_OUT
```

---

# 51. TIMED_OUT

不是自动：

```text
FAIL
```

可能为：

```text
INDETERMINATE
```

具体由 stage policy。

---

# 52. Stage Result Is Immutable

完成后：

```text
immutable
```

---

# 53. Rerun

同 stage：

```text
new stageRunId
attempt + 1
```

---

# 54. Old Run Remains

例如：

```text
attempt 1 FAIL
attempt 2 PASS
```

Evidence Pack应保留：

```text
both history
```

同时明确：

```text
selectedStageRun = attempt 2
```

---

# 55. Rerun Does Not Hide Failure

UI必须显示：

```text
previous failures
```

---

# 56. Rerun Eligibility

只允许：

```text
same exact ReleaseValidationContext
```

---

# 57. Code Fix

如果需要代码修改：

```text
new artifact
→ new Release Candidate
→ not a rerun
```

---

# 58. Harness/Environment Fix

如果 artifact没变：

可以：

```text
same candidate new stage run
```

但 failure classification必须说明：

```text
HARNESS / ENVIRONMENT
```

---

# 59. Stage Failure

```text
ValidationFailure
├── failureId
├── stageRunId
├── classification
├── code
├── summary
├── evidenceRefs
├── retryable
├── blocksCandidate
└── failureHash
```

---

# 60. Failure Classification

```text
PRODUCT_DEFECT
VALIDATION_HARNESS
ENVIRONMENT
EXTERNAL_DEPENDENCY
POLICY
EVIDENCE
TIMEOUT
UNKNOWN
```

---

# 61. PRODUCT_DEFECT

修复通常需要：

```text
new artifact
→ new candidate
```

---

# 62. VALIDATION_HARNESS

允许：

```text
same candidate rerun
```

---

# 63. ENVIRONMENT

允许在重建环境后 rerun。

---

# 64. EXTERNAL_DEPENDENCY

例如可选 Testnet不可用。

是否阻断按 policy。

---

# 65. POLICY

例如：

```text
new required scenario missing
```

需要更新：

```text
catalog/registry
```

可能新 validation context。

---

# 66. EVIDENCE

例如：

```text
artifact generated
but report hash missing
```

不得仅手工说“其实通过了”。

---

# 67. Validation Evidence

```text
ValidationEvidence
├── evidenceId
├── evidenceType
├── producerStageRunId
├── artifactRef
├── contentHash
├── contentType
├── createdAt
├── subjectBinding
├── environmentBinding nullable
├── toolBinding nullable
├── policyBinding nullable
├── freshness
└── evidenceHash
```

---

# 68. Evidence Type

至少：

```text
JUNIT_REPORT
TEST_SUMMARY
QUALITY_GATE
FRONTEND_TEST_REPORT
PLAYWRIGHT_REPORT
ARCHITECTURE_REPORT
OPENAPI_REPORT
MIGRATION_REPORT
INTEGRITY_REPORT
SECRET_SCAN_REPORT
SBOM
VULNERABILITY_REPORT
LICENSE_REPORT
SUPPLY_CHAIN_GATE
PERFORMANCE_REPORT
PERFORMANCE_GATE
SYSTEM_ACCEPTANCE_REPORT
SYSTEM_ACCEPTANCE_GATE
TRACEABILITY_MATRIX
COVERAGE_REPORT
RELEASE_COVERAGE_GATE
DRILL_REPORT
PROVENANCE
BUILD_INPUT_MANIFEST
ARTIFACT_DESCRIPTOR
```

---

# 69. Subject Binding

```text
EvidenceSubjectBinding
├── releaseCandidateId
├── sourceRevision nullable
├── buildIdentityHash nullable
├── backendArtifactDigest nullable
├── frontendArtifactDigest nullable
├── imageDigests
├── migrationSetHash nullable
├── schemaVersion nullable
├── apiContractHash nullable
├── requirementRegistryHash nullable
├── scenarioCatalogHash nullable
└── subjectHash
```

---

# 70. Evidence Applicability

```text
APPLICABLE
INCOMPATIBLE
STALE
SUPERSEDED
UNKNOWN
```

---

# 71. Evidence Freshness

```text
STATIC
FRESH
STALE
NOT_APPLICABLE
```

---

# 72. STATIC

例如：

```text
unit tests for exact immutable artifact
BuildProvenance
SBOM
```

不按小时自然过期。

---

# 73. Dynamic / Freshness-Sensitive

例如：

```text
vulnerability scan
external Testnet contract
DR drill
```

可有 freshness窗口。

---

# 74. Applicability Before Freshness

先判断：

```text
evidence belongs to this candidate?
```

再判断：

```text
still fresh?
```

---

# 75. Incompatible Example

```text
Performance report
backend digest = A

ReleaseCandidate
backend digest = B
```

则：

```text
INCOMPATIBLE
```

---

# 76. Stale Example

```text
vulnerability scan older than policy maxAge
```

---

# 77. Superseded

例如：

```text
same stage rerun produced newer selected evidence
```

旧 evidence仍保留。

---

# 78. Unknown

缺少 binding metadata。

Required evidence：

```text
UNKNOWN
→ no PASS
```

---

# 79. Tool Binding

安全/质量证据必须记录：

```text
tool name
tool version
ruleset/database version if applicable
```

---

# 80. Policy Binding

例如：

```text
QualityPolicyVersion
PerformancePolicyVersion
SupplyChainPolicyVersion
SystemAcceptancePolicyVersion
RequirementRegistryVersion
```

---

# 81. Environment Binding

System Acceptance / Performance / DR evidence至少：

```text
environmentFingerprint
```

---

# 82. Evidence Descriptor

```text
EvidenceDescriptor
├── evidenceId
├── type
├── logicalName
├── fileName
├── mediaType
├── size
├── sha256
├── subjectBindingHash
├── producerStageRunId
└── descriptorHash
```

---

# 83. Evidence File Naming

建议：

```text
<stageId>/<attempt>/<logical-name>
```

---

# 84. No Timestamp-Only Identity

文件名可有时间，

但 authority是：

```text
evidenceId + hash
```

---

# 85. Evidence Pack

```text
EvidencePack
├── evidencePackId
├── validationRunId
├── releaseCandidateId
├── manifest
├── entries
├── gateRef
├── generatedAt
└── evidencePackHash
```

---

# 86. Evidence Pack Manifest

```text
EvidencePackManifest
├── formatVersion
├── releaseValidationContextHash
├── validationPipelineVersion
├── validationPolicyVersion
├── stageRunSelections
├── evidenceEntries
├── priorFailedRuns
├── waivers
├── exceptions
├── aggregateGateRef
├── sourceHashes
└── manifestHash
```

---

# 87. Manifest Canonicalization

必须：

```text
stable field ordering
normalized decimals
UTC timestamps
stable collection ordering
```

---

# 88. Evidence Pack Hash

V1：

```text
SHA-256
```

---

# 89. Manifest Hash vs Pack Hash

建议：

```text
manifestHash
= hash(canonical manifest)

evidencePackHash
= hash(manifestHash + sorted entry hashes)
```

---

# 90. No Secret Plaintext

Evidence Pack禁止：

```text
password
API secret
access token
session token
private key
```

---

# 91. SecretRef

可保存：

```text
safe SecretRef metadata
```

但不保存值。

---

# 92. Evidence Pack Is Not Logs Dump

只包含：

```text
curated evidence
```

大量原始日志：

```text
external artifact refs
```

---

# 93. Failed Evidence

如果 stage失败：

相关 failure evidence也：

```text
preserved
```

---

# 94. Selected Evidence

最终 pack需要区分：

```text
selected
historical
supporting
```

---

# 95. Evidence Pack Index

```text
EvidencePackIndex
├── release
├── candidate
├── stages
├── selectedEvidence
├── historicalFailures
├── exceptions
├── reports
└── indexHash
```

---

# 96. Human Readability

同时生成：

```text
evidence-pack-index.md
```

---

# 97. Machine Readability

至少：

```text
evidence-pack-manifest.json
```

---

# 98. Validation Run

```text
ReleaseCandidateValidationRun
├── validationRunId
├── releaseCandidateId
├── contextHash
├── pipelineVersionId
├── profile
├── status
├── stageRuns
├── selectedStageRuns
├── gateId nullable
├── evidencePackId nullable
├── startedAt
├── completedAt nullable
└── validationRunHash
```

---

# 99. Validation Status

```text
CREATED
RUNNING
PASS
FAIL
INDETERMINATE
CANCELLED
```

---

# 100. PASS

只有：

```text
ValidationGate PASS
+
EvidencePack finalized
```

---

# 101. Gate

```text
ValidationGate
├── gateId
├── validationRunId
├── policyVersion
├── stageResults
├── evidenceApplicabilityResults
├── freshnessResults
├── exceptionRefs
├── result
├── evaluatedAt
└── gateHash
```

---

# 102. Gate Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 103. FAIL

例如：

```text
required stage FAIL
non-waivable finding
artifact mismatch
invalid evidence
```

---

# 104. INDETERMINATE

例如：

```text
required evidence missing
required stage timeout ambiguous
evidence hash invalid
environment fingerprint unavailable
scanner result unreadable
```

---

# 105. SKIPPED Required Stage

最终：

```text
not PASS
```

---

# 106. Aggregate Gate Does Not Average

禁止：

```text
12/13 stages passed = 92% = acceptable
```

---

# 107. Validation Exceptions

```text
ValidationException
├── exceptionId
├── stageId
├── evidenceRef nullable
├── reason
├── riskAssessment
├── compensatingEvidenceRefs
├── approvedBy
├── approvedAt
├── expiresAt
├── contextHash
└── exceptionHash
```

---

# 108. Exception Does Not Rewrite Result

Stage：

```text
FAIL
```

仍保留。

Aggregate policy可以：

```text
PASS with exception refs
```

如果该 stage可豁免。

---

# 109. Q0 Non-Waivable

至少：

```text
artifact digest mismatch
build provenance mismatch
production secret detected
Q0 backend quality failure
architecture production-boundary failure
required migration failure
Supply Chain integrity failure
System Acceptance Q0 failure
Release Coverage Q0 gap
```

---

# 110. Security Vulnerability Exception

依 12N。

不能由 13D创建不同规则。

---

# 111. Performance Exception

依 12L政策。

---

# 112. Evidence Reuse

正式引入：

```text
EvidenceReusePolicy
```

---

# 113. Reuse Classes

```text
NEVER
EXACT_CANDIDATE
EXACT_ARTIFACT
EXACT_ARTIFACT_AND_POLICY
EXACT_ARTIFACT_AND_ENVIRONMENT_CLASS
FRESHNESS_BOUND
```

---

# 114. NEVER

例如：

```text
candidate identity stage
evidence compatibility stage
final pack assembly
```

每 run都重新评估。

---

# 115. EXACT_CANDIDATE

仅：

```text
same ReleaseCandidateId + contextHash
```

---

# 116. EXACT_ARTIFACT

适合部分：

```text
static unit test results
SBOM
```

但仍需 policy允许。

---

# 117. EXACT_ARTIFACT_AND_POLICY

例如：

```text
QualityGate
```

只有：

```text
same artifact
same QualityPolicyVersion
```

可复用。

---

# 118. EXACT_ARTIFACT_AND_ENVIRONMENT_CLASS

例如：

```text
certain System Acceptance evidence
```

还必须：

```text
same compatible AcceptanceEnvironmentDefinition
```

---

# 119. FRESHNESS_BOUND

例如：

```text
vulnerability scan
Testnet contract
DR drill
```

---

# 120. Reuse Decision

```text
EvidenceReuseDecision
├── evidenceRef
├── targetValidationRun
├── policy
├── compatibilityChecks
├── freshnessCheck
├── result
└── decisionHash
```

---

# 121. Reuse Result

```text
REUSABLE
NOT_REUSABLE
INDETERMINATE
```

---

# 122. No Implicit Reuse

CI cache hit：

```text
does not equal evidence reuse
```

必须有 `EvidenceReuseDecision`。

---

# 123. Cache

```text
ValidationCache
```

只缓存：

```text
dependencies
container layers
test artifacts
```

---

# 124. Cache Poisoning Safety

cache命中后：

```text
artifact/result hash still verified
```

---

# 125. Same Test Report File Name

不能作为 reuse identity。

---

# 126. Input Fingerprint

每 StageRun：

```text
inputFingerprint
```

至少包含：

```text
context hash
stage version
policy hash
relevant config
relevant tool versions
dependency stage evidence hashes
```

---

# 127. Stage Reuse Requires Same Relevant Input Fingerprint

---

# 128. Tool Upgrade

例如 scanner升级：

可能：

```text
inputFingerprint changes
```

导致重新执行。

---

# 129. Vulnerability DB Update

即使 scanner version没变：

```text
database version changes
```

fresh evidence可能需重跑。

---

# 130. Performance Baseline Update

必须：

```text
explicit baseline version
```

不能自动拿“昨天结果”比较。

---

# 131. Acceptance Catalog Update

`scenarioCatalogHash`变化：

System Acceptance evidence：

```text
not automatically reusable
```

---

# 132. Requirement Registry Update

`requirementRegistryHash`变化：

Coverage evidence：

```text
not reusable without compatibility review
```

---

# 133. API Contract Hash Change

API stage必须重跑。

---

# 134. Migration Set Change

Migration/System Acceptance相关stage重跑。

---

# 135. Frontend-Only Change

可以 impact analysis：

```text
backend static evidence maybe reusable
frontend/API/operator acceptance rerun
```

---

# 136. Backend-Only Change

frontend bundle exact不变：

部分 frontend build evidence可复用，

但：

```text
frontend-backend system scenarios
```

通常需重跑。

---

# 137. Docs-Only Change

如果只是普通 docs：

可不影响。

如果是：

```text
formal QSP spec / requirement registry
```

则 Traceability Stage受影响。

---

# 138. Hotfix Pipeline

正式规则：

```text
no “skip everything because urgent”
```

---

# 139. Hotfix Reuse

允许：

```text
reuse exact-compatible static evidence
```

但必须重跑：

```text
impacted Q0/Q1
identity/provenance
secret scan
supply-chain integrity
system acceptance impacted set
traceability
evidence compatibility
```

---

# 140. Hotfix Release Gate

仍：

```text
PASS / FAIL / INDETERMINATE
```

---

# 141. Rerun Policy

```text
RerunPolicy
├── maxAttempts
├── allowedFailureClasses
├── backoff
├── requiresEnvironmentReset
├── requiresHumanAck
└── policyHash
```

---

# 142. No Infinite Retry

---

# 143. Product Defect Retry

禁止：

```text
rerun until green
```

若无 artifact变化，

同一 deterministic product defect重复失败是正常。

---

# 144. Flaky Suspected

必须：

```text
classify
capture evidence
open test debt/defect
```

---

# 145. Required Q0 Flaky

不能靠：

```text
3次里1次PASS
```

过 Gate。

---

# 146. Cancellation

Stage被取消：

```text
CANCELLED
```

---

# 147. Required Cancelled Stage

最终 Gate：

```text
not PASS
```

---

# 148. Pipeline Cancel

取消 validation run：

```text
no Release evidence produced as PASS
```

---

# 149. Partial Evidence

仍可保留用于 debug。

---

# 150. Environment Failure

若Stage需 Acceptance Environment：

重建环境后：

```text
new StageRun
```

---

# 151. Environment Fingerprint Change

必须记录。

---

# 152. Performance Environment Drift

如果资源 profile变化超 policy：

Performance evidence：

```text
INCOMPATIBLE
```

---

# 153. System Acceptance Environment Drift

依 13B。

---

# 154. Migration Evidence Environment

必须至少记录：

```text
Postgres image digest
fromSchemaVersion
toSchemaVersion
migrationSetHash
```

---

# 155. DR Evidence Environment

记录：

```text
backup manifest
restore target
artifact/config/schema
```

---

# 156. Evidence Pack Directory Layout

建议：

```text
evidence-pack/
├── manifest/
│   ├── evidence-pack-manifest.json
│   ├── evidence-pack-index.md
│   └── hashes.sha256
├── identity/
├── provenance/
├── quality/
├── frontend/
├── architecture/
├── api/
├── migration/
├── security/
├── supply-chain/
├── performance/
├── acceptance/
├── traceability/
├── dr/
└── exceptions/
```

---

# 157. Directory Is Presentation

Authority：

```text
manifest + hashes
```

---

# 158. Evidence Pack Generation

必须在：

```text
controlled CI/release runner
```

完成。

---

# 159. No Developer Manual Zip As Formal Pack

---

# 160. Pack Immutability

发布后：

```text
content-addressed
```

或 registry/artifact-store immutable。

---

# 161. Evidence Pack Retention

12F：

```text
RELEASE_CHANGE_AUDIT
```

至少与 Release Record同生命周期。

---

# 162. Pack Rebuild

可以从相同 immutable evidence重新生成：

```text
presentation archive
```

但新的pack：

```text
new evidencePackId
```

且 hash若 canonical inputs相同应相同。

---

# 163. Pack Tamper Check

使用：

```text
hashes.sha256
manifest entry hashes
```

---

# 164. Signature

V1不强制数字签名。

未来可加。

---

# 165. Evidence Pack Validation

独立：

```text
EvidencePackValidator
```

验证：

```text
manifest schema
all entries exist
hashes match
bindings match
no forbidden secret
gate ref valid
```

---

# 166. Validation Before Release Approval

Human release review前：

```text
EvidencePackValidator PASS
```

---

# 167. Human Review Summary

Evidence Pack Index必须突出：

```text
Candidate identity
selected stage results
historical failures
waivers/exceptions
stale/incompatible evidence
SystemAcceptanceGate
ReleaseCoverageGate
SupplyChainGate
PerformanceGate
QualityGate
```

---

# 168. No Green-Only Summary

不能隐藏：

```text
previous FAIL
active waiver
```

---

# 169. Release Approval Binding

12E `Release`审批：

至少绑定：

```text
releaseCandidateId
ValidationGateHash
EvidencePackHash
```

---

# 170. Change After Approval

如果：

```text
new validation exception
new candidate artifact
new selected stage evidence
```

旧 approval：

```text
STALE
```

---

# 171. Release Candidate State

建议：

```text
DRAFT
→ VALIDATING
→ READY
```

`READY`前必须：

```text
ValidationGate PASS
EvidencePack finalized
```

---

# 172. Gate Re-evaluation

如果新外部信息：

```text
critical CVE
```

在 Release批准前出现，

Supply Chain evidence可能 stale：

```text
re-evaluate
```

---

# 173. Release Already Approved

之后出现新 CVE：

不重写历史 ValidationGate，

而创建：

```text
current exposure/security evaluation
```

遵 12N/12D。

---

# 174. Historical Truth

必须区分：

```text
what was known at validation time
```

与：

```text
what is known now
```

---

# 175. Evidence Timestamp Semantics

所有：

```text
createdAt
observedAt
validUntil
```

UTC。

---

# 176. No Build Wall Clock As Identity

---

# 177. Validation Clock

使用：

```text
QspClock/system UTC
```

用于 governance metadata。

---

# 178. Stage Duration

使用：

```text
monotonic elapsed time
```

---

# 179. Frontend

新增/扩展：

```text
Release / Validation
Release / Evidence Pack
```

---

# 180. Validation Run View

显示：

```text
candidate
context hash
pipeline version
stage DAG
selected stage runs
attempt history
gate
```

---

# 181. Stage View

显示：

```text
attempts
failure classification
evidence
input fingerprint
environment fingerprint
reused evidence
```

---

# 182. Evidence View

显示：

```text
type
hash
subject binding
tool/policy binding
freshness
applicability
```

---

# 183. Pack View

显示：

```text
manifest hash
pack hash
gate
exceptions
historical failures
download/export refs
```

---

# 184. No “Make Green” Button

---

# 185. Rerun Button

如提供：

必须根据：

```text
failure class
RerunPolicy
```

允许。

---

# 186. Product Defect Rerun Warning

同 artifact rerun：

```text
not expected to change outcome
```

但可以为复现目的运行。

---

# 187. RBAC

向 12A可增加：

```text
VALIDATION_READ
VALIDATION_RUN
VALIDATION_RERUN
VALIDATION_CANCEL
VALIDATION_EXCEPTION_APPROVE
EVIDENCE_PACK_READ
EVIDENCE_PACK_PUBLISH
```

---

# 188. Human-Only

至少：

```text
VALIDATION_EXCEPTION_APPROVE
EVIDENCE_PACK_PUBLISH
```

对正式 Release Candidate Human/release role治理。

---

# 189. SYSTEM CI

可以：

```text
create validation run
execute stages
evaluate deterministic gates
assemble draft evidence pack
```

---

# 190. SYSTEM Cannot

```text
approve exception
approve Release
```

---

# 191. AI

可以：

```text
summarize failed stages
summarize evidence
suggest rerun classification
draft release validation report
```

不能：

```text
mark PASS
select incompatible evidence
approve exception
publish final Release
```

---

# 192. Public API

建议：

```text
CreateReleaseValidationRunCommand
GetReleaseValidationRunQuery
ListReleaseValidationRunsQuery
GetValidationStageRunQuery
RerunValidationStageCommand
CancelValidationRunCommand
EvaluateValidationGateCommand
GetValidationGateQuery
GetEvidenceDescriptorQuery
ListValidationEvidenceQuery
GetEvidencePackQuery
ValidateEvidencePackCommand
PublishEvidencePackCommand
```

---

# 193. No Arbitrary Stage Command API

禁止：

```text
POST /validation/run-shell
```

---

# 194. No Mark Stage PASS API

---

# 195. Idempotency

Mutating API：

```text
12I Idempotency-Key
```

---

# 196. Optimistic Concurrency

Rerun / cancel / publish：

```text
expectedRevision
contextHash
```

---

# 197. Long Running

大 Stage：

```text
202 + stageRunRef
```

---

# 198. CI Trigger

正式主要由：

```text
release pipeline
```

调用。

---

# 199. Persistence

建议：

```text
validation_pipeline
validation_pipeline_version
validation_stage_definition_metadata
release_validation_run
validation_stage_run
validation_failure
validation_evidence
evidence_reuse_decision
validation_exception
validation_gate_result
evidence_pack
evidence_pack_entry
validation_audit
```

---

# 200. Raw Evidence

大文件：

```text
artifact store
```

DB：

```text
metadata + hash + ref
```

---

# 201. No Huge Test Report JSON In DB

---

# 202. Audit

至少：

```text
VALIDATION_RUN_CREATED
VALIDATION_STAGE_STARTED
VALIDATION_STAGE_COMPLETED
VALIDATION_STAGE_RERUN_REQUESTED
VALIDATION_RUN_CANCELLED
VALIDATION_EXCEPTION_APPROVED
VALIDATION_GATE_EVALUATED
EVIDENCE_REUSED
EVIDENCE_PACK_CREATED
EVIDENCE_PACK_VALIDATED
EVIDENCE_PACK_PUBLISHED
```

---

# 203. Evidence Reuse Audit

必须可查：

```text
which old evidence
why reusable
who/policy selected it
```

---

# 204. Observability Metrics

建议：

```text
qsp_validation_runs_total{profile,result}
qsp_validation_stage_runs_total{category,result}
qsp_validation_stage_duration_seconds{category}
qsp_validation_failures_total{classification,category}
qsp_validation_evidence_reuse_total{result,type}
qsp_validation_gate_total{result}
qsp_evidence_pack_validation_total{result}
```

---

# 205. No Candidate ID Metric Labels

---

# 206. Alerts

Release工程：

```text
RC_VALIDATION_FAILED
RC_VALIDATION_INDETERMINATE
RC_EVIDENCE_INCOMPATIBLE
RC_EVIDENCE_STALE
RC_EVIDENCE_PACK_INVALID
RC_ARTIFACT_BINDING_MISMATCH
RC_NON_WAIVABLE_FAILURE
```

---

# 207. Failure Notification

不要把所有 test failure发 production on-call。

默认：

```text
release/engineering channel
```

---

# 208. Release Incident

若发现：

```text
critical production-safety regression
```

可以建立 release-blocking incident/defect。

---

# 209. Gate Composition

正式 RC：

```text
QualityGate
AND SupplyChainGate
AND required PerformanceGate
AND SystemAcceptanceGate
AND ReleaseCoverageGate
AND MigrationGate
AND EvidenceCompatibility
```

全部满足 policy。

---

# 210. No Numeric Aggregate Score

---

# 211. Migration Gate

可以是：

```text
ValidationStage PASS
```

不必再新增全局模块。

---

# 212. API Contract Gate

同理。

---

# 213. Secret Scan Gate

同理。

---

# 214. Required Evidence Set

正式 ReleaseCandidate Evidence Pack至少包含：

```text
ReleaseValidationContext
BuildInputManifest
BuildProvenance
ArtifactDescriptors
SBOM
SupplyChainGate
Backend QualityGate
Frontend quality summary
Architecture report
API contract report
Migration report
Secret scan report
PerformanceGate
SystemAcceptanceReport
SystemAcceptanceGate
RequirementRegistry/hash
ScenarioCatalog/hash
TraceabilityMatrix
CoverageReport
ReleaseCoverageGate
ValidationGate
```

---

# 215. Conditional Evidence

按 policy：

```text
DR drill
Reproducibility comparison
External Testnet contract
```

---

# 216. Required Evidence Missing

```text
Evidence Pack invalid
```

---

# 217. Evidence Pack Schema Version

必须：

```text
formatVersion
```

---

# 218. Schema Evolution

新字段：

```text
backward-readable where practical
```

历史 pack仍可验证。

---

# 219. Evidence Pack Validator Version

记录：

```text
validatorVersion
```

---

# 220. Evidence Pack Secret Scan

Pack冻结前：

```text
secret scan
```

---

# 221. Pack Contains Synthetic Secret Sentinel

必须：

```text
FAIL
```

---

# 222. Manifest External Refs

每个 external artifact ref：

```text
URI/ref
content hash
size
```

---

# 223. External Ref Missing Later

历史 pack完整性：

```text
degraded/invalid
```

所以 Release evidence必须：

```text
retention-protected
```

---

# 224. Artifact Store Retention

与 12F：

```text
Release evidence retention
```

绑定。

---

# 225. Evidence Pack Export

允许：

```text
zip/tar
```

作为方便复制形式。

Authority仍：

```text
manifest + content hashes
```

---

# 226. No Secret In Archive Metadata

---

# 227. Validation Profile Matrix

建议：

| Stage | PR_FAST | MAINLINE | RELEASE_CANDIDATE | HOTFIX_RC |
|---|---:|---:|---:|---:|
| Identity | optional | yes | yes | yes |
| Backend Quality | yes | yes | yes | impacted/full Q0 |
| Frontend Quality | yes | yes | yes | impacted |
| Architecture | yes | yes | yes | yes |
| API Contract | impacted | yes | yes | impacted |
| Migration | impacted | yes | yes | impacted/full critical |
| Secret Scan | yes | yes | yes | yes |
| Supply Chain | partial | yes | yes | yes |
| Performance | no/targeted | targeted | required policy | impacted required |
| System Acceptance | selected | selected | full required | impacted + critical |
| Traceability | metadata | yes | yes | yes |
| Evidence Pack | no | no/optional | yes | yes |

---

# 228. Table Is Default Policy

实际 policy：

```text
versioned
```

---

# 229. Impact-Driven Selection

Hotfix/Mainline可消费 13C：

```text
ChangeImpactAnalysis
```

选择 required reruns。

---

# 230. Impact Selection Cannot Remove Non-Reusable Q0

---

# 231. Evidence Reuse Example — Backend Unchanged

如果只前端改动：

```text
backend artifact digest unchanged
QualityPolicy unchanged
```

Backend static test evidence可按 policy复用。

但：

```text
frontend-backend acceptance
```

需重跑。

---

# 232. Evidence Reuse Example — Same Source, New Build

即使 Git commit相同：

```text
artifact digest changed
```

old artifact-bound evidence：

```text
not reusable
```

除非 evidence本身仅source-bound且policy明确；Production RC默认保守。

---

# 233. Evidence Reuse Example — CVE DB New

artifact不变：

```text
old vulnerability scan may be STALE
```

需重跑。

---

# 234. Evidence Reuse Example — New Scenario Catalog

artifact不变：

```text
old acceptance run doesn't prove new required scenario
```

需：

```text
new acceptance evidence
```

---

# 235. Validation Context Compatibility

```text
ValidationContextComparator
```

输出：

```text
IDENTICAL
COMPATIBLE_FOR_STAGE
INCOMPATIBLE
INDETERMINATE
```

---

# 236. Stage-Specific Compatibility

不能只有：

```text
global same/different
```

---

# 237. Example

Backend unit tests：

不关心：

```text
AcceptanceEnvironment fake version
```

System Acceptance：

关心。

---

# 238. Comparator Is Deterministic

---

# 239. Evidence Selection

```text
EvidenceSelection
├── stageId
├── selectedStageRunId
├── selectedEvidenceRefs
├── selectionReason
├── reuseDecisions
└── selectionHash
```

---

# 240. Selection Rule

优先：

```text
latest applicable PASS
```

但：

```text
must not ignore later applicable FAIL
```

---

# 241. Important

如果：

```text
attempt 1 PASS
attempt 2 FAIL
```

当前 selected result不能继续选 attempt1绿色。

默认：

```text
latest completed applicable run determines stage state
```

---

# 242. Exception

如果 attempt2被明确分类为：

```text
harness/environment invalid run
```

需：

```text
formal invalidation decision
```

不能静默跳过。

---

# 243. Invalid Stage Run

可增加：

```text
INVALIDATED
```

治理状态，

但原 run仍保留。

---

# 244. StageRun Validity

```text
VALID
INVALIDATED
SUPERSEDED
```

---

# 245. Invalidation

必须：

```text
reason
Human/release governance or typed SYSTEM rule
audit
```

---

# 246. Product Failure Cannot Be Invalidated As Harness Error Without Evidence

---

# 247. Validation Gate Evaluation

使用：

```text
selected valid StageRuns
```

---

# 248. Historical Failure Visibility

仍显示所有非invalid product failures。

---

# 249. Report

生成：

```text
ReleaseCandidateValidationReport
```

---

# 250. Report Content

```text
candidate identity
context hash
pipeline version
stage DAG/results
attempt histories
failure classifications
evidence applicability
reused evidence
exceptions
ValidationGate
EvidencePack hash
```

---

# 251. Report Formats

```text
JSON
Markdown
```

---

# 252. Report Does Not Replace Pack

---

# 253. Frontend Status Semantics

至少：

```text
PASS
FAIL
INDETERMINATE
SKIPPED
CANCELLED
STALE
INCOMPATIBLE
WAIVED
```

颜色/图标区分。

---

# 254. WAIVED Not Green-Clean

---

# 255. INDETERMINATE Not Green

---

# 256. Historical Failure Badge

即使当前PASS：

```text
previous failures visible
```

---

# 257. Release Approval Screen

必须显示：

```text
ValidationGateHash
EvidencePackHash
active exceptions
historical failures
```

---

# 258. No Release Approval From Stale Pack

---

# 259. No Evidence Pack Auto-Publish On Partial Validation

---

# 260. Cancellation Semantics

取消：

```text
future queued stages stop
running stages cooperative cancel if safe
```

已完成 evidence保留。

---

# 261. External Scanner Timeout

不得假设：

```text
scan clean
```

结果：

```text
INDETERMINATE
```

---

# 262. Test Runner Crash

Stage：

```text
INDETERMINATE
```

除非 runner明确产出失败。

---

# 263. JUnit Test Failure

Stage：

```text
FAIL
```

---

# 264. Missing Test Report

即使 exit code 0：

```text
INDETERMINATE
```

如果 report required。

---

# 265. Process Exit Code Alone Is Not Evidence

---

# 266. Evidence Extractor

每 executor需要：

```text
typed EvidenceExtractor
```

---

# 267. Executor / Extractor Separation

```text
execute tool
→ collect raw outputs
→ parse/validate evidence
→ create ValidationEvidence
```

---

# 268. Unknown Tool Output

不得：

```text
assume PASS
```

---

# 269. Validation Adapter SPI

建议：

```java
public interface ValidationStageExecutor {
    StageExecutionOutcome execute(
        ValidationStageDefinition stage,
        ValidationExecutionContext context
    );
}
```

---

# 270. Evidence Extractor SPI

```java
public interface ValidationEvidenceExtractor {
    List<ValidationEvidence> extract(
        StageExecutionOutcome outcome,
        ValidationExecutionContext context
    );
}
```

---

# 271. Gate Evaluator

```java
public interface ValidationGateEvaluator {
    ValidationGateResult evaluate(
        ReleaseValidationContext context,
        List<StageEvaluation> stages,
        ValidationPolicy policy
    );
}
```

---

# 272. Pure Gate Evaluation

应：

```text
I/O-free where feasible
deterministic
```

---

# 273. Stage Orchestration

属于：

```text
application layer
```

---

# 274. CI Integration vs Runtime Service

V1优先：

```text
CI orchestrates
QSP stores/evaluates metadata
```

不建立复杂内部CI平台。

---

# 275. No Long-Lived Validation Worker Service Required

---

# 276. GitHub/GitLab/Jenkins Neutral

规格不绑定某CI厂商。

---

# 277. Scripts

建议：

```text
scripts/validation/
├── validate-candidate.sh
├── collect-evidence.sh
├── validate-evidence-pack.sh
└── print-validation-summary.sh
```

---

# 278. Shell Scripts

只能编排：

```text
typed known commands
```

不承载业务判断。

---

# 279. Business/Gate Decision

在：

```text
Java validation domain/application
```

或 versioned policy evaluator中。

---

# 280. CI YAML

只做：

```text
stage scheduling / artifacts / secrets refs
```

---

# 281. No Gate Logic Duplicated Across CI YAML

---

# 282. Release Candidate Validation Command

例如：

```text
./scripts/validation/validate-candidate.sh <releaseCandidateId>
```

---

# 283. No Arbitrary Artifact URL

candidate必须来自：

```text
QSP ReleaseCandidate registry
```

---

# 284. Evidence Pack Publication

必须：

```text
validate pack
→ persist metadata
→ immutable artifact store
```

---

# 285. Publication Idempotency

相同：

```text
validationRunId + manifestHash
```

重复：

```text
same logical pack
```

---

# 286. Different Manifest

新 pack版本/ID。

---

# 287. Pack Finalization

状态：

```text
DRAFT
VALIDATED
PUBLISHED
REVOKED
```

---

# 288. REVOKED

仅 governance状态：

```text
do not delete evidence
```

---

# 289. Revoke Example

发现：

```text
evidence corruption
```

---

# 290. Release Candidate With Revoked Pack

不能审批。

---

# 291. Pack Publication Human Requirement

可以 policy决定：

```text
SYSTEM assembles
Human publishes
```

或 SYSTEM publish after deterministic validation。

但任何：

```text
exception approval
```

仍 Human-only。

V1推荐：

```text
SYSTEM assembles + validates
release Human publishes
```

---

# 292. Evidence Pack Reproducibility

相同：

```text
context + selected evidence hashes + policy
```

应生成相同：

```text
manifestHash
```

---

# 293. GeneratedAt

如果影响 canonical hash：

应放：

```text
outside semantic hash
```

或规范化处理。

---

# 294. Semantic Hash

推荐：

```text
evidencePackHash
```

不依赖非语义当前时间。

---

# 295. Physical Archive Hash

zip/tar bytes可另有：

```text
archiveSha256
```

---

# 296. Semantic vs Physical

必须区分。

---

# 297. Evidence Pack Validator Tests

至少：

```text
missing entry
wrong hash
wrong candidate binding
wrong policy binding
stale required evidence
secret sentinel
revoked evidence
duplicate evidence ID
unknown media type
```

---

# 298. Validation Pipeline Tests

至少：

```text
stage dependency order
fail-fast
required skipped
required indeterminate
rerun
old failure retained
product defect no false rerun pass
environment rerun
evidence reuse accepted
evidence reuse rejected
cache != authority
```

---

# 299. Gate Tests

至少：

```text
all required PASS → PASS
required FAIL → FAIL
required INDETERMINATE → INDETERMINATE
required SKIPPED → not PASS
waivable Q1 + approved exception → policy result
non-waivable Q0 → FAIL
```

---

# 300. Evidence Applicability Tests

至少：

```text
same candidate → applicable
different backend digest → incompatible
different scenario catalog → acceptance stale/incompatible
different requirement registry → coverage stale
expired vulnerability scan → stale
missing binding → unknown
```

---

# 301. Rerun Tests

至少：

```text
attempt1 FAIL / attempt2 PASS
history retained
latest valid result selected

attempt1 PASS / attempt2 FAIL
stage becomes FAIL

attempt2 invalid harness run
formal invalidation required
```

---

# 302. Hotfix Tests

至少：

```text
impact analysis selects affected stages
non-reusable Q0 still runs
compatible static evidence reused
System Acceptance impacted scenarios rerun
traceability reruns
Evidence Pack rebuilt
```

---

# 303. Artifact Mutation Test

候选validation中 artifact digest变化：

```text
run invalid / fail
```

---

# 304. Candidate Rebuild Test

same Git commit new artifact：

```text
new candidate
old artifact evidence incompatible
```

---

# 305. Tool Version Change Test

scanner/tool版本变化：

```text
input fingerprint changes
```

---

# 306. CVE DB Freshness Test

old scan：

```text
STALE
```

---

# 307. Pack Secret Test

synthetic secret：

```text
pack validation FAIL
```

---

# 308. Pack Tamper Test

修改任一 evidence：

```text
hash mismatch
```

---

# 309. Pack Missing Historical Failure Test

如果 manifest policy要求历史失败：

遗漏：

```text
pack invalid
```

---

# 310. Release Approval Binding Test

Release approval使用：

```text
wrong EvidencePackHash
```

必须：

```text
DENY
```

---

# 311. Concurrency Tests

至少：

```text
two validation runs same candidate
two reruns same stage
pack finalize while stage reruns
exception approved while context changes
candidate revoked while validation running
```

---

# 312. One Current Formal Validation Run

可 policy规定：

```text
one ACTIVE RELEASE_CANDIDATE validation per candidate/pipeline version
```

---

# 313. Duplicate Run

应：

```text
return existing active run
or reject conflict
```

避免重复昂贵执行。

---

# 314. Multiple Historical Runs

允许。

---

# 315. Pack Freeze vs Rerun Race

一旦 pack冻结：

新 rerun不会修改旧 pack。

如需采用新证据：

```text
new pack
```

---

# 316. Validation Gate Freeze

与 pack绑定。

---

# 317. Candidate Revocation

12E candidate/release revoke后：

新 validation执行：

```text
blocked/cancelled
```

历史保留。

---

# 318. Architecture Tests

必须断言：

```text
validation module cannot build candidate artifact
validation module cannot mutate candidate artifact
validation module cannot deploy production
validation module cannot enable Live
validation module cannot approve Release
validation module cannot approve Promotion
validation module cannot activate RiskPolicy
AI cannot mark stage PASS
AI cannot approve exception
SYSTEM cannot approve governed exception
no arbitrary shell stage from DB
no mark-pass API
```

---

# 319. Frontend Tests

至少：

```text
stage DAG
PASS/FAIL/INDETERMINATE/SKIPPED
historical attempts
reuse badge
stale/incompatible evidence
active exception
non-waivable failure
Evidence Pack hash
ValidationGate hash
no make-green button
```

---

# 320. Persistence Tests

覆盖：

```text
immutable StageRun
attempt history
selected run
reuse decision
exception
gate
pack metadata
pack revoke
audit
```

---

# 321. Retention Tests

12F policy：

```text
pack + manifest + required evidence
```

不可在 Release生命周期内被purge。

---

# 322. DR Test

恢复 release governance DB后：

```text
Evidence Pack refs/hashes still resolvable
```

---

# 323. Supply Chain Integration Test

Evidence Pack本身：

```text
not embedded into app artifact
```

而作为外部 release evidence。

---

# 324. Observability Integration Test

validation failure：

```text
metric/alert
```

但不触发 production trading restriction。

---

# 325. Runbooks

Codex必须生成：

```text
docs/runbooks/RELEASE-CANDIDATE-VALIDATION.md
docs/runbooks/VALIDATION-STAGE-FAILURE.md
docs/runbooks/VALIDATION-EVIDENCE-REUSE.md
docs/runbooks/EVIDENCE-PACK-VALIDATION.md
docs/runbooks/HOTFIX-VALIDATION.md
```

---

# 326. RELEASE-CANDIDATE-VALIDATION

至少：

```text
freeze candidate
verify identity
run pipeline
review stages
evaluate gate
validate pack
publish pack
hand off to Release review
```

---

# 327. VALIDATION-STAGE-FAILURE

至少：

```text
classify product/harness/environment/external/policy/evidence
capture evidence
do not overwrite old run
decide rerun vs new candidate
```

---

# 328. VALIDATION-EVIDENCE-REUSE

至少：

```text
compare candidate
compare artifact
compare policy
compare environment
compare freshness
record reuse decision
```

---

# 329. EVIDENCE-PACK-VALIDATION

至少：

```text
manifest
entry hashes
candidate binding
gate refs
secret scan
historical failures
exceptions
retention refs
```

---

# 330. HOTFIX-VALIDATION

至少：

```text
change impact
reusable evidence
non-reusable critical stages
impacted acceptance
traceability
new pack
Human release approval
```

---

# 331. Implementation Tasks

## Task 1 — Validation Core Model

实现：

```text
ReleaseValidationContext
ValidationPipelineVersion
ValidationStageDefinition
ValidationStageRun
ValidationFailure
ValidationGate
```

## Task 2 — Pipeline Registry

code-defined/versioned stages与DAG。

## Task 3 — Stage Executors

适配：

```text
Maven
Node
scanner
performance
acceptance
traceability
```

## Task 4 — Evidence Model

实现：

```text
ValidationEvidence
EvidenceDescriptor
SubjectBinding
ToolBinding
PolicyBinding
```

## Task 5 — Evidence Applicability

实现：

```text
applicable/incompatible/stale/superseded/unknown
```

## Task 6 — Reuse Policy

实现 deterministic reuse decision。

## Task 7 — Input Fingerprints

按 stage计算。

## Task 8 — Rerun Governance

attempt/history/selection。

## Task 9 — Validation Exceptions

复用现有 policy边界。

## Task 10 — Aggregate Gate

整合：

```text
Quality
SupplyChain
Performance
SystemAcceptance
ReleaseCoverage
Migration
Security
```

## Task 11 — Evidence Pack

manifest/index/hash/entries。

## Task 12 — Evidence Pack Validator

完整性/secret/binding检查。

## Task 13 — Release Integration

12E candidate READY / Release approval绑定。

## Task 14 — 10F / 12P Integration

消费 pack/gate evidence。

## Task 15 — API

12I-compatible。

## Task 16 — RBAC

扩展 12A。

## Task 17 — Persistence

Flyway + jOOQ metadata tables。

## Task 18 — Frontend

Release Validation / Evidence Pack UI。

## Task 19 — CI Scripts

`validate-candidate.sh`等。

## Task 20 — Observability

metrics/alerts。

## Task 21 — Tests

完成 test matrix。

## Task 22 — Runbooks

生成第 325 节文件。

---

# 332. Recommended CI Pipeline

正式 Release Candidate：

```text
rc-freeze
→ rc-identity
→ rc-provenance
→ rc-backend-quality
→ rc-frontend-quality
→ rc-architecture
→ rc-api-contract
→ rc-migration
→ rc-secret-scan
→ rc-supply-chain
→ rc-performance
→ rc-system-acceptance
→ rc-traceability
→ rc-evidence-compatibility
→ rc-validation-gate
→ rc-evidence-pack
→ release-review
```

---

# 333. Parallelizable Stages

在 dependencies允许时：

```text
backend quality
frontend quality
architecture
secret scan
supply-chain scan
```

可并行。

---

# 334. Expensive Stages

```text
performance
system acceptance
DR drill
```

放在 cheap fail-fast后。

---

# 335. No Gate Outcome From CI Job Color Alone

---

# 336. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Validation Context:
- ReleaseCandidate:
- source:
- artifact digests:
- BuildIdentity:
- schema/migrations:
- registry/catalog:
- context hash:

Pipeline:
- version:
- profiles:
- stages:
- dependencies:
- fail-fast:
- parallel stages:

Stage Runs:
- statuses:
- attempts:
- rerun:
- invalidation:
- failure classification:
- input fingerprints:

Quality:
- backend:
- frontend:
- architecture:
- API contract:
- migration:

Security / Supply Chain:
- secret scan:
- SBOM:
- vulnerability:
- license:
- provenance:
- SupplyChainGate:

Performance:
- reports:
- gate:
- environment binding:

System Acceptance:
- report:
- gate:
- environment binding:

Traceability:
- registry:
- catalog:
- coverage report:
- ReleaseCoverageGate:

Evidence:
- descriptors:
- subject binding:
- tool binding:
- policy binding:
- freshness:
- applicability:

Evidence Reuse:
- policies:
- decisions:
- cache separation:
- hotfix behavior:

Validation Gate:
- result:
- non-waivable:
- exceptions:
- deterministic evaluation:

Evidence Pack:
- manifest:
- index:
- hashes:
- history:
- secret scan:
- validation:
- publication:
- retention:

Release Integration:
- RC READY:
- Release approval binding:
- ProductionAcceptance:
- ProductionReadiness:

RBAC:
- ...

Frontend:
- ...

Persistence:
- ...

Observability:
- metrics:
- alerts:

CI:
- ...

Runbooks:
- RELEASE-CANDIDATE-VALIDATION.md
- VALIDATION-STAGE-FAILURE.md
- VALIDATION-EVIDENCE-REUSE.md
- EVIDENCE-PACK-VALIDATION.md
- HOTFIX-VALIDATION.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- frontend tests
- validation pipeline integration
- EvidencePackValidator
- full RC validation dry run

Changed files:
- ...

Deferred:
- generic CI product
- distributed validation scheduler
- digital evidence signing
- multi-region validation
- automatic Release approval
- AI validation authority

TODO:
- ...

Blockers:
- ...
```

---

# 337. Acceptance Criteria

完成后必须满足：

1. Build ≠ Validation。
2. Validation ≠ Release Approval。
3. Stage ≠ Gate。
4. execution ≠ result selection。
5. evidence generated ≠ applicable。
6. applicable ≠ fresh。
7. fresh ≠ PASS。
8. pack ≠ log archive。
9. pack ≠ artifact registry。
10. validation PASS ≠ Production Acceptance。
11. validation PASS ≠ Readiness。
12. validation PASS ≠ Go-Live。
13. rerun ≠ new candidate。
14. rerun ≠ rewrite old result。
15. latest evidence ≠ applicable evidence。
16. cache ≠ reusable evidence。
17. same commit ≠ same candidate。
18. same tag ≠ same artifact。
19. same artifact ≠ same policy。
20. same artifact ≠ same catalog。
21. same artifact ≠ same vulnerability knowledge。
22. skipped ≠ PASS。
23. cancelled ≠ FAIL/PASS。
24. indeterminate ≠ PASS。
25. waived ≠ clean。
26. partial pipeline ≠ full validation。
27. exact ReleaseCandidate绑定。
28. backend/frontend artifact digests绑定。
29. BuildIdentity绑定。
30. source revision绑定。
31. migration set绑定。
32. validation policy绑定。
33. registry/catalog绑定。
34. stages versioned。
35. dependencies explicit。
36. required skipped not pass。
37. required indeterminate not pass。
38. rerun new immutable StageRun。
39. old failures preserved。
40. deterministic evidence selection。
41. explicit reuse。
42. no reuse across digest mismatch。
43. no incompatible schema reuse。
44. policy/catalog compatibility review完成。
45. artifact-bound evidence digest完成。
46. environment-bound evidence fingerprint完成。
47. scenario evidence versions完成。
48. scanner/database version完成。
49. performance binding完成。
50. evidence hashes完成。
51. pack manifest hash完成。
52. no secret plaintext。
53. failures/waivers not hidden。
54. cache optimization only。
55. pipeline never rebuilds candidate。
56. candidate bytes immutable。
57. pipeline cannot approve Release。
58. AI cannot mark PASS。
59. AI cannot approve waiver。
60. SYSTEM deterministic execution only。
61. Release approval binds exact hashes。
62. canonical validation chain完成。
63. cost-aware ordering完成。
64. context model完成。
65. context immutable。
66. candidate mutation creates new context。
67. pipeline versioning完成。
68. profiles完成。
69. hotfix profile不跳safety。
70. stage definitions完成。
71. stage categories完成。
72. recommended RC stages完成。
73. executor types完成。
74. no arbitrary DB shell stage。
75. dependency types完成。
76. identity fail-fast完成。
77. provenance stage完成。
78. backend quality完成。
79. frontend quality完成。
80. architecture stage完成。
81. API contract stage完成。
82. migration stage完成。
83. secret scan完成。
84. supply chain完成。
85. performance完成。
86. system acceptance完成。
87. traceability完成。
88. evidence compatibility完成。
89. Evidence Pack stage完成。
90. StageRun model完成。
91. statuses完成。
92. timeout semantics完成。
93. immutable results完成。
94. rerun attempts完成。
95. fail→pass history完成。
96. rerun eligibility完成。
97. code fix new candidate语义完成。
98. harness/environment rerun完成。
99. ValidationFailure完成。
100. failure classification完成。
101. evidence model完成。
102. evidence types完成。
103. subject binding完成。
104. applicability完成。
105. freshness完成。
106. static/dynamic distinction完成。
107. applicability before freshness完成。
108. tool/policy binding完成。
109. environment binding完成。
110. descriptor完成。
111. Evidence Pack完成。
112. manifest完成。
113. canonicalization完成。
114. manifest/pack hash区分完成。
115. no secret完成。
116. curated evidence semantics完成。
117. failed evidence保留完成。
118. selected/historical/supporting区分完成。
119. index完成。
120. JSON/Markdown outputs完成。
121. ValidationRun完成。
122. PASS requires gate+pack完成。
123. ValidationGate完成。
124. aggregate no score完成。
125. exception model完成。
126. exception doesn't rewrite stage完成。
127. Q0 non-waivable完成。
128. reuse classes完成。
129. reuse decision完成。
130. no implicit cache reuse完成。
131. cache hash verify完成。
132. input fingerprints完成。
133. tool/CVE DB change触发完成。
134. baseline/catalog/registry change语义完成。
135. frontend/backend/docs impact reuse完成。
136. hotfix规则完成。
137. rerun policy完成。
138. no infinite retry。
139. no rerun-until-green。
140. flaky Q0不能1-of-N pass。
141. cancellation semantics完成。
142. environment rerun完成。
143. perf/acceptance env drift完成。
144. migration/DR env binding完成。
145. pack layout完成。
146. immutable publication完成。
147. retention完成。
148. tamper validation完成。
149. no manual developer formal pack。
150. independent pack validator完成。
151. human summary显示historical failures。
152. release approval binding完成。
153. state transitions完成。
154. new CVE current evaluation semantics完成。
155. historical known-at-time truth完成。
156. UTC/monotonic time semantics完成。
157. frontend validation UI完成。
158. no make-green按钮。
159. rerun UI policy完成。
160. RBAC完成。
161. SYSTEM/AI boundary完成。
162. API完成。
163. no run-shell/no mark-pass API。
164. idempotency/concurrency完成。
165. persistence完成。
166. raw evidence externalized完成。
167. audit完成。
168. evidence reuse audit完成。
169. metrics完成。
170. no candidate metric labels。
171. alerts完成。
172. production on-call separation完成。
173. gate composition完成。
174. required evidence set完成。
175. conditional evidence policy完成。
176. pack schema version完成。
177. pack secret scan完成。
178. external ref hashes完成。
179. retention-protected refs完成。
180. export semantics完成。
181. profile matrix完成。
182. impact-driven selection完成。
183. non-reusable Q0 preserved。
184. reuse examples semantics完成。
185. context comparator完成。
186. stage-specific compatibility完成。
187. evidence selection完成。
188. latest fail cannot hide behind old pass。
189. invalidation governance完成。
190. gate uses selected valid runs。
191. report完成。
192. status rendering完成。
193. historical failure badge完成。
194. release approval screen hashes完成。
195. no stale pack approval。
196. cancellation preserves evidence。
197. scanner timeout indeterminate。
198. runner crash indeterminate。
199. JUnit fail=FAIL。
200. missing report indeterminate。
201. exit code alone not evidence。
202. executor/extractor separation完成。
203. SPI完成。
204. pure gate evaluation完成。
205. CI/runtime boundary完成。
206. no internal CI platform overbuild。
207. scripts完成。
208. gate logic not duplicated in CI YAML。
209. candidate registry-only invocation完成。
210. pack publication idempotency完成。
211. pack states/revoke完成。
212. revoked pack blocks approval。
213. publication governance完成。
214. pack reproducibility完成。
215. semantic/physical hash distinction完成。
216. pack validator tests完成。
217. pipeline tests完成。
218. gate tests完成。
219. applicability tests完成。
220. rerun tests完成。
221. hotfix tests完成。
222. artifact mutation test完成。
223. candidate rebuild test完成。
224. tool/CVE freshness tests完成。
225. pack secret/tamper/history tests完成。
226. approval binding test完成。
227. concurrency tests完成。
228. one active formal run policy完成。
229. pack freeze race完成。
230. candidate revoke handling完成。
231. Architecture Tests完成。
232. frontend tests完成。
233. persistence tests完成。
234. retention/DR tests完成。
235. supply-chain integration完成。
236. observability integration完成。
237. runbooks全部生成。
238. recommended CI pipeline完成。
239. `mvn test`通过。
240. `mvn verify`通过。
241. frontend tests通过。
242. EvidencePackValidator通过。
243. full RC validation dry run通过。

---

# 338. Final Constraint

QSP Release Candidate Validation 必须始终遵循：

```text
Frozen ReleaseCandidate
→ Exact Validation Context
→ Versioned Validation Pipeline
→ Deterministic Stage Execution
→ Typed Evidence
→ Applicability Check
→ Freshness Check
→ Stage Evaluation
→ Aggregate ValidationGate
→ Immutable Evidence Pack
→ Human Release Review
```

Evidence 必须始终遵循：

```text
Evidence
→ exact subject binding
→ exact producer stage
→ exact tool/policy binding
→ content hash
→ applicability
→ freshness
→ selection/reuse decision
```

Stage rerun必须：

```text
old StageRun preserved
→ new StageRun
→ explicit selection
→ historical failure visible
```

Hotfix必须：

```text
Change Impact
→ reusable compatible evidence
→ non-reusable critical stages
→ impacted Q0/Q1 reruns
→ System Acceptance
→ Traceability
→ new ValidationGate
→ new Evidence Pack
```

绝不：

```text
same Git commit
→ assume old validation applies
```

绝不：

```text
new build
→ reuse old artifact-bound PASS
```

绝不：

```text
required stage SKIPPED
→ overall PASS
```

绝不：

```text
scanner timeout
→ assume clean
```

绝不：

```text
exit code 0
→ assume evidence valid
```

绝不：

```text
attempt 1 PASS
attempt 2 FAIL
→ keep showing green attempt 1
```

绝不：

```text
product defect
→ rerun until green
```

绝不：

```text
cache hit
→ call evidence reusable
```

绝不：

```text
Evidence Pack
→ hide previous failures or active exceptions
```

绝不：

```text
ValidationGate PASS
→ auto approve Release
```

绝不：

```text
Release approved
→ auto deploy / auto enable Live
```

绝不：

```text
AI
→ mark stage PASS / approve exception
```

必须始终成立：

```text
ReleaseValidationContext
= exact candidate identity being validated

ValidationPipelineVersion
= versioned validation contract

ValidationStageDefinition
= typed stage responsibility

ValidationStageRun
= immutable concrete execution attempt

ValidationEvidence
= typed artifact-bound proof

EvidenceApplicability
= whether evidence belongs to the candidate

EvidenceFreshness
= whether time-sensitive evidence remains current

EvidenceReuseDecision
= explicit proof that prior evidence may be reused

ValidationGate
= deterministic aggregate validation result

EvidencePackManifest
= immutable index of exact selected and historical evidence

EvidencePack
= release-candidate validation evidence bundle

Human Release Approval
= separate governance decision bound to exact Gate/Pack hashes
```

只有当 QSP 能明确回答：

```text
这个Release Candidate的exact backend/frontend digest是什么？
每个Validation Stage实际验证的是哪个artifact和哪版policy？
为什么这份QualityGate可以用于当前Candidate？
为什么这份Vulnerability Scan已经STALE？
为什么某份System Acceptance证据不能跨Scenario Catalog版本复用？
一个Stage第一次FAIL、第二次PASS时，原始FAIL在哪里？
如果第二次反而FAIL，为什么不能继续选第一次绿色结果？
Hotfix到底复用了哪些Evidence、为什么允许复用、哪些Q0仍必须重跑？
Evidence Pack里每个文件的hash是否都能验证？
Pack里有没有任何secret？
Release审批绑定的是哪个ValidationGateHash和EvidencePackHash？
```

QSP 才真正拥有可审计、可重放、不可“挑绿结果”的 Release Candidate 验证流水线，而不是把一堆互不绑定的CI报告拼成“看起来都通过了”。
