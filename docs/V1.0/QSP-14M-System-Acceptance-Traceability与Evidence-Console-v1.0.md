# QSP-14M System Acceptance / Traceability 与 Evidence Console v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: System Acceptance / Requirement Traceability / Release Validation / Evidence Governance / Evidence Pack  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/system/acceptance`
> - `/system/acceptance/scenarios`
> - `/system/acceptance/scenarios/:scenarioId`
> - `/system/acceptance/runs`
> - `/system/acceptance/runs/:acceptanceRunId`
> - `/system/traceability`
> - `/system/traceability/requirements/:requirementId`
> - `/system/release-validation`
> - `/system/release-validation/:releaseValidationId`
> - `/system/evidence`
> - `/system/evidence/:evidenceId`
> - `/system/evidence-packs`
> - `/system/evidence-packs/:evidencePackId`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md`
> - `QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md`
> - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`
> - `QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14I-Operations-Observability与Incident-Job-Console-v1.0.md`
> - `QSP-14J-Release-Deployment与Configuration-Governance-Console-v1.0.md`
> - `QSP-14L-Data-Integrity-Backup-DR与Lifecycle-Governance-Console-v1.0.md`

---

# 1. Objective

QSP 的正式规格已经不再是少量页面和接口，而是一整套：

```text
Requirement
→ Invariant
→ Test Obligation
→ Acceptance Scenario
→ Assertion
→ Evidence
→ Gate
→ Release Validation
→ Evidence Pack
→ Human Release Review
```

如果 Operator Console 只给出：

```text
Tests Passed: 98.7%
Release: Green
```

则会隐藏最重要的问题：

```text
剩下1.3%是不是Q0？
某个Q0是不是根本没有Scenario？
Scenario存在，但Fixture是不是绕过了真正的行为？
Scenario是否跑在正确Release Candidate上？
Evidence是否来自旧Artifact？
Evidence是否来自错误Environment？
Performance结果是否使用了不同Config？
某个Run FAIL后重跑PASS，UI是不是把FAIL历史藏掉了？
某个Stage被标INVALID是因为Harness坏了，还是Product真的FAIL？
Evidence还是新鲜的吗？
Requirement是否已经修改导致旧Evidence STALE？
System Acceptance PASS以后，Coverage Gate是不是仍然MISSING？
RC Validation PASS以后，为什么仍然不是Production Acceptance？
Evidence Pack到底绑定哪个Candidate / Gate / Policy / Hash？
```

因此 14M 正式建立：

```text
Formal Markdown Specifications
→ Derived Requirement Registry
→ Acceptance Obligations
→ Scenario Catalog
→ Scenario Boundary
→ Assertions
→ Acceptance Environment
→ Exact Candidate Execution
→ Evidence Records
→ Coverage Evaluation
→ SystemAcceptanceGate
→ ReleaseCoverageGate
→ RC Validation Pipeline
→ Evidence Compatibility / Freshness
→ Evidence Pack
→ Release Review Handoff
```

核心原则：

> **Acceptance Console 必须展示“要求是什么、由什么Scenario证明、Scenario到底测试了什么、Evidence属于哪个Candidate、当前是否仍适用”。它不能用通过率、最近一次绿色Run或人工改状态来替代正式证据链。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Formal Markdown Spec
≠ Requirement Registry

Requirement Registry
≠ Source Of Truth

Requirement
≠ Test

Requirement
≠ Scenario

Test
≠ Acceptance Scenario

Scenario
≠ Assertion

Assertion
≠ Evidence

Evidence
≠ Gate

SystemAcceptanceGate
≠ ReleaseCoverageGate

System Acceptance PASS
≠ Coverage Complete

Coverage Complete
≠ Release Validation PASS

Release Validation PASS
≠ Release Approval

Release Approval
≠ Deployment

Deployment
≠ Production Acceptance

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live

Scenario Exists
≠ Requirement Covered

Scenario PASS
≠ Requirement Covered If Boundary Is Wrong

Fixture Precondition
≠ Behavior Under Test

Fixture Seeded State
≠ Transition Tested

Environment Started
≠ Environment Valid

Acceptance Environment
≠ Production

Acceptance Data
≠ Production Data

Fake Exchange
≠ Real Exchange

Fake AI
≠ Real AI Provider

Scenario Run
≠ Evidence Applicable

Evidence Applicable
≠ Evidence Fresh

Evidence Fresh
≠ Evidence Sufficient

Evidence Reuse
≠ CI Cache Reuse

Same Commit
≠ Same Release Candidate

Same Source Revision
≠ Same Artifact Digest

Same Artifact
≠ Same Runtime Context

Latest Run
≠ Applicable Run

Latest PASS
≠ Valid PASS

Rerun PASS
≠ Historical FAIL Deleted

Invalid Run
≠ Product PASS

Harness Failure
≠ Product Failure

Product Failure
≠ Harness Invalidity

Waiver
≠ PASS

Waiver
≠ Evidence

Exception
≠ Gate Override

Q0
≠ Waivable By Percentage

Evidence Pack
≠ Folder Of Files

Evidence Pack
≠ Release Approval

Evidence Pack Hash
≠ Candidate Hash

ValidationGate Hash
≠ EvidencePack Hash

Acceptance Coverage
≠ Code Coverage

Traceability
≠ Hyperlink Collection

Requirement Change
≠ Old Evidence Still Applicable

Incident Regression
≠ Optional Nice-To-Have

Acceptance Debt
≠ Hidden Backlog
```

---

# 3. Canonical Source Of Truth

必须永久成立：

```text
Formal Markdown Specifications
= upstream authoritative requirements
```

而：

```text
Machine-readable Requirement Registry
= derived projection
```

---

# 4. No Reverse Authority

禁止：

```text
edit Requirement Registry in UI
→ silently rewrite specification meaning
```

Requirement变更必须：

```text
formal spec change
→ registry regeneration/import
→ impact analysis
```

---

# 5. Core Invariants

必须永久成立：

```text
frontend
must not create authoritative requirements from arbitrary text

frontend
must not mark Requirement COVERED manually

frontend
must not mark Scenario PASS manually

frontend
must not mark Evidence applicable manually without governed decision

frontend
must not infer Gate PASS from visible green cards

frontend
must not average Q0 failures into a percentage

frontend
must not hide failed historical attempts

frontend
must not select an older PASS over a newer applicable FAIL

frontend
must not treat invalidated product failure as harness invalidity

frontend
must not fabricate evidence

frontend
must not edit immutable evidence

frontend
must not replace exact artifact identity with branch/tag name

frontend
must not reuse evidence based on commit equality alone

frontend
must not treat test cache hit as evidence reuse

frontend
must not compare incompatible evidence as equivalent

frontend
must not create release approval

frontend
must not create Production Acceptance

frontend
must not enable Live

backend
must bind every formal acceptance run to exact candidate identity

backend
must bind every run to exact environment fingerprint

backend
must bind every scenario to exact version

backend
must bind every fixture catalog to exact version

backend
must bind assertions to evidence records

backend
must evaluate applicability before freshness

backend
must preserve all stage attempts

backend
must preserve historical failures

backend
must distinguish INVALID_RUN from PRODUCT_FAIL

backend
must require formal invalidation reason/evidence

backend
must treat Q0 missing/stale/invalid evidence as blocking

backend
must preserve immutable EvidencePack manifest/hash

backend
must bind release review to exact ValidationGateHash and EvidencePackHash

page load
must be read-only

all evidence downloads
must be permissioned and integrity-checked
```

---

# 6. Scope

本规格定义：

```text
Acceptance Overview
Requirement Registry
Requirement Detail
Requirement Risk Classification
Acceptance Obligation
Scenario Catalog
Scenario Boundary
Scenario Assertions
Fixture Dependencies
Acceptance Run List / Detail
Acceptance Environment Identity
Run Attempts
Run Invalidation
Evidence Records
Evidence Applicability
Evidence Freshness
Coverage Status
SystemAcceptanceGate
ReleaseCoverageGate
Change Impact Analysis
Defect Regression Trace
Incident Regression Trace
Acceptance Debt
RC Validation Pipeline
Stage Runs
Stage Selection
Evidence Reuse Decision
Evidence Compatibility
Evidence Pack
Evidence Pack Validation
Release Review Handoff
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
browser test authoring IDE
arbitrary Playwright code editor
arbitrary shell test execution
manual PASS button
manual requirement coverage override
generic CI replacement
generic artifact repository
generic test-management suite
bug tracker replacement
source-code spec editor
release approval bypass
production deployment execution from acceptance page
Production Acceptance execution from acceptance page
Go-Live execution
```

---

# 8. Routes

正式：

```text
/system/acceptance
/system/acceptance/scenarios
/system/acceptance/scenarios/:scenarioId
/system/acceptance/runs
/system/acceptance/runs/:acceptanceRunId

/system/traceability
/system/traceability/requirements/:requirementId

/system/release-validation
/system/release-validation/:releaseValidationId

/system/evidence
/system/evidence/:evidenceId

/system/evidence-packs
/system/evidence-packs/:evidencePackId
```

---

# 9. Route Names

```text
system.acceptance
system.acceptanceScenarios
system.acceptanceScenarioDetail
system.acceptanceRuns
system.acceptanceRunDetail
system.traceability
system.requirementDetail
system.releaseValidation
system.releaseValidationDetail
system.evidence
system.evidenceDetail
system.evidencePacks
system.evidencePackDetail
```

---

# 10. Permissions

复用 canonical catalog：

```text
ACCEPTANCE_READ
ACCEPTANCE_RUN
ACCEPTANCE_INVALIDATE_RUN

TRACEABILITY_READ
TRACEABILITY_REGENERATE

RELEASE_VALIDATION_READ
RELEASE_VALIDATION_RUN
RELEASE_VALIDATION_INVALIDATE_RUN

EVIDENCE_READ
EVIDENCE_EXPORT

EVIDENCE_PACK_READ
EVIDENCE_PACK_BUILD
EVIDENCE_PACK_VALIDATE

