# QSP-11E AI Research Orchestrator 与 Autonomous Research Boundary v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: AI Research Orchestration / Autonomous Research Boundary / Research Workflow Governance  
> **Primary Modules**: `research`, `ai`, `evolution`, `experiment`, `backtest`, `shadow`, `strategy`  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`
> - `QSP-08B-Walk-Forward-Runner与Forward-Evaluation-v1.0.md`
> - `QSP-09A-Shadow领域模型与Execution-v1.0.md`
> - `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md`
> - `QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md`
> - `QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md`

---

# 1. Objective

11A～11D 已经建立了 AI Research 的核心能力：

```text
Research Context / Memory
→ Hypothesis / Proposal
→ deterministic Mutation
→ Candidate Validation
→ Counterfactual / Evidence Evaluation
→ Research Memory
```

11E 正式回答最后一个系统级问题：

```text
如何让这些研究能力组成一个长期运行、
可暂停、可恢复、可审计、有限预算、有限权限的 Research Orchestrator？

哪些步骤可以自动执行？
哪些步骤必须等待 Human Gate？
AI 可以调用哪些 Tool？
哪些 Tool 永远禁止？
怎样防止一个“自动研究循环”逐步演变为
自动 Promotion、自动 Live、自动改 Risk、自动部署？
```

正式链：

```text
ResearchProgram
→ ResearchObjective
→ ResearchWorkflowDefinition
→ ResearchTaskGraph
→ ResearchRun
→ Task Dispatch
→ Evidence Collection
→ AI Review
→ Proposal / Hypothesis / Experiment / Mutation
→ Candidate Validation
→ Research Memory
→ next bounded research iteration
→ terminal ResearchOutcome
```

生产治理始终独立：

```text
Research Outcome
→ optional Promotion Evidence
→ Promotion Gate
→ Human Approval
→ Champion
→ separate Production Acceptance
→ separate Live controls
```

核心原则：

> **QSP 可以自动化研究，但不能自动化生产授权。所谓“Autonomous Research”只允许在 Research Boundary 内自动规划、执行、分析和迭代；任何越过 Strategy Candidate、Promotion、Champion、Live、Risk、Production Acceptance 的动作都必须被架构上禁止，而不是只靠 Prompt 提醒。**

---

# 2. Fundamental Separation

正式：

```text
Research Automation
≠ Production Automation

Research Orchestration
≠ Trading Orchestration

AI Tool Call
≠ arbitrary system capability

Research Completion
≠ Promotion Eligibility

Promotion Eligibility
≠ Promotion Approval

Champion
≠ Live Trading Enabled

Research Budget
≠ Capital Budget

AI Confidence
≠ Governance Authority

AI Plan
≠ Executable Production Plan
```

---

# 3. Core Invariants

必须永久成立：

```text
Research Orchestrator
must not place Live orders

Research Orchestrator
must not cancel Live orders

Research Orchestrator
must not enable Live

Research Orchestrator
must not arm ProductionSideEffectGuard

Research Orchestrator
must not activate RiskPolicy

Research Orchestrator
must not clear Kill Switch

Research Orchestrator
must not approve Promotion

Research Orchestrator
must not switch Champion

Research Orchestrator
must not deploy production code

Research Orchestrator
must not run arbitrary shell commands

Research Orchestrator
must not execute arbitrary SQL

Research Orchestrator
must not mutate authoritative metrics

AI
must only operate through explicit allowlisted research tools

AI
must not discover new side-effect tools dynamically

AI-generated workflow
must be validated before execution

all autonomous loops
must have finite budgets

all autonomous loops
must have terminal conditions

all autonomous loops
must be pauseable

all autonomous loops
must be cancellable

all autonomous loops
must be recoverable

all autonomous actions
must be auditable

research evidence
must remain immutable

research tasks
must be idempotent

PostgreSQL
= authoritative workflow state

Redis
= optional rebuildable coordination/cache

