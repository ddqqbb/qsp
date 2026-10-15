# QSP-09B Shadow Metrics 与 Promotion Evidence v1.0

> **Project**: Quant Strategy Platform（QSP）\
> **Module**: `shadow` / `evolution` integration boundary\
> **Capability**: Shadow Metrics / Comparator Evaluation / Evidence
> Sufficiency / Promotion Evidence\
> **Backend**: `unx`\
> **Java Root Package**: `com.qsp`\
> **Document Version**: v1.0\
> **Document Type**: Codex Development Specification\
> **Prerequisites**: - `QSP-00-开发总基线-v1.0.md` -
> `QSP-04D-Strategy-Version与Config-Snapshot-v1.0.md` -
> `QSP-05F-PnL与Profit-Exit-v1.0.md` -
> `QSP-06D-Backtest-Metrics与Evaluator-v1.0.md` -
> `QSP-08C-Walk-Forward-OOS聚合与Robustness-Evaluation-v1.0.md` -
> `QSP-09A-Shadow领域模型与Execution-v1.0.md`

------------------------------------------------------------------------

# 1. Objective

09A 已解决：

``` text
Candidate 在真实前向市场数据下如何安全运行？
```

09B 解决：

``` text
这些 Shadow facts 能否形成足够、可比较、可审计的 Promotion Evidence？
```

正式链路：

``` text
Completed ShadowCampaign
→ validate evidence integrity
→ calculate per-run metrics
→ calculate observation coverage
→ compare Candidate vs Comparator when available
→ evaluate minimum evidence sufficiency
→ evaluate Shadow robustness rules
→ produce immutable ShadowEvaluation
→ produce immutable PromotionEvidenceSnapshot
→ hand off to later Promotion Gate
```

核心原则：

> **Metrics 是事实摘要；Evaluation 是版本化规则判断；Promotion Evidence
> 是冻结证据包；三者都不能直接把 StrategyVersion 升级为 CHAMPION。**

------------------------------------------------------------------------

# 2. Scope

本规格定义：

``` text
ShadowMetricSet
ShadowCoverageMetrics
ShadowTradeMetrics
ShadowReturnMetrics
ShadowRiskMetrics
ShadowBehaviorMetrics
ComparatorDeltaMetrics
ShadowEvidenceSufficiency
ShadowEvaluationDefinition
ShadowEvaluation
ShadowEvaluationStatus
ShadowEvaluationReason
PromotionEvidenceSnapshot
Research evidence lineage
minimum observation rules
minimum trade rules
realtime/recovery coverage rules
Candidate-vs-Comparator comparison
no-comparator semantics
open-position final valuation
metric canonicalization
evaluation hash
promotion evidence hash
persistence
public APIs
frontend projections
observability
tests
acceptance criteria
```

------------------------------------------------------------------------

# 3. Non-Goals

09B 不定义：

``` text
actual Champion promotion
automatic production activation
Live trading enablement
manual approval workflow
RBAC approval
rollback from Champion
Champion replacement transaction
private exchange account readiness
Live order execution
AI autonomous promotion
new strategy mutation
new backtest execution
Walk-Forward rerun
Shadow execution semantics
```

这些由后续 Promotion Gate / Live 规格定义。

------------------------------------------------------------------------

# 4. Fundamental Separation

必须保持：

``` text
Shadow Facts
≠ Shadow Metrics
≠ Shadow Evaluation
≠ Promotion Evidence
≠ Promotion Decision
```

含义：

``` text
Facts:
    Orders / Fills / Positions / Portfolio / Observation provenance

Metrics:
    deterministic aggregation over frozen facts

Evaluation:
    deterministic rules applied to Metrics

Promotion Evidence:
    immutable package of research + Shadow evidence

Promotion Decision:
    later human/system gate decision
```

------------------------------------------------------------------------

# 5. No Promotion Side Effect

09B 的任何 service 都禁止：

``` text
StrategyVersion.status = CHAMPION
retire current Champion
enable Live trading
submit Live order
modify production strategy config
```

------------------------------------------------------------------------

# 6. Input Eligibility

正式 Shadow metrics 只允许对：

``` text
ShadowCampaign.status = COMPLETED
```

计算最终正式结果。

FAILED Campaign 可以产生：

``` text
diagnostic metrics
```

但不得生成：

``` text
PROMOTION_ELIGIBLE evidence
```

------------------------------------------------------------------------

# 7. Immutable Input Identity

最终 evaluation 必须绑定：

``` text
shadowCampaignId
campaignDefinitionHash
campaignExecutionHash
observationSetHash
ordered runExecutionHashes
evaluationDefinitionHash
```

任何输入 hash 改变：

``` text
requires new evaluation
```

不得覆盖旧 evaluation。

------------------------------------------------------------------------

# 8. Metric Calculation Principle

相同：

``` text
immutable Shadow facts
+ metric schema version
```

必须得到相同：

``` text
ShadowMetricSet
```

不得依赖：

``` text
current wall clock
current Champion
current market price
current exchange balance
current mutable config
```

------------------------------------------------------------------------

# 9. Metric Schema Version

建议：

``` text
SHADOW_METRICS_V1
```

所有 MetricSet 保存：

``` text
metricSchemaVersion
```

未来公式改变必须：

``` text
new schema version
```

不能静默重算旧 evidence。

------------------------------------------------------------------------

# 10. Per-Run Metric Set

建议：

``` text
ShadowMetricSet
├── shadowMetricSetId
├── shadowCampaignId
├── shadowRunId
├── memberRole
├── strategyVersionId
├── metricSchemaVersion
├── effectiveStartAt
├── effectiveEndAt
├── durationSeconds
├── coverage
├── returns
├── risk
├── trades
├── behavior
├── finalState
├── sourceRunExecutionHash
├── metricHash
├── calculatedAt
└── immutable
```

------------------------------------------------------------------------

# 11. Coverage Metrics

建议：

``` text
ShadowCoverageMetrics
├── acceptedObservationCount
├── realtimeObservationCount
├── recoveryObservationCount
├── delayedObservationCount
├── realtimeCoverageRate
├── recoveryCoverageRate
├── delayedObservationRate
├── firstObservationAt
├── lastObservationAt
└── observationDurationSeconds
```

------------------------------------------------------------------------

# 12. Realtime Coverage Rate

定义：

``` text
realtimeCoverageRate
=
realtimeObservationCount / acceptedObservationCount
```

当：

``` text
acceptedObservationCount = 0
```

结果：

``` text
undefined
```

不是 0。

------------------------------------------------------------------------

# 13. Recovery Coverage Rate

定义：

``` text
recoveryCoverageRate
=
recoveryObservationCount / acceptedObservationCount
```

------------------------------------------------------------------------

# 14. Delayed Observation Rate

`DELAYED` 是 quality，可与 source 交叉。

定义：

``` text
delayedObservationRate
=
delayedObservationCount / acceptedObservationCount
```

------------------------------------------------------------------------

# 15. Coverage Conservation

必须：

``` text
acceptedObservationCount
=
realtimeObservationCount
+ recoveryObservationCount
```

否则：

``` text
SHADOW_METRIC_SOURCE_COUNT_INCONSISTENT
```

------------------------------------------------------------------------

# 16. Coverage Is Evidence Quality

`recoveryObservationCount > 0` 不代表 Candidate 表现差。

它代表：

``` text
observation quality / infrastructure quality
```

因此 Coverage 不进入策略收益公式。

------------------------------------------------------------------------

# 17. Return Metrics

建议：

``` text
ShadowReturnMetrics
├── initialCapital
├── endingCostBasisCapital
├── endingEquity
├── realizedPnL
├── unrealizedPnL
├── totalPnL
├── totalReturnRate
├── realizedReturnRate
└── unrealizedReturnRate
```

------------------------------------------------------------------------

# 18. Total Return

定义：

``` text
totalPnL
=
realizedPnL + unrealizedPnL

totalReturnRate
=
totalPnL / initialCapital
```

要求：

``` text
initialCapital > 0
```

------------------------------------------------------------------------

# 19. Final Equity

使用 05F：

``` text
CostBasisCapital
=
availableCapital + frozenCapital + positionCapital

Equity
=
CostBasisCapital + unrealizedPnL
```

Shadow 正常完成后通常：

``` text
frozenCapital = 0
```

若不为 0，必须解释为 unresolved execution state；正式 completed campaign
不应存在。

------------------------------------------------------------------------

# 20. Open Position Valuation

Campaign 结束不强制平仓。

因此 open Position 的 final unrealized PnL 使用：

``` text
last accepted closed Kline close
```

作为正式 valuation price。

不得使用：

``` text
post-campaign ticker
today's price
future Kline
```

------------------------------------------------------------------------

# 21. Final Valuation Identity

MetricSet 必须保存：

``` text
finalMarketReferenceHash
```

并与 09A RunExecutionSnapshot 一致。

------------------------------------------------------------------------

# 22. Realized Return Rate

定义：

``` text
realizedReturnRate
=
realizedPnL / initialCapital
```

------------------------------------------------------------------------

# 23. Unrealized Return Rate

定义：

``` text
unrealizedReturnRate
=
unrealizedPnL / initialCapital
```

------------------------------------------------------------------------

# 24. Equity Curve

Shadow Metrics 需要 deterministic equity series：

``` text
ShadowEquityPoint
├── campaignSequence
├── eventTime
├── equity
├── realizedPnL
├── unrealizedPnL
├── availableCapital
├── frozenCapital
├── positionCapital
├── activePositionCount
└── pointHash
```

------------------------------------------------------------------------

# 25. Equity Point Timing

每个 accepted campaign observation：

``` text
after all decisions/executions/portfolio updates for that Run
```

记录一个 equity point。

------------------------------------------------------------------------

# 26. No Intrabar Equity Reconstruction

V1 不从：

``` text
high/low
```

推测 intrabar equity path。

正式 equity curve 只有：

``` text
accepted closed-Kline event points
```

------------------------------------------------------------------------

# 27. Risk Metrics

建议：

``` text
ShadowRiskMetrics
├── maxDrawdownRate
├── maxDrawdownAmount
├── peakEquity
├── troughEquity
├── peakEventTime
├── troughEventTime
├── maxCapitalUtilization
├── averageCapitalUtilization
├── maxActivePositionCount
└── longestUnderwaterDurationSeconds
```

------------------------------------------------------------------------

# 28. Drawdown

对 equity curve：

``` text
runningPeak_t
=
max(equity_0 ... equity_t)

drawdownAmount_t
=
equity_t - runningPeak_t

drawdownRate_t
=
drawdownAmount_t / runningPeak_t
```

