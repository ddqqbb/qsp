# QSP-07B Experiment Runner 与 Candidate Evaluation v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `experiment` / `backtest` integration\
> **Capability**: Experiment Runner / Candidate Backtest Orchestration /
> Candidate Evaluation\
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
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

本文件定义 QSP Experiment 的正式执行编排层。

07A 已建立：

``` text
Frozen ExperimentDefinition
→ Deterministic Candidate Set
→ immutable Candidate StrategyVersions
```

07B 在此基础上建立：

``` text
Experiment READY
→ Baseline Backtest
→ Baseline Metrics
→ Candidate Backtests
→ Candidate Metrics
→ Candidate Evaluations
→ Baseline-relative factual comparison
→ Experiment Result Summary
→ Experiment COMPLETED
```

核心目标：

> **同一个冻结 ExperimentDefinition，不论 Candidate
> 串行还是并行执行，都必须得到同一组 Candidate 研究结果。**

------------------------------------------------------------------------

# 2. Core Principles

Experiment Runner 必须遵守：

``` text
Orchestration ≠ Strategy Logic
Orchestration ≠ Backtest Logic
Orchestration ≠ Metric Logic
Orchestration ≠ Evaluator Logic
```

Runner 只负责：

``` text
plan
schedule
observe
correlate
aggregate
finalize
```

不得重新实现 Strategy Runtime、Backtest、PnL、Metrics 或 Evaluator。

------------------------------------------------------------------------

# 3. Scope

本规格正式定义：

``` text
Experiment execution lifecycle
ExperimentRunPlan
Baseline execution
Candidate execution
BacktestRun creation
bounded parallelism
candidate isolation
idempotent scheduling
failure semantics
cancellation
baseline-equivalent reuse
metric/evaluation pipeline
candidate result model
baseline comparison
experiment result summary
experiment result hash
progress
persistence
events
public API
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

本规格不定义：

``` text
Candidate ranking
best/winner selection
automatic Champion promotion
Pareto optimization
Walk-Forward
Shadow execution
Live trading
Bayesian optimization
genetic algorithms
AI candidate mutation
distributed queue infrastructure
Kafka
microservices
```

V1 保持 Modular Monolith。

------------------------------------------------------------------------

# 5. Experiment Is One Formal Execution

V1 一个 `Experiment` 对应一份冻结定义和一次正式执行生命周期。

沿用 07A 状态：

``` text
DRAFT
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

`COMPLETED / FAILED / CANCELLED` 均为 terminal。

不得：

``` text
COMPLETED → RUNNING
FAILED → RUNNING
CANCELLED → RUNNING
```

若需重新正式执行：

``` text
clone frozen ExperimentDefinition
→ new Experiment
→ new experimentId
```

这样不会覆盖旧研究事实。

------------------------------------------------------------------------

# 6. ExperimentRunPlan

Experiment 启动时生成不可变：

``` text
ExperimentRunPlan
├── experimentId
├── experimentDefinitionHash
├── baselineWorkItem
├── candidateWorkItems
├── candidateCount
├── runnerVersion
├── planHash
└── createdAt
```

建议：

``` text
runnerVersion = EXPERIMENT_RUNNER_V1
```

未来编排语义改变必须使用新版本。

------------------------------------------------------------------------

# 7. Work Item

``` text
ExperimentWorkItem
├── workItemId
├── experimentId
├── role
├── candidateId nullable
├── candidateKey nullable
├── candidateOrdinal
├── strategyVersionId
├── strategyConfigSnapshotId
├── baselineEquivalent
└── workKey
```

`role`：

``` text
BASELINE
CANDIDATE
```

稳定业务键：

``` text
BASELINE:
experimentId + BASELINE

CANDIDATE:
experimentId + CANDIDATE + experimentCandidateId
```

数据库必须唯一。

------------------------------------------------------------------------

# 8. Stable Ordering

RunPlan 中 Candidate 按：

``` text
candidateOrdinal ascending
```

固定。

Baseline 建议：

``` text
candidateOrdinal = 0
```

普通 Candidate：

``` text
1..N
```

该顺序用于 planning、progress、stable reporting 与
hashing；实际完成顺序可以不同。

------------------------------------------------------------------------

# 9. Plan Hash

`planHash` 至少覆盖：

``` text
experimentDefinitionHash
runnerVersion
baseline work identity
ordered candidate work identities
candidateDefinitionHashes
strategyVersionIds
```

不得包含：

``` text
createdAt
workItem UUID
thread identity
```

------------------------------------------------------------------------

# 10. Start Preconditions

`StartExperimentCommand` 仅允许：

``` text
status = READY
```

启动前重新确认：

``` text
ExperimentDefinition immutable
definitionHash matches
RunPlan valid
Baseline StrategyVersion immutable
all runnable Candidate StrategyVersions immutable
Dataset READY
ExecutionModel resolvable
EvaluatorDefinition resolvable
RuntimeCodeRevision compatible
```

只有：

``` text
generationStatus = MATERIALIZED
validationStatus = VALID
derivedStrategyVersionId != null
```

的 Candidate 可进入执行计划。

以下不创建 BacktestRun：

``` text
PRUNED
INVALID
unmaterialized
```

但仍保留研究审计事实。

------------------------------------------------------------------------

# 11. Formal Execution Phases

V1 正式顺序：

``` text
Phase 1: Baseline
Phase 2: Candidates
Phase 3: Finalization
```

Baseline 必须先成功产生：

``` text
Backtest COMPLETED
MetricSnapshot
```

之后才调度普通 Candidate。

原因：

``` text
baseline invalid → avoid wasting candidate resources
baseline metrics → stable comparison reference
```

------------------------------------------------------------------------

# 12. Baseline Backtest Definition

Baseline Backtest 必须继承 ExperimentDefinition：

``` text
baselineStrategyVersionId
baselineConfigSnapshotId
datasetRevisionId
symbol
interval
evaluationStartTime
evaluationEndTime
initialPortfolioDefinition
executionModelSnapshotId
symbolTradingRulesRevision
runtimeCodeRevision
```

Warm-Up 由 06C / Strategy Indicator Requirements 正式解析。

Experiment Runner 不自行建立第二套 Warm-Up 算法。

------------------------------------------------------------------------

# 13. Backtest Module Boundary

Runner 只能调用 Backtest Public API，例如：

``` text
CreateBacktestRun
ValidateBacktestRun
StartBacktestRun
CancelBacktestRun
GetBacktestRun
```

禁止直接访问：

``` text
backtest.internal.BacktestRunner
backtest.internal repository
```

------------------------------------------------------------------------

# 14. Baseline Pipeline

正式流程：

``` text
create baseline BacktestRun
→ execute
→ BacktestRun COMPLETED
→ verify ResultFingerprint
→ calculate Metrics
→ optional Evaluator evaluation
→ persist immutable BaselineResult
```

