# QSP-08A Walk-Forward 领域模型与 Window Plan v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `experiment`\
> **Capability**: Walk-Forward Domain Model / Window Planning / Temporal
> Isolation\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-04B-Indicator可插拔计算框架-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md` -
> `QSP-06C-Backtest-Runner与Determinism-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md` -
> `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

本文件定义 QSP Walk-Forward 的领域模型、时间窗口语义、Window Plan
生成规则、Dataset 边界、Warm-Up 容量校验以及防止未来数据泄漏的基础约束。

单一历史区间上的 Parameter Experiment 只能回答：

``` text
Candidate 在这个固定历史区间表现如何？
```

Walk-Forward 要进一步研究：

``` text
同一套研究过程
在多个按时间推进的历史窗口中
是否能产生稳定、可复现的样本外结果？
```

正式链路：

``` text
Immutable HistoricalDatasetRevision
+ Frozen WalkForwardDefinition
+ Frozen Candidate Universe
+ WindowPlanDefinition
→ Deterministic WalkForwardWindowPlan
→ TRAIN
→ VALIDATION
→ FORWARD
→ next chronological window
```

本文件的核心目标是：

> **先冻结"时间怎么走"，再讨论每个窗口里如何执行 Experiment、如何选择
> Candidate、如何聚合样本外结果。**

------------------------------------------------------------------------

# 2. Why Walk-Forward

单次 Backtest / Experiment 容易产生：

``` text
period-specific fit
parameter overfitting
regime dependence
lucky date-range selection
```

Walk-Forward 通过多个严格按时间顺序推进的窗口，把：

``` text
research data
validation data
future-like forward data
```

分离。

它不是保证策略有效，而是提供更严格的历史研究结构。

------------------------------------------------------------------------

# 3. Core Principle

> **任何 Window 的 FORWARD 数据，都不得影响该 Window 在 FORWARD
> 开始前已经形成的研究决定。**

包括不得影响：

``` text
Candidate generation
Parameter Space
TRAIN result
VALIDATION result
Candidate selection
StrategyVersion mutation
threshold tuning
manual hidden adjustment
```

------------------------------------------------------------------------

# 4. Scope

本规格正式定义：

``` text
WalkForwardStudy
WalkForwardDefinition
WalkForwardStatus
WalkForwardMode
WalkForwardWindowPlanDefinition
WalkForwardWindow
WindowPhase
WindowRange
bar-count based planning
ROLLING windows
ANCHORED windows
TRAIN / VALIDATION / FORWARD ranges
dataset compatibility
candidate-universe freeze
warm-up capacity
window generation
window identity
window plan hash
no-look-ahead boundaries
phase isolation contract
persistence
public API
validation
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 5. Non-Goals

本规格不定义：

``` text
actual Window execution orchestration
Candidate ranking
automatic "best candidate" selection
Champion promotion
Walk-Forward aggregate metrics
robustness scoring
Shadow trading
Live trading
AI mutation
Bayesian optimization
genetic optimization
distributed workers
Kafka
microservices
```

这些由后续规格处理。

------------------------------------------------------------------------

# 6. Module Ownership

Walk-Forward 属于现有：

``` text
experiment
```

模块。

V1 不新增：

``` text
walkforward microservice
walkforward top-level Spring Modulith module
```

建议包结构：

``` text
com.qsp.experiment
├── api
├── application
├── domain
└── internal
```

Walk-Forward 作为 `experiment` 模块内的正式研究能力。

------------------------------------------------------------------------

# 7. Fundamental Separation

必须区分：

``` text
WalkForwardDefinition
≠ WalkForwardWindowPlan
≠ WalkForwardWindow
≠ Experiment
≠ BacktestRun
```

含义：

``` text
Definition
= 用户冻结的研究设计

WindowPlan
= 根据 Definition + Dataset 生成的确定性时间计划

Window
= Plan 中一个时间切片

Experiment
= 某个 phase/window 上的参数实验执行容器

