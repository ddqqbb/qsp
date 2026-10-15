# QSP-11C AI Candidate Validation 与 Evolution Loop v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: AI Candidate Validation / Research Evolution Loop / Evidence-Driven Iteration  
> **Primary Modules**: `evolution`, `research`, `backtest`, `experiment`, `shadow`, `strategy`, `ai`  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md`
> - `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md`
> - `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`
> - `QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md`
> - `QSP-08B-Walk-Forward-Runner与Forward-Evaluation-v1.0.md`
> - `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`
> - `QSP-09A-Shadow领域模型与Execution-v1.0.md`
> - `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md`

---

# 1. Objective

11A 固定了：

```text
AI
= research interpretation / hypothesis / proposal
```

11B 固定了：

```text
AI/Human Proposal
→ deterministic Mutation Plan
→ pure Mutation Engine
→ DRAFT StrategyVersion
```

11C 正式回答：

```text
当 QSP 已经得到一个或多个 DRAFT StrategyVersion 后，
如何把它们冻结为可验证 Candidate，
如何按统一链路执行 Backtest → Walk-Forward → Shadow，
如何把每一阶段的 immutable evidence 汇总为 Candidate Validation Record，
如何在失败或证据不足时形成下一轮研究反馈，
以及如何在有限预算、有限代数、有限候选数量下
构建一个可停止、可恢复、可审计的 Evolution Loop？
```

正式主链：

```text
Derived DRAFT StrategyVersion
→ Candidate Freeze
→ CandidateValidationPlan
→ Backtest Validation
→ Walk-Forward Validation
→ Shadow Admission / Validation
→ CandidateValidationEvidence
→ Validation Outcome
→ Research Review
→ optional Next-Generation Proposal
→ Mutation
→ next DRAFT
```

最终治理链保持：

```text
Validated Shadow Candidate
→ PromotionEvidenceSnapshot
→ Promotion Gate
→ Human Approval
→ Champion
```

核心原则：

> **Evolution Loop 可以自动化“研究验证流程”，但不能自动化“生产授权”。研究阶段可以产生、冻结、验证、淘汰、继续迭代 Candidate；Champion、Live、Risk、Production Acceptance 仍属于独立治理边界。**

---

# 2. Core Invariants

必须永久成立：

```text
Candidate Validation
≠ Promotion

Validation PASS
≠ Champion

Validation FAIL
≠ execution failure

Validation INDETERMINATE
≠ FAIL

Backtest PASS
≠ Walk-Forward PASS

Walk-Forward PASS
≠ Shadow PASS

Shadow PASS
≠ Promotion approval

AI Review
≠ Validation authority

AI Recommendation
≠ Stage transition authority

Evolution Loop
≠ autonomous production loop

Evolution Loop
must be bounded

Evolution Loop
must be stoppable

Evolution Loop
must be resumable

Evolution Loop
must preserve immutable evidence

Evolution Loop
must not mutate evaluated StrategyVersion

Candidate freeze
must make strategy semantics immutable

Candidate validation
must bind exact StrategyVersion / Config / Runtime revision

stage evidence
must not be reused across incompatible research conditions

failed candidate
must retain evidence

stopped candidate
must retain evidence

candidate comparison
must not silently become ranking/winner selection

next-generation proposal
must derive from frozen completed evidence

AI
must not fabricate validation metrics

AI
must not start Live trading

AI
must not approve promotion

AI
must not modify Champion

