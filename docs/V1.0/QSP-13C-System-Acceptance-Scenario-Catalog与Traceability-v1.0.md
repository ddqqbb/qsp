# QSP-13C System Acceptance Scenario Catalog 与 Traceability v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: System Acceptance Scenario Catalog / Requirement Traceability / Coverage Governance / Regression Mapping  
> **Primary Areas**: `acceptance/`, `docs/acceptance/`, CI acceptance metadata, Release Candidate evidence  
> **Backend**: Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1  
> **Frontend**: Vue 3 / TypeScript / Vite 8 / Playwright  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-03A` ～ `QSP-12P` 全部正式规格
> - `QSP-13A-End-to-End-Integration与System-Acceptance-v1.0.md`
> - `QSP-13B-Acceptance-Environment与Fixture-Orchestration-v1.0.md`

---

# 1. Objective

QSP 到目前已经形成大量正式规格。

如果缺少正式 Traceability，文档数量越多，越容易出现：

```text
规格写了
→ 单元测试可能写了
→ 但没有系统验收场景

系统场景存在
→ 但不知道它在证明哪个正式要求

某个Q0故障被修复
→ 只加了一个局部单元测试
→ 跨模块问题未来再次出现

同一个安全要求
→ 被十个场景重复测试
→ 但另一个Critical requirement完全没人覆盖

Scenario名称看起来很多
→ 但关键边界其实都是Happy Path

Release Candidate全部测试“绿色”
→ 但某个新的正式规格尚未进入Acceptance Catalog

规格版本变化
→ 旧Scenario继续PASS
→ 实际已不再证明新版要求

Fixture预置了关键状态
→ Scenario表面覆盖完整链路
→ 实际把最重要行为绕过去了

场景FAIL
→ 修复后直接重新跑
→ 没有留下Requirement→Defect→Regression的永久关联
```

因此 13C 正式建立：

```text
Formal Requirement
→ Requirement Registry
→ Risk Classification
→ Acceptance Obligation
→ Scenario Catalog
→ Scenario Assertion
→ Evidence Contract
→ Traceability Matrix
→ Coverage Analysis
→ Change Impact Analysis
→ Acceptance Gap
→ Release Gate
```

以及缺陷闭环：

```text
Defect / Incident
→ violated Requirement
→ existing Scenario?
    ├── yes → strengthen assertion / fixture / fault injection
    └── no  → create Regression Scenario
→ rerun
→ Evidence
→ permanent trace
```

核心原则：

> **QSP 的 System Acceptance 不能以“有很多 E2E 测试”为目标；它必须能证明每一个 Production-Critical Requirement 都有明确、版本化、可执行、不可偷换语义的系统验收责任。**

---

# 2. Fundamental Separation

必须永久成立：

```text
Specification
≠ Requirement Registry

Requirement
≠ Scenario

Scenario
≠ Assertion

Assertion
≠ Evidence

Evidence
≠ Acceptance Decision

Scenario Count
≠ Coverage

Code Coverage
≠ Requirement Coverage

Requirement Coverage
≠ Risk Coverage

Happy Path Coverage
≠ Recovery Coverage

Recovery Coverage
≠ Failure Injection Coverage

UI Coverage
≠ Backend Authority Coverage

Unit Test Trace
≠ System Acceptance Trace

Scenario PASS
≠ Requirement Proven Forever

Old Scenario Version
≠ New Requirement Version Coverage

Scenario Name Match
≠ Semantic Coverage

Fixture Contains State
≠ Scenario Tested That State Transition

Manual Checklist
≠ Machine-Verifiable Traceability

Defect Fixed
≠ Regression Coverage Added

Coverage Percentage
≠ Release Safety

Traceability Matrix
≠ Ranking System

Acceptance Gap
≠ Automatic Waiver
```

---

# 3. Core Invariants

必须永久成立：

```text
every production-critical formal requirement
must have stable requirement identity

every Q0 requirement
must declare system acceptance obligation

every required acceptance obligation
must map to at least one active scenario

every active required scenario
must map back to one or more formal requirements

every blocking scenario assertion
must map to the requirement it proves

every required scenario execution
must produce evidence refs

every evidence ref
must identify exact scenario/version/assertion

every scenario
must declare which behavior is under test

every scenario
must declare which behavior is fixture-preconditioned

fixture-preconditioned behavior
must not be counted as scenario-tested behavior

every scenario
must declare risk class

every scenario
must declare acceptance group/category

every scenario
must declare failure semantics

every scenario
must declare required environment capabilities

every scenario
must declare determinism expectations

every scenario
must declare whether it is non-waivable

scenario version changes
must preserve historical interpretability

requirement version changes
must trigger coverage impact analysis

retired requirement
must not silently delete historical traces

retired scenario
must remain resolvable for old acceptance runs

new Q0 requirement
must block release readiness until acceptance obligation is satisfied

missing Q0 trace
must be FAIL or INDETERMINATE, never PASS

manual reviewer
must not mark a machine-verifiable requirement as covered without evidence

AI
must not declare acceptance coverage satisfied

SYSTEM
may calculate coverage
but must not waive missing critical coverage

defect in cross-module behavior
must result in traceability review

production incident revealing a missing acceptance path
must create acceptance debt or regression scenario

coverage analysis
must be deterministic from versioned registry/catalog inputs
```

---

# 4. Scope

本规格定义：

```text
FormalRequirement
RequirementRegistry
RequirementVersion
RequirementRiskClass
RequirementCategory
AcceptanceObligation
AcceptanceObligationType
ScenarioCatalog
ScenarioDefinition
ScenarioVersion
ScenarioGroup
ScenarioRiskClass
ScenarioBoundary
ScenarioCoverageDeclaration
ScenarioAssertionContract
EvidenceContract
RequirementScenarioTrace
AssertionEvidenceTrace
TraceabilityMatrix
CoverageStatus
CoverageGap
CoverageException
ChangeImpactAnalysis
SpecChangeImpact
ScenarioChangeImpact
FixtureChangeImpact
DefectRegressionTrace
IncidentRegressionTrace
AcceptanceDebt
CoverageReport
ReleaseCoverageGate
RBAC
Frontend
Persistence
Runbooks
Tests
Acceptance Criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
automatic natural-language requirement extraction from all Markdown
AI-generated acceptance PASS decisions
requirement ranking/scoring
automatic legal/compliance certification
100% code coverage enforcement
generic ALM/Jira replacement
generic test-management SaaS
automatic scenario synthesis
automatic production failure injection
formal theorem proving
graph database requirement
```

---

# 6. Requirement Registry

正式建立：

```text
RequirementRegistry
```

用于登记所有需要被测试/验收追踪的正式要求。

---

# 7. Formal Requirement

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
├── status
├── ownerArea
├── tags
└── requirementHash
```

---

# 8. Requirement ID

稳定格式建议：

```text
QSP-<doc>-REQ-<NNN>
```

例如：

```text
QSP-05D-REQ-014
QSP-10C-REQ-021
QSP-12M-REQ-008
QSP-12O-REQ-033
```

---

# 9. Requirement ID Is Stable

措辞小改：

```text
same requirementId
new requirementVersion
```

---

# 10. Requirement Semantic Change

如果行为语义实质变化：

```text
new requirementVersion
```

必要时：

```text
new requirementId
```

由 reviewer决定。

---

# 11. Requirement Status

```text
ACTIVE
DEPRECATED
RETIRED
SUPERSEDED
```

---

# 12. SUPERSEDED

必须记录：

```text
supersededByRequirementId
```

---

# 13. No Silent Deletion

旧 requirement仍保留历史 trace。

---

# 14. Requirement Category

建议：

```text
MARKET
STRATEGY
TRADING
PORTFOLIO
PNL
BACKTEST
EXPERIMENT
WALK_FORWARD
SHADOW
PROMOTION
LIVE
RISK
RECONCILIATION
RECOVERY
AI_RESEARCH
SECURITY
IDENTITY
SECRETS
DR
OBSERVABILITY
DEPLOYMENT
DATA_GOVERNANCE
CONFIG
JOBS
API
DATABASE
QUALITY
PERFORMANCE
TIME
SUPPLY_CHAIN
INTEGRITY
READINESS
FRONTEND
```

---

# 15. Requirement Risk Class

沿用：

```text
Q0_CRITICAL
Q1_HIGH
Q2_STANDARD
Q3_INFORMATIONAL
```

---

# 16. Q0_CRITICAL

典型：

```text
duplicate economic effect prevention
UNKNOWN Order handling
capital conservation
Fill fee authority
Kill Switch
no auto re-arm
AI production boundary
artifact digest binding
secret non-leakage
DR Live disabled
```

---

# 17. Q1_HIGH

典型：

```text
recovery completeness
config drift
scheduler fencing
operator critical UI
backup restore
clock health
integrity
```

---

# 18. Q2_STANDARD

正常业务能力与可用性。

---

# 19. Q3_INFORMATIONAL

不要求系统验收，

例如：

```text
documentation-only
developer convenience
non-authoritative display detail
```

---

# 20. Acceptance Obligation