RELEASE_REVIEW_READ
```

实际名称以 12A / 13A-D 为准。

---

# 11. No Acceptance Superuser

禁止：

```text
MARK_ALL_PASS
FORCE_COVERED
IGNORE_Q0
OVERRIDE_ALL_GATES
```

---

# 12. Acceptance Overview

`/system/acceptance`

至少包含：

```text
Current Candidate
SystemAcceptanceGate
ReleaseCoverageGate
RC ValidationGate
Q0 Coverage
Q1 Coverage
Missing Requirements
Stale Evidence
Invalid Runs
Failed Latest Applicable Runs
Environment Health
Recent Acceptance Runs
Evidence Pack State
Acceptance Debt
```

---

# 13. No Overall Percentage As Primary Status

允许显示：

```text
counts
```

例如：

```text
Q0 Covered: 142 / 145
```

但主状态必须：

```text
BLOCKED
```

如果有任一 mandatory Q0 gap。

---

# 14. Forbidden UX

禁止：

```text
97.9% Passed
→ Green
```

---

# 15. Requirement Registry

来自 13C。

```text
FormalRequirementView
├── requirementId
├── documentId
├── documentVersion
├── sectionRef
├── requirementText
├── category
├── riskClass
├── acceptanceRequired
├── status
├── supersededBy nullable
├── requirementHash
└── registryVersion
```

---

# 16. Requirement IDs

必须 stable，例如：

```text
QSP-14L-REQ-001
```

---

# 17. Requirement Risk

正式：

```text
Q0
Q1
Q2
Q3
```

---

# 18. Q0

定义：

```text
critical correctness / financial / safety / production authority / integrity requirement
```

---

# 19. Q0 Coverage

必须：

```text
system acceptance obligation
```

---

# 20. Requirement Status

至少：

```text
ACTIVE
SUPERSEDED
RETIRED
INVALID_SOURCE
```

---

# 21. Registry Provenance

Requirement detail必须显示：

```text
source document
document version
section
source hash
registry generation version
generatedAt
```

---

# 22. Registry Is Derived

页面固定 banner：

```text
Formal Markdown specifications are the authoritative source.
This registry is a derived traceability projection.
```

---

# 23. Acceptance Obligation

```text
AcceptanceObligationView
├── obligationId
├── requirementId
├── obligationType
├── requiredScenarioRefs
├── requiredAssertionTypes
├── requiredEvidenceTypes
├── riskClass
├── policyVersion
└── obligationHash
```

---

# 24. Obligation Types

至少：

```text
SYSTEM_ACCEPTANCE
CONTRACT
ARCHITECTURE
DETERMINISM
SECURITY
PERFORMANCE
RECOVERY
MANUAL_REVIEW
```

---

# 25. Scenario Catalog

`/system/acceptance/scenarios`

来自 13A / 13C。

---

# 26. Scenario Definition

```text
AcceptanceScenarioView
├── scenarioId
├── scenarioVersion
├── title
├── group
├── riskClass
├── requirementRefs
├── boundary
├── fixtureRefs
├── environmentRequirements
├── assertions
├── evidenceContract
├── state
├── owner
├── scenarioHash
└── updatedAt
```

---

# 27. Scenario Groups

复用 13A：

```text
GROUP-A Core Trading
GROUP-B Recovery
GROUP-C Research
GROUP-D Governance/Security
GROUP-E Release/Go-Live
GROUP-F DR/Integrity
GROUP-G Operator UI
```

---

# 28. Scenario Boundary

必须显示：

```text
BEHAVIOR_UNDER_TEST
FIXTURE_PRECONDITION
OUT_OF_SCOPE
FORBIDDEN_BYPASS
```

---

# 29. Why Boundary Matters

例如：

```text
SELL scenario
```

可以 fixture seed：

```text
OPEN Position
```

如果 Entry不是本Scenario目标。

但：

```text
BUY scenario
```

不能 fixture seed：

```text
Order
Fill
Position
```

然后声称：

```text
BUY flow covered
```

---

# 30. Fixture Preconditions Do Not Count As Tested Transition

固定：

```text
pre-seeded behavior
≠ exercised behavior
```

---

# 31. Scenario Detail

Sections：

```text
Identity
Version
Risk Class
Requirements
Boundary
Fixtures
Environment
Steps
Assertions
Evidence Contract
Recent Runs
Coverage Contribution
Change History
Audit
```

---

# 32. Scenario State

至少：

```text
ACTIVE
DRAFT
DEPRECATED
SUPERSEDED
INVALID
```

---

# 33. Scenario Change

新语义：

```text
new scenario version/hash
```

不能静默覆盖历史。

---

# 34. Assertions

```text
ScenarioAssertionView
├── assertionId
├── scenarioId
├── assertionType
├── subjectType
├── expectedCondition
├── authoritySource
├── evidenceType
├── blocking
└── assertionHash
```

---

# 35. Authority-Backed Assertions

必须说明：

```text
DB
Domain API
Audit
FakeExchange
FakeMarket
UI
Metric
Artifact
```

---

# 36. No Screenshot-Only Critical Assertion

Q0不得只依赖：

```text
looks correct in screenshot
```

必须有 authoritative state evidence。

---

# 37. Fixtures

Scenario detail显示：

```text
fixtureCatalogVersion
fixtureSetId
initialStateHash
setupMode
```

---

# 38. Setup Modes

复用 13B：

```text
DIRECT_AUTHORITY_SEED
DOMAIN_API_SEED
EXTERNAL_FAKE_SEED
COMPOSED
```

---

# 39. Direct Seed Boundary

只能构造：

```text
out-of-scope preconditions
```

不能绕过：

```text
behavior under test
```

---

# 40. Acceptance Environment

每Run必须绑定：

```text
AcceptanceEnvironmentIdentity
├── environmentId
├── namespace
├── releaseCandidateId
├── artifactDigests
├── schemaVersion
├── configRevision
├── configHash
├── fixtureCatalogVersion
├── fakeExchangeVersion
├── fakeMarketVersion
├── fakeAiVersion
├── clockControllerVersion
├── environmentFingerprint
└── productionGuardState
```

---

# 41. Production Guard

必须：

```text
PASS
```

才能运行 System Acceptance。

---

# 42. Production Identity Unknown

必须：

```text
FAIL CLOSED
```

---

# 43. Acceptance Run

```text
AcceptanceRunView
├── acceptanceRunId
├── releaseCandidateId
├── scenarioId
├── scenarioVersion
├── environmentIdentity
├── attemptNo
├── state
├── result
├── startedAt
├── completedAt nullable
├── assertionSummary
├── evidenceRefs
├── invalidationState
├── jobRef
└── runHash
```

---

# 44. Run State

```text
QUEUED
RUNNING
COMPLETED
FAILED_TO_EXECUTE
CANCELLED
INDETERMINATE
```

---

# 45. Scenario Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 46. Execution State ≠ Scenario Result

例如：

```text
COMPLETED + FAIL
```

是正常 product failure。

---

# 47. Attempt Immutability

Rerun：

```text
new attempt
```

不能覆盖旧 attempt。

---

# 48. Historical Failures Preserved

必须永久显示：

```text
Attempt 1 FAIL
Attempt 2 PASS
```

---

# 49. Latest Applicable Valid Attempt

当前 Scenario状态由 backend选择：

```text
latest
+ applicable
+ valid
```

attempt。

---

# 50. No Cherry Pick

禁止：

```text
Attempt 1 PASS
Attempt 2 FAIL
→ choose Attempt 1 as current
```

---

# 51. Run Invalidation

仅用于：

```text
harness/environment/evidence invalidity
```

---

# 52. Invalidation State

```text
VALID
INVALIDATED
INVALIDATION_REQUESTED
```

---

# 53. Invalidation Reason

至少：

```text
HARNESS_DEFECT
ENVIRONMENT_INVALID
FIXTURE_INVALID
FAKE_SYSTEM_INVALID
EVIDENCE_CORRUPTED
CLOCK_CONTROL_INVALID
WRONG_CANDIDATE
WRONG_POLICY
```

---

# 54. Product Failure Is Not Invalidation

禁止：

```text
real application defect
→ invalidate FAIL
→ rerun after manual state tweak
```

---

# 55. Product Defect Fix

必须：

```text
new artifact digest
→ new Release Candidate
→ new validation
```

---

# 56. Invalidation Governance

必须：

```text
reason
evidence
actor
timestamp
scope
```

并 audit。

---

# 57. Acceptance Run Detail

Sections：

```text
Candidate Identity
Scenario
Environment
Fixture Identity
Initial State Hash
Run Timeline
Assertions
Evidence
Failure Details
Invalidation
Job
Logs Metadata
Artifacts
Audit
```

---

# 58. Initial State Hash

必须：

```text
verified before scenario
```

---

# 59. Acceptance Run Logs

只显示：

```text
sanitized bounded logs metadata/excerpt
```

不作为唯一 evidence。

---

# 60. Evidence Record

`/system/evidence`

```text
EvidenceRecordView
├── evidenceId
├── evidenceType
├── subjectType
├── subjectRef
├── releaseCandidateId
├── artifactDigest nullable
├── environmentFingerprint nullable
├── scenarioRef nullable
├── stageRef nullable
├── toolIdentity
├── policyRef
├── generatedAt
├── validUntil nullable
├── applicability
├── freshness
├── integrityState
├── artifactRef
├── evidenceHash
└── metadata
```

---

# 61. Evidence Types

至少：

```text
TEST_RESULT
ASSERTION_RESULT
DB_SNAPSHOT
API_SNAPSHOT
AUDIT_TRACE
UI_ASSERTION
PERFORMANCE_RESULT
SECURITY_SCAN
SUPPLY_CHAIN
MIGRATION_RESULT
DETERMINISM_RESULT
RECOVERY_RESULT
INTEGRITY_RESULT
TRACEABILITY_RESULT
MANUAL_REVIEW
```

---

# 62. Evidence Applicability

必须先判断：

```text
APPLICABLE
NOT_APPLICABLE
PARTIALLY_APPLICABLE
UNKNOWN
```

---

# 63. Applicability First

固定：

```text
Applicability
→ Freshness
→ Sufficiency
```

---

# 64. Freshness

```text
FRESH
STALE
NON_EXPIRING
UNKNOWN
```

---

# 65. Static Evidence

例如：

```text
artifact digest
SBOM
build provenance
```

通常：

```text
NON_EXPIRING for exact artifact
```

---

# 66. Dynamic Evidence

例如：

```text
performance environment result
acceptance run
security database
```

可具有：

```text
validUntil
policy-defined freshness
```

---

# 67. Evidence Integrity

```text
VERIFIED
FAILED
NOT_VERIFIED
INDETERMINATE
```

---

# 68. Evidence Detail

Sections：

```text
Identity
Type
Subject
Candidate
Artifact
Environment
Scenario / Stage
Tool
Policy
Applicability
Freshness
Integrity
Artifact
Metadata
Reuse History
Pack Membership
Audit
```

---

# 69. Evidence Is Immutable

不能：

```text
edit PASS to FAIL
edit hash
edit candidate binding
```

---

# 70. Evidence Reuse

来自 13D。

```text
EvidenceReuseDecision
├── sourceEvidenceId
├── targetReleaseCandidateId
├── compatibilityState
├── applicabilityState
├── freshnessState
├── impactAnalysisRef
├── decision
├── reasonCodes
├── decidedAt
└── decisionHash
```

---

# 71. Reuse Decision

```text
REUSE_ALLOWED
REUSE_DENIED
RERUN_REQUIRED
INDETERMINATE
```

---

# 72. CI Cache ≠ Evidence Reuse

必须固定提示。

---

# 73. Same Commit ≠ Same Candidate

如果：

```text
artifactDigest differs
```

artifact-bound evidence默认：

```text
not applicable
```

---

# 74. Same Artifact, Different Config

Config-bound evidence：

可能：

```text
not applicable / partial
```

---

# 75. Evidence Compatibility

必须至少考虑：

```text
candidate
artifact digest
schema
config
runtime
environment
policy
tool version
fixture catalog
scenario version
```

---

# 76. Traceability Matrix

`/system/traceability`

正式链：

```text
Requirement
→ Obligation
→ Scenario
→ Assertion
→ Evidence
```

---

# 77. Coverage Status

```text
COVERED
PARTIAL
MISSING
STALE
INDETERMINATE
```

---

# 78. COVERED

必须表示：

```text
required scenario exists
boundary valid
required assertions exist
applicable evidence exists
freshness policy satisfied
latest required run acceptable
```

---

# 79. PARTIAL

例如：

```text
Scenario exists
but some required assertion/evidence missing
```

---

# 80. MISSING

例如：

```text
Q0 has no scenario
```

---

# 81. STALE

例如：

```text
requirement changed
scenario/evidence no longer current
```

---

# 82. INDETERMINATE

无法证明：

```text
covered or missing
```

时。

---

# 83. No Coverage Percentage As Gate

可以辅助显示 counts，

但：

```text
one Q0 MISSING
→ ReleaseCoverageGate BLOCKED
```

---

# 84. Requirement Detail

Sections：

```text
Source Specification
Requirement Text
Risk Class
Acceptance Obligations
Scenarios
Assertions
Evidence
Coverage Status
Change History
Impact Analysis
Defect Regressions
Incident Regressions
Audit
```

---

# 85. SystemAcceptanceGate

回答：

```text
Did required acceptance scenarios execute successfully for this candidate?
```

---

# 86. ReleaseCoverageGate

回答：

```text
Are formal critical requirements actually covered by valid current scenarios/evidence?
```

---

# 87. Both Required

正式 RC Validation需要：

```text
SystemAcceptanceGate PASS
+
ReleaseCoverageGate PASS
```

---

# 88. Gate State

统一：

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

按正式模型。

---

# 89. Q0 Non-Waivable

以下 Q0 gaps：

```text
MISSING
STALE
INVALID_BOUNDARY
INVALID_EVIDENCE
```

不能用 generic waiver变 PASS。

---

# 90. Q1/Q2 Waiver

如果正式 policy允许：

必须：

```text
typed exception
owner
scope
reason
expiry
residual risk
approval
```

---

# 91. Waiver ≠ PASS

UI显示：

```text
EXCEPTION ACCEPTED
```

而不是：

```text
PASS
```

---

# 92. Change Impact Analysis

```text
ChangeImpactAnalysisView
├── impactAnalysisId
├── changeType
├── sourceRefs
├── affectedRequirements
├── affectedScenarios
├── affectedEvidence
├── rerunRequirements
├── reuseCandidates
├── riskClass
├── state
└── impactHash
```

---

# 93. Change Types

至少：

```text
SPEC_CHANGE
CODE_CHANGE
SCHEMA_CHANGE
API_CHANGE
CONFIG_CHANGE
SCENARIO_CHANGE
FIXTURE_CHANGE
FAKE_SYSTEM_CHANGE
POLICY_CHANGE
TOOLCHAIN_CHANGE
```

---

# 94. Spec Change

必须重新评估：

```text
Requirement hash
Coverage
Scenario applicability
Evidence applicability
```

---

# 95. Scenario Change

新 ScenarioVersion后：

旧 Run仍保留历史，

但不自动适用于新版本。

---

# 96. Fixture Change

可能使：

```text
affected evidence stale/inapplicable
```

---

# 97. FakeExchange Change

交易恢复类 acceptance evidence需要 impact review。

---

# 98. Defect Regression Trace

```text
DefectRegressionTraceView
├── defectRef
├── rootRequirementRefs
├── regressionScenarioRefs
├── introducedAt nullable
├── fixedByReleaseRef
├── verificationEvidenceRefs
└── traceHash
```

---

# 99. Incident Regression Trace

```text
IncidentRegressionTraceView
├── incidentRef
├── affectedRequirementRefs
├── coverageGapRefs
├── regressionScenarioRefs
├── acceptanceDebtRefs
├── addedAt
└── traceHash
```

---

# 100. Production Incident Learning

生产 Incident暴露 acceptance gap：

必须形成：

```text
CoverageGap / AcceptanceDebt
```

---

# 101. Acceptance Debt

```text
AcceptanceDebtView
├── debtId
├── sourceType
├── sourceRef
├── requirementRefs
├── missingScenarioDescription
├── riskClass
├── state
├── owner
├── dueAt nullable
└── debtHash
```

---

# 102. Acceptance Debt State

```text
OPEN
PLANNED
IN_PROGRESS
RESOLVED
ACCEPTED_TEMPORARILY
```

---

# 103. Q0 Acceptance Debt

默认：

```text
release blocking
```

---

# 104. `/system/release-validation`

职责：

```text
RC Validation Pipeline
```

---

# 105. Exact Release Candidate Context

每次 Validation必须绑定：

```text
sourceRevision
artifactDigest
imageDigest
BuildIdentity
MigrationSet
SchemaTarget
APIContractVersion
RequirementRegistryVersion
ScenarioCatalogVersion
FixtureCatalogVersion
ValidationPolicyVersion
```

---

# 106. Validation Pipeline Stages

复用 13D：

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

# 107. Stage Definition

```text
ValidationStageView
├── stageCode
├── sequence
├── required
├── riskClass
├── policyRef
├── expectedEvidenceTypes
├── state
├── selectedRunRef nullable
├── blockers
└── stageHash
```

---

# 108. Stage Run

```text
ValidationStageRunView
├── stageRunId
├── releaseValidationId
├── stageCode
├── attemptNo
├── state
├── result
├── candidateRef
├── toolIdentity
├── environmentRef
├── policyRef
├── evidenceRefs
├── invalidationState
├── startedAt
├── completedAt nullable
└── runHash
```

---

# 109. Stage Run State

```text
QUEUED
RUNNING
COMPLETED
FAILED_TO_EXECUTE
CANCELLED
INDETERMINATE
```

---

# 110. Stage Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 111. Latest Applicable Valid Rule

Selected Stage Result：

```text
latest applicable valid run
```

---

# 112. Never Select Older PASS Over Newer FAIL

---

# 113. Rerun

创建：

```text
new attempt
```

---

# 114. Historical Failure Retention

所有 attempt必须保留。

---

# 115. Stage Invalidation

仅：

```text
execution/harness/environment/evidence invalidity
```

---

# 116. Product Defect

必须修：

```text
new candidate artifact
```

---

# 117. Release Validation State

```text
CREATED
RUNNING
BLOCKED
PASS
FAIL
INDETERMINATE
SUPERSEDED
```

---

# 118. Validation PASS

必须：

```text
all required stages satisfy policy
```

---

# 119. Validation PASS ≠ Release Approval

---

# 120. RC Identity Stage

验证：

```text
candidate identity internally consistent
artifact digests
source revision
BuildIdentity
```

---

# 121. Provenance Stage

验证：

```text
artifact provenance
toolchain
source cleanliness
build reproducibility evidence
```

---

# 122. Backend / Frontend Quality

引用：

```text
12K Quality Gates
```

---

# 123. Architecture Stage

验证：

```text
module boundary tests
frontend architectural constraints
```

---

# 124. API Contract Stage

验证：

```text
OpenAPI compatibility
breaking change policy
idempotency contracts
```

---

# 125. Migration Stage

验证：

```text
Flyway validate
migration compatibility
rollback/forward-fix evidence
```

---

# 126. Secret Scan Stage

必须：

```text
no committed/runtime artifact secret leak
```

---

# 127. Supply Chain Stage

引用：

```text
SBOM
dependency provenance
vulnerability/license policy
```

---

# 128. Performance Stage

引用 12L：

```text
exact performance scenario
environment fingerprint
policy
threshold
```

---

# 129. System Acceptance Stage

必须引用：

```text
SystemAcceptanceGate
```

---

# 130. Traceability Stage

必须引用：

```text
ReleaseCoverageGate
```

---

# 131. Evidence Compatibility Stage

检查：

```text
all selected evidence applicable
fresh
compatible
integrity valid
```

---

# 132. Evidence Pack Stage

生成：

```text
canonical immutable pack
```

---

# 133. Evidence Pack

```text
EvidencePackView
├── evidencePackId
├── releaseCandidateId
├── validationGateHash
├── manifest
├── selectedEvidenceRefs
├── historicalFailureRefs
├── exceptionRefs
├── impactAnalysisRefs
├── compatibilityDecisionRefs
├── generatedAt
├── generatedBy
├── manifestHash
├── packHash
└── validationState
```

---

# 134. Evidence Pack Is Canonical Manifest

不是：

```text
random ZIP folder
```

---

# 135. Manifest

至少包含：

```text
Candidate Identity
Artifact Digests
Validation Policy
Stage Results
Selected Evidence
Historical Failures
Invalidations
Exceptions
Requirement Coverage
Impact Analysis
Reuse Decisions
Tool Versions
Environment Fingerprints
Hashes
```

---

# 136. Pack Must Exclude Secrets

---

# 137. Evidence Pack Validation

检查：

```text
manifest schema
all referenced evidence exists
all hashes match
candidate binding
gate binding
no secret material
no missing mandatory stage
no stale/invalid selected evidence
```

---

# 138. Pack Validation State

```text
VALID
INVALID
INDETERMINATE
```

---

# 139. Pack Hash

必须：

```text
stable canonical hash
```

---

# 140. Pack Build Is Immutable

重新生成：

```text
new EvidencePack
```

不覆盖旧 Pack。

---

# 141. Historical Failures Included

Evidence Pack不能只包含：

```text
green final results
```

必须保留：

```text
relevant failed/invalidated history
```

---

# 142. Exception Visibility

所有 exception：

```text
explicit
```

---

# 143. No Hidden Waiver

---

# 144. Release Approval Binding

13D/13E规定：

```text
Release Approval
→ exact ReleaseCandidate
→ ValidationGateHash
→ EvidencePackHash
```

---

# 145. Acceptance Console

只显示：

```text
approval relation/status
```

不替代 14J Release Governance。

---

# 146. Evidence Pack Detail

Sections：

```text
Candidate Identity
Validation Gate
Manifest
Stages
Evidence
Historical Failures
Invalidations
Exceptions
Coverage
Impact Analysis
Reuse Decisions
Integrity Validation
Pack Hash
Release Review Relation
Audit
```

---

# 147. Evidence Artifact Download

允许：

```text
safe artifact / report
```

需：

```text
permission
hash verify
audit if sensitive
```

---

# 148. No Secret Artifact Download

---

# 149. Release Coverage Matrix

可视化：

```text
Q0/Q1/Q2/Q3
×
COVERED/PARTIAL/MISSING/STALE/INDETERMINATE
```

---

# 150. No Weighted Score

禁止：

```text
Q0 weight 10
Q1 weight 5
→ score 94
```

---

# 151. Coverage Priority

UI排序：

```text
Q0 MISSING
Q0 STALE
Q0 PARTIAL
Q0 INDETERMINATE
Q1 gaps
...
```

---

# 152. Q0 Quick Filter

必须一等公民：

```text
Show Q0 blockers
```

---

# 153. Requirement → Scenario Navigation

必须支持：

```text
Requirement
→ scenarios
→ assertions
→ evidence
→ runs
```

---

# 154. Scenario → Requirement Navigation

反向：

```text
Scenario
→ all requirement refs
```

---

# 155. Evidence → Requirement Navigation

通过：

```text
Assertion / Scenario / Stage refs
```

---

# 156. Candidate → Evidence Pack Navigation

14J Release detail可 deep-link。

---

# 157. Acceptance Environment View

Run detail必须显示：

```text
EnvironmentIdentity
Production Guard
Artifact Digests
Schema
Config
Fixture Catalog
Fake Systems
Clock
Initial State Hash
```

---

# 158. No Production Endpoint Use

Acceptance environment必须验证：

```text
production DB != acceptance DB
production Redis != acceptance Redis
production Exchange credential unavailable
production SecretRef unavailable
```

---

# 159. Acceptance Fakes

必须明确标：

```text
FAKE_EXCHANGE
FAKE_MARKET
FAKE_AI
FAKE_OIDC
```

---

# 160. Fake Exchange

支持 13B fault models：

```text
timeout before accept
timeout after accept
partial fill
duplicate
out-of-order
cancel race
fees
balances
rate limits
server time
```

---

# 161. Fake Market

支持：

```text
gap
duplicate
reconnect
late event
future/invalid event
```

---

# 162. Fake AI

必须：

```text
scripted
deterministic for acceptance
```

---

# 163. Acceptance Clock

单独：

```text
AcceptanceClock
```

不是 ReplayClock。

---

# 164. Failpoints

只存在：

```text
acceptance profile
```

生产 artifact/runtime必须不可用。

---

# 165. Acceptance Control Plane

必须：

```text
internal-only
non-production
guarded
```

---

# 166. Reset / Recreate

环境 reset失败：

```text
next run blocked
```

---

# 167. No Run On Dirty Environment

---

# 168. Acceptance Environment Freshness

必须知道：

```text
environment createdAt
reset generation
current fingerprint
```

---

# 169. Evidence Time Semantics

Evidence必须记录：

```text
generatedAt
observedAt if relevant
validUntil if relevant
```

---

# 170. Time Authority

统一：

```text
UTC Instant
```

---

# 171. No Local Browser Time For Validity

---

# 172. Release Validation Capabilities

```text
ReleaseValidationCapabilities
├── canStart
├── canRerunStage
├── canRequestInvalidation
├── canBuildEvidencePack
├── canValidatePack
├── blockers
├── candidateRevision
├── validationPolicyHash
└── capabilityHash
```

---

# 173. Acceptance Run Capabilities

```text
AcceptanceRunCapabilities
├── canCancel
├── canRerun
├── canRequestInvalidation
├── blockers
├── scenarioVersion
└── capabilityHash
```

---

# 174. Evidence Reuse Capabilities

```text
EvidenceReuseCapabilities
├── canEvaluateReuse
├── canAcceptAllowedReuse
├── canForceRerun
├── blockers
└── compatibilityHash
```

---

# 175. Backend Authority

Frontend不自己决定：

```text
reuse allowed
invalidation allowed
stage current
coverage current
```

---

# 176. API — Overview

建议：

```http
GET /api/v1/system/acceptance
GET /api/v1/system/acceptance/gates
```

---

# 177. API — Scenarios

```http
GET /api/v1/system/acceptance/scenarios
GET /api/v1/system/acceptance/scenarios/{scenarioId}
```

Scenario definition通常：

```text
code/repository governed
```

V1 UI read-only。

---

# 178. API — Runs

```http
GET  /api/v1/system/acceptance/runs
GET  /api/v1/system/acceptance/runs/{acceptanceRunId}
POST /api/v1/system/acceptance/runs
POST /api/v1/system/acceptance/runs/{id}/cancellation-requests
POST /api/v1/system/acceptance/runs/{id}/invalidation-requests
```

---

# 179. No Result PATCH

禁止：

```http
PATCH /runs/{id}
{ "result": "PASS" }
```

---

# 180. API — Traceability

```http
GET /api/v1/system/traceability/requirements
GET /api/v1/system/traceability/requirements/{requirementId}
GET /api/v1/system/traceability/coverage
GET /api/v1/system/traceability/change-impact
GET /api/v1/system/traceability/acceptance-debt
```

Registry regeneration若需要：

```http
POST /api/v1/system/traceability/registry-regeneration-requests
```

只能从 formal spec source生成。

---

# 181. API — Release Validation

```http
GET  /api/v1/system/release-validation
GET  /api/v1/system/release-validation/{releaseValidationId}
GET  /api/v1/system/release-validation/{id}/stages
POST /api/v1/system/release-validation
POST /api/v1/system/release-validation/{id}/stages/{stageCode}/run-requests
POST /api/v1/system/release-validation/{id}/stage-runs/{stageRunId}/invalidation-requests
```

---

# 182. API — Evidence

```http
GET /api/v1/system/evidence
GET /api/v1/system/evidence/{evidenceId}
GET /api/v1/system/evidence/{evidenceId}/reuse-decisions
```

---

# 183. API — Evidence Pack

```http
GET  /api/v1/system/evidence-packs
GET  /api/v1/system/evidence-packs/{evidencePackId}
POST /api/v1/system/evidence-packs/build-requests
POST /api/v1/system/evidence-packs/{evidencePackId}/validation-requests
```

---

# 184. Page Load Read-Only

所有 GET：

```text
must not run scenario
must not rerun stage
must not invalidate evidence
must not build pack
must not approve release
```

---

# 185. Idempotency

所有 mutation：

```text
run acceptance
cancel run
invalidation
registry regeneration
release validation
stage rerun
pack build
pack validate
```

必须：

```text
Idempotency-Key
```

---

# 186. Optimistic Concurrency

使用：

```text
expectedRevision
expectedScenarioVersion
expectedPolicyHash
expectedCandidateHash
```

---

# 187. Unknown Outcome

网络 timeout：

```text
query authoritative run / stage / pack
```

不创建第二个逻辑动作。

---

# 188. SSE

可能事件：

```text
AcceptanceRunChanged
AcceptanceAssertionChanged
SystemAcceptanceGateChanged
RequirementCoverageChanged
ReleaseCoverageGateChanged
ReleaseValidationChanged
ValidationStageChanged
EvidenceCreated
EvidenceApplicabilityChanged
EvidencePackChanged
AcceptanceDebtChanged
```

复用正式 events。

---

# 189. SSE Strategy

默认：

```text
invalidate + REST refetch
```

---

# 190. Duplicate / Out-of-Order

不得：

```text
duplicate stage attempt
duplicate evidence
rollback coverage status
```

---

# 191. RESYNC_REQUIRED

REST authoritative reload。

---

# 192. Offline

允许 stale read。

禁用：

```text
run
invalidate
build pack
validate pack
```

---

# 193. Frontend Structure

建议：

```text
unm/src/pages/system/acceptance/
├── AcceptanceOverviewPage.vue
├── ScenariosPage.vue
├── ScenarioDetailPage.vue
├── AcceptanceRunsPage.vue
├── AcceptanceRunDetailPage.vue
├── TraceabilityPage.vue
├── RequirementDetailPage.vue
├── ReleaseValidationPage.vue
├── ReleaseValidationDetailPage.vue
├── EvidencePage.vue
├── EvidenceDetailPage.vue
├── EvidencePacksPage.vue
├── EvidencePackDetailPage.vue
├── components/
│   ├── AcceptanceGatePanel.vue
│   ├── CoverageGatePanel.vue
│   ├── RequirementRiskBadge.vue
│   ├── CoverageStatusBadge.vue
│   ├── RequirementTracePanel.vue
│   ├── ScenarioBoundaryPanel.vue
│   ├── ScenarioAssertionTable.vue
│   ├── AcceptanceEnvironmentPanel.vue
│   ├── AcceptanceRunAttemptTable.vue
│   ├── RunInvalidationPanel.vue
│   ├── EvidenceApplicabilityBadge.vue
│   ├── EvidenceFreshnessBadge.vue
│   ├── EvidenceIntegrityBadge.vue
│   ├── EvidenceReusePanel.vue
│   ├── ChangeImpactPanel.vue
│   ├── AcceptanceDebtTable.vue
│   ├── ValidationPipeline.vue
│   ├── ValidationStagePanel.vue
│   ├── ValidationAttemptTable.vue
│   ├── EvidencePackManifestPanel.vue
│   ├── EvidencePackIntegrityPanel.vue
│   └── HistoricalFailurePanel.vue
├── acceptance.api.ts
├── acceptance.types.ts
├── acceptance.adapters.ts
├── acceptance.events.ts
└── acceptance.spec.ts
```

---

# 194. Global Candidate Context

所有Acceptance/Validation页面必须显示：

```text
ReleaseCandidate ID
Source Revision
Artifact Digest
Image Digest
Validation Policy
```

---

# 195. No Branch-Only Identity

禁止只显示：

```text
main
release/1.2
```

---

# 196. Candidate Context Mismatch

页面必须显著：

```text
Viewing evidence from a different candidate.
```

---

# 197. Requirement Table Columns

至少：

```text
Requirement ID
Source Spec
Risk
Category
Coverage
Required Scenarios
Current Evidence
Last Evaluated
Blocker?
```

---

# 198. Scenario Table Columns

至少：

```text
Scenario ID
Version
Group
Risk
Requirements
Boundary State
Last Current Run
Current Result
Evidence State
```

---

# 199. Run Table Columns

至少：

```text
Run ID
Candidate
Scenario
Version
Attempt
State
Result
Environment
Started
Completed
Invalidated?
```

---

# 200. Evidence Table Columns

至少：

```text
Evidence ID
Type
Subject
Candidate
Applicability
Freshness
Integrity
Generated At
Pack Count
```

---

# 201. Validation Table Columns

至少：

```text
Validation ID
Candidate
State
Current Stage
System Acceptance
Coverage
Evidence Pack
Started
Completed
```

---

# 202. Evidence Pack Table Columns

至少：

```text
Pack ID
Candidate
Validation Gate Hash
Validation State
Manifest Hash
Pack Hash
Generated At
Release Review
```

---

# 203. Visual Semantics

必须：

```text
PASS
FAIL
BLOCKED
INDETERMINATE
STALE
MISSING
PARTIAL
```

均文字显示。

---

# 204. No Color-Only Green

---

# 205. No Trophy / Winner Semantics

Acceptance不是竞争排行榜。

---

# 206. Historical Attempt UX

当前 attempt置顶，

但必须可展开：

```text
all previous attempts
```

---

# 207. FAIL History

不能默认隐藏在：

```text
More
```

到完全不可见。

至少显示：

```text
Previous failures: N
```

---

# 208. Invalidated History

同样。

---

# 209. Invalidation Dialog

必须显示：

```text
Run
Candidate
Scenario/Stage
Current Result
Invalidation Category
Required Evidence
Reason
Consequences
```

---

# 210. Product Failure Warning

如果当前Result是：

```text
FAIL
```

dialog必须提示：

```text
Invalidation is only for invalid execution/evidence, not to erase a product defect.
```

---

# 211. Evidence Reuse UX

必须先显示：

```text
Compatibility
Applicability
Freshness
Impact Analysis
```

再显示 reuse decision。

---

# 212. No “Reuse All”

---

# 213. Hotfix Validation

按 13D：

```text
impact analysis
→ compatible evidence reuse
→ mandatory Q0/Q1 reruns where non-reusable
→ new gates
→ new pack
```

---

# 214. New Evidence Pack For Hotfix

不能：

```text
edit previous pack
```

---

# 215. Release Review Handoff

Evidence Pack Detail显示：

```text
Production Handoff Manifest Ref
Release Signoff Ref
```

如果存在。

---

# 216. Handoff ≠ Acceptance

14M不执行 13E Production Handoff acceptance。

---

# 217. Acceptance Environment Reset

Run detail显示：

```text
reset generation
reset state
```

---

# 218. Dirty Environment

Run必须：

```text
BLOCKED / INVALID
```

---

# 219. Environment Self-Check

至少：

```text
production guard
DB identity
Redis identity
exchange fake
secret isolation
schema
config
clock control
fixture compatibility
```

---

# 220. Evidence Metadata Security

禁止：

```text
SecretMaterial
credential values
production token
Authorization header
raw env dump
```

---

# 221. Evidence Artifact Rendering

HTML/Markdown：

```text
sanitize
```

---

# 222. No Arbitrary HTML Execution

---

# 223. Large Evidence

只加载：

```text
metadata + bounded preview
```

---

# 224. Artifact Storage

浏览器不直接持有 storage credential。

---

# 225. Performance

Traceability可能大。

必须：

```text
server-side filtering
cursor pagination
bounded graph expansion
lazy evidence
precomputed coverage projection
```

---

# 226. No Full Requirement Graph On Initial Load

---

# 227. Query Operation IDs

建议：

```text
acceptance.overview
acceptance.scenarios.list
acceptance.scenarios.detail
acceptance.runs.list
acceptance.runs.detail
traceability.requirements.list
traceability.requirements.detail
traceability.coverage.current
traceability.impact.list
traceability.debt.list
release-validation.list
release-validation.detail
release-validation.stages
evidence.list
evidence.detail
evidence-packs.list
evidence-packs.detail
```

---

# 228. Workload Classes

Current gate/status：

```text
OPERATIONAL
```

Acceptance execution：

```text
RESEARCH / ACCEPTANCE
```

Evidence pack build：

```text
MAINTENANCE / ACCEPTANCE
```

以 12H/12J catalog为准。

---

# 229. Acceptance Work Must Not Starve Live

---

# 230. PostgreSQL Index Expectations

至少：

```text
formal_requirement(risk_class,status,requirement_id)
acceptance_scenario(state,risk_class,scenario_id)
acceptance_run(release_candidate_id,scenario_id,started_at)
acceptance_run(scenario_id,attempt_no)
requirement_coverage(release_candidate_id,status,risk_class)
evidence_record(release_candidate_id,evidence_type,generated_at)
evidence_record(subject_type,subject_ref,generated_at)
validation_stage_run(release_validation_id,stage_code,attempt_no)
evidence_pack(release_candidate_id,generated_at)
acceptance_debt(state,risk_class,created_at)
```

按正式 schema。

---

# 231. Redis

只做：

```text
cache
```

不得成为：

```text
Gate authority
Coverage authority
Evidence authority
Pack authority
```

---

# 232. Audit

所有 mutation：

```text
Acceptance run
Run cancellation
Invalidation request
Registry regeneration
Release validation
Stage rerun
Evidence reuse decision if mutable/governed
Evidence pack build
Evidence pack validate
```

必须 audit。

---

# 233. Audit Metadata

至少：

```text
ActorContext
Candidate
Scenario/Stage
Policy
hashes
reason
old/new state
requestId
correlationId
```

---

# 234. No Evidence Mutation Audit Shortcut

Evidence本身仍 immutable。

---

# 235. Accessibility

必须：

```text
risk class text
coverage state text
gate state text
scenario boundary text
assertions as table
pipeline as textual ordered list
attempt history as table
evidence state text
pack manifest accessible
graph alternatives
```

---

# 236. Responsive

Desktop优先。

Mobile：

```text
read-only summary
```

不在 V1 mobile执行：

```text
run validation
invalidate
build pack
```

---

# 237. Backend Tests — Requirement Registry

至少：

```text
formal source provenance
stable requirement IDs
document version
source hash
Q0/Q1/Q2/Q3
supersession
derived registry semantics
```

---

# 238. Registry Not Source Of Truth Test

UI/API不能直接：

```text
edit requirementText
```

---

# 239. Scenario Tests

至少：

```text
scenario version
boundary
fixture refs
assertions
evidence contract
requirement refs
```

---

# 240. Fixture Bypass Test

BUY scenario：

尝试 seed：

```text
Order / Fill / Position
```

作为行为结果：

```text
scenario invalid
```

---

# 241. Allowed Precondition Test

SELL scenario：

seed完整 OPEN Position lineage，

如果 entry明确out-of-scope：

```text
allowed
```

---

# 242. Acceptance Environment Tests

覆盖：

```text
exact candidate digest
unique namespace
production guard
DB/Redis isolation
FakeExchange
FakeMarket
FakeAI
AcceptanceClock
fixture hash
reset generation
```

---

# 243. Production Guard Failure Test

任何 production identity collision：

```text
run denied
```

---

# 244. Acceptance Run Tests

覆盖：

```text
attempts
PASS
FAIL
INDETERMINATE
cancelled
failed to execute
historical failures
latest applicable valid
```

---

# 245. No Older PASS Selection Test

```text
Attempt 1 PASS
Attempt 2 FAIL
→ current FAIL
```

---

# 246. Invalidation Tests

合法：

```text
HARNESS_DEFECT
```

非法：

```text
PRODUCT_DEFECT_AS_INVALIDATION
```

---

# 247. Product Fix Requires New Candidate Test

---

# 248. Evidence Tests

覆盖：

```text
candidate binding
artifact binding
environment
policy
tool
hash
applicability
freshness
integrity
immutability
```

---

# 249. Applicability Before Freshness Test

Evidence属于不同 artifact：

即使时间很新：

```text
NOT_APPLICABLE
```

---

# 250. Same Commit Different Digest Test

不得 reuse artifact-bound evidence。

---

# 251. CI Cache Not Evidence Reuse Test

---

# 252. Coverage Tests

覆盖：

```text
COVERED
PARTIAL
MISSING
STALE
INDETERMINATE
```

---

# 253. Q0 Missing Test

```text
one Q0 MISSING
→ ReleaseCoverageGate blocked/fail
```

无论其它比例。

---

# 254. Boundary Invalid Coverage Test

Scenario PASS但 boundary绕过：

```text
Requirement not COVERED
```

---

# 255. SystemAcceptance vs Coverage Test

所有 scenario PASS但一个Q0 requirement无scenario：

```text
SystemAcceptanceGate may PASS
ReleaseCoverageGate FAIL/BLOCKED
```

---

# 256. Change Impact Tests

覆盖：

```text
spec
code
schema
API
scenario
fixture
fake system
policy
toolchain
```

---

# 257. Requirement Change Test

旧 evidence：

```text
STALE / re-evaluated
```

---

# 258. Incident Regression Test

Production Incident产生：

```text
CoverageGap
AcceptanceDebt
RegressionScenario
```

---

# 259. Release Validation Tests

逐 Stage覆盖：

```text
identity
provenance
backend quality
frontend quality
architecture
API
migration
secret scan
supply chain
performance
system acceptance
traceability
compatibility
pack
```

---

# 260. Stage Attempt Tests

```text
new attempt
history preserved
latest applicable valid
```

---

# 261. Stage Product Failure Test

不能 invalidation掉。

---

# 262. Evidence Compatibility Test

错误 config/environment/policy：

```text
RERUN_REQUIRED / not applicable
```

---

# 263. Hotfix Reuse Test

仅 compatible evidence可复用，

mandatory rerun仍执行。

---

# 264. Evidence Pack Tests

覆盖：

```text
manifest
selected evidence
historical failures
exceptions
hashes
candidate binding
validation gate binding
secret exclusion
validation
immutability
```

---

# 265. Pack Tamper Test

任一 artifact/hash变化：

```text
INVALID
```

---

# 266. Pack Secret Test

known test secret：

```text
build/validation fail
```

---

# 267. Release Binding Test

Release review引用：

```text
exact candidate
exact ValidationGateHash
exact EvidencePackHash
```

---

# 268. GET Read-Only Tests

所有 Acceptance GET：

```text
no scenario run
no stage rerun
no invalidation
no pack build
no release approval
```

---

# 269. Idempotency Tests

覆盖所有 mutation。

---

# 270. Concurrency Tests

stale：

```text
candidate hash
scenario version
policy hash
```

→ `409`。

---

# 271. Permission Tests

至少：

```text
VIEWER
AUDITOR
RESEARCH_ADMIN
SYSTEM_ADMIN
release validator role if formal
```

并验证：

```text
read
run
invalidate
pack build
```

分离。

---

# 272. PostgreSQL Testcontainers

覆盖：

```text
requirements
coverage
scenario versions
run attempts
evidence
stage runs
pack metadata
debt
```

---

# 273. No H2

---

# 274. Redis Loss

不得影响：

```text
coverage
gate
evidence
pack
```

正确性。

---

# 275. Frontend Unit Tests — Requirements

覆盖：

```text
source provenance
risk
coverage
Q0 blocker
registry-derived banner
```

---

# 276. Frontend Unit Tests — Scenario Boundary

覆盖：

```text
behavior under test
fixture precondition
out of scope
forbidden bypass
```

---

# 277. Frontend Unit Tests — Runs

覆盖：

```text
current attempt
previous FAIL
invalidated attempt
candidate/environment identity
```

---

# 278. Frontend Unit Tests — Evidence

覆盖：

```text
applicable
not applicable
stale
fresh
integrity
reuse decision
```

---

# 279. Frontend Unit Tests — Gates

覆盖：

```text
SystemAcceptanceGate
ReleaseCoverageGate
RC ValidationGate
```

严格分开。

---

# 280. Frontend Unit Tests — Validation Pipeline

覆盖：

```text
all stages
attempt history
current selection
blockers
```

---

# 281. Frontend Unit Tests — Evidence Pack

覆盖：

```text
manifest
hash
historical failure
exception
validation
```

---

# 282. No Percentage-Green Test

一个Q0 gap时：

不得显示整体绿色 Ready。

---

# 283. SSE Tests

覆盖：

```text
RunChanged
CoverageChanged
GateChanged
ValidationStageChanged
EvidenceCreated
EvidencePackChanged
AcceptanceDebtChanged
duplicate
out-of-order
disconnect
resync
```

---

# 284. Accessibility Tests

tables/pipeline/history/coverage/evidence。

---

# 285. Playwright Scenarios

至少：

```text
E2E-UI-ACCEPTANCE-REQUIREMENT-TRACE-001
E2E-UI-ACCEPTANCE-SCENARIO-BOUNDARY-001
E2E-UI-ACCEPTANCE-RUN-HISTORY-001
E2E-UI-ACCEPTANCE-Q0-GAP-001
E2E-UI-ACCEPTANCE-EVIDENCE-APPLICABILITY-001
E2E-UI-ACCEPTANCE-EVIDENCE-REUSE-001
E2E-UI-RC-VALIDATION-PIPELINE-001
E2E-UI-RC-VALIDATION-LATEST-FAIL-001
E2E-UI-RC-INVALIDATION-BOUNDARY-001
E2E-UI-EVIDENCE-PACK-001
E2E-UI-EVIDENCE-PACK-TAMPER-001
E2E-UI-ACCEPTANCE-INCIDENT-REGRESSION-001
E2E-UI-ACCEPTANCE-PERMISSION-001
E2E-UI-ACCEPTANCE-SSE-RESYNC-001
```

---

# 286. E2E — Requirement Trace

```text
Formal Requirement
→ Registry projection
→ Acceptance Obligation
→ Scenario
→ Assertion
→ Evidence
→ Coverage
```

全部可反向导航。

---

# 287. E2E — Scenario Boundary

```text
BUY scenario
→ fixture attempts to seed Fill
→ scenario validation rejects forbidden bypass
```

---

# 288. E2E — Run History

```text
Attempt 1 FAIL
→ rerun
→ Attempt 2 PASS
→ current PASS
→ previous FAIL remains visible
```

---

# 289. E2E — Q0 Gap

```text
all scenarios green except missing Q0 requirement
→ SystemAcceptanceGate may appear PASS according to executed catalog
→ ReleaseCoverageGate BLOCKED/FAIL
→ RC validation cannot PASS
```

---

# 290. E2E — Evidence Applicability

```text
fresh evidence
but different artifact digest
→ NOT_APPLICABLE
→ cannot satisfy stage
```

---

# 291. E2E — Evidence Reuse

```text
hotfix candidate
→ impact analysis
→ static compatible SBOM/provenance evidence reusable if policy allows
→ affected acceptance/performance evidence rerun
→ explicit reuse decisions
```

---

# 292. E2E — Validation Pipeline

```text
frozen candidate
→ all RC stages
→ exact selected evidence
→ gates
→ Evidence Pack
```

---

# 293. E2E — Latest FAIL

```text
Stage attempt 1 PASS
→ stage attempt 2 FAIL
→ UI/current validation uses FAIL
→ cannot choose attempt 1
```

---

# 294. E2E — Invalidation Boundary

```text
Harness defect produces invalid result
→ Human governed invalidation
→ run INVALIDATED
→ rerun

