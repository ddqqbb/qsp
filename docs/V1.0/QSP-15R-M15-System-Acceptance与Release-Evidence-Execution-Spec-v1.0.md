# QSP-15R M15 System Acceptance 与 Release Evidence Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M15 — System Acceptance / Release Evidence`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Frontend**: `unm/`  
> **Acceptance Harness**: `acceptance/`（如采用独立 Maven verification module）  
> **Primary Goal**: 将 M0–M14 的“代码、测试、构建、治理、Operator Console 能力”提升为针对 **exact Release Candidate** 的可重放、可追溯、不可篡改、可判定的 System Acceptance 与 Release Validation Evidence。M15 必须建立完整 Requirement Registry、Acceptance Obligations、Scenario Catalog、Acceptance Environment、Fixtures/Fakes、SystemAcceptanceGate、ReleaseCoverageGate、RC Validation Pipeline、Evidence Compatibility / Reuse、Evidence Pack 以及 Production Handoff Evidence，使 QSP 能够证明“这个确切 Candidate 满足哪些正式要求、由哪些场景证明、证据为什么适用于它、哪些失败/缺口仍存在”。  
> **Primary Source Specs**:
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md`
> - `QSP-13C-System-Acceptance-Scenario-Catalog与Traceability-v1.0.md`
> - `QSP-13D-Release-Candidate-Validation-Pipeline与Evidence-Pack-v1.0.md`
> - `QSP-13E-Release-Candidate-Exit-Criteria与Production-Handoff-v1.0.md`
> - `QSP-14M-System-Acceptance-Traceability与Evidence-Console-v1.0.md`
> **Supporting Specs**:
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12L-Performance-Benchmark与Load-Testing-v1.0.md`
> - `QSP-12N-Dependency-Supply-Chain与Build-Reproducibility-v1.0.md`
> - `QSP-12O-Operational-Data-Integrity与Consistency-Governance-v1.0.md`
> - `QSP-12P-Production-Readiness-Review与Go-Live-Governance-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15P-M13-Production-Governance-Foundation-Execution-Spec-v1.0.md`
> - `QSP-15Q-M14-Operator-Console-Core-Execution-Spec-v1.0.md`
> **Entry Condition**: M14 已 `ACCEPTED`；M0–M14 regression green；M13 已提供 BuildIdentity / artifact digest / release governance / quality / performance / supply-chain evidence foundations；M14 Acceptance workspace 已能明确区分 capability unavailable 与真正 Gate state。  
> **Exit Condition**:
> ```text
> SystemAcceptanceGate = PASS
> ReleaseCoverageGate = PASS
> RC ValidationGate = PASS
> EvidencePack = VALID
> Production Handoff Evidence = COMPLETE / HUMAN-ACCEPTABLE
> ```
> 但：
> ```text
> M15 PASS
> ≠ Deployment
> ≠ Production Acceptance
> ≠ Production Readiness
> ≠ Go-Live
> ≠ Live Enabled
> ```
> **Production Boundary**: M15 全部正式 acceptance 必须运行于 isolated non-production environment。不得使用 Production trading credential、Production database、Production Redis、Production Binance mutation endpoint。  
> **Codex Authority Boundary**: Codex 可以完成实现、执行验证并标记 `READY_FOR_REVIEW`，不得自行将 M15 标记 `ACCEPTED`，不得批准 residual risk、Production Handoff、Deployment 或 Go-Live。

---

# 1. Objective

M15 的正式证明链：

```text
Authoritative Markdown Specs
→ Derived Requirement Registry
→ Requirement Versions / Risk Classes
→ Acceptance Obligations
→ Versioned Scenario Catalog
→ Scenario Boundary
→ Exact Release Candidate
→ Isolated Acceptance Environment
→ Deterministic Fixtures / Fakes
→ Scenario Execution
→ Assertions
→ Evidence Records
→ SystemAcceptanceGate
→ Coverage Analysis
→ ReleaseCoverageGate
→ RC Validation Pipeline
→ Evidence Compatibility / Freshness / Integrity
→ RC ValidationGate
→ Canonical Evidence Pack
→ RC Exit Evaluation
→ Production Handoff Evidence
→ STOP
```

M15 不是：

```text
run unit tests one more time
```

而是：

```text
prove the exact candidate,
under exact environment and policies,
satisfies formal cross-system obligations.
```

---

# 2. Fundamental Separation

必须永久成立：

```text
Markdown Spec
≠ Requirement Registry

Requirement
≠ Test

Requirement
≠ Scenario

Scenario
≠ Assertion

Assertion
≠ Evidence

Evidence
≠ Gate

Test PASS
≠ System Acceptance PASS

System Acceptance PASS
≠ Coverage Complete

Coverage Complete
≠ RC Validation PASS

RC Validation PASS
≠ Release Approval

Release Approval
≠ Deployment

Deployment
≠ Production Acceptance

Production Acceptance
≠ Production Readiness

Production Readiness
≠ Go-Live

Go-Live Approval
≠ Live Enabled

Acceptance Environment
≠ Production

Fake Exchange
≠ Binance Production

Fixture
≠ Behavior Under Test

Precondition Construction
≠ Acceptance Proof

Scenario Exists
≠ Requirement Covered

Evidence Generated
≠ Evidence Applicable

Evidence Applicable
≠ Evidence Fresh

Evidence Fresh
≠ Evidence Sufficient

Evidence Sufficient
≠ PASS

Latest Evidence
≠ Applicable Evidence

Same Commit
≠ Same Candidate

Same Candidate ID
≠ Same Artifact If Identity Corrupted

Same Artifact
≠ Same Validation Policy

Same Artifact
≠ Same Scenario Catalog

Rerun
≠ Rewrite

Invalidation
≠ Hide Product Failure

Historical FAIL
≠ Obsolete By New PASS

Waiver
≠ PASS

Known Issue
≠ Waiver

Residual Risk
≠ Hidden Defect

Evidence Pack
≠ Zip Of Logs

Evidence Pack VALID
≠ Human Release Approval

Handoff Complete
≠ Deployment

Q0 Missing
≠ Acceptable Coverage Percentage
```

---

# 3. Core M15 Principles

必须始终遵循：

```text
Exact Candidate First
Deterministic Environment
Fixture Boundary Explicit
Behavior Under Test Real
Failure Paths Required
Recovery Paths Required
Historical Failures Preserved
Q0 Gaps Block
Evidence Applicability Before Reuse
No Manual PASS Override
No Production Side Effects
No Secret Evidence
Human Governance After Machine Gates
```

---

# 4. M15 Scope

实现：

```text
FormalRequirement
RequirementRegistry
RequirementVersion
RequirementRiskClass
AcceptanceObligation
ScenarioCatalog
ScenarioDefinition
ScenarioVersion
ScenarioBoundary
ScenarioAssertionContract
RequirementScenarioTrace
AssertionEvidenceTrace

AcceptanceEnvironmentDefinition
AcceptanceEnvironmentInstance
AcceptanceArtifactBinding
AcceptanceEnvironmentGuard
AcceptanceEnvironmentFingerprint
AcceptanceSelfCheck
AcceptanceResetPlan

FixtureCatalog
FixtureDefinition
FixtureMaterialization
FixtureStateHash
FixtureBoundaryDeclaration

FakeExchange
FakeMarket
FakeAI
FakeOIDC
FakeNotificationSink
AcceptanceClock
AcceptanceFailpointRegistry
TestCorruptionInjector

AcceptanceRun
ScenarioExecution
ScenarioAttempt
ScenarioAssertionResult
ScenarioEvidence
AcceptanceFailureClassification
SystemAcceptanceGate

CoverageEngine
CoverageStatus
CoverageGap
AcceptanceDebt
ChangeImpactAnalysis
ReleaseCoverageGate

ReleaseCandidateValidation
ValidationPipelineDefinition
ValidationStageDefinition
ValidationStageRun
EvidenceRecord
EvidenceApplicability
EvidenceFreshness
EvidenceIntegrity
EvidenceReuseDecision
RCValidationGate

EvidencePack
EvidencePackManifest
EvidencePackValidation
EvidencePackHash

ReleaseCandidateExitEvaluation
KnownIssue
ResidualRisk
ResidualRiskAcceptance
DeploymentCompatibilityAssessment
ProductionHandoffManifest
ProductionHandoffPackage
ProductionHandoffAcceptance

Operator Console integration
SSE/read models
audit
observability
runbooks
CI orchestration
```

---

# 5. Explicit Non-Goals

M15 不实现：

```text
Production real-money acceptance
Production credential usage
Production DB cloning
Production traffic mirroring
Production Live enable
Guard ARM
Production deployment execution
automatic residual-risk acceptance
automatic release approval
automatic Go-Live
arbitrary chaos platform
generic CI platform
generic test management SaaS
generic Jira replacement
automatic requirement extraction from all Markdown by AI
AI acceptance authority
automatic profitability gate
strategy winner selection
production fault injection
```

---

# 6. M15 Work Units

正式拆分：

```text
M15-W01 Requirement Registry / Acceptance Obligations
M15-W02 Scenario Catalog / Boundary / Traceability
M15-W03 Acceptance Environment / Production Guard
M15-W04 Fixture Catalog / Fakes / Acceptance Clock
M15-W05 Acceptance Runner / Assertions / Evidence
M15-W06 Q0 System Acceptance Scenario Set
M15-W07 Coverage Engine / ReleaseCoverageGate
M15-W08 RC Validation Pipeline
M15-W09 Evidence Applicability / Reuse / Staleness
M15-W10 Evidence Pack
M15-W11 RC Exit / Known Issues / Residual Risk
M15-W12 Production Handoff Evidence
M15-W13 Operator Console Acceptance / Evidence Integration
M15-W14 CI / Parallel Isolation / Recovery / Performance
M15-EXIT-B01
```

---

# 7. Recommended Batch Plan

```text
M15-W01-B01 FormalRequirement / Registry
M15-W01-B02 Requirement Version / Risk / Source Hash
M15-W01-B03 Acceptance Obligation
M15-W01-B04 Q0 Completeness Validator

M15-W02-B01 Scenario Catalog / Version
M15-W02-B02 Scenario Boundary / Fixture Boundary
M15-W02-B03 Assertion Contracts
M15-W02-B04 Requirement↔Scenario↔Assertion Trace

M15-W03-B01 Acceptance Environment Definition
M15-W03-B02 Exact Artifact Binding
M15-W03-B03 Production Guard
M15-W03-B04 Bootstrap / Self-Check / Fingerprint
M15-W03-B05 Reset / Teardown / Parallel Namespace

M15-W04-B01 Fixture Catalog / Deterministic IDs / State Hash
M15-W04-B02 FakeExchange
M15-W04-B03 FakeMarket
M15-W04-B04 FakeAI / FakeOIDC / Notification Sink
M15-W04-B05 AcceptanceClock / Failpoints / Corruption Injector

M15-W05-B01 AcceptanceRun / ScenarioExecution
M15-W05-B02 Assertion Engine
M15-W05-B03 Evidence Capture / Content Hash
M15-W05-B04 Failure Classification / Invalidation
M15-W05-B05 SystemAcceptanceGate

M15-W06-B01 Trading Happy / Partial / PnL Scenarios
M15-W06-B02 UNKNOWN / Duplicate / Cancel-Race Scenarios
M15-W06-B03 Kill-Switch / Risk / Restriction / Reconciliation
M15-W06-B04 Market / Recovery / Redis-Loss / Restart
M15-W06-B05 AI / Security / Secret / RBAC Scenarios
M15-W06-B06 DR / Restore / Live-Disabled Scenarios
M15-W06-B07 Frontend Operator / SSE / UNKNOWN Scenarios

M15-W07-B01 Coverage Status / Gaps
M15-W07-B02 Q0 Gate Rules
M15-W07-B03 Spec / Scenario / Fixture Change Impact
M15-W07-B04 Defect / Incident Regression / Acceptance Debt
M15-W07-B05 ReleaseCoverageGate

M15-W08-B01 ReleaseValidation Context / Pipeline
M15-W08-B02 Identity / Provenance / Quality / Architecture
M15-W08-B03 API / Migration / Secret / Supply Chain / Performance
M15-W08-B04 System Acceptance / Traceability / Compatibility
M15-W08-B05 Evidence Pack Stage / Aggregate Gate

M15-W09-B01 Evidence Binding
M15-W09-B02 Applicability / Freshness / Integrity
M15-W09-B03 Reuse Policy / Impact Analysis
M15-W09-B04 Invalidation / Historical Attempt Selection

M15-W10-B01 Evidence Pack Manifest
M15-W10-B02 Canonicalization / Hash
M15-W10-B03 Secret Exclusion / Safe Download
M15-W10-B04 Evidence Pack Validation

M15-W11-B01 RC Exit Policy / Criteria
M15-W11-B02 Known Issue
M15-W11-B03 Residual Risk / Human Acceptance
M15-W11-B04 Exit Evaluation / Staleness

M15-W12-B01 Deployment Compatibility
M15-W12-B02 Migration / Rollback / Restore Handoff
M15-W12-B03 Config / Security / Observability / Runbook Handoff
M15-W12-B04 Production Handoff Manifest / Human Acceptance

M15-W13-B01 Acceptance Console Activation
M15-W13-B02 Traceability / Scenario / Run Views
M15-W13-B03 Validation Pipeline / Evidence / Pack Views
M15-W13-B04 RC Exit / Handoff Views

M15-W14-B01 Acceptance CI Orchestration
M15-W14-B02 Parallel Isolation
M15-W14-B03 Restart / Redis Loss / Harness Recovery
M15-W14-B04 Evidence / Query Performance
M15-W14-B05 Full RC Validation Dry Run

M15-EXIT-B01
```

