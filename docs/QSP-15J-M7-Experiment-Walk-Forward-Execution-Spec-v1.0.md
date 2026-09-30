# QSP-15J M7 Experiment / Walk-Forward Execution Spec v1.0

> **Project**: Quant Strategy Platform（QSP / 量化策略平台）  
> **Document Type**: Codex Executable Milestone Specification  
> **Version**: v1.0  
> **Milestone**: `M7 — Experiment / Walk-Forward`  
> **Repository**: `qsp/`  
> **Backend**: `unx/`  
> **Primary Modules**: `experiment`, `backtest`, `strategy`, `research`  
> **Java Root Package**: `com.qsp`  
> **Primary Goal**: 在 M6 已建立的 deterministic Backtest 基础上，实现受控 Parameter Experiment、Candidate materialization/evaluation、Walk-Forward TRAIN / VALIDATION / FORWARD、确定性 Candidate selection、跨 Window OOS 聚合与 Robustness Evaluation，为 M8 Shadow Evaluation 提供不可变、可复现、不会泄漏未来数据的研究证据  
> **Primary Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-01-后端架构与Spring-Modulith-v1.0.md`
> - `QSP-04B-Indicator可插拔计算框架-v1.0.md`
> - `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06B-Backtest-Execution-Simulator-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`
> - `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md`
> - `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md`
> - `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`
> - `QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md`
> - `QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md`
> - `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md`
> - `QSP-12H-Scheduler-Job与Background-Worker-Governance-v1.0.md`
> - `QSP-12K-Testing-Strategy与Quality-Gates-v1.0.md`
> - `QSP-14G-Research-Workbench与Experiment-Validation-Console-v1.0.md`
> - `QSP-15A-Implementation-Sequence与Milestone-Dependency-Plan-v1.0.md`
> - `QSP-15B-Codex-Task-Batching与Implementation-Execution-Protocol-v1.0.md`
> - `QSP-15I-M6-Historical-Replay与Backtest-Execution-Spec-v1.0.md`
> **Entry Condition**: M6 已 `ACCEPTED`；HistoricalDatasetRevision、BacktestRun、ResultFingerprint、MetricSnapshot、Evaluator 均可稳定工作  
> **Important**: M7 是研究编排层，不实现另一套 Strategy Runtime、Backtest Engine、PnL、Execution Simulator，也不做 Shadow/Live/Promotion。  
> **Hard Boundary**: `Experiment COMPLETED`、`Evaluator PASS`、`WalkForward Robustness PASS` 都不是 Promotion Approval，也不能改变 Champion 或 Live 状态。

---

# 1. Objective

M7 要把单次 Backtest 升级为两层研究能力：

第一层：

```text
Frozen Baseline
+ Frozen Research Conditions
+ Typed Parameter Space
→ Deterministic Candidate Set
→ Candidate Strategy Versions
→ Candidate Backtests
→ Metrics / Evaluations
→ Immutable Experiment Result
```

第二层：

```text
Frozen Candidate Universe
+ Frozen Dataset Revision
+ Frozen Window Plan
+ Frozen Selection Policy
→ Window 1 TRAIN
→ Window 1 VALIDATION
→ freeze SelectionRecord
→ Window 1 FORWARD
→ Window 2
→ ...
→ OOS Aggregate
→ Robustness Evaluation
```

M7 必须证明：

```text
parameter search 是受控变量研究
而不是任意 JSON 批量改配置
```

以及：

```text
FORWARD 数据永远不能影响
该 Window 在 FORWARD 前形成的选择
```

最终研究链：

```text
HistoricalDatasetRevision
→ Experiment
→ Candidate Set
→ Backtest Evidence
→ WalkForward Window Plan
→ TRAIN / VALIDATION
→ frozen SelectionRecord
→ FORWARD OOS
→ Aggregate OOS Evidence
→ Robustness Evaluation
```

---

# 2. Fundamental Separations

必须永久成立：

```text
Experiment
≠ BacktestRun

Experiment
≠ StrategyVersion

ParameterSpace
≠ arbitrary JSON patch

Parameter
≠ Research Condition

Candidate
≠ Champion

Candidate materialized
≠ automatically executable in production

Evaluator PASS
≠ Winner

Highest Return
≠ Winner

Candidate Result
≠ Promotion Evidence by itself

Experiment COMPLETED
≠ Good Strategy Found

Parallel Completion Order
≠ Candidate Order

WalkForwardDefinition
≠ WindowPlan

WindowPlan
≠ WindowExecution

TRAIN
≠ VALIDATION

VALIDATION
≠ FORWARD

TRAIN PASS
≠ Selected

VALIDATION PASS
≠ Selected Automatically

Selected
≠ Globally Best

Selected
≠ Champion

FORWARD PASS
≠ Promotion

FORWARD Result
≠ Selection Input

Later Window
≠ Earlier Window Selection Input

Window Ending Portfolio
≠ Next Window Initial Portfolio

No Selection
≠ Error

No Selection
≠ Baseline Fallback

No Selection
= CASH policy in V1 OOS track

OOS Synthetic Equity Index
≠ Portfolio

Baseline OOS Track
≠ Selected Policy Track

Robustness PASS
≠ Promotion Gate PASS

PRE_REGISTERED
≠ POST_HOC

Parameter Stability
≠ Strategy Quality

Comparison Delta
≠ Winner Judgment

Result Hash
≠ Operational Completion Order
```

---

# 3. M7 Scope

实现：

```text
Experiment
ExperimentDefinition
Experiment lifecycle
ResearchConditionFingerprint

StrategyParameterDescriptor consumption
Typed ParameterSpace
ParameterDimension
ParameterConstraint
CARTESIAN_GRID generation
Candidate canonical assignment
Candidate definition hash
Candidate pruning
Candidate deduplication
candidate-count guard

Candidate StrategyVersion materialization
Candidate provenance
Baseline-equivalent reuse

ExperimentRunPlan
Baseline Backtest
Candidate Backtests
bounded parallel execution
Candidate Metrics
Candidate Evaluations
Baseline comparisons
CandidateResult
ExperimentResultSummary
ExperimentResultHash
Experiment cancellation / recovery

WalkForwardStudy
WalkForwardDefinition
Frozen CandidateUniverse
WalkForwardWindowPlanDefinition
ROLLING
ANCHORED
Window generation
WindowPlanHash
phase range isolation
warm-up capacity preflight

WalkForwardExecutionPlan
sequential Window execution
TRAIN Experiment
TrainAdmissionSet
VALIDATION batch
SelectionDefinition
pure deterministic Candidate selector
SelectionRecord freeze
FORWARD baseline
FORWARD selected candidate
WindowResult
WalkForward ExecutionResultHash

OOS observations
CASH no-selection policy
POLICY track
BASELINE track
normalized stitched OOS equity index
compounded return
cross-window drawdown
selection coverage
selected-window stats
baseline-relative metrics
validation-to-forward generalization metrics
selection stability
parameter stability
OOS AggregateSnapshot
RobustnessEvaluatorDefinition
PRE_REGISTERED / POST_HOC
PASS / FAIL / INDETERMINATE

persistence
public APIs
events/SSE projections
observability
tests
```

---

# 4. Non-Goals

M7 不实现：

```text
Shadow execution
real-time candidate evaluation
Champion Promotion
automatic Champion replacement
Live trading
AI-generated parameter search
AI mutation
adaptive candidate mutation during same WalkForwardStudy
Bayesian optimization
genetic optimization
random search
multi-generation evolution
Pareto optimizer
universal ranking score
universal robustness score
mandatory Sharpe / Sortino
statistical significance tests
Monte Carlo
bootstrap confidence interval
multi-symbol synchronized Walk-Forward
distributed compute grid
Kafka
microservices
```

---

# 5. Module Ownership

M7 主要属于现有：

```text
experiment
```

Walk-Forward 同样作为：

```text
experiment module capability
```

不要创建：

```text
walkforward microservice
walkforward top-level Spring Modulith module
```

---

# 6. Module Boundaries

`experiment` 可依赖：

```text
strategy.api
backtest.api
research.api where needed
```

禁止：

```text
experiment → strategy.internal
experiment → backtest.internal
experiment → portfolio.internal
experiment → trading.internal
```

---

# 7. Reuse Rule

M7 必须复用 M6：

```text
Backtest Public API
Metric Public API
Evaluator Public API
```

绝不实现：

```text
ExperimentBacktestRunner
ExperimentPnLCalculator
WalkForwardBacktestEngine
WalkForwardMetricCalculator
```

---

# 8. Strategy Lifecycle Compatibility

07A 的“Candidate materialization”是研究语义。

实际实现必须服从更新后的正式 StrategyVersion 生命周期：

```text
clone Baseline
→ DRAFT
→ apply typed assignments
→ validate
→ freeze
→ CANDIDATE
```

正式 Backtest只能使用：

```text
immutable/frozen Candidate version
```

禁止：

```text
Experiment directly INSERT StrategyVersion status=CANDIDATE
```

绕过 Strategy public lifecycle。

---

# 9. M7 Work Units

```text
M7-W01 Typed Parameter Registry / ParameterSpace
M7-W02 Deterministic Candidate Generation / Materialization
M7-W03 Experiment Definition / Plan / Baseline
M7-W04 Candidate Runner / Metrics / Evaluation / Finalization
M7-W05 WalkForward Definition / CandidateUniverse / WindowPlan
M7-W06 TRAIN / Train Admission
M7-W07 VALIDATION / Deterministic Selection
M7-W08 FORWARD / Window Finalization / Study Result Hash
M7-W09 OOS Aggregation / Equity Stitching / Stability
M7-W10 Robustness Evaluator / Provenance
M7-W11 Recovery / Concurrency / Determinism / APIs
M7-EXIT-B01 Milestone Exit Review
```

---

# 10. Recommended Batch Plan

```text
M7-W01-B01 StrategyParameterDescriptor Public API
M7-W01-B02 ParameterSpace Domain / Validation / Hash

M7-W02-B01 Grid Expansion / Constraint Pruning
M7-W02-B02 Candidate Identity / Deduplication
M7-W02-B03 Strategy Candidate Materialization

M7-W03-B01 ExperimentDefinition / Freeze / Hash
M7-W03-B02 ExperimentRunPlan / ResearchConditionFingerprint
M7-W03-B03 Baseline Execution

M7-W04-B01 Candidate Execution Scheduler
M7-W04-B02 Metrics / Evaluator / BaselineComparison
M7-W04-B03 Experiment Finalization / ResultHash / Recovery

M7-W05-B01 WalkForwardDefinition / CandidateUniverse
M7-W05-B02 WindowPlan ROLLING / ANCHORED
M7-W05-B03 Warm-Up / Dataset / Hash Preflight

M7-W06-B01 TRAIN Experiment Integration
M7-W06-B02 TrainAdmissionSet

M7-W07-B01 Validation Batch
M7-W07-B02 Pure Candidate Selector
M7-W07-B03 SelectionRecord Freeze

M7-W08-B01 FORWARD Execution
M7-W08-B02 WindowResult / Sequential Windows
M7-W08-B03 Study ExecutionResultHash

M7-W09-B01 OOS Window Observations
M7-W09-B02 POLICY / BASELINE Equity Stitching
M7-W09-B03 Aggregate Metrics / Stability

M7-W10-B01 Robustness Definition
M7-W10-B02 Evaluation / Provenance / Hash

M7-W11-B01 Crash Recovery / Duplicate Events
M7-W11-B02 Parallelism Determinism / Isolation
M7-W11-B03 Query / SSE / Observability