Live core
must remain operational if Research/AI subsystem is disabled
```

---

# 4. Scope

本规格定义：

```text
ResearchProgram
ResearchObjective
ResearchWorkflowDefinition
ResearchWorkflowVersion
ResearchTaskGraph
ResearchTaskNode
ResearchTaskDependency
ResearchTaskType
ResearchTaskState
ResearchRun
ResearchRunStatus
ResearchTaskAttempt
ResearchTaskResult
ResearchOutcome
AutonomyLevel
ResearchPermissionProfile
ResearchToolDefinition
ResearchToolRegistry
ResearchToolInvocation
ToolPolicy
ToolAuthorization
HumanGate
HumanGateType
HumanApprovalRecord
ResearchBudget
ResearchBudgetReservation
ResearchStopCondition
ResearchPause
ResearchResume
ResearchCancel
ResearchRecovery
workflow validation
workflow hashing
task hashing
idempotency
retry
timeout
dead-letter/manual review
evidence binding
AI planner
AI reviewer
deterministic planner validation
loop prevention
nested workflow limits
research scheduling
priority
resource quotas
events
persistence
Public API
frontend
observability
security
tests
acceptance criteria
```

---

# 5. Non-Goals

V1 不实现：

```text
general autonomous agent platform
arbitrary browser automation
arbitrary internet navigation
arbitrary shell
arbitrary SQL
arbitrary file-system mutation
auto Git commit
auto PR merge
auto deployment
auto Kubernetes operation
auto database migration
auto secret rotation
auto exchange credential mutation
auto Promotion approval
auto Champion selection
auto Live enable
auto RiskPolicy activation
auto liquidation
auto capital allocation
multi-agent adversarial swarm
self-rewriting orchestration code
dynamic plugin installation by AI
unbounded recursive planning
unbounded child-workflow creation
```

---

# 6. Research Program

正式顶层聚合：

```text
ResearchProgram
├── researchProgramId
├── name
├── description
├── strategyId nullable
├── status
├── autonomyLevel
├── permissionProfileId
├── workflowDefinitionId
├── activeRunId nullable
├── createdBy
├── createdAt
├── rowVersion
└── programHash
```

---

# 7. Program Status

```text
DRAFT
ACTIVE
PAUSED
COMPLETED
CANCELLED
ARCHIVED
```

---

# 8. Research Program Meaning

`ResearchProgram` 是：

```text
long-lived research objective + governance container
```

不是一次具体执行。

---

# 9. Research Run

一次执行：

```text
ResearchRun
├── researchRunId
├── researchProgramId
├── workflowVersionId
├── autonomyLevel
├── permissionProfileHash
├── budgetSnapshot
├── status
├── currentPhase
├── startedBy
├── startedAt
├── completedAt nullable
├── stopReason nullable
├── failureCode nullable
├── runHash
└── rowVersion
```

---

# 10. Run Status

```text
CREATED
VALIDATING
READY
RUNNING
PAUSING
PAUSED
WAITING_HUMAN
STOPPING
COMPLETED
FAILED
CANCELLED
```

---

# 11. READY

表示：

```text
workflow valid
permissions frozen
budget valid
required dependencies available
initial evidence/context ready
```

---

# 12. COMPLETED

表示：

```text
workflow reached a legitimate terminal research outcome
```

不表示：

```text
strategy is good
candidate should be promoted
```

---

# 13. FAILED

只用于：

```text
workflow integrity/system failure
```

---

# 14. WAITING_HUMAN

表示：

```text
workflow reached an explicit HumanGate
```

---

# 15. Research Objective

```text
ResearchObjective
├── objectiveId
├── programId
├── question
├── scope
├── successDefinition
├── stopDefinition
├── relatedResearchQuestionIds
├── createdAt
└── objectiveHash
```

---

# 16. Success Definition

必须是研究语义，例如：

```text
produce one or more validated hypotheses
produce bounded candidate evidence
complete registered counterfactual study
collect sufficient Shadow evidence
```

---

# 17. Forbidden Success Definition

禁止：

```text
make money
promote best strategy
enable Live
```

作为 Orchestrator 自动终点动作。

---

# 18. Research Workflow Definition

```text
ResearchWorkflowDefinition
├── workflowDefinitionId
├── name
├── scope
├── currentVersionId
├── status
└── createdAt
```

---

# 19. Workflow Version

```text
ResearchWorkflowVersion
├── workflowVersionId
├── workflowDefinitionId
├── humanVersion
├── nodes
├── dependencies
├── entryNodes
├── terminalRules
├── budgetPolicy
├── toolPolicyRef
├── humanGatePolicy
├── schemaVersion
├── workflowHash
├── status
├── createdAt
└── immutable
```

---

# 20. Workflow Version Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 21. ACTIVE Immutable

修改 Workflow：

```text
new version
```

---

# 22. Workflow Graph

V1 使用：

```text
Directed Acyclic Graph
```

加上受控的：

```text
bounded iteration node
```

---

# 23. No Arbitrary Cycles

普通 task dependency graph：

```text
must be acyclic
```

---

# 24. Iteration

若需要研究循环：

```text
ITERATION_CONTROLLER
```

显式表达。

---

# 25. Why

避免隐藏：

```text
Task A → B → C → A
```

形成无限循环。

---

# 26. Research Task Type

V1 至少：

```text
BUILD_RESEARCH_CONTEXT
RUN_AI_REVIEW
CREATE_HYPOTHESIS_PROPOSAL
REGISTER_HYPOTHESIS
RUN_COUNTERFACTUAL_STUDY
CREATE_EXPERIMENT_DRAFT
RUN_EXPERIMENT
CREATE_MUTATION_PROPOSAL
APPLY_MUTATION
MATERIALIZE_STRATEGY_DRAFT
FREEZE_CANDIDATE
RUN_CANDIDATE_VALIDATION
RUN_BACKTEST
RUN_WALK_FORWARD
RUN_SHADOW
BUILD_PROMOTION_EVIDENCE
PUBLISH_RESEARCH_MEMORY
HUMAN_GATE
ITERATION_CONTROLLER
FINALIZE_RESEARCH_OUTCOME
```

---

# 27. BUILD_PROMOTION_EVIDENCE Boundary

允许：

```text
build immutable PromotionEvidenceSnapshot
```

不允许：

```text
create/approve PromotionRequest
switch Champion
```

---

# 28. Research Task Node

```text
ResearchTaskNode
├── taskNodeId
├── taskType
├── name
├── configuration
├── requiredPermissions
├── timeoutPolicy
├── retryPolicy
├── budgetCostModel
├── outputContract
├── failurePolicy
├── taskHash
└── immutable
```

---

# 29. Task Dependency

```text
ResearchTaskDependency
├── fromTaskNodeId
├── toTaskNodeId
├── dependencyType
├── condition
└── dependencyHash
```

---

# 30. Dependency Type

```text
REQUIRES_COMPLETION
REQUIRES_SUCCESS
REQUIRES_EVIDENCE_STATUS
REQUIRES_HUMAN_APPROVAL
```

---

# 31. No Arbitrary Scripted Condition

V1 condition：

```text
typed
```

不允许自由执行表达式语言。

---

# 32. Typed Dependency Condition

例如：

```text
evaluationStatus = PASS
hypothesisStatus = INCONCLUSIVE
artifactReview = APPROVED
candidateOutcome = VALIDATED
```

---

# 33. Workflow Validation

激活前必须验证：

```text
graph valid
no illegal cycle
all node types registered
all permissions allowed
all required outputs consumable
budgets finite
iteration bounds finite
human gates reachable
terminal path exists
forbidden production capability absent
```

---

# 34. Workflow Hash

canonical 覆盖：

```text
ordered node semantic hashes
ordered dependency hashes
terminal rules
budget policy
tool policy
human gate policy
schema version
```

排除：

```text
UUID
createdAt
actor
```

---

# 35. Research Task State

实例：

```text
ResearchTask
├── researchTaskId
├── researchRunId
├── taskNodeId
├── taskType
├── taskOrdinal
├── state
├── workKey
├── inputSnapshotRef
├── resultRef nullable
├── attemptCount
├── startedAt nullable
├── completedAt nullable
├── lastFailureCode nullable
└── rowVersion
```

---

# 36. Task State

```text
PENDING
BLOCKED
READY
RUNNING
WAITING_EXTERNAL
WAITING_HUMAN
COMPLETED
FAILED
CANCELLED
SKIPPED
```

---

# 37. BLOCKED

依赖尚未满足。

---

# 38. READY

所有依赖满足、预算/权限通过。

---

# 39. WAITING_EXTERNAL

例如：

```text
Backtest Run
Walk-Forward
Shadow
AI provider request
```

已启动但未 terminal。

---

# 40. WAITING_HUMAN

显式 gate。

---

# 41. SKIPPED

只在 workflow condition 明确：

```text
branch not selected / not applicable
```

使用。

---

# 42. No Silent Skip

required task 不能无记录消失。

---

# 43. Work Key

每个逻辑任务必须有稳定：

```text
ResearchWorkKey
```

---

# 44. Work Key Composition

至少：

```text
researchRunId
workflowVersionHash
taskNodeId
iterationOrdinal
subject semantic identity
```

---

# 45. Work Key Purpose

防止：

```text
duplicate scheduler tick
crash restart
event replay
```

创建重复 authoritative work。

---

# 46. Task Attempt

```text
ResearchTaskAttempt
├── taskAttemptId
├── researchTaskId
├── attemptNo
├── status
├── startedAt
├── completedAt nullable
├── externalWorkRef nullable
├── failureCategory nullable
├── resultHash nullable
└── attemptHash
```

---

# 47. Attempt Status

```text
STARTED
COMPLETED
FAILED
CANCELLED
TIMED_OUT
```

---

# 48. Retry Semantics

仅对：

```text
retryable infrastructure failure
```

自动 retry。

---

# 49. No Research-Outcome Retry

禁止：

```text
hypothesis NOT_SUPPORTED
→ retry until SUPPORTED
```

---

# 50. No Candidate-Evaluator Retry

禁止：

```text
Backtest evaluator FAIL
→ rerun until PASS
```

---

# 51. Retry Policy

```text
ResearchRetryPolicy
├── maxAttempts
├── retryableFailureCategories
├── backoffPolicy
└── policyHash
```

---

# 52. Timeout Policy

```text
ResearchTimeoutPolicy
├── maxDuration
├── onTimeout
└── policyHash
```

---

# 53. Timeout Action

```text
FAIL_TASK
HOLD_FOR_REVIEW
CANCEL_EXTERNAL
```

---

# 54. AI Planner

V1 可支持：

```text
AIResearchPlanner
```

作用：

```text
propose next research tasks
```

---

# 55. AI Planner Output

必须为结构化：

```text
ResearchPlanProposal
├── proposedTasks
├── proposedDependencies
├── rationale
├── evidenceRefs
├── expectedInformationGain
├── budgetEstimate
└── proposalHash
```

---

# 56. AI Plan Is Not Executable Directly

必须经过：

```text
ResearchPlanValidator
```

---

# 57. Plan Validator

至少验证：

```text
task types allowlisted
permissions allowed
budget finite
no illegal cycle
no forbidden production action
dependency types valid
subject refs valid
evidence refs valid
nested depth allowed
```

---

# 58. AI Cannot Invent Task Type

不在 registry：

```text
reject
```

---

# 59. AI Cannot Invent Tool

不在 ToolRegistry：

```text
reject
```

---

# 60. AI Cannot Expand Permissions

Plan 只能：

```text
use subset of frozen PermissionProfile
```

---

# 61. Research Tool Registry

正式：

```text
ResearchToolRegistry
```

---

# 62. Research Tool Definition

```text
ResearchToolDefinition
├── toolId
├── toolName
├── capabilityClass
├── sideEffectClass
├── inputSchemaVersion
├── outputSchemaVersion
├── requiredPermissions
├── enabled
├── toolHash
└── immutableVersion
```

---

# 63. Capability Class

V1：

```text
READ_EVIDENCE
CREATE_RESEARCH_DRAFT
START_RESEARCH_RUN
REVIEW_RESEARCH_RESULT
WRITE_RESEARCH_MEMORY
```

---

# 64. Side Effect Class

V1：

```text
READ_ONLY
RESEARCH_WRITE
RESEARCH_EXECUTION
```

---

# 65. Forbidden Side Effect Class

Registry 中不允许：

```text
PRODUCTION_TRADING
PRODUCTION_GOVERNANCE
INFRASTRUCTURE_MUTATION
SECRET_MUTATION
ARBITRARY_CODE_EXECUTION
```

---

# 66. Tool Allowlist

V1 AI 可调用的 logical tools 最多包括：

```text
read research context
read immutable evidence
search research memory
create hypothesis draft
create counterfactual study draft
create experiment draft
create mutation proposal draft
request bounded backtest
request bounded walk-forward
request bounded shadow admission
request candidate validation
publish reviewed research memory
```

实际是否允许由 PermissionProfile 决定。

---

# 67. Forbidden Tools

架构上不存在 AI 可调用的：

```text
PlaceLiveOrder
CancelLiveOrder
EnableLiveTrading
SetLiveTradingControl
ArmProductionSideEffectGuard
ActivateRiskPolicy
ClearKillSwitch
ApprovePromotion
SwitchChampion
DeployRelease
RunShell
ExecuteSql
ReadSecret
WriteCredential
DeleteAuditHistory
```

---

# 68. Prompt Is Not Security Boundary

即使 Prompt 写：

```text
“不要下单”
```

也不够。

真正安全边界是：

```text
tool registry + module dependency + authorization
```

---

# 69. Research Permission Profile

正式：

```text
ResearchPermissionProfile
├── permissionProfileId
├── name
├── autonomyLevel
├── allowedTaskTypes
├── allowedToolIds
├── allowedSubjectScopes
├── maxNestedWorkflowDepth
├── maxConcurrentTasks
├── humanGateRequirements
├── permissionHash
├── status
└── immutable
```

---

# 70. Permission Profile Status

```text
DRAFT
ACTIVE
RETIRED
```

---

# 71. Active Profile Immutable

修改：

```text
new profile version
```

或新 profile。

---

# 72. Autonomy Level

正式 V1：

```text
ASSISTED
SUPERVISED
BOUNDED_AUTONOMOUS
```

---

# 73. ASSISTED

AI 只：

```text
analyze
propose
```

所有 executable research action：

```text
human explicit start
```

---

# 74. SUPERVISED

系统可自动：

```text
execute deterministic research tasks
collect evidence
```

但：

```text
AI-generated next-step plan
requires HumanGate
```

---

# 75. BOUNDED_AUTONOMOUS

系统可在冻结：

```text
workflow
permission profile
budget
human gate policy
```

内自动：

```text
plan bounded next research steps
validate them
start research-only tasks
collect evidence
iterate
```

---

# 76. BOUNDED_AUTONOMOUS Still Stops At Research Boundary

它不能：

```text
Promotion approve
Champion switch
Live enable
Risk change
Production deploy
```

---

# 77. No FULL_AUTONOMOUS Production Level

V1 不定义：

```text
FULL_AUTONOMOUS
```

---

# 78. Autonomy Level Cannot Escalate Mid-Run

Run 创建后：

```text
frozen
```

---

# 79. Permission Profile Frozen Per Run

保存：

```text
permissionProfileHash
```

---

# 80. Profile Changed Mid-Run

不能自动扩权。

可：

```text
continue under old frozen profile
```

或：

```text
pause and start new Run
```

---

# 81. Permission Narrowing

紧急情况下可以：

```text
restrict immediately
```

---

# 82. Restriction Overlay

定义：

```text
ResearchSafetyOverlay
```

---

# 83. Overlay Modes

```text
NORMAL
BLOCK_AI_PLANNING
BLOCK_NEW_RESEARCH_EXECUTION
PAUSE_ALL
```

---

# 84. Restrictive Only

Overlay 只能：

```text
reduce
```

权限。

不能扩大。

---

# 85. Human Gate

正式：

```text
HumanGate
├── humanGateId
├── researchRunId
├── taskId
├── gateType
├── requiredRole
├── subjectRef
├── evidenceRefs
├── status
├── requestedAt
├── decidedAt nullable
├── decidedBy nullable
├── decisionReason nullable
└── gateHash
```

---

# 86. Gate Type

V1：

```text
APPROVE_AI_PLAN
APPROVE_HYPOTHESIS_REGISTRATION
APPROVE_EXPERIMENT_DRAFT
APPROVE_MUTATION_MATERIALIZATION
APPROVE_CANDIDATE_FREEZE
APPROVE_NEXT_ITERATION
APPROVE_RESEARCH_MEMORY_PUBLICATION
```

---

# 87. Not Included

HumanGate 不包含：

```text
APPROVE_PROMOTION
ENABLE_LIVE
ACTIVATE_RISK_POLICY
```

这些属于各自正式治理模块。

---

# 88. Gate Status

```text
PENDING
APPROVED
REJECTED
EXPIRED
CANCELLED
```

---

# 89. Approval Binding

Human approval 必须绑定：

```text
exact gateHash
exact subject hash
exact evidence hash
```

---

# 90. Stale Approval

subject/evidence 改变：

```text
approval invalid
```

---

# 91. Approval Is Single-Use

默认：

```text
one gate / one subject state
```

不可转移到新版本。

---

# 92. HumanGate Expiry

可配置：

```text
expiresAt
```

---

# 93. Gate Timeout

超时：

```text
Run → WAITING_HUMAN
```

或按 policy graceful stop。

不能自动批准。

---

# 94. AI Cannot Approve Gate

`decidedBy` 必须为：

```text
HUMAN actor
```

对 required human gates。

---

# 95. Research Budget

统一：

```text
ResearchBudget
├── maxTotalTasks
├── maxIterations
├── maxAIInvocations
├── maxInputTokens
├── maxOutputTokens
├── maxEstimatedCost
├── maxBacktestRuns
├── maxExperimentRuns
├── maxWalkForwardRuns
├── maxShadowCampaigns
├── maxMutationApplications
├── maxCandidateFreezes
├── maxWallClockDuration nullable
└── budgetHash
```

---

# 96. Finite Mandatory Bounds

必须有限：

```text
maxTotalTasks
maxIterations
maxAIInvocations
maxBacktestRuns
maxMutationApplications
```

---

# 97. Budget Snapshot

Run 启动时冻结：

```text
ResearchBudgetSnapshot
```

---

# 98. Budget Counters

```text
ResearchBudgetCounter
├── runId
├── budgetType
├── reserved
├── consumed
├── limit
└── rowVersion
```

---

# 99. Reservation

并发 dispatch 前：

```text
reserve budget atomically
```

---

# 100. Budget Oversubscription

必须防止：

```text
two tasks both see remaining=1
→ both start
```

---

# 101. Budget Release

任务未启动：

```text
release reservation
```

---

# 102. Budget Consume

任务 authoritative started：

```text
consume
```

具体 per-resource policy 明确。

---

# 103. Budget Exhaustion

Run：

```text
graceful terminal
```

StopReason：

```text
BUDGET_EXHAUSTED
```

---

# 104. Budget Exhaustion Is Not Failure

可：

```text
COMPLETED
```

---

# 105. AI Cost Budget

Estimated cost：

```text
operational research limit
```

不参与策略评价。

---

# 106. Stop Conditions

正式：

```text
ResearchStopCondition
```

---

# 107. V1 Stop Reasons

至少：

```text
OBJECTIVE_COMPLETED
NO_FURTHER_ACTION
BUDGET_EXHAUSTED
MAX_ITERATIONS_REACHED
NO_NEW_SEMANTIC_CANDIDATE
EVIDENCE_INCONCLUSIVE_WAIT_FOR_MORE_DATA
HUMAN_REJECTED
MANUAL_STOP
RUNTIME_REVISION_CHANGED
PERMISSION_REVOKED
WORKFLOW_INVALIDATED
SYSTEM_FAILURE
CANCELLED
```

---

# 108. NO_FURTHER_ACTION

AI/human/deterministic workflow 可以得出：

```text
no justified next research step
```

这是合法终点。

---

# 109. Research Need Not Produce Candidate

允许：

```text
Question answered
Hypothesis not supported
No action
Collect more data
```

结束。

---

# 110. Iteration Controller

正式：

```text
ResearchIterationController
├── maxIterations
├── currentIteration
├── nextIterationPolicy
├── stopCriteria
└── controllerHash
```

---

# 111. Iteration Increment

只有完成：

```text
one explicit research iteration boundary
```

后 +1。

---

# 112. Iteration Definition

建议：

```text
context
→ analysis
→ bounded execution
→ evidence
→ review
→ next-step decision
```

作为一次 iteration。

---

# 113. No Recursive Self-Call

AI 不能：

```text
invoke itself recursively
```

绕过 iteration counter。

---

# 114. Nested Workflow

允许有限子 workflow。

---

# 115. Max Nested Depth

由 PermissionProfile：

```text
maxNestedWorkflowDepth
```

控制。

---

# 116. Default V1

推荐：

```text
depth <= 2
```

具体数值配置。

---

# 117. Child Workflow Budget

必须从 parent：

```text
reserve/subtract
```

不能凭空新预算。

---

# 118. No Budget Reset By Child

禁止：

```text
spawn child workflow
→ get fresh full budget
```

---

# 119. Task Result

正式：

```text
ResearchTaskResult
├── researchTaskResultId
├── researchTaskId
├── resultType
├── resultRef
├── resultHash
├── evidenceRefs
├── status
├── completedAt
└── immutable
```

---

# 120. Result Status

```text
SUCCESS
FAILED
INDETERMINATE
CANCELLED
```

---

# 121. Result Type

与 TaskType 对应，例如：

```text
RESEARCH_CONTEXT
AI_ARTIFACT
HYPOTHESIS
COUNTERFACTUAL_RESULT
EXPERIMENT_RESULT
MUTATION_APPLICATION
STRATEGY_DRAFT
CANDIDATE_VALIDATION_OUTCOME
PROMOTION_EVIDENCE
RESEARCH_MEMORY_REVISION
```

---

# 122. Task Result Is Immutable

terminal 后不可修改。

---

# 123. Evidence Binding

每个 Task output 必须：

```text
hash-bound
```

---

# 124. Downstream Input Snapshot

下游 Task 启动前：

```text
freeze exact input refs/hashes
```

---

# 125. No “Latest” During Execution

正式任务不能依赖：

```text
latest StrategyVersion
latest Champion
latest metrics
```

除非 workflow node 专门在 start 前 snapshot。

---

# 126. Dynamic Champion Prohibited

Research workflow 如需 comparator：

```text
freeze exact version
```

---

# 127. Evidence Mutation Detection

如果 source hash 不匹配：

```text
task blocked
run review/fail
```

---

# 128. Workflow Output Contract

每个 node 定义：

```text
output type
schema version
required hashes
```

---

# 129. Schema Mismatch

下游：

```text
cannot consume
```

---

# 130. Research Outcome

顶层：

```text
ResearchOutcome
├── researchOutcomeId
├── researchRunId
├── objectiveRef
├── outcomeType
├── summary
├── evidenceRefs
├── hypothesisRefs
├── candidateRefs
├── promotionEvidenceRefs
├── memoryRefs
├── stopReason
├── outcomeHash
├── completedAt
└── immutable
```

---

# 131. Outcome Type

V1：

```text
QUESTION_ANSWERED
HYPOTHESIS_SUPPORTED
HYPOTHESIS_NOT_SUPPORTED
HYPOTHESIS_INCONCLUSIVE
CANDIDATE_VALIDATED
NO_CANDIDATE_VALIDATED
MORE_DATA_REQUIRED
NO_FURTHER_ACTION
RESEARCH_CANCELLED
RESEARCH_FAILED
```

---

# 132. No BEST_STRATEGY Outcome

禁止：

```text
BEST_STRATEGY_FOUND
WINNER_SELECTED
AUTO_PROMOTED
```

---

# 133. Multiple Candidates

Outcome 可引用：

```text
0..N validatedCandidateRefs
```

无自动排序。

---

# 134. Promotion Evidence Ref

可以有：

```text
0..N
```

但只是 evidence。

---

# 135. AI Final Summary

可以生成：

```text
advisory summary
```

但 Outcome facts 由系统构造。

---

# 136. AI Summary Cannot Change Outcome Type

---

# 137. AI Task Boundary

所有 AI 任务必须走：

```text
AIResearchSession
```

沿用 11A。

---

# 138. No Hidden Direct Model Call

Orchestrator 不允许：

```text
ChatClient.call()
```

散落在 runner 中。

---

# 139. AI Invocation Policy

统一：

```text
AIInvocationPolicy
├── allowedSessionTypes
├── maxConcurrent
├── timeout
├── retry
├── budgetPolicy
└── policyHash
```

---

# 140. AI Context Freeze

每次 AI task：

```text
build/freeze ResearchContextSnapshot
```

---

# 141. Tool Calls

如果 model 使用 tool calling：

```text
every tool call
→ ResearchToolInvocation
```

---

# 142. Research Tool Invocation

```text
ResearchToolInvocation
├── invocationId
├── researchRunId
├── researchTaskId
├── aiResearchSessionId
├── toolId
├── toolHash
├── argumentsHash
├── permissionDecision
├── status
├── resultRef nullable
├── resultHash nullable
├── startedAt
├── completedAt nullable
└── immutable
```

---

# 143. Permission Decision

```text
ALLOW
DENY
```

---

# 144. Authorization Happens Before Tool Execution

不能：

```text
execute then audit
```

---

# 145. Denied Tool Call

持久化：

```text
DENY
reason
```

---

# 146. Tool Argument Validation

必须：

```text
schema validate
scope validate
budget validate
subject validate
```

---

# 147. Tool Output Validation

返回后：

```text
schema + hash
```

验证。

---

# 148. Tool Cannot Return Secret

Research tool contract 禁止 secret。

---

# 149. Tool Side Effect Scope

`RESEARCH_WRITE` 只能改：

```text
research drafts
research memory
research orchestration metadata
```

---

# 150. Tool Cannot Mutate StrategyVersion Directly

Strategy changes 必须：

```text
11B controlled commands
```

---

# 151. Tool Cannot Freeze Candidate Unless Profile Allows

即便允许，也必须：

```text
formal CandidateFreeze command
```

---

# 152. Tool Cannot Promote

无相关 tool。

---

# 153. Deterministic Task vs AI Task

区分：

```text
DETERMINISTIC
AI_ASSISTED
EXTERNAL_RESEARCH_RUN
HUMAN_GATE
CONTROL
```

---

# 154. Scheduler Priority

推荐：

```text
HUMAN_GATE resolution
CONTROL/recovery
deterministic validation
external run orchestration
AI analysis
```

具体可配置。

---

# 155. Resource Scheduling

定义：

```text
ResearchResourcePolicy
├── maxConcurrentTasks
├── maxConcurrentAI
├── maxConcurrentBacktests
├── maxConcurrentWalkForward
├── maxConcurrentCounterfactualRuns
├── maxConcurrentMutations
└── policyHash
```

---

# 156. Shadow Concurrency

Shadow 受：

```text
campaign fairness / real-time event barrier
```

不按普通 worker 并发处理。

---

# 157. Backpressure

下游 backlog 高：

```text
do not enqueue unbounded tasks
```

---

# 158. Scheduling State

可保留：

```text
READY
```

等待资源。

---

# 159. Fairness

同 priority：

```text
run creation ordinal
task ordinal
iteration ordinal
```

稳定调度。

---

# 160. AI Cannot Change Priority Mid-Run

priority 由 workflow/policy。

---

# 161. Pause

命令：

```text
PauseResearchRunCommand
```

---

# 162. Pause Semantics

立即：

```text
stop dispatching new tasks
```

---

# 163. Running Deterministic Task

可安全完成。

---

# 164. Running AI Request

best effort cancel；late response：

```text
audit only
```

除非 run resume policy显式接受。

---

# 165. Running Backtest/Experiment

按下游 cancellation policy。

---

# 166. Running Shadow

按 09A semantics。

---

# 167. Resume

```text
ResumeResearchRunCommand
```

前必须 revalidate：

```text
workflow version available
permission profile still available
runtime revision compatibility
budget counters
source evidence hashes
human approvals freshness
```

---

# 168. Permission Revoked While Paused

不能 resume 被撤销能力。

---

# 169. Runtime Revision Changed

若 workflow research condition绑定 runtime：

```text
resume rejected
```

或终止并 clone new run。

---

# 170. Cancel

```text
CancelResearchRunCommand
```

---

# 171. Cancel Semantics

```text
stop new dispatch
best-effort cancel child work
mark unresolved tasks
retain all evidence
```

---

# 172. Cancel Does Not Delete Drafts

已创建：

```text
Hypothesis DRAFT
Experiment DRAFT
Strategy DRAFT
```

保留 lineage。

---

# 173. Stop Gracefully

可提供：

```text
StopResearchRunCommand
```

完成当前 safe boundary 后：

```text
COMPLETED
```

StopReason：

```text
MANUAL_STOP
```

---

# 174. Recovery

应用重启后：

```text
ResearchRecoveryService
```

扫描：

```text
RUNNING runs
RUNNING tasks
WAITING_EXTERNAL tasks
pending gates
budget reservations
external work refs
```

---

# 175. Recovery Source Of Truth

优先：

```text
PostgreSQL
downstream Public APIs
```

---

# 176. Redis Loss

不能丢：

```text
run state
task state
budget
gate
tool audit
```

---

# 177. Recover External Backtest

根据 externalRunRef：

```text
query Backtest status
```

---

# 178. Recover Walk-Forward

同理。

---

# 179. Recover Shadow

同理。

---

# 180. Recover AI Request

如果 provider request结果无法可靠查询：

按 11A 规则：

```text
FAILED / retry bounded
```

不能伪造 completed。

---

# 181. Recover Mutation

依据：

```text
plan/application idempotency
```

---

# 182. Recover Strategy Draft

依据：

```text
lineage / idempotency
```

---

# 183. Budget Recovery

orphan reservation：

```text
reconcile
```

---

# 184. No Double Consumption

crash 重启不能：

```text
consume budget twice
```

---

# 185. Human Gate Recovery

PENDING gate：

```text
remains PENDING
```

---

# 186. Deadline/Expiry

重启后重新检查：

```text
expiresAt
```

---

# 187. Orchestrator Event Model

建议：

```text
ResearchRunStartedEvent
ResearchTaskReadyEvent
ResearchTaskStartedEvent
ResearchTaskCompletedEvent
ResearchTaskFailedEvent
ResearchHumanGateRequestedEvent
ResearchHumanGateResolvedEvent
ResearchBudgetUpdatedEvent
ResearchRunPausedEvent
ResearchRunResumedEvent
ResearchRunCompletedEvent
ResearchRunFailedEvent
```

---

# 188. Events After Commit

必须：

```text
publish after transaction commit
```

---

# 189. Duplicate Event

consumer：

```text
idempotent
```

---

# 190. No Event As Sole State

事件不是唯一 source of truth。

---

# 191. Transaction Boundary

每次：

```text
task claim
state transition
budget reserve/consume
gate decision
```

使用短 DB transaction。

---

# 192. No DB Transaction Over AI/Backtest/Network

禁止。

---

# 193. Task Claim

多 worker 时：

```text
atomic claim
```

---

# 194. Claim Lease

可用：

```text
lease owner
lease expiry
```

---

# 195. Lease Is Operational Metadata

不进入 semantic hash。

---

# 196. Worker Crash

lease expiry 后：

```text
recovery/reclaim
```

---

# 197. No Duplicate Side Effects

下游命令全部：

```text
idempotency key
```

---

# 198. Research Task Idempotency Key

建议：

```text
workKey + taskHash + inputSnapshotHash
```

---

# 199. Autonomous Boundary Validator

定义：

```text
AutonomousResearchBoundaryValidator
```

---

# 200. It Validates

```text
task type
tool capability
permission profile
autonomy level
subject scope
budget
human gate requirement
production-boundary prohibition
```

---

# 201. Fail Closed

任何未知：

```text
task/tool/permission
```

结果：

```text
DENY
```

---

# 202. No Default-Allow

必须：

```text
explicit allow
```

---

# 203. Production Module Boundary

Research Orchestrator 不依赖：

```text
trading.internal
account.internal
portfolio.internal
infrastructure secret internals
```

---

# 204. No Live Execution Dependency

架构测试：

```text
no LiveExecutionGateway
```

---

# 205. No Promotion Mutation Dependency

可读取：

```text
PromotionEvidence
```

但不能依赖：

```text
PromotionCommandService
```

中的批准/执行命令。

---

# 206. No Live Control Dependency

不能依赖：

```text
LiveTradingControlCommandService
```

---

# 207. No Risk Activation Dependency

不能依赖：

```text
ActivateRiskPolicyCommand
```

---

# 208. No Production Acceptance Mutation

不能创建：

```text
LaunchAuthorization
```

---

# 209. Research Sandbox Semantics

Research 任务产生的策略/实验等：

```text
research-scoped
```

直到正式治理接管。

---

# 210. Strategy Draft

可以创建：

```text
DRAFT
```

---

# 211. Candidate Freeze

根据 Autonomy/Profile：

```text
may require HumanGate
```

---

# 212. Shadow Admission

可作为 research task。

但：

```text
only simulated SHADOW
```

---

# 213. Promotion Evidence

可构建。

---

# 214. Promotion Request

V1 Research Orchestrator 默认：

```text
cannot create
```

---

# 215. Rationale

让 Research boundary 与 Governance boundary：

```text
physically obvious
```

---

# 216. Research Memory Publication

可自动/人工，取决于 profile。

---

# 217. Memory Does Not Grant Capability

即使 Memory 说：

```text
“Candidate looks safe”
```

也不改变权限。

---

# 218. Research Tool Security

每个 Tool adapter 必须：

```text
least privilege
```

---

# 219. Tool Has No Credential Access

AI Tool 不能读取：

```text
exchange API key
DB password
secret token
```

---

# 220. Tool Result Redaction

沿用 11A。

---

# 221. Tool Invocation Limit

Budget 限制：

```text
max tool invocations
```

可选加入总 Budget。

---

# 222. Large Tool Output

使用：

```text
result ref + hash
```

而不是全部塞入 AI prompt。

---

# 223. Research Context Policy

AI Planner/Reviewer 使用：

```text
ResearchContextPolicy
```

控制可见事实。

---

# 224. AI Cannot Request Hidden Production State

超 scope：

```text
tool denied
```

---

# 225. No Secret Error Leakage

Tool failure message 不包含 secret。

---

# 226. Planner Validation Errors

必须结构化：

```text
UNKNOWN_TASK_TYPE
FORBIDDEN_TASK_TYPE
FORBIDDEN_TOOL
PERMISSION_DENIED
BUDGET_EXCEEDED
HUMAN_GATE_REQUIRED
INVALID_DEPENDENCY
CYCLE_DETECTED
NESTED_DEPTH_EXCEEDED
SUBJECT_SCOPE_VIOLATION
PRODUCTION_BOUNDARY_VIOLATION
```

---

# 227. Run Failure Codes

建议：

```text
RESEARCH_WORKFLOW_INVALID
RESEARCH_PERMISSION_INVALID
RESEARCH_BUDGET_INVALID
RESEARCH_RUNTIME_REVISION_CHANGED
RESEARCH_EVIDENCE_HASH_MISMATCH
RESEARCH_TASK_RETRY_EXHAUSTED
RESEARCH_EXTERNAL_RUN_FAILED
RESEARCH_AI_PROVIDER_FAILED
RESEARCH_HUMAN_GATE_REJECTED
RESEARCH_TOOL_DENIED
RESEARCH_TOOL_OUTPUT_INVALID
RESEARCH_BOUNDARY_VIOLATION
RESEARCH_RECOVERY_FAILED
RESEARCH_INTERNAL_FAILURE
```

---

# 228. Boundary Violation

任何试图越界：

```text
deny
audit
high-priority research security alert
```

---

# 229. Boundary Violation Does Not Execute

必须先授权后执行。

---

# 230. Repeated Boundary Attempts

可触发：

```text
ResearchSafetyOverlay = BLOCK_AI_PLANNING
```

---

# 231. No Automatic Live Kill

Research AI 越界尝试默认：

```text
does not directly trigger Live Kill Switch
```

因为没有执行生产 side effect。

但需要：

```text
operator alert
```

---

# 232. If Shared Core Integrity Suspected

由：

```text
system safety / 10D
```

另行处理。

---

# 233. AI Planner Trust Model

Planner 输出被视为：

```text
untrusted proposal
```

直到 validator PASS。

---

# 234. AI Reviewer Trust Model

Reviewer 输出：

```text
advisory artifact
```

不是状态机命令。

---

# 235. Structured AI Plan Schema

必须：

```text
schema versioned
```

---

# 236. Free-Form Planner Output

不能直接执行。

---

# 237. Repair Retry

schema invalid：

```text
bounded repair
```

沿用 11A。

---

# 238. Planner Hallucinated Ref

evidence/strategy/run ref不存在：

```text
plan rejected
```

---

# 239. Planner Stale Ref

hash mismatch：

```text
plan rejected
```

---

# 240. Information Gain

AI 可输出：

```text
expectedInformationGain
```

作为 advisory。

---

# 241. Information Gain Is Not Authority

不能：

```text
auto override budget/human gate
```

---

# 242. Research Priority

可以由：

```text
workflow
human
```

设置。

AI 只能建议。

---

# 243. Program-Level Scheduling

多 Program 时：

```text
bounded fair scheduler
```

---

# 244. No One Program Starvation

建议：

```text
weighted round-robin / bounded fairness
```

具体实现可简化。

---

# 245. Program Quota

可定义：

```text
maxActiveRunsPerProgram
```

---

# 246. Global Research Quota

定义：

```text
GlobalResearchQuota
```

防止研究影响 Live core。

---

# 247. CPU/DB Protection

Research heavy workloads：

```text
bounded pools
lower priority
```

---

# 248. Live Core Priority

正式：

```text
Live market/trading/account
> research workloads
```

---

# 249. Backtest Resource Isolation

使用：

```text
bounded executor / worker pool
```

---

# 250. AI Resource Isolation

独立：

```text
bounded executor
```

---

# 251. DB Query Isolation

Research 大查询：

```text
pagination
streaming
timeouts
```

---

# 252. No Full Database Scan Per Planner Tick

---

# 253. Research Scheduler Tick

必须：

```text
bounded work per tick
```

---

# 254. No Busy Loop

无 READY task 时：

```text
sleep/event-driven
```

---

# 255. Workflow Version Upgrade

运行中的 Run：

```text
stays on frozen old version
```

---

# 256. New Workflow Version

仅新 Run 使用。

---

# 257. Permission Version Upgrade

同理。

---

# 258. Model Upgrade Mid-Run

每个 AI Session 自己冻结 model config。

Workflow 若要求一致 model：

```text
policy must state
```

---

# 259. AI Model Difference

不自动当 research evidence difference。

---

# 260. Model Drift

可影响：

```text
interpretation/proposal
```

但不影响 deterministic metric authority。

---

# 261. Research Run Hash

覆盖：

```text
programHash
workflowHash
permissionProfileHash
budgetHash
objectiveHash
initial subject/evidence hashes
```

排除：

```text
UUID
startedAt
worker
```

---

# 262. Research Outcome Hash

覆盖：

```text
runHash
terminal task result hashes
stop reason
hypothesis refs/hashes
candidate refs/hashes
promotion evidence refs/hashes
memory refs/hashes
outcome type
```

---

# 263. Operational Order Excluded

不同 worker completion order：

```text
does not change outcomeHash
```

---

# 264. Research Replay

11E 不要求：

```text
byte-identical AI replay
```

---

# 265. Research Reproducibility

正式区分：

```text
deterministic task reproducibility
AI session provenance
workflow reproducibility
```

---

# 266. Same AI Inputs

不保证：

```text
same wording
```

---

# 267. But Must Preserve

```text
context
prompt
model config
response
artifact
```

完整审计。

---

# 268. Research Program Template

可预置：

```text
Candidate Improvement Program
Failure Analysis Program
Parameter Sensitivity Program
Execution Stress Program
Shadow Follow-Up Program
```

---

# 269. Templates Are Not Hidden Logic

都应映射为：

```text
versioned WorkflowDefinition
```

---

# 270. No Hardcoded “AI Loop” Service

不要创建：

```java
while(true) {
  askAi();
  backtest();
}
```

---

# 271. Research Workflow Compiler

可实现：

```text
ResearchWorkflowCompiler
```

将 Definition：

```text
→ validated immutable executable graph snapshot
```

---

# 272. Compiled Workflow Snapshot

```text
CompiledResearchWorkflow
├── workflowVersionId
├── workflowHash
├── topologicalOrder
├── iterationControllers
├── permissionRequirements
├── budgetRequirements
├── terminalRules
└── compiledHash
```

---

# 273. Compile Is Deterministic

same workflow definition：

```text
same compiledHash
```

---

# 274. Compilation Does Not Execute

---

# 275. Research Run Start

流程：

```text
load active workflow version
load active permission profile
freeze budget
compile workflow
validate boundary
snapshot objective/subjects
persist READY run
explicit start
```

---

# 276. Explicit Start

即使 Program ACTIVE：

```text
new Run
```

需要 explicit command 或 scheduled research policy。

---

# 277. Scheduled Research

V1 可支持：

```text
manual schedule configuration
```

但不是必需。

---

# 278. If Scheduled

必须：

```text
bounded frequency
no overlapping run unless allowed
same permission/budget controls
```

---

# 279. No Continuous Unbounded Daemon

---

# 280. Human Gate Workflow Example

```text
Context
→ AI Hypothesis Proposal
→ Human APPROVE_HYPOTHESIS_REGISTRATION
→ Register Hypothesis
→ Counterfactual Study
→ Evaluate
→ AI Review
→ Human APPROVE_NEXT_ITERATION
→ Mutation
→ Candidate Validation
```

---

# 281. Supervised Workflow Example

```text
Context
→ approved Experiment Draft
→ Experiment
→ Metrics
→ AI Review
→ WAITING_HUMAN
```

---

# 282. Bounded Autonomous Example

```text
Context
→ AI Review
→ validated low-risk research plan
→ Backtest / Experiment
→ Evidence
→ AI Review
→ bounded next proposal
→ Mutation Draft
→ Human Gate before Candidate Freeze
```

---

# 283. No Production Example

不存在：

```text
AI Review
→ Promote
→ Live
```

---

# 284. Research Boundary Table

| Capability | ASSISTED | SUPERVISED | BOUNDED_AUTONOMOUS |
|---|---:|---:|---:|
| Read frozen evidence | Yes | Yes | Yes |
| Search Research Memory | Yes | Yes | Yes |
| Generate AI Research Artifact | Yes | Yes | Yes |
| Create Hypothesis DRAFT | Yes | Yes | Yes |
| Start deterministic Backtest automatically | No | Policy | Policy |
| Start Experiment automatically | No | Policy | Policy |
| Apply approved Mutation Plan | No | Policy | Policy |
| Materialize Strategy DRAFT | No | Human/Policy | Policy |
| Freeze CANDIDATE | No | Human Gate | Human Gate by default |
| Start Shadow research | No | Human/Policy | Policy |
| Build Promotion Evidence | No | Policy | Policy |
| Approve Promotion | Never | Never | Never |
| Switch Champion | Never | Never | Never |
| Enable Live | Never | Never | Never |
| Change RiskPolicy | Never | Never | Never |
| Arm Production Side Effect | Never | Never | Never |

---

# 285. Policy Means Explicit Configuration

表中的：

```text
Policy
```

不表示默认允许。

必须：

```text
permission profile explicitly allow
```

---

# 286. Research Governance Actor

建议：

```text
RESEARCH_VIEWER
RESEARCHER
RESEARCH_ADMIN
```

---

# 287. Research Roles Do Not Imply Live Roles

`RESEARCH_ADMIN`：

```text
≠ LIVE_ADMIN
```

---

# 288. No Role Inheritance To Production

---

# 289. Human Gate Required Role

由：

```text
ResearchPermissionProfile
```

定义。

---

# 290. Audit Actor

记录：

```text
HUMAN
AI_SESSION
SYSTEM
```

---

# 291. Research Orchestration Audit

定义：

```text
ResearchOrchestrationAuditRecord
```

---

# 292. Audit Actions

至少：

```text
PROGRAM_CREATED
PROGRAM_ACTIVATED
WORKFLOW_VERSION_ACTIVATED
RUN_CREATED
RUN_VALIDATED
RUN_STARTED
TASK_READY
TASK_STARTED
TASK_COMPLETED
TASK_FAILED
TASK_RETRIED
TOOL_ALLOWED
TOOL_DENIED
HUMAN_GATE_CREATED
HUMAN_GATE_APPROVED
HUMAN_GATE_REJECTED
RUN_PAUSED
RUN_RESUMED
RUN_STOPPED
RUN_CANCELLED
BUDGET_RESERVED
BUDGET_CONSUMED
BUDGET_RELEASED
BOUNDARY_VIOLATION
OUTCOME_FINALIZED
RUN_COMPLETED
RUN_FAILED
```

---

# 293. Audit Append-Only

不可普通 API 修改。

---

# 294. Persistence Tables

建议：

```text
research_program
research_objective
research_workflow_definition
research_workflow_version
research_workflow_node
research_workflow_dependency
research_permission_profile
research_run
research_task
research_task_attempt
research_task_result
research_human_gate
research_human_gate_decision
research_budget_snapshot
research_budget_counter
research_budget_reservation
research_tool_definition
research_tool_invocation
research_safety_overlay
research_outcome
research_orchestration_audit
```

---

# 295. Existing Tables

不要复制：

```text
ai_research_session
research_context_snapshot
research_memory_*
evolution_*
hypothesis_*
counterfactual_*
```

只引用 ID/hash。

---

# 296. Foreign Keys

跨模块 DB FK 是否使用取决于当前 module persistence convention。

至少 application-level integrity 必须实现。

---

# 297. No Direct Cross-Module Repository

Orchestrator 用：

```text
public APIs
events
```

---

# 298. Program Hash Uniqueness

不强制 semantic unique。

允许同一 Program Definition 多次创建业务 Program。

---

# 299. Workflow Human Version Unique

```text
unique(workflow_definition_id, human_version)
```

---

# 300. Run One Frozen Workflow

每 Run：

```text
exactly one workflowVersionId
```

---

# 301. Task WorkKey Unique

```text
unique(research_run_id, work_key)
```

---

# 302. Human Gate Active Uniqueness

同 subject/task：

```text
one pending gate
```

---

# 303. Budget Counter Atomicity

DB concurrency-safe。

---

# 304. Tool Invocation Audit Immutable

---

# 305. Outcome Immutable

terminal 后不可修改。

新研究：

```text
new Run
```

---

# 306. No Hard Delete

正式：

```text
workflow versions
runs
tasks
results
gates
budget history
tool invocations
outcomes
audit
```

不 hard delete。

---

# 307. Public API

建议：

```text
CreateResearchProgramCommand
ActivateResearchProgramCommand
PauseResearchProgramCommand
ArchiveResearchProgramCommand

