# QSP-15L M9 Promotion Governance Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M9 — Promotion Governance`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Modules**: `evolution`, `strategy`, `portfolio`, `trading`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 将 M8 形成的 immutable `PromotionEvidenceSnapshot` 经过版本化 Promotion Gate、显式 Human Approval、final pre-commit revalidation 与原子 Champion Switch，建立 Candidate/Shadow Version 到 Champion 的正式治理链，同时保证 Existing Position origin、并发一致性、Rollback 历史与 Live Activation 完全分离  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05C-Trade-Eligibility与Trading-Intent-v1.0.md`
> - `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`
> - `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-12M-Time-Synchronization与Clock-Governance-v1.0.md`
> - `QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15K-M8-Shadow-Evaluation-Execution-Spec-v1.0.md`
> **Entry Condition**: M8 已 `ACCEPTED`；PromotionEvidenceSnapshot、ShadowEvaluation、Backtest/Walk-Forward/Robustness lineage 可被精确解析并验证 hash  
> **Hard Safety Condition**: M9 不实现、不开启、也不间接触发 Live Trading。Champion Switch 不得调用 Exchange、不得改变 LiveTradingControl、不得 ARM Guard、不得 submit/cancel Order。  
> **Identity Boundary**: M9 只实现 Promotion 所需的 actor/authorization **domain/application contract 与 Human-only hard ceiling**。OIDC、正式 RBAC、AuditActorSnapshot 等完整生产身份体系在 M10 实现。M9 production adapter 在 M10 接入前必须 fail closed；测试/本地开发可使用显式 test/dev Human actor fixture，但不得成为 production authentication substitute。  
> **Important**: `Evidence → Gate → Request → Human Approval → Champion Switch` 是五个不同的治理概念。即使 V1 后端采用一次显式 Human Approval command 在一个本地 PostgreSQL transaction 内同时落 Approval + Champion Switch，领域事实仍必须分别建模、分别 hash、分别审计。

---

# 1. Objective

M9 正式实现：

```text
PromotionEvidenceSnapshot
→ PromotionGatePolicy
→ PromotionGateEvaluation
→ PromotionRequest
→ explicit Human Approval
→ final pre-commit revalidation
→ atomic Champion Switch
→ ChampionLifecycleRecord
→ ChampionPromotedEvent
```

已有 Champion 时：

```text
old CHAMPION
→ RETIRED

target SHADOW
→ CHAMPION
```

必须原子发生。

首次 Champion：

```text
null
→ target SHADOW
→ CHAMPION
```

同时必须支持受控 Rollback：

```text
current Champion
→ explicit RollbackRequest
→ Human Approval
→ previously-Champion RETIRED target
→ atomic Champion Switch
```

但 M9 永远不做：

```text
Champion
→ Live Enabled
```

---

# 2. Fundamental Separation

必须永久成立：

```text
PromotionEvidenceSnapshot
≠ PromotionGateEvaluation

PromotionGateEvaluation
≠ PromotionRequest

PromotionRequest
≠ Human Approval

Human Approval
≠ Champion Lifecycle Fact

Champion Switch
≠ Live Activation

Gate ELIGIBLE
≠ Approved

Approval
≠ Guaranteed Switch Until Transaction Commits

Champion
≠ Guaranteed Profitable

Champion
≠ Live Enabled

Champion
≠ Account Reconciled

Champion
≠ Exchange Connected

Champion
≠ Capital Available

Champion
≠ Latest StrategyVersion

Promotion
≠ Position Migration

Promotion
≠ Portfolio Reset

Promotion
≠ Signal Trigger

ChampionPromotedEvent
≠ BUY_TRIGGER

RETIRED
≠ Runtime Deleted

RETIRED
≠ Existing Positions Abandoned

Rollback
≠ Database Undo

Rollback
≠ History Deletion

Rollback
≠ Reusing Old Approval

Rollback
≠ New Promotion Evidence

Authorization
≠ Gate Eligibility

Human Comment
≠ Deterministic Gate Input

Cache
≠ Champion Source Of Truth

Concurrent Approval
≠ Multiple Champions

Evidence Age Failure
≠ Research Fact Rewrite

Stale Request
≠ Auto-Retarget To New Champion
```

---

# 3. Core Governance Chain

正式：

```text
immutable PromotionEvidenceSnapshot
+
immutable PromotionGatePolicy
+
resolved evaluation context
→ deterministic GateEvaluation
```

只有：

```text
GateEvaluation.status = ELIGIBLE
```

才可以：

```text
create PENDING_APPROVAL PromotionRequest
```

然后：

```text
explicit HUMAN approval
→ lock Strategy scope
→ re-read current Champion
→ revalidate exact request/evidence/policy/target
→ atomic switch
→ append lifecycle history
→ after-commit event
```

---

# 4. M9 Scope

实现：

```text
PromotionGatePolicy
PromotionGateCheck
PromotionGateEvaluation
Gate evaluation context
Evidence compatibility validation
Evidence age policy
Runtime revision compatibility

PromotionRequest
immutable request core
expected Champion snapshot
request status machine
requestCoreHash
active-request uniqueness
stale detection
reject / cancel

PromotionActorContext contract
PromotionAuthorizationService port
Human-only approval hard ceiling
PromotionApprovalPolicy
PromotionApproval
approvalHash
final pre-commit revalidation

Strategy championVersionId
championRevision
one-Champion DB invariant
Strategy-scope locking
atomic Champion Switch
PromotionExecution
ChampionSwitchResult
ChampionPromotedEvent
cache invalidation semantics

RETIRED behavior
Position-origin preservation
in-flight evaluation/admission semantics
new Champion Signal-state initialization

ChampionLifecycleRecord
append-only lifecycle history
hash chain

Champion rollback
ChampionRollbackPolicy
RollbackRequest
RollbackApproval
RollbackExecution
ChampionRolledBackEvent

public APIs
read projections
idempotency
optimistic concurrency
observability
tests
```

---

# 5. Non-Goals

M9 不实现：

```text
OIDC provider
production SSO
full RBAC role administration
secret management
credential profiles
account reconciliation
LiveTradingControl
ProductionSideEffectGuard
OperationalRestriction
Kill Switch
Live Risk Limits
Binance private API
LiveExecutionGateway
private user stream
real Order submit
real cancel
real Fill reconciliation
production readiness aggregation
AI strategy mutation
AI approval
multi-Champion allocation
strategy ensemble routing
automatic regime-based Champion switching
automatic promotion
```

这些属于 M10/M11/M12 或后续治理。

---

# 6. M9 Work Units

正式：

```text
M9-W01 Promotion Gate Policy / Evaluation
M9-W02 Promotion Request / Staleness / Idempotency
M9-W03 Actor / Authorization Contract / Human Approval
M9-W04 Atomic Champion Switch
M9-W05 Position-Origin / Runtime Compatibility
M9-W06 Champion Lifecycle History / Events
M9-W07 Rollback Governance
M9-W08 Query / API / Observability
M9-W09 Concurrency / Recovery / Full Acceptance
M9-EXIT-B01 Milestone Exit Review
```

---

# 7. Recommended Batch Plan

```text
M9-W01-B01 PromotionGatePolicy
M9-W01-B02 Gate Checks / Evidence Compatibility
M9-W01-B03 Gate Evaluation / Hash

M9-W02-B01 PromotionRequest / Core Hash
M9-W02-B02 Active Uniqueness / Expected Champion
M9-W02-B03 Stale / Reject / Cancel

M9-W03-B01 Actor Contract / Deny-All Production Adapter
M9-W03-B02 Authorization Port
M9-W03-B03 Approval Policy / Approval Hash

M9-W04-B01 Strategy Champion Pointer / Revision
M9-W04-B02 DB One-Champion Constraint / Locking
M9-W04-B03 Approve + Revalidate + Atomic Switch

M9-W05-B01 RETIRED Entry/Exit Rules
M9-W05-B02 In-Flight Evaluation / Admission
M9-W05-B03 Signal Scope / First Observation Semantics

M9-W06-B01 PromotionExecution / SwitchResult
M9-W06-B02 Lifecycle Record / Hash Chain
M9-W06-B03 Transactional Outbox / Cache Invalidation

M9-W07-B01 Rollback Policy / Request
M9-W07-B02 Human Approval / Atomic Rollback
M9-W07-B03 Rollback History / Events

M9-W08-B01 Public Commands / Queries
M9-W08-B02 Read Projections / Frontend Contract
M9-W08-B03 Metrics / Logs

M9-W09-B01 Concurrent Promotion Tests
M9-W09-B02 Idempotency / Failure Matrix
M9-W09-B03 End-to-End Promotion / Rollback Acceptance

M9-EXIT-B01
```

---

# 8. Risk Classification

```text
W01 = R3
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R2
W09 = R3
EXIT = R2
```

最关键风险：

```text
stale evidence promotes wrong version
AI/SYSTEM approves production promotion
two concurrent requests create inconsistent Champion state
old Champion positions rebound to new version
retirement blocks legitimate exits
promotion auto-cancels admitted Orders
new Champion inherits old Signal State and creates false BUY_TRIGGER
rollback deletes/reconstructs history
Champion event accidentally enables Live
cache becomes source of truth
```

---

# 9. Module Ownership

Promotion governance主要属于：

```text
evolution
```

Strategy lifecycle mutation通过：

```text
strategy.api
```

或 evolution/strategy 正式 integration boundary 完成。

不得：

```text
evolution → strategy.internal repository
```

如果 atomic Champion switch 必须在 Strategy aggregate 内实现，则：

```text
evolution application
→ strategy.api ChampionLifecycleService
```

由 Strategy module 自己保护：

```text
one-Champion
status transitions
pointer/revision
```

---

# 10. Package Shape

建议：

```text
com.qsp.evolution/
├── api/
│   ├── PromotionCommandService.java
│   ├── PromotionQueryService.java
│   ├── ChampionLifecycleQueryService.java
│   └── ...
├── application/
│   ├── PromotionGateService.java
│   ├── PromotionRequestService.java
│   ├── PromotionApprovalService.java
│   ├── ChampionPromotionService.java
│   ├── ChampionRollbackService.java
│   └── ...
├── domain/
│   ├── promotion/
│   ├── approval/
│   ├── rollback/
│   └── lifecycle/
└── internal/
    ├── persistence/
    └── web/
```

Strategy module至少提供：

```text
ChampionLifecyclePort / Service
resolveChampion
lockAndSwitchChampion
validateTargetLifecycle
```

不要公开 internal repository。

---

# 11. M9-W01 — PromotionGatePolicy

`PromotionGatePolicy` 至少：

```text
promotionGatePolicyId
version
evidenceSchemaVersion
allowedSourceStatus
requireBacktestEvidence
requireWalkForwardEvidence
requireRobustnessPass
requireShadowEvidence
requireShadowPass
requireComparator
maximumEvidenceAge nullable
requireRuntimeRevisionMatch
requireStrategyDefinitionHashMatch
requireConfigHashMatch
requireNoNewerChampionAtApproval
approvalPolicy
schemaVersion
policyHash
createdAt
immutable
```

---

# 12. Policy Is Immutable

任何规则变化：

```text
new policy version
```

禁止：

```text
UPDATE existing policy_json
```