Product defect produces FAIL
→ invalidation request denied
→ fix requires new candidate
```

---

# 295. E2E — Evidence Pack

```text
ValidationGate satisfied
→ build pack
→ manifest
→ historical failures
→ exceptions
→ exact hashes
→ VALID
```

---

# 296. E2E — Pack Tamper

```text
modify one evidence artifact
→ hash mismatch
→ pack INVALID
```

---

# 297. E2E — Incident Regression

```text
Production Incident
→ linked Requirement gap
→ AcceptanceDebt
→ new regression Scenario
→ later release coverage includes it
```

---

# 298. E2E — Permission

```text
ACCEPTANCE_READ only
→ inspect all evidence
→ cannot run/invalidate/build pack
→ direct API denied
```

---

# 299. E2E — SSE Resync

```text
coverage/stage changes while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ stale PASS button/state not retained
```

---

# 300. Traceability Requirements

13C 至少新增本规格自己的要求：

```text
QSP-14M-REQ-001 Formal Markdown specifications must remain the authoritative requirement source and machine-readable registry must remain derivative
QSP-14M-REQ-002 SystemAcceptanceGate and ReleaseCoverageGate must remain distinct and both must be required where formal policy says so
QSP-14M-REQ-003 Q0 missing/stale/invalid coverage must block release validation and must not be hidden by percentages
QSP-14M-REQ-004 fixture-preconditioned behavior must not count as behavior-under-test coverage
QSP-14M-REQ-005 acceptance runs must bind exact ReleaseCandidate, ScenarioVersion, EnvironmentFingerprint and FixtureCatalogVersion
QSP-14M-REQ-006 reruns must create immutable new attempts and historical failures must remain visible
QSP-14M-REQ-007 a newer applicable valid FAIL must not be replaced by an older PASS
QSP-14M-REQ-008 invalidation must be limited to invalid harness/environment/evidence execution and must not erase a product defect
QSP-14M-REQ-009 product defects must require a new fixed artifact/candidate rather than evidence invalidation
QSP-14M-REQ-010 evidence applicability must be evaluated before freshness
QSP-14M-REQ-011 same commit/source revision must not imply evidence reuse when artifact/config/runtime bindings differ
QSP-14M-REQ-012 CI cache reuse must remain distinct from governed evidence reuse
QSP-14M-REQ-013 coverage status must preserve COVERED/PARTIAL/MISSING/STALE/INDETERMINATE without aggregate score substitution
QSP-14M-REQ-014 production incidents that reveal validation gaps must create regression trace / acceptance debt
QSP-14M-REQ-015 RC Validation must preserve all stage attempts and use latest applicable valid stage evidence
QSP-14M-REQ-016 Evidence Pack must be immutable, hash-verified, secret-free and bound to exact candidate and ValidationGateHash
QSP-14M-REQ-017 Release Validation PASS must not imply Release Approval, Deployment, Production Acceptance, Readiness or Go-Live
QSP-14M-REQ-018 page load/read-only inspection must not run acceptance, invalidate evidence, build packs or approve release
QSP-14M-REQ-019 acceptance/evidence mutations must be typed, permissioned, idempotent/revision-bound where applicable and audited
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