PostgreSQL
= evolution campaign, validation and lineage source of truth
```

---

# 3. Scope

本规格定义：

```text
EvolutionCampaign
EvolutionCampaignDefinition
EvolutionBudget
EvolutionGeneration
EvolutionCandidate
CandidateFreeze
CandidateValidationPlan
ValidationStage
ValidationStageDefinition
ValidationStageRun
CandidateValidationEvidence
CandidateValidationCheck
CandidateValidationOutcome
StageAdvanceDecision
Backtest validation integration
Walk-Forward validation integration
Shadow validation integration
Promotion evidence handoff
AI research review integration
next-generation proposal generation
generation boundaries
candidate budget
stage budget
AI session budget
time budget
stopping criteria
loop termination
manual pause/resume
cancellation
failure/recovery
idempotency
research-condition compatibility
evidence hashing
lineage
deduplication
no-ranking policy
research memory feedback
events
persistence
Public API
frontend
observability
tests
acceptance criteria
```

---

# 4. Non-Goals

V1 不实现：

```text
automatic Champion promotion
automatic Promotion approval
automatic LiveTradingControl enable
automatic ProductionSideEffectGuard arm
automatic RiskPolicy change
automatic production deployment
automatic code generation
automatic code merge
genetic crossover
population fitness ranking
tournament selection
roulette-wheel selection
Bayesian optimizer
reinforcement learning
online learning from Live orders
infinite self-improvement loop
unbounded autonomous overnight execution
multi-agent strategy competition
winner-takes-all candidate ranking
automatic capital allocation to candidates
automatic live A/B trading
```

---

# 5. Candidate Validation Chain

正式 V1：

```text
DRAFT
→ CANDIDATE
→ Backtest
→ Walk-Forward
→ SHADOW
→ Shadow Evaluation
→ Promotion Evidence
```

---

# 6. Stage Order

默认：

```text
BACKTEST
→ WALK_FORWARD
→ SHADOW
```

不能：

```text
skip Backtest
→ directly Shadow
```

除非未来新的正式 ValidationPlan 明确允许。

V1 默认不允许跳级。

---

# 7. Candidate Freeze

11B materialize 的：

```text
DRAFT StrategyVersion
```

在进入正式验证前必须：

```text
freeze
```

---

# 8. Freeze Result

正式：

```text
DRAFT → CANDIDATE
```

---

# 9. Freeze Semantics

冻结后：

```text
StrategyVersion core definition immutable
ConfigSnapshot immutable
IndicatorRequirements immutable
SignalDefinition immutable
ExitDefinition immutable
definitionHash fixed
configHash fixed
```

---

# 10. Freeze Does Not Validate Performance

`CANDIDATE` 仅表示：

```text
definition frozen and eligible for formal research validation
```

---

# 11. Freeze Preconditions

至少：

```text
StrategyVersion.status = DRAFT
definition schema valid
config schema valid
indicator requirements supported
signal definition valid
exit definition valid
lineage present
no unresolved mutation materialization inconsistency
human/research review policy satisfied
```

---

# 12. Freeze Is Explicit

命令：

```text
FreezeStrategyDraftAsCandidateCommand
```

---

# 13. AI Cannot Freeze Candidate Directly

AI 可以：

```text
recommend freeze
```

但 V1 正式冻结必须由：

```text
authorized research workflow
```

执行。

可配置是否要求 Human Researcher。

---

# 14. Candidate Freeze Record

```text
CandidateFreezeRecord
├── candidateFreezeId
├── strategyId
├── strategyVersionId
├── definitionHash
├── configHash
├── lineageHash
├── sourceMutationApplicationHash nullable
├── frozenBy
├── frozenAt
├── freezePolicyVersion
└── freezeHash
```

---

# 15. Freeze Record Immutable

不可修改。

---

# 16. Existing DRAFT Editing

如果 DRAFT 在 freeze 前被编辑：

```text
definition/config hash changes
```

旧 validation preview 失效。

---

# 17. Freeze Hash

覆盖：

```text
strategyVersion identity
definitionHash
configHash
lineageHash
freeze policy version
```

排除：

```text
UUID
timestamp
actor
```

---

# 18. Evolution Campaign

正式聚合：

```text
EvolutionCampaign
├── evolutionCampaignId
├── campaignDefinitionId
├── status
├── currentGenerationOrdinal
├── startedBy
├── startedAt
├── completedAt nullable
├── stopReason nullable
├── failureCode nullable
├── rowVersion
└── campaignExecutionHash nullable
```

---

# 19. Evolution Campaign Purpose

用于：

```text
bounded multi-generation research workflow
```

不用于：

```text
production strategy management
```

---

# 20. Evolution Campaign Status

```text
DRAFT
VALIDATING
READY
RUNNING
PAUSING
PAUSED
STOPPING
COMPLETED
FAILED
CANCELLED
```

---

# 21. READY

表示：

```text
definition frozen
budgets valid
initial candidates valid
research conditions valid
validation plan valid
```

---

# 22. COMPLETED

表示：

```text
campaign reached a legitimate terminal stopping condition
```

不表示：

```text
found a good strategy
```

---

# 23. FAILED

用于：

```text
campaign-level system/integrity failure
```

不是：

```text
all candidates failed evaluator
```

---

# 24. All Candidates Fail

如果所有 candidate 的研究评价是：

```text
FAIL
```

而系统执行正常：

```text
Campaign can still COMPLETED
```

StopReason：

```text
NO_CANDIDATE_ADVANCED
```

---

# 25. Campaign Definition

```text
EvolutionCampaignDefinition
├── campaignDefinitionId
├── name
├── strategyId
├── initialCandidateRefs
├── validationPlanDefinition
├── researchConditions
├── mutationPolicyRef
├── AIResearchPolicyRef nullable
├── evolutionBudget
├── stoppingCriteria
├── generationPolicy
├── schemaVersion
├── definitionHash
├── createdAt
└── immutable
```

---

# 26. Campaign Definition Frozen

进入：

```text
READY
```

后不可修改。

---

# 27. Research Conditions

复用既有：

```text
dataset revision
symbol
interval
warm-up policy
evaluation range
initial portfolio
fee model
slippage model
execution model
symbol rules revision
runtime code revision
clock model
metric/evaluator versions
```

---

# 28. Research Conditions Uniformity

同一 Validation Stage 内比较/汇总 candidate 时：

```text
research conditions must be compatible
```

---

# 29. No Environment Mutation Masquerading As Strategy Evolution

Evolution Loop 不允许下一代偷偷修改：

```text
fee
slippage
dataset
initial capital
runtime revision
```

然后称作：

```text
strategy improved
```

---

# 30. Runtime Revision Change Mid-Campaign

如果：

```text
runtime code revision changes
```

V1 默认：

```text
pause / terminate current Campaign
```

需要：

```text
new CampaignDefinition
```

---

# 31. Why

保持：

```text
cross-generation evidence compatibility
```

---

# 32. Evolution Generation

```text
EvolutionGeneration
├── generationId
├── evolutionCampaignId
├── generationOrdinal
├── parentGenerationId nullable
├── status
├── candidateCount
├── startedAt
├── completedAt nullable
├── generationEvidenceHash nullable
└── generationHash
```

---

# 33. Generation Ordinal

从：

```text
0
```

开始。

---

# 34. Generation 0

可以来自：

```text
manually selected DRAFT/CANDIDATE
11B AI mutation DRAFT
Experiment-derived StrategyVersion
```

---

# 35. Next Generation

来源只能是：

```text
completed prior-generation evidence
+ reviewed proposal
+ deterministic Mutation Engine
```

---

# 36. No Self-Mutation Before Evidence

Candidate 尚未完成规定 Validation Stage：

```text
cannot be used as authoritative parent evidence
```

---

# 37. Evolution Candidate

```text
EvolutionCandidate
├── evolutionCandidateId
├── evolutionCampaignId
├── generationId
├── candidateOrdinal
├── strategyVersionId
├── definitionHash
├── configHash
├── lineageHash
├── parentCandidateIds
├── role
├── status
├── validationPlanId
├── candidateHash
└── createdAt
```

---

# 38. Candidate Role

V1：

```text
PRIMARY
REFERENCE
```

---

# 39. PRIMARY

参与正式进阶验证。

---

# 40. REFERENCE

只用于：

```text
baseline/comparator context
```

不自动成为下一代父候选。

---

# 41. No Winner Role

V1 不定义：

```text
WINNER
BEST
TOP_1
```

---

# 42. Candidate Status

```text
CREATED
FROZEN
VALIDATING
STOPPED
VALIDATED
INDETERMINATE
FAILED_EXECUTION
CANCELLED
```

---

# 43. VALIDATED

表示：

```text
all required stages reached terminal acceptable outcome
```

不表示：

```text
promotion eligible automatically
```

---

# 44. STOPPED

表示：

```text
deterministic stage gate decided no need to continue
```

例如：

```text
Backtest evaluation FAIL
```

---

# 45. FAILED_EXECUTION

表示：

```text
research infrastructure/system failure
```

与：

```text
evaluation FAIL
```

严格区分。

---

# 46. Candidate Hash

覆盖：

```text
strategyVersionId semantic identity
definitionHash
configHash
lineageHash
generationOrdinal
role
```

---

# 47. Candidate Ordinal

同 Generation 内稳定：

```text
0..N-1
```

用于：

```text
scheduling
audit
deterministic aggregation
```

---

# 48. No Completion-Order Semantics

Candidate 完成先后：

```text
must not affect evaluation result
```

---

# 49. CandidateValidationPlan

每个 Candidate 绑定 immutable：

```text
CandidateValidationPlan
├── candidateValidationPlanId
├── evolutionCandidateId
├── stageDefinitions
├── researchConditionFingerprint
├── planVersion
├── planHash
├── createdAt
└── immutable
```

---

# 50. Validation Stage

V1：

```text
BACKTEST
WALK_FORWARD
SHADOW
```

---

# 51. Stage Definition

```text
ValidationStageDefinition
├── stage
├── required
├── evaluatorRef
├── minimumEvidencePolicy
├── stageBudget
├── timeoutPolicy
├── advancePolicy
└── stageDefinitionHash
```

---

# 52. Stage Required

V1 默认三个：

```text
required = true
```

---

# 53. Stage Budget

可约束：

```text
max runs
max elapsed wall time
max retries for infrastructure failure
max AI review sessions
```

---

# 54. Stage Timeout

Timeout：

```text
does not imply validation FAIL
```

而是：

```text
INDETERMINATE or FAILED_EXECUTION
```

按原因。

---

# 55. Validation Stage Run

```text
ValidationStageRun
├── stageRunId
├── candidateId
├── stage
├── stageAttemptNo
├── status
├── externalRunRef
├── externalRunHash nullable
├── startedAt
├── completedAt nullable
├── failureCode nullable
└── stageRunHash
```

---

# 56. Stage Run Status

```text
PLANNED
RUNNING
COMPLETED
FAILED
CANCELLED
```

---

# 57. Stage Run COMPLETED

表示：

```text
underlying research run terminal and evidence imported
```

---

# 58. Stage Evaluation Separate

`StageRun COMPLETED`：

```text
≠ evaluator PASS
```

---

# 59. CandidateValidationEvidence

统一 stage evidence：

```text
CandidateValidationEvidence
├── validationEvidenceId
├── candidateId
├── stage
├── strategyVersionId
├── definitionHash
├── configHash
├── researchConditionFingerprint
├── sourceRunRefs
├── sourceResultHashes
├── evaluatorRef
├── evaluatorDefinitionHash
├── evaluationStatus
├── metricRefs
├── checks
├── evidenceHash
├── createdAt
└── immutable
```

---

# 60. Evaluation Status

统一：

```text
PASS
FAIL
INDETERMINATE
```

---

# 61. PASS Meaning

所有当前 Stage required deterministic checks：

```text
pass
```

---

# 62. FAIL Meaning

证据有效且足够，明确违反：

```text
required validation rule
```

---

# 63. INDETERMINATE Meaning

例如：

```text
insufficient sample
missing evidence
incompatible condition
undefined required metric
interrupted Shadow
```

---

# 64. INDETERMINATE Is Not FAIL

必须保留。

---

# 65. StageAdvanceDecision

```text
StageAdvanceDecision
├── candidateId
├── fromStage
├── decision
├── primaryReasonCode
├── checks
├── evidenceHash
├── policyHash
├── decidedAt
└── decisionHash
```

---

# 66. Advance Decision

```text
ADVANCE
STOP
HOLD_FOR_REVIEW
```

---

# 67. ADVANCE

允许进入下一 Stage。

---

# 68. STOP

Candidate 终止后续验证。

---

# 69. HOLD_FOR_REVIEW

用于：

```text
INDETERMINATE
policy-defined manual review
```

---

# 70. AI Cannot Set ADVANCE

AI 可：

```text
recommend
```

但 StageAdvanceDecision 由：

```text
deterministic StageAdvancePolicy
```

或 Human policy 产生。

---

# 71. StageAdvancePolicy

版本化：

```text
StageAdvancePolicy
```

---

# 72. Default V1 Advance Rules

```text
PASS → ADVANCE
FAIL → STOP
INDETERMINATE → HOLD_FOR_REVIEW
```

---

# 73. Optional Human Override

V1 可允许：

```text
INDETERMINATE → STOP
INDETERMINATE → rerun
```

但不允许：

```text
FAIL → treat as PASS
```

作为普通 override。

---

# 74. No Fail-to-Pass Override

若要改变 evaluator：

```text
new evaluator definition / new validation evidence
```

而不是手工篡改结果。

---

# 75. Backtest Validation

正式复用：

```text
BacktestRun
BacktestMetricSet
BacktestEvaluation
```

---

# 76. Backtest Stage Input

绑定：

```text
candidate StrategyVersion
dataset revision
execution model
initial portfolio
metric/evaluator versions
runtime revision
```

---

# 77. Backtest Evidence

至少引用：

```text
BacktestRun ID/hash
MetricSet ID/hash
Evaluation ID/hash
```

---

# 78. Backtest Execution Failure

例如：

```text
dataset corrupted
runtime exception
```

Candidate：

```text
FAILED_EXECUTION / HOLD
```

不是 evaluator FAIL。

---

# 79. Backtest Evaluator FAIL

是成功执行的研究事实：

```text
Candidate STOPPED
```

默认不进 Walk-Forward。

---

# 80. Backtest INDETERMINATE

进入：

```text
HOLD_FOR_REVIEW
```

---

# 81. Backtest Retry

只对：

```text
infrastructure/system failure
```

允许 bounded retry。

---

# 82. No Evaluator Fail Retry

Evaluator FAIL：

```text
do not rerun same exact backtest hoping for PASS
```

---

# 83. Backtest Determinism Check

可选/推荐：

```text
rerun fingerprint verification
```

用于高价值候选。

---

# 84. Determinism Mismatch

如果 same frozen input：

```text
result fingerprint mismatch
```

Campaign：

```text
FAILED
```

或至少候选：

```text
FAILED_EXECUTION
```

并创建高优先级 incident in research domain。

---

# 85. Walk-Forward Validation

只有：

```text
Backtest ADVANCE
```

后进入。

---

# 86. Walk-Forward Inputs

绑定：

```text
candidate StrategyVersion
WalkForwardDefinition
WindowPlan
research conditions
runtime revision
robustness evaluator
```

---

# 87. Walk-Forward Evidence

至少引用：

```text
WalkForward run
WindowPlan hash
per-window result hashes
OOS aggregate
RobustnessEvaluation hash
```

---

# 88. No Selection Semantics

08C 的：

```text
NO_SELECTION = CASH
```

保持不变。

---

# 89. Robustness PASS

才默认：

```text
ADVANCE to Shadow
```

---

# 90. Robustness FAIL

```text
STOP
```

---

# 91. Robustness INDETERMINATE

```text
HOLD_FOR_REVIEW
```

---

# 92. Walk-Forward Cannot Reuse Backtest Metrics

必须使用：

```text
its own OOS evidence
```

---

# 93. Shadow Admission

只有 Walk-Forward：

```text
ADVANCE
```

后才能进入。

---

# 94. Candidate Status Transition For Shadow

沿用 09A：

```text
CANDIDATE → SHADOW
```

可在 Shadow admission 事务中完成。

---

# 95. Shadow Transition Is Not Champion Promotion

`SHADOW` 仍：

```text
no Live new entry authority
```

---

# 96. Shadow Campaign Placement

Evolution Candidate 可以：

```text
join dedicated ShadowCampaign
```

---

# 97. Fair Shadow Comparison

如果同一 Generation 多 Candidate 进入 Shadow：

推荐：

```text
one ShadowCampaign
same effectiveStartAt
same observation sequence
same execution model
same initial virtual capital
```

---

# 98. Late Candidate

已运行 ShadowCampaign 不允许：

```text
late join
```

必须：

```text
new campaign
```

---

# 99. Shadow Evidence

引用：

```text
ShadowCampaignDefinitionHash
ShadowCampaignExecutionHash
ShadowRunExecutionHash
ShadowMetricHash
ShadowEvaluationHash
```

---

# 100. Shadow PASS

Candidate：

```text
VALIDATED
```

并可生成：

```text
PromotionEvidenceSnapshot
```

---

# 101. Shadow FAIL

Candidate：

```text
STOPPED
```

---

# 102. Shadow INDETERMINATE

Candidate：

```text
HOLD_FOR_REVIEW / INDETERMINATE
```

---

# 103. Shadow Campaign Failure

09A fairness-first：

```text
Campaign FAILED
```

则相关 Candidate：

```text
FAILED_EXECUTION
```

不是：

```text
Shadow evaluation FAIL
```

---

# 104. Promotion Evidence Handoff

11C 可以请求：

```text
BuildPromotionEvidenceCommand
```

---

# 105. Handoff Is Evidence Only

不能：

```text
create PromotionRequest automatically
```

V1 默认。

---

# 106. Optional Promotion Request Creation

未来可以作为：

```text
human explicit action
```

不属于 Evolution Loop 自动行为。

---

# 107. Validated Candidate Does Not Change Champion

必须永久成立。

---

# 108. Candidate Validation Outcome

最终：

```text
CandidateValidationOutcome
├── candidateId
├── strategyVersionId
├── outcome
├── completedStages
├── terminalStage
├── stageEvidenceRefs
├── promotionEvidenceRef nullable
├── primaryReasonCode
├── outcomeHash
└── completedAt
```

---

# 109. Outcome Enum

```text
VALIDATED
STOPPED
INDETERMINATE
FAILED_EXECUTION
CANCELLED
```

---

# 110. Outcome Hash

覆盖：

```text
candidate semantic identity
ordered stage evidence hashes
stage decisions
terminal outcome
```

排除：

```text
UUID
wall-clock completion order
```

---

# 111. Candidate Validation Record Immutable

一旦 terminal：

```text
append-only
```

新验证条件：

```text
new CandidateValidationPlan / new validation record
```

---

# 112. No Rewrite After Better Evidence

旧结果：

```text
retained
```

新 evidence：

```text
new record
```

---

# 113. Evolution Budget

正式：

```text
EvolutionBudget
├── maxGenerations
├── maxCandidatesTotal
├── maxCandidatesPerGeneration
├── maxBacktestRuns
├── maxWalkForwardRuns
├── maxShadowCandidates
├── maxAIResearchSessions
├── maxMutationApplications
├── maxWallClockDuration nullable
└── budgetHash
```

---

# 114. Budget Must Be Finite

以下至少有确定上限：

```text
maxGenerations
maxCandidatesTotal
maxCandidatesPerGeneration
```

---

# 115. No Infinite Evolution Loop

正式：

```text
while(true)
```

式自主研究禁止。

---

# 116. Budget Consumption

每次：

```text
candidate created
run created
AI session started
mutation applied
```

消费对应预算。

---

# 117. Budget Reservation

高并发情况下需要：

```text
EvolutionBudgetReservation
```

或原子 counter，防止 oversubscription。

---

# 118. Budget Exceeded

结果：

```text
campaign stops normally
```

StopReason：

```text
BUDGET_EXHAUSTED
```

---

# 119. Budget Exhaustion Is Not Failure

Campaign：

```text
COMPLETED
```

可成立。

---

# 120. Stopping Criteria

定义：

```text
EvolutionStoppingCriteria
```

---

# 121. V1 Stopping Criteria

至少：

```text
MAX_GENERATIONS
MAX_CANDIDATES
BUDGET_EXHAUSTED
NO_CANDIDATE_ADVANCED
NO_NEW_SEMANTIC_CANDIDATE
MANUAL_STOP
TARGET_VALIDATION_ACHIEVED
TIME_BUDGET_EXHAUSTED
```

---

# 122. TARGET_VALIDATION_ACHIEVED

表示：

```text
at least one candidate reached VALIDATED
```

是否停止后续研究由：

```text
GenerationPolicy
```

配置。

---

# 123. Validated Candidate Does Not Imply Stop

Campaign 可以配置：

```text
stopOnFirstValidatedCandidate = true|false
```

---

# 124. No Best Candidate Selection

即使多个 Candidate VALIDATED：

```text
Campaign does not rank them
```

---

# 125. Multiple Validated Candidates

输出：

```text
unordered/stable-ordinal set of validated candidates
```

---

# 126. Promotion Governance Handles Choice

如果之后需要从多个 validated Candidate 中选择：

```text
human governance / separate factual comparison
```

不在 11C 自动决定。

---

# 127. No-New-Candidate Stop

如果下一代所有 proposal：

```text
NO_OP
semantic duplicate
invalid
```

则：

```text
NO_NEW_SEMANTIC_CANDIDATE
```

正常停止。

---

# 128. Generation Policy

```text
EvolutionGenerationPolicy
├── allowNextGeneration
├── maxParentCandidates
├── requireCompletedGeneration
├── AIReviewRequired
├── HumanReviewRequired
├── stopOnValidatedCandidate
├── nextGenerationSourcePolicy
└── policyHash
```

---

# 129. Generation Must Complete Before Next

V1 默认：

```text
requireCompletedGeneration = true
```

---

# 130. Why

避免：

```text
fast-finishing candidates
```

提前影响下一代，造成 completion-order bias。

---

# 131. Parent Candidate Selection

V1 不允许 AI 自由排名后选 parent。

---

# 132. Allowed Parent Sources

建议：

```text
STOPPED candidates with completed evidence
INDETERMINATE candidates with review approval
VALIDATED candidates for controlled local refinement
```

---

# 133. Parent Set Policy

必须是：

```text
explicit rule-based
```

例如：

```text
all candidates with terminal research evidence
```

或：

```text
manually selected subset
```

---

# 134. No Fitness Ranking

禁止：

```text
top 10% by return
```

作为 V1 默认 Evolution parent selection。

---

# 135. Factual Filters Allowed

可使用：

```text
Backtest PASS
WalkForward FAIL
Shadow INDETERMINATE
```

等离散验证事实。

---

# 136. Human Parent Selection

允许，但要记录：

```text
actor
reason
selected candidate IDs
evidence refs
```

---

# 137. AI Research Review

每个完成 Generation 可触发：

```text
AIResearchSession
sessionType = POST_RUN_ANALYSIS
```

---

# 138. AI Review Context

必须冻结：

```text
all candidate validation outcomes
stage evidence
mutation lineage
relevant Research Memory
generation policy
```

---

# 139. AI Review Cannot See Future Generation

显然：

```text
no future evidence
```

---

# 140. AI Review Output

可以：

```text
summarize failure modes
identify recurring parameter sensitivity
propose hypotheses
propose concrete next candidates
propose parameter-space experiments
propose no further action
```

---

# 141. AI Review Cannot Override Evaluator

如果 evaluator：

```text
FAIL
```

AI 不得把它改成：

```text
PASS
```

---

# 142. AI Review Cannot Rank Champion

AI 可描述：

```text
candidate A has lower drawdown than B
```

如果 evidence 支持。

但不能正式输出：

```text
Champion = A
```

作为系统决定。

---

# 143. Next-Generation Proposal

流程：

```text
Completed Generation Evidence
→ AI/Human Research Review
→ CandidateStrategyProposal(s)
→ 11B Mutation
→ DRAFT(s)
→ Candidate Freeze
→ next Generation
```

---

# 144. Next Generation Is Not Automatic By AI Alone

必须满足：

```text
generation policy
review policy
budget
mutation policy
semantic dedup
candidate freeze
```

---

# 145. Auto-Research Mode

V1 可支持：

```text
BOUNDED_AUTOMATED_RESEARCH
```

但含义严格限制为：

```text
automatic research-stage orchestration
```

不包括生产动作。

---

# 146. Campaign Execution Mode

```text
MANUAL_RESEARCH
BOUNDED_AUTOMATED_RESEARCH
```

---

# 147. MANUAL_RESEARCH

每个 next-generation materialization：

```text
human explicit
```

---

# 148. BOUNDED_AUTOMATED_RESEARCH

可自动：

```text
start approved research runs
collect deterministic evidence
start configured AI post-run review
validate approved policy-compliant proposal
materialize DRAFT
freeze CANDIDATE if freeze policy permits
```

---

# 149. Automated Mode Still Cannot

```text
create Champion
create Promotion approval
enable Live
change risk
arm production
deploy code
```

---

# 150. Automated Mode Human Gate

V1 推荐至少在：

```text
AI candidate proposal review
```

保留 Human gate。

---

# 151. Fully Automatic Draft Generation

如果未来允许：

```text
must still stop at DRAFT/CANDIDATE research boundary
```

但 11C v1 默认：

```text
human-reviewed proposal
```

---

# 152. Research Memory Feedback

Generation 完成后：

```text
deterministic facts
AI review
human review
```

可写入：

```text
Research Memory
```

---

# 153. Memory Entries

推荐：

```text
FAILURE_MODE
PARAMETER_SENSITIVITY
LESSON
OPEN_QUESTION
REGIME_OBSERVATION
```

---

# 154. Memory Publication

完全沿用 11A：

```text
MemoryPublicationPolicy
```

---

# 155. Failed Candidate Memory

应该保留：

```text
why it failed
under which conditions
```

---

# 156. No Survivorship Bias

Research Memory 不能只保存：

```text
validated candidates
```

---

# 157. Generation Research Summary

建议：

```text
EvolutionGenerationSummary
├── generationId
├── candidateCount
├── backtestPassCount
├── walkForwardPassCount
├── shadowPassCount
├── stoppedCount
├── indeterminateCount
├── executionFailureCount
├── validatedCandidateRefs
├── stopReasons
├── evidenceHash
└── summaryHash
```

---

# 158. Counts Are Factual

不产生：

```text
winner
best score
fitness
```

---

# 159. Campaign Summary

```text
EvolutionCampaignSummary
├── campaignId
├── generationCount
├── totalCandidateCount
├── totalRuns
├── totalAIResearchSessions
├── validatedCandidateRefs
├── terminalStopReason
├── budgetConsumption
├── campaignEvidenceHash
└── summaryHash
```

---

# 160. Campaign Execution Hash

覆盖：

```text
campaign definition hash
ordered generation hashes
ordered candidate outcome hashes
budget consumption semantics
stop reason
```

排除：

```text
thread
host
completion order
UUID
operational timings
```

---

# 161. Research Timing

wall-clock：

```text
operational metadata
```

除非：

```text
time budget
```

本身是 stop criterion。

---

# 162. Time Budget

如果启用：

```text
maxWallClockDuration
```

这是 orchestration 条件。

不会改变：

```text
metric/evaluation
```

---

# 163. Pause

命令：

```text
PauseEvolutionCampaignCommand
```

---

# 164. Pause Semantics

```text
stop scheduling new stage runs / AI sessions / mutations
```

已运行任务：

```text
may finish
```

除非支持 safe cancel。

---

# 165. PAUSED Does Not Lose Evidence

所有已完成结果保留。

---

# 166. Resume

```text
ResumeEvolutionCampaignCommand
```

必须重新检查：

```text
campaign definition hash
runtime revision
research conditions
budgets
active policies
```

---

# 167. Runtime Changed While Paused

默认：

```text
cannot resume
```

需要新 Campaign。

---

# 168. Stop

```text
StopEvolutionCampaignCommand
```

---

# 169. Manual Stop

StopReason：

```text
MANUAL_STOP
```

Campaign 可：

```text
COMPLETED
```

如果一致地完成收尾。

---

# 170. Cancel

用于：

```text
abandon incomplete work
```

状态：

```text
CANCELLED
```

---

# 171. Stop vs Cancel

`STOP`：

```text
graceful research terminal
```

`CANCEL`：

```text
abort unfinished campaign
```

---

# 172. Research Run Cancellation

底层：

```text
Backtest
WalkForward
Shadow
```

按其既有 cancellation semantics。

---

# 173. Shadow Stop

Shadow：

```text
manual stop after RUNNING
→ COMPLETED with MANUAL_STOP
```

沿用 09A。

但若 Campaign validation requires minimum evidence：

```text
evaluation may INDETERMINATE
```

---

# 174. Infrastructure Retry Policy

定义：

```text
EvolutionRetryPolicy
```

---

# 175. Retry Only For Infrastructure

例如：

```text
temporary DB exception
worker crash
provider timeout
```

---

# 176. No Retry To Improve Evaluation

禁止：

```text
Backtest FAIL
→ rerun until PASS
```

---

# 177. AI Retry

沿用 11A：

```text
bounded provider retry
```

---

# 178. Stage Attempt Number

infra retry：

```text
stageAttemptNo + 1
```

历史保留。

---

# 179. Evidence Selection

Candidate validation 使用：

```text
one authoritative accepted stage attempt
```

---

# 180. Multiple Successful Attempts

如果相同 deterministic Backtest 产生多个成功 attempt：

```text
result fingerprints must match
```

---

# 181. Fingerprint Mismatch

标记：

```text
DETERMINISM_VIOLATION
```

不能挑“更好”的那个。

---

# 182. Shadow Multiple Attempts

Shadow 是 forward-only，不可用第二个未来窗口：

```text
pretend same evidence
```

每次 ShadowCampaign 是不同 observation evidence。

---

# 183. Shadow Retry Semantics

系统失败后重新 Shadow：

```text
new Shadow evidence episode
```

不能与旧 incomplete campaign 混为同一次。

---

# 184. Validation Plan Revision

如果 evaluator/threshold 改变：

```text
new CandidateValidationPlan
```

---

# 185. Re-Evaluating Same Evidence

可以：

```text
same immutable metrics
+ new evaluator definition
→ new evaluation result
```

旧 evaluation 保留。

---

# 186. Stage Gate Uses Frozen Evaluator Ref

当前 Plan：

```text
does not silently switch evaluator
```

---

# 187. Research Condition Fingerprint

统一：

```text
CandidateResearchConditionFingerprint
```

---

# 188. Fingerprint Includes

至少：

```text
dataset revision
symbol
interval
warm-up policy
evaluation range
initial portfolio
fee model
slippage model
execution model
symbol rules
runtime revision
clock policy
signal initialization policy
metric schema
evaluator version
```

Stage-specific字段可扩展。

---

# 189. Fingerprint Mismatch

Candidate evidence：

```text
INCOMPATIBLE
```

不能用于同一 stage formal validation。

---

# 190. No Evidence Laundering

不能：

```text
Backtest A conditions
+ WalkForward B runtime
+ Shadow C candidate
```

拼成一个完整 validation。

---

# 191. Strategy Identity Check

每阶段必须验证：

```text
same strategyVersionId
same definitionHash
same configHash
```

---

# 192. Shadow Status Transition Check

CANDIDATE→SHADOW 后：

```text
definition/config hashes must remain identical
```

---

# 193. No Mutation Mid-Validation

Candidate 一旦：

```text
FROZEN
```

任何定义变化必须创建：

```text
new DRAFT → new CANDIDATE
```

---

# 194. Candidate Derived From Candidate

下一代必须：

```text
new StrategyVersion
```

不能改原 Candidate。

---

# 195. Validation Evidence Lineage

最终可回答：

```text
which mutation
→ which candidate
→ which Backtest
→ which WalkForward
→ which Shadow
```

---

# 196. CandidateValidationCheck

```text
CandidateValidationCheck
├── checkCode
├── stage
├── status
├── actual
├── expected
├── evidenceRefs
└── checkHash
```

---

# 197. Check Status

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 198. NOT_APPLICABLE

只允许：

```text
stage definition explicitly marks optional condition
```

---

# 199. Validation Primary Reason Codes

建议：

```text
CANDIDATE_VALIDATION_PASS
CANDIDATE_FREEZE_REQUIRED
CANDIDATE_DEFINITION_INVALID
CANDIDATE_LINEAGE_INVALID
VALIDATION_PLAN_INVALID
RESEARCH_CONDITION_MISMATCH
BACKTEST_EXECUTION_FAILED
BACKTEST_EVALUATION_FAILED
BACKTEST_EVALUATION_INDETERMINATE
BACKTEST_DETERMINISM_VIOLATION
WALK_FORWARD_EXECUTION_FAILED
WALK_FORWARD_ROBUSTNESS_FAILED
WALK_FORWARD_ROBUSTNESS_INDETERMINATE
SHADOW_ADMISSION_FAILED
SHADOW_CAMPAIGN_FAILED
SHADOW_EVALUATION_FAILED
SHADOW_EVALUATION_INDETERMINATE
VALIDATION_EVIDENCE_INCOMPATIBLE
VALIDATION_EVIDENCE_MISSING
VALIDATION_BUDGET_EXHAUSTED
EVOLUTION_BUDGET_EXHAUSTED
EVOLUTION_NO_CANDIDATE_ADVANCED
EVOLUTION_NO_NEW_SEMANTIC_CANDIDATE
EVOLUTION_TARGET_VALIDATION_ACHIEVED
EVOLUTION_MANUAL_STOP
EVOLUTION_RUNTIME_REVISION_CHANGED
EVOLUTION_POLICY_CHANGED
EVOLUTION_RETRY_EXHAUSTED
EVOLUTION_CANCELLED
```

---

# 200. Promotion Evidence Eligibility

只有：

```text
CandidateValidationOutcome = VALIDATED
```

且 Shadow Evidence 正常完整时，才可构建正常：

```text
PromotionEvidenceSnapshot
```

---

# 201. Promotion Evidence Still Checks Its Own Rules

11C 不绕过 09B/10A。

---

# 202. Evolution Loop Cannot Create PromotionApproval

架构测试必须保证。

---

# 203. Evolution Loop Cannot Change Champion

架构测试必须保证。

---

# 204. Evolution Loop Cannot Access LiveExecutionGateway

架构测试必须保证。

---

# 205. AI Review Context For Failed Candidate

至少包括：

```text
candidate definition diff
stage evidence
failed checks
trade/decision samples if policy allows
research memory
```

---

# 206. AI Must See Failure Reason

不要只给：

```text
“candidate failed”
```

---

# 207. AI Cannot Invent Missing Stage

若 Candidate stopped at Backtest：

AI Context 明确：

```text
WalkForward = NOT_RUN
Shadow = NOT_RUN
```

---

# 208. NOT_RUN Is Not FAIL

正式区分。

---

# 209. Stage Evidence State

建议：

```text
NOT_RUN
RUNNING
PASS
FAIL
INDETERMINATE
FAILED_EXECUTION
CANCELLED
```

---

# 210. Research Memory Feedback Loop

正式：

```text
Validation Evidence
→ Post-Run Analysis
→ Research Memory
→ Next Research Context
```

---

# 211. Memory Must Not Become Metric Authority

仍遵循 11A。

---

# 212. Hypothesis Update

Validation 可更新：

```text
PROPOSED
→ TESTING
→ SUPPORTED / NOT_SUPPORTED / INCONCLUSIVE
```

---

# 213. Who Updates Hypothesis Status

正式状态变更由：

```text
ResearchHypothesisEvaluationService
```

根据 evidence。

不是 AI 自己写状态。

---

# 214. Hypothesis Evidence

必须引用：

```text
CandidateValidationEvidence
```

---

# 215. One Candidate Can Test Multiple Hypotheses

允许。

---

# 216. One Hypothesis Can Span Multiple Candidates

允许。

---

# 217. Hypothesis SUPPORTED Is Scoped

必须保留：

```text
dataset
symbol
interval
runtime
evaluation policy
```

---

# 218. No Universal Claim

不会因为一次 Shadow PASS：

```text
hypothesis universally true
```

---

# 219. Evolution Campaign And Research Questions

Campaign 可绑定：

```text
one or more ResearchQuestion
```

---

# 220. Campaign Completion Can Leave Open Question

允许：

```text
INCONCLUSIVE
```

---

# 221. No Pressure To Produce Candidate

AI 可以推荐：

```text
NO_ACTION
COLLECT_MORE_DATA
```

Evolution Loop 必须允许正常停止。

---

# 222. No-Action Is Legitimate

如果证据不支持继续 mutation：

```text
Campaign COMPLETED
```

StopReason：

```text
RESEARCH_NO_ACTION
```

---

# 223. Data Collection Recommendation

如果需要更多：

```text
historical data
Shadow duration
market regimes
```

可以停止等待未来 evidence。

---

# 224. No Fabricated Data Extension

Evolution Loop 不生成：

```text
synthetic Klines
```

除非另有正式研究 spec。

V1 不允许。

---

# 225. Campaign Scheduling

Candidate validation 可并行：

```text
Backtests across candidates
```

在资源预算内。

---

# 226. Cross-Stage Ordering Per Candidate

必须：

```text
Backtest terminal advance
before WalkForward start

