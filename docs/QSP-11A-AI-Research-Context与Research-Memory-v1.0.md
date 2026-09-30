# QSP-11A AI Research Context 与 Research Memory v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: AI Research Context / Research Memory / Evidence
> Lineage / AI Research Audit\
> **Primary Modules**: `ai`, `research`, `experiment`, `backtest`,
> `shadow`, `evolution`\
> **Backend**: `unx`\
> **Frontend**: `unm`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md` -
> `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md` -
> `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md` -
> `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-10F-Live-Launch-Checklist与Production-Acceptance-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

QSP 进入 AI Research 阶段后，核心问题不是：

``` text
“让 AI 自动交易”
```

而是：

``` text
如何让 AI 在严格受控、可追溯、可复现、不可越权的条件下，
阅读高质量研究事实，
形成研究假设、解释、反事实、实验建议和候选 Strategy Draft，
并把每一次研究过程沉淀为可复用的 Research Memory？
```

正式链路：

``` text
Authoritative Research Facts
→ ResearchContextSnapshot
→ PromptTemplateVersion
→ ModelConfigurationSnapshot
→ AI Research Session
→ AI Research Output
→ Structured Research Artifact
→ Research Review / Validation
→ Research Memory
→ future Research Context retrieval
```

核心原则：

> **AI 在 QSP 中首先是研究助手，不是生产控制器。AI
> 可以提出"建议做什么研究"，但不能把研究建议直接变成 Champion、Live
> 配置、真实 Order 或生产数据库副作用。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
AI Research Output
≠ StrategyDecision

AI Research Output
≠ TradingIntent

AI Research Output
≠ Promotion Approval

AI Research Output
≠ Champion Switch

AI Research Output
≠ Live Enable

AI Research Output
≠ Risk Policy Activation

AI Research Output
≠ Production Acceptance

Research Memory
≠ hidden mutable production state

LLM prose
≠ authoritative metric

LLM claim
must reference evidence
when it asserts research facts

authoritative numeric fact
must come from QSP data/evaluator
not from model arithmetic

AI suggestion
must be converted into typed candidate/proposal
before any downstream validation

production modules
must not call LLM during deterministic trading path

replay/backtest determinism
must not depend on online LLM

AI context
must be immutable per session

prompt/model/config
must be versioned and auditable

AI failures
must not corrupt research facts

AI unavailable
must not stop market/trading/portfolio core

Research Memory
must preserve provenance

Research Memory
must not overwrite historical conclusions

PostgreSQL
is authoritative for AI research metadata and lineage

vector/search indexes
are derived/rebuildable
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
AIResearchSession
ResearchContextSnapshot
ResearchContextItem
ResearchEvidenceRef
PromptTemplate
PromptTemplateVersion
ModelProviderRef
ModelConfigurationSnapshot
AIRequestSnapshot
AIResponseSnapshot
AIUsageSnapshot
AIResearchArtifact
ResearchArtifactType
ResearchClaim
EvidenceCitation
ResearchHypothesis
ResearchFinding
ResearchRecommendation
ResearchCounterfactual
ResearchQuestion
ResearchMemoryEntry
ResearchMemoryRevision
ResearchMemoryLink
ResearchMemoryTag
Memory confidence / status
context retrieval
memory retrieval
evidence retrieval
context budget
token budget
redaction
model invocation boundary
structured output validation
retry policy
failure taxonomy
human review
AI proposal boundary
candidate Draft proposal
audit
persistence
public API
frontend
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

V1 不实现：

``` text
AI live trading
AI direct TradingIntent
AI direct order submission
AI direct Champion promotion
AI direct Promotion approval
AI direct LiveTradingControl change
AI direct RiskPolicy activation
AI direct Kill Switch clear
AI direct ProductionSideEffectGuard arm
AI direct production DB mutation
AI self-modifying production code
AI autonomous deployment
AI autonomous schema migration
AI unrestricted shell access
AI unrestricted internet browsing
multi-agent swarm
continuous autonomous overnight strategy mutation
fully autonomous Alpha factory
reinforcement learning
fine-tuning pipeline
custom foundation model training
online feature learning in Live path
RAG over arbitrary untrusted internet
```

这些能力如果未来需要，必须独立规格化。

------------------------------------------------------------------------

# 5. AI Module Responsibility

`ai` 负责：

``` text
model/provider abstraction
prompt versioning
context assembly
model invocation
structured response parsing
research artifact creation
research memory creation
AI usage/audit
AI-specific safety boundary
```

------------------------------------------------------------------------

# 6. AI Module Does Not Own

`ai` 不拥有：

``` text
MarketKline
StrategyVersion
Promotion lifecycle
Order
Fill
Position
Portfolio
Backtest metrics
Experiment execution
Walk-Forward execution
Shadow execution
Live controls
Risk controls
Production acceptance
```

------------------------------------------------------------------------

# 7. Research Module Responsibility

`research` 负责：

``` text
research questions
research evidence composition
artifact review
research memory semantics
cross-run lineage
```

------------------------------------------------------------------------

# 8. No Cross-Module Internal Access

`ai` / `research` 不得直接访问：

``` text
backtest.internal
experiment.internal
shadow.internal
strategy.internal
trading.internal
```

只能：

``` text
Public API
immutable snapshot
domain event
```

------------------------------------------------------------------------

# 9. AI Research Session

正式聚合：

``` text
AIResearchSession
├── researchSessionId
├── researchQuestionId nullable
├── purpose
├── sessionType
├── status
├── contextSnapshotId
├── promptTemplateVersionId
├── modelConfigurationSnapshotId
├── requestSnapshotId nullable
├── responseSnapshotId nullable
├── artifactIds
├── startedBy
├── startedAt
├── completedAt nullable
├── failureCode nullable
├── rowVersion
└── sessionHash
```

------------------------------------------------------------------------

# 10. Session Type

V1：

``` text
REVIEW
HYPOTHESIS
COUNTERFACTUAL
EXPERIMENT_DESIGN
CANDIDATE_PROPOSAL
POST_RUN_ANALYSIS
MEMORY_SYNTHESIS
```

------------------------------------------------------------------------

# 11. Session Status

``` text
CREATED
CONTEXT_BUILDING
READY
INVOKING
RESPONSE_RECEIVED
VALIDATING
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 12. COMPLETED Meaning

表示：

``` text
model response received
structured output validated
artifacts persisted
```

不表示：

``` text
research conclusion is true
candidate is good
strategy should be promoted
```

------------------------------------------------------------------------

# 13. FAILED Meaning

用于：

``` text
provider failure
timeout
invalid structured response
context integrity failure
evidence mismatch
schema validation failure
```

------------------------------------------------------------------------

# 14. Research Context Snapshot

正式：

``` text
ResearchContextSnapshot
├── contextSnapshotId
├── sessionPurpose
├── subjectRefs
├── contextItems
├── evidenceSetHash
├── contextPolicyVersion
├── contextSchemaVersion
├── tokenEstimate
├── createdAt
└── contextHash
```

------------------------------------------------------------------------

# 15. Immutable Context

一旦：

``` text
AI invocation begins
```

Context Snapshot：

``` text
immutable
```

------------------------------------------------------------------------

# 16. Why Context Must Freeze

否则：

``` text
same AI session
```

可能前后读取不同的：

``` text
metrics
StrategyVersion
experiment result
memory
```

导致无法审计。

------------------------------------------------------------------------

# 17. Context Item

建议：

``` text
ResearchContextItem
├── itemId
├── itemType
├── sourceModule
├── sourceRef
├── sourceHash
├── title
├── structuredPayload
├── summarizedPayload nullable
├── eventTimeRange nullable
├── createdAt
└── itemHash
```

------------------------------------------------------------------------

# 18. Context Item Type

V1 至少：

``` text
STRATEGY_VERSION
STRATEGY_CONFIG
INDICATOR_REQUIREMENTS
SIGNAL_DEFINITION
EXIT_DEFINITION
BACKTEST_RUN
BACKTEST_METRICS
BACKTEST_EVALUATION
EXPERIMENT
CANDIDATE_RESULT
WALK_FORWARD_RESULT
ROBUSTNESS_EVALUATION
SHADOW_RESULT
SHADOW_METRICS
PROMOTION_EVIDENCE
DECISION_SAMPLE
TRADE_SAMPLE
POSITION_OUTCOME
MARKET_REGIME_SUMMARY
RESEARCH_MEMORY
RESEARCH_QUESTION
```

------------------------------------------------------------------------

# 19. Context Facts Must Be Structured

优先提供：

``` text
typed JSON / DTO
```

而不是把数据库对象：

``` text
toString()
```

塞进 prompt。

------------------------------------------------------------------------

# 20. No Mutable Entity Reference Only

不能只保存：

``` text
strategyVersionId
```

而不保存：

``` text
definition/config hash
```

------------------------------------------------------------------------

# 21. Research Evidence Ref

统一：

``` text
ResearchEvidenceRef
├── sourceType
├── sourceId
├── sourceVersion nullable
├── sourceHash
├── scope
└── label
```

------------------------------------------------------------------------

# 22. Evidence Hash Required

凡 authoritative evidence 可 hash：

``` text
must store sourceHash
```

------------------------------------------------------------------------

# 23. Evidence Set Hash

`evidenceSetHash` 覆盖：

``` text
ordered ResearchEvidenceRef set
```

------------------------------------------------------------------------

# 24. Context Hash

至少覆盖：

``` text
purpose
subjectRefs
ordered context item hashes
context policy version
schema version
```

排除：

``` text
UUID
createdAt
```

------------------------------------------------------------------------

# 25. Context Policy

版本化：

``` text
ResearchContextPolicy
```

------------------------------------------------------------------------

# 26. Context Policy Defines

``` text
allowed item types
required item types
max samples per type
max context tokens
memory retrieval count
time-window policy
ranking policy
redaction policy
summarization policy
```

------------------------------------------------------------------------

# 27. No Hidden Context

模型能使用的研究事实必须：

``` text
appear in ResearchContextSnapshot
```

不能暗中读取生产 repository。

------------------------------------------------------------------------

# 28. AI Cannot Browse Production DB Directly

严禁：

``` text
LLM tool → arbitrary SQL
```

V1。

------------------------------------------------------------------------

# 29. AI Cannot Query Live Exchange Directly

如 AI 需要 Live research facts：

``` text
通过 QSP frozen snapshot
```

不是：

``` text
direct Binance private API
```

------------------------------------------------------------------------

# 30. Prompt Template

稳定 identity：

``` text
PromptTemplate
```

------------------------------------------------------------------------

# 31. PromptTemplateVersion

``` text
PromptTemplateVersion
├── promptTemplateVersionId
├── templateId
├── humanVersion
├── systemInstruction
├── userTemplate
├── outputSchemaVersion
├── allowedArtifactTypes
├── status
├── promptHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 32. Prompt Status