# 301. Required Documentation

Codex必须生成：

```text
docs/frontend/SYSTEM-ACCEPTANCE-CONSOLE.md
docs/frontend/REQUIREMENT-TRACEABILITY-UX.md
docs/frontend/SCENARIO-BOUNDARY-SEMANTICS.md
docs/frontend/ACCEPTANCE-RUN-EVIDENCE.md
docs/frontend/RELEASE-VALIDATION-PIPELINE.md
docs/frontend/EVIDENCE-APPLICABILITY-AND-REUSE.md
docs/frontend/EVIDENCE-PACK-UX.md
docs/frontend/ACCEPTANCE-DEBT-AND-REGRESSION.md
```

---

# 302. `SYSTEM-ACCEPTANCE-CONSOLE.md`

至少：

```text
overview
candidate context
scenarios
runs
gates
environment
```

---

# 303. `REQUIREMENT-TRACEABILITY-UX.md`

至少：

```text
formal source
registry
requirement
obligation
scenario
assertion
evidence
coverage
```

---

# 304. `SCENARIO-BOUNDARY-SEMANTICS.md`

至少：

```text
behavior under test
fixture precondition
out of scope
forbidden bypass
```

---

# 305. `ACCEPTANCE-RUN-EVIDENCE.md`

至少：

