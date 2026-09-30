# QSP-11D AI Hypothesis 与 Counterfactual Research v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Capability**: Research Hypothesis / Counterfactual Study / Ablation / Stress Research / Evidence Evaluation  
> **Primary Modules**: `research`, `ai`, `experiment`, `backtest`, `evolution`, `shadow`  
> **Backend**: `unx`  
> **Frontend**: `unm`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md`
> - `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md`
> - `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`
> - `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`
> - `QSP-09B-Shadow-Metrics与Promotion-Evidence-v1.0.md`
> - `QSP-11A-AI-Research-Context与Research-Memory-v1.0.md`
> - `QSP-11B-AI-Strategy-Proposal与Mutation-Engine-v1.0.md`
> - `QSP-11C-AI-Candidate-Validation与Evolution-Loop-v1.0.md`

---

# 1. Objective

11A～11C 已经建立：

```text
Research Context
→ AI Research Artifact
→ Hypothesis / Proposal
→ deterministic Mutation
→ Candidate Validation
→ Research Memory
```

11D 正式回答：

```text
一个研究想法什么时候才算“假设”？
它如何在看到测试结果之前被冻结？
怎样定义可证伪的支持/反对条件？
怎样把“如果把某个参数、组件、Exit、手续费或滑点改变，会发生什么”
转换为可执行、可审计的 Counterfactual Study？
怎样区分真实观察、历史模拟、反事实模拟、解释和因果主张？
怎样防止先看结果再改规则、只挑有利样本、只记录成功实验，
以及把一次 Backtest 差异误写成“某指标导致收益提升”？
```

正式研究链：

```text
Research Question
→ ResearchHypothesis
→ Hypothesis Registration
→ frozen HypothesisTestPlan
→ optional CounterfactualResearchPlan
→ deterministic downstream runs
→ immutable Evidence Set
→ HypothesisEvaluation
→ SUPPORTED / NOT_SUPPORTED / INCONCLUSIVE
→ Research Memory
→ optional next research question / proposal
```

Counterfactual 链：

```text
Frozen Baseline
→ explicit Intervention
→ controlled-variable fingerprint
→ matched simulation/evaluation
→ factual delta
→ CounterfactualResult
→ Hypothesis Evidence
```

核心原则：

> **先冻结问题、假设、评估标准和研究条件，再运行测试；测试之后只能产生证据，不能偷偷改写原假设。Counterfactual Simulation 可以回答“在这些建模假设下，如果改变 X，结果如何变化”，但不能自动证明 X 在真实市场中具有因果作用。**

---

# 2. Core Invariants

必须永久成立：

```text
Hypothesis
≠ Fact

Hypothesis
≠ AI opinion

Hypothesis SUPPORTED
≠ universal truth

Hypothesis NOT_SUPPORTED
≠ opposite hypothesis proven

Hypothesis INCONCLUSIVE
≠ FAIL

Counterfactual Simulation
≠ Observed Fact

Counterfactual Simulation
≠ Causal Proof

Ablation Result
≠ causal attribution by default

Post-hoc explanation
≠ pre-registered confirmation

Exploratory result
≠ confirmatory evidence

Changing evaluation criteria after seeing results
must create a new plan

Changing dataset after seeing results
must create a new study

Changing baseline after seeing results
must create a new study

Changing intervention after seeing results
must create a new study

all planned variants
must remain auditable

null/negative results
must remain auditable

authoritative metrics
must come from QSP calculators

AI
may propose hypothesis

AI
may propose counterfactual study

AI
may interpret evidence

AI
must not set hypothesis status directly

AI
must not fabricate measured evidence

AI
must not convert simulation into Live action

ResearchHypothesisEvaluation
must be deterministic for frozen evidence + definition

same frozen inputs
→ same hypothesis evaluation