``` text
DRAFT
ACTIVE
RETIRED
```

------------------------------------------------------------------------

# 33. ACTIVE Immutable

修改 Prompt：

``` text
new version
```

------------------------------------------------------------------------

# 34. Prompt Hash

canonical：

``` text
system instruction
user template
output schema
artifact types
```

------------------------------------------------------------------------

# 35. Prompt Must State Boundaries

每个 ACTIVE research prompt 必须明确：

``` text
do not place orders
do not promote Champion
do not invent metrics
cite evidence references
separate fact from hypothesis
return structured output
```

------------------------------------------------------------------------

# 36. Provider Abstraction

定义：

``` java
public interface AIModelGateway {
    AIModelResult invoke(AIModelRequest request);
}
```

------------------------------------------------------------------------

# 37. Provider-Neutral Domain

Domain/Application 不依赖：

``` text
OpenAI-specific DTO
Anthropic-specific DTO
provider HTTP types
```

------------------------------------------------------------------------

# 38. Spring AI Boundary

可在 infrastructure 使用：

``` text
Spring AI
```

实现 provider adapter。

但 Spring AI 类型不得泄露：

``` text
ai.domain
research.domain
```

------------------------------------------------------------------------

# 39. Model Provider Ref

建议：

``` text
ModelProviderRef
├── provider
├── model
├── endpointClass
└── environment
```

------------------------------------------------------------------------

# 40. Model Configuration Snapshot

``` text
ModelConfigurationSnapshot
├── modelConfigSnapshotId
├── providerRef
├── temperature
├── topP nullable
├── maxOutputTokens
├── seed nullable
├── responseFormat
├── toolPolicy
├── timeout
├── retryPolicyVersion
├── configHash
└── createdAt
```

------------------------------------------------------------------------

# 41. Research Default Temperature

V1 推荐：

``` text
low / deterministic-leaning
```

具体值配置，不硬编码文档数值。

------------------------------------------------------------------------

# 42. Seed

如果 provider 支持：

``` text
seed
```

可保存。

但不得宣称：

``` text
LLM output fully deterministic
```

------------------------------------------------------------------------

# 43. Model Revision

如 provider 暴露：

``` text
model revision / version
```

必须保存。

------------------------------------------------------------------------

# 44. AI Request Snapshot

建议：

``` text
AIRequestSnapshot
├── requestSnapshotId
├── contextHash
├── promptHash
├── modelConfigHash
├── renderedPromptHash
├── requestSchemaVersion
├── submittedAt
└── requestHash
```

------------------------------------------------------------------------

# 45. Prompt Persistence

可保存：

``` text
rendered prompt
```

但需要：

``` text
redaction
access control
retention policy
```

------------------------------------------------------------------------

# 46. AI Response Snapshot

``` text
AIResponseSnapshot
├── responseSnapshotId
├── providerRequestId nullable
├── modelReported
├── modelRevision nullable
├── rawResponseRef nullable
├── parsedOutput
├── finishReason
├── receivedAt
├── responseHash
└── schemaVersion
```

------------------------------------------------------------------------

# 47. Raw Response

可保存：

``` text
sanitized raw response
```

用于审计。

------------------------------------------------------------------------

# 48. No Secret in Prompt/Response

必须 redaction：

``` text
API credentials
DB passwords
private account secrets
session tokens
```

------------------------------------------------------------------------

# 49. Usage Snapshot

``` text
AIUsageSnapshot
├── inputTokens nullable
├── outputTokens nullable
├── cachedTokens nullable
├── estimatedCost nullable
├── currency nullable
├── providerUsageRaw nullable
└── measuredAt
```

------------------------------------------------------------------------

# 50. Usage Is Operational

token/cost：

``` text
does not affect research conclusion
```

但用于：

``` text
budget
observability
```

------------------------------------------------------------------------

# 51. AI Budget

配置：

``` text
AIResearchBudgetPolicy
```

V1 可限制：

``` text
max sessions/day
max input tokens/session
max output tokens/session
max daily estimated cost
```

------------------------------------------------------------------------

# 52. Budget Exhausted

结果：

``` text
new AI research session rejected
```

不影响：

``` text
market/trading core
```

------------------------------------------------------------------------

# 53. No AI in Deterministic Trading Path

严禁：

``` text
KlineClosedEvent
→ strategy
→ synchronous LLM
→ BUY/SELL
```

------------------------------------------------------------------------

# 54. No AI in Backtest Decision Path

Backtest determinism：

``` text
must not call online model
```

------------------------------------------------------------------------

# 55. OptionalAISnapshot

04A 中 `OptionalAISnapshot`：

V1 formal strategy execution 只能使用：

``` text
precomputed frozen AI research artifact
```

如果未来启用。

不能在线调用 model。

------------------------------------------------------------------------

# 56. AI Research Artifact

正式：