```text
attempts
environment identity
initial-state hash
assertions
evidence
invalidation
historical failures
```

---

# 306. `RELEASE-VALIDATION-PIPELINE.md`

至少：

```text
RC stages
stage attempts
latest applicable valid
product fail vs invalid run
gates
```

---

# 307. `EVIDENCE-APPLICABILITY-AND-REUSE.md`

至少：

```text
candidate
artifact
environment
policy
freshness
compatibility
impact analysis
reuse decision
```

---

# 308. `EVIDENCE-PACK-UX.md`

至少：

```text
manifest
candidate binding
gate binding
selected evidence
historical failures
exceptions
hashes
validation
```

---

# 309. `ACCEPTANCE-DEBT-AND-REGRESSION.md`

至少：

```text
defect regression
incident regression
coverage gap
acceptance debt
Q0 blocking
```

---

# 310. Implementation Tasks

## Task 1 — Requirement Registry Read Models

formal source provenance + risk + hashes。

## Task 2 — Requirement Detail / Trace Graph

Requirement→Obligation→Scenario→Assertion→Evidence。

## Task 3 — Scenario Catalog

version/boundary/fixtures/assertions。

## Task 4 — Acceptance Environment Projection

candidate/environment/fake systems/clock/fingerprint。

## Task 5 — Acceptance Run APIs / Pages

