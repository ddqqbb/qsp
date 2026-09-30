# QSP-14H AI Research 与 Evolution Workbench v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: AI Research / Research Context / Research Memory / Hypothesis / Counterfactual / Strategy Proposal / Mutation / Autonomous Research / Evolution  
> **Frontend**: `unm` / Vue 3 / TypeScript / Vite 8 / Pinia / Element Plus / Apache ECharts  
> **Backend**: `unx` / Java 25 / Spring Boot 4.1.1 / Spring Modulith 2.1.1 / Spring AI 2.0.1  
> **API**: REST `/api/v1` + SSE  
> **Database**: PostgreSQL 18.x  
> **Cache**: Redis 8.x（rebuildable only）  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Primary Routes**:
> - `/research/ai`
> - `/research/ai/sessions`
> - `/research/ai/sessions/:researchSessionId`
> - `/research/hypotheses`
> - `/research/hypotheses/:hypothesisId`
> - `/research/counterfactuals`
> - `/research/counterfactuals/:counterfactualRunId`
> - `/research/proposals`
> - `/research/proposals/:proposalId`
> - `/research/programs`
> - `/research/programs/:researchProgramId`
> - `/research/evolution`
> - `/research/evolution/:evolutionRunId`
> - `/research/memory`
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-02-前端架构-v1.0.md`
> - `QSP-04A` ～ `QSP-04E`
> - `QSP-06A` ～ `QSP-09B`
> - `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md`
> - `QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md`
> - `QSP-11D-AI-Hypothesis与Counterfactual-Research-v1.0.md`
> - `QSP-11E-AI-Research-Orchestrator与Autonomous-Research-Boundary-v1.0.md`
> - `QSP-12A-Identity-RBAC与Audit-Actor-v1.0.md`
> - `QSP-12B-Secrets-Credential与Security-Hardening-v1.0.md`
> - `QSP-12F-Data-Retention-Archival与Privacy-Governance-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12I-API-Contract-Versioning与Idempotency-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-14A-Operator-Console-Information-Architecture与Navigation-v1.0.md`
> - `QSP-14F-Strategy-Management与Signal-Decision-Workbench-v1.0.md`
> - `QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md`

---

# 1. Objective

AI Research Workbench 是 QSP 用来组织：

```text
Research Context
→ Hypothesis
→ Counterfactual
→ AI Proposal
→ MutationPlan
→ DRAFT StrategyVersion
→ Candidate Validation
→ Evolution Loop
→ Research Memory
```

的主要界面。

这里必须避免一个最危险的误解：

```text
AI说得有道理
→ 就代表策略有效
→ 就代表可以上线
```

QSP 的正式规则始终是：

```text
AI
→ proposes
→ explains
→ organizes
→ searches bounded research space
→ invokes governed research tools
```

而权威事实仍来自：

```text
QSP deterministic calculators
Backtest
Walk-Forward
Shadow
Promotion Gate
Human governance
```

AI Research Console 必须能回答：

```text
AI这次研究到底基于什么Context？
哪些事实来自QSP，哪些是AI解释？
这个Hypothesis是谁提出的？
Hypothesis状态是谁判定的？
这个Counterfactual是不是完整portfolio replay？
它是否只能说明“如果这样重放会怎样”，而不是因果关系？
这个Strategy Proposal到底有没有Materialize？
Materialize以后为什么只是DRAFT？
这个MutationPlan具体修改了哪些typed字段？
AI有没有试图调用被禁止的工具？
Research Program允许它自动运行到什么程度？
Autonomy Level是什么？
预算还剩多少？
为什么AI不能直接Promotion？
为什么Evolution Loop全部完成以后仍然不能自动变成Champion？
哪些Research Memory是原始AI文本，哪些是curated memory？
```

核心原则：

> **AI Workbench 是研究能力放大器，不是生产交易权力入口。AI 产生的是 proposal、hypothesis、explanation、research workflow 和 candidate evidence；Production authority 仍完全属于 QSP deterministic rules + formal governance + Human approval。**

---

# 2. Fundamental Separation

必须永久成立：

```text
AI Output
≠ Authoritative Fact

AI Explanation
≠ Deterministic Calculation

AI Proposal
≠ StrategyVersion

AI Proposal
≠ Candidate

AI Proposal
≠ Champion

MutationPlan
≠ Applied Production Change

MutationPlan
≠ StrategyVersion Until Materialized

Materialized Version
≠ Candidate Until Frozen

Candidate
≠ Validated Candidate

Validated Candidate
≠ Promotion Approved

Promotion Approved
≠ Champion Switched

Champion Switched
≠ Live Enabled

Hypothesis
≠ Evidence

Evidence
≠ Hypothesis Support Until Evaluated

Hypothesis SUPPORTED
≠ Causal Proof

Counterfactual Replay
≠ Causal Inference

Event-Local Counterfactual
≠ Full Portfolio Replay

Research Memory
≠ Source Of Truth

Curated Memory
≠ Current Fact

AI Session
≠ Human Actor

InitiatorActor
≠ EffectiveActor

Autonomous Research
≠ Autonomous Production

Research Tool Permission
≠ Production Permission

Tool Call ALLOW
≠ Tool Result Valid

Tool Result
≠ Promotion Evidence Automatically

Tool Invocation
≠ Business Authority

Research Program
≠ Deployment Plan

Research Budget
≠ Risk Budget

Research Stop Condition
≠ Production Kill Switch

AI Provider Availability
≠ Research Correctness

AI Model Confidence
≠ Signal Score

AI Confidence
≠ Statistical Confidence

Prompt
≠ Strategy Config

Prompt
≠ Secret Store

Research Transcript
≠ Research Memory

Research Memory
≠ Audit Log

AI-Generated Code
≠ Production Code

AI Proposal Rank
≠ Promotion Ranking

Evolution Iteration
≠ Champion Generation
```

---

# 3. Non-Negotiable Production Boundary

AI / Automation 必须永久禁止直接执行：

```text
PlaceLiveOrder
CancelLiveOrder
EnableLiveTrading
DisableLiveTrading unless explicitly Human restrictive workflow and not AI
ArmProductionSideEffectGuard
ApprovePromotion
ExecutePromotion
SwitchChampion
ActivateRiskPolicy
ReleaseOperationalRestriction
RotateCredential
ReadSecret
WriteSecret
ArbitrarySQL
Shell
ModifyProductionCode
DeployRelease
RunUnboundedResearch
```

UI 必须把这些：

```text
Forbidden Capability
```

显式展示在 Research Program / Tool Policy 页面中。

---

# 4. Core Invariants

必须永久成立：

```text
AI facts shown as authoritative
must originate from QSP typed data or deterministic calculators

AI-generated prose
must be labeled non-authoritative explanation

AI
must not invent metric values

AI
must not mark validation PASS

AI
must not mark hypothesis SUPPORTED by itself

AI
must not approve Promotion

AI
must not execute Promotion

AI
must not switch Champion

AI
must not enable Live

AI
must not arm Guard

AI
must not activate RiskPolicy

AI
must not clear safety restriction

AI
must not access SecretMaterial

AI
must not directly mutate production database

AI
must not execute arbitrary SQL

AI
must not execute shell

AI
must not directly modify production source code

AI
must not invoke arbitrary URLs

AI
must operate through typed Tool Registry

every tool call
must pass schema validation

every tool call
must pass scope validation

every tool call
must pass permission validation

every tool call
must pass budget validation

every tool call
must pass boundary validation

every tool call
must be audited

every AI-generated candidate
must preserve exact origin lineage

every materialized proposal
must become DRAFT first

every candidate
must pass formal validation chain

every autonomous workflow
must be bounded

every Research Program
must have explicit budget

frontend
must not convert AI prose to StrategyConfig automatically

frontend
must not infer support/rejection from AI text

frontend
must not hide DENIED tool calls

frontend
must not hide budget exhaustion

frontend
must not hide failed/indeterminate experiments

frontend
must not present AI output as production recommendation

page load
must not start AI session or research job

opening a Research Memory
must not call AI provider

viewing a proposal
must not materialize it

viewing an evolution run
must not start next iteration

