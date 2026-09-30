# QSP-07A Experiment 领域模型与 Parameter Space v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `experiment` / `strategy` / `backtest` integration  
> **Capability**: Experiment Domain Model / Parameter Space / Candidate Definition  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04C-Signal与Signal-Edge-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06B-Backtest-Execution-Simulator-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md`

---

# 1. Objective

本文件定义 QSP Experiment 的领域模型、参数空间、Candidate 生成规则、Candidate StrategyVersion 物化规则与实验输入冻结规则。

Experiment 的目标不是“自动找一个最好的参数”，而是建立一个可重复、可审计的研究容器：

```text
Frozen Baseline
+ Frozen Research Conditions
+ Frozen Parameter Space
→ Deterministic Candidate Set
→ Candidate StrategyVersions
→ Backtest Runs
→ Metric Snapshots
→ Evaluation Results
```

本文件重点解决：

```text
什么是 Experiment？
什么可以作为实验变量？
什么必须保持不变？
Parameter Space 如何定义？
Candidate 如何稳定生成？
Candidate 如何映射到正式 StrategyVersion？
如何保证重复实验生成相同 Candidate Set？
```

---

# 2. Core Principle

> **Experiment 是受控变量研究，不是任意配置批量执行器。**

一个 Strategy Parameter Experiment 中：

```text
Strategy parameters = variables
```

而：

```text
Dataset
Date Range
Initial Capital
Execution Model
Fee Model
Slippage Model
Exchange Rules
Metric Definition
Evaluator Definition
Runtime Code Revision
```

必须作为实验条件冻结。

否则 Candidate 之间无法形成可信的对照关系。

---

# 3. Scope

本规格包含：

```text
Experiment
ExperimentDefinition
ExperimentStatus
Baseline definition
Research condition freeze
ParameterDescriptor
ParameterSpace
ParameterDimension
ParameterValue
ParameterConstraint
Candidate generation
Candidate identity
Candidate deduplication
Candidate validation
Candidate StrategyVersion materialization
Candidate provenance
candidate-count guard
definition hash
parameter-space hash
persistence
public API
tests
acceptance criteria
```

---

# 4. Non-Goals

本规格不定义：

```text
Experiment worker scheduling
parallel Backtest execution
candidate ranking
best candidate selection
Pareto frontier
Walk-Forward
train/validation/forward segmentation
Bayesian optimization
genetic algorithm
random search
AI-generated parameter values
automatic Champion promotion
Live trading
```

Experiment Runner 与 Candidate Evaluation orchestration 在后续规格定义。

---

# 5. V1 Experiment Type

V1 正式支持：

```text
STRATEGY_PARAMETER_SEARCH
```

含义：

> 在固定研究条件下，仅改变 Strategy Definition / Strategy Config 中被显式声明为 tunable 的参数。

---

# 6. V1 Does Not Tune Environment

以下不是 Strategy Parameter：

```text
initial capital
fee rate
slippage rate
dataset
date range
execution timing policy
exchange rules
runtime code revision
```

它们属于：

```text
Research Conditions
```

---

# 7. Why Separate Variables and Conditions

例如：

```text
Candidate A fee = 0
Candidate B fee = 0.1%
```

即使 Return 不同，也不能说明 Strategy 参数本身导致差异。

因此一个正式 `STRATEGY_PARAMETER_SEARCH`：

```text
all candidates share identical research conditions
```

---

# 8. Experiment Aggregate

建议：

```text
Experiment
├── experimentId
├── name
├── description
├── type
├── definitionId
├── status
├── createdBy
├── createdAt
├── updatedAt
└── rowVersion
```

---

# 9. Experiment Status

领域状态：

```text
DRAFT
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

---

# 10. Lifecycle Boundary

07A 只固定状态 vocabulary 与定义冻结边界。

具体：

```text
RUNNING orchestration
failure aggregation
completion policy
parallelism
```

由后续 Experiment Runner 规格定义。

---

# 11. Definition Freeze Point

`DRAFT` 时允许编辑：

```text
baseline
research conditions
parameter space
constraints
evaluator reference
```

进入：

```text
VALIDATING
```

后开始冻结。

验证成功进入：

```text
READY
```

时：

```text
ExperimentDefinition immutable
```

---

# 12. No Mutation After READY

READY 之后若要修改：

```text
parameter range
dataset
fee model
date range
evaluator
```

必须：

```text
clone → new Experiment
```

不能修改原 ExperimentDefinition。

---

# 13. ExperimentDefinition

建议：

```text
ExperimentDefinition
├── experimentDefinitionId
├── experimentType
├── baselineStrategyVersionId
├── baselineConfigSnapshotId
├── datasetRevisionId
├── symbol
├── interval
├── evaluationStartTime
├── evaluationEndTime
├── initialPortfolioDefinition
├── executionModelSnapshotId
├── symbolTradingRulesRevision
├── metricDefinitionVersion
├── evaluatorDefinitionId
├── runtimeCodeRevision
├── parameterSpace
├── candidateGenerationVersion
├── maxCandidateCount
├── definitionHash
├── schemaVersion
└── createdAt
```

---

# 14. Baseline StrategyVersion

必须引用一个已经冻结的：

```text
StrategyVersion
```

V1 允许：

```text
CANDIDATE
SHADOW
CHAMPION
RETIRED
```

作为 Baseline。

---

# 15. DRAFT Baseline

正式 Experiment：

```text
must not use mutable DRAFT StrategyVersion
```

否则 ExperimentDefinition 即使不变，Baseline 内容仍可能变化。

---

# 16. Baseline Config

`baselineConfigSnapshotId` 必须与：

```text
baselineStrategyVersionId
```

一致。

不能从另一个 StrategyVersion 拼接 ConfigSnapshot。

---

# 17. Baseline Is a Reference Point

Baseline 作用：

```text
source definition for candidate cloning
reference parameter assignment
optional comparison target
```

它不是自动意义上的“最佳策略”。

---

# 18. Research Conditions

以下必须对所有 Candidate 相同：

```text
DatasetRevision
symbol
interval
evaluation range
initial portfolio
ExecutionModelSnapshot
SymbolTradingRulesRevision
RuntimeCodeRevision
MetricDefinitionVersion
EvaluatorDefinition
```

---

# 19. Dataset Revision

必须：

```text
READY
immutable
hash available
```