attempt history + evidence。

## Task 6 — Run Invalidation Governance

strict invalid execution semantics。

## Task 7 — Coverage Engine / UI

COVERED/PARTIAL/MISSING/STALE/INDETERMINATE。

## Task 8 — SystemAcceptanceGate

current candidate projection。

## Task 9 — ReleaseCoverageGate

Q0/Q1 coverage governance。

## Task 10 — Change Impact

spec/code/schema/API/scenario/fixture/fake/policy/toolchain。

## Task 11 — Regression / Acceptance Debt

defect/incident linkage。

## Task 12 — Evidence Catalog

applicability/freshness/integrity。

## Task 13 — Evidence Reuse Decisions

compatibility-aware。

## Task 14 — RC Validation Pipeline

all 13D stages。

## Task 15 — Stage Attempts

latest applicable valid selection。

## Task 16 — Evidence Pack

build/validate/immutable hash。

## Task 17 — Release Handoff Links

14J/13E deep links only。

## Task 18 — Capability DTOs

run/invalidate/reuse/pack。

## Task 19 — SSE

runs/gates/coverage/stages/evidence/packs。

## Task 20 — Idempotency / Concurrency

12I-compatible。

## Task 21 — Permissions / Audit

12A-compatible。

## Task 22 — Security

secret-free evidence rendering/download。