M7-EXIT-B01
```

---

# 11. Risk Classification

```text
W01 = R3
W02 = R3
W03 = R3
W04 = R3
W05 = R3
W06 = R3
W07 = R3
W08 = R3
W09 = R3
W10 = R3
W11 = R3
EXIT = R2
```

原因：

```text
研究编排错误会系统性制造
“看起来很好但实际上泄漏未来数据”
的候选结果
```

这会直接污染后续 Shadow / Promotion。

---

# 12. M7-W01 — Strategy Parameter Registry

## Goal

只允许 Strategy Domain 正式声明的 tunable 参数进入 Experiment。

---

# 13. StrategyParameterDescriptor

至少：

```text
parameterKey
valueType
targetType
tunable
minValue nullable
maxValue nullable
allowedValues nullable
description
schemaVersion
```

---

# 14. Parameter Target Types

至少：

```text
INDICATOR_PARAMETER
SIGNAL_COMPONENT_WEIGHT
SIGNAL_THRESHOLD
EXIT_PARAMETER
STRATEGY_PARAMETER
```

---

# 15. Tunable Default

默认：

```text
tunable=false
```

只有显式允许的参数可搜索。

---

# 16. Protected Fields

Experiment 永远不能修改：

```text
strategyId
strategyVersionId
versionStatus
createdBy
runtimeCodeRevision
dataset
executionMode
initialCapital
feeRate
slippageRate
exchangeRules
LiveTradingControl
RiskPolicy
credentials
secrets
```

这些属于：

```text
identity / research conditions / production governance
```

---

# 17. Value Types

V1：

```text
INTEGER
DECIMAL
BOOLEAN
ENUM
```

---

# 18. No Arbitrary String Search

自由文本不进入通用ParameterSpace。

类别使用：

```text
ENUM
```

---

# 19. ParameterSpace

至少：

```text
dimensions
constraints
generationPolicy
parameterSpaceHash
schemaVersion
```

---

# 20. Generation Policy

V1固定：

```text
CARTESIAN_GRID
```

---

# 21. No Random Search

---

# 22. ParameterDimension

至少：

```text
parameterKey
valueType
valueSource
values/range
order
```

---

# 23. ValueSource

V1：

```text
EXPLICIT_VALUES
INTEGER_RANGE
DECIMAL_RANGE
```

---

# 24. Explicit Values

必须：

```text
non-empty
typed
canonical
deduplicated
stable sorted or explicit stable order
```

---

# 25. Integer Range

至少：

```text
start
end
step
```

校验：

```text
step > 0
start <= end
```

---

# 26. Decimal Range

必须 BigDecimal。

不得：

```text
double loop
```

---

# 27. Decimal Expansion

必须防：

```text
0.1 + 0.1 binary drift
```

---

# 28. ParameterKey

必须由 Strategy public registry解析。

禁止：

```text
arbitrary JSONPath
reflection field name
SpEL
JSON Patch pointer
```

---

# 29. Constraints

V1只实现明确 typed constraints。

例如：

```text
LESS_THAN(keyA, keyB)
LESS_THAN_OR_EQUAL
GREATER_THAN
ENUM_COMPATIBILITY
```

如07A已定义正式constraint vocabulary，优先使用其canonical类型。

不要实现：

```text
script expression
```

---

# 30. Example Constraint

```text
ema.fast.period < ema.slow.period
```

必须 typed。

---

# 31. ParameterSpace Hash

对：

```text
ordered dimensions
typed values/ranges
constraints
generationPolicy
schemaVersion
```

canonical SHA-256。

---

# 32. Hash Excludes

```text
createdAt
UUID
UI order if not semantically meaningful
```

---

# 33. Candidate Count Guard

展开前必须估算：

```text
rawCandidateCount
```

---

# 34. maxCandidateCount

冻结在ExperimentDefinition。

超过：

```text
validation fails
```

不能：

```text
generate first N silently
```

---

# 35. Warm-Up Impact

Candidate改变indicator period时：

```text
required warm-up
```

可能改变。

候选集生成后，Experiment READY前验证：

```text
maximum required warm-up
```

Dataset覆盖。

---

# 36. M7-W02 — Candidate Generation

正式：

```text
ParameterSpace
→ deterministic Cartesian product
→ typed assignments
→ constraint pruning
→ canonical assignment
→ candidateDefinitionHash
→ deduplicate
```

---

# 37. Stable Candidate Order

必须通过：

```text
candidateDefinitionHash ASC
```

或07A正式candidateKey ordering。

不能依赖：

```text
HashMap iteration
thread completion order
database UUID
```

---

# 38. Candidate Record

至少：

```text
experimentCandidateId
experimentId
candidateOrdinal
candidateKey
assignments
candidateDefinitionHash
generationStatus
validationStatus
baselineEquivalent
derivedStrategyVersionId nullable
validationReasonCodes
createdAt
```

---

# 39. Generation Status

至少：

```text
GENERATED
PRUNED
MATERIALIZED
```

如07A已有canonical值，服从原规格。

---

# 40. Validation Status

至少：

```text
VALID
INVALID
NOT_VALIDATED
```

---

# 41. Persist Pruned Candidate

V1保留轻量记录。

原因：

```text
search-space audit
count explanation
reproducibility
```

---

# 42. Counts

必须提供：

```text
rawCandidateCount
prunedCandidateCount
validCandidateCount
materializedCandidateCount
baselineEquivalentCount
```

---

# 43. Candidate Identity

候选identity由：

```text
baseline definition
+ typed parameter assignment
+ materializer version
```

决定。

---

# 44. Candidate Must Not Depend On Result

不能由：

```text
Backtest return
Evaluator status
WalkForward window
Forward result
```

决定candidate identity。

---

# 45. Baseline Assignment

从Baseline version解析：

```text
BaselineParameterAssignment
```

---

# 46. Baseline-Equivalent Candidate

如果所有assignment与Baseline一致：

```text
baselineEquivalent=true
```

---

# 47. No Duplicate Strategy Version

Baseline-equivalent：

优先：

```text
reference baseline StrategyVersion
```

不创建相同内容的新Version。

---

# 48. Candidate Materialization

正式实现流程：

```text
load immutable Baseline
→ Strategy API clone to DRAFT
→ apply typed assignments via Strategy API
→ Strategy full validation
→ resolve IndicatorRequirements
→ resolve SignalDefinition
→ resolve ExitDefinition
→ resolve ConfigSnapshot
→ freeze
→ CANDIDATE
→ link provenance
```

---

# 49. Materialization Failure

```text
Candidate validationStatus=INVALID
derivedStrategyVersionId=null
```

---

# 50. Experiment Does Not Validate Strategy Internals

禁止在Experiment复制：

```text
EMA period validation
signal threshold validation
exit config validation
```

全部委托：

```text
strategy.api
```

---

# 51. Candidate Provenance

至少：

```text
experimentId
experimentCandidateId
candidateKey
candidateDefinitionHash
baselineStrategyVersionId
parameterSpaceHash
materializerVersion
```

---

# 52. Candidate Version Production Boundary

研究生成的Candidate：

```text
does not become Champion
does not become Live
```

后续仍需：

```text
WalkForward
→ Shadow
→ Promotion Gate
→ Human Approval
```

---

# 53. M7-W03 — ExperimentDefinition

至少：

```text
experimentDefinitionId
experimentType
baselineStrategyVersionId
baselineConfigSnapshotId
datasetRevisionId
datasetDataHash
symbol
interval
evaluationStartTime
evaluationEndTime
initialPortfolioDefinition
executionModelSnapshotId
symbolTradingRulesRevision
metricDefinitionVersion
evaluatorDefinitionId nullable
runtimeCodeRevision
parameterSpace
candidateGenerationVersion
maxCandidateCount
definitionHash
schemaVersion
createdAt
```

---

# 54. Experiment Type

V1：

```text
STRATEGY_PARAMETER_SEARCH
```

---

# 55. Variables vs Conditions

只变：

```text
Strategy tunable parameters
```

固定：

```text
DatasetRevision
range
initial capital
ExecutionModel
fee
slippage
rules
metric definition
evaluator definition
runtime revision
```

---

# 56. Baseline

必须是：

```text
immutable/frozen StrategyVersion
```

DRAFT不能formal Experiment。

---

# 57. Baseline Config

必须属于Baseline version。

---

# 58. Definition Lifecycle

Experiment：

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

# 59. Freeze

进入READY：

```text
ExperimentDefinition immutable
Candidate set frozen
```

---

# 60. Modification After READY

必须：

```text
clone → new Experiment
```

---

# 61. DefinitionHash

覆盖：

```text
baseline
dataset
range
initial portfolio
execution model
rules
metric/evaluator
runtime revision
parameterSpaceHash
candidate generation version
maxCandidateCount
schemaVersion
```

---

# 62. ResearchConditionFingerprint

独立计算所有Candidate共同研究条件：

```text
datasetRevision/dataHash
range
initialPortfolio
executionModelHash
rulesRevision
metricVersion
evaluatorDefinitionHash
runtimeRevision
```

---

# 63. Candidate Backtest Invariant

除了：

```text
StrategyVersion
ConfigSnapshot
```

Candidate Backtest研究条件必须与Baseline完全一致。

---

# 64. Research Condition Mismatch

属于：

```text
Experiment invariant failure
```

不能只标某Candidate普通FAIL。

---

# 65. ExperimentRunPlan

启动时生成immutable：

```text
experimentId
experimentDefinitionHash
runnerVersion
baselineWorkIdentity
orderedCandidateWorkItems
planHash
createdAt
```

---

# 66. Runner Version

V1：

```text
EXPERIMENT_RUNNER_V1
```

---

# 67. PlanHash

至少：

```text
experimentDefinitionHash
runnerVersion
baseline work identity
ordered candidate identities
candidateDefinitionHashes
strategyVersionIds
```

---

# 68. Plan Hash Excludes

```text
createdAt
UUID
worker
parallelism
completion order
```

---

# 69. Start Preconditions

只：

```text
READY
```

可Start。

重新验证：

```text
definitionHash
plan
baseline immutable
all runnable candidates immutable
Dataset READY
execution model
evaluator if configured
runtime revision
```

---

# 70. Runnable Candidate

必须：

```text
generation=MATERIALIZED
validation=VALID
derivedStrategyVersionId present
```

---

# 71. Non-Runnable Candidate

```text
PRUNED
INVALID
unmaterialized
```

不创建BacktestRun。

但保留审计。

---

# 72. Experiment Execution Phases

V1：

```text
Phase 1 Baseline
Phase 2 Candidates
Phase 3 Finalization
```

---

# 73. Baseline First

必须先：

```text
Backtest COMPLETED
MetricSnapshot
optional EvaluationResult
BaselineResult
```

然后Candidate phase。

---

# 74. Baseline Evaluation

如果Evaluator返回：

```text
PASS / FAIL / INDETERMINATE
```

都不阻止Candidate phase。

---

# 75. Baseline Fatal

以下 Experiment FAILED：

```text
Baseline Backtest FAILED
Baseline unexpectedly CANCELLED
Baseline Metric calculation failed
Baseline result inconsistent
ResultFingerprint missing
ResearchCondition invariant broken
```

---

# 76. Baseline Result

immutable：

```text
backtestRunId
resultFingerprint
metricSnapshotId
metricHash
evaluationResultId nullable
evaluationStatus nullable
evaluationHash nullable
baselineResultHash
```

---

# 77. Baseline Result Hash

canonical hash。

---

# 78. Candidate Scheduler

Candidate可 bounded parallel。

---

# 79. Parallelism

配置：

```text
maxParallelCandidateRuns
```

不能无限tasks。

---

# 80. Research Queue

进入：

```text
RESEARCH
```

queue / execution class。

不得抢占未来：

```text
LIVE_CRITICAL
```

资源。

---

# 81. Parallelism Is Operational

```text
parallelism 1
parallelism 8
```

必须得到相同研究结果hash。

---

# 82. Candidate Work Order

规划：

```text
candidateOrdinal ASC
```

执行完成可乱序。

结果汇总仍按ordinal。

---

# 83. Candidate Execution

每Candidate：

```text
create BacktestRun
→ COMPLETED
→ Metrics
→ Evaluator optional
→ baseline comparison
→ immutable CandidateResult
```

---

# 84. Candidate-Level Failure

例如：

```text
Backtest FAILED
Metric calculation FAILED
Evaluation system error
```

Candidate：

```text
FAILED
```

Experiment可以继续其他Candidate。

---

# 85. Candidate Evaluator FAIL

不是execution failure。

它是正式研究结果：

```text
evaluationStatus=FAIL
```

---

# 86. Candidate Evaluator INDETERMINATE

同样不是system failure。

---

# 87. Baseline Comparison

只在06D compatibility：

```text
COMPATIBLE
```

时正式计算严格delta。

---

# 88. Candidate Experiment Normally Compatible

若：

```text
INCOMPATIBLE
```

说明研究条件被破坏。

Candidate execution应失败，并触发invariant诊断。

---

# 89. BaselineComparison

至少：

```text
compatibility
netPnLDelta
returnDelta
maxDrawdownRateDelta
tradeCountDelta
profitFactorDelta nullable
maximumCapitalUtilizationDelta
longestNoCapitalDurationDelta
metricDefinitionVersion
```

---

# 90. Delta Is Fact

```text
candidate - baseline
```

不自动产生：

```text
better
winner
best
```

---

# 91. Null Delta

任一metric null：

```text
delta=null
```

---

# 92. No Ranking

默认Candidate query：

```text
candidateOrdinal ASC
```

而不是Return DESC。

可以显式UI排序浏览，但不生成研究“winner”。

---

# 93. CandidateResult Hash

至少覆盖：

```text
candidateDefinitionHash
strategyVersionId
Backtest resultFingerprint
metricHash
evaluationHash nullable
baselineComparison canonical facts
terminal status
```

---

# 94. Experiment Completion

所有runnable Candidate terminal：

```text
build summary
→ ExperimentResultHash
→ persist atomically
→ COMPLETED
```

---

# 95. All Evaluator FAIL

Experiment仍：

```text
COMPLETED
```

---

# 96. All INDETERMINATE

仍：

```text
COMPLETED
```

---

# 97. All Candidate System Failed

Baseline成功且每Candidate terminal可审计：

V1仍允许：

```text
COMPLETED
evaluatedCandidateCount=0
failedCandidateCount=N
```

---

# 98. Experiment FAILED

保留给：

```text
experiment-level invariant
baseline fatal
plan corruption
definition mismatch
unrecoverable orchestration corruption
```

---

# 99. ExperimentResultSummary

至少：

```text
experimentId
experimentDefinitionHash
planHash
baselineResultHash
totalCandidateCount
runnableCandidateCount
prunedCandidateCount
invalidCandidateCount
evaluatedCandidateCount
reusedBaselineCount
failedCandidateCount
cancelledCandidateCount
evaluatorPassCount
evaluatorFailCount
evaluatorIndeterminateCount
experimentResultHash
finalizedAt
```

---

# 100. ExperimentResultHash

对：

```text
definitionHash
planHash
baselineResultHash
ordered Candidate terminal descriptors
```

SHA-256。

---

# 101. Exclude Operational Facts

不包含：

```text
completion order
wall-clock duration
parallelism
worker identity
```

---

# 102. Experiment Cancellation

```text
stop scheduling new
request cancellation active Backtests
preserve completed results
wait active terminal
mark unstarted CANCELLED
finalize Experiment CANCELLED
```

---

# 103. No Resume Cancelled Experiment

继续研究：

```text
clone/new Experiment
```

---

# 104. Experiment Crash Recovery

启动后重启：

```text
reload RUNNING experiment
reconcile work items with Backtest authoritative state
resume orchestration
```

不能：

```text
recreate completed Backtest
```

---

# 105. Duplicate Backtest Completion Event

幂等。

---

# 106. M7-W05 — WalkForwardStudy

至少：

```text
walkForwardStudyId
name
description
definitionId
status
createdBy
createdAt
updatedAt
rowVersion
```

状态：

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

# 107. WalkForwardDefinition

至少：

```text
definitionId
walkForwardStudyId
datasetRevisionId
datasetDataHash
symbol
interval
candidateUniverse
researchConditionTemplate
windowPlanDefinition
selectionDefinition
robustnessEvaluatorDefinitionId nullable
runtimeCodeRevision
definitionHash
schemaVersion
createdAt
```

---

# 108. CandidateUniverse

必须在READY前冻结：

```text
baselineStrategyVersionId
baselineConfigSnapshotId
parameterSpace
parameterSpaceHash
candidateMaterializerVersion
candidateDefinitions
candidateUniverseHash
schemaVersion
```

---

# 109. Reuse Experiment Semantics

CandidateUniverse必须复用M7前半：

```text
typed ParameterSpace
candidate canonicalization
constraints
materialization
hashing
```

不得重新实现一套。

---

# 110. Time-Independent Candidate Identity

同Candidate跨Window保持相同研究身份。

不得把：

```text
windowOrdinal
trainReturn
validationReturn
forwardReturn
```

写入candidateDefinitionHash。

---

# 111. Universe Freeze

FORWARD差也不能：

```text
remove candidate
add new parameter
change search range
```

同Study中禁止adaptive mutation。

---

# 112. New Research Idea

需要：

```text
new WalkForwardStudy
```

---

# 113. WindowPlanDefinition

至少：

```text
mode
trainBars
validationBars
forwardBars
stepBars
requestedFirstTrainStartTime nullable
requestedLastForwardEndTime nullable
maxWindowCount nullable
minimumWindowCount
warmupPolicy
plannerVersion
schemaVersion
```

---

# 114. Modes

V1：

```text
ROLLING
ANCHORED
```

---

# 115. Required Bars

```text
trainBars > 0
validationBars > 0
forwardBars > 0
stepBars > 0
```

---

# 116. V1 Step Rule

```text
stepBars = forwardBars
```

---

# 117. Why

这样FORWARD：

```text
non-overlapping
chronologically adjacent where dataset permits
```

---

# 118. No Partial Final Window

最后不足完整forwardBars：

```text
do not generate window
```

---

# 119. ROLLING

```text
train length fixed
train start moves by stepBars
validation follows train
forward follows validation
```

---

# 120. ANCHORED

```text
train start fixed
train end expands
validation follows
forward follows
```

---

# 121. Window Identity

至少：

```text
walkForwardWindowId
walkForwardStudyId
windowKey
windowOrdinal
mode
trainRange
validationRange
forwardRange
requiredWarmupCapacity
windowDefinitionHash
immutable
```

---

# 122. Window Key

V1：

```text
W000001
W000002
...
```

---

# 123. WindowDefinitionHash

覆盖：

```text
study definition hash
windowOrdinal
mode
train range
validation range
forward range
plannerVersion
```

---

# 124. WindowPlan

至少：

```text
windowPlanId
walkForwardStudyId
definitionHash
plannerVersion
datasetRevisionId
datasetDataHash
candidateUniverseHash
maxRequiredWarmupBars
windowCount
ordered windows
windowPlanHash
createdAt
```

---

# 125. Planner Version

V1：

```text
WALK_FORWARD_WINDOW_PLANNER_V1
```

---

# 126. WindowPlanHash

覆盖：

```text
definitionHash
plannerVersion
dataset identity/hash
candidateUniverseHash
max warmup
ordered windowDefinitionHashes
```

---

# 127. Deterministic Plan

同输入：

```text
same windows
same boundaries
same hashes
```

---

# 128. Phase Warm-Up

TRAIN / VALIDATION / FORWARD 各自Backtest可读取：

```text
phase evaluation start之前
```

的历史Kline作为warm-up。

---

# 129. Phase Portfolio Reset

即使warm-up读取更早历史：

每phase：

```text
Portfolio
Position
Order
Fill
capital
```

都从冻结：

```text
initialPortfolioDefinition
```

重新开始。

---

# 130. No Cross-Phase Capital Carry

严格禁止：

```text
TRAIN ending capital → VALIDATION initial capital
VALIDATION ending capital → FORWARD initial capital
```

---

# 131. No Cross-Window Capital Carry

同样禁止：

```text
Window 1 ending Portfolio → Window 2 initial Portfolio
```

---

# 132. M7-W06 — WalkForward Execution Plan

启动时生成：

```text
walkForwardStudyId
definitionHash
windowPlanHash
candidateUniverseHash
selectionDefinitionHash
runnerVersion
orderedWindowExecutionItems
executionPlanHash
createdAt
```

---

# 133. Runner Version

```text
WALK_FORWARD_RUNNER_V1
```

---

# 134. Start Preconditions

必须重新验证：

```text
Study READY
definitionHash
windowPlanHash
candidateUniverseHash
window hashes
Dataset READY/dataHash
ResearchConditionTemplate
SelectionDefinition
RuntimeRevision
all StrategyVersions immutable
all ConfigSnapshots immutable
```

---

# 135. Windows Sequential

V1硬性：

```text
Window N COMPLETED
before
Window N+1 starts
```

---

# 136. No Cross-Window Parallelism

不同Window不并行。

---

# 137. Intra-Window Parallelism

允许：

```text
TRAIN candidate Backtests
VALIDATION candidates
FORWARD baseline + selected candidate
```

bounded parallel。

---

# 138. Phase Gates

必须：

```text
TRAIN complete
→ TrainAdmissionSet frozen
→ VALIDATION complete
→ SelectionRecord frozen
→ FORWARD
```

---

# 139. TRAIN

推荐复用：

```text
Experiment
```

在window.trainRange上运行。

---

# 140. TRAIN Experiment

使用冻结：

```text
CandidateUniverse
ResearchConditions
train range
```

---

# 141. Train Admission

TRAIN结束形成：

```text
TrainAdmissionSet
```

---

# 142. Admission With Evaluator

有Evaluator时：

```text
TRAIN EvaluationStatus = PASS
→ ADMITTED
```

---

# 143. FAIL / INDETERMINATE

```text
not admitted
```

但不是system error。

---

# 144. No Evaluator

需按正式08B无Evaluator规则；若使用完整metrics admission policy，必须在SelectionDefinition/ResearchCondition中明确。

不要发明隐藏threshold。

---

# 145. TrainAdmissionSet

至少：

```text
trainAdmissionSetId
windowExecutionId
candidateUniverseHash
ordered candidate admission records
admissionPolicyHash
admissionHash
immutable
```

---

# 146. No Train Ranking

TRAIN主要用于：

```text
admission
audit
```

不用于V1 selection lexicographic排序。

---

# 147. M7-W07 — VALIDATION

只对：

```text
TRAIN admitted candidates
```

运行。

---

# 148. Validation Baseline

Baseline也运行：

```text
validationRange
```

用于comparison/reference。

---

# 149. Validation Candidate Result

至少：

```text
windowExecutionId
candidateDefinitionHash
strategyVersionId
backtestRunId
resultFingerprint
metricSnapshotId
metricHash
evaluationResultId nullable
evaluationStatus nullable
evaluationHash nullable
baselineComparison
resultHash
```

immutable。

---

# 150. Validation Failure Semantics

任一admitted candidate发生：

```text
Backtest system FAILED
metric system failure
evaluator system failure
result linkage corruption
```

V1：

```text
ValidationBatch FAILED
Window FAILED
Study FAILED
```

不从不完整候选证据继续选。

---

# 151. Evaluator FAIL ≠ System Failure

Candidate：

```text
EvaluationStatus FAIL / INDETERMINATE
```

ValidationBatch仍可COMPLETED。

---

# 152. Selection Input Boundary

Selector只能读取：

```text
Frozen CandidateUniverse
TrainAdmissionSet
TRAIN Result facts
VALIDATION Candidate Results
Frozen SelectionDefinition
```

---

# 153. Selector Forbidden Inputs

禁止：

```text
FORWARD Kline
FORWARD Backtest
FORWARD Metric
later Window
Shadow
Live
AI
wall clock
random
```

---

# 154. Selection Eligibility

V1：

```text
must be TRAIN admitted
+ complete VALIDATION result
```

有Evaluator还必须：

```text
VALIDATION PASS
```

---

# 155. Validation FAIL

不selectable。

---

# 156. Validation INDETERMINATE

不selectable。

---

# 157. SelectionDefinition

至少：

```text
selectionVersion
objectives
comparisonPolicy
nullObjectivePolicy
tieBreakPolicy
selectionDefinitionHash
```

---

# 158. Objectives

每个：

```text
metricKey
direction
ordinal
```

---

# 159. MetricKey

来自06D typed registry。

---

# 160. Direction

```text
MAXIMIZE
MINIMIZE
```

---

# 161. Objective Source

V1只使用：

```text
VALIDATION MetricSnapshot
```

---

# 162. No Weighted Score

禁止：

```text
0.5*return - 0.3*drawdown + ...
```

作为隐式综合分。

---

# 163. Comparison Policy

V1：

```text
LEXICOGRAPHIC
```

---

# 164. Lexicographic

先objective 1。

相等才objective 2。

---

# 165. Numeric Equality

BigDecimal：

```text
compareTo
```

因此：

```text
1.0 == 1.00
```

---

# 166. Null Objective

V1：

```text
EXCLUDE_CANDIDATE
```

reason：

```text
SELECTION_OBJECTIVE_UNDEFINED
```

---

# 167. Final Tie Break

所有objectives全等：

```text
candidateDefinitionHash ASC
```

---

# 168. Hash Tie Break Meaning

仅：

```text
deterministic final choice
```

绝不表示：

```text
hash较小 = 策略更好
```

---

# 169. Selector Must Be Pure

```text
same input
→ same selection
```

不得：

```text
DB query
network
AI
clock
random
mutation
```

---

# 170. Selection Status

至少：

```text
SELECTED
NO_TRAIN_ELIGIBLE_CANDIDATE
NO_VALIDATION_ELIGIBLE_CANDIDATE
NO_DEFINED_SELECTION_OBJECTIVE
```

其中最后一个应在READY前被阻止。

---

# 171. No Eligible Candidate

不是system failure。

Window可以进入：

```text
No Selection
```

然后继续FORWARD baseline，并在policy OOS上使用CASH。

---

# 172. SelectionRecord

至少：

```text
selectionRecordId
windowExecutionId
windowDefinitionHash
trainAdmissionSetId
validationBatchId nullable
selectionDefinitionHash
status
selectedCandidateDefinitionHash nullable
selectedStrategyVersionId nullable
selectedConfigSnapshotId nullable
objectiveValues
comparisonTrace
reasonCode
selectionHash
selectedAt
immutable
```

---

# 173. Freeze Before FORWARD

事务：

```text
persist SelectionRecord
→ calculate selectionHash
→ mark window SELECTION_FROZEN
→ commit
```

只有之后：

```text
create FORWARD backtests
```

---

# 174. No Retroactive Selection

FORWARD之后禁止：

```text
change selectedCandidate
change objective
change tie-break
replace SelectionRecord
```

---

# 175. FORWARD Poor Performance

不能回头选择别的Candidate。

---

# 176. M7-W08 — FORWARD

每个正常Window都运行：

```text
Baseline FORWARD Backtest
```

---

# 177. Selected Candidate

SelectionStatus=SELECTED时运行：

```text
selected Candidate FORWARD
```

---

# 178. No Selection

不运行selected candidate Backtest。

---

# 179. Forward Result Is OOS

FORWARD数据：

```text
只用于事后评价
```

---

# 180. Forward Must Not Influence

禁止影响：

```text
same-window Candidate generation
TRAIN
VALIDATION
SelectionRecord
threshold
parameter assignment
```

---

# 181. Baseline-Equivalent Selection

如果selected Candidate等于Baseline：

可复用同一个forward baseline Backtest结果，前提：

```text
exact compatible identity
```

并记录：

```text
reusedBaseline=true
```

不能重复跑造成差异。

---

# 182. WindowResult

至少：

```text
windowExecutionId
windowDefinitionHash
trainAdmissionHash
validationBatchHash
selectionHash
forwardResultHash
windowResultHash
terminalStatus
```

---

# 183. Window Completion

必须：

```text
TRAIN terminal
Validation terminal if applicable
Selection frozen
Forward terminal
hashes complete
```

---

# 184. Window Failure

system-level phase failure：

```text
Window FAILED
Study FAILED
```

V1不跳过失败Window继续后面。

---

# 185. Window Cancellation

Study cancellation传播。

---

# 186. Study Completion

所有Window顺序完成：

```text
WalkForwardExecutionSummary
WalkForwardExecutionResultHash
status=COMPLETED
```

---

# 187. ExecutionResultHash

覆盖：

```text
definitionHash
windowPlanHash
candidateUniverseHash
selectionDefinitionHash
runnerVersion
ordered windowResultHashes
```

---

# 188. Hash Excludes

```text
completion timestamps
thread count
worker IDs
parallel completion order
```

---

# 189. Same Study Determinism

不同intra-window parallelism：

```text
same SelectionRecords
same WindowResultHashes
same ExecutionResultHash
```

---

# 190. Crash Recovery

通过持久化phase state：

```text
reconcile current Window
reconcile linked Experiment/Backtest statuses
resume orchestration
```

---

# 191. Duplicate Completion Event

幂等。

---

# 192. No Duplicate FORWARD

SelectionRecord同一Window：

最多一个selected candidate Forward execution logical unit。

---

# 193. M7-W09 — OOS Aggregation Preconditions

只有：

```text
WalkForwardStudy.status=COMPLETED
```

且：

```text
ExecutionResultHash present
all WindowResults immutable
all Forward facts linked
```

才正式聚合。

---

# 194. Aggregator Is Read-Only Research Logic

禁止：

```text
rerun Backtest
change selection
materialize new Candidate
```

---

# 195. OOS Window Observation

每Window生成immutable：

```text
walkForwardStudyId
windowExecutionId
windowOrdinal
windowKey
windowDefinitionHash
forwardStartTime
forwardEndTime
selectionStatus
selectedCandidateDefinitionHash nullable
selectedStrategyVersionId nullable
policySource
selectedValidationMetricHash nullable
selectedForwardMetricHash nullable
baselineForwardMetricHash
selectedValidationReturn nullable
selectedForwardReturn nullable
baselineForwardReturn
selectedForwardEvaluationStatus nullable
baselineForwardEvaluationStatus nullable
selectedTradeCount
selectedWinningTradeCount
selectedLosingTradeCount
selectedGrossProfit
selectedGrossLoss
observationHash
```

---

# 196. OOS Tracks

必须同时：

```text
POLICY
BASELINE
```

---

# 197. POLICY

如果：

```text
SELECTED
```

使用：

```text
selected Candidate FORWARD
```

---

# 198. No Selection Policy

V1固定：

```text
CASH
```

即：

```text
return=0
equity index flat
trade count=0
```

---

# 199. Baseline Is Not Fallback

即使没有selected Candidate：

```text
POLICY=CASH
BASELINE=Baseline result
```

---

# 200. Why

不隐藏：

```text
selection coverage failure
```

---

# 201. No Capital Carry Across Windows

OOS aggregation不把实际ending portfolio串联。

---

# 202. Synthetic Equity Index

内部：

```text
base=1
```

不是Portfolio。

---

# 203. OOS EquityPoint

至少：

```text
walkForwardStudyId
track
globalSequence
windowOrdinal
windowEventSequence
asOf
equityIndex
source
sourceBacktestRunId nullable
```

---

# 204. Source

```text
SELECTED_CANDIDATE
CASH_NO_SELECTION
BASELINE
```

---

# 205. Compounded Policy Return

```text
Π(1 + r_i) - 1
```

---

# 206. Baseline Compounded Return

同理。

---

# 207. No Sum Of Returns

禁止：

```text
Σ window return
```

声称compounded return。

---

# 208. Curve/Product Invariant

```text
final Policy index - 1
=
PolicyCompoundedReturn
```

baseline同理。

---

# 209. Cross-Window Drawdown

基于stitched equity index全序列。

不能只取：

```text
max(each window own drawdown)
```

---

# 210. Selection Coverage

```text
selectedWindowCount / totalCompletedWindowCount
```

---

# 211. Coverage Fields

必须：

```text
totalWindowCount
selectedWindowCount
noSelectionWindowCount
selectionCoverageRate
```

---

# 212. Zero Selection

如果selected=0：

```text
PolicyCompoundedReturn=0
PolicyMaxDrawdownRate=0
SelectionCoverageRate=0
```

但：

```text
selected-only metrics = null / NOT_APPLICABLE
```

---

# 213. Selected-Window Series

No Selection Window不填0进selected-only return series。

---

# 214. Positive Selected Rate

```text
count(selectedForwardReturn > 0) / selectedWindowCount
```

---

# 215. Negative Selected Rate

同理。

---

# 216. Mean Selected Return

arithmetic mean。

---

# 217. Median

BigDecimal canonical median。

---

# 218. Baseline Relative

至少：

```text
policyCompoundedReturn - baselineCompoundedReturn
```

及适用：

```text
selected forward return vs baseline same-window return
```

---

# 219. Outperformance Rate

只按定义明确的selected windows计算。

No Selection不伪装为outperform/underperform。

---

# 220. Generalization Gap

例如：

```text
selectedForwardReturn - selectedValidationReturn
```

按Window计算后聚合。

---

# 221. Train Metrics Not Forward Truth

不要把TRAIN performance混进OOS policy return。

---

# 222. Selection Stability

可记录：

```text
same candidate selected consecutive windows rate
candidate selection frequency
candidate changes
```

必须是描述事实。

---

# 223. Parameter Stability

基于selected candidate typed parameter distance。

---

# 224. Parameter Distance

必须由：

```text
typed ParameterDescriptor
```

定义。

不能把：

```text
ENUM
BOOLEAN
DECIMAL
```

全部当普通数值欧氏距离。

---

# 225. Parameter Stability Index

如08C已有canonical公式，严格复用。

如果实现时原规格未固定某维度normalize细节：

必须在：

```text
WALK_FORWARD_OOS_METRICS_V1
```

中显式版本化，不得临时猜测。

---

# 226. High Stability ≠ Good Strategy

只是一项研究事实。

---

# 227. Aggregate Snapshot

至少：

```text
aggregateSnapshotId
walkForwardStudyId
executionResultHash
aggregationVersion
metricDefinitionVersion
orderedObservationHashes
policyEquityHash
baselineEquityHash
metrics
metricHash
aggregateHash
createdAt
immutable
```

---

# 228. Aggregation Version

V1：

```text
WALK_FORWARD_OOS_AGGREGATION_V1
```

---

# 229. Metrics Version

V1：

```text
WALK_FORWARD_OOS_METRICS_V1
```

---

# 230. Aggregate Metrics

至少：

```text
totalWindowCount
selectedWindowCount
noSelectionWindowCount
selectionCoverageRate