并满足 06A/06C 的 range 与 warm-up 要求。

---

# 20. Evaluation Range

Experiment 显式冻结：

```text
evaluationStartTime
evaluationEndTime
```

Candidate 不允许各自选择不同时间段。

---

# 21. Warm-Up

Warm-Up 由：

```text
candidate StrategyVersion IndicatorRequirements
```

与 Dataset 能力共同解析。

Candidate 可能改变 indicator period，因此所需 Warm-Up 可能不同。

---

# 22. Common Effective Dataset Coverage

Experiment validation 必须确保 Dataset 对所有合法 Candidate 提供足够历史数据。

不能让：

```text
Candidate A warm-up sufficient
Candidate B warm-up insufficient
```

在运行中才随机失败。

---

# 23. Warm-Up Preflight

Candidate set 生成后，READY 前必须验证：

```text
maximum required warm-up
```

可被 DatasetRevision 覆盖。

---

# 24. Initial Portfolio

V1 与 Backtest 一致：

```text
flat start
initial capital configurable
```

所有 Candidate 使用相同初始资本。

---

# 25. Execution Model

所有 Candidate 使用同一个：

```text
BacktestExecutionModelSnapshot
```

因此：

```text
fee
slippage
fill timing
fill policy
```

保持一致。

---

# 26. Metric Definition

所有 Candidate 必须使用相同：

```text
metricDefinitionVersion
```

否则结果不可直接比较。

---

# 27. Evaluator Definition

Experiment 可引用一个冻结：

```text
EvaluatorDefinition
```

用于后续 Candidate Evaluation。

07A 不负责排序 Candidate。

---

# 28. Runtime Code Revision

Experiment Definition 必须记录：

```text
runtimeCodeRevision
```

Candidate Backtest 必须使用同一 revision。

---

# 29. Parameter Space

建议：

```text
ParameterSpace
├── dimensions
├── constraints
├── generationPolicy
├── parameterSpaceHash
└── schemaVersion
```

---

# 30. V1 Generation Policy

正式支持：

```text
CARTESIAN_GRID
```

含义：

```text
all expanded values of dimension A
× all expanded values of dimension B
× ...
```

---

# 31. Why Grid First

V1 优先：

```text
determinism
auditability
simplicity
complete enumeration
```

而不是先实现：

```text
Bayesian optimizer
genetic search
random search
```

---

# 32. Parameter Dimension

建议：

```text
ParameterDimension
├── parameterKey
├── valueType
├── valueSource
├── values/range
└── order
```

---

# 33. ParameterKey

ParameterKey 必须是稳定、typed、由 Strategy Domain 支持的 key。

例如：

```text
indicator.ema.fast.period
indicator.ema.slow.period
signal.component.trend.weight
signal.green.threshold
signal.red.threshold
exit.minProfitRate
exit.trailing.activationRate
exit.trailing.distanceRate
```

---

# 34. No Arbitrary JSONPath

禁止 Experiment 直接接受：

```text
$.definition.foo.bar[3]
```

然后用反射/JSON Patch 修改 Strategy。

---

# 35. Why

任意 JSONPath 会导致：

```text
no type safety
no validation ownership
silent schema breakage
hard-to-audit mutation
```

---

# 36. Strategy Parameter Descriptor

Strategy Domain 应暴露：

```text
StrategyParameterDescriptor
├── parameterKey
├── valueType
├── targetType
├── tunable
├── minValue optional
├── maxValue optional
├── allowedValues optional
└── description
```

---

# 37. Parameter Target Type

建议：

```text
INDICATOR_PARAMETER
SIGNAL_COMPONENT_WEIGHT
SIGNAL_THRESHOLD
EXIT_PARAMETER
STRATEGY_PARAMETER
```

---

# 38. Not Tunable by Default

只有：

```text
descriptor.tunable = true
```

的参数可进入 ParameterSpace。

默认：

```text
not tunable
```

---

# 39. Protected Fields

Experiment 不能修改：

```text
strategyId
strategyVersionId
version status
createdBy
codeRevision
dataset
execution mode
live trading switch
exchange credentials
```

---

# 40. Parameter Value Types

V1 支持：

```text
INTEGER
DECIMAL
BOOLEAN
ENUM
```

字符串自由文本不作为通用搜索参数。

---

# 41. Why No Arbitrary String Search

自由字符串通常意味着：

```text
unbounded semantics
typos
non-comparable values
```

如果需要类别参数，使用：

```text
ENUM
```

---

# 42. Value Sources

V1 支持：

```text
EXPLICIT_VALUES
INTEGER_RANGE
DECIMAL_RANGE
```

---

# 43. EXPLICIT_VALUES

例如：

```text
RSI period:
[7, 14, 21]
```

---

# 44. INTEGER_RANGE

例如：

```text
start = 5
end = 20
step = 5
```

展开：

```text
5, 10, 15, 20
```

---

# 45. DECIMAL_RANGE

例如：

```text
start = 0.005
end = 0.020
step = 0.005
```

展开：

```text
0.005
0.010
0.015
0.020
```

---

# 46. Decimal Arithmetic

DECIMAL_RANGE 必须使用：

```text
BigDecimal
```

禁止：

```text
double loop
```

---

# 47. Inclusive End

V1 Range 语义：

```text
start inclusive
end inclusive when exactly reachable by step
```

---

# 48. Invalid Range

以下直接验证失败：

```text
step <= 0
start > end
type mismatch
range outside descriptor bounds
```

---

# 49. Duplicate Values

同一 Dimension：

```text
[9, 9, 12]
```

canonicalization 后：

```text
[9, 12]
```

---

# 50. Stable Value Ordering

值按 Parameter type 的 canonical ordering 排序。

不能依赖用户 JSON 输入顺序来决定 Candidate identity。

---

# 51. Boolean Ordering

固定：

```text
false
true
```

---

# 52. Enum Ordering

使用：

```text
descriptor-defined enum order
```

或稳定 lexical order。

必须固定一种。

V1 推荐：

```text
descriptor-defined order
```

---

# 53. Dimension Ordering

所有 Dimension 按：

```text
parameterKey lexical ascending
```

进行 canonical ordering。

`order` 字段仅用于 UI 展示，不影响 Candidate identity。

---

# 54. Parameter Space Hash

对 canonical：

```text
dimensions
expanded values
constraints
generation policy
schema version
```