WalkForward terminal advance
before Shadow admission
```

---

# 227. Shadow Group Scheduling

同 Generation 的 Candidate：

```text
可等所有 WalkForward decisions complete
```

再组成公平 ShadowCampaign。

---

# 228. Recommended V1 Shadow Barrier

正式推荐：

```text
complete generation WalkForward stage
→ freeze Shadow member set
→ create ShadowCampaign
```

---

# 229. Why

避免：

```text
early candidate gets different market window
```

影响公平比较。

---

# 230. Candidate That Becomes Eligible Late

如果 Generation member 已错过 Shadow freeze：

```text
cannot late-join
```

需新 campaign/validation plan。

---

# 231. Resource Budget

定义：

```text
EvolutionResourcePolicy
```

---

# 232. Resource Limits

至少：

```text
maxConcurrentBacktests
maxConcurrentWalkForwardRuns
maxConcurrentAIResearchSessions
maxConcurrentMutationApplications
```

Shadow 同一 Campaign 自身 sequential event barrier。

---

# 233. Stable Scheduling

同优先级 candidate：

```text
generationOrdinal
candidateOrdinal
stage
```

稳定排序。

---

# 234. Completion Order Does Not Affect Next Generation

下一代默认只在 Generation completed 后生成。

---

# 235. Crash Recovery

Campaign restart 时扫描：

```text
RUNNING stage runs
pending stage decisions
pending AI sessions
pending mutation applications
unmaterialized derived Drafts
```

---

# 236. Recovery Does Not Duplicate Runs

每个 logical work unit 有稳定：

```text
WorkKey
```

---

# 237. Evolution Work Key

建议：

```text
campaignId
generationOrdinal
candidateOrdinal
stage
attempt semantic identity
```

---

# 238. Stage Work Idempotency

同：

```text
candidate + plan + stage
```

不能启动两个 authoritative primary runs。

---

# 239. Duplicate Scheduler Tick

无重复 Backtest/WalkForward/Shadow admission。

---

# 240. Outbox

跨模块 command/event 推荐：

```text
transactional outbox
```

或 Spring Modulith 可靠事件机制。

---

# 241. No Network Transaction

orchestrator 不跨：

```text
DB transaction + AI/provider/network
```

---

# 242. Campaign State Transition

短事务。

---

# 243. External Run Observation

通过：

```text
Public API / events
```

更新 stage status。

---

# 244. Polling Fallback

如事件丢失：

```text
bounded reconciliation polling
```

允许。

---

# 245. Evidence Reconciliation

Campaign 可重建：

```text
stage status
```

从 authoritative downstream runs。

---

# 246. No Local Fake Completion

不能因为 scheduler 认为完成：

```text
mark stage PASS
```

必须有 downstream evidence。

---

# 247. Manual Review Queue

`HOLD_FOR_REVIEW` Candidate 进入：

```text
EvolutionReviewQueue
```

---

# 248. Review Actions

V1：

```text
RERUN_INFRA_FAILURE
STOP_CANDIDATE
CREATE_NEW_VALIDATION_PLAN
CONTINUE_WHEN_NEW_EVIDENCE
```

---

# 249. No Manual PASS

Review UI 不提供：

```text
Mark PASS
```

---

# 250. Review Actor

记录：

```text
actor
reason
evidence refs
```

---

# 251. Campaign Pause On Review

GenerationPolicy 可配置：

```text
pause generation until review resolved
```

V1 推荐 true。

---

# 252. Multiple Candidates Under Review

可以批量：

```text
wait
```

但 decisions 仍逐个记录。

---

# 253. Persistence Tables

建议：

```text
evolution_campaign
evolution_campaign_definition
evolution_generation
evolution_candidate
candidate_freeze_record
candidate_validation_plan
candidate_validation_stage_definition
candidate_validation_stage_run
candidate_validation_evidence
candidate_validation_check
stage_advance_decision
candidate_validation_outcome
evolution_budget_counter
evolution_generation_summary
evolution_campaign_summary
evolution_review_queue
evolution_review_decision
evolution_audit
```

---

# 254. Campaign Definition Uniqueness

```text
definitionHash
```

允许相同 semantic definition 多次运行，但：

```text
new campaign identity
```

---

# 255. Generation Unique

```text
unique(campaign_id, generation_ordinal)
```

---

# 256. Candidate Ordinal Unique

```text
unique(generation_id, candidate_ordinal)
```

---

# 257. Candidate Strategy Unique Per Generation

推荐：

```text
unique(generation_id, strategy_version_id)
```

---

# 258. Stage Run Uniqueness

逻辑 primary work：

```text
candidate_id + stage + plan_hash
```

只能一个 authoritative active run。

---

# 259. Evidence Immutable

final evidence：

```text
no update
```

---

# 260. Outcome Immutable

terminal outcome：

```text
no update
```

新验证：

```text
new plan / new outcome record
```

---

# 261. Audit

定义：

```text
EvolutionAuditRecord
```

---

# 262. Audit Actions

至少：

```text
CAMPAIGN_CREATED
CAMPAIGN_VALIDATED
CAMPAIGN_STARTED
CAMPAIGN_PAUSED
CAMPAIGN_RESUMED
CAMPAIGN_STOPPED
CAMPAIGN_CANCELLED
GENERATION_STARTED
GENERATION_COMPLETED
CANDIDATE_FROZEN
STAGE_STARTED
STAGE_COMPLETED
STAGE_ADVANCED
CANDIDATE_STOPPED
CANDIDATE_VALIDATED
CANDIDATE_INDETERMINATE
AI_REVIEW_STARTED
AI_REVIEW_COMPLETED
NEXT_GENERATION_PROPOSED
NEXT_GENERATION_MATERIALIZED
PROMOTION_EVIDENCE_BUILT
CAMPAIGN_COMPLETED
CAMPAIGN_FAILED
```

---

# 263. Audit Append-Only

不可普通 API 修改。

---

# 264. Public API

建议：

```text
CreateEvolutionCampaignCommand
ValidateEvolutionCampaignCommand
StartEvolutionCampaignCommand
PauseEvolutionCampaignCommand
ResumeEvolutionCampaignCommand
StopEvolutionCampaignCommand
CancelEvolutionCampaignCommand