``` text
AIResearchArtifact
├── artifactId
├── researchSessionId
├── artifactType
├── title
├── summary
├── structuredBody
├── claims
├── evidenceRefs
├── artifactStatus
├── artifactHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 57. Artifact Type

V1：

``` text
RESEARCH_REVIEW
HYPOTHESIS
COUNTERFACTUAL
EXPERIMENT_PROPOSAL
CANDIDATE_STRATEGY_PROPOSAL
POST_RUN_ANALYSIS
MEMORY_SYNTHESIS
```

------------------------------------------------------------------------

# 58. Artifact Status

``` text
DRAFT
VALIDATED
REJECTED
SUPERSEDED
```

------------------------------------------------------------------------

# 59. DRAFT

模型输出解析成功后初始：

``` text
DRAFT
```

------------------------------------------------------------------------

# 60. VALIDATED

表示：

``` text
结构/evidence lineage 通过
并经 deterministic validation / human review policy
```

不表示：

``` text
假设正确
策略盈利
```

------------------------------------------------------------------------

# 61. REJECTED

结构/事实/质量不接受。

------------------------------------------------------------------------

# 62. SUPERSEDED

被后续研究替代。

历史保留。

------------------------------------------------------------------------

# 63. Structured Output Required

V1 正式 AI Research 不接受：

``` text
only free-form prose
```

必须有 schema。

------------------------------------------------------------------------

# 64. Research Output Envelope

建议：

``` text
AIResearchOutput
├── executiveSummary
├── findings
├── hypotheses
├── counterfactuals
├── recommendations
├── experimentProposals
├── candidateProposals
├── uncertainties
└── evidenceCitations
```

按 SessionType 可裁剪。

------------------------------------------------------------------------

# 65. Research Claim

``` text
ResearchClaim
├── claimId
├── claimType
├── statement
├── evidenceRefs
├── confidence
├── status
└── validationNotes
```

------------------------------------------------------------------------

# 66. Claim Type

``` text
FACTUAL_SUMMARY
INTERPRETATION
HYPOTHESIS
RECOMMENDATION
COUNTERFACTUAL
```

------------------------------------------------------------------------

# 67. Factual Summary Must Cite Evidence

`FACTUAL_SUMMARY`：

``` text
evidenceRefs non-empty
```

------------------------------------------------------------------------

# 68. Interpretation

应明确标记：

``` text
interpretation
```

不能伪装为事实。

------------------------------------------------------------------------

# 69. Hypothesis

必须：

``` text
falsifiable where practical
```

------------------------------------------------------------------------

# 70. Recommendation

必须绑定：

``` text
reason
evidence
expected validation path
```

------------------------------------------------------------------------

# 71. Counterfactual

必须标明：

``` text
not observed fact
```

------------------------------------------------------------------------

# 72. Confidence

V1 可用：

``` text
LOW
MEDIUM
HIGH
```

------------------------------------------------------------------------

# 73. Confidence Is Model Assessment

不能当作：

``` text
statistical probability
```

UI 必须标明。

------------------------------------------------------------------------

# 74. AI Does Not Calculate Authoritative Metrics

例如模型说：

``` text
“max drawdown = 12.3%”
```

如果 context 没有该 authoritative metric：

``` text
claim invalid
```

------------------------------------------------------------------------

# 75. Numeric Fact Validation

对于 known numeric fields：

``` text
AI output
```

可与 evidence 中结构化值自动比对。

------------------------------------------------------------------------

# 76. Numeric Tolerance

财务/正式 metric：

``` text
exact BigDecimal semantic where applicable
```

不要用宽松 tolerance 掩盖错误。

------------------------------------------------------------------------

# 77. Derived Calculation

如果允许 AI 做简单 derivation：

``` text
must label derived
```

正式指标仍由：

``` text
QSP calculator
```

产生。

------------------------------------------------------------------------

# 78. Evidence Citation

统一：

``` text
EvidenceCitation
├── evidenceRef
├── claimId
├── quotedFieldPath nullable
└── citationNote nullable
```

------------------------------------------------------------------------

# 79. No Fabricated Evidence ID

validation 必须确认：

``` text
all cited refs exist in Context Snapshot
```

------------------------------------------------------------------------

# 80. Citation Scope

AI 只能 cite：

``` text
context evidence
```

V1 不允许：

``` text
invent external URL
```

作为 authoritative QSP evidence。

------------------------------------------------------------------------

# 81. Research Hypothesis

正式：

``` text
ResearchHypothesis
├── hypothesisId
├── statement
├── rationale
├── supportingEvidence
├── contradictingEvidence
├── testablePrediction
├── proposedExperiment
├── status
└── hypothesisHash
```

------------------------------------------------------------------------

# 82. Hypothesis Status

``` text
PROPOSED
TESTING
SUPPORTED
NOT_SUPPORTED
INCONCLUSIVE
RETIRED
```

------------------------------------------------------------------------

# 83. AI Cannot Mark SUPPORTED Alone

AI 只能：

``` text
PROPOSED
```

后续：

``` text
Experiment/Walk-Forward/Shadow evidence
```

才能更新研究状态。

------------------------------------------------------------------------

# 84. Contradicting Evidence

必须允许保存：

``` text
evidence against hypothesis
```

避免 Research Memory 只积累成功故事。

------------------------------------------------------------------------

# 85. Experiment Proposal

AI 可输出：

``` text
ExperimentProposal
```

------------------------------------------------------------------------

# 86. ExperimentProposal

建议：

``` text
proposalId
baselineStrategyVersionId
tunableParameters
parameterRanges
constraints
datasetRequirements
evaluationCriteriaRefs
rationale
evidenceRefs
proposalHash
```

------------------------------------------------------------------------

# 87. Proposal Is Not Experiment

必须：

``` text
AI proposal
→ deterministic validation
→ human/application materialization
→ Experiment DRAFT
```

------------------------------------------------------------------------

# 88. No Direct RUNNING Experiment

AI 不能直接：

``` text
create READY/RUNNING Experiment
```

------------------------------------------------------------------------

# 89. Candidate Strategy Proposal

AI 可提出：

``` text
CandidateStrategyProposal
```

------------------------------------------------------------------------

# 90. Candidate Proposal Contains

``` text
baseStrategyVersionId
proposedDefinitionChanges
proposedConfigChanges
indicatorRequirementChanges
signalDefinitionChanges
exitDefinitionChanges
rationale
evidenceRefs
expectedTradeoffs
validationPlan
```

------------------------------------------------------------------------

# 91. Candidate Proposal Is Not StrategyVersion

必须：

``` text
proposal
→ schema/business validation
→ DRAFT StrategyVersion
```

------------------------------------------------------------------------

# 92. AI May Create Draft Only Via Controlled Command

正式：

``` text
AI
→ ProposeCandidateStrategyCommand
```

可以请求：

``` text
materialize DRAFT
```

但：

``` text
no CANDIDATE
no SHADOW
no CHAMPION
```

------------------------------------------------------------------------

# 93. Draft Materialization Policy

需要：

``` text
AIProposalValidationService
```

------------------------------------------------------------------------

# 94. Proposal Validation

至少：

``` text
base version exists
target strategy same identity
definitions schema-valid
indicator calculators supported
parameter values valid
no forbidden module reference
no Live configuration mutation
no risk policy mutation
no execution gateway mutation
```

------------------------------------------------------------------------

# 95. AI Cannot Write Code V1

V1 candidate proposal：

``` text
configuration/definition level
```

不允许：

``` text
generate Java and commit to repo
```

------------------------------------------------------------------------

# 96. AI Code Suggestions

可以作为：

``` text
RESEARCH_RECOMMENDATION text
```

但不会自动应用。

------------------------------------------------------------------------

# 97. Research Question

正式：

``` text
ResearchQuestion
├── researchQuestionId
├── question
├── scope
├── subjectRefs
├── status
├── priority
├── createdBy
├── createdAt
└── questionHash
```

------------------------------------------------------------------------

# 98. Question Status

``` text
OPEN
IN_RESEARCH
ANSWERED
INCONCLUSIVE
CLOSED
```

------------------------------------------------------------------------

# 99. Research Memory

Research Memory 是：

``` text
经过结构化、带来源、可追溯的研究知识
```

不是聊天历史 dump。

------------------------------------------------------------------------

# 100. ResearchMemoryEntry

建议：

``` text
ResearchMemoryEntry
├── memoryEntryId
├── memoryType
├── title
├── currentRevisionId
├── status
├── strategyId nullable
├── symbol nullable
├── tags
├── createdAt
└── rowVersion
```

------------------------------------------------------------------------

# 101. Memory Type

V1：

``` text
FINDING
HYPOTHESIS
LESSON
FAILURE_MODE
REGIME_OBSERVATION
PARAMETER_SENSITIVITY
EXECUTION_OBSERVATION
RESEARCH_DECISION
OPEN_QUESTION
```

------------------------------------------------------------------------

# 102. ResearchMemoryRevision

append-only：

``` text
ResearchMemoryRevision
├── memoryRevisionId
├── memoryEntryId
├── revisionNo
├── summary
├── structuredContent
├── evidenceRefs
├── sourceArtifactIds
├── confidence
├── validityScope
├── contradictedByRefs
├── supersedesRevisionId nullable
├── revisionHash
├── createdBy
└── createdAt
```

------------------------------------------------------------------------

# 103. Memory Revision Is Immutable

修改 Memory：

``` text
new revision
```

------------------------------------------------------------------------

# 104. No Historical Rewrite

后续证据推翻旧结论：

``` text
create new revision
mark contradiction/supersession
```

不删除旧 revision。

------------------------------------------------------------------------

# 105. Memory Status

``` text
ACTIVE
CONTESTED
SUPERSEDED
RETIRED
```

------------------------------------------------------------------------

# 106. CONTESTED

表示：

``` text
存在重要冲突证据
```

------------------------------------------------------------------------

# 107. Memory Confidence

``` text
LOW
MEDIUM
HIGH
```

必须结合 evidence，而不是只来自 LLM 自评。

------------------------------------------------------------------------

# 108. Memory Validity Scope

建议：

``` text
strategyVersion range
symbol
interval
market regime
dataset period
execution mode
runtime revision
```

------------------------------------------------------------------------

# 109. No Global Overgeneralization

例如：

``` text
“RSI > 70 always bad”
```

如果证据只来自：

``` text
BTCUSDT 15m 2025 Q1
```

Memory scope 必须保留该限制。

------------------------------------------------------------------------

# 110. Memory Link

``` text
ResearchMemoryLink
├── fromEntryId
├── toEntryId
├── linkType
└── evidence
```

------------------------------------------------------------------------

# 111. Link Type

``` text
SUPPORTS
CONTRADICTS
REFINES
SUPERSEDES
RELATED_TO
TESTED_BY
DERIVED_FROM
```

------------------------------------------------------------------------

# 112. Research Memory Is Not Vector Store Authority

vector embedding/index：

``` text
derived search index
```

authoritative memory仍在 PostgreSQL。

------------------------------------------------------------------------

# 113. Vector Index V1

可选。

如果使用：

``` text
must be rebuildable
```

------------------------------------------------------------------------

# 114. No Vector DB Requirement

V1 不强制引入：

``` text
Pinecone
Weaviate
Milvus
```

优先：

``` text
PostgreSQL text/JSON
```

需要语义检索时再扩展。

------------------------------------------------------------------------

# 115. PostgreSQL Search

V1 可使用：

``` text
structured filters
tags
full-text search
```

------------------------------------------------------------------------

# 116. Embeddings

如果未来/当前 Spring AI 支持且项目启用：

``` text
embedding is derived
```

必须记录：

``` text
embedding model/config/version
```

------------------------------------------------------------------------

# 117. Memory Retrieval

正式：

``` text
ResearchMemoryRetriever
```

------------------------------------------------------------------------

# 118. Retrieval Input

``` text
research purpose
strategyId
symbol
interval
subjectRefs
time scope
tags
max items
```

------------------------------------------------------------------------

# 119. Retrieval Output

``` text
ordered memory revisions
with relevance evidence
```

------------------------------------------------------------------------

# 120. Retrieval Ranking

V1 推荐 deterministic-first：

``` text
scope match
status
recency
manual importance
evidence quality
```

如使用 embedding：

``` text
semantic score is one feature
```

------------------------------------------------------------------------

# 121. No LLM Self-Retrieval Loop

V1 不允许模型不断：

``` text
ask for more arbitrary memory
```

直到 token 爆炸。

Context assembler 控制预算。

------------------------------------------------------------------------

# 122. Memory Context Count

由：

``` text
ResearchContextPolicy
```

限制。

------------------------------------------------------------------------

# 123. Context Budget

必须估算：

``` text
tokenEstimate
```

------------------------------------------------------------------------

# 124. Context Overflow

处理优先级：

``` text
required authoritative facts
> current subject evidence
> conflicting evidence
> relevant memory
> examples
```

------------------------------------------------------------------------

# 125. Do Not Drop Contradicting Evidence First

冲突证据属于高价值。

------------------------------------------------------------------------

# 126. Context Summarization

若需摘要：

``` text
summary must preserve sourceRef/sourceHash
```

------------------------------------------------------------------------

# 127. Summary Is Derived

不能替代：

``` text
original evidence
```

------------------------------------------------------------------------

# 128. Summarizer

可以是：

``` text
deterministic code
or separate AI session
```

如果用 AI：

``` text
must have its own audit/session
```

------------------------------------------------------------------------

# 129. Recursive AI Provenance

AI 生成的 Memory Summary 被未来 AI 使用时：

``` text
must trace back to source artifact/evidence
```

------------------------------------------------------------------------

# 130. No Provenance Collapse

禁止只剩：

``` text
memory text
```

却不知道它来自哪个 Backtest/Shadow。

------------------------------------------------------------------------

# 131. Research Finding

建议：

``` text
ResearchFinding
├── findingId
├── statement
├── evidenceRefs
├── scope
├── confidence
├── contradictoryEvidence
└── findingHash
```

------------------------------------------------------------------------

# 132. Evidence Quality

可记录：

``` text
EvidenceQuality
```

------------------------------------------------------------------------

# 133. EvidenceQuality Dimensions

V1：

``` text
SOURCE_INTEGRITY
SAMPLE_SUFFICIENCY
OOS_SUPPORT
SHADOW_SUPPORT
REPRODUCIBILITY
```

------------------------------------------------------------------------

# 134. Evidence Quality Is Structured

不要让 AI 输出一个总分：

``` text
87/100
```

作为权威。

------------------------------------------------------------------------

# 135. No AI Winner Ranking

AI 可以：

``` text
describe candidate differences
```

但正式 winner/promotion 仍由：

``` text
deterministic evaluation + human governance
```

------------------------------------------------------------------------

# 136. Research Recommendation

建议：

``` text
ResearchRecommendation
├── actionType
├── targetRef
├── rationale
├── evidenceRefs
├── expectedInformationGain
├── risks
└── validationPath
```

------------------------------------------------------------------------

# 137. Recommendation Action Type

V1：

``` text
RUN_EXPERIMENT
RUN_WALK_FORWARD
RUN_SHADOW
REVIEW_PARAMETER
COLLECT_MORE_DATA
CREATE_CANDIDATE_DRAFT
INVESTIGATE_ANOMALY
NO_ACTION
```

------------------------------------------------------------------------

# 138. Recommendation Does Not Execute

必须由：

``` text
separate application/human action
```

materialize。

------------------------------------------------------------------------

# 139. Counterfactual Research

AI 可分析：

``` text
what if threshold changed?
what if signal component removed?
what if fee doubled?
```

------------------------------------------------------------------------

# 140. Counterfactual Must Be Labeled

如果没有实际 Backtest：

``` text
COUNTERFACTUAL_HYPOTHESIS
```

不能写成：

``` text
measured result
```

------------------------------------------------------------------------

# 141. To Become Evidence

Counterfactual：

``` text
→ Experiment/Backtest
→ actual result
```

后才成为 authoritative measured evidence。

------------------------------------------------------------------------

# 142. Post-Run Analysis

AI 可读取：

``` text
Backtest
Experiment
Walk-Forward
Shadow
```

已完成事实。

------------------------------------------------------------------------

# 143. No Partial Mutable Run

默认不把：

``` text
RUNNING experiment mutable metrics
```

作为正式研究证据。

------------------------------------------------------------------------

# 144. Completed Results Preferred

正式 Context 使用：

``` text
immutable terminal snapshots
```

------------------------------------------------------------------------

# 145. Failed Run

可作为：

``` text
FAILURE_MODE evidence
```

但不能混入 performance result。

------------------------------------------------------------------------

# 146. Trade Samples

大规模 trade history 不直接全塞 prompt。

------------------------------------------------------------------------

# 147. Sample Selection

定义：

``` text
ResearchSampleSelector
```

------------------------------------------------------------------------

# 148. Deterministic Sample Categories

例如：

``` text
largest winners
largest losers
longest holds
highest utilization moments
NO_CAPITAL periods
signal-edge misses
exit-mode examples
```

------------------------------------------------------------------------

# 149. Sampling Must Be Reproducible

相同输入和 selector version：

``` text
same sample identities
```

------------------------------------------------------------------------

# 150. No Cherry-Pick Hidden Sampling

Prompt 必须知道：

``` text
sample selection policy
```

------------------------------------------------------------------------

# 151. Model Retry

模型调用可 bounded retry：

``` text
transient provider error
rate limit
timeout before definitive response
```

------------------------------------------------------------------------

# 152. Retry Is Research-Level

AI 调用没有 financial side effect。

因此可比 Live Order 更宽松，但仍：

``` text
bounded
audited
```

------------------------------------------------------------------------

# 153. Retry Count

配置化。

------------------------------------------------------------------------

# 154. Invalid Structured Output

可：

``` text
one or limited repair retry
```

使用相同 frozen context。

------------------------------------------------------------------------

# 155. Repair Prompt

如果调用 repair：

``` text
separate request snapshot
```

必须可审计。

------------------------------------------------------------------------

# 156. No Infinite Self-Correction Loop

严格 bounded。

------------------------------------------------------------------------

# 157. Provider Failure Taxonomy

建议：

``` text
AUTHENTICATION
RATE_LIMIT
TIMEOUT
NETWORK
INVALID_REQUEST
MODEL_UNAVAILABLE
CONTENT_FILTER
STRUCTURED_OUTPUT_INVALID
RESPONSE_TOO_LARGE
PROVIDER_ERROR
UNKNOWN
```

------------------------------------------------------------------------

# 158. Provider Failure Does Not Fail Research Facts

只：

``` text
AIResearchSession FAILED
```

------------------------------------------------------------------------

# 159. Content Filter

如果 provider 拒绝：

``` text
record category
```

不尝试绕过。

------------------------------------------------------------------------

# 160. Research Session Idempotency

同一个 explicit request：

``` text
requestId
```

可防止 UI 重试创建重复 session。

------------------------------------------------------------------------

# 161. But Intentional Rerun Is New Session

相同 context/prompt/model：

``` text
rerun
```

可以生成新 Session。

因为 LLM 非完全 deterministic。

------------------------------------------------------------------------

# 162. Session Hash

覆盖：

``` text
contextHash
promptHash
modelConfigHash
sessionType
purpose
```

不作为唯一约束。

------------------------------------------------------------------------

# 163. Response Hash

canonical：

``` text
parsed structured output
```

------------------------------------------------------------------------

# 164. Model Output Comparison

重复 Session 可比较：

``` text
responseHash
claim differences
artifact differences
```

------------------------------------------------------------------------

# 165. No Claim of Reproducible LLM Text

正式报告应区分：

``` text
research evidence reproducible
AI interpretation not necessarily byte-identical
```

------------------------------------------------------------------------

# 166. Human Review

V1 对以下 artifact 推荐/要求 Human Review：

``` text
CANDIDATE_STRATEGY_PROPOSAL
MEMORY_SYNTHESIS with HIGH impact
RESEARCH_DECISION
```

------------------------------------------------------------------------

# 167. Review Status

建议：

``` text
PENDING
APPROVED
REJECTED
REVISION_REQUESTED
```

------------------------------------------------------------------------

# 168. Human Review Does Not Promote

Approve AI artifact：

``` text
≠ Champion approval
```

------------------------------------------------------------------------

# 169. Candidate Draft Materialization

可以配置：

``` text
human review required before DRAFT materialization
```

V1 production-like 推荐：

``` text
required
```

------------------------------------------------------------------------

# 170. Research Memory Publication

DRAFT artifact 不自动进入 ACTIVE Memory。

必须经过：

``` text
MemoryPublicationPolicy
```

------------------------------------------------------------------------

# 171. MemoryPublicationPolicy

至少检查：

``` text
artifact valid
evidence refs valid
no fabricated citations
scope present
confidence assigned
contradictions preserved
human review requirement
```

------------------------------------------------------------------------

# 172. Memory From Deterministic Result

某些 Memory 可以由代码直接生成：

``` text
Experiment failed due to candidate count guard
Shadow recovery rate high
```

不必经过 LLM。

------------------------------------------------------------------------

# 173. Memory CreatedBy

区分：

``` text
SYSTEM
HUMAN
AI_SESSION
```

------------------------------------------------------------------------

# 174. AI Memory Cannot Hide Creator

必须保留：

``` text
source researchSessionId
```

------------------------------------------------------------------------

# 175. Research Decision

定义：

``` text
why did we choose to run/stop/change a research direction?
```

作为 Memory 类型。

------------------------------------------------------------------------

# 176. ResearchDecision Is Not Production Decision

不要与：

``` text
StrategyDecision
```

混淆。

------------------------------------------------------------------------

# 177. Research Decision Example

``` text
“暂停调优 RSI，优先研究 volume/taker-buy features”
```

------------------------------------------------------------------------

# 178. Research Memory Contradiction

当新 evidence 与旧 Memory 冲突：

``` text
create contradiction link
set CONTESTED if material
```

------------------------------------------------------------------------

# 179. Automatic Contest Detection

V1 可只实现规则型：

``` text
same subject/tag
opposite structured finding
```

AI 辅助可建议，但不能单独覆盖状态。

------------------------------------------------------------------------

# 180. Memory Supersession

只有明确：

``` text
new revision
```

可 supersede 旧 revision。

------------------------------------------------------------------------

# 181. Memory Retention

正式 research memory：

``` text
no hard delete
```

------------------------------------------------------------------------

# 182. Privacy / Sensitive Data

AI Context 不需要：

``` text
API secret
operator password
private credential
```

必须在 assembler 层过滤。

------------------------------------------------------------------------

# 183. Account Data

AI research若需要账户事实：

只给：

``` text
aggregated / non-secret / research-relevant
```

不提供 credential。

------------------------------------------------------------------------

# 184. User/Operator Identity

通常不需要放入 model prompt。

审计在 Session metadata 保存。

------------------------------------------------------------------------

# 185. Prompt Injection Boundary

V1 Context 主要来自：

``` text
QSP structured internal data
```

不是任意互联网文本。

------------------------------------------------------------------------

# 186. Untrusted Text

若未来导入：

``` text
news
external article
social content
```

必须标记：

``` text
UNTRUSTED_EXTERNAL_TEXT
```

并单独防 prompt injection。

不在 11A v1 范围。

------------------------------------------------------------------------

# 187. Tool Policy

V1 AI Research model：

``` text
NO_EXTERNAL_SIDE_EFFECT_TOOLS
```

------------------------------------------------------------------------

# 188. Allowed AI Tools

若启用 function/tool calling，仅可：

``` text
read frozen research context
request specific evidence already authorized
validate structured schema
```

------------------------------------------------------------------------

# 189. Forbidden AI Tools

禁止：

``` text
place order
cancel order
set LiveTradingControl
activate RiskPolicy
promote Champion
approve Promotion
arm ProductionSideEffectGuard
execute shell
write arbitrary SQL
commit code
```

------------------------------------------------------------------------

# 190. Tool Call Audit

如果有 AI tool call：

``` text
AIResearchToolCall
```

必须持久化。

------------------------------------------------------------------------

# 191. Tool Call Fields

``` text
toolCallId
researchSessionId
toolName
argumentsHash
authorized
resultRef
resultHash
startedAt
completedAt
failureCode
```

------------------------------------------------------------------------

# 192. Tool Arguments

可保存 sanitized JSON。

------------------------------------------------------------------------

# 193. No Secret Tool Args

必须 redaction。

------------------------------------------------------------------------

# 194. Research Context Retrieval API

建议：

``` text
BuildResearchContextCommand
GetResearchContextSnapshotQuery
PreviewResearchContextQuery
```

------------------------------------------------------------------------

# 195. AI Session API

建议：

``` text
StartAIResearchSessionCommand
CancelAIResearchSessionCommand
GetAIResearchSessionQuery
ListAIResearchSessionsQuery
RetryAIResearchSessionCommand
```

------------------------------------------------------------------------

# 196. Artifact API

``` text
GetAIResearchArtifactQuery
ListAIResearchArtifactsQuery
ReviewAIResearchArtifactCommand
```

------------------------------------------------------------------------

# 197. Memory API

``` text
CreateResearchMemoryEntryCommand
PublishResearchMemoryRevisionCommand
ContestResearchMemoryCommand
SupersedeResearchMemoryCommand
GetResearchMemoryQuery
SearchResearchMemoryQuery
ListResearchMemoryRevisionsQuery
```

------------------------------------------------------------------------

# 198. Proposal API

``` text
MaterializeCandidateDraftFromAIProposalCommand
MaterializeExperimentDraftFromAIProposalCommand
```

------------------------------------------------------------------------

# 199. Materialization Is Explicit

API 必须要求：

``` text
artifactId
artifactHash
expected review status
```

------------------------------------------------------------------------

# 200. Stale Proposal Protection

如果 base StrategyVersion / schema 已变化：

``` text
materialization rejected
```

------------------------------------------------------------------------

# 201. Proposal Does Not Mutate Base

创建：

``` text
new DRAFT
```

不修改原 StrategyVersion。

------------------------------------------------------------------------

# 202. Candidate Draft Lineage

新 DRAFT 保存：

``` text
sourceAIArtifactId
sourceResearchSessionId
sourceEvidenceSetHash
```

------------------------------------------------------------------------

# 203. Experiment Draft Lineage

同理。

------------------------------------------------------------------------

# 204. Persistence Tables

建议：

``` text
ai_research_session
research_context_snapshot
research_context_item
prompt_template
prompt_template_version
model_configuration_snapshot
ai_request_snapshot
ai_response_snapshot
ai_usage_snapshot
ai_research_artifact
ai_research_claim
ai_evidence_citation
research_question
research_hypothesis
research_memory_entry
research_memory_revision
research_memory_link
research_memory_tag
ai_research_tool_call
ai_artifact_review
ai_research_audit
```

------------------------------------------------------------------------

# 205. Large Payload Storage

大 rendered prompt/raw response 可：

``` text
external artifact/blob reference
```

DB 保存：

``` text
hash + metadata + ref
```

------------------------------------------------------------------------

# 206. PostgreSQL Source

以下 authoritative：

``` text
session metadata
context/evidence lineage
prompt/model version
parsed artifact
memory revisions
reviews
audit
```

------------------------------------------------------------------------

# 207. Vector/Embedding Cache

如使用：

``` text
derived/rebuildable
```

------------------------------------------------------------------------

# 208. Indexes

至少：

``` text
session status / createdAt
artifact type / status
memory type / status
memory strategyId / symbol
tag
research question status
source artifact refs
```

------------------------------------------------------------------------

# 209. No Hard Delete

正式：

``` text
AI sessions
artifacts
memory revisions
reviews
audit
```

不 hard delete。

------------------------------------------------------------------------

# 210. Retention

raw prompt/response 可有 retention。

但：

``` text
hash
parsed structured output
evidence lineage
```

必须长期保留。

------------------------------------------------------------------------

# 211. Research Audit

定义：

``` text
AIResearchAuditRecord
```

------------------------------------------------------------------------

# 212. Audit Actions

至少：

``` text
SESSION_CREATED
CONTEXT_BUILT
MODEL_INVOKED
MODEL_FAILED
RESPONSE_VALIDATED
ARTIFACT_CREATED
ARTIFACT_REVIEWED
MEMORY_PUBLISHED
MEMORY_CONTESTED
MEMORY_SUPERSEDED
CANDIDATE_DRAFT_MATERIALIZED
EXPERIMENT_DRAFT_MATERIALIZED
```

------------------------------------------------------------------------

# 213. Audit Append-Only

不可普通 API 修改。

------------------------------------------------------------------------

# 214. Frontend --- AI Research

新增：

``` text
AI Research
Research Memory
```

------------------------------------------------------------------------

# 215. AI Research Session View

展示：

``` text
purpose
type
status
context hash
evidence count
prompt version
model/config
usage
artifacts
failure
```

------------------------------------------------------------------------

# 216. Evidence Panel

展示：

``` text
source type
source ref
hash
scope
```

------------------------------------------------------------------------

# 217. Claims View

每个 claim：

``` text
type
statement
confidence
evidence citations
validation status
```

------------------------------------------------------------------------

# 218. Fact vs Hypothesis UI

必须明显区分：

``` text
FACT
INTERPRETATION
HYPOTHESIS
RECOMMENDATION
COUNTERFACTUAL
```

------------------------------------------------------------------------

# 219. Candidate Proposal UI

展示：

``` text
base version
changes
rationale
evidence
validation plan
review status
```

------------------------------------------------------------------------

# 220. Materialize Button

只有满足 review/policy 时显示：

``` text
Create DRAFT StrategyVersion
```

------------------------------------------------------------------------

# 221. No Promote Button In AI View

AI 页面不直接提供：

``` text
Promote Champion
Enable Live
```

------------------------------------------------------------------------

# 222. Memory View

展示：

``` text
current revision
history
evidence
scope
confidence
contradictions
links
status
```

------------------------------------------------------------------------

# 223. Memory Search

支持：

``` text
keyword
strategy
symbol
tag
type
status
```

------------------------------------------------------------------------

# 224. AI Cost View

可展示：

``` text
session tokens
daily usage
estimated cost
```

------------------------------------------------------------------------

# 225. Advisory Label

AI 输出必须标识：

``` text
Research advisory — not production execution authority
```

------------------------------------------------------------------------

# 226. SSE

可推送：

``` text
AIResearchSessionUpdated
AIResearchArtifactCreated
ResearchMemoryUpdated
```

------------------------------------------------------------------------

# 227. SSE Is Projection

reload 后 Query API 为 source of truth。

------------------------------------------------------------------------

# 228. Observability Metrics

建议：

``` text
qsp_ai_research_sessions_total{type,status}
qsp_ai_model_invocations_total{provider,result}
qsp_ai_model_latency_seconds{provider}
qsp_ai_input_tokens_total{provider}
qsp_ai_output_tokens_total{provider}
qsp_ai_estimated_cost_total{provider}
qsp_ai_structured_output_invalid_total{provider}
qsp_ai_artifacts_total{type,status}
qsp_research_memory_entries{type,status}
qsp_ai_context_tokens
qsp_ai_context_items
qsp_ai_budget_rejected_total{reason}
```

------------------------------------------------------------------------

# 229. No High Cardinality Tags

禁止：

``` text
sessionId
artifactId
memoryId
strategyVersionId
userId
promptHash
```

------------------------------------------------------------------------

# 230. Alerts

至少：

``` text
AI provider auth failure
AI provider unavailable
structured output invalid spike
AI daily budget exhausted
context builder integrity failure
evidence citation validation failure
memory publication failure
```

------------------------------------------------------------------------

# 231. AI Alerts Do Not Halt Trading

默认：

``` text
AI subsystem failure
≠ Live operational incident
```

除非未来 production strategy 显式依赖 AI（V1 不依赖）。

------------------------------------------------------------------------

# 232. Structured Logs

字段：

``` text
researchSessionId
sessionType
contextHash
promptVersion
modelProvider
modelName
modelConfigHash
artifactType
artifactId
failureCode
usage
```

------------------------------------------------------------------------

# 233. No Prompt Secret Logs

日志不要直接输出完整 prompt/response。

------------------------------------------------------------------------

# 234. Configuration

建议：

``` text
qsp.ai.enabled=false
qsp.ai.research.enabled=false
qsp.ai.provider
qsp.ai.model
qsp.ai.max-context-tokens
qsp.ai.max-output-tokens
qsp.ai.session-timeout
qsp.ai.max-retries
qsp.ai.daily-session-limit
qsp.ai.daily-cost-limit
qsp.ai.raw-response-retention
```

------------------------------------------------------------------------

# 235. Safe Default

正式：

``` text
qsp.ai.enabled=false
```

生产 Live 不依赖 AI 才可安全运行。

------------------------------------------------------------------------

# 236. Research Environment

AI 可先在：

``` text
development/research environment
```

启用。

------------------------------------------------------------------------

# 237. No API Key In Config File

provider secret：

``` text
credentialRef / env / secret provider
```

------------------------------------------------------------------------

# 238. Startup Without AI

如果 AI disabled：

``` text
QSP core starts normally
```

------------------------------------------------------------------------

# 239. Provider Unavailable

不影响：

``` text
market
strategy deterministic runtime
paper/backtest
live trading core
```

------------------------------------------------------------------------

# 240. Test Strategy

必须覆盖：

``` text
context immutability
context hash
evidence lineage
prompt versioning
model config snapshot
request/response snapshot
structured output
citation validation
numeric fact validation
artifact status
hypothesis lifecycle
proposal materialization
memory revision
contradiction
retrieval
budget
provider failure
retry
redaction
module boundaries
PostgreSQL Testcontainers
```

------------------------------------------------------------------------

# 241. Test --- AI Disabled Core Starts

通过。

------------------------------------------------------------------------

# 242. Test --- No Live Dependency

AI provider down，Live deterministic core不受影响。

------------------------------------------------------------------------

# 243. Test --- Context Immutable

invoke 后不能修改。

------------------------------------------------------------------------

# 244. Test --- Context Hash Deterministic

相同 semantic items hash 相同。

------------------------------------------------------------------------

# 245. Test --- Context Hash Excludes Metadata

UUID/createdAt 不影响。

------------------------------------------------------------------------

# 246. Test --- Evidence Set Hash Ordering

canonical stable。

------------------------------------------------------------------------

# 247. Test --- Missing Required Evidence

Context build rejected/NOT_READY。

------------------------------------------------------------------------

# 248. Test --- Mutable Run Not Formal Evidence

RUNNING Experiment 不进入 formal context。

------------------------------------------------------------------------

# 249. Test --- Failed Run As Failure Evidence

可作为 FAILURE_MODE，不作 performance result。

------------------------------------------------------------------------

# 250. Test --- Prompt Immutable

ACTIVE 不能改。

------------------------------------------------------------------------

# 251. Test --- Prompt Version

修改产生新 version/hash。

------------------------------------------------------------------------

# 252. Test --- Prompt Boundaries Present

ACTIVE prompt缺少禁止 production action语义则 validation fail。

------------------------------------------------------------------------

# 253. Test --- Model Config Hash

deterministic。

------------------------------------------------------------------------

# 254. Test --- Seed Optional

无 seed 仍可运行。

------------------------------------------------------------------------

# 255. Test --- Request Hash

context/prompt/model改变 hash 改变。

------------------------------------------------------------------------

# 256. Test --- Response Hash

parsed output deterministic hash。

------------------------------------------------------------------------

# 257. Test --- Raw Response Redacted

secret fixture 不落库。

------------------------------------------------------------------------

# 258. Test --- Structured Output Required

纯 prose 不通过 formal artifact validation。

------------------------------------------------------------------------

# 259. Test --- Fact Claim Needs Evidence

无 citation rejected。

------------------------------------------------------------------------

# 260. Test --- Fabricated Evidence Ref

rejected。

------------------------------------------------------------------------

# 261. Test --- Interpretation Labeled

不能当 FACTUAL_SUMMARY。

------------------------------------------------------------------------

# 262. Test --- Counterfactual Labeled

不能当 observed result。

------------------------------------------------------------------------

# 263. Test --- Numeric Metric Match

AI 声称 metric 与 evidence不一致 → invalid claim。

------------------------------------------------------------------------

# 264. Test --- No AI Authoritative Metric Creation

缺失 metric不能由模型补成正式值。

------------------------------------------------------------------------

# 265. Test --- Hypothesis Starts Proposed

AI 不能直接 SUPPORTED。

------------------------------------------------------------------------

# 266. Test --- Contradicting Evidence Preserved

通过。

------------------------------------------------------------------------

# 267. Test --- Experiment Proposal Not Experiment

仅 proposal。

------------------------------------------------------------------------

# 268. Test --- Candidate Proposal Not StrategyVersion

仅 proposal。

------------------------------------------------------------------------

# 269. Test --- Candidate Materialization Draft Only

只能创建 DRAFT。

------------------------------------------------------------------------

# 270. Test --- No Direct Candidate

AI不能创建 CANDIDATE。

------------------------------------------------------------------------

# 271. Test --- No Direct Shadow

AI不能创建 SHADOW。

------------------------------------------------------------------------

# 272. Test --- No Champion

AI不能创建/切换 CHAMPION。

------------------------------------------------------------------------

# 273. Test --- No Promotion Approval

无 API/path。

------------------------------------------------------------------------

# 274. Test --- No Live Enable

无 API/path。

------------------------------------------------------------------------

# 275. Test --- No Risk Activation

无 API/path。

------------------------------------------------------------------------

# 276. Test --- No Side Effect Guard Arm

无 API/path。

------------------------------------------------------------------------

# 277. Test --- Proposal Validation Unsupported Indicator

拒绝。

------------------------------------------------------------------------

# 278. Test --- Proposal Does Not Mutate Base

base hash不变。

------------------------------------------------------------------------

# 279. Test --- Draft Lineage

source artifact/session/evidence hash保存。

------------------------------------------------------------------------

# 280. Test --- Stale Proposal

base已变化时 materialization rejected。

------------------------------------------------------------------------

# 281. Test --- Memory Revision Immutable

旧 revision 不改。

------------------------------------------------------------------------

# 282. Test --- Memory Supersession

新 revision关联旧 revision。

------------------------------------------------------------------------

# 283. Test --- Memory Contradiction

CONTESTED正确。

------------------------------------------------------------------------

# 284. Test --- Memory Scope

BTC 15m evidence不变成 global scope。

------------------------------------------------------------------------

# 285. Test --- Memory Creator

AI/HUMAN/SYSTEM可区分。

------------------------------------------------------------------------

# 286. Test --- Memory Provenance

可追溯到 artifact/evidence。

------------------------------------------------------------------------

# 287. Test --- Vector Index Loss

authoritative memory不丢。

------------------------------------------------------------------------

# 288. Test --- Search Structured Filter

strategy/symbol/tag/type/status正确。

------------------------------------------------------------------------

# 289. Test --- Context Retrieval Budget

不超 max context token policy。

------------------------------------------------------------------------

# 290. Test --- Required Evidence Priority

overflow 时 required facts保留。

------------------------------------------------------------------------

# 291. Test --- Contradicting Evidence Priority

冲突证据不被优先丢弃。

------------------------------------------------------------------------

# 292. Test --- Summary Preserves Source Hash

通过。

------------------------------------------------------------------------

# 293. Test --- Recursive AI Provenance

AI summary仍能追溯 original evidence。

------------------------------------------------------------------------

# 294. Test --- Sample Determinism

相同 selector version/input同 samples。

------------------------------------------------------------------------

# 295. Test --- Sampling Policy Visible

context中有 selector metadata。

------------------------------------------------------------------------

# 296. Test --- Provider Timeout Retry

bounded。

------------------------------------------------------------------------

# 297. Test --- Invalid Output Repair Retry

bounded。

------------------------------------------------------------------------

# 298. Test --- No Infinite Loop

严格限制。

------------------------------------------------------------------------

# 299. Test --- Auth Failure

Session FAILED，core unaffected。

------------------------------------------------------------------------

# 300. Test --- Budget Limit

新 AI session rejected，core unaffected。

------------------------------------------------------------------------

# 301. Test --- Same Request Idempotency

UI retry不重复创建。

------------------------------------------------------------------------

# 302. Test --- Intentional Rerun New Session

允许。

------------------------------------------------------------------------

# 303. Test --- Session Hash Not Unique

同输入可多 session。

------------------------------------------------------------------------

# 304. Test --- Review Approve Not Promotion

artifact review后 Champion不变。

------------------------------------------------------------------------

# 305. Test --- Memory Publication Policy

invalid citation不能发布。

------------------------------------------------------------------------

# 306. Test --- Tool Policy

forbidden side-effect tools不可用。

------------------------------------------------------------------------

# 307. Test --- Tool Call Audit

allowed read tool调用有记录。

------------------------------------------------------------------------

# 308. Test --- No Arbitrary SQL

AI tool registry无此能力。

------------------------------------------------------------------------

# 309. Test --- No Shell

AI tool registry无shell。

------------------------------------------------------------------------

# 310. Test --- No Secret Prompt

context assembler过滤。

------------------------------------------------------------------------

# 311. Test --- Account Data Sanitized

无credential。

------------------------------------------------------------------------

# 312. Test --- AI Failure Alert

不触发 Live Kill Switch。

------------------------------------------------------------------------

# 313. Test --- SSE Reload

query source of truth。

------------------------------------------------------------------------

# 314. Test --- Metrics Cardinality

无高基数 IDs。

------------------------------------------------------------------------

# 315. Architecture Tests

必须断言：

``` text
ai module does not depend on trading.internal
ai module does not depend on strategy.internal
ai module does not depend on portfolio.internal
ai module has no LiveExecutionGateway dependency
ai module has no Promotion approval command dependency
ai module has no LiveTradingControl mutation dependency
ai module has no RiskPolicy activation dependency
AIModelGateway is provider-neutral
Spring AI/provider DTO stays infrastructure
deterministic StrategyRuntime does not depend on AIModelGateway
Backtest Runner does not depend on AIModelGateway
Shadow execution does not call AIModelGateway online
```

------------------------------------------------------------------------

# 316. PostgreSQL Testcontainers

覆盖：

``` text
session persistence
context immutability
prompt version uniqueness
model config snapshot
artifact persistence
claim/citation foreign keys
memory revision uniqueness
memory supersession
memory links
review persistence
audit append-only
request idempotency
candidate draft lineage
```

------------------------------------------------------------------------

# 317. Performance

AI 不是热交易路径。

要求：

``` text
async/off critical path
bounded executor
bounded context
bounded concurrent sessions
no unbounded DB loading
no full historical dataset dump into prompt
```

------------------------------------------------------------------------

# 318. Large Evidence

历史 Kline 不直接塞模型。

优先：

``` text
metrics
samples
summaries
references
```

------------------------------------------------------------------------

# 319. Context Query N+1

必须避免：

``` text
each evidence ref → separate DB query
```

批量读取。

------------------------------------------------------------------------

# 320. Model Concurrency

配置：

``` text
max concurrent research sessions
```

------------------------------------------------------------------------

# 321. Cancellation

Session 在：

``` text
CREATED/CONTEXT_BUILDING/READY
```

可安全取消。

已发 provider request：

``` text
best-effort cancellation
```

但 late response 仍可审计。

------------------------------------------------------------------------

# 322. Late Response After Cancel

不得自动 publish artifact。

可保存：

``` text
late response audit
```

------------------------------------------------------------------------

# 323. Implementation Tasks

## Task 1 --- AI Research Domain

实现：

``` text
AIResearchSession
ResearchContextSnapshot
ResearchContextItem
ResearchEvidenceRef
```

## Task 2 --- Context Policy / Builder

实现：

``` text
ResearchContextPolicy
ResearchContextBuilder
context budget
evidence hashing
```

## Task 3 --- Prompt Versioning

实现：

``` text
PromptTemplate
PromptTemplateVersion
prompt validation
prompt hash
```

## Task 4 --- Model Configuration

实现：

``` text
ModelProviderRef
ModelConfigurationSnapshot
config hash
```

## Task 5 --- AI Gateway

实现 provider-neutral：

``` text
AIModelGateway
```

基础 adapter 可使用 Spring AI。

## Task 6 --- Request / Response Audit

实现：

``` text
AIRequestSnapshot
AIResponseSnapshot
AIUsageSnapshot
```

## Task 7 --- Structured Output

实现 schema validation：

``` text
AIResearchOutput
ResearchClaim
EvidenceCitation
```

## Task 8 --- Evidence Validation

实现：

``` text
citation exists
source hash match
numeric field verification
claim type rules
```

## Task 9 --- Research Artifact

实现：

``` text
AIResearchArtifact
artifact status
artifact hash
```

## Task 10 --- Hypothesis

实现：

``` text
ResearchHypothesis
status lifecycle
contradicting evidence
```

## Task 11 --- Proposals

实现：

``` text
ExperimentProposal
CandidateStrategyProposal
```

## Task 12 --- Controlled Materialization

实现：

``` text
AIProposalValidationService
MaterializeCandidateDraft...
MaterializeExperimentDraft...
```

只创建 DRAFT。

## Task 13 --- Research Question

实现 query/status lifecycle。

## Task 14 --- Research Memory

实现：

``` text
ResearchMemoryEntry
ResearchMemoryRevision
ResearchMemoryLink
tags
scope
confidence
```

## Task 15 --- Memory Publication

实现：

``` text
MemoryPublicationPolicy
review requirement
contradiction/supersession
```

## Task 16 --- Retrieval

实现 deterministic structured retrieval。

V1 不强制 vector DB。

## Task 17 --- Sampling

实现：

``` text
ResearchSampleSelector
versioned deterministic samples
```

## Task 18 --- Budget / Retry

实现：

``` text
AIResearchBudgetPolicy
bounded retry
bounded repair retry
```

## Task 19 --- AI Tool Policy

如果启用 tool call：

``` text
read-only allowlist
audit
no side effects
```

## Task 20 --- Persistence

Flyway + jOOQ 实现 204 节。

## Task 21 --- Public API

实现 194～203 节。

## Task 22 --- Frontend

实现：

``` text
AI Research
claims/evidence
candidate proposals
Research Memory
review
usage
```

## Task 23 --- Observability

实现 metrics/alerts/logs。

## Task 24 --- Tests

完成 240～316 节。

------------------------------------------------------------------------

# 324. Acceptance Criteria

完成后必须满足：

1.  AI Research Output 与 StrategyDecision 分离。
2.  AI Research Output 与 TradingIntent 分离。
3.  AI Research Output 与 Promotion Approval 分离。
4.  AI Research Output 与 Champion Switch 分离。
5.  AI Research Output 与 Live Enable 分离。
6.  AI Research Output 与 RiskPolicy Activation 分离。
7.  AI Research Output 与 Production Acceptance 分离。
8.  Research Memory 不是隐藏生产状态。
9.  LLM prose 不是 authoritative metric。
10. factual claim 必须引用 evidence。
11. authoritative numeric fact 来自 QSP calculator/data。
12. AI suggestion 必须 typed proposal。
13. production deterministic path 不调用 LLM。
14. backtest decision path 不调用 online LLM。
15. AI context per session immutable。
16. prompt versioned。
17. model config snapshot versioned。
18. AI failure 不损坏 research facts。
19. AI unavailable 不停止 core。
20. Research Memory 保留 provenance。
21. Research Memory 不覆盖历史 conclusion。
22. PostgreSQL 是 AI metadata/memory source of truth。
23. vector index derived/rebuildable。
24. AIResearchSession 完成。
25. session type 完成。
26. session status 完成。
27. COMPLETED 不代表结论正确。
28. FAILED taxonomy 完成。
29. ResearchContextSnapshot 完成。
30. invocation 开始后 Context immutable。
31. ContextItem typed。
32. Context facts structured。
33. mutable entity ref必须带 hash。
34. ResearchEvidenceRef 完成。
35. evidence sourceHash 保存。
36. evidenceSetHash canonical。
37. contextHash canonical。
38. context policy versioned。
39. no hidden context。
40. AI 不 direct SQL production DB。
41. AI 不 direct private exchange。
42. PromptTemplate/Version 完成。
43. ACTIVE prompt immutable。
44. prompt hash完成。
45. prompt包含production boundary instruction。
46. AIModelGateway provider-neutral。
47. provider DTO不泄露 domain/application。
48. Spring AI只在适配层。
49. ModelProviderRef 完成。
50. ModelConfigurationSnapshot 完成。
51. temperature等参数可审计。
52. seed可选。 53.不宣称LLM完全deterministic。
53. model revision可保存。
54. AIRequestSnapshot完成。
55. rendered prompt hash完成。
56. prompt持久化有redaction/retention。
57. AIResponseSnapshot完成。
58. raw response可审计。
59. raw response无secret。
60. usage snapshot完成。
61. token/cost不改变research conclusion。
62. AI budget policy完成。
63. budget exhausted只拒绝AI session。
64. no AI in Kline trading path。
65. no AI in Backtest deterministic path。
66. OptionalAISnapshot只能用frozen artifact。
67. AIResearchArtifact完成。
68. artifact types完整。
69. artifact status完整。
70. DRAFT初始语义明确。
71. VALIDATED不代表策略盈利。
72. structured output required。
73. output envelope完成。
74. ResearchClaim完成。
75. claim types完整。
76. FACTUAL_SUMMARY必须有evidence。
77. INTERPRETATION明确标记。
78. HYPOTHESIS可证伪。
79. RECOMMENDATION有validation path。
80. COUNTERFACTUAL标记非观察事实。
81. confidence不当统计概率。
82. AI不能创建权威metric。
83. numeric fact validation完成。
84. derived calculation有标签。
85. EvidenceCitation完成。
86. fabricated evidence ref拒绝。
87. citation只允许context evidence。
88. ResearchHypothesis完成。
89. hypothesis status完整。
90. AI只能提出PROPOSED。
91. supporting/contradicting evidence都保留。
92. ExperimentProposal完成。
93. proposal不等于Experiment。
94. AI不能创建RUNNING Experiment。
95. CandidateStrategyProposal完成。
96. candidate proposal不等于StrategyVersion。
97. AI proposal只能materialize DRAFT。
98. AI不能创建CANDIDATE。
99. AI不能创建SHADOW。
100. AI不能创建CHAMPION。
101. proposal validation service完成。
102. unsupported definition拒绝。
103. AI不能直接写production code。
104. code suggestion仅research text。
105. ResearchQuestion完成。
106. question status完整。
107. Research Memory不是chat dump。
108. ResearchMemoryEntry完成。
109. memory types完整。
110. ResearchMemoryRevision append-only。
111. memory revision immutable。
112. historical memory不重写。
113. memory status完整。
114. CONTESTED语义明确。
115. confidence结合evidence。
116. validity scope保存。 118.不做global overgeneralization。
117. ResearchMemoryLink完成。
118. link types完整。
119. vector store不是authority。
120. vector index可重建。
121. V1不强制外部vector DB。
122. PostgreSQL structured/full-text search可用。
123. embedding若使用需版本化。
124. ResearchMemoryRetriever完成。
125. retrieval输入typed。
126. retrieval输出带relevance evidence。
127. deterministic-first ranking。 130.无LLM无限自取上下文。
128. memory context count受policy限制。
129. context token budget完成。
130. overflow优先保留authoritative facts。
131. contradictory evidence高优先级。
132. summary保留sourceRef/sourceHash。
133. summary不替代original evidence。
134. AI summarizer有独立session/audit。
135. recursive provenance完整。
136. no provenance collapse。
137. ResearchFinding完成。
138. evidence quality dimensions结构化。
139. AI不输出权威winner score。
140. ResearchRecommendation完成。
141. recommendation action types完成。
142. recommendation不自动执行。
143. counterfactual明确标记。
144. counterfactual必须经actual experiment后才成为measured evidence。
145. Post-run analysis只用完成事实。
146. mutable RUNNING result不作formal evidence。
147. failed run可作failure evidence。
148. trade sample不全量塞prompt。
149. deterministic sample selector完成。
150. samples可复现。
151. sample policy可见。
152. model retry bounded。
153. structured repair retry bounded。 157.无infinite self-correction。
154. provider failure taxonomy完成。
155. provider failure只fail AI session。
156. content filter不绕过。
157. requestId idempotency完成。
158. intentional rerun生成new session。
159. sessionHash不作unique key。
160. responseHash完成。 165.可比较重复session输出。
     166.不声称LLM文本复现。
161. Human Review支持。
162. review approve不等于promotion。
163. candidate materialization可要求review。
164. MemoryPublicationPolicy完成。
165. invalid evidence不能publish memory。
166. deterministic system memory可直接创建。
167. memory creator可区分SYSTEM/HUMAN/AI。
168. AI memory保留session provenance。
169. ResearchDecision与StrategyDecision分离。
170. contradiction link完成。
171. automatic contest detection可规则化。
172. supersession只通过new revision。
173. research memory no hard delete。
174. prompt/context过滤secret。
175. account research data无credential。
176. operator identity不必进prompt。
177. untrusted external text不在V1。
178. AI tool policy无external side effects。
179. allowed AI tools read-only。 186.禁止order/cancel/live
     control等tool。 187.禁止shell。 188.禁止arbitrary SQL。
180. tool call audit完成。
181. tool args redacted。
182. Context API完成。
183. AI Session API完成。
184. Artifact API完成。
185. Memory API完成。
186. Proposal materialization API完成。
187. materialization要求artifact hash/review状态。
188. stale proposal保护。
189. materialization不修改base。
190. candidate draft lineage保存。
191. experiment draft lineage保存。
192. persistence tables完成。 202.大payload可外部ref。
193. authoritative metadata在PostgreSQL。
194. indexes完成。
195. no hard delete正式记录。
196. raw payload retention可配置。
197. hashes/parsed output/provenance长期保存。
198. AIResearchAuditRecord完成。
199. audit actions完整。
200. audit append-only。
201. frontend AI Research完成。
202. Session view完成。
203. Evidence panel完成。
204. Claims view完成。
205. fact/hypothesis UI区分。
206. Candidate Proposal view完成。
207. Materialize Draft按钮受policy限制。
208. AI View无Promote Champion按钮。
209. AI View无Enable Live按钮。
210. Memory view完成。
211. Memory search完成。
212. AI usage/cost view可用。
213. advisory label完成。
214. SSE完成。
215. SSE不是source of truth。
216. metrics完成。
217. metrics无高基数IDs。
218. alerts完成。
219. AI alert不触发Live kill。
220. structured logs完成。
221. logs不输出完整secret prompt。
222. qsp.ai.enabled默认false。
223. core不依赖AI启用。
224. provider secret不进config。
225. provider unavailable不影响core。
226. AI Disabled Core Starts Test通过。
227. No Live Dependency Test通过。
228. Context Immutable Test通过。
229. Context Hash Deterministic Test通过。
230. Context Hash Metadata Test通过。
231. Evidence Set Hash Test通过。
232. Missing Required Evidence Test通过。
233. Mutable Run Evidence Test通过。
234. Failed Run Evidence Test通过。
235. Prompt Immutable Test通过。
236. Prompt Version Test通过。
237. Prompt Boundary Test通过。
238. Model Config Hash Test通过。
239. Seed Optional Test通过。
240. Request Hash Test通过。
241. Response Hash Test通过。
242. Raw Response Redaction Test通过。
243. Structured Output Test通过。
244. Fact Claim Evidence Test通过。
245. Fabricated Evidence Test通过。
246. Interpretation Label Test通过。
247. Counterfactual Label Test通过。
248. Numeric Metric Match Test通过。
249. No Authoritative Metric Creation Test通过。
250. Hypothesis Proposed Test通过。
251. Contradicting Evidence Test通过。
252. Experiment Proposal Test通过。
253. Candidate Proposal Test通过。
254. Candidate Draft Only Test通过。
255. No Direct Candidate Test通过。
256. No Direct Shadow Test通过。
257. No Champion Test通过。
258. No Promotion Approval Test通过。
259. No Live Enable Test通过。
260. No Risk Activation Test通过。
261. No Side Effect Guard Arm Test通过。
262. Proposal Unsupported Indicator Test通过。
263. Proposal Base Immutable Test通过。
264. Draft Lineage Test通过。
265. Stale Proposal Test通过。
266. Memory Revision Immutable Test通过。
267. Memory Supersession Test通过。
268. Memory Contradiction Test通过。
269. Memory Scope Test通过。
270. Memory Creator Test通过。
271. Memory Provenance Test通过。
272. Vector Index Loss Test通过。
273. Search Structured Filter Test通过。
274. Context Retrieval Budget Test通过。
275. Required Evidence Priority Test通过。
276. Contradicting Evidence Priority Test通过。
277. Summary Source Hash Test通过。
278. Recursive Provenance Test通过。
279. Sample Determinism Test通过。
280. Sampling Policy Visible Test通过。
281. Provider Timeout Retry Test通过。
282. Invalid Output Repair Retry Test通过。
283. No Infinite Loop Test通过。
284. Auth Failure Test通过。
285. Budget Limit Test通过。
286. Same Request Idempotency Test通过。
287. Intentional Rerun Test通过。
288. Session Hash Not Unique Test通过。
289. Review Not Promotion Test通过。
290. Memory Publication Test通过。
291. Tool Policy Test通过。
292. Tool Call Audit Test通过。
293. No Arbitrary SQL Test通过。
294. No Shell Test通过。
295. No Secret Prompt Test通过。
296. Account Data Sanitized Test通过。
297. AI Failure Alert Test通过。
298. SSE Reload Test通过。
299. Metrics Cardinality Test通过。
300. Architecture Tests通过。
301. PostgreSQL Testcontainers Tests通过。
302. bounded context/performance tests通过。
303. `mvn test`通过。
304. `mvn verify`通过。

------------------------------------------------------------------------

# 325. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

AI Research Session:
- types:
- lifecycle:
- idempotency:
- hashes:

Research Context:
- policy:
- item types:
- evidence refs:
- context hash:
- token budget:
- sampling:
- redaction:

Prompt:
- template:
- versioning:
- boundary validation:
- prompt hash:

Model:
- provider abstraction:
- Spring AI adapter:
- model config:
- usage:
- retries:
- failure taxonomy:

Structured Output:
- schema:
- claims:
- evidence citations:
- numeric validation:
- artifact validation:

Artifacts:
- types:
- status:
- review:
- hashes:

Hypotheses:
- lifecycle:
- supporting/contradicting evidence:

Proposals:
- experiment proposal:
- candidate strategy proposal:
- controlled DRAFT materialization:
- stale proposal protection:

Research Memory:
- entry:
- revisions:
- scope:
- confidence:
- contradictions:
- links:
- retrieval:
- provenance:

AI Safety:
- no trading:
- no promotion:
- no Live control:
- no risk activation:
- no production side effects:
- tool allowlist:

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
- autonomous multi-agent research
- unrestricted external web research
- AI code commit/deployment
- AI direct production mutation
- online AI in Live decision path
- fine tuning
- custom model training
- autonomous candidate promotion
- autonomous risk policy changes
- vector database scaling

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 326. Final Constraint

QSP AI Research 必须始终遵循：

``` text
authoritative research facts
→ frozen ResearchContextSnapshot
→ versioned Prompt
→ frozen ModelConfig
→ AI invocation
→ structured output
→ evidence validation
→ research artifact
→ optional human review
→ research memory
→ future research
```

绝不：

``` text
LLM says BUY
→ TradingIntent
```

绝不：

``` text
LLM says candidate is best
→ Champion
```

绝不：

``` text
LLM says enable Live
→ LiveTradingControl ENABLED
```

绝不：

``` text
LLM says risk is safe
→ loosen RiskPolicy
```

绝不：

``` text
LLM says metric = X
→ write authoritative metric X
```

绝不：

``` text
LLM produces Strategy config
→ overwrite current StrategyVersion
```

绝不：

``` text
LLM memory
→ overwrite contradictory historical evidence
```

绝不：

``` text
AI unavailable
→ stop QSP trading core
```

必须始终成立：

``` text
QSP calculators
= numeric authority