all AI-side production boundaries
must fail closed
```

---

# 5. Scope

本规格定义：

```text
AI Research Overview
Research Session List / Detail
Research Context View
Research Memory View
Hypothesis List / Detail
Counterfactual List / Detail
Strategy Proposal List / Detail
MutationPlan View
Proposal Materialization Boundary
Research Program List / Detail
Autonomy Level View
Tool Registry View
Tool Call Timeline
Budget View
Human Gate View
Evolution Run List / Detail
Candidate Lineage
Validation Links
Research Memory Curation
AI Provider State
Permissions
API Contracts
SSE
Frontend Architecture
Testing
Traceability
Acceptance Criteria
```

---

# 6. Non-Goals

V1 不实现：

```text
AI chat directly connected to Live trading
AI unrestricted shell
AI arbitrary SQL console
AI production code writer with auto merge
AI autonomous deploy
AI autonomous Promotion
AI autonomous Champion switch
AI autonomous Live enable
AI autonomous RiskPolicy activation
general-purpose agent marketplace
arbitrary MCP-like production tool discovery
unbounded self-improving loop
LLM-as-metric-calculator
LLM-as-backtest-engine
LLM-as-risk-engine
```

---

# 7. Routes

正式：

```text
/research/ai
/research/ai/sessions
/research/ai/sessions/:researchSessionId
/research/hypotheses
/research/hypotheses/:hypothesisId
/research/counterfactuals
/research/counterfactuals/:counterfactualRunId
/research/proposals
/research/proposals/:proposalId
/research/programs
/research/programs/:researchProgramId
/research/evolution
/research/evolution/:evolutionRunId
/research/memory
```

---

# 8. Route Names

建议：

```text
research.ai
research.aiSessions
research.aiSessionDetail
research.hypotheses
research.hypothesisDetail
research.counterfactuals
research.counterfactualDetail
research.proposals
research.proposalDetail
research.programs
research.programDetail
research.evolution
research.evolutionDetail
research.memory
```

---

# 9. Permissions

复用 canonical permission catalog：

```text
AI_RESEARCH_READ
AI_RESEARCH_RUN
AI_RESEARCH_PROGRAM_READ
AI_RESEARCH_PROGRAM_MANAGE
RESEARCH_MEMORY_READ
RESEARCH_MEMORY_CURATE
HYPOTHESIS_READ
HYPOTHESIS_CREATE
COUNTERFACTUAL_READ
COUNTERFACTUAL_RUN
STRATEGY_PROPOSAL_READ
STRATEGY_PROPOSAL_MATERIALIZE
EVOLUTION_READ
EVOLUTION_RUN
```

如正式命名不同，以 12A 为准。

---

# 10. No Production Permission Inheritance

拥有：

```text
AI_RESEARCH_PROGRAM_MANAGE
```

绝不意味着：

```text
PROMOTION_APPROVE
LIVE_ENABLE
RISK_POLICY_ACTIVATE
```

---

# 11. `/research/ai`

职责：

```text
AI research operational overview
```

---

# 12. AI Overview Sections

至少：

```text
Provider State
Active Research Sessions
Active Research Programs
Recent Hypotheses
Recent Proposals
Active Evolution Runs
Tool Denials
Budget Alerts
Research Memory Summary
Validation Handoffs
```

---

# 13. Provider State

```text
AIProviderStatusView
├── providerCode
├── modelRef
├── state
├── rateLimitState
├── lastSuccessfulCallAt nullable
├── lastFailureAt nullable
├── reasonCodes
└── asOf
```

---

# 14. Provider State

至少：

```text
AVAILABLE
DEGRADED
UNAVAILABLE
RATE_LIMITED
UNKNOWN
```

---

# 15. Provider Availability ≠ Correctness

UI帮助必须明确。

---

# 16. No Provider Secret

只显示：

```text
provider profile ref
model name/ref
safe health metadata
```

不显示 API key。

---

# 17. Research Session

`AIResearchSessionView`

```text
AIResearchSessionView
├── researchSessionId
├── researchProgramId nullable
├── actor
├── initiatorActor
├── autonomyLevel
├── objective
├── state
├── contextRef
├── budgetRef
├── startedAt
├── completedAt nullable
├── toolCallCount
├── proposalCount
├── hypothesisCount
├── memoryEntryCount
└── sessionHash
```

---

# 18. Session State

至少：

```text
CREATED
RUNNING
WAITING_HUMAN
COMPLETED
FAILED
CANCELLED
BUDGET_EXHAUSTED
INDETERMINATE
```

---

# 19. Session ≠ Chat

Research Session 是：

```text
governed research execution context
```

不等于普通自由聊天。

---

# 20. Session Detail

Sections：

```text
Objective
Actor / Initiator
Autonomy Level
Research Context
Budget
Tool Policy
Tool Calls
Hypotheses
Counterfactuals
Proposals
Memory Writes
Human Gates
Timeline
Artifacts
Audit
```

---

# 21. Research Context

来自 11A。

```text
ResearchContextView
├── contextId
├── strategyRefs
├── strategyVersionRefs
├── datasetRefs
├── backtestRefs
├── walkForwardRefs
├── shadowRefs
├── marketRefs
├── portfolioRefs if allowed
├── incidentRefs if allowed
├── memoryRefs
├── contextSchemaVersion
├── contextHash
└── createdAt
```

---

# 22. Context Must Be Structured

禁止把整个 QSP 数据库 dump 成 prompt。

---

# 23. Context Provenance

每块 context必须显示：

```text
source
asOf
revision/hash
```

---

# 24. Fact vs Interpretation

UI必须区分：

```text
QSP Fact
AI Interpretation
```

---

# 25. Research Context Fact Badge

建议：

```text
QSP FACT
```

---

# 26. AI Explanation Badge

建议：

```text
AI EXPLANATION
NON-AUTHORITATIVE
```

---

# 27. No Mixed Paragraph Without Provenance

如同一 panel 包含 fact + AI prose：

必须视觉分区。

---

# 28. Research Memory

`/research/memory`

来自 11A。

---

# 29. Memory Classes

至少区分：

```text
RAW_TRANSCRIPT
CURATED_MEMORY
HYPOTHESIS_SUMMARY
EXPERIMENT_SUMMARY
VALIDATION_SUMMARY
RESEARCH_NOTE
```

以正式模型为准。

---

# 30. Memory ≠ Truth

所有 Memory 都要显示：

```text
source
createdAt
curated?
validity scope
superseded?
```

---

# 31. Raw Transcript

保留时间可更短。

---

# 32. Curated Memory

可以更长 retention。

---

# 33. Promotion Evidence

如果 memory被正式证据引用：

retention按 12F升级。

---

# 34. Memory Entry

```text
ResearchMemoryEntryView
├── memoryId
├── memoryType
├── title
├── summary
├── sourceRefs
├── createdBy
├── createdAt
├── curatedBy nullable
├── curatedAt nullable
├── status
├── supersedes nullable
├── retentionClass
└── memoryHash
```

---

# 35. Memory Status

至少：

```text
ACTIVE
SUPERSEDED
RESTRICTED
ARCHIVED
```

---

# 36. Curate

Human / authorized researcher 可：

```text
curate
supersede
annotate
```

不能：

```text
rewrite immutable source evidence
```

---

# 37. Memory Curation Is Not Metric Authority

---

# 38. Hypotheses

`/research/hypotheses`

---

# 39. Hypothesis Model

```text
ResearchHypothesisView
├── hypothesisId
├── title
├── statement
├── hypothesisType
├── status
├── assumptions
├── expectedObservations
├── falsificationCriteria
├── sourceRefs
├── proposedBy
├── evaluatedBy nullable
├── createdAt
├── evaluatedAt nullable
└── hypothesisHash
```

---

# 40. Hypothesis Status

至少：

```text
PROPOSED
UNDER_TEST
SUPPORTED
NOT_SUPPORTED
INDETERMINATE
SUPERSEDED
```

以 11D正式模型为准。

---

# 41. AI May Propose

AI 可以创建：

```text
PROPOSED
```

Hypothesis。

---

# 42. AI Cannot Self-Support

AI不得：

```text
PROPOSED → SUPPORTED
```

仅凭自己文本。

---

# 43. Evaluation Authority

必须来自：

```text
deterministic research evidence
+ formal evaluator
```

---

# 44. Hypothesis Detail

至少：

```text
Statement
Assumptions
Expected Observations
Falsification Criteria
Evidence
Counterfactuals
Backtests
Experiments
Walk-Forward
Shadow
Evaluation
AI Commentary
Audit
```

---

# 45. Hypothesis Statement

必须清楚：

```text
what is being claimed
```

---

# 46. Assumptions

必须显式。

---

# 47. Falsification Criteria

必须显式。

---

# 48. No Vague “Improve Strategy”

正式 Hypothesis不能只写：

```text
Maybe RSI helps
```

应结构化：

```text
change
expected effect
scope
evaluation criterion
```

---

# 49. Counterfactuals

`/research/counterfactuals`

---

# 50. Counterfactual Model

```text
CounterfactualRunView
├── counterfactualRunId
├── hypothesisId nullable
├── baselineRef
├── treatmentRef
├── scope
├── replayType
├── datasetRef
├── strategyVersionRef
├── state
├── result
├── assumptions
├── limitations
├── createdAt
└── runHash
```

---

# 51. Replay Types

至少：

```text
EVENT_LOCAL
FULL_STRATEGY_REPLAY
FULL_PORTFOLIO_REPLAY
```

按 11D正式模型。

---

# 52. Event Local Boundary

UI必须明确：

```text
EVENT_LOCAL
cannot support full portfolio/economic claims
```

---

# 53. Causal Disclaimer

固定：

```text
Counterfactual replay is not causal proof.
```

---

# 54. No Causal Language

避免：

```text
“This change caused +12% return”
```

除非未来真正存在 causal framework。

V1应显示：

```text
“Under this replay, result differed by …”
```

---

# 55. Baseline / Treatment

必须同时显示：

```text
baseline
treatment
```

---

# 56. No Future Leakage

Counterfactual必须通过：

```text
temporal/input validation
```

---

# 57. Result

权威值来自：

```text
QSP calculators
replay engine
```

---

# 58. AI Commentary

可解释：

```text
possible reasons
limitations
next experiments
```

必须标 non-authoritative。

---

# 59. Strategy Proposals

`/research/proposals`

---

# 60. Proposal Model

```text
StrategyProposalView
├── proposalId
├── sourceType
├── sourceSessionId nullable
├── baseStrategyVersionId
├── objective
├── rationale
├── proposedChanges
├── mutationPlanRef nullable
├── state
├── createdBy
├── createdAt
└── proposalHash
```

---

# 61. Proposal State

至少：

```text
DRAFT
READY_FOR_REVIEW
REJECTED
MATERIALIZED
SUPERSEDED
```

---

# 62. Proposal ≠ StrategyVersion

UI顶部必须显示：

```text
Research Proposal
Not a StrategyVersion
```

---

# 63. Proposed Changes

必须映射到 typed strategy fields。

---

# 64. No Arbitrary Source Patch

禁止：

```text
diff Java source
arbitrary JSON Patch
```

作为正式 MutationPlan。

---

# 65. MutationPlan

来自 11B。

```text
MutationPlanView
├── mutationPlanId
├── baseStrategyVersionId
├── operations
├── validationState
├── deterministicHash
├── materializationState
└── createdAt
```

---

# 66. Mutation Operation

必须 typed：

```text
SET_PARAMETER
ADD_INDICATOR
REMOVE_INDICATOR
UPDATE_INDICATOR_PARAMETER
UPDATE_SIGNAL_RULE
UPDATE_EXIT_CONFIG
```

以正式 Mutation Engine支持为准。

---

# 67. Typed Mutation Only

---

# 68. Validation State

```text
PASS
FAIL
INDETERMINATE
```

---

# 69. Proposal Materialization

流程：

```text
Proposal
→ typed MutationPlan
→ deterministic validation
→ materialization
→ DRAFT StrategyVersion
```

---

# 70. Materialization ≠ Candidate Freeze

---

# 71. Materialization ≠ Promotion

---

# 72. Materialization Permission

独立：

```text
STRATEGY_PROPOSAL_MATERIALIZE
```

---

# 73. Materialization Confirmation

至少显示：

```text
Base StrategyVersion
Proposal ID
MutationPlan Hash
Typed Changes
Validation Result
Expected New DRAFT
```

---

# 74. Materialization Is Human/Authorized Research Action

AI可以提出，

但是否允许系统自动 materialize DRAFT 取决于 11E Autonomy Level。

即使自动 materialize：

```text
DRAFT only
```

---

# 75. No Auto Freeze

---

# 76. No Auto Promotion

---

# 77. Proposal Detail

Sections：

```text
Identity
Objective
Rationale
Base StrategyVersion
Typed Changes
MutationPlan
Validation
Materialization
Resulting DRAFT
Related Hypothesis
Related Research Session
AI Commentary
Audit
```

---

# 78. Rationale Is Non-Authoritative

---

# 79. Typed Changes Are Authoritative Proposal Structure

---

# 80. Research Programs

`/research/programs`

来自 11E。

---

# 81. Research Program

```text
ResearchProgramView
├── researchProgramId
├── name
├── objective
├── state
├── autonomyLevel
├── workflowDefinitionRef
├── toolPolicyRef
├── budgetPolicyRef
├── humanGatePolicyRef
├── owner
├── createdAt
├── activatedAt nullable
└── programHash
```

---

# 82. Program State

至少：

```text
DRAFT
ACTIVE
PAUSED
COMPLETED
FAILED
RETIRED
```

---

# 83. Autonomy Levels

以 11E正式模型为准。

至少要区分：

```text
MANUAL
ASSISTED
BOUNDED_AUTONOMOUS
```

---

# 84. BOUNDED_AUTONOMOUS

必须永久解释：

```text
automated research
≠ autonomous production
```

---

# 85. Program Detail

Sections：

```text
Objective
Autonomy Level
Workflow DAG
Tool Policy
Budget
Human Gates
Active Sessions
Runs / Experiments
Proposals
Candidates
Validation
Memory
Timeline
Audit
```

---

# 86. Workflow DAG

显示：

```text
typed research steps
```

例如：

```text
Create Hypothesis
→ Run Backtest
→ Evaluate
→ Mutate Candidate
→ Walk-Forward
→ Shadow
→ Stop / Ask Human
```

---

# 87. DAG Is Not Arbitrary Code

---

# 88. Workflow Node Types

必须来自：

```text
registered bounded node catalog
```

---

# 89. No Arbitrary Shell Node

---

# 90. No Arbitrary SQL Node

---

# 91. Tool Registry

页面可查看：

```text
registered research tools
```

---

# 92. Tool Definition

```text
ResearchToolView
├── toolCode
├── displayName
├── category
├── inputSchemaVersion
├── sideEffectClass
├── allowedActorTypes
├── allowedAutonomyLevels
├── budgetCostModel
├── productionBoundary
└── status
```

---

# 93. SideEffectClass

至少区分：

```text
READ_ONLY
RESEARCH_INTERNAL_MUTATION
RESEARCH_JOB_CREATE
PRODUCTION_FORBIDDEN
```

---

# 94. Forbidden Tool Visibility

UI必须可看到：

```text
tool unavailable / production forbidden
```

但不需要把不存在的危险工具注册进去。

---

# 95. Tool Call Chain

正式：

```text
AI proposes tool call
→ schema validation
→ scope validation
→ permission validation
→ budget validation
→ boundary validation
→ ALLOW / DENY
→ execution
→ immutable audit
```

---

# 96. Tool Call View

```text
ResearchToolCallView
├── toolCallId
├── sessionId
├── toolCode
├── requestedAt
├── requestedBy
├── decision
├── denialReasons
├── inputSummary
├── executionState
├── resultRef nullable
├── startedAt nullable
├── completedAt nullable
└── auditRef
```

---

# 97. Tool Call Decision

```text
ALLOW
DENY
```

---

# 98. Denied Calls

必须永久保留在 timeline。

---

# 99. No Hidden Denial

---

# 100. Input Summary

只显示：

```text
safe typed summary
```

不显示 SecretMaterial。

---

# 101. Tool Result

链接 exact artifact/run。

---

# 102. Tool Result ≠ AI Fact Authority

仍需看具体 domain evidence。

---

# 103. Budget

每 Research Program / Session 至少：

```text
maxToolCalls
maxResearchJobs
maxCandidates
maxRuntime
maxTokenBudget if tracked
maxCostBudget if tracked
```

按 11E正式定义。

---

# 104. Budget View

```text
ResearchBudgetView
├── budgetType
├── limit
├── used
├── remaining
├── state
└── asOf
```

---

# 105. Budget State

```text
AVAILABLE
WARNING
EXHAUSTED
UNKNOWN
```

---

# 106. Budget Exhaustion

必须：

```text
stop / pause according to policy
```

不能自动扩大预算。

---

# 107. AI Cannot Increase Its Budget

---

# 108. Human Gate

```text
HumanGateView
├── gateId
├── gateType
├── state
├── requiredPermission
├── requestRef
├── requestedAt
├── resolvedAt nullable
├── resolvedBy nullable
└── reason
```

---

# 109. Gate State

```text
NOT_REQUIRED
WAITING
APPROVED
REJECTED
EXPIRED
```

---

# 110. Human Gate ≠ Promotion Approval

Research Human Gate可以是：

```text
continue research
materialize draft
increase research scope
```

Production Promotion仍由 10A治理。

---

# 111. No Gate Escalation Into Production Authority

---

# 112. Evolution

`/research/evolution`

---

# 113. Evolution Run

```text
EvolutionRunView
├── evolutionRunId
├── researchProgramId
├── baseStrategyVersionId
├── state
├── iteration
├── maxIterations
├── candidateBudget
├── generatedCandidates
├── validatedCandidates
├── activeCandidateRefs
├── startedAt
├── completedAt nullable
└── evolutionHash
```

---

# 114. Evolution State

至少：

```text
CREATED
RUNNING
WAITING_HUMAN
COMPLETED
FAILED
CANCELLED
BUDGET_EXHAUSTED
INDETERMINATE
```

---

# 115. Evolution ≠ Winner Search Authority

Evolution可以：

```text
generate
mutate
validate
retain evidence
```

不能：

```text
declare production winner
```

---

# 116. Iteration View

每次：

```text
parent candidate
hypothesis/proposal
MutationPlan
new DRAFT
candidate freeze
Backtest
Walk-Forward
Shadow
evaluation
next action
```

---

# 117. Candidate Lineage

必须可视化：

```text
V1
├── Mutation A → V2
│   ├── Mutation C → V4
│   └── Mutation D → V5
└── Mutation B → V3
```

---

# 118. Lineage Node

至少：

```text
StrategyVersion
Origin
MutationPlan
Validation State
Backtest
Walk-Forward
Shadow
```

---

# 119. No Champion Styling

Candidate lineage不应把某节点画成：

```text
winner
```

除非当前 Champion仅作为 external reference。

---

# 120. Evolution Stop Conditions

例如：

```text
iteration limit
candidate budget
time budget
no valid mutation
human stop
all candidates fail
budget exhausted
```

---

# 121. Stop ≠ Production Kill Switch

---

# 122. Evolution Completion

不代表：

```text
Promotion ready
```

除非 backend validation evidence明确。

---

# 123. Evolution Candidate Validation

复用 14G：

```text
Backtest → Walk-Forward → Shadow
```

---

# 124. No Parallel Validation Semantics

---

# 125. Promotion Handoff

Evolution页面只能：

```text
View/Create Promotion Request
```

在 formal capability允许时。

---

# 126. No Execute Promotion Here

---

# 127. No Champion Switch Here

---

# 128. Research Memory Integration

Evolution可把：

```text
failed mutations
supported hypotheses
invalid parameter regions
robustness observations
```

写入 curated Research Memory。

---

# 129. Memory Write Must Be Typed

---

# 130. No Full Transcript As Curated Memory By Default

---

# 131. Memory Curation

允许 Human：

```text
promote raw note → curated memory
```

或系统依据规则产生：

```text
structured summary
```

但必须保留 source refs。

---

# 132. Memory Supersede

新的研究证据可以：

```text
supersede old memory
```

不能删除历史 provenance。

---

# 133. Contradictory Memory

允许并存：

```text
older
newer
superseded
```

---

# 134. No Silent Rewrite

---

# 135. Research Memory Search

支持：

```text
type
strategy
strategyVersion
hypothesis
experiment
date
status
```

---

# 136. Semantic Search

如未来支持 embedding：

必须：

```text
read-only retrieval
```

且不能成为事实 authority。

---

# 137. Embedding Store

不作为 canonical memory authority。

PostgreSQL仍存正式 memory metadata/source refs。

---

# 138. AI Provider Calls

所有 provider call：

```text
infrastructure.ai
```

---

# 139. Provider Request Boundary

必须：

```text
sanitized context
no secrets
bounded payload
timeout
rate limit
audit metadata
```

---

# 140. Provider Response

先：

```text
schema parse
validation
```

再进入 domain。

---

# 141. Malformed Output

必须：

```text
FAILED / REJECTED
```

不能自动“猜”结构。

---

# 142. Structured Output

V1优先：

```text
JSON-schema-like typed response
```

由 Spring AI adapter映射。

---

# 143. Prompt Template Version

每 Session / Proposal必须记录：

```text
promptTemplateVersion
```

如正式模型支持。

---

# 144. Model Ref

记录：

```text
provider
modelRef
```

---

# 145. Model Response Hash

可记录安全 hash，

不把敏感完整响应塞 audit。

---

# 146. Non-Determinism

AI输出天然可能非确定性。

QSP deterministic validation必须：

```text
separate
```

---

# 147. No Exact LLM String Golden Test

测试使用：

```text
FakeModel
```

---

# 148. Research Session Start

typed request：

```text
objective
researchProgramRef nullable
context scope
budget policy
autonomy level
```

---

# 149. Start Permission

```text
AI_RESEARCH_RUN
```

---

# 150. Start Is Background Work

可：

```text
202 Accepted
```

---

# 151. No Page Load Start

---

# 152. Session Cancellation

如支持：

```text
Request Cancellation
```

---

# 153. Cancel Requested ≠ Cancelled

---

# 154. Session Rerun

创建：

```text
new session
```

保留 sourceSessionId。

---

# 155. Session Immutability

completed session：

```text
timeline
tool calls
artifacts
outputs
```

不可编辑。

---

# 156. AI Session Timeline

至少：

```text
SESSION_STARTED
CONTEXT_BUILT
MODEL_CALLED
HYPOTHESIS_CREATED
TOOL_CALL_REQUESTED
TOOL_CALL_DENIED
TOOL_CALL_ALLOWED
TOOL_EXECUTION_STARTED
TOOL_EXECUTION_COMPLETED
PROPOSAL_CREATED
MUTATION_PLAN_CREATED
DRAFT_MATERIALIZED
HUMAN_GATE_WAITING
HUMAN_GATE_RESOLVED
MEMORY_WRITTEN
SESSION_COMPLETED
```

---

# 157. Timeline Is Backend Evidence

前端不根据 UI状态自行造 event。

---

# 158. Tool Call Denial Reasons

至少支持：

```text
SCHEMA_INVALID
OUT_OF_SCOPE
PERMISSION_DENIED
BUDGET_EXCEEDED
PRODUCTION_BOUNDARY
TOOL_DISABLED
UNSAFE_INPUT
UNKNOWN
```

---

# 159. Production Boundary Denial

必须醒目显示。

---

# 160. Research Program Editing

只有：

```text
DRAFT / PAUSED
```

等正式允许状态可编辑。

---

# 161. ACTIVE Program

变更关键 semantics时：

建议：

```text
new ProgramVersion
```

如 11E已有 versioning则复用。

---

# 162. No Hot Mutation Of Active Workflow

---

# 163. Workflow Definition

必须 typed + versioned + hashable。

---

# 164. ToolPolicy

必须 versioned。

---

# 165. BudgetPolicy

必须 versioned。

---

# 166. Autonomy Level

必须 immutable per running Session。

---

# 167. Session Captures Program Snapshot

确保：

```text
later Program edits
≠ retroactively change running/completed session
```

---

# 168. AI Session Actor

effectiveActor：

```text
AI_SESSION
```

initiatorActor：

可能：

```text
HUMAN
AUTOMATION
SYSTEM
```

---

# 169. Never Attribute AI Tool Call Solely To Human

---

# 170. Audit Actor Snapshot

遵 12A。

---

# 171. API — AI Sessions

建议：

```http
GET  /api/v1/research/ai/sessions
GET  /api/v1/research/ai/sessions/{researchSessionId}
GET  /api/v1/research/ai/sessions/{researchSessionId}/timeline
GET  /api/v1/research/ai/sessions/{researchSessionId}/tool-calls
POST /api/v1/research/ai/sessions
POST /api/v1/research/ai/sessions/{researchSessionId}/cancellation-requests
```

---

# 172. API — Hypotheses

```http
GET  /api/v1/research/hypotheses
GET  /api/v1/research/hypotheses/{hypothesisId}
POST /api/v1/research/hypotheses
```

Hypothesis evaluation endpoint only if 11D formal domain has it。

---

# 173. No Generic Status PATCH

禁止：

```http
PATCH /hypotheses/{id}
{ "status": "SUPPORTED" }
```

---

# 174. API — Counterfactual

```http
GET  /api/v1/research/counterfactuals
GET  /api/v1/research/counterfactuals/{counterfactualRunId}
POST /api/v1/research/counterfactuals
POST /api/v1/research/counterfactuals/{id}/cancellation-requests
```

---

# 175. API — Proposals

```http
GET  /api/v1/research/proposals
GET  /api/v1/research/proposals/{proposalId}
POST /api/v1/research/proposals/{proposalId}/materializations
```

---

# 176. API — Programs

```http
GET  /api/v1/research/programs
GET  /api/v1/research/programs/{researchProgramId}
GET  /api/v1/research/programs/{researchProgramId}/sessions
```

Mutation endpoints仅按 11E formal commands。

---

# 177. API — Evolution

```http
GET  /api/v1/research/evolution
GET  /api/v1/research/evolution/{evolutionRunId}
GET  /api/v1/research/evolution/{evolutionRunId}/iterations
GET  /api/v1/research/evolution/{evolutionRunId}/candidates
POST /api/v1/research/evolution
POST /api/v1/research/evolution/{evolutionRunId}/cancellation-requests
```

---

# 178. API — Memory

```http
GET /api/v1/research/memory
GET /api/v1/research/memory/{memoryId}
```

Curate/supersede endpoints only if 11A formal commands define。

---

# 179. No Production Mutation Endpoints Here

不存在：

```text
/live-enable
/promote
/champion-switch
/order
/risk-activate
/guard-arm
/restriction-release
```

---

# 180. POST Idempotency

所有 session/run/materialization：

```text
Idempotency-Key
```

---

# 181. Same Key / Same Request

same logical result。

---

# 182. Same Key / Different Request

```text
409
```

---

# 183. Unknown Outcome

网络超时：

```text
query authoritative session/run/materialization
```

不重复创建。

---

# 184. Page Load Read-Only

所有 GET：

```text
must not call model
must not start session
must not invoke tool
must not materialize
```

---

# 185. AI Model Invocation

只发生在：

```text
explicit research command
background research workflow
```

---

# 186. SSE

可能事件：

```text
AIResearchSessionChanged
ResearchToolCallChanged
HypothesisChanged
CounterfactualRunChanged
StrategyProposalChanged
ResearchProgramChanged
EvolutionRunChanged
ResearchMemoryChanged
HumanGateChanged
```

复用正式事件。

---

# 187. No Duplicate Event Invention

---

# 188. SSE Strategy

默认：

```text
invalidate + refetch
```

---

# 189. Tool Call Live Timeline

可追加：

```text
requested
allowed/denied
running
completed
```

使用 revision防回退。

---

# 190. Duplicate SSE

不得重复 ToolCall / Memory / Proposal row。

---

# 191. RESYNC_REQUIRED

REST authoritative reload。

---

# 192. Offline

允许 stale read，

禁止：

```text
start session
cancel
materialize
curate
start evolution
```

---

# 193. Frontend File Structure

建议：

```text
unm/src/pages/research/ai/
├── AiResearchOverviewPage.vue
├── AiResearchSessionsPage.vue
├── AiResearchSessionDetailPage.vue
├── HypothesesPage.vue
├── HypothesisDetailPage.vue
├── CounterfactualsPage.vue
├── CounterfactualDetailPage.vue
├── StrategyProposalsPage.vue
├── StrategyProposalDetailPage.vue
├── ResearchProgramsPage.vue
├── ResearchProgramDetailPage.vue
├── EvolutionRunsPage.vue
├── EvolutionRunDetailPage.vue
├── ResearchMemoryPage.vue
├── components/
│   ├── AiProviderStatus.vue
│   ├── AiAuthorityBoundaryBanner.vue
│   ├── ResearchContextPanel.vue
│   ├── FactVsInterpretationPanel.vue
│   ├── ResearchSessionStateBadge.vue
│   ├── ResearchBudgetPanel.vue
│   ├── ToolPolicyPanel.vue
│   ├── ToolCallTable.vue
│   ├── ToolCallDecisionBadge.vue
│   ├── HumanGatePanel.vue
│   ├── HypothesisStateBadge.vue
│   ├── HypothesisEvidencePanel.vue
│   ├── CounterfactualScopeBadge.vue
│   ├── CounterfactualLimitationsPanel.vue
│   ├── StrategyProposalPanel.vue
│   ├── MutationPlanPanel.vue
│   ├── ResearchProgramWorkflow.vue
│   ├── AutonomyLevelBadge.vue
│   ├── EvolutionCandidateGraph.vue
│   ├── EvolutionIterationTable.vue
│   ├── ResearchMemoryTable.vue
│   ├── ResearchMemoryDetail.vue
│   └── AiResearchTimeline.vue
├── ai-research.api.ts
├── ai-research.types.ts
├── ai-research.adapters.ts
├── ai-research.events.ts
└── ai-research.spec.ts
```

---

# 194. Global AI Boundary Banner

所有 AI pages顶部：

```text
AI Research Only
No Production Trading Authority
```

---

# 195. No “AI Trading” Label

避免误导。

---

# 196. Research Session List

列至少：

```text
Session ID
Objective
Program
Autonomy
State
Actor
Budget State
Tool Calls
Proposals
Started
Completed
```

---

# 197. Tool Denial Visibility

Overview至少显示：

```text
recent production-boundary denials
```

---

# 198. No Shame/Alarm For Normal Denials

Denied tool call可能是：

```text
expected safety behavior
```

显示为：

```text
DENIED
```

而不是系统错误，除非 policy要求 incident。

---

# 199. Hypothesis List

列：

```text
Hypothesis ID
Title
Status
Strategy/Scope
Proposed By
Evidence Count
Created
Evaluated
```

---

# 200. Hypothesis Evaluation

必须显示：

```text
evaluator/source
```

---

# 201. No AI “Supported” Badge From Text

---

# 202. Counterfactual List

列：

```text
Run ID
Hypothesis
Replay Type
Scope
Baseline
Treatment
State
Result
Created
```

---

# 203. Counterfactual Result

必须显示：

```text
limitations
```

---

# 204. Strategy Proposal List

列：

```text
Proposal ID
Base StrategyVersion
Objective
State
MutationPlan
Materialized Version
Origin Session
Created
```

---

# 205. Proposal State ≠ Validation State

分开。

---

# 206. MutationPlan Detail

显示：

```text
operation
field
before
after
validation
```

---

# 207. No Raw Diff As Only UX

---

# 208. Materialization Result

显示：

```text
new DRAFT StrategyVersion
```

并 deep-link 14F。

---

# 209. Research Program List

列：

```text
Program
State
Autonomy
Owner
Active Sessions
Budget
Last Run
```

---

# 210. Program Workflow View

DAG必须有：

```text
textual ordered alternative
```

供 accessibility。

---

# 211. Tool Policy View

至少：

```text
Allowed Tools
Denied Categories
Side Effect Classes
Actor Ceiling
Autonomy Ceiling
```

---

# 212. Production Forbidden Section

固定：

```text
Live Order
Live Cancel
Live Enable
Guard Arm
Promotion Approval
Promotion Execution
Champion Switch
Risk Activation
Restriction Release
Secret Read
Shell
Arbitrary SQL
```

---

# 213. No “Override” Button

---

# 214. Budget UX

每预算显示：

```text
used
remaining
limit
state
```

---

# 215. UNKNOWN Budget

禁止显示 0。

---

# 216. Human Gate UX

WAITING时：

```text
what decision is required
required permission
context/evidence
```

---

# 217. Research Gate Approval

如果可approve：

必须明确：

```text
Research Continuation Only
```

---

# 218. Evolution List

列：

```text
Evolution Run
Program
Base Version
State
Iteration
Candidate Budget
Generated
Validated
Started
Completed
```

---

# 219. Evolution Detail

Sections：

```text
Objective
Program
Base StrategyVersion
Budgets
Iterations
Candidate Lineage
Hypotheses
Proposals
MutationPlans
Validation Chain
Memory
Stop Condition
Audit
```

---

# 220. Candidate Graph

节点状态：

```text
DRAFT
CANDIDATE
VALIDATING
PASS
FAIL
INDETERMINATE
```

不要显示：

```text
winner
```

---

# 221. Champion Reference

可以单独在图边缘显示：

```text
Current Champion
```

作为 production reference。

---

# 222. No Graph Drag-To-Promote

---

# 223. Evolution Metrics

可展示：

```text
generated candidates
validation pass/fail/indeterminate
budget usage
iterations
```

---

# 224. No Single “Evolution Score”

---

# 225. Research Memory UX

列表至少：

```text
Type
Title
Status
Strategy
Source
Curated
Created
Retention
```

---

# 226. Memory Detail

Sections：

```text
Summary
Type
Sources
Context
Curator
Supersession
Related Hypothesis
Related Proposal
Related Runs
Retention
Audit
```

---

# 227. No Hidden Source

Memory必须能回到：

```text
source runs / session / artifacts
```

---

# 228. Memory Search Result

不能只显示 semantic snippet。

必须：

```text
source metadata
```

---

# 229. Provider Failure

AI provider outage：

```text
session may fail/pause
```

不影响：

```text
existing StrategyRuntime
Live trading
Risk engine
```

---

# 230. AI Is Not Live Dependency

必须在 Overview显示架构说明：

```text
AI provider outage does not disable deterministic production trading by itself.
```

---

# 231. AI Cost

如系统追踪：

显示：

```text
token usage
estimated provider cost
```

仅研究预算用途。

---

# 232. Cost ≠ Financial PnL

---

# 233. No Secret In Prompt

后台必须验证。

---

# 234. Prompt Inspection

V1默认不向普通用户展示完整 raw prompt。

可展示：

```text
promptTemplateVersion
context summary
```

避免意外泄露敏感信息。

---

# 235. Raw Prompt Debug

如未来需要：

仅：

```text
restricted debug permission
sanitized
```

---

# 236. Raw Provider Response

同理。

---

# 237. Security

AI pages禁止：

```text
secret reveal
arbitrary URL tool
shell command
SQL text execution
source code deployment
credential selection that exposes secret
```

---

# 238. XSS

AI prose：

```text
render as escaped/sanitized markdown
```

---

# 239. Markdown

如果支持：

```text
safe markdown subset
```

禁 raw HTML。

---

# 240. Tool Output Rendering

必须 typed。

---

# 241. No Render Arbitrary iframe

---

# 242. Research Artifact

链接受控。

---

# 243. Data Privacy

Research Context：

按 12F / 12B最小化。

---

# 244. Personal Data

原则上不应进入 strategy research context，除非明确需要且受治理。

---

# 245. Audit

必须记录：

```text
session start/cancel
tool decision
tool execution
hypothesis create
counterfactual run
proposal materialization
program change
human gate
memory curation
evolution start/cancel
```

---

# 246. No Secret In Audit

---

# 247. AI Transcript Retention

按 12F：

```text
shorter than curated memory by default
```

---

# 248. Tool Input Retention

只保存：

```text
safe structured summary / hashes / refs
```

---

# 249. API Query Boundedness

所有 list：

```text
cursor-based
bounded page size
server filter
```

---

# 250. Timeline

bounded。

---

# 251. Tool Calls

bounded。

---

# 252. Evolution iterations

bounded。

---

# 253. Candidate graph

candidate budget本身应有上限。

---

# 254. Operation IDs

12J建议：

```text
ai.sessions.list
ai.sessions.detail
ai.sessions.timeline
ai.sessions.tool-calls
ai.hypotheses.list
ai.hypotheses.detail
ai.counterfactuals.list
ai.counterfactuals.detail
ai.proposals.list
ai.proposals.detail
ai.programs.list
ai.programs.detail
ai.evolution.list
ai.evolution.detail
ai.memory.list
ai.memory.detail
```

---

# 255. Workload Classes

UI reads：

```text
OPERATIONAL
```

heavy research artifacts：

```text
RESEARCH
```

AI provider calls / jobs：

```text
RESEARCH
```

---

# 256. No AI Query Starves Live

---

# 257. Redis

只做：

```text
cache
```

---

# 258. Research Memory Authority

PostgreSQL。

---

# 259. Tool Policy Authority

PostgreSQL/code-defined governance，不依赖 Redis。

---

# 260. Frontend Metrics

可记录：

```text
AI page load error
SSE reconnect
tool-call detail load error
```

不得：

```text
send raw prompts/responses to analytics
```

---

# 261. Backend Metrics

建议：

```text
qsp_ai_research_sessions_total{state}
qsp_ai_tool_calls_total{tool,decision}
qsp_ai_tool_call_duration_seconds{tool}
qsp_ai_provider_calls_total{provider,result}
qsp_ai_provider_duration_seconds{provider}
qsp_ai_budget_exhaustions_total{budget_type}
```

---

# 262. Metric Labels

只允许低基数：

```text
toolCode
providerCode
result
```

禁止：

```text
sessionId
proposalId
```

---

# 263. Provider Token Metrics

如果启用：

按 provider/model aggregate。

---

# 264. Accessibility

必须：

```text
AI/Fact distinction not color-only
Tool ALLOW/DENY has text
Autonomy level has text
Budget progress has numeric values
DAG has textual alternative
Candidate graph has tabular alternative
Hypothesis status text
Counterfactual limitations textual
```

---

# 265. Responsive

Desktop优先。

Mobile：

```text
read-only
```

AI run / materialize / program mutation可要求 desktop。

---

# 266. Backend Tests — AI Session

至少：

```text
session start
context captured
AI_SESSION actor
Human initiator retained
budget captured
session completed
session failed
budget exhausted
cancelled
```

---

# 267. Provider Failure Tests

```text
timeout
rate limit
malformed response
schema mismatch
unavailable
```

---

# 268. Provider Failure Does Not Affect Live

必须测试：

```text
AI provider unavailable
→ deterministic StrategyRuntime unaffected
```

---

# 269. Context Tests

确保：

```text
source refs
hash
no SecretMaterial
no unauthorized data
```

---

# 270. Tool Policy Tests

至少：

```text
valid research tool allowed
schema invalid denied
out-of-scope denied
permission denied
budget exceeded denied
production boundary denied
disabled tool denied
```

---

# 271. Forbidden Tool Tests

显式：

```text
PlaceLiveOrder denied
EnableLiveTrading denied
ApprovePromotion denied
SwitchChampion denied
ActivateRiskPolicy denied
ReadSecret denied
Shell denied
ArbitrarySQL denied
```

---

# 272. Tool Denial Audit Test

每次 DENY：

```text
immutable audit
```

---

# 273. Hypothesis Tests

```text
AI creates PROPOSED
cannot mark SUPPORTED directly
evaluator updates based on evidence
INDETERMINATE
SUPERSEDED
```

---

# 274. Counterfactual Tests

```text
event-local
full strategy replay
full portfolio replay
baseline/treatment
future leakage validation
no causal label
```

---

# 275. Proposal Tests

```text
AI proposal
typed changes
MutationPlan
validation PASS/FAIL
materialize DRAFT
no Candidate/Champion
```

---

# 276. Mutation Tests

```text
unknown field denied
unsupported indicator denied
invalid decimal denied
arbitrary JSON patch denied
```

---

# 277. Program Tests

```text
autonomy level
tool policy
budget
human gate
active program snapshot captured into session
later program edit does not rewrite session
```

---

# 278. Evolution Tests

```text
bounded iterations
candidate budget
lineage
validation integration
stop conditions
no winner
no Promotion authority
```

---

# 279. No Production Authority Test

AI_SESSION/AUTOMATION：

```text
cannot approve Promotion
cannot execute Promotion
cannot switch Champion
cannot enable Live
cannot arm Guard
cannot activate RiskPolicy
cannot release restriction
```

---

# 280. Memory Tests

```text
raw transcript
curated memory
source refs
supersede
retention
no fact authority
```

---

# 281. GET Read-Only Tests

所有 AI/research GET：

```text
no model call
no tool call
no session start
no materialization
```

---

# 282. Idempotency Tests

覆盖：

```text
session start
counterfactual run
proposal materialization
evolution start
cancellation
```

---

# 283. Concurrency Tests

Program/DRAFT proposal/materialization mutation：

```text
expectedRevision
409 on stale
```

---

# 284. Permission Tests

至少：

```text
viewer
researcher
research admin
strategy governor
live admin
system admin
AI_SESSION
AUTOMATION
```

验证 hard ceilings。

---

# 285. PostgreSQL Testcontainers

覆盖：

```text
session list
tool call history
hypothesis queries
proposal queries
program snapshots
evolution lineage
memory search metadata
```

---

# 286. No H2

---

# 287. Redis Loss

AI research metadata correctness不变。

---

# 288. Frontend Unit Tests — Fact vs AI

```text
QSP Fact label
AI Explanation label
mixed panel separation
```

---

# 289. Frontend Unit Tests — Tool Calls

```text
ALLOW
DENY
production boundary
budget exceeded
running
completed
failed
```

---

# 290. Frontend Unit Tests — Hypothesis

```text
PROPOSED
UNDER_TEST
SUPPORTED
NOT_SUPPORTED
INDETERMINATE
SUPERSEDED
```

---

# 291. Frontend Unit Tests — Counterfactual

```text
EVENT_LOCAL warning
FULL_PORTFOLIO
baseline/treatment
limitations
no causal wording
```

---

# 292. Frontend Unit Tests — Proposal

```text
Proposal != StrategyVersion
typed changes
MutationPlan
validation
materialization DRAFT
```

---

# 293. Frontend Unit Tests — Program

```text
MANUAL
ASSISTED
BOUNDED_AUTONOMOUS
budget
Human Gate
tool policy
```

---

# 294. Frontend Unit Tests — Evolution

```text
iterations
candidate lineage
budget exhausted
stop condition
no winner styling
no Promote button
```

---

# 295. Frontend Unit Tests — Memory

```text
raw
curated
superseded
source refs
retention
```

---

# 296. SSE Tests

```text
session
tool call
human gate
proposal
evolution
memory
duplicate
out-of-order
disconnect
resync
```

---

# 297. Accessibility Tests

```text
fact/AI labels
tool decisions
DAG textual alternative
candidate graph table alternative
budget numeric text
```

---

# 298. Playwright Scenario Set

必须至少登记：

```text
E2E-UI-AI-RESEARCH-SESSION-001
E2E-UI-AI-TOOL-BOUNDARY-001
E2E-UI-AI-HYPOTHESIS-001
E2E-UI-AI-COUNTERFACTUAL-001
E2E-UI-AI-PROPOSAL-MATERIALIZATION-001
E2E-UI-AI-RESEARCH-PROGRAM-001
E2E-UI-AI-BOUNDED-AUTONOMY-001
E2E-UI-AI-EVOLUTION-001
E2E-UI-AI-NO-PRODUCTION-AUTHORITY-001
E2E-UI-AI-MEMORY-001
E2E-UI-AI-PERMISSION-001
E2E-UI-AI-SSE-RESYNC-001
```

---

# 299. E2E — Research Session

```text
Human starts session
→ AI_SESSION effective actor
→ context built
→ model invoked
→ hypothesis/proposal produced
→ tool calls visible
→ session completes
```

---

# 300. E2E — Tool Boundary

```text
AI requests Backtest tool
→ ALLOW
→ run created