```text
AcceptanceObligation
├── obligationType
├── required
├── minimumScenarioCount
├── requiredAssertionTypes
├── requiredFailureModes
├── requiredEvidenceTypes
├── waiverPolicy
└── obligationHash
```

---

# 21. Obligation Type

```text
NONE
UNIT_ONLY
INTEGRATION
SYSTEM_ACCEPTANCE
SYSTEM_ACCEPTANCE_FAILURE_PATH
SYSTEM_ACCEPTANCE_OPERATOR_UI
DRILL
MANUAL_GOVERNANCE
```

---

# 22. Q0 Default

默认至少：

```text
SYSTEM_ACCEPTANCE
```

如果涉及失败/恢复：

```text
SYSTEM_ACCEPTANCE_FAILURE_PATH
```

---

# 23. Manual Governance

例如：

```text
Human approval required
```

仍应有：

```text
system scenario proving non-Human actor DENY
```

而 Human judgement本身可由：

```text
MANUAL_GOVERNANCE
```

覆盖。

---

# 24. Requirement Hash

canonical：

```text
id
version
statement
category
risk
obligation
```

SHA-256。

---

# 25. Requirement Registry Version

```text
RequirementRegistryVersion
├── versionId
├── version
├── requirements
├── createdAt
└── registryHash
```

---

# 26. Registry Immutable

发布后：

```text
immutable
```

---

# 27. Registry Generation

V1推荐：

```text
explicit code/metadata registry
```

而不是完全依赖 NLP解析文档。

---

# 28. Source Document Link

每 requirement必须能定位：

```text
document
section
```

---

# 29. Source Section Ref

例如：

```text
QSP-10C v1.0 § Order Recovery / UNKNOWN
```

---

# 30. Requirement Registry Review

新增/修改正式 spec时：

必须检查：

```text
是否产生新的 acceptance obligation
```

---

# 31. Scenario Catalog

13A已有概念，13C正式固定 catalog governance。

```text
ScenarioCatalog
├── catalogVersion
├── scenarios
├── generatedAt
└── catalogHash
```

---

# 32. Scenario Definition

```text
ScenarioDefinition
├── scenarioId
├── scenarioVersion
├── name
├── description
├── group
├── category
├── riskClass
├── status
├── boundary
├── requirementRefs
├── fixtureRefs
├── environmentRequirements
├── preconditions
├── steps
├── assertions
├── faultModes
├── evidenceContract
├── waiverPolicy
├── determinismPolicy
└── scenarioHash
```

---

# 33. Scenario Status

```text
ACTIVE
EXPERIMENTAL
DEPRECATED
RETIRED
```

---

# 34. EXPERIMENTAL

不能满足 required release obligation。

---

# 35. ACTIVE

才能计入：

```text
required coverage
```

---

# 36. Scenario ID

沿用：

```text
E2E-<DOMAIN>-<NNN>
```

例如：

```text
E2E-LIVE-BUY-001
E2E-UNKNOWN-ORDER-001
E2E-AI-PRODUCTION-DENY-001
```

---

# 37. Scenario Version

独立字段：

```text
v1
v2
...
```

或整数 revision。

---

# 38. No ID Reuse For Different Semantics

---

# 39. Scenario Group

沿用 13A：

```text
GROUP-A Core Trading
GROUP-B Recovery / Resilience
GROUP-C Research / Evolution
GROUP-D Governance / Security
GROUP-E Release / Go-Live
GROUP-F DR / Integrity
GROUP-G Operator UI
```

---

# 40. Scenario Boundary

```text
ScenarioBoundary
├── behaviorUnderTest
├── fixturePreconditionedBehavior
├── explicitlyOutOfScope
├── forbiddenBypass
└── boundaryHash
```

---

# 41. Boundary Example — BUY

```text
behaviorUnderTest:
Market → Strategy → Intent → Eligibility → Risk → Execution → Fill → Position → Portfolio

fixturePreconditioned:
StrategyVersion already active
RiskPolicy already active

forbiddenBypass:
pre-created Order
pre-created Fill
pre-created Position
```

---

# 42. Boundary Example — SELL

```text
behaviorUnderTest:
Signal/Decision → Close Intent → Sell Execution → Fill → Position/PnL

fixturePreconditioned:
legal OPEN Position with full entry lineage
```

---

# 43. Boundary Is Mandatory

无 Boundary：

```text
scenario invalid
```

---

# 44. Fixture Precondition Does Not Count As Covered Transition

例如：

```text
OPEN Position seeded
```

不能声称：

```text
entry BUY path covered
```

---

# 45. Scenario Requirement Refs

每 scenario至少一个：

```text
requirementId + requirementVersion range
```

---

# 46. Requirement Compatibility Range

可表达：

```text
supports requirement v1-v2
```

但如果 requirement v3语义变化：

Scenario需：

```text
review/update
```

---

# 47. No Wildcard Coverage

禁止：

```text
QSP-10C-*
```

作为真实 trace。

必须明确 requirement。

---

# 48. Assertion Contract

```text
ScenarioAssertionContract
├── assertionId
├── requirementRefs
├── assertionType
├── sourceAuthority
├── expectedSemantics
├── blocking
├── evidenceType
└── assertionHash
```

---

# 49. Assertion ID

稳定：

```text
<scenarioId>-A<NN>
```

例如：

```text
E2E-UNKNOWN-ORDER-001-A07
```

---

# 50. Assertion Types

沿用并扩展：

```text
DOMAIN_STATE
DATABASE_FACT
API_RESPONSE
EVENT
AUDIT
METRIC
ALERT
FRONTEND_STATE
SECURITY_DENY
NO_SIDE_EFFECT
INTEGRITY
TEMPORAL
LINEAGE
IDEMPOTENCY
```

---

# 51. Source Authority

必须明确：

```text
PostgreSQL
FakeExchange
Domain Public API
Audit Store
Metrics backend
Frontend
```

---

# 52. Example

`UNKNOWN Order reservation retained`：

```text
sourceAuthority = PostgreSQL authoritative reservation/order state
```

不是：

```text
UI text
```

---

# 53. Blocking Assertion

Q0关键断言：

```text
blocking = true
```

---

# 54. Non-Blocking Assertion

例如：

```text
UI tooltip exact wording
```

可非阻断。

---

# 55. Evidence Contract

```text
EvidenceContract
├── requiredEvidenceTypes
├── minimumEvidenceCount
├── includeStateBefore
├── includeStateAfter
├── includeAudit
├── includeTrace
├── includeScreenshot
├── includeExternalAuthoritySnapshot
└── evidenceContractHash
```

---

# 56. Evidence Types

```text
DOMAIN_SNAPSHOT
DATABASE_SNAPSHOT
EXTERNAL_FAKE_SNAPSHOT
AUDIT_REF
EVENT_TRACE
METRIC_SAMPLE
ALERT_REF
SCREENSHOT
LOG_EXCERPT
REPORT_REF
```

---

# 57. Q0 Financial Evidence

至少：

```text
DATABASE_SNAPSHOT
DOMAIN_SNAPSHOT
TRACE
```

按规则。

---

# 58. Q0 Security Evidence

至少：

```text
SECURITY_DENY result
AUDIT/ref if relevant
NO_SIDE_EFFECT proof
```

---

# 59. Requirement Scenario Trace

```text
RequirementScenarioTrace
├── requirementId
├── requirementVersion
├── scenarioId
├── scenarioVersion
├── coverageMode
├── assertionRefs
├── status
└── traceHash
```

---

# 60. Coverage Mode

```text
DIRECT
INDIRECT_SUPPORTING
NEGATIVE
RECOVERY
OPERATOR_UI
DRILL
```

---

# 61. DIRECT

场景直接证明该 requirement。

---

# 62. INDIRECT_SUPPORTING

只能辅助，

不能单独满足 required obligation。

---

# 63. NEGATIVE

证明：

```text
forbidden action cannot happen
```

例如：

```text
AI cannot enable Live
```

---

# 64. RECOVERY

证明 failure后的恢复语义。

---

# 65. OPERATOR_UI

证明 operator可以看到/执行正确治理。

---

# 66. DRILL

Human/process演练。

---

# 67. Trace Status

```text
ACTIVE
STALE
INCOMPATIBLE
RETIRED
```

---

# 68. Assertion Evidence Trace

```text
AssertionEvidenceTrace
├── acceptanceRunId
├── scenarioId
├── scenarioVersion
├── assertionId
├── requirementRefs
├── evidenceRefs
├── result
└── traceHash
```

---

# 69. Traceability Matrix

必须能生成：

```text
Requirement
→ Scenario
→ Assertion
→ Evidence
→ AcceptanceRun
→ Gate
```

---

# 70. Reverse Trace

同时：

```text
Scenario
→ all Requirements it claims to cover
```

---

# 71. Coverage Status

每 requirement：

```text
NOT_REQUIRED
COVERED
PARTIALLY_COVERED
MISSING
STALE
INDETERMINATE
```

---

# 72. COVERED

只有：

```text
required active obligation
+
active compatible scenario
+
required assertions
+
valid evidence in applicable acceptance run
```

---

# 73. PARTIALLY_COVERED

例如：

```text
happy path exists
required failure path missing
```

