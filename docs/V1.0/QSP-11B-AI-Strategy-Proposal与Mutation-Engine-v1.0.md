# QSP-11B AI Strategy Proposal 与 Mutation Engine v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Capability**: AI Strategy Proposal / Deterministic Strategy Mutation
> / Candidate Draft Materialization\
> **Primary Modules**: `evolution`, `ai`, `research`, `strategy`,
> `experiment`\
> **Backend**: `unx`\
> **Frontend**: `unm`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-04A-Strategy-Runtime核心模型-v1.0.md` -
> `QSP-04B-Indicator可插拔计算框架-v1.0.md` -
> `QSP-04C-Signal与Signal-Edge-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md` -
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md` -
> `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md` -
> `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md` -
> `QSP-10A-Promotion-Gate与Champion生命周期-v1.0.md` -
> `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

11A 已经固定：

``` text
AI
= research interpretation / hypothesis / proposal

QSP deterministic research stack
= empirical authority

Production governance
= outside AI authority
```

11B 正式回答：

``` text
当 AI 提出一个 Strategy Candidate 建议后，
QSP 如何把这个“研究建议”
转换为一个严格受控、可验证、可复现的 Strategy Mutation Plan，
再由确定性的 Mutation Engine
从 immutable Base StrategyVersion
生成 immutable lineage 下的新 DRAFT StrategyVersion？
```

正式链路：

``` text
AIResearchArtifact
  CANDIDATE_STRATEGY_PROPOSAL
→ CandidateStrategyProposal
→ StrategyMutationPolicyVersion
→ StrategyMutationPlan
→ deterministic validation
→ StrategyMutationEngine
→ MutationApplicationResult
→ semantic validation
→ CreateDerivedStrategyDraft
→ DRAFT StrategyVersion
→ Candidate freeze
→ Backtest
→ Walk-Forward
→ Shadow
→ Promotion Gate
```

范围型研究建议：

``` text
AI Experiment Proposal
→ typed ParameterSpace
→ Experiment DRAFT
```

而不是：

``` text
AI range proposal
→ hundreds/thousands of StrategyVersion drafts
```

核心原则：

> **AI 决定"建议研究哪些变化"；Mutation Engine
> 决定"这些变化能否被确定性、合法地应用"；Strategy
> 模块决定"是否能形成合法 DRAFT"；后续 Backtest/Walk-Forward/Shadow
> 才决定"该候选是否值得继续"。**

------------------------------------------------------------------------

# 2. Core Invariants

必须永久成立：

``` text
AI Proposal
≠ Mutation Plan

Mutation Plan
≠ StrategyVersion

Mutation Result
≠ Candidate validation

DRAFT StrategyVersion
≠ CANDIDATE

DRAFT StrategyVersion
≠ SHADOW

DRAFT StrategyVersion
≠ CHAMPION

Mutation
≠ Promotion

Mutation
≠ Experiment result

Mutation
≠ Live configuration change

Mutation
≠ Risk policy change

Mutation
≠ Execution policy change

Mutation Engine
must be deterministic

Mutation Engine
must be I/O-free

Mutation Engine
must not call AI

Mutation Engine
must not call DB

Mutation Engine
must not call Binance

Mutation Engine
must not call wall clock

Mutation Engine
must not mutate Base StrategyVersion

Mutation Engine
must not mutate existing Position

Mutation Engine
must not mutate Champion

Mutation Engine
must not generate Java/source code

all mutations
must use typed allowlisted operations

all mutation targets
must be schema-valid

all AI-sourced plans
must retain evidence lineage

same base + same plan + same policy + same engine version
→ same semantic mutation result

PostgreSQL
= mutation metadata and lineage source of truth
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
CandidateStrategyProposal contract
StrategyMutationProposal
StrategyMutationPolicy
StrategyMutationPolicyVersion
MutationSourceType
MutationIntent
MutationOperation
MutationOperationType
MutationTargetRef
typed mutation values
mutation allowlist
parameter bounds
structural mutation bounds
mutation budget
MutationPlan
MutationPlanValidation
MutationConflict
MutationCompatibilityReport
StrategyMutationEngine
MutationApplicationResult
semantic result hashing
no-op detection
duplicate-result detection
StrategyVersion lineage
DRAFT materialization
AI proposal review dependency
human proposal support
experiment-range routing
indicator mutation
signal mutation
exit mutation
strategy config mutation
warm-up compatibility
runtime compatibility
idempotency
persistence
Public API
frontend
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

V1 不实现：

``` text
genetic algorithms
population-based evolution
crossover
random mutation
mutation probability
neural architecture search
reinforcement learning
Bayesian optimization
automatic hyperparameter optimization
automatic candidate ranking
automatic candidate promotion
automatic Champion replacement
automatic Shadow admission
automatic Live activation
AI-generated Java code execution
AI-generated SQL execution
AI plugin installation
runtime class generation
Groovy/JavaScript/SpEL mutation scripts
arbitrary JSON Patch
arbitrary reflection mutation
direct production DB mutation
automatic strategy source-code commit
automatic Git push
automatic PR merge
multi-agent mutation swarm
```

这些能力如未来需要，必须另行规格化。

------------------------------------------------------------------------

# 5. Module Ownership

推荐正式所有权：

``` text
ai
└── AIResearchArtifact / CandidateStrategyProposal source

research
└── evidence / research review / research question

evolution
├── MutationPolicy
├── MutationPlan
├── MutationEngine
├── MutationApplication
└── StrategyVersion lineage

strategy
└── authoritative Strategy / StrategyVersion / definitions / validators

experiment
└── ParameterSpace / Experiment DRAFT / candidate evaluation
```

------------------------------------------------------------------------

# 6. Why Evolution Owns Mutation

Mutation 是：

``` text
Strategy evolution workflow
```

不是：

``` text
AI provider capability
```

因此不能把核心 Mutation Engine 放在：

``` text
ai.internal
```

------------------------------------------------------------------------

# 7. Dependency Direction

推荐：

``` text
evolution → ai.api
evolution → research.api
evolution → strategy.api
evolution → experiment.api
```

禁止：

``` text
strategy → ai.internal
strategy → evolution.internal
```

------------------------------------------------------------------------

# 8. AI Research Artifact Prerequisite

AI 来源必须是：

``` text
AIResearchArtifact.artifactType
=
CANDIDATE_STRATEGY_PROPOSAL
```

------------------------------------------------------------------------

# 9. Artifact Status Prerequisite

默认：

``` text
VALIDATED
```

并满足 11A：

``` text
human review policy
```

------------------------------------------------------------------------

# 10. Review Requirement

V1 production-like research workflow 推荐：

``` text
reviewStatus = APPROVED
```

之后才允许 materialize MutationPlan。

------------------------------------------------------------------------

# 11. Review Is Not Candidate Approval

Human review 只表示：

``` text
该 Proposal 值得进入确定性研究流程
```

不表示：

``` text
该策略值得成为 CANDIDATE/CHAMPION
```

------------------------------------------------------------------------

# 12. CandidateStrategyProposal

沿用并细化 11A：

``` text
CandidateStrategyProposal
├── proposalId
├── sourceArtifactId
├── sourceArtifactHash
├── sourceResearchSessionId
├── sourceEvidenceSetHash
├── baseStrategyId
├── baseStrategyVersionId
├── baseDefinitionHash
├── baseConfigHash
├── mutationIntent
├── proposedChanges
├── rationale
├── evidenceRefs
├── expectedTradeoffs
├── validationPlan
├── proposalSchemaVersion
└── proposalHash
```

------------------------------------------------------------------------

# 13. Proposal Is Immutable

从 AI artifact 解析并验证后：

``` text
CandidateStrategyProposal
```

不可原地修改。

修改研究建议：

``` text
new artifact / new proposal
```

------------------------------------------------------------------------

# 14. Mutation Intent

V1：

``` text
SINGLE_CANDIDATE
PARAMETER_SPACE
STRUCTURAL_VARIANT
```

------------------------------------------------------------------------

# 15. SINGLE_CANDIDATE

表示：

``` text
所有 proposed target values 都是具体值
```

可生成：

``` text
one StrategyMutationPlan
```

------------------------------------------------------------------------

# 16. PARAMETER_SPACE

表示：

``` text
range / set / grid
```

必须路由：

``` text
Experiment DRAFT
```

不使用 Mutation Engine 批量 materialize StrategyVersion。

------------------------------------------------------------------------

# 17. STRUCTURAL_VARIANT

表示：

``` text
indicator requirement / signal composition / exit mode
```

发生有限结构变化。

仍生成：

``` text
one concrete DRAFT candidate per proposal
```

------------------------------------------------------------------------

# 18. No Hidden Range in Single Candidate

例如：

``` text
RSI threshold = 60..70
```

不能伪装为：

``` text
SINGLE_CANDIDATE
```

必须：

``` text
PARAMETER_SPACE
```

------------------------------------------------------------------------

# 19. Why Separate Parameter Space

07A 已正式定义：

``` text
typed Parameter Space
deterministic candidate generation
candidate count guard
uniform research conditions
```

11B 不复制它。

------------------------------------------------------------------------

# 20. StrategyMutationProposal

`CandidateStrategyProposal` 进入 Evolution 后形成：

``` text
StrategyMutationProposal
├── mutationProposalId
├── sourceType
├── sourceRef
├── sourceHash
├── baseStrategyVersionRef
├── mutationIntent
├── proposedOperations
├── evidenceRefs
├── rationale
├── status
├── proposalHash
└── createdAt
```

------------------------------------------------------------------------

# 21. Mutation Source Type

``` text
AI_ARTIFACT
HUMAN_RESEARCH
SYSTEM_RESEARCH
```

------------------------------------------------------------------------

# 22. Human Proposals

Mutation Engine 是通用确定性能力。

因此允许：

``` text
human researcher
```

使用同一 typed mutation pipeline。

------------------------------------------------------------------------

# 23. AI-Specific Lineage

若：

``` text
sourceType = AI_ARTIFACT
```

必须保存：

``` text
sourceArtifactId
researchSessionId
evidenceSetHash
```

------------------------------------------------------------------------

# 24. Proposal Status

``` text
PROPOSED
VALIDATING
VALID
INVALID
SUPERSEDED
MATERIALIZED
```

------------------------------------------------------------------------

# 25. Proposal VALID

仅表示：

``` text
proposal schema
base identity
operation types
evidence lineage
```

基本合法。

真正 MutationPlan 仍需 MutationPolicy 校验。

------------------------------------------------------------------------

# 26. StrategyMutationPolicy

稳定 identity：

``` text
StrategyMutationPolicy
```

------------------------------------------------------------------------

# 27. StrategyMutationPolicyVersion