生成：

```text
SHA-256 parameterSpaceHash
```

---

# 55. Candidate Combination Count

Raw Cartesian Count：

```text
RawCandidateCount
=
Π dimensionValueCount
```

---

# 56. Overflow Guard

计算 CandidateCount 时必须：

```text
overflow-safe
```

建议使用：

```text
BigInteger
```

做组合数量预计算。

---

# 57. maxCandidateCount

Experiment Definition 必须包含：

```text
maxCandidateCount
```

并受 Platform 上限约束。

---

# 58. Platform Safety Limit

建议 Platform Config：

```text
experiment.maxCandidateCount
```

例如初期可配置为：

```text
500
```

具体默认值由部署配置决定，不硬编码业务语义。

---

# 59. Candidate Explosion

如果：

```text
RawCandidateCount > allowed max
```

Experiment：

```text
validation fails
```

不能边生成边发现爆炸。

---

# 60. Parameter Assignment

一个 Candidate 的参数值：

```text
ParameterAssignment
├── parameterKey
├── typedValue
└── canonicalValue
```

---

# 61. Candidate Parameter Map

建议逻辑结构：

```text
SortedMap<ParameterKey, ParameterValue>
```

但持久化不能依赖 Java Map iteration。

必须 canonical serialize。

---

# 62. Parameter Constraints

仅 Cartesian Product 不足以表达：

```text
EMA_FAST < EMA_SLOW
RED_THRESHOLD < GREEN_THRESHOLD
```

因此 V1 支持有限的 typed constraints。

---

# 63. Constraint Model

建议：

```text
ParameterConstraint
├── leftOperand
├── operator
├── rightOperand
└── reasonCode
```

---

# 64. Operand

Operand 只能是：

```text
PARAMETER_KEY
CONSTANT
```

---

# 65. Operators

V1 支持：

```text
LT
LTE
GT
GTE
EQ
NEQ
```

---

# 66. No Expression DSL

V1 不实现：

```text
SpEL
MVEL
JavaScript
Groovy
arbitrary formula strings
```

---

# 67. Constraint Example

```text
left = indicator.ema.fast.period
operator = LT
right = indicator.ema.slow.period
```

---

# 68. Constraint Evaluation

Constraint 只用于：

```text
candidate pruning / early validation
```

它不替代 StrategyVersion 完整 Domain Validation。

---

# 69. Candidate Generation Pipeline

正式顺序：

```text
1. canonicalize dimensions
2. expand all dimension values
3. validate descriptor/type/bounds
4. calculate raw candidate count
5. enforce maxCandidateCount
6. enumerate Cartesian combinations
7. canonicalize assignment
8. evaluate ParameterConstraints
9. identify baseline-equivalent assignment
10. generate CandidateDefinitionHash
11. assign stable candidate ordinal/key
12. persist candidate definition
```

---

# 70. Deterministic Enumeration

相同：

```text
ExperimentDefinition
candidateGenerationVersion
```

必须产生相同：

```text
Candidate count
Candidate ordinal
Parameter assignments
CandidateDefinitionHash
```

---

# 71. Candidate Generation Version

保存：

```text
candidateGenerationVersion
```

例如：

```text
CARTESIAN_GRID_V1
```

未来 enumeration semantics 变化时不能静默复用旧版本名。

---

# 72. Candidate Ordinal

建议：

```text
1..N
```

由 canonical Cartesian enumeration 产生。

---

# 73. Candidate Key

可读 key：

```text
C000001
C000002
...
```

只在 Experiment 内唯一。

---

# 74. CandidateDefinitionHash

对：

```text
baselineStrategyVersionId
baseline definition hash
canonical parameter assignment
candidate materializer version
```

生成：

```text
SHA-256
```

---

# 75. ExperimentCandidate

建议：

```text
ExperimentCandidate
├── experimentCandidateId
├── experimentId
├── candidateKey
├── candidateOrdinal
├── candidateDefinitionHash
├── parameterAssignments
├── generationStatus
├── validationStatus
├── validationReasonCodes
├── baselineEquivalent
├── derivedStrategyVersionId nullable
├── createdAt
└── immutableDefinition
```

---

# 76. Candidate Generation Status

07A 使用：

```text
GENERATED
PRUNED
MATERIALIZED
```

执行/Backtest 状态由后续 Runner 规格拥有。

---

# 77. Validation Status

```text
PENDING
VALID
INVALID
```

---

# 78. PRUNED Candidate

违反显式 ParameterConstraint：

```text
generationStatus = PRUNED
validationStatus = INVALID
```

并保存原因。

---

# 79. Persist Pruned Candidates?

V1 推荐：

```text
yes, lightweight record
```

原因：

```text
audit raw search space
explain candidate count
reproduce generation
```

---

# 80. Raw vs Effective Candidate Count

Experiment 应能报告：

```text
rawCandidateCount
prunedCandidateCount
validCandidateCount
materializedCandidateCount
baselineEquivalentCount
```

---

# 81. Baseline Assignment

从 Baseline StrategyVersion 解析所有 Dimension 对应的当前值：

```text
BaselineParameterAssignment
```

---

# 82. Baseline Equivalent Candidate

如果一个 generated Candidate 的全部 assignments 等于 Baseline 当前值：

```text
baselineEquivalent = true
```

---

# 83. No Duplicate Derived Baseline Version

Baseline-equivalent Candidate：

```text
derivedStrategyVersionId = baselineStrategyVersionId
```

或明确引用 Baseline，不创建内容完全相同的新 StrategyVersion。

---

# 84. Baseline Outside Search Space

Parameter Space 不要求必须包含 Baseline。

即使没有 baseline-equivalent Candidate：

```text
Baseline
```

仍可以作为独立对照 Run。

---

# 85. Candidate Materialization

合法 Candidate 必须通过正式 Strategy Domain 物化为：

```text
immutable StrategyVersion
```

后才能进入正式 Backtest。

---

# 86. Why Materialize StrategyVersion

BacktestRun 已正式要求：

```text
strategyVersionId
strategyConfigSnapshotId
```

因此 Experiment 不得绕过 StrategyVersion，直接把任意 JSON 参数塞进 Runtime。

---

# 87. Materialization Pipeline

建议：