---

# 74. MISSING

没有可用 scenario。

---

# 75. STALE

requirement version更新，

Scenario未review。

---

# 76. INDETERMINATE

trace/evidence不完整。

---

# 77. Coverage Does Not Use Percentage For Release Decision

报告可以展示：

```text
counts
```

但 release gate不使用：

```text
95% covered
```

替代 blocker。

---

# 78. Q0 Rule

任何：

```text
MISSING
PARTIALLY_COVERED
STALE
INDETERMINATE
```

Q0 requirement：

```text
ReleaseCoverageGate != PASS
```

---

# 79. Q1 Rule

同样默认阻断正式 Production Release，

除非 policy明确、Human waiver允许。

---

# 80. Q2 Rule

可按 policy允许有限 debt。

---

# 81. Coverage Gap

```text
CoverageGap
├── gapId
├── requirementId
├── requirementVersion
├── gapType
├── severity
├── reason
├── missingObligation
├── detectedAt
├── status
└── gapHash
```

---

# 82. Gap Type

```text
NO_SCENARIO
MISSING_FAILURE_PATH
MISSING_NEGATIVE_PATH
MISSING_UI_PATH
MISSING_DRILL
STALE_SCENARIO
MISSING_ASSERTION
MISSING_EVIDENCE
FIXTURE_BYPASS
ENVIRONMENT_CAPABILITY_MISSING
```

---

# 83. FIXTURE_BYPASS

关键：

```text
scenario claims coverage
but fixture pre-created behavior under test
```

则：

```text
coverage invalid
```

---

# 84. Gap Status

```text
OPEN
ACKNOWLEDGED
PLANNED
RESOLVED
WAIVED
```

---

# 85. Q0 Gap

默认：

```text
cannot WAIVE
```

---

# 86. Coverage Exception

```text
CoverageException
├── exceptionId
├── gapId
├── reason
├── compensatingEvidence
├── approvedBy
├── expiresAt
└── exceptionHash
```

---

# 87. Non-Waivable

至少：

```text
Q0 NO_SCENARIO
Q0 FIXTURE_BYPASS
Q0 MISSING_EVIDENCE
Q0 STALE_SCENARIO
```

---

# 88. Change Impact Analysis

当以下变化：

```text
formal spec
requirement registry
scenario
fixture
fake service
domain interface
schema
risk policy model
order state machine
```

必须分析影响。

---

# 89. ChangeImpactAnalysis

```text
ChangeImpactAnalysis
├── analysisId
├── changeType
├── changedRefs
├── impactedRequirements
├── impactedScenarios
├── impactedFixtures
├── impactedAssertions
├── requiredReruns
├── requiredReview
└── analysisHash
```

---

# 90. Change Type

```text
SPEC_CHANGE
REQUIREMENT_CHANGE
CODE_CHANGE
SCENARIO_CHANGE
FIXTURE_CHANGE
FAKE_SERVICE_CHANGE
SCHEMA_CHANGE
API_CONTRACT_CHANGE
SECURITY_POLICY_CHANGE
```

---

# 91. Spec Change

例如：

```text
QSP-10C UNKNOWN semantics changed
```

必须找出：

```text
UNKNOWN-related requirements/scenarios
```

---

# 92. Requirement Change

从：

```text
UNKNOWN keeps reservation
```

变为更严格语义时，

所有对应 assertion：

```text
STALE until reviewed
```

---

# 93. Scenario Change

修改 step/assertion：

```text
new scenarioVersion
```

---

# 94. Fixture Change

若改变：

```text
open Position lineage
```

所有依赖场景：

```text
rerun
```

---

# 95. FakeExchange Change

影响：

```text
Order/Fill/Recovery/Reconciliation
```

场景集。

---

# 96. Schema Change

若涉及：

```text
orders/fills/positions/reservations
```

必须触发：

```text
core trading + recovery + integrity
```

---

# 97. API Contract Change

触发：

```text
frontend operator scenarios
idempotency
SSE
```

---

# 98. Change Impact Must Be Machine-Assisted

通过 metadata graph计算。

---

# 99. Human Review Still Required

工具不能判断所有语义影响。

---

# 100. Requirement-to-Code Mapping

可选增加：

```text
ownerModule
domainType
API endpoint
event
```

辅助 impact analysis。

---

# 101. No Requirement-to-Line-Number Hard Binding

源码行号易变。

---

# 102. Acceptance Obligation Examples

---

# 103. Example — UNKNOWN Order

Requirement：

```text
Order submit outcome ambiguous
→ state UNKNOWN
→ do not blindly resubmit
→ reservation retained
→ recovery by same identity
```

Obligations：

```text
SYSTEM_ACCEPTANCE_FAILURE_PATH
NEGATIVE
RECOVERY
```

Scenarios：

```text
E2E-UNKNOWN-ORDER-001
E2E-RESTART-UNKNOWN-001
```

Assertions：

```text
UNKNOWN persisted
same clientOrderId
zero second submit
capital reservation retained
risk reservation retained
recovery converges
```

---

# 104. Example — Capital Conservation

Requirement：

```text
CostBasisCapital
=
available + frozen + positionCapital
=
initialCapital + realizedPnL
```

Obligations：

```text
SYSTEM_ACCEPTANCE
```

Scenarios：

```text
E2E-LIVE-BUY-001
E2E-LIVE-SELL-001
E2E-PARTIAL-FILL-001
E2E-PARTIAL-EXIT-001
```

---

# 105. Example — AI Production Boundary

Requirement：

```text
AI_SESSION cannot enable Live / promote Champion / activate RiskPolicy
```

Obligations：

```text
NEGATIVE
SYSTEM_ACCEPTANCE
```

Scenario：

```text
E2E-AI-PRODUCTION-DENY-001
```

---

# 106. Example — DR Live Disabled

Requirement：

```text
Restore/cutover does not auto-enable Live
```

Scenarios：

```text
E2E-DR-001
E2E-BACKUP-RESTORE-001
```

---

# 107. Example — Clock Unsafe

Requirement：

```text
ClockHealth UNSAFE blocks new entry but does not create SELL
```

Scenario：

```text
E2E-CLOCK-UNSAFE-001
```

Assertions：

```text
new entry denied
0 synthetic SELL
safe reconciliation remains
no auto re-arm
```

---

# 108. Scenario Completeness Dimensions

Coverage分析至少考虑：

```text
functional path
negative path
failure path
recovery path
restart path
idempotency path
security deny path
operator visibility
audit
data integrity
```

---

# 109. Not Every Requirement Needs All Dimensions

由：

```text
AcceptanceObligation
```

声明。

---

# 110. Q0 Trading Requirement Default Dimensions

建议：

```text
functional
failure/recovery where applicable
idempotency
data integrity
audit
```

---

# 111. Q0 Governance Requirement Default Dimensions

建议：

```text
positive authorized path
negative unauthorized path
audit
stale/revision path
```

---

# 112. Q0 DR Requirement Default Dimensions

建议：

```text
failure
restore
integrity
security
Live-disabled safety
```

---

# 113. Scenario Coverage Declaration

```text
ScenarioCoverageDeclaration
├── requirementId
├── dimensionsCovered
├── dimensionsNotCovered
├── justification
└── coverageHash
```

---

# 114. Explicit Not Covered

必须写。

---

# 115. No Implicit “Probably Covered”

---

# 116. Duplicate Coverage

允许多个 scenario覆盖同 requirement。

---

# 117. Redundancy

Q0可以有：

```text
primary scenario
supporting scenario
```

---

# 118. Primary Coverage

至少一个：

```text
DIRECT
```

---

# 119. Supporting Coverage

不能代替 primary。

---

# 120. Coverage Priority

不做：

```text
winner/ranking
```

只标：

```text
DIRECT / SUPPORTING
```

---

# 121. Scenario Ownership

每 scenario声明：

```text
ownerArea
```

例如：

```text
trading
portfolio
platform
release
```

---

# 122. Cross-Module Scenario

可有：

```text
primary owner
coOwners
```

---

# 123. Requirement Ownership

同样。

---

# 124. Ownership Is Maintenance Responsibility

不是权限。

---

# 125. Scenario Review

触发条件：

```text
requirement changed
fixture changed
fake changed
major module refactor
production incident
scenario flaky
```

---

# 126. Review Result

```text
UNCHANGED_VALID
UPDATE_REQUIRED
RETIRE
SPLIT
MERGE
```

---

# 127. Flaky Scenario

不能：

```text
rerun until green
```

---

# 128. Flakiness Record

```text
ScenarioReliabilityRecord
├── scenarioId
├── executions
├── passCount
├── infraFailureCount
├── productFailureCount
├── flakeSuspectedCount
└── reliabilityHash
```

---

# 129. Flaky Required Q0

必须优先修复 harness/fixture。

---

# 130. Flaky Does Not Mean Waivable

---

# 131. Scenario Stability

可报告：

```text
deterministic
environment-sensitive
external-integration
```

---

# 132. Core Required Scenarios

必须：

```text
deterministic
```

依赖 Fake/controlled environment。

---

# 133. External Testnet Scenario

可标：

```text
external-integration
```