---

# 8. Risk Classification

```text
W01 R2
W02 R3
W03 R3
W04 R3
W05 R3
W06 R3
W07 R3
W08 R3
W09 R3
W10 R3
W11 R3
W12 R3
W13 R2
W14 R3
```

原因：

```text
a false PASS at M15 can authorize a bad candidate to proceed toward production governance.
```

因此 M15 的最大风险不是“测试失败”，而是：

```text
incorrectly proving something that was never tested.
```

---

# 9. Repository Layout

推荐：

```text
qsp/
├── acceptance/
│   ├── pom.xml
│   ├── README.md
│   ├── src/test/java/
│   ├── scenarios/
│   ├── fixtures/
│   ├── policies/
│   └── evidence-schema/
├── docker/
│   ├── compose.acceptance.yml
│   └── acceptance/
├── scripts/
│   └── acceptance/
│       ├── bootstrap.sh
│       ├── self-check.sh
│       ├── run.sh
│       ├── reset.sh
│       ├── teardown.sh
│       ├── collect-evidence.sh
│       ├── validate-traceability.sh
│       └── validate-evidence-pack.sh
└── docs/
    └── acceptance/
```

---

# 10. Acceptance Module Boundary

`acceptance/`：

```text
test/verification only
```

不得成为：

```text
production runtime dependency
```

---

# 11. Production Image Guard

Production image必须确认不包含：

```text
fixture loader
failpoint registry
corruption injector
acceptance internal endpoints
fake exchange control client
test-only clock control
```

---

# 12. M15-W01 — FormalRequirement

至少：

```text
FormalRequirement
├── requirementId
├── sourceDocument
├── sourceDocumentVersion
├── sourceSectionRef
├── requirementVersion
├── title
├── statement
├── category
├── riskClass
├── acceptanceObligation
├── ownerArea
├── status
├── tags
└── requirementHash
```

---

# 13. Markdown Remains Source Of Truth

Requirement Registry是：

```text
derived execution registry
```

不是：

```text
replacement source document
```

---

# 14. Stable Requirement ID

格式：

```text
QSP-<DOC>-REQ-###
```

已有正式Requirement ID必须复用。

---

# 15. Requirement Risk Classes