```text
load frozen Baseline StrategyVersion
→ clone to in-memory Draft Definition
→ apply typed ParameterAssignments
→ resolve IndicatorRequirements
→ resolve SignalDefinition
→ resolve ExitDefinition
→ resolve StrategyConfigSnapshot
→ full StrategyVersion validation
→ if valid, persist/freeze derived StrategyVersion as CANDIDATE
→ link derivedStrategyVersionId to ExperimentCandidate
```

---

# 88. Invalid Candidate Materialization

如果完整 Strategy validation 失败：

```text
validationStatus = INVALID
```

并保存：

```text
validationReasonCodes
```

不创建正式 derived StrategyVersion。

---

# 89. Strategy Domain Owns Validation

Experiment 不能复制：

```text
Indicator period validation
Signal threshold validation
Exit rule validation
```

它调用 Strategy Public API。

---

# 90. Parameter Application API

建议 Strategy Public API：

```java
public interface StrategyCandidateMaterializer {
    CandidateMaterializationResult materialize(
        StrategyVersionId baselineVersionId,
        List<ParameterAssignment> assignments,
        CandidateProvenance provenance
    );
}
```

---

# 91. No Cross-Module Internal Access

`experiment` 禁止直接访问：

```text
strategy.internal.StrategyVersionRepository
```

---

# 92. Candidate Provenance

建议：

```text
CandidateProvenance
├── experimentId
├── experimentCandidateId
├── candidateKey
├── baselineStrategyVersionId
└── candidateDefinitionHash
```

---

# 93. Provenance Persistence

即使 StrategyVersion 本身不增加 Experiment-specific 字段：

```text
experiment_candidate
```

必须保留：

```text
derivedStrategyVersionId
```

完整 lineage。

---

# 94. Derived StrategyVersion Status

正式物化后：

```text
status = CANDIDATE
```

它是冻结、可 Backtest 的研究候选版本。

---

# 95. Candidate Does Not Mean Validated Winner

`CANDIDATE` 只表示：

```text
immutable candidate StrategyVersion
```

不表示：

```text
good performance
promotion approved
Champion
```

---

# 96. Version Naming

生成的人类可读 version 建议：

```text
exp-<experimentShortId>-c<ordinal>
```

例如：

```text
exp-a1b2c3-c000017
```

---

# 97. Version Naming Is Not Identity

真正 identity：

```text
StrategyVersion UUID
CandidateDefinitionHash
```

version string 只用于可读性。

---

# 98. Materialization Idempotency

同一：

```text
ExperimentCandidate
```

重复 materialize：

```text
must return same linked StrategyVersion
```

不能生成多个 derived versions。

---

# 99. Materialization Concurrency

数据库必须保证：

```text
one candidate → at most one derivedStrategyVersionId
```

并发调用不能重复创建。

---

# 100. Baseline Config Clone

Candidate ConfigSnapshot 必须：

```text
start from baseline immutable snapshot
apply only declared parameter changes
```

未声明参数保持完全一致。

---

# 101. Indicator Parameter Change

例如：

```text
EMA_FAST period 9 → 12
```

必须产生新的：

```text
IndicatorRequirements
```

并重新计算：

```text
warm-up requirement
```

---

# 102. Signal Weight Change

例如：

```text
trend weight 0.30 → 0.40
```

只改变 Candidate 的：

```text
SignalDefinition
```

不能修改 Baseline。

---

# 103. Exit Parameter Change

例如：

```text
minProfitRate 0.01 → 0.015
```

只改变 derived StrategyVersion 的：

```text
ExitDefinition / StrategyConfigSnapshot
```

---

# 104. Deep Copy Semantics

Materializer 必须：

```text
copy-on-write
```

禁止 Candidate 修改共享 Baseline mutable object。

---

# 105. StrategyVersion Immutability

derived StrategyVersion freeze 后：

```text
immutable
```

如果要基于它继续变化：

```text
new candidate/new version
```

---

# 106. Candidate Backtest Definition

07A 只规定映射原则。

每个 valid materialized Candidate 后续生成 BacktestRun 时必须继承相同：

```text
datasetRevision
evaluation range
initial portfolio
execution model
rules revision
runtime code revision
metric definition
```

唯一策略差异来自：

```text
derived StrategyVersion
```

---

# 107. Candidate Backtest Config

`BacktestRunDefinition.strategyVersionId`：

```text
derivedStrategyVersionId
```

其 ConfigSnapshot：

```text
derived StrategyConfigSnapshot
```

---

# 108. Baseline Backtest

Experiment 后续应有 Baseline Backtest。

它使用：

```text
baselineStrategyVersionId
```

和完全相同 Research Conditions。

具体运行编排由后续规格定义。

---

# 109. No Result-Dependent Generation in V1

正式 V1：

```text
generate full Candidate Set before running Candidate Backtests
```

---

# 110. Why

避免 Candidate N 的结果动态改变：

```text
Candidate N+1 parameter space
```

从而使实验定义不再是固定输入。

---

# 111. Adaptive Search Future

Bayesian/Genetic/AI search 属于未来新的：

```text
generation policy
```

必须记录：

```text
generation history
seed
algorithm version
observation sequence
```

V1 不实现。

---

# 112. No Random Search V1

即使有 randomSeed 字段概念，07A：

```text
CARTESIAN_GRID_V1
```

不使用随机数。

---

# 113. Candidate Deduplication

不同输入表示如果 canonical 后相同：

```text
0.01
0.010
```

必须视为同一 ParameterValue。

---

# 114. Decimal Canonicalization

推荐：

```text
strip insignificant trailing zeros
plain decimal string
```

例如：

```text
0.0100 → 0.01
```

用于 Hash。

---

# 115. Integer Canonicalization

```text
"014" → 14
```

禁止字符串表示差异产生不同 Candidate。

---

# 116. Enum Canonicalization

使用正式 enum constant：

```text
SIGNAL_AND_PROFIT
```

不使用 UI label。

---

# 117. Boolean Canonicalization

固定：

```text
true
false
```

小写 JSON boolean 语义。

---

# 118. Constraint Canonicalization

Constraint 排序按：

```text
left operand
operator
right operand
```

稳定排序后进入 ParameterSpace Hash。

---

# 119. Definition Hash

ExperimentDefinitionHash 至少覆盖：

