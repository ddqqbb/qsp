# QSP-08C Walk-Forward OOS 聚合与 Robustness Evaluation v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `experiment`\
> **Capability**: Walk-Forward OOS Aggregation / Robustness Metrics /
> Robustness Evaluation\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-01-后端架构与Spring-Modulith-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-06C-Backtest-Runner与Determinism-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-07A-Experiment领域模型与Parameter-Space-v1.0.md` -
> `QSP-07B-Experiment-Runner与Candidate-Evaluation-v1.0.md` -
> `QSP-08A-Walk-Forward领域模型与Window-Plan-v1.0.md` -
> `QSP-08B-Walk-Forward-Runner与Phase-Execution-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

08A 定义了 Walk-Forward 的时间窗口与研究边界。

08B 定义了每个 Window 的：

``` text
TRAIN
→ VALIDATION
→ frozen SelectionRecord
→ FORWARD
```

并最终产生：

``` text
ordered immutable WindowResults
+ WalkForward ExecutionResultHash
```

08C 定义如何把所有已经完成的 `FORWARD` 样本外事实聚合为：

``` text
OOS Window Observations
→ OOS Policy Equity Index
→ OOS Baseline Equity Index
→ Aggregate OOS Metrics
→ Selection / Parameter Stability Metrics
→ Generalization Metrics
→ optional Robustness Evaluation
→ immutable WalkForwardOosAggregateSnapshot
```

核心目标：

> **Walk-Forward Robustness 必须基于已经冻结且不可回写的 FORWARD
> 事实；聚合结果不能改变任何历史 SelectionRecord，也不能把没有选择
> Candidate 的 Window 偷换成 Baseline 表现。**

------------------------------------------------------------------------

# 2. Core Principles

必须始终保持：

``` text
OOS Aggregator ≠ Backtest Engine
OOS Aggregator ≠ Strategy Runtime
OOS Aggregator ≠ Candidate Selector
OOS Aggregator ≠ Parameter Optimizer
Robustness Evaluator ≠ Champion Promotion Gate
```

08C 只做：

``` text
collect immutable FORWARD facts
validate comparability
normalize
stitch
aggregate
evaluate explicit constraints
persist immutable research outputs
```

------------------------------------------------------------------------

# 3. Scope

本规格正式定义：

``` text
formal OOS aggregation preconditions
Window OOS observation model
no-selection semantics
CASH fallback policy
selected Candidate OOS track
Baseline OOS track
normalized equity stitching
cross-window compounded return
cross-window max drawdown
selection coverage
per-window return distribution
baseline-relative OOS facts
validation-to-forward generalization gap
trade activity aggregate facts
selection stability
parameter stability
typed WalkForwardMetricKey
OOS metric snapshot
aggregate hashing
RobustnessEvaluatorDefinition
PASS / FAIL / INDETERMINATE
PRE_REGISTERED / POST_HOC provenance
persistence
public API
frontend projections
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 4. Non-Goals

本规格不定义：

``` text
automatic Champion promotion
Shadow execution
Live trading
capital transfer between Walk-Forward Windows
adaptive Candidate mutation
new Candidate generation after FORWARD
Bayesian optimization
genetic optimization
multi-generation evolution
AI strategy mutation
universal robustness score
weighted magic score
Sharpe / Sortino / statistical significance tests
Monte Carlo resampling
bootstrap confidence intervals
multi-symbol portfolio Walk-Forward
```

这些能力如果未来需要，必须独立版本化。

------------------------------------------------------------------------

# 5. Formal Input

08C 的正式输入只能来自：

``` text
WalkForwardStudy.status = COMPLETED
WalkForwardDefinition
WalkForwardWindowPlan
WalkForwardExecutionSummary
ordered WalkForwardWindowResult
ordered WalkForwardSelectionRecord
ordered WalkForwardForwardResult
linked BacktestMetricSnapshot
linked Backtest EquityPoint
frozen CandidateUniverse
frozen ParameterSpace
```

禁止使用：

``` text
current mutable Strategy definition
current market data
current exchange account
current Live portfolio
newly edited parameter values
future Shadow result
future Live result
AI-generated interpretation
```

------------------------------------------------------------------------

# 6. Only COMPLETED Study Produces Formal OOS Aggregate

正式：

``` text
WalkForwardStudy.status = COMPLETED
```

才允许生成：

``` text
WalkForwardOosAggregateSnapshot
```

对于：

``` text
FAILED
CANCELLED
RUNNING
```

可提供 operational diagnostics，但不得生成正式可比较的 OOS Aggregate。

------------------------------------------------------------------------

# 7. Why FAILED / CANCELLED Study Is Not Formal OOS

因为其 chronological Window sequence 不完整。

例如：

``` text
Window 1 COMPLETED
Window 2 COMPLETED
Window 3 FAILED
Window 4 PENDING
```

只聚合 Window 1\~2 并称为正式完整 Walk-Forward OOS 会改变原研究定义。

V1 不这样做。

------------------------------------------------------------------------

# 8. Aggregate Source Identity

每个正式 Aggregate 必须绑定：

``` text
walkForwardStudyId
definitionHash
windowPlanHash
executionPlanHash
executionResultHash
aggregationVersion
metricDefinitionVersion
```

其中：

``` text
executionResultHash
```

来自 08B，表示所有 Window execution facts 已经冻结。

------------------------------------------------------------------------

# 9. Aggregation Version

V1 固定：

``` text
WALK_FORWARD_OOS_AGGREGATION_V1
```

聚合算法未来变化：

``` text
new aggregationVersion
→ new AggregateSnapshot
```

不得静默覆盖旧 Snapshot。

------------------------------------------------------------------------

# 10. OOS Metric Definition Version

V1 固定：

``` text
WALK_FORWARD_OOS_METRICS_V1
```

与 06D：

``` text
BACKTEST_METRICS_V1
```

是不同层级的 Metric Definition。

------------------------------------------------------------------------

# 11. Important: Window Portfolio Is Reset

08A/08B 已正式规定：

``` text
TRAIN Portfolio does not flow into VALIDATION
VALIDATION Portfolio does not flow into FORWARD
Window N Portfolio does not flow into Window N+1
```

因此每个 FORWARD Backtest 都从相同：

``` text
InitialPortfolioDefinition
```

开始。

------------------------------------------------------------------------

# 12. Do Not Sum Ending Equity

禁止：

``` text
Window1.EndingEquity
+ Window2.EndingEquity
+ Window3.EndingEquity
```

这没有合理资金含义。

------------------------------------------------------------------------

# 13. Do Not Chain Raw Portfolio Objects

也禁止把：

``` text
Window 1 final Position
Window 1 final cash
```

直接作为：

``` text
Window 2 initial Portfolio
```

08C 不能修改 08A 的 reset contract。

------------------------------------------------------------------------

# 14. OOS Equity Index

为了得到连续 OOS 表现，08C 使用：

``` text
normalized synthetic equity index
```

而不是复用真实跨 Window Portfolio state。

默认：

``` text
OOS_INDEX_BASE = 1
```

UI 可显示为：

``` text
100
```

但内部 canonical value 从 1 开始。

------------------------------------------------------------------------

# 15. Two Formal OOS Tracks

V1 必须同时构建：

``` text
POLICY
BASELINE
```

`POLICY`：

``` text
selected Candidate FORWARD
or CASH when no Candidate selected
```

`BASELINE`：

``` text
frozen Baseline Strategy FORWARD
for every Window
```

------------------------------------------------------------------------

# 16. Baseline Is Reference, Not Implicit Fallback

非常重要：

如果某 Window：

``` text
SelectionStatus = NO_TRAIN_ELIGIBLE_CANDIDATE
```

或：

``` text
NO_VALIDATION_ELIGIBLE_CANDIDATE
```

则 POLICY 不得偷偷使用 Baseline Return。

V1：

``` text
POLICY = CASH
```

Baseline 只存在于独立 `BASELINE` track。

------------------------------------------------------------------------

# 17. No-Selection Policy

V1 固定：

``` text
NoSelectionPolicy = CASH
```

语义：

``` text
no selected strategy exposure
window policy return = 0
policy equity index remains flat
trade count = 0 for policy in that window
```

未来若需要：

``` text
BASELINE_FALLBACK
PREVIOUS_SELECTION_FALLBACK
```

必须建立新的明确版本。

V1 不支持。

------------------------------------------------------------------------

# 18. Why CASH Is Explicit

No Selection 本身是重要研究事实。

如果自动替换为 Baseline：

``` text
low selection coverage
```

会被隐藏。

这会使研究者误以为 selected policy 在所有 Window 都有有效 Candidate。

------------------------------------------------------------------------

# 19. Window OOS Observation

每个 completed Window 生成一个不可变：

``` text
WalkForwardOosWindowObservation
├── walkForwardStudyId
├── windowExecutionId
├── windowOrdinal
├── windowKey
├── windowDefinitionHash
├── forwardStartTime
├── forwardEndTime
├── selectionStatus
├── selectedCandidateDefinitionHash nullable
├── selectedStrategyVersionId nullable
├── selectedConfigSnapshotId nullable
├── policySource
├── selectedValidationMetricHash nullable
├── selectedForwardMetricHash nullable
├── baselineForwardMetricHash
├── selectedValidationReturn nullable
├── selectedForwardReturn nullable
├── baselineForwardReturn
├── selectedForwardEvaluationStatus nullable
├── baselineForwardEvaluationStatus nullable
├── selectedTradeCount
├── selectedWinningTradeCount
├── selectedLosingTradeCount
├── selectedGrossProfit
├── selectedGrossLoss
├── observationHash
└── immutable
```

------------------------------------------------------------------------

# 20. PolicySource

V1：

``` text
SELECTED_CANDIDATE
CASH_NO_SELECTION
```

如果 08B 使用：

``` text
BASELINE_REUSE
```

表示 selected Candidate 与 Baseline 正式等价，则 PolicySource 仍是：

``` text
SELECTED_CANDIDATE
```

只是其 child resultSource 可以是 `BASELINE_REUSE`。

------------------------------------------------------------------------

# 21. Observation Source Validation

生成 Observation 前必须验证：

``` text
WindowResult exists
SelectionRecord exists
ForwardResult exists
Baseline Forward result exists
SelectionRecord.window matches ForwardResult.window
WindowResult.selectionHash matches SelectionRecord
WindowResult.forwardResultHash matches ForwardResult
```

------------------------------------------------------------------------

# 22. Selected Candidate Validation

如果：

``` text
SelectionStatus = SELECTED
```

必须存在：

``` text
selected Candidate Forward result
```

并且：

``` text
selectedCandidateDefinitionHash matches
selectedStrategyVersionId matches
selectedConfigSnapshotId matches
```

不一致：

``` text
WALK_FORWARD_OOS_SELECTION_RESULT_MISMATCH
```

------------------------------------------------------------------------

# 23. No-Selection Validation

如果：

``` text
SelectionStatus != SELECTED
```

则：

``` text
selected Candidate Forward result must be absent
```

Baseline result 仍必须存在。

------------------------------------------------------------------------

# 24. Window Ordering

Observation 必须按：

``` text
windowOrdinal ASC
```

排序。

不得依赖：

``` text
database row order
completion time
UUID
```

------------------------------------------------------------------------

# 25. Forward Contiguity

08A V1 正式约束：

``` text
stepBars = forwardBars
```

因此相邻 FORWARD：

``` text
previous.forwardEnd + 1 bar
=
next.forwardStart
```

08C 必须重新验证。

------------------------------------------------------------------------

# 26. Non-Contiguous Forward Is Integrity Failure

如果实际 Window Plan 不满足 V1 contiguous FORWARD：

``` text
WALK_FORWARD_OOS_FORWARD_RANGE_NOT_CONTIGUOUS
```

正式 V1 Aggregate 不生成。

未来 gap/overlap 模型必须独立版本化。

------------------------------------------------------------------------

# 27. Same Base Currency

所有 linked Forward Backtest 必须使用同一：

``` text
portfolio base currency
```

否则：

``` text
WALK_FORWARD_OOS_BASE_CURRENCY_MISMATCH
```

V1 不做 FX conversion。

------------------------------------------------------------------------

# 28. Same Initial Portfolio Definition

所有 FORWARD child Backtest 必须绑定相同：

``` text
InitialPortfolioDefinition
```

如果不同：

``` text
WALK_FORWARD_OOS_INITIAL_PORTFOLIO_MISMATCH
```

------------------------------------------------------------------------

# 29. Same Research Conditions

重新验证：

``` text
DatasetRevision
symbol
interval
ExecutionModel
TradingRulesRevision
MetricDefinition
RuntimeCodeRevision
Clock semantics
Signal initialization policy
```

只有：

``` text
Window range
Strategy identity
```

是预期差异。

------------------------------------------------------------------------

# 30. Backtest Metric Completeness

每个 required Forward result 必须有：

``` text
BacktestMetricSnapshot
metricDefinitionVersion = frozen metric definition
metricHash valid
```

缺失：

``` text
WALK_FORWARD_OOS_METRIC_SNAPSHOT_MISSING
```

------------------------------------------------------------------------

# 31. Equity Curve Required

为了计算跨 Window OOS Max Drawdown，必须能读取：

``` text
backtest_equity_point
```

至少包括：

``` text
initial point
one point per evaluation event
```

Baseline 每个 Window必须有完整 curve。

Selected Candidate Window 也必须有完整 curve。

------------------------------------------------------------------------

# 32. Equity Curve Alignment

同一 Window 的：

``` text
Baseline Forward
Selected Candidate Forward
```

必须有相同：

``` text
evaluation event count
event asOf sequence
```

Strategy 行为可以不同，但 market replay timeline 必须相同。

不一致：

``` text
WALK_FORWARD_OOS_EQUITY_TIMELINE_MISMATCH
```

------------------------------------------------------------------------

# 33. Window Normalization

对于某个 child Forward Backtest：

``` text
windowFactor_t
=
equity_t / startingEquity
```

前提：

``` text
startingEquity > 0
```

------------------------------------------------------------------------

# 34. Window Terminal Factor

``` text
windowTerminalFactor
=
endingEquity / startingEquity
=
1 + Return
```

必须与 06D `Return` 一致。

允许 Decimal rounding tolerance 只来自明确 MathContext/scale，不允许模糊
epsilon。

------------------------------------------------------------------------

# 35. Return Consistency Check

聚合前验证：

``` text
metric.Return
==
endingEquity / startingEquity - 1
```

按统一 BigDecimal MathContext 规范化后应相等。

不一致：

``` text
WALK_FORWARD_OOS_RETURN_INCONSISTENT
```

------------------------------------------------------------------------

# 36. Negative Equity

V1 Spot Backtest 正式 OOS Aggregate 要求：

``` text
equity >= 0
```

如果 child equity 出现负数：

``` text
WALK_FORWARD_OOS_INVALID_EQUITY
```

不生成正式 Aggregate。

------------------------------------------------------------------------

# 37. POLICY Stitching --- Selected Window

假设前一个 Window 的 POLICY terminal index：

``` text
P_prev
```

当前 selected Candidate Window 内：

``` text
PolicyIndex_t
=
P_prev * selectedWindowFactor_t
```

当前 Window terminal：

``` text
P_end
=
P_prev * (1 + selectedForwardReturn)
```

------------------------------------------------------------------------

# 38. POLICY Stitching --- No Selection Window

No Selection：

``` text
PolicyIndex_t = P_prev
```

对该 Window 所有 evaluation event 都保持 flat。

时间点使用：

``` text
Baseline Forward equity timeline
```

仅作为时间轴。

不得复制 Baseline equity 变化。

------------------------------------------------------------------------

# 39. BASELINE Stitching

Baseline 每个 Window：

``` text
BaselineIndex_t
=
B_prev * baselineWindowFactor_t
```

Window terminal：

``` text
B_end
=
B_prev * (1 + baselineForwardReturn)
```

------------------------------------------------------------------------

# 40. Initial Point Handling

第一 Window：

``` text
include one initial OOS point
index = 1
```

后续 Window：

``` text
do not duplicate child initial point at boundary
```

只追加该 Window evaluation events。

------------------------------------------------------------------------

# 41. OOS Equity Point

建议：

``` text
WalkForwardOosEquityPoint
├── walkForwardStudyId
├── track
├── globalSequence
├── windowOrdinal
├── windowEventSequence
├── asOf
├── equityIndex
├── source
└── sourceBacktestRunId nullable
```

`track`：

``` text
POLICY
BASELINE
```

------------------------------------------------------------------------

# 42. OOS Equity Point Source

建议：

``` text
SELECTED_CANDIDATE
CASH_NO_SELECTION
BASELINE
```

------------------------------------------------------------------------

# 43. Synthetic Index Is Not Portfolio State

必须明确：

``` text
WalkForwardOosEquityPoint
```

是：

``` text
normalized research projection
```

不是：

``` text
PortfolioSnapshot
Account balance
Live equity
```

不得把它写入 Portfolio 模块。

------------------------------------------------------------------------

# 44. Cross-Window Compounded Return

对 Window policy returns：

``` text
r_i
```

其中：

``` text
selected Window → selectedForwardReturn
no-selection Window → 0
```

正式：

``` text
PolicyCompoundedReturn
=
Π(1 + r_i) - 1
```

------------------------------------------------------------------------

# 45. Baseline Compounded Return

``` text
BaselineCompoundedReturn
=
Π(1 + baselineReturn_i) - 1
```

------------------------------------------------------------------------

# 46. Curve / Product Invariant

必须验证：

``` text
Policy final equity index - 1
=
PolicyCompoundedReturn
```

以及：

``` text
Baseline final equity index - 1
=
BaselineCompoundedReturn
```

------------------------------------------------------------------------

# 47. No Sum of Window Returns

禁止把：

``` text
Σ windowReturn
```

当成正式 compounded return。

可以展示 arithmetic mean，但必须明确是：

``` text
mean window return
```

------------------------------------------------------------------------

# 48. Cross-Window Max Drawdown

对 stitched OOS index 使用与 06D 相同定义：

``` text
Peak_t = max(Index_0 ... Index_t)

