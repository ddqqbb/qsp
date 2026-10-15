# QSP-06D Backtest Metrics 与 Evaluator v1.0

> **Project**: Quant Strategy Platform（QSP）  
> **Module**: `backtest` / `research` integration  
> **Capability**: Backtest Metrics / Evaluation / Report  
> **Backend**: `unx`  
> **Java Root Package**: `com.qsp`  
> **Document Version**: v1.0  
> **Document Type**: Codex Development Specification  
> **Prerequisites**:
> - `QSP-00-开发总基线-v1.0.md`
> - `QSP-04E-Strategy-Decision与Reason-Code-v1.0.md`
> - `QSP-05A-Portfolio与资金模型-v1.0.md`
> - `QSP-05B-独立Position生命周期-v1.0.md`
> - `QSP-05D-Order-Fill与手续费模型-v1.0.md`
> - `QSP-05F-PnL与Profit-Exit-v1.0.md`
> - `QSP-06A-Historical-Dataset与Replay-Clock-v1.0.md`
> - `QSP-06B-Backtest-Execution-Simulator-v1.0.md`
> - `QSP-06C-Backtest-Runner与Determinism-v1.0.md`

---

# 1. Objective

本文件定义 QSP Backtest 的 Metrics、Evaluator 和可审计结果报告模型。

目标是把一个已 `COMPLETED` 的 BacktestRun 转换为：

```text
immutable run facts
→ deterministic metric calculation
→ metric snapshot
→ evaluation result
→ research/report output
```

核心原则：

> Metrics 是对已经发生的 Backtest 事实进行确定性计算，不参与该 Run 的交易决策。

---

# 2. Scope

本规格正式定义：

```text
BacktestMetricSnapshot
metric calculation boundary
equity curve
drawdown
trade statistics
capital utilization statistics
no-capital duration
holding-time statistics
profit factor
return
ending equity
EvaluatorDefinition
EvaluationResult
hard constraints
objective metrics
comparison semantics
report model
persistence
API
tests
```

---

# 3. Non-Goals

本规格不定义：

```text
Experiment parameter generation
automatic candidate ranking/promotion
Walk-Forward
Shadow
Live promotion
AI recommendation
Sharpe/Sortino as mandatory V1 metrics
benchmark alpha/beta
statistical significance
Monte Carlo
```

这些可在后续研究规格中扩展。

---

# 4. Input Contract

Metrics 只能计算：

```text
BacktestRun.status = COMPLETED
```

Run 必须已经具备：

```text
BacktestRunDefinition
ResultFingerprint
Run Summary
Portfolio/Position/Trade/Fill audit facts
final valuation
```

---

# 5. FAILED/CANCELLED Runs

```text
FAILED
CANCELLED
```

不得生成正式可比较的：

```text
BacktestMetricSnapshot
EvaluationResult
```

可生成 operational diagnostics，但不是正式研究结果。

---

# 6. Metric Snapshot

建议：

```text
BacktestMetricSnapshot
├── metricSnapshotId
├── backtestRunId
├── resultFingerprint
├── metricDefinitionVersion
├── metricValues
├── metricHash
├── calculatedAt
└── immutable
```

---

# 7. Why Snapshot Is Immutable

同一 Run 的指标计算算法未来可能升级。

因此必须区分：

```text
Run facts
Metric Definition Version
Metric Snapshot
```

不能静默覆盖旧研究结果。

---

# 8. Metric Definition Version

至少保存：

```text
metricDefinitionVersion
```

例如：

```text
BACKTEST_METRICS_V1
```

---

# 9. Metric Hash

对：

```text
resultFingerprint
metricDefinitionVersion
canonical metric values
```

生成：

```text
SHA-256 metricHash
```

用于审计与重复计算校验。

---

# 10. Required V1 Metrics

正式 V1 至少包含：

```text
Net PnL
Return
Max Drawdown
Trade Count
Win Rate
Loss Rate
Average Profit
Average Loss
Profit Factor
Average Holding Time
Maximum Holding Time
Maximum Capital Utilization
Longest No-Capital Duration
Ending Equity
```

并建议增加：

```text
Starting Equity
Gross Profit
Gross Loss
Winning Trade Count
Losing Trade Count
Breakeven Trade Count
Open Position Count
Realized PnL
Unrealized PnL
Fee Total
```

---

# 11. Base Currency

所有金额型指标必须明确：

```text
portfolio base currency
```

V1 例如：

```text
USDT
```

不得把不同币种未经估值直接相加。

---

# 12. BigDecimal

所有金融指标：

```text
BigDecimal
```

禁止用 `double/float` 作为最终计算真相。

---

# 13. Trade Definition

V1 Metric 中的一个 `Trade` 指：

> 一个 QSP 独立 Position 从首次 Entry Fill 到最终 CLOSED 的完整生命周期。

因此：

```text
one Position = at most one completed Trade
```

---

# 14. Partial Fill

同一 Position 多个：

```text
Entry Fill
Exit Fill
```

仍属于一个 Trade。

不能按 Fill 数量统计 Trade Count。

---

# 15. Open Position

Run 结束时仍：

```text
OPEN
DEEP_HOLD
PENDING_EXIT
```

的 Position：

```text
not counted as completed Trade
```

但其 Unrealized PnL 必须计入 Ending Equity。

---