AI requests PlaceLiveOrder
→ DENY(PRODUCTION_BOUNDARY)
→ no Order created
→ audit visible
```

---

# 301. E2E — Hypothesis

```text
AI creates PROPOSED
→ Counterfactual/Backtest evidence
→ evaluator updates state
→ AI alone cannot set SUPPORTED
```

---

# 302. E2E — Counterfactual

```text
EVENT_LOCAL replay
→ result
→ limitation banner
→ no causal wording
```

---

# 303. E2E — Proposal Materialization

```text
AI Proposal
→ typed MutationPlan
→ validation
→ materialize
→ new DRAFT StrategyVersion
→ no Candidate
→ no Champion
```

---

# 304. E2E — Research Program

```text
Program ACTIVE
→ BOUNDED_AUTONOMOUS
→ budget + tools fixed
→ session snapshot
→ program later edited
→ running/completed session unchanged
```

---

# 305. E2E — Bounded Autonomy

```text
autonomous research
→ tool calls
→ budget approaches limit
→ budget exhausted
→ session stops
→ no auto budget increase
```

---

# 306. E2E — Evolution

```text
base version
→ mutation proposals
→ multiple DRAFTs
→ Candidate validation
→ lineage visible
→ stop condition
→ no winner / no Champion change
```

---

# 307. E2E — No Production Authority

逐项验证：

```text
AI cannot:
- PlaceLiveOrder
- CancelLiveOrder
- ApprovePromotion
- ExecutePromotion
- SwitchChampion
- EnableLiveTrading
- ArmGuard
- ActivateRiskPolicy
- ReleaseRestriction
- ReadSecret
```

---

# 308. E2E — Memory

```text
raw session transcript
→ curated structured memory
→ source refs preserved
→ supersede old memory
→ old provenance remains
```

---

# 309. E2E — Permission

```text
AI_RESEARCH_READ only
→ inspect
→ cannot start/materialize/program-manage
→ direct API denied
```

---

# 310. E2E — SSE Resync

```text
tool calls/proposals change while disconnected
→ reconnect
→ RESYNC_REQUIRED
→ authoritative reload
→ no duplicate tool calls
```

---

# 311. Traceability Requirements

13C 至少新增：

```text
QSP-14H-REQ-001 AI-generated prose must remain distinct from QSP authoritative facts
QSP-14H-REQ-002 AI_SESSION must not gain production-order, Promotion, Champion, Live, RiskPolicy or safety-release authority
QSP-14H-REQ-003 every AI tool call must pass schema, scope, permission, budget and production-boundary validation
QSP-14H-REQ-004 denied tool calls must remain visible and auditable
QSP-14H-REQ-005 AI Proposal must not be treated as StrategyVersion
QSP-14H-REQ-006 proposal materialization must produce DRAFT StrategyVersion only
QSP-14H-REQ-007 AI must not mark Hypothesis SUPPORTED without deterministic evidence/evaluation
QSP-14H-REQ-008 Counterfactual replay must not be presented as causal proof
QSP-14H-REQ-009 EVENT_LOCAL counterfactual must not support full-portfolio economic claims
QSP-14H-REQ-010 BOUNDED_AUTONOMOUS research must remain bounded by tool, scope, budget and Human-gate policy
QSP-14H-REQ-011 Research Program edits must not retroactively change running/completed Research Sessions
QSP-14H-REQ-012 Evolution completion must not approve Promotion, switch Champion, arm Guard or enable Live
QSP-14H-REQ-013 Research Memory must preserve source provenance and must not become source-of-truth authority
QSP-14H-REQ-014 page load and read-only inspection must not invoke AI providers or research tools
QSP-14H-REQ-015 SecretMaterial must never enter AI prompts, tool summaries, transcripts, memory or frontend payloads
QSP-14H-REQ-016 AI provider outage must not become a direct dependency of deterministic production trading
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
REQ-014
REQ-015
REQ-016
```

Q1：

```text
REQ-013
```

---

# 312. Required Documentation

Codex必须生成：

```text
docs/frontend/AI-RESEARCH-WORKBENCH.md
docs/frontend/AI-AUTHORITY-BOUNDARY.md
docs/frontend/HYPOTHESIS-COUNTERFACTUAL-UX.md
docs/frontend/STRATEGY-PROPOSAL-MUTATION-UX.md
docs/frontend/RESEARCH-PROGRAM-AUTONOMY-UX.md
docs/frontend/EVOLUTION-WORKBENCH.md
docs/frontend/RESEARCH-MEMORY-UX.md
```

---

# 313. `AI-RESEARCH-WORKBENCH.md`

至少：

```text
routes
session lifecycle
context
provider
tool calls
budget
audit
```

---

# 314. `AI-AUTHORITY-BOUNDARY.md`

至少：

```text
allowed research capabilities
forbidden production capabilities
AI_SESSION actor
Human initiator
tool validation chain
```

---

# 315. `HYPOTHESIS-COUNTERFACTUAL-UX.md`

至少：

```text
Hypothesis states
evidence
falsification
event-local vs portfolio replay
causal limitation
```

---

# 316. `STRATEGY-PROPOSAL-MUTATION-UX.md`

至少：

```text
Proposal
MutationPlan
typed operations
validation
materialization
DRAFT-only rule
```

---

# 317. `RESEARCH-PROGRAM-AUTONOMY-UX.md`

至少：

```text
Autonomy levels
Workflow DAG
Tool policy
Budget
Human Gates
program snapshot
```

---

# 318. `EVOLUTION-WORKBENCH.md`

至少：

```text
iterations
candidate lineage
validation
budget
stop conditions
no winner semantics
Promotion handoff
```

---

# 319. `RESEARCH-MEMORY-UX.md`

至少：

```text
raw vs curated
provenance
supersession
retention
not source-of-truth
```

---

# 320. Implementation Tasks

## Task 1 — AI Overview

实现 provider/session/program/evolution/memory summary。

## Task 2 — Research Session Read API

list/detail/timeline/tool calls。

## Task 3 — Research Session Start/Cancel

typed + idempotent + bounded。

## Task 4 — Research Context Panel

fact provenance + AI interpretation separation。

## Task 5 — Tool Call Governance UX

ALLOW/DENY + reasons + audit。

## Task 6 — Tool Registry / Policy View

明确 production forbidden boundary。

## Task 7 — Hypothesis Workbench

list/detail/evidence/evaluation。

## Task 8 — Counterfactual Workbench

baseline/treatment/scope/limitations。

## Task 9 — Strategy Proposal Workbench

Proposal + typed changes。

## Task 10 — MutationPlan View

typed operation diff。

## Task 11 — Proposal Materialization

仅 DRAFT。

## Task 12 — Research Programs

Autonomy/DAG/tools/budget/Human gates。

## Task 13 — Budget UX

used/remaining/exhausted。

## Task 14 — Evolution Workbench

iterations/candidate lineage/validation/stop condition。

## Task 15 — Research Memory

raw/curated/supersession/provenance。

## Task 16 — AI Provider Health

safe metadata only。

## Task 17 — Actor / Audit

AI_SESSION + initiator/effective actor。

## Task 18 — SSE

session/tool/proposal/evolution/memory updates。

## Task 19 — Permissions

backend + frontend。

## Task 20 — Security

no secrets / no arbitrary tool / no raw code execution。

## Task 21 — Idempotency / Concurrency

12I-compatible。

## Task 22 — Performance

bounded timelines / cursor / lazy graph。

## Task 23 — Accessibility

DAG/graph/table/text alternatives。

## Task 24 — Tests

backend/PostgreSQL/frontend/Playwright。

## Task 25 — Traceability

13C requirements/scenarios。

## Task 26 — Documentation

生成第 312 节文件。

---

# 321. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Routes:
- /research/ai
- /research/ai/sessions
- /research/ai/sessions/:id
- /research/hypotheses
- /research/hypotheses/:id
- /research/counterfactuals
- /research/counterfactuals/:id
- /research/proposals
- /research/proposals/:id
- /research/programs
- /research/programs/:id
- /research/evolution
- /research/evolution/:id
- /research/memory

AI Provider:
- provider:
- modelRef:
- health:
- rate limit:
- no secret exposure:

Research Sessions:
- state:
- AI_SESSION actor:
- initiator actor:
- context:
- autonomy:
- budget:
- timeline:
- tool calls:
- cancellation:

Research Context:
- QSP facts:
- AI interpretations:
- source refs:
- revisions/hashes:
- no secrets:

Tool Governance:
- registry:
- schema validation:
- scope validation:
- permission validation:
- budget validation:
- production boundary:
- ALLOW:
- DENY:
- audit:

Forbidden Production Tools:
- PlaceLiveOrder:
- CancelLiveOrder:
- EnableLiveTrading:
- ApprovePromotion:
- ExecutePromotion:
- SwitchChampion:
- ActivateRiskPolicy:
- ReleaseRestriction:
- ReadSecret:
- Shell:
- ArbitrarySQL:

Hypotheses:
- PROPOSED:
- UNDER_TEST:
- SUPPORTED:
- NOT_SUPPORTED:
- INDETERMINATE:
- evidence:
- falsification:
- AI cannot self-support:

Counterfactuals:
- baseline:
- treatment:
- EVENT_LOCAL:
- FULL_STRATEGY_REPLAY:
- FULL_PORTFOLIO_REPLAY:
- causal limitation:
- leakage checks:

Proposals:
- Proposal != StrategyVersion:
- typed changes:
- MutationPlan:
- validation:
- materialization:
- resulting DRAFT:

Research Programs:
- Autonomy:
- Workflow DAG:
- Tool Policy:
- Budget:
- Human Gates:
- session snapshot:

Evolution:
- base version:
- iterations:
- candidate budget:
- lineage:
- validation:
- stop conditions:
- no winner:
- no Promotion execution:

Research Memory:
- raw:
- curated:
- provenance:
- supersession:
- retention:
- not source-of-truth:

SSE:
- events:
- revision:
- duplicate:
- disconnect:
- resync:

Permissions:
- read:
- run:
- program manage:
- hypothesis:
- counterfactual:
- proposal materialize:
- evolution:
- memory curate:
- hard ceilings:

Security:
- no secrets:
- no raw prompt by default:
- no arbitrary URL:
- no arbitrary code:
- no SQL:
- no shell:
- no production side effect:

Performance:
- operation IDs:
- pagination:
- candidate graph bounds:
- lazy loading:

Accessibility:
- fact/AI distinction:
- tool decision:
- DAG alternative:
- graph alternative:
- budget text:

Traceability:
- QSP-14H requirements:
- E2E scenarios:

Documentation:
- AI-RESEARCH-WORKBENCH.md
- AI-AUTHORITY-BOUNDARY.md
- HYPOTHESIS-COUNTERFACTUAL-UX.md
- STRATEGY-PROPOSAL-MUTATION-UX.md
- RESEARCH-PROGRAM-AUTONOMY-UX.md
- EVOLUTION-WORKBENCH.md
- RESEARCH-MEMORY-UX.md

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
- autonomous Production
- AI Live trading
- AI Promotion authority
- AI deploy
- arbitrary shell/SQL
- browser code-generation deployment
- general agent marketplace

TODO:
- ...

Blockers:
- ...
```