`drawdownRate <= 0`。

正式：

``` text
maxDrawdownRate
=
minimum(drawdownRate_t)
```

即最负值。

------------------------------------------------------------------------

# 29. Drawdown Amount

``` text
maxDrawdownAmount
=
minimum(drawdownAmount_t)
```

保存负值。

不要一处保存正数、一处保存负数。

------------------------------------------------------------------------

# 30. Underwater Duration

从 equity 首次低于当前 running peak 开始，到重新达到/超过该 peak 结束。

若 Campaign 结束仍 underwater：

``` text
duration ends at effectiveEndAt
```

------------------------------------------------------------------------

# 31. Capital Utilization

使用正式 05F 定义：

``` text
capitalUtilization
=
(frozenCapital + positionCapital)
/
(availableCapital + frozenCapital + positionCapital)
```

不是 equity denominator。

------------------------------------------------------------------------

# 32. Trade Metrics

建议：

``` text
ShadowTradeMetrics
├── openedPositionCount
├── closedPositionCount
├── winningClosedPositionCount
├── losingClosedPositionCount
├── breakEvenClosedPositionCount
├── winRate
├── grossProfit
├── grossLoss
├── profitFactor
├── averageClosedPositionNetProfit
├── averageWinningPositionNetProfit
├── averageLosingPositionNetProfit
├── averageHoldingDurationSeconds
├── medianHoldingDurationSeconds
├── maxHoldingDurationSeconds
├── buyIntentCount
├── sellIntentCount
├── rejectedBuyIntentCount
├── rejectedSellIntentCount
└── noCapitalRejectionCount
```

------------------------------------------------------------------------

# 33. Closed Position Basis

V1 trade outcome statistics以：

``` text
logical Position
```

为单位，不以 Fill 为单位。

原因：

``` text
one Position may contain multiple fills in general domain
```

------------------------------------------------------------------------

# 34. Winning Position

Closed Position：

``` text
cumulativeRealizedNetProfit > 0
```

------------------------------------------------------------------------

# 35. Losing Position

``` text
cumulativeRealizedNetProfit < 0
```

------------------------------------------------------------------------

# 36. Break-Even Position

``` text
cumulativeRealizedNetProfit = 0
```

BigDecimal compareTo，而不是 scale-sensitive equals。

------------------------------------------------------------------------

# 37. Win Rate

定义：

``` text
winRate
=
winningClosedPositionCount
/
closedPositionCount
```

如果：

``` text
closedPositionCount = 0
```

则：

``` text
undefined
```

不是 0%。

------------------------------------------------------------------------

# 38. Gross Profit

``` text
grossProfit
=
Σ positive closed Position realized net profit
```

------------------------------------------------------------------------

# 39. Gross Loss

正式保存：

``` text
grossLoss
=
Σ absolute value of negative closed Position realized net profit
```

因此：

``` text
grossLoss >= 0
```

------------------------------------------------------------------------

# 40. Profit Factor

``` text
profitFactor
=
grossProfit / grossLoss
```

特殊语义：

``` text
grossLoss > 0
→ finite ratio

grossLoss = 0 and grossProfit > 0
→ POSITIVE_INFINITY semantic

grossLoss = 0 and grossProfit = 0
→ UNDEFINED
```

------------------------------------------------------------------------

# 41. Ratio Value Type

不得把：

``` text
Infinity
NaN
```

塞进 PostgreSQL NUMERIC。

建议：

``` text
MetricRatio
├── state
└── value nullable
```

状态：

``` text
FINITE
POSITIVE_INFINITY
UNDEFINED
```

------------------------------------------------------------------------

# 42. Holding Duration

Closed Position：

``` text
closedAt - openedAt
```

Open Position 不进入：

``` text
averageClosedPositionHoldingDuration
```

但进入 Behavior 的 open-position age。

------------------------------------------------------------------------

# 43. Behavior Metrics

建议：

``` text
ShadowBehaviorMetrics
├── buyDecisionCount
├── sellDecisionCount
├── holdDecisionCount
├── skipDecisionCount
├── noActionDecisionCount
├── buyTriggerCount
├── sellCandidateCount
├── noCapitalCount
├── profitNotEligibleCount
├── positionLimitReachedCount
├── deepHoldEntryCount
├── trailingExitCount
├── fixedProfitExitCount
├── signalAndProfitExitCount
├── finalOpenPositionCount
├── finalDeepHoldPositionCount
├── oldestOpenPositionAgeSeconds nullable
└── capitalExhaustedObservationCount
```

------------------------------------------------------------------------

# 44. Behavior Is Not Score

例如：

``` text
deepHoldEntryCount
```

只是事实。

09B 不自动解释：

``` text
deep hold = bad
```

是否构成 promotion rule 必须在版本化 EvaluationDefinition 中显式定义。

------------------------------------------------------------------------

# 45. Decision Counts

来源是 immutable：

``` text
StrategyDecision
```

不是解析日志。

------------------------------------------------------------------------

# 46. Eligibility Rejection Counts

来源是结构化：

``` text
TradeEligibilityResult.reasonCodes
```

不得通过字符串搜索日志统计。

------------------------------------------------------------------------

# 47. Final State Metrics

建议：

``` text
ShadowFinalStateMetrics
├── finalAvailableCapital
├── finalFrozenCapital
├── finalPositionCapital
├── finalRealizedPnL
├── finalUnrealizedPnL
├── finalEquity
├── finalActivePositionCount
├── finalOpenPositionCount
├── finalDeepHoldPositionCount
├── finalPendingEntryCount
├── finalPendingExitCount
└── finalStateComplete
```

------------------------------------------------------------------------

# 48. Completed Campaign Cannot Have Pending Execution State

正式 COMPLETED Run 必须：

``` text
finalPendingEntryCount = 0
finalPendingExitCount = 0
finalFrozenCapital = 0
```

否则：

``` text
SHADOW_FINAL_STATE_INCOMPLETE
```

Evaluation：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 49. Open Positions Are Valid

以下不使 final state incomplete：

``` text
OPEN
DEEP_HOLD
```

因为 09A 明确：

``` text
no forced liquidation
```

------------------------------------------------------------------------

# 50. Comparator Delta Metrics

当存在 Comparator：

``` text
Candidate metrics
- Comparator metrics
```

形成：

``` text
ShadowComparatorDeltaMetrics
```

------------------------------------------------------------------------

# 51. Comparator Identity

必须绑定：

``` text
comparatorShadowRunId
comparatorStrategyVersionId
comparatorRunExecutionHash
comparatorMetricHash
```

不能在 evaluation 时重新查询"当前 Champion"。

------------------------------------------------------------------------

# 52. Comparator Return Delta

``` text
totalReturnDelta
=
candidate.totalReturnRate
- comparator.totalReturnRate
```

------------------------------------------------------------------------

# 53. Comparator PnL Delta

``` text
totalPnLDelta
=
candidate.totalPnL
- comparator.totalPnL
```

------------------------------------------------------------------------

# 54. Comparator Drawdown Delta

由于 maxDrawdownRate 是负值：

``` text
maxDrawdownRateDelta
=
candidate.maxDrawdownRate
- comparator.maxDrawdownRate
```

例如：

``` text
Candidate = -0.05
Comparator = -0.10
Delta = +0.05
```

表示 Candidate drawdown 较浅。

字段名必须保留语义，不简单叫 `riskImprovement`。

------------------------------------------------------------------------

# 55. Comparator Win Rate Delta

只有双方：

``` text
winRate defined
```

才计算：

``` text
candidate.winRate - comparator.winRate
```

否则：

``` text
UNDEFINED
```

------------------------------------------------------------------------

# 56. Comparator Profit Factor Delta

只对：

``` text
FINITE vs FINITE
```

计算数值 delta。

涉及：

``` text
POSITIVE_INFINITY
UNDEFINED
```

必须保留 typed comparison state。

------------------------------------------------------------------------

# 57. Comparator Coverage

Candidate 与 Comparator 同 Campaign，理论上：

``` text
acceptedObservationCount equal
realtime/recovery provenance equal
```

如果不一致：

``` text
SHADOW_COMPARATOR_OBSERVATION_MISMATCH
```

Evaluation：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 58. No Comparator Semantics

没有 Comparator 时：

``` text
ComparatorDeltaMetrics = NOT_APPLICABLE
```

不是：

``` text
0
```

也不是：

``` text
PASS
```

------------------------------------------------------------------------

# 59. Baseline Is Not Invented

09B 不自动把：

``` text
cash
BTC buy-and-hold
current Champion
last Champion
```

当 Comparator。

需要 Comparator 时必须在 09A Campaign 创建前显式冻结。

------------------------------------------------------------------------

# 60. Evidence Sufficiency

在评价策略表现前，先判断：

``` text
Shadow evidence 是否足够？
```

建议：

``` text
ShadowEvidenceSufficiency
├── status
├── checks
├── primaryReason
├── reasonCodes
└── sufficiencyHash
```

------------------------------------------------------------------------

# 61. Sufficiency Status

``` text
SUFFICIENT
INSUFFICIENT
INDETERMINATE
```

------------------------------------------------------------------------

# 62. Why Separate Sufficiency

一个 Candidate：

``` text
+5% return
```

但只观察：

``` text
2 bars
1 trade
```

不能因为收益为正就形成可靠 promotion evidence。

------------------------------------------------------------------------

# 63. Evaluation Definition

建议：