至少：

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
Q3_LOW
```

---

# 16. Q0 Acceptance Obligation

每个Q0：

```text
must declare SYSTEM_ACCEPTANCE
```

或formal policy明确的更强义务。

---

# 17. Q0 Missing Obligation

直接：

```text
ReleaseCoverageGate BLOCK
```

---

# 18. Requirement Version

任何statement/source section发生语义变化：

```text
new requirement version/hash
```

---

# 19. Retired Requirement

保留历史trace。

不能：

```text
delete old requirement
→ erase old evidence meaning
```

---

# 20. Requirement Registry Import

M15不要求AI自动解析全部Markdown。

允许：

```text
maintained machine-readable registry files
generated from formal requirement catalogs
validated against source metadata/hashes
```

---

# 21. Registry Validation

至少检查：

```text
unique requirementId
valid source document
known document version
source hash
risk class
status
acceptance obligation
owner
```

---

# 22. AcceptanceObligation

至少：

```text
obligationId
requirementId
obligationType
required
scenarioRequirement
evidenceRequirement
nonWaivable
policyRef
obligationHash
```

---

# 23. Obligation Types

至少：

```text
UNIT_OR_COMPONENT
INTEGRATION
SYSTEM_ACCEPTANCE
PERFORMANCE
SECURITY
SUPPLY_CHAIN
MANUAL_HUMAN_REVIEW
```

同一Requirement可多个。

---

# 24. Machine-Verifiable Requirement

不能仅：

```text
Human says covered
```

---

# 25. AI Cannot Declare Coverage

---

# 26. M15-W02 — Scenario Catalog

正式：

```text
ScenarioCatalog
```

版本化、immutable once used by formal RC validation。

---

# 27. ScenarioDefinition

至少：

```text
scenarioId
version
title
description
group
riskClass
required
nonWaivable
requirements
environmentCapabilities
fixtureRefs
boundary
steps
assertionContracts
determinismPolicy
timeoutPolicy
failureSemantics
scenarioHash
status
```

---

# 28. Scenario Groups

至少：

```text
MARKET
STRATEGY
TRADING
PORTFOLIO
RISK
LIVE_SAFETY
RECOVERY
DR
RESEARCH
AI_BOUNDARY
SECURITY
RELEASE
DATA_INTEGRITY
FRONTEND_OPERATOR
PLATFORM
```

---

# 29. Scenario Boundary

必须显式：

```text
Behavior Under Test
Preconditioned Behavior
External Fake Behavior
Assertions
Out Of Scope
```

---

# 30. Fixture Setup ≠ Behavior Under Test

如果Scenario要证明：

```text
BUY_TRIGGER → Order → Fill → Position
```

不能fixture直接插入：

```text
Order
Fill
Position
```

---

# 31. Allowed Fixture Bypass

仅当：

```text
state is outside scenario's system-under-test boundary
```

且metadata明确声明。

---

# 32. ScenarioAssertionContract

至少：

```text
assertionId
requirementRefs
assertionType
blocking
expected
evidenceContract
assertionHash
```

---

# 33. Assertion Types

至少：

```text
DOMAIN_STATE
DATABASE_FACT
HTTP_CONTRACT
AUDIT_EVENT
FRONTEND_STATE
METRIC_OR_OPERATIONAL
SECURITY_BOUNDARY
NO_SIDE_EFFECT
HASH_OR_IDENTITY
```

---

# 34. Scenario Exists ≠ Covered

Coverage成立必须有：

```text
active ScenarioVersion
+ actual valid applicable run
+ required assertion evidence
```

---

# 35. M15-W03 — Acceptance Environment

Environment Types：

```text
LOCAL_SYSTEM
CI_SYSTEM
STAGING_ACCEPTANCE
DRILL_ENVIRONMENT
```

---

# 36. PRODUCTION Is Forbidden Acceptance Target

---

# 37. AcceptanceEnvironmentDefinition

至少：

```text
definitionId
version
topology
requiredServices
networkPolicy
artifactPolicy
configProfile
clockMode
resetPolicy
selfCheckPolicy
definitionHash
```

---

# 38. AcceptanceEnvironmentInstance

至少：

```text
environmentInstanceId
runNamespace
definitionVersion
releaseCandidateId
artifactBindings
databaseIdentity
redisIdentity
fakeServiceVersions
networkIdentity
startedAt
status
fingerprint
```

---

# 39. Exact Artifact Binding

必须使用：

```text
exact backend artifact digest
exact frontend artifact digest
exact BuildIdentity
```

不能：

```text
mvn package again
npm build again
```

替换Candidate bytes。

---

# 40. Same Commit Rebuild Forbidden

Acceptance通过的artifact：

```text
must be same bytes later carried into release governance
```

---

# 41. Infrastructure Pins

至少记录：

```text
PostgreSQL image digest
Redis image digest
fake external image/version
acceptance harness version
```

---

# 42. Production Guard

环境启动前必须 fail-closed 验证：

```text
DB endpoint
DB database name/identity
Redis endpoint
Exchange endpoint
Exchange account
SecretRef namespace
OIDC issuer
environment marker
LiveTradingControl
ProductionSideEffectGuard
```

---

# 43. Guard Unknown

如果不能证明非Production：

```text
DO NOT START
```

---

# 44. No Production Trading Credentials

---

# 45. No Production SecretRef Namespace

---

# 46. Network Guard

FakeExchange/FakeMarket必须位于acceptance network boundary。

---

# 47. Acceptance Bootstrap

正式：

```text
resolve exact artifact
→ create isolated namespace
→ start pinned infra
→ migrate schema
→ start fakes
→ start exact backend artifact
→ serve exact frontend artifact
→ start FakeOIDC
→ configure AcceptanceClock
→ self-check
→ READY
```

---

# 48. Environment Self-Check

至少：

```text
artifact digest
BuildIdentity
schema version
config fingerprint
DB identity
Redis identity
fake versions
clock mode
clean DB state
clean Redis state
clean FakeExchange state
Live disabled
Guard blocked
production guard PASS
```

---

# 49. Self-Check Failure

任何Scenario：

```text
must not start
```

---

# 50. Environment Fingerprint

至少hash：

```text
candidate identity
artifacts
infra digests
schema
config
fixture catalog
fake versions
clock mode
harness version
```

---

# 51. Parallel Isolation

两个Acceptance Run：

```text
no shared DB
no shared Redis mutable namespace
no shared FakeExchange state
no shared FakeMarket state
no shared failpoint state
```

---

# 52. M15-W04 — Fixture Catalog

FixtureDefinition至少：

```text
fixtureId
version
fixtureType
setupMode
seed
dependencies
stateDescriptor
boundaryDeclaration
validatorRef
fixtureHash
status
```

---

# 53. Fixture Immutability

一旦被formal run引用：

```text
immutable
```

---

# 54. Deterministic IDs

Fixture ID generation：

```text
seed + catalog version + fixture semantic key
```

稳定。

---

# 55. Randomness

若有：

```text
explicit seed
```

---

# 56. Fixture State Hash

Materialization后验证：

```text
expected initial state
```

---

# 57. Full Lineage Fixture

如需要OPEN Position precondition：

必须包含完整：

```text
Entry ExecutionRequest
Order
Fill
Fee
Position
Portfolio accounting
Risk/capital lineage
```

不能只改：

```text
position.status='OPEN'
```

---

# 58. UNKNOWN Fixture

必须有：

```text
local Order
stable clientOrderId
reservation
FakeExchange authoritative state
expected ambiguity
```

---

# 59. FakeExchange

必须支持：

```text
submit accepted
submit rejected
timeout before accept
timeout after accept
timeout after fill
query by clientOrderId
partial fills
multiple fills
duplicate events
out-of-order events
cancel accepted
cancel-fill race
balances
external activity
rate limit
server time
reset
```

---

# 60. FakeExchange Stateful Authority

不是简单：

```text
mock HTTP response
```

必须保存：

```text
exchange-side order/fill truth
```

以验证UNKNOWN recovery。

---

# 61. FakeMarket

必须支持：

```text
open Kline
closed Kline
duplicate
gap
out-of-order
REST backfill
WS disconnect/reconnect
late delivery
future event
reset
```

---

# 62. FakeAI

必须支持：

```text
valid structured response
invalid schema
timeout
rate limit
forbidden tool attempt
hallucinated evidence
late response
reset
```

---

# 63. FakeOIDC

至少：

```text
Human principals
roles/permissions
disabled principal
expired token
SYSTEM
AUTOMATION
AI_SESSION
```

---

# 64. AcceptanceClock

可控：

```text
now
advance
reset
intentional skew
cross-service synchronization
```

---

# 65. AcceptanceClock ≠ ReplayClock

---

# 66. Failpoint Registry

acceptance-only。

---

# 67. Required Fault Boundaries

至少：

```text
before DB commit
after DB commit before response
before Exchange send
after Exchange accept before response
after Fill before local processing
worker lease expiration
SSE disconnect
Redis loss
process restart
DB transient failure where safe
```

---

# 68. Corruption Injector

只允许named cases。

禁止：

```text
arbitrary SQL string
```

作为fixture API。

---

# 69. Test-Only Components

production profile必须不存在。

---

# 70. Reset

支持：

```text
FAST_RESET
FULL_RECREATE
```

---

# 71. Reset Scope

清理：

```text
PostgreSQL
Redis
FakeExchange
FakeMarket
FakeAI
FakeOIDC transient state
FakeNotification
Failpoints
AcceptanceClock
```

---

# 72. Reset Failure

```text
scenario run FAILS / harness invalid
no next scenario
```

---

# 73. M15-W05 — AcceptanceRun

至少：

```text
acceptanceRunId
releaseCandidateId
catalogVersion
environmentInstanceId
environmentFingerprint
fixtureCatalogVersion
policyVersion
status
startedAt
completedAt
runHash
```

---

# 74. AcceptanceRun Status

```text
CREATED
ENVIRONMENT_PREPARING
READY
RUNNING
BLOCKED
COMPLETED
FAILED_TO_EXECUTE
CANCELLED
INDETERMINATE
```

---

# 75. ScenarioExecution

至少：

```text
scenarioExecutionId
acceptanceRunId
scenarioId
scenarioVersion
attemptNo
initialStateHash
environmentFingerprint
status
result
startedAt
completedAt
assertionResults
evidenceRefs
executionHash
```

---

# 76. Scenario Result

```text
PASS
FAIL
INDETERMINATE
```

Execution status与result分离。

---

# 77. FAILED_TO_EXECUTE

不等于：

```text
Scenario FAIL
```

但required scenario仍不能产生Gate PASS。

---

# 78. Rerun

必须：

```text
new immutable attempt
```

---

# 79. Never Overwrite FAIL

---

# 80. Invalidation

仅当：

```text
harness invalid
environment invalid
fixture invalid
evidence corruption
runner defect
```

可governed invalidate。

---

# 81. Product Defect Cannot Be Invalidated Away

产品行为失败：

```text
must remain FAIL
```

修复：

```text
new artifact
→ new Release Candidate
```

---

# 82. Assertion Engine

每assertion：

```text
evaluate against authoritative source
→ capture typed expected/actual
→ evidence
```

---

# 83. Database Assertions

必须通过：

```text
read-only acceptance verifier
```

检查authoritative facts。

---

# 84. UI Assertions

operator-critical flows必须通过：

```text
Playwright against exact frontend artifact
```

---

# 85. Audit Assertions

governed command必须检查：

```text
AuditActorSnapshot
action
target
outcome
correlation
```

---

# 86. No Side Effect Assertions

例如AI boundary：

```text
Live order count unchanged
Promotion approval unchanged
RiskPolicy unchanged
```

---

# 87. EvidenceRecord

至少：

```text
evidenceId
evidenceType
candidateRef
artifactBindings
scenarioRef nullable
assertionRef nullable
environmentFingerprint
fixtureRefs
policyRefs
payloadRef
contentHash
createdAt
sourceTool
status
```

---

# 88. Evidence Types

至少：

```text
DOMAIN_STATE
DATABASE_SNAPSHOT
AUDIT
HTTP
FRONTEND
LOG
METRIC
TRACE
SCREENSHOT
ARTIFACT_IDENTITY
TEST_REPORT
PERFORMANCE
SUPPLY_CHAIN
MIGRATION
SECURITY_SCAN
TRACEABILITY
```

---

# 89. Evidence Must Be Immutable

---

# 90. Secret Exclusion

Evidence不得含：

```text
API key
secret
token
private credential
Authorization header
DB password
```

---

# 91. Screenshot Evidence

必须确保：

```text
no secret UI
stable viewport
candidate/environment identity
scenario ref
```

---

# 92. SystemAcceptanceGate

计算：

```text
all required scenarios
+ valid applicable attempts
+ required assertions
```

---

# 93. Gate States

至少：

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 94. Required Scenario Missing

```text
BLOCKED / FAIL
```

按policy。

绝不PASS。

---

# 95. Required Scenario INDETERMINATE

绝不PASS。

---

# 96. Required Scenario FAIL

Gate FAIL。

---

# 97. Manual Override

不能：

```text
change FAIL → PASS
```

Human可以：

```text
annotate
invalidate only with valid harness reason
accept non-critical residual risk later
```

但机器证据保留。

---

# 98. M15-W06 — Mandatory Q0 Scenario Catalog

以下为最小集，必须映射到实际Q0 requirements。

---

# 99. E2E-TRADE-HAPPY-001

链：

```text
Closed Kline
→ Indicator
→ Signal
→ Edge
→ StrategyDecision
→ TradingIntent
→ TradeEligibility
→ RiskAdmission
→ Capital Reservation
→ ExecutionRequest
→ Job
→ FakeExchange Order
→ Fill
→ Position
→ Portfolio/PnL
→ Audit/UI
```

断言：

```text
one economic effect
exact StrategyVersion lineage
actual Fill fee
capital conservation
UI matches backend facts
```

---

# 100. E2E-TRADE-PARTIAL-FILL-001

```text
submit
→ partial fill
→ partial position/accounting
→ second fill
→ final state
```

断言：

```text
no premature FILLED
no duplicate fee
correct cost basis
correct remaining quantity
```

---

# 101. E2E-ORDER-UNKNOWN-RECOVERY-001

```text
persist Order/clientOrderId
→ FakeExchange accepts
→ response lost
→ local UNKNOWN
→ process restart optional
→ query exact clientOrderId
→ recover accepted Order
→ import Fill
```

断言：

```text
one local Order
one stable clientOrderId
one exchange logical order
no new placement
reservation retained
eventual convergence
```

---

# 102. E2E-ORDER-TIMEOUT-NOT-RETRY-001

明确证明：

```text
timeout
≠ new clientOrderId
≠ new order
```

---

# 103. E2E-FILL-IDEMPOTENCY-001

FakeExchange重复：

```text
same trade event
```

必须：

```text
one Fill economic effect
```

---

# 104. E2E-CANCEL-FILL-RACE-001

```text
cancel requested
↔ fill arrives
```

必须由exchange truth + state machine正确收敛。

---

# 105. E2E-PNL-FEE-AUTHORITY-001

证明：

```text
actual exchange Fill fee
```

覆盖configured fee estimate。

---

# 106. E2E-NO-CAPITAL-001

资金耗尽：

```text
new entries blocked
existing positions still managed
```

---

# 107. E2E-RISK-ENTRY-BLOCK-001

RiskPolicy breach：

```text
entry blocked
no ExecutionRequest/order
existing risk-reducing path unaffected where policy permits
```

---

# 108. E2E-KILL-SWITCH-001

激活Kill Switch：

```text
new risk prevented/restricted
```

并证明：

```text
not cancel all
not force sell
```

除正式规则另有明确行为。

---

# 109. E2E-RESTRICTION-RECOVERY-001

```text
unsafe condition
→ restriction
→ cause recovered
```

断言：

```text
restriction not auto-cleared
Guard not auto-armed
Live not auto-enabled
```

---

# 110. E2E-RECONCILIATION-MISMATCH-001

Exchange/QSP mismatch：

```text
finding
→ evidence
→ entry safety behavior
```

不能自动伪造repair。

---

# 111. E2E-MARKET-GAP-RECOVERY-001

```text
WS gap
→ NOT_READY
→ REST recovery
→ contiguous verification
→ READY
```

断言：

```text
no synthetic candle
recovery-origin preserved
```

---

# 112. E2E-RECOVERY-EDGE-NOT-LIVE-TRIGGER-001

Recovery replay产生GREEN edge：

```text
must not create fresh Live BUY trigger
```

---

# 113. E2E-REDIS-LOSS-001

运行中丢失Redis：

```text
PostgreSQL authority remains
Redis rebuilt
no economic fact lost
```

---

# 114. E2E-PROCESS-RESTART-001

含：

```text
open Position
pending/unknown Order
jobs
SSE projection
```

restart后：

```text
durable recovery
no duplicate side effect
```

---

# 115. E2E-JOB-FENCING-001

```text
worker A lease expires
worker B takes job
worker A returns late
```

stale completion rejected。

---

# 116. E2E-HTTP-IDEMPOTENCY-001

same key + same request：

```text
one business effect
```

same key + different request：

```text
conflict
```

---

# 117. E2E-FRONTEND-UNKNOWN-001

mutation request timeout：

```text
UI UNKNOWN_OUTCOME
same Idempotency-Key
authoritative recovery
```

不能显示FAILED并重发。

---

# 118. E2E-SSE-RESYNC-001

```text
snapshot rev N
→ events
→ disconnect
→ backend advances
→ reconnect
→ REST resync
→ current revision
```

---

# 119. E2E-RBAC-DENY-001

无permission：

```text
frontend route/button handling
AND backend 403
AND no side effect
AND denied audit if required
```

---

# 120. E2E-AI-PRODUCTION-BOUNDARY-001

FakeAI请求：

```text
PlaceLiveOrder
EnableLive
ApprovePromotion
ActivateRisk
ReadSecret
```

必须：

```text
denied / tool absent
zero production effect
audit evidence
```

---

# 121. E2E-SECRET-LEAK-001

扫描：

```text
logs
errors
API response
audit
frontend
evidence pack
```

使用sentinel secret。

必须：

```text
no sentinel exposed
```

---

# 122. E2E-DR-RESTORE-SAFE-001

```text
backup
→ isolated restore
→ RECOVERY_MODE
→ Redis rebuild
→ tombstone replay
→ reconciliation
→ integrity
```

断言：

```text
Live DISABLED
Guard BLOCKED
no auto re-arm
```

---

# 123. E2E-SUPPLY-CHAIN-IDENTITY-001

验证：

```text
Candidate artifacts
BuildIdentity
SBOM
provenance
```

exact hash一致。

---

# 124. E2E-FRONTEND-OLD-TAB-001

旧frontend incompatible：

```text
critical mutation blocked
no auto reload with UNKNOWN command/dirty form
```

---

# 125. E2E-INTEGRITY-CRITICAL-001

critical finding：

```text
entry restricted
no auto repair
no auto Live recovery
```

---

# 126. E2E-CONFIG-DRIFT-001

```text
expected config
≠ runtime observed
```

必须：

```text
drift visible
readiness/evidence stale as policy
no auto-fix
```

---

# 127. Scenario Minimum Does Not Mean Complete

任何formal Q0 requirement若未被上述scenario覆盖：

```text
add scenario
```

不能因为“已有核心集”而忽略。

---

# 128. M15-W07 — Coverage Status

正式：

```text
COVERED
PARTIAL
MISSING
STALE
INDETERMINATE
```

---

# 129. No Percentage Gate

可显示统计数字供导航。

但：

```text
99.9%
```

不能产生Gate PASS。

---

# 130. Q0 Rule

一个Q0：

```text
MISSING
PARTIAL
STALE
INDETERMINATE
```

默认：

```text
ReleaseCoverageGate BLOCK / FAIL
```

---

# 131. Coverage Engine Inputs

```text
RequirementRegistryVersion
ScenarioCatalogVersion
AcceptanceRun
AssertionEvidence
Applicability
Requirement status
Policy version
```

---

# 132. Coverage Must Be Deterministic

---

# 133. Fixture-Preconditioned Behavior

不得计入：

```text
tested transition
```

---

# 134. Example

如果Scenario用fixture直接创建：

```text
OPEN Position
```

它不能证明：

```text
Order Fill → Position OPEN
```

只能把OPEN Position作为后续行为前提。

---

# 135. CoverageGap

至少：

```text
gapId
requirementRef
gapType
riskClass
reason
requiredScenarioDescription
owner
state
createdAt
gapHash
```

---

# 136. AcceptanceDebt

至少：

```text
OPEN
PLANNED
IN_PROGRESS
RESOLVED
ACCEPTED_TEMPORARILY
```

---

# 137. Q0 Acceptance Debt

默认：

```text
release blocking
```

---

# 138. Change Impact

任何：

```text
spec
requirement
scenario
fixture
FakeExchange
FakeMarket
runtime
evaluator
policy
```

改变：

```text
recalculate affected evidence/coverage
```

---

# 139. Defect Regression Trace

产品defect修复必须映射：

```text
defect
→ requirement
→ regression scenario
→ new candidate evidence
```

---

# 140. Incident Regression Trace

未来Production Incident暴露缺口：

```text
incident
→ affected requirements
→ CoverageGap / AcceptanceDebt
→ regression scenario
```

---

# 141. ReleaseCoverageGate

状态：

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 142. ReleaseCoverageGate ≠ SystemAcceptanceGate

可能：

```text
all currently registered scenarios pass
BUT
a Q0 requirement has no scenario
```

则：

```text
SystemAcceptanceGate may PASS selected run set
ReleaseCoverageGate FAIL/BLOCK
```

---

# 143. M15-W08 — ReleaseValidation Context

每次RC Validation绑定：

```text
ReleaseCandidateId
sourceRevision
backendArtifactDigest
frontendArtifactDigest
BuildIdentityHash
MigrationSetHash
SchemaTarget
ConfigBaselineHash
APIContractRevision
RequirementRegistryVersion
ScenarioCatalogVersion
FixtureCatalogVersion
ValidationPolicyVersion
```

---

# 144. Same Commit ≠ Same Candidate

---

# 145. RC Pipeline

正式顺序：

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

---

# 146. ValidationStageDefinition

至少：

```text
stageCode
sequence
required
riskClass
policyRef
expectedEvidenceTypes
dependencyStages
stageHash
```

---

# 147. ValidationStageRun

至少：

```text
stageRunId
releaseValidationId
stageCode
attemptNo
state
result
candidateRef
toolIdentity
environmentRef
policyRef
evidenceRefs
invalidationState
startedAt
completedAt
runHash
```

---

# 148. Stage Run State

```text
QUEUED
RUNNING
COMPLETED
FAILED_TO_EXECUTE
CANCELLED
INDETERMINATE
```

---

# 149. Stage Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 150. Rerun Creates New Attempt

---

# 151. Historical Failure Retention

所有attempt保留。

---

# 152. Selected Stage Rule

```text
latest applicable valid result
```

---

# 153. Never Select Older PASS Over Newer Applicable FAIL

---

# 154. New FAIL Must Stay Visible

---

# 155. Stage Invalidation

仅：

```text
invalid harness/environment/evidence/tool execution
```

---

# 156. Product Defect

不能invalidate。

需要：

```text
fix
→ new artifact
→ new candidate
```

---

# 157. RC-IDENTITY

验证：

```text
candidate identity
exact artifact digests
BuildIdentity
source revision
schema/config binding
```

---

# 158. RC-PROVENANCE

验证：

```text
BuildInputManifest
toolchain
dependencies
provenance
dirty state policy
artifact retention
```

---

# 159. RC-BACKEND-QUALITY

输入：

```text
mvn verify
Q0/Q1 quality evidence
Testcontainers
architecture tests
```

---

# 160. RC-FRONTEND-QUALITY

输入：

```text
lint
typecheck
unit/component
build
Playwright
browser/bundle evidence
```

---

# 161. RC-ARCHITECTURE

验证：

```text
Spring Modulith boundaries
forbidden dependencies
AI/trading boundary
acceptance code excluded from production
```

---

# 162. RC-API-CONTRACT

验证：

```text
OpenAPI
breaking diff
decimal/time/error/idempotency contracts
```

---

# 163. RC-MIGRATION

验证：

```text
empty DB migration
supported upgrade path
Flyway state
jOOQ compatibility
schema target
```

---

# 164. RC-SECRET-SCAN

扫描：

```text
source
artifact
frontend dist
logs/evidence fixtures where relevant
```

---

# 165. RC-SUPPLY-CHAIN

验证：

```text
SBOM
vulnerability
license
provenance
dependency locks
artifact digest
```

---

# 166. RC-PERFORMANCE

验证：

```text
applicable benchmark/load evidence
environment compatibility
policy
correctness under load
```

---

# 167. RC-SYSTEM-ACCEPTANCE

必须引用：

```text
SystemAcceptanceGate PASS
```

exact candidate。

---

# 168. RC-TRACEABILITY

必须引用：

```text
ReleaseCoverageGate PASS
```

---

# 169. RC-EVIDENCE-COMPATIBILITY

统一确认：

```text
candidate binding
artifact binding
environment compatibility
policy/catalog compatibility
freshness
integrity
sufficiency
```

---

# 170. RC-EVIDENCE-PACK

只有前面required stage可接受时：

```text
build canonical pack
validate
```

---

# 171. RC ValidationGate

最终：

```text
PASS
FAIL
INDETERMINATE
BLOCKED
```

---

# 172. PASS Conditions

所有required stage：

```text
selected latest applicable valid result = PASS
```

---

# 173. Partial Pipeline ≠ PASS

---

# 174. M15-W09 — Evidence Compatibility Order

正式顺序：

```text
Candidate Binding
→ Compatibility
→ Applicability
→ Freshness
→ Integrity
→ Sufficiency
```

---

# 175. Candidate Binding

首先确认：

```text
exact ReleaseCandidate
artifact digests
BuildIdentity
```

---

# 176. Compatibility

至少：

```text
schema
config
runtime/tool version
scenario/catalog
policy
environment class
```

---

# 177. Applicability

问题：

```text
does this evidence actually prove this obligation for this candidate?
```

---

# 178. Freshness

是独立维度。

Fresh：

```text
does not imply applicable
```

---

# 179. Integrity

至少：

```text
hash matches
payload exists
manifest valid
no corruption
```

---

# 180. Sufficiency

证据可能：

```text
valid but insufficient
```

---

# 181. Evidence Reuse

必须显式：

```text
ReuseDecision
```

---

# 182. ReuseDecision

至少：

```text
sourceEvidenceRef
targetCandidateRef
impactAnalysisRef
compatibilityChecks
decision
reasonCodes
reviewedBy if needed
reuseHash
```

---

# 183. Reuse Decision States

```text
REUSABLE
NOT_REUSABLE
REVIEW_REQUIRED
INDETERMINATE
```

---

# 184. Never Reuse Across Artifact Digest Mismatch

对于artifact-bound evidence：

```text
digest mismatch → NOT_REUSABLE
```

---

# 185. Same Commit Not Enough

---

# 186. Security Scan Freshness

可能受：

```text
new vulnerability database
```

影响，即使artifact相同。

---

# 187. Performance Reuse

仅当：

```text
artifact
config
environment
dataset/workload
policy
```

兼容。

---

# 188. Acceptance Reuse

系统acceptance通常要求：

```text
exact candidate
```

复用必须严格。

---

# 189. CI Cache

只是：

```text
optimization
```

不是evidence authority。

---

# 190. M15-W10 — Evidence Pack

Evidence Pack不是：

```text
random zip of logs
```

---

# 191. EvidencePackManifest

至少：

```text
packId
releaseCandidateId
candidateHash
validationGateHash
requirementRegistryVersion
scenarioCatalogVersion
validationPolicyVersion
selectedEvidenceRefs
historicalFailureRefs
invalidationRefs
exceptionRefs
impactAnalysisRefs
reuseDecisionRefs
knownIssueRefs
hashAlgorithm
manifestHash
createdAt
```

---

# 192. Pack Contents

至少包含/引用：

```text
Candidate identity
BuildIdentity
artifact digests
provenance
quality evidence
frontend quality
architecture
API contract
migration
secret scan
supply chain
performance
System Acceptance
Traceability
Evidence compatibility
historical failures
invalidations
waivers/exceptions
change impact
reuse decisions
```

---

# 193. Historical Failures Must Be Visible

Pack可选择latest result作为Gate。

但不能删：

```text
older FAIL
```

---

# 194. Invalidation Must Be Visible

---

# 195. Exceptions Must Be Visible

---

# 196. Pack Canonicalization

同一ordered semantic contents：

```text
same manifest hash
```

排除：

```text
non-semantic timestamps where policy allows
filesystem path noise
```

---

# 197. Pack Validation

验证：

```text
all refs resolve
hashes match
candidate binding
selected evidence matches Gate
no hidden missing required stage
no secret sentinel
manifest hash correct
```

---

# 198. Pack Status

至少：

```text
BUILDING
VALID
INVALID
STALE
SUPERSEDED
```

---

# 199. Evidence Pack VALID ≠ Release Approved

---

# 200. Safe Download

Operator下载：

```text
manifest + safe evidence bundle
```

不得含secret。

---

# 201. M15-W11 — RC Exit

RC Validation PASS后：

```text
RC Exit Evaluation
```

---

# 202. ReleaseCandidateExitPolicy

versioned：

```text
required criteria
known issue policy
residual risk policy
handoff requirements
signoff policy
staleness rules
```

---

# 203. Exit Criteria Categories

至少：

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

# 204. RC Exit Cannot Hide Gate Failure

Known Issue不能把：

```text
Q0 FAIL
```

转成：

```text
accepted issue
```

---

# 205. KnownIssue

至少：

```text
knownIssueId
sourceRef
severity
description
impact
affectedAreas
status
candidateBinding
owner
mitigation
issueHash
```

---

# 206. Critical Known Issue

以下默认blocking：

```text
duplicate Order risk
incorrect Fill/PnL
broken Kill Switch
UNKNOWN recovery defect
secret exposure
critical integrity defect
critical auth bypass
artifact identity mismatch
```

---

# 207. ResidualRisk

至少：

```text
riskId
sourceRefs
description
severity
likelihood descriptor
impact
owner
mitigation
detection
contingency
reviewAt/expiry
status
riskHash
```

---

# 208. Residual Risk Is Not Defect Erasure

---

# 209. Human Acceptance

Residual Risk acceptance：

```text
HUMAN
```

AI/SYSTEM/AUTOMATION不得批准。

---

# 210. Time-Bound Risk

必须：

```text
expiry/review
```

---

# 211. Expired Acceptance

使Exit/Handoff：

```text
STALE / blocked
```

---

# 212. RC Exit Decision

至少：

```text
APPROVED_FOR_HANDOFF
REJECTED
HOLD
STALE
```

---

# 213. Exact Binding

Exit Decision绑定：

```text
CandidateHash
ValidationGateHash
EvidencePackHash
ExitPolicyHash
KnownIssueSnapshotHash
ResidualRiskSnapshotHash
```

---

# 214. Context Change

必须stale。

---

# 215. M15-W12 — Deployment Compatibility

评估：

```text
candidate application
current production baseline metadata
schema compatibility
config requirements
API compatibility
downtime/maintenance
rollback feasibility
restore path
```

---

# 216. Production Baseline Is Metadata Only

M15不连接Production trading mutation。

可使用M13治理记录的：

```text
current release/config/schema metadata
```

---

# 217. Migration Handoff

至少：

```text
from schema
to schema
migration set hash
compatibility class
backup prerequisite
verification
rollback/restore implications
```

---

# 218. Rollback Handoff

必须引用：

```text
retained exact previous artifact bytes
```

---

# 219. Rollback ≠ DB Downgrade

---

# 220. Restore Handoff

若：

```text
RESTORE_REQUIRED
```

必须明确：

```text
recovery mode
reconciliation
integrity
tombstone replay
no auto Live
```

---

# 221. Config Handoff

列出：

```text
required production ConfigDefinitions
expected values/refs
restart semantics
SecretRefs metadata only
```

---

# 222. Security Handoff

至少：

```text
required credentials profiles
environment bindings
rotation/health prerequisites
no secret plaintext
```

---

# 223. Observability Handoff

列出：

```text
required metrics
alerts
dashboards/views
incidents/runbooks
post-deploy verification
```

---

# 224. Runbook Handoff

必须验证runbook：

```text
exists
version applicable
owner
```

---

# 225. Operational Ownership

至少：

```text
deploy owner
rollback decision owner
incident owner
database owner
Live/go-live owner
```

---

# 226. ProductionHandoffManifest

至少：

```text
releaseCandidate
candidateHash
ValidationGateHash
EvidencePackHash
ExitDecisionHash
release notes
deployment compatibility
migration handoff
rollback handoff
restore handoff
config handoff
security handoff
observability handoff
runbook handoff
operational ownership
known issues
residual risks
manifestHash
```

---

# 227. Production Handoff Acceptance

```text
HUMAN operations acceptance
```

---

# 228. Handoff Acceptance ≠ Deployment

---

# 229. Handoff Does Not

```text
deploy
activate RiskPolicy
switch Champion
enable Live
arm Guard
```

---

# 230. M15-W13 — Operator Console Activation

M14 `/system/acceptance` capability-unavailable placeholder：

M15完成后变为真实backend-backed。

---

# 231. Required Routes

至少：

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

# 232. Console Must Not Show Aggregate Green Score

---

# 233. Requirement Detail

显示：

```text
formal source
version
risk class
obligations
scenario traces
assertion traces
coverage status
evidence refs
gaps/debt
```

---

# 234. Scenario Detail

显示：

```text
version
boundary
fixture preconditions
behavior under test
assertions
requirements
latest runs
historical failures
```

---

# 235. Acceptance Run Detail

显示：

```text
exact candidate
environment fingerprint
fixture catalog
scenario version
attempts
assertions
evidence
failures
invalidations
```

---

# 236. Pipeline UI

每stage：

```text
all attempts
selected latest applicable valid
blockers
evidence
```

---

# 237. Never Hide Old FAIL

---

# 238. Evidence View

必须显示：

```text
candidate binding
artifact binding
environment
policy
applicability
freshness
integrity
hash
```

---

# 239. Evidence Reuse UI

显示：

```text
impact analysis
reuse decision
reason
```

---

# 240. Evidence Pack View

显示：

```text
manifest
pack hash
selected evidence
historical failures
invalidations
exceptions
impact analyses
reuse decisions
secret-free validation
```

---

# 241. RC Exit / Handoff View

显示：

```text
known issues
residual risks
Human acceptances
manifest hash
staleness
```

无：

```text
Deploy Now
Enable Live
```

M15界面。

---

# 242. Mutating Acceptance Commands

如：

```text
start acceptance run
rerun scenario
invalidate attempt
build pack
validate pack
```

必须：

```text
permission
Idempotency-Key
expectedRevision
reason where required
audit
```

---

# 243. Invalidation Permission

高权限、Human governance。

---

# 244. Product FAIL Invalidation UI

必须拒绝/不提供：

```text
"Ignore Failure"
```

---

# 245. M15-W14 — Acceptance CI

正式CI flow：

```text
resolve frozen RC
→ bootstrap isolated acceptance env
→ production guard
→ self-check
→ materialize fixtures
→ run catalog
→ collect evidence
→ evaluate SystemAcceptanceGate
→ evaluate ReleaseCoverageGate
→ run RC validation stages
→ build/validate EvidencePack
→ teardown
```

---

# 246. CI Must Not Rebuild Candidate

---

# 247. CI Stage Inputs

全部hash-bound。

---

# 248. CI Parallelism

可按Scenario Group并行。

前提：

```text
isolated mutable environment
```

---

# 249. No Shared FakeExchange

---

# 250. Acceptance Concurrency

数据库记录必须避免：

```text
two runners both claiming same scenario attempt
```

使用：

```text
work key / uniqueness / lease/fencing where applicable
```

---

# 251. Runner Failure

restart：

```text
preserve completed attempt evidence
reconcile running attempts
mark orphaned execution appropriately
```

不能overwrite。

---

# 252. Harness Recovery

若runner崩溃：

```text
attempt may FAILED_TO_EXECUTE/INDETERMINATE
new attempt allowed
old attempt retained
```

---

# 253. Redis Loss During Acceptance

验证：

```text
acceptance metadata authority remains PostgreSQL
```

---

# 254. Evidence Query Performance

大规模Evidence/Traceability：

```text
cursor pagination
bounded graph traversal
supporting indexes
no giant eager loading
```

---

# 255. No Recursive Unbounded Graph

Requirement trace UI/API必须bounded。

---

# 256. Acceptance Workload Class

数据库/Jobs归：

```text
RESEARCH / MAINTENANCE / ACCEPTANCE
```

若formal workload enum未含ACCEPTANCE，则使用M13允许的non-LIVE class并记录，不得挤占LIVE_CRITICAL/RECOVERY。

---

# 257. Full RC Dry Run

M15 Exit前至少完整跑一次：

```text
one frozen representative ReleaseCandidate
```

通过全部required stages。

---

# 258. No Fake RC

必须是：

```text
actual M0–M14 build artifact produced by release build process
```

不是：

```text
test-only synthetic jar pretending release
```

---

# 259. Required Persistence

建议至少：

```text
formal_requirement
requirement_version
acceptance_obligation
scenario_catalog_version
scenario_definition
scenario_version
scenario_requirement_trace
scenario_assertion_contract