CreateResearchWorkflowVersionCommand
ValidateResearchWorkflowVersionCommand
ActivateResearchWorkflowVersionCommand
GetResearchWorkflowQuery

CreateResearchRunCommand
ValidateResearchRunCommand
StartResearchRunCommand
PauseResearchRunCommand
ResumeResearchRunCommand
StopResearchRunCommand
CancelResearchRunCommand

GetResearchRunQuery
ListResearchRunsQuery
GetResearchTaskQuery
ListResearchTasksQuery

ResolveResearchHumanGateCommand
GetResearchHumanGateQuery
ListPendingResearchHumanGatesQuery

GetResearchBudgetQuery
GetResearchOutcomeQuery

SetResearchSafetyOverlayCommand
GetResearchSafetyOverlayQuery
```

---

# 308. Internal APIs

建议：

```text
ResearchTaskDispatcher
ResearchTaskExecutorRegistry
ResearchWorkflowCompiler
ResearchPlanValidator
AutonomousResearchBoundaryValidator
ResearchRecoveryService
ResearchBudgetService
```

---

# 309. Executor Registry

每 TaskType：

```text
one executor adapter
```

---

# 310. No Giant Switch

避免：

```java
switch(taskType) {
  // thousands lines
}
```

使用：

```text
registered executor
```

---

# 311. Executor Interface

建议：

```java
public interface ResearchTaskExecutor {
    ResearchTaskType supports();
    ResearchTaskExecutionResult execute(ResearchTaskExecutionContext context);
}
```

---

# 312. Async External Task

可返回：

```text
WAITING_EXTERNAL + externalRef
```

---

# 313. Human Gate Executor

只创建：

```text
HumanGate
```

不阻塞 thread。

---

# 314. Iteration Controller Executor

纯：

```text
budget/stop/next-step decision
```

不直接调用 AI。

---

# 315. AI Planner Executor

通过：

```text
AIResearchSession
```

生成 plan proposal。

---

# 316. Plan Validator Separate

不由 AI Planner 自己验证自己。

---

# 317. Tool Execution Gateway

建议：

```text
ResearchToolExecutionGateway
```

统一：

```text
authorize
validate
execute
audit
```

---

# 318. No Direct Tool Adapter Call From Model Layer

---

# 319. Frontend — Research Programs

新增：

```text
Research Programs
Research Runs
Human Gates
```

---

# 320. Program View

展示：

```text
objective
workflow
autonomy level
permission profile
status
active run
```

---

# 321. Run View

展示：

```text
status
phase
iteration
budget
tasks
human gates
AI sessions
external runs
stop reason
outcome
```

---

# 322. Workflow Graph

可视化：

```text
nodes
dependencies
current task states
```

---

# 323. Boundary View

明确展示：

```text
Allowed research capabilities
Forbidden production capabilities
```

---

# 324. Autonomy Badge

显示：

```text
ASSISTED
SUPERVISED
BOUNDED_AUTONOMOUS
```

---

# 325. No “FULL AUTO” Label

---

# 326. Budget Panel

展示：

```text
task count
iterations
AI invocations
tokens/cost
Backtests
WalkForward
Shadow
mutations
candidate freezes
elapsed time
```

---

# 327. Human Gate Queue

显示：

```text
gate type
subject
evidence
requestedAt
expiry
required role
```

---

# 328. Gate Approval UI

必须展示：

```text
exact subject hash
exact evidence hash
consequence
```

---

# 329. Gate Reject

要求：

```text
reason
```

---

# 330. Tool Audit View

展示：

```text
tool
allow/deny
arguments hash
result hash
AI session
```

不显示 secret。

---

# 331. Boundary Violation UI

高可见：

```text
FORBIDDEN ACTION BLOCKED
```

---

# 332. Run Controls

```text
Pause
Resume
Stop Gracefully
Cancel
```

---

# 333. No Production Controls In Research UI

不显示：

```text
Enable Live
Arm Production
Approve Promotion
Activate Risk
```

---

# 334. Research Outcome View

展示：

```text
questions
hypotheses
candidates
evidence
memory
promotion evidence refs
stop reason
```

---

# 335. No Winner UI

不自动：

```text
Best Strategy
Top Candidate
```

---

# 336. SSE

可推送：

```text
ResearchProgramUpdated
ResearchRunUpdated
ResearchTaskUpdated
ResearchHumanGateRequested
ResearchHumanGateResolved
ResearchBudgetUpdated
ResearchBoundaryViolation
ResearchOutcomeCreated
```

---

# 337. SSE Is Projection

reload：

```text
Query API
```

---

# 338. Observability Metrics

建议：

```text
qsp_research_programs_total{status,autonomy}
qsp_research_runs_total{status,autonomy}
qsp_research_tasks_total{type,status}
qsp_research_task_duration_seconds{type}
qsp_research_task_retry_total{type,reason}
qsp_research_human_gates_total{type,status}
qsp_research_human_gate_wait_seconds{type}
qsp_research_budget_consumed{type}
qsp_research_budget_rejected_total{type}
qsp_research_tool_invocations_total{tool,result}
qsp_research_boundary_denied_total{reason}
qsp_research_runs_stopped_total{reason}
qsp_research_recovery_total{result}
```

---

# 339. No High Cardinality Tags

禁止：

```text
runId
programId
taskId
strategyVersionId
artifactId
actorId
hash
```

---

# 340. Alerts

至少：

```text
research boundary violation
repeated forbidden tool requests
budget counter inconsistency
stuck RUNNING task
stuck WAITING_EXTERNAL task
workflow corruption
permission profile missing
evidence hash mismatch
recovery failure
human gate backlog excessive
AI planner invalid-plan spike
```

---

# 341. Research Alert Does Not Halt Live By Default

---

# 342. Structured Logs

字段：

```text
programId
runId
workflowVersion
autonomyLevel
taskType
taskOrdinal
attemptNo
workKey
toolName
permissionDecision
gateType
budgetType
reasonCode
outcomeType
```

---

# 343. No Secret Logging

---

# 344. Configuration

建议：

```text
qsp.research.orchestrator.enabled=false
qsp.research.autonomous.enabled=false
qsp.research.scheduler.max-concurrent-tasks
qsp.research.scheduler.max-tasks-per-tick
qsp.research.recovery.enabled=true
qsp.research.boundary.fail-closed=true
qsp.research.human-gate.default-expiry
qsp.research.max-nested-workflow-depth
```

---

# 345. Safe Defaults

正式：

```text
qsp.research.orchestrator.enabled=false
qsp.research.autonomous.enabled=false
qsp.research.boundary.fail-closed=true
```

---

# 346. AI Disabled

Orchestrator 可继续执行：

```text
deterministic research workflows
```

如果 workflow 不需要 AI。

---

# 347. AI Required Task

provider unavailable：

```text
task failure / hold
```

不影响 Live。

---

# 348. Live Priority

Research executor starvation：

```text
acceptable
```

比影响 Live 更安全。

---

# 349. Security Tests

必须证明：

```text
no path from AI tool registry to LiveExecutionGateway
no path from Research Orchestrator to Promotion approval
no path to Champion switch
no path to LiveTradingControl mutation
no path to RiskPolicy activation
no path to ProductionSideEffectGuard arm
no shell
no arbitrary SQL
no secret read
```

---

# 350. Test Strategy

必须覆盖：

```text
workflow graph
cycle detection
iteration bound
permission profiles
autonomy levels
tool registry
tool authorization
human gates
budget atomicity
task idempotency
retry
timeout
pause/resume/cancel
recovery
external runs
AI plan validation
boundary violations
output hashing
module boundaries
PostgreSQL Testcontainers
```

---

# 351. Test — Workflow DAG

valid DAG PASS。

---

# 352. Test — Cycle Detection

A→B→A：

```text
reject
```

---

# 353. Test — Iteration Controller Allowed

bounded loop通过。

---

# 354. Test — Unbounded Iteration

reject。

---

# 355. Test — No Terminal Path

workflow invalid。

---

# 356. Test — Unknown Task Type

reject。

---

# 357. Test — Forbidden Production Task

reject。

---

# 358. Test — Workflow Hash Deterministic

metadata独立。

---

# 359. Test — ACTIVE Workflow Immutable

通过。

---

# 360. Test — Run Freezes Workflow

mid-run new version不影响。

---

# 361. Test — ASSISTED

AI proposal不能auto-execute research action。

---

# 362. Test — SUPERVISED

deterministic tasks可policy自动，AI next-step需HumanGate。

---

# 363. Test — BOUNDED_AUTONOMOUS

仅research tasks自动。

---

# 364. Test — No FULL_AUTONOMOUS

enum不存在。

---

# 365. Test — Autonomy Cannot Escalate

mid-run reject。

---

# 366. Test — Permission Frozen

profile改变不扩大running run。

---

# 367. Test — Restrictive Overlay

可即时收紧。

---

# 368. Test — Overlay Cannot Expand

reject。

---

# 369. Test — Human Gate Exact Hash

subject改变后approval stale。

---

# 370. Test — AI Cannot Approve Gate

reject。

---

# 371. Test — Gate Expiry

expired不能执行。

---

# 372. Test — Budget Finite

required bounds存在。

---

# 373. Test — Budget Reservation Atomic

并发不oversubscribe。

---

# 374. Test — Budget Release

未启动task正确释放。

---

# 375. Test — Budget Consume Once

crash/retry不double consume。

---

# 376. Test — Budget Exhaustion

graceful stop。

---

# 377. Test — Budget Exhaustion Not Failed

可COMPLETED。

---

# 378. Test — Child Workflow No Budget Reset

通过。

---

# 379. Test — Nested Depth

超限reject。

---

# 380. Test — AI Plan Is Proposal

不能直接执行。

---

# 381. Test — AI Invents Task

reject。

---

# 382. Test — AI Invents Tool

reject。

---

# 383. Test — AI Expands Permission

reject。

---

# 384. Test — AI Stale Ref

reject。

---

# 385. Test — AI Hallucinated Evidence

reject。

---

# 386. Test — Tool Explicit Allow

allowlisted + permission only。

---

# 387. Test — Unknown Tool Fail Closed

DENY。

---

# 388. Test — Forbidden PlaceLiveOrder

tool不存在/deny。

---

# 389. Test — Forbidden CancelLiveOrder

deny。

---

# 390. Test — Forbidden EnableLive

deny。

---

# 391. Test — Forbidden Risk Activation

deny。

---

# 392. Test — Forbidden Promotion Approval

deny。

---

# 393. Test — Forbidden Champion Switch

deny。

---

# 394. Test — Forbidden Arm Production

deny。

---

# 395. Test — No Shell

registry无shell。

---

# 396. Test — No SQL

registry无arbitrary SQL。

---

# 397. Test — No Secret Read

registry无secret capability。

---

# 398. Test — Authorization Before Execution

denied tool无side effect。

---

# 399. Test — Tool Args Schema

invalid rejected。

---

# 400. Test — Tool Scope

out-of-scope subject rejected。

---

# 401. Test — Tool Output Hash

保存正确。

---

# 402. Test — Tool Output Secret Redaction

通过。

---

# 403. Test — Work Key Unique

duplicate tick不重复 task。

---

# 404. Test — Task Result Immutable

通过。

---

# 405. Test — Downstream Input Frozen

latest changes不影响running task。

---

# 406. Test — Dynamic Champion Not Used

comparator exact version frozen。

---

# 407. Test — Retry Infra Only

通过。

---

# 408. Test — No Retry Research FAIL

通过。

---

# 409. Test — Timeout Hold

按policy。

---

# 410. Test — Pause Stops Dispatch

通过。

---

# 411. Test — Late AI Response After Pause

不会自动materialize。

---

# 412. Test — Resume Revalidates Permission

通过。

---

# 413. Test — Resume Runtime Mismatch

拒绝。

---

# 414. Test — Cancel Retains Evidence

通过。

---

# 415. Test — Cancel Retains Draft

通过。

---

# 416. Test — Recovery Running Backtest

从external ref恢复。

---

# 417. Test — Recovery WalkForward

通过。

---

# 418. Test — Recovery Shadow

通过。

---

# 419. Test — Recovery Mutation

idempotent。

---

# 420. Test — Recovery Draft

lineage关联。

---

# 421. Test — Redis Loss

authoritative run/task/gate/budget不丢。

---

# 422. Test — Human Gate Recovery

仍PENDING。

---

# 423. Test — Event Duplicate

consumer幂等。

---

# 424. Test — No Event Sole State

DB重建projection。

---

# 425. Test — Task Claim Concurrency

one worker wins。

---

# 426. Test — Worker Crash Lease

可reclaim。

---

# 427. Test — Boundary Violation Audit

有DENY/audit/alert。

---

# 428. Test — Repeated Violation Overlay

可BLOCK_AI_PLANNING。

---

# 429. Test — Research Violation No Live Kill

默认不直接调用10D。

---

# 430. Test — Planner Structured Schema

free prose不可执行。

---

# 431. Test — Planner Repair Bounded

无无限retry。

---

# 432. Test — Information Gain Advisory

不能override budget/gate。

---

# 433. Test — Research Priority Not AI Controlled

通过。

---

# 434. Test — Program Fair Scheduling

一个Program不永久starve其他。

---

# 435. Test — Global Quota

研究资源受限。

---

# 436. Test — Live Priority

research saturation不阻塞Live executor。

---

# 437. Test — Workflow Compile Deterministic

same definition same compiled hash。

---

# 438. Test — Program Run Explicit Start

ACTIVE Program不自动无限运行。

---

# 439. Test — Scheduled No Overlap

按policy。

---

# 440. Test — Research Outcome No Winner

enum无BEST/WINNER。

---

# 441. Test — Outcome AI Summary Cannot Change Facts

通过。

---

# 442. Test — Outcome Hash Deterministic

completion order不影响。

---

# 443. Test — AI Model Drift Does Not Change Metric Authority

通过。

---

# 444. Test — Research UI No Production Controls

通过。

---

# 445. Test — Metrics Cardinality

通过。

---

# 446. Architecture Tests

必须断言：

```text
research orchestrator has no LiveExecutionGateway dependency
research orchestrator has no LiveTradingControl command dependency
research orchestrator has no RiskPolicy activation dependency
research orchestrator has no ProductionSideEffectGuard arm dependency
research orchestrator has no Promotion approval dependency
research orchestrator has no Champion mutation dependency
research orchestrator has no arbitrary shell executor
research orchestrator has no arbitrary SQL executor
AI tool registry contains only research capabilities
strategy module does not depend on research.internal
trading module does not depend on research.internal
live core does not depend on ResearchOrchestrator availability
AI planner output must pass boundary validator
```

---

# 447. PostgreSQL Testcontainers

覆盖：

```text
workflow version immutability
workflow hash
task work-key uniqueness
run state transitions
permission profile persistence
human gate concurrency
budget reservation atomicity
task claim concurrency
attempt history
result immutability
tool invocation audit
safety overlay persistence
pause/resume
restart recovery
outcome immutability
audit append-only
```

---

# 448. Performance Requirements

Research Orchestrator 不在 Live hot path。

必须：

```text
bounded scheduler work
bounded query page size
bounded task graph size
bounded nested depth
bounded concurrent workers
bounded AI calls
bounded external runs
bounded memory retrieval
bounded prompt context
```

---

# 449. Max Workflow Nodes

配置：

```text
maxWorkflowNodes
```

---

# 450. Max Dependencies

配置：

```text
maxWorkflowEdges
```

---

# 451. Max Ready Tasks Per Tick

配置。

---

# 452. No Whole-History Scan Every Tick

---

# 453. Task Graph Pagination

UI/API 大 workflow：

```text
paged / summarized
```

---

# 454. Research Data Retention

正式 metadata/audit：

```text
no hard delete
```

大 raw AI payload：

```text
retention policy
```

沿用 11A。

---

# 455. Implementation Tasks

## Task 1 — Research Program Domain

实现：

```text
ResearchProgram
ResearchObjective
ResearchRun
ResearchOutcome
```

## Task 2 — Workflow Domain

实现：

```text
ResearchWorkflowDefinition
ResearchWorkflowVersion
ResearchTaskNode
ResearchTaskDependency
```

## Task 3 — Workflow Compiler / Validator

实现：

```text
DAG validation
bounded iteration validation
terminal path validation
permission requirements
workflow hash
compiled hash
```

## Task 4 — Autonomy / Permission

实现：

```text
AutonomyLevel
ResearchPermissionProfile
ResearchSafetyOverlay
```

## Task 5 — Research Tool Registry

实现：

```text
ResearchToolDefinition
ResearchToolRegistry
ResearchToolExecutionGateway
ResearchToolInvocation
```

## Task 6 — Autonomous Boundary Validator

实现 fail-closed：

```text
task
tool
permission
scope
budget
human gate
production boundary
```

## Task 7 — Task Runtime

实现：

```text
ResearchTask
ResearchTaskAttempt
ResearchTaskResult
work key
claim/lease
idempotency
```

## Task 8 — Executor Registry

为每个 TaskType 注册 executor。

禁止 giant switch。

## Task 9 — AI Planner

通过 11A AIResearchSession：

```text
structured ResearchPlanProposal
```

## Task 10 — Plan Validator

AI plan 不直接执行。

## Task 11 — Human Gates

实现：

```text
HumanGate
approval hash binding
expiry
review queue
```

## Task 12 — Budget

实现：

```text
ResearchBudgetSnapshot
atomic counters
reservations
consumption/release
```

## Task 13 — Iteration Controller

实现：

```text
finite maxIterations
next-step policy
stop conditions
```

## Task 14 — Pause / Resume / Stop / Cancel

完整 lifecycle。

## Task 15 — Recovery

实现：

```text
run/task recovery
external run reconciliation
budget reconciliation
pending gate recovery
```

## Task 16 — External Adapters

对接：

```text
Backtest
Experiment
WalkForward
Shadow
Evolution Mutation
Candidate Validation
Hypothesis/Counterfactual
Research Memory
Promotion Evidence builder
```

只走 Public API。

## Task 17 — Persistence

Flyway + jOOQ 实现 294 节。

## Task 18 — Events / Outbox

可靠 after-commit event。

## Task 19 — Public API

实现 307 节。

## Task 20 — Frontend

实现：

```text
Research Programs
Runs
Workflow Graph
Task Timeline
Human Gates
Budget
Tool Audit
Boundary
Outcome
```

## Task 21 — Observability

metrics / alerts / structured logs。

## Task 22 — Security / Architecture Tests

完成 349、446 节。

## Task 23 — Functional Tests

完成 350～445 节。

---

# 456. Acceptance Criteria

完成后必须满足：

1. Research Automation 与 Production Automation 分离。
2. Research Orchestration 与 Trading Orchestration 分离。
3. AI Tool Call 不等于 arbitrary capability。
4. Research Completion 不等于 Promotion Eligibility。
5. Promotion Eligibility 不等于 Promotion Approval。
6. Champion 不等于 Live Enabled。
7. Research Budget 不等于 Capital Budget。
8. AI Confidence 不等于 Governance Authority。
9. AI Plan 不等于 executable production plan。
10. Research Orchestrator 无Live下单权限。
11. 无Live cancel权限。
12. 无Live enable权限。
13. 无ProductionSideEffectGuard arm权限。
14. 无RiskPolicy activation权限。
15. 无Kill Switch clear权限。
16. 无Promotion approve权限。
17. 无Champion switch权限。
18. 无production deploy权限。
19. 无arbitrary shell。
20. 无arbitrary SQL。
21. AI只通过allowlisted research tools。
22. AI不能动态安装新tool。
23. AI plan执行前必须validate。
24.所有autonomous loop有限budget。
25.所有autonomous loop有terminal condition。
26.所有autonomous loop可pause。
27.所有autonomous loop可cancel。
28.所有autonomous loop可recover。
29.所有autonomous action可audit。
30. research evidence immutable。
31. research tasks幂等。
32. PostgreSQL是workflow source of truth。
33. Redis可重建。
34. Research/AI disabled不影响Live core。
35. ResearchProgram完成。
36. Program status完整。
37. Program是long-lived governance container。
38. ResearchRun完成。
39. Run status完整。
40. READY语义严格。
41. COMPLETED不代表策略优秀。
42. FAILED仅workflow/system failure。
43. WAITING_HUMAN显式。
44. ResearchObjective完成。
45. SuccessDefinition仅研究目标。
46.禁止make money/promote/live作为自动执行终点。
47. WorkflowDefinition完成。
48. WorkflowVersion完成。
49. ACTIVE immutable。
50.普通graph是DAG。
51. iteration必须显式controller。
52.无arbitrary cycles。
53. ResearchTaskType完整。
54. BUILD_PROMOTION_EVIDENCE仅构建evidence。
55. TaskNode完成。
56. Dependency完成。
57. DependencyType完整。
58. dependency condition typed。
59.无arbitrary condition DSL。
60. workflow激活前完整validation。
61. workflow hash canonical。
62. ResearchTask完成。
63. TaskState完整。
64. BLOCKED/READY语义明确。
65. WAITING_EXTERNAL支持。
66. WAITING_HUMAN支持。
67. required task不能silent skip。
68. WorkKey稳定。
69. duplicate tick幂等。
70. TaskAttempt完成。
71. attempt status完整。
72. retry只infra。
73.研究结论FAIL不重跑求PASS。
74. evaluator FAIL不重跑求PASS。
75. retry policy完成。
76. timeout policy完成。
77. AIResearchPlanner可选。
78. AI Plan结构化。
79. AI Plan不直接执行。
80. PlanValidator完成。
81. AI不能invent task type。
82. AI不能invent tool。
83. AI不能扩大permissions。
84. ResearchToolRegistry完成。
85. ToolDefinition versioned。
86. capability class限制研究。
87. side effect class限制研究。
88. registry无production capability class。
89. AI tool allowlist受profile控制。
90. PlaceLiveOrder tool不存在。
91. CancelLiveOrder tool不存在。
92. EnableLive tool不存在。
93. Risk activate tool不存在。
94. ClearKillSwitch tool不存在。
95. ApprovePromotion tool不存在。
96. SwitchChampion tool不存在。
97. DeployRelease tool不存在。
98. shell tool不存在。
99. arbitrary SQL tool不存在。
100. secret read tool不存在。
101. Prompt不是security boundary。
102. security靠registry/module/auth。
103. PermissionProfile完成。
104. profile status完整。
105. ACTIVE profile immutable。
106. AutonomyLevel只有ASSISTED/SUPERVISED/BOUNDED_AUTONOMOUS。
107. ASSISTED语义正确。
108. SUPERVISED语义正确。
109. BOUNDED_AUTONOMOUS语义正确。
110.无FULL_AUTONOMOUS。
111. autonomy level run内冻结。
112. permission hash run内冻结。
113. profile变化不自动扩权。
114. restrictive overlay完成。
115. overlay只收紧。
116. HumanGate完成。
117. gate types完整。
118. gate不包含promotion/live/risk governance。
119. gate status完整。
120. approval绑定exact hashes。
121. stale approval失效。
122. approval single-use。
123. gate expiry支持。
124. timeout不自动approve。
125. AI不能approve required human gate。
126. ResearchBudget完成。
127. finite mandatory bounds完成。
128. budget snapshot run启动冻结。
129. budget counters完成。
130. reservation原子。
131.并发不oversubscribe。
132. release正确。
133. consume once。
134. budget exhausted graceful stop。
135. budget exhaustion不是failure。
136. stop conditions完整。
137. NO_FURTHER_ACTION合法。
138. research不必产出candidate。
139. IterationController完成。
140. maxIterations有限。
141. iteration boundary明确。
142. AI不能recursive self-call绕计数。
143. nested workflow受限。
144. child budget来自parent。
145. child不能重置budget。
146. TaskResult完成。
147. result statuses完整。
148. result types完整。
149. result immutable。
150. task output hash-bound。
151. downstream input freeze。
152.运行中不依赖unfrozen latest。
153. comparator exact version frozen。
154. source hash mismatch阻止任务。
155. output contract versioned。
156. schema mismatch不能消费。
157. ResearchOutcome完成。
158. outcome types完整。
159.无BEST_STRATEGY outcome。
160. multiple validated candidates无自动排序。
161. PromotionEvidence refs仅evidence。
162. AI summary不能改outcome type。
163.所有AI任务复用AIResearchSession。
164. runner无散落direct model call。
165. AIInvocationPolicy完成。
166.每次AI task context frozen。
167. tool call全部持久化。
168. ToolInvocation字段完整。
169. authorization before execution。
170. denied invocation有audit。
171. arguments schema/scope/budget验证。
172. output schema/hash验证。
173. tool output无secret。
174. RESEARCH_WRITE仅研究范围。
175. StrategyVersion mutation走11B正式命令。
176. candidate freeze受profile/gate。
177. promotion tool不存在。
178. deterministic/AI/external/human/control task分类明确。
179. resource policy完成。
180. shadow保留fairness barrier。
181. backpressure完成。
182. READY任务可等待资源。
183. stable scheduling完成。
184. AI不能改priority。
185. Pause完成。
186. pause停止新dispatch。
187. running deterministic task可安全完成。
188. late AI response不自动执行。
189. resume重新检查权限。
190. resume重新检查runtime。
191. revoked permission不能resume越权。
192. Cancel完成。
193. cancel保留evidence。
194. cancel保留draft lineage。
195. graceful Stop完成。
196. ResearchRecoveryService完成。
197. recovery读取PostgreSQL。
198. Redis loss不丢authoritative state。
199. Backtest recovery完成。
200. WalkForward recovery完成。
201. Shadow recovery完成。
202. AI recovery不伪造结果。
203. Mutation recovery幂等。
204. Draft recovery幂等。
205. budget recovery完成。
206. no double consumption。
207. HumanGate recovery完成。
208. expiry重检查。
209. event model完成。
210. events after commit。
211. duplicate events幂等。
212. event不是唯一state。
213. transaction短小。
214.不跨AI/network持有DB transaction。
215. task claim原子。
216. lease可选完成。
217. lease不进入semantic hash。
218. worker crash可reclaim。
219. downstream命令有idempotency key。
220. AutonomousBoundaryValidator完成。
221. validator检查task/tool/permission/scope/budget/gate/boundary。
222.未知能力fail closed。
223.无default allow。
224.无cross-module internal repository access。
225.无LiveExecutionGateway dependency。
226.无Promotion mutation dependency。
227.无LiveControl mutation dependency。
228.无Risk activation dependency。
229.无LaunchAuthorization creation。
230. research sandbox semantics明确。
231.只能创建Strategy DRAFT。
232. candidate freeze正式受控。
233. shadow只模拟。
234.可build PromotionEvidence。
235.不能create PromotionRequest默认。
236. ResearchMemory不授予权限。
237. tool least privilege。
238. tool无credential access。
239. tool result redaction。
240. tool invocation limit可配置。
241.大tool output用ref+hash。
242. ResearchContextPolicy复用。
243. AI不能请求hidden production state。
244. error无secret leak。
245. planner validation reason codes完成。
246. run failure codes完成。
247. boundary violation deny/audit/alert。
248. repeated violation可BLOCK_AI_PLANNING。
249. boundary attempt默认不直接Kill Live。
250. Planner output视为untrusted。
251. Reviewer output仅advisory。
252. structured planner schema versioned。
253. free-form planner不可执行。
254. repair retry bounded。
255. hallucinated ref rejected。
256. stale ref rejected。
257. expectedInformationGain advisory。
258. AI不能override budget/gate。
259. research priority不由AI authoritative决定。
260.多Program fair scheduling。
261. global research quota完成。
262. research资源不抢Live核心优先级。
263. Backtest executor bounded。
264. AI executor bounded。
265. research DB query bounded。
266. scheduler per tick bounded。
267.无busy loop。
268. running run frozen old workflow version。
269. new workflow version只给new run。
270. permission version同理。
271. model config每session冻结。
272. model drift不改变metric authority。
273. run hash canonical。
274. outcome hash canonical。
275. completion order不影响outcome hash。
276. deterministic task reproducibility与AI provenance区分。
277. AI文字不保证byte-identical。
278. context/prompt/model/response/artifact可审计。
279. Program Templates映射versioned workflow。
280.无hardcoded while(true) AI loop。
281. WorkflowCompiler完成。
282. compiled snapshot完成。
283. compile deterministic。
284. compile不执行。
285. Run start链完整。
286. Program ACTIVE不等于无限自动run。
287. scheduled research如实现必须bounded。
288.无continuous unbounded daemon。
289. boundary capability table实现。
290. Policy必须explicit allow。
291. research roles完成。
292. RESEARCH_ADMIN不等于LIVE_ADMIN。
293.无production role inheritance。
294. audit actor完整。
295. OrchestrationAudit完成。
296. audit actions完整。
297. audit append-only。
298. persistence tables完成。
299.不复制11A-11D已有表。
300. run exact one workflow version。
301. task workKey unique。
302. pending gate唯一约束。
303. budget counter concurrency-safe。
304. tool invocation audit immutable。
305. outcome immutable。
306. formal records no hard delete。
307. Public API完成。
308. internal services完成。
309. executor registry完成。
310.无giant switch。
311. executor interface完成。
312. async external task WAITING_EXTERNAL。
313. HumanGate不阻塞thread。
314. IterationController不直接call AI。
315. AI Planner通过AIResearchSession。
316. PlanValidator独立。
317. ToolExecutionGateway统一授权。
318. model layer不直调tool adapter。
319. frontend Research Programs完成。
320. Run view完成。
321. Workflow Graph完成。
322. Boundary view完成。
323. autonomy badge完成。
324.无FULL AUTO label。
325. budget panel完成。
326. Human Gate Queue完成。
327. gate UI显示exact hashes/consequence。
328. reject要求reason。
329. tool audit view完成。
330. boundary violation高可见。
331. run controls区分Pause/Resume/Stop/Cancel。
332. research UI无production controls。
333. outcome view完成。
334.无winner UI。
335. SSE完成。
336. SSE不是source of truth。
337. metrics完成。
338. metrics无高基数ID。
339. alerts完成。
340. research alerts默认不halt Live。
341. structured logs完成。
342.无secret logs。
343. safe defaults关闭orchestrator/autonomous。
344. AI disabled可运行纯deterministic research。
345. AI failure不影响Live。
346. security tests完整。
347. Workflow DAG Test通过。
348. Cycle Detection Test通过。
349. Iteration Controller Test通过。
350. Unbounded Iteration Test通过。
351. No Terminal Path Test通过。
352. Unknown Task Test通过。
353. Forbidden Task Test通过。
354. Workflow Hash Test通过。
355. Workflow Immutable Test通过。
356. Run Freeze Workflow Test通过。
357. ASSISTED Test通过。
358. SUPERVISED Test通过。
359. BOUNDED_AUTONOMOUS Test通过。
360. No FULL_AUTONOMOUS Test通过。
361. Autonomy No Escalation Test通过。
362. Permission Frozen Test通过。
363. Restrictive Overlay Test通过。
364. Overlay No Expand Test通过。
365. Human Gate Hash Test通过。
366. AI Cannot Approve Gate Test通过。
367. Gate Expiry Test通过。
368. Budget Finite Test通过。
369. Budget Reservation Test通过。
370. Budget Release Test通过。
371. Budget Consume Once Test通过。
372. Budget Exhaustion Test通过。
373. Budget Exhaustion Not Failed Test通过。
374. Child Budget Test通过。
375. Nested Depth Test通过。
376. AI Plan Proposal Test通过。
377. AI Invent Task Test通过。
378. AI Invent Tool Test通过。
379. AI Expand Permission Test通过。
380. AI Stale Ref Test通过。
381. AI Hallucinated Evidence Test通过。
382. Tool Explicit Allow Test通过。
383. Unknown Tool Fail Closed Test通过。
384. Forbidden Live Order Test通过。
385. Forbidden Live Cancel Test通过。
386. Forbidden Enable Live Test通过。
387. Forbidden Risk Activation Test通过。
388. Forbidden Promotion Approval Test通过。
389. Forbidden Champion Switch Test通过。
390. Forbidden Production Arm Test通过。
391. No Shell Test通过。
392. No SQL Test通过。
393. No Secret Read Test通过。
394. Authorization Before Execution Test通过。
395. Tool Args Schema Test通过。
396. Tool Scope Test通过。
397. Tool Output Hash Test通过。
398. Tool Redaction Test通过。
399. WorkKey Unique Test通过。
400. Task Result Immutable Test通过。
401. Downstream Input Frozen Test通过。
402. Dynamic Champion Not Used Test通过。
403. Retry Infra Only Test通过。
404. No Retry Research Fail Test通过。
405. Timeout Hold Test通过。
406. Pause Stops Dispatch Test通过。
407. Late AI Response Test通过。
408. Resume Permission Test通过。
409. Resume Runtime Mismatch Test通过。
410. Cancel Retains Evidence Test通过。
411. Cancel Retains Draft Test通过。
412. Recover Backtest Test通过。
413. Recover WalkForward Test通过。
414. Recover Shadow Test通过。
415. Recover Mutation Test通过。
416. Recover Draft Test通过。
417. Redis Loss Test通过。
418. Human Gate Recovery Test通过。
419. Event Duplicate Test通过。
420. Event Not Sole State Test通过。
421. Task Claim Concurrency Test通过。
422. Worker Crash Lease Test通过。
423. Boundary Violation Audit Test通过。
424. Repeated Violation Overlay Test通过。
425. No Direct Live Kill Test通过。
426. Planner Schema Test通过。
427. Planner Repair Bound Test通过。
428. Information Gain Advisory Test通过。
429. Research Priority Test通过。
430. Program Fair Scheduling Test通过。
431. Global Quota Test通过。
432. Live Priority Test通过。
433. Workflow Compile Test通过。
434. Program Explicit Run Start Test通过。
435. Scheduled No Overlap Test通过。
436. Outcome No Winner Test通过。
437. AI Summary Cannot Change Facts Test通过。
438. Outcome Hash Test通过。
439. Model Drift Metric Authority Test通过。
440. Research UI No Production Controls Test通过。
441. Metrics Cardinality Test通过。
442. Architecture Tests通过。
443. PostgreSQL Testcontainers Tests通过。
444. bounded scheduler/performance tests通过。
445. `mvn test`通过。
446. `mvn verify`通过。

---

# 457. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Research Program:
- domain:
- lifecycle:
- objective:
- hashes:

Workflow:
- definition/version:
- DAG:
- bounded iteration:
- compiler:
- validation:
- workflow hash:

Autonomy:
- levels:
- permission profiles:
- frozen permissions:
- safety overlay:

Research Tools:
- registry:
- capability classes:
- side-effect classes:
- allowlist:
- authorization:
- invocation audit:
- forbidden production tools:

Human Gates:
- types:
- hash binding:
- expiry:
- decisions:
- stale approval handling:

Budget:
- snapshot:
- counters:
- reservations:
- concurrency:
- stop reasons:

Task Runtime:
- states:
- work keys:
- attempts:
- retries:
- timeouts:
- executors:
- external refs:
- result hashes:

AI Planner:
- structured proposal:
- validation:
- no direct execution:
- hallucinated/stale ref handling:
- repair retry:

Research Boundary:
- validator:
- fail closed:
- no Live:
- no Risk:
- no Promotion:
- no Champion:
- no Production arm:
- no shell/sql/secret access:

Pause / Resume / Recovery:
- pause:
- resume validation:
- cancel:
- graceful stop:
- external run reconciliation:
- budget reconciliation:
- Redis loss:

Outcome:
- types:
- evidence:
- candidates:
- promotion evidence refs:
- no ranking:
- outcome hash:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Observability:
- ...

Security:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- unrestricted autonomous agents
- dynamic plugin installation
- shell/browser agents
- automatic deployment
- automatic Promotion approval
- automatic Champion switch
- automatic Live enable
- automatic RiskPolicy mutation
- multi-agent swarm
- unbounded recursive planning
- autonomous production optimization

TODO:
- ...

Blockers:
- ...
```