```text
experimentType
baselineStrategyVersionId
baseline definition/config hashes
datasetRevisionId/hash
symbol
interval
evaluation range
initial portfolio
execution model hash
rules revision
metric definition version
evaluator definition hash/id
runtime code revision
parameterSpaceHash
candidateGenerationVersion
maxCandidateCount
schemaVersion
```

---

# 120. CreatedAt Exclusion

以下不进入 DefinitionHash：

```text
experimentId
createdAt
updatedAt
display name
description
```

因为它们不改变研究语义。

---

# 121. Experiment Name

Name/Description 可用于 UI。

READY 后是否允许改显示文本：

V1 推荐：

```text
display metadata may be edited
research definition may not
```

---

# 122. Candidate Hash and Experiment Hash

CandidateDefinitionHash 不依赖：

```text
candidate UUID
createdAt
```

但依赖：

```text
baseline content
assignment
materializer version
```

---

# 123. Candidate Materializer Version

保存：

```text
candidateMaterializerVersion
```

例如：

```text
STRATEGY_CANDIDATE_MATERIALIZER_V1
```

防止未来参数应用语义改变而 hash 不变。

---

# 124. Parameter Descriptor Version

如果 StrategyParameterDescriptor registry 会演进，ExperimentDefinition 应冻结：

```text
descriptorSchemaVersion
```

或让它进入 Baseline StrategyVersion definition hash。

V1 推荐：

```text
descriptor semantics owned by StrategyVersion + materializerVersion
```

避免额外复杂表。

---

# 125. Parameter Validation Layers

必须有三层：

```text
Layer 1: ParameterSpace structural validation
Layer 2: ParameterConstraint validation
Layer 3: StrategyVersion domain validation
```

---

# 126. Layer 1

检查：

```text
parameter exists
tunable
type
bounds
enum values
range
duplicates
candidate count
```

---

# 127. Layer 2

检查：

```text
cross-parameter constraints
```

用于提前 pruning。

---

# 128. Layer 3

最终权威：

```text
Strategy Candidate Materializer + Strategy Domain Validator
```

---

# 129. Invalid Is Research Fact

Candidate INVALID 不是系统异常。

例如：

```text
EMA fast >= EMA slow
```

可以是预期的候选过滤结果。

---

# 130. System Failure

以下不是 INVALID：

```text
database unavailable
Strategy API throws unexpected exception
hashing failure
serialization corruption
```

它们属于 Experiment system failure。

---

# 131. Validation Reason Codes

建议：

```text
PARAMETER_NOT_TUNABLE
PARAMETER_NOT_FOUND
PARAMETER_TYPE_MISMATCH
PARAMETER_VALUE_OUT_OF_RANGE
PARAMETER_ENUM_VALUE_INVALID
PARAMETER_RANGE_INVALID
PARAMETER_CONSTRAINT_FAILED
PARAMETER_SPACE_TOO_LARGE
DUPLICATE_PARAMETER_DIMENSION
BASELINE_PARAMETER_UNRESOLVED
CANDIDATE_STRATEGY_INVALID
CANDIDATE_WARMUP_UNSUPPORTED
```

---

# 132. Evidence

Validation 应保存结构化 evidence：

```text
parameterKey
actualValue
expectedType
allowedRange
constraint
candidateKey
baselineValue
```

不要只保存字符串 message。

---

# 133. Persistence — experiment

建议：

```text
experiment
```

字段：

```text
id UUID PK
name VARCHAR NOT NULL
description TEXT NULL
type VARCHAR NOT NULL
definition_id UUID NULL
status VARCHAR NOT NULL
created_by VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
row_version BIGINT NOT NULL
```

---

# 134. Persistence — experiment_definition

建议：

```text
experiment_definition
```

字段：