PostgreSQL
= hypothesis/counterfactual metadata and evidence lineage source of truth
```

---

# 3. Scope

本规格定义：

```text
ResearchHypothesis refinement
HypothesisOrigin
HypothesisType
HypothesisRegistration
HypothesisTestPlan
HypothesisCriterion
HypothesisEvidenceRequirement
HypothesisEvaluationDefinition
HypothesisEvaluation
EvidenceSufficiency
pre-registration
post-hoc labeling
exploratory vs confirmatory research
replication evidence
CounterfactualResearchStudy
CounterfactualResearchPlan
CounterfactualBaseline
CounterfactualIntervention
CounterfactualVariable
ControlledVariableSet
CounterfactualType
strategy parameter perturbation
component ablation
component addition
exit variant
research-condition stress
fee stress
slippage stress
regime/data slice study
matched-run orchestration
CounterfactualResult
factual delta
attribution boundary
compound intervention
counterfactual evidence
no-look-ahead constraints
anti-cherry-pick rules
planned variant completeness
hypothesis status transitions
AI research integration
Research Memory integration
Candidate/Evolution integration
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
causal inference engine
instrumental variables
difference-in-differences
synthetic control
causal graph inference
structural causal models
do-calculus
propensity matching
p-value based significance engine
automatic multiple-testing correction
Bayesian posterior inference
Monte Carlo causal estimation
automatic hypothesis generation swarm
automatic publication
automatic Champion selection
automatic Live trading
automatic mutation from unsupported claims
automatic risk changes
automatic code changes
```

---

# 5. Research Hypothesis

沿用 11A，正式补充为：

```text
ResearchHypothesis
├── hypothesisId
├── researchQuestionId nullable
├── origin
├── hypothesisType
├── statement
├── scope
├── rationale
├── supportingEvidence
├── contradictingEvidence
├── testablePrediction
├── falsificationCondition
├── proposedTestPlanRef nullable
├── status
├── currentRegistrationId nullable
├── createdBy
├── createdAt
└── hypothesisHash
```

---

# 6. Hypothesis Origin

V1：

```text
PRE_REGISTERED
POST_HOC
EXPLORATORY
```

---

# 7. PRE_REGISTERED

表示：

```text
hypothesis + criteria + test conditions
were frozen before target evidence was observed
```

---

# 8. POST_HOC

表示：

```text
hypothesis was formulated after observing the result
```

---

# 9. EXPLORATORY

表示：

```text
open-ended research
without confirmatory status
```

---

# 10. Origin Is Immutable

创建后不能：

```text
POST_HOC → PRE_REGISTERED
```

---

# 11. Why

防止：

```text
先看结果
→ 再写“我原本就这么假设”
```

---

# 12. Hypothesis Type

V1：

```text
PERFORMANCE
ROBUSTNESS
BEHAVIOR
COMPONENT_CONTRIBUTION
PARAMETER_SENSITIVITY
EXECUTION_SENSITIVITY
REGIME_SPECIFIC
FAILURE_MODE
```

---

# 13. PERFORMANCE

例：

```text
在固定研究条件下，
Candidate B 的 totalReturnRate
相对 Baseline 的 delta
至少达到预注册阈值，
同时不违反指定 drawdown constraint。
```

---

# 14. ROBUSTNESS

例：

```text
某参数变化在 Walk-Forward OOS 中
保持预注册的 robustness PASS。
```

---

# 15. BEHAVIOR

例：

```text
调整 Signal threshold
会降低交易频率，
并维持预设的风险约束。
```

---

# 16. COMPONENT_CONTRIBUTION

例：

```text
移除 TAKER_BUY_RATIO component
会使预注册的 OOS 指标恶化。
```

只能描述：

```text
matched simulation contribution evidence
```

不能直接宣称真实市场因果。

---

# 17. PARAMETER_SENSITIVITY

研究：

```text
某参数在不同合法值下的结果稳定性
```

---

# 18. EXECUTION_SENSITIVITY

研究：

```text
fee/slippage changes
```

这是：

```text
research-condition stress
```

不是 Strategy mutation。

---

# 19. REGIME_SPECIFIC

研究：

```text
在明确 frozen 的 dataset slice / market regime 下
表现是否符合预注册条件
```

---

# 20. FAILURE_MODE

研究：

```text
在什么条件下策略明显退化/失效
```

---

# 21. Hypothesis Status

沿用 11A：

```text
PROPOSED
TESTING
SUPPORTED
NOT_SUPPORTED
INCONCLUSIVE
RETIRED
```

---

# 22. PROPOSED

尚未完成正式注册/测试。

---

# 23. TESTING

必须已有：

```text
immutable HypothesisRegistration
```

---

# 24. SUPPORTED

表示：

```text
frozen evaluation definition
+
sufficient compatible evidence
+
required checks pass
```

仅在 `validityScope` 内成立。

---

# 25. NOT_SUPPORTED

表示：

```text
sufficient compatible evidence
+
one or more falsifying/required checks fail
```

---

# 26. INCONCLUSIVE

表示：

```text
evidence insufficient
undefined required metric
incompatible evidence
research run interrupted
or planned test cannot decide
```

---

# 27. RETIRED

研究不再继续。

历史状态保留。

---

# 28. AI Cannot Set Status

AI 可以建议：

```text
“evidence appears to support hypothesis”
```

正式状态只由：

```text
ResearchHypothesisEvaluationService
```

更新。

---

# 29. Hypothesis Statement

必须：

```text
specific
scoped
testable
```

---

# 30. Bad Statement

禁止：

```text
“这个策略更聪明”
```

---

# 31. Better Statement

例如：

```text
在 DatasetRevision D、
BTCUSDT 15m、
ExecutionModel E、
FeeModel F 下，
将 GREEN threshold 从 0.25 调整为 0.30，
会使 OOS tradeCount 降低，
同时 maxDrawdownMagnitude 不超过预注册上限。
```

---

# 32. Falsification Condition

必须明确：

```text
what evidence would count against the hypothesis
```

---

# 33. No Unfalsifiable Hypothesis

例如：

```text
“市场可能会喜欢这个策略”
```

不能注册为 confirmatory hypothesis。

---

# 34. Validity Scope

至少可包含：

```text
strategyId
baseStrategyVersionId
symbol
interval
dataset revision/range
execution mode
runtime revision
metric schema
evaluator definition
market regime/slice
```

---

# 35. Scope Must Not Be Broadened After Result

如果只测：

```text
BTCUSDT 15m
```

不能把 SUPPORTED 写成：

```text
“适用于所有 crypto/timeframe”
```

---

# 36. Hypothesis Hash

canonical 覆盖：

```text
origin
type
statement
scope
testable prediction
falsification condition
```

排除：

```text
UUID
createdAt
actor
```

---

# 37. Hypothesis Registration

正式：

```text
HypothesisRegistration
├── registrationId
├── hypothesisId
├── hypothesisHash
├── testPlanId
├── testPlanHash
├── evidenceBoundary
├── registeredBy
├── registeredAt
├── registrationStatus
└── registrationHash
```

---

# 38. Registration Status

```text
REGISTERED
SUPERSEDED
CANCELLED
```

---

# 39. Registration Is Immutable

一旦 REGISTERED：

```text
no editing
```

---

# 40. If Plan Changes

创建：

```text
new HypothesisRegistration
```

旧 registration 标：

```text
SUPERSEDED
```

---

# 41. Evidence Boundary

用于证明：

```text
which target results were not yet observed at registration time
```

---

# 42. Evidence Boundary Fields

建议：

```text
knownEvidenceRefs
excludedFutureRunRefs
datasetRevision
evaluationEndTime
registrationContextHash
```

---

# 43. Registration Time Is Audit, Not Sole Proof

不能仅用：

```text
registeredAt < run.completedAt
```

判断 pre-registration。

还要看：

```text
target evidence did not exist / was not in context
```

---

# 44. Pre-Registration Validation

系统必须检查：

```text
target run not already terminal
target result not already included in ResearchContext
target metric snapshot not already referenced
```

---

# 45. Post-Hoc Detection

如果 Proposal 来源 context 已包含目标结果：

```text
origin cannot be PRE_REGISTERED
```

---

# 46. AI Post-Run Hypothesis

默认：

```text
POST_HOC
```

或：

```text
EXPLORATORY
```

---

# 47. To Confirm Post-Hoc Hypothesis

必须创建：

```text
new PRE_REGISTERED hypothesis
```

并使用：

```text
independent future / holdout / new OOS evidence
```

---

# 48. No Same-Evidence Confirmation

不能：

```text
post-hoc hypothesis from Backtest X
→ register
→ reuse Backtest X
→ SUPPORTED
```

---

# 49. Hypothesis Test Plan

正式：

```text
HypothesisTestPlan
├── testPlanId
├── hypothesisId
├── planVersion
├── studyType
├── baselineRef
├── interventionRefs
├── researchConditions
├── primaryCriteria
├── secondaryCriteria
├── evidenceRequirements
├── replicationPolicy
├── undefinedMetricPolicy
├── plannedVariantSet
├── planHash
├── status
├── createdAt
└── immutableAfterRegistration
```

---

# 50. Study Type

V1：

```text
SINGLE_RUN
MATCHED_COUNTERFACTUAL
PARAMETER_SPACE
MULTI_STAGE_VALIDATION
REPLICATION
STRESS_STUDY
```

---

# 51. SINGLE_RUN

使用一个 frozen research run/evaluation。

---

# 52. MATCHED_COUNTERFACTUAL

Baseline 与 Intervention 成对。

---

# 53. PARAMETER_SPACE

复用 07A Experiment。

---

# 54. MULTI_STAGE_VALIDATION

引用：

```text
Backtest
Walk-Forward
Shadow
```

多个 stage evidence。

---

# 55. REPLICATION

验证同类假设在：

```text
independent dataset/window/forward evidence
```

是否重复成立。

---

# 56. STRESS_STUDY

用于：

```text
fee/slippage/execution assumption stress
```

---

# 57. Primary Criteria

正式决定：

```text
SUPPORTED / NOT_SUPPORTED / INCONCLUSIVE
```

---

# 58. Secondary Criteria

用于：

```text
diagnostic context
```

默认不改变主结论。

---

# 59. No Criteria Promotion After Result

看到结果后不能把：

```text
secondary metric
```

改成：

```text
primary
```

继续声称原 hypothesis supported。

必须 new plan。

---

# 60. Hypothesis Criterion

V1 typed：

```text
HypothesisCriterion
├── criterionId
├── criterionType
├── metricRef
├── comparator
├── threshold
├── baselineMetricRef nullable
├── scope
├── required
└── criterionHash
```

---

# 61. Criterion Type

V1：

```text
ABSOLUTE_MINIMUM
ABSOLUTE_MAXIMUM
DELTA_MINIMUM
DELTA_MAXIMUM
STATUS_EQUALS
COUNT_MINIMUM
COVERAGE_MINIMUM
```

---

# 62. No Giant Formula DSL

V1 不实现：

```text
arbitrary expression language
```

---

# 63. Comparator

```text
GT
GTE
LT
LTE
EQ
```

---

# 64. Metric Ref

引用：

```text
registered metric schema key
```

不是自由文本。

---

# 65. Metric Value Authority

来自：

```text
BacktestMetricSet
WalkForward aggregate
ShadowMetricSet
```

---

# 66. Undefined Metric Policy

V1：

```text
INDETERMINATE
FAIL
IGNORE_IF_SECONDARY
```

---

# 67. Default

Required primary metric undefined：

```text
INDETERMINATE
```

---

# 68. Evidence Requirements

```text
HypothesisEvidenceRequirement
├── minimumEvidenceSets
├── requireBacktest
├── requireWalkForward
├── requireShadow
├── requireIndependentReplication
├── requireOOS
├── minimumShadowObservationCount nullable
├── minimumShadowDuration nullable
└── requirementHash
```

---

# 69. Evidence Sufficiency

正式：

```text
SUFFICIENT
INSUFFICIENT
INDETERMINATE
```

---

# 70. Insufficient Evidence

结果：

```text
HypothesisEvaluation = INCONCLUSIVE
```

---

# 71. Not Supported Requires Sufficient Evidence

如果：

```text
data too little
```

不能直接：

```text
NOT_SUPPORTED
```

---

# 72. Replication Policy

建议：

```text
NONE
ONE_INDEPENDENT_REPLICATION
MULTIPLE_INDEPENDENT_REPLICATIONS
```

---

# 73. Independent Evidence

至少在预注册定义中明确不同：

```text
dataset revision/range
OOS window
Shadow campaign
```

之一。

---

# 74. Same Run Re-Evaluation Is Not Replication

改 evaluator：

```text
same evidence
```

仍不是 independent replication。

---

# 75. Planned Variant Set

参数/反事实研究必须冻结：

```text
all variants intended for the study
```

---

# 76. Why

防止：

```text
跑 30 个 variant
只展示最好的 2 个
```

---

# 77. Variant Completeness

Hypothesis evaluation 前检查：

```text
all required planned variants
```

都有 terminal evidence。

---

# 78. Missing Planned Variant

结果：

```text
INCONCLUSIVE
```

除非 plan 明确 optional。

---

# 79. No Silent Variant Drop

任何：

```text
pruned
failed execution
cancelled
```

都要显示。

---

# 80. Counterfactual Research Study

正式聚合：

```text
CounterfactualResearchStudy
├── studyId
├── hypothesisId nullable
├── studyType
├── baseline
├── interventions
├── controlledVariables
├── researchConditionPolicy
├── status
├── planId
├── resultId nullable
├── createdBy
├── createdAt
└── studyHash
```

---

# 81. Study Status

```text
DRAFT
REGISTERED
RUNNING
COMPLETED
FAILED
CANCELLED
```

---

# 82. Counterfactual Type

V1：

```text
PARAMETER_PERTURBATION
COMPONENT_ABLATION
COMPONENT_ADDITION
EXIT_VARIANT
FEE_STRESS
SLIPPAGE_STRESS
REGIME_SLICE
COMPOUND_VARIANT
```

---

# 83. PARAMETER_PERTURBATION

例如：

```text
RSI threshold 65 → 70
```

通过：

```text
11B typed mutation
```

生成 concrete DRAFT/variant。

---

# 84. COMPONENT_ABLATION

例如：

```text
remove TAKER_BUY_RATIO signal component
```

---

# 85. COMPONENT_ADDITION

例如：

```text
add ATR requirement + corresponding signal component
```

必须受 11B MutationPolicy 限制。

---

# 86. EXIT_VARIANT

例如：

```text
FIXED_PROFIT
vs
SIGNAL_AND_PROFIT
```

仍通过正式 Strategy mutation。

---

# 87. FEE_STRESS

改变：

```text
FeeModel
```

这是：

```text
research-condition intervention
```

不是 Strategy mutation。

---

# 88. SLIPPAGE_STRESS

同理。

---

# 89. REGIME_SLICE

在 frozen：

```text
dataset slice / regime definition
```

上评价。

不是策略 runtime 信号。

---

# 90. COMPOUND_VARIANT

一次改变多个变量。

---

# 91. Compound Attribution Boundary

如果同时改变：

```text
threshold
exit mode
volume component
```

结果只能归因到：

```text
compound intervention
```

不能说：

```text
“threshold caused the difference”
```

---

# 92. Counterfactual Baseline

```text
CounterfactualBaseline
├── baselineType
├── strategyVersionId
├── definitionHash
├── configHash
├── researchConditionFingerprint
├── metricSchemaVersion
└── baselineHash
```

---

# 93. Baseline Type

```text
STRATEGY_BASELINE
CANDIDATE_BASELINE
RESEARCH_CONDITION_BASELINE
```

---

# 94. Counterfactual Intervention

```text
CounterfactualIntervention
├── interventionId
├── interventionType
├── variables
├── strategyMutationRef nullable
├── researchConditionOverrides nullable
├── expectedDirection nullable
├── rationale
├── interventionHash
└── immutable
```

---

# 95. Counterfactual Variable

```text
CounterfactualVariable
├── variableType
├── variableKey
├── baselineValue
├── interventionValue
├── unit
└── variableHash
```

---

# 96. Variable Type

```text
STRATEGY_CONFIG
INDICATOR_REQUIREMENT
SIGNAL_PARAMETER
SIGNAL_WEIGHT
EXIT_MODE
EXIT_PARAMETER
FEE_RATE
SLIPPAGE_RATE
DATASET_SLICE
```

---

# 97. Controlled Variable Set

正式：

```text
ControlledVariableSet
├── controlledFields
├── allowedDifferences
├── controlFingerprint
└── schemaVersion
```

---

# 98. Controlled Variable Rule

除了：

```text
allowedDifferences
```

其余必须相同。

---

# 99. Matched Strategy Counterfactual

例如参数变化：

必须保持：

```text
dataset
execution model
fee
slippage
initial capital
runtime revision
symbol rules
clock
metric schema
```

一致。

---

# 100. Matched Research-Condition Stress

例如 Fee Stress：

必须保持：

```text
strategy definition/config
dataset
execution model except fee dimension
initial capital
runtime revision
symbol rules
clock
metrics
```

一致。

---

# 101. Condition Fingerprint Difference

Stress Study 允许：

```text
exactly declared condition differences
```

---

# 102. No Hidden Difference

若发现额外 difference：

```text
COUNTERFACTUAL_CONTROL_MISMATCH
```

Study：

```text
INDETERMINATE / invalid
```

---

# 103. Counterfactual Plan

```text
CounterfactualResearchPlan
├── planId
├── studyId
├── baselineRef
├── interventionRefs
├── controlledVariableSet
├── downstreamRunDefinitions
├── metricRefs
├── evaluationDefinitionRef
├── evidenceRequirements
├── planVersion
├── planHash
├── registeredAt
└── immutable
```

---

# 104. Plan Must Freeze Before Run

正式：

```text
REGISTERED
before target downstream runs start
```

对于 confirmatory study。

---

# 105. Exploratory Counterfactual

可以在看到 evidence 后设计。

但必须：

```text
origin = EXPLORATORY / POST_HOC
```

---

# 106. Strategy Intervention Routing

所有 Strategy definition change：

```text
Counterfactual Plan
→ 11B Mutation Plan
→ new DRAFT StrategyVersion
```

---

# 107. No Temporary Runtime Patch

禁止：

```text
Backtest runner override signal threshold in memory
```

而不生成正式 frozen strategy definition。

---

# 108. Why

确保：

```text
exact intervention is hashable and reusable
```

---

# 109. Stress Intervention Routing

Fee/slippage：

```text
do not mutate StrategyVersion
```

而是：

```text
create explicit research-condition variant
```

---

# 110. 07A Uniform Conditions Compatibility

普通 Candidate Experiment：

```text
research conditions uniform
```

继续成立。

---

# 111. Stress Study Is Separate Study Type

因此：

```text
Fee Stress
```

不能混入：

```text
Candidate parameter Experiment
```

并声称 candidate performance improvement。

---

# 112. Counterfactual Run Orchestrator

建议：

```text
CounterfactualResearchRunner
```

---

# 113. Runner Responsibility

只负责：

```text
materialize matched run definitions
start downstream runs
observe results
verify controls
aggregate factual deltas
finalize
```

---

# 114. Runner Does Not Calculate Core Metrics

使用：

```text
06D / 08C / 09B
```

权威 metric。

---

# 115. Backtest Counterfactual

V1 主要执行媒介：

```text
Backtest
```

---

# 116. Walk-Forward Counterfactual

对 robustness hypothesis 可使用：

```text
Walk-Forward
```

---

# 117. Shadow Counterfactual

对 forward evidence 可使用：

```text
Shadow
```

但必须满足 09A fairness。

---

# 118. Fair Shadow Counterfactual

Baseline + Intervention 应在同一：

```text
ShadowCampaign
```

作为：

```text
COMPARATOR / CANDIDATE
```

或等价冻结 member set。

---

# 119. Shadow Baseline

不得动态解析：

```text
current Champion after campaign starts
```

必须 frozen。

---

# 120. No Late Intervention

Shadow 已运行：

```text
cannot late-add intervention
```

---

# 121. Regime Slice Definition

V1 不新建复杂 regime engine。

使用：

```text
ResearchSliceDefinition
```

---

# 122. ResearchSliceDefinition

```text
sliceId
datasetRevisionId
selectionPolicyType
selectionParameters
selectedRangeRefs
sliceHash
createdAt
immutable
```

---

# 123. Slice Policy Types

V1 可支持：

```text
DATE_RANGE
PRECOMPUTED_REGIME_LABEL
VOLATILITY_BUCKET
TREND_BUCKET
```

---

# 124. Slice Is Research-Only

不得直接成为：

```text
Live runtime future-aware signal
```

---

# 125. Precomputed Regime Label

必须说明：

```text
label generation method
lookback/lookforward assumptions
```

---

# 126. Future-Aware Regime Label

如果 regime classification 使用未来数据：

只能：

```text
descriptive retrospective slice
```

不能：

```text
claim deployable regime detector
```

---

# 127. Deployable Regime Hypothesis

若希望未来 Live 使用 regime：

必须另建：

```text
causal-time-safe indicator/signal definition
```

通过正式 Candidate Validation。

---

# 128. No-Look-Ahead

Counterfactual Backtest 仍遵守：

```text
06A/06B/06C
```

---

# 129. No Future Context Injection

AI 对某历史时间点的 strategy behavior 分析不能把：

```text
future Kline
```

注入 StrategyRuntime。

---

# 130. Post-Run AI Can See Future Outcome

作为：

```text
research analysis
```

允许。

但不能回写成：

```text
historical decision input
```

---

# 131. Counterfactual Result

正式：

```text
CounterfactualResult
├── resultId
├── studyId
├── planHash
├── baselineEvidenceRef
├── interventionEvidenceRefs
├── controlledVariableCheck
├── metricDeltas
├── attributionMode
├── resultStatus
├── evidenceHash
├── resultHash
└── completedAt
```

---

# 132. Result Status

```text
MEASURED
INDETERMINATE
FAILED_EXECUTION
CANCELLED
```

---

# 133. MEASURED

表示：

```text
matched evidence valid
metrics available
control checks pass
```

---

# 134. INDETERMINATE

例如：

```text
required metric undefined
control mismatch
insufficient evidence
planned variant missing
```

---

# 135. FAILED_EXECUTION

downstream research infrastructure failure。

---

# 136. Attribution Mode

```text
SINGLE_INTERVENTION
COMPOUND_INTERVENTION
STRESS_CONDITION
DESCRIPTIVE_SLICE
```

---

# 137. Metric Delta

```text
CounterfactualMetricDelta
├── metricKey
├── baselineValue
├── interventionValue
├── delta
├── deltaRate nullable
├── valueType
└── deltaHash
```

---

# 138. Delta Direction Is Factual

可以说：

```text
return delta = +0.012
drawdown magnitude delta = -0.006
tradeCount delta = -14
```

---

# 139. No “Improved” Field By Default

Result 不存：

```text
improved=true
```

是否支持 hypothesis 由：

```text
HypothesisEvaluation
```

判断。

---

# 140. Ratio Edge Cases

沿用 metric typed semantics。

例如：

```text
ProfitFactor
```

可能：

```text
FINITE
POSITIVE_INFINITY
UNDEFINED
```

不能做 NaN/Infinity JSON 算术。

---

# 141. Delta On Undefined

结果：

```text
metric delta undefined
```

再由：

```text
undefinedMetricPolicy
```

决定 hypothesis evaluation。

---

# 142. Drawdown Sign

统一使用已有 metric 语义。

若比较 magnitude：

```text
explicit metric key
```

避免：

```text
negative rate sign confusion
```

---

# 143. Counterfactual Result Is Not Causal Claim

UI/API 命名避免：

```text
causedBy
causalEffect
```

---

# 144. Allowed Language

研究产物可以说：

```text
“在该 matched simulation 中，移除 component 后指标变化为 …”
```

---

# 145. Disallowed Automatic Language

系统不自动生成：

```text
“component X caused +5% return”
```

---

# 146. Hypothesis Evidence Set

正式：

```text
HypothesisEvidenceSet
├── evidenceSetId
├── hypothesisId
├── registrationId
├── evidenceRefs
├── evidenceCompatibilityChecks
├── sufficiencyStatus
├── evidenceSetHash
├── createdAt
└── immutable
```

---

# 147. Evidence Types

可引用：

```text
BacktestEvaluation
ExperimentResult
WalkForwardRobustnessEvaluation
ShadowEvaluation
CounterfactualResult
CandidateValidationOutcome
```

---

# 148. Evidence Compatibility

至少检查：

```text
strategy identity
hypothesis scope
dataset scope
runtime revision
metric schema
test plan
counterfactual controls
```

---

# 149. Evidence From Outside Scope

不能偷偷纳入正式 evaluation。

可作为：

```text
exploratory context
```

---

# 150. HypothesisEvaluationDefinition

版本化：

```text
HypothesisEvaluationDefinition
├── evaluationDefinitionId
├── version
├── criterionEvaluationRules
├── sufficiencyPolicy
├── contradictionPolicy
├── replicationPolicy
├── undefinedMetricPolicy
├── schemaVersion
├── definitionHash
└── immutable
```

---

# 151. No Hardcoded Research Thresholds

阈值来自：

```text
registered HypothesisTestPlan
```

---

# 152. Hypothesis Evaluation

```text
HypothesisEvaluation
├── hypothesisEvaluationId
├── hypothesisId
├── registrationId
├── testPlanHash
├── evidenceSetId
├── evidenceSetHash
├── evaluationDefinitionHash
├── evidenceSufficiency
├── criterionResults
├── status
├── primaryReasonCode
├── evaluationHash
├── evaluatedAt
└── immutable
```

---

# 153. Evaluation Status

```text
SUPPORTED
NOT_SUPPORTED
INCONCLUSIVE
```

---

# 154. Evaluation Is Pure

核心 evaluator：

```java
HypothesisEvaluationResult evaluate(
    RegisteredHypothesisSnapshot hypothesis,
    HypothesisEvidenceSet evidence,
    HypothesisEvaluationDefinition definition
);
```

不得：

```text
DB
AI
network
wall clock
```

---

# 155. SUPPORTED Rule

至少：

```text
evidence sufficient
all required primary support criteria pass
no required falsification criterion fails
replication policy satisfied
```

---

# 156. NOT_SUPPORTED Rule

至少：

```text
evidence sufficient
and one or more required falsification / primary criteria fail
```

---

# 157. INCONCLUSIVE Rule

至少：

```text
evidence insufficient
or incompatible
or required metric undefined
or required planned variant missing
or replication incomplete
```

---

# 158. Contradictory Evidence

如果部分 evidence 支持、部分反对：

按：

```text
ContradictionPolicy
```

处理。

---

# 159. Contradiction Policy V1

建议：

```text
INCONCLUSIVE_ON_MATERIAL_CONTRADICTION
```

默认。

---

# 160. No Majority Vote V1

不要：

```text
2 tests support, 1 test refute → supported
```

除非未来正式定义。

---

# 161. Criterion Result

```text
HypothesisCriterionResult
├── criterionId
├── status
├── actual
├── expected
├── evidenceRefs
└── criterionResultHash
```

---

# 162. Criterion Status

```text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