如果 ExperimentDefinition 有 `evaluatorDefinitionId`，Baseline
也使用相同 Evaluator。

Baseline Evaluator 返回：

``` text
PASS
FAIL
INDETERMINATE
```

都不阻止 Candidate phase。

Evaluator 结果只是研究事实，不是 Baseline execution gate。

------------------------------------------------------------------------

# 15. Baseline Fatal Conditions

以下阻止 Candidate phase，并使 Experiment `FAILED`：

``` text
Baseline Backtest FAILED
Baseline Backtest unexpectedly CANCELLED
Baseline Metric calculation failed
Baseline result facts inconsistent
Baseline ResultFingerprint missing
Definition/research-condition invariant broken
```

------------------------------------------------------------------------

# 16. Candidate Backtest Projection

每个 Candidate Backtest 与 Baseline 必须保持相同：

``` text
datasetRevision
symbol
interval
evaluation range
initial portfolio
execution model
trading rules revision
runtime code revision
clock semantics
signal initialization policy
metric definition version
```

只替换：

``` text
strategyVersionId
strategyConfigSnapshotId
```

------------------------------------------------------------------------

# 17. ResearchConditionFingerprint

建议建立：

``` text
ResearchConditionFingerprint
```

覆盖：

``` text
dataset revision/hash
symbol
interval
evaluation range
initial portfolio
execution model hash
trading rules revision
runtime code revision
clock model
signal initialization policy
metric definition version
```

每个 Candidate Backtest 创建后验证：

``` text
candidateResearchConditionFingerprint
=
experimentResearchConditionFingerprint
```

否则在 Backtest start 前失败：

``` text
EXPERIMENT_RESEARCH_CONDITION_MISMATCH
```

不同 StrategyVersion 导致不同完整 `BacktestRunDefinition.definitionHash`
是正常的；必须相同的是 research-condition projection。

------------------------------------------------------------------------

# 18. Baseline-Equivalent Candidate

07A 已允许：

``` text
baselineEquivalent = true
derivedStrategyVersionId = baselineStrategyVersionId
```

V1 不重复执行完全相同 Backtest。

该 Candidate：

``` text
executionStatus = REUSED_BASELINE
resultSource = BASELINE_REUSE
backtestRunId = baselineBacktestRunId
metricSnapshotId = baselineMetricSnapshotId
evaluationResultId = baselineEvaluationResultId
```

必须显式标记 reuse，不能伪装成独立执行。

------------------------------------------------------------------------

# 19. Candidate Definition vs Execution

07A 的 `ExperimentCandidate` 是 immutable research definition。

07B 新增 mutable orchestration record：

``` text
ExperimentCandidateExecution
├── candidateExecutionId
├── experimentId
├── experimentCandidateId
├── workItemId
├── status
├── resultSource
├── backtestRunId nullable
├── metricSnapshotId nullable
├── evaluationResultId nullable
├── failureCode nullable
├── failureMessage nullable
├── startedAt nullable
├── completedAt nullable
├── rowVersion
└── updatedAt
```

不要把执行状态写回 Candidate Definition。

------------------------------------------------------------------------

# 20. Candidate Execution Status

建议：

``` text
PENDING
QUEUED
BACKTEST_RUNNING
BACKTEST_COMPLETED
METRICS_COMPLETED
EVALUATED
REUSED_BASELINE
FAILED
CANCELLED
```

Terminal：

``` text
EVALUATED
REUSED_BASELINE
FAILED
CANCELLED
```

状态必须单调，禁止：

``` text
EVALUATED → BACKTEST_RUNNING
FAILED → QUEUED
REUSED_BASELINE → RUNNING
```

------------------------------------------------------------------------

# 21. Evaluation Status Is Not Execution Status

若 Evaluator 返回：

``` text
FAIL
```

CandidateExecution 仍：

``` text
EVALUATED
```

若 Evaluator 返回：

``` text
INDETERMINATE
```

CandidateExecution 也仍：

``` text
EVALUATED
```

`FAILED` 仅用于：

``` text
Backtest system failure
Metric post-processing failure
Evaluator system failure
research-condition invariant violation
unexpected orchestration failure
```

------------------------------------------------------------------------

# 22. Candidate Failure Isolation

默认：

``` text
one Candidate FAILED
≠ Experiment FAILED
```

Runner 继续其它 Candidate。

当：

``` text
Baseline pipeline succeeded
all runnable Candidate work reached terminal state
final summary persisted
```

Experiment 可以 `COMPLETED`，即使部分 Candidate `FAILED`。

`COMPLETED` 的含义是：

> 编排已经形成一致、可审计的 terminal result set。

它不表示发现了成功策略。

------------------------------------------------------------------------

# 23. Experiment-Level FAILED

V1 `FAILED` 用于 Experiment 级失败：

``` text
Baseline pipeline failure
RunPlan corruption
Definition hash mismatch
global orchestration invariant violation
persistent infrastructure failure preventing consistent finalization
duplicate active-run invariant broken
result linkage corruption
```

不要因为某 Candidate Evaluator `FAIL` 而将 Experiment 标记 FAILED。

------------------------------------------------------------------------

# 24. No Winner Semantics

V1 不定义：

``` text
WINNER
BEST
TOP
SELECTED_FOR_CHAMPION
```

也不在 ResultSummary 中保存：

``` text
bestCandidateId
winnerCandidateId
topScore
```

Candidate selection、robustness 与 promotion 属于后续研究能力。

------------------------------------------------------------------------

# 25. Bounded Parallelism

Candidate phase 允许不同 Candidate 并行 Backtest。

配置：

``` text
qsp.experiment.max-parallel-candidate-runs
```

同时必须尊重 06C 全局：

``` text
qsp.backtest.max-concurrent-runs
```

有效并发量不能超过两者共同允许范围。

禁止一次创建大量：

``` text
unbounded CompletableFuture
unbounded virtual-thread tasks
unbounded platform threads
```

------------------------------------------------------------------------

# 26. Candidate Scheduler

建议：

``` text
ExperimentCandidateScheduler
```

每次只领取 bounded 数量 WorkItem。

默认领取顺序：

``` text
candidateOrdinal ascending
```

Candidate C000010 可以先于 C000002 完成；这不能改变 identity、report
ordering 或 result hash。

------------------------------------------------------------------------

# 27. Backpressure

如果全局 Backtest capacity 已满：

Candidate 保持：

``` text
PENDING / QUEUED
```

等待后续调度。

这不是业务失败。

等待 capacity 时不得 tight busy loop；使用：

``` text
completion events
+
bounded scheduled reconciliation
```

------------------------------------------------------------------------

# 28. Runtime Isolation

每个 Candidate 必须拥有独立：

