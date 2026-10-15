# QSP-08B Walk-Forward Runner 与 Phase Execution v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `experiment`\
> **Capability**: Walk-Forward Runner / TRAIN-VALIDATION-FORWARD
> Execution / Deterministic Selection\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md` -
> `QSP-06B-Backtest-Execution-Simulator-v1.0.md` -
> `QSP-06C-Backtest-Runner与Determinism-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md` -
> `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md` -
> `QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

08A 已冻结：

``` text
HistoricalDatasetRevision
Candidate Universe
Research Conditions
TRAIN / VALIDATION / FORWARD Window Plan
```

08B 定义如何严格按照该计划执行：

``` text
WalkForwardStudy READY
→ Window 1 TRAIN
→ Train Admission
→ Window 1 VALIDATION
→ deterministic Selection
→ freeze SelectionRecord
→ Window 1 FORWARD
→ Window 1 COMPLETED
→ Window 2
→ ...
→ WalkForwardStudy COMPLETED
```

核心目标：

> **每个 Window 的 Candidate 选择必须在该 Window 的 FORWARD
> 数据可见之前完成并冻结；FORWARD
> 结果只能用于事后样本外评价，不能反向改变该 Window 的选择。**

------------------------------------------------------------------------

# 2. Core Principles

必须保持：

``` text
WalkForward Runner ≠ Strategy Runtime
WalkForward Runner ≠ Backtest Engine
WalkForward Runner ≠ Metric Calculator
WalkForward Runner ≠ Evaluator
WalkForward Runner ≠ Parameter Generator
```

Runner 只负责：

``` text
orchestrate
isolate
correlate
freeze selection
recover
cancel
finalize
```

------------------------------------------------------------------------

# 3. Scope

本规格定义：

``` text
WalkForward execution lifecycle
Window execution lifecycle
sequential window orchestration
TRAIN Experiment execution
Train Candidate admission
VALIDATION execution
Validation baseline
Validation candidate results
selection definition
deterministic selection
SelectionRecord
FORWARD baseline execution
FORWARD selected-candidate execution
baseline-equivalent reuse
phase isolation
no-look-ahead enforcement
failure semantics
cancellation
idempotency
crash recovery
persistence
events
public API
progress
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

本规格不定义：

``` text
cross-window OOS aggregate metrics
robustness score
stability score
parameter stability heatmap
automatic Champion promotion
Shadow execution
Live trading
adaptive candidate mutation
Bayesian optimization
genetic optimization
multi-generation evolution
distributed execution grid
Kafka
microservices
```

------------------------------------------------------------------------

# 5. Formal Execution Chain

``` text
Frozen WalkForwardDefinition
+ Frozen WindowPlan
+ Frozen CandidateUniverse
+ Frozen SelectionDefinition
→ WindowExecution
    → TRAIN Experiment
    → TrainAdmissionSet
    → VALIDATION Baseline + Candidate Backtests
    → SelectionRecord
    → FORWARD Baseline + Selected Candidate Backtest
→ next Window
```

------------------------------------------------------------------------

# 6. Windows Execute Sequentially in V1

V1 强制：

``` text
Window N COMPLETED
before
Window N+1 starts
```

不并行执行不同 Window。

原因：

``` text
temporal clarity
strong no-look-ahead boundary
simple recovery
future adaptive evolution compatibility
auditability
```

------------------------------------------------------------------------

# 7. Parallelism Inside One Window

允许：

``` text
TRAIN Candidate Backtests
VALIDATION Candidate Backtests
FORWARD baseline + selected candidate
```

在各自边界内 bounded parallel。

但：

``` text
TRAIN must finish before VALIDATION
VALIDATION must finish before Selection
Selection must freeze before FORWARD
```

------------------------------------------------------------------------

# 8. WalkForwardStudy Lifecycle

沿用 08A：

``` text
DRAFT
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

08B 正式定义：

``` text
READY → RUNNING
RUNNING → COMPLETED
RUNNING → FAILED
RUNNING → CANCELLED
```

Terminal 状态不能重新进入 RUNNING。

------------------------------------------------------------------------

# 9. Start Preconditions

`StartWalkForwardCommand` 仅允许：

``` text
status = READY
```

启动前重新验证：

``` text
WalkForwardDefinitionHash matches
WindowPlanHash matches
CandidateUniverseHash matches
all WindowDefinitionHashes match
DatasetRevision READY
DatasetDataHash matches
ResearchConditionTemplate resolvable
SelectionDefinition resolvable
RuntimeCodeRevision matches frozen definition
all StrategyVersions immutable
all ConfigSnapshots immutable
```

任一失败不得进入 RUNNING。

------------------------------------------------------------------------

# 10. WalkForwardExecutionPlan

启动时生成不可变：

``` text
WalkForwardExecutionPlan
├── walkForwardStudyId
├── definitionHash
├── windowPlanHash
├── candidateUniverseHash
├── selectionDefinitionHash
├── runnerVersion
├── orderedWindowExecutionItems
├── executionPlanHash
└── createdAt
```

V1：

``` text
runnerVersion = WALK_FORWARD_RUNNER_V1
```

------------------------------------------------------------------------

# 11. ExecutionPlan Hash

至少覆盖：

``` text
definitionHash
windowPlanHash
candidateUniverseHash
selectionDefinitionHash
runnerVersion
ordered windowDefinitionHashes
```

不得包含：

``` text
createdAt
database UUID
thread count
completion timestamps
```

------------------------------------------------------------------------

# 12. Window Execution

建议：

``` text
WalkForwardWindowExecution
├── windowExecutionId
├── walkForwardStudyId
├── windowId
├── windowKey
├── windowOrdinal
├── status
├── trainExperimentId nullable
├── trainAdmissionSetId nullable
├── validationBatchId nullable
├── selectionRecordId nullable
├── forwardExecutionId nullable
├── failureCode nullable
├── failureMessage nullable
├── startedAt nullable
├── completedAt nullable
├── rowVersion
└── updatedAt
```

------------------------------------------------------------------------

# 13. WindowExecutionStatus

``` text
PENDING
TRAIN_RUNNING
TRAIN_COMPLETED
VALIDATION_RUNNING
VALIDATION_COMPLETED
SELECTING
SELECTION_FROZEN
FORWARD_RUNNING
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 14. Window State Machine

正常：

``` text
PENDING
→ TRAIN_RUNNING
→ TRAIN_COMPLETED
→ VALIDATION_RUNNING
→ VALIDATION_COMPLETED
→ SELECTING
→ SELECTION_FROZEN
→ FORWARD_RUNNING
→ COMPLETED
```

无 Candidate 进入 Validation：

``` text
TRAIN_COMPLETED
→ SELECTING
→ SELECTION_FROZEN
→ FORWARD_RUNNING
→ COMPLETED
```

此时 FORWARD 只执行 Baseline reference。

------------------------------------------------------------------------

# 15. Window Terminal States

``` text
COMPLETED
FAILED
CANCELLED
```

Window terminal 后不可重新运行。

正式重跑必须 clone/new WalkForwardStudy。

------------------------------------------------------------------------

# 16. Window Start Ordering

只有：

``` text
windowOrdinal = 1
```

或：

``` text
previousWindow.status = COMPLETED
```

的 Window 才能开始。

如果 previous Window FAILED/CANCELLED，后续 Window 不启动。

------------------------------------------------------------------------

# 17. Fail-Stop Across Windows

V1 对真正的系统/研究完整性失败采用：

``` text
fail-stop
```

一个 Window FAILED：

``` text
WalkForwardStudy FAILED
later Windows remain PENDING
```

原因是缺失 earlier Window 会破坏完整 chronological study。

------------------------------------------------------------------------

# 18. No-Selection Is Not Failure

如果完整 TRAIN/VALIDATION 事实表明：

``` text
no eligible candidate
```

这是有效研究结果。

Window 仍：

``` text
freeze NO_SELECTION
run FORWARD baseline
COMPLETED
```

然后继续下一 Window。

------------------------------------------------------------------------

# 19. Selection Definition

08A 已要求：

``` text
pre-frozen selection configuration
```

08B 将其具体化为：

``` text
WalkForwardSelectionDefinition
```

它作为 `WalkForwardResearchConditionTemplate` 的 typed child，在 READY
前冻结。

------------------------------------------------------------------------

# 20. WalkForwardSelectionDefinition

``` text
WalkForwardSelectionDefinition
├── trainAdmissionPolicy
├── validationEligibilityPolicy
├── objectives
├── comparisonPolicy
├── nullObjectivePolicy
├── tieBreakPolicy
├── selectionVersion
├── definitionHash
└── schemaVersion
```

------------------------------------------------------------------------

# 21. V1 Selection Version

``` text
WALK_FORWARD_SELECTION_V1
```

未来选择语义改变必须升级 version。

------------------------------------------------------------------------

# 22. Train Admission Policy

V1：

``` text
if EvaluatorDefinition configured:
    admit only TRAIN EvaluationStatus = PASS