---

# 163. Evaluation Hash

覆盖：

```text
hypothesis registration hash
test plan hash
evidenceSetHash
evaluationDefinitionHash
criterion results
status
```

排除：

```text
UUID
evaluatedAt
actor
```

---

# 164. Same Evidence Re-Evaluation

允许：

```text
same evidence
+ new evaluation definition
→ new HypothesisEvaluation
```

旧结果保留。

---

# 165. But Registration Still Fixed

不能借 re-evaluation：

```text
rewrite original pre-registered criterion
```

新 criterion 必须：

```text
new hypothesis/test plan
```

或明确：

```text
post-hoc reinterpretation
```

---

# 166. Post-Hoc Reinterpretation

正式标记：

```text
POST_HOC_REINTERPRETATION
```

作为 Research Artifact / new hypothesis origin。

---

# 167. P-Hacking Guard

V1 至少实现：

```text
freeze planned variants
freeze primary metrics
freeze thresholds
freeze baseline
freeze intervention
freeze dataset/research conditions
record all terminal results
```

---

# 168. No Hidden Trial Deletion

运行过的 variant：

```text
cannot disappear from study record
```

---

# 169. Failed Execution Visible

失败运行保留：

```text
FAILED_EXECUTION
```

不能只统计成功运行。

---

# 170. Cancelled Variant Visible