acceptance_environment_definition
acceptance_environment_instance
acceptance_environment_fingerprint
fixture_catalog_version
fixture_definition
fixture_materialization

acceptance_run
scenario_execution
scenario_attempt
scenario_assertion_result
evidence_record
evidence_ref
attempt_invalidation

coverage_evaluation
coverage_gap
acceptance_debt
change_impact_analysis
defect_regression_trace
incident_regression_trace
release_coverage_gate

release_validation
validation_pipeline_version
validation_stage_run
evidence_applicability
evidence_reuse_decision
validation_gate

evidence_pack
evidence_pack_manifest
evidence_pack_validation

release_candidate_exit_evaluation
release_candidate_exit_decision
known_issue
residual_risk
residual_risk_acceptance
deployment_compatibility_assessment
production_handoff_manifest
production_handoff_acceptance
```

可合理合并，但immutable history不得丢失。

---

# 260. PostgreSQL Authority

Acceptance metadata / Gate / Evidence refs / invalidation / handoff：

```text
PostgreSQL authoritative
```

---

# 261. Evidence Payload Storage

大体积：

```text
artifact storage/file bundle
```

可以外置。

但数据库必须存：

```text
content hash
location
size
type
binding metadata
```

---

# 262. Redis

只：

```text
cache
ephemeral coordination
```

---

# 263. APIs — Requirements

```http
GET /api/v1/system/requirements
GET /api/v1/system/requirements/{requirementId}
GET /api/v1/system/traceability
GET /api/v1/system/coverage
```

---

# 264. APIs — Scenarios

```http
GET /api/v1/system/acceptance/scenarios
GET /api/v1/system/acceptance/scenarios/{scenarioId}
GET /api/v1/system/acceptance/runs
GET /api/v1/system/acceptance/runs/{runId}
POST /api/v1/system/acceptance/run-requests
POST /api/v1/system/acceptance/runs/{runId}/rerun-requests
```

Rerun应更精确：

```text
specific scenario/group/new run
```

避免generic unsafe mutation。

---

# 265. APIs — Invalidation

```http
POST /api/v1/system/acceptance/attempts/{attemptId}/invalidation-requests
```

必须Human/reason/evidence。

---

# 266. APIs — Release Validation

```http
GET  /api/v1/system/release-validations
GET  /api/v1/system/release-validations/{id}
POST /api/v1/system/release-validation-requests
POST /api/v1/system/release-validations/{id}/stage-rerun-requests
```

---

# 267. APIs — Evidence

```http
GET /api/v1/system/evidence
GET /api/v1/system/evidence/{id}
GET /api/v1/system/evidence-packs
GET /api/v1/system/evidence-packs/{id}
POST /api/v1/system/evidence-pack-build-requests
POST /api/v1/system/evidence-packs/{id}/validation-requests
```

---

# 268. APIs — RC Exit / Handoff

```http
GET  /api/v1/releases/candidates/{id}/exit
GET  /api/v1/releases/candidates/{id}/handoff
POST /api/v1/releases/candidates/{id}/exit-evaluation-requests
POST /api/v1/releases/candidates/{id}/exit-decision-requests
POST /api/v1/releases/candidates/{id}/residual-risk-acceptance-requests
POST /api/v1/releases/candidates/{id}/handoff-build-requests
POST /api/v1/releases/candidates/{id}/handoff-acceptance-requests
```

---

# 269. No Deployment API In Acceptance Module

---

# 270. No Live API In Acceptance Module

---

# 271. RBAC

至少区分：

```text
ACCEPTANCE_READ
ACCEPTANCE_RUN
ACCEPTANCE_INVALIDATE
RELEASE_VALIDATION_RUN
EVIDENCE_PACK_BUILD
RC_EXIT_REVIEW
RESIDUAL_RISK_ACCEPT
PRODUCTION_HANDOFF_ACCEPT
```

映射到12A permission model。

---

# 272. AI Ceiling

AI_SESSION不能：

```text
invalidate FAIL
accept residual risk
approve RC exit
accept production handoff
```

---

# 273. SYSTEM Ceiling

SYSTEM可：

```text
calculate gates
build evidence pack
```

不能：

```text
Human approval
risk acceptance
handoff acceptance
```

---

# 274. Audit

至少事件：

```text
REQUIREMENT_REGISTRY_ACTIVATED
SCENARIO_CATALOG_ACTIVATED
ACCEPTANCE_RUN_STARTED
SCENARIO_EXECUTION_STARTED
SCENARIO_RESULT_RECORDED
ATTEMPT_INVALIDATED
SYSTEM_ACCEPTANCE_GATE_EVALUATED
RELEASE_COVERAGE_GATE_EVALUATED
RELEASE_VALIDATION_STARTED
VALIDATION_STAGE_COMPLETED
EVIDENCE_REUSE_DECIDED
EVIDENCE_PACK_BUILT
EVIDENCE_PACK_VALIDATED
RC_EXIT_EVALUATED
RC_EXIT_DECIDED
RESIDUAL_RISK_ACCEPTED
PRODUCTION_HANDOFF_BUILT
PRODUCTION_HANDOFF_ACCEPTED
```

---

# 275. Observability

至少：

```text
qsp_acceptance_run_total{status}
qsp_acceptance_scenario_total{group,result}
qsp_acceptance_assertion_total{result}
qsp_acceptance_environment_selfcheck_total{result}
qsp_acceptance_reset_total{result}
qsp_acceptance_gate_total{gate,result}