BacktestRun
= 某个 StrategyVersion 在具体评价范围上的一次确定性回放
```

------------------------------------------------------------------------

# 8. WalkForwardStudy Aggregate

建议：

``` text
WalkForwardStudy
├── walkForwardStudyId
├── name
├── description
├── definitionId
├── status
├── createdBy
├── createdAt
├── updatedAt
└── rowVersion
```

------------------------------------------------------------------------

# 9. WalkForwardStatus

正式状态 vocabulary：

``` text
DRAFT
VALIDATING
READY
RUNNING
COMPLETED
FAILED
CANCELLED
```

08A 只定义状态与冻结边界。

具体：

``` text
RUNNING orchestration
window execution
failure isolation
completion
cancellation
```

由后续 Runner 规格定义。

------------------------------------------------------------------------

# 10. Definition Freeze Point

`DRAFT` 时允许编辑：

``` text
dataset
candidate universe
window mode
train bars
validation bars
forward bars
step bars
initial train start
last allowed forward end
research-condition template
```

进入：

``` text
VALIDATING
```

后开始正式校验。

进入：

``` text
READY
```

前必须：

``` text
canonicalize
validate
generate WindowPlan
hash
freeze
```

READY 后：

``` text
WalkForwardDefinition immutable
WalkForwardWindowPlan immutable
```

修改必须创建新的 Study / Definition。

------------------------------------------------------------------------

# 11. WalkForwardDefinition

建议：

``` text
WalkForwardDefinition
├── definitionId
├── walkForwardStudyId
├── datasetRevisionId
├── datasetDataHash
├── symbol
├── interval
├── candidateUniverse
├── researchConditionTemplate
├── windowPlanDefinition
├── runtimeCodeRevision
├── definitionHash
├── schemaVersion
└── createdAt
```

------------------------------------------------------------------------

# 12. Dataset Must Be Frozen

Walk-Forward 只能引用：

``` text
HistoricalDatasetRevision.status = READY
```

并冻结：

``` text
datasetRevisionId
datasetDataHash
```

不能直接依赖：

``` text
current mutable market_kline table
```

Dataset 后续修复：

``` text
does not mutate this WalkForwardDefinition
```

需要使用新 DatasetRevision 创建新的 Walk-Forward Study。

------------------------------------------------------------------------

# 13. One Symbol + One Interval in V1

V1 一个 WalkForwardStudy 只支持：

``` text
one symbol
one interval
```

例如：

``` text
BTCUSDT
15m
```

未来 Multi-Symbol synchronized Walk-Forward 单独扩展。

不要在 V1 设计通用 multi-asset synchronization engine。

------------------------------------------------------------------------

# 14. Candidate Universe

Walk-Forward 必须在开始前冻结要研究的 Candidate Universe。

建议：

``` text
WalkForwardCandidateUniverse
├── baselineStrategyVersionId
├── baselineConfigSnapshotId
├── parameterSpace
├── parameterSpaceHash
├── candidateMaterializerVersion
├── candidateDefinitions
├── candidateUniverseHash
└── schemaVersion
```

------------------------------------------------------------------------

# 15. Reuse 07A Parameter Semantics

`parameterSpace`、dimension、constraint、assignment canonicalization
必须复用 07A。

不得在 Walk-Forward 内重新实现另一套：

``` text
ParameterSpace parser
Cartesian product generator
constraint language
decimal canonicalization
```

------------------------------------------------------------------------

# 16. Candidate Universe Is Time-Independent

Candidate identity 必须由：

``` text
baseline StrategyVersion
parameter assignment
materializer version
```

决定。

不得由：

``` text
TRAIN return
VALIDATION result
FORWARD result
window ordinal
```

决定。

同一个 Candidate 在不同 Window 中应保持同一研究定义身份。

------------------------------------------------------------------------

# 17. Candidate Universe Freeze

进入 READY 前：

``` text
generate
validate
deduplicate
materialize where required
freeze
```

Candidate Universe 后续不能因为某 Window 结果不好而：

``` text
add parameter
remove parameter
change range
change threshold
```

如果研究者希望改变 Candidate Universe：

``` text
new WalkForwardStudy
```

------------------------------------------------------------------------

# 18. Candidate Universe Hash

对 canonical：

``` text
baselineStrategyVersionId
baselineDefinitionHash
baselineConfigSnapshotId
parameterSpaceHash
candidateMaterializerVersion
ordered candidateDefinitionHashes
```

计算：

``` text
SHA-256 candidateUniverseHash
```

------------------------------------------------------------------------

# 19. Why Freeze Candidate Universe

否则可能发生：

``` text
Window 1 forward result不好
→ 修改 parameter space
→ Window 2 再继续
```

这会把已看到的样本外信息反馈到研究定义中。

正式 Walk-Forward 不允许这种隐式 adaptive mutation。

未来如果需要 adaptive evolution，必须显式建模为 Evolution capability。

------------------------------------------------------------------------

# 20. ResearchConditionTemplate

Walk-Forward 需要冻结跨 Window 不变的研究条件。

建议：

``` text
WalkForwardResearchConditionTemplate
├── initialPortfolioDefinition
├── executionModelSnapshotId
├── executionModelHash
├── symbolTradingRulesRevision
├── clockModel
├── signalInitializationPolicy
├── metricDefinitionId
├── metricDefinitionVersion
├── evaluatorDefinitionId nullable
└── runtimeCodeRevision
```

------------------------------------------------------------------------

# 21. What Changes Across Windows

正常只变化：

``` text
evaluation time range
warm-up range
window ordinal
phase
```

------------------------------------------------------------------------

# 22. What Must Not Change Across Windows

必须冻结：

``` text
Dataset Revision
Candidate Universe
Initial Portfolio Definition
Fee Model
Slippage Model
Execution Model
Trading Rules Revision
Metric Definition
Evaluator Definition
Runtime Code Revision
Clock semantics
Signal initialization policy
```

否则跨 Window 结果不能形成可信的同条件研究。

------------------------------------------------------------------------

# 23. Initial Portfolio Reset Contract

V1 每个独立 phase Backtest 使用同一：

``` text
initialPortfolioDefinition
```

TRAIN 的 Position / capital state 不直接带入 VALIDATION。

VALIDATION 的 Position / capital state 不直接带入 FORWARD。

Window N 的 Portfolio 也不直接带入 Window N+1。

原因：

``` text
phase comparison
candidate comparison
window comparison
```

需要清晰、独立的资金基线。

未来如需连续资本曲线，可在 Out-of-Sample Aggregation
层显式定义，而不是偷偷共享 mutable Portfolio。

------------------------------------------------------------------------

# 24. Window Phases

正式：

``` text
TRAIN
VALIDATION
FORWARD
```

时间顺序必须：

``` text
TRAIN
→ VALIDATION
→ FORWARD
```

------------------------------------------------------------------------

# 25. Phase Meaning

`TRAIN`：

``` text
parameter/candidate research range
```

`VALIDATION`：

``` text
next unseen range used to verify research behavior
```

`FORWARD`：

``` text
final out-of-sample range for that Window
```

------------------------------------------------------------------------

# 26. Forward Is Protected Data

在某 Window 的 FORWARD 开始前：

``` text
FORWARD Metrics
FORWARD Trades
FORWARD Signals
FORWARD future Klines
```

不能被任何 Candidate research/selection path 读取。

------------------------------------------------------------------------

# 27. Validation Is Also Chronologically Unseen From Train

TRAIN 阶段研究逻辑不得读取：

``` text
VALIDATION
FORWARD
```

VALIDATION 阶段允许使用已经冻结的 TRAIN 研究事实，但不得读取 FORWARD。

------------------------------------------------------------------------

# 28. Later Windows May Use Earlier Time

重要：

``` text
Window N+1
```

可以把 Window N 的某些 VALIDATION/FORWARD 时间段纳入自己的 TRAIN
历史范围，只要这些数据在 Window N+1 的时间点已经属于过去。

这不是 look-ahead。

Walk-Forward 的关键约束是：

``` text
within each chronological decision point
future remains unavailable
```

而不是要求每条历史 Kline 永远只属于一种 phase。

------------------------------------------------------------------------

# 29. WindowRange

建议：

``` text
WindowRange
├── startSequence
├── endSequence
├── startOpenTime
├── endOpenTime
├── barCount
└── inclusiveSemantics
```

------------------------------------------------------------------------

# 30. Range Semantics

与 06A 的正式 Dataset 语义保持一致。

V1 使用：

``` text
start inclusive
end inclusive
```

按 Kline：

``` text
openTime
```

定义 evaluation range。

因此：

``` text
barCount = endSequence - startSequence + 1
```

------------------------------------------------------------------------

# 31. Why Sequence-Based Planning

Window Plan 必须优先基于 Dataset：

``` text
sequenceNo
```

和 bar count 生成。

不要仅通过：

``` text
Instant + Duration
```

推算窗口。

原因：

``` text
Dataset revision is the actual research input
bar counts are deterministic
interval boundaries are explicit
gap validation already belongs to Dataset
```

------------------------------------------------------------------------

# 32. Fixed Interval Requirement

V1 Walk-Forward 只支持可确定固定 bar progression 的 interval。

例如：

``` text
1m
5m
15m
1h
4h
1d
```

如果未来引入非固定 calendar interval，需要独立扩展 Window Planner。

------------------------------------------------------------------------

# 33. WindowPlanDefinition

建议：

``` text
WalkForwardWindowPlanDefinition
├── mode
├── trainBars
├── validationBars
├── forwardBars
├── stepBars
├── requestedFirstTrainStartTime nullable
├── requestedLastForwardEndTime nullable
├── maxWindowCount nullable
├── minimumWindowCount
├── warmupPolicy
├── plannerVersion
└── schemaVersion
```

------------------------------------------------------------------------

# 34. WalkForwardMode

V1 正式支持：

``` text
ROLLING
ANCHORED
```

------------------------------------------------------------------------

# 35. ROLLING

ROLLING 的 TRAIN 长度固定。

概念：

``` text
Window 1:
[ TRAIN fixed ][ VALIDATION ][ FORWARD ]

Window 2:
        [ TRAIN fixed ][ VALIDATION ][ FORWARD ]

Window 3:
                [ TRAIN fixed ][ VALIDATION ][ FORWARD ]
```

每个 Window 向前移动：

``` text
stepBars
```

------------------------------------------------------------------------

# 36. ANCHORED

ANCHORED 的 TRAIN 起点固定，TRAIN 结束点随 Window 推进。

概念：

``` text
Window 1:
[ TRAIN ][ VALIDATION ][ FORWARD ]

Window 2:
[      EXPANDED TRAIN      ][ VALIDATION ][ FORWARD ]