if EvaluatorDefinition not configured:
    admit every Candidate with complete successful TRAIN result
```

有 Evaluator 时：

``` text
FAIL → EXCLUDED
INDETERMINATE → EXCLUDED
```

------------------------------------------------------------------------

# 23. Train System Failure Is Different

如果 Candidate：

``` text
CandidateExecution = FAILED
unexpected CANCELLED
result linkage incomplete
```

这是：

``` text
TRAIN research evidence incomplete
```

不是普通 EXCLUDED。

V1：

``` text
Window FAILED
Study FAILED
```

不能把系统失败静默当成"不合格"。

------------------------------------------------------------------------

# 24. TRAIN Uses Experiment

TRAIN 必须复用：

``` text
QSP-07A
QSP-07B
```

正式 Experiment。

Window TRAIN 不自行实现：

``` text
Parameter Space expansion
Candidate materialization
Backtest orchestration
Metric calculation
Evaluator
```

------------------------------------------------------------------------

# 25. TRAIN Experiment Definition

从 frozen WalkForwardDefinition + Window 派生：

``` text
ExperimentDefinition
├── baselineStrategyVersionId
├── baselineConfigSnapshotId
├── datasetRevisionId
├── symbol
├── interval
├── evaluationStartTime = window.trainRange.startOpenTime
├── evaluationEndTime = window.trainRange.endOpenTime
├── initialPortfolioDefinition
├── executionModelSnapshotId
├── symbolTradingRulesRevision
├── metricDefinitionVersion
├── evaluatorDefinitionId
├── runtimeCodeRevision
├── frozen parameterSpace
├── candidateGenerationVersion
└── ...
```

------------------------------------------------------------------------

# 26. TRAIN Candidate Identity Must Match Frozen Universe

TRAIN Experiment materialization 后验证：

``` text
actual CandidateDefinitionHash set
=
WalkForwardCandidateUniverse CandidateDefinitionHash set
```

数据库 UUID 可以不同，但正式业务 identity 必须一致。

不一致：

``` text
WALK_FORWARD_CANDIDATE_UNIVERSE_MISMATCH
```

Window FAILED。

------------------------------------------------------------------------

# 27. No Candidate Regeneration Drift

不能因为：

``` text
current DB order
new default parameter
current registry state
```

导致 TRAIN 产生不同 Candidate。

冻结的：

``` text
baseline definition
parameterSpace
materializerVersion
candidateUniverseHash
runtimeCodeRevision
```

必须锁定结果。

------------------------------------------------------------------------

# 28. TRAIN Research Conditions

TRAIN Experiment 与 WalkForward ResearchConditionTemplate 一致：

``` text
DatasetRevision
InitialPortfolio
ExecutionModel
TradingRulesRevision
MetricDefinition
EvaluatorDefinition
RuntimeCodeRevision
Clock semantics
Signal initialization policy
```

仅 evaluation range 替换为 TRAIN range。

------------------------------------------------------------------------

# 29. TRAIN Warm-Up

由 06C 根据具体 StrategyVersion 解析：

``` text
effectiveWarmupStartTime
```

Warm-Up：

``` text
may use history before TRAIN start
must not trade
must not contribute TRAIN metrics
```

------------------------------------------------------------------------

# 30. TRAIN Completion Gate

进入 TRAIN_COMPLETED 前：

``` text
Experiment status = COMPLETED
BaselineResult exists
every runnable Candidate terminal
no Candidate system execution failure
all expected CandidateResults resolvable
```

Evaluator FAIL / INDETERMINATE 是完整研究事实，不阻止 TRAIN_COMPLETED。

------------------------------------------------------------------------

# 31. TrainAdmissionSet

TRAIN 完成后创建不可变：

``` text
WalkForwardTrainAdmissionSet
├── trainAdmissionSetId
├── windowExecutionId
├── trainExperimentId
├── policyVersion
├── admittedCandidates
├── excludedCandidates
├── admissionHash
└── createdAt
```

------------------------------------------------------------------------

# 32. TrainAdmissionCandidate

``` text
TrainAdmissionCandidate
├── experimentCandidateId
├── candidateDefinitionHash
├── strategyVersionId
├── trainCandidateResultId
├── trainMetricSnapshotId
├── trainEvaluationStatus nullable
├── admissionStatus
└── reasonCode
```

------------------------------------------------------------------------

# 33. Admission Status

``` text
ADMITTED
EXCLUDED
```

Reason examples：

``` text
TRAIN_RESULT_COMPLETE
TRAIN_EVALUATOR_PASS
TRAIN_EVALUATOR_FAIL
TRAIN_EVALUATOR_INDETERMINATE
```

系统失败不得编码成 EXCLUDED。

------------------------------------------------------------------------

# 34. Admission Hash

对 ordered Candidate admission facts：

``` text
candidateDefinitionHash
admissionStatus
reasonCode
trainMetricHash
trainEvaluationHash if present
```

生成 SHA-256。

排序必须稳定，不依赖数据库返回顺序。

------------------------------------------------------------------------

# 35. Zero Admitted Candidates

如果：

``` text
admittedCandidates = 0
```

则：

``` text
skip Validation candidate execution
create SelectionRecord = NO_TRAIN_ELIGIBLE_CANDIDATE
freeze selection
run Forward Baseline only
```

这不是 Window FAILED。

------------------------------------------------------------------------

# 36. Validation Is Not Another Parameter Search

VALIDATION 不：

``` text
expand ParameterSpace
create Candidate
mutate Candidate
```

只对：

``` text
TrainAdmissionSet.ADMITTED
```

中的 frozen StrategyVersion 做独立 Backtest。

------------------------------------------------------------------------

# 37. Validation Batch

``` text
WalkForwardValidationBatch
├── validationBatchId
├── windowExecutionId
├── baselineExecution
├── candidateExecutions
├── status
├── batchHash
├── startedAt
└── completedAt
```

------------------------------------------------------------------------

# 38. Validation Batch Status

``` text
CREATED
RUNNING
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 39. Validation Baseline

当存在 admitted Candidate 时，VALIDATION 先建立 Baseline reference：

``` text
baseline StrategyVersion
validation range
same research conditions
```

产生：

``` text
BacktestRun
MetricSnapshot
EvaluationResult if configured
```

Baseline 成功后再正式调度 Candidate Validation。

------------------------------------------------------------------------

# 40. Why Validation Baseline Exists

用于：

``` text
factual baseline comparison
research-condition compatibility check
diagnostics
future robustness analysis
```

它不自动决定 Candidate selection。

------------------------------------------------------------------------

# 41. Validation Candidate Execution

每个 admitted Candidate：

``` text
BacktestRun
→ MetricSnapshot
→ EvaluationResult if configured
→ BaselineComparison
→ immutable ValidationCandidateResult
```

全部复用 06C/06D Public API。

------------------------------------------------------------------------

# 42. Validation Range

严格：

``` text
evaluationStartTime = window.validationRange.startOpenTime
evaluationEndTime = window.validationRange.endOpenTime
```

不能扩大到 TRAIN，也不能进入 FORWARD。

------------------------------------------------------------------------

# 43. Validation Warm-Up

允许读取 validation start 之前的历史 Kline 用于：

``` text
Indicator warm-up
Signal baseline
```

但：

``` text
Portfolio starts from frozen InitialPortfolioDefinition
no TRAIN Position carried forward
no TRAIN capital carried forward
```

------------------------------------------------------------------------

# 44. Validation Candidate Isolation

每个 Candidate 独立：

``` text
BacktestRun
ReplayQspClock
Signal State
Portfolio
Positions
Orders
Fills
Indicator state
Execution Simulator state
```

------------------------------------------------------------------------

# 45. Validation Parallelism

允许 bounded parallel。

配置：

``` text
qsp.walk-forward.max-parallel-validation-runs
```

同时尊重：

``` text
qsp.backtest.max-concurrent-runs
```

不得创建 unbounded tasks。

------------------------------------------------------------------------

# 46. Validation System Failure

任一 admitted Candidate：

``` text
Backtest FAILED
Metric system failure
Evaluator system failure
result linkage corruption
```

则：

``` text
ValidationBatch FAILED
Window FAILED
Study FAILED
```

V1 不从不完整 Candidate evidence 中继续选择。

------------------------------------------------------------------------

# 47. Validation Evaluator FAIL Is Not System Failure

Candidate：

``` text
EvaluationStatus = FAIL
```

或：

``` text
INDETERMINATE
```

是正式结果。

ValidationBatch 仍可 COMPLETED。

------------------------------------------------------------------------

# 48. Validation Candidate Result