policyCompoundedReturn
policyMaxDrawdownRate
baselineCompoundedReturn
baselineMaxDrawdownRate
returnDeltaVsBaseline

positiveSelectedWindowRate
negativeSelectedWindowRate
meanSelectedWindowReturn
medianSelectedWindowReturn
returnOutperformanceRate

meanForwardMinusValidationReturn

selectedTradeCount
selectedWinningTradeCount
selectedLosingTradeCount
selectedGrossProfit
selectedGrossLoss

selectionStability metrics
parameterStabilityIndex
```

---

# 231. Null Semantics

全部explicit。

禁止：

```text
null → 0
```

除V1 CASH policy明确规定的window return=0。

---

# 232. Aggregate Hash

覆盖：

```text
ExecutionResultHash
aggregationVersion
ordered observations
policy/base curve canonical facts
metrics version
metricHash
```

---

# 233. M7-W10 — RobustnessEvaluatorDefinition

至少：

```text
evaluatorDefinitionId
name
version
constraints
objectives
definitionHash
createdAt
immutable
```

---

# 234. WalkForwardMetricKey

typed。

---

# 235. Constraint

```text
metricKey
operator
expectedValue
ordinal
```

---

# 236. Operators

```text
GT
GTE
LT
LTE
EQ
```

---

# 237. No Script DSL

---

# 238. Objectives

可记录：

```text
MAXIMIZE POLICY_COMPOUNDED_RETURN
MINIMIZE POLICY_MAX_DRAWDOWN_RATE
MAXIMIZE SELECTION_COVERAGE_RATE
```

但不自动跨Study排名。

---

# 239. No Default Threshold

文档/代码不得把示例：

```text
coverage >= 0.8
drawdown <= 0.15
```

变默认“正确标准”。

---

# 240. Robustness Status

```text
PASS
FAIL
INDETERMINATE
```

---

# 241. INDETERMINATE

必要metric：

```text
null
NOT_APPLICABLE
NOT_CONFIGURED
UNDEFINED
```

时使用。

---

# 242. Provenance

每次evaluation必须：

```text
PRE_REGISTERED
POST_HOC
```

---

# 243. PRE_REGISTERED

Evaluator在Study开始RUNNING前已：

```text
immutable
linked
```

---

# 244. POST_HOC

Study完成后才定义/绑定：

```text
POST_HOC
```

---

# 245. No Provenance Forgery

POST_HOC绝不能显示为PRE_REGISTERED。

---

# 246. Evaluator Does Not Alter ExecutionResultHash

因为它不影响：

```text
TRAIN
VALIDATION
Selection
FORWARD
```

---

# 247. Robustness Result

至少：

```text
evaluationResultId
walkForwardStudyId
aggregateSnapshotId
aggregateHash
evaluatorDefinitionId
evaluatorDefinitionHash
provenance
status
constraintResults
objectiveValues
evaluationHash
evaluatedAt
immutable
```

---

# 248. Evaluation Hash

覆盖：

```text
aggregateHash
definitionHash
provenance
constraint results
objective values
status
```

不含：

```text
evaluatedAt
```

---

# 249. Multiple Evaluators

同Aggregate可多个结果。

不覆盖。

---

# 250. Re-evaluate Same Definition

幂等：

```text
same evaluationHash
```

---

# 251. Robustness PASS Boundary

始终：

```text
Robustness PASS
≠ Promotion Gate PASS
≠ Champion
≠ Live
```

---

# 252. M7-W11 — Persistence

建议至少：

```text
experiment
experiment_definition
experiment_candidate
experiment_run_plan
experiment_work_item
experiment_candidate_execution
experiment_baseline_result
experiment_candidate_result
experiment_result_summary