Window 3:
[             EXPANDED TRAIN             ][ VALIDATION ][ FORWARD ]
```

------------------------------------------------------------------------

# 37. Step Bars

V1 正式约束：

``` text
stepBars = forwardBars
```

------------------------------------------------------------------------

# 38. Why Step Equals Forward

这样每个 Window 的 FORWARD 区间：

``` text
non-overlapping
chronologically adjacent when dataset permits
```

便于后续形成清晰的 Out-of-Sample 序列。

V1 不支持：

``` text
overlapping forward windows
stepBars < forwardBars
```

也不支持：

``` text
forward gaps created by stepBars > forwardBars
```

需要这些研究模式时另发版本。

------------------------------------------------------------------------

# 39. Validation Bars

V1：

``` text
validationBars > 0
```

正式 Walk-Forward 使用三段式：

``` text
TRAIN + VALIDATION + FORWARD
```

不把 VALIDATION 静默设为 0。

如果未来需要两段式：

``` text
TRAIN + FORWARD
```

作为新模式显式定义。

------------------------------------------------------------------------

# 40. Minimum Lengths

至少：

``` text
trainBars > 0
validationBars > 0
forwardBars > 0
stepBars > 0
```

并且：

``` text
stepBars = forwardBars
```

------------------------------------------------------------------------

# 41. Train Length Is Research Input

QSP 不硬编码：

``` text
30 days
90 days
1 year
```

`trainBars` 是 WalkForwardDefinition 的研究参数。

例如 15m：

``` text
96 bars/day
```

但 Domain 不需要把它转换为"天"才能执行。

------------------------------------------------------------------------

# 42. First Train Start

如果用户指定：

``` text
requestedFirstTrainStartTime
```

Planner 必须将它解析到 Dataset 中一个精确 Kline `openTime`。

V1 不允许静默：

``` text
round to nearest candle
```

如果时间不是 Dataset Kline boundary：

``` text
validation error
```

------------------------------------------------------------------------

# 43. Default First Train Start

如果未指定：

Planner 根据：

``` text
Dataset first sequence
+ maximum required warm-up capacity
```

确定第一个可用 TRAIN evaluation start。

------------------------------------------------------------------------

# 44. Last Forward End

如果指定：

``` text
requestedLastForwardEndTime
```

必须精确落在 Dataset Kline `openTime`。

Window Plan 不得越过它。

如果未指定：

``` text
DatasetRevision last Kline
```

作为最大可用边界。

------------------------------------------------------------------------

# 45. maxWindowCount

可选：

``` text
maxWindowCount
```

用于限制研究规模。

Planner 按 chronological order 生成，达到上限即停止。

不能：

``` text
random sample windows
```

------------------------------------------------------------------------

# 46. minimumWindowCount

Definition 必须允许声明：

``` text
minimumWindowCount
```

例如：

``` text
3
```

如果 Dataset 最终只能生成更少 Window：

``` text
Definition invalid
```

不要自动降级。

------------------------------------------------------------------------

# 47. Window Generation --- Common Inputs

Planner 输入：

``` text
READY HistoricalDatasetRevision
WalkForwardWindowPlanDefinition
candidateUniverse
```

并解析：

``` text
first eligible train sequence
last allowed forward sequence
maximum required warm-up bars
```

------------------------------------------------------------------------

# 48. Maximum Required Warm-Up

Candidate Universe 中不同 StrategyVersion 可能需要不同 Indicator
Warm-Up。

例如：

``` text
Candidate A EMA 21
Candidate B EMA 200
```

Window Planner 必须计算：

``` text
maxRequiredWarmupBars
```

用于判断 Dataset 是否有足够的历史前缀。

------------------------------------------------------------------------

# 49. Warm-Up Is Not TRAIN

必须区分：

``` text
warm-up bars
TRAIN evaluation bars
```

Warm-Up 只用于：

``` text
MarketSnapshot
Indicator
Signal baseline
```

不得产生：

``` text
TradingIntent
Order
Fill
Position PnL
```

与 06C 一致。

------------------------------------------------------------------------

# 50. Per-Candidate Warm-Up

`maxRequiredWarmupBars` 只用于 Window Plan 容量验证。

实际 BacktestRun 可以按具体 StrategyVersion 解析其：

``` text
effectiveWarmupStartTime
```

不要求所有 Candidate 人为使用同样长的 Indicator Warm-Up。

------------------------------------------------------------------------

# 51. Warm-Up Before TRAIN

第一 Window 必须满足：

``` text
trainStartSequence - maxRequiredWarmupBars
>= datasetFirstSequence
```

否则：

``` text
INSUFFICIENT_WARMUP_HISTORY
```

------------------------------------------------------------------------

# 52. Warm-Up Before VALIDATION / FORWARD

VALIDATION / FORWARD 的 Backtest 可以使用其 evaluation start 之前的历史
Kline 做 warm-up。

这些 Kline 可能来自：

``` text
TRAIN
VALIDATION predecessor
earlier historical range
```

只要：

``` text
warm-up time < phase evaluation start
```

就不构成 look-ahead。

------------------------------------------------------------------------

# 53. Phase State Reset

虽然 VALIDATION/FORWARD 可以读取过去 Kline 作为 indicator/signal
warm-up：

``` text
Portfolio
Position
Order
Fill
capital
```

仍从冻结的：

``` text
initialPortfolioDefinition
```

重新初始化。

------------------------------------------------------------------------

# 54. No Trading During Warm-Up

任何 phase 的 warm-up：

``` text
no formal trading
```

防止出现：

``` text
warm-up created Position
→ evaluation starts with hidden portfolio state
```

------------------------------------------------------------------------

# 55. ROLLING Formula

定义：

``` text
S0 = firstTrainStartSequence
T  = trainBars
V  = validationBars
F  = forwardBars
D  = stepBars = F
i  = zero-based window index
```

ROLLING Window `i`：

``` text
trainStart = S0 + i * D
trainEnd   = trainStart + T - 1

validationStart = trainEnd + 1
validationEnd   = validationStart + V - 1

forwardStart = validationEnd + 1
forwardEnd   = forwardStart + F - 1
```

------------------------------------------------------------------------

# 56. ANCHORED Formula

ANCHORED Window `i`：

``` text
trainStart = S0
trainEnd   = S0 + T - 1 + i * D

validationStart = trainEnd + 1
validationEnd   = validationStart + V - 1

forwardStart = validationEnd + 1
forwardEnd   = forwardStart + F - 1
```

其中：

``` text
D = F
```

------------------------------------------------------------------------

# 57. Window Stop Condition

当：

``` text
forwardEnd > lastAllowedForwardSequence
```

停止生成。

不得创建 partial final window。

------------------------------------------------------------------------

# 58. No Partial Window

例如只剩：

``` text
40 of required 96 forward bars
```

则最后一个 Window：

``` text
not generated
```

不能静默缩短 FORWARD。

------------------------------------------------------------------------

# 59. Why No Partial Final Window

否则不同 Window 的：

``` text
Forward metrics
trade opportunity count
holding duration opportunity
```

不可直接比较。

------------------------------------------------------------------------

# 60. Window Ordinal

Window 使用：

``` text
1..N
```

连续 ordinal。

可读 key：

``` text
W000001
W000002
...
```

------------------------------------------------------------------------

# 61. Window Identity

建议：

``` text
WalkForwardWindow
├── walkForwardWindowId
├── walkForwardStudyId
├── windowKey
├── windowOrdinal
├── mode
├── trainRange
├── validationRange
├── forwardRange
├── requiredWarmupCapacity
├── windowDefinitionHash
└── immutable
```

------------------------------------------------------------------------

# 62. WindowDefinitionHash

对：

``` text
walkForwardDefinitionHash
windowOrdinal
mode
trainRange sequence/time
validationRange sequence/time
forwardRange sequence/time
plannerVersion
```

生成：

``` text
SHA-256
```

不包含：

``` text
UUID
createdAt
```

------------------------------------------------------------------------

# 63. WindowPlan

建议：

``` text
WalkForwardWindowPlan
├── windowPlanId
├── walkForwardStudyId
├── definitionHash
├── plannerVersion
├── datasetRevisionId
├── datasetDataHash
├── candidateUniverseHash
├── maxRequiredWarmupBars
├── windowCount
├── windows
├── windowPlanHash
└── createdAt
```

------------------------------------------------------------------------

# 64. Planner Version

V1：

``` text
WALK_FORWARD_WINDOW_PLANNER_V1
```

Window generation semantics 未来变化时必须升级 planner version。

------------------------------------------------------------------------

# 65. WindowPlanHash

对 canonical：

``` text
walkForwardDefinitionHash
plannerVersion
datasetRevisionId
datasetDataHash
candidateUniverseHash
maxRequiredWarmupBars
ordered windowDefinitionHashes
```

生成：

``` text
SHA-256
```

------------------------------------------------------------------------

# 66. Deterministic Plan

同一：

``` text
Definition
DatasetRevision
CandidateUniverse
PlannerVersion
```

必须生成：

``` text
same window count
same sequence boundaries
same time boundaries
same WindowDefinitionHashes
same WindowPlanHash
```

------------------------------------------------------------------------

# 67. No Random Window Generation

V1 不支持：

``` text
random windows
bootstrap windows
random date sampling
```

未来如果需要，必须冻结 random seed 并作为独立研究模式。

------------------------------------------------------------------------

# 68. Chronological Invariant Within Window

必须满足：

``` text
trainStart <= trainEnd
trainEnd < validationStart
validationStart <= validationEnd
validationEnd < forwardStart
forwardStart <= forwardEnd
```

并且：

``` text
validationStart = trainEnd + 1
forwardStart = validationEnd + 1
```

V1 phase 内不留 gap。

------------------------------------------------------------------------

# 69. Forward Window Invariant

因为：

``` text
stepBars = forwardBars
```

相邻 Window 的 FORWARD：

``` text
previous.forwardEnd + 1
=
next.forwardStart
```

在 V1 正常 plan 中应成立。

------------------------------------------------------------------------

# 70. TRAIN Overlap

ROLLING 的相邻 TRAIN 通常大量重叠。

这是正常的。

例如：

``` text
trainBars = 1000
forwardBars = 100
```

下一 Window 只向前滚动 100 bars。

------------------------------------------------------------------------

# 71. ANCHORED Train Growth

ANCHORED：

``` text
Window N+1.trainStart
=
Window N.trainStart
```

且：

``` text
Window N+1.trainEnd
>
Window N.trainEnd
```

------------------------------------------------------------------------

# 72. Role Reuse Across Windows

某个时间段可能：

``` text
Window N = FORWARD
Window N+1 = VALIDATION or TRAIN history
```

这是允许的。

Window phase 是：

``` text
relative to a specific Window
```

不是 Kline 的永久属性。

------------------------------------------------------------------------

# 73. No-Look-Ahead Contract

对 Window `W`，必须建立：

``` text
TrainDataView
ValidationDataView
ForwardDataView
```

语义：

``` text
TRAIN logic
can access only <= TRAIN end