改变历史意义。

---

# 13. Policy Hash

canonical SHA-256。

必须覆盖所有结果相关字段。

排除：

```text
UUID
createdAt
display label
database sequence
```

---

# 14. ApprovalPolicy

至少：

```text
requiredHumanApprovals
requireDistinctRequesterAndApprover
requireDistinctApprovers
approvalExpiry nullable
```

V1正式：

```text
requiredHumanApprovals = 1
```

不实现复杂quorum。

---

# 15. Production Policy Default

在未来M10 production identity接入后推荐：

```text
requiredHumanApprovals = 1
requireDistinctRequesterAndApprover = true
```

---

# 16. Local/Test Policy

允许：

```text
requireDistinctRequesterAndApprover = false
```

但actor仍必须：

```text
HUMAN
```

---

# 17. Gate Purpose

Gate只回答：

```text
“这个冻结 PromotionEvidenceSnapshot
是否满足这个精确版本 PromotionGatePolicy？”
```

不回答：

```text
未来是否赚钱？
现在是否适合Live？
账户是否Ready？
```

---

# 18. Gate Does Not Recompute Research

禁止重新实现：

```text
Backtest PnL
Walk-Forward OOS aggregation
Shadow drawdown
Shadow sufficiency formulas
```

Gate读取：

```text
immutable evidence identity/hash/status
```

---

# 19. Default V1 Evidence Chain

推荐policy要求：

```text
Target StrategyVersion.status = SHADOW
PromotionEvidenceSnapshot exists
Backtest evidence exists
Walk-Forward evidence exists
Robustness Evaluation exists and PASS
Shadow evidence exists
ShadowEvaluation = PASS
all required hashes resolve
Strategy definition hash matches
Config hash matches
Runtime revision policy matches
```

Comparator是否要求：

```text
policy configuration
```

---

# 20. Missing Required Evidence

是：

```text
INELIGIBLE
```

例如：

```text
required WalkForward missing
```

---

# 21. Corrupt Evidence

例如：

```text
evidenceHash mismatch
source hash mismatch
unresolvable evidence source
```

是：

```text
INDETERMINATE
```

---

# 22. Shadow INDETERMINATE

V1 requiredShadowPass=true 时：

```text
ShadowEvaluation INDETERMINATE
→ Gate INELIGIBLE
```

因为required PASS没有满足。

如果原因是：

```text
source/hash integrity corruption
```

Gate可：

```text
INDETERMINATE
```

---

# 23. Gate Status

正式：

```text
ELIGIBLE
INELIGIBLE
INDETERMINATE
```

---

# 24. ELIGIBLE

只意味着：

```text
all required gate checks pass
```

不意味着：

```text
approved
executed
Champion
Live
```

---

# 25. PromotionGateCheck

至少：

```text
checkCode
category
status
actualValue
expectedValue
sourceRef
sourceHash
messageCode
```

---

# 26. Check Status

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 27. Evidence Identity Checks

至少：

```text
strategyId
strategyVersionId
strategyDefinitionHash
configSnapshotId
configHash
runtimeCodeRevision
evidenceSchemaVersion
```

---

# 28. Research Lineage Checks

按policy：

```text
Backtest ref/hash
WalkForward ref/hash
Robustness ref/hash/status
ShadowCampaign ref/hash
ShadowRun ref/hash
ShadowMetric ref/hash
ShadowEvaluation ref/hash/status
Comparator ref/hash if required
```

---

# 29. Strategy Definition Match

```text
Evidence.strategyDefinitionHash
=
Target immutable StrategyVersion.definitionHash
```

否则：

```text
INDETERMINATE
PROMOTION_STRATEGY_DEFINITION_HASH_MISMATCH
```

因为这代表immutable invariant或lineage损坏。

---

# 30. Config Hash Match

同理：

```text
Evidence.configHash
=
Target ConfigSnapshot.configHash
```

---

# 31. Runtime Revision Policy

如果：

```text
requireRuntimeRevisionMatch=true
```

必须比较：

```text
Evidence.runtimeCodeRevision
```

和正式：

```text
current executable Runtime revision
```

---

# 32. Runtime Evaluation Context

为避免把动态环境隐藏在“纯函数”之外，Gate service必须显式构造：

```text
PromotionGateEvaluationContext
├── runtimeRevision
├── evidenceAgeAsOf nullable
└── contextHash
```

只有policy实际使用这些动态项时才进入check facts。

---

# 33. Gate Determinism

必须：

```text
same Evidence
+ same Policy
+ same resolved GateEvaluationContext
→ same checks
→ same status
→ same reason codes
→ same evaluationHash
```

---

# 34. Evidence Age

若：

```text
maximumEvidenceAge != null
```

Gate检查：

```text
evidenceAgeAsOf - evidenceReferenceTime
<= maximumEvidenceAge
```

---

# 35. Evidence Reference Time

V1：

```text
PromotionEvidenceSnapshot.createdAt
```

未来若改为：

```text
latest source event time
```

必须新policy/schema语义。

---

# 36. QspClock

Gate/application使用：

```text
QspClock
```

禁止：

```java
Instant.now()
```

散落。

---

# 37. Gate Evaluation

至少：

```text
promotionGateEvaluationId
promotionEvidenceSnapshotId
evidenceHash
strategyId
strategyVersionId
promotionGatePolicyId
policyHash
evaluationContextHash
checks
status
primaryReasonCode
reasonCodes
evaluationHash
evaluatedAt
immutable
```

---

# 38. Evaluation Hash

覆盖：

```text
evidenceHash
policyHash
evaluationContextHash if applicable
ordered checks
status
reasonCodes
```

不包含：

```text
evaluation UUID
processing host
thread
```

`evaluatedAt` 不是直接hash字段；时间型规则已经以 canonical check actual facts进入hash。

---

# 39. Gate Dynamic Non-Inputs

以下绝不能决定Gate research eligibility：

```text
current open positions
current Portfolio capital
Live switch
exchange account readiness
market readiness
Guard
Kill Switch
```

这些属于运行/Live治理，而不是Promotion research gate。

---

# 40. Gate Reason Codes

至少：

```text
PROMOTION_GATE_ELIGIBLE
PROMOTION_GATE_INELIGIBLE
PROMOTION_GATE_INDETERMINATE

PROMOTION_EVIDENCE_NOT_FOUND
PROMOTION_EVIDENCE_HASH_MISMATCH
PROMOTION_EVIDENCE_SCHEMA_UNSUPPORTED

PROMOTION_BACKTEST_EVIDENCE_REQUIRED
PROMOTION_WALK_FORWARD_EVIDENCE_REQUIRED
PROMOTION_ROBUSTNESS_EVIDENCE_REQUIRED
PROMOTION_ROBUSTNESS_NOT_PASSED
PROMOTION_SHADOW_EVIDENCE_REQUIRED
PROMOTION_SHADOW_NOT_PASSED
PROMOTION_COMPARATOR_REQUIRED

PROMOTION_STRATEGY_VERSION_NOT_SHADOW
PROMOTION_STRATEGY_ID_MISMATCH
PROMOTION_STRATEGY_DEFINITION_HASH_MISMATCH
PROMOTION_CONFIG_HASH_MISMATCH
PROMOTION_RUNTIME_REVISION_MISMATCH
PROMOTION_EVIDENCE_EXPIRED

PROMOTION_POLICY_NOT_FOUND
PROMOTION_POLICY_HASH_MISMATCH
```

---

# 41. M9-W02 — PromotionRequest

只有：

```text
Gate = ELIGIBLE
```

才允许创建。

---

# 42. PromotionRequest

至少：

```text
promotionRequestId
strategyId
targetStrategyVersionId

promotionEvidenceSnapshotId
evidenceHash

promotionGateEvaluationId
gateEvaluationHash

promotionGatePolicyId
policyHash

expectedCurrentChampionVersionId nullable
expectedCurrentChampionRevision

requestStatus

requestedBy
requestedAt

approvedBy nullable
approvedAt nullable

rejectedBy nullable
rejectedAt nullable

cancelledBy nullable
cancelledAt nullable

executedAt nullable
failureReasonCode nullable

requestCoreHash
rowVersion
```

---

# 43. Immutable Core

创建后不可修改：

```text
strategyId
targetStrategyVersionId
evidence id/hash
gate evaluation id/hash
policy id/hash
expected Champion id
expected Champion revision
requestedBy
requestedAt
requestCoreHash
```

---

# 44. Request Status

正式支持：

```text
PENDING_APPROVAL
APPROVED
REJECTED
CANCELLED
EXECUTING
EXECUTED
FAILED
STALE
```

---

# 45. V1 Durable Happy Path

推荐：

```text
PENDING_APPROVAL
→ explicit approve command
→ same local transaction:
     Approval fact
     final revalidation
     Champion switch
     PromotionExecution
     lifecycle record
     outbox
→ EXECUTED
```

因此：

```text
APPROVED / EXECUTING
```

可以是模型支持但正常成功时短暂/内部状态。

---

# 46. No Editable Draft Request

V1没有：

```text
DRAFT PromotionRequest
```

研究/Review准备可以停留在：

```text
GateEvaluation
```

只有ELIGIBLE才建立正式审批Request。

---

# 47. Request Creation Flow

```text
load PromotionEvidenceSnapshot
→ resolve immutable Policy
→ resolve GateEvaluationContext
→ calculate/persist GateEvaluation
→ if ELIGIBLE:
     read authoritative Strategy Champion pointer/revision
     create PENDING_APPROVAL Request
```

---

# 48. Expected Champion Snapshot

Request创建时保存：

```text
expectedCurrentChampionVersionId
expectedCurrentChampionRevision
```

首次Champion：

```text
versionId=null
revision=0
```

---

# 49. Why Snapshot

例：

```text
A: expected V1 → target V2
B: expected V1 → target V3
```

若B先执行：

```text
V1 → V3
```

A之后不能静默执行：

```text
V3 → V2
```

A必须：

```text
STALE
```

---

# 50. Request Core Hash

至少覆盖：

```text
strategyId
targetStrategyVersionId
evidenceHash
gateEvaluationHash
policyHash
expectedChampionVersionId
expectedChampionRevision
requestedBy.actorId
requestedBy.actorType
requestedAt
schemaVersion
```

---

# 51. New Evidence

若产生新Evidence：

```text
old Request core remains unchanged
```

要使用新Evidence：

```text
cancel/reject old Request
→ new GateEvaluation
→ new PromotionRequest
```

---

# 52. Active Request Uniqueness

同：

```text
targetStrategyVersionId
+ evidenceHash
+ policyHash
```

最多一个active：

```text
PENDING_APPROVAL
APPROVED
EXECUTING
```

可通过：

```text
application validation
+ PostgreSQL partial unique constraint/index
```

---

# 53. STALE

用于：

```text
expected Champion changed
expected Champion revision changed
target lifecycle changed
runtime revision changed under strict policy
evidence expired
evidence/policy/gate hash no longer resolvable
```

---

# 54. STALE Is Terminal

V1：

```text
STALE → no approve
```

必须建立：

```text
new GateEvaluation / Request
```

---

# 55. No Auto Retarget

禁止：

```text
Request expected V1
current V3
→ automatically update expected to V3
```