walk_forward_study
walk_forward_definition
walk_forward_candidate
walk_forward_window_plan
walk_forward_window
walk_forward_execution_plan
walk_forward_window_execution
walk_forward_train_admission
walk_forward_validation_result
walk_forward_selection_record
walk_forward_forward_execution
walk_forward_window_result
walk_forward_execution_summary

walk_forward_oos_observation
walk_forward_oos_equity_point
walk_forward_oos_aggregate
walk_forward_robustness_evaluator
walk_forward_robustness_evaluation
```

实际可合并合理表，但不能把关键immutable facts只存在内存。

---

# 253. No Candidate Result Overwrite

---

# 254. No SelectionRecord Update

immutable。

---

# 255. No OOS Aggregate Overwrite Across Version

aggregation/metric semantics升级：

```text
new snapshot/version
```

---

# 256. Query APIs — Experiment

建议：

```http
GET  /api/v1/experiments
GET  /api/v1/experiments/{experimentId}
GET  /api/v1/experiments/{experimentId}/parameter-space
GET  /api/v1/experiments/{experimentId}/candidates
GET  /api/v1/experiments/{experimentId}/baseline
GET  /api/v1/experiments/{experimentId}/results
GET  /api/v1/experiments/{experimentId}/summary
```

typed commands：

```http
POST /api/v1/experiments
POST /api/v1/experiments/{id}/validation-requests
POST /api/v1/experiments/{id}/start-requests
POST /api/v1/experiments/{id}/cancel-requests
```

---

# 257. Query APIs — Walk-Forward

建议：

```http
GET /api/v1/walk-forward/studies
GET /api/v1/walk-forward/studies/{id}
GET /api/v1/walk-forward/studies/{id}/window-plan
GET /api/v1/walk-forward/studies/{id}/windows
GET /api/v1/walk-forward/studies/{id}/selections
GET /api/v1/walk-forward/studies/{id}/forward-results
GET /api/v1/walk-forward/studies/{id}/oos-aggregate
GET /api/v1/walk-forward/studies/{id}/robustness-evaluations
```

commands：

```http
POST /api/v1/walk-forward/studies
POST /api/v1/walk-forward/studies/{id}/validation-requests
POST /api/v1/walk-forward/studies/{id}/start-requests
POST /api/v1/walk-forward/studies/{id}/cancel-requests
POST /api/v1/walk-forward/studies/{id}/oos-aggregation-requests
POST /api/v1/walk-forward/studies/{id}/robustness-evaluation-requests
```

若14G/12I已有正式API，服从正式contract。

---

# 258. GET Side Effects

GET不得：

```text
generate candidates
run backtests
start experiment
start walk-forward
aggregate OOS
evaluate robustness
materialize strategy
```

---

# 259. SSE / Projection Events

可至少：

```text
ExperimentChanged
ExperimentProgressChanged
CandidateExecutionChanged
WalkForwardStudyChanged
WalkForwardWindowChanged
WalkForwardSelectionFrozen
WalkForwardForwardCompleted
WalkForwardAggregateCompleted
WalkForwardRobustnessEvaluated
```

---

# 260. SSE Semantics

```text
at-least-once
revision-aware
invalidation + refetch
RESYNC_REQUIRED
```

前端不自己累计金融/研究结果。

---

# 261. Jobs

Experiment/WalkForward属于：

```text
RESEARCH
```

---

# 262. No Unbounded Worker Creation

---

# 263. Resource Limits

配置：

```text
maxParallelCandidateRuns
maxConcurrentExperiments
maxConcurrentWalkForwardStudies
maxCandidateCount
```

---

# 264. No Hardcoded Numbers

---

# 265. Research Must Not Starve Live

即使M7时Live尚未上线，也必须沿12H保留：

```text
queue isolation
```

语义。

---

# 266. Recovery — Experiment

RUNNING重启后：

```text
reconcile existing BacktestRuns
do not recreate completed work
do not duplicate MetricSnapshot
do not duplicate CandidateResult
```

---

# 267. Recovery — WalkForward

重启：

```text
locate current window
locate current phase
reconcile Experiment/Backtest facts
continue only from durable boundary
```

---

# 268. Selection Recovery

如果SelectionRecord已commit：

```text
never select again using new inputs
```

直接继续FORWARD。

---

# 269. Selection Crash Before Commit

可重新执行pure selector：

```text
same frozen inputs
→ same decision
```

---

# 270. FORWARD Recovery

不创建第二个logical Forward Backtest。

---

# 271. OOS Aggregation Recovery

相同ExecutionResultHash + aggregation version：

```text
same AggregateHash
```

---

# 272. Observability

至少：

```text
experiment_total
experiment_running
experiment_candidate_total
experiment_candidate_execution_total
experiment_candidate_failed_total
experiment_duration