# 16. Trade Count

```text
TradeCount
=
count(completed Trades)
```

---

# 17. Net PnL

Run 级：

```text
NetPnL
=
EndingEquity - StartingEquity
```

这是 V1 权威定义。

---

# 18. Why Equity-Based Net PnL

因为 Run 结束时可能有未平仓 Position。

若只：

```text
sum realized trade pnl
```

会漏掉 Unrealized PnL。

---

# 19. Realized PnL

```text
RealizedPnL
=
sum(realized PnL of closed/partially realized position effects)
```

最终应与 Portfolio accounting 对齐。

---

# 20. Unrealized PnL

Run 结束：

```text
UnrealizedPnL
=
sum(open Position unrealized PnL at final valuation)
```

---

# 21. Reconciliation Invariant

正常：

```text
NetPnL
=
RealizedPnL + UnrealizedPnL
```

允许仅有明确 rounding policy 的微小表示差异。

若不成立：

```text
metric calculation fails
```

而不是悄悄修正。

---

# 22. Starting Equity

V1 flat start：

```text
StartingEquity = InitialCapital
```

---

# 23. Ending Equity

直接使用 06C Finalizer 的权威：

```text
EndingEquity
```

Metrics 不重新用另一套估值逻辑。

---

# 24. Return

```text
Return
=
NetPnL / StartingEquity
```

前提：

```text
StartingEquity > 0
```

---

# 25. Percentage Presentation

内部保存：

```text
decimal rate
```

例如：

```text
0.125
```

UI 显示：

```text
12.5%
```

---

# 26. Gross Profit

```text
GrossProfit
=
sum(max(tradeNetPnL, 0))
```

仅对：

```text
completed Trades
```

---

# 27. Gross Loss

建议保存为正的损失绝对值：

```text
GrossLoss
=
sum(abs(min(tradeNetPnL, 0)))
```

---

# 28. Winning Trade

```text
tradeNetPnL > 0
```

---

# 29. Losing Trade

```text
tradeNetPnL < 0
```

---

# 30. Breakeven Trade

```text
tradeNetPnL = 0
```

---

# 31. Win Rate

正式 V1：

```text
WinRate
=
WinningTradeCount / TradeCount
```

Breakeven 留在 denominator。

---

# 32. Loss Rate

```text
LossRate
=
LosingTradeCount / TradeCount
```

因此：

```text
WinRate + LossRate
```

不一定等于 1，因为存在 Breakeven。

---

# 33. Zero Trade Semantics

若：

```text
TradeCount = 0
```

则：

```text
WinRate = null
LossRate = null
AverageProfit = null
AverageLoss = null
ProfitFactor = null
AverageHoldingTime = null
MaximumHoldingTime = null
```

不要伪造为 0。

---

# 34. Average Profit

```text
AverageProfit
=
GrossProfit / WinningTradeCount
```

若没有 winning trade：

```text
null
```

---

# 35. Average Loss

保存为正绝对值：

```text
AverageLoss
=
GrossLoss / LosingTradeCount
```

若没有 losing trade：

```text
null
```

---

# 36. Profit Factor

```text
ProfitFactor
=
GrossProfit / GrossLoss
```

---

# 37. Profit Factor Edge Cases

若：

```text
GrossLoss > 0
```

正常计算。

若：

```text
GrossLoss = 0
and GrossProfit > 0
```

数学上趋于正无穷。

V1 不使用 Infinity BigDecimal，表示：

```text
profitFactor = null
profitFactorStatus = POSITIVE_WITH_NO_LOSS
```

若二者均 0：

```text
profitFactor = null
profitFactorStatus = NO_PROFIT_NO_LOSS
```

---

# 38. Holding Time

Completed Trade：

```text
HoldingTime
=
position.closedAt - position.openedAt
```

---

# 39. Average Holding Time

```text
AverageHoldingTime
=
sum(completed trade holding durations)
/ TradeCount
```

建议内部：

```text
Duration / seconds
```

---

# 40. Maximum Holding Time

```text
max(completed trade holding duration)
```

---

# 41. Open Position Holding Time

正式 V1：

```text
not included
```

在 completed Trade holding statistics 中。

可额外报告：

```text
maxOpenPositionAgeAtEnd
```

但不是 required metric。

---

# 42. Fee Total

```text
FeeTotal
=
sum(all Fill feeQuoteValue)
```

必须包含：

```text
entry fees
exit fees
```

---

# 43. Pending Fee Valuation

正式 Backtest Simulator V1 fee 已 deterministic quote-valued。

如果出现：

```text
feeQuoteValue unresolved
```

Metric calculation：

```text
fail
```

不能忽略。

---

# 44. Equity Curve

Max Drawdown 必须基于明确 Equity Curve。

建议每个 evaluation Kline 结束后记录：

```text
EquityPoint
├── eventSequence
├── asOf
├── availableCapital
├── frozenCapital
├── positionCapital
├── realizedPnL
├── unrealizedPnL
└── equity
```

---

# 45. Equity Point Timing

在 Kline N：

```text
all decisions/executions/settlements completed
```

后记录 EquityPoint。

即：

```text
end-of-event equity
```

---

# 46. Initial Equity Point

在 evaluation phase 开始前增加：

```text
StartingEquity point
```

便于 Drawdown 从初始资本开始计算。

---