``` text
ShadowEvaluationDefinition
├── evaluationDefinitionId
├── version
├── metricSchemaVersion
├── minimumAcceptedObservations
├── minimumObservationDuration
├── minimumClosedPositions
├── minimumRealtimeCoverageRate
├── maximumRecoveryCoverageRate
├── maximumDelayedObservationRate nullable
├── requireComparator
├── minimumTotalReturnRate nullable
├── maximumDrawdownMagnitude nullable
├── minimumProfitFactor nullable
├── maximumNoCapitalRate nullable
├── comparatorRules
├── undefinedMetricPolicy
├── schemaVersion
├── definitionHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 64. Thresholds Are Not Hardcoded

09B 不规定业务上一定：

``` text
30 days
100 trades
90% realtime
10% return
```

这些属于：

``` text
ShadowEvaluationDefinition
```

可版本化研究政策。

------------------------------------------------------------------------

# 65. Minimum Accepted Observations

检查：

``` text
acceptedObservationCount
>= minimumAcceptedObservations
```

------------------------------------------------------------------------

# 66. Minimum Duration

检查：

``` text
effectiveEndAt - effectiveStartAt
>= minimumObservationDuration
```

Duration 使用 event-time boundary。

------------------------------------------------------------------------

# 67. Minimum Closed Positions

检查：

``` text
closedPositionCount
>= minimumClosedPositions
```

注意：

``` text
openedPositionCount
```

不能替代。

------------------------------------------------------------------------

# 68. Realtime Coverage Requirement

检查：

``` text
realtimeCoverageRate
>= minimumRealtimeCoverageRate
```

------------------------------------------------------------------------

# 69. Recovery Coverage Limit

检查：

``` text
recoveryCoverageRate
<= maximumRecoveryCoverageRate
```

------------------------------------------------------------------------

# 70. Delayed Observation Limit

如果配置：

``` text
delayedObservationRate
<= maximumDelayedObservationRate
```

------------------------------------------------------------------------

# 71. Require Comparator

如果：

``` text
requireComparator = true
```

但 Campaign 无 Comparator：

``` text
INSUFFICIENT
Reason = SHADOW_COMPARATOR_REQUIRED
```

------------------------------------------------------------------------

# 72. Undefined Metric Policy

建议：

``` text
INDETERMINATE
FAIL
IGNORE_IF_NOT_REQUIRED
```

但每个 rule 必须显式指定。

禁止全局偷偷把：

``` text
undefined → 0
```

------------------------------------------------------------------------

# 73. Example: Win Rate Undefined

如果 0 closed positions：

``` text
winRate = UNDEFINED
```

若 EvaluationDefinition 不要求 win rate：

``` text
can ignore
```

若要求：

``` text
apply configured undefinedMetricPolicy
```

------------------------------------------------------------------------

# 74. Example: Profit Factor Infinity

如果：

``` text
grossProfit > 0
grossLoss = 0
```

profitFactor：

``` text
POSITIVE_INFINITY
```

如果 rule 是：

``` text
profitFactor >= 1.2
```

则 mathematically 可满足。

但 typed state 必须保留，不能写成任意大常数。

------------------------------------------------------------------------

# 75. Maximum Drawdown Rule

EvaluationDefinition 使用：

``` text
maximumDrawdownMagnitude >= 0
```

检查：

``` text
abs(maxDrawdownRate)
<= maximumDrawdownMagnitude
```

避免配置方必须理解负号方向。

------------------------------------------------------------------------

# 76. Minimum Return Rule

若配置：

``` text
minimumTotalReturnRate
```

检查：

``` text
totalReturnRate >= threshold
```

------------------------------------------------------------------------

# 77. Minimum Profit Factor

若配置：

``` text
minimumProfitFactor
```

应用 typed ratio semantics。

------------------------------------------------------------------------

# 78. No-Capital Rate

定义：

``` text
noCapitalRate
=
capitalExhaustedObservationCount
/
acceptedObservationCount
```

这是策略资金占用行为指标。

------------------------------------------------------------------------

# 79. No-Capital Rule

如果配置：

``` text
maximumNoCapitalRate
```

检查：

``` text
noCapitalRate <= threshold
```

------------------------------------------------------------------------

# 80. Comparator Rules

建议：

``` text
ShadowComparatorRuleSet
├── minimumReturnDelta nullable
├── maximumDrawdownMagnitudeDelta nullable
├── minimumProfitFactorRelation nullable
├── minimumWinRateDelta nullable
└── ruleHash
```

------------------------------------------------------------------------

# 81. Return Delta Rule

例如定义：

``` text
candidate.totalReturnRate
- comparator.totalReturnRate
>= minimumReturnDelta
```

具体 threshold 来自 config。

------------------------------------------------------------------------

# 82. Drawdown Comparator Rule

推荐直接比较 magnitude：

``` text
candidateDrawdownMagnitude
=
abs(candidate.maxDrawdownRate)

comparatorDrawdownMagnitude
=
abs(comparator.maxDrawdownRate)

drawdownMagnitudeDelta
=
candidateMagnitude - comparatorMagnitude
```

若 rule 要 Candidate 不比 Comparator 多回撤超过 X：

``` text
drawdownMagnitudeDelta <= X
```

------------------------------------------------------------------------

# 83. Comparator Does Not Create Winner Ranking

09B 对每个 Candidate 独立计算：

``` text
Candidate vs frozen Comparator
```

不把多个 Candidates 排成：

``` text
#1
#2
#3
```

Promotion Gate 后续也应基于显式规则，而不是隐藏综合排名。

------------------------------------------------------------------------

# 84. Candidate-to-Candidate Metrics

可以为 research UI 展示事实并列。

V1 Promotion Evidence 不要求：

``` text
Candidate A beats Candidate B
```

------------------------------------------------------------------------

# 85. Shadow Evaluation Status

正式：

``` text
PASS
FAIL
INDETERMINATE
```

------------------------------------------------------------------------

# 86. PASS

仅表示：

``` text
this Candidate's completed Shadow evidence
satisfies this exact ShadowEvaluationDefinition
```

不表示：

``` text
promote to Champion
safe for Live
will be profitable
```

------------------------------------------------------------------------

# 87. FAIL

表示至少一个：

``` text
required deterministic evaluation rule
```

明确不满足。

------------------------------------------------------------------------

# 88. INDETERMINATE

用于：

``` text
input integrity incomplete
required metric undefined under policy
final state incomplete
comparator observation mismatch
hash mismatch
metric calculation unavailable
```

------------------------------------------------------------------------

# 89. Insufficient vs Fail

推荐：

``` text
Evidence Sufficiency = INSUFFICIENT
→ ShadowEvaluation = INDETERMINATE
```

而不是 FAIL。

原因：

``` text
not enough evidence
≠ evidence shows strategy failed rule
```

------------------------------------------------------------------------

# 90. Evaluation Check

建议：

``` text
ShadowEvaluationCheck
├── checkCode
├── category
├── status
├── actualValue
├── threshold
├── comparatorValue nullable
├── evidenceRefs
└── messageCode
```

------------------------------------------------------------------------

# 91. Check Status

``` text
PASS
FAIL
INDETERMINATE
NOT_APPLICABLE
```

------------------------------------------------------------------------

# 92. Evaluation Reason Codes

建议：

``` text
SHADOW_EVIDENCE_SUFFICIENT
SHADOW_OBSERVATION_COUNT_INSUFFICIENT
SHADOW_DURATION_INSUFFICIENT
SHADOW_CLOSED_POSITION_COUNT_INSUFFICIENT
SHADOW_REALTIME_COVERAGE_INSUFFICIENT
SHADOW_RECOVERY_COVERAGE_EXCEEDED
SHADOW_DELAYED_OBSERVATION_RATE_EXCEEDED
SHADOW_COMPARATOR_REQUIRED
SHADOW_COMPARATOR_NOT_APPLICABLE
SHADOW_COMPARATOR_OBSERVATION_MISMATCH
SHADOW_TOTAL_RETURN_BELOW_THRESHOLD
SHADOW_DRAWDOWN_EXCEEDS_THRESHOLD
SHADOW_PROFIT_FACTOR_BELOW_THRESHOLD
SHADOW_NO_CAPITAL_RATE_EXCEEDED
SHADOW_RETURN_DELTA_BELOW_THRESHOLD
SHADOW_DRAWDOWN_DELTA_EXCEEDS_THRESHOLD
SHADOW_WIN_RATE_DELTA_BELOW_THRESHOLD
SHADOW_METRIC_UNDEFINED
SHADOW_FINAL_STATE_INCOMPLETE
SHADOW_METRIC_HASH_MISMATCH
SHADOW_EXECUTION_HASH_MISMATCH
SHADOW_EVALUATION_PASS
SHADOW_EVALUATION_FAIL
SHADOW_EVALUATION_INDETERMINATE
```

------------------------------------------------------------------------

# 93. Evaluation Is Per Candidate

一个 Campaign 有：

``` text
Candidate A
Candidate B
Candidate C
Comparator X
```

产生：

``` text
Evaluation A
Evaluation B
Evaluation C
```

Comparator 本身不需要 Promotion Evaluation。

------------------------------------------------------------------------

# 94. ShadowEvaluation

建议：

``` text
ShadowEvaluation
├── shadowEvaluationId
├── shadowCampaignId
├── shadowRunId
├── strategyVersionId
├── evaluationDefinitionId
├── evaluationDefinitionHash
├── metricSetId
├── metricHash
├── comparatorMetricSetId nullable
├── comparatorMetricHash nullable
├── sufficiency
├── checks
├── status
├── primaryReasonCode
├── reasonCodes
├── evaluationHash
├── evaluatedAt
└── immutable
```

------------------------------------------------------------------------

# 95. Evaluation Hash

至少覆盖：

``` text
campaignExecutionHash
candidate runExecutionHash
candidate metricHash
comparator metricHash if applicable
evaluationDefinitionHash
sufficiencyHash
ordered checks
status
reasonCodes
```

不包含：

``` text
evaluatedAt
UUID
host
```

------------------------------------------------------------------------

# 96. Re-Evaluation

同一 Shadow facts 可以用新的：

``` text
ShadowEvaluationDefinition
```

重新评价。

产生：

``` text
new ShadowEvaluation
```

不得覆盖旧 Evaluation。

------------------------------------------------------------------------

# 97. Metric Recalculation

如果 metric schema 没变且 source execution hash 相同：

``` text
same metricHash
```

重复调用应幂等复用。

------------------------------------------------------------------------

# 98. New Metric Schema

若从：

``` text
SHADOW_METRICS_V1
→ SHADOW_METRICS_V2
```

则产生新的 MetricSet。

旧 Promotion Evidence 仍引用 V1。

------------------------------------------------------------------------

# 99. Promotion Evidence Purpose

`PromotionEvidenceSnapshot` 是后续 Promotion Gate 的只读输入。

它回答：

``` text
Candidate 到目前为止有哪些被冻结、可验证的研究与 Shadow 证据？
```

不回答：

``` text
是否批准 Champion？
```

------------------------------------------------------------------------

# 100. Promotion Evidence Sources

V1 推荐包含：

``` text
StrategyVersion identity
StrategyDefinitionHash
ConfigSnapshot identity/hash
Backtest evidence reference
Walk-Forward evidence reference
Walk-Forward robustness evaluation reference
ShadowCampaign identity/hash
ShadowRun identity/hash
ShadowMetricSet identity/hash
ShadowEvaluation identity/hash
Comparator identity/hash if applicable
runtimeCodeRevision
evidence schema version
```

------------------------------------------------------------------------

# 101. Missing Earlier Research Evidence

PromotionEvidenceSnapshot 可以表达：

``` text
BACKTEST_EVIDENCE_MISSING
WALK_FORWARD_EVIDENCE_MISSING
ROBUSTNESS_EVIDENCE_MISSING
```

是否允许进入 Promotion Gate：

``` text
由后续 Promotion Gate policy 决定
```

09B 不偷偷补造证据。

------------------------------------------------------------------------

# 102. Evidence Snapshot

建议：

``` text
PromotionEvidenceSnapshot
├── promotionEvidenceSnapshotId
├── strategyId
├── strategyVersionId
├── strategyDefinitionHash
├── configSnapshotId
├── configHash
├── runtimeCodeRevision
├── backtestEvidenceRef nullable
├── walkForwardEvidenceRef nullable
├── robustnessEvidenceRef nullable
├── shadowCampaignId
├── shadowCampaignDefinitionHash
├── shadowCampaignExecutionHash
├── shadowRunId
├── shadowRunExecutionHash
├── shadowMetricSetId
├── shadowMetricHash
├── shadowEvaluationId
├── shadowEvaluationHash
├── comparatorEvidence nullable
├── evidenceSchemaVersion
├── evidenceHash
├── createdAt
└── immutable
```

------------------------------------------------------------------------

# 103. Comparator Evidence

建议：

``` text
ComparatorEvidence
├── strategyVersionId
├── strategyDefinitionHash
├── shadowRunId
├── runExecutionHash
├── metricSetId
├── metricHash
└── role
```

------------------------------------------------------------------------

# 104. Evidence Schema Version

V1：

``` text
PROMOTION_EVIDENCE_V1
```

------------------------------------------------------------------------

# 105. Evidence Hash

canonical hash 至少覆盖所有 source identity/hash。

不包含：

``` text
createdAt
promotionEvidenceSnapshotId
```

------------------------------------------------------------------------

# 106. Evidence Is Append-Only

一旦创建：

``` text
immutable
```

新 research evidence / 新 Shadow campaign：

``` text
new PromotionEvidenceSnapshot
```

------------------------------------------------------------------------

# 107. PASS Is Not Promotion Eligibility

即使：

``` text
ShadowEvaluation.status = PASS
```

PromotionEvidenceSnapshot 也只记录：

``` text
Shadow evaluation passed under definition X
```

不能写：

``` text
approvedForChampion = true
```

------------------------------------------------------------------------

# 108. AI Restriction

AI 可以读取 Promotion Evidence 做：

``` text
review
hypothesis
explanation
future experiment proposal
```

AI 不得：

``` text
alter metric
alter evaluation status
alter evidence hash
promote Champion
```

------------------------------------------------------------------------

# 109. Metric Canonicalization

所有 metric hash 使用固定：

``` text
field order
decimal canonical form
duration unit
enum representation
null representation
ratio typed state
UTF-8
schemaVersion
```

------------------------------------------------------------------------

# 110. Decimal Canonical Form

例如：

``` text
0.100
0.10
0.1
```

经济语义相同，应 canonical 为相同值。

------------------------------------------------------------------------

# 111. Duration Unit

所有 hash 中 duration 使用：

``` text
integer seconds
```

V1 不混用毫秒/ISO duration string。

------------------------------------------------------------------------

# 112. Undefined Metric Serialization

必须显式：

``` text
{"state":"UNDEFINED","value":null}
```

不能：

``` text
null
```

模糊表示"字段缺失"。

------------------------------------------------------------------------

# 113. Infinity Serialization

必须显式：

``` text
{"state":"POSITIVE_INFINITY","value":null}
```

不能 JSON `Infinity`。

------------------------------------------------------------------------

# 114. Metric Integrity Validation

计算前至少验证：

``` text
Campaign COMPLETED
CampaignExecutionSnapshot exists
RunExecutionSnapshot exists
campaign/run hashes match
member role is CANDIDATE or COMPARATOR
observation counts match
final portfolio snapshot exists
all accepted run observation results exist
no duplicate sequence
no missing sequence
standard Order/Fill facts internally consistent
```

------------------------------------------------------------------------

# 115. Missing Sequence

如果：

``` text
acceptedObservationCount = 100
```

但只有：

``` text
99 RunObservationResults
```

则：

``` text
SHADOW_METRIC_INPUT_INCOMPLETE
```

不得计算"差不多"的正式 MetricSet。

------------------------------------------------------------------------

# 116. Final Portfolio Integrity

必须验证：

``` text
availableCapital
frozenCapital
positionCapital
realizedPnL
unrealizedPnL
equity
```

与标准 Portfolio/PnL 重建结果一致。

------------------------------------------------------------------------

# 117. Rebuild Verification

建议 Metric calculation 可以：

``` text
rebuild/check selected aggregates from immutable facts
```

而不是无条件信任 UI snapshot。

至少测试环境必须验证 conservation identities。

------------------------------------------------------------------------

# 118. PnL Conservation

无外部 cash flow 时：

``` text
CostBasisCapital
=
initialCapital + realizedPnL