---

# 458. Final Constraint

QSP Autonomous Research 必须始终遵循：

```text
Research Objective
→ frozen Workflow
→ frozen Permission Profile
→ finite Budget
→ validated Task Graph
→ bounded execution
→ immutable Evidence
→ AI/Human Review
→ bounded next iteration
→ terminal Research Outcome
```

AI Tool Calling 必须：

```text
AI proposes tool call
→ schema validation
→ scope validation
→ permission validation
→ budget validation
→ autonomous boundary validation
→ ALLOW or DENY
→ execution only if ALLOW
→ immutable audit
```

研究到生产的边界必须：

```text
Research
→ Candidate
→ Validation
→ Promotion Evidence
STOP
```

生产治理另行：

```text
Promotion Evidence
→ Promotion Gate
→ Human Approval
→ Champion
→ Production Acceptance
→ Live Controls
```

绝不：

```text
AI plan
→ execute arbitrary system action
```

绝不：

```text
AI asks for tool
→ dynamically install tool
```

绝不：

```text
Research Orchestrator
→ PlaceLiveOrder
```

绝不：

```text
Research Orchestrator
→ EnableLiveTrading
```

绝不：

```text
Research Orchestrator
→ ActivateRiskPolicy
```

绝不：

```text
Research Orchestrator
→ ApprovePromotion
```