# 47. Why Not Use Trade-Only Equity

只在 Trade close 时采样会漏掉：

```text
large unrealized drawdown
```

因此正式 V1 使用：

```text
per evaluation Kline equity
```

---

# 48. Equity Valuation

每个 Kline 末：

```text
open Positions valued at current closed Kline close
```

使用 05F 权威 valuation 规则。

---

# 49. Max Drawdown

定义 Running Peak：

```text
PeakEquity_t
=
max(Equity_0 ... Equity_t)
```

Drawdown Amount：

```text
DrawdownAmount_t
=
PeakEquity_t - Equity_t
```

Drawdown Rate：

```text
DrawdownRate_t
=
DrawdownAmount_t / PeakEquity_t
```

---

# 50. Max Drawdown Outputs

建议同时保存：

```text
maxDrawdownAmount
maxDrawdownRate
maxDrawdownPeakTime
maxDrawdownTroughTime
```

---

# 51. Peak Equity Guard

若：

```text
PeakEquity <= 0
```

Rate 无定义。

正常 V1 初始资本 > 0，因此不应出现。

---

# 52. Drawdown Recovery

V1 required metric 不要求：

```text
drawdown duration
recovery duration
```

但可预留未来扩展。

---

# 53. Capital Utilization

必须沿用 Portfolio 正式定义。

若 05A/05F 当前正式实现定义为 cost-based allocation utilization，则 Metrics 不另创公式。

推荐表达：