``` text
WalkForwardValidationCandidateResult
├── validationCandidateResultId
├── windowExecutionId
├── candidateDefinitionHash
├── strategyVersionId
├── backtestRunId
├── resultFingerprint
├── metricSnapshotId
├── metricHash
├── evaluationResultId nullable
├── evaluationStatus nullable
├── evaluationHash nullable
├── baselineComparison
├── resultHash
└── createdAt
```

完成后 immutable。

------------------------------------------------------------------------

# 49. Validation Result Hash

至少覆盖：

``` text
windowDefinitionHash
candidateDefinitionHash
strategyVersionId
Backtest ResultFingerprint
metricHash
evaluationHash if present
baselineComparison canonical facts
```

不包含 operational timestamps / worker identity。

------------------------------------------------------------------------

# 50. Validation Batch Completion

只有：

``` text
Baseline complete
all admitted Candidate results complete
no system failures
```

才进入 VALIDATION_COMPLETED。

------------------------------------------------------------------------

# 51. Selection Input Boundary

Selection 只能读取：

``` text
Frozen CandidateUniverse
TrainAdmissionSet
TRAIN Candidate Results
VALIDATION Candidate Results
Frozen WalkForwardSelectionDefinition
```

禁止读取：

``` text
FORWARD Klines
FORWARD BacktestRuns
FORWARD Metrics
later Window results
Shadow data
Live result
```

------------------------------------------------------------------------

# 52. Selection Eligibility

V1：

``` text
Candidate must be ADMITTED from TRAIN
and have complete VALIDATION result
```

有 Evaluator 时还必须：

``` text
VALIDATION EvaluationStatus = PASS
```

无 Evaluator时：

``` text
complete VALIDATION metrics are sufficient
```

------------------------------------------------------------------------

# 53. Validation FAIL / INDETERMINATE

有 Evaluator 时：

``` text
FAIL → not selectable
INDETERMINATE → not selectable
```

这不是系统失败。

------------------------------------------------------------------------

# 54. Selection Objectives

`WalkForwardSelectionDefinition.objectives` 至少一个。

每个：

``` text
SelectionObjective
├── metricKey
├── direction
└── ordinal
```

`metricKey` 必须来自 06D typed `MetricKey`。

`direction`：

``` text
MAXIMIZE
MINIMIZE
```

------------------------------------------------------------------------

# 55. V1 Objectives Use Validation Metrics Only

正式 V1：

``` text
SelectionObjective values come only from VALIDATION MetricSnapshot
```

TRAIN metrics 只用于：

``` text
admission
audit
```

不参与 lexicographic ordering。

------------------------------------------------------------------------

# 56. No Weighted Magic Score

V1 不实现：

``` text
0.4 * trainReturn
+ 0.4 * validationReturn
- 0.2 * drawdown
```

不建立 universal scalar score。

------------------------------------------------------------------------

# 57. Comparison Policy

V1：

``` text
LEXICOGRAPHIC
```

例如：

``` text
1. RETURN              MAXIMIZE
2. MAX_DRAWDOWN_RATE   MINIMIZE
```

先比较 Objective 1，只有相等时才比较 Objective 2。

------------------------------------------------------------------------

# 58. Objective Equality

使用：

``` text
BigDecimal.compareTo
```

语义。

`1.0` 与 `1.00` 必须视为相等。

------------------------------------------------------------------------

# 59. Null Objective Policy

V1：

``` text
EXCLUDE_CANDIDATE
```

任一 required selection objective：

``` text
null
undefined
missing
```

则：

``` text
not selectable
reason = SELECTION_OBJECTIVE_UNDEFINED
```

不能把 null 当 0 或无穷值。

------------------------------------------------------------------------

# 60. Tie Break Policy

所有 objectives 完全相等：

``` text
candidateDefinitionHash ASC
```

作为 deterministic final tie-break。

不是随机选择，也不代表 hash 更优。

------------------------------------------------------------------------

# 61. Selection Service

建议：

``` java
public interface WalkForwardCandidateSelector {

    WalkForwardSelectionDecision select(
        WalkForwardSelectionContext context,
        WalkForwardSelectionDefinition definition
    );
}
```

------------------------------------------------------------------------

# 62. Selector Must Be Pure

不得：

``` text
query database
read FORWARD data
call AI
call Binance
read wall clock
use random
mutate StrategyVersion
```

相同输入必须得到相同 SelectionDecision。

------------------------------------------------------------------------

# 63. Selection Decision

``` text
WalkForwardSelectionDecision
├── status
├── selectedCandidateDefinitionHash nullable
├── selectedStrategyVersionId nullable
├── consideredCandidates
├── excludedCandidates
├── objectiveValues
├── comparisonTrace
└── reasonCode
```

------------------------------------------------------------------------

# 64. Selection Status

``` text
SELECTED
NO_TRAIN_ELIGIBLE_CANDIDATE
NO_VALIDATION_ELIGIBLE_CANDIDATE
NO_DEFINED_SELECTION_OBJECTIVE
```

`NO_DEFINED_SELECTION_OBJECTIVE` 应在 READY preflight 阶段被阻止。

------------------------------------------------------------------------

# 65. SelectionRecord

Application 层将 pure decision 固化：

``` text
WalkForwardSelectionRecord
├── selectionRecordId
├── windowExecutionId
├── windowDefinitionHash
├── trainAdmissionSetId
├── validationBatchId nullable
├── selectionDefinitionHash
├── status
├── selectedCandidateDefinitionHash nullable
├── selectedStrategyVersionId nullable
├── selectedConfigSnapshotId nullable
├── objectiveValues
├── comparisonTrace
├── reasonCode
├── selectionHash
├── selectedAt
└── immutable
```

------------------------------------------------------------------------

# 66. Selection Must Freeze Before Forward

数据库事务：

``` text
persist SelectionRecord
calculate selectionHash
mark Window = SELECTION_FROZEN
commit
```

只有 commit 成功后：

``` text
FORWARD Backtest may be created
```

------------------------------------------------------------------------

# 67. No Retroactive Selection

FORWARD 开始后禁止：

``` text
update selectedCandidate
change objective
change tie-break
replace SelectionRecord
```

即使 FORWARD 表现很差也不能修改。

------------------------------------------------------------------------

# 68. Selection Hash

至少覆盖：

``` text
windowDefinitionHash
trainAdmissionHash
validationBatchHash if present
selectionDefinitionHash
status
selectedCandidateDefinitionHash if present
ordered objective facts
comparison trace canonical facts
reasonCode
```

不包含 selectedAt / UUID。

------------------------------------------------------------------------

# 69. Comparison Trace

用于审计为什么选择某 Candidate。

例如：

``` text
Candidate A Return = 0.08
Candidate B Return = 0.08
Objective 1 tie
Candidate A MaxDrawdown = 0.10
Candidate B MaxDrawdown = 0.12
Objective 2 selects A
```

必须结构化，不只保存自然语言。

------------------------------------------------------------------------

# 70. Selected Does Not Mean Champion

SelectionRecord 只表示：

``` text
selected for this Window FORWARD under frozen policy
```

不表示：

``` text
globally best
Champion
production-ready
```

------------------------------------------------------------------------

# 71. FORWARD Starts After Selection Freeze

正式 gate：

``` text
Window.status = SELECTION_FROZEN
SelectionRecord immutable
```

然后创建 ForwardExecution。

------------------------------------------------------------------------

# 72. ForwardExecution

``` text
WalkForwardForwardExecution
├── forwardExecutionId
├── windowExecutionId
├── selectionRecordId
├── baselineExecution
├── selectedCandidateExecution nullable
├── status
├── resultHash
├── startedAt
└── completedAt
```

------------------------------------------------------------------------

# 73. Forward Status

``` text
CREATED
RUNNING
COMPLETED
FAILED
CANCELLED
```

------------------------------------------------------------------------

# 74. Forward Baseline Always Runs

每个正常到达 FORWARD 的 Window 都运行：

``` text
Baseline StrategyVersion
over window.forwardRange
```

即使 SelectionRecord = NO_SELECTION 也运行 Baseline。

------------------------------------------------------------------------

# 75. Selected Candidate Forward

如果：

``` text
SelectionStatus = SELECTED
```

则创建：

``` text
strategyVersionId = selectedStrategyVersionId
evaluation range = window.forwardRange
```

------------------------------------------------------------------------

# 76. No Selection

如果：

``` text
NO_TRAIN_ELIGIBLE_CANDIDATE
NO_VALIDATION_ELIGIBLE_CANDIDATE
```

则：

``` text
selectedCandidateExecution = null
```

只运行 Forward Baseline。

Window 仍可 COMPLETED。

------------------------------------------------------------------------

# 77. Forward Research Conditions

Baseline 与 selected Candidate 必须使用相同：