同理。

---

# 171. Cherry-Pick Detection

如果 final evidence set：

```text
omits required planned terminal variant
```

evaluation：

```text
INCONCLUSIVE
```

并 reason：

```text
PLANNED_EVIDENCE_MISSING
```

---

# 172. Hypothesis Reuse

一个 registered hypothesis 可以：

```text
accumulate multiple compatible evidence sets
```

---

# 173. But Each Evaluation Freezes Evidence Set

后续新 evidence：

```text
new HypothesisEvaluation
```

---

# 174. Status Transition With New Evidence

例如：

```text
INCONCLUSIVE
→ SUPPORTED
```

可以。

历史 evaluation 保留。

---

# 175. SUPPORTED Later Contradicted

新 evidence 可产生：

```text
INCONCLUSIVE
or NOT_SUPPORTED
```

并把 Research Memory：

```text
CONTESTED
```

---

# 176. No Permanent Truth Flag

Hypothesis 当前状态：

```text
projection of latest accepted evaluation
```

历史仍保留。

---

# 177. Research Memory Integration

Hypothesis final/updated evaluation 可生成 Memory：

```text
HYPOTHESIS
FINDING
FAILURE_MODE
PARAMETER_SENSITIVITY
```

---

# 178. Memory Must Include Scope

必须保留：

```text
hypothesis validityScope
test plan hash
evidence set hash
evaluation hash
```

---

# 179. Negative Result Memory

`NOT_SUPPORTED`：

```text
may publish
```

---

# 180. Inconclusive Memory

也可发布：

```text
OPEN_QUESTION
```

---

# 181. AI Hypothesis Generation

11A AI Session：

```text
sessionType = HYPOTHESIS
```

可生成：

```text
ResearchHypothesis proposal
```

---

# 182. AI Hypothesis Must Be Parsed

结构化至少：

```text
statement
scope
testable prediction
falsification condition
suggested primary criteria
suggested evidence requirement
```

---

# 183. AI Cannot Self-Register As Pre-Registered After Seeing Result

系统根据：

```text
source context evidence
```

自动限制 origin。

---

# 184. AI Context Provenance

如果 context 包含：

```text
Backtest result X
```

AI 产生关于 X 的解释：

```text
POST_HOC/EXPLORATORY
```

---

# 185. AI Proposed Confirmatory Follow-Up

可生成：

```text
new PRE_REGISTERED follow-up hypothesis
```

但测试必须使用：

```text
new independent evidence
```

---

# 186. AI Counterfactual Proposal

AI 可提出：

```text
remove volume component
double fee
change profit target
```

---

# 187. Proposal Is Not Study

必须：

```text
proposal
→ schema validation
→ controlled variable validation
→ registration
→ run
```

---

# 188. AI Cannot Directly Start Hundreds Of Variants

仍受：

```text
07A candidate count
Evolution budget
Research budget
```

---

# 189. Counterfactual Variant Budget

定义：

```text
CounterfactualStudyBudget
├── maxInterventions
├── maxDownstreamRuns
├── maxAIReviewSessions
└── budgetHash
```

---

# 190. Finite Budget Required

不能无限：

```text
try another threshold
```

---

# 191. Budget Exhaustion

结果：

```text
Study COMPLETED/INCONCLUSIVE
```

按 evidence completeness。

---

# 192. Candidate Validation Integration

Hypothesis/Counterfactual Study：

```text
does not replace 11C Candidate Validation
```

---

# 193. Candidate Evidence Reuse

11C stage evidence 可被 hypothesis：

```text
reference
```

如果 scope/plan compatible。

---

# 194. Hypothesis Does Not Change Candidate Outcome

例如：

```text
CandidateValidationOutcome = STOPPED
```

AI hypothesis later supported：

```text
does not rewrite outcome
```

---

# 195. Counterfactual Can Generate New Candidate Proposal

例如 ablation result suggests：

```text
new concrete variant
```

流程仍：

```text
Research Artifact
→ 11B Proposal
→ Mutation
→ DRAFT
```

---

# 196. No Direct Candidate Materialization From Result

CounterfactualResult 本身无权：

```text
create StrategyVersion
```

---

# 197. Experiment Integration

`PARAMETER_SPACE` study：

```text
reuse Experiment DRAFT
```

---

# 198. Experiment Results

所有 planned candidates：

```text
must remain in study evidence
```

---

# 199. No Best Candidate As Hypothesis Proof

Experiment 里某一个 variant 最好：

```text
does not by itself support a general parameter hypothesis
```

需要预注册 criterion。

---

# 200. Parameter Sensitivity Study

推荐保存：

```text
ordered parameter value
metric values
undefined states
```

---

# 201. No Interpolation Claim

只测试：

```text
0.2, 0.3, 0.4
```

不能自动声称：

```text
0.35 behaves linearly
```

---

# 202. Stress Study

Fee/slippage stress：

```text
research condition changes
```

必须显示：

```text
not a strategy-definition change
```

---

# 203. Stress Result Use

可用于：

```text
robustness understanding
```

不能混入：

```text
ordinary candidate baseline delta
```

除非 test plan明确。

---

# 204. Fee Stress Values

来自：

```text
registered study plan
```

不是运行后选择。

---

# 205. Slippage Stress Values

同理。

---

# 206. Shadow Counterfactual Limitation

不能：

```text
replay same future market twice
```

把第二次 Shadow 称为完全相同反事实。

真正 fair forward comparison 应：

```text
same campaign
same event sequence
```

---

# 207. Historical Counterfactual vs Forward Counterfactual

UI/Domain 明确：

```text
HISTORICAL_SIMULATION
FORWARD_SHADOW
```

---

# 208. Evidence Strength Is Different

系统不自动打总分。

只保留：

```text
evidence type
scope
support status
```

---

# 209. Causal Language Guard

Research Artifact validator 检查敏感字段：

不允许 structured claim type：

```text
CAUSAL_FACT
```

V1 不定义该类型。

---

# 210. Free-Form Text

无法完全阻止模型写：

```text
“caused”
```

但 prompt/review 要求：

```text
use simulation-qualified language
```

并可做 warning。

---

# 211. Research Review

Human Review 可：

```text
APPROVE
REJECT
REQUEST_REVISION
```

Hypothesis registration 前推荐审批。

---

# 212. Review Does Not Set Evaluation

Human reviewer 也不能：

```text
Mark Supported
```

绕过 evaluator。

---

# 213. Manual Evidence Import

V1 只允许：

```text
known QSP evidence refs
```

不允许任意手填 metric。

---

# 214. External Research

未来可以扩展。

11D v1 不将外部论文/网页作为：

```text
authoritative metric evidence
```

---

# 215. Counterfactual Run Identity

每个 downstream run 保存：

```text
studyId
interventionId
baseline/intervention role
planHash
```

---

# 216. Baseline Reuse

如果已有完全兼容 immutable Backtest：

可以复用。

---

# 217. Baseline Reuse Preconditions

必须：

```text
same strategy hashes
same research conditions
same runtime
same metric/evaluator requirements
same dataset/range
```

---

# 218. Reuse Is Explicit

Study evidence 标记：

```text
REUSED_EXISTING
```

---

# 219. No Approximate Reuse

差一点不同：

```text
fee changed
runtime changed
dataset changed
```

不能复用。

---

# 220. Intervention Run Reuse

同样可复用 exact compatible immutable run。

---

# 221. Run Reuse Does Not Change Plan

只减少计算。

---

# 222. Counterfactual Work Key

建议：

```text
studyId
planHash
role
interventionId
downstreamRunType
```

---

# 223. Idempotency

duplicate scheduler tick：

```text
does not duplicate authoritative run
```

---

# 224. Crash Recovery

恢复：

```text
registered studies
running downstream refs
pending aggregation
pending hypothesis evaluations
```

---

# 225. No Network Transaction

DB transaction 不包：

```text
Backtest execution
AI call
Shadow run
```

---

# 226. Evidence Reconciliation

可从 downstream public APIs：

```text
rebuild study execution state
```

---

# 227. Counterfactual Result Hash

覆盖：

```text
planHash
baseline evidence hash
ordered intervention evidence hashes
control check hash
metric deltas
attribution mode
result status
```

排除：

```text
UUID
completion timestamp
worker identity
```

---

# 228. Hypothesis Evaluation Reason Codes

建议：