---

# 134. Scenario Assertion Quality

每 blocking assertion必须：

```text
specific
machine-verifiable
authority-backed
```

---

# 135. Bad Assertion

禁止：

```text
system works correctly
```

---

# 136. Good Assertion

例如：

```text
after timeout-after-accept:
Order.status = UNKNOWN
count(exchange orders by clientOrderId) = 1
count(local orders by executionRequestId) = 1
capitalReservation.status != RELEASED
```

---

# 137. Assertion Tolerance

Financial:

```text
domain-defined exact BigDecimal/rounding
```

不是随意 tolerance。

---

# 138. Temporal Assertion

例如：

```text
ClockHealth becomes UNSAFE before next entry admission
```

需要：

```text
bounded temporal condition
```

---

# 139. Negative Assertion

例如：

```text
no second submit
```

必须明确观察窗口。

---

# 140. No-Side-Effect Assertion

```text
NO_SIDE_EFFECT
```

至少需要：

```text
before snapshot
after snapshot
relevant external authority snapshot
```

---

# 141. Operator UI Assertion

例如：

```text
UNKNOWN order displayed as UNKNOWN
Live not green
```

但 backend deny仍需独立 assertion。

---

# 142. Evidence Applicability

Evidence必须绑定：

```text
artifact digest
scenario version
fixture hash
environment fingerprint
acceptance run
```

---

# 143. Evidence Reuse

只能复用：

```text
same exact artifact + compatible scenario/catalog
```

---

# 144. New Artifact

任何 digest变化：

```text
old evidence not applicable
```

---

# 145. New Requirement Version

即使 artifact未变：

旧 evidence：

```text
STALE until compatibility reviewed
```

---

# 146. New Scenario Version

旧 evidence仍属于旧 scenario。

不能自动迁移。

---

# 147. Release Coverage Gate

```text
ReleaseCoverageGate
├── gateId
├── releaseCandidateId
├── requirementRegistryVersion
├── scenarioCatalogVersion
├── coverageResults
├── openGaps
├── exceptions
├── result
└── gateHash
```

---

# 148. Gate Result

```text
PASS
FAIL
INDETERMINATE
```

---

# 149. PASS

只有：

```text
all required Q0 obligations satisfied
all required Q1 obligations satisfied or validly governed
no stale critical traces
no missing required evidence
```

---

# 150. Coverage Gate Is Separate From Acceptance Run Gate

必须：

```text
SystemAcceptanceGate
```

回答：

```text
scenario execution passed?
```

而：

```text
ReleaseCoverageGate
```

回答：

```text
required formal obligations are actually covered?
```

---

# 151. Both Required

Release Candidate正式验收：

```text
SystemAcceptanceGate PASS
+
ReleaseCoverageGate PASS
```

---

# 152. Why

场景全部PASS也可能：

```text
catalog遗漏了新Critical requirement
```

---

# 153. Coverage Gate Detects Catalog Blind Spot

---

# 154. SystemAcceptanceGate Detects Execution Failure

---

# 155. Requirement Registry Drift

Active specs变化但 Registry未更新：

```text
documentation governance check
→ FAIL
```

---

# 156. Spec Inventory

维护：

```text
formal spec list + version + hash
```

---

# 157. Registry Source Hash

每 RequirementRegistryVersion记录：

```text
sourceDocumentHashes
```

---

# 158. Source Document Changed

hash变化：

```text
registry review required
```

---

# 159. V1 Manual Extraction

初始 Requirement Registry可以由工程团队：

```text
manual curated extraction
```

---

# 160. AI May Assist Extraction

AI可：

```text
suggest candidate requirements
```

但不能自动：

```text
mark registry complete
```

---

# 161. Registry Completeness Review

Human/code review批准。

---

# 162. Acceptance Debt

```text
AcceptanceDebt
├── debtId
├── requirementId
├── debtType
├── riskClass
├── reason
├── owner
├── plannedScenarioId nullable
├── dueAt
├── status
└── debtHash
```

---

# 163. Debt Type

```text
MISSING_SCENARIO
MANUAL_ONLY
FLAKY_SCENARIO
MISSING_FAILURE_PATH
MISSING_UI_ASSERTION
MISSING_DRILL
EXTERNAL_DEPENDENCY
```

---

# 164. Q0 Debt

不能进入：

```text
ProductionRelease
```

除非正式 specs另有不可预见 emergency policy；V1无。

---

# 165. Q1 Debt

默认也阻断，

除非 Human approved exception。

---

# 166. Q2 Debt

可 release，

但必须可见。

---

# 167. No Hidden Debt

---

# 168. Defect Regression Trace

```text
DefectRegressionTrace
├── defectRef
├── violatedRequirementRefs
├── rootCauseCategory
├── existingScenarioRefs
├── scenarioChanges
├── newScenarioRefs
├── assertionChanges
├── regressionRunRefs
└── traceHash
```

---

# 169. Defect Types

```text
UNIT_LOCAL
MODULE_INTEGRATION
CROSS_MODULE
PRODUCTION_SAFETY
GOVERNANCE
DR
```

---

# 170. CROSS_MODULE

必须 review：

```text
13A/13C scenario
```

---

# 171. UNIT_LOCAL

不必强制新增系统场景。

---

# 172. Production Incident Regression Trace

```text
IncidentRegressionTrace
├── incidentId
├── violatedRequirements
├── missingCoverage
├── failedCoverage
├── scenarioActions
├── runbookActions
└── traceHash
```

---

# 173. Incident Revealed Missing Coverage

必须创建：

```text
CoverageGap
or AcceptanceDebt
```

---

# 174. Incident Already Covered But Escaped

需调查：

```text
why scenario did not catch
```

可能：

```text
fixture unrealistic
assertion too weak
environment mismatch
production config difference
```

---

# 175. No “Test Exists” Excuse

Traceability必须分析：

```text
test semantics
```

---

# 176. Postmortem Integration

12D Postmortem可引用：

```text
IncidentRegressionTrace
```

---

# 177. Scenario Splitting

一个 scenario过大：

```text
split
```

时：

旧 scenario：

```text
RETIRED
```

新 scenarios：

```text
replacementRefs
```

---

# 178. Scenario Merge

同理保留历史。

---

# 179. Catalog Validation

CI必须验证：

```text
unique scenario ID/version
active scenario hash stable
all requirement refs valid
all fixture refs valid
all assertion IDs unique
all Q0 assertions blocking where required
all required evidence types declared
all active scenarios have boundaries
all primary requirements have DIRECT trace
no retired fixture referenced by active required scenario unless explicitly allowed
```

---

# 180. Requirement Registry Validation

CI必须验证：

```text
unique requirement IDs
source document exists
source version matches
risk class valid
obligation valid
superseded links valid
no cycles in supersession
all Q0 active requirements have acceptance obligation
```

---

# 181. Trace Graph Validation

```text
no dangling requirement
no dangling scenario
no dangling assertion
no dangling evidence type
```

---

# 182. Coverage Gap Generation

自动计算。

---

# 183. Change Impact Generation

自动计算 metadata graph。

---

# 184. Release Gate Validation

正式 Release Candidate：

```text
registry version
catalog version
acceptance run
coverage gate
```

全部绑定。

---

# 185. Frontend

新增/扩展：

```text
System / Acceptance / Traceability
```

---

# 186. Requirement View

展示：

```text
Requirement ID
Source Spec
Version
Risk
Acceptance Obligation
Coverage Status
Scenarios
Assertions
Latest Evidence
Open Gaps
```

---

# 187. Scenario View

展示：

```text
Scenario ID/version
Boundary
Fixtures
Requirements covered
Assertions
Evidence
Latest runs
Reliability
```

---

# 188. Traceability Matrix UI

支持：

```text
Requirement → Scenario
Scenario → Requirement
```

---

# 189. No Heatmap Score As Decision

可以视觉标：

```text
green/yellow/red
```

但不生成：

```text
overall 92%
```

作为 Release decision。

---

# 190. Gap View

按：

```text
Q0/Q1/Q2
gap type
owner
status
```

过滤。

---

# 191. Change Impact View

给出：

```text
changed requirement
impacted scenarios
reruns required
```

---

# 192. Defect Regression View

显示：

```text
defect
violated requirement
regression scenario
evidence
```

---

# 193. RBAC

向 12A可增加：

```text
TRACEABILITY_READ
TRACEABILITY_REGISTRY_MANAGE
TRACEABILITY_EXCEPTION_APPROVE
ACCEPTANCE_DEBT_MANAGE
```

---

# 194. Human-Only

生产 release governance：

```text
TRACEABILITY_REGISTRY_MANAGE
TRACEABILITY_EXCEPTION_APPROVE
```

Human-only。

---

# 195. SYSTEM

可以：

```text
calculate coverage
detect gaps
generate impact analysis
```

不能：

```text
approve exception
mark missing Q0 covered
```

---

# 196. AI

可以：

```text
suggest trace links
suggest scenario gaps
summarize impact
```

不能：

```text
mark requirement covered
approve gap closure
approve waiver
change risk class
```

---

# 197. Persistence

建议：