``` text
DatasetRevision
FORWARD range
InitialPortfolioDefinition
ExecutionModel
TradingRulesRevision
RuntimeCodeRevision
Clock semantics
Signal initialization policy
MetricDefinition
EvaluatorDefinition
```

只允许 StrategyVersion/ConfigSnapshot 不同。

------------------------------------------------------------------------

# 78. Forward Portfolio Reset

FORWARD 从：

``` text
frozen InitialPortfolioDefinition
```

开始。

不得带入 TRAIN/VALIDATION：

``` text
capital
Position
Order
Fill
Signal state
```

------------------------------------------------------------------------

# 79. Forward Warm-Up

允许使用 FORWARD start 之前的历史 Kline 做 warm-up。

但：

``` text
no warm-up trading
no pre-FORWARD Position
no warm-up metric contribution
```

------------------------------------------------------------------------

# 80. Forward Is Event-Driven

复用 06C：

``` text
ReplayQspClock
ordered Kline replay
no future data
BacktestExecutionSimulator
```

不能把完整 future series 传给 Strategy Runtime。

------------------------------------------------------------------------

# 81. Forward Baseline Can Run in Parallel

SelectionRecord 冻结后：

``` text
Forward Baseline
Selected Candidate Forward
```

可 bounded parallel。

这不会影响 selection。

------------------------------------------------------------------------

# 82. Baseline-Equivalent Forward Reuse

如果 selected Candidate 与 Baseline 在正式执行定义上完全等价：

``` text
same StrategyVersion
same ConfigSnapshot
same research conditions
same range
```

则：

``` text
do not run duplicate Backtest
selected resultSource = BASELINE_REUSE
```

------------------------------------------------------------------------

# 83. Forward Baseline Failure

Forward Baseline：

``` text
Backtest FAILED
Metric system failure
Evaluator system failure
```

→ Window FAILED。

------------------------------------------------------------------------

# 84. Selected Forward Failure

有 selected Candidate，但其 Forward：

``` text
Backtest FAILED
Metric system failure
Evaluator system failure
```

→ Window FAILED。

不能解释成"策略表现差"。

------------------------------------------------------------------------

# 85. Forward Evaluator FAIL

Backtest/Metrics 正常，但 Evaluator：

``` text
FAIL
INDETERMINATE
```

ForwardExecution 仍：

``` text
COMPLETED
```

这是样本外研究事实。

------------------------------------------------------------------------

# 86. Forward Result

``` text
WalkForwardForwardResult
├── forwardResultId
├── windowExecutionId
├── selectionRecordId
├── baselineResult
├── selectedCandidateResult nullable
├── baselineComparison nullable
├── resultHash
└── createdAt
```

------------------------------------------------------------------------

# 87. Forward Strategy Result

``` text
ForwardStrategyResult
├── role
├── strategyVersionId
├── configSnapshotId
├── backtestRunId
├── resultFingerprint
├── metricSnapshotId
├── metricHash
├── evaluationResultId nullable
├── evaluationStatus nullable
├── evaluationHash nullable
├── resultSource
└── resultHash
```

`role`：

``` text
BASELINE
SELECTED_CANDIDATE
```

------------------------------------------------------------------------

# 88. Forward Baseline Comparison

selected Candidate 存在时：

``` text
Candidate Forward Metrics
vs
Baseline Forward Metrics
```

使用 06D compatible comparison。

必须确认：

``` text
same dataset
same forward range
same execution model
same initial portfolio
same metric definition
```

------------------------------------------------------------------------

# 89. Forward Result Hash

至少覆盖：

``` text
windowDefinitionHash
selectionHash
baseline forward result hash
selected candidate forward result hash if present
baseline comparison canonical facts if present
```

不包含 wall-clock duration / completion order。

------------------------------------------------------------------------

# 90. Window Result

Window COMPLETED 时冻结：

``` text
WalkForwardWindowResult
├── windowExecutionId
├── windowDefinitionHash
├── trainExperimentResultHash
├── trainAdmissionHash
├── validationBatchHash nullable
├── selectionHash
├── forwardResultHash
├── windowResultHash
└── completedAt
```

------------------------------------------------------------------------

# 91. Window Result Hash

canonical：

``` text
windowDefinitionHash
TRAIN formal result identity
trainAdmissionHash
validationBatchHash if present
selectionHash
forwardResultHash
```

→ SHA-256。

不包含 completedAt。

------------------------------------------------------------------------

# 92. Study Completion

ordered Windows 全部 COMPLETED 后：

``` text
persist WalkForwardExecutionSummary
→ calculate executionResultHash
→ Study COMPLETED
```

08B Summary 只做 execution-level 汇总，不做 OOS robustness 评价。

------------------------------------------------------------------------

# 93. WalkForwardExecutionSummary

``` text
WalkForwardExecutionSummary
├── walkForwardStudyId
├── definitionHash
├── windowPlanHash
├── executionPlanHash
├── windowCount
├── completedWindowCount
├── selectedWindowCount
├── noSelectionWindowCount
├── orderedWindowResultHashes
├── executionResultHash
└── finalizedAt
```

------------------------------------------------------------------------

# 94. No Robustness Score in 08B

Summary 不包含：

``` text
robustnessScore
stabilityScore
bestParameter
recommendedStrategy
promotionDecision
```

这些属于 08C。

------------------------------------------------------------------------

# 95. Study Execution Result Hash

对：

``` text
definitionHash
windowPlanHash
executionPlanHash
ordered windowResultHashes
```

生成 SHA-256。

不包含：

``` text
parallelism
wall-clock timestamps
machine
thread
```

------------------------------------------------------------------------

# 96. Formal Rerun

Terminal Study 不原地 restart。

重新正式运行：

``` text
CloneWalkForwardStudyForRerun
→ new Study
→ same frozen semantic inputs
→ new execution lineage
```

------------------------------------------------------------------------

# 97. Idempotent Start

重复/并发 Start：

``` text
READY → exactly one RUNNING execution plan
```

不能创建两个 active ExecutionPlan。

------------------------------------------------------------------------

# 98. One Active Window

V1 同一 Study：

``` text
at most one non-terminal WindowExecution
```

必须有数据库级保证。

------------------------------------------------------------------------

# 99. Stable Child Keys

TRAIN：

``` text
studyId + windowDefinitionHash + TRAIN
```

Validation Candidate：

``` text
studyId + windowDefinitionHash + VALIDATION + candidateDefinitionHash
```

Forward Baseline：

``` text
studyId + windowDefinitionHash + FORWARD + BASELINE
```

Forward Selected：

``` text
studyId + windowDefinitionHash + FORWARD + SELECTED + candidateDefinitionHash
```

每个正式 child key 最多一个 active/formal linkage。

------------------------------------------------------------------------

# 100. No Blind Retry

正式 child：

``` text
TRAIN Experiment
Validation Backtest
Forward Backtest
```

system failure 后不 silent replacement。

Window FAILED。

Diagnostic run 可以另建，但不能覆盖正式 lineage。

------------------------------------------------------------------------

# 101. Event Integration

消费 Public Events：

``` text
ExperimentCompletedEvent
ExperimentFailedEvent
ExperimentCancelledEvent
BacktestRunCompletedEvent
BacktestRunFailedEvent
BacktestRunCancelledEvent
```

所有 handler：

``` text
at-least-once
idempotent
```

------------------------------------------------------------------------

# 102. Correlation

必须能从 child execution 反查：

``` text
walkForwardStudyId
windowExecutionId
phase
candidateDefinitionHash nullable
role
```

建议持久化 correlation，不靠日志解析。

------------------------------------------------------------------------

# 103. Lost Event Recovery

事件丢失时：

``` text
query linked Experiment status
query linked BacktestRun status
query Metric/Evaluation existence
reconcile local state
```

------------------------------------------------------------------------

# 104. Crash Recovery

应用启动后扫描：

``` text
WalkForwardStudy.status = RUNNING
```

对每个：

``` text
load active WindowExecution
inspect child linkage
reconcile
continue first incomplete deterministic step
```

------------------------------------------------------------------------

# 105. Recovery Must Not Re-Select Differently

如果 SelectionRecord 已持久化：

``` text
reuse it
```

不得重新运行 selector 覆盖。

------------------------------------------------------------------------

# 106. Crash Before Selection Commit

Validation 已完成、SelectionRecord 未 commit：

``` text
recompute pure selection
```

由于输入冻结，结果必须相同。

------------------------------------------------------------------------

# 107. Crash After Selection Commit

Selection 已冻结但 Forward 未创建：

``` text
create Forward from existing SelectionRecord
```

不得读取新数据重新选择。

------------------------------------------------------------------------

# 108. Crash After Forward Run Creation

已有 backtestRunId：

``` text
query existing Run first
```