---

# 56. Rejection

Human/authorized actor：

```text
PENDING_APPROVAL → REJECTED
```

保存：

```text
actor
structured reason
time
optional comment
decisionHash
```

---

# 57. Reject Does Not Retire Target

Target仍：

```text
SHADOW
```

可继续收集新Evidence。

---

# 58. Cancellation

授权actor：

```text
PENDING_APPROVAL → CANCELLED
```

---

# 59. Cannot Cancel Executed

---

# 60. Human Comment

只作审计说明。

禁止：

```text
parse comment
→ drive Gate
→ drive status
```

---

# 61. Workflow Reason Codes

至少：

```text
PROMOTION_REQUEST_NOT_FOUND
PROMOTION_REQUEST_NOT_PENDING
PROMOTION_REQUEST_ALREADY_EXECUTED
PROMOTION_REQUEST_CANCELLED
PROMOTION_REQUEST_REJECTED
PROMOTION_REQUEST_STALE

PROMOTION_TARGET_STATUS_CHANGED
PROMOTION_EXPECTED_CHAMPION_CHANGED
PROMOTION_APPROVAL_ACTOR_NOT_ALLOWED
PROMOTION_APPROVAL_CONFLICT

PROMOTION_CHAMPION_CONFLICT
PROMOTION_ONE_CHAMPION_INVARIANT_VIOLATION
PROMOTION_EXECUTION_FAILED
PROMOTION_IDEMPOTENCY_CONFLICT
```

---

# 62. M9-W03 — Actor Contract

M9需要最小稳定actor语义：

```text
ActorRef
├── actorId
├── actorType
├── displayNameSnapshot nullable
└── authenticationContextRef nullable
```

---

# 63. Actor Types

为了与后续12A兼容，至少：

```text
HUMAN
SYSTEM
AUTOMATION
AI_SESSION
SERVICE
ANONYMOUS
```

不要在evolution模块另造：

```text
PromotionActorType
```

---

# 64. M9 Does Not Implement Identity Provider

M9不实现：

```text
OIDC
session
JWT validation product integration
role administration
```

---

# 65. PromotionActorContext

application port：

```java
ActorRef currentActor();
```

---

# 66. PromotionAuthorizationService

port语义至少：

```text
canRequestPromotion
canApprovePromotion
canRejectPromotion
canCancelPromotion

canRequestRollback
canApproveRollback
canRejectRollback
canCancelRollback
```

---

# 67. Production Before M10

在正式M10 OIDC/RBAC adapter接入前：

```text
production authorization adapter
=
DENY ALL mutation
```

这样M9不会因为“安全以后补”形成临时production authority。

---

# 68. Test / Local Fixture

测试与明确local/dev profile可以使用：

```text
ExplicitTestHumanActorProvider
```

但必须：

```text
not load in production
```

---

# 69. Human Approval Hard Ceiling

V1 approve：

```text
actorType MUST = HUMAN
```

---

# 70. AI Cannot Approve

以下全部拒绝：

```text
AI_SESSION
AUTOMATION
SYSTEM
SERVICE
ANONYMOUS
```

---

# 71. SYSTEM Capability

SYSTEM可以：

```text
evaluate Gate
detect stale
emit operational audit
```

不能：

```text
approve Champion switch
```

---

# 72. Approval Semantics

表示：

```text
“我批准执行这个精确 PromotionRequest，
它绑定精确 Evidence、Policy、Gate、Target、
Expected Champion。”
```

不是：

```text
“以后这个 Strategy 可以自动promotion”
```

---

# 73. PromotionApproval

至少：

```text
promotionApprovalId
promotionRequestId
actorId
actorType
approvedAt
requestCoreHash
approvalComment nullable
approvalHash
immutable
```

---

# 74. Approval Hash

覆盖：

```text
promotionRequestId
requestCoreHash
actorId
actorType
approvedAt
normalized comment if included
```

---

# 75. Distinct Requester / Approver

由：

```text
PromotionApprovalPolicy
```

决定。

production推荐：

```text
true
```

---

# 76. Authorization Is Not Evidence

必须分别判断：

```text
Gate ELIGIBLE?
Actor authorized?
Actor HUMAN?
Requester/Approver policy satisfied?
```

任何一个失败都不能执行。

---

# 77. M9-W04 — Strategy Champion State

Strategy aggregate新增/确认：

```text
championVersionId nullable
championRevision BIGINT
```

---

# 78. Initial State

```text
championVersionId = null
championRevision = 0
```

---

# 79. Every Successful Switch

```text
championRevision += 1
```

失败不增加。

---

# 80. One Champion Per Strategy

DB最终保护：

```sql
CREATE UNIQUE INDEX uq_strategy_one_champion
ON strategy_version(strategy_id)
WHERE status = 'CHAMPION';
```

如果现有schema命名不同，按实际迁移adapt。

---

# 81. Pointer Consistency

必须：

```text
strategy.championVersionId
=
the single StrategyVersion(status=CHAMPION)
```

或两者都无Champion。

---

# 82. Source Of Truth

```text
PostgreSQL
```

---

# 83. Cache

可选。

如果有Redis/cache：

```text
performance only
```

---

# 84. Cache Failure

不得回滚已commit Promotion。

---

# 85. Stale Cache Safety

即使旧Champion被cache错误返回：

```text
TradeEligibility / lifecycle check
```

仍必须发现：

```text
RETIRED cannot OPEN_POSITION
```

---

# 86. Lock Scope

Promotion transaction锁：

```text
Strategy aggregate / strategy row
```

推荐：

```sql
SELECT ... FOR UPDATE
```

不能只锁target version。

---

# 87. Atomic Switch

事务内：

```text
lock Strategy
→ re-read Champion pointer/revision
→ verify expected Champion
→ re-read target StrategyVersion
→ verify target SHADOW
→ verify request/evidence/gate/policy
→ verify Human approval policy
→ old Champion CHAMPION → RETIRED if present
→ target SHADOW → CHAMPION
→ update championVersionId
→ championRevision + 1
→ persist PromotionApproval
→ persist PromotionExecution
→ append ChampionLifecycleRecord
→ persist outbox event
→ Request → EXECUTED
→ commit
```

---

# 88. No External Call In Transaction

禁止：

```text
Binance
AI
email
webhook
deployment
Redis correctness call
remote approval service
```

---

# 89. Final Pre-Commit Revalidation

必须重新验证：

```text
Request still PENDING_APPROVAL
Target still SHADOW
Target same Strategy
Evidence resolvable
Evidence hash unchanged
GateEvaluation resolvable
Gate hash unchanged
Policy resolvable
Policy hash unchanged
expected Champion id unchanged
expected Champion revision unchanged
one-Champion invariant maintainable
Request not stale/rejected/cancelled
runtime revision still compatible if required
evidence age still valid if required
actor still HUMAN
authorization still allows approval
distinct requester rule still satisfied
```

---

# 90. No Research Re-Run

Approval不重新跑：

```text
Backtest
Experiment
Walk-Forward
Shadow
```

只验证immutable identities/hashes/status。

---

# 91. Evidence Age Recheck

若policy配置：

```text
maximumEvidenceAge
```

批准时以：

```text
QspClock.now()
```

重新检查。

---

# 92. Runtime Revision Recheck

strict policy时同样重新检查。

---

# 93. Stale During Approval

如果动态条件改变：

```text
set Request STALE
commit stale fact
return typed stale result
```

不创建Approval，不switch。

---

# 94. Successful V1 Approval

成功命令最终：

```text
Request = EXECUTED
Approval exists
PromotionExecution SUCCEEDED
Champion switched
```

---

# 95. Approval ≠ Separate Network Saga

V1 switch只有本地PostgreSQL状态。

所以不需要：

```text
EXECUTING saga
message broker transaction choreography
```

---

# 96. PromotionExecution

至少：

```text
promotionExecutionId
promotionRequestId
strategyId
targetStrategyVersionId

previousChampionVersionId nullable
newChampionVersionId

previousChampionRevision
newChampionRevision

evidenceHash
gateEvaluationHash
approvalHash

executedBy
executedAt
status
reasonCodes
executionHash
```

---

# 97. Execution Status

V1：

```text
SUCCEEDED
FAILED
```

成功必须与switch同事务。

---

# 98. Failure Audit

如果核心transaction rollback：

不能在该rollback transaction中伪造：

```text
SUCCEEDED
```

需要失败记录时使用独立安全audit path。

---

# 99. ChampionSwitchResult

至少：

```text
strategyId
previousChampionVersionId nullable
newChampionVersionId
previousChampionRevision
newChampionRevision
promotionRequestId
promotionExecutionId
switchedAt
switchHash
```

---

# 100. Execution Hash

覆盖：

```text
requestCoreHash
approvalHash
previous/new champion identity
previous/new revision
evidenceHash
gateEvaluationHash
execution status
reason codes
```

排除：

```text
execution UUID
processing metadata
```

---

# 101. First Champion

必须支持：

```text
previousChampionVersionId = null
previousChampionRevision = 0
newChampionRevision = 1
```

---

# 102. Ordinary Promotion Transition

只允许：

```text
SHADOW → CHAMPION
```

---

# 103. Direct CANDIDATE Promotion

禁止：

```text
CANDIDATE → CHAMPION
DRAFT → CHAMPION
```

---

# 104. Ordinary RETIRED Promotion

禁止：

```text
RETIRED → CHAMPION
```

唯一例外：

```text
Rollback use case
```

---

# 105. M9-W05 — RETIRED Semantics

`RETIRED` 表示：

```text
cannot open new Position
must continue managing existing Positions
```

---

# 106. RETIRED Is Not Runtime Disabled

旧Position仍需要：

```text
origin StrategyVersion
origin ExitDefinition
```

---

# 107. Existing Position Ownership

Champion Switch绝不修改：

```text
Position.strategyVersionId
```

---

# 108. Existing Position Exit

旧Version：

```text
RETIRED
```

仍可：

```text
CLOSE_POSITION
```

其自己拥有的Position。

---

# 109. New Entry

RETIRED：

```text
OPEN_POSITION
→ STRATEGY_NOT_EXECUTABLE
```

---

# 110. In-Flight Evaluation

一次Evaluation开始时解析版本。

例：

```text
E starts with V1
Promotion V1→V2
E finishes using V1 StrategyRuntime
```

禁止运行中hot switch。

---

# 111. BUY Decision Before Admission

如果：

```text
V1 BUY Decision exists
not admitted yet
Promotion makes V1 RETIRED
```

之后admission：

```text
reject OPEN_POSITION
```

---

# 112. Already Admitted Entry

如果：

```text
TradeAdmission committed
Order lifecycle started
```

Promotion不自动：

```text
cancel Order
release reservation
rewrite Position version
```

该交易按原Trading/Execution recovery规则收敛。

---

# 113. Why

自动取消会破坏：

```text
idempotency
UNKNOWN recovery
partial-fill consistency
future Live semantics
```

---

# 114. Pending Old Exit

继续。

Promotion不等待：

```text
old Position count = 0
```

---

# 115. Multiple Generations

合法：

```text
V1 RETIRED open Position
V2 RETIRED open Position
V3 CHAMPION open Position
```

---

# 116. Position Limit