VALIDATION logic
can access only <= VALIDATION end
and cannot access FORWARD

FORWARD execution
can advance only event-by-event
within FORWARD
```

------------------------------------------------------------------------

# 74. Repository Queries Are Not Research Boundary

禁止通过普通 DB 查询：

``` text
SELECT all dataset rows
```

然后把完整 List 交给 Strategy/Experiment 代码，再"约定不看未来"。

Research boundary 必须由：

``` text
BacktestRun range
Replay feed
incremental history window
```

结构性保证。

------------------------------------------------------------------------

# 75. No Future Metric Access

TRAIN 阶段不得查询：

``` text
validation MetricSnapshot
forward MetricSnapshot
```

VALIDATION 阶段不得查询：

``` text
forward MetricSnapshot
```

即使这些数据因为重跑/历史缓存已经存在数据库中。

------------------------------------------------------------------------

# 76. Existing Cached Results Do Not Remove Leakage Rules

如果系统过去已经对同一日期做过 Backtest：

``` text
future result exists in DB
```

当前 Walk-Forward 仍必须按 phase boundary 隔离。

"数据已经算过"不代表当前研究可以提前读取。

------------------------------------------------------------------------

# 77. Candidate Generation Must Precede Forward Observation

正式 Candidate Universe 在 Study READY 前冻结。

因此不能：

``` text
see Window 1 FORWARD
→ add Candidate
→ continue same Study
```

------------------------------------------------------------------------

# 78. Candidate Selection Boundary

08A 不定义 Candidate ranking/selection algorithm。

但必须固定以下约束：

``` text
selection for Window W
must be finalized before W.FORWARD starts
```

并且 selection 输入最多只能来自：

``` text
frozen Candidate Universe
TRAIN facts
VALIDATION facts
pre-frozen selection configuration
```

不能来自该 Window FORWARD。

具体 SelectionRecord 与 Runner 在后续规格定义。

------------------------------------------------------------------------

# 79. Manual Selection Also Must Be Auditable

未来即使允许人工选择 Candidate，也必须：

``` text
record selected candidate
record selection time
record allowed input facts
freeze before FORWARD
```

不能在看过 FORWARD 结果后回填"当时会选择这个 Candidate"。

------------------------------------------------------------------------

# 80. Window Plan Does Not Contain Selection Result

`WalkForwardWindowPlan` 只描述：

``` text
when
```

不描述：

``` text
which candidate wins
```

这样 Window Plan 在任何执行结果产生前就能冻结。

------------------------------------------------------------------------

# 81. Dataset Boundary Validation

每个 Window 的：

``` text
trainRange
validationRange
forwardRange
warm-up capacity
```

必须完全位于同一：

``` text
HistoricalDatasetRevision
```

内。

------------------------------------------------------------------------

# 82. Dataset Quality

WalkForwardDefinition READY 要求 Dataset：

``` text
READY
HEALTHY
```

并满足 06A 的正式 gap/duplicate/price/time validation。

------------------------------------------------------------------------

# 83. No Synthetic Gap Fill

Walk-Forward Planner 不负责：

``` text
generate missing candles
forward fill
zero-volume fill
```

如果 Dataset 不符合正式质量要求：

``` text
Definition invalid
```

------------------------------------------------------------------------

# 84. Boundary Time Source

Window `startOpenTime/endOpenTime` 必须从 Dataset row 本身读取。

不要通过：

``` text
start + barCount * interval
```

生成并假定存在。

sequence 是权威规划索引，Dataset Kline time 是权威时间事实。

------------------------------------------------------------------------

# 85. Event Time

后续 replay 仍遵循 06A/06C：

``` text
evaluation identity/range → Kline openTime
ReplayQspClock event time → Kline closeTime
```

Window Planner 不改变这一语义。

------------------------------------------------------------------------

# 86. UTC

所有 Window 时间：

``` text
Instant / UTC
```

不得使用：

``` text
system local timezone
browser timezone
JVM default timezone
```

参与研究 identity/hash。

------------------------------------------------------------------------

# 87. Definition Validation

进入 READY 前至少验证：

``` text
Dataset exists and READY
Dataset hash matches
symbol matches
interval matches
Candidate Universe non-empty
Candidate Universe hash valid
Baseline StrategyVersion immutable
all materialized Candidate StrategyVersions immutable
trainBars > 0
validationBars > 0
forwardBars > 0
stepBars = forwardBars
minimumWindowCount > 0
maxWindowCount absent or >= minimumWindowCount
requested boundaries exist exactly in Dataset
warm-up capacity available
at least minimumWindowCount can be generated
all Window invariants hold
research condition references resolvable
runtimeCodeRevision present
```

------------------------------------------------------------------------

# 88. Validation Result

建议：

``` text
WalkForwardValidationResult
├── valid
├── reasonCodes
├── evidence
├── generatedWindowCount
├── maxRequiredWarmupBars
├── firstWindowStart
├── lastWindowForwardEnd
└── validatedAt
```

------------------------------------------------------------------------

# 89. Validation Reason Codes

建议：

``` text
WALK_FORWARD_DATASET_NOT_READY
WALK_FORWARD_DATASET_HASH_MISMATCH
WALK_FORWARD_SYMBOL_MISMATCH
WALK_FORWARD_INTERVAL_MISMATCH
WALK_FORWARD_EMPTY_CANDIDATE_UNIVERSE
WALK_FORWARD_CANDIDATE_UNIVERSE_INVALID
WALK_FORWARD_INVALID_TRAIN_BARS
WALK_FORWARD_INVALID_VALIDATION_BARS
WALK_FORWARD_INVALID_FORWARD_BARS
WALK_FORWARD_INVALID_STEP_BARS
WALK_FORWARD_UNSUPPORTED_WINDOW_MODE
WALK_FORWARD_BOUNDARY_NOT_FOUND
WALK_FORWARD_INSUFFICIENT_WARMUP_HISTORY
WALK_FORWARD_INSUFFICIENT_DATA
WALK_FORWARD_TOO_FEW_WINDOWS
WALK_FORWARD_WINDOW_OVERFLOW
WALK_FORWARD_RESEARCH_CONDITION_INVALID
WALK_FORWARD_RUNTIME_REVISION_MISSING
WALK_FORWARD_PLAN_HASH_MISMATCH
```

------------------------------------------------------------------------

# 90. Evidence

例如：

``` json
{
  "requiredWarmupBars": "200",
  "availableWarmupBars": "120",
  "requestedTrainBars": "5760",
  "validationBars": "672",
  "forwardBars": "672",
  "generatedWindowCount": "2",
  "minimumWindowCount": "3"
}
```

数值 evidence 必须结构化，不依赖解析日志文本。

------------------------------------------------------------------------

# 91. Definition Hash

`WalkForwardDefinition.definitionHash` 至少覆盖：

``` text
datasetRevisionId
datasetDataHash
symbol
interval
candidateUniverseHash
researchConditionTemplate canonical form
windowPlanDefinition canonical form
runtimeCodeRevision
schemaVersion
```

------------------------------------------------------------------------

# 92. Hash Canonicalization

必须复用 QSP 既有 canonical serialization 规则。

包括：

``` text
stable field order
stable enum text
UTC instant format
canonical decimal format
ordered candidate hashes
explicit null semantics
```

------------------------------------------------------------------------

# 93. Hash Must Exclude Operational Fields

不得包含：

``` text
createdAt
updatedAt
rowVersion
database UUID generated only for persistence
validation duration
```

------------------------------------------------------------------------

# 94. Persistence --- walk_forward_study

建议：

``` text
walk_forward_study
```

字段：

``` text
id UUID PRIMARY KEY
name VARCHAR NOT NULL
description TEXT NULL
definition_id UUID NULL
status VARCHAR NOT NULL
created_by VARCHAR NOT NULL
row_version BIGINT NOT NULL
created_at TIMESTAMPTZ NOT NULL
updated_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 95. Persistence --- walk_forward_definition