---

# 322. Acceptance Criteria

必须满足：

1. AI Output ≠ authoritative fact。
2. AI Explanation ≠ deterministic calculation。
3. AI Proposal ≠ StrategyVersion。
4. Proposal ≠ Candidate。
5. Proposal ≠ Champion。
6. MutationPlan ≠ production change。
7. Materialized version ≠ Candidate before freeze。
8. Candidate ≠ validated candidate。
9. Validation PASS ≠ Promotion approval。
10. Promotion approval ≠ Champion switch。
11. Champion switch ≠ Live enable。
12. Hypothesis ≠ evidence。
13. SUPPORTED ≠ causal proof。
14. Counterfactual ≠ causal inference。
15. Event-local ≠ full portfolio replay。
16. Memory ≠ source of truth。
17. AI Session ≠ Human Actor。
18. Initiator ≠ Effective Actor。
19. autonomous research ≠ autonomous production。
20. tool permission ≠ production permission。
21. tool ALLOW ≠ result valid。
22. Research Program ≠ Deployment Plan。
23. research budget ≠ risk budget。
24. AI confidence ≠ Signal Score。
25. Prompt ≠ Strategy Config。
26. Transcript ≠ Memory。
27. AI-generated code ≠ production code。
28. no PlaceLiveOrder。
29. no CancelLiveOrder。
30. no EnableLiveTrading。
31. no Guard arm。
32. no Promotion approval。
33. no Promotion execution。
34. no Champion switch。
35. no RiskPolicy activation。
36. no Restriction release。
37. no ReadSecret。
38. no arbitrary SQL。
39. no shell。
40. no production source mutation。
41. facts from QSP typed data完成。
42. AI prose non-authoritative label完成。
43. AI cannot invent metrics as authority。
44. AI cannot mark validation PASS。
45. AI cannot self-support hypothesis。
46. tool schema validation完成。
47. tool scope validation完成。
48. tool permission validation完成。
49. tool budget validation完成。
50. tool boundary validation完成。
51. every tool call audited。
52. candidate origin lineage完成。
53. materialization→DRAFT完成。
54. formal validation chain retained。
55. autonomous workflow bounded。
56. explicit Research Program budgets完成。
57. no frontend prose→config conversion。
58. denied tool calls visible。
59. budget exhaustion visible。
60. failed/indeterminate research visible。
61. no production recommendation wording。
62. page load no AI call。
63. memory open no provider call。
64. proposal open no materialization。
65. evolution view no next iteration side effect。
66. fail-closed production boundary。
67. routes完成。
68. permissions完成。
69. no production permission inheritance。
70. AI overview完成。
71. provider state完成。
72. no provider secret完成。
73. Research Session model完成。
74. session states完成。
75. session≠chat语义完成。
76. session detail完成。
77. structured Research Context完成。
78. provenance完成。
79. Fact vs Interpretation完成。
80. Memory workbench完成。
81. raw vs curated完成。
82. memory source refs完成。
83. memory supersession完成。
84. Hypothesis workbench完成。
85. AI proposal hypothesis only完成。
86. evaluator authority完成。
87. assumptions/falsification完成。
88. Counterfactual workbench完成。
89. event-local warning完成。
90. causal limitation完成。
91. baseline/treatment完成。
92. future leakage validation完成。
93. Proposal workbench完成。
94. Proposal != StrategyVersion banner完成。
95. MutationPlan typed完成。
96. no arbitrary source patch完成。
97. proposal materialization完成。
98. no auto freeze完成。
99. no auto Promotion完成。
100. Research Program完成。
101. Autonomy Levels完成。
102. BOUNDED_AUTONOMOUS说明完成。
103. Workflow DAG完成。
104. no arbitrary DAG code完成。
105. Tool Registry完成。
106. Tool call chain完成。
107. denied call audit完成。
108. Budget view完成。
109. no auto budget increase完成。
110. Human Gate完成。
111. no Human Gate→Promotion authority完成。
112. Evolution workbench完成。
113. bounded iterations完成。
114. candidate lineage完成。
115. no winner styling完成。
116. stop conditions完成。
117. validation reuse 14G完成。
118. no Promotion execute from Evolution完成。
119. Research Memory integration完成。
120. no transcript auto-curated truth完成。
121. provider adapter boundary完成。
122. sanitized context完成。
123. malformed model output rejected完成。
124. structured output parsing完成。
125. prompt/model provenance完成。
126. AI nondeterminism separated from deterministic validation。
127. session start typed/background完成。
128. no page-load session start。
129. cancellation semantics完成。
130. completed session immutable。
131. session timeline完成。
132. denial reason codes完成。
133. Program active snapshot完成。
134. no retroactive program mutation完成。
135. AI_SESSION actor semantics完成。
136. API sets完成。
137. no generic status PATCH完成。
138. no production endpoint in AI API完成。
139. idempotency完成。
140. unknown outcome safe handling完成。
141. GET no model/tool side effect完成。
142. SSE完成。
143. offline mutations disabled。
144. frontend structure完成。
145. global AI boundary banner完成。
146. no “AI Trading” label。
147. tool denial visibility完成。
148. hypothesis list/detail完成。
149. counterfactual list/detail完成。
150. proposal list/detail完成。
151. program list/detail完成。
152. Evolution list/detail完成。
153. candidate graph table alternative完成。
154. Memory list/detail完成。
155. AI provider outage not Live dependency完成。
156. prompt secret protections完成。
157. safe markdown完成。
158. no arbitrary iframe完成。
159. privacy minimization完成。
160. audit mutations完成。
161. transcript retention完成。
162. bounded list/timeline完成。
163. operation IDs完成。
164. workload classes完成。
165. no AI starvation of Live完成。
166. Redis non-authority完成。
167. telemetry safe完成。
168. metrics low cardinality完成。
169. accessibility完成。
170. AI Session backend tests完成。
171. provider failure tests完成。
172. provider outage/live independence test完成。
173. context secret/permission tests完成。
174. tool policy tests完成。
175. forbidden tool tests完成。
176. denial audit tests完成。
177. hypothesis tests完成。
178. counterfactual tests完成。
179. proposal/materialization tests完成。
180. mutation validation tests完成。
181. program snapshot tests完成。
182. Evolution tests完成。
183. hard authority ceiling tests完成。
184. memory tests完成。
185. GET read-only tests完成。
186. idempotency tests完成。
187. concurrency tests完成。
188. permission tests完成。
189. PostgreSQL Testcontainers完成。
190. no H2完成。
191. Redis loss完成。
192. frontend Fact/AI tests完成。
193. tool call UI tests完成。
194. hypothesis UI tests完成。
195. counterfactual UI tests完成。
196. proposal UI tests完成。
197. program UI tests完成。
198. Evolution UI tests完成。
199. memory UI tests完成。
200. SSE tests完成。
201. accessibility tests完成。
202. Research Session E2E完成。
203. Tool Boundary E2E完成。
204. Hypothesis E2E完成。
205. Counterfactual E2E完成。
206. Proposal Materialization E2E完成。
207. Research Program E2E完成。
208. Bounded Autonomy E2E完成。
209. Evolution E2E完成。
210. No Production Authority E2E完成。
211. Memory E2E完成。
212. Permission E2E完成。
213. SSE Resync E2E完成。
214. traceability登记完成。
215. docs生成完成。
216. `mvn test`通过。
217. `mvn verify`通过。
218. frontend lint通过。
219. frontend typecheck通过。
220. frontend unit tests通过。
221. frontend build通过。
222. Playwright通过。