walk_forward_study_total
walk_forward_running
walk_forward_window_total
walk_forward_window_completed_total
walk_forward_no_selection_total
walk_forward_selection_coverage
walk_forward_oos_aggregation_total
walk_forward_robustness_evaluation_total
```

---

# 273. Low Cardinality

不要：

```text
experimentId
candidateHash
studyId
windowId
```

作为Metric label。

---

# 274. Structured Logs

至少：

```text
experimentId
candidateKey
candidateOrdinal
backtestRunId
walkForwardStudyId
windowKey
windowOrdinal
phase
selectionStatus
reasonCode
correlationId
```

---

# 275. No Raw Parameter Flood at INFO

大量assignments可hash/summary。

---

# 276. Audit / Provenance

每个Candidate结果最终可追踪：

```text
Baseline StrategyVersion
ParameterSpace
ParameterAssignment
Candidate StrategyVersion
ExperimentDefinition
BacktestRun
MetricSnapshot
EvaluationResult
```

---

# 277. WalkForward Provenance

每个FORWARD结果：

```text
WalkForwardDefinition
WindowPlan
WindowDefinition
CandidateUniverse
TrainAdmission
Validation Result
SelectionRecord
Forward Backtest
Forward Metric
WindowResult
ExecutionResultHash
```

---

# 278. OOS Provenance

Aggregate：

```text
ordered immutable Forward facts
→ observations
→ tracks
→ metrics
→ aggregateHash
```

---

# 279. Frontend Compatibility

14G必须能展示：

```text
Candidate ≠ Champion
Experiment result ≠ ranking
IS ≠ OOS
Validation ≠ Forward
No Selection ≠ Error
CASH ≠ Baseline
Robustness PASS ≠ Promotion
```

---

# 280. No Default Winner Column

可以：

```text
sort by Return
```

但页面不能把第一行自动标：

```text
Winner / Best
```

---

# 281. Candidate Count Preview

在Experiment validate/freeze前必须显示：

```text
raw
pruned
valid
materialized
```

---

# 282. WalkForward Window Visualization

必须能够显示：

```text
TRAIN
VALIDATION
FORWARD
```

时间边界。

---

# 283. Selection Trace

UI可以解释：

```text
objective order
candidate values
tie break
excluded due null
```

但所有事实来自backend。

---

# 284. OOS View

必须同时显示：

```text
selection coverage
POLICY
BASELINE
No Selection windows
```

---

# 285. No Baseline Masking

---

# 286. Test Strategy

至少层级：

```text
Pure ParameterSpace Unit
Strategy API integration
Experiment PostgreSQL integration
Backtest public API integration
parallelism determinism
WalkForward planning pure tests
phase orchestration integration
selection pure tests
no-look-ahead tests
OOS aggregation pure tests
Robustness evaluator tests
recovery tests
Spring Modulith architecture
```

---

# 287. Mandatory Experiment Tests

```text
ParameterDescriptorTest
ParameterSpaceValidationTest
IntegerRangeExpansionTest
DecimalRangeExpansionTest
CartesianGridTest
ParameterConstraintTest
ParameterSpaceHashTest
CandidateGenerationDeterminismTest
CandidateDeduplicationTest
CandidateCountGuardTest
BaselineEquivalentCandidateTest
CandidateMaterializationIT
CandidateLifecycleBoundaryIT

ExperimentDefinitionHashTest
ResearchConditionFingerprintTest
ExperimentRunPlanHashTest
ExperimentBaselineExecutionIT
ExperimentCandidateExecutionIT
ExperimentBaselineComparisonTest
ExperimentParallelDeterminismIT
ExperimentCandidateFailureIsolationIT
ExperimentCancellationIT
ExperimentRecoveryIT
ExperimentResultHashTest
ExperimentArchitectureTest
```

---

# 288. Mandatory Walk-Forward Tests

```text
WalkForwardDefinitionTest
CandidateUniverseHashTest
RollingWindowPlannerTest
AnchoredWindowPlannerTest
WindowPlanHashTest
NoPartialWindowTest
WalkForwardWarmupCapacityTest
WalkForwardPreflightTest

WalkForwardTrainExecutionIT
TrainAdmissionTest
WalkForwardValidationBatchIT
WalkForwardSelectionTest
WalkForwardSelectionNullObjectiveTest
WalkForwardSelectionTieBreakTest
SelectionFreezeIT
WalkForwardNoLookAheadIT
WalkForwardForwardExecutionIT
WalkForwardNoSelectionIT
WalkForwardWindowSequentialIT
WalkForwardParallelismDeterminismIT
WalkForwardRecoveryIT
WalkForwardResultHashTest