Equity
=
CostBasisCapital + unrealizedPnL
```

允许仅有明确 rounding tolerance。

------------------------------------------------------------------------

# 119. Tolerance

任何 tolerance 必须：

``` text
explicit
versioned
BigDecimal
```

不得使用 floating epsilon。

------------------------------------------------------------------------

# 120. Trade Count Integrity

``` text
closedPositionCount
=
winning
+ losing
+ breakEven
```

------------------------------------------------------------------------

# 121. Position Count Integrity

``` text
finalActivePositionCount
=
OPEN
+ DEEP_HOLD
+ PENDING_ENTRY
+ PENDING_EXIT
```

正式 COMPLETED：

``` text
PENDING_ENTRY = 0
PENDING_EXIT = 0
```

------------------------------------------------------------------------

# 122. Equity Curve Integrity

每个 accepted observation：

``` text
exactly one equity point per Run
```

------------------------------------------------------------------------

# 123. Equity Curve Sequence

必须覆盖：

``` text
1..acceptedObservationCount
```

无缺失、无重复。

------------------------------------------------------------------------

# 124. Initial Equity Anchor

Drawdown calculation 推荐在 sequence 0 加：

``` text
initial equity = initialCapital
eventTime = effectiveStartAt
```

这是计算 anchor，不是 market observation。

------------------------------------------------------------------------

# 125. First Observation Drawdown

因此第一 observation equity 已低于 initialCapital 时：

``` text
drawdown measured from initial capital
```

不会丢失起始亏损。

------------------------------------------------------------------------

# 126. No Annualization V1

V1 Shadow Metrics 不强制：

``` text
Sharpe
Sortino
CAGR
annualized volatility
```

原因：

``` text
short Shadow windows
15m autocorrelation
risk-free assumptions
annualization conventions
```

容易制造虚假精度。

未来可新增 versioned metrics。

------------------------------------------------------------------------

# 127. No Statistical Significance Claim V1

09B 不把：

``` text
N trades
```

自动转换成：

``` text
95% confidence profitable
```

没有预先定义统计模型就不做显著性声明。

------------------------------------------------------------------------

# 128. No Composite Secret Score

禁止默认创建：

``` text
promotionScore = 0.4*return + ...
```

V1 使用：

``` text
explicit named rules
```

便于审计。

------------------------------------------------------------------------

# 129. No Candidate Ranking

09B 不输出：

``` text
best candidate
rank 1
winner
```

只输出每个 Candidate 相对于固定规则/Comparator 的事实和状态。

------------------------------------------------------------------------

# 130. Persistence --- shadow_metric_set

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL
shadow_run_id UUID NOT NULL
member_role VARCHAR NOT NULL
strategy_version_id UUID NOT NULL
metric_schema_version VARCHAR NOT NULL
effective_start_at TIMESTAMPTZ NOT NULL
effective_end_at TIMESTAMPTZ NOT NULL
duration_seconds BIGINT NOT NULL
coverage_json JSONB NOT NULL
returns_json JSONB NOT NULL
risk_json JSONB NOT NULL
trades_json JSONB NOT NULL
behavior_json JSONB NOT NULL
final_state_json JSONB NOT NULL
source_run_execution_hash VARCHAR NOT NULL
metric_hash VARCHAR NOT NULL
calculated_at TIMESTAMPTZ NOT NULL
UNIQUE(shadow_run_id, metric_schema_version, source_run_execution_hash)
```

------------------------------------------------------------------------

# 131. Persistence --- shadow_equity_point

建议：

``` text
shadow_run_id UUID NOT NULL
metric_schema_version VARCHAR NOT NULL
campaign_sequence BIGINT NOT NULL
event_time TIMESTAMPTZ NOT NULL
equity NUMERIC NOT NULL
realized_pnl NUMERIC NOT NULL
unrealized_pnl NUMERIC NOT NULL
available_capital NUMERIC NOT NULL
frozen_capital NUMERIC NOT NULL
position_capital NUMERIC NOT NULL
active_position_count INTEGER NOT NULL
point_hash VARCHAR NOT NULL
PRIMARY KEY(shadow_run_id, metric_schema_version, campaign_sequence)
```

------------------------------------------------------------------------

# 132. Persistence --- shadow_evaluation_definition

建议：

``` text
id UUID PRIMARY KEY
version VARCHAR NOT NULL UNIQUE
metric_schema_version VARCHAR NOT NULL
definition_json JSONB NOT NULL
definition_hash VARCHAR NOT NULL UNIQUE
created_at TIMESTAMPTZ NOT NULL
immutable BOOLEAN NOT NULL
```

------------------------------------------------------------------------

# 133. Persistence --- shadow_evaluation

建议：

``` text
id UUID PRIMARY KEY
shadow_campaign_id UUID NOT NULL
shadow_run_id UUID NOT NULL
strategy_version_id UUID NOT NULL
evaluation_definition_id UUID NOT NULL
evaluation_definition_hash VARCHAR NOT NULL
metric_set_id UUID NOT NULL
metric_hash VARCHAR NOT NULL
comparator_metric_set_id UUID NULL
comparator_metric_hash VARCHAR NULL
sufficiency_json JSONB NOT NULL
checks_json JSONB NOT NULL
status VARCHAR NOT NULL
primary_reason_code VARCHAR NOT NULL
reason_codes_json JSONB NOT NULL
evaluation_hash VARCHAR NOT NULL
evaluated_at TIMESTAMPTZ NOT NULL
UNIQUE(shadow_run_id, evaluation_definition_hash, metric_hash, comparator_metric_hash)
```

数据库实现 null comparator uniqueness 时需使用适当 expression/partial
unique index，不能依赖 PostgreSQL 普通 UNIQUE 对 NULL 的错误假设。

------------------------------------------------------------------------

# 134. Persistence --- promotion_evidence_snapshot

建议：