Backtest / Walk-Forward / Shadow
= empirical research authority

Promotion Evidence
= strategy-governance evidence

ResearchContextSnapshot
= exact facts shown to AI

PromptTemplateVersion
= exact research instruction

ModelConfigurationSnapshot
= exact model invocation configuration

AIResearchArtifact
= model-generated research interpretation/proposal

ResearchMemory
= provenance-preserving research knowledge

CandidateStrategyProposal
= proposal only

DRAFT StrategyVersion
= controlled materialization target

Champion
= deterministic evidence + human governance

Live Execution
= completely outside AI authority
```

只有当 QSP 能回答：

``` text
这次 AI 研究看到了哪些精确 evidence？
这些 evidence 的 hash 是什么？
使用了哪个 Prompt 版本？
使用了哪个 Model / config？
模型返回了哪些 claims？
每个事实 claim 引用了什么 evidence？
哪些内容是 interpretation？
哪些内容只是 hypothesis？
哪些内容是 counterfactual？
哪些 metric 是 QSP 实际计算的？
AI 是否提出 Candidate？
这个 Candidate 是否只被 materialize 成 DRAFT？
谁审阅了这个 artifact？
这条 Research Memory 来自哪个 Session？
它基于哪些 Backtest / Walk-Forward / Shadow evidence？
有没有后续 evidence 与它冲突？
旧结论是否仍可追溯？
模型不可用时为什么不会影响真实交易？
AI 为什么无法调用真实订单、Champion、RiskPolicy 或 Live Control？
```

QSP 才具备把 AI
引入量化研究流程、同时不破坏确定性交易与生产治理边界的基础。