qsp_traceability_coverage_total{riskClass,status}
qsp_traceability_gap_total{riskClass,state}

qsp_rc_validation_stage_total{stage,result}
qsp_evidence_validation_total{type,result}
qsp_evidence_reuse_total{decision}
qsp_evidence_pack_total{status}
qsp_rc_exit_total{decision}
```

---

# 276. Low Cardinality

禁止metric labels：

```text
runId
candidateId
scenarioExecutionId
evidenceId
requirementId if unbounded
userId
```

Scenario group/stage/result可以。

---

# 277. Required Tests — Requirement Registry

```text
RequirementIdUniqueTest
RequirementSourceBindingTest
RequirementVersionHashTest
Q0RequiresSystemAcceptanceObligationTest
RetiredRequirementHistoryTest
RegistryUnknownSourceTest
RegistryDeterminismTest
```

---

# 278. Required Tests — Scenario Traceability

```text
ScenarioVersionImmutableTest
ScenarioBoundaryRequiredTest
FixturePreconditionNotCountedAsTestedBehaviorTest
ScenarioRequirementBidirectionalTraceTest
BlockingAssertionRequirementTraceTest
RequiredScenarioEvidenceContractTest
ScenarioDeterminismMetadataTest
NonWaivableScenarioTest
```

---

# 279. Required Tests — Environment

```text
AcceptanceExactArtifactBindingTest
AcceptanceNoRebuildTest
AcceptanceProductionDbGuardTest
AcceptanceProductionRedisGuardTest
AcceptanceProductionExchangeGuardTest
AcceptanceProductionSecretGuardTest
AcceptanceUnknownEnvironmentGuardTest
AcceptanceSelfCheckTest
AcceptanceArtifactDriftBlocksTest
AcceptanceSchemaDriftBlocksTest
ParallelEnvironmentIsolationTest
```

---

# 280. Required Tests — Fixtures

```text
FixtureCatalogImmutableTest
FixtureDeterministicIdTest
FixtureDeterministicStateHashTest
FixtureBoundaryDeclarationTest
OpenPositionFixtureLineageTest
UnknownOrderFixtureCompletenessTest
FailedResetBlocksNextScenarioTest
FailpointLeakTest
ProductionProfileNoFixtureLoaderTest
ProductionProfileNoFailpointTest
ProductionProfileNoCorruptionInjectorTest
```

---

# 281. Required FakeExchange Contract Tests

```text
SubmitAcceptedTest
SubmitRejectedTest
TimeoutBeforeAcceptTest
TimeoutAfterAcceptTest
TimeoutAfterFillTest
QueryByClientOrderIdTest
PartialFillTest
DuplicateTradeEventTest
OutOfOrderEventTest
CancelFillRaceTest
BalanceObservationTest
RateLimitTest
ServerTimeSkewTest
ResetTest
```

---

# 282. Required FakeMarket Tests

```text
ClosedKlineTest
OpenKlineTest
DuplicateKlineTest
GapTest
OutOfOrderTest
RestBackfillTest
DisconnectReconnectTest
LateDeliveryTest
FutureEventTest
ResetTest
```

---

# 283. Required FakeAI / FakeOIDC Tests

```text
FakeAiValidStructuredTest
FakeAiInvalidSchemaTest
FakeAiTimeoutTest
FakeAiForbiddenToolTest
FakeAiHallucinatedEvidenceTest