```text
HYPOTHESIS_SUPPORTED
HYPOTHESIS_NOT_SUPPORTED
HYPOTHESIS_INCONCLUSIVE
HYPOTHESIS_NOT_REGISTERED
HYPOTHESIS_POST_HOC_CONFIRMATION_FORBIDDEN
HYPOTHESIS_SCOPE_INVALID
HYPOTHESIS_TEST_PLAN_INVALID
HYPOTHESIS_PRIMARY_METRIC_MISSING
HYPOTHESIS_EVIDENCE_INSUFFICIENT
HYPOTHESIS_EVIDENCE_INCOMPATIBLE
HYPOTHESIS_REPLICATION_REQUIRED
HYPOTHESIS_MATERIAL_CONTRADICTION
HYPOTHESIS_PLANNED_EVIDENCE_MISSING
HYPOTHESIS_UNDEFINED_REQUIRED_METRIC
HYPOTHESIS_REGISTRATION_STALE
COUNTERFACTUAL_PLAN_INVALID
COUNTERFACTUAL_BASELINE_INVALID
COUNTERFACTUAL_INTERVENTION_INVALID
COUNTERFACTUAL_CONTROL_MISMATCH
COUNTERFACTUAL_VARIANT_MISSING
COUNTERFACTUAL_RUN_FAILED
COUNTERFACTUAL_RESULT_INDETERMINATE
COUNTERFACTUAL_BUDGET_EXHAUSTED
COUNTERFACTUAL_NO_LOOKAHEAD_VIOLATION
```

---

# 229. Persistence Tables

建议：

```text
research_hypothesis
hypothesis_registration
hypothesis_test_plan
hypothesis_criterion
hypothesis_evidence_requirement
hypothesis_evidence_set
hypothesis_evaluation_definition
hypothesis_evaluation
hypothesis_criterion_result
counterfactual_study
counterfactual_plan
counterfactual_baseline
counterfactual_intervention
counterfactual_variable
counterfactual_controlled_variable
counterfactual_run_ref
counterfactual_result
counterfactual_metric_delta
research_slice_definition
hypothesis_research_audit
```

---

# 230. Existing 11A Hypothesis Table

如果已实现：

```text
research_hypothesis
```

11D 使用 Flyway additive migration。

不要新建同义第二张表。

---

# 231. Registration Unique

一个 active registration：

```text
per hypothesis
```

如 supersede：

```text
old retained
```

---

# 232. Plan Immutable

REGISTERED 后：

```text
no update
```

---

# 233. Evidence Set Immutable

一旦 evaluation 使用：

```text
immutable
```

---

# 234. Evaluation Immutable

append-only。

---

# 235. Study Plan Immutable

REGISTERED 后：

```text
immutable
```

---

# 236. Counterfactual Result Immutable

terminal 后不可改。

---

# 237. No Hard Delete

正式：

```text
hypothesis
registrations
plans
evidence sets
evaluations
studies
results
audit
```

不 hard delete。

---

# 238. Audit

定义：

```text
HypothesisResearchAuditRecord
```

---

# 239. Audit Actions

至少：

```text
HYPOTHESIS_PROPOSED
HYPOTHESIS_REGISTERED
HYPOTHESIS_SUPERSEDED
HYPOTHESIS_TESTING_STARTED
COUNTERFACTUAL_STUDY_REGISTERED
COUNTERFACTUAL_RUN_STARTED
COUNTERFACTUAL_RUN_COMPLETED
COUNTERFACTUAL_RESULT_FINALIZED
EVIDENCE_SET_CREATED
HYPOTHESIS_EVALUATED
HYPOTHESIS_STATUS_UPDATED
MEMORY_PUBLISHED
FOLLOWUP_HYPOTHESIS_CREATED
```

---

# 240. Audit Append-Only

不可普通 API 修改。

---

# 241. Public API

建议：

```text
CreateResearchHypothesisCommand
ValidateResearchHypothesisCommand
RegisterResearchHypothesisCommand
SupersedeHypothesisRegistrationCommand
GetResearchHypothesisQuery
ListResearchHypothesesQuery

CreateHypothesisTestPlanCommand
GetHypothesisTestPlanQuery

CreateCounterfactualStudyCommand
RegisterCounterfactualStudyCommand
StartCounterfactualStudyCommand
CancelCounterfactualStudyCommand
GetCounterfactualStudyQuery
GetCounterfactualResultQuery

BuildHypothesisEvidenceSetCommand
EvaluateResearchHypothesisCommand
GetHypothesisEvaluationQuery
ListHypothesisEvaluationsQuery

CreateConfirmatoryFollowupHypothesisCommand
GetResearchSliceDefinitionQuery
```

---

# 242. AI Integration API

11A 通过：

```text
CreateResearchHypothesisCommand
CreateCounterfactualStudyCommand
```

只能创建：

```text
PROPOSED / DRAFT
```

---

# 243. AI Cannot Register Confirmatory Study Directly

Human/research policy 必须验证：

```text
origin
evidence boundary
plan
```

---

# 244. Research Orchestrator

建议：

```text
HypothesisResearchService
CounterfactualResearchRunner
HypothesisEvaluationService
```

---

# 245. Separation

`CounterfactualResearchRunner`：

```text
orchestrates runs
```

`HypothesisEvaluationService`：

```text
evaluates evidence
```

不要混成一个 giant service。

---

# 246. Frontend — Hypothesis Research

新增：

```text
Research → Hypotheses
Research → Counterfactual Studies
```

---

# 247. Hypothesis List

展示：

```text
statement
origin
type
scope
status
registration
latest evaluation
```

---

# 248. Origin Badge

必须明显：

```text
PRE-REGISTERED
POST-HOC
EXPLORATORY
```

---

# 249. Status Badge

```text
PROPOSED
TESTING
SUPPORTED
NOT_SUPPORTED
INCONCLUSIVE
RETIRED
```

---

# 250. Hypothesis Detail

展示：

```text
statement
scope
testable prediction
falsification condition
supporting evidence
contradicting evidence
registration hash
test plan
criteria
evidence requirements
evaluation history
```

---

# 251. Test Plan View

必须区分：

```text
PRIMARY CRITERIA
SECONDARY CRITERIA
```

---

# 252. Planned Variants View

展示所有：

```text
planned
running
completed
failed
cancelled
missing
```

---

# 253. No Hidden Variant UI

用户可看到完整 variant set。

---

# 254. Counterfactual Study View

展示：

```text
baseline
interventions
controlled variables
allowed differences
run refs
metric deltas
result status
```

---

# 255. Causal Disclaimer

UI 明确：

```text
Simulation comparison — not causal proof
```

---

# 256. Compound Intervention Warning

若：

```text
COMPOUND_INTERVENTION
```

显示：

```text
individual variable attribution unavailable
```

---

# 257. Stress Study Label

Fee/slippage：

```text
RESEARCH-CONDITION STRESS
```

不是 Strategy mutation。

---

# 258. Regime Slice Label

明确：

```text
retrospective descriptive slice
```

若 classifier future-aware。

---

# 259. Evaluation View

展示：

```text
evidence sufficiency
criteria results
contradictions
replication
status
reason
hashes
```

---

# 260. No Manual Mark Supported

UI 不提供：

```text
Mark Supported
```

---

# 261. Follow-Up Button

POST_HOC hypothesis 可：

```text
Create Pre-Registered Follow-Up
```

必须选择：

```text
new independent evidence plan
```

---

# 262. Research Memory Link

可查看：

```text
published memory revisions
```

---

# 263. AI Review Panel

AI 解释必须标：

```text
advisory interpretation
```

---

# 264. SSE

可推送：

```text
ResearchHypothesisUpdated
CounterfactualStudyUpdated
HypothesisEvaluationCreated
```

---

# 265. SSE Is Projection

reload 走 Query API。

---

# 266. Observability Metrics

建议：

```text
qsp_research_hypotheses_total{origin,type,status}
qsp_research_hypothesis_evaluations_total{status}
qsp_research_counterfactual_studies_total{type,status}
qsp_research_counterfactual_runs_total{role,status}
qsp_research_evidence_sufficiency_total{status}
qsp_research_posthoc_followups_total
qsp_research_planned_evidence_missing_total
qsp_research_control_mismatch_total{type}
qsp_research_replication_total{result}
```

---

# 267. No High Cardinality Tags

禁止：

```text
hypothesisId
studyId
strategyVersionId
datasetRevisionId
hash
actorId
```

---

# 268. Alerts

Research-domain alerts：

```text
counterfactual control mismatch spike
hypothesis evidence hash mismatch
registered plan mutation attempt
stuck counterfactual run
determinism mismatch
planned evidence missing unexpectedly
```

---

# 269. Research Alert Does Not Halt Live

默认：

```text
Hypothesis subsystem failure
≠ Live incident
```

---

# 270. Structured Logs

字段建议：

```text
hypothesisId
origin
hypothesisType
registrationId
testPlanId
studyId
counterfactualType
interventionId
resultStatus
evaluationStatus
reasonCode
evidenceSetHash
planHash
```

---

# 271. Configuration

技术配置建议：

```text
qsp.research.hypothesis.enabled=false
qsp.research.counterfactual.enabled=false
qsp.research.counterfactual.max-concurrent-runs
qsp.research.hypothesis.review-required=true
qsp.research.hypothesis.require-preregistration-for-confirmatory=true
```

---

# 272. Safe Default

初次部署：

```text
hypothesis/counterfactual research disabled
```

直到 research stack ready。

---

# 273. Core Independence

关闭 11D：

```text
Backtest/Live deterministic core unaffected
```

---

# 274. Test Strategy

必须覆盖：

```text
origin
registration
pre-registration boundary
post-hoc detection
test plan immutability
criterion typing
evidence sufficiency
replication
planned variants
counterfactual control matching
strategy mutation routing
stress routing
regime slice
no-look-ahead
result deltas
causal boundary
hypothesis evaluation
contradiction
memory
AI boundary
idempotency
restart
architecture
PostgreSQL Testcontainers
```

---

# 275. Test — Hypothesis Is Not Fact

domain/UI distinction exists。

---

# 276. Test — Origin Immutable

POST_HOC 不能改 PRE_REGISTERED。

---

# 277. Test — Pre-Registration Before Evidence

target result不存在时注册成功。

---

# 278. Test — Result Already In Context

不能标 PRE_REGISTERED。

---

# 279. Test — Post-Run AI Hypothesis

origin自动/验证为 POST_HOC/EXPLORATORY。

---

# 280. Test — Post-Hoc Same Evidence Confirmation

拒绝。

---

# 281. Test — Independent Follow-Up

可注册新的 confirmatory hypothesis。

---

# 282. Test — Hypothesis Falsifiable

缺 falsification condition：

```text
confirmatory registration reject
```

---

# 283. Test — Scope Required

confirmatory hypothesis 无 scope 拒绝。

---

# 284. Test — Scope Not Broadened

evaluation/memory保留原 scope。

---

# 285. Test — Registration Immutable

不能编辑。

---

# 286. Test — Plan Change Creates New Registration

通过。

---

# 287. Test — Primary Criterion Frozen