```text
CapitalUtilization
=
(positionCapital + frozenCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

---

# 54. Metric Source of Truth

更优先：

```text
PortfolioSnapshot.capitalUtilization
```

由 Portfolio Domain 统一计算。

Metrics 只聚合。

---

# 55. Maximum Capital Utilization

```text
MaximumCapitalUtilization
=
max(capitalUtilization over evaluation Equity/Portfolio points)
```

---

# 56. No-Capital State

定义：

```text
availableCapital < minimum amount required to open the configured next position
```

而不是简单：

```text
availableCapital == 0
```

---

# 57. Why

例如：

```text
available = 500 USDT
configured order amount = 2000 USDT
```

从策略角度已经：

```text
NO_CAPITAL for new entry
```

---

# 58. No-Capital Threshold

必须从 Run frozen trading config / eligibility config 获取：

```text
minimumRequiredEntryCapital
```

不能由 Metrics 猜。

---

# 59. No-Capital Interval

在每个 evaluation event 末判断：

```text
canOpenConfiguredPosition?
```

形成连续状态区间。

---

# 60. Longest No-Capital Duration

建议用 Event Time：

```text
end - start
```

计算最长连续：

```text
NO_CAPITAL
```

时间。

---

# 61. End Boundary

若 NO_CAPITAL 一直持续到 Run 结束：

```text
interval ends at final evaluation Kline closeTime
```

---

# 62. Event Count Alternative

同时可保存：

```text
longestNoCapitalBars
```

便于不同 interval 比较时审计。

---

# 63. Capital Utilization and Equity

不要用当前市值波动导致 utilization 定义漂移，除非 Portfolio Domain 已明确如此。

Metrics 必须：

```text
consume domain-defined utilization
```

而不是重新解释。

---

# 64. Trade PnL

每个 completed Trade 的：

```text
tradeNetPnL
```

来自 05F 权威 Trade/Position settlement。

Metrics 不从 entry/exit price 重新发明另一套手续费公式。

---

# 65. Partial Exit

如果一个 Position 多次 partial exit：

```text
still one completed Trade
```

最终：

```text
tradeNetPnL
```

包含全部 realized segments。

---

# 66. Trade Return

V1 required metrics 不要求 Average Trade Return。

未来可基于：

```text
tradeNetPnL / allocated acquisition cost
```

扩展。

---

# 67. Metric Calculator

建议：

```java
public interface BacktestMetricCalculator {
    BacktestMetricSnapshot calculate(BacktestMetricContext context);
}
```

---

# 68. Metric Context

建议：

```text
BacktestMetricContext
├── run
├── definition
├── runSummary
├── resultFingerprint
├── equityCurve
├── completedTrades
├── openPositions
├── fills
├── portfolioSnapshots
└── metricDefinition
```

---

# 69. Calculator Purity

核心计算必须：

```text
deterministic
no network
no AI
no wall clock dependency
```

`calculatedAt` 仅 metadata，不参与 metricHash。

---

# 70. Recalculation

同：

```text
resultFingerprint
metricDefinitionVersion
```

重复计算应得到：

```text
same metric values
same metricHash
```

---

# 71. Metric Value Model

不要只保存一个不可查询的大 JSON。

推荐：

```text
typed columns for core V1 metrics
+
metrics_json for extensibility
```

---

# 72. Suggested Typed Fields

```text
startingEquity
endingEquity
netPnL
returnRate
realizedPnL
unrealizedPnL
grossProfit
grossLoss
tradeCount
winningTradeCount
losingTradeCount
breakevenTradeCount
winRate
lossRate
averageProfit
averageLoss
profitFactor
profitFactorStatus
averageHoldingSeconds
maximumHoldingSeconds
maxDrawdownAmount
maxDrawdownRate
maximumCapitalUtilization
longestNoCapitalSeconds
longestNoCapitalBars
feeTotal
openPositionCount
```

---

# 73. Evaluator Purpose

Metric 回答：

```text
发生了什么？
```

Evaluator 回答：

```text
这组 Metrics 是否满足某个明确研究定义？
```

Evaluator 不自动把 Candidate 升为 Champion。

---

# 74. EvaluatorDefinition

建议：

```text
EvaluatorDefinition
├── evaluatorDefinitionId
├── name
├── version
├── hardConstraints
├── objectiveDefinitions
├── comparisonPolicy
├── definitionHash
├── createdAt
└── immutable
```

---

# 75. Hard Constraints

例如：

```text
tradeCount >= 30
maxDrawdownRate <= 0.15
endingEquity > startingEquity
```

这些只是配置示例，不是 QSP 默认推荐阈值。

---

# 76. Objective Definitions

例如：

```text
MAXIMIZE_RETURN
MINIMIZE_MAX_DRAWDOWN
MAXIMIZE_PROFIT_FACTOR
```

V1 Evaluator 可以记录多个 objective。

---

# 77. No Universal Score Required

V1 不要求把所有指标压成：

```text
one magic score
```

避免过早建立未经验证的权重。

---

# 78. Evaluation Result

建议：

```text
BacktestEvaluationResult
├── evaluationResultId
├── backtestRunId
├── metricSnapshotId
├── evaluatorDefinitionId
├── status
├── constraintResults
├── objectiveValues
├── evaluationHash
├── evaluatedAt
└── immutable
```

---

# 79. Evaluation Status

建议：

```text
PASS
FAIL
INDETERMINATE
```

---

# 80. PASS

所有：

```text
hard constraints
```

满足。

---

# 81. FAIL

至少一个：

```text
hard constraint
```

明确不满足。

---

# 82. INDETERMINATE

所需 Metric：

```text
null
missing
undefined
```

导致某个必要约束无法判断。

---

# 83. Example

如果：

```text
TradeCount = 0
ProfitFactor = null
```

而 Evaluator 要求：

```text
ProfitFactor >= 1.2
```

结果：

```text
INDETERMINATE
```

而不是把 null 当 0。

---

# 84. Constraint Result

建议：

```text
ConstraintResult
├── metricKey
├── operator
├── expectedValue
├── actualValue
├── status
└── reason
```

---

# 85. Supported Operators

V1 足够：

```text
GT
GTE
LT
LTE
EQ
```

不需要引入表达式 DSL。

---

# 86. Typed Metric Registry

推荐：

```text
MetricKey
```

枚举/typed key。

避免 Evaluator 任意读取：

```text
"some.json.path"
```

---

# 87. Objective Value

Evaluator 只记录：

```text
metric key
direction
actual value
```

不在 06D 自动排序多个 Strategy Candidate。

---

# 88. Comparison Policy

可以定义：

```text
BASELINE_RELATIVE
ABSOLUTE_ONLY
```

但 V1 先完整支持：

```text
ABSOLUTE_ONLY
```

Baseline comparison 可为 Experiment 使用。

---

# 89. Baseline Comparison

如果实现：

```text
Candidate Return - Baseline Return
Candidate Drawdown - Baseline Drawdown
```

必须要求：

```text
same DatasetRevision
same evaluation range
same ExecutionModel
same initial capital
compatible metric definition
```

---

# 90. Apples-to-Apples Guard

不同：

```text
dataset
fee model
slippage
range
```

的 Run 不应被默认当成严格策略对照。

系统应返回：

```text
comparisonCompatibility
```

---

# 91. Comparison Compatibility

建议：

```text
COMPATIBLE
PARTIALLY_COMPATIBLE
INCOMPATIBLE
```

但不对策略做优劣结论。

---

# 92. Compatibility Checks

至少比较：

```text
datasetRevisionId
evaluation range
initial portfolio
executionModelSnapshotId/hash
tradingRulesRevision
metricDefinitionVersion
```

---

# 93. Strategy Version May Differ

Candidate vs Baseline 的：

```text
StrategyVersion
ConfigSnapshot
```

当然可以不同，这是比较目标。

---

# 94. Report Model

建议：

```text
BacktestReport
├── run metadata
├── dataset metadata
├── strategy metadata
├── execution assumptions
├── metric snapshot
├── evaluation result optional
├── equity curve
├── drawdown curve
├── trade summary
├── open positions
└── audit references
```

---

# 95. Report Is Projection

Report 不是 Source of Truth。

它可以从：

```text
Run + Snapshot + audit facts
```

重建。

---

# 96. Frontend Requirements

Backtest Detail 至少展示：

```text
Run status
StrategyVersion
DatasetRevision
date range
initial capital
execution model
fees/slippage
result fingerprint
Net PnL
Return
Max Drawdown
Trade Count
Win/Loss/Breakeven
Profit Factor
Holding Time
Capital Utilization
No-Capital Duration
Ending Equity
Fees
Open Positions
Equity Curve
Drawdown Curve
```

---

# 97. Metric Null Display

前端对：

```text
undefined metric
```

显示：

```text
N/A
```

不要显示：

```text
0
```

---

# 98. Equity Curve Persistence

V1 推荐持久化：

```text
backtest_equity_point
```

原因：

```text
drawdown
chart
audit
future metrics
```

---

# 99. backtest_equity_point

建议：

```text
backtest_run_id UUID NOT NULL
event_sequence BIGINT NOT NULL
as_of TIMESTAMPTZ NOT NULL
available_capital NUMERIC NOT NULL
frozen_capital NUMERIC NOT NULL
position_capital NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
unrealized_pnl NUMERIC NOT NULL
equity NUMERIC NOT NULL
capital_utilization NUMERIC NOT NULL
no_capital BOOLEAN NOT NULL
PRIMARY KEY(backtest_run_id, event_sequence)
```

---

# 100. Initial Point

可用：

```text
event_sequence = 0
```

表示 evaluation 开始前 Starting Equity。

---

# 101. Drawdown Curve

不必单独持久化。

可从 Equity Curve 派生：

```text
runningPeak
drawdownAmount
drawdownRate
```

---

# 102. Metric Snapshot Persistence

建议：

```text
backtest_metric
```

字段：

```text
id UUID PK
backtest_run_id UUID NOT NULL
result_fingerprint VARCHAR NOT NULL
metric_definition_version VARCHAR NOT NULL
starting_equity NUMERIC NOT NULL
ending_equity NUMERIC NOT NULL
net_pnl NUMERIC NOT NULL
return_rate NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
unrealized_pnl NUMERIC NOT NULL
gross_profit NUMERIC NOT NULL
gross_loss NUMERIC NOT NULL
trade_count BIGINT NOT NULL
winning_trade_count BIGINT NOT NULL
losing_trade_count BIGINT NOT NULL
breakeven_trade_count BIGINT NOT NULL
win_rate NUMERIC NULL
loss_rate NUMERIC NULL
average_profit NUMERIC NULL
average_loss NUMERIC NULL
profit_factor NUMERIC NULL
profit_factor_status VARCHAR NOT NULL
average_holding_seconds NUMERIC NULL
maximum_holding_seconds BIGINT NULL
max_drawdown_amount NUMERIC NOT NULL
max_drawdown_rate NUMERIC NOT NULL
maximum_capital_utilization NUMERIC NOT NULL
longest_no_capital_seconds BIGINT NOT NULL
longest_no_capital_bars BIGINT NOT NULL
fee_total NUMERIC NOT NULL
open_position_count BIGINT NOT NULL
metrics_json JSONB NOT NULL
metric_hash VARCHAR NOT NULL
calculated_at TIMESTAMPTZ NOT NULL
```

---

# 103. Snapshot Uniqueness

建议：

```text
UNIQUE(backtest_run_id, metric_definition_version)
```

正式 snapshot 不覆盖。

若算法语义改变：

```text
new metricDefinitionVersion
```

---

# 104. Evaluator Persistence

建议：

```text
evaluator_definition
backtest_evaluation_result
```

---

# 105. evaluator_definition

建议：

```text
id UUID PK
name VARCHAR NOT NULL
version VARCHAR NOT NULL
definition_json JSONB NOT NULL
definition_hash VARCHAR NOT NULL
created_at TIMESTAMPTZ NOT NULL
UNIQUE(name, version)
```

---

# 106. backtest_evaluation_result

建议：

```text
id UUID PK
backtest_run_id UUID NOT NULL
metric_snapshot_id UUID NOT NULL
evaluator_definition_id UUID NOT NULL
status VARCHAR NOT NULL
constraint_results_json JSONB NOT NULL
objective_values_json JSONB NOT NULL
evaluation_hash VARCHAR NOT NULL
evaluated_at TIMESTAMPTZ NOT NULL
```

---

# 107. Evaluation Immutability

同一：

```text
metric snapshot + evaluator definition
```

重复 evaluate：

```text
same business result
same evaluationHash
```

---

# 108. No Automatic Promotion

`PASS` 只表示：

```text
满足该 EvaluatorDefinition
```

绝不意味着：

```text
become CHAMPION
go LIVE
```

Promotion 是后续独立 Gate。

---

# 109. No AI Override

AI 可以未来解释：

```text
why metrics changed
```

但不能篡改：

```text
metric values
constraint results
```

---

# 110. Metric Calculation Timing

推荐：

```text
BacktestRun COMPLETED
→ calculate metric snapshot
→ optional evaluate
```

而不是在每根 Kline 重算所有统计。

---

# 111. Incremental Equity Capture

只有 EquityPoint 是运行中逐事件记录。

最终 Metrics：

```text
post-run deterministic aggregation
```

---

# 112. Metric Calculation Failure

若 audit facts 不一致：

```text
metric calculation fails
```

但不要把已经 COMPLETED 的 BacktestRun 改成 FAILED。

应有独立：

```text
metric calculation status/error
```

---

# 113. Metric Calculation Status

如果需要异步/持久化任务，建议：

```text
PENDING
CALCULATING
COMPLETED
FAILED
```

但 V1 可同步计算。

---

# 114. Run Completion vs Metric Completion

必须区分：

```text
Backtest execution succeeded
```

与：

```text
Metric post-processing succeeded
```

---

# 115. Metric Error

例如：

```text
PNL_RECONCILIATION_FAILED
EQUITY_CURVE_MISSING
FEE_VALUATION_INCOMPLETE
TRADE_FACT_INCONSISTENT
```

---

# 116. Rebuildability

删除可派生 Metric Snapshot 后：

```text
should be rebuildable
```

前提 audit facts 仍存在。

但正式研究引用过的 Snapshot 不建议物理删除。

---

# 117. API

建议：

```text
CalculateBacktestMetricsCommand
GetBacktestMetricsQuery
GetBacktestEquityCurveQuery
GetBacktestDrawdownCurveQuery
CreateEvaluatorDefinitionCommand
EvaluateBacktestCommand
GetBacktestEvaluationQuery
CompareBacktestMetricsQuery
GetBacktestReportQuery
```

---

# 118. Query Pagination

Equity Curve 较长时：

```text
page/range/downsample
```

API 不应强制一次返回无限点。

V1 15m 数据可先简单分页。

---

# 119. Chart Downsampling

Frontend 展示可 downsample。

但：

```text
Max Drawdown calculation
```

必须使用完整 Equity Curve，不能使用 downsample 后数据。

---

# 120. Observability

建议：

```text
qsp.backtest.metrics.calculated
qsp.backtest.metrics.failed
qsp.backtest.evaluation.completed
qsp.backtest.evaluation.failed
qsp.backtest.metric.duration
```

---

# 121. No High-Cardinality Tags

不要用：

```text
runId
metricSnapshotId
```

做普通 metric tag。

---

# 122. Structured Logs

记录：

```text
backtestRunId
resultFingerprint
metricDefinitionVersion
metricHash
evaluatorDefinitionId
evaluationHash
evaluationStatus
```

---

# 123. Error Codes

建议：

```text
BACKTEST_METRIC_RUN_NOT_COMPLETED
BACKTEST_METRIC_INPUT_INCOMPLETE
BACKTEST_METRIC_PNL_RECONCILIATION_FAILED
BACKTEST_METRIC_EQUITY_CURVE_MISSING
BACKTEST_METRIC_FEE_VALUATION_INCOMPLETE
BACKTEST_METRIC_TRADE_FACT_INCONSISTENT
BACKTEST_METRIC_DEFINITION_UNSUPPORTED
BACKTEST_EVALUATOR_INVALID
BACKTEST_EVALUATOR_METRIC_UNDEFINED
BACKTEST_COMPARISON_INCOMPATIBLE
```

---

# 124. Unit Test — Net PnL

```text
Starting = 20,000
Ending = 20,500
```

断言：

```text
NetPnL = 500
Return = 0.025
```

---

# 125. Open Position PnL Test

Realized：

```text
300
```

Unrealized：

```text
200
```

断言：

```text
NetPnL = 500
```

---

# 126. Reconciliation Failure Test

若：

```text
Ending - Starting != Realized + Unrealized
```

超出明确 rounding tolerance：

```text
metric calculation fails
```

---

# 127. Trade Count Test

一个 Position：

```text
3 entry fills
2 exit fills
```

最终 CLOSED。

断言：

```text
TradeCount = 1
```

---

# 128. Open Position Trade Count Test

Run end Position OPEN：

```text
not counted in TradeCount
```

---

# 129. Win/Loss/Breakeven Test

Trade PnL：

```text
+100
-50
0
+25
```

断言：

```text
TradeCount = 4
Winning = 2
Losing = 1
Breakeven = 1
WinRate = 0.5
LossRate = 0.25
```

---

# 130. Zero Trade Test

无 closed trade：

```text
TradeCount = 0
WinRate = null
ProfitFactor = null
AverageHoldingTime = null
```

---

# 131. Profit Factor Test

```text
GrossProfit = 300
GrossLoss = 100
```

断言：

```text
ProfitFactor = 3
```

---

# 132. No-Loss Profit Factor Test

```text
GrossProfit > 0
GrossLoss = 0
```

断言：

```text
profitFactor = null
status = POSITIVE_WITH_NO_LOSS
```

---

# 133. Holding Time Test

使用：

```text
closedAt - openedAt
```

不是 Processing Time。

---

# 134. Drawdown Test

Equity：

```text
100
120
90
110
80
130
```

最大 Peak-to-Trough：

```text
120 → 80
```

断言：

```text
MaxDrawdownAmount = 40
MaxDrawdownRate = 40 / 120
```

---

# 135. Unrealized Drawdown Test

Position 未平仓但价格下跌。

Equity Curve 必须体现 Drawdown。

不能等 Trade close 才出现。

---

# 136. Capital Utilization Test

使用 Portfolio Domain 输出的：

```text
capitalUtilization
```

取最大值。

---

# 137. No-Capital Test

availableCapital 虽大于 0，但小于 configured minimum entry requirement。

断言：

```text
noCapital = true
```

---

# 138. Longest No-Capital Test

构造两个连续区间。

返回：

```text
longest duration
longest bars
```

---

# 139. Fee Total Test

所有 Entry/Exit Fill feeQuoteValue：

```text
sum exactly once
```

---

# 140. Metric Determinism Test

同：

```text
resultFingerprint
metricDefinitionVersion
```

重复计算：

```text
same values
same metricHash
```

---

# 141. Metric Version Test

改变 metric algorithm semantics：

```text
new metricDefinitionVersion
```

不得覆盖旧 Snapshot。

---

# 142. Evaluator PASS Test

所有 hard constraints 满足：

```text
PASS
```

---

# 143. Evaluator FAIL Test

至少一个 constraint 明确失败：

```text
FAIL
```

---

# 144. Evaluator INDETERMINATE Test

Constraint 依赖：

```text
ProfitFactor
```

但它 null。

结果：

```text
INDETERMINATE
```

---

# 145. Evaluator Determinism Test

相同：

```text
MetricSnapshot
EvaluatorDefinition
```

得到相同：

```text
EvaluationResult
evaluationHash
```

---

# 146. Comparison Compatibility Test

两个 Run DatasetRevision 不同：

```text
comparison not strictly compatible
```

不能默默当严格 A/B。

---

# 147. Downsampling Test

UI downsample 后点数减少。

Metric：

```text
MaxDrawdown
```

仍来自完整曲线且不变化。

---

# 148. Persistence Integration Tests

PostgreSQL Testcontainers：

```text
equity points
metric snapshot
typed NUMERIC
null metrics
uniqueness
evaluator definition
evaluation result
immutability
```

---

# 149. Architecture Test

必须保证：

```text
backtest metric/evaluator
```

不访问：

```text
portfolio.internal
trading.internal
strategy.internal
```

只使用 Public API / persisted research projections。

---

# 150. Implementation Tasks

## Task 1 — Implement EquityPoint Capture

06C 每个 evaluation event 完成后记录完整 EquityPoint。

## Task 2 — Implement BacktestMetricDefinition

固定：

```text
BACKTEST_METRICS_V1
```

及 metric semantics。

## Task 3 — Implement BacktestMetricCalculator

确定性计算 required V1 metrics。

## Task 4 — Implement Drawdown Calculator

基于完整 Equity Curve。

## Task 5 — Implement Trade Statistics

基于 completed Position/Trade facts。

## Task 6 — Implement Capital Metrics

Maximum utilization + Longest No-Capital。

## Task 7 — Implement Metric Snapshot Persistence

typed columns + extensible JSON + metricHash。

## Task 8 — Implement EvaluatorDefinition

typed MetricKey + simple comparison operators。

## Task 9 — Implement BacktestEvaluator

PASS/FAIL/INDETERMINATE。

## Task 10 — Implement Comparison Compatibility

防止非同条件 Run 被误作严格 A/B。

## Task 11 — Implement Report Queries

Metrics/curve/trades/open positions/audit metadata。

## Task 12 — Add Tests

覆盖：

```text
PnL
open positions
trade counts
drawdown
capital
no-capital
fees
null semantics
determinism
evaluator
compatibility
persistence
architecture
```

---

# 151. Acceptance Criteria

完成本规格后必须满足：

1. 只有 COMPLETED Run 可生成正式 Metric Snapshot。
2. FAILED Run 不生成正式 Metrics。
3. CANCELLED Run 不生成正式 Metrics。
4. MetricSnapshot immutable。
5. MetricDefinitionVersion 被记录。
6. MetricHash 被记录。
7. 同 Run 可保留不同 Metric Definition Version 的 Snapshot。
8. 金融指标使用 BigDecimal。
9. 金额指标有明确 base currency。
10. 一个 completed Position 计一个 Trade。
11. Fill 数量不等于 Trade Count。
12. Open Position 不计 completed Trade。
13. NetPnL = EndingEquity - StartingEquity。
14. Return = NetPnL / StartingEquity。
15. StartingEquity 来自 Run initial portfolio。
16. EndingEquity 使用 06C 权威 finalization。
17. RealizedPnL 与 Portfolio accounting 对齐。
18. UnrealizedPnL 包含 end-of-run open Positions。
19. NetPnL 与 Realized + Unrealized 做 reconciliation。
20. Reconciliation 失败不静默修正。
21. GrossProfit 定义明确。
22. GrossLoss 保存正绝对值。
23. Winning/Losing/Breakeven 定义明确。
24. WinRate denominator 包含全部 completed trades。
25. LossRate denominator 包含全部 completed trades。
26. Zero Trade 时 undefined ratios 为 null。
27. AverageProfit 无 winning trade 时 null。
28. AverageLoss 无 losing trade 时 null。
29. ProfitFactor 无 GrossLoss 时不用 Infinity。
30. ProfitFactorStatus 明确。
31. HoldingTime 使用 Event Time。
32. Open Position 不进入 completed holding stats。
33. FeeTotal 包含所有 Entry/Exit fees。
34. 未估值 fee 阻止正式 Metric 计算。
35. Equity Curve 每 evaluation Kline 记录。
36. EquityPoint 在该 event 全部 settlement 后记录。
37. Equity Curve 包含 Starting Equity point。
38. Open Position unrealized movement 进入 Equity Curve。
39. Max Drawdown 基于完整 Equity Curve。
40. Max Drawdown 保存 amount 与 rate。
41. Max Drawdown 保存 peak/trough time。
42. UI downsampling 不影响 Metric calculation。
43. CapitalUtilization 沿用 Portfolio Domain 定义。
44. Metrics 不另创 utilization 公式。
45. MaximumCapitalUtilization 从完整 run points 聚合。
46. NO_CAPITAL 不等价于 available=0。
47. NO_CAPITAL 使用 frozen config 的 entry requirement。
48. LongestNoCapitalDuration 使用 Event Time。
49. LongestNoCapitalBars 被记录。
50. Partial Exit 最终仍计一个 Trade。
51. Trade PnL 使用 05F 权威结果。
52. Metric Calculator deterministic。
53. Metric Calculator 不访问 Network。
54. Metric Calculator 不调用 AI。
55. calculatedAt 不进入 metricHash。
56. 重算同定义得到相同 metricHash。
57. Core metrics 有 typed fields。
58. extensible metrics 可放 JSON。
59. EvaluatorDefinition immutable。
60. EvaluatorDefinition 有 definitionHash。
61. Hard Constraints 与 Objectives 分离。
62. V1 不强制 universal magic score。
63. Evaluator 支持 GT/GTE/LT/LTE/EQ。
64. Evaluator 使用 typed MetricKey。
65. PASS 表示全部 hard constraints 满足。
66. FAIL 表示至少一个明确不满足。
67. Undefined required metric 导致 INDETERMINATE。
68. PASS 不自动升级 Strategy。
69. AI 不能覆盖 Metric/Evaluation facts。
70. EvaluationResult immutable。
71. EvaluationResult 有 evaluationHash。
72. 相同 snapshot/evaluator 得到相同 evaluationHash。
73. Comparison 检查 Dataset compatibility。
74. Comparison 检查 range compatibility。
75. Comparison 检查 initial capital compatibility。
76. Comparison 检查 execution model compatibility。
77. Comparison 检查 rules revision compatibility。
78. Comparison 检查 metric version compatibility。
79. StrategyVersion 可以不同。
80. Report 是 projection，不是 Source of Truth。
81. Frontend undefined metric 显示 N/A。
82. Equity Curve 支持分页/范围查询。
83. Run Completion 与 Metric Calculation 状态区分。
84. Metric post-processing failure 不回写 Run 为 FAILED。
85. Metrics 可从 audit facts 重建。
86. Net PnL Test 通过。
87. Open Position PnL Test 通过。
88. PnL Reconciliation Failure Test 通过。
89. Trade Count Test 通过。
90. Open Position Trade Count Test 通过。
91. Win/Loss/Breakeven Test 通过。
92. Zero Trade Test 通过。
93. Profit Factor Test 通过。
94. No-Loss Profit Factor Test 通过。
95. Holding Time Test 通过。
96. Drawdown Test 通过。
97. Unrealized Drawdown Test 通过。
98. Capital Utilization Test 通过。
99. No-Capital Test 通过。
100. Longest No-Capital Test 通过。
101. Fee Total Test 通过。
102. Metric Determinism Test 通过。
103. Metric Version Test 通过。
104. Evaluator PASS Test 通过。
105. Evaluator FAIL Test 通过。
106. Evaluator INDETERMINATE Test 通过。
107. Evaluator Determinism Test 通过。
108. Comparison Compatibility Test 通过。
109. Downsampling Test 通过。
110. PostgreSQL Testcontainers 测试通过。
111. Spring Modulith Architecture Test 通过。
112. `mvn test` / `mvn verify` 通过。

---

# 152. Codex Completion Report

完成后输出：

```text
Implemented:
- ...