建议：

``` text
walk_forward_definition
```

字段：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL UNIQUE
dataset_revision_id UUID NOT NULL
dataset_data_hash VARCHAR NOT NULL
symbol VARCHAR NOT NULL
interval VARCHAR NOT NULL
candidate_universe_json JSONB NOT NULL
candidate_universe_hash VARCHAR NOT NULL
research_condition_json JSONB NOT NULL
window_plan_definition_json JSONB NOT NULL
runtime_code_revision VARCHAR NOT NULL
definition_hash VARCHAR NOT NULL
schema_version INT NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 96. Persistence --- walk_forward_window_plan

建议：

``` text
walk_forward_window_plan
```

字段：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL UNIQUE
definition_hash VARCHAR NOT NULL
planner_version VARCHAR NOT NULL
dataset_revision_id UUID NOT NULL
dataset_data_hash VARCHAR NOT NULL
candidate_universe_hash VARCHAR NOT NULL
max_required_warmup_bars BIGINT NOT NULL
window_count BIGINT NOT NULL
window_plan_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 97. Persistence --- walk_forward_window

建议：

``` text
walk_forward_window
```

字段：

``` text
id UUID PRIMARY KEY
window_plan_id UUID NOT NULL
window_key VARCHAR NOT NULL
window_ordinal BIGINT NOT NULL
mode VARCHAR NOT NULL

train_start_sequence BIGINT NOT NULL
train_end_sequence BIGINT NOT NULL
train_start_time TIMESTAMPTZ NOT NULL
train_end_time TIMESTAMPTZ NOT NULL
train_bar_count BIGINT NOT NULL

validation_start_sequence BIGINT NOT NULL
validation_end_sequence BIGINT NOT NULL
validation_start_time TIMESTAMPTZ NOT NULL
validation_end_time TIMESTAMPTZ NOT NULL
validation_bar_count BIGINT NOT NULL

forward_start_sequence BIGINT NOT NULL
forward_end_sequence BIGINT NOT NULL
forward_start_time TIMESTAMPTZ NOT NULL
forward_end_time TIMESTAMPTZ NOT NULL
forward_bar_count BIGINT NOT NULL

required_warmup_capacity BIGINT NOT NULL
window_definition_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL

UNIQUE(window_plan_id, window_ordinal)
UNIQUE(window_plan_id, window_key)
```

------------------------------------------------------------------------

# 98. Window Rows Immutable

WindowPlan READY 后：

``` text
walk_forward_window
```

不得 UPDATE 时间边界。

如果 Planner 逻辑或研究参数变化：

``` text
new WalkForwardStudy
```

------------------------------------------------------------------------

# 99. No Hard Delete After READY

READY 之后：

``` text
Definition
WindowPlan
Window rows
```

不 hard delete。

可以未来增加：

``` text
ARCHIVED visibility
```

但不能破坏研究 lineage。

------------------------------------------------------------------------

# 100. Build Transaction Strategy

Window 数量通常远小于 Dataset Kline 数量。

V1 可在一个 bounded transaction 中：

``` text
persist WindowPlan
persist Window rows
freeze READY
```

前提是 `maxWindowCount` 有合理 guard。

------------------------------------------------------------------------

# 101. Window Count Guard

建议平台配置：

``` text
qsp.walk-forward.max-window-count
```

防止错误参数生成极大量 Window。

超出：

``` text
WALK_FORWARD_WINDOW_COUNT_LIMIT_EXCEEDED
```

------------------------------------------------------------------------

# 102. No Giant JSON-Only Domain

数据库可使用 JSONB 保存冻结 Definition。

但 Java Domain 必须使用 typed：

``` text
WalkForwardDefinition
WalkForwardWindowPlanDefinition
WindowRange
WalkForwardWindow
```

不要把核心规则写成：

``` text
Map<String, Object>
JsonNode everywhere
```

------------------------------------------------------------------------

# 103. Public API

建议：

``` text
CreateWalkForwardStudyCommand
UpdateWalkForwardDefinitionCommand
ValidateWalkForwardStudyCommand
FreezeWalkForwardStudyCommand
GetWalkForwardStudyQuery
GetWalkForwardDefinitionQuery
GetWalkForwardWindowPlanQuery
ListWalkForwardWindowsQuery
CloneWalkForwardStudyCommand
```

08A 不要求：

``` text
StartWalkForwardCommand
```

其执行语义由后续 Runner 规格定义。

------------------------------------------------------------------------

# 104. Window Planner Interface

建议：

``` java
public interface WalkForwardWindowPlanner {

    WalkForwardWindowPlan plan(
        WalkForwardDefinition definition,
        HistoricalDatasetDescriptor dataset,
        WarmupRequirementSummary warmupRequirements
    );
}
```

------------------------------------------------------------------------

# 105. Planner Must Be Pure

`WalkForwardWindowPlanner` 不应：

``` text
query database
call Binance
call AI
run Backtest
calculate Strategy metrics
read system wall clock
```

输入完整后：

``` text
same input → same plan
```

------------------------------------------------------------------------

# 106. Application Service Responsibility

Application 层负责：

``` text
load Dataset descriptor
load Strategy/Candidate definitions
resolve warm-up requirements
call pure Planner
validate plan
persist Definition + Plan
publish events
```

------------------------------------------------------------------------

# 107. WarmupRequirementSummary

建议：

``` text
WarmupRequirementSummary
├── baselineRequiredBars
├── candidateRequiredBarsByDefinitionHash
├── maxRequiredBars
├── resolverVersion
└── summaryHash
```

------------------------------------------------------------------------

# 108. Warm-Up Resolver

必须复用 Indicator/Strategy requirement semantics。

不要在 Walk-Forward 里硬编码：

``` text
EMA = period
MACD = 26
RSI = 14
```

具体 warm-up requirement 由正式 Indicator framework 提供。

------------------------------------------------------------------------

# 109. Warm-Up Resolver Version

如果 warm-up resolution 语义影响 Plan 的第一个可用 Window：

``` text
resolverVersion
```

必须进入 Definition/Plan 可审计事实或其 hash projection。

------------------------------------------------------------------------

# 110. Candidate With Larger Warm-Up

如果新增 Candidate 导致：

``` text
maxRequiredWarmupBars
```

变大，则 CandidateUniverseHash 改变，WindowPlan 也可能改变。

因此不能把 Candidate Universe 在 READY 后扩展。

------------------------------------------------------------------------

# 111. First Window Determinism

如果未显式指定 first train start：

``` text
firstTrainStartSequence
=
datasetFirstSequence + maxRequiredWarmupBars
```

前提：

``` text
sequence numbering is contiguous for DatasetRevision
```

------------------------------------------------------------------------

# 112. Explicit First Start With Warm-Up

如果用户显式指定 first train start，但之前可用 bars 少于 max warm-up：

``` text
validation fails
```

不要自动把 start 往后移动。

------------------------------------------------------------------------

# 113. Explicit Last End

如果用户显式指定 last forward end：

Planner 只生成：

``` text
forwardEnd <= requestedLastForwardEnd
```

的完整 Window。

------------------------------------------------------------------------

# 114. Plan Boundary Metadata

Query 返回时应同时展示：

``` text
Dataset available first/last Kline
effective first train start
effective last forward end
unused prefix bars
unused suffix bars
window count
```

便于研究者理解为什么某些数据未进入正式 evaluation。

------------------------------------------------------------------------

# 115. Unused Prefix

Dataset 开头用于：

``` text
warm-up
```

的 bars 不属于 TRAIN evaluation。

这是正常的。

------------------------------------------------------------------------

# 116. Unused Suffix

如果 Dataset 末尾不足完整 FORWARD：

``` text
unused suffix
```

保留但不进入最后 Window。

不能自动创建 partial Window。

------------------------------------------------------------------------

# 117. No Window Based on Processing Time

Window generation 只依赖：

``` text
Dataset event time / sequence
```

不依赖：

``` text
Study createdAt
server time
current date
```

------------------------------------------------------------------------

# 118. QspClock

Window Planner 本身不需要 `QspClock.now()` 决定边界。

如果需要记录：

``` text
createdAt
validatedAt
```

由 Application 层使用 QspClock。

这些 operational timestamp 不进入 WindowPlanHash。

------------------------------------------------------------------------

# 119. Definition Edit Rules

DRAFT 可修改。

VALIDATING 时：