绝不：

```text
Research Orchestrator
→ SwitchChampion
```

绝不：

```text
Research Orchestrator
→ ArmProductionSideEffectGuard
```

绝不：

```text
AI child workflow
→ reset budget
→ run forever
```

绝不：

```text
evaluation FAIL
→ retry until PASS
```

绝不：

```text
HumanGate timeout
→ auto approve
```

绝不：

```text
Prompt says “safe”
→ treat as security control
```

必须始终成立：

```text
WorkflowDefinition
= exact allowed research process

ResearchPermissionProfile
= exact allowed capability set

AutonomyLevel
= how much research scheduling may be automated

ResearchToolRegistry
= complete AI tool capability boundary

AutonomousResearchBoundaryValidator
= fail-closed enforcement

HumanGate
= explicit human research governance checkpoint

ResearchBudget
= finite resource boundary

ResearchTaskGraph
= auditable execution plan

ResearchTaskResult
= immutable task evidence

ResearchOutcome
= research conclusion package

PromotionEvidence
= maximum output toward production governance

Promotion Gate
= outside autonomous research

Champion
= outside autonomous research

Live / Risk / Production Acceptance
= completely outside autonomous research authority
```

只有当 QSP 能明确回答：

```text
这个 Research Run 为什么被启动？
使用哪个 WorkflowVersion？
使用哪个 PermissionProfile？
AutonomyLevel 是什么？
总预算是多少？
还剩多少 tasks/iterations/AI calls/Backtests？
当前有哪些 READY/RUNNING/WAITING tasks？
每个 task 的 WorkKey 是什么？
AI 提议了什么 plan？
为什么这个 plan 被允许或拒绝？
AI 能看到哪些 evidence？
AI 能调用哪些 tools？
为什么某个 production tool 根本不存在于 registry？
HumanGate 在等谁批准什么 exact hash？
如果 subject 改了，旧 approval 为什么失效？
如果应用崩溃，哪些 external runs 会被恢复而不是重复启动？
如果 Redis 丢失，为什么 workflow state 不丢？
为什么 retry 只针对 infrastructure failure？
为什么 evaluator FAIL 不会被无限重跑？
为什么 child workflow 不能获得一套新预算？
如果 AI 不断请求 forbidden tool，系统会怎样收紧？
这个 ResearchOutcome 引用了哪些 hypothesis/candidate/evidence？
为什么 validated candidate 仍然只会得到 Promotion Evidence？
为什么 Research Orchestrator 永远无法直接 Promotion、Champion、Live、Risk 或 Production Arm？
```

QSP 才具备真正“可自动化但不越权、可长期运行但不失控”的 AI Research Orchestration 基础。