不得创建第二个。

------------------------------------------------------------------------

# 109. Crash After Window Result

WindowResult 已持久化但 status 未 COMPLETED：

``` text
verify hash
→ idempotently mark COMPLETED
```

------------------------------------------------------------------------

# 110. Cancellation

`CancelWalkForwardCommand`：

``` text
stop starting new phase/window work
request cancellation of active child
preserve completed facts
wait active child terminal
mark active Window CANCELLED
mark Study CANCELLED
```

------------------------------------------------------------------------

# 111. Cancellation by Phase

TRAIN：

``` text
cancel active Experiment
no Validation
```

VALIDATION：

``` text
cancel active Validation Backtests
no Selection
```

after Selection：

``` text
preserve SelectionRecord
cancel Forward child
```

------------------------------------------------------------------------

# 112. Cancellation Is Not Failure

``` text
CANCELLED ≠ FAILED
```

保留已完成 Window 与所有 immutable facts。

Cancelled Study 不 resume；需要 clone/new Study。

------------------------------------------------------------------------

# 113. Failure Categories

区分：

``` text
RESEARCH_OUTCOME
SYSTEM_EXECUTION_FAILURE
RESEARCH_INTEGRITY_FAILURE
USER_CANCELLATION
```

例如：

``` text
Evaluator FAIL = RESEARCH_OUTCOME
No eligible Candidate = RESEARCH_OUTCOME
Backtest exception = SYSTEM_EXECUTION_FAILURE
CandidateUniverse mismatch = RESEARCH_INTEGRITY_FAILURE
```

------------------------------------------------------------------------

# 114. Failure Reason Codes

建议：

``` text
WALK_FORWARD_START_PRECONDITION_FAILED
WALK_FORWARD_EXECUTION_PLAN_MISMATCH
WALK_FORWARD_WINDOW_ORDER_VIOLATION
WALK_FORWARD_CANDIDATE_UNIVERSE_MISMATCH
WALK_FORWARD_TRAIN_EXPERIMENT_FAILED
WALK_FORWARD_TRAIN_RESULT_INCOMPLETE
WALK_FORWARD_VALIDATION_BASELINE_FAILED
WALK_FORWARD_VALIDATION_CANDIDATE_FAILED
WALK_FORWARD_VALIDATION_RESULT_INCOMPLETE
WALK_FORWARD_SELECTION_DEFINITION_INVALID
WALK_FORWARD_SELECTION_INPUT_INCOMPLETE
WALK_FORWARD_SELECTION_OBJECTIVE_UNDEFINED
WALK_FORWARD_SELECTION_HASH_MISMATCH
WALK_FORWARD_FORWARD_BASELINE_FAILED
WALK_FORWARD_FORWARD_CANDIDATE_FAILED
WALK_FORWARD_FORWARD_RESULT_INCOMPLETE
WALK_FORWARD_RESEARCH_CONDITION_MISMATCH
WALK_FORWARD_CHILD_EXECUTION_DUPLICATE
WALK_FORWARD_RESULT_LINKAGE_INVALID
WALK_FORWARD_WINDOW_FINALIZATION_FAILED
WALK_FORWARD_STUDY_FINALIZATION_FAILED
WALK_FORWARD_CANCELLED
```

------------------------------------------------------------------------

# 115. No-Selection Reason Codes

研究结果：

``` text
NO_TRAIN_ELIGIBLE_CANDIDATE
NO_VALIDATION_ELIGIBLE_CANDIDATE
SELECTION_OBJECTIVE_UNDEFINED
```

如果所有 Candidate 因 objective undefined 被排除：

``` text
SelectionStatus = NO_VALIDATION_ELIGIBLE_CANDIDATE
```

并在 evidence 记录具体原因。

------------------------------------------------------------------------

# 116. Research Condition Fingerprints

每个 child execution 验证：

``` text
WalkForwardResearchConditionFingerprint
```

覆盖：

``` text
datasetRevision/hash
symbol
interval
phase range
initial portfolio
execution model hash
trading rules revision
runtime code revision
clock model
signal initialization policy
metric definition
evaluator definition
```

------------------------------------------------------------------------

# 117. CommonConditionFingerprint

不同 phase range 本来就不同。

因此建立：

``` text
CommonConditionFingerprint
```

排除：

``` text
phase range
strategy identity
```

它必须在所有：

``` text
Windows
Candidates
Phases
```

一致。

------------------------------------------------------------------------

# 118. Child Definition Validation

创建 Experiment/Backtest 后、Start 前验证：

``` text
CommonConditionFingerprint matches
phase range matches WindowPlan
strategy identity matches expected role
```

否则拒绝执行。

------------------------------------------------------------------------

# 119. Persistence --- walk_forward_execution_plan

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL UNIQUE
definition_hash VARCHAR NOT NULL
window_plan_hash VARCHAR NOT NULL
candidate_universe_hash VARCHAR NOT NULL
selection_definition_hash VARCHAR NOT NULL
runner_version VARCHAR NOT NULL
execution_plan_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 120. Persistence --- walk_forward_window_execution

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL
window_id UUID NOT NULL
window_key VARCHAR NOT NULL
window_ordinal BIGINT NOT NULL
status VARCHAR NOT NULL
train_experiment_id UUID NULL
train_admission_set_id UUID NULL
validation_batch_id UUID NULL
selection_record_id UUID NULL
forward_execution_id UUID NULL
failure_code VARCHAR NULL
failure_message TEXT NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
updated_at TIMESTAMPTZ NOT NULL
UNIQUE(walk_forward_study_id, window_id)
UNIQUE(walk_forward_study_id, window_ordinal)
```

------------------------------------------------------------------------

# 121. Persistence --- walk_forward_train_admission

``` text
id UUID PRIMARY KEY
window_execution_id UUID NOT NULL UNIQUE
train_experiment_id UUID NOT NULL UNIQUE
policy_version VARCHAR NOT NULL
admission_json JSONB NOT NULL
admission_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 122. Persistence --- walk_forward_validation_batch

``` text
id UUID PRIMARY KEY
window_execution_id UUID NOT NULL UNIQUE
status VARCHAR NOT NULL
baseline_backtest_run_id UUID NULL
baseline_metric_snapshot_id UUID NULL
baseline_evaluation_result_id UUID NULL
batch_hash VARCHAR NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 123. Persistence --- walk_forward_validation_candidate

``` text
id UUID PRIMARY KEY
validation_batch_id UUID NOT NULL
candidate_definition_hash VARCHAR NOT NULL
strategy_version_id UUID NOT NULL
config_snapshot_id UUID NOT NULL
backtest_run_id UUID NULL
metric_snapshot_id UUID NULL
evaluation_result_id UUID NULL
evaluation_status VARCHAR NULL
baseline_comparison_json JSONB NULL
result_hash VARCHAR NULL
status VARCHAR NOT NULL
failure_code VARCHAR NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
UNIQUE(validation_batch_id, candidate_definition_hash)
```

------------------------------------------------------------------------

# 124. Persistence --- walk_forward_selection_record

``` text
id UUID PRIMARY KEY
window_execution_id UUID NOT NULL UNIQUE
window_definition_hash VARCHAR NOT NULL
train_admission_set_id UUID NOT NULL
validation_batch_id UUID NULL
selection_definition_hash VARCHAR NOT NULL
status VARCHAR NOT NULL
selected_candidate_definition_hash VARCHAR NULL
selected_strategy_version_id UUID NULL
selected_config_snapshot_id UUID NULL
objective_values_json JSONB NOT NULL
comparison_trace_json JSONB NOT NULL
reason_code VARCHAR NOT NULL
selection_hash VARCHAR NOT NULL
selected_at TIMESTAMPTZ NOT NULL
```

SelectionRecord immutable。

------------------------------------------------------------------------

# 125. Persistence --- walk_forward_forward_execution

``` text
id UUID PRIMARY KEY
window_execution_id UUID NOT NULL UNIQUE
selection_record_id UUID NOT NULL UNIQUE
status VARCHAR NOT NULL
baseline_backtest_run_id UUID NULL
baseline_metric_snapshot_id UUID NULL
baseline_evaluation_result_id UUID NULL
selected_backtest_run_id UUID NULL
selected_metric_snapshot_id UUID NULL
selected_evaluation_result_id UUID NULL
selected_result_source VARCHAR NULL
result_hash VARCHAR NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 126. Persistence --- walk_forward_window_result