WalkForwardOosObservationTest
WalkForwardCashFallbackTest
WalkForwardEquityStitchingTest
WalkForwardCompoundedReturnTest
WalkForwardCrossWindowDrawdownTest
WalkForwardSelectionCoverageTest
WalkForwardGeneralizationGapTest
WalkForwardSelectionStabilityTest
WalkForwardParameterStabilityTest
WalkForwardAggregateHashTest
WalkForwardRobustnessEvaluatorTest
WalkForwardRobustnessProvenanceTest
```

---

# 289. Parameter Grid Test

例：

```text
A=[1,2]
B=[10,20,30]
```

raw：

```text
6
```

稳定顺序与hash固定。

---

# 290. Constraint Prune Test

```text
fast < slow
```

pruned candidates仍可审计。

---

# 291. Decimal Canonical Test

```text
0.1
0.10
```

按数值canonical语义处理，不能因scale无意义重复Candidate。

---

# 292. Count Guard Test

空间展开超过maxCandidateCount：

```text
validation fail
zero run start
```

---

# 293. Baseline Equivalent Test

不创建重复StrategyVersion。

---

# 294. Materialization Boundary Test

Experiment不能直接access：

```text
strategy.internal repository
```

---

# 295. Research Condition Test

Candidate改变fee：

必须：

```text
rejected / invariant mismatch
```

因为fee不是Strategy parameter。

---

# 296. Parallel Determinism Test

Experiment：

```text
parallel=1
parallel=8
```

结果：

```text
same CandidateResultHash set
same ExperimentResultHash
```

---

# 297. Candidate Completion Order Test

人为随机完成顺序：

结果hash不变。

---

# 298. Baseline Failure Test

Baseline Backtest失败：

```text
Experiment FAILED
no candidate scheduling
```

---

# 299. Candidate Evaluator Fail Test

```text
CandidateResult evaluation=FAIL
Experiment continues
```

---

# 300. All Fail Test

所有evaluator FAIL：

```text
Experiment COMPLETED
```

---

# 301. Window Planner — ROLLING

验证精确bar sequence。

---

# 302. Window Planner — ANCHORED

验证train start不变、train end扩张。

---

# 303. Step Rule Test

```text
stepBars != forwardBars
```

V1 validation fail。

---

# 304. No Partial Last Window

不足完整forward：

不生成。

---

# 305. Candidate Universe Determinism

同输入：

```text
same candidateUniverseHash
```

---

# 306. Universe Result Independence

改变某Window return：

CandidateUniverseHash不变。

---

# 307. Phase Reset Test

TRAIN赚很多钱：

VALIDATION initial portfolio仍固定初始值。

---

# 308. Window Reset Test

Window1盈利：

Window2 initial portfolio仍固定。

---

# 309. Train Admission Test

Evaluator存在：

```text
PASS admitted
FAIL excluded
INDETERMINATE excluded
```

---

# 310. Validation System Failure Test

一个admitted Candidate Backtest system FAIL：

```text
Window FAILED
Study FAILED
```

---

# 311. Validation Evaluator FAIL Test

不是system failure。

---

# 312. Selection Objective Test

仅VALIDATION metrics决定lexicographic selection。

---

# 313. Train Return Leakage Test

改变TRAIN return但不改变admission和validation：

selected Candidate不变。

---

# 314. FORWARD Leakage Test

改变FORWARD整个结果：

```text
SelectionRecord
```

必须完全不变。

---

# 315. Later Window Leakage Test

改变Window N+1数据：

Window N SelectionRecord不变。

---

# 316. Null Objective Test

Candidate required metric null：

excluded。

---

# 317. Tie Break Test

所有objective equal：

```text
lowest candidateDefinitionHash lexical ASC
```

被选。

---

# 318. Selection Freeze Test

commit后update：

DB/application拒绝。

---

# 319. No Eligible Candidate Test

Window不FAIL。

SelectionStatus：

```text
NO_...
```

FORWARD baseline仍执行。

---

# 320. OOS CASH Test

No Selection：

```text
policy return=0
policy index flat
baseline independent
```

---

# 321. No Baseline Fallback Test

baseline +10%，No Selection：

POLICY仍：

```text
0%
```

---

# 322. Compounding Test

returns：

```text
+10%
-10%
```

不是0%。

应：

```text
1.1 * 0.9 - 1 = -0.01
```

---

# 323. Cross-Window Drawdown Test

peak在前Window，trough在后Window。

必须正确。

---

# 324. Selection Coverage Test

3 selected / 5 windows：

```text
0.6
```

---

# 325. Zero Selection Coverage Test

selected=0：

```text
coverage=0
policy compounded return=0
selected-only metrics=null
```

---

# 326. Generalization Test

Validation +10%，Forward -5%：

gap：

```text
-15 percentage points / decimal delta -0.15
```

按正式metric定义。

---

# 327. Robustness Provenance Test

Run前绑定：

```text
PRE_REGISTERED
```

完成后新建：

```text
POST_HOC
```

---

# 328. Provenance Immutable

---

# 329. Robustness Null Test

required metric null：

```text
INDETERMINATE
```

---

# 330. Robustness PASS Test

PASS不触发：

```text
Strategy promotion
Champion mutation
Live
```

---

# 331. Crash Test — Experiment

Candidate Backtest已完成但结果未link：

recovery：

```text
link existing result
not rerun
```

---

# 332. Crash Test — Selection

SelectionRecord commit前crash：

pure selector重算同值。

commit后crash：

直接使用已冻结record。

---

# 333. Crash Test — Forward

已有Forward Backtest：

不新建第二个。

---

# 334. Duplicate Event Test

同Backtest completed event重复：

```text
one CandidateResult / ForwardResult
```

---

# 335. Persistence Test

PostgreSQL Testcontainers。

---

# 336. No H2 Sole Proof

---

# 337. Architecture Test

必须：

```text
experiment !→ strategy.internal
experiment !→ backtest.internal
experiment !→ portfolio.internal
experiment !→ trading.internal
```

---

# 338. Spring Modulith Verify

必须通过。

---

# 339. M7 Requirements

至少登记：

```text
QSP-15J-REQ-001 Experiment must remain a controlled-variable research container and must not allow arbitrary JSONPath/JSON Patch/reflection mutation of Strategy definitions

QSP-15J-REQ-002 only Strategy-domain descriptors explicitly marked tunable may appear in ParameterSpace

QSP-15J-REQ-003 V1 ParameterSpace must support typed INTEGER/DECIMAL/BOOLEAN/ENUM dimensions and deterministic CARTESIAN_GRID generation

QSP-15J-REQ-004 all Experiment research conditions other than Strategy tunable parameters must remain frozen and identical across Baseline and Candidate Backtests

QSP-15J-REQ-005 ParameterSpace, Candidate assignments and Candidate identities must use canonical deterministic hashing independent of UUIDs, wall-clock timestamps or worker completion order

QSP-15J-REQ-006 Candidate count must be bounded before execution and an oversized space must fail validation instead of silently truncating candidates

QSP-15J-REQ-007 constraint-pruned and invalid candidates must remain auditable and must not silently disappear from raw/effective candidate counts

QSP-15J-REQ-008 Candidate materialization must use Strategy public lifecycle APIs and must not bypass DRAFT→validate→freeze→CANDIDATE governance by directly writing StrategyVersion persistence

QSP-15J-REQ-009 Experiment must not duplicate Strategy validation logic and must delegate full candidate validation to the Strategy module

QSP-15J-REQ-010 a baseline-equivalent Candidate must reuse the frozen Baseline StrategyVersion/result identity when compatible rather than creating duplicate equivalent strategy versions/backtests

QSP-15J-REQ-011 ExperimentDefinition must be immutable after READY and any change to baseline, research conditions, ParameterSpace, evaluator or candidate limits must create a new Experiment

QSP-15J-REQ-012 Experiment definitionHash and ResearchConditionFingerprint must cover all result-affecting frozen research conditions

QSP-15J-REQ-013 Experiment start must generate an immutable deterministic RunPlan with stable candidateOrdinal/work identities and a planHash

QSP-15J-REQ-014 Baseline Backtest and Metrics must complete successfully before ordinary Candidate execution begins

QSP-15J-REQ-015 Baseline Evaluator PASS/FAIL/INDETERMINATE must be retained as research facts and must not gate Candidate execution by themselves

QSP-15J-REQ-016 Baseline execution/metric system failure must fail the Experiment and prevent Candidate scheduling

QSP-15J-REQ-017 Candidate execution must reuse Backtest public APIs and only StrategyVersion/ConfigSnapshot may differ from Baseline research conditions

QSP-15J-REQ-018 Candidate-level Backtest/metric system failures must remain distinct from Evaluator FAIL/INDETERMINATE results

QSP-15J-REQ-019 Candidate parallelism must affect wall-clock throughput only and must not affect CandidateResultHash or ExperimentResultHash

QSP-15J-REQ-020 Experiment result ordering/hashing must use stable candidateOrdinal/candidate identity rather than completion order

QSP-15J-REQ-021 baseline comparison deltas must only be produced for compatible metrics/runs and must remain descriptive facts rather than automatically creating a winner/ranking

QSP-15J-REQ-022 Experiment may COMPLETED with all Candidate evaluator results FAIL/INDETERMINATE, because COMPLETED means orchestration/evidence terminal consistency rather than success of a strategy

QSP-15J-REQ-023 Experiment cancellation must stop new scheduling, best-effort cancel active Backtests, preserve completed facts and must not resume the same terminal Experiment in place

QSP-15J-REQ-024 Experiment crash recovery must reconcile existing Backtest/Metric facts and must not recreate completed work or duplicate Candidate results

QSP-15J-REQ-025 WalkForwardDefinition must freeze DatasetRevision/dataHash, CandidateUniverse, research conditions, WindowPlan definition, SelectionDefinition and RuntimeRevision before RUNNING

QSP-15J-REQ-026 WalkForward CandidateUniverse must reuse Experiment parameter/candidate semantics and candidate identity must remain independent from Window ordinal and observed TRAIN/VALIDATION/FORWARD results

QSP-15J-REQ-027 V1 WindowPlan must support ROLLING and ANCHORED modes using deterministic bar-count boundaries

QSP-15J-REQ-028 V1 stepBars must equal forwardBars and partial final FORWARD windows must not be silently generated

QSP-15J-REQ-029 WindowPlan and each WindowDefinition must have deterministic hashes independent of UUIDs and timestamps

QSP-15J-REQ-030 TRAIN, VALIDATION and FORWARD may use prior historical Klines for warm-up but must reset financial state from the frozen initialPortfolioDefinition and must not trade during warm-up

QSP-15J-REQ-031 V1 WalkForward windows must execute sequentially; Window N+1 must not begin before Window N is terminal

QSP-15J-REQ-032 TRAIN must complete and freeze a TrainAdmissionSet before VALIDATION starts

QSP-15J-REQ-033 when a TRAIN evaluator exists, only TRAIN PASS candidates may be admitted, while evaluator FAIL/INDETERMINATE are non-admission facts rather than system failures

QSP-15J-REQ-034 VALIDATION must run only the frozen TRAIN-admitted Candidate set and a system failure for any admitted candidate must fail the V1 Window/Study rather than selecting from incomplete evidence

QSP-15J-REQ-035 Candidate selection may read only frozen CandidateUniverse, TrainAdmissionSet, TRAIN facts, VALIDATION facts and SelectionDefinition; FORWARD/later-window/Shadow/Live facts are forbidden inputs

QSP-15J-REQ-036 V1 selection objective values must come only from VALIDATION MetricSnapshots and must use typed MetricKeys with LEXICOGRAPHIC comparison

QSP-15J-REQ-037 a Candidate with undefined/null required selection objective must be excluded rather than treating null as zero or infinity

QSP-15J-REQ-038 when all selection objectives tie, candidateDefinitionHash ASC must be the deterministic final tie-break and must not be interpreted as a quality judgment

QSP-15J-REQ-039 the Candidate selector must be a pure deterministic component with no DB/network/AI/wall-clock/random access

QSP-15J-REQ-040 SelectionRecord must be immutable and durably committed before any FORWARD Backtest is created

QSP-15J-REQ-041 FORWARD results must never retroactively change the SelectionRecord, CandidateUniverse, objective definition or same-window thresholds

QSP-15J-REQ-042 no eligible Candidate must remain an explicit no-selection research outcome rather than a system error

QSP-15J-REQ-043 every normal Window reaching FORWARD must execute the Baseline FORWARD reference even when no Candidate is selected

QSP-15J-REQ-044 V1 no-selection OOS policy must be CASH with zero policy return, flat policy equity index and zero selected-policy trading activity; Baseline must remain a separate reference track