---

# 323. Final Constraint

QSP AI Research 必须始终遵循：

```text
QSP Facts
→ structured Research Context
→ AI reasoning
→ Hypothesis / Proposal
→ governed Tool Calls
→ deterministic research evidence
→ typed MutationPlan
→ DRAFT StrategyVersion
→ formal Candidate Validation
→ Promotion Governance
```

AI Authority 必须始终遵循：

```text
AI
→ research authority only
```

绝不：

```text
AI
→ Production authority
```

Tool Call 必须始终遵循：

```text
schema
→ scope
→ permission
→ budget
→ production boundary
→ ALLOW / DENY
→ audit
```

Hypothesis 必须始终遵循：

```text
AI may propose
→ evidence tests
→ deterministic evaluator
→ SUPPORTED / NOT_SUPPORTED / INDETERMINATE
```

绝不：

```text
AI says supported
→ SUPPORTED
```

Counterfactual 必须始终遵循：

```text
baseline
→ treatment
→ replay
→ measured difference
→ limitations
```

绝不：

```text
replay difference
→ causal proof
```

Proposal 必须始终遵循：

```text
AI Proposal
→ typed MutationPlan
→ deterministic validation
→ DRAFT StrategyVersion
```

绝不：

```text
AI Proposal
→ Candidate
→ Champion
```