``` text
BacktestRun
ReplayQspClock
Signal State
Portfolio
Position state
Order/Fill state
mutable Indicator state
Execution Simulator state
random seed scope
```

严禁共享 mutable runtime object。

可共享 immutable：

``` text
HistoricalDatasetRevision
Strategy definitions
ExecutionModelSnapshot
TradingRulesRevision
```

所有 replay/run-scoped mutable persistence 至少按：

``` text
backtestRunId
```

隔离。

------------------------------------------------------------------------

# 29. Work Claim

同一 WorkItem：

``` text
at most one active BacktestRun
```

建议使用数据库协调：

``` text
optimistic locking
```

或：

``` text
SELECT ... FOR UPDATE SKIP LOCKED
```

根据实现选择一种。

`Java synchronized` 不能作为唯一调度锁。

------------------------------------------------------------------------

# 30. Retry Semantics

V1 一个 Candidate WorkItem 默认只创建一个正式 Backtest attempt。

若 BacktestRun 失败：

``` text
CandidateExecution = FAILED
```

Runner 不 blind retry。

原因：确定性 Backtest 失败可能来自代码、数据或 invariant 问题，无条件
retry 可能浪费资源并隐藏缺陷。

诊断可使用 06C：

``` text
RerunBacktestCommand
```

但诊断 Run 不自动替换原 Experiment Candidate Result。

需要正式重新研究时：

``` text
CloneExperiment
→ new Experiment
```

------------------------------------------------------------------------

# 31. Backtest Event Integration

推荐消费 Public Application Events：

``` text
BacktestRunCompletedEvent
BacktestRunFailedEvent
BacktestRunCancelledEvent
```

同时提供 query-based reconciliation 作为恢复机制。

事件按：

``` text
at-least-once
```

处理，因此 handler 必须幂等。

必须能从：

``` text
backtestRunId
```

找到：

``` text
experimentId
workItemId
candidateExecutionId
role
```

重复/旧事件不能回退状态。

------------------------------------------------------------------------

# 32. Candidate Completion Pipeline

普通 Candidate：

``` text
BacktestRun COMPLETED
→ verify ResultFingerprint
→ calculate BacktestMetricSnapshot
→ run BacktestEvaluator
→ calculate baseline comparison
→ persist CandidateResult
→ mark CandidateExecution EVALUATED
```

Metrics 必须调用 06D Public API。

Experiment 不重新计算：

``` text
Net PnL
Return
Drawdown
Win Rate
Profit Factor
```

Evaluator 必须使用 ExperimentDefinition 冻结的：

``` text
evaluatorDefinitionId
```

------------------------------------------------------------------------

# 33. Candidate Result

建议：

``` text
ExperimentCandidateResult
├── candidateResultId
├── experimentId
├── experimentCandidateId
├── candidateExecutionId
├── strategyVersionId
├── backtestRunId
├── resultFingerprint
├── metricSnapshotId
├── metricHash
├── evaluationResultId
├── evaluationStatus
├── evaluationHash
├── baselineComparison
├── resultSource
├── resultHash
└── createdAt
```

一旦 CandidateExecution 为：

``` text
EVALUATED
REUSED_BASELINE
```

对应 Result immutable。

------------------------------------------------------------------------

# 34. Candidate Result Hash

至少覆盖：

``` text
candidateDefinitionHash
strategyVersionId
Backtest resultFingerprint
metricHash
evaluationHash
baselineComparison canonical facts
resultSource
```

不包含：

``` text
createdAt
startedAt
completedAt
thread
worker
completion order
```

------------------------------------------------------------------------

# 35. Baseline Result

建议：

``` text
ExperimentBaselineResult
├── experimentId
├── strategyVersionId
├── backtestRunId
├── resultFingerprint
├── metricSnapshotId
├── metricHash
├── evaluationResultId nullable
├── evaluationHash nullable
└── resultHash
```

Baseline 成功后 immutable，Candidate phase 不允许替换。

------------------------------------------------------------------------

# 36. Baseline Comparison

07B 生成 factual comparison：

``` text
Candidate Metrics
vs
Baseline Metrics
```

必须复用 06D compatibility semantics。

正常 Experiment Candidate 应：

``` text
COMPATIBLE
```

若出现：

``` text
INCOMPATIBLE
```

说明 research-condition invariant 被破坏，CandidateExecution 失败。

------------------------------------------------------------------------

# 37. BaselineComparison Model

建议：

``` text
BaselineComparison
├── compatibility
├── netPnLDelta
├── returnDelta
├── maxDrawdownRateDelta
├── tradeCountDelta
├── profitFactorDelta nullable
├── maximumCapitalUtilizationDelta
├── longestNoCapitalDurationDelta
└── metricDefinitionVersion
```

例如：

``` text
returnDelta = candidateReturn - baselineReturn
```

只是数学差异，不自动产生 winner/better 结论。

若任一相关 Metric 为 `null`：

``` text
delta = null
```

不能用 0 替代。

------------------------------------------------------------------------

# 38. Result Query Ordering

Candidate Result API 默认：

``` text
candidateOrdinal ascending
```

而不是默认：

``` text
Return descending
```

可以允许用户显式按某个 Metric 排序浏览，但 07B 不自动生成综合排名。

------------------------------------------------------------------------

# 39. Experiment Progress

建议：

``` text
ExperimentProgress
├── totalRunnableCandidates
├── pendingCount
├── queuedCount
├── runningCount
├── evaluatedCount
├── reusedBaselineCount
├── failedCount
├── cancelledCount
├── completedWorkCount
├── completionRate
└── updatedAt
```

Denominator 使用：

``` text
runnable/materialized Candidate count
```

不包含：

``` text
PRUNED
INVALID
```

Baseline progress 单独展示：

``` text
NOT_STARTED
RUNNING
COMPLETED
FAILED
```

Progress 是 operational projection，不进入 ResultHash。

------------------------------------------------------------------------

# 40. Cancellation

提供：

``` text
CancelExperimentCommand
```

语义：

``` text
stop scheduling new Candidate WorkItems
request cancellation of active BacktestRuns
preserve completed Candidate Results
wait until active work reaches terminal
finalize Experiment as CANCELLED
```

Cancellation 是 best effort。

如果 Backtest 恰好完成，其 Result 可保留。

未启动 Candidate 转：

``` text
CANCELLED
```

且不创建新的 BacktestRun。

Cancelled Experiment 不 resume；需要继续时 clone/new Experiment。

------------------------------------------------------------------------

# 41. Experiment Finalization

所有 runnable Candidate terminal 后：

``` text
build ExperimentResultSummary
→ calculate ExperimentResultHash
→ persist atomically
→ status COMPLETED
```

建议：