``` text
window_execution_id UUID PRIMARY KEY
window_definition_hash VARCHAR NOT NULL
train_experiment_result_hash VARCHAR NOT NULL
train_admission_hash VARCHAR NOT NULL
validation_batch_hash VARCHAR NULL
selection_hash VARCHAR NOT NULL
forward_result_hash VARCHAR NOT NULL
window_result_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 127. Persistence --- walk_forward_execution_summary

``` text
walk_forward_study_id UUID PRIMARY KEY
definition_hash VARCHAR NOT NULL
window_plan_hash VARCHAR NOT NULL
execution_plan_hash VARCHAR NOT NULL
window_count BIGINT NOT NULL
completed_window_count BIGINT NOT NULL
selected_window_count BIGINT NOT NULL
no_selection_window_count BIGINT NOT NULL
ordered_window_result_hashes_json JSONB NOT NULL
execution_result_hash VARCHAR NOT NULL
finalized_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 128. Formal Facts Are Not Hard Deleted

RUNNING/terminal Study 的：

``` text
ExecutionPlan
WindowExecution
TrainAdmission
ValidationResult
SelectionRecord
ForwardResult
WindowResult
ExecutionSummary
```

不得 hard delete。

------------------------------------------------------------------------

# 129. Transaction Boundaries

不要一个 transaction 包住整个 Window。

每一步：

``` text
load
validate
persist state transition
commit
invoke child execution API
```

不要持有 DB transaction 等待 Experiment/Backtest 完成。

------------------------------------------------------------------------

# 130. Selection Freeze Transaction

推荐单一 transaction：

``` text
lock WindowExecution
verify phase ready
verify no SelectionRecord
persist immutable SelectionRecord
set selection_record_id
set status = SELECTION_FROZEN
commit
```

Forward 只能读取 committed Selection。

------------------------------------------------------------------------

# 131. Concurrency Control

使用：

``` text
rowVersion
```

并在 claim/finalize 使用数据库级协调。

不能只依赖：

``` text
synchronized
ConcurrentHashMap
```

------------------------------------------------------------------------

# 132. Internal Services

建议：

``` text
WalkForwardRunner
WalkForwardWindowRunner
WalkForwardTrainOrchestrator
WalkForwardValidationOrchestrator
WalkForwardCandidateSelector
WalkForwardForwardOrchestrator
WalkForwardRecoveryService
WalkForwardFinalizer
```

避免 Giant Runner。

------------------------------------------------------------------------

# 133. Scheduler Wake-Up

优先 Application Events，辅以：

``` text
scheduled reconciliation
```

不要 tight polling。

------------------------------------------------------------------------

# 134. Backpressure

如果 Backtest capacity 满：

``` text
pending child stays pending
```

不是失败。

Selection 已冻结后等待 Forward capacity 时，Selection 不改变。

------------------------------------------------------------------------

# 135. Public API

建议：

``` text
StartWalkForwardCommand
CancelWalkForwardCommand
GetWalkForwardExecutionQuery
GetWalkForwardProgressQuery
ListWalkForwardWindowExecutionsQuery
GetWalkForwardWindowExecutionQuery
GetWalkForwardTrainAdmissionQuery
GetWalkForwardValidationBatchQuery
GetWalkForwardSelectionRecordQuery
GetWalkForwardForwardResultQuery
GetWalkForwardExecutionSummaryQuery
ReconcileWalkForwardCommand
CloneWalkForwardStudyForRerunCommand
```

------------------------------------------------------------------------

# 136. Progress

``` text
WalkForwardProgress
├── totalWindowCount
├── completedWindowCount
├── currentWindowOrdinal nullable
├── currentWindowStatus nullable
├── currentPhase
├── trainProgress nullable
├── validationTotalCandidateCount
├── validationCompletedCandidateCount
├── selectionStatus nullable
├── forwardStatus nullable
├── completionRate
└── updatedAt
```

Progress 是 operational projection，不进入 research hash。

------------------------------------------------------------------------

# 137. Application Events

建议：

``` text
WalkForwardStartedEvent
WalkForwardWindowStartedEvent
WalkForwardTrainCompletedEvent
WalkForwardTrainAdmissionFrozenEvent
WalkForwardValidationCompletedEvent
WalkForwardSelectionFrozenEvent
WalkForwardForwardCompletedEvent
WalkForwardWindowCompletedEvent
WalkForwardCompletedEvent
WalkForwardFailedEvent
WalkForwardCancelledEvent
```

事件 after commit。

------------------------------------------------------------------------

# 138. Frontend --- Run Page

至少展示：

``` text
Study status
DefinitionHash
WindowPlanHash
ExecutionPlanHash
Current Window
Current Phase
Completed / Total Windows
Candidate Universe size
Selection policy summary
ExecutionResultHash when completed
```

------------------------------------------------------------------------

# 139. Frontend --- Window Detail

展示：

``` text
TRAIN range
TRAIN Experiment link
Train admitted/excluded counts
VALIDATION range
Validation progress
Selection status
Selected Candidate
Selection objectives
Comparison trace
FORWARD range
Forward baseline link
Forward selected Backtest link
WindowResultHash
```

------------------------------------------------------------------------

# 140. Selection Explanation

UI 必须展示：

``` text
considered candidates
excluded candidates
exclusion reasons
objective values
tie-break trace
```

不能只显示 Selected Candidate。

No Selection 必须明确区别于 Error。

------------------------------------------------------------------------

# 141. SSE

可推送：

``` text
WalkForwardProgressUpdated
WalkForwardWindowUpdated
WalkForwardSelectionUpdated
WalkForwardCompleted
```

SSE 不是 Source of Truth，断线后 Query API 可重建。

------------------------------------------------------------------------

# 142. Observability

建议：

``` text
qsp_walk_forward_started_total
qsp_walk_forward_completed_total
qsp_walk_forward_failed_total
qsp_walk_forward_cancelled_total
qsp_walk_forward_window_completed_total
qsp_walk_forward_window_failed_total
qsp_walk_forward_validation_running
qsp_walk_forward_validation_candidate_completed_total
qsp_walk_forward_selection_total{status}
qsp_walk_forward_no_selection_total{reason}
qsp_walk_forward_phase_duration{phase}
```

不要用 Study/Window/Candidate/Backtest ID 作为普通 metric tag。

------------------------------------------------------------------------

# 143. Structured Logs

建议：

``` text
walkForwardStudyId
windowKey
windowOrdinal
phase
candidateDefinitionHash
childExecutionId
selectionStatus
reasonCode
```

------------------------------------------------------------------------

# 144. Test Matrix

必须至少实现以下测试。

## 144.1 Sequential Windows

Window 1 未 COMPLETED 时启动 Window 2：

``` text
rejected
```

## 144.2 TRAIN Exact Range

派生 Experiment range 必须精确等于 Window TRAIN。

## 144.3 TRAIN Candidate Universe Match

少一个/多一个 Candidate：

``` text
WALK_FORWARD_CANDIDATE_UNIVERSE_MISMATCH
Window FAILED
Study FAILED
```

## 144.4 TRAIN Admission

有 Evaluator：

``` text
PASS → ADMITTED
FAIL → EXCLUDED
INDETERMINATE → EXCLUDED
```

无 Evaluator：

``` text
all complete successful results → ADMITTED
```

## 144.5 TRAIN Candidate System Failure

CandidateExecution FAILED：

``` text
Window FAILED
```

不能当 EXCLUDED。

## 144.6 Zero Train Admission

所有 Candidate Evaluator FAIL：

``` text
Validation skipped
Selection = NO_TRAIN_ELIGIBLE_CANDIDATE
Forward baseline runs
Window COMPLETED
```

## 144.7 Validation Exact Range

只使用 Window Validation range。

## 144.8 Validation Portfolio Reset

TRAIN ending equity/Position 不进入 Validation。

## 144.9 Validation Warm-Up

Warm-up 无 TradingIntent/Order/Fill/Position。

## 144.10 Validation Bounded Parallelism

配置 4，50 Candidates：

``` text
active <= 4
```

并尊重 global Backtest limit。

## 144.11 Validation System Failure

一个 admitted Candidate Backtest FAILED：

``` text
ValidationBatch FAILED
Window FAILED
Study FAILED
no SelectionRecord
```

## 144.12 Validation Evaluator FAIL

Backtest/Metrics 完整但 Evaluator FAIL：

``` text
ValidationBatch can COMPLETED
Candidate not selectable
```

## 144.13 Selection Cannot See Forward

selector 输入结构中不存在 Forward Kline/Metric。

## 144.14 Validation Metrics Only

TRAIN Return 更高但 Validation Return 更低时，Return objective 按
Validation 选择。

## 144.15 Lexicographic Objective

``` text
1 RETURN MAXIMIZE
2 MAX_DRAWDOWN_RATE MINIMIZE
```

Return 相等时按 Drawdown。

## 144.16 Objective Priority

第一 objective 不相等时不得用第二 objective 覆盖。

## 144.17 BigDecimal Equality

`1.0` 与 `1.00` 为 tie。

## 144.18 Null Objective

null required objective：