``` text
StrategyMutationPolicyVersion
├── mutationPolicyVersionId
├── policyId
├── humanVersion
├── status
├── allowedOperationTypes
├── allowedTargetScopes
├── indicatorAllowlist
├── parameterBounds
├── structuralRules
├── mutationBudget
├── protectedFields
├── schemaVersion
├── policyHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 28. Policy Status

``` text
DRAFT
ACTIVE
RETIRED
```

------------------------------------------------------------------------

# 29. ACTIVE Immutable

修改：

``` text
new version
```

------------------------------------------------------------------------

# 30. One Active Policy

V1 推荐：

``` text
one ACTIVE mutation policy
per Strategy family or platform scope
```

具体 scope 必须明确。

------------------------------------------------------------------------

# 31. Missing Active Policy

AI mutation materialization：

``` text
blocked
```

Reason：

``` text
MUTATION_POLICY_NOT_ACTIVE
```

------------------------------------------------------------------------

# 32. Mutation Policy Is Research Safety

它限制：

``` text
AI/human candidate evolution
```

不是：

``` text
Live RiskPolicy
```

------------------------------------------------------------------------

# 33. Protected Fields

V1 必须至少包括：

``` text
strategyId
strategyVersionId
versionStatus
createdAt
runtimeCodeRevision
executionMode
exchangeAccountRef
portfolioId
liveTradingControl
riskPolicy
productionAcceptance
promotionStatus
Champion identity
order execution settings
credentialRef
database config
```

------------------------------------------------------------------------

# 34. Protected Fields Cannot Be Mutation Target

任何 Proposal 指向 protected field：

``` text
INVALID
```

------------------------------------------------------------------------

# 35. No Generic Object Mutation

严禁：

``` text
reflection setField(path, value)
```

------------------------------------------------------------------------

# 36. No Generic JSON Patch

严禁接受：

``` text
RFC6902 arbitrary path
```

作为 formal mutation contract。

------------------------------------------------------------------------

# 37. Typed Mutation Operation

正式：

``` text
MutationOperation
├── operationId
├── operationType
├── target
├── expectedOldValue nullable
├── newValue nullable
├── rationale
├── evidenceRefs
├── operationOrdinal
└── operationHash
```

------------------------------------------------------------------------

# 38. V1 Operation Types

正式：

``` text
SET_CONFIG_VALUE
UPSERT_INDICATOR_REQUIREMENT
REMOVE_INDICATOR_REQUIREMENT
SET_SIGNAL_WEIGHT
SET_SIGNAL_PARAMETER
SET_EXIT_MODE
SET_EXIT_PARAMETER
```

------------------------------------------------------------------------

# 39. Absolute Value Semantics

V1 使用：

``` text
absolute target value
```

而不是：

``` text
increase by 10%
multiply by 1.2
```

------------------------------------------------------------------------

# 40. Why No Relative Operation V1

避免：

``` text
operation ordering ambiguity
double application ambiguity
compounding ambiguity
```

------------------------------------------------------------------------

# 41. Mutation Target Ref

不要使用 raw string path。

建议 sealed/typed：

``` text
MutationTargetRef
├── StrategyConfigTarget
├── IndicatorRequirementTarget
├── SignalWeightTarget
├── SignalParameterTarget
├── ExitModeTarget
└── ExitParameterTarget
```

------------------------------------------------------------------------

# 42. StrategyConfigTarget

建议：

``` text
configKey
valueType
```

------------------------------------------------------------------------

# 43. IndicatorRequirementTarget

建议：

``` text
indicatorKey
indicatorType
parameterName nullable
```

------------------------------------------------------------------------

# 44. SignalWeightTarget

``` text
componentKey
```

------------------------------------------------------------------------

# 45. SignalParameterTarget

例如：

``` text
GREEN_THRESHOLD
RED_THRESHOLD
aggregation parameter
```

使用 typed key enum/schema。

------------------------------------------------------------------------

# 46. ExitModeTarget

唯一：

``` text
ExitDefinition.mode
```

但只能通过：

``` text
SET_EXIT_MODE
```

------------------------------------------------------------------------

# 47. ExitParameterTarget

例如：

``` text
profitTargetRate
trailingActivationRate
trailingDrawdownRate
```

必须由 ExitDefinition schema 控制。

------------------------------------------------------------------------

# 48. Mutation Value

建议：

``` text
TypedMutationValue
├── valueType
└── canonicalValue
```

------------------------------------------------------------------------

# 49. Value Types

至少：

``` text
DECIMAL
INTEGER
BOOLEAN
ENUM
STRING_KEY
STRUCTURED_INDICATOR_DEFINITION
```

------------------------------------------------------------------------

# 50. BigDecimal Canonicalization

DECIMAL：

``` text
canonical decimal string
```

禁止：

``` text
scientific notation ambiguity
double conversion
```

------------------------------------------------------------------------

# 51. Expected Old Value

可选但推荐。

用于：

``` text
stale base / schema mismatch protection
```

------------------------------------------------------------------------

# 52. Expected Old Value Mismatch

如果：

``` text
actual base value != expectedOldValue
```

Plan：

``` text
INVALID / STALE_BASE
```

------------------------------------------------------------------------

# 53. Mutation Operation Order

语义不应依赖输入 list 顺序。

Engine 使用：

``` text
canonical operation ordering
```

------------------------------------------------------------------------

# 54. Canonical Order

建议：

``` text
operationType priority
→ target canonical key
→ operationHash
```

------------------------------------------------------------------------

# 55. Conflicting Operations

同一 Plan 内：

``` text
same semantic target
```

最多一个有效 mutation。

------------------------------------------------------------------------

# 56. Conflict Example

禁止：

``` text
SET_SIGNAL_WEIGHT(momentum, 0.4)
SET_SIGNAL_WEIGHT(momentum, 0.5)
```

------------------------------------------------------------------------

# 57. Conflict Result

``` text
MUTATION_CONFLICT
```

Plan invalid。

------------------------------------------------------------------------

# 58. Add + Remove Same Indicator

同一 Plan：

``` text
UPSERT indicator X
REMOVE indicator X
```

默认 conflict。

------------------------------------------------------------------------

# 59. Structural Rules

`MutationStructuralRules` 至少定义：

``` text
allowIndicatorAdd
allowIndicatorRemove
allowExitModeChange
maxIndicatorAddCount
maxIndicatorRemoveCount
maxSignalComponentsChanged
maxExitParametersChanged
```

------------------------------------------------------------------------

# 60. Mutation Budget

建议：

``` text
MutationBudget
├── maxOperationCount
├── maxAffectedComponents
├── maxStructuralOperationCount
├── maxNewIndicators
├── maxRemovedIndicators
└── maxCandidateProposalsPerSession
```

------------------------------------------------------------------------

# 61. Why Mutation Budget

避免：

``` text
one AI proposal
→ completely different strategy
```

却仍声称是对 Base 的"小变异"。

------------------------------------------------------------------------

# 62. Mutation Budget Is Not Financial Risk

不要与：

``` text
LiveRiskPolicy
```

混淆。

------------------------------------------------------------------------

# 63. Parameter Bounds

MutationPolicy 可声明：

``` text
MutationParameterBound
├── targetPattern
├── valueType
├── minValue nullable
├── maxValue nullable
├── allowedValues nullable
└── boundHash
```

------------------------------------------------------------------------

# 64. Bounds Are Research Safety

用于：

``` text
prevent absurd candidate definitions
```

不是：

``` text
claim optimal range
```

------------------------------------------------------------------------

# 65. Existing Domain Validator Still Authoritative

即使 mutation bound PASS：

``` text
Strategy/Signal/Indicator/Exit validator
```

仍必须 PASS。

------------------------------------------------------------------------

# 66. Indicator Allowlist

只允许：

``` text
registered IndicatorCalculator types
```

------------------------------------------------------------------------

# 67. V1 Known Indicator Types

基线能力：

``` text
EMA
SMA
RSI
MACD
VOLUME_MA
VOLUME_RATIO
TAKER_BUY_RATIO
ATR
RECENT_HIGH
RECENT_LOW
PRICE_CHANGE
```

具体 enum 名与 04B 一致。

------------------------------------------------------------------------

# 68. No Arbitrary Class Name

AI 不可指定：

``` text
com.foo.MyIndicator
```

------------------------------------------------------------------------

# 69. Indicator Capability Snapshot

Mutation validation 输入：

``` text
IndicatorCapabilitySnapshot
├── supportedTypes
├── parameterSchemas
├── minimumBarsRules
├── capabilityVersion
└── capabilityHash
```

------------------------------------------------------------------------

# 70. Capability Snapshot Must Freeze

一个 Plan validation/application 使用同一个：

``` text
capabilityHash
```

------------------------------------------------------------------------

# 71. Indicator UPSERT

`UPSERT_INDICATOR_REQUIREMENT` 表示：

``` text
target indicator requirement
→ complete explicit desired definition
```

------------------------------------------------------------------------

# 72. No Partial Hidden Merge

Indicator definition 必须：

``` text
fully canonicalized
```

避免 AI 只改一半结构产生隐式默认。

------------------------------------------------------------------------

# 73. Indicator REMOVE

只能删除：

``` text
existing requirement
```

------------------------------------------------------------------------

# 74. Remove Missing Indicator

默认：

``` text
INVALID
```

不是 silent no-op。

------------------------------------------------------------------------

# 75. Indicator Dependency

如果 SignalDefinition 仍引用被删除 indicator：

``` text
semantic validation FAIL
```

------------------------------------------------------------------------

# 76. Indicator Addition

若新增 indicator 未被 SignalDefinition 使用：

可以：

``` text
VALID with warning
```

或按 policy reject。

V1 推荐：

``` text
warning
```

因为未来可能作为 evidence/auxiliary feature。

------------------------------------------------------------------------

# 77. Warm-Up Recalculation

Mutation Engine/result 必须重新计算：

``` text
requiredWarmupBars
```

基于：

``` text
IndicatorRequirements
IndicatorCalculator.minimumBarsRequired
```

------------------------------------------------------------------------

# 78. Warm-Up Is Compatibility Fact

不代表 candidate 好坏。

------------------------------------------------------------------------

# 79. Warm-Up Increase

MutationCompatibilityReport 记录：

``` text
warmupBarsBefore
warmupBarsAfter
delta
```

------------------------------------------------------------------------

# 80. Dataset Not Checked By Engine

Mutation Engine 不直接查询 HistoricalDataset。

------------------------------------------------------------------------

# 81. Dataset Compatibility Later

Experiment/Backtest materialization 时检查：

``` text
dataset has enough warm-up
```

沿用 06A。

------------------------------------------------------------------------

# 82. Signal Weight Mutation

只能修改：

``` text
existing/allowed signal component key
```

------------------------------------------------------------------------

# 83. Signal Weight Validation

最终必须满足：

``` text
SignalDefinition validator
```

包括：

``` text
finite decimal
allowed range
aggregation contract
```

------------------------------------------------------------------------

# 84. Weight Normalization

V1 不允许 Mutation Engine 静默：

``` text
renormalize all weights
```

------------------------------------------------------------------------

# 85. Why No Silent Normalization

否则 Proposal：

``` text
set momentum weight = 0.7
```

可能暗中改变其他所有 component。

------------------------------------------------------------------------

# 86. Explicit Multi-Weight Change

如果要保持总和约束：

``` text
proposal must explicitly set all affected weights
```

------------------------------------------------------------------------

# 87. Signal Threshold Mutation

例如：

``` text
GREEN threshold
RED threshold
```

必须由 SignalDefinition schema 验证：

``` text
range
ordering
non-overlap
```

------------------------------------------------------------------------

# 88. Signal Edge Semantics Immutable

11B Mutation 不允许改变：

``` text
RED → GREEN = BUY_TRIGGER
NEUTRAL → GREEN = BUY_TRIGGER
GREEN → RED = SELL_CANDIDATE
```

这些属于 platform semantics，不是 strategy parameter。

------------------------------------------------------------------------

# 89. Signal State Enum Immutable

不允许 AI 新增：

``` text
YELLOW
STRONG_GREEN
```

V1。

------------------------------------------------------------------------

# 90. Signal Calculation Status Immutable

不允许修改：

``` text
READY / NOT_READY / FAILED
```

语义。

------------------------------------------------------------------------

# 91. Exit Mode Mutation

允许值仅：

``` text
FIXED_PROFIT
SIGNAL_AND_PROFIT
TRAILING_PROFIT
```

------------------------------------------------------------------------

# 92. Exit Mode Change Policy

是否允许：

``` text
SET_EXIT_MODE
```

由 MutationPolicy 控制。

------------------------------------------------------------------------

# 93. Exit Parameter Validation

必须满足 05F：

``` text
rates use decimal fraction
required fields per mode
non-negative/valid relationships
```

------------------------------------------------------------------------

# 94. No Stop-Loss Injection

11B V1 不允许 AI 新增：

``` text
forced stop loss
```

因为正式 ExitMode 未定义该语义。

------------------------------------------------------------------------

# 95. SIGNAL_AND_PROFIT Semantics Immutable

不能通过 mutation 偷换成：

``` text
RED_STATE_AND_PROFIT
```

------------------------------------------------------------------------

# 96. Trailing Semantics Immutable

AI 可调：

``` text
configured parameters
```

不能重写 runtime algorithm。

------------------------------------------------------------------------

# 97. Strategy Config Mutation

只允许：

``` text
StrategyConfigSnapshot
```

中被 MutationPolicy 标记为：

``` text
mutable-for-research
```

的 key。

------------------------------------------------------------------------

# 98. Tunable Flag

建议与 07A 对齐：

``` text
tunable = true
```

------------------------------------------------------------------------

# 99. Untunable Config

例如：

``` text
execution environment
dataset identity
runtime revision
live flags
```

不得 mutation。

------------------------------------------------------------------------

# 100. Research Conditions Not Mutation Targets

正式禁止 AI mutation：

``` text
HistoricalDataset revision
fee model
slippage model
initial portfolio capital
execution model
symbol trading rules revision
runtime code revision
clock model
random seed
```

------------------------------------------------------------------------

# 101. Why

07A 已明确：

``` text
research conditions
must remain uniform
```

否则会把环境差异误当策略改进。

------------------------------------------------------------------------

# 102. StrategyMutationPlan

正式：

``` text
StrategyMutationPlan
├── mutationPlanId
├── mutationProposalId
├── sourceType
├── sourceRef
├── baseStrategyId
├── baseStrategyVersionId
├── baseDefinitionHash
├── baseConfigHash
├── mutationPolicyVersionId
├── mutationPolicyHash
├── indicatorCapabilityHash
├── operations
├── planSchemaVersion
├── engineVersion
├── status
├── planHash
├── validatedAt nullable
└── immutableAfterValidation
```

------------------------------------------------------------------------

# 103. Plan Status

``` text
DRAFT
VALIDATING
VALID
INVALID
APPLIED
SUPERSEDED
```

------------------------------------------------------------------------

# 104. VALID Plan Immutable

一旦：

``` text
VALID
```

不能修改 operations。

------------------------------------------------------------------------

# 105. Plan Hash

canonical 覆盖：

``` text
base strategy/version/hash
mutation policy hash
indicator capability hash
ordered operation hashes
plan schema version
engine version
```

------------------------------------------------------------------------

# 106. Plan Hash Excludes

``` text
UUID
createdAt
validatedAt
actor
```

------------------------------------------------------------------------

# 107. Base Hash Binding

必须同时绑定：

``` text
baseDefinitionHash
baseConfigHash
```

------------------------------------------------------------------------

# 108. Stale Base

若当前加载的 base：

``` text
hash mismatch
```

结果：

``` text
STALE_BASE
```

不能套用。

------------------------------------------------------------------------

# 109. Strategy Version Is Immutable

理论上 hash 不应变化。

Stale check 用于防：

``` text
wrong ID
data corruption
schema mismatch
```

------------------------------------------------------------------------

# 110. Mutation Plan Validation

定义：

``` text
MutationPlanValidation
├── status
├── checks
├── conflicts
├── warnings
├── validationHash
└── validatedAt
```

------------------------------------------------------------------------

# 111. Validation Status

``` text
VALID
INVALID
INDETERMINATE
```

------------------------------------------------------------------------

# 112. INVALID

明确违反：

``` text
policy/schema/domain rule
```

------------------------------------------------------------------------

# 113. INDETERMINATE

例如：

``` text
required capability metadata unavailable
base snapshot hash cannot be verified
```

------------------------------------------------------------------------

# 114. Validation Checks

至少：

``` text
BASE_EXISTS
BASE_HASH_MATCH
SOURCE_ARTIFACT_VALID
SOURCE_REVIEW_VALID
POLICY_ACTIVE
POLICY_HASH_MATCH
OPERATION_TYPES_ALLOWED
TARGETS_ALLOWED
NO_PROTECTED_FIELD
VALUES_TYPED
PARAMETER_BOUNDS
MUTATION_BUDGET
NO_TARGET_CONFLICT
INDICATOR_TYPES_SUPPORTED
EXPECTED_OLD_VALUES_MATCH
STRUCTURAL_RULES
```

------------------------------------------------------------------------

# 115. Pre-Application vs Post-Application Validation

Pre：

``` text
operations themselves valid
```

Post：

``` text
resulting strategy definition valid
```

两者分开。

------------------------------------------------------------------------

# 116. StrategyMutationEngine

核心接口建议：

``` java
public interface StrategyMutationEngine {