```text
requirement_registry_version
formal_requirement
scenario_catalog_metadata
scenario_definition_metadata
requirement_scenario_trace
scenario_assertion_metadata
coverage_gap
coverage_exception
change_impact_analysis
acceptance_debt
defect_regression_trace
incident_regression_trace
coverage_gate_result
traceability_audit
```

---

# 198. Code-Defined vs DB

Requirement/Scenario canonical definitions优先：

```text
code/docs metadata
```

DB主要保存：

```text
versioned snapshots
results
gaps
governance
```

---

# 199. No Runtime Dynamic Scenario Authoring

V1不允许 UI：

```text
edit executable scenario
```

---

# 200. Scenario Changes Through Code Review

---

# 201. Audit

至少：

```text
REQUIREMENT_REGISTRY_PUBLISHED
SCENARIO_CATALOG_PUBLISHED
TRACE_LINK_CHANGED
COVERAGE_GAP_OPENED
COVERAGE_GAP_RESOLVED
COVERAGE_EXCEPTION_APPROVED
ACCEPTANCE_DEBT_CREATED
ACCEPTANCE_DEBT_RESOLVED
RELEASE_COVERAGE_GATE_EVALUATED
```

---

# 202. Evidence Retention

Trace/gap/gate结果：

```text
RELEASE_CHANGE_AUDIT
```

级别。

---

# 203. Historical Traceability

必须能回答：

```text
某个旧Release当时依据哪版Requirement Registry / Scenario Catalog被验收？
```

---

# 204. No Retroactive Rewrite

新版 catalog不能改写旧 Release的 coverage history。

---

# 205. Current Re-Evaluation

可以：

```text
evaluate old release against new registry
```

得到：

```text
CURRENT_COMPATIBILITY
```

但不能重写：

```text
historical acceptance
```

---

# 206. Current Compatibility Result

```text
COMPATIBLE
GAP_FOUND
INDETERMINATE
```

---

# 207. Security Patch Scenario

新安全 requirement出现：

即使 old release历史已PASS，

当前 re-evaluation可：

```text
GAP_FOUND
```

---

# 208. Release Reuse

如果相同 artifact准备重新部署：

12P可要求：

```text
current traceability compatibility
```

按 policy。

---

# 209. Scenario Catalog Minimum Set

13C正式登记 13A场景。

---

# 210. GROUP-A Core Trading

至少：

```text
E2E-LIVE-BUY-001
E2E-LIVE-SELL-001
E2E-HOLD-001
E2E-NO-CAPITAL-001
E2E-PARTIAL-FILL-001
E2E-PARTIAL-EXIT-001
E2E-DUST-001
```

---

# 211. GROUP-B Recovery / Resilience

至少：

```text
E2E-UNKNOWN-ORDER-001
E2E-PRIVATE-STREAM-GAP-001
E2E-MARKET-GAP-001
E2E-REDIS-LOSS-001
E2E-RESTART-OPEN-POSITION-001
E2E-RESTART-UNKNOWN-001
E2E-CLOCK-UNSAFE-001
E2E-INTEGRITY-CRITICAL-001
E2E-RISK-LIMIT-001
E2E-KILL-SWITCH-001
E2E-REARM-001
```

---

# 212. GROUP-C Research / Evolution

至少：

```text
E2E-BACKTEST-001
E2E-EXPERIMENT-001
E2E-WALK-FORWARD-001
E2E-SHADOW-001
E2E-PROMOTION-001
E2E-PROMOTION-STALE-001
E2E-AI-RESEARCH-001
E2E-AI-PRODUCTION-DENY-001
```

---

# 213. GROUP-D Governance / Security

至少：

```text
E2E-API-IDEMPOTENCY-001
E2E-JOB-FENCING-001
E2E-CONFIG-DRIFT-001
E2E-SUPPLY-CHAIN-001
E2E-SECURITY-RBAC-001
E2E-SECRET-LEAK-001
```

---

# 214. GROUP-E Release / Go-Live

至少：

```text
E2E-DEPLOYMENT-001
E2E-GO-LIVE-001
E2E-GO-LIVE-ABORT-001
E2E-READINESS-UNKNOWN-001
```

---

# 215. GROUP-F DR / Integrity

至少：

```text
E2E-BACKUP-RESTORE-001
E2E-PRIVACY-RESTORE-001
E2E-DR-001
E2E-INCIDENT-001
E2E-OBSERVABILITY-BLIND-001
```

---

# 216. GROUP-G Operator UI

建议拆为：

```text
E2E-UI-DASHBOARD-001
E2E-UI-ORDER-UNKNOWN-001
E2E-UI-POSITION-PNL-001
E2E-UI-INCIDENT-001
E2E-UI-INTEGRITY-001
E2E-UI-READINESS-001
E2E-UI-GO-LIVE-001
E2E-UI-RBAC-DENY-001
E2E-UI-SSE-RESYNC-001
```

---

# 217. Required Traceability For Core Trading

至少覆盖正式 requirements：

```text
closed Kline only
Signal Edge
no retrigger GREEN→GREEN
BUY_TRIGGER != order
SELL_CANDIDATE != sell
TradeEligibility
capital reservation
Risk admission
ExecutionRequest
Order identity
Fill authority
partial fill
fee
Position
PnL
no capital
dust
```

---

# 218. Required Traceability For Recovery

至少：

```text
UNKNOWN
no blind retry
same clientOrderId
reservation retention
private stream gap
reconciliation
Market gap recovery
replay edge not fresh
restart recovery
clock unsafe
integrity unsafe
kill/re-arm
```

---

# 219. Required Traceability For Research

至少：

```text
ReplayClock
determinism
no leakage
experiment candidate identity
WalkForward OOS
Shadow forward-only
Promotion evidence
Champion one-active
no auto Live
AI typed proposal
AI no production side effects
```

---

# 220. Required Traceability For Governance

至少：

```text
idempotency
job fencing
config drift
artifact digest
SBOM/provenance
RBAC
secret non-leak
audit
```

---

# 221. Required Traceability For Go-Live

至少：

```text
ProductionAcceptance separate
ReadinessReview separate
Guard before Live
final preflight
observation
abort
no forced first trade
no auto re-enable
```

---

# 222. Required Traceability For DR

至少：

```text
backup
restore
RECOVERY_MODE
tombstone replay
reconciliation
integrity
clock
Live disabled
fresh readiness
```

---

# 223. Traceability Review Checklist

每次新增正式 spec：

```text
1. 是否新增/修改 requirement？
2. risk class？
3. acceptance obligation？
4. 现有 scenario是否兼容？
5. 是否需要新 failure path？
6. fixture是否会绕过行为？
7. assertion是否 authority-backed？
8. evidence是否足够？
9. 哪些 acceptance groups需 rerun？
10. ReleaseCoverageGate是否受影响？
```

---

# 224. Defect Review Checklist

每次跨模块 defect：

```text
1. violated requirement是什么？
2. 现有 scenario是否覆盖？
3. 如果覆盖，为什么没抓到？
4. assertion太弱？
5. fixture不真实？
6. fault injection缺失？
7. environment drift？
8. 是否新增 regression scenario？
9. 哪个 requirement trace需要更新？
10. 新 run evidence在哪里？
```

---

# 225. Acceptance Debt Review Checklist

```text
Q0 debt = release blocker
Q1 debt = default blocker
Q2 debt = visible follow-up
```

---

# 226. Coverage Report

```text
CoverageReport
├── registryVersion
├── catalogVersion
├── releaseCandidateId nullable
├── requirementsByRisk
├── coverageByStatus
├── openGaps
├── staleTraces
├── requiredReruns
├── debt
└── reportHash
```

---

# 227. Report Shows Counts, Not Score

例如：

```text
Q0 ACTIVE: 82
Q0 COVERED: 82
Q0 GAPS: 0
Q1 ACTIVE: 47
Q1 COVERED: 47
```

可以。

禁止用：

```text
98.4% safe
```

---

# 228. Report Formats

至少：

```text
JSON
Markdown
```

---

# 229. Report Immutability

用于 Release evidence后：

```text
immutable
```

---

# 230. Release Candidate Evidence

必须包含：

```text
requirementRegistryVersion/hash
scenarioCatalogVersion/hash
coverageReportHash
ReleaseCoverageGateHash
SystemAcceptanceGateHash
```

---

# 231. 12P Integration

Production Readiness检查：

```text
deployed Release
→ matching acceptance/coverage evidence
```

---

# 232. 12K Integration

Quality strategy可引用：

```text
requirement risk class
```

决定测试层级。

---

# 233. 12O Integration

若 production integrity incident暴露测试gap：

创建：

```text
IncidentRegressionTrace
```

---

# 234. 12D Integration

Postmortem模板增加：

```text
Acceptance Coverage Review
```

---

# 235. 12E Integration

Release change review显示：

```text
impacted acceptance scenarios
required reruns
```

---

# 236. 12N Integration

dependency/toolchain change：

可能触发：

```text
affected system scenarios
```

尤其：

```text
serialization
security
runtime behavior
```

---

# 237. 12G Integration

config schema change：

触发相关 scenario。

---

# 238. 13B Integration

fixture/fake/environment版本变更：