``` text
ExperimentResultSummary
├── experimentId
├── experimentDefinitionHash
├── planHash
├── baselineResultHash
├── totalCandidateCount
├── runnableCandidateCount
├── prunedCandidateCount
├── invalidCandidateCount
├── evaluatedCandidateCount
├── reusedBaselineCount
├── failedCandidateCount
├── cancelledCandidateCount
├── evaluatorPassCount
├── evaluatorFailCount
├── evaluatorIndeterminateCount
├── experimentResultHash
└── finalizedAt
```

------------------------------------------------------------------------

# 42. Experiment Result Hash

对 canonical：

``` text
experimentDefinitionHash
planHash
baselineResultHash
ordered Candidate terminal result descriptors
```

生成：

``` text
SHA-256
```

Candidate terminal descriptor 按：

``` text
candidateOrdinal
```

排序，至少包含：

``` text
candidateDefinitionHash
execution terminal status
candidateResultHash if success/reuse
failureCode if failed
```

不得包含：

``` text
completion order
wall-clock duration
scheduler timing
parallelism setting
```

------------------------------------------------------------------------

# 43. Parallel Determinism

同一 ExperimentDefinition：

``` text
maxParallelCandidateRuns = 1
```

与：

``` text
maxParallelCandidateRuns = 8
```

在相同代码/输入且所有 Backtest 成功时，应得到相同：

``` text
Candidate research result hashes
ExperimentResultHash
```

并发只改变 wall-clock time，不改变研究语义。

------------------------------------------------------------------------

# 44. Completion Semantics

如果所有 Candidate Evaluator 都：

``` text
FAIL
```

Experiment 仍可：

``` text
COMPLETED
```

如果全部：

``` text
INDETERMINATE
```

也仍可 `COMPLETED`。

如果 Baseline 成功，但所有 Candidate 因 Candidate-level system execution
failure 终止，V1 仍可形成：

``` text
COMPLETED
evaluatedCandidateCount = 0
failedCandidateCount = N
```

因为 orchestration 已形成一致 terminal set。

只有 Experiment-level fatal invariant/system failure 才使用 `FAILED`。

------------------------------------------------------------------------

# 45. Failure Codes

建议：

``` text
EXPERIMENT_BASELINE_BACKTEST_FAILED
EXPERIMENT_BASELINE_METRICS_FAILED
EXPERIMENT_DEFINITION_MISMATCH
EXPERIMENT_PLAN_CORRUPTED
EXPERIMENT_RESEARCH_CONDITION_MISMATCH
EXPERIMENT_DUPLICATE_ACTIVE_RUN
EXPERIMENT_CANDIDATE_BACKTEST_FAILED
EXPERIMENT_CANDIDATE_METRICS_FAILED
EXPERIMENT_CANDIDATE_EVALUATION_FAILED
EXPERIMENT_RESULT_LINKAGE_INVALID
EXPERIMENT_FINALIZATION_FAILED
EXPERIMENT_CANCELLED
```

Failure evidence 保存：

``` text
experimentId
workItemId
candidateId
candidateKey
backtestRunId
phase
reasonCode
causeType
```

完整 stack trace 只进入日志。

------------------------------------------------------------------------

# 46. Persistence --- experiment_run_plan

建议：

``` text
experiment_run_plan
```

字段：

``` text
id UUID PK
experiment_id UUID NOT NULL UNIQUE
experiment_definition_hash VARCHAR NOT NULL
runner_version VARCHAR NOT NULL
plan_hash VARCHAR NOT NULL
candidate_count BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 47. Persistence --- experiment_work_item

``` text
id UUID PK
experiment_id UUID NOT NULL
role VARCHAR NOT NULL
experiment_candidate_id UUID NULL
candidate_key VARCHAR NULL
candidate_ordinal BIGINT NOT NULL
strategy_version_id UUID NOT NULL
strategy_config_snapshot_id UUID NOT NULL
baseline_equivalent BOOLEAN NOT NULL
work_key VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
UNIQUE(experiment_id, work_key)
```

------------------------------------------------------------------------

# 48. Persistence --- experiment_candidate_execution

``` text
id UUID PK
experiment_id UUID NOT NULL
experiment_candidate_id UUID NOT NULL
work_item_id UUID NOT NULL UNIQUE
status VARCHAR NOT NULL
result_source VARCHAR NOT NULL
backtest_run_id UUID NULL
metric_snapshot_id UUID NULL
evaluation_result_id UUID NULL
failure_code VARCHAR NULL
failure_message TEXT NULL
started_at TIMESTAMPTZ NULL
completed_at TIMESTAMPTZ NULL
row_version BIGINT NOT NULL
updated_at TIMESTAMPTZ NOT NULL
UNIQUE(experiment_id, experiment_candidate_id)
```

`result_source`：

``` text
EXECUTED
BASELINE_REUSE
```

------------------------------------------------------------------------

# 49. Persistence --- experiment_baseline_result

``` text
experiment_id UUID PRIMARY KEY
backtest_run_id UUID NOT NULL UNIQUE
result_fingerprint VARCHAR NOT NULL
metric_snapshot_id UUID NOT NULL
metric_hash VARCHAR NOT NULL
evaluation_result_id UUID NULL
evaluation_hash VARCHAR NULL
result_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 50. Persistence --- experiment_candidate_result

``` text
id UUID PK
experiment_id UUID NOT NULL
experiment_candidate_id UUID NOT NULL
candidate_execution_id UUID NOT NULL
strategy_version_id UUID NOT NULL
backtest_run_id UUID NOT NULL
result_fingerprint VARCHAR NOT NULL
metric_snapshot_id UUID NOT NULL
metric_hash VARCHAR NOT NULL
evaluation_result_id UUID NOT NULL
evaluation_status VARCHAR NOT NULL
evaluation_hash VARCHAR NOT NULL
baseline_comparison_json JSONB NOT NULL
result_source VARCHAR NOT NULL
result_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
UNIQUE(experiment_id, experiment_candidate_id)
```

Baseline-equivalent Candidate 仍创建 CandidateResult，但引用 Baseline
正式结果并标记 `BASELINE_REUSE`。

------------------------------------------------------------------------

# 51. Persistence --- experiment_result_summary

``` text
experiment_id UUID PRIMARY KEY
experiment_definition_hash VARCHAR NOT NULL
plan_hash VARCHAR NOT NULL
baseline_result_hash VARCHAR NOT NULL
total_candidate_count BIGINT NOT NULL
runnable_candidate_count BIGINT NOT NULL
pruned_candidate_count BIGINT NOT NULL
invalid_candidate_count BIGINT NOT NULL
evaluated_candidate_count BIGINT NOT NULL
reused_baseline_count BIGINT NOT NULL
failed_candidate_count BIGINT NOT NULL
cancelled_candidate_count BIGINT NOT NULL
evaluator_pass_count BIGINT NOT NULL
evaluator_fail_count BIGINT NOT NULL
evaluator_indeterminate_count BIGINT NOT NULL
experiment_result_hash VARCHAR NOT NULL
finalized_at TIMESTAMPTZ NOT NULL
```