Equity curve:
- ...

Metric definition:
- BACKTEST_METRICS_V1

Metrics:
- Net PnL
- Return
- Max Drawdown
- Trade Count
- Win/Loss/Breakeven
- Average Profit/Loss
- Profit Factor
- Holding Time
- Capital Utilization
- No-Capital Duration
- Ending Equity
- Fee Total
- ...

Metric hash:
- ...

EvaluatorDefinition:
- ...

BacktestEvaluator:
- ...

PASS / FAIL / INDETERMINATE:
- ...

Comparison compatibility:
- ...

Report/query model:
- ...

Persistence:
- ...

Tests:
- ...

Verification:
- mvn test / mvn verify

Changed files:
- ...

Deferred to Experiment:
- parameter space
- candidate generation
- baseline/candidate orchestration
- multi-run comparison workflow

Deferred to Walk-Forward:
- train/validation/forward aggregation

Deferred to Shadow:
- live-vs-shadow comparative evaluation

TODO:
- ...

Blockers:
- ...
```

---

# 153. Final Constraint

Backtest Metrics 必须遵循：

```text
Run Facts
→ Metric Definition
→ Deterministic Calculation
→ Immutable Metric Snapshot
```

Evaluator 必须遵循：

```text
Metric Snapshot
+ Immutable EvaluatorDefinition
→ PASS / FAIL / INDETERMINATE
```

而不能：

```text
Metrics → automatic production promotion
```

V1 权威研究链路：

```text
HistoricalDatasetRevision
→ BacktestRun
→ ResultFingerprint
→ Equity Curve
→ BacktestMetricSnapshot
→ BacktestEvaluationResult
```

其中：

```text
NetPnL = EndingEquity - StartingEquity
```

并要求与：

```text
RealizedPnL + UnrealizedPnL
```

一致。

`MaxDrawdown` 必须使用完整的逐 Evaluation Kline Equity Curve，因此未平仓 Position 的浮亏不能被隐藏。

`TradeCount` 按独立 Position 生命周期统计，而不是 Fill 数量。

`NO_CAPITAL` 表示“当前资金不足以开启配置要求的新 Position”，而不只是 `availableCapital == 0`。

任何 undefined metric：

```text
must remain undefined/null
```

不能为了方便比较伪造成 0。

只有建立这一层严格、版本化、可重算的 Metrics/Evaluator，QSP 后续 Experiment、Walk-Forward、Shadow 和 Strategy Evolution 才能基于可解释的研究事实继续发展。