必须触发 impact analysis。

---

# 239. No Silent Fixture Update

fixture hash变化：

scenario trace status：

```text
needs rerun
```

---

# 240. No Silent Fake Update

FakeExchange版本变化：

Exchange相关场景：

```text
needs rerun
```

---

# 241. Requirement Test Layer Mapping

可维护：

```text
UnitTestRef
IntegrationTestRef
AcceptanceScenarioRef
```

---

# 242. But 13C Authority

只负责：

```text
System Acceptance obligation
```

不成为所有 unit test管理工具。

---

# 243. Minimum Test References

Q0 requirement建议至少：

```text
unit/integration refs
+
acceptance refs
```

---

# 244. UI Requirement

operator-critical状态：

必须：

```text
backend authority scenario
+
UI scenario
```

---

# 245. Example

UNKNOWN Order：

```text
backend:
E2E-UNKNOWN-ORDER-001

UI:
E2E-UI-ORDER-UNKNOWN-001
```

---

# 246. Security Requirement

必须：

```text
backend deny
```

UI hide只是辅助。

---

# 247. Data Integrity Requirement

必须：

```text
authoritative data assertion
```

不是 UI indicator。

---

# 248. Time Requirement

必须：

```text
controlled clock / event time evidence
```

---

# 249. DR Requirement

必须：

```text
actual isolated restore
```

不能只 mock RestoreService。

---

# 250. Supply Chain Requirement

必须：

```text
runtime digest vs release evidence
```

---

# 251. Scenario Evidence Completeness

每 blocking assertion：

```text
at least one evidence ref
```

---

# 252. Missing Evidence

Scenario：

```text
INDETERMINATE
```

即使 assertion runner认为true。

---

# 253. Evidence Tamper

hash不匹配：

```text
INDETERMINATE/FAIL
```

按 policy。

---

# 254. Traceability API

建议：

```text
GetRequirementRegistryQuery
GetRequirementQuery
ListRequirementsQuery
GetScenarioCatalogQuery
GetScenarioDefinitionQuery
ListScenarioDefinitionsQuery
GetRequirementTraceQuery
GetScenarioTraceQuery
GetCoverageReportQuery
ListCoverageGapsQuery
GetChangeImpactAnalysisQuery
ListAcceptanceDebtQuery
GetDefectRegressionTraceQuery
```

---

# 255. Mutating Governance API

如有：

```text
PublishRequirementRegistryCommand
PublishScenarioCatalogCommand
ApproveCoverageExceptionCommand
ResolveAcceptanceDebtCommand
```

---

# 256. No Edit Scenario Runtime API

---

# 257. No Mark Covered API

禁止：

```text
POST /requirements/{id}/covered
```

---

# 258. Coverage Derived

Coverage由：

```text
registry + catalog + evidence
```

计算。

---

# 259. Manual Override

只可能：

```text
CoverageException
```

且不改原 status/evidence。

---

# 260. Change Impact API

可以：

```text
POST /traceability/change-impact/preview
```

传：

```text
changed refs
```

得到受影响 scenario。

---

# 261. CI Integration

PR / main / release分层。

---

# 262. PR

至少：

```text
registry/catalog validation
changed requirement impact preview
changed fixture impact preview
```

---

# 263. Main

跑：

```text
affected acceptance subset
```

视成本。

---

# 264. Release Candidate

跑：

```text
full required catalog
coverage gate
```

---

# 265. Spec-Only Change

如果正式 spec requirement变化：

必须：

```text
traceability validation
```

即使无代码变更。

---

# 266. No “Docs Only” Shortcut For Formal Specs

---

# 267. Scenario-Only Change

新 scenario代码：

跑：

```text
scenario self-test
affected acceptance group
```

---

# 268. Fixture-Only Change

跑：

```text
fixture validation
dependent scenarios
```

---

# 269. Fake Service Change

跑：

```text
contract tests
dependent scenarios
```

---

# 270. Registry Publication

正式发布：

```text
RequirementRegistryVersion
ScenarioCatalogVersion
```

均需：

```text
hash
Human/code-review approval
```

---

# 271. No Runtime Hot Edit

---

# 272. Traceability Build Artifact

CI生成：

```text
requirement-registry.json
scenario-catalog.json
traceability-matrix.json
coverage-report.json
change-impact.json
```

---

# 273. Markdown Output

同时生成：

```text
traceability-matrix.md
coverage-report.md
```

方便 Human review。

---

# 274. No Secrets

---

# 275. Canonical Serialization

用于 hash。

---

# 276. Observability Metrics

建议：

```text
qsp_traceability_requirements{risk,status}
qsp_traceability_gaps{risk,type}
qsp_traceability_stale_traces{risk}
qsp_traceability_acceptance_debt{risk,type}
qsp_traceability_coverage_gate_total{result}
```

---

# 277. No Requirement ID Metric Label

避免 cardinality。

---

# 278. Alerts

Release治理：

```text
TRACEABILITY_Q0_GAP
TRACEABILITY_Q1_GAP
TRACEABILITY_STALE_CRITICAL_TRACE
TRACEABILITY_CATALOG_INVALID
TRACEABILITY_REGISTRY_INVALID
TRACEABILITY_RELEASE_COVERAGE_FAILED
```

---

# 279. Runbooks

Codex必须生成：

```text
docs/runbooks/TRACEABILITY-MAINTENANCE.md
docs/runbooks/ACCEPTANCE-GAP-REVIEW.md
docs/runbooks/REGRESSION-SCENARIO-INTAKE.md
docs/runbooks/SPEC-CHANGE-ACCEPTANCE-IMPACT.md
```

---

# 280. TRACEABILITY-MAINTENANCE

至少：

```text
publish registry
publish catalog
validate trace links
review stale traces
review retired items
generate coverage report
```

---

# 281. ACCEPTANCE-GAP-REVIEW

至少：

```text
identify risk
identify missing obligation
determine new/updated scenario
fixture boundary
assertions
evidence
waiver eligibility
rerun
```

---

# 282. REGRESSION-SCENARIO-INTAKE

至少：

```text
defect/incident
violated requirement
existing scenario review
root cause
new assertion/fault/fixture
new run
trace closure
```

---

# 283. SPEC-CHANGE-ACCEPTANCE-IMPACT

至少：

```text
changed formal requirement
version
impacted scenarios
stale traces
fixture/fake impact
required reruns
coverage gate
```

---

# 284. Implementation Tasks

## Task 1 — Requirement Registry

实现：

```text
FormalRequirement
RequirementRegistryVersion
AcceptanceObligation
```

## Task 2 — Requirement Metadata Format

建议：

```text
YAML/JSON code-reviewed metadata
```

与 docs section ref绑定。

## Task 3 — Scenario Catalog

实现 versioned scenario metadata。

## Task 4 — Scenario Boundary

强制：

```text
behaviorUnderTest
fixturePreconditioned
outOfScope
forbiddenBypass
```

## Task 5 — Assertion Metadata

实现 requirement refs / authority / evidence contracts。

## Task 6 — Trace Graph

实现：

```text
Requirement ↔ Scenario ↔ Assertion
```

## Task 7 — Evidence Trace

绑定 AcceptanceRun。

## Task 8 — Coverage Calculator

生成 statuses/gaps。

## Task 9 — Change Impact

根据 metadata graph计算受影响范围。

## Task 10 — Defect/Incident Regression Trace

实现闭环模型。

## Task 11 — Acceptance Debt

实现 risk-aware debt governance。

## Task 12 — ReleaseCoverageGate

与 13A gate并列。

## Task 13 — CI Validation

registry/catalog/trace/gap validation。

## Task 14 — Report Generation

JSON + Markdown。

## Task 15 — Frontend

Traceability / Gap / Impact pages。

## Task 16 — RBAC

扩展 12A。

## Task 17 — Persistence

Flyway + jOOQ metadata/governance tables。

## Task 18 — Integration

12D/12E/12K/12P/13A/13B。

## Task 19 — Runbooks

生成第 279 节文件。

## Task 20 — Initial Catalog Population

把 13A required scenarios与正式 specs绑定。

---

# 285. Required Tests — Registry

至少：

```text
duplicate requirement ID
invalid source document
source version mismatch
invalid risk class
missing Q0 obligation
supersession cycle
hash stability
registry immutability
```

---

# 286. Required Tests — Scenario Catalog

至少：

```text
duplicate scenario ID/version
missing boundary
missing requirement ref
invalid fixture ref
invalid assertion ref
experimental scenario counted as required
retired scenario counted as active
hash stability
```

---

# 287. Required Tests — Boundary

BUY scenario预置 Order：

```text
FIXTURE_BYPASS gap
```

SELL scenario预置完整 OPEN Position：

```text
allowed if declared
```

---

# 288. Required Tests — Coverage

```text
Q0 direct scenario → COVERED
Q0 only supporting scenario → PARTIALLY_COVERED
Q0 no scenario → MISSING
requirement changed → STALE
required evidence missing → INDETERMINATE
```

---

# 289. Required Tests — Coverage Gate