    MutationApplicationResult apply(
        StrategyDefinitionSnapshot base,
        StrategyMutationPlan plan,
        StrategyMutationPolicySnapshot policy,
        IndicatorCapabilitySnapshot capabilities
    );
}
```

------------------------------------------------------------------------

# 117. Pure Engine

Engine 禁止依赖：

``` text
Repository
Spring ApplicationContext
AIModelGateway
Binance
Redis
QspClock
UUID generator
network
filesystem
```

------------------------------------------------------------------------

# 118. Engine Input Fully Frozen

所有需要的事实：

``` text
method arguments
```

提供。

------------------------------------------------------------------------

# 119. Engine Output

``` text
MutationApplicationResult
├── status
├── baseRef
├── planHash
├── mutationPolicyHash
├── engineVersion
├── resultingStrategyDefinition
├── resultingConfigSnapshot
├── semanticDiff
├── compatibilityReport
├── warnings
├── failureReasons
├── resultDefinitionHash
├── resultConfigHash
└── applicationHash
```

------------------------------------------------------------------------

# 120. Application Status

``` text
APPLIED
NO_OP
REJECTED
FAILED
```

------------------------------------------------------------------------

# 121. APPLIED

产生不同于 base 的合法 semantic candidate result。

------------------------------------------------------------------------

# 122. NO_OP

应用后：

``` text
resultDefinitionHash == baseDefinitionHash
AND
resultConfigHash == baseConfigHash
```

------------------------------------------------------------------------

# 123. NO_OP Does Not Materialize Draft

默认：

``` text
no new StrategyVersion
```

------------------------------------------------------------------------

# 124. REJECTED

deterministic validation 不通过。

------------------------------------------------------------------------

# 125. FAILED

只用于：

``` text
internal bug / unexpected invariant failure
```

不是普通非法 Proposal。

------------------------------------------------------------------------

# 126. No Exception-as-Business-Rule

非法 mutation：

``` text
REJECTED + structured reasons
```

不要依赖未捕获异常。

------------------------------------------------------------------------

# 127. Semantic Diff

建议：

``` text
StrategySemanticDiff
├── configChanges
├── indicatorAdded
├── indicatorRemoved
├── indicatorChanged
├── signalWeightChanges
├── signalParameterChanges
├── exitModeChange nullable
├── exitParameterChanges
├── operationCount
├── structuralOperationCount
└── diffHash
```

------------------------------------------------------------------------

# 128. Diff Is Factual

不输出：

``` text
better
worse
more profitable
```

------------------------------------------------------------------------

# 129. Compatibility Report

建议：

``` text
MutationCompatibilityReport
├── indicatorSupport
├── signalDefinitionValid
├── exitDefinitionValid
├── configValid
├── warmupBarsBefore
├── warmupBarsAfter
├── researchConditionCompatibility
├── runtimeCompatibility
├── warnings
└── compatibilityHash
```

------------------------------------------------------------------------

# 130. Compatibility Is Not Performance

PASS 只表示：

``` text
can be researched
```

不表示：

``` text
candidate should pass Backtest
```

------------------------------------------------------------------------

# 131. Strategy Definition Validator

Mutation 后必须调用纯 validator：

``` text
StrategyDefinitionValidator
```

------------------------------------------------------------------------

# 132. Indicator Validator

调用：

``` text
IndicatorRequirementValidator
```

------------------------------------------------------------------------

# 133. Signal Validator

调用：

``` text
SignalDefinitionValidator
```

------------------------------------------------------------------------

# 134. Exit Validator

调用：

``` text
ExitDefinitionValidator
```

------------------------------------------------------------------------

# 135. Config Validator

调用：

``` text
StrategyConfigValidator
```

------------------------------------------------------------------------

# 136. No Runtime Evaluation During Mutation

Engine 不运行：

``` text
StrategyRuntime.evaluate()
```

------------------------------------------------------------------------

# 137. No Backtest During Mutation

Engine 不运行：

``` text
Backtest
Experiment
Walk-Forward
Shadow
```

------------------------------------------------------------------------

# 138. Application Hash

至少覆盖：

``` text
base semantic hashes
planHash
policyHash
engineVersion
result semantic hashes
diffHash
compatibilityHash
status
```

------------------------------------------------------------------------

# 139. Determinism Rule

相同：

``` text
base definition/config
plan
policy
capability snapshot
engine version
```

必须得到相同：

``` text
status
result hashes
diff
compatibility facts
applicationHash
```

------------------------------------------------------------------------

# 140. UUID Independence

不同 application record UUID：

``` text
does not change applicationHash
```

------------------------------------------------------------------------

# 141. Mutation Engine Version

显式：

``` text
MUTATION_ENGINE_V1
```

或等价 version identifier。

------------------------------------------------------------------------

# 142. Engine Version Change

若算法/ordering/canonicalization 改变：

``` text
new engine version
```

------------------------------------------------------------------------

# 143. No Randomness V1

Mutation Engine：

``` text
no random seed
no random operator
```

------------------------------------------------------------------------

# 144. Future Random Evolution

未来如加入：

``` text
random mutation
```

必须独立设计：

``` text
seed
operator distribution
population identity
```

------------------------------------------------------------------------

# 145. Materialization Service

确定性 result 通过：

``` text
StrategyMutationMaterializationService
```

创建 Strategy DRAFT。

------------------------------------------------------------------------

# 146. Materialization Preconditions

必须：

``` text
plan VALID
application APPLIED
result validators PASS
source lineage valid
plan not already materialized
```

------------------------------------------------------------------------

# 147. Create Derived Draft API

建议 strategy public API：

``` text
CreateDerivedStrategyDraftCommand
```

------------------------------------------------------------------------

# 148. Command Fields

``` text
strategyId
baseStrategyVersionId
definition
configSnapshot
sourceType
sourceRef
sourceHash
mutationPlanHash
mutationApplicationHash
requestedHumanVersion nullable
idempotencyKey
```

------------------------------------------------------------------------

# 149. Result

``` text
DerivedStrategyDraftResult
├── strategyVersionId
├── definitionHash
├── configHash
├── humanVersion
├── status
└── createdNew
```

------------------------------------------------------------------------

# 150. Created Status

必须：

``` text
DRAFT
```

------------------------------------------------------------------------

# 151. No Status Escalation

Materialization service 无权：

``` text
DRAFT → CANDIDATE
```

------------------------------------------------------------------------

# 152. No Base Mutation

Base StrategyVersion：

``` text
unchanged
```

------------------------------------------------------------------------

# 153. Existing Positions

现有 Position：

``` text
unchanged
```

------------------------------------------------------------------------

# 154. Current Champion

Current Champion：

``` text
unchanged
```

------------------------------------------------------------------------

# 155. Live Runtime

Mutation materialization：

``` text
does not cause Live runner reload
```

------------------------------------------------------------------------

# 156. Strategy Version Lineage

正式新增/标准化：

``` text
StrategyVersionLineage
├── lineageId
├── strategyId
├── baseStrategyVersionId
├── derivedStrategyVersionId
├── lineageType
├── sourceType
├── sourceRef
├── sourceHash
├── mutationProposalId nullable
├── mutationPlanId nullable
├── mutationPlanHash nullable
├── mutationApplicationId nullable
├── mutationApplicationHash nullable
├── evidenceSetHash nullable
├── createdAt
└── lineageHash
```

------------------------------------------------------------------------

# 157. Lineage Type

V1：

``` text
MANUAL_DERIVATION
AI_MUTATION
SYSTEM_MUTATION
EXPERIMENT_MATERIALIZATION
```

------------------------------------------------------------------------

# 158. Lineage Immutable

不可原地修改。

------------------------------------------------------------------------

# 159. Lineage Hash

覆盖 semantic relationship。

排除：

``` text
UUID
createdAt
```

------------------------------------------------------------------------

# 160. One Derived Version Can Have Multiple Evidence Links

如果相同 semantic DRAFT 已存在：

``` text
do not create duplicate candidate blindly
```

------------------------------------------------------------------------

# 161. Semantic Duplicate Detection

建议检测：

``` text
same strategyId
same definitionHash
same configHash
```

------------------------------------------------------------------------

# 162. Duplicate Strategy Result

返回：

``` text
existing derived DRAFT
```

并新增：

``` text
lineage/evidence association
```

如果生命周期允许。

------------------------------------------------------------------------

# 163. Existing Non-DRAFT Duplicate

若已存在：

``` text
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