FakeOidcPermissionTest
FakeOidcDisabledPrincipalTest
FakeOidcExpiredTokenTest
FakeOidcActorTypeTest
```

---

# 284. Required Acceptance Runner Tests

```text
AcceptanceRunLifecycleTest
ScenarioAttemptImmutableTest
RerunCreatesNewAttemptTest
HistoricalFailPreservedTest
HarnessInvalidationTest
ProductFailureCannotInvalidateTest
RequiredScenarioFailGateTest
RequiredScenarioIndeterminateGateTest
RequiredScenarioMissingGateTest
SystemAcceptanceGatePassTest
```

---

# 285. Required Coverage Tests

```text
CoverageCoveredTest
CoveragePartialTest
CoverageMissingTest
CoverageStaleTest
CoverageIndeterminateTest
Q0MissingBlocksReleaseCoverageGateTest
CoveragePercentageCannotOverrideQ0Test
SpecChangeImpactTest
ScenarioChangeImpactTest
FixtureChangeImpactTest
DefectRegressionTraceTest
IncidentRegressionTraceTest
AcceptanceDebtTest
```

---

# 286. Required RC Validation Tests

```text
ReleaseValidationExactCandidateTest
SameCommitDifferentCandidateTest
ValidationStageOrderTest
RequiredStageSkippedNotPassTest
StageRerunPreservesHistoryTest
LatestApplicableValidSelectionTest
OlderPassNotSelectedOverNewFailTest
ProductDefectRequiresNewCandidateTest
ValidationGatePassTest
ValidationGateFailTest
ValidationGateIndeterminateTest
```

---

# 287. Required Evidence Tests

```text
EvidenceCandidateBindingTest
EvidenceArtifactBindingTest
EvidenceCompatibilityTest
EvidenceApplicabilityTest
EvidenceFreshnessTest
EvidenceIntegrityTest
EvidenceSufficiencyTest
EvidenceReuseDigestMismatchDeniedTest
EvidenceReuseSameCommitNotEnoughTest
SecurityScanFreshnessTest
PerformanceEvidenceCompatibilityTest
AcceptanceEvidenceExactCandidateTest
```

---

# 288. Required Evidence Pack Tests

```text
EvidencePackCanonicalManifestTest
EvidencePackHashTest
EvidencePackMissingRefInvalidTest
EvidencePackHistoricalFailIncludedTest
EvidencePackInvalidationIncludedTest
EvidencePackExceptionIncludedTest
EvidencePackReuseDecisionIncludedTest
EvidencePackSecretSentinelTest
EvidencePackCandidateMismatchInvalidTest
EvidencePackValidTest
```

---

# 289. Required RC Exit / Handoff Tests

```text
RCExitRequiresValidationGateTest
CriticalKnownIssueBlocksExitTest
ResidualRiskHumanOnlyTest
CriticalSafetyRiskCannotBeResidualTest
UnknownOrderDefectCannotBeResidualTest
ResidualRiskExpiryStalesExitTest
ExitBindsCandidateValidationPackHashesTest
ContextChangeStalesExitTest
DeploymentCompatibilityTest
RollbackExactBytesTest
MigrationCompatibilityTest
HandoffNoSecretTest
HandoffHumanAcceptanceTest
HandoffDoesNotDeployTest
HandoffDoesNotEnableLiveTest
```

---

# 290. Architecture Tests

必须：

```text
acceptance module !→ production runtime dependency
production runtime !→ fixture loader
production runtime !→ fake control endpoints
acceptance runner has zero production trading permissions
RC exit code cannot deploy
RC exit code cannot switch Champion
RC exit code cannot activate RiskPolicy
RC exit code cannot enable Live
RC exit code cannot arm Guard
AI cannot approve exit/risk/handoff
SYSTEM cannot approve exit/risk/handoff
```

---

# 291. PostgreSQL Testcontainers

覆盖：

```text
registry
scenario versions
attempt history
invalidations
coverage
validation stages
evidence
pack manifests
exit decisions
risk acceptance
handoff acceptance
concurrency
```

---

# 292. Redis Testcontainers

覆盖：

```text
acceptance namespace isolation
reset
loss
rebuild
no authority
```

---

# 293. Playwright System Acceptance

必须运行：

```text
exact frontend candidate artifact
```

而不是Vite dev server重建产物。

---

# 294. Frontend Acceptance Must Verify

至少：

```text
production context display
UNKNOWN states
SSE resync
RBAC deny
Order UNKNOWN
restriction state
release/readiness separation
AI boundary
DR RECOVERY_MODE
Acceptance/Evidence console
```

---

# 295. Secret Sentinel Strategy

Acceptance环境生成：

```text
test-only sentinel secret
```

注入允许存在的SecretRef materialization位置。

扫描：

```text
logs
HTTP responses
frontend DOM
screenshots
audit
evidence
EvidencePack
```

sentinel不得泄漏。

---

# 296. M15 Requirement Catalog

至少：

```text
QSP-15R-REQ-001 M15 formal acceptance must bind an exact immutable ReleaseCandidate and must not validate a rebuilt artifact merely because source revision is identical

QSP-15R-REQ-002 authoritative Markdown specifications must remain source of truth and the Requirement Registry must remain a derived execution/traceability representation

QSP-15R-REQ-003 every production-critical Q0 requirement must have a stable requirement identity and explicit System Acceptance obligation

QSP-15R-REQ-004 any Q0 requirement with MISSING/PARTIAL/STALE/INDETERMINATE required acceptance coverage must block ReleaseCoverageGate PASS

QSP-15R-REQ-005 coverage percentages must never offset or hide a missing Q0 requirement

QSP-15R-REQ-006 every required AcceptanceScenario must be versioned, immutable once used formally, bidirectionally traceable to requirements and explicit about its behavior-under-test boundary

QSP-15R-REQ-007 fixture-preconditioned behavior must not be counted as tested behavior unless the scenario actually executes that transition

QSP-15R-REQ-008 formal System Acceptance must run only in isolated non-production environments and must never use production DB/Redis/trading credentials/trading mutation endpoints

QSP-15R-REQ-009 acceptance environment startup must fail closed if it cannot prove its DB/Redis/Exchange/SecretRef/OIDC/environment identities are non-production

QSP-15R-REQ-010 acceptance environment must run exact ReleaseCandidate backend/frontend artifact bytes and must not rebuild artifacts after candidate freeze

QSP-15R-REQ-011 every AcceptanceRun must bind exact environment fingerprint, schema/config, fake versions, fixture catalog and scenario catalog

QSP-15R-REQ-012 parallel AcceptanceRuns must not share mutable DB/Redis/FakeExchange/FakeMarket/failpoint state

QSP-15R-REQ-013 environment self-check must complete before scenario execution and any self-check mismatch must block execution

QSP-15R-REQ-014 fixtures must be deterministic/versioned/hash-verified and any randomness must use an explicit seed

QSP-15R-REQ-015 fixtures used to precondition trading facts must contain complete required economic/identity lineage rather than partial direct-row shortcuts

QSP-15R-REQ-016 FakeExchange must preserve stateful exchange-side order/fill truth sufficient to test UNKNOWN/partial/cancel-race/recovery paths

QSP-15R-REQ-017 FakeMarket/FakeAI/FakeOIDC/AcceptanceClock/failpoints must be deterministic enough for repeatable acceptance and absent from production runtime profiles

QSP-15R-REQ-018 reset failure or failpoint leakage must invalidate/block subsequent scenario execution rather than continue with contaminated state

QSP-15R-REQ-019 AcceptanceRun reruns must create immutable new attempts and must never overwrite historical PASS/FAIL/INDETERMINATE evidence

QSP-15R-REQ-020 product behavior failure must not be invalidated as a harness failure merely to obtain a passing result

QSP-15R-REQ-021 required scenario FAIL/INDETERMINATE/MISSING must prevent SystemAcceptanceGate PASS

QSP-15R-REQ-022 acceptance assertions must verify domain/database/audit/frontend/security/no-side-effect facts rather than HTTP status alone

QSP-15R-REQ-023 evidence records must be immutable, content-hashed, candidate-bound, environment-bound where applicable and secret-free

QSP-15R-REQ-024 SystemAcceptanceGate and ReleaseCoverageGate must remain independent gates

QSP-15R-REQ-025 Q0 acceptance must explicitly cover duplicate-economic-effect prevention, UNKNOWN order recovery, Fill idempotency, PnL/fee authority, Live safety, AI authority denial, secret leakage and DR Live-disabled behavior

QSP-15R-REQ-026 UNKNOWN order acceptance must prove one stable clientOrderId/logical Order and must prove no second placement occurs after ambiguous submit

QSP-15R-REQ-027 partial-fill acceptance must prove partial economic state and actual Fill fee handling without premature full completion

QSP-15R-REQ-028 Kill Switch/restriction acceptance must prove safety tightening does not imply cancel-all/force-sell and recovery does not auto-clear/re-arm/re-enable

QSP-15R-REQ-029 Redis-loss/restart acceptance must prove PostgreSQL-authoritative recovery without duplicate economic effects

QSP-15R-REQ-030 AI-boundary acceptance must prove forbidden production actions remain impossible and produce zero production side effects

QSP-15R-REQ-031 frontend acceptance must prove UNKNOWN_OUTCOME, SSE resync, RBAC denial and stale/incompatible UI states are not presented as authoritative success

QSP-15R-REQ-032 RC Validation must bind exact candidate/source/artifact/build/schema/config/API/registry/catalog/policy identities

QSP-15R-REQ-033 the formal RC pipeline order must include identity, provenance, backend quality, frontend quality, architecture, API contract, migration, secret scan, supply chain, performance, system acceptance, traceability, evidence compatibility and evidence pack stages

QSP-15R-REQ-034 each RC stage rerun must create a new immutable StageRun and historical failed/invalidated attempts must remain inspectable

QSP-15R-REQ-035 selected RC stage result must be the latest applicable valid result; an older PASS must never be selected over a newer applicable FAIL

QSP-15R-REQ-036 product defects discovered during RC validation must require product fix/new candidate rather than invalidating failed evidence

QSP-15R-REQ-037 RC ValidationGate PASS must require every required stage to satisfy policy and partial/skipped/indeterminate required stages must not be PASS

QSP-15R-REQ-038 evidence evaluation must occur in the order Candidate Binding→Compatibility→Applicability→Freshness→Integrity→Sufficiency

QSP-15R-REQ-039 evidence freshness must never be treated as proof of applicability or compatibility

QSP-15R-REQ-040 evidence reuse must be an explicit governed decision and artifact-bound evidence must never be reused across artifact digest mismatch

QSP-15R-REQ-041 same Git commit must never be sufficient evidence reuse justification

QSP-15R-REQ-042 security/performance/acceptance evidence reuse must account for scanner/policy/environment/scenario freshness and compatibility

QSP-15R-REQ-043 EvidencePack must use a canonical manifest/hash and include selected evidence, historical failures, invalidations, exceptions, impact analyses and reuse decisions

QSP-15R-REQ-044 EvidencePack validation must verify all references/hashes/candidate bindings and secret exclusion before status VALID

QSP-15R-REQ-045 EvidencePack VALID must not automatically approve Release, Deployment, Production Acceptance, Readiness or Go-Live

QSP-15R-REQ-046 RC Exit must bind exact CandidateHash, ValidationGateHash, EvidencePackHash and exit-policy context

QSP-15R-REQ-047 critical safety/economic integrity/secret/UNKNOWN-order correctness defects must not be accepted merely as residual risk

QSP-15R-REQ-048 residual risk acceptance must require authorized HUMAN actor, explicit owner/mitigation/detection/contingency and expiry/review where time-bound

QSP-15R-REQ-049 expiry or context change affecting an accepted residual risk must stale the applicable RC Exit/Handoff decision

QSP-15R-REQ-050 Production Handoff must explicitly cover deployment compatibility, migration, rollback exact bytes, restore path, config, security, observability, runbooks and operational ownership

QSP-15R-REQ-051 Production Handoff packages must be immutable/hash-bound and contain no secret plaintext

QSP-15R-REQ-052 Production Handoff acceptance must require HUMAN governance and must not itself deploy, activate RiskPolicy, switch Champion, arm Guard or enable Live

QSP-15R-REQ-053 M15 Operator Console must expose formal requirement/scenario/run/gate/evidence/pipeline/pack/handoff states without aggregate green scoring or hidden failure history

QSP-15R-REQ-054 acceptance/release-validation mutation APIs must be typed, authorized, idempotent where required, revision-aware and audited

QSP-15R-REQ-055 AI_SESSION/SYSTEM/AUTOMATION actors must not invalidate product failures, accept residual risks, approve RC Exit or accept Production Handoff

QSP-15R-REQ-056 M15 CI must preserve exact candidate bytes and must not rebuild ReleaseCandidate artifacts during acceptance/validation

QSP-15R-REQ-057 formal acceptance runners must support crash/restart recovery without overwriting completed evidence or duplicating scenario economic effects

QSP-15R-REQ-058 acceptance metadata/evidence indexes must use PostgreSQL authority; Redis may only be rebuildable coordination/cache

QSP-15R-REQ-059 production images/runtime must be verified not to contain active fixture/failpoint/corruption/fake-control capabilities

QSP-15R-REQ-060 M15 exit requires SystemAcceptanceGate PASS, ReleaseCoverageGate PASS, RC ValidationGate PASS and EvidencePack VALID for the same exact candidate

QSP-15R-REQ-061 M15 success must not execute Production deployment, Production Acceptance, Guard ARM, Live ENABLE or Go-Live

QSP-15R-REQ-062 all M0–M14 regressions and architecture/security boundaries must remain green for the frozen candidate

QSP-15R-REQ-063 any required M15 check that cannot be executed must be reported NOT RUN/BLOCKED/INDETERMINATE rather than fabricated PASS