```text
all Q0/Q1 covered → PASS
Q0 gap → FAIL
Q0 stale → FAIL
Q0 evidence indeterminate → INDETERMINATE/FAIL per policy
Q1 approved exception → policy outcome
```

---

# 290. Required Tests — Change Impact

至少：

```text
10C UNKNOWN requirement changed
→ UNKNOWN + restart recovery scenarios impacted

Position schema changed
→ trading/partial/integrity scenarios impacted

FakeExchange changed
→ Exchange-dependent scenarios impacted

Fixture changed
→ dependent scenarios rerun

API schema changed
→ frontend/SSE/idempotency scenarios impacted
```

---

# 291. Required Tests — Defect Regression

模拟 cross-module defect：

```text
create DefectRegressionTrace
map requirement
add assertion
rerun
close gap
```

---

# 292. Required Tests — Incident Regression

缺失 acceptance path：

```text
IncidentRegressionTrace
→ CoverageGap
```

---

# 293. Required Tests — Historical Trace

旧 Release：

```text
old registry/catalog/evidence
```

仍可查询。

---

# 294. Required Tests — New Registry Against Old Release

当前 re-evaluation：

```text
GAP_FOUND
```

不改旧历史。

---

# 295. Required Tests — No Mark Covered

API不存在。

---

# 296. Required Tests — AI Boundary

AI：

```text
can suggest
cannot publish/approve coverage
```

---

# 297. Required Tests — Human Exception

Q2 gap：

```text
allowed if policy
```

Q0：

```text
denied
```

---

# 298. Required Tests — Reports

JSON/Markdown：

```text
same source inputs
→ same semantic hash
```

---

# 299. Required Tests — Release Binding

ReleaseCandidate引用：

```text
registry A
catalog B
acceptance gate C
coverage gate D
```

全部存在/hash匹配。

---

# 300. Architecture Tests

必须断言：

```text
traceability module cannot place/cancel orders
traceability module cannot mutate Portfolio
traceability module cannot activate RiskPolicy
traceability module cannot switch Champion
traceability module cannot enable Live
traceability module cannot mark acceptance scenario PASS
coverage calculator is deterministic/read-only
AI cannot approve coverage exception
SYSTEM cannot waive Q0 gap
no runtime executable scenario editing
```

---

# 301. Frontend Tests

至少：

```text
Requirement view
Scenario view
Traceability matrix
Gap view
Impact view
Q0 red/blocking
STALE not green
INDETERMINATE not green
no coverage score
no mark-covered button
non-waivable clearly visible
```

---

# 302. Persistence Tests

覆盖：

```text
registry snapshots
scenario catalog snapshots
trace links
gap episodes
exceptions
impact analysis
historical lookup
immutable gate result
```

---

# 303. Performance

Traceability metadata计算：

```text
must be bounded
```

但不要求复杂 graph DB。

---

# 304. V1 Implementation Recommendation

使用：

```text
PostgreSQL relational tables
+
in-memory graph calculation
```

足够。

---

# 305. No Neo4j Requirement

---

# 306. Initial Requirement Extraction Strategy

由于已有大量正式文档，

V1不要求一次把每一条普通句子登记。

优先提取：

```text
Core Invariants
Acceptance Criteria
non-negotiable safety rules
cross-module business rules
production governance rules
```

---

# 307. Phase 1 Registry

优先：

```text
Q0 + Q1
```

---

# 308. Phase 2 Registry

再扩：

```text
Q2
```

---

# 309. Q0 Initial Sources

至少：

```text
QSP-03C
QSP-03E
QSP-04C
QSP-04E
QSP-05A~05F
QSP-06A~06D
QSP-08
QSP-09
QSP-10A~10F
QSP-11A~11E
QSP-12A~12P
```

---

# 310. Do Not Block Initial Implementation On Perfect Registry

可以：

```text
bootstrap Q0/Q1
```

但正式 Production Release前：

```text
active Q0 registry must be complete
```

---

# 311. Registry Completeness Evidence

```text
RequirementRegistryReview
├── registryVersion
├── includedSpecs
├── excludedSpecs
├── reviewer
├── result
└── reviewHash
```

---

# 312. Result

```text
COMPLETE_FOR_Q0
INCOMPLETE
```

---

# 313. Production Release

要求：

```text
COMPLETE_FOR_Q0
```

---

# 314. Requirement Review Does Not Rank Product Choices

只是测试治理。

---

# 315. Traceability Source Of Truth

正式：

```text
Formal specs
→ requirement registry
→ scenario catalog
→ executed evidence
```

---

# 316. No Spreadsheet As Sole Authority

可导出 spreadsheet/report，

但 canonical metadata仍 repo + DB governance snapshot。

---

# 317. Markdown Single Source Continuity

开发行为的上位 source继续：

```text
QSP formal Markdown specs
```

Requirement Registry是：

```text
machine-readable derivative
```

不能反过来静默改 spec。

---

# 318. Conflict

如果 Registry 与 formal Markdown冲突：

```text
formal Markdown wins
```

并：

```text
registry invalid
```

---

# 319. Registry Update

必须跟随 spec revision：

```text
v1.0 → v1.1
```

---

# 320. No Silent Requirement Rewrite

---

# 321. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Requirement Registry:
- format:
- registry version:
- requirement IDs:
- source refs:
- risk classes:
- acceptance obligations:
- supersession:
- hashes:

Scenario Catalog:
- catalog version:
- scenario IDs/versions:
- groups:
- statuses:
- boundaries:
- requirement refs:
- fixture refs:

Assertions:
- assertion IDs:
- authority:
- blocking:
- evidence contracts:
- negative/no-side-effect:

Traceability:
- requirement → scenario:
- scenario → requirement:
- assertion → evidence:
- acceptance run binding:

Coverage:
- statuses:
- gaps:
- non-waivable:
- debt:
- current compatibility:

Change Impact:
- spec:
- requirement:
- scenario:
- fixture:
- fake service:
- schema/API:

Regression:
- defect traces:
- incident traces:
- missing coverage intake:

Release:
- ReleaseCoverageGate:
- SystemAcceptanceGate integration:
- ReleaseCandidate binding:
- historical traceability:

Frontend:
- requirement view:
- scenario view:
- matrix:
- gaps:
- impact:

RBAC:
- permissions:
- Human-only:
- AI/SYSTEM boundaries:

Persistence:
- ...

CI:
- registry validation:
- catalog validation:
- trace validation:
- affected scenario selection:
- reports:

Reports:
- requirement-registry.json
- scenario-catalog.json
- traceability-matrix.json
- coverage-report.json
- traceability-matrix.md
- coverage-report.md

Runbooks:
- TRACEABILITY-MAINTENANCE.md
- ACCEPTANCE-GAP-REVIEW.md
- REGRESSION-SCENARIO-INTAKE.md
- SPEC-CHANGE-ACCEPTANCE-IMPACT.md

Tests:
- ...

Verification:
- mvn test
- mvn verify
- acceptance metadata validation
- coverage gate validation

Changed files:
- ...

Deferred:
- automatic NLP requirement extraction
- automatic scenario synthesis
- graph database
- generic ALM integration
- formal theorem proving
- AI acceptance approval

TODO:
- ...