``` text
reject concurrent edit
```

READY 后：

``` text
immutable
```

Clone 才能继续研究变体。

------------------------------------------------------------------------

# 120. Optimistic Locking

`WalkForwardStudy` 使用：

``` text
rowVersion
```

防止两个用户/请求同时：

``` text
edit
validate
freeze
```

导致 Definition 与 Plan 不一致。

------------------------------------------------------------------------

# 121. Freeze Atomicity

进入 READY 时必须保证：

``` text
DefinitionHash persisted
WindowPlan persisted
all Window rows persisted
WindowPlanHash persisted
Study status = READY
```

形成一致 commit。

不能出现：

``` text
READY study
but missing windows
```

------------------------------------------------------------------------

# 122. Events

建议：

``` text
WalkForwardStudyCreatedEvent
WalkForwardStudyValidatedEvent
WalkForwardStudyReadyEvent
WalkForwardPlanCreatedEvent
```

08A 不发布：

``` text
WalkForwardStartedEvent
WindowCompletedEvent
```

这些属于后续 Runner。

------------------------------------------------------------------------

# 123. Event Payload

只携带：

``` text
walkForwardStudyId
definitionHash
windowPlanHash
windowCount
occurredAt
```

不要在事件中塞完整 Candidate Universe / Window JSON。

------------------------------------------------------------------------

# 124. Frontend --- Definition Page

至少展示：

``` text
Study name/status
Dataset revision/hash
Symbol
Interval
Baseline StrategyVersion
Candidate count
CandidateUniverseHash
Window Mode
Train Bars
Validation Bars
Forward Bars
Step Bars
First Train Start
Last Forward End
Minimum Window Count
Generated Window Count
Max Required Warm-Up Bars
DefinitionHash
WindowPlanHash
```

------------------------------------------------------------------------

# 125. Frontend --- Window Timeline

建议以表格/时间轴展示：

``` text
Window
TRAIN start/end
VALIDATION start/end
FORWARD start/end
bar counts
```

必须让用户能直观看到：

``` text
ROLLING vs ANCHORED
```

------------------------------------------------------------------------

# 126. No Result Metrics on 08A Plan Screen

Window Plan 本身是执行前事实。

不要把尚未执行的：

``` text
Return
PnL
Win Rate
```

混入 Plan Domain。

------------------------------------------------------------------------

# 127. Validation Preview

DRAFT 可以调用：

``` text
PreviewWalkForwardPlan
```

返回临时 plan preview。

但 preview：

``` text
not authoritative
not executable
not immutable research record
```

正式执行只能使用 READY 时冻结的 WindowPlan。

------------------------------------------------------------------------

# 128. Preview Hash

可以计算 preview hash 供 UI 显示。

但只有 Freeze 后持久化的：

``` text
windowPlanHash
```

是正式研究 identity。

------------------------------------------------------------------------

# 129. Observability Metrics

建议：

``` text
qsp_walk_forward_validation_total{result}
qsp_walk_forward_plan_created_total{mode}
qsp_walk_forward_window_count
qsp_walk_forward_plan_failure_total{reason}
```

------------------------------------------------------------------------

# 130. Avoid High Cardinality

不要用：

``` text
walkForwardStudyId
windowId
candidateId
```

作为常规 Micrometer tag。

------------------------------------------------------------------------

# 131. Structured Logs

建议字段：

``` text
walkForwardStudyId
definitionHash
windowPlanHash
datasetRevisionId
mode
windowCount
trainBars
validationBars
forwardBars
maxRequiredWarmupBars
reasonCode
```

------------------------------------------------------------------------

# 132. Test --- Rolling Formula

给定：

``` text
S0 = 200
T = 1000
V = 100
F = 100
D = 100
```

断言 Window 1：

``` text
TRAIN      200..1199
VALIDATION 1200..1299
FORWARD    1300..1399
```

Window 2：

``` text
TRAIN      300..1299
VALIDATION 1300..1399
FORWARD    1400..1499
```

------------------------------------------------------------------------

# 133. Test --- Anchored Formula

同样参数。

Window 1：

``` text
TRAIN      200..1199
VALIDATION 1200..1299
FORWARD    1300..1399
```

Window 2：

``` text
TRAIN      200..1299
VALIDATION 1300..1399
FORWARD    1400..1499
```

------------------------------------------------------------------------

# 134. Test --- Forward Adjacency

连续 Window：

``` text
previous.forwardEnd + 1
=
next.forwardStart
```

------------------------------------------------------------------------

# 135. Test --- No Partial Final Window

剩余 Dataset 只有：

``` text
99 bars
```

而 `forwardBars=100`。

断言：

``` text
no final partial window
```

------------------------------------------------------------------------

# 136. Test --- Warm-Up Capacity

Dataset first sequence = 1。

`maxRequiredWarmupBars=200`。

未指定 start。

断言：

``` text
firstTrainStartSequence = 201
```

------------------------------------------------------------------------

# 137. Test --- Explicit Start Insufficient Warm-Up

指定：

``` text
firstTrainStartSequence = 100
maxRequiredWarmupBars = 200
```

断言：

``` text
WALK_FORWARD_INSUFFICIENT_WARMUP_HISTORY
```

------------------------------------------------------------------------

# 138. Test --- Boundary Must Exist

用户指定一个不对应 Dataset Kline openTime 的时间。

断言：

``` text
WALK_FORWARD_BOUNDARY_NOT_FOUND
```

不自动 round。

------------------------------------------------------------------------

# 139. Test --- Dataset Hash Mismatch

Definition 保存的 `datasetDataHash` 与 DatasetRevision 不一致。

断言：

``` text
validation fails
```

------------------------------------------------------------------------

# 140. Test --- Candidate Universe Determinism

相同 Baseline + ParameterSpace + materializerVersion。

断言：

``` text
same candidateDefinitionHashes
same candidateUniverseHash
```

------------------------------------------------------------------------

# 141. Test --- Candidate Order Independence

如果数据库返回 Candidate 行顺序不同：

canonicalize 后：

``` text
same candidateUniverseHash
```

------------------------------------------------------------------------

# 142. Test --- Candidate Addition Changes Plan Identity

增加一个 Candidate，且 CandidateUniverseHash 改变。

即使 Window 时间边界偶然不变：

``` text
WindowPlanHash must change
```

------------------------------------------------------------------------

# 143. Test --- Candidate Warm-Up Changes First Window

增加一个需要更长 warm-up 的 Candidate。

断言未显式 start 时：

``` text
effective first train start moves forward
```

并产生新 WindowPlanHash。

------------------------------------------------------------------------

# 144. Test --- Definition Hash Determinism

只改变：

``` text
createdAt
rowVersion
```

DefinitionHash 不变。

改变：

``` text
trainBars
```

DefinitionHash 改变。

------------------------------------------------------------------------

# 145. Test --- WindowPlan Hash Determinism

相同 input 重建两次：

``` text
same WindowDefinitionHashes
same WindowPlanHash
```

------------------------------------------------------------------------

# 146. Test --- Planner Has No Wall-Clock Dependency

在不同系统时间运行 Planner：

``` text
same plan
```

------------------------------------------------------------------------

# 147. Test --- UTC

JVM default timezone 分别设为：

``` text
UTC
Asia/Seoul
America/New_York
```

相同 Dataset/Definition：

``` text
same Plan
same Hash
```

------------------------------------------------------------------------

# 148. Test --- Validation Bars Cannot Be Zero

``` text
validationBars = 0
```

V1 validation fails。

------------------------------------------------------------------------

# 149. Test --- Step Must Equal Forward

``` text
stepBars != forwardBars
```

V1 validation fails。

------------------------------------------------------------------------

# 150. Test --- Minimum Window Count

Definition：

``` text
minimumWindowCount = 5
```

Dataset 只能生成 4。

断言：

``` text
WALK_FORWARD_TOO_FEW_WINDOWS
```

------------------------------------------------------------------------

# 151. Test --- Max Window Count

可生成 100，配置：

``` text
maxWindowCount = 20
```

断言：

``` text
exactly first 20 chronological windows
```

------------------------------------------------------------------------

# 152. Test --- Platform Window Count Guard

用户请求可生成超过平台上限。

断言：

``` text
WALK_FORWARD_WINDOW_COUNT_LIMIT_EXCEEDED
```

------------------------------------------------------------------------

# 153. Test --- Phase Chronology

对所有 Window：