``` text
id UUID PRIMARY KEY
strategy_id UUID NOT NULL
strategy_version_id UUID NOT NULL
strategy_definition_hash VARCHAR NOT NULL
config_snapshot_id UUID NOT NULL
config_hash VARCHAR NOT NULL
runtime_code_revision VARCHAR NOT NULL
backtest_evidence_json JSONB NULL
walk_forward_evidence_json JSONB NULL
robustness_evidence_json JSONB NULL
shadow_campaign_id UUID NOT NULL
shadow_campaign_definition_hash VARCHAR NOT NULL
shadow_campaign_execution_hash VARCHAR NOT NULL
shadow_run_id UUID NOT NULL
shadow_run_execution_hash VARCHAR NOT NULL
shadow_metric_set_id UUID NOT NULL
shadow_metric_hash VARCHAR NOT NULL
shadow_evaluation_id UUID NOT NULL
shadow_evaluation_hash VARCHAR NOT NULL
comparator_evidence_json JSONB NULL
evidence_schema_version VARCHAR NOT NULL
evidence_hash VARCHAR NOT NULL UNIQUE
created_at TIMESTAMPTZ NOT NULL
```

------------------------------------------------------------------------

# 135. Evaluation Definition Ownership

建议：

``` text
shadow
```

拥有 ShadowEvaluationDefinition。

后续：

``` text
evolution
```

通过 Public API 读取 ShadowEvaluation / PromotionEvidence。

不要让 `evolution` 直接访问 `shadow.internal`。

------------------------------------------------------------------------

# 136. Promotion Evidence Ownership

推荐：

``` text
evolution
```

拥有通用 `PromotionEvidenceSnapshot` 聚合。

但 09B 可以先在：

``` text
shadow.api
```

定义用于构建证据的 DTO/Facade。

实现时若 `evolution` 模块已存在：

``` text
evolution.application
```

负责跨 Backtest/WalkForward/Shadow Public API 聚合。

------------------------------------------------------------------------

# 137. No Circular Dependency

推荐：

``` text
evolution → shadow.api
evolution → backtest.api
evolution → experiment/research public APIs
```

而不是：

``` text
shadow → evolution → shadow
```

------------------------------------------------------------------------

# 138. Public API --- Shadow Metrics

建议：

``` text
CalculateShadowMetricsCommand
GetShadowMetricSetQuery
GetShadowEquityCurveQuery
ListShadowMetricSetsQuery
```

------------------------------------------------------------------------

# 139. Public API --- Evaluation

建议：

``` text
CreateShadowEvaluationDefinitionCommand
EvaluateShadowRunCommand
GetShadowEvaluationQuery
ListShadowEvaluationsQuery
```

------------------------------------------------------------------------

# 140. Public API --- Promotion Evidence

建议：

``` text
BuildPromotionEvidenceCommand
GetPromotionEvidenceQuery
ListPromotionEvidenceQuery
```

------------------------------------------------------------------------

# 141. Metric Calculator

建议：

``` java
public interface ShadowMetricCalculator {

    ShadowMetricSet calculate(
        ShadowMetricCalculationContext context
    );
}
```

------------------------------------------------------------------------

# 142. Metric Calculation Context

建议：

``` text
ShadowMetricCalculationContext
├── campaignExecutionSnapshot
├── runExecutionSnapshot
├── observationResults
├── portfolioFacts
├── positionFacts
├── orderFacts
├── fillFacts
├── decisionFacts
├── eligibilityFacts
├── metricSchemaVersion
└── finalMarketReference
```

------------------------------------------------------------------------

# 143. Calculator Purity

Metric calculator 不得：

``` text
query current market
query current Champion
query exchange
call AI
modify StrategyVersion
modify Shadow facts
```

Application layer加载 frozen facts 后传入 calculator。

------------------------------------------------------------------------

# 144. Evaluator

建议：

``` java
public interface ShadowEvaluator {

    ShadowEvaluationResult evaluate(
        ShadowMetricSet candidate,
        ShadowMetricSet comparator,
        ShadowEvaluationDefinition definition
    );
}
```

Comparator 参数可 nullable/Optional。

------------------------------------------------------------------------

# 145. Evaluator Purity

不得：

``` text
DB access
wall clock
AI call
Champion mutation
Live activation
```

------------------------------------------------------------------------

# 146. Evidence Builder

建议：

``` java
public interface PromotionEvidenceBuilder {

    PromotionEvidenceSnapshot build(
        PromotionEvidenceContext context
    );
}
```

只组合已冻结 refs/hashes。

------------------------------------------------------------------------

# 147. Evaluation Definition Immutability

一旦被任何 Evaluation 引用：

``` text
immutable
```

建议从创建起即 immutable。

改变 threshold：

``` text
new definition version
```

------------------------------------------------------------------------

# 148. Evaluation Definition Validation

至少：

``` text
minimumAcceptedObservations >= 1
minimumObservationDuration >= 0
minimumClosedPositions >= 0
coverage rates in [0,1]
maximumDrawdownMagnitude >= 0
minimumProfitFactor >= 0 when set
maximumNoCapitalRate in [0,1]
```

------------------------------------------------------------------------

# 149. Conflicting Coverage Rules

如果：

``` text
minimumRealtimeCoverageRate
>
1 - maximumRecoveryCoverageRate
```

在 source conservation 下可能冲突。

Definition validator 必须检测明显不可能配置。

------------------------------------------------------------------------

# 150. Metric Value Precision

建议：

``` text
rates scale >= 12
money scale >= symbol/quote precision needs
```

最终 scale 由项目统一 Money/Rate value object policy 管理。

------------------------------------------------------------------------

# 151. Comparator Same Metric Schema

Candidate / Comparator 必须：

``` text
metricSchemaVersion identical
```

否则：

``` text
SHADOW_COMPARATOR_METRIC_SCHEMA_MISMATCH
→ INDETERMINATE
```

------------------------------------------------------------------------

# 152. Comparator Same Evaluation Window

必须：

``` text
effectiveStartAt identical
effectiveEndAt identical
acceptedObservationCount identical
observationSetHash identical via Campaign
```

------------------------------------------------------------------------

# 153. Comparator Same Execution Model

由 CampaignDefinitionHash 保证。

Evaluator 仍应验证：

``` text
same executionModelSnapshot
same symbolRulesRevision
same initial portfolio definition
```

------------------------------------------------------------------------

# 154. Comparator Mismatch Is Not Candidate FAIL

基础比较条件破坏：

``` text
INDETERMINATE
```

不是：

``` text
FAIL
```

------------------------------------------------------------------------

# 155. Shadow Metrics Do Not Rewrite Backtest Metrics

Backtest / Walk-Forward metrics 保持原 snapshot。

PromotionEvidence 通过 refs 组合。

不要：

``` text
merge all metrics into one mutable strategy_stats row
```

------------------------------------------------------------------------

# 156. Evidence Lineage

建议：

``` text
StrategyVersion
→ BacktestRun/Evaluation
→ WalkForwardCampaign
→ RobustnessEvaluation
→ ShadowCampaign
→ ShadowEvaluation
→ PromotionEvidenceSnapshot
```

每层都通过：

``` text
identity + immutable hash
```

连接。

------------------------------------------------------------------------

# 157. Missing Lineage

如果 Candidate 是人工创建、没有某一上游阶段：

``` text
store missing explicitly
```

不要伪造空 hash。

------------------------------------------------------------------------

# 158. Frontend --- Shadow Metrics

Campaign detail 每个 Candidate 至少显示：

``` text
Total Return
Realized PnL
Unrealized PnL
Ending Equity
Max Drawdown
Profit Factor
Win Rate
Closed Positions
Open Positions
Capital Utilization
No-Capital Rate
Realtime Coverage
Recovery Coverage
Delayed Rate
```

------------------------------------------------------------------------

# 159. Frontend --- Undefined

UI 必须正确显示：

``` text
N/A
∞
```

而不是：

``` text
0
999999
NaN
```

------------------------------------------------------------------------

# 160. Frontend --- Comparator

若存在 Comparator，展示：

``` text
Candidate
Comparator
Delta
```

但不自动用绿色/红色把所有 delta 解释成"好/坏"。

只有 EvaluationCheck 可以按 rule 显示 PASS/FAIL。

------------------------------------------------------------------------

# 161. Frontend --- Evaluation

至少显示：

``` text
EvaluationDefinition version/hash
Sufficiency status
Evaluation status
primary reason
all checks
actual value
threshold
comparator value
evidence refs
evaluation hash
```

------------------------------------------------------------------------

# 162. Frontend --- PASS Warning

PASS 页面必须明确：

``` text
Shadow PASS is evidence only.
It does not activate Live trading or promote Champion.
```

------------------------------------------------------------------------

# 163. Frontend --- Promotion Evidence

展示：

``` text
StrategyVersion
ConfigSnapshot
Runtime revision
Backtest evidence
Walk-Forward evidence
Robustness evidence
Shadow Campaign
Shadow Metrics
Shadow Evaluation
Comparator
Evidence Hash
```

------------------------------------------------------------------------

# 164. Observability

建议：

``` text
qsp_shadow_metrics_calculated_total
qsp_shadow_metrics_failed_total{reason}
qsp_shadow_evaluations_total{status}
qsp_shadow_evidence_sufficiency_total{status}
qsp_promotion_evidence_built_total
qsp_promotion_evidence_build_failed_total{reason}
qsp_shadow_metric_calculation_duration
qsp_shadow_evaluation_duration
```

------------------------------------------------------------------------

# 165. High Cardinality

禁止 metric tags：

``` text
shadowRunId
strategyVersionId
evidenceHash
campaignId
```

------------------------------------------------------------------------

# 166. Structured Logs

建议：

``` text
shadowCampaignId
shadowRunId
strategyVersionId
metricSchemaVersion
metricHash
evaluationDefinitionHash
evaluationHash
evidenceHash
evaluationStatus
sufficiencyStatus
primaryReasonCode
```

------------------------------------------------------------------------

# 167. Error Codes

建议：

``` text
SHADOW_METRIC_CAMPAIGN_NOT_COMPLETED
SHADOW_METRIC_RUN_NOT_COMPLETED
SHADOW_METRIC_INPUT_INCOMPLETE
SHADOW_METRIC_SOURCE_COUNT_INCONSISTENT
SHADOW_METRIC_EQUITY_SEQUENCE_INCOMPLETE
SHADOW_METRIC_FINAL_STATE_INCOMPLETE
SHADOW_METRIC_PNL_INCONSISTENT
SHADOW_METRIC_TRADE_COUNT_INCONSISTENT
SHADOW_METRIC_HASH_MISMATCH
SHADOW_METRIC_SCHEMA_UNSUPPORTED
SHADOW_EVALUATION_DEFINITION_INVALID
SHADOW_EVALUATION_DEFINITION_NOT_FOUND
SHADOW_COMPARATOR_REQUIRED
SHADOW_COMPARATOR_NOT_FOUND
SHADOW_COMPARATOR_OBSERVATION_MISMATCH
SHADOW_COMPARATOR_METRIC_SCHEMA_MISMATCH
SHADOW_EVALUATION_INPUT_INVALID
PROMOTION_EVIDENCE_SOURCE_MISSING
PROMOTION_EVIDENCE_HASH_MISMATCH
PROMOTION_EVIDENCE_ALREADY_EXISTS
```