## Task 23 — Performance

bounded graph / cursor / projection。

## Task 24 — Accessibility

coverage/pipeline/history tables。

## Task 25 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 26 — Traceability

register 14M requirements/scenarios。

## Task 27 — Documentation

生成第 301 节文件。

---

# 311. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /system/acceptance
- /system/acceptance/scenarios
- /system/acceptance/scenarios/:id
- /system/acceptance/runs
- /system/acceptance/runs/:id
- /system/traceability
- /system/traceability/requirements/:id
- /system/release-validation
- /system/release-validation/:id
- /system/evidence
- /system/evidence/:id
- /system/evidence-packs
- /system/evidence-packs/:id

Requirement Registry:
- formal source:
- derived registry:
- stable IDs:
- risk classes:
- source hashes:
- supersession:

Traceability:
- obligations:
- scenarios:
- assertions:
- evidence:
- coverage:
- Q0 blockers:
- no aggregate score:

Scenarios:
- groups:
- versions:
- boundary:
- fixtures:
- environment:
- assertions:
- evidence contract:
- forbidden bypass:

Acceptance Environment:
- candidate:
- artifacts:
- namespace:
- DB/Redis isolation:
- FakeExchange:
- FakeMarket:
- FakeAI:
- AcceptanceClock:
- production guard:
- fingerprint:
- reset generation:

Acceptance Runs:
- states:
- results:
- attempts:
- current attempt:
- historical failures:
- invalidation:
- initial state hash:
- evidence:

Gates:
- SystemAcceptanceGate:
- ReleaseCoverageGate:
- RC ValidationGate:
- separation:

Evidence:
- types:
- candidate binding:
- artifact binding:
- environment:
- policy:
- applicability:
- freshness:
- integrity:
- immutability:

Evidence Reuse:
- impact analysis:
- compatibility:
- reuse decisions:
- same commit boundary:
- CI cache boundary:

Release Validation:
- RC-IDENTITY:
- RC-PROVENANCE:
- RC-BACKEND-QUALITY:
- RC-FRONTEND-QUALITY:
- RC-ARCHITECTURE:
- RC-API-CONTRACT:
- RC-MIGRATION:
- RC-SECRET-SCAN:
- RC-SUPPLY-CHAIN:
- RC-PERFORMANCE:
- RC-SYSTEM-ACCEPTANCE:
- RC-TRACEABILITY:
- RC-EVIDENCE-COMPATIBILITY:
- RC-EVIDENCE-PACK:
- stage attempts:
- latest applicable valid:

Evidence Pack:
- manifest:
- selected evidence:
- historical failures:
- invalidations:
- exceptions:
- impact analysis:
- hashes:
- secret exclusion:
- pack validation:
- release review binding:

Regression:
- defect traces:
- incident traces:
- coverage gaps:
- acceptance debt:

Capabilities:
- run:
- invalidate:
- rerun:
- reuse:
- pack build:
- pack validate:
- blockers:

Idempotency:
- keys:
- unknown outcome:

Concurrency:
- candidate hash:
- scenario version:
- policy hash:
- stale handling:

SSE:
- events:
- duplicate:
- out-of-order:
- disconnect:
- resync:

Permissions:
- read:
- run:
- invalidate:
- pack:
- server enforcement:

Security:
- no secret evidence:
- no raw HTML:
- safe downloads:
- no production credentials:
- no arbitrary shell/test code:

Performance:
- operation IDs:
- indexes:
- pagination:
- graph bounds:
- workload classes:

Accessibility:
- risk:
- coverage:
- boundary:
- pipeline:
- attempts:
- evidence:
- packs:

Traceability:
- QSP-14M requirements:
- E2E scenarios:

Documentation:
- SYSTEM-ACCEPTANCE-CONSOLE.md
- REQUIREMENT-TRACEABILITY-UX.md
- SCENARIO-BOUNDARY-SEMANTICS.md
- ACCEPTANCE-RUN-EVIDENCE.md
- RELEASE-VALIDATION-PIPELINE.md
- EVIDENCE-APPLICABILITY-AND-REUSE.md
- EVIDENCE-PACK-UX.md
- ACCEPTANCE-DEBT-AND-REGRESSION.md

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
- browser test authoring
- arbitrary Playwright editor
- generic CI system
- bug tracker replacement
- manual PASS override
- production deployment
- Production Acceptance execution
- Go-Live execution

TODO:
- ...