AddInitialEvolutionCandidateCommand
FreezeStrategyDraftAsCandidateCommand

GetEvolutionCampaignQuery
GetEvolutionGenerationQuery
GetEvolutionCandidateQuery
ListEvolutionCandidatesQuery

GetCandidateValidationPlanQuery
GetCandidateValidationEvidenceQuery
GetCandidateValidationOutcomeQuery

ResolveEvolutionReviewCommand
TriggerGenerationAIReviewCommand
MaterializeNextGenerationCommand

BuildValidatedCandidatePromotionEvidenceCommand
GetEvolutionCampaignSummaryQuery
```

---

# 265. Internal Orchestrator

建议：

```text
EvolutionCampaignRunner
```

---

# 266. Runner Responsibility

只负责：

```text
plan
schedule
observe
correlate
apply stage advance policy
manage budgets
manage generations
finalize
```

---

# 267. Runner Does Not Implement

```text
Backtest engine
WalkForward engine
Shadow execution
metric calculation
AI mutation logic
Promotion gate
```

---

# 268. Candidate Validation Service

建议：

```text
CandidateValidationService
```

聚合 stage evidence 与 outcome。

---

# 269. Stage Adapter

可定义：

```text
BacktestValidationStageAdapter
WalkForwardValidationStageAdapter
ShadowValidationStageAdapter
```

---

# 270. Adapter Boundary

Adapter 只：

```text
translate plan
start downstream run
observe result
build stage evidence
```

---

# 271. No Stage-Specific Logic In Giant Switch

避免：

```java
if(stage == BACKTEST) { 500 lines... }
```

---

# 272. Frontend — Evolution Campaign

新增：

```text
Evolution
```

页面。

---

# 273. Campaign Overview

展示：

```text
status
definition hash
runtime revision
budget
generation
candidate counts
stop criteria
validated candidates
```

---

# 274. Generation View

展示：

```text
candidate ordinal
StrategyVersion
lineage
Backtest
WalkForward
Shadow
terminal outcome
```

---

# 275. Stage Timeline

每个 Candidate：

```text
DRAFT
→ CANDIDATE
→ BACKTEST
→ WALK_FORWARD
→ SHADOW
→ VALIDATED/STOPPED
```

---

# 276. Evidence Drill-Down

点击 stage 查看：

```text
run refs
metrics
evaluator
checks
hashes
research conditions
```

---

# 277. Clear FAIL vs FAILED_EXECUTION

UI 必须明显区分：

```text
Research FAIL
System Failure
```

---

# 278. INDETERMINATE

单独状态，不用黄色文案冒充 FAIL/PASS。

---

# 279. No Winner UI

禁止：

```text
Best Candidate
Winner
Top Strategy
```

作为系统生成结论。

---

# 280. Validated Candidates View

展示：

```text
stable list
```

无自动排名。

---

# 281. AI Review Panel

展示：

```text
AI Research Session
context hash
artifacts
hypotheses
next-generation proposals
```

---

# 282. AI Advisory Label

必须：

```text
Research advisory — not validation authority
```

---

# 283. Budget View

展示：

```text
generations used/max
candidates used/max
Backtests used/max
WalkForwards used/max
Shadow candidates used/max
AI sessions used/max
mutations used/max
```

---

# 284. Pause/Stop Controls

清晰区分：

```text
Pause
Stop Gracefully
Cancel
```

---

# 285. Review Queue

显示：

```text
candidate
stage
INDETERMINATE reason
available actions
evidence
```

---

# 286. No Mark PASS Button

必须不存在。

---

# 287. Promotion Handoff

VALIDATED Candidate 可显示：

```text
Build Promotion Evidence
```

但不能：

```text
Promote Champion
```

在 Evolution 自动流中。

---

# 288. SSE

可推送：

```text
EvolutionCampaignUpdated
EvolutionGenerationUpdated
EvolutionCandidateUpdated
CandidateValidationStageUpdated
EvolutionReviewRequired
EvolutionBudgetUpdated
```

---

# 289. SSE Is Projection

reload 使用 Query API。

---

# 290. Observability Metrics

建议：

```text
qsp_evolution_campaigns_total{status,mode}
qsp_evolution_generations_total{status}
qsp_evolution_candidates_total{status}
qsp_evolution_stage_runs_total{stage,status}
qsp_evolution_stage_evaluations_total{stage,result}
qsp_evolution_stage_duration_seconds{stage}
qsp_evolution_budget_consumed{type}
qsp_evolution_candidates_validated_total
qsp_evolution_candidates_stopped_total{stage,reason}
qsp_evolution_review_queue_size
qsp_evolution_ai_reviews_total{result}
qsp_evolution_stop_total{reason}
```

---

# 291. No High-Cardinality Tags

禁止：

```text
campaignId
candidateId
strategyVersionId
runId
artifactId
hash
actorId
```

---

# 292. Alerts

Research-domain alerts：

```text
campaign FAILED
determinism violation
evidence hash mismatch
budget counter inconsistency
stuck RUNNING stage
review queue excessive
lineage inconsistency
shadow fairness mismatch
```

---

# 293. Evolution Alert Does Not Halt Live

默认：

```text
Evolution subsystem failure
≠ Live incident
```

---

# 294. Exception

如果检测到：

```text
shared core deterministic runtime corruption
```

需要另由 system safety / 10D 判定。

11C 不直接触发 Live Kill Switch。

---

# 295. Structured Logs

字段：

```text
campaignId
generationOrdinal
candidateOrdinal
strategyVersionId
stage
stageAttemptNo
validationStatus
advanceDecision
reasonCode
researchConditionFingerprint
evidenceHash
budgetType
```

---

# 296. Config

技术配置建议：

```text
qsp.evolution.enabled=false
qsp.evolution.automated-research.enabled=false
qsp.evolution.max-concurrent-backtests
qsp.evolution.max-concurrent-walk-forward
qsp.evolution.max-concurrent-ai-sessions
qsp.evolution.review-required=true
qsp.evolution.shadow-group-barrier=true
```

---

# 297. Safe Default

正式：

```text
qsp.evolution.enabled=false
qsp.evolution.automated-research.enabled=false
```

---

# 298. Live Independence

Evolution disabled：

```text
Live deterministic core unaffected
```

---

# 299. Test Strategy

必须覆盖：

```text
candidate freeze
campaign definition
budget
generation
stage plan
Backtest integration
WalkForward integration
Shadow integration
stage advance
PASS/FAIL/INDETERMINATE
system failure distinction
evidence compatibility
AI review boundary
next generation
dedup
stop criteria
pause/resume
crash recovery
idempotency
module boundaries
PostgreSQL Testcontainers
```

---

# 300. Test — Freeze DRAFT

合法 DRAFT：

```text
→ CANDIDATE
```

---

# 301. Test — Freeze Invalid Draft

definition invalid：

```text
reject
```

---

# 302. Test — Freeze Lineage Missing

reject。

---

# 303. Test — Freeze Immutability

freeze 后不能改 config/definition。

---

# 304. Test — Freeze Does Not Validate Performance

无 Backtest 仍可成为 CANDIDATE。

---

# 305. Test — AI Cannot Freeze Directly

无 direct mutation authority。

---

# 306. Test — Campaign Definition Immutable

READY 后不能改。

---

# 307. Test — Runtime Revision Frozen

中途变化触发 stop/pause policy。

---

# 308. Test — All Candidates Fail Is Completed

不是 Campaign FAILED。

---

# 309. Test — Generation 0

initial candidate refs正确。

---

# 310. Test — Generation Ordinal

0..N稳定。

---

# 311. Test — Candidate Ordinal

稳定且 unique。

---

# 312. Test — No Winner Role

enum/API不存在 WINNER。

---

# 313. Test — Candidate VALIDATED Meaning

不改 Champion。

---

# 314. Test — Candidate STOPPED

evidence保留。

---

# 315. Test — FAILED_EXECUTION Separate

与 evaluator FAIL不同。

---

# 316. Test — Plan Stage Order

Backtest→WalkForward→Shadow。

---

# 317. Test — Cannot Skip Backtest

V1 default拒绝。

---

# 318. Test — Stage Timeout

不标 FAIL。

---

# 319. Test — Stage Run Completed vs Evaluation

run completed 可 evaluation FAIL。

---

# 320. Test — Evidence Immutable

final evidence不可改。

---

# 321. Test — PASS Semantics

required checks全部 pass。

---

# 322. Test — FAIL Semantics

valid sufficient evidence违反 rule。

---

# 323. Test — INDETERMINATE Semantics

missing/insufficient不等于 fail。

---

# 324. Test — Advance PASS

→ ADVANCE。

---

# 325. Test — Advance FAIL

→ STOP。

---

# 326. Test — Advance INDETERMINATE

→ HOLD_FOR_REVIEW。

---

# 327. Test — AI Cannot Advance

AI recommendation不改decision。

---

# 328. Test — No Manual Fail-to-Pass

Public API无 Mark PASS。

---

# 329. Test — Backtest Binding

StrategyVersion/hash/conditions一致。

---

# 330. Test — Backtest Evidence Refs

Run/Metrics/Evaluation hashes完整。

---

# 331. Test — Backtest Infrastructure Failure

FAILED_EXECUTION。

---

# 332. Test — Backtest Evaluator FAIL

STOPPED，不是 system failure。

---

# 333. Test — Backtest INDETERMINATE

review queue。

---

# 334. Test — No Evaluator Fail Retry

同 evidence不自动重跑。

---

# 335. Test — Backtest Determinism Mismatch

DETERMINISM_VIOLATION。

---

# 336. Test — WalkForward Only After Advance

通过。

---

# 337. Test — WalkForward Evidence

Window/OOS/Robustness hashes完整。

---

# 338. Test — No Selection Cash Semantics

保持08C。

---

# 339. Test — Robustness PASS

advance Shadow。

---

# 340. Test — Robustness FAIL

stop。

---

# 341. Test — Robustness INDETERMINATE

hold。

---

# 342. Test — Shadow Admission Only After WF

通过。

---

# 343. Test — CANDIDATE To SHADOW

status transition正确，hash不变。

---

# 344. Test — Shadow Does Not Champion

通过。

---

# 345. Test — Fair Shadow Campaign

same start/events/model/capital。

---

# 346. Test — No Late Join

reject。

---

# 347. Test — Shadow Evidence Complete

campaign/run/metric/evaluation hashes完整。

---

# 348. Test — Shadow PASS

Candidate VALIDATED。

---

# 349. Test — Shadow FAIL

STOPPED。

---

# 350. Test — Shadow INDETERMINATE

hold。

---

# 351. Test — Shadow Campaign Failure

FAILED_EXECUTION，不是 evaluator FAIL。

---

# 352. Test — Promotion Evidence Handoff

可 build evidence。

---

# 353. Test — No Auto Promotion Request

Evolution runner不创建。

---

# 354. Test — Validated Does Not Champion

通过。

---

# 355. Test — Outcome Hash Deterministic

completion order/UUID不影响。

---

# 356. Test — Old Outcome Immutable

new evaluator产生新 record。

---

# 357. Test — Budget Finite

required upper bounds存在。

---

# 358. Test — Candidate Budget

超限停止。

---

# 359. Test — Generation Budget

超限停止。

---

# 360. Test — AI Session Budget

超限不继续AI review。

---

# 361. Test — Mutation Budget

超限不materialize。

---

# 362. Test — Budget Exhaustion Not Failure

Campaign COMPLETED。

---

# 363. Test — Max Generations Stop

正确。

---

# 364. Test — No Candidate Advanced Stop

正确。

---

# 365. Test — No New Semantic Candidate Stop

NO_OP/duplicate导致正常停止。

---

# 366. Test — Target Validated Stop Config

按policy。

---

# 367. Test — Multiple Validated No Ranking

返回stable list，无winner。

---

# 368. Test — Generation Complete Barrier

下一代不受fast-finisher影响。

---

# 369. Test — Parent Rule-Based

无AI自由rank selection。

---

# 370. Test — Human Parent Selection Audit

actor/reason/evidence完整。

---

# 371. Test — AI Post-Run Context Frozen

通过。

---

# 372. Test — AI Cannot Override FAIL

通过。

---

# 373. Test — AI Cannot Pick Champion

无authority。

---

# 374. Test — Next Generation Uses Completed Evidence

未完成candidate不能作为formal parent evidence。

---

# 375. Test — Automated Mode Boundaries

research only。

---

# 376. Test — Automated Mode Cannot Promote

通过。

---

# 377. Test — Automated Mode Cannot Live Enable

通过。

---

# 378. Test — Human Review Default

AI proposal需review。

---

# 379. Test — Memory Failed Candidate

failure evidence可发布。

---

# 380. Test — No Survivorship Bias

policy可包含failed memory。

---

# 381. Test — Generation Summary No Winner

无best/fitness字段。

---

# 382. Test — Campaign Hash Deterministic

operational completion order不影响。

---

# 383. Test — Pause

不调度新work。

---

# 384. Test — Running Work On Pause

可按policy完成。

---

# 385. Test — Resume Same Runtime

成功。

---

# 386. Test — Resume Runtime Changed

拒绝/新Campaign。

---

# 387. Test — Stop Graceful

COMPLETED/MANUAL_STOP。

---

# 388. Test — Cancel

CANCELLED。

---

# 389. Test — Retry Infra Only

只对system failure。

---

# 390. Test — No Retry Evaluation Fail

通过。

---

# 391. Test — Stage Attempt History

保留。

---

# 392. Test — Same Backtest Multiple Success

fingerprint一致。

---

# 393. Test — Determinism Violation No Pick Better

不能选其中一个。

---

# 394. Test — Shadow Retry New Episode

不混旧future evidence。

---

# 395. Test — Evaluator Revision New Plan

通过。

---

# 396. Test — Frozen Evaluator Ref

中途不偷换。

---

# 397. Test — Research Condition Fingerprint

包含required fields。

---

# 398. Test — Research Condition Mismatch

evidence incompatible。

---

# 399. Test — No Evidence Laundering

不同candidate/runtime evidence不能拼。

---

# 400. Test — Strategy Identity Stage Check

id/hash一致。

---

# 401. Test — No Mid-Validation Mutation

immutable。

---

# 402. Test — Derived Candidate New Version

下一代不改原candidate。

---

# 403. Test — Lineage End-to-End

Mutation→Candidate→BT→WF→Shadow可追踪。

---

# 404. Test — NOT_RUN Separate

未执行stage不算 FAIL。

---

# 405. Test — Hypothesis Status From Evidence

AI不能直接SUPPORTED。

---

# 406. Test — Hypothesis Scope

保留dataset/symbol/runtime。

---

# 407. Test — No Action Legitimate

Campaign可正常停止。

---

# 408. Test — Collect More Data

不伪造新data。

---

# 409. Test — No Synthetic Kline

Evolution无此能力。

---

# 410. Test — Candidate Parallel Backtests

资源上限内并行。

---

# 411. Test — Cross-Stage Ordering

同candidate严格stage order。

---

# 412. Test — Shadow Generation Barrier

member set冻结后启动。

---

# 413. Test — Stable Scheduling

ordinal决定稳定顺序。

---

# 414. Test — Crash Recovery

不重复run。

---

# 415. Test — Work Key Idempotency

通过。

---

# 416. Test — Duplicate Scheduler Tick

不重复创建 authoritative stage run。

---

# 417. Test — Event Loss Reconciliation

poll/query可恢复状态。

---

# 418. Test — No Fake Completion

无downstream evidence不能PASS。

---

# 419. Test — Review Queue

INDETERMINATE进入。

---

# 420. Test — Review No Mark PASS

通过。

---

# 421. Test — Review Rerun Infra

仅system failure可选。

---

# 422. Test — Persistence Restart

campaign/generation/candidate/evidence恢复。

---

# 423. Test — Concurrent Budget Reservation

不超限。

---

# 424. Test — Metrics Cardinality

通过。

---

# 425. Architecture Tests

必须断言：

```text
evolution runner does not implement Backtest engine
evolution runner does not implement WalkForward engine
evolution runner does not implement Shadow execution
evolution runner does not calculate metrics
evolution runner does not approve Promotion
evolution runner does not mutate Champion
evolution runner has no LiveExecutionGateway dependency
evolution runner has no LiveTradingControl mutation dependency
evolution runner has no RiskPolicy activation dependency
AI module cannot set StageAdvanceDecision directly
strategy module does not depend on evolution.internal
evolution accesses downstream modules only through public APIs/events
```

---

# 426. PostgreSQL Testcontainers

覆盖：

```text
campaign definition immutability
generation ordinal uniqueness
candidate ordinal uniqueness
candidate strategy uniqueness per generation
freeze record persistence
validation plan immutability
stage run idempotency
stage evidence immutability
stage decision immutability
candidate outcome immutability
budget atomicity
review queue persistence
campaign restart
concurrent scheduler
audit append-only
```

---

# 427. Performance

Evolution 不在 Live hot path。

必须：

```text
bounded candidate count
bounded generation count
bounded concurrency
bounded AI sessions
bounded mutation count
paged history queries
no full raw Kline load into orchestrator
no unbounded result aggregation
```

---

# 428. Large Candidate Sets

如果 candidate 数量超 budget：

```text
reject campaign definition
```

不要：

```text
start then silently truncate
```

---

# 429. Backpressure

downstream research worker backlog：

```text
pause scheduling
```

而不是无限 enqueue。

---

# 430. Shadow Is Naturally Time-Bounded

ShadowCampaign 必须有：

```text
termination policy
```

沿用 09A。

---

# 431. Implementation Tasks

## Task 1 — Candidate Freeze

实现：

```text
FreezeStrategyDraftAsCandidateCommand
CandidateFreezeRecord
freeze validation
```

## Task 2 — Evolution Campaign Domain

实现：

```text
EvolutionCampaign
EvolutionCampaignDefinition
EvolutionGeneration
EvolutionCandidate
```

## Task 3 — Budgets / Stop Criteria

实现：

```text
EvolutionBudget
EvolutionStoppingCriteria
EvolutionGenerationPolicy
atomic budget counters
```

## Task 4 — Candidate Validation Plan

实现：

```text
CandidateValidationPlan
ValidationStageDefinition
research condition fingerprint
```

## Task 5 — Stage Run Model

实现：

```text
ValidationStageRun
attempts
work keys
idempotency
```

## Task 6 — Backtest Stage Adapter

复用 06C/06D Public API。

## Task 7 — Walk-Forward Stage Adapter

复用 08A～08C Public API。

## Task 8 — Shadow Stage Adapter

复用 09A/09B Public API。

## Task 9 — Candidate Validation Evidence

实现：

```text
CandidateValidationEvidence
CandidateValidationCheck
evidence hash
compatibility validation
```

## Task 10 — Stage Advance Policy

实现：

```text
PASS→ADVANCE
FAIL→STOP
INDETERMINATE→HOLD
```

版本化并保持 deterministic。

## Task 11 — Validation Outcome

实现：

```text
CandidateValidationOutcome
outcome hash
immutability
```

## Task 12 — Promotion Evidence Handoff

仅 build evidence，不创建 Promotion approval/Champion switch。

## Task 13 — AI Post-Run Review

调用 11A：

```text
POST_RUN_ANALYSIS
```

使用 frozen generation evidence。

## Task 14 — Next Generation Integration

调用 11B：

```text
proposal
mutation
DRAFT
freeze CANDIDATE
```

受 review/policy/budget 限制。

## Task 15 — Research Memory Feedback

发布：

```text
failure modes
lessons
hypothesis evidence
```

复用 11A policy。

## Task 16 — Pause / Resume / Stop / Cancel

实现完整 lifecycle。

## Task 17 — Crash Recovery

实现：

```text
scheduler work reconciliation
stage run correlation
pending decisions
budget recovery
```

## Task 18 — Fair Shadow Barrier

generation WalkForward 完成后 freeze Shadow member set。

## Task 19 — Persistence

Flyway + jOOQ 实现 253 节。

## Task 20 — Public API

实现 264 节。

## Task 21 — Frontend

实现：

```text
Campaign
Generation
Candidate
Stage Timeline
Evidence
AI Review
Review Queue
Budget
Promotion Evidence handoff
```

## Task 22 — Observability

metrics / alerts / logs。

## Task 23 — Tests

实现 299～426 节。

---

# 432. Acceptance Criteria

完成后必须满足：

1. Candidate Validation 与 Promotion 分离。
2. Validation PASS 不等于 Champion。
3. Validation FAIL 与 execution failure 分离。
4. INDETERMINATE 不等于 FAIL。
5. Backtest PASS 不等于 WalkForward PASS。
6. WalkForward PASS 不等于 Shadow PASS。
7. Shadow PASS 不等于 Promotion approval。
8. AI Review 不是 validation authority。
9. AI Recommendation 不是 stage transition authority。
10. Evolution Loop 不是 autonomous production loop。
11. Evolution Loop 有 finite bounds。
12. Evolution Loop 可 stop。
13. Evolution Loop 可 resume。
14. evidence immutable。
15. evaluated StrategyVersion immutable。
16. Candidate freeze 固定 semantic hashes。
17. validation绑定 exact StrategyVersion/config/runtime。
18. incompatible evidence 不混用。
19. failed candidate evidence保留。
20. stopped candidate evidence保留。
21. system不生成winner ranking。
22. next generation来自completed evidence。
23. AI不fabricate validation metrics。
24. AI不start Live。
25. AI不approve Promotion。
26. AI不modify Champion。
27. PostgreSQL是evolution source of truth。
28. DRAFT→CANDIDATE freeze完成。
29. freeze不验证performance。
30. freeze preconditions完整。
31. freeze explicit command完成。
32. AI无direct freeze authority。
33. CandidateFreezeRecord immutable。
34. freeze hash canonical。
35. EvolutionCampaign完成。
36. campaign statuses完整。
37. COMPLETED不代表找到好策略。
38. FAILED只代表campaign-level failure。
39. all evaluator FAIL仍可Campaign COMPLETED。
40. CampaignDefinition完成。
41. READY后definition immutable。
42. research conditions固定。
43.环境变更不冒充strategy evolution。
44. runtime revision mid-campaign默认不能继续混用。
45. EvolutionGeneration完成。
46. generation ordinal从0开始。
47. Generation0来源明确。
48. next generation只来自completed prior evidence。
49.未完成candidate不能作为formal parent evidence。
50. EvolutionCandidate完成。
51. candidate role仅PRIMARY/REFERENCE。
52.无WINNER role。
53. candidate status完整。
54. VALIDATED不自动promotion。
55. STOPPED语义正确。
56. FAILED_EXECUTION独立。
57. Candidate hash canonical。
58. candidateOrdinal稳定。
59. completion order不影响结果。
60. CandidateValidationPlan immutable。
61. stage固定BACKTEST/WALK_FORWARD/SHADOW。
62. V1三个stage默认required。
63. StageDefinition完成。
64. stage budget可配置。
65. timeout不自动FAIL。
66. ValidationStageRun完成。
67. run status完整。
68. run COMPLETED不代表evaluation PASS。
69. CandidateValidationEvidence完成。
70. evidence strategy/hash/conditions绑定完整。
71. evaluation statuses PASS/FAIL/INDETERMINATE。
72. PASS语义严格。
73. FAIL语义严格。
74. INDETERMINATE语义严格。
75. StageAdvanceDecision完成。
76. decision支持ADVANCE/STOP/HOLD。
77. AI不能直接ADVANCE。
78. StageAdvancePolicy versioned。
79.默认PASS→ADVANCE。
80.默认FAIL→STOP。
81.默认INDETERMINATE→HOLD。
82.普通review不能FAIL→PASS。
83. Backtest复用06C/06D。
84. Backtest输入冻结。
85. Backtest evidence引用Run/Metrics/Evaluation hash。
86. Backtest infra failure与evaluator FAIL分离。
87. Backtest evaluator FAIL默认stop。
88. Backtest INDETERMINATE进入review。
89. infra retry bounded。
90. evaluator FAIL不自动rerun。
91. determinism mismatch可检测。
92. determinism mismatch不挑更好结果。
93. WalkForward只在Backtest advance后执行。
94. WalkForward输入冻结。
95. WalkForward evidence完整。
96. NO_SELECTION=CASH保持。
97. robustness PASS→Shadow。
98. robustness FAIL→stop。
99. robustness INDETERMINATE→review。
100. WalkForward使用OOS evidence。
101. Shadow只在WF advance后进入。
102. CANDIDATE→SHADOW符合09A。
103. status变更不改definition/config hash。
104. SHADOW不产生Live authority。
105.同Generation Shadow公平条件一致。
106. late candidate不能加入已运行campaign。
107. Shadow evidence hashes完整。
108. Shadow PASS→VALIDATED。
109. Shadow FAIL→STOPPED。
110. Shadow INDETERMINATE→review。
111. Shadow campaign system failure→FAILED_EXECUTION。
112. PromotionEvidence handoff完成。
113. handoff只创建evidence。
114.不自动创建PromotionRequest。
115. validated candidate不改变Champion。
116. CandidateValidationOutcome完成。
117. outcome enum完整。
118. outcome hash canonical。
119. terminal outcome immutable。
120. evaluator变更新建validation plan/record。
121. EvolutionBudget完成。
122. maxGenerations finite。
123. maxCandidatesTotal finite。
124. maxCandidatesPerGeneration finite。
125.无infinite loop。
126. budget consumption完整。
127.并发预算不oversubscribe。
128. budget exhausted正常停止。
129. budget exhaustion不是FAILED。
130. stopping criteria完整。
131. TARGET_VALIDATION_ACHIEVED语义明确。
132. stopOnFirstValidated可配置。
133. multiple validated不排名。
134. promotion choice不由11C自动决定。
135. no-new-semantic-candidate正常停止。
136. GenerationPolicy完成。
137. generation complete barrier默认true。
138. fast-finisher不影响下一代。
139. parent selection不由AI排名。
140. parent source rules显式。
141.无fitness ranking默认。
142.可使用离散validation facts过滤。
143. human parent selection有audit。
144. generation AI review使用frozen evidence。
145. AI review不能看未来。
146. AI review可提出next proposal。
147. AI不能override evaluator。
148. AI不能pick Champion。
149. next generation走11B正式链。
150. next generation受budget。
151. next generation受mutation policy。
152. next generation受semantic dedup。
153. next generation受review policy。
154. automated research模式只在research boundary。
155. automated mode不能promotion。
156. automated mode不能Live enable。
157. automated mode不能Risk change。
158. human review默认保留。
159. research memory feedback完成。
160. failed candidate可写failure memory。
161.无survivorship bias默认。
162. GenerationSummary完成。
163. summary无winner/fitness字段。
164. CampaignSummary完成。
165. campaign execution hash canonical。
166. completion order不影响hash。
167. Pause完成。
168. pause不调度新work。
169. paused evidence不丢。
170. Resume重新检查runtime/conditions/budget。
171. runtime变更时不能无条件resume。
172. Stop与Cancel分离。
173. manual stop有stop reason。
174. Shadow manual stop沿用09A。
175. EvolutionRetryPolicy完成。
176. retry只针对infrastructure。
177.不为提高evaluation而retry。
178. stage attempt history保留。
179. authoritative accepted attempt明确。
180. deterministic backtest重复成功fingerprint必须一致。
181. Shadow retry是新evidence episode。
182. evaluator revision产生new plan。
183. frozen evaluator不偷换。
184. ResearchConditionFingerprint完成。
185. fingerprint fields完整。
186. fingerprint mismatch evidence incompatible。
187.无evidence laundering。
188.每stage检查same strategyVersion/hash。
189. CANDIDATE→SHADOW hash不变。
190. candidate mid-validation不可mutation。
191. next-generation必须new StrategyVersion。
192. end-to-end lineage可追踪。
193. CandidateValidationCheck完成。
194. check status完整。
195. NOT_APPLICABLE受policy限制。
196. reason codes完成。
197. promotion evidence只给VALIDATED candidate。
198. promotion evidence仍受09B/10A验证。
199. Evolution Loop无PromotionApproval path。
200. Evolution Loop无Champion mutation path。
201. Evolution Loop无LiveExecutionGateway dependency。
202. failed candidate AI context包含真实失败原因。
203.未运行stage明确NOT_RUN。
204. NOT_RUN不等于FAIL。
205. stage evidence state完整。
206. memory反馈链完成。
207. hypothesis状态由evidence service更新。
208. AI不能直接SUPPORTED。
209. hypothesis引用validation evidence。
210. hypothesis scope保留。
211. campaign可绑定ResearchQuestion。
212. campaign completion允许INCONCLUSIVE。
213. NO_ACTION合法。
214. COLLECT_MORE_DATA合法。
215. Evolution不制造synthetic Kline。
216. candidate Backtest可bounded并行。
217. candidate cross-stage严格有序。
218. generation Shadow barrier完成。
219. shadow member set frozen。
220. resource policy完成。
221.各research worker并发上限完成。
222. scheduler稳定按ordinal排序。
223. completion order不影响next generation。
224. crash recovery完成。
225. WorkKey完成。
226. duplicate scheduler tick幂等。
227. event loss可reconcile。
228.无fake completion。
229. review queue完成。
230. review无Mark PASS。
231. review actor/reason/evidence完整。
232. campaign可因review暂停。
233. persistence tables完成。
234. generation ordinal unique。
235. candidate ordinal unique。
236. generation内strategy version unique。
237. stage work idempotency完成。
238. evidence immutable。
239. outcome immutable。
240. EvolutionAuditRecord完成。
241. audit actions完整。
242. audit append-only。
243. Public API完成。
244. Runner只负责编排。
245. Runner不实现Backtest。
246. Runner不实现WalkForward。
247. Runner不实现Shadow execution。
248. Runner不计算metrics。
249. Runner不实现Promotion gate。
250. CandidateValidationService完成。
251. stage adapters完成。
252. stage adapter边界清晰。
253.无巨型stage switch。
254. frontend Evolution页面完成。
255. Campaign Overview完成。
256. Generation View完成。
257. Stage Timeline完成。
258. Evidence Drilldown完成。
259. UI明确FAIL vs FAILED_EXECUTION。
260. UI独立显示INDETERMINATE。
261. UI无Best/Winner/Top自动结论。
262. Validated Candidates无自动排名。
263. AI Review panel完成。
264. AI advisory label完成。
265. budget view完成。
266. Pause/Stop/Cancel UI区分。
267. review queue完成。
268. UI无Mark PASS按钮。
269. VALIDATED可Build Promotion Evidence。
270. Evolution自动流无Promote Champion按钮。
271. SSE完成。
272. SSE不是source of truth。
273. metrics完成。
274. metrics无高基数ID。
275. alerts完成。
276. Evolution failure默认不影响Live。
277. structured logs完成。
278. Evolution safe defaults disabled。
279. automated research safe default disabled。
280. Live core不依赖Evolution enabled。
281. Freeze DRAFT Test通过。
282. Freeze Invalid Test通过。
283. Freeze Lineage Missing Test通过。
284. Freeze Immutability Test通过。
285. Freeze No Performance Test通过。
286. AI Cannot Freeze Test通过。
287. Campaign Definition Immutable Test通过。
288. Runtime Revision Frozen Test通过。
289. All Candidates Fail Completed Test通过。
290. Generation0 Test通过。
291. Generation Ordinal Test通过。
292. Candidate Ordinal Test通过。
293. No Winner Role Test通过。
294. Candidate Validated Meaning Test通过。
295. Candidate Stopped Test通过。
296. Failed Execution Separate Test通过。
297. Plan Stage Order Test通过。
298. Cannot Skip Backtest Test通过。
299. Stage Timeout Test通过。
300. Run Completed vs Evaluation Test通过。
301. Evidence Immutable Test通过。
302. PASS Semantics Test通过。
303. FAIL Semantics Test通过。
304. INDETERMINATE Semantics Test通过。
305. Advance PASS Test通过。
306. Advance FAIL Test通过。
307. Advance INDETERMINATE Test通过。
308. AI Cannot Advance Test通过。
309. No Manual Fail-to-Pass Test通过。
310. Backtest Binding Test通过。
311. Backtest Evidence Refs Test通过。
312. Backtest Infrastructure Failure Test通过。
313. Backtest Evaluator FAIL Test通过。
314. Backtest INDETERMINATE Test通过。
315. No Evaluator Fail Retry Test通过。
316. Backtest Determinism Mismatch Test通过。
317. WalkForward Only After Advance Test通过。
318. WalkForward Evidence Test通过。
319. No Selection Cash Test通过。
320. Robustness PASS Test通过。
321. Robustness FAIL Test通过。
322. Robustness INDETERMINATE Test通过。
323. Shadow Admission Only After WF Test通过。
324. Candidate To Shadow Test通过。
325. Shadow Does Not Champion Test通过。
326. Fair Shadow Campaign Test通过。
327. No Late Join Test通过。
328. Shadow Evidence Complete Test通过。
329. Shadow PASS Test通过。
330. Shadow FAIL Test通过。
331. Shadow INDETERMINATE Test通过。
332. Shadow Campaign Failure Test通过。
333. Promotion Evidence Handoff Test通过。
334. No Auto Promotion Request Test通过。
335. Validated Does Not Champion Test通过。
336. Outcome Hash Test通过。
337. Old Outcome Immutable Test通过。
338. Budget Finite Test通过。
339. Candidate Budget Test通过。
340. Generation Budget Test通过。
341. AI Session Budget Test通过。
342. Mutation Budget Test通过。
343. Budget Exhaustion Not Failure Test通过。
344. Max Generations Stop Test通过。
345. No Candidate Advanced Stop Test通过。
346. No New Semantic Candidate Stop Test通过。
347. Target Validated Stop Test通过。
348. Multiple Validated No Ranking Test通过。
349. Generation Complete Barrier Test通过。
350. Parent Rule-Based Test通过。
351. Human Parent Audit Test通过。
352. AI Post-Run Context Frozen Test通过。
353. AI Cannot Override FAIL Test通过。
354. AI Cannot Pick Champion Test通过。
355. Next Generation Completed Evidence Test通过。
356. Automated Mode Boundary Test通过。
357. Automated Mode Cannot Promote Test通过。
358. Automated Mode Cannot Live Enable Test通过。
359. Human Review Default Test通过。
360. Memory Failed Candidate Test通过。
361. No Survivorship Bias Test通过。
362. Generation Summary No Winner Test通过。
363. Campaign Hash Test通过。
364. Pause Test通过。
365. Running Work On Pause Test通过。
366. Resume Same Runtime Test通过。
367. Resume Runtime Changed Test通过。
368. Stop Graceful Test通过。
369. Cancel Test通过。
370. Retry Infra Only Test通过。
371. No Retry Evaluation Fail Test通过。
372. Stage Attempt History Test通过。
373. Multiple Success Fingerprint Test通过。
374. Determinism Violation Test通过。
375. Shadow Retry New Episode Test通过。
376. Evaluator Revision New Plan Test通过。
377. Frozen Evaluator Ref Test通过。
378. Research Condition Fingerprint Test通过。
379. Research Condition Mismatch Test通过。
380. No Evidence Laundering Test通过。
381. Strategy Identity Stage Check Test通过。
382. No Mid-Validation Mutation Test通过。
383. Derived Candidate New Version Test通过。
384. Lineage End-to-End Test通过。
385. NOT_RUN Separate Test通过。
386. Hypothesis Status Evidence Test通过。
387. Hypothesis Scope Test通过。
388. No Action Legitimate Test通过。
389. Collect More Data Test通过。
390. No Synthetic Kline Test通过。
391. Candidate Parallel Backtests Test通过。
392. Cross-Stage Ordering Test通过。
393. Shadow Generation Barrier Test通过。
394. Stable Scheduling Test通过。
395. Crash Recovery Test通过。
396. Work Key Idempotency Test通过。
397. Duplicate Scheduler Tick Test通过。
398. Event Loss Reconciliation Test通过。
399. No Fake Completion Test通过。
400. Review Queue Test通过。
401. Review No Mark PASS Test通过。
402. Review Rerun Infra Test通过。
403. Persistence Restart Test通过。
404. Concurrent Budget Reservation Test通过。
405. Metrics Cardinality Test通过。
406. Architecture Tests通过。
407. PostgreSQL Testcontainers Tests通过。
408. bounded concurrency/performance tests通过。
409. `mvn test`通过。
410. `mvn verify`通过。

---

# 433. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Candidate Freeze:
- command:
- validation:
- freeze record:
- immutable hashes:

Evolution Campaign:
- definition:
- lifecycle:
- execution mode:
- generations:
- candidates:
- ordinals:
- hashes:

Validation Plan:
- stages:
- research condition fingerprint:
- evaluators:
- budgets:
- timeout:
- advance policy:

Backtest Validation:
- start:
- evidence:
- evaluator:
- determinism:
- retry:

Walk-Forward Validation:
- window plan:
- OOS:
- robustness:
- evidence:

Shadow Validation:
- admission:
- CANDIDATE→SHADOW:
- fair campaign:
- barrier:
- evidence:
- evaluation:

Candidate Outcome:
- PASS/FAIL/INDETERMINATE:
- STOPPED:
- FAILED_EXECUTION:
- outcome hash:

Evolution Budget:
- generation:
- candidates:
- runs:
- AI sessions:
- mutations:
- stop reasons:

AI Review:
- frozen context:
- advisory boundary:
- next-generation proposals:
- review requirements:

Next Generation:
- parent policy:
- mutation integration:
- DRAFT:
- candidate freeze:
- semantic dedup:

Research Memory:
- failure memory:
- hypotheses:
- lessons:
- provenance:

Recovery:
- work keys:
- idempotency:
- scheduler restart:
- event reconciliation:

Promotion Handoff:
- evidence only:
- no promotion approval:
- no Champion mutation:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Observability:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred:
- autonomous Champion promotion
- automatic Live strategy replacement
- fitness ranking
- genetic algorithms
- crossover
- Bayesian optimization
- reinforcement learning
- live A/B capital allocation
- unbounded autonomous evolution
- multi-agent strategy competition

TODO:
- ...

Blockers:
- ...
```