仍按Portfolio全部active positions算。

不能promotion后：

```text
reset activePositionCount
```

---

# 117. Capital

Promotion不：

```text
reset capital
reset realizedPnL
create new Portfolio
restore initial capital
```

---

# 118. Signal State

Champion Switch不复制：

```text
old Champion Signal State
Shadow Signal State
Paper Signal State
```

到新Champion Live scope。

---

# 119. New Champion First Observation

如果Live Signal State没有baseline：

```text
first observation
→ baseline
→ edge NONE
```

即使：

```text
signal = GREEN
```

也不立即BUY_TRIGGER。

---

# 120. Champion Event Is Not Trade Signal

```text
ChampionPromotedEvent
≠ SignalEdge
≠ StrategyDecision
≠ TradingIntent
```

---

# 121. Promotion During Market Recovery

允许治理切换。

但未来Live new BUY仍可被：

```text
Market readiness
```

阻止。

---

# 122. Promotion During NO_CAPITAL

允许。

NO_CAPITAL只阻止新BUY。

---

# 123. M9-W06 — Lifecycle Record

append-only：

```text
ChampionLifecycleRecord
├── lifecycleRecordId
├── strategyId
├── sequence
├── eventType
├── fromVersionId nullable
├── toVersionId
├── championRevision
├── sourceRequestType
├── sourceRequestId
├── actorId
├── actorType
├── reasonCode
├── occurredAt
├── previousRecordHash nullable
└── recordHash
```

---

# 124. Event Types

V1：

```text
PROMOTED
ROLLED_BACK
```

---

# 125. Sequence

每Strategy：

```text
1,2,3,...
```

单调。

---

# 126. Hash Chain

推荐：

```text
recordHash includes previousRecordHash
```

用于检测历史意外修改。

不是数字签名。

---

# 127. No Hard Delete

禁止hard delete：

```text
PromotionGatePolicy if referenced
PromotionGateEvaluation
PromotionRequest
PromotionApproval
PromotionExecution
RollbackRequest
RollbackApproval
RollbackExecution
ChampionLifecycleRecord
```

---

# 128. Referenced StrategyVersion

被：

```text
Evidence
Promotion
Lifecycle
Position
```

引用后不得hard delete。

---

# 129. ChampionPromotedEvent

after commit：

```text
eventId
strategyId
previousChampionVersionId nullable
newChampionVersionId
championRevision
promotionRequestId
promotionExecutionId
evidenceHash
occurredAt
```

---

# 130. Event Delivery

```text
at-least-once
```

consumer幂等。

---

# 131. Event After Commit

消费者只能看见：

```text
committed Champion
```

使用：

```text
transactional outbox
```

或项目统一after-commit机制。

---

# 132. No Live Consumer Side Effect

V1任何consumer禁止：

```text
enable Live
arm Guard
submit Order
```

---

# 133. Strategy Runtime Resolution

未来new evaluation：

```text
strategy.api.resolveChampion(strategyId)
```

---

# 134. PostgreSQL Authority

Runtime不得把：

```text
Redis Champion cache
```

当最终authority。

---

# 135. M9-W07 — Rollback Definition

Rollback不是：

```text
restore DB to yesterday
delete V2 promotion
```

而是：

```text
new explicit Champion Switch
```

---

# 136. Example

```text
V1 CHAMPION
→ promote V2
V1 RETIRED
V2 CHAMPION
→ rollback V1
V2 RETIRED
V1 CHAMPION
```

历史全部保留。

---

# 137. Rollback Target

必须：

```text
same Strategy
previously CHAMPION
currently immutable
valid definition/config
runtime-compatible
not DRAFT
```

---

# 138. Controlled RETIRED → CHAMPION

只允许：

```text
RollbackChampion
```

普通Promotion禁止。

---

# 139. New Approval Required

旧Promotion approval不能用于rollback。

---

# 140. Rollback Evidence

V1不要求重新跑完整研究链。

但必须引用：

```text
previous ChampionLifecycle history
original PromotionEvidence if available
current rollback reason
runtime compatibility result
```

---

# 141. No Fake PromotionEvidence

Rollback不创建虚假的：

```text
new PromotionEvidenceSnapshot
```

---

# 142. ChampionRollbackPolicy

至少检查：

```text
target previously Champion
target immutable
same Strategy
runtime compatible
expected current Champion unchanged
Human approval
authorization
```

---

# 143. RollbackRequest

至少：

```text
rollbackRequestId
strategyId
currentChampionVersionId
targetPreviousChampionVersionId
expectedChampionRevision
rollbackPolicyId
reasonCode
requestedBy
requestedAt
status
requestCoreHash
approvedBy nullable
approvedAt nullable
executionId nullable
rowVersion
```

---

# 144. Rollback Status

```text
PENDING_APPROVAL
REJECTED
CANCELLED
EXECUTED
FAILED
STALE
```

---

# 145. Rollback Approval

必须：

```text
HUMAN
```

同样走authorization和distinct actor policy。

---

# 146. Rollback Atomic Switch

事务：

```text
lock Strategy
→ verify current Champion / revision
→ verify target previous Champion
→ current CHAMPION → RETIRED
→ target RETIRED → CHAMPION
→ championRevision + 1
→ approval
→ rollback execution
→ lifecycle record
→ outbox
→ request EXECUTED
→ commit
```

---

# 147. Rollback Does Not Close Positions

当前Champion已有Positions：

```text
remain owned by current version after it becomes RETIRED
```

---

# 148. Rollback Does Not Migrate Positions

绝不：

```text
Position.strategyVersionId = rollback target
```

---

# 149. Rollback Does Not Reset Portfolio

---

# 150. ChampionRolledBackEvent

至少：

```text
strategyId
fromChampionVersionId
toChampionVersionId
championRevision
rollbackRequestId
reasonCode
occurredAt
```

---

# 151. Rollback Reason Codes

至少：

```text
ROLLBACK_REQUEST_NOT_FOUND
ROLLBACK_TARGET_NOT_FOUND
ROLLBACK_TARGET_NOT_PREVIOUS_CHAMPION
ROLLBACK_TARGET_RUNTIME_INCOMPATIBLE
ROLLBACK_TARGET_STRATEGY_MISMATCH
ROLLBACK_EXPECTED_CHAMPION_CHANGED
ROLLBACK_APPROVAL_ACTOR_NOT_ALLOWED
ROLLBACK_REQUEST_STALE
ROLLBACK_EXECUTION_FAILED
```

Human reasons：

```text
ROLLBACK_LIVE_ANOMALY
ROLLBACK_OPERATIONAL_RISK
ROLLBACK_STRATEGY_REGRESSION
ROLLBACK_EXECUTION_ANOMALY
ROLLBACK_MANUAL_OTHER
```

---

# 152. M9 Idempotency

必须区分：

```text
HTTP command idempotency
PromotionRequest uniqueness
Approval idempotency
PromotionExecution uniqueness
Champion revision uniqueness
Lifecycle sequence uniqueness
Event idempotency
```

---

# 153. Approval Idempotency

逻辑key建议：

```text
promotionRequestId
+ approvalActorId
+ requestCoreHash
```

外部command再带：

```text
commandId
```

---

# 154. Duplicate HTTP

same commandId：

```text
same logical result
```

---

# 155. Duplicate Approval After Success

返回existing成功结果。

不得：

```text
championRevision +1 again
second lifecycle record
second logical event
```

---

# 156. Concurrent Same Request

两个approve：

```text
one executes
one sees EXECUTED
→ idempotent existing result
```

---

# 157. Concurrent Different Requests

同Strategy：

```text
A expected V1 → V2
B expected V1 → V3
```

一个成功后另一个：

```text
STALE
```

---

# 158. Deadlock Discipline

所有Champion-changing事务锁序统一：

```text
Strategy row first
→ target/current StrategyVersion rows in stable order if needed
→ request row
```

不得不同use case不同顺序。

---

# 159. Optimistic Request Revision

commands可要求：

```text
expectedRevision
```

避免UI操作旧Request projection。

---

# 160. Idempotency Does Not Override Staleness

不同业务commandId不能把：

```text
STALE
```

变可批准。

---

# 161. Persistence

建议至少：

```text
promotion_gate_policy
promotion_gate_evaluation
promotion_request
promotion_approval
promotion_execution

champion_lifecycle_record

champion_rollback_policy
champion_rollback_request
champion_rollback_approval
champion_rollback_execution
```

Strategy表增加/确认：

```text
champion_version_id
champion_revision
```

---

# 162. PromotionGatePolicy Table

至少：

```text
id UUID PK
version VARCHAR UNIQUE NOT NULL
evidence_schema_version VARCHAR NOT NULL
policy_json JSONB NOT NULL
policy_hash VARCHAR UNIQUE NOT NULL
created_at TIMESTAMPTZ NOT NULL
immutable BOOLEAN NOT NULL
```

---

# 163. Gate Evaluation Persistence

保存typed：

```text
evidence id/hash
policy id/hash
context hash
status
checks JSONB or normalized children
reason codes
evaluation hash
evaluated_at
```

---

# 164. Request Persistence

必须：

```text
immutable core columns
status
actor refs
decision timestamps
row version
request core hash
```

---

# 165. DB Constraints

至少：

```text
one Champion / strategy
unique lifecycle (strategy_id, sequence)
unique champion revision lifecycle mapping as applicable
unique PromotionExecution per Request
unique Approval logical key
unique active request semantic key where practical
```

---

# 166. No JSON Authority For Champion

Champion pointer/status不能只藏：

```text
JSONB
```

必须typed columns/constraints。

---

# 167. Public API — Gate / Request

建议：

```http
POST /api/v1/promotions/gate-evaluations
POST /api/v1/promotions/requests

GET  /api/v1/promotions/requests
GET  /api/v1/promotions/requests/{requestId}
GET  /api/v1/promotions/requests/{requestId}/gate
GET  /api/v1/promotions/requests/{requestId}/evidence
```

---

# 168. Typed Approval Commands

```http
POST /api/v1/promotions/requests/{id}/approval-requests
POST /api/v1/promotions/requests/{id}/rejection-requests
POST /api/v1/promotions/requests/{id}/cancellation-requests
```

不要generic：

```http
PATCH /promotion/{id}
{"status":"EXECUTED"}
```

---

# 169. Champion Query

```http
GET /api/v1/strategies/{strategyId}/champion
GET /api/v1/strategies/{strategyId}/champion-history
```

---

# 170. Rollback API

```http
POST /api/v1/strategies/{strategyId}/champion-rollback-requests
POST /api/v1/champion-rollbacks/{id}/approval-requests
POST /api/v1/champion-rollbacks/{id}/rejection-requests
POST /api/v1/champion-rollbacks/{id}/cancellation-requests

GET  /api/v1/champion-rollbacks/{id}
```

---

# 171. No Generic Strategy Status Mutation

禁止：

```http
PATCH /api/v1/strategy-versions/{id}
{"status":"CHAMPION"}
```

---

# 172. Command Contract

所有mutation至少：

```text
Idempotency-Key / commandId
expectedRevision where applicable
structured reasonCode where applicable
```

actor由server-side ActorContext解析。

---

# 173. Client Cannot Supply Actor Authority

不得信任：