正式运行后：

``` text
RunPlan
WorkItems
CandidateExecutions
Results
Summary
```

不得 hard delete。

------------------------------------------------------------------------

# 52. Transaction Boundaries

不要把整个 Experiment 放进一个 transaction。

每个状态转换应：

``` text
small
bounded
idempotent
```

启动 Backtest 时：

``` text
persist scheduling state
commit
call Backtest Public API
```

不要持有 DB transaction 等待整个 Backtest。

------------------------------------------------------------------------

# 53. Crash Recovery

应用重启后：

``` text
RUNNING Experiment
```

必须可恢复。

Recovery：

``` text
load RUNNING experiments
load non-terminal work
inspect linked BacktestRun via Public Query API
reconcile candidate execution state
continue scheduling
```

如果 CandidateExecution 已有 `backtestRunId`，恢复时必须先查询该
Run，不能立即创建第二个。

------------------------------------------------------------------------

# 54. Lost Event Recovery

如果：

``` text
BacktestRun already COMPLETED
```

但 Experiment 未收到 event：

``` text
query status
→ continue Metrics/Evaluation pipeline
```

如果 MetricSnapshot 已存在：

``` text
reuse
```

如果相同 MetricSnapshot + EvaluatorDefinition 已有 EvaluationResult：

``` text
reuse
```

Finalization 重复触发必须：

``` text
same summary
same ExperimentResultHash
one persisted summary
```

------------------------------------------------------------------------

# 55. Concurrency Control

Experiment / CandidateExecution 建议使用：

``` text
rowVersion
```

并发 worker 只能有一个成功推进状态。

Start/claim/finalize 都必须有数据库级协调。

------------------------------------------------------------------------

# 56. Application Events

建议发布：

``` text
ExperimentStartedEvent
ExperimentBaselineCompletedEvent
ExperimentCandidateStartedEvent
ExperimentCandidateCompletedEvent
ExperimentCandidateFailedEvent
ExperimentProgressUpdatedEvent
ExperimentCompletedEvent
ExperimentFailedEvent
ExperimentCancelledEvent
```

Payload 只携带必要 identity：

``` text
experimentId
candidateId
candidateKey
backtestRunId
status
occurredAt
```

不要塞完整 Trade/Metric 数据。

事件必须 after commit。

------------------------------------------------------------------------

# 57. Public API

建议：

``` text
StartExperimentCommand
CancelExperimentCommand
GetExperimentProgressQuery
GetExperimentRunPlanQuery
GetExperimentBaselineResultQuery
ListExperimentCandidateExecutionsQuery
GetExperimentCandidateResultQuery
ListExperimentCandidateResultsQuery
GetExperimentResultSummaryQuery
ReconcileRunningExperimentCommand
CloneExperimentForRerunCommand
```

------------------------------------------------------------------------

# 58. Internal Services

建议拆分：

``` text
ExperimentRunner
ExperimentRunPlanner
ExperimentCandidateScheduler
ExperimentBacktestDefinitionFactory
ResearchConditionCompatibilityValidator
ExperimentResultAssembler
ExperimentFinalizer
ExperimentRecoveryService
```

避免一个 3000 行 Giant Runner。

------------------------------------------------------------------------

# 59. Threading Model

V1 可使用：

``` text
Spring TaskExecutor
```

进行 bounded orchestration。

不要求：

``` text
Kafka
distributed compute grid
microservice workers
```

建议配置：

``` text
qsp.experiment.max-parallel-candidate-runs
qsp.experiment.scheduler-batch-size
```

值必须 `>= 1`。

------------------------------------------------------------------------

# 60. Candidate Evaluation Concurrency

不同 Candidate 的：

``` text
Backtest
Metrics
Evaluator
```

可以并行。

但单 Candidate 内顺序固定：

``` text
Backtest COMPLETED
→ Metrics
→ Evaluation
→ Baseline Comparison
→ Candidate Result
```

Candidate 只有进入：

``` text
EVALUATED
REUSED_BASELINE
```

后才作为正式 Result 对外可见。

------------------------------------------------------------------------

# 61. Frontend Requirements

Experiment Detail 至少展示：

``` text
Experiment status
Definition hash
Baseline strategy/version
Dataset revision
Evaluation range
Execution assumptions
Parameter Space summary
Candidate counts
Baseline progress/result
Candidate progress
Pass/Fail/Indeterminate counts
Candidate failures
Experiment result hash
```

Candidate Table 建议：

``` text
Candidate Key
Parameter Assignment Summary
StrategyVersion
Execution Status
BacktestRun
Net PnL
Return
Max Drawdown
Trade Count
Profit Factor
Evaluator Status
Return Delta vs Baseline
Drawdown Delta vs Baseline
```

默认按 `candidateOrdinal`，不显示默认 "Best Candidate"。

Candidate Detail 可下钻：

``` text
Parameter Assignments
StrategyVersion
Backtest Detail
Metric Snapshot
Evaluator Constraint Results
Baseline Comparison
Result Hash
Failure Evidence
```

------------------------------------------------------------------------

# 62. Realtime UI

可通过 SSE：

``` text
ExperimentProgressUpdated
ExperimentCandidateUpdated
ExperimentCompleted
```

SSE 只是 projection。

丢失后前端必须可通过 Query API 重建当前状态。

------------------------------------------------------------------------

# 63. Observability

建议：

``` text
qsp_experiment_started_total
qsp_experiment_completed_total
qsp_experiment_failed_total
qsp_experiment_cancelled_total
qsp_experiment_candidate_completed_total
qsp_experiment_candidate_failed_total
qsp_experiment_candidate_running
qsp_experiment_queue_depth
qsp_experiment_candidate_duration
```

不要用：

``` text
experimentId
candidateId
backtestRunId
```

作为普通 Micrometer tag。

结构化日志：

``` text
experimentId
candidateKey
workItemId
backtestRunId
phase
status
reasonCode
```

------------------------------------------------------------------------

# 64. Security

Experiment Definition、Candidate 参数、日志和 Result 中不得包含：

``` text
exchange secrets
API keys
credentials
```

Strategy Parameter Space 也不得暴露 secret configuration。

------------------------------------------------------------------------

# 65. Test --- Baseline First

启动 Experiment。

断言：

``` text
no ordinary Candidate Backtest starts
before Baseline MetricSnapshot exists
```

------------------------------------------------------------------------

# 66. Test --- Baseline Evaluator FAIL

Baseline Evaluator：

``` text
FAIL
```

断言：

``` text
Candidate phase still starts
```

------------------------------------------------------------------------

# 67. Test --- Baseline Backtest Failure

Baseline Backtest：

``` text
FAILED
```

断言：