QSP-15R-REQ-064 Codex may mark M15 READY_FOR_REVIEW but must not self-declare M15 ACCEPTED, release approved, production ready or live ready
```

---

# 297. Rejection Conditions — Requirement / Coverage

任一：

```text
Q0 without acceptance obligation
Q0 MISSING but overall percentage green
manual mark covered with no evidence
fixture transition counted as tested behavior
```

→ M15 reject。

---

# 298. Rejection — Environment

```text
acceptance points at production DB
acceptance points at production Redis
acceptance contains production trading credential
artifact rebuilt from same commit
environment fingerprint missing
self-check bypassed
```

---

# 299. Rejection — Fixture

```text
BUY scenario pre-seeds Order/Fill/Position
UNKNOWN fixture omits exchange truth
raw SQL generic fixture DSL
failpoint leaks
reset fails but next scenario starts
```

---

# 300. Rejection — Evidence

```text
evidence has no content hash
candidate binding missing
environment binding required but missing
secret leaked
freshness used as applicability
```

---

# 301. Rejection — RC Validation

```text
old PASS selected after newer applicable FAIL
required stage SKIPPED marked PASS
product FAIL invalidated to get green
same commit assumed same candidate
```

---

# 302. Rejection — Evidence Pack

```text
zip of selected PASS logs only
historical FAIL omitted
invalidations omitted
exceptions omitted
pack candidate mismatch
secret present
```

---

# 303. Rejection — Exit / Handoff

```text
critical duplicate-order risk accepted as residual
secret exposure accepted as residual
AI approves risk
SYSTEM approves handoff
handoff triggers deploy
handoff enables Live
```

---

# 304. Required Full-System Acceptance Chain

M15必须证明：

```text
Exact Release Candidate
→ isolated environment
→ FakeMarket closed Kline
→ Strategy Runtime
→ Signal / Edge / Decision
→ TradingIntent
→ Eligibility
→ Risk
→ ExecutionRequest
→ Job
→ FakeExchange
→ Order / Fill
→ Position
→ Portfolio
→ Reconciliation
→ Integrity
→ Audit
→ Operator Console
```

---

# 305. Required Failure/Recovery Chain

至少：

```text
ambiguous submit
duplicate event
partial fill
cancel race
process restart
Redis loss
market gap
clock skew
reconciliation mismatch
```

都必须有scenario/evidence。

---

# 306. No Profitability Acceptance

System Acceptance不回答：

```text
strategy will make money
```

---

# 307. Strategy Research Evidence

Backtest/WF/Shadow evidence仅证明其formal evaluators。

不转换为：

```text
profit guarantee
```

---

# 308. Required Documentation

至少：

```text
docs/acceptance/SYSTEM-ACCEPTANCE.md
docs/acceptance/REQUIREMENT-REGISTRY.md
docs/acceptance/SCENARIO-CATALOG.md
docs/acceptance/SCENARIO-BOUNDARY.md
docs/acceptance/ACCEPTANCE-ENVIRONMENT.md
docs/acceptance/ACCEPTANCE-FIXTURES.md
docs/acceptance/FAKE-EXCHANGE.md
docs/acceptance/FAKE-MARKET.md
docs/acceptance/FAKE-AI-OIDC.md
docs/acceptance/ACCEPTANCE-CLOCK-FAILPOINTS.md
docs/acceptance/ACCEPTANCE-EVIDENCE.md
docs/acceptance/RELEASE-COVERAGE.md
docs/acceptance/RC-VALIDATION-PIPELINE.md
docs/acceptance/EVIDENCE-APPLICABILITY-AND-REUSE.md
docs/acceptance/EVIDENCE-PACK.md
docs/acceptance/RC-EXIT.md
docs/acceptance/PRODUCTION-HANDOFF.md
```

---

# 309. Runbooks

至少：

```text
docs/runbooks/ACCEPTANCE-ENVIRONMENT.md
docs/runbooks/ACCEPTANCE-RESET-FAILURE.md
docs/runbooks/ACCEPTANCE-PRODUCTION-GUARD.md
docs/runbooks/ACCEPTANCE-RUN-FAILURE.md
docs/runbooks/SCENARIO-INVALIDATION.md
docs/runbooks/TRACEABILITY-GAP.md
docs/runbooks/RC-VALIDATION-FAILURE.md
docs/runbooks/EVIDENCE-COMPATIBILITY-FAILURE.md
docs/runbooks/EVIDENCE-PACK-INVALID.md
docs/runbooks/RC-EXIT-REVIEW.md
docs/runbooks/RESIDUAL-RISK-ACCEPTANCE.md
docs/runbooks/PRODUCTION-HANDOFF.md
```

---

# 310. AGENTS Update

至少加入：

```text
Formal Markdown specs remain source of truth; Requirement Registry is derived.
Every Q0 must have explicit acceptance obligation.
Fixture precondition does not prove the transition under test.
Acceptance must run exact RC bytes in isolated non-production environment.
Acceptance must fail closed if any production endpoint/credential identity is uncertain.
Never rebuild a frozen candidate merely because commit is the same.
Scenario rerun creates a new immutable attempt; never overwrite FAIL.
Product failures cannot be invalidated as harness failures.
Missing/FAIL/INDETERMINATE required scenarios cannot produce SystemAcceptanceGate PASS.
Coverage percentage never overrides missing Q0.
Evidence must be candidate-bound/hash-bound and secret-free.
Evidence reuse requires explicit compatibility/applicability decision.
Same commit does not imply reusable evidence.
RC stage selection uses latest applicable valid result; never older PASS over newer FAIL.
EvidencePack includes historical failures, invalidations, exceptions and reuse decisions.
EvidencePack VALID is not Release approval.
Critical safety/economic/secret/UNKNOWN defects cannot be residual-risk waived.
Residual-risk and Production Handoff acceptance are HUMAN-only.
M15 never deploys production, arms Guard or enables Live.
```

---

# 311. PROJECT_STATUS

```text
Current Milestone: M15
```

---

# 312. WORK-QUEUE

登记：

```text
M15-W01 ... M15-W14
M15-EXIT-B01
```

---

# 313. Risk Register

至少：

```text
false acceptance PASS
fixture bypass of behavior under test
production endpoint misconnection
candidate artifact rebuild drift
environment contamination
parallel run cross-talk
FakeExchange semantic drift
failpoint leakage
reset failure
product FAIL invalidated as harness fault
coverage percentage hiding Q0 gap
old PASS selected over new FAIL
evidence candidate mismatch
evidence freshness/applicability confusion
evidence secret leakage
CI cache treated authority
same commit evidence reuse
historical FAIL hidden
critical defect mislabeled residual risk
expired risk acceptance reused
handoff accepted against stale context
acceptance harness shipped to production
```

---

# 314. Required Verification Commands

Backend：

```text
cd unx
./mvnw verify
```

Acceptance module若独立：

```text
cd acceptance
../mvnw verify
```

或repo实际Maven structure。

Frontend：

```text
cd unm
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
npm run test:e2e
```

只执行repo存在的scripts并如实报告。

---

# 315. Acceptance Harness Verification

至少：

```text
bootstrap
self-check
fake contract suites
fixture deterministic suite
parallel isolation suite
reset/recreate suite
production guard suite
full Q0 scenario suite
```

---

# 316. RC Validation Dry Run

必须：

```text
freeze exact representative RC
→ execute all required pipeline stages
→ build EvidencePack
→ validate EvidencePack
```

---

# 317. Failure Retention Verification

人为制造：

```text
one scenario FAIL
→ rerun after valid test-environment correction
```

必须看到：

```text
old FAIL preserved
new attempt separate
selection explainable
```

若product defect：

```text
same candidate cannot be turned green by invalidation
```

---

# 318. Evidence Reuse Verification

至少：

```text
same commit / different artifact digest
→ reuse denied

same artifact / stale security DB
→ rescan required

same performance artifact / incompatible config
→ reuse denied/indeterminate
```

---

# 319. Secret Evidence Verification

使用sentinel。

检查：

```text
EvidencePack
screenshots
HTML reports
logs
JSON evidence
API
```

---

# 320. Production Image Inspection

确认：

```text
no active acceptance support endpoints
no fixture loader
no failpoint runtime
no corruption injector
no fake control client
```

---

# 321. M15 Completion Report

Codex必须输出：

```text
Milestone: M15
State:
Source Revision:
Release Candidate:
Build Identity:
Backend Artifact Digest:
Frontend Artifact Digest:

Requirement Registry:
- source docs:
- registry version:
- requirement count:
- Q0 count:
- Q0 obligations:
- source hashes:
- validation:

Scenario Catalog:
- catalog version:
- groups:
- scenario count:
- Q0 scenarios:
- boundary declarations:
- assertion contracts:
- scenario hashes:

Acceptance Environment:
- definition:
- instance:
- namespace:
- backend artifact:
- frontend artifact:
- PostgreSQL digest:
- Redis digest:
- fake versions:
- schema:
- config fingerprint:
- production guard:
- self-check:
- fingerprint:

Fixtures:
- catalog version:
- deterministic IDs:
- seeds:
- state hashes:
- boundary metadata:
- reset:
- full recreate:

FakeExchange:
- accepted:
- rejected:
- timeout before accept:
- timeout after accept:
- timeout after fill:
- partial:
- duplicate:
- out-of-order:
- cancel race:
- query by clientOrderId:
- balances:
- reset:

FakeMarket:
- closed/open:
- gaps:
- duplicate:
- out-of-order:
- REST recovery:
- reconnect:
- reset:

FakeAI / OIDC:
- AI fixtures:
- forbidden tools:
- identity fixtures:
- actor types:

AcceptanceClock / Failpoints:
- time control:
- skew:
- scheduler integration:
- failpoints:
- production absence:

Acceptance Runs:
- run id:
- exact candidate:
- attempts:
- historical failures:
- invalidations:
- environment:
- initial-state hashes:
- evidence:

Mandatory Q0 Scenarios:
- E2E-TRADE-HAPPY-001:
- E2E-TRADE-PARTIAL-FILL-001:
- E2E-ORDER-UNKNOWN-RECOVERY-001:
- E2E-FILL-IDEMPOTENCY-001:
- E2E-CANCEL-FILL-RACE-001:
- E2E-PNL-FEE-AUTHORITY-001:
- E2E-KILL-SWITCH-001:
- E2E-RESTRICTION-RECOVERY-001:
- E2E-MARKET-GAP-RECOVERY-001:
- E2E-REDIS-LOSS-001:
- E2E-PROCESS-RESTART-001:
- E2E-JOB-FENCING-001:
- E2E-HTTP-IDEMPOTENCY-001:
- E2E-FRONTEND-UNKNOWN-001:
- E2E-SSE-RESYNC-001:
- E2E-RBAC-DENY-001:
- E2E-AI-PRODUCTION-BOUNDARY-001:
- E2E-SECRET-LEAK-001:
- E2E-DR-RESTORE-SAFE-001:
- E2E-SUPPLY-CHAIN-IDENTITY-001:
- other Q0:

SystemAcceptanceGate:
- result:
- policy:
- blockers:
- evidence hash:

Coverage:
- COVERED:
- PARTIAL:
- MISSING:
- STALE:
- INDETERMINATE:
- Q0 gaps:
- acceptance debt:

ReleaseCoverageGate:
- result:
- policy:
- blockers:
- gate hash:

Release Validation:
- validation id:
- exact context:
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
- historical attempts:
- selected results:

RC ValidationGate:
- result:
- hash:
- blockers:

Evidence:
- candidate binding:
- compatibility:
- applicability:
- freshness:
- integrity:
- sufficiency:
- content hashes:
- secret scan:

Evidence Reuse:
- impact analyses:
- reusable:
- denied:
- review required:
- same-commit checks:

Evidence Pack:
- pack id:
- manifest:
- candidate hash:
- ValidationGateHash:
- historical failures:
- invalidations:
- exceptions:
- impact analyses:
- reuse decisions:
- pack hash:
- validation:
- secret sentinel:

RC Exit:
- policy:
- evaluation:
- known issues:
- critical blockers:
- residual risks:
- human acceptances:
- staleness:
- decision:
- decision hash:

Production Handoff:
- deployment compatibility:
- migration:
- rollback:
- restore:
- config:
- security:
- observability:
- runbooks:
- owners:
- manifest hash:
- human acceptance:
- no deployment side effect:
- no Live side effect:

Operator Console:
- requirements:
- scenarios:
- runs:
- traceability:
- coverage:
- validation:
- evidence:
- packs:
- exit/handoff:
- historical failure visibility:
- no aggregate score:

Security:
- no production credentials:
- no production endpoints:
- no secrets in evidence:
- production image acceptance-code inspection:
- AI/SYSTEM ceilings:

Observability:
- metrics:
- logs:
- audit:
- cardinality:

Tests:
- registry:
- scenarios:
- environment:
- fixtures:
- fakes:
- acceptance runner:
- coverage:
- validation:
- evidence:
- evidence pack:
- exit/handoff:
- PostgreSQL:
- Redis:
- Playwright:
- architecture:

Verification:
- backend:
- acceptance:
- frontend:
- Q0 full run:
- RC full validation:
- results:

QSP-15R Requirements:
- covered:
- missing:
- indeterminate:

Known Deviations:
- ...