```json
{"actorType":"HUMAN"}
```

客户端自报。

Actor必须来自：

```text
server ActorContext
```

test fixture除外。

---

# 174. Client Cannot Supply Hash As Authority

客户端可以带：

```text
expected hash
```

用于concurrency check。

但服务端必须从DB重新加载：

```text
authoritative evidence/policy/gate hash
```

---

# 175. GET Side Effects

GET不得：

```text
evaluate Gate
create Request
approve
switch Champion
mark stale
rollback
```

---

# 176. Stale Detector

可由：

```text
command-time revalidation
optional background maintenance
```

标STALE。

但Approval command必须自己最终检查，不能依赖后台job已经跑过。

---

# 177. Frontend Projection — Promotion Detail

至少：

```text
Candidate Identity
StrategyDefinitionHash
ConfigHash
RuntimeRevision

Current Champion
Expected Champion
Expected Champion Revision

Promotion Evidence
Backtest
Walk-Forward
Robustness
Shadow

Gate Policy version/hash
Gate checks
Gate status

Request status
Requester

Approval policy
Approval state

Impact:
  old Champion → RETIRED
  target → CHAMPION
  existing Positions stay with origin
  Live remains unchanged

Execution
Lifecycle history
Audit refs
```

---

# 178. Frontend Must Separate

```text
Validation PASS
Promotion Gate ELIGIBLE
Human Approval
Champion Switch
Live Enabled
```

不能合成一个：

```text
READY / green
```

---

# 179. Approval Confirmation

显式展示：

```text
Strategy
Current Champion
Target Version
Evidence Hash
Gate Policy
Gate Evaluation
Expected Champion Revision

Impact:
- old Champion becomes RETIRED
- target becomes CHAMPION
- existing Positions do NOT migrate
- Live trading is NOT enabled
```

---

# 180. Backend V1 Approval UX Note

虽然Backend V1的显式Human approval command可以在单事务内立即完成Champion switch：

UI仍必须把：

```text
Approval fact
Champion Switch fact
```

分别显示。

按钮/确认文案不得暗示：

```text
approve = enable live
```

---

# 181. STALE UI

禁止Approve。

提示：

```text
Champion/evidence/runtime context changed.
Create a new Promotion Request.
```

---

# 182. Champion History

展示：

```text
sequence
occurredAt
PROMOTED / ROLLED_BACK
fromVersion
toVersion
actor
reason
request/evidence refs
championRevision
recordHash
```

---

# 183. Old Open Positions

展示按：

```text
originating StrategyVersion
```

分组。

---

# 184. Rollback UI

只能选择：

```text
previously Champion immutable versions
```

且明确：

```text
does not close positions
does not migrate positions
does not enable/disable Live
```

---

# 185. No Dark Pattern

不得：

```text
“Approve & Go Live”
```

---

# 186. Observability

至少：

```text
qsp_promotion_gate_evaluations_total{status}
qsp_promotion_requests_total{status}
qsp_promotion_approvals_total{result}
qsp_champion_switch_total{result}
qsp_champion_rollback_total{result}
qsp_promotion_stale_requests_total{reason}
qsp_promotion_gate_duration
qsp_champion_switch_duration
```

---

# 187. Low Cardinality

禁止metrics tags：

```text
strategyId
strategyVersionId
requestId
actorId
evidenceHash
```

---

# 188. Structured Logs

至少：

```text
strategyId
targetStrategyVersionId
previousChampionVersionId
promotionRequestId
promotionGateEvaluationId
promotionExecutionId
policyHash
evidenceHash
gateEvaluationHash
championRevision
actorId
actorType
reasonCode
correlationId
```

---

# 189. Secret Safety

不得log：

```text
token
API key
exchange secret
authorization header
OIDC raw token
```

---

# 190. M9 Test Layers

至少：

```text
Pure Gate Unit
Policy Hash
Evidence Compatibility
Request Domain
Actor/Human Ceiling
PostgreSQL Integration
Concurrency
Strategy Lifecycle Integration
Position-Origin Integration
Idempotency
Rollback
Outbox/Event
Architecture
End-to-End Governance
```

---

# 191. Mandatory Gate Tests

```text
PromotionGatePolicyTest
PromotionGatePolicyHashTest
PromotionGateRequiresEvidenceTest
PromotionGateEvidenceHashMismatchTest
PromotionGateTargetMustBeShadowTest
PromotionGateMissingBacktestTest
PromotionGateMissingWalkForwardTest
PromotionGateRobustnessFailTest
PromotionGateShadowFailTest
PromotionGateShadowIndeterminateTest
PromotionGateComparatorRequiredTest
PromotionGateRuntimeRevisionMatchTest
PromotionGateRuntimeRevisionMismatchTest
PromotionGateDefinitionHashMatchTest
PromotionGateDefinitionHashMismatchTest
PromotionGateConfigHashMatchTest
PromotionGateConfigHashMismatchTest
PromotionGateEvidenceAgeTest
PromotionGateDeterminismTest
PromotionGateDoesNotPromoteTest
```

---

# 192. Gate — Missing Evidence

Policy requires WalkForward。

缺失：

```text
INELIGIBLE
```

---

# 193. Gate — Hash Corrupt

```text
INDETERMINATE
```

---

# 194. Gate — Target Candidate

Target `CANDIDATE`：

```text
INELIGIBLE
PROMOTION_STRATEGY_VERSION_NOT_SHADOW
```

---

# 195. Gate — Shadow Fail

```text
INELIGIBLE
```

---

# 196. Gate — Shadow Indeterminate

required PASS：

```text
INELIGIBLE
```

unless source integrity itself is unresolved, then:

```text
INDETERMINATE
```

---

# 197. Gate — Runtime Drift

strict policy：

```text
Evidence runtime A
Current runtime B
→ INELIGIBLE
```

---

# 198. Gate — Time Determinism

固定QspClock / fixed asOf：

同输入同hash。

---

# 199. Request Tests

```text
PromotionRequestCreationTest
PromotionRequestRequiresEligibleGateTest
PromotionRequestCoreHashTest
PromotionRequestFreezesEvidenceTest
PromotionRequestFreezesPolicyTest
PromotionRequestExpectedChampionTest
PromotionRequestActiveUniquenessIT
PromotionRequestStaleTest
PromotionRejectTest
PromotionCancelTest
```

---

# 200. Ineligible Cannot Request

---

# 201. Indeterminate Cannot Request

---

# 202. Eligible Request

状态：

```text
PENDING_APPROVAL
```

---

# 203. Expected Champion Test

首次：

```text
null / 0
```

替换：

```text
V1 / revision N
```

---

# 204. New Evidence Test

old Request pointer不变。

---

# 205. Actor / Approval Tests

```text
PromotionHumanApprovalRequiredTest
PromotionAiApprovalRejectedTest
PromotionAutomationApprovalRejectedTest
PromotionSystemApprovalRejectedTest
PromotionServiceApprovalRejectedTest
PromotionAnonymousApprovalRejectedTest
PromotionAuthorizedHumanApprovalTest
PromotionDistinctApproverTest
PromotionLocalSameActorPolicyTest
PromotionProductionDenyAllBeforeM10Test
PromotionApprovalHashTest
```

---

# 206. Client Actor Spoof Test

HTTP body传：

```text
actorType=HUMAN
```

server ActorContext是SYSTEM：

必须拒绝。

---

# 207. Approval Final Revalidation Tests

```text
PromotionEvidenceChangedStaleTest
PromotionGateChangedStaleTest
PromotionPolicyChangedStaleTest
PromotionTargetLifecycleChangedStaleTest
PromotionExpectedChampionChangedStaleTest
PromotionRuntimeChangedStaleTest
PromotionEvidenceExpiredStaleTest
```

---

# 208. No Research Recompute Test

approval spy必须证明：

```text
0 Backtest start
0 WalkForward start
0 Shadow start
```

---

# 209. Champion Switch Tests

```text
FirstChampionPromotionIT
ChampionReplacementIT
ChampionAtomicFailureIT
OneChampionConstraintIT
ChampionPointerConsistencyIT
ChampionRevisionIT
PromotionExecutionHashTest
PromotionTransactionNoExternalCallTest
```

---

# 210. First Champion

```text
null/0
→ V1/1
```

---

# 211. Replacement

```text
V1 CHAMPION
V2 SHADOW
→
V1 RETIRED
V2 CHAMPION
revision +1
```

同事务。

---

# 212. Forced Mid-Tx Failure

在old retire后/target promote前注入exception。

最终：

```text
old remains CHAMPION
target remains SHADOW
pointer unchanged
revision unchanged
no lifecycle record
no outbox event
```

---

# 213. DB Unique Constraint

直接绕application尝试两个Champion：

DB拒绝。

---

# 214. Concurrent Same Request Test

one logical execution。

---

# 215. Concurrent V2/V3 Test

只一个成功。

另一个：

```text
STALE
```

---

# 216. Duplicate Approve Test

revision只+1一次。

---

# 217. Position-Origin Tests

```text
OldPositionUnchangedTest
RetiredVersionExitAllowedTest
RetiredVersionNewBuyRejectedTest
InFlightEvaluationKeepsVersionTest
PreAdmissionOldBuyRejectedTest
AdmittedOldBuyContinuesTest
PendingOldExitContinuesTest
MultipleGenerationOpenPositionsTest
PromotionDoesNotResetPortfolioTest
```

---

# 218. Old Position Test

`Position.strategyVersionId`永久不改。

---

# 219. Exit Test

V1 RETIRED：

可关闭V1 Position。

---

# 220. Entry Test

V1 RETIRED：

不能新开。

---

# 221. In-Flight Test

Evaluation启动V1，switch到V2：

Evaluation结果仍V1。

---

# 222. Pre-Admission BUY

retirement后：

```text
STRATEGY_NOT_EXECUTABLE
```

---

# 223. Admitted BUY

已commit admission：

继续execution/recovery。

---

# 224. Signal Tests

```text
ChampionSignalStateIsolationTest
ShadowSignalNotCopiedToLiveTest
FirstObservationNoEdgeAfterPromotionTest
ChampionPromotedEventIsNotTradeSignalTest
```

---

# 225. First GREEN

新Champion第一次观察GREEN：

```text
edge NONE
```

---

# 226. Lifecycle Tests

```text
ChampionLifecycleSequenceTest
ChampionLifecycleHashChainTest
ChampionLifecycleNoHardDeleteTest
ChampionEventAfterCommitTest
ChampionEventConsumerIdempotencyTest
```

---

# 227. Rollback Tests

```text
RollbackTargetMustBePreviousChampionTest
RollbackTargetSameStrategyTest
RollbackTargetImmutableTest
RollbackRuntimeCompatibilityTest
RollbackRequiresNewHumanApprovalTest
RollbackDoesNotReusePromotionApprovalTest
RollbackDoesNotCreateFakePromotionEvidenceTest
RollbackExpectedChampionStaleTest
RollbackAtomicSwitchIT
RollbackDoesNotClosePositionsTest
RollbackDoesNotMigratePositionsTest
RollbackChampionRevisionTest
RollbackLifecycleEventTest
```

---

# 228. Rollback History Example

完整测试：

```text
V1 promoted
V2 promoted
rollback V1
```