不得创建相同 semantic clone 来绕过 lifecycle。

返回：

``` text
SEMANTIC_VERSION_ALREADY_EXISTS
```

和现有 version ref。

------------------------------------------------------------------------

# 164. Why Deduplicate

避免：

``` text
AI repeated proposal
→ hundreds identical StrategyVersion rows
```

------------------------------------------------------------------------

# 165. Human Version Allocation

human-readable version 不由 AI 直接指定 authoritative 值。

由：

``` text
StrategyVersionNamingPolicy
```

生成/校验。

------------------------------------------------------------------------

# 166. AI Suggested Label

可保留：

``` text
proposal label
```

但不绕过 version uniqueness。

------------------------------------------------------------------------

# 167. Materialization Idempotency

同：

``` text
mutationPlanId/applicationHash
```

重复调用：

``` text
same derivedStrategyVersionId
```

------------------------------------------------------------------------

# 168. Crash Recovery

若：

``` text
StrategyVersion created
but application record not finalized
```

恢复必须通过：

``` text
idempotency key / lineage
```

关联已有 DRAFT。

------------------------------------------------------------------------

# 169. No Partial Materialization

不能存在：

``` text
DRAFT created
without lineage
```

推荐同一事务或可靠补偿/outbox。

------------------------------------------------------------------------

# 170. Persistence Transaction

创建：

``` text
DRAFT StrategyVersion
ConfigSnapshot
Lineage
MutationApplication materialization ref
```

应使用：

``` text
bounded DB transaction
```

不调用 AI/network。

------------------------------------------------------------------------

# 171. PARAMETER_SPACE Routing

若：

``` text
mutationIntent = PARAMETER_SPACE
```

禁止调用：

``` text
StrategyMutationEngine.apply()
```

生成大量具体 StrategyVersion。

------------------------------------------------------------------------

# 172. Parameter Space Proposal

转换为：

``` text
AIExperimentParameterSpaceProposal
```

------------------------------------------------------------------------

# 173. Experiment Proposal Fields

至少：

``` text
baselineStrategyVersionId
tunableParameters
valueSets/ranges
constraints
candidateCountEstimate
rationale
evidenceRefs
researchConditionRequirements
```

------------------------------------------------------------------------

# 174. 07A Rules Remain Authoritative

必须满足：

``` text
parameter typed
parameter tunable
candidate count guard
cross-parameter constraints
uniform research conditions
```

------------------------------------------------------------------------

# 175. Candidate Count Estimate

materialize Experiment DRAFT 前：

``` text
deterministically calculate
```

------------------------------------------------------------------------

# 176. Too Many Candidates

结果：

``` text
EXPERIMENT_CANDIDATE_COUNT_EXCEEDED
```

不偷偷截断。

------------------------------------------------------------------------

# 177. AI Cannot Pick Hidden Samples

ParameterSpace 不能由系统暗中：

``` text
randomly sample
```

V1。

------------------------------------------------------------------------

# 178. Experiment Draft Only

AI proposal materialization最多：

``` text
Experiment DRAFT
```

------------------------------------------------------------------------

# 179. No Experiment READY/RUNNING

后续研究流程显式验证/启动。

------------------------------------------------------------------------

# 180. Mutation Proposal vs Experiment Proposal

正式：

``` text
concrete value changes
→ Mutation Plan

ranges / alternatives
→ Experiment ParameterSpace
```

------------------------------------------------------------------------

# 181. Candidate Proposal Count

单 AI session：

``` text
maxCandidateProposalsPerSession
```

由 MutationPolicy 限制。

------------------------------------------------------------------------

# 182. Exceed Count

多余 Proposal：

``` text
validation rejected
```

不要自动只取前 N 个而不记录。

------------------------------------------------------------------------

# 183. No AI Ranking To Decide Materialization

若一个 artifact 有多个 proposal：

``` text
each reviewed independently
```

不能以：

``` text
AI rank #1
```

作为治理 shortcut。

------------------------------------------------------------------------

# 184. Proposal Review

可对每个 proposal：

``` text
APPROVE
REJECT
REQUEST_REVISION
```

------------------------------------------------------------------------

# 185. Review Record

复用 11A：

``` text
AIArtifactReview
```

或关联 proposal-level review。

------------------------------------------------------------------------

# 186. Approval Is Research Workflow Only

仍不是：

``` text
CANDIDATE freeze
Promotion approval
```

------------------------------------------------------------------------

# 187. Mutation Reasons

建议：

``` text
MUTATION_VALID
MUTATION_POLICY_NOT_ACTIVE
MUTATION_SOURCE_ARTIFACT_INVALID
MUTATION_SOURCE_REVIEW_REQUIRED
MUTATION_BASE_NOT_FOUND
MUTATION_BASE_HASH_MISMATCH
MUTATION_BASE_STATUS_NOT_ALLOWED
MUTATION_OPERATION_NOT_ALLOWED
MUTATION_TARGET_NOT_ALLOWED
MUTATION_PROTECTED_FIELD
MUTATION_VALUE_TYPE_INVALID
MUTATION_VALUE_OUT_OF_BOUNDS
MUTATION_BUDGET_EXCEEDED
MUTATION_CONFLICT
MUTATION_EXPECTED_VALUE_MISMATCH
MUTATION_INDICATOR_UNSUPPORTED
MUTATION_INDICATOR_DEPENDENCY_INVALID
MUTATION_SIGNAL_DEFINITION_INVALID
MUTATION_EXIT_DEFINITION_INVALID
MUTATION_CONFIG_INVALID
MUTATION_NO_OP
MUTATION_RESULT_INVALID
MUTATION_SEMANTIC_DUPLICATE
MUTATION_CAPABILITY_SNAPSHOT_MISMATCH
MUTATION_ENGINE_VERSION_UNSUPPORTED
MUTATION_PARAMETER_SPACE_REQUIRES_EXPERIMENT
MUTATION_APPLICATION_ALREADY_MATERIALIZED
MUTATION_INTERNAL_FAILURE
```

------------------------------------------------------------------------

# 188. Base Status Allowed

V1 source base 可配置。

推荐允许：