```text
id UUID PK
experiment_id UUID NOT NULL UNIQUE
experiment_type VARCHAR NOT NULL
baseline_strategy_version_id UUID NOT NULL
baseline_config_snapshot_id UUID NOT NULL
dataset_revision_id UUID NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
evaluation_start_time TIMESTAMPTZ NOT NULL
evaluation_end_time TIMESTAMPTZ NOT NULL
initial_portfolio_json JSONB NOT NULL
execution_model_snapshot_id UUID NOT NULL
symbol_trading_rules_revision VARCHAR NOT NULL
metric_definition_version VARCHAR NOT NULL
evaluator_definition_id UUID NOT NULL
runtime_code_revision VARCHAR NOT NULL
parameter_space_json JSONB NOT NULL
parameter_space_hash VARCHAR NOT NULL
candidate_generation_version VARCHAR NOT NULL
candidate_materializer_version VARCHAR NOT NULL
max_candidate_count BIGINT NOT NULL
raw_candidate_count BIGINT NULL
effective_candidate_count BIGINT NULL
definition_hash VARCHAR NOT NULL
schema_version INTEGER NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

---

# 135. Persistence — experiment_candidate

建议：

```text
experiment_candidate
```

字段：

```text
id UUID PK
experiment_id UUID NOT NULL
candidate_key VARCHAR NOT NULL
candidate_ordinal BIGINT NOT NULL
candidate_definition_hash VARCHAR NOT NULL
parameter_assignments_json JSONB NOT NULL
generation_status VARCHAR NOT NULL
validation_status VARCHAR NOT NULL
validation_reason_codes_json JSONB NOT NULL
validation_evidence_json JSONB NOT NULL
baseline_equivalent BOOLEAN NOT NULL
derived_strategy_version_id UUID NULL
created_at TIMESTAMPTZ NOT NULL
UNIQUE(experiment_id, candidate_key)
UNIQUE(experiment_id, candidate_ordinal)
UNIQUE(experiment_id, candidate_definition_hash)
```

---

# 136. Candidate Assignment Queryability

V1 可以先使用：

```text
JSONB
```

保存 assignments。

如果后续需要大规模按参数 SQL 分析，再增加：

```text
experiment_candidate_parameter
```

不要提前过度拆表。

---

# 137. No Hard Delete

READY/RUNNING/COMPLETED Experiment：

```text
no hard delete of definition/candidates
```

研究审计事实必须保留。

---

# 138. DRAFT Delete

尚未冻结且没有研究结果的 DRAFT 可允许删除。

具体 retention policy 可后续统一定义。

---

# 139. Public API

建议：

```text
CreateExperimentCommand
UpdateDraftExperimentDefinitionCommand
DefineParameterSpaceCommand
ValidateExperimentCommand
GenerateExperimentCandidatesCommand
MaterializeExperimentCandidatesCommand
GetExperimentQuery
GetExperimentDefinitionQuery
ListExperimentCandidatesQuery
GetExperimentCandidateQuery
CloneExperimentCommand
```

---

# 140. Command Boundary

`experiment` 通过 Public API 调用：

```text
strategy
backtest
```

禁止跨模块 repository 访问。

---

# 141. Generate Idempotency

同一 frozen ExperimentDefinition：

重复：

```text
GenerateExperimentCandidatesCommand
```

必须得到同一 Candidate Set。

---

# 142. No Append-On-Retry

Retry 不能：

```text
first run creates C000001..C000100
retry creates C000101..C000200
```

---

# 143. Materialize Idempotency

重复 Materialize：

```text
existing derivedStrategyVersionId reused
```

---

# 144. Transaction Boundaries

不要把 500 个 Candidate StrategyVersion 的创建放在一个超大 transaction。

推荐：

```text
candidate generation persistence in batches
candidate materialization per candidate / bounded batch
```

但必须保持幂等。

---

# 145. Partial Materialization

如果系统在第 120 个 Candidate 后 crash：

Retry：

```text
reuse 1..120
continue remaining
```

不能重复创建版本。

---

# 146. READY Semantics

Experiment 进入 READY 前至少必须：

```text
definition valid
parameter space valid
candidate set deterministically generated
valid candidates materializable
dataset warm-up sufficient
research conditions resolved
```

---

# 147. Materialize Before READY?

V1 推荐：

```text
VALIDATING
→ generate candidates
→ materialize valid candidates
→ validate warm-up
→ READY
```

这样 READY 表示后续 Runner 不会因基本 Candidate Definition 问题失败。

---

# 148. Candidate Count Reporting

UI/API 显示：

```text
dimensions
raw combinations
pruned
invalid
valid/materialized
baseline equivalent
```

---

# 149. Parameter Space Preview

DRAFT 阶段应支持：

```text
PreviewParameterSpaceQuery
```

返回：

```text
expanded dimension counts
raw candidate count
sample assignments
validation warnings
```

但不持久化正式 Candidate。

---

# 150. Preview Is Not Formal Generation

Preview：

```text
may be recalculated
```

READY 前正式 Generation 才产生不可变 Candidate facts。

---

# 151. Preview Limit

Preview 不应返回全部超大 Candidate Set。

只返回：

```text
count
first N samples
validation summary
```

---

# 152. Security

Parameter Space 不能包含：

```text
API keys
credentials
secret endpoints
```

StrategyParameterDescriptor 也不得暴露 secret config。

---

# 153. Logging

不要把完整大型 Candidate JSON 全量打印日志。

记录：

```text
experimentId
candidateKey
candidateDefinitionHash
validationStatus
reasonCode
```

---

# 154. Observability

建议：

```text
qsp.experiment.created
qsp.experiment.validation.failed
qsp.experiment.candidate.generated
qsp.experiment.candidate.pruned
qsp.experiment.candidate.invalid
qsp.experiment.candidate.materialized
```

---

# 155. Metric Cardinality

不要用：

```text
experimentId
candidateKey
strategyVersionId
```

作为普通 metrics tag。

---

# 156. Unit Test — Explicit Values

Dimension：

```text
EMA_FAST = [9, 12]
EMA_SLOW = [21, 30]
```

Raw Candidate：

```text
4
```

---

# 157. Unit Test — Integer Range

```text
start=5
end=20
step=5
```

展开：

```text
5,10,15,20
```

---

# 158. Unit Test — Decimal Range

```text
0.005..0.020 step 0.005
```

使用 BigDecimal，准确产生：

```text
0.005
0.010
0.015
0.020
```

---

# 159. Decimal Canonical Test

输入：

```text
0.01
0.010
0.0100
```

最终只有一个 canonical value：

```text
0.01
```

---

# 160. Dimension Ordering Test

用户以不同 JSON 顺序提交 Dimension。

ParameterSpaceHash：

```text
same
```

---

# 161. Value Ordering Test

用户输入：

```text
[21, 7, 14]
```

与：

```text
[7, 14, 21]
```

canonical space：

```text
same
```

---

# 162. Candidate Determinism Test

同一 Definition 生成 100 次：

```text
same candidate count
same ordinal
same assignment
same candidate hash
```

---

# 163. Constraint Pruning Test

```text
FAST=[9,21]
SLOW=[12,18]
constraint FAST < SLOW
```

不合法组合必须：

```text
PRUNED
```

---

# 164. Candidate Count Limit Test

组合数超过：

```text
maxCandidateCount
```

Validation 在生成前失败。

---

# 165. Overflow Test

构造巨大 dimension counts。

组合数计算：

```text
must not long overflow to negative/small number
```

---

# 166. Not Tunable Test

Parameter descriptor：

```text
tunable=false
```

ParameterSpace 引用它：

```text
validation fail
```

---

# 167. Type Mismatch Test

INTEGER 参数传：

```text
"abc"
```

validation fail。

---

# 168. Bounds Test

Descriptor：

```text
min=2
max=200
```

值：

```text
201
```

validation fail。

---

# 169. Baseline Equivalent Test

Candidate assignments 与 Baseline 完全相同：

```text
baselineEquivalent=true
```

且不创建重复 StrategyVersion。

---

# 170. Baseline Outside Space Test

ParameterSpace 不包含 Baseline 值。

Experiment 仍合法。

---

# 171. Materialization Test

改变：

```text
EMA_FAST period
```

生成新的 frozen StrategyVersion。

Baseline 不变。

---

# 172. Signal Parameter Materialization Test

改变：

```text
green threshold
```

只改变 Candidate SignalDefinition。

---

# 173. Exit Parameter Materialization Test

改变：

```text
minProfitRate
```

只改变 Candidate ExitDefinition/ConfigSnapshot。

---

# 174. Full Domain Validation Test

ParameterConstraint 未捕获某个 Strategy invariant。

Materializer 最终 Validator 拒绝 Candidate：

```text
INVALID
```

---

# 175. Materialization Idempotency Test

同 Candidate 并发 Materialize 两次：

```text
one derived StrategyVersion
```

---

# 176. Partial Materialization Retry Test

中途失败后 Retry：

```text
existing versions reused
remaining candidates continue
```

---

# 177. Baseline Mutation Isolation Test

Materialize Candidate 后：

```text
baseline definition/hash unchanged
```

---

# 178. Definition Hash Test

只改变：

```text
fee model
```

虽然 fee 不是 Parameter，但 ExperimentDefinitionHash 必须变化。

---

# 179. Parameter Space Hash Test

只改变：

```text
EMA_FAST values
```

ParameterSpaceHash 与 DefinitionHash 都变化。

---

# 180. Display Metadata Hash Test

只改：

```text
Experiment name/description
```

DefinitionHash 不变化。

---

# 181. Dataset Change Test

只改：

```text
DatasetRevision
```

DefinitionHash 变化。

---

# 182. Runtime Revision Change Test

只改：

```text
runtimeCodeRevision
```

DefinitionHash 变化。

---

# 183. Warm-Up Coverage Test

某 Candidate period 需要更多 Warm-Up，Dataset 不足。

Experiment 不进入 READY。

---

# 184. Research Condition Isolation Test

所有 materialized Candidate 后续 Backtest Definition 必须共享：

```text
dataset
range
initial capital
execution model
rules
runtime revision
metric version
```

---

# 185. Architecture Test

验证：

```text
experiment
```

不访问：

```text
strategy.internal
backtest.internal
portfolio.internal
trading.internal
```

---

# 186. PostgreSQL Testcontainers

至少覆盖：

```text
Experiment lifecycle persistence
definition immutability
candidate uniqueness
candidate ordinal uniqueness
candidate hash uniqueness
materialization link
optimistic locking
JSONB assignments
retry idempotency
```

---

# 187. Implementation Tasks

## Task 1 — Create Experiment Domain

实现：

```text
Experiment
ExperimentStatus
ExperimentDefinition
```

## Task 2 — Implement Parameter Descriptor Contract

通过 Strategy Public API 暴露：

```text
StrategyParameterDescriptor
```

## Task 3 — Implement ParameterSpace

支持：

```text
EXPLICIT_VALUES
INTEGER_RANGE
DECIMAL_RANGE
```

## Task 4 — Implement Canonicalization

覆盖：

```text
dimensions
values
decimals
constraints
assignments
```

## Task 5 — Implement Parameter Constraints

只支持 typed：

```text
LT/LTE/GT/GTE/EQ/NEQ
```

## Task 6 — Implement Candidate Count Guard

使用 overflow-safe count + Platform max。

## Task 7 — Implement Candidate Generator

实现：

```text
CARTESIAN_GRID_V1
```

稳定 ordinal/key/hash。

## Task 8 — Implement Candidate Materializer Integration

通过 Strategy Public API：

```text
clone baseline
apply assignments
validate
freeze CANDIDATE
```

## Task 9 — Implement Provenance

ExperimentCandidate 关联：

```text
baseline version
derived version
candidate hash
```

## Task 10 — Implement Definition/Space Hash

Canonical SHA-256。

## Task 11 — Implement Persistence

Flyway + jOOQ：

```text
experiment
experiment_definition
experiment_candidate
```

## Task 12 — Implement Public API

Create/Update/Preview/Validate/Generate/Materialize/Get/List/Clone。

## Task 13 — Add Tests

覆盖：

```text
range expansion
canonicalization
constraints
candidate count
determinism
materialization
immutability
retry
warm-up
research condition isolation
architecture
```

---

# 188. Acceptance Criteria

完成本规格后必须满足：

1. Experiment 是独立领域聚合。
2. V1 支持 STRATEGY_PARAMETER_SEARCH。
3. Experiment 区分 variables 与 research conditions。
4. Dataset 不是 Candidate 参数。
5. Date range 不是 Candidate 参数。
6. Initial capital 不是 Candidate 参数。
7. Fee/slippage 不是 Candidate 参数。
8. Execution model 不是 Candidate 参数。
9. Runtime revision 不是 Candidate 参数。
10. Metric definition 不是 Candidate 参数。
11. READY 后 ExperimentDefinition immutable。
12. 修改研究定义必须 clone/new Experiment。
13. Baseline StrategyVersion 必须 immutable。
14. DRAFT Baseline 不允许正式 Experiment。
15. Baseline ConfigSnapshot 必须匹配 Baseline Version。
16. DatasetRevision 必须冻结。
17. 所有 Candidate 使用相同 symbol/interval/range。
18. 所有 Candidate 使用相同 initial portfolio。
19. 所有 Candidate 使用相同 ExecutionModel。
20. 所有 Candidate 使用相同 TradingRulesRevision。
21. 所有 Candidate 使用相同 RuntimeCodeRevision。
22. 所有 Candidate 使用相同 MetricDefinitionVersion。
23. EvaluatorDefinition 被冻结引用。
24. ParameterSpace 有 schema/version。
25. V1 GenerationPolicy 为 CARTESIAN_GRID。
26. ParameterDimension 使用稳定 ParameterKey。
27. 不允许 arbitrary JSONPath mutation。
28. Strategy Domain 暴露 typed ParameterDescriptor。
29. Parameter 默认 not tunable。
30. 只有 tunable 参数可进入搜索空间。
31. V1 支持 INTEGER。
32. V1 支持 DECIMAL。
33. V1 支持 BOOLEAN。
34. V1 支持 ENUM。
35. V1 支持 EXPLICIT_VALUES。
36. V1 支持 INTEGER_RANGE。
37. V1 支持 DECIMAL_RANGE。
38. Decimal range 使用 BigDecimal。
39. Range step 必须 > 0。
40. Range canonicalization deterministic。
41. Duplicate values 被去重。
42. Dimension canonical order 固定。
43. Value canonical order 固定。
44. ParameterSpaceHash 使用 canonical representation。
45. CandidateCount 在生成前计算。
46. CandidateCount 使用 overflow-safe arithmetic。
47. maxCandidateCount 可配置。
48. 超限 Experiment validation fail。
49. ParameterConstraint 支持 LT/LTE/GT/GTE/EQ/NEQ。
50. ParameterConstraint 不使用脚本 DSL。
51. Constraint 只用于 pruning，不替代 Strategy validation。
52. Candidate generation deterministic。
53. CandidateGenerationVersion 被记录。
54. CandidateOrdinal deterministic。
55. CandidateKey 在 Experiment 内唯一。
56. CandidateDefinitionHash deterministic。
57. Candidate assignment canonical。
58. 0.01 与 0.010 不产生重复 Candidate。
59. PRUNED Candidate 有 reason/evidence。
60. Raw/Pruned/Valid counts 可查询。
61. Baseline assignment 可解析。
62. Baseline-equivalent Candidate 被识别。
63. Baseline-equivalent Candidate 不创建重复 StrategyVersion。
64. Baseline 不必位于 ParameterSpace。
65. Valid Candidate 必须物化正式 StrategyVersion。
66. Experiment 不绕过 StrategyVersion 直接执行任意 JSON。
67. Materialization 从 Baseline clone。
68. Materialization 只应用声明参数。
69. 未声明 Baseline 参数保持不变。
70. Candidate IndicatorRequirements 可随参数变化。
71. Candidate SignalDefinition 可随参数变化。
72. Candidate ExitDefinition 可随参数变化。
73. Candidate ConfigSnapshot immutable。
74. Strategy Domain 执行最终完整 validation。
75. Invalid Candidate 不创建 derived StrategyVersion。
76. Derived StrategyVersion status=CANDIDATE。
77. CANDIDATE 不表示性能合格。
78. Experiment 保存 Candidate provenance。
79. Materialization idempotent。
80. 并发 Materialization 不重复创建版本。
81. Baseline 不被 Candidate mutation。
82. Candidate Backtest 使用 derived StrategyVersion。
83. Candidate Backtest 使用统一 Research Conditions。
84. Candidate Set 在任何 Backtest 运行前完整生成。
85. V1 不做 result-dependent adaptive generation。
86. V1 不做 Random Search。
87. V1 不做 Bayesian Optimization。
88. V1 不做 Genetic Search。
89. V1 不做 AI candidate generation。
90. ExperimentDefinitionHash 覆盖所有研究语义输入。
91. Display name/description 不进入 DefinitionHash。
92. CandidateMaterializerVersion 被记录。
93. Parameter validation 分三层。
94. INVALID Candidate 与 system failure 区分。
95. Validation 使用 structured ReasonCode/Evidence。
96. ExperimentDefinition 持久化。
97. ExperimentCandidate 持久化。
98. Candidate assignments 可审计。
99. READY 后定义/候选不 hard delete。
100. Generate command idempotent。
101. Retry 不 append duplicate candidates。
102. Partial Materialization retry 安全。
103. Parameter Space Preview 不生成正式 Candidate。
104. Preview 不返回无限 Candidate 列表。
105. Experiment 不存 secrets。
106. Explicit Values Test 通过。
107. Integer Range Test 通过。
108. Decimal Range Test 通过。
109. Decimal Canonical Test 通过。
110. Dimension Ordering Test 通过。
111. Value Ordering Test 通过。
112. Candidate Determinism Test 通过。
113. Constraint Pruning Test 通过。
114. Candidate Count Limit Test 通过。
115. Overflow Test 通过。
116. Not Tunable Test 通过。
117. Type Mismatch Test 通过。
118. Bounds Test 通过。
119. Baseline Equivalent Test 通过。
120. Baseline Outside Space Test 通过。
121. Indicator Materialization Test 通过。
122. Signal Materialization Test 通过。
123. Exit Materialization Test 通过。
124. Full Domain Validation Test 通过。
125. Materialization Idempotency Test 通过。
126. Partial Materialization Retry Test 通过。
127. Baseline Mutation Isolation Test 通过。
128. Definition Hash Test 通过。
129. Parameter Space Hash Test 通过。
130. Display Metadata Hash Test 通过。
131. Dataset Change Test 通过。
132. Runtime Revision Change Test 通过。
133. Warm-Up Coverage Test 通过。
134. Research Condition Isolation Test 通过。
135. PostgreSQL Testcontainers 测试通过。
136. Spring Modulith Architecture Test 通过。
137. `mvn test` / `mvn verify` 通过。

---

# 189. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Experiment domain:
- ...

ExperimentDefinition:
- ...

Baseline:
- ...

Research conditions:
- ...

StrategyParameterDescriptor:
- ...

ParameterSpace:
- EXPLICIT_VALUES
- INTEGER_RANGE
- DECIMAL_RANGE

Canonicalization:
- ...

Parameter constraints:
- ...

Candidate count guard:
- ...

Candidate generation:
- CARTESIAN_GRID_V1

Candidate identity/hash:
- ...

Candidate validation:
- ...

Candidate materialization:
- ...

Derived StrategyVersion:
- ...

Provenance:
- ...

Warm-up validation:
- ...

Definition/space hashes:
- ...

Persistence:
- ...

Public API:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to QSP-07B:
- Experiment Runner
- Baseline Run orchestration
- Candidate Backtest orchestration
- concurrency
- failure isolation
- candidate evaluation aggregation
- experiment completion

Deferred to Walk-Forward:
- train/validation/forward segmentation
- out-of-sample validation

Deferred to AI/Evolution:
- AI hypothesis generation
- adaptive candidate proposal
- strategy mutation

TODO:
- ...

Blockers:
- ...
```