------------------------------------------------------------------------

# 168. Test --- Completed Only

RUNNING Campaign 请求正式 final metrics。

断言：

``` text
SHADOW_METRIC_CAMPAIGN_NOT_COMPLETED
```

------------------------------------------------------------------------

# 169. Test --- Failed Campaign

FAILED Campaign 可以生成 diagnostic summary，但不能生成正常
PromotionEvidenceSnapshot。

------------------------------------------------------------------------

# 170. Test --- Coverage Conservation

accepted=100, realtime=90, recovery=10。

断言通过。

accepted=100, realtime=90, recovery=9。

断言 inconsistency。

------------------------------------------------------------------------

# 171. Test --- Zero Observations

accepted=0。

正式 completed Campaign 本身应非法；calculator 不返回
realtimeCoverageRate=0。

------------------------------------------------------------------------

# 172. Test --- Total Return

initial=10000，totalPnL=500。

断言：

``` text
totalReturnRate=0.05
```

------------------------------------------------------------------------

# 173. Test --- Open Position Final Valuation

Campaign end 后市场价格继续变化。

断言 MetricSet 仍使用 Campaign 最后 accepted close。

------------------------------------------------------------------------

# 174. Test --- No Future Valuation

最后 accepted close=100。

结束后 ticker=150。

断言 final unrealized PnL 不使用 150。

------------------------------------------------------------------------

# 175. Test --- Equity Point Per Observation

100 accepted observations：

``` text
100 equity points
```

外加 drawdown calculation 的 logical sequence-0 anchor，不持久化为
market observation。

------------------------------------------------------------------------

# 176. Test --- Drawdown Initial Anchor

initial equity=100。

first observation equity=90。

断言：

``` text
drawdown=-10%
```

------------------------------------------------------------------------

# 177. Test --- Drawdown Recovery

equity：

``` text
100 → 120 → 90 → 120
```

max drawdown：

``` text
-25%
```

------------------------------------------------------------------------

# 178. Test --- Underwater Duration

验证从跌破 peak 到恢复 peak 的 event-time duration。

------------------------------------------------------------------------

# 179. Test --- Capital Utilization Formula

确保 denominator 使用：

``` text
available + frozen + positionCapital
```

不是 equity。

------------------------------------------------------------------------

# 180. Test --- Win Rate

10 closed：

``` text
6 win
3 loss
1 break-even
```

winRate：

``` text
0.6
```

------------------------------------------------------------------------

# 181. Test --- No Closed Position

closed=0。

断言：

``` text
winRate=UNDEFINED
```

------------------------------------------------------------------------

# 182. Test --- Profit Factor Finite

grossProfit=300，grossLoss=100。

断言：

``` text
FINITE 3
```

------------------------------------------------------------------------

# 183. Test --- Profit Factor Infinity

grossProfit=300，grossLoss=0。

断言：

``` text
POSITIVE_INFINITY
```

------------------------------------------------------------------------

# 184. Test --- Profit Factor Undefined

grossProfit=0，grossLoss=0。

断言：

``` text
UNDEFINED
```

------------------------------------------------------------------------

# 185. Test --- No NaN/Infinity Persistence

PostgreSQL JSON/NUMERIC 不出现非法：

``` text
NaN
Infinity
```

------------------------------------------------------------------------

# 186. Test --- Position Outcome Conservation

closed positions：

``` text
win + loss + breakEven = closed
```

------------------------------------------------------------------------

# 187. Test --- Final Pending State

Campaign COMPLETED 但 finalPendingExitCount=1。

断言 Metric integrity invalid / Evaluation INDETERMINATE。

------------------------------------------------------------------------

# 188. Test --- Open Position Valid

finalOpenPositionCount\>0。

断言不自动使 Evaluation INDETERMINATE。

------------------------------------------------------------------------

# 189. Test --- Comparator Return Delta

Candidate 5%，Comparator 3%。

断言：

``` text
delta=2%
```

------------------------------------------------------------------------

# 190. Test --- Drawdown Delta Sign

Candidate -5%，Comparator -10%。

raw rate delta：

``` text
+5%
```

magnitude delta：

``` text
-5%
```

两个字段语义不得混淆。

------------------------------------------------------------------------

# 191. Test --- No Comparator

Campaign 无 Comparator。

断言：

``` text
ComparatorDelta = NOT_APPLICABLE
```

不是 zero。

------------------------------------------------------------------------

# 192. Test --- Comparator Frozen

系统当前 Champion 改变。

Evaluation 仍读取 Campaign frozen comparator。

------------------------------------------------------------------------

# 193. Test --- Comparator Observation Mismatch

人为构造不同 observation count/hash。

断言：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 194. Test --- Comparator Schema Mismatch

Candidate metrics V1，Comparator V2。

断言：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 195. Test --- Sufficiency Observation Count

threshold=100。

actual=99：

``` text
INSUFFICIENT
```

actual=100：

``` text
pass this check
```

------------------------------------------------------------------------

# 196. Test --- Sufficiency Duration

使用 event time，不使用 processing elapsed time。

------------------------------------------------------------------------

# 197. Test --- Minimum Closed Positions

threshold=20，actual=19。

断言 insufficient。

------------------------------------------------------------------------

# 198. Test --- Realtime Coverage

threshold=0.95。

actual=0.94：

``` text
INSUFFICIENT
```

------------------------------------------------------------------------

# 199. Test --- Recovery Limit

max=0.05。

actual=0.06：

``` text
INSUFFICIENT
```

------------------------------------------------------------------------

# 200. Test --- Comparator Required

requireComparator=true，无 Comparator。

断言 insufficient / evaluation indeterminate。

------------------------------------------------------------------------

# 201. Test --- Undefined Required Metric

required profitFactor，actual UNDEFINED。

按 policy：

``` text
INDETERMINATE
```

------------------------------------------------------------------------

# 202. Test --- Undefined Ignored Metric

profitFactor 未配置 rule。

actual UNDEFINED 不影响其他 checks。

------------------------------------------------------------------------

# 203. Test --- Positive Infinity Threshold

profitFactor POSITIVE_INFINITY，threshold=1.5。

断言该 rule PASS。

------------------------------------------------------------------------

# 204. Test --- Drawdown Magnitude Threshold

max magnitude=0.10。

actual maxDrawdownRate=-0.08：

``` text
PASS
```

actual=-0.12：

``` text
FAIL
```

------------------------------------------------------------------------

# 205. Test --- Return Threshold

minimum=0.02。

actual=0.019：

``` text
FAIL
```

------------------------------------------------------------------------

# 206. Test --- No-Capital Rate

验证：

``` text
capitalExhaustedObservationCount / acceptedObservationCount
```

------------------------------------------------------------------------

# 207. Test --- Comparator Return Rule

minimum delta=0。

Candidate return \< Comparator。

断言该 check FAIL。

------------------------------------------------------------------------

# 208. Test --- Comparator Drawdown Rule

按 magnitude delta 规则验证，不因负号方向出错。

------------------------------------------------------------------------

# 209. Test --- Insufficient Is Indeterminate

Evidence Sufficiency=INSUFFICIENT。

整体 ShadowEvaluation：

``` text
INDETERMINATE
```

不是 FAIL。

------------------------------------------------------------------------

# 210. Test --- Explicit Rule Failure

Sufficiency=SUFFICIENT，但 return rule 不满足。

整体：

``` text
FAIL
```

------------------------------------------------------------------------

# 211. Test --- All Rules Pass

Sufficiency=SUFFICIENT，所有 required checks PASS。

整体：

``` text
PASS
```

------------------------------------------------------------------------

# 212. Test --- PASS Does Not Promote

运行 evaluator。

断言：

``` text
StrategyVersion.status unchanged
no Champion mutation
no Live enablement
```

------------------------------------------------------------------------

# 213. Test --- Evaluation Definition Immutable

修改已创建 definition。

断言拒绝。

新 threshold 必须新 version。

------------------------------------------------------------------------

# 214. Test --- Evaluation Re-run Same Definition

相同 input hashes + definition。

断言幂等复用同一 logical evaluation。

------------------------------------------------------------------------

# 215. Test --- New Definition

相同 Shadow facts，不同 definitionHash。

允许新 Evaluation，旧 Evaluation 保留。

------------------------------------------------------------------------

# 216. Test --- Metric Hash Determinism

相同 facts，不同 calculatedAt/UUID。

断言 metricHash 相同。

------------------------------------------------------------------------

# 217. Test --- Evaluation Hash Determinism

相同 metrics/definition/checks，不同 evaluatedAt/UUID。

断言 evaluationHash 相同。

------------------------------------------------------------------------

# 218. Test --- Evidence Hash Determinism

相同 source refs/hashes，不同 createdAt/UUID。

断言 evidenceHash 相同。

------------------------------------------------------------------------

# 219. Test --- Decimal Canonicalization

`0.1`、`0.10`、`0.100` 生成相同 canonical metric hash。

------------------------------------------------------------------------

# 220. Test --- Typed Undefined Hash

UNDEFINED 与 FINITE 0 hash 不同。

------------------------------------------------------------------------

# 221. Test --- Typed Infinity Hash

POSITIVE_INFINITY 与任何 finite large number hash 不同。

------------------------------------------------------------------------

# 222. Test --- Missing Sequence

Run accepted=100，但 observation result 只有99。

断言拒绝正式 metrics。

------------------------------------------------------------------------

# 223. Test --- PnL Conservation

验证：

``` text
CostBasisCapital = initial + realized
Equity = CostBasisCapital + unrealized
```

------------------------------------------------------------------------

# 224. Test --- Trade Count Integrity

win/loss/break-even 与 closed count 不一致。

断言 input invalid。

------------------------------------------------------------------------

# 225. Test --- Equity Sequence Integrity

缺 sequence 50。

断言 metric calculation failed。

------------------------------------------------------------------------

# 226. Test --- No Annualized Fabrication

V1 MetricSet 不自动出现未经定义的 annualized Sharpe/CAGR。