``` text
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

作为 research base。

------------------------------------------------------------------------

# 189. DRAFT Base

是否允许：

``` text
DRAFT → derived DRAFT
```

由 MutationPolicy 控制。

默认：

``` text
allowed for research
```

但 lineage 必须清楚。

------------------------------------------------------------------------

# 190. Base Status Does Not Transfer

无论 Base：

``` text
CHAMPION
```

Derived：

``` text
DRAFT
```

------------------------------------------------------------------------

# 191. Retired Base

可以作为历史研究 base。

但：

``` text
does not reactivate RETIRED
```

------------------------------------------------------------------------

# 192. Champion Mutation

从 Champion 派生：

``` text
new DRAFT
```

Current Champion 仍不变。

------------------------------------------------------------------------

# 193. Open Position Binding

Champion 派生 candidate：

``` text
does not rebind old Position
```

------------------------------------------------------------------------

# 194. Runtime Revision

Mutation result definition 与：

``` text
runtime code revision
```

分离。

------------------------------------------------------------------------

# 195. Runtime Compatibility

CompatibilityReport 可记录：

``` text
required feature support
```

但不能伪造 runtime revision。

------------------------------------------------------------------------

# 196. Engine Cannot Mutate Platform Semantics

禁止变化：

``` text
Signal Edge rules
Order/Fill semantics
Position lifecycle
PnL formulas
TradeEligibility framework
Live safety gates
Backtest execution semantics
```

------------------------------------------------------------------------

# 197. If Research Requires Platform Logic Change

AI 输出：

``` text
RESEARCH_RECOMMENDATION
```

交由：

``` text
human software development process
```

不能走 Strategy Mutation。

------------------------------------------------------------------------

# 198. Candidate Definition Must Remain Data-Driven

V1 Strategy Mutation 只能变：

``` text
Strategy definition/config data
```

不是：

``` text
arbitrary Java behavior
```

------------------------------------------------------------------------

# 199. Mutation Evidence

每个 Operation 可引用：

``` text
ResearchEvidenceRef
```

------------------------------------------------------------------------

# 200. Evidence Ref Validation

必须存在于：

``` text
source AI artifact/context lineage
```

或正式 human research context。

------------------------------------------------------------------------

# 201. No New Fabricated Evidence

Mutation plan 不能自行添加不存在的：

``` text
Backtest ID
Shadow ID
Metric
```

------------------------------------------------------------------------

# 202. Rationale Is Non-Authoritative

`rationale` 用于：

``` text
audit/research understanding
```

不参与 StrategyRuntime。

------------------------------------------------------------------------

# 203. Expected Tradeoffs

同样：

``` text
research hypothesis
```

不是 measured fact。

------------------------------------------------------------------------

# 204. Validation Plan

应指向：

``` text
Backtest
Walk-Forward
Shadow
```

后续步骤。

------------------------------------------------------------------------

# 205. Validation Plan Does Not Auto-Execute

11B 不自动启动研究。

------------------------------------------------------------------------

# 206. Mutation Application Record

持久化：

``` text
StrategyMutationApplication
├── mutationApplicationId
├── mutationPlanId
├── planHash
├── baseStrategyVersionId
├── baseDefinitionHash
├── baseConfigHash
├── engineVersion
├── mutationPolicyHash
├── capabilityHash
├── status
├── resultDefinitionHash nullable
├── resultConfigHash nullable
├── semanticDiffJson
├── compatibilityReportJson
├── applicationHash
├── derivedStrategyVersionId nullable
├── appliedAt
└── materializedAt nullable
```

------------------------------------------------------------------------

# 207. Application Record Immutable

结果产生后不可改 semantic fields。

------------------------------------------------------------------------

# 208. Materialization Ref

`derivedStrategyVersionId` 可在 materialization 完成时写入一次。

之后 immutable。

------------------------------------------------------------------------

# 209. Application Retry

相同 Plan：

``` text
do not recompute with a different active policy
```

必须使用 Plan frozen policy hash。

------------------------------------------------------------------------

# 210. Policy Retired After Validation

Plan 已 VALID：

``` text
can still apply
```

还是要求 ACTIVE？

V1 正式：

``` text
apply requires referenced policy version still available,
but not necessarily current ACTIVE
```

因为 Plan 已被冻结。

------------------------------------------------------------------------

# 211. Materialization Freshness

但 materialize 前仍检查：

``` text
source review not revoked
base exists
result validators still supported
engine version supported
```

------------------------------------------------------------------------

# 212. Capability Change

如果 indicator capability registry 发生变化：

Plan 仍绑定：

``` text
old capabilityHash
```

------------------------------------------------------------------------

# 213. Apply With Missing Old Capability

若无法重建 frozen capability：

``` text
INDETERMINATE / cannot apply
```

不要用新 capability 偷换。

------------------------------------------------------------------------

# 214. Revalidate Under New Capability

需要：

``` text
new Plan validation/application
```

------------------------------------------------------------------------

# 215. Mutation Policy Revision

同理。

------------------------------------------------------------------------

# 216. Audit

定义：

``` text
StrategyMutationAuditRecord
```

------------------------------------------------------------------------

# 217. Audit Actions

至少：

``` text
PROPOSAL_CREATED
PROPOSAL_VALIDATED
PROPOSAL_REJECTED
PLAN_CREATED
PLAN_VALIDATED
PLAN_REJECTED
MUTATION_APPLIED
MUTATION_NO_OP
MUTATION_FAILED
DRAFT_MATERIALIZED
SEMANTIC_DUPLICATE_REUSED
EXPERIMENT_DRAFT_MATERIALIZED
```

------------------------------------------------------------------------

# 218. Audit Append-Only

不可普通 API 修改。

------------------------------------------------------------------------

# 219. Actor

区分：

``` text
AI_SESSION
HUMAN
SYSTEM
```

------------------------------------------------------------------------

# 220. AI Actor Cannot Materialize By Itself If Review Required

Materialization command 必须来自：

``` text
authorized human/application workflow
```

------------------------------------------------------------------------

# 221. Public Evolution API

建议：

``` text
CreateMutationProposalFromAIArtifactCommand
CreateManualMutationProposalCommand
ValidateMutationProposalCommand
CreateStrategyMutationPlanCommand
ValidateStrategyMutationPlanCommand
ApplyStrategyMutationPlanCommand
MaterializeStrategyDraftFromMutationCommand
GetStrategyMutationProposalQuery
GetStrategyMutationPlanQuery
GetStrategyMutationApplicationQuery
ListDerivedStrategyVersionsQuery
GetStrategyVersionLineageQuery
```

------------------------------------------------------------------------

# 222. Experiment Routing API

建议：

``` text
CreateExperimentDraftFromAIParameterSpaceProposalCommand
```

复用 07A。

------------------------------------------------------------------------

# 223. Preview API

可提供：

``` text
PreviewStrategyMutationCommand
```

------------------------------------------------------------------------

# 224. Preview Is Non-Binding

Preview：

``` text
does not persist StrategyVersion
does not reserve version
does not grant candidate status
```

------------------------------------------------------------------------

# 225. Preview Must Still Use Same Engine

避免：

``` text
UI preview algorithm
≠ actual materialization algorithm
```

------------------------------------------------------------------------

# 226. Application Service

推荐：

``` text
StrategyMutationApplicationService
```

负责：

``` text
load frozen snapshots
validate plan
call pure engine
persist application
coordinate materialization
```

------------------------------------------------------------------------

# 227. Engine Does Not Allocate IDs

所有 UUID：

``` text
application layer
```

------------------------------------------------------------------------

# 228. Engine Does Not Set CreatedAt

时间：

``` text
application layer using QspClock
```

------------------------------------------------------------------------

# 229. Mutation Plan Builder

建议：

``` text
StrategyMutationPlanFactory
```

从 typed Proposal 创建 canonical Plan。

------------------------------------------------------------------------

# 230. Plan Factory Is Deterministic

同 Proposal + Policy + Capability：

``` text
same semantic Plan hash
```

------------------------------------------------------------------------

# 231. AI Proposal Parser

11A structured artifact 已是 typed JSON。

11B 只：

``` text
schema map
```

不再调用 LLM "解释 LLM 输出"。

------------------------------------------------------------------------

# 232. No AI-on-AI Hidden Translation

如果 schema invalid：

``` text
reject / explicit repair session
```

而不是 mutation service 内偷偷再问一次 AI。

------------------------------------------------------------------------

# 233. Persistence Tables

建议：

``` text
strategy_mutation_policy
strategy_mutation_policy_version
strategy_mutation_parameter_bound
strategy_mutation_proposal
strategy_mutation_plan
strategy_mutation_operation
strategy_mutation_validation
strategy_mutation_application
strategy_version_lineage
strategy_mutation_audit
```

------------------------------------------------------------------------

# 234. Policy Version Uniqueness

``` text
unique(policy_id, human_version)
```

------------------------------------------------------------------------

# 235. Active Policy Constraint

按 scope partial unique：

``` text
one ACTIVE
```

------------------------------------------------------------------------

# 236. Proposal Source Uniqueness

同：

``` text
sourceArtifactId + proposalId
```

幂等。

------------------------------------------------------------------------

# 237. Plan Uniqueness

同：

``` text
proposalId + planHash
```

唯一。

------------------------------------------------------------------------

# 238. Operation Ordering

DB 保存：

``` text
operationOrdinal
```

但 Plan hash 使用 canonical ordering。

------------------------------------------------------------------------

# 239. Application Idempotency

``` text
unique(mutation_plan_id)
```

V1 一个 Plan 一个 authoritative application。

------------------------------------------------------------------------

# 240. Lineage Uniqueness

防重复：

``` text
derivedVersionId + lineageType + sourceHash
```

或等价稳定 key。

------------------------------------------------------------------------

# 241. Semantic Duplicate Index

不能轻率在 DB 用：

``` text
unique(strategy_id, definition_hash, config_hash)
```

如果历史模型允许特殊情况。

V1 推荐：

``` text
application service lookup + explicit invariant tests
```

如项目确认无例外，可升级 DB unique。

------------------------------------------------------------------------

# 242. No Hard Delete

以下不 hard delete：

``` text
formal policy versions
validated plans
applications
lineage
audit
```

------------------------------------------------------------------------

# 243. Draft Proposal Cleanup

未验证临时 DRAFT proposal 可有 retention。

但引用 AI artifact 的正式 Proposal 推荐保留。

------------------------------------------------------------------------

# 244. Frontend --- Strategy Evolution

新增：

``` text
Strategy Evolution
```

或 Strategies 内：

``` text
AI Proposals / Mutations
```

------------------------------------------------------------------------

# 245. Proposal View

展示：

``` text
source AI session/artifact
base StrategyVersion
evidence
rationale
expected tradeoffs
mutation intent
review status
```

------------------------------------------------------------------------

# 246. Operation Table

展示：

``` text
operation type
target
old value
new value
policy bound
validation status
evidence
```

------------------------------------------------------------------------

# 247. Semantic Diff

展示：

``` text
config
indicators
signal
exit
warm-up
```

------------------------------------------------------------------------

# 248. Compatibility Panel

展示：

``` text
indicator support
definition validation
warmup before/after
warnings
```

------------------------------------------------------------------------

# 249. No Performance Claim

UI 不在 mutation preview 中显示：

``` text
expected profit
expected win rate
```

除非明确：

``` text
AI hypothesis
```

并标为 non-measured。

------------------------------------------------------------------------

# 250. Materialize Draft Button

只有：

``` text
Proposal review satisfied
Plan VALID
Application APPLIED
```

可用。

------------------------------------------------------------------------

# 251. Button Label

明确：

``` text
Create DRAFT StrategyVersion
```

不是：

``` text
Deploy Strategy
Promote
Activate
```

------------------------------------------------------------------------

# 252. Parameter Space UI

若 Proposal 是：

``` text
PARAMETER_SPACE
```

按钮：

``` text
Create Experiment DRAFT
```

不是：

``` text
Create 500 Strategy Drafts
```

------------------------------------------------------------------------

# 253. Lineage View

StrategyVersion 详情展示：

``` text
base version
mutation source
AI session/artifact if any
plan hash
application hash
evidence set hash
```

------------------------------------------------------------------------

# 254. Duplicate View

如果 semantic duplicate：

``` text
show existing version link
```

------------------------------------------------------------------------

# 255. SSE

可推送：

``` text
MutationProposalUpdated
MutationPlanValidated
MutationApplicationCompleted
StrategyDraftMaterialized
```

------------------------------------------------------------------------

# 256. SSE Is Projection

reload：

``` text
query API
```

为 source of truth。

------------------------------------------------------------------------

# 257. Observability Metrics

建议：

``` text
qsp_strategy_mutation_proposals_total{source,status,intent}
qsp_strategy_mutation_plans_total{status}
qsp_strategy_mutation_applications_total{status}
qsp_strategy_mutation_operations_total{type}
qsp_strategy_mutation_rejections_total{reason}
qsp_strategy_mutation_noop_total
qsp_strategy_mutation_semantic_duplicate_total
qsp_strategy_mutation_drafts_materialized_total{source}
qsp_strategy_mutation_experiment_drafts_total{source}
```

------------------------------------------------------------------------

# 258. No High-Cardinality Tags

禁止：

``` text
strategyVersionId
proposalId
planId
artifactId
sessionId
actorId
hash
```

作为 metric tag。

------------------------------------------------------------------------

# 259. Alerts

AI Mutation 属研究能力。

默认不需要影响 Live。

可告警：

``` text
mutation internal failure spike
policy missing
capability registry mismatch
materialization consistency failure
lineage persistence failure
```

------------------------------------------------------------------------

# 260. Mutation Failure Does Not Kill Trading

正式：

``` text
Evolution subsystem failure
≠ Live incident
```

------------------------------------------------------------------------

# 261. Structured Logs

字段建议：

``` text
mutationProposalId
mutationPlanId
mutationApplicationId
sourceType
baseStrategyVersionId
planHash
policyVersion
engineVersion
operationCount
status
reasonCode
derivedStrategyVersionId
```

------------------------------------------------------------------------

# 262. No Full AI Prompt In Mutation Logs

日志只引用：

``` text
sourceArtifactId
```

------------------------------------------------------------------------

# 263. Configuration

技术配置建议：

``` text
qsp.evolution.mutation.enabled=false
qsp.evolution.mutation.active-policy
qsp.evolution.mutation.max-concurrent-applications
qsp.evolution.mutation.materialization-enabled=false
```

------------------------------------------------------------------------

# 264. Safe Default

生产环境推荐：

``` text
qsp.evolution.mutation.enabled=false
```

直到研究能力部署完成。

------------------------------------------------------------------------

# 265. Materialization Separate Flag

即使 preview/validation enabled：

``` text
materialization
```

可保持 false。

------------------------------------------------------------------------

# 266. No Live Dependency

Mutation disabled：

``` text
Live core unaffected
```

------------------------------------------------------------------------

# 267. Test Strategy

必须覆盖：

``` text
proposal lineage
policy validation
typed target
protected fields
operation conflicts
parameter bounds
indicator support
signal validation
exit validation
config validation
mutation budget
canonical ordering
determinism
no-op
semantic duplicate
materialization idempotency
lineage
parameter-space routing
concurrency
restart
module boundaries
PostgreSQL Testcontainers
```

------------------------------------------------------------------------

# 268. Test --- AI Artifact Required

invalid artifact type：

``` text
reject
```

------------------------------------------------------------------------

# 269. Test --- Artifact Status

non-VALIDATED source rejected。

------------------------------------------------------------------------

# 270. Test --- Review Required

review missing：

``` text
reject
```

------------------------------------------------------------------------

# 271. Test --- Proposal Immutable

正式 proposal不能修改。

------------------------------------------------------------------------

# 272. Test --- SINGLE_CANDIDATE Concrete

range value rejected。

------------------------------------------------------------------------

# 273. Test --- PARAMETER_SPACE Routed

不会进入 Mutation Engine。

------------------------------------------------------------------------

# 274. Test --- Structural Variant Concrete

可进入 engine。

------------------------------------------------------------------------

# 275. Test --- AI Lineage

artifact/session/evidence hash完整。

------------------------------------------------------------------------

# 276. Test --- Human Proposal

使用同一 engine。

------------------------------------------------------------------------

# 277. Test --- Missing Policy

blocked。

------------------------------------------------------------------------

# 278. Test --- Policy Immutable

ACTIVE不能改。

------------------------------------------------------------------------

# 279. Test --- Protected Field Strategy ID

reject。

------------------------------------------------------------------------

# 280. Test --- Protected Field Champion Status

reject。

------------------------------------------------------------------------

# 281. Test --- Protected Field Live Config

reject。

------------------------------------------------------------------------

# 282. Test --- No Arbitrary JSON Patch

Public API schema不存在 generic patch。

------------------------------------------------------------------------

# 283. Test --- No Reflection Mutation

Architecture/code test。

------------------------------------------------------------------------

# 284. Test --- Operation Type Allowlist

unknown type rejected。

------------------------------------------------------------------------

# 285. Test --- Typed Target

raw string arbitrary path rejected。

------------------------------------------------------------------------

# 286. Test --- Decimal Canonicalization

`0.10` / semantic equivalent canonical hash stable。

------------------------------------------------------------------------

# 287. Test --- Expected Old Value Match

match PASS。

------------------------------------------------------------------------

# 288. Test --- Expected Old Value Mismatch

STALE/INVALID。

------------------------------------------------------------------------

# 289. Test --- Canonical Operation Ordering

input list顺序不同，plan/result hash相同。

------------------------------------------------------------------------

# 290. Test --- Same Target Conflict

reject。

------------------------------------------------------------------------

# 291. Test --- Add Remove Conflict

reject。

------------------------------------------------------------------------

# 292. Test --- Operation Budget

exceeded reject。

------------------------------------------------------------------------

# 293. Test --- Structural Budget

exceeded reject。

------------------------------------------------------------------------

# 294. Test --- Parameter Min

below min reject。

------------------------------------------------------------------------

# 295. Test --- Parameter Max

above max reject。

------------------------------------------------------------------------

# 296. Test --- Allowed Enum

unsupported value reject。

------------------------------------------------------------------------

# 297. Test --- Unsupported Indicator

reject。

------------------------------------------------------------------------

# 298. Test --- Arbitrary Class Indicator

reject。

------------------------------------------------------------------------

# 299. Test --- Remove Missing Indicator

reject。

------------------------------------------------------------------------

# 300. Test --- Remove Used Indicator

Signal dependency validator rejects。

------------------------------------------------------------------------

# 301. Test --- Add Indicator

supported definition passes。

------------------------------------------------------------------------

# 302. Test --- Warmup Increase

compatibility report正确。

------------------------------------------------------------------------

# 303. Test --- Warmup No Dataset Query

Engine无 repository dependency。

------------------------------------------------------------------------

# 304. Test --- Weight Mutation

valid weight applied。

------------------------------------------------------------------------

# 305. Test --- No Silent Weight Renormalization

other weights unchanged。

------------------------------------------------------------------------

# 306. Test --- Invalid Signal Threshold

reject。

------------------------------------------------------------------------

# 307. Test --- Signal Edge Immutable

无 mutation target可改变 edge rules。

------------------------------------------------------------------------

# 308. Test --- Signal Enum Immutable

无 mutation target可新增 state。

------------------------------------------------------------------------

# 309. Test --- Exit Mode Allowed

policy允许时合法转换。

------------------------------------------------------------------------

# 310. Test --- Exit Mode Disallowed

reject。

------------------------------------------------------------------------

# 311. Test --- Invalid Exit Parameter

reject。

------------------------------------------------------------------------

# 312. Test --- No Stop Loss Injection

unsupported exit field/mode rejected。

------------------------------------------------------------------------

# 313. Test --- SIGNAL_AND_PROFIT Semantics Immutable

cannot mutate engine semantic。

------------------------------------------------------------------------

# 314. Test --- Tunable Config

tunable key passes。

------------------------------------------------------------------------

# 315. Test --- Untunable Config

reject。

------------------------------------------------------------------------

# 316. Test --- Dataset Mutation

reject。

------------------------------------------------------------------------

# 317. Test --- Fee Model Mutation

reject。

------------------------------------------------------------------------

# 318. Test --- Slippage Mutation

reject。

------------------------------------------------------------------------

# 319. Test --- Initial Capital Mutation

reject。

------------------------------------------------------------------------

# 320. Test --- Runtime Revision Mutation

reject。

------------------------------------------------------------------------

# 321. Test --- Plan Hash Deterministic

通过。

------------------------------------------------------------------------

# 322. Test --- Plan Hash Metadata Independent

UUID/time不影响。

------------------------------------------------------------------------

# 323. Test --- Base Hash Mismatch

reject。

------------------------------------------------------------------------

# 324. Test --- Validation Status INVALID

business invalid不抛未捕获异常。

------------------------------------------------------------------------

# 325. Test --- Capability Missing

INDETERMINATE。

------------------------------------------------------------------------

# 326. Test --- Pure Engine No Repository

Architecture test。

------------------------------------------------------------------------

# 327. Test --- Pure Engine No AI

Architecture test。

------------------------------------------------------------------------

# 328. Test --- Pure Engine No Clock

Architecture test。

------------------------------------------------------------------------

# 329. Test --- Engine No ID Allocation

通过。

------------------------------------------------------------------------

# 330. Test --- Engine Determinism

同 frozen input 相同 result/application hash。

------------------------------------------------------------------------

# 331. Test --- Engine No Randomness

通过。

------------------------------------------------------------------------

# 332. Test --- Application APPLIED

semantic result differs from base。

------------------------------------------------------------------------

# 333. Test --- NO_OP

不创建 DRAFT。

------------------------------------------------------------------------

# 334. Test --- REJECTED Structured

reasons完整。

------------------------------------------------------------------------

# 335. Test --- Semantic Diff

事实变化正确。

------------------------------------------------------------------------

# 336. Test --- Diff No Quality Judgment

无 better/worse field。

------------------------------------------------------------------------

# 337. Test --- Compatibility Not Performance

无 PnL/winrate自动结论。

------------------------------------------------------------------------

# 338. Test --- Definition Validator

Mutation结果通过strategy validator。

------------------------------------------------------------------------

# 339. Test --- No Runtime Evaluation

Engine不调用 StrategyRuntime。

------------------------------------------------------------------------

# 340. Test --- No Backtest

Engine不调用 Backtest。

------------------------------------------------------------------------

# 341. Test --- Application Hash

UUID独立。

------------------------------------------------------------------------

# 342. Test --- Engine Version

版本进入 plan/application hash。

------------------------------------------------------------------------

# 343. Test --- Materialization Creates DRAFT

status必为DRAFT。

------------------------------------------------------------------------

# 344. Test --- No Candidate Status

materialization不能设CANDIDATE。

------------------------------------------------------------------------

# 345. Test --- No Shadow Status

不能设SHADOW。

------------------------------------------------------------------------

# 346. Test --- No Champion Status

不能设CHAMPION。

------------------------------------------------------------------------

# 347. Test --- Base Immutable

hash unchanged。

------------------------------------------------------------------------

# 348. Test --- Position Unchanged

existing positions无任何mutation side effect。

------------------------------------------------------------------------

# 349. Test --- Champion Unchanged

通过。

------------------------------------------------------------------------

# 350. Test --- Live Runtime Unchanged

no reload/activation event。

------------------------------------------------------------------------

# 351. Test --- Lineage Created

base→derived完整。

------------------------------------------------------------------------

# 352. Test --- Lineage Hash

deterministic。

------------------------------------------------------------------------

# 353. Test --- Semantic Duplicate Draft

reuse existing DRAFT / no clone。

------------------------------------------------------------------------

# 354. Test --- Semantic Duplicate Non-Draft

返回 existing version ref，不绕 lifecycle。

------------------------------------------------------------------------

# 355. Test --- Human Version Policy

AI suggested label不绕unique。

------------------------------------------------------------------------

# 356. Test --- Materialization Idempotent

重复调用 same derived id。

------------------------------------------------------------------------

# 357. Test --- Crash After Draft Create

recovery通过 lineage/idempotency关联。

------------------------------------------------------------------------

# 358. Test --- No Draft Without Lineage

事务不变量。

------------------------------------------------------------------------

# 359. Test --- Parameter Space No Draft Explosion

不会批量strategy version。

------------------------------------------------------------------------

# 360. Test --- Experiment Parameter Tunable

untunable parameter proposal rejected。

------------------------------------------------------------------------

# 361. Test --- Candidate Count Guard

过大 parameter space rejected。

------------------------------------------------------------------------

# 362. Test --- No Random Sampling

V1无隐藏sampling。

------------------------------------------------------------------------

# 363. Test --- Experiment Draft Only

不能直接 READY/RUNNING。

------------------------------------------------------------------------

# 364. Test --- Proposal Count Guard

超过每session上限 rejected。

------------------------------------------------------------------------

# 365. Test --- No AI Ranking Shortcut

rank不决定promotion/materialization。

------------------------------------------------------------------------

# 366. Test --- Proposal Review Independent

每个 proposal独立。

------------------------------------------------------------------------

# 367. Test --- Base Champion Produces Draft

Champion不变。

------------------------------------------------------------------------

# 368. Test --- Base Retired Produces Draft

Retired不reactivate。

------------------------------------------------------------------------

# 369. Test --- Platform Semantics Protected

SignalEdge/PnL/Order等不可变。

------------------------------------------------------------------------

# 370. Test --- Code Change Recommendation

不能通过 MutationPlan应用。

------------------------------------------------------------------------

# 371. Test --- Evidence Refs Exist

不存在 evidence rejected。

------------------------------------------------------------------------

# 372. Test --- No Fabricated Backtest Ref

rejected。

------------------------------------------------------------------------

# 373. Test --- Rationale Non-Executable

Runtime不读取 rationale。

------------------------------------------------------------------------

# 374. Test --- Validation Plan Non-Executing

不自动启动 research。

------------------------------------------------------------------------

# 375. Test --- Application Immutable

semantic fields不能改。

------------------------------------------------------------------------

# 376. Test --- Retired Policy Frozen Plan

可按 frozen policy apply。

------------------------------------------------------------------------

# 377. Test --- Missing Frozen Capability

不能偷偷用new capability。

------------------------------------------------------------------------

# 378. Test --- Revalidate New Capability

产生新 Plan/application lineage。

------------------------------------------------------------------------

# 379. Test --- Audit Append-Only

通过。

------------------------------------------------------------------------

# 380. Test --- AI Actor Materialization Review

review-required时不能自助materialize。

------------------------------------------------------------------------

# 381. Test --- Preview Non-Binding

无 StrategyVersion。

------------------------------------------------------------------------

# 382. Test --- Preview Same Engine

result hash与正式apply一致。

------------------------------------------------------------------------

# 383. Test --- No AI-on-AI Translation

Mutation service无 AIModelGateway dependency。

------------------------------------------------------------------------

# 384. Test --- Persistence Restart

plans/applications/lineage恢复。

------------------------------------------------------------------------

# 385. Test --- Concurrent Materialization

same Plan只创建一个DRAFT。

------------------------------------------------------------------------

# 386. Test --- Metrics Cardinality

通过。

------------------------------------------------------------------------

# 387. Architecture Tests

必须断言：

``` text
evolution mutation engine has no AIModelGateway dependency
evolution mutation engine has no repository dependency
evolution mutation engine has no Binance dependency
evolution mutation engine has no QspClock dependency
evolution does not access strategy.internal
evolution does not access experiment.internal
strategy does not depend on ai.internal
strategy does not depend on evolution.internal
AI module cannot set StrategyVersion status beyond controlled DRAFT materialization path
Mutation service has no LiveTradingControl mutation dependency
Mutation service has no RiskPolicy mutation dependency
Mutation service has no Promotion approval dependency
Mutation service has no LiveExecutionGateway dependency
```

------------------------------------------------------------------------

# 388. PostgreSQL Testcontainers

覆盖：

``` text
policy version uniqueness
one active policy per scope
proposal source idempotency
plan uniqueness
operation persistence/order
application one-per-plan
materialization idempotency
lineage persistence
semantic duplicate handling
audit append-only
concurrent apply/materialize
restart recovery
```

------------------------------------------------------------------------

# 389. Performance

Mutation 不在 Live hot path。

但必须：

``` text
bounded plan size
bounded operation count
bounded context load
no full strategy history scan
no model call
no backtest call
```

------------------------------------------------------------------------

# 390. Mutation Complexity

单 Plan 应是：

``` text
small bounded delta
```

而不是完整平台重写。

------------------------------------------------------------------------

# 391. Batch AI Proposals

若一个 artifact 有多个 proposals：

``` text
process independently
bounded concurrency
stable proposal ordinal
```

------------------------------------------------------------------------

# 392. No Unbounded CompletableFuture

使用：

``` text
bounded executor
```

------------------------------------------------------------------------

# 393. Implementation Tasks

## Task 1 --- Evolution Mutation Domain

实现：

``` text
StrategyMutationProposal
StrategyMutationPolicy
StrategyMutationPolicyVersion
MutationIntent
MutationSourceType
```

## Task 2 --- Typed Mutation Operations

实现：

``` text
MutationOperation
MutationOperationType
MutationTargetRef
TypedMutationValue
```

禁止 generic patch/reflection。

## Task 3 --- Mutation Policy

实现：

``` text
allowed operations
allowed targets
protected fields
parameter bounds
structural rules
mutation budget
indicator allowlist
```

## Task 4 --- Proposal Adapter

从 11A：

``` text
CandidateStrategyProposal
```

确定性映射。

不额外调用 AI。

## Task 5 --- Plan Factory

实现：

``` text
StrategyMutationPlanFactory
canonical operation ordering
plan hash
```

## Task 6 --- Plan Validation

实现：

``` text
MutationPlanValidation
conflicts
budget
bounds
capability
expected old values
```

## Task 7 --- Indicator Capability Snapshot

实现/复用 04B registry metadata snapshot。

## Task 8 --- Pure Mutation Engine

实现：

``` text
StrategyMutationEngine
MUTATION_ENGINE_V1
```

无 I/O、无随机。

## Task 9 --- Definition Application

实现：

``` text
config
indicator
signal
exit
```

绝对值 mutation。

## Task 10 --- Semantic Validators

复用/补齐：

``` text
StrategyDefinitionValidator
IndicatorRequirementValidator
SignalDefinitionValidator
ExitDefinitionValidator
StrategyConfigValidator
```

## Task 11 --- Warm-Up Compatibility

计算：

``` text
before/after requiredWarmupBars
```

## Task 12 --- Semantic Diff / Compatibility

实现 immutable：

``` text
StrategySemanticDiff
MutationCompatibilityReport
```

## Task 13 --- Application Persistence

实现：

``` text
StrategyMutationApplication
applicationHash
```

## Task 14 --- DRAFT Materialization

通过 `strategy.api`：

``` text
CreateDerivedStrategyDraftCommand
```

只创建 DRAFT。

## Task 15 --- Lineage

实现：

``` text
StrategyVersionLineage
```

## Task 16 --- Semantic Duplicate Detection

避免相同 semantic StrategyVersion 爆炸。

## Task 17 --- Parameter Space Routing

AI range proposal：

``` text
→ Experiment DRAFT
```

复用 07A。

## Task 18 --- Idempotency / Crash Recovery

覆盖：

``` text
proposal
plan
application
materialization
```

## Task 19 --- Audit

实现 append-only mutation audit。

## Task 20 --- Public API

实现 221～224 节。

## Task 21 --- Persistence

Flyway + jOOQ 实现 233 节。

## Task 22 --- Frontend

实现：

``` text
AI Proposal
Mutation Plan
Operations
Diff
Compatibility
DRAFT materialization
Lineage
Experiment routing
```

## Task 23 --- Observability

metrics / alerts / structured logs。

## Task 24 --- Tests

实现 267～388 节。

------------------------------------------------------------------------

# 394. Acceptance Criteria

完成后必须满足：

1.  AI Proposal 与 Mutation Plan 分离。
2.  Mutation Plan 与 StrategyVersion 分离。
3.  Mutation Result 与 Candidate validation 分离。
4.  DRAFT 不等于 CANDIDATE。
5.  DRAFT 不等于 SHADOW。
6.  DRAFT 不等于 CHAMPION。
7.  Mutation 不等于 Promotion。
8.  Mutation 不等于 Experiment result。
9.  Mutation 不修改 Live config。
10. Mutation 不修改 RiskPolicy。
11. Mutation 不修改 execution policy。
12. Mutation Engine deterministic。
13. Mutation Engine I/O-free。
14. Mutation Engine 不调用 AI。
15. Mutation Engine 不调用 DB。
16. Mutation Engine 不调用 Binance。
17. Mutation Engine 不调用 wall clock。
18. Mutation Engine 不修改 Base。
19. Mutation Engine 不修改 Position。
20. Mutation Engine 不修改 Champion。
21. Mutation Engine 不生成Java代码。
22. mutations全部typed allowlist。
23. targets全部schema-valid。
24. AI plans保留evidence lineage。
25. same frozen inputs→same semantic result。
26. PostgreSQL是mutation lineage source of truth。
27. AI artifact type必须正确。
28. artifact status必须满足。
29. review policy满足。
30. review不等于Candidate approval。
31. CandidateStrategyProposal字段完整。
32. Proposal immutable。
33. MutationIntent支持SINGLE_CANDIDATE。
34. 支持PARAMETER_SPACE。
35. 支持STRUCTURAL_VARIANT。
36. single candidate不接受range。
37. parameter space路由Experiment。
38. StrategyMutationProposal完成。
39. source type支持AI/HUMAN/SYSTEM。
40. Human proposal复用同一engine。
41. AI lineage完整。
42. Proposal status完整。
43. StrategyMutationPolicy完成。
44. PolicyVersion完成。
45. Policy ACTIVE immutable。
46. Missing policy阻止materialization。
47. MutationPolicy与LiveRiskPolicy分离。
48. protected fields完整。
49. protected target rejected。
50. no generic reflection mutation。
51. no arbitrary JSON Patch。
52. MutationOperation完成。
53. operation types完整。
54. V1使用absolute value。
55. no relative compounding ambiguity。
56. typed MutationTargetRef完成。
57. raw arbitrary path rejected。
58. TypedMutationValue完成。
59. BigDecimal canonical。
60. expected old value支持。
61. expected mismatch rejected。
62. input order不影响semantic result。
63. canonical operation ordering完成。
64. same target conflict rejected。
65. add/remove same indicator conflict rejected。
66. structural rules完成。
67. mutation budget完成。
68. mutation budget不是financial risk。
69. parameter bounds完成。
70. mutation bounds不替代domain validator。
71. indicator allowlist完成。
72. arbitrary indicator class rejected。
73. IndicatorCapabilitySnapshot完成。
74. capability hash冻结。
75. indicator UPSERT为完整definition。
76. no hidden partial merge。
77. remove missing indicator rejected。
78. removed indicator dependency被验证。
79. unused new indicator有明确warning/policy。
80. warm-up重新计算。
81. warm-up before/after可审计。
82. engine不查询dataset。
83. dataset warm-up兼容后续检查。
84. signal weight mutation受schema控制。
85. no silent weight normalization。
86. multiple weight change必须显式。
87. signal threshold validation完成。
88. Signal Edge semantics不可mutation。
89. SignalState不可扩展。
90. SignalCalculationStatus不可mutation。
91. ExitMode仅现有正式值。
92. exit mode change受policy控制。
93. exit params复用05F语义。
94. no stop-loss injection。
95. SIGNAL_AND_PROFIT语义不可偷换。
96. trailing algorithm不可改写。
97. StrategyConfig只允许research-mutable keys。
98. tunable与07A对齐。
99. untunable key rejected。
100. dataset revision不是mutation target。
101. fee model不是mutation target。
102. slippage model不是mutation target。
103. initial capital不是mutation target。
104. execution model不是mutation target。
105. symbol rules revision不是mutation target。
106. runtime revision不是mutation target。
107. clock/random seed不是mutation target。
108. StrategyMutationPlan完成。
109. Plan status完整。
110. VALID Plan immutable。
111. Plan hash canonical。
112. Plan hash排除metadata。
113. Base definition/config hash绑定。
114. stale base rejected。
115. MutationPlanValidation完成。
116. VALID/INVALID/INDETERMINATE完成。
117. validation checks完整。
118. pre/post application validation分离。
119. StrategyMutationEngine接口完成。
120. pure engine无framework side effects。
121. engine input全部frozen。
122. MutationApplicationResult完成。
123. APPLIED完成。
124. NO_OP完成。
125. NO_OP不创建Draft。
126. REJECTED structured。
127. FAILED仅internal failure。
128. semantic diff完成。
129. diff不包含better/worse。
130. compatibility report完成。
131. compatibility不是performance评价。
132. Strategy validator复用。
133. Indicator validator复用。
134. Signal validator复用。
135. Exit validator复用。
136. Config validator复用。
137. engine不run StrategyRuntime。
138. engine不run Backtest。
139. engine不run Experiment。
140. engine不run Walk-Forward。
141. engine不run Shadow。
142. applicationHash canonical。
143. determinism invariant成立。
144. UUID不影响applicationHash。
145. engine version显式。
146. engine version变化可追溯。
147. V1无randomness。
148. materialization service完成。
149. materialization preconditions完整。
150. CreateDerivedStrategyDraftCommand完成。
151. materialization result完成。
152. created status必为DRAFT。
153. materialization无DRAFT→CANDIDATE权限。
154. Base unchanged。
155. Existing Positions unchanged。
156. Champion unchanged。
157. Live runtime不自动reload。
158. StrategyVersionLineage完成。
159. lineage type完成。
160. lineage immutable。
161. lineage hash canonical。
162. semantic duplicate检测完成。
163. duplicate DRAFT可复用。
164. duplicate non-DRAFT不绕生命周期。
165. AI不能authoritative human version。
166. naming policy authoritative。
167. materialization idempotent。
168. crash recovery可关联已有Draft。
169. no Draft without lineage。
170. materialization事务bounded。
171. PARAMETER_SPACE不走MutationEngine批量Draft。
172. AIExperimentParameterSpaceProposal完成。
173. Experiment proposal字段完整。
174. 07A parameter typing保留。
175. tunable enforcement保留。
176. candidate count guard保留。
177. research conditions uniform。
178. candidate count estimate deterministic。
179. too many candidates不silent truncate。
180. no hidden random sampling。
181. Experiment materialization只到DRAFT。
182. AI不能启动READY/RUNNING Experiment。
183. concrete mutation与range experiment分离。
184. proposal count guard完成。
185. excess proposals不silent drop。
186. no AI ranking shortcut。
187. proposal review独立。
188. review不等于promotion。
189. reason codes完成。
190. Base status policy完成。
191. DRAFT base行为明确。
192. Retired base不reactivate。
193. Champion base只派生Draft。
194. old Position不rebind。
195. runtime revision与definition分离。
196. compatibility report记录runtime support。
197. platform semantics不可mutation。
198. software logic change走human dev process。
199. candidate definition保持data-driven。
200. operation evidence refs完成。
201. evidence refs必须存在。
202. fabricated evidence rejected。
203. rationale非运行时输入。
204. expected tradeoffs标记hypothesis。
205. validation plan指向正式研究链。
206. validation plan不自动执行。
207. StrategyMutationApplication完成。
208. application immutable。
209. materialization ref只写一次。
210. application retry使用frozen policy。
211. retired frozen policy仍可重现Plan。
212. capability change不偷换。
213. missing frozen capability阻止apply。
214. new capability需要new Plan。
215. mutation policy revision同理。
216. mutation audit完成。
217. audit actions完整。
218. audit append-only。
219. actor类型可区分。
220. review-required时AI不能自materialize。
221. Public Evolution API完成。
222. Experiment routing API完成。
223. preview API可用。
224. preview non-binding。
225. preview与正式使用同一engine。
226. Application Service完成。
227. engine不分配ID。
228. engine不设置时间。
229. PlanFactory deterministic。
230. AI artifact到proposal mapping deterministic。
231. no hidden AI translation。
232. persistence tables完成。
233. policy version unique。
234. active policy constraint完成。
235. proposal source idempotency完成。
236. plan uniqueness完成。
237. operation persistence完成。
238. application one-per-plan完成。
239. lineage uniqueness完成。
240. semantic duplicate处理显式。
241. no hard delete formal records。
242. frontend Strategy Evolution完成。
243. Proposal view完成。
244. Operation table完成。
245. Semantic Diff完成。
246. Compatibility Panel完成。
247. preview不展示伪造measured performance。
248. Materialize button明确Create DRAFT。 249.无Deploy/Promote误导。
249. parameter-space UI创建Experiment DRAFT。
250. Lineage view完成。
251. duplicate view链接existing version。
252. SSE完成。
253. SSE不是source of truth。
254. mutation metrics完成。
255. metrics无高基数IDs。
256. alerts完成。
257. mutation failure不触发Live kill。
258. structured logs完成。
259. logs不包含完整AI prompt。
260. mutation enabled有safe default。
261. materialization可单独disabled。
262. Live core不依赖Mutation subsystem。
263. AI Artifact Required Test通过。
264. Artifact Status Test通过。
265. Review Required Test通过。
266. Proposal Immutable Test通过。
267. SINGLE_CANDIDATE Concrete Test通过。
268. PARAMETER_SPACE Routed Test通过。
269. Structural Variant Test通过。
270. AI Lineage Test通过。
271. Human Proposal Test通过。
272. Missing Policy Test通过。
273. Policy Immutable Test通过。
274. Protected Strategy ID Test通过。
275. Protected Champion Status Test通过。
276. Protected Live Config Test通过。
277. No Arbitrary JSON Patch Test通过。
278. No Reflection Mutation Test通过。
279. Operation Allowlist Test通过。
280. Typed Target Test通过。
281. Decimal Canonicalization Test通过。
282. Expected Old Value Match Test通过。
283. Expected Old Value Mismatch Test通过。
284. Canonical Ordering Test通过。
285. Same Target Conflict Test通过。
286. Add Remove Conflict Test通过。
287. Operation Budget Test通过。
288. Structural Budget Test通过。
289. Parameter Min Test通过。
290. Parameter Max Test通过。
291. Allowed Enum Test通过。
292. Unsupported Indicator Test通过。
293. Arbitrary Class Indicator Test通过。
294. Remove Missing Indicator Test通过。
295. Remove Used Indicator Test通过。
296. Add Indicator Test通过。
297. Warmup Increase Test通过。
298. Warmup No Dataset Query Test通过。
299. Weight Mutation Test通过。
300. No Silent Weight Renormalization Test通过。
301. Invalid Signal Threshold Test通过。
302. Signal Edge Immutable Test通过。
303. Signal Enum Immutable Test通过。
304. Exit Mode Allowed Test通过。
305. Exit Mode Disallowed Test通过。
306. Invalid Exit Parameter Test通过。
307. No Stop Loss Injection Test通过。
308. SIGNAL_AND_PROFIT Immutable Test通过。
309. Tunable Config Test通过。
310. Untunable Config Test通过。
311. Dataset Mutation Test通过。
312. Fee Model Mutation Test通过。
313. Slippage Mutation Test通过。
314. Initial Capital Mutation Test通过。
315. Runtime Revision Mutation Test通过。
316. Plan Hash Deterministic Test通过。
317. Plan Hash Metadata Test通过。
318. Base Hash Mismatch Test通过。
319. Validation INVALID Test通过。
320. Capability Missing Test通过。
321. Pure Engine No Repository Test通过。
322. Pure Engine No AI Test通过。
323. Pure Engine No Clock Test通过。
324. Engine No ID Allocation Test通过。
325. Engine Determinism Test通过。
326. Engine No Randomness Test通过。
327. Application APPLIED Test通过。
328. NO_OP Test通过。
329. REJECTED Structured Test通过。
330. Semantic Diff Test通过。
331. Diff No Quality Judgment Test通过。
332. Compatibility Not Performance Test通过。
333. Definition Validator Test通过。
334. No Runtime Evaluation Test通过。
335. No Backtest Test通过。
336. Application Hash Test通过。
337. Engine Version Test通过。
338. Materialization DRAFT Test通过。
339. No Candidate Status Test通过。
340. No Shadow Status Test通过。
341. No Champion Status Test通过。
342. Base Immutable Test通过。
343. Position Unchanged Test通过。
344. Champion Unchanged Test通过。
345. Live Runtime Unchanged Test通过。
346. Lineage Created Test通过。
347. Lineage Hash Test通过。
348. Semantic Duplicate Draft Test通过。
349. Semantic Duplicate Non-Draft Test通过。
350. Human Version Policy Test通过。
351. Materialization Idempotent Test通过。
352. Crash Recovery Test通过。
353. No Draft Without Lineage Test通过。
354. Parameter Space No Draft Explosion Test通过。
355. Experiment Parameter Tunable Test通过。
356. Candidate Count Guard Test通过。
357. No Random Sampling Test通过。
358. Experiment Draft Only Test通过。
359. Proposal Count Guard Test通过。
360. No AI Ranking Shortcut Test通过。
361. Proposal Review Independent Test通过。
362. Base Champion Produces Draft Test通过。
363. Base Retired Produces Draft Test通过。
364. Platform Semantics Protected Test通过。
365. Code Change Recommendation Test通过。
366. Evidence Refs Exist Test通过。
367. No Fabricated Backtest Ref Test通过。
368. Rationale Non-Executable Test通过。
369. Validation Plan Non-Executing Test通过。
370. Application Immutable Test通过。
371. Retired Policy Frozen Plan Test通过。
372. Missing Frozen Capability Test通过。
373. Revalidate New Capability Test通过。
374. Audit Append-Only Test通过。
375. AI Actor Materialization Review Test通过。
376. Preview Non-Binding Test通过。
377. Preview Same Engine Test通过。
378. No AI-on-AI Translation Test通过。
379. Persistence Restart Test通过。
380. Concurrent Materialization Test通过。
381. Metrics Cardinality Test通过。
382. Architecture Tests通过。
383. PostgreSQL Testcontainers Tests通过。
384. bounded mutation/performance tests通过。
385. `mvn test`通过。
386. `mvn verify`通过。

------------------------------------------------------------------------

# 395. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Mutation Proposal:
- source types:
- AI artifact mapping:
- review requirements:
- intents:
- evidence lineage:

Mutation Policy:
- versioning:
- allowlist:
- protected fields:
- parameter bounds:
- structural rules:
- mutation budget:
- indicator allowlist:

Mutation Operations:
- types:
- typed targets:
- typed values:
- expected old value:
- conflicts:
- canonical ordering:

Mutation Plan:
- factory:
- validation:
- hash:
- frozen base:
- capability snapshot:

Mutation Engine:
- engine version:
- determinism:
- config mutation:
- indicator mutation:
- signal mutation:
- exit mutation:
- validators:
- warm-up compatibility:
- no-op:
- diff:
- compatibility report:
- application hash:

Materialization:
- CreateDerivedStrategyDraftCommand:
- DRAFT-only enforcement:
- semantic duplicate handling:
- idempotency:
- crash recovery:

Lineage:
- base:
- derived:
- source artifact:
- research session:
- evidence set:
- plan/application hashes:

Parameter Space Routing:
- Experiment DRAFT:
- candidate count guard:
- tunable enforcement:
- no draft explosion:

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
- random mutation
- genetic algorithm
- crossover
- population evolution
- Bayesian optimization
- reinforcement learning
- AI code generation/deployment
- autonomous candidate validation
- autonomous promotion
- automatic Live strategy replacement
- automatic risk policy mutation

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 396. Final Constraint

QSP Strategy Mutation 必须始终遵循：

``` text
research evidence
→ AI/Human concrete proposal
→ typed mutation proposal
→ frozen mutation policy
→ frozen base hashes
→ deterministic mutation plan
→ pure Mutation Engine
→ semantic validation
→ immutable mutation application
→ DRAFT StrategyVersion
→ research validation chain
```

对于范围型建议：

``` text
research evidence
→ parameter-space proposal
→ Experiment DRAFT
→ deterministic candidate generation
→ Backtest
```

绝不：

``` text
AI proposes threshold
→ edit Champion in place
```

绝不：

``` text
AI proposes new exit
→ change open Position behavior
```

绝不：

``` text
AI proposal
→ CANDIDATE
```

绝不：

``` text
AI proposal
→ SHADOW
```

绝不：

``` text
AI proposal
→ CHAMPION
```

绝不：

``` text
AI proposal
→ Live Trading
```

绝不：

``` text
AI proposal
→ RiskPolicy mutation
```

绝不：

``` text
AI says “change Java logic”
→ dynamic code execution
```

绝不：

``` text
parameter range
→ generate thousands of StrategyVersion rows
```

绝不：

``` text
mutation result
→ claim better performance
```

必须始终成立：

``` text
CandidateStrategyProposal
= research suggestion