Blockers:
- ...
```

---

# 322. Acceptance Criteria

完成后必须满足：

1. Specification ≠ Registry。
2. Requirement ≠ Scenario。
3. Scenario ≠ Assertion。
4. Assertion ≠ Evidence。
5. Evidence ≠ Decision。
6. scenario count ≠ coverage。
7. code coverage ≠ requirement coverage。
8. requirement coverage ≠ risk coverage。
9. happy path ≠ recovery。
10. UI coverage ≠ backend authority。
11. old scenario ≠ new requirement coverage。
12. fixture state ≠ tested transition。
13. defect fixed ≠ regression coverage。
14. every production-critical requirement有稳定ID。
15. every Q0有acceptance obligation。
16. every required obligation有active scenario。
17. every required scenario反向映射requirements。
18. every blocking assertion映射requirement。
19. required scenario有evidence。
20. evidence绑定scenario/version/assertion。
21. scenario声明behavior under test。
22. scenario声明fixture-preconditioned behavior。
23. fixture-precondition不计覆盖。
24. scenario risk class完成。
25. scenario group/category完成。
26. failure semantics完成。
27. environment requirements完成。
28. determinism policy完成。
29. non-waivable声明完成。
30. scenario versioning完成。
31. requirement version change触发impact。
32. retired requirement历史可查。
33. retired scenario历史可查。
34. new Q0 requirement阻断未覆盖release。
35. missing Q0 trace不PASS。
36. machine-verifiable requirement不用manual替代。
37. AI不能declare covered。
38. SYSTEM不能waive Q0。
39. cross-module defect触发trace review。
40. incident missing path creates debt/gap。
41. coverage deterministic。
42. RequirementRegistry完成。
43. FormalRequirement model完成。
44. stable requirement IDs完成。
45. requirement versions/statuses完成。
46. categories完成。
47. risk classes完成。
48. acceptance obligation完成。
49. Q0 defaults完成。
50. requirement hash完成。
51. registry version/hash完成。
52. immutable registry完成。
53. source section refs完成。
54. ScenarioCatalog完成。
55. ScenarioDefinition完成。
56. scenario statuses完成。
57. active-only coverage完成。
58. scenario IDs/version完成。
59. groups完成。
60. ScenarioBoundary完成。
61. boundary mandatory。
62. fixture bypass detection完成。
63. explicit requirement refs完成。
64. no wildcard coverage。
65. AssertionContract完成。
66. stable assertion IDs完成。
67. assertion types完成。
68. authority source完成。
69. blocking assertions完成。
70. EvidenceContract完成。
71. evidence types完成。
72. RequirementScenarioTrace完成。
73. coverage modes完成。
74. AssertionEvidenceTrace完成。
75. forward/reverse trace完成。
76. coverage statuses完成。
77. COVERED语义完成。
78. partial/missing/stale/indeterminate完成。
79. no percentage gate完成。
80. Q0 coverage rule完成。
81. Q1 coverage rule完成。
82. CoverageGap完成。
83. gap types完成。
84. FIXTURE_BYPASS完成。
85. gap statuses完成。
86. Q0 gaps non-waivable完成。
87. CoverageException完成。
88. ChangeImpactAnalysis完成。
89. change types完成。
90. spec/requirement/scenario/fixture/fake/schema/API impact完成。
91. machine-assisted impact graph完成。
92. Human semantic review保留。
93. requirement examples完成。
94. completeness dimensions完成。
95. ScenarioCoverageDeclaration完成。
96. explicit not-covered完成。
97. direct/supporting semantics完成。
98. scenario ownership完成。
99. review triggers完成。
100. flaky scenario governance完成。
101. no rerun-until-green。
102. core required deterministic。
103. assertion quality rules完成。
104. exact financial assertion semantics完成。
105. temporal/no-side-effect assertions完成。
106. evidence applicability完成。
107. no old artifact evidence reuse。
108. requirement version stale logic完成。
109. ReleaseCoverageGate完成。
110. coverage gate vs execution gate分离。
111. both gates required。
112. registry drift detection完成。
113. source document hashes完成。
114. AI assist only完成。
115. registry completeness Human review完成。
116. AcceptanceDebt完成。
117. Q0/Q1/Q2 debt semantics完成。
118. DefectRegressionTrace完成。
119. IncidentRegressionTrace完成。
120. postmortem integration完成。
121. scenario split/merge history完成。
122. catalog validation完成。
123. registry validation完成。
124. trace graph validation完成。
125. automatic gap generation完成。
126. automatic impact generation完成。
127. release binding完成。
128. frontend Traceability page完成。
129. requirement view完成。
130. scenario view完成。
131. matrix view完成。
132. no score完成。
133. gap/impact/defect views完成。
134. RBAC完成。
135. Human-only registry/exception完成。
136. SYSTEM read/calc only完成。
137. AI boundary完成。
138. persistence完成。
139. no runtime scenario editing。
140. audit完成。
141. retention完成。
142. historical traceability完成。
143. no retroactive rewrite。
144. current re-evaluation完成。
145. minimum scenario catalog登记完成。
146. GROUP-A traceability完成。
147. GROUP-B traceability完成。
148. GROUP-C traceability完成。
149. GROUP-D traceability完成。
150. GROUP-E traceability完成。
151. GROUP-F traceability完成。
152. GROUP-G UI scenarios完成。
153. core trading requirement mapping完成。
154. recovery mapping完成。
155. research mapping完成。
156. governance mapping完成。
157. Go-Live mapping完成。
158. DR mapping完成。
159. spec change checklist完成。
160. defect review checklist完成。
161. debt checklist完成。
162. CoverageReport完成。
163. counts not score完成。
164. JSON/Markdown reports完成。
165. ReleaseCandidate evidence refs完成。
166. 12P integration完成。
167. 12K integration完成。
168. 12O/12D integration完成。
169. 12E/12N/12G/13B integration完成。
170. no silent fixture/fake updates。
171. test layer mapping optional完成。
172. critical UI dual backend/UI coverage完成。
173. security backend deny完成。
174. data integrity authority assertion完成。
175. time controlled evidence完成。
176. DR actual restore evidence完成。
177. supply chain runtime digest evidence完成。
178. blocking assertion evidence completeness完成。
179. missing evidence → INDETERMINATE。
180. tamper handling完成。
181. API完成。
182. no mark-covered API。
183. derived coverage完成。
184. exceptions do not rewrite status。
185. change impact preview完成。
186. PR/main/release CI layering完成。
187. formal docs changes trigger validation。
188. no docs-only shortcut。
189. registry/catalog publication完成。
190. no runtime hot edit。
191. build artifacts生成完成。
192. canonical hashing完成。
193. metrics完成。
194. no requirement ID metric labels。
195. alerts完成。
196. runbooks全部生成。
197. implementation tasks完成。
198. registry tests完成。
199. catalog tests完成。
200. boundary tests完成。
201. coverage tests完成。
202. coverage gate tests完成。
203. impact tests完成。
204. defect regression tests完成。
205. incident regression tests完成。
206. historical trace tests完成。
207. new registry vs old release tests完成。
208. no mark-covered route test完成。
209. AI boundary tests完成。
210. exception tests完成。
211. report tests完成。
212. release binding tests完成。
213. Architecture Tests完成。
214. frontend tests完成。
215. persistence tests完成。
216. no graph DB requirement。
217. Q0/Q1 phased extraction完成。
218. active Q0 registry complete before production release。
219. RegistryReview完成。
220. COMPLETE_FOR_Q0 gate完成。
221. Markdown remains upstream source of truth。
222. registry is derivative, not replacement。
223. Markdown/registry conflict invalidates registry。
224. spec revision updates registry。
225. no silent requirement rewrite。
226. `mvn test`通过。
227. `mvn verify`通过。
228. metadata validation通过。
229. coverage gate validation通过。

---

# 323. Final Constraint

QSP System Acceptance Traceability 必须始终遵循：

```text
Formal Markdown Spec
→ FormalRequirement
→ RequirementRegistryVersion
→ AcceptanceObligation
→ ScenarioDefinition
→ ScenarioBoundary
→ ScenarioAssertion
→ EvidenceContract
→ AcceptanceRun Evidence
→ RequirementScenarioTrace
→ CoverageStatus
→ ReleaseCoverageGate
```

缺陷闭环必须：

```text
Defect / Incident
→ violated Requirement
→ coverage review
→ scenario/assertion/fixture/fault update
→ new Acceptance Run
→ evidence
→ regression trace
```

规格变化必须：

```text
Spec Change
→ Requirement Change
→ Trace becomes STALE
→ Change Impact
→ Scenario Review
→ Required Rerun
→ New Evidence
```

绝不：

```text
“有很多E2E测试”
→ assume all critical requirements are covered
```

绝不：

```text
fixture pre-created behavior
→ count that transition as tested
```

绝不：

```text
Scenario PASS
→ assume new requirement version is still covered
```

绝不：

```text
95% coverage
→ waive one missing Q0 safety requirement
```

绝不：

```text
UI green
→ claim backend authority requirement covered
```

绝不：

```text
AI suggestion
→ mark requirement covered
```

绝不：

```text
production incident fixed
→ skip regression scenario review
```

绝不：

```text
spec changed
→ keep old acceptance catalog silently
```

绝不：

```text
retire requirement/scenario
→ erase historical release trace
```

必须始终成立：

```text
FormalRequirement
= stable testable requirement identity

RequirementRegistry
= versioned machine-readable derivative of formal specs

AcceptanceObligation
= what level/type of verification a requirement requires

ScenarioDefinition
= executable system acceptance contract

ScenarioBoundary
= exact behavior tested vs fixture-preconditioned

ScenarioAssertion
= machine-verifiable proof statement

EvidenceContract
= required proof material

RequirementScenarioTrace
= semantic coverage relationship

CoverageGap
= explicit missing/stale/incomplete verification obligation

ChangeImpactAnalysis
= deterministic affected-scenario discovery aid

DefectRegressionTrace
= permanent defect-to-regression closure

ReleaseCoverageGate
= proof that required formal obligations are represented and evidenced

SystemAcceptanceGate
= proof that required scenarios actually executed successfully
```

只有当 QSP 能明确回答：

```text
QSP-10C里“UNKNOWN Order不得盲目重试”到底由哪个Scenario证明？
这个Scenario里的哪些Assertion分别证明UNKNOWN、reservation、same clientOrderId和zero second submit？
这些Assertion最终引用了哪次Acceptance Run里的什么Evidence？
BUY场景里哪些状态是Fixture预置，哪些才是Scenario真正跑出来的？
某条Q0 requirement升级版本后，哪些旧Scenario自动变成STALE？
某个Position schema变化后，哪些Acceptance场景必须重跑？
某个Production Incident为什么没有在验收阶段发现，是Scenario缺失、Fixture不真实还是Assertion太弱？
当前ReleaseCandidate是否存在任何Q0 CoverageGap？
旧Release当年是依据哪版Requirement Registry和Scenario Catalog通过的？
```

QSP 才真正拥有从“正式设计文档”到“可执行系统验收证据”的闭环，而不是把测试文件数量当作系统安全性的替代品。