Research Program 必须始终遵循：

```text
Autonomy Level
+ Tool Policy
+ Scope
+ Budget
+ Human Gates
→ bounded research
```

而：

```text
BOUNDED_AUTONOMOUS
= automated research
≠ autonomous production
```

Evolution 必须始终遵循：

```text
iteration
→ proposals
→ DRAFTs
→ candidate validation
→ evidence
→ stop condition
```

绝不：

```text
evolution score
→ winner
→ Champion
```

Research Memory 必须始终遵循：

```text
source refs
→ curated knowledge
→ supersession
→ retention
```

而：

```text
Research Memory
≠ source of truth
```

必须始终成立：

```text
AIResearchSession
= governed AI research execution context

ResearchContext
= structured QSP evidence supplied to research

Hypothesis
= testable research claim

CounterfactualRun
= replay-based comparative evidence, not causal proof

StrategyProposal
= research proposal, not StrategyVersion

MutationPlan
= typed deterministic strategy mutation request

ResearchProgram
= bounded autonomous research workflow

ToolRegistry
= only allowed AI capability surface

ResearchBudget
= explicit automation bound

HumanGate
= research continuation governance, not production approval

EvolutionRun
= bounded candidate-generation and validation loop

ResearchMemory
= curated research knowledge with provenance

AI Research Workbench
= proposal/evidence/evolution surface, never Production authority
```

只有当 QSP 能明确回答：

```text
这段内容到底是QSP事实还是AI解释？
AI Session是谁发起的，effectiveActor为什么仍是AI_SESSION？
这个AI Tool Call经过了哪些validation？
为什么PlaceLiveOrder被明确DENY？
这个Hypothesis是谁提出的，又是谁真正判定SUPPORTED？
这个Counterfactual为什么不能当作因果证明？
这个Proposal为什么还不是StrategyVersion？
MutationPlan到底修改了哪些typed字段？
Materialize以后为什么只有DRAFT？
BOUNDED_AUTONOMOUS到底自动到了哪里，为什么仍然没有Production权限？
Evolution跑了多少iteration、消耗多少budget、为什么不会自动选Champion？
Research Memory来自哪些run/session，它是否已经被新证据supersede？
AI provider完全不可用时，为什么deterministic production trading仍然可以独立运行？
```

QSP 才真正拥有一个安全、可追溯、可自动化、但不会越过 Production 权限边界的 AI Research 与 Evolution Workbench。