断言history：

```text
1 PROMOTED null→V1
2 PROMOTED V1→V2
3 ROLLED_BACK V2→V1
```

全部保留。

---

# 229. PostgreSQL Testcontainers

必须覆盖：

```text
partial unique Champion index
row lock concurrency
request uniqueness
approval/execution uniqueness
lifecycle sequence
rollback
atomicity
```

---

# 230. No H2 Sole Proof

---

# 231. Architecture Tests

至少：

```text
evolution !→ strategy.internal
evolution !→ portfolio.internal
evolution !→ trading.internal
evolution !→ Binance private adapter
evolution !→ secrets
promotion transaction !→ network adapter
```

---

# 232. Security Boundary Tests

M9 production profile在M10正式adapter未接入时：

```text
approve mutation denied
rollback mutation denied
```

但：

```text
read
Gate evaluation
```

可以按权限设计工作。

---

# 233. No Live Side Effect Test

Promotion成功后验证：

```text
LIVE_TRADING_ENABLED unchanged
LiveTradingControl unchanged/nonexistent
Guard unchanged/nonexistent
no Binance invocation
no ExecutionGateway invocation
no TradingIntent
no Order
```

---

# 234. M9 Requirements

至少登记：

```text
QSP-15L-REQ-001 PromotionEvidenceSnapshot, PromotionGateEvaluation, PromotionRequest, Human Approval, Champion Switch and Live Activation must remain distinct domain/governance facts

QSP-15L-REQ-002 PromotionGatePolicy must be immutable/versioned and any policy-semantic change must create a new policy version/hash

QSP-15L-REQ-003 Promotion Gate must consume frozen evidence identities/hashes/statuses and must not recompute Backtest, Walk-Forward or Shadow formulas

QSP-15L-REQ-004 V1 Gate must support ELIGIBLE/INELIGIBLE/INDETERMINATE and typed PASS/FAIL/INDETERMINATE/NOT_APPLICABLE checks

QSP-15L-REQ-005 missing required research evidence or required research status not PASS must be INELIGIBLE, while source/hash/integrity ambiguity must be INDETERMINATE

QSP-15L-REQ-006 Gate must verify exact Strategy identity, StrategyDefinitionHash, ConfigHash and evidence lineage against the target StrategyVersion

QSP-15L-REQ-007 when configured, Gate/approval must verify evidence age, runtime revision and Comparator requirements without silently changing historical evidence

QSP-15L-REQ-008 Gate evaluation must be deterministic for the same frozen Evidence, Policy and resolved semantic EvaluationContext and must produce a canonical evaluationHash

QSP-15L-REQ-009 Gate ELIGIBLE must not mutate StrategyVersion lifecycle and must not imply Human approval, Champion switch or Live readiness

QSP-15L-REQ-010 only an ELIGIBLE GateEvaluation may create a PENDING_APPROVAL PromotionRequest

QSP-15L-REQ-011 PromotionRequest must freeze target StrategyVersion, Evidence id/hash, Gate id/hash, Policy id/hash and expected Champion identity/revision in an immutable request core

QSP-15L-REQ-012 new or updated Evidence must require a new GateEvaluation/PromotionRequest and must never replace the Evidence pointer/hash of an existing Request

QSP-15L-REQ-013 PromotionRequest must snapshot current ChampionVersionId/championRevision so concurrent requests cannot silently retarget after another Champion switch

QSP-15L-REQ-014 STALE must be terminal in V1 and a stale Request must require a new Request against current state

QSP-15L-REQ-015 V1 Champion promotion approval must require an explicit server-resolved HUMAN actor; AI, SYSTEM, AUTOMATION, SERVICE, AI_SESSION and ANONYMOUS actors must not approve

QSP-15L-REQ-016 actor authorization and research Gate eligibility must remain independent requirements and both must pass for an approval command

QSP-15L-REQ-017 M9 must define ActorContext/Authorization ports but must not implement insecure temporary production identity; production mutation authorization must fail closed until M10 identity/RBAC integration

QSP-15L-REQ-018 PromotionApproval must bind the exact requestCoreHash and immutable Human actor identity, producing an approvalHash

QSP-15L-REQ-019 final approval must revalidate Request state, target SHADOW status, Evidence/Gate/Policy hashes, expected Champion, runtime/evidence-age policies and authorization immediately before the atomic switch

QSP-15L-REQ-020 approval must not rerun Backtest, Experiment, Walk-Forward or Shadow research

QSP-15L-REQ-021 normal V1 promotion may transition only SHADOW→CHAMPION and must reject DRAFT/CANDIDATE/RETIRED as ordinary promotion targets

QSP-15L-REQ-022 when a previous Champion exists, previous CHAMPION→RETIRED and target SHADOW→CHAMPION must occur atomically in one PostgreSQL transaction

QSP-15L-REQ-023 Strategy must maintain championVersionId/championRevision and each successful Champion switch must increment championRevision exactly once

QSP-15L-REQ-024 PostgreSQL must enforce at most one CHAMPION StrategyVersion per strategyId independently of application locks

QSP-15L-REQ-025 Champion-changing transactions must lock Strategy scope and re-read authoritative Champion/target state under the lock

QSP-15L-REQ-026 Champion pointer/status/revision must be mutually consistent and PostgreSQL must remain the authoritative Champion source of truth

QSP-15L-REQ-027 Champion caches may only optimize reads; cache failure or staleness must not change committed Champion truth or allow RETIRED versions to open new Positions

QSP-15L-REQ-028 Promotion transaction must not include Exchange, AI, email, webhook, deployment or Redis correctness network calls

QSP-15L-REQ-029 duplicate or concurrent approval of the same Request must produce one logical PromotionExecution, one Champion revision increment and one lifecycle event

QSP-15L-REQ-030 concurrent Requests against the same expected Champion must allow at most one conflicting Champion switch; other stale Requests must not silently rebase

QSP-15L-REQ-031 Champion switch must never rewrite Position.strategyVersionId or migrate existing Positions to the new Champion

QSP-15L-REQ-032 RETIRED StrategyVersions must reject new OPEN_POSITION admission but must remain executable for closing/managing Positions they already own

QSP-15L-REQ-033 an in-flight StrategyEvaluation must complete using the StrategyVersion resolved at its start even if Champion changes mid-evaluation

QSP-15L-REQ-034 a pre-admission BUY from an old Version must be rejected after that Version becomes RETIRED, while an already committed TradeAdmission/Order workflow must continue according to Trading/Execution recovery semantics

QSP-15L-REQ-035 Promotion/rollback must not reset Portfolio capital, realized PnL, position count or create a fresh Portfolio

QSP-15L-REQ-036 Champion switch must not copy old Champion/Shadow/Paper Signal State into the new Champion Live scope

QSP-15L-REQ-037 the first fresh observation for a new Champion Live Signal State must establish baseline with edge NONE; Champion promotion itself must not emit BUY_TRIGGER/TradingIntent

QSP-15L-REQ-038 PromotionExecution and ChampionSwitchResult must preserve previous/new Champion identities/revisions plus Evidence/Gate/Approval hashes and deterministic execution identity

QSP-15L-REQ-039 successful Champion switch must append an immutable ChampionLifecycleRecord with monotonic per-Strategy sequence and championRevision

QSP-15L-REQ-040 Champion lifecycle history must be append-only and may use a previousRecordHash chain to detect accidental history modification

QSP-15L-REQ-041 ChampionPromotedEvent must be published only after committed state is visible, use at-least-once delivery semantics and must never enable Live or create a trade signal

QSP-15L-REQ-042 rollback must be a new explicit governed Champion switch rather than database/history undo

QSP-15L-REQ-043 ordinary Promotion must not allow RETIRED→CHAMPION; that transition is reserved for the Rollback use case

QSP-15L-REQ-044 rollback target must belong to the same Strategy, be immutable/runtime-compatible and have previously been Champion

QSP-15L-REQ-045 rollback must require a new explicit HUMAN approval and must not reuse a historical Promotion approval

QSP-15L-REQ-046 rollback must not fabricate a new PromotionEvidenceSnapshot; it must reference prior lifecycle/original evidence when available plus current rollback reason/compatibility checks

QSP-15L-REQ-047 rollback current CHAMPION→RETIRED and target RETIRED→CHAMPION must be atomic and increment championRevision exactly once

QSP-15L-REQ-048 rollback must not close, cancel or migrate Positions owned by the current Champion when it becomes RETIRED

QSP-15L-REQ-049 Promotion/Rejection/Cancellation/Rollback commands must use typed use cases, structured reason codes, idempotency and expectedRevision where applicable; generic status PATCH must not exist

QSP-15L-REQ-050 read APIs must remain side-effect free and must not evaluate Gate, create Requests, approve, switch Champion or rollback implicitly

QSP-15L-REQ-051 no Promotion/Champion event or handler in M9 may mutate LiveTradingControl, ProductionSideEffectGuard, OperationalRestriction or submit/cancel Exchange Orders

QSP-15L-REQ-052 Promotion Gate/Request/Approval/Execution/Rollback/Lifecycle facts referenced by audit/evidence must not be hard deleted

QSP-15L-REQ-053 M9 automated verification must cover evidence compatibility, Human-only approval, stale/concurrent Requests, atomic switch, one-Champion constraint, Position-origin safety, Signal-state isolation, rollback history and no-Live-side-effect behavior

QSP-15L-REQ-054 M0–M8 regression and Spring Modulith architecture verification must remain green

QSP-15L-REQ-055 Codex may mark M9 READY_FOR_REVIEW but must not self-declare M9 ACCEPTED
```

建议全部 Q0。

---

# 235. Rejection Conditions — Gate

任一即不能进入M10：

```text
Gate recomputes research PnL/metrics
Gate uses mutable Evidence
Gate ignores hash mismatch
required missing evidence still ELIGIBLE
CANDIDATE/DRAFT target becomes ELIGIBLE
ELIGIBLE mutates Champion
```

---

# 236. Rejection Conditions — Approval

```text
AI can approve
SYSTEM can approve
client can spoof HUMAN actor
production has permissive temporary actor adapter before M10
approval skips final revalidation
approval re-runs research
stale Request can approve
```

---

# 237. Rejection Conditions — Champion Switch

```text
old retire/new promote not atomic
no DB one-Champion constraint
only target version locked
revision increments twice
cache is authoritative
transaction performs network call
```

---

# 238. Rejection Conditions — Position Safety

```text
existing Position strategyVersionId rewritten
RETIRED cannot close its Position
RETIRED can open new Position
pre-admission old BUY executes after retirement
committed admitted Order auto-cancelled by promotion
Portfolio reset
```

---

# 239. Rejection Conditions — Signal

```text
new Champion receives old Signal State
Shadow Signal State copied to Live
current GREEN immediately becomes BUY_TRIGGER due to promotion
ChampionPromotedEvent creates TradingIntent
```

---

# 240. Rejection Conditions — Rollback

```text
history deleted
RETIRED ordinary promotion allowed
rollback target never previously Champion
rollback reuses old approval
rollback silently creates PromotionEvidence
rollback closes/migrates positions
```

---

# 241. Rejection Conditions — Live Boundary

任何：