``` text
Experiment FAILED
no Candidate Backtest created
```

------------------------------------------------------------------------

# 68. Test --- Candidate Projection

两个 Candidate 仅 StrategyVersion 不同。

断言：

``` text
Dataset
range
initial capital
execution model
rules
runtime revision
metric definition
```

全部相同。

------------------------------------------------------------------------

# 69. Test --- Research Condition Mismatch

故意构造 Candidate fee/execution model 不同。

断言：

``` text
candidate not started
EXPERIMENT_RESEARCH_CONDITION_MISMATCH
```

------------------------------------------------------------------------

# 70. Test --- Baseline Equivalent Reuse

Candidate 与 Baseline 完全等价。

断言：

``` text
no second BacktestRun
status = REUSED_BASELINE
resultSource = BASELINE_REUSE
```

------------------------------------------------------------------------

# 71. Test --- Bounded Parallelism

配置：

``` text
maxParallelCandidateRuns = 3
```

100 Candidates。

断言任意时刻 active Candidate Backtest：

``` text
<= 3
```

并同时尊重全局 Backtest limit。

------------------------------------------------------------------------

# 72. Test --- Stable Scheduling

Candidate ordinal：

``` text
1..10
```

capacity=3。

首次领取：

``` text
1,2,3
```

------------------------------------------------------------------------

# 73. Test --- Completion Order Independence

人为让：

``` text
C000003
C000001
C000002
```

依次完成。

最终 Result 顺序仍：

``` text
C000001
C000002
C000003
```

------------------------------------------------------------------------

# 74. Test --- Parallel Determinism

同一 ExperimentDefinition：

``` text
Run A parallelism=1
Run B parallelism=8
```

相同代码/输入下，按 CandidateDefinition 对齐后：

``` text
same Backtest research facts
same metric/evaluation hashes
same candidate result hashes
same aggregate experiment result hash
```

------------------------------------------------------------------------

# 75. Test --- Candidate Failure Isolation

Candidate 5 Backtest FAILED。

断言：

``` text
Candidate 6+ continue
Experiment eventually COMPLETED
failedCandidateCount = 1
```

------------------------------------------------------------------------

# 76. Test --- Evaluation FAIL Is Successful Execution

Candidate Backtest/Metrics 成功，Evaluator：

``` text
FAIL
```

断言：

``` text
CandidateExecution = EVALUATED
not FAILED
```

------------------------------------------------------------------------

# 77. Test --- Evaluation INDETERMINATE

Evaluator：

``` text
INDETERMINATE
```

断言：

``` text
CandidateExecution = EVALUATED
```

------------------------------------------------------------------------

# 78. Test --- Metric Failure

Backtest COMPLETED，但 Metrics calculation system failure。

断言：

``` text
CandidateExecution = FAILED
failureCode = EXPERIMENT_CANDIDATE_METRICS_FAILED
```

其它 Candidate 继续。

------------------------------------------------------------------------

# 79. Test --- No Blind Retry

Candidate Backtest FAILED。

断言 Runner 不自动创建第二个 BacktestRun。

------------------------------------------------------------------------

# 80. Test --- Duplicate Event

同一 `BacktestRunCompletedEvent` 处理两次。

断言：

``` text
one MetricSnapshot reference
one CandidateResult
one state transition
```

------------------------------------------------------------------------

# 81. Test --- Lost Event Recovery

BacktestRun 已 COMPLETED，但 completion event 未消费。

重启 Recovery：

``` text
detect completion
continue Metrics/Evaluation
```

------------------------------------------------------------------------

# 82. Test --- Crash After Run Creation

已持久化：

``` text
backtestRunId
```

但应用 crash。

恢复：

``` text
reuse existing Run
no duplicate Run
```

------------------------------------------------------------------------

# 83. Test --- Crash After Metric Calculation

MetricSnapshot 已存在但 CandidateExecution 未推进。

恢复：

``` text
reuse MetricSnapshot
continue Evaluation
```

------------------------------------------------------------------------

# 84. Test --- Finalization Idempotency

并发触发两次 Finalize。

断言：

``` text
one ExperimentResultSummary
same result hash
status COMPLETED once
```

------------------------------------------------------------------------

# 85. Test --- Cancellation Before Candidate Phase

Baseline 运行中取消。

断言：

``` text
request Baseline cancellation
no Candidate scheduled
eventually Experiment CANCELLED
```

------------------------------------------------------------------------

# 86. Test --- Cancellation During Candidate Phase

已有 3 running、20 pending。

取消后：

``` text
no new Candidate starts
active runs receive cancel request
pending become CANCELLED
completed results preserved
```

------------------------------------------------------------------------

# 87. Test --- Terminal Cannot Restart

对：

``` text
COMPLETED
FAILED
CANCELLED
```

调用 Start：

``` text
rejected
```

------------------------------------------------------------------------

# 88. Test --- Clone For Rerun

Terminal Experiment clone：

``` text
new experimentId
same frozen research definition semantics
new execution facts
```

------------------------------------------------------------------------

# 89. Test --- Candidate Result Hash

只改变：

``` text
completion timestamp
```

ResultHash 不变。

改变：

``` text
metricHash
```

ResultHash 改变。

------------------------------------------------------------------------

# 90. Test --- Experiment Result Hash

改变 Candidate completion order：

``` text
hash unchanged
```

改变 Candidate Result：

``` text
hash changed
```

------------------------------------------------------------------------

# 91. Test --- Null Metric Delta

Candidate/Baseline ProfitFactor 任一 null。

断言：

``` text
profitFactorDelta = null
```

------------------------------------------------------------------------

# 92. Test --- All Evaluator FAIL

所有 Candidate：

``` text
EvaluationStatus = FAIL
```

断言：

``` text
Experiment COMPLETED
evaluatorFailCount = N
```

------------------------------------------------------------------------

# 93. Test --- All Candidate Execution Failures

Baseline 成功，所有 Candidate system execution FAILED。

断言：

``` text
Experiment COMPLETED
evaluatedCandidateCount = 0
failedCandidateCount = N
```

------------------------------------------------------------------------

# 94. Test --- Result Summary Counts

确保：

``` text
runnable
evaluated
reused
failed
cancelled
pass
fail
indeterminate
```

计数与 WorkItems/Results 一致。

------------------------------------------------------------------------

# 95. Test --- Architecture Boundary

ArchUnit / Spring Modulith 验证 `experiment` 不访问：

``` text
backtest.internal
strategy.internal
portfolio.internal
trading.internal
```

------------------------------------------------------------------------

# 96. PostgreSQL Testcontainers

至少覆盖：

``` text
RunPlan uniqueness
WorkKey uniqueness
CandidateExecution uniqueness
optimistic locking
duplicate event idempotency
crash recovery
Result uniqueness
Summary uniqueness
terminal immutability
```