------------------------------------------------------------------------

# 227. Test --- No Candidate Ranking

多个 Candidate metrics 计算后，API 不生成 hidden rank/winner 字段。

------------------------------------------------------------------------

# 228. Test --- Promotion Evidence Lineage

EvidenceSnapshot 能解析到：

``` text
StrategyVersion
ConfigSnapshot
ShadowCampaign
ShadowRun
MetricSet
Evaluation
```

并保存对应 hash。

------------------------------------------------------------------------

# 229. Test --- Optional Earlier Evidence

缺 Backtest/WalkForward ref 时可明确表示 missing。

不得伪造 placeholder hash。

------------------------------------------------------------------------

# 230. Test --- Evidence Immutable

PromotionEvidenceSnapshot 创建后不可修改。

------------------------------------------------------------------------

# 231. Test --- New Shadow Evidence

同 StrategyVersion 完成新 Campaign。

允许生成新 PromotionEvidenceSnapshot，旧 snapshot 保留。

------------------------------------------------------------------------

# 232. Test --- AI Cannot Mutate

AI/research adapter 无 API 可修改：

``` text
metric
evaluation
evidence snapshot
Champion
```

------------------------------------------------------------------------

# 233. Architecture Tests

至少验证：

``` text
ShadowMetricCalculator has no exchange dependency
ShadowEvaluator has no repository dependency
ShadowEvaluator has no AI dependency
shadow does not access evolution.internal
evolution evidence builder uses shadow.api
no direct Champion mutation from shadow
```

------------------------------------------------------------------------

# 234. PostgreSQL Testcontainers

至少覆盖：

``` text
metric idempotency unique constraint
equity point sequence uniqueness
evaluation definition immutability
evaluation idempotency
nullable comparator unique semantics
promotion evidence hash uniqueness
JSON typed ratio persistence
BigDecimal precision
concurrent metric calculation
concurrent evaluation
```

------------------------------------------------------------------------

# 235. Implementation Tasks

## Task 1 --- Add Metric Value Types

实现：

``` text
MetricRatio
MetricRatioState
MetricValue/Undefined semantics where needed
```

## Task 2 --- Implement ShadowMetricSet

实现 Coverage / Return / Risk / Trade / Behavior / FinalState typed
records。

## Task 3 --- Implement Equity Curve Builder

每个 accepted observation 一个 deterministic equity point。

## Task 4 --- Implement Drawdown Calculator

包含 sequence-0 initial capital anchor。

## Task 5 --- Implement Trade Metric Calculator

按 logical Position 聚合。

## Task 6 --- Implement Behavior Metric Calculator

使用 Decision / Eligibility structured facts。

## Task 7 --- Implement Metric Integrity Validator

完成 114\~123 节。

## Task 8 --- Implement Metric Hashing

完成 canonical serialization。

## Task 9 --- Implement Comparator Delta

处理：

``` text
finite
undefined
positive infinity
not applicable
```

## Task 10 --- Implement Evaluation Definition

immutable/versioned。

## Task 11 --- Implement Sufficiency Evaluator

Observation count / duration / closed positions / coverage。

## Task 12 --- Implement Performance Rules

Return / drawdown / profit factor / no-capital。

## Task 13 --- Implement Comparator Rules

Return delta / drawdown magnitude / optional win-rate/profit-factor
relation。

## Task 14 --- Implement ShadowEvaluator

纯 deterministic。

## Task 15 --- Implement Evaluation Hash

保存 ordered checks + reason codes。

## Task 16 --- Implement PromotionEvidenceSnapshot

若 `evolution` 模块已具备公共聚合职责，放入 evolution；否则先通过明确
Public API boundary 实现，不制造循环依赖。

## Task 17 --- Implement Evidence Hash

canonical source identities/hashes。

## Task 18 --- Flyway + jOOQ

实现 130\~134 节。

## Task 19 --- Public APIs

实现 138\~140 节。

## Task 20 --- Frontend

实现 Metrics / Comparator / Evaluation / Evidence views。

## Task 21 --- Observability

实现 164\~166 节。

## Task 22 --- Tests

完成 168\~234 节。

------------------------------------------------------------------------

# 236. Acceptance Criteria

完成本规格后必须满足：