---

# 434. Final Constraint

QSP Evolution Loop 必须始终遵循：

```text
DRAFT candidate
→ freeze CANDIDATE
→ Backtest
→ deterministic evaluation
→ Walk-Forward
→ OOS robustness
→ Shadow
→ Shadow evaluation
→ immutable validation outcome
→ optional research review
→ optional next-generation proposal
```

下一代：

```text
completed evidence
→ frozen AI/Human research context
→ reviewed proposal
→ 11B deterministic mutation
→ new DRAFT
→ new CANDIDATE
```

生产治理：

```text
VALIDATED candidate
→ Promotion Evidence
→ Promotion Gate
→ Human Approval
→ Champion
```

绝不：

```text
Backtest PASS
→ Champion
```

绝不：

```text
Walk-Forward PASS
→ Champion
```

绝不：

```text
Shadow PASS
→ Champion
```

绝不：

```text
AI says “candidate A is best”
→ Champion A
```

绝不：

```text
candidate FAIL
→ delete evidence
```

绝不：

```text
candidate INDETERMINATE
→ silently treat as FAIL
```

绝不：

```text
system failure
→ mark strategy bad
```

绝不：

```text
evaluator FAIL
→ rerun until PASS
```

绝不：

```text
fast candidate finishes first
→ automatically becomes parent
```