``` text
Candidate excluded
SELECTION_OBJECTIVE_UNDEFINED
```

## 144.19 Deterministic Tie-Break

所有 objective 相等：

``` text
candidateDefinitionHash ASC
```

重复运行一致。

## 144.20 Completion Order Independence

不同 Validation completion order：

``` text
same selection
same selectionHash
```

## 144.21 Selection Freeze Before Forward

Selection commit 前创建 Forward：

``` text
rejected
```

## 144.22 Selection Immutable

Forward 开始后修改 selected Strategy：

``` text
rejected
```

## 144.23 Forward Exact Range

严格使用 Window Forward range。

## 144.24 Forward Portfolio Reset

Validation Position 不进入 Forward。

## 144.25 Forward Baseline Always Runs

No Selection 仍有 Baseline Forward。

## 144.26 Baseline Equivalent Reuse

Selected == Baseline：

``` text
one Forward Backtest
selected resultSource = BASELINE_REUSE
```

## 144.27 Forward Evaluator FAIL

Evaluator FAIL：

``` text
Forward COMPLETED
Window COMPLETED
```

## 144.28 Forward Candidate System Failure

selected Forward Backtest FAILED：

``` text
Window FAILED
Study FAILED
```

## 144.29 Forward Baseline Failure

Baseline Forward FAILED：

``` text
Window FAILED
Study FAILED
```

## 144.30 Fail-Stop

Window 3 FAILED：

``` text
Window 4 remains PENDING
```

## 144.31 Window Result Hash

只改变 completedAt：

``` text
hash unchanged
```

改变 selectionHash：

``` text
hash changed
```

## 144.32 Execution Result Hash

相同 ordered WindowResultHashes：

``` text
same hash
```

不同 completion timing：

``` text
unchanged
```

## 144.33 Start Idempotency

并发 Start：

``` text
one ExecutionPlan
one active Window
```

## 144.34 Duplicate Events

重复 Experiment/Backtest completion event 不产生重复 Admission/Result。

## 144.35 Crash Before Selection Commit

Recovery deterministic recompute，一条 SelectionRecord。

## 144.36 Crash After Selection Commit

复用 SelectionRecord，不重新选择。

## 144.37 Crash After Forward Run Creation

复用已有 backtestRunId。

## 144.38 Lost Event Recovery

Child 已完成但事件丢失，reconciliation 继续 pipeline。

## 144.39 Cancellation

覆盖 TRAIN、VALIDATION、after Selection 三种阶段。

## 144.40 Terminal Cannot Restart

COMPLETED/FAILED/CANCELLED Start 被拒绝。

## 144.41 Clone For Rerun

新 Study ID，同 semantic Definition，新 execution lineage。

## 144.42 Common Condition Fingerprint

跨 phase/window common projection 一致。

## 144.43 Research Condition Mismatch

Validation fee/execution model 被篡改：

``` text
rejected before child start
```

## 144.44 Architecture

不得访问：

``` text
backtest.internal
strategy.internal
portfolio.internal
trading.internal
market.internal
```

## 144.45 PostgreSQL Testcontainers

覆盖：

``` text
ExecutionPlan uniqueness
one active Window
optimistic locking
TrainAdmission uniqueness
Validation Candidate uniqueness
SelectionRecord uniqueness
Selection immutability
Forward linkage uniqueness
WindowResult uniqueness
ExecutionSummary uniqueness
duplicate-event idempotency
recovery
cancellation
terminal immutability
```

## 144.46 Performance

例如：

``` text
10 Windows
100 Candidates
```

验证：

``` text
Windows sequential
Validation bounded
no unbounded futures
no full Dataset loading per Candidate
stable DB paging
```

------------------------------------------------------------------------

# 145. Implementation Tasks

## Task 1 --- Add SelectionDefinition

将 08A 的 `pre-frozen selection configuration` 具体化并纳入 Definition
hash。

## Task 2 --- Implement ExecutionPlan

生成稳定：

``` text
runnerVersion
executionPlanHash
```

## Task 3 --- Implement StartWalkForward

完成 READY preflight 与：

``` text
READY → RUNNING
```

## Task 4 --- Implement Sequential Window Runner

只允许一个 active Window。

## Task 5 --- Implement TRAIN Orchestrator

派生 07A/07B ExperimentDefinition 并执行 TRAIN。

## Task 6 --- Verify Candidate Universe

校验 CandidateDefinitionHash set。

## Task 7 --- Implement TrainAdmissionSet

生成 immutable admission facts。

## Task 8 --- Implement Validation Batch

Baseline first，然后 bounded Candidate Backtests。

## Task 9 --- Implement Validation Result Pipeline

复用 Backtest / Metrics / Evaluator / BaselineComparison。

## Task 10 --- Implement Pure Candidate Selector

支持：

``` text
Validation Metric objectives
MAXIMIZE / MINIMIZE
LEXICOGRAPHIC
null exclusion
hash tie-break
```

## Task 11 --- Implement Selection Freeze

原子持久化：

``` text
SelectionRecord + SELECTION_FROZEN
```

## Task 12 --- Implement Forward Orchestrator

Selection freeze 后执行 Baseline + selected Candidate。

## Task 13 --- Implement Baseline Reuse

selected 与 Baseline 等价时复用。

## Task 14 --- Implement Window Result

生成 `windowResultHash`。

## Task 15 --- Implement Study Finalization

生成：

``` text
WalkForwardExecutionSummary
executionResultHash
```

## Task 16 --- Implement Cancellation

按 phase 取消 active child。

## Task 17 --- Implement Recovery

覆盖 lost events / crash boundaries。

## Task 18 --- Implement Persistence

Flyway + jOOQ：

``` text
walk_forward_execution_plan
walk_forward_window_execution
walk_forward_train_admission
walk_forward_validation_batch
walk_forward_validation_candidate
walk_forward_selection_record
walk_forward_forward_execution
walk_forward_window_result
walk_forward_execution_summary
```

## Task 19 --- Implement Public API

Start / Cancel / Progress / Window / Selection / Forward / Summary /
Reconcile / Clone。

## Task 20 --- Implement Frontend Projection

Run progress、Window detail、Selection explanation、Forward links。

## Task 21 --- Add Tests

完成 144 节全部测试。

------------------------------------------------------------------------

# 146. Acceptance Criteria

完成本规格后必须满足：

1.  WalkForwardStudy 只有 READY 可以 Start。
2.  Start 前验证 DefinitionHash。
3.  Start 前验证 WindowPlanHash。
4.  Start 前验证 CandidateUniverseHash。
5.  Start 前验证 SelectionDefinitionHash。
6.  Start 前验证 Dataset READY/hash。
7.  Start 前验证 RuntimeCodeRevision。
8.  Start 只创建一个 ExecutionPlan。
9.  ExecutionPlan immutable。
10. ExecutionPlan 有 runnerVersion 和 deterministic hash。
11. Windows 按 ordinal 顺序执行。
12. V1 不并行不同 Window。
13. 同 Study 至多一个 active Window。
14. Window terminal 后不可重启。
15. previous COMPLETED 才能启动 next Window。
16. Window FAILED 后 Study fail-stop。
17. No Selection 是研究结果，不是 system failure。
18. SelectionDefinition 在 READY 前冻结。
19. SelectionDefinition 进入 WalkForward identity。
20. TRAIN 使用 07A/07B Experiment。
21. TRAIN 不重新实现
    ParameterSpace/Candidate/Backtest/Metrics/Evaluator。