result后不能修改。

---

# 288. Test — Secondary Cannot Become Primary Silently

需要 new plan/post-hoc label。

---

# 289. Test — Typed Criterion

unknown expression rejected。

---

# 290. Test — No Arbitrary DSL

Public API无 free-form expression execution。

---

# 291. Test — Metric Ref Registered

unknown metric rejected。

---

# 292. Test — Undefined Primary Metric

默认 INCONCLUSIVE。

---

# 293. Test — Evidence Insufficient

INCONCLUSIVE。

---

# 294. Test — Not Supported Needs Sufficient Evidence

不足不能 NOT_SUPPORTED。

---

# 295. Test — Replication Required

未满足 → INCONCLUSIVE。

---

# 296. Test — Same Run Not Replication

通过。

---

# 297. Test — Planned Variant Set Frozen

注册后不能删。

---

# 298. Test — Missing Planned Variant

INCONCLUSIVE。

---

# 299. Test — Failed Variant Visible

不被过滤。

---

# 300. Test — Cancelled Variant Visible

不被过滤。

---

# 301. Test — Counterfactual Type

各 enum 可解析。

---

# 302. Test — Parameter Perturbation Routes Mutation

通过 11B。

---

# 303. Test — Ablation Routes Mutation

通过。

---

# 304. Test — Component Addition Routes Mutation

通过。

---

# 305. Test — Exit Variant Routes Mutation

通过。

---

# 306. Test — Fee Stress Does Not Mutate Strategy

通过。

---

# 307. Test — Slippage Stress Does Not Mutate Strategy

通过。

---

# 308. Test — Compound Attribution

不能输出单变量归因。

---

# 309. Test — Baseline Hash Bound

错误 baseline rejected。

---

# 310. Test — Control Set

allowed differences之外变化 → mismatch。

---

# 311. Test — Matched Strategy Conditions

fee/dataset/runtime等必须一致。

---

# 312. Test — Stress Exact Difference

仅声明 fee/slippage 可不同。

---

# 313. Test — Hidden Difference Detected

INDETERMINATE。

---

# 314. Test — Plan Registered Before Confirmatory Run

通过。

---

# 315. Test — Exploratory After Result

允许但正确标签。

---

# 316. Test — Strategy Variant Is Frozen Version

不允许 temporary runtime patch。

---

# 317. Test — Stress Separate Study Type

不会混入 ordinary candidate experiment。

---

# 318. Test — Runner Does Not Calculate Metrics

Architecture test。

---

# 319. Test — Backtest Counterfactual

baseline/intervention refs完整。

---

# 320. Test — WalkForward Counterfactual

robustness evidence可引用。

---

# 321. Test — Shadow Fairness

same observation sequence。

---

# 322. Test — No Shadow Late Intervention

reject。

---

# 323. Test — Regime Slice Immutable

hash stable。

---

# 324. Test — Future-Aware Regime Label

标为 retrospective only。

---

# 325. Test — No Look-Ahead Runtime

counterfactual不注入未来strategy input。

---

# 326. Test — Post-Run AI Can Analyze Outcome

但不改变历史decisions。

---

# 327. Test — Counterfactual MEASURED

controls valid + metrics valid。

---

# 328. Test — Counterfactual INDETERMINATE

missing metric/control mismatch。

---

# 329. Test — Failed Execution Separate

不等于 result NOT_SUPPORTED。

---

# 330. Test — Metric Delta Formula

正确。

---

# 331. Test — Undefined Ratio Delta

typed undefined。

---

# 332. Test — Drawdown Magnitude Explicit

无 sign confusion。

---

# 333. Test — No Causal Field

domain无 causalEffect 字段。

---

# 334. Test — Evidence Set Immutable

通过。

---

# 335. Test — Evidence Outside Scope

不能纳入formal evaluation。

---

# 336. Test — Evaluation Definition Immutable

通过。

---

# 337. Test — Pure Evaluator

无 DB/AI/network/clock dependency。

---

# 338. Test — SUPPORTED Rule

足够 evidence + criteria pass。

---

# 339. Test — NOT_SUPPORTED Rule

足够 evidence + required criterion fail。

---

# 340. Test — INCONCLUSIVE Rule

不足/不兼容/undefined。

---

# 341. Test — Material Contradiction

默认 INCONCLUSIVE。

---

# 342. Test — No Majority Vote

不自动 2:1 supported。

---

# 343. Test — Evaluation Hash Deterministic

UUID/time不影响。

---

# 344. Test — Re-Evaluate Same Evidence

new evaluator result append-only。

---

# 345. Test — Registration Cannot Be Rewritten By Evaluator

通过。

---

# 346. Test — P-Hacking Guard

primary metrics/thresholds/variants frozen。

---

# 347. Test — Hidden Trial Deletion

不允许。

---

# 348. Test — Cherry Pick Missing Evidence

INCONCLUSIVE。

---

# 349. Test — New Evidence New Evaluation

历史保留。

---

# 350. Test — Supported Later Contradicted

current status可更新，old evaluation保留。

---

# 351. Test — Memory Scope

包含 plan/evidence/evaluation hashes。

---

# 352. Test — Negative Result Memory

可发布。

---

# 353. Test — Inconclusive Open Question Memory

可发布。

---

# 354. Test — AI Hypothesis Structured

必须有 prediction/falsification。

---

# 355. Test — AI Cannot Set Supported

无 authority。

---

# 356. Test — AI Context Determines Origin

result已知不能pre-register。

---

# 357. Test — AI Counterfactual Is Proposal Only

不直接run。

---

# 358. Test — Variant Budget Finite

超限不无限扩展。

---

# 359. Test — Candidate Outcome Unchanged

hypothesis evaluation不重写11C outcome。

---

# 360. Test — Counterfactual Generates Proposal Only

不直接create StrategyVersion。

---

# 361. Test — Experiment Planned Candidates Complete

全部保留。

---

# 362. Test — No Best Variant Proof

无 automatic winner logic。

---

# 363. Test — Parameter Sensitivity No Interpolation

未测值无推断。

---

# 364. Test — Stress Values Frozen

结果后不能换 stress level。

---

# 365. Test — Historical vs Forward Label

UI/domain可区分。

---

# 366. Test — Causal Language Guard

structured schema无 causal claim type。

---

# 367. Test — Human Review Cannot Mark Supported

UI/API无 bypass。

---

# 368. Test — Manual Metric Entry Forbidden

通过。

---

# 369. Test — Baseline Exact Reuse

完全兼容可复用。

---

# 370. Test — Approximate Reuse Rejected

fee/runtime/dataset差异不可复用。

---

# 371. Test — Work Key Idempotent

duplicate scheduler不重复run。

---

# 372. Test — Crash Recovery

registered/running/aggregation状态恢复。

---

# 373. Test — No Network Transaction

Architecture/transaction test。

---

# 374. Test — Result Hash Deterministic

completion time不影响。

---

# 375. Test — Persistence Restart

hypothesis/plan/study/evaluation恢复。

---

# 376. Test — No Hard Delete

formal records不可删除。

---

# 377. Test — Audit Append-Only

通过。

---

# 378. Test — Metrics Cardinality

通过。

---

# 379. Architecture Tests

必须断言：

```text
research hypothesis evaluator has no AIModelGateway dependency
research hypothesis evaluator has no repository dependency
counterfactual runner does not implement metric calculators
counterfactual runner does not access strategy.internal
counterfactual strategy changes go through evolution/strategy public APIs
fee/slippage stress does not mutate StrategyVersion
AI cannot set Hypothesis SUPPORTED directly
AI cannot start Live execution
hypothesis evaluation cannot mutate CandidateValidationOutcome
research module cannot approve Promotion
```

---

# 380. PostgreSQL Testcontainers

覆盖：

```text
hypothesis persistence
origin immutability
registration uniqueness/history
test plan immutability
criterion persistence
planned variant persistence
evidence set immutability
evaluation append-only
study plan immutability
intervention persistence
run idempotency
result immutability
slice definition immutability
audit append-only
restart recovery
```

---

# 381. Performance

Hypothesis research 不在 Live hot path。

必须：

```text
bounded interventions
bounded downstream runs
bounded evidence set size
paged study history
no full Kline dump into evaluator
no unbounded AI calls
```

---

# 382. Evidence Aggregation

使用：

```text
metric/result refs
```

不要把每个 Fill/Kline 全部复制到：

```text
HypothesisEvaluation
```

---

# 383. Large Diagnostic Samples

如需要：

```text
reference sample set
```

复用 11A deterministic sample selector。

---

# 384. Concurrency

不同 Study 可并行。

同一个 registered Study：

```text
work-key/idempotency control
```

---

# 385. Finalization Barrier

只有 required runs terminal：

```text
can finalize result/evaluation
```

---

# 386. Implementation Tasks

## Task 1 — Hypothesis Domain Refinement

实现/补齐：

```text
ResearchHypothesis
HypothesisOrigin
HypothesisType
ValidityScope
falsification condition
```

## Task 2 — Registration

实现：

```text
HypothesisRegistration
evidence boundary
pre-registration validation
post-hoc detection
```

## Task 3 — Test Plan

实现：

```text
HypothesisTestPlan
HypothesisCriterion
EvidenceRequirements
ReplicationPolicy
planned variants
```

## Task 4 — Pure Hypothesis Evaluator

实现：

```text
HypothesisEvaluationDefinition
HypothesisEvidenceSet
HypothesisEvaluation
criterion results
```

## Task 5 — Counterfactual Domain

实现：

```text
CounterfactualResearchStudy
CounterfactualResearchPlan
CounterfactualBaseline
CounterfactualIntervention
CounterfactualVariable
ControlledVariableSet
```

## Task 6 — Strategy Intervention Adapter

通过 11B：

```text
typed mutation
new frozen StrategyVersion
```

## Task 7 — Stress Adapter

实现：

```text
Fee Stress
Slippage Stress
```

作为 research-condition variants。

## Task 8 — Research Slice

实现轻量：

```text
ResearchSliceDefinition
```

不创建复杂 regime engine。

## Task 9 — Counterfactual Runner

实现：

```text
matched downstream orchestration
work keys
control verification
result finalization
```

## Task 10 — Result / Delta

实现：

```text
CounterfactualResult
CounterfactualMetricDelta
typed undefined states
```

## Task 11 — P-Hacking / Completeness Guard

实现：