QSP-15J-REQ-045 financial Portfolio/Position state must reset between TRAIN/VALIDATION/FORWARD phases and between WalkForward windows; raw ending Portfolio state must never carry into the next phase/window

QSP-15J-REQ-046 WalkForward ExecutionResultHash must be based on ordered immutable WindowResult hashes and must be independent of bounded parallelism and completion timestamps

QSP-15J-REQ-047 OOS aggregation must consume only completed immutable FORWARD facts and must not rerun Backtests, create Candidates or mutate historical SelectionRecords

QSP-15J-REQ-048 OOS POLICY and BASELINE tracks must be constructed separately and Baseline must never be silently substituted as policy behavior for no-selection windows

QSP-15J-REQ-049 cross-window compounded return must use product semantics Π(1+r)-1 rather than summing window returns

QSP-15J-REQ-050 cross-window max drawdown must be computed from the stitched normalized OOS equity index rather than the maximum of individual window drawdowns

QSP-15J-REQ-051 selection coverage must be a first-class OOS metric and zero selected-window coverage must leave selected-only metrics null/NOT_APPLICABLE

QSP-15J-REQ-052 selected-window metrics must exclude no-selection CASH windows from selected-candidate-only denominators

QSP-15J-REQ-053 validation-to-forward generalization metrics must remain explicit descriptive OOS facts and must not rewrite prior validation/selection evidence

QSP-15J-REQ-054 parameter/selection stability metrics must use typed deterministic semantics and must not be converted into an implicit universal quality score

QSP-15J-REQ-055 WalkForward OOS aggregate snapshots must be immutable, versioned and deterministically hashed from ExecutionResultHash plus ordered OOS evidence

QSP-15J-REQ-056 RobustnessEvaluatorDefinition must be immutable and typed, must support PASS/FAIL/INDETERMINATE, and null/undefined required metrics must produce INDETERMINATE

QSP-15J-REQ-057 every Robustness Evaluation must explicitly record PRE_REGISTERED or POST_HOC provenance and a post-hoc evaluator must never be represented as pre-registered

QSP-15J-REQ-058 Robustness evaluator definition/results must not alter the already-frozen WalkForward executionResultHash

QSP-15J-REQ-059 Experiment Evaluator PASS, selected Candidate, FORWARD PASS and Robustness PASS must not automatically promote, activate Champion or enable Live execution

QSP-15J-REQ-060 all Experiment/WalkForward workloads must use bounded RESEARCH-class capacity and must not create unbounded workers/tasks

QSP-15J-REQ-061 read/query endpoints must remain side-effect free and must not implicitly generate Candidates, start Backtests, aggregate OOS facts or run evaluators

QSP-15J-REQ-062 M7 must not implement Shadow, Promotion, Live trading or AI candidate mutation

QSP-15J-REQ-063 automated verification must cover candidate-generation determinism, parallelism independence, future-data isolation, selection freezing, CASH no-selection, OOS compounding and robustness provenance

QSP-15J-REQ-064 M0–M6 regression and Spring Modulith architecture verification must remain green

QSP-15J-REQ-065 Codex may mark M7 READY_FOR_REVIEW but must not self-declare M7 ACCEPTED
```

建议全部 Q0。

---

# 340. Rejection Conditions — Experiment

任一不能进入M8：

```text
arbitrary JSON patch parameter tuning
candidate changes fee/slippage/dataset
DRAFT candidate runs directly
candidate direct repository mutation
unbounded Cartesian expansion
parallel completion order changes result
Evaluator FAIL treated as system failure
highest Return auto-winner
Experiment COMPLETED auto-promotes
```

---

# 341. Rejection Conditions — Walk-Forward

```text
FORWARD visible before selection freeze
later Window alters earlier selection
selection uses TRAIN+VALIDATION weighted magic score
null objective treated as 0
tie random
Window financial state carried forward
partial final windows
different windows parallel in V1
No Selection silently uses Baseline
```

---

# 342. Rejection Conditions — OOS

```text
sum window returns used as compounded return
baseline merged into policy
raw Portfolio chained across windows
selected-only metrics include CASH windows
null converted to zero
aggregate edits SelectionRecord
POST_HOC shown PRE_REGISTERED
Robustness PASS triggers promotion
```

---

# 343. Completion Report

Codex必须输出：

```text
Milestone: M7
State:
Source Revision:

Experiment Parameter Registry:
- descriptor API:
- tunable fields:
- protected fields:
- value types:
- constraints:

ParameterSpace:
- generation policy:
- dimensions:
- candidate count:
- max candidate guard:
- parameterSpaceHash:

Candidate Generation:
- stable ordering:
- pruning:
- deduplication:
- candidateDefinitionHash:
- baseline-equivalent:
- counts:

Candidate Materialization:
- Strategy public API:
- DRAFT→validate→freeze→CANDIDATE:
- provenance:
- invalid candidate behavior:

Experiment Definition:
- baseline:
- research conditions:
- definitionHash:
- researchConditionFingerprint:
- lifecycle:
- freeze:

Experiment Run Plan:
- runnerVersion:
- planHash:
- baseline:
- candidate work items:
- parallel limit:

Baseline:
- Backtest:
- Metrics:
- Evaluation:
- resultHash:

Candidate Execution:
- Backtest:
- Metrics:
- Evaluator:
- baseline comparison:
- CandidateResultHash:
- failure isolation:

Experiment Finalization:
- counts:
- ExperimentResultHash:
- cancellation:
- recovery:

WalkForward Definition:
- dataset:
- candidateUniverseHash:
- mode:
- trainBars:
- validationBars:
- forwardBars:
- stepBars:
- plannerVersion:
- definitionHash:

Window Plan:
- ROLLING:
- ANCHORED:
- count:
- no partial:
- warmup:
- WindowPlanHash:

WalkForward Execution:
- runnerVersion:
- executionPlanHash:
- sequential windows:
- bounded intra-window parallelism:

TRAIN:
- Experiment integration:
- TrainAdmission:
- admissionHash:

VALIDATION:
- candidate set:
- evaluator:
- failure policy:
- validation hashes:

Selection:
- objectives:
- LEXICOGRAPHIC:
- null policy:
- tie break:
- selected/no-selection:
- SelectionRecord:
- selectionHash:
- freeze:

FORWARD:
- baseline:
- selected candidate:
- no-selection:
- phase reset:
- Forward result hash:

Window / Study Finalization:
- WindowResultHash:
- ExecutionResultHash:
- cancellation:
- recovery:

OOS Aggregation:
- aggregationVersion:
- no-selection=CASH:
- POLICY track:
- BASELINE track:
- stitched indices:
- compounded return:
- drawdown:
- coverage:
- generalization:
- selection stability:
- parameter stability:
- metricHash:
- aggregateHash:

Robustness:
- definition:
- PRE_REGISTERED/POST_HOC:
- PASS/FAIL/INDETERMINATE:
- evaluationHash:

Isolation:
- no future leakage:
- no cross-window capital:
- no Live:
- no Shadow:

Tests:
- parameter:
- candidate:
- experiment:
- parallel determinism:
- window planner:
- TRAIN:
- VALIDATION:
- selection:
- FORWARD:
- no-look-ahead:
- OOS:
- robustness:
- recovery:
- PostgreSQL:
- architecture:

Verification:
- commands:
- results:

QSP-15J Requirements:
- covered:
- missing:
- indeterminate:

Known Limitations:
- Cartesian grid only
- no adaptive mutation
- one symbol/interval per WalkForwardStudy
- stepBars=forwardBars
- sequential windows
- CASH no-selection only
- no statistical significance
- no Shadow
- ...

Deferred To M8:
- Shadow execution
- real-time Candidate evaluation
- Champion-vs-Candidate evidence

Blockers:
- ...

Recommended Next:
- M8 Shadow Evaluation