DrawdownRate_t
=
(Peak_t - Index_t) / Peak_t
```

取最大值：

``` text
PolicyMaxDrawdownRate
BaselineMaxDrawdownRate
```

------------------------------------------------------------------------

# 49. Drawdown Includes Cross-Window Effects

例如：

``` text
Window 1 gains
Window 2 loses
```

Window 2 的 drawdown 必须相对于 stitched historical peak。

不能只取：

``` text
max(each Window's own maxDrawdown)
```

因为跨 Window peak 可能更高。

------------------------------------------------------------------------

# 50. Selection Coverage

设：

``` text
W = total completed OOS Window count
S = Window count with SelectionStatus = SELECTED
N = W - S
```

则：

``` text
SelectionCoverageRate
=
S / W
```

前提：

``` text
W > 0
```

------------------------------------------------------------------------

# 51. Coverage Is First-Class

必须同时保存：

``` text
totalWindowCount
selectedWindowCount
noSelectionWindowCount
selectionCoverageRate
```

不能只展示 Policy Return。

------------------------------------------------------------------------

# 52. Zero Selection Coverage

如果：

``` text
S = 0
```

则：

``` text
PolicyCompoundedReturn = 0
PolicyMaxDrawdownRate = 0
SelectionCoverageRate = 0
```

但所有：

``` text
selected-candidate-only metrics
```

必须为 `null` / `NOT_APPLICABLE`。

UI 必须明确：

``` text
0% selection coverage
```

不能描述成"策略稳定获得 0%"。

------------------------------------------------------------------------

# 53. Selected Window Return Series

只对：

``` text
SelectionStatus = SELECTED
```

收集：

``` text
selectedForwardReturn_i
```

该序列不填充 No Selection Window。

------------------------------------------------------------------------

# 54. Selected Window Positive Rate

若：

``` text
S > 0
```

则：

``` text
PositiveSelectedWindowRate
=
count(selectedForwardReturn > 0) / S
```

Return = 0 不计 positive。

------------------------------------------------------------------------

# 55. Selected Window Negative Rate

``` text
NegativeSelectedWindowRate
=
count(selectedForwardReturn < 0) / S
```

因此：

``` text
PositiveRate + NegativeRate
```

不一定等于 1，因为存在 zero-return Window。

------------------------------------------------------------------------

# 56. Mean Selected Window Return

``` text
MeanSelectedWindowReturn
=
Σ selectedForwardReturn / S
```

这是 arithmetic mean，不是 compounded return。

------------------------------------------------------------------------

# 57. Median Selected Window Return

对 selected returns：

``` text
sort ascending
```

奇数：

``` text
middle
```

偶数：

``` text
(lowerMiddle + upperMiddle) / 2
```

使用 BigDecimal。

------------------------------------------------------------------------

# 58. Selected Window Return Standard Deviation

V1 使用 population standard deviation：

``` text
mean = Σr / S

variance
=
Σ(r_i - mean)^2 / S

stddev
=
sqrt(variance)
```

使用：

``` text
BigDecimal
MathContext
```

禁止最终 truth 使用 double。

------------------------------------------------------------------------

# 59. Best / Worst Selected Window Return

如果 `S > 0`：

``` text
BestSelectedWindowReturn = max(r_i)
WorstSelectedWindowReturn = min(r_i)
```

这里只是统计值，不代表 Candidate 的全局优劣结论。

------------------------------------------------------------------------

# 60. Baseline-Relative Return Delta Per Selected Window

对 selected Window：

``` text
ReturnDeltaVsBaseline_i
=
selectedForwardReturn_i
-
baselineForwardReturn_i
```

------------------------------------------------------------------------

# 61. Forward Return Outperformance Rate

若 `S > 0`：

``` text
ReturnOutperformanceRate
=
count(ReturnDeltaVsBaseline_i > 0) / S
```

tie 不算 outperformance。

这是单一 Return 指标事实，不表示"策略整体优于 Baseline"。

------------------------------------------------------------------------

# 62. Mean Return Delta vs Baseline

``` text
MeanReturnDeltaVsBaseline
=
Σ ReturnDeltaVsBaseline_i / S
```

------------------------------------------------------------------------

# 63. Policy Compounded Return Delta vs Baseline

``` text
PolicyCompoundedReturnDeltaVsBaseline
=
PolicyCompoundedReturn
-
BaselineCompoundedReturn
```

只是两个 compounded return 的差值。

------------------------------------------------------------------------

# 64. Relative Wealth Ratio

若：

``` text
BaselineFinalIndex > 0
```

则：

``` text
PolicyRelativeWealthRatio
=
PolicyFinalIndex / BaselineFinalIndex
```

也可派生：

``` text
PolicyRelativeWealthReturn
=
PolicyRelativeWealthRatio - 1
```

如果 BaselineFinalIndex = 0：

``` text
relative wealth metrics = null
status = BASELINE_FINAL_INDEX_ZERO
```

------------------------------------------------------------------------

# 65. Validation-to-Forward Generalization Gap

Selection 使用的是 Validation facts。

因此对每个 selected Window，可以计算：

``` text
ForwardMinusValidationReturn_i
=
selectedForwardReturn_i
-
selectedValidationReturn_i
```

------------------------------------------------------------------------

# 66. Gap Direction

``` text
negative ForwardMinusValidationReturn
```

表示 Forward Return 低于 Validation Return。

但 08C 不把单一 gap 自动解释为 overfitting。

只记录事实。

------------------------------------------------------------------------

# 67. Mean Generalization Gap

如果所有 selected Window 都有 Validation Return：

``` text
MeanForwardMinusValidationReturn
=
Σ gap_i / S
```

------------------------------------------------------------------------

# 68. Mean Absolute Generalization Gap

``` text
MeanAbsoluteForwardValidationGap
=
Σ abs(gap_i) / S
```

用于描述 Validation 与 Forward 的偏离程度。

------------------------------------------------------------------------

# 69. Missing Validation Return

如果 selected Candidate 的 Validation MetricSnapshot 缺失 Return：

``` text
WALK_FORWARD_OOS_VALIDATION_RETURN_MISSING
```

这是 research lineage integrity failure。

因为 selected Candidate 本应来自完整 Validation result。

------------------------------------------------------------------------

# 70. Forward Evaluator Pass Rate

如果 frozen Walk-Forward 使用 EvaluatorDefinition：

``` text
ForwardEvaluatorPassRate
=
count(selected Forward EvaluationStatus = PASS) / S
```

并分别记录：

``` text
forwardEvaluatorFailCount
forwardEvaluatorIndeterminateCount
```

------------------------------------------------------------------------

# 71. No Evaluator

如果 Study 没有 EvaluatorDefinition：

``` text
ForwardEvaluatorPassRate = null
status = NOT_CONFIGURED
```

不能伪造为 0 或 1。

------------------------------------------------------------------------

# 72. Trade Activity Metrics

selected Window 的 Forward facts 可聚合：

``` text
TotalSelectedTradeCount
SelectedWindowWithTradeCount
SelectedWindowTradeActivityRate
TotalSelectedWinningTradeCount
TotalSelectedLosingTradeCount
PooledSelectedWinRate
PooledSelectedProfitFactor
```

------------------------------------------------------------------------

# 73. Selected Window Trade Activity Rate

如果 `S > 0`：

``` text
SelectedWindowTradeActivityRate
=
count(selectedTradeCount > 0) / S
```

------------------------------------------------------------------------

# 74. Pooled Selected Win Rate

如果：

``` text
TotalSelectedTradeCount > 0
```

则：

``` text
PooledSelectedWinRate
=
TotalSelectedWinningTradeCount
/
TotalSelectedTradeCount
```

Breakeven trade 仍在 denominator，保持 06D 语义。

------------------------------------------------------------------------

# 75. Pooled Selected Profit Factor

``` text
PooledGrossProfit
=
Σ selected Window GrossProfit

PooledGrossLoss
=
Σ selected Window GrossLoss
```

若：

``` text
PooledGrossLoss > 0
```

则：

``` text
PooledSelectedProfitFactor
=
PooledGrossProfit / PooledGrossLoss
```

------------------------------------------------------------------------

# 76. Profit Factor Edge Cases

保持 06D 语义：

``` text
grossLoss = 0 and grossProfit > 0
→ value = null
→ status = POSITIVE_WITH_NO_LOSS

grossLoss = 0 and grossProfit = 0
→ value = null
→ status = NO_PROFIT_NO_LOSS
```

------------------------------------------------------------------------

# 77. Raw Net PnL Sum Is Not Primary OOS Return

由于每个 Window 都重置相同 initial capital：

``` text
Σ Forward NetPnL
```

可以作为 diagnostic amount，但不能替代：

``` text
PolicyCompoundedReturn
```

V1 不把 raw NetPnL sum 作为主要 Robustness metric。

------------------------------------------------------------------------

# 78. Selection Identity Series

对每个 Window 定义 selection state：

``` text
SELECTED:<candidateDefinitionHash>
```

或：

``` text
NO_SELECTION
```

形成 ordered series。

------------------------------------------------------------------------

# 79. Distinct Selected Candidate Count

``` text
DistinctSelectedCandidateCount
=
count(distinct selectedCandidateDefinitionHash)
```

No Selection 不算 Candidate。

------------------------------------------------------------------------

# 80. Selection Concentration Rate

如果 `S > 0`：

``` text
SelectionConcentrationRate
=
max(count per selectedCandidateDefinitionHash) / S
```

表示 selected Windows 中最常被选择的 Candidate 占比。

这不是"Candidate quality score"。

------------------------------------------------------------------------

# 81. Selection State Change Count

对所有相邻 Window：

``` text
state_i != state_(i-1)
```

则：

``` text
SelectionStateChangeCount += 1
```

`NO_SELECTION` 也是正式 state。

------------------------------------------------------------------------

# 82. Selection State Change Rate

若：

``` text
W > 1
```

则：

``` text
SelectionStateChangeRate
=
SelectionStateChangeCount / (W - 1)
```

------------------------------------------------------------------------

# 83. Candidate Switch Count

只对：

``` text
adjacent Window
and both are SELECTED
```

比较 Candidate hash。

不同：

``` text
CandidateSwitchCount += 1
```

No Selection transition 不计入 CandidateSwitchCount，但会进入
SelectionStateChangeCount。

------------------------------------------------------------------------

# 84. Parameter Stability Purpose

Candidate identity 的切换不一定意味着参数变化很大。

因此 V1 增加：

``` text
ParameterStability
```

用于描述相邻 selected Window 的参数距离。

------------------------------------------------------------------------

# 85. Parameter Source

必须使用 07A frozen：

``` text
Candidate ParameterAssignments
ParameterSpace
StrategyParameterDescriptor
```

不得从当前 Strategy JSON 反向猜参数。

------------------------------------------------------------------------

# 86. Comparable Parameter Transitions

V1 只比较：

``` text
adjacent Window ordinals
and both Window have SELECTED Candidate
```

如果中间是 No Selection：

``` text
do not jump across gap
```

------------------------------------------------------------------------

# 87. Numeric Parameter Distance

对：

``` text
INTEGER
DECIMAL
```

如果 descriptor 有：

``` text
minValue
maxValue
maxValue > minValue
```

则：

``` text
distance
=
abs(valueA - valueB)
/
(maxValue - minValue)
```

结果范围：

``` text
[0, 1]
```

前提是 Candidate values 都在 frozen domain 内。

------------------------------------------------------------------------

# 88. Fixed Numeric Dimension

如果：

``` text
maxValue = minValue
```

则：

``` text
distance = 0
```

因为该 dimension 没有实际变化空间。

------------------------------------------------------------------------

# 89. Boolean / Enum Parameter Distance

``` text
same value → 0
different value → 1
```

------------------------------------------------------------------------

# 90. Transition Parameter Distance

假设共有 `D` 个 frozen tunable dimensions：

``` text
TransitionDistance
=
Σ dimensionDistance / D
```

V1 所有 dimension 等权。

不引入主观 parameter weight。

------------------------------------------------------------------------

# 91. Parameter Stability Index

若有：

``` text
T > 0 comparable adjacent selected transitions
```

则：

``` text
MeanParameterTransitionDistance
=
Σ TransitionDistance / T

ParameterStabilityIndex
=
1 - MeanParameterTransitionDistance
```

范围：

``` text
[0, 1]
```

------------------------------------------------------------------------

# 92. Parameter Stability Null Semantics

以下情况：

``` text
T = 0
no tunable ParameterSpace dimensions
parameter lineage incomplete
```

其中前两种：

``` text
ParameterStabilityIndex = null
status = NOT_APPLICABLE
```

lineage incomplete：

``` text
aggregate fails integrity validation
```

------------------------------------------------------------------------

# 93. Parameter Stability Is Descriptive

高 `ParameterStabilityIndex` 不自动表示：

``` text
good
robust
production-ready
```

低值也不自动表示：

``` text
bad
```

是否设置阈值由显式 RobustnessEvaluatorDefinition 决定。

------------------------------------------------------------------------

# 94. WalkForwardMetricKey

08C 必须定义 typed registry，例如：

``` text
TOTAL_WINDOW_COUNT
SELECTED_WINDOW_COUNT
NO_SELECTION_WINDOW_COUNT
SELECTION_COVERAGE_RATE

POLICY_COMPOUNDED_RETURN
POLICY_MAX_DRAWDOWN_RATE
POLICY_FINAL_EQUITY_INDEX

BASELINE_COMPOUNDED_RETURN
BASELINE_MAX_DRAWDOWN_RATE
BASELINE_FINAL_EQUITY_INDEX

POLICY_COMPOUNDED_RETURN_DELTA_VS_BASELINE
POLICY_RELATIVE_WEALTH_RATIO
POLICY_RELATIVE_WEALTH_RETURN

POSITIVE_SELECTED_WINDOW_RATE
NEGATIVE_SELECTED_WINDOW_RATE
MEAN_SELECTED_WINDOW_RETURN
MEDIAN_SELECTED_WINDOW_RETURN
SELECTED_WINDOW_RETURN_STDDEV
BEST_SELECTED_WINDOW_RETURN
WORST_SELECTED_WINDOW_RETURN

RETURN_OUTPERFORMANCE_RATE
MEAN_RETURN_DELTA_VS_BASELINE

MEAN_FORWARD_MINUS_VALIDATION_RETURN
MEAN_ABSOLUTE_FORWARD_VALIDATION_GAP

FORWARD_EVALUATOR_PASS_RATE
FORWARD_EVALUATOR_FAIL_COUNT
FORWARD_EVALUATOR_INDETERMINATE_COUNT

TOTAL_SELECTED_TRADE_COUNT
SELECTED_WINDOW_TRADE_ACTIVITY_RATE
POOLED_SELECTED_WIN_RATE
POOLED_SELECTED_PROFIT_FACTOR

DISTINCT_SELECTED_CANDIDATE_COUNT
SELECTION_CONCENTRATION_RATE
SELECTION_STATE_CHANGE_COUNT
SELECTION_STATE_CHANGE_RATE
CANDIDATE_SWITCH_COUNT

COMPARABLE_PARAMETER_TRANSITION_COUNT
MEAN_PARAMETER_TRANSITION_DISTANCE
PARAMETER_STABILITY_INDEX
```

------------------------------------------------------------------------

# 95. Metric Value Model

建议：

``` text
WalkForwardMetricValue
├── metricKey
├── value nullable
├── valueType
├── status
├── unit
└── evidence
```

------------------------------------------------------------------------

# 96. Metric Status

建议：

``` text
DEFINED
NOT_APPLICABLE
NOT_CONFIGURED
UNDEFINED
```

不能把 null 一律当 0。

------------------------------------------------------------------------

# 97. OOS Metric Snapshot

建议：

``` text
WalkForwardOosMetricSnapshot
├── metricSnapshotId
├── walkForwardStudyId
├── executionResultHash
├── aggregationVersion
├── metricDefinitionVersion
├── metricValues
├── metricHash
├── calculatedAt
└── immutable
```

------------------------------------------------------------------------

# 98. OOS Metric Hash

对：

``` text
executionResultHash
aggregationVersion
metricDefinitionVersion
canonical ordered metric values
```

生成：

``` text
SHA-256
```

不包含：

``` text
calculatedAt
UUID
machine
thread
```

------------------------------------------------------------------------

# 99. Window Observation Hash

每个 Observation 的 hash 至少覆盖：

``` text
windowDefinitionHash
selectionHash
forwardResultHash
selectionStatus
selectedCandidateDefinitionHash if any
selectedValidationMetricHash if any
selectedForwardMetricHash if any
baselineForwardMetricHash
canonical extracted facts
```

------------------------------------------------------------------------

# 100. Ordered Observation Set Hash

按：

``` text
windowOrdinal ASC
```

对所有：

``` text
observationHash
```

生成：

``` text
windowObservationSetHash
```

------------------------------------------------------------------------

# 101. OOS Equity Curve Hash

分别计算：

``` text
policyCurveHash
baselineCurveHash
```

canonical record：

``` text
globalSequence
windowOrdinal
asOf
equityIndex
source
```

------------------------------------------------------------------------

# 102. Aggregate Snapshot

正式：

``` text
WalkForwardOosAggregateSnapshot
├── aggregateSnapshotId
├── walkForwardStudyId
├── definitionHash
├── windowPlanHash
├── executionResultHash
├── aggregationVersion
├── noSelectionPolicy
├── windowObservationSetHash
├── policyCurveHash
├── baselineCurveHash
├── metricSnapshotId
├── metricHash
├── aggregateHash
├── calculatedAt
└── immutable
```

------------------------------------------------------------------------

# 103. Aggregate Hash

对：

``` text
definitionHash
windowPlanHash
executionResultHash
aggregationVersion
noSelectionPolicy
windowObservationSetHash
policyCurveHash
baselineCurveHash
metricHash
```

生成：

``` text
SHA-256 aggregateHash
```

------------------------------------------------------------------------

# 104. Aggregate Recalculation

同：

``` text
executionResultHash
aggregationVersion
metricDefinitionVersion
```

重复计算必须得到：

``` text
same windowObservationSetHash
same policyCurveHash
same baselineCurveHash
same metricHash
same aggregateHash
```

------------------------------------------------------------------------

# 105. Immutable Aggregate Versions

如果未来：

``` text
WALK_FORWARD_OOS_AGGREGATION_V2
```

则创建新 Snapshot。

不得 update V1 Snapshot 的 research facts。

------------------------------------------------------------------------

# 106. Robustness Evaluation Purpose

OOS Metrics 回答：

``` text
样本外发生了什么？
```

Robustness Evaluator 回答：

``` text
这些 OOS facts 是否满足一个明确的、版本化的研究约束集合？
```

它不回答：

``` text
是否自动成为 Champion？
```

------------------------------------------------------------------------

# 107. No Universal Robustness Score

V1 不要求：

``` text
0.3 * return
+ 0.2 * stability
+ 0.5 * coverage
```

这样的 magic score。

正式结果使用：

``` text
typed metrics
hard constraints
objective values
PASS / FAIL / INDETERMINATE
```

------------------------------------------------------------------------

# 108. RobustnessEvaluatorDefinition

建议：

``` text
WalkForwardRobustnessEvaluatorDefinition
├── evaluatorDefinitionId
├── name
├── version
├── hardConstraints
├── objectiveDefinitions
├── definitionHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 109. Robustness Constraint

建议：

``` text
WalkForwardRobustnessConstraint
├── metricKey
├── operator
├── expectedValue
└── ordinal
```

------------------------------------------------------------------------

# 110. Supported Operators

V1：

``` text
GT
GTE
LT
LTE
EQ
```

不引入表达式脚本 DSL。

------------------------------------------------------------------------

# 111. Example Constraints Are Not Defaults

例如研究者可以显式定义：

``` text
SELECTION_COVERAGE_RATE >= ...
POLICY_MAX_DRAWDOWN_RATE <= ...
POSITIVE_SELECTED_WINDOW_RATE >= ...
PARAMETER_STABILITY_INDEX >= ...
```

QSP 不内置"正确阈值"。

任何示例都不得作为默认生产标准。

------------------------------------------------------------------------

# 112. Robustness Objective

可以记录：

``` text
MAXIMIZE POLICY_COMPOUNDED_RETURN
MINIMIZE POLICY_MAX_DRAWDOWN_RATE
MAXIMIZE SELECTION_COVERAGE_RATE
```

但 08C 不用 objectives 对不同 WalkForwardStudy 自动排名。

------------------------------------------------------------------------

# 113. Robustness Evaluation Status

正式：

``` text
PASS
FAIL
INDETERMINATE
```

语义与 06D 一致。

------------------------------------------------------------------------

# 114. PASS

所有 hard constraints：

``` text
explicitly satisfied
```

------------------------------------------------------------------------

# 115. FAIL

至少一个 hard constraint：

``` text
explicitly not satisfied
```

------------------------------------------------------------------------

# 116. INDETERMINATE

某个必要 Metric：

``` text
null
NOT_APPLICABLE
NOT_CONFIGURED
UNDEFINED
```

导致约束无法判断。

不能把 null 当 0。

------------------------------------------------------------------------

# 117. Constraint Result

建议：

``` text
WalkForwardRobustnessConstraintResult
├── metricKey
├── operator
├── expectedValue
├── actualValue nullable
├── metricStatus
├── constraintStatus
└── reasonCode
```

------------------------------------------------------------------------

# 118. Evaluation Provenance

每个 Robustness Evaluation 必须记录：

``` text
PRE_REGISTERED
POST_HOC
```

------------------------------------------------------------------------

# 119. PRE_REGISTERED

定义在：

``` text
WalkForwardStudy starts RUNNING
```

之前已经 immutable 并与 Study 关联。

这提供更强的研究审计信息。

------------------------------------------------------------------------

# 120. POST_HOC

Study COMPLETED 后才创建/关联的 Evaluator：

``` text
POST_HOC
```

仍然可以产生确定性 EvaluationResult。

但必须明确标记。

不能伪装成 pre-registered。

------------------------------------------------------------------------

# 121. Evaluator Does Not Affect ExecutionResultHash

RobustnessEvaluatorDefinition：

``` text
does not affect
TRAIN
VALIDATION
Selection
FORWARD
```

因此不进入 08B：

``` text
executionResultHash
```

Evaluation 自己通过：

``` text
aggregateHash
+ evaluatorDefinitionHash
```

建立 identity。

------------------------------------------------------------------------

# 122. Robustness Evaluation Result

建议：

``` text
WalkForwardRobustnessEvaluationResult
├── evaluationResultId
├── walkForwardStudyId
├── aggregateSnapshotId
├── aggregateHash
├── evaluatorDefinitionId
├── evaluatorDefinitionHash
├── provenance
├── status
├── constraintResults
├── objectiveValues
├── evaluationHash
├── evaluatedAt
└── immutable
```

------------------------------------------------------------------------

# 123. Robustness Evaluation Hash

对：

``` text
aggregateHash
evaluatorDefinitionHash
provenance
canonical constraint results
canonical objective values
status
```

生成：

``` text
SHA-256
```

不包含 evaluatedAt。

------------------------------------------------------------------------

# 124. Multiple Evaluators

同一个 Aggregate 可以被多个 immutable EvaluatorDefinition 评价。

例如：

``` text
research rule set A
research rule set B
```

必须分别产生不同 EvaluationResult。

不得覆盖。

------------------------------------------------------------------------

# 125. Multiple Evaluations Same Definition

同：

``` text
aggregateHash
evaluatorDefinitionHash
provenance
```

正式结果应幂等。

重复执行：

``` text
same evaluationHash
```

------------------------------------------------------------------------

# 126. No Automatic Promotion

即使：

``` text
RobustnessEvaluation.status = PASS
```

也只能表示：

``` text
passed this explicit Walk-Forward robustness definition
```

不能自动：

``` text
promote StrategyVersion to CHAMPION
enable Live trading
replace current Champion
```

后续 Promotion Gate 必须独立定义。

------------------------------------------------------------------------

# 127. Selected Candidate Identity Across Windows

Walk-Forward 可能在不同 Window 选择不同 Candidate。

因此 08C 的 aggregate 是：

``` text
selection policy OOS
```

而不一定是：

``` text
one fixed StrategyVersion OOS
```

UI 和 API 必须明确这一点。

------------------------------------------------------------------------

# 128. Do Not Invent One "Final Candidate"

如果 Window 选择序列：

``` text
A
A
B
NO_SELECTION
C
```

08C 不得自动得出：

``` text
finalCandidate = A/B/C
```

这属于后续研究/Promotion policy。

------------------------------------------------------------------------

# 129. Candidate Frequency Is Not Promotion

即使 Candidate A：

``` text
SelectionConcentrationRate high
```

也不能因此自动 Champion。

只保存：

``` text
selection frequency fact
```

------------------------------------------------------------------------

# 130. Parameter Stability Does Not Select Candidate

`ParameterStabilityIndex` 描述整个 Walk-Forward selection path。

它不修改任何：

``` text
SelectionRecord
CandidateDefinition
StrategyVersion
```

------------------------------------------------------------------------

# 131. Aggregate Calculation Service

建议纯计算核心：

``` java
public interface WalkForwardOosAggregator {

    WalkForwardOosAggregateComputation aggregate(
        WalkForwardOosAggregationContext context
    );
}
```

------------------------------------------------------------------------

# 132. Aggregation Context

建议：

``` text
WalkForwardOosAggregationContext
├── studyIdentity
├── orderedWindowObservations
├── orderedForwardEquityCurves
├── candidateUniverse
├── parameterSpace
├── aggregationVersion
└── metricDefinitionVersion
```

------------------------------------------------------------------------

# 133. Pure Aggregator Restrictions

不得：

``` text
query Binance
query Live Account
call AI
read wall clock for calculations
mutate StrategyVersion
mutate SelectionRecord
mutate BacktestRun
use uncontrolled randomness
```

Repository loading由 Application 层完成。

------------------------------------------------------------------------

# 134. Robustness Evaluator Service

建议：

``` java
public interface WalkForwardRobustnessEvaluator {

    WalkForwardRobustnessEvaluation evaluate(
        WalkForwardOosMetricSnapshot metrics,
        WalkForwardRobustnessEvaluatorDefinition definition,
        EvaluationProvenance provenance
    );
}
```

同样是 deterministic pure service。

------------------------------------------------------------------------

# 135. BigDecimal Rules

所有金融/比例/距离指标：

``` text
BigDecimal
```

禁止用 `double/float` 作为最终 research truth。

------------------------------------------------------------------------

# 136. MathContext

必须建立统一：

``` text
WalkForwardMathContext
```

至少明确：

``` text
precision
division rounding
sqrt rounding
canonical output scale policy
```

不要让不同 JVM call site 使用不同 rounding。

------------------------------------------------------------------------

# 137. Rates

所有 rate 内部保存 decimal：

``` text
0.01 = 1%
```

UI 再格式化。

------------------------------------------------------------------------

# 138. Median / Sort

BigDecimal 排序使用数值比较：

``` text
compareTo
```

不是 scale-sensitive `equals`。

------------------------------------------------------------------------

# 139. Standard Deviation sqrt

Java 25 可使用 BigDecimal sqrt + explicit MathContext。

禁止：

``` text
Math.sqrt(bigDecimal.doubleValue())
```

然后把结果当正式 research value。

------------------------------------------------------------------------

# 140. Metric Null Semantics

以下指标在 denominator = 0 时必须 null：

``` text
PositiveSelectedWindowRate when S=0
NegativeSelectedWindowRate when S=0
MeanSelectedWindowReturn when S=0
MedianSelectedWindowReturn when S=0
SelectedWindowReturnStdDev when S=0
ReturnOutperformanceRate when S=0
ForwardEvaluatorPassRate when no evaluator or S=0
PooledSelectedWinRate when totalTradeCount=0
ParameterStabilityIndex when no comparable transitions
```

------------------------------------------------------------------------

# 141. Zero Is Different From Null

例如：

``` text
PolicyCompoundedReturn = 0
```

在 zero-selection CASH policy 下是定义明确的值。

但：

``` text
MeanSelectedWindowReturn
```

在 zero-selection 下没有样本，必须 null。

------------------------------------------------------------------------

# 142. OOS Aggregate Status

建议：

``` text
CREATED
CALCULATING
COMPLETED
FAILED
```

正式 Snapshot 只有 COMPLETED。

------------------------------------------------------------------------

# 143. Aggregate Failure Is Not Study Failure

WalkForwardStudy 已经 COMPLETED。

如果 08C aggregation 因实现/数据完整性问题失败：

``` text
Study remains COMPLETED
OOS Aggregate = FAILED
```

不能回写 08B Study execution lifecycle。

------------------------------------------------------------------------

# 144. Recompute After Operational Failure

如果 Aggregate 还未产生正式 COMPLETED Snapshot，允许对同一：

``` text
executionResultHash
aggregationVersion
```

进行幂等重算。

一旦 COMPLETED：

``` text
immutable
```

------------------------------------------------------------------------

# 145. Persistence --- walk_forward_oos_window_observation

建议：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL
window_execution_id UUID NOT NULL
window_ordinal BIGINT NOT NULL
window_key VARCHAR NOT NULL
window_definition_hash VARCHAR NOT NULL
forward_start_time TIMESTAMPTZ NOT NULL
forward_end_time TIMESTAMPTZ NOT NULL
selection_status VARCHAR NOT NULL
selected_candidate_definition_hash VARCHAR NULL
selected_strategy_version_id UUID NULL
selected_config_snapshot_id UUID NULL
policy_source VARCHAR NOT NULL
selected_validation_metric_hash VARCHAR NULL
selected_forward_metric_hash VARCHAR NULL
baseline_forward_metric_hash VARCHAR NOT NULL
selected_validation_return NUMERIC NULL
selected_forward_return NUMERIC NULL
baseline_forward_return NUMERIC NOT NULL
selected_forward_evaluation_status VARCHAR NULL
baseline_forward_evaluation_status VARCHAR NULL
selected_trade_count BIGINT NOT NULL
selected_winning_trade_count BIGINT NOT NULL
selected_losing_trade_count BIGINT NOT NULL
selected_gross_profit NUMERIC NOT NULL
selected_gross_loss NUMERIC NOT NULL
observation_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
UNIQUE(walk_forward_study_id, window_ordinal)
UNIQUE(window_execution_id)
```

------------------------------------------------------------------------

# 146. Persistence --- walk_forward_oos_equity_point

建议：

``` text
aggregate_snapshot_id UUID NOT NULL
track VARCHAR NOT NULL
global_sequence BIGINT NOT NULL
window_ordinal BIGINT NOT NULL
window_event_sequence BIGINT NOT NULL
as_of TIMESTAMPTZ NOT NULL
equity_index NUMERIC NOT NULL
source VARCHAR NOT NULL
source_backtest_run_id UUID NULL
PRIMARY KEY(aggregate_snapshot_id, track, global_sequence)
```

索引：

``` text
(aggregate_snapshot_id, track, as_of)
```

------------------------------------------------------------------------

# 147. Persistence --- walk_forward_oos_metric_snapshot

建议：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL
execution_result_hash VARCHAR NOT NULL
aggregation_version VARCHAR NOT NULL
metric_definition_version VARCHAR NOT NULL
metric_values_json JSONB NOT NULL
metric_hash VARCHAR NOT NULL
calculated_at TIMESTAMPTZ NOT NULL
UNIQUE(
  walk_forward_study_id,
  execution_result_hash,
  aggregation_version,
  metric_definition_version
)
```

------------------------------------------------------------------------

# 148. Persistence --- walk_forward_oos_aggregate_snapshot

建议：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL
definition_hash VARCHAR NOT NULL
window_plan_hash VARCHAR NOT NULL
execution_result_hash VARCHAR NOT NULL
aggregation_version VARCHAR NOT NULL
no_selection_policy VARCHAR NOT NULL
window_observation_set_hash VARCHAR NOT NULL
policy_curve_hash VARCHAR NOT NULL
baseline_curve_hash VARCHAR NOT NULL
metric_snapshot_id UUID NOT NULL
metric_hash VARCHAR NOT NULL
aggregate_hash VARCHAR NOT NULL
status VARCHAR NOT NULL
failure_code VARCHAR NULL
failure_message TEXT NULL
calculated_at TIMESTAMPTZ NOT NULL
UNIQUE(
  walk_forward_study_id,
  execution_result_hash,
  aggregation_version
)
```

------------------------------------------------------------------------

# 149. Persistence --- robustness evaluator definition

建议：

``` text
walk_forward_robustness_evaluator_definition
```

字段：

``` text
id UUID PRIMARY KEY
name VARCHAR NOT NULL
version VARCHAR NOT NULL
hard_constraints_json JSONB NOT NULL
objective_definitions_json JSONB NOT NULL
definition_hash VARCHAR NOT NULL UNIQUE
created_at TIMESTAMPTZ NOT NULL
immutable BOOLEAN NOT NULL
```

------------------------------------------------------------------------

# 150. Persistence --- pre-registration link

如果要标记 PRE_REGISTERED：

``` text
walk_forward_robustness_registration
```

建议：

``` text
walk_forward_study_id UUID NOT NULL
evaluator_definition_id UUID NOT NULL
registered_while_status VARCHAR NOT NULL
registered_at TIMESTAMPTZ NOT NULL
PRIMARY KEY(walk_forward_study_id, evaluator_definition_id)
```

只有 Study 尚未 RUNNING 时可创建 PRE_REGISTERED link。

------------------------------------------------------------------------

# 151. Persistence --- robustness evaluation result

建议：

``` text
id UUID PRIMARY KEY
walk_forward_study_id UUID NOT NULL
aggregate_snapshot_id UUID NOT NULL
aggregate_hash VARCHAR NOT NULL
evaluator_definition_id UUID NOT NULL
evaluator_definition_hash VARCHAR NOT NULL
provenance VARCHAR NOT NULL
status VARCHAR NOT NULL
constraint_results_json JSONB NOT NULL
objective_values_json JSONB NOT NULL
evaluation_hash VARCHAR NOT NULL
evaluated_at TIMESTAMPTZ NOT NULL
UNIQUE(
  aggregate_snapshot_id,
  evaluator_definition_id,
  provenance
)
```

------------------------------------------------------------------------

# 152. Formal Outputs Are Immutable

以下完成后不得 update research facts：

``` text
OosWindowObservation
OosMetricSnapshot
OosAggregateSnapshot
RobustnessEvaluatorDefinition
RobustnessEvaluationResult
```

修正算法：

``` text
new version
new snapshot
```

------------------------------------------------------------------------

# 153. Transaction Boundaries

不要一个 transaction：

``` text
load all equity points
calculate all metrics
persist everything
```

长时间持有。

推荐：

``` text
1. claim aggregate calculation
2. commit
3. stream/load immutable source facts
4. calculate deterministic result
5. persist observations/curves/snapshot in bounded batches
6. final atomic hash/status transition
```

------------------------------------------------------------------------

# 154. No Full Dataset Reload

08C 不需要重新读取 HistoricalDataset 全量 Kline。

它只需要：

``` text
completed Forward Backtest facts
MetricSnapshots
EquityPoints
Selection lineage
Candidate parameter facts
```

------------------------------------------------------------------------

# 155. Equity Point Streaming

对大量 OOS points：

``` text
stream/page by windowOrdinal + eventSequence
```

不要把所有 Window 所有 Backtest 的完整 domain graph 一次加载内存。

------------------------------------------------------------------------

# 156. Idempotency

稳定 key：

``` text
walkForwardStudyId
+ executionResultHash
+ aggregationVersion
+ metricDefinitionVersion
```

相同正式 Aggregate 最多一个。

------------------------------------------------------------------------

# 157. Aggregate Concurrency

并发两次：

``` text
ComputeWalkForwardOosAggregateCommand
```

必须：

``` text
one calculation wins/claims
other returns existing/in-progress identity
```

不能产生两个正式 V1 Aggregate。

------------------------------------------------------------------------

# 158. Hash Verification Before Reuse

如果已存在 COMPLETED Aggregate：

``` text
verify aggregateHash
```

再返回。

发现 hash mismatch：

``` text
WALK_FORWARD_OOS_AGGREGATE_HASH_MISMATCH
```

不得静默重写。

------------------------------------------------------------------------

# 159. Public API

建议：

``` text
ComputeWalkForwardOosAggregateCommand
GetWalkForwardOosAggregateQuery
GetWalkForwardOosMetricsQuery
GetWalkForwardOosWindowObservationsQuery
GetWalkForwardOosEquityCurveQuery
CreateWalkForwardRobustnessEvaluatorDefinitionCommand
RegisterWalkForwardRobustnessEvaluatorCommand
EvaluateWalkForwardRobustnessCommand
GetWalkForwardRobustnessEvaluationQuery
ListWalkForwardRobustnessEvaluationsQuery
```

------------------------------------------------------------------------

# 160. Aggregate Command

建议：

``` text
ComputeWalkForwardOosAggregateCommand
├── walkForwardStudyId
├── aggregationVersion
└── metricDefinitionVersion
```

V1 不接受任意 no-selection policy。

固定：

``` text
CASH
```

------------------------------------------------------------------------

# 161. Robustness Evaluator Registration

PRE_REGISTERED 只允许 Study：

``` text
DRAFT
VALIDATING
READY
```

一旦：

``` text
RUNNING
```

之后新关联只能标记：

``` text
POST_HOC
```

------------------------------------------------------------------------

# 162. Robustness Evaluation Command

建议：

``` text
EvaluateWalkForwardRobustnessCommand
├── aggregateSnapshotId
└── evaluatorDefinitionId
```

Application 层根据 registration history 决定 provenance。

------------------------------------------------------------------------

# 163. Application Events

建议：

``` text
WalkForwardOosAggregationStartedEvent
WalkForwardOosAggregationCompletedEvent
WalkForwardOosAggregationFailedEvent
WalkForwardRobustnessEvaluatedEvent
```

after commit。

------------------------------------------------------------------------

# 164. Event Payload

只携带：

``` text
walkForwardStudyId
aggregateSnapshotId
aggregateHash
evaluationResultId nullable
evaluationStatus nullable
occurredAt
```

不要把完整 curves/metrics 塞进事件。

------------------------------------------------------------------------

# 165. Frontend --- OOS Summary

Walk-Forward Detail 增加 OOS 区域，至少展示：

``` text
Total Windows
Selected Windows
No-Selection Windows
Selection Coverage
Policy Compounded Return
Policy Max Drawdown
Baseline Compounded Return
Baseline Max Drawdown
Return Delta vs Baseline
Positive Selected Window Rate
Mean / Median Selected Window Return
Return Outperformance Rate
Mean Forward-Validation Gap
Distinct Selected Candidate Count
Selection State Change Rate
Parameter Stability Index
AggregateHash
```

------------------------------------------------------------------------

# 166. Frontend --- Coverage Must Be Prominent

Policy Return 旁必须展示：

``` text
Selection Coverage
```

特别是：

``` text
0% / low coverage
```

不能隐藏在二级详情。

------------------------------------------------------------------------

# 167. Frontend --- OOS Equity Chart

同一图可显示：

``` text
POLICY index
BASELINE index
```

并标注 Window boundaries。

No Selection Window 的 POLICY 线应保持 flat。

------------------------------------------------------------------------

# 168. Frontend --- Window OOS Table

每行：

``` text
Window ordinal
Forward range
Selection status
Selected Candidate
Policy source
Validation Return
Forward Return
Baseline Forward Return
Return Delta vs Baseline
Forward Evaluator status
Trade Count
```

------------------------------------------------------------------------

# 169. Frontend --- Selection Stability

可展示：

``` text
Candidate selection timeline
NO_SELECTION states
candidate switch markers
parameter transition distance
```

不要把高/低 stability 自动标成"好/坏"。

------------------------------------------------------------------------

# 170. Frontend --- Robustness Evaluation

展示：

``` text
Evaluator name/version
PRE_REGISTERED / POST_HOC
status
each constraint
actual value
expected value
metric status
reason
evaluationHash
```

------------------------------------------------------------------------

# 171. Frontend Must Distinguish POST_HOC

POST_HOC 必须显式显示。

不能让用户误以为阈值在看到 OOS 结果前就已经冻结。

------------------------------------------------------------------------

# 172. API Null Semantics

API 返回：

``` text
value = null
status = NOT_APPLICABLE
```

时，前端显示：

``` text
N/A
```

不得显示 `0`。

------------------------------------------------------------------------

# 173. Observability Metrics

建议：

``` text
qsp_walk_forward_oos_aggregation_started_total
qsp_walk_forward_oos_aggregation_completed_total
qsp_walk_forward_oos_aggregation_failed_total
qsp_walk_forward_oos_window_observations
qsp_walk_forward_oos_equity_points
qsp_walk_forward_robustness_evaluated_total{status,provenance}
qsp_walk_forward_oos_aggregation_duration
```

------------------------------------------------------------------------

# 174. Avoid High Cardinality Tags

不要使用：

``` text
walkForwardStudyId
candidateDefinitionHash
aggregateHash
evaluationHash
```

作为普通 Micrometer tag。

------------------------------------------------------------------------

# 175. Structured Logs

建议：

``` text
walkForwardStudyId
executionResultHash
aggregationVersion
aggregateSnapshotId
aggregateHash
evaluatorDefinitionHash
provenance
evaluationStatus
reasonCode
```

------------------------------------------------------------------------

# 176. Error Codes

建议：

``` text
WALK_FORWARD_OOS_STUDY_NOT_COMPLETED
WALK_FORWARD_OOS_EXECUTION_SUMMARY_MISSING
WALK_FORWARD_OOS_EXECUTION_HASH_MISMATCH
WALK_FORWARD_OOS_WINDOW_RESULT_MISSING
WALK_FORWARD_OOS_WINDOW_ORDER_INVALID
WALK_FORWARD_OOS_FORWARD_RANGE_NOT_CONTIGUOUS
WALK_FORWARD_OOS_SELECTION_RESULT_MISMATCH
WALK_FORWARD_OOS_BASELINE_RESULT_MISSING
WALK_FORWARD_OOS_SELECTED_RESULT_MISSING
WALK_FORWARD_OOS_UNEXPECTED_SELECTED_RESULT
WALK_FORWARD_OOS_METRIC_SNAPSHOT_MISSING
WALK_FORWARD_OOS_METRIC_HASH_MISMATCH
WALK_FORWARD_OOS_EQUITY_CURVE_MISSING
WALK_FORWARD_OOS_EQUITY_TIMELINE_MISMATCH
WALK_FORWARD_OOS_INITIAL_PORTFOLIO_MISMATCH
WALK_FORWARD_OOS_RESEARCH_CONDITION_MISMATCH
WALK_FORWARD_OOS_BASE_CURRENCY_MISMATCH
WALK_FORWARD_OOS_RETURN_INCONSISTENT
WALK_FORWARD_OOS_INVALID_EQUITY
WALK_FORWARD_OOS_VALIDATION_RETURN_MISSING
WALK_FORWARD_OOS_PARAMETER_LINEAGE_INVALID
WALK_FORWARD_OOS_AGGREGATION_VERSION_UNSUPPORTED
WALK_FORWARD_OOS_METRIC_VERSION_UNSUPPORTED
WALK_FORWARD_OOS_AGGREGATE_HASH_MISMATCH
WALK_FORWARD_OOS_CALCULATION_FAILED
WALK_FORWARD_ROBUSTNESS_EVALUATOR_INVALID
WALK_FORWARD_ROBUSTNESS_METRIC_UNDEFINED
WALK_FORWARD_ROBUSTNESS_EVALUATION_HASH_MISMATCH
```

------------------------------------------------------------------------

# 177. Test --- Study Completion Gate

对：

``` text
RUNNING
FAILED
CANCELLED
```

Study 请求正式 Aggregate。

断言：

``` text
WALK_FORWARD_OOS_STUDY_NOT_COMPLETED
```

------------------------------------------------------------------------

# 178. Test --- Window Count Integrity

WindowPlan 10 个 Window，但 ExecutionSummary 只有 9 个 WindowResult。

断言 Aggregate 失败。

------------------------------------------------------------------------

# 179. Test --- Window Ordering

数据库随机顺序返回 Window。

断言最终 Observation：

``` text
windowOrdinal ASC
```

且 hash 稳定。

------------------------------------------------------------------------

# 180. Test --- Forward Contiguity

人为制造：

``` text
Window 1 forwardEnd
gap
Window 2 forwardStart
```

断言：

``` text
WALK_FORWARD_OOS_FORWARD_RANGE_NOT_CONTIGUOUS
```

------------------------------------------------------------------------

# 181. Test --- Selection / Forward Mismatch

SelectionRecord 选择 A，但 ForwardResult 指向 B。

断言失败。

------------------------------------------------------------------------

# 182. Test --- No Selection Has No Selected Result

No Selection Window 人为挂 selected Forward result。

断言：

``` text
WALK_FORWARD_OOS_UNEXPECTED_SELECTED_RESULT
```

------------------------------------------------------------------------

# 183. Test --- Baseline Always Required

删除某 Window Baseline Forward result。

断言正式 Aggregate 失败。

------------------------------------------------------------------------

# 184. Test --- Research Condition Compatibility

某 Window Baseline 使用不同 ExecutionModel。

断言：

``` text
WALK_FORWARD_OOS_RESEARCH_CONDITION_MISMATCH
```

------------------------------------------------------------------------

# 185. Test --- Base Currency Mismatch

某 child 使用不同 base currency。

断言失败，不自动 FX conversion。

------------------------------------------------------------------------

# 186. Test --- Return Consistency

Metric Return 与：

``` text
endingEquity / startingEquity - 1
```

不一致。

断言：

``` text
WALK_FORWARD_OOS_RETURN_INCONSISTENT
```

------------------------------------------------------------------------

# 187. Test --- Selected Window Stitching

Window 1 selected Return：

``` text
+10%
```

Window 2 selected Return：

``` text
-10%
```

断言：

``` text
PolicyFinalIndex = 1.1 * 0.9 = 0.99
PolicyCompoundedReturn = -0.01
```

不是 0。

------------------------------------------------------------------------

# 188. Test --- No Selection CASH

Window 1 selected +10%。

Window 2 No Selection。

Window 3 selected +10%。

断言：

``` text
Policy factors = 1.1 * 1.0 * 1.1
PolicyFinalIndex = 1.21
```

Window 2 POLICY curve flat。

------------------------------------------------------------------------

# 189. Test --- No Baseline Fallback

No Selection Window Baseline Return +50%。

断言：

``` text
Policy Window Return = 0
```

而不是 +50%。

------------------------------------------------------------------------

# 190. Test --- Baseline Stitching

Baseline returns：

``` text
+5%
-2%
+3%
```

断言 final index：

``` text
1.05 * 0.98 * 1.03
```

------------------------------------------------------------------------

# 191. Test --- Curve / Product Invariant

断言：

``` text
finalPolicyIndex - 1
=
PolicyCompoundedReturn
```

Baseline 同理。

------------------------------------------------------------------------

# 192. Test --- Cross-Window Drawdown

Window 1 terminal index 到达 1.20。

Window 2 下降到 0.90。

断言 drawdown 相对于 1.20 peak，而不是 Window 2 自己的 starting equity。

------------------------------------------------------------------------

# 193. Test --- Zero Selection Coverage

所有 Window No Selection。

断言：

``` text
coverage = 0
policy compounded return = 0
policy max drawdown = 0
mean selected return = null
positive selected window rate = null
parameter stability = null
```

------------------------------------------------------------------------

# 194. Test --- Full Selection Coverage

所有 Window SELECTED。

断言：

``` text
selectionCoverageRate = 1
noSelectionWindowCount = 0
```

------------------------------------------------------------------------

# 195. Test --- Positive / Negative Rates

selected returns：

``` text
+0.10
0
-0.05
```

断言：

``` text
positiveRate = 1/3
negativeRate = 1/3
```

------------------------------------------------------------------------

# 196. Test --- Mean / Median

returns：

``` text
0.01
0.03
0.02
```

断言：

``` text
mean = 0.02
median = 0.02
```

偶数样本也测试中位数平均。

------------------------------------------------------------------------

# 197. Test --- BigDecimal StdDev

使用固定 Decimal returns。

断言结果与 BigDecimal reference 一致。

禁止 double path。

------------------------------------------------------------------------

# 198. Test --- Baseline Return Delta

selected：

``` text
0.08
```

baseline：

``` text
0.05
```

断言：

``` text
delta = 0.03
```

------------------------------------------------------------------------

# 199. Test --- Return Outperformance Rate

三 selected Windows：

``` text
candidate > baseline
candidate = baseline
candidate < baseline
```

断言：

``` text
outperformanceRate = 1/3
```

tie 不算。

------------------------------------------------------------------------

# 200. Test --- Generalization Gap

Validation：

``` text
0.10
```

Forward：

``` text
0.04
```

断言：

``` text
ForwardMinusValidationReturn = -0.06
AbsoluteGap = 0.06
```

------------------------------------------------------------------------

# 201. Test --- Missing Validation Return

selected Candidate 的 Validation Return 缺失。

断言 research lineage integrity failure。

------------------------------------------------------------------------

# 202. Test --- Forward Evaluator Rate

有 Evaluator，selected Windows：

``` text
PASS
FAIL
INDETERMINATE
```

断言：

``` text
passRate = 1/3
failCount = 1
indeterminateCount = 1
```

------------------------------------------------------------------------

# 203. Test --- No Evaluator

Study 没有 Evaluator。

断言：

``` text
ForwardEvaluatorPassRate = null
status = NOT_CONFIGURED
```

------------------------------------------------------------------------

# 204. Test --- Pooled Win Rate

多个 selected Window trade counts 聚合。

断言：

``` text
sum winning / sum total trade
```

而不是简单平均每 Window WinRate。

------------------------------------------------------------------------

# 205. Test --- Pooled Profit Factor

断言使用：

``` text
sum GrossProfit / sum GrossLoss
```

不是平均每 Window ProfitFactor。

------------------------------------------------------------------------

# 206. Test --- Profit Factor No Loss

GrossLoss = 0，GrossProfit \> 0。

断言：

``` text
value = null
status = POSITIVE_WITH_NO_LOSS
```

------------------------------------------------------------------------

# 207. Test --- Distinct Candidate Count

Selection：

``` text
A
A
B
NO_SELECTION
A
```

断言：

``` text
distinctSelectedCandidateCount = 2
```

------------------------------------------------------------------------

# 208. Test --- Selection Concentration

同上：

``` text
A selected 3
B selected 1
S = 4
```

断言：

``` text
SelectionConcentrationRate = 0.75
```

------------------------------------------------------------------------

# 209. Test --- Selection State Change

序列：

``` text
A
A
B
NO_SELECTION
A
```

相邻 state changes：

``` text
A→A no
A→B yes
B→NO_SELECTION yes
NO_SELECTION→A yes
```

断言：

``` text
changeCount = 3
changeRate = 3/4
```

------------------------------------------------------------------------

# 210. Test --- Candidate Switch Count

同一序列：

``` text
A→B
```

计 Candidate switch。

``` text
B→NO_SELECTION
NO_SELECTION→A
```

不计 CandidateSwitchCount。

断言：

``` text
candidateSwitchCount = 1
```

------------------------------------------------------------------------

# 211. Test --- Numeric Parameter Distance

Parameter range：

``` text
0..100
```

A=20，B=50。

断言：

``` text
distance = 0.30
```

------------------------------------------------------------------------

# 212. Test --- Enum Parameter Distance

同值：

``` text
0
```

不同值：

``` text
1
```

------------------------------------------------------------------------

# 213. Test --- Parameter Transition Distance

两个 dimensions：

``` text
distance1 = 0.2
distance2 = 1.0
```

断言：

``` text
transitionDistance = 0.6
```

------------------------------------------------------------------------

# 214. Test --- Parameter Stability

两个 comparable transitions：

``` text
0.2
0.4
```

断言：

``` text
meanDistance = 0.3
stabilityIndex = 0.7
```

------------------------------------------------------------------------

# 215. Test --- No Cross-Gap Parameter Comparison

Selection：

``` text
A
NO_SELECTION
B
```

断言：

``` text
comparableParameterTransitionCount = 0
ParameterStabilityIndex = null
```

不能直接比较 A→B。

------------------------------------------------------------------------

# 216. Test --- Parameter Lineage Missing

Candidate 缺少 frozen assignment。

断言：

``` text
WALK_FORWARD_OOS_PARAMETER_LINEAGE_INVALID
```

------------------------------------------------------------------------

# 217. Test --- Metric Null Semantics

所有 denominator-zero metrics 必须：

``` text
null + explicit status
```

不能 0。

------------------------------------------------------------------------

# 218. Test --- Observation Hash Determinism

只改变：

``` text
createdAt
```

ObservationHash 不变。

改变 selectedForwardReturn：

``` text
hash changes
```

------------------------------------------------------------------------

# 219. Test --- Curve Hash Determinism

相同 ordered points：

``` text
same hash
```

不同 DB page size：

``` text
same hash
```

------------------------------------------------------------------------

# 220. Test --- Metric Hash Determinism

相同 facts、不同计算线程：

``` text
same metricHash
```

------------------------------------------------------------------------

# 221. Test --- Aggregate Hash Determinism

相同：

``` text
executionResultHash
aggregationVersion
metrics
curves
```

断言：

``` text
same aggregateHash
```

------------------------------------------------------------------------

# 222. Test --- Concurrent Aggregate Command

并发两次计算。

断言：

``` text
one formal AggregateSnapshot
```

------------------------------------------------------------------------

# 223. Test --- Aggregate Versioning

同 Study：

``` text
V1 aggregate
future V2 aggregate
```

必须是两个 immutable Snapshot。

V2 不覆盖 V1。

------------------------------------------------------------------------

# 224. Test --- Robustness PASS

定义明确 hard constraints，所有满足。

断言：

``` text
PASS
```

------------------------------------------------------------------------

# 225. Test --- Robustness FAIL

至少一个 constraint 明确不满足。

断言：

``` text
FAIL
```

------------------------------------------------------------------------

# 226. Test --- Robustness INDETERMINATE

Constraint 引用：

``` text
PARAMETER_STABILITY_INDEX
```

但 metric NOT_APPLICABLE。

断言：

``` text
INDETERMINATE
```

不是 FAIL，也不是把 null 当 0。

------------------------------------------------------------------------

# 227. Test --- PRE_REGISTERED Provenance

Evaluator 在 Study READY 时注册。

完成后评价。

断言：

``` text
provenance = PRE_REGISTERED
```

------------------------------------------------------------------------

# 228. Test --- POST_HOC Provenance

Study COMPLETED 后才创建/关联 Evaluator。

断言：

``` text
provenance = POST_HOC
```

------------------------------------------------------------------------

# 229. Test --- Cannot Fake Pre-Registration

Study RUNNING 后尝试创建 PRE_REGISTERED link。

断言拒绝。

------------------------------------------------------------------------

# 230. Test --- Evaluation Hash

相同 Aggregate + Definition + Provenance：

``` text
same evaluationHash
```

不同 threshold：

``` text
different evaluatorDefinitionHash
different evaluationHash
```

------------------------------------------------------------------------

# 231. Test --- Robustness Does Not Mutate Selection

执行 PASS/FAIL/INDETERMINATE evaluator。

断言所有：

``` text
SelectionRecord
WindowResult
executionResultHash
```

不变。

------------------------------------------------------------------------

# 232. Test --- Robustness Does Not Promote

Robustness PASS。

断言：

``` text
StrategyVersion status unchanged
Champion unchanged
Live switch unchanged
```

------------------------------------------------------------------------

# 233. Test --- Equity Streaming

大量 OOS points 使用 paging/streaming。

断言：

``` text
no missing point
no duplicate point
stable globalSequence
stable hash
```

------------------------------------------------------------------------

# 234. Test --- No Dataset Reload

Architecture/integration test 验证 OOS Aggregator 不通过 Dataset Reader
重新跑历史 Kline。

------------------------------------------------------------------------

# 235. Test --- No Wall Clock Dependency

改变 machine current time。

相同 immutable inputs：

``` text
same metrics
same aggregateHash
same evaluationHash
```

------------------------------------------------------------------------

# 236. Test --- No Randomness

不同 thread scheduling：

``` text
same output
```

------------------------------------------------------------------------

# 237. Architecture Test

Spring Modulith / ArchUnit 验证 08C 不访问：

``` text
backtest.internal
strategy.internal
portfolio.internal
trading.internal
market.internal
```

只通过 Public API / immutable research projections。

------------------------------------------------------------------------

# 238. PostgreSQL Testcontainers

至少覆盖：

``` text
Observation uniqueness
MetricSnapshot uniqueness
AggregateSnapshot uniqueness
EquityPoint PK/order
PRE_REGISTERED link rule
EvaluatorDefinition immutability
EvaluationResult uniqueness
concurrent aggregate claim
hash mismatch detection
immutable completed outputs
```

------------------------------------------------------------------------

# 239. Performance Test

例如：

``` text
100 Walk-Forward Windows
each 1,000 Forward EquityPoints
```

验证：

``` text
streaming aggregation
bounded memory
stable ordering
stable hashes
no N+1 query per equity point
```

------------------------------------------------------------------------

# 240. Implementation Tasks

## Task 1 --- Implement OOS Domain Model

实现：

``` text
WalkForwardOosWindowObservation
WalkForwardOosEquityPoint
WalkForwardOosMetricSnapshot
WalkForwardOosAggregateSnapshot
```

## Task 2 --- Implement Source Integrity Validator

验证：

``` text
Study completion
Window count/order
Selection lineage
Forward lineage
research conditions
base currency
metric hashes
equity curves
```

## Task 3 --- Implement Window Observation Builder

从 immutable Window/Forward/Metric facts 生成 Observation。

## Task 4 --- Implement CASH No-Selection Policy

V1 固定：

``` text
NoSelectionPolicy = CASH
```

禁止 Baseline fallback。

## Task 5 --- Implement OOS Equity Stitcher

生成：

``` text
POLICY
BASELINE
```

normalized equity indices。

## Task 6 --- Implement Cross-Window Drawdown

复用 06D drawdown semantics。

## Task 7 --- Implement OOS Metric Registry

建立 typed：

``` text
WalkForwardMetricKey
```

## Task 8 --- Implement OOS Metric Calculator

至少实现 94 节所有 V1 keys。

## Task 9 --- Implement Generalization Metrics

Validation → Forward Return gap。

## Task 10 --- Implement Selection Stability

实现：

``` text
coverage
distinct count
concentration
state change
candidate switch
```

## Task 11 --- Implement Parameter Stability

复用 07A ParameterAssignments/Descriptors。

## Task 12 --- Implement Hashing

实现：

``` text
observationHash
windowObservationSetHash
policyCurveHash
baselineCurveHash
metricHash
aggregateHash
```

## Task 13 --- Implement Aggregate Persistence

Flyway + jOOQ：

``` text
walk_forward_oos_window_observation
walk_forward_oos_equity_point
walk_forward_oos_metric_snapshot
walk_forward_oos_aggregate_snapshot
```

## Task 14 --- Implement Aggregate Idempotency

支持：

``` text
concurrent command
crash before completion
completed snapshot reuse
hash verification
```

## Task 15 --- Implement Robustness Evaluator Definition

typed MetricKey + simple operators。

## Task 16 --- Implement Evaluation Provenance

支持：

``` text
PRE_REGISTERED
POST_HOC
```

## Task 17 --- Implement Robustness Evaluator

输出：

``` text
PASS
FAIL
INDETERMINATE
constraint results
objective values
evaluationHash
```

## Task 18 --- Implement Robustness Persistence

Flyway + jOOQ：

``` text
walk_forward_robustness_evaluator_definition
walk_forward_robustness_registration
walk_forward_robustness_evaluation_result
```

## Task 19 --- Implement Public API

完成 159\~162 节 API。

## Task 20 --- Implement Frontend Projection

OOS Summary、Equity Chart、Window Table、Selection Stability、Robustness
Evaluation。

## Task 21 --- Implement Observability

Metrics + structured logs + events。

## Task 22 --- Add Tests

完成 177\~239 节测试。

------------------------------------------------------------------------

# 241. Acceptance Criteria

完成本规格后必须满足：

1.  只有 COMPLETED WalkForwardStudy 可生成正式 OOS Aggregate。
2.  FAILED Study 不生成正式 Aggregate。
3.  CANCELLED Study 不生成正式 Aggregate。
4.  RUNNING Study 不生成正式 Aggregate。
5.  Aggregate 绑定 definitionHash。
6.  Aggregate 绑定 windowPlanHash。
7.  Aggregate 绑定 executionResultHash。
8.  AggregationVersion 固定为 V1。
9.  OOS MetricDefinitionVersion 固定为 V1。
10. Aggregation version 未来变化创建新 Snapshot。
11. 不覆盖旧 AggregateSnapshot。
12. 每个 FORWARD Window 生成一个 immutable Observation。
13. Observation 按 windowOrdinal 排序。
14. Observation 不依赖 DB row order。
15. Window count 必须与 completed plan 一致。
16. Forward ranges 必须 contiguous。
17. V1 不接受 Forward gap。
18. V1 不接受 Forward overlap。
19. 所有 Forward child 使用相同 base currency。
20. 所有 Forward child 使用相同 InitialPortfolioDefinition。
21. 所有 Forward child common research conditions 一致。
22. Baseline Forward result 每个 Window 必须存在。
23. SELECTED Window 必须存在 selected Forward result。
24. selected Forward identity 必须匹配 SelectionRecord。
25. No-Selection Window 不得存在正式 selected Forward result。
26. MetricSnapshot 必须存在且 hash 有效。
27. Equity Curve 必须完整。
28. selected/baseline timeline 必须兼容。
29. StartingEquity 必须大于 0。
30. child equity 不得为负。
31. Metric Return 与 equity ratio 一致。
32. 不直接相加 EndingEquity。
33. 不跨 Window 传递真实 Portfolio。
34. 使用 normalized OOS equity index。
35. OOS index base = 1。
36. 同时构建 POLICY track。
37. 同时构建 BASELINE track。
38. NoSelectionPolicy V1 = CASH。
39. No Selection 不得自动 Baseline fallback。
40. No Selection policy return = 0。
41. No Selection policy curve flat。
42. No Selection 时间轴来自同 Window evaluation timeline。
43. Selected Window POLICY 使用 selected Candidate curve。
44. Baseline track 使用 Baseline curve。
45. 后续 Window 不重复 initial boundary point。
46. PolicyCompoundedReturn 使用乘法复利。
47. BaselineCompoundedReturn 使用乘法复利。
48. 不把 ΣWindowReturn 当 compounded return。
49. final Policy index 与 compounded return 一致。
50. final Baseline index 与 compounded return 一致。
51. Policy MaxDrawdown 基于 stitched curve。
52. Baseline MaxDrawdown 基于 stitched curve。
53. MaxDrawdown 能捕获跨 Window peak。
54. SelectionCoverageRate 正确定义。
55. 保存 totalWindowCount。
56. 保存 selectedWindowCount。
57. 保存 noSelectionWindowCount。
58. Zero selection 时 coverage = 0。
59. Zero selection 时 PolicyCompoundedReturn = 0。
60. Zero selection 时 PolicyMaxDrawdown = 0。
61. Zero selection 时 selected-only metrics = null/N/A。
62. PositiveSelectedWindowRate 只使用 selected Windows。
63. NegativeSelectedWindowRate 只使用 selected Windows。
64. zero return 不计 positive/negative。
65. MeanSelectedWindowReturn 正确。
66. MedianSelectedWindowReturn 正确。
67. StdDev 使用 population definition。
68. StdDev 最终计算不使用 double。
69. Best/Worst Selected Window Return 正确。
70. ReturnDeltaVsBaseline 正确。
71. ReturnOutperformanceRate tie 不算 outperformance。
72. MeanReturnDeltaVsBaseline 正确。
73. PolicyCompoundedReturnDeltaVsBaseline 正确。
74. RelativeWealthRatio 正确。
75. BaselineFinalIndex=0 时 relative wealth metric null。
76. selected Window 计算 Validation→Forward Return gap。
77. MeanForwardMinusValidationReturn 正确。
78. MeanAbsoluteForwardValidationGap 正确。
79. selected Candidate Validation Return 缺失视为 lineage failure。
80. 有 Evaluator 时计算 ForwardEvaluatorPassRate。
81. 记录 Forward Evaluator FAIL count。
82. 记录 Forward Evaluator INDETERMINATE count。
83. 无 Evaluator 时 pass rate = null/NOT_CONFIGURED。
84. TotalSelectedTradeCount 正确。
85. SelectedWindowTradeActivityRate 正确。
86. PooledWinRate 使用 pooled counts。
87. PooledProfitFactor 使用 pooled gross amounts。
88. PooledProfitFactor 保持 06D edge semantics。
89. Raw NetPnL sum 不替代 compounded return。
90. Selection identity series 包含 NO_SELECTION。
91. DistinctSelectedCandidateCount 正确。
92. SelectionConcentrationRate 正确。
93. SelectionStateChangeCount 正确。
94. SelectionStateChangeRate 正确。
95. CandidateSwitchCount 只比较 adjacent selected-selected。
96. No Selection transition 不计 CandidateSwitchCount。
97. Parameter facts 来自 frozen 07A assignments。
98. Numeric parameter distance 正确归一化。
99. Boolean parameter distance 0/1。
100. Enum parameter distance 0/1。
101. TransitionDistance 使用 dimension mean。
102. V1 parameter dimensions 等权。
103. ParameterStabilityIndex = 1 - mean distance。
104. No comparable transition 时 stability = null/N/A。
105. 不跨 No Selection gap 比较参数。
106. Parameter lineage 缺失导致 aggregate integrity failure。
107. ParameterStability 不自动评价好坏。
108. WalkForwardMetricKey 是 typed registry。
109. MetricValue 有 explicit status。
110. null 不自动变成 0。
111. OosMetricSnapshot immutable。
112. OosMetricSnapshot 有 metricHash。
113. Observation 有 observationHash。
114. ordered Observation set 有 hash。
115. Policy curve 有 hash。
116. Baseline curve 有 hash。
117. AggregateSnapshot immutable。
118. AggregateSnapshot 有 aggregateHash。
119. operational timestamps 不进入 research hash。
120. DB UUID 不进入 research hash。
121. 不同 page size 不影响 hash。
122. 不同 thread scheduling 不影响 hash。
123. 相同 inputs 重算得到相同 AggregateHash。
124. Aggregate calculation 支持幂等。
125. 并发计算最多一个正式 V1 Aggregate。
126. 已完成 Aggregate hash mismatch 不得静默覆盖。
127. Aggregate failure 不回写 Study 为 FAILED。
128. 未完成 Aggregate operational failure 可重算。
129. RobustnessEvaluatorDefinition immutable。
130. Robustness constraints 使用 typed WalkForwardMetricKey。
131. V1 operator 仅 GT/GTE/LT/LTE/EQ。
132. 不引入脚本 DSL。
133. QSP 不提供 universal robustness threshold。
134. QSP 不提供 universal robustness score。
135. Robustness status 支持 PASS。
136. Robustness status 支持 FAIL。
137. Robustness status 支持 INDETERMINATE。
138. null required metric 导致 INDETERMINATE。
139. Robustness Evaluation 有 structured ConstraintResult。
140. Robustness Evaluation 记录 objective values。
141. Robustness Evaluation 不对 Studies 自动排名。
142. Evaluation provenance 支持 PRE_REGISTERED。
143. Evaluation provenance 支持 POST_HOC。
144. Study RUNNING 后不能伪造 PRE_REGISTERED。
145. PRE_REGISTERED registration history 可审计。
146. POST_HOC 在 UI/API 明确标记。
147. EvaluatorDefinition 不影响 executionResultHash。
148. Evaluation identity 使用 aggregateHash + evaluatorDefinitionHash。
149. EvaluationResult immutable。
150. EvaluationResult 有 evaluationHash。
151. 相同 evaluator 重复评价幂等。
152. 不同 evaluator 可评价同一 Aggregate。
153. Robustness PASS 不自动 Champion。
154. Robustness PASS 不自动 Live。
155. Robustness Evaluation 不修改 SelectionRecord。
156. Robustness Evaluation 不修改 WindowResult。
157. Robustness Evaluation 不修改 executionResultHash。
158. 08C 不自动产生 final Candidate。
159. Selection frequency 不等于 promotion。
160. Aggregate 表示 selection-policy OOS，而非必然单 Strategy OOS。
161. Aggregator core deterministic。
162. Aggregator core 不访问 Binance。
163. Aggregator core 不访问 Live Account。
164. Aggregator core 不调用 AI。
165. Aggregator core 不读取 wall clock 参与计算。
166. Aggregator core 不使用 uncontrolled randomness。
167. Aggregator 不修改 StrategyVersion。
168. Aggregator 不修改 SelectionRecord。
169. Aggregator 不修改 BacktestRun。
170. Robustness Evaluator core deterministic。
171. 所有金融/比例指标使用 BigDecimal。
172. 统一 WalkForwardMathContext。
173. BigDecimal sorting 使用 compareTo。
174. median 正确处理偶数样本。
175. sqrt 不通过 double 作为正式 truth。
176. OOS Aggregate status 有 CREATED/CALCULATING/COMPLETED/FAILED。
177. 正式 Snapshot 只有 COMPLETED。
178. OOS Window Observation 持久化。
179. OOS Equity Point 持久化。
180. OOS Metric Snapshot 持久化。
181. OOS Aggregate Snapshot 持久化。
182. Robustness Evaluator Definition 持久化。
183. Robustness Registration 持久化。
184. Robustness Evaluation Result 持久化。
185. 正式 outputs 不 hard delete。
186. 不用一个长事务包住全部聚合计算。
187. 不持有 DB transaction 进行长时间 stream/calculation。
188. Equity points 支持 streaming/paging。
189. 不重新加载 HistoricalDataset 做聚合。
190. 不重新执行 Strategy Runtime。
191. Public API 不暴露 internal repository。
192. Aggregate Command 不允许任意改变 NoSelectionPolicy。
193. PRE_REGISTERED 只允许 Study RUNNING 前。
194. Events after commit。
195. UI 展示 Selection Coverage。
196. UI 展示 POLICY 与 BASELINE OOS curves。
197. UI No Selection Window 显示 POLICY flat。
198. UI 展示 Window OOS table。
199. UI 展示 Validation→Forward gap。
200. UI 展示 selection stability。
201. UI 展示 parameter stability。
202. UI 不把 stability 自动标记为好坏。
203. UI 展示 Robustness constraints。
204. UI 区分 PRE_REGISTERED / POST_HOC。
205. UI null metrics 显示 N/A。
206. Micrometer 避免高基数 IDs。
207. Study Completion Gate Test 通过。
208. Window Count Integrity Test 通过。
209. Window Ordering Test 通过。
210. Forward Contiguity Test 通过。
211. Selection/Forward Mismatch Test 通过。
212. No Selection Unexpected Result Test 通过。
213. Baseline Required Test 通过。
214. Research Condition Compatibility Test 通过。
215. Base Currency Mismatch Test 通过。
216. Return Consistency Test 通过。
217. Selected Window Stitching Test 通过。
218. No Selection CASH Test 通过。
219. No Baseline Fallback Test 通过。
220. Baseline Stitching Test 通过。
221. Curve/Product Invariant Test 通过。
222. Cross-Window Drawdown Test 通过。
223. Zero Selection Coverage Test 通过。
224. Full Selection Coverage Test 通过。
225. Positive/Negative Rate Test 通过。
226. Mean/Median Test 通过。
227. BigDecimal StdDev Test 通过。
228. Baseline Return Delta Test 通过。
229. Return Outperformance Rate Test 通过。
230. Generalization Gap Test 通过。
231. Missing Validation Return Test 通过。
232. Forward Evaluator Rate Test 通过。
233. No Evaluator Test 通过。
234. Pooled Win Rate Test 通过。
235. Pooled Profit Factor Test 通过。
236. Profit Factor No Loss Test 通过。
237. Distinct Candidate Count Test 通过。
238. Selection Concentration Test 通过。
239. Selection State Change Test 通过。
240. Candidate Switch Count Test 通过。
241. Numeric Parameter Distance Test 通过。
242. Enum Parameter Distance Test 通过。
243. Parameter Transition Distance Test 通过。
244. Parameter Stability Test 通过。
245. No Cross-Gap Parameter Comparison Test 通过。
246. Parameter Lineage Missing Test 通过。
247. Metric Null Semantics Test 通过。
248. Observation Hash Determinism Test 通过。
249. Curve Hash Determinism Test 通过。
250. Metric Hash Determinism Test 通过。
251. Aggregate Hash Determinism Test 通过。
252. Concurrent Aggregate Command Test 通过。
253. Aggregate Versioning Test 通过。
254. Robustness PASS Test 通过。
255. Robustness FAIL Test 通过。
256. Robustness INDETERMINATE Test 通过。
257. PRE_REGISTERED Provenance Test 通过。
258. POST_HOC Provenance Test 通过。
259. Cannot Fake Pre-Registration Test 通过。
260. Evaluation Hash Test 通过。
261. Robustness Does Not Mutate Selection Test 通过。
262. Robustness Does Not Promote Test 通过。
263. Equity Streaming Test 通过。
264. No Dataset Reload Test 通过。
265. No Wall Clock Dependency Test 通过。
266. No Randomness Test 通过。
267. Spring Modulith / ArchUnit boundary tests 通过。
268. PostgreSQL Testcontainers 通过。
269. bounded-memory performance test 通过。
270. `mvn test` 通过。
271. `mvn verify` 通过。

------------------------------------------------------------------------

# 242. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

OOS Aggregation:
- aggregationVersion:
- metricDefinitionVersion:
- executionResultHash:
- noSelectionPolicy:
- aggregateHash:

Source Integrity:
- completed window count:
- contiguous Forward validation:
- research condition validation:
- base currency:
- metric/equity validation:

Window Observations:
- observation count:
- selected windows:
- no-selection windows:
- windowObservationSetHash:

OOS Equity:
- policy curve points:
- policyCurveHash:
- baseline curve points:
- baselineCurveHash:
- policy final index:
- baseline final index:

OOS Metrics:
- selectionCoverageRate:
- policyCompoundedReturn:
- policyMaxDrawdownRate:
- baselineCompoundedReturn:
- baselineMaxDrawdownRate:
- returnDeltaVsBaseline:
- positiveSelectedWindowRate:
- meanSelectedWindowReturn:
- medianSelectedWindowReturn:
- returnOutperformanceRate:
- meanForwardMinusValidationReturn:
- trade activity:
- selection stability:
- parameterStabilityIndex:
- metricHash:

Robustness Evaluator:
- definition version:
- evaluatorDefinitionHash:
- provenance support:
- PASS/FAIL/INDETERMINATE:
- evaluationHash:

No-selection semantics:
- ...

Parameter distance semantics:
- ...

Null semantics:
- ...

Determinism:
- ...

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

Deferred to Shadow:
- Challenger/Champion Shadow execution
- real-market paper-equivalent comparison
- Shadow observation windows
- Shadow promotion evidence

Deferred to Promotion Gate:
- whether Walk-Forward PASS is mandatory
- whether PRE_REGISTERED is required
- minimum Shadow evidence
- manual approval workflow
- Champion replacement

Deferred to Evolution:
- AI Candidate proposal
- adaptive mutation
- multi-generation research
- research memory

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 243. Final Constraint

08C 必须始终遵守：

``` text
completed immutable FORWARD facts
→ validate lineage
→ build ordered OOS observations
→ apply explicit CASH no-selection policy
→ stitch normalized POLICY / BASELINE equity indices
→ calculate typed OOS metrics
→ freeze AggregateSnapshot
→ optionally evaluate explicit RobustnessDefinition
```

严格禁止：

``` text
No Selection
→ silently use Baseline as selected policy

FORWARD result
→ rewrite historical SelectionRecord

Window ending Portfolio
→ become next Window real Portfolio

sum(Window Return)
→ claim compounded return

sum(Ending Equity)
→ claim portfolio equity

null metric
→ silently convert to 0

high parameter stability
→ automatically call strategy robust

Robustness PASS
→ automatically promote Champion

POST_HOC evaluator
→ present as PRE_REGISTERED
```

正式 V1 的连续 OOS policy 语义固定为：

``` text
SELECTED Window:
    selected Candidate Forward return/equity

NO_SELECTION Window:
    CASH
    return = 0
    equity index flat

BASELINE:
    independent reference track
    never implicit policy fallback
```

最终可复现链路：

``` text
WalkForward ExecutionResultHash
+ WALK_FORWARD_OOS_AGGREGATION_V1
+ ordered immutable Window observations
+ POLICY/Baseline normalized curves
+ WALK_FORWARD_OOS_METRICS_V1
→ OOS MetricHash
→ AggregateHash

AggregateHash
+ immutable RobustnessEvaluatorDefinitionHash
+ PRE_REGISTERED or POST_HOC provenance
→ PASS / FAIL / INDETERMINATE
→ EvaluationHash
```

只有当 QSP 能明确区分：

``` text
selection coverage
selected-strategy performance
cash fallback
baseline reference
generalization gap
selection stability
parameter stability
robustness constraints
```

并且这些事实都不能反向污染已经完成的 TRAIN / VALIDATION / Selection /
FORWARD，Walk-Forward 才真正形成可审计、可复现、可供下一阶段 Shadow
Evaluation 使用的样本外研究证据。