22. TRAIN range 精确匹配 Window。
23. TRAIN research conditions 匹配 frozen template。
24. TRAIN Warm-Up 不交易、不进入 Metrics。
25. TRAIN Candidate set 与 CandidateUniverse 一致。
26. CandidateUniverse mismatch 导致 Study FAILED。
27. TRAIN Candidate system failure 不可伪装成 EXCLUDED。
28. Evaluator FAIL/INDETERMINATE 是完整研究事实。
29. 有 Evaluator 时 TRAIN PASS 才 admitted。
30. 无 Evaluator时完整成功 Candidate admitted。
31. TrainAdmissionSet immutable 且有 hash。
32. Zero admitted Candidate 合法。
33. Zero admitted 时跳过 Validation candidates。
34. Zero admitted 时冻结 No-Selection。
35. Zero admitted 时 Forward Baseline 仍执行。
36. VALIDATION 不生成/变更 Candidate。
37. VALIDATION 只执行 admitted Candidate。
38. Validation Baseline 使用 frozen Baseline。
39. Validation Baseline 先成功。
40. Validation range 精确匹配 Window。
41. Validation Portfolio 独立重置。
42. TRAIN state 不进入 Validation。
43. Validation Warm-Up 不交易。
44. Validation Candidate runtime state 独立。
45. Validation bounded parallel。
46. Validation 同时尊重 global Backtest limit。
47. Validation system failure 导致 Study FAILED。
48. Validation Evaluator FAIL/INDETERMINATE 不等于 system failure。
49. ValidationCandidateResult immutable 且有 hash。
50. Selection 只能读取 TRAIN/VALIDATION facts。
51. Selection 不可读取 FORWARD/later Window 数据。
52. Selector 不调用 AI/Binance/DB/wall clock/random。
53. Selector 是 pure deterministic service。
54. Candidate 必须 TRAIN admitted 才可 selectable。
55. Candidate 必须有完整 Validation result。
56. 有 Evaluator时 Validation PASS 才 selectable。
57. Selection objectives 至少一个。
58. Objectives 使用 typed MetricKey。
59. V1 objectives 只使用 Validation Metrics。
60. V1 不使用 weighted magic score。
61. V1 comparison = LEXICOGRAPHIC。
62. 支持 MAXIMIZE/MINIMIZE。
63. BigDecimal equality 使用 compareTo。
64. null objective 不当 0。
65. null objective Candidate 被排除。
66. 全 objective tie 时 hash ASC。
67. DB order/completion order 不影响 Selection。
68. SelectionDecision 有 structured comparison trace。
69. SelectionRecord immutable 且有 hash。
70. SelectionRecord 必须在 Forward 前 commit。
71. Forward 不能在 Selection freeze 前创建。
72. Forward 开始后不能改 Selected Candidate。
73. Selected 不表示 Champion。
74. Forward Baseline 每个正常 Window 都执行。
75. No Selection Window 也执行 Forward Baseline。
76. Selected Candidate 存在时执行 Forward Candidate。
77. Forward range 精确匹配 Window。
78. Forward Baseline/Candidate research conditions 相同。
79. Forward Portfolio 独立重置。
80. TRAIN/Validation state 不进入 Forward。
81. Forward Warm-Up 不交易。
82. Forward 使用 06C replay/no-look-ahead。
83. Selection freeze 后 Forward 两个角色可 bounded parallel。
84. Baseline-equivalent selected Candidate 可复用 Baseline。
85. Reuse 明确标记 resultSource。
86. Forward Baseline system failure 导致 Study FAILED。
87. Forward Candidate system failure 导致 Study FAILED。
88. Forward Evaluator FAIL/INDETERMINATE 仍可 COMPLETED。
89. ForwardResult immutable 且有 hash。
90. Forward comparison 验证 compatibility。
91. WindowResult immutable 且有 hash。
92. WindowResultHash 不包含 operational timestamp。
93. 所有 Window COMPLETED 后 Study 才 COMPLETED。
94. ExecutionSummary immutable。
95. 08B Summary 不包含 robustness/promotion。
96. ExecutionResultHash deterministic 且按 Window ordinal。
97. Wall-clock/parallelism 不进入 research hash。
98. Terminal Study 不原地 rerun。
99. Rerun 使用 clone/new Study。
100. Start 幂等。
101. Child formal linkage 有稳定唯一业务键。
102. Child system failure 不 blind retry。
103. Diagnostic run 不覆盖正式 lineage。
104. Experiment/Backtest events 按 at-least-once 幂等处理。
105. Child execution 可反查 Study/Window/Phase。
106. Lost events 可 reconciliation。
107. RUNNING Study 可 crash recovery。
108. Recovery 不重复创建 child。
109. 已有 SelectionRecord 时不重新选择。
110. Selection commit 前 crash 可 deterministic recompute。
111. Selection commit 后 crash 必须复用。
112. Forward child 已创建时 recovery 复用 backtestRunId。
113. WindowResult finalization 幂等。
114. Cancel 停止新 phase/window。
115. Cancel TRAIN/Validation/Forward 能正确传播。
116. Cancel after Selection 保留 SelectionRecord。
117. CANCELLED 不等于 FAILED。
118. Cancelled Study 不 resume。
119. Research outcome 与 system failure 分离。
120. No Selection/system failure 都有 structured reason。
121. CommonConditionFingerprint 可计算。
122. Common conditions 跨 phase/window 一致。
123. Phase range 是允许变化项。
124. Child Start 前验证 research conditions。
125. ExecutionPlan 持久化。
126. WindowExecution 持久化。
127. TrainAdmission 持久化。
128. ValidationBatch/Candidate 持久化。
129. SelectionRecord 持久化。
130. ForwardExecution 持久化。
131. WindowResult 持久化。
132. ExecutionSummary 持久化。
133. 正式执行事实不 hard delete。
134. 不用 giant transaction 包住整个 Window。
135. 不持有 DB transaction 等待 child execution。
136. Selection freeze 原子。
137. Forward 只读取 committed Selection。
138. WindowExecution 使用 optimistic locking。
139. 唯一性依赖数据库，不仅 JVM lock。
140. Runner 按职责拆分。
141. Scheduler 不 tight polling。
142. Backpressure 不视为 failure。
143. Public API 不暴露 internal repository。
144. Progress 可查询且不进入 research hash。
145. Application Events after commit。
146. SSE 不是 Source of Truth。
147. UI 可解释 admission/selection/tie-break。
148. UI 区分 No Selection 与 Error。
149. Micrometer 避免高基数 ID tags。
150. 144 节全部测试通过。
151. PostgreSQL Testcontainers 通过。
152. Spring Modulith / ArchUnit boundary tests 通过。
153. bounded-resource performance test 通过。
154. `mvn test` 通过。
155. `mvn verify` 通过。

------------------------------------------------------------------------

# 147. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

WalkForward Runner:
- runnerVersion:
- executionPlanHash:
- sequential window policy:

Window lifecycle:
- ...

SelectionDefinition:
- selectionVersion:
- objectives:
- comparisonPolicy:
- nullObjectivePolicy:
- tieBreakPolicy:
- selectionDefinitionHash:

TRAIN:
- Experiment integration:
- range:
- CandidateUniverse verification:
- TrainAdmission policy:
- admissionHash:

VALIDATION:
- baseline:
- admitted candidate count:
- bounded parallelism:
- result hashing:
- failure semantics:

Selection:
- eligible candidate count:
- selected candidate:
- selection status:
- comparison trace:
- selectionHash:
- freeze transaction:

FORWARD:
- baseline execution:
- selected execution:
- baseline reuse:
- range:
- portfolio reset:
- resultHash:

Window Result:
- windowResultHash:

Study Finalization:
- completed windows:
- no-selection windows:
- executionResultHash:

No-look-ahead enforcement:
- ...

Research condition fingerprints:
- ...

Cancellation:
- ...

Crash recovery:
- ...

Persistence:
- ...

Public API:
- ...

Frontend/SSE:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred to 08C:
- cross-window Forward aggregation
- OOS equity/return aggregation
- coverage semantics for no-selection windows
- stability metrics
- parameter stability
- robustness evaluation
- Walk-Forward aggregate research summary

Deferred to Shadow:
- selected Challenger shadow execution
- Champion vs Challenger real-market comparison

Deferred to Evolution:
- adaptive Candidate mutation
- multi-generation selection
- automatic promotion gates

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 148. Final Constraint

Walk-Forward Runner 必须始终执行：

``` text
Window N:
    TRAIN
    → immutable TrainAdmissionSet
    → VALIDATION
    → immutable SelectionRecord
    → FORWARD
    → immutable WindowResult

then and only then:

Window N+1
```

严格禁止：

``` text
FORWARD result
→ change current Window selection

FORWARD result
→ modify Candidate Universe inside same Study

later Window result
→ alter earlier SelectionRecord

system-failed Candidate
→ silently treat as evaluator FAIL

Validation completion order
→ influence selected Candidate
```

V1 selection 固定为：

``` text
TRAIN:
    evaluator PASS admission when evaluator exists

VALIDATION:
    evaluate admitted frozen Candidates

SELECTION:
    Validation Metrics only
    typed objectives
    lexicographic comparison
    null objective excludes Candidate
    candidateDefinitionHash deterministic tie-break

FORWARD:
    only after SelectionRecord commit
```

同时：

``` text
Evaluator FAIL ≠ system failure
No eligible Candidate ≠ system failure
Selected Candidate ≠ Champion
Forward PASS ≠ production promotion
```

最终可复现链路：

``` text
WalkForwardDefinitionHash
+ WindowPlanHash
+ CandidateUniverseHash
+ SelectionDefinitionHash
+ RunnerVersion
→ ordered Window executions
→ immutable SelectionRecords
→ immutable Forward Results
→ ordered WindowResultHashes
→ WalkForward ExecutionResultHash
```

只有当这条链路能够在 crash、duplicate event、不同 Candidate completion
order、不同 bounded parallelism 下保持相同研究语义，QSP
才能进入下一层：对所有 FORWARD 样本外结果做跨 Window 聚合与 Robustness
Evaluation。