Ready For Review:
- YES / NO
```

---

# 344. Final Acceptance Criteria

M7必须全部满足：

1. Experiment是受控变量研究容器。
2. ParameterSpace不是JSON patch。
3. ParameterKey来自Strategy registry。
4. tunable=false默认。
5. protected fields不能搜索。
6. INTEGER支持。
7. DECIMAL支持。
8. BOOLEAN支持。
9. ENUM支持。
10. arbitrary string search禁用。
11. EXPLICIT_VALUES支持。
12. INTEGER_RANGE支持。
13. DECIMAL_RANGE支持。
14. CARTESIAN_GRID固定。
15. no random search。
16. no Bayesian。
17. no genetic。
18. typed constraints。
19. no script constraints。
20. parameterSpaceHash稳定。
21. hash不依赖UUID。
22. hash不依赖createdAt。
23. BigDecimal canonical。
24. raw candidate count计算。
25. maxCandidateCount生效。
26. oversized space fail。
27. no silent truncation。
28. pruned candidate保留。
29. invalid candidate保留。
30. raw/pruned/valid/materialized counts明确。
31. candidate assignment canonical。
32. candidateDefinitionHash稳定。
33. candidate ordinal稳定。
34. no completion-order identity。
35. baseline assignment解析。
36. baseline-equivalent识别。
37. baseline-equivalent不重复materialize。
38. materialization通过Strategy API。
39. clone to DRAFT。
40. typed assignments。
41. full validation。
42. freeze to CANDIDATE。
43. Experiment不直接写strategy repository。
44. invalid candidate无derived version。
45. provenance完整。
46. Candidate不是Champion。
47. Experiment type STRATEGY_PARAMETER_SEARCH。
48. Dataset固定。
49. range固定。
50. initial capital固定。
51. execution model固定。
52. fee固定。
53. slippage固定。
54. rules固定。
55. metric version固定。
56. evaluator固定。
57. runtime revision固定。
58. Baseline immutable。
59. Baseline config匹配。
60. DRAFT baseline禁止。
61. Experiment lifecycle完整。
62. READY freeze。
63.修改需clone。
64. definitionHash完整。
65. ResearchConditionFingerprint完整。
66. warmup max preflight。
67. RunPlan immutable。
68. runnerVersion记录。
69. planHash。
70. baseline work唯一。
71. candidate work唯一。
72. start only READY。
73. start重新验证hash。
74. non-runnable candidate不建Backtest。
75. baseline先运行。
76. baseline Backtest通过Public API。
77. baseline Metrics。
78. baseline Evaluator optional。
79. evaluator FAIL不阻止candidate。
80. baseline Backtest failure fatal。
81. baseline metric failure fatal。
82. BaselineResult immutable。
83. candidate bounded parallel。
84. no unbounded tasks。
85. RESEARCH class。
86. parallelism不改研究结果。
87. candidate Backtest只换Strategy/Config。
88. candidate research conditions一致。
89. mismatch检测。
90. CandidateResult immutable。
91. candidate Backtest failure与Evaluator FAIL分离。
92. Candidate failure可隔离。
93. baseline comparison compatibility。
94. delta null semantics。
95. no default ranking。
96. result API ordinal默认。
97. ExperimentProgress denominator正确。
98. cancellation停止新调度。
99. cancellation preserve completed。
100. cancelled no resume。
101. result summary counts正确。
102. ExperimentResultHash稳定。
103. hash不含completion order。
104. hash不含parallelism。
105. all evaluator FAIL仍COMPLETED。
106. all INDETERMINATE仍COMPLETED。
107. Experiment FAILED只用于experiment-level fatal。
108. recovery不重复Backtest。
109. duplicate completion event幂等。
110. WalkForwardStudy存在。
111. lifecycle完整。
112. Definition immutable。
113. DatasetRevision frozen。
114. datasetDataHash frozen。
115. one symbol V1。
116. one interval V1。
117. CandidateUniverse frozen。
118. candidate identity跨window稳定。
119. Universe不随结果改变。
120. ParameterSpace复用Experiment。
121. no second parser。
122. WindowPlanDefinition。
123. ROLLING。
124. ANCHORED。
125. trainBars>0。
126. validationBars>0。
127. forwardBars>0。
128. stepBars>0。
129. step=forward。
130. no overlapping forward V1。
131. no forward gaps by step V1。
132. no partial final window。
133. window ordinal stable。
134. window key stable。
135. WindowDefinitionHash。
136. WindowPlanHash。
137. plannerVersion。
138. deterministic plan。
139. no random windows。
140. warmup capacity。
141. phase warmup before eval only。
142. no warmup trading。
143. phase portfolio reset。
144. no train→validation capital carry。
145. no validation→forward carry。
146. no window→window capital carry。
147. executionPlan immutable。
148. runnerVersion。
149. executionPlanHash。
150. start preflight。
151. windows sequential。
152. no cross-window parallel。
153. intra-window bounded parallel。
154. TRAIN first。
155. TrainAdmissionSet immutable。
156. evaluator PASS admission。
157. FAIL excluded。
158. INDETERMINATE excluded。
159. TRAIN not selection ranking。
160. VALIDATION only admitted candidates。
161. validation baseline runs。
162. validation results immutable。
163. validation system failure fatal。
164. validation evaluator fail not fatal。
165. selection only frozen inputs。
166. no FORWARD input。
167. no later-window input。
168. objectives typed。
169. objective source VALIDATION only。
170. MAXIMIZE。
171. MINIMIZE。
172. LEXICOGRAPHIC。
173. BigDecimal compareTo equality。
174. null excludes candidate。
175. no null→0。
176. candidate hash final tie-break。
177. selector pure。
178. selector no DB。
179. selector no AI。
180. selector no random。
181. SelectionStatus typed。
182. no eligible candidate not error。
183. SelectionRecord immutable。
184. selectionHash。
185. commit before FORWARD。
186. no retroactive selection。
187. forward bad cannot reselect。
188. baseline FORWARD always runs。
189. selected candidate FORWARD only if selected。
190. no-selection no selected Backtest。
191. baseline-equivalent reuse。
192. WindowResult immutable。
193. WindowResultHash。
194. Window failure semantics。
195. Study failure semantics。
196. study sequential completion。
197. ExecutionResultHash。
198. hash independent from timing。
199. crash recovery。
200. duplicate events safe。
201. only COMPLETED Study aggregates OOS。
202. OOS aggregator read-only。
203. immutable observations。
204. POLICY track。
205. BASELINE track。
206. No Selection=CASH。
207. CASH return=0。
208. CASH index flat。
209. CASH trade count=0。
210. baseline never implicit fallback。
211. synthetic index base=1。
212. synthetic index不是Portfolio。
213. no raw portfolio chain。
214. compounding uses product。
215. no sum of returns。
216. curve/product invariant。
217. cross-window drawdown stitched。
218. coverage count fields。
219. coverage rate。
220. zero-selection semantics。
221. selected-only denominator excludesCASH。
222. positive selected rate。
223. negative selected rate。
224. mean selected return。
225. median selected return。
226. baseline-relative facts。
227. generalization gap。
228. selection stability。
229. parameter stability typed。
230. stability != quality。
231. AggregateSnapshot immutable。
232. aggregation version。
233. metric version。
234. metricHash。
235. aggregateHash。
236. RobustnessDefinition immutable。
237. typed metric keys。
238. GT/GTE/LT/LTE/EQ。
239. no expression DSL。
240. no magic score。
241. no default threshold。
242. PASS。
243. FAIL。
244. INDETERMINATE。
245. null→INDETERMINATE。
246. PRE_REGISTERED。
247. POST_HOC。
248. post-hoc not pre-registered。
249. evaluator不影响ExecutionResultHash。
250. robustness result immutable。
251. evaluationHash。
252. multiple evaluator results preserved。
253. same evaluation idempotent。
254. Robustness PASS not Promotion。
255. Experiment PASS not Promotion。
256. Selected Candidate not Champion。
257. Forward PASS not Live。
258. read APIs side-effect free。
259. GET不generate candidate。
260. GET不start backtest。
261. GET不aggregate OOS。
262. GET不evaluate robustness。
263. SSE at-least-once。
264. revision aware。
265. resync supported。
266. metric labels低基数。
267. no raw assignment explosion labels。
268. provenance完整。
269. frontend区分IS/OOS。
270. frontend区分NoSelection/Error。
271. frontend区分CASH/Baseline。
272. no default Winner badge。
273. parameter tests通过。
274. grid tests通过。
275. candidate determinism通过。
276. count guard通过。
277. materialization boundary通过。
278. research-condition invariant通过。
279. Experiment baseline tests通过。
280. Candidate execution tests通过。
281. parallel determinism通过。
282. cancellation通过。
283. recovery通过。
284. Experiment ResultHash通过。
285. rolling planner通过。
286. anchored planner通过。
287. no-partial window通过。
288. phase reset通过。
289. train admission通过。
290. validation failure semantics通过。
291. selection objective tests通过。
292. tie-break通过。
293. no-look-ahead通过。
294. selection freeze通过。
295. no-selection通过。
296. Forward execution通过。
297. window sequential通过。
298. WalkForward result hash通过。
299. CASH policy test通过。
300. baseline separation通过。
301. compounding test通过。
302. cross-window drawdown通过。
303. coverage通过。
304. generalization通过。
305. stability tests通过。
306. aggregate hash通过。
307. robustness evaluator通过。
308. provenance通过。
309. PostgreSQL Testcontainers通过。
310. Spring Modulith通过。
311. M0–M6 regression通过。
312. `./mvnw verify`实际执行。
313. docs更新。
314. AGENTS更新。
315. PROJECT_STATUS更新。
316. WORK-QUEUE更新。
317. WORK-UNIT-LOG更新。
318. Risk Register更新。
319. Known Deviations显式。
320. QSP-15J requirements登记。
321.未运行项NOT RUN。
322.无Q0 silent defer。
323. Completion Report完成。
324. Codex只标READY_FOR_REVIEW。
325. Codex不自行ACCEPTED。
326.不宣称找到“最佳策略”。
327.不宣称WalkForward PASS证明未来盈利。
328.不自动Promotion。
329.不实现Shadow。
330.下一步只推荐M8。
```

---

# 345. Documentation

至少：

```text
docs/backend/EXPERIMENT-PARAMETER-SPACE.md
docs/backend/EXPERIMENT-CANDIDATE-MATERIALIZATION.md
docs/backend/EXPERIMENT-RUNNER.md
docs/backend/WALK-FORWARD-WINDOW-PLAN.md
docs/backend/WALK-FORWARD-RUNNER.md
docs/backend/WALK-FORWARD-SELECTION.md
docs/backend/WALK-FORWARD-OOS.md
docs/backend/WALK-FORWARD-ROBUSTNESS.md
```

---

# 346. AGENTS Update

至少加入：

```text
Experiment may vary only Strategy parameters declared tunable by Strategy Domain.
Never use arbitrary JSONPath/JSON Patch to mutate Strategy definitions.
Research conditions must remain frozen across Baseline/Candidates.
Candidate materialization must use Strategy public lifecycle APIs.
Do not infer a winner from highest Return or evaluator PASS.
Candidate completion order must not affect Experiment result identity.
Walk-Forward FORWARD facts must never influence same-window selection.
V1 selection uses Validation metrics only, lexicographic objectives, null exclusion and candidateDefinitionHash deterministic tie-break.
SelectionRecord must commit before FORWARD starts.
Never carry Portfolio/Position state between Walk-Forward phases or windows.
No Selection means CASH in V1 POLICY track; Baseline remains separate.
Cross-window compounded return uses product semantics, not sum.
Robustness PASS never promotes a Strategy.
POST_HOC robustness evaluation must never be shown as PRE_REGISTERED.
```

---

# 347. PROJECT_STATUS

```text
Current Milestone: M7
```

---

# 348. WORK-QUEUE

登记：

```text
M7-W01 ... M7-W11
M7-EXIT-B01
```

---

# 349. Risk Register

至少：

```text
arbitrary parameter mutation
candidate explosion
research-condition drift
candidate lifecycle bypass
parallel completion nondeterminism
baseline/candidate incompatibility
future-data leakage
validation incomplete selection
unstable tie break
SelectionRecord mutation
cross-phase capital leakage
cross-window capital leakage
No Selection baseline masking
incorrect return compounding
cross-window drawdown error
null metric coercion
post-hoc/pre-registered provenance confusion
Robustness PASS mistaken for promotion
```

---

# 350. Final Constraint

M7 必须建立一种非常明确的研究纪律。

Experiment 的正式语义必须是：

```text
Frozen Baseline
+
Frozen Research Conditions
+
Typed ParameterSpace
→ deterministic Candidate set
→ Strategy-governed Candidate versions
→ exact Backtest facts
→ immutable Candidate results
```

绝不能变成：

```text
arbitrary JSON
→ run thousands of random variants
→ sort Return DESC
→ pick first
```

Candidate 的变化只能发生在：

```text
Strategy Domain declared tunable parameters
```

而：

```text
Dataset
Date Range
Initial Capital
Fee
Slippage
Execution Model
Rules
Runtime Revision
Metric Definition
```

必须保持固定。

并行只是：

```text
execution optimization
```

绝不能改变：

```text
CandidateResultHash
ExperimentResultHash
```

Walk-Forward 必须先冻结：

```text
CandidateUniverse
WindowPlan
SelectionDefinition
```

再执行：

```text
Window N:
    TRAIN
    → TrainAdmissionSet
    → VALIDATION
    → pure deterministic Selection
    → immutable SelectionRecord
    → FORWARD

then Window N+1
```

严格禁止：

```text
FORWARD performs badly
→ go back and pick another Candidate
```

V1 selection semantics必须固定：

```text
TRAIN:
    eligibility/admission

VALIDATION:
    formal comparable evidence

SELECTION:
    Validation metrics only
    typed objectives
    LEXICOGRAPHIC
    null objective excludes
    candidateDefinitionHash final tie-break

FORWARD:
    strictly OOS observation
```

如果没有可选Candidate：

```text
No Selection
```

是正式研究事实。

OOS POLICY固定：

```text
No Selection
→ CASH
→ return 0
→ flat policy index
```

而不是：

```text
No Selection
→ secretly use Baseline
```

Baseline始终是单独参考轨迹。

不同Window也不能把真实Portfolio连续传递：

```text
Window 1 final Portfolio
≠ Window 2 initial Portfolio
```

连续OOS表现必须通过：

```text
normalized synthetic equity index
```

研究投影构建。

Cross-window return必须：

```text
Π(1+r_i)-1
```

绝不能直接相加。

Cross-window drawdown必须来自：

```text
stitched OOS equity path
```

不能只取单Window最大drawdown。

Robustness必须始终遵循：

```text
immutable OOS facts
→ typed aggregate metrics
→ immutable evaluator
→ PASS / FAIL / INDETERMINATE
```

并且：

```text
PRE_REGISTERED
≠ POST_HOC
```

始终：

```text
Experiment COMPLETED
≠ Good Strategy Found

Evaluator PASS
≠ Winner

Selected Candidate
≠ Champion

FORWARD PASS
≠ Promotion

Robustness PASS
≠ Promotion Gate PASS
≠ Live
```

最终必须能够重复证明：

```text
为什么ParameterSpace不能是JSONPath？
为什么fee/slippage不能作为同一Experiment里的Candidate变量？
为什么Candidate必须走Strategy版本生命周期？
为什么parallel=1和parallel=8必须产生同一ExperimentResultHash？
为什么TRAIN表现不能直接决定最终选择？
为什么Selection必须只读VALIDATION而不能读FORWARD？
为什么所有objective相同时必须有确定性tie-break？
为什么FORWARD差不能回头换Candidate？
为什么Window 1的资金不能直接带进Window 2？
为什么No Selection不能偷偷用Baseline？
为什么两个Window收益不能直接相加？
为什么OOS drawdown必须跨Window拼接？
为什么0% selection coverage不能包装成“稳定0收益”？
为什么POST_HOC evaluator不能伪装PRE_REGISTERED？
为什么Robustness PASS仍然不能自动Promotion？
```

只有当这些都成为代码、数据模型、hash、test与acceptance的硬约束，M7 才达到进入 M8 Shadow Evaluation 的成熟度。