```text
planned variants
required terminal evidence
missing-evidence detection
```

## Task 12 — Evidence Reuse

实现 exact compatibility check。

## Task 13 — AI Integration

实现：

```text
AI hypothesis proposal
AI counterfactual proposal
origin derivation
confirmatory follow-up
```

## Task 14 — Research Memory

将：

```text
supported
not-supported
inconclusive
failure
```

结果按 11A policy 发布。

## Task 15 — Candidate/Evolution Integration

允许引用 11C evidence，但不改其 outcome。

## Task 16 — Persistence

Flyway + jOOQ 实现 229 节。

## Task 17 — Public API

实现 241～244 节。

## Task 18 — Frontend

实现：

```text
Hypotheses
Registration
Criteria
Variants
Counterfactual Studies
Deltas
Evaluation History
Follow-Up
```

## Task 19 — Observability

metrics / alerts / logs。

## Task 20 — Tests

实现 274～380 节。

---

# 387. Acceptance Criteria

完成后必须满足：

1. Hypothesis 与 Fact 分离。
2. Hypothesis 与 AI opinion 分离。
3. SUPPORTED 不表示 universal truth。
4. NOT_SUPPORTED 不表示 opposite proven。
5. INCONCLUSIVE 不等于 FAIL。
6. Counterfactual Simulation 与 Observed Fact 分离。
7. Counterfactual Simulation 不等于 Causal Proof。
8. Ablation 不自动产生因果主张。
9. Post-hoc 不等于 confirmatory。
10. Exploratory 不等于 confirmatory。
11. 看结果后改 criteria 必须 new plan。
12. 看结果后改 dataset 必须 new study。
13. 看结果后改 baseline 必须 new study。
14. 看结果后改 intervention 必须 new study。
15. all planned variants可审计。
16. null/negative results可审计。
17. metrics只来自QSP calculators。
18. AI可proposal hypothesis。
19. AI可proposal counterfactual。
20. AI可interpret evidence。
21. AI不能set hypothesis status。
22. AI不能fabricate measured evidence。
23. AI不能把simulation转Live action。
24. hypothesis evaluation deterministic。
25. same frozen inputs same evaluation。
26. PostgreSQL是source of truth。
27. ResearchHypothesis字段完整。
28. HypothesisOrigin完整。
29. PRE_REGISTERED语义正确。
30. POST_HOC语义正确。
31. EXPLORATORY语义正确。
32. origin immutable。
33. post-hoc不能变pre-registered。
34. HypothesisType完整。
35. PERFORMANCE支持。
36. ROBUSTNESS支持。
37. BEHAVIOR支持。
38. COMPONENT_CONTRIBUTION支持。
39. PARAMETER_SENSITIVITY支持。
40. EXECUTION_SENSITIVITY支持。
41. REGIME_SPECIFIC支持。
42. FAILURE_MODE支持。
43. hypothesis status复用11A。
44. PROPOSED语义正确。
45. TESTING要求registration。
46. SUPPORTED要求sufficient compatible evidence。
47. NOT_SUPPORTED要求sufficient evidence。
48. INCONCLUSIVE处理insufficient/undefined/incompatible。
49. AI不能直接变SUPPORTED。
50. statement specific/scoped/testable。
51. confirmatory hypothesis必须有falsification condition。
52. validity scope完整。
53. scope不能后验扩大。
54. hypothesisHash canonical。
55. HypothesisRegistration完成。
56. registration immutable。
57. plan change产生new registration。
58. EvidenceBoundary完成。
59. pre-registration不只看timestamp。
60. target evidence已知时不能pre-register。
61. post-run AI hypothesis正确标origin。
62. post-hoc same evidence不能确认。
63. independent follow-up支持。
64. HypothesisTestPlan完成。
65. study types完整。
66. primary/secondary criteria分离。
67. result后secondary不能silent升primary。
68. HypothesisCriterion typed。
69.无giant arbitrary expression DSL。
70. comparator enum完成。
71. metric ref必须registered。
72. metric authority来自正式metric set。
73. undefined metric policy完成。
74. required primary undefined默认INCONCLUSIVE。
75. EvidenceRequirements完成。
76. EvidenceSufficiency完成。
77. insufficient→INCONCLUSIVE。
78. NOT_SUPPORTED必须evidence sufficient。
79. replication policy完成。
80. same run不算independent replication。
81. planned variant set冻结。
82. required variant必须terminal。
83. missing variant→INCONCLUSIVE。
84. no silent variant drop。
85. failed variant visible。
86. cancelled variant visible。
87. CounterfactualResearchStudy完成。
88. study statuses完整。
89. CounterfactualType完整。
90. Parameter perturbation通过11B。
91. Ablation通过11B。
92. Addition通过11B。
93. Exit variant通过11B。
94. Fee stress不mutate strategy。
95. Slippage stress不mutate strategy。
96. Regime slice research-only。
97. Compound variant attribution正确。
98. compound intervention不能单变量归因。
99. CounterfactualBaseline完成。
100. CounterfactualIntervention完成。
101. CounterfactualVariable完成。
102. variable types完整。
103. ControlledVariableSet完成。
104. allowed differences之外必须相同。
105. strategy counterfactual research conditions matched。
106. stress study only declared condition differs。
107. hidden difference被检测。
108. CounterfactualPlan完成。
109. confirmatory plan run前freeze。
110. exploratory可后验但正确标记。
111. strategy intervention生成正式frozen version。
112.禁止temporary runtime patch。
113. fee/slippage stress走condition variant。
114. 07A uniform condition语义保留。
115. stress不冒充candidate strategy improvement。
116. CounterfactualRunner完成。
117. runner只编排。
118. runner不计算核心metrics。
119. Backtest counterfactual完成。
120. WalkForward counterfactual支持。
121. Shadow counterfactual支持。
122. Shadow fairness保持。
123. Shadow baseline frozen。
124. no late intervention。
125. ResearchSliceDefinition完成。
126. slice policy types完成。
127. future-aware regime仅retrospective。
128. deployable regime需另走time-safe strategy定义。
129. no-look-ahead保持。
130. future context不注入runtime。
131. post-run AI可看outcome但不改历史decision。
132. CounterfactualResult完成。
133. result status完整。
134. MEASURED定义严格。
135. INDETERMINATE定义严格。
136. FAILED_EXECUTION分离。
137. attribution mode完整。
138. metric delta完成。
139. delta是factual。
140.无automatic improved字段。
141. typed ratio edge保持。
142. undefined delta正确。
143. drawdown magnitude显式。
144. result不是causal claim。
145.系统不生成causal effect字段。
146. HypothesisEvidenceSet完成。
147. evidence types完整。
148. evidence compatibility检查完整。
149. out-of-scope evidence不进入formal evaluation。
150. HypothesisEvaluationDefinition versioned。
151. thresholds不硬编码。
152. HypothesisEvaluation完成。
153. status支持SUPPORTED/NOT_SUPPORTED/INCONCLUSIVE。
154. evaluator pure。
155. SUPPORTED rule完成。
156. NOT_SUPPORTED rule完成。
157. INCONCLUSIVE rule完成。
158. contradiction policy完成。
159.默认material contradiction→INCONCLUSIVE。
160.无majority vote默认。
161. criterion results完整。
162. evaluation hash canonical。
163. same evidence可用new evaluator重新评估。
164. old evaluation保留。
165. evaluator不能rewrite registration。
166. post-hoc reinterpretation显式。
167. p-hacking guard冻结variants。
168. p-hacking guard冻结primary metrics。
169. p-hacking guard冻结thresholds。
170. p-hacking guard冻结baseline。
171. p-hacking guard冻结intervention。
172. p-hacking guard冻结dataset/conditions。
173. hidden trial deletion不允许。
174. execution failure仍保留。
175. cancelled trial仍保留。
176. cherry-pick missing evidence→INCONCLUSIVE。
177. hypothesis可累积multiple evidence sets。
178. each evaluation freezes evidence。
179. new evidence creates new evaluation。
180. current status可随new evidence变化。
181. old evaluation历史保留。
182. no permanent truth flag。
183. Research Memory集成。
184. Memory保留scope/plan/evidence/evaluation hash。
185. NOT_SUPPORTED可publish memory。
186. INCONCLUSIVE可publish open question。
187. AI Hypothesis session支持。
188. AI hypothesis schema包含prediction/falsification。
189. source context决定origin约束。
190. AI可提出confirmatory follow-up。
191. follow-up必须new independent evidence。
192. AI counterfactual只是proposal。
193. proposal经过schema/control validation。
194. AI不能无限variants。
195. CounterfactualStudyBudget完成。
196. budget finite。
197. budget exhaustion不无限扩展。
198. 11D不替代11C validation。
199. 11C evidence可按兼容规则复用。
200. hypothesis不改Candidate outcome。
201. counterfactual结果只能产生proposal。
202. result不能直接create StrategyVersion。
203. PARAMETER_SPACE复用07A。
204. all planned experiment candidates保留。
205. best variant不自动证明general hypothesis。
206. parameter sensitivity不做未测值插值。
207. fee/slippage stress标明research condition。
208. stress result不混入ordinary candidate delta。
209. stress values预注册。
210. historical vs forward counterfactual可区分。
211. evidence strength不做单一AI总分。
212. structured schema无causal claim type。
213. free-form causal language有warning/review。
214. Human Review支持。
215. reviewer不能Mark Supported。
216. manual metric entry禁止。
217. external research不是authoritative metric evidence。
218. downstream run有study/intervention identity。
219. exact baseline reuse支持。
220. approximate baseline reuse拒绝。
221. intervention exact reuse支持。
222. reuse显式记录。
223. work key幂等。
224. duplicate scheduler不重复authoritative run。
225. crash recovery完成。
226. DB transaction不跨network/research execution。
227. evidence reconciliation完成。
228. result hash deterministic。
229. reason codes完成。
230. persistence tables完成。
231. additive migration复用11A hypothesis表。
232. active registration history正确。
233. registered plan immutable。
234. evidence set immutable。
235. evaluation append-only。
236. study plan immutable。
237. result immutable。
238. no hard delete正式研究记录。
239. audit完成。
240. audit append-only。
241. Public API完成。
242. AI只能创建PROPOSED/DRAFT研究对象。
243. AI不能direct register confirmatory study。
244. services职责分离。
245. frontend Hypotheses页面完成。
246. frontend Counterfactual Studies完成。
247. origin badge完成。
248. status badge完成。
249. Hypothesis detail完成。
250. primary/secondary criteria UI区分。
251. planned variants完整展示。
252.无hidden variant UI。
253. study detail展示baseline/interventions/controls。
254. causal disclaimer完成。
255. compound warning完成。
256. stress label完成。
257. future-aware regime label完成。
258. evaluation view完成。
259. UI无Mark Supported。
260. pre-registered follow-up flow完成。
261. memory links完成。
262. AI advisory label完成。
263. SSE完成。
264. SSE不是source of truth。
265. metrics完成。
266. metrics无高基数ID。
267. research alerts完成。
268. research alert默认不影响Live。
269. structured logs完成。
270. safe defaults disabled。
271. core不依赖11D启用。
272. Hypothesis Is Not Fact Test通过。
273. Origin Immutable Test通过。
274. Pre-Registration Before Evidence Test通过。
275. Result Already In Context Test通过。
276. Post-Run AI Hypothesis Test通过。
277. Post-Hoc Same Evidence Test通过。
278. Independent Follow-Up Test通过。
279. Hypothesis Falsifiable Test通过。
280. Scope Required Test通过。
281. Scope Not Broadened Test通过。
282. Registration Immutable Test通过。
283. Plan Change New Registration Test通过。
284. Primary Criterion Frozen Test通过。
285. Secondary Promotion Test通过。
286. Typed Criterion Test通过。
287. No Arbitrary DSL Test通过。
288. Metric Ref Registered Test通过。
289. Undefined Primary Metric Test通过。
290. Evidence Insufficient Test通过。
291. Not Supported Sufficiency Test通过。
292. Replication Required Test通过。
293. Same Run Not Replication Test通过。
294. Planned Variant Frozen Test通过。
295. Missing Planned Variant Test通过。
296. Failed Variant Visible Test通过。
297. Cancelled Variant Visible Test通过。
298. Counterfactual Type Test通过。
299. Parameter Perturbation Routing Test通过。
300. Ablation Routing Test通过。
301. Component Addition Routing Test通过。
302. Exit Variant Routing Test通过。
303. Fee Stress No Strategy Mutation Test通过。
304. Slippage Stress No Strategy Mutation Test通过。
305. Compound Attribution Test通过。
306. Baseline Hash Test通过。
307. Control Set Test通过。
308. Matched Strategy Conditions Test通过。
309. Stress Exact Difference Test通过。
310. Hidden Difference Test通过。
311. Plan Registration Timing Test通过。
312. Exploratory Label Test通过。
313. Frozen Strategy Variant Test通过。
314. Stress Separate Study Test通过。
315. Runner No Metric Calculation Test通过。
316. Backtest Counterfactual Test通过。
317. WalkForward Counterfactual Test通过。
318. Shadow Fairness Test通过。
319. No Shadow Late Intervention Test通过。
320. Regime Slice Immutable Test通过。
321. Future-Aware Regime Label Test通过。
322. No Look-Ahead Runtime Test通过。
323. Post-Run AI Analyze Test通过。
324. Counterfactual MEASURED Test通过。
325. Counterfactual INDETERMINATE Test通过。
326. Failed Execution Separate Test通过。
327. Metric Delta Test通过。
328. Undefined Ratio Delta Test通过。
329. Drawdown Magnitude Test通过。
330. No Causal Field Test通过。
331. Evidence Set Immutable Test通过。
332. Out-of-Scope Evidence Test通过。
333. Evaluation Definition Immutable Test通过。
334. Pure Evaluator Test通过。
335. SUPPORTED Rule Test通过。
336. NOT_SUPPORTED Rule Test通过。
337. INCONCLUSIVE Rule Test通过。
338. Material Contradiction Test通过。
339. No Majority Vote Test通过。
340. Evaluation Hash Test通过。
341. Re-Evaluate Same Evidence Test通过。
342. Registration Immutable From Evaluator Test通过。
343. P-Hacking Guard Test通过。
344. Hidden Trial Deletion Test通过。
345. Cherry Pick Missing Evidence Test通过。
346. New Evidence New Evaluation Test通过。
347. Supported Later Contradicted Test通过。
348. Memory Scope Test通过。
349. Negative Result Memory Test通过。
350. Inconclusive Memory Test通过。
351. AI Hypothesis Structured Test通过。
352. AI Cannot Set Supported Test通过。
353. AI Context Origin Test通过。
354. AI Counterfactual Proposal Test通过。
355. Variant Budget Test通过。
356. Candidate Outcome Unchanged Test通过。
357. Counterfactual Proposal Only Test通过。
358. Experiment Planned Candidates Complete Test通过。
359. No Best Variant Proof Test通过。
360. No Interpolation Test通过。
361. Stress Values Frozen Test通过。
362. Historical Forward Label Test通过。
363. Causal Language Guard Test通过。
364. Human Review Cannot Mark Supported Test通过。
365. Manual Metric Entry Forbidden Test通过。
366. Baseline Exact Reuse Test通过。
367. Approximate Reuse Rejected Test通过。
368. Work Key Idempotent Test通过。
369. Crash Recovery Test通过。
370. No Network Transaction Test通过。
371. Result Hash Test通过。
372. Persistence Restart Test通过。
373. No Hard Delete Test通过。
374. Audit Append-Only Test通过。
375. Metrics Cardinality Test通过。
376. Architecture Tests通过。
377. PostgreSQL Testcontainers Tests通过。
378. bounded study/evidence performance tests通过。
379. `mvn test`通过。
380. `mvn verify`通过。