Blockers:
- ...
```

---

# 312. Acceptance Criteria

必须满足：

1. Formal Markdown Spec ≠ derived registry。
2. Registry不是source of truth。
3. Requirement ≠ Test。
4. Requirement ≠ Scenario。
5. Scenario ≠ Assertion。
6. Assertion ≠ Evidence。
7. Evidence ≠ Gate。
8. SystemAcceptanceGate ≠ ReleaseCoverageGate。
9. System Acceptance PASS ≠ coverage complete。
10. Coverage complete ≠ RC Validation PASS。
11. RC Validation PASS ≠ Release Approval。
12. Release Approval ≠ Deployment。
13. Deployment ≠ Production Acceptance。
14. Production Acceptance ≠ Readiness。
15. Readiness ≠ Go-Live。
16. Scenario exists ≠ requirement covered。
17. Scenario PASS with invalid boundary ≠ covered。
18. Fixture precondition ≠ behavior under test。
19. Acceptance Environment ≠ Production。
20. Scenario run ≠ evidence applicable。
21. applicability ≠ freshness。
22. freshness ≠ sufficiency。
23. Evidence reuse ≠ CI cache。
24. same commit ≠ same candidate。
25. same source ≠ same digest。
26. latest run ≠ applicable run。
27. rerun PASS ≠ old FAIL deleted。
28. invalid run ≠ product pass。
29. harness failure ≠ product failure。
30. waiver ≠ PASS。
31. Q0 ≠ waivable by percentage。
32. Evidence Pack ≠ folder。
33. pack ≠ Release Approval。
34. Coverage ≠ code coverage。
35. formal source authority完成。
36. no direct registry source editing。
37. frontend no manual COVERED。
38. frontend no manual PASS。
39. frontend no green-card gate inference。
40. no percentage masking Q0。
41. historical failures preserved。
42. newer FAIL cannot be replaced by older PASS。
43. product failure cannot be invalidated away。
44. exact candidate binding完成。
45. exact environment fingerprint完成。
46. exact scenario version完成。
47. exact fixture catalog完成。
48. applicability-before-freshness完成。
49. all stage attempts preserved。
50. Q0 stale/missing blocks。
51. immutable EvidencePack完成。
52. release binding hash完成。
53. page load read-only。
54. evidence download integrity完成。
55. routes完成。
56. permissions完成。
57. no acceptance superuser。
58. overview完成。
59. no primary percentage status。
60. Requirement Registry完成。
61. stable IDs完成。
62. risk classes完成。
63. registry provenance完成。
64. derivative banner完成。
65. Acceptance Obligation完成。
66. Scenario Catalog完成。
67. Scenario Groups完成。
68. Boundary semantics完成。
69. fixture behavior not counted完成。
70. Scenario detail完成。
71. scenario versioning完成。
72. assertion model完成。
73. no screenshot-only Q0 assertion。
74. fixture setup modes完成。
75. direct-seed boundary完成。
76. Acceptance Environment identity完成。
77. production guard完成。
78. unknown environment fail-closed。
79. run model完成。
80. execution state/result分离完成。
81. attempt immutability完成。
82. historical failures可见。
83. latest applicable valid完成。
84. no cherry pick完成。
85. invalidation governance完成。
86. product defect new candidate完成。
87. Run detail完成。
88. initial state hash完成。
89. sanitized logs完成。
90. Evidence model完成。
91. evidence types完成。
92. applicability states完成。
93. freshness states完成。
94. integrity states完成。
95. evidence immutability完成。
96. Evidence Reuse Decision完成。
97. same commit/digest boundary完成。
98. config/runtime compatibility完成。
99. Traceability Matrix完成。
100. coverage states完成。
101. no coverage percentage gate。
102. Requirement detail完成。
103. SystemAcceptanceGate完成。
104. ReleaseCoverageGate完成。
105. both required完成。
106. Q0 non-waivable完成。
107. waiver≠PASS完成。
108. Change Impact完成。
109. Defect Regression Trace完成。
110. Incident Regression Trace完成。
111. Acceptance Debt完成。
112. Q0 debt blocking完成。
113. RC Validation exact context完成。
114. all validation stages完成。
115. stage model完成。
116. stage attempts完成。
117. latest applicable valid rule完成。
118. no older PASS selection完成。
119. invalidation boundary完成。
120. product defect new candidate完成。
121. RC state完成。
122. validation pass policy完成。
123. identity/provenance stages完成。
124. quality/architecture/API/migration stages完成。
125. secret/supply-chain/performance stages完成。
126. system acceptance stage完成。
127. traceability stage完成。
128. compatibility stage完成。
129. pack stage完成。
130. Evidence Pack model完成。
131. canonical manifest完成。
132. secret exclusion完成。
133. pack validation完成。
134. stable hashes完成。
135. pack immutability完成。
136. historical failures included。
137. exceptions explicit。
138. release review binding完成。
139. pack detail完成。
140. coverage matrix完成。
141. no weighted score。
142. Q0 quick filter完成。
143. bidirectional trace navigation完成。
144. candidate→pack links完成。
145. environment view完成。
146. production endpoints isolated。
147. fakes labeled。
148. FakeExchange faults完成。
149. FakeMarket faults完成。
150. FakeAI deterministic完成。
151. AcceptanceClock separation完成。
152. failpoints acceptance-only完成。
153. control plane internal-only完成。
154. reset failure blocks next run。
155. no dirty environment run。
156. environment self-check完成。
157. evidence UTC time完成。
158. no browser-time validity。
159. capability DTOs完成。
160. APIs完成。
161. no result PATCH。
162. GET read-only完成。
163. idempotency完成。
164. optimistic concurrency完成。
165. unknown outcome safe handling完成。
166. SSE完成。
167. duplicate/out-of-order safe完成。
168. offline mutation disabled。
169. frontend structure完成。
170. candidate context完成。
171. no branch-only identity。
172. mismatch warning完成。
173. list columns完成。
174. status text完成。
175. historical FAIL visibility完成。
176. invalidation warning完成。
177. reuse compatibility UX完成。
178. no reuse-all。
179. hotfix validation完成。
180. new hotfix pack完成。
181. handoff links完成。
182. dirty environment state完成。
183. evidence metadata secret-safe完成。
184. safe artifact rendering完成。
185. bounded evidence loading完成。
186. performance bounded完成。
187. operation IDs完成。
188. indexes完成。
189. Redis non-authority完成。
190. audit mutations完成。
191. accessibility完成。
192. registry backend tests完成。
193. registry non-authority test完成。
194. scenario tests完成。
195. fixture bypass test完成。
196. valid precondition test完成。
197. environment tests完成。
198. production guard test完成。
199. acceptance run tests完成。
200. no older PASS test完成。
201. invalidation tests完成。
202. new candidate defect test完成。
203. evidence tests完成。
204. applicability-before-freshness test完成。
205. same commit/different digest test完成。
206. CI cache boundary test完成。
207. coverage tests完成。
208. Q0 missing test完成。
209. invalid boundary coverage test完成。
210. SystemAcceptance/Coverage separation test完成。
211. change impact tests完成。
212. requirement change stale test完成。
213. incident regression test完成。
214. all RC stage tests完成。
215. stage attempt tests完成。
216. stage product failure test完成。
217. compatibility test完成。
218. hotfix reuse test完成。
219. Evidence Pack tests完成。
220. pack tamper test完成。
221. pack secret test完成。
222. release binding test完成。
223. GET read-only tests完成。
224. idempotency tests完成。
225. concurrency tests完成。
226. permission tests完成。
227. PostgreSQL Testcontainers完成。
228. no H2完成。
229. Redis loss完成。
230. frontend requirement tests完成。
231. boundary tests完成。
232. run history tests完成。
233. evidence tests完成。
234. gate separation tests完成。
235. validation pipeline tests完成。
236. Evidence Pack UI tests完成。
237. no percentage-green test完成。
238. SSE tests完成。
239. accessibility tests完成。
240. Requirement Trace E2E完成。
241. Scenario Boundary E2E完成。
242. Run History E2E完成。
243. Q0 Gap E2E完成。
244. Evidence Applicability E2E完成。
245. Evidence Reuse E2E完成。
246. Validation Pipeline E2E完成。
247. Latest FAIL E2E完成。
248. Invalidation Boundary E2E完成。
249. Evidence Pack E2E完成。
250. Pack Tamper E2E完成。
251. Incident Regression E2E完成。
252. Permission E2E完成。
253. SSE Resync E2E完成。
254. traceability登记完成。
255. docs生成完成。
256. `mvn test`通过。
257. `mvn verify`通过。
258. frontend lint通过。
259. frontend typecheck通过。
260. frontend unit tests通过。
261. frontend build通过。
262. Playwright通过。
263. traceability validation通过。

---

# 313. Final Constraint

System Acceptance 必须始终遵循：

```text
Formal Markdown Requirement
→ Derived Requirement Registry
→ Acceptance Obligation
→ Scenario
→ Scenario Boundary
→ Assertion
→ Exact Candidate Run
→ Evidence
→ Coverage
```

绝不：

```text
Scenario exists
→ Requirement covered
```

绝不：

```text
Fixture seeded result
→ Transition tested
```

Coverage 必须始终遵循：

```text
COVERED
PARTIAL
MISSING
STALE
INDETERMINATE
```

绝不：

```text
98%
→ Green
```

如果：

```text
one Q0 MISSING
```

则：

```text
ReleaseCoverageGate
→ BLOCKED / FAIL
```

Acceptance Run 必须始终遵循：

```text
exact ReleaseCandidate
+ exact ScenarioVersion
+ exact EnvironmentFingerprint
+ exact FixtureCatalog
+ initialStateHash
→ immutable attempt
→ assertions
→ evidence
```

Rerun必须：

```text
new attempt
```

绝不：

```text
overwrite previous FAIL
```

Invalidation 必须始终遵循：

```text
invalid harness/environment/evidence
→ governed invalidation
```

绝不：

```text
product defect
→ invalidate FAIL
```

Evidence 必须始终遵循：

```text
Candidate Binding
→ Compatibility
→ Applicability
→ Freshness
→ Integrity
→ Sufficiency
```

绝不：

```text
fresh
→ applicable
```

绝不：

```text
same commit
→ reusable
```

RC Validation 必须始终遵循：

```text
RC-IDENTITY
→ RC-PROVENANCE
→ RC-BACKEND-QUALITY
→ RC-FRONTEND-QUALITY
→ RC-ARCHITECTURE
→ RC-API-CONTRACT
→ RC-MIGRATION
→ RC-SECRET-SCAN
→ RC-SUPPLY-CHAIN
→ RC-PERFORMANCE
→ RC-SYSTEM-ACCEPTANCE
→ RC-TRACEABILITY
→ RC-EVIDENCE-COMPATIBILITY
→ RC-EVIDENCE-PACK
```

每个Stage：

```text
all attempts preserved
→ latest applicable valid result selected
```

绝不：

```text
new FAIL
→ select old PASS
```

Evidence Pack 必须始终遵循：

```text
Exact Candidate
+ ValidationGateHash
+ Selected Evidence
+ Historical Failures
+ Invalidations
+ Exceptions
+ Impact Analyses
+ Reuse Decisions
+ Hashes
→ Canonical Manifest
→ Pack Hash
→ Validation
```

而：

```text
Evidence Pack VALID
≠ Release Approved
≠ Deployment
≠ Production Acceptance
≠ Production Readiness
≠ Go-Live
```

必须始终成立：

```text
FormalRequirement
= requirement derived from authoritative Markdown specification

AcceptanceObligation
= explicit proof obligation for a requirement

AcceptanceScenario
= versioned executable end-to-end proof definition

ScenarioBoundary
= declaration of what is actually tested vs preconditioned

AcceptanceRun
= immutable scenario execution against exact candidate/environment

EvidenceRecord
= immutable typed proof artifact with applicability/freshness/integrity

SystemAcceptanceGate
= execution success of required scenario set

ReleaseCoverageGate
= proof that formal critical requirements are truly covered

ChangeImpactAnalysis
= governed determination of what changed and what must rerun

AcceptanceDebt
= explicit known validation gap, never hidden backlog

ReleaseValidation
= exact RC stage pipeline

EvidencePack
= immutable canonical release-validation evidence bundle

System Acceptance / Traceability / Evidence Console
= proof and validation governance surface, never a manual PASS dashboard
```

只有当 QSP 能明确回答：

```text
这个Requirement来自哪份正式Markdown、哪个版本、哪个section？
它是Q0还是Q1？
它真正由哪些Scenario证明？
Scenario里哪些状态只是Fixture预置，哪些才是真正Behavior Under Test？
这次PASS到底跑的是哪个Release Candidate、哪个Artifact Digest、哪个EnvironmentFingerprint？
为什么旧PASS不能覆盖更新的FAIL？
什么情况下Run可以INVALIDATE，什么情况下必须修Product并产生新Candidate？
这份Evidence为什么适用于当前Candidate？
它只是Fresh，还是实际上也Compatible / Applicable？
为什么same commit仍可能不能复用Evidence？
为什么所有Scenario都PASS以后ReleaseCoverageGate仍可能失败？
为什么一个Q0 MISSING足以阻止整个RC，而不能被98%通过率掩盖？
Evidence Pack里为什么必须包含历史FAIL、Invalidation和Exception？
为什么Evidence Pack VALID以后仍然不能直接部署或Go-Live？
```

QSP 才真正拥有一个可以证明“这个Release Candidate满足了哪些正式要求、证据为什么可信、还有哪些缺口”的 System Acceptance / Traceability / Evidence Console，而不是一个把CI绿色状态包装成生产可信度的测试仪表盘。