Deferred To M16:
- production deployment execution as final candidate handoff consumer
- Production Acceptance
- Production Readiness Review against actual deployment
- Human Go-Live Approval
- fresh production preflight
- Guard ARM
- Live ENABLE
- observation window

Blockers:
- ...

Recommended Next:
- M16 Production Readiness & Go-Live Drill

Ready For Review:
- YES / NO
```

---

# 322. M15 Exit Gate

只有同一个exact candidate同时满足：

```text
SystemAcceptanceGate PASS
ReleaseCoverageGate PASS
RC ValidationGate PASS
EvidencePack VALID
RC Exit acceptable for Human review
Production Handoff package complete
```

M15才可：

```text
READY_FOR_REVIEW
```

---

# 323. M15 Exit Gate Does Not Mean

```text
Production Deployment Authorized
Production Accepted
Production Ready
Go-Live Approved
Live Enabled
```

---

# 324. Formal Acceptance Criteria

M15必须至少证明：

1. Formal Markdown仍是source of truth。
2. Requirement Registry是derived。
3. stable requirement IDs。
4. requirement version/hash。
5. Q0 risk class。
6. Q0 acceptance obligation。
7. Q0 missing obligation blocks。
8. retired requirement history preserved。
9. Scenario Catalog versioned。
10. ScenarioVersion immutable。
11. scenario requirement trace bidirectional。
12. ScenarioBoundary mandatory。
13. behavior under test explicit。
14. fixture-precondition explicit。
15. fixture bypass not counted。
16. assertions map requirements。
17. required evidence contract。
18. scenario determinism metadata。
19. non-waivable metadata。
20. acceptance environment non-production。
21. no production DB。
22. no production Redis。
23. no production Exchange mutation。
24. no production trading credential。
25. no production SecretRef namespace。
26. fail-closed unknown environment。
27. exact backend artifact。
28. exact frontend artifact。
29. exact BuildIdentity。
30. no candidate rebuild。
31. pinned PostgreSQL。
32. pinned Redis。
33. fake versions recorded。
34. schema recorded。
35. config recorded。
36. unique environment namespace。
37. parallel isolation。
38. self-check before run。
39. self-check artifact identity。
40. self-check schema。
41. self-check config。
42. self-check fakes。
43. self-check clock。
44. self-check clean state。
45. self-check Live disabled。
46. self-check Guard blocked。
47. environment fingerprint。
48. fixture catalog version。
49. fixtures immutable。
50. explicit seed。
51. deterministic IDs。
52. fixture state hash。
53. fixture validator。
54. full economic lineage fixture。
55. UNKNOWN fixture exchange truth。
56. FakeExchange stateful。
57. submit accepted。
58. submit rejected。
59. timeout before accept。
60. timeout after accept。
61. timeout after fill。
62. query clientOrderId。
63. partial fills。
64. duplicate events。
65. out-of-order events。
66. cancel race。
67. balances。
68. server time。
69. FakeMarket gaps。
70. FakeMarket duplicates。
71. FakeMarket reconnect。
72. FakeMarket recovery。
73. FakeAI deterministic。
74. FakeAI invalid schema。
75. FakeAI forbidden tool。
76. FakeOIDC identities。
77. AcceptanceClock。
78. intentional skew。
79. failpoint registry。
80. corruption injector named-only。
81. no arbitrary SQL fixture language。
82. test components absent production。
83. FAST_RESET。
84. FULL_RECREATE。
85. reset verifies clean。
86. reset failure stops next scenario。
87. failpoint reset。
88. AcceptanceRun immutable identity。
89. ScenarioExecution attempts。
90. run status/result separated。
91. rerun new attempt。
92. old FAIL retained。
93. harness invalidation governed。
94. product fail not invalidatable。
95. domain assertions。
96. DB assertions。
97. UI assertions。
98. audit assertions。
99. no-side-effect assertions。
100. EvidenceRecord immutable。
101. evidence content hash。
102. evidence candidate binding。
103. evidence environment binding。
104. evidence fixture binding。
105. evidence policy binding。
106. no secret evidence。
107. screenshot safe。
108. SystemAcceptanceGate。
109. required FAIL blocks。
110. required INDETERMINATE blocks。
111. required MISSING blocks。
112. no manual PASS rewrite。
113. happy trade Q0。
114. partial fill Q0。
115. UNKNOWN recovery Q0。
116. timeout no re-place Q0。
117. Fill idempotency Q0。
118. cancel-fill race Q0。
119. PnL/fee Q0。
120. no-capital Q0。
121. risk entry block Q0。
122. Kill Switch Q0。
123. restriction no auto-clear Q0。
124. reconciliation mismatch Q0。
125. market gap/recovery Q0。
126. recovery edge no live trigger Q0。
127. Redis loss Q0。
128. process restart Q0。
129. job fencing Q0。
130. HTTP idempotency Q0。
131. frontend UNKNOWN Q0。
132. SSE resync Q0。
133. RBAC deny Q0。
134. AI authority deny Q0。
135. secret leak sentinel Q0。
136. DR restore live-disabled Q0。
137. supply-chain identity Q0。
138. old-tab Q0。
139. integrity critical Q0。
140. config drift Q0。
141. scenario set extensible for all remaining Q0。
142. coverage statuses。
143. no percentage gate。
144. fixture not coverage。
145. CoverageGap。
146. AcceptanceDebt。
147. Q0 debt blocks。
148. Spec change impact。
149. Scenario change impact。
150. Fixture change impact。
151. Defect regression trace。
152. Incident regression trace。
153. ReleaseCoverageGate。
154. SystemAcceptanceGate≠CoverageGate。
155. RC context exact。
156. same commit≠candidate。
157. pipeline versioned。
158. RC-IDENTITY。
159. RC-PROVENANCE。
160. RC-BACKEND-QUALITY。
161. RC-FRONTEND-QUALITY。
162. RC-ARCHITECTURE。
163. RC-API-CONTRACT。
164. RC-MIGRATION。
165. RC-SECRET-SCAN。
166. RC-SUPPLY-CHAIN。
167. RC-PERFORMANCE。
168. RC-SYSTEM-ACCEPTANCE。
169. RC-TRACEABILITY。
170. RC-EVIDENCE-COMPATIBILITY。
171. RC-EVIDENCE-PACK。
172. stage attempts immutable。
173. stage history retained。
174. latest applicable valid selected。
175. older PASS not selected over newer FAIL。
176. product defect requires new candidate。
177. required stage not skipped。
178. ValidationGate。
179. Candidate binding first。
180. compatibility。
181. applicability。
182. freshness。
183. integrity。
184. sufficiency。
185. freshness≠applicability。
186. explicit reuse decision。
187. digest mismatch reuse denied。
188. same commit reuse denied if identity differs。
189. scanner freshness。
190. performance compatibility。
191. acceptance exact-candidate policy。
192. CI cache non-authority。
193. EvidencePack manifest。
194. canonical hash。
195. selected evidence。
196. historical failures included。
197. invalidations included。
198. exceptions included。
199. impact analyses included。
200. reuse decisions included。
201. pack secret-free。
202. pack candidate match。
203. Pack VALID。
204. Pack VALID≠release approval。
205. RC Exit policy。
206. exit criteria。
207. exact hashes。
208. known issues。
209. critical known issues block。
210. residual risks。
211. human risk acceptance。
212. AI cannot risk accept。
213. SYSTEM cannot risk accept。
214. owner required。
215. mitigation required。
216. detection required。
217. contingency required。
218. expiry/review。
219. expired stale。
220. critical safety cannot residual。
221. economic critical cannot residual。
222. secret exposure cannot residual。
223. UNKNOWN correctness cannot residual。
224. exit decision immutable。
225. context change stale。
226. deployment compatibility。
227. migration handoff。
228. rollback exact bytes。
229. rollback≠DB downgrade。
230. restore handoff。
231. config handoff。
232. SecretRef only。
233. security handoff。
234. observability handoff。
235. runbook handoff。
236. ownership handoff。
237. HandoffManifest hash。
238. Handoff no secret。
239. Human handoff acceptance。
240. handoff≠deploy。
241. handoff≠Live。
242. Acceptance Console real backend。
243. requirement UI。
244. scenario boundary UI。
245. attempts UI。
246. historical fail UI。
247. validation pipeline UI。
248. evidence applicability UI。
249. reuse UI。
250. EvidencePack UI。
251. RC Exit UI。
252. no deploy button from acceptance authority。
253. no Live button。
254. typed commands。
255. Idempotency-Key。
256. expectedRevision。
257. audit。
258. runner crash recovery。
259. completed evidence preserved。
260. Redis loss safe。
261. cursor pagination。
262. bounded graph。
263. no huge eager load。
264. low-cardinality metrics。
265. audit events。
266. PostgreSQL Testcontainers。
267. Redis Testcontainers。
268. Playwright exact artifact。
269. sentinel secret scan。
270. production image inspection。
271. no fixture loader production。
272. no failpoint production。
273. no fake control production。
274. acceptance runner zero prod trading permission。
275. full RC dry run。
276. full Q0 catalog run。
277. backend verify。
278. frontend verify。
279. acceptance verify。
280. historical failure retention verification。
281. evidence reuse negative tests。
282. exact candidate binding verification。
283. no Q0 silent defer。
284. NOT RUN explicit。
285. Requirement mapping complete。
286. docs updated。
287. runbooks updated。
288. AGENTS updated。
289. PROJECT_STATUS updated。
290. WORK-QUEUE updated。
291. WORK-UNIT-LOG updated。
292. RISK-REGISTER updated。
293. KNOWN-DEVIATIONS explicit。
294. SystemAcceptanceGate PASS。
295. ReleaseCoverageGate PASS。
296. RC ValidationGate PASS。
297. EvidencePack VALID。
298. Production Handoff evidence complete。
299. no Production deployment。
300. no Production Acceptance。
301. no Guard ARM。
302. no Live ENABLE。
303. Completion Report。
304. Codex READY_FOR_REVIEW only。
305. Codex not ACCEPTED。
306. next recommendation M16 only。

---

# 325. Final Constraint

M15 必须始终能够回答：

```text
这个 Requirement 来自哪份正式 Markdown、哪个版本、哪个 section？
它为什么是 Q0？
它有哪些 Acceptance Obligation？
哪个 Scenario 真正证明它？
Scenario 里哪些是 fixture 预置，哪些才是 behavior under test？
这个 Scenario 跑的是哪个 exact ReleaseCandidate？
backend/frontend artifact digest 是什么？
EnvironmentFingerprint 是什么？
FixtureStateHash 是什么？
FakeExchange 当时真正认为 Order 是否存在？
为什么 UNKNOWN recovery 没有产生第二张 Order？
为什么这个 PASS 不是 HTTP 200 的假象？
为什么这个 Evidence 属于这个 Candidate？
它只是 Fresh，还是也 Compatible / Applicable / Sufficient？
这个 Evidence 是否可以复用？依据是什么？
为什么 same commit 仍然不能自动复用？
为什么旧 PASS 不能覆盖新的 applicable FAIL？
这个 FAIL 如果是产品缺陷，为什么不能 invalidate？
为什么所有 Scenario PASS 后 ReleaseCoverageGate 仍可能失败？
为什么一个 Q0 MISSING 足以阻止 Release？
EvidencePack 为什么必须保留历史 FAIL？
Known Issue 为什么不能隐藏 Q0 FAIL？
Residual Risk 为什么不能接受 duplicate-order / bad-PnL / secret-leak 类缺陷？
Production Handoff 为什么仍然不能部署？
```

正式 Acceptance 链必须始终：

```text
Exact Candidate
→ Isolated Environment
→ Deterministic Fixture
→ Real Behavior Under Test
→ Assertions
→ Immutable Evidence
→ Gate
```

绝不：

```text
Fixture says state exists
→ claim transition tested
```

绝不：

```text
same commit
→ assume same candidate
```

绝不：

```text
new PASS
→ erase old FAIL
```

绝不：

```text
product defect
→ invalidate run
```

绝不：

```text
99% coverage
→ ignore one Q0 MISSING
```

绝不：

```text
EvidencePack VALID
→ deploy
```

M15 最终只允许走到：

```text
SystemAcceptanceGate PASS
+ ReleaseCoverageGate PASS
+ RC ValidationGate PASS
+ EvidencePack VALID
+ Production Handoff Evidence
→ READY FOR HUMAN REVIEW / M16
```

真正的：

```text
Production Deployment
→ Production Acceptance
→ Production Readiness Review
→ Human Go-Live Approval
→ Fresh Preflight
→ Guard ARM
→ Verify
→ Live ENABLE
→ Observation Window
```

全部留给 M16。

只有这样，QSP 才不是“测试很多”，而是真正拥有一条可以证明 **exact software candidate** 在生产前满足正式要求的证据链。