1.  Shadow Facts 与 Metrics 分离。
2.  Metrics 与 Evaluation 分离。
3.  Evaluation 与 Promotion Evidence 分离。
4.  Promotion Evidence 与 Promotion Decision 分离。
5.  09B 不修改 Champion。
6.  09B 不启用 Live。
7.  正式 metrics 只针对 COMPLETED Campaign。
8.  FAILED Campaign 不生成正常 promotion evidence。
9.  MetricSet 绑定 Campaign execution hash。
10. MetricSet 绑定 Run execution hash。
11. Metric schema version 固定。
12. 相同 frozen facts 得到相同 metrics。
13. metrics 不读取当前市场。
14. metrics 不读取当前 Champion。
15. metrics 不读取 exchange account。
16. metrics 不调用 AI。
17. Coverage 保存 accepted count。
18. Coverage 保存 realtime count。
19. Coverage 保存 recovery count。
20. Coverage 保存 delayed count。
21. realtimeCoverageRate 公式正确。
22. recoveryCoverageRate 公式正确。
23. delayedObservationRate 公式正确。
24. accepted=realtime+recovery。
25. accepted=0 不伪装为 0% coverage。
26. recovery coverage 被视为 evidence quality。
27. Return metrics 保存 initial capital。
28. Return metrics 保存 ending equity。
29. Return metrics 保存 realized PnL。
30. Return metrics 保存 unrealized PnL。
31. totalPnL=realized+unrealized。
32. totalReturnRate=totalPnL/initialCapital。
33. final open Position 使用最后 accepted close 估值。
34. final valuation 不使用 Campaign 后价格。
35. finalMarketReferenceHash 可审计。
36. Equity curve 每 observation 一个 point。
37. equity point 在该 Run event 完成后记录。
38. V1 不推断 intrabar equity path。
39. Drawdown 使用 running peak。
40. maxDrawdownRate 保存负值。
41. maxDrawdownAmount 保存负值。
42. initial capital 作为 drawdown sequence-0 anchor。
43. 第一 observation 亏损可正确计入 drawdown。
44. underwater duration 使用 event time。
45. capital utilization 使用 05F 正式公式。
46. Trade metrics 以 Position 为单位。
47. winning Position 使用 realized net profit \> 0。
48. losing Position 使用 realized net profit \< 0。
49. break-even 使用 compareTo zero。
50. winRate denominator = closedPositionCount。
51. closed=0 时 winRate UNDEFINED。
52. grossProfit 非负。
53. grossLoss 保存 absolute loss。
54. ProfitFactor finite 语义正确。
55. ProfitFactor positive infinity 语义正确。
56. ProfitFactor undefined 语义正确。
57. PostgreSQL 不存非法 Infinity/NaN NUMERIC。
58. typed ratio 可序列化。
59. holding duration 使用 openedAt/closedAt。
60. Behavior metrics 来源于 structured facts。
61. Behavior metrics 不通过日志解析。
62. noCapitalCount 可统计。
63. profitNotEligibleCount 可统计。
64. final open positions 可统计。
65. final deep-hold positions 可统计。
66. Behavior facts 不自动解释为好坏。
67. final state 保存 available capital。
68. final state 保存 frozen capital。
69. final state 保存 position capital。
70. final state 保存 equity。
71. COMPLETED Run 不允许 PENDING_ENTRY。
72. COMPLETED Run 不允许 PENDING_EXIT。
73. COMPLETED Run 不允许 frozen capital 残留。
74. OPEN Position 在 Campaign end 是合法状态。
75. DEEP_HOLD 在 Campaign end 是合法状态。
76. Comparator delta 只对 frozen Comparator 计算。
77. evaluation 时不动态解析当前 Champion。
78. total return delta 公式正确。
79. PnL delta 公式正确。
80. drawdown raw delta 方向明确。
81. drawdown magnitude delta 方向明确。
82. win-rate undefined 能传播。
83. profit-factor typed state 能传播。
84. Candidate/Comparator observation 必须一致。
85. observation mismatch → INDETERMINATE。
86. 无 Comparator → NOT_APPLICABLE。
87. 无 Comparator 不伪装 delta=0。
88. 09B 不自动创建 cash/buy-and-hold baseline。
89. Evidence Sufficiency 独立存在。
90. Sufficiency 状态支持 SUFFICIENT。
91. Sufficiency 状态支持 INSUFFICIENT。
92. Sufficiency 状态支持 INDETERMINATE。
93. EvaluationDefinition immutable。
94. EvaluationDefinition versioned。
95. minimum observations 可配置。
96. minimum duration 可配置。
97. minimum closed positions 可配置。
98. minimum realtime coverage 可配置。
99. maximum recovery coverage 可配置。
100. maximum delayed rate 可配置。
101. requireComparator 可配置。
102. minimum total return 可配置。
103. maximum drawdown magnitude 可配置。
104. minimum profit factor 可配置。
105. maximum no-capital rate 可配置。
106. comparator rules 可配置。
107. thresholds 不硬编码在 evaluator。
108. minimum observations 使用 \>=。
109. duration 使用 event time。
110. closed positions 不用 opened positions 替代。
111. realtime coverage rule 正确。
112. recovery coverage rule 正确。
113. delayed rule 正确。
114. required Comparator 缺失 → insufficient。
115. undefined metric policy 显式。
116. undefined 不自动变 0。
117. infinity 不自动变大常数。
118. drawdown threshold 使用 magnitude。
119. noCapitalRate 公式正确。
120. Comparator return rule 可配置。
121. Comparator drawdown magnitude rule 可配置。
122. 09B 不创建隐藏 composite score。
123. 09B 不输出 Candidate ranking。
124. Evaluation 状态支持 PASS。
125. Evaluation 状态支持 FAIL。
126. Evaluation 状态支持 INDETERMINATE。
127. PASS 只代表规则通过。
128. PASS 不代表 Champion。
129. FAIL 只来自明确 required rule failure。
130. insufficient evidence → INDETERMINATE。
131. infrastructure/input integrity failure → INDETERMINATE。
132. EvaluationCheck typed。
133. Check 支持 PASS。
134. Check 支持 FAIL。
135. Check 支持 INDETERMINATE。
136. Check 支持 NOT_APPLICABLE。
137. Evaluation reason codes structured。
138. 每 Candidate 独立 Evaluation。
139. Comparator 本身不自动生成 Promotion Evaluation。
140. Evaluation 保存 definition hash。
141. Evaluation 保存 metric hash。
142. Evaluation 保存 comparator metric hash。
143. EvaluationHash deterministic。
144. evaluatedAt 不进入 hash。
145. UUID 不进入 hash。
146. 同 facts 可用新 definition 重评。
147. 新 evaluation 不覆盖旧 evaluation。
148. 同 schema/source 重算 metric 幂等。
149. 新 metric schema 产生新 MetricSet。
150. PromotionEvidenceSnapshot 是只读输入。
151. Evidence 保存 StrategyVersion identity/hash。
152. Evidence 保存 ConfigSnapshot identity/hash。
153. Evidence 保存 runtime code revision。
154. Evidence 可保存 Backtest ref。
155. Evidence 可保存 Walk-Forward ref。
156. Evidence 可保存 Robustness ref。
157. Evidence 保存 Shadow Campaign hash。
158. Evidence 保存 Shadow Run hash。
159. Evidence 保存 Metric hash。
160. Evidence 保存 Evaluation hash。
161. Evidence 保存 Comparator evidence when applicable。
162. Evidence schema version 固定。
163. EvidenceHash deterministic。
164. createdAt 不进入 EvidenceHash。
165. Evidence append-only。
166. 新 evidence 生成新 snapshot。
167. 缺上游 evidence 显式表达。
168. 缺 evidence 不伪造 placeholder hash。
169. Shadow PASS 不设置 approvedForChampion。
170. AI 不可修改 metric。
171. AI 不可修改 evaluation。
172. AI 不可修改 evidence hash。
173. AI 不可 promote Champion。
174. canonical hash field order 固定。
175. BigDecimal canonicalization 固定。
176. duration hash unit 使用 integer seconds。
177. UNDEFINED serialization 显式。
178. POSITIVE_INFINITY serialization 显式。
179. metric calculation 前验证 Campaign hash。
180. metric calculation 前验证 Run hash。
181. metric calculation 前验证 observation counts。
182. metric calculation 前验证完整 sequence。
183. metric calculation 前验证 final portfolio。
184. missing observation result 阻止正式 MetricSet。
185. PnL conservation 可验证。
186. trade count conservation 可验证。
187. position count conservation 可验证。
188. equity sequence 连续。
189. V1 不强制 annualized Sharpe。
190. V1 不强制 CAGR。
191. V1 不声称统计显著性。
192. MetricSet persistence 唯一性正确。
193. EquityPoint persistence 唯一性正确。
194. EvaluationDefinition persistence immutable。
195. Evaluation nullable Comparator uniqueness 正确处理。
196. PromotionEvidence evidenceHash unique。
197. `shadow` 拥有 Shadow Evaluation semantics。
198. `evolution` 通过 Public API 聚合 Promotion Evidence。
199. 不形成 shadow/evolution circular dependency。
200. Public API 支持 calculate metrics。
201. Public API 支持 query metric set。
202. Public API 支持 equity curve。
203. Public API 支持 create evaluation definition。
204. Public API 支持 evaluate run。
205. Public API 支持 query evaluation。
206. Public API 支持 build promotion evidence。
207. ShadowMetricCalculator typed。
208. Metric calculator 不访问 exchange。
209. Metric calculator 不访问 current market。
210. ShadowEvaluator typed。
211. Evaluator 不访问 DB。
212. Evaluator 不访问 wall clock。
213. Evaluator 不访问 AI。
214. Evaluator 不修改 Champion。
215. EvidenceBuilder 只组合 frozen refs/hashes。
216. EvaluationDefinition validation 完整。
217. coverage rates 必须在 \[0,1\]。
218. drawdown magnitude threshold 非负。
219. impossible coverage config 被拒绝。
220. financial values 使用 BigDecimal。
221. Candidate/Comparator metric schema 必须一致。
222. Candidate/Comparator evaluation window 必须一致。
223. Candidate/Comparator execution conditions 必须一致。
224. Comparator mismatch 不算 Candidate FAIL。
225. Shadow metrics 不覆盖 Backtest metrics。
226. research lineage 使用 identity+hash。
227. Frontend 展示核心 Shadow metrics。
228. Frontend 正确显示 N/A。
229. Frontend 正确显示 ∞。
230. Frontend 展示 Comparator facts/delta。
231. Frontend 不把所有 delta 自动解释成好坏。
232. Frontend 展示 Evaluation checks。
233. Frontend 展示 definition version/hash。
234. Frontend 展示 evidence refs/hash。
235. Frontend 明确 PASS 不等于 Live activation。
236. observability 有 metric calculation counters。
237. observability 有 evaluation status counters。
238. observability 有 sufficiency counters。
239. observability 有 evidence build counters。
240. metrics 不使用高基数 IDs tag。
241. structured logs 可追踪 hashes。
242. Completed Only Test 通过。
243. Failed Campaign Test 通过。
244. Coverage Conservation Test 通过。
245. Zero Observations Test 通过。
246. Total Return Test 通过。
247. Open Position Final Valuation Test 通过。
248. No Future Valuation Test 通过。
249. Equity Point Per Observation Test 通过。
250. Drawdown Initial Anchor Test 通过。
251. Drawdown Recovery Test 通过。
252. Underwater Duration Test 通过。
253. Capital Utilization Formula Test 通过。
254. Win Rate Test 通过。
255. No Closed Position Test 通过。
256. Profit Factor Finite Test 通过。
257. Profit Factor Infinity Test 通过。
258. Profit Factor Undefined Test 通过。
259. No NaN/Infinity Persistence Test 通过。
260. Position Outcome Conservation Test 通过。
261. Final Pending State Test 通过。
262. Open Position Valid Test 通过。
263. Comparator Return Delta Test 通过。
264. Drawdown Delta Sign Test 通过。
265. No Comparator Test 通过。
266. Comparator Frozen Test 通过。
267. Comparator Observation Mismatch Test 通过。
268. Comparator Schema Mismatch Test 通过。
269. Sufficiency Observation Count Test 通过。
270. Sufficiency Duration Test 通过。
271. Minimum Closed Positions Test 通过。
272. Realtime Coverage Test 通过。
273. Recovery Limit Test 通过。
274. Comparator Required Test 通过。
275. Undefined Required Metric Test 通过。
276. Undefined Ignored Metric Test 通过。
277. Positive Infinity Threshold Test 通过。
278. Drawdown Magnitude Threshold Test 通过。
279. Return Threshold Test 通过。
280. No-Capital Rate Test 通过。
281. Comparator Return Rule Test 通过。
282. Comparator Drawdown Rule Test 通过。
283. Insufficient Is Indeterminate Test 通过。
284. Explicit Rule Failure Test 通过。
285. All Rules Pass Test 通过。
286. PASS Does Not Promote Test 通过。
287. Evaluation Definition Immutable Test 通过。
288. Evaluation Re-run Same Definition Test 通过。
289. New Definition Test 通过。
290. Metric Hash Determinism Test 通过。
291. Evaluation Hash Determinism Test 通过。
292. Evidence Hash Determinism Test 通过。
293. Decimal Canonicalization Test 通过。
294. Typed Undefined Hash Test 通过。
295. Typed Infinity Hash Test 通过。
296. Missing Sequence Test 通过。
297. PnL Conservation Test 通过。
298. Trade Count Integrity Test 通过。
299. Equity Sequence Integrity Test 通过。
300. No Annualized Fabrication Test 通过。
301. No Candidate Ranking Test 通过。
302. Promotion Evidence Lineage Test 通过。
303. Optional Earlier Evidence Test 通过。
304. Evidence Immutable Test 通过。
305. New Shadow Evidence Test 通过。
306. AI Cannot Mutate Test 通过。
307. ArchUnit/Spring Modulith tests 通过。
308. PostgreSQL Testcontainers tests 通过。
309. `mvn test` 通过。
310. `mvn verify` 通过。

------------------------------------------------------------------------

# 237. Codex Completion Report

完成后输出：

``` text
Implemented:
- ...

Metric Schema:
- version:
- canonicalization:
- typed undefined/infinity:

Coverage:
- accepted:
- realtime:
- recovery:
- delayed:
- conservation:

Returns:
- final valuation:
- total return:
- realized/unrealized:

Risk:
- equity curve:
- initial anchor:
- max drawdown:
- underwater duration:
- utilization:

Trades:
- Position-based outcome:
- win rate:
- profit factor:
- holding duration:

Behavior:
- Decision counts:
- Eligibility rejection counts:
- no-capital:
- final open/deep-hold:

Comparator:
- frozen identity:
- return delta:
- drawdown delta:
- undefined semantics:
- no-comparator semantics:

Evidence Sufficiency:
- observation count:
- duration:
- closed positions:
- realtime/recovery coverage:

Evaluation:
- definition version/hash:
- checks:
- PASS/FAIL/INDETERMINATE:
- evaluation hash:

Promotion Evidence:
- lineage:
- source hashes:
- evidence schema:
- evidence hash:
- immutability:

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

Deferred to Promotion Gate:
- promotion policy
- approval workflow
- Champion replacement
- activation transaction
- rollback semantics

Deferred to Live:
- private account readiness
- Live ExecutionGateway
- exchange order reconciliation
- Fill reconciliation
- account/position reconciliation
- kill switch

TODO:
- ...

Blockers:
- ...
```

------------------------------------------------------------------------

# 238. Final Constraint

09B 的正式边界：

``` text
immutable Shadow facts
→ deterministic metrics
→ evidence sufficiency
→ versioned explicit rules
→ PASS / FAIL / INDETERMINATE
→ immutable PromotionEvidenceSnapshot
```

必须始终保证：

``` text
PASS
≠ Champion

PASS
≠ Live enabled

positive return
≠ sufficient evidence

insufficient evidence
≠ strategy failure

no Comparator
≠ zero delta

open Position at Shadow end
≠ forced liquidation

recovery observations
≠ hidden realtime observations

undefined metric
≠ zero

positive infinity
≠ arbitrary large number
```

最终链路：

``` text
ShadowCampaignExecutionSnapshot
+ ShadowRunExecutionSnapshot
+ immutable Order/Fill/Position/Portfolio facts
→ SHADOW_METRICS_V1
→ Coverage / Return / Risk / Trade / Behavior
→ frozen Comparator deltas
→ Evidence Sufficiency
→ ShadowEvaluationDefinition
→ ShadowEvaluation
→ PromotionEvidenceSnapshot
→ later Promotion Gate
```

只有当 QSP 能明确区分：

``` text
“策略表现如何”
“证据是否足够”
“规则是否通过”
“是否应该晋升”
```

这四个不同问题，Shadow
阶段才不会因为一次短期盈利、一个缺少样本的漂亮指标，或一个不可比较的
Comparator，错误地直接进入生产交易。