StrategyMutationPolicy
= allowed research mutation boundary

StrategyMutationPlan
= exact immutable set of typed changes

StrategyMutationEngine
= deterministic pure transformation

StrategySemanticDiff
= factual change description

MutationCompatibilityReport
= research compatibility, not performance

DRAFT StrategyVersion
= controlled materialized candidate definition

Experiment
= parameter-space evaluation mechanism

Backtest / Walk-Forward / Shadow
= empirical validation

Promotion Gate
= Champion governance

Live
= completely outside mutation authority
```

只有当 QSP 能明确回答：

``` text
这个 Candidate Proposal 来自哪个 AI Research Session？
它看过哪些 evidence？
Base StrategyVersion 是哪个？
Base definition/config hash 是什么？
使用的是哪个 MutationPolicy 版本？
允许修改哪些 target？
哪些字段永远受保护？
Plan 里每一项 mutation 的 old/new value 是什么？
为什么这个 operation 被允许？
是否存在同 target 冲突？
是否超过 mutation budget？
Indicator 是否真实受支持？
新增/删除 indicator 后 warm-up 变成多少？
Signal/Exit 定义是否仍合法？
Mutation Engine 使用哪个版本？
同样 frozen input 是否一定得到同样 result hash？
这个 mutation 是否其实是 NO_OP？
是否已经存在 semantic-identical StrategyVersion？
为什么只创建了 DRAFT？
这个 DRAFT 与 Base 的 lineage 是什么？
为什么没有改变 Champion？
为什么没有改变已有 Position？
为什么 range proposal 被送到 Experiment 而不是制造 Draft 爆炸？
这个 Candidate 接下来必须经过哪些 Backtest / Walk-Forward / Shadow 验证？
```

QSP 才具备安全、可审计、可重复地把 AI 研究建议转换为 Strategy Evolution
候选定义的基础。