---

# 190. Final Constraint

QSP V1 Experiment 必须保持：

```text
one frozen Baseline
+ one frozen Research Condition Set
+ one frozen Parameter Space
=
one deterministic Candidate Set
```

Parameter Search 只能修改：

```text
explicitly declared tunable Strategy parameters
```

不能把：

```text
Dataset
Fee
Slippage
Initial Capital
Execution Model
Runtime Revision
```

偷偷当成 Candidate 差异。

Candidate 生成必须：

```text
canonical
bounded
deterministic
auditable
idempotent
```

Candidate 执行前必须物化为正式：

```text
immutable StrategyVersion(CANDIDATE)
```

并继续使用 QSP 已建立的正式链路：

```text
StrategyVersion
→ BacktestRun
→ ResultFingerprint
→ MetricSnapshot
→ EvaluationResult
```

Experiment 不能建立第二套 Strategy Runtime、第二套 Backtest 或第二套 Metrics。

最终：

```text
same ExperimentDefinition
+ same CandidateGenerationVersion
+ same CandidateMaterializerVersion
=
same ParameterSpaceHash
+ same Candidate Set
+ same CandidateDefinitionHashes
```

只有满足这一点，后续 Candidate Backtest 编排、Walk-Forward 和 Strategy Evolution 才有可信的研究输入。