------------------------------------------------------------------------

# 97. Performance Test

构造例如：

``` text
200 materialized Candidates
```

验证：

``` text
bounded memory
bounded active tasks
no unbounded thread creation
stable DB paging
```

不要求同时运行 200 个 Backtest。

------------------------------------------------------------------------

# 98. Implementation Tasks

## Task 1 --- Implement ExperimentRunPlan

生成稳定 Baseline/Candidate WorkItems 与 `planHash`。

## Task 2 --- Implement StartExperiment

完成 READY preflight 与：

``` text
READY → RUNNING
```

## Task 3 --- Implement Baseline Pipeline

通过 Backtest/Metrics/Evaluator Public API。

## Task 4 --- Implement ResearchConditionFingerprint

验证所有 Candidate 的研究条件一致。

## Task 5 --- Implement CandidateExecution

将 immutable Candidate Definition 与 mutable execution state 分离。

## Task 6 --- Implement Baseline Reuse

baseline-equivalent Candidate 不重复 Backtest。

## Task 7 --- Implement Bounded Candidate Scheduler

尊重 Experiment parallel limit、global Backtest limit 与 stable ordinal
order。

## Task 8 --- Implement Backtest Event Handlers

支持 completed / failed / cancelled / duplicate events。

## Task 9 --- Implement Metrics/Evaluator Pipeline

Candidate Backtest 完成后自动：

``` text
Metrics → Evaluator → Baseline Comparison → Result
```

## Task 10 --- Implement ExperimentResultSummary

聚合 terminal research facts。

## Task 11 --- Implement Result Hashes

实现：

``` text
BaselineResultHash
CandidateResultHash
ExperimentResultHash
```

## Task 12 --- Implement Cancellation

停止新调度并 best-effort cancel active Runs。

## Task 13 --- Implement Recovery

应用重启后 reconcile RUNNING Experiments。

## Task 14 --- Implement Persistence

Flyway + jOOQ：

``` text
experiment_run_plan
experiment_work_item
experiment_candidate_execution
experiment_baseline_result
experiment_candidate_result
experiment_result_summary
```

## Task 15 --- Implement Public Queries

Progress / Baseline / Candidate Results / Summary。

## Task 16 --- Implement SSE Projection

Experiment progress/result updates。

## Task 17 --- Add Tests

覆盖 baseline、parallelism、failure
isolation、events、recovery、cancellation、hashes、counts、architecture。

------------------------------------------------------------------------

# 99. Acceptance Criteria

完成本规格后必须满足：

1.  Experiment 只有 READY 可 Start。
2.  Start 前重新验证 DefinitionHash。
3.  Start 前验证 runnable Candidate 已 materialized。
4.  ExperimentRunPlan immutable。
5.  RunPlan 有 planHash。
6.  RunnerVersion 被记录。
7.  Baseline WorkItem 唯一。
8.  Candidate WorkItem 每 Candidate 唯一。
9.  WorkKey 唯一。
10. Candidate WorkItem 按 candidateOrdinal 稳定规划。
11. Experiment RUNNING 后 Definition 不可变。
12. Baseline 必须先执行。
13. Baseline 使用 Backtest Public API。
14. Baseline 使用冻结 StrategyVersion。
15. Baseline 使用冻结 Research Conditions。
16. Baseline Backtest COMPLETED 后才计算 Metrics。
17. Baseline Metrics 使用 06D Public API。
18. Baseline Evaluator 使用冻结 EvaluatorDefinition。
19. Baseline Evaluator FAIL 不阻止 Candidate phase。
20. Baseline Evaluator INDETERMINATE 不阻止 Candidate phase。
21. Baseline Backtest failure 导致 Experiment FAILED。
22. Baseline Metric failure 导致 Experiment FAILED。
23. Baseline Result immutable。
24. PRUNED Candidate 不创建 Backtest。
25. INVALID Candidate 不创建 Backtest。
26. 未 materialized Candidate 不进入 RunPlan。
27. Candidate Backtest 只替换 StrategyVersion/ConfigSnapshot。
28. Candidate Dataset 与 Baseline 相同。
29. Candidate evaluation range 与 Baseline 相同。
30. Candidate initial portfolio 与 Baseline 相同。
31. Candidate execution model 与 Baseline 相同。
32. Candidate rules revision 与 Baseline 相同。
33. Candidate runtime revision 与 Baseline 相同。
34. Candidate metric definition 与 Baseline 相同。
35. ResearchConditionFingerprint 可计算。
36. ResearchCondition mismatch 在 Backtest start 前拒绝。
37. baselineEquivalent Candidate 不重复 Backtest。
38. baselineEquivalent Result 明确标记 BASELINE_REUSE。
39. Candidate Definition 与 CandidateExecution 分离。
40. CandidateExecution 状态单调。
41. EVALUATED 是 terminal。
42. REUSED_BASELINE 是 terminal。
43. FAILED 是 Candidate terminal。
44. CANCELLED 是 Candidate terminal。
45. Evaluator FAIL 不等于 CandidateExecution FAILED。
46. Evaluator INDETERMINATE 不等于 CandidateExecution FAILED。
47. Candidate system failure 不默认终止其它 Candidate。
48. Candidate failure 有 structured reason/evidence。
49. Experiment 可在部分 Candidate FAILED 时 COMPLETED。
50. COMPLETED 表示形成一致 terminal result set。
51. Experiment FAILED 保留给 Experiment-level fatal failure。
52. V1 不产生 Winner。
53. V1 不产生 Best Candidate。
54. V1 不自动生成综合排名。
55. Candidate phase 支持 bounded parallelism。
56. Experiment parallelism 可配置。
57. 同时尊重 global Backtest concurrency。
58. 不创建 unbounded threads/futures。
59. Scheduler 默认按 candidateOrdinal 领取。
60. Completion order 不改变 Result ordering。
61. Completion order 不进入 ResultHash。
62. Candidate Runtime state 完全隔离。
63. ReplayClock 不跨 Candidate 共享。
64. Signal State 不跨 Candidate 共享。
65. Portfolio 不跨 Candidate 共享。
66. Mutable Indicator state 不跨 Candidate 共享。
67. Work claim 不是纯 in-memory lock。
68. 同 WorkItem 至多一个 active BacktestRun。
69. Candidate Backtest failure 不 blind retry。
70. Backtest diagnostics rerun 不覆盖正式 Candidate result。
71. Terminal Experiment 不 in-place rerun。
72. 正式 rerun 通过 clone/new Experiment。
73. Backtest events 按 at-least-once 处理。
74. Duplicate event 幂等。
75. Out-of-order event 不回退状态。
76. BacktestRunId 可关联 Experiment WorkItem。
77. Candidate Backtest 完成后验证 ResultFingerprint。
78. Candidate Metrics 来自 06D。
79. Candidate Evaluator 来自 06D。
80. Candidate Result immutable。
81. Candidate Result 有 resultHash。
82. Baseline Result 有 resultHash。
83. Baseline Comparison 检查 compatibility。
84. Incompatible comparison 被视为 invariant failure。
85. Baseline comparison 只记录 factual deltas。
86. null metric delta 保持 null。
87. Candidate API 默认按 ordinal。
88. 用户显式 Metric 排序可以支持。
89. ExperimentProgress 可查询。
90. Baseline progress 独立展示。
91. PRUNED/INVALID 不进入 runnable denominator。
92. Cancel 后停止调度新 Candidate。
93. Cancel 对 active Backtest best effort。
94. Cancel 保留已完成 Result。
95. Cancelled Experiment 不可 resume。
96. Finalization 等待所有 runnable Work terminal。
97. ResultSummary immutable。
98. ResultSummary 有 pass/fail/indeterminate counts。
99. ResultSummary 有 candidate execution failure counts。
100. ResultSummary 不包含 bestCandidateId。
101. ExperimentResultHash deterministic。
102. ExperimentResultHash 按 candidateOrdinal canonicalize。
103. Wall-clock timing 不进入 ExperimentResultHash。
104. Parallelism 设置不进入研究 ResultHash。
105. 串行/并行在相同输入下产生相同 Candidate research results。
106. Evaluation FAIL 的 Experiment 仍可 COMPLETED。
107. 全 Candidate execution failure 可形成一致 Summary。
108. RunPlan 持久化。
109. WorkItems 持久化。
110. CandidateExecutions 持久化。
111. BaselineResult 持久化。
112. CandidateResults 持久化。
113. ResultSummary 持久化。
114. 正式执行事实不 hard delete。
115. 不使用巨型 transaction 包裹整个 Experiment。
116. 外部长 Backtest 不持有 Experiment DB transaction。
117. RUNNING Experiment 可在应用重启后恢复。
118. Recovery 先查询已有 backtestRunId。
119. Recovery 不重复创建 BacktestRun。
120. Lost completion event 可通过 reconciliation 恢复。
121. 已存在 MetricSnapshot 可复用。
122. 已存在 EvaluationResult 可复用。
123. Finalization 幂等。
124. Experiment/CandidateExecution 使用并发控制。
125. Application Events after commit。
126. SSE 不是 Source of Truth。
127. Experiment 不访问 backtest.internal。
128. Experiment 不访问 strategy.internal。
129. Experiment 不访问 portfolio.internal。
130. Experiment 不访问 trading.internal。
131. Baseline First Test 通过。
132. Baseline Evaluator FAIL Test 通过。
133. Baseline Backtest Failure Test 通过。
134. Candidate Projection Test 通过。
135. Research Condition Mismatch Test 通过。
136. Baseline Equivalent Reuse Test 通过。
137. Bounded Parallelism Test 通过。
138. Stable Scheduling Test 通过。
139. Completion Order Independence Test 通过。
140. Parallel Determinism Test 通过。
141. Candidate Failure Isolation Test 通过。
142. Evaluation FAIL Is Success Test 通过。
143. Evaluation INDETERMINATE Test 通过。
144. Metric Failure Test 通过。
145. No Blind Retry Test 通过。
146. Duplicate Event Test 通过。
147. Lost Event Recovery Test 通过。
148. Crash After Run Creation Test 通过。
149. Crash After Metric Calculation Test 通过。
150. Finalization Idempotency Test 通过。
151. Cancellation Before Candidate Phase Test 通过。
152. Cancellation During Candidate Phase Test 通过。
153. Terminal Experiment Cannot Restart Test 通过。
154. Clone For Rerun Test 通过。
155. Candidate Result Hash Test 通过。
156. Experiment Result Hash Test 通过。
157. Null Metric Delta Test 通过。
158. All Evaluator FAIL Test 通过。
159. All Candidate Execution Failures Test 通过。
160. Result Summary Counts Test 通过。
161. PostgreSQL Testcontainers 测试通过。
162. Spring Modulith Architecture Test 通过。
163. bounded resource performance test 通过。
164. `mvn test` / `mvn verify` 通过。