绝不：

```text
Generation not complete
→ future evidence influences current generation
```

绝不：

```text
runtime revision changed
→ silently combine old/new evidence
```

绝不：

```text
Evolution Loop
→ LiveTradingControl ENABLED
```

必须始终成立：

```text
Candidate Freeze
= immutable research subject

Backtest
= deterministic historical evidence

Walk-Forward
= out-of-sample robustness evidence

Shadow
= forward-only simulated execution evidence

CandidateValidationEvidence
= immutable stage evidence

StageAdvancePolicy
= deterministic research-stage gate

AI Post-Run Review
= advisory interpretation

Research Memory
= provenance-preserving learning

Mutation Engine
= deterministic next-candidate construction

Evolution Budget
= finite loop boundary

CandidateValidationOutcome
= research outcome

Promotion Gate
= production-governance boundary

Champion
= never decided by Evolution Loop
```

只有当 QSP 能明确回答：

```text
这个 Candidate 从哪个 DRAFT 冻结而来？
冻结时 definition/config hash 是什么？
它属于哪一个 Evolution Generation？
它用了哪个 Validation Plan？
Backtest 的 exact run/evaluator/hash 是什么？
Backtest FAIL 是策略评价失败还是系统执行失败？
Walk-Forward 的 WindowPlan/OOS/Robustness evidence 是什么？
Shadow 是否和同代候选看到了同一 observation sequence？
Shadow PASS/FAIL/INDETERMINATE 的 evidence 是什么？
哪些 stage 没有运行，为什么？
为什么 Candidate 被 ADVANCE、STOP 或 HOLD？
AI review 看到了哪些 frozen evidence？
AI 是否只是提出下一代研究建议？
下一代 Mutation 是否使用确定性 11B Engine？
为什么没有重复生成相同 semantic StrategyVersion？
Campaign 已使用多少 generations/candidates/runs/AI sessions？
什么 stopping criterion 终止了循环？
如果系统崩溃，哪些 stage 会恢复而不会重复运行？
是否发生过 determinism mismatch？
是否存在 incompatible research condition evidence？
VALIDATED Candidate 为什么仍然不是 Champion？
最终 Promotion Evidence 是否仍需独立 Gate 与 Human Approval？
```

QSP 才具备“有限、可停止、可恢复、可审计”的 AI Strategy Evolution 研究闭环。