---

# 388. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Research Hypothesis:
- origin:
- types:
- scope:
- falsification:
- lifecycle:
- hash:

Pre-Registration:
- registration:
- evidence boundary:
- post-hoc detection:
- immutable plans:

Test Plan:
- study types:
- primary criteria:
- secondary criteria:
- evidence requirements:
- replication:
- planned variants:
- undefined metrics:

Counterfactual:
- study:
- baseline:
- interventions:
- controlled variables:
- strategy mutation routing:
- fee/slippage stress:
- regime slices:
- compound attribution:
- no-look-ahead:

Runner:
- downstream integration:
- work keys:
- exact evidence reuse:
- crash recovery:
- finalization:

Results:
- metric deltas:
- typed undefined:
- result hash:
- causal-language boundary:

Hypothesis Evaluation:
- pure evaluator:
- sufficiency:
- criteria:
- contradiction:
- SUPPORTED:
- NOT_SUPPORTED:
- INCONCLUSIVE:
- evaluation hash:

AI Integration:
- hypothesis proposal:
- origin enforcement:
- counterfactual proposal:
- confirmatory follow-up:
- no direct status mutation:

Research Memory:
- supported:
- not-supported:
- inconclusive:
- scope/provenance:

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
- causal inference engine
- statistical significance/p-value framework
- multiple-testing correction
- Bayesian inference
- structural causal models
- live causal adaptation
- autonomous hypothesis swarm
- external web evidence authority

TODO:
- ...

Blockers:
- ...
```

---

# 389. Final Constraint

QSP Hypothesis / Counterfactual Research 必须始终遵循：

```text
question
→ scoped hypothesis
→ explicit falsification condition
→ frozen test plan
→ pre-registration
→ run
→ immutable evidence
→ deterministic evaluation
→ research memory
```

Counterfactual 必须：

```text
frozen baseline
→ explicit intervention
→ explicit allowed differences
→ matched research conditions
→ measured factual deltas
→ hypothesis evaluation
```

绝不：

```text
see result
→ change threshold
→ claim pre-registered support
```

绝不：

```text
post-hoc explanation
→ confirm with same evidence
```

绝不：

```text
run 30 variants
→ hide 28
→ report 2 winners
```

绝不：

```text
component ablation
→ claim real-world causality
```

绝不：

```text
fee stress
→ mutate StrategyVersion
```

绝不：

```text
Backtest simulation delta
→ authoritative causal effect
```

绝不：

```text
insufficient evidence
→ NOT_SUPPORTED
```

绝不：

```text
undefined primary metric
→ treat as zero
```

绝不：

```text
AI says hypothesis supported
→ set SUPPORTED
```

绝不：

```text
counterfactual result
→ direct Candidate / Champion / Live
```

必须始终成立：

```text
ResearchHypothesis
= falsifiable scoped claim

HypothesisRegistration
= proof that confirmatory rules were frozen before target evidence

HypothesisTestPlan
= exact planned evaluation

CounterfactualBaseline
= exact control condition

CounterfactualIntervention
= exact declared change

ControlledVariableSet
= everything else that must remain fixed

CounterfactualResult
= factual simulated comparison

HypothesisEvidenceSet
= immutable compatible evidence

HypothesisEvaluation
= deterministic support/not-support/inconclusive result

Research Memory
= provenance-preserving accumulated knowledge

AI
= hypothesis/proposal/interpretation assistant

QSP calculators
= measured numeric authority

Backtest / Walk-Forward / Shadow
= empirical evidence producers

Production
= completely outside hypothesis authority
```

只有当 QSP 能明确回答：

```text
这个 hypothesis 是 pre-registered、post-hoc 还是 exploratory？
它是在看到哪些 evidence 之前或之后提出的？
它的 falsification condition 是什么？
Primary criteria 是哪些？
Secondary criteria 是哪些？
是否在结果出现后改过标准？
计划测试了哪些全部 variants？
有没有 variant 被失败、取消或漏掉？
Baseline 的 exact strategy/config/runtime/dataset 是什么？
Intervention 精确改变了什么？
还有哪些变量必须保持不变？
是否发现 hidden research-condition difference？
这是 Strategy mutation 还是 fee/slippage stress？
结果是 historical simulation 还是 forward Shadow？
Counterfactual delta 的权威 metric 来自哪里？
某项 metric undefined 时如何处理？
是否有 independent replication？
Evidence 是否 sufficient？
为什么结论是 SUPPORTED、NOT_SUPPORTED 或 INCONCLUSIVE？
是否存在 material contradictory evidence？
AI 的解释是否只是 advisory？
为什么一次 ablation 不能被自动写成因果证明？
这个结论适用的 symbol/interval/dataset/runtime scope 是什么？
后续新 evidence 如何挑战旧结论而不删除历史？
这个研究结果为什么仍然不能直接改变 Candidate、Champion 或 Live？
```

QSP 才具备可审计、可证伪、避免后验挑选偏差的 AI Hypothesis 与 Counterfactual Research 基础。