------------------------------------------------------------------------

# 100. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

ExperimentRunPlan:
- ...

Runner version:
- EXPERIMENT_RUNNER_V1

Baseline pipeline:
- ...

ResearchConditionFingerprint:
- ...

CandidateExecution:
- ...

Baseline-equivalent reuse:
- ...

Candidate scheduler:
- max parallelism:
- global backtest capacity integration:
- stable scheduling:

Backtest event integration:
- ...

Metrics/Evaluator pipeline:
- ...

Candidate Result:
- ...

Baseline comparison:
- ...

Experiment Result Summary:
- ...

Result hashes:
- ...

Failure isolation:
- ...

Cancellation:
- ...

Crash recovery/reconciliation:
- ...

Persistence:
- ...

Public API:
- ...

SSE:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to Walk-Forward:
- train/validation/forward segmentation
- rolling windows
- out-of-sample aggregation
- cross-window robustness

Deferred to Shadow:
- Challenger shadow execution
- Champion vs Challenger live-market comparison

Deferred to Evolution:
- Candidate selection policy
- promotion gates
- mutation generations

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 101. Final Constraint

Experiment Runner 的正式边界必须始终是：

``` text
ExperimentDefinition
→ RunPlan
→ Baseline Backtest
→ Baseline Metrics
→ Candidate Backtests
→ Candidate Metrics
→ Candidate Evaluations
→ Immutable Candidate Results
→ Immutable Experiment Result Summary
```

不能变成：

``` text
Experiment Runner
→ custom strategy evaluator
→ custom PnL
→ custom backtest
```

Candidate 并发只是执行优化：

``` text
parallelism changes wall-clock time
```

不能改变：

``` text
Strategy result
Metric result
Evaluation result
CandidateResultHash
ExperimentResultHash
```

V1 明确：

``` text
Evaluator PASS != winner
Evaluator FAIL != execution failure
Candidate FAILED != Experiment FAILED
Experiment COMPLETED != a good strategy was found
```

`COMPLETED` 仅表示：

> Baseline 已形成可信结果，并且所有 runnable Candidate
> 都到达一致、可审计的 terminal state，Experiment Result Summary
> 已被冻结。

最终可复现链路：

``` text
Frozen ExperimentDefinition
+ Deterministic Candidate Set
+ Fixed Research Conditions
+ Fixed Runtime Revision
→ Baseline Result
→ Candidate Result Set
→ ExperimentResultHash
```

同一实验从串行切换为 bounded parallel
execution，也必须保持相同研究语义。

只有这一层稳定后，QSP 才能进入 Walk-Forward，在多个时间窗口上研究
Candidate 的样本外稳定性，而不是只根据单一历史区间做选择。