``` text
TRAIN < VALIDATION < FORWARD
```

且 phase 之间无 overlap。

------------------------------------------------------------------------

# 154. Test --- Rolling Train Length

所有 ROLLING Window：

``` text
trainBarCount = trainBars
```

------------------------------------------------------------------------

# 155. Test --- Anchored Train Growth

ANCHORED：

``` text
Window i+1 trainBarCount
=
Window i trainBarCount + stepBars
```

------------------------------------------------------------------------

# 156. Test --- Validation Length Stable

所有 Window：

``` text
validationBarCount = validationBars
```

------------------------------------------------------------------------

# 157. Test --- Forward Length Stable

所有 Window：

``` text
forwardBarCount = forwardBars
```

------------------------------------------------------------------------

# 158. Test --- No Future Rows in Train View

构造未来极端 Kline。

断言 TRAIN phase history provider：

``` text
cannot access it
```

------------------------------------------------------------------------

# 159. Test --- No Forward Metrics in Validation

预先在数据库放入相同日期的旧 Forward Backtest result。

断言当前 Window VALIDATION research path：

``` text
cannot resolve it as allowed input
```

------------------------------------------------------------------------

# 160. Test --- Warm-Up Has No Trading

Phase warm-up bars 经过 replay。

断言：

``` text
no TradingIntent
no Order
no Fill
no Position
```

------------------------------------------------------------------------

# 161. Test --- Portfolio Reset Contract

TRAIN 结束有 Position。

VALIDATION 独立 Backtest 启动。

断言：

``` text
initial portfolio equals frozen InitialPortfolioDefinition
not TRAIN ending portfolio
```

------------------------------------------------------------------------

# 162. Test --- Window Rows Immutable

Study READY 后尝试修改：

``` text
forward_end_time
```

Application 层拒绝。

------------------------------------------------------------------------

# 163. Test --- Freeze Atomicity

模拟持久化某 Window 时失败。

断言：

``` text
Study not READY
no authoritative partial Plan
```

------------------------------------------------------------------------

# 164. Test --- Optimistic Locking

两个并发请求修改 DRAFT Definition。

断言一个成功，一个：

``` text
optimistic lock conflict
```

------------------------------------------------------------------------

# 165. Test --- Architecture Boundary

ArchUnit / Spring Modulith：

`experiment` Walk-Forward code 不得访问：

``` text
market.internal
strategy.internal
backtest.internal
portfolio.internal
trading.internal
```

只通过 Public API / typed domain contract。

------------------------------------------------------------------------

# 166. Testcontainers

至少覆盖：

``` text
Study persistence
Definition uniqueness
Plan uniqueness
Window ordinal uniqueness
Window key uniqueness
READY freeze
optimistic locking
hash persistence
restart/reload equivalence
```

------------------------------------------------------------------------

# 167. Implementation Tasks

## Task 1 --- Create WalkForward Domain

实现：

``` text
WalkForwardStudy
WalkForwardStatus
WalkForwardDefinition
WalkForwardMode
```

## Task 2 --- Implement Candidate Universe

复用 07A ParameterSpace / Candidate semantics，生成：

``` text
candidateUniverseHash
```

## Task 3 --- Implement ResearchConditionTemplate

冻结跨 Window 不变条件。

## Task 4 --- Implement WindowPlanDefinition

支持：

``` text
ROLLING
ANCHORED
trainBars
validationBars
forwardBars
stepBars
boundaries
window count limits
```

## Task 5 --- Implement WindowRange

使用：

``` text
sequence + openTime + inclusive range
```

## Task 6 --- Implement WarmupRequirementSummary

从正式 Strategy/Indicator requirements 解析最大 warm-up。

## Task 7 --- Implement Pure Window Planner

实现 ROLLING / ANCHORED 公式。

## Task 8 --- Implement Plan Validation

覆盖：

``` text
dataset
boundaries
warm-up
minimum windows
window guard
phase chronology
```

## Task 9 --- Implement Hashes

实现：

``` text
definitionHash
candidateUniverseHash
windowDefinitionHash
windowPlanHash
```

## Task 10 --- Implement Freeze Workflow

``` text
DRAFT
→ VALIDATING
→ READY
```

并保证 atomicity。

## Task 11 --- Implement Persistence

Flyway + jOOQ：

``` text
walk_forward_study
walk_forward_definition
walk_forward_window_plan
walk_forward_window
```

## Task 12 --- Implement Public API

Create / Update / Validate / Freeze / Query / Clone。

## Task 13 --- Implement Preview

DRAFT plan preview 与正式 frozen plan 分离。

## Task 14 --- Implement Frontend Projection

Definition summary + Window timeline/table。

## Task 15 --- Add Tests

覆盖 formulas、hashes、warm-up、boundaries、immutability、no-look-ahead
contract、architecture。

------------------------------------------------------------------------

# 168. Acceptance Criteria

完成本规格后必须满足：