```text
Promotion → LiveTradingControl ENABLED
Promotion → Guard ARM
Promotion → real Order
Promotion → Binance private API
```

M9直接失败。

---

# 242. M9-EXIT-B01 — Gate

必须证明：

```text
immutable policy
typed checks
deterministic evaluation
Evidence lineage
ELIGIBLE/INELIGIBLE/INDETERMINATE
```

---

# 243. Exit — Request

```text
immutable core
expected Champion
expected revision
requestCoreHash
stale semantics
active uniqueness
```

---

# 244. Exit — Human Governance

必须：

```text
server-resolved actor
HUMAN-only approve
authorization port
production fail-closed before M10
```

---

# 245. Exit — Champion

必须：

```text
one Champion / Strategy
atomic switch
pointer/revision
PostgreSQL authority
```

---

# 246. Exit — Position Safety

必须：

```text
old Position ownership preserved
RETIRED exit works
RETIRED new entry blocked
admitted flow not auto-cancelled
```

---

# 247. Exit — Signal Safety

```text
new baseline
no inherited Edge
no promotion trade signal
```

---

# 248. Exit — Lifecycle

```text
append-only
sequence
hash chain
after-commit event
```

---

# 249. Exit — Rollback

```text
previous Champion only
new Human approval
atomic switch
history preserved
positions preserved
```

---

# 250. Exit — Live Boundary

必须：

```text
Champion switch
≠ Live enable
```

自动test证明。

---

# 251. Research Governance Demo

M9结束必须可展示：

```text
Candidate SHADOW
→ PromotionEvidenceSnapshot
→ Gate Evaluation ELIGIBLE
→ PromotionRequest
→ Human Approval
→ atomic Champion Switch
→ old Champion RETIRED
→ new Champion CHAMPION
→ history record
```

同时：

```text
existing Positions unchanged
Live state unchanged
```

---

# 252. Concurrency Demo

同时：

```text
V1→V2
V1→V3
```

只能：

```text
one EXECUTED
one STALE
```

且数据库最终：

```text
exactly one Champion
```

---

# 253. Rollback Demo

```text
V1 CHAMPION
→ V2 CHAMPION
→ rollback V1
```

最终history保留全部三次状态变化。

---

# 254. M0–M8 Regression

全部通过。

---

# 255. Full Verification

必须实际运行：

```text
cd unx
./mvnw verify
```

---

# 256. Documentation

至少生成/更新：

```text
docs/backend/PROMOTION-GATE.md
docs/backend/PROMOTION-REQUEST.md
docs/backend/CHAMPION-LIFECYCLE.md
docs/backend/PROMOTION-AUTHORIZATION-BOUNDARY.md
docs/backend/CHAMPION-ROLLBACK.md
docs/backend/PROMOTION-CONCURRENCY.md
```

---

# 257. PROMOTION-GATE.md

至少：

```text
policy
checks
status semantics
evidence lineage
hash
runtime/age context
```

---

# 258. PROMOTION-REQUEST.md

至少：

```text
immutable core
expected Champion
statuses
stale
approval
idempotency
```

---

# 259. CHAMPION-LIFECYCLE.md

至少：

```text
one Champion
pointer/revision
atomic switch
RETIRED semantics
Position origin
Signal baseline
events
```

---

# 260. PROMOTION-AUTHORIZATION-BOUNDARY.md

至少：

```text
M9 actor contract
Human hard ceiling
production deny-all until M10
future OIDC/RBAC adapter boundary
```

---

# 261. CHAMPION-ROLLBACK.md

至少：

```text
rollback is new switch
previously Champion
new Human approval
no history deletion
no position migration
```

---

# 262. AGENTS Update

至少加入：

```text
Promotion Evidence, Gate eligibility, Human approval, Champion lifecycle mutation and Live activation are separate authorities.
Only SHADOW StrategyVersion may be ordinarily promoted to CHAMPION in V1.
Promotion approval is HUMAN-only.
Never trust client-supplied actor type.
Production promotion mutations must fail closed until M10 identity/RBAC adapter is installed.
Approval must revalidate exact Evidence/Gate/Policy/Expected Champion under Strategy lock immediately before switch.
Champion switch must be atomic and PostgreSQL must enforce one Champion per Strategy.
Champion switch never migrates Positions or resets Portfolio capital.
RETIRED versions cannot open new Positions but must continue closing/managing their own Positions.
Already committed TradeAdmission/Order execution is not cancelled automatically by Champion switch.
Do not copy old/Shadow Signal State to a new Champion Live scope.
ChampionPromotedEvent is not a trading signal and must never enable Live.
Rollback is a new Human-approved switch to a previously-Champion immutable Version; never delete history.
```

---

# 263. PROJECT_STATUS

```text
Current Milestone: M9
```

---

# 264. WORK-QUEUE

登记：

```text
M9-W01 ... M9-W09
M9-EXIT-B01
```

---

# 265. Risk Register

至少：

```text
evidence lineage mismatch
policy drift
runtime revision drift
evidence expiry
actor spoofing
temporary production authorization leakage
self-approval policy misconfiguration
stale request approval
concurrent Champion switch
DB/application invariant divergence
cache authority leak
position origin migration
old version entry leakage
admitted-order cancellation
signal-state inheritance
promotion-as-trade-signal
rollback history deletion
rollback approval reuse
Champion event Live activation
```

---

# 266. M9 Completion Report

Codex完成后必须输出：

```text
Milestone: M9
State:
Source Revision:

Promotion Gate:
- Policy model:
- policy version/hash:
- evidence schema:
- required Backtest:
- required WalkForward:
- required Robustness:
- required Shadow:
- Comparator:
- runtime policy:
- age policy:
- Gate context:
- checks:
- ELIGIBLE:
- INELIGIBLE:
- INDETERMINATE:
- evaluationHash:

Promotion Request:
- immutable core:
- requestCoreHash:
- expected Champion:
- expected revision:
- statuses:
- active uniqueness:
- stale rules:
- reject/cancel:

Actor / Authorization:
- ActorRef:
- ActorContext:
- Human hard ceiling:
- authorization port:
- test/local adapter:
- production fail-closed:
- M10 integration boundary:

Approval:
- policy:
- required approvals:
- distinct requester:
- approvalHash:
- final revalidation:
- research rerun prevention:

Champion State:
- championVersionId:
- championRevision:
- first Champion:
- unique DB constraint:
- lock scope:
- pointer/status consistency:
- PostgreSQL authority:
- cache behavior:

Champion Switch:
- transaction:
- previous Champion:
- target:
- PromotionExecution:
- executionHash:
- switchHash:
- outbox:
- no external calls:

Position Safety:
- existing Position origin:
- RETIRED close:
- RETIRED open:
- in-flight evaluation:
- pre-admission BUY:
- admitted order:
- pending exits:
- multiple generations:
- Portfolio capital:

Signal Safety:
- state isolation:
- first observation:
- initial GREEN:
- Champion event:

Lifecycle:
- sequence:
- recordHash:
- previousRecordHash:
- no hard delete:
- ChampionPromotedEvent:

Rollback:
- target requirements:
- policy:
- request:
- Human approval:
- stale:
- atomic switch:
- execution:
- lifecycle:
- positions:
- no fake evidence:

Idempotency / Concurrency:
- command idempotency:
- same request:
- competing requests:
- champion revision:
- deadlock discipline:

Public API:
- Gate:
- Request:
- Approval:
- Reject:
- Cancel:
- Champion:
- History:
- Rollback:

Observability:
- metrics:
- logs:
- high-cardinality controls:

Safety:
- LiveTradingControl:
- Guard:
- Exchange calls:
- Order side effects:

Tests:
- Gate:
- Request:
- Actor:
- Approval:
- stale:
- Champion:
- concurrency:
- Position:
- Signal:
- lifecycle:
- rollback:
- PostgreSQL:
- architecture:
- no-Live-side-effect:

Verification:
- commands:
- results:

QSP-15L Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- one Champion per Strategy
- one Human approval V1
- no production OIDC/RBAC until M10
- no Live readiness
- no Live activation
- no multi-Champion allocation
- ...

Deferred To M10:
- OIDC
- RBAC
- AuditActorSnapshot
- Secrets/Credentials
- Live controls
- OperationalRestrictions
- Reconciliation
- Risk limits
- Clock/Integrity/Readiness

Deferred To M11:
- LiveExecutionGateway
- Binance private trading
- UNKNOWN order recovery
- private Fill reconciliation

Blockers:
- ...

Recommended Next:
- M10 Live Safety Foundation

Ready For Review:
- YES / NO
```

---

# 267. Final Acceptance Criteria

M9必须全部满足：