1.  Walk-Forward 属于 `experiment` 模块。
2.  V1 不新增 Walk-Forward microservice。
3.  WalkForwardStudy 有正式 lifecycle。
4.  READY 后 Definition immutable。
5.  READY 后 WindowPlan immutable。
6.  修改正式定义必须 clone/new Study。
7.  Walk-Forward 只使用 READY HistoricalDatasetRevision。
8.  DatasetRevisionId 被冻结。
9.  DatasetDataHash 被冻结。
10. V1 一个 Study 只支持一个 symbol。
11. V1 一个 Study 只支持一个 interval。
12. Candidate Universe 在 READY 前冻结。
13. ParameterSpace 复用 07A。
14. Candidate canonicalization 复用 07A。
15. Candidate identity 不依赖 Window metrics。
16. Candidate identity 不依赖 FORWARD data。
17. CandidateUniverseHash 可确定性计算。
18. READY 后不能增加 Candidate。
19. READY 后不能删除 Candidate。
20. ResearchConditionTemplate 被冻结。
21. InitialPortfolioDefinition 跨 Window 固定。
22. ExecutionModel 跨 Window 固定。
23. Fee/Slippage semantics 跨 Window 固定。
24. TradingRulesRevision 跨 Window 固定。
25. MetricDefinition 跨 Window 固定。
26. EvaluatorDefinition 跨 Window固定。
27. RuntimeCodeRevision 跨 Window 固定。
28. Clock semantics 跨 Window 固定。
29. Signal initialization policy 跨 Window 固定。
30. TRAIN/VALIDATION/FORWARD 正式分离。
31. TRAIN 在 VALIDATION 之前。
32. VALIDATION 在 FORWARD 之前。
33. TRAIN 不可访问 VALIDATION/FORWARD future data。
34. VALIDATION 不可访问 FORWARD future data。
35. FORWARD 按 replay event 顺序推进。
36. 后续 Window 可使用已成为过去的早期 Window 数据。
37. WindowRange 使用 Dataset sequence。
38. WindowRange 使用 Kline openTime。
39. Range 为 start/end inclusive。
40. barCount 公式正确。
41. V1 只支持固定 progression interval。
42. WindowPlanDefinition 有 mode。
43. V1 支持 ROLLING。
44. V1 支持 ANCHORED。
45. trainBars \> 0。
46. validationBars \> 0。
47. forwardBars \> 0。
48. stepBars \> 0。
49. V1 stepBars = forwardBars。
50. V1 Forward windows 不 overlap。
51. V1 Forward windows 不故意留 gap。
52. V1 不支持 partial final Window。
53. first train boundary 必须精确匹配 Dataset Kline。
54. last forward boundary 必须精确匹配 Dataset Kline。
55. 不自动 round 用户时间边界。
56. 未指定 first start 时考虑 max warm-up。
57. Warm-Up 与 TRAIN evaluation 分离。
58. maxRequiredWarmupBars 来自 Candidate Universe。
59. Warm-Up requirement 不硬编码 indicator type。
60. 实际 Backtest 可按 Candidate 解析自己的 effective warm-up。
61. 第一 Window 必须有足够 warm-up prefix。
62. VALIDATION/FORWARD 可使用过去 Kline 做 warm-up。
63. Warm-Up 不产生 TradingIntent。
64. Warm-Up 不产生 Order。
65. Warm-Up 不产生 Fill。
66. Warm-Up 不产生 Position。
67. TRAIN Portfolio 不带入 VALIDATION。
68. VALIDATION Portfolio 不带入 FORWARD。
69. Window N Portfolio 不带入 Window N+1。
70. ROLLING formula 正确。
71. ANCHORED formula 正确。
72. ROLLING train length 固定。
73. ANCHORED train start 固定。
74. ANCHORED train length随 Window 推进增长。
75. Validation length固定。
76. Forward length固定。
77. Window stop condition 正确。
78. Window ordinal 稳定。
79. Window key 稳定。
80. WindowDefinitionHash deterministic。
81. WindowPlan 包含 ordered Windows。
82. PlannerVersion 被记录。
83. WindowPlanHash deterministic。
84. Plan hash 不依赖 UUID。
85. Plan hash 不依赖 createdAt。
86. Planner 不使用 random。
87. Planner 不读取 system wall clock 决定边界。
88. Planner 是 pure deterministic service。
89. Phase chronology invariant 被验证。
90. Window phase 内无 overlap。
91. Window phase 内无 gap。
92. Forward adjacency 被验证。
93. Role reuse across Windows 被允许。
94. No-look-ahead 由结构边界保证，不靠开发约定。
95. 完整 Dataset List 不直接暴露给 Strategy research path。
96. 已缓存 future result 不可绕过 phase boundary。
97. Candidate Universe 必须在 Forward observation 前冻结。
98. Selection 必须在对应 Window FORWARD 前冻结。
99. 08A WindowPlan 不包含 winner/selection result。
100. Dataset quality 不合格不能 READY。
101. Planner 不 synthetic gap-fill。
102. Boundary time 从 Dataset row 读取。
103. Replay event time 仍使用 Kline closeTime。
104. 所有研究时间使用 Instant/UTC。
105. Definition validation 有 structured reason codes。
106. Validation evidence 结构化。
107. DefinitionHash 覆盖 Dataset/Candidate/Window/Research Conditions。
108. CandidateUniverseHash 进入 Definition identity。
109. RuntimeCodeRevision 进入 DefinitionHash。
110. Operational timestamp 不进入 DefinitionHash。
111. `walk_forward_study` 持久化。
112. `walk_forward_definition` 持久化。
113. `walk_forward_window_plan` 持久化。
114. `walk_forward_window` 持久化。
115. Window ordinal 数据库唯一。
116. Window key 数据库唯一。
117. READY Window rows 不可编辑。
118. READY 后不 hard delete正式 Definition/Plan。
119. Window count 有平台 guard。
120. Java Domain 使用 typed model。
121. 核心规则不依赖 JsonNode/Map。
122. Public API 不暴露 internal repository。
123. WindowPlanner interface 已实现。
124. Application 层负责加载依赖和持久化。
125. WarmupRequirementSummary 可审计。
126. Warm-Up resolver version 可审计。
127. Candidate warm-up 变化可改变有效 Plan。
128. 显式 first start 不足 warm-up 时失败，不自动移动。
129. 显式 last end 不生成越界 Window。
130. Query 可展示 unused prefix/suffix。
131. Window generation 不依赖 Study 创建日期。
132. DRAFT 可编辑。
133. VALIDATING 防止并发 edit。
134. READY immutable。
135. Study 使用 optimistic locking。
136. Freeze 保证 Definition/Plan/Windows/READY 一致。
137. Application Events after commit。
138. Plan Preview 不是正式 executable plan。
139. 正式 Plan 有 WindowPlanHash。
140. Frontend 可展示 ROLLING/ANCHORED timeline。
141. Frontend 可展示 Dataset/Candidate/Plan hashes。
142. 08A Plan 不混入未执行 performance metrics。
143. Micrometer 避免高基数 Study/Window ID tags。
144. Rolling Formula Test 通过。
145. Anchored Formula Test 通过。
146. Forward Adjacency Test 通过。
147. No Partial Final Window Test 通过。
148. Warm-Up Capacity Test 通过。
149. Explicit Start Insufficient Warm-Up Test 通过。
150. Boundary Must Exist Test 通过。
151. Dataset Hash Mismatch Test 通过。
152. Candidate Universe Determinism Test 通过。
153. Candidate Order Independence Test 通过。
154. Candidate Addition Changes Plan Identity Test 通过。
155. Candidate Warm-Up Changes First Window Test 通过。
156. Definition Hash Determinism Test 通过。
157. WindowPlan Hash Determinism Test 通过。
158. Planner No Wall-Clock Dependency Test 通过。
159. UTC / timezone independence Test 通过。
160. Validation Bars Zero Test 通过。
161. Step Must Equal Forward Test 通过。
162. Minimum Window Count Test 通过。
163. Max Window Count Test 通过。
164. Platform Window Count Guard Test 通过。
165. Phase Chronology Test 通过。
166. Rolling Train Length Test 通过。
167. Anchored Train Growth Test 通过。
168. Validation Length Test 通过。
169. Forward Length Test 通过。
170. No Future Rows In Train View Test 通过。
171. No Forward Metrics In Validation Test 通过。
172. Warm-Up Has No Trading Test 通过。
173. Portfolio Reset Contract Test 通过。
174. Window Rows Immutable Test 通过。
175. Freeze Atomicity Test 通过。
176. Optimistic Locking Test 通过。
177. Spring Modulith / ArchUnit boundary Test 通过。
178. PostgreSQL Testcontainers 测试通过。
179. `mvn test` 通过。
180. `mvn verify` 通过。

------------------------------------------------------------------------

# 169. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

WalkForward domain:
- ...

Status lifecycle:
- ...

Candidate Universe:
- baseline:
- candidate count:
- candidateUniverseHash:
- materializer version:

ResearchConditionTemplate:
- ...

WindowPlanDefinition:
- mode:
- trainBars:
- validationBars:
- forwardBars:
- stepBars:
- minimumWindowCount:
- maxWindowCount:

Warm-Up:
- resolver version:
- maxRequiredWarmupBars:
- first eligible train start:

Window Planner:
- planner version:
- ROLLING:
- ANCHORED:
- boundary semantics:

Generated plan:
- window count:
- first window:
- last window:
- unused prefix:
- unused suffix:
- windowPlanHash:

No-look-ahead boundaries:
- ...

Phase isolation:
- ...

Hashes:
- definitionHash:
- candidateUniverseHash:
- windowDefinitionHash:
- windowPlanHash:

Persistence:
- ...

Public API:
- ...

Frontend:
- ...

Tests:
- ...

Verification:
- mvn test
- mvn verify

Changed files:
- ...

Deferred to Walk-Forward Runner:
- Window execution orchestration
- TRAIN Experiment execution
- VALIDATION execution
- FORWARD execution
- selection record
- failure/recovery semantics

Deferred to Out-of-Sample Evaluation:
- forward aggregation
- cross-window robustness
- stability metrics
- aggregate research summary

Deferred to Evolution:
- adaptive candidate mutation
- multi-generation search
- automatic promotion policy

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 170. Final Constraint

Walk-Forward v1.0 的时间研究边界必须始终是：

``` text
READY HistoricalDatasetRevision
+ Frozen Candidate Universe
+ Frozen Research Conditions
+ Frozen WindowPlanDefinition
→ Deterministic WindowPlan
```

每个 Window：

``` text
past
→ TRAIN
→ VALIDATION
→ FORWARD
→ future
```

必须保证：

``` text
TRAIN cannot see VALIDATION/FORWARD
VALIDATION cannot see FORWARD
FORWARD advances only event-by-event
```

同时：

``` text
Warm-Up != Evaluation
WindowPlan != Execution Result
WindowPlan != Candidate Selection
WindowPlan != BacktestRun
```

V1 采用：

``` text
three-phase windows
ROLLING or ANCHORED
bar-count planning
start/end inclusive ranges
stepBars = forwardBars
non-overlapping FORWARD windows
independent phase portfolios
immutable candidate universe
```

最终确定性链路：

``` text
DatasetRevision
+ CandidateUniverseHash
+ ResearchConditionTemplate
+ WindowPlanDefinition
+ PlannerVersion
→ ordered WindowDefinitionHashes
→ WindowPlanHash
```

任何已经看到 FORWARD 结果后发生的：

``` text
parameter-space modification
candidate addition/removal
window boundary modification
research-condition modification
```

都必须创建新的 WalkForwardStudy，不能继续伪装成原 Study
的同一次正式研究。

只有 Window Plan 先成为稳定、不可变、无未来泄漏的研究时间轴，后续 Runner
才能可信地执行每个 Window，并最终研究跨 Window 的样本外稳定性。