1. PromotionEvidenceSnapshot与Gate分离。
2. Gate与Request分离。
3. Request与Approval分离。
4. Approval与Champion lifecycle fact分离。
5. Champion与Live分离。
6. CHAMPION不表示盈利保证。
7. CHAMPION不表示Live enabled。
8. CHAMPION不表示account reconciled。
9. StrategyVersion状态仍为DRAFT/CANDIDATE/SHADOW/CHAMPION/RETIRED。
10. 普通Promotion只SHADOW→CHAMPION。
11. DRAFT→CHAMPION禁止。
12. CANDIDATE→CHAMPION禁止。
13. RETIRED普通Promotion禁止。
14. Rollback是RETIRED→CHAMPION唯一受控例外。
15. PromotionGatePolicy first-class。
16. Policy immutable。
17. Policy versioned。
18. policyHash。
19. Evidence schema version检查。
20. required Backtest可配置。
21. required WalkForward可配置。
22. required Robustness PASS可配置。
23. required Shadow可配置。
24. required Shadow PASS可配置。
25. Comparator requirement可配置。
26. max evidence age可配置。
27. runtime revision match可配置。
28. definition hash match。
29. config hash match。
30. Gate不重算Backtest。
31. Gate不重算WalkForward。
32. Gate不重算Shadow。
33. ELIGIBLE。
34. INELIGIBLE。
35. INDETERMINATE。
36. GateCheck typed。
37. PASS。
38. FAIL。
39. INDETERMINATE check。
40. NOT_APPLICABLE。
41. missing required evidence INELIGIBLE。
42. required status fail INELIGIBLE。
43. hash corruption INDETERMINATE。
44. definition mismatch INDETERMINATE。
45. config mismatch INDETERMINATE。
46. runtime strict mismatch阻止。
47. GateEvaluationContext显式。
48. QspClock使用。
49. no Instant.now domain/application。
50. evidence age可重现测试。
51. evaluationHash deterministic。
52. UUID不进Gate hash。
53. ELIGIBLE不改Champion。
54. ELIGIBLE不等Approval。
55. ELIGIBLE不等Live。
56. only ELIGIBLE creates Request。
57. PromotionRequest无DRAFT V1。
58. PENDING_APPROVAL。
59. APPROVED model support。
60. REJECTED。
61. CANCELLED。
62. EXECUTING model support。
63. EXECUTED。
64. FAILED。
65. STALE。
66. immutable Request core。
67. target frozen。
68. evidence id/hash frozen。
69. gate id/hash frozen。
70. policy id/hash frozen。
71. expectedChampion frozen。
72. expectedRevision frozen。
73. requester frozen。
74. requestCoreHash。
75. new evidence需new Request。
76. no evidence pointer replacement。
77. active request uniqueness。
78. stale expectedChampion detection。
79. stale revision detection。
80. target lifecycle stale detection。
81. runtime drift stale。
82. evidence expiry stale。
83. STALE terminal。
84. stale no approve。
85. no auto retarget。
86. Reject typed。
87. Cancel typed。
88. Reject不Retire target。
89. executed cannot cancel。
90. comment不驱动Gate。
91. ActorRef稳定。
92. ActorType兼容12A。
93. ActorContext server-side。
94.客户端不能自报Human。
95. Authorization port。
96. M9不实现OIDC。
97. M9不实现完整RBAC。
98. production pre-M10 mutation deny-all。
99. test/dev explicit fixture only。
100. Human-only approval。
101. AI_SESSION rejected。
102. AUTOMATION rejected。
103. SYSTEM rejected。
104. SERVICE rejected。
105. ANONYMOUS rejected。
106. distinct requester policy。
107. required approvals=1 V1。
108. Authorization != Gate。
109. PromotionApproval immutable。
110. approvalHash。
111. approval绑定requestCoreHash。
112. Strategy championVersionId。
113. Strategy championRevision。
114. initial revision 0。
115. first switch revision 1。
116. every success +1 exactly。
117. failed switch no increment。
118. one Champion per strategy。
119. PostgreSQL partial unique constraint。
120. pointer/status consistency。
121. PostgreSQL source of truth。
122. cache optional only。
123. cache failure no rollback。
124. stale cache cannot open RETIRED entry。
125. Strategy-scope lock。
126. SELECT FOR UPDATE or equivalent。
127. target-only lock forbidden。
128. approval final revalidation。
129. Request pending recheck。
130. target SHADOW recheck。
131. same Strategy recheck。
132. Evidence hash recheck。
133. Gate hash recheck。
134. Policy hash recheck。
135. expected Champion recheck。
136. expected revision recheck。
137. runtime recheck。
138. evidence age recheck。
139. actor human recheck。
140. authorization recheck。
141. no research rerun。
142. old Champion RETIRED atomic。
143. target CHAMPION atomic。
144. pointer update atomic。
145. revision update atomic。
146. Approval persistence atomic。
147. Execution persistence atomic。
148. Lifecycle persistence atomic。
149. Outbox persistence atomic。
150. Request EXECUTED atomic。
151. no network transaction。
152. no Binance transaction call。
153. no AI transaction call。
154. no Redis correctness dependency。
155. PromotionExecution typed。
156. executionHash。
157. ChampionSwitchResult typed。
158. switchHash。
159. first Champion supported。
160. old Position strategyVersion unchanged。
161. old Position ExitDefinition unchanged。
162. RETIRED can close own Position。
163. RETIRED cannot OPEN_POSITION。
164. in-flight evaluation keeps resolved version。
165. pre-admission old BUY rejected。
166. committed admission continues。
167. promotion no auto-cancel。
168. pending old exits continue。
169. multiple generation open Positions legal。
170. Position limit not reset。
171. capital not reset。
172. realized PnL not reset。
173. available capital not reset。
174. no new Portfolio。
175. old Signal State not copied。
176. Shadow state not copied to Live。
177. new Champion first observation baseline。
178. initial GREEN edge NONE。
179. Champion event not BUY_TRIGGER。
180. promotion may occur during Market recovery。
181. promotion may occur under NO_CAPITAL。
182. promotion doesn't require zero old positions。
183. LifecycleRecord append-only。
184. sequence monotonic。
185. PROMOTED event type。
186. ROLLED_BACK event type。
187. previousRecordHash。
188. recordHash。
189. no hard delete lifecycle。
190. no hard delete promotion facts。
191. referenced StrategyVersion no hard delete。
192. after-commit ChampionPromotedEvent。
193. at-least-once event。
194. consumer idempotent。
195. event no Live enable。
196. event no TradingIntent。
197. resolveChampion through public API。
198. RollbackRequest first-class。
199. rollback target same Strategy。
200. rollback target previously Champion。
201. rollback target immutable。
202. rollback target runtime compatible。
203. rollback new Human approval。
204. rollback no old approval reuse。
205. rollback no fake PromotionEvidence。
206. rollback expected Champion revision。
207. rollback STALE semantics。
208. rollback current Champion RETIRED atomic。
209. rollback target CHAMPION atomic。
210. rollback revision +1 once。
211. rollback lifecycle record。
212. ChampionRolledBackEvent。
213. rollback no close positions。
214. rollback no migrate positions。
215. rollback no Portfolio reset。
216. duplicate command idempotent。
217. duplicate approve one execution。
218. duplicate approve one revision increment。
219. concurrent same request safe。
220. concurrent V2/V3 one succeeds。
221. competing request becomes STALE。
222. lock ordering documented。
223. deadlock tests。
224. expectedRevision support。
225. generic status PATCH absent。
226. typed Gate command。
227. typed Request command。
228. typed Approval command。
229. typed Reject command。
230. typed Cancel command。
231. typed Rollback commands。
232. GET side-effect free。
233. client hash not authority。
234. server reloads authoritative hashes。
235. frontend separates Gate/Approval/Switch/Live。
236. approval impact disclosure。
237. stale approval disabled。
238. Champion history visible。
239. old Position lineage visible。
240. rollback only previous Champion target。
241. no dark-pattern go-live button。
242. observability Gate counters。
243. Request counters。
244. approval counters。
245. switch counters。
246. rollback counters。
247. no high-cardinality metric IDs。
248. structured logs。
249. no secrets logs。
250. Gate tests pass。
251. hash tests pass。
252. request tests pass。
253. Human-only tests pass。
254. actor spoof test pass。
255. production deny-all pre-M10 test pass。
256. final revalidation tests pass。
257. first Champion test pass。
258. replacement test pass。
259. atomic rollback-on-failure test pass。
260. DB one-Champion test pass。
261. pointer consistency pass。
262. revision pass。
263. concurrent approval pass。
264. competing request pass。
265. duplicate approval pass。
266. Position origin pass。
267. RETIRED exit pass。
268. RETIRED entry reject pass。
269. in-flight evaluation pass。
270. pre-admission BUY reject pass。
271. admitted flow continue pass。
272. signal isolation pass。
273. first GREEN no-edge pass。
274. event no-trade-signal pass。
275. lifecycle sequence pass。
276. lifecycle hash-chain pass。
277. event after commit pass。
278. event idempotency pass。
279. rollback target tests pass。
280. rollback approval tests pass。
281. rollback atomic test pass。
282. rollback Position safety pass。
283. PostgreSQL Testcontainers pass。
284. no H2 sole proof。
285. architecture tests pass。
286. Spring Modulith verify pass。
287. no private Exchange dependency。
288. no Live enable side effect。
289. M0–M8 regression pass。
290. `./mvnw verify`实际执行。
291. docs更新。
292. AGENTS更新。
293. PROJECT_STATUS更新。
294. WORK-QUEUE更新。
295. WORK-UNIT-LOG更新。
296. Risk Register更新。
297. Known Deviations显式。
298. QSP-15L requirements登记。
299. 未运行项NOT RUN。
300. 无Q0 silent defer。
301. Completion Report完成。
302. Codex只标READY_FOR_REVIEW。
303. Codex不自行ACCEPTED。
304. 不宣称Champion等于Live。
305. 不实现M10身份/安全底座。
306. 不实现LiveExecutionGateway。
307. 下一步只推荐M10。
```

---

# 268. Final Constraint

M9 的职责不是“选一个回测收益最高的版本”。

M9 的职责是把：

```text
research evidence
policy eligibility
human intent
authoritative lifecycle mutation
```

严格分开。

正式链必须始终是：

```text
immutable PromotionEvidenceSnapshot
→ immutable PromotionGatePolicy
→ deterministic GateEvaluation
→ ELIGIBLE
→ immutable PromotionRequest
→ explicit server-resolved HUMAN approval
→ final pre-commit revalidation
→ lock Strategy
→ verify expected Champion
→ old CHAMPION → RETIRED
→ target SHADOW → CHAMPION
→ championRevision + 1
→ append lifecycle record
→ commit
→ after-commit ChampionPromotedEvent
```

其中：

```text
Shadow PASS
```

只是一项Evidence。

```text
Gate ELIGIBLE
```

只是一项policy判断。

```text
Human Approval
```

只表达对这个精确Request的授权。

真正改变生产策略生命周期的是：

```text
atomic Champion Switch
```

即使如此：

```text
Champion Switch
≠ Live Activation
```

必须永久成立。

Champion切换也绝不能“迁移世界”：

```text
old Position
→ stays with originating StrategyVersion

old Portfolio capital
→ remains same Portfolio

old realized PnL
→ remains historical fact

old admitted Order
→ follows existing execution/recovery semantics
```

而：

```text
old RETIRED Version
```

只失去：

```text
new OPEN_POSITION authority
```

它仍必须管理自己的旧Position。

新Champion也绝不能继承旧/Shadow Signal State：

```text
first fresh Live observation
→ establishes baseline
→ edge NONE
```

因此：

```text
promotion
→ never itself creates BUY_TRIGGER
```

并发治理必须由：

```text
expected Champion
+ championRevision
+ Strategy-scope lock
+ DB one-Champion constraint
```

共同保护。

所以：

```text
V1→V2 request
V1→V3 request
```

不可能两个都基于V1成功。

Rollback也必须是新历史：

```text
V1
→ V2
→ rollback V1
```

不是删除V2，而是：

```text
PROMOTED null→V1
PROMOTED V1→V2
ROLLED_BACK V2→V1
```

全部append-only保留。

M9 身份边界也必须安全：

```text
full production Identity/RBAC
→ M10
```

但不能因此在M9先放一个“临时允许所有人”的接口。

因此在M10接入前：

```text
production mutation authorization
→ fail closed
```

测试/local可以显式注入Human fixture验证工作流。

最终必须始终成立：

```text
Evidence
≠ Gate

Gate ELIGIBLE
≠ Human Approval

Human Approval
≠ Live Enabled

Champion
≠ Currently Trading

RETIRED
≠ Position Abandoned

Rollback
≠ History Undo

AI Recommendation
≠ Human Approval

Cache
≠ Champion Authority

ChampionPromotedEvent
≠ Trade Signal
```

只有当系统能自动、重复、明确证明：

```text
为什么Shadow PASS不能直接变Champion？
为什么Gate ELIGIBLE仍需要Human Approval？
为什么Approval前必须再次检查Expected Champion？
为什么两个并发Promotion只能一个成功？
为什么数据库还需要one-Champion unique constraint？
为什么旧Champion的Position不能切给新Champion？
为什么旧版本BUY Decision在未Admission时会因retire被拒绝？
为什么已Admission的Order又不能被Promotion自动取消？
为什么新Champion不能继承Shadow Signal State？
为什么当前GREEN不能因Promotion直接制造BUY_TRIGGER？
为什么Rollback必须是一条新生命周期记录？
为什么Rollback不能复用旧Approval？
为什么M9没有M10身份体系时Production mutation必须fail closed？
为什么Champion switch之后Live仍必须保持原状态？
```

M9 才真正达到进入 M10 Live Safety Foundation 的治理成熟度。
